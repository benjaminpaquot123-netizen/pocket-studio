#!/usr/bin/env bash
# Audit method v2 (META-AUDIT change 5): plays the replay tests of fixed defects, before every merge of a team's branch.
#   scripts/bench/rejeu-defauts.sh [<id> …]      (all of docs/audits/ultra/rejeux/ when none is given)
# One self-test for all of them (lot REP-BANC-REJEUX), then six at a time (one Gradle run, seats a-f), through the one
# Gradle queue. Prints one line per test:
# « <id> : oracle tenu » or « <id> : oracle non tenu … »; exits 1 when one is not held.
# PS_REJEUX_SELFTEST=<folder>: that self-test is copied there (fusion-equipes.sh, PLAN-RESTE 7.7).
set -euo pipefail
root="$(cd "$(dirname "$0")/../.." && pwd)"
dir="${PS_REJEUX_DIR:-$root/docs/audits/ultra/rejeux}"
if [ $# -gt 0 ]; then ids=("$@"); else mapfile -t ids < <(find "$dir" -mindepth 1 -maxdepth 1 -type d ! -name '_*' -printf '%f\n' | sort); fi
[ ${#ids[@]} -gt 0 ] || { echo "No replay test in $dir."; exit 0; }
work="$(mktemp -d)"
trap 'rm -rf "${work:?}"' EXIT
failed=0
# The verdict of a run the bench calls « oracle tenu », checked against its journal (see below): « oracle tenu » or
# « oracle non tenu (geste n raté : …) » for the first tag gesture without its proof.
tag_proof() {
  local rej="$1" journal="$2" n i f verb arg rest finger name
  n="$(sed -n 's/^rejeu\.n=//p' "$rej/oracle.txt" | head -1)"
  [ -n "$n" ] || n="$(ls "$rej"/cmd-*.txt 2>/dev/null | sed 's/.*cmd-\([0-9]*\)\.txt/\1/' | sort -n | tail -1)"
  for ((i = 1; i <= ${n:-0}; i++)); do
    f="$rej/cmd-$i.txt"
    [ -f "$f" ] || continue
    verb=""; arg=""; rest=""
    read -r verb arg rest < "$f" || true
    verb="${verb,,}"
    case "$verb" in touche|appui-long|double-touche|glisse) ;; *) continue ;; esac
    case "$arg" in ''|[0-9]*|-[0-9]*) continue ;; esac
    # A refusal first: HumanTester writes no « ETIQUETTE » for a tag with no point a finger could touch.
    if grep -q "^#$i REFUS" "$journal"; then
      echo "oracle non tenu (geste $i raté : « $arg » refusé : $(grep -m1 "^#$i REFUS" "$journal" | sed "s/^#$i REFUS //"))"; return
    fi
    if ! grep -qF "#$i ETIQUETTE $arg :" "$journal" 2>/dev/null; then
      echo "oracle non tenu (geste $i raté : l'étiquette « $arg » n'a pas été touchée, journal sans « ETIQUETTE »)"; return
    fi
    finger="$(grep -m1 "^#$i DOIGT " "$journal" | sed "s/^#$i DOIGT //")"
    if [ -z "$finger" ]; then
      echo "oracle non tenu (geste $i raté : « $arg » sans « DOIGT » au journal)"; return
    fi
    name="${finger#désactivé }"; name="${name#dans:}"; name="${name%% *}"
    case "$arg" in
      vue_*) [ "${finger#vue « "${arg#vue_}" »}" != "$finger" ] && continue ;;
      *\*) [ -n "$name" ] && [ "${name#"${arg%\*}"}" != "$name" ] && continue ;;
      *) [ "$name" = "$arg" ] && continue ;;
    esac
    echo "oracle non tenu (geste $i raté : le doigt est tombé sur « $finger », pas sur « $arg »)"; return
  done
  echo "oracle tenu"
}
# Lot REP-BANC-REJEUX: the lot of the self-test holds every replay asked, a folder each under its own name: its gestures,
# and its options with its oracle.
lot="$work/lot"
mkdir -p "$lot"
# The replays asked, as they are in $dir: the copies below are played, so a replay corrected meanwhile must not be held.
sources() { local i; for i in "${ids[@]}"; do echo "$i"; (cd "$dir/$i" && sha256sum -- *.txt); done; }
# « t1-02/ » (the shell's completion) and « ./t1-02 » are t1-02. A name with « .. » leaves $dir: PS_REJEUX_DIR is for that.
for k in "${!ids[@]}"; do
  id="$(sed -E 's|/+|/|g; s|^(\./)+||; s|/$||' <<< "${ids[k]}")"
  case "/$id/" in //|*/../*|*/./*) echo "rejeu « ${ids[k]} » : hors de $dir (un autre dossier se donne par PS_REJEUX_DIR)"; exit 1 ;; esac
  ids[k]="$id"
