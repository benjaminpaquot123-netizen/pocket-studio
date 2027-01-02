#!/usr/bin/env bash
# FETCH-TETE (lot « rep-banc-restes-2 »): scripts/ci/controles-rapides.sh on a head not pushed yet says so and plays all
# the rest; a pushed head keeps the very same check. A toy origin and shallow clones of it; the integration's guard is the
# real one (its freeze set to the toy's), every other check is a stand-in that writes its name. Seconds.
#   scripts/bench/test_controles_rapides.sh
set -uo pipefail
src="$(cd "$(dirname "$0")/../.." && pwd)"
t="$(mktemp -d)"
trap 'rm -rf "$t"' EXIT
export GIT_CONFIG_COUNT=1 GIT_CONFIG_KEY_0=push.negotiate GIT_CONFIG_VALUE_0=false
export GIT_AUTHOR_NAME=essai GIT_AUTHOR_EMAIL=essai@localhost GIT_COMMITTER_NAME=essai GIT_COMMITTER_EMAIL=essai@localhost PS_INTEGRATION=fx-int
unset CI GARDE_MARBRE_BASE
reds=0
at() { export GIT_AUTHOR_DATE="2026-12-$1T12:00:00Z" GIT_COMMITTER_DATE="2026-12-$1T12:00:00Z"; }
list="$src/scripts/ci/controles-rapides.sh"
git init -q -b fx-int "$t/work" && cd "$t/work" || exit 2
at 01; echo gel > a.txt && git add a.txt && git commit -q -m freeze && freeze="$(git rev-parse HEAD)"
mkdir -p scripts/ci scripts/bench
cp "$list" scripts/ci/
for f in $(grep -v '^#' "$list" | grep -oE 'scripts/(ci|bench)/[a-zA-Z0-9_.-]+\.(sh|py)' | sort -u); do
  case "$f" in
    */garde-integration.sh) sed "s/^depuis=.*/depuis=$freeze/" "$src/$f" > "$f" ;;
    *.py) printf 'print("joué %s")\n' "$f" > "$f" ;;
    *) printf '#!/usr/bin/env bash\necho "joué %s"\n' "$f" > "$f" ;;
  esac
done
chmod +x scripts/*/*.sh
at 02; git add scripts && git commit -q -m "the checks"
for n in 03 04 05; do at "$n"; echo "$n" >> a.txt && git commit -q -am "work of $n"; done
git checkout -q -b eq/lot && at 06 && echo lot > lot.txt && git add lot.txt && git commit -q -m "the lot"
git checkout -q -b eq/hand fx-int~1 && at 06 && echo x > x.sh && git add x.sh && git commit -q -m "code by hand"
git checkout -q fx-int && git branch -q good && at 07 && git merge -q --no-ff -m "Merge by hand" eq/hand && git branch -q bad && git reset -q --hard good
git checkout -q -b eq/after-bad bad
git init -q --bare "$t/origin" && git -C "$t/origin" config uploadpack.allowAnySHA1InWant true && git push -q "$t/origin" fx-int eq/lot
git init -q --bare "$t/origin-bad" && git -C "$t/origin-bad" config uploadpack.allowAnySHA1InWant true && git push -q "$t/origin-bad" bad:fx-int eq/after-bad

play() { # <origin> <branch> <new commit: oui|non>: controles-rapides in a shallow clone; $out, $rc
  cd "$t" && rm -rf "$t/clone"
  git clone -q --depth 1 --branch "$2" "file://$t/$1" "$t/clone" && cd "$t/clone" || exit 2
  if [ "$3" = oui ]; then at 08; echo local > local.txt && git add local.txt && git commit -q -m "not pushed"; fi
  rc=0; out="$(scripts/ci/controles-rapides.sh 2>&1)" || rc=$?
}
expect() { # <label> <exit> <text wanted or -> <text not wanted or ->
  if [ "$rc" = "$2" ] && { [ "$3" = - ] || grep -q -- "$3" <<< "$out"; } && { [ "$4" = - ] || ! grep -q -- "$4" <<< "$out"; }; then echo "vert  $1"
  else reds=$((reds + 1)); echo "ROUGE $1: exit $rc (wanted $2)"; grep -v "^joué" <<< "$out" | sed "s/^/      /"; fi
}
play origin eq/lot non
expect "a pushed head: the guard as before, all green" 0 "tout est vert" "tête non poussée"
play origin eq/lot oui
expect "a head not pushed is said" 0 "tête non poussée" -
expect "a head not pushed: the checks after the guard are played" 0 "joué scripts/ci/garde-marbre.py" -
expect "a head not pushed: the integration it holds is still checked" 0 "garde-integration : .*\(portail\|rien à vérifier\)" "irrécupérable"
play origin-bad eq/after-bad non
expect "a pushed head that holds a merge by hand stays red" 1 - "tête non poussée"
play origin-bad eq/after-bad oui
expect "a head not pushed that holds a merge by hand is red too" 1 "tête non poussée" "tout est vert"
# An origin that does not answer is not « not pushed »: it stays red.
play origin eq/lot non; git remote set-url origin "file://$t/nowhere"
sed -i 's/sleep \$((attempt \* 5))/:/' scripts/bench/garde-integration.sh
rc=0; out="$(scripts/ci/controles-rapides.sh 2>&1)" || rc=$?
expect "an origin that does not answer stays red" 2 - "tout est vert"
[ "$reds" -eq 0 ] && echo "controles-rapides, head not pushed: all green" || echo "controles-rapides: $reds red"
exit $((reds > 0))
