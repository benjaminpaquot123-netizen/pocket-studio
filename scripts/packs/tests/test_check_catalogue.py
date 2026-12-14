"""The catalogue the phones read is only (re)written when every link of it answers with the right
bytes, all on the expected release; restoring it is a manual run, never a push."""
import hashlib
import re
import unittest

from helpers import REPO

import check_catalogue

ZIP = b'zip bytes'
PREV = b'preview bytes'


def entry(pid, release='sons-packs-6', data=ZIP, preview=None):
    e = {'id': pid, 'file': f'{pid}.zip', 'release': release,
         'sha256': hashlib.sha256(data).hexdigest(), 'sizeBytes': len(data)}
    if preview is not None:
        e.update(preview=f'{pid}.flac', previewSha256=hashlib.sha256(preview).hexdigest(), previewBytes=len(preview))
    return e


def fetcher(files):
    def fetch(url):
        name = url.rsplit('/', 1)[1]
        return (200, files[name]) if name in files else (404, b'')
    return fetch


class Check(unittest.TestCase):
    def test_all_links_good(self):
        idx = {'packs': [entry('a'), entry('b', preview=PREV)]}
        ok, bad = check_catalogue.check(idx, 'sons-packs-6', fetcher({'a.zip': ZIP, 'b.zip': ZIP, 'b.flac': PREV}))
        self.assertEqual((ok, bad), (3, []))

    def test_missing_wrong_bytes_or_wrong_release_are_bad(self):
        idx = {'packs': [entry('a'), entry('b'), entry('c', release='sons-packs-7'), entry('d', preview=PREV)]}
        ok, bad = check_catalogue.check(idx, 'sons-packs-6', fetcher({'b.zip': b'other', 'c.zip': ZIP, 'd.zip': ZIP}))
        self.assertEqual(ok, 1)
        self.assertEqual(sorted(b[0] for b in bad), ['a.zip', 'b.zip', 'c.zip', 'd.flac'])

    def test_empty_catalogue_is_bad(self):
        ok, bad = check_catalogue.check({'packs': []}, 'sons-packs-6', fetcher({}))
        self.assertTrue(bad)


class Workflow(unittest.TestCase):
    def test_restore_is_manual_and_checked_before_the_upload(self):
        text = (REPO / '.github/workflows/packs.yml').read_text()
        m = re.search(r'^  catalogue:\n(.*?)(?=^  \w+:\n|\Z)', text, re.S | re.M)
        self.assertIsNotNone(m)
        job = m.group(1)
        self.assertIn("github.event_name == 'workflow_dispatch'", job)
        self.assertIn("inputs.catalogue == 'restore'", job)
        self.assertLess(job.index('check_catalogue.py'), job.index('gh release upload'))


if __name__ == '__main__':
    unittest.main()
