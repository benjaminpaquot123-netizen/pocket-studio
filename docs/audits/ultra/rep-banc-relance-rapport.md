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
