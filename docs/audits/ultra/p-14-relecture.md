# Relecture P-14
relu : d5007d1d517d39c75373183d81a287f66167b55b

## Méthode
Deux relecteurs neufs, en lecture seule, qui n'ont écrit ni le code ni les tests et n'ont lancé aucun test.
1. Le premier a relu tout le code, les textes et les tests en plusieurs passes : `adb417107f`, puis `3fda44dc0c`, puis chaque correction qui en est sortie, jusqu'à `2a12382bc7`. Aucun code n'a changé depuis.
2. Le second a relu le rapport, les décisions et les 25 dossiers de preuves sur `55a3b93363`. Depuis, seuls ses constats 2 et 3 ci-dessous ont été repris dans le rapport ; ces retouches n'ont pas été relues, ni le dossier du balayage du tuto (`sieges/petites/controle/tuto-sweep-14-lot/`), ajouté ensuite à la demande du pré-vol.

## Constats sur le code
1. **Moyen, corrigé** (`3452ec740e`), `RvmUseInstrument.kt` : le volume réglé se perdait en passant par un instrument de pack.
2. **Moyen, laissé**, `RvmTrackMaker.kt` (V2-334) : la piste ajoutée par genre sans mélodie écrite ne dit rien. Corrigé puis retiré (`f612bd7c03`) : au rapport, point 6.
3. **Mineur, corrigé** (`f0c60935b7`), `RvmKeptNames.kt` : un son de la bibliothèque prenait le nom d'un son gardé proche.
4. **Mineur, corrigé** (`1d8cf4021e`), `RvmTrackPush.kt` : « Note d'origine introuvable » restait après un « Annuler » qui enlève la piste.
5. **Moyens, corrigés** (`3452ec740e`, `52c847bf59`, `b84b181659`, `45147f64b3`), `RvmSynthPreset.kt` : le volume d'un son gardé restait sur les sons suivants ; puis, dans les corrections successives, volume perdu après « Annuler », numéro de piste repris, volume réglé perdu quand on garde le son.
6. **Mineurs, laissés, déclarés** (C18-rythme-392) : volume réglé pile sur celui d'un son ; morceau rouvert ; plusieurs « Annuler » ou numéro repris par une copie.
7. **Mineur, laissé**, `SynthScreen.kt`, `TopForAddedTrack` : « Annuler » qui ramène une piste remonte sans doute aussi la page. Lu, non joué. Au rapport.
8. **Mineur, laissé**, `TrackBar.kt` : un brouillon de nom peut se remontrer dans un autre projet. Au rapport.

## Constats sur les textes
1. **Mineur, corrigé** : turc, « Piste « %s » ajoutée. » employait le mot des bouts.
2. **Mineur, corrigé** : cinq tests sur une seule ligne « chemin: » du rapport.
3. **Mineur, corrigé** : l'effet du constat 7 n'était écrit nulle part.
4. **Cosmétique, laissé** : néerlandais, guillemets mêlés.

## Vérifié, bon
- Tous les tests nommés dans les chemins existent et couvrent leur phrase ; rapport et décisions concordent avec le code.
- Les quatre « déjà fait » sont tenus par un test.
- Preuves : 25 dossiers, chaque XML montre une vraie assertion en échec, aucune erreur de compilation.
- Liste « fichiers: » complète ; aucun secret, aucun audio, aucun lien symbolique, aucun nom de modèle.
- Dernier changement de code : 0 constat, tout au plus la limite « morceau rouvert » déjà déclarée.
- `P38MidiImportTest` : la course décrite au rapport est bien dans le test, le contrôle de l'appli est juste.

