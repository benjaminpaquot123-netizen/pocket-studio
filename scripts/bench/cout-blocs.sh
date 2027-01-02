#!/usr/bin/env bash
# Tour 10, T10-CPU: cost of every audio block for the nine heaviest styles, against a written
# threshold. Runs scripts/cpu-bench.sh (ps_live, the phone's own command replay) and then reads
# its cpu.json: for each style and callback size (96 and 192 frames), the worst block times the
# phone factor (--scale, 3 by default) must stay at or under THRESHOLD % of the block's real-time
# budget. Any block over 100 % is a gap heard on the phone.
#
#   scripts/bench/cout-blocs.sh [--threshold P (100)] [any scripts/cpu-bench.sh option]
#
# Report: OUT/cout-blocs.md (OUT = cpu-bench's --out, build/cout-blocs by default).
# Exit 1 when a style goes over the threshold.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
HEAVY="phonk,liquid_dnb,reggaeton,industrial_techno,drill,deep_house,jungle,grime,jump_up"
THRESHOLD=100
OUT="$ROOT/build/cout-blocs"
ARGS=()
STYLES_GIVEN=""
while [ $# -gt 0 ]; do
    case "$1" in
        --threshold) THRESHOLD="$2"; shift 2 ;;
        --out) OUT="$(mkdir -p "$2" && cd "$2" && pwd)"; shift 2 ;;
        --styles) STYLES_GIVEN=1; ARGS+=("$1" "$2"); shift 2 ;;
        *) ARGS+=("$1"); shift ;;
    esac
done
[ -n "$STYLES_GIVEN" ] || ARGS+=(--styles "$HEAVY")

"$ROOT/scripts/cpu-bench.sh" --out "$OUT" "${ARGS[@]}"

python3 -I - "$OUT/cpu.json" "$THRESHOLD" "$OUT/cout-blocs.md" <<'EOF'
import json, sys
data = json.load(open(sys.argv[1]))
limit = float(sys.argv[2])
scale = float(data["scale"])
rows, over = [], []
for style, s in sorted(data["styles"].items()):
    cells = []
    for burst in ("96", "192"):
        b = s["bursts"][burst]
        worst = b["max"] * scale
        cells.append(f"{worst:.0f} % ({b['max_at']:.1f} s)")
        if worst > limit:
            over.append(f"{style} {burst}")
    rows.append(f"| {style} | {cells[0]} | {cells[1]} |")
text = [
    "# Coût des blocs (T10-CPU)",
    "",
    f"Pire bloc × {scale:g} (téléphone) en % du budget temps réel ; seuil écrit : {limit:g} %.",
    "",
    "| style | 96 trames | 192 trames |",
    "|---|---|---|",
    *rows,
    "",
    ("Au-dessus du seuil : " + ", ".join(over)) if over else "Aucun bloc au-dessus du seuil.",
]
open(sys.argv[3], "w").write("\n".join(text) + "\n")
print("\n".join(text))
sys.exit(1 if over else 0)
EOF
