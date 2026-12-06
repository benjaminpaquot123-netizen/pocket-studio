# Tour 9, tuto fix 0.22.1-b: decisions

One line each: choice; reason; way back.

- T19 (share step never ticked): « Suivant » ticks a manual step, and a share export marks the share step (30 s export covered too); the step waited for a mark nothing gave; revert e30b36ba4 and 58e17ebe7.
- T3: the add buttons stay under the finger in a short view (kept in place, no reflow); a short view moved them under the touch; revert cde46b294.
- T6: a step naming a hit menu choice says the long press, in the course text of every language; the menu opens only on a long press; revert 1d7fd1d53.
- T23: a gap step with no target names no pad nor count; it named a pad that did not exist; revert f2dc8a04f.
- T25: the key sheet chips stay under the finger (no reflow on a touch); the chips moved as one was touched; revert f5cab5163.
- T27 + T22 (asked knobs out of sight): the sound button and the step scroll the asked knobs into view (Spotlight, SynthScreen, PlaitsPanel), one fix for both; same cause; revert 4f890127a.
- T9 (map cut under « Pourquoi ? »): the map of parts is pinned under the words in WordsRoom (MAP_ROOM) and adds its height to the room, instead of scrolling as the words' last line; on a map step the panel may take 85 % of the screen (like an opened reason) and the words keep 240 dp; a pinned child is measured whole before the words; revert the « vert: the map of parts » commit (map back in the words, `most` 290 dp).
- T12 (the tuto should go on by itself): not changed; owner's decision of 2026-10-28, the tuto never advances on its own; reopen only on a new owner decision.
- T1 (« Suivant » while the example plays said it was skipped): the skip note is shown only when nothing of the example was heard (playing, preparing, heard, or listened on this step); the note was meant for steps never listened to; revert the « vert: « Suivant » while the example plays » commit.
- T26 (way to the key): the key step's main button reads « Tonalité du morceau » instead of « Je le fais » (tag tuto_do kept), rather than opening the sheet on arrival; smaller, existing translated string, no sheet popping uninvited; revert the « vert: the key step says the way to the key » commit.
- Ch7 doIt notes (Pro, « Je le fais » erased written notes): see the report; doIt only emits a go and folds the panel, it writes nothing; covered by Tour9TutoDoItKeepsNotesTest.
