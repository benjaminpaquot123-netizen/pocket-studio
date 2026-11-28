"""Build bass-family WAV assets + manifest from source branches (MP3 sources)."""
import json, os, re, struct, subprocess, sys
import numpy as np

REPO = "/home/user/pocket-studio"
SR = 48000
PEAK_MAX = 10 ** (-1.0 / 20) * 0.995
B = {
    "cible-b": ("eq/son-cible-b", "a25a5d656"),
    "ia-essai": ("eq/son-ia-essai", "1e0af7d07"),
    "ia-bass": ("eq/son-ia-bass", "fd80fb65a"),
    "libres": ("eq/basses-libres", "6167d93bf"),
}
SRC = sys.argv[1]  # dir holding extracted mp3 blobs (untrusted)

def git(*a):
    return subprocess.check_output(["git", "-C", REPO, *a])

def blob(branch_key, path):
    br, _ = B[branch_key]
    out = os.path.join(SRC, branch_key, path.replace("/", "__"))
    os.makedirs(os.path.dirname(out), exist_ok=True)
    if not os.path.exists(out):
        with open(out, "wb") as f:
            f.write(git("show", f"origin/{br}:{path}"))
    return out

def decode(path):
    probe = json.loads(subprocess.check_output(
        ["ffprobe", "-v", "error", "-show_streams", "-of", "json", path]))
    ch = int(probe["streams"][0]["channels"])
    raw = subprocess.check_output(["ffmpeg", "-v", "error", "-i", path, "-f", "f32le",
                                   "-acodec", "pcm_f32le", "-ar", str(SR), "-"])
    x = np.frombuffer(raw, dtype="<f4").reshape(-1, ch).astype(np.float64)
    return x

def process(x):
    mono = np.max(np.abs(x), axis=1)
    pk = mono.max()
    thr = pk * 10 ** (-50 / 20)
    first = int(np.argmax(mono > thr))
    start = max(0, first - int(0.002 * SR))  # keep 2 ms before onset: attack untouched
    x = x[start:].copy()
    n = int(0.005 * SR)
    x[-n:] *= np.linspace(1.0, 0.0, n)[:, None]
    pk = np.max(np.abs(x))
    if pk > PEAK_MAX:
        x *= PEAK_MAX / pk
    return x.astype(np.float32), start / SR

def write_wav(path, x):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    frames, ch = x.shape
    data = x.astype("<f4").tobytes()
    fmt = struct.pack("<HHIIHHH", 3, ch, SR, SR * ch * 4, ch * 4, 32, 0)
    fact = struct.pack("<I", frames)
    body = (b"WAVE" + b"fmt " + struct.pack("<I", len(fmt)) + fmt
            + b"fact" + struct.pack("<I", 4) + fact
            + b"data" + struct.pack("<I", len(data)) + data)
    with open(path, "wb") as f:
        f.write(b"RIFF" + struct.pack("<I", len(body)) + body)

NOTE = re.compile(r"\b([A-G]#?)(-?\d)\b")
def key_from_prompt(p):
    m = NOTE.findall(p or "")
    return (m[-1][0] + m[-1][1]) if m else None

def midi_name(m):
    if m is None: return None
    n = ["C","C#","D","D#","E","F","F#","G","G#","A","A#","B"][m % 12]
    return f"{n}{m // 12 - 1}"

entries = json.load(open(sys.argv[2]))  # list of selections
manifest = []
for e in entries:
    src = blob(e["src"], e["path"])
    x = decode(src)
    y, cut = process(x)
    fam_dir = e["famille"]
    out_rel = f"app/src/main/assets/sons/{fam_dir}/{e['style']}/{e['id']}.wav"
    write_wav(os.path.join(REPO, out_rel), y)
    br, sha = B[e["src"]]
    manifest.append({
        "id": e["id"], "famille": e["famille"], "type": e["type"], "style": e["style"],
        "tempo": e.get("tempo"), "tonalite": e.get("tonalite"),
        "duree_s": round(len(y) / SR, 3),
        "crete_dbfs": round(float(20 * np.log10(np.max(np.abs(y)))), 2),
        "canaux": int(y.shape[1]),
        "fichier": out_rel,
        "origine": {"branche": br, "commit": sha, "chemin": e["path"],
                    "format_source": "MP3 (aucun WAV de rendu sur la branche)",
                    "silence_coupe_s": round(float(cut), 4)},
        "licence": e["licence"], **({"auteur": e["auteur"], "lien": e["lien"]} if e.get("auteur") else {}),
        "choix_benjamin": e["choix"],
    })
    print(e["id"], manifest[-1]["duree_s"], manifest[-1]["crete_dbfs"])
json.dump(manifest, open(sys.argv[3], "w"), ensure_ascii=False, indent=1)
