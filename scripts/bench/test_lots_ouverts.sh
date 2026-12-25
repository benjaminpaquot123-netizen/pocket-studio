#!/usr/bin/env bash
# Fast test of scripts/bench/lots-ouverts.sh (G3) on a toy repository. Seconds, no Gradle.
#   scripts/bench/test_lots_ouverts.sh
# Tour 11, LO-ABAND: an abandoned team branch is not an open lot. Abandoned = named in scripts/bench/lots-abandonnes.txt
# (« <branch> <date> <reason> »), or no commit for PS_LOTS_ABANDON_JOURS days (14 by default); the tool says which
# branches it leaves aside.
set -uo pipefail
src="$(cd "$(dirname "$0")/../.." && pwd)"
t="$(mktemp -d)"
trap 'rm -rf "$t"' EXIT
cd "$t" || exit 2
export GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_NOSYSTEM=1
git init -q -b fx-int .
git config user.name essai; git config user.email essai@localhost; git config commit.gpgsign false
mkdir -p scripts/bench src
cp "$src/scripts/bench/lots-ouverts.sh" scripts/bench/
echo base > README.md; echo k > src/keep.txt
git add README.md src/keep.txt scripts/bench/lots-ouverts.sh && git commit -q -m base
reds=0
lot() { # <zone> <date> <file> …
  local zone="$1" when="$2" f; shift 2
  git checkout -q -b "eq/tour-9-$zone" fx-int
  for f in "$@"; do echo "$zone" >> "$f"; git add "$f"; done
  GIT_COMMITTER_DATE="$when" GIT_AUTHOR_DATE="$when" git commit -q -m "work of $zone"
  git checkout -q fx-int
}
now="$(date -u +%Y-%m-%dT%H:%M:%SZ)"
old="$(date -u -d '30 days ago' +%Y-%m-%dT%H:%M:%SZ)"
check() { # <label> <expected exit> <needle> <args…>
  local label="$1" want="$2" needle="$3" rc=0 out; shift 3
  out="$(scripts/bench/lots-ouverts.sh "$@" 2>&1)" || rc=$?
  if [ "$rc" -eq "$want" ] && grep -qF -- "$needle" <<< "$out"; then echo "vert  $label"
  else reds=$((reds + 1)); echo "ROUGE $label: exit $rc (want $want), output: $out"; fi
}
lot a "$now" src/commun.txt
lot b "$now" src/commun.txt src/b.txt
check "two open lots on one file: refused" 1 "eq/tour-9-a et eq/tour-9-b" tour-9
# b named as abandoned: no longer an open lot.
printf '# Lots abandonnés\neq/tour-9-b 2026-12-01 remplacé par eq/tour-9-c\n' > scripts/bench/lots-abandonnes.txt
check "a branch named abandoned is not an open lot" 0 "eq/tour-9-b (abandonnée" tour-9
check "the file of an abandoned lot is free" 0 "fichiers libres" tour-9 --libres src/b.txt
rm scripts/bench/lots-abandonnes.txt
check "without the list, b is open again" 1 "eq/tour-9-a et eq/tour-9-b" tour-9
# A branch with no commit for 30 days: abandoned; with a longer delay asked, open.
git branch -q -D eq/tour-9-b
lot vieux "$old" src/commun.txt
check "a branch with no commit for 30 days is not an open lot" 0 "eq/tour-9-vieux (abandonnée" tour-9
PS_LOTS_ABANDON_JOURS=60 check "with 60 days asked, it is open" 1 "eq/tour-9-a et eq/tour-9-vieux" tour-9
# The pre-flight asks for one branch: an abandoned one asked explicitly still counts (it is the lot being checked).
check "the branch asked by --branche always counts" 1 "eq/tour-9-a et eq/tour-9-vieux" tour-9 --branche eq/tour-9-vieux
# REP-BANC-RELAIS: a relay lot starts from the finished head of another open lot (docs/audits/ultra/METHODE-RAPIDE.md).
for b in $(git for-each-ref --format='%(refname:short)' 'refs/heads/eq/*'); do git branch -q -D "$b"; done
on() { # <zone> <file> …: one more commit on this lot's branch
  local zone="$1" f; shift
  git checkout -q "eq/tour-9-$zone"
  for f in "$@"; do echo "$zone" >> "$f"; git add "$f"; done
  git commit -q -m "more work of $zone"
  git checkout -q fx-int
}
stack() { # <zone> <its predecessor> <file> …: a lot that starts from another one's head
  git branch -q "eq/tour-9-$1" "eq/tour-9-$2"
  on "$1" "${@:3}"
}
check_not() { # <label> <text the output must not hold> <args…>
  local label="$1" bad="$2" out; shift 2
  out="$(scripts/bench/lots-ouverts.sh "$@" 2>&1)"
  if grep -qF -- "$bad" <<< "$out"; then reds=$((reds + 1)); echo "ROUGE $label: output: $out"; else echo "vert  $label"; fi
}
# 1. The head of one is an ancestor of the other: the same file is allowed, along a whole chain.
lot un "$now" src/commun.txt src/un.txt
stack deux un src/commun.txt src/deux.txt
check "1: a lot stacked on another may change the same file" 0 "aucun fichier commun entre les 2 lot(s)" tour-9
check "1: the same, asked for the relay" 0 "aucun fichier commun" tour-9 --branche eq/tour-9-deux
check "1: the same, asked for the predecessor" 0 "aucun fichier commun" tour-9 --branche eq/tour-9-un
stack trois deux src/commun.txt
check "1: a chain of three lots" 0 "aucun fichier commun entre les 3 lot(s)" tour-9
# 2. Side by side: refused, also when both start from one same third lot.
stack quatre deux src/commun.txt
check "2: two lots side by side on one third lot: refused" 1 "« src/commun.txt » : eq/tour-9-quatre et eq/tour-9-trois" tour-9
check_not "2: these two are not told to merge each other" "fusionne la tête" tour-9
git branch -q -D eq/tour-9-quatre
# A relay just opened has its predecessor's very head: the two pass, and their files stay held for a third lot.
git branch -q eq/tour-9-neuf eq/tour-9-trois
check "1: a relay with no commit yet" 0 "aucun fichier commun entre les 4 lot(s)" tour-9
check "1: the files of two lots on one head stay held" 1 "« src/commun.txt »" tour-9 --libres src/commun.txt
lot tiers "$now" src/commun.txt
git branch -q -D eq/tour-9-un eq/tour-9-deux
check "2: a third lot against two lots on one head: refused" 1 "eq/tour-9-neuf et eq/tour-9-tiers" tour-9
git branch -q eq/tour-9-un eq/tour-9-trois~2; git branch -q eq/tour-9-deux eq/tour-9-trois~1
git branch -q -D eq/tour-9-tiers eq/tour-9-neuf
# 3. --libres --depuis: the files of the lots the new one starts from are free, those of any other lot are taken.
check "3: without --depuis, the predecessor's file is taken" 1 "« src/un.txt » est déjà dans un lot ouvert (eq/tour-9-un)" tour-9 --libres src/un.txt
check "3: free when only the predecessor holds it" 0 "fichiers libres" tour-9 --depuis eq/tour-9-trois --libres src/commun.txt
check "3: free too for the predecessor's own predecessor" 0 "fichiers libres" tour-9 --depuis eq/tour-9-trois --libres src/un.txt src/deux.txt
check "3: the option may follow the files" 0 "fichiers libres" tour-9 --libres src/un.txt --depuis eq/tour-9-trois
check "3: a commit is a starting point too" 0 "fichiers libres" tour-9 --depuis "$(git rev-parse eq/tour-9-deux)" --libres src/un.txt
check "3: taken as soon as another lot holds it" 1 "(eq/tour-9-trois)" tour-9 --depuis eq/tour-9-deux --libres src/commun.txt
lot cinq "$now" src/cinq.txt
check "3: a lot outside the chain holds its file" 1 "(eq/tour-9-cinq)" tour-9 --depuis eq/tour-9-trois --libres src/cinq.txt
check "3: free with both starting points" 0 "fichiers libres" tour-9 --depuis eq/tour-9-trois --depuis eq/tour-9-cinq --libres src/cinq.txt src/un.txt
check "3: an unknown starting point is an error" 2 "introuvable" tour-9 --depuis eq/tour-9-faute --libres src/un.txt
check "3: --depuis goes with --libres" 2 "usage" tour-9 --depuis eq/tour-9-trois
git branch -q -D eq/tour-9-cinq eq/tour-9-trois
# 4. The predecessor pushes a correction after the relay started: the message says which head to merge.
start="$(git rev-parse eq/tour-9-un)"
on un src/commun.txt
check "4: the relay is told to merge the head" 1 "fusionne la tête de eq/tour-9-un dans eq/tour-9-deux" tour-9 --branche eq/tour-9-deux
check "4: every pair: the message names the head too" 1 "fusionne la tête de eq/tour-9-un dans eq/tour-9-deux" tour-9
git checkout -q eq/tour-9-deux && { git merge -q eq/tour-9-un > /dev/null 2>&1 || { git checkout -q --theirs src/commun.txt; git add src/commun.txt; git commit -q -m "merge un"; }; }
git checkout -q fx-int
check "4: the head merged, the pair passes" 0 "aucun fichier commun" tour-9
# A correction on another file: no common file, the pair passes but the relay is told.
on un src/correction.txt
check "4: a correction elsewhere: passes, with the advice" 0 "fusionne la tête de eq/tour-9-un dans eq/tour-9-deux" tour-9
check "4: --libres from the old head: the same advice" 1 "fusionne la tête de eq/tour-9-un" tour-9 --depuis "$start" --libres src/correction.txt
# What both hold stays held: a third lot on the predecessor's first file is refused whatever the correction.
lot six "$now" src/un.txt
check "4: the predecessor's first files stay held after its correction" 1 "« src/un.txt »" tour-9 --branche eq/tour-9-six
check "4: and are not free" 1 "« src/un.txt »" tour-9 --libres src/un.txt
# Fresh review: a chain of three whose first lot is corrected; siblings whose third lot moved; names and options.
wipe() { local b; for b in $(git for-each-ref --format='%(refname:short)' 'refs/heads/eq/*'); do git branch -q -D "$b"; done; }
wipe
lot un "$now" src/f.txt
stack deux un src/c.txt
stack trois deux src/f.txt
start="$(git rev-parse eq/tour-9-un)"
on un src/g.txt
check "review: a chain, its first lot corrected elsewhere: passes, with the advice" 0 "fusionne la tête de eq/tour-9-un dans eq/tour-9-trois" tour-9 --branche eq/tour-9-trois
on un src/f.txt
check "review: a chain, its first lot corrected on the same file: the head to merge" 1 "fusionne la tête de eq/tour-9-un dans eq/tour-9-trois" tour-9 --branche eq/tour-9-trois
wipe
lot un "$now" src/a.txt
start="$(git rev-parse eq/tour-9-un)"
stack deux un src/z.txt
stack trois un src/z.txt
on un src/b.txt
check "review: siblings of a third lot that moved: refused" 1 "« src/z.txt »" tour-9 --branche eq/tour-9-trois
check "review: they are told not to merge each other" 1 "partis d'un même troisième lot, ne les fusionne pas entre eux" tour-9 --branche eq/tour-9-trois
git branch -q -D eq/tour-9-trois
stack aval un src/y.txt
check "review: --libres names a file with the lot that changed it" 1 "« src/y.txt » est déjà dans un lot ouvert (eq/tour-9-aval)" tour-9 --depuis "$start" --libres src/b.txt src/y.txt
check "review: an empty starting point is a usage error" 2 "usage" tour-9 --depuis "" --libres src/a.txt
check "review: --branche on an unknown branch is an error, not a green" 2 "introuvable" tour-9 --branche eq/tour-9-faute
lot accent "$now" "src/é b.txt"
check "review: a file with an accent is held" 1 "« src/é b.txt »" tour-9 --libres "src/é b.txt"
# Second fresh review: the middle lot of a chain merges what the first one pushed. The last lot, which only inherits the
# middle one's old commit on the file, is told to merge the middle lot, not the first one; then it passes. Until then it
# is refused (fourth review): git shows the very same graph for two lots side by side that a third one merged.
take() { # <zone> <other zone>: this lot merges the other one's head and settles src/f.txt
  git checkout -q "eq/tour-9-$1"
  git merge -q "eq/tour-9-$2" > /dev/null 2>&1 || { git checkout -q --theirs src/f.txt; git add src/f.txt; git commit -q -m "merge $2"; }
  git checkout -q fx-int
}
wipe
lot un "$now" src/a.txt
stack deux un src/f.txt
stack trois deux src/c.txt
on un src/f.txt
take deux un
middle="si eq/tour-9-trois est parti de eq/tour-9-deux, fusionne la tête de eq/tour-9-deux dans eq/tour-9-trois"
check "review 2: the middle lot settled the file: the last lot is told to merge it" 1 "$middle" tour-9 --branche eq/tour-9-trois
check "review 2: the same, every pair" 1 "$middle" tour-9
on un src/g.txt
check "review 4: the first lot moves elsewhere: still the middle lot to merge" 1 "$middle" tour-9
take trois deux
check "review 4: the middle lot merged: the last lot passes" 0 "aucun fichier commun" tour-9 --branche eq/tour-9-trois
check "review 4: the same, every pair" 0 "aucun fichier commun entre les 3 lot(s)" tour-9
wipe
lot un "$now" src/f.txt src/h.txt
lot deux "$now" src/f.txt
stack trois deux src/c.txt
check "review 2: two lots side by side under a chain: refused" 1 "« src/f.txt »" tour-9 --branche eq/tour-9-deux
take deux un
check "review 2: the middle lot merged the other one: the last lot is told to merge it" 1 "fusionne la tête de eq/tour-9-deux dans eq/tour-9-trois" tour-9 --branche eq/tour-9-trois
on trois src/f.txt
check "review 2: the last lot changes the file itself: refused" 1 "« src/f.txt »" tour-9 --branche eq/tour-9-trois
check "review 2: a starting point with no name is a usage error" 2 "usage" tour-9 --depuis origin/ --libres src/a.txt
# Third fresh review: a third lot that holds both does not settle two lots side by side (phrase 2: always refused).
wipe
lot a "$now" src/f.txt
lot b "$now" src/f.txt
stack c a src/c.txt
take c b
check "review 3: two lots side by side, a third one merged both: refused" 1 "« src/f.txt » : eq/tour-9-a et eq/tour-9-b" tour-9
check "review 3: the same, asked for one of them" 1 "« src/f.txt » : eq/tour-9-a et eq/tour-9-b" tour-9 --branche eq/tour-9-b
on a src/ailleurs.txt
check "review 4: the same, then one of the two moves elsewhere: still refused" 1 "« src/f.txt » : eq/tour-9-a et eq/tour-9-b" tour-9
check "review 4: the same, asked for one of them" 1 "« src/f.txt » : eq/tour-9-a et eq/tour-9-b" tour-9 --branche eq/tour-9-b
wipe
lot a "$now" src/g.txt
stack b a src/f.txt
stack c a src/f.txt
stack d b src/d.txt
take d c
check "review 3: the same, both started from one third lot" 1 "« src/f.txt » : eq/tour-9-b et eq/tour-9-c" tour-9
on b src/ailleurs.txt
check "review 4: the same, both started from one third lot" 1 "« src/f.txt » : eq/tour-9-b et eq/tour-9-c" tour-9
# Fifth fresh review: the last lot of a chain merged the first one itself; the middle one is still told to merge the first.
wipe
lot un "$now" src/f.txt
stack deux un src/f.txt
stack trois deux src/c.txt
on un src/f.txt
take trois un
on deux src/d.txt
check "review 5: the last lot merged the first one: the middle lot is told to merge the first one" 1 "si eq/tour-9-deux est parti de eq/tour-9-un, fusionne la tête de eq/tour-9-un dans eq/tour-9-deux" tour-9 --branche eq/tour-9-deux
# BANC-LOTS-01: two lots that carry the same change, copied into two commits, are no conflict; two lots that change the
# same file each its own way are still refused.
copy() { # <zone> <zone it copies> …: this lot carries its own copy (another commit) of the head commit of the other one
  local zone="$1" o; shift
  git rev-parse -q --verify "eq/tour-9-$zone" > /dev/null || git branch -q "eq/tour-9-$zone" fx-int
  git checkout -q "eq/tour-9-$zone"
  for o in "$@"; do git cherry-pick "eq/tour-9-$o" > /dev/null 2>&1; git commit -q --amend -m "copy of $o in $zone"; done
  git checkout -q fx-int
}
write() { # <zone> <file> <text>: one more commit, the file now holds this text
  git checkout -q "eq/tour-9-$1"; printf "$3" > "$2"; git add "$2"; git commit -q -m "write $2 in $1"; git checkout -q fx-int
}
seq 1 40 > src/i18n.txt; printf 'un\0deux' > src/image.bin; printf 'if a:\n  b\nc\n' > src/marge.txt
for block in 1 2 3; do printf 'a\nb\nc\nd\ne\nf\ng\n'; done > src/blocs.txt
git add src/i18n.txt src/image.bin src/marge.txt src/blocs.txt; git commit -q -m "more base files"
edit() { # <zone> <line number>: one more commit, this line of src/i18n.txt changed by this lot
  git checkout -q "eq/tour-9-$1"; sed -i "$2s/\$/ $1/" src/i18n.txt; git add src/i18n.txt; git commit -q -m "line $2 in $1"; git checkout -q fx-int
}
wipe
lot zones "$now" src/i18n.txt src/zones.txt
copy un zones
copy deux zones
git branch -q -D eq/tour-9-zones
if [ "$(git rev-parse eq/tour-9-un)" != "$(git rev-parse eq/tour-9-deux)" ]; then echo "vert  copie: the two copies are two commits"
else reds=$((reds + 1)); echo "ROUGE copie: the two copies are one commit"; fi
check "copie: the same change copied in two lots: accepted" 0 "aucun fichier commun entre les 2 lot(s)" tour-9
check "copie: the same, asked for one of them" 0 "aucun fichier commun" tour-9 --branche eq/tour-9-un
check "copie: the file stays held for a new lot" 1 "« src/i18n.txt »" tour-9 --libres src/i18n.txt
edit un 3
check "copie: one of the two changes the file besides: accepted" 0 "aucun fichier commun" tour-9
check "copie: the same, asked for the other one" 0 "aucun fichier commun" tour-9 --branche eq/tour-9-deux
edit deux 20
check "copie: each changes the file besides: refused" 1 "« src/i18n.txt » : eq/tour-9-deux et eq/tour-9-un" tour-9
check "copie: the same, asked for one of them" 1 "« src/i18n.txt » : eq/tour-9-deux et eq/tour-9-un" tour-9 --branche eq/tour-9-un
wipe
lot zones "$now" src/a-copie.txt
copy un zones
copy deux zones
git branch -q -D eq/tour-9-zones
on un src/z.txt
on deux src/z.txt
check "copie: a real conflict behind a copied file is still found" 1 "« src/z.txt »" tour-9
# The same change of one file, in commits that differ elsewhere.
wipe
lot un "$now" src/un.txt
lot deux "$now" src/deux.txt
for z in un deux; do
  git checkout -q "eq/tour-9-$z"; sed -i '5s/$/ zones/' src/i18n.txt; echo "$z" >> "src/$z.txt"
  git add src/i18n.txt "src/$z.txt"; git commit -q -m "zones, and $z"; git checkout -q fx-int
