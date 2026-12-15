# Tour 9, lot CODE-REMIX-1215 (lots 2, 3b, 4 and 5 of docs/audits/ultra/AUDIT-REMIX-1215.md § 4)

- A2: the cut screen's shelf is the phone's workshop shelf (`StemBoardActions.cutShelf()` into `CutModel`); opening shelves nothing, every send shelves. Reason: a second song wiped the first one's pieces. Back: give `CutModel` its own list again.
- A8: « Découper ce que je veux » on a song that is not the project's opens a cut of its own (`RhythmViewModel.cutApart`); the project's song is untouched. Reason: the silent import changed the user's song. Back: `useSong(asSource = true)` in AppRoot.
- A9: a kept piece stores `setId`, `start`, `end` and `origin` in `MySound`; old sounds without `setId` keep their full name. Back: drop the fields (they are optional in the JSON).
- P8: « Sur une piste » says the song's bar, then the part's name (the audit said « Partie 1, mesure 5 »), like Remix's placing; a message with « Voir » stays 10 s in the cut screen (4 s without a button). Back: the old text in StemBoardRouter.
- W5: « Garder » leaves the cut screen and the board: every cut piece is already in the workshop. To be confirmed by the chief. Back: one button line per screen (`StemDestination.Mine` is still in the code).
- W6-W11: the workshop's dock reuses the Live's 16 pads and the song's parts; use marks are written at send time (a pad replaced elsewhere does not clear them). Back: drop `WorkshopDock`.
- X3: the « Mes bouts » button sits bottom right of the song tab in Simple and Pro, only when the workshop holds a piece; `LocalFloatingRoom` (72 dp) lifts the timeline's zoom buttons and lengthens the Simple page so nothing hides under it. Back: drop `MyPiecesHost` from SessionScreen and TimelineScreen.
- X7: a piece's colour is copied where it is put (`LiveClip`, `RemixCell`, `AudioClip` `color`, 0 = none); a colour chosen by hand for a track wins. Back: ignore the field.
- Dock « Sur un pad »: `Icons.Filled.GridView`, the cut screen's icon for the same word (BenchSelfTest refused `Dialpad`, which has no shape). Back: none needed.
