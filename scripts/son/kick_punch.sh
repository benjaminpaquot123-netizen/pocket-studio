#!/usr/bin/env bash
# « Le kick, il tape pas du tout » (Benjamin, 2026-12-02, lot KICK-PUNCH): how much one kick hit lifts the mix
# (ps_measure --punch's « rise »), replayed in one command, for the 37 styles and for a project started from
# scratch like the Retro techno a Pro seat composed (tour 12), with one variant per suspected cause.
# Report: docs/son/KICK-PUNCH-2026-12-02.md.
#
#   scripts/son/kick_punch.sh [--out DIR] [--styles a,b] [--no-record] [--skip-styles] [--skip-project]
#   scripts/son/kick_punch.sh --selftest [--out DIR]       the measure checked on a made signal, nothing else
#   scripts/son/kick_punch.sh --table JSON_DIR OUT.tsv     the per-style table from ps_measure --punch JSON
#   scripts/son/kick_punch.sh --variants DIR               the project's variants only (project.json each)
#
# Default run (about 1 h 30 on 4 cores): 1. --selftest (fails the run when the measure is off); 2. the 37 styles
# by scripts/song-bench.sh (its kick pass: kick alone, drums alone, song before the master, song; --no-tracks
# --no-bass) into OUT/bench, and the table OUT/styles.tsv; 3. the project's variants (OUT/projects) exported by
# the app's real code (scripts/real-projects.sh --dir), each measured the same way (OUT/project/<variant>.json),
# summed up in OUT/project.tsv.
# Environment: TOOLS (ps_render and ps_measure already built), JOBS, GRADLE_ARGS. Audio stays in OUT: never commit it.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
OUT="$ROOT/build/kick-punch"
MODE=all
STYLES=""
NORECORD=""
SKIP_STYLES=0
SKIP_PROJECT=0
WEAK_DB=3
while [ $# -gt 0 ]; do
    case "$1" in
        --out) OUT="$(mkdir -p "$2" && cd "$2" && pwd)"; shift 2 ;;
        --styles) STYLES="$2"; shift 2 ;;
        --no-record) NORECORD="--no-record"; shift ;;
        --skip-styles) SKIP_STYLES=1; shift ;;
        --skip-project) SKIP_PROJECT=1; shift ;;
        --selftest) MODE=selftest; shift ;;
        --table) MODE=table; TABLE_IN="$2"; TABLE_OUT="$3"; shift 3 ;;
        --variants) MODE=variants; VAR_DIR="$(mkdir -p "$2" && cd "$2" && pwd)"; shift 2 ;;
        *) echo "unknown option $1" >&2; exit 1 ;;
    esac
done

tools() {
    if [ -n "${TOOLS:-}" ] && [ -x "$TOOLS/ps_render" ] && [ -x "$TOOLS/ps_measure" ]; then return; fi
    TOOLS="$OUT/tools"
    mkdir -p "$TOOLS"
    cmake -S "$ROOT/engine/bench" -B "$TOOLS" -DCMAKE_BUILD_TYPE=Release ${CMAKE_EXTRA_ARGS:-} > "$OUT/cmake.log"
    cmake --build "$TOOLS" -j "$(nproc 2>/dev/null || echo 2)" --target ps_render ps_measure >> "$OUT/cmake.log"
}

