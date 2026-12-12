"""Checks of the melody listening tools (run by tests/run.sh, or: python3 -m pytest scripts/son/melodies/tests)."""
import json
import re
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
TOOLS = HERE.parent
ROOT = TOOLS.parents[2]
KT = ROOT / "project-model/src/main/kotlin/com/pocketstudio/model/StyleRecipes.kt"
ESSAI = HERE / "essai.json"
# A private page address or any web address but the font host: never in what the tools produce or keep.
PRIVATE = re.compile(r"claude\.ai|/artifact/|https?://(?!fonts\.(googleapis|gstatic)\.com)", re.I)


def run(*args, **kw):
    return subprocess.run([str(a) for a in args], capture_output=True, text=True, cwd=ROOT, **kw)


def git_status():
    return run("git", "status", "--porcelain", "--untracked-files=no").stdout


def lot_file(tmp, styles):
    p = tmp / "lot.json"
    p.write_text(json.dumps({"lot": "t", "styles": styles}, ensure_ascii=False))
    return p


def test_verifier_accepts_essai():
    r = run(sys.executable, TOOLS / "verifier.py", ESSAI)
    assert r.returncode == 0, r.stdout + r.stderr


def test_verifier_refuses_duplicate(tmp_path):
    a = {"sound": "pack:sel_edm:pluck", "piste": 2}
    lot = lot_file(tmp_path, {"dubstep": {"a": a, "b": {"sound": "Cloche FM", "piste": 3}},
                              "techno": {"a": dict(a, piste=1), "b": {"sound": "Pad", "piste": 4}}})
    r = run(sys.executable, TOOLS / "verifier.py", lot)
    assert r.returncode == 1 and "deux fois" in r.stdout, r.stdout


def test_verifier_refuses_same_piste(tmp_path):
    lot = lot_file(tmp_path, {"dubstep": {"a": {"sound": "x", "piste": 2}, "b": {"sound": "y", "piste": 2}}})
    r = run(sys.executable, TOOLS / "verifier.py", lot)
    assert r.returncode == 1 and "même piste" in r.stdout, r.stdout


def test_page_has_three_buttons_and_a_note_per_sound(tmp_path):
    r = run(sys.executable, TOOLS / "page.py", ESSAI, tmp_path)
    assert r.returncode == 0, r.stderr
    data = json.loads(re.search(r'id="donnees" type="application/json">(.*?)</script>',
                                (tmp_path / "page.html").read_text(), re.S).group(1))
    sons = [s for st in data["styles"] for s in st["sons"]]
    assert [s["titre"] for s in sons] == ["Avant", "A", "B"]
    assert all(1 <= len(s["etiquette"].split()) <= 3 for s in sons)
    r = subprocess.run(["node", str(HERE / "page.test.js")], capture_output=True, text=True, cwd=ROOT)
    assert r.returncode == 0, r.stdout + r.stderr


def test_no_private_address_in_produced_or_kept_files(tmp_path):
    run(sys.executable, TOOLS / "page.py", ESSAI, tmp_path)
    files = [tmp_path / "page.html"] + [p for p in TOOLS.rglob("*") if p.is_file() and "__pycache__" not in p.parts]
    readme = ROOT / "docs/sons/melodies/README.md"
    files += [readme] if readme.exists() else []
    allowed_repo_url = {TOOLS / "_packs.py", TOOLS / "packs.sh"}  # the repository's own releases
    bad = [str(p) for p in files if p not in allowed_repo_url and p != Path(__file__)
           and PRIVATE.search(p.read_text(errors="replace"))]
    assert not bad, bad


def test_no_symlink():
    links = [str(p) for p in TOOLS.rglob("*") if p.is_symlink()]
    assert not links, links


def test_rendre_refuses_a_missing_sound_and_leaves_git_clean(tmp_path):
    before_kt, before = KT.read_bytes(), git_status()
    lot = lot_file(tmp_path, {"dubstep": {"a": {"sound": "pack:sel_absent:pluck", "piste": 2}}})
    packs = tmp_path / "packs"
    packs.mkdir()
    out = tmp_path / "out"
    r = run("bash", TOOLS / "rendre.sh", lot, "a", out, "--packs", packs)
    assert r.returncode == 3 and "REFUS" in r.stderr + r.stdout, r.stdout + r.stderr
    assert not (out / "a").exists()
    assert KT.read_bytes() == before_kt and git_status() == before


def test_verifier_reads_piste_as_text(tmp_path):
    lot = json.loads((HERE / "essai.json").read_text())
    lot["styles"]["dubstep"]["a"]["piste"] = "3"
    f = tmp_path / "piste.json"
    f.write_text(json.dumps(lot))
    r = subprocess.run([sys.executable, "-I", str(TOOLS / "verifier.py"), str(f)], capture_output=True, text=True)
    assert r.returncode == 1 and "même piste" in r.stdout + r.stderr
