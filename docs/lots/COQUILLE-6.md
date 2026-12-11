# Lot COQUILLE-6

Branch: `eq/lot-coquille-6`. Red tests: commit 04f155da.

| Defect | State | Proof |
|---|---|---|
| SEA-22 Guide on Mon morceau / Structure | already done (green with no change) | `Coquille6GuideKeepsPageTest` |
| SEA-39 Guide / tuto card on Mix | blocked: `SimpleMix.kt` and `MixerScreen.kt` (outside the list). On a 780 dp phone the simple mix's faders end at 464 dp, which leaves 124 dp, less than the Guide's 200 dp minimum. The fabrication's « Annuler » lives in `MixerScreen.kt` | no test: the fix and its test belong to a lot that holds those two files |
| SEA-42 Pro: Mes projets at the thumb | done: a « Projets » button in the thumb bar's guide slot (Pro only) | `Coquille6ProjectsAtThumbProTest`, `Barre4ProjectsAtThumbTest` |
| DIALOG-83 kept sound overwrites unsaved settings | done: when a synth or Plaits was hand-tuned and not kept, the app asks « Tes réglages de ce son ne sont pas gardés. Les remplacer par … ? » | `Coquille6KeptSoundsTest` |
| DIALOG-90 name already taken | done: a dialog offers « Remplacer » and keeps the typed name in an editable field | `Coquille6KeptSoundsTest.aNameTakenOffersToReplaceAndKeepsWhatITyped` |

Notes
- Fixes to the test: Plaits param 0 is not a knob, so the test uses param 1 (harmonics). The test also waits 200 ms for the delayed `applyPlaits` preview, because otherwise it runs after the sink is reset (UnsatisfiedLinkError).
- New text is in the `coquille6` area and translated into the 14 languages.
