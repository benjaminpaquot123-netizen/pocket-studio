# C18T-65 : carte de batterie, kits et sons du pad, rapport

Branche `eq/c18t-65`, partie de la tête finie de `eq/c18t-64` (`441e9b3e`). Rouges : `fcc7f934` (24 tests rouges, plus le rouge hérité de `SeaRPadBadgesHelpTest`). Corrections : `34113ed9`. Cas trouvés par la relecture : rouges `a632704b` (4 tests), corrections `51c5cc2c`. État : « tenté » partout.

## Tentés
- C18-rythme-173 : le Mode simple dit qu'un kit se charge (avec « Annuler » quand le travail peut s'arrêter) et qu'il n'a pas pu être lu.
- C18-rythme-256 : « Effacer », « Décaler » et le nouveau tirage sont grisés quand la boucle ne joue aucun coup.
- C18-rythme-100 : « Classique » choisi après « Trap (808) » se lit « Classique ».
- C18-rythme-103 : « +1 demi-ton », « +2 demi-tons » ; même accord pour « Transposée de … » du Mix.
- C18-rythme-254 : « Trap (808) » ou « Drill (808) » est marqué dans la feuille des kits de l'écran Rythme ; le bouton dit toujours « Studio + 808 ».
- C18-rythme-258 : le lecteur d'écran dit le pad choisi et le pad coupé.
- C18-rythme-263 : une boucle de plus de 4 mesures a sa case, allumée.
- C18-rythme-264 : « − » et « + » disent « Raccourcir la boucle de ce pad » et « Allonger la boucle de ce pad ».
- C18-rythme-288 : en Mode simple, la feuille « Kit ▾ » n'envoie que vers la bibliothèque de sons.
- C18-rythme-425 : un kit tiré d'une chanson s'appelle « Perso », avec une ou plusieurs sortes de coups, et même dans un style qui mêle deux packs.
- S15 : « Vider · Mesure 1 » vide la mesure 1, même si la musique avance pendant le toucher.
- S08 : dans « Tous les pads », une case au-delà de la boucle ne se touche pas.
- C18-rythme-253, part de la feuille : un nom coupé s'arrête après un mot entier et finit par « … » ; en français, la tuile du pack reste marquée dans la feuille (autres langues : voir « À savoir »).
- « Son d'origine » dans la feuille du pad efface le message d'erreur, sur les deux chemins.

## Déjà faits
- V1-150, sons d'un kit : leur nom est dans la langue de l'interface, une seule fois. Preuve : `C18t65KitTest#aKitsPadIsNamedOnceInTheInterfacesLanguage`, vert avant toute correction.

## Non pris
- C18-rythme-256, reste : quand un coup se voit, « Effacer » efface aussi les coups cachés au-delà de la boucle. `RhythmViewModel.kt:11182` : `hits = emptyMap()` deviendrait `lanes[lane].hits.filterKeys { it >= maxOf(p.drums.steps, lanes[lane].loopSteps(p.drums.steps)) }`, si c'est voulu.
- C18-rythme-173, reste : après un pack illisible, choisir un kit de l'appli laisse le message rouge, dans les deux modes (lu, pas rejoué). `RhythmViewModel.kt:7866`, `chooseKit` : appeler `dismissSampleError()` en tête.
- C18-rythme-254, reste : la feuille des kits ouverte par `AppRoot.kt:1977` ne marque pas encore la tuile. Ajouter `chosenId = com.pocketstudio.app.rhythm.chosenKitId(kitProject)` à l'appel.
- C18-rythme-253, reste (C18T-66) : `DefaultNames.kt:104` garde 18 lettres (`kit.take(18)`), le nom entier est perdu à la pose. Un nom d'exactement 18 lettres (« Sélection Boom bap ») reçoit donc « … » à tort. Le jour où le nom entier est gardé, enlever `wholeWords` de `KitAndPadSheets.kt`.
- V1-150, sons de la bibliothèque : ils sont posés sous un nom français nu (« Clap »), sans trace d'origine (`LibraryScreen.kt:425-440`, `AppRoot.kt` vers 930-950). `padSheetUi` ne peut pas les distinguer d'un fichier de l'utilisateur, dont le nom ne se traduit jamais. À corriger en marquant l'origine à la pose, ou dans `DefaultNames.kt:156-183` (C18T-66).

