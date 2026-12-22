# CHERCHE-18, zone « rythme » (`rhythm`, `instruments`, `sounds`)

Code cherché : `3412c571` (même appli que `3d7ac8d1`, gelée). Rien n'est réparé ici. Chemins : `A/` = `app/src/main/java/com/pocketstudio/app/`, `PM/` = `project-model/src/main/kotlin/com/pocketstudio/model/`, `RVM` = `A/rhythm/RhythmViewModel.kt`. Tests rouges : `app/src/test/java/com/pocketstudio/app/rhythm/`. Chaque rouge a été joué sur ce code.

## Défauts prouvés

### C18-rythme-01 (gêne) Découper : « Sur les pads » reste gris pour de bon après « Grille »
- Écran : Rythme, un pad avec un son à toi, « Découper ».
- Gestes : ouvrir « Découper », toucher « Grille » avant la fin de la recherche des attaques (dès 0,15 s, plus sur un son long).
- Vu : les tranches de la grille se dessinent, mais « Sur les pads » reste gris ; changer le nombre ou ajouter une coupe n'y fait rien.
- Cause : RVM:8672-8676 garde `busy = true` et RVM:8713-8719 ne le retire qu'en mode Attaques.
- Acceptation : dès que « Grille » est choisie, « Sur les pads » se touche et pose les tranches.
- Test rouge : `Cherche18RythmePadsTest#theGridChosenWhileTheAttacksAreLookedForCanBeApplied`

### C18-rythme-02 (gêne) « ⇠ ⇢ » sur un pad qui a sa propre boucle : des coups ne s'entendent plus
- Écran : Rythme, un pad réglé sur sa propre boucle (12 pas dans un motif de 16).
- Gestes : poser un coup sur le premier pas, toucher « ⇠ ».
- Vu : le coup part au pas 16, hors de la boucle du pad : il n'est plus joué.
- Cause : PM/Project.kt:327-328, `rotate` tourne sur `steps`, pas sur la boucle du pad (`loopSteps`).
- Acceptation : décaler un pad garde tous ses coups dans sa boucle ; le premier va sur le dernier pas de sa boucle.
- Test rouge : `Cherche18RythmePadsTest#shiftingAPadWithItsOwnLoopKeepsEveryHitHeard`

### C18-rythme-03 (gêne) Choisir le kit déjà en place, puis « Annuler » : c'est ton dernier geste qui part
- Écran : Rythme, « Kit ▾ ».
- Gestes : poser un coup, choisir le kit déjà en place, toucher « Annuler » à côté de « Fait : kit… ».
- Vu : rien n'a changé dans le kit, l'appli dit « Fait », et « Annuler » enlève le coup posé avant.
- Cause : RVM:7830-7851, `_done` est écrit même quand `session.edit` n'a rien changé ; RVM:3967-3970, `undoDone` annule alors l'étape d'avant.
- Acceptation : le kit déjà là choisi de nouveau ne propose pas d'« Annuler », ou « Annuler » ne touche à rien d'autre.
- Test rouge : `Cherche18RythmePadsTest#choosingTheKitAlreadyThereThenUndoKeepsTheLastHit`

### C18-rythme-04 (gêne) « Annuler » à côté de « Fait : … » défait un autre geste que celui qu'il nomme
- Écran : partout où « Fait : … · Annuler » s'affiche (2,5 s).
- Gestes : changer de kit, poser un coup pendant que la ligne est là, toucher « Annuler ».
- Vu : le kit reste changé et c'est le coup qui disparaît.
- Cause : RVM:3967-3970, `undoDone` fait un simple `undo()` ; aucune modification ne retire la ligne.
- Acceptation : la ligne « Fait » s'en va dès un autre geste, ou « Annuler » défait bien ce qu'elle nomme.
- Test rouge : `Cherche18RythmePadsTest#undoBesideDoneTakesBackWhatItNames`

### C18-rythme-05 (gêne) Un pack numéroté se pose dans le désordre : 1, 10, 11, 12, 2…
- Écran : Rythme, importer un .zip (le dossier suit la même règle de tri).
- Gestes : importer un pack dont les sons s'appellent « Kick 1 » à « Kick 12 ».
- Vu : le pad 2 reçoit le son 10 ; s'il y a moins de places que de sons, ce sont les mauvais qui restent dehors.
- Cause : A/rhythm/ZipPack.kt, `byName` et `extractFrom` trient par lettres ; même tri dans `audioFilesIn` (RVM:8595-8614).
- Acceptation : les sons d'un pack numéroté vont sur les pads dans l'ordre de leurs numéros.
- Test rouge : `Cherche18RythmePadsTest#aNumberedPackGoesOnThePadsInItsOwnOrder`

