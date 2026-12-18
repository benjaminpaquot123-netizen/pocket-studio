#!/usr/bin/env python3
"""« Moteur seul » (lot moteur-seul): the three frozen command files, their sounds, the reference.

  freeze SRC_DIR DEST_DIR [SID=SOURCE ...]
                            rewrite SRC_DIR/{techno,acid_techno,pop}.pslive into DEST_DIR, each SAMPLE line naming the
                            app sound it holds (found by content): samples/flac_<sha16>_<frames>.f32 for a default
                            sound of the app (first 16 hex of its sha256), samples/kit_<voice>_<frames>.f32 for a
                            built-in kit voice (rendered as the app's sound library does). SID=flac:<sha16> or
                            SID=kit:<voice> names a sound by hand. A sound never placed is dropped. No audio in git.
  synth DATA_DIR OUT_DIR    write each sound as float32 .f32 next to a copy of the files (for ps_live)
  count FILE                the commands a file posts (C lines plus installs)
  level CSV                 the mean level over the seconds played (power mean of rms_db)
  embed DATA_DIR OUT_KT     the Kotlin file holding the three files, gzip + base64
  hashes DATA_DIR           sha256 of each sound, one line each: name<TAB>sha

The sounds are the app's own: the default sounds the build puts in the app (app/build.gradle.kts, default-sounds block;
read from the Gradle cache, or PACKS=<dir of packs-defaut>, filled by ./gradlew :app:defaultSounds), decoded as the
app does (16-bit / 32768), and the kit voices rendered by ps_render (PS_RENDER=<binary>, else built next to OUT_DIR).
On the phone, MoteurSeulSons.kt loads the same sounds from the app's assets and its own engine.
"""
import array, base64, gzip, hashlib, math, os, re, subprocess, sys

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
SONGS = ["techno", "acid_techno", "pop"]
INSTALLS = ("SAMPLE", "PAD", "AUDIOCLIP", "TRACKSAMPLE", "INSTRUMENT", "STEMS")
PLACES = ("PAD", "AUDIOCLIP", "TRACKSAMPLE")
SAMPLE_RE = re.compile(r"^SAMPLE (\d+) (\d+) (\d+) samples/(flac|kit)_([0-9a-f]{16}|\d+)_(\d+)\.f32$")
KIT_FRAMES = 72000  # SoundLibraryViewModel.KIT_FRAMES: 1.5 s at 48 kHz


def default_sounds():
    """sha256 → path ("<dir>/<file>") of each default sound, from app/build.gradle.kts."""
    text = open(os.path.join(ROOT, "app", "build.gradle.kts")).read()
    block = text.split("// default-sounds:begin", 1)[1].split("// default-sounds:end", 1)[0]
    release = re.search(r'val defaultSoundsRelease = "([^"]+)"', text).group(1)
    out = {}
    for line in block.splitlines():
        m = re.match(r"^\s*([a-z0-9_]+/[A-Za-z0-9_.-]+) ([0-9a-f]{64})\s*$", line)
        if m:
            out[m.group(2)] = m.group(1)
    return out, release


def flac_file(sha):
    """The default sound's file on this machine: PACKS dir, the build's copy, or the Gradle cache."""
    sounds, release = default_sounds()
    path = sounds[sha]
    dirs = [os.environ.get("PACKS", ""), os.path.join(ROOT, "app", "build", "generated", "default-sounds", "packs-defaut")]
    for d in dirs:
        if d and os.path.isfile(os.path.join(d, path)):
            return os.path.join(d, path)
    cache = os.path.join(os.path.expanduser(os.environ.get("GRADLE_USER_HOME", "~/.gradle")), "caches",
                         "pocket-studio-default-sounds", release, sha)
    if os.path.isfile(cache):
        return cache
    sys.exit(f"default sound {sha[:16]} not found: run ./gradlew :app:defaultSounds (or set PACKS)")


def full_sha(prefix):
    hits = [s for s in default_sounds()[0] if s.startswith(prefix)]
    if len(hits) != 1:
        sys.exit(f"default sound {prefix}: {len(hits)} matches")
    return hits[0]


