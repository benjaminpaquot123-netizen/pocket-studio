#!/usr/bin/env bash
# Audit method v2 (docs/audits/ultra/META-AUDIT.md, change 1): the bench's self-tests, BEFORE every lot.
#   scripts/bench/selftest.sh <lot folder>
# A red check forbids the lot: scripts/human-tester.sh refuses to start without the stamp this writes
# (<lot folder>/selftest.ok, holding the commit and the tree it passed on).
# Checks (analysis Q2 §5):
#   machine   ≥ 2 GB of disk, ≥ PS_MEM_MIN_GB of memory, one Gradle (gradle-file.sh does it);
#   bench     every Bench*Test, Tour*AppProof<digits>Test and Tour*IdleTest of app/src/test/…/human (engine render
#             length, play head, note takes, rename dialogs, Tout couper / ■, share, microphone, pads, amenées…), and
#             every class that carries a @KnownDefect anywhere else in the unit tests (audit « banc crédible » A.3:
#             ChallengeControllerTest today); the list is scripts/bench/selftest-attendus.py's;
#   charge    the amenées and the flags of each failure path again, every processor busy (PS_SELFTEST_LOAD spinners,
#             default: one per processor);
#   scripts   scripts/bench/test_ultra_bench.py (fuser, metrics, dashboard).
# Banc fiable 1.2: the verdict is read test by test from the JUnit results, not from Gradle's exit code. A red test
# forbids the lot unless it is in scripts/bench/selftest-quarantaine.txt (named in the stamp); every skipped test is
# listed with its reason in <lot>/selftest-resume.txt. Never green on 0 test run. Audit « banc crédible » A.4: a class
# skipped as a whole is red, and so is a skip that is not in scripts/bench/selftest-sauts-connus.txt. That list is
# bounded: only the seat entry point `drive` of a class inheriting HumanTester may be there (selftest-attendus.py).
# T12-89: longer than one call of the tester's shell (10 min). A run that was cut goes on where it stopped when the SAME
# command is called again: each finished step (a script test, a Gradle pass, a part of the long « banc » pass) is kept in
# <lot>/.selftest-reprise/ and said « reprise : … ». Kept only for the same commit, the same working files (docs/ too)
# and, for a pass, the same arguments and seats' profiles and untouched results. A red seen before the cut stays red. A
# verdict, green or red, ends the run: the next call starts from nothing.
set -euo pipefail
# Lot BANC-COMPO-2: the launch scripts' own cases (seconds, no Gradle: a stub gradlew/gradle-file.sh in a toy copy).
#   scripts/bench/selftest.sh --cas   -> those cases only.
#   B2 « Le banc accepte un chemin relatif. »: real-projects.sh hands Gradle absolute tool paths when TOOLS is relative.
#   B3 « Le rejeu se lance avec le self-test déjà fait. »: human-replay.sh starts on the source lot's green stamp.
cas_scripts() {
  local root toy rc=0 out
  root="$(cd "$(dirname "$0")/../.." && pwd)"
  toy="$(mktemp -d)"
  trap 'rm -rf "$toy"' RETURN
  # B2: a toy root with the real script and a gradlew that writes its arguments.
  mkdir -p "$toy/b2/scripts" "$toy/b2/app/src/test/resources/real-projects" "$toy/b2/outils" "$toy/b2/ailleurs"
  cp "$root/scripts/real-projects.sh" "$toy/b2/scripts/"
  printf '#!/usr/bin/env bash\nprintf "%%s\\n" "$@" > "%s/b2/gradle-args.txt"\n' "$toy" > "$toy/b2/gradlew"
  chmod +x "$toy/b2/gradlew"
  if (cd "$toy/b2/ailleurs" && TOOLS=../outils bash ../scripts/real-projects.sh --out "$toy/b2/sortie") >/dev/null 2>&1 \
      && grep -qx -- "-Preal.live=$toy/b2/outils/ps_live" "$toy/b2/gradle-args.txt" \
      && grep -qx -- "-Preal.render=$toy/b2/outils/ps_render" "$toy/b2/gradle-args.txt"; then :
  else echo "cas B2 rouge : TOOLS relatif non normalisé ($(grep -- '-Preal.live' "$toy/b2/gradle-args.txt" 2>/dev/null))" >&2; rc=1; fi
  # B3: a played lot (seat a, screen-1.txt) whose stamp tampon.sh accepts, and a stub Gradle queue that writes the verdict.
  mkdir -p "$toy/b3/scripts/bench" "$toy/b3/lot/a"
  cp "$root/scripts/human-replay.sh" "$root/scripts/human-tester.sh" "$toy/b3/scripts/"
  printf 'lang=fr\n' > "$toy/b3/lot/a/start.txt"; printf 'ecran\n' > "$toy/b3/lot/a/screen-1.txt"
  printf '#!/usr/bin/env bash\n[ "$1" = verifie ] && [ "$(cd "$2" && pwd)" = "%s/b3/lot" ] || { echo "tampon : aucun selftest.ok dans $2" >&2; exit 1; }\n' "$toy" \
    > "$toy/b3/scripts/bench/tampon.sh"
  printf 'import sys\n' > "$toy/b3/scripts/bench/sortie-de-siege.py"; printf 'import sys\n' > "$toy/b3/scripts/bench/seat-metrics.py"
  printf '#!/usr/bin/env bash\nfor a in "$@"; do case "$a" in -Phuman.dir=*) d="${a#-Phuman.dir=}";; esac; done\necho reproduit > "$d/a/rejeu.txt"\n' \
    > "$toy/b3/scripts/bench/gradle-file.sh"
  chmod +x "$toy/b3/scripts/bench/"*.sh "$toy/b3/scripts/"*.sh
  out="$(env -u PS_SKIP_SELFTEST bash "$toy/b3/scripts/human-replay.sh" "$toy/b3/lot/a" 1 2>&1 || true)"
  [ "$out" = reproduit ] || { echo "cas B3 rouge : le rejeu ne part pas sur le tampon du lot source ($out)" >&2; rc=1; }
  # B3, the other side: a folder whose seats are not all replays of one stamped lot keeps the refusal.
  mkdir -p "$toy/b3/autre/a"; printf 'lang=fr\n' > "$toy/b3/autre/a/start.txt"
  if (cd "$toy/b3" && bash scripts/human-tester.sh "$toy/b3/autre") >/dev/null 2>&1; then
    echo "cas B3 rouge : un lot sans tampon a démarré" >&2; rc=1; fi
  # B3, review: a hand-made seat that names the stamped seat but changes its options (or goes on live) keeps the refusal.
  mkdir -p "$toy/b3/fait-main/a"; printf 'lang=en\nrejeu=%s\nrejeu.n=1\n' "$toy/b3/lot/a" > "$toy/b3/fait-main/a/start.txt"
  if (cd "$toy/b3" && bash scripts/human-tester.sh "$toy/b3/fait-main") >/dev/null 2>&1; then
    echo "cas B3 rouge : un siège fait main (autres options) a démarré sur le tampon du lot rejoué" >&2; rc=1; fi
  mkdir -p "$toy/b3/puis/a"; printf 'lang=fr\nrejeu=%s\nrejeu.n=1\nrejeu.puis=main\n' "$toy/b3/lot/a" > "$toy/b3/puis/a/start.txt"
  if (cd "$toy/b3" && bash scripts/human-tester.sh "$toy/b3/puis") >/dev/null 2>&1; then
    echo "cas B3 rouge : un rejeu qui passe la main a démarré sur le tampon du lot rejoué" >&2; rc=1; fi
  rm -rf "$toy"
  # A RETURN trap outlives its function: left here, it ran again when the caller returned, on a $toy that was gone.
  trap - RETURN
  [ "$rc" -eq 0 ] && echo "cas des scripts : verts"
  return "$rc"
}
if [ "${1:-}" = "--cas" ]; then cas_scripts; exit; fi
# Lot REP-BANC-REJEUX: the stamp names the folders it covers, « dossier: <sha256> <name> » for each folder of the lot with
# a start.txt: that file and its gestures (cmd-*.txt, oracle.txt), names and contents. rejeu-defauts.sh reads them again
# before and after each batch (the « sieges: » line covers the start.txt's contents only, not the names nor the gestures).
#   scripts/bench/selftest.sh --dossiers <lot folder>   -> those lines only
folders() {
  local st
  for st in "$1"/*/start.txt; do
    [ -f "$st" ] || continue
    (cd "$(dirname "$st")" && printf 'dossier: %s %s\n' "$(for f in start.txt oracle.txt cmd-*.txt; do
      [ ! -f "$f" ] || sha256sum "$f"; done | sha256sum | cut -d' ' -f1)" "${PWD##*/}")
  done
}
if [ "${1:-}" = "--dossiers" ]; then folders "$(cd "${2:?usage: scripts/bench/selftest.sh --dossiers <lot folder>}" && pwd)"; exit; fi
lot="$(cd "${1:?usage: scripts/bench/selftest.sh <lot folder>}" && pwd)"
cd "$(dirname "$0")/../.."
fail() { echo "SELFTEST ROUGE : $*" >&2; rm -f "$lot/selftest.ok"; exit 1; }
# T12-89: one self-test at a time on a lot (a call the shell sent to the background still runs: two would mix their results).
busy="$lot/.selftest-en-cours"
other="$(cat "$busy" 2>/dev/null || true)"
if [ -n "$other" ] && tr '\0' ' ' 2>/dev/null < "/proc/$other/cmdline" | grep -F 'selftest.sh' >/dev/null; then
  echo "SELFTEST ROUGE : un self-test tourne déjà pour ce lot (processus $other) : attendre sa fin, puis relancer s'il a été coupé" >&2
  exit 1
