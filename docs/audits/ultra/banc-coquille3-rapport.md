# Lot BANC-COQUILLE3 (Coquille3SeatTest instable, CI 1206) : rapport

Branche : eq/banc-coquille3 (venue de 9c40c1f4c, intégration `ccr-80af1a1b-mn0wec`).
Tout est « tenté » : aucun « corrigé » tant qu'un testeur neuf ne l'a pas constaté.

tests: *Coquille3SeatTest

corrige: coquille3-instable-ci1206 | gravité: moyen | rejeu impossible : défaut de test dépendant de l'ordre des classes, aucun siège ne le rejoue

## Chemins

chemin: Envoyer, partage refusé par un partage laissé en cours par une classe précédente | test: Coquille3SeatTest#n4_aShareLeftRunningByAnEarlierClassDoesNotBlockTheSend
chemin: Envoyer, format choisi en pro gardé | test: Coquille3SeatTest#n1_proKeepsTheFormatChosenOnTheSharePage
chemin: Mes fichiers, le morceau envoyé est listé | test: Coquille3SeatTest#n4_myFilesListTheSongJustSent

## Cause (prouvée)
- CI 1206 (run 49908191073, attempt 1), shard 2 : 4 cas rouges (n1, n4 ×2, n5), tous « export running=false error=null files=[] » à `Coquille3SeatTest.kt:53` ; l'écran montre « Un partage est déjà en cours : attends qu'il finisse. · 4 % », « Partager » désactivé.
- `ExportRun` (`app/src/main/java/com/pocketstudio/app/export/ExportService.kt:37`) est un `object` du processus ; seul le `finally` du job d'export du `RhythmViewModel` le remet à `null`. Une classe plus tôt dans le même JVM du shard s'arrête en plein export : l'état reste occupé, `ShareSheet.kt:1144` refuse le partage.
- Classe fautive précise non identifiée (candidates : les classes du shard 2 qui exportent).

## Ce qui change
- e06feea9 (rouge) : `n4_aShareLeftRunningByAnEarlierClassDoesNotBlockTheSend` laisse `ExportRun` occupé à 4 % puis envoie : rouge seul, même message et même écran que la CI.
- 09637699 (vert) : aide `seat()` qui remet `ExportRun` à zéro avant `begin(...)` ; les 6 départs de siège de la classe passent par elle. Ce que vérifie chaque cas ne change pas.
- `scripts/bench/garde-classes.txt` : la classe y était déjà (ligne 5).

## Tests lancés
- Coquille3SeatTest seule, 20 passages : 20/20 verts (13 tests, 1 sauté par assume, 0 échec).
- Shard 2 entier (plan local de `scripts/ci/shards.py`, 162 classes, 1476 tests) : 0 échec.
- `:project-model:test` : vert. `scripts/bench/garde-transverse.sh` : VERT (14 classes, 551 tests).

## Ce qui n'est pas vert
- La remise à zéro ne protège que cette classe ; un reset dans `HumanTester.begin()` (hors fiche) protégerait tous les sièges.
- CI complète non lancée (tests ciblés seulement).

## Demandes (hors de mes fichiers)
- Reset d'`ExportRun` dans `HumanTester.begin()`, ou `@After` dans la classe qui laisse l'export en plan.