### C18-rythme-06 (gêne) Téléphone plein pendant l'import d'un pack : l'appli dit « fichier(s) illisible(s) »
- Écran : Rythme, importer un .zip ou un dossier.
- Gestes : importer un pack quand le son ne peut pas être rangé sur le téléphone.
- Vu : « 2 fichier(s) illisible(s) ignoré(s). » : le pack est bon, c'est la place qui manque.
- Cause : RVM:8557-8559, `runCatching { … }.getOrNull()` avale l'erreur d'écriture ; `failedWords` a pourtant la bonne phrase.
- Acceptation : quand le rangement échoue, l'appli dit qu'il manque peut-être de la place.
- Test rouge : `Cherche18RythmePadsTest#aPackOnAFullPhoneIsNotSaidUnreadable`

### C18-rythme-07 (gêne) Un seul son de plus de 64 Mo fait refuser tout le pack, avec une fausse raison
- Écran : Rythme, importer un .zip.
- Gestes : importer un pack de 65 Mo qui contient une longue ambiance et un kick.
- Vu : « Ce pack est trop gros (plus de 256 Mo de sons). » et rien sur les pads.
- Cause : A/rhythm/ZipPack.kt `copyGuarded`, une seule erreur pour deux limites (64 Mo par son, 256 Mo en tout) ; RVM:8533-8534.
- Acceptation : le gros son est laissé de côté et dit, les autres se posent ; ou la raison dite est la vraie.
- Test rouge : `Cherche18RythmePadsTest#aPackWithOneHugeSoundIsNotSaidOver256Mo`

### C18-rythme-08 (détail) Découper un pad réglé à l'octave ou à l'envers : les tranches perdent ces réglages
- Écran : Rythme, « Découper ».
- Gestes : monter un son de 12 demi-tons ou le mettre à l'envers, puis « Découper », « Sur les pads ».
- Vu : les tranches jouent le son d'origine, à l'endroit et à sa hauteur de départ ; seul le volume suit.
- Cause : A/rhythm/Slicer.kt:47-54, `toPads` ne recopie que `gain`.
- Acceptation : les tranches sonnent comme le pad qu'on vient de découper.
- Test rouge : `Cherche18RythmePadsTest#theSlicesKeepThePadsPitchAndDirection`

### C18-rythme-09 (gêne) « ⇠ ⇢ » laisse un triolet dépasser la fin de la boucle
- Écran : Rythme, un pad avec un triolet sur deux pas.
- Gestes : poser un triolet près de la fin, toucher « ⇢ » jusqu'au dernier pas.
- Vu : le triolet, long de deux pas, commence au pas 16 sur 16 et déborde après la boucle.
- Cause : project-model `Project.kt:327`, `rotate` déplace le début sans regarder la longueur (`span`).
- Acceptation : un triolet décalé reste entier dans la boucle.
- Test rouge : `Cherche18RythmeStepsTest#aTripletShiftedStaysInsideTheLoop`

### C18-rythme-10 (gêne) Une rafale posée sur un triolet n'est plus la même après réouverture du morceau
- Écran : Rythme, rafale à côté d'un triolet.
- Gestes : poser un triolet, puis une rafale qui le chevauche ; fermer et rouvrir le morceau.
- Vu : un coup de la rafale a disparu à la réouverture (3, 4, 5, 6, 7 devient 3, 5, 6, 7).
- Cause : project-model `Project.kt:375`, `burst` écrit un coup sous un triolet, que la lecture du fichier retire.
- Acceptation : ce qui est affiché avant de fermer est ce qui est affiché après.
- Test rouge : `Cherche18RythmeStepsTest#aBurstBesideATripletIsTheSameOnceTheSongIsReopened`

### C18-rythme-11 (gêne) « Remplir » un pad sur une boucle raccourcie : les coups manquent quand on rallonge
- Écran : Rythme, « Remplir » et le nombre de mesures.
- Gestes : passer de 2 mesures à 1, remplir le charley, repasser à 2 mesures.
- Vu : le charley se tait pendant la deuxième mesure.
- Cause : project-model `Project.kt:323`, `fill` s'arrête à la longueur courte alors que `withSteps` (303) ne recopie pas ce pad.
- Acceptation : un pad rempli joue sur toute la boucle quand on la rallonge.
- Test rouge : `Cherche18RythmeStepsTest#aPadFilledOnAShortLoopPlaysWhenItGrowsAgain`

### C18-rythme-12 (gêne) Découpe zoomée : toucher à côté d'une coupe l'enlève au lieu d'en poser une
- Écran : Rythme, « Découper », forme d'onde zoomée.
- Gestes : zoomer au plus près, toucher nettement à côté d'une coupe.
- Vu : la coupe voisine disparaît, aucune n'est posée sous le doigt.
- Cause : A/rhythm/Slicer.kt `toggle` et RVM:8689 : tolérance fixe de 1,5 % du son entier, alors que l'écran peut n'en montrer que 1/64 (Waveform.kt:38).
- Acceptation : zoomé, la coupe se pose là où est le doigt ; seule une coupe sous le doigt s'enlève.
- Test rouge : `Cherche18RythmeStepsTest#zoomedInACutGoesWhereTheFingerIs`

