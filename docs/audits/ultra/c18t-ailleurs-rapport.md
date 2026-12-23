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
