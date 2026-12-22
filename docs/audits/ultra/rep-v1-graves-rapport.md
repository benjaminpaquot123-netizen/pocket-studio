# Rapport du lot REP-V1-GRAVES (correcteur)

Branche `eq/rep-v1-graves`, partie de `eq/rep-t17-retour` (`464d6c71e`), intégration fusionnée. État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).

| Défaut | État | Preuve (rouge avant, vert après) |
|---|---|---|
| V1-002 | tenté | `RepV1VideoSheetStaysTest` : backInTheSheetWhileTheVideoIsMadeKeepsIt, swipingDownWhileTheVideoIsMadeKeepsIt, touchingBesideWhileTheVideoIsMadeKeepsIt, onceTheVideoStopsASwipeClosesTheSheet, aSwipeAsksTheOwnerOfNowNotTheOneOfTheOpening |
| V1-001 | tenté | `RepV1WholeSongCellTest`#aPassageInABrickLeavesTheSongInTheOthers ; `F12LiveTest`#aRemixBrickWithNoPassageKeepsTheSongAndIsLaunched ; `RepV1RemixCellTest` (project-model) |
| V1-003 | tenté | `RepV1WholeSongCellTest`#theWholeSongHereIsShownPlayedUndoneAndSaved, theWholeSongStaysInABrickThatAPassageMade, theWholeSongStaysInTheBrickBeingEditedOnceItIsLeft, aPassageStaysInTheBrickBeingEditedOnceItIsLeft, theWholeSongMakesTheBrickAPassageHadLost ; `RepV1RemixCellTest` (project-model) |

## Ce qui a changé

- V1-002, deux causes. Le panneau se cachait avant de demander à l'appli : `VideoSheet.kt` refuse maintenant ce mouvement tant que la vidéo se crée (retour, glisser, toucher à côté). Ensuite, un glisser sur un contenu qui défile appelait la fermeture du premier affichage, périmée : `ScaledBottomSheet` (`Windows.kt`) appelle toujours celle du moment, pour tous les panneaux.
- Autres panneaux de la même brique : aucun qui refuse sa fermeture n'a été trouvé dans les appels de `ScaledBottomSheet` ; la fermeture de `KnobHint` (`vm::close`) n'a pas été lue.
- V1-001 et V1-003 : `remixCellEmpty` (`Live.kt`) ne dit plus « vide » que pour une ligne sans brique. Une brique sans passage joue la chanson entière dans le moteur (`remixCellOf` = -1) : la grille le montre et un toucher la lance.
- Format des projets inchangé : un projet enregistré s'ouvre avec ses passages, et la chanson dans les autres briques. ↶ rend le passage en un geste.
- « Une case vidée exprès reste vide » : vrai pour les autres colonnes (testé sur la batterie). La colonne Remix n'a pas de « Vider la case » : retirer son passage rend la chanson.

## La brique créée par le passage (suite de V1-003, fiche réécrite)

