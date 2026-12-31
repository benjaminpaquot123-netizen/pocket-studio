# Relecture P-10
relu : 5d88b116ad7798f8ad9c520a9947bd94cb6048bb

Méthode : lu, non joué, par un relecteur neuf qui n'a pas écrit le lot. Diff complet contre 76ee92958cb1c6f826325857e40f105a3df76a7c, fiche, tests, décisions, preuves, rapport ; catalogues lus en en, pl, de, es, ar, hi, tr, ja et zh-CN, les autres survolés. Cinq passages : tout le lot sur 9608831b784bc3cc981cbc6d75d54f3add62c265 ; puis ab0cf12bf5cee42fc594a6f22d0a070127a3cdcc, où un **grave** a été trouvé (S-11-1 dit « déjà fait » à tort) ; puis sa réparation sur da2083b6be1588a033bdf13657d1a7df89cd392c ; les papiers sur 63eebb372cbde2d7dc3638c80b7002084b62e5a6 ; enfin le balayage du tuto et le rapport remis en forme sur 284e9b47080b5c8715a827b66b6efd463d64e25e, où un mineur a été trouvé (le hindi oublié dans le rapport du balayage) et corrigé. Depuis ce dernier passage, deux corrections de papiers, écrites par le lot et non relues par le relecteur : ce mot, et au rapport la section « Pré-vol » (quatre rouges des bases).

## Constats

1. **Grave, corrigé.** `Remix.kt:149-162` (`remixStepsUntil`). Huit mesures prises loin dans la chanson en faisaient neuf (110 BPM, « De la mesure 33 ») : le début était arrondi mesure par mesure, pas la fin. L'ancien test ne partait que de la mesure 9. Réparé par 83b89701823c8d847231624119fe1dd610a43d3b. Formule recalculée hors de l'appli par le relecteur : 985 320 cas (tempos, endroits, longueurs, chanson étirée, 3/4), aucun faux. Un pas ne peut manquer que si la chanson dépasse de moins que l'écart des deux débuts : 0,33 ms à la mesure 33, 10,4 ms à la mesure 1000.
2. **Mineur** : `Components.kt:347-366` (`OneLineFirst`). Entre 131 et 138 % de texte, un titre long peut passer sous sa taille à 100 %. Correction : plancher `max(0.72f, 1f / fontScale)`.
3. **Mineur** : `GlossaryPage.kt:125`. « ▸ » ne se retourne pas en arabe (même défaut, ancien, à `GuidePanel.kt:907`).
4. **Mineur** : `RemixScreen.kt:986`. L'écran ne dit l'étirement qu'à partir de 0,05 BPM, alors que `Remix.stretchFor` étire dès 0,001. Hors fiche ; même seuil à `AutoTempo.kt:84` et `TempoSheet.kt:287`.
5. **Mineur** : `CutModel.kt:694-699`. Le commentaire de `choosePieceAt` est périmé depuis V1-158.
6. **Mineur** : `P10ModeChipTest.kt`. 320 dp et texte à 200 % ne sont pas testés ensemble.
7. **Mineur** : `StemExports.kt:26` et `:168`. Une voie au curseur à zéro au mixeur n'est pas signalée à l'export (seul « couper » compte). Hors de la phrase de S-72-3, qui parle du volume de la prise.

Les six mineurs ne sont pas pris : ils sont dans les « Restes » du rapport.

## Défauts

- Tenus : S-n3-1, C18-remix-188, V2-204, V1-158, S-46-3, R-72-222, S-72-3, S-72-4, V2-169, V2-303, V2-309, S-28a-4, S-n5-2, S-acid-1, S-11-1 ; déjà faits : V2-172, S-51-3.
- En partie : V1-137 (sept boutons hors fiche), S-91-7 (le reste est hors fiche). Hors du lot : V2-265.
- Les anciens tests changés citent la phrase qui les remplace ; aucun n'est affaibli ni sauté. Aucun fichier interdit, lien symbolique, audio ni secret.

## Pas vérifié

