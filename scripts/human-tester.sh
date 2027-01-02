#!/usr/bin/env bash
# The « testeur humain » bench (owner, 2026-10-28): the whole app on a phone-sized Robolectric
# screen, driven by a tester who only sees the screen (HumanTester.kt). One seat a folder:
#   <folder>/a/start.txt … <folder>/f/start.txt. Only the seats with a start.txt are started; up to 4
#   run side by side. The bench 2's options (Audit ultra §3.1, SeatOptions.kt, docs/lots/ULTRA-P0-A.md):
#   lang= device= font=100|130|200 mode=simple|pro theme=studio|night|daltonien fresh=reel gestes.max=
#   lit=non main=une|gauche amenee=premier-morceau|remix|padlive mission= timeout.minutes=20.
# The tester plays with scripts/human-act.py <folder>/<seat> <gesture>; scripts/human-replay.sh replays
# a seat, scripts/bench/seat-metrics.py measures it, scripts/bench/fuse-reports.py fuses a round's reports.
set -euo pipefail
dir="$(cd "${1:?usage: scripts/human-tester.sh <folder>}" && pwd)"
cd "$(dirname "$0")/.."
seats=()
for seat in a b c d e f; do
  if [ -f "$dir/$seat/start.txt" ]; then seats+=(--tests "com.pocketstudio.app.human.HumanTester${seat^^}"); fi
done
if [ ${#seats[@]} -eq 0 ]; then
  # Lot « constate »: a control folder of round 6's shape (controle/<id>/start.txt, flat) is played as controle/<id>/a/.
  if [ -f "$dir/start.txt" ]; then
    echo "No seat: $dir holds a start.txt of its own; a seat is a folder a to f: move it to $dir/a/start.txt (a control seat: docs/audits/ultra/sieges/<tour>/controle/<id>/a/)." >&2
  else
    echo "No seat: put a start.txt in $dir/<a-f>/." >&2
  fi
  exit 2
fi
# Audit method v2 (META-AUDIT changes 1 and 8): no lot without a green self-test of the bench on this very code
# (scripts/bench/selftest.sh <lot folder>), and Gradle only through the one queue (scripts/bench/gradle-file.sh).
# Round 6, lot banc7 (point 8, E9): the bench says it runs for this lot (its PID), so a seat's first « regarde » without it
# is told at once (to note an incident and call the lot's coordinator) instead of waiting 15 min. Written before the stamp is
# checked (no window where a starting bench looks absent); removed whenever this script ends, before the exit check.
echo "$$" > "$dir/.banc-en-cours"
trap 'rm -f "$dir/.banc-en-cours"' EXIT
stamp="$dir/selftest.ok"
# The one lot every seat of $dir replays (empty when a seat is not a replay or the seats replay different lots).
replay_source() {
  local st src lots=""
  for st in "$dir"/[a-f]/start.txt; do
    [ -f "$st" ] || continue
    src="$(sed -n 's/^rejeu=//p' "$st" | tail -1)"
    [ -n "$src" ] && [ -d "$src" ] && [ -f "$src/start.txt" ] || return 0
    # The seat is the source seat replayed, nothing more: same options, no hand-over to a live tester afterwards.
    ! grep -q '^rejeu\.puis=' "$st" || return 0
    [ "$(grep -v -E '^(rejeu|rejeu\.n)=' "$st")" = "$(grep -v -E '^(rejeu|rejeu\.n)=' "$src/start.txt")" ] || return 0
    lots="$lots$(cd "$src/.." && pwd)"$'\n'
  done
  [ "$(printf '%s' "$lots" | sort -u | grep -c .)" = 1 ] && printf '%s' "$lots" | head -1
  return 0
}
if [ "${PS_SKIP_SELFTEST:-}" != "" ]; then
  # Banc fiable 1.2 (and its review): no bypass any more; a red test in quarantine (scripts/bench/selftest-quarantaine.txt)
  # already lets the self-test pass, with a stamp naming it.
  echo "PS_SKIP_SELFTEST is refused: run scripts/bench/selftest.sh $dir (a known red goes in scripts/bench/selftest-quarantaine.txt)." >&2
  exit 3
# Lot BANC-COMPO-2 (B3): a replay folder (scripts/human-replay.sh: every seat's start.txt says rejeu=<seat of one lot>)
# runs on the green stamp of that lot, checked here for this very code; any other folder needs its own stamp.
elif replayed="$(replay_source)" && [ -n "$replayed" ]; then
  scripts/bench/tampon.sh verifie "$replayed" || { echo "No green self-test for the replayed lot $replayed: run scripts/bench/selftest.sh $replayed." >&2; exit 3; }
  echo "rejeu : self-test du lot rejoué ($replayed)"
elif ! scripts/bench/tampon.sh verifie "$dir"; then
  # The stamp's own reason is printed above (tampon.sh verifie). Round 6, lot banc7 (point 7): it covers the start.txt present
  # when the self-test ran: put the other seats' start.txt aside BEFORE selftest.sh.
  echo "No green self-test for this code and these seats (start.txt): see the reason above, then run scripts/bench/selftest.sh $dir." >&2
  exit 3
fi
# PLAN-RESTE 4.2: files written outside the seats' folders during the lot are listed after it (incidents-lot.tsv).
python3 -I scripts/bench/sortie-de-siege.py avant "$dir"
# Lot « constate » (PLAN-REPARATIONS-CONSTATEES.md § 4.3): the bench writes each seat's mesures.json itself when the lot
# ends (scripts/bench/seat-metrics.py: the goals and the mission's verdict, read in the seat's state), a control seat's
# too: in round 6 three control seats had none and guessed their goals. T12-88: scripts/human-act.py already measured each
# seat when it ended, for its report; this run covers the seats nobody ended with it (a replay, a stopped tester).
after_lot() {
  rm -f "$dir/.banc-en-cours"
  python3 -I scripts/bench/sortie-de-siege.py apres "$dir" || true
  for s in "$dir"/[a-f]; do
    if [ -f "$s/start.txt" ] && [ -f "$s/journal.txt" ]; then
      python3 -I scripts/bench/seat-metrics.py "$s" > /dev/null || echo "mesures : seat-metrics.py a échoué pour $s" >&2
    fi
  done
}
trap after_lot EXIT
# Round 6, lot banc7 (point 6): the Gradle queue kills a run silent for PS_STALL_MIN minutes (20 by default), but a seat waits
# up to its timeout.minutes (30 from fabrique-sieges) for its tester's next gesture, printing nothing: the queue waits the
# longest seat timeout of the lot plus 10 min (the seat's own watchdog ends a silent seat first, and says why).
longest=20
for s in "$dir"/[a-f]/start.txt; do
  [ -f "$s" ] || continue
  t="$(sed -n 's/^timeout\.minutes=\([0-9][0-9]*\)$/\1/p' "$s" | tail -1)"
  [ -n "$t" ] && [ "$t" -gt "$longest" ] && longest="$t"
done
export PS_STALL_MIN="${PS_STALL_MIN:-$((longest + 10))}"
# shellcheck disable=SC2086
PS_GRADLE_LOG="$dir/bench.log" scripts/bench/gradle-file.sh ${GRADLE_ARGS:-} :app:testDebugUnitTest "${seats[@]}" -Phuman.dir="$dir" --rerun
