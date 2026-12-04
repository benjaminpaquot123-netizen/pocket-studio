"""Lot L16 (SON-RECETTES): the styles that sounded wrong, read from scripts/packs/recipes/*.json.
Each test names the defect it guards; the acceptance phrase is in docs/lots/L16.md."""
import json
import unittest

from helpers import PACKS_DIR

RECIPES = PACKS_DIR / 'recipes'


def styles():
    out = {}
    for f in sorted(RECIPES.glob('*.json')):
        for s in json.loads(f.read_text()):
            out[s['id']] = s
    return out


def every_sound(style):
    """Every sound name a style can play (melodic parts, drums and their layers)."""
    out = []
    for part in ('chords', 'bass', 'lead', 'counter', 'texture', 'body', 'loop'):
        p = style.get(part)
        if isinstance(p, dict) and p.get('sound'):
            out.extend(p['sound'].split('|'))
    if style.get('acid', {}).get('sound'):
        out.append(style['acid']['sound'])
    for d in style.get('drums', []):
        out.append(d.get('source', ''))
        out.extend(d.get('layers', []))
    return out


def fx_on(style, part):
    return [f for f in style.get('fx', []) if f.get('on') == part]


class AcidHouseBreakResonance(unittest.TestCase):
    """PRO-14: the acid house 303 resonance is capped (about 0.75) in the break."""

    def test_break_resonance_is_capped(self):
        moves = styles()['acid_house']['acid']['moves']['resonance']
        self.assertLessEqual(max(moves['break']), 0.75, moves)


class TrapChime(unittest.TestCase):
    """RET-218: the trap chime that hurt the ears (an FM bell lead) is gone for good."""

    def test_no_bell_in_trap(self):
        sounds = every_sound(styles()['trap'])
        self.assertFalse([s for s in sounds if 'Cloche' in s or 'flute' in s], sounds)


if __name__ == '__main__':
    unittest.main()
