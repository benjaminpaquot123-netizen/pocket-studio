#!/usr/bin/env bash
# « Moteur seul » on Linux (lot moteur-seul): the three frozen songs of engine/bench/data/moteur-seul,
# played by ps_live as is (40 s each), twice. Both runs must post the same commands and end at the same
# place, with the level equal to 0.1 dB; then the numbers are checked against reference.tsv.
#
#   scripts/bench/moteur-seul.sh            play, compare, check the reference (exit 1 on a difference)
#   scripts/bench/moteur-seul.sh --update   play, compare, write the reference (numbers only)
#   scripts/bench/moteur-seul.sh embed      rewrite MoteurSeulMorceaux.kt from the data files
#
# Env: OUT (default build/moteur-seul), JOBS. Synthetic sounds only: no audio is read from or written to git.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
DATA="$ROOT/engine/bench/data/moteur-seul"
PY="python3 -I $ROOT/scripts/bench/moteur-seul.py"
REF="$DATA/reference.tsv"
KT="$ROOT/app/src/benTest/java/com/pocketstudio/bentest/MoteurSeulMorceaux.kt"
SONGS="techno acid_techno pop"

if [ "${1:-}" = embed ]; then
  $PY embed "$DATA" "$KT"
  echo "written $KT"
  exit 0
fi
UPDATE=0
[ "${1:-}" = --update ] && UPDATE=1

OUT="${OUT:-$ROOT/build/moteur-seul}"
JOBS="${JOBS:-$(nproc 2>/dev/null || echo 2)}"
TOOLS="$OUT/tools"
mkdir -p "$OUT"
cmake -S "$ROOT/engine/bench" -B "$TOOLS" -DCMAKE_BUILD_TYPE=Release > "$OUT/cmake.log"
cmake --build "$TOOLS" -j "$JOBS" --target ps_live >> "$OUT/cmake.log"
$PY synth "$DATA" "$OUT/songs"

# One run: commands, swaps and step at the end, level, then the CPU line's mean and max, glitches, flags.
run() {  # song pass
  local s="$1" p="$2" dir="$OUT/run$2"
  mkdir -p "$dir"
  set +e
  "$TOOLS/ps_live" --seconds 40 --csv "$dir/$s.csv" "$OUT/songs/$s.pslive" > "$dir/$s.txt"
  local code=$?
  set -e
  [ "$code" = 0 ] || [ "$code" = 4 ] || { echo "ps_live failed on $s (exit $code)"; tail -5 "$dir/$s.txt"; exit 1; }
  local last; last="$(tail -1 "$dir/$s.csv")"
  local swaps step; step="$(echo "$last" | cut -d, -f2)"; swaps="$(echo "$last" | cut -d, -f3)"
  local cpu; cpu="$(grep '^CPU ' "$dir/$s.txt")"
  local mean max glitches
  mean="$(echo "$cpu" | sed -E 's/.* mean=([0-9.]+)%.*/\1/')"
  max="$(echo "$cpu" | sed -E 's/.* max=([0-9.]+)%.*/\1/')"
  glitches="$(echo "$cpu" | sed -E 's/.* glitches=([0-9]+).*/\1/')"
  local flags; flags="$(grep -c '^FLAG ' "$dir/$s.txt" || true)"
  local nf; nf="$(awk -F, 'NR>1 && $15>0 {n++} END {print n+0}' "$dir/$s.csv")"
  echo "$s	$($PY count "$OUT/songs/$s.pslive")	$swaps	$step	$($PY level "$dir/$s.csv")	$mean	$max	$glitches	$nf	$flags"
}

fail=0
: > "$OUT/now.tsv"
printf 'song\tcommands\tswaps\tstep\tlevel_db\tcpu_mean_pct\tcpu_max_pct\tglitches\tnon_finite_s\tflags\n'
for s in $SONGS; do
  a="$(run "$s" 1)"; b="$(run "$s" 2)"
  echo "$a"
  IFS=$'\t' read -r _ c1 w1 t1 l1 _ <<< "$a"
  IFS=$'\t' read -r _ c2 w2 t2 l2 _ <<< "$b"
  if [ "$c1" != "$c2" ] || [ "$w1" != "$w2" ] || [ "$t1" != "$t2" ]; then
    echo "DIFF $s: commands $c1/$c2, swaps $w1/$w2, step $t1/$t2"; fail=1
  fi
  if ! awk -v a="$l1" -v b="$l2" 'BEGIN { d = a - b; if (d < 0) d = -d; exit !(d <= 0.1) }'; then
    echo "DIFF $s: level $l1 / $l2 dB (more than 0.1 dB)"; fail=1
  fi
  echo "$a" | cut -f1-5 >> "$OUT/now.tsv"
done
[ "$fail" = 0 ] || { echo "MOTEUR SEUL: the two runs differ"; exit 1; }

# The reference: the deterministic numbers (song, commands, swaps, step, level), then each synthetic sound's sha256.
{
  printf '# « Moteur seul » reference: scripts/bench/moteur-seul.sh --update. Numbers only, no audio.\n'
  printf '# song\tcommands\tswaps\tstep\tlevel_db\n'
  cat "$OUT/now.tsv"
  printf '# sound\tsha256 (float32 little-endian, interleaved)\n'
  $PY hashes "$DATA" | sed 's/^/sound\t/'
} > "$OUT/reference.tsv"
if [ "$UPDATE" = 1 ]; then
  cp "$OUT/reference.tsv" "$REF"
  echo "MOTEUR SEUL: reference written ($REF)"
  exit 0
fi
[ -f "$REF" ] || { echo "MOTEUR SEUL: no reference yet, run with --update"; exit 1; }
# Same commands, swaps and step; the level within 0.1 dB; the same sounds.
python3 -I - "$REF" "$OUT/reference.tsv" <<'PY'
import sys
def rows(p):
    return [l.rstrip("\n").split("\t") for l in open(p) if l.strip() and not l.startswith("#")]
ref, now = rows(sys.argv[1]), rows(sys.argv[2])
bad = []
if len(ref) != len(now): bad.append(f"{len(ref)} reference rows, {len(now)} now")
for r, n in zip(ref, now):
    if r[0] == "sound":
        if r != n: bad.append(f"sound {r[1]} differs")
    elif r[:4] != n[:4] or abs(float(r[4]) - float(n[4])) > 0.1:
        bad.append(f"{r[0]}: reference {' '.join(r[1:])}, now {' '.join(n[1:])}")
for b in bad: print("DIFF " + b)
print("MOTEUR SEUL: " + ("same as the reference" if not bad else "differs from the reference"))
sys.exit(1 if bad else 0)
PY
