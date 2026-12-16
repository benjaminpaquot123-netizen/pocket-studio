# Réglage 2 : relance unique des tests instables + garde du marbre (lot banc, 2026-12-13)

Branche `eq/reglage2`, depuis `ccr-80af1a1b-mn0wec` (d7b2c2755).

## V1 : relance unique (org.gradle.test-retry 1.6.6, Apache-2.0)

- `app/build.gradle.kts` : avec `-Ptest.retry` (la CI seulement), `maxRetries = 1`, `failOnPassedAfterRetry = false`,
  `maxFailures = 10` (au-delà de 10 rouges, c'est une vraie panne : pas de relance, le job ne s'allonge pas),
  `reports.junitXml.mergeReruns = true` (les deux passages d'un test = un seul `<testcase>`, avec `<flakyFailure>`).
- Le plugin n'est que sur le portail Gradle ; `pluginManagement` essaie Maven Central avant lui, et Central répond
  429 aux adresses de nuage partagées (la compilation échoue au lieu de passer au portail). Le jar vient donc du
  `buildscript` racine (Google, copie Google de Central, portail ; sans Central) ; l'appli l'applique par son id.
- CI, job « Unit tests (shard k/6) » : `-Ptest.retry`, puis « Tests rerun once (flaky) » écrit
  `build/shard/relances.txt` (dans l'artefact du lot) et une alerte par test relancé. Job « Build, unit tests,
  screenshots » : « Tests rerun once, all shards » met la liste dans le résumé du passage et publie l'artefact
  `tests-relances`. La CI ne pousse rien. Aucune limite de temps changée.
- Contrôle « chaque classe a tourné une seule fois » : une classe relancée
  laisse un seul XML, et `read_suites` ne lit que `failure`/`error`, donc un vert-à-la-relance n'est pas rouge.
  Seul effet visible : le total « Tests : N » affiché compte le passage relancé en plus.

### Preuve (test jetable `Reglage2FlakyTest`, branche locale `jetable/reglage2-flaky`, jamais poussée)

Le test échoue si `/tmp/reglage2-flaky-marker` manque (et le crée), passe sinon.

| | Commande | Résultat |
|---|---|---|
| Avant (sans plugin) | `:app:testDebugUnitTest --tests '…Reglage2FlakyTest'` | `1 test completed, 1 failed`, BUILD FAILED, exit 1 (rouge) |
| Après (plugin) | idem `-Ptest.retry` | `2 tests completed, 1 failed`, exit 0 (vert) ; un seul `TEST-…Reglage2FlakyTest.xml`, un `<testcase>` avec `<flakyFailure>` ; `shards.read_suites` : 0 rouge |
| Étape CI simulée | le script de « Tests rerun once (flaky) » sur ce XML | `relances.txt` = `com.pocketstudio.app.Reglage2FlakyTest#failsOnceThenPasses	java.lang.AssertionError: first run fails on purpose` ; agrégat : résumé « 1 », et « 0 » sans liste |

## Garde du marbre

`scripts/ci/garde-marbre.py` (Quick checks, après `garde-integration.sh --fetch`) : toute ligne non vide retirée ou
changée de `CLAUDE.md` ou `docs/REGLES-CHEF.md` entre la base de la poussée (base de la PR, sinon `github.event.before`,
sinon la fourche avec l'intégration) et la tête doit soit réapparaître mot pour mot dans l'un des deux fichiers
(règle déplacée), soit être citée (entière, ou au moins 30 signes d'un seul tenant) dans une ligne ajoutée de
`docs/DECISIONS.md` de la même poussée ; sinon refus (`::error`). Ajout pur : passe. Tests :
`scripts/ci/test_garde_marbre.py` (10 cas, rouge au commit 707b3d2a, vert ensuite) ; sur l'historique réel,
`--base d7b2c2755~30` refuse 46 lignes changées sans citation.

## Fin de lot et relecture neuve (sous-agent, 2026-12-13)

Fin : `shards.py policy` OK (11 jobs, 6 lots, 50 min) ; `shards.py selftest` OK ; `pytest scripts/ci` 25 verts ;
`garde-transverse.sh` VERT (14 classes, 550 tests) ; `RecetteRepriseTest` vert ; `garde-marbre.py` sur la branche : 0 ligne.

Relecture : V1 sans défaut (un seul `<testcase>` par test relancé, rouge deux fois = rouge, YAML/heredoc justes,
chemin d'artefact juste, aucune limite de temps touchée). Garde du marbre :
1. Corrigé (rouge 52576264, vert 1ae14869) : une ligne de règle retirée commençant par « -- » passait pour un en-tête
   de diff (faux vert) ; seules les lignes des blocs `@@` comptent désormais.
2. Limite, non corrigée (hors fiche) : la CI ne tourne pas sur une poussée de l'intégration (`push` : `main` seul) ;
   en `workflow_dispatch` sur l'intégration, la base retombe sur `head^1`, donc seul le dernier commit est vérifié.
   Parade proposée au chef : avant de pousser l'intégration, `GARDE_MARBRE_BASE=origin/ccr-80af1a1b-mn0wec
   python3 scripts/ci/garde-marbre.py` (toute la poussée), dans le pré-vol.
3. Limite admise par la phrase d'acceptation : 30 signes communs avec n'importe quelle ligne ajoutée de DECISIONS
   suffisent (un chemin de fichier partagé peut faire passer une citation sans rapport).

## Rouge de paquet CI 1162 (2026-12-15)

Cause mesurée (mini-projet Gradle, plugin 1.6.6) : sous test-retry, un test sauté par assumption laisse
`<skipped/>` sans message, comme un @Ignore ; `shards.py check` comptait donc 150 classes « @Ignore en trop ».
Correction : `check --ignores-from-source app/src/test/java` (ci.yml) compte les @Ignore dans les sources des
classes qui sautent, plus dans le XML. Rouge 1966a57c4, vert 412840135 ; relecture neuve : 2 graves (classe déclarée dans un fichier d'un autre nom, `@Test @Ignore` sur une ligne, import aliasé), corrigés : rouge 70371fa1b, vert b301ce5fb ; seconde relecture : 1 grave (@Ignore de classe au-dessus d'un KDoc ou d'une annotation multiligne), rouge 92d92169f, vert commit suivant (déclaration cherchée dans tous les fichiers, commentaires retirés, @Ignore de classe = tous ses tests, classe introuvable = compte du XML ; racines test et sharedTest). Rejeu sur les XML
des 6 lots de la CI 1162 : 151 problèmes avant, 0 après (13 607 tests, 0 rouge).
