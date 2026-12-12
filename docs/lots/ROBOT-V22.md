# Lot ROBOT-V22 (correcteur) : défauts du robot de BenStudio Test

Source : rapport v21 (67 passés, 10 échoués, 1 non concluant). Fichiers touchés : `app/src/benTest/**` et ses tests seulement.

## R1 Les effets : le choix d'effets s'ouvre
- Cause : le toucher de « + effet » arrivait sur la barre de renommage du morceau restée ouverte ; `fx_picker_0` n'apparaissait jamais.
- Correction : `ouvrirChoixEffets` referme la barre de renommage, réessaie trois fois, sinon « non concluant » avec la raison (`Scenarios.kt`).
- Tests : `ScenariosTest.theRenameBarIsClosedAndTheEffectPickerOpened`, `anEffectPickerThatNeverOpensSaysWhy`.

## R2 La lecture de 2 minutes
- Un morceau plus court que la mesure se joue en boucle (bouton boucle) ; sans boucle possible : « non concluant : le morceau ne dure que X s », jamais « échoué ».
- Tests : `ScenariosTest.aShortSongIsLoopedForTheLongListening`, `aShortSongWithoutLoopIsInconclusiveNotFailed`.

## R3 La montée : 26 parties attendues, 27 lues
- Verdict : **l'attente du robot était fausse, l'appli a raison.** Depuis le tour 12 (siège pro), une montée insère toujours une partie (`app/src/main/.../PartSheet.kt`, `buildUpWithRoom`). Le robot attend maintenant une partie de plus (`partiesPourLaMontee`). L'appli n'est pas touchée.
- Test : `ScenariosTest.aBuildUpAddsOnePartAsTheAppDoes`.

## R4 L'appli passée en arrière-plan
- Un test coupé par une sortie de l'appli (gris « faussé ») : le robot ramène le studio au premier plan et rejoue le test une fois (`Carnet.runSteps`, `Reprise.aRejouerApresSortie`). Coupé une deuxième fois, il reste gris.
- Tests : `RobotV22Test.aTestCutByAnExitIsPlayedAgainOnce`, `aTestCutTwiceStaysGreyAndIsNotPlayedAThirdTime`.

## R5 Des titres clairs
- Plus de « Correctif REV-73 : … » ni « Partie 1 : … » : chaque vérification a une phrase française courte, capitale en tête ; les titres obscurs sont réécrits (`Scenarios.clair`).
- Groupes et lignes de l'accueil : « Anciennes réparations », « Parcours par niveau », « Réparations récentes : n confirmées, m à revoir ».
- Les identifiants (id) ne changent pas ; le code du défaut reste dans `Scenario.code` (pour `DEFAUTS` et les rapports).
- Test : `RobotV22Test.theTitlesAreClearFrenchSentences`.

## Hors lot (noté, pas corrigé)
- Images lentes : Structure 49 %, Sons 48 % (défaut de l'appli, pas du robot).

## Relecture neuve (dernier commit)
- Corrigé : un test coupé par une sortie de l'appli et déjà rejoué par le robot n'est pas rejoué une troisième fois (`Reprise.aRejouerApresSortie`).
- Corrigé : « plusieurs effets » et « annuler un effet » disent « non concluant » avec la raison si le choix d'effets ne s'ouvre pas (plus de plantage du scénario).
- Noté, non corrigé : l'interrupteur de boucle (R2) s'éteint s'il était déjà allumé avant le test ; cas rare, la lecture s'arrête alors à la fin du morceau et le verdict reste « non concluant ».
- Noté : la ligne FAUSSE s'écrit après la lecture ; le test reste gris, sans risque.
