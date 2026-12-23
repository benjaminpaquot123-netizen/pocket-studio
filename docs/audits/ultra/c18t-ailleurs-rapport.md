# C18T-AILLEURS : les défauts notés en passant, vérifiés et rangés

Code testé : `eq/base-c18t` ddcdae6119ab8c917058e1a718a624fdfd34ed0f. Cette base ne contient aucune correction des lots C18T : un défaut né d'une correction (« (lot) ») n'y existe pas.
Préfixes : RVM = `A/rhythm/RhythmViewModel.kt`, A/ = `app/src/main/java/com/pocketstudio/app/`, PM/ = `project-model/src/main/kotlin/com/pocketstudio/model/`.

## Inventaire (matière brute, avant tri)

### Source 1 : TRI.md § 9, P2.10, « Vu ailleurs »
Remix
- R1 boucle qui suit le tempo dite « Enregistrée à 140… », « Refaire un passage » refusé (PM/AudioTracks.kt:218, AudioTracksScreen.kt:569)
- R2 piste séparée à 32 bouts : « Couper » actif sans effet (TimelineScreen.kt:1953-1957, StemEdits.kt:44)
- R3 bout déplacé qui cache celui de dessous (StemEdits.kt:54-61)
- R4 refaire un passage après avoir déplacé la prise : chant perdu (AudioTracksScreen.kt:718-719, AudioEdits.kt:99)
- R5 3/4 : longueurs à quatre temps (Transcription.kt:28, MidiFile.kt:329)
- R6 hors 4/4 : accords, basse et arpège (Notes.kt:230-262, RVM:8091-8112)
- R7 hors 4/4 : acide « 1 mesure » = 16 pas (RVM:10376, AcidScreen.kt:245-252)
- R8 hors 4/4 : accords du morceau (ChordTrack.kt:225)
- R9 import MIDI arrondi à 16 pas hors 4/4
- R10 acide à 32 pas hors 4/4 (Acid.kt:153, WizardAcid.kt:112)
- R11 « Garder la sélection » décale une boucle qui suit le tempo (RVM:2899-2905, AudioTracks.kt:183)
- R12 synthé : son importé posé sur la piste 2 (RVM:3184-3197, 3030)
- R13 CC 1 et CC 64 appris sans effet
- R14 « Garder dans ma bibliothèque » d'un son calé : mauvais tempo (RVM:3113-3115)
- R15 Découpe : « Grille » avant la fin de l'analyse, « Sur les pads » gris (RVM:8674-8678, 8708-8724)
- R16 « Ta boucle devient un morceau… » posé sur « Découper la chanson »
- R17 voix « une fois par partie » rejouée après la coupe d'une partie répétée (SongTimeline.kt:187-190, RVM:4406)
- R18 onde dessinée là où rien ne joue (AudioTracks.kt:343-368)
- R19 durée fausse au partage d'une boucle qui suit le tempo (AudioTracks.kt:197, 286)
- R20 Pad Live : pages B-D non recalées (RVM:11131)
- R21 import MIDI depuis la piste 2 qui remplace la piste 1 (AppRoot.kt:3720, RVM:12801-12820, MidiFile.kt:318)
- R22 transcription : plus de 16 mesures jetées sans un mot (Transcription.kt:28-29, RVM:8208-8210)
- R23 « Voix » : fichier posé sur une piste « Tout le morceau », réglages perdus (RVM:2246, 2307)
- R24 avis « les pads live de cette prise n'ont pas été gardés » remplacé (RVM:6011, 6131)
- R25 « Piste par piste » : reste des autres pistes au départ (`cherche18_remix_muet_au_depart.cpp`)
- R26 même démo ouverte deux fois = même nom

Live
- L1 envoi au-delà de la taille de la grille : deux ↶ (RVM:2349, 7344)
- L2 `setBeatsPerBar` sans `stageSongPart` (RVM:3845)
- L3 casque débranché pendant une préécoute (PcmPlayer.kt)
- L4 5, 6 ou 7 temps puis 4 raccourcit les boucles (Scenes.kt:529-575)
- L5 puce de longueur de la 303 (RVM:10377, AcidScreen.kt:247)
- L6 `keepLivePadInLibrary` garde le fichier brut (RVM:3156-3160)
- L7 « Tenir » et « Un seul à la fois » ignorés sur Live › Pads (AppRoot.kt:3159, 3194, 3389, AutoKnobsVm.kt ~358)
- L8 import MIDI et boucles propres aux pads (MidiFile.kt:345)
- L9 noms de pistes en hindi à l'export (StemExports.kt:71)
- L10 ↷ laisse les vieux messages de découpage (RVM:11276-11290)
- L11 « Mettre à jour aussi » écrase un pad qui ne contient plus le bout (CutScreen.kt:805, 825, StemBoardRouter.kt:354-355)
- L12 pages B-D jamais mises à jour et « Pad 18 » (StemBoardRouter.kt:346-347, CutScreen.kt:826, WorkshopScreen.kt:282)
- L13 mesures comptées par 4 (LivePadsCard.kt:115-119, LivePadsFullScreen.kt:717-726, AppRoot.kt:3376, 5100)
- L14 micro vers un pad live qui continue feuille fermée (LivePadsFullScreen.kt ~236)
- L15 SynthScreen.kt:1069 (comme live-26)
- L16 barre d'espace sur Pad Live (AppRoot.kt:1770-1771)
- L17 « Suivre l'horloge » éteint puis rallumé (MidiViewModel.kt:149, 552)
- L18 touche tenue à « Apprendre mes pads » (MidiViewModel.kt:313-316, 502)
- L19 accords et 303 des briques non montrés (ChordTrack.kt:166, 278-280)

Rythme (test nommé = rouge chez le chercheur)
- Y1 « Copier une autre case » (`Cherche18RythmeSuiteOublieeTest#aCellCopiedIntoTheNextPartIsHeardThere`)
- Y2 deux canaux sous gamme verrouillée (MidiViewModel.kt:440-560, `Cherche18RythmeDeuxCanauxTest`)
- Y3 CutModel en 3/4 (CutModel.kt:520, CutScreen.kt:652, 841, SongCuts.kt:139)
- Y4 VideoSheet.kt:109-114 (`Cherche18RythmeEcransTest#theVideoSheetStaysWhileTheVideoIsMade`)
- Y5 « Supprimer le pack ? » (LibraryScreen.kt:547, `Cherche18RythmeVraisInstrumentsTest`)
- Y6 prise en 5/4 coupée à 64 temps (PlayedTake.kt:226, `Cherche18RythmeLongueursTest#aLongTakeInFiveFourKeepsItsLastBarsOnItsPad`)
- Y7 « ¼ de mesure » (AutomationCard.kt:609, 618)
- Y8 MySounds.cleanUp (MySounds.kt:179-185, `Cherche18RythmeModelMesSonsTest#aDamagedListLeavesTheSoundsOnDisk`)
- Y9 glisser une note (PianoRoll.kt:1428-1432, `Cherche18RythmeNoteGl…`)
- Y10 mots du Mode Pro (TimelineScreen.kt:551, AppRoot.kt:4687)
- Y11 SoundBrowser.kt:137 (T17-117)
- Y12 Remix `tempoLine` (RemixScreen.kt:1262, SongImportSheet.kt:76, 170, `Cherche18RythmeEchecTest#aSongTooFarFromTheTempoIsNotSaidToFollowIt`)
- Y13 WhatActs.shapeIn (WhatActs.kt:115-128, `Cherche18RythmeModelCeQuiJoueTest`)
- Y14 GuideAnalyzer.sound, deux défauts (GuideAnalyzer.kt:619-629, `Cherche18RythmeModelGuideMesureTest`, `Cherche18RythmeModelGuideUnePartieTest`)
- Y15 MySounds.shortName (`Cherche18RythmeNomDansLaBibliothequeTest`)
- Y16 coche sur le mauvais son (LibraryScreen.kt:174-181)
- Y17 DefaultNames.STEMS (comme rythme-300)
- Y18 AppRoot.kt:901 et 6018 (comme rythme-293)

Autres zones
- D1 LayoutScan.kt:380, 398, 431 plante sur « % »
- D2 LanguagesScanTest.kt:68 (banc)
- D3 T17-86 (`Catalogue#twoCopiesFromBeforeTheSessionHaveTwoNames`)
- D4 T17-93 (`Creations#undoingTheThrowAwayOfMyOpenSongOpensItAgain`)
- D5 code mort `START_REMIX_NEW` (AppRoot.kt:2010)
- D6 ronds de TrackBar.kt:323 sans nom TalkBack