fi
echo "$$" > "$busy"
trap 'rm -f "$busy"' EXIT
# External audit: an old stamp never outlives a new run (whatever stops it); the code is fingerprinted BEFORE the tests
# and again after: a change made while they ran is never stamped as tested.
rm -f "$lot/selftest.ok"
scripts/bench/tampon.sh empreinte > "$lot/selftest-empreinte.txt"
# Audit « banc crédible » 2, P3: the code tested, named in the summary (the judge reads a summary of THIS code only).
scripts/bench/tampon.sh code > "$lot/selftest-code.txt"
folders "$lot" > "$lot/selftest-dossiers.txt"
# T12-89: what the kept steps were played on; anything else starts again. The lot's own files aside (a lot may lie in docs/).
resume_dir="$lot/.selftest-reprise"
work_tree() {
  local idx rc=0 aside=()
  case "$lot" in "$PWD"/*) git check-ignore -q "$lot" || aside=(":!${lot#"$PWD"/}") ;; esac
  idx="$(mktemp -u)"
  { GIT_INDEX_FILE="$idx" git add -A -- . "${aside[@]}" >/dev/null 2>&1 && GIT_INDEX_FILE="$idx" git write-tree; } || rc=1
  rm -f "$idx"
  return "$rc"
}
played_on="$(cat "$lot/selftest-empreinte.txt"; work_tree)" || fail "l'arbre de travail ne se lit pas (git)"
if [ "$(cat "$resume_dir/cle" 2>/dev/null || true)" != "$played_on" ]; then
  rm -rf "$resume_dir" "$lot/junit"
  mkdir -p "$resume_dir"
  printf '%s\n' "$played_on" > "$resume_dir/cle"
  : > "$lot/selftest-scripts.log"
fi

free_gb=$(df -BG --output=avail / | tail -1 | tr -dc 0-9)
[ "$free_gb" -ge 2 ] || fail "disque : ${free_gb} Go libres (< 2)"
# PLAN-RESTE 5.12 (control 14): the machine, checked and written in the summary. Memory ≥ 4 GB available; at most one
# Gradle daemon; orphans = Gradle test workers whose parent is init (PPID 1) only: a live lot's 4 forks are not orphans.
mem_gb=$(awk '/MemAvailable/ {printf "%d", $2 / 1048576}' /proc/meminfo)
[ "$mem_gb" -ge 4 ] || fail "mémoire : ${mem_gb} Go disponibles (< 4)"
daemons=$(pgrep -fc 'GradleDaemon' || true)
[ "${daemons:-0}" -le 1 ] || fail "démons Gradle : $daemons (1 au plus)"
orphans=$(ps -eo ppid=,args= | awk '$1 == 1 && /GradleWorkerMain/' | wc -l)
[ "$orphans" -eq 0 ] || fail "workers Gradle orphelins : $orphans (pkill -f GradleWorkerMain)"
machine="machine : ${free_gb} Go disque, ${mem_gb} Go mémoire, ${daemons:-0} démon(s), 0 orphelin"

# One test of the bench's scripts, once a run (T12-89): « script_test <what> <command…> ».
script_test() {
  local what="$1" mark; shift
  mark="$resume_dir/$(printf '%s' "$*" | tr -c 'A-Za-z0-9_' '-')"
  if [ -f "$mark" ]; then echo "reprise : $what, déjà vert avant la coupure"; return; fi
  "$@" >>"$lot/selftest-scripts.log" 2>&1 || { rm -rf "$resume_dir"; fail "$what (voir $lot/selftest-scripts.log)"; }
  : > "$mark"
}
script_test "scripts du banc" python3 -I scripts/bench/test_ultra_bench.py
[ ! -f scripts/human-replay.sh ] || script_test "scripts du banc, cas des scripts de lancement" cas_scripts
[ ! -f scripts/bench/test_portail3.py ] || script_test "scripts du banc, portail3" python3 -I scripts/bench/test_portail3.py
[ ! -f scripts/bench/test_stable.py ] || script_test "scripts du banc, ci-rouge" python3 -I scripts/bench/test_stable.py
[ ! -f scripts/bench/test_portail4.py ] || script_test "scripts du banc, portail4" python3 -I scripts/bench/test_portail4.py
[ ! -f scripts/bench/test_constate.py ] || script_test "scripts du banc, constate" python3 -I scripts/bench/test_constate.py
[ ! -f scripts/bench/test_plan_couvre.py ] || script_test "scripts du banc, plan-couvre" python3 -I scripts/bench/test_plan_couvre.py
[ ! -f scripts/bench/test_porte_paquet.py ] || script_test "scripts du banc, porte-paquet" python3 -I scripts/bench/test_porte_paquet.py
[ ! -f scripts/bench/test_fusion_bases.py ] || script_test "scripts du banc, portail à deux ancêtres" python3 -I scripts/bench/test_fusion_bases.py
[ ! -f scripts/bench/test_ci_rouge_relances.py ] || script_test "scripts du banc, ci-rouge et relances" python3 -I scripts/bench/test_ci_rouge_relances.py
[ ! -f scripts/bench/test_verifie_fiches.py ] || script_test "scripts du banc, fiches" python3 -I scripts/bench/test_verifie_fiches.py
[ ! -f scripts/bench/test_live_bench_report.py ] || script_test "scripts du banc, rapport d'écoute" python3 -I scripts/bench/test_live_bench_report.py
[ ! -f scripts/bench/test_seat_exports.py ] || script_test "scripts du banc, exports des sièges" python3 -I scripts/bench/test_seat_exports.py
[ ! -f scripts/bench/test_audit_emulator.py ] || script_test "scripts du banc, premier lancement" python3 -I scripts/bench/test_audit_emulator.py
# Tour 11 (T11-B) guards: integration merges, open lots, intended judge gaps, closed verdicts (seconds each).
[ ! -f scripts/bench/test_garde_integration.sh ] || script_test "scripts du banc, garde-intégration" bash scripts/bench/test_garde_integration.sh
[ ! -f scripts/bench/test_lots_ouverts.sh ] || script_test "scripts du banc, lots ouverts" bash scripts/bench/test_lots_ouverts.sh
[ ! -f scripts/bench/test_juge_voulus.py ] || script_test "scripts du banc, juge voulus" python3 -I scripts/bench/test_juge_voulus.py
[ ! -f scripts/bench/test_verdicts_fermes.py ] || script_test "scripts du banc, verdicts fermés" python3 -I scripts/bench/test_verdicts_fermes.py
# Lot REP-BANC-REJEUX: the replays behind one self-test, and the stamps they refuse (≈ 30 s, a stand-in for Gradle).
[ ! -f scripts/bench/test_rejeu_defauts.sh ] || script_test "scripts du banc, rejeux" bash scripts/bench/test_rejeu_defauts.sh
# SELF-REL (tour 11): the release-signing gate on toy promise files (≈ 75 s, Gradle offline).
[ ! -f scripts/bench/test_release_demandee.sh ] || script_test "scripts du banc, release demandée" bash scripts/bench/test_release_demandee.sh
# test_pre_vol.sh (≈ 6 min) is not played here: its place is the CI « Quick checks », through pre-vol.sh --ci --rapide
# (run_bare, a brand new runner), and every pre-vol.sh by hand; scripts/bench/test_selftest_couvre.sh keeps it so.

junit="$lot/junit"
mkdir -p "$junit"
# Banc fiable 1.2: the rename tests run in a Gradle run (a JVM) of their own: alone they pass 8 times out of 8, among
# the Bench* tests they went red 3 times out of 5 (state left by an earlier test; culprit still to find, journal 1.2).
# Review of session 1: a run that produced nothing must not read as green: every test class of the patterns is expected
# (read from the sources), and a Gradle that failed with no red test in its results is red.
# PLAN-RESTE 4.5: Tour3NameFieldIdleTest (the name fields alone) runs with the rename tests: every Tour*IdleTest; and
# Tour5AppProof2Test (its name ends in AppProof2Test) was neither expected nor run until banc45.
# Audit « banc crédible » A.3: the list is read by selftest-attendus.py (« pass class »): a @KnownDefect guard outside
# human/ (ChallengeControllerTest) is expected and run too, in a pass of its own (« defauts »).
python3 -I scripts/bench/selftest-attendus.py > "$lot/selftest-passes.txt"
awk '{n = split($2, p, "."); print p[n]}' "$lot/selftest-passes.txt" | sort -u > "$lot/selftest-attendus.txt"
# Review of lot 1: the list of known skips is bounded (a seat's `drive` only): any other entry forbids the lot.
python3 -I scripts/bench/selftest-attendus.py --sauts-connus scripts/bench/selftest-sauts-connus.txt > "$lot/selftest-sauts-refuses.txt" \
  || fail "liste des sauts connus hors borne : $(tr '\n' ' ' < "$lot/selftest-sauts-refuses.txt")"
# The sha256 of a pass's results, names and contents.
results_sum() { (cd "$junit/$1" && find . -type f -name '*.xml' | LC_ALL=C sort | while read -r f; do echo "$f"; cat "$f"; done) | sha256sum | cut -d' ' -f1; }
run_tests() {
  # PLAN-RESTE 4.3: each pass writes its XML straight into $junit/<pass>/ (never the shared build/test-results that
  # another self-test may wipe between its Gradle run and its copy).
  # T12-89: a pass that ended (its results written) before a cut is not played again; its red, if any, is kept too.
  local name="$1" mark="$resume_dir/passe-$1" asked rc=0; shift
  asked="$(printf '%s\n' "$@"; [ ! -f "$lot/selftest-profils.txt" ] || [[ "$*" != *bench.profiles* ]] || cat "$lot/selftest-profils.txt")"
  if [ -f "$mark" ] && [ -d "$junit/$name" ] && [ "$(tail -n +3 "$mark")" = "$asked" ] && [ "$(sed -n 1p "$mark")" = "$(results_sum "$name")" ]; then
    echo "reprise : passe $name, déjà jouée avant la coupure"
    [ "$(sed -n 2p "$mark")" = 0 ] || echo "$name" >> "$lot/selftest-gradle-echecs.txt"
    return
  fi
  rm -rf "$mark" "${junit:?}/$name"
  mkdir -p "$junit/$name"
  PS_GRADLE_LOG="$lot/selftest-gradle-$name.log" scripts/bench/gradle-file.sh :app:testDebugUnitTest "$@" \
      "-Ptest.results.dir=$junit/$name" --rerun --continue >/dev/null || rc=$?
  [ "$rc" -eq 0 ] || echo "$name" >> "$lot/selftest-gradle-echecs.txt"
  # Without results (a Gradle stopped by the cut, a compilation that failed) nothing is kept.
  if [ -n "$(find "$junit/$name" -name '*.xml' -print -quit)" ]; then
    { results_sum "$name"; echo "$rc"; printf '%s\n' "$asked"; } > "$mark.neuf"
    mv "$mark.neuf" "$mark"
  fi
}
rm -f "$lot/selftest-gradle-echecs.txt"
# Banc fiable 3.2 (control 13): the amenées are checked on the profiles of THIS lot's seats (their start.txt, the
# bench's own keys), not only on round 1's ten; tour 9: a seat's own tutorial anchor (amenee=tuto:…) on its profile too.
profiles=()
for st in "$lot"/*/start.txt; do
  [ -f "$st" ] || continue
  line="$({ grep -E '^(lang|device|font|mode|main|lit|theme)=|^amenee=tuto:' "$st" || true; } | tr '\n' ' ' | sed 's/ *$//')"
  [ -n "$line" ] && profiles+=("$line")
done
rm -f "$lot/selftest-profils.txt"
profile_arg=()
if [ ${#profiles[@]} -gt 0 ]; then
  printf '%s\n' "${profiles[@]}" | sort -u > "$lot/selftest-profils.txt"
  profile_arg=("-Pbench.profiles=$lot/selftest-profils.txt")
fi
# T12-89: Gradle writes a pass's results at its end only, and this pass is longer than the shell's limit: played in parts
# (banc, banc-2, …) of a few classes each, so that a run cut again and again still goes forward.
mapfile -t bench_classes < <(awk '$1 == "banc" {print $2}' "$lot/selftest-passes.txt")
part_size=8
for ((i = 0; i < ${#bench_classes[@]}; i += part_size)); do
  part=banc; [ "$i" -eq 0 ] || part="banc-$((i / part_size + 1))"
  part_args=()
  for cls in "${bench_classes[@]:i:part_size}"; do part_args+=(--tests "$cls"); done
  run_tests "$part" "${profile_arg[@]}" "${part_args[@]}"
done
run_tests renommage --tests 'com.pocketstudio.app.human.Tour*IdleTest'
# Tour 9, banc A: the amenées once more with every processor busy, as when a whole round of seats shares the machine
# (the refusal « les chapitres n'est jamais venu » of seats t9-16 and t9-38 only showed under load). The spinners are
# this script's own children: stopped as soon as the pass ends, and by the trap whatever stops the script.
spinners=()
stop_load() { [ ${#spinners[@]} -eq 0 ] || kill "${spinners[@]}" 2>/dev/null || true; spinners=(); }
trap 'stop_load; rm -f "$busy"' EXIT
# T12-89: no trap runs on a kill -9 (the shell's limit): each spinner looks for this script itself, and ends with it.
for _ in $(seq "${PS_SELFTEST_LOAD:-$(nproc)}"); do
  ( trap - EXIT; while [ -d "/proc/$$" ]; do for ((k = 0; k < 20000; k++)); do :; done; done ) & spinners+=($!)
done
run_tests charge "${profile_arg[@]}" --tests 'com.pocketstudio.app.human.BenchAmenee*' --tests 'com.pocketstudio.app.human.BenchFlagPathsTest'
stop_load
defect_args=()
while read -r pass cls; do
  [ "$pass" = defauts ] && defect_args+=(--tests "$cls")
done < "$lot/selftest-passes.txt"
if [ ${#defect_args[@]} -gt 0 ]; then
  run_tests defauts "${defect_args[@]}"
fi

verdict_ok=0
# T12-89: every pass has its results: the run is over, the next call starts from nothing (whatever the verdict).
rm -rf "$resume_dir"
python3 -I scripts/bench/selftest-verdict.py "$junit" scripts/bench/selftest-quarantaine.txt "$lot/selftest-resume.txt" \
    "$lot/selftest-attendus.txt" "$lot/selftest-gradle-echecs.txt" scripts/bench/selftest-sauts-connus.txt || verdict_ok=1
echo "$machine" >> "$lot/selftest-resume.txt"
echo "code testé : $(cat "$lot/selftest-code.txt")" >> "$lot/selftest-resume.txt"
# Audit « banc crédible » A.10: the judge of the work reads THIS run's summary (a guard is green only when named
# there). Its gaps are the memory's (verdicts.tsv, the journal, the pairs), not the bench's: written in
# <lot>/selftest-chantier.txt and counted here, they do not forbid the lot, and a red
# self-test shows them too (P3: unstamped, its summary is refused and no guard is green in it).
judge() {
  python3 -I scripts/bench/verifie-chantier.py --resume "$lot/selftest-resume.txt" > "$lot/selftest-chantier.txt" 2>&1 || true
  echo "Juge du chantier : $(tail -1 "$lot/selftest-chantier.txt") ($lot/selftest-chantier.txt)"
}
[ "$verdict_ok" -eq 0 ] || { python3 -I scripts/bench/verifie-chantier.py --resume "$lot/selftest-resume.txt" > "$lot/selftest-chantier.txt" 2>&1 || true
  fail "tests du banc (voir $lot/selftest-resume.txt et $lot/selftest-gradle-*.log)"; }

mapfile -t held < <(sed -n 's/^quarantaine rouge : \([^ ]*\) :.*/\1/p' "$lot/selftest-resume.txt")
[ "$(scripts/bench/tampon.sh empreinte)" = "$(cat "$lot/selftest-empreinte.txt")" ] || fail "le code a changé pendant le selftest : relancer"
scripts/bench/tampon.sh ecris "$lot" "$lot/selftest-empreinte.txt" "${held[@]}" || fail "tampon refusé"
# The folders as they were when this command started: one changed while it ran is not named as it is now.
cat "$lot/selftest-dossiers.txt" >> "$lot/selftest.ok"
# The judge after the stamp: the summary it reads is sealed for this code.
judge
echo "Selftest vert : $lot/selftest.ok ($(head -1 "$lot/selftest-resume.txt"))"
