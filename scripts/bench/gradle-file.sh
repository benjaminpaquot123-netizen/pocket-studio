#!/usr/bin/env bash
# Audit method v2 (docs/audits/ultra/META-AUDIT.md, change 8): the ONE way to run Gradle during an audit round.
#   scripts/bench/gradle-file.sh <gradle args…>
# - One Gradle at a time on the machine: a lock (PS_GRADLE_LOCK) queues the others (two daemons = the OOMs of
#   round 3 lot F and round 4 lot A, six seats lost).
# - Before running: every other Gradle daemon AND the Kotlin compile daemon stopped (`./gradlew --stop` leaves the
#   Kotlin one alive: it was the second big JVM of the 14:03 OOM), then a memory budget: at least PS_MEM_MIN_GB
#   available, else it waits up to 10 min, then refuses (exit 75).
# - While running: a run whose output has not moved for PS_STALL_MIN minutes (20, CLAUDE.md) is killed (exit 124),
#   its last lines kept in PS_GRADLE_LOG. FAUX-FIGE: a test says nothing until it ends; while its process computes (a
#   twentieth of a core at least: a frozen Java only ticks over), it is alive and waited for, up to PS_SILENT_MAX_MIN
#   minutes of silence (120): a test that computes for ever is stopped too.
set -euo pipefail
cd "$(dirname "$0")/../.."
lock="${PS_GRADLE_LOCK:-/tmp/pocket-studio-gradle.lock}"
mem_min="${PS_MEM_MIN_GB:-6}"
stall_min="${PS_STALL_MIN:-20}"
stall="${PS_STALL_SEC:-$((stall_min * 60))}" look="${PS_LOOK_SEC:-30}"   # (in seconds, for the script's own test)
silent_max="${PS_SILENT_MAX_SEC:-$((${PS_SILENT_MAX_MIN:-120} * 60))}"
log="${PS_GRADLE_LOG:-/tmp/pocket-studio-gradle.log}"

exec 9>"$lock"
if ! flock -n 9; then
  echo "gradle-file: another Gradle runs, waiting in line ($lock)…" >&2
  flock 9
fi

stop_daemons() {
  PS_GRADLE_FILE=1 ./gradlew --stop >/dev/null 2>&1 || true
  # The Kotlin compile daemon and any orphan test worker (not stopped by --stop).
  pkill -f 'KotlinCompileDaemon' 2>/dev/null || true
  pkill -f 'GradleWorkerMain' 2>/dev/null || true
  sleep 2
}

avail_gb() { awk '/MemAvailable/ {printf "%d", $2 / 1048576}' /proc/meminfo; }

# The processor time each test worker has used, « pid ticks » (one Gradle at a time on the machine: they are this run's).
worker_ticks() {
  local p stat
  for p in $(pgrep -f 'GradleWorkerMain' || true); do
    stat="$(cat "/proc/$p/stat" 2>/dev/null)" || continue
    stat="${stat##*) }" # (the name may hold spaces: the fields after it; utime and stime are the 14th and 15th)
    # shellcheck disable=SC2086
    set -- $stat
    echo "$p $((${12} + ${13}))"
  done
}
# Has a worker there at both looks used a twentieth of a core or more in between? <before> <now> <seconds>
working() {
  awk -v need="$(($3 * $(getconf CLK_TCK) / 20))" 'NR == FNR { was[$1] = $2; next } ($1 in was) && $2 - was[$1] >= need { yes = 1 } END { exit !yes }' \
    <(printf '%s\n' "$1") <(printf '%s\n' "$2")
}

stop_daemons
waited=0
while [ "$(avail_gb)" -lt "$mem_min" ]; do
  if [ "$waited" -ge 600 ]; then
    echo "gradle-file: only $(avail_gb) GB of memory available (< $mem_min): refused." >&2
    exit 75
  fi
  sleep 15
  waited=$((waited + 15))
done

: >"$log"
PS_GRADLE_FILE=1 ./gradlew "$@" >"$log" 2>&1 &
pid=$!
status=0
alive="$(date +%s)" ticks="" seen="$alive"
while kill -0 "$pid" 2>/dev/null; do
  sleep "$look"
  now="$(date +%s)" said="$(stat -c %Y "$log")" ticks_now="$(worker_ticks)"
  if working "$ticks" "$ticks_now" "$((now - seen))"; then alive="$now"; fi
  ticks="$ticks_now" seen="$now"
  silent=$((now - said))
  idle=$((now - (said > alive ? said : alive)))
  why=""
  if [ "$idle" -ge "$stall" ]; then why="no output for $((silent / 60)) min and no test at work for $((idle / 60)) min: Gradle killed (frozen)."
  elif [ "$silent" -ge "$silent_max" ]; then why="a test at work but silent for $((silent / 60)) min: Gradle killed (it would never end)."; fi
  if [ -n "$why" ]; then
    echo "gradle-file: $why" >&2
    pkill -P "$pid" 2>/dev/null || true
    kill "$pid" 2>/dev/null || true
    stop_daemons
    tail -40 "$log" >&2
    exit 124
  fi
done
wait "$pid" || status=$?
tail -25 "$log"
stop_daemons
exit "$status"
