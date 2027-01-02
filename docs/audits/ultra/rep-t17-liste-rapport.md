# Rapport du lot REP-T17-LISTE (correcteur)

Branche `eq/rep-t17-liste`, partie de `eq/rep-t17-annuler` `2c86eff50`. Intégration `origin/ccr-80af1a1b-mn0wec` fusionnée (déjà dedans).
État : LISTE-1 « tenté », jamais « corrigé » (un testeur neuf doit le constater).

## Verdict : la cause est dans le banc, pas dans l'appli (mesuré)

Un téléphone ne peut pas montrer ce défaut. La correction est quand même dans l'appli (`ProjectsViewModel.kt`), parce que c'est là qu'elle protège tous les tests d'un coup ; sur un téléphone elle ne change rien.

Cause exacte :
- La liste des morceaux est relue sur le fil de travail du catalogue (`ProjectsViewModel.refreshNow`, `Dispatchers.IO`), et `_state.update` y est fait.
- `ui/AppRoot.kt` l. 1184 écoute `projectsVm.state` par `collectAsStateWithLifecycle()`. Sous la règle de test Compose (`createAndroidComposeRule`), les effets tournent sans fil à eux (`ApplyingContinuationInterceptor`, non confiné) : l'écouteur est donc réveillé sur le fil de travail, là où la valeur est envoyée.
- Quand ce réveil tombe pendant que le fil principal compose la fenêtre « Mes projets » qui vient de s'ouvrir, la page est dessinée avec l'ancienne liste (1 morceau), et l'avis de changement, traité sur le fil de travail, passe avant que la page neuve soit inscrite : il est perdu. La page reste sur l'ancien morceau, pour de bon.
- Sur un téléphone, les écrans écoutent par le fil principal (`AndroidUiDispatcher`) : la valeur arrive entre deux dessins, rien ne se perd.

Mesures (miettes) :
- Reproduction : le vrai test seul, par lancements Gradle séparés : 1 rouge sur 9, 5 sur 45, 2 sur 19, 1 sur 19, 1 sur 12. Rouge = « la carte de « Ma chanson d'hier » est absente », 39,9 s contre 13 s.
- À l'état rouge : `vm.state` = 3 morceaux, `loading=false`, 1 abonné, cycle de vie RESUMED, fenêtre 360×780, liste 336×422 sans défilement, une seule carte. Rien ne la réveille : 3 s de plus, `invalidate`, `requestLayout`, `forceLayout` partout, `vm.refresh()`.
- Écarté : « la liste garde sa place sur l'ancien premier élément ». `ProjectsScreen` seul, de 1 à 3 morceaux, montre les 3 ; liste pleine, un neuf en tête se voit.
- Sonde dans `ProjectsScreen` (retirée) : au rouge, la page n'est composée qu'une fois, avec 1 morceau ; jamais recomposée avec 3. La liste elle-même n'y est pour rien.
- Sonde sur `state` (retirée), au rouge : « deliver n=3 » sur `DefaultDispatcher-worker-2`, 8 ms après l'ouverture de l'écoute et 6 ms avant « compose ProjectsScreen projects=1 » sur le fil principal. Au vert : même fil de travail, mais 13 ms avant la composition, qui voit 3.
- Même sonde, chemin du téléphone (activité Robolectric, `setContent`, sans règle de test) : contexte `AndroidUiDispatcher`, « deliver n=2 » sur le fil principal, page recomposée avec 2.

## Correction

`ProjectsViewModel.state` prévient désormais tout écouteur sur le fil principal : si la valeur arrive sur un autre fil, elle passe par `Dispatchers.Main.immediate` ; déjà sur le fil principal, rien ne change. `state.value` est inchangé.

| Défaut | État | Preuve |
|---|---|---|
| LISTE-1 | tenté | `RepT17ListeMainThreadTest#theListIsToldOnTheMainThreadWhoeverListens` : rouge à chaque fois avant (« 0 songs on DefaultDispatcher-worker-1, 2 songs on DefaultDispatcher-worker-1 »), vert après |

Preuves :
- `RepT17RetourRougesTest#t17_59_continueAfterPadLiveGivesTheLastSongBack` : 40 verts sur 40 lancements séparés (avant : environ 1 rouge sur 8). Le test n'a pas été touché.
- `com.pocketstudio.app.projects.*`, `RepT17RetourRougesTest`, `BenchProjectsListTest` : 115 verts, 0 rouge, 1 sauté (`ProjectSwitchLoopTest#drive`, siège, sauté avant ce lot).

## Restes

- Même cause possible ailleurs : tout modèle qui change son état sur un fil de travail et qu'un écran écoute sous la règle de test Compose (`libraryVm`, `rhythmVm`, et les autres). Non mesuré, hors liste. Une réparation d'un coup serait dans le banc (`AppHarness`, hors liste) : faire tourner les effets des tests sur le fil principal.
- `ui/AppRoot.kt` : rien à changer.

## Ce qui n'est pas vert

Rouges hérités, notés, non réparés, non rejoués ici : `F58HindiSimpleTest`, `AccessibilityScanTest` (mixer_export), `Coquille5BackFromNotesTest`, `RepRestesCWordsTest.noFrenchWordIsDead`, `I18nCatalogTest.noTranslationIsLeftUnused` (clés orphelines d'autres lots).
La garde transverse n'a pas été jouée : ni interface ni texte changés.

tests: --tests '*RepT17ListeMainThreadTest' --tests '*RepT17RetourRougesTest' --tests 'com.pocketstudio.app.projects.*'

fichiers: app/src/main/java/com/pocketstudio/app/projects/ProjectsViewModel.kt, app/src/test/java/com/pocketstudio/app/projects/RepT17ListeMainThreadTest.kt, docs/audits/ultra/rep-t17-liste-rapport.md, docs/audits/ultra/rep-t17-liste-relecture.md

chemin: Accueil, « Mes projets » | test: RepT17ListeMainThreadTest#theListIsToldOnTheMainThreadWhoeverListens
