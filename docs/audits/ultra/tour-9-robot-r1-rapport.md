# Rapport de zone robot-r1 (lot R1, branche eq/robot-r1)

Détail : docs/audits/ultra/robot/R1.md.

tests: *CarnetParVersionTest *VersionUniqueTest *MenuUniqueTest *MenusV19Test *RecetteRepriseTest

fichiers: app/src/main/benTest/java/com/pocketstudio/bentest/BenTestActivity.kt, app/src/main/benTest/java/com/pocketstudio/bentest/Carnet.kt, app/src/main/benTest/java/com/pocketstudio/bentest/Ecoute.kt, app/src/main/benTest/java/com/pocketstudio/bentest/Rapport.kt, app/src/main/benTest/java/com/pocketstudio/bentest/Recette.kt, app/src/main/benTest/java/com/pocketstudio/bentest/Robot.kt, app/src/test/java/com/pocketstudio/bentest/CarnetParVersionTest.kt, app/src/test/java/com/pocketstudio/bentest/MenuUniqueTest.kt, app/src/test/java/com/pocketstudio/bentest/MenusV19Test.kt, app/src/test/java/com/pocketstudio/bentest/RecetteRepriseTest.kt, app/src/test/java/com/pocketstudio/bentest/VersionUniqueTest.kt, docs/audits/ultra/robot/R1.md

## Chemins

- chemin: Accueil de BenStudio Test (titre et version) | test: VersionUniqueTest#titleAndReportReadTheBuildVersion
- chemin: Rapport (passage du jour, carnet d'une autre version à part) | test: CarnetParVersionTest#aLogbookOfAnotherVersionIsKeptApart
