# REP-T17-REPRISE : « Recommencer le tuto » repart du début

Rôle : CORRECTEUR. Vague 1. Branche `eq/rep-t17-reprise`, partie de l'intégration `ccr-80af1a1b-mn0wec` du moment. Durée prévue 47 min, prix prévu 4 $.
Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, B/ et BT/ = `app/src/{benTest,test}/java/com/pocketstudio/bentest/`, PM/ et TM/ = `project-model/src/{main,test}/kotlin/com/pocketstudio/model/`, RS/ = `project-model/src/main/resources/`, I/ = RS/i18n/, U/ = `ui-components/src/main/java/com/pocketstudio/ui/`, C/ = `engine/src/main/cpp/core/`.
Un grave, seul : s'ouvre tout de suite, devant les vagues 2 et 3. `AppRoot.kt` est tenu ensuite par REP-APPROOT : ce lot doit être entré avant. Aucun texte neuf. `TutoResume.kt` et `TutoPanel.kt` sont à d'autres lots : passer par un paramètre de `startTuto`.

## Défauts, dans l'ordre (« doute » = rejouer d'abord : vert d'emblée = « déjà fait », avec le test en preuve)
1. **T17-03** (grave) Quand je touche « Recommencer le tuto », je suis au chapitre 1 avec une chanson vide. Où : A/ui/AppRoot.kt:2344 `restartTuto` → `startTuto` (l. 1046) commence par `TutoResume.pick` (A/tuto/TutoResume.kt:16), qui reprend le chapitre en cours. Réparation : un paramètre qui saute la reprise. Trois boutons : `tuto_restart_quit` (AppRoot l. 3059), `tuto_restart` et `tuto_restart_finished` (TutoPanel l. 2291, 1943). Rouge déjà écrit : `git cherry-pick e49ef0ba3` (T17TutoRestartTest). Tests anciens : Zone3Round3LogicTest:104-107, Tour9L14TutoEndTest, T9S4EndButtonsWholeTest, Tour9L14TutoPanelTest, Tour6TutoPanelCloseTest, L29Tuto2UnderWayTest : à garder verts.

Détail et preuves : `docs/audits/ultra/tri-tour17/TRI.md` (chercher l'identifiant).

## Fichiers permis
`app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt` ; `app/src/test/java/com/pocketstudio/app/human/Zone3Round3LogicTest.kt` ; `app/src/test/java/com/pocketstudio/app/nav/Tour9L14TutoEndTest.kt` ; `app/src/test/java/com/pocketstudio/app/tuto/{T9S4EndButtonsWholeTest,Tour9L14TutoPanelTest,Tour6TutoPanelCloseTest,L29Tuto2UnderWayTest}.kt`
Neufs : tests `RepT17Reprise*Test.kt` ; `app/src/test/java/com/pocketstudio/app/human/T17TutoRestartTest.kt` ; `docs/decisions/rep-t17-reprise.md` ; `docs/audits/ultra/rep-t17-reprise-rapport.md` et `docs/audits/ultra/rep-t17-reprise-relecture.md`.
## Interdits
Tout autre fichier, d'abord `TopBar.kt`, `Spaces.kt`, `RhythmViewModel.kt`, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté, aucun test neuf qui hérite de `HumanTester`.

## Travail et tests de fin
Par défaut : commit « rouge: <sujet> », puis « vert: <même sujet> ». État écrit « tenté », jamais « corrigé ». Les détails passent après tout le reste ; au message « rends la main », finir le défaut en cours et dire ce qui reste.
Aucun texte neuf. Captures : les regarder, ne pas les commiter (REP-CAPTURES le fait).
Fin : `scripts/bench/gradle-file.sh :app:testDebugUnitTest` avec `--tests` pour `RepT17Reprise*`, `T17*` et : Zone3Round3LogicTest, Tour9L14TutoEndTest, T9S4EndButtonsWholeTest, Tour9L14TutoPanelTest, Tour6TutoPanelCloseTest, L29Tuto2UnderWayTest ; `./gradlew :project-model:test --tests '*I18nCatalogTest' :app:testDebugUnitTest --tests 'com.pocketstudio.app.CountWordsTest' --tests '*TutoReadabilityBudgetTest' --tests '*TutoLot4Test' --tests '*Coquille2SeatTest'` (pré-vol « textes ») ; `scripts/bench/garde-transverse.sh` en entier ; `scripts/bench/tuto-sweep.sh` (0 chapitre bloqué, 0 grave neuf).
Puis : `rep-t17-reprise-rapport.md` (« tests: <filtres> » ou « tests: aucun : <raison> », « fichiers: <ceux de la fiche> », « chemin: <écran> | test: Classe#méthode ») ; relecture neuve par un sous-agent, seule dans le dernier commit (`rep-t17-reprise-relecture.md` : « relu : <sha> », dernière ligne « Verdict : 0 bloquant, 0 grave ») ; `ANDROID_HOME=/opt/android-sdk scripts/bench/pre-vol.sh rep t17-reprise` dit PRÊT, lancé depuis une copie à jour de l'intégration.

**Demander au chef.** Un fichier hors de ta liste, un doute sur la phrase d'acceptation, un conflit avec un autre lot, un test qui casse hors de ta zone : tu laisses ce point, tu finis le reste, et tu le dis dans ton seul message. Aucun complément n'arrive par message : le chef réécrit la fiche. Jamais de question à Benjamin, jamais de décision hors de ta fiche.
**Travailler en silence.** Aucun récit, aucun résumé, aucun texte pour Benjamin dans ta discussion. Un seul message au chef (`send_message`), à la fin, une ligne : « fini <sha> », suivi des points laissés et des clés orphelines, ou « bloqué : … » si rien n'avance. Pas de « prêt ». Sorties de commandes filtrées (`tail`, `grep`).
**Regrouper ses lectures.** Chaque appel repaie toute ta mémoire. Liste d'abord ce qu'il te faut voir, puis demande tout en un seul appel (plusieurs tranches de fichiers, plusieurs recherches) ; un appel pour une seule lecture seulement quand rien d'autre n'est à lire. Toujours par tranches de lignes ou par recherche : jamais en entier un fichier de plus de 2 000 lignes.
