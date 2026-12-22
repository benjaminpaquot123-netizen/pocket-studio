#!/usr/bin/env python3
"""CI: the app's unit tests split into N shards that run side by side, and the control that nothing was lost.

Why: one job ran the 877 test classes one after the other (43 to 66 minutes; four runs were cut at 75 minutes without
a single red test). Each shard is a job of its own (.github/workflows/ci.yml, « Unit tests (shard k/N) ») that runs
its list of classes in one JVM, as before; the job « Build, unit tests, screenshots » then puts the results together.

    shards.py durations <run dir>... [--out scripts/ci/test-durations.tsv]
        The seconds of every test class, median of past runs (one folder per run holding its tests-shard-* artifacts,
        searched recursively; :project-model:test left out): the split balances on them. A class played again, in its
        job or by a later attempt, counts once.
    shards.py plan --classes-dir <compiled test classes> --shard k/N --out <dir> [--durations <tsv>]
        Writes <dir>/all.txt (every top-level class, sorted) and <dir>/classes.txt (this shard's classes), and
        <dir>/expected.txt (the classes of this shard that hold a JUnit test, so must leave a result).
        The split is stable: it depends only on the set of classes and on the durations file, never on the runner.
    shards.py check <dir> --shards N [--merge-into <repo root>]
        <dir>/<k>/ holds the artifact of shard k. Fails (exit 1) when a shard is missing, when two shards did not see
        the same set of classes, when a class is in no shard or in two, when a class ran in a shard that does not own it
        or ran twice, when a class that holds a test left no result, or when a test is red. Prints the time and the
        number of tests of each shard, the total, and each red test with its shard. With --merge-into, the JUnit XML,
        the HTML reports and the Roborazzi comparison are gathered where the single job left them.
    shards.py selftest
"""
import argparse
import contextlib
import re
import glob
import io
import json
import os
import shutil
import struct
import subprocess
import sys
import tempfile
import xml.etree.ElementTree as ET

DEFAULT_SECONDS = 3.0   # a class the durations file does not know yet (the median class takes about 1 s)
JUNIT_TEST = b"Lorg/junit/Test;"
XML_DIR = "app/build/test-results/testDebugUnitTest"
# Shard 1 also runs :project-model:test (ci.yml); its JUnit XML is uploaded beside the app's (CI 658, 708, 715, 717, 839:
# a red model test failed the shard while the check said « 0 rouge(s) »).
MODEL_XML_DIR = "project-model/build/test-results/test"
HTML_DIR = "app/build/reports/tests/testDebugUnitTest"
ROBO_RESULTS = "app/build/test-results/roborazzi/debug"
ROBO_REPORTS = "app/build/reports/roborazzi/debug"
ROBO_OUTPUTS = "app/build/outputs/roborazzi"
PLAN_DIR = "build/shard"


POLICY_MAX = 50  # minutes; the slowest job (emulator smoke) takes 16 to 19

