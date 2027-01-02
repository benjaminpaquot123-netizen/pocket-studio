#!/usr/bin/env bash
# Guard of the integration (tour 11, G2; PLAN-TOUR-10 § 9.2): every first-parent merge of the integration is the
# portal's own: « Merge team … » (scripts/bench/fusion-equipes.sh) or « Portal traces … ». A hand merge outside the
# portal (1656c7932, tour 10) turns the CI's bench tests red. A hand merge of texts only (.md) passes, named; so does
# the entry of a package that names its green CI and brings exactly the code of the package's head.
#   scripts/bench/garde-integration.sh [--fetch] [--integration <branch>] [--depuis <commit>] [<head>]
# The head (HEAD by default) is what CI runs on: a package head that contains the integration. The integration checked
# is the part of it this head holds: its merge base with origin/<integration>, walked by first parents back to the
# freeze (--depuis; merges before it are history). --fetch (CI, shallow checkout of one commit): fetches the integration
# and deepens the head down to the day before the freeze (--shallow-since: seconds; a full --unshallow, or a partial
# fetch with --filter, took more than 4 minutes on this repository).
# Exit: 0 every merge is the portal's (or nothing to check); 1 a merge is not; 2 cannot check (no integration).
set -euo pipefail
integration="${PS_INTEGRATION:-ccr-80af1a1b-mn0wec}"
# The freeze: the integration's tip when this guard was written (2026-12-01). Earlier hand merges are history.
depuis=9fee269afd5ef6ae5aa82c97c14581589097b612
# The day before the freeze (committed 2026-12-01 16:55 UTC): how far --fetch deepens a shallow checkout.
depuis_jour=2026-11-30
fetch=0
head=HEAD
while [ $# -gt 0 ]; do
  case "$1" in
    --fetch) fetch=1 ;;
    --integration) integration="${2:?--integration <branch>}"; shift ;;
    --depuis) depuis="${2:?--depuis <commit>}"; shift ;;
    -*) echo "garde-integration : option inconnue $1" >&2; exit 2 ;;
    *) head="$1" ;;
  esac
  shift
done
ref="refs/remotes/origin/$integration"
if [ "$fetch" = 1 ]; then
  deepen=()
  [ "$(git rev-parse --is-shallow-repository)" = true ] && deepen=(--shallow-since="$depuis_jour" "$(git rev-parse "$head^{commit}")")
  # A branch that origin no longer has (a later session's new integration) is a warning, not a red: no false error.
  if ! git ls-remote --exit-code -q origin "refs/heads/$integration" > /dev/null 2>&1; then
    if git ls-remote -q origin HEAD > /dev/null 2>&1; then
      echo "garde-integration : AVERTISSEMENT : $integration n'existe plus sur origin (PS_INTEGRATION ?) : rien à vérifier."
      exit 0
    fi
  fi
  ok=0
  for attempt in 1 2 3; do
    if git -c gc.auto=0 fetch -q --no-tags origin "+refs/heads/$integration:$ref" "${deepen[@]}"; then ok=1; break; fi
    echo "garde-integration : récupération ratée (essai $attempt sur 3)." >&2
    [ "$attempt" = 3 ] || sleep $((attempt * 5))
  done
  [ "$ok" = 1 ] || { echo "garde-integration : branche d'intégration $integration irrécupérable sur origin : vérification impossible." >&2; exit 2; }
fi
git rev-parse -q --verify "$ref^{commit}" > /dev/null \
  || { echo "garde-integration : branche d'intégration $integration introuvable (origin/$integration) : vérification impossible." >&2; exit 2; }
git rev-parse -q --verify "$depuis^{commit}" > /dev/null \
  || { echo "garde-integration : le commit du gel ${depuis:0:9} est introuvable (historique trop court ? --fetch)." >&2; exit 2; }
tip=""
git merge-base --is-ancestor "$depuis" "$head" && tip="$(git merge-base "$head" "$ref" 2> /dev/null)" || true
if [ -z "$tip" ] || ! git merge-base --is-ancestor "$depuis" "$tip"; then
  echo "garde-integration : la tête ne contient l'intégration que d'avant le gel (${depuis:0:9}) : rien à vérifier."
  exit 0
