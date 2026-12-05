"""Pack downloader behind packs.sh (see there). Downloads are untrusted data:
sha256-checked, unpacked with path checks, and never executed."""
import argparse, hashlib, json, os, re, shutil, subprocess, sys, tempfile, zipfile

def release_info(root):
    src = open(os.path.join(root, "app/src/main/java/com/pocketstudio/app/library/PackStore.kt"), encoding="utf-8").read()
    tag = re.search(r'const val RELEASE = "([^"]+)"', src).group(1)
    base = re.search(r'const val RELEASES = "([^"]+)"', src).group(1)
    cat = re.search(r'const val CATALOGUE = RELEASES \+ "([^"]+)"', src).group(1)
    return tag, base, cat

def fetch(url, dest):
    """curl to dest; returns False on HTTP error (missing release)."""
    r = subprocess.run(["curl", "-sSfL", "--retry", "3", "-o", dest, url], capture_output=True)
    return r.returncode == 0

def sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for b in iter(lambda: f.read(1 << 20), b""):
            h.update(b)
    return h.hexdigest()

def load_index(base, path_in_release, default_release, tmp):
    dest = os.path.join(tmp, "idx.json")
    if not fetch(base + path_in_release, dest):
        return None
    packs = json.load(open(dest, encoding="utf-8"))["packs"]
    for p in packs:
        p.setdefault("release", default_release)
        if not p.get("release"):
            p["release"] = default_release
    return packs

def tags_to_read(base, tag, tmp):
    """PackStore's tag, then every newer numbered sons-packs-N that is published."""
    m = re.match(r"(.*-)(\d+)$", tag)
    out = [tag]
    if not m:
        return out
    misses, n = 0, int(m.group(2)) + 1
    while misses < 2 and n < int(m.group(2)) + 40:
        t = f"{m.group(1)}{n}"
        if fetch(base + t + "/index.json", os.path.join(tmp, "probe.json")):
            out.append(t); misses = 0
        else:
            misses += 1
        n += 1
    return out

def recipe_packs(root):
    """Every pack a recipe names ("pack:<id>:<kind>" or "lib:<id>:<kind>", scripts/packs/recipes/*.json)."""
    d = os.path.join(root, "scripts", "packs", "recipes")
    out = set()
    for name in sorted(os.listdir(d)):
        if name.endswith(".json"):
            out |= set(re.findall(r'"(?:pack|lib):([a-z0-9_]+):', open(os.path.join(d, name), encoding="utf-8").read()))
    return out

def check_recipe_packs(root, merged):
    """BANC-SONS, D2: a recipe's pack the published index lacks would play the built-in kit: refuse."""
    missing = sorted(recipe_packs(root) - set(merged))
    if missing:
        raise SystemExit("packs: recipes name packs the index lacks: " + ", ".join(missing))

def safe_extract(zpath, dest):
    with zipfile.ZipFile(zpath) as z:
        for info in z.infolist():
            name = info.filename
            if name.endswith("/"):
                continue
            if os.path.isabs(name) or ".." in name.split("/") or "/" in name or name.startswith("."):
                raise SystemExit(f"packs: refusing unsafe entry {name!r} in {zpath}")
            if (info.external_attr >> 16) & 0o170000 == 0o120000:
                raise SystemExit(f"packs: refusing symlink {name!r}")
            with z.open(info) as s, open(os.path.join(dest, name), "wb") as d:
                shutil.copyfileobj(s, d)

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--root", required=True)
    ap.add_argument("dir")
    ap.add_argument("--tag", action="append", default=[], help="read only these releases (in order)")
    ap.add_argument("--only", default="", help="comma list of pack ids")
    a = ap.parse_args()
    tag, base, cat = release_info(a.root)
    os.makedirs(a.dir, exist_ok=True)
    marks = os.path.join(a.dir, ".installed")
    os.makedirs(marks, exist_ok=True)
    with tempfile.TemporaryDirectory() as tmp:
        merged = {}
        sources = [(t, t + "/index.json") for t in a.tag] if a.tag else \
            [(tag, tag + "/index.json"), (tag, cat)] + [(t, t + "/index.json") for t in tags_to_read(base, tag, tmp)[1:]]
        for default_rel, path in sources:
            packs = load_index(base, path, default_rel, tmp)
            if packs is None:
                print(f"packs: no index at {path}", file=sys.stderr); continue
            for p in packs:
                merged[p["id"]] = p
        if not a.tag:
            check_recipe_packs(a.root, merged)
        only = {x for x in a.only.split(",") if x}
        got = skipped = 0
        for pid, p in sorted(merged.items()):
            if only and pid not in only:
                continue
            if not re.fullmatch(r"[a-z0-9_]+", pid):
                raise SystemExit(f"packs: odd pack id {pid!r}")
            mark = os.path.join(marks, pid + ".sha256")
            target = os.path.join(a.dir, pid)
            if os.path.isfile(mark) and open(mark).read().strip() == p["sha256"] \
                    and os.path.isfile(os.path.join(target, "pack.json")):
                skipped += 1; continue
            z = os.path.join(tmp, pid + ".zip")
            if not fetch(base + p["release"] + "/" + p["file"], z):
                raise SystemExit(f"packs: download failed for {pid}")
            if sha256(z) != p["sha256"]:
                raise SystemExit(f"packs: sha256 mismatch for {pid}")
            part = target + ".part"
            shutil.rmtree(part, ignore_errors=True); os.makedirs(part)
            safe_extract(z, part)
            os.remove(z)
            if not os.path.isfile(os.path.join(part, "pack.json")):
                raise SystemExit(f"packs: {pid} has no pack.json")
            shutil.rmtree(target, ignore_errors=True); os.rename(part, target)
            with open(mark, "w") as f:
                f.write(p["sha256"] + "\n")
            got += 1
        print(f"packs: {got} downloaded, {skipped} already there, in {a.dir}")

if __name__ == "__main__":
    main()
