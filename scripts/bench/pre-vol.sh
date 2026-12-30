#!/usr/bin/env bash
# Pre-flight (« pré-vol »): everything that would get a merge or a CI run refused, said at once, in seconds, BEFORE
# asking for it. Reads only: never merges, never commits, never touches the working files or the index.
#
#   scripts/bench/pre-vol.sh <tour-N> <zone> [<zone> …]   before scripts/bench/fusion-equipes.sh (the portal): every
#                                                        reason the portal would refuse each zone, not just the first,
#                                                        the zones tried in the order given, each on top of the others
#   scripts/bench/pre-vol.sh --avant-relecture <tour-N> <zone> [<zone> …]
#                                                        the same BEFORE the fresh review is asked for: the review is
#                                                        not looked for, and a branch whose base has moved is refused
#                                                        (a conflict solved after the review costs a second review)
#   scripts/bench/pre-vol.sh --main [<ref>]              before a pull request to main (default ref: origin/main)
#   scripts/bench/pre-vol.sh --ci [--long]               before launching the CI by hand: its short, late steps run
#                                                        here first, as on a brand new runner; the engine's tests when
#                                                        the engine changed since they last passed here; --long adds
#                                                        scripts/real-projects.sh
#   scripts/bench/pre-vol.sh --ci --rapide               the CI's own first job (« quick »): only the checks of a few
#                                                        seconds (bench tests, the pre-flight's test, the workflows);
#                                                        nothing about pushes, the CI's state or the engine
#
# Exit 0: nothing found (« PRÊT »). Exit 1: at least one « RECALÉ » line. « À VOIR » lines never change the exit code.
# The portal stays the judge: this script repeats its checks (docs/AIDE-FUSIONS-TESTS.md) and warns when the portal's
# rules have changed since it was written.
set -uo pipefail
cd "$(dirname "$0")/../.." || exit 2

n_bad=0
n_warn=0
bad() { n_bad=$((n_bad + 1)); printf '  RECALÉ  %s\n' "$1"; [ -z "${2:-}" ] || printf '          → %s\n' "$2"; }
warn() { n_warn=$((n_warn + 1)); printf '  À VOIR  %s\n' "$1"; [ -z "${2:-}" ] || printf '          → %s\n' "$2"; }
ok() { printf '  ok      %s\n' "$1"; }
verdict() {
  echo
  if [ "$n_bad" -gt 0 ]; then
    echo "PRÉ-VOL : RECALÉ ($n_bad à corriger, $n_warn à voir). Ne rien lancer avant d'avoir corrigé."
    exit 1
  fi
  echo "PRÉ-VOL : PRÊT ($n_warn à voir)."
  exit 0
}
# « git merge-tree --write-tree » (git 2.38 and later) merges in memory. Prints the merged tree, then the files in
# conflict; returns 0 clean, 1 conflicts, 2 when this git cannot do it, 3 when the two have no common ancestor (a real
# merge refuses those).
dry_merge() {
  local out rc=0
  git merge-base "$1" "$2" >/dev/null 2>&1 || return 3
  out="$(git merge-tree --write-tree --name-only "$1" "$2" 2>/dev/null)" || rc=$?
  [ "$rc" -le 1 ] || return 2
  printf '%s\n' "$out" | sed -n '1p;2,/^$/p' | sed '/^$/d'
  return "$rc"
}

# The integration itself, whatever is checked out here: the local branch of that name when it holds origin's, else
# origin's. (Played from a lot's own workshop, HEAD is the lot, which always « holds » itself.)
integration="${PS_INTEGRATION:-ccr-80af1a1b-mn0wec}"
integration_head() {
  local here there
  here="$(git rev-parse -q --verify "refs/heads/$integration^{commit}")"
  there="$(git rev-parse -q --verify "refs/remotes/origin/$integration^{commit}")"
  if [ -n "$here" ] && { [ -z "$there" ] || git merge-base --is-ancestor "$there" "$here"; }; then echo "$here"; return 0; fi
  [ -n "$there" ] && echo "$there"
}

# Where the bench writes the control seats of a round: the small lots (« eq/p-<n> ») have theirs in sieges/petites/.
# The portal's own rule (fusion-equipes.sh).
seats_of() { if [ "$1" = p ]; then echo petites; else echo "$1"; fi; }

# The commit a team's branch is compared with: what it and the integration both hold already. One common ancestor: that
# one. Several (PREVOL-257: a lot built on another lot, which entered since: PAQUET-41.md), « git merge-base » names
# only one, and the other lot's files read as this lot's own: the ancestors are merged in memory, as git's own merge
# does for its base. A file they disagree on keeps its conflict marks there, so it still differs from the branch and
# is still checked. git failing to put them together: refused, as the portal, never read against one of them alone.
common_base() { # <head> <branch>
  local bases
  bases="$(git merge-base --all "$1" "$2")" || return 1
  # shellcheck disable=SC2086 # one word per base
  joined $bases
}
# These commits merged in memory. (Dated as the newest of them, as the portal's: the same twice give the same text.)
joined() { # <commit> [<commit> …]
  local one="$1" next tree rc day
  shift
  for next in "$@"; do
    rc=0
    tree="$(dry_merge "$one" "$next")" || rc=$?
    [ "$rc" -le 1 ] || return 1
    day="@$(git show -s --format=%ct "$one" "$next" | sort -n | tail -1) +0000" || return 1
    one="$(GIT_AUTHOR_NAME=pre-vol GIT_AUTHOR_EMAIL=pre-vol@localhost GIT_COMMITTER_NAME=pre-vol GIT_COMMITTER_EMAIL=pre-vol@localhost \
      GIT_AUTHOR_DATE="$day" GIT_COMMITTER_DATE="$day" git commit-tree "$(printf '%s\n' "$tree" | sed -n 1p)" -p "$one" -p "$next" -m "pre-vol: common base")" || return 1
  done
  printf '%s\n' "$one"
}

# (The portal's « replayed » and « set_right », same rules.)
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
  moved="$(git -c core.quotePath=false diff --no-renames --name-only "$replay" "$branch")" || return 1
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

