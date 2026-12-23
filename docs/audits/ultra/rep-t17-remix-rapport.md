# Rapport du lot REP-T17-REMIX (2026-12-22)

État : « tenté » (un testeur neuf le constatera).

tests: *RepT17Remix*, *RepCoupe*, com.pocketstudio.app.remix.*, *ShelfUndoTest
fichiers: app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt, app/src/main/java/com/pocketstudio/app/remix/WorkshopScreen.kt, app/src/main/java/com/pocketstudio/app/remix/CutShelfStore.kt, app/src/main/java/com/pocketstudio/app/remix/MyPieces.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt, app/src/main/java/com/pocketstudio/app/remix/CutModel.kt, project-model/src/main/resources/i18n/*/rep_t17_remix.json, app/src/test/java/com/pocketstudio/app/remix/RepT17RemixCutTest.kt, app/src/test/java/com/pocketstudio/app/remix/RepT17RemixMyPiecesTest.kt, app/src/test/java/com/pocketstudio/app/remix/RepT17RemixNamesTest.kt, app/src/test/java/com/pocketstudio/app/remix/RepT17RemixPickTest.kt, app/src/test/java/com/pocketstudio/app/remix/RepT17RemixRouterTest.kt, app/src/test/java/com/pocketstudio/app/remix/RepT17RemixWorkshopTest.kt

chemin: Remix, chanson dans le projet | test: RepT17RemixPickTest#anotherSongIsPickedWithoutScrolling
chemin: Remix, atelier, puis pads, pistes, case et Live | test: RepT17RemixNamesTest#aPieceKeepsItsNameWhereverItIsPut
chemin: Mon morceau et Structure, avec des bouts | test: RepT17RemixMyPiecesTest#nothingIsUnderItInMySong
chemin: Remix, atelier, autre morceau | test: RepT17RemixWorkshopTest#anotherSongOpensWithoutTheOldWorkshop
chemin: Remix, → Live et case Remix | test: RepT17RemixRouterTest#aPhraseLongerThanItsPadsLoopIsSaidCut
chemin: Remix, écouter un bout pendant la musique | test: RepT17RemixRouterTest#listeningSaysTheMusicPaused
chemin: Remix, Découper, Un bout | test: RepT17RemixCutTest#aRefusedSendPutsNothingOnTheTrackLookedAt
chemin: découpe quittée avant l'arrivée de l'envoi | test: RepT17RemixCutTest#aSendThatLandsOnceTheScreenIsLeftKeepsThePiece
chemin: bout mis à jour sur ses pads live | test: RepT17RemixRouterTest#aPhraseUpdatedOnItsPadsIsSaidCutToo
chemin: Remix, Découper, Un bout, Annuler | test: RepT17RemixCutTest#aSendUndoneThenMovedLeavesOnePiece

## Tentés (rouge puis vert)
- T17-36 : `RepT17RemixPickTest#anotherSongIsPickedWithoutScrolling`
- T17-103 : `RepT17RemixNamesTest#aPieceKeepsItsNameWhereverItIsPut` (nom lu entier sur la tuile à 100 % et 130 % : #theNumberIsReadOnEachTile, #theNumberIsReadInBigLettersToo)
- T17-104 : `RepT17RemixMyPiecesTest#nothingIsUnderItInMySong`
- T17-106 : `RepT17RemixWorkshopTest#anotherSongOpensWithoutTheOldWorkshop`
- T17-105 : `RepT17RemixRouterTest#aPhraseLongerThanItsPadsLoopIsSaidCut`
- T17-100 : `RepT17RemixRouterTest#listeningSaysTheMusicPaused`
- COUPE-ENVOI : `RepT17RemixCutTest#aRefusedSendPutsNothingOnTheTrackLookedAt`
- COUPE-ENVOI, suite (relecture, M1) : `RepT17RemixCutTest#aSendThatLandsOnceTheScreenIsLeftKeepsThePiece`, #aSendThatLandsOnceTheScreenIsLeftBringsItsSong
- T17-105, suite (relecture, M3) : `RepT17RemixRouterTest#aPhraseUpdatedOnItsPadsIsSaidCutToo`
- COUPE-DOUBLE : `RepT17RemixCutTest#aSendUndoneThenMovedLeavesOnePiece`

## Déjà faits (vert d'emblée, le test est la preuve)
- T17-100, moitié « poser ne coupe pas la musique » : test: RepT17RemixRouterTest#puttingAPieceNeverPausesTheMusic. C'est l'écoute du bout qui l'arrête.

## Non pris
- T17-107 (« Annuler » qui retire la chanson du morceau) : cause hors de la liste. `RhythmViewModel.kt`, `undoneWhat` : aucun cas quand `before.remix.setId != after.remix.setId`, le message dit « la dernière action » ; et `AppRoot.kt` (`undoneSaid`) ne montre ce message qu'en mode Simple. Correction : un cas « la chanson du Remix », et le message dans les deux modes.
- T15-R5 (sons de réserve remplacés) : `RepPlancheRouterTest` (hors de la liste, vers les lignes 99 et 131) exige l'ancienne phrase exacte alors que le kit y a des sons de réserve. Correction prête : dans `StemBoardRouter.chop()`, avant `host.putOnPads(cuts)`, lire `cuts.map { padName(p, it.lane) }` et ajouter « À la place de : X, Y. » avant « À jouer dans … » ; puis changer ces deux attentes, `StemBoardRouterTest` (vers 390 et 421) et `StemBoardVmTest:150`. Il faut `RepPlancheRouterTest.kt` dans la liste. Mon test rouge `theKitSoundsThePhrasesReplaceAreNamed` (commit e4a77f15) est retiré avec ce point : le reprendre de là.
- T17-100, reste (relecture, M2) : une brique jouée seule, hors de la chanson, s'arrête encore sans un mot quand on écoute un bout : le routeur ne voit que la chanson (`songStepNow()` rend -1). Il faut que `RhythmViewModel.kt` (interdit) dise si le transport joue ; puis `StemBoardRouter`, là où `musicPaused` se décide.

Clés orphelines : aucune.

## Test réécrit en route
- Les tests de COUPE-DOUBLE (ce30da0d) annulaient par le ↶ de l'écran de découpe seulement ; 2217f0c4 les réécrit avec l'« Annuler » de la bannière, comme l'appli, et garde le ↶ dans un test à part. La promesse (un seul bout à l'atelier) n'a pas changé, et ils étaient rouges avant la correction.

## Rouges connus, pas de ce lot
- `Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade` : hérité de l'intégration, chez REP-CI-42 (`PAQUET-43.md`).
- `TutoJourneyPart1/2/3Test#theWholeCourse`, 17 parcours : hérités du paquet 42, chez REP-CI-42 (`PAQUET-43.md`).
- `AccessibilityScanTest#screenFits[mixer_export]` : attendu de REP-MIX (`PAQUET-43.md`).
- `Tour10MotsTest#mo5_shareIsTheOneVerb` : « Renvoyer » dans `MyExports.kt`, attendu de REP-PARTAGE (`PAQUET-43.md`).

## Restes mineurs
- Un passage envoyé d'une piste seulement regardée n'est pas encore un bout : il se pose sous « Voix N », pas sous un nom d'atelier.
- Défaut ancien (relecture, M4) : la page Découper et la planche ouvertes survivent au changement de morceau ; seul l'atelier se ferme. Les fermer casserait « Découper » lancé depuis une fiche, qui traverse ce changement.
- Captures changées (Remix, tuiles de l'atelier, « Mes bouts ») : regardées, non commises, pour REP-CAPTURES.
- Textes neufs non relus par un natif ; rien vu sur un téléphone.
