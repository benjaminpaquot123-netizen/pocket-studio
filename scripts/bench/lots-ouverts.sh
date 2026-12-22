#!/usr/bin/env bash
# Open lots that would work on the same file (PLAN-TOUR-10 § 9.2, G3: « un fichier = un seul lot ouvert »).
# Compares, two by two, the files changed by the team branches eq/<tour>-* that the base does not hold yet, and stops
# at the first file two of them change. Each branch counts only its own commits: not those of the base, nor those of
# the open lots it is stacked on (it does not bring their files). docs/audits/ and docs/decisions/ are not counted
# (every lot writes its own report, review and decisions there).
# Relay (REP-BANC-RELAIS, docs/audits/ultra/METHODE-RAPIDE.md): two lots may change the same file when the head of one
# is an ancestor of the other. Two lots side by side may not, even when both start from one same third lot. When the
# predecessor pushes a correction after the relay started, its head is no longer an ancestor: the tool says which head
# to merge (git cannot tell which of the two came first, so the sentence gives both cases).
#   scripts/bench/lots-ouverts.sh <tour-N>                       every pair of open lots
#   scripts/bench/lots-ouverts.sh <tour-N> --branche <branch>    only the pairs with this branch (the pre-flight)
#   scripts/bench/lots-ouverts.sh <tour-N> --libres <file> …     before opening a lot: are these files free?
#   … --depuis <branch or commit> --libres <file> …              the same for a lot that starts from this head (the
#                                                                option repeats): the lots it holds do not count
# Options: --base <ref> (default HEAD: the integration). Branches are read on origin/ first, then locally.
# Abandoned branches are not open lots (tour 11, LO-ABAND): those named in scripts/bench/lots-abandonnes.txt (one per
# line, « <branch> <date> <reason> », « # » comments) and those with no commit for PS_LOTS_ABANDON_JOURS days (14 by
# default). The branch given to --branche always counts: it is the lot being checked.
# Exit 0: no common file. Exit 1: a common file (a French sentence says which and between which lots). Exit 2: usage.
set -uo pipefail
cd "$(dirname "$0")/../.." || exit 2
usage() { echo "usage : lots-ouverts.sh <tour-N> [--base <ref>] [--branche <branche> | [--depuis <branche ou commit>] … --libres <fichier> …]" >&2; exit 2; }
tour="${1:-}"
[ -n "$tour" ] && [ "${tour#-}" = "$tour" ] || usage
shift
base=HEAD
only=""
free=()
from=()
libres=0
while [ $# -gt 0 ]; do
  case "$1" in
    --base) [ $# -ge 2 ] || usage; base="$2"; shift 2 ;;
    --branche) [ $# -ge 2 ] || usage; only="$2"; shift 2 ;;
    --depuis) [ $# -ge 2 ] || usage; from+=("$2"); shift 2 ;;
    --libres) libres=1; shift ;;
    -*) usage ;;
    *) [ "$libres" = 1 ] || usage; free+=("$1"); shift ;;
  esac
done
[ "$libres" = 0 ] || { [ "${#free[@]}" -gt 0 ] && [ -z "$only" ]; } || usage
[ "${#from[@]}" -eq 0 ] || [ "$libres" = 1 ] || usage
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

# The heads the new lot starts from (--depuis): a branch (origin/ first, like the lots) or a commit.
starts=()
for f in "${from[@]}"; do
  name="${f#origin/}"
  for r in "${ref[$name]:-}" "refs/remotes/origin/$name" "$f"; do
    [ -n "$r" ] && sha="$(git rev-parse -q --verify "$r^{commit}")" && break
    sha=""
  done
  [ -n "$sha" ] || { echo "lots-ouverts : le point de départ « $f » est introuvable" >&2; exit 2; }
  starts+=("$sha")
done

