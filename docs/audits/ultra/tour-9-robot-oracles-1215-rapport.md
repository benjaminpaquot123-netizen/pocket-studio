# Tour 9, lot ROBOT-ORACLES-1215 : rapport

Branche `eq/tour-9-robot-oracles-1215`, depuis `0fdbdf9c3`. Rouge `f86d194cf` (15 cas sur 18 rouges sur la base), vert `9ed2a837e`.

- R1 (D7) : le tempo doublé lit le tempo posé (feuille du tempo refermée, `tempoPose()`), ×2 / ÷2 grisé = non concluant. `Scenarios.kt`, `Epreuves.kt`.
- R2 (D8) : le « + » du tempo passe par la feuille du tempo de la barre. `ScenariosTour10.kt`.
- R3 (D9) : la partie se joue par son ▶ ; une Structure en sections ouvre la première section repliée, `song_section_play_*` accepté. `Scenarios.kt`, `ScenariosV16.kt` (C11, FIX-TE2).
- R4 (D10) : C4 cherche le repère des bouts groupés, morceau sans groupe = gris. `ScenariosV16.kt` (« Scenarios*.kt » de la fiche).
- R5 (D11) : « structure_timeline » grisé exprès (morceau vide) = non concluant, par une table `GRIS_VOULU` dans le `tap` de `ScenariosTour10.kt` ; le texte des recettes p_g2 / p_g10 ne change pas (RecettesV23Test les marche à part).
- R6 (D12) : « Simple ou Pro ? » passé avant le choix du tuto. `ScenariosTour10.kt`.
- R7 (D13) : Mes projets puis Retour attend l'accueil ; Dupliquer attend la liste. `Scenarios.kt`, `ScenariosTour10.kt`.
- R8 (D14) : Pad Live touché une fois prêt, sa sortie attendue jusqu'à 10 s. `ScenariosTour10.kt`.
- R9 (D15) : déjà vert sur la base (« déjà fait »), le cas du test en preuve.

Appli : aucune. Tous les défauts étaient du robot.

Ce qui n'est pas vert (robot, hors de mes fichiers, à mettre dans un lot) :
- `Robot.retour` passe par le dispatcher de l'activité et n'atteint pas une fenêtre de dialogue : le Retour de t10_motive_tuto_retour et t10_moyen_tuto_simple (choix du tuto ouvert depuis l'Aide) reste rouge ; le test ne vérifie que leur recette.
- v16_fix_c11 touche `top_song`, absent sous la barre du pouce (`thumb_play` à sa place) ; le test ne vérifie que sa recette.
- `ScenariosV19.kt` et `RecetteRobot.kt` ouvrent le Pad Live sans la nouvelle attente (PADLIVE_PRET).

tests: com.pocketstudio.bentest.Oracles1215Test com.pocketstudio.bentest.ScenariosTest com.pocketstudio.bentest.FixPadLiveTest com.pocketstudio.bentest.RecetteVraieAppliTest com.pocketstudio.bentest.Tour10BenTestTest com.pocketstudio.bentest.V15BenTestTest com.pocketstudio.bentest.V16BenTestTest com.pocketstudio.bentest.EpreuvesTest com.pocketstudio.bentest.ScenariosVraisEcransTest com.pocketstudio.bentest.RecettesV23Test
fichiers: app/src/benTest/java/com/pocketstudio/bentest/Scenarios.kt app/src/benTest/java/com/pocketstudio/bentest/ScenariosTour10.kt app/src/benTest/java/com/pocketstudio/bentest/Epreuves.kt app/src/benTest/java/com/pocketstudio/bentest/ScenariosV16.kt app/src/test/java/com/pocketstudio/bentest/Oracles1215Test.kt docs/audits/ultra/tour-9-robot-oracles-1215-rapport.md docs/audits/ultra/tour-9-robot-oracles-1215-relecture.md

## Chemins

chemin: Morceau, tempo ×2 / ÷2 et « + » de la barre (robot) | test: Oracles1215Test#theRobotJudgesTheRealAppRight
chemin: Structure, ▶ d'une partie ou d'une section, bouts groupés (robot) | test: Oracles1215Test#theRobotJudgesTheRealAppRight
chemin: Structure, ligne du temps grisée sur morceau vide (robot) | test: Oracles1215Test#theRobotJudgesTheRealAppRight
chemin: Structure, ligne du temps puis fiche de partie (robot) | test: RecettesV23Test#pG10ReachesThePartSheetFromTheTimeline
chemin: Aide, « Simple ou Pro ? » puis choix du tuto (robot) | test: Oracles1215Test#theRobotJudgesTheRealAppRight
chemin: Mes projets, Retour et Dupliquer (robot) | test: Oracles1215Test#theRobotJudgesTheRealAppRight
chemin: Pad Live, ouverture et Retour (robot) | test: Oracles1215Test#theRobotJudgesTheRealAppRight