done
check "copie: the same change of this file in two different commits: accepted" 0 "aucun fichier commun" tour-9
# Nearly the same is not the same: margins, a binary file, a file's mode.
wipe
lot un "$now" src/un.txt
lot deux "$now" src/deux.txt
write un src/marge.txt 'if a:\n  b\n  c\n'
write deux src/marge.txt 'if a:\n  b\n    c\n'
check "copie: two changes that differ by their margin only: refused" 1 "« src/marge.txt »" tour-9
wipe
lot un "$now" src/un.txt
lot deux "$now" src/deux.txt
write un src/image.bin 'un\0trois'
write deux src/image.bin 'un\0quatre'
check "copie: two changes of one binary file: refused" 1 "« src/image.bin »" tour-9
wipe
lot un "$now" src/un.txt
lot deux "$now" src/deux.txt
write un src/image.bin 'un\0trois'
write deux src/image.bin 'un\0trois'
check "copie: the same change of one binary file: accepted" 0 "aucun fichier commun" tour-9
# A lot whose only change of its own on the file is in a merge has changed it too.
wipe
lot zones "$now" src/i18n.txt
copy un zones
copy deux zones
git branch -q -D eq/tour-9-zones
edit deux 20
git branch -q cote fx-int; git checkout -q cote; echo cote > src/cote.txt; git add src/cote.txt; git commit -q -m cote
git checkout -q eq/tour-9-un; git merge -q --no-commit cote > /dev/null 2>&1; sed -i '9s/$/ in the merge/' src/i18n.txt
git add src/i18n.txt; git commit -q -m "merge cote, and a change"; git checkout -q fx-int
check "copie: a change made inside a merge counts: refused" 1 "« src/i18n.txt »" tour-9
git branch -q -D cote
# A merge that settles a conflict by keeping one side whole is a choice of this lot: « git log --cc » shows nothing of it.
wipe
lot un "$now" src/un.txt
lot deux "$now" src/deux.txt
sides() { # two branches that change the same two lines of src/i18n.txt
  local side
  for side in ici la; do
    git checkout -q -b "$side" fx-int; sed -i "10s/\$/ $side/;30s/\$/ $side/" src/i18n.txt; git add src/i18n.txt; git commit -q -m "$side"
  done
  git checkout -q fx-int
}
sides
settle() { # <zone> <side kept> <other side>: this lot holds a copy of both sides, merged, and keeps the first one
  git checkout -q "eq/tour-9-$1"; git cherry-pick "$2" > /dev/null 2>&1; git commit -q --amend -m "$2 in $1"
  git branch -q -D autre 2> /dev/null; git checkout -q -b autre fx-int; git cherry-pick "$3" > /dev/null 2>&1; git commit -q --amend -m "$3 for $1"
  git checkout -q "eq/tour-9-$1"; git merge -q autre > /dev/null 2>&1; git checkout -q "$2" -- src/i18n.txt; git add src/i18n.txt
  git commit -q -m "merge, $2 kept"; git checkout -q fx-int
}
settle un ici la
settle deux la ici
check "copie: two merges that settle one conflict each its own way: refused" 1 "« src/i18n.txt »" tour-9
git branch -q -D ici la autre
# A copy the other lot has undone is no longer held by it.
wipe
lot zones "$now" src/un.txt
edit zones 5
copy un zones
copy deux zones
git branch -q -D eq/tour-9-zones
git checkout -q eq/tour-9-deux; git revert --no-edit HEAD > /dev/null 2>&1; git checkout -q fx-int
edit deux 5
check "copie: one lot undoes the copy and changes the same line its own way: refused" 1 "« src/i18n.txt »" tour-9
# When the tool cannot work the changes out (a full disk, a git that stops), it never accepts.
wipe
lot un "$now" src/a.txt
lot deux "$now" src/a.txt
fake="$(mktemp -d)"
for lost in names.forward names.back new touched changes merges; do
  printf '#!/bin/sh\nd="$(%s "$@")"; mkdir "$d/%s"; echo "$d"\n' "$(command -v mktemp)" "$lost" > "$fake/mktemp"; chmod +x "$fake/mktemp"
  PATH="$fake:$PATH" check "copie: the list « $lost » cannot be written: not accepted" 2 "impossible de comparer" tour-9
