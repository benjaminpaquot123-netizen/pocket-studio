# FIX-CM2 : mots anglais laissés dans les libellés de partie (CI 925)

## Rouge
`./gradlew :project-model:test --tests '*Tour6LanguagesTest*'` : 9 tests, 1 échec.
`theSeatsEnglishWordsAreSaidInTheirLanguage` : « English words left (2) »
- id/parts : « bar » dans « Satu bar lebih sedikit » (Une mesure de moins)
- id/parts : « bar » dans « Satu bar lebih banyak » (Une mesure de plus)

Cause : les deux nouveaux boutons de COMPO-MODELE traduits en indonésien avec « bar » (anglais) ; le reste du catalogue indonésien dit « birama ».
