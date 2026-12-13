# Rapport de zone robot-r4a (lot R4a, branche eq/robot-r4a)

Détail : docs/audits/ultra/robot/R4a.md.

tests: *AvantDepartTest *HautParleurReelTest

fichiers: app/src/main/benTest/java/com/pocketstudio/bentest/EssaiEclair.kt, app/src/main/benTest/java/com/pocketstudio/bentest/MicroReel.kt, app/src/main/benTest/java/com/pocketstudio/bentest/ToutTester.kt, app/src/test/java/com/pocketstudio/bentest/AvantDepartTest.kt, docs/audits/ultra/robot/R4a.md

## Chemins

- chemin: Tout tester, réglage du volume par le robot (micro) | test: HautParleurReelTest#theStepsPlayedAreTheEngines

Les cinq tests de AvantDepartTest (volume écrit au départ, aux changements et à la fin ; veille trop longue = étape grise) ont des noms à espaces que le lecteur de chemins ne prend pas ; ils tournent par le filtre « tests: ».
