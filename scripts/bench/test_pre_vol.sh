#!/usr/bin/env bash
# The pre-flight's own test (scripts/bench/pre-vol.sh): a small repository made here, an integration branch, one team
# branch per refusal, and what the pre-flight must say of each. Where the portal is there, the same branch is given to
# the real scripts/bench/fusion-equipes.sh too: both must refuse it. Seconds, no Gradle.
#   scripts/bench/test_pre_vol.sh
set -uo pipefail
src="$(cd "$(dirname "$0")/../.." && pwd)"
for f in fusion-equipes.sh relecture-verdict.py; do
  [ -f "$src/scripts/bench/$f" ] || { echo "SKIP: scripts/bench/$f is not in this repository (the portal lives on the audit branch)"; exit 0; }
done
t="$(mktemp -d)"
trap 'rm -rf "$t"' EXIT
cd "$t" || exit 2
git init -q -b fx-int .
# An Android SDK on the disk for the toy (G15): an empty folder with platforms/, outside the toy's repository.
mkdir -p "$t/sdk/platforms"
export ANDROID_HOME="$t/sdk" ANDROID_SDK_ROOT=""
# (The toy integration has its own name: the pre-flight asks it before it says « déjà dans l'intégration ».)
export PS_INTEGRATION=fx-int
git config user.name essai
git config user.email essai@localhost
mkdir -p scripts/bench docs/audits/ultra/rejeux/r1
cp "$src"/scripts/bench/pre-vol.sh "$src"/scripts/bench/relecture-verdict.py "$src"/scripts/bench/fusion-equipes.sh scripts/bench/
for f in portail-paquet.txt decisions-index.sh rapport-zone.py verifie-chantier.py reparations.py lots-ouverts.sh json-merge-ok.py decisions-empilees.sh; do [ ! -f "$src/scripts/bench/$f" ] || cp "$src/scripts/bench/$f" scripts/bench/; done
# The batch of merges in this little repository: 1 (a rule « from_paquet 2 » waits).
printf '# Paquet de fusions en cours\npaquet: 1\n' > scripts/bench/portail-paquet.txt
echo oracle > docs/audits/ultra/rejeux/r1/oracle.txt
printf '# Décisions\n- 2026-11-11 · une décision\n' > docs/DECISIONS.md
echo "# titre" > README.md
git add -A
git commit -q -m base

reds=0
modele=0
# A team branch with one commit of work and a clean review of it.
review() { # <zone> [<verdict line>]
  mkdir -p docs/audits/ultra
  printf '# Relecture\nRelu : %s\n\n%s\n' "$(git rev-parse HEAD)" "${2:-Verdict : 0 bloquant, 0 grave}" > "docs/audits/ultra/tour-9-$1-relecture.md"
  git add "docs/audits/ultra/tour-9-$1-relecture.md"
  git commit -q -m "review of $1"
}
team() { # <zone>
  git checkout -q -b "eq/tour-9-$1" fx-int
  echo "$1" > "travail-$1.txt"
  git add "travail-$1.txt"
  git commit -q -m "work of $1"
}
# The cases above are over: their branches leave the toy (<zones…>: still needed below). A branch left behind is one more
# open lot, and pre-vol.sh compares the open lots two by two (lots-ouverts.sh): with the 73 lots of finished cases a call
# took 14 s, with a few 0.5 s. Call it between two groups of cases, never inside one.
over() {
  local branch
  git checkout -q fx-int
  for branch in $(git for-each-ref --format='%(refname:short)' 'refs/heads/eq/tour-9-*'); do
    case " $* " in *" ${branch#eq/tour-9-} "*) ;; *) git branch -q -D "$branch" ;; esac
  done
}
# Does this text hold this pattern? <text> <grep's options and pattern…>
shows() { local text="$1"; shift; grep -q "$@" <<< "$text"; }   # no pipe: nobody to kill
# The test's own reading first (PREVOL-G4): a line found early in a long answer is found, every time. Behind a pipe,
# « grep -q » leaves at the first match, the writer dies of SIGPIPE and pipefail made « found » read as « missing »:
# now and then for a short answer on a loaded machine (4 times in 24000), always for this one.
long="le motif cherché$(printf '\nune ligne de la suite%.0s' $(seq 20000))"
if shows "$long" -- "le motif" && ! shows "$long" -- "un absent"; then echo "vert  a line found early in a long answer is found"
else reds=$((reds + 1)); echo "ROUGE a line found early in a long answer is read as missing"; fi

# The pre-flight's exit code and one line it must print; then the real portal must refuse too (when asked).
expect() { # <label> <exit> <pattern> <portal: oui|non> <args…>
  local label="$1" want="$2" pattern="$3" portal="$4" out rc=0
  shift 4
  git checkout -q fx-int
  out="$(scripts/bench/pre-vol.sh "$@" 2>&1)" || rc=$?
  if [ "$rc" -ne "$want" ] || ! shows "$out" -- "$pattern"; then
    reds=$((reds + 1))
    echo "ROUGE $label: exit $rc (wanted $want), « $pattern » $(shows "$out" -- "$pattern" && echo found || echo missing)"
    printf '%s\n' "$out" | sed 's/^/      /'
    return
  fi
  if [ "$portal" = oui ]; then
    rc=0
    scripts/bench/fusion-equipes.sh "$@" > /dev/null 2>&1 || rc=$?
    if [ "$rc" -eq 0 ]; then reds=$((reds + 1)); echo "ROUGE $label: the pre-flight refuses what the portal accepts"; return; fi
    git merge --abort 2> /dev/null || true
  fi
  echo "vert  $label"
}

team ok && review ok
expect "a clean lot is ready" 0 "PRÉ-VOL : PRÊT" non tour-9 ok

team norev
expect "no review" 1 "pas de relecture neuve" oui tour-9 norev
expect "before the review, no review is no refusal" 0 "PRÉ-VOL : PRÊT" non --avant-relecture tour-9 norev

team after && review after && echo more >> travail-after.txt && git commit -q -am "after the review"
expect "code changed after the review" 1 "changé après la relecture" oui tour-9 after

team unrelu && review unrelu && sed -i 's/^Relu : .*/Lu hier/' docs/audits/ultra/tour-9-unrelu-relecture.md && git commit -q -am "no relu line"
expect "the review names no commit" 1 "ne nomme pas le commit" oui tour-9 unrelu

team verdict && review verdict "Verdict : 0 bloquant, 1 grave"
expect "a grave left" 1 "relecture refusée" oui tour-9 verdict

team last && review last && echo "Une note après le verdict." >> docs/audits/ultra/tour-9-last-relecture.md && git commit -q -am "a line after the verdict"
expect "the verdict is not the last line" 1 "relecture refusée" oui tour-9 last

team open && git commit -q --allow-empty -m "nothing" && printf '# Relecture\nRelu : %s\n\n| 1 | grave | un défaut | à faire |\n\nVerdict : 0 bloquant, 0 grave\n' "$(git rev-parse HEAD)" > docs/audits/ultra/tour-9-open-relecture.md \
  && git add docs/audits/ultra/tour-9-open-relecture.md && git commit -q -m "review with an open grave row"
expect "a grave row not « corrigé »" 1 "relecture refusée" oui tour-9 open

team link && ln -s /etc/hostname lien && git add lien && git commit -q -m "a symlink" && review link
expect "a symbolic link" 1 "lien(s) symbolique(s)" oui tour-9 link

team trace && mkdir -p docs/audits/ultra/portail/faux && echo x > docs/audits/ultra/portail/faux/fusion.txt && git add docs/audits/ultra/portail && git commit -q -m "a forged trace" && review trace
expect "the portal's traces touched" 1 "traces du portail" oui tour-9 trace

team rejeu && git rm -q -r docs/audits/ultra/rejeux/r1 && git commit -q -m "the replay taken out" && review rejeu
expect "a replay taken out, unnamed" 1 "relecture refusée" oui tour-9 rejeu
expect "no replay left after the merge" 1 "plus aucun rejeu" non tour-9 rejeu

team z1 && sed -i '1s/.*/# titre de z1/' README.md && git commit -q -am "z1's title" && review z1
team z2 && sed -i '1s/.*/# titre de z2/' README.md && git commit -q -am "z2's title" && review z2
expect "each of two lots alone is ready" 0 "PRÉ-VOL : PRÊT" non tour-9 z2
expect "two lots that collide, given together" 1 "conflit de fusion" non tour-9 z1 z2

expect "a branch that is not there" 1 "n'existe pas" non tour-9 fantome

# Uncommitted work in the integration workshop: the portal refuses to start.
git checkout -q fx-int && echo sale >> README.md
expect "the integration workshop is not clean" 1 "changements non commités" oui tour-9 ok
git checkout -q -- README.md

# The integration's code moves after the teams left: said after the review, refused before it.
echo "du code" > code.txt && git add code.txt && git commit -q -m "the integration's code moves"
expect "an older base is said after the review" 0 "ancienne base" non tour-9 ok
expect "an older base is refused before the review" 1 "ancienne base" non --avant-relecture tour-9 norev

over

# APRES-DOCS: the team merges the integration after its review, then the integration moves on under docs/ only, in files
# the merge had brought: that is not the team's work, the lot stays ready. A real change after the review stays refused.
mkdir -p docs/notes && printf 'l1\nl2\nl3\nl4\nl5\nl6\nl7\nl8\n' > docs/notes/etat.md && git add docs/notes && git commit -q -m "a note both sides write"
team suite && echo "ligne du lot" >> docs/notes/etat.md && git commit -q -am "the lot's line in the note" && review suite
git checkout -q fx-int && sed -i '1s/.*/l1 bis/' docs/notes/etat.md && echo "- 2026-11-12 · une autre" >> docs/DECISIONS.md && echo neuf > docs/notes/neuf.md \
  && git add docs/notes/neuf.md && git commit -q -am "the integration's notes move" && git checkout -q eq/tour-9-suite && git merge -q --no-edit fx-int