### Source 2 : restes des lots finis (préfixe = lot ; « (lot) » = né de la correction)
- 01a textes : ko/model « Stop »을, ar/tools «Velocity», padlive ja ヒット / ko ‘한 번’ / pt-BR “toque”, remixbout ja, zh-CN ; hi/masterpro, hi/restes
- 01b V1-175 `scripts/packs/recipes/techno_hard.json` + StyleRecipes.kt
- 01c V1-137 polonais « Anuluj » pour défaire (huit endroits)
- 01d V1-265 : « CRASH » (GuideTracks.kt:130), « la ride » (tutos, StyleRecipes), « Cymbale » enregistrée « Crash » (TopBar.kt:346, SessionScreen.kt:1503)
- 01e clés orphelines (make_guides.py:1221-1223, 1257-1258)
- 02a « Mes pistes » supprime une piste qui enregistre sans question (AppRoot.kt:1990)
- 02b boucle `once=false` commencée en milieu de mesure et refaite s'allonge
- 02c avis d'ouverture « elle est sur sa piste audio » même si elle attend dans « Prises »
- 02d début mis à la mesure 1 pendant « Refaire » : voix trop tard (lot)
- 02e `recordPunch` lit `p` avant togglePlay
- 02f prise en double après une sauvegarde ratée (ProjectOpening.kt:75, Takes.kt:273)
- 02g à l'ouverture, la plus ancienne de huit prises sort sans le dire (ProjectOpening.kt:80)
- 03a deux bouts jumeaux indistincts (StemSelection…)
- 03b case Remix en 3/4 : anneau et durée comptent quatre temps (`slotLoopSteps`, Live.kt:255)
- 03c grille du Live : « Voix · 1 » au lieu du nom du bout
- 03d remix-208 sans morceau : pistes muettes comptées (RVM:6929)
- 03e mémoire insuffisante : chanson non étirée relue (RVM)
- 03f passage de plus de 10 min coupé sans un mot
- 03g bout posé par la bibliothèque : remplacé sans demander (StemBoardRouter `holds()`)
- 04a ChordPads.kt:91 `pointerInput(pad)` ; 04b V1-176, pas de bouton téléphone couché
- 05a live-78 dans une brique : boucles seulement 1, 2, 4, 8, 16 mesures (LiveCells.kt:69-75)
- 05b autre prise armée au moment d'un échec d'écriture : première perdue
- 05c PerfShare.kt:166, 193, 208 et PlayedTake.kt:171-178 (lot) ; 05d clé orpheline
- 06a son pour un pad Live : « Fête » entière, « Ma bibliothèque » filtrée (AppRoot.kt:6005-6025)
- 06b néerlandais « Enregistrer » = « Opnemen » ; 06c orphelin ultra1z1.json:6 ; 06d échec d'écriture tardif dit hors contexte
- 07a parcours-12, « ← » de « Simple ou Pro ? » depuis « Mes missions » (AppRoot.kt)
- 07b « Défis » puis « Continuer » pendant l'attente (`padLiveChallenge`)
- 07c « Live » renommé ou deux « Live » : mauvais ouvert
- 07d appli tuée pendant l'assistant de « Mes missions » ; 07e attente invisible à la bienvenue
- 07f morceau créé mais ouverture refusée : cartes muettes
- 07g pièce Remix de plus de 30 s absente de la copie sans un mot (SaveProjectZip.kt `savedWithTake`)
- 08a GuidePanel.kt:351-354 couché 200 % ; 08b mélodie en octaves prise pour des accords (GuideNav.kt:183) ; 08c double touche « Écouter » relance (GuideViewModel.kt:267) ; 08d noms des clips batterie hors français
- 09a V1-158, toucher la courbe coche le bout ; 09b « Attaques » puis « Un bout » avant la fin (`autoCut`) ; 09c « Phrases » → « Attaques » → ↶, menu faux ; 09d « Mesures » sur plus de 64 mesures remplace les bouts d'après l'arrêt ; 09e « Coupé jusqu'à … » à tort (lot) ; 09f bout < 100 ms, message trompeur ; 09g glisser une ligne coche le voisin (CutModel.kt:636, 322) ; 09h ↶ sans effet visible (CutModel.kt:661)
- 10a saut de la barre d'enregistrement en grand texte (RecordBar.kt:191) ; 10b `RepT17MixKeepTest` rouge hérité ; 10c « Annuler » de Générer sans retour visuel, question perdue à la rotation ; 10d accordeur 50 Hz, octave trop haute (Spectrum.kt:83)
- 11a beat dans une autre brique que A : ▶ ne le joue pas (`withRemixPlaced`) ; 11b prises au micro non copiées ; 11c coupe non annoncée faute de briques ; 11d `PassageBars.stepped` (lot)
- 12a « Lancer » en cours quand ▶ est redonné sans ■ (Mixer.cpp:1209-1213, 1254) ; 12b frein redemandé pendant la remise en route claque (LiveEffects.cpp:313-321) ; 12c ■ puis ▶ même bloc : « Lancer » ~10 s ; 12d crête 1,23 à l'arrêt de bande (lot)
- 14a V1-035, bouts non demandés dans l'étagère (CutModel.kt:77-85, 378-385) ; 14b chanson suivante ouverte hors de vue (WorkshopScreen.kt:151, lot) ; 14c pistes d'une chanson retirée effacées sans un mot (WorkshopScreen.kt:563, StemStore.kt:171) ; 14d avertissement couvert (StemBoardRouter.kt:220, 577) ; 14e nom tapé, Supprimer, Annuler → ancien nom (WorkshopPieceSheet.kt:268) ; 14f « Aucun pad n'est libre » sous les pads à 200 % (WorkshopDock.kt:239)
- 15a panneau du défi absent à 200 % sans pad « coup » (PadLiveScreen.kt:410) ; 15b `livePageColors` mort (lot) ; 15c bout jaune et caisse claire se ressemblent ; 15d premier coup oublié ; 15e 11 captures périmées
- 16a V1-246 en Simple (AudioTracksScreen.kt:310) ; 16b PlayPanel.kt:103, 105 tronque ; 16c « Place du pad » sans « Centre » (RhythmScreen.kt:1899) ; 16d son coupé en Pro garde son niveau en Simple (SimpleMix.kt:478) ; 16e bits choisis, pastille change (MasterLoudness.kt:353) ; 16f chaîne pro = plusieurs « Annuler » (MasterPro.kt:143-171) ; 16g ligne orange master plein (MasterPro.kt:433)
- 17a pavé « Couleur » sans « Remettre » TalkBack (QuickFx.kt) ; 17b « L'effet » coupé en allemand à 360 dp ; 17c défiler sur un bouton d'effet l'allume (LiveFx.kt)
- 18a « Plus de place… » à tort (NoteEdits.kt:109, 129) ; 18b, 18c (lot) ; 18d deux pistes de même nom partagent la mesure touchée (PianoRoll.kt:460-463)
- 58a coup de trop après un roulement ; 58b swing ≥ 0,5 ; 58c 303 finissant par un glissé revient deux fois trop longue (MidiFile.kt:147, 397-399) ; 58d longueur propre à chaque piste importée (396-399, 424) ; 58e notes canal 10 sans pad comptées ; 58f premier événement un cheveu avant la barre ; 58g, 58h 808 (lot)
- 59a copie de crash ou roulement partagée par deux scènes ; 59b Basse 2 ; 59c 303 « retro techno » Epic puis House ; 59d 808 d'un morceau fait main (ChordTrack.kt, Harmony.kt)
- 60a « Basson » pris pour une basse (FxPresets.kt:179) ; 60b son sans « kick » sur « Kick 2 » pris pour la basse (GuideTracks.kt:134) ; 60c « Kick 808 » (GuideTracks.kt:133, RVM:8066) ; 60d question réverbe avec « Aucun »
- 61a « Coller » enlève la note qui déborde (PianoRoll.kt:188, 239, lot) ; 61b « Refaire »/« Enlever » dans une seconde partie la vide (`removeTake`) ; 61c geste très bref = 3 étapes d'Annuler ; 61d « Humaniser » décale un accord
- 62a KnobPages.kt:110-113, boutons sans effet sur neuf modèles ; 62b écoute seule = rythme-126 ; 62c « Bulle » 0,7 → 0,48 (ProjectJson.kt:34) ; 62d second doigt pendant un défilement (Waveform.kt:43-72, lot)

## Tri à la lecture (Petit Poucet : brouillon, avant les tests)

### Tri R1-R26, D1-D6 (base eq/base-c18t ddcdae61, lecture seule, aucun test joué)

R1 | DOUBLON C18-rythme-22 (C18T-74) | l'avis (AudioTracksScreen ~597) et « Refaire » (PunchRow, recordPunch) passent tous par tempoDiffers, PM/AudioTracks.kt:218, qui ignore fit.
R2 | À JOUER | gêne ; Morceau (frise), piste séparée déjà à 32 bouts, appui long, « Couper … à la mesure N » : actif, rien ne se passe, rien n'est dit. session/TimelineScreen.kt:1953-1959 (enabled ne regarde pas StemClip.MAX) ; PM/StemEdits.kt:44 (rend this). La limite de 32 est voulue (DECISIONS.md:981), pas le silence.
   Test : l'écran seul est rouge (bouton `tl_stem_cut` gris ou mot dit, à 32 bouts). Projet fait par `fun Remix.cutStem(stem: Int, t: Double, seconds: Double = this.seconds): Remix` répété 31 fois (modèle : project-model StemEditsTest) ; écran `TimelineScreen(TimelineUi(p, rows=…), TimelineActions(cutStem = { _, _ -> }))` et appui long comme app/src/test/…/session/F41BTimelineTest.kt:69-73. Aucun test existant ne touche `tl_stem_cut`.
   Lots : TimelineScreen 45, 49, 74 ; StemEdits 03, 49, 74.
