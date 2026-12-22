# REP-T17-REPRISE : rapport

Branche `eq/rep-t17-reprise`, partie de `eq/rep-textes-0`. Code testé : `4afe31bd` (l'intégration fusionnée depuis n'apporte que des textes de `docs/`).

## T17-03 (grave) : tenté
Phrase : « Quand je touche « Recommencer le tuto », je suis au chapitre 1 avec une chanson vide ».
- Réparation `72ef40df` : `startTuto` (AppRoot.kt) reçoit `fresh`, qui saute `TutoResume.pick`. Les trois boutons passent par `restartTuto`, donc par `fresh = true`. L'accueil et le choix d'un tuto reprennent toujours.
- Le test rouge du tri (`e49ef0ba3`) ne pouvait pas devenir vert : il lisait le numéro de chanson de l'ancien ViewModel, qui ne change jamais. Mon premier commit « rouge » (`b47dca6e`) avait le même défaut. Les tests lisent maintenant `CurrentProject` (`f86d5855`).
- Rouge reprouvé sur l'ancien AppRoot avec les tests réparés : une ancienne chanson s'ouvre au lieu d'une neuve ; la même chanson reste ouverte ; six étapes déjà faites. Ensuite, `T17TutoRestartTest` a seulement appris à patienter pendant la recréation de l'écran ; le rouge n'a pas été rejoué après cette retouche.

## Tests
tests: *RepT17Reprise*, *T17TutoRestartTest, *Zone3Round3LogicTest, *Tour9L14TutoEndTest, *T9S4EndButtonsWholeTest, *Tour9L14TutoPanelTest, *Tour6TutoPanelCloseTest, *L29Tuto2UnderWayTest
fichiers: app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt, app/src/test/java/com/pocketstudio/app/human/Zone3Round3LogicTest.kt, app/src/test/java/com/pocketstudio/app/nav/Tour9L14TutoEndTest.kt, app/src/test/java/com/pocketstudio/app/tuto/T9S4EndButtonsWholeTest.kt, app/src/test/java/com/pocketstudio/app/tuto/Tour9L14TutoPanelTest.kt, app/src/test/java/com/pocketstudio/app/tuto/Tour6TutoPanelCloseTest.kt, app/src/test/java/com/pocketstudio/app/tuto/L29Tuto2UnderWayTest.kt, app/src/test/java/com/pocketstudio/app/human/RepT17RepriseTest.kt, app/src/test/java/com/pocketstudio/app/human/T17TutoRestartTest.kt
chemin: Tuto, la question « Quitter le tuto ? » | test: T17TutoRestartTest#restartOpensANewProjectAtTheFirstChapter
chemin: Tuto, la liste des chapitres | test: RepT17RepriseTest#theChaptersListRestartsAfresh
chemin: Tuto, la carte de fin | test: RepT17RepriseTest#theEndCardRestartsAfreshWithTheSameCourseUnderWayElsewhere

- Tests de la fiche : 27 tests, 0 rouge.
- Pré-vol « textes » : vert (I18nCatalogTest ; 32 tests de l'appli, dont 1 sauté dans `Coquille2SeatTest`, fichier que ce lot ne touche pas).
- `garde-transverse.sh` entier : VERT, 14 classes, 551 tests.
- `tuto-sweep.sh` : 0 chapitre bloqué, 0 grave ; 32 finitions (8 deja-fait-faux, 5 nom-cite-absent, 19 texte-coupe).
- Captures : aucun écran ne change d'aspect, aucune capture refaite.

## Laissés
- Mineur, vu en relecture, non joué : deux touchers très rapides sur « Recommencer le tuto » pourraient créer deux chansons vides. Rien n'est perdu.
- Fichiers de tests anciens de la liste : gardés verts, non modifiés.
- Clés orphelines : aucune, aucun texte touché.