git checkout -q -b eq/tour-9-suitecode && echo "après" >> travail-suite.txt && git mv docs/audits/ultra/tour-9-suite-relecture.md docs/audits/ultra/tour-9-suitecode-relecture.md && git commit -q -am "code after the review"
git checkout -q -b eq/tour-9-suitedel eq/tour-9-suite && git mv docs/audits/ultra/tour-9-suite-relecture.md docs/audits/ultra/tour-9-suitedel-relecture.md && git rm -q docs/notes/neuf.md && git commit -q -am "a file of the integration dropped after the review"
git checkout -q -b eq/tour-9-suitenote eq/tour-9-suite && git mv docs/audits/ultra/tour-9-suite-relecture.md docs/audits/ultra/tour-9-suitenote-relecture.md && sed -i '4s/.*/l4 du lot/' docs/notes/etat.md && git commit -q -am "a merged note changed after the review"
git checkout -q fx-int && echo "- 2026-11-13 · encore une" >> docs/DECISIONS.md && echo encore >> docs/notes/neuf.md && sed -i '3s/.*/l3 bis/' docs/notes/etat.md && git commit -q -am "the notes move again"
expect "APRES-DOCS: the integration moved on under docs/ only after the lot merged it: ready" 0 "PRÉ-VOL : PRÊT" non tour-9 suite
expect "APRES-DOCS: the lot's code changed after the review: refused" 1 "changé après la relecture.*travail-suite.txt" oui tour-9 suitecode
expect "APRES-DOCS: a note merged then changed by hand after the review: refused" 1 "changé après la relecture.*docs/notes/etat.md" oui tour-9 suitenote
# (The portal does not see this one: its list compares the reviewed commit with the branch, and the file is in neither.)
expect "APRES-DOCS: a file the merge brought, dropped after the review: refused" 1 "changé après la relecture.*docs/notes/neuf.md" non tour-9 suitedel

# The team's workshop: a tracked file that is a symbolic link there (a linked submodule, « T » in git status) is no
# uncommitted work; a file really changed there is.
shop="$(mktemp -d)"
trap 'rm -rf "$t" "$shop"' EXIT
team shop && echo lien-cible > lie.txt && git add lie.txt && git commit -q -m "a file the workshop links" && review shop
git checkout -q fx-int
git worktree add -q "$shop/eq" eq/tour-9-shop
rm "$shop/eq/lie.txt" && ln -s /etc/hostname "$shop/eq/lie.txt"
expect "a linked file in the team's workshop is no uncommitted work" 0 "PRÉ-VOL : PRÊT" non tour-9 shop
echo more >> "$shop/eq/travail-shop.txt"
expect "a file changed in the team's workshop is refused" 1 "l'atelier de l'équipe" non tour-9 shop
git -C "$shop/eq" checkout -q -- travail-shop.txt

# A branch that is the integration itself (nothing to merge): said, never « duplicate parent » from git.
git branch -q -f eq/tour-9-meme fx-int
out="$(scripts/bench/pre-vol.sh --avant-relecture tour-9 meme 2>&1)"
if shows "$out" "déjà dans l'intégration" && ! shows "$out" -i "duplicate parent\|^error"; then
  echo "vert  a branch already in the integration is said, git stays quiet"
else
  reds=$((reds + 1)); echo "ROUGE a branch already in the integration"; printf '%s\n' "$out" | sed 's/^/      /'
fi

# Review of banc7 (moyen 2): a branch the integration already holds, far behind while the integration's code moved, is
# said « déjà dans l'intégration », never refused for its old base.
git branch -q -f eq/tour-9-ancien "$(git rev-list --max-parents=0 fx-int)"
expect "a branch already in the integration is not refused for its base" 0 "déjà dans l'intégration" non --avant-relecture tour-9 ancien

# --main: main is a squash of an older state of this branch (same tree as one of its commits), then a real conflict.
git checkout -q fx-int
echo "# titre du lot fusionné" > README.md && git commit -q -am "work that main got as a squash"
old="$(git rev-parse HEAD)"
git branch -q -f main "$(git commit-tree "$old^{tree}" -p "$(git rev-list --max-parents=0 HEAD)" -m "squash of the branch so far")"
echo "# titre d'après" > README.md && git commit -q -am "the branch goes on"
out="$(scripts/bench/pre-vol.sh --main main 2>&1)"; rc=$?
if [ "$rc" -eq 1 ] && shows "$out" "git merge -s ours main"; then echo "vert  --main: a squashed main brings nothing new"; else reds=$((reds + 1)); echo "ROUGE --main squash: exit $rc"; printf '%s\n' "$out" | sed 's/^/      /'; fi
before="$(git rev-parse 'HEAD^{tree}')"
git merge -q -s ours main -m "Record main as merged"
out="$(scripts/bench/pre-vol.sh --main main 2>&1)"; rc=$?
if [ "$rc" -eq 0 ] && [ "$before" = "$(git rev-parse 'HEAD^{tree}')" ]; then echo "vert  --main: ready after « merge -s ours », no file changed"; else reds=$((reds + 1)); echo "ROUGE --main after ours: exit $rc"; fi
git checkout -q main && echo "# titre de main" > README.md && git commit -q -am "main moves on its own" && git checkout -q fx-int
echo "# encore un titre" > README.md && git commit -q -am "and the branch too"
out="$(scripts/bench/pre-vol.sh --main main 2>&1)"; rc=$?
if [ "$rc" -eq 1 ] && shows "$out" "fusionner main ici" && ! shows "$out" "merge -s ours"; then echo "vert  --main: a real conflict is not papered over"; else reds=$((reds + 1)); echo "ROUGE --main real conflict: exit $rc"; printf '%s\n' "$out" | sed 's/^/      /'; fi

git branch -q -f ailleurs "$(git commit-tree "$(git rev-parse 'HEAD^{tree}')" -m "a history of its own")"
out="$(scripts/bench/pre-vol.sh --main ailleurs 2>&1)"; rc=$?
if [ "$rc" -eq 1 ] && shows "$out" "aucun ancêtre commun"; then echo "vert  --main: no common ancestor is refused"; else reds=$((reds + 1)); echo "ROUGE --main unrelated: exit $rc"; printf '%s\n' "$out" | sed 's/^/      /'; fi

# --ci: a bench test that needs a git identity is red here as on a new runner, in seconds.
cat > scripts/bench/test_report.py <<'EOF'
import os, subprocess, sys, tempfile
d = tempfile.mkdtemp()
subprocess.run(["git", "init", "-q", d], check=True)
r = subprocess.run(["git", "-C", d, "commit", "-q", "--allow-empty", "-m", "x"], capture_output=True, text=True)
if r.returncode != 0:
    print("FAIL: a commit made by the test:", r.stderr.strip().splitlines()[-1])
    sys.exit(1)
EOF
git add scripts/bench/test_report.py && git commit -q -m "a bench test that commits"
out="$(scripts/bench/pre-vol.sh --ci 2>&1)"; rc=$?
if [ "$rc" -eq 1 ] && shows "$out" "runner neuf"; then echo "vert  --ci: a test that needs a git identity is caught"; else reds=$((reds + 1)); echo "ROUGE --ci identity: exit $rc"; printf '%s\n' "$out" | sed 's/^/      /'; fi
sed -i 's/\["git", "-C", d, "commit"/["git", "-C", d, "-c", "user.name=t", "-c", "user.email=t@localhost", "commit"/' scripts/bench/test_report.py
git commit -q -am "the test brings its own identity"
out="$(scripts/bench/pre-vol.sh --ci 2>&1)"; rc=$?
if [ "$rc" -eq 0 ]; then echo "vert  --ci: ready once the test brings its identity"; else reds=$((reds + 1)); echo "ROUGE --ci fixed: exit $rc"; printf '%s\n' "$out" | sed 's/^/      /'; fi
# Tour 10 B1: the real scripts/bench/ci-etat.sh (its « ci_build<TAB>état » line) read by --ci. A stub gh answers for
# GitHub: this commit's CI ran and a job is red. Before the fix --ci read « ci_build » + a space and never saw it.
cur="$(git symbolic-ref --short HEAD)" && git checkout -q -b essai-ci-etat
cp "$src/scripts/bench/ci-etat.sh" scripts/bench/ && git add scripts/bench/ci-etat.sh && git commit -q -m "the CI's state"
git remote add origin https://github.com/essai/essai.git
stub="$(mktemp -d)" && cat > "$stub/gh" <<'GH'
#!/usr/bin/env bash
case "$2" in
  *"/runs?head_sha="*) printf '1\tCI\tcompleted\tfailure\n' ;;
  */jobs) printf 'Build, unit tests, screenshots\tcompleted\tfailure\nEmulator smoke test\tcompleted\tsuccess\n' ;;
