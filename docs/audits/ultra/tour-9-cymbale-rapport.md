# Tour 9 : lot CYMBALE-RIDE (rapport du correcteur)

fichiers: project-model/src/main/resources/tutos/acid_techno.json, project-model/src/main/resources/tutos/hard_techno.json, project-model/src/main/resources/tutos/trance.json, project-model/src/main/kotlin/com/pocketstudio/model/PackKits.kt, project-model/src/main/kotlin/com/pocketstudio/model/MySounds.kt, app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt, project-model/src/test/kotlin/com/pocketstudio/model/tuto/Tour9CymbalNotOnOpenHatTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/Tour9CymbalPadTest.kt, app/src/test/java/com/pocketstudio/app/tuto/Tour9CymbalPathsTest.kt, docs/audits/ultra/tour-9-cymbale-rapport.md

tests: com.pocketstudio.model.tuto.Tour9CymbalNotOnOpenHatTest com.pocketstudio.model.Tour9CymbalPadTest com.pocketstudio.app.tuto.Tour9CymbalPathsTest

## Chemins
- chemin: Tuto acid techno, hard techno, trance, étape Cymbale (cases en pointillé du pad 12) | test: Tour9CymbalPathsTest#tutoCymbalLineIsOffTheOpenHat
- chemin: Rythme, kit chargé depuis un pack (son du pad Cymbale) | test: Tour9CymbalPathsTest#packKitCymbalPadTakesTheCrashBeforeTheOpenHat
- chemin: Bibliothèque ouverte depuis le pad Cymbale (Rythme, sons rapides du pad) | test: Tour9CymbalPathsTest#libraryFromTheCymbalPadOpensOnTheRides

Branche `eq/tour-9-cymbale`, depuis `ccr-80af1a1b-mn0wec` (8ab43d0b). Source : `docs/audits/ultra/video-hh-cymbale-rapport.md` (branche `eq/video-hh-cymbale`).

## D1 tuto : corrigé (tenté, à constater par un testeur neuf)
« Dans les tutos acid techno, hard techno et trance, à l'étape Cymbale, aucune case à toucher n'est une case du charleston ouvert. »
- Rouge : `Tour9CymbalNotOnOpenHatTest` ; dans les trois styles, les cases de `ride_do` étaient celles de `open_hat_do` (2, 6, 10, 14…).
- Vert : un bloc `"drums"` place la ride.
  - Acid techno et trance : sur les temps, `x...x...x...x...` (la ride des drops, posée sur le kick, nettement à part du charleston ouvert des contretemps).
  - Hard techno : sur les doubles croches de contretemps, `...x...x...x...x` (cases 3, 7, 11, 15), à la place de `..x.o.x.o.x.o.x.`.
- Texte : la trance disait « À toi : la ride sur les contretemps, pour le Drop. », devenu faux. Il passe à « À toi : la ride pour le Drop. », un texte déjà traduit (acid techno), donc aucune traduction neuve. Le hard techno garde sa phrase : ses cases restent des contretemps, et `I18nCatalogTest.noTranslationIsLeftUnused` en a besoin.
- Ancien test remplacé : aucun, aucun test n'attendait l'ancien placement.

## D3 kits de pack : corrigé (tenté)
« Le pad Cymbale d'un kit de pack prend une ride, puis une crash/cymbale ; un charleston ouvert seulement s'il n'y a rien d'autre. »
- Rouge : `Tour9CymbalPadTest.withoutARideTheCymbalPadTakesACrashBeforeAnOpenHat`.
- Vert : `PackKits.sounds` choisit le pad 12 en premier : la sorte `ride`, puis tout son (hors boucles et charlestons ouverts) dont le nom, le fichier ou un mot-clé dit ride, crash, cymbal(e), splash ou china, et en dernier recours un charleston ouvert. Les autres pads ne reprennent pas le son pris par la cymbale ; sans cymbale, le comportement ne change pas. Il n'existe pas de sorte « crash » dans les packs : la crash se reconnaît à son nom.

## D4 bibliothèque : corrigé (tenté)
« Ouvrir la bibliothèque depuis le pad Cymbale montre d'abord les rides/cymbales, pas les charlestons ouverts. »
- Rouge : `Tour9CymbalPadTest.theCymbalPadsLibraryOpensOnTheCymbals` (`MySounds.padKind(12)`).
- Vert : `MySounds.padKind` passe à `12 -> "ride"`, et la seule ligne permise d'`AppRoot.kt` (`padKind` privé : ouverture de la bibliothèque l.738, sons du pad l.4754) donne `ride` au pad 12. `libraryCategories("ride")` ouvre sur `Role.Ride` (kit intégré et packs « Cymbales »).
- Pas de test côté appli : le `padKind` d'AppRoot est privé, et le rendre testable sortait de la seule ligne permise.

## D2 son du tuto : bloqué
« Quand le pack du style n'a pas de ride, le pad Cymbale du tuto sonne comme la ride façonnée de l'assistant (StarterWizard.kitShaped Role.Ride), pas comme un charleston ouvert. »
- Pourquoi : `kitShaped` façonne une `PadSample` à partir du rendu PCM de la voix du kit, et ce rendu n'existe que côté appli (`SoundLibraryViewModel.kt` l.937 et l.1384). Le chemin du tuto ne garde que des sons de pack : `TutoKit.sounds`, puis `AppRoot.kt` l.2241 `tutoKitLoad`, puis `RhythmViewModel.kt` l.7777 `loadTutoKit` (décode les fichiers de pack seulement), plus `TutoChecks.kt` l.290 `blank()`. Le pad sans son de pack garde la cymbale synthétique du moteur (interdit).
- Fichiers à ouvrir dans une fiche suivante : `RhythmViewModel.kt` (`loadTutoKit` : quand le pad 12 n'a pas de son de pack, rendre la voix 12 du kit et lui appliquer `StarterWizard.kitShaped(Role.Ride, …)`, comme l'assistant), ou `AppRoot.kt` l.2241.
- D1 réduit déjà le défaut entendu : la cymbale ne tombe plus sur les frappes du charleston ouvert.

## Tests de fin
- Ciblés : `Tour9CymbalNotOnOpenHatTest` 1/1, `Tour9CymbalPadTest` 6/6, `Tour9CymbalPathsTest` 3/3 (côté appli, chemins ; les rouges sont prouvés par les deux classes de `project-model`).
- `:project-model:test` en entier : vert (un premier passage avait rougi `I18nCatalogTest.noTranslationIsLeftUnused` : phrase « contretemps » gardée pour le hard techno, corrigé).
- Tests de tutos de l'appli (`com.pocketstudio.app.tuto.*`, `*TutoKit*`, `Tour6TutoPadNamesTest`, `ShelfBrowserTest`, `F02MelodySoundTest`, `GuideAloneTest`) : verts.
- `scripts/bench/garde-transverse.sh` : VERT (14 classes, 550 tests).
- Relecture neuve (sous-agent) : deux défauts **corrigés** (sans cymbale, l'ordre des charlestons ouverts du pack avait changé ; un pad pouvait reprendre par le modulo le son déjà pris par la cymbale) ; un point laissé : en hard techno, la ride et le charleston ouvert sont tous deux dits « sur les contretemps » (cases différentes, 3/7/11/15 contre 2/6/10/14) ; changer la phrase demande des traductions hors liste.

