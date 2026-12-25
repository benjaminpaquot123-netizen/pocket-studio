#!/usr/bin/env bash
# A lot built on finished lots (« Relais », CLAUDE.md) brings their decisions files, docs/decisions/<lot>.md. Reads the
# list of decisions files a branch changes (one per line) and prints those that stay refused; the pre-flight
# (pre-vol.sh) and the portal (fusion-equipes.sh) both ask it, so they always agree.
#   scripts/bench/decisions-empilees.sh <base> <branch> < <list>
# A file leaves the list only when the branch holds it byte for byte, same mode, as a version found in the history of
# that lot's own branch eq/<lot>, and that version comes after the base's when the base has one (never what that lot took
# back, nor a file the base took out). Any doubt keeps it: a branch that is not there, a cut clone (its history lies), a
# file taken out, docs/DECISIONS.md, an odd name, git in error. Where there is a remote « origin », only the pushed
# branch counts, as last fetched. Exit not 0: the caller keeps its whole list.
set -uo pipefail
cd "$(dirname "$0")/../.." || exit 2
base="${1:?usage: decisions-empilees.sh <base> <branch> < <list>}"; branch="${2:?branch}"
git rev-parse -q --verify "$base^{commit}" > /dev/null && git rev-parse -q --verify "$branch^{commit}" > /dev/null || exit 2
cut="$(git rev-parse --is-shallow-repository)" || cut=true
refs=refs/heads
! git remote | grep -xF origin > /dev/null || refs=refs/remotes/origin
entry() { git ls-tree --full-tree "$1" -- "$2" | cut -f1; } # mode, type and content

faithful() { # <file>
  local lot ref now was seen commit before after found
  [ "$cut" = false ] || return 1
  [[ "$1" =~ ^docs/decisions/([a-zA-Z0-9][a-zA-Z0-9-]*)\.md$ ]] || return 1
  lot="${BASH_REMATCH[1]}"
  ref="$(git rev-parse -q --verify "$refs/eq/$lot^{commit}")" || return 1
  now="$(entry "$branch" "$1")" && was="$(entry "$base" "$1")" || return 1
  [ -n "$now" ] || return 1
  if [ -z "$was" ]; then # the base took the file out: putting it back undoes a decision
    seen="$(git rev-list -n 1 --full-history "$base" -- "$1")" && [ -z "$seen" ] || return 1
  fi
  while read -r commit; do
    [ "$(entry "$commit" "$1")" = "$now" ] || continue
    [ -n "$was" ] || return 0
    # The base has the file: its version comes before this one in that history, and not again after it (the lot took
    # this one back), else a decision is undone.
    before="$(git rev-list --full-history "$commit" -- "$1")" && after="$(git rev-list --ancestry-path --full-history "$ref" "^$commit" -- "$1")" || return 1
    has "$was" "$1" <<< "$after"; found=$?
    [ "$found" != 0 ] || continue
    [ "$found" = 1 ] || return 1
    ! has "$was" "$1" <<< "$before" || return 0
  done < <(git rev-list --full-history "$ref" -- "$1")
  return 1
}
has() { # <entry> <file> < <commits>: 0, one of them holds this version; 1, none; 2, git cannot tell
  local c held
  while read -r c; do
    [ -n "$c" ] || continue
    held="$(entry "$c" "$2")" || return 2
    [ "$held" != "$1" ] || return 0
  done
  return 1
}

while IFS= read -r f; do
  [ -z "$f" ] || faithful "$f" || printf '%s\n' "$f"
done
exit 0
