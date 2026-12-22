#!/usr/bin/env bash
# Fast test of scripts/bench/rejeu-defauts.sh (lot REP-BANC-REJEUX): every replay behind ONE self-test. A toy repository
# with the real rejeu-defauts.sh, human-tester.sh, selftest.sh, tampon.sh and verdict scripts; only Gradle is a stand-in
# (green Bench* results for the self-test, a journal and a verdict for each seat of a batch). Seconds, no Gradle.
#   scripts/bench/test_rejeu_defauts.sh
set -uo pipefail
src="$(cd "$(dirname "$0")/../.." && pwd)"
t="$(mktemp -d)"
trap 'rm -rf "${t:?}"' EXIT
export GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_NOSYSTEM=1
unset PS_REJEUX_DIR PS_REJEUX_SELFTEST PS_SKIP_SELFTEST GRADLE_ARGS
export PS_SELFTEST_LOAD=1 TMPDIR="$t/tmp" PS_TOY="$t"
mkdir -p "$t/tmp" "$t/outils"
w="$t/w"
reds=0
ok() { echo "vert  $1"; }
red() { reds=$((reds + 1)); echo "ROUGE $1"; }
is() { # <label> <expected> <found>
  if [ "$2" = "$3" ]; then ok "$1"; else red "$1 : attendu « $2 », vu « $3 »"; fi
}
has() { # <label> <needle> <text>
  # No « printf | grep -q »: grep leaves at the first match and « pipefail » then reads the broken pipe as « absent ».
  if [[ "$3" == *"$2"* ]]; then ok "$1"; else red "$1 : « $2 » absent de : $3"; fi
}
# The machine's checks answered by stand-ins (disk, daemons, orphans): the test is about the replays.
printf '#!/usr/bin/env bash\necho Avail; echo 50G\n' > "$t/outils/df"
printf '#!/usr/bin/env bash\necho 0\n' > "$t/outils/pgrep"
printf '#!/usr/bin/env bash\ntrue\n' > "$t/outils/ps"
chmod +x "$t/outils/"*
export PATH="$t/outils:$PATH"

mkdir -p "$w/scripts/bench" "$w/app/src/test/java/com/x/app/human"
cp "$src/scripts/human-tester.sh" "$w/scripts/"
for f in rejeu-defauts.sh selftest.sh tampon.sh selftest-attendus.py selftest-verdict.py; do cp "$src/scripts/bench/$f" "$w/scripts/bench/"; done
for f in test_ultra_bench.py verifie-chantier.py sortie-de-siege.py seat-metrics.py; do echo "import sys" > "$w/scripts/bench/$f"; done
# The bench's scripts red on demand (sentence 3).
echo 'import os, sys
if os.path.exists(os.environ["PS_TOY"] + "/scripts-rouges"): sys.exit("FAIL: the toy bench script")
# What someone does while the self-test runs.
if os.path.exists(os.environ["PS_TOY"] + "/pendant-selftest.sh"): os.system("bash " + os.environ["PS_TOY"] + "/pendant-selftest.sh")' > "$w/scripts/bench/test_ultra_bench.py"
echo "# none" > "$w/scripts/bench/selftest-quarantaine.txt"
echo "BenchFooTest#drive | seat entry point | 2026-11-09 | test" > "$w/scripts/bench/selftest-sauts-connus.txt"
printf 'package com.x.app.human\nabstract class HumanTester(val name: String) {\n  fun drive() {}\n}\n' > "$w/app/src/test/java/com/x/app/human/HumanTester.kt"
printf 'package com.x.app.human\nclass BenchFooTest : HumanTester("foo") {\n  fun guardsIt() {}\n}\n' > "$w/app/src/test/java/com/x/app/human/BenchFooTest.kt"
# Gradle: a self-test pass (« -Ptest.results.dir= ») or a batch of seats (« -Phuman.dir= »). $PS_TOY/apres-lot.sh, if any,
# is run at the end of a batch: what someone does before the next one.
cat > "$w/scripts/bench/gradle-file.sh" <<'TOY'
#!/usr/bin/env bash
for a in "$@"; do case "$a" in -Phuman.dir=*) d="${a#-Phuman.dir=}" ;; -Ptest.results.dir=*) r="${a#-Ptest.results.dir=}" ;; esac; done
if [ -n "${r:-}" ]; then
  echo "passe $(basename "$r")" >> "$PS_TOY/passes.txt"
  echo '<testsuite><testcase classname="com.x.app.human.BenchFooTest" name="guardsIt"/></testsuite>' > "$r/TEST-x.xml"
  exit 0
