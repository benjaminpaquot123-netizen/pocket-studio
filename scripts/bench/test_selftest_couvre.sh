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
  bash -c "grep -v '^[[:space:]]*#' scripts/bench/selftest.sh | grep -E 'bash scripts/bench/test_release_demandee\.sh' > /dev/null"
check "selftest.sh runs test_rejeu_defauts.sh" \
  bash -c "grep -v '^[[:space:]]*#' scripts/bench/selftest.sh | grep -E 'bash scripts/bench/test_rejeu_defauts\.sh' > /dev/null"
check "selftest.sh writes where test_pre_vol.sh runs" \
  grep -Eq '^#.*test_pre_vol\.sh.*(pre-vol\.sh|Quick checks)' scripts/bench/selftest.sh
check "pre-vol.sh --ci (the CI quick job) still runs test_pre_vol.sh" \
  bash -c "grep -v '^[[:space:]]*#' scripts/bench/pre-vol.sh | grep 'bash scripts/bench/test_pre_vol.sh' > /dev/null"
# Lot « file-rapide »: the CI plays the bench tests by one script (scripts/ci/controles-rapides.sh), which a packet's
# entry plays too; the pre-flight is one line of that script.
check "the CI still runs the bench tests' script" grep -q 'run: scripts/ci/controles-rapides.sh' .github/workflows/ci.yml
check "that script still runs pre-vol.sh --ci --rapide" \
  bash -c "grep -v '^[[:space:]]*#' scripts/ci/controles-rapides.sh | grep 'scripts/bench/pre-vol.sh --ci --rapide' > /dev/null"
# TESTS-JOUES (lot « rep-banc-restes »): a new test of the bench is played every time, by the self-test or by the CI's list.
played() { grep -Eq "^[^#]*(python3 -I|bash) $2([[:space:]]|\$)" "$1"; }
for t in test_fusion_bases.py test_ci_rouge_relances.py test_verifie_fiches.py; do
  check "selftest.sh runs $t" played scripts/bench/selftest.sh "scripts/bench/${t/./\\.}"
done
for t in scripts/ci/test_shards.py scripts/bench/test_garde_transverse.sh scripts/bench/test_controles_rapides.sh scripts/bench/test_gradle_file.sh; do
  check "controles-rapides.sh runs $t" played scripts/ci/controles-rapides.sh "${t/./\\.}"
done
# TUYAU-CASSE, TUYAU-SUITE: no verdict at random. « … | grep -q » (or « -m1 ») leaves at the first match, the writer dies of
# SIGPIPE and « pipefail » reads « found » as « missing »: write « | grep … > /dev/null » (it reads to the end) or « <<< ».
# Every script under pipefail of scripts/bench and scripts/ci, and the three release and engine ones beside them. A
# « $( … | grep -m1 … ) » gives a text, not a verdict: left alone. A function whose whole body is « grep -q '…' » reads a pipe too.
early_grep() { # <file>: its faulty lines, « number: line »; a pipe at the end of a line goes on with the next one
  awk '{ if (held == "") at = FNR; line = held $0 }
       line !~ /^[[:space:]]*#/ && line ~ /(\||\\)[[:space:]]*$/ { sub(/\\[[:space:]]*$/, "", line); held = line " "; next }
       { print at ": " line; held = "" }
       END { if (held != "") print at ": " held }' "$1" \
    | grep -vE '^[0-9]+:[[:space:]]*#' \
    | sed -E 's/\$\([^)]*grep -m1[^)]*\)//g' \
    | grep -E '(^|[^|])\|&?[[:space:]]*([{(][[:space:]]*)?(command[[:space:]]+|env[[:space:]]+|[A-Z_]+=[^[:space:]]*[[:space:]]+)*[ef]?grep[[:space:]]([^|]*[[:space:]])?(-[a-zA-Z]*[qm]|--quiet|--silent|--max-count)|\(\)[[:space:]]*\{[[:space:]]*[ef]?grep[[:space:]]+-[a-zA-Z]*q[a-zA-Z]*[[:space:]]+('"'[^']*'"'|"[^"]*")[[:space:]]*;'
}
no_early_grep() { ! early_grep "$1" >&2; }
# The rule's own proof, on planted lines (« G » is grep, else this file would refuse itself).
planted="$(mktemp)"; trap 'rm -f "$planted"' EXIT
plant() { printf '%s\n' "${1//G/grep}" > "$planted"; early_grep "$planted" > /dev/null; }
for bad in 'a | G -q x' 'a | G -Eqi x || b' 'a | G -E -q x' 'a | G --quiet x' 'a | G -m1 x && b' $'a |\n  G -q x' $'a \\\n  | G -q x' \
           'a | LC_ALL=C G -q x' 'a |& G -q x' "f() { G -Eqv '^x'; }"; do
  check "refused: ${bad//$'\n'/ ⏎ }" plant "$bad"
done
for good in 'a | G x > /dev/null' 'G -q x <<< "$a"' 'G -q x f || G -q y f' '# a | G -q x' 'b="$(a | G -m1 x)"' "f() { G -q 'x' \"\$1\"; }"; do
  if plant "$good"; then reds=$((reds + 1)); echo "ROUGE accepted: $good"; else echo "vert  accepted: $good"; fi
done
seen=0
for f in scripts/bench/*.sh scripts/ci/*.sh scripts/check-jni.sh scripts/host-tests.sh scripts/local-release.sh; do
  grep -Eq '^[[:space:]]*set .*pipefail' "$f" || continue
  seen=$((seen + 1))
  if out="$(early_grep "$f")"; then reds=$((reds + 1)); echo "ROUGE $f does not read its pipes to the end:"; cut -c1-160 <<< "$out" | sed 's/^/      /'; fi
done
check "the pipes of every script under pipefail were read ($seen)" test "$seen" -ge 40
echo "selftest-couvre : $reds rouge(s)"
[ "$reds" -eq 0 ]