done
rm "$fake/mktemp"
printf '#!/bin/sh\n[ "$1" != patch-id ] || { cat > /dev/null; exit 1; }\nexec "%s" "$@"\n' "$(command -v git)" > "$fake/git"; chmod +x "$fake/git"
PATH="$fake:$PATH" check "copie: git patch-id fails: not accepted" 2 "impossible de comparer" tour-9
rm -rf "$fake"
# The same text changed at two places that look alike is two changes.
wipe
lot un "$now" src/un.txt
lot deux "$now" src/deux.txt
write un src/blocs.txt "$(printf 'a\\nb\\nc\\nd\\ne\\nf\\ng\\n%.0s' 1 2 3 | sed 's/d/neuf/1')"
write deux src/blocs.txt "$(printf 'a\\nb\\nc\\nd\\ne\\nf\\ng\\n%.0s' 1 2 3 | sed 's/d/neuf/2')"
check "copie: the same text changed at two places: refused" 1 "« src/blocs.txt »" tour-9
# Nor does a line number tell the place: one lot has added such a block above, so line 18 is no longer the same line.
wipe
lot un "$now" src/un.txt
lot deux "$now" src/deux.txt
git checkout -q eq/tour-9-un; { printf 'a\nb\nc\nd\ne\nf\ng\n'; cat src/blocs.txt; } > src/plus.txt; mv src/plus.txt src/blocs.txt
git add src/blocs.txt; git commit -q -m "a block above"; git checkout -q fx-int
for z in un deux; do
  git checkout -q "eq/tour-9-$z"; sed -i '18s/d/neuf/' src/blocs.txt; git add src/blocs.txt; git commit -q -m "line 18 in $z"; git checkout -q fx-int
