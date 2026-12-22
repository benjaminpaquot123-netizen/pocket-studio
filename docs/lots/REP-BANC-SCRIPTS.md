# REP-BANC-SCRIPTS : les scripts du banc des sièges

Rôle : CORRECTEUR. Vague 2. Branche `eq/rep-banc-scripts`, partie de la tête de `eq/rep-textes-0` tant que la vague du tour 17 joue, sinon de l'intégration `ccr-80af1a1b-mn0wec` ; fusionner l'intégration avant la relecture. Durée prévue 105 min, prix prévu 8 $.
N'attend pas le tour 17 ; part quand les lots de la vague d'avant qui tiennent les mêmes fichiers sont entrés. Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, B/ et BT/ = `app/src/{benTest,test}/java/com/pocketstudio/bentest/`, PM/ et TM/ = `project-model/src/{main,test}/kotlin/com/pocketstudio/model/`, RS/ = `project-model/src/main/resources/`, I/ = RS/i18n/, U/ = `ui-components/src/main/java/com/pocketstudio/ui/`, C/ = `engine/src/main/cpp/core/`.

## Défauts, dans l'ordre (« doute » = rejouer d'abord : vert d'emblée = « déjà fait », avec le test en preuve)
1. **T12-47** (détail) Banc : une commande autre que human-act lancée par un siège est refusée, ou signalée par la sortie de siège. Où : scripts/bench/sortie-de-siege.py:11-12 ne regarde que les fichiers changés ; rien sur les commandes dans scripts/ ; tri-tour16/TRI.md:13 : 9 sièges.
2. **T12-88** (détail) Banc : `mesures.json` existe quand le siège écrit son rapport, et ses buts disent le même verdict que lui. Où : scripts/human-tester.sh:70-79 : seat-metrics.py ne part qu'à la fin du lot (trap EXIT). L'écart de verdict n'est pas rejouable.
3. **T12-89** (détail) Banc : le self-test finit dans la limite du shell (10 min), ou reprend où il s'est arrêté. Où : scripts/bench/selftest.sh : 4 passes Gradle enchaînées, sans reprise (seulement `--cas`) ; docs/AIDE-FUSIONS-TESTS.md:100 dit environ 40 min. Contournement : arrière-plan.
4. **T12-87** (détail, doute) Banc : le premier « regarde » d'un siège répond en moins d'une minute. Où : scripts/human-act.py:185 attend jusqu'à 900 s ; un banc absent est dit tout de suite (:178-184) et le démarrage est mesuré (HumanTester.kt:228), mais rien ne garantit la minute. Durée d'aujourd'hui non mesurée.
5. **PREVOL-257** (gêne) Banc : le pré-vol d'un lot dont l'ancêtre est déjà entré ne le refuse plus pour les fichiers de cet ancêtre. Où : scripts/bench/pre-vol.sh:257 (`git merge-base`) ne garde qu'un des deux ancêtres communs, le plus vieux. Preuve : docs/audits/ultra/PAQUET-41.md:29. Un vrai fichier hors liste reste refusé (test pour les deux cas).

Détail de chaque ligne : `docs/audits/ultra/prep-reparations/R8-banc.md` (chercher l'identifiant).

## Fichiers permis
`scripts/bench/{sortie-de-siege,seat-metrics,test_constate}.py` ; `scripts/bench/selftest.sh` ; `scripts/human-tester.sh` ; `scripts/human-act.py` ; `docs/AIDE-FUSIONS-TESTS.md` ; `scripts/bench/pre-vol.sh` et `scripts/bench/test_portail4.py` (défaut 5)
Neufs : tests `RepBancScripts*Test.kt` ; `docs/decisions/rep-banc-scripts.md` ; `docs/audits/ultra/rep-banc-scripts-rapport.md` et `docs/audits/ultra/rep-banc-scripts-relecture.md`.
## Interdits
Tout autre fichier, d'abord `AppRoot.kt`, `AppSpaces.kt`, `TopBar.kt`, `Spaces.kt`, `RhythmViewModel.kt`, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté, aucun test neuf qui hérite de `HumanTester`.

## Travail et tests de fin
Par défaut : commit « rouge: <sujet> », puis « vert: <même sujet> ». État écrit « tenté », jamais « corrigé ». Les détails passent après tout le reste ; au message « rends la main », finir le défaut en cours et dire ce qui reste.
Fin : `python3 scripts/bench/test_constate.py` ; `python3 scripts/bench/test_portail4.py` ; `scripts/bench/selftest.sh`.
Puis : `rep-banc-scripts-rapport.md` (« tests: <filtres> » ou « tests: aucun : <raison> », « fichiers: <ceux de la fiche> », « chemin: <écran> | test: Classe#méthode ») ; relecture neuve par un sous-agent, seule dans le dernier commit (`rep-banc-scripts-relecture.md` : « relu : <sha> », dernière ligne « Verdict : 0 bloquant, 0 grave ») ; `ANDROID_HOME=/opt/android-sdk scripts/bench/pre-vol.sh rep banc-scripts` dit PRÊT, lancé depuis une copie à jour de l'intégration (de `eq/rep-textes-0` tant que ce micro-lot n'est pas entré).

**Demander au chef.** Un fichier hors de ta liste, un doute sur la phrase d'acceptation, un conflit avec un autre lot, un test qui casse hors de ta zone : tu laisses ce point, tu finis le reste, et tu le dis dans ton seul message. Aucun complément n'arrive par message : le chef réécrit la fiche. Jamais de question à Benjamin, jamais de décision hors de ta fiche.
**Travailler en silence.** Aucun récit, aucun résumé, aucun texte pour Benjamin dans ta discussion. Un seul message au chef (`send_message`), à la fin, une ligne : « fini <sha> », suivi des points laissés et des clés orphelines, ou « bloqué : … » si rien n'avance. Pas de « prêt ». Sorties de commandes filtrées (`tail`, `grep`).
**Regrouper ses lectures.** Chaque appel repaie toute ta mémoire. Liste d'abord ce qu'il te faut voir, puis demande tout en un seul appel (plusieurs tranches de fichiers, plusieurs recherches) ; un appel pour une seule lecture seulement quand rien d'autre n'est à lire. Toujours par tranches de lignes ou par recherche : jamais en entier un fichier de plus de 2 000 lignes.
