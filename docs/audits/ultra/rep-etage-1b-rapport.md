# REP-ETAGE-1B : deux rouges derrière les 105 classes (rapport)

Base : fe86f946af0077b9904f682cb7a8d5ea0dacbec2 (tête d'`eq/paquet-53b`, elle contient le paquet 52, 78733ee77a). Branche : `eq/rep-etage-1b`. Code testé : 36b7bbe39f. Tout est « tenté » (pas encore constaté par un testeur neuf). `engine/`, `project-model/` et les textes ne sont pas touchés.

tests: *T1802NewNameTest *C18t32RetourAssistantTest *RepEtage1bRetourOuvertureTest *C18t49QuitteViteTest *Tour10CoquilleLaunchTest *C18t24ProjetsTest
fichiers: app/src/main/java/com/pocketstudio/app/projects/ProjectGate.kt app/src/test/java/com/pocketstudio/app/journey/C18t32RetourAssistantTest.kt app/src/test/java/com/pocketstudio/app/journey/RepEtage1bRetourOuvertureTest.kt docs/decisions/rep-etage-1b.md docs/lots/REP-ETAGE-1B.md

## Liste des chemins

chemin: Ouverture du projet…, Retour pendant qu'un morceau neuf se lit | test: RepEtage1bRetourOuvertureTest#backWhileTheSongMadeIsStillReadLeadsHome
chemin: Ouverture du projet…, Retour pendant qu'un morceau qui joue tout seul se lit | test: RepEtage1bRetourOuvertureTest#aSongThatPlaysByItselfIsQuietOnceHome
chemin: Ouverture du projet…, morceau neuf sans Retour | test: RepEtage1bRetourOuvertureTest#withoutBackTheSongMadeShows
chemin: Ouverture du projet…, Retour au démarrage de l'appli | test: RepEtage1bRetourOuvertureTest#backAtTheStartOfTheAppLeavesIt
chemin: Assistant, retrouvé après une fermeture par Android | test: C18t32RetourAssistantTest#theAssistantIsStillThereAfterAKillOnASlowOpening

## Défauts

corrige: REP-ETAGE-1B-1 | gravité: moyen

| Point | Phrase | État | Preuve |
|---|---|---|---|
| 1 | Quand je fais Retour depuis une chanson neuve, je reviens à l'accueil, quoi que j'aie fait avant. | tenté : **défaut de l'appli**, corrigé dans `ProjectGate.kt` | `backWhileTheSongMadeIsStillReadLeadsHome`, rouge à chaque fois avant, vert après. |
| 2 | Quand Android ferme l'appli pendant l'assistant, je le retrouve, ou l'appli me dit pourquoi. | tenté : **défaut du test**, l'appli n'est pas changée | `theAssistantIsStillThereAfterAKillOnASlowOpening`, rouge avant, vert après. Ce vert ne change que le test. |

- Point 1, cause : créer ou choisir un morceau reconstruit les écrans, et le morceau se lit derrière « Ouverture du projet… ». Pendant ce temps aucun écran n'écoutait Retour : Android fermait l'appli. Relevé dans chaque rouge : l'écran d'ouverture affiché, aucun Retour écouté, l'activité ouverte avant l'appui et en train de finir après. Un téléphone peut faire de même.
- Point 1, pourquoi « derrière les 105 classes » : un processus de test vieux et chargé lit plus lentement, le Retour tombe alors pendant l'ouverture. Aucun reste d'une classe précédente n'est en cause ; `AppHarness.kt` et `ProjectSession.kt` non plus.
- Point 1, correction : ce Retour est gardé, puis donné une seule fois aux écrans dès que l'un d'eux le prend. Au démarrage de l'appli, Retour quitte toujours tout de suite. Détail et retour arrière : `docs/decisions/rep-etage-1b.md`.
- Point 2, cause : `killedAndReopened()` finissait par une attente qui n'attendait rien (`await("rebuilt") { true }`). L'assistant était cherché pendant « Ouverture du projet… », et il revenait juste après, les deux fois. Le test attend maintenant la fin de l'ouverture et un premier écran. `aClosedAssistantStaysClosed` avait la même faiblesse : il pouvait passer sans rien prouver.

## Mesuré

- Reproduction avant correction : la suite seule était verte ; la même suite suivie de 6 passages des classes visées, dans 3 processus en parallèle : 11 rouges (T1802 : 3, 2 et 4 ; C18t32 : 2).
- Même montage après correction : 3 processus, 129 classes et 2010 tests chacun, **0 rouge**.
- Suite des 105 classes, `--rerun`, trois fois de suite : 105 classes, 1920 tests, 0 rouge à chaque fois. 796 sautés, les mêmes à chaque fois (captures jouées par langue ailleurs, sièges). Aucun dans les classes du lot. Première passe jouée sur 514f803a87 ; ensuite seuls un test neuf hors de cette liste et des papiers se sont ajoutés.
- Chaque test seul : T1802NewNameTest 4 verts, C18t32RetourAssistantTest 4 verts, RepEtage1bRetourOuvertureTest 4 verts.
- Les 12 classes de REP-ETAGE-1 : 46 tests, 2 sautés, 0 rouge.
- Les classes qui touchent à l'ouverture ou à Retour (C18t49QuitteVite, C18t24Projets, Tour10CoquilleLaunch, Tour3RenameIdle, GestureFuzz, RetoursClearOfControls, RepTestsGateThread, ForegroundSound, F01PadLiveBack, Zone3Round2, C18t07Creations) : 53 tests, 3 sautés, 0 rouge.

## Self-test et garde transverse

- `scripts/bench/garde-transverse.sh` : vert, 48 classes, 757 tests.
- `scripts/bench/selftest.sh` : vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés.
- Juge du chantier (`verifie-chantier.py`, sans résumé) : 1235 écarts sur la base, 1235 ici.

## Pré-vol

- `pre-vol.sh --avant-relecture rep etage-1b`, joué depuis une copie à la tête de la base : rapport accepté, fusion sans conflit, aucun fichier partagé avec un autre lot signalé. Son seul RECALÉ était ce rapport, pas encore commité.

## Hors de ma liste, à savoir

- `C18t07CreationsTest.kt:135` a la même attente qui n'attend rien : cause probable de son instabilité connue. Non prouvé, non touché.

## Ce qui n'est pas vert

- Aucun rouge dans ce qui a été joué. Aucune CI lancée, aucun vrai téléphone, aucun testeur neuf.
- Le Retour par glissement (aperçu du geste d'Android) pendant l'ouverture n'est pas testé.