fi
echo "lot $(ls -d "$d"/[a-f] | wc -l)" >> "$PS_TOY/lots.txt"
for s in "$d"/[a-f]; do
  from="$(sed -n 's/^rejeu=//p' "$s/start.txt" | tail -1)"
  basename "$from" >> "$PS_TOY/joues.txt"
  tag="$(sed 's/^touche //' "$from/cmd-1.txt")"
  printf '#1 ETIQUETTE %s : 1 2\n#1 DOIGT %s\n' "$tag" "$tag" > "$s/journal.txt"
  if [ "$tag" = perdu ]; then echo "oracle non tenu (« x » absent)" > "$s/rejeu.txt"; else echo "oracle tenu" > "$s/rejeu.txt"; fi
done
[ ! -f "$PS_TOY/apres-lot.sh" ] || . "$PS_TOY/apres-lot.sh"
exit 0
TOY
chmod +x "$w/scripts/"*.sh "$w/scripts/bench/"*.sh
rejeux="$w/docs/audits/ultra/rejeux"
for i in 01 02 03 04 05 06 07 08 09 10 11 12 13; do
  mkdir -p "$rejeux/t1-$i"
  printf 'lang=fr\nmode=simple\n' > "$rejeux/t1-$i/start.txt"
  printf 'rejeu.n=1\nrejeu.attendu=x%s\nsource=docs/nowhere (toy)\n' "$i" > "$rejeux/t1-$i/oracle.txt"
  echo "touche b_$i" > "$rejeux/t1-$i/cmd-1.txt"
done
echo "touche perdu" > "$rejeux/t1-08/cmd-1.txt"   # one replay not held, in the second batch
printf '_journaux/\n_echecs/\n' > "$rejeux/.gitignore"
git init -q "$w"
git -C "$w" config user.name essai; git -C "$w" config user.email essai@localhost; git -C "$w" config commit.gpgsign false
git -C "$w" add app docs scripts; git -C "$w" commit -q -m toy

play() { # <args…>: out, rc and the traces of one run
  rm -f "$t/passes.txt" "$t/lots.txt" "$t/joues.txt"; : > "$t/passes.txt"; : > "$t/lots.txt"; : > "$t/joues.txt"
  rc=0; out="$(bash "$w/scripts/bench/rejeu-defauts.sh" "$@" 2>&1)" || rc=$?
}
verdicts() { printf '%s\n' "$out" | grep -E '^t1-[0-9]+ : ' || true; }
selftests() { grep -c '^passe banc$' "$t/passes.txt"; }

# 1 and 4: thirteen replays, one self-test, whose stamp names their thirteen folders; none skipped, each its own verdict.
mkdir -p "$t/garde"
PS_REJEUX_SELFTEST="$t/garde" play
is "un seul self-test pour les 13 rejeux" 1 "$(selftests)"
is "le tampon nomme les 13 dossiers" "$(cd "$rejeux" && ls -d t1-*)" "$(sed -n 's/^dossier: [0-9a-f]* //p' "$t/garde/selftest.ok" 2>/dev/null)"
is "les 13 rejeux joués, une fois chacun" "$(cd "$rejeux" && ls -d t1-*)" "$(sort "$t/joues.txt")"
is "six à la fois au plus" "lot 6 lot 6 lot 1" "$(tr '\n' ' ' < "$t/lots.txt" | sed 's/ $//')"
is "les 13 verdicts, les mêmes qu'avant" "$(for i in 01 02 03 04 05 06 07 08 09 10 11 12 13; do
  if [ "$i" = 08 ]; then echo "t1-08 : oracle non tenu (« x » absent)"; else echo "t1-$i : oracle tenu"; fi; done)" "$(verdicts)"