### C18-rythme-13 (détail) Un nom de son long coupé au milieu d'un emoji
- Écran : nom d'un pad importé, noms des tranches.
- Gestes : importer un son au nom long dont le 40e signe est un emoji.
- Vu : un signe cassé à la fin du nom.
- Cause : A/rhythm/PadSamples.kt:222 `take(40)` et A/rhythm/Slicer.kt `take(34)` ; `takeWhole` existe déjà (DefaultNames.kt).
- Acceptation : un nom coupé finit toujours sur un signe entier.
- Tests rouges : `Cherche18RythmeStepsTest#aLongNameIsNeverCutInTheMiddleOfAnEmoji`, `#aSliceNameIsNeverCutInTheMiddleOfAnEmoji`

### C18-rythme-14 (gêne) Live : la boucle propre d'un pad se perd ou reste quand on copie, efface ou enregistre une case de batterie
- Écran : Live, grille des cases.
- Gestes : un pad réglé pour boucler sur 6 pas ; copier la case de batterie sur une autre partie ; ou effacer la case puis y écrire.
- Vu : la copie ne joue plus le même rythme (le pad boucle sur toute la case) ; la case effacée garde la boucle de 6 pas : les coups posés après le 6e pas ne sonnent jamais.
- Cause : `project-model/.../LiveCells.kt:217`, `:243`, `:269` : seuls les coups (`hits`) sont copiés ou effacés, jamais `length`.
- Acceptation : une case copiée joue le même rythme que l'original ; une case effacée puis réécrite joue tous ses coups.
- Tests rouges : `Cherche18RythmeModelTest#aCopiedDrumCellKeepsThePadsOwnLoop`, `#aClearedDrumCellForgetsThePadsOwnLoop`

### C18-rythme-15 (détail) Accord gratté lentement : des notes disparaissent
- Écran : Notes, « Grattage ».
- Gestes : un accord de trois notes d'un seul pas, grattage au maximum ou presque.
- Vu : la troisième note n'est jamais jouée.
- Cause : `project-model/.../Harmony.kt` (`Performance.expand`) : une note dont le retard dépasse la longueur de l'accord est jetée.
- Acceptation : toutes les notes de l'accord s'entendent, quel que soit le grattage.
- Test rouge : `Cherche18RythmeModelTest#aSlowStrumPlaysEveryNoteOfAShortChord`

### C18-rythme-16 (gêne) Import MIDI : la mélodie et la batterie ne tombent plus ensemble
- Écran : Projets ou page MIDI, « Importer un fichier MIDI ».
- Gestes : importer un fichier où la mélodie entre deux mesures après la batterie.
- Vu : la mélodie démarre en même temps que la batterie.
- Cause : `project-model/.../MidiFile.kt:324` et `:342` : chacun a son propre point de départ.
- Acceptation : la mélodie entre deux mesures après la batterie, comme dans le fichier.
- Test rouge : `Cherche18RythmeModelTest#anImportedMelodyStaysInTimeWithItsDrums`

### C18-rythme-17 (gêne) Import MIDI : la batterie importée est coupée par l'ancienne boucle d'un pad
- Gestes : un pad bouclait sur 6 pas ; importer un fichier MIDI avec une grosse caisse à chaque temps.
- Vu : deux coups sur quatre ne sonnent pas, le début revient trop tôt.
- Cause : `MidiFile.kt:345` : les coups sont remplacés, `length` reste.
- Acceptation : la batterie importée joue tous les coups du fichier.
- Test rouge : `Cherche18RythmeModelTest#importedDrumsAreNotCutByAPadsOldLoop`

### C18-rythme-18 (gêne) Import MIDI dans un morceau à 3 temps : la boucle est découpée à 4 temps
- Gestes : morceau en 3/4, importer une mesure de valse.
- Vu : 16 pas au lieu de 12 : un temps de silence à chaque tour.
- Cause : `MidiFile.kt:324`, `:329`, `:342`, `:344` : 16 pas écrits en dur.
- Acceptation : en 3/4, ce qui est importé boucle sur des mesures de 3 temps.
- Test rouge : `Cherche18RythmeModelTest#aMidiFileImportedInAWaltzLoopsOnWholeBars`

### C18-rythme-19 (gêne) Import MIDI : l'ancien arpège de la première piste joue les notes du fichier
- Gestes : première piste en arpège, importer un fichier avec des accords.
- Vu : les accords du fichier sortent égrenés.
- Cause : `MidiFile.kt:333` : `synthNotes.copy(...)` garde `performance`.
- Acceptation : les accords importés sonnent plaqués, comme dans le fichier.
- Test rouge : `Cherche18RythmeModelTest#importedNotesAreNotArpeggiatedByTheOldTrack`

### C18-rythme-20 (détail) Import MIDI : un dernier coup joué un cheveu en avance disparaît
- Gestes : importer une batterie jouée à la main dont le dernier coup tombe juste avant la barre.
- Vu : ce coup n'est nulle part.
- Cause : `MidiFile.kt:343` arrondit vers le bas pour la longueur, `:348` au plus près pour les coups.
- Acceptation : tous les coups du fichier sont dans la grille.
- Test rouge : `Cherche18RythmeModelTest#aLastHitSlightlyEarlyIsNotLostOnImport`

