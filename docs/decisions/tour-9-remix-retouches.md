# Tour 9, lot REMIX-RETOUCHES (R1–R9 of docs/audits/ultra/AUDIT-REMIX-1215.md § 4)

- R1: in portrait the stem rows keep their 48 dp minimum and a reserved room for the stem's name; the weight no longer squeezes them under the Guide. Reason: at 640 dp in Pro with the Guide open, names were cut. Back: restore the weighted rows in StemBoardScreen.kt.
- R2: the action list of a chosen curve piece sits in a ScrollHintBox (fade + « ↓ N autres »). Reason: the last action was cut in two above the Guide. Back: plain Column in StemBoardScreen.kt.
- R3: the cut screen takes its stem colour from the board's `stemColor` (made internal), through `cutStemColor`. Reason: Voix and Batterie had two colours. Back: `cutStemColor` returns the old SoundLooks colours.
- R4: new piece palette (yellow, indigo, red, aqua, violet, cyan), away from the four track chips, neighbours always different. Back: the old PIECE_COLORS in CutWave.kt.
- R5: the whole piece tile plays/stops the piece (`cut_piece_play_N`); choosing is a 48 dp box in its corner, which keeps the tag `cut_piece_N`. Reason: the fiche (robot CMA-06 and old tests keep their meaning). Back: tile toggles again.
- R6: in tight « Phrases » mode a floating « ↓ N autres » chip (bottom right, scrolls to the next hidden piece) instead of ScrollHintBox. Reason: ScrollHintBox's strip under the list took the curve's bottom (RemixLeftThumbSeatTest a7 red); its internals are not public, so a small local counter. Back: drop `PiecesBelow`/`PiecesBelowChip` in CutScreen.kt.
- R7: a piece shows « <stem> <n> » (« Voix 1 », « Batterie 2 »), computed at display, nothing stored (real names come with lot 3). Back: show `i + 1` again.
- R9: « Ma bibliothèque » list un-nested from its NeonCard, the « À moi » badge moved into the subtitle, pencil above « Poser ». Reason: the hint was shown twice and a 30-letter name took 3 lines at 1.3. Back: restore MySoundsCard in LibraryScreen.kt.
- R8: not done, blocked: the gesture hint needs a new, shorter French text (and its translations) in i18n/*.json, outside the lot's files. Its red test is kept outside the repo, given to the chief.

## Reprise
R1–R7 and R9 green (targeted tests + 922-test neighbour run + transverse guard). R8 waits for a lot allowed to change the i18n catalogue: shorter hint such as « Glisse sur une courbe pour choisir. Deux doigts : zoom. » and `BoardHintOneLineTest` (one line at 1.0, two at 1.3).
