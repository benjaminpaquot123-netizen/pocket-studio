# Tour 9, BANC-INST-7 (v2) : trois tests instables

Branche `eq/tour-9-banc-inst-7-v2` (v1 `eq/tour-9-banc-inst-7` abandonnée : paires rouge/vert refaites au même sujet), partie de `ccr-80af1a1b-mn0wec` (0fdbdf9c3). Machine : 4 cœurs ; « sous charge » = 4 boucles CPU (`while :; do :; done`), charge 3,5 à 6,6.
Chaque passage relance vraiment les tests (`--rerun --no-build-cache` : sans ces deux options, Gradle rend les résultats en cache, mêmes durées au millième ; un premier essai de 20 passages ainsi faussé a été jeté).


fichiers: app/src/test/java/com/pocketstudio/app/human/BenchTutoAmeneeKitOfferTest.kt, app/src/test/java/com/pocketstudio/app/ui/Tour8PlusRowsFitTest.kt, app/src/test/java/com/pocketstudio/app/remix/CutF20bThumbTest.kt

tests: *Tour8PlusRowsFitTest.german130 *BenchTutoAmeneeKitOfferTest *CutF20bThumbTest.cma03_overviewOpensFromItsLine

chemin: Plus, page « Plus » en allemand à 130 % (phone360) | test: Tour8PlusRowsFitTest#german130
chemin: Tuto techno, chapitre 3, offre du kit (fr pro, ja simple) | test: BenchTutoAmeneeKitOfferTest#theChapterIsReached
chemin: Coupe, vue d'ensemble ouverte depuis sa ligne | test: CutF20bThumbTest#cma03_overviewOpensFromItsLine

## Rouge (avant toute correction, sur 0fdbdf9c3)

- 20 passages sous charge des trois tests (`german130`, `theChapterIsReached[fr pro]` et `[ja simple]`, `cma03_overviewOpensFromItsLine`) : 80 verts sur 80. La charge seule ne fait rougir aucun des trois.
- I2, cause reproduite (sonde non commitée, `ProbeLateCatalogueTest`, même siège fr pro phone360 200 % `tuto:techno:3`) : catalogue des packs d'abord absent, puis donné pendant l'amenée, juste après la N-ième visée (`ameneeAfterAim`), N = 1 à 14. N = 4 (la visée de « Chapitres ») : rouge, 122 s, « amenée tuto:techno:3 : les chapitres n'est jamais venu », journal `touche 388 413 (tuto_chapters)` puis `après touche tuto_chapters absent`, 121 893 ms. Les 13 autres : verts. Le test ne fixe pas le catalogue : ici comme en CI, le vrai arrive de GitHub en temps réel (2,7 s mesurées ici), parfois entre la visée et la touche. Même cause que RhythmHeadTutoTest (lot I, I3).
- I1 (`german130`, CI 1108) : la CI rouge précède BANC-INST-2 (paquet 7, CI 1118), qui attend la fin de l'assistant avant de toucher ⋮ (commentaire du test : « CI 1108 »). Déjà fait.
- I3 (`cma03_overviewOpensFromItsLine`, CI 1113) : la CI rouge précède BANC-INST-4 (paquet 8), qui porte le remède de BANC-INST-3 dans ce fichier (attente d'une nouvelle séparation finie, puis écran de coupe posé deux regards de suite ; commentaire « BANC-INST-4 (CI 1113, as BANC-INST-3) »). Déjà fait.

## Vert

- I2 : `BenchTutoAmeneeKitOfferTest` fixe le catalogue des packs avant `begin` (`TutoTestHooks.packs` : les packs du kit de techno et du style, comme un téléphone en ligne ; la carte du kit est là dès la première visée), et le rend à `null` en `@After`. Même remède que RhythmHeadTutoTest (lot I, I3), copié. Le test ne dépend plus de l'heure d'arrivée du vrai catalogue.
- I1 et I3 : aucun changement (déjà faits par BANC-INST-2 et BANC-INST-4, preuve ci-dessous).

## Preuves

- 20 passages sous charge (4 boucles CPU, charge 4,2 à 6,7), après correction, `--rerun --no-build-cache` : `german130` 20/20, `theChapterIsReached[fr pro]` 20/20 (21,6 à 25,4 s), `[ja simple]` 20/20, `cma03_overviewOpensFromItsLine` 20/20. 0 rouge.
- Toujours capables de rougir (mutations de l'appli, non commitées, retirées par `git checkout`) :
  - I1 : `AppSpaces.kt:410`, `val compact = false` → `german130` rouge (« full tiles, yet plus_bug stands under the fold … compact ones were owed »).
  - I2 : `TutoPanel.kt:717` et `:745`, « Plus tard » sans effet → `theChapterIsReached[fr pro]` et `[ja simple]` rouges (« le tuto n'est jamais venu »).
  - I3 : `CutScreen.kt:146`, l'interrupteur de la vue d'ensemble sans effet → `cma03_overviewOpensFromItsLine` rouge (« the overview did not open »).

## Proposition (hors fiche)

- Le banc sait reprendre une carte du kit arrivée en retard (BenchAmeneeLateKitCardTest), mais pas quand elle tombe entre la visée de « Chapitres » et la touche (siège phone360, 200 %, fr pro) : la touche part sur un panneau qui a changé, l'amenée attend 120 s. Un lot banc pourrait faire relire la cible après chaque nouvel arrivage du catalogue ; d'ici là, chaque test d'amenée de tuto fixe le catalogue.

## Ce qui n'est pas vert

- Rien dans ce lot. (`drive[…]`, hérité de HumanTester, se saute seul sans `-Phuman.dir` : normal.)
