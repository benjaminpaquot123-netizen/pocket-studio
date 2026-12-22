# CHERCHE-18, zone « live » : Live, Pad Live, lecture

Code cherché : `3d7ac8d15d30e19d5bdab0566cf1ba6e2700f160`. Branche `eq/cherche-live`. Rien n'est réparé : chaque défaut a son test rouge joué, relu par un relecteur neuf qui a cherché à le réfuter.
Chemins : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, PM/ et TM/ = `project-model/src/{main,test}/kotlin/com/pocketstudio/model/`.
Rejouer : `./gradlew --continue :project-model:test --tests '*Cherche18Live*' :app:testDebugUnitTest --tests '*Cherche18Live*'`. Dernier passage : tous les tests cités sont rouges, chacun pour sa raison ; soixante-douze tests témoins de ces classes sont verts.
Lots prêts : `docs/lots/C18-LIVE-1.md` à `C18-LIVE-10.md`.

## Défauts prouvés

### C18-live-01 (grave) Une boucle d’un autre tempo se décale dans « Pads live »
- Écran : Live, prise avec pads. Lot : C18-LIVE-1.
- Gestes : Pad avec une boucle à 90 dans un morceau à 120 ; la jouer pendant une prise ; écouter la piste « Pads live ».
- On voit : En direct la boucle est calée ; dans la prise elle garde sa vitesse d’origine : son 3e temps tombe au temps 6,67 au lieu de 6.
- Cause : A/rhythm/RhythmViewModel.kt:6018-6023 (le direct cale par 882-894, `TempoFits.want`), A/padlive/PerfShare.kt:168-169 (même faute)
- Acceptation : La boucle que j’ai entendue calée pendant la prise est calée aussi quand je réécoute.
- Test rouge : `Cherche18LivePerfTest#aLoopOfAnotherTempoStaysOnTheBeatInTheTake`

### C18-live-02 (grave) Un pad vidé pendant une prise perd ce qu’il a joué
- Écran : Live, prise avec pads. Lot : C18-LIVE-1.
- Gestes : Prise en cours, jouer un pad, le vider (ou changer son son), arrêter.
- On voit : Ce que le pad a joué avant n’est plus dans la prise.
- Cause : A/rhythm/RhythmViewModel.kt:6120, PM/LivePadTake.kt:30 (`spans`)
- Acceptation : Ce que j’ai joué pendant la prise y est, même si j’ai vidé le pad ensuite.
- Test rouge : `Cherche18LivePriseTest#aPadClearedDuringATakeKeepsWhatItPlayed`

### C18-live-03 (grave) Une boucle en attente au moment de ● manque dans la prise
- Écran : Live, prise avec pads. Lot : C18-LIVE-1.
- Gestes : Toucher une boucle (elle attend sa mesure), puis ● aussitôt.
- On voit : On l’entend pendant toute la prise, elle est absente à la réécoute.
- Cause : A/rhythm/RhythmViewModel.kt:5643 (`performancePadsAtStart` ne garde que l’état 2)
- Acceptation : Toute boucle entendue pendant la prise est dans la prise.
- Test rouge : `Cherche18LivePriseTest#aLoopWaitingWhenRecordIsPressedIsInTheTake`

### C18-live-04 (grave) L’appli tuée en pleine prise : les pads joués sont perdus et la prise est dite « gardée »
- Écran : Live, Pad Live. Lot : C18-LIVE-1.
- Gestes : Prise en route, jouer des pads, puis l’appli est tuée (ou fermée) avant « Fin » ; la rouvrir.
- On voit : « Ta prise Live a été gardée : elle est dans le morceau » ; la piste « Pads live » manque, sans un mot.
- Cause : PM/Performance.kt:163-201 (`TakeJournal` n’a aucun champ pour les pads), A/rhythm/RhythmViewModel.kt:737-743, 5997-6000 (les taps ne vivent qu’en mémoire), A/rhythm/ProjectOpening.kt:96-120
- Acceptation : L’appli s’arrête en pleine prise : à la réouverture, les pads que j’ai joués y sont (au pire, l’appli me dit qu’ils manquent).
- Test rouge : `Cherche18LiveCoupeeTest#aTakeTheAppCouldNotFinishKeepsItsPadsOrSaysSo`

### C18-live-05 (gêne) Annuler une prise juste après « Fin » : ses pads reviennent tout seuls et « Rétablir » est perdu
- Écran : Pad Live, Live. Lot : C18-LIVE-1.
- Gestes : Prise avec des pads, « Fin », puis ↶ tout de suite, pendant « Écriture des pads live… ».
- On voit : La prise s’en va, puis la piste « Pads live » se pose quand même dans le morceau, et ↷ ne rend plus la prise.
- Cause : A/rhythm/RhythmViewModel.kt:11223 (`undo` n’arrête pas l’écriture en cours) ; sa fin, l. 6038-6045, ajoute la piste sans vérifier que la prise est encore là
- Acceptation : J’annule une prise pendant que ses pads s’écrivent : rien n’en revient, et « Rétablir » la rend.
- Test rouge : `Cherche18LiveRetourTest#undoWhileTheTrackIsWrittenTakesAllAwayToo`

### C18-live-06 (gêne) Une prise annulée est toujours dite « gardée »
- Écran : Pad Live, Live. Lot : C18-LIVE-1.
- Gestes : Prise finie, puis ↶ de la barre du haut.
- On voit : « Perf gardée » (Live : « Morceau écrit ») reste, avec « Écouter » et « Partager », qui jouent et envoient le morceau sans la prise ; la durée affichée est celle du morceau restant.
- Cause : A/rhythm/RhythmViewModel.kt:11223-11273 (`undo` ne touche pas `_take`, alors que `undoPerformance`, l. 6244-6256, le remet à zéro) ; dire ce que ↷ affiche
- Acceptation : J’annule ma prise par ↶ : l’écran ne dit plus qu’elle est gardée.
- Test rouge : `Cherche18LiveRetourTest#aTakeUndoneIsNoLongerSaidWritten`

### C18-live-07 (gêne) Annuler une modification plus ancienne enlève les étoiles gagnées et change la page montrée
- Écran : Pad Live. Lot : C18-LIVE-1.
- Gestes : 1. Modifier un pad, gagner des étoiles, « Annuler ». 2. Changer le tempo, passer à la page C, « Annuler ».
- On voit : 1. Les étoiles disparaissent. 2. Pad Live revient à la page A.
- Cause : A/rhythm/RhythmViewModel.kt:3611-3616 (`keepLiveSettings` ne garde ni `padLive.page` ni les étoiles, écrites par `editQuietly` : A/padlive/PadLiveController.kt:190-194, « never undone », et A/padlive/Challenge.kt:294)
- Acceptation : J’annule autre chose : mes étoiles restent gagnées et la page montrée ne bouge pas.
- Test rouge : `Cherche18LivePadsTest#undoingAnEarlierEditKeepsTheStars`, `Cherche18LivePageTest#undoingAnOlderChangeKeepsThePageShown`

### C18-live-08 (gêne) Une case de la 303 enregistrée rejoue une autre hauteur que celle jouée
- Écran : Live, une case de la 303. Lot : C18-LIVE-1.
- Gestes : Changer la note de base de la 303 (ou la tonalité, si aucune brique n’a de note de 303), ou partir d’une chanson de style dont la base n’est pas 36. Pendant que la musique tourne, ouvrir le menu de la case 303 d’une brique non montrée ; ou, même à l’arrêt, celui d’une brique neuve. « Jouer et enregistrer ici », jouer.
- On voit : Au retour, la case joue d’autres notes : 45 jouée, 54 entendue avec une base passée de 36 à 45.
- Cause : PM/LiveCells.kt:210 (`acidSteps` compte depuis la base écrite dans la brique, restée à l’ancienne valeur, 36 pour une brique neuve) ; la case se rejoue avec la base du morceau, commune à toutes les briques (`showing`, PM/Scenes.kt:293-295)
- Acceptation : Ce que je joue sur la 303 dans une case se rejoue à la même hauteur, quelle que soit la note de base.
- Test rouge : `Cherche18LiveAcideModelTest#aBrickNotShownPlaysTheNoteRecorded`, `Cherche18LiveAcideModelTest#aNewBrickPlaysTheNoteRecorded`

### C18-live-09 (gêne) Une « Nouvelle version » joue encore les pads de la prise qu’elle remplace
- Écran : Live. Lot : C18-LIVE-1.
- Gestes : Page Live : une prise avec des pads, « Fin » ; une seconde prise en « Nouvelle version », sans pads ; écouter le morceau.
- On voit : La piste « Pads live » de la première prise joue par-dessus la seconde ; deux prises avec pads en empilent deux.
- Cause : PM/Performance.kt:341 (`writeTake` ne change que le morceau et les courbes), A/rhythm/RhythmViewModel.kt:6007-6050 (ajoute toujours une piste)
- Acceptation : Ma nouvelle version ne joue que ce que j’y ai joué ; les pads de la prise d’avant ne se perdent pas, ↶ les rend.
- Test rouge : `Cherche18LiveCoupeeTest#aNewVersionWithoutPadsDoesNotPlayThePadsOfTheTakeBefore`

### C18-live-10 (détail) « Tempo calé sur … · Annuler » reste après ↶
- Écran : Pad Live, Live. Lot : C18-LIVE-1.
- Gestes : Projet vide : poser sur un pad une boucle à 113, puis ↶.
- On voit : Le son est parti et le tempo revenu à 120, mais le bandeau annonce encore 113 (12 s au plus).
- Cause : A/rhythm/RhythmViewModel.kt:950-973 (`_tempoSet` n’est jamais vidé par `undo`)
- Acceptation : J’annule le son qui a calé le tempo : le bandeau s’en va avec lui.
- Test rouge : `Cherche18LiveRetourTest#theTempoBannerGoesWithTheSoundUndone`

### C18-live-11 (gêne) Un effet allumé sur le dernier temps d’une prise reste allumé jusqu’au bout de la chanson
- Écran : Live, prise. Lot : C18-LIVE-1.
- Gestes : Prise en cours, toucher un effet « marche/arrêt » sur le tout dernier temps, arrêter la prise.
- On voit : Tout ce qui suit la prise joue avec l’effet. Touché un temps plus tôt, il s’éteint bien (test témoin vert).
- Cause : PM/Performance.kt:377-382 (`writeTake`)
- Acceptation : Après ma prise, la suite de la chanson sonne comme avant, même si j’ai touché un effet au dernier moment.
- Test rouge : `Cherche18LivePriseModelTest#anEffectTappedOnTheLastBeatEndsWithTheTake`

### C18-live-12 (gêne) « Tout remettre » pendant l’attente d’un effet écrit quand même l’effet
- Écran : Live, effets. Lot : C18-LIVE-1.
- Gestes : Prise en cours, toucher un effet qui attend le temps, puis « Tout remettre » avant qu’il parte.
- On voit : Un temps d’effet jamais entendu est écrit dans la chanson.
- Cause : A/rhythm/RhythmViewModel.kt:5146 (`livePressLine.clear()` sans oublier le geste dans la prise, voir 5080-5097)
- Acceptation : Un effet annulé avant de partir ne laisse rien dans ma prise.
- Test rouge : `Cherche18LivePriseTest#resetWhileAnEffectWaitsWritesNothing`

### C18-live-13 (gêne) Annuler une prise enlève aussi le pack, la page et les étoiles de Pad Live, et le nombre de lignes de la grille
- Écran : Live, Pad Live. Lot : C18-LIVE-1.
- Gestes : 1. Pad Live : prise, charger un autre pack, changer de page ou gagner des étoiles (« À moi ! »), « Fin », « Plus » › « Annuler (défaire) ». 2. Live : prise, régler « Cases » sur 4 lignes, « Annuler la prise ».
- On voit : 1. Les pads gardent les sons du nouveau pack, mais le bouton redonne l’ancien nom, la page revient en arrière et les étoiles sont perdues. 2. La grille reprend son ancienne taille.
- Cause : PM/Performance.kt:315-319 (`takeUndoTarget` garde `live`, ni `padLive` ni `liveRows` ; contraire à DECISIONS:719). `padLive.take`, écrit plus tard, part avec la prise
- Acceptation : Annuler la prise n’enlève que la prise.
- Test rouge : `Cherche18LivePriseModelTest#undoingATakeKeepsTheGridSize`, `Cherche18LivePriseModelTest#undoingATakeKeepsPadLivesPackPageAndStars`

### C18-live-14 (détail) Fausse alerte « Plus aucune partie possible : la prise va s’arrêter. »
- Écran : Live, prise. Lot : C18-LIVE-1.
- Gestes : Chanson longue, prise en cours, choisir de remplacer la chanson.
- On voit : L’alerte s’affiche alors que la place ne manque pas.
- Cause : A/rhythm/RhythmViewModel.kt:5539-5546, 5629, 6202
- Acceptation : L’appli ne m’annonce la fin de la prise que si elle va vraiment s’arrêter.
- Test rouge : `Cherche18LivePriseTest#replacingALongSongDoesNotSayTheSongIsFull`

### C18-live-15 (grave) ■ pendant l’enregistrement d’une case : la case reste vide
- Écran : Live, briques. Lot : C18-LIVE-2.
- Gestes : Enregistrer une case, jouer, toucher ■, puis finir l’enregistrement (ou quitter le Live).
- On voit : L’appli dit toujours qu’elle enregistre ; à la fin « Rien n’a été joué : la case reste vide. », les notes jouées sont perdues ; en quittant le Live, la musique repart toute seule.
- Cause : A/rhythm/RhythmViewModel.kt:10635 (`toggleTransport` ne touche jamais à `_cellRecording`), 10156 (`playedClock` change d’horloge à l’arrêt), 5843-5868 (`stopCellRecording`), 5189 (`leaveLive`)
- Acceptation : ■ arrête aussi l’enregistrement de la case et garde ce que j’ai joué ; quitter ensuite ne relance rien.
- Test rouge : `Cherche18LiveGrilleTest#aCellEndedAfterStopKeepsWhatWasPlayed`, `Cherche18LiveGrilleTest#stopEndsTheCellRecording`, `Cherche18LiveGrilleTest#leavingAfterStopDoesNotStartTheMusic`

### C18-live-16 (gêne) « Vider la case » vide aussi les cases du même son dans les autres briques
- Écran : Live, briques. Lot : C18-LIVE-2.
- Gestes : Case audio présente dans plusieurs briques, « Vider la case » dans une seule.
- On voit : Les autres briques perdent aussi ce son.
- Cause : PM/LiveCells.kt:266-275 (`withClearedCell`)
- Acceptation : Je vide une case : les autres briques gardent la leur.
- Test rouge : `Cherche18LiveGrilleTest#emptyingOneAudioCellKeepsTheOthers`

### C18-live-17 (gêne) « ■ Tout » puis ■ d’une colonne : la lecture tourne dans le silence
- Écran : Live, briques. Lot : C18-LIVE-2.
- Gestes : « ■ Tout », puis ■ d’une colonne avant la fin de la mesure.
- On voit : Plus rien ne sonne, mais l’appli reste en lecture. « ■ Tout » seul arrête bien (test témoin vert).
- Cause : A/rhythm/RhythmViewModel.kt:5346 (`armSlots`), 5453 (`onLaunched`)
- Acceptation : Quand j’ai tout arrêté, la lecture s’arrête.
- Test rouge : `Cherche18LiveGrilleTest#aColumnStopAfterStopAllStillStopsEverything`

### C18-live-18 (gêne) « ■ Tout » puis un doigt qui fait défiler la grille : la lecture tourne dans le silence
- Écran : Live, briques. Lot : C18-LIVE-2.
- Gestes : « ■ Tout », puis glisser la grille en partant d’une case avant la fin de la mesure.
- On voit : Plus rien ne sonne, l’appli reste en lecture.
- Cause : A/rhythm/RhythmViewModel.kt:4713-4729 (`retractLive` efface `stopAllArmed`, l. 4720, sans le remettre)
- Acceptation : Quand j’ai tout arrêté, faire défiler la grille n’empêche pas la lecture de s’arrêter.
- Test rouge : `Cherche18LiveGrilleTest#scrollingAfterStopAllStillStopsEverything`

### C18-live-19 (gêne) « Dupliquer » écrit dans une brique qui porte déjà un passage de Remix
- Écran : Live, briques. Lot : C18-LIVE-2.
- Gestes : Une brique ne contient qu’un passage de Remix ; dupliquer une autre brique.
- On voit : La copie tombe dessus et joue en plus un passage que personne n’y a mis.
- Cause : PM/Scenes.kt:433 (`firstEmptyScene` ignore `remix.cells`)
- Acceptation : Une copie va dans une brique vraiment vide.
- Test rouge : `Cherche18LiveGrilleTest#duplicatingDoesNotTakeABrickWithASongPassage`, `Cherche18LivePriseModelTest#aBrickWithASongPassageIsNotEmpty`

