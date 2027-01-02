#!/usr/bin/env bash
# Lot MOTEUR-CHARGE-2: the worst audio block of each style, in counted work (ps_live_counted:
# one tick per basic block of the engine, libm calls at a fixed weight, the clock replaced by
# the tick count), so the same commit gives the same number on any machine. The phone's scale is
# the counted per cent times SCALE (4.16: acid v30, 71-77 % on Benjamin's phone in shared mode,
# 192-frame callbacks). A block over 100 % on that scale is a gap heard on the phone.
#
#   scripts/bench/charge-comptee.sh --cmds DIR [--threshold P (70)] [--seconds S (60)]
#                                   [--build DIR] style...
#
# DIR holds the .pslive files scripts/live-bench.sh records (OUT/cmds). Exit 1 when a style's
# worst block goes over P % on the phone's scale.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
THRESHOLD=70
SECONDS_LIVE=60
SCALE=4.16
CMDS=""
BUILD="$ROOT/build/charge-comptee"
STYLES=()
while [ $# -gt 0 ]; do
    case "$1" in
        --cmds) CMDS="$2"; shift 2 ;;
        --threshold) THRESHOLD="$2"; shift 2 ;;
        --seconds) SECONDS_LIVE="$2"; shift 2 ;;
        --build) BUILD="$2"; shift 2 ;;
        *) STYLES+=("$1"); shift ;;
    esac
done
[ -n "$CMDS" ] && [ "${#STYLES[@]}" -gt 0 ] || { echo "usage: $0 --cmds DIR [--threshold P] style..." >&2; exit 2; }

if [ ! -f "$BUILD/CMakeCache.txt" ]; then
    cmake -S "$ROOT/engine/bench" -B "$BUILD" -DCMAKE_BUILD_TYPE=Release > /dev/null
fi
cmake --build "$BUILD" --target ps_live_counted -j "$(nproc)" > /dev/null
BIN="$BUILD/ps_live_counted"

over=0
printf '| style | pire bloc (compté) | téléphone | à |\n|---|---|---|---|\n'
for s in "${STYLES[@]}"; do
    line="$("$BIN" "$CMDS/$s.pslive" --seconds "$SECONDS_LIVE" --burst 192 --quiet 2>&1 | grep "CPU burst" || true)"
    max="$(sed -n 's/.*max=\([0-9.]*\)%.*/\1/p' <<< "$line")"
    at="$(sed -n 's/.*max_at=\([0-9.]*\)s.*/\1/p' <<< "$line")"
    [ -n "$max" ] || { echo "no CPU line for $s: $line" >&2; exit 2; }
    phone="$(python3 -c "print(f'{$max * $SCALE:.0f}')")"
    flag=""
    if python3 -c "import sys; sys.exit(0 if $max * $SCALE > $THRESHOLD else 1)"; then flag=" ✗"; over=1; fi
    printf '| %s | %s %% | %s %%%s | %s s |\n' "$s" "$max" "$phone" "$flag" "$at"
done
echo
if [ "$over" = 1 ]; then echo "Au-dessus de $THRESHOLD % (téléphone)."; exit 1; fi
echo "Aucun bloc au-dessus de $THRESHOLD % (téléphone)."
