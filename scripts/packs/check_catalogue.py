"""Checks every link of a pack catalogue (index.json): each zip and preview answers HTTP 200 with the
listed size and SHA-256, and sits on the expected release. Run before the catalogue the phones read
is (re)written, so it never points at a missing or different file.

usage: check_catalogue.py INDEX_JSON TAG
"""
import hashlib
import json
import sys
import urllib.request

BASE = 'https://github.com/benjaminpaquot123-netizen/pocket-studio/releases/download/'


def links(index):
    for p in index.get('packs', []):
        yield p['release'], p['file'], p['sha256'], p['sizeBytes']
        if p.get('preview'):
            yield p['release'], p['preview'], p['previewSha256'], p['previewBytes']


def check(index, tag, fetch):
    """Returns (links good, [(file, reason)] bad). [fetch](url) gives (status, bytes)."""
    ok, bad = 0, []
    items = list(links(index))
    if not items:
        return 0, [('index.json', 'no pack')]
    for release, name, sha, size in items:
        if release != tag:
            bad.append((name, f'on {release}, not {tag}'))
            continue
        try:
            status, data = fetch(BASE + release + '/' + name)
        except Exception as e:  # noqa: BLE001 - any network failure is a bad link
            bad.append((name, repr(e)[:80]))
            continue
        if status != 200:
            bad.append((name, f'HTTP {status}'))
        elif len(data) != size or hashlib.sha256(data).hexdigest() != sha:
            bad.append((name, f'{len(data)} bytes, wrong size or SHA-256'))
        else:
            ok += 1
    return ok, bad


def _fetch(url):
    with urllib.request.urlopen(url, timeout=300) as r:
        return r.status, r.read()


def main(argv):
    if len(argv) != 3:
        print(__doc__, file=sys.stderr)
        return 2
    with open(argv[1]) as f:
        index = json.load(f)
    ok, bad = check(index, argv[2], _fetch)
    for name, why in bad:
        print(f'BAD {name}: {why}')
    print(f'{ok}/{ok + len(bad)} links good')
    return 0 if not bad else 1


if __name__ == '__main__':
    sys.exit(main(sys.argv))
