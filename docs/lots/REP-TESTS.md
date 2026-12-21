# REP-TESTS : les tests qui tombent sans raison

Rôle : CORRECTEUR. Vague 2. Branche `eq/rep-tests`, partie de la tête de `eq/rep-textes-0` tant que la vague du tour 17 joue, sinon de l'intégration `ccr-80af1a1b-mn0wec` ; fusionner l'intégration avant la relecture. Durée prévue 100 min, prix prévu 9 $.
N'attend pas le tour 17 ; part quand les lots de la vague d'avant qui tiennent les mêmes fichiers sont entrés. Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, B/ et BT/ = `app/src/{benTest,test}/java/com/pocketstudio/bentest/`, PM/ et TM/ = `project-model/src/{main,test}/kotlin/com/pocketstudio/model/`, RS/ = `project-model/src/main/resources/`, I/ = RS/i18n/, U/ = `ui-components/src/main/java/com/pocketstudio/ui/`, C/ = `engine/src/main/cpp/core/`.

## Défauts, dans l'ordre (« doute » = rejouer d'abord : vert d'emblée = « déjà fait », avec le test en preuve)
1. **INST-ProjectGate** (gêne) L'essai sur émulateur est vert sans relance. Où : INSTABLES:52 (CI 1222) ; A/projects/ProjectGate.kt:142. Cause probable, non rejouée : app/src/androidTest garde la règle Compose v1 (SmokeTest.kt:48, JourneyTest.kt:52, EnduranceTest.kt:54, ClosingWhilePlayingTest.kt:47), qui recompose hors du fil principal.
2. **INST-Tour5BloquantsTest** (gêne, doute) Une mélodie en cours d'enregistrement reste dans le morceau quand on part sur Pad Live. Où : INSTABLES:38 (« Grille des notes : 0 note ») ; T/human/Tour5BloquantsTest.kt:216 ; aucun correctif trouvé depuis (edafa2b6e, 2026-12-01). Banc ou vraie perte de notes : non tranché, à regarder en premier. Rejouer 20 fois sous charge : si la mélodie se perd vraiment, c'est un grave de l'appli, à dire dans le « fini ».
3. **INST-LiveSongRecorder** (gêne, doute) Le banc du son joue tous les styles sans erreur. Où : Tombé 3 fois (INSTABLES:32, :36, :43), non reproduit ensuite (:50) ; instrumenté par 4af287441 (nomme le morceau). Attendre la prochaine retombée.
4. **INST-RecetteVraieAppliTest** (détail) Le cas DIALOG-80 est vert quel que soit l'ordre des tests. Où : INSTABLES:45 ; recette B/RecetteRobot.kt:56 ; aucun correctif trouvé.
5. **INST-HumanLucasBugsTest** (détail) Pack abîmé, mode Simple : le message « pas pu être lu » est attendu, puis lu. Où : INSTABLES:53 ; T/human/HumanLucasBugsTest.kt ~:270 : `act("attends 3")` puis une seule lecture de l'écran, au lieu d'attendre le message.

Détail de chaque ligne : `docs/audits/ultra/prep-reparations/R8-banc.md` (chercher l'identifiant).

## Fichiers permis
`app/src/test/java/com/pocketstudio/app/human/{Tour5BloquantsTest,HumanLucasBugsTest}.kt` ; `app/src/test/java/com/pocketstudio/app/bench/LiveSongRecorder.kt` ; `app/src/test/java/com/pocketstudio/bentest/RecetteVraieAppliTest.kt` ; `app/src/androidTest/java/com/pocketstudio/app/{SmokeTest,JourneyTest,EnduranceTest,ClosingWhilePlayingTest}.kt`
Neufs : tests `RepTests*Test.kt` ; `docs/decisions/rep-tests.md` ; `docs/audits/ultra/rep-tests-rapport.md` et `docs/audits/ultra/rep-tests-relecture.md`.
## Interdits
Tout autre fichier, d'abord `AppRoot.kt`, `AppSpaces.kt`, `TopBar.kt`, `Spaces.kt`, `RhythmViewModel.kt`, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté, aucun test neuf qui hérite de `HumanTester`.

## Travail et tests de fin
Par défaut : commit « rouge: <sujet> », puis « vert: <même sujet> ». État écrit « tenté », jamais « corrigé ». Les détails passent après tout le reste ; au message « rends la main », finir le défaut en cours et dire ce qui reste.
Fin : `scripts/bench/gradle-file.sh :app:testDebugUnitTest` avec `--tests` pour `RepTests*` et : Tour5BloquantsTest, HumanLucasBugsTest, RecetteVraieAppliTest ; `scripts/bench/gradle-file.sh :app:assembleDebugAndroidTest` ; `scripts/bench/selftest.sh`.
Puis : `rep-tests-rapport.md` (« tests: <filtres> » ou « tests: aucun : <raison> », « fichiers: <ceux de la fiche> », « chemin: <écran> | test: Classe#méthode ») ; relecture neuve par un sous-agent, seule dans le dernier commit (`rep-tests-relecture.md` : « relu : <sha> », dernière ligne « Verdict : 0 bloquant, 0 grave ») ; `ANDROID_HOME=/opt/android-sdk scripts/bench/pre-vol.sh rep tests` dit PRÊT, lancé depuis une copie à jour de l'intégration (de `eq/rep-textes-0` tant que ce micro-lot n'est pas entré).

**Demander au chef.** Un fichier hors de ta liste, un doute sur la phrase d'acceptation, un conflit avec un autre lot, un test qui casse hors de ta zone : tu laisses ce point, tu finis le reste, et tu le dis dans ton seul message. Aucun complément n'arrive par message : le chef réécrit la fiche. Jamais de question à Benjamin, jamais de décision hors de ta fiche.
**Travailler en silence.** Aucun récit, aucun résumé, aucun texte pour Benjamin dans ta discussion. Un seul message au chef (`send_message`), à la fin, une ligne : « fini <sha> », suivi des points laissés et des clés orphelines, ou « bloqué : … » si rien n'avance. Pas de « prêt ». Sorties de commandes filtrées (`tail`, `grep`).
**Regrouper ses lectures.** Chaque appel repaie toute ta mémoire. Liste d'abord ce qu'il te faut voir, puis demande tout en un seul appel (plusieurs tranches de fichiers, plusieurs recherches) ; un appel pour une seule lecture seulement quand rien d'autre n'est à lire. Toujours par tranches de lignes ou par recherche : jamais en entier un fichier de plus de 2 000 lignes.