done
check "copie: the same line number, another place: refused" 1 "« src/blocs.txt »" tour-9
# A block the lot itself has added is not the block of the base, even when each is the only one of its kind in its file.
git checkout -q fx-int; { printf 'a\nb\nc\nd\ne\nf\ng\n'; seq 1 20; } > src/bloc.txt; git add src/bloc.txt; git commit -q -m "one block"
wipe
lot un "$now" src/un.txt
lot deux "$now" src/deux.txt
git checkout -q eq/tour-9-un; sed -i '2s/$/ un/;6s/$/ un/' src/bloc.txt; printf 'a\nb\nc\nd\ne\nf\ng\n' >> src/bloc.txt
git add src/bloc.txt; git commit -q -m "the block moves"; sed -i 's/^d$/neuf/' src/bloc.txt; sed -i '4s/.*/d/' src/bloc.txt
git add src/bloc.txt; git commit -q -m "its line d"
git checkout -q eq/tour-9-deux; sed -i '4s/d/neuf/' src/bloc.txt; git add src/bloc.txt; git commit -q -m "line d of the base"; git checkout -q fx-int
check "copie: the same text, in a block the lot has added: refused" 1 "« src/bloc.txt »" tour-9
# git patch-id reads a line up to its NUL only (a file git takes for text: no NUL in its first 8000 bytes).
git checkout -q fx-int; { seq 1 3000; printf 'fin\0x\n'; } > src/nul.txt; git add src/nul.txt; git commit -q -m "a late NUL"
wipe
lot un "$now" src/un.txt
lot deux "$now" src/deux.txt
for z in un deux; do
  git checkout -q "eq/tour-9-$z"; { seq 1 3000; printf 'neu\0%s\n' "$z"; } > src/nul.txt; git add src/nul.txt; git commit -q -m "NUL in $z"; git checkout -q fx-int
