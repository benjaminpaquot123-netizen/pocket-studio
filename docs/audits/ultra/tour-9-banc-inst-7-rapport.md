# Tour 9, BANC-INST-7 : trois tests instables

Branche `eq/tour-9-banc-inst-7`, partie de `ccr-80af1a1b-mn0wec` (0fdbdf9c3). Machine : 4 cœurs ; « sous charge » = 4 boucles CPU (`while :; do :; done`), charge 3,5 à 6,6.
Chaque passage relance vraiment les tests (`--rerun --no-build-cache` : sans ces deux options, Gradle rend les résultats en cache, mêmes durées au millième ; un premier essai de 20 passages ainsi faussé a été jeté).

## Rouge (avant toute correction, sur 0fdbdf9c3)

- 20 passages sous charge des trois tests (`german130`, `theChapterIsReached[fr pro]` et `[ja simple]`, `cma03_overviewOpensFromItsLine`) : 80 verts sur 80. La charge seule ne fait rougir aucun des trois.
- I2, cause reproduite (sonde non commitée, `ProbeLateCatalogueTest`, même siège fr pro phone360 200 % `tuto:techno:3`) : catalogue des packs d'abord absent, puis donné pendant l'amenée, juste après la N-ième visée (`ameneeAfterAim`), N = 1 à 14. N = 4 (la visée de « Chapitres ») : rouge, 122 s, « amenée tuto:techno:3 : les chapitres n'est jamais venu », journal `touche 388 413 (tuto_chapters)` puis `après touche tuto_chapters absent`, 121 893 ms. Les 13 autres : verts. Le test ne fixe pas le catalogue : ici comme en CI, le vrai arrive de GitHub en temps réel (2,7 s mesurées ici), parfois entre la visée et la touche. Même cause que RhythmHeadTutoTest (lot I, I3).
- I1 (`german130`, CI 1108) : la CI rouge précède BANC-INST-2 (paquet 7, CI 1118), qui attend la fin de l'assistant avant de toucher ⋮ (commentaire du test : « CI 1108 »). Déjà fait.
- I3 (`cma03_overviewOpensFromItsLine`, CI 1113) : la CI rouge précède BANC-INST-4 (paquet 8), qui porte le remède de BANC-INST-3 dans ce fichier (attente d'une nouvelle séparation finie, puis écran de coupe posé deux regards de suite ; commentaire « BANC-INST-4 (CI 1113, as BANC-INST-3) »). Déjà fait.
