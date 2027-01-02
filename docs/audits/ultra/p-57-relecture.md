# Relecture P-57
relu : 483a4d1cb30cb0019391691493a91c6e6df18321

## Méthode
Des relecteurs neufs, en lecture seule, qui n'ont écrit ni le code ni les tests et n'ont lancé aucun test.
1. Le code, en quatre passes : `4a4731c3fd`, `f40150a800`, `7010f0d664`, puis `0b560a4126`. Aucun code n'a changé depuis.
2. Le rapport, les décisions et les 26 dossiers de preuves, sur `4cf73a432d`. Depuis, seuls ses constats 1 à 4 ont été ajoutés au rapport ; la ligne « fichiers: » a été écrite en entier après le premier pré-vol ; ces ajouts n'ont pas été relus.

## Constats sur le code
1. **Grave, corrigé** (`de1ba5d36e`), `RvmPerformancePads.kt` : mémoire pleine à la fermeture, l'appli tombait et les pads partaient sans un mot. **corrigé**
2. **Grave, corrigé** (`c7290731e0`), `PlayedTake.kt` : appli balayée pendant l'écriture, les pads étaient perdus sans un mot. **corrigé**
3. **Mineurs, corrigés** (`7f5e6257b0`, `874c4f3f10`, `b5021d6e53`, `b4e67a9e90`, `6085691dd8`, `7e948168bb`, `7010f0d664`) : pad rempli pendant la pose, version remise ou en attente, perf réécoutée, vieille prise poussée dehors, pads comptés deux fois.
4. **Mineur, corrigé** (`7003435358`), `PlayedTake.kt` : une marque vide ne disait rien.
5. **Mineurs, laissés, déclarés au rapport** : un fichier de plus que les « pads joués » quand un pad est rechargé ; marque vide réécrite sur un téléphone plein, ou coupée au milieu de sa phrase ; journal des prises qui remet les pads ; appli tuée sans fermeture du morceau ; deux « Annuler » de versions très rapprochés.
6. **Écarté** : un échec d'écriture caché par un autre travail ; `RvmAudioJob.kt:18-24` le remontre.

## Constats sur le rapport et les preuves
1. **Mineur, corrigé** : l'attente de 15 s de `PlaybackService.kt` ne suffit pas à une longue prise ; le rapport le dit.
2. **Mineur, corrigé** : l'effet sur la suppression d'un morceau (`ProjectsViewModel.kt:332`) n'était pas écrit.
3. **Mineur, laissé** : le rouge de S-20-8 échoue par `.single()`, pas par un `assert`. Au rapport.

## Vérifié, bon
- 26 verts, chacun avec son rouge de même sujet et son dossier ; parents exacts ; les tests du sujet échouent, eux seuls, sans erreur de compilation.
- Aucun « vert: » ne touche que des tests. Tous les tests nommés existent. La liste « fichiers: » a tous les fichiers de l'appli (les tests et les textes y ont été ajoutés ensuite).
- Traductions : 14 langues, mêmes clés, mêmes `%s`.
- Aucun audio, secret, lien symbolique ni nom de modèle.
- Les lignes citées au rapport concordent avec le code.