is "un rejeu non tenu rend la commande rouge" 1 "$rc"
is "la trace gardée nomme le dossier du rejeu, pas la copie effacée" "rejeu=$rejeux/t1-08" \
  "$(grep -h '^rejeu=' "$rejeux"/_journaux/t1-08/start.txt "$rejeux"/_echecs/*/t1-08/start.txt | sort -u)"
for f in selftest.ok selftest-resume.txt selftest-chantier.txt junit/banc/TEST-x.xml; do
  if [ -e "$t/garde/$f" ]; then ok "le self-test gardé pour le paquet : $f"; else red "le self-test gardé pour le paquet : $f manque"; fi
done
play t1-02 t1-05
is "des rejeux nommés : eux seuls" "t1-02 : oracle tenu
t1-05 : oracle tenu" "$(verdicts)"
is "des rejeux nommés, tous tenus : vert" 0 "$rc"

# 3: a red self-test: no replay at all.
: > "$t/scripts-rouges"; play; rm -f "$t/scripts-rouges"
is "self-test rouge : la commande est rouge" 1 "$rc"
is "self-test rouge : aucun rejeu joué" "" "$(cat "$t/joues.txt")"
is "self-test rouge : aucun verdict" "" "$(verdicts)"
has "self-test rouge : c'est dit" "selftest rouge : rejeux non joués" "$out"
has "self-test rouge : la raison est montrée" "FAIL: the toy bench script" "$out"

# 2: the stamp is checked before EVERY batch. After the first one, someone touches it (\$lot: the stamped folder): the
# seven replays left are refused, with the reason. The six played keep their verdict, unless the stamp is gone or the folders are no
# longer those of the self-test: they may have changed under the running batch, so it has no verdict either (13).
refused() { # <label> <needle> <what is done after the first batch> <replays without a verdict>
  { echo 'src1="$(sed -n "s/^rejeu=//p" "$d/a/start.txt" | tail -1)"; lot="$(dirname "$src1")"'
    echo '[ "$(wc -l < "$PS_TOY/lots.txt")" -eq 1 ] || return 0'
    echo "$3"; } > "$t/apres-lot.sh"
  play
  rm -f "$t/apres-lot.sh"
  is "$1 : six rejeux joués, pas un de plus" 6 "$(wc -l < "$t/joues.txt")"
  is "$1 : les rejeux sans verdict" "$4" "$(verdicts | grep -c 'pas de verdict (banc)')"
  is "$1 : la commande est rouge" 1 "$rc"
  has "$1 : la raison est dite" "$2" "$out"
}
refused "tampon copié d'ailleurs" "celui d'un autre lot" 'cp "$PS_TOY/garde/selftest.ok" "$lot/selftest.ok"' 7
refused "tampon d'un autre commit" "le code a changé" 'git -C "$PS_TOY/w" commit -q --allow-empty -m other' 7
refused "code changé sans commit" "le code a changé" 'echo x >> "$PS_TOY/w/app/neuf.txt"' 7
rm -f "$w/app/neuf.txt"
refused "tampon effacé" "aucun selftest.ok" 'rm -f "$lot/selftest.ok"' 13
refused "tampon qui ne nomme pas le dossier joué" "ne nomme pas le dossier" 'sed -i "/^dossier: .* t1-09\$/d" "$lot/selftest.ok"' 13
refused "tampon sans aucun dossier nommé" "ne nomme pas le dossier" 'sed -i "/^dossier: /d" "$lot/selftest.ok"' 13
refused "gestes changés depuis le self-test" "ne nomme pas le dossier" 'echo "touche autre" > "$lot/t1-09/cmd-1.txt"' 13
refused "geste ajouté depuis le self-test" "ne nomme pas le dossier" 'echo "touche autre" > "$lot/t1-09/cmd-2.txt"' 13
refused "options changées depuis le self-test" "ne nomme pas le dossier" 'echo "lang=en" >> "$lot/t1-09/start.txt"' 13
refused "le rejeu du dépôt changé entre deux séries" "ont changé depuis le self-test" 'echo "touche autre" > "$PS_TOY/w/docs/audits/ultra/rejeux/t1-02/cmd-1.txt"' 13
git -C "$w" checkout -q -- docs

