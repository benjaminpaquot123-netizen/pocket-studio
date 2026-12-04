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


class HouseKickAndBite(unittest.TestCase):
    """RET-219: the house kick hits hard in earphones, the melody has a biting effect."""

    def test_kick_is_punched(self):
        self.assertIn('punch', [f.get('preset') for f in fx_on(styles()['house'], 'kick')])

    def test_lead_has_bite(self):
        inserts = [f.get('insert') for f in fx_on(styles()['house'], 'lead')]
        self.assertIn('SATURATION', inserts)
        self.assertIn('PHASER', inserts)


class TechHouseLoudness(unittest.TestCase):
    """RET-229: tech house is louder and its kick hits."""

    def test_bus_drive_keeps_the_kick_hit(self):
        # Measured live (L16): a drum bus drive of 0.55 flattened the kick hit (lift 1.3 -> -0.2 dB); the density
        # comes from the master saturation instead.
        self.assertLessEqual(styles()['tech_house']['mix']['bus_drive'], 0.35)

    def test_master_saturation(self):
        self.assertIn('SATURATION', [f.get('insert') for f in fx_on(styles()['tech_house'], 'master')])


class AcidHouseKickAndEntries(unittest.TestCase):
    """RET-208: the acid house kick is no longer odd and the lines do not all start at once."""

    def test_kick_is_the_saturated_909(self):
        s = styles()['acid_house']
        self.assertEqual(s['drums'][0]['source'], 'acid_techno')
        self.assertNotIn('punch', [f.get('preset') for f in fx_on(s, 'kick')])

    def test_hats_wait_for_the_drop(self):
        drop = styles()['acid_house']['drop']
        for role in ('hat', 'open_hat', 'shaker', 'perc'):
            self.assertIn(role, drop)


class AcidcoreSounds(unittest.TestCase):
    """PRO-49: acidcore has new melodic sounds (303 and lead)."""

    def test_new_303(self):
        self.assertEqual(styles()['acidcore']['acid']['sound'], 'Carré saturé')

    def test_new_lead(self):
        self.assertEqual(styles()['acidcore']['lead']['sound'], 'Lead trance')


class BreakBelowDrop(unittest.TestCase):
    """REV-185: the trance, hard techno and gabber Break is clearly below the Drop (Drop - Break >= +4 on the song bench):
    it keeps only its chords, under a low-pass that stays half closed (keeping the lead too measured only +0.2 LU)."""

    def test_break_keeps_its_chords_only(self):
        # trance and hard techno keep their hats too: a Break needs two layers (SongBodyTest), and the hats sit low.
        want = {'trance': ['chords', 'hat'], 'gabber': ['chords'], 'hard_techno': ['chords', 'hat']}
        for sid, layers in want.items():
            self.assertEqual(styles()[sid].get('break', []), layers, sid)

    def test_break_sweep_stays_closed(self):
        for sid in ('trance', 'hard_techno', 'gabber'):
            sw = [w for w in styles()[sid].get('sweeps', []) if w['on'] == 'chords' and 'break' in w]
            self.assertTrue(sw, sid)
            self.assertLessEqual(max(sw[0]['break']), 0.6, sid)


if __name__ == '__main__':
    unittest.main()
