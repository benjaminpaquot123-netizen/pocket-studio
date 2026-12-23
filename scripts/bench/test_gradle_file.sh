#!/usr/bin/env bash
# FAUX-FIGE (lot « rep-banc-restes-2 »): gradle-file.sh leaves a long silent test that works alone, and still stops a
# frozen one. A toy folder with a stand-in for gradlew, whose « test worker » computes, sleeps, or computes for ever; the
# stand-ins for pgrep and pkill only see the toy's own worker, so a real Gradle running beside is never touched.
# About half a minute (the four cases run side by side).
#   scripts/bench/test_gradle_file.sh
set -uo pipefail
src="$(cd "$(dirname "$0")/../.." && pwd)"
t="$(mktemp -d)"
trap 'rm -rf "$t"' EXIT
reds=0

toy() { # <name>: a repository of its own, its lock, its worker's name
  mkdir -p "$t/$1/scripts/bench" "$t/$1/bin"
  cp "$src/scripts/bench/gradle-file.sh" "$t/$1/scripts/bench/"
  for tool in pgrep pkill; do
    printf '#!/usr/bin/env bash\nargs=("$@")\nfor i in "${!args[@]}"; do args[i]="${args[i]//GradleWorkerMain/GradleWorkerToy-%s-%s-}"; args[i]="${args[i]//KotlinCompileDaemon/no-such-daemon-%s}"; done\nexec %s "${args[@]}"\n' \
      "$1" "$$" "$$" "$(command -v $tool)" > "$t/$1/bin/$tool"
  done
  # The worker is not gradlew's child: as in Gradle, the daemon starts it.
  cat > "$t/$1/gradlew" <<STUB
#!/usr/bin/env bash
[ "\$1" != --stop ] || exit 0
echo "> Task :toy:test"
setsid bash -c 'exec -a GradleWorkerToy-$1-$$- bash "\$0" "\$1"' "$t/$1/worker.sh" "$t/$1/over" < /dev/null > /dev/null 2>&1 &
while [ ! -e "$t/$1/over" ]; do sleep 0.2; done
echo "BUILD SUCCESSFUL"
STUB
  chmod +x "$t/$1/gradlew" "$t/$1/bin/"*
}
run() { # <name> <seconds the output may stay still> <seconds a working test may stay silent>
  ( cd "$t/$1" && PATH="$t/$1/bin:$PATH" PS_GRADLE_LOCK="$t/$1/lock" PS_GRADLE_LOG="$t/$1/log" PS_MEM_MIN_GB=0 \
      PS_LOOK_SEC=1 PS_STALL_SEC="$2" PS_SILENT_MAX_SEC="$3" timeout 60 scripts/bench/gradle-file.sh :toy:test > "$t/$1/out" 2>&1
    echo $? > "$t/$1/rc" ) &
}
verdict() { # <label> <name> <exit> <text>
  local rc; rc="$(cat "$t/$2/rc")"
  if [ "$rc" = "$3" ] && grep -q -- "$4" "$t/$2/out"; then echo "vert  $1"
  else reds=$((reds + 1)); echo "ROUGE $1: exit $rc (wanted $3), « $4 »"; sed 's/^/      /' "$t/$2/out"; fi
}
busy='while [ "$SECONDS" -lt "$until" ]; do for ((i = 0; i < 20000; i++)); do :; done; sleep 0.05; done'
toy works; printf 'until=12\n%s\ntouch "$1"\n' "$busy" > "$t/works/worker.sh"
toy frozen; printf 'sleep 40\ntouch "$1"\n' > "$t/frozen/worker.sh"
# (A frozen Java process is never quite still: its own threads wake up and use next to nothing.)
toy ticking; printf 'while [ "$SECONDS" -lt 40 ]; do sleep 0.5; done\ntouch "$1"\n' > "$t/ticking/worker.sh"
toy forever; printf 'until=40\n%s\ntouch "$1"\n' "$busy" > "$t/forever/worker.sh"
run works 5 60; run frozen 5 60; run ticking 5 60; run forever 5 12
wait
verdict "a silent test that works for longer than the limit goes to its end" works 0 "BUILD SUCCESSFUL"
verdict "a frozen test is stopped" frozen 124 "frozen"
verdict "a frozen test whose process only ticks over is stopped" ticking 124 "frozen"
verdict "a test that works in silence for ever is stopped too" forever 124 "silent"
[ "$reds" -eq 0 ] && echo "gradle-file, silent and frozen tests: all green" || echo "gradle-file: $reds red"
exit $((reds > 0))
