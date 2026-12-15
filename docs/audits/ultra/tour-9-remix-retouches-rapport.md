# Tour 9, lot REMIX-RETOUCHES : rapport (branche `eq/tour-9-remix-retouches`)

Branche depuis `ccr-80af1a1b-mn0wec` (734611fb). Fiche : `docs/audits/ultra/AUDIT-REMIX-1215.md` § 4, lot 1. Décisions : `docs/decisions/tour-9-remix-retouches.md`.

- R1, R2 (tableau des pistes, Pro, Guide ouvert) : rouge 4db5e86c, vert a6c7e120.
- R3 à R7 (découpe : couleurs, toucher, noms, « ↓ N autres ») et R9 (Ma bibliothèque) : rouge 53367107, vert f45c9bea.
- R8 : bloqué, il faut un texte neuf dans le catalogue i18n, hors des fichiers du lot.

corrige: R1 | gravité: moyen
corrige: R2 | gravité: moyen
corrige: R3 | gravité: moyen
corrige: R4 | gravité: moyen
corrige: R5 | gravité: moyen
corrige: R6 | gravité: moyen
corrige: R7 | gravité: moyen
corrige: R9 | gravité: moyen

tests: com.pocketstudio.app.remix.BoardNamesReadableTest com.pocketstudio.app.remix.BoardActionsVisibleTest com.pocketstudio.app.remix.StemColorsAgreeTest com.pocketstudio.app.remix.PieceColorsDistinctTest com.pocketstudio.app.remix.PieceTouchPlaysTest com.pocketstudio.app.remix.PiecesTwoRowsTest com.pocketstudio.app.remix.PieceShowsANameTest com.pocketstudio.app.library.LibraryHintOnceTest com.pocketstudio.app.remix.RemixLeftThumbSeatTest
fichiers: app/src/main/java/com/pocketstudio/app/remix/StemBoardScreen.kt app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt app/src/main/java/com/pocketstudio/app/remix/CutWave.kt app/src/main/java/com/pocketstudio/app/library/LibraryScreen.kt app/src/test/java/com/pocketstudio/app/remix/ app/src/test/java/com/pocketstudio/app/library/ app/screenshots/ docs/decisions/tour-9-remix-retouches.md docs/audits/ultra/tour-9-remix-retouches-rapport.md docs/audits/ultra/tour-9-remix-retouches-relecture.md

## Chemins

- chemin: Remix, tableau des pistes, Pro, Guide ouvert, 640 dp | test: BoardNamesReadableTest#atTheLargeText
- chemin: Remix, tableau, morceau de courbe choisi | test: BoardActionsVisibleTest#atTheLargeText
- chemin: Remix, tableau et découpe, couleurs des pistes | test: StemColorsAgreeTest#eachStemHasOneColour
- chemin: Remix, découpe, couleurs des bouts | test: PieceColorsDistinctTest#neighboursDiffer
- chemin: Remix, découpe, toucher un bout | test: PieceTouchPlaysTest#touchPlaysAndTheBoxChooses
- chemin: Remix, découpe, 8 bouts, page serrée | test: PiecesTwoRowsTest#atTheLargeText
- chemin: Remix, découpe, nom des bouts | test: PieceShowsANameTest#voice
- chemin: Ma bibliothèque, mes sons | test: LibraryHintOnceTest#atTheLargeText

Ce qui n'est pas vert : R8 (consigne de gestes du tableau sur une ligne) n'est pas fait, bloqué sur le catalogue i18n.
