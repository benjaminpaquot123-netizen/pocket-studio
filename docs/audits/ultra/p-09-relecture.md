# P-09 : relecture neuve

relu : 6d8d8fb95b3afa737056689d70e52dae81ba9cd7

Relectures par des sous-agents qui n'ont rien écrit du lot, en lecture seule (aucun test lancé par eux). Une par un relecteur neuf sur chacune de ces têtes : `0b003e8d36`, `9163811e0f`, `13e4e2d0bd`, `7bc5f5a9b8`. Le dernier a ensuite relu les retouches du rapport jusqu'à la tête ci-dessus (aucun code de l'appli).

**Portée du verdict** : il porte sur ce que le lot apporte. Un défaut d'avant le lot reste ouvert, dans des fichiers interdits au lot, et le dernier relecteur le classe bloquant (perte de travail) : c'est le reste de C18-rythme-313, premier point d'« Ouverts ». Le rapport ne le dit pas réparé.

## Trouvés et réglés
1. Mineurs de la première : tempo changé pendant que la capture attend, son qui arrive pendant « Montre-moi », fichier long mis à la place d'un clip joué une fois. Réglés par `91ec38546b`.
2. Vu sur les captures par le correcteur : l'avis de la couche refusée était caché derrière la feuille du pad. Réglé par `cc9767a6f9`.
3. Constat de la deuxième, classé grave : la démonstration touchée revenait avec l'image suivante. Réglé par `a59ac96665`.
4. Textes du rapport trop larges ou incomplets (portée de la ligne voulue, lignes de `RhythmScreen.kt`, erreur d'import tardive). Réglés jusqu'à la tête relue.

## Ouverts
- C18-rythme-313, le reste, d'avant le lot, classé bloquant par le dernier relecteur : glisser le doigt sur les cases, « Remplir » ou « Vider » pendant « Montre-moi » n'arrête pas la démonstration ; les coups posés sont perdus et « Annuler » ramène la démonstration. À réparer dans `RvmDrumPattern.kt:94` et `RhythmScreen.kt` (`:1095`, `:1366-1375`, `:1392-1395`, `:2210`). Constaté par un essai du correcteur pour le trait ; lu dans le code pour les autres.
- Mineur, supposé : `endTutoDemoShown` appelée depuis un autre fil. Aucun appelant de ce genre n'a été cherché.
- Mineur : un import qui échoue après un changement de pad affiche son erreur sur le nouveau pad.
- Mineur : une coupe trouvée par l'appli, puis enlevée pendant une nouvelle recherche, revient (`RvmSlicer.kt:79`, hors du lot).
- Mineur : le fondu de sortie d'un son gardé depuis une piste gelée diffère de celui du moteur.
- Les autres mineurs des relectures sont dans « À savoir » du rapport.
- Non contrôlé par les relecteurs : les totaux des tests, la qualité des traductions, l'écoute, un vrai téléphone, les autres gestes en modification discrète pendant une démonstration.

## Rouges constatés
Joués par le correcteur. Preuves dans `rouges-constates/`.

rouge constaté : 5ff0bed33fe8f2cdce7e73bcaa534200a84b7bcf : rejoué sur 7af2d75989fbb8531a9374b28baa973e6568f5cc : P09KitsTest, 3 rouge(s) : #clearingAPadSaysHowManyHitsWentWithUndo, #anotherPadLeavesTheErrorBehind, #aLayerAboveOneAt127IsSaidToHaveNoRoom ; vu sur le premier : « expected:<Coups effacés : 3> but was:<null> »
rouge constaté : e2b1612db9b75364fdfe60b8d6dc9cf359ca5068 : rejoué sur cc8b77ea6512e013db7a8057e4fcb1d387d4a3bc : P09KitsTest, 7 rouge(s) : #theBarsSaidAreTheLongestLoops, #oneUndoTakesTheSoundAndTheTrackMadeForIt, #aChangeWhileTheSoundArrivesKeepsItsOwnStep, #aFileOfAlmostTwoMinutesIsNotSaidTooLong, #aFileOfAlmostFiveMinutesIsNotSaidTooLongOnATrack, #aFileInPlaceOfALoopKeepsItsSettings, #aSettingMadeWhileTheFileArrivesStays ; vu sur le premier : « said: À ce tempo, une piste audio boucle au bout de 64 mesures : choisis « Tout le morceau » pour que « p09 » joue en entier. »
rouge constaté : 3e0f3a2cc2a21669144e4ed5b6ff621c0140af9d : rejoué sur aeeefc11c86f158c1144363f139fcd6784845f18 : P09KitsTest, 1 rouge(s) : #aKeptClipHasItsVolumeAndItsFades ; vu sur le premier : « start, half the fade in, middle, half the fade out expected:<[0.0, 0.125, 0.25, 0.125]> but was:<[0.5, 0.5, 0.5, 0.5]> »
rouge constaté : f2c8b5b8a57093db92a5fdb6ae08e786c564e7ab : rejoué sur cece41cb2478782a738481edebd2f70604daac79 : P09KitsTest, 4 rouge(s) : #aCellTouchedDuringTheDemonstrationSilencesIt, #theCaptureWaitsForTheInstrument, #aCaptureCancelledWhileItWaitsNeverComes, #aReferenceKeepsItsWholeName ; vu sur le premier : « heard expected:<120.0> but was:<77.0> »
rouge constaté : 316ceb90df30d1bbfce993f3c84c371adff14d29 : rejoué sur e60011931729ce7eae22f8ad5ba4a5177943a51b : P09EcouteTest, 2 rouge(s) : #aRefusedSoundIsSaid, #anotherSongKeepsTheSound ; vu sur le premier : « at « Écouter » expected:<Un appel ou une autre appli utilise le son : réessaie après.> but was:<null> »
rouge constaté : 91ec38546b7344279ab8e98e67a38167c039ec0c : rejoué sur e4d0e023ab3cfc77fdd7ec943897eba681f9616e : P09KitsTest, 3 rouge(s) : #theTempoChangedWhileTheCaptureWaitsGivesItsLength, #aSoundLandingDuringTheDemonstrationLandsInTheProject, #aLongFileInPlaceOfAClipPlayedOnceIsNotSaidTooLongForALoop ; vu sur le premier : « frames expected:<192000> but was:<96000> » (joué dans l'arbre de travail avant correction, au contenu exact de ce commit)
rouge constaté : cc9767a6f99ee28ca2a98ee5f09b373fd3a9ac36 : rejoué sur a26d155ea6dab0e197cc182db0d3f220e646c86a : P09KitsTest, 1 rouge(s) : #noRoomForALayerIsSaidOverThePadSheet ; vu sur le premier : « said over the windows: «  » (joué dans l'arbre de travail avant correction, au contenu exact de ce commit)
rouge constaté : a59ac966658e7353027c304f48247f4b6b4c8faa : rejoué sur 9f0c9095e22707b92cb30c58e0210e275a57dedb : P09KitsTest, 1 rouge(s) : #theNextPicturesOfADemonstrationTouchedStayAway ; vu sur le premier : « shown expected:<120.0> but was:<78.0> »

Verdict : 0 bloquant, 0 grave