# The files to look at after a review: what differs between the commit read and the branch, and what the integration
# brought since (from the commit read to <base>, the integration as the team merged it since) and that is not in the
# branch as the integration has it: a file dropped or put back during that merge is not in the first list. One the team had
# changed too is there even when nothing is wrong: « came_by_merge » tells (the portal's list, file for file).
after_review() { # <commit read> <base> <branch>
  local mb
  names() { git -c core.quotePath=false diff --no-renames --name-only "$@" | sort; }
  {
    names "$1" "$3"
    ! mb="$(common_base "$1" "$2")" || comm -12 <(names "$mb" "$2") <(names "$2" "$3")
  } | sort -u
}

# Is this file, in the branch, what merging the integration into the reviewed commit gives? Then the team did not write
# it after its review, however far the integration has gone since. The portal's own rule (fusion-equipes.sh, « changed
# after the review »), read against the same base.
# <with head>, <with base>: the common base of the commit read with $head and with <base>, empty when there is none. They are
# the same for every file: the caller asks them once (package 52: thousands of files, 0.5 s a merge in memory).
came_by_merge() ( # <file> <commit read> <base> <branch> <with head> <with base>
  # (mode and content; nothing when the file is not there)
  entry() { git ls-tree --full-tree "$1" -- "$2" | cut -f1; }
  read="$(entry "$2" "$1")"; now="$(entry "$4" "$1")"
  # The integration's own version, today's or the one merged since, of a file the team had not changed when it was read:
  # brought by a merge. When the team had changed it, only a clean merge of both sides is (below): the integration's
  # text alone means that the reviewed change was undone since.
  for side in head base; do
    if [ "$side" = head ]; then side="$head"; mb="$5"; else side="$3"; mb="$6"; fi
    [ "$(entry "$side" "$1")" = "$now" ] || continue
    [ -n "$mb" ] || continue
    [ "$read" != "$(entry "$mb" "$1")" ] || exit 0
  done
  for rev in "$2" "$3" "$4"; do git cat-file -e "$rev:$1" 2>/dev/null || exit 1; done
  mb="$6"; [ -n "$mb" ] || exit 1
  # The mode a merge gives: the side that changed it. Any other one was set by hand after the review.
  was="$(entry "$mb" "$1")"; side="$(entry "$3" "$1")"; mode="${read%% *}"
  [ "$mode" != "${was%% *}" ] || mode="${side%% *}"
  [ "${now%% *}" = "$mode" ] || exit 1
  d="$(mktemp -d)" || exit 1
  trap 'rm -rf "${d:?}"' EXIT
  git show "$2:$1" > "$d/o"; git show "$3:$1" > "$d/t"; git show "$4:$1" > "$d/l"
  git show "$mb:$1" > "$d/b" 2>/dev/null || : > "$d/b"
  if [ "$1" = docs/audits/ultra/corrections.tsv ]; then
    register_ok "$d/o" "$d/b" "$d/t" "$d/l" && exit 0
  elif [ "${1##*.}" = json ] && python3 -I scripts/bench/json-merge-ok.py "$d/o" "$d/b" "$d/t" "$d/l" 2>/dev/null; then exit 0
  elif git merge-file -p "$d/o" "$d/b" "$d/t" > "$d/m" 2>/dev/null && cmp -s "$d/m" "$d/l"; then exit 0; fi
  [ "${PS_JUGE_BOOST:-0}" = 1 ] && [ "${1##*.}" = png ] # (the tests look at the screenshots again after the merge)
)

