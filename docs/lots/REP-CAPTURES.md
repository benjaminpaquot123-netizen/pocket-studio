# REP-CAPTURES : les captures d'écran périmées

Rôle : CORRECTEUR. Vague 5. Branche `eq/rep-captures`, partie de l'intégration `ccr-80af1a1b-mn0wec` du moment. Durée prévue 85 min, prix prévu 4 $.
En tout dernier, quand plus aucun lot REP n'est ouvert. Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, B/ et BT/ = `app/src/{benTest,test}/java/com/pocketstudio/bentest/`, PM/ et TM/ = `project-model/src/{main,test}/kotlin/com/pocketstudio/model/`, RS/ = `project-model/src/main/resources/`, I/ = RS/i18n/, U/ = `ui-components/src/main/java/com/pocketstudio/ui/`, C/ = `engine/src/main/cpp/core/`.

## Défauts, dans l'ordre (« doute » = rejouer d'abord : vert d'emblée = « déjà fait », avec le test en preuve)
1. **L-B6** (gêne) Les captures de référence montrent l'appli d'aujourd'hui : la CI dit « 0 différente, 0 sans référence ». Où : 316 = docs/audits/ultra/EN-COURS.md:416, :419 (CI 1225, 2026-12-17). Évolution : 11 à 13 (09-12), 121 à 124 (11-12), 309 (CI 1211), 316. Comptage : scripts/screenshot-diff.py, étape « Screenshots that changed » (.github/workflows/ci.yml:356) ; périmées = différentes + sans référence (scripts/bench/paquet-verifie.sh:168-182). ….

Détail de chaque ligne : `docs/audits/ultra/prep-reparations/R8-banc.md` (chercher l'identifiant).

## Fichiers permis
`app/screenshots/**`
## Interdits
Tout autre fichier, d'abord `AppRoot.kt`, `AppSpaces.kt`, `TopBar.kt`, `Spaces.kt`, `RhythmViewModel.kt`, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté.

## Méthode et tests de fin
Celle de `docs/lots/CAPTURES.md` : `recordRoborazziDebug` par lots de classes, puis chaque groupe regardé en paires avant/après, image entière ; un écart sans cause connue va dans une liste SUSPECT, jamais dans git. Tests de fin : `scripts/bench/gradle-file.sh :app:verifyRoborazziDebug`.

**Demander au chef.** Un fichier hors de ta liste, un doute sur la phrase d'acceptation, un conflit avec un autre lot, un test qui casse hors de ta zone : une ligne au chef (`send_message`), puis tu continues le reste de ta fiche en attendant sa réponse. Jamais de question à Benjamin, jamais de décision hors de ta fiche.
**Travailler en silence.** Aucun récit, aucun résumé, aucun texte pour Benjamin dans ta discussion. Tu n'écris qu'au chef, une ligne, à trois moments : « prêt », « demande / bloqué », « fini ». Sorties de commandes filtrées (`tail`, `grep`). (Aujourd'hui, `CLAUDE.md` : pas de « prêt ».)
**Regrouper ses lectures.** Chaque appel repaie toute ta mémoire. Liste d'abord ce qu'il te faut voir, puis demande tout en un seul appel (plusieurs tranches de fichiers, plusieurs recherches) ; un appel pour une seule lecture seulement quand rien d'autre n'est à lire. Toujours par tranches de lignes ou par recherche : jamais en entier un fichier de plus de 2 000 lignes.
