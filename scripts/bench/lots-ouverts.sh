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
# Copies (BANC-LOTS-01): two lots that each carry their own copy of the same change of a file (two commits, one patch-id
# for this file, at the same place), or whose heads hold the very same file, are no conflict; as soon as each also
# changes that file its own way (a renaming is a change), or one of them undoes the copy by its exact opposite, they
# are. So are they when a trial merge shows that the copy of one changes the file of the other without a word (a copy
# undone in some other way, which would come back). « No conflict » does not promise a clean merge: the lot that changes
# the file besides may have changed the copied lines again; git then stops there and says so. Each file is judged by
# itself: the same lines taken out of a file by both, then put in other files, are a copy; a file deleted by both, when
# each also has other files of its own that the other does not hold as they are, is not (its text may live on there
# twice), unless one same commit deletes it and makes another file.
# What the base has got from a lot meanwhile, even under other commits (a cherry-pick), is no change of that lot any more:
# merged into the base, the lot leaves the file as it is there; trial merges check that it undoes nothing in the other,
# and, when the two share a commit, that the file ends the same whichever enters first.
# Not recognised, so refused, as before: the same change cut into other commits (one here, two there), a copy next to a
# line that a lot or its base had already changed, a copy in a text that repeats itself when the bases differ, a copy
# undone then made again, one with a mode changed on one side only, one made after the file
# was renamed, a copied line changed again in a file that itself holds « <<<<<<< » or « ======= » lines or that
# .gitattributes merges its own way. What a merge commit does by hand is only looked at in files the other commits of
# both change. Only git and python3 are watched for a breakdown, not awk, sort, comm, grep or sed.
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
    --depuis) [ $# -ge 2 ] && [ -n "${2#origin/}" ] || usage; from+=("$2"); shift 2 ;;
    --libres) libres=1; shift ;;
    -*) usage ;;
    *) [ "$libres" = 1 ] || usage; free+=("$1"); shift ;;
  esac
done
[ "$libres" = 0 ] || { [ "${#free[@]}" -gt 0 ] && [ -z "$only" ]; } || usage
[ "${#from[@]}" -eq 0 ] || [ "$libres" = 1 ] || usage
git rev-parse -q --verify "$base^{commit}" > /dev/null || { echo "lots-ouverts : la base « $base » est introuvable" >&2; exit 2; }

lost() { echo "lots-ouverts : impossible de comparer les changements des lots (git, disque plein…) : rien n'est accepté" >&2; exit 2; }
# The open lots: one ref per branch name, origin/ first; a branch the base already holds is entered, not open.
declare -A ref=()
refs="$(git for-each-ref --format='%(refname)' "refs/remotes/origin/eq/$tour-*" "refs/heads/eq/$tour-*")" || lost
while read -r r; do
  [ -n "$r" ] || continue
  name="${r#refs/remotes/origin/}"; name="${name#refs/heads/}"
  [ -n "${ref[$name]:-}" ] && [ "${r#refs/heads/}" != "$r" ] && continue
  ref[$name]="$r"
done <<< "$refs"
if [ -n "$only" ]; then
  only_name="${only#origin/}"
  git rev-parse -q --verify "$only^{commit}" > /dev/null || only="origin/$only_name"
  git rev-parse -q --verify "$only^{commit}" > /dev/null || { echo "lots-ouverts : la branche « $only_name » est introuvable" >&2; exit 2; }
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
declare -A under=() log=() files=() head=() stacked=()
for name in "${open[@]}"; do head[$name]="$(git rev-parse "${ref[$name]}^{commit}")"; done
# (--no-renames: a file renamed counts under its old name and its new one)
own() { git -c core.quotePath=false log --no-merges --no-renames --format='commit %H' --name-only "$@"; }
files_of() { grep -v '^commit ' <<< "$1" | grep . | grep -v -e '^docs/audits/' -e '^docs/decisions/' | sort -u; }
commits_of() { grep '^commit ' <<< "$1" | sort; }
common_all() { comm -12 <(printf '%s\n' "$1" | grep . | sort -u) <(printf '%s\n' "$2" | grep . | sort -u); }
common() { common_all "$1" "$2" | sed -n 1p; } # (not « head »: comm would die of SIGPIPE on a long list)
for name in "${open[@]}"; do
  below=()
  for o in "${open[@]}"; do
    [ "$o" != "$name" ] && git merge-base --is-ancestor "${ref[$o]}" "${ref[$name]}" || continue
    under["$o $name"]=1
    # Same head (a relay just opened): neither hides the other's files from a third lot.
    [ "${head[$o]}" = "${head[$name]}" ] || below+=("${ref[$o]}")
  done
  stacked[$name]="${below[*]}"
  log[$name]="$(own "${ref[$name]}" --not "$base" "${below[@]}")" || lost
  files[$name]="$(files_of "${log[$name]}")"
