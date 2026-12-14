#!/usr/bin/env bash
# Fast test of scripts/bench/lots-ouverts.sh (G3) on a toy repository. Seconds, no Gradle.
#   scripts/bench/test_lots_ouverts.sh
# Tour 11, LO-ABAND: an abandoned team branch is not an open lot. Abandoned = named in scripts/bench/lots-abandonnes.txt
# (« <branch> <date> <reason> »), or no commit for PS_LOTS_ABANDON_JOURS days (14 by default); the tool says which
# branches it leaves aside.
set -uo pipefail
src="$(cd "$(dirname "$0")/../.." && pwd)"
t="$(mktemp -d)"
trap 'rm -rf "$t"' EXIT
cd "$t" || exit 2
export GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_NOSYSTEM=1
git init -q -b fx-int .
git config user.name essai; git config user.email essai@localhost; git config commit.gpgsign false
mkdir -p scripts/bench src
cp "$src/scripts/bench/lots-ouverts.sh" scripts/bench/
echo base > README.md; echo k > src/keep.txt
git add README.md src/keep.txt scripts/bench/lots-ouverts.sh && git commit -q -m base
reds=0
lot() { # <zone> <date> <file> …
  local zone="$1" when="$2" f; shift 2
  git checkout -q -b "eq/tour-9-$zone" fx-int
  for f in "$@"; do echo "$zone" >> "$f"; git add "$f"; done
  GIT_COMMITTER_DATE="$when" GIT_AUTHOR_DATE="$when" git commit -q -m "work of $zone"
  git checkout -q fx-int
}
now="$(date -u +%Y-%m-%dT%H:%M:%SZ)"
old="$(date -u -d '30 days ago' +%Y-%m-%dT%H:%M:%SZ)"
check() { # <label> <expected exit> <needle> <args…>
  local label="$1" want="$2" needle="$3" rc=0 out; shift 3
  out="$(scripts/bench/lots-ouverts.sh "$@" 2>&1)" || rc=$?
  if [ "$rc" -eq "$want" ] && printf '%s' "$out" | grep -qF -- "$needle"; then echo "vert  $label"
  else reds=$((reds + 1)); echo "ROUGE $label: exit $rc (want $want), output: $out"; fi
}
lot a "$now" src/commun.txt
lot b "$now" src/commun.txt src/b.txt
check "two open lots on one file: refused" 1 "eq/tour-9-a et eq/tour-9-b" tour-9
# b named as abandoned: no longer an open lot.
printf '# Lots abandonnés\neq/tour-9-b 2026-12-01 remplacé par eq/tour-9-c\n' > scripts/bench/lots-abandonnes.txt
check "a branch named abandoned is not an open lot" 0 "eq/tour-9-b (abandonnée" tour-9
check "the file of an abandoned lot is free" 0 "fichiers libres" tour-9 --libres src/b.txt
rm scripts/bench/lots-abandonnes.txt
check "without the list, b is open again" 1 "eq/tour-9-a et eq/tour-9-b" tour-9
# A branch with no commit for 30 days: abandoned; with a longer delay asked, open.
git branch -q -D eq/tour-9-b
lot vieux "$old" src/commun.txt
check "a branch with no commit for 30 days is not an open lot" 0 "eq/tour-9-vieux (abandonnée" tour-9
PS_LOTS_ABANDON_JOURS=60 check "with 60 days asked, it is open" 1 "eq/tour-9-a et eq/tour-9-vieux" tour-9
# The pre-flight asks for one branch: an abandoned one asked explicitly still counts (it is the lot being checked).
check "the branch asked by --branche always counts" 1 "eq/tour-9-a et eq/tour-9-vieux" tour-9 --branche eq/tour-9-vieux
echo "lots-ouverts : $reds rouge(s)"
[ "$reds" -eq 0 ]
