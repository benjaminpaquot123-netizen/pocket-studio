# Cherche 18, zone « langues » (code figé 3d7ac8d15)

Rien n'est réparé. Chaque défaut a son test rouge, joué sur cette branche (dernière fois le 2026-12-22 : 51 tests, 51 rouges). Relu ensuite par un relecteur neuf : ce qu'il a réfuté est retiré (voir « Retirés à la relecture »). Sauf mention, l'écran fait 360 dp de large et la taille de texte est normale (100 %). Les chemins sans module partent de `app/src/main/java/com/pocketstudio/app/`.

Dossier des tests : `app/src/test/java/com/pocketstudio/app/audit/` (`…Coupes`, `…Decompte`, `…Lecture`, `…Formats`), `…/nav/` (`…Couche`), `project-model/src/test/kotlin/com/pocketstudio/model/i18n/` (`…Nombres`, `…BoutonsCites`). Les listes de langues viennent de la sonde (324 écrans dessinés par réglage) ; le test joue celles qu'il nomme.

## Défauts

### C18-langues-01 · Téléphone couché : les noms des espaces sont illisibles

- Gravité : gêne. Écran : Toute l'appli, barre de gauche (Mode complet et Mode simple).
- Gestes : Téléphone 360 × 780 dp couché, français, taille de texte normale ; ouvrir un morceau.
- Vu : Sous chaque icône, un trait de poussière : 0,5 à 0,7 dp par lettre (« Structure » fait 4,6 dp de large, « Mix » 2 dp). Seules les icônes restent.
- Cause : `ui/Spaces.kt:336-357` : le nom garde l'interligne par défaut (24 sp) dans ≈ 17,7 dp de haut ; `WholeWordsAutoSize` (`ui-components/.../FitText.kt:26-52`) rétrécit alors jusqu'à 1 sp. Le commentaire du code promet « all five whole ».
- Acceptation : « Téléphone couché, je lis le nom de chaque espace sous son icône, sans loupe, dans les deux modes. »
- Test rouge : `Cherche18LanguesCoucheTest#theSpacesKeepReadableNames_fullMode`, `#theSpacesKeepReadableNames_simpleMode` (vraie appli entière).

### C18-langues-02 · Panneau du sampler : gros boutons sans leur mot

- Gravité : gêne. Écran : Instrument échantillonné (Sons).
- Gestes : 360 dp, taille normale, français ; ouvrir l'instrument.
- Vu : Le bouton « Bibliothèque » ne montre qu'une icône, le mot a disparu. Pareil en de, ja, tr, nl ; « Un fichier » disparaît en es, nl, pt-BR (et en français à 130 %).
- Cause : `instruments/SampledPanel.kt:53-61` : texte à deux espaces de tête, une ligne, aucun ajustement ; le mot passe à la ligne et tombe.
- Acceptation : « Dans les 14 langues, je lis « Bibliothèque » et « Un fichier » en entier sur leurs boutons (360 dp, 100 % ; français à 130 %). »
- Test rouge : `Cherche18LanguesCoupesTest#theSamplerButtonsSayWhereTheSoundComesFrom_french`, `#theSamplerButtonsSayWhereTheSoundComesFrom_dutch`.

### C18-langues-03 · Pad Live debout : comment joue le pad, coupé

- Gravité : gêne. Écran : Pad Live.
- Gestes : 360 dp, taille normale ; ouvrir le Pad Live.
- Vu : « bou… », « cou… » en français ; mots coupés aussi en de, nl, it, pl, ja, tr, pt-BR, id, zh-CN.
- Cause : `padlive/PadLiveScreen.kt:823-831` (8 sp au plus petit, puis points de suspension). `PadWordWholeTest` promet le mot entier mais ne joue que 400 dp en français ; la règle `padlive` de `CaptureMatrixTest` (`Allowed`) ne tolère la coupe que couché ou « Plus » ouvert (raison écrite) : ici le téléphone est debout, « Plus » fermé.
- Acceptation : « À 360 dp, dans chaque langue, je lis en entier le mot du pad (« boucle », « coup », « coup · 1 »). »
- Test rouge : `Cherche18LanguesCoupesTest#thePadSaysHowItPlays_french`, `#thePadSaysHowItPlays_otherLanguages`.

