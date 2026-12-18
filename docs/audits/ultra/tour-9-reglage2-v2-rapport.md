# Tour 9, lot RÉGLAGE 2 (v2) : rapport

Branche `eq/tour-9-reglage2-v2` (aussi `eq/reglage2-v2`), depuis `debdd395`. Détail : `docs/audits/ultra/reglage2.md`.

- V1 : un test de l'appli rouge puis vert à sa seule relance ne rougit plus la CI (plugin org.gradle.test-retry 1.6.6,
  `-Ptest.retry` dans les lots CI, maxRetries 1, failOnPassedAfterRetry false, mergeReruns) ; liste des relancés en
  artefact `tests-relances` et dans le résumé du job. Preuve : sans plugin « 1 failed », exit 1 ; avec, « 2 tests
  completed, 1 failed », exit 0, un seul `<testcase>` avec `<flakyFailure>`.
- Garde du marbre : `scripts/ci/garde-marbre.py` dans Quick checks ; ligne retirée ou changée de CLAUDE.md ou
  docs/REGLES-CHEF.md sans citation (entière, ou au moins 30 signes) dans une ligne ajoutée de docs/DECISIONS.md :
  refusée ; ajout pur ou ligne déplacée mot pour mot : passe. Rouge 707b3d2a, vert e75d4aba ; rouge 52576264,
  vert 1ae14869 (lignes « -- »).
- Paires rouge/vert refaites (v2) : juge du chantier au même compte que la base debdd395 (84), aucune alerte de paire.
- Rouge CI 1162 (sauts par assumption pris pour des @Ignore sous test-retry) : `shards.py check
  --ignores-from-source` compte les @Ignore dans les sources ; rouge 1966a57c4, 70371fa1b et 92d92169f, rejeu CI 1162 : 151 → 0 problème.
- pytest scripts/ci : 25 verts ; shards.py policy OK ; garde-transverse vert.

Ce qui n'est pas vert : rien dans le lot. Limites notées : en workflow_dispatch, seul head^1..head est vérifié ;
30 signes de n'importe quelle ligne ajoutée de DECISIONS suffisent.

tests: aucun : lot de la CI (workflow, plugin Gradle, garde du marbre), joué par scripts/ci/test_garde_marbre.py, la preuve V1 sur branche jetable et garde-transverse.sh
fichiers: .github/workflows/ci.yml THIRD_PARTY.md app/build.gradle.kts build.gradle.kts gradle/libs.versions.toml scripts/ci/garde-marbre.py scripts/ci/test_garde_marbre.py scripts/ci/shards.py docs/audits/ultra/reglage2.md docs/audits/ultra/tour-9-reglage2-v2-rapport.md docs/audits/ultra/tour-9-reglage2-v2-relecture.md

## Chemins

- chemin: tous les tests de l'appli en CI, relancés une fois si rouges | test: RecetteRepriseTest#oneControlPerEnteredCorrectionAndTheTwelveWaiting
