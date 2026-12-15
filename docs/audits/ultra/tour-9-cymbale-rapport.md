# Tour 9 : lot CYMBALE-RIDE (rapport du correcteur)

fichiers: project-model/src/main/resources/tutos/acid_techno.json, project-model/src/main/resources/tutos/hard_techno.json, project-model/src/main/resources/tutos/trance.json, project-model/src/main/kotlin/com/pocketstudio/model/PackKits.kt, project-model/src/main/kotlin/com/pocketstudio/model/MySounds.kt, app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt, project-model/src/test/kotlin/com/pocketstudio/model/tuto/Tour9CymbalNotOnOpenHatTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/Tour9CymbalPadTest.kt, app/src/test/java/com/pocketstudio/app/tuto/Tour9CymbalPathsTest.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/test/java/com/pocketstudio/app/rhythm/Tour9TutoRideShapedTest.kt, docs/audits/ultra/tour-9-cymbale-rapport.md

tests: com.pocketstudio.model.tuto.Tour9CymbalNotOnOpenHatTest com.pocketstudio.model.Tour9CymbalPadTest com.pocketstudio.app.tuto.Tour9CymbalPathsTest com.pocketstudio.app.rhythm.Tour9TutoRideShapedTest

controle: reporté (mode boost, grande vérification de fin) : tutos acid_techno, hard_techno, trance ; un correcteur ne joue pas de siège, le siège de contrôle tuto reste à jouer sur cette branche

## Chemins
- chemin: Tuto acid techno, hard techno, trance, étape Cymbale (cases en pointillé du pad 12) | test: Tour9CymbalPathsTest#tutoCymbalLineIsOffTheOpenHat
- chemin: Rythme, kit chargé depuis un pack (son du pad Cymbale) | test: Tour9CymbalPathsTest#packKitCymbalPadTakesTheCrashBeforeTheOpenHat
- chemin: Bibliothèque ouverte depuis le pad Cymbale (Rythme, sons rapides du pad) | test: Tour9CymbalPathsTest#libraryFromTheCymbalPadOpensOnTheRides
- chemin: Tuto acid techno, hard techno, trance, kit du style chargé sans ride de pack (son du pad Cymbale) | test: Tour9TutoRideShapedTest#withoutAPackRideTheCymbalPadIsTheAssistantsShapedRide

Branche `eq/tour-9-cymbale-v2`, depuis 0fdbdf9c (refaite pour des paires rouge/vert de même sujet ; première version `eq/tour-9-cymbale`). Source : `docs/audits/ultra/video-hh-cymbale-rapport.md` (branche `eq/video-hh-cymbale`).

## D1 tuto : corrigé (tenté, à constater par un testeur neuf)
« Dans les tutos acid techno, hard techno et trance, à l'étape Cymbale, aucune case à toucher n'est une case du charleston ouvert. »
- Rouge : `Tour9CymbalNotOnOpenHatTest` ; dans les trois styles, les cases de `ride_do` étaient celles de `open_hat_do` (2, 6, 10, 14…).
- Vert : un bloc `"drums"` place la ride.
  - Acid techno et trance : sur les temps, `x...x...x...x...` (la ride des drops, posée sur le kick, nettement à part du charleston ouvert des contretemps).
  - Hard techno : sur les doubles croches de contretemps, `...x...x...x...x` (cases 3, 7, 11, 15), à la place de `..x.o.x.o.x.o.x.`.
- Texte : la trance disait « À toi : la ride sur les contretemps, pour le Drop. », devenu faux. Il passe à « À toi : la ride pour le Drop. », un texte déjà traduit (acid techno), donc aucune traduction neuve. Le hard techno garde sa phrase : ses cases restent des contretemps, et `I18nCatalogTest.noTranslationIsLeftUnused` en a besoin.
- Ancien test remplacé : aucun, aucun test n'attendait l'ancien placement.

- Relecture neuve du lot (fichier `tour-9-cymbale-relecture.md`) : un grave **corrigé** en 25d84cd0. La ride de l'acid techno et de la trance tombait sur la case 0, celle du crash (même pad 12), et l'étape « crash » était donc faite d'avance. La ride passe à `....x...x...x...` (cases 4, 8, 12). Rouge puis vert : `Tour9CymbalNotOnOpenHatTest#theRideLeavesTheCrashCellFree`. `:project-model:test` entier est vert.

