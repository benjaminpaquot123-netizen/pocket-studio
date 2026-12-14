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
check "selftest.sh writes where test_pre_vol.sh runs" \
  grep -Eq '^#.*test_pre_vol\.sh.*(pre-vol\.sh|Quick checks)' scripts/bench/selftest.sh
check "pre-vol.sh --ci (the CI quick job) still runs test_pre_vol.sh" \
  bash -c "grep -v '^[[:space:]]*#' scripts/bench/pre-vol.sh | grep -q 'bash scripts/bench/test_pre_vol.sh'"
check "the CI quick job still runs pre-vol.sh --ci --rapide" grep -q 'scripts/bench/pre-vol.sh --ci --rapide' .github/workflows/ci.yml
echo "selftest-couvre : $reds rouge(s)"
[ "$reds" -eq 0 ]
