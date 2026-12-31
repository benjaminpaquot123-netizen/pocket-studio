#!/usr/bin/env bash
# G12 (PLAN-TOUR-10 § 9.2): a release build outside CI needs a dated request from Benjamin in docs/PROMESSES.md.
# Runs the real Gradle check (:app:checkReleaseSigning, about 15 s a case) on toy promise files, through gradle-file.sh
# (its guard refuses a direct ./gradlew), with a log of its own for each case. A refusal counts only when Gradle says
# why (« demande datée de Benjamin »): gradle-file.sh also fails for a lack of memory or a frozen Gradle.
set -uo pipefail
cd "$(dirname "$0")/../.." || exit 2
T="$(mktemp -d)"; trap 'rm -rf "${T:?}"' EXIT
fails=0 n=0
today="$(date -u +%F)"; old="$(date -u -d '-30 days' +%F)"
printf '%s\n' "# promesses" "- [ ] $today Écoute groupée des sons" "- [x] $today APK release déjà envoyée" > "$T/none.md"
printf '%s\n' "# promesses" "- [ ] $old APK release pour Benjamin" > "$T/old.md"
printf '%s\n' "# promesses" "- [ ] $today APK release demandée par Benjamin (recette)" > "$T/asked.md"
check() { # <name> <want: refused|passes> <promises file> [env…]
  local name="$1" want="$2" file="$3" log; shift 3
  n=$((n + 1)); log="$T/gradle-$n.log"
  out="$(env -u CI -u GITHUB_ACTIONS PS_GRADLE_LOG="$log" PS_LOOK_SEC=5 "$@" \
    scripts/bench/gradle-file.sh --offline -q :app:checkReleaseSigning -PallowDebugSigning \
    -PpromessesFile="$file" 2>&1)"; rc=$?
  out="$out"$'\n'"$(cat "$log" 2>/dev/null)"
  if [ "$want" = refused ]; then
    if [ $rc -ne 0 ] && grep -q 'demande datée de Benjamin' <<< "$out"; then echo "vert  $name"; return; fi
  elif [ $rc -eq 0 ]; then echo "vert  $name"; return; fi
  echo "ROUGE $name (rc=$rc): $(grep -m3 -E 'refus|Release|error' <<< "$out")"; fails=$((fails + 1))
}
check "local release without a dated request: refused" refused "$T/none.md"
check "local release with a request a month old: refused" refused "$T/old.md"
check "local release with an open dated request: passes" passes "$T/asked.md"
check "CI release without any request: passes" passes "$T/none.md" CI=true
check "GitHub Actions release without any request: passes" passes "$T/none.md" GITHUB_ACTIONS=true
echo "test_release_demandee : $fails ROUGE"
[ $fails -eq 0 ]
