# Lot banc-coquille3 : relecture neuve

Relu : 22eb6e1a5 (base intégration 9c40c1f4c)

## Lu
- `git diff 9c40c1f4c..22eb6e1a5` : `app/src/test/java/com/pocketstudio/app/ui/Coquille3SeatTest.kt` (+34/-6) et `docs/audits/ultra/banc-coquille3-rapport.md` (neuf).
- `git log` : e06feea9 (rouge, test seul), 09637699 (vert), 22eb6e1a5 (rapport).
- `app/src/main/java/com/pocketstudio/app/export/ExportService.kt:37-85` (`object ExportRun` : `begin`, `progress`, `end`).
- `app/src/main/java/com/pocketstudio/app/export/ShareSheet.kt:1138-1150` (refus du partage).
- Appelants d'`ExportRun` (RhythmViewModel, VideoExport, PerfShare) ; `scripts/bench/garde-classes.txt`.

## Points vérifiés
- Cause plausible : `ExportRun` est un `object` du processus, son état ne repasse à `null` que par `end()` (appelé dans le `finally` des jobs d'export). `ShareSheet.kt:1144` refuse le partage (toast « Un partage est déjà en cours ») dès que `ExportRun.state.value != null`, même si l'export du ViewModel courant ne tourne pas. Une classe antérieure du même JVM arrêtée en plein export laisse donc ce refus en place : cohérent avec l'écran CI « · 4 % ».
- Correctif : `seat()` appelle `ExportRun.end(null)` (remet `state`, `cancel` et `ended` à zéro) puis le même `begin(SeatOptions.parse(options).first)` qu'avant. Aucune assertion retirée ni affaiblie, aucun `assume` ajouté ; le message et la condition de `sendToWhatsApp` sont inchangés.
- Tous les départs de siège passent par `seat()` : plus aucun `begin(` direct dans la classe ; `trapSong`, a11, a10, les deux p1 et n4_myFilesOpened… (6 départs, comme dit le rapport) ; les autres tests partent par `trapSong()` ou `sentThenPro()`.
- Test rouge : `n4_aShareLeftRunningByAnEarlierClassDoesNotBlockTheSend` plante un `ExportRun` à 4 % sans fin puis fait l'envoi complet ; avant le correctif (`trapSong` sans remise à zéro), le partage est refusé et l'assertion de `sendToWhatsApp` tombe : il reproduit bien la cause, commit rouge séparé avant le vert.
- Rapport : fichiers, lignes (`ExportService.kt:37`, `ShareSheet.kt:1144`, `Coquille3SeatTest.kt:53` côté base), nombre de départs et présence de la classe dans `garde-classes.txt` (ligne 5) exacts ; tout reste « tenté » ; la limite (protection de cette seule classe) est dite dans « Ce qui n'est pas vert ».

## Remarques mineures
- La remise à zéro ne protège que cette classe ; la demande hors fiche (reset dans `HumanTester.begin()` ou `@After` dans la classe fautive) est la bonne suite, à trier par le chef.
- La remise à zéro ne laisse pas `startedAt` à zéro ; sans effet ici (il ne sert qu'au ménage des fichiers anciens).
- Le test rouge appelle `ExportRun.begin`, qui lance `ExportService` sous Robolectric ; sans effet visible, mais un `ExportRun.end(null)` en fin de test serait plus propre (déjà assuré par `seat()` au début du test suivant).
- Classe fautive exacte non identifiée : dit honnêtement dans le rapport.

Verdict : 0 bloquant, 0 grave
