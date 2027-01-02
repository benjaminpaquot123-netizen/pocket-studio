"""The live bench's report (scripts/live-bench.sh, its « Report » step) on a made-up log folder.

EC-41: the melody played alone live (META lead, ps_live --solo → <style>.lead.csv) has its level in the report.
    python3 -m unittest scripts/bench/test_live_bench_report.py
"""
import os
import re
import subprocess
import sys
import tempfile
import unittest

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
HEADER = "second,song_step,swaps,running,lane,fade,drive_db,loss_db,loud_lufs,limiter,rms_db,short_db,peak,jump,non_finite,k_db,k200_db,k300_db"


def report_code():
    text = open(os.path.join(ROOT, "scripts", "live-bench.sh"), encoding="utf-8").read()
    # The report's own block, by the line that starts it: the script holds other Python blocks.
    start = re.escape(""" "$OUT/log" "$OUT/report.md" <<'PY'\n""")
    blocks = re.findall(start + r"(.*?)\nPY\n", text, re.S)
    if len(blocks) != 1:
        raise AssertionError(f"{len(blocks)} report blocks in scripts/live-bench.sh, 1 wanted")
    return blocks[0]


def rows(k_db, short_db):
    return [f"{t},0,0,1,1.0,1.0,0.0,0.0,-14.0,0.0,-20.0,{short_db},0.5,0.0,0,{k},{k - 3},{k - 8}" for t, k in enumerate(k_db)]


class LiveBenchReport(unittest.TestCase):
    def run_report(self, lead):
        with tempfile.TemporaryDirectory() as work:
            log = os.path.join(work, "log")
            os.makedirs(log)
            open(os.path.join(log, "pop.csv"), "w").write("\n".join([HEADER] + rows([-14.0] * 10, -14.0)) + "\n")
            open(os.path.join(log, "pop.txt"), "w").write("")
            if lead:
                # 2 s of intro without the melody, then 8 s at −26 LUFS (K-weighted): 12 dB under the mix.
                open(os.path.join(log, "pop.lead.csv"), "w").write("\n".join([HEADER] + rows([-90.0] * 2 + [-26.0] * 8, -26.0)) + "\n")
            out = os.path.join(work, "report.md")
            done = subprocess.run([sys.executable, "-I", "-c", report_code(), log, out], capture_output=True, text=True)
            self.assertEqual(done.returncode, 0, done.stderr)
            return open(out, encoding="utf-8").read()

    def test_the_melody_alone_has_its_level_against_the_mix(self):
        md = self.run_report(lead=True)
        self.assertIn("mélodie seule", md)
        row = [l for l in md.splitlines() if "| pop |" in l]
        self.assertEqual(len(row), 1, md)  # the lead's CSV is not read as a style of its own
        self.assertIn("−26,0 (−12,0)", row[0])

    def test_without_a_lead_the_cell_says_so(self):
        md = self.run_report(lead=False)
        row = [l for l in md.splitlines() if "| pop |" in l][0]
        self.assertIn("| – |", row)


if __name__ == "__main__":
    unittest.main()
