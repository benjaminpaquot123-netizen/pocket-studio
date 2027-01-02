#!/usr/bin/env bash
# Lot KICK-2: renders every kick the app can play DRY (no effect, filter, automation or master)
# through the engine's own voices, measures each one and gives a verdict (scripts/bench/kick_dry.py).
#
#   scripts/bench/kick-dry.sh --out <dir> [--packs <dir of default packs>]
#
# Kicks: the studio kick of each style, its 808 and its rumble (scripts/bench/kick-inventory.jsh,
# deduplicated), the kit kicks used as layers (kit voices 0 and 1), and every kick or 808 file of the
# default packs (default: app/build/generated/default-sounds/packs-defaut). Output stays in <dir>:
# results.json / results.tsv, wav/<id>.wav, mp3/<id>.mp3. Nothing is written in the repository.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
OUT=""
PACKS="$ROOT/app/build/generated/default-sounds/packs-defaut"
while [ $# -gt 0 ]; do
    case "$1" in
        --out) OUT="$(mkdir -p "$2" && cd "$2" && pwd)"; shift 2 ;;
        --packs) PACKS="$(cd "$2" && pwd)"; shift 2 ;;
        *) echo "unknown option $1" >&2; exit 1 ;;
    esac
done
[ -n "$OUT" ] || { echo "usage: kick-dry.sh --out <dir> [--packs <dir>]" >&2; exit 1; }
E="$ROOT/engine"
TOOLS="$OUT/tools"

echo "== Building the engine core and kick_dry_meter"
cmake -S "$E/bench" -B "$TOOLS" -DCMAKE_BUILD_TYPE=Release > "$OUT/cmake.log"
flock /tmp/gradle.lock cmake --build "$TOOLS" -j 2 --target ps_core >> "$OUT/cmake.log"
LIB="$(find "$TOOLS" -name libps_core.a | head -1)"
g++ -O2 -std=gnu++20 -Wall -Wextra -Werror -include "$E/third_party/daisysp_rand_override.h" \
    -I"$E/src/main/cpp/core" -isystem "$E/third_party/DaisySP/Source" -isystem "$E/third_party/DaisySP/Source/Utility" \
    -isystem "$E/third_party/libsamplerate/include" -isystem "$E/third_party/hiir" \
    "$E/host-tests/kick_dry_meter.cpp" "$LIB" -lpthread -o "$TOOLS/kick_dry_meter"

echo "== Inventory (project-model)"
if [ ! -f "$ROOT/project-model/build/libs/project-model.jar" ]; then
    (cd "$ROOT" && flock /tmp/gradle.lock ./gradlew --max-workers=1 -q :project-model:jar)
fi
CP="$ROOT/project-model/build/libs/project-model.jar"
for dep in kotlin-stdlib-2 kotlinx-serialization-core-jvm-1 kotlinx-serialization-json-jvm-1; do
    jar="$(find "$HOME/.gradle/caches/modules-2" -name "$dep*.jar" ! -name '*sources*' | sort | tail -1)"
    CP="$CP:$jar"
done
jshell --class-path "$CP" "$ROOT/scripts/bench/kick-inventory.jsh" 2>/dev/null | grep -P '\t' > "$OUT/inventory.tsv"

echo "== Kick list"
python3 -I - "$OUT/inventory.tsv" "$PACKS" "$OUT/spec.tsv" <<'PY'
import os, sys
inv, packs, spec = sys.argv[1:]
ROLE = {"kick": "Kick studio", "808": "808", "rumble": "Grondement"}
groups = {}
order = []
tempo = {}
for line in open(inv, encoding="utf-8"):
    c = line.rstrip("\n").split("\t")
    style, bpm, role = c[0], float(c[1]), c[2]
    tempo[style] = bpm
    if role == "pack":
        continue
    key = (role, c[3], c[4] if len(c) > 4 else "")
    if key not in groups:
        groups[key] = []
        order.append(key)
    groups[key].append((style, bpm))
rows = []
for n, key in enumerate(order):
    role, kind, params = key
    styles = groups[key]
    label = f"{ROLE[role]} ({', '.join(s for s, _ in styles)})"
    rows.append((f"{role}_{n:02d}", label, max(b for _, b in styles), "synth", [kind] + params.split()))
# Kit kicks used as kick layers (format v2 "kit:0", "kit:1"): the kit's own voices, kind KIT.
rows.append(("kit_v0", "Kick de la boîte à rythmes (couche, voix 0)", 174.0, "synth", ["0", "v=0"]))
rows.append(("kit_v1", "Kick dur de la boîte à rythmes (couche, voix 1)", 174.0, "synth", ["0", "v=1"]))
# Every kick or 808 file of the default packs (the Library's « Grosses caisses » and the 808s).
for d in sorted(os.listdir(packs)):
    folder = os.path.join(packs, d)
    if not os.path.isdir(folder):
        continue
    for f in sorted(os.listdir(folder)):
        low = f.lower()
        if not low.endswith((".flac", ".wav")) or low.startswith("vocal"):
            continue
        if not (low.startswith("kick") or "808" in low):
            continue
        what = "808" if "808" in low else "Kick"
        rows.append((f"pack_{d}_{os.path.splitext(f)[0]}", f"{what} du pack {d} ({os.path.splitext(f)[0]})", tempo.get(d, 140.0), "sample", [os.path.join(folder, f)]))
with open(spec, "w", encoding="utf-8") as out:
    for r in rows:
        out.write("\t".join([r[0], r[1], str(r[2]), r[3]] + r[4]) + "\n")
print(len(rows), "kicks")
PY

echo "== Rendering and measuring"
python3 -I "$ROOT/scripts/bench/kick_dry.py" "$TOOLS/kick_dry_meter" "$OUT/spec.tsv" "$OUT"

echo "== MP3s"
mkdir -p "$OUT/mp3"
for w in "$OUT"/wav/*.wav; do
    ffmpeg -v error -y -i "$w" -codec:a libmp3lame -b:a 160k "$OUT/mp3/$(basename "${w%.wav}").mp3"
done
echo "done: $OUT/results.tsv"
