# FIX-CM2 : mots anglais laissés dans les libellés de partie (CI 925)

## Rouge
`./gradlew :project-model:test --tests '*Tour6LanguagesTest*'` : 9 tests, 1 échec.
`theSeatsEnglishWordsAreSaidInTheirLanguage` : « English words left (2) »
- id/parts : « bar » dans « Satu bar lebih sedikit » (Une mesure de moins)
- id/parts : « bar » dans « Satu bar lebih banyak » (Une mesure de plus)

Cause : les deux nouveaux boutons de COMPO-MODELE traduits en indonésien avec « bar » (anglais) ; le reste du catalogue indonésien dit « birama ».

## Vert
« Satu bar lebih sedikit » → « Kurang satu birama », « Satu bar lebih banyak » → « Tambah satu birama » (`id/parts.json`).
- Tour6LanguagesTest : 9/9 vert ; `:project-model:test` entier vert.
- app CountWordsTest vert ; `python3 scripts/ci/shards.py policy` OK.
- Test et liste d'exceptions inchangés.

## Relecture neuve
Sous-agent neuf : OK. Libellés naturels (verbe + nombre, usage des boutons −/+), « birama » partout ailleurs en indonésien, JSON valide, seules les deux valeurs changent.
