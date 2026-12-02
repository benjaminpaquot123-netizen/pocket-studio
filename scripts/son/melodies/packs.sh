#!/usr/bin/env bash
# Download the published sound packs into DIR (outside git), laid out the way
# scripts/live-bench.sh --packs expects them: DIR/<id>/pack.json + its files.
# Usage: packs.sh <dir> [--tag sons-packs-N ...] [--only id,id]
# A rerun downloads nothing that is already installed with the same sha256.
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"
ROOT="$(cd "$HERE/../../.." && pwd)"
[ $# -ge 1 ] || { echo "usage: packs.sh <dir> [--tag T]... [--only id,id]" >&2; exit 2; }
exec python3 -I "$HERE/_packs.py" --root "$ROOT" "$@"