Un passage posé dans une ligne sans brique crée la brique et lui donne son nom. « Toute la chanson ici » effaçait ce nom : la brique, vide et en fin de liste, était rangée, et la case redisait « vide ».
La brique prend maintenant le nom de la chanson (« Chanson » si elle n'en a pas, texte existant) : elle reste, la case affiche « prêt » et joue la chanson entière, y compris après enregistrement. ↶ rend le passage et l'ancien nom en un geste. Une brique qui a des notes, ou un nom choisi par l'utilisateur, garde le sien. La brique A, toujours présente, perd seulement le nom du passage, comme avant.
Trouvé par la relecture de `48a3ec76`, corrigé ensuite (`2259e325`) : un passage posé dans la brique ouverte, sans nom, ne la nommait pas ; dès qu'on ouvrait une autre brique, elle était rangée, la case disait « vide » et « Toute la chanson ici » n'y changeait rien. Le passage nomme maintenant aussi la brique ouverte (sauf A, jamais rangée). Pour un projet déjà enregistré avec un passage sans brique, « Toute la chanson ici » recrée la brique.
Reste, mineur : après un second passage dans la même brique, ou une chanson renommée, le nom de la brique peut être périmé ; la case, elle, dit et joue juste.

## Anciens tests remplacés

- `F12LiveTest#anEmptyRemixBrickSaysEmptyAndPicksAPassage` devient `aRemixBrickWithNoPassageKeepsTheSongAndIsLaunched`. Le menu du passage s'ouvre par un appui long sur la case, plus par un toucher.
- `LiveRemixCellTest#aSecondPieceSentToTheLiveIsInBrickBWithItsOwnName` : seule la dernière assertion change (2 briques au lieu de 1), avec le commentaire de la classe qui la décrivait.
- `RecetteReprise.kt:41` (LP-16) demande maintenant de constater que les cases sans passage gardent la chanson (« prêt »).
- Commentaires hors liste qui parlent encore de l'ancien « vide », non touchés : `LiveScreen.kt` (431, 1279, 1282) ; `docs/lots/F12.md` (gelé).

## Déjà fait

- Le retour du téléphone reçu par le studio (et non par le panneau) était déjà refusé : backSentToTheStudioWhileTheVideoIsMadeKeepsIt, vert d'emblée. De même onceTheVideoStopsRetourClosesTheSheet et onceTheVideoStopsATouchBesideClosesTheSheet, gardés contre un retour en arrière.

## Ce qui n'est pas vert

- `:project-model:test` en entier : 1655 tests, 2 rouges, tous deux annoncés hérités par la fiche : `F58HindiSimpleTest` et `I18nCatalogTest.noTranslationIsLeftUnused`.
- `garde-transverse.sh` : ses 14 classes de l'appli sont vertes (551 tests) ; elle sort en échec sur sa partie « langues », qui contient `I18nCatalogTest`.
- `AccessibilityScanTest` (mixer_export) et `Coquille5BackFromNotesTest` : annoncés rouges par la fiche, non rejoués.

- `Oracles1215Test` (R5_p_g2_vide, R5_p_g10_vide) : 2 rouges trouvés en passant (« timeline_screen » n'apparaît pas). Rejoués seuls avec les sources de `0b6cea0e`, avant ce lot : mêmes 2 rouges. Hérités, non réparés, absents de la liste de la fiche. Le reste de cette classe n'a pas été joué jusqu'au bout.

## Mesuré

- Sur `2259e325` : self-test 391 verts, 0 rouge, 168 sautés ; garde transverse rejouée, même résultat ; `RepV1…`, `F12LiveTest`, `LiveRemixCellTest`, `RestesARemoveSceneTest`, `HumanThreeTouches…`, `SameSendWordsEverywhereTest` et les tests de la recette : verts.
- Rouge avant la suite de V1-003 : 3 tests sur 9 ; avant la correction de la relecture : 2 sur 6.
- `:project-model:test` en entier et la ligne suivante : mesurés sur `6d5531fd` ; `project-model` n'a pas changé depuis.
- Tests ciblés et voisins du Live, du panneau vidéo et des panneaux : 230 tests, dont 137 images de `LiveRemixCellScreenshotTest` sautées hors enregistrement ; un seul rouge, mon test neuf qui laissait la musique jouer, réparé puis rejoué vert avec `RepV1…` et `F12LiveTest`.
- Aucun texte neuf.

## Pas vérifié

- Retour par geste (Android 14 et plus) pendant la création de la vidéo : d'après la bibliothèque, le panneau pourrait rester légèrement rétréci après le refus ; « Annuler » répond. À regarder sur téléphone.
- Aucun essai sur téléphone, aucune capture regardée, aucun rejeu des sièges Ab #48, Ha #33 et Ha #46.

tests: --tests '*RepV1VideoSheetStaysTest' --tests '*RepV1WholeSongCellTest' --tests '*F12LiveTest' --tests '*LiveRemixCellTest' --tests '*TempoSheetBackFirstTest' --tests '*F31bVideoProgressTest'
fichiers: app/src/main/java/com/pocketstudio/app/export/video/VideoSheet.kt, ui-components/src/main/java/com/pocketstudio/ui/Windows.kt, project-model/src/main/kotlin/com/pocketstudio/model/Live.kt, app/src/main/java/com/pocketstudio/app/live/LiveRemixCells.kt, app/src/benTest/java/com/pocketstudio/bentest/RecetteReprise.kt, app/src/test/java/com/pocketstudio/app/live/LiveRemixCellTest.kt, app/src/test/java/com/pocketstudio/app/live/F12LiveTest.kt, app/src/test/java/com/pocketstudio/app/live/RepV1WholeSongCellTest.kt, app/src/test/java/com/pocketstudio/app/export/video/RepV1VideoSheetStaysTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/RepV1RemixCellTest.kt

chemin: Vidéo en création, retour du téléphone | test: RepV1VideoSheetStaysTest#backInTheSheetWhileTheVideoIsMadeKeepsIt
chemin: Vidéo en création, glisser vers le bas | test: RepV1VideoSheetStaysTest#swipingDownWhileTheVideoIsMadeKeepsIt
chemin: Vidéo en création, toucher à côté | test: RepV1VideoSheetStaysTest#touchingBesideWhileTheVideoIsMadeKeepsIt
chemin: Vidéo arrêtée, glisser vers le bas | test: RepV1VideoSheetStaysTest#onceTheVideoStopsASwipeClosesTheSheet
chemin: Tous les panneaux, glisser sur un contenu qui défile | test: RepV1VideoSheetStaysTest#aSwipeAsksTheOwnerOfNowNotTheOneOfTheOpening
chemin: Live, colonne Remix, un passage dans une autre case | test: RepV1WholeSongCellTest#aPassageInABrickLeavesTheSongInTheOthers
chemin: Live, colonne Remix, toucher une case sans passage | test: F12LiveTest#aRemixBrickWithNoPassageKeepsTheSongAndIsLaunched
chemin: Live, menu de la case Remix, « Toute la chanson ici » | test: RepV1WholeSongCellTest#theWholeSongHereIsShownPlayedUndoneAndSaved
chemin: Live, « Toute la chanson ici » dans une brique créée par le passage | test: RepV1WholeSongCellTest#theWholeSongStaysInABrickThatAPassageMade
chemin: Live, « Toute la chanson ici » dans la brique ouverte, puis une autre brique | test: RepV1WholeSongCellTest#theWholeSongStaysInTheBrickBeingEditedOnceItIsLeft
chemin: Live, passage posé dans la brique ouverte, puis une autre brique | test: RepV1WholeSongCellTest#aPassageStaysInTheBrickBeingEditedOnceItIsLeft
chemin: Live, « Toute la chanson ici » sur un passage dont la brique a disparu | test: RepV1WholeSongCellTest#theWholeSongMakesTheBrickAPassageHadLost