def decode(path):
    """Interleaved float32 bytes, 16-bit / 32768 as AudioDecoder; with the channels and rate."""
    probe = subprocess.run(["ffprobe", "-v", "error", "-show_entries", "stream=sample_rate,channels", "-of", "csv=p=0",
                            path], capture_output=True, text=True, check=True).stdout.split()[0].split(",")
    raw = subprocess.run(["ffmpeg", "-v", "error", "-i", path, "-f", "s16le", "-"], capture_output=True, check=True).stdout
    pcm = array.array("h")
    pcm.frombytes(raw)
    if sys.byteorder != "little":
        pcm.byteswap()
    out = array.array("f", (v / 32768.0 for v in pcm))
    if sys.byteorder != "little":
        out.byteswap()
    return out.tobytes(), int(probe[1]), int(probe[0])


TOOLS = [os.path.join(ROOT, "build", "moteur-seul", "tools")]  # synth: OUT_DIR/../tools, where moteur-seul.sh builds


def ps_render():
    tool = os.environ.get("PS_RENDER")
    if tool:
        return tool
    tools = TOOLS[0]
    if not os.path.isfile(os.path.join(tools, "CMakeCache.txt")):
        subprocess.run(["cmake", "-S", os.path.join(ROOT, "engine", "bench"), "-B", tools, "-DCMAKE_BUILD_TYPE=Release"],
                       check=True, stdout=subprocess.DEVNULL)
    subprocess.run(["cmake", "--build", tools, "-j", str(os.cpu_count() or 2), "--target", "ps_render"], check=True,
                   stdout=subprocess.DEVNULL)
    return os.path.join(tools, "ps_render")