### C18-rythme-21 (détail) Import MIDI : une note jamais refermée est perdue
- Gestes : importer un fichier dont la dernière note n'a pas de fin écrite.
- Vu : la dernière note manque.
- Cause : `MidiFile.kt:306` : les notes encore ouvertes à la fin de la piste sont oubliées.
- Acceptation : la dernière note est là, tenue jusqu'à la fin.
- Test rouge : `Cherche18RythmeModelTest#aNoteStillHeldAtTheEndOfTheTrackIsRead`

### C18-rythme-22 (gêne) Une boucle qui suit le tempo est dite « pas au tempo » et comptée trop longue
- Écran : Pistes audio, export.
- Gestes : une boucle calée (« suit le tempo ») ; changer le tempo du morceau.
- Vu : l'écran propose de recaler une boucle déjà calée et refuse « Refaire mes. » ; la longueur comptée est celle du son non étiré (3 mesures au lieu de 2).
- Cause : `project-model/.../AudioTracks.kt:197`, `:218`, `:286` : `fit` n'est pas regardé.
- Acceptation : une boucle qui suit le tempo n'est jamais dite « pas au tempo » ; elle compte pour les mesures qu'elle joue.
- Tests rouges : `Cherche18RythmeModelTest#aLoopThatFollowsTheTempoIsNotSaidOffTheBeat`, `#aLoopThatFollowsTheTempoIsExportedAtTheLengthItPlays`

### C18-rythme-23 (détail) En 5/4, un long son ne reboucle pas sur une barre de mesure
- Gestes : morceau en 5/4, poser un son de plus de 3 minutes.
- Vu : la boucle est coupée 4 pas après une barre : le retour tombe à côté.
- Cause : `AudioTracks.kt:161`, `:246` : la limite de 1024 pas n'est pas un nombre entier de mesures de 5 temps.
- Acceptation : le son revient toujours sur un premier temps.
- Test rouge : `Cherche18RythmeModelTest#aLongSoundInFiveFourLoopsOnTheBar`

### C18-rythme-24 (gêne) « Garder ce que je viens de jouer » en 3/4 casse la boucle
- Écran : Clavier, Rythme.
- Gestes : morceau en 3/4, jouer une mesure, « Garder ».
- Vu : la boucle passe à 16 pas : elle se décale d'un temps à chaque tour.
- Cause : `project-model/.../PlayedMemory.kt:171-172` : longueurs prises dans une liste à 4 temps.
- Acceptation : ce qui est gardé en 3/4 boucle sur des mesures de 3 temps.
- Test rouge : `Cherche18RythmeModelTest#keptNotesInAWaltzLeaveAWholeBarLoop`

### C18-rythme-25 (grave) « Garder » après plus de huit mesures perd les dernières notes jouées
- Écran : Clavier, Rythme, musique en marche.
- Gestes : jouer neuf mesures ou plus, toucher « Garder » au milieu d'une mesure.
- Vu : les toutes dernières notes, celles qu'on voulait garder, manquent.
- Cause : `PlayedMemory.kt:109-140` : la fenêtre commence au milieu d'une mesure, l'origine recule à la barre, et ce qui dépasse 8 mesures est jeté par la fin.
- Acceptation : les dernières notes jouées sont toujours gardées ; ce sont les plus anciennes qui partent.
- Test rouge : `Cherche18RythmeModelTest#keptAfterNineBarsHoldsTheNotesJustPlayed`

### C18-rythme-26 (gêne) Un coup gardé ou enregistré sur un pad à boucle courte ne s'entend jamais
- Gestes : un pad boucle sur 6 pas ; jouer un coup au 10e pas, « Garder ».
- Vu : le coup est écrit après la fin de la boucle du pad : muet.
- Cause : `PlayedMemory.kt:194` ; même calcul dans RVM:9695-9699 (`recordPad`).
- Acceptation : tout coup joué puis gardé s'entend.
- Tests rouges : `Cherche18RythmeModelTest#keptHitsOnAPadWithItsOwnLoopAreHeard`, `Cherche18RythmePrisesTest#aHitRecordedOnAPadWithItsOwnLoopIsHeard`

### C18-rythme-27 (grave) « Garder ce que je viens de jouer » perd tout si le tempo a bougé
- Écran : Clavier, Rythme.
- Gestes : jouer quelques notes, musique arrêtée ou en marche, changer le tempo, « Garder ».
- Vu : « Rien à garder : joue quelques notes d'abord. », alors qu'on vient de jouer.
- Cause : mémoire de jeu vidée au changement de tempo (RVM, `keepPlayed` et `project-model/.../PlayedMemory.kt`).
- Acceptation : ce qui vient d'être joué se garde, même après un changement de tempo.
- Test rouge : `Cherche18RythmePrisesTest#keptAfterATempoChangeHoldsWhatWasJustPlayed` (témoin vert : `control_keptWithoutATempoChange`)