### C18-langues-04 · Pad Live : le bouton rouge et la prise en cours, coupés à taille normale

- Gravité : gêne. Écran : Pad Live.
- Gestes : 360 dp, taille normale (et téléphone couché, en français) ; regarder le bouton rouge, puis enregistrer.
- Vu : de, it, id, pl, tr, pt-BR : « Enregistrer ce que je joue » coupé. Prise en cours, en français et en allemand : « 3 mesures · touche pour… » : on ne lit plus comment finir. Téléphone couché, en français, le bouton rouge ne dit plus que « E… ». Suite de LP-PETITS (REP-T17-PADLIVE), qui ne connaît que 130 % : à réparer avec lui.
- Cause : `padlive/PlayedTakeSheet.kt:42-48, 67-72` (deux lignes, 10 sp au plus petit).
- Acceptation : « À 360 dp et taille normale, dans chaque langue, debout comme couché, je lis en entier le bouton rouge, et pendant la prise comment la finir. »
- Test rouge : `Cherche18LanguesCoupesTest#theRecordButtonOfThePadsIsWhole`, `#lyingDownThePadLiveRecordButtonSaysWhatItDoes`, `#theRunningTakeSaysHowToFinish_french`, `#theRunningTakeSaysHowToFinish_german`.

### C18-langues-05 · Écran de coupe : les outils perdent leur nom

- Gravité : gêne. Écran : Couper une piste (Remix).
- Gestes : 360 dp ; allemand à taille normale, ou français à 130 % ; ouvrir la coupe.
- Vu : « Couper ici », « Enlever », « Boucle », « Au temps » finissent en « … » (aussi nl, id, pl).
- Cause : `remix/CutScreen.kt:734-742` et `:883-895` (cinq outils sur une ligne, sans ajustement) ; « Au temps » est le menu de l'aimant, `:667`.
- Acceptation : « À 360 dp, en allemand et en français à 130 %, je lis le nom entier de chaque outil de la coupe. »
- Test rouge : `Cherche18LanguesCoupesTest#theCuttingToolsAreWhole_german`, `#theCuttingToolsAreWhole_frenchLargeText`.

### C18-langues-06 · « Tout remettre » devient « Tout »

- Gravité : gêne. Écran : Pads du Live en plein écran, effets.
- Gestes : 360 dp ; de, nl, es, pl à taille normale, français à 130 % ; ouvrir les effets.
- Vu : Le bouton dit « Alles » ou « Tout » : on ne sait pas ce qu'il fait.
- Cause : `live/LiveXy.kt:280` (une ligne, sans ajustement).
- Acceptation : « Je lis « Tout remettre » en entier sur son bouton, en allemand et en français à 130 %. »
- Test rouge : `Cherche18LanguesCoupesTest#resetEverythingIsWhole_german`, `#resetEverythingIsWhole_frenchLargeText`.

### C18-langues-07 · « Tout couper » écrasé pendant une prise

- Gravité : gêne. Écran : Pads du Live en plein écran.
- Gestes : 360 dp, français, taille normale ; lancer l'enregistrement.
- Vu : Le mot sous le bouton rouge finit en « … » (aussi it, nl, id).
- Cause : `session/LivePadsFullScreen.kt:416-428` (8 sp au plus petit, largeur restante de la ligne).
- Acceptation : « Pendant une prise, je lis « Tout couper » en entier. »
- Test rouge : `Cherche18LanguesCoupesTest#stopEverythingIsWholeWhileRecording`.

### C18-langues-08 · Consigne des pads du Live : « appui long » perdu

