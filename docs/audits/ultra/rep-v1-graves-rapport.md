# Rapport du lot REP-V1-GRAVES (correcteur)

Branche `eq/rep-v1-graves`, partie de `eq/rep-t17-retour` (`464d6c71e`), intégration fusionnée. État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).

| Défaut | État | Preuve (rouge avant, vert après) |
|---|---|---|
| V1-002 | tenté | `RepV1VideoSheetStaysTest` : backInTheSheetWhileTheVideoIsMadeKeepsIt, swipingDownWhileTheVideoIsMadeKeepsIt, touchingBesideWhileTheVideoIsMadeKeepsIt, onceTheVideoStopsASwipeClosesTheSheet, aSwipeAsksTheOwnerOfNowNotTheOneOfTheOpening |
| V1-001 | tenté | `RepV1WholeSongCellTest`#aPassageInABrickLeavesTheSongInTheOthers ; `F12LiveTest`#aRemixBrickWithNoPassageKeepsTheSongAndIsLaunched ; `RepV1RemixCellTest` (project-model) |
| V1-003 | tenté, sauf un cas bloqué (ci-dessous) | `RepV1WholeSongCellTest`#theWholeSongHereIsShownPlayedUndoneAndSaved ; `RepV1RemixCellTest` (project-model) |

## Ce qui a changé

- V1-002, deux causes. Le panneau se cachait avant de demander à l'appli : `VideoSheet.kt` refuse maintenant ce mouvement tant que la vidéo se crée (retour, glisser, toucher à côté). Ensuite, un glisser sur un contenu qui défile appelait la fermeture du premier affichage, périmée : `ScaledBottomSheet` (`Windows.kt`) appelle toujours celle du moment, pour tous les panneaux.
- Autres panneaux de la même brique : aucun qui refuse sa fermeture n'a été trouvé dans les appels de `ScaledBottomSheet` ; la fermeture de `KnobHint` (`vm::close`) n'a pas été lue.
- V1-001 et V1-003 : `remixCellEmpty` (`Live.kt`) ne dit plus « vide » que pour une ligne sans brique. Une brique sans passage joue la chanson entière dans le moteur (`remixCellOf` = -1) : la grille le montre et un toucher la lance.
- Format des projets inchangé : un projet enregistré s'ouvre avec ses passages, et la chanson dans les autres briques. ↶ rend le passage en un geste.
- « Une case vidée exprès reste vide » : vrai pour les autres colonnes (testé sur la batterie). La colonne Remix n'a pas de « Vider la case » : retirer son passage rend la chanson.

## Bloqué (hors liste) : un cas de V1-003

Un passage posé dans une ligne qui n'avait pas encore de brique crée la brique. « Toute la chanson ici » la retire alors avec le passage, si elle est restée sans notes et porte encore le nom du passage : la ligne redevient « vide ». La phrase d'acceptation n'est donc pas tenue dans ce cas.
Vu dans le code (`LiveRemixCells.clear`, `withoutBrickFor`), et exigé par la fin de `LiveRemixCellTest#aSecondPieceSentToTheLiveIsInBrickBWithItsOwnName` (« Emptied, brick B is no longer kept for it »), fichier hors de la fiche.
Pour le lever : ouvrir `LiveRemixCellTest.kt`, y attendre 2 briques au lieu de 1, et garder la brique dans `clear` avec un nom qui ne soit plus celui du passage.

## Ancien test remplacé (LP-16)

- `F12LiveTest#anEmptyRemixBrickSaysEmptyAndPicksAPassage` devient `aRemixBrickWithNoPassageKeepsTheSongAndIsLaunched`. Le menu du passage s'ouvre par un appui long sur la case, plus par un toucher.
- Textes hors liste qui parlent encore de LP-16, non touchés : `app/src/benTest/…/RecetteReprise.kt:41` et `RecetteRobot.kt:230` ; commentaires de `LiveScreen.kt` (431, 1279, 1282) ; `docs/lots/F12.md` (gelé). La recette de `RecetteReprise.kt` attend l'ancien « vide » : à mettre à jour.

