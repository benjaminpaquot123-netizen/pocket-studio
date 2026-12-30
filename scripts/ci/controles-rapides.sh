#!/usr/bin/env bash
# The CI's bench tests and pre-flight, in one list (lot « file-rapide », Réglages 3 and 5).
#   scripts/ci/controles-rapides.sh               the whole list
#   scripts/ci/controles-rapides.sh --part i/n    one part of it (n: PARTS below)
# The job « Bench tests and pre-flight » of .github/workflows/ci.yml runs this file and nothing else, in every scope of
# the CI, beside the long jobs and no longer before them: one machine per part (lot « rep-banc-marge »: the whole list
# took 12 minutes, and 15 on a slow machine). scripts/bench/entree-paquet.sh runs the very same file, whole, before
# it launches a packet's CI: what is red here in the CI is red there first, on the same list (three packets were red
# on a check the local pre-flight did not play, docs/audits/ultra/tour-9-file-rapide-rapport.md).
# A new quick check is one line here, inside one of the parts (the shortest), never a step in the workflow.
# scripts/ci/test_controles_parts.py is red when a check is in no part or in two. No Gradle, no engine build: minutes at
# most. A part that grows past 8 minutes is cut again: PARTS here, the matrix « part » in ci.yml.
# The marble guard reads its base in GARDE_MARBRE_BASE when the caller knows it (the CI: the pull request's base or
# the push before), else it finds it itself.
set -euo pipefail
cd "$(dirname "$0")/../.."

PARTS=2
only="" name="controles-rapides"
if [ $# -gt 0 ]; then
  if [ $# -ne 2 ] || [ "$1" != --part ] || ! [[ "$2" =~ ^([1-9])/$PARTS$ ]] || [ "${BASH_REMATCH[1]}" -gt "$PARTS" ]; then
    echo "usage : ${0##*/} [--part i/$PARTS]" >&2
    exit 2
  fi
  only="${BASH_REMATCH[1]}" name="controles-rapides, partie $2"
fi
part() { [ -z "$only" ] || [ "$only" = "$1" ]; }   # <i>: is this part played? Without argument, all are.

# The bench's « regarde » (scripts/human-act.py) draws with Pillow; -I only sees the system packages. The workflow's
# own rules (garde-workflow.py) read it with PyYAML (system package too). Installed on a CI runner only.
if ! python3 -I -c 'import PIL, yaml' 2> /dev/null; then
  if [ -n "${CI:-}" ]; then
    sudo apt-get update -qq && sudo apt-get install -y -qq --no-install-recommends python3-pil python3-yaml > /dev/null
  else
    echo "controles-rapides : python3-pil et python3-yaml manquent (sudo apt-get install python3-pil python3-yaml)" >&2
    exit 2
  fi
fi

if part 1; then
  scripts/bench/pre-vol.sh --ci --rapide
fi

if part 2; then
  # The unit tests' shards (lot « ci-rapide »): the split and its check, on toy classes.
  python3 -I scripts/ci/shards.py selftest
  # The permanent rule: no job without a time limit or above 50 minutes, the tests stay in shards, the quick job stays quick.
  python3 -I scripts/ci/shards.py policy
  python3 -I scripts/ci/test_shards_policy.py
  python3 -I scripts/ci/test_shards.py
  # Lot « rep-banc-marge »: the parts of this very list together play each check once and only once.
  python3 -I scripts/ci/test_controles_parts.py
  # G14 (tour 11): no lock, log or JNI call in the engine's render path (CLAUDE.md « Thread audio »), and its test.
  python3 -I scripts/ci/audio-thread-lint.py
  python3 -I scripts/ci/test_audio_thread_lint.py
  # Lot « file-rapide »: the run's scope (no full CI for a text) and the queue's health meter.
  python3 -I scripts/ci/test_etendue.py
  python3 -I scripts/ci/test_sante_file.py
  # Réglage 3: the packet's entry by one command (refusals, pre-flight, CI, wait, one rerun, verdict, night), on a toy.
  python3 -I scripts/bench/test_entree_paquet.py
  # Lot « rep-banc-bases »: the portal and the pre-flight, really played: the review, the integration, the control seats.
  python3 -I scripts/bench/test_portes_bases.py
  # SELF-REL (tour 11): selftest.sh plays test_release_demandee.sh; test_pre_vol.sh keeps its place (pre-vol.sh).
  bash scripts/bench/test_selftest_couvre.sh
  # The cross-cutting guard's own test (lot « rep-banc-restes »): what it plays, and what the pre-flight asks of it.
  bash scripts/bench/test_garde_transverse.sh
  # Lot « rep-banc-restes-2 »: a head not pushed yet in this very list, and the Gradle launcher's watch on silent tests.
  bash scripts/bench/test_controles_rapides.sh
  bash scripts/bench/test_gradle_file.sh
  # Lot « rep-banc-traces »: the judge compiles an expression once a run, and its verdicts stay the plain ones.
  python3 -I scripts/bench/test_juge_rapide.py
  # Lot L03 (docs/lots/L03.md) and lot « file-rapide »: the rules the workflow itself must keep (one check per defect).
  python3 -I scripts/ci/garde-workflow.py
  # G2 (tour 11): every first-parent merge of the integration this head holds is the portal's, or changes texts only.
  # After the tests above: it fetches the integration and deepens a shallow checkout.
  # FETCH-TETE: in a shallow checkout, a head that origin does not hold yet cannot be deepened from there. Said, then the
  # guard fetches from the last pushed commit under it, and reads this head with what came. A pushed head, a full history
  # and an origin that does not answer keep the plain check.
  unpushed() {
    local tips
    [ -z "${CI:-}" ] && [ "$(git rev-parse --is-shallow-repository)" = true ] || return 1
    [ -z "$(git for-each-ref --contains HEAD refs/remotes)" ] || return 1
    tips="$(git ls-remote -q origin 2> /dev/null)" && ! grep -q "^$(git rev-parse HEAD)" <<< "$tips"
  }
  under="$(if unpushed; then git rev-list --boundary HEAD --not --remotes | sed -n 's/^-//p' | sed -n 1p; fi)"
  if [ -n "$under" ]; then
    echo "controles-rapides : tête non poussée ($(git rev-parse --short HEAD)) : la garde de l'intégration part du dernier commit poussé ($(git rev-parse --short "$under")) ; la CI la rejouera sur la tête poussée"
    scripts/bench/garde-integration.sh --fetch "$under"
    scripts/bench/garde-integration.sh || { rc=$?; [ "$rc" = 2 ] || exit "$rc"; echo "controles-rapides : tête non poussée : garde de l'intégration non jouée sur elle"; }
  else
    scripts/bench/garde-integration.sh --fetch
  fi
  # Réglage 2, « garde du marbre » (docs/REGLES-CHEF.md): a line of CLAUDE.md or docs/REGLES-CHEF.md removed or changed
  # needs, in the same push, a line added to docs/DECISIONS.md that quotes the old text. After the integration's fetch
  # above (its merge base is the push of a package branch).
  python3 -I scripts/ci/test_garde_marbre.py
  python3 -I scripts/ci/garde-marbre.py
fi

echo "$name : tout est vert"