R3 | NON JOUABLE | choix écrit : StemEdits.kt:59 « Moved on top: the piece moved is the one heard where it lands », figé par StemEditsTest (« Moved on top, its own seconds kept ») ; non destructif (DECISIONS.md:981), le bout caché est gardé et revient en redéplaçant ou par ↶.
R4 | DOUBLON C18-morceau-19 (C18T-55) | anciennes bornes gardées par rememberSaveable(clip.file) dans PunchRow. La perte du chant vient de AudioEdits.kt:101-102 (coerceAtLeast(0)) = C18-moteur-32 (C18T-02, grave). Les deux causes sont placées ; le geste entier (déplacer puis refaire) est à rejouer après les deux lots.
R5 | DOUBLON C18-rythme-186 (C18T-88) et C18-rythme-18 (C18T-58) | longueurs arrondies en 4/4 dans Transcription.kt:28 et MidiFile.kt:329.
R6 | DOUBLON C18-rythme-38 (C18T-88) | suite d'accords en 3/4, PM/Notes.kt.
R7 | DOUBLON C18-rythme-175 (C18T-88) | « 1 mesure » de la 303, RVM:10453-10465.
R8 | DOUBLON C18-rythme-119 (C18T-59) | PM/ChordTrack.kt:225.
R9 | DOUBLON C18-rythme-18 (C18T-58) | PM/MidiFile.kt:324-344.
R10 | DOUBLON C18-rythme-179 (C18T-75) | PM/Acid.kt:153-163.
R11 | DOUBLON C18-rythme-379 (C18T-74) | « Garder la sélection » d'une boucle qui suit le tempo.
R12 | À JOUER | gêne (le son de la piste 2 est remplacé sans un mot ; ↶ le rend) ; Synthé, piste 1, importer un son du téléphone, toucher la piste 2 pendant le décodage : le son va sur la piste 2. RVM:3190-3202 importTrackSound décode d'abord ; useAsTrackSound ne lit `val id = track` qu'ensuite (RVM:3037).
   Voisin, même cause mais autre geste : C18-rythme-65 (C18T-82, padToKeyboard), dont la fiche cite déjà l'import « lu, non joué » : à lui joindre.
   Test ViewModel : `selectTrack(0)` ; `importTrackSound(uri: Uri)` ; `selectTrack(second)` ; piste qui a `sampled.file`. Copier origin/eq/cherche-rythme:app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmePadsTest.kt:215 ; fichier son : `soundFile(…)` de Cherche18RythmeTropLongTest.kt:166 (même branche). Lot : RVM, C18T-82.
