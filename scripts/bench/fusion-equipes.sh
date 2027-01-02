#!/usr/bin/env bash
# Audit method v2 (META-AUDIT change 7): the merge agent's script. Merges the teams' branches into the integration
# workshop ONE AT A TIME, in the order given (smallest and most central first), each followed by its checks:
#   scripts/bench/fusion-equipes.sh <tour-N> <zone> [<zone> …] [-- <gradle test filters…>]
# For each zone: the fresh review of its branch must exist (docs/audits/ultra/<tour-N>-<zone>-relecture.md, written
# BEFORE the merge: a review after the push came too late in rounds 1-3), committed in the branch, ending on the line
# « Verdict : 0 bloquant, 0 grave » with no open blocking or grave row (scripts/bench/relecture-verdict.py), then
# `git merge --no-ff eq/<tour-N>-<zone>`, then the bench's self-test on the merged code, the replay tests of fixed
# defects (scripts/bench/rejeu-defauts.sh, never none) and the team's targeted tests through the one Gradle queue; then
# the portal's traces of the merge, committed (docs/audits/ultra/portail/<date>-<tour>-<zone>/). A red step stops everything: the merge is undone (git merge --abort / reset to the commit before)
# and the zone is named. Never pushes.
set -euo pipefail
int="$(cd "$(dirname "$0")/../.." && pwd)"
tour="${1:?tour-N}"; shift
zones=(); filters=()
while [ $# -gt 0 ]; do
  if [ "$1" = "--" ]; then shift; filters=("$@"); break; fi
  zones+=("$1"); shift
done
cd "$int"
traces_root="docs/audits/ultra/portail"
# Socle du banc, point 5: the rules are frozen per batch of merges. The batch in progress is in portail-paquet.txt; a
# rule added while batch N is open is written « from_paquet N+1 … » ON ITS refusal line, and only applies from the next
# batch (scripts/bench/test_socle.py checks it). Only the main discussion moves the number, when it opens a batch.
# (No batch file: batch 1. « || true »: a failing substitution would end this script silently under set -e.)
paquet="$(sed -n 's/^paquet: *\([0-9][0-9]*\).*/\1/p' scripts/bench/portail-paquet.txt 2>/dev/null | sed -n 1p || true)"
from_paquet() { [ "${paquet:-1}" -ge "$1" ]; }
# The replay tests of a commit: the folders of docs/audits/ultra/rejeux/ (« _… » are kept failures, not tests).
replays() { git ls-tree --name-only "$1:docs/audits/ultra/rejeux" 2>/dev/null | grep -v '^_' | sort || true; }
# Batch mode (lot « porte-paquet », tour 9), driven by scripts/bench/porte-paquet.sh only: PS_PAQUET_ETAPE names the
# step and PS_PAQUET_LOT the batch's folder. « controle »: each zone's checks, its filters written to
# $PS_PAQUET_LOT/filtres-<zone>, no merge. « fusion »: the checks and the merge of each zone, recorded in
# $PS_PAQUET_LOT/fusions (« <zone> <merge sha> »), no self-test. « traces »: no check and no merge; each zone's portal
# traces, pointing at the batch's one self-test left in $PS_PAQUET_LOT. Unset: the portal as before, byte for byte.
etape="${PS_PAQUET_ETAPE:-}"
case "$etape" in ""|controle|fusion|traces) ;; *) echo "PS_PAQUET_ETAPE: controle, fusion or traces (got « $etape »)." >&2; exit 2 ;; esac
# (A new rule of the portal, frozen per batch: batch mode from_paquet 10, the batch after the one open when it was written.)
[ -z "$etape" ] || from_paquet 10 || { echo "Batch mode (PS_PAQUET_ETAPE) from_paquet 10 only (batch in progress: ${paquet:-1}): open batch 10 first." >&2; exit 2; }
[ -z "$etape" ] || [ -d "${PS_PAQUET_LOT:-}" ] || { echo "PS_PAQUET_ETAPE=$etape needs the batch's folder in PS_PAQUET_LOT." >&2; exit 2; }
# Tour 10, G1: every refusal is a row « echec » of docs/audits/registre-echecs.tsv (chantier <tour>-<zone>, source
# portail), every entry a row « ok », so scripts/bench/alerte-repetition.py sees a lot that goes round in circles.
# The refusals' rows stay uncommitted until the next traces' commit: the registry is not « uncommitted changes ».
registry="docs/audits/registre-echecs.tsv"
note() { [ ! -f scripts/bench/alerte-repetition.py ] || python3 -I scripts/bench/alerte-repetition.py note "$tour-$zone" "$zone" "$1" "" portail > /dev/null 2>&1 || true; }
# The commit a team's branch is compared with: what it and the integration both hold already. A lot built on another lot
# that entered since has several common ancestors (FUSION-BASES; pre-vol.sh's common_base, PREVOL-257, same method):
# « git merge-base » names only one of them, and what the others hold reads as this lot's own. They are put together in
# memory, as git's own merge does for its base. A text they disagree on keeps its conflict marks there: it differs
# from the branch, so it is still checked (a binary, or a file one of them deleted, is one version whole: the merge
# itself stops on it). git failing to put them together: refused, never read against one of them alone (what the
# others hold, taken back since, would not be seen).
common_base() { # <commit> <commit>
  local bases
  bases="$(git merge-base --all "$1" "$2")" || return 1
  # shellcheck disable=SC2086 # one word per base
  joined $bases || { echo "git cannot put the common ancestors of $1 and $2 together: the gate stops here." >&2; return 1; }
}
# These commits put together in memory. (Dated as the newest of them, never of this minute: the marks of a clash name
# the commit made just before, so the same commits put together twice would not be the same text.)
joined() { # <commit> [<commit> …]
  local one="$1" next tree rc day
  shift
  for next in "$@"; do
    rc=0
    tree="$(git merge-tree --write-tree --name-only "$one" "$next" 2> /dev/null)" || rc=$?
    [ "$rc" -le 1 ] && [ -n "$tree" ] || return 1
    day="@$(git show -s --format=%ct "$one" "$next" | sort -n | sed -n '$p') +0000" || return 1
    one="$(GIT_AUTHOR_NAME=portail GIT_AUTHOR_EMAIL=portail@localhost GIT_COMMITTER_NAME=portail GIT_COMMITTER_EMAIL=portail@localhost \
      GIT_AUTHOR_DATE="$day" GIT_COMMITTER_DATE="$day" git commit-tree "$(sed -n 1p <<< "$tree")" -p "$one" -p "$next" -m "portal: common base")" || return 1
  done
  printf '%s\n' "$one"
}
# The commit read, with the integration's commits the team merged in since replayed on it in memory: the branch as it would
# be had the team written nothing after its review. Fails (then the reading file by file alone decides) when a merge
# does not replay without a conflict, or brings what the integration does not hold.
replayed() { # <commit read> <branch> <head>
  local one at commit parents list
  one="$(git rev-parse "$1^{commit}")" || return 1
  at="$one"
  list="$(git rev-list --first-parent --reverse "$one..$2")" || return 1
  for commit in $list; do
    parents="$(git show -s --format=%P "$commit")"
    [ "${parents%% *}" = "$at" ] || return 1
    at="$commit"
    [ "$parents" != "${parents#* }" ] || continue # the team's own commit: what it wrote is not replayed, so it shows
    parents="${parents#* }"
    [ "$parents" = "${parents#* }" ] && git merge-base --is-ancestor "$parents" "$3" || return 1
    git merge-tree --write-tree "$one" "$parents" > /dev/null 2>&1 || return 1
    one="$(joined "$one" "$parents")" || return 1
  done
  [ "$at" = "$(git rev-parse "$2^{commit}")" ] || return 1 # (every commit up to the branch's head was seen)
  printf '%s\n' "$one"
}
# The files changed after the review, when the replay tells: every one the branch does not hold as the replay gives it, but
# one it holds as the integration has it (as merged since, or today's) and that the team had not changed when it was read:
# taken from there as it stands. (Nor has its change anywhere the merge put it, a file the integration renamed: the replay
# holds the integration's own.) The reading file by file keeps all it refused, and the review itself is no change.
set_right() { # <commit read> <branch> <replay> <review> <integration as merged since> <head> <file said changed>…
  local read="$1" branch="$2" replay="$3" review="$4" f moved side mb whole
  local sides=("$5" "$6")
  shift 6
  moved="$(differ "$replay" "$branch")" || return 1
  while IFS= read -r f; do
    [ -n "$f" ] && [ "$f" != "$review" ] || continue
    if ! grep -qxF -- "$f" <<< "$(printf '%s\n' "$@")"; then
      # (Boost mode: the tests look at the screenshots again after the merge.)
      [ "${PS_JUGE_BOOST:-0}" != 1 ] || [ "${f##*.}" != png ] || continue
      whole=0
      [ "$(git ls-tree --full-tree "$replay" -- "$f")" != "$(git ls-tree --full-tree "${sides[0]}" -- "$f")" ] || for side in "${sides[@]}"; do
        [ "$(git ls-tree --full-tree "$side" -- "$f")" = "$(git ls-tree --full-tree "$branch" -- "$f")" ] || continue
        mb="$(common_base "$read" "$side")" && [ -n "$mb" ] || continue
        [ "$(git ls-tree --full-tree "$mb" -- "$f")" != "$(git ls-tree --full-tree "$read" -- "$f")" ] || whole=1
      done
      [ "$whole" = 0 ] || continue
    fi
    printf ' %s' "$f"
  done <<< "$moved"
}
# The register is a set of lines: is <branch's> what the reviewed copy and the integration's give together? All of the
# integration's lines but those the reviewed lot had changed, all the lot's own, each as many times as written there, and
# none beyond. Where both changed the same row, the integration's is enough: one line of these first four cells the lot
# had changed into one other, and the integration has changed that very line too.
register_ok() { # <reviewed> <common base> <integration's> <branch's>
  awk -F '\t' '
    { n[side, $0]++; seen[$0] = $1 FS $2 FS $3 FS $4 }
    END {
      for (l in seen) {
        k = seen[l]
        if (n["t", l] && !n["b", l]) theirs[k]++
        if (n["o", l] && !n["b", l]) own[k]++
        if (n["b", l] && !n["o", l]) { left[k]++; if (!n["t", l]) both[k]++ }
      }
      for (l in seen) {
        o = n["o", l] + 0; b = n["b", l] + 0; t = n["t", l] + 0; have = n["l", l] + 0
        want = b && !o ? (t > b ? t - b : 0) : t
        if (t == b) want = o # (the integration left it as it was: the lot decides)
        if (o && !b && o > t) want = o
        if (have != want && !(have == 0 && o && !b && !t && theirs[seen[l]] && own[seen[l]] == 1 && left[seen[l]] == 1 && both[seen[l]] == 1)) exit 1
      }
    }' side=o "$1" side=b "$2" side=t "$3" side=l "$4"
}
# The files that are not the same in two commits (sorted, as comm reads them; [<path>…]: among those only). A file
# renamed is its old name and its new one: git shows the new one alone, and what was dropped or taken over goes unseen.
# A name with an accent as it is written: quoted, no file has it, and every « is it the same? » says yes.
differ() { local a="$1" b="$2"; shift 2; git -c core.quotePath=false diff --no-renames --name-only "$a" "$b" -- "$@" | sort; }
mode_of() { git ls-tree --full-tree "$1" -- "$2" | cut -d ' ' -f 1; } # <commit> <file> (nothing: not there)
zone=""
trap 'rc=$?; [ "$rc" -eq 0 ] || [ -z "$zone" ] || note echec; exit "$rc"' EXIT
[ -z "$(git status --porcelain --untracked-files=no | grep -v '^ T' | grep -vxF " M $registry")" ] || { echo "The integration workshop has uncommitted changes: commit or set them aside first." >&2; exit 2; }
# Tour 10, G9: boost mode (PS_JUGE_BOOST=1) loosens the portal (screenshots, control seat, judge); it needs a dated line
# « boost: actif <date> » in the ledger docs/audits/ultra/EN-COURS.md, so that nobody leaves it on by accident.
# (A new rule, frozen per batch: from_paquet 10; before, said « À VOIR ».)
# Tour 11, BOOST: the line expires by itself, at « jusqu'à <YYYY-MM-DD> <HH:MM> » (Belgian time) when it says so, else
# at the end of its day. PS_BOOST_NOW (seconds since 1970) stands for the clock in the tests.
boost_live() { # prints nothing and returns 0 when a line is live; else prints why
  local now="${PS_BOOST_NOW:-$(date +%s)}" line day until end last=""
  while IFS= read -r line; do
    day="$(printf '%s' "$line" | grep -Eo 'actif +[0-9]{4}-[0-9]{2}-[0-9]{2}' | grep -Eo '[0-9-]{10}')"
    until="$(printf '%s' "$line" | grep -Eo "jusqu.(à|a) +[0-9]{4}-[0-9]{2}-[0-9]{2}( +[0-9]{1,2}[:h][0-9]{2})?" | grep -Eo '[0-9]{4}-[0-9]{2}-[0-9]{2}( +[0-9]{1,2}[:h][0-9]{2})?' | tr h :)"
    [ -n "$until" ] || until="$day 23:59:59"
    end="$(TZ=Europe/Brussels date -d "$until" +%s 2> /dev/null)" || { last="ligne « boost: actif » illisible ($until)"; continue; }
    [ "$now" -lt "$end" ] && return 0
    last="ligne « boost: actif » expirée le $until (heure belge)"
  done < <(grep -E '^[-*[:space:]]*boost: *actif +[0-9]{4}-[0-9]{2}-[0-9]{2}' docs/audits/ultra/EN-COURS.md 2> /dev/null)
  printf '%s' "${last:-sans ligne datée « boost: actif <date> »}"
  return 1
}
if [ "${PS_JUGE_BOOST:-}" = 1 ] && ! boost_state="$(boost_live)"; then
  boost_why="PS_JUGE_BOOST=1 $boost_state dans docs/audits/ultra/EN-COURS.md : écrire la ligne « boost: actif <date> [jusqu'à <date> <HH:MM>] » (avec sa raison) ou retirer PS_JUGE_BOOST"
  if from_paquet 10; then echo "Mode boost refusé : $boost_why." >&2; exit 3; fi
  echo "À VOIR (refusé à partir du paquet 10) : $boost_why."