done
check "copie: two lines that differ after a NUL: refused" 1 "« src/nul.txt »" tour-9
# A real copy stays one when its lot had already added lines above it.
wipe
lot zones "$now" src/zones.txt
edit zones 30
lot un "$now" src/un.txt
git checkout -q eq/tour-9-un; sed -i '1i above' src/i18n.txt; git add src/i18n.txt; git commit -q -m above; git checkout -q fx-int
copy un zones
copy deux zones
git branch -q -D eq/tour-9-zones
check "copie: the copy sits lower in one of the two lots: accepted" 0 "aucun fichier commun" tour-9
# A copied change does not hide that a lot has renamed the file: that is a change of its own.
move() { # <zone> <new name>: one more commit, src/i18n.txt renamed
  git checkout -q "eq/tour-9-$1"; git mv src/i18n.txt "$2"; git commit -q -m "rename in $1"; git checkout -q fx-int
}
renames() { # two lots with a copy of one change of src/i18n.txt
  wipe
  lot zones "$now" src/i18n.txt
  copy un zones
  copy deux zones
  git branch -q -D eq/tour-9-zones
}
renames; move un src/j.txt
check "copie: one lot renames the file, the other only holds the copy: accepted" 0 "aucun fichier commun" tour-9
edit deux 3
check "copie: one lot renames the file, the other one changes it: refused" 1 "« src/i18n.txt »" tour-9
renames; move un src/j.txt; move deux src/k.txt
check "copie: each renames the file its own way: refused" 1 "« src/i18n.txt »" tour-9
renames; move un src/j.txt; move deux src/j.txt
check "copie: the same renaming in both: accepted" 0 "aucun fichier commun" tour-9
# A lot that renames a file changes the old name too: the other lot works on that one.
wipe
lot un "$now" src/un.txt
lot deux "$now" src/deux.txt
move un src/j.txt
write un src/j.txt "un's own text"
check "a file renamed by a lot: its old name is not free" 1 "« src/i18n.txt »" tour-9 --libres src/i18n.txt
edit deux 3
check "renamed then changed under the new name by one, changed by the other: refused" 1 "« src/i18n.txt »" tour-9
check "the same, asked for one of the two lots" 1 "« src/i18n.txt »" tour-9 --branche eq/tour-9-deux
renames; move un src/j.txt; write un src/j.txt "un's own text"
check "copie: renamed then changed by one, the other only holds the copy: accepted" 0 "aucun fichier commun" tour-9
renames; move un src/j.txt; move deux src/j.txt
git checkout -q eq/tour-9-un; sed -i '3s/$/ un/' src/j.txt; git add src/j.txt; git commit -q -m "line 3 in un"; git checkout -q fx-int
check "copie: the same renaming in both, then changed by one: accepted" 0 "aucun fichier commun" tour-9
write un src/own-un.txt un; write deux src/own-deux.txt deux
check "copie: the same, each with other work of its own: accepted" 0 "aucun fichier commun" tour-9
write deux src/j.txt "deux's own text"
check "copie: the same, then changed by the other too: refused" 1 "« src/j.txt »" tour-9
# A file gone from both, its text put elsewhere by each: a merge would keep both, without a word.
cut_up() { # <zone> <lines per piece>: one commit, src/i18n.txt cut into pieces named after the lot
  git checkout -q "eq/tour-9-$1"; into="src/piece-$1-"; split -l "$2" src/i18n.txt "$into"; git rm -q src/i18n.txt
  git add "$into"*; git commit -q -m "split by $1"; git checkout -q fx-int
}
renames; cut_up un 20; cut_up deux 10
check "copie: one file split by each its own way: refused" 1 "« src/i18n.txt »" tour-9
check "copie: the same, asked for one of the two lots" 1 "« src/i18n.txt »" tour-9 --branche eq/tour-9-un
apart_twice() { # <zone> <new name>: src/i18n.txt renamed in two commits (a copy, then the old one deleted)
  git checkout -q "eq/tour-9-$1"; cp src/i18n.txt "$2"; git add "$2"; git commit -q -m "copied in $1"
  git rm -q src/i18n.txt; git commit -q -m "removed in $1"; git checkout -q fx-int
}
renames; apart_twice un src/j.txt; apart_twice deux src/k.txt
check "copie: renamed in two commits, each its own way: refused" 1 "« src/i18n.txt »" tour-9
renames; cut_up un 20
git checkout -q eq/tour-9-deux; git rm -q src/i18n.txt; git commit -q -m "removed in deux"; git checkout -q fx-int
check "copie: split by one, only deleted by the other: accepted" 0 "aucun fichier commun" tour-9
# The same when the renaming is made inside a merge.
move_in_merge() { # <zone> <new name>: the lot merges a branch of its own and renames src/i18n.txt in the merge commit
  git branch -q cote fx-int; git checkout -q cote; echo "$1" > "src/side-$1.txt"; git add "src/side-$1.txt"; git commit -q -m "side of $1"
  git checkout -q "eq/tour-9-$1"; git merge -q --no-ff --no-commit cote > /dev/null 2>&1; git mv src/i18n.txt "$2"; git commit -q -m "merge in $1"
  git checkout -q fx-int; git branch -q -D cote
}
renames; move_in_merge un src/j.txt
check "copie: one lot renames the file in a merge, the other only holds the copy: accepted" 0 "aucun fichier commun" tour-9
edit deux 3
check "copie: one lot renames the file in a merge, the other one changes it: refused" 1 "« src/i18n.txt »" tour-9
renames; move_in_merge un src/j.txt; move deux src/k.txt
check "copie: each renames the file its own way, one in a merge: refused" 1 "« src/i18n.txt »" tour-9
renames; move_in_merge un src/j.txt; move_in_merge deux src/k.txt
check "copie: each renames the file its own way, both in a merge: refused" 1 "« src/i18n.txt »" tour-9
# Renamed by both, then renamed back by one: a merge would lose the way back.
renames; move un src/j.txt; move deux src/j.txt
git checkout -q eq/tour-9-un; git mv src/j.txt src/i18n.txt; git commit -q -m "back in un"; git checkout -q fx-int
check "copie: the same renaming in both, undone by one: refused" 1 "touchent « src/" tour-9
wipe
lot un "$now" src/un.txt
lot deux "$now" src/deux.txt
move un src/j.txt; move deux src/j.txt
git checkout -q eq/tour-9-un; git mv src/j.txt src/i18n.txt; git commit -q -m "back in un"; git checkout -q fx-int
check "copie: a renaming alone, undone by one: refused" 1 "touchent « src/" tour-9
# A copy undone in any way: the merge would bring it back without a word.
at() { # <zone> <sed script> …: one commit per script, on the only file src/i18n.txt or src/j.txt of the lot
  local z="$1" x f; shift; git checkout -q "eq/tour-9-$z"
  for x in "$@"; do f=src/i18n.txt; [ -f "$f" ] || f=src/j.txt; sed -i "$x" "$f"; git add "$f"; git commit -q -m "$x in $z"; done
  git checkout -q fx-int
}
twins() { # two lots that each add « C » to lines 10 and 20, in one commit
  wipe
  lot zones "$now" src/zones.txt; git checkout -q eq/tour-9-zones; sed -i '10s/$/ C/;20s/$/ C/' src/i18n.txt; git add src/i18n.txt; git commit -q -m "C"; git checkout -q fx-int
  copy un zones
  copy deux zones
  git branch -q -D eq/tour-9-zones
}
twins; at un '12s/$/ un/' '10s/ C//;20s/ C//'
check "copie: undone after a change next to it: refused" 1 "« src/i18n.txt »" tour-9
twins; at un '10s/ C//' '20s/ C//'
check "copie: undone in two commits: refused" 1 "« src/i18n.txt »" tour-9
twins; at un '10s/ C//;30s/$/ un/'
check "copie: undone in part, among other changes: refused" 1 "« src/i18n.txt »" tour-9
check "copie: the same, asked for the other lot" 1 "« src/i18n.txt »" tour-9 --branche eq/tour-9-deux
twins; move un src/j.txt; at un '10s/ C//;20s/ C//'
check "copie: undone after a renaming: refused" 1 "touchent « src/" tour-9
twins
git branch -q cote fx-int; git checkout -q cote; echo side > src/side.txt; git add src/side.txt; git commit -q -m side
git checkout -q eq/tour-9-un; git merge -q --no-ff --no-commit cote > /dev/null 2>&1; sed -i '10s/ C//' src/i18n.txt; git add src/i18n.txt; git commit -q -m merge
git checkout -q fx-int; git branch -q -D cote
check "copie: undone inside a merge: refused" 1 "« src/i18n.txt »" tour-9
twins; at un '30s/$/ un/' '5s/$/ un/'
check "copie: the copy kept, other lines changed by one: accepted" 0 "aucun fichier commun" tour-9
fake="$(mktemp -d)"
printf '#!/bin/sh\ncase " $* " in *" merge-tree "*) exit 1 ;; esac\nexec "%s" "$@"\n' "$(command -v git)" > "$fake/git"; chmod +x "$fake/git"
PATH="$fake:$PATH" check "copie: git merge-tree fails: not accepted" 2 "impossible de comparer" tour-9
rm -rf "$fake"
twins; at un '10s/ C/ C2/;20s/ C//'
check "copie: undone in part, with a clash elsewhere in the file: refused" 1 "« src/i18n.txt »" tour-9
check "copie: the same, asked for the other lot" 1 "« src/i18n.txt »" tour-9 --branche eq/tour-9-deux
twins; at un '10s/ C/ C2/'
check "copie: the copied line changed again by one: accepted" 0 "aucun fichier commun" tour-9
lot trois "$now" src/image.bin; lot zones "$now" src/image.bin; copy quatre trois; git branch -q -D eq/tour-9-trois eq/tour-9-zones eq/tour-9-un
copy cinq quatre; write cinq src/image.bin 'un\0cinq'
check "copie: a copied binary file changed again by one: accepted" 0 "aucun fichier commun" tour-9
twins; move un src/k.txt
git checkout -q eq/tour-9-un; git mv src/k.txt src/l.txt; git commit -q -m "again"; git mv src/l.txt src/j.txt; git commit -q -m "and again"; git checkout -q fx-int
check "copie: renamed three times by one, the copy kept: accepted" 0 "aucun fichier commun" tour-9
at un '10s/ C//;20s/ C//;30s/$/ un/'
check "copie: undone after three renamings: refused" 1 "touchent « src/" tour-9
# The base has moved, one lot has merged it without a touch of its own: that is no change of this lot.
twins; at un '30s/$/ un/'
git checkout -q fx-int; sed -i '2s/$/ base/' src/i18n.txt; git add src/i18n.txt; git commit -q -m "the base moves"
git checkout -q eq/tour-9-deux; git merge -q --no-edit fx-int; git checkout -q fx-int
check "copie: the base merged by one lot, the other changes the file: accepted" 0 "aucun fichier commun" tour-9
at deux '35s/$/ deux/'
check "copie: the same, both change the file: refused" 1 "« src/i18n.txt »" tour-9
twins; at un '30s/$/ un/;10s/ C/ C2/'
git checkout -q fx-int; sed -i '38s/$/ base/' src/i18n.txt; git add src/i18n.txt; git commit -q -m "the base moves"
git checkout -q eq/tour-9-deux; git merge -q --no-edit fx-int; git checkout -q fx-int
check "copie: the same, the copied line changed again: accepted" 0 "aucun fichier commun" tour-9
# --libres --depuis: a list that cannot be read is not « free ».
fake="$(mktemp -d)"
printf '#!/bin/sh\ncase " $* " in *" --name-only "*" %s "*) exit 1 ;; esac\nexec "%s" "$@"\n' "$(git rev-parse eq/tour-9-un~1)" "$(command -v git)" > "$fake/git"; chmod +x "$fake/git"
PATH="$fake:$PATH" check "copie: --libres --depuis, git log fails: not free" 2 "impossible de comparer" tour-9 --depuis "$(git rev-parse eq/tour-9-un~1)" --libres src/i18n.txt
rm -rf "$fake"
# A file renamed in two commits (a copy of it, then the old one deleted): git follows it, so must the tool.
twins; git checkout -q eq/tour-9-un; cp src/i18n.txt src/j.txt; git add src/j.txt; git commit -q -m "j"
git rm -q src/i18n.txt; git commit -q -m "no more i18n"; git checkout -q fx-int
check "copie: renamed in two commits, the copy kept: accepted" 0 "aucun fichier commun" tour-9
at un '10s/ C//;20s/ C//'
check "copie: renamed in two commits, then undone: refused" 1 "« src/j.txt »" tour-9
check "copie: the same, asked for the other lot" 1 "« src/j.txt »" tour-9 --branche eq/tour-9-deux
# Renamed by both, then renamed again by one: git stops on the names, not on what it puts back in the file.
again() { git checkout -q eq/tour-9-un; git mv src/j.txt src/k.txt; git commit -q -m "again"; git checkout -q fx-int; }
twins; move un src/j.txt; move deux src/j.txt; at un '30s/$/ un/'; again
check "copie: changed and renamed again by one, the copy kept: accepted" 0 "aucun fichier commun" tour-9
git checkout -q eq/tour-9-un; sed -i '10s/ C//;20s/ C//' src/k.txt; git add src/k.txt; git commit -q -m "undone"; git checkout -q fx-int
check "copie: renamed again by one, then undone: refused" 1 "touchent « src/" tour-9
check "copie: the same, asked for the other lot" 1 "touchent « src/" tour-9 --branche eq/tour-9-deux
# The answer does not depend on the branch in the working folder.
twins; git checkout -q eq/tour-9-un
check "copie: asked from the branch of a lot: accepted" 0 "aucun fichier commun" tour-9 --base fx-int
git checkout -q -b sans fx-int; git rm -q src/i18n.txt; git commit -q -m "without it"
check "copie: asked from a branch without the file: accepted" 0 "aucun fichier commun" tour-9 --base fx-int
git checkout -q fx-int; git branch -q -D sans
# With a clash elsewhere in the file: the mode and the last empty lines come back too.
wipe; lot zones "$now" src/zones.txt; git checkout -q eq/tour-9-zones
sed -i '10s/$/ C/' src/i18n.txt; printf '\n\n' >> src/i18n.txt; chmod +x src/i18n.txt; git add src/i18n.txt; git commit -q -m "C, mode, end"; git checkout -q fx-int
copy un zones; copy deux zones; git branch -q -D eq/tour-9-zones
at un '10s/ C/ C2/'
check "copie: with a mode and empty last lines, one line changed again: accepted" 0 "aucun fichier commun" tour-9
git branch -q garde eq/tour-9-un
git checkout -q eq/tour-9-un; chmod -x src/i18n.txt; git add src/i18n.txt; git commit -q -m "mode undone"; git checkout -q fx-int
check "copie: the mode undone, with a clash in the file: refused" 1 "« src/i18n.txt »" tour-9
git branch -q -f eq/tour-9-un garde; git branch -q -D garde
at un '41,42d'
check "copie: the last empty lines undone, with a clash in the file: refused" 1 "« src/i18n.txt »" tour-9
git branch -q -D eq/tour-9-un eq/tour-9-deux; lot zones "$now" src/zones.txt; git checkout -q eq/tour-9-zones
printf 'end' >> src/i18n.txt; git add src/i18n.txt; git commit -q -m "no end of line"; printf '\n' >> src/i18n.txt; sed -i '10s/$/ C/' src/i18n.txt; git add src/i18n.txt; git commit -q -m "C, end of line"; git checkout -q fx-int
git branch -q eq/tour-9-un eq/tour-9-zones~1; git branch -q eq/tour-9-deux eq/tour-9-zones~1; copy un zones; copy deux zones; git branch -q -D eq/tour-9-zones
at un '10s/ C/ C2/'
git checkout -q eq/tour-9-un; truncate -s -1 src/i18n.txt; git add src/i18n.txt; git commit -q -m "end of line undone"; git checkout -q fx-int
check "copie: the last end of line undone, with a clash in the file: refused" 1 "« src/i18n.txt »" tour-9
# A relay that holds only the copy, on a lot that changes the file its own way.
twins; at un '30s/$/ un/'
git branch -q eq/tour-9-bas fx-int; at bas '2s/$/ bas/'
git branch -q -D eq/tour-9-trois 2> /dev/null; git branch -q eq/tour-9-trois eq/tour-9-bas; copy trois deux; git branch -q -D eq/tour-9-deux
check "copie: a relay with the copy, its first lot changes the file too: refused" 1 "« src/i18n.txt »" tour-9 --branche eq/tour-9-trois
# The base has got the copies meanwhile, under other commits (packet 49): a lot that brings nothing more to the file than
# what the base holds is in nobody's way there; as soon as it does, or would undo the other lot's work, it is.
held() { # fx-int gets its own copy of the two changes of deux (C, then D on the same line); un has only the first
  twins; at deux '10s/ C/ C D/'; at un '30s/$/ un/'
  git branch -q -f avant fx-int
}
enter() { git cherry-pick -x "$@" > /dev/null 2>&1; } # (-x: never the very same commit, even within one second)
leave() { git checkout -q fx-int; git reset -q --hard avant; }
held
check "base: a second copy the base does not hold: refused" 1 "« src/i18n.txt »" tour-9
enter eq/tour-9-deux~1
check "base: only the first copy is in the base: refused" 1 "« src/i18n.txt »" tour-9
enter eq/tour-9-deux
check "base: both copies are in the base under other commits: accepted" 0 "aucun fichier commun" tour-9
check "base: the same, asked for one lot" 0 "aucun fichier commun" tour-9 --branche eq/tour-9-un
check "base: the same, asked for the other lot" 0 "aucun fichier commun" tour-9 --branche eq/tour-9-deux
sed -i '2s/$/ base/' src/i18n.txt; git add src/i18n.txt; git commit -q -m "the base moves on in this file"
check "base: the same, the base has moved on in this file: accepted" 0 "aucun fichier commun" tour-9
fake="$(mktemp -d)"
printf '#!/bin/sh\ncase " $* " in *" merge-tree "*) exit 2 ;; esac\nexec "%s" "$@"\n' "$(command -v git)" > "$fake/git"; chmod +x "$fake/git"
PATH="$fake:$PATH" check "base: the trial merge fails: not accepted" 2 "impossible de comparer" tour-9
rm -rf "$fake"
at deux '35s/$/ deux/'
check "base: the lot also changes the file its own way: refused" 1 "« src/i18n.txt »" tour-9
leave; held; enter eq/tour-9-deux~1 eq/tour-9-deux; sed -i '10s/ C D//' src/i18n.txt; git add src/i18n.txt; git commit -q -m "undone in the base"
check "base: the base has undone the copies since: refused" 1 "« src/i18n.txt »" tour-9
# The other lot starts from the base that holds the copies and takes them out: the old copy would bring them back.
leave; held; enter eq/tour-9-deux~1 eq/tour-9-deux; git branch -q -f eq/tour-9-un fx-int; at un '10s/ C D//'
check "base: the other lot takes out what the base got: refused" 1 "« src/i18n.txt »" tour-9
check "base: the same, asked for the other lot" 1 "« src/i18n.txt »" tour-9 --branche eq/tour-9-deux
git branch -q -f eq/tour-9-un fx-int; at un '30s/$/ un/'
check "base: the other lot starts from there and keeps them: accepted" 0 "aucun fichier commun" tour-9
# A relay that takes out a line of the lot it started from: the commit they share decides what git keeps, by who enters first.
shared() { # un: C on line 10, then line 30; deux starts from its first commit; the base gets the copies of both
  leave; wipe; lot un "$now" src/un.txt; at un '10s/$/ C/'; git branch -q eq/tour-9-deux eq/tour-9-un; at un '30s/$/ un/'
  enter eq/tour-9-un~1 eq/tour-9-un
}
shared; at deux '10s/ C//' '20s/$/ deux/'
check "base: a relay takes out a line of its first lot, held by the base: refused" 1 "« src/i18n.txt »" tour-9
check "base: the same, asked for the relay" 1 "« src/i18n.txt »" tour-9 --branche eq/tour-9-deux
git branch -q eq/tour-9-socle eq/tour-9-un~1
check "base: the same, a third open lot holds the commit they share: refused" 1 "« src/i18n.txt »" tour-9
git branch -q -D eq/tour-9-socle
shared; at deux '20s/$/ deux/'
check "base: a relay that keeps the line: accepted" 0 "aucun fichier commun" tour-9
git checkout -q eq/tour-9-un; git merge -q --no-edit fx-int; git checkout -q fx-int
sed -i '10s/ C//' src/i18n.txt; git add src/i18n.txt; git commit -q -m "C undone in the base"
check "base: the same, the first lot has merged the base, which then undid the line: refused" 1 "« src/i18n.txt »" tour-9
leave; git branch -q -D avant
# A submodule moved by both lots: git holds no text for it.
module() { # <zone> <commit>
  git checkout -q "eq/tour-9-$1"; git update-index --add --cacheinfo "160000,$2,src/module"; git commit -q -m "module in $1"; git checkout -q fx-int
}
one="$(git rev-parse HEAD)"; two="$(git rev-parse HEAD~1)"
git update-index --add --cacheinfo "160000,1234567890123456789012345678901234567890,src/module"; git commit -q -m "a submodule"
wipe
lot un "$now" src/un.txt
lot deux "$now" src/deux.txt
module un "$one"; module deux "$one"
check "copie: the same submodule moved the same way: accepted" 0 "aucun fichier commun" tour-9
module deux "$two"; module un "$(git rev-parse HEAD)"
check "copie: the same submodule moved two ways: refused" 1 "« src/module »" tour-9
# The very first list of a lot that cannot be read is no « nothing in common » either.
wipe
lot un "$now" src/i18n.txt
lot deux "$now" src/i18n.txt
edit un 3; edit deux 3 # (blame is asked only above a commit of the lots)
fake="$(mktemp -d)"
printf '#!/bin/sh\ncase "$*" in *--no-merges*--name-only*) exit 1 ;; esac\nexec "%s" "$@"\n' "$(command -v git)" > "$fake/git"; chmod +x "$fake/git"
PATH="$fake:$PATH" check "copie: git log fails: not accepted" 2 "impossible de comparer" tour-9
for lost in for-each-ref cat-file blame; do
  printf '#!/bin/sh\ncase " $* " in *" %s "*) exit 1 ;; esac\nexec "%s" "$@"\n' "$lost" "$(command -v git)" > "$fake/git"
  PATH="$fake:$PATH" check "copie: git $lost fails: not accepted" 2 "impossible de comparer" tour-9
