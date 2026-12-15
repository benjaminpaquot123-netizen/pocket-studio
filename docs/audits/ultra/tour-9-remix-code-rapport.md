# Tour 9, lot CODE-REMIX-1215 : rapport (branche `eq/tour-9-remix-code`)

Branche depuis `ccr-80af1a1b-mn0wec`, avec atelier-rangement (8eb16205), remix-1214 (9f891bc9) et remix-retouches (218da31c). Fiche : le message du chef (15:31Z) sur `docs/audits/ultra/AUDIT-REMIX-1215.md` (1c26e1fc) § 4, lots 2, 3b, 4 et 5. Suivi : `docs/audits/ultra/CODE-REMIX-1215.md`. Décisions : `docs/decisions/tour-9-remix-code.md`.

- 3b (A2, A8, A9) : rouge becef476, c338951c, b9a424d6, 912b5af7 ; vert 66981f8e, ca46840c, 13141415.
- Lot 2 (P6, P7, P8) : rouge 8aa3ddd1, 26e4ebb7, 0af8eb2e ; vert 26f16a13, 6f10ee9d, 35e42857.
- Lot 4 (W1 à W12) : rouge baed33b5, cb129ba8, 64f88e9b ; vert d2bad568, 1084d3f5, 0397d781.
- Lot 5 (X1 à X8) : rouge 51db2d67, 0dc268db, 9f29eef4, eedf08ca, 3c94373e, e29e1902, cffde1fd, 54b03f13, f2ea271b ; vert cc984534, 4d28c9b9, 9bc1a041, 483c603d, 6cf2abbc, 4f78edd8, 0abecc95, ac5ce0d9, 4c618d9f.
- Garde transverse : deux rouges trouvés et réparés (c7445694) : titre de la demi-feuille traduit d'un bloc (`I18nCatalogTest`), icône `Dialpad` sans forme (`BenchSelfTest`) ; deuxième passage vert (14 classes, 550 tests).
- Tests anciens au comportement remplacé : cités par défaut dans `docs/audits/ultra/CODE-REMIX-1215.md` (Reprise) : `ShelfUndoTest#anotherPieceAfterASendKeepsTheFirst` (A2), `StemBoardRouterTest` et `StemBoardVmTest` (P8, texte du lieu), `CutBoutBigTextTest`, `CutF20bSendKeepsTest`, `CutLeftThumbD2Test`, `CutStaleMessageTest`, `CutF50Test`, `HelpCoverageTest`, `BoardActionsVisibleTest`, `CutSpanJourneyTest`, robots CMA-06 et CMA-14 (W5, retrait de « Garder »).

corrige: A2 | gravité: moyen
corrige: A8 | gravité: moyen
corrige: A9 | gravité: moyen
corrige: P6 | gravité: moyen
corrige: P7 | gravité: moyen
corrige: P8 | gravité: moyen
corrige: W1 | gravité: moyen
corrige: W2 | gravité: moyen
corrige: W3 | gravité: moyen
corrige: W4 | gravité: moyen
corrige: W5 | gravité: moyen
corrige: W6 | gravité: moyen
corrige: W7 | gravité: moyen
corrige: W8 | gravité: moyen
corrige: W9 | gravité: moyen
corrige: W10 | gravité: moyen
corrige: W11 | gravité: moyen
corrige: W12 | gravité: moyen
corrige: X1 | gravité: moyen
corrige: X2 | gravité: moyen
corrige: X3 | gravité: moyen
corrige: X4 | gravité: moyen
corrige: X5 | gravité: moyen
corrige: X6 | gravité: moyen
corrige: X7 | gravité: moyen
corrige: X8 | gravité: moyen

tests: com.pocketstudio.app.remix.CutShelfWiredTest com.pocketstudio.app.remix.CutFromLibraryLeavesSongTest com.pocketstudio.app.library.MySoundsScreenTest com.pocketstudio.app.remix.BoardOpensCutTest com.pocketstudio.app.remix.CutSurvivesModeSwitchTest com.pocketstudio.app.remix.TrackSendSaysWhereTest com.pocketstudio.app.remix.WorkshopDoorOnCardTest com.pocketstudio.app.remix.WorkshopTouchPlaysTest com.pocketstudio.app.remix.WorkshopFilterTest com.pocketstudio.app.remix.WorkshopEmptyTest com.pocketstudio.app.remix.WorkshopDiskTest com.pocketstudio.app.remix.CutSaysShelvedTest com.pocketstudio.app.remix.SameSendWordsEverywhereTest com.pocketstudio.app.remix.BusyPadAsksTest com.pocketstudio.app.remix.DropOnPartTest com.pocketstudio.app.remix.DropBannerTest com.pocketstudio.app.remix.WhereUsedBadgeTest com.pocketstudio.app.remix.WorkshopLostSaysTest com.pocketstudio.app.remix.WorkshopLandscapeTest com.pocketstudio.app.remix.MyPiecesFolderContentTest com.pocketstudio.app.library.MySoundsIconTest com.pocketstudio.app.remix.PieceSheetTest com.pocketstudio.app.remix.RetouchOpensCutTest com.pocketstudio.app.remix.RetouchAsksTest com.pocketstudio.app.remix.PieceColorFollowsTest com.pocketstudio.app.remix.WorkshopDragTest com.pocketstudio.app.session.MyPiecesHalfSheetTest
fichiers: app/src/main/java/com/pocketstudio/app/ project-model/src/main/ app/src/test/java/com/pocketstudio/app/ project-model/src/test/ app/screenshots/ docs/decisions/tour-9-remix-code.md docs/audits/ultra/tour-9-remix-code-rapport.md docs/audits/ultra/CODE-REMIX-1215.md