### C18-live-20 (gêne) Le passage de Remix ne suit pas une brique dupliquée
- Écran : Live, briques. Lot : C18-LIVE-2.
- Gestes : Dupliquer une brique qui porte un passage de Remix.
- On voit : La copie a tout, sauf le passage.
- Cause : PM/Scenes.kt:391 (`copySceneTo`)
- Acceptation : La copie d’une brique joue la même chose que l’originale.
- Test rouge : `Cherche18LivePriseModelTest#aBrickCopiedKeepsItsSongPassage`

### C18-live-21 (gêne) Une brique déplacée pendant qu’elle joue ou attend reste allumée à son ancienne place dans le Live
- Écran : Blocs, Live. Lot : C18-LIVE-2.
- Gestes : Briques A, B, C ; C joue. Dans « Blocs », la déplacer en F, puis ouvrir le Live. Ou bien : lancer la ligne B et la déplacer en G avant la barre de mesure.
- On voit : La musique continue, mais le Live allume l’ancienne ligne, vide ; après un échange, c’est la mauvaise brique qui paraît jouer. Une brique qui attend reste, elle aussi, marquée à son ancienne place. Hors du morceau, cela dure jusqu’au prochain lancement ou ■ ; pendant le morceau, jusqu’à la partie suivante.
- Cause : A/rhythm/RhythmViewModel.kt:3803-3807 (`followSceneMove` suit la partie entendue, pas `_liveGrid`) ; le moteur garde aussi l’ancien numéro d’une brique armée, que `onLaunched` (l. 5433-5450) suit : le renvoyer. Même chemin : `removeEmptyScene` (l. 3740), annuler et rétablir (l. 11254, 11276)
- Acceptation : Une brique déplacée pendant qu’elle joue ou qu’elle attend est allumée, ou marquée en attente, à sa nouvelle place dans le Live.
- Test rouge : `Cherche18LiveSuiteTest#aBrickMovedWhilePlayingStaysLitAtItsNewPlace`, `Cherche18LiveSuiteTest#aBrickMovedWhileWaitingWaitsAtItsNewPlace`

### C18-live-22 (gêne) ↶ après avoir enlevé une brique vide pendant que le morceau joue : le morceau perd sa place
- Écran : Structure, Live. Lot : C18-LIVE-2.
- Gestes : Morceau Intro puis Drop, une brique vide entre les deux ; « Pendant la lecture : rester sur ma partie » ; pendant que Drop joue, montrer la brique vide, « Supprimer », puis ↶.
- On voit : La brique revient, mais le morceau ne sait plus où il en est ; enlever la brique, ou annuler le déplacement d’une brique, le garde pourtant à sa place.
- Cause : A/rhythm/RhythmViewModel.kt:3742 (`removeEmptyScene` fait `session.edit` sans l’étiquette `SceneMove` que pose `moveScene` ; `undo` l. 11253 et `redo` l. 11275 ne suivent les briques qu’avec elle). `SceneMove(from, to, replace)` (PM/Scenes.kt:323) ne sait pas dire un retrait : poser une étiquette propre, suivie par ↶ et ↷, sans changer le sens de `SceneMove` (`SceneMoveTest`)
- Acceptation : J’annule le retrait d’une brique vide : le morceau continue là où il en était.
- Test rouge : `Cherche18LiveSupprimeTest#undoingTheRemovalOfAnEmptyBrickKeepsTheSongGoing`

### C18-live-23 (détail) Ouvrir un autre morceau ne coupe pas les pads qui bouclent
- Écran : Live, puis « Morceaux ». Lot : C18-LIVE-2.
- Gestes : Lancer une boucle de pad, revenir au studio, « Morceaux » (sans passer par l’accueil, qui coupe déjà les pads), toucher un autre projet.
- On voit : La boucle de l’ancien morceau continue, sans rien à l’écran pour l’arrêter, jusqu’à ce que le nouveau envoie ses pads au moteur (durée non mesurée).
- Cause : RVM:12900 (`onCleared` arrête la lecture sans `toggleClip(-1)`, que ■ envoie, RVM:10680)
- Acceptation : J’ouvre un autre morceau : l’ancien se tait en entier, pads compris.
- Test rouge : `Cherche18LiveChangerTest#openingAnotherProjectSilencesThePads`

### C18-live-24 (gêne) La boucle propre à un pad (« Ce pad boucle sur ») se perd à la copie et reste dans une case vidée
- Écran : Live, case de batterie. Lot : C18-LIVE-2.
- Gestes : 1. Batterie dont un pad boucle sur 3 pas : la copier sur une case vide. 2. « Vider la case », puis y copier ou y jouer un rythme d’une mesure.
- On voit : 1. La copie ne joue plus que le premier coup du pad au lieu de le répéter. 2. Le pad boucle encore sur 3 pas : les coups posés plus loin ne s’entendent pas.
- Cause : PM/LiveCells.kt:243 (`withCopiedCell` copie `hits` sans `length`), 269 (`withClearedCell` garde `length`), 217 (`withRecordedCell` aussi) ; « Vider » la partie, lui, remet la longueur (PM/Scenes.kt:412-420 ; docs/REVIEW.md:856 : « une scène vide repart carrée »)
- Acceptation : Une case de batterie copiée joue comme l’originale ; une case vidée repart carrée : tout ce que j’y joue ensuite s’entend.
- Test rouge : `Cherche18LiveBoucleModelTest#aCopiedDrumCellSoundsLikeTheOneCopied`, `Cherche18LiveBoucleModelTest#aDrumCellCopiedOntoAnEmptiedOneSoundsLikeTheOneCopied`, `Cherche18LiveBoucleModelTest#whatIsPlayedInAnEmptiedDrumCellIsHeard`

### C18-live-25 (gêne) Une colonne coupée par un « Solo » du Mix s’affiche « Son »
- Écran : Live, briques. Lot : C18-LIVE-2.
- Gestes : Mettre une piste en solo dans le Mix, ouvrir les briques.
- On voit : Les autres colonnes sont muettes mais montrées au son ; une coupure « M » du Mix, elle, est bien montrée.
- Cause : A/rhythm/RhythmViewModel.kt:4758 (`liveCutElsewhere`) et 4768 (`soundBackFromMix` ne lève que les « M » : la réparation traite aussi le solo) ; le Mix fait juste : A/mixer/WhatPlays.kt:166-178
- Acceptation : Une colonne que le Mix fait taire se montre coupée, « Solo » compris.
- Test rouge : `Cherche18LiveGrilleTest#aColumnSilencedByASoloInMixIsShownMuted`

### C18-live-26 (grave) Une touche déjà jouée continue de jouer l’ancienne piste
- Écran : Live, « Notes ». Lot : C18-LIVE-3.
- Gestes : Jouer une touche, choisir une autre piste, rejouer la même touche.
- On voit : C’est encore l’ancien instrument qui sonne.
- Cause : A/live/LiveNotes.kt:98, A/synth/ScaleKeys.kt:165 (`pointerInput(note)` sans `rememberUpdatedState`)
- Acceptation : Dès que je change de piste, toutes les touches jouent la nouvelle.
- Test rouge : `Cherche18LiveEffetsTest#aKeyAlreadyPlayedFollowsTheTrackChosen`

### C18-live-27 (gêne) Avec « Verrou », un effet lâché trop tard reste collé
- Écran : Live, effets, puis Pad Live. Lot : C18-LIVE-3.
- Gestes : Verrou en marche, tenir un effet ; « Tout remettre » d’un autre doigt, ou quitter le Live, avant de lâcher.
- On voit : Un cadenas sur un effet éteint ; ou, dans Pad Live, « Bégaie » qui continue après le lâcher.
- Cause : A/live/LiveXy.kt:556-566 (`LatchButton` verrouille au lâcher sans regarder si l’effet sonne encore, même quand le bouton quitte l’écran) ; même faute dans A/live/LiveFx.kt:270-277 (filtre) et 409-412 (« Répéter ») ; A/rhythm/RhythmViewModel.kt:5211
- Acceptation : Un cadenas ne se montre que sur un effet qui sonne ; dans Pad Live, un effet s’arrête quand je lâche.
- Test rouge : `Cherche18LiveEffetsTest#anEffectResetUnderTheFingerDoesNotComeBackLocked`, `Cherche18LiveEffetsTest#aRollResetUnderTheFingerDoesNotComeBackLocked`, `Cherche18LiveEffetsTest#theFilterResetUnderTheFingerDoesNotComeBackLocked`, `Cherche18LiveEffetsTest#anEffectHeldOnLeavingDoesNotStickInPadLive`

### C18-live-28 (gêne) « Tes notes vont dans la case » alors qu’elles n’y vont pas
- Écran : Live, onglet « Notes ». Lot : C18-LIVE-3.
- Gestes : 1. Une case de synthé enregistre, toucher la puce d’une autre piste, jouer, arrêter. 2. Une case audio s’enregistre au micro, onglet « Notes ».
- On voit : 1. Le texte rouge reste, puis « Rien n’a été joué : la case reste vide. » 2. Le même texte, alors que seul le micro s’enregistre.
- Cause : A/live/LiveNotes.kt:65-68 (la piste de la case n’est choisie qu’une fois, les puces restent libres), 90 (le texte ne regarde que `rec != null`) ; A/rhythm/RhythmViewModel.kt:5682 ne garde que les notes de la piste de la case
- Acceptation : Quand l’écran dit que mes notes vont dans la case, elles y sont ; sinon il ne le dit pas.
- Test rouge : `Cherche18LivePisteTest#notesSaidToGoIntoTheCellAreInIt`, `Cherche18LivePisteTest#theKeysAreNotSaidToGoIntoAnAudioCell`

### C18-live-29 (gêne) En arabe, on touche une répétition et une autre joue
- Écran : Live, « Effets » › « Répéter », en arabe. Lot : C18-LIVE-3.
- Gestes : Langue arabe, Live, « Effets », « Répéter », garder le doigt sur 1/4 (en haut à droite).
- On voit : 1/16 s’allume et joue : les colonnes de gauche et de droite sont échangées.
- Cause : A/live/LiveFx.kt:383-385 (colonne comptée depuis la gauche de l’écran, alors que la rangée se retourne en arabe ; ailleurs, A/mixer/QuickFx.kt:355 force `Ltr`)
- Acceptation : En arabe aussi, la répétition que je touche est celle qui joue.
- Test rouge : `Cherche18LiveSensTest#rightToLeftTheRollTouchedPlays`

### C18-live-30 (détail) Un hachoir tenu pendant un changement de piste reste sur l’ancienne
- Écran : Live, effets. Lot : C18-LIVE-3.
- Gestes : Verrou en marche, tenir le hachoir d’une piste, choisir une autre piste d’un second doigt, lâcher, déverrouiller.
- On voit : L’ancienne piste reste hachée, sans bouton pour l’arrêter.
- Cause : A/live/LiveXy.kt:505, A/live/LiveFx.kt:714
- Acceptation : Déverrouiller libère toutes les pistes hachées.
- Test rouge : `Cherche18LiveEffetsTest#aTrackChopperHeldThroughATrackChangeIsFreedByTheUnlock`

### C18-live-31 (détail) « Clavier » et l’octave sont oubliés en changeant d’onglet
- Écran : Live, « Notes ». Lot : C18-LIVE-3.
- Gestes : Choisir « Clavier », aller sur un autre onglet, revenir.
- On voit : Le choix est revenu au départ.
- Cause : A/live/LiveNotes.kt:61, 69, 70 (`rememberSaveable` dans une branche de `when`)
- Acceptation : Je retrouve mon clavier comme je l’ai laissé.
- Test rouge : `Cherche18LiveEffetsTest#theKeyboardChosenStaysAfterAnotherTab`

### C18-live-32 (gêne) Le ● du contrôleur remplace la première perf au lieu de la suivre, et sa « Fin » n’arrête rien
- Écran : Pad Live, avec un contrôleur MIDI. Lot : C18-LIVE-3.
- Gestes : Pad Live, une perf déjà faite au ● de l’écran ; en refaire une avec le ● du contrôleur, puis le retoucher pour finir.
- On voit : Le morceau ne garde que la seconde perf (l’ancien reste en version et « Annuler » le rend) ; la lecture et les pads continuent après la fin. Au ● de l’écran, la seconde suit la première et tout s’arrête. (Si « à la suite » est déjà réglé par deux perfs à l’écran, seul le défaut de la fin reste.)
- Cause : A/midi/AutoKnobsVm.kt:330 (`vm.togglePerformance()` au lieu de `vm.padLive.record`, A/padlive/PadLiveController.kt:285-296 ; seulement si `padLive.shown`, la page Live garde le sien)
- Acceptation : Sur Pad Live, le ● du contrôleur fait la même chose que celui de l’écran, au début comme à la fin.
- Test rouge : `Cherche18LiveManetteTest#theControllersRecordKeepsTheFirstPerf`, `Cherche18LiveManetteTest#theControllersEndStopsEverything`

### C18-live-33 (gêne) Le ▶ du contrôleur part en silence et son ■ ne coupe pas les pads
- Écran : Pad Live, avec un contrôleur MIDI. Lot : C18-LIVE-3.
- Gestes : Projet « Live » de l’accueil : ▶ du contrôleur (ou clic du gros bouton). Puis, lecture arrêtée, un pad en boucle : ■ du contrôleur.
- On voit : ▶ : la lecture tourne sans aucun son, alors que celui de l’écran lance aussi la première rangée qui a une boucle. ■ : rien ne se passe, la boucle continue ; l’écran, lui, montre ■ et la coupe.
- Cause : A/midi/AutoKnobsVm.kt:324-329 (`launchRow(p.scene)` et `playing` seul, au lieu de `PadLiveController.play` et de la règle `playOrStop`, A/padlive/PadLiveScreen.kt:142)
- Acceptation : Sur Pad Live, ▶ et ■ du contrôleur font la même chose que le bouton de l’écran.
- Test rouge : `Cherche18LiveManetteTest#theControllersPlayLaunchesTheFirstLoopToo`, `Cherche18LiveManetteTest#theControllersStopStopsPadsPlayingAlone`

### C18-live-34 (détail) Le compte à rebours d’un effet revient tout seul au ▶ suivant
- Écran : Live, effets. Lot : C18-LIVE-3.
- Gestes : « Lancer dans la réverbe » (ou l’écho), ■ avant qu’il parte, puis ▶.
- On voit : Le compte à rebours réapparaît alors que rien n’attend.
- Cause : A/live/LiveXy.kt:449-476 (`StartWait.left` garde l’heure prévue quand l’horloge s’arrête), A/live/LiveFx.kt:469-484
- Acceptation : Après ■, aucun compte à rebours ne revient pour un effet que je n’ai pas retouché.
- Test rouge : `Cherche18LiveEcranTest#aCountdownEndedByStopDoesNotComeBack`

### C18-live-35 (détail) « Remettre » verrouille le filtre au lieu de le remettre
- Écran : Live, effets (lecture d’écran). Lot : C18-LIVE-3.
- Gestes : Verrou en marche, action « Remettre » de TalkBack sur le filtre.
- On voit : Le filtre se retrouve verrouillé.
- Cause : A/live/LiveXy.kt:378-380
- Acceptation : « Remettre » remet le filtre à zéro, sans rien verrouiller.
- Test rouge : `Cherche18LiveEffetsTest#putBackWithTheLockOnDoesNotLockTheFilter`

### C18-live-36 (détail) Avec les caractères du téléphone à 200 %, les noms des quatre curseurs de la 303 sont coupés
- Écran : Live, onglet « Acide », gros caractères. Lot : C18-LIVE-3.
- Gestes : Téléphone de 360 dp de large, taille des caractères à 200 % ; Live, onglet « Acide ».
- On voit : On lit « Envel », « Duré », « Acce », « Satur », sans points de suspension. À 100 et 130 %, tout est entier.
- Cause : A/live/LiveAcid.kt:222-225 (`BigSlider` : nom sur une ligne à côté du pourcentage, deux curseurs par ligne, l. 96-103)
- Acceptation : Je lis en entier le nom de chaque curseur de la 303, même avec les plus gros caractères du téléphone.
- Test rouge : `Cherche18LiveAcideMotsTest#theSlidersNamesAreWholeAt200`

### C18-live-37 (gêne) Retour quitte le Live au lieu de fermer le menu ou la copie
- Écran : Live, briques. Lot : C18-LIVE-7.
- Gestes : Ouvrir le menu d’une case (ou « Copier »), geste Retour.
- On voit : On sort du Live d’un coup.
- Cause : A/live/LiveScreen.kt:381, A/live/LiveCellMenu.kt:64
- Acceptation : Retour ferme d’abord ce qui est ouvert ; le Live reste là.
- Test rouge : `Cherche18LiveEcranTest#backClosesTheCellMenuFirst`, `Cherche18LiveEcranTest#backEndsTheCopyModeFirst`

