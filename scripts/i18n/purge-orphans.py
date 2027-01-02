#!/usr/bin/env python3
"""Finds (and removes) translations that nothing in the app shows any more.

Same rule as I18nCatalogTest.noTranslationIsLeftUnused: each French key of
project-model/src/main/resources/i18n/<lang>/<area>.json must be written somewhere in the app's
code or data (Kotlin, Java, JSON, Python; the i18n folder itself excluded), as it is or escaped.
A plural form (« %d mesures|few ») is its count's key.

  purge-orphans.py --check   lists the orphans, exit code 1 if there is one (0 otherwise)
  purge-orphans.py           removes them from every language's files, keeps the rest as it was

--root DIR runs on another checkout (the tests use a small one).
"""
import argparse
import json
import os
import re
import sys

# Kept although no code writes them: names an older version may have saved (I18nCatalogTest.KEPT_UNUSED).
# Keep in step with I18nCatalogTest.noTranslationIsLeftUnused (project-model tests).
KEPT_UNUSED = {"Charleston", "Cloche (Plaits)"}
SOURCE_DIRS = [
    "project-model/src/main",
    "app/src/main",
    "ui-components/src/main",
    "engine/src/main/java",
    "separation/src/main",
    "scripts",
]
EXTENSIONS = {".kt", ".json", ".java", ".py"}
I18N = "project-model/src/main/resources/i18n"
WORD = re.compile(r"[^\W\d_]{3,}")


def read_sources(root):
    texts = []
    for d in SOURCE_DIRS:
        top = os.path.join(root, d)
        if not os.path.isdir(top):
            continue
        for base, dirs, files in os.walk(top):
            dirs.sort()
            if "/resources/i18n" in base.replace(os.sep, "/") + "/":
                continue
            for name in sorted(files):
                if os.path.splitext(name)[1] not in EXTENSIONS:
                    continue
                path = os.path.join(base, name)
                if "/resources/i18n/" in path.replace(os.sep, "/"):
                    continue
                with open(path, encoding="utf-8", errors="replace") as f:
                    texts.append(f.read())
    return texts


class Finder:
    def __init__(self, texts):
        self.texts = texts
        self.where = {}
        for i, t in enumerate(texts):
            for w in set(WORD.findall(t)):
                self.where.setdefault(w, set()).add(i)

    def written(self, key):
        forms = {
            key,
            key.replace("$", "\\$"),
            key.replace('"', '\\"').replace("\n", "\\n"),
            key.replace("\u00a0", "\\u00A0"),
        }
        words = WORD.findall(key)
        if words:
            candidates = min((self.where.get(w, set()) for w in words), key=len)
        else:
            candidates = range(len(self.texts))
        if any(f in self.texts[i] for i in candidates for f in forms):
            return True
        # The index finds whole words only (« Decay » inside « DecayKnob » is not one): a miss looks everywhere.
        return any(f in t for t in self.texts for f in forms)


I18N_KT = "project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt"


def areas(root):
    """The catalog areas the app loads (I18n.AREAS); None when I18n.kt is absent (every file then counts)."""
    path = os.path.join(root, I18N_KT)
    if not os.path.isfile(path):
        return None
    with open(path, encoding="utf-8") as f:
        text = f.read()
    start = text.find("val AREAS = listOf(")
    if start < 0:
        return None
    end = text.find("\n    )", start)
    body = re.sub(r"//[^\n]*", "", text[start:end])
    return set(re.findall(r'"([A-Za-z0-9_]+)"', body))


def catalog_files(root):
    top = os.path.join(root, I18N)
    wanted = areas(root)
    out = []
    for lang in sorted(os.listdir(top)):
        d = os.path.join(top, lang)
        if not os.path.isdir(d):
            continue
        for name in sorted(os.listdir(d)):
            if name.endswith(".json") and (wanted is None or name[:-5] in wanted):
                out.append(os.path.join(d, name))
    return out


def orphans(root):
    finder = Finder(read_sources(root))
    seen = {}
    found = []
    for path in catalog_files(root):
        with open(path, encoding="utf-8") as f:
            table = json.load(f)
        for key in table:
            base = key.rsplit("|", 1)[0] if "|" in key else key
            if base in KEPT_UNUSED:
                continue
            if base not in seen:
                seen[base] = finder.written(base)
            if not seen[base]:
                found.append((os.path.relpath(path, os.path.join(root, I18N)), key))
    return found


def purge(root, found):
    by_file = {}
    for rel, key in found:
        by_file.setdefault(rel, set()).add(key)
    for rel, keys in sorted(by_file.items()):
        path = os.path.join(root, I18N, rel)
        with open(path, encoding="utf-8") as f:
            raw = f.read()
        table = json.loads(raw)
        kept = {k: v for k, v in table.items() if k not in keys}
        text = json.dumps(kept, ensure_ascii=False, indent=2)
        if raw.endswith("\n"):
            text += "\n"
        with open(path, "w", encoding="utf-8") as f:
            f.write(text)


def main(argv=None):
    p = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    p.add_argument("--check", action="store_true", help="list the orphans, exit 1 if any")
    p.add_argument("--root", default=os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..")))
    a = p.parse_args(argv)
    found = orphans(a.root)
    for rel, key in found:
        print(f"{rel}: {key}")
    if a.check:
        print(f"{len(found)} orphan translation(s)", file=sys.stderr)
        return 1 if found else 0
    purge(a.root, found)
    print(f"{len(found)} orphan translation(s) removed", file=sys.stderr)
    return 0


if __name__ == "__main__":
    sys.exit(main())