## Rouges constatés
rouge constaté : f6cede3d7d84b9259d948f62011c262bda249768 : rejoué sur 7bd1db72c154a7acf6a7fcac88ce1b82be6e0071 : `P14TrackPlacesTest#everyKindAddsOneOnceTheFirstOfEightIsDeleted` échoue (6 test(s) rouge(s) sur 8 dans la classe), puis passe sur f6cede3d7
rouge constaté : 2119d6fb83a195e3035eabc1a6288df12f93b4de : rejoué sur f6cede3d7d84b9259d948f62011c262bda249768 : `P14StyleKeptTest#aRenamedSongKeepsItsStyleForANewMelody` échoue (3 test(s) rouge(s) sur 4 dans la classe), puis passe sur 2119d6fb8
rouge constaté : 6ca8050469d1bc833c9f6c67085c920d755b1ddf : rejoué sur 3a9317823fadf37745ef47b8aedec10dadf470e7 : `P14TrackUndoTest#deletingATrackChoosesItsNeighbourAndUndoChoosesItAgain` échoue (5 test(s) rouge(s) sur 6 dans la classe), puis passe sur 6ca805046
rouge constaté : 283a98ec09e8585ef723cf38b990473d594e2e49 : rejoué sur 6ca8050469d1bc833c9f6c67085c920d755b1ddf : `P14TrackUndoTest#anEmptyTrackAddedIsSaid` échoue (3 test(s) rouge(s) sur 6 dans la classe), puis passe sur 283a98ec0
rouge constaté : 59090bc3b8ac5daed34227c17da451c745887c62 : rejoué sur 283a98ec09e8585ef723cf38b990473d594e2e49 : `P14TrackUndoTest#emptyingATrackSaysHowManyNotesWent` échoue (2 test(s) rouge(s) sur 6 dans la classe), puis passe sur 59090bc3b
rouge constaté : d79b9190cf8bc798d585eed1a85ab09f790907e0 : rejoué sur 59090bc3b8ac5daed34227c17da451c745887c62 : `P14TrackUndoTest#theArpeggiatorShownOnPlaysOnTheTrackUndoComesBackTo` échoue (1 test(s) rouge(s) sur 6 dans la classe), puis passe sur d79b9190c
rouge constaté : 354cc78dd909900dc5df609297af6897c55a48cd : rejoué sur d79b9190cf8bc798d585eed1a85ab09f790907e0 : `P14KeptLevelTest#anotherSynthSoundKeepsTheVolumeISet` échoue (4 test(s) rouge(s) sur 6 dans la classe), puis passe sur 354cc78dd
rouge constaté : a4f1a6425b42886a0db421c2804ce2df6cf55a30 : rejoué sur 354cc78dd909900dc5df609297af6897c55a48cd : `P14KeptLevelTest#theMessageAboutTheNoteGoesOnceTheNoteIsSet` échoue (2 test(s) rouge(s) sur 6 dans la classe), puis passe sur a4f1a6425
rouge constaté : 77bcd3b8ec38a8a04387ced2ed687db02747ab5f : rejoué sur 1d1781ff357901d765525e5b6f2e64a9e4f39f61 : `P14FittingTest#theBoardServesWhileASongIsFitted` échoue (1 test(s) rouge(s) sur 2 dans la classe), puis passe sur 77bcd3b8e
rouge constaté : e51e4826abc7f6a8e0bda6fa60daeb1518bfeecf : rejoué sur 77bcd3b8ec38a8a04387ced2ed687db02747ab5f : `P14BoardTest#aPieceMovedSinceItWasSentLosesItsMark`, `P14BoardTest#anUndoStoppedOnItsWaySaysWhatIsLeft` échouent (3 test(s) rouge(s) sur 3 dans la classe), puis passent sur e51e4826a
rouge constaté : ec13cb3c39e1d9f7d0e9d9bab4d0d7ae65a468c1 : rejoué sur e51e4826abc7f6a8e0bda6fa60daeb1518bfeecf : `P14BoardTest#aVoiceOnFullPadsSpeaksOfThePhrasesReallyLeft` échoue (1 test(s) rouge(s) sur 3 dans la classe), puis passe sur ec13cb3c3
rouge constaté : 5ccc8d541951ced6a10e7bd2b9f436ebecd16dce : rejoué sur 751c0e2243ffc7a58491e4fa9d54500c47d344e4 : `P14TrackBarTest#theChosenChipStaysWholeWithAWideSoundButton` échoue (3 test(s) rouge(s) sur 6 dans la classe), puis passe sur 5ccc8d541
rouge constaté : 5256e4f8cf9c051f453f51de60004f5943bb1385 : rejoué sur 5ccc8d541951ced6a10e7bd2b9f436ebecd16dce : `P14TrackBarTest#aNameTypedThenRetourIsThereAgain` échoue (2 test(s) rouge(s) sur 6 dans la classe), puis passe sur 5256e4f8c
rouge constaté : 2237477a2b855f537c2ad1d789d3c1452ad483ca : rejoué sur 5256e4f8cf9c051f453f51de60004f5943bb1385 : `P14TrackBarTest#theSimpleMenuSaysWhereTheLayersAre` échoue (1 test(s) rouge(s) sur 6 dans la classe), puis passe sur 2237477a2
rouge constaté : 74a26d3d418ed8f5f7e69cc97cf85ae960fe801e : rejoué sur 2237477a2b855f537c2ad1d789d3c1452ad483ca : `P14SearchTest#anotherTrackSetByHandDoesNotShowTheSearchOfTheFirst` échoue (1 test(s) rouge(s) sur 3 dans la classe), puis passe sur 74a26d3d4
rouge constaté : fc139c5fad6b7e73f1698957a2be9d1ce609d6d8 : rejoué sur 74a26d3d418ed8f5f7e69cc97cf85ae960fe801e : `P14SynthTopTest#aTrackAddedOpensItsKeyboardPageAtTheTop`, `P14SynthTopTest#aTrackAddedOpensItsNotesPageAtTheTop` échouent (2 test(s) rouge(s) sur 3 dans la classe), puis passent sur fc139c5fa
rouge constaté : 38780eefd7d35e35ab58e69a61e41ff08db02d89 : rejoué sur fc139c5fad6b7e73f1698957a2be9d1ce609d6d8 : `P14KeptNameTest#aSettingTurnedKeepsTheNameWithAMark`, `P14KeptNameTest#aPlaitsSoundTurnedKeepsTheNameWithAMark`, `P14KeptNameTest#anEffectAddedKeepsTheNameWithAMark` échouent (3 test(s) rouge(s) sur 4 dans la classe), puis passent sur 38780eefd
rouge constaté : adb417107f8c3fabbd280057861811240b828fbd : rejoué sur 8f5dc292580ca95ea869a95d42fc0e8ec545e665 : `P14EditedMarkTest#theNameAndItsMarkAreReadWholeOnTheTab` échoue (3 test(s) rouge(s) sur 4 dans la classe), puis passe sur adb417107
rouge constaté : a30e8af40533813a8f8039cd4df009b15c153678 : rejoué sur 4f4d0302fd19a13f588af387f8aac5bff78d9b87 : `P14TrackUndoTest#anEmptyTrackOfAKindIsSaid` échoue (1 test(s) rouge(s) sur 7 dans la classe), puis passe sur a30e8af40
rouge constaté : 3452ec740e71eda9f1c4c67ae5e31123647e68d5 : rejoué sur a30e8af40533813a8f8039cd4df009b15c153678 : `P14KeptLevelTest#aPacksInstrumentKeepsTheVolumeISet`, `P14KeptLevelTest#aLibrarySoundAlsoKeptKeepsTheVolumeISet` échouent (3 test(s) rouge(s) sur 9 dans la classe), puis passent sur 3452ec740
rouge constaté : 1d8cf4021e99888de361e840213ea9f2742ca20d : rejoué sur 3452ec740e71eda9f1c4c67ae5e31123647e68d5 : `P14KeptLevelTest#theMessageAboutTheNoteGoesWithItsTrack` échoue (1 test(s) rouge(s) sur 9 dans la classe), puis passe sur 1d8cf4021
rouge constaté : f0c60935b73f2e46da64fb1941adfedef679be6c : rejoué sur 1d8cf4021e99888de361e840213ea9f2742ca20d : `P14KeptNameTest#aLibrarySoundAsItIsNeverTakesTheNameOfAKeptOneNearIt` échoue (1 test(s) rouge(s) sur 5 dans la classe), puis passe sur f0c60935b
rouge constaté : 52c847bf59f2c2fe62fd8702c663818748bb5948 : rejoué sur 72f29b2f5b0dbeba44f81844f973a4797bf421d0 : `P14KeptLevelTest#theVolumeOfAKeptSoundGoesWithIt` échoue (1 test(s) rouge(s) sur 10 dans la classe), puis passe sur 52c847bf5
rouge constaté : b84b18165940a26c31699257070bbd5e83e83075 : rejoué sur 3dbb1640d57fefe655b5e67f14f76811eb38bb33 : `P14KeptLevelTest#theVolumeOfAKeptSoundAlreadyThereGoesWithIt`, `P14KeptLevelTest#theVolumeISetComesBackAfterAnUndo`, `P14KeptLevelTest#theVolumeOfADeletedTrackStaysGone` échouent (3 test(s) rouge(s) sur 13 dans la classe), puis passent sur b84b18165
rouge constaté : 45147f64b36f5f62742e0a1ddb4bc9b335868e6f : rejoué sur 14a4c3571c94dd97cddec621a0ee36943a99d6f4 : `P14KeptLevelTest#keepingASoundDoesNotLoseTheVolumeISet` échoue (1 test(s) rouge(s) sur 14 dans la classe), puis passe sur 45147f64b

## Pas vérifié
- Les relecteurs n'ont rejoué aucun test : ils ont lu les preuves.
- Rien n'a été essayé sur un vrai téléphone.
- N-76b-1 est prouvé sur le composant de recherche, pas sur l'écran entier.

## Relais du paquet 56 (relecture neuve de la fusion)

Relecteurs neufs, en lecture seule, sans rejouer de test.
1. La fusion `983aa7743c` (P-49 et les lots du paquet 56 repris dans la branche) : 0 bloquant, 0 grave ; les comportements des deux côtés sont gardés.
2. Le seul code arrivé ensuite est le geste changé de `P49CutAskTest`, relu avec P-49 : 0 bloquant, 0 grave. La dernière fusion n'apporte que des textes (vérifié par comparaison).
3. La section « Relais du paquet 56 » du rapport, écrite ensuite, n'a pas été relue.

Verdict : 0 bloquant, 0 grave