- Gravité : gêne. Écran : Pads du Live en plein écran.
- Gestes : 360 dp, français à 130 % ; lancer l'enregistrement.
- Vu : « Touche : jouer · appui long : changer » perd sa fin : l'appui long n'est plus expliqué.
- Cause : `session/LivePadsFullScreen.kt:336-340` (deux lignes au plus).
- Acceptation : « À 130 %, je lis la consigne jusqu'à « changer », même pendant une prise. »
- Test rouge : `Cherche18LanguesCoupesTest#theLiveHintKeepsItsLongPress`.

### C18-langues-09 · Pad du Live « en attente » devient « en »

- Gravité : gêne. Écran : Pads du Live en plein écran.
- Gestes : Français : 360 dp à 130 %, ou téléphone couché à taille normale ; lancer un pad pendant la lecture.
- Vu : Le pad affiche « en ».
- Cause : `session/LivePadsFullScreen.kt:712-719` (une ligne, sans ajustement).
- Acceptation : « Un pad qui attend son tour affiche « en attente » en entier, debout à 130 % comme couché. »
- Test rouge : `Cherche18LanguesCoupesTest#aWaitingPadSaysSo_frenchLargeText`, `#lyingDownAWaitingPadSaysSo`.

### C18-langues-10 · Enregistrer une case : comment arrêter, coupé

- Gravité : gêne. Écran : Grille du Live.
- Gestes : 360 dp ; de, pl, tr à taille normale, français à 130 % ; enregistrer dans une case.
- Vu : « … joue, puis retouche la case pour… » : la fin manque.
- Cause : `live/LiveCellMenu.kt:189-192` (deux lignes au plus).
- Acceptation : « Je lis la phrase jusqu'à « pour arrêter », en allemand et en français à 130 %. »
- Test rouge : `Cherche18LanguesCoupesTest#recordingACellSaysHowToStop_german`, `#recordingACellSaysHowToStop_frenchLargeText`.

### C18-langues-11 · Copier une case : où la poser, coupé

- Gravité : gêne. Écran : Grille du Live.
- Gestes : 360 dp, taille normale, de, pl, tr, en, id ; appui long sur une case, copier.
- Vu : La phrase perd sa fin (piste ou brique visée).
- Cause : `live/LiveCellMenu.kt:172-175` (deux lignes au plus).
- Acceptation : « En allemand à 360 dp, je lis la consigne de copie en entier. »
- Test rouge : `Cherche18LanguesCoupesTest#copyingACellSaysWhereToPutIt`.

### C18-langues-12 · Prise du Live en polonais : le conseil perd sa solution

- Gravité : détail. Écran : Pads du Live en plein écran.
- Gestes : 360 dp, polonais, taille normale ; enregistrer.
- Vu : La phrase s'arrête avant « użyj ■ ». Même texte que T17-136 (REP-T17-LIVE) : à réparer ensemble.
- Cause : `live/LiveScreen.kt:891-895` ; texte `i18n/pl/record.json`.
- Acceptation : « En polonais, je lis le conseil jusqu'à « ■ ». »
- Test rouge : `Cherche18LanguesCoupesTest#thePolishRecordingAdviceIsWhole`.

### C18-langues-13 · Morceaux d'une chanson épelés lettre par lettre

- Gravité : gêne. Écran : Remix dans un projet.
- Gestes : 360 dp ; français à 130 %, ou polonais à taille normale.
- Vu : « Voix », « Batterie » se cassent sur plusieurs lignes au milieu du mot.
- Cause : `remix/RemixScreen.kt:874` : le nom prend ce que laissent M, S, « → Pad » et « → Live » sur la même ligne.
- Acceptation : « Je lis « Voix » et « Batterie » d'un seul tenant, en français à 130 % et en polonais. »
- Test rouge : `Cherche18LanguesCoupesTest#theSongPiecesAreNotSpelledLetterByLetter_frenchLargeText`, `#theSongPiecesAreNotSpelledLetterByLetter_polish`.

### C18-langues-14 · Clavier branché : son nom coupé

