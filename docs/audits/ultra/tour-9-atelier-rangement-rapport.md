# Tour 9 : lot « atelier-rangement », partie modèle (rapport)

## Reprise

Base : `ccr-80af1a1b-mn0wec`. Branche : `eq/tour-9-atelier-rangement`. Tout est « tenté » : le modèle est prouvé par ses tests, mais aucun écran ne s'en sert encore (branchement = lot 3b), donc rien n'est constaté par un testeur neuf. Décisions : `docs/decisions/tour-9-atelier-rangement.md`. Audit du temps 1 : `docs/audits/ultra/ATELIER-FRIENDLY-1215.md` (branche `eq/atelier-friendly-1215`).

## Défauts

- A1 (un projet neuf vide l'atelier) : tenté, `CutsOutliveTheProjectTest`.
- A2 (une deuxième chanson efface les bouts de la première) : tenté côté étagère, `SecondSongKeepsFirstCutsTest` ; côté `RhythmViewModel` = reste au branchement.
- A3 (les bouts ne survivent pas à un redémarrage) : tenté, `CutShelfTest#survivesReload`.
- A4 (la purge emporte une chanson qui a des bouts) : tenté, `StemsWithCutsNeverPurgedTest`.
- A5 (bouts sans nom ni couleur) : tenté, `CutShelfTest#namesAndColorsAtCut`, `ShelfNamesSayPhraseTest`.
- A6 (anciens projets) : tenté, `OldSongCutsMigrateOnceTest`, `CutShelfTest#oldVersionStillReadsNamedPieces`.
- A7 (annulation) : tenté, `ShelfUndoTest`.
- Ajouts du temps 1 : A10 `#autoNamesNeverCollide`, A11 `#removeThenUndoRestores`, A12 `#brokenIndexFallsBackToBackup`, A13 `#renameIsForgiving`, A14 `#recentFirst`, A15 `#idSurvivesRenameAndRecut`, A16 `#songKeepsItsTitle` (tous dans `CutShelfTest`).
- A17 (relecture : une liste des bouts illisible laissait la purge effacer des pistes) : tenté, `StemsWithCutsNeverPurgedTest#anUnreadableListPurgesNothing`, `#aListBackFromItsBackupPurgesNothing`, `#aListLostAtAnEarlierStartStillPurgesNothing`, `CutShelfTest#aLostListStaysLostAtTheNextStart`. Rouge 0e7c8c17 et 740b7ad5, vert d026240f et 6926ab24.
- A8, A9 : non touchés (fichiers hors liste), reste au branchement.
- Rouge : 68c1bb56 et 265ec279. Vert : 70c9e592 et b23fdac7. Dans 70c9e592, deux attentes de `ShelfUndoTest` ont été corrigées : elles supposaient une coupe à 480 000 alors que la grille la pose à 504 000.

fichiers: project-model/src/main/kotlin/com/pocketstudio/model/SongCuts.kt, project-model/src/main/kotlin/com/pocketstudio/model/CutShelf.kt, project-model/src/test/kotlin/com/pocketstudio/model/CutShelfTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt, project-model/src/main/resources/i18n/*/atelier.json, app/src/main/java/com/pocketstudio/app/remix/CutModel.kt, app/src/main/java/com/pocketstudio/app/remix/StemStore.kt, app/src/main/java/com/pocketstudio/app/remix/CutShelfStore.kt, app/src/test/java/com/pocketstudio/app/remix/

tests: *CutShelfTest *SongCutsTest *CutSpanRulesTest *I18nCatalogTest *CutsOutliveTheProjectTest *SecondSongKeepsFirstCutsTest *StemsWithCutsNeverPurgedTest *OldSongCutsMigrateOnceTest *ShelfUndoTest *ShelfNamesSayPhraseTest *.CutModelTest *CutSpanModelTest *.StemStoreTest *StemStorePinsTest

## Chemins

Aucun écran ne change dans ce lot : les chemins ci-dessous sont ceux que le branchement rendra visibles.

chemin: Remix > Découper, puis un projet neuf > Atelier | test: CutsOutliveTheProjectTest#fivePiecesAreStillThereInANewProject
chemin: Remix > Découper une deuxième chanson > Atelier | test: SecondSongKeepsFirstCutsTest#cuttingASecondSongLeavesTheFirstAlone
chemin: Remix > séparer d'autres chansons après une découpe | test: StemsWithCutsNeverPurgedTest#aSongWithPiecesKeepsItsStems
chemin: Remix > séparer d'autres chansons, sans découpe | test: StemsWithCutsNeverPurgedTest#aSongWithoutPiecesFollowsTheUsualRule
chemin: Remix > séparer d'autres chansons, liste des bouts illisible | test: StemsWithCutsNeverPurgedTest#anUnreadableListPurgesNothing
chemin: Remix > séparer d'autres chansons, liste des bouts revenue de sa copie | test: StemsWithCutsNeverPurgedTest#aListBackFromItsBackupPurgesNothing
chemin: Remix > séparer d'autres chansons, liste des bouts perdue depuis un lancement précédent | test: StemsWithCutsNeverPurgedTest#aListLostAtAnEarlierStartStillPurgesNothing
chemin: ouvrir un ancien projet déjà découpé > Découper | test: OldSongCutsMigrateOnceTest#anOldProjectBringsItsCutsOnceOnly
chemin: ouvrir un deuxième ancien projet de la même chanson | test: OldSongCutsMigrateOnceTest#aSecondOldProjectAddsOnlyWhatIsNew
chemin: Découper > couper, Annuler, recouper | test: ShelfUndoTest#cutUndoCutAgainAsBefore
chemin: Découper > Enlever puis Annuler | test: ShelfUndoTest#undoInTheCutScreenBringsThePieceBackAsItWas
chemin: Découper, puis Annuler dans la chanson, puis rouvrir Découper | test: ShelfUndoTest#theSongsUndoNeverEmptiesTheWorkshop
chemin: Découper > déplacer le bord d'un bout nommé | test: ShelfUndoTest#aRetouchedPieceIsStillTheSamePiece
chemin: Atelier > renommer, supprimer, Annuler | test: ShelfUndoTest#theWorkshopUndoesItsOwnActs
chemin: Découper > Un bout > envoyer, puis un autre bout | test: ShelfUndoTest#anotherPieceAfterASendKeepsTheFirst
chemin: Découper par Phrases > nom des bouts | test: ShelfNamesSayPhraseTest#aPieceCutByPhrasesIsCalledAPhrase
chemin: Découper par Phrases > nom des bouts, chaque langue | test: ShelfNamesSayPhraseTest#everyLanguageHasItsOwnWordForAPhrase

## Ce qui n'est pas vert

- Rien de rouge dans les tests du lot.
- Pas encore visible dans l'appli : le branchement (lot 3b) reste à faire, voir la décision.
