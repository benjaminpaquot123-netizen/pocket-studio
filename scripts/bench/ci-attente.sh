#!/usr/bin/env bash
# PLAN-TOUR-10 § 9.2, G8: one wait per batch, by program (the chief is woken by the end of a CI, never by a timer).
#   scripts/bench/ci-attente.sh <sha>
# Reads the « CI » workflow runs of the commit through the REST API (gh api, the same door as paquet-verifie.sh), every
# PS_CI_ATTENTE_PAUSE seconds (default 120), and at the FIRST final state (every run of the commit completed) plays
# scripts/bench/paquet-verifie.sh --tete <sha> and hands back its one line and its verdict.
# Exit: 0 the batch is green; 1 not green (paquet-verifie.sh says which job); 2 usage; 3 still running after
# PS_CI_ATTENTE_MAX minutes (default 90); 4 GitHub could not be read three times in a row.
# Run it in the background (run_in_background): its end is the chief's wake-up.
# Tests (scripts/bench/test_portail3.py, CiWait): PS_PAQUET_GH=<a fake gh>, PS_PAQUET_RACINE=<a toy repository>.
set -uo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
root="${PS_PAQUET_RACINE:-$(cd "$here/../.." && pwd)}"
sha="${1:-}"
[ -n "$sha" ] && [ $# -eq 1 ] || { echo "usage : ci-attente.sh <sha du commit poussé>" >&2; exit 2; }
sha="$(git -C "$root" rev-parse -q --verify "$sha^{commit}" 2>/dev/null || echo "$sha")"
pause="${PS_CI_ATTENTE_PAUSE:-120}"
max_s=$(( ${PS_CI_ATTENTE_MAX:-90} * 60 ))
gh="${PS_PAQUET_GH:-gh}"
repo="$(git -C "$root" remote get-url origin 2>/dev/null | sed -e 's#.*github\.com[:/]##' -e 's#\.git$##')"
[ -n "$repo" ] || { echo "ci-attente : pas de dépôt GitHub (remote origin)" >&2; exit 4; }

# The state of the « CI » runs of the commit: absent | en cours | fini.
state() {
  local json
  json="$("$gh" api "repos/$repo/actions/runs?head_sha=$sha&per_page=100" 2>/dev/null)" || return 1
  printf '%s' "$json" | python3 -I -c '
import json, sys
try:
    runs = [r for r in json.load(sys.stdin).get("workflow_runs", []) if r.get("name") == "CI"]
except ValueError:
    sys.exit(1)
if not runs:
    print("absent")
else:
    # Every run, not only the latest: a light run (scripts/ci/etendue.py) on the same head ends in two minutes, long
    # before the full one.
    print("fini" if all(r.get("status") == "completed" for r in runs) else "en cours")
'
}

start="$SECONDS"; unread=0
while :; do
  if s="$(state)"; then
    unread=0
    if [ "$s" = fini ]; then
      PS_PAQUET_RACINE="$root" bash "$here/paquet-verifie.sh" --tete "$sha"
      code=$?
      [ "$code" -eq 0 ] || exit 1
      exit 0
    fi
  else
    unread=$((unread + 1))
    [ "$unread" -lt 3 ] || { echo "ci-attente : GitHub illisible trois fois de suite (gh absent ou non connecté ?) : la CI de ${sha:0:9} n'est pas lue" >&2; exit 4; }
  fi
  if [ $((SECONDS - start)) -ge "$max_s" ]; then
    echo "ci-attente : la CI de ${sha:0:9} est toujours en cours (ou absente) après $((max_s / 60)) min : regarder Actions, rien n'est vert" >&2
    exit 3
  fi
  sleep "$pause"
done