done
asked="$(sources)"
names=()
declare -A name_of=() id_of=()
for id in "${ids[@]}"; do
  # One folder a replay: « <kept folder>/<id> » is named « <kept folder>__<id> » in the lot. Two replays never share one:
  # the second's gestures would be played for both.
  name="${id//\//__}"
  while [ -n "${id_of[$name]:-}" ] && [ "${id_of[$name]}" != "$id" ]; do name="${name}_"; done
  names+=("$name"); name_of[$id]="$name"; id_of[$name]="$id"
  mkdir -p "$lot/$name"
  cp "$dir/$id/"*.txt "$lot/$name/"
  # PLAN-RESTE 7.5: the seat the replay was made from (oracle.txt's « source=<folder> (…) »), for a verdict that says
  # what differs from it (the last different screen, a button no longer under the finger).
  src="$(sed -n 's/^source=//p' "$dir/$id/oracle.txt" | head -1 | sed 's/ (.*//')"
  case "$src" in /*) ;; ?*) src="$root/$src" ;; esac
  { cat "$dir/$id/start.txt"; if [ -n "$src" ] && [ -d "$src" ]; then echo "rejeu.origine=$src"; fi
    grep -v '^source=' "$dir/$id/oracle.txt"; } > "$lot/$name/start.txt"
done
# Banc fiable 1.2 and the external audit: no replay without a green self-test on ITS seats: a red one plays none.
"$root/scripts/bench/selftest.sh" "$lot" > "$lot/selftest.log" 2>&1 || {
  echo "selftest rouge : rejeux non joués"; cat "$lot/selftest-resume.txt" 2>/dev/null || tail -5 "$lot/selftest.log"
  # Dry run 7.6: the bench's scripts' own log goes with the lot (removed on exit): its failures are shown here.
  if [ -f "$lot/selftest-scripts.log" ]; then grep -E '^(FAIL|Traceback|AssertionError)' "$lot/selftest-scripts.log" | head -5 || true; fi
  exit 1; }
# PLAN-RESTE 7.7: the self-test (summary, stamp, judge, JUnit results: all a sealed summary needs) is left in
# $PS_REJEUX_SELFTEST: the portal keeps it as its own instead of running the Bench* tests a second time.
if [ -n "${PS_REJEUX_SELFTEST:-}" ]; then
  cp -r "$lot"/selftest* "$lot/junit" "${PS_REJEUX_SELFTEST:?}/"
fi
# Exit 0 when the lot's stamp names each of these replays as it is now (selftest.sh's « dossier: » lines: its options and
# gestures). The rest of the stamp (its commit, its lot, its results) is checked by human-tester.sh (tampon.sh verifie)
# before every batch: a stamp without its « lot: » line is refused there, so it is not read here.
named() {
  local id now line
  grep -q '^lot: ' "$lot/selftest.ok" 2>/dev/null || return 0
  now="$("$root/scripts/bench/selftest.sh" --dossiers "$lot")" || { echo "tampon : les dossiers de $lot ne se lisent pas"; return 1; }
  for id in "$@"; do
    line="$(grep -E "^dossier: [0-9a-f]{64} " <<< "$now" | awk -v id="$id" '$3 == id')"
    [ -n "$line" ] && grep -qxF -- "$line" "$lot/selftest.ok" \
      || { echo "tampon : il ne nomme pas le dossier $id tel qu'il est (options ou gestes)"; return 1; }
  done
}
# Exit 0 when the lot's folders are those the stamp names, and the replays in $dir those copied: before AND after a batch
# (the bench reads each gesture when it plays it). Every folder, not only the batch's: one changed, nothing more is played.
unchanged() {
  named "${names[@]}" || return 1
  [ "$(sources 2>&1)" = "$asked" ] || { echo "tampon : des rejeux de $dir ont changé depuis le self-test : relance la commande"; return 1; }
}
stamped=no; [ ! -f "$lot/selftest.ok" ] || stamped=yes
seats=(a b c d e f)
for ((start = 0; start < ${#ids[@]}; start += 6)); do
  run="$work/run-$start"
  mkdir -p "$run"
  for ((k = 0; k < 6 && start + k < ${#ids[@]}; k++)); do
    id="${ids[start + k]}"; name="${names[start + k]}"; s="${seats[k]}"
    mkdir -p "$run/$s"
    # The seat is the lot's folder replayed, nothing more: human-tester.sh then asks for the stamp of that lot.
    { cat "$lot/$name/start.txt"; echo "rejeu=$lot/$name"; } > "$run/$s/start.txt"
    echo "$id" > "$run/$s/id.txt"
  done
  # BANC-REJEUX (t9-75-kit): PackStore copies the styles' default sounds once per JVM (a static flag), so only the first seat
  # of each test JVM (up to 4 per batch) had them: a replay's screens hung on its place in the batch. Replays run with none, every seat alike.
  # Provisional (2026-12-14): a phone has them since d79007d81; this flag goes once HumanTester resets them per seat.
  if unchanged > "$run/gradle.log"; then
    GRADLE_ARGS="${GRADLE_ARGS:-} -Pdefault.sounds=0" "$root/scripts/human-tester.sh" "$run" > "$run/gradle.log" 2>&1 || true
    # After it, no human-tester.sh follows to refuse a stamp gone meanwhile.
    { { [ "$stamped" = no ] || [ -f "$lot/selftest.ok" ] || { echo "tampon : il n'est plus là après la série"; false; }; } && unchanged; } >> "$run/gradle.log" \
      || rm -f "$run"/[a-f]/rejeu.txt
  fi
  # A refused stamp: said, no replay of this batch is held (« pas de verdict (banc) » for each).
  grep '^tampon : ' "$run/gradle.log" || true
  for s in "${seats[@]}"; do
    [ -f "$run/$s/id.txt" ] || continue
    id="$(cat "$run/$s/id.txt")"; name="${name_of[$id]}"
    verdict="$(cat "$run/$s/rejeu.txt" 2>/dev/null || echo "pas de verdict (banc)")"
    # Tour 5 (rejeux6): the journal of every run is kept, « tenu » or not (the zone report and the next tour read it), and a « tenu »
    # needs its proof (review of rejeux6, grave 1): EVERY gesture the replay aims at by a tag, up to rejeu.n, was really touched
    # (« #n ETIQUETTE <tag> : »), not refused (« #n REFUS »), and the finger landed in that very element (« #n DOIGT <tag> »,
    # « dans:<tag> » for a part of it, a family's member for « prefix* », « vue « X » » for vue_X), never in another one or nowhere.
    keepj="$dir/_journaux/$id"
    rm -rf "${keepj:?}"; mkdir -p "$keepj"
    cp "$run/$s/journal.txt" "$run/$s/rejeu.txt" "$run/$s/start.txt" "$keepj/" 2>/dev/null || true
    # The lot goes on exit: a kept start.txt names the replay's own folder, still there tomorrow.
    [ ! -f "$keepj/start.txt" ] || sed -i "s|^rejeu=$lot/.*|rejeu=$dir/$id|" "$keepj/start.txt"
    if [ "$verdict" = "oracle tenu" ]; then
      verdict="$(tag_proof "$lot/$name" "$run/$s/journal.txt")"
    fi
    echo "$verdict" > "$keepj/verdict.txt"
    echo "$id : $verdict"
    if [ "$verdict" != "oracle tenu" ]; then
      failed=1
      # Banc fiable 1.5: a red replay is kept (its journal, screens as text, verdict) and its end shown.
      # (Not for the waiting replays of rejeux-attente/: their « non tenu » is the expected one.)
      [ "$(basename "$dir")" != "rejeux-attente" ] || continue
      keep="$dir/_echecs/$(date +%F)/$id"
      mkdir -p "$keep"
      cp "$run/$s/"*.txt "$keep/" 2>/dev/null || true
      [ ! -f "$keepj/start.txt" ] || cp "$keepj/start.txt" "$keep/"
      # No journal: the seat never started; the bench's own log says why.
      [ -f "$run/$s/journal.txt" ] || tail -40 "$run/gradle.log" > "$keep/gradle-fin.log" 2>/dev/null || true
      echo "  gardé : ${keep#"$root"/}"
      # Without a journal, « tail » fails: that must not end the run before the other replays are said.
      tail -10 "$run/$s/journal.txt" 2>/dev/null | sed 's/^/  | /' || true
    fi
  done
done
exit "$failed"