# 1. The measure checked before it measures: a background of noise at RMS b, a burst of noise at RMS c from 10 ms
# before each hit to 50 ms after it (it replaces the background), a hit every 500 ms; the kick alone is a click at
# each hit. ps_measure --punch must give 20·log10(c/b) back, within 0.3 dB.
selftest() {
    tools
    local d="$OUT/selftest"
    mkdir -p "$d"
    python3 - "$d" "$TOOLS/ps_measure" <<'PY'
import json, os, struct, subprocess, sys
import numpy as np
d, measure = sys.argv[1], sys.argv[2]
RATE, N, EVERY = 48000, 48000 * 20, 24000
def write(path, x):
    x = np.ascontiguousarray(np.stack([x, x], axis=1).astype("<f4"))
    data = x.tobytes()
    with open(path, "wb") as f:
        f.write(b"RIFF" + struct.pack("<I", 36 + len(data)) + b"WAVE")
        f.write(b"fmt " + struct.pack("<IHHIIHH", 16, 3, 2, RATE, RATE * 8, 8, 32))
        f.write(b"data" + struct.pack("<I", len(data)) + data)
hits = list(range(EVERY, N - EVERY, EVERY))
kick = np.zeros(N)
for h in hits:
    kick[h:h + 480] = 0.8
write(os.path.join(d, "kick.wav"), kick)
with open(os.path.join(d, "test.pscmd"), "w") as f:
    f.write(f"SONG frames={N}\nSECTION 0 0 Test\n")
rng = np.random.default_rng(7)
ok = True
for want in (0.0, 3.0, 6.0, 12.0):
    b = 0.02
    c = b * 10 ** (want / 20)
    x = rng.standard_normal(N) * b
    for h in hits:
        x[h - 480:h + 2400] = rng.standard_normal(2880) * c
    write(os.path.join(d, "mix.wav"), x)
    m = os.path.join(d, "mix.wav")
    out = subprocess.run([measure, "--punch", os.path.join(d, "kick.wav"), m, m, m, os.path.join(d, "test.pscmd")],
                         check=True, capture_output=True, text=True).stdout
    p = json.loads(out)["parts"][0]
    good = p["hits"] == len(hits) and abs(p["rise"] - want) < 0.3
    ok &= good
    print(f"selftest ratio expected={want:.2f} measured={p['rise']:.2f} hits={p['hits']}/{len(hits)}")
for name in ("kick.wav", "mix.wav"):
    os.remove(os.path.join(d, name))
print("SELFTEST OK" if ok else "SELFTEST FAILED")
sys.exit(0 if ok else 1)
PY
}

# 2. The table: per style, its main part (the loudest part, by mix_lufs, where the kick plays), sorted from the
# weakest lift; a lift under WEAK_DB is « faible ».
table() {
    python3 - "$1" "$2" "$WEAK_DB" <<'PY'
import json, os, sys
src, dst, weak = sys.argv[1], sys.argv[2], float(sys.argv[3])
rows = []
for name in sorted(os.listdir(src)):
    if not name.endswith(".json"):
        continue
    parts = [p for p in json.load(open(os.path.join(src, name), encoding="utf-8"))["parts"]
             if p.get("hits") and p.get("rise") is not None and p.get("mix_lufs") is not None]
    if not parts:
        continue
    m = max(parts, key=lambda p: p["mix_lufs"])
    rows.append((name[:-5], m))
rows.sort(key=lambda r: r[1]["rise"])
f2 = lambda v: "" if v is None else f"{v:.2f}"
with open(dst, "w", encoding="utf-8") as f:
    f.write("rang\tstyle\tpartie\tleve_db\tleve_batterie_db\tleve_avant_master_db\tbande_40_120_db\tmix_lufs\tcoups\tverdict\n")
    for i, (s, p) in enumerate(rows, 1):
        f.write("\t".join([str(i), s, p["label"], f2(p["rise"]), f2(p.get("rise_drums")), f2(p.get("rise_pre")),
                           f2(p.get("band_rise")), f2(p["mix_lufs"]), str(p["hits"]),
                           "faible" if p["rise"] < weak else "ok"]) + "\n")
n = sum(1 for _, p in rows if p["rise"] < weak)
print(f"{n} styles sur {len(rows)} où le kick ne dépasse pas ({weak:g} dB)")
for s, p in rows[:5]:
    print(f"  {s}: {p['rise']:.2f} dB ({p['label']})")
PY
}

