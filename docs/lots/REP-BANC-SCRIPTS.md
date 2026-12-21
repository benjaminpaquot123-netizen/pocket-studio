# REP-BANC-SCRIPTS : les scripts du banc des sièges

Rôle : CORRECTEUR. Vague 2. Branche `eq/rep-banc-scripts`, partie de l'intégration `ccr-80af1a1b-mn0wec` du moment. Durée prévue 105 min, prix prévu 8 $.
N'attend pas le tour 17 ; part quand les lots de la vague d'avant qui tiennent les mêmes fichiers sont entrés. Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, B/ et BT/ = `app/src/{benTest,test}/java/com/pocketstudio/bentest/`, PM/ et TM/ = `project-model/src/{main,test}/kotlin/com/pocketstudio/model/`, RS/ = `project-model/src/main/resources/`, I/ = RS/i18n/, U/ = `ui-components/src/main/java/com/pocketstudio/ui/`, C/ = `engine/src/main/cpp/core/`.

## Défauts, dans l'ordre (« doute » = rejouer d'abord : vert d'emblée = « déjà fait », avec le test en preuve)
1. **T12-47** (détail) Banc : une commande autre que human-act lancée par un siège est refusée, ou signalée par la sortie de siège. Où : scripts/bench/sortie-de-siege.py:11-12 ne regarde que les fichiers changés ; rien sur les commandes dans scripts/ ; tri-tour16/TRI.md:13 : 9 sièges.
2. **T12-88** (détail) Banc : `mesures.json` existe quand le siège écrit son rapport, et ses buts disent le même verdict que lui. Où : scripts/human-tester.sh:70-79 : seat-metrics.py ne part qu'à la fin du lot (trap EXIT). L'écart de verdict n'est pas rejouable.
3. **T12-89** (détail) Banc : le self-test finit dans la limite du shell (10 min), ou reprend où il s'est arrêté. Où : scripts/bench/selftest.sh : 4 passes Gradle enchaînées, sans reprise (seulement `--cas`) ; docs/AIDE-FUSIONS-TESTS.md:100 dit environ 40 min. Contournement : arrière-plan.
4. **T12-87** (détail, doute) Banc : le premier « regarde » d'un siège répond en moins d'une minute. Où : scripts/human-act.py:185 attend jusqu'à 900 s ; un banc absent est dit tout de suite (:178-184) et le démarrage est mesuré (HumanTester.kt:228), mais rien ne garantit la minute. Durée d'aujourd'hui non mesurée.

Détail de chaque ligne : `docs/audits/ultra/prep-reparations/R8-banc.md` (chercher l'identifiant).

## Fichiers permis
`scripts/bench/{sortie-de-siege,seat-metrics,test_constate}.py` ; `scripts/bench/selftest.sh` ; `scripts/human-tester.sh` ; `scripts/human-act.py` ; `docs/AIDE-FUSIONS-TESTS.md`
Neufs : tests `RepBancScripts*Test.kt` ; notes `docs/decisions/rep-banc-scripts.md`.
## Interdits
Tout autre fichier, d'abord `AppRoot.kt`, `AppSpaces.kt`, `TopBar.kt`, `Spaces.kt`, `RhythmViewModel.kt`, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté.

## Travail et tests de fin
Par défaut : commit « rouge: <sujet> », puis « vert: <même sujet> ». État écrit « tenté », jamais « corrigé ». Les détails passent après tout le reste ; au message « rends la main », finir le défaut en cours et dire ce qui reste.
Fin : `python3 scripts/bench/test_constate.py` ; `scripts/bench/selftest.sh` ; relecture neuve par un sous-agent ; `scripts/bench/pre-vol.sh`.

**Demander au chef.** Un fichier hors de ta liste, un doute sur la phrase d'acceptation, un conflit avec un autre lot, un test qui casse hors de ta zone : une ligne au chef (`send_message`), puis tu continues le reste de ta fiche en attendant sa réponse. Jamais de question à Benjamin, jamais de décision hors de ta fiche.
**Travailler en silence.** Aucun récit, aucun résumé, aucun texte pour Benjamin dans ta discussion. Tu n'écris qu'au chef, une ligne, à trois moments : « prêt », « demande / bloqué », « fini ». Sorties de commandes filtrées (`tail`, `grep`). (Aujourd'hui, `CLAUDE.md` : pas de « prêt ».)
**Regrouper ses lectures.** Chaque appel repaie toute ta mémoire. Liste d'abord ce qu'il te faut voir, puis demande tout en un seul appel (plusieurs tranches de fichiers, plusieurs recherches) ; un appel pour une seule lecture seulement quand rien d'autre n'est à lire. Toujours par tranches de lignes ou par recherche : jamais en entier un fichier de plus de 2 000 lignes.