done
rm -rf "$fake"
# Two merges that settle one conflict the same way leave the same file: nothing to wait for.
wipe
lot un "$now" src/un.txt
lot deux "$now" src/deux.txt
sides
settle un ici la
settle deux ici la
check "copie: two merges that settle one conflict the same way: accepted" 0 "aucun fichier commun" tour-9
git branch -q -D ici la autre
# A copy held through the lot below: the stacked lot carries it as well.
wipe
lot zones "$now" src/i18n.txt
copy un zones
copy deux zones
git branch -q -D eq/tour-9-zones
stack trois deux src/trois.txt
edit trois 20
check "copie: a relay on a copy changes the file, the other lot only holds the copy: accepted" 0 "aucun fichier commun entre les 3 lot(s)" tour-9
edit un 3
check "copie: then the other lot changes it too: refused" 1 "« src/i18n.txt » : eq/tour-9-trois et eq/tour-9-un" tour-9
# LOTS-TUYAU: « … | head -1 » leaves at the first line; with more common files than a pipe holds, comm dies of SIGPIPE
# and, under pipefail, « the first common file » says it failed while it gives it.
wipe
long="$(seq -f "src/un-dossier-au-nom-assez-long/fichier-numero-%06.0f.txt" 1 20000)"
got="$(set -o pipefail; eval "$(grep -E '^common(_all)?\(\)' scripts/bench/lots-ouverts.sh)"; common "$long" "$long")"; rc=$?
if [ "$rc" -eq 0 ] && [ "$got" = "src/un-dossier-au-nom-assez-long/fichier-numero-000001.txt" ]; then echo "vert  tuyau: the first of a long list of common files"
else reds=$((reds + 1)); echo "ROUGE tuyau: the first of a long list of common files: exit $rc, « $got »"; fi
for zone in long1 long2; do
  git checkout -q -b "eq/tour-9-$zone" fx-int
  mkdir -p src/un-dossier-au-nom-assez-long
  while read -r f; do echo "$zone" > "$f"; done <<< "$long"
  git add src/un-dossier-au-nom-assez-long; git commit -q -m "work of $zone"
  git checkout -q fx-int
done
check "tuyau: two lots with a long list of common files: refused, the first one named" 1 "fichier-numero-000001.txt » : eq/tour-9-long1 et eq/tour-9-long2" tour-9
check_not "tuyau: no pipe complains" "roken pipe" tour-9
echo "lots-ouverts : $reds rouge(s)"
[ "$reds" -eq 0 ]