esac
GH
chmod +x "$stub/gh"
out="$(PATH="$stub:$PATH" scripts/bench/pre-vol.sh --ci 2>&1)"; rc=$?
if [ "$rc" -eq 1 ] && shows "$out" "la CI de ce commit est déjà rouge"; then echo "vert  --ci: the CI's state from ci-etat.sh is read (red said)"; else reds=$((reds + 1)); echo "ROUGE --ci CI state: exit $rc"; printf '%s\n' "$out" | sed 's/^/      /'; fi
# Tour 10 B2: ci-etat.sh itself. A skipped job (« Packs », the publication) is no red; a gh and a public API that both
# fail give « inconnu » (said by --ci), never a silent state.
cietat() { # <runs line> <jobs lines>: ci-etat.sh's two state lines, with a gh that answers them
  printf '#!/usr/bin/env bash\ncase "$2" in *"/runs?head_sha="*) printf "%s" ;; */jobs) printf "%s" ;; esac\n' "$1" "$2" > "$stub/gh"
  PATH="$stub:$PATH" scripts/bench/ci-etat.sh HEAD 2>/dev/null | grep '^ci_' | tr '\t\n' ': '
}
got="$(cietat '1\\tCI\\tcompleted\\tsuccess\\n' 'Build, unit tests, screenshots\\tcompleted\\tsuccess\\nPacks\\tcompleted\\tskipped\\nEmulator smoke test\\tcompleted\\tsuccess\\n')"
if [ "$got" = "ci_build:vert ci_emulateur:vert " ]; then echo "vert  ci-etat: a skipped job is no red"; else reds=$((reds + 1)); echo "ROUGE ci-etat skipped job: $got"; fi
got="$(cietat '1\\tCI\\tcompleted\\tsuccess\\n' 'Build, unit tests, screenshots\\tcompleted\\tsuccess\\nEmulator smoke test\\tcompleted\\tskipped\\n')"
if [ "$got" = "ci_build:vert ci_emulateur:sauté " ]; then echo "vert  ci-etat: a skipped emulator is said skipped"; else reds=$((reds + 1)); echo "ROUGE ci-etat skipped emulator: $got"; fi
printf '#!/usr/bin/env bash\nexit 4\n' > "$stub/gh" && printf '#!/usr/bin/env bash\nexit 7\n' > "$stub/curl" && chmod +x "$stub/curl"
got="$(PATH="$stub:$PATH" scripts/bench/ci-etat.sh HEAD 2>/dev/null | grep '^ci_' | tr '\t\n' ': ')"
if [ "$got" = "ci_build:inconnu ci_emulateur:inconnu " ]; then echo "vert  ci-etat: gh and the public API down give « inconnu »"; else reds=$((reds + 1)); echo "ROUGE ci-etat gh down: $got"; fi
out="$(PATH="$stub:$PATH" scripts/bench/pre-vol.sh --ci 2>&1)"
if shows "$out" "état de la CI inconnu"; then echo "vert  --ci: an unknown CI state is said"; else reds=$((reds + 1)); echo "ROUGE --ci unknown CI state not said"; fi
printf '#!/usr/bin/env bash\ncase "$2" in *"/runs?head_sha="*) printf "1\\tCI\\tcompleted\\tsuccess\\n" ;; *) exit 4 ;; esac\n' > "$stub/gh"
got="$(PATH="$stub:$PATH" scripts/bench/ci-etat.sh HEAD 2>/dev/null | grep '^ci_' | tr '\t\n' ': ')"
if [ "$got" = "ci_build:inconnu ci_emulateur:inconnu " ]; then echo "vert  ci-etat: a run whose jobs cannot be read is « inconnu »"; else reds=$((reds + 1)); echo "ROUGE ci-etat jobs unread: $got"; fi
git checkout -q "$cur" && git branch -q -D essai-ci-etat && git remote remove origin && rm -rf "$stub"
echo more >> README.md
out="$(scripts/bench/pre-vol.sh --ci 2>&1)"; rc=$?
if [ "$rc" -eq 1 ] && shows "$out" "la CI ne les verra pas"; then echo "vert  --ci: uncommitted changes are said"; else reds=$((reds + 1)); echo "ROUGE --ci dirty: exit $rc"; fi
git checkout -q -- README.md
# Banc7b (signalé par la discussion principale): a linked third-party folder (« T » in git status) and the portal's kept
# failures (docs/audits/ultra/rejeux/_echecs/) are no uncommitted work for --ci either, as for « tour-N <zone> ».
mkdir -p third/lib docs/audits/ultra/rejeux/_echecs/x && echo code > third/lib/a.c && echo vu > docs/audits/ultra/rejeux/_echecs/x/rejeu.txt
git add third docs/audits/ultra/rejeux/_echecs && git commit -q -m "a vendored file and a kept failure"
rm third/lib/a.c && ln -s /etc/hostname third/lib/a.c && echo encore >> docs/audits/ultra/rejeux/_echecs/x/rejeu.txt
out="$(scripts/bench/pre-vol.sh --ci 2>&1)"; rc=$?
if ! shows "$out" "la CI ne les verra pas"; then echo "vert  --ci: a linked folder and the kept failures are no uncommitted work"; else reds=$((reds + 1)); echo "ROUGE --ci links and _echecs: exit $rc"; printf '%s\n' "$out" | sed 's/^/      /'; fi
rm third/lib/a.c && git checkout -q -- third docs/audits/ultra/rejeux/_echecs

over shop   # its workshop still holds it

# Point 2 and 5 of the bench's base: a lot writes its decisions in docs/decisions/<tour>-<zone>.md, never in
# docs/DECISIONS.md; a rule added during batch 1 (« from_paquet 2 ») is only said, then refused from batch 2.
git checkout -q fx-int
git checkout -q -b eq/tour-9-decold fx-int && echo "- 2026-11-11 · du lot decold" >> docs/DECISIONS.md && git commit -q -am "decold writes DECISIONS.md" && review decold
expect "DECISIONS.md written during batch 1: only said" 0 "paquet 2" non tour-9 decold
git checkout -q fx-int && sed -i 's/^paquet: .*/paquet: 2/' scripts/bench/portail-paquet.txt && git commit -q -am "batch 2 opens"
# PLAN-RESTE 7.1 (from batch 2): the zone report of each lot, in its branch, with its « tests: » line and its list of
# paths (« chemin: <écran> | test: Classe#méthode », a @Test of app/src/test in the branch).
mkdir -p app/src/test/java/t && printf 'package t\n\nimport org.junit.Test\n\nclass FooTest {\n    @Test\n    fun works() {}\n}\n' > app/src/test/java/t/FooTest.kt
git add app && git commit -q -m "a test of the app"
rapport() { # <zone> [<text>]: the zone report, committed in the current branch
  mkdir -p docs/audits/ultra
  printf '%s\n' "${2:-$(printf '# Rapport\n\ntests: FooTest\n\n- chemin: Accueil | test: FooTest#works')}" > "docs/audits/ultra/tour-9-$1-rapport.md"
  git add "docs/audits/ultra/tour-9-$1-rapport.md" && git commit -q -m "report of $1"
}
team rapnone && review rapnone
expect "no zone report: refused" 1 "no zone report" oui tour-9 rapnone
team rapnotests && rapport rapnotests "$(printf '# Rapport\n\n- chemin: Accueil | test: FooTest#works')" && review rapnotests
expect "a zone report without « tests: »: refused" 1 "no line « tests: »" oui tour-9 rapnotests
team rapnopath && rapport rapnopath "$(printf '# Rapport\n\ntests: FooTest')" && review rapnopath
expect "a zone report without its list of paths: refused" 1 "no list of paths" oui tour-9 rapnopath
team rapbadtest && rapport rapbadtest "$(printf '# Rapport\n\ntests: FooTest\n- chemin: Accueil | test: BarTest#works')" && review rapbadtest
expect "a path whose test does not exist: refused" 1 "BarTest#works is not a @Test of app/src/test" oui tour-9 rapbadtest
# APRES-DOCS, second half: what the team changes after its review is refused too when it puts back the integration's own
# text (a reviewed fix undone, a reviewed file dropped) or touches the file's mode alone; whether the integration has
# moved on in these files or not. A file the team had not touched, taken from the integration, is still not its work.
git checkout -q fx-int && seq 20 > defait.txt && printf '#!/bin/sh\necho a\n' > droits.sh && git add defait.txt droits.sh && git commit -q -m "files to undo"
team undo && sed -i 's/^10$/fix/' defait.txt && git commit -q -am "the fix" && review undo && sed -i 's/^fix$/10/' defait.txt && git commit -q -am "the fix undone"
team drop && review drop && git rm -q travail-drop.txt && git commit -q -m "the reviewed file dropped"
team mode && echo 'echo b' >> droits.sh && git commit -q -am "the script grows" && review mode && chmod +x droits.sh && git add droits.sh && git commit -q -m "its mode"
team pris && rapport pris "$(printf '# Rapport\n\ntests: FooTest\n- chemin: Accueil | test: FooTest#works')" && review pris
undone() { # <when>
  expect "APRES-DOCS: a reviewed fix undone, $1: refused" 1 "changé après la relecture.*defait.txt" non tour-9 undo
  expect "APRES-DOCS: a reviewed file dropped, $1: refused" 1 "changé après la relecture.*travail-drop.txt" non tour-9 drop
  expect "APRES-DOCS: a mode changed after the review, $1: refused" 1 "changé après la relecture.*droits.sh" non tour-9 mode
}
undone "the integration still"
git checkout -q fx-int && sed -i 's/^1$/un/' defait.txt && sed -i 's/echo a/echo c/' droits.sh && git commit -q -am "the integration moves these files"
undone "the integration moved on"
git checkout -q eq/tour-9-pris && git checkout -q fx-int -- defait.txt droits.sh && git commit -q -m "two files taken from the integration" && git checkout -q fx-int
expect "APRES-DOCS: files the team had not touched, taken from the integration: ready" 0 "PRÉ-VOL : PRÊT" non tour-9 pris
# (Both sides changed the file: the reviewed fix lost in a conflict, or taken out after a clean merge.)
team perdu && sed -i 's/^2$/fix/' defait.txt && git commit -q -am "the fix" && review perdu
team retire && sed -i 's/^10$/fix/' defait.txt && git commit -q -am "the fix" && review retire
git checkout -q fx-int && sed -i 's/^2$/deux/' defait.txt && git commit -q -am "the integration moves the same file"
git checkout -q eq/tour-9-perdu && { git merge -q --no-edit fx-int > /dev/null 2>&1 || true; } && git checkout -q --theirs defait.txt && git add defait.txt && git commit -q -m "merged, the integration's side kept"
git checkout -q eq/tour-9-retire && git merge -q --no-edit fx-int && sed -i 's/^fix$/10/' defait.txt && git commit -q -am "the fix undone after a merge" && git checkout -q fx-int
expect "APRES-DOCS: a reviewed fix lost in a conflict: refused" 1 "changé après la relecture.*defait.txt" non tour-9 perdu
expect "APRES-DOCS: a reviewed fix taken out after a clean merge: refused" 1 "changé après la relecture.*defait.txt" non tour-9 retire

over shop decold

# TESTS-MODELE: the portal gives the « tests: » line to :app's tests only: a class of project-model there finds nothing,
# hours later. Refused at once, in clear words; an unknown name is still left to the check that runs with Gradle's.
git checkout -q fx-int && mkdir -p project-model/src/test/java/m && printf 'package m\n\nclass ModelTest {\n}\n' > project-model/src/test/java/m/ModelTest.kt && git add project-model && git commit -q -m "a test of the model"
for form in ModelTest 'ModelTest#works' m.ModelTest '*ModelTest' '*.ModelTest.*'; do
  zone="rapmodele$((++modele))"
  team "$zone" && rapport "$zone" "$(printf '# Rapport\n\ntests: FooTest, %s\n- chemin: Accueil | test: FooTest#works' "$form")" && review "$zone"
  expect "TESTS-MODELE: « $form » on the « tests: » line: refused at once" 1 "classe de project-model" oui tour-9 "$zone"