- Aucun test joué par le relecteur. Self-test, garde et les 73 classes : résultats lus dans leurs fichiers. `:project-model:test` en entier : preuve indirecte, le dernier journal dit « UP-TO-DATE » (vert déjà passé sur ce même code).
- La mesure « 7 133 accords sur 8 646 » (V2-204), le son et la mémoire d'une copie étirée tout près de 1 (S-28a-4).
- Les gestes sur un vrai téléphone (V1-158, S-46-3) ; le trait penché sur `CutOverview`, sans test ; une piste gelée exportée en mode boucle, sans test.
- S-11-1 en 3/4 et chanson étirée : calculés, sans test dans l'appli. Les curseurs autres que `ProSlider` en arabe.

## Rouges constatés

rouge constaté : 031753125b19f2f3effb2356d319f7242736abe6 : rejoué sur 4484bc84e827abbc2410ae98b9f9027370694658 : P10AnchoredSongTest#theSongStaysOnTheDropWhenItsIntroGoesAndAnotherComes « java.lang.AssertionError: the song is on the Drop still expected:<16> but was:<0> » ; P10SongPlaceTest#theSongStaysOnTheDropWhenAPartComesBackBeforeIt « java.lang.AssertionError: expected:<0> but was:<-16> » ; P10AnchoredSongTest#theSongStaysOnTheDropAfterTheProjectWasClosed « java.lang.AssertionError: expected:<16> but was:<0> »
rouge constaté : 06b4e61c65a5ee2b919ae35744e7c56584370dd9 : rejoué sur 2d1cdaac11c81da0d6004d01a5c8ed2ebd56f267 : P10CutTouchTest#aTouchOnTheCurveOnlyMovesTheLine « java.lang.AssertionError: expected:<[]> but was:<[3]> » ; CutF50Test#aTouchOnAPhraseChoosesItAndLightsThePads « java.lang.AssertionError: the curve only moves the line expected:<[]> but was:<[2]> » ; CutZoomGestureTest#aTouchNearALinePlacesThePlayHeadAndLeavesTheCutsAlone « java.lang.AssertionError: expected:<[]> but was:<[31]> » ; CutZoomGestureTest#placingThePlayHeadTicksNothingAndUnticksNothing « java.lang.AssertionError: expected:<[5]> but was:<[3, 5, 7]> »
rouge constaté : 21eff6c937e8d1a7cce54d65f773213ae57fcbe7 : rejoué sur 7e848b97e49e1c6f7ac3095452ca56b60814dabc : P10BassoonTest#aBassoonIsNoBassInAnyLanguage « java.lang.AssertionError: bassoons taken for a bass expected:<[]> but was:<[Fagoty, Fagotten, Fagotlar, Fagott »
rouge constaté : 28b59ca56be8506777fdffe4ff08206a1513054f : rejoué sur 0f777a332c3c4f38b2a13dc75625a7696ce2dd3d : P10GuessTest#theChordsStayTheSameWhenATracksSoundChanges « java.lang.AssertionError: Accords, Basse 303, Basse expected:<[5, 3, 0, 4]> but was:<[5, 3, 0, 2]> »
rouge constaté : 32311d4253d5d785f5d8514709a8fe5f1c5f89f6 : rejoué sur 4c9fa60fcf1d6e914564e9df6c7a67275f867b34 : P10SongKeyTest#theEmptyBassLineStartsFromTheSongsKey « java.lang.AssertionError: expected:<9> but was:<0> » ; P10SongKeyTest#aProjectBuiltFromTheSongHasItsBassLineInKey « java.lang.AssertionError: expected:<9> but was:<0> »
rouge constaté : 46a394cde4ed86af2d036a5702d420962c34d9c0 : rejoué sur 01ddb331881ca853fa2632459b6c4005fff20d2a : P10PolishUndoTest#theHelpNamesTheUndoAsTheButtonDoes « java.lang.AssertionError: expected:<[]> but was:<[Pad Live ma 4 strony po 16 padów, od A do D: dotknij litery, »
rouge constaté : 58447eac173510a9258e6e7fe9929fe59ad96625 : rejoué sur 43ccc83e91b739de3bde3b65cee96d67c3826dcd : P10FileNamesTest#aTouchEmojiLeavesNoSign « org.junit.ComparisonFailure: expected:<1-[]voix> but was:<1-[⃣-]voix> » ; P10FileNamesTest#anIndianNameKeepsItsJoiner « org.junit.ComparisonFailure: expected:<क्[‍]ष> but was:<क्[-]ष> »
rouge constaté : 82498a18e697970533ede866a2fc7ec636bced48 : rejoué sur 863d61735637a0c1b8455aa60bdc6ba38d53456c : P10AcidTitleTest#theTitleIsOneLineOnASmallScreenAt200 « java.lang.AssertionError: fr: « LIGNE DE BASSE » on 2 lines »
rouge constaté : 8304dd15d7aebc9c141a3849d09d5d3c7bb80071 : rejoué sur 0505951b7d8a095345c5fac2f82f587c14223bad : P10SlantTest#aLinePulledAslantUpIsTaken « java.lang.AssertionError: the line at 2880000, was at 2880000 »
rouge constaté : 9aa8a8bde5237fe753ad954131c66ce69191af13 : rejoué sur 7119f9b23a8d8a2f864819983dbb789d6a91540d : P10PartHeaderTest#theTitleHasAButtonsColourOnlyWhenItOpensTheList « java.lang.AssertionError: no list to open expected:<Color(0.9647059, 0.96862745, 0.9764706, 1.0, sRGB IEC61966 »
rouge constaté : a3e59e89f664bfb03a9e1aaaef221e329ced6a9f : rejoué sur f609912f096293af7a8b586149c4701ddcdba04a : P10GlossaryTest#theTakesDoNotLookLikeButtons « java.lang.AssertionError: 4217 pixels of 11492 are lit: a filled pill »
rouge constaté : a5aeb932dbc7470987bdfdf215be9615071a75c5 : rejoué sur d312fc7d34f99c7f359af76f527f9d2078bd0f51 : P10FrozenOffTest#aFrozenTrackTurnedOffIsNotSaidEmpty « java.lang.AssertionError: expected:<[❄ Basse (coupée)]> but was:<[❄ Basse (vide)]> »
rouge constaté : b8afa38536746dfb51c2b872ebad21d052dc1215 : rejoué sur 85d85617ea6dad8c64205e462760e37148746022 : P10SilentTakeTest#aTakeAtVolumeZeroMakesNoSilentFile « java.lang.AssertionError: expected:<[batterie]> but was:<[batterie, voix]> » ; P10SilentTakeTest#aTakeAfterTheEndOfItsSceneMakesNoSilentFile « java.lang.AssertionError: expected:<[batterie]> but was:<[batterie, voix]> » ; P10SilentTakeTest#aTakeAfterTheEndOfTheSongMakesNoSilentFile « java.lang.AssertionError: expected:<[batterie]> but was:<[batterie, voix]> »
rouge constaté : de3fc7f3f01297f56b2842a1fe17c8f2b83d2a05 : rejoué sur 51b44ce5edfba55688e46c5d42f2e82c07e565aa : P10SliderRtlTest#inArabicTheColourRunsFromTheRightEdge « java.lang.AssertionError: left 274, right 0 »
rouge constaté : fcf1570f33c433e2745906e344e23c40440ab0f1 : rejoué sur 00d66c0690810c463313da70f87403ffa97fc3a9 : P10StretchTest#aTempoNearlyTheSongsDoesNotDrift « java.lang.AssertionError: the song is 0.10000000000002274 s off after five minutes » ; RemixTempoTest#stretchOnlyWhenFollowingAnotherTempo « java.lang.AssertionError: expected:<0.9998333611064822> but was:<1.0> »
rouge constaté : 83b89701823c8d847231624119fe1dd610a43d3b : rejoué sur dc370cda83fa8e491ac29bc3eedf567a1e0cca8f : P10PassageBarsTest, 2 tests sur 3 rouges (« 4908 wrong », « expected:<128> but was:<129> »), et C18t49HuitMesuresTest#eightBarsFromBar33At110MakeASongOfEightBars « expected:<8> but was:<9> »

## Relais du paquet 56 (relecture neuve de la fusion)

Un sous-agent neuf, en lecture seule, a relu la fusion 5d88b116ad (`eq/paquet-56` dans ce lot) : aucun fichier de code modifié des deux côtés, `garde-classes.txt` garde toutes les lignes, aucun appel cassé vu. 0 bloquant, 0 grave. Compilation et tests : non joués par le relecteur.

Verdict : 0 bloquant, 0 grave