# Skipped tests known on 2026-12-01 (PLAN-TOUR-10 § 9.2, G16), per class: the 4801 skips of the green CI run
# 46639922915 (assumptions: screenshot variants kept for other runs, bench-only tests that need -Phuman.dir,
# -Pbench.out, ffmpeg…; one @Ignore). The check refuses a skip in a class not listed here, and an @Ignore beyond
# KNOWN_IGNORED (the counts below are the measure of that day, not a limit): a new skipping class is added here, dated, in the same commit as the test that skips.
KNOWN_SKIPS_DATE = "2026-12-01"
# A known class may skip more by assumption (a new screenshot of a shared base such as ScreenshotTest skips in each
# subclass that does not keep it); a skip that is not an assumption (@Ignore) is counted per class.
KNOWN_IGNORED = {
    "com.pocketstudio.app.human.Zone3DialogDiagTest": 1,   # Robolectric: a text field in a Dialog never idles
    "com.pocketstudio.model.tuto.Preuves1AcidKeyNamesTest": 1,   # 2026-12-11 PREUVES-1: SONS-01 proof, acidcore.json:128 vs AcidScreen.kt:87
}
KNOWN_SKIPS = {
    "com.pocketstudio.app.human.BenchCommittedSeatReplayTest": 1,  # 2026-12-22 lot REP-BANC-PARTAGE: seat (drive) skips outside a seat run (procuration 2026-12-15)
    "com.pocketstudio.app.human.BenchListenedToTest": 1,  # 2026-12-22 lot REP-BANC-PARTAGE: seat (drive) skips outside a seat run (procuration 2026-12-15)
    "com.pocketstudio.app.human.BenchTwoSeatsShareTest": 1,  # 2026-12-22 lot REP-BANC-PARTAGE: seat (drive) skips outside a seat run (procuration 2026-12-15)
    "com.pocketstudio.app.human.BenchShareMenuPicksTest": 1,  # 2026-12-21 lot REP-BANC-SIEGES: seat (drive) skips outside a seat run (procuration 2026-12-15)
    "com.pocketstudio.app.human.RepBancSiegesWaitTest": 1,  # 2026-12-21 lot REP-BANC-SIEGES: seat (drive) skips outside a seat run (procuration 2026-12-15)
    "com.pocketstudio.app.human.RepBancSiegesScreenTest": 1,  # 2026-12-22 lot REP-BANC-SIEGES: seat (drive) skips outside a seat run (procuration 2026-12-15)
    "com.pocketstudio.app.human.RepBancSiegesSoundTest": 1,  # 2026-12-22 lot REP-BANC-SIEGES: seat (drive) skips outside a seat run (procuration 2026-12-15)
    "com.pocketstudio.app.remix.CutF20bThumbTest": 3,  # 2026-12-08 lot F20-B: seat (drive) + 2 tests, assumeTrue off -Phuman.dir
    "com.pocketstudio.app.remix.Ec17ThumbRowAfterSeparationTest": 1,  # 2026-12-14 lot EC17-S17: seat (drive) skips outside a seat run (Benjamin 1A, 2026-12-15)
    "com.pocketstudio.app.synth.S17TutoRollBringsDottedTest": 1,  # 2026-12-14 lot EC17-S17: seat (drive) skips outside a seat run (Benjamin 1A, 2026-12-15)
    "com.pocketstudio.app.tuto.T14Tuto4AmeneeFoldableTest": 2,
    "com.pocketstudio.app.tuto.T14Tuto4GridTextsWholeTest": 6,
    "com.pocketstudio.app.tuto.T14Tuto4ReadOnKeepsCellsTest": 5,
    "com.pocketstudio.app.BrowserScreenshotTest": 137,
    "com.pocketstudio.app.I18nArabicScreenshotTest": 129,
    "com.pocketstudio.app.I18nDutchScreenshotTest": 125,
    "com.pocketstudio.app.I18nGermanScreenshotTest": 129,
    "com.pocketstudio.app.I18nHindiScreenshotTest": 129,
    "com.pocketstudio.app.I18nJapaneseScreenshotTest": 129,
    "com.pocketstudio.app.I18nPseudoRtlScreenshotTest": 129,
    "com.pocketstudio.app.I18nPseudoScreenshotTest": 129,
    "com.pocketstudio.app.I18nScreenshotTest": 125,
    "com.pocketstudio.app.LyingPhoneTwoPanesScreenshotTest": 135,  # 2026-12-04, L28 REV-90: keeps settings and generate_result only
    "com.pocketstudio.app.MainThreadIoTest": 1,
    "com.pocketstudio.app.MySoundsScreenshotTest": 137,
    "com.pocketstudio.app.RecordScale130DutchScreenshotTest": 137,
    "com.pocketstudio.app.RecordScale130ScreenshotTest": 137,
    "com.pocketstudio.app.RecordScreenshotTest": 137,
    "com.pocketstudio.app.RecordTabletScreenshotTest": 137,
    "com.pocketstudio.app.SmallTabletLandscapeScreenshotTest": 99,
    "com.pocketstudio.app.SmallTabletScreenshotTest": 81,
    "com.pocketstudio.app.StemBoardScreenshotTest": 137,
    "com.pocketstudio.app.StemBoardTabletScreenshotTest": 139,
    "com.pocketstudio.app.TabletEnglishScreenshotTest": 135,
    "com.pocketstudio.app.TabletLandscapeDutchScreenshotTest": 135,
    "com.pocketstudio.app.TabletLandscapeEnglishScreenshotTest": 135,
    "com.pocketstudio.app.TabletLandscapeScreenshotTest": 112,
    "com.pocketstudio.app.TabletScreenshotTest": 112,
    "com.pocketstudio.app.UiScaleDutchScreenshotTest": 113,
    "com.pocketstudio.app.UiScaleScreenshotTest": 113,
    "com.pocketstudio.app.WriteScale130DutchScreenshotTest": 137,
    "com.pocketstudio.app.WriteScale130ScreenshotTest": 137,
    "com.pocketstudio.app.WriteScreenshotTest": 137,
    "com.pocketstudio.app.WriteTabletScreenshotTest": 137,
    "com.pocketstudio.app.audit.ScreenScanTest": 3,
    "com.pocketstudio.app.bench.LiveSongRecorder": 1,
    "com.pocketstudio.app.bench.PreviewLevelBench": 1,
    "com.pocketstudio.app.bench.SongBenchExport": 1,
    "com.pocketstudio.app.export.ExportPairsTest": 4,
    "com.pocketstudio.app.export.MasterProScreenshotTest": 137,
    "com.pocketstudio.app.export.Tour8ShareListenAndPartsTest": 1,
    "com.pocketstudio.app.guide.Tour7Guide2LookTest": 1,
    "com.pocketstudio.app.guide.Tour7GuideTargetInPanelTest": 1,
    "com.pocketstudio.app.guide.Tour7PlusTilesAboveGuideTest": 1,
    "com.pocketstudio.app.guide.L31GuideMelodyInReachTest": 1,  # 2026-12-07, L31-CI-B: seat, skips while the bench runs
    "com.pocketstudio.app.guide.L31PlusTilesSeenTest": 2,  # 2026-12-07, L31-CI-B: seat, skips while the bench runs
    "com.pocketstudio.app.human.BenchAmeneeLateKitCardTest": 1,
    "com.pocketstudio.app.human.BenchAmeneesProfilesTest": 34,
    "com.pocketstudio.app.human.BenchAmeneesTest": 1,
    "com.pocketstudio.app.human.BenchAssistantTest": 1,
    "com.pocketstudio.app.human.BenchFlagPathsTest": 1,
    "com.pocketstudio.app.human.F01PadLiveBackTest": 1,  # 2026-12-07, lot F01: a seat, skips outside a seat run
    "com.pocketstudio.app.human.BenchFlagTest": 1,
    "com.pocketstudio.app.human.BenchNetworkEndTest": 1,
    "com.pocketstudio.app.human.BenchPadLiveStopTest": 1,
    "com.pocketstudio.app.human.BenchPlaceAndPadLiveTest": 1,
    "com.pocketstudio.app.human.BenchExportRunAtRestTest": 1,  # 2026-12-17 lot PETITS-V37: seat (drive) skips outside a seat run
    "com.pocketstudio.app.human.BenchPlayThenTabsTest": 1,
    "com.pocketstudio.app.human.BenchRecetteTest": 1,
    "com.pocketstudio.app.human.BenchRemixLiveMuteTest": 1,
    "com.pocketstudio.app.human.BenchReplayReadableTest": 1,
    "com.pocketstudio.app.human.BenchSeatOptionsTest": 1,
    "com.pocketstudio.app.human.BenchSelfTest": 1,
    "com.pocketstudio.app.human.BenchSeparationWaitTest": 1,
    "com.pocketstudio.app.human.BenchTour1Test": 1,
    "com.pocketstudio.app.human.BenchTour3Test": 1,
    "com.pocketstudio.app.human.BenchTour4Test": 1,
    "com.pocketstudio.app.human.BenchTutoAnchorTicksTest": 74,
    "com.pocketstudio.app.human.BenchTutoKitDownloadTest": 1,
    "com.pocketstudio.app.human.BenchTutoAmeneeKitOfferTest": 2,
    "com.pocketstudio.app.human.HumanLucasBugsTest": 1,
    "com.pocketstudio.app.human.HumanPadLivePersonasTest": 1,
    "com.pocketstudio.app.human.HumanRemixJourneyTest": 1,
    "com.pocketstudio.app.human.HumanTesterA": 1,
    "com.pocketstudio.app.human.HumanTesterB": 1,
    "com.pocketstudio.app.human.HumanTesterC": 1,
    "com.pocketstudio.app.human.HumanTesterD": 1,
    "com.pocketstudio.app.human.HumanTesterE": 1,
    "com.pocketstudio.app.human.HumanTesterF": 1,
    "com.pocketstudio.app.human.OneTouchSongPlaysTest": 1,
    "com.pocketstudio.app.human.Tour5BloquantsTest": 1,
    "com.pocketstudio.app.human.Tour9TutoKickCellsTest": 1,
    "com.pocketstudio.app.human.Tour9TutoSwingInSightTest": 1,
    "com.pocketstudio.app.human.Tour10L5NoticeScreenTest": 1,  # 2026-12-01 correctif P5: tour 10 seat, assumeTrue(-Phuman.dir), measured 1
    "com.pocketstudio.app.human.HumanTesterSaysWhatItSkipsTest": 1,  # 2026-12-04 lot L04: bench seat, assumeTrue(-Phuman.dir)
    "com.pocketstudio.app.human.HumanTesterWaitsWhatMovesTest": 1,  # 2026-12-04 lot L04: bench seat, assumeTrue(-Phuman.dir)
    "com.pocketstudio.app.coquille.Coquille5BackFromNotesTest": 1,  # 2026-12-11 lot COQUILLE-5: seat (drive) skips outside a seat run
    "com.pocketstudio.app.coquille.Coquille5FoldSettingsTest": 1,  # 2026-12-11 lot COQUILLE-5: seat (drive) skips outside a seat run
    "com.pocketstudio.app.human.PunchPlaceTest": 1,  # 2026-12-04 lot L01: bench seat, assumeTrue(-Phuman.dir)
    "com.pocketstudio.app.human.Zone3DialogDiagTest": 1,
    "com.pocketstudio.model.tuto.Preuves1AcidKeyNamesTest": 1,   # 2026-12-11 PREUVES-1: SONS-01 proof, acidcore.json:128 vs AcidScreen.kt:87
    "com.pocketstudio.app.human.Zone3JourneysTest": 1,
    "com.pocketstudio.app.human.Zone3Round2Test": 1,
    "com.pocketstudio.app.library.Tour10CoquilleLevelTest": 1,  # 2026-12-01 correctif P5: tour 10 seat, assumeTrue(-Phuman.dir), measured 1
    "com.pocketstudio.app.live.LiveRemixCellScreenshotTest": 137,
    "com.pocketstudio.app.mixer.MixRetapBackToTopTest": 1,
    "com.pocketstudio.app.mixer.Tour7MixEntryAboveGuideTest": 1,
    "com.pocketstudio.app.nav.GuideCheckBusyScreenshotTest": 8,  # 2026-12-05, FIX-CV19: keeps the check capture only
    "com.pocketstudio.app.nav.GuideArabicScreenshotTest": 7,
    "com.pocketstudio.app.nav.GuideGermanScreenshotTest": 7,
    "com.pocketstudio.app.nav.GuideHindiScreenshotTest": 7,
    "com.pocketstudio.app.nav.GuideJapaneseScreenshotTest": 7,
    "com.pocketstudio.app.nav.NavPhoneLandscapeScreenshotTest": 19,
    "com.pocketstudio.app.nav.NavScale130DutchScreenshotTest": 7,
    "com.pocketstudio.app.nav.NavScale130ScreenshotTest": 7,
    "com.pocketstudio.app.nav.NavTabA11LandscapeScale130ScreenshotTest": 19,
    "com.pocketstudio.app.nav.NavTabA11LandscapeScreenshotTest": 16,
    "com.pocketstudio.app.nav.NavTabA11Scale130ScreenshotTest": 19,
    "com.pocketstudio.app.nav.NavTabA11ScreenshotTest": 16,
    "com.pocketstudio.app.nav.NavTabletLandscapeScreenshotTest": 13,
    "com.pocketstudio.app.nav.NavTabletScreenshotTest": 13,
    "com.pocketstudio.app.nav.SimpleMixArabicScreenshotTest": 1,
    "com.pocketstudio.app.nav.SimpleMixTabletScreenshotTest": 1,
    "com.pocketstudio.app.onboarding.BrandTest": 1,
    "com.pocketstudio.app.padlive.PadLiveScreenshotTest": 137,
    "com.pocketstudio.app.padlive.PadLiveSmallPhoneScreenshotTest": 137,
    "com.pocketstudio.app.projects.ProjectSwitchLoopTest": 1,  # 2026-12-01 correctif P5: tour 10 seat, assumeTrue(-Phuman.dir), measured 1
    "com.pocketstudio.app.remix.CutLeftThumbD2Test": 1,
    "com.pocketstudio.app.remix.CutScreenshotTest": 137,
    "com.pocketstudio.app.remix.CutStaleMessageTest": 1,
    "com.pocketstudio.app.remix.RemixLeftThumbSeatTest": 1,
    "com.pocketstudio.app.retours.RetoursClearOfControlsTest": 1,
    "com.pocketstudio.app.rhythm.RhythmHeadTutoTest": 1,  # 2026-12-03 RHYTHM-TETE seat test, human.dir only
    "com.pocketstudio.app.session.T13DoneBarSparesMenuTest": 1,
    "com.pocketstudio.app.session.T9S4AddButtonsStayTest": 1,
    "com.pocketstudio.app.session.Tour8NewPartShownTest": 1,
    "com.pocketstudio.app.session.Tour8RepeatsHelpTest": 1,
    "com.pocketstudio.app.session.Tour9DoneBarGoesTest": 1,
    "com.pocketstudio.app.session.Tour9PartsListScrollsTest": 1,
    "com.pocketstudio.app.synth.Tour10EditionMixShotTest": 1,
    "com.pocketstudio.app.synth.Tour10EditionRollGermanTest": 1,
    "com.pocketstudio.app.synth.Tour10EditionRollHintTest": 1,
    "com.pocketstudio.app.synth.Tour8KeyboardBigFontTest": 1,
    "com.pocketstudio.app.tuto.T11G7GridAtArrivalTest": 1,  # 2026-12-04, lot L33 (EC-46 guard): a seat, skips off the bench
    "com.pocketstudio.app.tuto.T9D09CopyOneTouchTest": 1,
    "com.pocketstudio.app.tuto.T9F034DemoShowsThePartMadeTest": 1,
    "com.pocketstudio.app.tuto.Tour6TutoCellsPanel100Test": 1,
    "com.pocketstudio.app.tuto.Tour9TutoSweepScreenTest": 64,
    "com.pocketstudio.app.tuto.Tour9TutoSweepTextTest": 1,
    "com.pocketstudio.app.tuto.Tour9TutoSweepValidationTest": 1,
    "com.pocketstudio.app.tuto.TutoDefaultSoundBench": 1,
    "com.pocketstudio.app.tuto.TutoExampleSoundBench": 1,
    "com.pocketstudio.app.tuto.TutoMidsBench": 1,
    "com.pocketstudio.app.ui.Coquille2SeatTest": 1,
    "com.pocketstudio.app.ui.Coquille3SeatTest": 1,
    "com.pocketstudio.app.ui.T9F131BackUnfoldsTutoTest": 1,
    "com.pocketstudio.app.ui.T9L11SwitchStaysWholeTest": 1,
    "com.pocketstudio.app.ui.Tour10CoquilleBackTest": 1,  # 2026-12-01 correctif P5: tour 10 seat, assumeTrue(-Phuman.dir), measured 1
    "com.pocketstudio.app.ui.Tour6TutoBannerChainTest": 1,
    "com.pocketstudio.app.ui.Tour8PlusRowsFitTest": 1,
    "com.pocketstudio.app.ui.Tour9TabsWholeTest": 1,
}