## Déjà fait

- Le retour du téléphone reçu par le studio (et non par le panneau) était déjà refusé : backSentToTheStudioWhileTheVideoIsMadeKeepsIt, vert d'emblée. De même onceTheVideoStopsRetourClosesTheSheet et onceTheVideoStopsATouchBesideClosesTheSheet, gardés contre un retour en arrière.

## Ce qui n'est pas vert

- `:project-model:test` en entier : 1655 tests, 2 rouges, tous deux annoncés hérités par la fiche : `F58HindiSimpleTest` et `I18nCatalogTest.noTranslationIsLeftUnused`.
- `garde-transverse.sh` : ses 14 classes de l'appli sont vertes (551 tests) ; elle sort en échec sur sa partie « langues », qui contient `I18nCatalogTest`.
- `AccessibilityScanTest` (mixer_export) et `Coquille5BackFromNotesTest` : annoncés rouges par la fiche, non rejoués.

## Mesuré

- Sur `6d5531fd` : self-test 391 verts, 0 rouge, 168 sautés.
- Tests ciblés et voisins du Live, du panneau vidéo et des panneaux : 230 tests, dont 137 images de `LiveRemixCellScreenshotTest` sautées hors enregistrement ; un seul rouge, mon test neuf qui laissait la musique jouer, réparé puis rejoué vert avec `RepV1…` et `F12LiveTest`.
- Aucun texte neuf.

## Pas vérifié

- Aucun essai sur téléphone, aucune capture regardée, aucun rejeu des sièges Ab #48, Ha #33 et Ha #46.

tests: --tests '*RepV1VideoSheetStaysTest' --tests '*RepV1WholeSongCellTest' --tests '*F12LiveTest' --tests '*LiveRemixCellTest' --tests '*TempoSheetBackFirstTest' --tests '*F31bVideoProgressTest'
fichiers: app/src/main/java/com/pocketstudio/app/export/video/VideoSheet.kt, ui-components/src/main/java/com/pocketstudio/ui/Windows.kt, project-model/src/main/kotlin/com/pocketstudio/model/Live.kt, app/src/test/java/com/pocketstudio/app/live/F12LiveTest.kt, app/src/test/java/com/pocketstudio/app/live/RepV1WholeSongCellTest.kt, app/src/test/java/com/pocketstudio/app/export/video/RepV1VideoSheetStaysTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/RepV1RemixCellTest.kt

chemin: Vidéo en création, retour du téléphone | test: RepV1VideoSheetStaysTest#backInTheSheetWhileTheVideoIsMadeKeepsIt
chemin: Vidéo en création, glisser vers le bas | test: RepV1VideoSheetStaysTest#swipingDownWhileTheVideoIsMadeKeepsIt
chemin: Vidéo en création, toucher à côté | test: RepV1VideoSheetStaysTest#touchingBesideWhileTheVideoIsMadeKeepsIt
chemin: Vidéo arrêtée, glisser vers le bas | test: RepV1VideoSheetStaysTest#onceTheVideoStopsASwipeClosesTheSheet
chemin: Tous les panneaux, glisser sur un contenu qui défile | test: RepV1VideoSheetStaysTest#aSwipeAsksTheOwnerOfNowNotTheOneOfTheOpening
chemin: Live, colonne Remix, un passage dans une autre case | test: RepV1WholeSongCellTest#aPassageInABrickLeavesTheSongInTheOthers
chemin: Live, colonne Remix, toucher une case sans passage | test: F12LiveTest#aRemixBrickWithNoPassageKeepsTheSongAndIsLaunched
chemin: Live, menu de la case Remix, « Toute la chanson ici » | test: RepV1WholeSongCellTest#theWholeSongHereIsShownPlayedUndoneAndSaved
