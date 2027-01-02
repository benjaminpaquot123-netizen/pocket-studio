# Lot COQUILLE-7

Branch: `eq/lot-coquille-7`. Red tests: commits f7b08f8d (SEA-39) and 9d80874e (rests a and b).

| Defect | State | Proof |
|---|---|---|
| SEA-39 Guide / tuto card on Mix | done: when the page gets shorter (the Guide or the tuto card opens), the simple faders, the Pro faders and the fabrication's « Annuler » scroll back above it. This does not happen while the tuto drives the screen | `Coquille7GuideOnMixTest` (4 tests) |
| SONS-68 rolls help | already done (green with no change): every language names ×2, ×3, ×4, the same as the tool's cycle | `Coquille7RollsHelpTest` |
| Rest a of COQUILLE-6: ask again after an undo | done: the hand-tuned sounds of a track are remembered (up to 32), so an undo that brings back a tuning that is not kept makes a kept sound ask again (synth and Plaits). One drag of one knob counts as one tuning, so a long drag does not push out the earlier ones | `Coquille7KeptSoundsTest` (5 tests) |
| Rest b of COQUILLE-6: « Remplacer » on rename can be undone | done: the « Son renommé » notice offers « Annuler », and the replaced sound comes back | `Coquille7KeptSoundsTest.aRenameThatReplacesCanBeUndone` |

Notes
- No behaviour of an older test changes. `Coquille6KeptSoundsTest` stays green as it is.
- No new text: the « Annuler » is the existing favorite-undo button of the notice.
- Fresh review: nothing serious. Point 1, a long drag evicting earlier tunings, is fixed (red 5ff6efbd then green). Two minor points are left for later: the favourite-undo snapshot can be stale if another favourite changes while the « Son renommé » notice is up (the same as delete, not new); and any page shrink (rotation, keyboard) also brings the faders back into view.
- Replayed green: Coquille7*, Coquille6*, Coquille5*, Tour7Guide2LookTest and Coquille2SeatTest. `scripts/bench/garde-transverse.sh`: VERT (14 classes, 550 tests).
