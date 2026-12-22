#!/usr/bin/env bash
# Fast test (tour 11, SELF-REL): selftest.sh plays test_release_demandee.sh, and test_pre_vol.sh (≈ 6 min) has its
# place written (CI « Quick checks » through pre-vol.sh --ci --rapide). Seconds.
#   scripts/bench/test_selftest_couvre.sh
set -uo pipefail
cd "$(dirname "$0")/../.." || exit 2
reds=0
check() { # <label> <command…>
  local label="$1"; shift
  if "$@" > /dev/null 2>&1; then echo "vert  $label"; else reds=$((reds + 1)); echo "ROUGE $label"; fi
}
check "selftest.sh runs test_release_demandee.sh" \
  bash -c "grep -v '^[[:space:]]*#' scripts/bench/selftest.sh | grep -Eq 'bash scripts/bench/test_release_demandee\.sh'"
check "selftest.sh runs test_rejeu_defauts.sh" \
  bash -c "grep -v '^[[:space:]]*#' scripts/bench/selftest.sh | grep -Eq 'bash scripts/bench/test_rejeu_defauts\.sh'"
check "selftest.sh writes where test_pre_vol.sh runs" \
  grep -Eq '^#.*test_pre_vol\.sh.*(pre-vol\.sh|Quick checks)' scripts/bench/selftest.sh
check "pre-vol.sh --ci (the CI quick job) still runs test_pre_vol.sh" \
  bash -c "grep -v '^[[:space:]]*#' scripts/bench/pre-vol.sh | grep -q 'bash scripts/bench/test_pre_vol.sh'"
# Lot « file-rapide »: the CI plays the bench tests by one script (scripts/ci/controles-rapides.sh), which a packet's
# entry plays too; the pre-flight is one line of that script.
check "the CI still runs the bench tests' script" grep -q 'run: scripts/ci/controles-rapides.sh' .github/workflows/ci.yml
check "that script still runs pre-vol.sh --ci --rapide" \
  bash -c "grep -v '^[[:space:]]*#' scripts/ci/controles-rapides.sh | grep -q 'scripts/bench/pre-vol.sh --ci --rapide'"
# TESTS-JOUES (lot « rep-banc-restes »): a new test of the bench is played every time, by the self-test or by the CI's list.
played() { grep -Eq "^[^#]*(python3 -I|bash) $2([[:space:]]|\$)" "$1"; }
for t in test_fusion_bases.py test_ci_rouge_relances.py test_verifie_fiches.py; do
  check "selftest.sh runs $t" played scripts/bench/selftest.sh "scripts/bench/${t/./\\.}"
done
for t in scripts/ci/test_shards.py scripts/bench/test_garde_transverse.sh; do
  check "controles-rapides.sh runs $t" played scripts/ci/controles-rapides.sh "${t/./\\.}"
done
# TUYAU-CASSE: no verdict at random. « … | grep -q » (or « -m1 ») leaves at the first match, the writer dies of SIGPIPE and
# « pipefail » reads « found » as « missing »: write « | grep … > /dev/null » (it reads to the end) or « <<< ». The four
# scripts that decide an entry and the ones that read them; « $( … ) » in a message is not a verdict.
no_early_grep() { ! grep -nE '\|[[:space:]]*[ef]?grep[[:space:]]([^|]*[[:space:]])?(-[a-zA-Z]*[qm]|--quiet)' "$1" | grep -vE '^[0-9]+:[[:space:]]*#|"[^"]*\$\([^)]*grep -m1[^)]*\)' >&2; }
for f in pre-vol.sh fusion-equipes.sh selftest.sh ci-rouge.sh; do
  check "$f reads its pipes to the end" no_early_grep "scripts/bench/$f"
done
echo "selftest-couvre : $reds rouge(s)"
[ "$reds" -eq 0 ]