### C18-live-38 (gêne) « Début : mesure N » est faux hors 4 temps
- Écran : Live, case de Remix. Lot : C18-LIVE-7.
- Gestes : Morceau en 3 temps, case qui joue un passage, rouvrir son menu.
- On voit : La mesure écrite n’est pas celle où le passage commence.
- Cause : A/live/LiveRemixCellMenu.kt:54, 57 (`/240.0` : toujours 4 temps ; PM/Remix.kt:286 fait juste)
- Acceptation : La mesure écrite est celle que j’ai choisie, en 3 temps aussi.
- Test rouge : `Cherche18LiveEcranTest#aPassageInThreeFourSaysTheBarItStartsAt`

### C18-live-39 (gêne) Choisir une autre piste du passage change sa longueur
- Écran : Live, case de Remix. Lot : C18-LIVE-7.
- Gestes : Case de Remix de 3 mesures (posée par « Découper la chanson » → Live), ouvrir son menu, choisir « Voix », valider.
- On voit : Le passage passe à 4 mesures.
- Cause : A/live/LiveRemixCellMenu.kt:81 (une longueur hors de 1, 2, 4, 8, 16 devient 4)
- Acceptation : Je change la piste du passage : sa longueur ne bouge pas.
- Test rouge : `Cherche18LiveEcranTest#anotherStemKeepsTheLengthOfThePassage`

### C18-live-40 (gêne) Faire défiler la grille depuis une case coupée rallume la piste
- Écran : Live, briques. Lot : C18-LIVE-7.
- Gestes : Piste Remix coupée dans le Mix ; glisser la grille en partant de sa case.
- On voit : La piste revient au son sans qu’on l’ait demandé.
- Cause : A/live/LiveScreen.kt:1304 (`heard` part dès l’appui, avant de savoir si le doigt glisse)
- Acceptation : Faire défiler ne change pas le son.
- Test rouge : `Cherche18LiveEcranTest#scrollingFromACutSongCellLeavesMixAlone`

### C18-live-41 (détail) « Copier une autre case » se ferme sur une case refusée
- Écran : Live, briques. Lot : C18-LIVE-7.
- Gestes : Mode copie, toucher une case d’un autre genre.
- On voit : Le refus s’affiche et le mode copie se ferme.
- Cause : A/live/LiveScreen.kt:429
- Acceptation : Si une case ne convient pas, je peux en choisir une autre aussitôt.
- Test rouge : `Cherche18LiveEcranTest#aRefusedCopyLetsYouChooseAnother`

### C18-live-42 (gêne) La brique garde le nom d’un passage de chanson remplacé
- Écran : Live, cases de Remix. Lot : C18-LIVE-7.
- Gestes : Brique vide et sans nom : y mettre le passage « Voix », puis « Batterie » à sa place ; puis « Toute la chanson ici ».
- On voit : La brique s’appelle toujours « Voix », même une fois redevenue vide.
- Cause : A/live/LiveRemixCells.kt:201-212 (`withBrickFor` ne nomme qu’une brique sans nom) et 225-230 (`withoutBrickFor` compare avec le nouveau nom), appelés l. 174 et 183
- Acceptation : La brique porte le nom du passage qu’elle joue, et plus aucun nom quand il s’en va ; le nom que j’ai écrit moi-même ne bouge pas.
- Test rouge : `Cherche18LiveCaseTest#anotherPassageRenamesTheBrick`, `Cherche18LiveCaseTest#noPassageNameStaysOnTheEmptyBrick`

### C18-live-43 (gêne) Téléphone couché, le menu d’une case vide est écrasé
- Écran : Live, menu d’une case vide. Lot : C18-LIVE-7.
- Gestes : Téléphone couché (360 dp de haut), toucher une case vide.
- On voit : « Annuler » n’a plus que 6 dp de haut.
- Cause : A/live/LiveCellMenu.kt:65-112 (`EmptyCellMenu` : colonne fixe, trop haute pour l’écran couché ; la resserrer ou la mettre sur deux colonnes)
- Acceptation : Téléphone couché, chaque choix du menu se voit en entier et se touche.
- Test rouge : `Cherche18LiveCaseTest#theEmptyCellMenuFitsLyingDown`

### C18-live-44 (détail) Tous les ■ de colonne disent « Arrêter la piste » sans dire laquelle
- Écran : Live, briques, avec TalkBack. Lot : C18-LIVE-7.
- Gestes : TalkBack, passer d’un ■ à l’autre.
- On voit : On entend la même phrase à chaque colonne.
- Cause : A/live/LiveScreen.kt:1663 (l’appel, l. 1245-1248, connaît pourtant `c.name`)
- Acceptation : Avec TalkBack, chaque ■ dit le nom de sa piste.
- Test rouge : `Cherche18LiveCaseTest#theStopsSayTheirTrack`

### C18-live-45 (détail) Le bouton d’une brique ne dit pas qu’elle joue ou attend
- Écran : Live, briques, avec TalkBack. Lot : C18-LIVE-7.
- Gestes : TalkBack, lancer une brique, revenir sur son bouton.
- On voit : On entend « A », comme avant ; les cases, elles, disent « joue » ou « en attente ».
- Cause : A/live/LiveScreen.kt:1451-1489 (`current` et `waiting` ne sont que dessinés)
- Acceptation : Avec TalkBack, la brique dit qu’elle joue ou qu’elle attend.
- Test rouge : `Cherche18LiveCaseTest#aBrickSaysItPlaysOrWaits`

### C18-live-46 (gêne) Un appui un peu long sur la case à copier ne fait rien
- Écran : Live, « Copier une autre case ». Lot : C18-LIVE-7.
- Gestes : Case vide › « Copier une autre case », puis garder le doigt un peu trop longtemps sur la case voulue.
- On voit : Rien n’est copié, aucun message ; il faut retoucher plus vite.
- Cause : A/live/LiveScreen.kt:439-440 et 1311-1314 (l’appui long est ignoré quand `copyTarget` attend) ; A/live/LivePress.kt:67-82 (une fois l’appui long passé, `onTap` n’est plus appelé)
- Acceptation : Pendant une copie, toucher une case pleine du même genre la copie, que l’appui soit court ou long.
- Test rouge : `Cherche18LiveCopieTest#aLongTouchCopiesToo`

### C18-live-47 (grave) Un « Coup » du même groupe est rejoué au lieu de couper
- Écran : Pad Live. Lot : C18-LIVE-4.
- Gestes : Deux pads du même groupe ; retoucher celui qui sonne.
- On voit : Il repart, alors que le texte de l’appli promet qu’il coupe.
- Cause : A/padlive/PadLiveController.kt:119-123 et 169 (`launchRow`, même faute) ; le texte promis : A/padlive/PadModes.kt:79
- Acceptation : Le groupe fait ce que son texte annonce.
- Test rouge : `Cherche18LivePriseTest#aHitOfTheSameGroupIsNotPlayedAgain`

### C18-live-48 (gêne) Un pad tenu au clavier reste bloqué si la page change
- Écran : Pad Live avec un clavier MIDI. Lot : C18-LIVE-4.
- Gestes : Tenir un pad « Tenir » au clavier MIDI, changer de page, lâcher.
- On voit : Le son continue tout seul.
- Cause : A/padlive/PadLiveController.kt:96
- Acceptation : Je lâche la touche : le son s’arrête, quelle que soit la page montrée.
- Test rouge : `Cherche18LivePadsTest#aMidiPadHeldThroughAPageChangeStopsWhenLetGo`

### C18-live-49 (gêne) Une page ouverte pendant qu’une autre se remplit reste vide
- Écran : Pad Live. Lot : C18-LIVE-4.
- Gestes : Ouvrir une page neuve, passer aussitôt à la suivante.
- On voit : La seconde page ne reçoit jamais ses sons.
- Cause : A/padlive/PadLiveController.kt:221
- Acceptation : Chaque page neuve se remplit, même si je vais vite.
- Test rouge : `Cherche18LivePadsTest#aPageOpenedWhileAnotherFillsGetsItsPackToo`

### C18-live-50 (gêne) Un pack qui échoue ne dit rien
- Écran : Pad Live. Lot : C18-LIVE-4.
- Gestes : Charger un pack dont la préparation échoue.
- On voit : Le chargement disparaît, les pads restent comme avant, aucun mot.
- Cause : A/padlive/PadLiveController.kt:255-258
- Acceptation : Si un pack ne se charge pas, l’appli me le dit.
- Test rouge : `Cherche18LivePadsTest#aPackThatFailsIsSaid`

### C18-live-51 (gêne) Dans un morceau très rapide ou très lent, les pads prêts à jouer ne sont pas au tempo
- Écran : Live › Pads, Pad Live. Lot : C18-LIVE-8.
- Gestes : Tempo du morceau à 240 (ou 45), pads vides, ouvrir les pads du Live : ils se remplissent tout seuls ; lancer une boucle avec la musique.
- On voit : La boucle est faite à 200 (ou 60) mais notée au tempo du morceau : 4 temps durent 1,2 s au lieu de 1 s (4 s au lieu de 5,3). Les coups tombent à côté du temps ; à chaque tour la fin est coupée (ou suivie d’un trou). Rien ne la recale ensuite.
- Cause : A/library/SoundLibraryViewModel.kt:698 (tempo borné à 60-200, alors qu’un morceau va de 40 à 300, PM/Project.kt:265-266) ; le tempo non borné est noté dans le pad (A/padlive/PadLiveController.kt:309, A/rhythm/RhythmViewModel.kt:2365-2413), donc le calage automatique ne voit aucun écart. Les packs de style, eux, sont justes
- Acceptation : Les pads prêts à jouer tournent avec mon morceau, à tous les tempos de l’appli.
- Test rouge : `Cherche18LivePageTest#theReadyLoopsLastTheirBeatsInAVeryFastSong`, `Cherche18LivePageTest#theReadyLoopsLastTheirBeatsInAVerySlowSong`

### C18-live-52 (détail) Vider un pad du défi pendant l’essai : le défi attend un son qui ne viendra plus
- Écran : Pad Live, défis. Lot : C18-LIVE-4.
- Gestes : « À moi ! », vider un pad que le défi demande.
- On voit : Le défi reste sur « à toi » ; il faut le fermer, changer de niveau, réécouter ou toucher un autre pad plein pour en sortir.
- Cause : A/padlive/PadLiveController.kt:115-118 (un pad vide sort avant `challenge.tapped`), A/padlive/Challenge.kt:185-187 (`refresh` n’agit pas pendant l’essai)
- Acceptation : Si je vide un pad du défi, l’appli refait le défi ou me dit quoi faire.
- Test rouge : `Cherche18LivePadsTest#aChallengePadEmptiedDoesNotLeaveAnEndlessTry`

### C18-live-53 (gêne) L’exemple d’un défi entre dans ma prise
- Écran : Pad Live, « Défi ». Lot : C18-LIVE-4.
- Gestes : « Enregistrer ce que je joue », lancer une boucle, ouvrir « Défi », « Écouter ».
- On voit : La musique s’arrête, la prise continue : elle contient un silence, puis l’exemple joué par l’appli.
- Cause : A/padlive/Challenge.kt:218-224 (`listen` coupe musique et pads sans `vm.padLive.played.endForCut()`, que « Tout couper » appelle, RVM:1074) ; `endForCut()` ne suffit pas : la prise finit à la barre suivante, attendre qu’elle soit finie (ni `Recording` ni `Ending`) avant de jouer l’exemple
- Acceptation : « Écouter » finit d’abord ma prise : l’exemple n’y est jamais.
- Test rouge : `Cherche18LiveChangerTest#aChallengesExampleIsNotRecordedInTheTake`

### C18-live-54 (gêne) Dans l’exemple d’un défi, un pad fait d’un fichier du téléphone reste muet
- Écran : Pad Live, « À moi ! », « Écouter ». Lot : C18-LIVE-4.
- Gestes : Mettre sur un pad un fichier son ordinaire du téléphone (44,1 kHz), le régler sur « Coup », ouvrir un défi qui se sert de ce pad, « Écouter ».
- On voit : Le pad s’allume sans bruit : on n’entend pas une partie du rythme à refaire. Si tous les pads du défi sont dans ce cas, « Écouter » passe tout de suite à « À toi », sans son ni message (lu). Touché du doigt, le même pad sonne bien.
- Cause : A/padlive/Challenge.kt:336 (`if (src.sampleRate != rate) continue` : tout son qui n’est pas à 48 kHz est sauté), puis 339 et 234-237 ; l’import garde la fréquence du fichier (`importLive`, A/rhythm/RhythmViewModel.kt vers 1098-1109)
- Acceptation : « Écouter » me fait entendre tous les pads du rythme, d’où que viennent leurs sons.
- Test rouge : `Cherche18LiveExempleTest#aSoundAt44kIsHeardInTheExample`

### C18-live-55 (gêne) Après « Gros pads », « Annuler » se trompe de sujet
- Écran : Pad Live. Lot : C18-LIVE-6.
- Gestes : Placer une perf, modifier un pad, « Gros pads », revenir, « Annuler ».
- On voit : L’appli demande s’il faut effacer la perf, au lieu d’annuler la modification du pad. Sans « Gros pads » c’est juste (test témoin vert).
- Cause : A/padlive/PadLiveScreen.kt:226, 298
- Acceptation : « Annuler » parle de ma dernière action, même après « Gros pads ».
- Test rouge : `Cherche18LivePadsEcranTest#undoAfterBigPadsNamesTheRightThing`

### C18-live-56 (gêne) « Annuler » nomme le pack ou la prise, mais reprend un effet changé depuis
- Écran : Pad Live. Lot : C18-LIVE-6.
- Gestes : 1. Charger un pack, « Plus » › « Effets », choisir un effet, « Fermer », toucher « Pads du pack … · Annuler » dans les 12 s. 2. Poser sa prise sur un pad (ou finir une perf : même code, lu, pas joué), changer un effet de même, « Plus » › « Annuler (défaire) », « Oui, annuler ».
- On voit : 1. Le pack reste, c’est l’effet qui part ; la ligne disparaît. 2. « Annuler ta prise ? » : l’effet part, la prise reste ; un second « Annuler » l’enlève alors sans rien demander.
- Cause : A/padlive/PadLivePages.kt:264 et 337 (`PackUndo.follow`, `TakeUndo.follow` ne regardent que pads, tempo et `canUndo` : une autre modification ne ferme pas l’offre), appelés par A/padlive/PadLiveScreen.kt:287, 300
- Acceptation : « Annuler » reprend ce qu’il nomme ; si j’ai changé autre chose depuis, il ne parle plus du pack ni de la prise.
- Test rouge : `Cherche18LiveAnnulerTest#undoingThePackAfterAnEffectDoesNotTakeTheEffect`, `Cherche18LiveAnnulerTest#undoingTheTakeAfterAnEffectDoesNotTakeTheEffect`

### C18-live-57 (gêne) « Filtre », « Roulement » et « Écho » ne répondent pas à TalkBack
- Écran : Pad Live (lecture d’écran). Lot : C18-LIVE-6.
- Gestes : TalkBack en marche, activer « Filtre », « Roulement » ou « Écho ».
- On voit : Rien ne se passe.
- Cause : A/padlive/PadLiveScreen.kt:905-910, 1026-1028 (le double toucher appuie et lâche dans le même appel, le même code sert à « Chute » et « Bégaie » : lu, pas joué)
- Acceptation : Avec TalkBack, « Filtre », « Roulement » et « Écho » s’allument et s’éteignent.
- Test rouge : `Cherche18LivePadsEcranTest#theFilterAndTheRollAnswerTalkBack`, `Cherche18LiveDeuxDoigtsTest#theEchoAnswersTalkBack`

### C18-live-58 (gêne) Essayer « Coup » sur une boucle change sa longueur
- Écran : Pad Live, réglage d’un pad. Lot : C18-LIVE-4.
- Gestes : Boucle de 8 temps : « Coup », puis « Boucle ».
- On voit : Elle revient à 4 temps.
- Cause : PM/PadLive.kt:165-166 (garder 4 pour un vrai « Coup » : PadLiveTest.kt:59)
- Acceptation : Je reviens à « Boucle » : ma boucle a sa longueur d’avant.
- Test rouge : `Cherche18LivePadsTest#aLoopTriedAsAHitKeepsItsLength`