R13 | DOUBLON C18-notes-16 (C18T-35) | midiControl RVM:2978-2983 rend true pour CC 1 et CC 64 avant de lire midiMap (la pédale est dans la même branche de code).
R14 | DOUBLON C18-rythme-66 (C18T-88) | RVM:3118.
R15 | DOUBLON C18-rythme-1 (C18T-88) | RVM:8718-8722, 8759-8765.
R16 | DOUBLON V1-074 (C18T-43) | même carte d'avis posée sur « Découper » (AppRoot.kt:4635, NoticePlace) ; seul le texte de l'avis change (RVM:6894) : l'ajouter au test du lot.
R17 | DOUBLON C18-rythme-164 (C18T-70) | splitSongPart, PM/SongTimeline.kt:185-199, n'écrit pas `from`.
R18 | DOUBLON C18-rythme-165 (C18T-74) | PM/AudioTracks.kt:343-367.
R19 | DOUBLON C18-rythme-22 (C18T-74) | PM/AudioTracks.kt:197, 204.
R20 | DOUBLON C18-live-73 (C18T-21) | pushTempo ne lit que live.clips, pas live.all.
R21 | À JOUER | GRAVE (perte de travail hors de l'écran, sans un mot ; ↶ la rend tant qu'on s'en aperçoit) ; Synthé, choisir la piste 2, « Importer des notes », « Un fichier MIDI (.mid) » (`import_midi`) : l'air de la piste 1 est remplacé, la piste 2 ne reçoit rien. RVM:12893-12920 `importMidi(uri: Uri)` ne passe pas la piste ; PM/MidiFile.kt:319 `importInto(project: Project, content: Content): Project` écrit toujours `synthNotes` (piste 1) pour le premier canal. TRI.md §9 le cite « à faire jouer » (pas §5).
   Test ViewModel : projet à 2 pistes, notes sur la 1 ; `selectTrack(second)` ; `importMidi(uri)` ; attendre ; la piste 1 garde ses notes et la piste 2 a celles du fichier. Copier origin/eq/cherche-rythme:app/src/test/java/com/pocketstudio/app/rhythm/Cherche18RythmeLimitesTest.kt (`open`, `midiOf`, `imported`, l.87-116 ; attendre un changement des notes, pas « notes non vides »).
   Aucune décision contraire vue dans DECISIONS.md ; seul le commentaire MidiFile.kt « the first channel on the first track » le décrit. À garder verts : ReplaceClipTest#aMidiImportReplacesTheSynthClip, MidiFileTest (une seule piste).
   Lots : MidiFile 58, 59, 70, 91 ; RVM importMidi 91 (rythme-238, même fonction) ; 81 tient aussi RVM.
R22 | À JOUER | gêne ; « Un son » ou « Au micro » avec plus de 16 mesures de notes : la suite est jetée sans un mot. PM/Transcription.kt:28-29 (filter après MAX_STEPS = 256) ; RVM:8248 passe à Idle sans avis. Limite voulue (16 mesures, DECISIONS.md:516), pas le silence. La part « fichier .mid » est DOUBLON C18-rythme-238 (C18T-91).
   Test : `Transcription.toClip(heard: List<HeardNote>, bpm: Double, snap: Boolean = true, base: NoteClip = NoteClip()): NoteClip` prouve seulement la perte (modèle : ReplaceClipTest.kt) ; l'avis n'est pas testable de bout en bout sur JVM (BasicPitch n'y tourne pas) : il faut une fonction pure « combien de notes laissées » à créer dans le lot. Lot : C18T-88 (Transcription, RVM).
R23 | DOUBLON C18-rythme-44 (C18T-91) | importAudio appelle putClip sans `keep` (RVM:2311, 2241-2246).
R24 | DOUBLON C18-rythme-284 (C18T-81) | RVM:6027 et 6147 s'écrasent dans _notice.
R25 | DOUBLON C18-moteur-22 (C18T-19) | StemPlayer.cpp:394-402, 459-465, smooth_ pas recalé au départ.
R26 | DOUBLON C18-parcours-08 (C18T-24) | noms des morceaux ajoutés par l'appli.
D1 | NON JOUABLE | banc : app/src/test/…/audit/LayoutScan.kt:380 (et ~398, ~431) met le texte de l'écran dans la chaîne avant `.format` : un « % » le fait planter. Pas un défaut de l'appli ; à réparer dans un lot banc.
D2 | NON JOUABLE | banc : LanguagesScanTest.kt:68, écrans Pro à gros texte joués sur tablette par choix commenté ; trou de couverture, pas un symptôme.
D3 | À JOUER | détail ; Mes projets, menu d'un morceau, « avant la séance » demandé deux fois : deux copies au même nom. ProjectsViewModel.kt:402-404 et PM/ProjectCatalog.kt:80, 464 (`beforeSessionName(name: String)` sans numéro, `restoreOpening(id: String, name: String)` ne passe pas par freeName). T17-86 est déjà traité dans la base pour distinguer copie et original (copyReason, ProjectsScreen.kt:506 ; test RepBarresProjectsTest#threeCardsOfTheSameSongAreToldApart), mais pas deux copies du même jour. Contenu identique : aucune perte.
   Test : origin/eq/cherche-parcours:project-model/src/test/kotlin/com/pocketstudio/model/Cherche18ParcoursCatalogueTest.kt#twoCopiesFromBeforeTheSessionHaveTwoNames. Voisin : C18-parcours-08 (C18T-24), dont la phrase couvre « chaque morceau que l'appli ajoute » sans citer ces lignes : à lui joindre. Lots citant ProjectCatalog : 07, 21, 24, 34, 76.
D4 | FAUX À LA LECTURE | déjà réparé dans la base : ProjectsViewModel.kt:424-430 (`reopen = if (it.deletedWasOpen) id`) et ProjectsScreen.kt:157-167 rouvrent le morceau ; test RepBarresProjectsTest#theOpenSongDeletedSaysWhichOneOpensAndCancelOpensItAgain. Le test rouge offert vient d'une branche sans cette réparation (`deletedWasOpen` absent d'eq/cherche-parcours) ; son cas « mon seul morceau » n'a pas été rejoué. Le nom du bouton est V1-155 (C18T-34).
D5 | NON JOUABLE | code mort sans symptôme : START_REMIX_NEW n'est que lu (AppRoot.kt:2146) et défini (5930), jamais posé dans modeAsk.
D6 | À JOUER | détail ; Synthé, menu d'une piste, « Couleur de « … » », TalkBack : les ronds n'ont pas de nom. synth/TrackBar.kt:~323-329 (`track_color_$i`, clickable sans contentDescription). Même motif que C18-morceau-35 (C18T-55), mais autre écran et autre fichier, que C18T-55 ne tient pas.
   Test écran : copier origin/eq/cherche-morceau:app/src/test/java/com/pocketstudio/app/audiotracks/Cherche18MorceauColorsTest.kt#everyColourHasAName avec les tags `track_color_`. Lots citant TrackBar : 04, 43, 54, 77, 90.

### Tri L1-L19, Y1-Y18 (lecture seule : rien compilé, rien joué)
A = app/src/main/java/com/pocketstudio/app ; T = app/src/test/java/com/pocketstudio/app ; PM = project-model/src/main/kotlin/com/pocketstudio/model ; TM = project-model/src/test/kotlin/com/pocketstudio/model ; RVM = A/rhythm/RhythmViewModel.kt. Tests à copier : `git show origin/eq/cherche-<zone>:<chemin>`. DECISIONS.md : aucune décision contraire trouvée par recherche, sauf mention.

L1 | DOUBLON C18-rythme-277 (C18T-91) | même défaut ; voir aussi C18-remix-96 (C18T-52)
L2 | DOUBLON C18-rythme-140 (C18T-78) | même cause, même geste
L3 | DOUBLON C18-moteur-35 (C18T-32) et C18-remix-181 (C18T-33) | les deux moitiés du point sont prises
L4 | DOUBLON C18-rythme-143 (C18T-71) | même cause, même geste
L5 | DOUBLON C18-rythme-175 (C18T-88) | même cause, même geste
L6 | À JOUER | gêne ; pad live à l'envers ou monté, « Garder dans ma bibliothèque », réécouter le son gardé : il est brut ; RVM:3161-3168 `keepLivePadInLibrary(pad: Int): Boolean` → `keepFileInLibrary` lit le fichier sans le LiveClip, alors que `keepPadInLibrary` (3117-3150) applique région et envers
  test ViewModel : copier cherche-rythme T/rhythm/Cherche18RythmeVolumePriseTest.kt (`keptPeak`) avec `Project(live = LivePads().withAt(0, LiveClip(...)))` puis `vm.keepLivePadInLibrary(0)` ; comparer les échantillons de `MySoundLibrary.load(app, id)`. À réparer avec C18-rythme-375 (C18T-85), qui cite ces lignes mais dont phrase et test ne couvrent que la piste audio. Lots RVM : C18T-85 et les autres lots RVM
L7 | NON JOUABLE | code confirmé (RVM:1000-1010 `toggleLive(pad, velocity)` ne lit ni maintien ni groupe), mais choix écrit : docs/lots/B.md:47 « seul Pad Live a des pages et des modes […] les autres écrans gardent le leur »
L8 | DOUBLON C18-rythme-17 (C18T-58) | même cause, même geste
L9 | DOUBLON C18-rythme-222 (C18T-72) | même cause, même geste
L10 | À JOUER | détail ; découper un bout vers un pad (message), ↶, nouveau message, ↷ : l'ancien message reste ; RVM:11355-11370 `redo()` n'appelle ni `stemBoardMade?.dismissMessage()` ni `_remixCut.value = null`, que `undo()` fait (11347-11349)
  test ViewModel : `vm.undo()`, action qui repose `vm.remixCut`, `vm.redo()`, attendre `vm.remixCut.value == null` ; copier T/remix/RemixVoiceVmTest.kt (dépôt). Attention : une édition neuve peut vider ↷, choisir un message qui n'édite pas. Voisin V1-237 (C18T-57, même fonction, autre cause). Lots RVM
L11 | DOUBLON C18-remix-11 (C18T-03) | même cause, même geste
L12 | À JOUER | gêne ; bout posé sur un pad des pages B à D, changer ses bornes, « Mettre à jour aussi » : rien ne change, rien n'est dit ; A/remix/StemBoardRouter.kt:364 `dest.pads.filter { it in 0 until LivePads.MAX }` (MAX 16, ALL 64), proposé quand même par A/remix/CutScreen.kt:798-839 ; second défaut : A/remix/WorkshopScreen.kt:283 dit « Pad 18 » au lieu de `padName(pad)` « B2 » (A/padlive/PadLiveRoute.kt:216)
  test ViewModel : cherche-remix T/remix/Cherche18RemixMiseAJourTest.kt avec `StemDestination.LivePads(listOf(17))`, témoin pad 1 ; aussi Cherche18RemixAtelierPadsTest.kt. Lots StemBoardRouter 03,14,28,39,42,46,49,52,88,90,91 ; CutScreen 09,33,39,46,49 ; WorkshopScreen 14,33,42,55
L13 | À JOUER | détail ; projet en 3/4, Pad live plein écran, boucle de 3 temps : la longueur n'est pas « 1 mes. » ; A/session/LivePadsFullScreen.kt:710 et 717-720 `private fun loopLabel(beats)` divise par 4. La carte est déjà juste (A/session/LivePadsCard.kt:119-121 `beatsLabel(beats, beatsPerBar)`) : cette part du point est fausse
  test écran : copier T/LivePadsFullScreenTest.kt avec `beatsPerBar = 3` (ou rendre `loopLabel` interne et la tester seule). Lots 36,55,57
L14 | DOUBLON C18-morceau-28 (C18T-57) | même cause, même geste
L15 | DOUBLON C18-notes-01 et C18-live-26 (C18T-04) | même cause, même geste
L16 | À JOUER | gêne ; clavier branché, Pad Live ouvert, barre d'espace : le morceau part au lieu des pads ; A/ui/AppRoot.kt:1906-1907 `KeyShortcuts.Handler(play = rhythmVm::togglePlay…)` ne regarde pas `showPadLive` (1662), alors que ▶ de l'écran fait `vm.padLive.play()`
  test : aucun modèle direct ; partir de T/ui/KeyShortcutsTest.kt (`KeyShortcuts.dispatch(event, screen)`) et de cherche-live T/padlive/Cherche18LiveManetteTest.kt ; il faut l'écran AppRoot, ou sortir le choix du ▶ en fonction pure. Voisin live-33 (C18T-26, manette seule). KeyShortcuts libre ; AppRoot : 07,35,43,49,54,56,57,76,77,83,88,89
L17 | À JOUER | gêne ; suivre l'horloge à 120, éteindre, mettre 90 à la main, rallumer : le tempo reste à 90 ; A/midi/MidiViewModel.kt:149 `lastTempoSent`, 332-335 `setFollowClock(on)` ne le remet pas à 0, 547-556 `clock()` n'envoie que si l'écart atteint 0,25
  test ViewModel : `midi.receiveForTest(byteArrayOf(0xF8.toByte()))` et `setFollowClock` ; copier T/padlive/PadLiveMidiTest.kt:224. Réserve : `clock()` lit System.nanoTime, le tempo du test dépend de la machine. Lots 40,43
L18 | DOUBLON C18-notes-18 (C18T-40) | même cause, même geste
L19 | À JOUER | gêne ; changer la racine de l'acide, puis les accords d'une partie non montrée : son acide suit l'ancienne racine ; PM/ChordTrack.kt:166 donne `s.acid` à `reharmonizedAcid` (252-288, qui lit `base.root`), or la vraie racine est `p.acid.root` (PM/Scenes.kt:293-300)
  test modèle : `ChordTrack.withChordsOf(p, chords: Map<Int,List<Int>>, followers: Set<Int>)`, comparer `sceneView(1).acid` à la même scène montrée ; copier `rootMoved()` de cherche-live TM/Cherche18LiveAcideModelTest.kt. Voisin C18-live-08 (LiveCells, autre fonction). Lots 59,70
Y1 | À JOUER | grave (notes copiées pas entendues au premier passage) ; le morceau joue la partie 1, « Copier une autre case » vers la partie 2 : elle joue l'ancien contenu ; RVM:5964-5967 `cellChanged` ne refait pas la partie déjà préparée par `stageSongPart()` (4448)
  test ViewModel : cherche-rythme T/rhythm/Cherche18RythmeSuiteOublieeTest.kt#aCellCopiedIntoTheNextPartIsHeardThere (`vm.copyCell(SongPart.inst(0), 0, SongPart.inst(0), 1): Boolean`, RVM:5898). Même cause que C18-live-124 (C18T-13), autre geste : à réparer ensemble. Lots RVM
Y2 | À JOUER | grave (note coincée) ; gamme verrouillée, la même touche hors gamme tenue sur deux canaux, lâcher les deux : une note reste ; A/midi/MidiViewModel.kt:486 et 511-512 `playedAs[note]` sans le canal, effacé au premier lâcher
  test : cherche-rythme T/rhythm/Cherche18RythmeDeuxCanauxTest.kt#aKeyOnTwoChannelsIsLetGoUnderTheScaleLock et son témoin. Lots 40,43
Y3 | À JOUER | gêne ; projet en 3/4 ou 5/4, « Découper la chanson » : l'aimant et la longueur comptent des mesures de 4 temps ; A/remix/CutModel.kt:252, 388, 646, CutScreen.kt:654, 848, SongCuts.kt:139 (`beat * 4`)
  test modèle : `spanLength(model, frames)` ; `Cuts.spanOnGrid(span, CutMagnet.Bar, beat, firstBeat, frames)` n'a pas de paramètre de mesure, à ajouter pour le rouge. Réserve : la chanson n'a pas de signature à elle (SongInfo), la phrase d'acceptation doit dire laquelle compte. Voisin C18-remix-187 (C18T-11, import seul). Lots 09,33,39,46,49
Y4 | FAUX À LA LECTURE | A/export/video/VideoSheet.kt:112-122 : `confirmValueChange = mayMove` est déjà là, entré après le code figé de la zone (V1-002) ; preuve à faire jouer : cherche-rythme T/rhythm/Cherche18RythmeEcransTest.kt#theVideoSheetStaysWhileTheVideoIsMade
Y5 | À JOUER | gêne ; supprimer un pack d'instruments : l'appli promet « Tes projets gardent ceux qu'ils utilisent », or la banque n'est pas copiée dans le projet ; A/library/LibraryScreen.kt:554 (texte unique)
  test écran : cherche-rythme T/instruments/Cherche18RythmeVraisInstrumentsTest.kt#deletingAnInstrumentDoesNotPromiseThatProjectsKeepIt. Lots 06,24,56
Y6 | DOUBLON C18-live-76 (C18T-05) | même cause, même geste
Y7 | DOUBLON C18-morceau-36 (C18T-16) | même cause, même geste
Y8 | DOUBLON C18-fichiers-15 (C18T-06) | même cause, même geste
Y9 | DOUBLON C18-notes-02 et 03 (C18T-18) | même cause, même geste
Y10 | À JOUER | détail ; en Pro, la partie dit « Ouvrir dans Rythme » alors que la puce s'appelle « Batterie » (A/ui/AppSpaces.kt:156) ; A/session/TimelineScreen.kt:553 et A/ui/AppRoot.kt:4780 ne regardent pas le mode (règle : docs/decisions/rep-planche.md)
  test : `sceneInfo(p: Project, copied: Pair<Int,Int>? = null): String` (AppRoot, interne) ; `editorName` est privée ; copier cherche-rythme T/rhythm/Cherche18RythmeConseilTest.kt. Voisins C18-rythme-288 (C18T-65) et 291 (C18T-76). Lots TimelineScreen 45,49,74 ; AppRoot
Y11 | FAUX À LA LECTURE | A/library/SoundShelfBrowser.kt:431 ne parle des packs « ci-dessous » que si `morePacks`, posé seulement par LibraryScreen.kt:207 quand il en reste (T17-117) ; preuve à rejouer : RepT17SonsScreenTest
Y12 | DOUBLON C18-remix-125 (C18T-28) | sa phrase couvre « l'écran ne dit pas qu'elle est calée » (RemixScreen.kt:1313). À ajouter à ce lot : test cherche-rythme T/rhythm/Cherche18RythmeEchecTest.kt#aSongTooFarFromTheTempoIsNotSaidToFollowIt ; restent hors du lot 28 SongImportSheet.kt:76, 170 (C18T-11) et AppRoot:~1762
Y13 | À JOUER | détail ; une courbe qui ne bouge qu'après la fin de la boucle est dite active ; PM/WhatActs.kt:115-128 `AutomationLane.shapeIn(p: Project, scene: Int?)` ignore la longueur de boucle
  test modèle : cherche-rythme TM/Cherche18RythmeModelCeQuiJoueTest.kt (`p.whatActs(0)`, 2 rouges, 1 témoin). Aucun lot ne tient WhatActs
Y14 | À JOUER | gêne ; mesures du Guide : périmées sans raison (longueur de boucle montrée, `loopPart`), et pas périmées quand on change les notes d'un projet à une seule partie ; PM/guide/GuideAnalyzer.kt:651+ `GuideSignatures.sound(p: Project): Int` garde longueurs et `loopPart`, et retire les notes montrées même si `scenes` est vide
  tests modèle : cherche-rythme TM/Cherche18RythmeModelGuideMesureTest.kt et TM/Cherche18RythmeModelGuideUnePartieTest.kt (deux défauts, une réparation). Lots 01,55,73
Y15 | À JOUER | détail ; deux sons gardés du même nom et de la même origine : l'origine réapparaît dans le nom court du second ; PM/MySounds.kt:39 `shortName` ôte la fin « · origine », mais `freeName` met le numéro après, et `sanitized` coupe le nom à 40 et l'origine à 80
  test modèle : cherche-rythme TM/Cherche18RythmeNomDansLaBibliothequeTest.kt. Voisin C18-fichiers-31b. Lots 06,21,24
Y16 | À JOUER | détail ; deux sons gardés du même nom, choisir le second : c'est le premier qui est coché ; A/library/LibraryScreen.kt:174-183 (et AppRoot.kt:6034-6040) compare le nom
  test écran : `LibraryScreen(LibraryUi(PacksUi(...), target = "", mine = …, current = nom), LibraryActions())`. Voisins V1-243 (C18T-36) et C18-rythme-154/422 (C18T-76), autres écrans. Lots 06,24,56 ; AppRoot
Y17 | DOUBLON C18-rythme-300 et 299 (C18T-66) | même cause, même geste
Y18 | À JOUER | gêne ; renommer un morceau né d'un style, puis demander une mélodie : le style est oublié ; A/ui/AppRoot.kt:901 et 6018 `styleOfProject(project.name)` au lieu de `p.style ?: styleOfProject(p.name)` (modèle : A/onboarding/LaunchChoice.kt:198)
  test : cherche-rythme T/rhythm/Cherche18RythmeNouveauNeTest.kt#aRenamedSongKeepsItsStyleForANewMelody. C18-rythme-293 (C18T-90) le signale sans le prendre ; même oubli lisible en RVM:1157, 1233, 7293 (non étudié). Lots AppRoot

Compte (37) : DOUBLON 17, À JOUER 17, FAUX À LA LECTURE 2, NON JOUABLE 1, DOUTES 0. À JOUER graves : Y1, Y2.

### Tri 01a-09h (base eq/base-c18t ddcdae61, lecture seule, aucun test joué)

A = app/src/main/java/com/pocketstudio/app ; T = app/src/test/java/com/pocketstudio/app ; PM = project-model/src/main/kotlin/com/pocketstudio/model ; RVM = A/rhythm/RhythmViewModel.kt.
« né du lot NN » = le code en cause n'existe que sur origin/eq/c18t-NN.
Lots tenant AppRoot.kt : C18T-07, 35, 49, 56, 57, 76, 77, 83, 88, 89.

01a | DOUBLON C18-langues-24 (C18T-01, point 1) | ar/tools.json:90, ja/ko/pt-BR padlive.json:71, ja/zh-CN remixbout.json:14, hi/masterpro.json:43, hi/restes.json:66. Reste laissé par le lot : ENCORE OUVERT. L'exemple coréen « Stop » n'a pas été retrouvé.
01b | DOUBLON V1-175 (C18T-01, point 7) | StyleRecipes.kt:777 et scripts/packs/recipes/techno_hard.json:374 « le plus rapide de tous ». Bloqué par le lot : ENCORE OUVERT.
01c | DOUBLON V1-137 (C18T-01, point 3) | pl « Annuler » = « Anuluj » (mixer.json:18, rhythm.json:27, home.json:21, tools.json:15) alors que audit1z56.json:17 dit « Cofnij » ; sert aussi de ↶ (WorkshopDock.kt:277, WorkshopScreen.kt:503, ProjectsScreen.kt:243, LiveScreen.kt:961 et 978…). ENCORE OUVERT.
01d | DOUBLON V1-265 (C18T-01, point 6, fait en partie) | GuideTracks.kt:130 « Crash » (DefaultNames.kt:63) contre « Cymbale » (:73) ; jungle.json:147. Reste ENCORE OUVERT. La part « Cymbale enregistrée » (Scenes.kt:54) n'a pas de symptôme sur la base.
01e | NON JOUABLE | clés orphelines, rien à l'écran (make_guides.py:1221-1223, 1257-1258).

02a | À JOUER | grave (prise de chant perdue) ; mode Simple, « Mes pistes », supprimer la piste pendant qu'elle enregistre : aucune question, prise jetée. A/ui/AppRoot.kt:1990 ; AppSpaces.kt:909 (`simple_track_delete`) ; RVM:2063 (cancelAudioRecording). Même cause que C18-morceau-18 (C18T-02, point 6), autre geste.
   Le lot 02 garde déjà la prise dans RVM (test C18t02MicroTest#aTrackRemovedWhileItRecordsComesBackWithItsTake) : une fois entré, il ne manque que la question (gêne). Test : ViewModel `removeAudioTrack(id: Int)`, ou écran : T/ui/Barre1SimpleTrackRenameTest.kt et origin/eq/cherche-morceau:T/audiotracks/Cherche18MorceauAudioTest.kt#removingTheTrackWhileItRecordsAsksFirst.
   Décision voisine : DECISIONS.md:1178-1179 (suppression sans question, avec Annuler ; ne parle pas d'une prise en cours). Lots : AppRoot ci-dessus ; AppSpaces C18T-43 ; RVM est nommé dans la plupart des fiches de lots (dont C18T-02).
02b | NON JOUABLE | né du lot 02 (`startedEarlier`, longueur arrondie au-dessus) ; le défaut de base est C18-moteur-32 (C18T-02).
02c | NON JOUABLE | « attend dans Prises » est né du lot 02. À savoir : sur la base, une prise en attente dont la piste a changé est ignorée sans un mot (Takes.kt withTake ; ProjectOpening.kt:73-85) ; le lot 02 le répare, sans numéro propre dans index.
02d | NON JOUABLE | né du lot 02.
02e | NON JOUABLE | fenêtre de quelques dizaines de ms (RVM:2526-2533 contre 2554 et 4354), non prouvée par son auteur.
02f | NON JOUABLE | né du lot 02 (withKeptTake) ; sur la base withTake rend le projet inchangé si le fichier remplacé ne correspond plus, donc pas de double.
02g | À JOUER | détail ; piste à 8 prises, une de plus, appli tuée avant l'enregistrement ; à la réouverture la plus ancienne part sans un mot. ProjectOpening.kt:75-85 ne se sert pas de `Project.takeForgets(take: PendingTake): AudioClip?` (Takes.kt, vers :91) ; AudioTrack.MAX_TAKES = 8 (AudioTracks.kt:44-48, 82).
   Test : `PendingTakes.write(folder, take)` puis ouverture par ProjectOpener : l'avis nomme la prise oubliée ; copier TakesTest.kt (project-model) et UnusedStarterTest.kt. Voisin, autre geste : C18-remix-128. Pas de décision contraire trouvée. Lots : ProjectOpening C18T-02, 20, 34, 49, 76 ; Takes C18T-02, 74.

03a | DOUBLON C18-remix-35 (C18T-03, point 13) | StemBoardRouter.kt:403 colorOf. Bloqué par le lot : ENCORE OUVERT.
03b | FAUX À LA LECTURE | Live.kt:255 passe par PM/Remix.kt:262 `bars * stepsPerBar`, la mesure du projet, et la case est coupée avec `barsFor(…, p.beatsPerBar)` (LiveRemixCells.kt:165) : trois temps en 3/4. (Changer la mesure APRÈS = C18-live-110, C18T-03.)
   ATTENTION, vrai après le lot 03 : son loopSteps compte 4 temps quand `beats` = 0, et seul push() rétablit les temps d'une ancienne case (withBeatsOf) ; Live.kt:255 non. À joindre au lot 03, pas à jouer sur la base.
03c | À JOUER | détail ; deux bouts d'atelier « Phrase 3 » et « Phrase 4 », même piste, même longueur, envoyés au Live : les deux cases disent « Voix · 1 ». LiveRemixCells.kt:218-222 ne reconnaît que « Voix N », contre son commentaire l. 215-216.
   Test pur : `gridLabel(cell: RemixCell): String` sur deux `RemixCell(scene, file, name, bars, bpm, stem, …)`, libellés différents ; copier T/live/LiveRemixCellTest.kt. Voisin : C18-remix-200 (le message, pas la grille). Pas de décision contraire trouvée. Lots : C18T-03, 28, 51, 71.
03d | DOUBLON C18-remix-208 (C18T-03, point 4) | RVM vers :6929 remixPastEnd, Remix.kt:128-133, StemEdits.kt:84 heardEnd : même cause. La branche « sans chanson montée » reste ouverte après le lot.
03e | NON JOUABLE | manque de mémoire lu, jamais reproduit par son auteur, rendu plus atteignable par le nouveau plafond du lot 03. L'étirement (RVM vers 6557-6700) n'a pas été relu en détail.
03f | DOUBLON C18-remix-204 (C18T-03, point 2, grave) | engine/src/main/cpp/android/JniBridge.cpp:292-303 coupe à 60 s sur la base ; le plafond de 10 min vient du lot.
03g | DOUBLON C18-remix-11 (C18T-03, point 5) | StemBoardRouter.kt:363-374 ; `holds()` est du code du lot. Reste ouvert pour les fichiers inconnus.

04a | NON JOUABLE | ChordPads.kt:91 : fragilité sans symptôme.
04b | DOUBLON V1-176 (C18T-04, point 7) | SynthScreen.kt:403-412 ; reste du couché.

05a | DOUBLON C18-live-95 (C18T-20, point 6, grave) | LiveCells.kt:69-75 ; RVM:5938 et 5941.
05b | DOUBLON C18-live-75 (C18T-05, point 1) | PlayedTake.kt placeOnPad oublie la prise avant une écriture non protégée ; « une autre prise armée entre-temps » est le cas rare laissé par le lot.
05c | NON JOUABLE | né du lot 05.
05d | NON JOUABLE | clé orpheline, rien à l'écran.

06a | À JOUER | gêne ; Pad Live, changer le son d'un pad : « Voix » et « Bruitages » montrent le même dossier « Fête » entier, et « Ma bibliothèque » cache les sons gardés des autres familles. A/ui/AppRoot.kt vers :6015-6020 (`mySounds.filter { it.kind == kind }`) ; A/library/SoundShelfBrowser.kt:140, 173-176. Mêmes causes que V1-039, V1-212, V1-038 (C18T-06, LibraryScreen.kt), autre écran, hors du lot 06.
   Test pur : `shelvesOf(categories: List<SoundCategory>, installed: List<PackManifest>, styleId: String?, party: Boolean = false): List<SoundShelf>` ; écran : T/c10/PadLivePickTest.kt (`padlive_pick_kind_<k>`). Test ancien contraire : ShelfBrowserTest#fortyChipsBecomeAFewFoldersByMeaning. Lots : AppRoot ci-dessus.
06b | À JOUER | détail ; en néerlandais, Bibliothèque, modifier un de mes sons : le bouton qui valide dit « Opnemen » (enregistrer au micro). LibraryScreen.kt:404 (`library_mine_save`) `tr("Enregistrer")` ; nl/mixer.json:58. Ailleurs le mot désigne bien l'enregistrement.
   Test : traduction nl du libellé de ce bouton différente du mot du micro (modèle : un test i18n du dépôt, à choisir). Pas de décision contraire trouvée. Lots : LibraryScreen C18T-06, 24, 56 ; i18n/nl aucun.
06c | NON JOUABLE | clé orpheline, rien à l'écran.
06d | NON JOUABLE | né de la réparation de C18-fichiers-19 ; sur la base MySoundLibrary ne dit rien du tout.

07a | DOUBLON C18-parcours-12 (C18T-07, point 10) | AppRoot.kt:2063-2067, missions : launch.choose() sans comeBack. Test contraire : LaunchFlowTest#myFirstSongAsksTheModeFirst. ENCORE OUVERT.
07b | NON JOUABLE | l'attente (`padLiveSong`, `refused()`) est née du lot 07 ; la base ouvre directement (AppRoot.kt:2057).
07c | DOUBLON C18-parcours-07 (C18T-07, point 5) | pour les deux « Live » ; le choix par le nom est né du lot (la base lit `it.padLive`, AppRoot.kt:1892).
07d | NON JOUABLE | né du lot 07 (retour à l'accueil).
07e | NON JOUABLE | né du lot 07 ; la base met showPadLive = true aussitôt.
07f | NON JOUABLE | né du lot 07 ; la base appelle firstLaunchSeen() avant de créer.
07g | NON JOUABLE | `savedWithTake` est né du lot 07 ; défaut de base : C18-remix-199 (C18T-07, point 7).

08a | NON JOUABLE | né du lot 08 (WaysOut, CARD_MIN), absent du GuidePanel de base.
08b | NON JOUABLE | né du lot 08 (filtre `chords`) ; défaut de base : V1-068.
08c | DOUBLON C18-tuto-07 (C18T-08, point 6) | GuideViewModel.kt:267 envoie PLAY à chaque toucher ; laissé exprès par le lot pour pouvoir réécouter.
08d | NON JOUABLE | né du lot 08 (V1-067 : batterie audio reconnue à son nom) ; `beat()` de base ne compte que les pads.

09a | DOUBLON V1-158 (C18T-09, point 13, non pris) | CutWave.kt:264-269. Tests contraires : CutF50Test#aTouchOnAPhraseChoosesItAndLightsThePads, CutZoomGestureTest#placingThePlayHeadChoosesThePieceAndNeverUnticksIt ; DECISIONS.md:1300 pour, :1276 contre. ENCORE OUVERT.
09b | NON JOUABLE | né du lot 09 (menu remis après un refus) ; autoCut de base (CutScreen.kt:242-262) ne touche pas au mode.
09c | À JOUER | détail ; « Phrases », puis « Attaques », puis ↶ : les bouts de Phrases reviennent, le menu dit toujours « Attaques ». CutScreen.kt:310 pose `model.mode` ; CutModel.kt:585-603 undo() ne le remet jamais ; le menu lit model.mode (CutScreen.kt:684).
   Test sur CutModel : mode = Phrases, `applyAuto(mode: AutoCut, from: Long, to: Long, found: List<LongRange>): Boolean`, pareil en Attaques, `undo()`, attendre `mode == auto` ; copier T/remix/CutModelTest.kt et CutTestKit.kt. Cause différente de C18-remix-07. Pas de décision contraire trouvée. Lots : CutModel C18T-09, 39, 46 ; CutScreen C18T-09, 33, 39, 46, 49.
09d | DOUBLON C18-remix-01 (C18T-09, point 2 ; voisin C18-remix-02) | SongCuts.kt:306 s'arrête à MAX_PIECES (64) et replaceIn (:271) enlève tous les anciens bouts. Reste après le lot : les bouts au-delà de l'arrêt sont remplacés (↶ les rend).
09e | NON JOUABLE | né du lot 09.
09f | NON JOUABLE | message né du lot 09 ; la base ne dit rien (C18-remix-03 et 04).
09g | À JOUER | gêne ; bout A (temps 0-8) coché, B (8-9) non : tirer leur ligne commune jusqu'au temps 5 puis revenir à 8 sans lever le doigt : B reste coché et part avec A vers les pads ou le Live. CutModel.kt:542-566 moveTo repart des bouts d'origine avec les coches déjà changées ; :322 keepChoice. « Enlever » l'ignore, chosenSelections() et toSend() non.
   Test sur CutModel : `toggleChosen(i: Int)` (0), `beginMove(frame: Long, slop: Long): Boolean`, `moveTo(frame: Long)` deux fois, `endMove(): Boolean?`, attendre `chosen == listOf(0)` ; copier T/remix/CutModelTest.kt. Voisin, autre cause : C18-remix-107. Pas de décision contraire trouvée. Lots : C18T-09, 39, 46.
09h | DOUBLON C18-remix-07 (C18T-09, point 6) | un seul historique pour toutes les pistes (CutModel.kt:222, 585) ; chemin rare laissé par le lot.

### Tri des points 10, 11, 12, 14 à 18, 58 à 62 (base ddcdae61, lecture seule, aucun test joué)

Abrégés : A/ = app/src/main/java/com/pocketstudio/app/ ; T/ = app/src/test/java/com/pocketstudio/app/ ; PM/ = project-model/src/main/kotlin/com/pocketstudio/model/ ; TM/ = project-model/src/test/kotlin/com/pocketstudio/model/ ; C/ = engine/src/main/cpp/core/ ; H/ = engine/host-tests/ ; RVM = A/rhythm/RhythmViewModel.kt.
Les lots cités viennent d'un grep des fiches ; il peut manquer un fichier écrit en accolades.

10a | À JOUER | gêne ; Clavier, 360 dp, texte 130 % puis 200 %, toucher « ● Enregistrer » : la barre grandit, les touches bougent ; A/record/RecordBar.kt:107-119, 298-310 et A/synth/SynthScreen.kt:476-512 (`recordTall`) ; test écran : copier T/record/RepT17MixKeepTest.kt (`keys(simple, scale)`), une touche mesurée avant et pendant la prise ; lots 10, 35 (barre), 04, 48, 75-77 (clavier)
10b | À JOUER | gêne ; première note en texte 130 %, mode Simple : une touche bouge ; mêmes lignes que 10a, même famille ; rejouer tel quel T/record/RepT17MixKeepTest.kt#myFirstNoteMovesNoKeyInBigText (dit rouge hérité par la note, non rejoué ici) ; lots 10, 35
10c | NON JOUABLE | né de la correction du lot 10, absent de la base
10d | À JOUER | détail ; accordeur : note dont le 2e harmonique domine, lue une octave trop haut ; A/analysis/Spectrum.kt ~99-106 (`detect` garde le premier creux sous 0,15) ; test pur : `PitchDetector.detect(FloatArray(4096) { 0.3 * (0.2 sin t + sin 2t) }, 48_000)?.midi` à 110 Hz, attendu 45 (57 calculé de tête) ; copier origin/eq/cherche-remix:app/src/test/java/com/pocketstudio/app/remix/Cherche18RemixAccordeurTest.kt ; lot 10. L'autre moitié (ronflement 50 Hz) : NON JOUABLE, née du lot (base : retard borné à sampleRate/60, Spectrum.kt:82-83)
11a | À JOUER | gêne ; beat seulement dans la brique B, morceau vide, importer « Toute la chanson » : ▶ joue la brique A, vide ; PM/Remix.kt:230-238 (`Project.withRemixPlaced()` pose `SongPart(scene = 0)`) ; test pur : copier TM/RemixInProjectTest.kt#aSongInAnEmptySongGetsAPartAsLongAsItOnBriqueA avec des coups dans la scène 1 seule ; DÉCISION CONTRAIRE docs/DECISIONS.md:979 (2026-10-31, partie sur la brique A) et texte A/remix/SongImportSheet.kt:94 : à trancher avant de réparer ; lots 03, 28, 49, 52
11b | À JOUER | gêne ; dupliquer une brique qui porte une prise au micro : la voix manque dans la copie ; RVM:3830-3846 (`duplicateScene`), PM/Scenes.kt:395-414 (`copySceneTo` ne copie pas les clips), PM/AudioTracks.kt:121, 174 (`belongsTo`) ; test pur : projet avec un clip `scene = 0`, `copySceneTo(1)`, un clip doit répondre `belongsTo(1)` ; copier origin/eq/cherche-live:project-model/src/test/kotlin/com/pocketstudio/model/Cherche18LivePriseModelTest.kt ; pas de décision contraire trouvée ; un clip n'a qu'un `scene: Int?`, réparation plus lourde ; lots 22, 25, 41, 45, 70, 71, 78, 90
11c | À JOUER | détail ; import « Faire des briques avec ses parties » coché, pas assez de briques libres : aucune brique faite, rien ne le dit ; PM/SongSections.kt ~110 (`withSongSections` rend null), RVM:6885 (`?: placed`), A/remix/SongImportSheet.kt:107-131 et `importNotes(set, project, choice)` 165-187 (muet là-dessus) ; test : `importNotes` d'un projet aux briques pleines, copier T/remix/RepPlancheImportTest.kt ; lot 11. L'autre moitié (coupe au-delà de 256 mesures non dite) : à la lecture, `importNotes` l'annonce sur la base (« La fin de … sera coupée »)
11d | NON JOUABLE | `PassageBars.stepped` est né du lot 11
12a | À JOUER | gêne ; « Lancer » en cours, puis départ MIDI reçu en lecture : l'envoi reste ouvert bien plus d'un temps ; C/Mixer.cpp:1124, 1163-1173, 1209-1213 et C/Engine.cpp:1684 (`setClockRunning` ne voit pas l'arrêt) ; RVM:10694-10701 (`midiStart` fait arrêt puis départ de suite, donc même chemin que 12c si les deux commandes tombent dans un même bloc) ; test : copier origin/eq/cherche-moteur:engine/host-tests/cherche18_moteur_tests.inc#testThrowPressedBeforePlayLastsOneBeat (l.664 ; `SetMacro 1.0f, 2, Mixer::kThrowMacro`, `SetTransport` 1 redonné, `engine.mixer().throwing(2, 0)`) ; voisin C18-moteur-12 (C18T-12) = avant ▶, autre cause ; lots 12, 19, 28, 37, 86
12b | À JOUER | détail ; frein redemandé pendant la remise en route : claquement ; C/LiveEffects.cpp:313-321 (`startBrake` sans fondu), 487-505, 615-626 ; test : copier le même .inc#testBrakeLetGoEarlyDoesNotClick (l.323 ; `P::TapeStop` 1, 0, 1) ; voisin C18-moteur-16 (C18T-12), autre geste ; lot 12
12c | À JOUER | gêne ; « Lancer » en cours, ■ puis ▶ très vite (traités dans le même bloc audio) : même cause et mêmes lignes que 12a, à réparer ensemble ; même test avec `SetTransport` 0 puis 1 avant un seul rendu ; lots 12, 19, 28, 37, 86
12d | NON JOUABLE | crête née de la correction du lot 12
14a | DOUBLON C18-remix-179 (C18T-39) | aussi V1-035 (C18T-14) ; CutModel.kt:69-85, 378-385 : `touched` vaut pour toute la chanson
14b | NON JOUABLE | né du lot 14
14c | NON JOUABLE | phrase née de la correction de C18-remix-80 (C18T-14) ; sur la base StemStore.kt:163-181 (`prune`) garde les récents, ceux en usage et `songsWithPieces()`
14d | NON JOUABLE | l'avertissement « pas gardés » naît du lot (C18-remix-25)
14e | À JOUER | détail ; fiche d'un bout : taper un nouveau nom sans OK, « Supprimer », Annuler : l'ancien nom revient ; A/remix/WorkshopPieceSheet.kt:265-272 (pas de `keep()` avant `store.remove(setId, piece.id)`, « Dupliquer » le fait) ; test écran : copier origin/eq/cherche-remix:app/src/test/java/com/pocketstudio/app/remix/Cherche18RemixBoutPorteTest.kt#aNameTypedIsKeptWhenTheSongAboveIsTouched (étiquette `piece_sheet_name`) ; voisin C18-remix-161 (C18T-14, MyPieces.kt:75), autre geste ; lot 14
14f | NON JOUABLE | « Aucun pad n'est libre » absent de WorkshopDock.kt sur la base, né du lot
15a | À JOUER | gêne ; Pad Live, page sans pad « coup », texte 200 %, 360×780, ouvrir le défi : son panneau n'a pas de place ; A/padlive/PadLiveScreen.kt:408-411 (`minTop` vaut 0 sans `more`) ; test écran : copier T/padlive/F15bChallengeRoomTest.kt ; voisin C18-live-107 (C18T-15, maxLines), autre cause ; lots 26, 31, 50
15b | NON JOUABLE | code mort seulement après le lot ; sur la base `livePageColors` sert à Challenge.kt:106
15c | NON JOUABLE | goût de couleur : jaunes voisins FFD54F (SoundLooks.kt:51) et FDD835 (CutWave.kt:80), réels, mais aucun seuil écrit à tester
15d | À JOUER | gêne ; défi « Ping-pong » : oublier le premier coup, jouer juste les 3 autres : 0 sur 4 et « À revoir » nomme les 4 ; PM/PadChallenge.kt ~96-125 (`score(c, taps)` cale tout sur `taps.first()`), calculé de tête ; test pur : copier origin/eq/cherche-live:project-model/src/test/kotlin/com/pocketstudio/model/Cherche18LiveRoulementModelTest.kt, `without(2, 0)`, attendu `missed == listOf(0)` ; voisin C18-live-68 (C18T-15), autre cause sur la base mais docs/decisions/c18t-15.md dit que son lot traite aussi le premier coup oublié (sauf coups tous pareils) : rejouer sur la tête du lot 15 d'abord ; lot 15
15e | NON JOUABLE | captures périmées, banc
16a | DOUBLON V1-246 (C18T-16) | reste non réparé à AudioTracksScreen.kt:310, RVM:11778, 12528, TimelineScreen.kt:697
16b | À JOUER | détail ; « Longueur des notes » de l'arpège à 0,29 : 28 % affiché ; PlayPanel.kt:103, 105 (`(play.arp.gate * 100).toInt()`) ; test écran : copier origin/eq/cherche-morceau:app/src/test/java/com/pocketstudio/app/mixer/Cherche18MorceauSendWordsTest.kt ; voisin C18-morceau-34 (C18T-16) = même faute, autre réglage (EffectsPanel) ; lots 04, 75
16c | DOUBLON V1-215 (C18T-16) | même double toucher caché, autre écran : reste possible à RhythmScreen.kt:1899-1908 (`PanRow`)
16d | À JOUER | détail ; couper un son de pad en Pro, passer en Simple : son niveau s'affiche, rien ne dit qu'il est coupé ; A/mixer/SimpleMix.kt:450-472 (les pistes ont `MuteToggle`, l.422) ; test écran : copier Cherche18MorceauMixTest (origin/eq/cherche-morceau, app/src/test/java/com/pocketstudio/app/mixer/) ; voisin C18-morceau-17 (C18T-16) = vumètre, autre cause ; lot 16
16e | NON JOUABLE | verdict selon le fichier, né du lot 16 (V1-146)
16f | DOUBLON C18-morceau-24 (C18T-47) | même geste, même cause
16g | NON JOUABLE | ligne orange « master plein » née du lot ; base : MasterPro.kt:425-436, résumé des réglages seulement
17a | DOUBLON C18-live-111 (C18T-17) | « sur tous les pavés » ; reste non pris : `XyPad` de QuickFx.kt ~306-330 (fichier du lot 60)
17b | À JOUER | détail ; Live en allemand, 360 dp : titre « L'effet » coupé (estimé, jamais mesuré) ; A/live/LiveScreen.kt:1935, A/live/LiveFx.kt:106 (`SectionTitle(tr("L'effet"), weight(1f))`) ; test écran : copier origin/eq/cherche-live:app/src/test/java/com/pocketstudio/app/live/Cherche18LivePavesTest.kt (`Page(vm, tab, state)`), `I18n.lang` = DE ; lots 17, 38, 41, 47, 51
17c | À JOUER | gêne ; Live, effets d'une piste, petit téléphone : faire défiler en partant d'un bouton allume l'effet (verrou mis : il reste) ; A/live/LiveFx.kt:115, 140, 383-385, 555-580 (`awaitFirstDown`) ; test écran : même copie que 17b, glisser vertical depuis le bouton, l'effet reste éteint ; lots 17, 47, 51
18a | DOUBLON C18-rythme-157 (C18T-61) | même mécanisme, NoteEdits.kt:88-99, 111-129 ; cas de la note plus longue ou plus forte à ajouter
18b | NON JOUABLE | né du lot 18
18c | NON JOUABLE | né du lot 18
18d | DOUBLON C18-notes-08 (C18T-48) | changer de piste, état sans clé : PianoRoll.kt:457-466, 693 ; clé par id de piste, pas par nom

Points 58 : tests purs, copier TM/MidiFileTest.kt (`MidiFile.importInto(Project(), MidiFile.Content(notes, tempoBpm))`, `MidiFile.read(MidiFile.export(p, song = false))`, `MidiNote(channel, pitch, start, length, velocity)`, 24 tics par pas) ; fichier PM/MidiFile.kt ; lots 58, 70, 91.

58a | À JOUER | détail ; importer un roulement de 2 coups dans un pas (tics 0 et 12) : un coup en trop au pas suivant ; MidiFile.kt:348 (`roundToInt()`), et deux coups au même pas : le dernier écrase la force du premier ; notes canal 9 aux tics 0 et 12, un seul pas attendu
58b | À JOUER | gêne ; exporter puis réimporter un beat au swing 0,5 à 0,75 : les coups des pas impairs changent de pas ; MidiFile.kt:67-69 (retard = swing × 24) et 348, `MAX_SWING` Project.kt:267 ; aller-retour avec swing 0,6, mêmes pas attendus ; TM/MidiFileTest.kt#theSwingIsWrittenIntoTheTiming garde l'export : réparer à l'import
58c | À JOUER | gêne ; exporter puis réimporter une note glissée au pas 15 : boucle deux fois trop longue ; MidiFile.kt:141 (30 tics), 329 (`>= lastEnd`, 390 > 384) ; aller-retour, longueur 16 attendue ; voisin C18-rythme-347 (C18T-70), autre cause
58d | À JOUER | gêne ; importer un fichier de 4 mesures dont un canal ne joue que la première : il se répète à chaque mesure ; MidiFile.kt:327-338 et 344 (longueur prise canal par canal) ; deux canaux de longueurs différentes, longueur commune attendue ; pas de décision contraire trouvée
58e | À JOUER | détail ; importer une batterie avec une note sans pad à la fin : boucle trop longue ; si aucune note n'a de pad, les coups déjà là sont effacés (↶ les rend) ; MidiFile.kt:343, 345 (`padFor` null compté)
58f | À JOUER | détail ; importer un fichier dont la première note arrive un peu avant la mesure 2 (tic 380) : première mesure presque vide, tout commence mesure 2 ; MidiFile.kt:324, 342 (origine 0)
58g | NON JOUABLE | 808 du lot 58, absente de la base
58h | NON JOUABLE | 808 du lot 58, absente de la base
59a | NON JOUABLE | né du lot 59 ; base : `withChordsOf` (PM/ChordTrack.kt:159-186) ne touche jamais la batterie
59b | NON JOUABLE | rattachement 329/412 du lot 59
59c | NON JOUABLE | 303 cochée en retard, née du lot (329)
59d | NON JOUABLE | choix du lot, docs/decisions/c18t-59.md (348)
60a | À JOUER | détail ; une piste nommée « Basson » reçoit les effets proposés pour une basse ; PM/FxPresets.kt:176-187 (`SoundKind.ofName` cherche « bass », lu avant `ofProgram`) ; test pur : `SoundKind.ofName("Basson")` différent de `BASS`, copier TM/FxPresetsTest.kt ; voisin C18-rythme-296 (C18T-60) = même mot, autre fonction (PM/TrackRoles.kt:25) ; lot 60 à confirmer
60b | DOUBLON C18-rythme-376 (C18T-60) | rôle du pad par son seul numéro, GuideTracks.kt:128-129
60c | NON JOUABLE | reconnaissance par nom née du lot 60 ; la base classe par numéro
60d | NON JOUABLE | née du lot 60 (390)
61a | NON JOUABLE | né du lot 61
61b | NON JOUABLE | né du lot ; base : PM/SimpleMelody.kt:51-65 (`spread`) ne retire pas le renvoi ; le reste de `removeTake` (RVM:10051-10100) est déjà cité dans C18-rythme-82 (C18T-61)
61c | DOUBLON C18-rythme-158 (C18T-61) | PM/History.kt:38-62, étapes de clés alternées
61d | DOUBLON C18-rythme-208 (C18T-61) | NoteEdits.kt:78-85 ; reste : sélection d'une partie d'accord
62a | DOUBLON C18-rythme-344 (C18T-62) | KnobPages.kt:110-113, cité par le défaut, reste non réparé
62b | DOUBLON C18-rythme-126 (C18T-84) | RVM:10810-10816
62c | DOUBLON C18-rythme-446 (C18T-62) | ProjectJson.kt:31-36, reste non réparé
62d | NON JOUABLE | né du lot 62
