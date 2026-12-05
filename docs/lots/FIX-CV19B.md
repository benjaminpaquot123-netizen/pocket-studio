# FIX-CV19B: « aucun autre projet visible » (ScenariosVraisEcransTest)

État : **bloqué** (correction hors de la liste de fichiers permis).

## Constat
- `ScenariosVraisEcransTest#theOtherProjectIsFoundWhenItsRowIsBelowTheFold` rouge sur CI 1023
  (tablette, 8a90fc54f) et CI 1026 (téléphone, 5a6c755b7), vert sur CI 1024 (intégration, d06168d43).
- Trace CI 1026 : le modèle (`ProjectsViewModel`) tient les deux projets (`nav-test-…`, `autre_robot`),
  `loading=false`, activité RESUMED ; l'écran n'affiche que la carte du projet ouvert. Le robot attend 20 s puis échoue.

## Cause (preuve)
- Pas le diff cv19 : il ne touche que l'aimantation de la feuille Partager et des tests de captures, rien de « Mes projets ».
- Panne intermittente antérieure, même message, sans le code cv19, sur l'intégration :
  - CI 1014 (ccr-80af1a1b-mn0wec, 59360260d) : `ScenariosVraisEcransTest#theSongIsLeftWhilePlayingForAnotherProjectThenComesBackIntact` ;
  - CI 993 (ccr-80af1a1b-mn0wec, 96efc3648) : `ScenariosVraisEcransTabletteTest#theSongIsLeftWhilePlayingForAnotherProjectThenComesBackIntact`.
  Fenêtres hautes (w360-h780, w800-h1280) : ni le pli ni l'en-tête court (`namesFit`) n'y sont pour rien.
- En local, toujours vert : test seul (deux variantes), avec les classes qui le précèdent dans le lot 1 de la CI 1026
  (même ordre), en `@GraphicsMode(NATIVE)`, en mode `compareRoborazziDebug` comme la CI.
- Piste : l'écran « Mes projets » récolte la liste par `collectAsStateWithLifecycle` et prend du retard sur le modèle
  (déjà noté par le robot : « CI 898, 910 : modèle juste, écran en retard »), sous charge de la machine CI.

## Correction nécessaire (hors liste)
- `app/src/main/java/com/pocketstudio/app/projects/ProjectsScreen.kt` : récolte de la liste qui ne décroche pas
  (ou relance quand le modèle change), ou
- `app/src/benTest/java/com/pocketstudio/bentest/Scenarios.kt` (`quitterEnJouant`) : faire revenir l'écran
  (recomposition / réouverture de « Mes projets ») avant d'échouer.
Les deux fichiers sont hors de la fiche ; le chef réécrit la fiche s'il veut la correction.
