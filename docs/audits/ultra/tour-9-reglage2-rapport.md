# Tour 9 : lot « reglage2 » (rapport)

Base : `ccr-80af1a1b-mn0wec`. Branche : `eq/tour-9-reglage2` (travail de `eq/reglage2`). Outillage CI seulement, rien dans l'appli.

- Relance unique des tests de l'appli en CI (plugin test-retry) : vert 38841e9e5.
- Garde du marbre (`scripts/ci/garde-marbre.py`) : rouge ebb51e9e1, vert 8499936a0 ; lignes « -- » : rouge 1ec2cecbf, vert 2ab7e0c81 (pytest `scripts/ci/test_garde_marbre.py`).

tests: *RecetteRepriseTest

fichiers: .github/workflows/ci.yml, THIRD_PARTY.md, app/build.gradle.kts, build.gradle.kts, gradle/libs.versions.toml, scripts/ci/garde-marbre.py, scripts/ci/test_garde_marbre.py, docs/audits/ultra/reglage2.md

## Chemins
chemin: Recette de reprise (BenStudio Test) | test: RecetteRepriseTest#oneControlPerEnteredCorrectionAndTheTwelveWaiting