done
team rapnontenu && mkdir -p docs/audits/ultra/rejeux/r9 && echo oracle > docs/audits/ultra/rejeux/r9/oracle.txt && git add docs/audits/ultra/rejeux \
  && rapport rapnontenu "$(printf '# Rapport\n\ntests: FooTest\n- chemin: Accueil | test: FooTest#works\n\nr9 : oracle non tenu (écran 2)')" && review rapnontenu
expect "a replay added « non tenu »: refused" 1 "r9 added to rejeux/: its last verdict" oui tour-9 rapnontenu
git checkout -q -b eq/tour-9-decnew fx-int && echo "- 2026-11-11 · du lot decnew" >> docs/DECISIONS.md && git commit -q -am "decnew writes DECISIONS.md" && review decnew
expect "DECISIONS.md written from batch 2: refused" 1 "docs/decisions/tour-9-decnew.md" oui tour-9 decnew
git checkout -q -b eq/tour-9-decown fx-int && mkdir -p docs/decisions && echo "- 2026-11-11 · un choix" > docs/decisions/tour-9-decown.md && git add docs/decisions && git commit -q -m "decown's own file" && rapport decown && review decown
expect "a lot's own decisions file is ready" 0 "PRÉ-VOL : PRÊT" non tour-9 decown
git checkout -q -b eq/tour-9-decother fx-int && mkdir -p docs/decisions && echo "- 2026-11-11 · un choix" > docs/decisions/tour-9-autre.md && git add docs/decisions && git commit -q -m "decother writes another lot's file" && review decother
expect "another lot's decisions file: refused" 1 "autre lot" oui tour-9 decother
# Review of the lot (grave 1): the portal refuses for THIS reason from batch 2, and not at batch 1 (the toy has no
# self-test, so any branch is refused later on: the reason is what is checked).
portal_says() { # <label> <zone> <yes|no>
  local out
  git checkout -q fx-int
  out="$(scripts/bench/fusion-equipes.sh tour-9 "$2" 2>&1)"
  git merge --abort 2> /dev/null || true
  git reset -q --hard fx-int
  if { [ "$3" = yes ] && shows "$out" "decisions written outside"; } || { [ "$3" = no ] && ! shows "$out" "decisions written outside"; }; then
    echo "vert  $1"
  else
    reds=$((reds + 1)); echo "ROUGE $1"; printf '%s\n' "$out" | sed 's/^/      /'
  fi
}
portal_says "the portal names the decisions rule from batch 2" decnew yes
portal_says "the portal names the decisions rule for another lot's file" decother yes
portal_says "the portal leaves a lot's own decisions file alone" decown no
# EMPILES (package 52): a lot built on a finished lot brings that lot's decisions file. It passes only byte for byte as
# a version of the lot's own eq/ branch (scripts/bench/decisions-empilees.sh), in the pre-flight and in the portal.
git checkout -q -b eq/tour-9-empbas fx-int && mkdir -p docs/decisions && echo "- 2026-12-24 · le choix du bas" > docs/decisions/tour-9-empbas.md && git add docs/decisions && git commit -q -m "empbas decides"
stacked() { # <zone> [<command run before the lot's own work is committed>]
  git checkout -q -b "eq/tour-9-$1" "${3:-eq/tour-9-empbas}" && echo "$1" > "travail-$1.txt" && git add "travail-$1.txt" && { [ -z "${2:-}" ] || eval "$2"; } \
    && git commit -q -m "work of $1" && rapport "$1" && review "$1" && git checkout -q fx-int
}
stacked emphaut
stacked empmodif 'echo "- un mot de plus" >> docs/decisions/tour-9-empbas.md && git add docs/decisions'
stacked empmode 'chmod +x docs/decisions/tour-9-empbas.md && git add docs/decisions'
stacked empjournal 'echo "- du lot empjournal" >> docs/DECISIONS.md && git add docs/DECISIONS.md'
expect "EMPILES: the decisions of the lot below, untouched: ready" 0 "PRÉ-VOL : PRÊT" non tour-9 emphaut
portal_says "EMPILES: the portal lets them through too" emphaut no
for zone in empmodif empmode; do
  expect "EMPILES: the lot below's file changed ($zone): refused" 1 "décisions écrites ailleurs.*docs/decisions/tour-9-empbas.md" non tour-9 "$zone"
  portal_says "EMPILES: the portal refuses it too ($zone)" "$zone" yes
done
expect "EMPILES: docs/DECISIONS.md stays refused in a stacked lot" 1 "décisions écrites ailleurs.*: docs/DECISIONS.md *$" non tour-9 empjournal
git checkout -q eq/tour-9-empbas && echo "- 2026-12-25 · un second choix" >> docs/decisions/tour-9-empbas.md && git commit -q -am "empbas decides again" && git checkout -q fx-int
expect "EMPILES: an earlier version of the lot below: ready" 0 "PRÉ-VOL : PRÊT" non tour-9 emphaut
git branch -q -m eq/tour-9-empbas mis-de-cote
expect "EMPILES: the lot below has no branch: refused" 1 "décisions écrites ailleurs.*docs/decisions/tour-9-empbas.md" non tour-9 emphaut
portal_says "EMPILES: the portal refuses it too (no branch)" emphaut yes
git branch -q -m mis-de-cote eq/tour-9-empbas
# The script alone: what it leaves on the list is refused. <label> <expected list> <folder> <base> <branch> <list…>
left() {
  local label="$1" want="$2" dir="$3" base="$4" branch="$5" got; shift 5
  got="$(cd "$dir" && printf '%s\n' "$@" | bash scripts/bench/decisions-empilees.sh "$base" "$branch" 2>/dev/null)" || got="exit $?"
  if [ "$got" = "$want" ]; then echo "vert  EMPILES: $label"; else reds=$((reds + 1)); echo "ROUGE EMPILES: $label: « $got » (wanted « $want »)"; fi
}
low=docs/decisions/tour-9-empbas.md
left "a faithful copy leaves the list" "" . fx-int eq/tour-9-emphaut "$low"
left "only the faithful one leaves the list" "docs/DECISIONS.md" . fx-int eq/tour-9-empjournal docs/DECISIONS.md "$low"
left "a branch that does not exist: the caller keeps its whole list" "exit 2" . fx-int eq/tour-9-inconnue "$low"
# The integration already holds the second version: a branch that puts the first one back undoes a decision.
git checkout -q -b empint fx-int && mkdir -p docs/decisions && git show "eq/tour-9-empbas:$low" > "$low" && git add "$low" && git commit -q -m "empbas entered" && git checkout -q fx-int
left "an older version than the integration's: refused" "$low" . empint eq/tour-9-emphaut "$low"
left "a newer version than the integration's leaves the list" "" . eq/tour-9-emphaut eq/tour-9-empbas "$low"
git checkout -q -b empsans empint && git rm -q "$low" && git commit -q -m "the file taken out" && git checkout -q fx-int
left "the lot below's file taken out: refused" "$low" . empint empsans "$low"
# With a remote, only the pushed branch counts: a local one proves nothing. A cut clone has no whole history: refused.
git clone -q --no-local . "$t/clone" 2> /dev/null && git -C "$t/clone" branch -q eq/tour-9-emphaut origin/eq/tour-9-emphaut
cp scripts/bench/decisions-empilees.sh "$t/clone/scripts/bench/" 2> /dev/null
left "the pushed branch of the lot below is read" "" "$t/clone" origin/fx-int eq/tour-9-emphaut "$low"
git -C "$t/clone" branch -q eq/tour-9-empbas origin/eq/tour-9-empbas && git -C "$t/clone" update-ref -d refs/remotes/origin/eq/tour-9-empbas
left "a branch of the lot below that is not pushed: refused" "$low" "$t/clone" origin/fx-int eq/tour-9-emphaut "$low"
# (The copy is the lot below's last version: only the cut clone can refuse it.)
stacked emptete
git clone -q --depth 1 --no-single-branch "file://$t" "$t/court" 2> /dev/null && git -C "$t/court" branch -q eq/tour-9-emptete origin/eq/tour-9-emptete
cp scripts/bench/decisions-empilees.sh "$t/court/scripts/bench/" 2> /dev/null
left "the last version, whole clone: leaves the list" "" . fx-int eq/tour-9-emptete "$low"
left "the last version, a cut clone: refused" "$low" "$t/court" origin/fx-int eq/tour-9-emptete "$low"
# What the lot below took back, or what the integration took out, does not come back by a stacked lot.
version() { mkdir -p docs/decisions && printf '%s\n' "$@" > docs/decisions/tour-9-empretour.md && git add docs/decisions && git commit -q -m "empretour: $#"; }
back=docs/decisions/tour-9-empretour.md
git checkout -q -b eq/tour-9-empretour fx-int && version A && version A B && git branch empAB && version A && git checkout -q fx-int
left "a version the lot below took back since the integration's: refused" "$back" . eq/tour-9-empretour empAB "$back"
git checkout -q eq/tour-9-empretour && version A B && git checkout -q fx-int
left "the same version, put back for good by the lot below, leaves the list" "" . empAB~1 eq/tour-9-empretour "$back"
git checkout -q -b empotee empAB && git rm -q "$back" && git commit -q -m "the integration takes it out" && git checkout -q fx-int
left "a file the integration took out: refused" "$back" . empotee empAB "$back"
git checkout -q eq/tour-9-empretour && git rm -q "$back" && git commit -q -m "empretour takes its file out" && git checkout -q fx-int
left "a file taken out by the lot below too: refused" "$back" . empAB eq/tour-9-empretour "$back"
# The lot below entered at « A », went on, then took the integration in: that merge holds « A » but took nothing back.
git checkout -q -b eq/tour-9-empsuite fx-int && back2=docs/decisions/tour-9-empsuite.md && put() { mkdir -p docs/decisions && printf '%s\n' "$@" > "$back2" && git add docs/decisions && git commit -q -m "empsuite: $#"; }
put A && git branch empA && put A B && git branch empAB2 && put A B C && git checkout -q -b empentre fx-int && git merge -q --no-ff -m "Merge empsuite" empA \
  && git checkout -q eq/tour-9-empsuite && git merge -q --no-edit empentre && git checkout -q fx-int