done

if [ "$libres" = 1 ]; then
  wanted="$(printf '%s\n' "${free[@]}")"
  for name in "${open[@]}"; do
    [ -n "$(common "$wanted" "${files[$name]}")" ] || continue
    rest="${log[$name]}"
    [ "${#starts[@]}" -eq 0 ] || rest="$(own "${ref[$name]}" --not "$base" "${starts[@]}")" || lost
    f="$(common "$(common_all "$wanted" "${files[$name]}")" "$(files_of "$rest")")"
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
# The pairs with something in common, « <a> <b> file|commit », in one pass: the others need no look.
#   file    a file in the own files of both;
#   commit  a commit both hold and no open lot under BOTH explains: one started from the other (maybe through a third
#           one, a chain), which has moved since; or both started from a same lot that has moved since.
declare -A share=()
while read -r pair; do share[$pair]=1; done < <(
  { printf 'under %s\n' "${!under[@]}"
    for name in "${open[@]}"; do
      printf '%s\n' "${files[$name]}" | sed -n "s|^.|file $name &|p"
      git rev-list --no-merges "${ref[$name]}" --not "$base" | sed "s|^|commit $name |"
    done
  } | awk '
    $1 == "under" { under[$2 " " $3] = 1; next }
    { item = $1 " " substr($0, length($1) + length($2) + 3); lots[item] = lots[item] " " $2 }
    END {
      for (item in lots) { kind = item; sub(/ .*/, "", kind); sets[kind lots[item]] = 1 }
      for (set in sets) {
        n = split(set, held, " "); kind = held[1]
        for (i = 2; i <= n; i++) for (j = i + 1; j <= n; j++) {
          a = held[i]; b = held[j]; explained = 0
          if (kind == "commit") for (k = 2; k <= n && !explained; k++) explained = ((held[k] " " a) in under) && ((held[k] " " b) in under)
          if (!explained) { print a, b, kind; print b, a, kind }
        }
      }
    }' | sort -u)
# The advice when an open lot <k> already holds every commit by which <a> and <b> change <file>, and one of the two may
# have started from it (their last common commit is one <k> did not get by a merge): that head is the one to merge.
# Only an advice, never a pass: git shows the same graph for a chain whose middle lot merged the first one, and for two
# lots side by side that a third one merged.
settled() { # <a> <b> <file>
  local k x at
  for k in "${open[@]}"; do
    [ "$k" != "$1" ] && [ "$k" != "$2" ] || continue
    ! grep -qxF -- "$3" <<< "$(files_of "$(own "${ref[$1]}" "${ref[$2]}" --not "$base" "${ref[$k]}")")" || continue
    for x in "$1" "$2"; do
      [ -z "${under["$x $k"]:-}" ] || continue
      at="$(git merge-base "${ref[$x]}" "${ref[$k]}")" || continue
      grep -qxF -- "$at" <<< "$(git rev-list --first-parent "${ref[$k]}" --not "$base")" || continue
      echo "$k tient déjà ce fichier des deux lots : si $x est parti de $k, fusionne la tête de $k dans $x"
      return 0
    done
  done
  return 1
}
# The changes of the files two lots side by side both change, one line each « <commit> TAB <file> TAB <change> TAB <its
# opposite> TAB <its place> », in $tmp/changes: each worked out once, when a pair first needs it, and only for the
# commits that touch such a file. <change> is the patch-id of this one file (--verbatim: --stable, with the margins too).
# It does not say where: <place> says which of the lines it starts from the lots themselves have written (git blame), and,
# unless these lines are found only once in the file (the text is the place, wherever other lines have pushed it), the
# file as it was and the line numbers. A line with a NUL, which git patch-id reads in part, is like no other one.
# When in doubt a change is like no other one: without a patch-id (an odd file name) and inside a merge commit, it is
# named by its commit. A list that cannot be worked out is never read as « nothing in common »: the tool stops.
tmp="$(mktemp -d)" || lost
trap 'rm -rf "$tmp"' EXIT
: > "$tmp/changes" && : > "$tmp/touched" && : > "$tmp/merges" || lost
patch_ids() { # <forward|back> <options of git log>: $tmp/names.<…> and $tmp/ids.<…>, one patch-id per file of each commit of $tmp/new
  local way="$1" paths=(); shift # (one fake commit number per file: git patch-id counts by commit)
  [ "$(wc -l < "$tmp/files")" -gt 500 ] || mapfile -t paths < "$tmp/files"
  : > "$tmp/names.$way" || return 1
  cut -f1 "$tmp/new" | sort -u \
    | git --literal-pathspecs -c core.quotePath=false log --no-walk=unsorted --stdin --format='commit %H' -p --full-index --no-renames --no-ext-diff --no-textconv --no-color -U3 "$@" -- "${paths[@]}" \
    | awk -v names="$tmp/names.$way" '
        /^commit / { sha = $2; next }
        /^diff --git / { rest = substr($0, 12); n = (length(rest) - 1) / 2; printf "%040d\t%s\t%s\n", ++id, sha, substr(rest, 3, n - 2) > names; printf "commit %040d\n", id }
        { print }
        END { if (id && close(names)) exit 1 }' > "$tmp/patch.$way" \
    && git patch-id --verbatim < "$tmp/patch.$way" > "$tmp/ids.$way"
}
places() { # $tmp/places from $tmp/patch.forward: « <fake commit number> TAB <place> », one line per file of a commit
  python3 -I - "$tmp/patch.forward" "$tmp/names.forward" "$base" > "$tmp/places" <<'PY'
import subprocess, sys
names = {}  # fake commit number: its commit, its file
for line in open(sys.argv[2], "rb").read().split(b"\n")[:-1]:
    number, sha, name = line.split(b"\t", 2)
    names[number] = (sha, name)
parts, hunk = [], None  # each part: [its number, the old blob, [[where it starts, the old lines], ...], a NUL in it]
for line in open(sys.argv[1], "rb").read().split(b"\n"):
    if line.startswith(b"commit "):
        parts.append([line[7:], b"", [], False]); hunk = None; module = False
    elif not parts:
        continue
    elif line.startswith(b"@@ "):
        hunk = [line.split(b" ")[1], []]; parts[-1][2].append(hunk)
    elif hunk is None and line.startswith(b"index "):
        parts[-1][1] = b"" if module or line.endswith(b" 160000") else line[6:].split(b".")[0]  # (no text in a submodule)
    elif hunk is None and line.endswith(b"file mode 160000"):
        module = True
    elif hunk is not None and line[:1] in (b" ", b"-"):
        hunk[1].append(line[1:])
    parts[-1][3] = parts[-1][3] or b"\0" in line
blobs = sorted({blob for _, blob, hunks, _ in parts if hunks and blob.strip(b"0")})
out = subprocess.run(["git", "cat-file", "--batch"], input=b"".join(b + b"\n" for b in blobs), stdout=subprocess.PIPE, check=True).stdout
texts, at = {}, 0
for blob in blobs:
    end = out.index(b"\n", at)
    name, kind, size = out[at:end].split(b" ")
    if name != blob or kind != b"blob":
        sys.exit("git cat-file: " + name.decode())
    texts[blob] = b"\n" + out[end + 1:end + 1 + int(size)] + b"\n"
    at = end + 2 + int(size)
def once(text, lines):
    wanted = b"\n" + b"\n".join(lines) + b"\n"
    first = text.find(wanted)
    return bool(lines) and first >= 0 and text.find(wanted, first + 1) < 0
def written(sha, name, hunks):  # one letter per old line: l, a lot has written it; b, it comes from the base
    ranges = [b"-L" + (start[1:] if b"," in start else start[1:] + b",1").replace(b",", b",+") for start, lines in hunks if lines]
    if not ranges:
        return b""
    # (nothing left between the base and this parent: blame would read the working folder instead)
    held = subprocess.run([b"git", b"merge-base", b"--is-ancestor", sha + b"^", sys.argv[3].encode()]).returncode
    if held not in (0, 1):
        sys.exit("git merge-base")
    if held == 0:
        return b"b" * sum(len(lines) for _, lines in hunks)
    # « ^ » in front of a commit: blame stopped there, at what the base holds.
    lines = subprocess.run([b"git", b"-c", b"blame.blankBoundary=false", b"-c", b"blame.ignoreRevsFile=", b"blame", b"-s", *ranges,
                            sys.argv[3].encode() + b".." + sha + b"^", b"--", name],
                           stdout=subprocess.PIPE, check=True).stdout.split(b"\n")[:-1]
    return b"".join(b"b" if line.startswith(b"^") else b"l" for line in lines)
for number, blob, hunks, nul in parts:
    sha, name = names[number]
    place = b""
    if nul:
        place = b"commit " + sha
    elif blob in texts and not name.endswith(b'"'):  # (a name git quotes has no patch-id of its own)
        place = written(sha, name, hunks)
        if not all(once(texts[blob], lines) for _, lines in hunks):
            place = b" ".join([place, blob] + [start for start, _ in hunks])
    sys.stdout.buffer.write(number + b"\t" + place + b"\n")
PY
}
declare -A listed=()
list() { # <lot>: its commits, $tmp/own.<n> (without those of the lots under it) and $tmp/all.<n>, and what its merges change
  [ -z "${listed[$1]:-}" ] || return 0
  listed[$1]=$((${#listed[@]} + 1))
  local how
  # shellcheck disable=SC2086
  git rev-list "${ref[$1]}" --not "$base" ${stacked[$1]} > "$tmp/own.${listed[$1]}" || lost
  git rev-list "${ref[$1]}" --not "$base" > "$tmp/all.${listed[$1]}" || lost
  # A file renamed: the new name says nothing of the old one, so the old one gets a line too, « rename <new name> ».
  git -c core.quotePath=false log --no-merges -M --diff-filter=R --name-status --format='commit %H' "${ref[$1]}" --not "$base" \
    | awk -F'\t' -v OFS='\t' '/^commit / { sha = substr($0, 8); next } NF == 3 { print sha, $2, "rename " $3, "", "" }' >> "$tmp/changes" || lost
  git rev-list --merges "${ref[$1]}" --not "$base" | awk 'FILENAME != "-" { done[$0] = 1; next } !($0 in done)' "$tmp/merges" - > "$tmp/new" || lost
  cat "$tmp/new" >> "$tmp/merges" || lost
  # What a merge changes by itself: all that differs from git's own merge (one side kept whole in a conflict too, which
  # --cc does not show); --cc for the merges of more than two heads, which --remerge-diff leaves out.
  for how in --remerge-diff "--min-parents=3 --cc"; do
    [ -s "$tmp/new" ] || break
    # shellcheck disable=SC2086
    git -c core.quotePath=false log --no-walk=unsorted --stdin $how -M --name-status --format='commit %H' --no-ext-diff --no-textconv < "$tmp/new" | awk -F'\t' -v OFS='\t' '
      /^commit / { sha = substr($0, 8); next }
      NF > 1 { print sha, $NF, "commit " sha, "", "" }
      NF == 3 && /^R/ { print sha, $2, "rename " $3, "", "" }' >> "$tmp/changes" || lost
  done
  awk -F'\t' 'FILENAME == ARGV[1] { mine[$1] = 1; next } ($1 in mine) && $3 ~ /^rename / { print $2 }' \
    "$tmp/all.${listed[$1]}" "$tmp/changes" > "$tmp/renames.${listed[$1]}" || lost
}
work_out() { # <files> <a> <b>: the changes of these files in these two lots join $tmp/changes
  printf '%s\n' "$1" > "$tmp/files" || lost
  own "${ref[$2]}" "${ref[$3]}" --not "$base" | awk -v OFS='\t' '
    kind == "files" { wanted[$0] = 1; next }
    kind == "done" { done[$0] = 1; next }
    /^commit / { sha = $2; next }
    ($0 in wanted) && !((sha OFS $0) in done) { print sha, $0 }' kind=files "$tmp/files" kind=done "$tmp/touched" kind=log - > "$tmp/new" || lost
  [ -s "$tmp/new" ] || return 0
  cat "$tmp/new" >> "$tmp/touched" || lost
  patch_ids forward --src-prefix=a/ --dst-prefix=b/ && places || lost
  patch_ids back -R --src-prefix=b/ --dst-prefix=a/ || lost
  awk -F'\t' -v OFS='\t' '
    kind == "ids" { split($0, w, " "); id[way, w[2]] = w[1]; next }
    kind == "places" { place[$1] = $2; next }
    kind == "names" { if ((way, $1) in id) { change[way, $2, $3] = change[way, $2, $3] " " id[way, $1]; if (way == 1) at[$2, $3] = at[$2, $3] "/" place[$1] }; next }
    { print $1, $2, ((1, $1, $2) in change) ? change[1, $1, $2] : "commit " $1, change[2, $1, $2], at[$1, $2] }' \
    kind=places "$tmp/places" way=1 kind=ids "$tmp/ids.forward" kind=names "$tmp/names.forward" way=2 kind=ids "$tmp/ids.back" kind=names "$tmp/names.back" \
    kind=new "$tmp/new" >> "$tmp/changes" || lost
}
# Those of <files> that <a> changes in a way <b> does not hold, or whose change is unknown. A change whose opposite <b>
# holds too is not sure to be in it (only an exact opposite is seen here; revives() sees the others).
apart() { # <files> <a> <b> own|all (the commits of <a> that count)
  printf '%s\n' "$1" | awk -F'\t' '
    kind == "theirs" { theirs[$1] = 1; next }
    kind == "mine" { mine[$1] = 1; next }
    kind == "changes" {
      if ($1 in theirs) { has[$2, $3, $5] = 1; if ($4 != "") undone[$2, $4] = 1 }
      if ($1 in mine) { file[++n] = $2; change[n] = $3; at[n] = $5 }
      next
    }
    $0 != "" { asked[++m] = $0 }
    END {
      for (i = 1; i <= n; i++) {
        known[file[i]] = 1
        if (!((file[i], change[i], at[i]) in has) || ((file[i], change[i]) in undone)) differs[file[i]] = 1
      }
      for (i = 1; i <= m; i++) if (!(asked[i] in known) || (asked[i] in differs)) print asked[i]
    }' kind=theirs "$tmp/all.${listed[$3]}" kind=mine "$tmp/$4.${listed[$2]}" kind=changes "$tmp/changes" kind=ask -
}
# The trial merges (git writes their files in $tmp, not in the repository).
objects="$(git rev-parse --path-format=absolute --git-path objects)" && mkdir "$tmp/objects" || lost
trial() { # <file> <commit> <commit> <options>: merged without a checkout: <file> gets the tree, then the files in conflict
  local rc=0
  git -c core.quotePath=false -c merge.conflictStyle=merge merge-tree --write-tree --no-messages "${@:4}" "$2" "$3" > "$1" || rc=$?
  [ "$rc" -le 1 ] && [ -s "$1" ]
}
# Those of <files> (or a new name of one that was renamed) that lot <a>, which has nothing of its own in them, changes
# in lot <b> without a word when the two are merged. Where git finds a conflict it stops and says so: only the rest of
# the file counts there. What <a> got from the base is not counted: <b> is compared as it will be with it. Without a
# common start with the base, all of them.
# <own>: files <a> does have changes of its own in, which a renaming may lead to: <b> is asked about those.
# <held>: these files are those the base has got from <a> under other commits: <b> is compared as it will be with the
# whole base (its own lines kept where the two clash).
revives() ( # <files> <a> <b> <own> [held]
  export GIT_OBJECT_DIRECTORY="$tmp/objects" GIT_ALTERNATE_OBJECT_DIRECTORIES="$objects${GIT_ALTERNATE_OBJECT_DIRECTORIES:+:$GIT_ALTERNATE_OBJECT_DIRECTORIES}"
  [ -n "$1" ] || exit 0
  start="$(git merge-base "$base" "${head[$2]}")" || { printf '%s\n' "$1"; exit 0; }
  alone="${head[$3]}"; ours=()
  [ -z "${5:-}" ] || { start="$(git rev-parse "$base^{commit}")" || exit 1; ours=(-X ours); }
  if ! git merge-base --is-ancestor "$start" "$alone"; then
    trial "$tmp/trial" "$alone" "$start" "${ours[@]}" || exit 1
    alone="$(git -c user.name=trial -c user.email=trial@localhost commit-tree -p "$alone" -p "$start" -m trial "$(head -1 "$tmp/trial")")" || exit 1
  fi
  trial "$tmp/trial" "$alone" "${head[$2]}" || exit 1
  git -c core.quotePath=false diff --raw --no-abbrev --no-renames --no-ext-diff "$alone" "$(head -1 "$tmp/trial")" > "$tmp/revived" || exit 1
  printf '%s\n' "$1" > "$tmp/files" && printf '%s\n' "$4" > "$tmp/besides" || exit 1
  python3 -I - "$tmp" "$alone" "${head[$2]}" "$tmp/all.${listed[$2]}" "$tmp/all.${listed[$3]}" <<'PY'
import subprocess, sys
tmp, alone, other = sys.argv[1:4]
def rows(path):
    return open(path, "rb").read().split(b"\n")[:-1]
asked = {name for name in rows(tmp + "/files") if name}
mine = set(rows(sys.argv[4])) | set(rows(sys.argv[5]))
renamed = [row for row in (line.split(b"\t") for line in rows(tmp + "/changes")) if row[0] in mine and row[2].startswith(b"rename ")]
known = 0
while known != len(asked):  # (renamed again and again: up to the last name)
    known = len(asked)
    asked |= {row[2][7:] for row in renamed if row[1] in asked}
tree, *clashes = rows(tmp + "/trial")
stages = {}  # the files in conflict: which of the three versions there are (1 the start, 2 <b>, 3 <a>)
for line in clashes:
    if b"\t" in line:
        info, name = line.split(b"\t", 1)
        stages.setdefault(name, set()).add(info.split(b" ")[2])
def blob(sha):
    return subprocess.run([b"git", b"cat-file", b"blob", sha], stdout=subprocess.PIPE, check=True).stdout
def without_clashes(text):  # the merged file, <b> kept wherever git found a conflict
    kept, side = [], b""
    for line in text.split(b"\n"):
        mark = line.rstrip(b"\r")
        if not side and mark.startswith(b"<<<<<<< "): side = b"b"
        elif side == b"b" and mark == b"=======": side = b"a"
        elif side == b"a" and mark.startswith(b">>>>>>> "): side = b""
        elif side != b"a": kept.append(line)
    return b"\n".join(kept)
def silent(name):  # besides its conflicts, the merge changes this file of <b>
    if after[name][0] != before[name][0]:
        return True
    if after[name] == before[name]:
        return False
    raw, mine = blob(after[name][1]), blob(before[name][1])
    merged = without_clashes(raw)
    if raw.endswith(b"\n") and raw[:-1].rsplit(b"\n", 1)[-1].startswith(b">>>>>>> "):  # (git ends the last line of a conflict)
        return merged not in (mine, mine + b"\n", mine + b"\r\n")
    return merged != mine
before, after = {}, {}  # what the merge changes in <b>: name -> mode, blob
for line in rows(tmp + "/revived"):
    info, name = line.split(b"\t", 1)
    mode, new_mode, sha, new_sha, _ = info[1:].split(b" ")
    if mode != b"000000": before[name] = (mode, sha)
    if new_mode != b"000000": after[name] = (new_mode, new_sha)
changed = set(before) | set(after)
moved = (set(before) & set(after)) - asked
if moved:  # (those <b> has and <a> has not)
    moved &= set(subprocess.run([b"git", b"-c", b"core.quotePath=false", b"diff", b"--name-only", b"--no-renames", b"--no-ext-diff",
                                 b"--diff-filter=D", alone.encode(), other.encode()], stdout=subprocess.PIPE, check=True).stdout.split(b"\n"))
# A file <a> does not have, changed by it all the same: git saw a renaming, in one commit or not.
asked |= moved
for name in sorted((asked & changed) - set(rows(tmp + "/besides"))):
    if name in stages:
        if name in before and name in after:
            if not silent(name):
                continue
        elif not {b"2", b"3"} <= stages[name]:  # the whole file is in conflict, gone from one side: git says so
            continue
    sys.stdout.buffer.write(name + b"\n")
PY
)
# Those of <files> the base has already got from this lot, maybe under other commits (a cherry-pick): merged into the
# base, the lot leaves them as they are there, without a conflict in them. A file gone from the base is not one.
held() ( # <files> <lot>
  export GIT_OBJECT_DIRECTORY="$tmp/objects" GIT_ALTERNATE_OBJECT_DIRECTORIES="$objects${GIT_ALTERNATE_OBJECT_DIRECTORIES:+:$GIT_ALTERNATE_OBJECT_DIRECTORIES}"
  [ -n "$1" ] || exit 0
  git merge-base "$base" "${head[$2]}" > /dev/null || exit 0
  trial "$tmp/trial" "$base" "${head[$2]}" || exit 1
  tree="$(head -1 "$tmp/trial")"
  git -c core.quotePath=false diff --name-only --no-renames --no-ext-diff "$base" "$tree" > "$tmp/brought" || exit 1
  sed -n '2,$s/^[^\t]*\t//p' "$tmp/trial" >> "$tmp/brought" || exit 1
  git -c core.quotePath=false ls-tree -r --name-only "$base" > "$tmp/there" || exit 1
  common_all "$(comm -23 <(printf '%s\n' "$1" | sort -u) <(sort -u "$tmp/brought"))" "$(cat "$tmp/there")"
)
# Those of <files>, held by the base from <a>, that <b> would leave otherwise in the base when <a> has entered first: the
# commits they share then count for git, and an undoing among them too (the lines of <b> are kept where they clash).
swayed() ( # <files> <a> <b>
  export GIT_OBJECT_DIRECTORY="$tmp/objects" GIT_ALTERNATE_OBJECT_DIRECTORIES="$objects${GIT_ALTERNATE_OBJECT_DIRECTORIES:+:$GIT_ALTERNATE_OBJECT_DIRECTORIES}"
  [ -n "$1" ] || exit 0
  trial "$tmp/trial" "$base" "${head[$2]}" || exit 1
  first="$(git -c user.name=trial -c user.email=trial@localhost commit-tree -p "$base" -p "${head[$2]}" -m trial "$(head -1 "$tmp/trial")")" || exit 1
  trial "$tmp/trial" "$base" "${head[$3]}" -X theirs || exit 1
  tree="$(head -1 "$tmp/trial")"
  trial "$tmp/trial" "$first" "${head[$3]}" -X theirs || exit 1
  git -c core.quotePath=false diff --name-only --no-renames --no-ext-diff "$tree" "$(head -1 "$tmp/trial")" > "$tmp/brought" || exit 1
  common_all "$1" "$(cat "$tmp/brought")"
)
# Those of <files> gone from both heads whose text may live on elsewhere, in each lot its own way: the merge would keep
# both without a word. In doubt they are: a file deleted is only a copy when both delete it by one same whole commit that
# also makes a file (a renaming), or when one of the two has no other file of its own.
moved_apart() { # <files> <a> <b> <files the heads do not share>
  local gone f x y
  [ -n "$1" ] || return 0
  gone="$(printf '%s\n' "$1" | awk -v a="${head[$2]}" -v b="${head[$3]}" '{ print a ":" $0; print b ":" $0 }' | git cat-file --batch-check \
    | awk '/ missing$/ { sub(/ missing$/, ""); sub(/^[^:]*:/, ""); if (++n[$0] == 2) print }')" || return 1
  [ -n "$gone" ] || return 0
  x="$(common_all "$4" "${files[$2]}")"; y="$(common_all "$4" "${files[$3]}")"
  [ -n "$(comm -23 <(printf '%s\n' "$x") <(printf '%s\n' "$y"))" ] && [ -n "$(comm -13 <(printf '%s\n' "$x") <(printf '%s\n' "$y"))" ] || return 0
  while read -r f; do
    x="$(removals "$f" "$2")" && y="$(removals "$f" "$3")" || return 1
    [ -n "$x" ] && [ "$x" = "$y" ] || printf '%s\n' "$f"
  done <<< "$gone"
}
removals() { # <file> <lot>: the patch-ids of the whole commits by which this lot deletes this file and makes another
  local commits c names
  commits="$(git -c core.quotePath=false log --no-merges --no-renames --diff-filter=D --format=%H "${ref[$2]}" --not "$base" -- ":(top,literal)$1")" || return 1
  for c in $commits; do
    names="$(git diff-tree --root -r --no-commit-id --no-renames --diff-filter=A --name-only "$c")" || return 1
    [ -n "$names" ] || { echo "commit $c"; continue; }
    [ -s "$tmp/whole.$c" ] || git diff-tree --root -r -p --binary --full-index --no-renames --no-ext-diff --no-textconv "$c" | git patch-id --verbatim > "$tmp/whole.$c" || return 1
    cut -d' ' -f1 "$tmp/whole.$c" || return 1
  done
}
notes=()
for ((i = 0; i < ${#open[@]}; i++)); do
  for ((j = i + 1; j < ${#open[@]}; j++)); do
    a="${open[i]}" b="${open[j]}"
    [ -z "$only" ] || [ "$a" = "$only_name" ] || [ "$b" = "$only_name" ] || continue
    [ -z "${under["$a $b"]:-}${under["$b $a"]:-}" ] || continue
    advice=""
    if [ -n "${share["$a $b commit"]:-}" ]; then
      advice="$a et $b ont des commits en commun et ont avancé chacun de leur côté : si $b est parti de $a, fusionne la tête de $a dans $b ; si $a est parti de $b, fusionne la tête de $b dans $a ; si les deux sont partis d'un même troisième lot, ne les fusionne pas entre eux"
    fi
    shared=""
    [ -z "${share["$a $b file"]:-}" ] || shared="$(common_all "${files[$a]}" "${files[$b]}")"
    if [ -n "$shared" ] && [ -n "$advice" ]; then
      # The files of the common commits are no conflict: only what each changed on its own side.
      ours="$(own "${ref[$a]}" --not "$base" "${ref[$b]}")" && theirs="$(own "${ref[$b]}" --not "$base" "${ref[$a]}")" || lost
      shared="$(common_all "$(common_all "$shared" "$(files_of "$ours")")" "$(files_of "$theirs")")"
    fi
    if [ -n "$shared" ]; then
      list "$a"; list "$b"; work_out "$shared" "$a" "$b"
      kind=own; [ -z "$advice" ] || kind=all
      by_a="$(apart "$shared" "$a" "$b" "$kind")" && by_b="$(apart "$shared" "$b" "$a" "$kind")" || lost
      # The same file in both heads, byte for byte: nothing to wait for (gone from both by a renaming is not that).
      unlike="$(git -c core.quotePath=false diff --name-only --no-renames --no-ext-diff "${head[$a]}" "${head[$b]}")" || lost
      renamed="$(cat "$tmp/renames.${listed[$a]}" "$tmp/renames.${listed[$b]}")" || lost
      twice="$(moved_apart "$shared" "$a" "$b" "$unlike")" || lost
      shared="$(common_all "$shared" "$unlike"$'\n'"$renamed")" || lost
      # What the base has got from one of the two is no change of that one any more.
      held_a="" held_b=""
      if [ -n "$(common "$shared" "$(common_all "$by_a" "$by_b")")" ]; then
        held_a="$(held "$(common_all "$shared" "$by_a")" "$a")" && held_b="$(held "$(common_all "$shared" "$by_b")" "$b")" || lost
        by_a="$(comm -23 <(common_all "$by_a" "$by_a") <(common_all "$held_a" "$held_a"))"
        by_b="$(comm -23 <(common_all "$by_b" "$by_b") <(common_all "$held_b" "$held_b"))"
      fi
      # Changed by both; or by one, or none, and the merge would change it all the same.
      back="$(revives "$(comm -23 <(common_all "$shared" "$shared") <(common_all "$by_a"$'\n'"$held_a" "$by_a"$'\n'"$held_a"))" "$a" "$b" "$by_a")" || lost
      back+=$'\n'"$(revives "$(comm -23 <(common_all "$shared" "$shared") <(common_all "$by_b"$'\n'"$held_b" "$by_b"$'\n'"$held_b"))" "$b" "$a" "$by_b")" || lost
      back+=$'\n'"$(revives "$held_a" "$a" "$b" "$by_a" held)" || lost
      back+=$'\n'"$(revives "$held_b" "$b" "$a" "$by_b" held)" || lost
      if [ -n "$advice" ]; then
        back+=$'\n'"$(swayed "$held_a" "$a" "$b")" || lost
        back+=$'\n'"$(swayed "$held_b" "$b" "$a")" || lost
      fi
      shared="$(common_all "$shared" "$(common_all "$by_a" "$by_b")"; grep . <<< "$back"$'\n'"$twice" | sort -u)"
    fi
    f="$(head -1 <<< "$shared")"
    if [ -n "$f" ]; then
      ! by="$(settled "$a" "$b" "$f")" || advice="$by${advice:+ ; $advice}"
      echo "lots-ouverts : deux lots ouverts touchent « $f » : $a et $b ; ${advice:+$advice ; sinon, }un fichier = un seul lot ouvert, le second attend l'entrée du premier"
      exit 1
    fi
    [ -z "$advice" ] || notes+=("lots-ouverts : à savoir : $advice")
  done
done
[ "${#notes[@]}" -eq 0 ] || printf '%s\n' "${notes[@]}"
echo "lots-ouverts : aucun fichier commun entre les ${#open[@]} lot(s) ouvert(s) de $tour"