## Rouges constatés
rouge constaté : f00b0986c05c74993f57402101592c8955ce6e4e : rejoué sur cbb64bc8a9aa7c867fac59274faa62812a192122 : `P57NomsPistesTest#bothSoundsOfAPadSayTheirPad` échoue (1 test(s) rouge(s) sur 2 joués), puis passe sur le vert
rouge constaté : 963e4920c8d019a01fd148df93a38863c0e99e63 : rejoué sur f00b0986c05c74993f57402101592c8955ce6e4e : `P57PadCoupeTest#aPadReplacedIsCutShortInTheTake`, `P57PadCoupeTest#aPadEmptiedIsCutShortInTheTake` échoue (2 test(s) rouge(s) sur 3 joués), puis passe sur le vert
rouge constaté : 58d2d8343432a2ed2eb53baeb24bbc01931f2b20 : rejoué sur 963e4920c8d019a01fd148df93a38863c0e99e63 : `P57LongueurBoucleTest#aLoopMadeLongerPlaysItsNewLengthFromThere` échoue (1 test(s) rouge(s) sur 2 joués), puis passe sur le vert
rouge constaté : a60c8a3c188d8f8e21a853c4e524dc29a7f8876d : rejoué sur 58d2d8343432a2ed2eb53baeb24bbc01931f2b20 : `P57PadsRemplacesTest#aTakeReplacedDoesNotSayItsPadsAreOnTheirTrack` échoue (1 test(s) rouge(s) sur 2 joués), puis passe sur le vert
rouge constaté : 145efb63389fdd2e1b5c9f4cc9bf028ac500c695 : rejoué sur a60c8a3c188d8f8e21a853c4e524dc29a7f8876d : `P57OccupeeTest#theAppStaysBusyUntilTheBrickIsThere` échoue (1 test(s) rouge(s) sur 1 joués), puis passe sur le vert
rouge constaté : 8618e2586081e48d579cec33a8c66005e627704c : rejoué sur 145efb63389fdd2e1b5c9f4cc9bf028ac500c695 : `P57FermePendantPadsTest#theProjectClosedWhileThePadsAreWrittenKeepsThem` échoue (1 test(s) rouge(s) sur 2 joués), puis passe sur le vert
rouge constaté : a2b31dc93af49c91875d5cfe2923db470da3894e : rejoué sur 8618e2586081e48d579cec33a8c66005e627704c : `P57PisteRepriseTest#threeVersionsWithPadsUseOneTrack` échoue (1 test(s) rouge(s) sur 3 joués), puis passe sur le vert
rouge constaté : 223a3317d1ff423c085a8465bd93753bfe0174e4 : rejoué sur a2b31dc93af49c91875d5cfe2923db470da3894e : `P57PisteMuetteTest#anOldTakePushedOutIsSaid`, `P57PisteMuetteTest#onATrackAtZeroThePadsAreHeard`, `P57PisteMuetteTest#onAMutedTrackThePadsAreHeard` échoue (3 test(s) rouge(s) sur 4 joués), puis passe sur le vert
rouge constaté : 36ecf4a9154e62c1d798d50949a287c587867966 : rejoué sur 840d8af5e164d937e7bcf2f793262cff8c9dd3ee : `P57DeuxPosesTest#twoTakesPlacedInARowTakeTwoPadsAndTwoNames` échoue (1 test(s) rouge(s) sur 3 joués), puis passe sur le vert
rouge constaté : dd265f5f3e206feb06c6317853785b58d69d5dbf : rejoué sur 36ecf4a9154e62c1d798d50949a287c587867966 : `P57AnnulerDitTest#undoSaysWhatItTookBack` échoue (1 test(s) rouge(s) sur 1 joués), puis passe sur le vert
rouge constaté : 47304ac3a5bf8fc8a8741376f478a9cd6931dcd6 : rejoué sur dd265f5f3e206feb06c6317853785b58d69d5dbf : `P57ArmeeEcouterTest#theTakeArmedWithRecIsSaidToBeOff` échoue (1 test(s) rouge(s) sur 2 joués), puis passe sur le vert
rouge constaté : 6c83b5e79f78097abdfc1ad981eb0427c6ea1ef0 : rejoué sur 47304ac3a5bf8fc8a8741376f478a9cd6931dcd6 : `P57ReecouterPerfTest#itIsHeardFromThePerfsSheet` échoue (1 test(s) rouge(s) sur 2 joués), puis passe sur le vert
rouge constaté : 14e65842e01c5019108af80fb2de7d49b15aada3 : rejoué sur 6c83b5e79f78097abdfc1ad981eb0427c6ea1ef0 : `P57TropCourteTest#notesWrittenAreNotSaidToBeNothing` échoue (1 test(s) rouge(s) sur 2 joués), puis passe sur le vert
rouge constaté : 977bad3e10e7d4a08e4e9253d4b3da4d0b173eee : rejoué sur 14e65842e01c5019108af80fb2de7d49b15aada3 : `P57ChronoTest#aFasterTempoDoesNotTurnTheClockBack` échoue (1 test(s) rouge(s) sur 2 joués), puis passe sur le vert
rouge constaté : 8c5b9b24bab8ab09ff7e4ea887c01b952eddc984 : rejoué sur 977bad3e10e7d4a08e4e9253d4b3da4d0b173eee : `P57PistePleineTest#aFullLoopKeepsEveryNoteAndSaysIt` échoue (1 test(s) rouge(s) sur 2 joués), puis passe sur le vert
rouge constaté : fdfad8ec2321efe8427fdb9b8e6a1ba5d981fc5c : rejoué sur 8c5b9b24bab8ab09ff7e4ea887c01b952eddc984 : `P57VersionFeuilleTest#theSheetOpenedAgainAfterATakeStillBringsItBack`, `P57VersionRevientTest#itComesBackAfterATake`, `P57VersionRevientTest#itComesBackAfterTheAppStartedAgain` échoue (3 test(s) rouge(s) sur 6 joués), puis passe sur le vert
rouge constaté : de1ba5d36e4fff670ebc0f340d503872835382ec : rejoué sur 93755881022e301fee1f3d4cee04377419a1ce7b : `P57FermePendantPadsTest#readAgainBeforeTheyWereWrittenItIsSaid`, `P57FermeSansMemoireTest#outOfMemoryAtCloseIsSaidAndTheAppStays`, `P57FermeSansMemoireTest#twoTakesStillWrittenAtCloseAreBothKept`, `P57FermeSansMemoireTest#onAnotherProjectTheWordNamesTheOneLeft` échoue (4 test(s) rouge(s) sur 7 joués), puis passe sur le vert
rouge constaté : 7f5e6257b0c30f34ab1685b8025f5601219e6bc9 : rejoué sur de1ba5d36e4fff670ebc0f340d503872835382ec : `P57DeuxPosesTest#aPadFilledMeanwhileIsNotCovered` échoue (1 test(s) rouge(s) sur 4 joués), puis passe sur le vert
rouge constaté : 874c4f3f1032f2ae2f06bac5d98c69c2ad7b1a7a : rejoué sur 7f5e6257b0c30f34ab1685b8025f5601219e6bc9 : `P57VersionRevientTest#theOldestWaitsForRoom`, `P57VersionRevientTest#madeTheSongItIsNotOfferedAgain` échoue (2 test(s) rouge(s) sur 6 joués), puis passe sur le vert
rouge constaté : b5021d6e53fd4e6285c9a71fe8a3cb2b61a0c7bb : rejoué sur 874c4f3f1032f2ae2f06bac5d98c69c2ad7b1a7a : `P57ArmeeEcouterTest#aPerfHeardAgainSaysTheTakeArmedIsOff` échoue (1 test(s) rouge(s) sur 3 joués), puis passe sur le vert
rouge constaté : b4e67a9e90477512d5b788aeabaf06114da88e92 : rejoué sur b5021d6e53fd4e6285c9a71fe8a3cb2b61a0c7bb : `P57ReecouterPerfTest#itIsHeardFromWhereItStarts` échoue (1 test(s) rouge(s) sur 4 joués), puis passe sur le vert
rouge constaté : 6085691dd8c5784abaac6beb48a36184c3a90bcc : rejoué sur fe1558db473ba1b1b412eb2fc1a8c030a97e57c3 : `P57PisteMuetteTest#anOldTakePushedOutAtCloseIsSaid` échoue (1 test(s) rouge(s) sur 5 joués), puis passe sur le vert
rouge constaté : c7290731e03244c33e775667e66715b350f64623 : rejoué sur 67adb68fe2326bf378cb8c853d5ed5e4de5bbf08 : `P57FermeSansMemoireTest#theAppKilledWhileThePadsAreWrittenSaysIt` échoue (1 test(s) rouge(s) sur 5 joués), puis passe sur le vert
rouge constaté : 7e948168bb87a4178965292b67896ce3f306ba8d : rejoué sur 1a7e8fffb4a37e7af130497c025b466f98d8c254 : `P57PisteMuetteTest#onAnotherProjectTheOldTakeIsSaidWithItsSong` échoue (1 test(s) rouge(s) sur 6 joués), puis passe sur le vert
rouge constaté : 7010f0d664c0d0b1e4d01a9f530a08b307b2df66 : rejoué sur d5517bd0746ecfc1d056f07c1e49500b389dba79 : `P57ReecouterPerfTest#aPadReloadedCountsOnce` échoue (1 test(s) rouge(s) sur 5 joués), puis passe sur le vert
rouge constaté : 7003435358c8bb82084f2a24320a57761cb98483 : rejoué sur e90810a74a50de5d6f4e92a4802c7a95c50effd5 : `P57FermeSansMemoireTest#aMarkCutShortStillSaysIt` échoue (1 test(s) rouge(s) sur 6 joués), puis passe sur le vert

## Pas vérifié
- Les relecteurs n'ont rejoué aucun test : ils ont lu les preuves. Les totaux de fin viennent du rapport.
- Rien n'a été essayé sur un vrai téléphone.
- « Appli balayée » est imité, pas joué sur un appareil.

## Relais du paquet 56 (relecture neuve de la fusion)

Un relecteur neuf, en lecture seule, sans rejouer de test, sur la fusion `cb9a5e82e3` (les 14 lots du paquet 56 repris) : 0 bloquant, 0 grave. Chaque fichier touché des deux côtés est identique à l'un des deux parents.
- Mineur : `P34PadLiveUndoTest.kt:157`, un commentaire cite encore `withPadsOnEmptyTrack`, retirée par P-57.
- Non vérifié par lui : tests des deux côtés comparés un par un, fin de `PartHeader.kt`, textes `trCount`.
- La section « Relais du paquet 56 » du rapport, écrite ensuite, n'a pas été relue.

Verdict : 0 bloquant, 0 grave
