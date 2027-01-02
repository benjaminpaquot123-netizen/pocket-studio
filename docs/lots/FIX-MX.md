# FIX-MX : two red tests of CI 958 (paquet mx, 343a67028)

Correcteur, eq/fix-mx. No code change: both causes are outside the fiche's files.

## 1. SpacesTest#theSimpleModesKeyActionsAreShort — reproduced, cause proven, blocked
- Red locally on 343a67028 (alone, and in the full shard 1 replay: 1324 tests, only this one red).
- Cause: ui-components/src/main/java/com/pocketstudio/ui/LinkRow.kt, commit 20c86c96 (L18, REV-240):
  `padding(top = 6.dp, bottom = 6.dp)` on every LinkRow. « Mes pistes » rows are LinkRows: the Lead row
  (simple_track_inst:2) goes under the fold, a scroll is needed (3 gestures, budget 2).
- Proof: same padding removed → SpacesTest 9/9 green. Padding 2, 3 or 4 dp → still red: the page had no room
  to spare, any growth of the row breaks the budget.
- Not L25: synth/* changes do not touch the Simple song page (AppSpaces.kt SimpleTracksCard).
- Fix needs LinkRow.kt (REV-240 kept another way, e.g. the padding only when the words wrap) or
  ui/AppSpaces.kt (less height above « Mes pistes »): outside this lot's files.

## 2. ScenariosVraisEcransTest#theSongIsLeftWhilePlaying… — not reproduced
- Green: class alone; after ScenariosRemiseTest; the last 41 classes of shard 1 in CI order; the full shard 1
  (CI classes.txt, one JVM); with LinkRow padding 10 and 16 dp. Local time 4 s; CI 20.8 s (its 20 s wait ran out).
- CI trace: the model held both projects, loading=false, but only the open project's row had nodes.
- Not L23: StemStore/RemixViewModel are not on the « Mes projets » path (no caller in app/projects/).
- Reads as the known CI instability of this class (CORRECTIF-P4B): a rerun of the shard is the next measure.

# FIX-MX2 : SpacesTest fixed, REV-240 kept (LinkRow.kt)
- Option: the 6 dp margin above and below the words applies only when they need it, i.e. when the words
  wrap (max intrinsic width > the width given) or the font is enlarged (fontScale > 1). A one-line row keeps
  its 56 dp minimum, as before L18. Simplest option: one file, AppSpaces.kt (forbidden) untouched, and REV-240
  is about wrapped words, which keep their margin. On a phone, one-line title + subtitle already sit inside 56 dp.
- Measured (Robolectric, fake fonts): « Mes pistes » rows 84 → 72 dp; the Lead row top 568 dp, on screen.
- Tests: SpacesTest 9/9; LinkRowMarginTest 2/2 (new: a one-line row stays at 56 dp); LinkRowEverywhereTest and
  Tour6ExportsSaveLabelTest green.
- Roborazzi (targeted screens): 75 failures with the fix, 73 on the paquet head; the reds are the paquet's own
  (synth, record, mixer). Only new red: Tour9L6 smallPhone, an anti-aliasing diff on the scene menu « + A »
  button, not a LinkRow (its 411dp and ar variants are red on the base too). share_sheet: « Mes fichiers »
  wraps and keeps its margin, as wanted.
- Fresh review: nothing serious. Minor: an explicit `\n` is not seen as wrapping (no caller has one);
  autoSize text could measure its shrunk size; fontScale 1.05 already adds the margin.
