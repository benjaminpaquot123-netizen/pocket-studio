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
- Test rouge : `Cherche18RythmeModelTest#keptHitsOnAPadWithItsOwnLoopAreHeard`

