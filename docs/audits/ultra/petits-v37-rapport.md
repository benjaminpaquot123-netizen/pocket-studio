# Lot PETITS-V37 (rapport)

Base : `ccr-80af1a1b-mn0wec` (9c40c1f4c). Branche : `eq/petits-v37`. Rouge : dcb364d3. Vert : de1cb499. Tout est « tenté » (prouvé par les tests, pas encore constaté par un testeur neuf).

## Défauts

- corrige: BENTEST-TEXTE | gravité: mineur | rejeu impossible : texte de la version de test seulement
  Le bouton « Remix » de BenStudio Test disait « environ 8 minutes » ; ses scénarios en annoncent 26. Il dit maintenant `ScenariosRemix.MINUTES` (somme des `estimeS` de `ScenariosRemix.LISTE`, la liste que joue le bouton, arrondie à la minute). Test : `ScenariosRemixDureeTest`.
- corrige: BANC-EXPORTRUN | gravité: moyen | rejeu impossible : défaut du banc, pas de l'appli
  Un siège pouvait s'ouvrir sur un partage laissé en cours par une classe d'avant (bandeau share_running, « Partager » éteint). `HumanTester.begin(o)` remet `ExportRun` au repos d'abord, comme 09637699 pour Coquille3SeatTest seul. Test : `BenchExportRunAtRestTest`. Le siège neuf entre dans `KNOWN_SKIPS` de `scripts/ci/shards.py` (procuration du 2026-12-15).

fichiers: app/src/benTest/java/com/pocketstudio/bentest/BenTestActivity.kt, app/src/benTest/java/com/pocketstudio/bentest/ScenariosRemix.kt, app/src/test/java/com/pocketstudio/app/human/HumanTester.kt, app/src/test/java/com/pocketstudio/app/human/BenchExportRunAtRestTest.kt, app/src/test/java/com/pocketstudio/bentest/ScenariosRemixDureeTest.kt, scripts/ci/shards.py, scripts/bench/selftest-sauts-connus.txt

tests: *ScenariosRemixDureeTest *ScenariosRemixTest *BenchExportRunAtRestTest

Contrôles : garde-transverse VERT (14 classes, 551 tests), `:project-model:test` vert, tests ciblés verts, `shards.py selftest` OK. Shard de Coquille3SeatTest non lancé (plafond).

## Chemins

chemin: BenStudio Test > Autres tests > Remix | test: ScenariosRemixDureeTest#theRemixButtonSaysTheRunsRealLength
chemin: Banc > tout siège > ouverture de l'appli | test: BenchExportRunAtRestTest#aSeatStartsWithNoExportRunning

Retour du portail P37 : le siège BenchExportRunAtRestTest#drive manquait dans scripts/bench/selftest-sauts-connus.txt (saut hors liste au self-test) ; ligne ajoutée, self-test rejoué : vert (389 verts, 0 rouges, 167 sautés).