### C18-rythme-28 (grave) Une note tenue pendant qu'on change de piste disparaît de la prise
- Écran : Clavier, prise en cours.
- Gestes : ● Enregistrer, tenir une note, choisir une autre piste, lâcher.
- Vu : la note n'est écrite nulle part.
- Cause : RVM, `writeNoteOff` (vers 9654) cherche la note sur la piste choisie au lâcher ; `docs/REVIEW.md:415` promet le contraire.
- Acceptation : une note tenue pendant un changement de piste est écrite sur la piste où elle a commencé.
- Test rouge : `Cherche18RythmePrisesTest#aNoteHeldWhileTheTrackChangesIsInTheTake`

### C18-rythme-29 (grave) Reprendre ce qu'on a gardé efface aussi une ancienne note
- Écran : Clavier.
- Gestes : un clip a déjà une note ; jouer la même par-dessus, « Garder », puis retirer ce qui a été gardé.
- Vu : l'ancienne note part avec les nouvelles (il reste 48, il fallait 48 et 55).
- Cause : RVM:9995-10002 : la reprise ôte les notes par leur place et leur hauteur, pas celles que la prise a écrites.
- Acceptation : retirer ce qui a été gardé rend le clip exactement comme avant.
- Test rouge : `Cherche18RythmePrisesTest#takingBackWhatWasKeptLeavesMyOldNotes`

### C18-rythme-30 (gêne) Une note tenue plus longtemps que la boucle devient minuscule
- Écran : Clavier, prise en cours.
- Gestes : boucle de 64 pas, tenir une note 65 pas.
- Vu : la note écrite dure 1 pas.
- Cause : RVM:9654 (`writeNoteOff`) : la longueur est prise modulo la boucle.
- Acceptation : une note tenue plus d'un tour dure toute la boucle.
- Test rouge : `Cherche18RythmePrisesTest#aNoteHeldLongerThanTheLoopIsLong`

### C18-rythme-31 (gêne) « Refaire » après avoir déplacé une partie efface un coup d'une autre partie
- Écran : Rythme, Morceau.
- Gestes : enregistrer des pads dans la partie A, déplacer les parties, « Refaire la prise ».
- Vu : le coup écrit à la main dans la partie B disparaît.
- Cause : RVM:9995 et suivantes : la prise retient le numéro de la partie, `moveScene` (RVM:3759) ne le suit pas.
- Acceptation : « Refaire » n'enlève que la prise, où que soit passée sa partie.
- Test rouge : `Cherche18RythmePrisesTest#redoAfterThePartsMovedOnlyTakesTheTakeBack`

### C18-rythme-32 (détail) « Comme je l'ai joué » ne rend pas toutes les notes
- Écran : Clavier, après une prise.
- Gestes : jouer deux notes proches de même hauteur, « au tempo », puis « comme je l'ai joué ».
- Vu : deux notes jouées, une seule rendue.
- Cause : RVM:9978 (`takeInTime`) réunit les deux notes, RVM:9985 (`takeAsPlayed`) ne peut plus les séparer.
- Acceptation : « comme je l'ai joué » rend chaque note jouée.
- Test rouge : `Cherche18RythmePrisesTest#asPlayedGivesEveryNoteBack`

### C18-rythme-33 (détail) « Refaire » laisse les notes jouées très doucement
- Écran : Clavier.
- Gestes : jouer une note à peine touchée pendant une prise, « Refaire la prise ».
- Vu : la note reste dans le clip.
- Cause : RVM:9995 et suivantes : la force comparée (0,03) n'est pas celle écrite (0,05).
- Acceptation : « Refaire » enlève toutes les notes de la prise.
- Test rouge : `Cherche18RythmePrisesTest#redoTakesAGhostNoteBackToo`

### C18-rythme-34 (grave) ■ pendant l'enregistrement d'une case du Live jette ce qu'on a joué
- Écran : Live.
- Gestes : ● sur une case, jouer, ■.
- Vu : « Rien n'a été joué : la case reste vide. » ; la case reste en enregistrement.
- Cause : RVM:10635-10673 (`toggleTransport`) ne finit pas la prise de case (`stopCellRecording`, RVM:5842).
- Acceptation : ■ termine l'enregistrement de la case et garde ce qui a été joué.
- Tests rouges : `Cherche18RythmePrisesTest#stopWhileACellRecordsKeepsWhatWasPlayed`, `#stopEndsTheCellsRecording`

### C18-rythme-35 (gêne) L'accord joué sur le tout premier temps d'une prise Live perd des notes
- Écran : Live.
- Gestes : ● sur une case, plaquer un accord sur le premier temps.
- Vu : une seule note de l'accord est écrite.
- Cause : RVM, écriture des notes d'une case (vers 5736).
- Acceptation : l'accord entier est écrit.
- Test rouge : `Cherche18RythmePrisesTest#aChordOnTheVeryFirstBeatOfALiveTakeIsWritten`