# --- Before a pull request to main -----------------------------------------------------------------------------------
if [ "${1:-}" = "--main" ]; then
  ref="${2:-origin/main}"
  echo "== Avant une fusion vers main ($ref)"
  case "$ref" in origin/*) git fetch -q origin "${ref#origin/}" 2>/dev/null || warn "$ref n'a pas pu être rafraîchi : contrôle fait sur sa dernière copie connue" ;; esac
  git rev-parse -q --verify "$ref^{commit}" >/dev/null || { bad "$ref est introuvable"; verdict; }
  [ -z "$(git status --porcelain --untracked-files=no)" ] || warn "des changements ne sont pas commités : ils ne partiront pas dans la fusion"
  behind="$(git rev-list --count "HEAD..$ref")"
  merged="$(dry_merge "$ref" HEAD)"
  rc=$?
  if [ "$rc" -eq 0 ]; then
    ok "la branche se fusionne dans $ref sans conflit ($behind commit(s) de $ref pas encore ici)"
  elif [ "$rc" -eq 2 ]; then
    warn "ce git ne sait pas fusionner à blanc (2.38 au moins) : conflits non vérifiés"
  elif [ "$rc" -eq 3 ]; then
    bad "cette branche et $ref n'ont aucun ancêtre commun : git refusera la fusion" "vérifier le nom de la branche visée ; ne jamais forcer avec --allow-unrelated-histories sans l'accord de Benjamin"
  else
    files="$(printf '%s\n' "$merged" | sed 1d)"
    count="$(printf '%s\n' "$files" | grep -c .)"
    # A squash merge leaves main with the content of one of this branch's own commits: main then brings nothing new,
    # and every file changed since is a conflict. Recording main as merged, without taking anything, is exact.
    same="$(git log --format='%H %T' HEAD | awk -v t="$(git rev-parse "$ref^{tree}")" '$2 == t {print $1; exit}')"
    if [ -n "$same" ]; then
      bad "$count fichier(s) en conflit avec $ref, alors que $ref n'apporte rien de neuf : son contenu est exactement celui du commit $(git rev-parse --short "$same") de cette branche (fusion « squash »)" \
        "git merge -s ours $ref -m \"Record $ref as merged: same tree as $(git rev-parse --short "$same")\"   (aucun fichier ne change), puis relancer ce contrôle"
    else
      bad "$count fichier(s) en conflit avec $ref : $(printf '%s\n' "$files" | head -8 | tr '\n' ' ')$([ "$count" -le 8 ] || echo …)" \
        "fusionner $ref ici (git merge $ref), résoudre, rejouer les tests des fichiers touchés, puis relancer ce contrôle"
    fi
  fi
  verdict
fi

# --- Before launching the CI by hand ---------------------------------------------------------------------------------
if [ "${1:-}" = "--ci" ]; then
  long=0; quick=0
  for a in "${@:2}"; do
    case "$a" in
      --long) long=1 ;;
      --rapide) quick=1 ;;
      *) echo "pre-vol --ci : option inconnue « $a » (--long, --rapide)" >&2; exit 2 ;;
    esac
  done
  if [ "$quick" -eq 1 ]; then
    echo "== Contrôles rapides ($(git rev-parse --short HEAD))"
  else
    echo "== Avant de lancer la CI à la main ($(git rev-parse --short HEAD))"
    # (Not a linked third-party folder, « T » in git status, nor the portal's kept failures: as for « tour-N <zone> ».)
    [ -z "$(git status --porcelain --untracked-files=no | grep -v '^ T' | grep -v ' docs/audits/ultra/rejeux/_echecs/')" ] \
      || bad "des changements ne sont pas commités : la CI ne les verra pas" "committer, ou les mettre de côté"
  fi
  if [ "$quick" -eq 1 ]; then
    :
  elif git rev-parse -q --verify '@{upstream}' >/dev/null 2>&1; then
    [ "$(git rev-list --count '@{upstream}..HEAD')" -eq 0 ] || bad "des commits ne sont pas poussés : la CI tournerait sur l'ancien code" "git push, puis lancer la CI"
  else
    warn "cette branche ne suit aucune branche distante : vérifier que tout est poussé"
  fi
  # The same commit already red on GitHub: launching it again cannot turn it green.
  if [ "$quick" -eq 0 ] && [ -x scripts/bench/ci-etat.sh ]; then
    state="$(scripts/bench/ci-etat.sh HEAD 2>/dev/null | awk -F '\t' '$1 == "ci_build" {print $2}')"
    case "$state" in
      rouge) bad "la CI de ce commit est déjà rouge : la relancer telle quelle donnera le même rouge" "lire l'étape en échec, la reproduire ici, corriger, committer, puis seulement relancer" ;;
      "en cours") bad "une CI tourne déjà pour ce commit" "attendre son résultat" ;;
      vert) warn "la CI de ce commit est déjà verte : rien à relancer" ;;
      inconnu) warn "état de la CI inconnu : GitHub ne répond pas (ni gh ni son API publique) ; le vérifier sur la page Actions" ;;
    esac
  fi
  # The short checks the CI only reaches after an hour of tests, run here as a brand new runner would: an empty home,
  # no git identity, no user settings (a test that needs one fails here in seconds instead of there after an hour).
  bare="$(mktemp -d)"
  run_bare() { # <label> <command…>
    local label="$1" log
    shift
    log="$bare/$(echo "$label" | tr -c 'a-zA-Z0-9' _).log"
    if env -i PATH="$PATH" HOME="$bare" LANG=C.UTF-8 GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_NOSYSTEM=1 "$@" > "$log" 2>&1; then
      ok "$label"
    else
      bad "$label : rouge dans les conditions d'un runner neuf (journal : $log)" "$(grep -m3 -E '^FAIL|^ERROR|Error:|error:|fatal:|AssertionError' "$log" | cut -c1-160 | tr '\n' ' ')"
    fi
  }
  found=0
  for t in scripts/bench/test_socle.py scripts/bench/test_portail3.py scripts/bench/test_stable.py scripts/bench/test_portail4.py scripts/bench/test_constate.py scripts/bench/test_cpu_report.py scripts/bench/test_ultra_bench.py scripts/bench/test_report.py scripts/bench/test_defauts_caches.py scripts/bench/test_juge_dirs.py; do
    [ -f "$t" ] || continue
    found=1
    run_bare "$t" python3 -I "$t"
  done
  # The pre-flight's own test (and, through it, the portal's refusals).
  [ ! -f scripts/bench/test_pre_vol.sh ] || run_bare "scripts/bench/test_pre_vol.sh" bash scripts/bench/test_pre_vol.sh
  # pret.sh and fusion-touche-lot.sh (METHODE-V4 astuce C).
  for t in scripts/bench/test_pret.sh scripts/bench/test_fusion_touche_lot.sh; do [ ! -f "$t" ] || run_bare "$t" bash "$t"; done
  [ "$found" -eq 1 ] || warn "aucun test Python du banc ici (scripts/bench/test_*.py)"
  # (scripts/check-jni.sh needs a built engine: only where there is one.)
  if [ -x scripts/check-jni.sh ] && [ -n "$(find engine/build -path '*release*' -name NativeEngine.class 2>/dev/null | head -1)" ]; then
    run_bare "scripts/check-jni.sh" scripts/check-jni.sh
  fi
  python3 -I -c 'import PIL' 2>/dev/null || warn "Pillow manque ici pour python3 -I (la CI l'installe ; le banc « regarde » en a besoin)"
  # A workflow file that no longer parses stops every job at once.
  for y in .github/workflows/*.yml; do
    [ -f "$y" ] || continue
    python3 -I -c 'import sys, yaml; yaml.safe_load(open(sys.argv[1]))' "$y" 2>/dev/null || {
      python3 -I -c 'import yaml' 2>/dev/null && bad "$y ne se lit plus (YAML invalide)" "corriger le fichier avant tout lancement"
    }
  done
  # The quick mode stops here: the engine has its own job in the CI, the real projects their own step.
  [ "$quick" -eq 0 ] || verdict
  # The Gradle guard rail (PLAN-RESTE 7.2): its own test, about 15 s, needs a Gradle distribution already here.
  # Run with this home (it reads the Gradle distribution cached there; it never touches ~/.gradle); a skip is said.
  if [ -f scripts/bench/test_garde_gradle.sh ]; then
    if bash scripts/bench/test_garde_gradle.sh > "$bare/garde-gradle.log" 2>&1; then
      if grep -q '^SKIP' "$bare/garde-gradle.log"; then warn "scripts/bench/test_garde_gradle.sh : sauté ($(grep -m1 '^SKIP' "$bare/garde-gradle.log" | cut -c7-))"
      else ok "scripts/bench/test_garde_gradle.sh"; fi
    else
      bad "scripts/bench/test_garde_gradle.sh : rouge (journal : $bare/garde-gradle.log)" "$(grep -m3 -E '^(ROUGE|FAIL)' "$bare/garde-gradle.log" | cut -c1-160 | tr '\n' ' ')"
    fi
  fi
  free_gb="$(df -BG --output=avail . | tail -1 | tr -dc 0-9)"
  [ "${free_gb:-0}" -ge 4 ] || warn "disque : ${free_gb} Go libres ici (les tests longs en demandent 4)"
  # The engine's tests on Linux: every other job of the CI waits for them (« needs: engine »), so a red there costs
  # the whole run. Run here only when the engine or its script changed since they last passed here.
  if [ -x scripts/host-tests.sh ]; then
    stamp="build/pre-vol/host-tests.ok"
    engine="$(git rev-parse HEAD:engine 2>/dev/null) $(git rev-parse HEAD:scripts/host-tests.sh 2>/dev/null)"
    if [ -f "$stamp" ] && [ "$(cat "$stamp")" = "$engine" ] && git diff --quiet HEAD -- engine scripts/host-tests.sh; then
      ok "scripts/host-tests.sh : déjà verts ici pour ce moteur"
    else
      echo "  …       scripts/host-tests.sh (le moteur a changé depuis leur dernier vert ici)"
      if scripts/host-tests.sh > "$bare/host-tests.log" 2>&1; then
        mkdir -p "$(dirname "$stamp")" && echo "$engine" > "$stamp"
        ok "scripts/host-tests.sh"
      else
        bad "scripts/host-tests.sh : rouge (journal : $bare/host-tests.log)" "$(grep -m3 -E 'FAILED|FAIL:|error:|Error' "$bare/host-tests.log" | cut -c1-160 | tr '\n' ' ')"
      fi
    fi
  fi
  if [ "$long" -eq 1 ] && [ -x scripts/real-projects.sh ]; then
    echo "  …       scripts/real-projects.sh (long)"
    if scripts/real-projects.sh > "$bare/real-projects.log" 2>&1; then
      ok "scripts/real-projects.sh"
    else
      bad "scripts/real-projects.sh : rouge (journal : $bare/real-projects.log)" "$(grep -m3 -E 'FAILED|FAIL:|ALERTE|error:|Error' "$bare/real-projects.log" | cut -c1-160 | tr '\n' ' ')"
    fi
  else
    echo "  (scripts/real-projects.sh n'est pas lancé : « --ci --long » pour l'ajouter)"
  fi
  verdict
fi

# --- Before the portal (scripts/bench/fusion-equipes.sh) -------------------------------------------------------------
early=0
[ "${1:-}" = "--avant-relecture" ] && { early=1; shift; }
tour="${1:?usage: pre-vol.sh [--avant-relecture] <tour-N> <zone> [<zone> …] | --main [<ref>] | --ci [--long]}"
shift
[ $# -gt 0 ] || { echo "usage: pre-vol.sh [--avant-relecture] <tour-N> <zone> [<zone> …]" >&2; exit 2; }
traces_root="docs/audits/ultra/portail"
portal="scripts/bench/fusion-equipes.sh"
[ -f "$portal" ] && [ -f scripts/bench/relecture-verdict.py ] || { echo "pre-vol : le portail ($portal, relecture-verdict.py) n'est pas dans ce dépôt : à lancer depuis l'atelier d'intégration." >&2; exit 2; }
# The portal's refusals as this script knew them (their count and a fingerprint of their lines): a rule added or
# reworded since is said, never silently missed.
KNOWN_RULES="18 90127c7c59"
rules="$(grep -E 'not merged|undone' "$portal" | grep -c .) $(grep -E 'not merged|undone' "$portal" | sed 's/^ *//' | sha256sum | cut -c1-10)"
[ "$rules" = "$KNOWN_RULES" ] || warn "le portail a changé depuis l'écriture du pré-vol (règles : $rules, connues : $KNOWN_RULES)" \
  "relire les lignes « not merged » / « undone » de $portal, mettre à jour pre-vol.sh et sa ligne KNOWN_RULES"
