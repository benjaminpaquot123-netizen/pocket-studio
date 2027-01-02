# REP-TESTS : rapport

Branche `eq/rep-tests`, partie de `eq/rep-textes-0`, intégration `8938fbbb` fusionnée. État : 3 défauts tentés, 1 non reproduit, 1 non pris. Aucun fichier de l'appli n'a changé, seulement des tests.

## Tentés
- **INST-ProjectGate** (« L'essai sur émulateur est vert sans relance. ») : `SmokeTest`, `JourneyTest`, `EnduranceTest` et `ClosingWhilePlayingTest` passent à la règle Compose v2 ; leurs attentes font avancer l'horloge du test. Cause mesurée par `RepTestsGateThreadTest` : avec la règle v1, 18 effets sur 2692 tournaient hors du fil principal ; avec la v2, aucun.
- **INST-Tour5BloquantsTest** (« Une mélodie en cours d'enregistrement reste dans le morceau quand on part sur Pad Live. ») : le test attend la puce de la mélodie, vérifie qu'elle est choisie, puis laisse 20 s au plus à la grille. Le nombre exact de notes reste exigé.
  - Aucune perte de notes vue : 20 rejeux sous charge verts avant la réparation, 10 après.
  - Sans le toucher sur la puce, le test donne exactement « Grille des notes : 0 note », alors que les 4 notes sont dans la piste. Le banc suffit donc à produire ce rouge ; que ce soit arrivé ainsi le 2026-12-15 est déduit, pas observé.
- **INST-HumanLucasBugsTest** (« le message « pas pu être lu » est attendu, puis lu ») : le test attend le message 60 s au plus et compte « Boom bap » dans ce message seul.
  - La cause écrite dans la fiche est incomplète. Dans la version du 2026-12-17, la ligne 272 est le comptage de « Boom bap », pas l'absence du message, et la barre du haut dit aussi « Boom bap » tant que le morceau n'est pas sauvegardé.

## Non reproduit, rien changé
- **INST-RecetteVraieAppliTest** (DIALOG-80) : jamais rouge ici.
  - Classe entière sous 6 boucles de charge, puis avec 6 autres classes sous 4 boucles.
  - DIALOG-80 rejoué après chaque recette, avec les 74 autres classes `bentest` (18 min).
  - Pas essayé : après `RemixParcoursVraieAppliTest` (très lent), ni après les classes hors `bentest` autres que `HumanLucasBugsTest`.
  - Des fuites voisines ont été réparées depuis la chute (`c9be81c99`) : explication possible, pas prouvée.

## Non pris
- **INST-LiveSongRecorder** : la fiche dit d'attendre la prochaine retombée. Le test écrit déjà l'exception dans `log/uncaught.txt`.

## Rouge puis vert
- ProjectGate : `a6bd067b` puis `bde8e2e3`.
- Tour5BloquantsTest et HumanLucasBugsTest : rouges `1e9201e4` et `515813a4`, verts `8e2eb7b6` et `070849ca`. `RepTestsSeatWaitsTest` lit la source des deux tests : il garde la forme de la réparation, il ne rejoue pas la panne.

## Ce qui n'est pas vert ou pas vérifié
- Aucun passage sur émulateur ici (pas de `/dev/kvm`) : les quatre tests d'émulateur compilent, seule la CI dira s'ils passent.
- `HumanLucasBugsTest`, vers la ligne 218 (pack Drum & bass abîmé) : même attente fixe `act("attends 3")`, hors du test nommé par la fiche, laissée telle quelle.

## Tests
tests: com.pocketstudio.app.RepTests*, *Tour5BloquantsTest, *HumanLucasBugsTest, *RecetteVraieAppliTest
fichiers: app/src/test/java/com/pocketstudio/app/human/Tour5BloquantsTest.kt, app/src/test/java/com/pocketstudio/app/human/HumanLucasBugsTest.kt, app/src/test/java/com/pocketstudio/app/bench/LiveSongRecorder.kt, app/src/test/java/com/pocketstudio/bentest/RecetteVraieAppliTest.kt, app/src/androidTest/java/com/pocketstudio/app/SmokeTest.kt, app/src/androidTest/java/com/pocketstudio/app/JourneyTest.kt, app/src/androidTest/java/com/pocketstudio/app/EnduranceTest.kt, app/src/androidTest/java/com/pocketstudio/app/ClosingWhilePlayingTest.kt, app/src/test/java/com/pocketstudio/app/RepTests*Test.kt
chemin: Clavier, grille des notes | test: Tour5BloquantsTest#aMelodyTakeLeftForPadLiveIsKept
chemin: assistant, pack abîmé | test: HumanLucasBugsTest#aPackIsNamedOnceWhenItsSoundsCannotBeRead

- Quatre filtres ci-dessus : 0 rouge (45 tests, 2 sautés, déjà sautés avant ce lot).
- `:app:assembleDebugAndroidTest` : vert.
- `scripts/bench/selftest.sh` : vert, 389 verts, 0 rouge, 167 sautés.
- Les deux tests réparés, 10 rejeux de suite sous 6 boucles de charge : 10 verts sur 10.