### C18-live-59 (gêne) En arabe, le roulement joué est à l’opposé du doigt
- Écran : Pad Live, « Roulement », en arabe. Lot : C18-LIVE-6.
- Gestes : Langue arabe, Pad Live, tenir « Roulement », glisser sur 1/32 (tout à gauche).
- On voit : 1/4 s’allume et joue : les six cases sont inversées.
- Cause : A/padlive/HeldFx.kt:91, 103, 128 (place comptée depuis la gauche) contre la `Row` de `RollArea` (l. 232), qui se retourne en arabe ; corriger le roulement seul, le Filtre partage la ligne 91 et ne se retourne pas
- Acceptation : En arabe aussi, le roulement sous mon doigt est celui qui joue.
- Test rouge : `Cherche18LiveSensTest#rightToLeftTheHeldRollIsTheOneUnderTheFinger`

### C18-live-60 (détail) Un nom effacé lettre par lettre laisse sa première lettre
- Écran : Pad Live, nom d’un pad. Lot : C18-LIVE-4.
- Gestes : Effacer le nom d’un pad avec la touche « effacer ».
- On voit : Il reste « K » de « Kick », au lieu du nom complet que l’appli remet quand le champ est vide.
- Cause : A/padlive/PadLiveController.kt:197-201
- Acceptation : Si je laisse le nom vide, le pad garde son nom entier.
- Test rouge : `Cherche18LivePadsTest#aNameWipedLetterByLetterStays`

### C18-live-61 (gêne) Le ▶ d’une rangée lance ensemble deux pads « Un seul à la fois »
- Écran : Pad Live. Lot : C18-LIVE-4.
- Gestes : Mettre deux boucles d’une même rangée dans le même groupe, puis ▶ de la rangée (ou le gros ▶ si c’est la première).
- On voit : Les deux jouent en même temps, alors qu’au doigt l’une arrête l’autre.
- Cause : PM/PadLive.kt:132-137 (`rowLaunch` ignore `group`) et A/padlive/PadLiveController.kt:169. Piège : le moteur (`ClipLauncher::launchRow`) relance seul tous les pads de la ligne ; corriger `rowLaunch` ne suffit pas, lancer alors les pads choisis un par un. La règle du ■ de rangée (« toutes ses boucles jouent », PadLiveScreen.kt:1066) doit suivre
- Acceptation : Le ▶ d’une rangée ne lance qu’un pad par groupe, le premier, et son ■ s’affiche quand même.
- Test rouge : `Cherche18LiveRangeeModelTest#aRowStartsOnePadOfAGroup`

### C18-live-62 (gêne) ▶ touché pendant qu’un « Coup » résonne ne lance pas les boucles
- Écran : Pad Live. Lot : C18-LIVE-4.
- Gestes : Toucher un pad « Coup » au son long, puis ▶ pendant qu’il résonne.
- On voit : La lecture démarre, aucune boucle ne part ; sans ce coup, ▶ lance la rangée.
- Cause : A/padlive/PadLiveController.kt:133 (`play` veut `padsSoundingNow()` vide, qui compte aussi les coups, RVM:1034-1040 ; l’écran, lui, les ignore, A/padlive/PadLiveScreen.kt:137-139)
- Acceptation : ▶ lance mes boucles, même si un coup résonne encore.
- Test rouge : `Cherche18LiveTouchesTest#playUnderARingingHitLaunchesTheLoops`

### C18-live-63 (gêne) À 3 temps, un « Coup » passé en « Boucle » dure 4 temps
- Écran : Pad Live, morceau à 3 temps. Lot : C18-LIVE-4.
- Gestes : Morceau à 3/4, tenir un pad « Coup », choisir « Boucle ».
- On voit : La boucle dure une mesure et un temps : elle se décale des autres à chaque tour, tant qu’on ne choisit pas « 1 mesure ».
- Cause : PM/PadLive.kt:166, 171 (`LOOP_BEATS = 4`, dit « a bar ») ; A/padlive/PadLiveController.kt:206 (`setMode` ne passe pas la mesure du morceau) ; PadLiveTest.kt:59 fixe 4 temps : le garder pour le 4/4
- Acceptation : Un coup passé en boucle dure une mesure de mon morceau, à 3 temps aussi.
- Test rouge : `Cherche18LiveTouchesTest#aHitMadeALoopLastsABarInThreeFour`

### C18-live-64 (détail) Une boucle qui joue, passée en « Tenir », continue sans doigt
- Écran : Pad Live, réglages d’un pad. Lot : C18-LIVE-4.
- Gestes : Lancer une boucle, ouvrir ses réglages, choisir « Tenir ».
- On voit : Le pad se dit « Tenir » et boucle toujours, alors qu’aucun doigt n’est dessus.
- Cause : A/padlive/PadLiveController.kt:205 (n’arrête que les pads déjà en « Tenir »)
- Acceptation : Un pad « Tenir » ne sonne que sous mon doigt, même si je viens de le passer en « Tenir ».
- Test rouge : `Cherche18LiveTouchesTest#aPlayingLoopMadeHeldStops`

### C18-live-65 (détail) Un bout de chanson perd sa couleur sur Pad Live
- Écran : Pad Live. Lot : C18-LIVE-4.
- Gestes : Atelier : poser un bout sur un pad live (avec ou sans couleur choisie, il en reçoit une d’office), ouvrir Pad Live.
- On voit : Le pad prend une autre couleur ; sur « Gros pads », le même pad garde la sienne.
- Cause : A/padlive/Challenge.kt:106-111 (`padColors` ne passe que les noms à `livePageColors`, `LiveClip.color` est oublié ; contraire à « Un bout garde sa couleur partout », `PieceColorFollowsTest`). Corriger dans `padColors`, pas dans `livePageColors` (hors liste) ; `Tour5AppProof4Test#theChallengesDotsNameTheirPad` reste vert
- Acceptation : Un bout garde sa couleur sur Pad Live comme sur « Gros pads ».
- Test rouge : `Cherche18LiveCouleurTest#aPieceKeepsItsColourOnPadLive`

### C18-live-66 (détail) Toucher « Roulement » pendant qu’on tient « Filtre » dérègle le filtre
- Écran : Pad Live, « Effets live ». Lot : C18-LIVE-6.
- Gestes : Tenir « Filtre » et glisser vers le haut de son panneau ; d’un autre doigt, tapoter « Roulement » ; lâcher « Filtre » sans avoir rebougé.
- On voit : Le panneau du filtre s’en va alors que le doigt le tient (il revient si le doigt bouge). Doigt resté immobile, la résonance n’est jamais remise au repos : l’appli croit l’effet encore tenu et garde le voile sur les pads. Lu dans le moteur : inaudible tant que le filtre est au repos.
- Cause : A/padlive/HeldFx.kt:76-84 (lâcher un bouton remet à zéro l’état commun aux deux : suivre chaque bouton tenu à part, comparer `kind` ne suffit pas)
- Acceptation : Je tiens « Filtre » et je tapote « Roulement » : le filtre reste sous mon doigt, et tout revient quand je le lâche.
- Test rouge : `Cherche18LiveFiltreTest#theFiltersPanelStaysWhileItIsHeld`, `Cherche18LiveFiltreTest#theFilterComesBackAfterARollTappedMeanwhile`

### C18-live-67 (détail) « Montée » reste allumée après ■
- Écran : Pad Live, « Effets live ». Lot : C18-LIVE-6.
- Gestes : Lecture en route, « Montée », puis ■ avant la fin.
- On voit : Le souffle s’arrête, mais le bouton continue son compte jusqu’à 4 mesures (8 s à 120).
- Cause : A/padlive/PadLiveScreen.kt:911-930 (le compte ne suit que le temps, jamais l’arrêt ; éteindre au passage lecture → arrêt seulement, une Montée peut partir à l’arrêt)
- Acceptation : J’arrête la lecture : « Montée » s’éteint avec le son.
- Test rouge : `Cherche18LiveMonteeTest#theRiserGoesOutWhenThePlaybackStops`

### C18-live-68 (gêne) Un coup oublié dans le roulement : le défi en montre un autre et dit « Un peu trop lent. »
- Écran : Pad Live, « Défi » 5 et 6. Lot : C18-LIVE-6.
- Gestes : Défi « Le roulement » : jouer chaque coup sur le temps en oubliant le deuxième des quatre derniers, puis « J’ai fini ». Défi « Le boss » : oublier l’avant-dernier, puis « J’ai fini ».
- On voit : Le roulement montre le dernier coup comme raté, pas celui oublié, et dit « Un peu trop lent. » alors que tout était en mesure ; le boss aussi montre le mauvais coup et dit « Un peu trop lent. »
- Cause : PM/PadChallenge.kt:91-104 (`score` prend le premier toucher à un quart de temps près, bornes comprises : c’est l’écart exact entre deux coups du roulement, chaque toucher glisse sur le coup d’avant). Apparier l’ensemble dans l’ordre : le plus de coups d’abord, puis le moins d’écart total ; prendre pour chaque coup le toucher le plus proche ne suffit pas, et la borne reste comprise (`PadChallengeTest#aWrongPadOrAMissedHitCostsStarsAndRushingIsSaid`)
- Acceptation : Le défi me montre le coup que j’ai vraiment oublié, et ne dit pas « trop lent » si je joue sur le temps.
- Test rouge : `Cherche18LiveRoulementModelTest#aHitForgottenInTheRollIsTheOneShown`, `Cherche18LiveRoulementModelTest#aRollPlayedOnTimeIsNotSaidTooSlow`, `Cherche18LiveRoulementModelTest#aHitForgottenInTheBossIsTheOneShown`

### C18-live-69 (détail) Un rebond du doigt fait dire « Un peu trop vite. » à quelqu’un qui joue en mesure
- Écran : Pad Live, « Défi ». Lot : C18-LIVE-6.
- Gestes : Défi « Boum boum » à 120, toucher deux fois de suite par rebond, puis jouer les coups suivants sur le temps.
- On voit : Le défi s’arrête au quatrième toucher et dit « Un peu trop vite. ».
- Cause : PM/PadChallenge.kt:122-130 (compare le dernier toucher au dernier coup attendu dès que leur nombre est égal), A/padlive/Challenge.kt:283 ; l’arrêt au quatrième toucher est voulu, seule la remarque est fausse ; n’écarter qu’un toucher bien plus serré que le plus petit écart du rythme, `ChallengeControllerTest` l. 177-186 doit rester vert
- Acceptation : Le défi ne me dit « trop vite » que si je joue trop vite.
- Test rouge : `Cherche18LiveDefiModelTest#aBouncedTouchIsNotSaidTooFast`

### C18-live-70 (détail) La « Montée » paraît éteinte alors qu’elle souffle encore, dès qu’on replie et déplie les effets
- Écran : Pad Live, la rangée d’effets dépliée. Lot : C18-LIVE-6.
- Gestes : Lancer « Montée », replier les effets, les déplier avant qu’elle finisse.
- On voit : Le bouton n’est plus allumé et sa barre a disparu ; on l’entend toujours monter.
- Cause : A/padlive/PadLiveScreen.kt:912 et 915-916 (`riserFrom` et `riserLeft` sont dans un `remember` posé dans `if (more)`)
- Acceptation : Tant que la « Montée » souffle, son bouton reste allumé, même effets repliés puis dépliés.
- Test rouge : `Cherche18LiveRepliTest#theRiserStaysLitOnceFoldedAndUnfolded`

### C18-live-71 (détail) Garder le doigt sur tempo − ou + n’avance que d’un cran
- Écran : Pad Live, tempo − et +. Lot : C18-LIVE-6.
- Gestes : Pad Live : garder le doigt deux secondes sur « + » du tempo. Faire pareil dans le Live.
- On voit : Un seul cran dans Pad Live ; dans le Live, le tempo défile.
- Cause : A/padlive/PadLiveScreen.kt:567, 571, 688, 698 (`IconButton` simple ; le Live prend `RepeatingIconButton`, A/ui/TempoSheet.kt:377) ; même bouton simple pour les − et + des défis (A/padlive/Challenge.kt:673-677, C18-LIVE-4, à laisser)
- Acceptation : Garder le doigt sur − ou + fait défiler le tempo dans Pad Live comme dans le Live.
- Test rouge : `Cherche18LiveRepliTest#theTempoHeldInPadLiveGoesOn`

### C18-live-72 (gêne) « Tout couper » laisse souffler la « Montée » quand les pads jouent seuls
- Écran : Pad Live. Lot : C18-LIVE-5.
- Gestes : Sans lecture, un pad en boucle, « Montée », puis « Tout couper ».
- On voit : Les pads se taisent, le souffle monte jusqu’au bout (4 mesures, 8 s à 120 ; lu dans le moteur, pas écouté).
- Cause : A/rhythm/RhythmViewModel.kt:1061-1077 (`cutEverything` ne remet les effets à zéro que par l’arrêt de la lecture, l. 5277-5300)
- Acceptation : « Tout couper » coupe tout, la « Montée » aussi, même sans lecture.
- Test rouge : `Cherche18LiveRetourTest#cutEverythingAlsoCutsTheRiserWhenPadsPlayAlone`

### C18-live-73 (gêne) Les boucles des pages B à D ne suivent pas un changement de tempo
- Écran : Pad Live, pages B à D. Lot : C18-LIVE-5.
- Gestes : Page A sans boucle qui suit le tempo (ni piste audio qui le suit), une boucle sur la page B, la lancer, puis « + » ou « − » du tempo.
- On voit : La boucle garde la copie faite pour l’ancien tempo (plus lent : un trou à chaque tour ; plus vite : sa fin coupée ; lu dans le moteur, pas écouté) jusqu’à ■, ↶ ou la retouche d’un pad. La même sur la page A se recale.
- Cause : A/rhythm/RhythmViewModel.kt:11131 (`pushTempo` ne regarde que `live.clips`, la page A, au lieu de `live.all`)
- Acceptation : Je change le tempo : mes boucles suivent, quelle que soit leur page.
- Test rouge : `Cherche18LivePagesTest#aLoopOnPageBIsRefittedWhenTheTempoMoves`

### C18-live-74 (grave) « Dans une brique » perd la prise et dit qu’elle est rangée
- Écran : Pad Live, prise jouée. Lot : C18-LIVE-5.
- Gestes : Les huit pistes audio prises, jouer une prise, « Dans une brique ».
- On voit : L’appli dit « Ta prise est dans une brique du Live » ; elle n’est nulle part.
- Cause : A/padlive/PlayedTake.kt:243-246, A/rhythm/RhythmViewModel.kt:5914, 5936, 5944
- Acceptation : Si ma prise ne peut pas être rangée, l’appli me le dit et je l’ai encore.
- Test rouge : `Cherche18LivePadsTest#aTakeRefusedByTheBricksIsKept`

### C18-live-75 (grave) Téléphone plein : « Sur un pad » ferme l’appli et perd la prise
- Écran : Pad Live, prise jouée. Lot : C18-LIVE-5.
- Gestes : Mémoire du téléphone pleine, « Sur un pad ».
- On voit : Erreur non rattrapée, rien n’est dit, la prise est perdue.
- Cause : A/padlive/PlayedTake.kt:221-224
- Acceptation : Téléphone plein : l’appli me le dit, reste ouverte et garde ma prise.
- Test rouge : `Cherche18LivePadsTest#aFullPhoneDoesNotLoseTheTake`

### C18-live-76 (gêne) Une longue prise à 5 temps est coupée
- Écran : Pad Live, prise jouée. Lot : C18-LIVE-5.
- Gestes : Morceau à 5 temps, prise de 16 mesures, « Sur un pad ».
- On voit : Le pad boucle au bout de 64 temps au lieu de 80 : la fin manque.
- Cause : A/padlive/PlayedTake.kt:226 (`coerceIn(1, LivePads.MAX_BEATS)`)
- Acceptation : Le pad joue toute ma prise, ou l’appli me dit avant qu’elle est trop longue.
- Test rouge : `Cherche18LivePadsTest#aLongTakeInFiveKeepsAllItsBars`

### C18-live-77 (gêne) Changer le tempo pendant la prise fausse sa longueur
- Écran : Pad Live, prise jouée. Lot : C18-LIVE-5.
- Gestes : Jouer quatre mesures, toucher le tempo avant la fin.
- On voit : L’appli annonce 6 mesures au lieu de 4 : la boucle ne tombe plus juste.
- Cause : A/padlive/PlayedTake.kt:154 (`collect` lit le tempo à la fin ; bloquer le tempo ou finir la prise)
- Acceptation : Quatre mesures jouées font quatre mesures.
- Test rouge : `Cherche18LivePadsTest#aTempoChangedDuringTheTakeDoesNotMiscountIt`