### C18-rythme-36 (détail) Une courbe effacée revient le long du morceau
- Écran : Live, Morceau.
- Gestes : effacer une courbe de réglage, jouer le morceau.
- Vu : la courbe n'est pas effacée partout.
- Cause : RVM:6453-6454.
- Acceptation : une courbe effacée ne revient pas.
- Test rouge : `Cherche18RythmePrisesTest#aClearedCurveStaysAlongTheSong`

### C18-rythme-37 (détail) Un balayage du filtre s'annule en plusieurs fois
- Écran : Live.
- Gestes : un seul geste sur le filtre, Annuler.
- Vu : il faut toucher Annuler plusieurs fois.
- Cause : RVM:6430-6436 : pas de clé de regroupement.
- Acceptation : un geste, un Annuler.
- Test rouge : `Cherche18RythmePrisesTest#theFilterSweepIsUndoneInOneStep`

### C18-rythme-38 (gêne) En 3/4, « Accords » et la basse proposée ne tombent pas sur les mesures
- Écran : Clavier.
- Gestes : morceau en 3/4, « Accords », puis la ligne de basse.
- Vu : accords aux pas 0, 16, 32, 48 au lieu des débuts de mesure ; basse de 64 pas, qui n'est pas un nombre entier de mesures.
- Cause : RVM:8091, 8098, 8105 : 16 pas par mesure écrits en dur.
- Acceptation : en 3/4, chaque accord commence une mesure et la boucle tient des mesures entières.
- Tests rouges : `Cherche18RythmePrisesTest#chordsInAWaltzFallOnItsBars`, `#theBassLineOfAWaltzLastsWholeBars`

### C18-rythme-39 (gêne) Ajouter une note à un clip plein en efface une autre, sans un mot
- Écran : Clavier.
- Gestes : clip de 512 notes, en ajouter une.
- Vu : la dernière note du clip disparaît.
- Cause : RVM:8263 (`addNote`) ; `NoteClip.sanitized` coupe à `MAX_NOTES`.
- Acceptation : rien ne s'efface ; l'appli dit que le clip est plein.
- Test rouge : `Cherche18RythmePrisesTest#aNoteAddedToAFullClipDropsNoOther`

### C18-rythme-40 (détail) ● sur une case audio pendant qu'un son se prépare : rien n'est dit
- Écran : Live.
- Gestes : préparer un son, toucher ● d'une case audio aussitôt.
- Vu : la musique part, rien ne s'enregistre, aucun message.
- Cause : RVM:5736-5749, sortie muette en 5764.
- Acceptation : l'appli dit pourquoi rien ne s'enregistre.
- Test rouge : `Cherche18RythmePrisesTest#recordingAnAudioCellWhileASoundIsPreparedSaysWhy`

### C18-rythme-41 (grave) « Refaire mes. » musique en marche enregistre sur la mauvaise partie
- Écran : Pistes audio.
- Gestes : la partie A joue ; un clip est dans la partie B ; « Refaire mes. ».
- Vu : la prise part avec la partie A : on chante sur la mauvaise musique.
- Cause : RVM:2528 : `selectScene` ne fait que demander la partie B, et l'arrêt qui suit (RVM:2551, `_sessionUi` vidé dans `toggleTransport`) efface la demande.
- Acceptation : « Refaire mes. » joue la partie du clip, musique en marche ou non.
- Test rouge : `Cherche18RythmeAudioTest#redoingBarsWhileAnotherPartPlaysPlaysTheClipsPart` (témoin vert, musique arrêtée : `control_redoingBarsWithTheMusicStoppedPlaysTheClipsPart`)

### C18-rythme-42 (gêne) Annuler puis relancer vite une prise laisse un micro ouvert
- Écran : Pistes audio.
- Gestes : ● , annuler pendant que le micro s'ouvre, ● tout de suite sur la même piste, puis arrêter.
- Vu : le deuxième micro n'est jamais refermé.
- Cause : RVM:2589-2592 ne compare que la piste ; `recordHandle` est écrasé (RVM:2604).
- Acceptation : tout micro ouvert se referme, même après deux touches rapides.
- Test rouge : `Cherche18RythmeAudioTest#aTakeCancelledWhileTheMicrophoneOpensClosesIt`

### C18-rythme-43 (gêne) Un fichier posé sur l'audio d'une piste figée rend l'instrument muet
- Écran : Pistes audio.
- Gestes : figer une piste, puis mettre un autre fichier à la place de son audio.
- Vu : l'instrument reste muet, un autre son joue à sa place.
- Cause : RVM:2246 (`putClip`) garde le figeage.
- Acceptation : l'instrument retrouve sa voix, ou l'appli refuse et le dit.
- Test rouge : `Cherche18RythmeAudioTest#aFileOnAFrozenTracksAudioGivesTheInstrumentBack`

