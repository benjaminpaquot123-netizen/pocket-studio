"""Keeps the pack last published when its outside source is gone (a site that no longer links its zip,
a dead repository): the pack is restored from the newest finished sons-packs-N release older than
the one being built, so the catalogue never loses a pack and no link the app knows breaks.

usage: keep_published.py PACK_ID OUT_DIR TAG

Never a draft, never a release newer than TAG (a release being built or abandoned). A zip that is
broken, has no pack.json or holds a path outside its folder is skipped. Exit 0 when restored.
"""
import io
import json
import re
import shutil
import subprocess
import sys
import tempfile
import zipfile
from pathlib import Path

TAG_RE = re.compile(r'^sons-packs-(\d+)$')


def candidates(releases, tag):
    """Finished sons-packs-N releases older than [tag], newest first."""
    m = TAG_RE.match(tag or '')
    if not m:
        raise ValueError(f'not a pack release tag: {tag!r}')
    limit = int(m.group(1))
    found = []
    for r in releases:
        t = TAG_RE.match(r.get('tagName', ''))
        if t and not r.get('isDraft') and int(t.group(1)) < limit:
            found.append((int(t.group(1)), r['tagName']))
    return [name for _, name in sorted(found, reverse=True)]


def _safe_extract(data, out):
    with zipfile.ZipFile(io.BytesIO(data)) as z:
        names = z.namelist()
        if 'pack.json' not in names:
            return False
        for n in names:
            p = Path(n)
            if p.is_absolute() or '..' in p.parts:
                return False
        out.mkdir(parents=True)
        z.extractall(out)
    return True


def restore(pack_id, out, releases, download):
    """Restores [pack_id] into [out] from the first of [releases] that holds a sound zip of it.
    [download](release, file name) gives the bytes or None. Returns the release used, or None."""
    out = Path(out)
    for rel in releases:
        data = download(rel, f'{pack_id}.zip')
        if not data:
            continue
        shutil.rmtree(out, ignore_errors=True)
        try:
            if _safe_extract(data, out):
                return rel
        except (zipfile.BadZipFile, OSError, ValueError):
            pass
        shutil.rmtree(out, ignore_errors=True)
    return None


def _gh_releases():
    text = subprocess.run(['gh', 'release', 'list', '--limit', '200', '--json', 'tagName,isDraft'],
                          check=True, capture_output=True, text=True).stdout
    return json.loads(text)


def _gh_download(release, name):
    with tempfile.TemporaryDirectory() as tmp:
        r = subprocess.run(['gh', 'release', 'download', release, '-p', name, '-D', tmp], capture_output=True)
        f = Path(tmp) / name
        return f.read_bytes() if r.returncode == 0 and f.is_file() else None


def main(argv):
    if len(argv) != 4:
        print(__doc__, file=sys.stderr)
        return 2
    pack_id, out, tag = argv[1:]
    rel = restore(pack_id, Path(out), candidates(_gh_releases(), tag), _gh_download)
    if rel is None:
        print(f'{pack_id}: no published pack to keep', file=sys.stderr)
        return 1
    print(f'::warning::{pack_id}: source unreachable, pack kept from {rel}')
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv))