- Gravité : détail. Écran : Réglages MIDI.
- Gestes : 360 dp, français à 130 % ; brancher un clavier.
- Vu : « Arturia MiniLab 3 » et « Clavier Bluetooth » perdent des mots, sans « … ». Le nom complet se lit plus haut, mais seulement pour le clavier connecté.
- Cause : `midi/MidiScreen.kt:108` (une ligne, sans ajustement).
- Acceptation : « À 130 %, je lis le nom entier de chaque clavier branché. »
- Test rouge : `Cherche18LanguesCoupesTest#thePluggedKeyboardKeepsItsName_frenchLargeText`.

### C18-langues-15 · Effets tenus : noms cassés

- Gravité : gêne. Écran : Effets du Live.
- Gestes : 360 dp, français à 130 % ; ouvrir les effets tenus.
- Vu : « Rembobiner », « Demi-tempo », « Sans graves », « Sans médiums » coupés ou cassés (nl dès 100 %). La lecture d'écran, elle, dit le nom entier.
- Cause : `live/LiveFx.kt:335-350`.
- Acceptation : « À 130 %, je lis le nom entier de chaque effet tenu. »
- Test rouge : `Cherche18LanguesCoupesTest#theHeldEffectsKeepTheirNames_frenchLargeText`.

### C18-langues-16 · Corbeille : le compte et les jours coupés

- Gravité : détail. Écran : Mes morceaux, corbeille.
- Gestes : 360 dp, français à 130 % ; jeter un morceau.
- Vu : « Corbeille (2) » et « gardés 30 jours » perdent leur fin, à côté de « Vider la corbeille ».
- Cause : `projects/ProjectsScreen.kt:265-267` (une ligne chacun).
- Acceptation : « À 130 %, je lis « Corbeille (2) » et « gardés 30 jours » en entier. »
- Test rouge : `Cherche18LanguesCoupesTest#theBinKeepsItsCountAndItsDays_frenchLargeText`.

### C18-langues-17 · Prise : l'avertissement du décompte coupé

- Gravité : détail. Écran : Barre d'enregistrement.
- Gestes : 360 dp, français à 130 % ; lancer une prise avec décompte.
- Vu : « La prise commence après le décompte. » perd sa fin, même quand la barre a toute la hauteur qu'elle veut.
- Cause : `record/RecordBar.kt:269-272`.
- Acceptation : « À 130 %, je lis « La prise commence après le décompte. » en entier. »
- Test rouge : `Cherche18LanguesDecompteTest#theCountInBarIsWhole_frenchLargeText` (la barre seule).

### C18-langues-18 · Mes sons : « Enregi / strer »

- Gravité : détail. Écran : Mes sons, modifier un son.
- Gestes : 360 dp, français, taille normale (nl aussi).
- Vu : Le mot du bouton se casse en deux.
- Cause : `library/LibraryScreen.kt:397`.
- Acceptation : « Je lis « Enregistrer » d'un seul tenant. »
- Test rouge : `Cherche18LanguesCoupesTest#theRecordButtonOfMySoundsIsOneWord`.

### C18-langues-19 · Longueur d'une partie : « O / K »

- Gravité : détail. Écran : Fiche d'une partie.
- Gestes : 360 dp, français, taille normale (ar aussi) ; ouvrir une partie.
- Vu : Le bouton écrit O puis K dessous.
- Cause : `session/PartSheet.kt:372`.
- Acceptation : « Je lis « OK » sur une ligne. »
- Test rouge : `Cherche18LanguesCoupesTest#theOkOfThePartLengthIsOneWord`.

### C18-langues-20 · Tous les pads : deux noms coupés

- Gravité : détail. Écran : Rythme, « Tous les pads ».
- Gestes : 360 dp, français, taille normale.
- Vu : « Charley ouvert » et « Tom médium » finissent en « … ».
- Cause : `rhythm/RhythmScreen.kt:1934-1936` (colonne fixe de 72 dp).
- Acceptation : « Je lis les 16 noms en entier. »
- Test rouge : `Cherche18LanguesCoupesTest#theSixteenPadsKeepTheirNames_french`.

### C18-langues-21 · Réglage de lecture en allemand : titre cassé

