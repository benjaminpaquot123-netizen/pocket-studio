# REP-ROBOT : rapport

Branche `eq/rep-robot`, partie de `eq/rep-textes-0`, intégration fusionnée avant la relecture. Code : `5c51cd90`. État : fiche faite, les six défauts sont « tentés » (jamais vus sur le téléphone).

## Défauts
| Défaut | État | Rouge | Vert | Ce que fait le robot maintenant |
|---|---|---|---|---|
| V25-07 | tenté | 0c39b35a | 4530dba4 | En police normale, l'accueil du robot et la liste à retester nomment les tests qui demandent la grande police, avant le départ. |
| L-B1, L-R7 | tentés | 8ae63861, 24457194 | 90363dcb, 27ff9b2f | Chaque scénario de Remix qui joue écoute dans la durée ; un son qui s'éteint, saute, décroche ou baisse et reste bas est rouge. |
| L-B2 | tenté | 651bccd1 | 90363dcb | La boucle de la Découpe s'écoute sans exiger la lecture du morceau ; une boucle qui tourne encore après le second appui est rouge. |
| L-B4a | tenté | 574760ce | 9ff80db4 | La raison d'une fermeture est en français, sans la phrase d'Android. |
| L-B4b | tenté | 574760ce, 24457194, 8ccba9be | 9ff80db4, 27ff9b2f, 5c51cd90 | Après un arrêt en plein test, le journal d'avant est joint au rapport, noms de chansons, de pistes et de packs retirés. |

Déjà faits : aucun. Points non pris : aucun. Clés i18n orphelines : aucune (aucune clé ajoutée).

## Tests
tests: *RepRobot*, *AvantDepartTest, *RobotV21Test, *Tour10BenTestTest, *ScenariosRemixTest, *ScenariosRemixDureeTest, *BancSonneV36Test, *V18BenTestTest, *ClassementFauteTest, *RapportZipTest, *RemixParcoursVraieAppliTest
fichiers: app/src/benTest/java/com/pocketstudio/bentest/BenTestActivity.kt, app/src/benTest/java/com/pocketstudio/bentest/Rapport.kt, app/src/benTest/java/com/pocketstudio/bentest/Reprise.kt, app/src/benTest/java/com/pocketstudio/bentest/ScenariosRemix.kt, app/src/benTest/java/com/pocketstudio/bentest/ScenariosRemixMp3.kt, app/src/benTest/java/com/pocketstudio/bentest/ScenariosTour10.kt, app/src/test/java/com/pocketstudio/bentest/RemixParcoursVraieAppliTest.kt, app/src/test/java/com/pocketstudio/bentest/RepRobotBoucleTest.kt, app/src/test/java/com/pocketstudio/bentest/RepRobotPoliceTest.kt, app/src/test/java/com/pocketstudio/bentest/RepRobotRapportTest.kt, app/src/test/java/com/pocketstudio/bentest/RepRobotSonTest.kt
chemin: BenStudio Test, accueil en police normale | test: RepRobotPoliceTest#theHomeNamesEveryTestThatNeedsTheBigFont
chemin: BenStudio Test, liste à retester | test: RepRobotPoliceTest#theRetestListNamesTheTickedOnesOnly
chemin: Remix, la chanson joue | test: RepRobotSonTest#everySongScenarioListensOverTime
chemin: Remix, la batterie et la basse en live | test: RepRobotSonTest#theDrumsPadAndTheLiveBassAreHeardOverTimeToo
chemin: Remix, Découpe, « Boucle » | test: RepRobotBoucleTest#aLoopStillGoingAfterTheSecondTapIsRed
chemin: Rapport du robot, raison d'une fermeture | test: RepRobotRapportTest#theReasonOfAnExitHoldsNoEnglish
chemin: Rapport du robot après un plantage | test: RepRobotRapportTest#afterACrashTheAppsJournalGoesWithTheReport

- Tous les filtres ci-dessus : verts, 0 test sauté. La grande passe a tourné sur `94491276` ; après les dernières retouches, seules les classes touchées ont été rejouées.
- `RemixParcoursVraieAppliTest` (31 scénarios, vraie appli) : vert, 5 tests, 20 min, sur `1b8eea8c` ; ensuite seul le tri des noms du journal a changé.
- `-PbenTest :app:compileReleaseKotlin` : vert en `5c51cd90`.
- `garde-transverse.sh` : VERT, 14 classes, 551 tests, en `5c51cd90`.
- `selftest.sh` : vert en `5c51cd90` (389 verts, 0 rouge, 0 en quarantaine, 167 sautés par le banc lui-même ; le juge du chantier compte 388 écarts, non triés ici).

## Pas fait, à savoir
- `RemixParcoursTelephoneReferenceTest` (mêmes scénarios, téléphone de référence) n'est pas joué avec ces corrections : sa seule passe a été coupée par la limite de silence de Gradle. Lancer avec `PS_STALL_MIN=100`.
- Limites de l'écoute et du tri des noms : `docs/decisions/rep-robot.md`.
- Le tri des noms ne vaut que pour le rapport du robot. Les rapports de plantage de l'appli elle-même (`AppLog.previous`) ne retirent que ce qui est entre « » : les noms de pistes et de packs écrits sans guillemets peuvent y rester. Hors de ma liste (`AppLog.kt`, `LogTail`), au chef de voir.
