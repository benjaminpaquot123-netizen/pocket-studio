# Tour 9, tuto fix 0.22.1: fresh review

Reviewer: a new sub-agent that did not write the code. Scope: `git diff 4f8532f24...e9100761c -- app/src/main project-model/src/main`, with `docs/decisions/tour-9-tuto-fix-0.22.1*.md` as context. Branch `eq/tuto-fix-0.22.1-rev`.

## Serious, fixed

1. **A note step could never be done again once another part held other notes on its track** (regression from U6, `notesExact`).
   - Cause: `Notes.done` laid the notes of every part together (`notesOf`), then refused any note that is not in the line. So the Drop 2's moved bass, a pad in the Break, or any note edited in another part counted as « wrong notes ».
   - What the user saw: going back to that step (« Précédent », or a tap on the end card's map) unticked it through `TutoPlay.takenBack`. It then stayed unticked, so the end showed no « Bravo ».
   - Fix: `Notes.done` judges each part on its own (`sceneNotes`, the live notes for the part shown). It falls back to the track's notes when no part holds any. A wrong note beside the line in its own part is still refused.
   - Test: `project-model/src/test/kotlin/com/pocketstudio/model/tuto/Tour9TutoNotesExactOtherPartTest.kt`, covering every notes step of every course.
     - Red: 300+ steps were not done or were unticked (commit `rouge:`).
     - Green: commit `vert:`.
   - Targeted runs, all green:
     - `:project-model:test --tests 'com.pocketstudio.model.tuto.*'` (87 classes);
     - `--tests 'com.pocketstudio.model.i18n.*'`, before the fix;
     - `:app:testDebugUnitTest --tests 'com.pocketstudio.app.tuto.Tour9Tuto*' --tests '...TutoLot5ControllerTest'` (40 classes).

## Noted, not fixed (not serious)

- **`tutoWithoutAcid` (AppSpaces).** It calls `viewModel()` only while `TutoHints.active`. That is a conditional composable call, stable in practice because the flag does not flip within one composition, but fragile. A later clean-up could hoist the call.
- **`takenBack` while a step is shown.** It also unticks the step when the user adds a wrong note beside the dotted ones. This is intended (the step really is no longer exact), but the panel then reads « à faire » again with no word on why.
- **Notes-left count.** It now counts every note of the line (`left.size`), not only the first bars. The new tests cover it.
- **PianoRoll `keepStill`.** While the tuto waits for a dotted note, a tap on an already written note writes the dotted one instead of selecting the note. That is what the tuto wants, but a user who wanted to select that note has to finish the step first.
- **`TutoKind.Notes.mine` and the Sub checks.** They still read every part laid together (`notesOf`). That is harmless for them (count and `notesMatch` only, no exactness), so they were left as they are.
- **Looked at, no issue found:**
  - the SongMap indices;
  - EndCard's pinned buttons;
  - the reveal cancel in AppRoot;
  - the N2 message;
  - the ShareSongUi logging;
  - the PlaitsPanel drums fold and `revealFrom`;
  - the four new PlainWords terms (keys checked by the i18n tests);
  - the MixerScreen whole title;
  - the RhythmScreen swing spot column, and `shareReady` before `trySend`;
  - SessionScreen: help, clock and chords under the Add row, and `roomAbove` 72.dp;
  - the PianoRoll fold-at-step-begin (`rememberSaveable`), `maxLines` 2, and the stacked layout from 1.3 font scale;
  - the knobs that SynthScreen's `toSound` reveals;
  - the Spaces accent bar removal.
- **i18n.** The tuto texts are keyed by the French text. `TutoCourseTest.everyTextHasItsTranslations` and `I18nCatalogTest` are green at the reviewed head.
- **Not run here:** the 200 % font and tablet screenshots (no Roborazzi run in this review). The layout changes were read in the code only.