replays() { git ls-tree --name-only "$1:docs/audits/ultra/rejeux" 2>/dev/null | grep -v '^_' | sort || true; }
# The batch of merges in progress (the portal's rules are frozen per batch: « from_paquet N » in the portal).
paquet="$(sed -n 's/^paquet: *\([0-9][0-9]*\).*/\1/p' scripts/bench/portail-paquet.txt 2>/dev/null | head -1)"
paquet="${paquet:-1}"
# A rule of the portal that starts with batch <N>: refused from then on, said before (« à partir du paquet N »).
rule_from() { # <N> <message> <fix>
  if [ "$paquet" -ge "$1" ]; then bad "$2" "$3"; else warn "$2 — refusé à partir du paquet $1 (paquet en cours : $paquet)" "$3"; fi
}

echo "== Atelier d'intégration ($(git rev-parse --abbrev-ref HEAD), $(git rev-parse --short HEAD))"
if [ -z "$(git status --porcelain --untracked-files=no | grep -v '^ T' | grep -vxF ' M docs/audits/registre-echecs.tsv')" ]; then
  ok "rien d'en cours dans l'atelier d'intégration"
else
  bad "l'atelier d'intégration a des changements non commités" "les committer ou les mettre de côté : le portail refuse de démarrer"
fi
free_gb="$(df -BG --output=avail . | tail -1 | tr -dc 0-9)"
[ "${free_gb:-0}" -ge 4 ] || warn "disque : ${free_gb} Go libres (le selftest du portail tombe rouge sous 2 Go)" "libérer de la place avant le portail (app/build des ateliers finis)"
# AUDIT-ULTRA §13.9: the portal plays the judge again after the merge and takes the merge back when its count went up
# since the previous portal trace (from batch 4). Not checked here (the judge reads the merged tree, its traces and
# the last self-test's summary): said once, with the count to stay under.
last_count="$(c="$(git log -1 --format=%H --grep='^Portal traces of the merge ' HEAD -- "$traces_root" 2>/dev/null)"; [ -z "$c" ] || git show "$c" -- "$traces_root" 2>/dev/null | sed -n 's/^+chantier : \([0-9][0-9]*\) écart.*/\1/p' | tail -1)"
[ -z "$last_count" ] || echo "  …       juge du chantier : $last_count écarts à la dernière trace du portail ; le portail annule la fusion d'un lot qui le fait monter (à partir du paquet 4, non contrôlé ici)"

# PLAN-TOUR-10 § 9.2, G15 (from batch 10): the portal runs Gradle here; without an Android SDK on the disk its tests
# never run (« classe n'a pas tourné », 2026-11-25). ANDROID_HOME, else ANDROID_SDK_ROOT, else local.properties.
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
[ -n "$sdk" ] || sdk="$(sed -n 's/^sdk\.dir=//p' local.properties 2>/dev/null | tail -1)"
if [ -n "$sdk" ] && [ -d "$sdk/platforms" ]; then
  ok "SDK Android sur le disque ($sdk)"