Clés orphelines : aucune créée. Quatre clés neuves dans les 14 `c18t_65.json`, toutes employées ; « %s demi-tons » reste employée par `PlayPanel.kt:116`.

## Tests
- `*C18t65*` : 42 tests verts sur `51c5cc2c`. Verts dès le départ : les témoins `control_…` et celui de V1-150.
- Test hérité mis à jour : `SeaRPadBadgesHelpTest` baissait le volume de la voie du pad (`c.copy(volume = 0.5f)`, dans le test et dans la capture) et attendait « FX ». C18T-36 a retiré exprès « FX » pour un simple volume (V1-144, `ffcf7369`). Le pad a maintenant un vrai effet (`c.copy(sends = c.sends.map { 0.5f })`) ; ce que le test vérifie ne change pas. Ses 4 tests sont verts.
- Anciennes classes des écrans touchés, sur `51c5cc2c` : 133 classes, aucun rouge. Environ 1 180 cas joués ; 4 692 autres, dans les classes `…ScreenshotTest`, ont été sautés et ne prouvent rien.
- `:project-model:test` entier, sur `34113ed9` (rien n'y a changé depuis) : 1 718 cas, 1 sauté, 1 rouge hérité, `I18nCatalogTest#noTranslationIsLeftUnused` : 8 clés d'autres lots (`home`, `model`, `record`, `ultra1_export`), aucune de celui-ci.
- `garde-transverse.sh`, sur `51c5cc2c` : 757 tests de l'appli, aucun rouge ; sortie 1 pour sa partie « langues », à cause du même rouge hérité.
- `scripts/bench/selftest.sh`, sur `51c5cc2c` : vert, 401 verts, 0 rouge, 168 sautés.
- Captures regardées sur `34113ed9`, en français, à 400 dp : boucle de 8 mesures, Mode simple pendant un chargement et après un refus (la phrase elle-même était sous le bord de l'écran), feuille des kits avec « Trap (808) » marqué. Rien de coupé.

## À savoir
- Hors du français, la tuile d'un pack dont le nom a une traduction (« Sélection Boom bap ») n'est pas marquée : le bouton traduit le nom, la tuile garde le nom français (déjà le cas avant ce lot ; lu, pas rejoué). Correction proposée, `KitAndPadSheets.kt:177` : comparer aussi `tr(it.name.take(KIT_NAME_KEPT))` à `current`.
- « Trap (808) » puis « Studio » ou « Classique » : `chooseKit` garde exprès la 808 (la basse du morceau) sur son pad. Après « Studio », le bouton dit donc encore « Studio + 808 » et la feuille marque « Trap (808) » (lu, pas rejoué).
- Un pad dont la boucle dépasse celle de la batterie peut sonner avec des coups que la grille ne montre pas ; s'il n'a que ceux-là, « Effacer » est grisé. C'est la phrase demandée (rien de caché ne s'efface), mais ce pad ne se vide alors qu'en rallongeant la boucle.
- Kit en chargement ou illisible en Mode simple : la phrase est sur la carte « Son du pad », sous la grille, comme dans l'autre mode. Sur un petit écran, il faut descendre pour la voir quand on choisit le kit en haut.
- Un pad coupé peut se dire deux fois « coupé » au lecteur d'écran : son état, et l'icône que `C18t36RythmeTest#aPadCutSaysSo` exige.
- Une 808 retouchée à la main ne marque aucune tuile de la feuille des kits.
- Les traductions n'ont pas été relues par une personne dont c'est la langue, et les captures des autres langues n'ont pas été regardées.
- Rien n'a été essayé ni écouté sur un vrai téléphone.

tests: C18t65GrilleTest, C18t65KitTest, C18t65SonTest, C18t65TransposeTest, SeaRPadBadgesHelpTest, Tour9L4ClearBarTest, RvmAllPadsGridTest, Kit808Test, T14KitNameFollowsStyleTest, C18t36RythmeTest
fichiers: app/src/main/java/com/pocketstudio/app/mixer/WhatPlays.kt, app/src/main/java/com/pocketstudio/app/rhythm/KitAndPadSheets.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt, app/src/test/java/com/pocketstudio/app/mixer/C18t65TransposeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t65GrilleTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t65KitTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t65SonTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/SeaRPadBadgesHelpTest.kt, docs/decisions/c18t-65.md, project-model/src/main/resources/i18n/ar/c18t_65.json, project-model/src/main/resources/i18n/de/c18t_65.json, project-model/src/main/resources/i18n/en/c18t_65.json, project-model/src/main/resources/i18n/es/c18t_65.json, project-model/src/main/resources/i18n/hi/c18t_65.json, project-model/src/main/resources/i18n/id/c18t_65.json, project-model/src/main/resources/i18n/it/c18t_65.json, project-model/src/main/resources/i18n/ja/c18t_65.json, project-model/src/main/resources/i18n/ko/c18t_65.json, project-model/src/main/resources/i18n/nl/c18t_65.json, project-model/src/main/resources/i18n/pl/c18t_65.json, project-model/src/main/resources/i18n/pt-BR/c18t_65.json, project-model/src/main/resources/i18n/tr/c18t_65.json, project-model/src/main/resources/i18n/zh-CN/c18t_65.json
chemin: Rythme, Mode simple, kit illisible | test: C18t65SonTest#theModeSimpleSaysAKitCouldNotBeRead
chemin: Rythme, Mode simple, kit en chargement | test: C18t65SonTest#theModeSimpleSaysAKitIsOnItsWay
chemin: Rythme, « Effacer » sur une grille qui paraît vide | test: C18t65GrilleTest#anEmptyLookingGridHasNothingToErase
chemin: Rythme, « Décaler » sur une grille qui paraît vide | test: C18t65GrilleTest#anEmptyLookingGridHasNothingToShift
chemin: Rythme, nouveau tirage | test: C18t65GrilleTest#noNewDrawWhenNoHitPlayedIsLeftToChance
chemin: Rythme, bouton du kit après « Trap (808) » | test: C18t65KitTest#theClassicKitAfterTheTrapOneIsNamedClassic
chemin: Rythme, « Hauteur » du pad | test: C18t65SonTest#oneSemitoneIsSingular
chemin: Rythme, feuille « Kit ▾ », tuile choisie | test: C18t65KitTest#theTrapKitChosenIsMarkedInTheSheet
chemin: Rythme, feuille « Kit ▾ », pack au nom long | test: C18t65KitTest#theTileOfAPackOfALongNameIsMarked
chemin: Rythme, pad choisi au lecteur d'écran | test: C18t65GrilleTest#thePadChosenIsSaid
chemin: Rythme, pad coupé au lecteur d'écran | test: C18t65GrilleTest#aMutedPadIsSaid
chemin: Rythme, longueur de 8 mesures | test: C18t65GrilleTest#aLoopOfEightBarsShowsItsLength
chemin: Rythme, « − » et « + » de la boucle du pad | test: C18t65GrilleTest#theButtonsOfThePadsLoopSayWhatTheyChange
chemin: Rythme, feuille « Kit ▾ » en Mode simple | test: C18t65KitTest#theKitsOfTheModeSimpleDoNotSendToATabItHasNot
chemin: Rythme, nom d'un kit tiré d'une chanson | test: C18t65KitTest#aKitMadeOfOneKindOnlyIsNotNamedAfterIt
chemin: Rythme, nom de kit long | test: C18t65KitTest#aLongKitNameIsNotCutInTheMiddleOfAWord
chemin: Rythme, « Vider · Mesure 1 » pendant la lecture | test: C18t65GrilleTest#s15_theBarReadUnderTheFingerIsTheOneEmptied
chemin: Rythme, « Tous les pads », case au-delà de la boucle | test: C18t65GrilleTest#s08_aCellPastTheLoopIsNotTouched
chemin: Rythme, feuille du pad, « Son d'origine » après un refus | test: C18t65SonTest#theKitsSoundPutBackClearsTheError
chemin: Mix, « Transposée de … » | test: C18t65TransposeTest#oneSemitoneIsSingularEitherWay
corrige: C18-rythme-173 | gravité: moyen
corrige: C18-rythme-256 | gravité: moyen
corrige: C18-rythme-100 | gravité: mineur
corrige: C18-rythme-103 | gravité: mineur
corrige: C18-rythme-254 | gravité: mineur
corrige: C18-rythme-258 | gravité: mineur
corrige: C18-rythme-263 | gravité: mineur
corrige: C18-rythme-264 | gravité: mineur
corrige: C18-rythme-288 | gravité: mineur
corrige: C18-rythme-425 | gravité: mineur