# 3. The project: a blank project (Project(name=""), as « Partir de zéro » makes it) named Retro techno at 128 BPM,
# the three tracks added as the app adds them (NewTracks.add, no style), filled with 4 scenes like the tour 12
# Retro techno (drums, acid, synth lead, chords, bass, arp), Club output; then one variant per suspected cause.
variants() {
    local dir="$1" work="$1/.work"
    mkdir -p "$work"
    local jar="$ROOT/project-model/build/libs/project-model.jar"
    [ -f "$jar" ] || (cd "$ROOT" && ./gradlew ${GRADLE_ARGS:---max-workers=1} -q :project-model:jar)
    local cache="$HOME/.gradle/caches/modules-2/files-2.1" cp="$jar"
    for lib in "org.jetbrains.kotlin/kotlin-stdlib/2.*/*/kotlin-stdlib-2.*[0-9].jar" \
               "org.jetbrains.kotlinx/kotlinx-serialization-core-jvm/*/*/kotlinx-serialization-core-jvm-*[0-9].jar" \
               "org.jetbrains.kotlinx/kotlinx-serialization-json-jvm/*/*/kotlinx-serialization-json-jvm-*[0-9].jar"; do
        # shellcheck disable=SC2086
        cp="$cp:$(ls $cache/$lib 2>/dev/null | sort -V | tail -1)"
    done
    cat > "$work/KickPunchProject.java" <<'JAVA'
import com.pocketstudio.model.*;
import java.nio.file.*;
// new IN OUT: a blank project with the Chords, Bass and Arp tracks added as the app does; check FILE...: decodes.
public class KickPunchProject {
    public static void main(String[] a) throws Exception {
        if (a[0].equals("new")) {
            Project p = ProjectJson.INSTANCE.decode(Files.readString(Path.of(a[1])));
            for (String k : new String[]{"Chords", "Bass", "Arp"}) p = NewTracks.INSTANCE.add(p, TrackKind.valueOf(k), null, false);
            p = ProjectKt.asNewProject(p);
            Files.writeString(Path.of(a[2]), ProjectJson.INSTANCE.encode(p));
        } else {
            for (int i = 1; i < a.length; i++) {
                Project p = ProjectJson.INSTANCE.decode(Files.readString(Path.of(a[i])));
                System.out.println(a[i] + ": " + p.getScenes().size() + " scenes, song " + p.getSong().size() + ", target " + p.getMixer().getTarget()
                    + ", key " + p.getMixer().getSidechainKey() + ", kick volume " + p.getMixer().getChannels().get(16).getVolume());
            }
        }
    }
}
JAVA
    javac -cp "$cp" -d "$work" "$work/KickPunchProject.java"
    printf '{"name":"Retro techno","tempoBpm":128.0}' > "$work/blank.json"
    java -cp "$cp:$work" KickPunchProject new "$work/blank.json" "$work/tracks.json"
    python3 - "$work/tracks.json" "$dir" <<'PY'
import copy, json, os, sys
src, out = sys.argv[1], sys.argv[2]
p = json.load(open(src, encoding="utf-8"))
T = 24  # ticks a step
def hits(steps, vel=1.0):
    return {str(s): {"velocity": vel, "repeats": 1, "pan": 0.0, "pitch": 0} for s in steps}
def drums(on, solo=None):
    d = copy.deepcopy(p["drums"])
    d["steps"] = 16
    for lane in d["lanes"]:
        lane["hits"] = {}
    if on and solo == "kick":
        d["lanes"][0]["hits"] = hits([0, 4, 8, 12])
    elif on and solo == "marker":  # a short closed hat on Kick 1's steps: hits the detector always finds
        d["lanes"][5]["hits"] = hits([0, 4, 8, 12])
    elif on:  # Kick 1 5 9 13, Kick 2 on 7, Clap 5 13, closed hat every step, open hat 3 7 11 15 (tour 12's pattern)
        d["lanes"][0]["hits"] = hits([0, 4, 8, 12]); d["lanes"][1]["hits"] = hits([6])
        d["lanes"][4]["hits"] = hits([4, 12]); d["lanes"][5]["hits"] = hits(range(16), 0.8)
        d["lanes"][6]["hits"] = hits([2, 6, 10, 14])
    return d
ACID = [(0,0,1,0),(0,0,0,0),(12,0,0,1),(0,0,0,0),(3,0,1,0),(0,0,0,0),(7,0,0,0),(5,0,0,1),
        (0,0,1,0),(0,0,0,0),(10,0,0,0),(0,0,0,0),(3,1,1,1),(0,0,0,0),(7,0,0,0),(0,0,0,0)]
def acid(on):
    a = copy.deepcopy(p["acid"])
    st = [{"note": n, "octave": o, "accent": bool(ac), "slide": bool(sl), "gate": bool(on and (i % 2 == 0 or ac))}
          for i, (n, o, ac, sl) in enumerate(ACID)]
    a["steps"] = st + a["steps"][16:]
    a["length"] = 16
    return a
def clip(notes, steps=32):
    return {"steps": steps, "notes": [{"start": s * T, "length": l * T, "pitch": pt, "velocity": 0.85} for s, l, pt in notes]}
LEAD = [(0, 2, 72), (4, 2, 75), (8, 2, 79), (12, 4, 77), (16, 2, 72), (20, 2, 75), (24, 4, 70)]
CHORDS = [(0, 32, n) for n in (60, 64, 67)]   # C E G
BASS = [(s, 2, 36) for s in range(2, 32, 4)]   # C on the offbeats
ARP = [(0, 32, n) for n in (63, 67, 70)]      # Eb G Bb
ids = {t["name"]: t["id"] for t in p["tracks"]}
PLAN = {"A": ("drums", "acid", "bass"), "B": ("drums", "acid", "lead", "chords", "bass", "arp"),
        "C": ("drums", "lead", "chords", "arp"), "D": ("chords", "arp")}
def build(no_low=False, solo=None):
    q = copy.deepcopy(p)
    scenes = []
    for name, parts in PLAN.items():
        if solo:  # the same song with Kick 1 alone, or its markers alone (the pad's strip is off in this project)
            parts = ("drums",) if "drums" in parts else ()
        tn = {str(ids["Accords"]): clip(CHORDS if "chords" in parts else []),
              str(ids["Basse"]): clip(BASS if "bass" in parts and not no_low else []),
              str(ids["Arpège"]): clip(ARP if "arp" in parts else [])}
        scenes.append({"name": name, "drums": drums("drums" in parts, solo), "acid": acid("acid" in parts and not no_low),
                       "synthNotes": clip(LEAD if "lead" in parts else []), "trackNotes": tn})
    q["scenes"] = scenes
    q["scene"] = 0
    q["drums"], q["acid"], q["synthNotes"] = scenes[0]["drums"], scenes[0]["acid"], scenes[0]["synthNotes"]
    for t in q["tracks"]:
        t["notes"] = scenes[0]["trackNotes"][str(t["id"])]
    order = [(0, 8), (1, 8), (3, 4), (2, 4), (1, 8), (3, 4), (2, 4), (1, 8), (0, 1)]
    q["song"] = [{"scene": s, "repeats": r, "muted": []} for s, r in order]
    q["mixer"]["target"] = "CLUB"
    return q
V = {"base": build(), "sans-basse-acide": build(no_low=True)}
V["sans-club"] = build(); V["sans-club"]["mixer"].pop("target")
V["kick-plus-fort"] = build(); V["kick-plus-fort"]["mixer"]["channels"][16]["volume"] = 1.0
# Lot KICK-CORRIGE (K3): the same song without the sidechain a new project now starts with.
V["sans-place-au-kick"] = build(); V["sans-place-au-kick"]["mixer"].pop("sidechainKey", None); V["sans-place-au-kick"]["mixer"].pop("musicBus", None)
V["place-au-kick"] = build()
V["place-au-kick"]["mixer"]["sidechainKey"] = 16
V["place-au-kick"]["mixer"]["musicBus"] = {"members": [1, 2, 5, 6, 7], "depth": 0.3, "lowDepth": 0.6, "release": 0.35, "returns": True}
# The retro_techno style's own kick on Kick 1 (StudioDrums.FREE_KICKS: free recorded kick 1, gain 0.944, its own pitch).
STYLE_KICK = {"0": {"kind": 5, "params": {"10": 1.0, "11": 0.0, "12": 0.944}}}
V["kick-du-style"] = build(); V["kick-du-style"]["padVoices"] = copy.deepcopy(STYLE_KICK)
V["reperes"] = build(solo="marker")
V["kick-seul"] = build(solo="kick")
V["kick-seul-sans-club"] = build(solo="kick"); V["kick-seul-sans-club"]["mixer"].pop("target")
V["kick-seul-style"] = build(solo="kick"); V["kick-seul-style"]["padVoices"] = copy.deepcopy(STYLE_KICK)
for name, q in V.items():
    os.makedirs(os.path.join(out, name, "samples"), exist_ok=True)
    json.dump(q, open(os.path.join(out, name, "project.json"), "w", encoding="utf-8"))
print("kit of the blank project's drums:", p["drums"].get("kit"), "| lane 0:", p["drums"]["lanes"][0].get("name"))
PY
    java -cp "$cp:$work" KickPunchProject check "$dir"/*/project.json
    rm -rf "$work"
}

# The project's variants exported by the app (RealProjectsTest), then the kick pass of song-bench on each.
# The song's variants (one cause taken away each) and the kick played alone (its own lift over its tail).
FULL="base sans-basse-acide sans-club kick-plus-fort place-au-kick sans-place-au-kick kick-du-style"
ALONE="kick-seul kick-seul-sans-club kick-seul-style"
project() {
    tools
    local vd="$OUT/projects"
    rm -rf "$vd"
    variants "$vd"
    TOOLS_RP="$OUT/rp-tools"
    if [ ! -x "$TOOLS_RP/ps_live" ]; then
        mkdir -p "$TOOLS_RP"
        cmake -S "$ROOT/engine/bench" -B "$TOOLS_RP" -DCMAKE_BUILD_TYPE=Release ${CMAKE_EXTRA_ARGS:-} > "$OUT/cmake-rp.log"
        cmake --build "$TOOLS_RP" -j "$(nproc 2>/dev/null || echo 2)" --target ps_render ps_live >> "$OUT/cmake-rp.log"
    fi
    TOOLS="$TOOLS_RP" "$ROOT/scripts/real-projects.sh" --dir "$vd" --out "$OUT/rp" > "$OUT/rp.log" 2>&1 \
        || echo "real-projects.sh ended in error (see $OUT/rp.log: the variants silent in their Break fail its export check); the commands it wrote are still measured"
    mkdir -p "$OUT/project" "$OUT/wav"
    # The hits: the markers' render (Kick 1's own attack is too slow for the detector, see the report), same steps.
    [ -f "$OUT/rp/run/reperes.pscmd" ] || { echo "FAILED: no export for reperes" >&2; exit 1; }
    "$TOOLS/ps_render" --no-limiter "$OUT/rp/run/reperes.pscmd" "$OUT/wav/reperes.wav" > /dev/null
    for v in $FULL $ALONE; do
        local cmd="$OUT/rp/run/$v.pscmd" w="$OUT/wav/$v"
        [ -f "$cmd" ] || { echo "FAILED: no export for $v" >&2; exit 1; }
        "$TOOLS/ps_render" --solo 0 "$cmd" "$w.drums.wav" > /dev/null
        "$TOOLS/ps_render" --no-limiter "$cmd" "$w.pre.wav" > /dev/null
        "$TOOLS/ps_render" --report "$OUT/project/$v.render.json" "$cmd" "$w.wav" > /dev/null
        "$TOOLS/ps_measure" --punch "$OUT/wav/reperes.wav" "$w.drums.wav" "$w.pre.wav" "$w.wav" "$cmd" > "$OUT/project/$v.json"
        "$TOOLS/ps_measure" "$w.wav" "$cmd" > "$OUT/project/$v.song.json"
        rm -f "$w.drums.wav" "$w.pre.wav" "$w.wav"
    done
    rm -f "$OUT/wav/reperes.wav"
    python3 - "$OUT/project" "$FULL $ALONE" > "$OUT/project.tsv" <<'PY'
import json, os, sys
d = sys.argv[1]
f2 = lambda v: "" if v is None else f"{v:.2f}"
print("variante\tpartie\tcoups\tleve_db\tleve_batterie_db\tleve_avant_master_db\tbande_40_120_db\tkick_lufs\tmix_lufs")
for v in sys.argv[2].split():
    for p in json.load(open(os.path.join(d, v + ".json")))["parts"]:
        print("\t".join([v, p["label"], str(p["hits"]), f2(p["rise"]), f2(p["rise_drums"]), f2(p["rise_pre"]),
                         f2(p["band_rise"]), f2(p["kick_lufs"]), f2(p["mix_lufs"])]))
PY
    cat "$OUT/project.tsv"
}

case "$MODE" in
    selftest) mkdir -p "$OUT"; selftest ;;
    table) table "$TABLE_IN" "$TABLE_OUT" ;;
    variants) variants "$VAR_DIR" ;;
    all)
        mkdir -p "$OUT"
        selftest
        if [ "$SKIP_STYLES" = 0 ]; then
            "$ROOT/scripts/song-bench.sh" --out "$OUT/bench" --no-tracks --no-bass $NORECORD ${STYLES:+--styles "$STYLES"} > "$OUT/bench.log" 2>&1 \
                || { echo "song-bench.sh failed (see $OUT/bench.log)" >&2; exit 1; }
            table "$OUT/bench/json-kick" "$OUT/styles.tsv"
        fi
        [ "$SKIP_PROJECT" = 1 ] || project
        ;;
esac
