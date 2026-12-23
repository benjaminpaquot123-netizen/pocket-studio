# Relecture neuve du lot REP-T17-LISTE

relu : f483a5af849a165b3c9437f2ef14b74ee9921360

Relecteur neuf, lecture seule de `2c86eff50..f483a5af8`, rien lancé, rien modifié. Aucun code changé après.

Vérifié :
- Les seuls écouteurs de `ProjectsViewModel.state` dans l'appli sont trois `collectAsStateWithLifecycle()` (`ui/AppRoot.kt:1184`, `ui/AppRoot.kt:2101`, `onboarding/LaunchChoice.kt:241`), tous sur le fil principal sur un téléphone. Le reste lit `state.value`, inchangé. Pas de changement sur téléphone.
- Dans les tests, les seuls autres écouteurs sont deux `collectAsState()` (`RepBarresProjectsTest.kt:132` et `:181`). Aucun `setMain(` dans `app/src`, aucun écouteur sur un fil de travail pendant que le fil principal attend : pas d'interblocage trouvé.
- `Looper.myLooper()` rend `null` sur un fil sans looper, donc le saut se fait. Annulation, exceptions et valeur la plus récente sont gardées.

Constats, tous mineurs, non corrigés :
- `ProjectsViewModel.kt:115-120` : un futur écouteur qui vérifie son contexte (`flow { emitAll(vm.state) }`) lèverait « Flow invariant is violated » quand une valeur arrive d'un fil de travail. Aucun usage de ce genre aujourd'hui.
- `ProjectsViewModel.kt:118-119` : un futur écouteur hors fil principal attendra le fil principal à chaque valeur ; un test qui bloquerait le fil principal sans vider le looper resterait pendu. Aucun cas existant.
- `ProjectsViewModel.kt:108-113` : « On a phone … nothing changes there » est vrai pour les trois écouteurs actuels, pas pour tout écouteur à venir.
- `RepT17ListeMainThreadTest.kt:43-48` : le test attend exactement 2 morceaux, sous 10 s ; `>= 2` serait plus solide.
- `RepT17ListeMainThreadTest.kt:33-53` : le modèle n'est pas fermé à la fin du test.
- `RepT17ListeMainThreadTest.kt:32-52` : le test prouve le mécanisme (valeur livrée hors fil principal), pas la perte de l'avis pendant la composition ; cette part repose sur les sondes retirées et les 40 verts sur 40 du rapport. « Tenté » est le bon état. Le test ne peut pas passer par accident.
- Rapport, « Restes » : la même cause reste ouverte pour les autres modèles écoutés sous la règle de test Compose ; la vraie réparation serait dans le banc. À porter au tri.

Règles du projet : respectées (anglais dans le code, aucun nom de modèle, aucun audio, secret ni lien).

Verdict : 0 bloquant, 0 grave
