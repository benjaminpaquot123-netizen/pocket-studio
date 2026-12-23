# CHERCHE-18, zone « rythme » (`rhythm`, `instruments`, `sounds`)

Code cherché : `3412c571` (même appli que `3d7ac8d1`, gelée). Rien n'est réparé ici. Chemins : `A/` = `app/src/main/java/com/pocketstudio/app/`, `PM/` = `project-model/src/main/kotlin/com/pocketstudio/model/`, `RVM` = `A/rhythm/RhythmViewModel.kt`. Tests rouges : `app/src/test/java/com/pocketstudio/app/rhythm/`. Chaque rouge a été joué sur ce code. Une relecture neuve a retiré 04, 08 et 10 (leurs numéros restent vides).

Preuve du moteur (377) : `engine/host-tests/cherche18_rythme_main.cpp`, hors de `CMakeLists.txt` tant qu'elle est rouge. Construire la cible `ps_core` de `engine/host-tests`, puis, `T=engine/third_party` : `g++ -std=gnu++20 -O1 -include $T/daisysp_rand_override.h -Iengine/src/main/cpp/core -isystem $T/DaisySP/Source -isystem $T/DaisySP/Source/Utility -isystem $T/libsamplerate/include -isystem $T/hiir engine/host-tests/cherche18_rythme_main.cpp <dossier>/libps_core.a -o /tmp/c18r -lpthread && /tmp/c18r`.

## Défauts prouvés

### C18-rythme-01 (gêne) Découper : « Sur les pads » reste gris après « Grille »
- Écran : Rythme, un pad avec un son à toi, « Découper ».
- Gestes : ouvrir « Découper », toucher « Grille » avant la fin de la recherche des attaques (dès 0,15 s, plus sur un son long).
- Vu : les tranches de la grille se dessinent, mais « Sur les pads » reste gris ; changer le nombre ou ajouter une coupe n'y fait rien. Il faut revenir à « Attaques » ou refermer la feuille.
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
- Acceptation : la raison dite est la vraie (un son de plus de 64 Mo, et lequel). La limite de 64 Mo est un choix (`docs/DECISIONS.md:103`, `TrappedSoundFilesTest`) : la réparation n'accepte pas ce fichier.
- Test rouge : `Cherche18RythmePadsTest#aPackWithOneHugeSoundIsNotSaidOver256Mo`

### C18-rythme-09 (détail) « ⇠ ⇢ » laisse un triolet dépasser la fin de la boucle
- Écran : Rythme, un pad avec un triolet sur deux pas.
- Gestes : poser un triolet près de la fin, toucher « ⇢ » jusqu'au dernier pas.
- Vu : le triolet, long de deux pas, commence au pas 16 sur 16 et déborde après la boucle.
- Cause : PM/Project.kt:327, `rotate` déplace le début sans regarder la longueur (`span`). Voisin de REV-L1091 (REP-ECOUTE) : à réparer dans le même lot.
- Acceptation : un triolet décalé reste entier dans la boucle.
- Test rouge : `Cherche18RythmeStepsTest#aTripletShiftedStaysInsideTheLoop`

### C18-rythme-11 (gêne) « Remplir » un pad sur une boucle raccourcie : les coups manquent quand on rallonge
- Écran : Rythme, « Remplir » et le nombre de mesures.
- Gestes : passer de 2 mesures à 1, remplir le charley, repasser à 2 mesures.
- Vu : le charley se tait pendant la deuxième mesure : ses anciens coups, gardés hors de la boucle, ont été effacés.
- Cause : PM/Project.kt:323-324, `fill` remplace (par `withHits`, 319) tous les coups du pad, y compris ceux gardés muets après la fin de la boucle.
- Acceptation : après « Remplir » sur une mesure puis le retour à deux, la deuxième mesure du pad n'est pas muette.
- Test rouge : `Cherche18RythmeStepsTest#aPadFilledOnAShortLoopPlaysWhenItGrowsAgain`

### C18-rythme-12 (gêne) Découpe zoomée : toucher à côté d'une coupe l'enlève au lieu d'en poser une
- Écran : Rythme, « Découper », forme d'onde zoomée.
- Gestes : zoomer au plus près, toucher nettement à côté d'une coupe.
- Vu : la coupe voisine disparaît, aucune n'est posée sous le doigt.
- Cause : A/rhythm/Slicer.kt:35, `toggle` : tolérance fixe de 1,5 % du son entier, alors que l'écran peut n'en montrer que 1/64 (Waveform.kt:32, 59). La tolérance sans zoom est voulue (`SamplerLogicTest:92`) : elle reste.
- Acceptation : zoomé, la coupe se pose là où est le doigt ; seule une coupe sous le doigt s'enlève.
- Test rouge : `Cherche18RythmeEcransTest#zoomedInATouchBesideACutKeepsIt` (témoin vert : `control_aTouchBesideACutAddsOne`)

### C18-rythme-13 (détail) Un nom de son long coupé au milieu d'un emoji
- Écran : nom d'un pad importé, noms des tranches.
- Gestes : importer un son au nom long dont le 40e signe est un emoji.
- Vu : un signe cassé à la fin du nom.
- Cause : A/rhythm/PadSamples.kt:222 `take(40)`, A/rhythm/Slicer.kt `take(34)`, et la même coupe dans `AudioClip.sanitized` (PM/AudioTracks.kt, `name.take(40)`) ; `takeWhole` existe déjà (DefaultNames.kt).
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
- Vu : l'écran propose de recaler une boucle déjà calée et refuse « Refaire mes. » ; la longueur comptée est celle du son non étiré (3 mesures au lieu de 2) ; en « une fois par partie », la scène jouée seule, la boucle se tait un tour sur deux (tempo monté) ou perd sa fin (tempo baissé, boucle plus longue que la scène ; lu, sans test).
- Cause : PM/AudioTracks.kt:197 (et par lui `engineLoopSteps` :204, `audioSpans` :343), 218, 286 : `fit` n'est pas regardé ; même oubli dans `ClipEditor` et `PunchRow` (AudioTracksScreen.kt), `recordPunch` et `realignTake` (RVM vers 2526 et 2884).
- Acceptation : une boucle qui suit le tempo n'est jamais dite « pas au tempo » ; elle compte pour les mesures qu'elle joue.
- Tests rouges : `Cherche18RythmeModelTest#aLoopThatFollowsTheTempoIsNotSaidOffTheBeat`, `#aLoopThatFollowsTheTempoIsExportedAtTheLengthItPlays` ; `Cherche18RythmeModelLecteursTest#aLoopThatFollowsTheTempoComesBackWithEachPassOfItsScene`

### C18-rythme-23 (détail) En 5/4, un long son ne reboucle pas sur une barre de mesure
- Gestes : morceau en 5/4 (aussi 3/4 et 7/4), poser un son de plus de 2 min 8 s (à 120 BPM : 1024 pas).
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
- Cause : deux endroits : PM/PlayedMemory.kt vers 194 et `recordPad` (RVM:9695-9699).
- Acceptation : tout coup joué puis gardé s'entend.
- Tests rouges : `Cherche18RythmeModelTest#keptHitsOnAPadWithItsOwnLoopAreHeard`, `Cherche18RythmePrisesTest#aHitRecordedOnAPadWithItsOwnLoopIsHeard`

### C18-rythme-27 (grave) « Garder ce que je viens de jouer » perd tout si le tempo a bougé
- Écran : Clavier, Rythme.
- Gestes : musique arrêtée, jouer quelques notes, changer le tempo, « Garder ».
- Vu : « Rien à garder : joue quelques notes d'abord. », alors qu'on vient de jouer.
- Cause : RVM:10162, dernier `return` de `playedClock()` : tout le temps passé depuis l'ouverture est converti au tempo du moment, donc l'horloge saute ; `PlayedMemory.capture` (109-130) jette alors les notes. Plus l'appli est ouverte depuis longtemps, moins il faut changer le tempo. Autre défaut que T17-02.
- Acceptation : ce qui vient d'être joué se garde, même après un changement de tempo.
- Test rouge : `Cherche18RythmePrisesTest#keptAfterATempoChangeHoldsWhatWasJustPlayed` (témoin vert : `control_keptWithoutATempoChange`)

### C18-rythme-28 (gêne) Une note tenue pendant qu'on change de piste disparaît de la prise
- Écran : Clavier, prise en cours.
- Gestes : ● Enregistrer, tenir une note, choisir une autre piste, lâcher.
- Vu : la note n'est écrite nulle part.
- Cause : `selectTrack` (RVM:1184) vide `heldNotes` et `sustained` : la note tenue, et celles tenues par la pédale, sont oubliées ; `docs/REVIEW.md:415` promet le contraire.
- Acceptation : une note tenue pendant un changement de piste est écrite sur la piste où elle a commencé.
- Test rouge : `Cherche18RythmePrisesTest#aNoteHeldWhileTheTrackChangesIsInTheTake`

### C18-rythme-29 (grave) Reprendre ce qu'on a gardé efface aussi une ancienne note
- Écran : Clavier.
- Gestes : raccourcir la boucle de 2 mesures à 1 (une note de la 2e mesure devient cachée), jouer plus d'une mesure, « Garder » (la boucle regrandit, la note cachée revient), puis « Enlever ».
- Vu : l'ancienne note de la 2e mesure part avec les nouvelles (il reste 48, il fallait 48 et 55).
- Cause : `keepPlayed` (RVM:10216) retient `t.notes.notes` sans `t.notes.hidden` ; `removeTake` (RVM:10002) croit donc que la note cachée vient de la prise.
- Acceptation : après « Enlever », mes anciennes notes sont toujours là, même celles cachées par une boucle raccourcie.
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
- Cause : `followSceneMove` (RVM:3803) déplace seulement `heardScene`, `pending` et `removed`, jamais `takeNotes` ni `takeHits`.
- Acceptation : « Refaire » n'enlève que la prise, où que soit passée sa partie.
- Test rouge : `Cherche18RythmePrisesTest#redoAfterThePartsMovedOnlyTakesTheTakeBack`

### C18-rythme-32 (détail) « Comme je l'ai joué » ne rend pas toutes les notes
- Écran : Clavier, après une prise.
- Gestes : jouer deux notes proches de même hauteur, « au tempo », puis « comme je l'ai joué ».
- Vu : deux notes jouées, une seule rendue.
- Cause : `merged` (PM/Notes.kt vers 115-124), appelé par `sanitized`, passe après `inTime` (vers 204) ; contraire à la doc de `takeInTime` et à `docs/DECISIONS.md:473`.
- Acceptation : « comme je l'ai joué » rend chaque note jouée.
- Test rouge : `Cherche18RythmePrisesTest#asPlayedGivesEveryNoteBack`

### C18-rythme-33 (détail) « Refaire » laisse les notes jouées très doucement
- Écran : Clavier, avec un clavier MIDI branché.
- Gestes : effleurer une touche du clavier MIDI (force 1 à 6 sur 127) pendant une prise, « Refaire la prise ».
- Vu : la note reste dans le clip.
- Cause : MidiViewModel.kt:455 ne remonte pas la force ; le modèle écrit 0,05 au moins (PM/Notes.kt:84), donc `mine.remove(n)` de `removeTake` (RVM vers 10015) ne reconnaît pas la note.
- Acceptation : « Refaire » enlève toutes les notes de la prise.
- Test rouge : `Cherche18RythmePrisesTest#redoTakesAGhostNoteBackToo`

### C18-rythme-34 (grave) ■ pendant l'enregistrement d'une case du Live jette ce qu'on a joué
- Écran : Live.
- Gestes : ● sur une case, jouer, ■.
- Vu : « Rien n'a été joué : la case reste vide. » ; la case reste en enregistrement.
- Cause : ■ passe par `togglePlay`, `toggleTransport`, `endLiveGestures` (RVM:5277), qui n'appelle jamais `stopCellRecording`. « Rien n'a été joué » vient quand on retouche la case ou qu'on quitte la page.
- Acceptation : ■ termine l'enregistrement de la case et garde ce qui a été joué.
- Tests rouges : `Cherche18RythmePrisesTest#stopWhileACellRecordsKeepsWhatWasPlayed`, `#stopEndsTheCellsRecording`

### C18-rythme-35 (gêne) Une note jouée juste sur le premier temps d'une prise Live peut se perdre
- Écran : Live.
- Gestes : ● de la prise Live entière, jouer une note pile au premier temps, quand le décompte finit.
- Vu : la note s'entend, mais elle n'est pas dans la prise.
- Cause : `liveNoteTaken` (RVM:5681-5683) ne garde une touche que dans l'état Recording, et le passage d'Armed à Recording ne se fait que toutes les 100 ms (`tickPerformance`, RVM:6157-6171).
- Acceptation : une note jouée sur le premier temps est dans la prise.
- Test rouge : `Cherche18RythmePrisesTest#aChordOnTheVeryFirstBeatOfALiveTakeIsWritten`

### C18-rythme-36 (détail) « Vider » une courbe lui fait perdre « le long du morceau »
- Écran : carte des courbes (Mixage, feuille « Automatiser »).
- Gestes : une courbe réglée « le long du morceau », « Vider », puis dessiner de nouveau.
- Vu : la courbe est revenue en mode boucle : elle se répète à chaque tour au lieu de suivre le morceau.
- Cause : `clearAutomation` (RVM:6453-6454) refait `AutomationLane(l.target)` sans garder le mode.
- Acceptation : « Vider » efface les points et garde « le long du morceau ».
- Test rouge : `Cherche18RythmePrisesTest#aClearedCurveStaysAlongTheSong`

### C18-rythme-37 (détail) « Filtre (balayage) » s'annule en deux fois
- Écran : Live.
- Gestes : toucher « Filtre (balayage) », puis Annuler.
- Vu : le premier Annuler enlève la courbe et laisse le filtre ; il en faut un second.
- Cause : `addFilterAutomation` (RVM:6430-6436) = `setInsertType` puis `addAutomation` : deux étapes d'annulation.
- Acceptation : un toucher, un Annuler.
- Test rouge : `Cherche18RythmePrisesTest#theFilterSweepIsUndoneInOneStep`

### C18-rythme-38 (gêne) En 3/4, « Accords » et la basse proposée ne tombent pas sur les mesures
- Écran : Clavier.
- Gestes : morceau en 3/4, « Accords », puis la ligne de basse.
- Vu : accords aux pas 0, 16, 32, 48 au lieu des débuts de mesure ; basse de 64 pas, qui n'est pas un nombre entier de mesures.
- Cause : PM/Notes.kt:243, 247, 256, 260 (et `withProgression`, 221) : 16 pas par mesure écrits en dur, alors que les boucles suivent la mesure (`docs/DECISIONS.md:710`).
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

### C18-rythme-42 (détail) Annuler puis relancer vite une prise laisse un micro ouvert
- Écran : Pistes audio.
- Gestes : ● , annuler pendant que le micro s'ouvre, ● tout de suite sur la même piste, puis arrêter.
- Vu : le deuxième micro n'est jamais refermé.
- Cause : RVM:2589-2592 ne compare que la piste (`_audioRecording.value?.track != id`) ; `recordHandle` est écrasé (RVM:2604). Il faut annuler puis relancer pendant l'ouverture du micro (moins d'une seconde).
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

### C18-rythme-46 (gêne) Importer un MIDI quand la première piste est figée remplace ses notes sans rien dire
- Écran : Clavier, MIDI.
- Gestes : figer la première piste, importer un fichier MIDI.
- Vu : les notes changent, on entend toujours l'ancien son figé, aucun message.
- Cause : PM/MidiFile.kt:333, `importInto` écrit le premier canal sur la première piste ; RVM:12801-12828 ne regarde pas si elle est figée, les autres outils si (RVM:8221-8227).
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
- Test rouge : `Cherche18RythmeAudioTest#aFrozenTracksStemHasItsPlainName`

### C18-rythme-49 (gêne) « Notes depuis le son » sur une piste figée ne refuse qu'après la prise
- Écran : Clavier.
- Gestes : piste figée, enregistrer un air pour en faire des notes.
- Vu : on chante, l'analyse tourne, et seulement là l'appli dit que la piste est gelée : la prise est perdue.
- Cause : RVM:8161, 8170 ne regardent rien ; le refus n'est qu'en RVM:8221-8227. Les boutons restent actifs (SynthScreen.kt:374, TranscribeCard.kt:65-69).
- Acceptation : l'appli refuse avant d'ouvrir le micro et dit pourquoi.
- Test rouge : `Cherche18RythmeAudioTest#notesFromAudioOnAFrozenTrackAreRefusedAtOnce`

### C18-rythme-50 (gêne) « Réessayer » après un manque de mémoire retélécharge toute la banque
- Écran : Instruments.
- Gestes : ouvrir une banque quand la mémoire manque, « Réessayer ».
- Vu : la banque, déjà sur le téléphone, se télécharge de nouveau.
- Cause : RVM:7694-7700 ; `instruments/InstrumentPanel.kt:147-150`.
- Acceptation : « Réessayer » rouvre la banque déjà là.
- Test rouge : `Cherche18RythmeAudioTest#tryingAgainAfterALackOfMemoryDoesNotDownloadAgain`

### C18-rythme-51 (gêne) Une banque choisie pendant qu'une autre s'ouvre montre l'état de l'autre
- Écran : Instruments.
- Gestes : ouvrir une banque abîmée, en choisir aussitôt une autre.
- Vu : « La bibliothèque était abîmée » s'affiche sous la banque qui n'a rien. Lu dans le code : si la première est saine, la seconde reste sur « Ouverture de la bibliothèque… » jusqu'à la réouverture.
- Cause : `openLibrary` (RVM:7658-7692) rend la main pendant Loading et n'écrit Ready que si `_bankId` est resté le même ; les banques restent touchables (InstrumentPanel.kt vers 120-126).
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
- Acceptation : quand j'enregistre au micro dans une case, je réentends ma prise à la mesure suivante, et ce qui jouait dans la colonne d'à côté ne s'arrête pas.
- Test rouge : `Cherche18RythmeAudioTest#aMicCellBesideAFullOneLaunchesTheTake` (témoin vert : `control_aMicCellInAnEmptyColumnLaunchesTheTake`)

### C18-rythme-59 (détail) « Capturer tout le morceau ? » nomme le pad par son nom d'usine
- Écran : Rythme, « Son du pad » (Pro seulement).
- Gestes : un pad porte mon son « Ma voix » ; « Capturer tout le morceau : 1 mesure ».
- Vu : la question parle du pad d'usine, pas de « Ma voix » : on ne sait pas quel son va être remplacé.
- Cause : `RhythmScreen.kt:1678-1679` lit `DrumKitInfo.names[lane]` au lieu de `padName(project, lane)`.
- Acceptation : « La question me dit le nom que je lis sur le pad. »
- Test rouge : `Cherche18RythmeEcransTest#theCaptureQuestionNamesThePadByItsSound`

### C18-rythme-60 (détail) Une coupe posée pendant la recherche des attaques disparaît
- Écran : Rythme, « Découper ».
- Gestes : ouvrir « Découper » sur un son long, toucher l'onde tout de suite pour poser une coupe.
- Vu : la coupe se pose, puis s'efface quand les attaques sont trouvées.
- Cause : `detectSlices` (RVM:8706-8721) remplace `markers` sans regarder ce qui a été posé entre-temps.
- Acceptation : une coupe posée à la main reste.
- Test rouge : `Cherche18RythmePadsTest#aCutPlacedWhileTheAttacksAreLookedForIsKept`

### C18-rythme-61 (gêne) « Écrire une mélodie pour moi » dit 4 mesures et en écrit 8
- Écran : Clavier, ajout d'une piste.
- Gestes : ajouter une piste avec « Écrire une mélodie pour moi ».
- Vu : l'appli annonce 4 mesures, la boucle en fait 8.
- Cause : textes RVM:1246 et A/synth/TrackAdd.kt:68 ; `NewTracks.melody` appelle `StarterWizard.startingNotes(Part.Lead)` (PM/StarterWizard.kt:2681-2705), dont la phrase fait 128 pas (`PHRASE_STEPS`, l. 2246), soit 8 mesures en 4/4. `NewTracksTest.kt:53` et `AddTrackKindTest.kt:52` fixent 128 pas : corriger les textes, pas la longueur.
- Acceptation : le nombre de mesures dit est celui écrit.
- Test rouge : `Cherche18RythmePrisesTest#theMelodyWrittenForMeHasTheBarsItSays`

### C18-rythme-62 (gêne) La mélodie écrite pour moi ne tient pas en mesures entières à 3 ou 5 temps
- Écran : Clavier, morceau en 3/4 ou 5/4.
- Gestes : mettre le morceau en 3/4, « Écrire une mélodie pour moi ».
- Vu : la boucle finit au milieu d'une mesure : la mélodie se décale à chaque tour.
- Cause : `startingNotes` (voir 61) : 128 pas, comptés à 16 par mesure. À réparer avec 38.
- Acceptation : en 3/4 et 5/4, la mélodie boucle sur des mesures entières.
- Test rouge : `Cherche18RythmePrisesTest#theMelodyWrittenForMeInThreeFourHoldsWholeBars`

### C18-rythme-63 (gêne) ▶ ne part plus de la partie choisie quand une partie est ajoutée ou déplacée avant elle
- Écran : Morceau, « Jouer depuis… ».
- Gestes : « Jouer depuis… » une partie, arrêter, insérer ou retirer une partie avant elle, puis ▶ (le bouton général ; « ▶ le morceau » n'est pas touché). Déplacer une partie : même cause, non testé.
- Vu : le morceau part d'une autre partie.
- Cause : `_playFrom` (RVM:3511) garde l'ancien numéro ; seul `playFromChosen` suit (`followChosenPart`, RVM:3569) ; `playFromNow` (RVM:3575).
- Acceptation : ▶ part de la partie choisie, où qu'elle soit passée.
- Tests rouges : `Cherche18RythmePrisesTest#thePlayPointFollowsItsPartWhenOneIsPutInBefore`, `#thePlayPointFollowsItsPartWhenOneIsRemovedBefore`

### C18-rythme-64 (gêne) Un réglage appris sur la molette ou la pédale ne bouge jamais
- Écran : MIDI, « Apprendre ».
- Gestes : apprendre un réglage, tourner la molette (CC1) ou presser la pédale (CC64), puis s'en servir.
- Vu : le lien est affiché, le réglage ne bouge pas.
- Cause : `midiControl` (RVM vers 2973-2978) traite ces deux commandes et sort avant de regarder les liens appris.
- Acceptation : la molette apprise bouge son réglage, ou l'appli refuse de l'apprendre et le dit.
- Test rouge : `Cherche18RythmePrisesTest#aLearntModWheelMovesItsSetting` (témoin vert dans la même classe)

### C18-rythme-65 (gêne) « Sur le clavier » pose le son sur une autre piste si on en change pendant la lecture
- Écran : Rythme, un pad, « Jouer ce sample au clavier » (RhythmScreen.kt:1596).
- Gestes : toucher « Jouer ce sample au clavier », choisir une autre piste avant la fin.
- Vu : le son remplace celui de la piste choisie ensuite.
- Cause : `padToKeyboard` (RVM:3083) lit la piste à la fin ; `useAsTrackSound` (vers 3032) la retient au début, comme il faut. Même lecture à la fin, non testée : l'import d'un fichier (`importTrackSound`, RVM:3185) et « Importer des notes » (`transcribeFile`, RVM:8161-8221).
- Acceptation : le son va sur la piste montrée au moment du toucher.
- Test rouge : `Cherche18RythmePadsTest#aPadSentToTheKeyboardLandsOnTheTrackShownAtTheTouch`

### C18-rythme-66 (gêne) Un pad calé au tempo est rangé dans la bibliothèque avec un faux tempo
- Écran : Rythme, un pad calé, « Garder dans ma bibliothèque » (RhythmScreen.kt:1521-1524).
- Gestes : caler une boucle de 90 BPM dans un morceau à 120, la garder, la reprendre ailleurs.
- Vu : la bibliothèque dit 120 BPM : posée dans un autre morceau, la boucle est mal étirée.
- Cause : RVM:3111 écrit `project.value.tempoBpm` au lieu du tempo du son (`fitBeats` × 60 / durée).
- Acceptation : la bibliothèque dit le vrai tempo de la boucle.
- Test rouge : `Cherche18RythmePadsTest#aFittedPadKeptInTheLibraryKeepsItsOwnTempo`

### C18-rythme-67 (détail) Une couche ajoutée au-dessus d'une couche à 127 disparaît sans un mot
- Écran : Rythme, son du pad, couches (Pro seulement).
- Gestes : une couche qui commence à 127, ajouter une autre couche.
- Vu : le son est lu, la liste n'a toujours qu'une couche, rien n'est dit.
- Cause : `addPadLayer` (RVM:11013-11033) borne à 127, puis `PadLayer.cleaned` (PM/Project.kt) enlève le doublon. Ne pas changer `cleaned` (`PadLayersTest.kt:164-168` le fixe) : dire pourquoi, ou faire de la place.
- Acceptation : la couche est là, ou l'appli dit pourquoi elle ne peut pas l'être.
- Test rouge : `Cherche18RythmePadsTest#aLayerAddedAboveOneAt127IsThereOrRefusedOutLoud`

### C18-rythme-68 (gêne) La feuille d'un coup se ferme toute seule quand la grille suit la musique
- Écran : Rythme, musique en marche, « Suivre », boucle de plusieurs mesures.
- Gestes : appui long sur un pas pour ouvrir ses réglages.
- Vu : la feuille se ferme quand la page tourne, puis se rouvre au tour suivant.
- Cause : RhythmScreen.kt:1119-1131 : l'appui long ne retient pas la page (le toucher simple le fait, 1108-1111) ; la feuille vit dans sa case (1213-1215).
- Acceptation : la feuille reste ouverte tant qu'on ne la ferme pas.
- Test rouge : `Cherche18RythmeEcransTest#aHitsSettingsStayOpenWhileTheMusicPlays` (témoin vert : `control_aCellTouchedHoldsItsBar`)

### C18-rythme-69 (gêne) Outil « Force » : la page tourne sous le doigt
- Écran : Rythme, outil « Force » (Pro seulement), musique en marche, « Suivre ».
- Gestes : régler la force d'un pas de la mesure montrée.
- Vu : la grille passe à la mesure suivante juste après : le geste d'après touche une autre mesure.
- Cause : RhythmScreen.kt vers 1090-1097 : l'outil a ses propres gestes et ne retient pas la page. Même famille que 68.
- Acceptation : tant que je règle des forces, la mesure ne change pas.
- Test rouge : `Cherche18RythmeEcransTest#theForceToolHoldsTheBarTouched`

### C18-rythme-70 (détail) Découper le dernier pad demande toujours d'autres coupes
- Écran : Rythme, pad 16, « Découper ».
- Gestes : découper le son du pad 16, ajouter des coupes.
- Vu : « Une seule tranche : ajoute des coupes. », quel que soit leur nombre ; « Sur les pads » reste gris.
- Cause : RhythmScreen.kt:1897-1899 : le nombre est borné aux pads qui restent, ici un seul.
- Acceptation : l'appli dit la vraie raison (plus de pad après celui-ci).
- Test rouge : `Cherche18RythmeEcransTest#slicingTheLastPadDoesNotAskForMoreCuts`

### C18-rythme-71 (détail) « Revenir au son » nomme le son d'usine, pas celui du kit
- Écran : Rythme, un pad avec un son à toi, dans un kit choisi.
- Gestes : mettre son propre son sur un pad du kit, ouvrir le pad.
- Vu : « Revenir au son Kick 2 », alors que c'est « 808 » qui revient.
- Cause : RhythmScreen.kt:1569, 1692-1693 : `DrumKitInfo.names[lane]` ; `removeSample` (RVM:8636) garde la voix du kit. Même famille que 56 et 59.
- Acceptation : le nom dit est celui du son qui revient.
- Test rouge : `Cherche18RythmeEcransTest#goingBackNamesTheSoundThatComesBack`

### C18-rythme-72 (gêne) Supprimer la piste montrée peut montrer la première piste déjà supprimée
- Écran : Clavier, ou Mes pistes, fiche de la piste (AppRoot.kt:1854).
- Gestes : trois pistes au moins : supprimer la première, puis la piste montrée (une autre piste existe encore).
- Vu : une piste vide, sans pastille allumée : celle qu'on avait supprimée.
- Cause : `removeTrack` (RVM:1267) fait `selectTrack(0)` sans regarder `firstTrackDeleted` (PM/Tracks.kt:186) ; `removeFirstTrack` (RVM:1285-1286) le fait bien.
- Acceptation : après une suppression, on voit une piste qui existe.
- Test rouge : `Cherche18RythmePrisesTest#deletingTheTrackShownNeverShowsTheDeletedFirstTrack`

### C18-rythme-73 (gêne) « ▶ cette partie » se met à jouer la partie voisine si on déplace les parties
- Écran : Morceau, une partie plus longue que sa boucle.
- Gestes : « ▶ cette partie », puis déplacer une partie pendant qu'elle tourne.
- Vu : à la fin du tour, une autre partie part.
- Cause : `partLoopRow` (RVM:4163) garde l'ancien numéro ; `followSongEdit` (RVM:4031-4037) ne le déplace pas ; lu par `loopNow` (RVM:4153).
- Acceptation : la partie écoutée continue de tourner, où qu'elle soit déplacée.
- Test rouge : `Cherche18RythmeAudioTest#aLongPartPlayedOnItsOwnStillLoopsOnceItIsMoved` (témoin vert : `control_aLongPartPlayedOnItsOwnLoops`)

### C18-rythme-74 (gêne) « Enregistrer à partir de la partie N » vise une autre partie après un déplacement
- Écran : Pistes audio, carte « Enregistrer sur », « À partir de la partie » (AudioTracksScreen.kt:274-295).
- Gestes : choisir la puce « N. titre » de la partie de départ, déplacer les parties dans le morceau, ●.
- Vu : la prise commence à une autre partie que celle choisie.
- Cause : `_recordChoice` (RVM:2489) garde l'ancien numéro ; `takeAnchor` (RVM:2504) le lit tel quel.
- Acceptation : la prise part de la partie choisie, où qu'elle soit passée.
- Test rouge : `Cherche18RythmePrisesTest#recordingFromAPartFollowsThisPartOnceMoved`

### C18-rythme-75 (détail) « Tempo calé sur… · Annuler » reste affiché après ↶
- Écran : Rythme ou Clavier, après l'ajout d'une boucle qui règle le tempo.
- Gestes : ajouter la boucle (le tempo se cale), ↶, puis toucher « Annuler » du bandeau.
- Vu : le bandeau reste alors que le tempo est déjà revenu ; son « Annuler » ne fait plus rien.
- Cause : `undo()` (RVM:11223) ne vide jamais `_tempoSet` (RVM:953) ; A/ui/TempoBanner.kt ne se ferme que par son délai.
- Acceptation : quand j'annule la boucle, le bandeau s'en va avec elle.
- Test rouge : `Cherche18RythmeAudioTest#theTempoBannerGoesWithTheLoopUndone`

### C18-rythme-76 (détail) Supprimer une partie vide pendant une prise : l'appli parle de déplacer
- Écran : barre du haut, menu des parties (TopBar.kt:757).
- Gestes : pendant un enregistrement, montrer une partie vide, menu des parties, « Supprimer ».
- Vu : « Arrête d'abord l'enregistrement pour déplacer une partie. »
- Cause : RVM:3735 : une seule phrase pour les deux gestes.
- Acceptation : le message parle de supprimer une partie.
- Test rouge : `Cherche18RythmePrisesTest#takingOutAnEmptyPartDuringATakeSaysTheRightThing`

### C18-rythme-77 (grave) Prise Live annulée pendant « Écriture des pads live… » : sa piste « Pads live » revient seule et « Rétablir » est perdu
- Écran : Live, prise du morceau entier avec des pads joués.
- Gestes : ● , jouer un pad, ●, puis ↶ avant la fin de « Écriture des pads live… ».
- Vu : la prise part, puis sa seule piste « Pads live » revient dans le morceau ; « Rétablir » est perdu, le reste de la prise n'est plus récupérable.
- Cause : `bouncePerformancePads` (RVM:6007-6051) écrit sa piste quand le rendu finit ; `undo()` (RVM:11223) n'arrête pas ce travail.
- Acceptation : une prise annulée reste annulée, et « Rétablir » la rend entière.
- Test rouge : `Cherche18RythmeLiveTest#aTakeUndoneWhileItsPadsAreWrittenStaysUndone`

### C18-rythme-78 (grave) Une nouvelle prise Live joue encore les pads de la prise d'avant
- Écran : Live, prise en « Nouvelle version ».
- Gestes : une prise avec des pads, puis une seconde prise ; ▶ le morceau.
- Vu : les pads de la première prise s'entendent dans la seconde.
- Cause : `writeTake` (PM/Performance.kt:341) et `takeParts` (224-306) ne coupent pas l'ancienne piste « Pads live » ; `audioPlays` (PM/AudioTracks.kt:300-304) la joue dans toute partie qui ne la coupe pas. Réparation : la couper dans les nouvelles parties, ne pas l'effacer (« Remettre » en a besoin).
- Acceptation : dans la nouvelle prise, j'entends seulement ce que je viens de jouer.
- Test rouge : `Cherche18RythmeLiveTest#aNewTakeDoesNotPlayThePadsOfTheOneBefore`

### C18-rythme-79 (gêne) Les pads d'une prise Live sont refusés alors qu'une piste audio est vide
- Écran : Live, prise du morceau entier, toutes les pistes audio créées mais vides.
- Gestes : ● , jouer un pad, ●.
- Vu : « Les pistes audio sont toutes prises : les pads live de cette prise n'ont pas été gardés. »
- Cause : RVM vers 6010 compte les pistes (`audioTracks.size >= AudioTrack.MAX`) ; `placeOnAudioTrack` (RVM:2450-2465) sait se servir d'une piste vide.
- Acceptation : s'il reste une piste vide, mes pads y sont écrits.
- Test rouge : `Cherche18RythmeLiveTest#thePadsOfATakeUseAnEmptyAudioTrack`

### C18-rythme-80 (gêne) « Annuler » de « Morceau écrit » défait une modification faite après
- Écran : Live, carte « Morceau écrit » après une prise.
- Gestes : ↶, changer un réglage du Live (une macro, un envoi), puis « Annuler » sur la carte et confirmer.
- Vu : c'est ce réglage que je viens de changer qui s'en va.
- Cause : `canUndoPerformance` (RVM:6244-6245) ne compare que la profondeur de l'historique ; `undo()` ne ferme pas la carte (`_take`).
- Acceptation : « Annuler » de la carte ne défait que la prise ; si la prise est déjà défaite, il n'est plus proposé.
- Test rouge : `Cherche18RythmeLiveTest#theWrittenSongLineNeverUndoesALaterChange`

### C18-rythme-81 (grave) Une note tenue au changement de partie est écrite dans la partie suivante
- Écran : Live, prise du morceau entier, clavier.
- Gestes : jouer une note à la fin d'une partie, la relâcher dans la suivante.
- Vu : la note est absente de la partie où je l'ai jouée, et sonne dans l'autre.
- Cause : `writeLiveNote` (RVM:5959-5976) lit la partie et son départ au relâcher, pas à l'appui (la prise de notes ordinaire, `writeNoteOff`, écrit dans la partie de l'appui).
- Acceptation : la note est écrite là où j'ai appuyé.
- Test rouge : `Cherche18RythmeLiveTest#aNoteHeldAcrossAPartChangeIsWrittenWhereItWasPlayed` (témoin vert : `control_aNoteLetGoBeforeThePartChangeIsWrittenWhereItWasPlayed`)

### C18-rythme-82 (grave) « Ma mélodie » enregistrée dans une seconde partie ne s'entend pas dans le morceau
- Écran : Mode simple, mélodie.
- Gestes : enregistrer « Ma mélodie » dans la partie 1, puis, morceau arrêté, en enregistrer une autre dans la partie 2 ; ▶ le morceau, ou exporter.
- Vu : la mélodie de la partie 2 n'est jamais jouée, ni dans le morceau ni dans le fichier.
- Cause : `SimpleMelody.spread` (PM/SimpleMelody.kt:46-66), appelé par `spreadMelody()` (RVM:9533-9540), fait jouer aux autres parties les notes de la première et ne revient pas dessus. Même famille : `removeTake` (RVM:10002) laisse ce renvoi en place.
- Acceptation : ce que j'enregistre dans une partie s'entend quand le morceau joue cette partie.
- Test rouge : `Cherche18RythmeModelTest#aMelodyRecordedInASecondPartIsHeardInIt` (`project-model`)

### C18-rythme-83 (gêne) Exporter une seule partie change le volume du morceau en direct
- Écran : Exporter, Pro › Avancé, « une partie ».
- Gestes : exporter une partie, revenir jouer le morceau.
- Vu : le niveau du direct prend la poussée de la partie exportée au lieu de celle du morceau (moteur simulé du test : 9,0 au lieu de 3,5 ; l'écart réel n'a pas été mesuré).
- Cause : RVM vers 12575-12585 : la condition `settings.what == ExportWhat.Song` ne regarde pas `settings.pro.ranged` (A/export/ExportOptions.kt:74).
- Acceptation : exporter une partie ne change pas ce que j'entends en direct.
- Test rouge : `Cherche18RythmeExportTest#exportingOnePartLeavesTheSongsLiveLevelAlone` (témoin vert : `control_exportingTheWholeSongSetsItsLiveLevel`)

### C18-rythme-84 (détail) Le fichier MIDI d'un morceau « Mon morceau » s'appelle « Mon-morceau-morceau »
- Écran : Exporter, MIDI.
- Gestes : exporter en MIDI un projet dont le nom finit par « morceau ».
- Vu : « Mon-morceau-morceau-….mid ».
- Cause : RVM:12784 colle le mot lui-même ; l'audio passe par `WavExporter.nameWith` (RVM:12494), qui évite la répétition.
- Acceptation : le mot n'est écrit qu'une fois, comme pour l'audio.
- Test rouge : `Cherche18RythmeExportTest#theMidiFileOfASongNamedMorceauSaysItOnce`

### C18-rythme-85 (détail) Deux prises récupérées après un plantage : une seule est annoncée
- Écran : ouverture du projet.
- Gestes : lancer la prise Live pendant que la prise audio finit de se ranger, puis l'appli plante ; rouvrir (très rare ; le test fabrique les deux fichiers).
- Vu : seule la prise Live est dite ; la prise audio est là, mais personne ne le sait.
- Cause : A/rhythm/ProjectOpening.kt:81 : `notice` est écrasé par `withWaitingLiveTake` (vers 107).
- Acceptation : les deux prises gardées sont dites.
- Test rouge : `Cherche18RythmeExportTest#twoTakesRecoveredTogetherAreBothSaid` (témoin vert : `control_eachRecoveredTakeAloneIsSaid`)

### C18-rythme-86 (détail) « Tous les pads » allume des cases qui ne sonnent pas
- Écran : Rythme, « Tous les pads », un pad dont la boucle est plus courte que le rythme.
- Gestes : lancer la musique et regarder la ligne de ce pad.
- Vu : la tête de lecture allume les coups placés après la fin de la boucle du pad, alors qu'ils sont muets.
- Cause : RhythmScreen.kt:1981 et son appel vers 966 comparent au pas du rythme entier ; la grille d'un seul pad (vers 785) suit bien la boucle du pad.
- Acceptation : une case s'allume quand on l'entend.
- Test rouge : `Cherche18RythmeEcransTest#allPadsDoesNotLightACellPastThePadsOwnLoop` (témoin vert : `control_allPadsLightsTheCellThatSounds`)

### C18-rythme-87 (gêne) Après une prise de pads, l'écran reste sur la partie qui n'a rien reçu
- Écran : Rythme, le morceau joue une autre partie que celle montrée.
- Gestes : « Ouvrir dans… » une partie pendant que le morceau en joue une autre, ● Pads, jouer un coup, ●.
- Vu : la carte dit « 1 coup », la grille montrée n'en a aucun : il est dans l'autre partie. Avec les touches, l'écran suit.
- Cause : `showTheTakesPart` (RVM:9934-9938) ne regarde que `takeNotes`, jamais `takeHits`.
- Acceptation : après une prise de pads, la partie qui a reçu les coups s'affiche (à la mesure suivante au plus), comme pour les touches.
- Test rouge : `Cherche18RythmePartieTest#aPadsTakeWrittenInThePartHeardShowsIt` (témoin vert : `control_aKeysTakeWrittenInThePartHeardShowsIt`)

### C18-rythme-88 (gêne) Une prise de pads qui rejoue des coups existants dit « Rien n'a été joué »
- Écran : Rythme, « ● Enregistrer » les pads.
- Gestes : des coups doux déjà posés ; les rejouer plus fort pendant la prise ; ●.
- Vu : les coups ont changé de force, mais l'appli dit « Rien n'a été joué » : pas de carte, donc pas de « Refaire » (↶ reste possible).
- Cause : `takeEnded` (RVM:9914) ne regarde que `notes` et `takeHits`, pas `takeReplacedHits` (les coups rejoués).
- Acceptation : la prise est reconnue, et « Refaire » rend les anciennes forces.
- Test rouge : `Cherche18RythmePrisesTest#aPadsTakeOverHitsAlreadyThereIsNotSaidEmpty`

### C18-rythme-89 (détail) La carte d'une prise compte deux fois une note rejouée au même endroit
- Écran : Clavier, prise sur plusieurs tours de boucle.
- Gestes : jouer la même touche au même endroit à deux tours.
- Vu : la boucle a une note, la carte en dit deux.
- Cause : `noteTaken` (RVM:10064) ajoute toujours ; la note de la prise remplacée au tour suivant reste dans `takeNotes`.
- Acceptation : la carte dit le nombre de notes qui sont vraiment là.
- Test rouge : `Cherche18RythmePrisesTest#theTakeCardCountsTheNotesThereAre`

### C18-rythme-90 (gêne) Clavier MIDI débranché pédale enfoncée : toutes les notes suivantes de la prise restent tenues
- Écran : Clavier, « ● Enregistrer », clavier MIDI branché.
- Gestes : jouer avec la pédale enfoncée, débrancher le clavier (ou perdre le Bluetooth), continuer sur les touches de l'écran.
- Vu : une note courte jouée à l'écran est écrite tenue jusqu'à la fin de la prise (8 pas au lieu d'un).
- Cause : `disconnect()` et `releaseHeld()` (A/midi/MidiViewModel.kt:262-291) lâchent les touches, jamais la pédale ; `sustainDown` reste vrai (RVM, `recordSustain` et `recordNoteOff`).
- Acceptation : clavier débranché, la pédale est lâchée : mes notes suivantes gardent leur longueur.
- Test rouge : `Cherche18RythmeSoupconsTest#aPedalHeldWhenTheKeyboardIsUnpluggedIsLetGo` (témoin vert : `control_unpluggedWithoutThePedal`)

### C18-rythme-91 (gêne) « Accords » après « Arpège » joue encore un arpège
- Écran : Clavier, grille des notes, « Créer ».
- Gestes : toucher « Arpège », puis « Accords » sur la même piste.
- Vu : les notes sont bien des accords, mais on entend toujours un arpège qui monte et descend.
- Cause : `applyArpeggio` (RVM:8105) allume l'arpégiateur de la piste ; `applyProgression` (RVM:8091) remplace les notes et le laisse allumé.
- Acceptation : « Accords » fait entendre des accords.
- Test rouge : `Cherche18RythmeSoupconsTest#chordsMadeAfterAnArpeggioArePlayedAsChords` (témoin vert : `control_chordsMadeFirstArePlayedAsChords`)

### C18-rythme-92 (gêne) « Refaire mes. » jette la plus vieille des huit prises sans le dire
- Écran : Pistes audio, feuille de la piste.
- Gestes : piste qui garde déjà huit prises ; « Refaire mes. » d'une mesure.
- Vu : la plus vieille prise quitte la liste sans un mot ; une prise ordinaire, elle, prévient (« Huit prises gardées… »).
- Cause : `placePunch` (RVM:2790-2835) n'appelle pas `takeForgets`, au contraire de `placeTake` (RVM:2766-2777).
- Acceptation : quand une prise est oubliée, l'appli me le dit, quelle que soit la façon d'enregistrer.
- Test rouge : `Cherche18RythmeSoupconsTest#aRedoneBarThatPushesOutTheOldestTakeSaysSo` (témoin vert : `control_aNinthTakeSaysWhichOneIsForgotten`)

### C18-rythme-93 (détail) Un son nommé « v1.2 kick » s'appelle « v1 »
- Écran : Batterie, « Importer un son » ; pistes audio, « Importer ».
- Gestes : importer un son dont le nom contient un point et n'a pas d'extension (cas des fichiers partagés par certaines applis).
- Vu : la fin du nom est perdue.
- Cause : `PadSamples.nameFrom` (A/rhythm/PadSamples.kt:222) coupe au dernier point, sans regarder si c'est une extension.
- Acceptation : le son garde son nom entier.
- Test rouge : `Cherche18RythmeSoupconsTest#aNameWithADotAndNoExtensionIsKeptWhole` (témoin vert : `control_theExtensionLeaves`)

### C18-rythme-94 (grave) Un son posé pendant que l'appli prépare un kit ou des pads live : les pads déjà prêts restent muets
- Écran : Assistant (pads live préparés en fond), kit du tuto, kits de sons.
- Gestes : pendant la préparation (plusieurs secondes), enregistrer ou importer sur une piste audio, ou mettre un son « au clavier ».
- Vu : les pads finis avant ce geste ont leur nom, mais ni son ni dessin d'onde, jusqu'à un ↶ ou un ↷ (ou la réouverture du projet) ; ▶ ne les ramène pas.
- Cause : `loadTutoKit` (RVM:7903), `fillLivePads` (RVM:8371) et `fillLiveStarter` (RVM:2365) rangent leurs sons un à un sans se dire occupés et n'écrivent le projet qu'à la fin ; entre-temps `padSamples.prune` (RVM:2202, 2248, 2790, 2833, 3066, 5942) ferme tout son absent du projet ; seuls ↶, ↷, « Prises » et « Ramener » une version les rechargent (`reloadMissingSamples`, RVM:2200, 6301, 11260, 11282). `loadPackKit` (RVM:8013) se dit occupé : seuls un son « au clavier », « Prises » ou une prise audio qui s'écrit passent.
- Acceptation : quand le kit est prêt, tous ses pads s'entendent, quoi que j'aie posé pendant ce temps.
- Test rouge : `Cherche18RythmeRemixTest#aSoundPlacedMeanwhileDoesNotSilenceTheKitBeingMade` (témoin vert : `control_theKitMadeAloneIsHeard`) ; joué par le kit du tuto, le même mécanisme pour les pads live est lu, pas joué

### C18-rythme-95 (gêne) Case audio du Live enregistrée au micro : la prise est jetée sans un mot si un autre son se prépare
- Écran : Live, case audio, « Enregistrer ».
- Gestes : enregistrer une case au micro ; pendant ce temps, poser un son de la bibliothèque dans une autre case vide ou sur un pad live (sans quitter le Live : en sortir arrête la prise) ; retoucher la case avant la fin de « Pose du son… ».
- Vu : la case reste vide, rien n'est dit, la prise est perdue.
- Cause : `placeMicTake` (RVM:5791) passe par `audioJob` (RVM:2470) sans `always = true` : occupé, il rend la main sans poser ni prévenir.
- Acceptation : ma prise arrive dans sa case, même si un autre son se prépare.
- Test rouge : `Cherche18RythmeRemixTest#aMicrophoneCellStoppedWhileASoundIsPlacedIsKept` (témoin vert : `control_aMicrophoneCellIsKept`)

### C18-rythme-96 (gêne) Mesure changée (4/4 → 3/4) : une autre prise choisie dans « Prises » n'est plus calée
- Écran : Pistes audio, « Prises ».
- Gestes : piste à deux prises, passer le morceau en 3/4, choisir l'autre prise.
- Vu : elle tourne sur 32 pas au lieu de 24 et glisse contre le reste ; posée plus loin que la première mesure, elle part aussi au milieu d'une mesure.
- Cause : `withBeatsPerBar` (PM/Scenes.kt:572) ne convertit que `clip` ; `previous` et `older` gardent l'ancienne mesure, et `chooseTake` (PM/AudioTracks.kt:317) les remet tels quels.
- Acceptation : toutes les prises de la piste suivent la nouvelle mesure.
- Test rouge : `Cherche18RythmeModelPistesTest#theOtherTakeFollowsTheNewMetre` (témoin vert : `control_thePlayingTakeFollowsTheNewMetre`)

### C18-rythme-97 (gêne) « Dupliquer la piste » oublie où la piste se tait dans le morceau, et ses courbes
- Écran : Mes pistes, menu d'une piste, « Dupliquer ».
- Gestes : mélodie coupée dans l'Intro (ou avec une courbe de volume) ; dupliquer ; ▶ le morceau.
- Vu : la copie joue dans l'Intro et n'a aucune courbe.
- Cause : `duplicateTrack` (PM/Tracks.kt:213) copie la piste, sa tranche et ses notes, jamais `song[].muted` ni `automation`.
- Acceptation : la copie joue, se tait et bouge comme l'original.
- Test rouge : `Cherche18RythmeModelPistesTest#aCopiedTrackIsSilentWhereItsModelIs`, `Cherche18RythmeModelPistesTest#aCopiedTrackKeepsItsCurves`

### C18-rythme-98 (détail) Son envoyé « sur une piste audio » neuve : il faut deux ↶
- Écran : Son généré, « Sur une piste audio ».
- Gestes : aucune piste audio vide, et moins de huit pistes ; envoyer le son ; ↶.
- Vu : le son part, une piste audio vide reste ; un second ↶ l'enlève.
- Cause : `placeOnAudioTrack` (RVM:2450) écrit la piste, puis `putClip` écrit le son : deux pas d'annulation.
- Acceptation : un seul ↶ enlève le son et sa piste.
- Test rouge : `Cherche18RythmeRemixTest#oneUndoRemovesTheSoundAndItsNewTrack`

### C18-rythme-99 (gêne) « Force du coup 5 » reste quand on change de mesure, et règle un coup qu'on ne voit plus
- Écran : Batterie, grille, mode Pro, outil « Force ».
- Gestes : motif de 2 mesures ; toucher le coup 5 de la mesure 1 ; passer à la mesure 2.
- Vu : le curseur « Force du coup 5 » reste sous la grille ; il change le coup de la mesure 1, pas celui qu'on voit.
- Cause : `picked` (A/rhythm/RhythmScreen.kt:800) n'est pas remis à zéro au changement de mesure ; le titre (RhythmScreen.kt:1282, 1293) ne dit que `picked % per + 1`.
- Acceptation : en changeant de mesure, le curseur s'en va jusqu'au prochain coup touché.
- Test rouge : `Cherche18RythmeGrilleTest#theForceOfAHitLeavesWithItsBar` (témoin vert : `control_theForceOfTheHitTouchedIsShown`)

### C18-rythme-100 (détail) « Classique » choisi après « Trap (808) » : le kit s'appelle encore « Studio + 808 »
- Écran : Batterie, « Kit ▾ ».
- Gestes : choisir « Trap (808) », puis « Classique ».
- Vu : les pads sont ceux du kit classique (sauf la 808), le bouton dit « Studio + 808 ».
- Cause : `kitName` (A/rhythm/KitAndPadSheets.kt:73) répond « Studio + 808 » dès qu'un pad porte une 808, sans regarder `kitVersion`.
- Acceptation : après « Classique », le bouton dit « Classique », même si la 808 reste sur son pad ; après « Trap (808) », il dit toujours « Studio + 808 ».
- Test rouge : `Cherche18RythmeGrilleTest#theClassicKitAfterTheTrapOneIsNamedClassic` (témoin vert : `control_theClassicKitIsNamedClassic`)

### C18-rythme-101 (détail) « Faire un kit avec la batterie » annonce « tes pas le jouent déjà » devant une grille vide
- Écran : Remix, piste batterie de la chanson séparée.
- Gestes : projet sans aucun coup ; « Faire un kit avec la batterie ».
- Vu : « Kit … sur les pads 1, 2 : tes pas le jouent déjà. » alors que rien ne joue.
- Cause : `drumsToKit` (RVM:7190) dit toujours la même phrase, sans regarder si ces pads ont des coups.
- Acceptation : sans coup sur ces pads, l'appli me dit où en poser.
- Test rouge : `Cherche18RythmeRemixTest#aKitMadeWithAnEmptyGridDoesNotSayTheStepsPlayIt` (témoin vert : `control_aKitMadeWithStepsSaysTheyPlayIt`)

### C18-rythme-102 (détail) « La basse de … en 1 notes »
- Écran : Remix, « Rejouer la basse en notes » (et la voix, et l'Acid).
- Gestes : chanson dont la basse tient une seule note sur la partie.
- Vu : « en 1 notes ».
- Cause : `stemToNotes` (RVM:7254, 7280-7281) écrit par `tr`, pas par `trCount`.
- Acceptation : l'appli écrit « 1 note ».
- Test rouge : `Cherche18RythmeRemixTest#aBassOfOneNoteIsSingular`

### C18-rythme-103 (détail) Hauteur d'un pad : « +1 demi-tons »
- Écran : Batterie, « Son du pad », « Régler ».
- Gestes : monter la hauteur d'un demi-ton.
- Vu : « +1 demi-tons ».
- Cause : A/rhythm/RhythmScreen.kt:1718 écrit toujours le pluriel.
- Acceptation : l'appli écrit « +1 demi-ton ».
- Test rouge : `Cherche18RythmeGrilleTest#oneSemitoneIsSingular` (témoin vert : `control_twoSemitonesArePlural`)

### C18-rythme-104 (gêne) « Trop d'instruments à la fois… Retire un instrument d'une autre piste » : je le retire, l'instrument refusé reste muet, et le message revient
- Écran : Mes pistes, « Instruments réels » (gros instruments, près des 200 Mo).
- Gestes : plusieurs pistes ou couches avec de gros instruments différents (rare : il en faut environ cinq des plus lourds) ; choisir un instrument de trop ; lire le message ; supprimer une autre piste, ou la remettre sur le synthé.
- Vu : piste supprimée : le même message revient ; piste remise sur le synthé : rien n'est dit. Dans les deux cas l'instrument voulu garde son son de synthé jusqu'à ce qu'on le choisisse à nouveau.
- Cause : `removeTrack` (RVM:1264) et `removeFirstTrack` (RVM:1282-1290, lu) rechargent les instruments sans avoir libéré celui de la piste supprimée (`releaseUnusedMulti` jamais appelé ; `loadMultiBanks` RVM:3307 le compte encore) ; `selectSynthEngine` (RVM:3221), `use808` (RVM:3389) et `applySynthPreset` (RVM:9773) libèrent sans relancer `loadMultiBanks`. Le test atteint la limite avec des instruments factices de 120 Mo.
- Acceptation : quand je retire un instrument comme le message le demande, l'instrument refusé se met à jouer et le message ne revient pas.
- Test rouge : `Cherche18RythmeInstrumentsTest#theOtherTrackDeletedTheRefusedInstrumentPlays`, `Cherche18RythmeInstrumentsTest#theOtherTrackBackOnTheSynthTheRefusedInstrumentPlays` (témoin vert : `Cherche18RythmeInstrumentsTest#control_roomMadeThenTheInstrumentChosenAgainPlays`)

### C18-rythme-105 (gêne) « Mettre … dans mon projet » en prenant le tempo de la chanson laisse les boucles du projet à l'ancien tempo
- Écran : Remix, « Mettre … dans mon projet » ; Pistes audio et cases du Live.
- Gestes : projet avec une boucle qui suit le tempo ; mettre la chanson dans le projet en prenant son tempo ; ▶.
- Vu : le tempo affiché change, la batterie aussi ; la boucle garde l'ancienne vitesse et se décale, jusqu'à une autre modification qui la renvoie.
- Cause : `useSong` (RVM:6876-6879) envoie le tempo à la main et oublie `pushAudio()` et `pushLive()`, que `pushTempo` (RVM:11128) fait.
- Acceptation : quand le projet prend le tempo de la chanson, mes boucles le prennent aussi.
- Test rouge : `Cherche18RythmePartiesTest#theSongsTempoTakenMovesTheLoopsToo` (témoin vert : `Cherche18RythmePartiesTest#control_theTempoTypedMovesTheLoops`)

### C18-rythme-106 (gêne) « Enregistrer » des Courbes n'enregistre ni les réglages rapides, ni le pad XY, ni les réglages du synthé, sans le dire
- Écran : Mix, carte « Courbes ».
- Gestes : « Enregistrer », ▶, tourner un réglage rapide (ou un réglage du synthé).
- Vu : rien ne s'écrit et rien n'est dit, alors que la carte promet « bouge un réglage : il s'enregistre pas à pas sur la boucle ». Les réglages du synthé ont pourtant une courbe (appui long, « Automatiser »).
- Cause : `recordAutomation` (RVM:6469) n'est appelé ni par `setMacros` (RVM:9245), ni par `setSynthParam` (RVM:9760), ni par `setPlaitsParam` (RVM:3416 ; lu, pas joué).
- Acceptation : quand « Enregistrer » est allumé, un réglage rapide ou un réglage du synthé que je bouge s'écrit sur sa courbe, ou l'appli me dit qu'il ne s'enregistre pas.
- Test rouge : `Cherche18RythmePartiesTest#aQuickKnobTurnedIsRecorded`, `Cherche18RythmePartiesTest#aSynthKnobTurnedIsRecorded` (témoin vert : `Cherche18RythmePartiesTest#control_aPanTurnedIsRecorded`)

### C18-rythme-107 (gêne) La piste ajoutée après la suppression de la première est muette là où l'ancienne l'était
- Écran : Mes pistes ; frise du morceau.
- Gestes : couper la première piste dans une partie du morceau ; « Supprimer la piste » ; « Ajouter une piste » ; écrire des notes ; ▶ le morceau.
- Vu : la piste neuve se tait dans cette partie, sans que personne l'ait demandé.
- Cause : `removeFirstTrack` (PM/Tracks.kt:168-179) ne vide pas `song[].muted`, `play` et `from` pour `inst:0` ; `intoFirstTrack` (Tracks.kt:197) y met la piste neuve.
- Acceptation : une piste que je viens d'ajouter s'entend dans tout le morceau.
- Test rouge : `Cherche18RythmePartiesTest#theTrackAddedAfterTheFirstIsDeletedIsHeardEverywhere`

### C18-rythme-108 (gêne) Dupliquer une partie oublie son passage de la chanson
- Écran : Live et parties, « Dupliquer » / « + Copie ».
- Gestes : mettre un passage de la chanson dans la case Remix de la partie A ; dupliquer A ; ▶.
- Vu : la batterie et les notes suivent, le passage non : la copie joue la chanson entière, et sa case du Live est dite vide.
- Cause : `copySceneTo` (PM/Scenes.kt, vers 394-408) ne copie pas `remix.cells` ; déplacer une partie, lui, l'emmène (RVM:3744, 3773).
- Acceptation : la copie d'une partie joue le même passage de la chanson que l'original.
- Test rouge : `Cherche18RythmePartiesTest#aPartCopiedKeepsItsPassage`

### C18-rythme-109 (détail) Annuler une partie copiée dit « Annulé : les accords »
- Écran : Partout, « ↶ Annuler » en mode simple.
- Gestes : « Dupliquer » une partie ; ↶.
- Vu : « Annulé : les accords », alors qu'aucun accord n'a changé.
- Cause : `undoneWhat` (RVM:13127) compare les listes d'accords des parties avant leur nombre : des listes de tailles différentes ne sont jamais égales.
- Acceptation : le message d'annulation nomme ce qui a vraiment été annulé : la structure du morceau.
- Test rouge : `Cherche18RythmePartiesTest#theUndoOfACopiedPartDoesNotSayChords` (témoin vert : `Cherche18RythmePartiesTest#control_theUndoOfAHitSaysTheDrums`)

### C18-rythme-110 (détail) Le Live écrit « inst:0 » au lieu du nom de la première piste
- Écran : Live, haut-parleur d'une colonne.
- Gestes : couper « Synthé » dans Mix ; toucher le haut-parleur de sa colonne dans le Live.
- Vu : « « inst:0 » était coupé dans Mix : il joue de nouveau. »
- Cause : `liveColumnName` (RVM:4793-4799) cherche la première piste dans `p.tracks`, où elle n'est jamais, et rend la clé brute.
- Acceptation : le message dit le nom de ma piste.
- Test rouge : `Cherche18RythmePartiesTest#theFirstTrackGivenBackIsNamed` (témoin vert : `Cherche18RythmePartiesTest#control_theDrumsGivenBackAreNamed`)

### C18-rythme-111 (détail) Une courbe « Sur toute la partie » garde son ancienne longueur quand la mesure change
- Écran : Mix, carte « Courbes » ; réglage de la mesure.
- Gestes : partie de 4 mesures en 4/4 avec une courbe « Sur toute la partie » ; passer en 3/4.
- Vu : la partie dure 48 pas, la courbe 64 : quand la partie tourne en boucle, elle glisse un peu plus à chaque tour ; jouée une fois, elle est coupée avant sa fin.
- Cause : `withBeatsPerBar` (PM/Scenes.kt:529) convertit batterie, notes, 303 et sons, pas `AutomationLane.loopSteps` (Automation.kt:200).
- Acceptation : après un changement de mesure, la courbe dure toujours toute la partie.
- Test rouge : `Cherche18RythmeModelPistesTest#aCurveOverTheWholePartFollowsTheNewMetre` (témoin vert : `Cherche18RythmeModelPistesTest#control_theMelodyFollowsTheNewMetre`)

### C18-rythme-112 (gêne) « Rejouer la basse en notes » tombe à côté des temps quand la chanson commence par un blanc
- Écran : Remix, chanson séparée ; « Rejouer la basse en notes », « Rejouer la voix en notes ».
- Gestes : une chanson dont le premier temps est à une demi-seconde (blanc ou souffle au début), séparée ; toucher « Rejouer la basse en notes ».
- Vu : la basse joue le premier temps de chaque mesure ; ses notes sont écrites quatre pas plus loin (à 120 BPM), à côté de la batterie, à chaque mesure.
- Cause : `stemToNotes` (RVM:7234-7241) ajoute le premier temps à `partStart` puis n'en garde que la mesure entière ; `stemBarLevels` (RVM:7298) compte les mesures depuis la première seconde du fichier, pas depuis le premier temps.
- Acceptation : les notes tirées de la basse ou de la voix tombent sur les temps de la chanson, même si elle commence par un blanc.
- Test rouge : `Cherche18RythmePisteTest#theBassInNotesFallsOnTheSongsBeats` (témoin vert : `Cherche18RythmePisteTest#control_theBassOfASongStartingAtOnceFallsOnItsBeats`)

### C18-rythme-113 (gêne) « Vider » une piste gelée efface ses notes sans un mot, alors qu'on l'entend toujours
- Écran : Instruments, barre de la piste, « Vider dans la partie A ».
- Gestes : en mode complet, avec un morceau : menu de la piste, « Geler la piste », puis « Vider dans la partie A ».
- Vu : les notes disparaissent, aucun message ; dans le morceau, le son gelé continue de jouer, alors que la partie jouée seule se tait. Dans la grille de notes, le même geste est refusé avec « Piste gelée : « Dégeler » pour modifier ses notes. ».
- Cause : `clearTrackNotes` (RVM:8283) n'a pas la garde `Freeze.isFrozen` de `editNotes` (RVM:8221).
- Acceptation : vider une piste gelée est refusé avec le même message que dans la grille de notes.
- Test rouge : `Cherche18RythmePisteTest#aFrozenTrackIsNotEmptiedInSilence` (témoin vert : `Cherche18RythmePisteTest#control_aTrackIsEmptied`)

### C18-rythme-114 (gêne) « Refaire » une prise efface aussi les courbes dessinées depuis
- Écran : 303, prise avec un bouton tourné ; Mix, carte « Courbes ».
- Gestes : enregistrer une prise de 303 en tournant un bouton, ajouter ensuite une courbe sur un autre réglage, puis « Refaire ».
- Vu : la courbe de la prise part, et celle dessinée après part avec elle.
- Cause : `removeTake` (RVM:10032) remet toute la liste des courbes d'avant la prise au lieu d'enlever seulement ce que la prise a écrit.
- Acceptation : « Refaire » n'enlève que ce que la prise a enregistré ; une courbe dessinée depuis reste.
- Test rouge : `Cherche18RythmePisteTest#aCurveDrawnAfterATakeSurvivesRefaire` (la première moitié du test, la courbe de la prise partie, passe)

### C18-rythme-115 (détail) L'arpégiateur reste allumé à l'écran mais ne joue plus après « Annuler »
- Écran : Instruments, puce « Arpège ».
- Gestes : ajouter une piste, allumer l'arpégiateur, puis « Annuler » jusqu'à ce que la piste parte : la première piste est choisie.
- Vu : l'arpégiateur est toujours montré allumé, mais les notes tenues ne s'arpègent plus ; choisir la première piste à la main, lui, marche.
- Cause : `pushTracks` (RVM:1322-1325) change la piste jouée sans passer par `movePlay` (RVM:2948), qui renvoie l'arpégiateur au moteur.
- Acceptation : quand « Annuler » fait changer de piste, l'arpégiateur montré allumé joue sur la nouvelle.
- Test rouge : `Cherche18RythmePisteTest#theArpeggiatorShownOnPlaysAfterTheTrackIsUndone` (témoin vert : `Cherche18RythmePisteTest#control_theArpeggiatorFollowsTheTrackChosen`)

### C18-rythme-116 (gêne) ▶ depuis une partie de la chanson part avec un réglage faux quand une courbe dure toute la partie
- Écran : Chanson, ▶ depuis une partie ; carte « Courbes », « Sur toute la partie ».
- Gestes : batterie d'une mesure, mélodie de quatre ; courbe de volume « Sur toute la partie », un point bas au deuxième temps (rien sur le premier) et un point haut à la fin ; deux parties dans la chanson ; ▶ depuis la deuxième.
- Vu : la deuxième partie commence au point bas ; en jouant depuis le début, elle commence au point haut, jusqu'au premier point de la courbe.
- Cause : `automationBefore` (PM/Automation.kt:356) lit la courbe sur la longueur de la batterie et ignore `loopSteps`.
- Acceptation : ▶ depuis une partie donne le même son que la chanson jouée depuis le début, courbes comprises.
- Test rouge : `Cherche18RythmeModelPartiesTest#partTwoStartsWhereAWholePartCurveEnds` (témoin vert : `Cherche18RythmeModelPartiesTest#control_partTwoStartsWhereAOneBarCurveEnds`)

### C18-rythme-117 (gêne) « Écouter seule » une piste qui ne joue pas dans la partie montrée : silence
- Écran : Mode simple, « Mes pistes », « Écouter seule ».
- Gestes : deux parties, la mélodie n'a de notes que dans la deuxième, la première est montrée ; toucher « Écouter seule » sur la mélodie.
- Vu : la première partie tourne en silence ; pour un pad, l'appli va bien chercher la partie où il joue.
- Cause : `AloneTarget.sceneIn` (A/rhythm/AloneListen.kt:54) regarde les coups d'un pad, mais pour une piste seulement si elle est coupée dans la chanson, jamais si elle a des notes ; `docs/DECISIONS.md:777` veut « la première où le son joue ».
- Acceptation : « Écouter seule » fait entendre la piste dans la partie montrée si elle y a des notes, sinon dans la première où elle en a.
- Tests rouges : `Cherche18RythmeSeulTest#aMelodyHeardAloneLoopsThePartWhereItPlays`, `Cherche18RythmeSeulTest#aMelodyOfASongHeardAloneLoopsThePartWhereItPlays` (témoin vert : `Cherche18RythmeSeulTest#control_aMelodyOfThePartShownLoopsThere`)

### C18-rythme-118 (détail) Une partie vidée qui avait des accords écrits ne compte jamais comme vide
- Écran : Structure, « Briques », « Vider » ; « Accords du morceau ».
- Gestes : changer les accords du morceau et appliquer, « Dupliquer » une de ses briques, puis « Vider » la copie.
- Vu : plus aucune note, mais le bouton reste « Vider », toujours allumé et sans effet, au lieu de « Supprimer » : la partie ne peut plus être enlevée.
- Cause : `clearCurrentScene` (PM/Scenes.kt:413) laisse `chords`, que `Scene.isEmpty` (Scenes.kt:39) exige vide ; `removeEmptyScene` refuse donc.
- Acceptation : après « Vider », la partie est vide, accords compris, et peut être supprimée.
- Test rouge : `Cherche18RythmeModelPartiesTest#aPartWithChordsIsEmptyOnceEmptied` (témoin vert : `Cherche18RythmeModelPartiesTest#control_aPartWithoutChordsIsEmptyOnceEmptied`)

### C18-rythme-119 (gêne) « Accords du morceau » sur une partie de 2 mesures en 3/4 ou 5/4 : une mélodie d’une mesure reste sur le premier accord
- Écran : Structure, « Accords du morceau ».
- Gestes : morceau en 3/4, partie de deux mesures, mélodie en boucle d'une mesure ; choisir une suite qui change d'accord à chaque mesure ; « Appliquer ».
- Vu : la feuille montre les nouveaux accords et l'appli dit que c'est fait, mais la mélodie joue l'accord de la première mesure partout ; en 4/4, et sur la 303, tout suit.
- Cause : `canWriteOut` (PM/ChordTrack.kt:225) demande `sceneSteps % 16 == 0`, donc des mesures de 4 temps ; sa jumelle `reharmonizedAcid` (ligne 265) n'a pas cette condition.
- Acceptation : à 3 ou 5 temps comme à 4, chaque mesure de la mélodie suit l'accord affiché.
- Test rouge : `Cherche18RythmeModelTracesTest#aOneBarMelodyFollowsTheChordsInThreeFour` (témoin 4/4 vert : `#aOneBarMelodyFollowsTheChordsInFourFour`).

### C18-rythme-120 (gêne) Un rythme 4/4 passé en 3/4 puis mis sur 2 mesures : la deuxième mesure est presque vide
- Écran : Rythme, mesure et nombre de mesures.
- Gestes : rythme d'une mesure en 4/4, un kick à chaque temps ; passer en 3/4 ; toucher « 2 mesures ».
- Vu : la deuxième mesure ne contient que le coup de l'ancien quatrième temps, sur tous les pads ; sans ce coup, la première mesure se répète.
- Cause : `withBeatsPerBar` (PM/Scenes.kt:529-538) garde exprès les coups au-delà de la fin ; `withSteps` (PM/Project.kt:309-313) les prend pour une vraie deuxième mesure.
- Acceptation : en 3/4, passer à 2 mesures répète la valse ; revenir à 4/4 rend toujours l'ancien quatrième temps.
- Test rouge : `Cherche18RythmeModelTracesTest#aFourFourBeatTriedInThreeFourThenMadeTwoBarsRepeats` (témoin vert : `#aWaltzMadeTwoBarsRepeats`).

### C18-rythme-121 (détail) Un bouton MIDI appris sur une piste supprimée règle la piste ajoutée après
- Écran : MIDI, réglages appris ; pistes.
- Gestes : apprendre un bouton du clavier sur le volume d'une piste ; supprimer cette piste ; ajouter une autre piste ; tourner le bouton.
- Vu : le bouton change le volume de la nouvelle piste, à qui on n'a rien appris.
- Cause : `removeInstrumentTrack` (PM/Tracks.kt:152-161) et `removeFirstTrack` (168) enlèvent courbes et son gelé, jamais `midiMap` ; la nouvelle piste reprend le même numéro.
- Acceptation : supprimer une piste oublie les boutons appris dessus ; « Annuler » les rend.
- Test rouge : `Cherche18RythmeModelTracesTest#aKnobLearnedOnADeletedTrackDoesNotMoveTheNextOne`.

### C18-rythme-122 (détail) « Tout à zéro » met une piste ajoutée au niveau d'une piste supprimée
- Écran : Mix en Mode simple, « ↺ Tout à zéro ».
- Gestes : morceau de l'assistant ; supprimer une piste qu'il avait mise bas ; ajouter une piste ; « Tout à zéro ».
- Vu : la piste ajoutée tombe au niveau de l'ancienne au lieu de revenir au sien.
- Cause : `removeInstrumentTrack` (PM/Tracks.kt:152-161) remet la tranche à neuf mais laisse son `startVolumes` ; `resetMixLevels` (RVM:8994) le relit.
- Acceptation : après « Tout à zéro », une piste ajoutée à la place d’une piste supprimée est à 0 dB, jamais au niveau de l’ancienne.
- Test rouge : `Cherche18RythmeModelTracesTest#aNewTrackDoesNotTakeTheDeletedOnesStartVolume`.

### C18-rythme-123 (gêne) Supprimer ou vider la piste gelée pendant le morceau laisse l’instrument muet
- Écran : Pistes audio, piste « ❄ » d’un instrument gelé.
- Gestes : geler un instrument ; lancer le morceau ; « Supprimer la piste » (ou « Vider la piste ») sur la piste gelée pendant la lecture.
- Vu : l’instrument ne revient ni dans la partie en cours ni dans la suivante, déjà préparée ; il faut arrêter puis relancer.
- Cause : `removeAudioTrack` (RVM:2063) et `clearAudioClip` (RVM:2238) ne renvoient pas les notes, alors que `pushPart` (RVM:4393) les retire tant que l’instrument est gelé ; « Dégeler » (`unfreezeTrack`, RVM:11745) les renvoie.
- Acceptation : supprimer ou vider la piste gelée rend aussitôt ses notes à l’instrument, dans la partie en cours comme dans la suivante.
- Tests rouges : `Cherche18RythmeSilenceTest#deletingTheFrozenTrackInTheSongGivesTheNotesBack`, `Cherche18RythmeSilenceTest#emptyingTheFrozenTrackInTheSongGivesTheNotesBack` (témoin vert : `Cherche18RythmeSilenceTest#control_unfreezingInTheSongGivesTheNotesBack`)

### C18-rythme-124 (gêne) « Écouter seule » une prise posée sur le morceau : silence total
- Écran : Mode simple, « Mes pistes », « Écouter seule » ; ou Pistes audio, les prises d’une piste qui en a plusieurs.
- Gestes : un morceau fait, une prise enregistrée dessus (posée sur le morceau d’office) ; toucher « Écouter seule » sur cette prise.
- Vu : la lecture tourne sans aucun son.
- Cause : `toggleAlone` (RVM:10720) lance la partie hors du morceau (`aloneSongStep`, RVM:10626), et une prise posée sur le morceau se tait hors de lui (PM/AudioTracks.kt:300-304).
- Acceptation : « Écouter seule » fait entendre la prise, qu’elle soit posée sur le morceau ou sur une partie.
- Test rouge : `Cherche18RythmeSilenceTest#aSongsTakeIsHeardAlone` (témoin vert : `Cherche18RythmeSilenceTest#control_aPartsTakeIsHeardAlone`)

### C18-rythme-125 (gêne) Supprimer la piste écoutée seule laisse tout muet, et le bouton pour en sortir part avec elle
- Écran : Mode simple, « Mes pistes ».
- Gestes : « Écouter seule » sur une piste, puis « Supprimer la piste » sur la même.
- Vu : la lecture tourne en silence ; le ■ de la ligne a disparu, il faut penser au ■ du haut ou quitter la page.
- Cause : `removeTrack` (RVM:1264), `removeFirstTrack` (RVM:1282), `removeAcidLine` (RVM:1302) et `removeAudioTrack` (RVM:2063) ne regardent jamais l’écoute seule en cours ; `applyAlone` (RVM:10806) isole alors une tranche vide.
- Acceptation : supprimer la piste écoutée seule arrête l’écoute seule : les autres sons reviennent.
- Test rouge : `Cherche18RythmeSilenceTest#deletingTheTrackHeardAloneGivesTheOthersBack`

### C18-rythme-126 (gêne) Un deuxième son écouté seul reste sur la partie du premier, même s’il n’y joue pas
- Écran : Mode simple, Batterie, « Ses sons, un par un », « Écouter seul ».
- Gestes : kick dans la première partie, clap dans la deuxième seulement ; « Écouter seul » sur le kick, puis, sans arrêter, sur le clap.
- Vu : silence : la première partie continue ; le même geste après un arrêt va bien à la deuxième.
- Cause : `toggleAlone` (RVM:10727-10733) sort avant de chercher la partie (`sceneIn`, RVM:10737).
- Acceptation : passer d’un son écouté seul à un autre fait toujours entendre le nouveau, dans une partie où il joue.
- Test rouge : `Cherche18RythmeSilenceTest#theClapAloneAfterTheKickGoesToItsPart` (témoin vert : `Cherche18RythmeSilenceTest#control_theClapAloneGoesToItsPart`)

### C18-rythme-127 (détail) « + Partie neuve » peut prendre une partie qu’une piste joue ailleurs dans le morceau
- Écran : Structure, « + Partie neuve », « Dupliquer ».
- Gestes : sur la frise, faire jouer à une piste une partie vide (ou vider ensuite la partie qu’elle joue) ; ajouter une partie neuve.
- Vu : la partie neuve prend cette place : ce qu’on y écrit s’entend aussi là où la piste la jouait.
- Cause : `firstEmptyScene` (PM/Scenes.kt:436) ignore les parties jouées par `play`, que `scenesInUse` (PM/Scenes.kt:382-383) compte.
- Acceptation : une partie neuve n’est jamais une partie déjà jouée quelque part dans le morceau.
- Test rouge : `Cherche18RythmeModelTracesTest#aNewPartIsNotOneATrackPlaysElsewhereInTheSong`

### C18-rythme-128 (gêne) Un son gardé dont on tourne « Coupure » ne peut plus se garder, et se perd sans question
- Écran : Sons d’une piste synthé, « Garder ce son », « Favoris ».
- Gestes : garder un son ; tourner « Coupure » du sombre au brillant ; « Garder ce son » sous un autre nom, ou toucher le son gardé.
- Vu : « Ce son est déjà dans tes favoris », rien n’est gardé ; toucher le son gardé écrase le réglage sans « Remplacer ? ». Avec « Résonance », tout marche.
- Cause : `keptSynthName` (RVM:1510) demande à `SoundLibrary.synthNameOf`, dont le dernier essai ignore la coupure (PM/SoundLibrary.kt:205), tolérance faite pour les sons de la bibliothèque.
- Acceptation : un son gardé dont on change « Coupure » est un autre son : il se garde à côté, et l’appli demande avant de l’écraser.
- Tests rouges : `Cherche18RythmeGardesTest#aSoundTurnedBrightIsKeptBesideTheDarkOne`, `Cherche18RythmeGardesTest#aKeptSoundOverANewCutOffAsksFirst` (témoins verts : `Cherche18RythmeGardesTest#control_aSoundWithAnotherResonanceIsKeptBesideTheFirst`, `Cherche18RythmeGardesTest#control_aKeptSoundOverAnotherResonanceAsksFirst`)

### C18-rythme-129 (gêne) « Garder ce son » sur un piano ou une 808 garde un autre son
- Écran : Sons d’une piste, « Garder ce son ».
- Gestes : piste sur un vrai piano (ou la 808) ; « Garder ce son ».
- Vu : « Son gardé dans tes favoris » ; mais c’est le synthé de secours, caché, qui est gardé : posé ailleurs, ce n’est plus un piano.
- Cause : `keepSynthSound` (RVM:1553) ne regarde pas ce que joue la piste, alors que `saveFavoriteOf` (RVM:1493) le refuse et le dit ; A/ui/AppRoot.kt:5276-5292 offre le bouton.
- Acceptation : sur un piano, une 808 ou un instrument échantillonné, « Garder ce son » dit que ce son ne se garde pas, et ne garde rien d’autre à sa place.
- Tests rouges : `Cherche18RythmeGardesTest#keepingAPianoNeverKeepsAnotherSound`, `Cherche18RythmeGardesTest#keepingAn808NeverKeepsAnotherSound`

### C18-rythme-130 (gêne) Mémoire pleine : « Son gardé dans tes favoris », et il n’y est plus au lancement suivant
- Écran : Sons, « Garder ce son ».
- Gestes : téléphone plein ; « Garder ce son » ; fermer et rouvrir l’appli.
- Vu : l’appli dit que le son est gardé ; il a disparu. Renommer et supprimer passent par le même chemin.
- Cause : `editFavorites` (RVM:10266) ne met l’échec d’écriture que dans le journal.
- Acceptation : quand un son n’a pas pu être écrit, l’appli le dit au lieu de le dire gardé.
- Test rouge : `Cherche18RythmeGardesTest#aSoundThatCouldNotBeWrittenIsNotSaidKept` (témoin vert : `Cherche18RythmeGardesTest#control_aKeptSoundIsThereAtTheNextLaunch`)

### C18-rythme-131 (détail) Un son Plaits gardé ne s’entend pas quand on le touche
- Écran : Sons d’une piste Plaits, « Favoris ».
- Gestes : à l’arrêt, toucher un son Plaits gardé.
- Vu : le son change en silence ; un son de la bibliothèque, lui, se fait entendre.
- Cause : `applyPlaitsFavorite` (RVM:1732) ne joue pas la note d’essai d’`applyPlaits` (RVM:10336).
- Acceptation : à l’arrêt, toucher un son Plaits gardé le fait entendre, comme les autres.
- Test rouge : `Cherche18RythmeGardesTest#aKeptPlaitsSoundIsHeardWhenTouched` (témoin vert : `Cherche18RythmeGardesTest#control_aPlaitsSoundOfTheLibraryIsHeardWhenTouched`)

### C18-rythme-132 (détail) La croix ✕ d’un favori ne fait rien dans le choix du son d’une couche
- Écran : Fiche de la piste, « Couches », « Favoris ».
- Gestes : un son gardé ; ajouter une couche ; ouvrir « Favoris » ; toucher ✕.
- Vu : rien ne se passe.
- Cause : A/guide/TrackSheet.kt:765-776 ne donne pas `deleteFavorite`, mais A/sounds/SoundBrowser.kt:148 montre toujours la croix.
- Acceptation : la croix retire le favori, ou n’est pas montrée.
- Test rouge : `Cherche18RythmeCouchesTest#theCrossOfAFavouriteInTheLayerPickerRemovesIt`

### C18-rythme-133 (détail) Passer une piste sur la 808 lui laisse le nom de l’ancien son
- Écran : Sons d’une piste, « 808 ».
- Gestes : piste nommée par l’appli d’après son son (« Basse ronde ») ; choisir « 808 ».
- Vu : la piste joue la 808 mais s’appelle toujours « Basse ronde » ; avec un piano, le nom suit.
- Cause : `use808` (RVM:3389) ne passe pas par `followingName` (RVM:557), comme `useMultiInstrument` le fait ; même oubli dans `useAsTrackSound` (RVM:3030, un son « au clavier ») et `selectInstrument` (RVM:7721, un instrument General MIDI).
- Acceptation : une piste nommée par l’appli prend le nom de son nouveau son, 808 comprise.
- Tests rouges : `Cherche18RythmeGardesTest#aTrackPutOnThe808LosesTheOldSoundsName`, `Cherche18RythmePisteGeleeTest#aTrackPutOnASampledSoundLosesTheOldSoundsName`, `Cherche18RythmePisteGeleeTest#aTrackPutOnAGeneralMidiSoundLosesTheOldSoundsName` (témoin vert : `Cherche18RythmeGardesTest#control_aTrackPutOnAPianoTakesItsName`)

### C18-rythme-134 (détail) Un instrument téléchargé mais illisible joue le synthé sans un mot
- Écran : Sons d’une piste, vrais instruments.
- Gestes : choisir un instrument dont les fichiers sont abîmés.
- Vu : la piste joue son synthé de secours, rien ne l’explique.
- Cause : l’échec de lecture va seulement au journal, puis `if (bank == null) return@launch` (RVM:3326) ; le manque de place, lui, est dit.
- Acceptation : quand un instrument ne peut pas être lu, l’appli le dit et propose de le reprendre.
- Test rouge : `Cherche18RythmeInstrumentsTest#anInstrumentThatCannotBeReadIsSaid`

### C18-rythme-135 (gêne) « Annuler » sur « Son renommé » ramène un autre son, supprimé avant
- Écran : Sons, « Favoris ».
- Gestes : supprimer le son gardé « A » ; sans fermer le message, renommer « B » en « C » ; « Annuler ».
- Vu : « C » reste renommé, et « A » revient.
- Cause : `favoritesDelete` n’est effacé que par `dismissNotice` (RVM:562) et `undoFavoriteDelete` ; `renameKept` (RVM:1585) change le message sans y toucher.
- Acceptation : « Annuler » défait ce que dit le message où il se trouve.
- Test rouge : `Cherche18RythmeGardesTest#undoOnARenamingUndoesTheRenaming` (témoin vert : `Cherche18RythmeGardesTest#control_aRenamingAloneHasNoUndo`)

### C18-rythme-136 (détail) Le 33e bouton MIDI associé est oublié sans un mot
- Écran : Page MIDI, « Associer un bouton ».
- Gestes : 32 réglages déjà associés ; en associer un de plus.
- Vu : « Tourne maintenant le bouton » disparaît comme en cas de succès ; rien n’est associé.
- Cause : `midiControl` (RVM:2982) ajoute le lien à la fin puis coupe la liste à 32 (`MidiMapping.MAX`).
- Acceptation : au-delà de 32 boutons, l’appli dit qu’il faut en retirer un.
- Test rouge : `Cherche18RythmeGardesTest#theThirtyThirdKnobIsLinkedOrSaidRefused` (témoin vert : `Cherche18RythmeGardesTest#control_theThirtySecondKnobIsLinked`)

### C18-rythme-137 (gêne) La première des huit pistes supprimée, « Ajouter une piste » refuse encore
- Écran : Instruments, « Ajouter une piste ».
- Gestes : huit pistes ; supprimer la première ; « Ajouter une piste ».
- Vu : « Huit pistes d'instruments au maximum : supprime-en une pour en ajouter une autre. », alors qu'on vient d'en supprimer une ; supprimer n'importe quelle autre piste marche.
- Cause : `addTrack` (PM/Tracks.kt:131) rend rien quand les places 1 à 7 sont prises, et la réutilisation de la première place (`firstTrackDeleted`, RVM:1206 et 1229) n'est regardée qu'après ; même ordre à RVM:7259 et 7414 et dans A/remix/StemBoardRouter.kt:269 ; « Dupliquer » (RVM:1250) et « Ma mélodie » (RVM:1159) refusent pareil.
- Acceptation : après avoir supprimé une piste, n'importe laquelle des huit, on peut en ajouter une.
- Test rouge : `Cherche18RythmeJumeauxTest#aTrackIsAddedAfterTheFirstOfEightIsDeleted` (témoin vert : `#control_aTrackIsAddedAfterAnotherOfEightIsDeleted`).

### C18-rythme-138 (gêne) « Ou le son d'un pad de batterie » pose le fichier entier sur le pad du Live
- Écran : Live, réglages d'un pad vide.
- Gestes : un pad de batterie qui joue une tranche d'une boucle ; pad du Live, choisir ce pad de batterie.
- Vu : le pad du Live joue la boucle entière, pas la tranche ; « Jouer au clavier » et « Garder ce son » du même pad donnent bien la tranche.
- Cause : `liveFromDrumPad` (RVM:1112) ne copie que le fichier et le nom ; ses jumelles `padToKeyboard` (RVM:3083) et `keepPadInLibrary` (RVM:3111) coupent du début à la fin réglés.
- Acceptation : le pad du Live joue ce que joue le pad de batterie : même début, même fin, à l'envers s'il l'est (un fichier coupé, comme ses deux jumelles).
- Test rouge : `Cherche18RythmeJumeauxTest#aCutPadGoesToTheLiveCut` (témoin vert : `#control_aWholePadGoesToTheLiveWhole`).

### C18-rythme-139 (grave) Ajouter une piste sur une partie longue allonge les parties courtes dès qu’on les regarde
- Écran : Instruments, puis le morceau.
- Gestes : partie A longue de 8 mesures par une mélodie (pas seulement par la batterie ou la 303), partie B d’une mesure ; sur A, « + Piste » sans rien écrire ; toucher B, ou lancer le morceau avec « Suivre » allumé (d’origine).
- Vu : B dure 8 mesures au lieu d’une ; le morceau, puis l’export, s’allongent d’autant et c’est gardé dans le projet, sans aucune retouche ni pas à « Annuler ».
- Cause : `addTrack` (PM/Tracks.kt:134) donne à la piste vide la plus longue longueur ; `showing` (PM/Scenes.kt:297) fait hériter cette longueur à la partie montrée, qui n'a pas la piste, puis l'écrit ; la lecture passe par là aussi (`onSceneSwapped`, RVM:4505). Première « Ma mélodie » du Mode simple (PM/SimpleMelody.kt:28) : la même longueur est écrite partout d'un coup.
- Acceptation : ajouter une piste ne change la longueur d'aucune partie, ni tout de suite ni en écoutant.
- Test rouge : `Cherche18RythmeModelParcoursTest#aShortPartStaysShortOnceATrackWasAddedOnALongOne` (témoin vert : `#control_aShortPartStaysShortWhenLookedAt`).

### C18-rythme-140 (gêne) Mesure changée pendant le morceau : la partie suivante joue encore dans l’ancienne
- Écran : Réglages du morceau, « Suivre » éteint.
- Gestes : lancer le morceau, « Suivre » éteint ; pendant la première partie, passer de 4/4 à 3/4.
- Vu : la partie suivante joue tout son tour avec ses boucles de 16 pas sous un métronome à 3 temps ; elle se remet au passage d’après.
- Cause : `setBeatsPerBar` (RVM:3845) appelle `syncEngine`, qui n'envoie que la partie en cours ; la suivante, déjà en attente dans le moteur, n'est pas renvoyée (`stageSongPart`, RVM:4436).
- Acceptation : la partie suivante joue dans la mesure choisie, dès son premier temps.
- Test rouge : `Cherche18RythmeParcoursTest#aNewMetreReachesTheNextPart` (témoin vert : `#control_aNextPartChangedReachesTheEngine`).

### C18-rythme-141 (gêne) « Supprimer la piste » de la 303 ou de la première piste : on l’entend encore toute la partie suivante
- Écran : Mode simple, « Mes pistes » (303) ; Instruments (première piste) ; pendant le morceau.
- Gestes : 303 (ou première piste) écrite seulement dans la deuxième partie ; lancer le morceau ; pendant la première partie, supprimer la piste.
- Vu : l’appli dit « supprimée », puis la piste joue pendant tout le tour de la deuxième partie.
- Cause : `removeAcidLine` (RVM:1302) et `removeFirstTrack` (RVM:1282) poussent la partie en cours, jamais celle qui attend dans le moteur ; une piste ajoutée, elle, est coupée par `setTrackOn`.
- Acceptation : une piste supprimée ne s’entend plus, dans aucune partie.
- Test rouge : `Cherche18RythmeParcoursTest#theAcidLineRemovedIsGoneFromTheNextPart`, `#theFirstTrackRemovedIsGoneFromTheNextPart` (même témoin que le 140).

### C18-rythme-142 (gêne) Une version remise après un changement de mesure revient avec ses boucles dans l’ancienne mesure
- Écran : Structure, « Versions ».
- Gestes : morceau en 4/4 gardé dans les versions par une prise du Live ; passer en 3/4 ; remettre l’ancienne version.
- Vu : chaque partie d’une mesure en dure deux et le rythme glisse contre les temps.
- Cause : `withBeatsPerBar` (PM/Scenes.kt:529) convertit les scènes, pas `songVersions` ; `SongVersion` (PM/SongVersions.kt:12) ne note pas sa mesure et `restoreVersion` (ligne 110) la remet telle quelle.
- Acceptation : une version remise joue dans la mesure du morceau : une mesure reste une mesure.
- Test rouge : `Cherche18RythmeModelParcoursTest#aVersionPutBackFollowsTheNewMetre` (témoin vert : `#control_theSongFollowsTheNewMetre`).

### C18-rythme-143 (détail) Essayer 5/4 puis revenir à 4/4 raccourcit une 303 de 8 mesures à 6
- Écran : Réglages du morceau, la mesure.
- Gestes : 303 de 8 mesures ; 5/4 ; 4/4.
- Vu : la 303 ne fait plus que 6 mesures et tourne décalée contre le reste.
- Cause : `withBeatsPerBar` (PM/Scenes.kt:529) coupe la longueur au maximum à l'aller, et le retour repart de la longueur coupée : 128, 120, 96 pas ; même calcul pour les notes et la batterie de 16 mesures.
- Acceptation : essayer une mesure puis revenir rend toutes les mesures d’avant, comme avec 3/4.
- Test rouge : `Cherche18RythmeModelParcoursTest#fiveFourTriedGivesTheBarsBack` (témoin 3/4 vert : `#control_threeFourTriedGivesTheBarsBack`).

### C18-rythme-144 (grave) « Copie d’avant la dernière séance » revient sans le son qu’on voulait retrouver
- Écran : Mes projets, ⋮ du projet.
- Gestes : retirer (ou remplacer) le son d’un pad ; quitter ; rouvrir le projet une fois sans rien modifier ; en ouvrir un autre ; Mes projets, ⋮ du premier, « Copie d’avant la dernière séance » ; ouvrir la copie.
- Vu : « Copie faite », mais le pad y joue le son de batterie, pas le sien : son fichier n’est pas dans la copie, et rien ne permet d’aller le chercher.
- Cause : à l'ouverture, `loadPadSamples` (RVM:8335) range de côté tout son que le projet n'emploie plus, sans garder ceux de `project.open.json` ; `restoreOpening` (PM/ProjectCatalog.kt:80) ne copie que le dossier `samples`, pas les sons mis de côté.
- Acceptation : la copie d’avant la séance joue tous les sons que le projet avait alors.
- Test rouge : `Cherche18RythmeOublisTest#theCopyBeforeTheSessionKeepsItsSoundOnceTheProjectWasOpenedAgain` (témoin vert : `#control_theCopyBeforeTheSessionHasItsSound`).

### C18-rythme-145 (gêne) Annuler « Supprimer » d’une partie vide pendant la lecture saute sur la partie vide
- Écran : Rythme, menu des parties.
- Gestes : trois parties, celle du milieu vide ; à l’arrêt, montrer la vide, « Supprimer » ; montrer l’ancienne troisième, lecture ; Annuler.
- Vu : la partie vide revient et c’est elle qui se montre et joue : silence. Lu, non joué : pendant la chanson, la lecture cesse de suivre le morceau.
- Cause : `removeEmptyScene` (RVM:3742) écrit son pas d'historique sans l'étiquette `SceneMove` que `moveScene` (RVM:3772) pose ; `undo` (RVM:11253) garde donc l'ancien numéro de la partie entendue. `redo` fait l'erreur inverse.
- Acceptation : Annuler rend la partie vide sans changer ce qui joue ni ce qui est montré.
- Test rouge : `Cherche18RythmeOublisTest#undoingARemovedEmptyPartKeepsThePartPlaying` (témoin vert : `#control_undoingAMoveKeepsThePartPlaying`).

### C18-rythme-146 (gêne) Une autre prise choisie après un changement du morceau joue à l’ancienne place
- Écran : Pistes audio, « Prises » ; Structure.
- Gestes : deux prises d’une voix enregistrées sur « Tout le morceau » ; insérer (ou retirer, déplacer) une partie avant elle ; « Prises », choisir l’autre.
- Vu : la prise choisie joue une partie trop tôt, alors que celle qui jouait a suivi.
- Cause : `followArrangement` (PM/Arrangement.kt:37) ne déplace que `clip`, jamais `previous` ni `older` ; `chooseTake` (PM/AudioTracks.kt:317) remet la prise avec son ancien départ. Même oubli que le 96, pour les parties au lieu de la mesure.
- Acceptation : les prises d’une voix se remplacent au même endroit du morceau, même après un changement de parties.
- Test rouge : `Cherche18RythmeModelOublisTest#theOtherTakeFollowsThePartPutBeforeIt` (témoin vert : `#control_theTakePlayingFollowsThePartPutBeforeIt`).

### C18-rythme-147 (gêne) « Dupliquer » ou « Nouvelle partie » se pose sur une partie qui porte un passage Remix
- Écran : Structure, « Briques » ; Rythme, menu des parties.
- Gestes : une partie sans notes qui porte un passage Remix (« Découper la chanson » en laisse) ; sur une autre partie, « Dupliquer » dans Structure, ou « Nouvelle partie vide » du menu.
- Vu : la copie joue en plus le passage de l’autre partie.
- Cause : `firstEmptyScene` (PM/Scenes.kt:433) et `scenesInUse` (PM/Scenes.kt:382) ne regardent pas `remix.cells`, alors que `removeEmptyScene` tient cette partie pour occupée (REV-216).
- Acceptation : une partie neuve ou copiée ne joue que ce qu’on y a mis ; le passage Remix reste sur la sienne.
- Test rouge : `Cherche18RythmeOublisTest#aCopyDoesNotLandOnARemixPassage`.

### C18-rythme-148 (gêne) Une version ramenée après un échange de parties met la voix sur la mauvaise
- Écran : Structure, « Versions ».
- Gestes : une voix posée sur la partie A, une version gardée (après une prise du Live, par exemple) ; échanger A et B, ou supprimer une partie vide placée avant ; « Ramener » la version.
- Vu : la voix de A joue sur B.
- Cause : `restoreVersion` (PM/SongVersions.kt:110) remet les scènes dans leur ancien ordre, mais `AudioClip.scene` garde le numéro d'aujourd'hui, et `moveScene` (PM/Scenes.kt:336) ne convertit pas `songVersions` ; à la lecture, même chose pour les effets par partie et les passages Remix.
- Acceptation : une version ramenée joue chaque voix sur sa partie.
- Test rouge : `Cherche18RythmeModelOublisTest#aVersionPutBackAfterASwapKeepsTheVoiceOnItsPart` (témoin vert : `#control_theVoiceStaysWithItsPart`).

### C18-rythme-149 (gêne) Ajouter ou supprimer une piste pendant la lecture fait jouer en double un instrument gelé
- Écran : Sons, pendant que la chanson joue
- Gestes : en mode complet, menu de la piste Synthé, « Geler la piste » ; lancer la chanson ; « + Piste » (ou dupliquer, ou supprimer une autre piste)
- Vu : le synthé se remet à jouer par-dessus son propre son gelé, jusqu'à ce que la partie suivante arrive : deux fois le même instrument, plus fort
- Cause : `pushTracks` (`RhythmViewModel.kt:1320`) envoie les notes telles quelles ; seul `pushPart` (`RhythmViewModel.kt:4393`) fait taire les pistes gelées, et `syncEngine` (826) le renvoie juste après, pas `addTrack`, `addTrackOf`, `duplicateTrack`, `removeTrack` ni `removeFirstTrack`. Lu, non joué : une piste coupée dans la partie en cours reçoit aussi ses notes
- Acceptation : un instrument gelé s'entend une seule fois, même quand j'ajoute, je duplique ou je supprime une piste pendant la lecture
- Tests rouges : `Cherche18RythmeGelTest#aFrozenInstrumentStaysSilentWhenATrackIsAdded`, `#aFrozenInstrumentStaysSilentWhenATrackIsDeleted`

### C18-rythme-150 (gêne) Après un retour de la sauvegarde du téléphone, d'anciennes prises sans son reviennent dans « Prises »
- Écran : Sons, piste audio, « Prises »
- Gestes : enregistrer trois prises de voix ; réinstaller l'appli et laisser la sauvegarde du téléphone rendre le projet ; sur la même piste, enregistrer une nouvelle prise ; ouvrir « Prises »
- Vu : les deux anciennes prises sont proposées à côté de la nouvelle ; en choisir une rend la piste muette, sans un mot
- Cause : `ProjectCatalog.kt:180` retire les sons de `sampleFiles`, qui ne compte pas les anciennes prises (`previousTakeFiles`, `AudioTracks.kt:307`) : la prise jouée est vidée, `previous` et `older` restent. Lu, non joué : même oubli à l'import d'un .zip incomplet (`ProjectCatalog.kt:370`)
- Acceptation : après un retour de la sauvegarde, « Prises » ne propose que des prises qui s'entendent
- Test rouge : `Cherche18RythmeModelSauvegardeTest#theOtherTakesGoWithTheirSounds`

### C18-rythme-151 (gêne) Un son gardé sans effets garde les effets du son gardé d'avant
- Écran : Sons, « Changer le son », « Favoris »
- Gestes : garder « Sec » (sans effet) et « Ma basse » (avec compresseur et envoi) ; toucher « Ma basse », puis « Sec »
- Vu : « Sec » joue avec le compresseur et l'envoi de « Ma basse » ; l'appli ne le reconnaît plus et propose de le garder encore
- Cause : `withKeptFx` (`RhythmViewModel.kt:1690`, `fx ?: return null`) ne touche à rien quand le son gardé n'a pas d'effets ; appelé par `applySynthFavorite` (1720) et `applyPlaitsFavorite` (1732)
- Acceptation : un son gardé revient tel que je l'ai gardé, sans les effets d'un autre
- Tests rouges : `Cherche18RythmeSonsChoisisTest#aKeptSoundWithoutEffectsDoesNotKeepTheLastOnes`, `#aKeptPlaitsSoundWithoutEffectsDoesNotKeepTheLastOnes`

### C18-rythme-152 (gêne) Choisir un son Plaits sur une piste qui joue un instrument de banque ne change rien à ce qu'on entend
- Écran : Sons, « Changer le son »
- Gestes : sur une piste Plaits, carte « Instrument », « Instruments », prendre un piano ; puis « Changer le son » et toucher un son de la liste
- Vu : « Nouveau son » est annoncé, mais le piano joue toujours
- Cause : `applyPlaits` (`RhythmViewModel.kt:10336`) et `applyPlaitsFavorite` (1732) laissent `instrument` en place, alors que `applySynthPreset` (9773) l'enlève ; `selectInstrument` (7721) garde le moteur Plaits et le moteur audio préfère l'instrument. « Au hasard » passe aussi par `applyPlaits`
- Acceptation : le son que je touche est celui que j'entends, quel que soit le moteur de la piste
- Test rouge : `Cherche18RythmeSonsChoisisTest#aPlaitsSoundTakesThePianosPlace`

### C18-rythme-153 (détail) « Note d'origine introuvable » reste affiché une fois la note réglée
- Écran : Sons, piste qui joue un sample
- Gestes : jouer un bruit au clavier (« Jouer ce sample au clavier ») ; le message demande de régler la note ; toucher +
- Vu : le message reste là ; il suit même sur les autres pistes à sample
- Cause : `_trackSoundBusy` (`RhythmViewModel.kt:3022`) n'est lié à aucune piste ; ni `editSampled` (3200) ni `selectTrack` (1182) ne l'effacent ; montré par `SampledPanel.kt:63`
- Acceptation : une fois la note réglée, le message s'en va ; il ne parle que de la piste concernée
- Test rouge : `Cherche18RythmeSonsChoisisTest#theMessageAboutTheNoteGoesOnceTheNoteIsSet`, `#theMessageAboutTheNoteDoesNotFollowOntoAnotherTrack`

### C18-rythme-154 (détail) Un son gardé fait d'un son tout prêt n'est ni marqué ni renommable
- Écran : Sons, « Changer le son »
- Gestes : prendre un son tout prêt, lui ajouter un effet, « Garder ce son » sous le nom « Ma basse », rouvrir la liste
- Vu : le bouton dit « Déjà dans tes favoris », mais la liste marque le son tout prêt et « Renommer » n'apparaît pas
- Cause : `trackSoundBrowser` (`AppRoot.kt:5258`) cherche d'abord dans les sons tout prêts ; `SoundBrowser.kt:126` et `SoundBrowser.kt:173` suivent ce nom et ne lisent pas `keptAs`, que seul le bouton utilise. Lu, non joué : pareil sans effet ajouté, pour Plaits et pour l'Acid 303
- Acceptation : le son que j'ai gardé est marqué dans « Favoris », et je peux le renommer
- Tests rouges : `Cherche18RythmeSonGardeRepriseTest#aKeptReadyMadeSoundCanBeRenamed`, `#aKeptReadyMadeSoundIsTheOneMarked`

### C18-rythme-155 (gêne) La case Remix revient à l'écran mais plus au son
- Écran : Live, case Remix d'une piste du morceau séparé
- Gestes : 1) Musique en marche : mettre un passage du morceau dans une case Remix, le retirer, importer un son sur une piste audio (le son de la case est alors rangé), ↶ jusqu'à retrouver la case, la lancer. 2) Ouvrir un projet dont les sons sont longs à lire : le morceau séparé répond avant eux.
- Vu : La case montre son passage, mais le moteur n'a pas son son : elle joue du silence, jusqu'au prochain renvoi complet du projet (■, changer de partie, ▶ du morceau).
- Cause : `rhythm/RhythmViewModel.kt:2252-2277` (`reloadMissingSamples`) et `:8335-8359` (`loadPadSamples`) renvoient pads, Live, audio et instruments, jamais les cases Remix (`liveRemix.push`) ; `live/LiveRemixCells.kt:50-73` vide une case dont le son n'est pas encore en mémoire.
- Acceptation : Une case Remix qui montre un passage le joue, après ↶ comme après l'ouverture du projet.
- Tests rouges : `Cherche18RythmeCaseRemixTest#aRemixCellBroughtBackByUndoIsHeardAgain`, `#aRemixCellIsHeardWhenItsSoundIsReadAfterTheSong`, `#aRemixCellIsHeardAfterOpeningWithoutTheSong` (témoins : `#control_aRemixCellUndoneAtOnceIsHeardAgain`, `#control_aRemixCellIsHeardAfterOpening`, `#control_aRemixCellIsHeardAfterOpeningWithoutTheSong`)

### C18-rythme-156 (gêne) « Coller » propose la mesure qu'on vient de copier
- Écran : Notes (piano roll)
- Gestes : À l'arrêt, une seule mesure à l'écran : sélectionner les notes de la mesure 1, dont la dernière dépasse un peu sur la mesure 2 ; « Copier », puis « Coller ».
- Vu : Le bouton dit « Coller mes. 1 » au lieu de « mes. 2 » : les notes sont réécrites sur elles-mêmes, rien ne change dans la boucle.
- Cause : `project-model/…/NoteEdits.kt:132-134` (`toClipboard` compte les mesures jusqu'à la fin de la dernière note : deux mesures), `synth/PianoRoll.kt:436` (cible = mesure copiée + 2, hors de vue), `:141` et `:173-180` (`pasteBarFor` retombe sur la mesure à l'écran, celle qu'on vient de copier), `:212` (`pasteReplacing` y remplace les mêmes notes).
- Acceptation : Après « Copier » d'une mesure, « Coller » propose la suivante, même si la dernière note déborde.
- Tests rouges : `Cherche18RythmeCollerTest#aBarWhoseLastNoteRingsOnIsPastedOnTheNextBar`, `#aBarWhoseLastNoteRingsOnIsWrittenAgain` (témoin : `#control_aBarIsPastedOnTheNextBar`)

### C18-rythme-157 (détail) « Dupliquer » réclame une boucle plus longue alors qu'il y a la place
- Écran : Notes (piano roll)
- Gestes : Deux notes de même hauteur qui se suivent, la seconde plus longue ou plus forte : sélectionner la première, « Dupliquer ».
- Vu : « Plus de place : allonge la boucle pour que tout y tienne. » alors que la boucle est presque vide : la copie est tombée sur la note voisine.
- Cause : `project-model/…/NoteEdits.kt:88-99` (`duplicate` compte une copie fondue dans une note déjà là comme une copie perdue) ; `synth/PianoRoll.kt:705-709` (`noRoom = copied.dropped > 0`).
- Acceptation : « Plus de place » ne s'affiche que si une copie dépasse la fin de la boucle.
- Test rouge : `Cherche18RythmeCollerTest#duplicatingOntoTheSameNoteDoesNotAskForALongerLoop` (témoin : `#control_duplicatingBesideAnotherNoteSaysNothing`)

### C18-rythme-158 (gêne) Un glissé de bouton enregistré en courbe s'annule miette par miette
- Écran : Mixeur, enregistrement des courbes allumé
- Gestes : Lecture, allumer l'enregistrement des courbes, faire glisser le panoramique (ou le volume, un envoi, un effet) d'un seul geste, puis ↶.
- Vu : ↶ ne recule que d'une miette du geste : après cinq pas de 0 à 0,5, deux ↶ laissent le panoramique à 0,4. Un seul geste laisse ainsi des dizaines d'étapes à annuler.
- Cause : `rhythm/RhythmViewModel.kt:8962-8966` (de même `:8956`, `:9226`, `:9341`, `:9354`, `:10408-10412`) : chaque pas écrit deux étapes de clés différentes, le réglage (`:9039`) puis la courbe (`:6462`) ; `project-model/…/History.kt:40` ne fond que deux étapes de même clé à la suite.
- Acceptation : Un glissé enregistré en courbe s'annule en un ↶ (deux au plus), comme un glissé ordinaire.
- Test rouge : `Cherche18RythmeRepriseTest#aDragThatDrawsACurveIsUndoneInTwoTouchesAtMost` (témoin : `#control_aDragIsUndoneInOneTouch`)

### C18-rythme-159 (gêne) Le Sub ne suit plus la basse quand on range ou refait la prise
- Écran : Carte de la prise, projet avec « Sub » ou « Basse 2 »
- Gestes : Enregistrer une note sur la basse (le Sub la double), puis « Remettre en rythme » ou « Refaire » sur la carte.
- Vu : La basse est remise en rythme, ou sa note enlevée ; le Sub garde l'ancienne : il joue à côté, ou tout seul, et ne suit plus aucune retouche ensuite.
- Cause : `rhythm/RhythmViewModel.kt:9946-9972` (`editTakeNotes`) et `:10002-10020` (`removeTake`) n'appellent pas `LinkedNotes.sync`, à la différence de `:8233` et `:8246`. Même oubli à la lecture dans « Garder ce que je viens de jouer » (`:10212`, pas joué). `docs/DECISIONS.md:708` promet que le Sub suit.
- Acceptation : Quoi que fasse la carte de la prise sur la basse, le Sub et la Basse 2 jouent les mêmes notes qu'elle.
- Tests rouges : `Cherche18RythmeRepriseTest#theSubFollowsATakePutInTime`, `#theSubFollowsATakeDoneAgain` (témoin : `#control_theSubFollowsATakeOnTheBass`)

### C18-rythme-160 (gêne) On enregistre sur une piste gelée sans un mot
- Écran : Clavier, piste gelée
- Gestes : Geler un instrument, le choisir, enregistrer une note au clavier, arrêter.
- Vu : La note est écrite dans la piste gelée, sans refus ni message au moment d'enregistrer : dans le morceau, la piste joue toujours son audio gelé, la prise n'y est pas. À la main, la même note est refusée par « Piste gelée : « Dégeler » pour modifier ses notes. »
- Cause : `rhythm/RhythmViewModel.kt:9840` (`recordTake`), `:9606` (`recordNoteOn`) et `:9657` (`writeNoteOff`) ne regardent pas `Freeze.isFrozen` ; seul `editNotes` (`:8224`) le fait. `docs/DECISIONS.md:489` : une piste gelée ne se modifie pas.
- Acceptation : Enregistrer sur une piste gelée est refusé avec le message « Piste gelée », et rien n'est écrit.
- Test rouge : `Cherche18RythmeRepriseTest#aTakeOnAFrozenTrackIsRefusedOutLoud` (témoin : `#control_aTakeIsWrittenOnAnOrdinaryTrack`)

### C18-rythme-161 (gêne) « Refaire » efface la prise d'une piste et enregistre sur une autre
- Écran : Carte de la prise, deux instruments
- Gestes : Enregistrer une prise sur la piste 1, choisir la piste 2, « Refaire » sur la carte, rejouer.
- Vu : La prise de la piste 1 disparaît, et la nouvelle s'écrit sur la piste 2.
- Cause : `rhythm/RhythmViewModel.kt:9995-9999` (`redoTake` enlève la prise de sa piste puis relance l'enregistrement sans la rechoisir) ; `:9606` (`recordNoteOn` écrit sur la piste choisie).
- Acceptation : « Refaire » réenregistre sur la piste de la prise, quelle que soit la piste choisie.
- Test rouge : `Cherche18RythmeRepriseTest#aTakeDoneAgainFromAnotherTrackIsOnItsOwnTrack` (témoin : `#control_aTakeDoneAgainIsOnItsTrack`)

### C18-rythme-162 (gêne) « Les pistes ne sont plus sur l'appareil » revient à chaque changement de scène
- Écran : Tous les onglets, projet dont le morceau séparé n'est plus sur le téléphone
- Gestes : ouvrir un projet dont les pistes du Remix ont été effacées (ou un projet reçu), fermer le message, puis, lecture arrêtée, changer de scène.
- Vu : Le même message revient à chaque changement de scène ; il revient aussi à la lecture du code en déplaçant ou dupliquant une scène et en lançant le Live.
- Cause : `rhythm/RhythmViewModel.kt:6669` (`pushRemix` relance `loadStems` à chaque renvoi complet du projet tant que rien n'est chargé) et `:6728-6736` (chaque échec redit le message) ; `:3697` (`selectScene` renvoie tout).
- Acceptation : Le message est dit une fois à l'ouverture ; changer de scène ne le redit pas.
- Test rouge : `Cherche18RythmeCaseRemixTest#theSongsAbsenceIsNotSaidAgainAtEachScene` (témoin : `#control_changingSceneSaysNothing`)

### C18-rythme-163 (grave) Une mélodie ou une voix ajoutée après coup repart du début à chaque fill et à chaque crash
- Écran : Morceau, feuille d'une partie, « Fill à la fin » (et les cassures de batterie d'un morceau) ; puis piste audio ou piste d'instrument neuve.
- Gestes : morceau fait par l'assistant (ses parties sont déjà coupées par les crashs et les fills), ou partie ×8 puis « Fill à la fin » ; ajouter une piste Mélodie ; ▶ le morceau. Pareil pour une voix enregistrée sur la scène (pas sur le morceau, choix par défaut).
- Vu : la mélodie neuve repart de sa première mesure à chaque crash, à chaque fill et au bout de partie qui suit : elle est décalée des autres pistes. La voix de scène est rechantée depuis son début. Les pistes déjà là continuent normalement.
- Cause : `fillAtEnd` (PM/PartIntents.kt:230-235) et la découpe de la batterie (PM/DrumArrangement.kt:159-170) n'écrivent la reprise `from` que pour les pistes présentes à ce moment ; `addAudioTrack` (PM/AudioTracks.kt:252), `addTrack` (PM/Tracks.kt:131) et `withTake` (PM/Takes.kt:51) ne la complètent pas. RVM:4406 envoie alors 0 au moteur.
- Acceptation : une piste ajoutée après un fill ou un crash passe dessus et continue dans la suite de la partie sans repartir du début, comme les pistes déjà là.
- Tests rouges : `Cherche18RythmeModelFillPriseTest#aMelodyAddedToTheAssistantsSongStaysInStepWithTheOtherTracks`, `Cherche18RythmeModelFillPriseTest#aMelodyTrackAddedAfterTheFillCarriesOnOverIt`, `Cherche18RythmeModelFillPriseTest#aVoiceTrackAddedAfterTheFillCarriesOnOverIt`, `Cherche18RythmeModelFillPriseTest#aTakeRecordedAfterTheFillCarriesOnOverIt` (témoin vert : `Cherche18RythmeModelFillPriseTest#control_aVoiceThereBeforeTheFillCarriesOn`)

### C18-rythme-164 (gêne) « Couper la partie » sur une partie répétée fait rechanter la voix
- Écran : Morceau, frise, appui long sur une partie, « Couper la partie ».
- Gestes : partie ×4 avec une voix « une fois par partie » ; couper à la mesure 3 ; ▶ le morceau.
- Vu : la voix, chantée une fois avant, repart de son début à la coupe ; une boucle plus longue que la scène aussi.
- Cause : `splitSongPart` (PM/SongTimeline.kt:178-192) n'écrit la reprise `from` que pour une partie qui a sa propre longueur, pas pour une partie répétée ; son commentaire promet « the song lasts as long and plays the same ».
- Acceptation : couper une partie ne change rien à ce qu'on entend.
- Test rouge : `Cherche18RythmeModelFillPriseTest#aRepeatedPartCutInTwoDoesNotSingAgain` (témoin vert : `Cherche18RythmeModelFillPriseTest#control_aPartWithItsOwnLengthCarriesOnWhenCut`)

### C18-rythme-165 (détail) La frise redessine une voix là où elle est finie
- Écran : Morceau, frise, ligne d'une piste audio.
- Gestes : voix « une fois par partie » de 2 s dans une partie ×8 ; « Fill à la fin » ; regarder la frise.
- Vu : la voix est dessinée une seconde fois sur toute la mesure du fill, où l'on n'entend rien.
- Cause : `audioSpans` (PM/AudioTracks.kt:343-358) ne lit jamais `part.from`, alors que les autres lignes le font (A/session/TimelineScreen.kt:1590).
- Acceptation : la frise montre la voix seulement là où elle s'entend.
- Test rouge : `Cherche18RythmeModelFillPriseTest#theVoiceIsNotDrawnAgainWhereItCarriesOn`

### C18-rythme-166 (détail) Un bouton MIDI appris sur un effet règle l'effet qui le remplace
- Écran : MIDI, réglages appris ; effets d'une tranche.
- Gestes : apprendre un bouton sur le premier réglage de la Distorsion ; remplacer la Distorsion par une Réverbe ; tourner le bouton.
- Vu : un réglage de la Réverbe, à qui on n'a rien appris, bouge.
- Cause : `setInsertType` (RVM:9207) retire les courbes de l'ancien effet, jamais ses liens `midiMap` ; quand deux effets échangent leur place, les liens suivent bien (PM/Effects.kt:594).
- Acceptation : remplacer un effet oublie les boutons appris dessus ; « Annuler » les rend.
- Test rouge : `Cherche18RythmeBoutonMidiTest#theKnobOfAReplacedEffectLeavesTheNewOneAlone` (témoins verts : `Cherche18RythmeBoutonMidiTest#control_theKnobMovesItsEffect`, `Cherche18RythmeBoutonMidiTest#control_theKnobFollowsItsEffectMovedDownTheChain`)

### C18-rythme-167 (gêne) Un vrai instrument qui ne se télécharge pas ne dit rien
- Écran : « Changer le son », vrais instruments.
- Gestes : liste des instruments affichée avec leur taille ; couper le réseau (ou serveur en panne) ; toucher un instrument à télécharger.
- Vu : la barre disparaît, la piste garde son synthé de secours, aucun mot.
- Cause : `pick` (A/ui/AppRoot.kt:5319-5322) lance `downloadPack` ; l'échec est écrit dans `packs.message` (A/library/SoundLibraryViewModel.kt:425-429), que seule la bibliothèque affiche, et l'ouvrir efface ce message avant qu'on le lise ; même chemin depuis l'onglet Instruments (A/ui/AppRoot.kt:3708).
- Acceptation : un téléchargement raté est dit sur l'écran où on l'a lancé, avec la raison.
- Test rouge : `Cherche18RythmeVraisInstrumentsTest#aRealInstrumentThatCannotBeFetchedSaysSo`

### C18-rythme-168 (détail) L'extrait d'un vrai instrument continue après qu'on l'a choisi
- Écran : « Changer le son », vrais instruments, ▶.
- Gestes : ▶ sur un instrument déjà téléchargé, puis toucher sa carte pour le prendre.
- Vu : la feuille se ferme et l'extrait joue encore, par-dessus le morceau.
- Cause : `pick` et la fermeture (A/ui/AppRoot.kt:2093, 5319-5322) n'arrêtent pas l'écoute ; la bibliothèque et le choix d'un pad appellent `closed()` (722, 747).
- Acceptation : choisir un son ou fermer la feuille arrête l'extrait.
- Test rouge : `Cherche18RythmeVraisInstrumentsTest#theExcerptStopsOnceTheInstrumentIsTaken` (témoin vert : `Cherche18RythmeVraisInstrumentsTest#control_theExcerptStopsWithTheLibrary`)

### C18-rythme-169 (détail) Une piste garde le nom d'un son gardé, une fois celui-ci supprimé
- Écran : Sons d'une piste, sons gardés.
- Gestes : mettre un son gardé sur une piste (elle prend son nom) ; supprimer ce son gardé ; choisir un piano.
- Vu : la piste joue le piano mais porte toujours le nom du son supprimé.
- Cause : `followingName` reconnaît un nom donné par l'appli en regardant les sons gardés du moment (`keptSoundNames`, RVM:561).
- Acceptation : une piste nommée par l'appli prend le nom de son nouveau son, même si l'ancien n'existe plus.
- Test rouge : `Cherche18RythmeVraisInstrumentsTest#aTrackNamedByADeletedKeptSoundTakesTheNameOfItsNewSound` (témoin vert : `Cherche18RythmeVraisInstrumentsTest#control_aTrackNamedByAKeptSoundTakesTheNameOfItsNewSound`)

### C18-rythme-170 (détail) Un morceau s'ouvre avec sa bibliothèque d'instruments abîmée, sans un mot
- Écran : Ouverture d'un projet dont une piste joue un son de la bibliothèque d'instruments.
- Gestes : fichier de la bibliothèque abîmé (même taille, contenu faux) ; ouvrir le projet ; ▶.
- Vu : la piste joue son synthé de secours, rien ne l'explique.
- Cause : `loadTrackFonts` (RVM:7627-7631) : `if (font == null) return@launch` ; en ouvrant la bibliothèque, la même panne est dite (« La bibliothèque était abîmée : télécharge-la à nouveau. », RVM:7683).
- Acceptation : à l'ouverture, l'appli dit que la bibliothèque est abîmée et propose de la reprendre.
- Test rouge : `Cherche18RythmeVraisInstrumentsTest#aDamagedBankIsSaidWhenTheProjectOpens`

### C18-rythme-171 (gêne) Un doigt parti de l'onde d'un son ne fait pas défiler la page
- Écran : Rythme, « Son du pad » (et « Pistes audio »)
- Gestes : son à moi sur un pad ; poser le doigt sur l'onde et glisser vers le haut.
- Vu : la page ne bouge pas ; il faut viser à côté de l'onde.
- Cause : `detectTransformGestures` (A/rhythm/Waveform.kt:67) garde tout geste à un doigt, alors que seuls `pan.x` et le zoom servent ; ondes posées dans des pages qui défilent : RhythmScreen.kt:1609, 1876, AudioTracksScreen.kt:580, RemixScreen.kt:1033.
- Acceptation : quand je glisse vers le haut ou le bas depuis l'onde, la page défile ; pincer zoome toujours, et glisser de côté déplace l'onde zoomée.
- Test rouge : `Cherche18RythmeGlisseTest#aSwipeStartingOnTheWaveScrollsThePage` ; témoin `#control_aSwipeBesideTheWaveScrollsThePage`.

### C18-rythme-172 (détail) Triolet à cheval sur deux mesures : l'appui long sur sa deuxième moitié n'ouvre rien, puis la feuille s'ouvre toute seule
- Écran : Rythme, grille
- Gestes : triolet posé sur le dernier pas de la mesure 1 ; page 2, appui long sur la première case ; revenir page 1.
- Vu : rien ne s'ouvre page 2 ; au retour page 1, la feuille de la frappe s'ouvre sans qu'on touche une case.
- Cause : RhythmScreen.kt:1123 retient la case du début (`rollStep`), et la feuille n'est composée que dans cette case (:1213), absente de la page montrée.
- Acceptation : l'appui long sur n'importe quelle moitié d'un triolet ouvre ses réglages tout de suite, sur la page montrée, et aucune feuille ne s'ouvre seule.
- Tests rouges : `Cherche18RythmeGlisseTest#aTripletsSecondHalfOnTheNextPageOpensItsSettings`, `#noSheetOpensByItselfWhenThePageComesBack` ; témoin `#control_aTripletsSecondHalfOnTheSamePageOpensItsSettings`.

### C18-rythme-173 (gêne) Mode simple : un kit en cours de chargement ou illisible ne dit rien
- Écran : Rythme, Mode simple, « Kit ▾ »
- Gestes : Mode simple ; « Kit ▾ », choisir un pack téléchargé (long à lire, ou abîmé).
- Vu : rien pendant le chargement, rien après l'échec : on croit que le bouton ne marche pas. L'autre mode dit « Kit … » puis « Ce pack n'a pas pu être lu. »
- Cause : `PadSoundCard` sort avant l'affichage de la tâche en Mode simple (RhythmScreen.kt:1569-1577, affichage à :1621) ; `loadPackKit` (RVM:8013) et `loadKit` (RVM:7737) n'écrivent que dans `_sampleTask`, qu'aucune barre générale de AppRoot.kt ne montre.
- Acceptation : en Mode simple, je vois que le kit se charge, et je lis pourquoi s'il n'a pas pu être lu.
- Tests rouges : `Cherche18RythmeGlisseTest#theModeSimpleSaysAKitCouldNotBeRead`, `#theModeSimpleSaysAKitIsOnItsWay` ; témoin `#control_theOtherModeSaysBoth`.

### C18-rythme-174 (gêne) En 3/4 ou 5/4, une nouvelle partie vide n'a pas la mesure du morceau
- Écran : Rythme et Morceau, « Nouvelle partie »
- Gestes : morceau en 3/4, « Nouvelle partie », poser un kick sur le premier temps, lecture.
- Vu : la partie dure 2 mesures au lieu d'une et la batterie tourne sur 16 pas dans une mesure de 12 : le kick se décale à chaque tour. En 5/4, la batterie repart un temps trop tôt.
- Cause : `switchScene` (PM/Scenes.kt:281) ajoute des `Scene()` de 16 pas que rien ne convertit ; même `Scene()` nue à Scenes.kt:189, 341, 343 et 395, LiveCells.kt:154, PartIntents.kt:228, GuideActions.kt:241, LiveRemixCells.kt:204.
- Acceptation : en 3/4 comme en 5/4, une nouvelle partie vide dure une mesure du morceau, et ce que j'y pose tombe au même endroit à chaque tour.
- Tests rouges : `Cherche18RythmeModelValseTest#aNewEmptyPartInThreeFourIsOneBar`, `#aNewEmptyPartInFiveFourIsOneBar`, `Cherche18RythmeValseTest#aNewPartInThreeFourLastsOneBar` ; témoins `#control_…` en 4/4.

### C18-rythme-175 (gêne) En 3/4 ou 5/4, « Longueur : 1 mesure » de la 303 met 16 pas
- Écran : 303, « Longueur »
- Gestes : morceau en 3/4, écran 303, « Longueur », « 1 mesure ».
- Vu : la ligne passe de 12 à 16 pas et se décale de la batterie. En 5/4, « 1 mesure » coupe la ligne à 16 pas sur 20.
- Cause : `setAcidBars` (RVM:10376) compte des mesures de 16 pas ; la batterie, elle, prend `stepsPerBar` (RVM:10922). Même 16 dans AcidScreen.kt:247 pour le choix allumé, et pour les pages « Mesure » et « Copier → » (AcidScreen.kt:199-276, `AcidPattern.copyPage`, lu, sans test).
- Acceptation : « 1 mesure » de la 303 est une mesure du morceau, en 3/4 et 5/4 aussi, et le choix allumé est le bon.
- Tests rouges : `Cherche18RythmeValseTest#theLinesOneBarIsABarOfThreeFour`, `#theLinesOneBarIsABarOfFiveFour` ; témoin `#control_theLinesOneBarInFourFour`.

### C18-rythme-176 (gêne) Morceau de l'assistant : une piste dupliquée ou ajoutée ne s'efface plus sous le kick
- Écran : Mes pistes, « Dupliquer » et « Nouvelle piste »
- Gestes : morceau de l'assistant (techno, house) ; dupliquer une piste, ou en ajouter une.
- Vu : les pistes d'origine baissent à chaque kick, la nouvelle reste à plein niveau et le couvre, avec les mêmes réglages.
- Cause : `duplicateTrack` (PM/Tracks.kt:213) et `addTrack` ne touchent pas `mixer.musicBus.members`, que l'assistant remplit avec les seules pistes du moment (WizardMix.kt:452). Un projet neuf, lui, y met les huit d'avance.
- Acceptation : une piste dupliquée ou ajoutée se creuse à chaque kick, comme les autres ; « Sub drop » et sa copie restent à part.
- Tests rouges : `Cherche18RythmeModelValseTest#aDuplicatedTrackOfTheAssistantsSongStillDucksUnderTheKick`, `#aTrackAddedToTheAssistantsSongDucksUnderTheKick` ; témoin `#control_aSubDropStaysOut`.

### C18-rythme-177 (gêne) Une prise de 3 ou 5 mesures mise dans une brique du Live boucle sur 4
- Écran : Pads live, prise « Enregistrer ce que je joue »
- Gestes : Jouer 3 mesures, « Dans une brique du Live » ; recommencer avec 5 mesures.
- Vu : À 3 mesures, la brique en dure 4 : une mesure de silence à chaque tour. À 5 mesures, elle en dure 4 : la cinquième n'est jamais entendue. Rien ne le dit, alors que l'appli vient d'annoncer « 3 mesures ».
- Cause : `PlayedTake.kt:243` ne transmet pas le nombre de mesures, pourtant connu ; `placeInCell` (RVM:5922) le redevine par `LiveCells.loopBars` (`LiveCells.kt:69-75`), qui n'accepte que 1, 2, 4, 8….
- Acceptation : ma prise de 3 mesures boucle sur 3 mesures dans sa brique, et celle de 5 mesures s'entend jusqu'au bout.
- Tests rouges : `Cherche18RythmeLongueursTest#aTakeOfThreeBarsLoopsOnThreeBarsInItsBrick`, `aTakeOfFiveBarsKeepsItsFifthBarInItsBrick`

### C18-rythme-178 (gêne) En 3/4 ou 5/4, une boucle d'une mesure posée sur un pad live tourne sur 4 temps
- Écran : Son envoyé sur un pad live
- Gestes : Morceau en 3/4 à 120, envoyer une boucle d'une mesure sur un pad live.
- Vu : En 3/4 : un temps de silence à chaque tour. En 5/4 : le dernier temps est coupé. Le pad se décale du reste du morceau.
- Cause : `LivePads.beatsFor` (`LivePads.kt:139-146`) ne connaît que 1, 2, 4, 8, 16 ou 32 temps et ne reçoit pas la mesure du morceau ; appelé en RVM:1115, 7494, 7495, 8770, 8772 (entrée : `StemBoardRouter.kt:354, 399`).
- Acceptation : en 3/4, une boucle d'une mesure posée sur un pad live tourne sur 3 temps, et sur 5 temps en 5/4.
- Tests rouges : `Cherche18RythmeLongueursTest#aBarOfThreeFourLoopsOnThreeBeats`, `aBarOfFiveFourLoopsOnFiveBeats`

### C18-rythme-179 (gêne) 303 : « Générer » change la longueur de la ligne en 3/4 et en 5/4
- Écran : Acide
- Gestes : Projet de l'assistant qui porte encore le nom de son style (« Acid Techno » ou « Acidcore », phrase de deux mesures) passé en 5/4, ligne d'une mesure (20 pas), « Générer ». Même chose en 3/4 avec deux mesures (24 pas).
- Vu : La ligne passe à 32 pas : elle ne tombe plus avec les mesures du morceau. En 4/4, sa longueur est gardée.
- Cause : `WizardAcid.kt:112` et `Acid.kt:153` comptent une mesure = 16 pas (`STEPS_PER_PAGE`) ; appel en RVM:10390.
- Acceptation : « Générer » change les notes, jamais la longueur de ma ligne, quelle que soit la mesure du morceau.
- Tests rouges : `Cherche18RythmeModelLongueurTest#oneBarOfFiveFourStaysOneBar`, `twoBarsOfThreeFourStayTwoBars`

### C18-rythme-180 (gêne) Toucher deux fois un vrai instrument annule son téléchargement sans rien dire
- Écran : Changer le son, vrais instruments
- Gestes : Toucher un piano à télécharger ; comme rien ne sonne encore, le retoucher.
- Vu : Le téléchargement est arrêté et ce qui était reçu est jeté, sans question ni message. La piste porte le nom du piano et joue le synthé de remplacement.
- Cause : `RealInstruments.kt:104-110` : un toucher sur la tuile en téléchargement appelle `cancel` ; `cancelDownload` et la branche `CancelledException` (SLVM:427) ne disent rien.
- Acceptation : retoucher un instrument qui se télécharge ne l'annule pas ; pour l'arrêter, il y a un bouton à part ou une question.
- Test rouge : `Cherche18RythmeTelechargeTest#touchingAnInstrumentTwiceDoesNotThrowItsDownloadAway`

### C18-rythme-181 (gêne) Pendant « Tout compléter », un vrai instrument déjà essayé une fois n'arrive jamais
- Écran : Changer le son, vrais instruments
- Gestes : Bibliothèque, « Tout compléter » ; pendant ce temps, choisir un piano déjà essayé une fois (raté, arrêté ou supprimé), donc absent de la file.
- Vu : La piste prend le nom du piano et joue le synthé de remplacement ; rien ne se télécharge, ni tout de suite ni à la fin de la file, et rien n'est dit. Un piano jamais essayé, lui, arrive à son tour, mais sans que rien ne le dise.
- Cause : `downloadPack` (SLVM) sort sans un mot quand une file tourne : `if (_packs.value.queue != null) return` ; l'appel de `AppRoot.kt:5320-5324` n'en sait rien.
- Acceptation : l'instrument choisi pendant un gros téléchargement arrive à son tour, ou l'appli dit pourquoi il attend.
- Test rouge : `Cherche18RythmeTelechargeTest#anInstrumentAskedForDuringTheQueueIsNotForgotten`

### C18-rythme-182 (gêne) Liste des sons jamais reçue : les vrais instruments sont dits « Bientôt disponible »
- Écran : Changer le son, vrais instruments
- Gestes : Premier usage sans réseau, ou liste encore en chargement ; ouvrir « Changer le son ».
- Vu : Les pianos, cordes et cuivres pas encore téléchargés affichent « Bientôt disponible » et ne répondent pas au toucher : on croit qu'ils n'existent pas encore. (Une fois la liste reçue, elle est gardée et le défaut ne se voit plus.)
- Cause : `AppRoot.kt:5312` ne garde que `IndexState.Ready` ; liste en panne ou en chargement = `RealState.Unavailable` (`RealInstruments.kt:41, 98-104`).
- Acceptation : sans réseau, l'appli dit qu'il faut une connexion pour télécharger les vrais instruments, et propose de réessayer.
- Test rouge : `Cherche18RythmeTelechargeTest#offlineTheRealInstrumentsAreNotSaidToComeSoon`

### C18-rythme-183 (détail) Fiche d'un pad : plusieurs sons cochés « sur le pad » en même temps
- Écran : Rythme, fiche du pad
- Gestes : Avoir deux packs qui portent un son du même nom ; ouvrir la fiche du pad qui le joue.
- Vu : Deux ou trois tuiles sont allumées, cochées et lues « sur le pad » : impossible de savoir laquelle joue.
- Cause : `KitAndPadSheets.kt:286` compare le nom sans le pack : `name.substringBefore(" · ") == ui.name`.
- Acceptation : dans la fiche du pad, une seule tuile est marquée : celle que j'entends.
- Test rouge : `Cherche18RythmeListesTest#oneSoundOnlyIsMarkedOnThePad`

### C18-rythme-184 (détail) Mode simple : un son gardé « Basse FM » s'affiche « Basse »
- Écran : Changer le son, mes sons
- Gestes : Garder un son sous le nom « Basse FM », passer en Mode simple.
- Vu : Le nom donné est changé ; deux sons gardés « Basse » et « Basse FM » deviennent impossibles à distinguer.
- Cause : `presetOption` (`SoundBrowser.kt:243-248`) passe aussi mes noms par `plainName`, fait pour les sons fournis.
- Acceptation : un son que j'ai gardé porte partout le nom que je lui ai donné.
- Test rouge : `Cherche18RythmeListesTest#aSoundIKeptHasTheNameIGaveItInSimpleMode`

### C18-rythme-185 (détail) Fiche d'un pad ouverte trop tôt : les sons n'y arrivent jamais
- Écran : Rythme, fiche du pad (depuis le Guide)
- Gestes : Au démarrage, toucher dans le Guide « Autre idée de son » du kick avant que les packs soient lus.
- Vu : La fiche garde sa liste courte, même une fois les packs lus ; il faut la fermer et la rouvrir.
- Cause : `RhythmScreen.kt:309` : `remember(lane, sample)` ne relit pas `actions.padSounds` quand la liste change. Lu, pas joué : la même ligne garde les anciens noms alors que `ui/AppRoot.kt:3510-3511` (et `addPadLayer`, 3521) applique le numéro touché à la liste neuve ; un autre son que celui touché peut donc être posé. Une seule liste doit servir à montrer et à choisir.
- Acceptation : les sons apparaissent dans la fiche ouverte dès qu'ils sont prêts.
- Test rouge : `Cherche18RythmeListesTest#theOpenSheetShowsTheSoundsOnceRead`

### C18-rythme-186 (gêne) En 3/4, une mesure chantonnée devient une boucle de 4 temps
- Écran : Clavier, « Importer des notes »
- Gestes : Morceau en 3/4, « Au micro », chanter une mesure, « Terminé ». « Un son » passe par le même calcul.
- Vu : Le motif obtenu dure 16 pas au lieu de 12 : un temps de silence à chaque tour, et la piste se décale.
- Cause : `Transcription.toClip` (`Transcription.kt:28`) arrondit à des mesures de 16 pas ; appel en RVM:8209.
- Acceptation : en 3/4, ce que je chantonne sur une mesure boucle sur 3 temps.
- Test rouge : `Cherche18RythmeModelLongueurTest#aHummedBarOfThreeFourIsOneBar`

### C18-rythme-187 (grave) Dans un morceau fait par l'assistant, « Fondu de sortie », « Fondu d'entrée » et « Ajouter une fin » baissent le son au mauvais endroit
- Écran : Chanson, fiche d'une partie
- Gestes : Créer un morceau avec l'assistant (house par exemple), ouvrir la fiche de la dernière partie, « Fondu de sortie » (ou « Ajouter une fin »), écouter le morceau.
- Vu : La fin joue plein volume, sans fondu ; à la place, le son s'effondre vers le quart du morceau (mesuré : mesure 24 sur 96, alors que la dernière partie commence mesure 89).
- Cause : `fade` (`PartIntents.kt:306-330`) écrit, et efface par `clearSongRange`, des numéros de mesure dans la courbe que `withSongLane` (:161-172) garde telle quelle, alors que la courbe du volume de l'assistant a un point par temps (`WizardMix.kt:888`, `songPerBeat = true`). Même faute dans `songValueAt` (:182), l'impact de « Ajouter une fin » (:364-374) et le filtre du riser de `buildUpBefore` (:285-297) ; l'énergie (:479-485) seulement si sa courbe est passée à un point par temps (prise du Live, « 1 point par temps »). Le reste du code multiplie par `pointsPerBar` (`Arrangement.kt:60-61`).
- Acceptation : « Fondu de sortie », « Fondu d'entrée » et « Ajouter une fin » agissent sur leur partie et sur elle seule, dans tout morceau, même fait par l'assistant.
- Tests rouges : `Cherche18RythmeModelFondusTest#theFadeOutOfTheAssistantsSongIsAtItsEnd`, `#theFinOfTheAssistantsSongFades`, `#aFadeOutOnACurveOfOnePointPerBeatFallsOnItsPart` (témoin vert : `#control_aFadeOutOnACurveOfOnePointPerBarFallsOnItsPart`)

### C18-rythme-188 (gêne) « Allonger le morceau » après une « Fin » ou un « Fondu de sortie » ajoute des mesures presque muettes
- Écran : « Prêt à partager ? », morceau avec un Remix
- Gestes : « Ajouter une fin » (ou « Fondu de sortie » sur la dernière partie), chanson du Remix plus longue que le morceau, « Allonger le morceau », écouter.
- Vu : Le morceau a la bonne longueur, mais tout ce qui est ajouté joue au plus bas du fondu, chanson du Remix comprise ; après « Fin », c'est « Fin » qui est recopiée.
- Cause : `withSongLengthenedForRemix` (`RemixOverrun.kt:37-52`) recopie la dernière partie sans regarder `songEndPlace()` ni la courbe du volume, dont le dernier point (0,08) tient jusqu'au bout.
- Acceptation : Après « Allonger le morceau », la chanson du Remix s'entend jusqu'au bout, et le fondu ou la « Fin » reste à la fin.
- Tests rouges : `Cherche18RythmeModelFondusTest#lengtheningAfterAFinKeepsTheRemixSongHeard`, `#lengtheningAfterAFadeOutKeepsTheRemixSongHeard` (témoin vert : `#control_lengtheningWithoutAFadeKeepsTheMixHeard`)

### C18-rythme-189 (gêne) « Par partie » efface les courbes déjà dessinées partie par partie
- Écran : Table de mixage, carte des courbes
- Gestes : « Par partie », dessiner une courbe sur la partie A ; toucher « Morceau » (ou « Boucle ») pour voir, puis « Par partie » de nouveau.
- Vu : La courbe dessinée a disparu, remplacée par celle de la boucle, sans un mot (« Annuler » la rend).
- Cause : `setAutomationMode` (RVM:6399) réécrit `sceneValues` depuis la boucle à chaque passage en « Par partie », même quand elles sont déjà dessinées ; les deux autres sens gardent tout.
- Acceptation : Aller voir « Morceau » ou « Boucle » puis revenir à « Par partie » rend les courbes de chaque partie comme on les a dessinées.
- Tests rouges : `Cherche18RythmeCourbeTest#theCurvesOfThePartsAreStillThereAfterLookingAtTheSong`, `#theCurvesOfThePartsAreStillThereAfterLookingAtTheLoop` (témoin vert : `#control_theFirstTimeEachPartStartsFromTheLoop`)

### C18-rythme-190 (gêne) Une prise du Live « Ajouter à la suite » d'une « Fin » ou d'un « Fondu de sortie » est presque muette
- Écran : Live, enregistrement d'une prise
- Gestes : Morceau qui finit par « Ajouter une fin » (ou un « Fondu de sortie »), Live, « Ajouter à la suite », enregistrer, arrêter, écouter le morceau.
- Vu : Les parties ajoutées sont là mais jouent au plus bas du fondu : on ne les entend presque pas.
- Cause : `writeTake(append = true)` (`Performance.kt:341` et suite) ajoute les parties après la dernière sans toucher à la courbe du volume, qui garde sa dernière valeur (0,08).
- Acceptation : Une prise ajoutée à la suite s'entend au niveau du morceau, même si le morceau finissait par un fondu.
- Tests rouges : `Cherche18RythmeModelFondusTest#aTakeAddedAfterAFinIsHeard`, `#aTakeAddedAfterAFadeOutIsHeard` (témoin vert : `#control_aTakeAddedAfterAPlainSongIsHeard`)

### C18-rythme-191 (détail) « Écouter seul » sur un pad sans aucun coup : silence, et la fiche dit « Joue en boucle, tout seul »
- Écran : Rythme, « Réglages du pad »
- Gestes : Toucher un pad qui n'a de coup dans aucune partie, « Réglages du pad », « Écouter seul ».
- Vu : Tout se tait (la musique aussi, si elle jouait) et la ligne verte dit « Joue en boucle, tout seul : change le son pour comparer. »
- Cause : `toggleAlone` (RVM:10726) ne vérifie que le pad est nommé, pas qu'il joue quelque part ; `sceneIn` (`AloneListen.kt:63`) retombe sur la partie montrée ; la phrase ne dépend que de `ui.alone` (`KitAndPadSheets.kt:282`, même phrase `GuidePanel.kt:609`).
- Acceptation : « Écouter seul » sur un pad sans coup dit qu'il n'a pas encore de coup ; il n'annonce jamais une boucle quand rien ne joue.
- Tests rouges : `Cherche18RythmeMuetTest#aPadWithoutAnyHitIsNotSaidToPlayInALoop` (témoin vert : `#control_aPadWithAHitLoops`)

### C18-rythme-192 (gêne) « Sans les envois » perd la réverbe et l'écho des courbes, des lancers, d'« Espace » et des couches
- Écran : Exporter, un fichier par piste, « Avancé »
- Gestes : Donner de la réverbe à une piste par une courbe d'envoi, par un « Lancer » écrit dans la chanson, par la macro « Espace » ou par l'envoi d'une de ses couches (l'envoi de la tranche reste à 0) → Exporter un fichier par piste, « sans les envois (réverbe et écho à part) ».
- Vu : Aucun fichier « reverbe » ni « echo » : l'effet a disparu, les pistes additionnées ne redonnent plus le morceau. Avec un envoi réglé à la main, le fichier existe.
- Cause : `RhythmViewModel.kt:12109-12112` : `returnStems` ne regarde que les envois enregistrés des tranches (`sends`), alors que le moteur nourrit aussi les bus par la courbe (`Engine.cpp:1466`), par « Espace » et par les lancers (`Mixer.cpp:517-524`), et par les envois des couches (`TrackLayer.sends`, `Layers.kt:82-83`). Piège : une courbe restée à 0 ne doit pas créer un fichier muet (sans test aujourd'hui : en ajouter un à la réparation).
- Acceptation : Les fichiers « sans les envois » additionnés redonnent tout le morceau, quelle que soit la façon dont la réverbe ou l'écho a été mis.
- Tests rouges : `Cherche18RythmeEnvoisTest#theReverbOfASendCurveHasItsFile`, `#theReverbOfTheSpaceMacroHasItsFile`, `#theEchoOfAThrowHasItsFile` ; `Cherche18RythmeEnvoisCouchesTest#theReverbOfALayerHasItsFile`, `#theEchoOfALayerHasItsFile`

### C18-rythme-193 (détail) Le casque d'une partie de la chanson ne dit pas que la chanson dépasse la boucle
- Écran : Remix, les quatre parties de la chanson
- Gestes : Sur une boucle courte, une longue chanson aux quatre parties coupées → casque (seul) sur une partie.
- Vu : La chanson se remet à jouer et rien n'est dit. Le haut-parleur de la même partie, lui, dit « La chanson dure … de plus que ta boucle » et offre « Allonger le morceau ».
- Cause : `RhythmViewModel.kt:6925` `toggleStemSolo` ne passe pas par `sayRemixPastEnd`, contrairement à `toggleStemMute` (`:6895-6900`).
- Acceptation : Le casque qui fait réentendre une chanson plus longue que la boucle le dit, avec « Allonger le morceau », comme le haut-parleur.
- Test rouge : `Cherche18RythmeEnvoisTest#theHeadphonesOfAPartSayTheSongRunsPastTheLoop`

### C18-rythme-194 (grave) « Fondu de sortie » sur une partie d'une mesure éteint tout le morceau avant elle
- Écran : Structure, fiche d'une partie
- Gestes : Une dernière partie d'une mesure (longueur 1, « Couper la partie », « Fill à la fin ») → « Fondu de sortie ». Autre essai : « Fondu d'entrée » sur la même partie.
- Vu : Fondu de sortie : toutes les mesures d'avant jouent presque sans son (volume général à 0,08 dès la première). Fondu d'entrée : « Fait », mais la mesure commence à plein volume.
- Cause : `PartIntents.kt:306-330` `fade` : sur une mesure, le point de début et le point de fin tombent sur la même mesure, le second écrase le premier et rien ne tient le niveau d'avant.
- Acceptation : Un fondu demandé sur une partie d'une mesure s'entend dans cette mesure seulement ; tout ce qui la précède garde son volume.
- Tests rouges : `Cherche18RythmeModelMesureTest#aFadeOutOnOneBarLeavesTheSongBeforeItAlone`, `#aFadeOutOnTheBarOfAFillLeavesTheSongBeforeItAlone`, `#aFadeInOnOneBarStartsLow`

### C18-rythme-195 (gêne) Un volume enregistré au milieu de la chanson change aussi tout le début
- Écran : Courbes, « Enregistrer »
- Gestes : Écouter la chanson, « Enregistrer » les gestes, bouger le volume d'une piste à la deuxième mesure.
- Vu : La première mesure, jouée avant le geste, prend elle aussi le nouveau volume (0,3 au lieu de 0,8) à la réécoute.
- Cause : `RhythmViewModel.kt:6469-6500` `recordGesture` écrit un seul point ; la courbe tient sa première valeur avant lui. `writeTake` (`Performance.kt:400-432`) pose, lui, le point d'avant. À revoir avec le correctif : `BenchEngineTest#aKnobMovedWhileTheSongPlaysWritesOnTheSongsBar` attend un seul point.
- Acceptation : Un volume bougé pendant l'enregistrement change la chanson à partir de la mesure du geste (du temps, pour une courbe au temps) ; les mesures d'avant restent comme on les a entendues.
- Test rouge : `Cherche18RythmeGesteTest#theBarBeforeTheGestureKeepsItsVolume`

### C18-rythme-196 (gêne) « Variation » et « Break » font taire la voix enregistrée de la partie
- Écran : Structure, fiche d'une partie
- Gestes : Une prise de voix posée sur une scène → sur une partie de cette scène, « Variation » (ou « Celle-ci seulement »), ou « Break » après elle.
- Vu : La voix ne joue plus dans cette partie, sans un mot ; batterie et instruments y sont toujours.
- Cause : `PartIntents.kt:195-200` `variationOfPart` et `:252-263` `breakAfter` (sa note promet pourtant que les voix restent) : la partie passe sur une scène neuve, la prise reste attachée à l'ancienne (`AudioTracks.kt:300` `audioPlays`). À regarder avec : « Fin » (`withEnding`) et « + Copie ».
- Acceptation : Une partie qu'on rend différente garde tout ce qu'on y entendait, la voix comprise.
- Test rouge : `Cherche18RythmeModelMesureTest#aPartMadeItsOwnKeepsItsVoice`, `#theBreakAfterAPartKeepsItsVoice`

### C18-rythme-197 (gêne) « Ajouter une fin » annonce une fin, mais sans fondu, quand 16 réglages bougent déjà
- Écran : Structure
- Gestes : Un morceau où 16 réglages ont leur courbe (aucune sur le volume général) → « Ajouter une fin ».
- Vu : Quatre mesures de plus, à plein volume jusqu'au bout, et « Fait : une fin… ».
- Cause : `PartIntents.kt:375` `withEnding` finit par `fadeOut`, qui rend le morceau tel quel quand il n'y a plus de place pour une courbe (`:327`, `?: this`) ; le projet a changé, donc aucun refus n'est dit. `PartIntent.refusal()` (`PartSheet.kt:165-167`) ne donne la raison « 16 courbes » que pour la montée et les fondus : l'ajouter pour la fin. `DECISIONS.md:428` promet : rien ne bouge s'il n'y a plus de place, et un message le dit.
- Acceptation : Quand 16 réglages bougent déjà, « Ajouter une fin » ne change rien et dit pourquoi ; sinon la fin s'éteint jusqu'au silence.
- Test rouge : `Cherche18RythmeModelPleinTest#anEndingWithSixteenCurvesFadesOrIsRefused`

### C18-rythme-198 (gêne) Une version du morceau ramenée fait bouger le nouvel effet avec la courbe de l'ancien
- Écran : « Versions du morceau »
- Gestes : Un filtre sur une piste, avec sa courbe dans le morceau → une version est gardée → remplacer le filtre par un chorus → « Versions du morceau » → « Ramener ».
- Vu : Le chorus reste, mais son premier réglage se met à bouger tout seul avec la courbe du filtre disparu.
- Cause : `SongVersions.kt:126-151` `withSongCurvesOf` regarde seulement si la piste existe, pas quel effet est dans la case ; la version gardée ne retient pas quel effet c'était (`SongVersion`, `:14-24`), il faut donc qu'elle le note (et décider pour les versions déjà gardées).
- Acceptation : Ramener une version ne fait jamais bouger un effet avec la courbe d'un autre ; la courbe revient si le même effet est toujours là.
- Test rouge : `Cherche18RythmeModelPleinTest#aVersionLeavesTheEffectThatReplacedTheOldOneAlone`

### C18-rythme-199 (gêne) « Enregistrer » un réglage de trop ne garde rien et ne dit rien
- Écran : Courbes
- Gestes : 16 réglages bougent déjà → « Enregistrer » les gestes → tourner un 17e bouton pendant la lecture.
- Vu : Le bouton reste où on l'a laissé, pour tout le morceau ; le mouvement n'est pas gardé, et aucun message ; « Automatiser » au doigt long, lui, dit « 16 réglages bougent déjà… ».
- Cause : `RhythmViewModel.kt:6482` `recordGesture` sort sans rien dire à 16 courbes ; le message existe à `:11771`.
- Acceptation : Quand il n'y a plus de place pour un réglage de plus, l'enregistrement du geste le dit, avec la même phrase que « Automatiser ».
- Test rouge : `Cherche18RythmePleinTest#aSeventeenthSettingNotRecordedIsSaid`

### C18-rythme-200 (gêne) « Déplacer ce bout d'une mesure plus tôt » peut le bouger de moins d'une mesure, hors du temps
- Écran : Ligne du temps, pistes du Remix
- Gestes : Une chanson en pistes dont le premier temps n'est pas à zéro → couper une piste à la mesure 2 → sur ce bout, « une mesure plus tôt » deux fois.
- Vu : La seconde fois, le bout glisse d'un tiers de seconde seulement : il joue à côté du rythme, et « plus tard » ne le remet pas en place.
- Cause : `StemEdits.kt:60` `(c.at + by).coerceAtLeast(0.0)` rogne le déplacement au début du fichier au lieu de le refuser ; le bouton reste actif tant que `at > 0` (`TimelineScreen.kt:1965`).
- Acceptation : Un bout de piste ne bouge que d'une mesure entière ; quand il n'y a plus une mesure devant lui, le bouton est gris.
- Test rouge : `Cherche18RythmePleinTest#aPieceNeverMovesByAFractionOfABar`

### C18-rythme-201 (gêne) « Fill à la fin » fait recommencer le passage de la chanson à sa première mesure
- Écran : Structure, fiche d'une partie
- Gestes : Un passage de 4 mesures de la chanson dans la case d'une scène, une partie de 8 mesures → « Fill à la fin ».
- Vu : Sous le fill, le passage saute à son début au lieu de jouer sa quatrième mesure ; les instruments, eux, continuent.
- Cause : `PartIntents.kt:230-233` : la suite (`from`) n'est écrite que pour `partKeys` (`Scenes.kt:481`), qui ne contient pas `SongPart.REMIX`. À regarder avec : `splitSongPart` (`SongTimeline.kt:184`) et `DrumArrangement.kt:149`, même liste.
- Acceptation : Sous un fill de fin, le passage de la chanson continue où il en était.
- Test rouge : `Cherche18RythmeModelMelangeTest#underAFillThePassageOfTheSongGoesOn`

### C18-rythme-202 (gêne) « Énergie » à 4 puis à 3 perd la batterie choisie pour la partie
- Écran : Structure, fiche d'une partie
- Gestes : Une partie seule de sa section, dont la batterie joue celle d'une autre scène (ligne du temps, doigt long sur la batterie, « Changer de partie… », ou prise Live) → « Énergie » 4 → « Énergie » 3 (ou 2, ou 1).
- Vu : La partie joue la batterie de sa propre scène : le choix d'avant est perdu.
- Cause : `PartIntents.kt:473` écrit la couche d'énergie à la place du choix ; `:475` retire la couche sans remettre ce qu'il y avait.
- Acceptation : « Énergie » à 4 puis retour à 3 : la partie joue exactement la batterie d'avant.
- Test rouge : `Cherche18RythmeModelMelangeTest#energyFourThenThreeGivesTheChosenDrumsBack`

### C18-rythme-203 (gêne) « Accords du morceau » oublie les scènes qu'on n'entend que par une prise Live
- Écran : Accords du morceau
- Gestes : Garder une prise Live où une piste joue une autre scène que la partie (ou « Changer de partie… » sur cette piste, dans la ligne du temps) → choisir une suite d'accords → « Appliquer ».
- Vu : Les autres pistes changent d'accords, celle-là garde les anciens : elles jouent faux ensemble.
- Cause : `ChordTrack.kt:26-27` `songScenes` ne lit que `SongPart.scene`, jamais `SongPart.play` ; `withProgression` et `acidPlays` s'en servent. N'ajouter que les scènes entendues par une piste qui suit les accords (ou la 303) : une scène de fill ou de batterie prendrait une ligne dans la feuille et décalerait la suite.
- Acceptation : Une suite d'accords choisie pour le morceau s'applique à toute piste qu'on y entend et qui suit les accords.
- Test rouge : `Cherche18RythmeModelMelangeTest#theChordsMoveASceneHeardThroughATake`

### C18-rythme-204 (gêne) « Fill à la fin » d'une partie sans batterie : « Fait », la partie est coupée, aucun fill
- Écran : Structure, fiche d'une partie
- Gestes : « Énergie » 2 (ou batterie muette dans la partie) → « Fill à la fin ».
- Vu : « Fait : fill… », la partie est coupée en deux et rien ne s'entend de plus.
- Cause : `PartIntents.kt:231` garde `muted` avec la batterie sur la mesure du fill ; le bouton n'est gris que si la partie finit déjà par un fill (`PartSheet.kt`, `partChoices`).
- Acceptation : « Fill à la fin » fait toujours entendre un fill, ou refuse et dit que la batterie de la partie est muette.
- Test rouge : `Cherche18RythmeModelMelangeTest#aFillOnAPartWithoutDrumsIsHeardOrRefused`

### C18-rythme-205 (gêne) « Break » et « Ajouter une fin » après une partie mélangée jouent autre chose, ou du silence
- Écran : Structure, fiche d'une partie
- Gestes : Garder une prise Live où les pistes jouent d'autres scènes que la partie (ou « Changer de partie… » dans la ligne du temps) → « Break après » elle, ou « Ajouter une fin ».
- Vu : Les mesures ajoutées jouent le contenu de la scène de la partie, pas ce qu'on y entendait : du silence si cette scène est vide.
- Cause : `PartIntents.kt:256` `breakAfter` et `:343` `withEnding` : `copyScene(part.scene…)` sans regarder `part.play`.
- Acceptation : Le break et la fin reprennent ce qu'on entend dans la partie qui précède.
- Tests rouges : `Cherche18RythmeModelMelangeTest#theBreakAfterATakeIsHeard`, `#theEndingAfterATakeIsHeard`

### C18-rythme-206 (détail) « Ajouter un Couplet » garde la mélodie de la première piste
- Écran : Structure, fiche d'une partie (tant qu'aucune scène ne s'appelle Couplet)
- Gestes : Un Drop avec batterie, basse et une mélodie sur la première piste → « Ajouter un Couplet ».
- Vu : Le Couplet joue encore cette mélodie ; celles des autres pistes sont parties.
- Cause : `PartIntents.kt:553-557` `withCouplet` vide `trackNotes` et la 303, jamais `synthNotes` (la première piste) ; sa note dit « its drums and its basses only ».
- Acceptation : Le Couplet ajouté ne garde que la batterie et les basses, quelle que soit la piste de la mélodie ; si la première piste est la basse, elle reste.
- Test rouge : `Cherche18RythmeModelMelangeTest#theCoupletDropsTheFirstTracksMelody`

### C18-rythme-207 (gêne) « Break après » une partie de kick et de basse seuls : des mesures de silence
- Écran : Structure, fiche d'une partie
- Gestes : Une partie qui n'a qu'un kick et une basse → « Break après · 4 mes. » (ou 8).
- Vu : Quatre (ou huit) mesures muettes au milieu du morceau, annoncées comme un break.
- Cause : `PartIntents.kt:256-259` `breakAfter` retire le kick et toutes les basses sans regarder s'il reste un son ; `withEnding` (`:355-360`) a ce garde-fou.
- Acceptation : Le break laisse toujours au moins un son, comme « Ajouter une fin » ; une voix enregistrée ou la chanson du Remix compte comme un son.
- Test rouge : `Cherche18RythmeModelMelangeTest#theBreakAfterKickAndBassAloneIsHeard`

### C18-rythme-208 (gêne) « Humaniser » arrête l'arpège (ou le balayage) d'une piste d'accords
- Écran : Piano roll
- Gestes : Une piste d'accords, « Jeu des accords » sur un arpège ou un balayage → tout sélectionner → « Humaniser (temps moins raide) ».
- Vu : L'arpège s'arrête ou perd des notes ; s'il ne reste plus deux notes au même départ, les boutons du jeu des accords passent au gris, comme s'il n'y avait plus d'accord.
- Cause : `NoteEdits.kt:78-85` `humanize` décale chaque note au hasard, une par une ; or le jeu des accords (`Harmony.kt:226-228`) et `hasChords` (`NoteEdits.kt:166`) demandent des débuts strictement égaux. L'humaniseur de l'assistant (`MelodyBuilder.kt`) fait déjà un seul décalage par position.
- Acceptation : Après « Humaniser », un accord reste un accord : son arpège ou son balayage continue de jouer.
- Test rouge : `Cherche18RythmeModelBriquesTest#aHumanisedChordStillPlaysItsArpeggio`

### C18-rythme-209 (gêne) Une chanson mise en briques dans un projet en 3/4 : la fin manque et les parties tombent à côté
- Écran : Mettre une chanson dans mon projet (« briques »)
- Gestes : Projet en 3/4 (ou 5/4) sans structure → « Mettre … dans mon projet », chanson entière, « briques » cochée.
- Vu : En 3/4, chaque brique dure les trois quarts de sa partie : « Refrain » commence avant le refrain et le dernier quart de la chanson n'est pas joué, alors que la feuille promet « Ton morceau va s'allonger pour durer autant que la chanson » ; en 5/4, du silence à la fin.
- Cause : `SongSections.kt:115` recopie les mesures de quatre temps de la chanson comme des mesures du projet ; sans briques, la conversion est faite (`Remix.kt:226`). Appelé par `useSong` (`RhythmViewModel.kt:6862`). Arrondir chaque frontière cumulée, la dernière vers le haut, une mesure au moins par partie.
- Acceptation : Dans un projet qui ne compte pas quatre temps, les briques tiennent toute la chanson et chacune commence avec sa partie, à une mesure près.
- Tests rouges : `Cherche18RythmeModelBriquesTest#inThreeTheBricksHoldTheWholeSong`, `#inThreeTheChorusBrickStartsOnTheChorus`

### C18-rythme-210 (gêne) « Piste par piste » fabrique un fichier muet pour une prise d'une autre scène
- Écran : Partager, « Piste par piste »
- Gestes : Une voix enregistrée sur la scène B → afficher la scène A dans un projet sans morceau (ou un morceau qui ne joue que A) → Partager → « Piste par piste ».
- Vu : Un fichier « voix » entièrement silencieux au milieu des autres, et la ligne « Sans fichier : … (vide) » ne nomme pas la voix.
- Cause : `StemExports.kt:59` `stripSounds` regarde seulement si la piste a une prise, jamais la scène de cette prise, alors que l'écoute la suit (`AudioTracks.kt:300-304` `audioPlays`). « Prêt à partager ? » lit la même liste (`ShareSheet.kt:241`).
- Acceptation : « Piste par piste » ne fait un fichier que pour les pistes qu'on entend ; les autres sont nommées « (vide) ».
- Tests rouges : `Cherche18RythmeFichiersTest#aVoiceOfAnotherSceneMakesNoSilentFile`, `#aVoiceOfASceneTheSongNeverPlaysMakesNoSilentFile`

### C18-rythme-211 (détail) « Piste par piste » fabrique un fichier « effets-live » muet pour une montée dessinée dans une autre scène
- Écran : Partager, « Piste par piste »
- Gestes : Une courbe de riser (ou de montée) gardée d'une prise Live, passée « Par partie » dans Mix › Courbes, remplie sur la scène B seulement → afficher la scène A → « Piste par piste ».
- Vu : Un fichier « effets-live » entièrement silencieux.
- Cause : `StemExports.kt:122-127` `hasLiveNoises` accepte la valeur de n'importe quelle scène ; la lecture ne prend que celle de la scène jouée (`Automation.kt:221` `valuesFor`).
- Acceptation : Le fichier « effets-live » n'existe que si la scène ou le morceau exporté fait entendre un de ces effets.
- Test rouge : `Cherche18RythmeFichiersTest#aRiserOfAnotherSceneMakesNoSilentFile`

### C18-rythme-212 (gêne) « Rejouer la basse en notes » écrit dans une autre partie si la partie affichée change pendant le calcul
- Écran : Remix
- Gestes : « Rejouer la basse en notes » (ou la voix, ou « Rejouer la basse sur l'Acid 303 ») dans la partie A → passer à la partie B avant la fin ; avec « Suivre » allumé, la lecture change de partie toute seule.
- Vu : Les notes arrivent dans la partie B, et la partie A n'a rien ; vers l'Acid 303, c'est le motif de la partie B qui est remplacé.
- Cause : `RhythmViewModel.kt:7214-7292` `stemToNotes` choisit la longueur et le passage d'après la partie du départ, puis écrit dans la partie affichée à l'arrivée. Une prise de notes, elle, reste dans la partie où elle a commencé (`:9658`).
- Acceptation : Les notes tirées de la chanson arrivent dans la partie où on les a demandées, même si une autre est affichée entre-temps.
- Tests rouges : `Cherche18RythmePendantTest#theBassFallsInTheSceneItWasAskedInEvenWhenAnotherIsShown`, `#theBassOnThe303NeverReplacesAnotherScenesPattern`

### C18-rythme-213 (gêne) « Depuis ma prise » et « Tout le morceau » partent d'une partie où la prise est coupée
- Écran : Pistes audio, carte de la prise : bouton « ▶ Depuis ma prise » et réglage « Où elle joue »
- Gestes : Chanson A, A avec une voix gardée sur A → frise : toucher le bloc de la voix dans la première partie (elle s'y tait) → « ▶ Depuis ma prise », ou « Où elle joue » › « Tout le morceau ».
- Vu : La lecture part d'une partie où la voix est coupée ; avec « Tout le morceau », la prise recule au début de cette partie coupée : on n'en entend plus rien si elle tient dans cette partie, il en manque le début si elle est plus longue. Même chose pour une voix de la scène B lancée par-dessus la scène A dans une prise du Live : « Depuis ma prise » joue la scène B seule, hors du morceau, et « Tout le morceau » met la prise à la mesure 1.
- Cause : `rhythm/RhythmViewModel.kt:2150-2159` (`setAudioSong`) et `rhythm/RhythmViewModel.kt:2217-2222` (`playFromTake`) prennent la première partie qui porte la scène de la prise, alors que l'écoute suit `audioPlays` (`AudioTracks.kt:300-304`), qui tient compte des pistes coupées et lancées partie par partie.
- Acceptation : « Depuis ma prise » et « Tout le morceau » partent de la première partie où l'on entend la prise.
- Tests rouges : `Cherche18RythmeDepuisPriseTest#fromMyTakeStartsWhereTheTakeIsHeard`, `#theWholeSongKeepsTheTakeHeard`, `#fromMyTakeFindsTheVoiceLaunchedOverAnotherScene`, `#theWholeSongFindsTheVoiceLaunchedOverAnotherScene`

### C18-rythme-214 (gêne) « Calage de la chanson au tempo… » tourne sans fin quand le tempo sort de la plage pendant le calcul
- Écran : Remix, barre « Calage de la chanson au tempo… »
- Gestes : Chanson en place à 120 → passer le tempo à 130 → pendant la barre de calage, descendre à 50. Ou bien : chanson calée à 130 → 135 → pendant la barre, revenir à 130.
- Vu : À 50, le mot « trop loin » s'affiche, mais la barre de calage reste, même le calcul fini. En revenant à 130 (déjà calé), même barre sans fin.
- Cause : `rhythm/RhythmViewModel.kt:6549-6553` (`stretchStems`) sort sans annuler le calcul en cours ni baisser `_remixStretching` ; ce calcul, devenu inutile, sort à son tour en `:6564-6567` sans le baisser. Second cas : `pushRemix` (`:6650`) n'appelle pas `stretchStems` quand la copie à 130 est déjà prête ; le calcul pour 135 n'est donc pas annulé et sort de même.
- Acceptation : Quand le tempo est trop loin pour caler la chanson, l'appli le dit et la barre de calage disparaît ; elle disparaît aussi quand je reviens à un tempo déjà calé.
- Tests rouges : `Cherche18RythmeCalculTest#theFittingEndsWhenTheTempoGoesOutOfReach`, `Cherche18RythmeDrapeauxTest#theFittingEndsWhenTheTempoIsTakenBack`

### C18-rythme-215 (gêne) Un kit intégré choisi pendant qu'un pack se charge est remplacé par le pack
- Écran : Rythme, « Kit ▾ »
- Gestes : « Kit ▾ » → un pack téléchargé → aussitôt « Kit ▾ » → « Studio ».
- Vu : « Studio » est mis, puis les pads prennent les sons du pack demandé avant. L'appli annonce « Fait : kit (nom du pack) sur les 16 pads », sans dire que « Studio » vient d'être remplacé.
- Cause : `rhythm/RhythmViewModel.kt:7834-7885` (`chooseKit`) : les kits intégrés ne regardent pas si un kit se charge (un second pack, lui, est refusé par « Patiente un instant… », `:8013-8017`) ; à la fin du chargement `putKit` (défini en `:7892`, appelé en `:8036`) écrit les 16 pads sans vérifier que le kit est toujours voulu. Même trou pour « Trap (808) », « Drill (808) » et « Drum & bass » (`:7859-7887`), et quand c'est un kit General MIDI qui se charge (`loadKit`, lu, pas joué).
- Acceptation : Le dernier kit choisi est celui qui joue, ou l'appli dit de patienter.
- Test rouge : `Cherche18RythmeCalculTest#theLastKitChosenIsTheOneOnThePads`

### C18-rythme-216 (détail) Un passage refait est perdu si la piste est vidée pendant « Écriture de la prise… »
- Écran : Pistes audio, « Refaire » puis ⋮ › « Vider la piste »
- Gestes : « Refaire » une mesure → pendant « Écriture de la prise… », ⋮ › « Vider la piste » (ou « Supprimer la piste » : même chemin, `:2821`, lu, pas joué).
- Vu : Le passage chanté n'est nulle part : ni sur la piste, ni dans les autres prises, ni proposé à la réouverture. Annuler rend l'ancienne prise, pas le passage.
- Cause : `rhythm/RhythmViewModel.kt:2822` (`placePunch`) abandonne sans rien dire quand la prise a changé pendant le raccord (la vérification de `:2801` a déjà passé), puis `:2829-2831` efface la note de secours.
- Acceptation : Un passage que l'on vient de chanter est gardé, ou « Vider la piste » et « Supprimer la piste » attendent la fin de l'écriture.
- Test rouge : `Cherche18RythmeCalculTest#aRedoneBarIsNeverLostWhenTheTrackIsEmptied`

### C18-rythme-217 (gêne) « Tous les pads » : la page tourne sous le doigt pendant qu'on pose les coups
- Écran : Rythme, « Tous les pads »
- Gestes : Boucle de 2 mesures ou plus, la musique joue, « Suivre » allumé (réglage de départ). Ouvrir « Tous les pads » et toucher une case.
- Vu : La grille passe à la mesure suivante : le coup posé quitte l'écran et le prochain toucher tombe dans une autre mesure. La grille d'un seul pad, elle, garde exprès la mesure touchée.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt:966` (`AllPadsGrid` reçoit la mesure sans moyen de la retenir) et `:1988` (toucher une case ne touche pas à `chosenBar`), alors que `:1005-1009` et `:1108-1111` la retiennent pour un seul pad. Voisins : 68 et 69 (autres gestes). Lu, pas joué : un glissé le long d'une ligne est coupé de la même façon quand la page tourne (`RhythmScreen.kt:1940`, `pointerInput(lane, bar, …)`) ; la réparation doit couvrir le glissé aussi.
- Acceptation : Dans « Tous les pads », musique en marche, je touche une case : la mesure que je remplis reste à l'écran, comme avec un seul pad.
- Test rouge : `Cherche18RythmePageTest#aCellTouchedAmongAllThePadsHoldsItsBar`

### C18-rythme-218 (détail) Instruments : la famille ouverte reste celle de la piste d'avant
- Écran : Synthé, carte « Instrument », banque d'instruments
- Gestes : Une piste joue un piano, une autre un violon de la même banque. Ouvrir la première, puis passer à la seconde.
- Vu : La liste montre toujours les pianos, aucune tuile n'est marquée ; seul le texte dit « Joue : Violon ».
- Cause : `app/src/main/java/com/pocketstudio/app/instruments/InstrumentPanel.kt` (`Browser` : `var family by rememberSaveable { … }` sans clé, donc lue une seule fois). `sounds/SoundBrowser.kt:128-129` suit la piste, exprès. Voisin : 54 (autre état).
- Acceptation : Je passe à une autre piste : la liste s'ouvre sur la famille de son instrument, sa tuile marquée.
- Test rouge : `Cherche18RythmePageTest#theListShowsTheInstrumentOfTheTrackShown`

### C18-rythme-219 (gêne) « Refaire » un passage, appli fermée : la voix n'est plus que le passage refait
- Écran : Pistes audio, « Refaire »
- Gestes : Une piste porte une voix de 4 mesures. « Refaire » la mesure 2, puis fermer l'appli pendant l'enregistrement, ou pendant « Écriture de la prise… ». Rouvrir le projet.
- Vu : La piste ne joue plus que le nouvel enregistrement, dans une boucle recalculée sur sa longueur ; le reste de la voix ne sonne plus. L'appli dit pourtant « Ta dernière prise a été gardée ». L'ancienne voix reste dans « Prises ».
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:2661-2690` (`takeRequest` note la prise remplacée, jamais le passage) et `:12883-12886` (l'appli qui se ferme finit la prise ainsi) ; `PendingTake` (`project-model/src/main/kotlin/com/pocketstudio/model/Takes.kt:28-45`) n'a pas de champ pour le passage ; à la réouverture `withTake` (`Takes.kt:51`) remplace tout le clip, alors que `placePunch` (`RhythmViewModel.kt:2798`) raccorde les deux.
- Acceptation : Je refais une mesure et l'appli se ferme : à la réouverture, ma voix est entière, avec la mesure refaite à sa place (ou ma voix d'avant, la nouvelle prise rangée dans « Prises »).
- Tests rouges : `Cherche18RythmeFermeTest#aPassageSungAgainKeepsTheRestOfTheVoiceWhenTheAppCloses`, `#aPassageSungAgainKeepsTheRestOfTheVoiceWhenTheAppClosesDuringTheRecording`

### C18-rythme-220 (grave) « Piste par piste » : une prise changée pendant la fabrication, et le fichier de la voix est muet
- Écran : Mixeur, export « Piste par piste »
- Gestes : Lancer « Piste par piste ». Pendant que les premiers fichiers se font, aller dans Pistes audio, « Prises », et choisir une autre prise de la voix.
- Vu : Le fichier de la voix est livré sans aucun son ; l'export dit que tout s'est bien passé.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:12508` (`describe` va rechercher les sons en mémoire à chaque fichier, avec le projet du départ) et `:2202` (`chooseTake` appelle `padSamples.prune`, qui retire de la mémoire la prise du départ) ; `pushAudio` (`:2024`) installe alors « aucun son » sans rien dire. Les autres `prune` (`:2248`, `:2790`, `:2833`, `:3066`, `:5942`) ont le même effet. Même famille que 94, autre victime : un fichier livré.
- Acceptation : Je change de prise pendant que mes fichiers se font : le fichier de la voix a bien la voix du moment où j'ai lancé l'export.
- Test rouge : `Cherche18RythmePistesSepareesTest#theVoicesFileHasItsSoundWhenAnotherTakeIsChosenMeanwhile`

### C18-rythme-221 (gêne) « Piste par piste » annulé : des fichiers restent dans Musique
- Écran : Mixeur, export « Piste par piste »
- Gestes : Lancer « Piste par piste », puis « Annuler » pendant que les fichiers se rangent, un premier fichier étant déjà copié.
- Vu : L'appli ne montre aucun résultat, mais des pistes sont dans Musique › BenStudio et dans « Mes fichiers ». Recommencer en ajoute un second jeu.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:12697-12703` (copie fichier par fichier) et `:12722-12725` (l'annulation n'efface que les fichiers du cache) ; `copyToMusic` (`app/src/main/java/com/pocketstudio/app/export/WavExporter.kt:67-103`) ne rend pas l'adresse de la copie. Noté sans preuve ni lot dans `docs/REVIEW.md:886` (« Mineurs restants ») ; ici il est joué.
- Acceptation : J'annule l'export : rien n'en reste dans « Mes fichiers ».
- Test rouge : `Cherche18RythmePistesSepareesTest#aCancelledExportLeavesNothingInMyFiles`

### C18-rythme-222 (détail) « Piste par piste » : le nom d'une piste en hindi est abîmé dans le nom du fichier
- Écran : Mixeur, export « Piste par piste »
- Gestes : Nommer une piste « हिंदी », puis « Piste par piste ».
- Vu : Le fichier dit « ह-द » : les signes voyelles deviennent un tiret. Le nom du projet, dans le même nom de fichier, est juste.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/StemExports.kt:71` (`[^\p{L}\p{N}]+` oublie `\p{M}`, que `WavExporter.fileName` garde exprès).
- Acceptation : Une piste nommée « हिंदी » donne un fichier qui porte ce nom, entier.
- Test rouge : `Cherche18RythmePistesSepareesTest#theFileSaysTheTracksNameInHindi`

### C18-rythme-223 (détail) Téléphone plein pendant une prise : la prise annulée revient à la réouverture
- Écran : Pistes audio
- Gestes : Téléphone plein : enregistrer une prise sur une piste vide (la sauvegarde du projet échoue). Faire de la place, « Annuler » la prise, laisser le projet se sauver, le rouvrir.
- Vu : La prise annulée est de retour sur sa piste, avec « Ta dernière prise a été gardée ».
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:2780-2786` : la note d'attente ne part que si cette sauvegarde-là réussit ; aucune sauvegarde suivante ne l'enlève.
- Acceptation : J'annule une prise : elle ne revient pas toute seule, même si le téléphone était plein quand je l'ai faite.
- Test rouge : `Cherche18RythmeFermeTest#aTakeUndoneStaysUndoneAfterAFullPhone`

### C18-rythme-224 (grave) Accords seulement essayés : ils s'enregistrent dans le morceau dès que la musique passe à la partie suivante
- Écran : « Accords du morceau » (Session)
- Gestes : Morceau de deux parties, une piste qui suit les accords. Toucher une progression (la musique part toute seule), laisser le morceau arriver à la deuxième partie, passer à une autre appli ; Android ferme Pocket Studio. Rouvrir.
- Vu : Les accords essayés sont dans le morceau, sans « Appliquer » ; aucun ↶ ne rend les notes d'avant.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:11561` : la session n'écrit le morceau d'avant que si le projet est exactement l'essai (`p === chordCandidate`) ; suivre la partie jouée change ce projet (`:4505`, aussi `:4295` et `:11314`). G2 (`docs/REVIEW.md:860`, qui a remplacé l'accord donné en DECISIONS:483) revient donc dès qu'il y a deux parties. À couvrir aussi, lu sans être joué : « ⟳ Partie » qui s'allume (227) change le projet de la même façon.
- Acceptation : J'essaie des accords pendant que tout le morceau joue et je quitte sans « Appliquer » : je retrouve mes accords d'avant.
- Test rouge : `Cherche18RythmeAccordsEssayesTest#chordsOnlyTriedAreNotSavedWhenTheSongMovesOn`

### C18-rythme-225 (gêne) Un son qui arrive sur un pad pendant un essai d'accords est effacé par « Annuler », et ↶ ramène les accords refusés
- Écran : « Accords du morceau » (Session), Pads
- Gestes : Envoyer un son sur un pad, ouvrir aussitôt « Accords du morceau » et toucher une progression ; le son arrive ; « Annuler ». Puis ↶.
- Vu : Le son placé a disparu sans un mot. ↶ remet les accords qui viennent d'être refusés.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:11659` (et `:11591` au deuxième essai) : « Annuler » remet le projet entier d'avant l'essai, alors que le son est entré entre-temps comme une vraie étape (`:8780`, un kit en `:7761`), dont la version d'avant contient les accords essayés. La limite acceptée (`:11574`, REVIEW:866) ne parle que d'un réglage bougé entre deux essais.
- Acceptation : Je refuse des accords : seuls les accords reviennent en arrière, le son que j'ai placé reste, et ↶ ne ramène jamais les accords refusés.
- Tests rouges : `Cherche18RythmeAccordsEssayesTest#theSoundLandedDuringTheTryStays`, `Cherche18RythmeAccordsEssayesTest#undoNeverBringsBackRefusedChords`

### C18-rythme-226 (détail) Un son en route vers une piste audio supprimée se pose sur la piste créée après
- Écran : Pistes audio
- Gestes : Envoyer un son sur une piste audio (un long fichier du téléphone laisse le plus de temps), supprimer cette piste avant qu'il arrive, en ajouter une neuve.
- Vu : Le son atterrit sur la piste neuve, que personne n'a visée.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:2133` : la piste est retrouvée par son numéro seul, et une piste neuve reprend le premier numéro libre (`AudioTracks.kt:253`).
- Acceptation : Je supprime la piste qui attendait un son : ma piste neuve reste vide.
- Test rouge : `Cherche18RythmeAccordsEssayesTest#aSoundWhoseTrackIsGoneIsNotPlacedOnAnotherTrack`

### C18-rythme-227 (gêne) Accords essayés pendant que le morceau joue : il se met à tourner en boucle sur la partie entendue
- Écran : « Accords du morceau » (Session)
- Gestes : Morceau de deux parties. Le morceau joue déjà : toucher une progression. Ou musique arrêtée : en toucher une (le morceau part), puis une autre pour comparer, ou « Annuler ».
- Vu : « ⟳ Boucler » s'allume toute seule derrière la feuille : la suite du morceau ne vient plus, alors que la feuille dit « tu l'entends tout de suite, sur tout le morceau ».
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:3501-3509` (`loopOnEdit`, appelé en `:10844`) : l'essai, ou son annulation, passe pour une note modifiée à la main dans la partie affichée. DECISIONS:421 ne parle que d'un coup, d'un pas ou d'une note touchés.
- Acceptation : J'essaie des progressions pendant que le morceau joue, j'en compare, j'en refuse : il continue jusqu'au bout, partie après partie.
- Tests rouges : `Cherche18RythmeAccordsEssayesTest#theSongMovesOnWhenItAlreadyPlayed` ; `Cherche18RythmeAccordsEssayesTest#theSongMovesOnAfterASecondTry` ; `Cherche18RythmeAccordsEssayesTest#theSongMovesOnAfterTheChordsAreRefused`

### C18-rythme-228 (gêne) « Piste par piste » dit « (vide) » d'une piste gelée pleine de notes
- Écran : Mix, « Exporter », « Piste par piste »
- Gestes : Morceau avec une piste « Basse » qui a des notes ; « Geler la piste » ; « Exporter », « Piste par piste ».
- Vu : « Sans fichier : Basse (vide) » : la piste n'est pas vide, son son est dans le fichier de sa piste gelée.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/StemExports.kt:55-59` compte une piste gelée comme sans son, et `stemSkips` (`:94-112`) n'a que deux mots : « (coupée) » ou « (vide) ».
- Acceptation : J'exporte piste par piste avec une piste gelée : on ne me dit jamais qu'elle est vide.
- Test rouge : `Cherche18RythmeGeleeTest#aFrozenTrackFullOfNotesIsNotSaidEmpty`

### C18-rythme-229 (détail) « Glisse (808) » éteinte puis rallumée : le temps de glisse réglé est perdu
- Écran : Instruments, « Ton sample »
- Gestes : Régler « Temps de glisse » à 0,30 s ; éteindre « Glisse (808) » pour comparer ; la rallumer.
- Vu : Le temps est revenu à 0,08 s, sans un mot.
- Cause : `app/src/main/java/com/pocketstudio/app/instruments/SampledPanel.kt:80` : éteindre écrit 0 à la place du temps réglé, rallumer met la valeur d'usine.
- Acceptation : J'éteins la glisse puis je la rallume : mon temps de glisse est toujours là.
- Test rouge : `Cherche18RythmeGlisse808Test#theGlideTimeComesBackWithTheGlide`

### C18-rythme-230 (gêne) « Découper en tranches » pendant une prise au micro : « Arrêter » disparaît, le micro continue
- Écran : Rythme, carte du pad (Mode pro)
- Gestes : Un pad avec son propre son : ouvrir « Régler le son », toucher « Micro », puis « Découper en tranches » pendant que ça enregistre.
- Vu : « Enregistrement… » et « Arrêter » ont disparu : rien ne dit que le micro tourne encore (jusqu'à 30 s), et la prise remplace le son qu'on découpe.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt:1588-1592` : la découpe remplace toute la fin de la carte, dont la prise en cours (`:1621`) ; « Découper en tranches » (`:1616`) reste permis alors que « Changer le son » s'éteint.
- Acceptation : Tant que le micro enregistre, je vois « Arrêter » sur la carte du pad, quoi que j'ouvre.
- Test rouge : `Cherche18RythmeCarteDuPadTest#aTakeCanBeStoppedWhateverIsOpened`

### C18-rythme-231 (détail) L'erreur d'un pad s'affiche aussi sur les autres
- Écran : Rythme, carte du pad (Mode pro)
- Gestes : Pad 1 : importer un fichier que l'appli ne sait pas lire. Toucher le pad 2.
- Vu : La carte du pad 2 dit en rouge « Ce fichier n'a pas pu être lu », alors que rien n'y a été essayé.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:10914` (`hitPad`) et `:10963` (`selectPad`) : changer de pad ferme la découpe mais garde l'erreur, qui ne dit pas son pad.
- Acceptation : Une erreur ne se lit que sur le pad où j'ai essayé.
- Test rouge : `Cherche18RythmeCarteDuPadTest#anErrorOfOnePadIsNotShownOnAnother`

### C18-rythme-232 (gêne) Après une fermeture par Android, la feuille du pad 6 revient mais change le son du pad 1
- Écran : Rythme, « Réglages du pad »
- Gestes : Ouvrir la feuille du pad 6, passer dans une autre appli assez longtemps pour qu'Android ferme Pocket Studio, revenir, choisir un son dans la feuille.
- Vu : La feuille dit « Pad 6 », et c'est le pad 1 qui change de son.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt:273` : la feuille est retenue, pas le pad choisi (`RhythmViewModel.kt:524` repart au premier), et le son choisi va sur le pad choisi, pas sur celui de la feuille (`:2322` ; `AppRoot.kt:3510-3514` reçoit le pad de la feuille et ne le transmet pas).
- Acceptation : Un son choisi dans la feuille du pad 6 va sur le pad 6, même après un long détour par une autre appli.
- Test rouge : `Cherche18RythmeCarteDuPadTest#aSheetBroughtBackStillChangesItsPad`

### C18-rythme-233 (gêne) « Refaire » laisse une note de l'ancienne prise si je l'ai retouchée
- Écran : Clavier, carte de la prise finie
- Gestes : Enregistrer une mélodie au clavier. Dans le piano roll du même écran, déplacer une de ses notes. Toucher « Refaire » sur la carte.
- Vu : La note retouchée reste, et la nouvelle prise s'enregistre par-dessus. Lu, non joué : la note que la prise avait remplacée revient en plus.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:10014` : les notes de la prise sont cherchées à l'identique dans `takeNotes`, que `changeNote` (`:8271`) ne met pas à jour.
- Acceptation : quand je touche « Refaire », il ne reste rien de l'ancienne prise, même d'une note que j'ai retouchée ; ou la carte se ferme quand je retouche.
- Test rouge : `Cherche18RythmeCarteDePriseTest#redoTakesTheWholeTakeAwayEvenTouchedUp`

### C18-rythme-234 (gêne) « Refaire » après une version remise efface un coup de la version
- Écran : Structure, carte de la prise finie ; « Versions du morceau »
- Gestes : Avec une version gardée par une prise du Live : enregistrer un coup de pad, remettre la version dans Structure, puis toucher « Refaire » sur la carte, toujours là.
- Vu : Le coup que la version remise avait au même pas du même pad disparaît, sans un mot.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:6291` (`restoreSongVersion`) ferme la carte de la prise du Live, pas celle des notes ; `removeTake` (`:10002`) enlève ensuite par numéro de partie et de pas. Annuler et Rétablir, eux, ferment la carte.
- Acceptation : une version remise garde tous ses coups ; la carte d'une prise d'avant n'est plus proposée.
- Test rouge : `Cherche18RythmeCarteDePriseTest#redoLeavesTheVersionPutBackAlone`

### C18-rythme-235 (détail) « Refaire » écrit les notes d'une piste supprimée dans une piste neuve
- Écran : Clavier, carte de la prise finie ; « Mes pistes »
- Gestes : Sur une piste ajoutée qui a déjà une note, enregistrer par-dessus la même touche. Supprimer la piste, en ajouter une autre, toucher « Refaire ».
- Vu : Les anciennes notes de la piste supprimée apparaissent dans la piste neuve, qui était vide.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:1264` (`removeTrack`) laisse la carte et ses notes remplacées ; la piste neuve reprend le même numéro et `removeTake` (`:10002`) ne regarde que ce numéro.
- Acceptation : une piste neuve reste vide tant que je n'y joue rien.
- Test rouge : `Cherche18RythmeCarteDePriseTest#redoWritesNothingInANewTrack`

### C18-rythme-236 (gêne) Une ambiance tenue pendant le chargement de la chanson se trompe de lecture
- Écran : Remix, bouton « Effets » de la chanson ou d'une piste
- Gestes : Pendant « Chargement des pistes… », tenir une ambiance puis la lâcher. Ou : toucher ▶ pendant le chargement, ouvrir « Effets », tenir et lâcher une ambiance.
- Vu : Dans le premier cas, la chanson part toute seule à la fin du chargement, le doigt levé depuis longtemps. Dans le second, le ▶ demandé est oublié et rien ne part.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:9312` : `auditionFx` appelle `togglePlay()`, qui pendant le chargement arme ou annule l'attente (`:10470-10478`) ; au lâcher, `playing` est faux et rien n'est défait (`:9315-9317`).
- Acceptation : tenir puis lâcher une ambiance ne lance jamais la chanson plus tard, et n'annule pas un ▶ qui attend.
- Tests rouges : `Cherche18RythmeAmbianceChargeTest#anAmbienceLetGoDoesNotStartTheSongLater` ; `Cherche18RythmeAmbianceChargeTest#anAmbienceHeldDoesNotCallOffAWaitingPlay`

### C18-rythme-237 (gêne) Ligne du temps : la partie en boucle est retirée, « Boucle » reste allumé et ▶ ne fait plus rien
- Écran : Structure › ligne du temps, « Boucle », ▶
- Gestes : À l'arrêt, mettre la dernière partie en boucle, puis la retirer (ou annuler l'ajout de cette partie) et toucher ▶.
- Vu : « Boucle » reste allumé, ▶ ne répond plus : ni son ni message, jusqu'à ce qu'on éteigne « Boucle ».
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:4089` : `removeSongPart` (comme ↶ et le retour d'une version) ne touche pas `_songLoop`, écrit seulement par `setSongLoop` (`:4173-4178`) ; `app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt:5188-5189` appelle `playSongPart(l.first)`, qui sort sans un mot (`:4264`).
- Acceptation : Je retire la partie en boucle : « Boucle » s'éteint (ou se réduit à ce qui reste) et ▶ joue le morceau.
- Tests rouges : `Cherche18RythmeResteTest#playStartsTheSongOnceTheLoopedPartIsGone`, `#theLoopGoesWithThePartItCovered`, `#theLoopGoesWhenUndoTakesItsPartAway`

### C18-rythme-238 (gêne) Un fichier MIDI trop long ou à trop de canaux est coupé sans un mot
- Écran : Clavier › « Importer des notes » › « Un fichier MIDI (.mid) »
- Gestes : Importer un morceau entier : plus de 16 mesures, ou plus de canaux de notes qu'il ne reste de pistes libres (8 pistes en tout ; l'appli elle-même écrit 9 canaux avec 8 pistes et la 303).
- Vu : Seules les 16 premières mesures arrivent, le 9e canal manque ; aucun message, l'import a l'air complet. Lu, non joué : les coups de batterie après 16 mesures, ou sans pad correspondant, disparaissent aussi sans un mot (`MidiFile.kt:347-349`).
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/MidiFile.kt:329-335` : ce qui dépasse 16 mesures est filtré et `addTrack(…) ?: return@forEachIndexed` saute le canal en trop ; `importMidi` (app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:12801-12828`) ne le dit pas.
- Acceptation : J'importe un fichier trop grand : l'appli me dit ce qu'elle a laissé de côté.
- Tests rouges : `Cherche18RythmeLimitesTest#aMidiFileTooLongSaysWhatWasLeftOut`, `#aMidiFileWithTooManyChannelsSaysOneWasLeftOut`

### C18-rythme-239 (gêne) « Rejouer la basse en notes » (et la voix, et la 303) ne répond pas sur une partie placée après la fin de la chanson
- Écran : Remix
- Gestes : Séparer une chanson plus courte que le morceau, montrer une partie placée après sa fin (un final ajouté), toucher « Rejouer la basse en notes », « … sur l'Acid 303 » ou « Rejouer la voix en notes ». Pareil pour « Faire un kit avec la batterie » quand « Partir de la mesure N » dépasse la fin.
- Vu : Rien : ni calcul, ni message, ni notes. Les boutons voisins, eux, disent « Ce passage est après la fin du morceau. » quand la mesure choisie est après la fin.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:7213-7226` : `stemToNotes` sort sans un mot quand la partie commence après la fin (`partStart >= source.frames`), et `drumsToKit` (`:7147-7155`, `count <= 0`) aussi ; les voisins parlent (`:7056`, `:7087`, `:7347`).
- Acceptation : Je touche un de ces boutons : j'ai des notes, ou une phrase qui dit pourquoi non.
- Tests rouges : `Cherche18RythmeLimitesTest#replayingAStemAfterTheEndOfTheSongAnswers`, `Cherche18RythmeLimitesTest#aKitFromAfterTheEndOfTheSongAnswers`

### C18-rythme-240 (gêne) Acid 303 : la carte du pas règle un pas qui n'est pas sur la grille
- Écran : Sons › Acid 303, carte sous la grille
- Gestes : Ligne de 2 mesures, toucher le pas 21, puis passer à une partie dont la ligne fait 1 mesure (ou ↶ jusqu'à 1 mesure) et changer la note ou « Accent ».
- Vu : 16 pas à l'écran, aucun choisi, mais la carte dit « Pas 21 » : les réglages ne changent ni la grille ni le son, et chacun ajoute un ↶. Ces réglages invisibles sont gardés et ressortent si on rallonge la ligne.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:10367` : `_selectedAcidStep` n'est ramené dans la ligne que par `setAcidBars` (`:10378`), pas par `selectScene` (`:3691`) ni par ↶/↷ ; `editAcidStep` (`:10394-10397`) et `toggleAcidLock` (`:10400-10406`) écrivent sans vérifier.
- Acceptation : Le pas réglé sous la grille est toujours un pas de la ligne à l'écran.
- Tests rouges : `Cherche18RythmeResteTest#the303StepIsOnTheLineShownAfterAnotherPart`, `#the303StepIsOnTheLineShownAfterUndo`

### C18-rythme-241 (détail) 24 parties prises : « vide-en une pour recommencer », je le fais, et l'appli refuse encore
- Écran : Menu « Partie à modifier » › « Nouvelle partie vide »
- Gestes : Avec 24 parties remplies, toucher « Nouvelle partie vide », vider la partie montrée comme demandé, toucher de nouveau « Nouvelle partie vide ».
- Vu : Le même refus, alors qu'une partie vient d'être vidée ; il faut d'abord en montrer une autre, ou la supprimer. Lu, non joué : si le morceau joue la partie vidée, le refus reste même depuis une autre partie.
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt:437` : `firstEmptyScene` écarte la partie montrée (`it != scene`), la seule que « Vider » sait vider ; message : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:3810-3815`.
- Acceptation : Je vide une partie comme l'appli le demande : elle ne me refuse plus la nouvelle partie.
- Test rouge : `Cherche18RythmeLimitesTest#emptyingAPartAsToldMakesRoomForANewOne`

### C18-rythme-242 (gêne) « Versions du morceau » › « Ramener » pendant un enregistrement : la feuille se ferme, rien ne revient, rien n'est dit
- Écran : Mon morceau › « Versions du morceau »
- Gestes : Lancer une prise de notes, de pads, de 303 ou de micro (●), ouvrir « Versions du morceau », toucher « Ramener ».
- Vu : La feuille se ferme comme quand ça marche, le morceau n'a pas changé, et aucune phrase ne le dit. Déplacer une partie pendant la même prise dit, lui, d'arrêter d'abord l'enregistrement.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:6291-6292` : `restoreSongVersion` sort sans un mot pendant une prise (`moveScene`, `:3764`, parle) ; `app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt:1797` et `:5037`, `app/src/main/java/com/pocketstudio/app/live/LiveScreen.kt:401` ferment la feuille avant de demander.
- Acceptation : Je touche « Ramener » : la version revient, ou l'appli me dit d'arrêter d'abord l'enregistrement.
- Test rouge : `Cherche18RythmeVersionPriseTest#aVersionAskedForDuringATakeComesBackOrSaysWhy`

### C18-rythme-243 (détail) « Solo actif… Tout désactiver » casse « Écouter seule » sur la même piste : tout s'entend, le bouton reste allumé
- Écran : Bandeau « Solo actif » sous la barre du haut (pastille en paysage), « Écouter seule » allumé dans Mix simple ou sur une piste audio à plusieurs prises
- Gestes : En Mode avancé, mettre une piste en solo (casque du Mixeur ou de la ligne du temps) ; ouvrir Pistes audio (piste à plusieurs prises), ou passer en Mode simple › Mix simple ; toucher « Écouter seule » sur cette même piste, puis « Tout désactiver » sur le bandeau.
- Vu : Toute la musique revient alors que « Écouter seule » est encore allumé. Enlever le même solo par « Seule ✓ » dans les réglages de la piste laisse, lui, la piste seule.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:8972-8980` : `clearSolos` retire le solo du moteur sans rappeler `applyAlone()`, que `pushStrip` (`:9074`) rappelle.
- Acceptation : Tant que « Écouter seule » est allumé, je n'entends que cette piste.
- Test rouge : `Cherche18RythmeSoloSeulTest#theBannerLeavesTheTrackListenedAloneAlone`

### C18-rythme-244 (détail) Un son que l'appli a nommé elle-même reste en français sur le clavier quand l'appli est dans une autre langue
- Écran : Synthé › le son joué au clavier (« Sample »), et le nom du son sur la piste.
- Gestes : Appli en anglais ; enregistrer un son au micro sur un pad, puis « Jouer ce sample au clavier ».
- Vu : Le pad dit « Mic 21:14:05 », le clavier et la piste disent « Micro 21:14:05 » : deux noms pour le même son.
- Cause : `app/src/main/java/com/pocketstudio/app/instruments/SampledPanel.kt:48` et `project-model/src/main/kotlin/com/pocketstudio/model/Tracks.kt:62` montrent le nom gardé tel quel ; le pad passe par `DefaultNames.shownSample`.
- Acceptation : Dans une autre langue, un son nommé par l'appli porte le même nom traduit sur le pad, sur la piste et sur le clavier ; un nom que j'ai écrit ne change pas.
- Tests rouges : `Cherche18RythmeNomTraduitTest#theKeyboardPanelNamesTheSoundAsThePadDoes`, `#theTracksSoundIsNamedAsThePadIs`

### C18-rythme-245 (détail) Le petit voyant d'un pad ne suit pas la boucle propre du pad : allumé pour un coup jamais joué, éteint pour un coup qu'on entend
- Écran : Rythme, les 16 pads.
- Gestes : Un coup au pas 13 d'un pad, puis « Ce pad boucle sur » ramené à 12 pas (quatre fois « − », le pad choisi, hors « Tous les pads »). Cas inverse : un pad qui boucle sur 24 pas, un coup au pas 21, et la batterie ramenée à une mesure.
- Vu : Premier cas : le voyant (« ce pad a des coups ») reste allumé alors que le pad ne joue plus jamais. Second cas : le pad sonne et son voyant est éteint.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt:471` compare à la longueur du motif (`project.drums.steps`) et pas à celle du pad (`DrumLane.loopSteps`).
- Acceptation : Le voyant d'un pad est allumé exactement quand le pad a au moins un coup qui se joue.
- Tests rouges : `Cherche18RythmeVoyantTest#aPadWhoseOnlyHitIsPastItsLoopHasNoLight`, `#aPadStillHeardPastTheShortenedLoopKeepsItsLight`

### C18-rythme-246 (gêne) Un pad écouté seul se tait après l'essai d'une ambiance, alors que l'écran dit qu'il joue seul
- Écran : Guide › la fiche d'un pad › « Écouter seule », puis « Régler les effets ».
- Gestes : Écouter un pad sans effet à lui (le kick) tout seul, ouvrir ses effets, tenir une ambiance, la lâcher.
- Vu : Plus rien ne sonne, le bouton est toujours sur « ■ ». Le son revient seulement au réglage de mixage suivant.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:9324-9329` (`pushHeard`) rend le pad au bus de la batterie sans regarder l'écoute seule, qui a mis ce pad en solo ; ce solo coupe le bus (`engine/src/main/cpp/core/Mixer.cpp:492`).
- Acceptation : Quand je lâche une ambiance essayée sur un pad écouté seul, j'entends encore ce pad seul, comme avant l'essai.
- Test rouge : `Cherche18RythmeMoteurTest#aPadHeardAloneIsStillHeardOnceTheAmbienceIsLetGo`

### C18-rythme-247 (gêne) Une courbe enlevée, vidée ou privée de son dernier point pendant la lecture laisse le réglage là où elle l'avait mis
- Écran : Mix › « Courbes » (ou « Courbes et effets »).
- Gestes : Une courbe qui ferme le filtre de la 303 (ou un bouton du Synthé, ou de Plaits), ▶, puis « Supprimer » ou « Vider » pendant que ça joue. Ou une courbe de volume avec un seul point à 0, ▶, deux touches rapides sur ce point.
- Vu : Le son reste fermé (ou la piste muette) alors que le bouton montre sa valeur d'origine. ■ puis ▶ le répare. « Supprimer » et « Vider » rendent les réglages du mixage, pas les boutons de la 303, du Synthé et de Plaits.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:6447-6457` (`removeAutomation`, `clearAutomation`) et `:6394-6407` (`setAutomationMode`) ne renvoient que le mixeur (`pushMixer`), jamais les boutons de la 303, du Synthé et de Plaits ; `:6408-6431` et `:6460-6468` (`setAutomationSongPoint`, `editAutomationLane`, `setAutomationPoint` avec `null`) n'envoient que le point effacé. Le moteur saute une courbe vide et garde la dernière valeur.
- Acceptation : Dès qu'aucune courbe ne pilote plus un réglage (retirée, vidée, dernier point effacé), il reprend tout de suite la valeur que l'écran montre, pour un volume, la 303, le Synthé et Plaits.
- Tests rouges : `Cherche18RythmeMoteurTest#a303KnobComesBackWhenItsCurveIsRemoved`, `#a303KnobComesBackWhenItsCurveIsEmptied`, `#aSynthsKnobComesBackWhenItsCurveIsRemoved`, `#aPlaitsKnobComesBackWhenItsCurveIsRemoved`, `#aVolumeComesBackWhenTheLastPointOfItsCurveIsErased`, `#aVolumeComesBackWhenTheLastPointOfItsSongCurveIsErased`

### C18-rythme-248 (gêne) Changer le son d'une couche écoutée seule éteint « Écouter seule » à l'écran, mais on n'entend toujours qu'elle
- Écran : La fiche d'une piste › « Couches ».
- Gestes : « Écouter seule » sur une couche, ▶, puis « Changer le son » de cette couche.
- Vu : Plus aucun bouton allumé, et pourtant les autres couches restent muettes. Fermer la fiche, ■, ou toucher deux fois « Écouter seule » les rend.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:1429` ne lâche l'écoute que si le son ET le rôle changent (`&&`) ; l'écran l'éteint si l'un OU l'autre change (`app/src/main/java/com/pocketstudio/app/guide/TrackSheet.kt:807-810`).
- Acceptation : Ce que le bouton « Écouter seule » montre est ce que j'entends : éteint, toutes les couches jouent.
- Test rouge : `Cherche18RythmeMoteurTest#aLayersNewSoundLetsGoOfItsListening`

### C18-rythme-250 (grave) Répéter, dupliquer, insérer ou déplacer une partie pendant que le morceau joue : la voix et les courbes restent à leur ancienne place dans le son
- Écran : Morceau (la frise), une voix « Tout le morceau » ou une courbe « le long du morceau ».
- Gestes : Un morceau A puis B, une voix posée au début de B, ▶ morceau, puis « + » sur la ligne de A (ou, dans la frise, « Une fois de plus » ou « Dupliquer la partie ») pendant que A joue.
- Vu : À l'écran la voix a suivi B, une mesure plus loin. On l'entend à son ancienne place, sur la reprise de A. Même chose pour une courbe de volume. ■ puis ▶ le répare.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:4119-4123` (`setSongRepeats`), et de même `insertSongPart` :3943, `duplicateSongPart` :4003, `moveSongPart` :4017, `followSongEdit` :4031, `removeSongPart` :4089 : seule la partie est renvoyée (`stageSongPart`), jamais les pistes audio (`pushAudio` :2013) ni les courbes (`pushAutomation` :6332), que `followArrangement` a pourtant déplacées dans le projet. Annuler, lui, renvoie tout (`followPlaybackAfterHistory`), comme « ×2 » de la fiche de partie.
- Acceptation : Quand je change l'ordre ou la répétition des parties pendant que ça joue, la voix et les courbes s'entendent tout de suite là où la frise les montre.
- Tests rouges : `Cherche18RythmeStructureTest#aVoiceFollowsItsPartWhenAnEarlierOneIsRepeated`, `#aVoiceFollowsItsPartWhenAnEarlierOneIsDuplicated`, `#aCurveFollowsItsPartWhenAnEarlierOneIsRepeated`

### C18-rythme-251 (gêne) Écouter la démo d'un style ou un exemple de l'aide décharge la chanson séparée du projet ouvert
- Écran : Remix, après une écoute dans « Nouveau projet » ou « Mes projets », ou un « ▶ Écouter un exemple » d'un « ? » ou du Guide.
- Gestes : Un projet avec une chanson séparée chargée ; toucher « ▶ Écouter un exemple » dans l'aide (ou la démo d'un style dans « Nouveau projet »), puis revenir au Remix.
- Vu : Les quatre ondes ont disparu ; au premier réglage touché ensuite, la chanson quitte le moteur le temps d'être rechargée.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:6638-6673` (`pushRemix`) range `stems`, `stemsId` et `_stemOverview` selon le projet reçu, même quand c'est celui d'une écoute à part (`NativeEngine.isCapturing`), appelé par `ui/AppRoot.kt:495` et `learn/LearnLayer.kt:53`.
- Acceptation : Écouter une démo ou un exemple ne change rien à mon projet : ma chanson séparée reste chargée, avec ses ondes.
- Tests rouges : `Cherche18RythmeExempleTest#anExampleListenedToLeavesTheSeparatedSongLoaded`, `#aStemsVolumeAfterAnExampleDoesNotTakeTheSongAway`

### C18-rythme-252 (gêne) Écouter la démo d'un style ou un exemple de l'aide change la piste choisie
- Écran : Notes, clavier et pads de notes, après la démo d'un style ou un « ▶ Écouter un exemple » de l'aide.
- Gestes : Choisir la deuxième piste d'instrument, toucher « ▶ Écouter un exemple » dans un « ? », revenir jouer au clavier.
- Vu : C'est la première piste qui est choisie et qui sonne sous les doigts.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:1320-1325` (`pushTracks`) remet `_selectedTrack` et `NativeEngine.liveTrack` à 0 quand le projet reçu n'a pas cette piste, même pour une écoute à part.
- Acceptation : Après une démo ou un exemple, la piste que j'avais choisie l'est toujours, et c'est elle que le clavier joue.
- Test rouge : `Cherche18RythmeExempleTest#anExampleListenedToKeepsTheChosenTrack`

### C18-rythme-253 (gêne) Le nom d'un kit est coupé net à 18 lettres sur « Kit : … ▾ »
- Écran : Rythme, le bouton « Kit : … ▾ » et sa feuille.
- Gestes : Choisir un kit dont le nom dépasse 18 lettres.
- Vu : « Kit : Un kit au nom vrai » pour « Un kit au nom vraiment long » ; dans la feuille rouverte, aucun kit n'est marqué comme choisi.
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/DefaultNames.kt:102` (`kit.take(18)`), relu par `kitName` (`app/src/main/java/com/pocketstudio/app/rhythm/KitAndPadSheets.kt:73-98`).
- Acceptation : Le bouton « Kit » et sa feuille donnent le nom entier du kit, et la feuille marque le kit choisi.
- Test rouge : `Cherche18RythmeNomDeKitTest#aLongKitNameIsNotCutInTheMiddleOfAWord`

### C18-rythme-254 (détail) « Trap (808) » ou « Drill (808) » choisi : la feuille des kits n'en marque aucun
- Écran : Rythme › « Kit ▾ ».
- Gestes : Choisir « Trap (808) », rouvrir la feuille.
- Vu : Aucune tuile n'est encadrée, alors que « Studio » ou « Classique » le sont quand on les choisit.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/KitAndPadSheets.kt:171` compare le nom de la tuile à `kitName`, qui rend « Studio + 808 » pour ces deux kits.
- Acceptation : La feuille des kits encadre le kit que je viens de choisir, « Trap (808) » et « Drill (808) » compris.
- Test rouge : `Cherche18RythmeNomDeKitTest#theTrapKitChosenIsMarkedInTheSheet`

### C18-rythme-255 (détail) Dans une autre langue, la feuille des kits garde les noms de packs en français
- Écran : Rythme › « Kit ▾ », appli en anglais.
- Gestes : Appli en anglais, un pack avec batterie sur le téléphone, ouvrir la feuille.
- Vu : Le pack garde son nom français, au milieu des kits traduits, alors que la bibliothèque le traduit.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:7811` donne `it.name` brut (les kits de la ligne d'avant passent par `tr`) ; de même les lignes « en cours » et « prêt » :8018 et :8041.
- Acceptation : Un pack porte le même nom, dans ma langue, dans la feuille des kits et dans la bibliothèque.
- Test rouge : `Cherche18RythmeNomDeKitTest#aPacksKitIsNamedInTheAppsLanguage`

### C18-rythme-256 (gêne) « Effacer » reste actif sur une grille vide et efface en silence la mesure cachée
- Écran : Rythme, un pad choisi.
- Gestes : Deux mesures, un coup dans la deuxième, revenir à une mesure : la grille du pad est vide. Toucher « Effacer », puis revenir à deux mesures.
- Vu : Rien ne se passe à l'écran, et pourtant le coup gardé de la deuxième mesure est effacé (« Annuler » le rend, encore faut-il le savoir). ⇠ et ⇢ restent actifs aussi, sans aucun effet, comme « Autre tirage des coups au hasard » quand le seul coup au hasard est caché.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt:1265-1270` regarde `hits.isNotEmpty()`, sans tenir compte de la longueur ; `clearPad` (`app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:11090`) vide tout. Même oubli pour « Autre tirage » :915.
- Acceptation : Sur une grille où je ne vois aucun coup, « Effacer », ⇠ et ⇢ sont grisés ; « Autre tirage » ne se montre que si un coup joué est au hasard.
- Tests rouges : `Cherche18RythmeDitTest#anEmptyLookingGridHasNothingToErase`, `#anEmptyLookingGridHasNothingToShift`, `Cherche18RythmeLongueurDiteTest#noNewDrawWhenNoHitPlayedIsLeftToChance`

### C18-rythme-257 (détail) Le lecteur d'écran annonce comme les autres un coup placé après la boucle du pad
- Écran : Rythme, la grille d'un pad qui a sa propre boucle, TalkBack allumé.
- Gestes : Un pad qui boucle sur 8 pas avec un coup au pas 13 ; toucher ce pas.
- Vu : « coup, force 100 % », alors que la case est pâle à l'écran et ne se joue jamais.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt:1062` : `pastLoop` ne sert qu'à la pâleur, jamais à l'état dit (`:1140`).
- Acceptation : TalkBack dit qu'un pas après la boucle du pad ne se joue pas.
- Test rouge : `Cherche18RythmeDitTest#aStepPastThePadsLoopIsNotSaidLikeOneThatPlays`

### C18-rythme-258 (détail) Le lecteur d'écran ne dit ni quel pad est choisi, ni quel pad est muet
- Écran : Rythme, les 16 pads, TalkBack allumé.
- Gestes : Choisir un pad, en couper un autre, passer le doigt sur les pads.
- Vu : Tous se disent pareil ; à l'écran l'un est encadré, l'autre éteint.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt:611-640` (`DrumPad`) ne pose ni `selected` ni `stateDescription`, alors que d'autres boutons du Live disent leur état.
- Acceptation : TalkBack dit « sélectionné » sur le pad choisi et « muet » sur un pad coupé.
- Tests rouges : `Cherche18RythmeDitTest#thePadChosenIsSaid`, `#aMutedPadIsSaid`

### C18-rythme-259 (gêne) ▶ touché pendant « Chargement des pistes… », puis l'appli quittée : le morceau démarre tout seul
- Écran : Remix, puis l'accueil du téléphone (ou un appel, l'écran éteint).
- Gestes : Choisir une chanson séparée, toucher ▶ pendant « Chargement des pistes… », quitter l'appli avant la fin du chargement.
- Vu : Le chargement fini, l'appli se met en lecture alors qu'elle n'est plus à l'écran (sans son : il est fermé en sortant) ; au retour, le morceau est déjà lancé. Le son au retour est lu dans le code, pas joué.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:10476` (`playWhenStemsReady`) attend la fin du chargement, et `:10500-10505` (`stemsLoadEnded`) démarre sans regarder si l'appli est là ; la sortie de l'appli (`app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt:1315-1330`) coupe tout sauf cette attente. `stop()` (`:10697`), lui, l'annule exprès.
- Acceptation : Si je quitte l'appli pendant le chargement, rien ne démarre tout seul ; je retouche ▶ à mon retour.
- Test rouge : `Cherche18RythmeQuitteTest#aPlayStillWaitingForTheSongIsForgottenWhenTheAppIsLeft`

### C18-rythme-260 (gêne) Le micro reste ouvert quand l'appli est quittée : « Notes depuis le son · Au micro », case audio du Live
- Écran : Notes, « Notes depuis le son » ; Live, case d'une piste audio.
- Gestes : « Au micro », ou « Jouer et enregistrer ici » sur la case, puis l'accueil du téléphone sans rien arrêter.
- Vu : L'écoute reste ouverte, jusqu'à 30 secondes, l'appli quittée ; ce qui a été capté est ensuite écrit dans la piste, ou « Rien n'a été entendu » s'affiche au retour. La case du Live reste en enregistrement, trois minutes au plus selon le tempo. Le micro d'un pad, lui, se ferme. (Android peut rendre ce micro muet dehors : non mesurable ici.)
- Cause : `app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt:1325` (« never keep the microphone open in the background ») n'arrête que `recorder` (`app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:8631`) ; l'écoute des notes a le sien, `noteRecorder` (`:8172`), que seul le bouton de sa carte arrête (`:8182`), et la case du Live aussi, `cellMic` (`:5752`). La notification « micro » ne couvre que les prises des pistes audio (`:10882`).
- Acceptation : Dès que je quitte l'appli, elle n'écoute plus rien au micro.
- Tests rouges : `Cherche18RythmeQuitteTest#theMicrophoneOfNotesFromSoundClosesWhenTheAppIsLeft`, `Cherche18RythmeQuitteTest#theMicrophoneOfALiveCellClosesWhenTheAppIsLeft`

### C18-rythme-261 (gêne) « Sustain » du clavier tient la note à l'oreille, mais la prise ● l'écrit courte
- Écran : Clavier (hors Mode simple), pendant une prise ●.
- Gestes : Allumer « Sustain » (avant ou pendant la prise), jouer une note, lever le doigt, éteindre « Sustain » plus tard.
- Vu : La note a sonné cinq pas ; la prise n'en garde qu'un, le temps du doigt. Avec une pédale MIDI, la même note est écrite entière.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:2928-2931` (`setSustain`) prévient le moteur et l'écran, pas la prise ; seule la pédale MIDI (`:2976`) appelle `recordSustain` (`:9628`), que `recordNoteOff` (`:9649`) regarde.
- Acceptation : Une note tenue par « Sustain » est écrite avec la longueur que j'ai entendue, comme avec une pédale.
- Tests rouges : `Cherche18RythmeSustainTest#theSustainButtonHoldsTheNoteWritten`, `#theSustainButtonLitBeforeTheTakeHoldsTheNoteWritten`

### C18-rythme-262 (gêne) Un coup ajouté n'est pas entendu dans la partie suivante qui joue la même batterie
- Écran : Rythme (hors Mode simple), le morceau en lecture, réglage « rester sur ma partie ».
- Gestes : Un morceau A puis B, où la batterie de B est celle de A (« Changer de partie… »). ▶ le morceau, puis ajouter un coup pendant que A joue.
- Vu : Le coup s'entend dans A ; B, qui joue la même batterie, passe tout son tour sans lui. Au tour d'après il y est.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:4325-4327` (`restageIfEditingUpcoming`) ne renvoie la partie en attente que si sa scène principale est celle de l'écran ; une piste empruntée à cette scène (`part.play`) n'est pas regardée, là non plus que dans la même question reposée 150 ms après.
- Acceptation : Un coup ajouté s'entend dès la partie suivante si elle joue cette même batterie.
- Test rouge : `Cherche18RythmeAttenteTest#aNextPartWithTheDrumsOfThisOneGetsTheHit`

### C18-rythme-263 (détail) « Longueur » n'allume aucune case quand la boucle de batterie dépasse 4 mesures
- Écran : Rythme, « Longueur ».
- Gestes : Importer un fichier MIDI de 8 mesures de batterie, ouvrir Rythme.
- Vu : « 1 mesure · 2 · 3 · 4 », rien d'allumé : la longueur en cours n'est pas dite là.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt:909-910` : les cases vont de 1 à 4, la longueur en cours n'y est pas ajoutée quand elle est autre (jusqu'à 16 mesures possibles, `project-model/src/main/kotlin/com/pocketstudio/model/MidiFile.kt:344`).
- Acceptation : La longueur de la boucle est toujours une case allumée, 8 mesures comprises.
- Test rouge : `Cherche18RythmeLongueurDiteTest#aLoopOfEightBarsShowsItsLength`

### C18-rythme-264 (détail) Lecteur d'écran : « − » et « + » de « Ce pad boucle sur » ne disent pas ce qu'ils changent
- Écran : Rythme, carte du pad.
- Gestes : TalkBack allumé, un pad choisi, aller sur « − » puis « + » de la longueur du pad.
- Vu : Ces deux boutons n'ont aucun nom : seulement le signe « − » ou « + », sans dire que c'est la boucle du pad. Les boutons voisins du décalage et du swing se nomment.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt:1346` et `:1348` (`PadLoopRow`) : un simple texte, sans `contentDescription`, au contraire de `:1266` et `:1397`.
- Acceptation : TalkBack dit que ces deux boutons raccourcissent ou allongent la boucle du pad.
- Test rouge : `Cherche18RythmeLongueurDiteTest#theButtonsOfThePadsLoopSayWhatTheyChange`

### C18-rythme-265 (gêne) Le tempo change, les boucles des pages B, C et D de Pad Live restent à l'ancien
- Écran : Pad Live, pages B à D.
- Gestes : Poser une boucle de la bibliothèque sur un pad de la page B (aucune boucle au tempo en page A ni en piste audio), puis changer le tempo.
- Vu : La batterie prend le nouveau tempo ; la boucle de la page B garde l'ancien et se décale. La même boucle en page A suit.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:11131` (`pushTempo`) ne renvoie les boucles que si `live.clips` en a une qui suit le tempo : ce sont les seuls pads de la page A. `pushLive` (`:883-893`), lui, parcourt bien toutes les pages (`live.all`).
- Acceptation : Quand je change le tempo, toutes mes boucles Pad Live suivent, quelle que soit leur page.
- Test rouge : `Cherche18RythmeTempoEtPrisesTest#aNewTempoReachesTheLoopsOfPageB`

### C18-rythme-266 (gêne) ● Clavier allonge la boucle de la partie montrée, pas celle de la partie entendue où vont les notes
- Écran : Clavier, le morceau en lecture, hors Mode simple, réglage « Pendant la lecture : rester sur ma partie ».
- Gestes : L'écran reste sur A, le morceau joue B, les deux mélodies font 1 mesure. ● et jouer une phrase de plusieurs mesures.
- Vu : La mélodie de A passe à 4 mesures alors que rien n'y est enregistré ; dans B, où les notes s'écrivent, elle reste à 1 mesure et la phrase se replie sur elle-même.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:9452-9461` (`toggleRecord`) agrandit `currentTrack` par `editNotes`, la partie montrée ; `recordNoteOn` écrit dans la partie entendue (`recordAt`, `:9578-9594`).
- Acceptation : Quand j'enregistre pendant une partie, c'est cette partie qui gagne la place pour ma phrase, et l'autre ne change pas.
- Test rouge : `Cherche18RythmeTempoEtPrisesTest#aKeysTakeMakesRoomInThePartHeard`

### C18-rythme-267 (détail) ● Pads : un coup joué un poil avant la partie suivante s'écrit au début de la partie d'avant
- Écran : Rythme, ● pendant le morceau.
- Gestes : Un morceau A puis B. ● et taper un pad juste en avance sur le « 1 » de B (moins d'un demi-pas, mais plus que le retard du son : à 120 BPM, entre 20 à 40 ms et 62 ms d'avance, calculé).
- Vu : Le coup manque au « 1 » de B et apparaît au « 1 » de A : il s'entend chaque fois que A revient.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:9697-9699` (`recordPad`) arrondit au pas le plus proche puis replie dans la même partie, même quand une autre suit. Arrivé un instant après le changement, le même coup va bien au « 1 » de B.
- Acceptation : Un coup joué à peine en avance sur une partie est écrit sur le premier temps de cette partie.
- Test rouge : `Cherche18RythmeTempoEtPrisesTest#aHitJustAheadOfTheNextPartGoesToItsFirstStep`

### C18-rythme-268 (gêne) Gamme verrouillée, clavier MIDI : deux touches liées sur la même note, la première disparaît de la prise
- Écran : Clavier, ● avec un clavier MIDI.
- Gestes : « Do majeur », notes verrouillées sur la gamme. ● puis do, et do dièse (ramené à do) avant de lâcher le do ; lâcher le do, puis le do dièse.
- Vu : On a entendu deux notes ; la prise n'en garde qu'une, coupée au lâcher de la première touche alors que le son continuait. Sans le verrou, les deux y sont.
- Cause : `app/src/main/java/com/pocketstudio/app/midi/MidiViewModel.kt:512-526` compte les touches pour le son, mais envoie toujours le lâcher à la prise ; `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:9615-9616` (`recordNoteOn`) écrase la note déjà tenue sans l'écrire.
- Acceptation : Toutes les notes que j'entends en jouant sont dans la prise, avec leur vraie durée.
- Test rouge : `Cherche18RythmeClavierMidiTest#twoKeysOnTheSameNoteOfTheScaleAreBothInTheTake`

### C18-rythme-269 (gêne) « Garder ce que je viens de jouer » : une touche MIDI lâchée après un changement de piste donne une note beaucoup trop longue
- Écran : Clavier MIDI, jeu libre, puis « Garder ».
- Gestes : Tenir une touche MIDI, toucher une autre piste, lâcher la touche. Plus tard, « Garder ce que je viens de jouer ».
- Vu : Sur la première piste, la note d'un pas dure jusqu'au moment où « Garder » est touché, huit mesures au plus (12 pas dans l'essai).
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:9747-9750` (`midiNote`) ferme la note sur la piste montrée (`track`) ; la ligne du Live, juste dessous, prend bien la piste où la touche a commencé (`midiKeyTrack`).
- Acceptation : La note gardée a la durée où j'ai tenu la touche, même si j'ai changé de piste entre-temps.
- Test rouge : `Cherche18RythmeClavierMidiTest#aKeyLetGoOnAnotherTrackEndsInWhatIsKept`

### C18-rythme-270 (gêne) La pédale du clavier MIDI est oubliée par une case du Live et par « Garder »
- Écran : Live, « Jouer et enregistrer ici » ; Clavier, « Garder ce que je viens de jouer ».
- Gestes : Pédale enfoncée, note courte, pédale relevée six pas plus tard, dans une case du Live ou en jeu libre suivi de « Garder ».
- Vu : La note s'est entendue longue ; elle est écrite courte, coupée au lâcher de la touche. La même chose dans une prise ● est écrite longue.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:2976` ne donne la pédale qu'à la prise ● (`recordSustain`) ; `liveNoteReleased` (`:5686`) et la mémoire du jeu libre n'en savent rien.
- Acceptation : Ce que je joue à la pédale est enregistré comme je l'entends, partout où l'appli enregistre mon jeu.
- Tests rouges : `Cherche18RythmeClavierMidiTest#thePedalHoldsTheNotesOfALiveCell`, `Cherche18RythmeClavierMidiTest#thePedalHoldsTheNotesThatAreKept`

### C18-rythme-272 (détail) ■ du contrôleur MIDI ne fait rien pendant que ▶ attend la chanson
- Écran : Morceau séparé en cours de chargement, contrôleur MIDI.
- Gestes : Ouvrir un morceau séparé, ▶ pendant « Chargement des pistes… », puis ■ sur le contrôleur.
- Vu : ■ est ignoré : le morceau démarre tout seul à la fin du chargement. Dans l'appli, retoucher ▶ annule bien l'attente.
- Cause : `app/src/main/java/com/pocketstudio/app/midi/AutoKnobsVm.kt:329` n'agit que si le morceau joue déjà ; même test dans `ui/AppRoot.kt:1464` (Stop d'une horloge MIDI, lu, pas joué).
- Acceptation : Si j'appuie sur ■, rien ne démarre après.
- Test rouge : `Cherche18RythmeQuitteTest#theStopOfAControllerForgetsAPlayWaitingForTheSong`

### C18-rythme-273 (gêne) « Fill à la fin » touché deux fois écrit deux fills à la suite
- Écran : Morceau, fiche d'une partie d'au moins deux mesures avec de la batterie.
- Gestes : « Fill à la fin » ; la fiche reste ouverte sur la partie ; « Fill à la fin » encore.
- Vu : Le bouton n'est pas grisé et redit « Fait ». La partie finit sur deux mesures de fill à la suite, trois au troisième toucher si elle a au moins trois mesures ; chaque toucher prend une scène de plus, et une partie de plus tant qu'il reste plus d'une mesure avant les fills.
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/PartIntents.kt:208-245` : le garde-fou (`isFillPart(part)`, `:210`) regarde la partie touchée, alors que le fill est devenu la partie d'après ; même oubli pour griser le bouton (`app/src/main/java/com/pocketstudio/app/session/PartSheet.kt:196`).
- Acceptation : Si ma partie finit déjà sur son fill, le bouton est grisé et rien ne s'ajoute.
- Test rouge : `Cherche18RythmeModelDeuxFoisTest#aFillAskedTwiceForTheSamePartIsWrittenOnce`

### C18-rythme-274 (gêne) « Fichier son » sur une piste qui a une prise fait disparaître cette prise de « Prises »
- Écran : Voix, une piste audio avec une prise.
- Gestes : Enregistrer une prise, puis « Fichier son » sur la même piste et choisir un fichier.
- Vu : Le fichier prend la place de la prise, qui n'est pas rangée dans « Prises », alors que « Nouvelle prise » y garde celle qu'elle remplace. Seul Annuler la ramène.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:2246` (`putClip` écrit `it.copy(clip = clip)` sans toucher aux prises) ; la prise enregistrée, elle, passe par `withTake` (`project-model/src/main/kotlin/com/pocketstudio/model/Takes.kt:81-85`). Même fonction que 43 et 44.
- Acceptation : Quand je pose un fichier sur ma voix, ma prise reste dans « Prises », à un toucher.
- Test rouge : `Cherche18RythmeAudioTest#aFilePutOverATakeLeavesItInTheTakes`

### C18-rythme-275 (détail) « Variation » d'une partie au nom long donne deux scènes du même nom
- Écran : Morceau, une partie dont la scène a un nom de 19 ou 20 caractères.
- Gestes : Renommer la scène « Refrain avec choeurs », puis « Variation » sur sa partie.
- Vu : La copie porte exactement le même nom que l'original : dans la liste du morceau, seule la lettre les distingue ; là où l'appli n'affiche que le nom (bande de lecture, fiche d'une piste), rien ne les distingue.
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/PartIntents.kt:151-153` : le numéro libre est trouvé, puis coupé avec la fin du nom (`take(Scene.MAX_LABEL)`).
- Acceptation : Une variation a toujours son propre nom, même quand celui de ma partie est long.
- Test rouge : `Cherche18RythmeModelDeuxFoisTest#theVariationOfALongNameHasItsOwnName`

### C18-rythme-276 (gêne) « → Live » d'une piste du morceau, page Remix : le son ne suit pas le tempo du projet
- Écran : Remix, piste du morceau, « → Live ».
- Gestes : un morceau à 100 ; mettre le projet à 120 ; « → Live » sur la voix, 2 mesures.
- Vu : le son de 2 mesures dure 4,8 s dans une boucle de 4 s : il est coupé et décalé. Le même son posé sur un pad depuis la planche des pistes suit le tempo.
- Cause : `stemToLive` (RVM:7328) appelle `sampleJob` sans `liveTempo` ; la planche (`putOnLivePad`, RVM:7484) donne le tempo du morceau.
- Acceptation : le son envoyé au Live suit le tempo du projet et tient dans ses mesures, comme depuis la planche.
- Test rouge : `Cherche18RythmeVersLiveTest#aVoiceSentToALivePadFollowsTheTempo`

### C18-rythme-277 (détail) Un son envoyé « → Live » quand la grille est pleine : il faut deux ↶
- Écran : Son généré ou Remix, « → Live ».
- Gestes : une grille du Live de 8 cases toutes prises ; envoyer un son généré ; ↶.
- Vu : le son part, la grille reste à 12 cases ; un second ↶ la rend à 8.
- Cause : `placeOnLive` (RVM:2342, joué) et `stemToLive` (RVM:7328, même code, lu) agrandissent la grille par `setLiveSize`, puis posent le son : deux pas d'annulation. La planche le fait en un seul (RVM:7484).
- Acceptation : un seul ↶ enlève le son et rend la grille à sa taille d'avant.
- Test rouge : `Cherche18RythmeVersLiveTest#oneUndoTakesBackTheSoundAndTheGrownGrid`

### C18-rythme-278 (gêne) « Fondu de sortie » ou « Fondu d'entrée » touché deux fois : « les 16 courbes sont prises », alors qu'il y en a une
- Écran : Morceau, fiche d'une partie.
- Gestes : « Fondu de sortie » ; le même bouton encore.
- Vu : « Rien n'a changé : les 16 courbes sont prises. Retires-en une dans Mix. », dans la fiche, puis en bas une fois la fiche fermée. Une seule courbe existe, et le fondu est bien là.
- Cause : `refusal()` (PartSheet.kt:165) ne connaît qu'une raison ; `partIntent` (RVM:3977) et `saidIn` (PartSheet.kt:244) la disent dès que rien ne change.
- Acceptation : un fondu déjà là se dit déjà là ; personne n'est envoyé retirer une courbe pour rien.
- Tests rouges : `Cherche18RythmeFicheDePartieTest#aFadeOutAskedTwiceDoesNotSayTheCurvesAreAllTaken`, `Cherche18RythmeFicheDePartieTest#aFadeInAskedTwiceDoesNotSayTheCurvesAreAllTaken`

### C18-rythme-279 (gêne) Pendant un enregistrement, la fiche d'une partie dit « Fait » et rien n'est fait
- Écran : Morceau, fiche d'une partie.
- Gestes : ● ; Morceau, ⋮ sur une partie, « Fondu de sortie ».
- Vu : la fiche écrit « Fait : fondu de sortie sur … » et le morceau n'a pas changé ; l'avis qui dit d'arrêter d'abord l'enregistrement est derrière la fiche. Pareil pour tous les autres boutons de la fiche.
- Cause : la fiche calcule sa phrase avant l'action (`saidIn`, PartSheet.kt:244 et 292) ; `partIntent` (RVM:3977) refuse pendant une prise.
- Acceptation : pendant un enregistrement, la fiche ne dit pas « Fait » ; elle dit d'arrêter d'abord.
- Test rouge : `Cherche18RythmeFicheDePartieTest#theSheetDoesNotSayDoneWhileARecordingRefusesTheChange`

### C18-rythme-280 (détail) Le ✓ du clavier sur une longueur inchangée annonce un morceau plein
- Écran : Morceau, fiche d'une partie, champ « mesures ».
- Gestes : toucher le champ ; ✓ du clavier sans rien changer.
- Vu : la fiche ne dit rien ; une fois fermée, un avis : « Rien n'a changé : il n'y a plus de place pour une partie (24 au plus, 128 dans le morceau). Vide-en une pour continuer. », sur un morceau de trois parties.
- Cause : `onDone` (PartSheet.kt:369) envoie la longueur même égale, alors que « OK » est grisé ; `partIntent` (RVM:3977) dit le refus général. À réparer avec 278 (même `refusal`).
- Acceptation : ✓ sans changement ne dit rien.
- Test rouge : `Cherche18RythmeFicheDePartieTest#theKeyboardsTickOnTheSameLengthDoesNotSayTheSongIsFull`

### C18-rythme-281 (gêne) « Montée avant » après une partie sans batterie : la montée ramène la batterie coupée
- Écran : Morceau, fiche d'une partie.
- Gestes : sur la frise, couper la piste Batterie dans une partie ; sur la partie suivante, « Montée avant · 4 mes. ».
- Vu : la partie ajoutée joue la batterie qu'on venait de couper juste avant.
- Cause : `buildUpWithRoom` (PartSheet.kt:137) insère la scène nue de la partie d'avant : ses coupures (`muted`) et son mélange (`play`) sont perdus. Proche de 205 (Break et Fin), autre bouton : à réparer ensemble.
- Acceptation : la montée joue ce que jouait la partie d'avant, avec ses coupures.
- Test rouge : `Cherche18RythmeFicheDePartieTest#aBuildUpAfterAPartWithoutDrumsHasNoDrums`

### C18-rythme-282 (détail) Énergie déjà choisie, une mélodie coupée : « Fait : énergie 3 » et rien ne change
- Écran : Morceau, fiche d'une partie, « Énergie ».
- Gestes : sur la frise, couper une mélodie (ni nappe, ni piste audio) dans une partie ; dans sa fiche, toucher le niveau 3, déjà allumé.
- Vu : la fiche écrit « Fait : énergie 3 sur … » ; rien n'est écrit, la mélodie reste coupée.
- Cause : `saidIn` (PartSheet.kt:244) voit que l'énergie rendrait la mélodie ; `partIntent` (RVM:3977) sort avant, car le niveau est déjà le bon.
- Acceptation : la fiche ne dit « Fait » que si quelque chose a changé.
- Test rouge : `Cherche18RythmeFicheDePartieTest#anEnergyAlreadyThereIsNotSaidDone`

### C18-rythme-283 (gêne) Huit pistes audio pleines : l'appli conseille la même piste, alors que c'est la même piste
- Écran : Live, grille, case vide d'une piste audio.
- Gestes : huit pistes audio, chacune avec un son ; case vide de la première (partie B), « Copier une autre case », toucher la case pleine de cette même piste (partie A).
- Vu : « Cette case ne va pas ici : choisis une case de la même piste ou du même genre. » C'est la même piste, et aucune autre case audio n'ira non plus.
- Cause : `copyCell` (RVM:5882) n'a qu'une phrase pour tous les refus ; ici `withAudioInCell` (LiveCells.kt:286) n'a plus de piste audio libre. Les voisins le disent bien (RVM:5805 et 5936).
- Acceptation : la phrase dit que les huit pistes audio sont prises et qu'il faut en vider une.
- Test rouge : `Cherche18RythmeRaisonTest#copyingACellOfTheSameTrackDoesNotAskForTheSameTrack`

### C18-rythme-284 (gêne) Fin de prise : quand deux choses sont perdues, une seule est dite
- Écran : Live, fin d'une prise (●).
- Gestes : les seize courbes prises ; prise où l'on tape des pads live et bouge un envoi ; arrêter. Une fois avec les huit pistes audio pleines, une fois avec une piste libre.
- Vu : pistes pleines : « Plus de place pour d'autres réglages… » seulement ; que les pads live n'ont pas été gardés n'est jamais dit. Piste libre : cette phrase disparaît toute seule, remplacée par « Les pads live de ta prise sont sur la piste audio… ».
- Cause : un seul avis, trois écritures qui s'écrasent : `bouncePerformancePads` (RVM:6011), la fin de `finishPerformance` (RVM:6131, sous le commentaire « Never silently ») et la fin de l'écriture des pads (RVM:6049). Lu : pareil pour « Le morceau est plein… » et « Les effets joués après la mesure… ». `DECISIONS.md:479` veut que ce soit dit.
- Acceptation : tout ce qui n'a pas été gardé est dit, et le reste jusqu'à ce qu'on ferme l'avis.
- Tests rouges : `Cherche18RythmeRaisonTest#aTakeThatLosesItsPadsAndASettingSaysBoth`, `Cherche18RythmeRaisonTest#theLossOfASettingIsNotReplacedByThePadsBeingKept`

### C18-rythme-285 (grave) la copie de « Basse » se vide quand on vide l'original
- Écran : Clavier (simple) ou Sons (Pro), menu de la puce de piste
- Gestes : morceau sans « Basse 2 » de l'assistant ; une piste « Basse » avec sa ligne, « Dupliquer » (la copie s'appelle « Basse 2 »), revenir sur « Basse », la vider ou changer ses notes.
- Vu : « Basse 2 » se vide aussi, ou prend les nouvelles notes, sans un mot : la ligne mise de côté est perdue. La copie d'un « Lead » garde les siennes.
- Cause : `LinkedNotes.role` (PM/LinkedNotes.kt:67-71) reconnaît la doublure de l'assistant à son seul nom, « Basse 2 » ; `duplicateTrack` (PM/Tracks.kt:218) donne justement ce nom à une copie, et des notes identiques en font une suiveuse (LinkedNotes.kt:25) ; chaque retouche passe par `sync` (RVM:8238, 8283). `DECISIONS.md:708` ne lie que les pistes de l'assistant ; `TrackNameUniqueTest` exige les noms « Basse 2 », « Basse 3 » : le lien doit se reconnaître autrement que par le nom.
- Acceptation : la copie d'une piste garde ses notes quoi qu'on fasse à l'original ; la « Basse 2 » de l'assistant suit toujours la sienne.
- Test rouge : `Cherche18RythmeNouveauNeTest#theCopyOfTheBassKeepsItsNotesWhenTheBassIsEmptied`

### C18-rythme-286 (gêne) « Ma mélodie » naît muette quand la mélodie du morceau est coupée
- Écran : Mode simple, Clavier
- Gestes : couper la mélodie du morceau pour jouer la sienne, puis « Enregistrer ma mélodie » pour la première fois, et jouer.
- Vu : la piste « Ma mélodie » est créée muette : on ne s'entend ni en jouant ni à la relecture, et rien ne le dit au Clavier (seul « Mes pistes » montre « coupée »).
- Cause : `SimpleMelody.add` (PM/SimpleMelody.kt:23) part de `duplicateTrack`, qui recopie toute la tranche de la table, « muet » compris (PM/Tracks.kt:222) ; seuls le nom, les notes et les accords sont remis à neuf (SimpleMelody.kt:28).
- Acceptation : « Ma mélodie » s'entend dès la première note, même quand la mélodie du morceau est coupée ; elle garde son son et ses effets.
- Test rouge : `Cherche18RythmeNouveauNeTest#myMelodyIsHeardWhenTheSongsMelodyIsMuted`

### C18-rythme-287 (gêne) les kits de la banque d'instruments disparaissent à la réouverture de l'appli
- Écran : Rythme › « Kit ▾ »
- Gestes : banque d'instruments téléchargée, aucune piste ne joue un de ses instruments ; fermer l'appli, la rouvrir, « Kit ▾ ».
- Vu : aucun kit de la banque ; sans pack, la feuille conseille même de la télécharger, alors qu'elle est sur le téléphone.
- Cause : la banque n'est ouverte que par la page des instruments ou une piste qui la joue (`openLibrary` RVM:7658, `loadTrackFonts` RVM:7609, init RVM:10848) ; « Kit ▾ » ne relit que les packs (`refreshPacks`, AppRoot:3532) et `kitChoices` (RVM:7799) lit une banque restée « absente ».
- Acceptation : une banque présente sur le téléphone montre ses kits dans « Kit ▾ », même juste après l'ouverture de l'appli ; si elle ne peut pas être lue, la feuille le dit au lieu de conseiller de la télécharger.
- Test rouge : `Cherche18RythmeConseilTest#theBankOnThePhoneIsLookedIntoWhenTheKitsOpen`

### C18-rythme-288 (détail) mode simple : « Kit ▾ » envoie vers « Sons », un onglet qui n'y existe pas
- Écran : Mode simple, Rythme › « Kit ▾ »
- Gestes : mode simple, ni pack ni banque ; ouvrir « Kit ▾ » et suivre la dernière phrase.
- Vu : « … la banque d'instruments dans Sons › une piste › Instruments » : aucun de ces mots n'est à l'écran en mode simple.
- Cause : KitAndPadSheets.kt:183 ne regarde pas le mode ; en mode simple, le clavier s'arrête à la carte du son (SynthScreen.kt:558).
- Acceptation : en mode simple, la phrase ne nomme que des endroits qu'on peut toucher (« Bibliothèque de sons » en est un), ou dit que la banque se prend en mode Pro ; en mode Pro elle ne change pas.
- Test rouge : `Cherche18RythmeConseilTest#theKitsOfTheModeSimpleDoNotSendToATabItHasNot`

### C18-rythme-289 (détail) mode simple : la voix découpée envoie vers « Batterie », un onglet qui n'y existe pas
- Écran : Mode simple, page Remix
- Gestes : mode simple, morceau séparé ; « Mettre la voix sur les pads », une fois avec des pads libres, une fois avec les seize pris ; puis « → Pad » avec les seize pris, choisir un pad.
- Vu : « Pose-les dans Batterie… », « vide un pad dans Batterie… » : l'onglet s'appelle « Rythme » en mode simple.
- Cause : trois phrases sans regard au mode (RVM:7066, 7081, 7126) ; la planche des pistes séparées, elle, le fait (T12-86, StemBoardRouter.kt:615).
- Acceptation : en mode simple, ces phrases disent « Rythme » ; en mode Pro, « Batterie ».
- Tests rouges : `Cherche18RythmeConseilTest#theVoiceCutInTheModeSimpleSendsToRythme`, `#noPadFreeInTheModeSimpleSendsToRythme`, `#theCutPutOnAPadInTheModeSimpleSendsToRythme`

### C18-rythme-290 (gêne) un pack plus long que les pads restants : le reste est laissé sans un mot
- Écran : Mode Pro, Rythme, carte « Son du pad » › « Pack sur les pads suivants »
- Gestes : choisir le pad 10, importer un .zip de vingt sons.
- Vu : sept sons se posent (pads 10 à 16), les treize autres sont laissés, et rien ne le dit : l'import a l'air complet.
- Cause : `importPack` (RVM:8544) ne demande que `PAD_COUNT - first` fichiers à la liste (`take(max)` RVM:8524, `extractAudio` RVM:8532) : le reste n'est jamais compté. La planche des pistes séparées dit « Plus de pad libre pour… » (StemBoardRouter.kt:607).
- Acceptation : l'import dit combien de sons n'ont pas trouvé de pad.
- Test rouge : `Cherche18RythmeConseilTest#aPackLongerThanThePadsLeftSaysWhatStayedOut`

### C18-rythme-291 (détail) mode Pro : le son échantillonné envoie vers « Rythme », la puce s'appelle « Batterie »
- Écran : Sons › une piste › Instrument
- Gestes : mode Pro, source « échantillon » sans son choisi ; lire la phrase et chercher « Rythme ».
- Vu : « … d'un pad avec « Jouer ce sample au clavier » dans Rythme » : en Pro, les pads sont sous « Batterie ».
- Cause : SampledPanel.kt:47 ; lu : même mot dans InstrumentPanel.kt:193 (« sur les 16 pads du Rythme ») et le message de RVM:7772 (« va dans Rythme »).
- Acceptation : en mode Pro, ces phrases disent « Batterie », le mot de la puce.
- Test rouge : `Cherche18RythmeConseilTest#theSampledSoundPanelOfTheModeProNamesBatterie`

### C18-rythme-292 (gêne) La copie du « Piano » se tait quand on baisse l’« Énergie » d’une partie, le « Piano » non
- Écran : Morceau, feuille d’une partie
- Gestes : Dupliquer « Piano » (ou « Orgue », « Clavier », « Stabs »), puis mettre l’« Énergie » d’une partie à 1 ou 2.
- Vu : Le « Piano » continue de jouer et « Piano 2 » est coupé dans la partie. « Nappe 2 » et « Accords 2 », eux, continuent.
- Cause : `project-model/.../TrackRoles.kt:29` (`isPadName`) : ces quatre noms ne sont reconnus que sans numéro ; la copie s’appelle « Piano 2 » (`Tracks.kt:218`) et `withPartEnergy` (`PartIntents.kt`, appelé par `session/PartSheet.kt:125`) la prend pour une mélodie.
- Acceptation : La copie d’une piste d’accords suit la même règle que l’original quand on change l’« Énergie » d’une partie.
- Test rouge : `Cherche18RythmeModelNomsTest#theCopyOfThePianoKeepsPlayingWhenTheEnergyIsLow` (témoin : `#control_theCopyOfAPadKeepsPlayingWhenTheEnergyIsLow`)

### C18-rythme-293 (gêne) Un morceau de l’assistant qu’on renomme perd son style pour les nouvelles pistes
- Écran : Clavier, « + » piste
- Gestes : Faire un morceau « Acid house » avec l’assistant, le renommer « Pour Lou », ajouter une « Mélodie » écrite d’office.
- Vu : On reçoit la mélodie passe-partout, comme si le morceau n’avait pas de style. (Lu dans le code, pas joué : le son choisi est aussi celui du style « pop », `NewTracks.kt:65`.)
- Cause : `rhythm/RhythmViewModel.kt:1233` (`addTrackOf`), aussi `:1157` et `:7257`, et `ui/AppRoot.kt:795` et `:5738` : le style est deviné d’après le nom du projet (`styleOfProject(p.name)`), alors que le projet le garde (`Project.style`) et que `onboarding/LaunchChoice.kt:196` le lit d’abord.
- Acceptation : Un morceau de l’assistant garde son style pour les pistes qu’on ajoute, quel que soit son nom.
- Test rouge : `Cherche18RythmeNouveauNeTest#aRenamedSongKeepsItsStyleForANewMelody` (témoin : `#control_theSameSongGetsTheSameMelody`)

### C18-rythme-294 (gêne) Appli dans une autre langue : « Renommer » puis OK sans rien changer crée une deuxième « Ma mélodie »
- Écran : Mode simple, « Ma mélodie »
- Gestes : Mettre l’appli en anglais, ouvrir « Renommer » sur « My melody », valider sans rien changer, puis rejouer « Ma mélodie ».
- Vu : Une seconde piste « My melody » apparaît, vide ; la première n’est plus celle où l’on enregistre.
- Cause : `rhythm/RhythmViewModel.kt:1312` (`renameTrack`) écrit le nom traduit que le champ montrait (`synth/TrackBar.kt:304`, `ui/AppSpaces.kt:723` et `:732`) ; `project-model/.../SimpleMelody.kt:15` (`trackOf`) ne cherche que le nom français.
- Acceptation : Dans toutes les langues, valider « Renommer » sans rien changer ne change rien, et « Ma mélodie » reste la même piste.
- Test rouge : `Cherche18RythmeNouveauNeTest#inEnglishMyMelodyIsFoundAgainAfterAnUntouchedRename` (témoin : `#control_inFrenchMyMelodyIsFoundAgain`)

### C18-rythme-295 (détail) « Fin » remplace la mélodie d’une piste que l’utilisateur a nommée « Montée »
- Écran : Morceau, « Fin »
- Gestes : Nommer une piste « Montée », y écrire une mélodie de quatre notes, ajouter une « Fin ».
- Vu : Dans la « Fin », la mélodie n’est plus là : une seule note à la place.
- Cause : `project-model/.../PartIntents.kt:342` (`withEnding`) prend pour la montée de l’assistant toute piste de ce nom (`TrackRoles.kt:56`, `riserTrackId`) et remplace ses notes. Le nom reste reconnu exprès pour les anciens projets (`docs/DECISIONS.md:264`), pas pour effacer une mélodie.
- Acceptation : La « Fin » garde la mélodie écrite sur une piste nommée « Montée » ; la montée de l’assistant, même dans un ancien projet où elle porte ce nom, garde son effet.
- Test rouge : `Cherche18RythmeModelNomsTest#aMelodyCalledMonteeIsKeptInTheEnding` (témoins : `#control_aMelodyIsKeptInTheEnding`, `#control_theAssistantsOldRiserStillHitsInTheEnding`)

### C18-rythme-296 (détail) Une piste « Basson » est prise pour une basse
- Écran : Clavier et morceau
- Gestes : Nommer une piste « Basson », y jouer une mélodie aiguë ; mettre l’« Énergie » d’une partie à 2, ou ajouter une « Fin ».
- Vu : L’appli la traite en basse : l’« Énergie » 2 la laisse jouer alors qu’elle coupe les mélodies, et la « Fin » la coupe alors qu’elle garde les mélodies.
- Cause : `project-model/.../TrackRoles.kt:25` (`isBassName`) : tout nom qui contient « bass » est une basse.
- Acceptation : Une piste « Basson » qui ne joue pas dans le grave est traitée comme une mélodie, pas comme une basse.
- Test rouge : `Cherche18RythmeModelNomsTest#aBassoonIsTreatedAsAMelody` (témoin : `#control_aCelloIsTreatedAsAMelody`)

### C18-rythme-297 (gêne) L’enregistrement des courbes laissé allumé en Pro continue en Mode simple, sans un mot
- Écran : Mix du Mode simple
- Gestes : En Pro, allumer « Enregistrer » dans « Courbes » ; passer en Mode simple sans fermer l’appli ; lancer la lecture et bouger le volume de « Batterie ».
- Vu : Le geste crée une courbe de volume. Rien sur l’écran du Mix simple ne dit qu’on enregistre, ne montre la courbe ni ne permet de l’effacer autrement que par « Annuler », ou d’éteindre l’enregistrement.
- Cause : `rhythm/RhythmViewModel.kt:6469` (`recordAutomation`) ne regarde que `_automationRecord`, que seuls `:6329`, `:9863` et `:9897` changent ; le bouton n’existe qu’en Pro (`mixer/AutomationCard.kt:429`).
- Acceptation : En Mode simple, bouger un volume n’écrit jamais de courbe ; ou alors l’enregistrement se voit et s’éteint sur place.
- Test rouge : `Cherche18RythmeModesTest#theModeSimpleDoesNotRecordCurvesItCannotShow` (témoins : `#control_theModeProRecordsTheFader`, `#control_theModeSimpleRecordsNothingByItself`)

### C18-rythme-298 (détail) « Nouveau son » est annoncé sur une piste gelée, alors que le morceau garde l’ancien
- Écran : Clavier, choix du son
- Gestes : Geler un instrument, lui choisir un autre son, écouter le morceau.
- Vu : L’appli dit « Nouveau son : … » mais le morceau joue toujours l’audio gelé avec l’ancien son. Seul le menu de la piste le dit ensuite (« Dégeler (le morceau a changé depuis le gel) », `synth/TrackBar.kt:250`), rien au moment du geste.
- Cause : `rhythm/RhythmViewModel.kt:9773` (`applySynthPreset`) ne regarde pas `Freeze.isFrozen` ; `editNotes` (`:8224`) le fait. `docs/DECISIONS.md:489` : une piste gelée ne se modifie pas. Voisins : 113, 160.
- Acceptation : Changer le son d’une piste gelée est refusé, ou le message dit que le morceau garde l’ancien son tant qu’on ne dégèle pas.
- Test rouge : `Cherche18RythmeModesTest#aNewSoundOnAFrozenTrackSaysTheSongKeepsTheOldOne` (témoin : `#control_aNewSoundIsSaid`)

### C18-rythme-299 (détail) appli en anglais : un morceau de « Reste » découpé reste écrit en français
- Écran : Remix, puis Batterie et Live
- Gestes : Appli dans une autre langue que le français, chanson séparée. Découper la 4e piste (« Rest ») vers un pad de la batterie.
- Vu : Le pad dit « Reste 1 », à côté de « Vocals 1 » ou « Drums 1 ».
- Cause : `project-model/…/DefaultNames.kt:130-144` (`shown`) ôte le numéro puis cherche « Reste » parmi les noms connus (`EXACT`), où il manque ; « Reste · chanson » (Live, `rhythm/RhythmViewModel.kt:7348`) passe, lui, par la liste `STEMS` (`:56`), qui dit encore « Autres ». L’appli écrit « Reste » en `RhythmViewModel.kt:7049` et `:12976`, et dans `remix/StemBoardRouter.kt:758`. DECISIONS.md:983 : la 4e piste s’appelle « Reste » partout.
- Acceptation : Un son découpé dans « Reste » (« Reste 1 », « Reste · chanson ») porte un nom dans la langue de l’appli, comme ceux des trois autres pistes. Une piste que l’utilisateur a lui-même appelée « Reste » n’est pas traduite.
- Test rouge : `Cherche18RythmeLangueTest#aCutOfTheRestIsTranslatedLikeTheOtherStems` ; témoin vert `#control_aCutOfTheVoiceIsTranslated`

### C18-rythme-300 (détail) un morceau de « Reste » posé sur un pad libre rebaptise le kit « Perso »
- Écran : Remix, puis Batterie
- Gestes : En français, chanson séparée. Découper « Reste » vers un pad libre, puis regarder le nom du kit.
- Vu : Le kit « Classique » (ou « Studio ») s’appelle maintenant « Perso ». Avec un morceau de « Voix », il garde son nom.
- Cause : `project-model/…/RemixVoice.kt:48-52` : `isCut` ne connaît pas « Reste » (la liste dit encore « Autres »), donc `kitName` (`rhythm/KitAndPadSheets.kt:73-98`) prend le morceau pour un son choisi par l’utilisateur.
- Acceptation : Un son découpé dans une chanson et posé sur un pad libre, quelle que soit la piste, ne change pas le nom du kit.
- Test rouge : `Cherche18RythmeLangueTest#aCutOfTheRestDoesNotRenameTheKit` ; témoin vert `#control_aCutOfTheVoiceDoesNotRenameTheKit`

### C18-rythme-301 (détail) appli en anglais : « Faire un kit avec la batterie » pose des pads « Caisse · … » et « Charley · … »
- Écran : Remix, puis Batterie
- Gestes : Appli dans une autre langue, chanson séparée, « Faire un kit avec la batterie ».
- Vu : Les pads de caisse claire et de charley portent leur nom français suivi du nom de la chanson.
- Cause : `rhythm/RhythmViewModel.kt:7170-7175` écrit « Caisse · chanson » ; `DefaultNames.shownSample` (`project-model/…/DefaultNames.kt:151-162`) ne traduit que « piste · chanson » et « kit · son », jamais « son · chanson ».
- Acceptation : Les pads faits avec la batterie d’une chanson portent des noms dans la langue de l’appli.
- Test rouge : `Cherche18RythmeLangueTest#aKitPadNamedAfterTheSongIsTranslated` (le nom que `drumsToKit` enregistre, tel que le pad l’affiche ; le geste entier est lu, pas joué)

### C18-rythme-302 (détail) appli en anglais : la piste de « Rejouer la basse en notes » garde son nom français
- Écran : Remix, puis Synthé, Mix et Live
- Gestes : Appli dans une autre langue, chanson séparée, « Rejouer la basse en notes » (ou « Rejouer la voix en notes »).
- Vu : La nouvelle piste s’appelle « Basse · … » (ou « Voix · … »), alors que le même nom posé sur un pad est traduit.
- Cause : `rhythm/RhythmViewModel.kt:7267` donne à la piste un nom de découpe ; les pistes sont affichées par `DefaultNames.shown` (`:130-144`), qui ne connaît pas la forme « piste · chanson ».
- Acceptation : La piste faite avec la basse ou la voix d’une chanson porte un nom dans la langue de l’appli, partout où on la voit. Une piste nommée par l’utilisateur (« Basse · live ») reste telle quelle.
- Test rouge : `Cherche18RythmeLangueTest#theTrackOfTheBassInNotesIsTranslated` ; témoin vert `#control_theSameNameOnAPadIsTranslated`

### C18-rythme-303 (détail) appli en anglais : un son du kit posé sur un autre pad s’affiche en français
- Écran : Batterie, « Changer le son »
- Gestes : Appli dans une autre langue. Choisir un pad, « Changer le son », « Autres sons du kit », toucher « Open hi-hat ». Pareil avec un son de fête posé sur un deuxième pad.
- Vu : Le pad affiche « Charley ouvert (pad 9) », ou « Klaxon de DJ (pad 10) », alors que la liste montrait le nom traduit.
- Cause : `rhythm/RhythmViewModel.kt:2332-2338` (`nameOfItsOwn`) colle « (pad N) » derrière le nom français enregistré, et `DefaultNames.shown` ne reconnaît plus le nom ainsi allongé. Un son du kit porte presque toujours le nom d’un autre pad, donc le suffixe vient presque à chaque fois.
- Acceptation : Un son de l’appli posé sur un deuxième pad garde son nom dans la langue de l’appli, suivi du numéro du pad (voulu, L26) ; vrai pour les 16 sons du kit et les sons de fête. Le nom d’un fichier de l’utilisateur n’est jamais traduit.
- Tests rouges : `Cherche18RythmeLangueTest#aKitSoundPutOnAnotherPadStaysTranslated`, `#theSecondPadOfAPartySoundIsTranslatedToo` ; témoin vert `#control_aKitSoundPutOnItsOwnPadIsTranslated`

### C18-rythme-304 (détail) une piste gelée garde la langue du jour où elle a été gelée
- Écran : Pistes audio, Live
- Gestes : Geler la piste « Basse », puis passer l’appli en anglais.
- Vu : La piste dit « Bass » et sa version gelée « ❄ Basse ». Dans l’autre sens, une appli française montre « ❄ Bass ».
- Cause : `rhythm/RhythmViewModel.kt:11702` enregistre « ❄ » suivi du nom affiché ce jour-là ; `DefaultNames.shown` ne connaît pas la forme « ❄ nom ».
- Acceptation : La piste gelée garde son nom, dans la langue du moment ; une piste gelée que l’utilisateur a renommée reste telle quelle.
- Test rouge : `Cherche18RythmeLangueTest#aTrackFrozenInFrenchReadsInEnglish`, `#aTrackFrozenInEnglishReadsInFrench` ; témoin vert `#control_aTrackFrozenAndReadInEnglish`

### C18-rythme-305 (gêne) mode simple : une mélodie nommée dans une autre langue n’est plus reconnue, et « Ma mélodie » prend un autre son
- Écran : Synthé, mode simple
- Gestes : Appli en anglais, une piste « Melody » avec son propre son. Repasser l’appli en français (ou en allemand), ouvrir l’onglet Synthé du mode simple, puis « Enregistrer ma mélodie ».
- Vu : L’écran nomme la piste « Mélodie », mais l’onglet ne s’ouvre pas dessus, et « Ma mélodie » naît avec un autre son que le sien. En anglais, elle prend bien ce son.
- Cause : `rhythm/RhythmViewModel.kt:13094-13102` (`isMelodyName`) cherche le français du nom dans la seule langue du moment, alors que l’affichage reconnaît les noms de toutes les langues (`DefaultNames.french`) ; sert à `melodyTrackId` (`:1135`) et `simpleMelodyTrack` (`:1143-1156`). Le nom traduit vient d’une frappe, ou de « Renommer » puis OK (294).
- Acceptation : Une piste que l’écran nomme « Mélodie » est la piste de mélodie, quelle que soit la langue où elle a été nommée.
- Test rouge : `Cherche18RythmeLangueTest#aMelodyTrackNamedInAnotherLanguageIsStillTheMelody`, `#myMelodyTakesTheSoundOfTheMelodyNamedInEnglish` ; témoin vert `#control_inEnglishMyMelodyTakesThatSound`

### C18-rythme-306 (gêne) la chanson choisie pendant qu’une autre se charge ne se charge pas toute seule si la première échoue
- Écran : Remix, puis ▶ (Rythme, Morceau)
- Gestes : Mettre la chanson A dans le projet ; pendant « Chargement des pistes… », mettre la chanson B et appuyer sur ▶. Les fichiers de A sont illisibles, ou la mémoire manque.
- Vu : « Chargement des pistes… » reste affiché alors que plus rien ne charge ; la lecture ne part pas, et B n’est pas lue tant qu’un autre geste (réglage du Remix, scène, ■, retour dans l’appli) ne renvoie pas le projet. Un second ▶ joue le morceau sans la chanson. Quand A se charge bien, B suit et la lecture part.
- Cause : `rhythm/RhythmViewModel.kt:6713-6760` (`loadStems`) : la branche d’échec sort (`return@launch`) sans regarder si une autre chanson est voulue ; la branche de réussite, elle, relance `pushRemix()`. `stemsLoadEnded`, qui règle le ▶ en attente, n’est pas appelé non plus. Garder : un ▶ annulé reste annulé (259, 272), message dit une seule fois (162).
- Acceptation : La dernière chanson mise dans le projet se charge et part au ▶, même si la précédente n’a pas pu être lue.
- Tests rouges : `Cherche18RythmeEchecTest#theSongChosenWhileAnotherFailsToLoadIsLoaded`, `#aWaitingPlayStartsEvenWhenTheFirstSongFailed` ; témoin vert `#control_theSongChosenWhileAnotherLoadsIsLoadedAndPlays`

### C18-rythme-307 (gêne) « Caler au tempo » raté une fois : l’éteindre et le rallumer ne réessaie pas et ne dit rien
- Écran : Remix, « Caler au tempo »
- Gestes : Chanson à 120, morceau à 90, « Caler au tempo ». La mémoire manque, l’appli le dit. Libérer de la mémoire, éteindre « Caler au tempo », le rallumer.
- Vu : Aucun nouvel essai, aucun message : la chanson garde sa vitesse, bouton allumé, tant que le tempo reste le même et jusqu’à la fermeture de l’appli. Même silence pour une chanson trop loin du tempo : le refus n’est pas redit. Quand le premier calage réussit, éteindre puis rallumer le refait bien.
- Cause : `rhythm/RhythmViewModel.kt:6548` : l’échec est retenu dans `stretchFailed` (`:6550`, `:6570` ; voulu pour les réglages du mixage, REVIEW.md:136) et rien ne l’oublie ; seul `setRemixFollowTempo` (`:6597`) devrait le faire, pas `pushRemix`.
- Acceptation : Rallumer « Caler au tempo » après un échec réessaie, et redit pourquoi si ça rate encore.
- Test rouge : `Cherche18RythmeEchecTest#switchingTheTempoFitOffAndOnTriesAgain` ; témoin vert `#control_aFitThatWorksIsMadeAgainAfterOffAndOn`

### C18-rythme-308 (gêne) ▶ pendant qu’une chanson se charge, puis la chanson enlevée : le chargement reste affiché et rien ne part
- Écran : Remix, puis ▶ (Rythme, Morceau)
- Gestes : Mettre une chanson dans le projet, appuyer sur ▶ pendant « Chargement des pistes… », puis enlever la chanson.
- Vu : « Chargement des pistes… » reste affiché alors que plus rien ne charge, et la lecture ne part pas.
- Cause : `rhythm/RhythmViewModel.kt:6713-6760` (`loadStems`) : quand plus aucune chanson n’est voulue (`setId` nul), aucune branche n’appelle `stemsLoadEnded` ; `clearRemix` (`:6882`) n’annule pas le ▶ en attente (`cancelPlayWhenStemsReady`, `:10494`, dont le commentaire dit pourtant « the song changed »).
- Acceptation : Quand la chanson est enlevée pendant son chargement, « Chargement des pistes… » disparaît ; le ▶ en attente part sans elle ou s’éteint, jamais bloqué.
- Test rouge : `Cherche18RythmeEchecTest#aWaitingPlayStartsWhenTheSongIsTakenAwayDuringItsLoad` ; témoin vert `#control_theSongChosenWhileAnotherLoadsIsLoadedAndPlays`

### C18-rythme-309 (détail) un gros instrument choisi pendant que le précédent de la même piste se lit est refusé, et reste au synthé jusqu’au ■ suivant
- Écran : Clavier, Instruments réels
- Gestes : D’autres pistes jouent déjà de gros instruments (rare : quatre ou cinq). Toucher un instrument réel, changer d’avis pendant « Préparation… » et en toucher un autre, aussi gros.
- Vu : « Trop d’instruments à la fois : « B » joue son son de synthé. Retire un instrument d’une autre piste. » alors que le premier n’est plus dans le morceau et que B tient. B reste au synthé jusqu’au prochain renvoi au moteur (■, ▶ du morceau, changement de partie, Annuler) ou jusqu’à ce qu’on le choisisse de nouveau.
- Cause : `rhythm/RhythmViewModel.kt:3297-3350` (`loadMultiBanks`) : l’instrument abandonné compte encore dans `reservedMulti`, et la sortie qui le jette (« Not needed any more ») ne redemande pas celui qui a été refusé. Même message que 104, autre chemin.
- Acceptation : Quand je change d’avis pendant « Préparation… », c’est le dernier instrument choisi qui joue, dès que le premier est lâché.
- Test rouge : `Cherche18RythmeDeuxTravauxTest#theInstrumentChosenWhileAnotherIsReadPlays` ; témoin vert `#control_theInstrumentChosenOnceTheOtherIsReadyPlays`

### C18-rythme-310 (gêne) l’échec d’un pack est effacé par la fin de « Geler la piste »
- Écran : Batterie en Mode Pro (import d’un pack), Clavier (« Geler la piste »)
- Gestes : Projet avec un morceau. Importer un pack abîmé, passer au Clavier, geler une piste (pendant l’import, ou après son échec sans l’avoir lu), revenir à la Batterie une fois le gel fini.
- Vu : Rien : le message qui disait que le pack n’a pas pu être lu a disparu, aucun son n’est venu et rien n’explique pourquoi.
- Cause : `rhythm/RhythmViewModel.kt:2470-2487` (`audioJob`) : avec `always = true` (gel, `:11706`), il écrit son état dans `_sampleTask` déjà pris par l’import, puis le remet à `Idle` à la fin, sans regarder qui l’a écrit en dernier ; l’échec de l’import (`:8567-8574`) est perdu. Même écriture par les deux autres appels `always = true` : une prise (`:2746`) et les pads du Live (`:6016`).
- Acceptation : Un pack qui n’a pas pu être lu le dit, même si une piste se gèle pendant ou après l’import, jusqu’à ce qu’on l’ait lu ou relancé.
- Test rouge : `Cherche18RythmeDeuxTravauxTest#theFailureOfAPackIsStillSaidAfterAFreezeEnds`, `#theFailureOfAPackIsStillSaidAfterALaterFreeze` ; témoin vert `#control_theFailureOfAPackIsSaid`

### C18-rythme-311 (gêne) après une nouvelle partie vide, l’écran ne suit plus le morceau si la lecture s’arrête autrement que par le ■ général
- Écran : Structure (« + Nouvelle partie vide »), Ligne du temps, puis tous les écrans
- Gestes : Le morceau joue ; ajouter une nouvelle partie vide ; laisser finir le morceau (Simple et Pro), ou l’arrêter par le ■ de la Ligne du temps en plein écran (Pro) ; ▶.
- Vu : L’écran reste sur la partie montrée et ne suit plus celle qui joue. En Mode simple, rien ne le rallume qu’un ■ général ; en Pro, aussi « Réglages du morceau », « suivre le morceau ».
- Cause : `rhythm/RhythmViewModel.kt:3916-3920` (`newSongPart`) éteint « Suivre » et lève `followOffForNewPart` ; seul `togglePlay` (`:10469`) le rallume. `songEnded` (`:4520`), `toggleSong` (`:4215`), `listenFromDrop` (`:4235`) et `listenFromStart` (`:4243`) arrêtent par `toggleTransport` sans le faire, malgré le commentaire de `:3631` (« on again when ▶ stops »).
- Acceptation : Après une nouvelle partie vide, dès que la lecture s’arrête, quelle que soit la façon, l’écran suit de nouveau le morceau au ▶ suivant.
- Tests rouges : `Cherche18RythmeOublisTest#followIsBackOnceTheSongHasEnded`, `#followIsBackAfterTheTimelineStop` ; témoin vert `#control_followIsBackAfterTheGeneralStop`

### C18-rythme-312 (gêne) « Remplacer » un son gardé par un nouveau : pas d’« Annuler », l’ancien son est perdu
- Écran : Clavier, garder un son
- Gestes : Garder un son sous un nom ; tourner un bouton ; garder de nouveau sous le même nom ; « Remplacer ».
- Vu : Le message « gardé » s’affiche sans « Annuler » : le premier son est perdu. Le même remplacement fait par « Renommer » offre bien « Annuler ».
- Cause : `rhythm/RhythmViewModel.kt:1666-1681` (`resolveKeptNameClash`, sortie « Remplacer ») ne pose pas `favoritesDelete`, que la sortie du renommage pose (`:1656-1661`). Vaut pour le synthé, Plaits et l’Acid.
- Acceptation : Quand un son gardé en remplace un autre, le message offre « Annuler », qui rend l’ancien.
- Test rouge : `Cherche18RythmeOublisTest#aKeptSoundReplacedByAnotherCanBeBroughtBack` ; témoin vert `#control_aKeptSoundReplacedByARenameCanBeBroughtBack`

### C18-rythme-313 (détail) une case touchée à la fin de « Montre-moi » : le coup de la démonstration reste dans le son
- Écran : Guide (« Montre-moi »), Batterie
- Gestes : Projet sans structure. « Montre-moi » montre un coup ; pendant sa dernière image, toucher une case d’un autre pad ; ▶.
- Vu : La grille est juste, mais le coup montré par la démonstration s’entend, jusqu’au ■ suivant.
- Cause : `rhythm/RhythmViewModel.kt:1844-1849` (`endTutoDemoShown`) remet le projet sans renvoyer le son au moteur ; `tutoDemo(null)` sort ensuite (`:1861`) avant son `syncEngine()` (`:1866`), et la touche n’envoie que son propre pad.
- Acceptation : Après « Montre-moi », on n’entend que ce que la grille montre, même si on a touché une case pendant la démonstration.
- Test rouge : `Cherche18RythmeOublisTest#aDemonstrationCutByAnEditIsNoLongerHeard` ; témoin vert `#control_aDemonstrationClosedIsNoLongerHeard`

### C18-rythme-314 (gêne) l’« Annuler » du bandeau « Tempo calé sur … » reprend un tempo choisi depuis
- Écran : Tous (bandeau de tempo), feuille du tempo
- Gestes : Projet vide à 120 ; poser une première boucle à 113 (« Tempo calé sur « Boucle » : 113 · Annuler ») ; pendant que le bandeau est là, choisir 100 dans la feuille du tempo ; toucher « Annuler » du bandeau.
- Vu : Le bandeau annonce toujours 113 alors que le projet joue à 100 ; son « Annuler » met 120 : le 100 choisi à la main est perdu (la flèche ↶ du haut le rend).
- Cause : `rhythm/RhythmViewModel.kt:964-969` (`undoTempoSet`) remet le tempo d’avant sans regarder si celui du projet est encore celui que le bandeau a posé ; aucun réglage du tempo (`nudgeTempo` `:11100`, `tapTempo`, `setSheetTempo` `:11152`) n’efface `_tempoSet`. 75 est le même bandeau après ↶, autre chemin.
- Acceptation : Quand j’ai choisi un autre tempo, le bandeau ne me le reprend pas.
- Test rouge : `Cherche18RythmeBandeauxTest#aTempoChosenSinceIsNotTakenAwayByTheBanner` ; témoin vert `#control_theBannerGivesTheTempoBeforeBack`

### C18-rythme-315 (détail) « Revenir au son … » laisse en rouge l’échec du fichier refusé
- Écran : Batterie, carte du pad (Mode Pro)
- Gestes : Pad qui a son propre son ; « Importer » un fichier illisible : le refus s’affiche en rouge ; « Revenir au son … ».
- Vu : Le son du kit est revenu, mais « Ce fichier n’a pas pu être lu… » reste en rouge sur la carte. Les voisins (« Importer », « Micro », « Dossier », « .zip », « Capturer ») l’effacent.
- Cause : `rhythm/RhythmScreen.kt:1692` : n’appelle pas `dismissSampleError()`, comme le font ses voisins (`:1644-1684`) ; `removeSample` (`RhythmViewModel.kt:8636`) ne touche pas à `_sampleTask`.
- Acceptation : Revenir au son du kit efface aussi le message du fichier refusé.
- Test rouge : `Cherche18RythmeBandeauxTest#theRefusalGoesWithTheReturnToTheKitsSound` ; témoin vert `#control_theRefusalIsShownAndTheMicrophoneClearsIt`

### C18-rythme-316 (détail) « ⟳ Boucler » allumé tout seul reste allumé pour de bon si on ouvre un autre projet pendant la lecture
- Écran : Rythme (ou Notes, Acid) pendant que le morceau joue, puis « Mes projets » et Remix
- Gestes : Morceau de deux parties en lecture → poser un coup (« ⟳ Boucler » s'allume de lui-même) → sans toucher ■, ouvrir un autre projet → revenir au premier → Remix, « Jouer ».
- Vu : « ⟳ Boucler » est encore allumé et « Jouer » joue la partie en boucle ; « ▶ le morceau », lui, joue bien le morceau et l'éteint. Avec ■ avant de changer de projet, il s'éteint bien. Le test rouvre le projet par un second modèle, comme le fait le changement de projet ; l'appli tuée laisse la même trace (lu, pas joué).
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:3509-3510` (`loopOnEdit`) et `:3708-3712` (`selectScene`) écrivent dans le projet une boucle que personne n'a choisie (`keepListenChoice`, `:3619-3622`) ; `:3441` la relit à l'ouverture sans savoir qu'elle venait d'elle-même. Seul l'arrêt la retire, et `onCleared` (`:12900`) coupe le moteur sans passer par là.
- Acceptation : Quand je rouvre mon projet, « ⟳ Boucler » est éteint si je ne l'ai jamais allumé moi-même.
- Test rouge : `Cherche18RythmeDrapeauxTest#aLoopThatWentOnByItselfIsNotThereWhenTheProjectIsOpenedAgain`

### C18-rythme-317 (gêne) Un ▶ qui attend « Chargement des pistes… » oublie lequel c'était
- Écran : Morceau et Remix, juste après l'ouverture d'un projet qui a une chanson séparée
- Gestes : Pendant « Chargement des pistes… » : « ▶ cette partie » sur une partie plus longue que son motif ; ou « ▶ le morceau » quand la structure a été vidée, avec « À la fin : s'arrêter » (le réglage de départ).
- Vu : Chargement fini, la partie ne boucle que son motif au lieu de toute sa longueur ; et le morceau réglé pour s'arrêter tourne sans fin. Chanson déjà chargée, les deux gestes font ce qu'ils disent.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:10504` (`stemsLoadEnded`) appelle `startPlaying(null)` pour tous : `partPlayAsked` est déjà retombé (`togglePart`, `:10549-10551`), et `toggleWholeSong` (`:10580`) n'arme sa fin que si la lecture a déjà commencé.
- Acceptation : Le bouton que j'ai touché pendant le chargement fait, une fois la chanson prête, ce qu'il fait d'habitude.
- Tests rouges : `Cherche18RythmeDrapeauxTest#aLongPartPlaysWholeEvenWhenItWaitedForTheSong`, `Cherche18RythmeDrapeauxTest#aSongWithoutStructureSetToStopEndsAfterOnePassEvenWhenItWaited`

### C18-rythme-318 (détail) ▶ pendant le chargement, puis ● et ■ : la musique repart toute seule
- Écran : Rythme ou Remix, chanson séparée en cours de chargement
- Gestes : ▶ pendant « Chargement des pistes… » → ● et choisir ses pads ou ses touches (la prise part) → ■ avant la fin du chargement.
- Vu : Tout est arrêté, puis la musique démarre toute seule quand la chanson est prête.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:10467-10469` (`togglePlay` en lecture) et `:9466-9480` (`toggleRecord`) ne lèvent pas `playWhenStemsReady`, que `stemsLoadEnded` (`:10500-10505`) honore ensuite. Même attente que 259 et 272, par une autre sortie.
- Acceptation : Après ■, rien ne repart sans moi.
- Test rouge : `Cherche18RythmeDrapeauxTest#theLastStopIsObeyedWhateverWaited`

### C18-rythme-319 (détail) « À la fin : recommencer » choisi pendant la lecture n'est pas suivi quand il n'y a pas encore de structure
- Écran : Morceau (Mode Pro), « Réglages du morceau », sans partie dans la structure
- Gestes : « À la fin : s'arrêter » → « ▶ le morceau » → pendant qu'il joue, choisir « recommencer ».
- Vu : Le réglage affiche « recommencer », mais la musique s'arrête quand même au bout du passage.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:3645-3648` (`setSongLoops`) ne revoit la fin que si un morceau structuré joue ; la fin armée une seule fois par `endAloneAfterOnePass` (`:10589`) reste. Même cause : la partie allongée pendant ce passage (« Longueur » de la batterie, `setDrumBars` `:10922`, 1 puis 2 mesures) s'arrête à l'ancienne longueur, sa seconde moitié n'est jamais jouée.
- Acceptation : Si je choisis « recommencer » pendant la lecture, la musique recommence ; si j'allonge la partie, elle est jouée en entier avant l'arrêt.
- Test rouge : `Cherche18RythmeDrapeauxTest#startOverChosenDuringTheSinglePassIsHeard`, `Cherche18RythmeUnPassageTest#onePassOfAPartMadeLongerPlaysItWhole` (témoin : `#control_onePassOfAPartLeftAsItIs`)

### C18-rythme-320 (gêne) une prise Live où je touche un réglage réécrit faux sa courbe « Sur toute la partie », avant même mon geste
- Écran : Live, ● ; carte « Courbes », « Boucle » ou « Par partie », « Sur toute la partie »
- Gestes : Batterie d'une mesure, partie de plusieurs mesures ; courbe du filtre (ou du volume, en choisissant « Boucle » car la carte s'ouvre sur « Morceau ») « Sur toute la partie », un point à la première mesure et un autre à la deuxième → en Live, ●, laisser jouer deux mesures ou plus → bouger ce même réglage → ■ → écouter le morceau écrit.
- Vu : Du début de la prise jusqu'au geste, le réglage reste à la valeur de la première mesure : le reste de la courbe, entendu pendant la prise, n'est pas dans le morceau (0,2 partout au lieu de 0,2 puis 0,8). Pareil si ● est touché au milieu de la boucle. Une courbe d'une mesure, elle, est bien gardée.
- Cause : `bakedBeats` (PM/Performance.kt:480, 484) lit la courbe sur la longueur de la batterie, décalée du départ de la batterie (:482), et ignore `loopSteps` ; le moteur, lui, compte depuis le début de la scène (`engine/src/main/cpp/core/Engine.cpp:934`, `1453-1455`), remis à zéro par le départ, un changement de scène ou une ligne entière lancée, pas par une seule piste. Voisin de 116, dans une autre fonction.
- Acceptation : Une prise Live garde la courbe « Sur toute la partie » (Boucle ou Par partie) telle que je l'ai entendue jusqu'à mon geste, même si ● est touché en cours de boucle ou si je lance une seule piste.
- Tests rouges : `Cherche18RythmeModelPriseCourbeTest#aWholePartCurveIsKeptAsHeardUpToTheGesture` ; `Cherche18RythmeModelPriseCourbeTest#aTakeStartedInTheMiddleOfTheLoopKeepsTheCurveAsHeard` (témoin vert : `Cherche18RythmeModelPriseCourbeTest#control_aOneBarCurveIsKeptAsHeardUpToTheGesture`)

### C18-rythme-321 (gêne) « Annuler » après « Créer le fichier MIDI » défait un geste de plus, ou rend un mauvais niveau d'export
- Écran : Mix, « Créer le fichier MIDI des notes », puis ↶
- Gestes : a) choisir « Streaming », poser un coup, enlever le niveau visé, créer le fichier MIDI, ↶. b) exporter un WAV en « Club », poser un coup, « Streaming », un coup, « Apple », créer le fichier MIDI, ↶.
- Vu : a) le coup disparaît et le niveau visé reste éteint : ↶ a sauté mon dernier geste. b) le niveau revient à « Club » au lieu de « Streaming ».
- Cause : `exportMidi` (`app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:12783-12795`) rafraîchit `madeFrom` mais laisse le niveau du dernier export audio ; `undo` (`:11232-11252`) prend alors le fichier MIDI pour un export audio tout frais.
- Acceptation : Après « Créer le fichier MIDI », Annuler défait mon dernier geste, et lui seul.
- Tests rouges : `Cherche18RythmeMidiAnnulerTest#undoAfterAMidiFileUndoesTheLastGestureOnly` ; `Cherche18RythmeMidiAnnulerTest#undoAfterAMidiFileGivesBackTheTargetBefore` (témoins verts : les deux `control_…`)

### C18-rythme-322 (gêne) sorti par « Accueil » de la découpe d'une autre chanson, le tableau des pistes de Remix ouvre encore cette autre chanson
- Écran : Remix, « Découper » d'une chanson de la bibliothèque, puis Accueil et retour dans Remix
- Gestes : Projet avec la chanson A ; dans la bibliothèque, ouvrir la découpe de la chanson B ; « Accueil » ; revenir dans Remix ; « Ouvrir le tableau des pistes ».
- Vu : L'écran de Remix nomme A, mais le tableau ouvert est celui de B.
- Cause : `cutApart` (`app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:6787`) met B à part ; seul `closeApart` (`:6815`), appelé par la fermeture de la découpe (`remix/RemixScreen.kt:367, 369`), l'enlève. `remixVisit` (`ui/AppRoot.kt:277-286`) ferme la page sans l'enlever.
- Acceptation : Dans Remix, « Ouvrir le tableau des pistes » ouvre toujours la chanson de mon projet, quel que soit le chemin par lequel j'étais sorti de la découpe d'une autre.
- Test rouge : `Cherche18RythmeAutreChansonTest#backFromHomeTheBoardIsTheProjectsSong` (témoin vert : `Cherche18RythmeAutreChansonTest#control_theCutClosedFirstTheBoardIsTheProjectsSong`)

### C18-rythme-323 (gêne) une piste gelée n'est pas dite périmée quand une partie s'allonge ou raccourcit
- Écran : Menu d'une piste gelée ; Rythme, « Longueur »
- Gestes : Morceau de deux parties ; geler la mélodie ; allonger la première partie (longueur du motif, du 303 ou d'une autre mélodie, de 1 à 2 mesures) ; ▶ le morceau ; ouvrir le menu de la piste gelée.
- Vu : La partie dure deux fois plus longtemps, le son gelé reste posé comme avant : il est décalé dès la deuxième partie. Le menu dit « Dégeler » sans prévenir que le morceau a changé depuis le gel.
- Cause : `Freeze.signature` (PM/Freeze.kt:42-55) ne regarde pas la longueur des parties (`partSteps`), qui vient des motifs quand la partie n'a pas de longueur à elle.
- Acceptation : Si j'allonge ou raccourcis une partie, la piste gelée me dit que le morceau a changé depuis le gel.
- Test rouge : `Cherche18RythmeModelLecteursTest#aFrozenTrackIsSaidStaleWhenAPartGotLonger` (témoin vert : `Cherche18RythmeModelLecteursTest#control_aFrozenTrackIsSaidStaleWhenTheTempoChanged`)

### C18-rythme-324 (détail) « Fill à la fin » fait taire un pad qui boucle sur ses propres pas
- Écran : Morceau, feuille d'une partie, « Fill à la fin »
- Gestes : Motif de 2 mesures ; un pad de percussion avec un coup au pas 3 et « Ce pad boucle sur » 4 pas ; « Fill à la fin ».
- Vu : La percussion, entendue partout, s'arrête pendant toute la mesure du fill.
- Cause : `fillAtEnd` (PM/PartIntents.kt:222-223) garde les coups écrits dans la dernière mesure, pas ceux que la boucle du pad y joue, puis enlève la boucle.
- Acceptation : Pendant le fill, un pad qui boucle sur ses propres pas joue les coups qu'il aurait joués sans le fill, sauf là où le fill écrit les siens.
- Test rouge : `Cherche18RythmeModelLecteursTest#aFillKeepsThePadThatLoopsOnItsOwn` (témoin vert : `Cherche18RythmeModelLecteursTest#control_aFillKeepsTheSameHitsWrittenOut`)

### C18-rythme-325 (détail) « Ce pad boucle sur » ne retient pas la partie pendant que le morceau joue
- Écran : Rythme, le morceau joue et les écrans le suivent (« Suivre » allumé et « ⟳ Boucler » éteint, comme au départ).
- Gestes : Le morceau joue et les écrans le suivent ; un pad choisi (hors « Tous les pads »), toucher − puis + de « Ce pad boucle sur », ou « Comme la boucle ».
- Vu : La partie passe à la suivante pendant le réglage. Un coup posé ou la longueur du motif, eux, allument « ⟳ Partie ».
- Cause : `patternShown` (PM/Scenes.kt:720-721) compare les coups des pads, pas la longueur propre de chacun.
- Acceptation : Régler la boucle d'un pad pendant que le morceau joue garde la partie sous mon doigt, comme poser un coup.
- Test rouge : `Cherche18RythmeModelLecteursTest#aPadsOwnLoopIsAnEditOfTheSceneShown` (témoin vert : `Cherche18RythmeModelLecteursTest#control_aHitAndThePatternsLengthAreEditsOfTheSceneShown`)

### C18-rythme-326 (gêne) une voix enregistrée par-dessus une boucle qui suit le tempo est étirée au prochain changement de tempo
- Écran : Pistes audio, enregistrer sur une piste qui tient une boucle
- Gestes : Projet sans parties, ou enregistrement réglé sur « la partie » ; piste audio avec une boucle qui suit le tempo ; enregistrer une voix sur cette piste ; changer le tempo du morceau.
- Vu : La voix est étirée comme la boucle qu'elle a remplacée. Une voix enregistrée ailleurs garde sa vitesse et propose « Recaler sur le tempo ».
- Cause : `withTake` (PM/Takes.kt:64-80) copie l'ancien son et ne remet pas `fit` à faux, alors que la note du champ (PM/AudioTracks.kt:129-134) dit qu'une prise garde sa vitesse.
- Acceptation : Une voix que j'enregistre garde sa vitesse quand je change le tempo, même si elle remplace une boucle.
- Test rouge : `Cherche18RythmeModelLecteursTest#aVoiceRecordedOverALoopKeepsItsSpeed` (témoin vert : `Cherche18RythmeModelLecteursTest#control_aVoiceRecordedOverAnotherSoundKeepsItsSpeed`)

### C18-rythme-327 (gêne) « Dégeler » efface la mesure qu’on vient de refaire sur le son gelé
- Écran : Pistes audio, piste « ❄ … » ; menu de l’instrument.
- Gestes : un morceau, un instrument gelé (« Geler la piste ») ; Pistes audio, sur la piste « ❄ … », « Refaire un passage », « à la mesure », une mesure, « Refaire la mes. 1 », jouer ou chanter ; puis « Dégeler » dans le menu de l’instrument.
- Vu : la mesure refaite remplace le son gelé à cet endroit, mais la piste reste « le son gelé » de l’instrument : « Dégeler » l’enlève tout entière, la mesure refaite avec, sans prévenir (↶ la rend). Après une prise entière au même endroit, rien n’est effacé.
- Cause : `placePunch` (RVM:2825) garde `frozenFrom` et `frozenSignature`, que `withTake` (PM/Takes.kt:84) et `chooseTake` (PM/AudioTracks.kt:323) remettent à zéro ; règle écrite : `docs/REVIEW.md:852` (« une prise ou un choix de prise sur l’audio gelé d’une piste la dégèle »).
- Acceptation : après une mesure refaite sur le son gelé, « Dégeler » rend ses notes à l’instrument sans effacer le passage refait, et l’instrument ne s’entend jamais deux fois.
- Tests rouges : `Cherche18RythmePisteGeleeTest#unfreezingNeverTakesTheRedoneBarAway` (témoin vert : `Cherche18RythmePisteGeleeTest#control_aNewTakeOnAFrozenSoundGivesTheInstrumentBack`)

### C18-rythme-328 (gêne) Une boucle posée dans le Live sur une piste gelée puis vidée fait taire l’instrument, et « Dégeler » l’efface
- Écran : Pistes audio, puis Live.
- Gestes : geler un instrument ; Pistes audio, « Options de ❄ … », « Vider la piste » (l’instrument rejoue) ; Live, une case batterie vide, « Un son de ma bibliothèque » ; écouter le morceau, puis « Dégeler » l’instrument.
- Vu : la boucle va sur la piste vidée et l’instrument se tait dans tout le morceau ; son menu dit de nouveau « Dégeler », qui efface la boucle (↶ la rend).
- Cause : `clearAudioClip` (RVM:2238) vide le clip sans effacer `frozenFrom` ; `withAudioInCell` (PM/LiveCells.kt:290-292) reprend la première piste audio sans clip, et `Freeze.audioOf`/`frozenIds` (PM/Freeze.kt) prennent alors la boucle pour le son gelé. Autre chemin que C18-rythme-43 (`putClip`).
- Acceptation : une piste gelée qu’on vide n’a plus de lien avec l’instrument : ce qu’on y pose ensuite ne le fait pas taire et n’est jamais effacé par « Dégeler ».
- Tests rouges : `Cherche18RythmePisteGeleeTest#aLoopOnAnEmptiedFrozenTrackLeavesTheInstrumentPlaying`, `Cherche18RythmePisteGeleeTest#aLoopOnAnEmptiedFrozenTrackIsNotUnfrozenAway` (l’état « vidée, donc dégelée » est vérifié au passage dans les deux)

### C18-rythme-329 (gêne) Une piste cochée « suit les accords » après coup ne rejoint jamais les accords affichés
- Écran : Morceau, « Accords du morceau (toutes les parties) », « Pistes qui suivent les accords ».
- Gestes : morceau fait à la main en Do majeur, une basse sur Do pendant quatre mesures (aucune piste ne suit au départ) ; « Accords du morceau », « Pop », « Appliquer à tout le morceau » ; rouvrir, cocher la basse ; « Pop », « Appliquer » de nouveau.
- Vu : la grille montre Do Sol La m Fa et la basse est cochée, mais elle joue toujours Do Do Do Do, même en réappliquant. Avec une autre suite (La m Fa Do Sol), elle part de travers : La Si Mi Ré.
- Cause : `setFollowsChords` hors essai (RVM:11622) allume le suivi sans toucher aux notes ; `ChordTrack.withChordsOf` (PM/ChordTrack.kt:159) décale ensuite depuis les accords **écrits** de la partie, que cette piste n’a jamais joués : même suite, décalage nul. La racine est là, `setFollowsChords` n’est que la porte la plus courante. À la réparation : une piste déjà jouée sur les accords affichés doit se décaler de zéro.
- Acceptation : une piste que je coche dans « Pistes qui suivent les accords » suit les accords affichés, au plus tard quand je touche « Appliquer », en gardant sa forme ; une piste déjà jouée sur ces accords ne bouge pas.
- Tests rouges : `Cherche18RythmeSuitAccordsTest#aTrackAskedToFollowLaterJoinsTheChordsWhenTheyAreAppliedAgain`, `Cherche18RythmeSuitAccordsTest#aTrackAskedToFollowLaterPlaysTheNextProgression` (témoin vert : `Cherche18RythmeSuitAccordsTest#control_aTrackAskedToFollowDuringTheTrialPlaysTheChords`)

### C18-rythme-330 (détail) « Dupliquer » du menu d’une note ne fait rien, sans un mot, quand la place manque
- Écran : Notes (piano roll), menu d’une note.
- Gestes : une note sur le dernier temps de la boucle ; appui long sur elle, « Dupliquer ».
- Vu : le menu se ferme et rien ne se passe. Le même « Dupliquer » de la barre de sélection dit, lui, « Plus de place : allonge la boucle pour que tout y tienne. »
- Cause : `synth/PianoRoll.kt:1576` ignore `dropped`, que la barre lit (`PianoRoll.kt:705-709`, « copies that do not fit in the loop are said, not silently lost »).
- Acceptation : « Dupliquer » du menu d’une note dit « Plus de place… » quand une copie ne tient pas dans la boucle, comme la barre.
- Test rouge : `Cherche18RythmeMenuNoteTest#duplicatingTheLastNoteFromItsMenuSaysThereIsNoRoom` (témoin vert : `Cherche18RythmeMenuNoteTest#control_duplicatingAnEarlyNoteFromItsMenuCopiesIt`)

### C18-rythme-331 (grave) Une partie déplacée pendant qu’elle joue : la prise Live écrit une autre partie que celle entendue
- Écran : Structure (briques), puis Live.
- Gestes : trois parties A, B, C ; C joue seule ; la faire glisser sur la case F ; ouvrir Live, enregistrer la performance, puis Stop.
- Vu : Live allume encore la rangée C, vide, alors que la musique entendue est en F ; la prise remplace le morceau par la partie C (vide, ou l’autre partie si les deux ont été échangées), pas par ce qu’on a entendu. Portée : une partie qui joue seule, ou une grille Live lancée à la main ; dans le morceau, `leaveSongForLive` (RVM:5325) refait la grille avant la prise. L’ancien morceau reste dans « Versions du morceau » ; c’est la performance qui est perdue.
- Cause : `followSceneMove` (RVM:3803) traduit la partie entendue et celle qui attend, jamais `_liveGrid`, qu’il faut traduire en entier (rangée, rangée en attente, ce qui joue et attend dans chaque colonne) ; `armPerformance` part de `liveNow()` (RVM:4555), qui la lit. Appelants : `moveScene` (RVM:3759), `removeEmptyScene` (RVM:3731), annuler et rétablir.
- Acceptation : quand je déplace une partie qui joue, Live allume sa nouvelle rangée, et la prise écrit la partie que j’entends.
- Tests rouges : `Cherche18RythmeNumeroRepriseTest#aLiveTakeAfterAPartMovedWritesThePartHeard`, `Cherche18RythmeNumeroRepriseTest#theLiveGridFollowsAPartMovedWhileItPlays` (témoin vert : `Cherche18RythmeNumeroRepriseTest#control_aLiveTakeWithNothingMovedWritesThePartHeard`)

### C18-rythme-332 (gêne) « Ramener » une version pose la courbe d’une piste supprimée sur la nouvelle piste
- Écran : « Versions du morceau ».
- Gestes : une courbe de volume du morceau qui descend à zéro sur « Piste 2 » ; une prise Live remplace le morceau (l’ancienne version est gardée) ; supprimer « Piste 2 », « + Piste » ; « Versions du morceau », « Ramener ».
- Vu : la piste neuve baisse jusqu’au silence, par une courbe que personne n’a dessinée sur elle.
- Cause : `restoreVersion` (PM/SongVersions.kt:126-132) vérifie seulement que le numéro de piste existe, et une piste neuve reprend le numéro libéré ; `removeInstrumentTrack` (PM/Tracks.kt:152-161) ne nettoie pas les courbes des versions gardées. Règle écrite dans la fonction : « a lane of a track deleted since stays gone ». Les notes, elles, sont bien nettoyées (témoin joué).
- Acceptation : « Ramener » une version ne pose jamais sur une piste neuve la courbe d’une piste supprimée.
- Test rouge : `Cherche18RythmeModelNumeroRepriseTest#aVersionBroughtBackPutsNoCurveOfADeletedTrackOnTheNewOne` (témoins verts : `Cherche18RythmeModelNumeroRepriseTest#control_aVersionBroughtBackGivesTheTrackItsOwnCurve`, `Cherche18RythmeModelNumeroRepriseTest#control_theNotesOfADeletedTrackStayGone`)

### C18-rythme-333 (gêne) La fiche d’une piste neuve montre l’historique de la piste supprimée, et « Ramener » lui pose sa couche
- Écran : Guide, fiche d’une piste, « Historique ».
- Gestes : sur « Piste 2 », ajouter une couche de son puis la retirer ; supprimer la piste, « + Piste » ; ouvrir la fiche de la piste neuve, « Historique », « Ramener » sur la couche retirée.
- Vu : des lignes d’une piste qui n’existe plus ; « Ramener » ajoute à la piste neuve la couche de l’ancienne, au lieu de « Cette piste n’est plus là : rien à ramener. »
- Cause : l’historique est rangé par numéro (`inst:1`, PM/guide/GuideState.kt:71) et n’est jamais vidé quand la piste part (PM/Tracks.kt:152-161) ; `tryRevert` (PM/guide/GuideActions.kt:195-198) ne compare que le réglage actuel. Même racine (lu, non joué) : PM/guide/GuideAnalyzer.kt:255, une carte d’effets peut se dire « déjà en place » sur la piste neuve.
- Acceptation : une piste neuve commence avec un historique vide.
- Tests rouges : `Cherche18RythmeModelNumeroRepriseTest#aNewTrackHasNoHistoryOfTheDeletedOne`, `Cherche18RythmeModelNumeroRepriseTest#aLineOfTheDeletedTrackPutsNothingOnTheNewOne` (témoin vert : `Cherche18RythmeModelNumeroRepriseTest#control_theTrackThatStaysGetsItsLayerBack`)

### C18-rythme-334 (détail) « Garder ce que je viens de jouer » écrit les notes d’une piste supprimée dans la nouvelle
- Écran : Sons, « Garder ce que je viens de jouer ».
- Gestes : jouer quelques touches sur « Piste 2 », la supprimer, « + Piste » aussitôt, « Garder ce que je viens de jouer » (dans les huit mesures).
- Vu : les notes jouées sur l’ancienne piste arrivent dans la neuve.
- Cause : `removeTrack` (RVM:1264) n’enlève pas les notes jouées de cette piste, et `keepPlayed` (RVM:10195) vérifie seulement que le numéro existe. Jumeau de 235.
- Acceptation : « Garder » ne met jamais dans une piste neuve ce qui a été joué sur une piste supprimée.
- Test rouge : `Cherche18RythmeNumeroRepriseTest#keepingWhatWasPlayedPutsNothingOfADeletedTrackInTheNewOne` (témoin vert : `Cherche18RythmeNumeroRepriseTest#control_keepingWhatWasPlayedOnTheTrackThatStays`)

### C18-rythme-335 (gêne) La carte de la dernière découpe reste après le départ du son, et taille le son suivant
- Écran : Remix, la carte sous les boutons de « Piocher dans la chanson ».
- Gestes : Poser un bout de voix sur le pad 9 ; dans Batterie, toucher « Revenir au son Tom médium » (ou donner un autre son au pad) ; revenir au Remix.
- Vu : son retiré : la phrase « Voix 1 » remplace « Tom médium » sur le pad 9 reste ; autre son : Début, Fin, Fondu et ▶ agissent sur cet autre son.
- Cause : `_remixCut` (RVM:7010) ne retient que le pad et la phrase ; seuls une nouvelle découpe et ↶ (RVM:11264) l’effacent, jamais `removeSample` (8636), `removeSampleOf` (11002), un nouveau son (8780) ni un kit entier (`putKit`, 7892) ; `editCut` (7316) agit sur le pad sans regarder ce qu’il porte.
- Acceptation : La carte disparaît dès que le pad ne porte plus la découpe qu’elle nomme ; ses poignées ne touchent jamais un autre son.
- Tests rouges : `Cherche18RythmeCarteCoupeTest#theCardGoesWhenThePadsSoundIsTakenOff`, `#theCardNeverTrimsAnotherSoundPutOnThePad` (témoin vert : `#control_theCardTrimsItsOwnCut`)

### C18-rythme-336 (détail) « Associer un bouton » attend encore après avoir quitté la page MIDI
- Écran : Plus › Clavier MIDI, « Associer un bouton ».
- Gestes : Choisir un réglage ; ne rien tourner ; quitter la page par Retour ; plus tard, tourner un bouton du contrôleur.
- Vu : rien ne dit plus que l’appli attend ; ce bouton est associé au réglage choisi tout à l’heure, enregistré dans le projet, et son ancien lien est remplacé sans un mot.
- Cause : `_learning` (RVM:2959) n’est levé que par « Annuler » ou par le premier bouton tourné, sur n’importe quel écran (`midiControl`, RVM:2979) ; quitter la page (AppRoot.kt:4404) ne l’arrête pas.
- Acceptation : Quitter la page MIDI arrête l’attente : un bouton tourné ensuite garde son rôle.
- Test rouge : `Cherche18RythmeAssocierTest#aKnobTurnedAfterLeavingThePageIsNotTiedForGood` (témoin vert : `#control_aKnobTurnedOnThePageIsTied`)

### C18-rythme-337 (détail) Essayer 3/4 puis revenir à 4/4 avance une voix qui commence tard dans sa mesure
- Écran : Réglages du morceau, la mesure.
- Gestes : Une voix qui commence au 15e des 16 pas de la mesure (début coupé avec « Garder la sélection ») ; 3/4 ; 4/4.
- Vu : la voix entre 3 pas trop tôt (0,37 s à 120 BPM) et y reste, si elle partait dans le dernier temps de la mesure ; la batterie, elle, retrouve sa place.
- Cause : `withBeatsPerBar` (PM/Scenes.kt:549) ramène la place dans la mesure au dernier pas de la mesure courte et n’en garde rien : 14, 11, 11. Même fonction que 143 (longueurs), autre ligne.
- Acceptation : Essayer une mesure puis revenir remet chaque enregistrement exactement où il était.
- Test rouge : `Cherche18RythmeModelAllerRetourMesureTest#aVoiceLateInItsBarComesBackWhereItWas` (témoin vert : `#control_aVoiceOnTheBarLineOrEarlyInItComesBack`)

### C18-rythme-338 (gêne) Pads : « Ajouter une couche » sur un pad rogné coupe aussi le son ajouté, aux marques d'un autre son
- Écran : Batterie (Pro), carte du pad › « Régler le son : début, fin, hauteur… », puis « Réglages du pad » › « Couches ».
- Gestes : un son posé sur un pad, « Début » et « Fin » réglés pour n'en garder qu'un bout (ou un pad rempli par « Découper en tranches ») ; « Ajouter une couche » avec un autre son ; frapper fort.
- Vu : le deuxième son est coupé aux marques du premier. Mesuré au moteur : pad gardé de la moitié aux trois quarts, couche d'une seconde, on en entend 0,25 s (1,00 s sur un pad entier), et ni son début ni sa fin. Rien ne le dit, alors que le pad calé au tempo, lui, prévient.
- Cause : `Sampler::start` choisit la couche puis `shape` lui applique le début et la fin du pad (Sampler.cpp:225-226 et 253-258) ; `PadSamples.pushPads` n'envoie qu'une région par pad (PadSamples.kt:156-170), `PadLayer` n'en a pas (PM/Project.kt:631) et `addPadLayer` ne le regarde pas (RVM:11013).
- Acceptation : « J'ajoute une couche à un pad rogné : en frappant fort, j'entends mon deuxième son en entier (ou l'appli me dit pourquoi elle ne le prend pas). »
- Test rouge : `Cherche18RythmeCouchesRogneesTest#aLayerOfATrimmedPadIsNotCutAtItsMarks` (témoin vert : `#control_aLayerOfAWholePadIsHeardWhole`). Le test recalcule la coupe d'après les réglages envoyés : une réparation dans le moteur (région par couche) demande un test hôte à côté de `testPadLayers` (engine/host-tests/studio_tests.inc:634) ; un refus doit être dit.

### C18-rythme-339 (gêne) « Réglages du son » reste affiché sur une piste jouée par un sample ou la 808, et ne change rien
- Écran : Sons, Mode Pro, une piste jouée par un sample, un vrai instrument ou la 808.
- Gestes : Choisir un sample (ou « Basse 808 ») pour la piste, descendre à « Réglages du son », tourner « Coupure » ou changer « Forme d'onde ». Même chemin par le menu de la piste, « Régler le son (filtre, enveloppe…) ».
- Vu : Toute la carte est là, les curseurs bougent, une étape d'annulation s'ajoute, mais le son entendu ne change pas : ce sont les réglages du synthé, qui ne joue pas. Avec Plaits, la même carte est bien rangée.
- Cause : `synth/SynthScreen.kt:565` (`SoundSections`) ne range la carte que pour Plaits (`synthEngine != 1`), pas pour 2 (sample), 3 (vrai instrument) ni 4 (808) ; `rhythm/RhythmViewModel.kt:9760` (`setSynthParam`) n'écrit que `track.synth` ; `engine/src/main/cpp/core/InstrumentTrack.h:110-115` (`noteOn`) joue le sample, l'instrument ou la 808 à la place du synthé. `applySynthPreset`, juste après `setSynthParam`, connaît le cas et ramène la piste au synthé. Limite : tant que le sample ou le vrai instrument n'est pas chargé (absent, illisible, en chargement, trop lourd), la piste joue son synthé (`InstrumentTrack.h:112-113`, `RhythmViewModel.kt:3308-3326`) : la carte doit y rester, et regarder le seul numéro du moteur serait une fausse réparation. Le vrai instrument (moteur 3) est lu, pas joué. L'entrée du menu « Régler le son (filtre, enveloppe…) » (`synth/TrackBar.kt:232`) promet un filtre : à accorder.
- Acceptation : Quand ma piste joue un sample, un vrai instrument chargé ou la 808, je ne vois plus les réglages du synthé.
- Tests rouges : `Cherche18RythmeReglagesMuetsTest#aTrackPlayedByASoundFileDoesNotShowTheSynthsSettings`, `#aTrackPlayedByThe808DoesNotShowTheSynthsSettings` (témoins verts : synthé, Plaits, sample sans son)

### C18-rythme-340 (gêne) Un roulement « Montant » descend dans le fichier MIDI
- Écran : Rythme (roulement d'un coup), puis Exporter, « Créer le fichier MIDI ».
- Gestes : Tenir un coup → roulement × 4 → « ↗ Montant » → créer le fichier MIDI → l'ouvrir dans un autre logiciel.
- Vu : Le roulement, qui monte dans l'appli, descend dans le fichier (forces 127, 108, 92, 78). « ↘ Descendant » y descend aussi, mais moins bas que ce qu'on entend (78 au lieu de 64).
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/MidiFile.kt:172` (`drumNotes`) baisse chaque coup de 15 % sans jamais lire `Hit.ramp` ; le moteur, lui, la suit (`engine/src/main/cpp/core/Engine.cpp:1030-1075`, de la moitié à la pleine force). Le commentaire du fichier promet « as the engine plays them ».
- Acceptation : Dans le fichier MIDI, mon roulement monte ou descend comme je l'entends dans l'appli.
- Tests rouges : `Cherche18RythmeModelFichierMidiTest#aRisingRollRisesInTheFile`, `#aFallingRollEndsAtHalfInTheFile` (témoin vert : `#control_aPlainRollFallsALittle`)

### C18-rythme-341 (gêne) Un triolet boite dans le fichier MIDI dès qu'il y a du swing
- Écran : Rythme (« Triolet » sur 2 pas), puis Exporter, « Créer le fichier MIDI ».
- Gestes : Mettre du swing → poser un triolet sur 2 pas → créer le fichier MIDI.
- Vu : Dans l'appli, les trois coups sont réguliers ; dans le fichier, le dernier arrive en retard (0, 16, 44 au lieu de 0, 16, 32).
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/MidiFile.kt:67-70` (`swung`) retarde chaque note selon le pas où elle tombe, donc un coup du triolet tombé dans un pas impair part seul en retard ; le moteur retarde le départ du triolet puis répartit les coups également (`engine/src/main/cpp/core/Engine.cpp:1030-1075`). Passer la batterie par `warped` ne suffirait pas : le triolet boiterait encore.
- Acceptation : Dans le fichier MIDI, mes triolets restent réguliers, avec ou sans swing.
- Tests rouges : `Cherche18RythmeModelFichierMidiTest#aTripletStaysEvenWithTheSwing`, `#aTripletFromAnOddStepStaysEvenWithTheSwing` (témoin vert : `#control_aTripletWithoutSwingIsEven`)

### C18-rythme-342 (détail) « Décalage du coup » n'est pas écrit dans le fichier MIDI
- Écran : Rythme (réglages d'un coup, « Décalage »), puis Exporter, « Créer le fichier MIDI ».
- Gestes : Décaler un coup de 40 ms en retard → créer le fichier MIDI.
- Vu : Le coup est écrit pile sur la grille : le jeu « en arrière » réglé à la main est perdu, sans un mot.
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/MidiFile.kt:154-176` (`drumNotes`) ne lit jamais `Hit.offset` (`project-model/src/main/kotlin/com/pocketstudio/model/Project.kt:679-684`). Limite : un coup avancé sur le tout premier pas ne peut pas s'écrire avant le début.
- Acceptation : Un coup que j'ai décalé est décalé de la même façon dans le fichier MIDI.
- Test rouge : `Cherche18RythmeModelFichierMidiTest#aHitMovedLateIsWrittenLate` (témoin vert : `#control_aHitOnTheGridIsWrittenOnTheGrid`)

### C18-rythme-343 (gêne) Geler une piste coupée la fait entendre ; geler une piste en solo la fait taire
- Écran : Mode Pro, menu de la piste, « Geler la piste (rendu audio, moins de calcul) ».
- Gestes : Couper une piste (M) → la geler. Ou : mettre une piste en solo (S) → la geler.
- Vu : La piste coupée se remet à jouer dans le morceau. La piste écoutée seule devient muette : le solo reste sur la tranche vidée, et la piste gelée est rangée avec celles qu'on n'entend pas.
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/Freeze.kt:64-80` (`frozen`) crée la piste audio par `addAudioTrack`, avec une tranche neuve (`project-model/src/main/kotlin/com/pocketstudio/model/AudioTracks.kt:260`) ; ni elle ni `freezeTrack` (`RhythmViewModel.kt:11682-11742`) ne reprennent « coupé » et « solo » de la piste d'origine. Le rendu, lui, lève exprès « coupé » (RVM, vers 12072) : c'est voulu, n'y pas toucher. À décider avec la réparation : au dégel, un « coupé » changé entre-temps revient sur la piste.
- Acceptation : Geler une piste ne change pas ce que j'entends : coupée, elle reste coupée ; seule, elle reste seule.
- Tests rouges : `Cherche18RythmeModelGelMuetteTest#aMutedTrackStaysMutedOnceFrozen`, `#aTrackHeardAloneStaysHeardOnceFrozen` (témoin vert : `#control_aTrackHeardIsStillHeardOnceFrozen`)

### C18-rythme-344 (gêne) Plaits : « Déclin » et « Couleur » ne changent rien sur neuf modèles
- Écran : Sons, Mode Pro, moteur Plaits.
- Gestes : Choisir « Corde pincée », « Modal », « Grosse caisse », « Caisse claire », « Charley », « Chiptune » ou une banque « FM 6 op. » → tourner « Déclin » ou « Couleur ».
- Vu : Le curseur bouge, le chiffre change, une étape d'annulation s'ajoute, et le son reste exactement le même. Mesuré sur le vrai moteur (note de 0,3 s, réglage à 10 % puis 90 %) : écart nul sur ces neuf modèles, 12 à 76 % pour « Déclin » sur quatorze autres ; « Voix parlée » est sourde aussi dans une partie de ses réglages.
- Cause : `instruments/PlaitsPanel.kt:48-75` montre les sept réglages pour tous les modèles ; ceux-là font leur propre enveloppe et le moteur saute alors ces deux réglages (`engine/third_party/mutable/plaits/dsp/voice.cc:42-44`, `:61-65`, `:230`, et `engine2/chiptune_engine.cc:70`). Les boutons d'un clavier MIDI proposent aussi ces deux réglages (`midi/KnobPages.kt:110-113`). Un test ancien (`Tour10Place2Test.eachPlaitsSliderHasItsOwnLine`) veut les sept curseurs sur un de ces modèles : les laisser éteints, avec un mot, contente les deux.
- Acceptation : Avec un modèle qui n'écoute pas « Déclin » et « Couleur », je ne vois pas ces réglages (ou je lis qu'ils ne servent pas ici).
- Tests rouges : `Cherche18RythmePlaitsMuetsTest#thePluckedStringOffersNoSilentKnob`, `#theKickOffersNoSilentKnob`, `#theSixOperatorFmOffersNoSilentKnob`, `#noneOfTheNineModelsOffersASilentKnob` (témoin vert : `#control_theAnalogueModelOffersThemAll`)

### C18-rythme-345 (gêne) « Modul. » ne fait rien sur une piste jouée par un sample, un vrai instrument ou la 808
- Écran : Sons, Mode Pro, le clavier et ses curseurs « Bend » et « Modul. ».
- Gestes : Choisir un sample (ou « Basse 808 ») pour la piste → jouer une note → pousser « Modul. ». La molette d'un clavier MIDI est muette de la même façon (lu).
- Vu : Le curseur bouge, rien ne change. « Bend », juste à côté, marche.
- Cause : `engine/src/main/cpp/core/InstrumentTrack.h:200-203` (`setExpression`, `Mod`) ne parle qu'au synthé, à Plaits et aux couches, alors que `Bend` (`:194-199`) sert tous les moteurs ; `synth/PlayPanel.kt:42-117` montre « Modul. » sans connaître le moteur. Limite : tant que le sample ou l'instrument n'est pas chargé, c'est le synthé qui joue et « Modul. » agit ; une couche au synthé ou à Plaits la reçoit aussi, et le curseur doit alors rester (l'écran ne connaît pas les couches aujourd'hui). Le vrai instrument et l'instrument General MIDI : lus, pas joués.
- Acceptation : Quand je pousse « Modul. », j'entends un changement, ou le curseur n'est pas proposé pour ce son.
- Tests rouges : `Cherche18RythmeModulationMuetteTest#aTrackPlayedByASoundFileOffersNoSilentModulation`, `#aTrackPlayedByThe808OffersNoSilentModulation` (témoins verts : synthé, Plaits, sample sans son)

### C18-rythme-346 (détail) « Relâche » ne fait rien sur un pad « En boucle »
- Écran : Rythme, Pro, réglages du son d'un pad, « Enveloppe, volume, groupe d'étouffement ».
- Gestes : Allumer « En boucle » → tourner « Relâche ».
- Vu : Le curseur bouge, la boucle s'arrête toujours de la même façon.
- Cause : `rhythm/RhythmScreen.kt:1757` montre « Relâche » dans tous les cas ; `engine/src/main/cpp/core/Sampler.cpp:321-324` ne la lit que si le son ne boucle pas, et l'arrêt d'une boucle a son propre fondu, fixe et très court.
- Acceptation : Sur un pad en boucle, « Relâche » agit à l'arrêt de la boucle, ou n'est pas proposée.
- Test rouge : `Cherche18RythmeRelacheBoucleTest#aLoopingSoundOffersNoSilentRelease` (témoin vert : `#control_aSoundPlayedOnceHasBoth`)

### C18-rythme-347 (détail) 303 : une « Glisse » suivie d’un pas vide dure deux fois et demie trop longtemps dans le fichier MIDI
- Écran : Acid 303, puis « Créer le fichier MIDI des notes » (Mix)
- Gestes : Une note avec « Glisse » (« Slide » en Pro) au pas 1, le pas 2 vide ; créer le fichier MIDI et l’ouvrir dans un autre logiciel. Sans rien régler : la recette « Rétro techno » a deux glisses de ce genre (pas 9 et 15).
- Vu : Dans l’appli la note s’arrête à la moitié du pas. Dans le fichier elle déborde sur le silence (30 tics au lieu de 12). « Basse en fantôme », dans la grille de notes, la dessine aussi sur un pas entier.
- Cause : Le moteur ne tient la note que si le pas suivant a une note (`engine/src/main/cpp/core/AcidTrack.cpp:129-136`, `s.slide && next.gate`) ; `acidNotes` (`PM/MidiFile.kt:141`) et `ghostsOf` (`PM/Notes.kt:290`) ne regardent que la glisse. Même oubli dans l’aperçu de la ligne du temps (`acidPreview`, `PM/SongTimeline.kt:80`), non joué.
- Acceptation : Dans le fichier MIDI comme dans la grille de notes, une note de la 303 s’arrête là où je l’entends s’arrêter.
- Tests rouges : `Cherche18RythmeModelGlisseTest#aSlideIntoAnEmptyStepStopsInTheFileWhereItIsHeardToStop`, `#theGhostOfASlideIntoAnEmptyStepIsHalfAStep` (témoins verts : note sans glisse, glisse vers une note)

### C18-rythme-348 (grave) Changer les accords d’un morceau de rap laisse la 808 sur les anciens accords
- Écran : « Accords du morceau »
- Gestes : « Fais-moi un morceau », style Trap avec les sons proposés ; ouvrir « Accords du morceau », choisir une autre suite, « Appliquer à tout le morceau ». Pareil en drill, phonk, jersey club et reggaeton.
- Vu : Les accords et la mélodie changent, la 808 (la basse du morceau) rejoue les notes d’avant : dans les quatre mesures du test, elle ne joue jamais la note de l’accord affiché. Rien ne le dit : la feuille annonce que les pistes de « Fais-moi un morceau » suivent, et la 808 n’est pas dans la liste.
- Cause : Dans les styles à 808, la basse est écrite en coups accordés sur le pad 808 (`PM/StarterWizard.kt:752`, `StudioDrums.bassOn808`) ; `ChordTrack.withChordsOf` (`PM/ChordTrack.kt:151-170`) ne déplace que les accords, les pistes de notes et la 303, jamais `Scene.drums`. La liste « Pistes qui suivent les accords » (`app/src/main/java/com/pocketstudio/app/session/SongChords.kt:109-117`) n’a pas de ligne pour elle.
- Acceptation : Quand je change les accords d’un morceau de trap, la 808 suit comme le ferait une basse, ou la feuille me montre qu’elle ne suit pas et me laisse choisir.
- Test rouge : `Cherche18RythmeModelBasse808Test#theBassOnThe808PadFollowsTheNewChords` (témoin vert : en house, la piste « Basse » suit)

### C18-rythme-349 (gêne) Dans un morceau à 808, les accords affichés ne sont pas ceux du morceau
- Écran : « Accords du morceau »
- Gestes : « Fais-moi un morceau », style Trap ou Drill, sans toucher aux accords ; ouvrir « Accords du morceau » et lire les accords du Couplet.
- Vu : En drill, le Couplet affiche huit fois le premier accord alors que la suite en a quatre différents ; en trap, il affiche d’autres accords que ceux écrits. En choisir de nouveaux déplace alors les notes à partir d’un mauvais départ. La feuille les dit « trouvés dans tes notes ».
- Cause : `ChordTrack.guess` (`PM/ChordTrack.kt:82-95`) lit les accords dans les pistes d’instruments ; la fondamentale est jouée par la 808 sur son pad, qu’il ne lit pas. Avec le même style et une basse sur une piste, la lecture est juste.
- Acceptation : Dans un morceau de trap ou de drill que l’appli vient de me faire, « Accords du morceau » montre les accords qu’elle a écrits.
- Tests rouges : `Cherche18RythmeModelBasse808Test#theChordsOfAnAssistantTrapAreReadOnItsProgression`, `#theChordsOfAnAssistantDrillAreReadOnItsProgression` (témoins verts : les deux mêmes morceaux avec leur basse sur une piste)

### C18-rythme-350 (gêne) 303 : « Génère-moi un pattern » dans une partie change la hauteur de la ligne des autres parties
- Écran : Acid 303
- Gestes : Écrire une ligne dans la partie A (note de base Do), mettre le morceau en La mineur ; aller dans la partie B, vide, et toucher « Génère-moi un pattern » (« Écris-moi une ligne » en Mode simple) ; réécouter A.
- Vu : La ligne de A joue trois demi-tons plus bas, sans que je l’aie touchée.
- Cause : `WizardAcid.generateFor` (`PM/WizardAcid.kt:110`, `onKeyRoot`) change la note de base, commune à toutes les parties (`PM/Scenes.kt:294`), sans réécrire les autres lignes ; `setHarmony` (RVM:8069-8078) refuse pourtant ce déplacement dès qu’une ligne existe (décision HARMONIE-303 : une ligne écrite n’est jamais déplacée en douce). Appel : RVM:10388. Mesure mise de côté : deux causes, `onKeyRoot` ne réécrit que les pas verrouillés, et le passage final (`PM/WizardAcid.kt:120-128`) range dans la gamme tous les pas, même après la longueur de la ligne.
- Acceptation : Quand je génère une ligne dans une partie, les lignes des autres parties sonnent exactement comme avant. La mesure mise de côté en raccourcissant la même ligne revient aussi à sa hauteur.
- Test rouge : `Cherche18RythmeModelBasse808Test#generateInOnePartLeavesTheLineOfTheOthers` (témoin vert : morceau déjà sur la note de base) ; mesure cachée : `Cherche18RythmeAcideMesureCacheeTest#theBarPutAsideComesBackAtItsOwnPitch`, `#aNoteOutsideTheScaleInTheBarPutAsideIsLeftAlone` (témoin : `#control_inTheSameKeyItComesBackAsWritten`)

### C18-rythme-351 (détail) 303 : une mesure cachée en raccourcissant la ligne revient sur les anciens accords
- Écran : Acid 303, « Accords du morceau »
- Gestes : Une ligne de 303 de deux mesures ; la raccourcir à une mesure, dans une partie d’une mesure ; changer les accords ; la rallonger à deux mesures.
- Vu : La première mesure suit les nouveaux accords, la deuxième joue encore les anciens. Sur une piste de notes, la partie cachée suit.
- Cause : `reharmonizedAcid` (`PM/ChordTrack.kt:274`) laisse tels quels les pas au-delà de la longueur ; `reharmonized` (`PM/ChordTrack.kt:242`) déplace aussi les notes cachées, exprès.
- Acceptation : Quand je rallonge une ligne de 303, ce qui revient est dans les accords du moment.
- Test rouge : `Cherche18RythmeModelBasse808Test#aBarHiddenByShorteningThe303ComesBackOnTheNewChords` (témoin vert : la note cachée d’une mélodie)

### C18-rythme-352 (gêne) « Les mots de la musique » : les exemples à écouter jouent des notes fausses
- Écran : « Les mots de la musique, à écouter »
- Gestes : Plus › « Les mots de la musique, à écouter » (en Mode simple : Plus › « Aide ») ; ouvrir le mot « Refrain » (ou « Basse », « Drop », « Mixage ») et toucher ▶.
- Vu : La basse répète un Fa♯, étranger à La mineur, pendant toute la première mesure ; l’exemple qui doit montrer un refrain sonne faux. Dix mots partagent cette basse.
- Cause : `PM/learn/SoundGlossary.kt:245-246` donne à `octaveRoot` un La (33, 57) alors que `Harmony.degreeRoot` (`PM/Harmony.kt:79`) attend un Do et ajoute la tonique : elle est comptée deux fois.
- Acceptation : Chaque exemple des « mots de la musique » joue dans sa tonalité : la basse du « Refrain » commence sur La.
- Tests rouges : `Cherche18RythmeModelExemplesTest#theChorusExampleStartsOnTheKeysNote`, `#theExamplesOfTheGlossaryStayInTheirKey` (témoin vert : l’exemple « Gamme »)

### C18-rythme-353 (détail) La démo « Funk en Sol mineur » ne joue pas la suite d’accords prévue et finit sur un accord diminué
- Écran : Nouveau morceau, « Écouter une démo »
- Gestes : Écouter la démo « Funk en Sol mineur », ou l’ouvrir et regarder la piste « Synthé » (son « Orgue »).
- Vu : Les accords sont Si♭, Sol m, Ré m, La diminué au lieu de Mi♭, Do m, Sol m, Ré m : la boucle finit sur l’accord bancal que l’appli évite partout ailleurs.
- Cause : `PM/Demos.kt:37` : même erreur que le 352, `octaveRoot = 55` (un Sol) au lieu d’un Do.
- Acceptation : La démo en Sol mineur joue sa suite de quatre accords, sans accord diminué.
- Tests rouges : `Cherche18RythmeModelExemplesTest#theFunkDemoPlaysTheProgressionItAsksFor`, `#theFunkDemoHasNoDiminishedChord` (témoin vert : la démo « Chill »)

### C18-rythme-354 (gêne) Plaits : choisir un autre modèle garde le renfort caché du son d’avant (jusqu’à +26 dB)
- Écran : Synthé, moteur Plaits
- Gestes : Choisir le son prêt « Basse pincée », puis toucher le modèle « Analogique » et jouer une note.
- Vu : « Analogique » garde le renfort de 26 dB réglé pour la seule corde pincée : il part beaucoup trop fort et le limiteur du master l’écrase avec le reste (lu dans le moteur, non mesuré au son). Aucun bouton ne montre ce renfort ; il faut baisser « Volume » à la main.
- Cause : `setPlaitsModel` (RVM:3404) ne change que `model` ; `gain` reste celui de `SoundLibrary.PLAITS_GAIN_DB` (`PM/SoundLibrary.kt:57`), que le moteur applique (`engine/src/main/cpp/core/PlaitsSynth.cpp:134`).
- Acceptation : Le même modèle sonne aussi fort quel que soit le son choisi juste avant.
- Test rouge : `Cherche18RythmeGainPlaitsTest#aModelTappedAfterThePluckedBassDoesNotKeepItsCorrection` (témoin vert : après un son sans renfort)

### C18-rythme-355 (grave) Un son joué « au clavier » joue deux octaves trop bas, puis saute au ■
- Écran : Instruments (son au clavier)
- Gestes : Poser une basse de sa bibliothèque « au clavier » sur une piste vide ; écrire des notes très graves (autour de Do 1) ; ▶, puis ■, puis ▶.
- Vu : La basse joue deux octaves au-dessous de ce que garde le projet, presque inaudible ; au premier ■ (ou au ↶, à la réouverture, à l’export), elle remonte toute seule. Mesuré : note d’origine 33 dans le projet, 57 dans le moteur, puis 33 après ■ (plus la note d’origine est haute, plus le son est lu grave : `SampleInstrument.cpp:264`).
- Cause : Chaque retouche recale la note d’origine du son par octaves (`PM/Project.kt:217`, `PM/Tracks.kt:295-311`), mais `editTrackNotes` (`RhythmViewModel.kt:8235-8242`) n’envoie que les notes, jamais le son (`pushSampled`, 3013-3020) ; ■ passe par `syncEngine()` (10685) qui l’envoie.
- Acceptation : Le son qu’on entend en écrivant ses notes est celui qu’on retrouve après ■, à la réouverture et dans l’export : jamais un saut d’octave.
- Tests rouges : 
  - `Cherche18RythmeOctaveSampleTest#aLowNoteWrittenIsHeardInTheOctaveTheProjectKeeps`
  - `Cherche18RythmeOctaveSampleTest#stoppingDoesNotMoveTheOctaveHeard`

### C18-rythme-356 (gêne) Une 808 choisie dans une partie vide fait glisser les accords des autres parties
- Écran : Instruments (Sons de basse, 808)
- Gestes : Une piste a des accords dans la partie A ; montrer la partie B, vide ; y choisir une 808 de sa bibliothèque ; rejouer la partie A.
- Vu : « Glisse (808) » s’allume : les accords de A deviennent une seule note qui glisse. Avec A à l’écran, la même action la laisse éteinte.
- Cause : `RhythmViewModel.kt:3048-3050` ne regarde que les notes de la partie montrée, alors que le son et sa glisse valent pour toute la piste.
- Acceptation : Une 808 posée sur une piste qui a des accords, dans n’importe quelle partie, garde tous les sons des accords.
- Test rouge : `Cherche18RythmeOctaveSampleTest#an808ChosenInAnEmptyPartKeepsTheChordsOfTheOther`

### C18-rythme-357 (gêne) « Énergie 2 · + basse » n’amène aucune basse dans un morceau à 808
- Écran : Morceau (feuille d’une partie)
- Gestes : Créer un morceau trap (ou drill, phonk, jersey club, reggaeton) avec l’assistant ; toucher une partie, « Énergie », « 2 · + basse ».
- Vu : Le message dit « Fait », le bouton 2 s’allume, et aucune basse ne joue : la 808 est coupée avec la batterie. En house, la piste de basse revient bien.
- Cause : `PM/PartIntents.kt:442-449` coupe toute la batterie au niveau 2 ; `bassKeys()` (`PM/TrackRoles.kt:59`) ne connaît que la 303 et les pistes de basse, pas la 808 sur son pad.
- Acceptation : « 2 · + basse » fait entendre la basse du morceau, qu’elle soit sur une piste ou sur le pad de la 808.
- Test rouge : `Cherche18RythmeModelEnergie808Test#energyTwoBringsThe808BackIn808Songs`

### C18-rythme-358 (gêne) Passer du kit « Trap (808) » au kit « Drill (808) » change les notes de la 808 déjà écrite
- Écran : Rythme (Kit ▾)
- Gestes : Projet neuf (gamme « Off ») ; « Kit ▾ », « Trap (808) » ; écrire une ligne de 808 ; « Kit ▾ », « Drill (808) ».
- Vu : Toute la ligne de 808 monte de deux demi-tons (29 devient 31) sans un mot ; les mélodies des autres pistes n’ont pas bougé. Avec une gamme choisie, rien ne bouge.
- Cause : `PM/StudioDrums.kt:272` : sans gamme, l’accord de la 808 vient du style du kit, même quand des coups sont déjà écrits ; leurs hauteurs sont comptées depuis cet accord.
- Acceptation : Changer de kit 808 change le son, jamais les notes de la ligne déjà écrite.
- Test rouge : `Cherche18RythmeKit808Test#anotherKitLeavesTheNotesOfAWritten808Line`

### C18-rythme-359 (gêne) « Break après » coupe le kick mais laisse rouler le grondement
- Écran : Morceau (feuille d’une partie)
- Gestes : Créer un morceau techno avec l’assistant ; toucher le Drop ; « Break après ».
- Vu : Le Break ajouté n’a plus de kick, mais son grondement joue encore (16 coups). Le Break que l’assistant écrit lui-même n’en a pas.
- Cause : `PM/PartIntents.kt:22` : `KICK_LANES` ne compte que les pads 1 et 2 ; le grondement, la traîne du kick, est sur un autre pad (`PM/StarterWizard.kt:2036-2041`). `withoutKick` (109) sert aussi à « Ajouter une fin » (344).
- Acceptation : Un Break ajouté dans un morceau « Techno » est sans kick ni grondement, comme celui de l’assistant (en techno industrielle, l’assistant garde exprès le grondement dans le Break : à laisser).
- Test rouge : `Cherche18RythmeModelEnergie808Test#aBreakAddedInTechnoHasNoRumble`

### C18-rythme-360 (gêne) Le kit « Drum & bass » enlève la basse 808 du morceau sans le dire
- Écran : Rythme (Kit ▾)
- Gestes : Créer un morceau trap avec l’assistant ; « Kit ▾ », « Drum & bass ».
- Vu : La 808, seule basse du morceau, disparaît : sa ligne est jouée par un kick. Le message dit seulement « Fait : kit Drum & bass sur les 16 pads ». Le kit « Studio » garde la 808.
- Cause : `PM/StudioDrums.kt:315` retire la voix 808 ; la règle écrite dit l’inverse pour les kits intégrés (`RhythmViewModel.kt:7836`, `docs/DECISIONS.md:457`).
- Acceptation : Après « Drum & bass », la ligne de 808 joue encore sa basse, ou le message dit qu’elle a été remplacée.
- Test rouge : `Cherche18RythmeKit808Test#theDrumAndBassKitKeepsThe808BassOrSaysSo`

### C18-rythme-361 (détail) L’export MIDI annonce la 808 comme un synthé « Lead »
- Écran : Export (MIDI)
- Gestes : Une piste « 808 » avec quelques notes ; exporter en MIDI ; ouvrir le fichier dans un autre logiciel.
- Vu : La basse 808 s’ouvre sur un son aigu de synthé (programme 81, « Lead 2 »), pas sur une basse. Une basse de la banque garde bien son programme.
- Cause : `PM/MidiFile.kt:89` et `:96` : tout ce qui n’est pas un instrument de la banque reçoit 81.
- Acceptation : Une piste 808 exportée en MIDI s’ouvre ailleurs avec un son de basse.
- Test rouge : `Cherche18RythmeModelProgrammeMidiTest#the808IsAnnouncedAsABass`

### C18-rythme-362 (gêne) Le fichier MIDI écrit la ligne de 808 d’un pad sur une seule note
- Écran : Exporter (MIDI)
- Gestes : Un morceau trap de l’assistant (ou « Kit ▾ » › « Trap (808) » et une ligne de 808 à plusieurs notes), puis exporter le MIDI et l’ouvrir dans un autre logiciel.
- Vu : La ligne de basse est une suite de coups de batterie sur la même note : la mélodie de la 808 a disparu.
- Cause : `PM/MidiFile.kt:154-173` (`drumNotes`) écrit la note fixe du pad et ne lit ni `Hit.pitch` ni la voix du pad (`padVoices`), alors que le moteur joue la hauteur de chaque coup.
- Acceptation : Quand j’exporte en MIDI, la 808 garde les notes que j’entends dans l’appli.
- Test rouge : `Cherche18RythmeModelPads808Test#the808LineOfAPadKeepsItsNotesInTheMidiFile`

### C18-rythme-363 (gêne) L’outil « Hauteur » refuse la 808, qui a pourtant une note par coup
- Écran : Rythme (mode Complet), grille d’un pad
- Gestes : « Kit ▾ » › « Trap (808) », choisir le pad 808, toucher « Hauteur », puis un coup.
- Vu : Le texte dit « seulement pour un son importé, enregistré ou généré » et aucun curseur ne vient : impossible de changer ici la note d’un coup de basse, alors que les coups de l’assistant en ont une et que le moteur la joue.
- Cause : `RhythmScreen.kt:812` (`ownSound` ne regarde que `sample != null`), utilisé en :1299 et :1309 ; `setHitPitch` (`RhythmViewModel.kt:11080`) ferait déjà le travail. Le choix « sons importés seulement » (`docs/DECISIONS.md:123`) date d’avant la voix 808 ; `docs/DECISIONS.md:884` note encore la limite (« on ne peut pas écrire notes et glissés sur un pad ») pour expliquer le tuto, sans en faire un choix : au chef de trancher si l’outil s’ouvre ou si le texte change.
- Acceptation : Sur le pad 808, « Hauteur » me laisse régler la note de chaque coup.
- Test rouge : `Cherche18RythmeHauteur808Test#theNoteOfAn808HitCanBeSet`

### C18-rythme-364 (gêne) Choisir un pack comme kit remplace la basse 808 par un kick, sans le dire
- Écran : Rythme, « Kit ▾ »
- Gestes : Un morceau trap de l’assistant, puis « Kit ▾ » et un pack téléchargé qui contient des kicks.
- Vu : Le message dit « Fait : kit … sur les 16 pads » ; la ligne de basse est maintenant jouée par le kick suivant du pack (ou le même s’il n’en a qu’un) ; si la 808 était la seule basse, le morceau n’en a plus.
- Cause : `RhythmViewModel.kt:7892` (`putKit`) pose un son sur tous les pads que le pack remplit, le pad 808 compris (`PM/PackKits.kt:13`, deux premiers pads « kick ») ; un son posé passe avant la voix du pad. Jumeau de 360 (kits intégrés) et de C18-remix-154 (`drumsToKit`), autre fonction. Lu, non joué : le rumble du pad 4 est remplacé de même par une caisse claire du pack.
- Acceptation : Quand je choisis un pack, ma ligne de 808 reste une basse, ou l’appli me dit qu’elle est remplacée.
- Test rouge : `Cherche18RythmePack808Test#aPackKitKeepsThe808BassOrSaysSo`

### C18-rythme-365 (gêne) « Trap (808) » sur un morceau à rumble : le grondement devient un roulement de caisse claire
- Écran : Rythme, « Kit ▾ »
- Gestes : Un morceau techno avec le rumble sur son pad, puis « Kit ▾ » › « Trap (808) » ou « Drill (808) ».
- Vu : La voix du rumble s’en va mais ses doubles croches restent : c’est le son ordinaire de ce pad, une caisse claire, qui les joue.
- Cause : `PM/StudioDrums.kt:279` (`with808Kit`) remplace toutes les voix par la seule 808 et ne touche pas aux coups écrits pour le rumble. Que sa voix parte est voulu (KDoc, :265-269), mais `docs/DECISIONS.md:457` dit qu’un kit garde le rumble : la réparation choisit l’un des deux ; le défaut est le reste de coups.
- Acceptation : Quand je change de kit, les coups du grondement ne se mettent pas à jouer une caisse claire.
- Test rouge : `Cherche18RythmeModelPads808Test#the808KitDoesNotPlayTheRumblesHitsOnASnare`

### C18-rythme-366 (détail) « Ajouter une fin » après une partie de kick et 808 donne une fin muette
- Écran : Morceau, « Ajouter une fin »
- Gestes : Une dernière partie où ne jouent que le kick et la 808 d’un pad, puis « Ajouter une fin ».
- Vu : La « Fin » dure ses mesures dans le silence complet (sans piste de montée ; avec elle, on n’entend que son impact). La même partie avec une basse sur une piste garde sa basse.
- Cause : `PM/PartIntents.kt:109` (`withoutKick`) vide les deux pads de kick, 808 comprise ; `withEnding` (:337, choix en :359-360) ne garde les basses « quand rien d’autre ne joue » que pour les pistes.
- Acceptation : Une fin ajoutée après une partie de kick et de 808 fait encore entendre la 808 qui s’éteint.
- Test rouge : `Cherche18RythmeModelPads808Test#anEndingOfAKickAnd808PartIsNotSilent`

### C18-rythme-367 (grave) Un instrument gelé supprimé pendant le morceau continue de jouer
- Écran : Instruments, menu de la piste (et « Mes pistes »)
- Gestes : « Geler la piste » ; Morceau en « rester sur ma partie », ▶ ; menu de la même piste › « Supprimer ».
- Vu : L’appli dit « Piste … supprimée », sa piste ❄ a disparu elle aussi, mais on l’entend toujours, sans aucune tranche pour la couper, jusqu’au ■. L’export, lui, ne la contient plus.
- Cause : `RhythmViewModel.kt:1264-1276` (`removeTrack`) et `:1283-1293` (`removeFirstTrack`) : le projet retire aussi la piste audio gelée (`PM/Tracks.kt:148` et :170), mais `pushAudio()` n’est pas appelé, contrairement à `removeAudioTrack`.
- Acceptation : Quand je supprime une piste gelée pendant la lecture, je ne l’entends plus.
- Tests rouges : 
  - `Cherche18RythmeFantomeTest#aDeletedFrozenInstrumentIsNoLongerHeard`
  - `Cherche18RythmeFantomeTest#theFirstInstrumentDeletedWhileFrozenIsNoLongerHeard`

### C18-rythme-368 (grave) Allonger une partie pendant que le morceau joue : la voix posée plus loin reste à son ancienne place dans le son
- Écran : Rythme ou Instruments, longueur en mesures ; Morceau
- Gestes : Un morceau A puis B, une voix « Tout le morceau » posée au début de B, ▶ ; pendant A, passer la batterie (ou les notes) de 1 à 2 mesures, puis couper « ⟳ Partie », que l’appli a allumée toute seule à cette retouche (`loopOnEdit`), pour que le morceau continue.
- Vu : À l’écran la voix a suivi B, une mesure plus loin ; on l’entend une mesure trop tôt, sur A. ■ puis ▶ le répare.
- Cause : `RhythmViewModel.kt:10922` (`setDrumBars`) et `:8278` (`setNoteClipSteps`) n’envoient que le motif, alors que `followArrangement` a déplacé la voix et les courbes (courbes : lu, non joué) ; `setAcidBars` (:10376) est écrit de même (lu, non joué). Même oubli que 250, par d’autres fonctions : les réparer ensemble, au point commun (`ProjectSession.kt:156`).
- Acceptation : Quand j’allonge une partie pendant la lecture, la voix s’entend là où la frise la montre.
- Tests rouges : 
  - `Cherche18RythmeFantomeTest#aVoiceFollowsItsPartWhenTheDrumsBeforeItGrow`
  - `Cherche18RythmeFantomeTest#aVoiceFollowsItsPartWhenTheNotesBeforeItGrow`

### C18-rythme-369 (gêne) La première voix enregistrée sur une partie est rejouée sans « Voix claire », que la table montre
- Écran : Studio, piste audio, enregistrement au micro sur une partie (pas de morceau)
- Gestes : Projet neuf sans morceau ; piste audio sans prise ni effet ; enregistrer ; « Arrêter et garder » ; ▶.
- Vu : La table affiche les deux effets de « Voix claire » sur la piste, mais la voix est entendue sans eux, jusqu'au prochain réglage de la table ou jusqu'à ■ puis ▶. « ▶ le morceau » renvoie tout le projet : rien à signaler par là. Par lecture : avec « ⟳ Partie » allumée dans un morceau, le ▶ ordinaire passe par le même chemin que sans morceau.
- Cause : `RhythmViewModel.kt:2763-2791` (`placeTake`) : `withFirstTakeLevel` pose les effets de la piste, puis seul `pushAudio()` est appelé, jamais `pushMixer()`. La même prise posée dans une cellule du Live appelle les deux (`RhythmViewModel.kt:5807`).
- Acceptation : Dès le premier ▶ après une première prise de voix, la voix est entendue avec les effets que la table montre, morceau ou pas.
- Test rouge : `Cherche18RythmePremierePriseTest#theFirstTakeOfAPartIsHeardWithTheVoiceSoundTheMixerShows` (témoins verts : `#control_inASongTheFirstTakeHasItsVoiceSound`, `#control_stoppedAndPlayedAgainTheVoiceSoundIsThere`)

### C18-rythme-370 (gêne) Le tempo change pendant qu'une partie tourne : la voix est coupée avant sa fin, ou revient un tour trop tard
- Écran : Studio, partie seule en boucle avec une prise de voix (sans « suit le tempo »)
- Gestes : Une prise de voix sur une piste audio, pas de morceau ; ▶ ; changer le tempo pendant l'écoute.
- Vu : Quand le nouveau tempo change le nombre de tours que la voix demande : tempo monté, la voix repart avant d'être finie ; tempo baissé, elle laisse passer un tour muet de trop avant de revenir. ■ puis ▶ remet la bonne longueur. Par lecture : aussi dans un morceau avec « ⟳ Partie » allumée, pour une prise posée sur la partie.
- Cause : `RhythmViewModel.kt:11128-11138` (`pushTempo`) n'appelle `pushAudio()` que si un son « suit le tempo ». Or le nombre de pas avant le retour d'une prise ordinaire dépend du tempo (`engineLoopSteps`, `AudioTracks.kt`) et reste celui de l'ancien. Même ligne que C18-rythme-265 : à réparer ensemble.
- Acceptation : Quand je change le tempo pendant l'écoute, la voix va jusqu'à sa fin et revient au premier tour où elle tient, comme après ■ ▶.
- Tests rouges : 
  - `Cherche18RythmePremierePriseTest#aVoicePlayedAloneIsNotCutWhenTheTempoGoesUp`
  - `Cherche18RythmePremierePriseTest#aVoicePlayedAloneComesBackAtOnceWhenTheTempoGoesDown` (témoin vert : `#control_stoppedAndPlayedAgainTheVoiceHasItsLength`)

### C18-rythme-371 (gêne) « Écouter seul » pendant le morceau, puis l'éteindre : le morceau ne continue pas, une partie tourne sans fin
- Écran : Studio ou table, « Écouter seul » pendant l'écoute du morceau
- Gestes : Morceau de deux parties ou plus ; « ▶ le morceau » ; « Écouter seul » sur un son ; l'éteindre (ou quitter la page, qui l'éteint aussi).
- Vu : Le mix revient, mais la musique reste sur une seule partie, en boucle ; le morceau n'avance plus et les prises posées sur le morceau restent muettes. Il faut ■ puis ▶ (qui repart de la partie interrompue).
- Cause : `RhythmViewModel.kt:10720-10765` : `toggleAlone` arrête le morceau et relance une partie seule (`songIndex` à -1) ; `stopAlone` ne remet que la table. L'enchaînement des parties (`RhythmViewModel.kt:4474`) demande `songIndex >= 0`. Le texte de `stopAlone` promet que la musique qui jouait continue. `AloneListenVmTest#turningTheSoundAloneOffWhileTheMusicPlayedKeepsItPlaying` ne le voit pas : son morceau n'a qu'une partie.
- Acceptation : Quand j'éteins « Écouter seul », le morceau que j'écoutais continue, partie après partie.
- Tests rouges : 
  - `Cherche18RythmeMorceauSeulTest#theSongGoesOnAfterASoundWasHeardAlone`
  - `Cherche18RythmeMorceauSeulTest#theSongGoesOnAfterASoundOfAnotherPartWasHeardAlone` (témoin vert : `#control_theSongGoesOnByItself`)

### C18-rythme-372 (gêne) « ▶ le morceau » ne repart plus du début après une écoute lancée par l’appli elle-même
- Écran : Rythme, barre du morceau ; « Ton morceau est prêt ! »
- Gestes : (a) « Écouter » sur « Ton morceau est prêt ! », ■, « ▶ le morceau ». (b) Morceau A puis B, ouvrir B, « ▶ cette partie », couper « ⟳ » pendant que ça boucle, ■, « ▶ le morceau ».
- Vu : Le morceau démarre juste avant le Drop (a) ou à la partie B (b), et recommence ainsi à chaque ▶, alors que personne n’a choisi ce départ. (a) arrive aussi sans toucher « Écouter » : un morceau tout neuf se joue seul. Il ne revient au début qu’après une écoute jusqu’à la toute fin, « Depuis le début », un autre départ choisi ou une version restaurée.
- Cause : `playSongPart` (`RhythmViewModel.kt:4262-4267`) note toujours `playFromChosen = index`, le départ « choisi à la main », même appelé par l’appli : `listenFromDrop` (`:4238`) et `setLoopPart(false)` (`:3480`). `toggleWholeSong` (`:10574`) relit cette mémoire. Contraire au commentaire `:3524-3528`. Continuer depuis la partie quand on coupe « ⟳ » est voulu (DECISIONS) ; seule la mémoire laissée derrière est fausse. Voisin 63 : autre cause.
- Acceptation : Après une écoute lancée par l’appli ou une boucle coupée, ■ puis « ▶ le morceau » part de la mesure 1 ; une partie touchée à la main reste, elle, le départ.
- Tests rouges : 
  - `Cherche18RythmeDepartMorceauTest#afterTheFirstListenTheSongButtonStartsAtBarOne`
  - `Cherche18RythmeDepartMorceauTest#afterTheLoopTakenOffTheSongButtonStartsAtBarOne`
  - témoins verts : `Cherche18RythmeDepartMorceauTest#control_afterAPartLoopTheSongButtonStartsAtBarOne`, `#control_aPartChosenByHandIsKept`

### C18-rythme-373 (gêne) « ▶ Depuis ma prise » laisse la boucle « ⟳ » allumée : le morceau tourne sur place et son bouton ne l’arrête plus
- Écran : Rythme, « ▶ Depuis ma prise »
- Gestes : Toucher « ▶ cette partie » (qui allume « ⟳ »), ■, puis « ▶ Depuis ma prise » ; toucher ensuite « ▶ le morceau » pour arrêter.
- Vu : Le bouton du morceau montre ▶ alors que le morceau joue : c’est « cette partie » qui montre ■. Toucher « ▶ le morceau » le relance à la mesure 1 au lieu de l’arrêter, et, si la partie dure plus que son motif, le morceau la répète sans fin au lieu de passer à la suivante.
- Cause : `playFromTake` (`RhythmViewModel.kt:2217-2224`) appelle `playSongFrom` sans `loopPartOff()` (`:4247`), que les autres départs du morceau appellent. `toggleWholeSong` (`:10564`) lit encore la boucle, `loopNow` (`:4154`) aussi. Même oubli lu, pas joué, dans `listenPerformance` (`:6259-6263`, « Écouter » d’une prise du Live). Voisins 73 et 213 : autres causes.
- Acceptation : Après « ▶ Depuis ma prise », le morceau avance de partie en partie et un toucher sur son bouton l’arrête, que « ⟳ » ait été allumé avant ou non.
- Tests rouges : 
  - `Cherche18RythmeDepartMorceauTest#theSongButtonStopsTheSongStartedFromMyTake`
  - `Cherche18RythmeDepartMorceauTest#theSongStartedFromMyTakeGoesOnToTheNextPart`
  - témoins verts : `Cherche18RythmeDepartMorceauTest#control_withoutALoopBeforeItsButtonStopsIt`, `#control_withoutALoopBeforeTheSongGoesOn`

### C18-rythme-374 (gêne) « Normaliser » une prise douce la pousse bien au-dessus du maximum
- Écran : Rythme, piste audio, « Normaliser » (« Volume au max » en Mode simple)
- Gestes : Enregistrer une prise douce au micro, puis toucher « Normaliser ».
- Vu : La prise est jouée trop fort : jusqu’à +11 dB au-dessus du maximum dans le pire cas (fichier à 0,89 et volume de clip ×4, soit 3,56), mesuré avant le limiteur de sortie, qui doit alors l’écraser.
- Cause : La première prise reçoit un volume de clip de 1 à 4 (`RhythmViewModel.kt:2770-2772`). `normalizeAudio` (`:2896`) monte ensuite le fichier à 0,89, mais `putClip(… keep ?: clip)` (`:2871`) garde l’ancien volume : les deux gains se multiplient. Contraire à la KDoc (`:2895`, « Loudest point at -1 dBFS »). Voisins remix-110 et remix-129 : autres causes.
- Acceptation : Après « Normaliser », le point le plus fort d’une prise, volume du clip compris, ne dépasse pas le plafond des prises (+3 dB, 1,41), même si l’appli l’avait déjà remontée à l’enregistrement.
- Test rouge : `Cherche18RythmeVolumePriseTest#normaliseLeavesAQuietTakeUnderItsCeiling` (témoin vert `#control_aTakeAtItsPlainVolume`)

### C18-rythme-375 (détail) « Garder dans ma bibliothèque » oublie le volume de la prise
- Écran : Rythme, piste audio, « Garder dans ma bibliothèque »
- Gestes : Enregistrer une prise douce (l’appli la remonte), puis « Garder dans ma bibliothèque » et la rejouer depuis « Mes sons ».
- Vu : Le son gardé est plus faible que sur la piste, jusqu’à quatre fois (0,2 au plus fort, contre 0,8 entendu).
- Cause : `RhythmViewModel.kt:3149-3172` écrit le fichier brut : `clip.gain`, `fadeIn` et `fadeOut` ne sont pas lus, alors que la KDoc promet « its sound file as it plays » (volume joué par le test, fondus lus seulement).
- Acceptation : Un son gardé depuis une piste audio se rejoue au volume, et avec les fondus, entendus sur la piste.
- Test rouge : `Cherche18RythmeVolumePriseTest#aKeptTakeSoundsAsLoudAsOnItsTrack` (témoin vert `#control_aKeptTakeAtItsPlainVolume`)

### C18-rythme-376 (gêne) Le conseil du mixage prend « Kick 2 » pour la basse
- Écran : Mix, conseils
- Gestes : Kit ordinaire, des coups sur « Kick » et « Kick 2 », aucune basse dans le morceau ; dans le mixage, ouvrir les sons de la batterie et monter « Kick 2 » d’au moins 2 dB ; lire les conseils.
- Vu : « La basse et le kick se gênent. », avec le bouton « Baisser la basse un peu » : il n’y a pas de basse, et c’est la deuxième grosse caisse qui baisserait.
- Cause : `GuideTracks.kt:128-129` range le pad 2 (`BASS_808_LANE`) dans la famille basse sans regarder `padVoices` ; `MixTips.kt:38-57` s’y fie. Le jumeau `bassChannels()` (`TrackRoles.kt`) filtre bien sur `PadVoice.BASS_808`. Même racine, lu et pas joué : « Écouter seul » d’une carte de basse (`AloneListen.kt:87-92`).
- Acceptation : Sans basse ni 808 (ni voix 808, ni son de 808 posé), aucun conseil ne parle de la basse ; avec une 808 sur ce pad, le conseil reste.
- Test rouge : `Cherche18RythmeModelBasseKick2Test#aSecondKickIsNotCalledTheBass` (témoin vert `#control_an808OnThatPadIsTheBass`)

### C18-rythme-377 (gêne) Une piste gelée se coupe net à la fin du morceau
- Écran : Rythme, menu de la piste, « Geler la piste » ; export
- Gestes : Mode Pro, un morceau qui s’arrête à la fin (réglage de départ) sur une note à longue traîne ; « Geler la piste », puis exporter ou écouter jusqu’au bout.
- Vu : La dernière note s’arrête d’un coup : 50 à 300 ms après la fin, la piste vivante sonne encore (0,19 au plus fort), la piste gelée est à zéro. Geler devait ne rien changer au son. Export joué par le test ; écoute en direct lue seulement (même arrêt).
- Cause : Le gel rend bien une seconde de traîne, mais l’arrêt du transport coupe les clips audio en 5 ms (`AudioTracks.cpp`, `stop()` ; `declick_`, `AudioTracks.h:35`), à l’export aussi (`OfflineRenderer.cpp`, `renderEngine`, `SetTransport 0` à la dernière image du morceau). Un ■ touché à la main doit, lui, continuer de couper tout de suite.
- Acceptation : Un morceau avec une piste gelée finit comme avec la piste vivante : la dernière note s’éteint d’elle-même.
- Test rouge : `engine/host-tests/cherche18_rythme_main.cpp`, `aFrozenTrackRingsOnAfterTheSongLikeTheTrack` (témoin vert dans le même programme ; hors de `CMakeLists.txt` exprès, commande en tête de ce rapport)

### C18-rythme-378 (gêne) Une mesure rechantée après « Normaliser » revient bien plus basse que ses voisines
- Écran : Rythme, piste audio, « Normaliser » (« Volume au max » en Mode simple) puis « Refaire un passage »
- Gestes : Enregistrer une prise douce, toucher « Normaliser », puis refaire une seule mesure à la même distance du téléphone.
- Vu : La mesure rechantée est 11 dB sous les autres (0,25 contre 0,89 mesurés). Le volume du clip monte les deux ensemble : rien à l'écran ne rattrape l'écart.
- Cause : « Normaliser » amplifie le fichier et ne garde nulle part le gain appliqué (`audio/AudioEdits.kt:8-13`, `RhythmViewModel.kt:2896`) ; `placePunch` (`:2808-2816`) colle ensuite le micro brut dans ce fichier amplifié, et `AudioEdits.punch` (`:99-132`) ne fait que des fondus. Voisin 374 (volume du clip multiplié) : à réparer ensemble. Passer par le volume du clip règlerait l'écart, mais il plafonne à ×4 (une prise sous 0,22 n'atteint pas 0,89) et les tests attendent un nouveau fichier ; sinon, noter le gain appliqué et le donner aussi au passage refait
- Acceptation : Après « Normaliser », une mesure refaite à la même distance s'entend au niveau des mesures gardées.
- Test rouge : `Cherche18RythmeCoupeTest#aBarSungAgainAfterNormaliseIsAsLoudAsItsNeighbours` (témoin vert `#control_aBarSungAgainAlone`)

### C18-rythme-379 (gêne) « Garder la sélection » déplace une boucle qui suit le tempo
- Écran : Rythme, piste audio, « Garder la sélection »
- Gestes : Projet à 90 BPM ; une boucle de deux mesures faite à 120, « suit le tempo » ; ne garder que sa deuxième moitié.
- Vu : La mesure gardée ne joue plus à sa place : elle part au pas 12 au lieu du pas 16, une noire trop tôt.
- Cause : `trimAudio` (`RhythmViewModel.kt:2899-2905`) compte la coupe en secondes du fichier non étiré, et `afterCutStart` (`PM/AudioTracks.kt:183-194`) la convertit au tempo du projet sans regarder `fit`, contre sa KDoc (« what remains stays where it was heard »). N'étirer la coupe que si la boucle l'est vraiment (`follows` et `AutoTempo.canFit`, de ½ à ×2) : au-delà, elle joue à sa vitesse et le calcul actuel est juste. Voisin 22 (`fit` oublié ailleurs) ; signalé non joué par la zone remix, « Vu ailleurs »
- Acceptation : Après « Garder la sélection », ce qui reste d'une boucle qui suit le tempo joue exactement où on l'entendait, à tout tempo.
- Test rouge : `Cherche18RythmeCoupeTest#theHalfKeptOfALoopThatFollowsTheTempoStaysOnItsBar` (témoin vert `#control_atTheLoopsOwnTempo`)

### C18-rythme-380 (gêne) Essayer un résultat de recherche dans « Sons prêts à jouer » efface la recherche
- Écran : Instruments, « Sons prêts à jouer » (Clavier : joué ; Acid 303 › Son : lu, pas joué)
- Gestes : Une basse joue ; ← jusqu'aux familles, taper « future », toucher « Accords future bass » (famille Nappes).
- Vu : Le son est mis, mais le mot tapé et la liste disparaissent et le dossier « Nappes » s'ouvre : pour essayer « Pluck future », il faut remonter et retaper. Si le résultat est de la famille déjà jouée, la recherche reste.
- Cause : La clé d'état suit la famille du son joué (`sounds/SoundBrowser.kt:130-142`, `stateKey = "${ui.tag}:$start"`) : le choix de l'utilisateur la change, et `at` et `query` repartent de zéro (`library/SoundShelfBrowser.kt:346-347`). Cette remise à zéro n'est voulue que pour un son venu d'ailleurs (commentaire `SoundBrowser.kt:128-129`)
- Acceptation : Après avoir essayé un résultat, la recherche et ses autres résultats sont toujours là ; changer de piste ouvre toujours le dossier de son son.
- Test rouge : `Cherche18RythmeDossierDeSonsTest#aResultTriedLeavesTheSearchOpen` (témoin vert `#control_aResultOfTheFamilyAlreadyPlaying`)

### C18-rythme-381 (gêne) Acid 303 : tourner un potard change le dossier de sons, et le potard file sous le doigt
- Écran : Instruments, Acid 303 › Son
- Gestes : Choisir « Hurleur » (dossier « Sales »), puis tourner « Coupure ».
- Vu : Au premier mouvement, la liste passe de « Sales » à « Classiques », plus haute d'une ligne : le potard descend de 66 points pendant qu'on le tient (mesuré, 808 à 874, écran de 400 × 890). « Accordage » et « Volume » ne le font pas.
- Cause : `acidSoundBrowser` (`ui/AppRoot.kt:5359-5376`) ne donne plus de son joué dès qu'une valeur diffère ; `SoundBrowser.kt:133` retombe alors sur la première famille. Même défaut que SYNTH-6 / SONS-35, réparé pour le synthé seul : `steadyFamily` (`synth/SynthScreen.kt:733`, appelé en :722) manque dans `acid/AcidScreen.kt:456`.
- Acceptation : Quand je tourne un potard de l'acid, la liste des sons garde son dossier et le potard reste sous mon doigt.
- Tests rouges : `Cherche18RythmeDossierDeSonsTest#turningAnAcidKnobLeavesTheKnobsUnderTheFinger`, `#turningAnAcidKnobLeavesTheFolderOpen` (témoin vert `#control_aSoundOfTheFirstFolder`)

### C18-rythme-382 (gêne) « ▲ octave » puis « ▼ octave » rend les notes, mais le son reste une octave plus bas
- Écran : Piano roll d'une piste jouée par un son « au clavier »
- Gestes : Piste qui n'a de notes que dans une partie ; son dont la note d'origine est La 3 (57), notes autour de Do 4 (60) ; « ⬚ Sélectionner », « Tout », « ▲ octave », puis « ▼ octave » ; ■ puis ▶, réouverture ou export.
- Vu : Les notes sont celles du départ, mais le son est lu une octave plus bas et « Note d'origine » est passée à La 4 sans qu'on y touche. Dans l'autre sens (origine 64), une octave plus haut. « Annuler », lui, rend tout.
- Cause : À chaque retouche, le recalage (`PM/Tracks.kt:300-311`, appelé par `PM/Project.kt:217`) suit les notes au-delà d'une octave, mais ne revient pas quand elles reviennent (écart de 9, sous le seuil de 12). Le recalage est voulu (`docs/DECISIONS.md:163`), pas cet aller sans retour. Garder en mémoire la note d'origine d'avant le recalage, oubliée dès qu'on la règle à la main ; baisser le seuil casserait le réglage à l'oreille (`TracksTest.kt:162-164`). Même motif dans les couches (`PM/Tracks.kt:312-326`) : lu, pas joué. Voisin 355 (son pas envoyé au moteur) : autre cause.
- Acceptation : Des notes montées d'une octave puis redescendues sonnent exactement comme avant, et « Note d'origine » est revenue à sa valeur de départ.
- Tests rouges : `Cherche18RythmeModelOctaveAllerRetourTest#anOctaveUpThenDownSoundsAsBefore`, `#anOctaveDownThenUpSoundsAsBefore` (témoins verts `#control_aSemitoneUpThenDown`, `#control_theOriginalPitchIsKeptAtTheStart`)

### C18-rythme-383 (gêne) Un pack supprimé est encore proposé dans « Réglages du pad », et le toucher ne fait rien, sans un mot
- Écran : Rythme, fiche « Réglages du pad ».
- Gestes : un pack de sons sur le téléphone ; Rythme, toucher « Réglages du pad » : la tuile « son · pack » est là ; fermer. « Changer le son », « Supprimer » le pack, confirmer, fermer la bibliothèque. « Réglages du pad » de nouveau, toucher la tuile.
- Vu : la tuile du pack supprimé est toujours proposée ; touchée, la fiche se ferme, le pad garde son ancien son et rien n'est dit : « Ce son n'a pas pu être lu. » est bien écrit, mais l'écran Rythme ne l'affiche pas, et ouvrir la bibliothèque l'efface avant qu'on le lise. Cela dure jusqu'à ce qu'on quitte l'onglet ou qu'on ouvre « Kit ▾ ».
- Cause : `ui/AppRoot.kt:3422-3423` ne relit les packs du Rythme (`rhythmVm.refreshPacks()`) qu'à l'entrée dans l'onglet, et la bibliothèque est une fenêtre posée par-dessus ; `library/SoundLibraryViewModel.kt:455-463` (`deletePack`) ne met à jour que sa propre liste ; `rhythm/RhythmScreen.kt:275` (`sheetOf`) ne relit rien, alors que `RhythmViewModel.kt:7784` dit la liste relue « when « Kit ▾ » or a pad's sheet opens ». L'échec de lecture part dans `_packs.message` (`SoundLibraryViewModel.kt:569-571`), que l'écran Rythme n'affiche pas et que l'ouverture de la bibliothèque efface (`ui/AppRoot.kt:736`). Même message perdu que 167, autre geste.
- Acceptation : « Quand je supprime un pack, ses sons ne sont plus proposés dans « Réglages du pad ». Si un son proposé ne peut pas être lu, l'écran où je suis me le dit. »
- Test rouge : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmePackSupprimeTest.kt` : `aDeletedPackIsNoLongerOfferedForThePad`, `aSoundOfThePadsSheetThatCannotBeReadIsSaid` (son illisible d'un pack encore là) ; témoin vert `control_aPackKeptIsStillOffered`.

### C18-rythme-384 (gêne) 4/4 → 3/4 → 4/4 ajoute des coups quand le quatrième temps était muet
- Écran : Morceau, « Réglages du morceau » (hors Mode simple) ; le résultat se voit dans Rythme.
- Gestes : boucle d'une mesure, kick sur les temps 1 et 3, rien sur le temps 4 sur aucun pad. Morceau, « Réglages du morceau », « Temps par mesure : » 3/4, puis 4/4.
- Vu : un kick que je n'ai jamais posé apparaît sur le temps 4 (cases 0, 8, 12 au lieu de 0, 8). Avec une seule crash au début d'une boucle de 4 mesures, une deuxième arrive au début de la mesure 4. Chaque scène dont la partie cachée était muette est touchée, même celles qu'on ne voit pas.
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt:537-543` : le retour n'est reconnu que si un coup attend au-delà de la fin (`restoring`) ; si la partie cachée était muette partout, le retour passe pour une mesure plus longue et se remplit d'une copie du début. `docs/DECISIONS.md:169` promet l'inverse pour ce trajet : les coups « reviennent quand on repasse à l'ancienne mesure (avant : coupés puis remplacés par des copies) ». `docs/DECISIONS.md:189` (répétition voulue pour 4/4 → 5/4, à garder) ne prévoit pas ce cas.
- Acceptation : « Si j'essaie 3/4 puis que je reviens à 4/4, ma batterie est exactement comme avant, silences compris. »
- Test rouge : `project-model/src/test/kotlin/com/pocketstudio/model/Cherche18RythmeModelMesureMuetteTest.kt` : `aSilentFourthBeatComesBackSilent`, `oneCrashInFourBarsStaysAlone` ; témoin vert `control_aHitOnTheFourthBeatComesBack`.

### C18-rythme-385 (gêne) Essayer des tonalités puis revenir à la première laisse la 303 vide une octave plus haut
- Écran : Sons, carte « Gamme et accords » (« Tonique ») ; « Note de base » de la 303.
- Gestes : 303 sans note, une gamme choisie, tonique Do. Toucher Fa#, puis Do ; ou essayer les douze toniques l'une après l'autre, puis Do.
- Vu : la tonique est revenue à Do et la « Note de base » de la 303 affiche « Do » comme avant, mais c'est le Do une octave plus haut (36 → 48 dans le projet) : la ligne écrite ensuite joue une octave trop haut. Rien ne le dit, le nom affiché n'a pas d'octave.
- Cause : `rhythm/RhythmViewModel.kt:8069-8083` (`setHarmony`) prend la tonique la plus proche de la base actuelle, pas de celle de départ : les pas s'ajoutent (36 → 42 → 48 par Fa#, l'écart de 6 montant toujours ; 36, 37 … 47, 48 en essayant les douze à la suite). La règle « la plus proche de là où elle était » est voulue (SONS-21) ; la dérive n'est décrite nulle part.
- Acceptation : « Si j'essaie d'autres tonalités et que je reviens à la première, la base d'une 303 vide revient à la même note, à la même octave. »
- Test rouge : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmeAllerRetourTest.kt` : `aKeyTriedAndSetBackLeavesTheEmpty303InItsOctave`, `theKeysTriedInARowLeaveTheEmpty303InItsOctave` ; témoin vert `control_aNearKeyAndBack`.

### C18-rythme-386 (détail) Kit « Drum & bass » essayé puis « Studio » : le « Punch » reste sur le kick et la caisse claire
- Écran : Rythme, « Kit ▾ » ; Mix.
- Gestes : kit Studio, aucun effet sur le kick ni la caisse claire. « Kit ▾ », « Drum & bass », puis « Kit ▾ », « Studio ».
- Vu : l'appli dit « Fait : kit Studio sur les 16 pads », mais les tranches du kick et de la caisse claire gardent les effets posés par l'autre kit : le kit Studio ne sonne plus comme au début, et rien ne le dit.
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/StudioDrums.kt:308-320` (`withDnbKit`) pose le réglage « Punch » dans la console ; `rhythm/RhythmViewModel.kt:7834-7853` (branche « builtin » de `chooseKit`) remet la version, les sons et les voix, jamais la console. Poser « Punch » avec ce kit est voulu ; qu'il reste après n'est écrit nulle part.
- Acceptation : « Quand je quitte le kit « Drum & bass », les effets qu'il avait posés partent avec lui ; ceux que j'ai réglés moi-même restent. »
- Test rouge : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmeAllerRetourTest.kt` : `theStudioKitBackHasNoEffectOfTheKitTried` ; témoin vert `control_theClassicKitAndBack`. Pas de test pour « ceux que j'ai réglés moi-même restent » : le lot l'ajoute.

### C18-rythme-387 (détail) Choisir le kit « Drum & bass » efface la réverbe et l'écho réglés sur le kick et la caisse claire
- Écran : Mix (Mode Pro), « Effets du pad », réglages « Envoi réverbe » et « Envoi écho » ; Rythme, « Kit ▾ ».
- Gestes : Mode Pro, kit Studio, aucun effet sur la caisse claire ; dans « Effets du pad », son « Envoi réverbe » monté à 60 %. « Kit ▾ », « Drum & bass ».
- Vu : l'« Envoi réverbe » de la caisse claire est retombé à 0 : elle devient sèche, et l'appli dit seulement « Fait : kit Drum & bass sur les 16 pads ». « Classique » choisi à la place le garde.
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/StudioDrums.kt:308-320` (`withDnbKit`) regarde seulement si la tranche n'a pas d'effet, puis `withFx` (`project-model/src/main/kotlin/com/pocketstudio/model/FxPresets.kt:218-222`) remplace aussi les envois et les macros par ceux de « Punch », tous à zéro. La règle écrite est de ne toucher que les tranches sans rien à elles. Voisin : 386 (le « Punch » qui reste).
- Acceptation : « Quand je choisis le kit « Drum & bass », la réverbe, l'écho et les macros que j'avais réglés sur le kick et la caisse claire restent. »
- Test rouge : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmeAllerRetourTest.kt` : `theDrumAndBassKitKeepsTheReverbSetOnTheSnare` ; témoin vert `control_theClassicKitKeepsTheReverbSetOnTheSnare`. Il ne couvre que la réverbe de la caisse claire : le lot ajoute l'écho, le kick et les macros.

### C18-rythme-388 (gêne) La feuille d'un coup reste ouverte quand le morceau passe à la partie suivante, et règle le coup de l'autre partie
- Écran : Rythme, le morceau joue et les écrans le suivent (« Suivre » allumé et « ⟳ Partie » éteint, comme au départ).
- Gestes : parties A et B, un kick sur la première case dans les deux. Pendant A, appui long sur ce coup : la feuille « Coup 1 » s'ouvre. Le morceau passe à B. Toucher « Doux ».
- Vu : la feuille n'a pas bougé, mais c'est le coup de B qui devient doux ; celui de A garde sa force. Si B n'a pas de coup à cette case, la feuille disparaît, puis se rouvre toute seule quand A revient.
- Cause : `rhythm/RhythmScreen.kt:802` : `rollStep` ne retient que le numéro de la case, pas la partie ; `:1213-1216` montre et règle le coup de la partie affichée à l'instant. La partie change dessous (`RhythmViewModel.kt:4505`), et la garde « l'édition ne bouge plus sous le doigt » (`loopOnEdit`, `docs/DECISIONS.md:421`) ne s'allume qu'à la première modification, pas à l'ouverture de la feuille. Voisins : 68 (la page tourne dans la même partie, la feuille se ferme) et 172 (la feuille se rouvre seule quand la page revient, même `rollStep`) ; retenir la page ne suffit pas ici.
- Acceptation : « La feuille d'un coup règle toujours le coup sur lequel je l'ai ouverte, même si le morceau passe à une autre partie ; elle ne se rouvre jamais seule. »
- Test rouge : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmeFeuillePartieTest.kt` : `theSheetNeverSetsTheHitOfAnotherPart`, `theSheetDoesNotOpenAgainByItself` ; témoin vert `control_theSheetSetsItsHit`. Le test rejoue le changement de partie sur l'écran (pas le moteur).

### C18-rythme-389 (gêne) Une courbe « Par partie » dessinée pendant que le morceau joue finit dans la partie suivante
- Écran : Mix complet, « Courbes » (ou « Automatiser »), une courbe réglée sur « Par partie » ; le morceau joue et les écrans le suivent (« Pendant la lecture : suivre le morceau », « ⟳ Boucler » éteint).
- Gestes : deux parties A et B. Pendant A, commencer à dessiner la courbe au doigt ; le trait continue quand le morceau passe à B.
- Vu : la partie ne tourne pas en boucle, comme elle le fait dès qu'on pose un coup ou une note : au passage à B, le début du trait reste dans A et la suite s'écrit dans la courbe de B, par-dessus son dessin.
- Cause : `rhythm/RhythmViewModel.kt:6462` écrit chaque point dans la partie affichée à l'instant ; la garde `loopOnEdit` (`:3501-3510`) ne s'allume pas, car `patternShown` (`project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt:720-721`) compare coups, notes et 303, pas les courbes propres à la partie. Même fonction que 325 (la boucle d'un pad), à réparer avec lui ; attention à l'enregistrement des courbes en jouant, qui passe par la même écriture et ne doit pas mettre la partie en boucle.
- Acceptation : « Je dessine une courbe « Par partie » pendant que le morceau joue : la partie reste sous mon doigt, et tout mon trait va dans la partie où je l'ai commencé. »
- Test rouge : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmeCourbePartieTest.kt` : `aCurveBegunInAPartStaysInThatPart`, `aCurvePerPartDrawnLightsTheLoop` ; témoin vert `control_aHitBegunInAPartStaysInThatPart`.

### C18-rythme-390 (gêne) Choisir une ambiance efface la réverbe et l'écho réglés à la main, sans la question prévue
- Écran : « Effets » d'une piste ou d'un pad, « Ambiances toutes prêtes ».
- Gestes : piste sans effet, ses quatre réglages rapides d'origine ; monter « Envoi réverbe ». Toucher « Sous l'eau » (ou « Aucun effet »).
- Vu : l'envoi est remplacé aussitôt par celui de l'ambiance (0 pour « Aucun effet »), sans rien demander. Avec un effet posé ou un réglage rapide bougé, le même geste demande « Remplacer tes effets ? ».
- Cause : `mixer/QuickFx.kt:111-112` : `handSet` regarde les effets et les réglages rapides, pas les envois ; `applyFx` (`rhythm/RhythmViewModel.kt:9260`) les remplace pourtant avec le reste (`withFx`, `project-model/src/main/kotlin/com/pocketstudio/model/FxPresets.kt:218`). Trou dans la réparation de DIALOG-85 (« l'appli me prévient avant d'écraser ma chaîne »). Voisin : 387 (un kit). Attention : l'assistant et les outils de mixage posent aussi des envois, la question ne doit pas venir pour ceux-là.
- Acceptation : « Si j'ai réglé moi-même la réverbe ou l'écho d'une piste, l'appli me demande avant qu'une ambiance les remplace. »
- Test rouge : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmeAmbianceTest.kt` : `anAmbienceOverSendsSetByHandAsksFirst` ; témoin vert `control_anAmbienceOverQuickControlsSetByHandAsksFirst`.

### C18-rythme-391 (détail) Retoucher l'ambiance déjà allumée remet l'effet dans toutes les parties
- Écran : « Effets » d'une piste, « Ambiances toutes prêtes » et « Joue dans ».
- Gestes : morceau qui joue A puis B : poser « Grande cathédrale », la limiter à la partie B avec « Joue dans », puis toucher de nouveau « Grande cathédrale », toujours allumée.
- Vu : rien ne change dans les ambiances, mais l'effet joue de nouveau dans toutes les parties, sans un mot. « Annuler » le ramène.
- Cause : `mixer/QuickFx.kt:111-113, 163` : l'ambiance est reconnue sans regarder « Joue dans » (`matchingFx`, `project-model/src/main/kotlin/com/pocketstudio/model/FxPresets.kt:225-230` : voulu et testé, ne pas y toucher), donc rien n'est demandé, et `withFx` repose des effets neufs, sans choix de parties. Même endroit que 390.
- Acceptation : « Toucher l'ambiance déjà choisie ne change rien : l'effet reste dans les parties que j'ai cochées. »
- Test rouge : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmeAmbianceTest.kt` : `theAmbienceAlreadyLitTouchedAgainKeepsItsParts`.

### C18-rythme-392 (détail) Changer de son au synthé (« Au hasard » ou un son de la liste) remet son volume, alors que la 303 et Plaits gardent le leur
- Écran : Sons, Synthé, liste des sons, « Au hasard » ; aussi « Changer le son » d'une piste.
- Gestes : baisser le bouton « Volume » du son, puis toucher « Au hasard », ou un son de la liste. De même avec un son échantillonné au clavier : « Volume » à 40 %, puis un autre son (« Bibliothèque » ou « Un fichier »).
- Vu : le volume revient à 0,6, celui de tous les sons de la liste (0,2 devient 0,6 dans les tests) : le nouveau son arrive bien plus fort. Les mêmes gestes gardent le volume réglé pour la 303 et Plaits. Pour un son échantillonné, 40 % redevient 100 %.
- Cause : `rhythm/RhythmViewModel.kt:10334` (`randomSynth`) pose le son tiré tel quel ; `:10348` (Plaits) et `:10358` (303, « same tuning and volume ») reprennent le volume en place. Même oubli pour un son touché dans la liste : `ui/AppRoot.kt` (`trackSoundBrowser`, `:5258`) passe le son entier à `applySynthPreset`, alors que Plaits y reprend le volume en place. Même oubli encore à `rhythm/RhythmViewModel.kt:3054-3058` (`useAsTrackSound`), qui bâtit un `SampledPatch` neuf sans le `gain` en place. Ne pas toucher au gain de calage du son (`GAIN`). Garder le volume là où le son est choisi (tirage, liste), pas dans `applySynthPreset` (`:9773`) : un son gardé (`applySynthFavorite`, `:1720`) y passe aussi et revient avec son propre volume.
- Acceptation : « Quand je touche « Au hasard » ou un autre son, au synthé comme au clavier échantillonné, le son change mais garde le volume que j'ai réglé, comme sur la 303 et Plaits. »
- Test rouge : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmeAmbianceTest.kt` : `aRandomSynthSoundKeepsTheVolumeSet`, `aSynthSoundOfTheListKeepsTheVolumeSet` ; `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmeSonRemplaceTest.kt` : `anotherSoundOnTheKeyboardKeepsTheVolumeSet` ; témoins verts `control_aRandomPlaitsSoundKeepsTheVolumeSet`, `control_aPlaitsSoundOfTheListKeepsTheVolumeSet`.

### C18-rythme-393 (gêne) Un simple réglage d'écoute fait dire « Le morceau a changé depuis cet export » et retire « Partager »
- Écran : Mix et « Partager », après un export.
- Gestes : exporter le morceau, puis toucher « ⟳ Boucler » (la partie), « À la fin : recommencer » (Morceau), ou, au Live, « Lancer à » ou « Cases ».
- Vu : dans Mix, l'appli dit « Le morceau a changé depuis cet export : exporte à nouveau pour envoyer la nouvelle version. » et retire « Partager » sous l'export, alors que le fichier est toujours exactement le morceau ; dans la feuille « Partager », la ligne du fichier fait disparaît. Le fichier reste dans « Mes exports ».
- Cause : `rhythm/RhythmViewModel.kt:457-466` (`madeHash`) garde `loopPart`, `songLoops`, `liveQuantum`, `liveQuantumFine` et `liveRows`, qu'aucun export ne lit, contre sa propre règle (« never what no export plays »). Lu, non joué : choisir une autre partie pendant que le morceau joue allume ⟳ tout seul (`:3708-3711`), avec le même effet.
- Acceptation : « Après un export, changer la façon d'écouter ou l'affichage du Live ne périme pas mon fichier : je peux toujours le partager. »
- Tests rouges : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmeExportEcouteTest.kt` : `loopingThePartIsNoChangeOfTheSong`, `startingAgainAtTheEndIsNoChangeOfTheSong`, `theLiveLaunchGridIsNoChangeOfTheSong`, `theRowsOfLiveCellsAreNoChangeOfTheSong` ; témoin vert `control_aHitAddedChangesTheSong`.

### C18-rythme-394 (grave) Live : jouer dans une case puis attendre avant de la finir perd tout, et l'appli dit « Rien n'a été joué »
- Écran : Live, une case vide de notes, de 303 ou de batterie, en enregistrement.
- Gestes : jouer une ou deux mesures, laisser tourner la musique plus longtemps que la case n'en garde (plus de 8 mesures pour la 303, 16 pour les notes et la batterie), puis finir la case.
- Vu : « Rien n'a été joué : la case reste vide. » C'est faux, et tout ce qui a été joué est perdu. Avec une attente plus courte, les mesures vides de l'attente comptent quand même et le début manque, sans un mot.
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/LiveCells.kt:182-190` (`withRecordedCell`) compte les mesures gardées en arrière depuis le toucher de fin, silence compris ; `stopCellRecording` (`rhythm/RhythmViewModel.kt:5842-5870`) a déjà vidé ses notes et prend ce refus pour « rien joué ». Garder les dernières mesures est voulu quand on joue plus long que la boucle (`docs/DECISIONS.md:951, 988, 989` ; `LiveCellsTest.padsPlayedGoIntoTheDrumCell`, à garder vert) ; compter l'attente vide ne l'est pas. Même phrase à l'écran que C18-live-15 et C18-remix-105, autre cause ; même idée que C18-remix-74, autre code.
- Acceptation : « Dans une case du Live, si je m'arrête de jouer et que je finis plus tard, ce que j'ai joué est dans la case ; si j'ai joué plus long que ce qu'elle tient, elle garde les dernières mesures jouées. »
- Test rouge : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmeCaseAttenteTest.kt` : `aCellEndedLongAfterTheLastNoteKeepsItsNotes` ; témoin vert `control_aCellEndedAtOnceKeepsItsNotes`.

### C18-rythme-395 (gêne) Le départ envoyé par l'autre machine coupe l'enregistrement en cours, et la musique continue
- Écran : Enregistrement au clavier ou aux pads, « Suivre l'horloge MIDI » allumé (réglage de départ), une machine MIDI branchée.
- Gestes : ● Enregistrer dans l'appli ; la musique part. Appuyer sur Start sur la boîte à rythmes branchée, puis jouer.
- Vu : la musique repart du début, comme prévu, mais la prise s'est terminée à cet instant : la carte de fin de prise s'affiche (ou « Rien n'a été joué pendant la prise. ») sans dire pourquoi. Ce qui était déjà joué est gardé ; rien de ce qu'on joue ensuite n'est écrit.
- Cause : `rhythm/RhythmViewModel.kt:10612-10619` (`midiStart`) passe par un vrai arrêt (`toggleTransport`), qui finit la prise ; `startPlaying` relance la musique, pas l'enregistrement. `docs/DECISIONS.md:714` veut seulement que les deux machines se recalent.
- Acceptation : « Quand l'autre machine envoie Départ pendant que j'enregistre, la musique repart du début et l'enregistrement continue. »
- Test rouge : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmeCaseAttenteTest.kt` : `aStartFromTheOtherMachineKeepsTheTakeGoing` ; témoin vert `control_aTakeOnItsOwnWritesTheNote`.

### C18-rythme-396 (détail) Changer de kit ne refait pas le réglage du volume en direct
- Écran : Rythme, morceau fait par l'assistant, déjà écouté une fois.
- Gestes : choisir un autre kit, puis ▶.
- Vu : le morceau garde en direct le gain trouvé pour l'ancienne batterie : son volume n'est plus celui visé ni celui de l'export. Changer le son d'une piste, lui, refait bien la mesure. L'écart entendu n'a pas été mesuré.
- Cause : `rhythm/RhythmViewModel.kt:12244-12248` (`liveSoundKeyOf`) oublie la batterie (`kitVersion`, `padVoices`, son de chaque pad) ; `docs/DECISIONS.md:677, 681` veut une nouvelle estimation à chaque changement de son.
- Acceptation : « Quand je change les sons de la batterie, le morceau en direct se remet au volume visé, comme quand je change le son d'une piste. »
- Test rouge : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmeVolumeKitTest.kt` : `anotherKitIsMeasuredAgain` ; témoin vert `control_anotherSoundOfATrackIsMeasuredAgain`.

### C18-rythme-397 (gêne) Voix : arrêter la musique pendant le décompte n'arrête pas la prise, et le prochain ▶ enregistre le micro
- Écran : Barre du haut ou barre du pouce, prise au micro sur une piste audio, pendant le décompte.
- Gestes : ● de la piste, puis, pendant le décompte, toucher ■ (« cette partie » ou « le morceau »). Plus tard, ▶ pour écouter.
- Vu : la musique s'arrête, mais la carte reste sur « Décompte : 1… la prise commence sur le premier temps », avec ● allumé. Le ▶ suivant, touché seulement pour écouter, enregistre le micro. Une fois la prise partie, le même ■ l'arrête bien, et l'arrêt du casque ou de la notification l'arrête dans les deux cas.
- Cause : `rhythm/RhythmViewModel.kt:10543-10584` passent par `togglePlay`, et `toggleTransport` ne finit que les prises de notes ; le moteur garde armée une prise qui attend son premier temps (`engine/src/main/cpp/core/Engine.cpp:856`, `:896-903`) et la boucle de `recordAudio` attend sans fin. Bon chemin déjà écrit : `PlaybackService.stops` (`:10888-10897`). `docs/DECISIONS.md:1342` (« ■ pendant le décompte la laisse armée ») décrit ce que le faux moteur du banc doit copier, pas ce que l'utilisateur doit obtenir : la réparation va dans le modèle de vue, pas dans le moteur.
- Acceptation : « Quand je touche ■ pendant le décompte, la prise est abandonnée avec la musique, et le ▶ suivant ne fait que jouer. »
- Tests rouges : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmePriseDecompteTest.kt` : `aStopDuringTheCountInEndsTheTake`, `aStopDuringTheCountInNeverRecordsAtTheNextPlay` ; témoin vert `control_aStopOnceTheTakeRecordsEndsIt`.

### C18-rythme-398 (gêne) « ⟳ » resté allumé : pendant une prise, « ▶ le morceau » relance le morceau au lieu d'arrêter
- Écran : Barre du haut ou barre du pouce, prise au micro sur le morceau, ou prise de notes.
- Gestes : « ▶ cette partie » puis ■ (« ⟳ » reste allumé), lancer une prise (au micro sur le morceau, ou de notes : la partie ouverte joue seule), puis toucher « ▶ le morceau ».
- Vu : pendant la prise, « le morceau » montre ▶ alors que « cette partie » montre ■. Pour une prise de notes, le toucher finit la prise et lance le morceau. Pour une prise au micro, la prise est coupée, le morceau repart, puis s'arrête aussitôt. Sans « ⟳ », pendant une prise sur le morceau, le même bouton montre ■ et arrête simplement.
- Cause : `rhythm/RhythmViewModel.kt:10562-10584` (`toggleWholeSong`) ne regarde pas si une prise est en cours, alors que `togglePart` (`:10543-10553`) le fait et dit que les deux boutons arrêtent une prise ; la face du bouton (`ui/AppRoot.kt:5555`, lue par `ui/TopBar.kt` et `ui/ThumbBar.kt`) ne regarde que « ⟳ ». Voisin 373 : même fonction, autre cause. À réparer aussi pendant le décompte (397).
- Acceptation : « Pendant une prise, « ▶ cette partie » et « ▶ le morceau » montrent ■ et arrêtent, que « ⟳ » soit allumé ou non. »
- Tests rouges : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmePriseDecompteTest.kt` : `withTheLoopLitThePlaySongButtonStopsTheNotesTake`, `withTheLoopLitThePlaySongButtonStopsTheMicrophoneTake` ; témoin vert `control_withoutALoopThePlaySongButtonStopsTheTake`.

### C18-rythme-399 (gêne) Changer le son d'un charley du kit : le charley fermé ne coupe plus le charley ouvert
- Écran : Rythme, un kit fait de sons (téléchargé ou General MIDI), feuille du pad.
- Gestes : toucher le charley fermé, lui donner un autre son (bibliothèque, sons rapides, fichier, micro), puis jouer le charley ouvert et le fermé.
- Vu : le « groupe d'étouffement » du pad passe de 1 à « Aucun » sans un mot : le charley ouvert continue de sonner par-dessus le fermé.
- Cause : `rhythm/RhythmViewModel.kt:8780` (`sampleJob`) pose un `PadSample` neuf, dont `choke` vaut 0 (`project-model/src/main/kotlin/com/pocketstudio/model/Project.kt:548`), à la place de l'ancien ; les kits posent pourtant ce groupe exprès (`:8029-8030`, « The two hats cut each other, as on a drum machine » ; `:7759` ; `:7925`). Ne garder que le groupe : le découpage et la hauteur vont avec l'ancien son. Un son qui n'est pas un charley, posé là, coupera donc encore l'autre pad : à accepter ou à trancher.
- Acceptation : « Quand je change le son d'un charley du kit, le charley fermé coupe toujours le charley ouvert. »
- Test rouge : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmeSonRemplaceTest.kt` : `anotherClosedHatStillCutsTheOpenOne`.

### C18-rythme-400 (gêne) La partie choisie en jouant, ou la copie qu'on vient de faire, est oubliée si on touche ■ avant la mesure suivante
- Écran : Les parties (A, B, C…), pendant la lecture.
- Gestes : la partie A joue ; toucher B, « Dupliquer » ou « Nouvelle partie vide », puis ■ avant la barre de mesure.
- Vu : l'écran reste sur A, sans un mot. Après « Dupliquer », la copie existe mais c'est l'original qui est montré : les retouches suivantes abîment l'original. Musique arrêtée, les mêmes gestes montrent la partie tout de suite.
- Cause : le choix ne vit que dans `_sessionUi.pending` (`rhythm/RhythmViewModel.kt`, `selectScene`, vers `:3714`) ; l'arrêt (`toggleTransport`, vers `:10680`) l'efface, et `catchUpMissedSwap` (`:4342`) ne le suit que si le moteur a déjà changé de partie. Lu, non joué : une prise au micro lancée avant la barre arrête d'abord la musique (`:2551`), donc s'enregistre sur A. Même cause que C18-rythme-41 et C18-remix-111 (« Refaire mes. »), autre geste. Ne suivre à l'arrêt que la partie choisie à la main, jamais la partie suivante du morceau, que `pending` porte aussi.
- Acceptation : « Quand je choisis ou copie une partie pendant la lecture puis que j'arrête avant la mesure suivante, la partie choisie est à l'écran. »
- Tests rouges : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmePartieAttendueTest.kt` : `aCopyMadeWhilePlayingIsShownAfterAStopBeforeTheBarLine`, `thePartChosenWhilePlayingIsShownAfterAStopBeforeTheBarLine` ; témoins verts `control_aCopyMadeWhilePlayingIsShownAtTheBarLine`, `control_aCopyMadeWithTheMusicStoppedIsShown`.

### C18-rythme-401 (gêne) Sans morceau, une prise lancée pendant « ▶ le morceau » est coupée à la fin du passage
- Écran : Projet sans morceau monté, « À la fin : s'arrêter » (réglage d'origine) ; Rythme, Synthé ou pads.
- Gestes : « ▶ le morceau », puis ● pendant que ça joue.
- Vu : à la fin de la partie, la musique et la prise s'arrêtent toutes seules, sans un mot. La même prise lancée sur « ▶ cette partie » continue en boucle jusqu'à « Arrêter ».
- Cause : `rhythm/RhythmViewModel.kt:10580` arme l'arrêt après un seul passage (`endAloneAfterOnePass`, `:10589`) ; `toggleRecord` (`:9443-9482`) ne le retire jamais, et `songEnded` finit la prise. Le retirer aussi dans le moteur (l'arrêt y est armé par `armSongEnd`), pas seulement la veille de l'appli. Même fin armée que C18-rythme-319. Annuler par `armSceneSwap(-1)`, pas par `leaveSong()`, et garder le passage unique hors prise (T12-71).
- Acceptation : « Quand je lance une prise pendant « ▶ le morceau » sans morceau monté, elle continue jusqu'à ce que je l'arrête. »
- Test rouge : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmePartieAttendueTest.kt` : `aTakeStartedDuringTheOnePassGoesOnUntilItsStop` ; témoin vert `control_aTakeOverThePartPlayingGoesOnUntilItsStop`.

### C18-rythme-402 (détail) « Dupliquer » en jouant puis ↶ : l'appli passe quand même à la partie, redevenue vide, et la musique se tait
- Écran : Les parties, pendant la lecture, avec une partie vide au milieu (A, B vide, C).
- Gestes : A joue ; « Dupliquer » (la copie va dans B), puis ↶ avant la barre de mesure.
- Vu : à la barre, l'écran passe à B, vide, et la musique se tait. Sans partie vide au milieu, ↶ annule bien aussi le passage.
- Cause : `rhythm/RhythmViewModel.kt:11334-11335` (`followPlaybackAfterHistory`) veut écarter la copie annulée (« dropped, not played empty »), mais regarde seulement si la partie existe encore ; or `firstEmptyScene` (`project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt:433`) remplit d'abord un trou, qui existe toujours après ↶. Ne pas écarter une partie vide choisie exprès (« Nouvelle partie », puis ↶ d'une retouche plus ancienne).
- Acceptation : « Quand j'annule une copie de partie avant qu'elle joue, la partie en cours continue. »
- Test rouge : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmePartieAttendueTest.kt` : `aCopyInAnEmptyPartUndoneNoLongerWaits` ; témoin vert `control_aCopyAtTheEndUndoneNoLongerWaits`.

### C18-rythme-403 (grave) Vider ou changer la copie d'une basse vide ou change aussi le Sub et la « Basse 2 » de l'original
- Écran : Sons (ou Clavier en Mode simple), menu de la puce de piste ; Notes.
- Gestes : un morceau de l'assistant avec « Basse », « Sub » et « Basse 2 » (Jump up) et une piste de libre ; « Dupliquer » « Basse » (la copie s'appelle « Basse 3 »), puis « Vider dans la partie … » sur la copie, ou y écrire une autre ligne. Avec un style sans « Basse 2 », même chose dès que la copie est renommée.
- Vu : « Basse » garde sa ligne, mais son « Sub » et sa « Basse 2 » se vident, ou prennent les notes de la copie, sans un mot. Le grave de cette partie est parti alors qu'on n'a touché que la copie, et le Sub ne suit plus l'original.
- Cause : `LinkedNotes.followers` (`project-model/src/main/kotlin/com/pocketstudio/model/LinkedNotes.kt:15-31`) laisse mener toute piste dont les notes sont celles que les doublures jouent ; une copie fraîche (`project-model/src/main/kotlin/com/pocketstudio/model/Tracks.kt:213-226`) les a. Chaque retouche passe par là (`rhythm/RhythmViewModel.kt:8235-8242`, `:8248`, `:8283`). `docs/DECISIONS.md:708` : ces pistes « suivent les notes de la Basse ». Même fonction que 285, sens inverse : il faut savoir qui suit, et aussi qui mène.
- Acceptation : quand je vide ou change la copie d'une basse, le Sub et la « Basse 2 » de l'original ne bougent pas ; ils suivent toujours l'original, tant qu'ils le doublent.
- Test rouge : `project-model/src/test/kotlin/com/pocketstudio/model/Cherche18RythmeModelCopieBasseTest.kt` : `aCopyOfTheBassEmptiedLeavesTheSubAlone` (le vrai morceau Jump up, une autre piste ôtée s'il n'y a pas de place) ; témoin vert `control_theBassEmptiedEmptiesItsSub`.

### C18-rythme-404 (gêne) « + Nouvelle partie (copie de A) » pendant que le morceau joue, écrans restés sur ma partie : il faut deux ↶, et le premier semble ne rien faire
- Écran : Structure, le morceau joue ; Mode Pro pour le premier chemin, Simple ou Pro pour le second.
- Gestes : « Réglages du morceau », « Pendant la lecture : » « rester sur ma partie », ▶ le morceau, « + Nouvelle partie (copie de A) », puis ↶. Ou : en jouant, « + Nouvelle partie vide » (les écrans restent alors dessus tout seuls), y poser un coup, « + Nouvelle partie (copie de …) », ↶.
- Vu : le premier ↶ remet seulement l'ancienne partie à l'écran ; la copie reste dans le morceau. Il en faut un deuxième. À l'arrêt, ou avec « suivre le morceau », un seul suffit.
- Cause : `rhythm/RhythmViewModel.kt:3909-3929` (`newSongPart`) : pour une copie en jouant, une première étape (`made`) revient sur l'ancienne partie, puis `selectScene` (`:3700-3703`) en ajoute une seconde pour montrer la copie. La KDoc promet « One undo step » ; `duplicateScene` (`:3833-3837`) traite déjà ce cas en une étape.
- Acceptation : quand j'ajoute une copie pendant que le morceau joue, un seul ↶ l'enlève, que les écrans suivent le morceau ou non.
- Test rouge : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmeCopieSansSuivreTest.kt` : `aCopyWithTheScreensOnTheirPartIsUndoneAtOnce`, `aCopyAfterAnEmptyPartIsUndoneAtOnce` ; témoins verts `control_aCopyMadeStoppedIsUndoneAtOnce`, `control_aCopyWithTheScreensFollowingIsUndoneAtOnce`.

### C18-rythme-405 (détail) Une partie « ensuite » retirée par un second toucher reste le départ de « ▶ le morceau »
- Écran : Structure, le morceau joue.
- Gestes : morceau A B C, qui joue depuis A ; ▶ sur C (« ensuite »), ▶ sur C encore (« ensuite » s'en va), ■, « ▶ le morceau ».
- Vu : le morceau part de C, la partie qu'on vient de retirer, et pas du début.
- Cause : `rhythm/RhythmViewModel.kt:4262-4276` (`playSongPart`) : le départ est noté (`playFromChosen`) avant de savoir que le toucher annule, et n'est jamais rendu ; `toggleWholeSong` (`:10574`) le lit. La KDoc dit qu'un second toucher « goes back to the usual order ». Voisin 372. Remettre le départ d'avant le premier toucher.
- Acceptation : quand je retire une partie « ensuite » en la touchant encore, « ▶ le morceau » part comme si je ne l'avais jamais choisie.
- Test rouge : `app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmeCopieSansSuivreTest.kt` : `aPartTakenBackIsNoLongerTheStart` ; témoin vert `control_aPartStillWaitingIsTheStart`.

### C18-rythme-406 (gêne) un fichier de plus de deux minutes posé sur un pad, au Live ou au clavier est coupé sans un mot
- Écran : Rythme, « Importer » sur un pad ; Live, un son sur un pad ; un instrument, « Sample ».
- Gestes : choisir un fichier de deux minutes et dix secondes.
- Vu : le son arrive, la fin manque, rien ne le dit. Le même geste sur une piste audio dit « Ce fichier dure plus de 5 minutes : seul le début est gardé. »
- Cause : `A/audio/AudioDecoder.kt:26-38` : `decode` coupe toujours à `MAX_SECONDS` (120) et ne rend pas qu'il a coupé ; `importSample` (RVM:8437-8450), `importLive` (RVM:1096-1108) et `importTrackSound` (RVM:3185-3198) n'ont donc rien à dire, alors que `importAudio` (RVM:2293-2315) compare la durée. La coupe est un choix (`docs/DECISIONS.md:102`), pas le silence, dont elle ne parle pas ; `docs/REVIEW.md:374` (« un message le dit ») semble viser les pistes audio. Même coupe muette dans l'import de plusieurs fichiers sur les pads (RVM:8557) et dans l'audio en notes (RVM:8157-8163), non joués.
- Acceptation : quand mon fichier est trop long pour l'endroit choisi, l'appli me dit que seul le début est gardé, sur un pad, au Live et au clavier comme sur une piste audio.
- Tests rouges : `Cherche18RythmeTropLongTest#aLongFileOnAPadIsSaidCut`, `#aLongFileOnALivePadIsSaidCut`, `#aLongFileOnTheKeyboardIsSaidCut` (témoins verts : `#control_aShortFileOnAPadSaysNothing`, `#control_aLongFileOnAnAudioTrackIsSaidCut`)

### C18-rythme-407 (gêne) Acid 303 : toucher un son gardé écrase mes réglages non gardés sans demander
- Écran : Acid 303, la liste des sons, « Favoris ».
- Gestes : garder un son, tourner trois boutons, toucher le son gardé dans les favoris.
- Vu : mes trois réglages sont remplacés tout de suite. Le synthé et le Plaits demandent d'abord « Tes réglages de ce son ne sont pas gardés. Les remplacer par … ? ». ↶ les ramène, comme sur les autres pistes, qui demandent quand même.
- Cause : `A/ui/AppRoot.kt` (`acidSoundBrowser`, `pickFavorite`, vers 5367) appelle `applyAcidSound` (RVM:10350-10353), qui remplace sans regarder ; `applySynthFavorite` (RVM:1720-1729) et `applyPlaitsFavorite` (RVM:1734) passent par `tunedUnkept` et `_keptAsk`. `setAcidSound` (RVM:10408) ne note pas qu'un réglage est fait à la main, et `confirmKeptAsk` (RVM:1609-1614) ne connaît que « synth » et « plaits ». Reste de DIALOG-83, fait par COQUILLE-6 pour ces deux-là seulement.
- Acceptation : quand je touche un son 303 gardé, mes réglages non gardés ne sont pas écrasés sans me demander, comme sur les autres pistes.
- Test rouge : `Cherche18RythmeAcidGardeTest#aKept303SoundAsksBeforeItReplacesMySettings` (il appelle le bouton de la liste ; témoin vert : `#control_nothingTurnedNoQuestion`)

### C18-rythme-408 (détail) kit « Trap (808) » : la piste « Basse 808 » qui joue aussi n'est plus signalée quand c'est la première piste
- Écran : Rythme, « Kit ▾ ».
- Gestes : supprimer la première piste, « Ajouter une piste » « 808 » (elle prend la première place), puis « Kit ▾ » « Trap (808) ». Ou donner le 808 à la première piste, puis le même kit.
- Vu : « Fait : kit Trap (808) sur les 16 pads », et deux 808 dans le morceau. Sur toute autre piste, la ligne ajoute « Ta piste Basse 808 joue aussi : coupe-la si tu n'en veux qu'une. »
- Cause : RVM:7882 (`chooseKit`) cherche dans `project.tracks`, qui ne contient que les pistes ajoutées ; le moteur de la première est dans `project.synthEngine` (`instrumentTracks` les a toutes).
- Acceptation : quand je prends un kit 808, l'appli me dit qu'une piste Basse 808 joue déjà, quelle que soit sa place.
- Tests rouges : `Cherche18RythmeDeux808Test#an808TrackInTheFirstPlaceIsTold`, `#theFirstTrackTurned808IsTold` (témoin vert : `#control_anAdded808TrackIsTold`)

### C18-rythme-409 (gêne) un coup enlevé puis remis dans une partie s'ajoute au milieu de son « Fill »
- Écran : Rythme, une partie qui a « Fill à la fin » dans le morceau.
- Gestes : caisse claire au pas 13 (le 4e temps) de la dernière mesure de la boucle, « Fill à la fin » (le fill l'enlève pour ses toms) ; au Rythme, toucher ce coup pour l'enlever, le toucher encore pour le remettre.
- Vu : la partie est exactement comme avant, mais le fill a maintenant une caisse claire au milieu de ses toms, dans le morceau et dans l'export.
- Cause : `PM/Scenes.kt` (`withEditsInBarCopies`, vers 240-246) : un pas change dans la copie quand elle est d'accord avec ce que la partie avait juste avant. Coup enlevé : « rien » des deux côtés ; coup remis : pris pour un coup neuf, écrit dans le fill. L'écart voulu par le fill n'est retenu nulle part, contre le but écrit dans le commentaire de la fonction (« its crash and its fill stay theirs ») et dans `docs/DECISIONS.md:813` (« le crash et le fill restent ») ; la règle case par case, elle, y est un choix écrit : la réparation la précise, avec une ligne datée.
- Acceptation : quand j'enlève un coup puis le remets, le fill de la partie reste comme il était ; un coup vraiment neuf arrive toujours dans les mesures que le fill n'a pas changées.
- Test rouge : `Cherche18RythmeModelFillCopiesTest#aHitRemovedThenPutBackLeavesTheFillAsItWas` (témoin vert : `#control_aHitTheFillSharesFollowsThePart`)

### C18-rythme-410 (gêne) une brique de fill passée en « Celle-ci seulement » change encore l'autre brique
- Écran : Structure, feuille d'une partie ; puis Rythme.
- Gestes : « Fill à la fin », dupliquer la brique du fill, sur la copie « Celle-ci seulement », puis au Rythme poser un charley au pas 1 de la mesure que joue le fill (la dernière de la boucle). Ou le poser dans la partie d'origine.
- Vu : l'appli a dit « à modifier seule », mais l'autre brique de fill reçoit aussi le charley, dans le morceau et dans l'export. Dans l'autre sens, ce qu'on pose dans la partie d'origine arrive encore dans la brique rendue seule.
- Cause : `PM/PartIntents.kt:195-200` (`variationOfPart`) donne une partie neuve à la brique mais garde `play[DRUMS]` vers la même partie « Fill » que l'autre ; `PM/Scenes.kt` (`withEditsInBarCopies`, vers 226-231) écrit dans cette partie sans regarder si une brique d'une autre partie la joue aussi.
- Acceptation : quand je rends une brique de fill indépendante, ce que je change à sa batterie ne s'entend que dans elle, et ce que je change à l'autre partie ne s'entend plus dans elle.
- Test rouge : `Cherche18RythmeModelFillCopiesTest#aFillBrickMadeItsOwnChangesAlone`, `#theFirstPartNoLongerWritesInTheBrickMadeItsOwn` (témoin vert : `#control_aPlainPartMadeItsOwnChangesAlone`)

### C18-rythme-411 (grave) Revenir aux premiers accords du morceau laisse des mesures une octave trop bas (ou trop haut, selon l'ordre), et ça s'ajoute à chaque tour
- Écran : « Accords du morceau »
- Gestes : Une piste suit les accords (celles de l'assistant le font d'office). Appliquer « Pop », puis « Jazz », puis « Sad », puis « Pop » de nouveau, un « Appliquer » à chaque fois. Ou, sur une mesure : I, V, ii, I.
- Vu : La feuille montre les mêmes accords qu'au début, mais pas les mêmes notes : la quatrième mesure de la basse est une octave plus bas (41 devient 29), pareil pour les autres pistes qui suivent sur un morceau de l'assistant. Dans l'autre ordre (« Pop », « Sad », « Jazz », « Pop »), elle monte à 53. Quatre tours I, V, ii, I : le Do passe de 60 à 12. Rien ne prévient ; seul ↶ ramène les notes. Un simple aller et retour (« Pop », « Sad », « Pop ») est juste.
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/ChordTrack.kt:138-141` : `stepsBetween` prend à chaque fois le plus court chemin depuis les derniers accords écrits ; la somme des plus courts chemins d'un tour peut faire sept degrés, donc une octave, et rien ne garde la hauteur de départ.
- Acceptation : Quand je remets les accords du début, mes pistes rejouent exactement leurs notes du début, à la même hauteur.
- Tests rouges : `Cherche18RythmeModelAccordsOctaveTest#theFirstChordsAgainGiveTheFirstNotesAgain`, `#theOtherWayRoundDoesNotClimb`, `#goingRoundTheChordsDoesNotSinkTheBass`, `#theAssistantsSongComesBackToo` (témoin vert : `#control_thereAndBackIsRight`)

### C18-rythme-412 (gêne) De nouveaux accords décrochent le Sub de sa basse : il descend trop bas, puis ne la suit plus
- Écran : « Accords du morceau », puis les notes de la basse
- Gestes : Faire un morceau « grime » (ou « drum & bass ») avec l'assistant, sons par défaut. « Accords du morceau » : appliquer « Epic » (ou « Sad »). Puis changer les notes de la basse.
- Vu : Le Sub passe sous le Do1 que l'assistant s'interdit : note 19 en grime, 22 en drum & bass, là où il aurait dû rester à 31 et 34. En grime, sur d'autres notes, il joue à la même hauteur que la basse. Ensuite il n'est plus relié à elle : la basse vidée, le Sub joue seul, alors que personne n'a touché au Sub.
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/ChordTrack.kt:160-167` déplace chaque piste seule. Le Sub n'est pas toujours « la basse moins douze » : `StarterWizard.subPitch` le remonte d'une octave près du bas. `LinkedNotes.followers` exige l'égalité dans toutes les parties : une seule fausse, et le lien se rompt pour tout le morceau.
- Acceptation : Quand je change les accords, le Sub reste une octave sous sa basse (à sa hauteur quand elle est déjà tout en bas), jamais sous Do1, et il la suit encore quand je la retouche.
- Tests rouges : `Cherche18RythmeModelAccordsOctaveTest#theSubStaysUnderTheBassInGrime`, `#theSubStaysUnderTheBassInDrumAndBass`, `#theSubNeverPlaysTheBasssOwnPitchHigherUp`, `#theSubFallsSilentWithItsBassAfterNewChords` (témoins verts : `#control_theSubStaysUnderTheBassInDubstep`, `#control_beforeNewChordsTheSubFallsSilentWithItsBass`)

### C18-rythme-413 (gêne) Reprendre une version du morceau ramène les notes de la première piste supprimée, et les donne à la piste qui a pris sa place
- Écran : « Versions du morceau »
- Gestes : Un morceau a une version gardée (avant une prise Live, par exemple). Supprimer la première piste ; au besoin, en ajouter une autre, qui prend sa place. « Versions du morceau » : reprendre la version.
- Vu : « Synthé » revient avec ses anciennes notes, sans son vrai son ; ou bien la piste neuve joue les notes de la piste supprimée. Une piste ajoutée, supprimée de la même façon, reste supprimée.
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/SongVersions.kt:43-54` ne nettoie que les notes des pistes ajoutées (`cleanedFor(trackIds)`, `Scenes.kt`), jamais `synthNotes` ; et `removeFirstTrack` (`Tracks.kt:168`) ne vide pas les versions gardées.
- Acceptation : Une piste que j'ai supprimée ne revient pas quand je reprends une version, et ses notes n'arrivent jamais sur une autre piste.
- Tests rouges : `Cherche18RythmeModelPremierePisteTest#aVersionDoesNotBringTheDeletedFirstTrackBack`, `#aVersionDoesNotGiveTheDeletedTracksNotesToTheNewTrack` (témoin vert : `#control_anAddedTrackStaysGone`)

### C18-rythme-414 (gêne) « Mon premier morceau » : « Change un son » ne se coche jamais quand le son changé est celui de la première piste
- Écran : Guide, carte « Change un son »
- Gestes : Commencer « Mon premier morceau » avec l'assistant, puis changer le son de la première piste (la basse en house ; en jersey club, c'est la mélodie elle-même, « Lead »).
- Vu : La carte reste à faire. Le même geste sur une piste ajoutée la coche. En jersey club, changer le son de la mélodie ne la coche donc jamais.
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideStart.kt:40-49` : la marque des sons lit `p.tracks`, où la première piste n'est pas, alors que celle des notes la compte.
- Acceptation : Quel que soit l'instrument dont je change le son, la carte « Change un son » se coche.
- Tests rouges : `Cherche18RythmeModelPremierePisteTest#changingTheFirstTracksSoundTicksTheCard`, `#changingTheMelodyOfAJerseyClubSongTicksTheCard` (témoin vert : `#control_changingAnAddedTracksSoundTicksIt`)

### C18-rythme-415 (gêne) « Enregistrer ma mélodie » garde l'ancien son quand la mélodie du morceau est la première piste
- Écran : Mode simple, « Enregistrer ma mélodie »
- Gestes : La mélodie du morceau est la première piste (l'assistant l'y met en jersey club). Une première prise a fait « Ma mélodie ». Choisir un autre son sur la mélodie, puis enregistrer une deuxième prise.
- Vu : La prise joue avec l'ancien son. Quand la mélodie est une piste ajoutée, elle joue avec le son qui vient d'être choisi.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:1146` : la recherche de la mélodie choisie écarte la piste 0 (`id != 0`).
- Acceptation : Ma mélodie s'enregistre avec le son que je viens de choisir, même quand la mélodie est la première piste.
- Tests rouges : `Cherche18RythmeMelodiePisteUnTest#aSecondTakeHasTheSoundChosenOnTheFirstTracksMelody` (témoin vert : `#control_onAnAddedMelodyItDoes`)

### C18-rythme-416 (détail) « Changer le son » de la première piste s'ouvre sur un autre dossier que le sien quand son son est réglé à la main
- Écran : « Changer le son »
- Gestes : La première piste s'appelle « Nappe » et son son est réglé à la main (aucun de la liste). « Changer le son ».
- Vu : La liste s'ouvre sur « Basses ». La même piste, ajoutée, s'ouvre sur « Nappes ». T17-118 (REP-T17-FEUILLES) ne parle que du titre de cette feuille.
- Cause : `app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt:5351` (et `:3730`) cherche la piste dans `tracks`, où la première n'est pas : le dossier reçoit « rien » et retombe sur le premier (`sounds/SoundBrowser.kt:133`).
- Acceptation : « Changer le son » s'ouvre sur le dossier de ma piste, qu'elle soit la première ou non.
- Tests rouges : `Cherche18RythmeDossierPisteUnTest#theFirstTracksPadOpensOnThePads` (témoin vert : `#control_anAddedPadOpensOnThePads`)

### C18-rythme-417 (détail) Le vumètre d'un son de batterie s'arrête dans le Mix après l'essai d'une ambiance pendant la lecture
- Écran : Mode simple, Mix, « Batterie » ouverte sur ses sons
- Gestes : Mode simple, Mix, « Batterie » ouverte sur ses sons, le morceau joue. Ouvrir le Guide, la carte du kick (ou de la caisse claire, des charleys), « La fiche de la piste », « Régler les effets ». Sur ce son sans effet, tenir une ambiance, lâcher, fermer. (Chemin lu dans le code ; le test joue les mêmes commandes du modèle de vue.)
- Vu : Le son s'entend toujours mais son vumètre reste à zéro, jusqu'au prochain changement du mix. Morceau arrêté, tout revient seul.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:9326-9329`, `pushHeard` : le pad quitte sa voie sans regarder s'il est montré avec un vumètre (`metered`, `:9031`), ce que font les autres endroits. Même endroit que C18-rythme-246, autre cas : la correction de l'un doit couvrir l'autre.
- Acceptation : Après avoir essayé une ambiance sur un son de batterie, son vumètre bouge encore dans le Mix.
- Tests rouges : `Cherche18RythmeVumetreTest#theMeterStillMovesOnceTheAmbienceIsLetGo` (témoin vert : `#control_withoutAMeterThePadGoesBack`)

### C18-rythme-418 (gêne) Changer les accords puis revenir écrase les sauts d'octave de la 303
- Écran : Morceau, « Accords du morceau », et la page 303.
- Gestes : Une ligne 303 avec des pas descendus d'une octave (le « − » de la rangée « Octave »). Dans « Accords du morceau », la « Ligne acide (Acid 303) » cochée sous « Pistes qui suivent les accords » (elle l'est d'office dans un morceau de l'assistant). En Do majeur, passer l'accord de Do à Sol, « Appliquer à tout le morceau », fermer ; rouvrir, remettre Do, « Appliquer à tout le morceau ». Il faut les deux applications : dans une même feuille, chaque essai repart du morceau d'avant.
- Vu : La ligne ne revient pas : ses pas graves restent collés sur l'octave du dessus (une ligne qui saute 36, 24, 36, 24 devient 36, 36, 36, 36). Le saut qui faisait la ligne a disparu, sans un mot. Dans l'autre sens, par un aller-retour Do, Fa, Do, ce sont les notes les plus hautes (La et Si de l'octave du haut) qui reviennent une octave trop bas.
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/ChordTrack.kt:280-284` (`reharmonizedAcid`) : une note sortie des trois octaves de la 303 est repliée d'une octave, et la note repliée est écrite à la place de la vraie. Le repli lui-même est voulu (`docs/DECISIONS.md:517`) ; la perte au retour n'y est pas dite. Autre cause que C18-rythme-411 (le sens du déplacement, `stepsBetween`) : même promesse, à réparer ensemble ; c'est l'une des deux exceptions à « un simple aller et retour est juste ».
- Acceptation : Je change les accords, puis je remets les premiers : ma ligne 303 est exactement celle d'avant.
- Test rouge : `Cherche18RythmeModelAccordsRetourTest.the303sLowStepsComeBackLow` (témoin vert : `control_aFlat303LineComesBack`).

### C18-rythme-419 (gêne) Changer les accords puis revenir laisse les notes de passage un demi-ton à côté
- Écran : Morceau, « Accords du morceau », et le piano roll.
- Gestes : Une mélodie avec une note hors de la gamme (la note bleue d'un blues, une note de passage), sa piste cochée sous « Pistes qui suivent les accords ». « Accords du morceau » : en Do blues, passer de l'accord de Do à celui de La bémol, « Appliquer à tout le morceau », fermer ; rouvrir, remettre Do, « Appliquer à tout le morceau ». En Do majeur, avec un do dièse : de Do à Mi, puis retour.
- Vu : La note de passage est revenue un demi-ton à côté : en Do blues, le fa dièse est devenu un fa ; en Do majeur, le do dièse est devenu un ré. Les autres notes sont à leur place.
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/ChordTrack.kt:301` (`Harmony.shiftDiatonic`) : à l'aller, une note hors gamme bouge des demi-tons de l'accord ; quand elle tombe sur une note de la gamme, elle bouge au retour par degrés, comme si elle y avait toujours été. Tous les accords ne le font pas (en Do blues : le ii et le VI). L'aller est voulu et joué (`ChordTrackTest.kt:28`, à garder vert : retenir la note d'origine, ne pas changer `shiftDiatonic`), le retour n'est joué nulle part. L'écart reste d'un demi-ton aux allers-retours suivants. Autre cause que C18-rythme-411, même promesse : à réparer ensemble.
- Acceptation : Je change les accords, puis je remets les premiers : toutes mes notes, même celles hors de la gamme, sont exactement celles d'avant.
- Tests rouges : `Cherche18RythmeModelAccordsRetourTest.theBlueNoteComesBack`, `aPassingNoteComesBack` (témoin vert : `control_aNoteOfTheKeyComesBack`).

### C18-rythme-420 (gêne) « Filtre (balayage) » supprimé laisse son filtre fermé sur la piste
- Écran : Mix, carte « Courbes et effets », « Automatiser ».
- Gestes : « Automatiser un réglage », une piste sans effet Filtre, « Filtre (balayage) ». Puis supprimer cette courbe par sa corbeille.
- Vu : La courbe est partie, mais la piste reste sourde : le passe-bas que le balayage avait posé est toujours là, à moitié fermé (vers 1 500 Hz, à 100 %), sur tout le morceau. Il faut aller le trouver et l'enlever dans les effets de la piste.
- Cause : `RhythmViewModel.kt:6430-6436` (`addFilterAutomation`) pose l'effet Filtre avec la courbe ; `RhythmViewModel.kt:6447-6451` (`removeAutomation`) n'enlève que la courbe. Appels : `mixer/AutomateSheet.kt:59`, `ui/AppRoot.kt:3856-3857`. Voisins : C18-rythme-37 (annuler l'ajout en deux fois).
- Acceptation : Je supprime le balayage que je viens d'ajouter : la piste sonne comme avant lui. Un filtre que j'avais mis moi-même reste.
- Test rouge : `Cherche18RythmeCourbeFiltreTest.theSweepRemovedTakesItsFilterAway` (témoin vert : `control_aFilterOfMyOwnStays`).

### C18-rythme-421 (gêne) Un coup joué à l'intérieur d'un triolet pendant une prise : compté par la carte, jamais écrit
- Écran : Rythme, la barre d'enregistrement des pads (Mode simple et Pro).
- Gestes : Un pad porte un « Triolet » (3 coups sur 2 cases : cases 5 et 6). Enregistrer les pads, jouer ce pad une seule fois sur la case 6, arrêter.
- Vu : La carte dit « Ta prise : 1 coup », mais la grille n'a rien de neuf et la boucle suivante ne joue pas ce coup. Si c'est le seul de la prise, l'appli devrait dire que rien n'a été écrit.
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:9700-9716` (`recordPad`) pose le coup sans regarder `covering(step)` ; le nettoyage (`project-model/src/main/kotlin/com/pocketstudio/model/Project.kt:516-527`, `uncovered`) l'enlève aussitôt, alors que la prise l'a déjà compté (`hitTaken`, vers 10137). Une case couverte n'a pas de coup à elle : c'est un choix écrit (DECISIONS) ; la perte sans un mot et le faux compte ne le sont pas.
- Acceptation : Le nombre de coups annoncé par la carte de prise est le nombre de coups neufs que je retrouve dans la grille ; si la prise n'a rien changé, l'appli le dit.
- Test rouge : `Cherche18RythmePriseTrioletTest#theHitInsideATripletIsNotOnlySaid` (témoin vert : `control_aHitElsewhereIsSaidAndWritten`)

### C18-rythme-422 (détail) « Renommer » proposé sur un son tout prêt, et c'est un son gardé du même nom qui est renommé
- Écran : Jouer (ou Studio), la carte des sons d'un instrument.
- Gestes : Prendre le son tout prêt « Nappe », changer sa « Résonance » (la « Coupure » seule ne suffit pas), garder le son sous le nom « Nappe ». Reprendre ensuite la « Nappe » toute prête.
- Vu : « Renommer « Nappe » » est proposé alors que le son en cours est celui de l'appli ; le toucher renomme l'autre, le son gardé. Et quand je joue ma « Nappe » gardée, c'est la tuile de la « Nappe » toute prête qui est marquée (lu, non joué).
- Cause : `app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt:5262, 5278` ne passe que le nom ; `app/src/main/java/com/pocketstudio/app/sounds/SoundBrowser.kt:126, 173` (`keptIndex`) cherche le son gardé par ce seul nom, et `keptNameFrom` (`app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:1542`) ne refuse un doublon qu'entre sons gardés. Voisin : C18-rythme-154 (mêmes réglages, autre nom), à réparer ensemble.
- Acceptation : « Renommer » n'apparaît que lorsque le son que je joue est un de mes sons gardés, et c'est celui-là qu'il renomme.
- Test rouge : `Cherche18RythmeSonMemeNomTest#renameIsNotForTheKeptSoundOfTheSameName` (témoin vert : `control_noRenameForAReadyMadeSound`)

### C18-rythme-423 (gêne) Batterie raccourcie : un pad qui a sa propre boucle joue un coup qui n'a plus de case dans la grille
- Écran : Rythme, « Ce pad boucle sur » (Pro ; Mode simple aussi quand le pad a déjà sa boucle), puis la longueur de la batterie ou la mesure du morceau.
- Gestes : Batterie sur 2 mesures, un coup au pas 21 d'un pad, « Ce pad boucle sur » ramené à 24 pas. Revenir à 1 mesure. Autre chemin : une mesure à 4/4, un pad qui boucle sur 14 pas avec un coup au pas 14, puis passer le morceau à 3/4.
- Vu : La grille n'a plus que 16 (ou 12) cases, mais le coup sonne toujours : aucune case ne le montre ni ne l'enlève. Pour le faire taire, il faut effacer tout le pad, raccourcir sa boucle ou rallonger la batterie, et rien ne le dit. La ligne du pad dit « 24 pas » pour une batterie de 16, avec un « + » grisé.
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/Project.kt:306` (`withSteps`) et `project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt:539` (`withBeatsPerBar`) raccourcissent le motif sans toucher à `DrumLane.length` ; `loopSteps` (`Project.kt:492`) n'a pas de plafond, `setHit` (`:387`) ignore toute case hors du motif. Pourtant la longueur choisie à l'écran ne dépasse jamais celle du motif (`app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt:1348`), et le commentaire de `withSteps` promet des coups gardés « unheard ». Voisin : C18-rythme-245 (le voyant du même pad) ; si la réparation ramène la boucle du pad à celle du motif, son second test est à remplacer.
- Acceptation : Un coup que j'entends a toujours sa case dans la grille, et je peux l'enlever seul ; un coup sans case ne sonne pas. (Le test ne lit que le modèle : la longueur envoyée au moteur, `setDrumLaneSteps`, `RhythmViewModel.kt:3427` et `:11511`, suit la même règle.)
- Tests rouges : `Cherche18RythmeModelBouclePadTest#aHitHeardAfterTheLoopIsShortenedCanBeTakenAway`, `#aHitHeardAfterTheSignatureChangeCanBeTakenAway` (module `project-model` ; deux témoins verts)

### C18-rythme-424 (détail) À 5/4, 6/4 ou 7/4, le message du fichier trop long annonce « 64 mesures », la piste boucle bien avant
- Écran : Studio, une piste audio (hors « Tout le morceau »), importer un fichier.
- Gestes : Morceau à 5/4, importer un fichier plus long que la boucle la plus longue et de moins de 5 minutes (à 120 à la minute : entre 2 min 8 s et 5 min).
- Vu : « À ce tempo, une piste audio boucle au bout de 64 mesures ». Elle boucle au bout d'un peu plus de 51 mesures (42 à 6/4, 36 à 7/4).
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:2288-2289` (`maxLoopSteps`) plafonne à 1 024 pas ; la phrase (`:2309`) a « 64 mesures » écrit en dur. La correction notée dans `docs/REVIEW.md:414` n'est juste que jusqu'à 4/4. Voisin : C18-rythme-23 (même plafond, retour hors du début d'une mesure), à réparer ensemble.
- Acceptation : Si le message annonce un nombre de mesures, c'est celui au bout duquel la piste recommence vraiment, dans la mesure de mon morceau.
- Test rouge : `Cherche18RythmeMesuresAudioTest#theBarsSaidInFiveFourAreTheRealOnes` (témoin vert à 4/4)

### C18-rythme-425 (détail) « Faire un kit avec la batterie » d'un passage où il n'y a que des kicks : le kit s'appelle « Kick »
- Écran : Rythme, le bouton « Kit : … », après Remix › « Faire un kit avec la batterie ».
- Gestes : Dans un morceau dont les autres pads gardent le kit de l'appli (Studio ou Classique) : morceau séparé, « Faire un kit avec la batterie » sur un passage où seuls des kicks (ou seules des caisses, ou seuls des charleys) sont trouvés, puis Rythme.
- Vu : « Kit : Kick » (« Caisse », « Charley »). Avec deux sortes de coups, le bouton dit « Perso », ou le nom du style dans un morceau comme « Boom bap » (lu).
- Cause : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:7175` nomme les pads « Kick · Ma chanson » ; `kitName` (`app/src/main/java/com/pocketstudio/app/rhythm/KitAndPadSheets.kt:87`) prend ce qui est avant le point pour le nom d'un kit. Voisins : C18-rythme-300 et C18-rythme-301 (mêmes noms).
- Acceptation : Un kit que j'ai tiré d'une chanson porte le même nom dans tous les cas, jamais celui d'une sorte de coup.
- Test rouge : `Cherche18RythmeNomKitCoupsTest#aKitMadeOfKicksOnlyIsNotNamedKick` (témoin vert : `control_aKitMadeOfTwoKindsIsNotNamedAfterOne`)

### C18-rythme-426 (gêne) « Arpège » ou « Sustain » laissé allumé en Pro joue encore en Mode simple, sans bouton pour l'éteindre
- Écran : Onglet « Clavier » du Mode simple, carte « Clavier ».
- Gestes : En Pro, allumer « Arpège » (ou « Sustain ») ; passer en Mode simple ; jouer au clavier.
- Vu : Le clavier arpège toujours, et la carte ne montre ni l'arpège ni un bouton pour l'arrêter ; changer de piste n'y fait rien, l'arpège suit. Il faut repasser en Pro (ou rouvrir l'appli). « Sustain » n'a pas de bouton non plus, mais choisir une autre piste l'éteint (`app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:2953`). (Les tests jouent le bouton absent ; le son qui continue est lu.)
- Cause : `app/src/main/java/com/pocketstudio/app/synth/SynthScreen.kt`, `KeyboardCard` (vers `:620`) sort avant `PlayPanel` en Mode simple, et `:418` aussi couché ; les deux boutons n'existent que dans `synth/PlayPanel.kt:66-69`. Changer de mode n'écrit que le réglage. Ailleurs l'appli fait l'inverse : « ⟳ Partie » reste montré en Mode simple quand il est allumé (`UnderTopBar.kt:73`).
- Acceptation : Ce que j'entends au clavier en Mode simple peut toujours s'éteindre en Mode simple, ou s'arrête en y passant.
- Tests rouges : `Cherche18RythmeArpegeCacheTest#theArpeggiatorOnCanBeTurnedOffInSimple`, `Cherche18RythmeArpegeCacheTest#theArpeggiatorOnCanBeTurnedOffInSimpleLyingDown`, `Cherche18RythmeArpegeCacheTest#sustainOnCanBeTurnedOffInSimple` (3 témoins verts en Pro)

### C18-rythme-427 (gêne) Boucle de batterie de plus de 8 mesures : pendant la seconde moitié, les courbes du morceau se figent et un geste enregistré se perd
- Écran : Mix, carte « Courbes », courbe en mode « Morceau » ; import dans Sons, « Importer des notes ».
- Gestes : Dans « Importer des notes », « Un fichier MIDI (.mid) » dont la batterie dure 16 mesures ; mettre cette partie dans le morceau (16 mesures au moins). Dans Mix, « Courbes », faire bouger un volume en mode « Morceau », dessiner une coupure à la mesure 11, écouter le morceau ; puis « Enregistrer » et bouger ce volume à la mesure 10.
- Vu : De la mesure 9 à la mesure 16, le réglage reste où il était à la mesure 8 : une coupure dessinée mesure 11 ne s'entend pas (niveau mesuré mesure 13 : 0,0954 au lieu de 0,0000). Le geste enregistré à la mesure 10 n'est pas écrit.
- Cause : `engine/src/main/cpp/core/Engine.cpp`, `applyAutomation` (vers `:1440`) : `if (!patternOk && lane.loopSteps == 0) continue;` passe avant la branche des courbes du morceau, qui n'a pas besoin du pas de la boucle ; l'appli envoie toujours 0 pour elles (`app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:6352`). Le geste : `RhythmViewModel.kt:6479`, `step !in 0 until AutomationLane.STEPS` (128) refuse avant de regarder si la courbe suit le morceau.
- Acceptation : Une courbe dessinée sur le morceau s'entend à chaque mesure, et un geste enregistré s'y écrit, quelle que soit la longueur de la boucle de batterie.
- Tests rouges : `engine/host-tests/cherche18_rythme_courbe_main.cpp` (`aSongCurveIsFollowedOverALoopOfSixteenBars`, même commande que le défaut 377), `Cherche18RythmeGesteLongueBoucleTest#aGesturePastTheEighthBarIsWrittenToo` (un témoin vert dans chacun)

### C18-rythme-428 (gêne) Morceau de plus de 256 mesures : les fondus ne se font pas ou s'arrêtent trop tôt, et l'appli accuse « les 16 courbes »
- Écran : Morceau, fiche d'une partie ; « Ajouter une fin ».
- Gestes : Un morceau de 400 mesures ; sur la dernière partie, « Fondu de sortie ». Ou un morceau de 300 mesures dont la dernière partie passe la mesure 256. Ou « Ajouter une fin » au bout du premier.
- Vu : Partie après la mesure 256 : rien ne change et l'appli dit « les 16 courbes sont prises. Retires-en une dans Mix. » alors qu'il n'y en a aucune. Partie à cheval : le fondu finit à la mesure 255, puis le son revient d'un coup à plein volume jusqu'à la fin. « Ajouter une fin » : la fin est là, sans son fondu.
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/PartIntents.kt`, `fade` : `last = MAX_SONG_BARS - 1; if (start >= last) return this`, et la fin est ramenée à `last` ; `buildUpBefore` a le même retour muet (lu). `PartIntent.refusal()` (`app/src/main/java/com/pocketstudio/app/session/PartSheet.kt:165`) ne connaît qu'une raison. Voisins : C18-rythme-197 et C18-rythme-278 (même phrase, autres causes).
- Acceptation : Un fondu va jusqu'au bout de sa partie où qu'elle soit dans le morceau ; s'il ne peut pas se faire, l'appli dit la vraie raison et ne laisse pas un morceau qui remonte à plein volume.
- Tests rouges : `Cherche18RythmeModelLongMorceauTest#aPartStartingPastBar256Fades`, `Cherche18RythmeModelLongMorceauTest#aFadeAcrossBar256GoesToTheEndOfItsPart`, `Cherche18RythmeModelLongMorceauTest#theEndingOfALongSongFades`, `Cherche18RythmeLongMorceauTest#aFadePastBar256DoesNotSayTheSixteenCurvesAreTaken` (2 témoins verts)

### C18-rythme-429 (détail) Version du morceau ramenée quand 16 réglages bougent déjà : ses courbes sont perdues sans un mot
- Écran : « Versions du morceau » (Structure, ou page Live).
- Gestes : Un morceau avec un « Fondu de sortie » ; faire une prise Live en « Nouvelle version » (l'ancien morceau est alors gardé dans les versions). Retirer la courbe du fondu dans Mix, « Courbes », puis dessiner 16 autres courbes en « Boucle ». Ouvrir « Versions du morceau » et toucher « Ramener » sur « Avant la prise de… ».
- Vu : « Fait : version remise. L'autre est gardée dans les versions. » Le fondu n'est pas revenu, et rien ne le dit.
- Cause : `project-model/src/main/kotlin/com/pocketstudio/model/SongVersions.kt:126-151` (`withSongCurvesOf`) met les courbes ramenées à la fin de la liste, et `AutomationLane.sanitize` (`project-model/src/main/kotlin/com/pocketstudio/model/Automation.kt:329`) coupe à 16. `restoreSongVersion` (`app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:6291`) dit « Fait » sans comparer.
- Acceptation : Une version ramenée retrouve ses fondus ; s'il manque de la place, l'appli dit lesquels ne sont pas revenus.
- Tests rouges : `Cherche18RythmeModelLongMorceauTest#aVersionTakenBackHasItsFadeWithTheSixteenCurvesTaken`, `Cherche18RythmeLongMorceauTest#aVersionTakenBackWithoutItsFadeSaysSo` (2 témoins verts avec 15 courbes)

### C18-rythme-430 (gêne) Mix du Mode simple : une basse coupée est accusée de gêner le kick
- Écran : Mix du Mode simple, conseil en haut de la page.
- Gestes : Morceau de l'assistant (Acid techno), Mode simple, Mix : monter la basse (dans ce style, la ligne « Acid 303 ») de 3 dB, puis la couper avec son haut-parleur.
- Vu : « La basse et le kick se gênent. » et « Baisser la basse un peu » restent affichés alors que la basse est muette. Le bouton baisse de 2 dB une piste que personne n'entend : elle revient plus faible quand on la rallume.
- Cause : `MixTips.of` (`project-model/src/main/kotlin/com/pocketstudio/model/guide/MixTips.kt:53-57`) ne regarde pas si la tranche de la basse est coupée (`mixer.channels[ch].mute`). Le conseil suivant (ligne 59) ne le regarde pas non plus : `facts.song.plays` dit seulement que la piste a des notes, pas qu'on l'entend ; recopier cette condition ne suffit donc pas.
- Acceptation : Une basse coupée ne donne aucun conseil ; rallumée trop fort, elle le donne de nouveau.
- Test rouge : `Cherche18RythmeModelBasseMuetteTest#aMutedBassDoesNotClashWithTheKick` ; témoin `#control_aLoudBassClashesWithTheKick`.

### C18-rythme-431 (détail) « Automatiser un réglage » s'ouvre sur l'ancienne piste quand on a changé de piste sans quitter Sons
- Écran : Mix du Mode Pro, « Automatiser un réglage ».
- Gestes : Dans Sons, toucher la piste « Basse », puis la piste « Lead ». Aller dans Mix, « Automatiser un réglage ».
- Vu : La feuille s'ouvre sur « Basse », pas sur « Lead » : toucher « Volume » tout de suite pose la courbe sur la mauvaise piste.
- Cause : `workChannel` (`app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt:586-594`) n'est relu qu'au changement d'onglet (`LaunchedEffect(tab)`), pas au changement de piste ; son commentaire promet « The track being worked on ».
- Acceptation : « Automatiser un réglage » s'ouvre sur la dernière piste choisie dans Sons.
- Test rouge : `Cherche18RythmePisteAutomatiserTest#thePickerOpensOnTheTrackChosenSinceInTheSameTab` ; témoin `#control_thePickerOpensOnTheTrackWorkedOn`.

### C18-rythme-432 (détail) En 5/4, ● au Clavier sur une mélodie plus courte que la mesure laisse un trou à la fin des 4 mesures
- Écran : Sons, la première piste de notes du morceau, ● sur le Clavier.
- Gestes : Morceau en 5/4, « Nouvelle partie » (la boucle de la première piste de notes y fait 16 pas, C18-rythme-174 ; les autres pistes gardent la longueur de la partie d'avant), dessiner une mélodie sur cette première piste, puis ● sur le Clavier.
- Vu : La boucle passe à 4 mesures pour jouer par-dessus. L'ancienne mélodie y est recopiée 4 fois bout à bout, hors des mesures, puis plus rien pendant les 4 derniers temps, à chaque tour.
- Cause : `TakeLoop.grown` (`app/src/main/java/com/pocketstudio/app/synth/TakeLoop.kt:16-23`) espace les copies de la longueur de la boucle, mais compte la nouvelle longueur en mesures du morceau ; son commentaire promet « so it sounds the same ». Même calcul qu'un soupçon de la zone notes resté sans chemin (jamais compté) : le chemin est la partie neuve de C18-rythme-174. Réparer 174 le ferme pour les parties neuves, pas pour celles déjà faites. Le calcul est joué, le chemin est lu.
- Acceptation : Après ● au Clavier, la mélodie déjà là s'entend jusqu'au bout des 4 mesures, en 5/4 aussi.
- Test rouge : `Cherche18RythmeBoucleCourteTest#aMelodyShorterThanTheBarOfFiveFourSoundsTheSameOnceGrown` ; témoin `#control_aMelodyOfOneBarSoundsTheSameOnceGrown`.

### C18-rythme-433 (détail) Le 201e son en favori efface le plus ancien sans le dire
- Écran : Navigateur de sons, ☆, « Favoris ».
- Gestes : Avec 200 sons en favori, toucher ☆ sur un autre son.
- Vu : Le tout premier favori quitte « Favoris », sans un mot et sans « Annuler ». Les sons d'un pack supprimé comptent dans les 200 sans se voir.
- Cause : `SoundMarks.toggled` (`project-model/src/main/kotlin/com/pocketstudio/model/SoundMarks.kt:26`) coupe la liste à 200 ; `toggleFavorite` (`app/src/main/java/com/pocketstudio/app/library/SoundLibraryViewModel.kt:683`) n'en dit rien. La limite de 200 est voulue (DECISIONS, 2026-10-30), l'effacement muet n'y est pas écrit. Les réglages favoris, eux, refusent et le disent (`addFavorite`).
- Acceptation : À 200 favoris, ☆ sur un son de plus n'efface aucun ancien favori sans le dire.
- Test rouge : `Cherche18RythmeFavorisPleinsTest#aStarOnAFullListErasesNoOldFavourite` ; témoin `#control_oneMoreStarErasesNoneOfTheOthers`.

### C18-rythme-434 (gêne) « Annuler » ou « Rétablir » peut montrer la première piste déjà supprimée
- Écran : Clavier et Mes pistes.
- Gestes : Trois pistes. Au choix : supprimer la première, « + Piste », puis Annuler ; ou supprimer la première, Annuler, la toucher, puis Rétablir ; ou supprimer la première, dupliquer une autre, puis Annuler.
- Vu : L'écran reste sur une piste qui n'est plus dans la liste : vide, aucune pastille allumée, alors que d'autres pistes existent.
- Cause : Après Annuler ou Rétablir, `pushTracks` (`app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:1320-1325`, appelé par `syncEngine`, `:818`) garde ou remet la piste 0 sans regarder `firstTrackDeleted` (`project-model/src/main/kotlin/com/pocketstudio/model/Tracks.kt:185`). C18-rythme-72 vise `removeTrack`, qui passe aussi par `pushTracks` (`:1269`) : une seule réparation à cet endroit peut couvrir les deux ; réparer `removeTrack` seul laisse ces trois chemins ouverts.
- Acceptation : Après Annuler ou Rétablir, la piste montrée est toujours une piste de la liste.
- Tests rouges : `Cherche18RythmePisteFantomeTest#undoingAnAddedTrackNeverShowsTheDeletedFirstTrack`, `Cherche18RythmePisteFantomeTest#redoingTheDeletionNeverShowsTheDeletedFirstTrack`, `Cherche18RythmePisteFantomeTest#undoingADuplicateNeverShowsTheDeletedFirstTrack`

### C18-rythme-435 (détail) Un projet dont un son a disparu ou est abîmé s'ouvre sans un mot
- Écran : Rythme, à l'ouverture d'un projet.
- Gestes : Remplacer un son enregistré, quitter, rouvrir le morceau, puis Mes projets › ⋯ › version d'avant la dernière séance, et ouvrir la copie : son fichier de son n'y est pas (perte déjà notée en C18-fichiers-01 et C18-parcours-02 ; ici, seul le silence à l'ouverture). Même silence si le fichier est abîmé. Un .zip importé, lui, retire la référence et le dit.
- Vu : Le pad garde le nom « Mon clap », mais son son n'est pas chargé et rien n'est dit.
- Cause : `PadSamples.loadAll` (`app/src/main/java/com/pocketstudio/app/rhythm/PadSamples.kt:78-82`) n'écrit l'échec que dans le journal, et `loadPadSamples` (`app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:8335-8359`) ne compare pas les sons demandés aux sons chargés.
- Acceptation : À l'ouverture, un message nomme le son qui n'a pas pu être lu.
- Test rouge : `Cherche18RythmeSonIllisibleTest#openingAProjectWithAMissingSoundSaysSo`

### C18-rythme-436 (détail) Un kit de pack dont un son est illisible dit « Fait » sans le signaler
- Écran : Rythme, « Kit ▾ », un pack téléchargé.
- Gestes : Mettre son propre son sur la caisse claire, puis choisir comme kit un pack dont le fichier de caisse claire est abîmé.
- Vu : « Fait : kit … sur les 16 pads », mais la caisse claire est revenue au son intégré, sans un mot. Que le kit remplace mon son est voulu (DECISIONS, 2026-10-23) ; seul le message manque. Rare : les packs téléchargés sont vérifiés.
- Cause : `loadPackKit` (`app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:8013-8048`) saute le son illisible (`?: continue`) sans le compter, contre la règle du 2026-10-28 (« son intégré + message »). `importPack`, lui, compte les fichiers ignorés.
- Acceptation : Quand un son du pack n'a pas pu être lu, le message le dit.
- Test rouge : `Cherche18RythmeSonIllisibleTest#aPackKitWithAnUnreadableSoundDoesNotTakeMineAwaySilently`

### C18-rythme-437 (détail) Un fichier qui n'est pas un .zip est annoncé comme un pack sans son
- Écran : Rythme, import d'un pack .zip.
- Gestes : Mode Pro, « .zip », choisir un fichier qui n'est pas une archive (par exemple une page web enregistrée sous un nom en .zip).
- Vu : « Aucun son dans ce .zip (MP3, WAV, FLAC, M4A, OGG). » au lieu de « Ce fichier n'est pas un .zip lisible. », message qui existe déjà.
- Cause : `ZipPack.extractAudio` (`app/src/main/java/com/pocketstudio/app/rhythm/ZipPack.kt:41-46`) avale l'erreur et relit en continu ; sur un fichier quelconque, cette lecture s'arrête aussitôt sans erreur. La relecture en continu est voulue pour une archive à la fin abîmée : la garder.
- Acceptation : Un fichier qui n'est pas une archive est annoncé comme tel ; une vraie archive sans son garde « Aucun son ».
- Test rouge : `Cherche18RythmeSonIllisibleTest#aFileThatIsNoZipIsSaidSo`

### C18-rythme-438 (gêne) « Geler la piste » baisse la piste du volume général une fois de trop
- Écran : Mode Pro, menu de la piste, « Geler la piste ».
- Gestes : Dans un nouveau projet (volume général de départ : −6 dB) avec un morceau, geler un instrument et réécouter.
- Vu : Le son gelé est fabriqué déjà baissé du volume général, puis passe encore par ce volume à l'écoute et à l'export : à −6 dB, le volume de départ d'un projet, l'instrument gelé sonne deux fois moins fort que vivant.
- Cause : `rhythm/RhythmViewModel.kt:11704-11712` (`freezeTrack`) ne retire que la courbe du volume général ; `pushMixer` (`:9106`) envoie quand même `mixer.masterGain` au moteur du rendu, et `masterFx = false` ne saute que les effets de l'ensemble (`Mixer.cpp:967`, `:988`, `:1018`). `docs/DECISIONS.md:489` dit le contraire : le volume général reste au mix.
- Acceptation : Geler une piste ne change pas son niveau, quel que soit le volume général.
- Test rouge : `Cherche18RythmeRenduFideleTest#theFrozenSoundIsNotTurnedDownByTheGeneralVolume` (témoins : `#control_atZeroDbTheFrozenSoundIsWhole`, `#control_theWholeMixsVolumeCurveIsLeftOut`)

### C18-rythme-439 (gêne) « Geler la piste » enferme dans le son gelé le filtre dessiné sur tout le morceau
- Écran : Mode Pro, menu de la piste, « Geler la piste ».
- Gestes : Un morceau où une courbe de filtre de l'ensemble a été dessinée (geste du Live enregistré) ; geler un instrument, réécouter ce passage.
- Vu : La courbe est rendue dans le son gelé, puis rejouée sur l'ensemble : cet instrument passe deux fois dans le filtre. Effacer la courbe ensuite ne la retire pas de la piste gelée, et rien ne dit que la piste n'est plus à jour.
- Cause : `rhythm/RhythmViewModel.kt:11704-11712` (`freezeTrack`) n'écarte que la courbe du volume général ; les autres courbes de l'ensemble partent avec le rendu. À corriger là, pas dans `describe`, que l'export piste par piste partage.
- Acceptation : Une piste gelée ne contient que son propre son : les courbes de l'ensemble ne s'entendent qu'une fois.
- Test rouge : `Cherche18RythmeRenduFideleTest#theFrozenSoundDoesNotHoldTheWholeMixsFilterCurve` (témoin : `#control_theWholeMixsVolumeCurveIsLeftOut`)

### C18-rythme-440 (gêne) « Capturer tout le morceau » capture la partie sous les courbes et les sons du début du morceau
- Écran : Rythme, « Son du pad », « Capturer tout le morceau : N mesures ».
- Gestes : Un projet avec un morceau qui commence par un fondu (courbe de volume), un son audio posé sur le morceau ou une piste gelée ; afficher une autre partie ; « 1 mesure », « Capturer ».
- Vu : La partie affichée est capturée comme si elle était à la mesure 1 du morceau : fondu et filtres du début, sons audio et pistes gelées du début par-dessus. ▶ et l'export de la boucle ne font pas ça. Sans courbe, son audio ni piste gelée, rien ne s'entend.
- Cause : `rhythm/RhythmViewModel.kt:8456-8475` (`resampleSong`) se contente de `syncEngine()` et `setMetronome(false)` : le rendu démarre dans le morceau (`OfflineRenderer.cpp:351`, `AudioTracks.cpp:151`) ; l'export de la boucle appelle en plus `applySongCurves` et `leaveSong`.
- Acceptation : Ce que je capture sur un pad est ce que l'export de la même boucle donne.
- Test rouge : `Cherche18RythmeRenduFideleTest#capturingAPartOfASongLeavesTheSongsPlace` (témoin : `#control_theLoopsExportLeavesTheSong`)

### C18-rythme-441 (détail) « Capturer tout le morceau » n'attend pas l'instrument encore en lecture
- Écran : Rythme, « Son du pad », « Capturer tout le morceau ».
- Gestes : Ouvrir un projet avec un vrai instrument et capturer tout de suite.
- Vu : La capture se fait avant l'arrivée de l'instrument ; les exports, eux, attendent.
- Cause : `rhythm/RhythmViewModel.kt:8456-8475` (`resampleSong`) n'appelle pas `awaitSoundsLoaded()`, comme le font les exports (`:12385`).
- Acceptation : Une capture attend, comme un export, que tous les sons soient là.
- Test rouge : `Cherche18RythmeRenduFideleTest#capturingWaitsForTheInstrumentBeingRead` (témoin : `#control_capturingRendersOnceTheInstrumentIsIn`)

### C18-rythme-442 (gêne) L'écoute « Sans » / « Avec » du Guide joue le Drop avec les effets d'une autre partie
- Écran : Guide, écoute « Sans » puis « Avec ».
- Gestes : Un effet réglé « Joue dans : Drop » ; afficher une autre partie, puis demander l'écoute au Guide, qui rend le Drop.
- Vu : Le Drop est rendu sans son effet, dans les deux écoutes ; à l'inverse, un effet réservé à la partie affichée s'entend sur le Drop. Le même rendu, le Drop affiché, est juste.
- Cause : `rhythm/RhythmViewModel.kt:9184-9187` (`pushInsertScenes`) lit la partie affichée (`project.value`), pas celle du projet rendu ; chemin `renderGuideAB` (`:1815`), `renderGuidePeak` (`:1886`), `renderOffline` (`:1981`).
- Acceptation : L'écoute du Guide joue chaque partie avec ses propres effets, quelle que soit la partie affichée.
- Test rouge : `Cherche18RythmeRenduFideleTest#theGuidePlaysTheDropWithItsOwnEffectWhateverSceneIsShown` (témoin : `#control_theGuidePlaysTheDropsEffectWhenTheDropIsShown`)

### C18-rythme-443 (gêne) Deux doigts sur deux rangées de la grille : tout s'écrit sur la seconde
- Écran : Rythme, grille de tous les pads.
- Gestes : Un doigt glisse sur la rangée du kick ; un second doigt commence une autre rangée avant que le premier se lève.
- Vu : La suite du premier glissé s'écrit sur la rangée du second doigt : [0, 1] au lieu de [0, 1, 2, 3] en haut, et 2, 3 en trop en bas.
- Cause : `rhythm/RhythmScreen.kt:1938-1975` choisit le pad une fois au début du geste, puis envoie `paintStep(step, on)` sans la rangée ; `rhythm/RhythmViewModel.kt:11447` (`paintStep`) relit le pad choisi, et un seul `paintBefore` sert à tous les doigts.
- Acceptation : Chaque doigt écrit sur la rangée où il a commencé.
- Test rouge : `Cherche18RythmeDeuxDoigtsTest#twoFingersOnTwoRowsEachPaintTheirOwn` (témoin : `#control_oneFingerAfterTheOtherPaintBothRows`)

### C18-rythme-444 (gêne) Tenir un curseur du pad et frapper un autre pad règle l'autre pad
- Écran : Tablette, ou téléphone couché assez large pour deux colonnes : « Son du pad » à côté des pads.
- Gestes : Tenir « Volume du pad » sur le pad 1, frapper le pad 2 de l'autre main pour comparer, continuer de baisser.
- Vu : Le pad 2, seulement frappé, tombe de 0,8 à 0,2 ; le pad 1 ne bouge plus.
- Cause : `rhythm/RhythmScreen.kt:1566`, `:1584`, `:1586` : le curseur tenu écrit sur le pad de la dernière composition ; de même `editPadSample` (`rhythm/RhythmViewModel.kt:8643`), qui relit le pad choisi.
- Acceptation : Un curseur tenu règle jusqu'au bout le pad sur lequel je l'ai pris.
- Test rouge : `Cherche18RythmeDeuxDoigtsTest#aSliderHeldKeepsToItsPadWhenAnotherIsPlayed` (témoin : `#control_aSliderAloneTurnsItsPadDown`)

### C18-rythme-445 (gêne) Deux boutons tournés ensemble laissent des dizaines d'étapes à annuler
- Écran : Acide, Synthé, Mixage.
- Gestes : Tourner la coupure et la résonance ensemble, deux doigts, ou bouger deux volumes à la fois ; puis ↶.
- Vu : Dix pas de chaque doigt laissent vingt étapes : ↶ ne recule que d'une miette, et ce qui précédait est enterré dessous.
- Cause : `project-model/…/History.kt:40` ne fond une étape que dans la précédente de même clé ; deux clés qui alternent (`rhythm/RhythmViewModel.kt:10408`, `:9760`, `:9041`) ne fondent jamais. Même endroit que le 158, qui parle d'un seul doigt avec une courbe.
- Acceptation : Un geste à deux doigts s'annule en deux ↶ au plus.
- Tests rouges : `Cherche18RythmeDeuxDoigtsTest#twoKnobsOfTheAcidTurnedTogetherAreUndoneInTwoTouchesAtMost`, `#twoFadersMovedTogetherAreUndoneInTwoTouchesAtMost` (témoin : `#control_oneKnobIsUndoneInOneTouch`)

### C18-rythme-446 (détail) 303 : le son tout prêt « Bulle » perd du volume quand on rouvre le projet
- Écran : Acid 303, sons tout prêts.
- Gestes : Dans un projet sans aucune note de 303, choisir « Bulle », quitter, rouvrir, puis écrire la ligne.
- Vu : Le volume était à 70, il est revenu à 48, sans un mot : la ligne sonne 3 dB moins fort que le son choisi, toujours affiché comme choisi.
- Cause : `PM/ProjectJson.kt:31-35` (`quietUnusedAcid`) ramène à chaque ouverture toute 303 muette au volume 0,7 vers 0,48, marque des vieux projets ; « Bulle » (`PM/SoundLibrary.kt:181`) est justement calibré à 0,7. Garder `Phase30FixesTest#aSavedSilent303ComesBackAtTheCalibratedLevel` vert. `docs/DECISIONS.md:349` promet à la fois que rien d'audible ne change et qu'un son choisi prend son volume calibré.
- Acceptation : Un son de 303 choisi garde son volume quand je rouvre le projet, même avant d'avoir écrit la ligne.
- Test rouge : `Cherche18RythmeAcideBulleTest#aReadyMadeSoundKeepsItsVolumeWhenTheProjectIsReopened` (témoins : `#control_theOtherReadyMadeSoundsKeepTheirs`, `#control_withALineWrittenItKeepsIt`)

### C18-rythme-447 (gêne) Couper en deux la partie qui joue, derrière la tête de lecture, fait revenir le morceau en arrière
- Écran : Morceau, menu d'une partie ; fiche d'une partie, « Fill à la fin ».
- Gestes : Morceau : A quatre fois, puis B. ▶ sur tout le morceau ; pendant la mesure 3, appui long sur la mesure 2, « Couper la partie à la mesure 2 ». Ou, pendant la mesure 4, « Fill à la fin » sur A.
- Vu : À la barre suivante, le morceau rejoue les mesures 2 et 3 (entendu : 1, 2, 3, 2, 3, 4) ; avec le fill : 1, 2, 3, 4, 4, 5. Et dans l'autre sens : coupée à la mesure 2 pendant la mesure 1, puis ↶ pendant la seconde moitié, la partie joue une mesure de trop (1, 2, 3, 4, 5, 5). Les sons et les courbes posés sur le morceau se décalent avec lui.
- Cause : `splitSongPart` (`rhythm/RhythmViewModel.kt:4125-4143`) garde toujours la première moitié comme partie en cours (`followSongEdit`), même quand la lecture est déjà dans la seconde ; `stageSongPart` (`:4436-4467`) arme alors la suite sur une longueur déjà passée, et le moteur (`Engine.cpp:922-930`) y saute à la barre suivante. Même chose par `partIntent` et `followPlaybackAfterHistory` (`:11307`). Rien ne retient ce que la partie en cours a déjà joué depuis le dernier départ du moteur : réarmer une fois à l'ancienne longueur ne suffit pas, car chaque retouche suivante recalcule. Le commentaire de la fonction et `docs/DECISIONS.md:368` promettent que le morceau sonne pareil.
- Acceptation : Quand je coupe en deux la partie qui joue, que j'annule la coupe ou que j'ajoute un fill, le morceau continue à sa place, où que soit la coupure.
- Tests rouges : `Cherche18RythmeCouperEnLectureTest#cuttingThePartBehindThePlayheadDoesNotSendTheSongBack`, `#aFillAskedDuringThePartsLastBarDoesNotSendTheSongBack`, `#undoingTheCutDuringTheSecondHalfKeepsTheSongsPlace` (témoins : `#control_cuttingThePartAheadOfThePlayheadKeepsTheSongsPlace`, `#control_aFillAskedEarlierKeepsTheSongsPlace`, `#control_untouchedTheSongGoesOn`)

### C18-rythme-448 (gêne) « Variation » de la partie qui joue : le morceau saute des parties, ou cesse d'enchaîner
- Écran : Morceau, fiche d'une partie.
- Gestes : Morceau A, B, A, B (deux fois chacune), ▶ ; pendant la première partie, sa fiche, « Celle-ci seulement ». Ou morceau A, B : « Variation ».
- Vu : L'appli dit « Fait », mais dans A, B, A, B elle se croit à la troisième partie : la deuxième et la troisième sont sautées, le morceau finit trop tôt. Dans A, B : le morceau n'enchaîne plus, A tourne en boucle et B ne vient jamais.
- Cause : `variationOfPart` (`PM/PartIntents.kt:199`) donne à la partie une scène neuve ; `partIntent` (RVM:3997) appelle `followPlaybackAfterHistory` (RVM:11307-11321), qui cherche la partie en cours par l'ancien numéro de scène (`followSongIndex`) : il tombe sur une autre partie, ou sur rien (`endSongFollow`). Le commentaire de `partIntent` promet que la partie en cours est suivie. La partie n'a pas changé de place : garder son numéro, et prendre sa scène neuve comme scène entendue (sinon l'écran revient sur l'original, et on retouche la partie partagée).
- Acceptation : Je fais une variation de la partie que j'entends : le morceau continue avec la partie d'après, comme si je n'avais rien touché.
- Tests rouges : `Cherche18RythmePlacePerdueTest#aVariationOfThePartPlayingKeepsTheSongsPlace`, `#aVariationOfAPartPlayedOnceLetsTheSongGoOn` (témoin : `#control_aVariationOfThePartToComeKeepsTheSongsPlace`)

### C18-rythme-449 (gêne) ↶ d'une partie ajoutée plus haut : le morceau se croit ailleurs quand ses parties se répètent
- Écran : Morceau, « Dupliquer », ↶.
- Gestes : Morceau A, B, A, B, ▶ ; pendant la première partie, « Dupliquer » ; quand B joue, ↶.
- Vu : La partie allumée devient le dernier B : le morceau s'arrête après elle, A et B ne viennent jamais. Avec quatre parties différentes, tout va bien.
- Cause : `followPlaybackAfterHistory` (RVM:11316) cherche la partie en cours avec `followSongIndex` (`PM/Scenes.kt:594-598`), qui part de l'ancien numéro et avance : B, remonté d'un rang, est dépassé et le B suivant est pris. L'outil exact existe (`songIndexAcross`, `PM/Scenes.kt:660`), mais ne sert qu'à la partie « ensuite » (RVM:11327) ; elle rend -1 si la partie annulée est celle qui joue : garder alors la recherche actuelle. `TimelineTest` fixe `followSongIndex` : corriger l'appelant.
- Acceptation : J'annule un ajout fait plus haut dans le morceau : la partie que j'entends reste la même et la suite est la bonne.
- Test rouge : `Cherche18RythmePlacePerdueTest#undoingAPartAddedEarlierKeepsThePartPlaying` (témoin : `#control_undoingAPartAddedEarlierInASongOfDifferentParts`)

### C18-rythme-450 (grave) Enregistrer pendant le morceau : dans une partie qui reprend en cours de boucle (fill, crash, partie coupée), notes et frappes s'écrivent dans la mauvaise mesure
- Écran : Rythme, Instruments, Morceau : ● pendant que le morceau joue.
- Gestes : Une mélodie de 4 mesures, sa partie une fois, « Fill à la fin » : ▶ le morceau, puis ●, et jouer une note pendant la mesure du fill. Ou un pad, dans un morceau où la batterie reprend en cours de boucle (après un crash ou un fill de l'assistant, seconde moitié d'une partie de longueur fixée et coupée).
- Vu : La note jouée sur la quatrième mesure de la mélodie s'écrit dans la première. Dans un morceau de l'assistant, une note jouée au pas 114 de sa boucle s'écrit au pas 2. Au tour suivant, elle sonne ailleurs, et la mesure où je l'ai jouée est restée vide.
- Cause : `recordAt` (`rhythm/RhythmViewModel.kt:9577-9594`) prend la place dans la PARTIE (`recordPosition`) pour la place dans la BOUCLE de la piste. Il ne lit jamais `SongPart.fromBars` ni le `start` de la piste (`LiveSlot.start`), alors que le moteur décale bien la boucle (`setSlotOffset`, RVM:4405-4406). La branche « juste avant le changement de partie » a le même oubli (`before.second + pos`, lu, non joué).
- Acceptation : Ce que j'enregistre pendant le morceau s'écrit dans la mesure de la boucle que j'entends, même dans une partie qui reprend au milieu.
- Tests rouges : `Cherche18RythmePriseApresCoupeTest#aNotePlayedOverTheFillIsWrittenInTheBarHeard`, `#aNotePlayedOverTheAssistantsSongIsWrittenInTheBarHeard`, `#aPadHitInAPartThatCarriesOnIsWrittenInTheBarHeard` (témoin : `#control_aNotePlayedBeforeTheFillIsWrittenInTheBarHeard`)

### C18-rythme-451 (détail) Un tempo essayé puis remis comme avant laisse une annulation vide
- Écran : Feuille du tempo.
- Gestes : Poser une frappe ; ouvrir la feuille du tempo à 120, + puis −, fermer ; ↶.
- Vu : ↶ ne change rien (en Mode simple, il dit pourtant « Annulé : la dernière action ») : il faut un second ↶ pour retirer la frappe.
- Cause : `setSheetTempo` (`rhythm/RhythmViewModel.kt:11156-11161`) : le premier changement fait l'étape, les suivants s'y joignent par `editQuietly`, qui ne retire pas l'étape quand le projet redevient celui d'avant.
- Acceptation : Si je remets le tempo comme avant dans la feuille, ↶ annule mon geste d'avant.
- Test rouge : `Cherche18RythmeFeuilleTempoTest#aTempoTriedThenPutBackLeavesNothingToUndo` (témoin : `#control_aTempoChangedInTheSheetIsOneUndo`)

### C18-rythme-452 (gêne) Allonger la batterie, les notes ou la 303 de la partie qui joue : le morceau passe à la suite à l'ancienne longueur
- Écran : Rythme, Instruments ou Acide, longueur en mesures ; le morceau joue, « rester sur ma partie ».
- Gestes : Morceau A, B, A, B (une mesure chacune), ▶, « rester sur ma partie », A à l'écran ; pendant la première mesure, passer la batterie (ou les notes, ou la 303) de 1 à 2 mesures. (Avec « suivre le morceau », la retouche allume « ⟳ Partie » : pas de défaut.)
- Vu : La frise montre A sur deux mesures, mais B arrive au bout d'une seule. À la partie d'après, la place dans le morceau saute d'une mesure (mesure 4 affichée à la troisième).
- Cause : `setDrumBars` (`rhythm/RhythmViewModel.kt:10922`), `setNoteClipSteps` (:8278) et `setAcidBars` (:10376) n'envoient que le motif ; la fin de la partie, armée avant sur l'ancienne longueur (`stageSongPart`, :4436), n'est pas renvoyée, alors que `setSongRepeats` le fait. Mêmes fonctions que 368 (la voix pas déplacée) et 319 (une seule lecture) : à réparer ensemble, au point commun.
- Acceptation : Quand j'allonge la partie que j'entends, elle se joue en entier avant la suivante.
- Tests rouges : `Cherche18RythmePlacePerdueTest#aPartMadeLongerWhileItPlaysIsHeardWhole`, `#aPartMadeLongerByItsNotesWhileItPlaysIsHeardWhole`, `#aPartMadeLongerByIts303WhileItPlaysIsHeardWhole` (témoin : `#control_aPartRepeatedWhileItPlaysIsHeardWhole`)

### C18-rythme-453 (gêne) « Sur toute la partie » : la courbe repart du début à la mesure du fill, ou après une coupe en cours de boucle
- Écran : Mixage, « Automatiser », courbe « Sur toute la partie » ; Morceau, « Fill à la fin » ou « Couper la partie ».
- Gestes : Un morceau, une partie jouée une fois : batterie d'une mesure, mélodie de 4. Une courbe de volume passée en « Boucle » (elle s'ouvre sur « Morceau »), puis « Sur toute la partie · 4 mes. », qui se ferme à la mesure 4. « Fill à la fin » sur la partie, puis ▶. Même chose en coupant à la mesure 4 une partie à longueur propre (une partie ordinaire ne se coupe qu'entre deux passages, sans défaut), ou dans un morceau de l'assistant coupé pour un crash (lu, non joué).
- Vu : À la mesure 4 la courbe revient à sa mesure 1 : la note, coupée avant (0,000), sonne à plein (0,108). Les notes, elles, continuent bien où elles en étaient.
- Cause : `Engine::applyAutomation` (`engine/src/main/cpp/core/Engine.cpp`, vers :1453) lit une courbe à longueur propre sur le pas compté depuis le début de la partie (`local`, :934) ; `swapScene` (:1203) remet ce compte à zéro et seules les pistes reçoivent leur décalage (`SetSlotOffset`, envoyé par RVM:4406). `docs/DECISIONS.md` (Phase 31, « Couper la partie ») : « Le morceau dure et sonne pareil, les courbes et les prises restent où elles sont. » `docs/DECISIONS.md:688` dit « comptée depuis le début de la partie » sans prévoir la coupe. RVM:6505, `A/ui/AppRoot.kt:3849` et `A/mixer/AutomateSheet.kt:56` lisent le même compte : à changer avec le moteur.
- Acceptation : Quand j'ajoute un fill ou que je coupe une partie, sa courbe continue où elle en était : le morceau sonne pareil.
- Test rouge : `engine/host-tests/cherche18_rythme_courbe_coupee_main.cpp`, `aCurveOfThePartsLengthCarriesOnOverTheCut` (témoins verts : `control_aCurveOfThePartsLengthInAWholePart`, `control_aCurveOfTheDrumsLoopInACutPart` ; même commande que le défaut 377). Si la réparation ajoute une commande au moteur, le programme doit l'envoyer avec les décalages de pistes.

### C18-rythme-454 (gêne) « Fill à la fin » : les courbes des autres pistes repartent à la mesure 1 pendant le fill
- Écran : Morceau, partie, « Fill à la fin » ; batterie de plusieurs mesures.
- Gestes : Batterie de 4 mesures, une courbe de volume de la mélodie passée en « Boucle » (elle s'ouvre sur « Morceau »), à sa longueur d'origine, celle de la batterie, qui se ferme à la mesure 4. « Fill à la fin », puis ▶.
- Vu : Pendant le fill la mélodie revient à plein (0,108) au lieu de rester fermée (0,000). La même coupe sans fill est juste.
- Cause : `fillAtEnd` (`PM/PartIntents.kt`, vers :232) donne à la batterie une scène d'une mesure, sans décalage ; le moteur lit toute courbe « Boucle » sur le pas de la batterie (`patternStep`, `Engine.cpp:965-971`), y compris celles des autres pistes. Voisin de 453 (même endroit, autre compteur). « Par partie » lit le même pas (lu, non joué).
- Acceptation : Quand j'ajoute un fill à la fin d'une partie, les courbes des autres pistes continuent où elles en étaient.
- Test rouge : `engine/host-tests/cherche18_rythme_courbe_coupee_main.cpp`, `aMelodysCurveCarriesOnOverTheFill` (témoins verts : `control_aCurveOfTheDrumsLoopInAWholePart`, `control_aCurveOfTheDrumsLoopInACutPart`).

### C18-rythme-455 (gêne) Acide : pendant un fill ou après une coupe, « Suivre » montre la mauvaise mesure
- Écran : Sons › Acide, ligne de plusieurs mesures, « Suivre » allumé ; le morceau joue.
- Gestes : Partie de 4 mesures, 303 de 4 mesures, « Fill à la fin », puis ▶ et regarder l'Acide à la mesure 4.
- Vu : On entend la mesure 4 ; la page allumée et le pas éclairé sont ceux de la mesure 1. Un pas touché à ce moment, ou « Copier → », change la mauvaise mesure.
- Cause : `A/ui/AppRoot.kt:3575` donne à l'écran `live.absoluteStep`, compté depuis le début de la partie, sans le départ de la piste dans sa boucle (`SongPart.from`) ; `A/acid/AcidScreen.kt:198-204` en tire la page. La page Live, elle, retire le départ de chaque piste (`PM/Live.kt:147`). Même famille que 450 (la prise écrite dans la mauvaise mesure).
- Acceptation : Pendant que le morceau joue, l'Acide montre la mesure que j'entends, aussi après une coupe ou un fill.
- Test rouge : `Cherche18RythmePageEntendueTest#overTheFillThe303ShowsTheBarHeard` (témoin vert : `#control_beforeTheFillThe303ShowsTheBarHeard`)

### C18-rythme-456 (gêne) Piste audio : « Où elle joue » changé pendant le morceau n'arrive pas à la partie suivante
- Écran : Pistes audio, « Où elle joue » ; le morceau joue.
- Gestes : Morceau A puis B, une voix sur « Toutes les parties », ▶. Pendant A, toucher « La partie A ». Ou l'inverse : de « La partie A » à « Toutes les parties ».
- Vu : L'écran dit que la voix ne joue que dans A, et elle sonne dans tout B ; à l'inverse, elle manque dans B. C'est juste au tour suivant.
- Cause : `editAudio` (RVM:2132) appelle `pushAudio` (RVM:2013), qui n'écrit que la partie qui joue ; la suivante, déjà envoyée (`stageSongPart`, RVM:4436), n'est pas renvoyée, alors que `setPartScene` le fait. Même famille que 140, 141 et 262. Passent par le même `editAudio`, à vérifier en réparant : durée de la boucle, « une fois par partie », « Tout le morceau ».
- Acceptation : Quand je change où joue une voix pendant le morceau, la partie suivante en tient compte.
- Tests rouges : `Cherche18RythmeSuiteArmeeTest#aVoiceKeptToTheFirstPartIsSilentInTheNext`, `#aVoiceGivenToEveryPartIsHeardInTheNext` (témoin vert : `#control_aNextPartChangedTakesTheVoiceAlong`)

### C18-rythme-457 (détail) Effet, « Joue dans » changé pendant le morceau : faux dans la suivante quand elle emprunte la piste
- Écran : Mixage, effet de la batterie, « Joue dans » ; le morceau joue.
- Gestes : Morceau A puis B, B jouant la batterie de A, une distorsion sur la batterie, ▶. Pendant A, régler l'effet sur A seulement.
- Vu : B joue la batterie de A, mais sans son effet. Après ■ ▶, l'effet y est.
- Cause : `pushInsertScenes` (RVM:9190-9193) prend la scène de la partie suivante (`pending`) ; `pushPart` (RVM:4389-4430) prend celle que la piste y joue vraiment (`sceneFor`).
- Acceptation : L'effet d'une batterie empruntée s'entend dans la partie suivante comme il s'entendra au prochain ▶.
- Test rouge : `Cherche18RythmeSuiteArmeeTest#anEffectOfThePartWhoseDrumsAreBorrowedIsHeardInTheNext` (témoin vert : `#control_anEffectOfTheFirstPartIsOffOverTheNextPartsOwnDrums`)

### C18-rythme-458 (gêne) « Ma mélodie » enregistrée pendant le morceau : la partie suivante joue sans elle
- Écran : Mode simple, Clavier, « ● Enregistrer ma mélodie » ; le morceau joue.
- Gestes : Morceau A puis B, « Ma mélodie » vide de 4 mesures, ▶. Enregistrer quelques notes pendant A, lâcher la touche et arrêter la prise avant B.
- Vu : Le morceau donne bien la mélodie à B, mais B passe sans elle cette fois-ci.
- Cause : `spreadMelody` (RVM:9533-9540) change les autres parties et n'envoie que celle qui joue ; la suivante, déjà envoyée, n'est pas renvoyée. Même famille que 456.
- Acceptation : Une mélodie enregistrée pendant A s'entend dès B quand le morceau l'y met.
- Test rouge : `Cherche18RythmeSuiteArmeeTest#aMelodyRecordedInTheFirstPartIsHeardInTheNext`, `#aMelodyRecordedWhileStayingOnThePartIsHeardInTheNext` (le renvoi de la suite se voit au témoin `Cherche18RythmeParcoursTest#control_aNextPartChangedReachesTheEngine`)

### C18-rythme-459 (gêne) une piste gelée n'est pas dite périmée quand le kick qui la fait pomper change
- Écran : Mode Pro, menu d'une piste gelée ; Rythme, grille du kick
- Gestes : Projet neuf en Mode Pro (les instruments baissent sous le pad 1 dès l'origine) : une basse et un kick, un morceau, menu de la piste › « Geler la piste ». Déplacer, ajouter ou retirer des kicks (ou laisser le Guide régler la baisse de la musique sous le kick). ▶, puis ouvrir le menu de la piste gelée.
- Vu : La basse gelée garde ses creux aux anciens kicks et reste pleine sous les nouveaux (lu, non rendu). Le menu dit « Dégeler » sans prévenir que le morceau a changé depuis le gel.
- Cause : `Freeze.signature` (PM/Freeze.kt:42-55) ne regarde ni les coups du pad qui commande la baisse, ni la baisse elle-même (`mixer.musicBus`, `heardSidechainKey`, PM/Project.kt:815), alors que le gel rend la piste avec elle (RVM:11682, puis `pushSidechain`, RVM:9136-9145). Une « Pompe » posée sur la piste et réglée sur « Grosse caisse » suit aussi les coups du pad 1 (`Engine.cpp:981-984`) : même oubli (lu, non joué). Même fonction que 323 (longueur des parties) : à réparer ensemble, sans périmer une piste gelée qui ne baisse pas.
- Acceptation : Si je déplace le kick qui fait baisser ma piste gelée, elle me dit que le morceau a changé depuis le gel.
- Tests rouges : `Cherche18RythmeGelRafaleTest#aFrozenTrackIsSaidStaleWhenTheKickItDucksUnderMoved`, `#aFrozenTrackIsSaidStaleWhenTheDuckingChanged` (témoin vert : `#control_aFrozenTrackThatDoesNotDuckStaysUpToDate`)

### C18-rythme-460 (gêne) « Tout le temps en ×2 » sur un coup accordé ajoute des coups à la note de base
- Écran : Mode Pro, Rythme, appui long sur un coup, « Tout le temps en ×2 (rafale de 1/32) »
- Gestes : Un pad qui a son propre son (importé, enregistré ou généré) : outil « Hauteur », mettre le premier coup d'un temps à +5. Garder le doigt dessus, toucher « Tout le temps en ×2 (rafale de 1/32) ».
- Vu : Le coup tenu garde +5, les trois ajoutés sont à la hauteur de base : le son joue +5 puis tombe à sa note de base. Le placement gauche-droite du coup se perd de même.
- Cause : `DrumPattern.burst` (PM/Project.kt:374-383) : les coups ajoutés naissent de `Hit(velocity)`, ils ne prennent que la force du coup tenu ; `withRoll` et `withSpread` partent de `hit.copy(…)` et gardent tout.
- Acceptation : Une rafale garde la note et la place du coup que je tiens.
- Tests rouges : `Cherche18RythmeGelRafaleTest#aBurstKeepsTheNoteOfTheHitHeld`, `#aBurstKeepsThePlaceOfTheHitHeld` (témoin vert : `#control_aRollOnOneHitKeepsItsNote`)

### C18-rythme-461 (gêne) un son choisi dans le sélecteur du téléphone va sur le pad 1 si Android a fermé l'appli entre-temps
- Écran : Mode Pro, Rythme, carte « Son du pad », « Importer » (et « Dossier », « .zip ») ; Clavier, « Importer des notes » › « Un son », et « Un fichier » (son de la piste)
- Gestes : Mode Pro, pad 6 touché, « Importer » : le sélecteur de fichiers s'ouvre. Android ferme Pocket Studio derrière (mémoire basse). Choisir un fichier.
- Vu : Le fichier devient le son du pad 1 (le kick), le pad 6 ne change pas, rien ne le dit. Un dossier ou un .zip se poserait à partir du pad 1 ; un enregistrement changé en notes ou un son de piste irait sur la première piste (lu, non joué).
- Cause : `A/ui/AppRoot.kt:1504-1515` et `:1546-1551` : les retours du sélecteur ne portent pas leur cible ; elle est lue au retour (`selectedPad`, RVM:8752 ; `track`, RVM:8221), et repart au premier (RVM:524, :1121). Les sélecteurs voisins gardent la leur (`liveImportPad`, `audioImportTrack`, `rememberSaveable`). Même racine que 232 (la feuille du pad), autre chemin ; 65 et S20 lisent aussi la cible au retour (piste changée pendant l'attente) : à réparer ensemble.
- Acceptation : Un fichier choisi pour le pad 6 va sur le pad 6, même si Android a fermé l'appli pendant que je choisissais.
- Test rouge : `Cherche18RythmeFichierChoisiTest#aFileChosenForAPadGoesToItAfterAndroidClosedTheApp` (témoin vert : `#control_aFileChosenForAPadGoesToIt`)

### C18-rythme-462 (gêne) écouter une démo fait sortir le prochain export avec la boucle « Calé au tempo » hors du tempo
- Écran : « Nouveau projet », groupe « Démo » (pas la démo d'un style), ou « ▶ Écouter un exemple » d'un « ? », puis « Partager »
- Gestes : Une boucle sur un pad, « Calé au tempo ». Écouter une démo, revenir, partager le morceau sans autre geste (ni ▶ du morceau, ni sortie de l'appli).
- Vu : Le fichier exporté joue la boucle à sa vitesse d'origine, décalée du reste ; le téléphone, lui, la garde calée tant que rien n'est renvoyé au moteur. Un ▶ du morceau avant l'export refait la copie, et l'export suivant est juste (lu). Rien ne le dit.
- Cause : `A/ui/AppRoot.kt:495` (et `A/learn/LearnLayer.kt:53` pour « ▶ Écouter un exemple ») : la démo est décrite à son moteur privé par `rhythmVm.syncEngine(p)`, donc par `pushPads` (RVM:8303-8308), sans garde de capture : `PadSamples.pushPads` (`A/rhythm/PadSamples.kt:153-172`) oublie `lastFitted` et ferme les copies étirées du projet ouvert. `awaitSoundsLoaded` (RVM:12204-12215) n'attend qu'un étirement déjà en cours, et n'en relance aucun : `describeInto` (RVM:12055) envoie le son brut. Même famille que 251 et 252 (la démo abîme le projet ouvert), autre cause.
- Acceptation : Après avoir écouté une démo, mon export garde ma boucle calée au tempo.
- Test rouge : `Cherche18RythmeDemoCaleeTest#aDemoListenedToKeepsThePadFittedInTheNextExport` (témoin vert : `#control_withoutADemoTheExportHasTheFittedPad`)

### C18-rythme-463 (détail) « ce pad repart tous les 1 pas »
- Écran : Rythme, un pad, « Ce pad boucle sur »
- Gestes : « Tous les pads » éteint (en Simple : seulement si le pad a déjà sa propre boucle), « − » jusqu'à 1 pas.
- Vu : « Polyrythme : ce pad repart tous les 1 pas, les autres tous les 16. »
- Cause : `A/rhythm/RhythmScreen.kt:1353` : phrase sans singulier, alors que « − » descend à 1 (`:1346`, `withLaneLength`, `PM/Project.kt:408-411`). `CountWordsTest` (liste `never1`) dispense cette phrase à tort : la réparation retire aussi cette entrée.
- Acceptation : À 1 pas, la phrase est en bon français (« repart à chaque pas »).
- Test rouge : `Cherche18RythmeUnPasTest#aPadThatLoopsOnOneStepIsSaidInCorrectFrench` (témoin vert : `#control_aPadThatLoopsOnThreeStepsSaysSo`)

### C18-rythme-464 (gêne) visé « Streaming », le morceau démarre au volume trouvé pour « Auto », bien plus fort, puis baisse pendant dix secondes
- Écran : « Volume visé » (Mix, master ou « Partager »), puis ▶ du morceau
- Gestes : Ouvrir un morceau d'un style (fait par l'assistant), attendre quelques secondes, choisir « Streaming » (ou « Apple Music », « Libre ») avant la première écoute, puis ▶ le morceau.
- Vu : Le morceau part bien plus fort que demandé et baisse à vue d'oreille. Mesuré dans le moteur sur une boucle : −7,7 LUFS pendant 4 s au lieu de −14, arrivé vers 10 s ; sur un moteur neuf sans ce gain, −11,3 puis −14 dès 6 s. Le fichier exporté est juste.
- Cause : `playSongFrom` (RVM:4305-4308) donne `liveDriveDb` dès que `liveDrivePlayedKey != liveDriveKey`, sans regarder si la cible a changé. L'estimation pour une cible « tout le morceau » ne rend pas de `loudLufs`, sort (RVM:12319) et laisse l'ancien gain. Le moteur l'applique tel quel (`MasterChain.cpp:185-200`) et ne redescend que de 1 dB/s après 3 s (`:514-523`). L'export, lui, vérifie `loudLufs` (RVM:12575-12579). Si « Auto » était déjà actif dans le moteur, choisir « Streaming » avait pourtant baissé le gain (`:135-155`) : c'est ▶ qui remet l'ancien. Voisin : 396 (kit absent de la clé), autre cause.
- Acceptation : Quand je choisis « Streaming », le morceau démarre au volume de « Streaming », jamais à celui d'« Auto ».
- Tests rouges : `Cherche18RythmeVolumeViseTest#aSongAimedAtStreamingDoesNotStartWithTheGainOfAuto` (témoin vert : `#control_aSongLeftOnAutoStartsWithTheGainFoundForIt`) ; mesure : `engine/host-tests/cherche18_rythme_volume_main.cpp`

### C18-rythme-465 (grave) « Piste par piste » : l’instrument changé pendant l’export sort en son de secours dans son fichier, et l’appli dit que tout va bien
- Écran : Export « Piste par piste » ; Instruments
- Gestes : Une piste joue un instrument échantillonné (piano). Lancer l’export « Piste par piste » ; pendant les premiers fichiers, choisir un autre instrument sur cette piste.
- Vu : Le fichier de cette piste est joué par le petit synthé de secours, ni l’ancien ni le nouvel instrument ; l’export finit normalement, sans rien signaler.
- Cause : `RhythmViewModel.kt:3358-3361` (`releaseUnusedMulti`) ferme la banque sans regarder si un export tourne, alors que son jumeau des sons GM (`:7643-7645`) s’arrête dans ce cas ; le fichier suivant se décrit de nouveau (`:12508`), `pushMultiSound` (`:3254`) ne trouve plus la banque et vide l’instrument (`:3264`). Même famille que 220 (`padSamples.prune`) : à réparer avec lui.
- Acceptation : Quand je change un instrument pendant l’export, chaque fichier garde le son que la piste avait au départ.
- Test rouge : `Cherche18RythmePendantLeRenduTest#theTracksFileHasItsInstrumentWhenAnotherIsChosenMeanwhile` ; témoin vert : `control_theTracksFileHasItsInstrument`

### C18-rythme-466 (gêne) Une piste ajoutée pendant le gel d’une piste supprimée naît gelée, avec le son de l’ancienne
- Écran : Mode Pro, Instruments : menu de la piste (« Geler », « Supprimer »), « Ajouter une piste »
- Gestes : Geler la piste 2 ; pendant « Gel de la piste… », la supprimer, puis ajouter une piste.
- Vu : La piste neuve et vide porte ❄ et joue le son de la piste supprimée.
- Cause : `RhythmViewModel.kt:11725` (`freezeTrack`) retrouve sa piste par son numéro, que `Tracks.kt:131-132` redonne à la piste neuve ; `Freeze.frozen` (`Freeze.kt:63-78`) vérifie seulement que le numéro existe ; `removeTrack` (`:1264`) n’arrête pas le gel en cours, et `TrackBar.kt:248-266` ne grise que « Geler ». `docs/REVIEW.md:841` (M1) n’a traité que le gel déjà fini.
- Acceptation : Quand je supprime une piste pendant son gel, la piste que j’ajoute ensuite est vide et n’est pas gelée.
- Test rouge : `Cherche18RythmePendantLeRenduTest#aNewTrackIsNotFrozenInPlaceOfTheDeletedOne` ; témoin vert : `control_theTrackIsFrozen`

### C18-rythme-467 (gêne) « Tous les pads servent déjà : vide un pad dans Batterie » : faux quand les pads 1 à 8 sont libres, et suivre le conseil sur l’un d’eux ne débloque rien
- Écran : Remix, « Mettre la voix sur les pads » ; tableau des pistes de Remix, « Découper la voix en phrases »
- Gestes : Les pads 9 à 16 servent, les pads 1 à 8 sont vides ; couper une voix. Vider un pad 1 à 8 comme demandé, recommencer.
- Vu : Le même refus revient. « Effacer » d’un pad 9 à 16 ne suffit pas non plus s’il a son propre son, une 808 ou des coups dans une autre partie : il n’enlève que les coups de la partie montrée (lu).
- Cause : `RemixVoice.kt:16-20` (`padIsFree`, `SPARE_FROM = 8`) ne regarde que les pads 9 à 16. Protéger les pads 1 à 8 est choisi (`docs/DECISIONS.md:1214`) ; la phrase, elle, ne le dit pas : `RhythmViewModel.kt:7074-7082` (`splitVoice`), et au tableau « Tous les pads ont déjà un son : vide un pad dans… » (`StemBoardRouter.kt:661-664`). « Effacer » : `RhythmViewModel.kt:11090-11096`. Voisin de T15-R5 (REP-T17-REMIX), même `padIsFree` : à réparer ensemble.
- Acceptation : Quand je fais ce que le message demande, la voix se coupe.
- Tests rouges : 
  - `Cherche18RythmePadsPrisTest#padsOneToEightEmptyAreNotSaidAllTaken`
  - `Cherche18RythmePadsPrisTest#aPadEmptiedAsSaidLiftsTheRefusal`
  - témoin vert : `control_aSparePadWithNeitherStepNorSoundLiftsTheRefusal`

### C18-rythme-468 (détail) « La prise s’est arrêtée toute seule… Elle est gardée. » alors qu’aucune prise n’est gardée (micro muet)
- Écran : Enregistrement au micro, durée maximale atteinte
- Gestes : Enregistrer avec un micro qui n’entend rien jusqu’à la durée maximale.
- Vu : L’appli dit que la prise est gardée, puis que le micro n’a rien entendu ; aucune prise n’est là. Même phrase avant une prise perdue, ratée ou trop courte (lu, non joué).
- Cause : `RhythmViewModel.kt:2647-2651` parle avant de savoir ; la prise est jugée après (`:2745-2756`).
- Acceptation : Quand une prise s’arrête toute seule, l’appli ne dit « gardée » que si la prise est là.
- Test rouge : `Cherche18RythmePriseGardeeTest#aFullTakeWithNothingOnItIsNotSaidKept` ; témoin vert : `control_aFullTakeIsKeptAndSaidSo`

### C18-rythme-469 (gêne) Une piste coupée ou rallumée dans la partie qu’on entend : la retouche suivante fait le contraire de la frise
- Écran : Morceau (frise, pistes de la partie) ; Rythme
- Gestes : Le morceau joue sa première partie, « rester sur ma partie » allumé (Pro). a) Couper la batterie dans cette partie, puis ajouter un coup. b) Batterie coupée d’avance dans cette partie : la rallumer pendant la lecture, puis ajouter un coup.
- Vu : a) Le coup s’entend alors que la batterie est montrée coupée. b) Le coup est à l’écran et ne s’entend pas. Sans « rester sur ma partie », b) arrive aussi, au moins jusqu’au prochain passage de la partie.
- Cause : `RhythmViewModel.kt:3862-3872` (`togglePartTrack`) envoie la partie mais ne refait pas `_liveGrid`, rebâti seulement au changement de partie (`:4502`) ou à ▶ (`:10667`) ; `waitsFor` (`:4627-4631`), que `pushHit` consulte (`:11377`), décide donc sur l’ancien état. Notes et ligne acide passent par la même garde (lu, non joué). a) est noté « Restant » dans `docs/REVIEW.md:177` et `:384`, sans être entré dans un plan ni un lot ; b) est neuf.
- Acceptation : Quand je coupe ou rallume une piste dans la partie qui joue, ce que j’y ajoute ensuite s’entend si la piste est allumée, et pas si elle est coupée.
- Tests rouges : 
  - `Cherche18RythmeCouperPuisEditerTest#drumsMutedInThePartHeardStaySilentWhenAHitIsAdded`
  - `Cherche18RythmeCouperPuisEditerTest#drumsTurnedOnInThePartHeardPlayTheHitAdded`
  - `Cherche18RythmeCouperPuisEditerTest#drumsTurnedOnInThePartHeardPlayTheHitAddedAtOnceWhenTheScreensFollow`
  - témoins verts : les trois `control_` du même fichier

### C18-rythme-470 (gêne) Une voix « une fois par partie » garde l’ancienne longueur de la partie qu’on allonge : elle revient au milieu
- Écran : Rythme ou Instruments, longueur en mesures ; piste audio
- Gestes : Arrêté, une partie d’une mesure avec une voix réglée sur « une fois par partie » ; passer la batterie, les notes ou la ligne acide à 4 mesures ; ▶ la partie seule.
- Vu : À la première lecture, la voix revient à chaque mesure au lieu de toutes les 4. ■ puis ▶ le répare (lu : `toggleTransport`, `syncEngine`, `pushAudio`), retoucher la voix aussi.
- Cause : La longueur du retour vient de `engineLoopSteps` dans `pushAudio` (`RhythmViewModel.kt:2013`), que `setDrumBars` (`:10922`), `setNoteClipSteps` (`:8278`) et `setAcidBars` (`:10376-10380`) n’appellent pas. Mêmes fonctions que 368 (voix « Tout le morceau », en lecture), autre geste : à réparer ensemble.
- Acceptation : Quand j’allonge ma partie, la voix qui joue une fois revient avec la partie, pas avant.
- Tests rouges : 
  - `Cherche18RythmeVoixUneFoisTest#aVoicePlayedOnceComesBackWithItsPartWhenTheDrumsGrow`
  - `Cherche18RythmeVoixUneFoisTest#aVoicePlayedOnceComesBackWithItsPartWhenTheNotesGrow`
  - `Cherche18RythmeVoixUneFoisTest#aVoicePlayedOnceComesBackWithItsPartWhenTheAcidLineGrows`
  - témoin vert : `control_setAfterThePartGrewItComesBackWithIt`

### C18-rythme-471 (gêne) Ajouter une courbe ou une piste pendant le morceau : la partie suivante perd ses courbes
- Écran : Mode Pro, « Courbes » (« Automatiser un réglage »), et « Ajouter une piste » ; le morceau joue, « rester sur ma partie », écran sur A. Pour une courbe, aussi quand les écrans suivent le morceau (lu).
- Gestes : Morceau A puis B, une courbe « Par partie » différente dans A et B, ▶. Pendant A, ajouter une autre courbe, ou une piste. Ou : une piste coupée dans A, allumée dans B, avec une courbe « Boucle » ; pendant A, ajouter une autre courbe.
- Vu : B joue avec la courbe de A au lieu de la sienne (0,2 au lieu de 0,9) pendant tout son tour ; juste au tour suivant (lu). Dans le second cas, la piste arrive dans B sans sa courbe, et ne la retrouve pas aux tours suivants : la partie n’envoie que les courbes « Par partie » ; ■ puis ▶ le répare (lu).
- Cause : `pushAutomation` (`RhythmViewModel.kt:6332-6347`) renvoie la cible de toutes les courbes ; or `SetAutomationTarget` (`engine/src/main/cpp/core/Engine.cpp:564-579`) efface les points de la courbe et ceux préparés pour la partie suivante (`hasStaged = false`), et l’échange (`Engine.cpp:1198-1202`) garde alors ceux de A. La partie qui attend n’est pas renvoyée ; et une piste coupée est sautée (`?: continue`, « keeps what it had ») alors que ses points viennent d’être effacés. Même oubli que 141, 262, 456 et 458, autre fonction.
- Acceptation : Quand j’ajoute une courbe ou une piste pendant une partie, la partie suivante garde ses propres courbes.
- Test rouge : `Cherche18RythmeSuiteOublieeTest#aCurveAddedLeavesTheNextPartItsOwnCurve`, `#aTrackAddedLeavesTheNextPartItsOwnCurve`, `#aCurveAddedKeepsTheCurveOfATrackSilentFirst` ; témoins verts : `#control_theNextPartHasItsOwnCurve`, `#control_theCurveOfATrackSilentFirstIsThereForTheNextPart`.

### C18-rythme-472 (gêne) « Dupliquer la piste » pendant le morceau : la copie se tait dans la partie suivante
- Écran : Mode Pro, Synthé, menu d’une piste, « Dupliquer » ; le morceau joue, « rester sur ma partie », écran sur A.
- Gestes : Morceau A puis B, une piste écrite dans les deux, ▶. Pendant A, « Dupliquer ».
- Vu : La copie a bien ses notes dans B à l’écran, mais B passe sans elle, répétitions comprises ; elle revient au tour suivant (lu).
- Cause : `duplicateTrack` (`RhythmViewModel.kt:1250-1261`) appelle `pushTracks` et `pushMixer`, jamais la partie qui attend, déjà envoyée (`stageSongPart`). Miroir de 141 ; autre cause que 97.
- Acceptation : Une piste dupliquée pendant A s’entend dès B, comme l’original.
- Test rouge : `Cherche18RythmeSuiteOublieeTest#aTrackDuplicatedPlaysInTheNextPartToo` ; témoin vert : `#control_theNextPartHasTheNoteOfTheFirstTrack`.

## Soupçons (lus dans le code, jamais joués : non comptés comme défauts)

RVM = `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt`.

- S01. « Fait : … · Annuler » peut rester après une modification qui ne touche pas la page visée (import MIDI, feuille dans sa propre fenêtre) ; reste du défaut 04, retiré.
- S02. Un kit de pack qui ne remplit pas tous les pads laisse les voix de studio du kit d'avant sur les pads vides (`putKit`, RVM:7892).
- S04. Live : deux cases enregistrées au micro coup sur coup, la seconde ne s'arrête plus (RVM:5768-5784, `cellMic = null`).
- S06. Un clip à 512 notes perd sa dernière note sur une prise (même cause que 39).
- S08. « Tous les pads » : une case au-delà de la boucle de la batterie reste touchable (`RhythmScreen.kt:1988`) ; le reste de ce soupçon est devenu le défaut 86.
- S09. Un message technique brut peut s'afficher quand un kit refuse de s'ouvrir (`loadKit` RVM:7737, `loadPackKit` RVM:8013).
- S10. Manque de mémoire non rattrapé dans `loadKit`, `loadPackKit` et `importPack` : l'appli se fermerait.
- S11. `importSample` ne regarde pas si un autre son se prépare déjà ; `loadKit` ne regarde pas si on enregistre.
- S12. « Découper » un pad dont le son n'est pas chargé n'ouvre rien et ne dit rien (`openSlicer`).
- S13. Changer de banque pendant qu'un kit se charge pourrait fermer la banque en usage (`releaseUnusedFonts`, RVM:7643).
- S14. Changer la sensibilité de la découpe efface les coupes posées à la main, sans retour.
- S15. « Vider · Mesure N » change de mesure sous le doigt quand la grille suit la musique (`RhythmScreen.kt`, vers 1270).
- S16. Figer une piste peut finir sans figer et sans rien dire (RVM, vers 11680, `?: q`).
- S19. Une prise Live sans aucune partie écrite peut laisser des notes très douces sans étape d'annulation (`finishPerformance`).
- S20. « Importer des notes » tombe sur une autre piste si on en change pendant le choix du fichier (même famille que 65).
- S21. « Notes depuis le son » écrit sa mélodie dans la partie et la piste montrées à l'arrivée, pas dans celles du départ (`RhythmViewModel.kt:8210`, même famille que 212) : la reconnaissance ne tourne pas sur machine, donc pas joué.
- S22. « Calé au tempo : 4 temps » reste affiché quand le calage d'un son trop court a échoué (seul le journal le dit : RVM:8303-8324, texte `RhythmScreen.kt:1722-1739`) : la bibliothèque de calage n'est pas sur machine, la durée limite n'est pas mesurée.
- S23. Mode simple : un volume qui suit une courbe dessinée en Pro revient tout seul à la courbe, et « ↺ Tout à zéro » n'y change rien ; rien ne le dit (`mixer/SimpleMix.kt` ne parle pas des courbes). À voir avec 297.
- S24. Un instrument téléchargé mis à jour pendant qu'une piste le joue garderait ses anciens sons jusqu'à la réouverture du projet (`loadMultiBanks`, RVM:3297-3361 : un pack déjà en mémoire n'est jamais relu). Pas atteignable aujourd'hui : tous les instruments du dépôt sont en version 1.
- S25. Clavier : pendant « Écoute des notes… » (un son long), un fichier MIDI importé depuis la page MIDI efface la progression ; l’écoute continue sans se montrer, puis ses notes remplacent celles de la piste (`rhythm/RhythmViewModel.kt:12801-12826` écrit `_transcription`, l’état de l’écoute). Pas de preuve : le décodage ne se retient pas sur la JVM.
- S26. Clavier, « Sample » : un second fichier importé pendant que le premier se prépare est ignoré sans un mot (`rhythm/RhythmViewModel.kt:3185-3198` ne regarde pas la réponse de `useAsTrackSound`). Pas de preuve : fenêtre d’une seconde ou deux, non mesurée.
- S28. Même double compte de la tonique que 352 dans `vocalNotes` (`PM/StarterWizard.kt:1371-1372`) : la « quinte » de la voix (dnb, jump up, phonk, en Fa) est la tonique à l’octave ; reste dans la gamme, à corriger avec 352 et 353.
- S29. Même compte que 455 à deux autres endroits : la ligne de lecture des Notes (`A/ui/AppRoot.kt:3661`, `A/synth/PianoRoll.kt:1557`) et la case éclairée d’un pad à boucle propre (`A/rhythm/RhythmScreen.kt:785`), fausses après une coupe en cours de boucle ; pendant un fill, la ligne des Notes est fausse aussi, et la case du pad s’éclaire alors que c’est la batterie du fill qu’on entend (retirer un décalage n’y suffit pas) ; dessinées, donc pas jouées en test. À réparer avec 455.

## Vu ailleurs (hors de ma zone, pour le chef)

- Live, la grille : « Copier une autre case » dans une case de la partie suivante du morceau, pendant que la précédente joue : la partie suivante joue encore l’ancienne case (prouvé rouge, `Cherche18RythmeSuiteOublieeTest#aCellCopiedIntoTheNextPartIsHeardThere`). Même fonction que C18-live-124 (`cellChanged`, `RhythmViewModel.kt:5948`), qui parle d’une case lancée : à réparer avec lui.
- Clavier MIDI (prouvé rouge ; c'est la suspicion 9 de la zone « notes ») : gamme verrouillée, la même touche hors gamme jouée sur deux canaux puis lâchée laisse une note qui sonne jusqu'à ce qu'on quitte l'écran ou l'appli ; il faut un clavier partagé sur deux canaux, ou deux claviers. Cause : `midi/MidiViewModel.kt:440-560`, `playedAs[note]` est effacé au premier lâcher ; le second lâche la touche brute (61), jamais la note jouée (60). Test : `Cherche18RythmeDeuxCanauxTest#aKeyOnTwoChannelsIsLetGoUnderTheScaleLock` (témoin : `#control_aKeyOnTwoChannelsIsLetGo`).

- « Découper la chanson » (lu, pas prouvé) : dans un projet en 3/4 ou 5/4, la coupe « Mesures », l'aimant et les longueurs affichées comptent toujours quatre temps. Cause : `remix/CutModel.kt:520`, `remix/CutScreen.kt:652` et `:841`, `SongCuts.kt:139`, qui ne reçoivent jamais le nombre de temps du projet.

- Export, vidéo (prouvé rouge) : la feuille « Vidéo » se ferme d'un glissement vers le bas pendant que la vidéo se fabrique, alors que le commentaire du code dit qu'elle doit rester. Cause : `app/src/main/java/com/pocketstudio/app/export/video/VideoSheet.kt:109-114` (`rememberModalBottomSheetState` sans `confirmValueChange`). Acceptation : « Pendant que la vidéo se fabrique, la feuille reste ; elle ne se ferme que par son bouton. » Test rouge : `Cherche18RythmeEcransTest#theVideoSheetStaysWhileTheVideoIsMade`.

- Bibliothèque, « Supprimer le pack ? » (prouvé rouge) : pour un vrai instrument, le message promet « Tes projets gardent ceux qu'ils utilisent », alors qu'un projet ne garde que le nom de l'instrument et retombe sur le synthé (`multiManifest`, RVM:3309). Cause : `app/src/main/java/com/pocketstudio/app/library/LibraryScreen.kt:547`. Acceptation : supprimer un vrai instrument dit que les pistes qui l'utilisent joueront leur synthé jusqu'au prochain téléchargement (phrase neuve à traduire dans `project-model/src/main/resources/i18n/*/home.json`). Test rouge : `Cherche18RythmeVraisInstrumentsTest#deletingAnInstrumentDoesNotPromiseThatProjectsKeepIt`.

- Pads live (prouvé rouge) : en 5/4, 6/4 ou 7/4, une prise de 16 mesures mise sur un pad est coupée à 64 temps, donc avant sa fin, sans un mot. Cause : `app/src/main/java/com/pocketstudio/app/padlive/PlayedTake.kt:226` borne à `LivePads.MAX_BEATS`, alors que la prise accepte 16 mesures (`:255`). Acceptation : ma prise s'entend jusqu'à sa dernière mesure. Test : `Cherche18RythmeLongueursTest#aLongTakeInFiveFourKeepsItsLastBarsOnItsPad`.
- Mixeur, courbes le long du morceau (lu, pas prouvé) : « 1 point par temps (¼ de mesure) » se lit aussi en 3/4 et en 5/4, où un temps n'est pas un quart de mesure. Cause : `app/src/main/java/com/pocketstudio/app/mixer/AutomationCard.kt:609` et `:618`.
- « Ma bibliothèque » (prouvé rouge) : si la liste des sons gardés est abîmée ou illisible une seule fois, l'ouverture de la bibliothèque efface aussi tous les sons gardés depuis plus d'une heure ; un son qu'aucun projet n'utilise est perdu. Perte grave, mais rare : aucun geste connu n'abîme cette liste. Cause : `project-model/src/main/kotlin/com/pocketstudio/model/MySounds.kt:179-185` (`cleanUp` prend pour orphelin tout son absent d'une liste illisible, lue comme vide), appelé avant la lecture par `app/src/main/java/com/pocketstudio/app/library/MySoundLibrary.kt:36-40`. L'atelier a eu la même faille, déjà corrigée (`docs/audits/ultra/tour-9-atelier-rangement-relecture.md:8`). Acceptation : même si ma liste est abîmée, aucun de mes sons n'est effacé du téléphone. Test rouge : `Cherche18RythmeModelMesSonsTest#aDamagedListLeavesTheSoundsOnDisk`.
- Éditeur de notes (prouvé rouge) : faire glisser une seule note change aussi ce que le doigt n'a pas touché. (a) Une note hors de la grille (jouée, humanisée), montée ou descendue tout droit, saute aussi dans le temps sur la grille (et, à la lecture du code, oublie sa place jouée). (b) Avec une gamme choisie et « Verrouiller la gamme » éteint, une note hors gamme glissée de côté change de hauteur, alors que l'écran dit « Changer de gamme ne déplace pas les notes déjà posées ». À plusieurs notes choisies, ou en mode « Sélectionner », tout reste juste. Cause : `app/src/main/java/com/pocketstudio/app/synth/PianoRoll.kt:1428-1432`, qui cale le résultat et non le mouvement (le groupe, lui, le fait bien : `:1283`). Acceptation : quand je monte une note, elle ne bouge pas dans le temps ; quand je la décale, elle garde sa hauteur. Tests rouges : `Cherche18RythmeNoteGlisseeTest#aNoteMovedStraightUpKeepsItsPlaceInTime`, `#aNoteMovedSidewaysKeepsItsPitch`.
- Mode Pro, mots : `session/TimelineScreen.kt:551` « Ouvrir dans Rythme » et `ui/AppRoot.kt:4687` « Remplis-la dans Rythme, Acide ou Synthé » emploient des noms d'écrans du Mode Pro (même famille que 288 et 289).
- `sounds/SoundBrowser.kt:137` : « télécharge d'autres packs ci-dessous » sans liste dessous (voir T17-117).
- Remix (prouvé rouge) : chanson à 85 dans un morceau à 174, « Caler au tempo » allumé : la ligne sous la chanson dit qu’elle « se cale sur le tempo », alors que l’appli l’a refusée (plus du double). Cause : `remix/RemixScreen.kt:1262` (`tempoLine`) ne regarde pas l’écart permis ; même promesse dans `SongImportSheet.kt:76`, `:170` et le message après l’import (`AppRoot.kt`, vers 1629). Acceptation : quand la chanson est trop loin du tempo pour être calée, l’appli ne dit nulle part qu’elle se cale ; elle dit qu’elle garde sa vitesse. Test : `Cherche18RythmeEchecTest#aSongTooFarFromTheTempoIsNotSaidToFollowIt`.
- Mixeur, « Ce qui joue » : une courbe tracée sur 2 mesures, la batterie ramenée à 1, est décrite « Monte de 0 % à 100 % » alors qu'on n'entend que la première moitié ; en « Une courbe par partie », des points au-delà de la boucle font décrire comme active une courbe qui ne joue pas dans cette partie. `PM/WhatActs.kt:115-128` (`shapeIn`) ne regarde pas la longueur de la boucle. Voisin de MIX-JOUE. Joué, rouge : `Cherche18RythmeModelCeQuiJoueTest#aRiseCutByAShorterLoopEndsWhereItIsHeard` et `#aPartWhosePointsAreAllPastTheLoopIsNotMoving` (témoin vert : `#control_theWholeRiseIsHeardOverTwoBars`).
- Guide, chapitre du mixage (prouvé rouge, au niveau du modèle) : le Guide oublie les mesures du morceau dès qu'on allume « ⟳ Boucler », ou qu'on regarde une partie dont la batterie ou la boucle d'un pad n'a pas la même longueur, sans que rien n'ait changé au son ; il recommence à mesurer. Cause : `project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideAnalyzer.kt:619-629` (`GuideSignatures.sound`) garde `drums.steps`, la longueur de chaque pad et `loopPart`, contre son propre commentaire (« not the scene shown »). Attendu : « Quand je regarde une autre partie ou que je la boucle, le Guide garde ses mesures tant que je n'ai rien changé au son. » Test : `project-model/src/test/kotlin/com/pocketstudio/model/Cherche18RythmeModelGuideMesureTest.kt`.
- Guide, chapitre du mixage (prouvé rouge, au niveau du modèle) : dans un morceau d'une seule partie, le Guide garde ses anciennes mesures et ses conseils après une batterie, une mélodie, une piste ajoutée ou une ligne 303 réécrite ; il ne remesure pas alors que les notes ont changé. Cause : `project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideAnalyzer.kt:619-629` (`GuideSignatures.sound`, la même fonction que le point précédent : une seule réparation) enlève les notes de la partie montrée en comptant sur `scenes`, vide quand il n'y a qu'une partie (`Scenes.kt:172-179`). Tests rouges : `Cherche18RythmeModelGuideUnePartieTest` (quatre ; témoin vert avec deux parties).
- « Ma bibliothèque », détail, voisin de C18-fichiers-31b (prouvé rouge, `Cherche18RythmeNomDansLaBibliothequeTest`, deux tests et un témoin vert) : à partir du deuxième morceau de son gardé d'une même chanson, la tuile répète le nom de la chanson (« Voix · Chanson 2 » au lieu de « Voix 2 ») ; un titre de plus d'une trentaine de lettres n'est jamais retiré. Cause : `MySounds.kt`, `shortName` n'enlève que « · chanson » en fin de nom, alors que `freeName` met le numéro après, et que `sanitized` coupe le nom à 40 lettres et l'origine à 80. Vu à `library/LibraryScreen.kt:338` et `library/MySoundsOnKeys.kt:46`.
- « Changer le son » d'un pad (lu, non joué) : « ✓ Sur le pad maintenant » se met sur le premier son du même nom (`library/LibraryScreen.kt:174-181`), frère de 183.

## Pas regardé

- Essais au hasard (gestes tirés au sort, ce que le moteur a reçu comparé à un renvoi complet ; morceau arrêté, partie en boucle, morceau qui joue ; les deux dernières passes, sur des graines neuves, sans écart) : laissés de côté pendant la lecture, la frise, les longueurs, les scènes, la mesure, annuler et refaire ; le faux moteur ne change jamais de partie, donc ce qui suit le passage est lu, pas joué ; les voix et les courbes de la partie suivante ne sont plus comparées depuis 456 et 471.
- Le vrai téléphone : latence, coupures de son, appel entrant réel, Bluetooth, clavier MIDI branché pour de bon. Tout est joué par des tests sur machine, avec un moteur de remplacement.
- L'écoute : aucun son n'a été jugé à l'oreille ; les défauts de son sont prouvés par les commandes envoyées au moteur ou par le projet écrit.
- L'appli tuée par le système pendant une écriture de fichier, hors des reprises de prise (85).
- Les traductions des textes de la zone et l'écriture de droite à gauche.
- Les chapitres du tuto qui passent par le Rythme et les Instruments.
- Les très petits et très grands écrans, et les polices agrandies (déjà dans d'autres lots).

Total : 29 graves, 294 gênes, 144 détails, 23 soupçons
