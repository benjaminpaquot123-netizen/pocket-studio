#!/usr/bin/env python3
"""scripts/son/kick_punch.sh's own checks (lot KICK-PUNCH, 2026-12-02).

  python3 scripts/son/tests/test_kick_punch.py

1. The measure is checked before it measures: --selftest makes a kick and a background at known ratios and
   ps_measure --punch must give each ratio back (within 0.3 dB).
2. --table: the per-style table is read from ps_measure --punch JSON, the main part is the loudest part where the
   kick plays, the styles are sorted from the weakest kick, and a kick that lifts the mix by less than 3 dB is
   « faible ».
3. --variants: the equivalent project's variants are written (one per cause) and decode through the real model.
TOOLS (ps_render and ps_measure already built) is passed through when set; else the script builds them.
"""
import json
import os
import subprocess
import sys
import tempfile
import unittest

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))))
SCRIPT = os.path.join(ROOT, "scripts", "son", "kick_punch.sh")


def run(*args, check=True):
    p = subprocess.run(["bash", SCRIPT, *args], cwd=ROOT, capture_output=True, text=True)
    if check and p.returncode != 0:
        raise AssertionError(f"kick_punch.sh {' '.join(args)} failed ({p.returncode}):\n{p.stdout[-3000:]}\n{p.stderr[-3000:]}")
    return p


def load(*path):
    with open(os.path.join(*path), encoding="utf-8") as f:
        return json.load(f)


def dump(obj, *path):
    with open(os.path.join(*path), "w", encoding="utf-8") as f:
        json.dump(obj, f)


def load_lines(path):
    with open(path, encoding="utf-8") as f:
        return f.read().splitlines()


def part(label, rise, lufs, hits=20):
    return {"label": label, "seconds": 10.0, "hits": hits, "kick_lufs": -20.0, "pre_lufs": -14.0, "mix_lufs": lufs,
            "drums_lufs": -16.0, "rise": rise, "rise_drums": 6.0, "rise_pre": None if rise is None else rise + 0.5, "band_rise": 1.0,
            "band_rise_drums": 3.0, "kick_share": -2.0}


class KickPunch(unittest.TestCase):
    def test_selftest_gives_back_known_ratios(self):
        with tempfile.TemporaryDirectory() as d:
            p = run("--selftest", "--out", d)
            out = p.stdout
            self.assertIn("SELFTEST OK", out)
            # One line per ratio, the expected and the measured lift.
            lines = [line for line in out.splitlines() if line.startswith("selftest ratio")]
            self.assertGreaterEqual(len(lines), 4, out)
            for line in lines:
                f = dict(kv.split("=") for kv in line.split()[2:])
                self.assertLess(abs(float(f["measured"]) - float(f["expected"])), 0.3, line)

    def test_table_main_part_sorted_and_weak(self):
        with tempfile.TemporaryDirectory() as d:
            j = os.path.join(d, "json-kick")
            os.makedirs(j)
            # Style a: its loudest part with a kick is « Drop » (rise 1.5: faible), not the louder part without hits.
            dump({"parts": [part("Intro", 8.0, -14.0), part("Drop", 1.5, -9.0), part("Break", None, -6.0, hits=0)]}, j, "a.json")
            dump({"parts": [part("Refrain", 5.2, -10.0)]}, j, "b.json")
            dump({"parts": [part("Drop", 2.99, -8.0), part("Intro", 9.0, -12.0)]}, j, "c.json")
            tsv = os.path.join(d, "t.tsv")
            p = run("--table", j, tsv)
            rows = [line.split("\t") for line in load_lines(tsv)]
            self.assertEqual(rows[0][:4], ["rang", "style", "partie", "leve_db"])
            body = rows[1:]
            self.assertEqual([r[1] for r in body], ["a", "c", "b"])
            self.assertEqual([r[2] for r in body], ["Drop", "Drop", "Refrain"])
            self.assertEqual([r[-1] for r in body], ["faible", "faible", "ok"])
            self.assertIn("2 styles sur 3 où le kick ne dépasse pas", p.stdout)

    def test_variants_decode(self):
        with tempfile.TemporaryDirectory() as d:
            run("--variants", d)
            names = sorted(os.listdir(d))
            for v in ("base", "sans-basse-acide", "kick-plus-fort", "place-au-kick", "sans-club", "kick-du-style",
                      "reperes", "kick-seul", "kick-seul-sans-club", "kick-seul-style"):
                self.assertIn(v, names)
                pj = load(d, v, "project.json")
                self.assertEqual(len(pj["scenes"]), 4, v)
                self.assertEqual(pj["tempoBpm"], 128.0, v)
            base = load(d, "base", "project.json")
            self.assertEqual(base["mixer"]["target"], "CLUB")
            self.assertNotIn("target", load(d, "sans-club", "project.json")["mixer"])
            place = load(d, "place-au-kick", "project.json")["mixer"]
            self.assertEqual(place["sidechainKey"], 16)
            nb = load(d, "sans-basse-acide", "project.json")
            self.assertTrue(all(not s["gate"] for sc in nb["scenes"] for s in sc["acid"]["steps"]))
            # The style's own kick on Kick 1 (a free recorded kick, padVoice kind 5); the markers on Kick 1's steps only.
            self.assertEqual(load(d, "kick-du-style", "project.json")["padVoices"]["0"]["kind"], 5)
            rep = load(d, "reperes", "project.json")["scenes"][0]["drums"]["lanes"]
            self.assertEqual(sorted(int(k) for k in rep[5]["hits"]), [0, 4, 8, 12])
            self.assertTrue(all(not lane["hits"] for i, lane in enumerate(rep) if i != 5))


if __name__ == "__main__":
    unittest.main()
