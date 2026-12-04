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