### C18-live-78 (gêne) Une prise arrêtée par la minute pleine garde une mesure entamée
- Écran : Pad Live, « Enregistrer ce que je joue ». Lot : C18-LIVE-5.
- Gestes : Tempo 50, « Enregistrer ce que je joue », jouer sans rappuyer jusqu’à la fin de la minute, « Sur un pad ».
- On voit : « 13 mesures » dites, 12,7 de son : la boucle a 1,4 s de silence à la fin de chaque tour (elle reste calée). En 4 temps, seulement sous 64 BPM ; plus vite en 5 ou 7 temps.
- Cause : A/padlive/PlayedTake.kt:158 (`Math.round`, alors que le commentaire promet une coupe à la dernière barre ; arrondir vers le bas, avec une petite tolérance)
- Acceptation : Ma boucle tourne sans trou, même si la prise s’est arrêtée toute seule.
- Test rouge : `Cherche18LivePadsTest#aTakeEndedByTheFullMinuteKeepsWholeBarsOnly`

### C18-live-79 (gêne) Casque débranché ou « Arrêter » de la notification : la prise ne se termine pas
- Écran : Pad Live, prise jouée. Lot : C18-LIVE-5.
- Gestes : « Enregistrer ce que je joue », puis débrancher le casque ou « Arrêter » dans la notification.
- On voit : Le son s’arrête mais la prise continue et enregistre du silence, jusqu’à ce qu’on touche le bouton ou que la place manque. « Tout couper », lui, termine bien la prise.
- Cause : A/rhythm/RhythmViewModel.kt:10887-10897 (sans `padLive.played.endForCut()`, que `cutEverything` appelle l. 1074)
- Acceptation : Casque débranché : ma prise s’arrête et m’attend.
- Test rouge : `Cherche18LivePadsTest#headphonesOutDuringATakeEndsTheTake`

### C18-live-80 (gêne) ▶ pendant un appel joue par-dessus
- Écran : Lecture, partout. Lot : C18-LIVE-5.
- Gestes : Appel en cours, toucher ▶.
- On voit : Android refuse le son à l’appli, la musique part quand même.
- Cause : A/playback/PlaybackService.kt:114 (réponse de `requestAudioFocus` ignorée)
- Acceptation : Pendant un appel, la musique ne part pas par-dessus.
- Test rouge : `Cherche18LiveAppelTest#playDuringACallDoesNotPlayOverIt`

### C18-live-81 (gêne) Un pad dont le son est perdu manque sans un mot
- Écran : Pad Live, « Pistes séparées ». Lot : C18-LIVE-5.
- Gestes : Jouer deux pads, le fichier d’un des deux a disparu, « Pistes séparées ».
- On voit : « C’est prêt », avec un fichier de moins.
- Cause : A/padlive/PerfShare.kt:166-175 et PM/LivePads.kt:175-178 (`sampleFiles` oublie `padLive.take.clips`) : les deux
- Acceptation : L’appli me dit quel pad manque.
- Test rouge : `Cherche18LivePerfTest#aPadWithoutItsSoundIsNamed`

### C18-live-82 (détail) Téléphone plein : un chemin de fichier s’affiche
- Écran : Pad Live, « Pistes séparées ». Lot : C18-LIVE-5.
- Gestes : « Pistes séparées » quand les fichiers ne peuvent pas être écrits.
- On voit : Un chemin du téléphone et des mots anglais du système.
- Cause : A/padlive/PerfShare.kt:188-191 (passer par `forUser()`, A/report/ErrorText.kt:16-22)
- Acceptation : L’appli me dit en mots simples ce qui bloque.
- Test rouge : `Cherche18LivePerfTest#aFullPhoneIsSaidInWords`

### C18-live-83 (détail) Une nouvelle perf montre les fichiers de l’ancienne
- Écran : Pad Live, « Pistes séparées ». Lot : C18-LIVE-5.
- Gestes : « Pistes séparées », puis jouer une autre perf et rouvrir la feuille.
- On voit : « C’est prêt » avec les fichiers d’avant.
- Cause : A/padlive/PerfShare.kt:180, 210
- Acceptation : La feuille d’une nouvelle perf repart de zéro.
- Test rouge : `Cherche18LivePerfTest#aNewPerfDoesNotShowTheFilesOfTheOld`

### C18-live-84 (détail) Les pads d’une prise supprimée sont reproposés dès qu’un autre son prend le numéro de sa piste
- Écran : « Partager ma perf ». Lot : C18-LIVE-5.
- Gestes : Prise avec des pads, supprimer la piste « Pads live », poser un autre son sur une piste audio neuve, puis « Partager ma perf ».
- On voit : « Partager les pistes » se rallume et donne les pads de la prise supprimée, au volume de la nouvelle piste. De même en remplaçant le son de la piste « Pads live » (lu, pas joué).
- Cause : A/padlive/PerfShare.kt:90 (`takeOf` ne compare que le numéro de piste), PM/AudioTracks.kt:253 (le plus petit numéro libre resservi)
- Acceptation : J’ai supprimé les pads de ma prise : l’appli ne me les propose plus.
- Test rouge : `Cherche18LivePagesTest#aTakeWhoseTrackIsGoneIsNotSharedOnceAnotherSoundTakesItsNumber`

### C18-live-85 (détail) Deux prises rangées en briques portent le même nom
- Écran : Pad Live, prise jouée. Lot : C18-LIVE-5.
- Gestes : Ranger deux prises « Dans une brique ».
- On voit : Deux fois « Ma prise 1 ».
- Cause : A/padlive/PlayedTake.kt:203
- Acceptation : Chaque prise a son nom.
- Test rouge : `Cherche18LivePadsTest#twoTakesInBricksHaveTwoNames`

### C18-live-86 (détail) Un nom de pad en hindi perd ses voyelles dans le nom du fichier
- Écran : Pad Live, partage, « Pistes séparées ». Lot : C18-LIVE-5.
- Gestes : Nommer un pad « मेरी ताली », faire une perf, partager, « Pistes séparées ».
- On voit : Le fichier s’appelle « …-a1-म-र-त-ल ».
- Cause : A/padlive/PerfShare.kt:99 (la règle oublie `\p{M}`, que A/export/WavExporter.kt:37 garde)
- Acceptation : Le nom de mon pad garde ses voyelles dans le nom du fichier, en hindi aussi ; un nom long est raccourci, jamais entre une lettre et son signe.
- Test rouge : `Cherche18LiveSensTest#aHindiNameStaysWholeInTheFileName`

### C18-live-87 (gêne) Les « Coups » joués pendant l’attente de ● s’empilent sur le premier temps de la prise
- Écran : Live et Pad Live, ● pendant que la musique tourne. Lot : C18-LIVE-8.
- Gestes : La musique tourne. Toucher ●, puis un pad « Coup » deux ou trois fois pendant que la prise attend sa mesure. Jouer, « Fin », réécouter.
- On voit : Les coups entendus avant le début sonnent tous ensemble, fort, sur le premier temps de la prise.
- Cause : PM/LivePadTake.kt:61 (`maxOf(line, start)` ramène au début un coup d’avant), A/rhythm/RhythmViewModel.kt:5997-6000 (les taps sont notés dès que ● est armé)
- Acceptation : Un coup entendu avant le début de la prise n’est pas dans la prise.
- Test rouge : `Cherche18LiveCoupsTest#hitsPlayedBeforeTheTakeBeginsAreNotInIt`

### C18-live-88 (gêne) Un « Coup » long retapé se superpose à lui-même dans la prise
- Écran : Live et Pad Live, une prise. Lot : C18-LIVE-8.
- Gestes : Pendant une prise, taper un pad « Coup » dont le son dure plusieurs temps, puis le retaper avant sa fin. « Fin », réécouter.
- On voit : En jouant, le second coup repart du début et le premier s’éteint aussitôt ; dans la prise, les deux sonnent l’un sur l’autre, plus fort.
- Cause : A/audio/PadBounce.kt:60-62 (chaque coup est écrit en entier et ajouté), alors que le moteur éteint le passage d’avant en un très court fondu (engine/src/main/cpp/core/ClipLauncher.cpp:197-201) ; même faute dans A/padlive/PerfShare.kt:169 (« Pistes séparées », lu)
- Acceptation : Un coup retapé repart du début dans la prise, comme je l’ai entendu.
- Test rouge : `Cherche18LiveCoupsTest#aLongHitTappedAgainStartsOverInTheTake`

### C18-live-89 (gêne) Deux taps rapides sur un « Coup » l’écrivent deux fois au même endroit
- Écran : Live, prise avec pads. Lot : C18-LIVE-8.
- Gestes : Toucher deux fois un « Coup » avant son départ.
- On voit : En direct le second tap annule l’attente ; la prise en écrit deux superposés.
- Cause : PM/LivePadTake.kt:30 (`spans`)
- Acceptation : La prise joue le coup comme je l’ai entendu.
- Test rouge : `Cherche18LivePriseModelTest#aOneShotTappedTwiceBeforeItsBeatIsNotWrittenTwice`

### C18-live-90 (grave) Deux cases audio enregistrées à la suite : « Fin » n’arrête plus le micro de la seconde
- Écran : Live, case audio vide. Lot : C18-LIVE-8.
- Gestes : Case audio vide › « Jouer et enregistrer ici », chanter ; sans la finir, faire pareil sur une seconde case audio vide, chanter, puis « ■ Fin ».
- On voit : La première case est remplie. Pour la seconde, le bandeau s’en va, rien n’est posé et le micro reste ouvert jusqu’à sa limite (16 mesures + 8 s : 40 s à 120 en 4/4) ; la prise, dont le début chanté peut être coupé, tombe alors dans la case et se lance seule. « Annuler » et la sortie du Live perdent le micro de la même façon.
- Cause : A/rhythm/RhythmViewModel.kt:5784 (`cellMic = null` à la fin de la première prise efface le micro de la seconde, posé l. 5768 : ne l’effacer que si c’est encore le sien ; `cellMicDropped` est partagé aussi)
- Acceptation : Deux cases audio enregistrées à la suite ont chacune leur prise, et « ■ Fin » ferme le micro aussitôt.
- Test rouge : `Cherche18LiveSuiteTest#theSecondAudioCellRecordedInARowCanBeEnded`

### C18-live-91 (gêne) Une longue prise au micro se pose et boucle toute seule pendant qu’on chante, le bandeau disant toujours « enregistre »
- Écran : Live, case audio vide. Lot : C18-LIVE-8.
- Gestes : À 120, case audio vide › « Jouer et enregistrer ici », chanter une minute sans retoucher la case.
- On voit : Au bout de 40 s la case se remplit et tourne par-dessus le chanteur ; ce qu’on chante après n’est pas gardé et rien ne le dit.
- Cause : A/rhythm/RhythmViewModel.kt:5768 (`maxSeconds` = 16 mesures + 8 s) et 5784-5785 (prise posée sans finir l’état) ; contraire à DECISIONS:916 (« pas de durée maximale »)
- Acceptation : Une case audio enregistre jusqu’à ce qu’on la retouche, et garde alors les dernières mesures si c’est trop long pour une boucle.
- Test rouge : `Cherche18LiveSuiteTest#aLongMicTakeIsNotPlacedBeforeTheCellIsTouched`

### C18-live-92 (gêne) Une prise au micro rangée dans une autre colonne ne se lance pas
- Écran : Live, briques. Lot : C18-LIVE-8.
- Gestes : Une brique joue, enregistrer au micro dans une case audio dont la piste est déjà prise.
- On voit : Le son va sur une autre piste, l’appli lance l’ancienne : on n’entend pas sa prise.
- Cause : A/rhythm/RhythmViewModel.kt:5791-5811 (`placeMicTake`), PM/LiveCells.kt:286-296
- Acceptation : Ce que je viens d’enregistrer se met à jouer, où que l’appli l’ait rangé.
- Test rouge : `Cherche18LiveGrilleTest#aMicTakePlacedOnAnotherTrackIsHeard`

### C18-live-93 (gêne) Pendant qu’une case enregistre au micro, le téléphone n’est pas prévenu que le micro sert
- Écran : Live, une case audio qui enregistre. Lot : C18-LIVE-8.
- Gestes : Piste audio, case vide, « Jouer et enregistrer ici » ; éteindre l’écran ou passer à une autre appli en chantant.
- On voit : La notification reste celle de la lecture, et le service n’a pas le droit « micro » : Android peut couper le micro écran éteint (à confirmer sur un vrai téléphone, ce serait alors un grave). Une prise de voix, elle, le demande.
- Cause : A/rhythm/RhythmViewModel.kt:10870-10885 (`microphone = take != null` ne regarde que `_audioRecording`, jamais `_cellRecording`) ; A/playback/PlaybackService.kt:123, 150-151 suit ce drapeau, promesse l. 47
- Acceptation : Une case qui enregistre ma voix continue d’entendre écran éteint, comme une prise de voix.
- Test rouge : `Cherche18LiveMicroTest#thePhoneIsToldTheCellUsesTheMicrophone`

### C18-live-94 (gêne) Micro refusé pour une case audio : rien ne se passe, rien n’est dit
- Écran : Live, une case vide d’une piste audio. Lot : C18-LIVE-8.
- Gestes : Case vide d’une piste audio › « Jouer et enregistrer ici » › refuser le micro.
- On voit : Le menu se ferme, la case reste vide, aucun message. Partout ailleurs, l’appli explique comment autoriser le micro.
- Cause : A/ui/AppRoot.kt:4968-4971 (`LiveRoute` : la réponse « non » est ignorée ; les autres demandes de micro mettent `permissionHelp = MIC_REFUSED`, l. 1401, 1508, 4049)
- Acceptation : Si je refuse le micro, l’appli me dit pourquoi rien ne s’enregistre et comment l’autoriser.
- Test rouge : `Cherche18LiveMicroTest#refusedThePageSaysSo`

### C18-live-95 (grave) Une prise de 5 mesures mise dans une brique n’en joue que 4
- Écran : Pad Live, « Enregistrer ce que je joue » › « Dans une brique ». Lot : C18-LIVE-8.
- Gestes : Pad Live : « Enregistrer ce que je joue », jouer 5 mesures (ou 3), finir, « Dans une brique », lancer la brique.
- On voit : Prise de 5 mesures : la cinquième n’est jamais jouée. Prise de 3 mesures : une mesure de silence à chaque tour. Seules les prises de 1, 2, 4, 8 ou 16 mesures tournent juste ; de 9 à 11, la brique s’arrête à 8. « Sur un pad », lui, garde la bonne longueur.
- Cause : A/padlive/PlayedTake.kt:243 (`placeInBrick` ne transmet pas le nombre de mesures de la prise, que `placeOnPad` utilise l. 218-226) ; A/rhythm/RhythmViewModel.kt:5921-5925 (`placeInCell` devine alors par `loopBars`, PM/LiveCells.kt:69-75, qui ne connaît que 1, 2, 4, 8…, règle faite pour les sons de la bibliothèque, DECISIONS:952) ; la piste audio ne propose ensuite que 1, 2, 4, 8 ou 16 mesures (AudioTracksScreen.kt:174) : impossible de rattraper à la main
- Acceptation : Ma prise mise dans une brique tourne en entier, sans rien couper ni ajouter, qu’elle dure 3, 5 ou 8 mesures.
- Test rouge : `Cherche18LiveBriqueTest#aTakeOfFiveBarsIsHeardWhole`, `Cherche18LiveBriqueTest#aTakeOfThreeBarsLoopsWithoutAHole`

### C18-live-96 (détail) Enregistrer une case pendant qu’un son se prépare : la musique part, rien ne s’enregistre
- Écran : Live, briques. Lot : C18-LIVE-8.
- Gestes : Un son est en préparation, toucher ● d’une case audio.
- On voit : La lecture démarre, aucun enregistrement, aucun message.
- Cause : A/rhythm/RhythmViewModel.kt:5736-5743 (`recordCell`)
- Acceptation : Si l’appli ne peut pas enregistrer tout de suite, elle me le dit.
- Test rouge : `Cherche18LiveGrilleTest#recordingAnAudioCellWhileASoundIsPreparedIsSaid`

### C18-live-97 (gêne) « Annuler » un ancien réglage enlève les pads prêts à jouer
- Écran : Live › Pads, un projet dont les pads n’ont jamais servi (Pad Live : seulement le projet « Live » de l’accueil). Lot : C18-LIVE-8.
- Gestes : Projet neuf : changer le tempo (ou poser un coup), ouvrir Live › Pads, attendre que les pads se remplissent, puis « Annuler ».
- On voit : Le tempo revient et tous les pads prêts à jouer disparaissent avec lui ; l’appli dit seulement « Annulé : le tempo ».
- Cause : A/rhythm/RhythmViewModel.kt:2383-2392 (`fillLiveStarter` passe par `editQuietly`, qui ne change que l’état présent ; un pack posé tout seul passe par `editEverywhere`, A/padlive/PadLiveController.kt:249)
- Acceptation : « Annuler » défait mon dernier réglage, jamais les pads qui se sont remplis tout seuls.
- Test rouge : `Cherche18LivePretsTest#undoingAnOlderChangeKeepsTheReadyPads`