left "the lot below took the integration in after: leaves the list" "" . empentre empAB2 "$back2"
git checkout -q -b empautre fx-int && put "written by someone else" && git checkout -q fx-int
left "the integration holds a version that is not the lot's: refused" "$back2" . empautre empAB2 "$back2"
# git cannot read the base's file: that is a doubt, not « the base has no such file ».
mkdir -p "$t/faux" && printf '#!/bin/sh\n[ "$1 $3" != "ls-tree empint" ] || exit 128\nexec %s "$@"\n' "$(command -v git)" > "$t/faux/git" && chmod +x "$t/faux/git"
PATH="$t/faux:$PATH" left "git fails on the base's file: refused" "$low" . empint eq/tour-9-emphaut "$low"
rm -rf "$t/clone" "$t/court" "$t/faux"
git branch -q -D empint empsans empAB empotee eq/tour-9-empretour empA empAB2 empentre empautre eq/tour-9-empsuite
over shop decold decnew decother decown
git checkout -q fx-int && sed -i 's/^paquet: .*/paquet: 1/' scripts/bench/portail-paquet.txt && git commit -q -am "back to batch 1 (test)"
portal_says "the decisions rule waits at batch 1" decold no
sed -i 's/^paquet: .*/paquet: 2/' scripts/bench/portail-paquet.txt && git commit -q -am "batch 2 again (test)"
# A lot never moves the batch itself (review, moyen 3): refused from batch 2.
git checkout -q -b eq/tour-9-paquet fx-int && sed -i 's/^paquet: .*/paquet: 9/' scripts/bench/portail-paquet.txt && git commit -q -am "a lot moves the batch" && review paquet
expect "a lot that moves the batch: refused" 1 "portail-paquet.txt" oui tour-9 paquet
git checkout -q fx-int
out="$(scripts/bench/fusion-equipes.sh tour-9 paquet 2>&1)"; git merge --abort 2> /dev/null || true; git reset -q --hard fx-int
if shows "$out" "moves the batch"; then echo "vert  the portal names the batch rule"; else reds=$((reds + 1)); echo "ROUGE the portal names the batch rule"; printf '%s\n' "$out" | sed 's/^/      /'; fi

over shop

# --- §13.9, first point (lot « portail3 », rules « from_paquet 4 ») --------------------------------------------------
# From here the toy's portal can go to the end of a merge: stand-ins for the replays with their self-test, for Gradle
# and for the judge (the real judge's functions, which rapport-zone.py reads; it prints the lines of juge.txt, then
# « chantier : N écarts », or no such line when the file juge-muet is there). A branch moves the judge by changing
# juge.txt.
git checkout -q fx-int
cat > scripts/bench/rejeu-defauts.sh <<'STUB'
#!/usr/bin/env bash
echo "1 verts, 0 rouges, 0 en quarantaine, 0 sautés" > "$PS_REJEUX_SELFTEST/selftest-resume.txt"
echo "a stamp" > "$PS_REJEUX_SELFTEST/selftest.ok"
echo "chantier : 0 écarts" > "$PS_REJEUX_SELFTEST/selftest-chantier.txt"
echo "r1 : oracle tenu"
STUB
printf '#!/usr/bin/env bash\nexit 0\n' > scripts/bench/gradle-file.sh
sed '/^if __name__ == "__main__":/,$d' "$src/scripts/bench/verifie-chantier.py" > scripts/bench/verifie-chantier.py
cat >> scripts/bench/verifie-chantier.py <<'STUB'
if __name__ == "__main__":
    gaps = [l for l in open("juge.txt", encoding="utf-8").read().splitlines() if l] if os.path.exists("juge.txt") else []
    for gap in gaps:
        print(gap)
    if not os.path.exists("juge-muet"):
        print(f"chantier : {len(gaps)} écarts")
STUB
chmod +x scripts/bench/rejeu-defauts.sh scripts/bench/gradle-file.sh scripts/bench/decisions-index.sh
old_gap="abcdef123 « vert: un ancien » : vert sans rouge du même test avant lui"
printf '%s\n%s\n' "$old_gap" "résumé refusé : un écart qui s'en ira" > juge.txt
git add scripts/bench juge.txt && git commit -q -m "the toy's portal goes to the end of a merge"
batch() { git checkout -q fx-int && sed -i "s/^paquet: .*/paquet: $1/" scripts/bench/portail-paquet.txt && git commit -q -am "batch $1 (test)"; }
# The real portal on one zone: its exit code in $prc, all it said in $pout, the integration's head before in $pbefore.
portal() { # <zone>
  git checkout -q fx-int
  pbefore="$(git rev-parse HEAD)"
  prc=0
  pout="$(scripts/bench/fusion-equipes.sh tour-9 "$1" 2>&1)" || prc=$?
}
said() { # <label> <0 when what was wanted was seen>
  if [ "$2" -eq 0 ]; then echo "vert  $1"; else reds=$((reds + 1)); echo "ROUGE $1 (portal: exit $prc)"; printf '%s\n' "$pout" | sed 's/^/      /'; fi
}
has() { shows "$pout" -F -- "$1"; }
# Nothing left of an undone merge: the head back where it was, no file changed or left behind, no trace folder.
untouched() { [ "$(git rev-parse HEAD)" = "$pbefore" ] && [ -z "$(git status --porcelain)" ] && [ -z "$(ls docs/audits/ultra/portail 2>/dev/null | grep -- "-$1\$")" ]; }