def top_level(name):
    """com.x.Outer$Inner (or a path to its class file) -> com.x.Outer."""
    return name.split("$", 1)[0]


def class_info(data):
    """Reads a class file's access flags, own name and parent name (after its constant pool).
    -> (abstract or interface, this name, super name), names as « com/x/Foo » or None; (False, None, None) when
    the file cannot be read."""
    try:
        count = struct.unpack_from(">H", data, 8)[0]
        pos, i = 10, 1
        utf8, cls = {}, {}
        while i < count:
            tag = data[pos]
            if tag == 1:
                size = struct.unpack_from(">H", data, pos + 1)[0]
                utf8[i] = data[pos + 3:pos + 3 + size].decode("utf-8", "replace")
                pos += 3 + size
            elif tag in (3, 4, 9, 10, 11, 12, 17, 18):
                pos += 5
            elif tag in (5, 6):
                pos += 9
                i += 1
            elif tag == 7:
                cls[i] = struct.unpack_from(">H", data, pos + 1)[0]
                pos += 3
            elif tag in (8, 16, 19, 20):
                pos += 3
            elif tag == 15:
                pos += 4
            else:
                return False, None, None
            i += 1
        flags = struct.unpack_from(">H", data, pos)[0]
        abstract = bool(flags & 0x0400) or bool(flags & 0x0200)
    except (struct.error, IndexError):
        return False, None, None
    try:
        this_i, super_i = struct.unpack_from(">HH", data, pos + 2)
    except struct.error:
        return abstract, None, None
    return abstract, utf8.get(cls.get(this_i)), utf8.get(cls.get(super_i))


def is_abstract_or_interface(data):
    """Reads the access flags of a class file (after its constant pool). False when the file cannot be read."""
    return class_info(data)[0]


def scan_classes(classes_dir):
    """Every top-level class of the folder -> True when one of its concrete class files holds a JUnit @Test, its own
    or, for a top-level class file only, one inherited from a parent class of the same folder (a TutoJourney seat
    whose tests are all in its base; a nested anonymous « object : SomeTest() » never runs, CI 1186)."""
    files_info = []   # (top-level name, own @Test, abstract, this name, super name)
    by_name = {}      # « com/x/Foo » -> (own @Test, super name)
    for root, _dirs, files in os.walk(classes_dir):
        for f in files:
            if not f.endswith(".class"):
                continue
            rel = os.path.relpath(os.path.join(root, f), classes_dir)[:-len(".class")]
            name = top_level(rel.replace(os.sep, "."))
            with open(os.path.join(root, f), "rb") as h:
                data = h.read()
            abstract, this, parent = class_info(data)
            own = JUNIT_TEST in data
            files_info.append((name, own, abstract, this, parent))
            if this:
                by_name[this] = (own, parent)

    def inherits(parent):
        seen = set()
        while parent in by_name and parent not in seen:
            seen.add(parent)
            own, parent = by_name[parent]
            if own:
                return True
        return False

    found = {}
    for name, own, abstract, this, parent in files_info:
        # Inherited tests count for top-level classes only: JUnit never runs a nested anonymous
        # « object : SomeTest() » (CaptureMatrixTest$Companion$holderFor$1, CI 1186).
        outermost = this is not None and "$" not in this
        holds = not abstract and (own or (outermost and inherits(parent)))
        found[name] = found.get(name, False) or holds
    return found


def read_durations(path):
    out = {}
    if path and os.path.exists(path):
        with open(path, encoding="utf-8") as f:
            for line in f:
                parts = line.rstrip("\n").split("\t")
                if len(parts) == 2 and not line.startswith("#"):
                    out[parts[0]] = float(parts[1])
    return out


def split(classes, durations, n):
    """Longest first, each class to the lightest shard so far (ties: the lowest shard). Stable for a given input."""
    loads = [0.0] * n
    shards = [[] for _ in range(n)]
    for name in sorted(classes, key=lambda c: (-durations.get(c, DEFAULT_SECONDS), c)):
        k = min(range(n), key=lambda i: (loads[i], i))
        shards[k].append(name)
        loads[k] += durations.get(name, DEFAULT_SECONDS)
    return [sorted(s) for s in shards], loads


def read_suites(xml_dir):
    """[(suite name, tests, skipped, [(class#method, message)], seconds, ignored)] of the TEST-*.xml of a folder (not recursive)."""
    suites = []
    for path in sorted(glob.glob(os.path.join(xml_dir, "TEST-*.xml"))):
        root = ET.parse(path).getroot()
        red = []
        ignored = 0
        for case in root.iter("testcase"):
            skip = case.find("skipped")
            if skip is not None and "AssumptionViolated" not in (skip.get("message") or "") + (skip.text or ""):
                ignored += 1    # @Ignore, or a skip that is not an assumption
            for kind in ("failure", "error"):
                node = case.find(kind)
                if node is not None:
                    message = (node.get("message") or (node.text or "").strip().splitlines()[0:1] or [""])
                    message = message if isinstance(message, str) else message[0]
                    red.append((f"{case.get('classname')}#{case.get('name')}", " ".join(message.split())[:300]))
                    break
        suites.append((root.get("name") or "", int(root.get("tests") or 0), int(root.get("skipped") or 0), red,
                       float(root.get("time") or 0), ignored))
    return suites


def played_once(path):
    """(suite name, seconds of one run) of a TEST-*.xml. A test rerun inside its job (-Ptest.retry, merged reports) has
    one testcase with the time of one run, but the suite's time holds every run: the other ones are taken back."""
    root = ET.parse(path).getroot()
    again = sum(float(case.get("time") or 0) * sum(1 for node in case if node.tag in
                ("flakyFailure", "flakyError", "rerunFailure", "rerunError")) for case in root.iter("testcase"))
    return root.get("name") or "", max(0.0, float(root.get("time") or 0) - again)


def run_totals(run_dir):
    """{top-level class: seconds} of one past run: every TEST-*.xml under its tests-shard-* artifacts only (a red run
    also uploads unit-test-reports, a merged copy that would count each class twice), the app's only (shard 1 also
    uploads :project-model:test, which the split does not place). A shard played again (« Rerun failed jobs ») leaves
    one artifact per attempt, « tests-shard-<k>-essai-<n> »: each suite counts once, as its last attempt measured it."""
    pattern = os.path.join(run_dir, "**", "tests-shard-*", "**", "TEST-*.xml")
    last = {}   # suite name -> (attempt, seconds)
    for path in sorted(glob.glob(pattern, recursive=True)):
        if os.path.join(*MODEL_XML_DIR.split("/")) in path:
            continue
        name, seconds = played_once(path)
        found = re.findall(r"tests-shard-[^/\\]*-essai-(\d+)[/\\]", path)
        attempt = int(found[-1]) if found else 0    # an artifact older than the attempts' numbers
        if "." in name and " " not in name and attempt >= last.get(name, (0, 0.0))[0]:
            last[name] = (attempt, seconds)
    totals = {}
    for name, (_attempt, seconds) in last.items():
        totals[top_level(name)] = totals.get(top_level(name), 0.0) + seconds
    return totals