fi
for zone in "${zones[@]}"; do
  review="docs/audits/ultra/$tour-$zone-relecture.md"
  if [ "$etape" = traces ]; then
  # (Batch, traces step: what the « fusion » step checked and merged, read back.)
  text="$(git show "eq/$tour-$zone:$review")"
  read_sha="$(printf '%s\n' "$text" | sed -n 's/^.*[Rr]elu *: *\([0-9a-f]\{7,40\}\).*$/\1/p' | sed -n 1p)"
  merged="$(awk -v z="$zone" '$1 == z { m = $2 } END { print m }' "$PS_PAQUET_LOT/fusions")"
  [ -n "$merged" ] || { echo "$zone: no merge of this zone in the batch ($PS_PAQUET_LOT/fusions)." >&2; exit 3; }
  # (Never a trace for a merge the batch did not make and test: the merge is this zone's own « Merge team » of its
  # branch's head, in the history; the self-test ran on the batch's head « tete », and since it only docs/ moved.)
  tete_paquet="$(cat "$PS_PAQUET_LOT/tete" 2> /dev/null || true)"
  { [ "$(git log -1 --format=%s "$merged" 2> /dev/null)" = "Merge team $zone of $tour (audit ultra)" ] \
    && [ "$(git rev-parse -q --verify "$merged^2")" = "$(git rev-parse "eq/$tour-$zone")" ] \
    && [ -n "$tete_paquet" ] && git merge-base --is-ancestor "$merged" "$tete_paquet" \
    && git merge-base --is-ancestor "$tete_paquet" HEAD \
    && git diff --quiet "$tete_paquet" HEAD -- . ':(exclude)docs'; } \
    || { echo "$zone: $merged is not this batch's tested merge of eq/$tour-$zone (no trace written)." >&2; exit 3; }
  before="$(git rev-parse HEAD)"
  avant="$(git rev-parse "$merged^1")"
  base="$(common_base "$avant" "eq/$tour-$zone")"
  zone_filters=()
  while IFS= read -r f; do [ -z "$f" ] || zone_filters+=("$f"); done < "$PS_PAQUET_LOT/filtres-$zone"
  lot="$PS_PAQUET_LOT"
  else
  # Audit « banc crédible » 2, P4: the review is read in the branch only (a file left in the workshop, never committed,
  # was accepted and then missing from the history).
  text="$(git show "eq/$tour-$zone:$review" 2>/dev/null)" || true
  [ -n "$text" ] || { echo "$zone: no fresh review ($review) committed in eq/$tour-$zone: not merged." >&2; exit 3; }
  # PLAN-RESTE 4.0: the review names the commit it read (« relu : <sha> ») and nothing but the review itself changed
  # after it; its verdict says 0 blocking and 0 grave.
  read_sha="$(printf '%s\n' "$text" | sed -n 's/^.*[Rr]elu *: *\([0-9a-f]\{7,40\}\).*$/\1/p' | sed -n 1p)"
  [ -n "$read_sha" ] && git cat-file -e "$read_sha^{commit}" 2>/dev/null \
    || { echo "$zone: the review does not name the commit it read (« relu : <sha> »): not merged." >&2; exit 3; }
  # (A file changed after the review only because the team merged fx-int in, i.e. now equal to fx-int's, is not the team's.)
  said=()
  # fx-int as the team last merged it (the team may be behind today's fx-int), and what the reviewed commit held of it.
  fx="$(common_base "eq/$tour-$zone" HEAD)"
  mb="$(common_base "$read_sha" "$fx")"
  to_read="$(differ "$read_sha" "eq/$tour-$zone")"
  # What fx-int brought since and that is not in the branch as fx-int has it: a file dropped or put back during or after
  # the merge is as the review saw it, so it is not in the list above. One the team had changed too is in this list even
  # when nothing is wrong: the 3-way merge below tells.
  brought="$(differ "$mb" "$fx")"
  lost="$(comm -12 <(printf '%s\n' "$brought") <(printf '%s\n' "$(differ "$fx" "eq/$tour-$zone")"))"
  to_read="$(printf '%s\n' "$to_read" "$lost" | sort -u)"
  # The integration's own version (fx-int's as last merged, or today's) of a file the team had not changed when it was
  # read: a merge brought it. When the team had changed it, the integration's text alone means that the reviewed change
  # was taken back since: only the plain 3-way merge of both sides goes on (below; pre-vol.sh « came_by_merge », same rule).
  for side in "$fx" HEAD; do
    side_base="$(common_base "$read_sha" "$side")"
    by_hand="$({ differ "$side" "eq/$tour-$zone"; differ "$side_base" "$read_sha"; } | sort -u)"
    to_read="$(comm -12 <(printf '%s\n' "$to_read") <(printf '%s\n' "$by_hand"))"
  done
  while IFS= read -r f; do
    [ -n "$f" ] || continue
    if git cat-file -e "eq/$tour-$zone:$f" 2>/dev/null && git cat-file -e "$read_sha:$f" 2>/dev/null && git cat-file -e "$fx:$f" 2>/dev/null; then
      tdir="$(mktemp -d)"
      git show "$read_sha:$f" > "$tdir/o"; git show "$fx:$f" > "$tdir/t"
      git show "$mb:$f" > "$tdir/b" 2>/dev/null || : > "$tdir/b"
      git show "eq/$tour-$zone:$f" > "$tdir/l"
      # The mode a merge gives: the side that changed it. Any other one was set by hand after the review.
      mode="$(mode_of "$read_sha" "$f")"
      [ "$mode" != "$(mode_of "$mb" "$f")" ] || mode="$(mode_of "$fx" "$f")"
      same=0
      if [ "$(mode_of "eq/$tour-$zone" "$f")" != "$mode" ]; then :
      elif [ "$f" = docs/audits/ultra/corrections.tsv ]; then
        ! register_ok "$tdir/o" "$tdir/b" "$tdir/t" "$tdir/l" || same=1
      elif [ "${f##*.}" = json ] && python3 -I scripts/bench/json-merge-ok.py "$tdir/o" "$tdir/b" "$tdir/t" "$tdir/l" 2>/dev/null; then same=1
      elif git merge-file -p "$tdir/o" "$tdir/b" "$tdir/t" > "$tdir/m" 2>/dev/null && cmp -s "$tdir/m" "$tdir/l"; then same=1; fi
      rm -rf "${tdir:?}"
      [ "$same" = 1 ] && continue
    fi
    # Boost mode: screenshots are re-checked by the tests after the merge.
    if [ "${PS_JUGE_BOOST:-0}" = 1 ]; then case "$f" in *.png) continue ;; esac; fi
    said+=("$f")
  done <<< "$(grep -vxF "$review" <<< "$to_read" || true)"
  after="${said[*]-}"
  if replay="$(replayed "$read_sha" "eq/$tour-$zone" HEAD)"; then
    # Ancestors that contradict each other show their conflict marks in $fx, a text nobody has (REP-DECOUPE-APPROOT: 70
    # files said changed, none was): the replay tells. A file that is its very text is cleared, no other.
    # (git failing here: the reading file by file stands.)
    ! right="$(set_right "$read_sha" "eq/$tour-$zone" "$replay" "$review" "$fx" HEAD "${said[@]}")" || after="$right"
  fi
  [ -z "$after" ] || { echo "$zone: changed after the review ($read_sha): $after: not merged." >&2; exit 3; }
  # Audit « banc crédible » 2, P1: the verdict is the review's LAST line, no table row « bloquant »/« grave » is left
  # without « corrigé », and each replay the branch takes out of rejeux/ is named with its reason (relecture-verdict.py).
  base="$(common_base HEAD "eq/$tour-$zone")"
  removed="$(comm -23 <(replays "$base") <(replays "eq/$tour-$zone"))"
  # Review of the « portail » lot (M5): a replay kept but whose files the branch changes (its oracle, its gestures)
  # needs « rejeu changé : <id> : <raison> » too.
  changed="$(comm -12 <(replays "$base") <(replays "eq/$tour-$zone") | while read -r id; do
    git diff --quiet "$base" "eq/$tour-$zone" -- "docs/audits/ultra/rejeux/$id" || echo "changé:$id"; done)"
  # Second review of the « portail » lot (G2): red evidence (rouges-constates/<sha>/) the branch brings or changes is
  # named in its review (« rouge constaté : <sha> : rejoué sur <parent> : … »; third review, M9: the parent passed).
  evidence="$(differ "$base" "eq/$tour-$zone" docs/audits/ultra/rouges-constates \
    | sed -n 's#^docs/audits/ultra/rouges-constates/\([^/]*\)/.*#\1#p' | sort -u | while read -r sha; do
      echo "constat:$sha:$(git rev-parse -q --verify "$sha^1" 2>/dev/null || true)"; done)"
  # shellcheck disable=SC2086
  why="$(printf '%s\n' "$text" | python3 -I scripts/bench/relecture-verdict.py $removed $changed $evidence)" \
    || { echo "$zone: review refused: $why: not merged." >&2; exit 3; }
  # Only this script writes the portal's traces (D1): a branch never brings or changes one.
  touched="$(differ "$base" "eq/$tour-$zone" "$traces_root")"
  [ -z "$touched" ] || { echo "$zone: the branch touches the portal's traces: $touched: not merged." >&2; exit 3; }
  # Socle du banc, point 2: a lot writes its decisions in docs/decisions/<tour-N>-<zone>.md only (never in
  # docs/DECISIONS.md, which the portal alone extends, nor in another lot's file).
  decisions="$(differ "$base" "eq/$tour-$zone" docs/DECISIONS.md docs/decisions | grep -vxF "docs/decisions/$tour-$zone.md" || true)"
  # (A lot built on another brings that lot's file, untouched: decisions-empilees.sh, the pre-flight's own rule too.)
  if [ -n "$decisions" ] && kept="$(scripts/bench/decisions-empilees.sh "$base" "eq/$tour-$zone" <<< "$decisions" 2> /dev/null)"; then decisions="$kept"; fi
  decisions="$(tr '\n' ' ' <<< "$decisions" | sed 's/^ *$//')"
  if from_paquet 2 && [ -n "$decisions" ]; then echo "$zone: decisions written outside docs/decisions/$tour-$zone.md (docs/DECISIONS.md or another lot's file): $decisions: not merged." >&2; exit 3; fi
  # Socle du banc (review, moyen 3): only the main discussion moves the batch, when it opens one.
  moved_batch="$(differ "$base" "eq/$tour-$zone" scripts/bench/portail-paquet.txt)"
  if from_paquet 2 && [ -n "$moved_batch" ]; then echo "$zone: the branch moves the batch (scripts/bench/portail-paquet.txt): not merged." >&2; exit 3; fi
  # PLAN-RESTE 7.1 (from batch 2): the zone's report, read in the branch (docs/audits/ultra/<tour-N>-<zone>-rapport.md):
  # its « tests: » line gives the team's targeted tests, added to the filters given here; its list of paths names a
  # test of app/src/test (or, for the bench, a scripts/…/test_x.py or .sh) for each place; each replay the branch adds to rejeux/ has its last verdict there, « oracle
  # tenu » (scripts/bench/rapport-zone.py).
  report="docs/audits/ultra/$tour-$zone-rapport.md"
  added="$(comm -13 <(replays "$base") <(replays "eq/$tour-$zone") | sed 's/^/ajout:/')"
  report_out=""
  # shellcheck disable=SC2086
  if from_paquet 2 && ! report_out="$(python3 -I scripts/bench/rapport-zone.py "eq/$tour-$zone" "$report" $added)"; then echo "$zone: zone report refused: $(printf '%s' "$report_out" | tr '\n' ';'): not merged." >&2; exit 7; fi
  # AUDIT-ULTRA §13.9 (lot « portail3 », from batch 4): a lot that says it fixes a blocking or grave defect adds its
  # replay. One line per defect fixed in the zone report, « corrige: <id> | gravité: … | rejeu: <id du rejeu> » (or
  # « … | rejeu impossible : <raison> »); a grave the tables know (verdicts.tsv turned « corrigé », the round's triage
  # named by the report or a commit) cannot go without its line (scripts/bench/rapport-zone.py --corrections).
  fix_out=""
  # shellcheck disable=SC2086
  if from_paquet 4 && ! fix_out="$(python3 -I scripts/bench/rapport-zone.py --corrections "eq/$tour-$zone" "$report" "base:$base" "tete:$(git rev-parse HEAD)" "tour:$tour" $added)"; then echo "$zone: fix without its replay: $(printf '%s' "$fix_out" | tr '\n' ';'): not merged." >&2; exit 8; fi
  # AUDIT-ULTRA §13.5, last point (lot « portail4 », from batch 7): no lot of the tutorial enters before a fresh
  # beginner replayed it on the lot's branch. A lot that changes the tutorial zone (code and resources of src/main:
  # …/tuto/, …/tutos/, i18n/*/tuto*.json; PianoRoll.kt when its report says « tuto ») carries, per control seat,
  # « controle: <id> | code testé: <sha> | bloqués: 0 | graves neufs: 0 » in its zone report: <sha> a commit of the
  # branch not older than its last change of the tutorial, <id> a seat whose report is in the branch and names the
  # same commit (scripts/bench/rapport-zone.py, its « --tuto » mode). A lot outside the zone: nothing asked, nothing said.
  # The bench writes the seats of the small lots (« eq/p-<n> ») in sieges/petites/ (the pre-flight's seats_of).
  tuto_out=""; seats="$tour"; [ "$tour" != p ] || seats=petites
  # Boost mode (Benjamin, 2026-11-19): the tutorial's control seat is played at the final big check, not per lot.
  if from_paquet 7 && ! tuto_out="$(python3 -I scripts/bench/rapport-zone.py --tuto "eq/$tour-$zone" "$report" "base:$base" "tete:$(git rev-parse HEAD)" "tour:$seats")"; then
    if [ "${PS_JUGE_BOOST:-}" = 1 ]; then echo "$zone: tutorial lot, control seat deferred to the final check (PS_JUGE_BOOST, boost mode)"
    else echo "$zone: tutorial lot without its control seat: $(printf '%s' "$tuto_out" | tr '\n' ';'): not merged." >&2; exit 10; fi
  fi
  # PLAN-REPARATIONS-CONSTATEES.md, rule 5 (lot « constate », from batch 8): a repair is « done » only when a tester saw
  # it. In docs/audits/ultra/corrections.tsv a lot writes « tenté » (or « pas pris »), never « corrigé », « rejoué » (the
  # portal's, set below after the merge) nor « constaté » (the chief's, after a control seat); nor the sorter's
  # acceptance sentence or seat of origin. Its own lines are those neither the base nor the integration's head has
  # (scripts/bench/reparations.py --lot).
  states_out=""
  # Boost mode (Benjamin, 2026-11-19): tour 9's sorter wrote no register lines, so a lot's own « tenté » / « pas pris »
  # lines go in; a line that says a reserved state (« corrigé », « rejoué », « constaté ») is still refused. (grep reads to
  # the end: « -q » left at the first match, printf died of it and, with pipefail, the reserved state went in.)
  boost_states_ok() { [ "${PS_JUGE_BOOST:-}" = 1 ] && ! printf '%s' "$states_out" | grep 'says « \(corrigé\|rejoué\|constaté\) »' >/dev/null && echo "$zone: the lot writes its own register lines, accepted in boost mode"; }
  if from_paquet 8 && ! states_out="$(python3 -I scripts/bench/reparations.py --lot "eq/$tour-$zone" "base:$base" "tete:$(git rev-parse HEAD)")" && ! boost_states_ok; then echo "$zone: the lot gives itself a state of the repairs register: $(printf '%s' "$states_out" | tr '\n' ';'): not merged." >&2; exit 11; fi
  zone_filters=("${filters[@]}")
  while IFS= read -r f; do [ -z "$f" ] || zone_filters+=("$f"); done < <(printf '%s\n' "$report_out" | sed -n 's/^filtre: //p')
  # PLAN-RESTE 7.1: a team branch never brings a symbolic link (a third-party checkout linked in, a secret linked out).
  links="$(git ls-tree -r "eq/$tour-$zone" | awk '$1 == "120000" {print $4}')"
  [ -z "$links" ] || { echo "$zone: symbolic link(s) in the branch: $links: not merged." >&2; exit 6; }
  [ -z "$etape" ] || printf '%s\n' "${zone_filters[@]}" > "$PS_PAQUET_LOT/filtres-$zone"
  if [ "$etape" = controle ]; then echo "$zone: checks passed (batch, controle step)"; continue; fi
  before="$(git rev-parse HEAD)"
  if ! git merge --no-ff -m "Merge team $zone of $tour (audit ultra)" "eq/$tour-$zone"; then
    git merge --abort || true
    echo "$zone: merge conflict: undone. The team rebases on fx-int and comes back." >&2; exit 4
  fi
  # Audit « banc crédible » 2, P1: a merge without any replay test is refused (moving the one replay out of rejeux/
  # took the self-test away with it).
  if [ -z "$(replays HEAD)" ]; then
    git reset --keep "$before"
    echo "$zone: no replay test left in docs/audits/ultra/rejeux/ after the merge: undone." >&2; exit 5
  fi
  avant="$before"
  if [ "$etape" = fusion ]; then echo "$zone $(git rev-parse HEAD)" >> "$PS_PAQUET_LOT/fusions"; echo "$zone: merged (batch, fusion step)"; continue; fi
  fi
  if [ "$etape" != traces ]; then
  args=(:app:testDebugUnitTest)
  for f in "${zone_filters[@]}"; do args+=(--tests "$f"); done
  # The self-test (every Bench*, Tour*AppProof*, Tour*IdleTest and @KnownDefect class, the bench's scripts, the judge)
  # always runs on the merged code: PLAN-RESTE 7.7, once, as the gate of the repository's replays' first lot (never
  # PS_REJEUX_DIR's), whose summary, stamp, judge and JUnit results rejeu-defauts.sh leaves in $lot for the traces;
  # then the team's filters.
  lot="$(mktemp -d)"
  green=1
  env -u PS_REJEUX_DIR PS_REJEUX_SELFTEST="$lot" scripts/bench/rejeu-defauts.sh > "$lot/rejeux.txt" 2>&1 || green=0
  cat "$lot/rejeux.txt"
  [ -f "$lot/selftest.ok" ] || green=0
  if [ "$green" -eq 1 ] && [ ${#zone_filters[@]} -gt 0 ]; then scripts/bench/gradle-file.sh "${args[@]}" || green=0; fi
  if [ "$green" -eq 0 ]; then
    git reset --keep "$before"
    echo "$zone: red after the merge (self-test, replays or tests; kept in $lot): undone." >&2; exit 5
  fi
  fi
  # Audit « banc crédible » 2, D1: the portal's traces of this merge (the self-test's summary, stamp and judge, and
  # fusion.txt) are committed right after it, so every figure quoted later can be checked; verifie-chantier.py counts
  # « fusion sans trace du portail » for a merge without them.
  [ "$etape" = traces ] || merged="$(git rev-parse HEAD)"
  # Review of the « portail » lot (M2): any step that fails from here to the traces' commit undoes the merge too, and
  # leaves no half-written traces.
  trace=""
  computed=()
  # (What a failed step after the checks takes back: the trace folder, the computed files, the merge itself.)
  clean_merge() {
    [ -z "$trace" ] || rm -rf "${trace:?}"
    # The files fuse-reports.py and tableau-de-bord.py wrote: back to the merge's version, or gone when it had none.
    for f in "${computed[@]}"; do
      if git cat-file -e "HEAD:$f" 2>/dev/null; then git checkout -q HEAD -- "$f" 2>/dev/null || true; else rm -f -- "$f"; fi
    done
    # From HEAD, not the index: a failed traces' commit after « git add » has the index's line staged already.
    git checkout -q HEAD -- docs/DECISIONS.md 2>/dev/null || true
    git reset -q --keep "$before"
  }
  undo_merge() {
    clean_merge
    echo "$zone: a step after the checks failed (traces of the portal): undone (kept in $lot)." >&2
    exit 5
  }
  trap undo_merge ERR
  trace="$traces_root/$(date -u +%F)-$tour-$zone"
  n=2
  while [ -e "$trace" ]; do trace="$traces_root/$(date -u +%F)-$tour-$zone-$n"; n=$((n + 1)); done
  mkdir -p "$trace"
  cp "$lot/selftest-resume.txt" "$lot/selftest.ok" "$lot/selftest-chantier.txt" "$trace/"
  { echo "fusion: $merged"; echo "branche: eq/$tour-$zone"; echo "tete: $(git rev-parse "eq/$tour-$zone")"
    echo "relecture: $review"; echo "relu: $read_sha"; [ ${#zone_filters[@]} -eq 0 ] || echo "filtres: ${zone_filters[*]}"
    if [ "$etape" = traces ]; then
      [ -s "$lot/commun" ] || echo "$trace" > "$lot/commun"
      echo "paquet: ${zones[*]}"; echo "selftest commun: $(cat "$lot/commun")"
    fi
    echo "rejeux :"; sed 's/^/  /' "$lot/rejeux.txt"; } > "$trace/fusion.txt"
  # The judge again, with the traces there (the self-test's ran before them and counted this merge « sans trace »);
  # it reads the lot's summary, sealed with its JUnit results (the trace keeps no XML).
  python3 -I scripts/bench/verifie-chantier.py --resume "$lot/selftest-resume.txt" > "$trace/selftest-chantier.txt" 2>&1 || true
  # AUDIT-ULTRA §13.9 (lot « portail3 », from batch 4): a lot never makes the judge go up. Its count here, the traces
  # in place, against the count of the previous portal trace: the one of the last « Portal traces of the merge … »
  # commit before this merge, found by the history (the folders' names sort by date and zone, not by time). The gaps
  # named are the new ones: lines the previous trace did not have, the shas cut to 7 letters on both sides (older
  # traces print 9 letters, newer ones 8). Nothing to compare with (no previous trace, or one without its count):
  # said, and the lot goes on. A judge without its « chantier : » line counts as a judge gone up.
  count_of() { sed -n 's/^chantier : \([0-9][0-9]*\) écart.*/\1/p' | tail -1; }
  short_shas() { sed -E 's/\b([0-9a-f]{7})[0-9a-f]{1,33}\b/\1/g'; }
  judge_now="$(count_of < "$trace/selftest-chantier.txt")"
  if [ "$etape" = traces ] && [ -n "$judge_now" ]; then
    # (Batch: the merges of the zones still to trace have no traces yet; their « fusion sans trace » are owed by the
    # next steps, not counted here. The next zone's trace and the next lot compare against the true count.)
    owed="$(awk -v z="$zone" 'f { print substr($2, 1, 7) } $1 == z { f = 1 }' "$lot/fusions" \
      | awk 'NR == FNR { p[$1] = 1; next } / : fusion sans trace du portail$/ && (substr($1, 1, 7) in p)' - "$trace/selftest-chantier.txt" | wc -l)"
    if [ "$owed" -gt 0 ]; then
      judge_now=$((judge_now - owed)); echo "$zone: judge: $owed « fusion sans trace » of this batch's next zones, traced next: not counted"
    fi
  fi
  prev_commit="$(git log -1 --format=%H --grep='^Portal traces of the merge ' "$before" -- "$traces_root" || true)"
  prev_file=""; prev_text=""
  [ -z "$prev_commit" ] || prev_file="$(git diff-tree --no-commit-id --name-only -r "$prev_commit" -- "$traces_root" | grep '/selftest-chantier\.txt$' | sed -n 1p || true)"
  [ -z "$prev_file" ] || prev_text="$(git show "$prev_commit:$prev_file" 2>/dev/null || true)"
  judge_prev="$(printf '%s\n' "$prev_text" | count_of)"
  judge_why=""
  if [ -z "$judge_now" ]; then
    judge_why="the judge printed no « chantier : N écarts » line"
  elif [ -z "$prev_commit" ]; then
    echo "$zone: judge: $judge_now écarts (no previous portal trace: not compared)"
  elif [ -z "$judge_prev" ]; then
    echo "$zone: judge: $judge_now écarts (the previous portal trace, of $(git rev-parse --short "$prev_commit"), has no « chantier : » line: not compared)"
  else
    echo "$zone: judge: $judge_now écarts (previous portal trace: $judge_prev, $(dirname "$prev_file"))"
    if [ "$judge_now" -gt "$judge_prev" ]; then
      # (Each line as the judge printed it, beside its form with short shas: the second is compared, the first said.)
      new_gaps="$(grep -v '^chantier : ' "$trace/selftest-chantier.txt" | short_shas | paste -d '\t' <(grep -v '^chantier : ' "$trace/selftest-chantier.txt") - \
        | awk -F '\t' 'NR == FNR { seen[$0] = 1; next } !($2 in seen) { print $1 }' <(printf '%s\n' "$prev_text" | short_shas) - | sed -n 1,12p | tr '\n' ';' || true)"
      judge_why="the judge goes up ($judge_prev → $judge_now écarts since $(dirname "$prev_file")); new gap(s): $new_gaps"
    fi
  fi
  if [ -n "$judge_why" ]; then
    # (The judge's lines of this merge stay in the lot, the trace folder going away with the merge.)
    cp "$trace/selftest-chantier.txt" "$lot/selftest-chantier-apres.txt"
    # Boost mode of the tour 9 repair (Benjamin, 2026-11-19, « 1A »): the last portal trace is from tour 6, so the
    # judge's gaps already on the integration count as new; with PS_JUGE_BOOST=1 a judge gone up is said, not refused.
    if [ "${PS_JUGE_BOOST:-}" = 1 ]; then echo "$zone: $judge_why — said, not refused (PS_JUGE_BOOST, boost mode)"
    elif from_paquet 4; then clean_merge; echo "$zone: $judge_why: undone (kept in $lot)." >&2; exit 9; fi
    echo "$zone: $judge_why — refused from batch 4 (batch in progress: ${paquet:-1})"
  fi
  # Socle du banc, point 2: the lot's decisions file, listed once at the end of docs/DECISIONS.md.
  scripts/bench/decisions-index.sh "$tour" "$zone"
  index=(); [ ! -f docs/DECISIONS.md ] || index=(docs/DECISIONS.md)
  # (G1: the entry's row « ok », with the refusals' rows written since the last traces' commit; a later failure takes
  # stays in the workshop, uncommitted, when a later step fails: the refusal row follows it.)
  if [ -f "$registry" ] && [ -f scripts/bench/alerte-repetition.py ]; then note ok; index+=("$registry"); fi
  # PLAN-REPARATIONS-CONSTATEES.md, rule 5 (lot « constate », from batch 8): « rejoué » is the portal's. Each line of
  # docs/audits/ultra/corrections.tsv the lot brought in « tenté » whose proof held on the merged head (a replay of
  # rejeux/ « oracle tenu » in this merge's self-test, or a test among the filters run green above) becomes « rejoué »,
  # written in the traces' commit (taken back with the merge when a later step fails).
  if from_paquet 8 && [ -f docs/audits/ultra/corrections.tsv ] && [ -f scripts/bench/reparations.py ]; then
    computed+=(docs/audits/ultra/corrections.tsv)
    proofs=(); for f in "${zone_filters[@]}"; do proofs+=("filtre:$f"); done
    # Batch traces: the head before this zone's merge is $avant (scoped: clean_merge still resets to $before).
    ( [ "$etape" != traces ] || before="$avant"
      python3 -I scripts/bench/reparations.py --rejoue "eq/$tour-$zone" "base:$base" "tete:$before" "rejeux:$lot/rejeux.txt" "fusion:$merged" "${proofs[@]}" ) | sed "s/^/$zone: /"
    git diff --quiet -- docs/audits/ultra/corrections.tsv || index+=(docs/audits/ultra/corrections.tsv)
  fi
  # PLAN-RESTE 7.1: the round's reports fused again (the new keys into base.tsv) and the dashboard recomputed on every
  # round, on the merged code; what they write goes into the traces' commit.
  round="docs/audits/ultra/sieges/$tour"
  # (Its failure undoes the merge: a rule of the portal, frozen until batch 2 like the others.)
  if from_paquet 2 && [ -d "$round" ] && [ -f scripts/bench/fuse-reports.py ] && [ -f scripts/bench/tableau-de-bord.py ]; then
    computed+=(docs/audits/ultra/base.tsv "$round/clusters.md" "$round/clusters-complet.md" "$round/promesses.tsv" "$round/incidents-banc.tsv")
    python3 -I scripts/bench/fuse-reports.py "$round" --tour "$tour" --maj-base > /dev/null
    mapfile -t rounds < <(find docs/audits/ultra/sieges -mindepth 1 -maxdepth 1 -type d -name 'tour-[0-9]*' | sort -V)
    computed+=("${rounds[-1]}/tableau-de-bord.md")
    # (Its trace folder and DECISIONS.md, committed with the dashboard just below, are not « fichiers non commités ».)
    PS_PORTAIL_ECRIT="$trace ${index[*]}" python3 -I scripts/bench/tableau-de-bord.py "${rounds[@]}" > /dev/null
    for f in "${computed[@]}"; do if [ -f "$f" ]; then index+=("$f"); fi; done
  fi
  git add -- "$trace" "${index[@]}"
  git commit -q -m "Portal traces of the merge of $zone ($tour)" -- "$trace" "${index[@]}"
  trap - ERR
  [ "$etape" = traces ] || rm -rf "${lot:?}"
  echo "$zone: merged ($(git rev-parse --short "$merged")), traces in $trace"
done