## Chemins

- chemin: Remix, découpe d'une deuxième chanson, l'atelier garde les bouts de la première | test: CutShelfWiredTest#secondSongKeepsFirstSongsCuts
- chemin: Ma bibliothèque, « Découper ce que je veux » sur une autre chanson | test: CutFromLibraryLeavesSongTest#noSongInTheProjectStaysSo
- chemin: Ma bibliothèque, Mes sons, un bout gardé dit sa chanson | test: MySoundsScreenTest#aKeptPieceSaysWhichSongItComesFrom
- chemin: Remix, tableau des pistes, « Découper la chanson » | test: BoardOpensCutTest#theBoardsCutButtonOpensTheCutOnTheTrackLookedAtAndBackReturnsToTheBoard
- chemin: Remix, tableau ouvert, Simple puis Pro puis Simple | test: CutSurvivesModeSwitchTest#theBoardComesBackWithTheSameStretchChosen
- chemin: Remix, découpe, « Dans le morceau », le bandeau dit où | test: TrackSendSaysWhereTest#oneStretchOnATrackSaysTheBarAndThePartAndKeepsTheTrackForVoir
- chemin: Remix, carte de la chanson, ligne « L'atelier · N bouts » | test: WorkshopDoorOnCardTest#theCardsWorkshopLineSaysHowManyPiecesAndOpensThem
- chemin: Atelier, bouts rangés par chanson, toucher joue | test: WorkshopTouchPlaysTest#piecesAreBySongTheLatestOpenAndATouchPlaysThenStops
- chemin: Atelier, filtres et recherche | test: WorkshopFilterTest#aTrackFilterShowsItsPiecesOnlyAndTheSearchFindsANameWhateverItsCase
- chemin: Atelier vide | test: WorkshopEmptyTest#anEmptyWorkshopSaysWhatToDoAndItsButtonCuts
- chemin: Atelier, place sur le disque et suppression d'une chanson | test: WorkshopDiskTest#aSongSaysItsSizeAndGoesWithItsPiecesOnceConfirmed
- chemin: Remix, découpe, après une coupe « N bouts rangés dans l'atelier » | test: CutSaysShelvedTest#aCutSaysWhereThePiecesAreAndSeeOpensTheWorkshop
- chemin: Remix, découpe et tableau, les trois mêmes mots d'envoi | test: SameSendWordsEverywhereTest#theCutScreenSaysTheThreeTargetsAndNoGarder
- chemin: Atelier, dock, « Sur un pad », pad pris | test: BusyPadAsksTest#aBusyPadAsksReplaceOrNextAFreeOneTakesItAndNoneAimedTakesTheFirstFree
- chemin: Atelier, dock, « Dans le morceau », parties | test: DropOnPartTest#theSongsPartsAreOfferedAndThePieceGoesAtTheStartOfTheOneChosen
- chemin: Atelier, dock, bandeau « où est allé le bout » et « Annuler » | test: DropBannerTest#theBannerSaysWhereOffersUndoAndTakesTheUserThere
- chemin: Atelier, tuile, où le bout sert | test: WhereUsedBadgeTest#eachPutIsKeptOnThePieceTheLastThreeTheLatestLast
- chemin: Atelier, étagère perdue | test: WorkshopLostSaysTest#aBrokenListWithNoBackupIsSaidLost
- chemin: Atelier, paysage, étagère et dock côte à côte | test: WorkshopLandscapeTest#theScreenCheckSeesAButtonBelowTheFold
- chemin: Pad du Live, choisir un son, dossier « Mes bouts » | test: MyPiecesFolderContentTest#theFolderShowsThePiecesHearsThemAndPutsThem
- chemin: Ma bibliothèque, icône de « Mes sons » | test: MySoundsIconTest#mySoundsIsAFolderNotAPerson
- chemin: Atelier, fiche du bout (⋯) | test: PieceSheetTest#theSheetRenamesRecolorsDuplicatesAndDeletesThenUndoes
- chemin: Atelier, fiche du bout, « Retoucher dans la chanson » | test: RetouchOpensCutTest#retouchingAPieceOpensTheCutOnItsBoundsAndComesBackToTheWorkshop
- chemin: Remix, découpe, « Un bout » qui sert déjà, « Mettre à jour aussi » | test: RetouchAsksTest#aPieceThatServesElsewhereSaysSoAndUpdatesItsPadsOnAsk
- chemin: Live, pad, piste et case Remix, couleur du bout | test: PieceColorFollowsTest#theRouterHandsThePiecesColourToThePadTheTrackAndTheRemixCell
- chemin: Atelier, appui long, glisser sur le dock | test: WorkshopDragTest#aLongPressLiftsThePieceTheLiveLightsUnderTheFingerAndTheDropPutsItThere
- chemin: Morceau, Simple et Pro, bouton « Mes bouts » et demi-feuille | test: MyPiecesHalfSheetTest#theButtonIsInTheSameCornerInSimpleAndInPro

Ce qui n'est pas vert : rien dans le lot. Limites assumées, une par défaut, dans la Reprise de `docs/audits/ultra/CODE-REMIX-1215.md`.