### C18-live-98 (gêne) Charger un pack pendant qu’un « Coup » résonne fait partir tout seul le son qui le remplace
- Écran : Pad Live, choisir un pack. Lot : C18-LIVE-4.
- Gestes : Choisir un pack et, pendant sa préparation, taper un « Coup » long (une sirène) qui sonne encore quand le pack arrive.
- On voit : Le pad est retapé par l’appli : le son du nouveau pack part sans qu’on l’ait touché, et si c’est une boucle, elle tourne jusqu’à ce qu’on l’arrête.
- Cause : A/padlive/PadLiveController.kt:242-244 (les pads qui sonnent sont « basculés » pour les arrêter ; pour un « Coup », basculer, c’est le rejouer : engine/src/main/cpp/core/ClipLauncher.cpp:119-155). Retirer la bascule ne suffit pas : un « Coup » qui sonne et devient une boucle repartirait au tour suivant (lu, A/rhythm/RhythmViewModel.kt:883-897) ; il faut vraiment arrêter le pad
- Acceptation : Quand je charge un pack, aucun pad ne part tout seul.
- Test rouge : `Cherche18LivePretsTest#aPackLoadedWhileACoupRingsDoesNotStartItsSound`

### C18-live-99 (gêne) Un pad de batterie posé sur un pad live perd ses réglages
- Écran : Live › Pads, un pad vide, « Ou le son d’un pad de batterie ». Lot : C18-LIVE-8.
- Gestes : Pad de batterie réglé plus grave, à l’envers et moins fort ; Live › Pads, pad vide, toucher ce pad dans la liste.
- On voit : Le pad live joue le son d’origine : à l’endroit, à sa hauteur, à plein volume. Il est aussi rangé en boucle (lu).
- Cause : A/rhythm/RhythmViewModel.kt:1112-1118 (`liveFromDrumPad` ne garde que le fichier et le nom) ; début, fin, attaque et relâche du pad (PM/Project.kt:536-558) se perdent aussi (lu)
- Acceptation : Le pad live joue le même son que le pad de batterie choisi : même hauteur, même sens, même volume.
- Test rouge : `Cherche18LiveEnleveTest#aDrumPadPutOnALivePadKeepsItsSettings`

### C18-live-100 (gêne) Supprimer la dernière partie, vide, pendant qu’elle joue laisse la lecture muette
- Écran : La barre du haut (menu de la partie) et Structure, les briques, « Supprimer » une partie vide. Lot : C18-LIVE-2.
- Gestes : Sans morceau, pendant la lecture : menu de la partie en haut, « Nouvelle partie vide » ; quand elle joue, même menu, « Supprimer ».
- On voit : L’écran montre la partie d’avant, mais on ne l’entend pas et ce qu’on y change n’arrive pas au son. La toucher de nouveau n’y fait rien : il faut lancer une autre partie, ou faire ■ puis ▶.
- Cause : A/rhythm/RhythmViewModel.kt:3731-3757 (la partie entendue garde le numéro de celle qui n’existe plus, `followSceneMove` l. 3803) ; `followPlaybackAfterHistory` (vers 11307) saute un numéro hors liste ; PM/Scenes.kt:367 montre pourtant celle d’avant
- Acceptation : Quand je supprime la partie vide qui joue, la partie montrée ensuite est celle que j’entends et que je modifie.
- Test rouge : `Cherche18LiveEnleveTest#theLastBrickTakenOutWhilePlayingLeavesTheNextOneHeard`

### C18-live-101 (gêne) « Vider » ne vide pas une partie dont on a choisi les accords
- Écran : Structure, les briques, « Vider ». Lot : C18-LIVE-2.
- Gestes : Choisir la suite d’accords d’une partie, puis « Vider » cette partie.
- On voit : Les accords restent : la partie compte encore comme pleine, le bouton reste « Vider » au lieu de devenir « Supprimer », et « Nouvelle » ne la reprend pas.
- Cause : PM/Scenes.kt:413 (`clearCurrentScene` oublie `chords`), alors que `Scene.isEmpty` (l. 41-43) les compte. Réparer dans « Vider », jamais dans `isEmpty` (`Review3539ModelTest#aSceneWithOnlyChordsIsNotEmpty`)
- Acceptation : Après « Vider », la partie est vraiment vide et je peux la supprimer.
- Test rouge : `Cherche18LiveVideModelTest#emptyingABrickWithChordsEmptiesIt`

### C18-live-102 (gêne) Une copie atterrit dans une partie vide que le morceau utilise pour une seule piste
- Écran : Structure puis « Dupliquer » ou « Nouvelle partie ». Lot : C18-LIVE-2.
- Gestes : Structure : dans une case du morceau, faire jouer à la batterie une partie vide (elle s’y repose). Puis dupliquer une partie.
- On voit : La copie remplit cette partie vide : la batterie, qui devait se taire à cet endroit du morceau, joue la copie.
- Cause : PM/Scenes.kt:436 (`firstEmptyScene` regarde `song[].scene`, pas `song[].play`, que `scenesInUse` l. 383 compte)
- Acceptation : Une copie ne se pose jamais dans une partie que le morceau joue, même sur une seule piste.
- Test rouge : `Cherche18LiveVideModelTest#aBrickOneTrackOfTheSongPlaysIsNotFree`

### C18-live-103 (gêne) ▶/■ de « Gros pads » est écrasé sur un petit écran
- Écran : Pad Live, « Gros pads », petit téléphone. Lot : C18-LIVE-6.
- Gestes : Téléphone de 320 dp de large (petit modèle, ou « Taille d’affichage » agrandie), Pad Live › « Gros pads ».
- On voit : ▶/■ ne fait plus que 32 dp de large ; il en fait 52 sur un téléphone courant.
- Cause : A/padlive/PartyMode.kt:165-190 (la sortie et les quatre pages ont une largeur fixe, ▶/■, dernier de la rangée, prend ce qui reste)
- Acceptation : Sur « Gros pads », ▶/■ reste un gros bouton, même sur un petit téléphone.
- Test rouge : `Cherche18LiveGrosPadsTest#theBigPadsPlayIsWholeOnASmallPhone`

### C18-live-104 (détail) La vitesse choisie pour « Roulement » se perd après un tour dans « Gros pads »
- Écran : Pad Live, « Roulement ». Lot : C18-LIVE-6.
- Gestes : Tenir « Roulement », glisser vers le haut puis à gauche jusqu’à 1/4, lâcher ; « Plus » › « Gros pads », ✕, tenir « Roulement ».
- On voit : Il roule à 1/16 ; sans passer par « Gros pads », il garde 1/4.
- Cause : A/padlive/PadLiveScreen.kt:225-230 et vers 250 (`remember { HeldFx() }` vient après le `return` de « Gros pads », alors que `HeldFx` promet « the last one chosen stays for the next press »)
- Acceptation : La vitesse de « Roulement » que j’ai choisie reste, même après « Gros pads ».
- Test rouge : `Cherche18LiveGrosPadsTest#theRollChosenStaysAfterTheBigPads`

### C18-live-105 (détail) Pendant la prise, le bouton rouge dit « touche pour … »
- Écran : Pad Live, « Enregistrer ce que je joue », pendant la prise. Lot : C18-LIVE-6.
- Gestes : Téléphone de 360 dp, taille de texte normale : lancer la prise.
- On voit : « 4 mesures · touche pour … » : le mot « finir » manque, dès la première mesure. Avant la prise, le même bouton se lit en entier.
- Cause : A/padlive/PlayedTakeSheet.kt:42-73 (deux lignes, jamais sous 10 sp : la phrase de la prise est plus longue que la place)
- Acceptation : Pendant la prise, le bouton me dit en entier comment la finir.
- Test rouge : `Cherche18LiveMotsTest#theTakeButtonSaysHowToEnd`, `Cherche18LiveMotsTest#theTakeButtonSaysHowToEndAtOneBar`

### C18-live-106 (détail) L’étiquette « boucle » des pads se lit « bou… »
- Écran : Pad Live, les pads. Lot : C18-LIVE-6.
- Gestes : Téléphone de 360 dp, taille de texte normale : ouvrir Pad Live avec les pads prêts à jouer.
- On voit : « bou… » sur chaque pad en boucle ; « coup » est entier, et « boucle » aussi sur un téléphone de 411 dp.
- Cause : A/padlive/PadLiveScreen.kt:823-830 (le coin du bouton de réglages est retiré de la largeur alors que le commentaire l. 821 dit « over the pad’s width ») ; `CaptureMatrixTest.kt:179-180` accepte tout texte coupé de Pad Live, donc ne le voit pas
- Acceptation : Je lis « boucle » en entier sur mes pads, sur un téléphone courant.
- Test rouge : `Cherche18LiveMotsTest#aLoopPadSaysBoucle`

### C18-live-107 (détail) « Il faut des pads « coup »… » perd la fin du conseil
- Écran : Pad Live, « Défi », aucun pad « Coup », textes à 130 %. Lot : C18-LIVE-8.
- Gestes : Téléphone de 360 dp, textes à 130 % ; passer tous les pads « Coup » de toutes les pages en « Boucle » ; « Défi ».
- On voit : « …choisis un pack ou une au… » : « autre page » manque. À taille normale, tout se lit.
- Cause : A/padlive/Challenge.kt:456-468 (deux lignes au plus, puis « … ») ; « ou une autre page » n’aide d’ailleurs pas : cet état veut qu’aucune page n’ait de « Coup » (l. 154-165 ; témoin vert : `aChallengeWithoutShotsSaysSo`, classe `Cherche18LiveQuitterTest`)
- Acceptation : Je lis en entier ce qu’il faut faire pour jouer un défi, même avec de gros caractères.
- Test rouge : `Cherche18LiveMotsTest#aPageWithoutHitsSaysWhatToDoAt130`

### C18-live-108 (détail) « À revoir : coup … » est écrit trop pâle
- Écran : Pad Live, « Défi », essai raté. Lot : C18-LIVE-8.
- Gestes : Défi, oublier un coup, lire le résultat.
- On voit : Petit texte rouge à 3,4 pour 1 sur la carte grise ; il en faut 4,5.
- Cause : A/padlive/Challenge.kt:470-478 (`Neon.Red` ; DECISIONS:320 a fait `Neon.RedText` pour le petit texte)
- Acceptation : Je lis nettement quel coup est à revoir.
- Test rouge : `Cherche18LiveMotsTest#theHitToSeeAgainIsReadable`

### C18-live-109 (détail) Les numéros des touches sont trop pâles
- Écran : Live, onglet « Notes », « Gamme » (les mêmes touches servent dans l’écran Synthé). Lot : C18-LIVE-3.
- Gestes : Live, onglet « Notes », regarder les chiffres 1 à 8 sous les noms.
- On voit : 3 pour 1 ; il en faut 4,5 pour un si petit texte. Les noms au-dessus se lisent bien.
- Cause : A/synth/ScaleKeys.kt:182 (encre à 60 %)
- Acceptation : Je lis nettement le numéro de chaque touche.
- Test rouge : `Cherche18LiveMotsTest#theKeysNumbersAreReadable`

### C18-live-110 (grave) Changer la mesure du morceau change la vitesse et la hauteur des passages de Remix
- Écran : Live, une case de Remix, puis la mesure du morceau. Lot : C18-LIVE-7.
- Gestes : Mettre un passage de chanson de 2 mesures dans une case de Remix, passer le morceau de 4 à 3 temps, relancer la brique.
- On voit : Le passage joue 1,33 fois trop vite, donc plus aigu : une voix devient une voix de dessin animé. De 3 à 4 temps, c’est l’inverse, trop lent et trop grave.
- Cause : A/live/LiveRemixCells.kt:64 (`loopSteps(p.stepsPerBar)` suit la nouvelle mesure alors que le son, lui, a été coupé à l’ancienne) ; PM/Remix.kt:252 ; le moteur étire alors le son sur la boucle (engine/src/main/cpp/core/StemPlayer.cpp:665-690)
- Acceptation : Je change la mesure du morceau : la chanson mise dans une case garde sa vitesse et sa hauteur.
- Test rouge : `Cherche18LiveRemixTest#aPassageKeepsItsSpeedWhenTheBarChanges`

### C18-live-111 (gêne) « Remettre » ne fait rien sur le pavé « Espace » d’une piste
- Écran : Live, onglet « Effets », une piste, avec TalkBack. Lot : C18-LIVE-3.
- Gestes : TalkBack ; Live, « Effets », choisir une piste, monter « Espace », puis l’action « Remettre ».
- On voit : L’action est annoncée, rien ne change : la réverbe et l’écho restent. Le pavé voisin, lui, se remet bien. « Wobble » a le même code (lu, pas joué).
- Cause : A/live/LiveFx.kt 678 et 696 (`hold = {}` et pas de `doubleTap`) ; A/live/LiveXy.kt:378-380 (sans `onDouble`, « Remettre » appelle seulement `onHold(false)`)
- Acceptation : « Remettre » remet le pavé que je viens d’entendre nommer, sur tous les pavés.
- Test rouge : `Cherche18LivePavesTest#putBackWorksOnTheSpacePadOfATrack`

### C18-live-112 (gêne) Changer de piste d’un autre doigt envoie le geste en cours sur l’autre piste
- Écran : Live, onglet « Effets », pavés d’une piste. Lot : C18-LIVE-3.
- Gestes : Garder un doigt sur un pavé de la première piste, toucher de l’autre main la deuxième piste, continuer à glisser.
- On voit : C’est la deuxième piste qui change, à la place où se trouve le doigt ; la première reste où elle était.
- Cause : A/live/LiveXy.kt:359 et 395 (`rememberUpdatedState` et `pointerInput(Unit)`) ; A/live/LiveFx.kt:115 (`TrackFx` appelé sans `key`) ; le test change de piste par l’action de la puce, pas par un vrai second doigt
- Acceptation : Un geste commencé sur une piste ne touche que cette piste, jusqu’à ce que je lève le doigt.
- Test rouge : `Cherche18LivePavesTest#theDragStaysOnItsTrack`

### C18-live-113 (détail) Le texte envoie vers une colonne « Acide » qui n’existe pas
- Écran : Live, panneau « Acid 303 », 303 arrêtée. Lot : C18-LIVE-3.
- Gestes : Arrêter la 303, ouvrir l’onglet « Acid 303 ».
- On voit : On lit « Basse arrêtée : relance-la depuis la colonne Acide. » ; la colonne, et l’onglet, s’appellent « Acid 303 ».
- Cause : A/live/LiveAcid.kt:88-94 ; le nom de la colonne : A/live/LiveScreen.kt:166
- Acceptation : Le texte nomme la colonne comme elle est écrite sur la grille.
- Test rouge : `Cherche18LivePavesTest#theStoppedBassNamesItsColumn`

### C18-live-114 (détail) Le bouton de lancement d’une rangée encore vide a l’air d’un vrai bouton et ne fait rien
- Écran : Live, la grille, une rangée sans brique. Lot : C18-LIVE-9.
- Gestes : Morceau d’une ou deux briques, en lecture : toucher la lettre d’une rangée du bas, encore vide.
- On voit : Rien ne se lance, rien n’est dit ; la lettre n’est pas grisée.
- Cause : A/rhythm/RhythmViewModel.kt:4675 (`launchRow` sort sans un mot si la brique n’existe pas) ; A/live/LiveScreen.kt:1123 et 1217 (`liveRowsShown` montre ces rangées avec le même bouton)
- Acceptation : Je touche la lettre d’une rangée sans brique : on me dit qu’elle est vide.
- Test rouge : `Cherche18LivePavesTest#anEmptyRowTouchedIsSaid`

### C18-live-115 (détail) Le fond qui ferme le menu d’une case pleine ne le dit pas
- Écran : Live, menu d’une case pleine, avec TalkBack. Lot : C18-LIVE-7.
- Gestes : TalkBack ; appui long sur une case pleine, aller sur le fond du menu.
- On voit : Le menu d’une case vide annonce « Fermer » ; celui d’une case pleine n’annonce rien.
- Cause : A/live/LiveCellMenu.kt:116-119 (`live_full_cell_scrim` sans libellé, au contraire de `EmptyCellMenu`)
- Acceptation : Avec TalkBack, le fond du menu dit « Fermer », case vide ou pleine.
- Test rouge : `Cherche18LivePavesTest#theFullCellMenusScrimIsSaid`

### C18-live-116 (détail) « Toute la chanson ici » touché pendant une coupe est défait tout seul
- Écran : Live, menu d’une case de Remix. Lot : C18-LIVE-7.
- Gestes : Case de Remix déjà remplie : choisir un autre passage, « Mettre dans la case » (le menu se ferme), puis, pendant la coupe, appui long sur la même case et « Toute la chanson ici ».
- On voit : La case se vide, puis le passage qu’on vient d’abandonner s’y pose quand même.
- Cause : A/live/LiveRemixCells.kt:182-187 (`clear` n’arrête pas la coupe en cours) ; A/live/LiveRemixCellMenu.kt:147 (le bouton reste actif, au contraire de « Mettre dans la case »)
- Acceptation : Ce que je choisis en dernier reste : la case joue toute la chanson.
- Test rouge : `Cherche18LiveRemixTest#theWholeSongAskedDuringACutStays`

