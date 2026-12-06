#!/usr/bin/env bash
# Open lots that would work on the same file (PLAN-TOUR-10 § 9.2, G3: « un fichier = un seul lot ouvert »).
# Compares, two by two, the files changed by the team branches eq/<tour>-* that the base does not hold yet, and stops
# at the first file two of them change. Each branch counts only its own commits: those of no other open branch (a
# lot stacked on another one does not bring that one's files) nor of the base. docs/audits/ and docs/decisions/ are
# not counted (every lot writes its own report, review and decisions there).
#   scripts/bench/lots-ouverts.sh <tour-N>                       every pair of open lots
#   scripts/bench/lots-ouverts.sh <tour-N> --branche <branch>    only the pairs with this branch (the pre-flight)
#   scripts/bench/lots-ouverts.sh <tour-N> --libres <file> …     before opening a lot: are these files free?
# Options: --base <ref> (default HEAD: the integration). Branches are read on origin/ first, then locally.
# Abandoned branches are not open lots (tour 11, LO-ABAND): those named in scripts/bench/lots-abandonnes.txt (one per
# line, « <branch> <date> <reason> », « # » comments) and those with no commit for PS_LOTS_ABANDON_JOURS days (14 by
# default). The branch given to --branche always counts: it is the lot being checked.
# Exit 0: no common file. Exit 1: a common file (a French sentence says which and between which lots). Exit 2: usage.
set -uo pipefail
cd "$(dirname "$0")/../.." || exit 2
usage() { echo "usage : lots-ouverts.sh <tour-N> [--base <ref>] [--branche <branche> | --libres <fichier> …]" >&2; exit 2; }
tour="${1:-}"
[ -n "$tour" ] && [ "${tour#-}" = "$tour" ] || usage
shift
base=HEAD
only=""
free=()
while [ $# -gt 0 ]; do
  case "$1" in
    --base) [ $# -ge 2 ] || usage; base="$2"; shift 2 ;;
    --branche) [ $# -ge 2 ] || usage; only="$2"; shift 2 ;;
    --libres) shift; [ $# -gt 0 ] || usage; free=("$@"); break ;;
    *) usage ;;
  esac
done
git rev-parse -q --verify "$base^{commit}" > /dev/null || { echo "lots-ouverts : la base « $base » est introuvable" >&2; exit 2; }

# The open lots: one ref per branch name, origin/ first; a branch the base already holds is entered, not open.
declare -A ref=()
while read -r r; do
  name="${r#refs/remotes/origin/}"; name="${name#refs/heads/}"
  [ -n "${ref[$name]:-}" ] && [ "${r#refs/heads/}" != "$r" ] && continue
  ref[$name]="$r"
done < <(git for-each-ref --format='%(refname)' "refs/remotes/origin/eq/$tour-*" "refs/heads/eq/$tour-*")
if [ -n "$only" ]; then
  only_name="${only#origin/}"
  ref[$only_name]="$only"
fi
declare -A dropped=()
if [ -f scripts/bench/lots-abandonnes.txt ]; then
  while read -r b rest; do
    case "$b" in ''|'#'*) continue ;; esac
    dropped[${b#origin/}]="nommée dans scripts/bench/lots-abandonnes.txt"
  done < scripts/bench/lots-abandonnes.txt
fi
days="${PS_LOTS_ABANDON_JOURS:-14}"
[[ "$days" =~ ^[0-9]+$ ]] || { echo "lots-ouverts : PS_LOTS_ABANDON_JOURS illisible (« $days »)" >&2; exit 2; }
limit=$(( $(date +%s) - days * 86400 ))
open=()
for name in $(printf '%s\n' "${!ref[@]}" | sort); do
  git merge-base --is-ancestor "${ref[$name]}" "$base" 2> /dev/null && continue
  if [ "$name" != "${only_name:-}" ]; then
    why="${dropped[$name]:-}"
    if [ -z "$why" ] && [ "$(git log -1 --format=%ct "${ref[$name]}")" -lt "$limit" ]; then why="aucun commit depuis $days jours"; fi
    if [ -n "$why" ]; then echo "lots-ouverts : $name (abandonnée : $why) n'est pas un lot ouvert"; continue; fi
  fi
  open+=("$name")
done
mapfile -t open < <(printf '%s\n' "${open[@]}" | grep . | sort)

# Each lot's own files.
declare -A files=()
for name in "${open[@]}"; do
  others=()
  for o in "${open[@]}"; do
    # A lot stacked on this one holds its commits: it does not hide them.
    [ "$o" = "$name" ] || git merge-base --is-ancestor "${ref[$name]}" "${ref[$o]}" || others+=("${ref[$o]}")
  done
  files[$name]="$(git log --no-merges --format= --name-only "${ref[$name]}" --not "$base" "${others[@]}" -- \
    | grep . | grep -v -e '^docs/audits/' -e '^docs/decisions/' | sort -u)"
done

common() { comm -12 <(printf '%s\n' "$1" | grep . | sort -u) <(printf '%s\n' "$2" | grep . | sort -u) | head -1; }
if [ "${#free[@]}" -gt 0 ]; then
  for name in "${open[@]}"; do
    f="$(common "$(printf '%s\n' "${free[@]}")" "${files[$name]}")"
    [ -z "$f" ] || { echo "lots-ouverts : « $f » est déjà dans un lot ouvert ($name) : un fichier = un seul lot ouvert ; attendre son entrée ou le retirer du nouveau lot"; exit 1; }
  done
  echo "lots-ouverts : fichiers libres (${#open[@]} lot(s) ouvert(s) de $tour)"
  exit 0
fi
for a in "${open[@]}"; do
  for b in "${open[@]}"; do
    [[ "$a" < "$b" ]] || continue
    [ -z "$only" ] || [ "$a" = "$only_name" ] || [ "$b" = "$only_name" ] || continue
    f="$(common "${files[$a]}" "${files[$b]}")"
    [ -z "$f" ] || { echo "lots-ouverts : deux lots ouverts touchent « $f » : $a et $b ; un fichier = un seul lot ouvert, le second attend l'entrée du premier"; exit 1; }
  done
done
echo "lots-ouverts : aucun fichier commun entre les ${#open[@]} lot(s) ouvert(s) de $tour"