# Each lot's own commits and files: what neither the base nor the open lots it is stacked on hold.
declare -A under=() log=() files=()
own() { git log --no-merges --format='commit %H' --name-only "$@"; }
files_of() { grep -v '^commit ' <<< "$1" | grep . | grep -v -e '^docs/audits/' -e '^docs/decisions/' | sort -u; }
commits_of() { grep '^commit ' <<< "$1" | sort; }
common() { comm -12 <(printf '%s\n' "$1" | grep . | sort -u) <(printf '%s\n' "$2" | grep . | sort -u) | head -1; }
for name in "${open[@]}"; do
  below=()
  for o in "${open[@]}"; do
    [ "$o" != "$name" ] && git merge-base --is-ancestor "${ref[$o]}" "${ref[$name]}" || continue
    under["$o $name"]=1
    # Same head (a relay just opened): neither hides the other's files from a third lot.
    [ "$(git rev-parse "${ref[$o]}")" = "$(git rev-parse "${ref[$name]}")" ] || below+=("${ref[$o]}")
  done
  log[$name]="$(own "${ref[$name]}" --not "$base" "${below[@]}")"
  files[$name]="$(files_of "${log[$name]}")"
done

if [ "$libres" = 1 ]; then
  wanted="$(printf '%s\n' "${free[@]}")"
  for name in "${open[@]}"; do
    [ -n "$(common "$wanted" "${files[$name]}")" ] || continue
    rest="${log[$name]}"
    [ "${#starts[@]}" -eq 0 ] || rest="$(own "${ref[$name]}" --not "$base" "${starts[@]}")"
    f="$(common "$wanted" "$(files_of "$rest")")"
    [ -n "$f" ] || continue
    if [ "${#starts[@]}" -gt 0 ] && [ -n "$(comm -23 <(commits_of "${log[$name]}") <(commits_of "$rest"))" ]; then
      echo "lots-ouverts : « $f » a changé dans $name après le point de départ donné : si le nouveau lot part de $name, fusionne la tête de $name (ou pars d'elle) ; sinon, un fichier = un seul lot ouvert, attendre son entrée"
    else
      echo "lots-ouverts : « $f » est déjà dans un lot ouvert ($name) : un fichier = un seul lot ouvert ; attendre son entrée ou le retirer du nouveau lot"
    fi
    exit 1
  done
  echo "lots-ouverts : fichiers libres (${#open[@]} lot(s) ouvert(s) de $tour)"
  exit 0
fi
notes=()
for a in "${open[@]}"; do
  for b in "${open[@]}"; do
    [[ "$a" < "$b" ]] || continue
    [ -z "$only" ] || [ "$a" = "$only_name" ] || [ "$b" = "$only_name" ] || continue
    [ -z "${under["$a $b"]:-}${under["$b $a"]:-}" ] || continue
    # Work both hold and no open lot under them explains: one started from the other, which has moved since.
    advice=""
    if [ -n "$(common "$(commits_of "${log[$a]}")" "$(commits_of "${log[$b]}")")" ]; then
      advice="$a et $b ont des commits en commun et ont avancé chacun de leur côté : si $b est parti de $a, fusionne la tête de $a dans $b ; si $a est parti de $b, fusionne la tête de $b dans $a"
    fi
    f="$(common "${files[$a]}" "${files[$b]}")"
    if [ -n "$f" ] && [ -n "$advice" ]; then
      # The files of the common commits are no conflict: only what each changed on its own side.
      f="$(common "$(files_of "$(own "${ref[$a]}" --not "$base" "${ref[$b]}")")" "$(files_of "$(own "${ref[$b]}" --not "$base" "${ref[$a]}")")")"
      [ -z "$f" ] || { echo "lots-ouverts : deux lots ouverts touchent « $f » : $a et $b ; $advice ; sinon, un fichier = un seul lot ouvert, le second attend l'entrée du premier"; exit 1; }
    fi
    [ -z "$f" ] || { echo "lots-ouverts : deux lots ouverts touchent « $f » : $a et $b ; un fichier = un seul lot ouvert, le second attend l'entrée du premier"; exit 1; }
    [ -z "$advice" ] || notes+=("lots-ouverts : à savoir : $advice")
  done
done
[ "${#notes[@]}" -eq 0 ] || printf '%s\n' "${notes[@]}"
echo "lots-ouverts : aucun fichier commun entre les ${#open[@]} lot(s) ouvert(s) de $tour"