### C18-rythme-44 (gêne) Remplacer le fichier d'un clip du morceau le ramène au début
- Écran : Pistes audio, Morceau.
- Gestes : un clip posé sur le morceau à la mesure 9 ; choisir un autre fichier.
- Vu : le clip devient une boucle de partie, au pas 0.
- Cause : RVM:2291-2314.
- Acceptation : le nouveau son garde la place de l'ancien.
- Test rouge : `Cherche18RythmeAudioTest#aFileInPlaceOfASongClipKeepsItsPlace`

### C18-rythme-45 (gêne) Une retouche longue d'un clip écrase ce qu'on a changé pendant ce temps
- Écran : Pistes audio.
- Gestes : lancer une retouche du clip ; pendant qu'elle travaille, baisser le volume, ou vider le clip.
- Vu : le volume revient, le clip vidé réapparaît.
- Cause : RVM:2867-2873 (`editClipAudio`) réécrit le clip lu au départ.
- Acceptation : la retouche ne change que le son ; un clip vidé reste vide.
- Tests rouges : `Cherche18RythmeAudioTest#theVolumeMovedDuringAClipEditStays`, `#aClipEmptiedDuringItsEditStaysEmpty`

### C18-rythme-46 (gêne) Importer un MIDI sur une piste figée remplace ses notes sans rien dire
- Écran : Clavier, MIDI.
- Gestes : piste figée, importer un fichier MIDI.
- Vu : les notes changent, on entend toujours l'ancien son figé, aucun message.
- Cause : RVM:12801-12828 ; les autres outils refusent (RVM:8221-8227).
- Acceptation : l'appli refuse et dit de défiger, comme les autres outils.
- Test rouge : `Cherche18RythmeAudioTest#aMidiFileOnAFrozenTrackIsRefusedLikeTheOtherTools`

### C18-rythme-47 (gêne) Un fichier MIDI abîmé ne dit rien depuis la page MIDI
- Écran : MIDI.
- Gestes : importer un fichier MIDI illisible.
- Vu : rien à l'écran : l'erreur n'est dite que sur la carte des notes d'une autre page.
- Cause : RVM:12801-12828 n'écrit que `_transcription`, montré seulement en `ui/AppRoot.kt:3619` et `:3711`.
- Acceptation : l'appli dit que le fichier est illisible, sur la page où on est.
- Test rouge : `Cherche18RythmeAudioTest#aBrokenMidiFileIsSaidOnAnyPage`

### C18-rythme-48 (détail) La piste séparée d'une piste figée sort avec un nom en « -2 »
- Écran : Export, pistes séparées.
- Gestes : figer la piste « mélodie », exporter les pistes séparées.
- Vu : un seul fichier, nommé « mélodie-2 ».
- Cause : `rhythm/StemExports.kt:46-66` : le nom est réservé par la piste figée, puis repris.
- Acceptation : chaque fichier porte le nom de sa piste.
- Test rouge : `Cherche18RythmeAudioTest#aFrozenTracksStemHasItsNameAndIsNotSaidEmpty`

### C18-rythme-49 (gêne) « Notes depuis le son » sur une piste figée ouvre le micro pour rien
- Écran : Clavier.
- Gestes : piste figée, enregistrer un air pour en faire des notes.
- Vu : le micro s'ouvre et rien n'est dit ; le refus existe pourtant pour les autres outils.
- Cause : RVM:8161, 8170 ; contrôle seulement en 8221.
- Acceptation : l'appli refuse avant d'ouvrir le micro et dit pourquoi.
- Test rouge : `Cherche18RythmeAudioTest#notesFromAudioOnAFrozenTrackAreRefusedAtOnce`

### C18-rythme-50 (gêne) « Réessayer » après un manque de mémoire retélécharge toute la banque
- Écran : Instruments.
- Gestes : ouvrir une banque quand la mémoire manque, « Réessayer ».
- Vu : la banque, déjà sur le téléphone, se télécharge de nouveau.
- Cause : RVM:7694-7700 ; `instruments/InstrumentPanel.kt:147-150`.
- Acceptation : « Réessayer » rouvre la banque déjà là.
- Test rouge : `Cherche18RythmeAudioTest#tryingAgainAfterALackOfMemoryDoesNotDownloadAgain`

### C18-rythme-51 (gêne) Une banque choisie pendant qu'une autre s'ouvre montre l'erreur de l'autre
- Écran : Instruments.
- Gestes : ouvrir une banque abîmée, en choisir aussitôt une autre.
- Vu : « La bibliothèque était abîmée » s'affiche sous la banque qui n'a rien.
- Cause : RVM:7651-7691 : le résultat n'est pas rattaché à sa banque.
- Acceptation : chaque banque montre son propre état.
- Test rouge : `Cherche18RythmeAudioTest#aBankChosenWhileAnotherOpensShowsItsOwnState`

### C18-rythme-52 (gêne) La banque montrée n'est pas celle que joue la piste
- Écran : Instruments.
- Gestes : une piste joue un instrument de la deuxième banque ; ouvrir le panneau.
- Vu : la première banque est montrée choisie.
- Cause : RVM:7577.
- Acceptation : le panneau montre la banque de l'instrument joué.
- Test rouge : `Cherche18RythmeAudioTest#theBankShownIsTheOneTheTrackPlays`