else
  where=""; [ -z "$sdk" ] || where=" ($sdk sans dossier platforms/)"
  rule_from 10 "SDK Android introuvable$where : les tests Gradle du portail ne tourneraient pas" \
    "export ANDROID_HOME=/opt/android-sdk (le dossier qui contient platforms/), ou une ligne « sdk.dir=<ce dossier> » dans local.properties, puis relancer le pré-vol"
fi

head="$(git rev-parse HEAD)" # moves on, in memory, as each clean zone is merged
for zone in "$@"; do
  branch="eq/$tour-$zone"
  review="docs/audits/ultra/$tour-$zone-relecture.md"
  echo "== $tour $zone ($branch)"
  git rev-parse -q --verify "$branch^{commit}" >/dev/null || { bad "la branche $branch n'existe pas ici"; continue; }
  # Held by what is checked out here, or by a lot given before it, is not « in the integration »: tried on the
  # integration itself, else every check below would compare the branch with itself and find nothing.
  held=""
  if git merge-base --is-ancestor "$branch" "$head"; then
    if ! real="$(integration_head)"; then
      bad "l'intégration « $integration » est introuvable ici, et la branche est dans ce qui est ouvert (${head:0:7}) : rien ne peut être comparé" \
        "git fetch origin $integration, puis relancer (PS_INTEGRATION nomme une autre intégration)"
      continue
    fi
    if ! git merge-base --is-ancestor "$branch" "$real"; then
      warn "ce qui est ouvert ici (${head:0:7}) contient la branche, l'intégration non : comparée à $integration (${real:0:7})"
      held="$head"
      head="$real"
    fi
  fi
  if ! base="$(common_base "$head" "$branch")"; then
    bad "la base commune de la branche et de l'intégration ne se calcule pas (git en panne, ou histoires sans lien)" \
      "relancer ; si cela dure, « git merge-base --all » dit pourquoi"
    base="$branch"
  fi
  # Work left uncommitted in the team's workshop never reaches the portal.
  shop="$(git worktree list --porcelain | awk -v b="refs/heads/$branch" '$1 == "worktree" {w = $2} $1 == "branch" && $2 == b {print w}')"
  # (« T »: a file the workshop links, a linked submodule of engine/third_party/…, as in the integration's own check.)
  if [ -n "$shop" ] && [ -d "$shop" ] && [ -n "$(git -C "$shop" status --porcelain --untracked-files=no 2>/dev/null | grep -v '^ T')" ]; then
    bad "l'atelier de l'équipe ($shop) a des changements non commités : ils ne seraient pas fusionnés" "committer dans la branche (avant la relecture), ou les jeter"
  fi

  # 1. The fresh review: committed in the branch, names the commit it read, nothing changed after it.
  text="$(git show "$branch:$review" 2>/dev/null)" || text=""
  if [ "$early" -eq 1 ]; then
    ok "relecture : pas encore demandée (contrôle d'avant relecture)"
  elif [ -z "$text" ]; then
    bad "pas de relecture neuve commitée dans la branche ($review)" "faire relire par un agent neuf qui n'a pas écrit le code ; le fichier se committe DANS la branche, avant le portail"
  else
    read_sha="$(printf '%s\n' "$text" | sed -n 's/^.*[Rr]elu *: *\([0-9a-f]\{7,40\}\).*$/\1/p' | head -1)"
    if [ -z "$read_sha" ] || ! git cat-file -e "$read_sha^{commit}" 2>/dev/null; then
      bad "la relecture ne nomme pas le commit qu'elle a lu (ligne « relu : <sha> »${read_sha:+ ; « $read_sha » est inconnu ici})" "ajouter « relu : <sha du commit relu> » dans $review"
    else
      said=()
      unread=0
      with_head="$(common_base "$read_sha" "$head")" || { with_head=""; unread=1; }
      with_base="$(common_base "$read_sha" "$base")" || { with_base=""; unread=1; }
      while IFS= read -r f; do
        [ -n "$f" ] && ! came_by_merge "$f" "$read_sha" "$base" "$branch" "$with_head" "$with_base" && said+=("$f")
      done < <(after_review "$read_sha" "$base" "$branch" | grep -vxF "$review" || true)
      after=" ${said[*]-}"
      if replay="$(replayed "$read_sha" "$branch" "$head")"; then
        # (A file that is its very text is cleared, no other; git failing here: the reading file by file stands.)
        ! right="$(set_right "$read_sha" "$branch" "$replay" "$review" "$base" "$head" "${said[@]}")" || after="$right"
      fi
      if [ "$unread" -eq 1 ]; then
        bad "le commit relu ($(git rev-parse --short "$read_sha")) ne se compare pas à l'intégration (git en panne, ou histoires sans lien)" \
          "relancer ; si cela dure, « git merge-base --all » dit pourquoi"
      elif [ -z "${after# }" ]; then
        ok "relecture commitée, « relu : $(git rev-parse --short "$read_sha") », rien n'a changé depuis"
      else
        bad "changé après la relecture ($(git rev-parse --short "$read_sha")) :$after" \
          "faire relire ces changements (relecture mise à jour, nouveau « relu : »), ou les retirer. Après la relecture, seuls bougent la relecture elle-même et une fusion de l'intégration"
      fi
    fi
    # 2. The verdict, as the portal reads it (every refusal of relecture-verdict.py).
    removed="$(comm -23 <(replays "$base") <(replays "$branch"))"
    changed="$(comm -12 <(replays "$base") <(replays "$branch") | while read -r id; do
      git diff --quiet "$base" "$branch" -- "docs/audits/ultra/rejeux/$id" || echo "changé:$id"; done)"
    evidence="$(git diff --name-only --no-renames "$base" "$branch" -- docs/audits/ultra/rouges-constates \
      | sed -n 's#^docs/audits/ultra/rouges-constates/\([^/]*\)/.*#\1#p' | sort -u | while read -r sha; do
        echo "constat:$sha:$(git rev-parse -q --verify "$sha^1" 2>/dev/null || true)"; done)"
    # shellcheck disable=SC2086
    if why="$(printf '%s\n' "$text" | python3 -I scripts/bench/relecture-verdict.py $removed $changed $evidence)"; then
      ok "verdict de la relecture accepté (0 bloquant, 0 grave, rejeux et rouges constatés nommés)"
    else
      while IFS= read -r line; do
        [ -n "$line" ] && bad "relecture refusée : $line" "corriger le défaut ou la ligne de la relecture ; sa DERNIÈRE ligne est « Verdict : 0 bloquant, 0 grave »"
      done <<< "$why"
    fi
  fi

  # 3. What a team branch never brings.
  touched="$(git diff --name-only --no-renames "$base" "$branch" -- "$traces_root" | tr '\n' ' ')"
  [ -z "$touched" ] || bad "la branche touche aux traces du portail : $touched" "retirer ces fichiers de la branche : seul le portail les écrit"
  decisions="$(git diff --name-only --no-renames "$base" "$branch" -- docs/DECISIONS.md docs/decisions | grep -vxF "docs/decisions/$tour-$zone.md")"
  # (A lot built on another brings that lot's file, untouched: decisions-empilees.sh, the portal's own rule too.)
  [ -z "$decisions" ] || { kept="$(scripts/bench/decisions-empilees.sh "$base" "$branch" <<< "$decisions" 2>/dev/null)" && decisions="$kept"; }
  decisions="$(tr '\n' ' ' <<< "$decisions" | sed 's/^ *$//')"
  [ -z "$decisions" ] || rule_from 2 "décisions écrites ailleurs que dans docs/decisions/$tour-$zone.md (docs/DECISIONS.md ou le fichier d'un autre lot) : $decisions" \
    "déplacer ces lignes dans docs/decisions/$tour-$zone.md (une ligne par choix) ; le portail le liste lui-même dans docs/DECISIONS.md après la fusion"
  git diff --quiet "$base" "$branch" -- scripts/bench/portail-paquet.txt || rule_from 2 "la branche change le paquet en cours (scripts/bench/portail-paquet.txt)" \
    "retirer ce changement : seule la discussion principale change le paquet, quand elle en ouvre un"
  # PLAN-RESTE 7.1: the zone report, as the portal reads it (scripts/bench/rapport-zone.py).
  report="docs/audits/ultra/$tour-$zone-rapport.md"
  if [ -f scripts/bench/rapport-zone.py ]; then
    added="$(comm -13 <(replays "$base") <(replays "$branch") | sed 's/^/ajout:/')"
    # shellcheck disable=SC2086
    if why="$(python3 -I scripts/bench/rapport-zone.py "$branch" "$report" $added)"; then
      ok "rapport de zone accepté ($report)"
    else
      while IFS= read -r line; do
        [ -z "$line" ] || rule_from 2 "rapport de zone refusé : $line" \
          "dans $report, commité dans la branche : une ligne « tests: <filtres Gradle> » (ou « tests: aucun : <raison> ») et la liste des chemins, une ligne « chemin: <écran> | test: Classe#méthode » par endroit, chaque test un @Test de app/src/test (ou, pour un endroit du banc, « test: scripts/…/test_x.py » ou .sh, un test présent dans la branche) ; pour chaque rejeu ajouté à rejeux/, sa dernière ligne « <id> : oracle tenu » (rejeu-defauts.sh, joué avec la correction)"
      done <<< "$why"
    fi
    # AUDIT-ULTRA §13.9 (from batch 4): a blocking or grave fix adds its replay (rapport-zone.py --corrections).
    # shellcheck disable=SC2086
    if why="$(python3 -I scripts/bench/rapport-zone.py --corrections "$branch" "$report" "base:$base" "tete:$head" "tour:$tour" $added)"; then
      ok "corrections : chaque bloquant ou grave dit corrigé ajoute son rejeu (ou aucun n'est dit corrigé)"
    else
      while IFS= read -r line; do
        [ -z "$line" ] || rule_from 4 "correction sans son rejeu : $line" \
          "dans $report : une ligne par défaut corrigé, « corrige: <id> | gravité: bloquant|grave|moyen|mineur | rejeu: <id du rejeu> » ; pour un bloquant ou un grave, le rejeu est un dossier que la branche AJOUTE à docs/audits/ultra/rejeux/ (avec sa ligne « <id> : oracle tenu »), ou bien « … | rejeu impossible : <raison> » ; un grave du tri seulement cité : « ne corrige pas: <id> : <raison> »"
      done <<< "$why"
    fi
    # AUDIT-ULTRA §13.5, last point (from batch 7): a lot of the tutorial comes with its control seat
    # (rapport-zone.py --tuto). A lot outside the tutorial zone: not a word.
    if why="$(python3 -I scripts/bench/rapport-zone.py --tuto "$branch" "$report" "base:$base" "tete:$head" "tour:$(seats_of "$tour")")"; then
      [ -z "$why" ] || ok "tuto : le lot touche au tuto, siège(s) de contrôle acceptés (${why#tuto: })"
    elif [ "${PS_JUGE_BOOST:-}" = 1 ]; then
      ok "tuto : siège de contrôle reporté à la grande vérification de fin (PS_JUGE_BOOST, mode boost)"
    else
      while IFS= read -r line; do
        [ -z "$line" ] || rule_from 7 "lot du tuto sans son siège de contrôle : $line" \
          "faire rejouer le tuto par un débutant neuf SUR CETTE BRANCHE, après le dernier commit qui change le tuto ; committer le dossier du siège (docs/audits/ultra/sieges/$(seats_of "$tour")/controle/<id>/ ou son sous-dossier <id>/<a-f>/, « code testé : <sha> » en tête de son rapport.md) et, dans $report, une ligne par siège : « controle: <id> | code testé: <sha> | bloqués: 0 | graves neufs: 0 » ; le tout AVANT la relecture"
      done <<< "$why"
    fi
  fi
  # PLAN-REPARATIONS-CONSTATEES.md, rule 5 (from batch 8): a lot writes « tenté » in the repairs register, never
  # « corrigé », « rejoué » (the portal's) nor « constaté » (the chief's) (reparations.py --lot). Nothing said otherwise.
  if [ -f scripts/bench/reparations.py ] && ! why="$(python3 -I scripts/bench/reparations.py --lot "$branch" "base:$base" "tete:$head")"; then
    while IFS= read -r line; do
      [ -z "$line" ] || rule_from 8 "le lot se donne un état réservé du registre des réparations : $line" \
        "dans docs/audits/ultra/corrections.tsv, le lot n'écrit que « tenté » (avec son commit et sa preuve dans la colonne test : l'id du rejeu, ou Classe#méthode) ; « rejoué », le portail le pose lui-même après la fusion quand la preuve tient ; « constaté », le chef d'après la ligne « corrigé » d'un siège de contrôle ; la phrase d'acceptation et le siège d'origine restent ceux du trieur"
    done <<< "$why"
  fi
  # PLAN-TOUR-10 § 9.2, G3 (from batch 10): one file, one open lot (scripts/bench/lots-ouverts.sh).
  if [ -x scripts/bench/lots-ouverts.sh ] && ! why="$(scripts/bench/lots-ouverts.sh "$tour" --base "$head" --branche "$branch" 2>&1)"; then
    rule_from 10 "${why#lots-ouverts : }" "un fichier = un seul lot ouvert : le second lot attend l'entrée du premier, ou retire ce fichier de sa liste"
  fi
  # G4 and G11 (from batch 10, rule « lot-fichiers »): only for lots whose base's pre-flight already holds the rule;
  # a branch in flight when the rule came is only told. (grep reads to the end: « -q » left early, git died of it and,
  # with pipefail, a refusal became a mere « seulement dit », one run in a few.)
  flight=""
  git show "$base:scripts/bench/pre-vol.sh" 2>/dev/null | grep -F 'rule « lot-fichiers »' >/dev/null || flight=" (branche en vol, partie avant la règle : seulement dit)"
  rule_lot() { if [ -n "$flight" ]; then warn "$1$flight" "$2"; else rule_from 10 "$1" "$2"; fi; }
  report_text="$(git show "$branch:$report" 2>/dev/null)" || report_text=""
  # G4: every file of the diff (docs/ excepted) is on the report's « fichiers: » line(s): paths, folders « dir/ » or
  # patterns « src/*.kt », separated by commas or spaces.
  listed="$(printf '%s\n' "$report_text" | sed -n 's/^[-* ]*[Ff]ichiers *: *//p' | tr ',`' '  ' | tr -s ' ' '\n' | grep .)"
  changed_files="$(git diff --name-only --no-renames "$base" "$branch" | grep -v '^docs/')"
  if [ -n "$changed_files" ] && [ -z "$listed" ]; then
    rule_lot "pas de ligne « fichiers: » dans $report : la liste des fichiers du lot n'est pas écrite" \
      "ajouter « fichiers: <chemin>, <dossier/>, … » (les fichiers de la fiche) dans $report, commité dans la branche"
  elif [ -n "$changed_files" ]; then
    outside=""
    while IFS= read -r f; do
      hit=0
      while IFS= read -r pat; do
        # shellcheck disable=SC2053
        if [ "$f" = "$pat" ] || { [ "${pat%/}" != "$pat" ] && [ "${f#"$pat"}" != "$f" ]; } || [[ "$f" == $pat ]]; then hit=1; break; fi
      done <<< "$listed"
      [ "$hit" -eq 1 ] || outside="$outside $f"
    done <<< "$changed_files"
    [ -z "$outside" ] || rule_lot "fichier(s) hors de la liste « fichiers: » du rapport :$outside" \
      "retirer ces changements de la branche, ou écrire « bloqué » au chef : il réécrit la fiche (hors liste, on ne touche à rien)"
  fi
  # G11: a lot that touches engine/ writes what it measured before (« mesure avant: »). (grep reads to the end, as above.)
  if [ -n "$(git diff --name-only --no-renames "$base" "$branch" -- engine/)" ] && ! printf '%s\n' "$report_text" | grep -iE '^[-* ]*mesure avant *:' >/dev/null; then
    rule_lot "le lot touche engine/ sans ligne « mesure avant: » dans $report" \
      "mesurer AVANT de changer le moteur (scripts/live-bench.sh, export, test du moteur) et écrire « mesure avant: <ce qui a été mesuré, chiffre> » dans $report"
  fi
  # G6 (at once): no audio outside the white list, no file over 5 MB, no secret in an added line. Our own check:
  # gitleaks (MIT), git-secrets and trufflehog are not installed here nor in the CI and know nothing of audio files.
  # White list (frozen 2026-12-01): audio the integration already tracks, and docs/sons/kicks-libres/ (eq/kicks-libres-moteur).
  # (A file only moved, not one byte changed, brings nothing the integration does not hold already; a copy is refused.)
  moved="$(git -c core.quotePath=false diff --name-only -M100% --diff-filter=R "$base" "$branch")"
  while IFS= read -r f; do
    [ -n "$f" ] || continue
    ! grep -qxF -- "$f" <<< "$moved" || continue
    size="$(git cat-file -s "$branch:$f" 2>/dev/null || echo 0)"
    [ "$size" -le 5242880 ] || bad "fichier de plus de 5 Mo : $f ($((size / 1048576)) Mo)" "le retirer de la branche et de son historique : le dépôt est public, rien de lourd n'y entre"
    case "${f,,}" in
      *.wav|*.mp3|*.flac|*.zip)
        if ! git cat-file -e "$head:$f" 2>/dev/null && [ "${f#docs/sons/kicks-libres/}" = "$f" ]; then
          bad "fichier audio hors liste blanche : $f" "le retirer de la branche et de son historique : dépôt public, jamais une chanson de Benjamin, un son de pack ou un nom de vendeur"
        fi ;;
    esac
  done < <(git -c core.quotePath=false diff --name-only --no-renames --diff-filter=AM "$base" "$branch")
  secret_re='gh''p_[A-Za-z0-9]{36}|-----BEGIN [A-Z ]*PRIVATE ''KEY-----|SIGNING_''PASSWORD *[=:] *["'"'"']?[^$"'"'"'[:space:]{]{6,}'
  secret="$(git diff "$base" "$branch" | grep '^+' | grep -v '^+++' | grep -cE "$secret_re")"
  [ "$secret" -eq 0 ] || bad "motif de secret dans $secret ligne(s) ajoutée(s) (jeton GitHub, clé privée ou SIGNING_PASSWORD écrit en clair)" \
    "retirer la ligne de la branche ET de son historique, puis changer ce secret : le dépôt est public"
  links="$(git ls-tree -r "$branch" | awk '$1 == "120000" {print $4}' | tr '\n' ' ')"
  [ -z "$links" ] || bad "lien(s) symbolique(s) commité(s) : $links" "git rm --cached ces liens (les sous-modules liés de l'atelier ne se committent jamais)"

  # 4. The merge itself, in memory, on top of the zones before it.
  merged="$(dry_merge "$head" "$branch")"
  rc=$?
  behind="$(git rev-list --count "$branch..$head")"
  if [ "$rc" -eq 2 ]; then
    warn "ce git ne sait pas fusionner à blanc (2.38 au moins) : conflits non vérifiés"
  elif [ "$rc" -eq 3 ]; then
    bad "la branche n'a aucun ancêtre commun avec l'intégration : elle n'a pas été créée par equipe-atelier.sh" "repartir d'un atelier créé par scripts/bench/equipe-atelier.sh cree"
  elif [ "$rc" -eq 1 ]; then
    files="$(printf '%s\n' "$merged" | sed 1d)"
    bad "conflit de fusion sur $(printf '%s\n' "$files" | grep -c .) fichier(s) : $(printf '%s\n' "$files" | head -6 | tr '\n' ' ')" \
      "dans l'atelier de l'équipe : fusionner l'intégration, résoudre, rejouer les tests ciblés, PUIS la relecture (un fichier résolu à la main compte comme « changé après la relecture »)"
    printf '%s\n' "$files" | head -3 | while read -r f; do
      by="$(git log -1 --format=%s "$base..$head" -- "$f" | cut -c1-90)"
      [ -z "$by" ] || printf '          %s : touché côté intégration par « %s »\n' "$f" "$by"
    done
  elif git merge-base --is-ancestor "$branch" "$head"; then
    # A branch the integration already holds (the same commit, or one of its ancestors) brings nothing: no commit in
    # memory (git said « duplicate parent » for it), no word on its base.
    warn "la branche est déjà dans l'intégration : rien à fusionner" "vérifier le nom de la branche, ou la retirer de la liste"
  else
    tree="$(printf '%s\n' "$merged" | head -1)"
    ok "se fusionne sans conflit ($behind commit(s) d'intégration que la branche n'a pas)"
    if [ -z "$(git ls-tree --name-only "$tree:docs/audits/ultra/rejeux" 2>/dev/null | grep -v '^_')" ]; then
      bad "plus aucun rejeu dans docs/audits/ultra/rejeux/ après la fusion" "garder au moins un rejeu : le portail annule une fusion qui les retire tous"
    fi
    # The CI's « Quick checks » run shards.py selftest and policy: a new seat missing from KNOWN_SKIPS was seen only
    # there (2026-12-10 paquet 9, 2026-12-14 EC17-S17). Played here on the merged tree, extracted to a scratch folder;
    # only the paths the tree holds are extracted (git archive refuses a path it does not find).
    shpaths=""
    for p in scripts/ci app/src/test .github; do git cat-file -e "$tree:$p" 2>/dev/null && shpaths="$shpaths $p"; done
    shtmp="$(mktemp -d)"
    # shellcheck disable=SC2086 # the paths are word-split on purpose
    if git cat-file -e "$tree:scripts/ci/shards.py" 2>/dev/null \
        && git archive "$tree" $shpaths | tar -x -C "$shtmp" 2>/dev/null; then
      for sub in selftest policy; do
        if shout="$(python3 -I "$shtmp/scripts/ci/shards.py" "$sub" 2>&1)"; then
          ok "scripts/ci/shards.py $sub"
        else
          bad "scripts/ci/shards.py $sub rouge après la fusion : $(printf '%s\n' "$shout" | grep -m1 -i 'fail\|error\|missing' | cut -c1-200)" \
            "un siège neuf (HumanTester concret) va dans KNOWN_SKIPS, daté, dans le même commit que le test (procuration de Benjamin, 2026-12-15)"
        fi
      done
    else
      warn "scripts/ci/shards.py introuvable après la fusion : selftest et policy non joués"
    fi
    rm -rf "$shtmp"
    # The team's targeted tests ran on an older base when the integration's code has moved since.
    if [ "$behind" -gt 0 ] && ! git diff --quiet "$base" "$head" -- . ':!docs'; then
      if [ "$early" -eq 1 ]; then
        bad "le code de l'intégration a bougé depuis le départ de l'équipe ($behind commit(s)) : ses tests ciblés ont tourné sur l'ancienne base" \
          "fusionner l'intégration dans la branche, rejouer les tests ciblés, puis seulement demander la relecture"
      else
        warn "le code de l'intégration a bougé depuis le départ de l'équipe ($behind commit(s)) : ses tests ciblés ont tourné sur l'ancienne base" \
          "fusionner l'intégration dans la branche et rejouer les tests ciblés AVANT la relecture ; sinon c'est le portail qui trouvera le rouge, après la fusion"
      fi
    fi
    # The next zone is tried on top of this one, as the portal does.
    head="$(GIT_AUTHOR_NAME=pre-vol GIT_AUTHOR_EMAIL=pre-vol@localhost GIT_COMMITTER_NAME=pre-vol GIT_COMMITTER_EMAIL=pre-vol@localhost \
      git commit-tree "$tree" -p "$head" -p "$branch" -m "pre-vol: $zone (in memory)")"
  fi
  # The next one is tried on all of what was open, as before, brought up to the integration when it was behind it: a lot
  # tried earlier, or held by the batch open here, is never forgotten.
  if [ -n "$held" ]; then
    head="$held"
    if ! git merge-base --is-ancestor "$real" "$held"; then
      rc=0
      clash="$(dry_merge "$held" "$real")" || rc=$?
      if [ "$rc" -ne 0 ] || ! head="$(joined "$held" "$real")"; then
        head="$held"
        bad "ce qui est ouvert ici ne se fusionne pas avec l'intégration ($integration, ${real:0:7}) : $(printf '%s\n' "$clash" | sed 1d | tr '\n' ' ')" \
          "fusionner $integration ici et régler le conflit, puis relancer : la suite est comparée à ce qui est ouvert, sans l'intégration"
      fi
    fi
  fi
done
# Repeated-failure alarm (Benjamin, 2026-11-02 and 2026-11-14): a chantier failing twice, or a defect coming back.
while IFS= read -r line; do
  case "$line" in ALERTE*) warn "$line" "écrire à Benjamin : boucle possible, cause, Fable utile ou pas" ;; esac
done < <(python3 "$(dirname "$0")/alerte-repetition.py" etat 2>&1 || true)
verdict