def kit(voice, work):
    """Stereo 48 kHz float32 bytes of kit voice [voice], 1.5 s: the same commands as the app's sound library."""
    os.makedirs(work, exist_ok=True)
    doc = os.path.join(work, f"kit_{voice}.pscmd")
    out = os.path.join(work, f"kit_{voice}.raw")
    if not os.path.exists(out):
        open(doc, "w").write(f"PSCMD 1\nRATE 48000\nC 100 3.0 0 0\nC 6 120.0 0 0\nC 9 0.0 16 0\nC 10 1.0 {voice} 65536\n"
                             f"AT -1\nFADE 0\nOPTIONS 0 0\nFORMAT 48000 32\nRENDER float {KIT_FRAMES} 0\n")
        subprocess.run([ps_render(), doc, out], check=True, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    return open(out, "rb").read()


def fit(data, frames, channels):
    """The first [frames] frames, zeros after the end (as MoteurSeulSons.ajuste)."""
    n = frames * channels * 4
    return data[:n] + b"\0" * max(0, n - len(data))


def sound(kind, key, frames, channels, work):
    if kind == "flac":
        data, ch, _ = decode(flac_file(full_sha(key)))
        if ch != channels:
            sys.exit(f"flac {key}: {ch} channels, {channels} in the song")
        return fit(data, frames, channels)
    return fit(kit(int(key), work), frames, channels)


def freeze(src, dest, overrides):
    hand = dict(o.split("=", 1) for o in overrides)
    flacs, kits = {}, {}
    for sha in default_sounds()[0]:
        data, ch, rate = decode(flac_file(sha))
        flacs[sha[:16]] = (data, ch, rate)
    work = os.path.join(dest, ".kit")
    for song in SONGS:
        text = open(os.path.join(src, song + ".pslive")).read().splitlines()
        placed = {t.split()[2] for t in text if t.split(" ", 1)[0] in PLACES}
        lines = []
        for t in text:
            if t.startswith("#"):
                continue
            if t.startswith("SAMPLE "):
                _, sid, ch, rate, path = t.split()
                if sid not in placed:
                    print(f"{song}: sound {sid} never placed, dropped")
                    continue
                a = open(os.path.join(src, path), "rb").read()
                frames = len(a) // 4 // int(ch)
                if sid in hand:
                    kind, key = hand[sid].split(":")
                else:
                    hits = [("flac", k) for k, (d, c, r) in flacs.items() if c == int(ch) and r == int(rate) and d.startswith(a)]
                    if int(ch) == 2 and int(rate) == 48000:
                        for v in range(16):
                            if v not in kits:
                                try:
                                    kits[v] = kit(v, work)
                                except subprocess.CalledProcessError:
                                    kits[v] = b""
                            if kits[v] and kits[v].startswith(a):
                                hits.append(("kit", str(v)))
                    if not hits:
                        sys.exit(f"{song}: sound {sid} matches no app sound (name it: {sid}=flac:<sha16> or {sid}=kit:<voice>)")
                    kind, key = hits[0]
                t = f"SAMPLE {sid} {ch} {rate} samples/{kind}_{key}_{frames}.f32"
            lines.append(t)
        open(os.path.join(dest, song + ".pslive"), "w").write("\n".join(lines) + "\n")
    for f in os.listdir(work) if os.path.isdir(work) else []:
        os.remove(os.path.join(work, f))
    if os.path.isdir(work):
        os.rmdir(work)


def sounds(data):
    for song in SONGS:
        for text in open(os.path.join(data, song + ".pslive")).read().splitlines():
            m = SAMPLE_RE.match(text)
            if m:
                yield f"{m.group(4)}_{m.group(5)}_{m.group(6)}", m.group(4), m.group(5), int(m.group(6)), int(m.group(2))


def write_synth(data, out):
    os.makedirs(os.path.join(out, "samples"), exist_ok=True)
    for song in SONGS:
        open(os.path.join(out, song + ".pslive"), "w").write(open(os.path.join(data, song + ".pslive")).read())
    for name, kind, key, frames, ch in sounds(data):
        path = os.path.join(out, "samples", name + ".f32")
        if not os.path.exists(path):
            open(path, "wb").write(sound(kind, key, frames, ch, os.path.join(out, "kit")))


def count(path):
    return sum(1 for t in open(path) if t.split(" ", 1)[0] in ("C",) + INSTALLS)


def level(csv):
    rows = open(csv).read().splitlines()
    col = rows[0].split(",").index("rms_db")
    vals = [float(r.split(",")[col]) for r in rows[1:] if r]
    p = sum(10 ** (v / 10) for v in vals if math.isfinite(v)) / max(1, len(vals))
    return 10 * math.log10(p) if p > 0 else -200.0


def embed(data, out):
    parts = []
    for song in SONGS:
        raw = open(os.path.join(data, song + ".pslive"), "rb").read()
        b64 = base64.b64encode(gzip.compress(raw, mtime=0)).decode()
        chunks = [b64[i:i + 60000] for i in range(0, len(b64), 60000)]
        body = ",\n".join(f'        "{c}"' for c in chunks)
        parts.append(f'    /** {song}.pslive, gzip + base64. */\n    private fun {song.replace("_", "")}() = listOf(\n{body},\n    )')
    kt = (
        "// GENERATED by scripts/bench/moteur-seul.sh embed: do not edit (MoteurSeulMorceauxTest checks it matches).\n"
        "package com.pocketstudio.bentest\n\n"
        "/** The three frozen songs of « Moteur seul » (engine/bench/data/moteur-seul), carried in the code. */\n"
        "internal object MoteurSeulMorceaux {\n"
        '    val NOMS = listOf("techno", "acid_techno", "pop")\n\n'
        "    /** Each song's command file, gzip + base64 in pieces under the class file's string limit. */\n"
        '    fun gz64(nom: String): String = when (nom) {\n'
        + "".join(f'        "{s}" -> {s.replace("_", "")}().joinToString("")\n' for s in SONGS)
        + '        else -> error("unknown song $nom")\n    }\n\n'
        + "\n\n".join(parts)
        + "\n}\n"
    )
    open(out, "w").write(kt)


def hashes(data):
    """The sha of each sound, from the files synth wrote (OUT/songs/samples) when there, else made here."""
    seen = set()
    out = os.environ.get("SOUNDS", os.path.join(ROOT, "build", "moteur-seul", "songs", "samples"))
    for name, kind, key, frames, ch in sounds(data):
        if name in seen:
            continue
        seen.add(name)
        f = os.path.join(out, name + ".f32") if out else ""
        b = open(f, "rb").read() if f and os.path.isfile(f) else sound(kind, key, frames, ch, os.path.join(ROOT, "build", "moteur-seul", "kit"))
        print(f"{name}\t{hashlib.sha256(b).hexdigest()}")


if __name__ == "__main__":
    cmd, *args = sys.argv[1:]
    if cmd == "freeze": freeze(args[0], args[1], args[2:])
    elif cmd == "synth":
        TOOLS[0] = os.path.join(os.path.dirname(os.path.abspath(args[1])), "tools")
        write_synth(args[0], args[1])
    elif cmd == "count": print(count(args[0]))
    elif cmd == "level": print(f"{level(args[0]):.2f}")
    elif cmd == "embed": embed(args[0], args[1])
    elif cmd == "hashes": hashes(args[0])
    else: sys.exit(f"unknown command {cmd}")