### C18-live-117 (gêne) Dans un morceau en 3 temps, les boucles des packs sont faites en 4 temps
- Écran : Pad Live, packs de pads, morceau en 3 temps. Lot : C18-LIVE-9.
- Gestes : Morceau en 3 temps, Pad Live, « Changer », choisir un pack de style, lancer des boucles avec le morceau.
- On voit : Toutes les boucles du pack durent 16 temps, soit 5 mesures et un tiers : à chaque tour elles repartent un temps plus loin que la mesure du morceau (entre elles, elles restent ensemble).
- Cause : A/padlive/PadLiveController.kt:303-335 (`make` reçoit `beatsPerBar` et ne s’en sert pas) ; PM/PadLive.kt:271-276 (`packSong` bâtit toujours un style en 4 temps)
- Acceptation : Dans un morceau en 3 temps, les boucles d’un pack durent des mesures entières de ce morceau.
- Test rouge : `Cherche18LivePackTest#aPacksLoopsLastWholeBarsInThreeBeats`

### C18-live-118 (gêne) Pendant qu’un Drop attend, « Bruit qui monte » montre son décompte et ne joue jamais
- Écran : Live, « Effets » › « Montée ». Lot : C18-LIVE-9.
- Gestes : Musique en route ; Live, « Effets », « Montée », « Drop », puis « ↗ Bruit qui monte » avant la mesure.
- On voit : Le bouton se vide comme d’habitude jusqu’à la mesure, puis rien : aucun son, aucun mot. « Bruit qui descend » a le même code (lu) ; les deux « Lancer » ne sont refusés que juste avant la mesure du Drop.
- Cause : A/rhythm/RhythmViewModel.kt:4935 et 5107 (`cutByDrop` : le bruit part sur la mesure suivante, celle du Drop, donc toujours refusé ; refus voulu, mais muet) ; A/live/LiveFx.kt:469-486 (`TapButton` arme son décompte sans savoir si le geste est pris)
- Acceptation : Si le bruit ne peut pas partir à cause du Drop, le bouton ne fait pas semblant : pas de décompte, et on me le dit.
- Test rouge : `Cherche18LiveBruitTest#theNoiseTouchedWhileADropWaitsIsPlayedOrSaid`

### C18-live-119 (gêne) Quitter Pad Live laisse « Enregistrer ce que je joue » tourner sans rien à l’écran
- Écran : Pad Live, « Enregistrer ce que je joue », ←. Lot : C18-LIVE-9.
- Gestes : « Enregistrer ce que je joue », jouer, puis ← sans toucher « Fin ».
- On voit : On arrive à l’accueil, la musique s’arrête, mais la prise continue jusqu’à sa limite (16 mesures ou une minute) et rien ne le montre : elle se remplit de silence, ou de ce qu’on joue ailleurs.
- Cause : A/ui/AppRoot.kt:4590-4596 (`close`) ; A/rhythm/RhythmViewModel.kt:6271 (`leaveLiveEndingTake` ne connaît que la prise ●, alors que sa propre note dit qu’une prise ne continue jamais « unseen behind another page »)
- Acceptation : Quand je quitte Pad Live, la prise s’arrête et je la retrouve, comme avec ●.
- Test rouge : `Cherche18LiveQuitterTest#leavingPadLiveEndsTheTakeOfWhatIsPlayed`

### C18-live-120 (détail) À la deuxième perf, le mot de l’annulation donne la durée du morceau entier
- Écran : Pad Live, après ● REC. Lot : C18-LIVE-9.
- Gestes : Pad Live : une perf de 6 secondes, puis une autre de 2 secondes, ↶.
- On voit : On lit « Annuler efface ta perf (0:08) du morceau. » alors que ↶ ne retire que les 2 dernières secondes : on croit perdre tout.
- Cause : A/padlive/PadLivePages.kt:318, A/padlive/PadLiveRoute.kt:121 et A/padlive/PerfShare.kt:324 (`perfSeconds` : tout le morceau) ; A/padlive/PadLiveController.kt:283-293 (la perf s’ajoute à la suite)
- Acceptation : La durée annoncée est celle de la perf que « Annuler » va effacer.
- Test rouge : `Cherche18LiveDureeTest#theSecondPerfIsSaidWithItsOwnLength`

### C18-live-121 (détail) Les pistes séparées oublient la place gauche-droite de « Pads live »
- Écran : Pad Live, « Partager », « Pistes séparées ». Lot : C18-LIVE-9.
- Gestes : Mettre la tranche « Pads live » à gauche dans Mix, partager la perf en pistes séparées.
- On voit : Le volume de la tranche est gardé, sa place non : les fichiers sont au centre.
- Cause : A/padlive/PerfShare.kt:161-170 (`gain` seulement, jamais `pan`)
- Acceptation : Mes pistes séparées sont placées à gauche ou à droite comme je les entends.
- Test rouge : `Cherche18LiveDureeTest#theStemsKeepTheSideOfTheStrip`

### C18-live-122 (détail) Un pack raté propose quand même « Annuler » si on a touché un pad en attendant
- Écran : Pad Live, « Changer » les pads. Lot : C18-LIVE-9.
- Gestes : Choisir un pack qui échoue, et changer un pad à la main pendant qu’il se prépare.
- On voit : Le bandeau parle des pads du pack et propose « Annuler », qui effacerait le pad changé à la main.
- Cause : A/padlive/PadLivePages.kt:252-268 (`PackUndo.follow` : des pads différents après l’attente suffisent, quel que soit celui qui les a changés) ; le test joue `PackUndo` seul, pas l’écran entier
- Acceptation : « Annuler » après un pack n’apparaît que si le pack a vraiment posé ses pads.
- Test rouge : `Cherche18LivePackTest#aFailedPackIsNotOfferedBack`

### C18-live-123 (grave) Une note tenue pendant qu’on lance une autre brique est écrite dans la mauvaise brique
- Écran : Live, onglet « Notes », prise ●. Lot : C18-LIVE-10.
- Gestes : ● allumé, la brique A joue ; appuyer sur une touche, lancer la brique B sans lâcher, lâcher une fois B partie.
- On voit : La note, jouée sur A, manque dans A et apparaît dans B, à un endroit où personne n’a joué.
- Cause : A/rhythm/RhythmViewModel.kt:5959-5968 (`writeLiveNote` cherche la brique et son départ au moment où la touche se lève, pas quand elle s’enfonce ; `floorMod` replie alors un temps négatif)
- Acceptation : Une note va dans la brique qui jouait quand j’ai appuyé.
- Test rouge : `Cherche18LiveNoteTenueTest#aKeyHeldOverALaunchStaysInItsBrick`

### C18-live-124 (grave) Une case changée pendant qu’elle attend son tour part avec son ancien contenu
- Écran : Live, la grille. Lot : C18-LIVE-10.
- Gestes : La musique tourne ; toucher une case de batterie (ou le ▶ de sa rangée), et la vider avant qu’elle parte. Ou : toucher ▶ d’une rangée dont la case de batterie est vide, puis y copier une autre case avant le départ.
- On voit : La case est vide à l’écran, mais son ancien rythme part quand même et continue. Remplie, c’est encore l’ancien contenu qui part.
- Cause : A/rhythm/RhythmViewModel.kt:5948-5951 (`cellChanged` renvoie la case seulement si elle joue déjà ; la copie préparée par `armSlots`, l. 5345, n’est pas refaite) ; l. 5430-5445 (`onLaunched` ne renvoie la case que si sa brique est celle montrée)
- Acceptation : Ce que je change dans une case qui attend est ce qui part : vidée, elle se tait ; remplie, elle joue son nouveau contenu.
- Test rouge : `Cherche18LiveNoteTenueTest#aCellFilledWhileItWaitsPlaysWhatItShows`, `Cherche18LiveNoteTenueTest#aCellEmptiedWhileItWaitsIsSilent`, `Cherche18LiveNoteTenueTest#aCellEmptiedWhileItsRowWaitsIsSilent`

### C18-live-125 (grave) Une boucle déjà lancée quand la prise commence est enregistrée depuis son début
- Écran : Live et Pad Live, prise ●. Lot : C18-LIVE-10.
- Gestes : Lancer une boucle de plusieurs mesures ; la prise ● commence alors que la boucle est en son milieu ; réécouter.
- On voit : Dans la prise, la boucle repart de zéro : tout son contenu est décalé par rapport à ce qu’on a entendu.
- Cause : PM/LivePadTake.kt (`spans` : les pads déjà allumés démarrent à `start`) ; A/rhythm/RhythmViewModel.kt:5643 (`performancePadsAtStart` ne garde que les numéros des pads) ; A/audio/PadBounce.kt (lit toujours depuis le début). Le commentaire du code l’annonce (« they count from its start ») : simplification écrite, que l’utilisateur entend
- Acceptation : Ma prise garde les boucles déjà lancées là où je les entendais.
- Test rouge : `Cherche18LiveForceTest#aLoopInItsMiddleWhenTheTakeStartsKeepsItsPlace`

### C18-live-126 (gêne) Deux doigts qui alternent vite sur le même pad perdent des coups
- Écran : Pad Live et « Gros pads ». Lot : C18-LIVE-10.
- Gestes : Lecture arrêtée, un pad « Coup », deux doigts en roulement : le second se pose avant que le premier se lève.
- On voit : Trois touchers, un seul coup entendu.
- Cause : A/padlive/PadLiveScreen.kt:755-782 (`awaitFirstDown` puis `waitForUpOrCancellation` : un second doigt n’est vu que quand tous sont levés) ; même forme dans A/padlive/PartyMode.kt vers 258-272 (lu, pas joué)
- Acceptation : Lecture arrêtée et aucun autre pad allumé, chaque doigt posé sur un pad « Coup » donne un coup (pendant la lecture, l’attente du temps suivant reste le choix écrit).
- Test rouge : `Cherche18LiveDeuxDoigtsTest#twoFingersRollingLoseNoHit`

### C18-live-127 (gêne) « Sans graves », « Sans médiums » et « Sans aigus » sont écrasés
- Écran : Live, « Effets », page « Tenu ». Lot : C18-LIVE-10.
- Gestes : Ouvrir Live › « Effets » › « Tenu » sur un téléphone de 360 de large, puis couché.
- On voit : Les trois boutons font 30 dp de haut sur un téléphone de 780 dp, 14 couché, 2 (un trait) sur un petit de 640. La page ne défile pas.
- Cause : A/live/LiveFx.kt:114-117 (`HoldsPage` et `RollsPage` hors de `Scrolled`, alors que les autres pages y sont) et 333-360 ; hauteur du panneau : A/live/LiveScreen.kt:500-508 (ne pas y toucher)
- Acceptation : Sur tous les téléphones, debout ou couché, les trois boutons sont entiers, au besoin en faisant défiler.
- Test rouge : `Cherche18LiveTenuTest#theCutsAreWholeOnAUsualPhone`, `Cherche18LiveTenuTest#theCutsAreWholeOnASmallPhone`, `Cherche18LiveTenuTest#theCutsAreWholeLyingDown`

### C18-live-128 (gêne) Le premier pas du filtre change aussi la résonance
- Écran : Live, « Effets », filtre DJ, avec TalkBack. Lot : C18-LIVE-10.
- Gestes : TalkBack ; filtre DJ au repos ; une action qui monte ou baisse le filtre.
- On voit : La résonance passe de 30 % à 50 % sans qu’on l’ait demandé ; de même, le premier « ↑ Résonance » saute à 60 %.
- Cause : A/live/LiveXy.kt:368 (`nudge` : sans doigt, part du milieu du pavé, 0,5 et 0,5 ; la résonance au repos vaut 0,3 ; le pavé sert à d’autres effets, chacun a son repos)
- Acceptation : Monter ou baisser le filtre ne touche que le filtre.
- Test rouge : `Cherche18LiveTenuTest#theFirstStepOfTheFilterLeavesTheResonance`

### C18-live-129 (gêne) Après ■, le filtre est annoncé fermé alors qu’il est ouvert
- Écran : Live, « Effets », filtre DJ, avec TalkBack. Lot : C18-LIVE-10.
- Gestes : Régler le filtre DJ avec TalkBack, ■, revenir sur le pavé.
- On voit : TalkBack dit « Filtre DJ : 40 % » ; le filtre, lui, est revenu au repos.
- Cause : A/live/LiveFx.kt:252 (lit `state.djAt`) ; A/rhythm/RhythmViewModel.kt:5159 et 5277 (`liveBackToRest`, `endLiveGestures` : la remise au repos par ■ ne remet pas `djAt` ; seuls un doigt levé et « Remettre » le font)
- Acceptation : Après ■, TalkBack annonce le filtre tel qu’il est.
- Test rouge : `Cherche18LiveTenuTest#afterStopTheFilterIsSaidOpen`

### C18-live-130 (détail) Le chrono de la prise recule quand on monte le tempo
- Écran : Live, prise ●. Lot : C18-LIVE-10.
- Gestes : ● allumé depuis une minute à 80, passer le tempo à 120.
- On voit : Le chrono passe de 1:00 à 0:40.
- Cause : A/rhythm/RhythmViewModel.kt:6190 (`tickPerformance` recalcule tout le temps écoulé avec le tempo du moment). Voisin de C18-live-77, qui parle de la longueur du son gardé
- Acceptation : Le chrono de la prise ne recule jamais.
- Test rouge : `Cherche18LiveNoteTenueTest#theClockOfTheTakeDoesNotGoBackWithTheTempo`

### C18-live-131 (gêne) Une boucle lancée doucement avant la prise y revient à pleine force
- Écran : Pad Live, prise ●, avec un contrôleur. Lot : C18-LIVE-10.
- Gestes : Lecture ; frapper doucement un pad du contrôleur (boucle à 30 % de force) ; ● ; « Fin » ; réécouter.
- On voit : La boucle, douce quand on jouait, est écrite à pleine force dans la prise. La même frappe pendant la prise garde sa force.
- Cause : A/rhythm/RhythmViewModel.kt:5643 (`performancePadsAtStart` ne garde que les numéros des pads) et 1000-1006 (la force d’un pad frappé hors d’une prise n’est notée nulle part) ; PM/LivePadTake.kt (`spans` : sans force connue, 1). Mêmes lignes que C18-live-125
- Acceptation : Une boucle déjà lancée garde dans ma prise la force avec laquelle je l’ai frappée.
- Test rouge : `Cherche18LiveForceTest#aLoopStruckSoftlyBeforeTheTakeKeepsItsStrength`

### C18-live-132 (gêne) Faire défiler la grille avec deux doigts sur la même colonne (ou sur deux ▶ de rangée) lance une case ou une rangée
- Écran : Live, la grille, pendant la lecture. Lot : C18-LIVE-10.
- Gestes : Lecture ; deux doigts sur deux cases (ou deux ▶ de rangée) d’une même colonne, faire défiler, lever.
- On voit : La case (ou la rangée) du premier doigt reste en attente et part à la prochaine ligne de « Lancer à » (1 mesure d’office), alors qu’on n’a fait que défiler. À un doigt, rien ne part.
- Cause : A/rhythm/RhythmViewModel.kt:4698-4729 (`beforePress` garde un seul « avant » par colonne : l’avant du second doigt est « la case du premier attend », et c’est ce que `retractLive` remet) ; A/live/LivePress.kt:140-150 (`retract` : le premier doigt n’est plus jamais repris). REV-130 (L21) ne traite que le doigt qui glisse seul pendant que l’autre reste
- Acceptation : Quand tous les doigts posés sur la grille ont glissé, ce qui attend est ce qui attendait avant eux ; ce qui est déjà parti reste.
- Test rouge : `Cherche18LiveDefileTest#onThePageTwoFingersScrollingLaunchNothing`, `Cherche18LiveDefileTest#twoFingersTheFirstSlidingFirstLaunchesNothing`, `Cherche18LiveDefileTest#twoFingersTheLastSlidingFirstLaunchesNothing`, `Cherche18LiveDefileTest#twoFingersOnTwoRowsLaunchNothing`, `Cherche18LiveDefileTest#twoFingersOnTwoRowsTheLastFirstLaunchNothing`