# The last batch is checked after it too: no next batch would see the change.
none() { # <label> <needle>: nothing held, the reason said
  is "$1 : aucun rejeu tenu" 0 "$(verdicts | grep -c 'oracle tenu')"
  is "$1 : la commande est rouge" 1 "$rc"
  has "$1 : la raison est dite" "$2" "$out"
}
echo 'echo "touche autre" > "$(sed -n "s/^rejeu=//p" "$d/a/start.txt" | tail -1)/cmd-1.txt"' > "$t/apres-lot.sh"
play t1-02 t1-05; rm -f "$t/apres-lot.sh"
none "gestes changés pendant la seule série" "ne nomme pas le dossier"

# Changed while the self-test runs: the stamp names the folders as they were at its start.
echo 'for f in "$TMPDIR"/*/lot/t1-05/cmd-1.txt; do echo "touche autre" > "$f"; done' > "$t/pendant-selftest.sh"
play t1-02 t1-05; rm -f "$t/pendant-selftest.sh"
none "gestes changés pendant le self-test" "ne nomme pas le dossier"
is "gestes changés pendant le self-test : aucun rejeu joué" "" "$(cat "$t/joues.txt")"
echo 'echo "touche autre" > "$PS_TOY/w/docs/audits/ultra/rejeux/t1-05/cmd-1.txt"' > "$t/pendant-selftest.sh"
play t1-02 t1-05; rm -f "$t/pendant-selftest.sh"; git -C "$w" checkout -q -- docs
none "le rejeu du dépôt corrigé pendant le self-test" "ont changé depuis le self-test"

# A replay named by the shell's completion, or inside a kept folder: played, as before.
mkdir -p "$rejeux/_garde"; cp -r "$rejeux/t1-02" "$rejeux/_garde/t1-02"
play t1-05/ _garde/t1-02
is "un nom avec « / » : joué" "t1-05 : oracle tenu
_garde/t1-02 : oracle tenu" "$(printf '%s\n' "$out" | grep ' : oracle' || true)"
play ./t1-02 t1-05//
is "« ./ » et deux barres finales : joués" "t1-02 : oracle tenu
t1-05 : oracle tenu" "$(printf '%s\n' "$out" | grep ' : oracle' || true)"
# Two names a replaced « / » would make one: each its own gestures, its own verdict.
mkdir -p "$rejeux/_garde/t1-08"; cp "$rejeux/t1-08/"*.txt "$rejeux/_garde/t1-08/"; cp -r "$rejeux/t1-02" "$rejeux/_garde__t1-08"
play _garde/t1-08 _garde__t1-08
is "deux noms proches : chacun son verdict" "_garde/t1-08 : oracle non tenu (« x » absent)
_garde__t1-08 : oracle tenu" "$(printf '%s\n' "$out" | grep ' : oracle' || true)"
rm -rf "$rejeux/_garde" "$rejeux/_garde__t1-08"
play ../ailleurs
has "un nom qui sort du dossier des rejeux : refusé" "PS_REJEUX_DIR" "$out"
is "un nom qui sort du dossier des rejeux : aucun self-test" "" "$(cat "$t/passes.txt" 2>/dev/null)"

# The stamp erased with a gesture changed during the last batch: nothing vouches for it any more.
echo 'l="$(dirname "$(sed -n "s/^rejeu=//p" "$d/a/start.txt" | tail -1)")"; echo "touche autre" > "$l/t1-05/cmd-1.txt"; rm -f "$l/selftest.ok"' > "$t/apres-lot.sh"
play t1-02 t1-05; rm -f "$t/apres-lot.sh"
none "tampon effacé pendant la dernière série" "plus là"

echo "rejeu-defauts : $reds rouge(s)"
[ "$reds" -eq 0 ]
