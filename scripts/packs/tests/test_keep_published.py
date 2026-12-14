"""A pack whose source site is gone keeps the pack last published, so a catalogue link never breaks.

Only finished releases older than the one being built are searched (never a draft, never a newer
one), newest first; a broken or unsafe zip is skipped."""
import io
import json
import re
import tempfile
import unittest
import zipfile
from pathlib import Path

from helpers import REPO

import keep_published

RELEASES = [
    {'tagName': 'sons-packs-8', 'isDraft': True},
    {'tagName': 'sons-packs-7', 'isDraft': False},
    {'tagName': 'sons-packs', 'isDraft': False},
    {'tagName': 'sons-packs-5', 'isDraft': False},
    {'tagName': 'sons-packs-10', 'isDraft': False},
    {'tagName': 'v1.2.3', 'isDraft': False},
    {'tagName': 'sons-packs-4', 'isDraft': False},
    {'tagName': 'sons-packs-6', 'isDraft': True},
]


def zip_bytes(files):
    buf = io.BytesIO()
    with zipfile.ZipFile(buf, 'w') as z:
        for name, data in files.items():
            z.writestr(name, data)
    return buf.getvalue()


GOOD = zip_bytes({'pack.json': json.dumps({'id': 'p', 'version': 1}), 'kick_1.flac': b'x'})


class Candidates(unittest.TestCase):
    def test_older_finished_releases_newest_first(self):
        self.assertEqual(keep_published.candidates(RELEASES, 'sons-packs-7'), ['sons-packs-5', 'sons-packs-4'])

    def test_never_a_draft_nor_a_newer_release(self):
        got = keep_published.candidates(RELEASES, 'sons-packs-9')
        self.assertEqual(got, ['sons-packs-7', 'sons-packs-5', 'sons-packs-4'])
        self.assertNotIn('sons-packs-8', got)
        self.assertNotIn('sons-packs-10', got)

    def test_numeric_order_not_text_order(self):
        rel = [{'tagName': f'sons-packs-{n}', 'isDraft': False} for n in (2, 10, 9, 11)]
        self.assertEqual(keep_published.candidates(rel, 'sons-packs-12'),
                         ['sons-packs-11', 'sons-packs-10', 'sons-packs-9', 'sons-packs-2'])

    def test_bad_tag_is_refused(self):
        with self.assertRaises(ValueError):
            keep_published.candidates(RELEASES, 'sons-packs')


class Restore(unittest.TestCase):
    def run_restore(self, store):
        asked = []

        def download(release, name):
            asked.append(release)
            return store.get(release)

        with tempfile.TemporaryDirectory() as tmp:
            out = Path(tmp) / 'p'
            got = keep_published.restore('p', out, ['sons-packs-6', 'sons-packs-5', 'sons-packs-4'], download)
            files = sorted(f.name for f in out.iterdir()) if out.exists() else []
        return got, asked, files

    def test_newest_release_that_has_the_pack(self):
        got, asked, files = self.run_restore({'sons-packs-5': GOOD, 'sons-packs-4': GOOD})
        self.assertEqual(got, 'sons-packs-5')
        self.assertEqual(asked, ['sons-packs-6', 'sons-packs-5'])
        self.assertEqual(files, ['kick_1.flac', 'pack.json'])

    def test_broken_zip_or_no_manifest_falls_back_to_an_older_one(self):
        got, _, files = self.run_restore({'sons-packs-6': b'not a zip',
                                          'sons-packs-5': zip_bytes({'kick_1.flac': b'x'}),
                                          'sons-packs-4': GOOD})
        self.assertEqual(got, 'sons-packs-4')
        self.assertEqual(files, ['kick_1.flac', 'pack.json'])

    def test_unsafe_zip_is_never_extracted(self):
        evil = zip_bytes({'../escape.txt': b'x', 'pack.json': '{}'})
        got, _, files = self.run_restore({'sons-packs-6': evil})
        self.assertIsNone(got)
        self.assertEqual(files, [])

    def test_nowhere_to_be_found(self):
        self.assertEqual(self.run_restore({})[0], None)


class Workflow(unittest.TestCase):
    """Every pack built from an outside source (libraries, instruments) falls back on the published one."""

    def test_library_and_instrument_builds_fall_back(self):
        text = (REPO / '.github/workflows/packs.yml').read_text()
        for job in ('library', 'instrument'):
            m = re.search(rf'^  {job}:\n(.*?)(?=^  \w+:\n|\Z)', text, re.S | re.M)
            self.assertIsNotNone(m, job)
            self.assertIn('keep_published.py', m.group(1), job)
            self.assertIn('GH_TOKEN', m.group(1), job)


if __name__ == '__main__':
    unittest.main()
