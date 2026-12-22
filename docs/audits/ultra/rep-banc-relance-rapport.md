# REP-BANC-RELANCE : rapport

tests: aucun : lot de la CI, aucun code ni test de l'appli touché (tests du lot : python3 -I scripts/ci/test_garde_workflow.py, python3 -I scripts/ci/test_tests_relances.py)
chemin: CI, un test ordinaire garde son verdict avec la relance allumée (joué avec -Ptest.retry) | test: RepBancSiegesWaitTest#theSecondsWaitedAreGivenToTheExport
fichiers: .github/workflows/ci.yml app/build.gradle.kts scripts/ci/garde-workflow.py scripts/ci/tests-relances.py scripts/ci/test_garde_workflow.py scripts/ci/test_tests_relances.py docs/audits/ultra/rep-banc-relance-rapport.md docs/audits/ultra/rep-banc-relance-relecture.md

Branche `eq/rep-banc-relance`. Le lot ne touche que la CI : ni l'appli, ni un test existant. États : « tenté », la CI d'un paquet doit encore le constater.

| Défaut | État | Rouge → vert | Test qui le garde |
|---|---|---|---|
| D1, relance éteinte | tenté | 02548e3ab → 4ee4bc66 | `test_garde_workflow.py` (FR-6), `test_tests_relances.py` |
| D2, artefacts écrasés | tenté | 02548e3ab → 4ee4bc66 | `test_garde_workflow.py` (FR-7), `test_tests_relances.py` |

## Preuve d'abord (phrase 1), sur l'appli, avec `-Ptest.retry`
Un test sonde, retiré depuis, joué à côté de vraies classes par `:app:testDebugUnitTest` :

- Lot vert : sortie 0. Le test tombé puis passé est écrit `flakyFailure`. Les sauts par `assume` gardent leur raison (`BenchShareMenuPicksTest#drive`, `RepBancSiegesWaitTest#drive`) ; l'`@Ignore` de `Zone3DialogDiagTest` reste sans raison, comme avant.
- Lot avec un vrai rouge : BUILD FAILED, sortie 1, le test rouge joué deux fois exactement.
- Projet jouet, sept cas : raison gardée, instable vert ; rouge deux fois, rouge puis sauté, rouge à la mise en place de la classe et machine Java tombée font tous échouer.

Cause de la raison perdue : Gradle ne reconnaît le relanceur que par son nom de classe et lui cache les échecs d'`assume`. `KeepAssumptionReason` (`app/build.gradle.kts`) se place entre les deux.

## Contrôles de fin
- `test_garde_workflow.py` (18 tests), `test_tests_relances.py` (18), `test_etendue.py` (53), `shards.py policy` et `selftest` : verts.
- `controles-rapides.sh` : vert. `pre-vol.sh` : PRÊT avant la relecture.
- `liste` jouée sur les vrais XML de l'appli : l'instable est nommé, le vrai rouge ne l'est pas.

## Après la première relecture (f778496b → 20f5dbab)
- Grave : un test rouge à la tentative 1, puis sauté ou absent à la tentative 2, disparaissait. `reprise` le nomme maintenant et rougit.
- Moyen : les copies abîmées que la garde acceptait (réglage doublé ou mort, sortie avalée, `continue-on-error`, drapeau en deux mots) sont refusées, un test par famille.
- Second passage (1436cc2c → e3498f66) : un test rouge puis sauté dans un même job, puis sauté ou absent à la tentative suivante, reste un rouge ; la garde refuse aussi un contrôle éteint par `if:`, un `|| true` après Gradle et un réglage réécrit plus bas.

## Ce qui n'est pas vert ou pas mesuré
- Aucune vraie CI n'a joué ce code : ni une relance GitHub à deux tentatives, ni le téléchargement par numéro.
- Une classe qui échoue à sa mise en place puis passe est jouée sur le projet jouet et de faux XML, pas sur l'appli.
- Plus de 10 rouges dans un lot : la règle du relanceur est de ne rien relancer ; pas rejoué.
- `shards.py durations` compterait deux fois un lot joué à deux tentatives (fichier interdit ici) : il fausse le partage, jamais le verdict.
- `ci-rouge.sh` lit l'alias `unit-test-reports` : sur une CI devenue verte à la tentative 2, il montre encore les rouges de la première.
- La raison gardée tient à l'intérieur de Gradle et du relanceur : si une mise à jour les déplace, `liste` rougit.
