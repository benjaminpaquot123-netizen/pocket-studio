"""BANC-SONS, D2: a pack a recipe names (scripts/packs/recipes/*.json) and the merged index.json lacks fails the
download, instead of the render quietly playing the built-in kit."""
import importlib.util
import json
import re
from pathlib import Path

import pytest

TOOLS = Path(__file__).resolve().parent.parent
ROOT = TOOLS.parents[2]


def packs_module():
    spec = importlib.util.spec_from_file_location("_packs", TOOLS / "_packs.py")
    m = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(m)
    return m


def named_by_recipes():
    out = set()
    for f in (ROOT / "scripts/packs/recipes").glob("*.json"):
        out |= set(re.findall(r'"(?:pack|lib):([a-z0-9_]+):', f.read_text(encoding="utf-8")))
    return out


def test_the_recipes_name_packs():
    named = packs_module().recipe_packs(str(ROOT))
    assert named == named_by_recipes()
    assert any(p.startswith("sel_") for p in named)


def test_an_index_with_every_recipe_pack_passes():
    m = packs_module()
    m.check_recipe_packs(str(ROOT), {p: {} for p in named_by_recipes()})


def test_a_recipe_pack_missing_from_the_index_fails():
    m = packs_module()
    named = sorted(named_by_recipes())
    index = {p: {} for p in named[1:]}
    with pytest.raises(SystemExit) as e:
        m.check_recipe_packs(str(ROOT), index)
    assert str(e.value).rsplit(": ", 1)[1].split(", ") == [named[0]]


def test_the_download_checks_the_merged_index(tmp_path, monkeypatch):
    m = packs_module()
    # A published index that names every pack but one of the recipes: nothing is downloaded, the run fails.
    named = sorted(named_by_recipes())
    idx = {"packs": [{"id": p, "file": p + ".zip", "sha256": "0" * 64} for p in named[1:]]}

    def fake_fetch(url, dest):
        if url.endswith("/index.json") and "sons-packs-4/" in url:
            Path(dest).write_text(json.dumps(idx))
            return True
        assert url.endswith("index.json"), f"no download expected: {url}"
        return False

    monkeypatch.setattr(m, "fetch", fake_fetch)
    monkeypatch.setattr("sys.argv", ["_packs.py", "--root", str(ROOT), str(tmp_path / "packs")])
    with pytest.raises(SystemExit) as e:
        m.main()
    # Fresh review: the index was read (only the one pack it lacks is named), ids matched whole.
    assert str(e.value).rsplit(": ", 1)[1].split(", ") == [named[0]]