- Gravité : détail. Écran : Lecture en arrière-plan.
- Gestes : 360 dp, allemand, taille normale.
- Vu : « 1. WIEDERGABE-BENACHRICHTIGUNG » se casse au milieu d'un mot.
- Cause : `playback/BackgroundScreen.kt:143`.
- Acceptation : « En allemand, le titre ne se coupe qu'entre deux mots. »
- Test rouge : `Cherche18LanguesCoupesTest#theNotificationTitleIsNotSplit_german`.

### C18-langues-22 · « Modul. » cassé

- Gravité : détail. Écran : Panneau de jeu du synthé.
- Gestes : 360 dp, français à 130 %.
- Vu : Le nom de la molette se casse en deux.
- Cause : `synth/PlayPanel.kt:62` (52 dp fixes).
- Acceptation : « À 130 %, je lis « Modul. » d'un seul tenant. »
- Test rouge : `Cherche18LanguesCoupesTest#theModulationKeepsItsName_frenchLargeText`.

### C18-langues-23 · « Ce qui joue dans le mo… »

- Gravité : détail. Écran : Structure, cartes repliées.
- Gestes : 360 dp, français à 130 %.
- Vu : Le titre de la carte perd sa fin.
- Cause : `session/SessionScreen.kt:688`.
- Acceptation : « À 130 %, je lis « Ce qui joue dans le morceau » en entier. »
- Test rouge : `Cherche18LanguesCoupesTest#whatPlaysKeepsItsEnd_frenchLargeText`.

### C18-langues-24 · Huit phrases envoient à un mot qui n'est pas celui du bouton

- Gravité : gêne. Écran : Aide, tuto, Partager, Défis, Acid, coupe.
- Gestes : Changer de langue, lire la consigne, chercher le bouton.
- Vu : Le bouton et la phrase ne disent pas le même mot : Arrêt (ar, ko), Effets (ko), Force (ar), Partager (ja), Vider (nl), coup (pt-BR, ja, ko ; le mot écrit sur le pad), Écouter le bout (ja, zh-CN), Volume (tr). Le détail sort du test.
- Cause : la phrase, dans `i18n/` : `ar/model.json`, `ko/model.json`, `ko/masterpro.json`, `ar/tools.json`, `ja/restes.json`, `nl/song.json`, `pt-BR/padlive.json`, `ja/padlive.json`, `ko/padlive.json`, `ja/remixbout.json`, `zh-CN/remixbout.json`, `tr/tuto_techno.json`.
- Acceptation : « Dans chaque langue, une aide nomme le bouton par le mot écrit dessus. »
- Test rouge : `Cherche18LanguesBoutonsCitesTest` : les huit méthodes.

### C18-langues-25 · « Tes chansons séparées » cite un bouton absent

- Gravité : gêne. Écran : Bibliothèque, chansons séparées.
- Gestes : Lire la carte, puis ouvrir la coupe.
- Vu : La carte dit que « Garder » range les bouts ici ; l'écran de coupe n'a pas de bouton « Garder ».
- Cause : `library/LibraryScreen.kt:275-276` ; boutons de la coupe `remix/CutScreen.kt:1048-1058`.
- Acceptation : « Chaque bouton nommé par la carte existe, sous ce nom, dans l'écran de coupe. »
- Test rouge : `Cherche18LanguesLectureTest#theSeparatedSongsCardNamesAButtonOfTheCutScreen`.

### C18-langues-26 · Piano roll : six boutons muets à la lecture d'écran

- Gravité : gêne. Écran : Piano roll.
- Gestes : Lecture d'écran ; parcourir les outils, puis choisir des notes.
- Vu : −, +, ◀, ▶ sont lus comme de simples signes : − et + deux fois (zoom, puis longueur de la boucle), ◀ et ▶ (déplacer les notes choisies).
- Cause : `synth/PianoRoll.kt:497, 501` (zoom), `:508, 511` (boucle), `:699-700` (déplacer).
- Acceptation : « Avec la lecture d'écran, chacun de ces six boutons dit ce qu'il fait : zoom, longueur de la boucle, déplacer les notes. »
- Test rouge : `Cherche18LanguesLectureTest#everyButtonOfTheChosenNotesHasASpokenName`.