## D3 kits de pack : corrigé (tenté)
« Le pad Cymbale d'un kit de pack prend une ride, puis une crash/cymbale ; un charleston ouvert seulement s'il n'y a rien d'autre. »
- Rouge : `Tour9CymbalPadTest.withoutARideTheCymbalPadTakesACrashBeforeAnOpenHat`.
- Vert : `PackKits.sounds` choisit le pad 12 en premier : la sorte `ride`, puis tout son (hors boucles et charlestons ouverts) dont le nom, le fichier ou un mot-clé dit ride, crash, cymbal(e), splash ou china, et en dernier recours un charleston ouvert. Les autres pads ne reprennent pas le son pris par la cymbale ; sans cymbale, le comportement ne change pas. Il n'existe pas de sorte « crash » dans les packs : la crash se reconnaît à son nom.

## D4 bibliothèque : corrigé (tenté)
« Ouvrir la bibliothèque depuis le pad Cymbale montre d'abord les rides/cymbales, pas les charlestons ouverts. »
- Rouge : `Tour9CymbalPadTest.theCymbalPadsLibraryOpensOnTheCymbals` (`MySounds.padKind(12)`).
- Vert : `MySounds.padKind` passe à `12 -> "ride"`, et la seule ligne permise d'`AppRoot.kt` (`padKind` privé : ouverture de la bibliothèque l.738, sons du pad l.4754) donne `ride` au pad 12. `libraryCategories("ride")` ouvre sur `Role.Ride` (kit intégré et packs « Cymbales »).
- Pas de test côté appli : le `padKind` d'AppRoot est privé, et le rendre testable sortait de la seule ligne permise.

## D2 son du tuto : corrigé (tenté), sur la fiche réécrite
« Quand le pack du style n'a pas de ride, le pad Cymbale du tuto sonne comme la ride façonnée de l'assistant, pas comme un charleston ouvert. »
- Rouge : `Tour9TutoRideShapedTest.withoutAPackRideTheCymbalPadIsTheAssistantsShapedRide` (« acid_techno: the Cymbal pad keeps the kit's long cymbal »).
- Vert : `RhythmViewModel.loadTutoKit`, quand aucun son de pack n'a été posé sur le pad 12 et que le cours a une ligne ride, rend la voix 12 du kit comme l'assistant (kit v3, 120 BPM, une frappe, 1,5 s, silence coupé), l'enregistre et lui applique `StarterWizard.kitShaped(Role.Ride, …)` (quinte au-dessus, courte, plus douce) ; le pad garde le nom du tuto. Aide privée `tutoShapedRide` + `renderKitCymbal`. StarterWizard.kt inchangé (kitShaped déjà public).
- Gardes : une ride de pack posée reste telle quelle ; un style sans ligne ride garde son pad ; un studio sur le pad 12 n'est pas touché.
- Relecture neuve : deux défauts corrigés, rouges prouvés sur l'ancien code (2 échecs) puis verts : une ride de pack illisible laissait la longue cymbale (`anUnreadablePackRideStillGivesTheShapedRide`) ; un rendu qui lève bloquait la carte du tuto (`aFailedRideRenderStillLoadsTheKit`). Point laissé : le style est retrouvé par son nom affiché (le `Triple` de `loadTutoKit` ne porte pas l'id ; changer l'appelant sortait de la liste, AppRoot.kt interdit).
- Limite : sous Robolectric le rendu moteur est remplacé (`tutoRideRenderForTest`) ; l'écoute réelle reste à constater par un testeur neuf.

## Tests de fin
- Ciblés : `Tour9CymbalNotOnOpenHatTest` 1/1, `Tour9CymbalPadTest` 6/6, `Tour9CymbalPathsTest` 3/3 (côté appli, chemins ; les rouges sont prouvés par les deux classes de `project-model`).
- `:project-model:test` en entier : vert (un premier passage avait rougi `I18nCatalogTest.noTranslationIsLeftUnused` : phrase « contretemps » gardée pour le hard techno, corrigé).
- Tests de tutos de l'appli (`com.pocketstudio.app.tuto.*`, `*TutoKit*`, `Tour6TutoPadNamesTest`, `ShelfBrowserTest`, `F02MelodySoundTest`, `GuideAloneTest`) : verts.
- `scripts/bench/garde-transverse.sh` : VERT (14 classes, 550 tests) ; rejoué après D2 : VERT (14 classes, 550 tests).
- D2 : `Tour9TutoRideShapedTest` 5/5, `*TutoKit*` et tests de tutos de l'appli verts.
- Relecture neuve (sous-agent) : deux défauts **corrigés** (sans cymbale, l'ordre des charlestons ouverts du pack avait changé ; un pad pouvait reprendre par le modulo le son déjà pris par la cymbale) ; un point laissé : en hard techno, la ride et le charleston ouvert sont tous deux dits « sur les contretemps » (cases différentes, 3/7/11/15 contre 2/6/10/14) ; changer la phrase demande des traductions hors liste.

