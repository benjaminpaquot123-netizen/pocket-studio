#!/usr/bin/env bash
# Fast test of scripts/bench/garde-integration.sh (tour 11, G2) on a toy repository and its toy remote. Seconds.
#   scripts/bench/test_garde_integration.sh
# G2: every first-parent merge of the integration (after the freeze) is the portal's « Merge team … » or a « Portal
# traces … »; a hand merge turns « Quick checks » red. The head checked is the one CI runs on: a package head that
# contains the integration (the integration's tip it holds is its merge base with origin/<integration>).
set -uo pipefail
src="$(cd "$(dirname "$0")/../.." && pwd)"
t="$(mktemp -d)"
trap 'rm -rf "$t"' EXIT
export GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_NOSYSTEM=1
git init -q --bare -b int "$t/remote.git"
git -C "$t/remote.git" config uploadpack.allowFilter true
git init -q -b int "$t/w"
cd "$t/w" || exit 2
git config user.name essai; git config user.email essai@localhost; git config commit.gpgsign false
git remote add origin "$t/remote.git"
mkdir -p scripts/bench
cp "$src/scripts/bench/garde-integration.sh" scripts/bench/ 2> /dev/null || true
echo base > README.md
git add README.md && git add scripts/bench 2> /dev/null; git commit -q -m base
reds=0
work() { # <branch> <file>: one commit on a new branch from int
  git checkout -q -b "$1" int; echo "$1" >> "$2"; git add "$2"; git commit -q -m "work on $1"; git checkout -q int
}
merge() { git merge -q --no-ff -m "$2" "$1"; }
# Before the freeze: a hand merge is history, never checked.
work eq/old a.txt; merge eq/old "Merge branch 'eq/old'"
freeze="$(git rev-parse HEAD)"
work eq/tour-11-a a.txt; merge eq/tour-11-a "Merge team a of tour-11 (audit ultra)"
work eq/traces t.txt; merge eq/traces "Portal traces of the merge of a (tour-11)"
echo note > n.txt; git add n.txt; git commit -q -m "docs: log a"
good="$(git rev-parse HEAD)"
git push -q origin int
check() { # <label> <expected exit> <needle> <args…>
  local label="$1" want="$2" needle="$3" rc=0 out; shift 3
  out="$(PS_INTEGRATION=int scripts/bench/garde-integration.sh --depuis "$freeze" "$@" 2>&1)" || rc=$?
  if [ "$rc" -eq "$want" ] && printf '%s' "$out" | grep -qF -- "$needle"; then echo "vert  $label"
  else reds=$((reds + 1)); echo "ROUGE $label: exit $rc (want $want), output: $out"; fi
}
git fetch -q origin
check "portal merges and traces after the freeze pass" 0 "2 fusion(s)"
# A package head holding the integration (second parent): its own merges are not the integration's.
git checkout -q -b eq/paquet-x "$good"; echo p > p.txt; git add p.txt; git commit -q -m "lot x"
git merge -q --no-ff -m "Merge remote-tracking branch 'origin/int' into eq/paquet-x" int
check "a package's own merges are not checked" 0 "2 fusion(s)"
# Lot « file-rapide »: a hand merge that brings only texts (.md) is not a way around the portal, no code enters by
# it (runs 1132, 1144 and 1151 were red on the chef's own notes). It passes, named.
git checkout -q int
work eq/notes notes.md; merge eq/notes "docs: merge the notes of the day"
git push -q origin int
git fetch -q origin
check "a hand merge of texts only passes, named" 0 "textes seuls : "
check "a hand merge of texts only is counted" 0 "3 fusion(s)"
# Lot « file-rapide »: the entry of a package (the chef's merge after its green CI) passes without a pardon line when
# it names the package and its green CI, and the code after the merge is exactly the code of the package's head, the
# one that CI judged: the integration brought nothing but texts written meanwhile (run 1156 was red on 37a6ff466).
git checkout -q -b eq/paquet-z int; echo z > z.kt; git add z.kt; git commit -q -m "lot z"
git checkout -q int; echo log >> notes.md; git add notes.md; git commit -q -m "docs: log of the day"
merge eq/paquet-z "Merge package z $(git rev-parse --short eq/paquet-z) (CI 77 green) into integration [skip ci]"
git push -q origin int
git fetch -q origin
check "the entry of a package with its green CI passes, named" 0 "entrée de paquet : "
check "the entry of a package is counted" 0 "4 fusion(s)"
# A hand merge of a text and a code file: red, as any hand merge.
git checkout -q -b eq/mixed int; echo m >> notes.md; echo m >> code.kt; git add notes.md code.kt; git commit -q -m "notes and code"
git checkout -q int; merge eq/mixed "docs: merge notes, and a bit of code"
git push -q origin int
git fetch -q origin
check "a hand merge of a text and a code file is refused" 1 "docs: merge notes, and a bit of code"
# A merge that names a package and a green CI, on a package that did not hold the integration's code: the code after
# the merge is not the code its CI judged. Red, as any hand merge.
git checkout -q -b eq/paquet-w int; echo w > w.kt; git add w.kt; git commit -q -m "lot w"
git checkout -q int; echo c > c.kt; git add c.kt; git commit -q -m "code written on the integration meanwhile"
merge eq/paquet-w "Merge package w $(git rev-parse --short eq/paquet-w) (CI 78 green) into integration"
git push -q origin int
git fetch -q origin
check "a package entry whose code is not the package's head is refused" 1 "(CI 78 green) into integration"
# Review of the lot. Each case below is checked alone (--depuis its own parent), so an older refusal cannot hide it.
alone() { # <label> <expected exit> <needle>: the last merge of int, and nothing before it
  local keep="$freeze"
  git push -q origin int; git fetch -q origin
  freeze="$(git rev-parse int^1)"; check "$@"; freeze="$keep"
}
# The message of a package entry names the head it merges (the short sha of the merge's second parent): the green CI
# it cites is the one of the code that enters. A message that names another commit, or none, is refused.
git checkout -q -b eq/paquet-v int; echo v > v.kt; git add v.kt; git commit -q -m "lot v"; git checkout -q int
merge eq/paquet-v "Merge package v $(git rev-parse --short eq/paquet-z) (CI 79 green) into integration [skip ci]"
alone "a package entry that names another commit than the head it merges is refused" 1 "fusion(s) faite(s) à la main"
git checkout -q -b eq/paquet-u int; echo u > u.kt; git add u.kt; git commit -q -m "lot u"; git checkout -q int
merge eq/paquet-u "Merge package u (CI 80 green) into integration [skip ci]"
alone "a package entry that names no commit is refused" 1 "fusion(s) faite(s) à la main"
git checkout -q -b eq/paquet-t int; echo t > t.kt; git add t.kt; git commit -q -m "lot t"; git checkout -q int
merge eq/paquet-t "Merge package t $(git rev-parse --short eq/paquet-t) (CI 81 green) into integration [skip ci]"
alone "a package entry that names the head it merges passes" 0 "entrée de paquet : "
# Second review: a branch name that ends in digits (a date) must not hide the sha written after it.
git checkout -q -b eq/paquet-20261215 int; echo r > r.kt; git add r.kt; git commit -q -m "lot r"; git checkout -q int
merge eq/paquet-20261215 "Merge package eq/paquet-20261215 $(git rev-parse --short eq/paquet-20261215) (CI 83 green) into integration [skip ci]"
alone "a package entry whose branch name ends in a date still names its head" 0 "entrée de paquet : "
# A text is a .md at the root or under docs/. A .md that ships inside the app (or sits beside a script) is read by
# the app or by a test: a hand merge that brings one is refused as any hand merge.
mkdir -p app/src/main/assets
work eq/help app/src/main/assets/aide.md; merge eq/help "docs: merge the help page"
alone "a hand merge of a .md shipped inside the app is refused" 1 "fusion(s) faite(s) à la main"
git checkout -q -b eq/paquet-s int; echo s > s.kt; git add s.kt; git commit -q -m "lot s"
git checkout -q int; echo plus >> app/src/main/assets/aide.md; git add app/src/main/assets/aide.md; git commit -q -m "help page, on the integration"
merge eq/paquet-s "Merge package s $(git rev-parse --short eq/paquet-s) (CI 82 green) into integration [skip ci]"
alone "a package entry over a .md of the app written meanwhile is refused" 1 "fusion(s) faite(s) à la main"
# A hand merge on the integration: red, named.
git checkout -q int
work eq/hand h.txt; merge eq/hand "Merge branch 'eq/hand' into int"
git push -q origin int
git fetch -q origin
check "a hand merge on the integration is refused" 1 "Merge branch 'eq/hand' into int"
# A head that holds the bad merge (the integration merged into a package): red too.
git checkout -q -b eq/paquet-y eq/paquet-x
git merge -q --no-ff -m "Merge remote-tracking branch 'origin/int' into eq/paquet-y" int
check "a package head holding the hand merge is refused" 1 "Merge branch 'eq/hand' into int"
# A head that holds only the integration from before the hand merge: green (it does not hold it).
check "a head from before the hand merge passes" 0 "2 fusion(s)" eq/paquet-x
# A head from before the freeze: nothing to check.
check "a head from before the freeze passes" 0 "avant le gel" "$freeze~1"
# CI: a shallow checkout of one commit, --fetch brings the integration's commits (no file contents).
git push -q origin eq/paquet-y
git clone -q --depth 1 -b eq/paquet-y "file://$t/remote.git" "$t/ci"
cd "$t/ci" || exit 2
git config user.name essai; git config user.email essai@localhost
mkdir -p scripts/bench; cp "$t/w/scripts/bench/garde-integration.sh" scripts/bench/ 2> /dev/null
check "on a shallow CI checkout, --fetch finds the hand merge" 1 "Merge branch 'eq/hand' into int" --fetch
# CI on a later session whose integration branch is gone from origin: a warning, not a false red.
check "with --fetch, an integration branch gone from origin is a warning" 0 "AVERTISSEMENT" --fetch --integration nulle-part
cd "$t/w" || exit 2
# Without the integration branch on origin: a clear refusal, not a silent pass.
check "an integration branch missing on origin is refused" 2 "introuvable" --integration nulle-part
echo "garde-integration : $reds rouge(s)"
[ "$reds" -eq 0 ]