### C18-langues-27 · Puce « Plaits » pas traduite

- Gravité : détail. Écran : Choix de l'instrument.
- Gestes : Langue autre que le français.
- Vu : La puce garde « Plaits » alors que le catalogue et les autres écrans ont le nom traduit.
- Cause : `instruments/InstrumentPanel.kt:94-97`.
- Acceptation : « La puce porte le même nom que dans la fiche de piste et le lexique. »
- Test rouge : `Cherche18LanguesLectureTest#theEngineChipUsesTheCataloguesName`.

### C18-langues-28 · Guide : « 1 pistes »

- Gravité : détail. Écran : Guide, en-tête.
- Gestes : Projet à une piste ; ouvrir le Guide.
- Vu : « … · 1 pistes · étape 2/21 ».
- Cause : `guide/GuideAnalyzer.kt:151-158` (project-model).
- Acceptation : « Avec une piste, je lis « 1 piste ». »
- Test rouge : `Cherche18LanguesNombresTest#theGuideHeaderSaysOneTrackInTheSingular`.

### C18-langues-29 · Téléphone réglé en arabe d'Égypte : deux sortes de chiffres

- Gravité : détail. Écran : Guide, en-tête ; Partager, durée.
- Gestes : Téléphone en ar-EG ; ouvrir le Guide, puis Partager.
- Vu : « ٣:٠٥ » au milieu de chiffres 0-9.
- Cause : `GuideAnalyzer.kt:148` et `export/ShareSheet.kt:294` : `format` sans langue fixée.
- Acceptation : « Une même ligne n'a qu'une sorte de chiffres. »
- Test rouge : `Cherche18LanguesNombresTest#theGuideHeaderKeepsOneSetOfDigitsOnAnArabicPhone`, `Cherche18LanguesFormatsTest#theShareLengthKeepsTheAppsDigitsOnAnArabicPhone`.

### C18-langues-30 · « 44,1 kHz » à la française partout

- Gravité : détail. Écran : Partager, vérification du fichier.
- Gestes : en, ja, ko, zh-CN ou hi ; lire le bilan.
- Vu : « 44,1 » au lieu de « 44.1 ».
- Cause : `export/ExportCheck.kt:280-284` (virgule écrite en dur).
- Acceptation : « Le bilan écrit la fréquence avec le séparateur de ma langue. »
- Test rouge : `Cherche18LanguesFormatsTest#theExportReportWritesTheRateAsTheLanguageDoes`.

### C18-langues-31 · « Tout télécharger (1 packs…) »

- Gravité : détail. Écran : Bibliothèque.
- Gestes : Ne laisser qu'un pack à télécharger.
- Vu : « (1 packs, 2,0 Mo) ».
- Cause : `library/LibraryScreen.kt:490`.
- Acceptation : « Avec un seul pack, je lis « 1 pack ». »
- Test rouge : `Cherche18LanguesFormatsTest#onePackLeftIsSaidInTheSingular`.

## Complément à un défaut connu (non compté)
* MISC-12 (REP-SYNTHE, « ouvert, doute », prévu à 200 %) : prouvé dès 130 % en français sur les pads d'accords, « Octave 3 » est coupé et le « + » sort de l'écran. Même brique `synth/SynthScreen.kt:876-891`. Test rouge à reprendre : `Cherche18LanguesCoupesTest#theOctaveOfTheChordPadsIsWhole_frenchLargeText`.
* REV-L530 (REP-MORCEAU) : la date des versions d'un morceau est aussi à la française en polonais, turc et chinois (`record/SongVersionsSheet.kt:49`). Retrouvé ici, déjà connu.

## Retirés à la relecture
* Pad Live couché, « grave ↔ a… », « bou… », « cou… » : accepté par écrit (règle `padlive` de `CaptureMatrixTest.kt`). Le bouton rouge couché est rejoint au défaut du bouton rouge.
* « Effets » et « Partager » en hindi, « Écris-moi une ligne » en coréen : même mot, seuls le pluriel ou la politesse changent.