### C18-rythme-53 (gêne) « Instruments réels » ne fait rien quand la piste joue une banque
- Écran : Instruments.
- Gestes : piste qui joue un instrument de banque ; toucher « Instruments réels ».
- Vu : rien ne change à l'écran.
- Cause : `InstrumentPanel.kt:103-107` et `:113` : la liste n'est montrée que sans instrument de banque.
- Acceptation : toucher « Instruments réels » montre leur liste.
- Test rouge : `Cherche18RythmeEcransTest#realInstrumentsAreShownFromATrackPlayingABank` (témoin vert : `control_realInstrumentsAreShownFromASynthTrack`)

### C18-rythme-54 (gêne) Le panneau garde la source choisie sur la piste d'avant
- Écran : Instruments.
- Gestes : ouvrir « Instruments » sur une piste, passer à une piste « Plaits ».
- Vu : les banques restent affichées ; les réglages de la piste manquent.
- Cause : `InstrumentPanel.kt:87` : choix gardé sans lien avec la piste (appel : `synth/SynthScreen.kt:562`).
- Acceptation : le panneau montre la source de la piste choisie.
- Test rouge : `Cherche18RythmeEcransTest#anotherTracksOwnSourceIsShown`

### C18-rythme-55 (détail) Le bouton qui arrête l'écoute d'un instrument réel se lit « Écouter »
- Écran : Instruments, lecteur d'écran.
- Gestes : écouter un instrument réel, relire le bouton.
- Vu : l'icône est un carré, le lecteur d'écran dit « Écouter ».
- Cause : `instruments/RealInstruments.kt:121-123`.
- Acceptation : le bouton se lit « Arrêter » pendant l'écoute.
- Test rouge : `Cherche18RythmeEcransTest#theStopOfAnInstrumentsPreviewSaysStop`

### C18-rythme-56 (gêne) « Tous les pads » montre les noms d'usine, pas mes sons
- Écran : Rythme, « Tous les pads ».
- Gestes : mettre sa voix sur le pad 2, ouvrir « Tous les pads ».
- Vu : la ligne s'appelle « Kick 2 » ; le pad s'appelle « Ma voix ».
- Cause : `rhythm/RhythmScreen.kt:1932`, `:1934`, `:1991`.
- Acceptation : chaque ligne porte le nom du son de son pad.
- Test rouge : `Cherche18RythmeEcransTest#allPadsNamesAPadByItsSound`

### C18-rythme-57 (détail) « Tous les pads » dit vide une case prise par un triolet
- Écran : Rythme, « Tous les pads ».
- Gestes : un triolet sur deux cases ; lire la deuxième.
- Vu : « vide » ; la grille du pad dit « dans le triolet » (`RhythmScreen.kt:1141`).
- Cause : `rhythm/RhythmScreen.kt:1994`.
- Acceptation : la case se lit comme sur la grille du pad.
- Test rouge : `Cherche18RythmeEcransTest#allPadsDoesNotSayATripletsCellEmpty`

### C18-rythme-58 (gêne) Le son pris au micro dans une case du Live n'est pas celui qui se lance
- Écran : Live, colonne d'une piste audio.
- Gestes : une piste audio a déjà un son dans la brique A ; A joue ; toucher sa case vide de la brique B, « Jouer et enregistrer ici », chanter, retoucher la case.
- Vu : la prise se pose dans une autre colonne, muette ; c'est la case vide d'origine qui se lance, donc le son de la brique A s'arrête à la mesure et la prise ne s'entend pas.
- Cause : `RhythmViewModel.kt:5806` pose la prise par `withAudioInCell`, qui prend une autre piste quand celle-ci a déjà son clip (`LiveCells.kt:290-295`) ; `RhythmViewModel.kt:5808-5809` relance ensuite `key`, la colonne d'origine.
- Acceptation : « Quand j'enregistre au micro dans une case, je réentends ma prise à la mesure suivante, et ce qui jouait dans la colonne d'à côté ne s'arrête pas. »
- Test rouge : `Cherche18RythmeAudioTest#aMicCellBesideAFullOneLaunchesTheTake` (témoin vert : `control_aMicCellInAnEmptyColumnLaunchesTheTake`)

### C18-rythme-59 (détail) « Capturer tout le morceau ? » nomme le pad par son nom d'usine
- Écran : Rythme, « Son du pad ».
- Gestes : un pad porte mon son « Ma voix » ; « Capturer tout le morceau : 1 mesure ».
- Vu : la question parle du pad d'usine, pas de « Ma voix » : on ne sait pas quel son va être remplacé.
- Cause : `RhythmScreen.kt:1678-1679` lit `DrumKitInfo.names[lane]` au lieu de `padName(project, lane)`.
- Acceptation : « La question me dit le nom que je lis sur le pad. »
- Test rouge : `Cherche18RythmeEcransTest#theCaptureQuestionNamesThePadByItsSound`