### C18-live-133 (gêne) Changer le son d’un pad efface ses réglages
- Écran : Pad Live, appui long sur un pad, « Changer le son ». Lot : C18-LIVE-9.
- Gestes : Régler un pad : volume à 40 %, « Un seul à la fois » groupe 2 ; « Changer le son », choisir un autre son.
- On voit : Le pad revient à pleine force et sort de son groupe : il ne coupe plus les autres, sans un mot. Hauteur, sens, attaque et fin se perdent aussi, et « Tenir » (lu). « Annuler » rend l’ancien son avec ses réglages.
- Cause : A/rhythm/RhythmViewModel.kt:8769-8774 (`sampleJob` pose un `LiveClip` tout neuf au lieu de partir de celui du pad)
- Acceptation : Quand je change le son d’un pad, son volume et son groupe restent (les autres réglages du pad aussi) ; sa longueur et son tempo sont ceux du nouveau son.
- Test rouge : `Cherche18LiveSonTest#aNewSoundKeepsThePadsVolume`, `Cherche18LiveSonTest#aNewSoundKeepsThePadsPitchDirectionAndFades`, `Cherche18LiveSonTest#aNewSoundKeepsThePadsGroup`

### C18-live-134 (détail) Un son posé pendant la préparation d’un pack disparaît quand le pack arrive
- Écran : Pad Live, pendant qu’un pack se prépare. Lot : C18-LIVE-9.
- Gestes : Choisir un pack ; pendant « Préparation du pack… », poser son propre son sur un pad de la même page (pad vide, ou « Changer le son » d’un pad plein) ; attendre le pack.
- On voit : Le son posé est effacé sans un mot quand le pack arrive ; « Annuler » le ramène, mais enlève tout le pack. Posé une fois le pack arrivé, il reste.
- Cause : A/padlive/PadLiveController.kt:245-250 (`put`), PM/PadLive.kt:204-208 (`placed`), A/rhythm/RhythmViewModel.kt:2434 (`placeOnLivePad` ne regarde pas si un pack arrive). Voisin de T17-29 (REP-T17-PADLIVE), qui ne ferme que le pad vide
- Acceptation : Un son que je pose pendant la préparation d’un pack y est encore après, ou l’appli me dit d’attendre.
- Test rouge : `Cherche18LiveSonTest#aSoundPutWhileThePackIsPreparedStays`

## Soupçons (sans preuve jouée, non comptés)
- Changer la mesure du morceau pendant une prise ● déplacerait ce qui est déjà joué (`takeParts`, PM/Performance.kt:224, compte tout avec la mesure de la fin ; `setBeatsPerBar`, RVM, n’a pas de garde). Mais aucun chemin de l’écran n’y mène : quitter Live termine d’abord la prise. Réfuté à la relecture comme geste d’utilisateur.
- Pad « Coup » touché pendant que son premier coup résonne encore : il attend le temps suivant au lieu de partir tout de suite. Mesuré dans le moteur, mais DECISIONS:1439 l’écrit (« aucun autre pad allumé ») : choix, à réécouter au doigt.
- « Ta première boucle tourne » resterait affiché une fois la boucle arrêtée (lu, pas joué).
- « Hauteur » d’un pad en boucle changerait aussi sa durée (docs/lots/B.md:37 ; lu, pas joué).
- Live › « Notes » : le clavier demande 150 dp et en reçoit 96 sur un petit téléphone, 108 couché, 124 sur un 780 dp. Mesuré, mais les touches restent jouables : pas compté.
- Un pad « Coup » passé en « Boucle » pendant qu’il résonne (ou qui reçoit une boucle de la bibliothèque) se mettrait à tourner sans être touché (`setMode`, A/padlive/PadLiveController.kt:205, n’arrête que les pads « Tenir »).
- La lumière « Fête » ne suit que les pads de la page montrée (A/padlive/PartyMode.kt:156).
- Une piste qui porte le même nom que la « Montée » serait prise pour un « Coup » dans une prise (`LivePadPlan.isOneShot`).
- Case de Remix : choisir un passage pendant une autre découpe, ou sans chanson séparée, ne fait rien et ne dit rien (A/live/LiveRemixCells.kt:113-116).
- Brique déplacée, ou ↶, pendant « Copier une autre case » : la case visée est retenue par son numéro, la copie peut tomber dans la brique voisine (A/live/LiveScreen.kt:408).
- Toucher une case vide pendant « Copier une autre case » ferme la copie sans un mot (A/live/LiveScreen.kt:427-430).
- « Basse arrêtée : relance-la… » s’afficherait aussi quand la brique n’a pas de 303 (A/live/LiveAcid.kt:70, 88-94).
- Le menu des packs ne montre ni ne dit lequel est chargé (`PackPicker`, A/padlive/PadLivePages.kt).
- L’offre « Pads du pack … · Annuler » se perdrait si l’écran est refait (taille des caractères, thème sombre ou langue changés ; tourner le téléphone ne refait pas l’écran).
- « Sur un pad » (prise jouée) ne revérifie pas que le pad est resté vide après l’écriture du fichier : un son posé pendant ce court moment serait écrasé (A/padlive/PlayedTake.kt:210-236 ; ↶ le rend).
- « Ramener » une version d’avant une prise laisse la piste « Pads live » de cette prise jouer par-dessus. Joué rouge (`Cherche18LiveCoupeeTest#theVersionBeforeATakeComesBackWithoutItsPads`), mais non compté : PM/SongVersions.kt:5-11 dit que les pistes restent celles du projet. À trancher avec C18-live-09 ; ne pas supprimer la piste, elle doit voyager avec sa version.
- « Ramener » une version pendant qu’une case du Live enregistre : la garde (A/rhythm/RhythmViewModel.kt:6292) ne regarde pas cet enregistrement.
- L’appli fermée pendant l’enregistrement d’une case : rien n’en est gardé (`onCleared`, A/rhythm/RhythmViewModel.kt:12852-12904).
- Le ▶ d’une rangée lance aussi un pad « Tenir », sans doigt dessus : il boucle jusqu’à ce qu’on le touche et le lâche. À trancher : l’aide dit « tant que ton doigt reste » (« Sirène » des packs Techno, Trap, Drum & bass est en « Tenir »), mais `PadLiveMidiTest#aRowGoesToTheEngineAsOneCommandOnTheBar` attend l’inverse (PM/PadLive.kt:132-137).
- Changer le tempo pendant qu’une case audio s’enregistre au micro pourrait fausser sa longueur (`placeMicTake`, A/rhythm/RhythmViewModel.kt:5791-5811), comme pour les prises de « Rejouer sur un pad ».
- Drop laisse « Hachoir de voie » allumé (peut-être voulu, DECISIONS:288 ; contre : A/live/LiveFx.kt:743-746 et DECISIONS:276).
- Un effet tenu dont le bouton disparaît sous le doigt pourrait rester ouvert (HeldFx.kt:77-83).
- Une demande d’arrêt de la notification envoyée quand personne n’écoute est perdue (`PlaybackService.stops`, SharedFlow sans rejeu).
- `EnginePackMaker` ramène en silence les temps demandés dans ses limites.
- La question « Annuler la prise ? » de la bannière de prise ne survivrait pas à un changement de taille des caractères, de thème ou de langue (`confirmUndo`, A/live/LiveScreen.kt:811).
- Page « Fond » : « Autoriser » peut ne rien faire la première fois si les notifications ont déjà été refusées.
- La note de ▶ du Pad Live ne dit pas tout ce que lance la ligne (A/padlive/PadLiveScreen.kt:242-247).
- `placeInBrick` rend faux sans message quand un échantillon est en cours (A/rhythm/RhythmViewModel.kt:5913).
- « Pistes séparées » échouées ou annulées : les copies déjà rangées dans Musique y restent.
- Téléphone couché très bas : la colonne du Live ne défile pas, la dernière entrée peut être coupée (A/live/LiveScreen.kt:610-635).
- Taille des caractères, thème sombre ou langue changés pendant le réglage d’un pad ou l’enregistrement d’une case : le panneau du Live reviendrait de force sur « Pads » (A/live/LiveScreen.kt:365) ou sur « Notes » (l. 419-422).
- TalkBack, double toucher sur un pad « Tenir » (« Sirène ») : appui et lâcher partent dans le même appel (A/padlive/PadLiveA11y.kt:29-31, A/padlive/PadLiveScreen.kt:786-788) ; selon le moteur, le pad boucle jusqu’au double toucher suivant, ou ne s’entend pas.
- Curseurs de l’Acide avec TalkBack : `setAcid` est appelé sans prise en main (LiveAcid.kt).
- Tablette : l’aide dit « Effets » alors que la 303 est affichée (`onTab`).
- Défi prêt, puis page changée ou pack chargé : le défi garde ses anciens pads (`refresh`, A/padlive/Challenge.kt:185-187) ; près de C18-live-52.
- Ouvrir un autre projet pendant la coupe d’un passage de chanson : le passage pourrait tomber dans le nouveau (`place`, A/live/LiveRemixCells.kt:161-174, ne revérifie pas la chanson).
- ↶ après avoir enlevé une brique vide pendant qu’une autre attend son tour : le numéro de celle qui attend n’est pas décalé (même cause que C18-live-22).
- Défi : le temps zéro est le premier toucher ; premier coup oublié ou toucher de trop avant, et tout le reste est compté faux (PM/PadChallenge.kt:84 ; peut-être voulu).
- « Partager » un morceau sans perf : « Ta perf : m:ss » donne la longueur du morceau entier (`perfSeconds`, A/padlive/PerfShare.kt:265, 324). Après deux ● de suite, la durée compte les deux perfs, mais « pads joués » et « Pistes séparées » la dernière seulement (`takeOf`, PerfShare.kt:90).
- Changer de projet ou fermer l’appli juste après « Fin » : si « Écriture des pads live… » n’est pas fini, la prise reste mais sans ses pads, sans un mot (A/rhythm/RhythmViewModel.kt:6007-6050, tâche annulée avec l’écran). Vu en ralentissant exprès l’écriture ; sans cela elle a pris ici moins d’un dixième de seconde pour 3 minutes de prise : trop court pour l’affirmer à l’usage.
- « Gros pads » ouvert pendant un défi ou une prise : ni coup suivant, ni message, ni fiche de prise.
- « Tout couper » pendant une prise : l’état « fin de prise » pourrait rester (A/padlive/PlayedTake.kt:99-116).
- Une boucle passée en « Coup » ne suit plus le tempo (peut-être voulu).
- Si tous les sons prêts à jouer échouent un par un, l’appli les note « déjà proposés » : les pads restent vides, sans message (PM/LiveStarter.kt, `applied`).
- Un pack touché pendant qu’un autre, demandé aussi, se prépare est ignoré sans un mot (début de `loadPack`, A/padlive/PadLiveController.kt ; peut-être voulu).
- Case de Remix : une brique déplacée pendant la découpe reçoit le passage au mauvais numéro (A/live/LiveRemixCells.kt).
- Passer une prise en « À la suite » pendant qu’elle tourne ne recompte pas les parties restantes (`setTakeAppend`, A/rhythm/RhythmViewModel.kt:5539 et 5629).

## Vu ailleurs
- Paquets `session` et `remix` : un son envoyé sur un pad live au-delà de la taille montrée agrandit d’abord la grille par une modification à part (A/rhythm/RhythmViewModel.kt:2349 et 7344) : il faudrait deux ↶, et la grille resterait agrandie si le son échoue (lu, pas joué).
- Paquet `session` : changer la mesure pendant que le morceau joue ne refait pas la partie déjà préparée (`setBeatsPerBar`, A/rhythm/RhythmViewModel.kt:3845, sans `stageSongPart`) (lu, pas joué).
- Paquet `audio` : casque débranché pendant une préécoute de la bibliothèque ou du Remix : rien n’arrêterait le son sur le haut-parleur (A/audio/PcmPlayer.kt) (lu, pas joué).
- Paquet `ui` : essayer 5, 6 ou 7 temps puis revenir à 4 temps raccourcit les boucles les plus longues (`withBeatsPerBar`, PM/Scenes.kt:529-575, coupe à la longueur maximale sans se souvenir du nombre de mesures) (lu, pas joué).
- Paquet `acid` : la puce de longueur de la 303 compte toujours des mesures de 4 temps (A/rhythm/RhythmViewModel.kt:10377, A/acid/AcidScreen.kt:247) (lu, pas joué).
- Paquet `session` : « Garder dans ma bibliothèque » d’un pad live garde le fichier brut, sans « À l’envers », la hauteur ni les fondus réglés dans Pad Live (`keepLivePadInLibrary`, A/rhythm/RhythmViewModel.kt:3156-3160) ; pour un pad de batterie, l’envers et la coupe sont gardés (l. 3118-3130) (lu, pas joué).
- Paquet `ui` : sur Live › Pads (carte et plein écran) et par un contrôleur MIDI, « Tenir » et « Un seul à la fois » ne comptent pas (A/ui/AppRoot.kt:3159, 3194, 3389 appellent `toggleLive` sans passer par Pad Live ; A/midi/AutoKnobsVm.kt vers 358) ; docs/lots/B.md:42 va dans ce sens, aucun texte ne dit ce que Live › Pads doit faire (lu, pas joué).
- Import MIDI : les boucles propres aux pads du projet de départ sont gardées, des coups importés peuvent rester muets (PM/MidiFile.kt:345), même faute que C18-live-24 (lu, pas joué).
- Export des pistes : même faute que C18-live-86 pour les noms de pistes en hindi (`trackFileWord`, A/rhythm/StemExports.kt:71) (lu, pas joué).
- Rythme : ↷ (`redo`, A/rhythm/RhythmViewModel.kt:11276-11290) n’efface pas les messages « découpage fait » que ↶ efface (l. 11268-11270) : un vieux message peut rester (lu, pas joué).
- Paquet `remix` : « Mettre à jour aussi » écrase le son d’un pad live qui ne contient plus le bout (A/remix/CutScreen.kt:805, 825 ; A/remix/StemBoardRouter.kt:354-355) ; lu, pas joué.
- Paquet `remix` : un bout posé sur un pad des pages B à D n’est jamais mis à jour, sans un mot, et s’appelle « Pad 18 » au lieu de « B2 » (A/remix/StemBoardRouter.kt:346-347, A/remix/CutScreen.kt:826, A/remix/WorkshopScreen.kt:282) ; lu, pas joué.
- Paquet `session` : la carte des pads live et son plein écran comptent les mesures par 4 quelle que soit la mesure du morceau (A/session/LivePadsCard.kt:115-119, A/session/LivePadsFullScreen.kt:723-726) : 12 temps à 3/4 s’affichent « 3 mes. » au lieu de 4 ; Pad Live, lui, compte juste (A/padlive/PadModes.kt:95-100). Près de LP-45-SUITE.
- Paquet `session` : l’enregistrement au micro vers un pad live continue, sans rien à l’écran, une fois la feuille de choix fermée (A/session/LivePadsFullScreen.kt vers 236, `onDismissRequest` n’appelle pas `stopRecord` ; jusqu’à 30 s).
- Paquet `synth` : même faiblesse que C18-live-26 dans A/synth/SynthScreen.kt:1069.
- Coquille : la barre d’espace d’un clavier fait `togglePlay` sur tous les écrans (A/ui/AppRoot.kt:1770-1771) ; sur Pad Live, même silence et même ■ sans effet que C18-live-33 (lu, pas joué ; `AppRoot.kt` est hors du lot).
- Paquet `midi` : une molette de modulation (CC 1) ou une pédale (CC 64) apprise pour un réglage n’y obéit jamais (`midiControl`, A/rhythm/RhythmViewModel.kt:2973-2989, répond avant de chercher le réglage appris) (lu, pas joué).
- Paquet `midi` : « Suivre l’horloge » éteint puis rallumé ne reprend pas le tempo de la machine s’il n’a pas changé (`lastTempoSent`, A/midi/MidiViewModel.kt:149, 552) (lu, pas joué).
- Paquet `midi` : une touche tenue au moment de toucher « Apprendre mes pads » continue de sonner (A/midi/MidiViewModel.kt:313-316, 502) (lu, pas joué).
- Accords : changer la suite d’accords met hors tonalité la 303 des briques qui ne sont pas montrées (PM/ChordTrack.kt:166, 278-280, qui part de la base restée dans la brique) ; même cause que C18-live-08 (lu, pas joué).

## Écartés par la relecture
- Une seconde prise refusée garderait la première : geste impossible, test retiré.
- Le panneau du Live qui revient sur « Notes » en tournant le téléphone pendant l’enregistrement d’une case : tourner ne refait pas l’écran ici (`configChanges` du manifeste), test retiré.
- Le Drop qui laisserait un effet verrouillé : décision existante, rangé en soupçon.

## Pas regardé
- Le vrai téléphone : ordre réel des doigts, retard du son, vrai arbitrage d’un appel (l’appel est simulé).
- Ce que devient une prise gelée en arrière-plan au retour.
- Très gros projets et parties très longues ou d’un seul pas.
- L’effet audible réel des filtres et effets (aucun rendu mesuré), l’affichage dans les autres langues.

Total : 15 graves, 78 gênes, 41 détails, 47 soupçons
