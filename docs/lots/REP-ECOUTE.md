# REP-ECOUTE : l'écoute en direct et le moteur

Rôle : CORRECTEUR. Vague 2. Branche `eq/rep-ecoute`, partie de l'intégration `ccr-80af1a1b-mn0wec` du moment. Durée prévue 90 min, prix prévu 8 $.
N'attend pas le tour 17 ; part quand les lots de la vague d'avant qui tiennent les mêmes fichiers sont entrés. Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, B/ et BT/ = `app/src/{benTest,test}/java/com/pocketstudio/bentest/`, PM/ et TM/ = `project-model/src/{main,test}/kotlin/com/pocketstudio/model/`, RS/ = `project-model/src/main/resources/`, I/ = RS/i18n/, U/ = `ui-components/src/main/java/com/pocketstudio/ui/`, C/ = `engine/src/main/cpp/core/`.

## Défauts, dans l'ordre (« doute » = rejouer d'abord : vert d'emblée = « déjà fait », avec le test en preuve)
1. **L-R2** (gêne) L'écoute en direct du banc joue aussi un morceau avec une chanson séparée. Où : engine/bench/ps_live.cpp:39 et 702-704 : « STEMS » ne sait que vider ; docs/lots/REMIX-SON-V377.md:20.
2. **T18-STEM** (gêne) Un stem que j'ai arrêté reste arrêté quand je change le tempo. Où : C/StemPlayer.cpp (`install`), dit par REMIX-SON-V377.
3. **L-R1** (détail) Une piste du Remix déjà finie ne repart pas toute seule quand je change le tempo pendant la lecture. Où : C/StemPlayer.cpp:221-235 : tout paquet remis pendant la lecture relance (`playing_ = true`), même la même chanson à un autre tempo. Introduit par 8e5d29746. Portée faible : seul cas trouvé, chanson finie puis tempo ralenti (lecture du code, non joué).
4. **REV-L1091** (détail, doute) Un triolet posé au bout de la boucle, puis la boucle du pad raccourcie : aucun coup ne déborde sur le tour suivant. Où : la pose est gardée (PM/Project.kt:366-368 `canSpread`), le raccourcissement non (`sanitized` 278-296, `withSteps` 303, `uncovered` 516) ; effet au son non prouvé (moteur non lu jusqu'au bout).

Détail de chaque ligne : `docs/audits/ultra/prep-reparations/R6-live-remix-moteur.md`, `R7-promesses-retours.md` (chercher l'identifiant).

## Fichiers permis
`engine/bench/ps_live.cpp` ; `scripts/live-bench.sh` ; `engine/src/main/cpp/core/StemPlayer.cpp` ; `engine/src/main/cpp/core/StemPlayer.h` ; `project-model/src/main/kotlin/com/pocketstudio/model/Project.kt` ; `engine/host-tests/engine_tests.cpp` ; `engine/host-tests/remixson_tests.inc`
Neufs : tests `RepEcoute*Test.kt` ; notes `docs/decisions/rep-ecoute.md`.
## Interdits
Tout autre fichier, d'abord `AppRoot.kt`, `AppSpaces.kt`, `TopBar.kt`, `Spaces.kt`, `RhythmViewModel.kt`, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté.

## Travail et tests de fin
Par défaut : commit « rouge: <sujet> », puis « vert: <même sujet> ». État écrit « tenté », jamais « corrigé ». Les détails passent après tout le reste ; au message « rends la main », finir le défaut en cours et dire ce qui reste.
Fin : `scripts/bench/gradle-file.sh :project-model:test` ; `./scripts/host-tests.sh` ; `./scripts/live-bench.sh` ; relecture neuve par un sous-agent ; `scripts/bench/pre-vol.sh`.

**Demander au chef.** Un fichier hors de ta liste, un doute sur la phrase d'acceptation, un conflit avec un autre lot, un test qui casse hors de ta zone : une ligne au chef (`send_message`), puis tu continues le reste de ta fiche en attendant sa réponse. Jamais de question à Benjamin, jamais de décision hors de ta fiche.
**Travailler en silence.** Aucun récit, aucun résumé, aucun texte pour Benjamin dans ta discussion. Tu n'écris qu'au chef, une ligne, à trois moments : « prêt », « demande / bloqué », « fini ». Sorties de commandes filtrées (`tail`, `grep`). (Aujourd'hui, `CLAUDE.md` : pas de « prêt ».)
**Regrouper ses lectures.** Chaque appel repaie toute ta mémoire. Liste d'abord ce qu'il te faut voir, puis demande tout en un seul appel (plusieurs tranches de fichiers, plusieurs recherches) ; un appel pour une seule lecture seulement quand rien d'autre n'est à lire. Toujours par tranches de lignes ou par recherche : jamais en entier un fichier de plus de 2 000 lignes.