## Soupçons
Pas de preuve jouée, ou preuve insuffisante : à ne pas compter comme défauts.
- « Les 1 derniers écrans et gestes » dans Signaler un problème, `report/BugReportSheet.kt:376-381` : la phrase est fautive avec 1, mais ouvrir la feuille compte déjà des gestes ; pas atteint par un vrai chemin.
- Pluriels polonais (2-4, 5 et plus) et duel arabe là où `trCount` ne sert pas : `projects/ProjectsScreen.kt:310`, `mixer/MixerScreen.kt:1007`, `synth/PianoRoll.kt:1571, 1580`, `rhythm/RhythmScreen.kt:1823`, `guide/TrackSheet.kt:438`.
- Autres « 1 … s » possibles : `library/StyleFamilies.kt:117`, `rhythm/RhythmViewModel.kt:7254, 7281, 7282, 8568`, `projects/ProjectsViewModel.kt:346, 386`, `GuideAnalyzer.kt:567`, `remix/StemBoardRouter.kt:779, 782`.
- Chiffres arabes d'un téléphone ar-EG (même cause que le défaut des deux sortes de chiffres) dans une vingtaine d'autres `format` sans langue : `padlive/PadLiveScreen.kt:1156`, `ui/AppRoot.kt:1630, 1632`, `library/LibraryScreen.kt:310`, `remix/RemixScreen.kt:1105, 1129, 1130, 1229`, `remix/CutWave.kt:668`, etc. `grep '".format('` les donne tous.
- Français à 200 % : barre du haut (« Annuler », « Rétablir », « Partager » en « … » sur 37 écrans), « Pads d'accords » cassé, lignes perdues dans la feuille des accords, « Appliquer à tout le morceau », « Baisser le volume général ».
- Téléphone couché à 130 % : « Refaire », « Garder » (prise au clavier), « Notes », « Effets » (cases remix) cassés en deux ; en allemand et en néerlandais à 100 %, outils de coupe en « … ».
- Titre arabe du Pad Live (« Pad المباشر ») coupé sur 12 écrans, mais dessiné de gauche à droite par l'outil.
- Noms cités entre guillemets restés différents du bouton : « Sub » (hi, ja), « Arpège » (ar), « Supersaw » (hi), « Tempo » (pt-BR), « Drive » (ja, `Effects.kt:104, 261`).
- Tri des packs par le nom français brut dans les autres langues : `library/LibraryScreen.kt:493`.
- Page des licences écrite seulement en fr, en, nl : `LicensesScreen.kt:38, 40, 43` (écran non atteint pendant la recherche).

## Vu ailleurs
* Banc : `LayoutScan.kt:380, 398, 431` met en forme une phrase qui contient déjà un « % » ; le balayage de `PadLiveScreenshotTest.padLiveFilter` plante (`UnknownFormatConversionException`) au lieu de rendre son constat.
* Banc : `LanguagesScanTest.kt:68` joue les grandes tailles de texte sur 800 dp pour les écrans hors Mode simple : 130 % et 200 % sur un téléphone ne sont presque pas couverts.

## Balayages propres
* 14 langues à 100 % sur 360 dp ; de, en, fr à 130 % ; fr à 200 % ; de sur 320 dp ; couché : de, fr, nl à 100 %, fr à 130 %.
* Formes du pluriel de `trCount` complètes ; aucun `%` invalide (1 151 appels) ; aucune écriture étrangère à la langue ; aucune clé en double contradictoire.
* Aucun bouton sans aucun nom sur les écrans dessinés ; rien de neuf en taille de touche, en contraste ni en chevauchement (le reste est au recensement accepté).

## Pas regardé
* Mise en page de droite à gauche (arabe) : l'outil dessine de gauche à droite, quatre essais sans résultat fiable.
* TalkBack réel, vraies barres du système, appel entrant, appli tuée, stockage plein : pas de téléphone ici.
* Tablettes ; 200 % hors français ; relecture par un natif de chaque langue.

Total : 0 grave, 16 gênes, 15 détails, 10 soupçons