fi
merges="$(git log --first-parent --merges --format='%h %s' "$depuis..$tip")"
# Pardoned hand merges (Benjamin's choice, 2026-12-02, answer « B »): full sha, one per line, each logged in
# docs/audits/ultra/ERREURS-PASSEES.md. History could not be rewritten; never add one without that log line.
pardons="c5864d0859534d95ed51b520692dac50dc0ea305
a1d6517d089818e618c641deeb83c69d68abcc62
af065c25c969e96c384207d27d685128a3128a4d
631d1934faa1433402f15bc69a847ce9781aa7f2
0b0951272280b6c829f4f868819382c7121b6da2
f4af580de5c697fff7ff2e399345726067a28dc0
7b54208ff8334b9997d92123fb55228ffbc053ce
df080569c0e8afa31c6e9eb114433f330f536716
60f10048b7808128cddece8c03c23c8249d091d6
08521e93e97ad6e9f80fa653db1b9e09c975c51d
97495bc391816164cf22bf263c53bbac45ad709f
0fdbdf9c3c38c8934d3be5390c0f50fea6ad82ca
37a6ff466a9dfaecbb83c1790ee82fd69bf03fed
ddcfba5e5492bf7cce22aa56e21c7fb85c093c2f
27aa62628101bd4660afb7c44508b0e959f3b82a
9885037c50fb99966a27a5ef9358b3e213ae3440
e83a2c698ed81fd032c9a18d029e04ee2d8e451a
47c1ad8cb52ddda7347ac7486b423286f848cf7c
4666112ebacb2e39e1a84cffb069220a1aa1c21e
26e11b8f647a259f37c5bcef669441080ae4862d
f2a6b3c238c9d75dcd5bd54dbb5caecaf680c1b7
2970cec91d4669a745928052df457d40342b2c7b
050efc3f3b231d1ebec950fb44baeaa9f4eb4207
fa40f6ca8e8b893c351476d8741d9a44b8e4ff3d
caf6c6d2b04a009ed2f76be2f76a06019f949dd0
b26ae6b466f605ed586132bc792991b7fe9aca5e
a045841d28c7a794fd59b0c61524077ff80bbad2
4342de05397d66b302cf261757c09ad9b5f3dfa0
987e8189afd03ea3e3178d4e203235694e0dabe3
5e4d237251824d3c31f20b28041045ffab86a3b3
5d871448bfd7cabd9e122a4ff2618896e0346120
8a33643d63c8daf9885f5e472b55133c0c0a98d0
db4678f1f0cb6cae79b12821bad0a77798fbab81
09f04b944f042c7f3f6acf237e6b8ce888bceead
981b9ef99a5d24618450dd32eef8915a3eba1d6f
c5d87f8e53d82861c495e388123913bf18d273c4
729bc5e817433bdab5952da8d5914d458849bcea
070f9628bbdadec7066b6c1e4a9b798d073ac07c
11a8c1a40a8fc9338a67844b72b79c858871eec7
36e87b8f186fdc212a1ac876ffd7991c1b4df272
7c840b61303d5e1b33314a39a2c20f906125b808
aea60996842b66e6d23ed27131fd1a3bd2d77192
29e53ca579dd15e07cb142170df9859ab2a8cb81
182b83f461f45820077725fe6eaf55f8f2bead79
53aad73c47334735344dc3a5c8bd2bd945b5c523
3d504372cf7624b77ec83a734c175cef0441a26f
04c184fdc19adca9e814bfee4e80b122a8f58841
8ac1c013e21558792944a44accd97edbbbc22b24
80ce45b1d1240e6ca33f00a9311643d03e52a409
c8bdd3130734edd9f592e4fb7918637b76caab28
9a86beda35620cc7d70a632f9476844e1fe03417
c7d692cf1c738d26bc7f6498f23c59aee278b322
d51ab149297401acc82a93144f03f845c7e58286
fb616de948f390a777d839f1f7bb5fd95bbb770d
55d27edebe31287c77ddb6c5467832238f1bb3aa
ea7954f9f40eff2bb1cd324032a8c2df8c7f006e
32129209483417e5a59f460c7254abd4f485ab6e
dbb5ddd255a9f258264a1a15dfe0e7fe6495d70e
1185b10d3110e5d8897d3f6629b416eadab943cc
eaf60bd6b1489e19b9337cb1eda1108558d637a4
36e173905242a53772808043750ed68828fc2426
b5f50eae7cb07621cf8e3e3d75eecbc23e7e3af1
36a700f75d8b8a070088618cb12c76aec4aec872"
# Lot « file-rapide » (2026-12-15): a hand merge that brings only texts (every file it changes on the integration is
# a .md) is not a way around the portal: no code, no test, no reference image enters by it. It passes, named. Runs
# 1132, 1144 and 1151 were red on such merges, and each one cost a pardon line above and a full CI. Anything else
# (one file that is not a .md, or a merge that cannot be read) is refused as before.
# A text is a .md at the root or under docs/ (the same rule as scripts/ci/etendue.py): a .md that ships inside the app
# or sits beside a script is read by the app or by a test, it is code here. A .md of docs/ that a test reads still
# passes this guard; the CI's scope does not let it by (etendue.py: a full run).
not_a_text() { grep -Ev '^([^/]+|docs/.+)\.md$' > /dev/null; } # stdin: file names; true when one of them is not a text
texts_only() { # <merge>
  local files
  files="$(git diff --name-only "$1^1" "$1" 2> /dev/null)" || return 1
  [ -n "$files" ] || return 1
  ! printf '%s\n' "$files" | not_a_text
}
# Same lot: the entry of a package (the chef's merge once its CI is green) is not a way around the portal either,
# when two things hold: its message names the package and its green CI (« Merge package … (CI 1154 green) … »,
# the line scripts/bench/entree-paquet.sh prints), and the code after the merge is exactly the code of the package's
# head, the one that CI judged (the two differ by texts only: what the chef wrote meanwhile). Run 1156 was red on
# 37a6ff466. A package that did not hold the integration's code, or a merge that names no green CI, is refused.
# The message also names the head it merges (a short sha of the merge's second parent): the green CI it cites is
# tied to the code that enters, and scripts/bench/paquet-verifie.sh can be asked about that very commit.
package_entry() { # <merge> <subject>
  local files second word named=1
  grep -Eqi '(package|paquet) ' <<< "$2" || return 1
  grep -Eq 'CI [0-9]+ green' <<< "$2" || return 1
  second="$(git rev-parse -q --verify "$1^2^{commit}" 2> /dev/null)" || return 1
  # Word by word: a branch name that ends in a date (eq/paquet-20261215) must not eat the space before the sha.
  for word in $(printf '%s\n' "$2" | tr -c '0-9a-zA-Z' '\n' | grep -Ex '[0-9a-f]{7,40}'); do
    case "$second" in "$word"*) named=0 ;; esac
  done
  [ "$named" = 0 ] || return 1
  files="$(git diff --name-only "$1^2" "$1" 2> /dev/null)" || return 1
  ! printf '%s\n' "$files" | grep . | not_a_text
}
bad="$(printf '%s\n' "$merges" | grep -Ev '^[0-9a-f]+ (Merge team |Portal traces )' | grep . || true)"
if [ -n "$bad" ]; then
  kept=""
  while IFS= read -r line; do
    h="${line%% *}"
    full="$(git rev-parse -q --verify "$h^{commit}" 2> /dev/null || true)"
    if [ -n "$full" ] && printf '%s\n' $pardons | grep -x "$full" > /dev/null; then
      echo "garde-integration : fusion à la main pardonnée (ERREURS-PASSEES) : $line"
    elif [ -n "$full" ] && texts_only "$full"; then
      echo "garde-integration : fusion à la main de textes seuls : $line"
    elif [ -n "$full" ] && package_entry "$full" "${line#* }"; then
      echo "garde-integration : entrée de paquet : $line"
    else
      kept="$kept$line"$'\n'
    fi
  done <<< "$bad"
  bad="$(printf '%s' "$kept" | grep . || true)"
fi
count="$(printf '%s\n' "$merges" | grep -c . || true)"
if [ -n "$bad" ]; then
  echo "garde-integration : fusion(s) faite(s) à la main sur $integration (hors portail : ni « Merge team … » ni « Portal traces … ») :" >&2
  printf '  %s\n' "$bad" | sed 's/^  /  /' >&2
  echo "Une fusion dans l'intégration passe par le portail (scripts/bench/fusion-equipes.sh). Défaire celle-ci (git revert -m 1) ou la refaire par le portail." >&2
  exit 1
fi
echo "garde-integration : $count fusion(s) de $integration depuis le gel (${depuis:0:9}), toutes du portail, pardonnées, de textes seuls ou entrées de paquet."