def median(values):
    v = sorted(values)
    return (v[(len(v) - 1) // 2] + v[len(v) // 2]) / 2


def cmd_durations(args):
    """Each class's median over the given past runs (a run seen in one run only keeps that run's time)."""
    runs = [t for t in (run_totals(d) for d in args.xml_dir) if t]
    if not runs:
        print(f"shards: no TEST-*.xml in {' '.join(args.xml_dir)}", file=sys.stderr)
        return 1
    totals = {c: median([t[c] for t in runs if c in t]) for c in set().union(*runs)}
    with open(args.out, "w", encoding="utf-8") as f:
        f.write(f"# class\tseconds: median of {len(runs)} past CI run(s), read by scripts/ci/shards.py plan "
                f"(refresh: shards.py durations <run dir>...).\n")
        for name in sorted(totals):
            f.write(f"{name}\t{totals[name]:.1f}\n")
    print(f"shards: {len(totals)} classes, {sum(totals.values()) / 60:.1f} min in all ({len(runs)} run(s)) -> {args.out}")
    return 0


def cmd_plan(args):
    k, n = (int(x) for x in args.shard.split("/"))
    if not 1 <= k <= n:
        print(f"shards: --shard {args.shard}: k must be between 1 and N", file=sys.stderr)
        return 1
    found = scan_classes(args.classes_dir)
    if not found:
        print(f"shards: no class file in {args.classes_dir}: the tests were not compiled", file=sys.stderr)
        return 1
    durations = read_durations(args.durations)
    shards, loads = split(found, durations, n)
    os.makedirs(args.out, exist_ok=True)
    mine = shards[k - 1]
    for name, lines in (("all.txt", sorted(found)), ("classes.txt", mine),
                        ("expected.txt", [c for c in mine if found[c]])):
        with open(os.path.join(args.out, name), "w", encoding="utf-8") as f:
            f.write("".join(line + "\n" for line in lines))
    unknown = sum(1 for c in found if found[c] and c not in durations)
    print(f"shards: shard {k}/{n}: {len(mine)} of {len(found)} classes, about {loads[k - 1] / 60:.1f} min of tests "
          f"(the shards: {', '.join(f'{x / 60:.1f}' for x in loads)} min; {unknown} test class(es) without a known duration)")
    return 0


def lines_of(path):
    with open(path, encoding="utf-8") as f:
        return [line.strip() for line in f if line.strip()]


def copy_tree(src, dst):
    if os.path.isdir(src):
        shutil.copytree(src, dst, dirs_exist_ok=True)


def merge_roborazzi(shard_dirs, into):
    """One results-summary.json for the whole run: the counts added up, the results one after the other."""
    summary, results, seen = {}, [], False
    for d in shard_dirs:
        path = os.path.join(d, ROBO_RESULTS, "results-summary.json")
        if not os.path.exists(path):
            continue
        seen = True
        with open(path, encoding="utf-8") as f:
            data = json.load(f)
        for key, value in (data.get("summary") or {}).items():
            if isinstance(value, (int, float)) and not isinstance(value, bool):
                summary[key] = summary.get(key, 0) + value
            else:
                summary.setdefault(key, value)
        results.extend(data.get("results") or [])
    if seen:
        os.makedirs(os.path.join(into, ROBO_RESULTS), exist_ok=True)
        with open(os.path.join(into, ROBO_RESULTS, "results-summary.json"), "w", encoding="utf-8") as f:
            json.dump({"summary": summary, "results": results}, f)
    return summary if seen else None


COMMENT = re.compile(r"/\*.*?\*/|//[^\n]*", re.S)
TOP_DECL = re.compile(r"^(?:[a-z]+ )*(?:class|object|interface) +(\w+)", re.M)
IGNORE_ALIAS = re.compile(r"^import +org\.junit\.Ignore +as +(\w+)", re.M)


def source_ignores(roots, classes):
    """{top-level class: tests @Ignore'd in its test source} for the classes declared under the roots (any file name).
    Under org.gradle.test-retry (-Ptest.retry) the JUnit XML loses the assumption's message (CI 1162):
    a bare <skipped/> then no longer tells an @Ignore from an assumption, the source does.
    A class whose declaration is not found is left out (the caller keeps the XML count)."""
    wanted = {}
    for cls in classes:
        wanted.setdefault(cls.rsplit(".", 1)[-1], set()).add(cls)
    counts = {}
    for root in roots:
        for path in sorted(glob.glob(os.path.join(root, "**", "*.kt"), recursive=True)
                           + glob.glob(os.path.join(root, "**", "*.java"), recursive=True)):
            with open(path, encoding="utf-8") as f:
                text = COMMENT.sub("", f.read())
            package = re.search(r"^package +([\w.]+)", text, re.M)
            package = package.group(1) + "." if package else ""
            names = ["Ignore", "org.junit.Ignore"] + IGNORE_ALIAS.findall(text)
            ignore = re.compile(r"@(?:%s)\b(?!\.)" % "|".join(re.escape(n) for n in names))
            decls = [m for m in TOP_DECL.finditer(text) if package + m.group(1) in wanted.get(m.group(1), ())]
            if not decls:
                continue
            starts = []
            for m in TOP_DECL.finditer(text):
                # The class's own annotations belong to it: going up, blank lines (a removed KDoc), « @ » lines and
                # indented or « ) » lines (a multi-line annotation) are its head; any other line at column 0 ends it.
                start = m.start()
                while start > 0:
                    prev = text.rfind("\n", 0, start - 1)
                    line = text[prev + 1:start - 1]
                    if line.strip() and not (line.lstrip().startswith(("@", ")")) or line[:1].isspace()):
                        break
                    start = prev + 1
                starts.append((start, m))
            for i, (start, m) in enumerate(starts):
                cls = package + m.group(1)
                if cls not in wanted.get(m.group(1), ()):
                    continue
                end = starts[i + 1][0] if i + 1 < len(starts) else len(text)
                head, body = text[start:m.start()], text[m.start():end]
                if ignore.search(head):     # the whole class @Ignore'd: each of its tests is
                    n = max(1, len(re.findall(r"@(?:org\.junit\.)?Test\b", body)))
                else:
                    n = len(ignore.findall(body))
                counts[cls] = counts.get(cls, 0) + n
    return counts


def cmd_check(args):
    n = args.shards
    problems, red, plans, alls, shard_dirs = [], [], {}, {}, []
    ran = {}            # top-level class -> shards where a result of it was found
    total_tests = total_skipped = total_suites = 0
    skips = {}          # class -> skipped tests, all shards together
    ignores = {}        # class -> skipped tests that are not assumptions (@Ignore)
    for k in range(1, n + 1):
        d = os.path.join(args.dir, str(k))
        plan = os.path.join(d, PLAN_DIR)
        if not os.path.exists(os.path.join(plan, "classes.txt")):
            problems.append(f"shard {k}/{n}: no result (its job did not reach the tests, or its artifact is missing)")
            continue
        shard_dirs.append(d)
        plans[k] = set(lines_of(os.path.join(plan, "classes.txt")))
        alls[k] = lines_of(os.path.join(plan, "all.txt"))
        suites = read_suites(os.path.join(d, XML_DIR))
        seen_here = set()
        tests = skipped = 0
        seconds = 0.0
        for name, t, s, r, sec, ig in suites:
            tests, skipped, seconds = tests + t, skipped + s, seconds + sec
            red.extend((test, message, k) for test, message in r)
            if s:
                key = top_level(name) if "." in name and " " not in name else name
                skips[key] = skips.get(key, 0) + s
                ignores[key] = ignores.get(key, 0) + ig
            if "." not in name or " " in name:
                continue   # « Gradle Test Run … »: a suite class that ran nothing (ShuffledOrderTest without -Pshuffle)
            cls = top_level(name)
            seen_here.add(cls)
            if cls not in plans[k]:
                problems.append(f"shard {k}/{n}: {cls} ran here but belongs to another shard")
        for cls in seen_here:
            ran.setdefault(cls, []).append(k)
        # :project-model:test (shard 1 only): its tests and reds count, its classes are not the app's (no plan for them).
        for _name, t, s, r, sec, _ig in read_suites(os.path.join(d, MODEL_XML_DIR)):
            tests, skipped, seconds = tests + t, skipped + s, seconds + sec
            red.extend((test, message, k) for test, message in r)
        expected_path = os.path.join(plan, "expected.txt")
        for cls in (lines_of(expected_path) if os.path.exists(expected_path) else []):
            if cls not in seen_here:
                problems.append(f"shard {k}/{n}: {cls} holds a test but left no result")
        total_tests, total_skipped, total_suites = total_tests + tests, total_skipped + skipped, total_suites + len(suites)
        print(f"shard {k}/{n}: {len(suites)} classes, {tests} tests ({skipped} skipped), {seconds / 60:.1f} min of tests")
    if len(plans) == n:
        reference = alls[1]
        for k in range(2, n + 1):
            if alls[k] != reference:
                diff = sorted(set(alls[k]) ^ set(reference))
                problems.append(f"shard {k}/{n} did not see the same classes as shard 1/{n}: {', '.join(diff[:5])}")
        owners = {}
        for k, plan in plans.items():
            for cls in plan:
                owners.setdefault(cls, []).append(k)
        for cls in sorted(set(reference) - set(owners)):
            problems.append(f"{cls} is in no shard")
        for cls, ks in sorted(owners.items()):
            if len(ks) > 1:
                problems.append(f"{cls} is in shards {', '.join(map(str, ks))}")
            if cls not in set(reference):
                problems.append(f"{cls} (shard {ks[0]}) is not a class of the build")
    for cls, ks in sorted(ran.items()):
        if len(ks) > 1:
            problems.append(f"{cls} ran in shards {', '.join(map(str, ks))}")
    known = getattr(args, "known_skips", KNOWN_SKIPS)
    known_ignored = getattr(args, "known_ignored", KNOWN_IGNORED)
    roots = getattr(args, "ignores_from_source", None)
    if roots:
        ignores = {**ignores, **source_ignores(roots, skips)}
    for cls, count in sorted(skips.items()):
        if cls not in known:
            problems.append(f"{cls} saute {count} test(s) (assume ou @Ignore) et n'est pas dans la liste connue "
                            f"KNOWN_SKIPS du {KNOWN_SKIPS_DATE} (scripts/ci/shards.py) : un test sauté se déclare, daté")
        elif ignores.get(cls, 0) > known_ignored.get(cls, 0):
            problems.append(f"{cls} a {ignores[cls]} test(s) @Ignore, plus que les {known_ignored.get(cls, 0)} connus le "
                            f"{KNOWN_SKIPS_DATE} : un nouveau @Ignore se déclare dans KNOWN_IGNORED (scripts/ci/shards.py), daté")
    print(f"Tests : {total_tests} au total ({total_skipped} passés), {total_suites} classes, {len(red)} rouge(s), "
          f"{len(plans)}/{n} lots.")
    for test, message, k in red:
        print(f"ROUGE {test} (shard {k}/{n}) : {message}")
        print(f"::error title=Test rouge (shard {k}/{n})::{test} : {message}")
    for p in problems:
        print(f"PROBLEME {p}")
        print(f"::error title=Shards::{p}")
    if args.merge_into:
        for d in shard_dirs:
            k = os.path.basename(d)
            copy_tree(os.path.join(d, XML_DIR), os.path.join(args.merge_into, XML_DIR, f"shard-{k}"))
            copy_tree(os.path.join(d, MODEL_XML_DIR), os.path.join(args.merge_into, MODEL_XML_DIR))
            copy_tree(os.path.join(d, HTML_DIR), os.path.join(args.merge_into, HTML_DIR, f"shard-{k}"))
            copy_tree(os.path.join(d, ROBO_OUTPUTS), os.path.join(args.merge_into, ROBO_OUTPUTS))
            copy_tree(os.path.join(d, ROBO_REPORTS), os.path.join(args.merge_into, ROBO_REPORTS, f"shard-{k}"))
            copy_tree(os.path.join(d, ROBO_RESULTS, "results"), os.path.join(args.merge_into, ROBO_RESULTS, "results"))
        merge_roborazzi(shard_dirs, args.merge_into)
    summary = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary:
        with open(summary, "a", encoding="utf-8") as f:
            f.write(f"### Tests\n\n{total_tests} tests ({total_skipped} passés), {total_suites} classes, "
                    f"{len(red)} rouge(s), {len(plans)}/{n} lots.\n\n")
            f.write("".join(f"- ROUGE `{test}` (shard {k}/{n}) : {message}\n" for test, message, k in red))
            f.write("".join(f"- PROBLEME {p}\n" for p in problems))
    return 1 if problems or red else 0


SEAT_DECL = re.compile(r"\b(abstract\s+|open\s+)?class\s+(\w+)\s*(?:\((?:[^()]|\([^()]*\))*\))?\s*:\s*(\w+)\s*\(")


def seat_classes(test_dir=None):
    """Fully qualified names of the concrete subclasses of HumanTester under app/src/test, direct or through an
    abstract base: each inherits the seat entry point « drive », which skips (assumeTrue, only with -Phuman.dir) in
    every CI run, so each belongs in KNOWN_SKIPS (2026-12-01, correctif P5: four new seats of tour 10 were missing
    and turned the check red). Declarations may take constructor parameters and span lines; comments are ignored."""
    root = test_dir or os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "app", "src", "test")
    decls = []   # (fully qualified name, simple name, parent simple name, abstract)
    for path in glob.glob(os.path.join(root, "**", "*.kt"), recursive=True):
        text = open(path, encoding="utf-8").read()
        text = re.sub(r"/\*.*?\*/", " ", text, flags=re.S)
        text = re.sub(r"(?m)^\s*//.*$", " ", text)
        pkg = re.search(r"(?m)^package\s+([\w.]+)", text)
        for m in SEAT_DECL.finditer(text):
            name = m.group(2)
            decls.append((f"{pkg.group(1)}.{name}" if pkg else name, name, m.group(3),
                          (m.group(1) or "").strip() in ("abstract", "open")))
    bases, found, grew = {"HumanTester"}, set(), True
    while grew:
        grew = False
        for fq, name, parent, abstract in decls:
            if parent in bases:
                if abstract and name not in bases:
                    bases.add(name)
                    grew = True
                elif not abstract and fq not in found:
                    found.add(fq)
                    grew = True
    return found


def cmd_selftest(_args):
    """The split is a partition, stable and balanced; the check sees a lost class, a class run twice and a red test."""
    fails = []

    def expect(label, cond):
        if not cond:
            fails.append(label)

    def class_file(holds_test, abstract=False):
        pool = [b"\x01" + struct.pack(">H", len(JUNIT_TEST)) + JUNIT_TEST] if holds_test else [b"\x01\x00\x01x"]
        pool.append(b"\x05" + b"\x00" * 8)   # a long: two slots
        return (b"\xca\xfe\xba\xbe\x00\x00\x00\x3d" + struct.pack(">H", len(pool) + 2) + b"".join(pool)
                + struct.pack(">H", 0x0421 if abstract else 0x0021))

    def xml(folder, cls, tests=2, red=False, name=None, skip=0, ignore=0):
        os.makedirs(folder, exist_ok=True)
        body = "".join(f'<testcase name="t{i}" classname="{cls}" time="0.1"/>' for i in range(tests - 1 - skip - ignore))
        body += "".join(f'<testcase name="s{i}" classname="{cls}" time="0"><skipped message="org.junit.'
                        f'AssumptionViolatedException: got: &lt;false&gt;"/></testcase>' for i in range(skip))
        body += "".join(f'<testcase name="i{i}" classname="{cls}" time="0"><skipped/></testcase>' for i in range(ignore))
        body += (f'<testcase name="last" classname="{cls}" time="0.1"><failure message="expected 1 but was 2">x</failure></testcase>'
                 if red else f'<testcase name="last" classname="{cls}" time="0.1"/>')
        with open(os.path.join(folder, f"TEST-{cls}.xml"), "w", encoding="utf-8") as f:
            f.write(f'<testsuite name="{name or cls}" tests="{tests}" skipped="{skip + ignore}" time="1.5">{body}</testsuite>')

    with tempfile.TemporaryDirectory() as tmp:
        classes = os.path.join(tmp, "classes", "com", "x")
        os.makedirs(classes)
        names = [f"T{i:02d}Test" for i in range(20)]
        for name in names:
            with open(os.path.join(classes, name + ".class"), "wb") as f:
                f.write(class_file(True))
            with open(os.path.join(classes, name + "$Inner.class"), "wb") as f:
                f.write(class_file(False))
        for name, data in (("Helper", class_file(False)), ("BaseTest", class_file(True, abstract=True))):
            with open(os.path.join(classes, name + ".class"), "wb") as f:
                f.write(data)
        found = scan_classes(os.path.join(tmp, "classes"))
        expect("scan: 22 top-level classes", len(found) == 22)
        expect("scan: a helper and an abstract base hold no test of their own",
               not found["com.x.Helper"] and not found["com.x.BaseTest"] and found["com.x.T00Test"])
        durations = {f"com.x.{n}": float(i * i) for i, n in enumerate(names)}
        shards, loads = split(found, durations, 3)
        expect("split: a partition", sorted(c for s in shards for c in s) == sorted(found))
        expect("split: stable", split(dict(reversed(list(found.items()))), durations, 3)[0] == shards)
        expect("split: balanced", max(loads) - min(loads) <= max(durations.values()))

        def named(name, parent, holds_test=False, abstract=False):   # with this_class and super_class
            pool = [b"\x01" + struct.pack(">H", len(name)) + name.encode(), b"\x07\x00\x01",
                    b"\x01" + struct.pack(">H", len(parent)) + parent.encode(), b"\x07\x00\x03"]
            if holds_test:
                pool.append(b"\x01" + struct.pack(">H", len(JUNIT_TEST)) + JUNIT_TEST)
            return (b"\xca\xfe\xba\xbe\x00\x00\x00\x3d" + struct.pack(">H", len(pool) + 1) + b"".join(pool)
                    + struct.pack(">HHH", 0x0421 if abstract else 0x0021, 2, 4) + b"\x00" * 8)
        inherit = os.path.join(tmp, "inherit", "com", "y")
        os.makedirs(inherit)
        for name, data in (("Base", named("com/y/Base", "java/lang/Object", True, True)),
                           ("Mid", named("com/y/Mid", "com/y/Base", abstract=True)),
                           ("SeatTest", named("com/y/SeatTest", "com/y/Mid")),
                           ("Tool", named("com/y/Tool", "java/lang/Object")),
                           ("Holder", named("com/y/Holder", "java/lang/Object", True, True)),
                           ("Holder$Companion$holderFor$1", named("com/y/Holder$Companion$holderFor$1", "com/y/SeatTest"))):
            with open(os.path.join(inherit, name + ".class"), "wb") as f:
                f.write(data)
        got = scan_classes(os.path.join(tmp, "inherit"))
        expect("scan: a concrete class whose @Test come from its (abstract) parents holds tests; the parents and a nested "
               "anonymous subclass do not",
               got == {"com.y.Base": False, "com.y.Mid": False, "com.y.SeatTest": True, "com.y.Tool": False,
                      "com.y.Holder": False})
        # CI 1186: an anonymous « object : SomeTest() » nested in an abstract class (CaptureMatrixTest$Companion$
        # holderFor$1) inherits tests but is never run by JUnit: inheritance counts for top-level classes only.
        tsv = os.path.join(tmp, "d.tsv")
        with open(tsv, "w", encoding="utf-8") as f:
            f.write("".join(f"{c}\t{s}\n" for c, s in durations.items()))

        def run(tag, lose=None, twice=None, red=None, drop_shard=None, stray=None, skips=None, known=None, ignores=None,
                known_ignored=None, model_red=None, src=None):
            base = os.path.join(tmp, tag)
            for k in (1, 2, 3):
                if k == drop_shard:
                    continue
                d = os.path.join(base, str(k))
                cmd_plan(argparse.Namespace(classes_dir=os.path.join(tmp, "classes"), shard=f"{k}/3",
                                            out=os.path.join(d, PLAN_DIR), durations=tsv))
                for cls in lines_of(os.path.join(d, PLAN_DIR, "expected.txt")):
                    if cls != lose:
                        xml(os.path.join(d, XML_DIR), cls, red=(cls == red), skip=(skips or {}).get(cls, 0),
                            ignore=(ignores or {}).get(cls, 0))
                if k == 1:
                    xml(os.path.join(d, XML_DIR), "Gradle-Test-Run", tests=1, name="Gradle Test Run :app:testDebugUnitTest")
                    # Shard 1 also runs :project-model:test (ci.yml): its results are in a folder of their own.
                    xml(os.path.join(d, MODEL_XML_DIR), "com.m.ModelTest", red=model_red is not None)
                if twice and twice not in lines_of(os.path.join(d, PLAN_DIR, "classes.txt")):
                    xml(os.path.join(d, XML_DIR), twice)
                if stray and k == 2:
                    with open(os.path.join(d, PLAN_DIR, "all.txt"), "a", encoding="utf-8") as f:
                        f.write(stray + "\n")
                os.makedirs(os.path.join(d, ROBO_RESULTS), exist_ok=True)
                with open(os.path.join(d, ROBO_RESULTS, "results-summary.json"), "w", encoding="utf-8") as f:
                    json.dump({"summary": {"total": 10, "changed": k, "added": 0}, "results": [{"type": "changed", "k": k}]}, f)
            out = os.path.join(base, "merged")
            code = cmd_check(argparse.Namespace(dir=base, shards=3, merge_into=out, known_skips=known or {},
                                                known_ignored=known_ignored or {},
                                                ignores_from_source=[src] if src else None))
            return code, out

        devnull = open(os.devnull, "w")
        real_stdout, sys.stdout = sys.stdout, devnull
        summary_env = os.environ.pop("GITHUB_STEP_SUMMARY", None)
        try:
            code, out = run("green")
            expect("check: a whole green run passes", code == 0)
            merged = glob.glob(os.path.join(out, XML_DIR, "shard-*", "TEST-*.xml"))
            expect("check: every XML is gathered, one folder per shard", len(merged) == 21)
            with open(os.path.join(out, ROBO_RESULTS, "results-summary.json"), encoding="utf-8") as f:
                data = json.load(f)
            expect("check: the Roborazzi counts add up", data["summary"] == {"total": 30, "changed": 6, "added": 0}
                   and len(data["results"]) == 3)
            expect("check: a class that left no result is seen", run("lost", lose="com.x.T07Test")[0] == 1)
            expect("check: a class run in two shards is seen", run("twice", twice="com.x.T03Test")[0] == 1)
            expect("check: a red test is seen", run("red", red="com.x.T11Test")[0] == 1)
            real_stdout_2, sys.stdout = sys.stdout, io.StringIO()
            try:
                model_code = run("model-red", model_red=True)[0]
            finally:
                model_out, sys.stdout = sys.stdout.getvalue(), real_stdout_2
            expect("check: a red test of :project-model:test (shard 1) is counted and named (CI 658, 708, 715, 717, 839)",
                   model_code == 1 and "1 rouge(s)" in model_out and "ROUGE com.m.ModelTest#last (shard 1/3)" in model_out)
            expect("check: a missing shard is seen", run("drop", drop_shard=2)[0] == 1)
            expect("check: shards that saw different classes are seen", run("stray", stray="com.x.NewTest")[0] == 1)
            expect("check: a skipped test outside the known list is refused",
                   run("skip-new", skips={"com.x.T05Test": 1})[0] == 1)
            expect("check: more assumption skips in a known class pass (a new screenshot of a shared base)",
                   run("skip-more", skips={"com.x.T05Test": 2}, known={"com.x.T05Test": 1})[0] == 0)
            expect("check: a new @Ignore in a known class is refused",
                   run("ignore-new", skips={"com.x.T05Test": 1}, ignores={"com.x.T05Test": 1},
                       known={"com.x.T05Test": 2})[0] == 1)
            expect("check: a known @Ignore passes",
                   run("ignore-known", ignores={"com.x.T05Test": 1}, known={"com.x.T05Test": 1},
                       known_ignored={"com.x.T05Test": 1})[0] == 0)
            # CI 1162: under org.gradle.test-retry the XML loses the assumption's message (<skipped/> bare), so the
            # @Ignore count comes from the test sources (--ignores-from-source), never from a bare <skipped/>.
            src = os.path.join(tmp, "src")
            os.makedirs(os.path.join(src, "com", "x"))
            t05 = os.path.join(src, "com", "x", "T05Test.kt")
            with open(t05, "w", encoding="utf-8") as f:
                f.write("package com.x\nclass T05Test {\n    @Test fun a() { assumeTrue(false) }\n}\n")
            expect("check: under test-retry, bare assumption skips of a known class pass (CI 1162)",
                   run("retry-assume", ignores={"com.x.T05Test": 2}, known={"com.x.T05Test": 2}, src=src)[0] == 0)
            with open(t05, "w", encoding="utf-8") as f:
                f.write("package com.x\nclass T05Test {\n    @Ignore(\"x\")\n    @Test fun a() {}\n}\n")
            expect("check: under test-retry, a new @Ignore in the source is refused",
                   run("retry-ignore", ignores={"com.x.T05Test": 2}, known={"com.x.T05Test": 2}, src=src)[0] == 1)
            expect("check: under test-retry, a known @Ignore in the source passes",
                   run("retry-ignore-known", ignores={"com.x.T05Test": 2}, known={"com.x.T05Test": 2},
                       known_ignored={"com.x.T05Test": 1}, src=src)[0] == 0)
            os.remove(t05)
            with open(os.path.join(src, "com", "x", "Shared.kt"), "w", encoding="utf-8") as f:
                f.write("package com.x\nimport org.junit.Ignore as Off\n\nclass T04Test {\n    @Test @Ignore fun a() {}\n}\n\n"
                        "@RunWith(X::class)\nclass T05Test {\n    @Test fun a() {}\n    // @Ignore\n    @Test @Off fun b() {}\n}\n")
            expect("check: under test-retry, an @Ignore after another annotation, in a file named otherwise, is refused",
                   run("retry-ignore-shared", ignores={"com.x.T05Test": 2}, known={"com.x.T05Test": 2}, src=src)[0] == 1)
            expect("check: under test-retry, the @Ignore of another class of the same file is not counted",
                   run("retry-ignore-shared-known", ignores={"com.x.T05Test": 2}, known={"com.x.T05Test": 2},
                       known_ignored={"com.x.T05Test": 1}, src=src)[0] == 0)
            expect("check: under test-retry, a class whose source is not found falls back to the XML count",
                   run("retry-no-source", ignores={"com.x.T06Test": 1}, known={"com.x.T06Test": 1}, src=src)[0] == 1)
            with open(os.path.join(src, "com", "x", "Shared.kt"), "w", encoding="utf-8") as f:
                f.write("package com.x\n\nclass T04Test {\n    @Test fun a() {}\n}\n\n@Ignore\n/** Why. */\n@Config(\n    sdk = [33]\n)\n"
                        "class T05Test {\n    @Test fun a() {}\n    @Test fun b() {}\n}\n")
            expect("check: under test-retry, a class @Ignore above a KDoc and a multi-line annotation is refused",
                   run("retry-ignore-class", ignores={"com.x.T05Test": 2}, known={"com.x.T05Test": 2},
                       known_ignored={"com.x.T05Test": 1}, src=src)[0] == 1)
            expect("check: a known skip passes", run("skip-known", skips={"com.x.T05Test": 1},
                                                     known={"com.x.T05Test": 1})[0] == 0)
        finally:
            sys.stdout = real_stdout
            devnull.close()
            if summary_env is not None:
                os.environ["GITHUB_STEP_SUMMARY"] = summary_env
    with tempfile.TemporaryDirectory() as kt:
        os.makedirs(os.path.join(kt, "p"))
        with open(os.path.join(kt, "p", "Seats.kt"), "w", encoding="utf-8") as f:
            f.write("package com.y\n"
                    "abstract class HumanTester(private val seat: String)\n"
                    "class Direct : HumanTester(\"a\")\n"
                    "class WithParams(private val n: Int = f(1)) : HumanTester(\"b\")\n"
                    "class Split(private val n: Int) :\n    HumanTester(\"c\")\n"
                    "abstract class Shots(seat: String) : HumanTester(seat)\n"
                    "class Indirect : Shots(\"d\")\n"
                    "// class Commented : HumanTester(\"e\")\n"
                    "/* class Blocked : HumanTester(\"f\") */\n"
                    "class Other : Base(\"g\")\n")
        expect("known skips: the seat scan sees direct, parameterised, split and indirect seats, not abstract, "
               "commented or foreign classes",
               seat_classes(kt) == {"com.y.Direct", "com.y.WithParams", "com.y.Split", "com.y.Indirect"})
    seats = seat_classes()
    expect("known skips: the seat scan finds the seats of app/src/test", len(seats) >= 4)
    missing = sorted(seats - set(KNOWN_SKIPS))
    expect(f"known skips: every seat (concrete HumanTester) is in KNOWN_SKIPS, missing: {', '.join(missing)}",
           not missing)
    good = f"tests:\n    steps:\n      - run: {VERSION_LINE}\n      - run: ./gradlew x\n"
    expect("policy: the version set by the shared line passes", not version_code_problems([good]))
    expect("policy: the bare run number is refused",
           version_code_problems(["tests:\n    env:\n      VERSION_CODE: ${{ github.run_number }}\n"]))
    expect("policy: another offset is refused", version_code_problems(
        [good + '      - run: echo "VERSION_CODE=$((GITHUB_RUN_NUMBER + 99))" >> "$GITHUB_ENV"\n']))
    expect("policy: a job naming the version without setting it is refused",
           version_code_problems(["smoke:\n    steps:\n      - run: echo ${VERSION_CODE}\n"]))
    expect("policy: the version set after the build is refused", version_code_problems(
        [f"apk:\n    steps:\n      - run: ./gradlew x\n      - run: {VERSION_LINE}\n"]))
    # chemin (lot « file lente »): the critical path, the queue of two CIs on the runners, the median of past runs.
    graph3 = [("a", 2.0, []), ("b", 10.0, ["a"]), ("c", 4.0, ["a"]), ("d", 1.0, ["b", "c"])]
    expect("chemin: alone, the critical path", abs(simulate(graph3)[0] - 13.0) < 1e-6)
    expect("chemin: one runner, every job one after the other", abs(simulate(graph3, slots=1)[0] - 17.0) < 1e-6)
    expect("chemin: two CIs on two runners wait for each other", max(simulate(graph3, cis=2, slots=2)) > 13.0 + 1e-6)
    expect("chemin: two CIs far apart do not", simulate(graph3, cis=2, gap=20.0, slots=2) == [13.0, 13.0])
    with tempfile.TemporaryDirectory() as tmp:
        for i, sec in enumerate((1.0, 9.0, 2.0)):
            xml(os.path.join(tmp, f"run{i}", "tests-shard-1", XML_DIR), "com.x.MedTest")
            with open(os.path.join(tmp, f"run{i}", "tests-shard-1", XML_DIR, "TEST-com.x.MedTest.xml"), "r+") as f:
                body = f.read().replace('time="1.5"', f'time="{sec}"')
                f.seek(0), f.write(body), f.truncate()
        xml(os.path.join(tmp, "run0", "tests-shard-1", MODEL_XML_DIR), "com.x.ModelTest")
        xml(os.path.join(tmp, "run2", "unit-test-reports", "shard-1"), "com.x.MedTest")  # a red run's merged copy
        out = os.path.join(tmp, "d.tsv")
        with contextlib.redirect_stdout(io.StringIO()):
            cmd_durations(argparse.Namespace(xml_dir=[os.path.join(tmp, f"run{i}") for i in range(3)], out=out))
        got = read_durations(out)
        expect("durations: the median of the runs", got.get("com.x.MedTest") == 2.0)
        expect("durations: :project-model:test left out", "com.x.ModelTest" not in got)
        expect("durations: a red run's merged report not counted twice", got.get("com.x.MedTest") == 2.0)
    for label in fails:
        print(f"FAIL {label}")
    print(f"shards selftest: {'OK' if not fails else f'{len(fails)} failure(s)'}")
    return 1 if fails else 0


# CLAUDE.md (Livraison): versionCode = CI run number + 100, never below a published Release (lot L03, REV-4: the
# « quick » job computes it once, output « version_code »). Every job that builds or names the version sets it with
# this one shell line, the same everywhere (tour 11, G7).
VERSION_LINE = 'echo "VERSION_CODE=${{ needs.quick.outputs.version_code }}" >> "$GITHUB_ENV"'
VERSION_JOBS = ("tests", "sound", "live", "reels", "apk", "publish")


def version_code_problems(jobs):
    problems = []
    for j in jobs:
        jid = j.split(":", 1)[0]
        for line in re.findall(r"(?m)^\s*VERSION_CODE:.*$", j):
            problems.append(f"job « {jid} » sets « {line.strip()} »: the version is the run number + 100, "
                            f"set by the step « {VERSION_LINE} »")
        for line in re.findall(r"(?m)^.*VERSION_CODE=.*$", j):
            if line.strip().removeprefix("- ").removeprefix("run: ") != VERSION_LINE:
                problems.append(f"job « {jid} » sets the version another way: « {line.strip()} »")
        sets = VERSION_LINE in j
        if (jid in VERSION_JOBS or "${VERSION_CODE}" in j) and not sets:
            problems.append(f"job « {jid} » builds or names the version without « {VERSION_LINE} »")
        elif sets and j.index(VERSION_LINE) > min((j.index(k) for k in ("./gradlew", "${VERSION_CODE}") if k in j),
                                                  default=len(j)):
            problems.append(f"job « {jid} » sets the version after it is used")
    return problems


# Tour 11, B11: the song bench took 35 to 36 minutes for five styles in one job (runs 46689808173, 46686807522; about
# 6 minutes a style after an 8-minute build). Each job runs SONG_STYLES_MAX styles at most: more styles, more jobs.
SONG_STYLES_MAX = 2
TARGET_MIN = 30  # minutes: the aim of every job (CLAUDE.md « CI rapide »); POLICY_MAX is the hard limit


def song_bench_problems(jobs):
    problems = []
    for j in jobs:
        jid = j.split(":", 1)[0]
        for m in re.finditer(r"song-bench\.sh\b[^\n]*?--styles\s+(\$\{\{[^}]*\}\}|\S+)", j):
            arg = m.group(1)
            if "matrix.styles" in arg:
                mm = re.search(r"(?m)^\s+styles:\s*\[(.*)\]\s*$", j)
                entries = re.findall(r'"([^"]*)"', mm.group(1)) if mm else []
                if not entries:
                    problems.append(f"job « {jid} »: song bench on matrix.styles without a matrix « styles: [\"a,b\", ...] »")
            else:
                entries = [arg]
            for e in entries:
                n = len([x for x in e.split(",") if x])
                if n > SONG_STYLES_MAX:
                    problems.append(f"job « {jid} »: song bench on {n} styles in one job ({e}; at most {SONG_STYLES_MAX}, "
                                    f"about 6 minutes each): split them over a matrix")
    return problems


def job_minutes(j):
    from datetime import datetime
    if not j.get("started_at") or not j.get("completed_at") or j.get("conclusion") in ("skipped", "cancelled"):
        return None
    t = lambda x: datetime.strptime(x, "%Y-%m-%dT%H:%M:%SZ")
    return (t(j["completed_at"]) - t(j["started_at"])).total_seconds() / 60


def fetch_runs(repo, n):
    """The last n finished CI runs that were not cancelled (GitHub REST API through gh), with their jobs."""
    def gh(path):
        return json.loads(subprocess.run(["gh", "api", path], capture_output=True, text=True, check=True).stdout)
    out = []
    page = gh(f"repos/{repo}/actions/workflows/ci.yml/runs?status=completed&per_page=50")
    for r in page.get("workflow_runs", []):
        if r.get("conclusion") in ("success", "failure"):
            jobs = gh(f"repos/{repo}/actions/runs/{r['id']}/jobs?per_page=100").get("jobs", [])
            out.append({"run": r.get("run_number"), "id": r["id"], "branch": r.get("head_branch"), "jobs": jobs})
            if len(out) == n:
                break
    return out


def cmd_mesure(args):
    """B11: every job of the last N finished CIs (not cancelled) under TARGET_MIN minutes. --from DIR reads saved
    runs ({"run": n, "jobs": [...]} per *.json file, the jobs of GitHub's API) instead of asking GitHub."""
    if args.from_dir:
        runs = [json.load(open(os.path.join(args.from_dir, f), encoding="utf-8"))
                for f in sorted(os.listdir(args.from_dir)) if f.endswith(".json")][:args.runs]
    else:
        try:
            runs = fetch_runs(args.repo, args.runs)
        except (OSError, subprocess.SubprocessError, ValueError) as e:
            print(f"mesure : GitHub injoignable ({e})", file=sys.stderr)
            return 2
    if len(runs) < args.runs:
        print(f"mesure : {len(runs)} CI finie(s) trouvée(s), il en faut {args.runs}", file=sys.stderr)
        return 2
    worst, over = {}, []
    for r in runs:
        for j in r["jobs"]:
            m = job_minutes(j)
            if m is None:
                continue
            worst[j["name"]] = max(worst.get(j["name"], 0), m)
            if m >= TARGET_MIN:
                over.append(f"CI {r.get('run')} : « {j['name']} » {m:.0f} min (but : moins de {TARGET_MIN})")
    for name, m in sorted(worst.items(), key=lambda kv: -kv[1]):
        print(f"{m:5.1f} min  {name}")
    for o in over:
        print("TROP LONG " + o)
    print(f"mesure : {len(runs)} CI ({', '.join(str(r.get('run')) for r in runs)}), {len(worst)} jobs, "
          f"le plus long {max(worst.values(), default=0):.0f} min : {'OK' if not over else 'TROP LONG'}")
    return 1 if over else 0


# Lot « file lente » (2026-12-15): how long a complete CI lasts, from the workflow's graph and the jobs' real durations.
# A complete CI ran 23.6 and 27 minutes alone (runs 1165, 1167, 1171) but 40.8 and 68.5 when another complete CI ran
# at the same time (1169, 1166: jobs started up to 19 and 42 minutes late): GitHub runs SLOTS jobs of the account at
# once, a complete CI is 23 jobs and about 300 job-minutes.
SLOTS = 20  # concurrent jobs of a GitHub account on the free plan
# A shard's set-up (checkout, JDK, Gradle, compiling the tests, uploads) beside its tests: the median of job minutes
# less the seconds of its JUnit XML, run 1171 (from 4.4 to 7.2, median 6.2).
SHARD_SETUP_MIN = 6.2


def workflow_graph(workflow):
    """[(job id, regex of its run name, needs, matrix size)] of the workflow, in its order."""
    text = open(workflow, encoding="utf-8").read()
    body = text.split("\njobs:\n", 1)[1] if "\njobs:\n" in text else ""
    out = []
    for j in re.split(r"(?m)^  (?=[A-Za-z_][\w-]*:\s*$)", body)[1:]:
        jid = j.split(":", 1)[0]
        m = re.search(r"(?m)^    name:\s*(.+?)\s*$", j)
        name = m.group(1) if m else jid
        rx = "^" + ".+".join(re.escape(part) for part in re.split(r"\$\{\{.*?\}\}", name)) + "$"
        m = re.search(r"(?m)^    needs:\s*(.+)$", j)
        needs = re.findall(r"[\w-]+", m.group(1)) if m else []
        m = re.search(r"(?m)^        \w+:\s*\[(.+)\]\s*$", j)
        size = len(re.findall(r"\d+|\"[^\"]*\"", m.group(1))) if m and "strategy:" in j else 1
        out.append((jid, rx, needs, size))
    return out


def simulate(jobs, cis=1, gap=0.0, slots=SLOTS):
    """List scheduling of `cis` copies of a CI started `gap` minutes apart on `slots` runners: a job starts when its
    needs are done and a runner is free, first come first served. jobs: [(key, minutes, [keys it needs])].
    Returns each copy's wall minutes (its last job's end less its start)."""
    order = {key: i for i, (key, _m, _n) in enumerate(jobs)}
    todo = {(c, key): (m, needs) for c in range(cis) for key, m, needs in jobs}
    done, running, t = {}, [], 0.0
    while todo or running:
        ready = []
        for (c, key), (m, needs) in todo.items():
            if c * gap <= t + 1e-9 and all((c, n) in done for n in needs):
                ready.append((max([c * gap] + [done[(c, n)] for n in needs]), c, order[key], key))
        for _r, c, _o, key in sorted(ready)[:max(0, slots - len(running))]:
            running.append((t + todo.pop((c, key))[0], c, key))
        if not running:
            t = min(c * gap for c, _k in todo)
            continue
        t = min(min(e for e, _c, _k in running), min([c * gap for c, _k in todo if c * gap > t] or [float("inf")]))
        for e, c, key in [r for r in running if r[0] <= t + 1e-9]:
            running.remove((e, c, key))
            done[(c, key)] = e
    return [max(done[(c, key)] for key, _m, _n in jobs) - c * gap for c in range(cis)]


def ci_jobs(graph, runs, durations, n_shards=None):
    """The jobs of one complete CI for simulate(): every job of the graph at the median of its real minutes in `runs`,
    the test shards modelled (SHARD_SETUP_MIN + the split's load on `durations`). Returns (jobs, shard loads, unknown)."""
    seen = {}
    for r in runs:
        for j in r["jobs"]:
            m = job_minutes(j)
            if m is not None:
                seen.setdefault(j["name"], []).append(m)
    jobs, loads, unknown = [], [], []
    for jid, rx, needs, size in graph:
        if jid == "tests":
            n = n_shards or size
            _shards, loads = split(list(durations), durations, n)
            keys = [f"tests/{k + 1}" for k in range(n)]
            jobs += [(key, SHARD_SETUP_MIN + load / 60, needs) for key, load in zip(keys, loads)]
            continue
        names = sorted(name for name in seen if re.match(rx, name))
        if not names:
            unknown.append(jid)
        for i, name in enumerate(names or [jid]):
            jobs.append((jid if len(names) <= 1 else f"{jid}/{i + 1}", median(seen.get(name, [0.0])), needs))
    groups = {}
    for key, _m, _n in jobs:
        groups.setdefault(key.split("/", 1)[0], []).append(key)
    jobs = [(key, m, [k for n in needs for k in groups.get(n, [])]) for key, m, needs in jobs]
    return jobs, loads, unknown


def cmd_chemin(args):
    """The critical path of a complete CI (it alone on the runners) must stay under TARGET_MIN minutes; also printed:
    two complete CIs started together, the queue measured on 2026-12-15 (not refused here: the runners are GitHub's)."""
    if args.from_dir:
        runs = [json.load(open(os.path.join(args.from_dir, f), encoding="utf-8"))
                for f in sorted(os.listdir(args.from_dir)) if f.endswith(".json")]
    else:
        try:
            runs = [r for r in fetch_runs(args.repo, args.runs * 3) if all(j.get("conclusion") == "success"
                                                                          for j in r["jobs"])][:args.runs]
        except (OSError, subprocess.SubprocessError, ValueError) as e:
            print(f"chemin : GitHub injoignable ({e})", file=sys.stderr)
            return 2
    graph = workflow_graph(args.workflow)
    durations = read_durations(args.durations)
    jobs, loads, unknown = ci_jobs(graph, runs, durations)
    for key, m, _n in sorted(jobs, key=lambda j: -j[1])[:12]:
        print(f"{m:5.1f} min  {key}")
    print("charge des lots (min de tests) : " + " ".join(f"{x / 60:.1f}" for x in loads))
    for jid in unknown:
        print(f"INCONNU job « {jid} » absent des CI lues (compté 0 min)")
    alone = simulate(jobs)[0]
    two = max(simulate(jobs, cis=2, gap=args.ecart))
    print(f"chemin : CI complète seule {alone:.1f} min (but : moins de {TARGET_MIN}) : "
          f"{'OK' if alone < TARGET_MIN else 'TROP LONG'}")
    print(f"file : deux CI complètes lancées à {args.ecart:g} min d'écart, la plus lente {two:.1f} min "
          f"({SLOTS} jobs à la fois chez GitHub) : {'OK' if two < TARGET_MIN else 'PAS VERT'}")
    return 1 if alone >= TARGET_MIN or unknown else 0


# Lot « file-rapide » (Réglage 5 of docs/REGLES-CHEF.md; Benjamin, 2026-12-14: « je fais cet audit toutes les semaines
# et ça redevient lent »). The three ways the queue grew slow again, each refused here for good:
#   - the job every other job waits for grew (10 s in November, 338 s on 2026-12-14): it is seconds, and it holds no
#     bench test, no pre-flight and no Gradle (they are the job « outils », beside the long jobs);
#   - a long job waiting for the bench tests: only « publish » does;
#   - fewer shards for the app's tests (20 minutes of tests in each of six on 2026-12-14).
QUICK_MAX = 5
QUICK_FORBIDDEN = ("pre-vol.sh", "controles-rapides.sh", "gradlew", "scripts/bench/test_", "scripts/ci/test_")
SHARDS_MIN = 9


def queue_problems(jobs):
    problems = []
    by_id = {j.split(":", 1)[0]: j for j in jobs}
    quick = by_id.get("quick")
    if quick is None:
        problems.append("no job « quick »: every long job reads the run's scope from it")
    else:
        m = re.search(r"(?m)^    timeout-minutes:\s*(\d+)\s*$", quick)
        if m and int(m.group(1)) > QUICK_MAX:
            problems.append(f"job « quick » may run {m.group(1)} minutes (limit {QUICK_MAX}): every job waits for it, "
                            f"a check of more than seconds goes to the job « outils »")
        for word in QUICK_FORBIDDEN:
            for line in quick.splitlines():
                if word in line and not line.lstrip().startswith("#"):
                    problems.append(f"job « quick » runs « {line.strip()} »: every job waits for it, bench tests, "
                                    f"pre-flight and Gradle go to the job « outils »")
    if "outils" not in by_id:
        problems.append("no job « outils »: the bench tests and the pre-flight run beside the long jobs")
    for jid, j in by_id.items():
        m = re.search(r"(?m)^    needs:\s*(.+)$", j)
        needs = re.findall(r"[\w-]+", m.group(1)) if m else []
        if "outils" in needs and jid != "publish":
            problems.append(f"job « {jid} » waits for the job « outils »: only « publish » does (minutes lost on "
                            f"every run)")
    return problems


def cmd_policy(args):
    """The permanent rule (Benjamin, 2026-11-24: fast CI, many checks side by side, for the rest of the project):
    every job of the workflow has a time limit of POLICY_MAX minutes at most, the unit tests stay a matrix of shards,
    and the shard counts written in the workflow agree. A job that grows past the limit is split, not given more time.
    Since the lot « file-rapide »: queue_problems() above."""
    text = open(args.workflow, encoding="utf-8").read()
    body = text.split("\njobs:\n", 1)[1] if "\njobs:\n" in text else ""
    jobs = re.split(r"(?m)^  (?=[A-Za-z_][\w-]*:\s*$)", body)[1:]
    problems = []
    if not jobs:
        problems.append("no job found")
    for j in jobs:
        jid = j.split(":", 1)[0]
        m = re.search(r"(?m)^    timeout-minutes:\s*(\d+)\s*$", j)
        if not m:
            problems.append(f"job « {jid} » has no timeout-minutes")
        elif int(m.group(1)) > POLICY_MAX:
            problems.append(f"job « {jid} » may run {m.group(1)} minutes (limit {POLICY_MAX}): split it instead")
    tests = next((j for j in jobs if j.startswith("tests:")), "")
    m = re.search(r"(?m)^        shard:\s*\[([\d, ]+)\]", tests)
    n = len(m.group(1).split(",")) if m else 0
    if n < 2:
        problems.append("the unit tests are not a matrix of shards (job « tests », matrix.shard)")
    else:
        counts = set(re.findall(r"matrix\.shard \}\}/(\d+)", text)) | set(re.findall(r"--shards (\d+)", text))
        if counts != {str(n)}:
            problems.append(f"shard counts disagree: matrix has {n}, the workflow writes {sorted(counts)}")
        if n < SHARDS_MIN:
            problems.append(f"{n} shards for the unit tests (at least {SHARDS_MIN}): a shard that grows is split, "
                            f"shards are never merged back")
    problems += queue_problems(jobs)
    problems += version_code_problems(jobs)
    problems += song_bench_problems(jobs)
    for pr in problems:
        print(f"PROBLEME {pr}")
    print(f"ci policy: {len(jobs)} jobs, {n} shards, limit {POLICY_MAX} min: {'OK' if not problems else 'REFUSED'}")
    return 1 if problems else 0


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = parser.add_subparsers(dest="cmd", required=True)
    p = sub.add_parser("durations")
    p.add_argument("xml_dir", nargs="+", help="one folder per past run (searched recursively)")
    p.add_argument("--out", default=os.path.join(os.path.dirname(os.path.abspath(__file__)), "test-durations.tsv"))
    p.set_defaults(func=cmd_durations)
    p = sub.add_parser("plan")
    p.add_argument("--classes-dir", required=True)
    p.add_argument("--shard", required=True)
    p.add_argument("--out", required=True)
    p.add_argument("--durations", default=os.path.join(os.path.dirname(os.path.abspath(__file__)), "test-durations.tsv"))
    p.set_defaults(func=cmd_plan)
    p = sub.add_parser("check")
    p.add_argument("dir")
    p.add_argument("--shards", type=int, required=True)
    p.add_argument("--merge-into")
    p.add_argument("--ignores-from-source", action="append",
                   help="test source root: count @Ignore there, not in the XML (runs with -Ptest.retry)")
    p.set_defaults(func=cmd_check)
    p = sub.add_parser("policy")
    p.add_argument("workflow", nargs="?", default=os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", ".github", "workflows", "ci.yml"))
    p.set_defaults(func=cmd_policy)
    p = sub.add_parser("mesure")
    p.add_argument("--runs", type=int, default=3)
    p.add_argument("--repo", default="benjaminpaquot123-netizen/pocket-studio")
    p.add_argument("--from", dest="from_dir")
    p.set_defaults(func=cmd_mesure)
    p = sub.add_parser("chemin")
    p.add_argument("--runs", type=int, default=3)
    p.add_argument("--repo", default="benjaminpaquot123-netizen/pocket-studio")
    p.add_argument("--from", dest="from_dir", help="saved runs, one {\"run\": n, \"jobs\": [...]} per *.json")
    p.add_argument("--ecart", type=float, default=0.0, help="minutes between the two CIs of the queue line")
    p.add_argument("--workflow", default=os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", ".github", "workflows", "ci.yml"))
    p.add_argument("--durations", default=os.path.join(os.path.dirname(os.path.abspath(__file__)), "test-durations.tsv"))
    p.set_defaults(func=cmd_chemin)
    p = sub.add_parser("selftest")
    p.set_defaults(func=cmd_selftest)
    args = parser.parse_args()
    return args.func(args)


if __name__ == "__main__":
    sys.exit(main())