# Rule 1: the portal undoes a merge that makes the judge go up, counted against the previous portal trace.
batch 3
# (The zones' names: the first trace's folder « …-jzz » sorts AFTER the second's « …-jaa »; the previous trace is the
# last one committed, by the history, never the last by name.)
team jzz && rapport jzz && review jzz
portal jzz
said "the judge is not compared without a previous portal trace" "$( [ "$prc" -eq 0 ] && has "no previous portal trace" && echo 0 || echo 1)"
team jaa && printf '%s\n' "$old_gap" > juge.txt && git commit -q -am "one gap closed" && rapport jaa && review jaa
portal jaa
said "a lot that makes the judge go down is merged" "$( [ "$prc" -eq 0 ] && has "judge: 1 écarts (previous portal trace: 2" && echo 0 || echo 1)"
# The lot that goes up: the old gap is still there, printed with a shorter sha (8 letters where the trace has 9), and
# one gap is new.
new_gap="1234abcd « vert: un neuf » : vert sans rouge du même test avant lui"
team jup && printf '%s\n%s\n' "${old_gap/abcdef123/abcdef12}" "$new_gap" > juge.txt && git commit -q -am "one gap more" && rapport jup && review jup
portal jup
said "before batch 4 a judge that goes up is only said" "$( [ "$prc" -eq 0 ] && has "the judge goes up (1 → 2 écarts" && has "refused from batch 4" && echo 0 || echo 1)"
git reset -q --hard "$pbefore"
batch 4
portal jup
said "from batch 4 a lot that makes the judge go up is undone" "$( [ "$prc" -ne 0 ] && has "jup: the judge goes up (1 → 2 écarts" && has "undone" && untouched jup && echo 0 || echo 1)"
said "the refusal names the new gap, not the old one printed with a shorter sha" "$( has "$new_gap" && ! has "un ancien" && echo 0 || echo 1)"
team jmuet && echo x > juge-muet && git add juge-muet && git commit -q -m "the judge says no count" && rapport jmuet && review jmuet
portal jmuet
said "from batch 4 a judge without its « chantier : » line is undone" "$( [ "$prc" -ne 0 ] && has "jmuet: the judge printed no « chantier : N écarts » line" && untouched jmuet && echo 0 || echo 1)"
# A previous trace without the judge's count (an older portal's): nothing to compare with, the lot is merged.
git checkout -q fx-int && mkdir -p docs/audits/ultra/portail/2026-01-01-tour-9-faux \
  && echo "résumé absent" > docs/audits/ultra/portail/2026-01-01-tour-9-faux/selftest-chantier.txt \
  && git add docs/audits/ultra/portail && git commit -q -m "Portal traces of the merge of faux (tour-9)"
portal jup
said "a previous trace without the judge's count refuses nothing" "$( [ "$prc" -eq 0 ] && has "has no « chantier : » line" && echo 0 || echo 1)"

over shop

# Rule 2: a lot that says it fixes a blocking or grave defect adds its replay (rapport-zone.py --corrections). The
# report's line, one per defect fixed: « corrige: <id> | gravité: bloquant|grave|moyen|mineur | rejeu: <id du rejeu> »,
# or « … | rejeu impossible : <raison> ».
# The two tables that know a defect's gravity: the bench's verdicts (a row turned « corrigé ») and the round's triage.
git checkout -q fx-int && before_triage="$(git rev-parse HEAD)" && mkdir -p docs/audits/ultra/sieges/tour-9
printf '# Verdicts\ntour\titem\tcle\tgravite\tverdict\tetat\ntour-9\tT9-01\tk1\tgrave\tappli\touvert\ntour-9\tT9-02\tk2\tmineur\tappli\touvert\n' > docs/audits/ultra/verdicts.tsv
printf 'n°\tverdict\tgravité retenue\tfichier:fonction\tpreuve\nG1\tréel\tgrave\tA.kt:a\tvu\nG2\tréel\tmineur\tB.kt:b\tvu\nG3\tvoulu\tgrave\tC.kt:c\tvu\n' > docs/audits/ultra/sieges/tour-9/verdicts.tsv
git add docs/audits/ultra/verdicts.tsv docs/audits/ultra/sieges && git commit -q -m "the verdicts and the round's triage"
body="$(printf '# Rapport\n\ntests: FooTest\n\n- chemin: Accueil | test: FooTest#works\n')"
fixes() { # <zone> <lines added to the zone report…>: a lot whose report carries these lines, reviewed
  local zone="$1"
  shift
  rapport "$zone" "$(printf '%s\n' "$body" "$@")" && review "$zone"
}
replay() { mkdir -p "docs/audits/ultra/rejeux/$1" && echo oracle > "docs/audits/ultra/rejeux/$1/oracle.txt" && git add docs/audits/ultra/rejeux && git commit -q -m "replay $1"; }
team fnoreplay && fixes fnoreplay "corrige: D1 | gravité: grave | rejeu: r7"
expect "a grave fix whose replay is not added: refused" 1 "correction sans son rejeu : corrige « D1 » (grave): replay r7 is not a folder the branch adds" oui tour-9 fnoreplay
portal fnoreplay
said "the portal names the fix without its replay, nothing merged" "$( [ "$prc" -eq 8 ] && has "fnoreplay: fix without its replay: corrige « D1 » (grave): replay r7 is not a folder the branch adds" && has "not merged" && untouched fnoreplay && echo 0 || echo 1)"
team fold && fixes fold "corrige: D1 | gravité: bloquant | rejeu: r1"
expect "a replay that was already there is not the fix's replay: refused" 1 "corrige « D1 » (bloquant): replay r1 is not a folder the branch adds" oui tour-9 fold
team fnone && fixes fnone "corrige: D1 | gravité: grave"
expect "a grave fix that names no replay: refused" 1 "corrige « D1 » (grave): no replay named" oui tour-9 fnone
team fword && fixes fword "corrige: D1 | gravité: bloquant | rejeu impossible : non"
expect "« rejeu impossible » with a one-word reason: refused" 1 "corrige « D1 » (bloquant): « rejeu impossible » without a real reason" oui tour-9 fword
team fempty && fixes fempty "corrige: D1 | gravité: grave | rejeu impossible :"
expect "« rejeu impossible » with no reason: refused" 1 "corrige « D1 » (grave): « rejeu impossible » without a real reason" oui tour-9 fempty
team fshape && fixes fshape "corrige: D1, un grave, rejeu r7"
expect "a « corrige: » line in another shape: refused" 1 "is not « corrige: <id> | gravité:" oui tour-9 fshape
team freason && fixes freason "- corrige: D1 | gravité: grave | rejeu impossible : le défaut ne s'entend que sur un vrai téléphone"
expect "« rejeu impossible » with its reason is ready" 0 "PRÉ-VOL : PRÊT" non tour-9 freason
team fminor && fixes fminor "corrige: D2 | gravité: mineur" "corrige: D3 | gravité: moyen | rejeu: r1"
expect "a moyen or mineur fix needs no replay" 0 "PRÉ-VOL : PRÊT" non tour-9 fminor
over shop fnoreplay
# The ways around the line. A grave row of the bench's verdicts turned « corrigé » with no line for it:
team fflip && sed -i 's/\tgrave\tappli\touvert$/\tgrave\tappli\tcorrigé/' docs/audits/ultra/verdicts.tsv && git commit -q -am "T9-01 marked fixed" && fixes fflip
expect "a grave verdict turned « corrigé » without its line: refused" 1 "T9-01 (grave) turned « corrigé » in docs/audits/ultra/verdicts.tsv without its line" oui tour-9 fflip
team fflipminor && sed -i 's/\tmineur\tappli\touvert$/\tmineur\tappli\tcorrigé/' docs/audits/ultra/verdicts.tsv && git commit -q -am "T9-02 marked fixed" && fixes fflipminor
expect "a mineur verdict turned « corrigé » needs no line" 0 "PRÉ-VOL : PRÊT" non tour-9 fflipminor
# A grave of the round's triage named by the report, or by a commit of the branch, with no line for it:
team fnamed && fixes fnamed "## Fait" "- G1 / G2 : la note reste au-dessus du panneau."
expect "a grave of the triage named by the report without its line: refused" 1 "G1 (grave in docs/audits/ultra/sieges/tour-9/verdicts.tsv) is named in the zone report without its line" oui tour-9 fnamed
team fcommit && git commit -q --allow-empty -m "vert: G1, the note stays above the panel" && fixes fcommit
expect "a grave of the triage named by a commit without its line: refused" 1 "G1 (grave in docs/audits/ultra/sieges/tour-9/verdicts.tsv) is named in the commit « vert: G1, the note stays above the panel » without its line" oui tour-9 fcommit
team flower && fixes flower "corrige: G1 | gravité: mineur"
expect "a grave of the triage fixed as « mineur »: refused" 1 "corrige « G1 »: says mineur, docs/audits/ultra/sieges/tour-9/verdicts.tsv says grave" oui tour-9 flower
# (A branch that left before the triage was committed: the table is read at the integration's head.)
git checkout -q -b eq/tour-9-fearly "$before_triage" && echo fearly > travail-fearly.txt && git add travail-fearly.txt && git commit -q -m "work of fearly" \
  && fixes fearly "- G1 : la note reste au-dessus du panneau."
expect "a grave of a triage the branch does not hold yet is still known: refused" 1 "G1 (grave in docs/audits/ultra/sieges/tour-9/verdicts.tsv) is named in the zone report without its line" oui tour-9 fearly
team fnotfix && fixes fnotfix "- G1 reste couvert par le test du lot 1 ; G3 et G12 sont hors lot." "ne corrige pas: G1 : cité pour son test, le défaut reste ouvert"
expect "a grave only cited says so in one line, and is ready" 0 "PRÉ-VOL : PRÊT" non tour-9 fnotfix
team fnotfixword && fixes fnotfixword "- G1 reste couvert." "ne corrige pas: G1 : non"
expect "« ne corrige pas » with a one-word reason: refused" 1 "« ne corrige pas: G1 » without a real reason" oui tour-9 fnotfixword
# The whole way: the replay added with the fix, held, named by the line; the real portal merges the lot.
team fok && replay r7 && fixes fok "corrige: G1 | gravité: grave | rejeu: r7" "r7 : oracle tenu"
expect "a grave fix with its replay added is ready" 0 "PRÉ-VOL : PRÊT" non tour-9 fok
# Before batch 4 the rule waits: said by the pre-flight, not a word from the portal.
batch 3
expect "before batch 4 a fix without its replay is only said" 0 "correction sans son rejeu : corrige « D1 » (grave): replay r7 is not a folder the branch adds.* — refusé à partir du paquet 4" non tour-9 fnoreplay
portal fnoreplay
said "before batch 4 the portal merges a fix without its replay" "$( [ "$prc" -eq 0 ] && ! has "fix without its replay" && echo 0 || echo 1)"
git reset -q --hard "$pbefore"
batch 4
portal fok
said "the portal merges a grave fix with its replay" "$( [ "$prc" -eq 0 ] && has "fok: merged" && echo 0 || echo 1)"

over shop

# --- §13.5, last point (lot « portail4 », rule « from_paquet 7 ») ----------------------------------------------------
# No lot of the tutorial enters before a fresh beginner replayed it on the lot's branch: a lot that changes the
# tutorial zone carries, per control seat, « controle: <id> | code testé: <sha> | bloqués: 0 | graves neufs: 0 » in its
# zone report, the seat's own report being in the branch (rapport-zone.py --tuto). Portal: exit 10, before the merge.
git checkout -q fx-int
mkdir -p app/src/main/java/t/tuto && echo panneau > app/src/main/java/t/tuto/TutoPanel.kt && git add app/src/main && git commit -q -m "the application's tutorial"
tutofix() { # <zone>: a lot that changes the tutorial; its last change of the tutorial in $tsha
  team "$1" && echo "$1" >> app/src/main/java/t/tuto/TutoPanel.kt && git commit -q -am "the tutorial, changed by $1" && tsha="$(git rev-parse HEAD)"
}
seat() { # <id> <commit played>: a control seat's report, as the bench starts it
  mkdir -p "docs/audits/ultra/sieges/tour-9/controle/$1"
  printf 'code testé : %s\njoué par : sous-agent neuf\nsiege: a | profil: controle\nchapitre: 1 Un chapitre | ecran: 3 | compris du premier coup | vu\n' "$2" > "docs/audits/ultra/sieges/tour-9/controle/$1/rapport.md"
  git add "docs/audits/ultra/sieges/tour-9/controle/$1" && git commit -q -m "control seat $1"
}
tutofix tnone && fixes tnone
# Before batch 7 the rule waits: said by the pre-flight, not a word from the portal.
batch 6
expect "before batch 7 a tutorial lot without its control seat is only said" 0 "lot du tuto sans son siège de contrôle : no « controle: » line.* — refusé à partir du paquet 7" non tour-9 tnone
portal tnone
said "before batch 7 the portal merges a tutorial lot without its control seat" "$( [ "$prc" -eq 0 ] && ! has "control seat" && echo 0 || echo 1)"
git reset -q --hard "$pbefore"
batch 7
expect "a tutorial lot without its control seat: refused" 1 "lot du tuto sans son siège de contrôle : no « controle: » line" oui tour-9 tnone
portal tnone
said "the portal names the tutorial lot without its control seat, nothing merged" "$( [ "$prc" -eq 10 ] && has "tnone: tutorial lot without its control seat: no « controle: » line" && has "not merged" && untouched tnone && echo 0 || echo 1)"
tutofix told && seat Ha "$tsha" && played="$tsha" && echo encore >> app/src/main/java/t/tuto/TutoPanel.kt && git commit -q -am "one more change of the tutorial, after the seat" \
  && fixes told "controle: Ha | code testé: $played | bloqués: 0 | graves neufs: 0"
expect "a seat that played before the last change of the tutorial: refused" 1 "before the lot's last change of the tutorial" oui tour-9 told
portal told
said "the portal refuses the seat that played the older code with exit 10" "$( [ "$prc" -eq 10 ] && has "told: tutorial lot without its control seat" && untouched told && echo 0 || echo 1)"
tutofix tblocked && seat Ha "$tsha" && fixes tblocked "controle: Ha | code testé: $tsha | bloqués: 1 | graves neufs: 0"
expect "a control seat with a blocked chapter: refused" 1 "bloqués: 1" oui tour-9 tblocked
tutofix tinvented && fixes tinvented "controle: Ha | code testé: $tsha | bloqués: 0 | graves neufs: 0"
expect "a line without the seat's report in the branch: refused" 1 "controle/Ha/rapport.md" oui tour-9 tinvented
# An honest lot outside the tutorial: nothing asked, not a word about the tutorial from the pre-flight or the portal.
team plain && fixes plain
git checkout -q fx-int
out="$(scripts/bench/pre-vol.sh tour-9 plain 2>&1)"; rc=$?
if [ "$rc" -eq 0 ] && ! shows "$out" -i "tuto"; then echo "vert  a lot outside the tutorial: the pre-flight says nothing of the tutorial"; else reds=$((reds + 1)); echo "ROUGE a lot outside the tutorial (pre-flight: exit $rc)"; printf '%s\n' "$out" | sed 's/^/      /'; fi
portal plain
said "the portal merges a lot outside the tutorial and says nothing of the tutorial" "$( [ "$prc" -eq 0 ] && has "plain: merged" && ! shows "$pout" -i "tuto" && echo 0 || echo 1)"
# The whole way: the fix, the seat that played it, its line; the real portal merges the lot.
tutofix tok && seat Ha "$tsha" && fixes tok "controle: Ha | code testé: $tsha | bloqués: 0 | graves neufs: 0"
expect "a tutorial lot with its control seat is ready" 0 "tuto : .*siège(s) de contrôle" non tour-9 tok
portal tok
said "the portal merges a tutorial lot with its control seat" "$( [ "$prc" -eq 0 ] && has "tok: merged" && echo 0 || echo 1)"

over shop

# --- PLAN-REPARATIONS-CONSTATEES.md, rule 5 (lot « constate », rule « from_paquet 8 ») --------------------------------
# A lot writes « tenté » in docs/audits/ultra/corrections.tsv, never « corrigé », « rejoué » (the portal's) nor
# « constaté » (the chief's, after a control seat): portal exit 11, before the merge. After a merge, the portal itself
# turns the lot's « tenté » to « rejoué » when its proof (a replay of rejeux/) held on the merged head.
if [ -f scripts/bench/reparations.py ] || [ -f "$src/scripts/bench/reparations.py" ]; then
  git checkout -q fx-int
  [ ! -f "$src/scripts/bench/reparations.py" ] || cp "$src/scripts/bench/reparations.py" scripts/bench/
  # (The stand-in for the replays now says every replay of rejeux/ held, as the real one does on a green merge.)
  cat > scripts/bench/rejeu-defauts.sh <<'STUB'
#!/usr/bin/env bash
echo "1 verts, 0 rouges, 0 en quarantaine, 0 sautés" > "$PS_REJEUX_SELFTEST/selftest-resume.txt"
echo "a stamp" > "$PS_REJEUX_SELFTEST/selftest.ok"
echo "chantier : 0 écarts" > "$PS_REJEUX_SELFTEST/selftest-chantier.txt"
for d in docs/audits/ultra/rejeux/*/; do case "$(basename "$d")" in _*) ;; *) echo "$(basename "$d") : oracle tenu" ;; esac; done
STUB
  printf 'tour\titem\tsiege\tecran\tetat\tcommit\ttest\tnote\tcible\tphrase_acceptation\tsiege_origine\tconstat\ntour-9\tC1\tB/a\t15\tpas pris\t-\t-\t\t\tje touche Voz et la piste s ouvre\ttour-9/lotB/a\t\ntour-9\tC2\tB/a\t16\tpas pris\t-\t-\t\t\t\ttour-9/lotB/a\t\n' > docs/audits/ultra/corrections.tsv
  git add scripts/bench docs/audits/ultra/corrections.tsv && git commit -q -m "the register of the repairs"
  state() { # <zone> <item> <state> <proof>: the lot turns its line to this state
    team "$1" && sed -i "s/^\(tour-9\t$2\t[^\t]*\t[^\t]*\t\)[^\t]*\t[^\t]*\t[^\t]*/\1$3\t1234567\t$4/" docs/audits/ultra/corrections.tsv && git commit -q -am "$1 writes $2 $3"
  }
  state cself C1 corrigé r1 && fixes cself
  batch 7
  expect "before batch 8 a lot that writes « corrigé » is only said" 0 "état réservé du registre.* — refusé à partir du paquet 8" non tour-9 cself
  portal cself
  said "before batch 8 the portal merges a lot that writes « corrigé »" "$( [ "$prc" -eq 0 ] && ! has "repairs register" && echo 0 || echo 1)"
  git reset -q --hard "$pbefore"
  batch 8
  expect "a lot that writes « corrigé »: refused" 1 "état réservé du registre des réparations : .*tour-9 C1.*« corrigé »" oui tour-9 cself
  portal cself
  said "the portal names the lot that gives itself « corrigé », nothing merged" "$( [ "$prc" -eq 11 ] && has "cself: the lot gives itself a state of the repairs register" && has "not merged" && untouched cself && echo 0 || echo 1)"
  state cconst C1 constaté r1 && fixes cconst
  portal cconst
  said "the portal refuses a lot that writes « constaté » (the chief's)" "$( [ "$prc" -eq 11 ] && has "« constaté »" && untouched cconst && echo 0 || echo 1)"
  state crej C1 rejoué r1 && fixes crej
  expect "a lot that writes « rejoué » (the portal's): refused" 1 "état réservé du registre des réparations" oui tour-9 crej
  # The whole way: the lot says « tenté » with its replay r8, added and held; the portal merges it and writes « rejoué »
  # itself, in the commit of its traces. C2's proof is a replay the portal never played: it stays « tenté ».
  state ctente C1 tenté r8 && replay r8 && sed -i "s/^\(tour-9\tC2\t[^\t]*\t[^\t]*\t\)[^\t]*\t[^\t]*\t[^\t]*/\1tenté\t1234567\tr404/" docs/audits/ultra/corrections.tsv \
    && git commit -q -am "C2 tried" && fixes ctente "r8 : oracle tenu"
  expect "a lot that writes « tenté » is ready" 0 "PRÉ-VOL : PRÊT" non tour-9 ctente
  portal ctente
  c1="$(git show HEAD:docs/audits/ultra/corrections.tsv | awk -F '\t' '$2 == "C1" {print $5}')"
  c2="$(git show HEAD:docs/audits/ultra/corrections.tsv | awk -F '\t' '$2 == "C2" {print $5}')"
  said "the portal merges the lot and sets « rejoué » itself where the replay held" "$( [ "$prc" -eq 0 ] && has "ctente: merged" && [ "$c1" = "rejoué" ] && [ "$c2" = "tenté" ] \
    && [ "$(git log -1 --format=%s HEAD)" = "Portal traces of the merge of ctente (tour-9)" ] && echo 0 || echo 1)"
  said "« rejoué » is written by the commit of the traces, not by the lot" "$( [ "$(git show HEAD^:docs/audits/ultra/corrections.tsv | awk -F '\t' '$2 == "C1" {print $5}')" = "tenté" ] && shows "$(git show --stat HEAD)" corrections.tsv && echo 0 || echo 1)"
else
  reds=$((reds + 1)); echo "ROUGE scripts/bench/reparations.py is missing (the repairs register's rule)"
fi

over shop

# --- PLAN-TOUR-10 § 9.2, the pre-flight's guard rails (lot L7) ---------------------------------------------------------
# G3 (two open lots on one file), G4 (a file outside the report's « fichiers: » line), G11 (engine/ without
# « mesure avant: »), G15 (no Android SDK): rules « from_paquet 10 », and G4 and G11 only for lots whose base already
# holds the rule (branches in flight are spared). G6 (audio, big files, secrets): refused at once.
batch 10
lot10() { # <zone> <report's extra lines> <file> …: a lot of batch 10, its files, its report and its review
  local zone="$1" extra="$2" f
  shift 2
  git checkout -q -b "eq/tour-9-$zone" fx-int
  for f in "$@"; do mkdir -p "$(dirname "$f")"; echo "$zone" >> "$f"; git add "$f"; done
  git commit -q -m "work of $zone"
  rapport "$zone" "$(printf '# Rapport\n\ntests: FooTest\n\n- chemin: Accueil | test: FooTest#works\n%s' "$extra")"
  review "$zone"
}
# G3: a second lot on src/g3/commun.txt is refused, with both lots named; a lot stacked on another is not.
lot10 g3a "fichiers: src/g3/" src/g3/commun.txt src/g3/a.txt
lot10 g3b "fichiers: src/g3/" src/g3/commun.txt
expect "G3: two open lots on one file: refused" 1 "deux lots ouverts touchent « src/g3/commun.txt » : eq/tour-9-g3a et eq/tour-9-g3b" non tour-9 g3b
git checkout -q -b eq/tour-9-g3c eq/tour-9-g3a && echo c > src/g3/c.txt && git add src/g3/c.txt && git commit -q -m "stacked on g3a" && git checkout -q fx-int
rc=0; out="$(scripts/bench/lots-ouverts.sh tour-9 --branche eq/tour-9-g3c 2>&1)" || rc=$?
[ "$rc" -eq 0 ] && echo "vert  G3: a lot stacked on another does not bring that one's files" || { reds=$((reds + 1)); echo "ROUGE G3: stacked lot: exit $rc: $out"; }
rc=0; out="$(scripts/bench/lots-ouverts.sh tour-9 --libres src/g3/a.txt 2>&1)" || rc=$?
[ "$rc" -eq 1 ] && shows "$out" "« src/g3/a.txt » est déjà dans un lot ouvert (eq/tour-9-g3a)" && echo "vert  G3: the chief asks, the file is taken" || { reds=$((reds + 1)); echo "ROUGE G3: --libres taken: exit $rc: $out"; }
rc=0; out="$(scripts/bench/lots-ouverts.sh tour-9 --libres src/libre.txt 2>&1)" || rc=$?
[ "$rc" -eq 0 ] && echo "vert  G3: the chief asks, the file is free" || { reds=$((reds + 1)); echo "ROUGE G3: --libres free: exit $rc: $out"; }
git checkout -q fx-int && git branch -q -D eq/tour-9-g3b eq/tour-9-g3c
# G4: a file outside the report's list, or no list at all.
lot10 g4hors "fichiers: src/g4/a.txt" src/g4/a.txt src/g4/b.txt
expect "G4: a file outside « fichiers: »: refused" 1 "hors de la liste « fichiers: » du rapport : src/g4/b.txt" non tour-9 g4hors
lot10 g4sans "" src/g4sans/a.txt
expect "G4: no « fichiers: » line: refused" 1 "pas de ligne « fichiers: »" non tour-9 g4sans
over shop
# G6: a song, a file over 5 MB, a token: refused; a free kick of docs/sons/kicks-libres/ is on the white list.
lot10 g6wav "fichiers: src/g6/" src/g6/chanson.WAV
expect "G6: an audio file: refused" 1 "fichier audio hors liste blanche : src/g6/chanson.WAV" non tour-9 g6wav
git checkout -q -b eq/tour-9-g6gros fx-int && mkdir -p src/g6gros && head -c 5300000 /dev/zero > src/g6gros/gros.bin && git add src/g6gros && git commit -q -m big \
  && rapport g6gros "$(printf '# Rapport\n\ntests: FooTest\n\n- chemin: Accueil | test: FooTest#works\nfichiers: src/g6gros/')" && review g6gros
expect "G6: a file over 5 MB: refused" 1 "plus de 5 Mo : src/g6gros/gros.bin" non tour-9 g6gros
token="gh""p_$(printf 'a%.0s' $(seq 36))"
lot10 g6secret "fichiers: src/g6s/" src/g6s/conf.txt
git checkout -q eq/tour-9-g6secret && echo "token=$token" >> src/g6s/conf.txt && git commit -q -am "a token" && review g6secret
expect "G6: a token: refused" 1 "motif de secret" non tour-9 g6secret
lot10 g6mdp "fichiers: src/g6m/" src/g6m/conf.txt
git checkout -q eq/tour-9-g6mdp && echo "SIGNING""_PASSWORD=motdepasse123" >> src/g6m/conf.txt && git commit -q -am "a password" && review g6mdp
expect "G6: a password: refused" 1 "motif de secret" non tour-9 g6mdp
over shop
# FICHES-TROU: git shows a renamed file under its new name alone; the old one, taken away, is told too.
git checkout -q fx-int && mkdir -p src/ren docs/decisions docs/sons \
  && seq 40 > src/ren/vieux.txt && seq 40 > docs/decisions/tour-8-autre.md && seq 40 > docs/sons/permis.wav && seq 41 > docs/sons/pris.wav \
  && git add src/ren docs/decisions/tour-8-autre.md docs/sons && git commit -q -m "files to rename"
renames() { # <zone> <report's « fichiers: »> <old path> <new path> [<a line more>]
  git checkout -q -b "eq/tour-9-$1" fx-int && mkdir -p "$(dirname "$4")" && git mv "$3" "$4" && { [ -z "${5:-}" ] || echo "$5" >> "$4"; } \
    && git add "$4" && git commit -q -m "rename of $1" \
    && rapport "$1" "$(printf '# Rapport\n\ntests: FooTest\n\n- chemin: Accueil | test: FooTest#works\nfichiers: %s' "$2")" && review "$1"
}
renames renvieux "src/ren/neuf.txt" src/ren/vieux.txt src/ren/neuf.txt
expect "a renamed file whose old name is not listed: refused" 1 "hors de la liste « fichiers: » du rapport : src/ren/vieux.txt" non tour-9 renvieux
renames rendecision "" docs/decisions/tour-8-autre.md docs/decisions/tour-9-rendecision.md
expect "another lot's decisions file renamed as one's own: refused" 1 "décisions écrites ailleurs.*docs/decisions/tour-8-autre.md" non tour-9 rendecision
renames renwav "src/ren/" docs/sons/pris.wav src/ren/chanson.wav "un son de plus"
expect "an audio file renamed and changed: refused" 1 "fichier audio hors liste blanche : src/ren/chanson.wav" non tour-9 renwav
renames renpermis "docs/sons/" docs/sons/permis.wav docs/sons/deplace.wav
expect "an audio file already there, only moved, is ready" 0 "PRÊT" non tour-9 renpermis
git checkout -q fx-int && git branch -q -D eq/tour-9-renvieux   # two open lots on one file: G3
renames renok "src/ren/" src/ren/vieux.txt src/ren/neuf.txt
expect "a renamed file, both names listed, is ready" 0 "PRÊT" non tour-9 renok
# G11: engine/ without « mesure avant: ».
lot10 g11 "fichiers: engine/" engine/src/x.cpp
expect "G11: engine/ without « mesure avant: »: refused" 1 "mesure avant" non tour-9 g11
# TUYAU-CASSE: the same line, first in a long report, is read every time (« grep -q » behind a pipe left early, the
# writer died of SIGPIPE and pipefail made « found » read as « missing »).
lot10 g11long "$(printf 'fichiers: engine/\nmesure avant: export 12 s sur la tête'; printf '\nune ligne de la suite%.0s' $(seq 20000))" engine/src/long.cpp
expect "G11: « mesure avant: » early in a long report is read" 0 "PRÊT" non tour-9 g11long
# G15: no SDK on the disk.
export ANDROID_HOME="$t/pas-de-sdk"
lot10 g15 "fichiers: src/g15/" src/g15/a.txt
expect "G15: no Android SDK: refused" 1 "SDK Android introuvable" non tour-9 g15
export ANDROID_HOME="$t/sdk"
# The right case: listed files (a folder, a file), a free kick, engine/ with its measure before, a variable, not a secret.
lot10 g10ok "$(printf 'fichiers: src/ok/, engine/e.cpp docs/sons/kicks-libres/k.wav\nmesure avant: export 12 s sur la tête')" src/ok/a.txt engine/e.cpp docs/sons/kicks-libres/k.wav
git checkout -q eq/tour-9-g10ok && echo 'SIGNING''_PASSWORD="$SIGNING_PASSWORD"' >> src/ok/a.txt && git commit -q -am "a variable" && review g10ok
expect "G3 G4 G6 G11 G15: the right lot is ready" 0 "PRÊT" non tour-9 g10ok
# Branches in flight: a lot whose base does not hold the rule yet (G4, G11) is only told. (Its base: an integration
# whose pre-flight did not have the rule; the integration gets it back right after.)
git checkout -q fx-int && sed -i 's/rule « lot-fichiers »/rule « avant »/' scripts/bench/pre-vol.sh && git commit -q -am "a pre-flight without the rule"
git checkout -q -b eq/tour-9-g4vol && mkdir -p engine && echo v > engine/vol.cpp && git add engine/vol.cpp && git commit -q -m "in flight" && rapport g4vol && review g4vol
git checkout -q fx-int && git checkout -q fx-int~1 -- scripts/bench/pre-vol.sh && git commit -q -m "the rule is back"
expect "G4 G11: a branch in flight is only told" 0 "pas de ligne « fichiers: ».*branche en vol" non tour-9 g4vol

# --- shards.py selftest and policy on the merged tree (2026-12-15, EC17-S17: a seat missing from KNOWN_SKIPS seen only
# in the CI's « Quick checks »). The toy tree has scripts/ci/ but neither app/src/test nor .github: the check still runs.
shards() { # <zone> <exit code of « selftest »>: a lot that brings a stand-in scripts/ci/shards.py
  git checkout -q -b "eq/tour-9-$1" fx-int && mkdir -p scripts/ci
  printf 'import sys\nif sys.argv[1] == "selftest" and %s:\n    print("FAIL: seat FooSeatTest missing from KNOWN_SKIPS")\n    sys.exit(1)\n' "$2" > scripts/ci/shards.py
  git add scripts/ci/shards.py && git commit -q -m "shards of $1"
  rapport "$1" "$(printf '# Rapport\n\ntests: FooTest\n\n- chemin: Accueil | test: FooTest#works\nfichiers: scripts/ci/')" && review "$1"
}
shards shrouge True
expect "shards.py selftest red on the merged tree: refused" 1 "shards.py selftest rouge après la fusion : FAIL: seat FooSeatTest" non tour-9 shrouge
git checkout -q fx-int && git branch -q -D eq/tour-9-shrouge
shards shvert False
expect "shards.py selftest and policy green on the merged tree: ready" 0 "ok      scripts/ci/shards.py policy" non tour-9 shvert

# The common ancestors of the reviewed commit are the same for every file: they are asked once per branch, not once per
# file (package 52: 1,700 to 6,200 files changed since the review of a stacked lot, 0.5 s a merge in memory: hours).
over
bases_asked() { # <zone> <number of files the integration brings after the review>: prints how many times
  local i real
  team "$1" && review "$1"
  git checkout -q fx-int && mkdir -p "vrac-$1"
  for i in $(seq "$2"); do echo "$i" > "vrac-$1/$i.txt"; done
  git add "vrac-$1" && git commit -q -m "integration: $2 files"
  git checkout -q "eq/tour-9-$1" && git merge -q --no-edit fx-int && git checkout -q fx-int
  # (the integration goes on, so that its head is not what the team merged)
  echo suite >> README.md && git add README.md && git commit -q -m "integration goes on"
  real="$(command -v git)"; mkdir -p "$t/compte"; : > "$t/compte/log"
  printf '#!/bin/sh\n[ "$1 $2" != "merge-base --all" ] || echo x >> "%s"\nexec "%s" "$@"\n' "$t/compte/log" "$real" > "$t/compte/git"
  chmod +x "$t/compte/git"
  PATH="$t/compte:$PATH" scripts/bench/pre-vol.sh "tour-9" "$1" > "$t/compte/out" 2>&1
  shows "$(cat "$t/compte/out")" "rien n'a changé depuis" && wc -l < "$t/compte/log" || echo "refused"
  git branch -q -D "eq/tour-9-$1"
}
few="$(bases_asked vracdeux 2)"; many="$(bases_asked vracvingt 20)"
if [ "$few" = "$many" ] && [ "$few" != refused ]; then echo "vert  the common ancestors are asked once per branch, not once per file ($few times)"
else reds=$((reds + 1)); echo "ROUGE the common ancestors are asked again for each file: $few times for 2 files, $many for 20"; fi

echo
if [ "$reds" -eq 0 ]; then echo "test_pre_vol : tout est vert"; else echo "test_pre_vol : $reds ROUGE(S)"; exit 1; fi
