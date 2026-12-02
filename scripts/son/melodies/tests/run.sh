#!/usr/bin/env bash
# Every check of the melody listening tools, plus the repository's no-audio guard.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../../../.." && pwd)"
cd "$ROOT"
python3 -m pytest -q scripts/son/melodies/tests
(cd scripts/packs/tests && python3 -m pytest -q test_no_audio_in_git.py)
links="$(git ls-files -s scripts/son/melodies docs/sons/melodies | awk '$1 == "120000"')"
[ -z "$links" ] || { echo "lien symbolique commité : $links" >&2; exit 1; }
echo "tests des outils d'écoute : verts"
