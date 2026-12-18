# Tour 10 : tri de la revue des écrans

Source : `docs/audits/ultra/sieges/tour-10/ecrans/rapport-ecrans.md` et ses annexes 1 à 6 (code testé `59b13ad4`).
Plan de référence : `PLAN-TOUR-10.md` (branche `eq/plan-tour-10`, `8f34dd02`), § 2 et § 3.
Lecteur-trieur, aucun code de l'appli modifié.

Abréviations de chemins :
- A/ = `app/src/main/java/com/pocketstudio/app/`
- T/ = tests de l'appli
- M/ = `project-model/…/main`
- I/ = ressources i18n (`I/<langue>/*.json`)
- U/ = `ui-components/src/main/java/com/pocketstudio/ui/`

Gravités : grave, moyen, léger, comme dans le rapport. Un défaut déjà regroupé par le rapport (par exemple « moyen 2 » qui couvre T1, T4 à T7, T18) est trié comme une seule ligne, avec ses écrans en détail.

## 1. Les défauts, leur phrase et leurs fichiers

Colonne « Lot » : nom du lot de la partie 4. « après Lx » veut dire que le fichier appartient à un lot en vol : on rejoue la capture une fois ce lot entré, et on ne trie qu'ensuite (partie 2).

### Graves (7)

| Id | Gravité | Phrase d'acceptation | Fichiers | Lot |
|---|---|---|---|---|
| G-1 | grave | « En grande police, sous "Décaler la prise", je lis −50, −5, +5, +50 sur une ligne, dans quatre boutons de même taille. » | A/audiotracks/AudioTracksScreen.kt | T10-POLICE |
| G-2 | grave | « En paysage, la grande carte de l'accueil me dit quel morceau je reprends et je peux le rouvrir d'une touche. » | A/onboarding/LaunchChoice.kt | après L4 |
| G-3 | grave | « En grande police, je lis en entier le bouton qui lance l'enregistrement et celui qui garde la prise. » | A/record/RecordBar.kt | après L2 |
| G-4 | grave | « En grande police, aucun mot n'est coupé au milieu dans les boutons du Live (Générer, De l'appareil). » | A/session/LivePadsCard.kt | T10-POLICE |
| G-5 | grave | « Avec les étiquettes d'aide en grande police, chaque étiquette est lisible et ne couvre ni une autre étiquette ni son bouton. » | A/learn/Spotlight.kt, A/ui/PlayStrip.kt | T10-AIDE |
| G-6 | grave | « Dans les effets d'une piste, chaque réglage a un seul curseur, et je vois la carte entière. » | A/mixer/EffectsBox.kt (paramètres lus dans M/Effects.kt, sans le modifier) | T10-COULEURS |
| G-7 | moyen (proposé, voir § 3) | « Quand je dépose une voix, la phrase me dit que ma voix se cale sur le tempo de mon morceau, avec les deux nombres justes. » | A/remix/RemixScreen.kt:527, plus sa clé dans I/*/mixer.json | T10-MOTS |

### Moyens (32)

| Id | Phrase d'acceptation | Fichiers | Lot |
|---|---|---|---|
| mo1 | « En grande police, je lis le nom de chaque partie (Session, Structure, bande d'accords, guide). » | A/session/SessionScreen.kt, A/ui/PartHeader.kt, A/session/SongChords.kt | après L4 (la part SongChords reste dans T10-COULEURS) |
| mo2 | « Le vert ne veut dire que "ça joue" ou "bon niveau" : une puce choisie ou un bouton d'action n'est jamais vert. » Écrans : effets (T1), Répéter 1/16, Freinage, Sans graves (T4), piste choisie (T5), « Appliquer à tout le morceau », carte « Le morceau », carte Réverbe (T6), « Écouter seule » (T7), assistant Acid et effets du synthé (T18). | A/mixer/EffectsBox.kt, A/mixer/EffectsPanel.kt, A/mixer/QuickFx.kt, A/live/LiveFx.kt, A/live/LiveFxUi.kt, A/session/SongChords.kt, A/rhythm/AloneListen.kt, A/guide/TrackSheet.kt, A/mixer/WhatPlays.kt ; T18 : A/library/WizardScreen.kt (L4) | T10-COULEURS (T18 après L4) |
| mo3 | « Je ne vois que deux couleurs d'accent sur les boutons : pas de jaune, de violet ni de bleu en plus. » Écrans : titres de familles d'effets (T2), cartes de l'accueil et du choix de mode (MISC-18), carte Nouveau morceau (T12). | A/mixer/EffectsPanel.kt, A/ui/ModeChoice.kt ; A/onboarding/LaunchChoice.kt et A/projects/NewProjectPage.kt (L4) | T10-COULEURS (ModeChoice dans T10-AIDE, le reste après L4) |
| mo4 | « Je ne lis jamais "projet" pour mon morceau (sauf "Mes projets"). » | A/projects/ProjectsScreen.kt, A/export/SaveProjectZip.kt, A/settings/SettingsScreen.kt ; A/export/ShareSheet.kt (L4) | T10-MOTS (ShareSheet après L4) |
| mo5 | « La même action s'appelle partout "Partager" : je ne lis ni "Renvoyer" ni "l'export". » | A/export/MyExports.kt, A/guide/GuideViewModel.kt, A/guide/GuidePanel.kt | T10-MOTS |
| mo6 | « Une rangée de puces coupée montre un fondu ou "→ n autres". » (taille normale, D09, D10, B08, B09, D11) | U/FadingScroll.kt, U/ScrollHint.kt, et chaque écran appelant | T10-PLACE (les écrans des autres lots se font dans leur lot) |
| mo7 | Même phrase qu'en mo6, en grande police : effets, chance, rythme, MIDI, vidéo, feuille basse. | U/FadingScroll.kt, U/ScrollHint.kt ; écrans : A/mixer/EffectsBox.kt, A/midi/ControllerUi.kt, A/guide/TrackSheet.kt ; A/rhythm/RhythmScreen.kt (L6) | T10-PLACE (EffectsBox, TrackSheet dans T10-COULEURS ; ControllerUi dans T10-POLICE ; Rythme après L6) |
| mo8 | « Dans le Live, "Chanson" est traduit dans ma langue. » | I/*/ (clé de A/live/LiveRemixCells.kt) | T10-MOTS |
| mo9 | « Je ne lis aucun mot anglais dans l'appli en français (Solo on, Kick importé, noms de pads). » | I/*/ (textes de A/ui/PlayStrip.kt et des pads) | T10-MOTS (fichiers I/ seulement ; si une clé doit changer dans PlayStrip, T10-AIDE la fait) |
| mo10 | « Le mot d'état de chaque ligne de Session se lit en entier, dans toutes les langues. » | A/session/SessionScreen.kt | après L4 |
| mo11 | « Sur un petit téléphone, je lis le titre et "Défi" en haut des pads du Live. » | A/padlive/PadLiveScreen.kt | après L2 |
| mo12 | « Sur un très grand téléphone, la grille des pads remplit l'écran. » | A/padlive/PadLiveScreen.kt | après L2 |
| mo13 | « Sur un petit écran, je lis le nom de chaque pad. » | A/padlive/PadLiveScreen.kt | après L2 |
| mo14 | « En grande police, les barres d'outils du piano roll gardent des boutons entiers et de même taille. » | A/synth/PianoRoll.kt | doublon de F115 (L3) |
| mo15 | « En grande police, je lis en entier Effets, Grille, Rec, Notes dans la barre des modes du Live. » | A/live/LiveScreen.kt | doublon de LIVE-200 (L2) |
| mo16 | « En grande police, le badge du mode Pro se lit en entier. » | A/ui/ModeChoice.kt | T10-AIDE |
| mo17 | « Sur chaque carte "Ta prise", "Remettre en rythme" a la même taille. » | A/record/Takes.kt | T10-POLICE |
| mo18 | « En néerlandais et en grande police, "Ongedaan maken" a la taille de ses voisins dans la barre du bas. » | A/ui/AppRoot.kt | doublon de V10 (L4) |
| mo19 | « En grande police, les noms des réglages MIDI se lisent en entier. » | A/midi/KnobPages.kt, A/midi/ControllerUi.kt | T10-POLICE |
| mo20 | « En grande police, l'en-tête d'Acid tient sur une ligne et ses rangées montrent la suite. » | A/acid/AcidScreen.kt | après L2 |
| mo21 | « En néerlandais et en grande police, aucun mot n'est cassé dans la bibliothèque. » | A/library/SoundShelfBrowser.kt, A/library/LibraryScreen.kt | T10-POLICE |
| mo22 | « En néerlandais et en grande police, "Automatiseren" a la taille de "Wat speelt". » | A/mixer/MixerScreen.kt | doublon de T35 (L3) |
| mo23 | « En néerlandais et en grande police, "Geluidsbestand" a la taille de "Nieuwe opname". » | A/audiotracks/AudioTracksScreen.kt | T10-POLICE |
| mo24 | « Avec tous les effets du Live ouverts, chaque curseur a sa place. » | A/live/LiveFxUi.kt | T10-COULEURS |
| mo25 | « Je lis les noms en entier, ou je peux les lire en touchant le nom (Charley ouvert, Voix · Ma chanson). » | U/RollingText.kt, U/SoundTile.kt ; écrans de A/library/ | T10-PLACE (LibraryScreen dans T10-POLICE ; barre du haut après L4) |
| mo26 | « En mode Simple, je ne lis ni Hz, ni dB, ni "mes.", ni "Acid 303". » | A/ui/UnderTopBar.kt (« mes. »), A/remix/CutScreen.kt, A/mixer/SimpleMix.kt (dB) | T10-PLACE (UnderTopBar, CutScreen) et T10-POLICE (SimpleMix) |
| mo27 | « Chaque action a une forme de bouton comme ses voisins, pas du texte orange nu. » (D19, B16 : part_sheet, pad_sound, library_queue, masterpro_panel, my_sounds_edit, midi, Rythme) | U/LinkRow.kt et chaque écran : trop dispersé pour un lot | tour de correction, à éclater par fichier |
| mo28 | « Sur Découper, les tuiles 4 à 6 ne passent pas sous la rangée Phrases / Au temps, ou un fondu montre la suite. » | A/remix/CutScreen.kt | T10-PLACE |
| mo29 | « Une piste garde la même couleur partout (Stems, Remix). » | A/remix/RemixScreen.kt, U/TrackChip.kt (à confirmer au rejeu) | T10-MOTS (RemixScreen) |
| mo30 | Trois phrases. « La feuille "Coup 9" descend jusqu'en bas. » « Le curseur Déclin de Plaits a une seule poignée. » « La boîte Remix a une marge sur les côtés. » | A/rhythm/KitAndPadSheets.kt ; A/synth/SynthScreen.kt ; A/remix/RemixScreen.kt | T10-PLACE (KitAndPadSheets, SynthScreen) et T10-MOTS (RemixScreen) |
| mo31 | Divers : MISC-05, 06, 07, 10, 11, 12, 16 (lignes à part ci-dessous). | voir annexe 6 | voir lignes MISC |
| mo32 | Tablettes : T3, T8, T9 (lignes à part ci-dessous). | voir annexe 5 | voir lignes T |

### Lignes de l'annexe 6 et de l'annexe 5 sorties des regroupements

| Id | Gravité | Phrase d'acceptation | Fichiers | Lot |
|---|---|---|---|---|
| MISC-04 / léger 1 | léger | « Sur Partager, un indice me dit qu'il y a un bouton plus bas. » | A/export/ShareSheet.kt | après L4 (N23 touche le même écran) |
| MISC-05 | moyen | « En grande police, la carte Pro se lit en entier et je peux fermer le choix du mode. » | A/ui/ModeChoice.kt | T10-AIDE |
| MISC-06 | moyen | « La bannière du guide tient sur une ligne. » | A/guide/GuidePanel.kt | T10-MOTS |
| MISC-07 | moyen | « Je ne vois qu'un ▶, un Partager et un ⋮ par écran (principe 14). » | A/ui/ThumbBar.kt, A/ui/AppSpaces.kt ; A/ui/TopBar.kt (L4) | T10-AIDE (TopBar après L4) |
| MISC-10 | moyen | « En mode Simple et en grande police, le nom du morceau est dans la barre du haut. » | A/ui/TopBar.kt | après L4 |
| MISC-11 | moyen | « À 200 %, je lis "Mes fichiers" en entier sur Partager. » | A/export/ShareSheet.kt | après L4 |
| MISC-12 | moyen | « En mode Simple et en grande police, je lis "Octave :" en entier. » | A/ui/AppRoot.kt | après L4 |
| MISC-13 | moyen | « En paysage, la carte coupée de Plus montre qu'il y a une suite. » | A/ui/AppSpaces.kt | T10-AIDE |
| MISC-14 | léger | « L'onglet des pages audio s'appelle "Audio", sans "‹". » | A/audiotracks/AudioTracksScreen.kt ; A/ui/AppRoot.kt (L4) | T10-POLICE |
| MISC-16 | moyen | « L'aide dit "Rythme" comme le bouton qu'elle montre. » | A/learn/Spotlight.kt, A/ui/PlayStrip.kt | T10-AIDE |
| MISC-17 | léger | « Je ne lis pas "tuto Facile" : le mode s'appelle Simple partout. » | A/ui/ModeChoice.kt ; A/synth/PianoRoll.kt (L3) | T10-AIDE (PianoRoll après L3) |
| MISC-19 | léger | « "Claquement de mains" a la taille de ses voisins. » | A/rhythm/RhythmScreen.kt | après L6 |
| MISC-20 | léger | « En grande police, la mesure s'écrit en entier sous la barre du haut. » | A/ui/UnderTopBar.kt, A/ui/PlayStrip.kt | T10-AIDE |
| MISC-21 | léger | « Le bouton Plus a le même signe partout (⋮). » | A/ui/ThumbBar.kt, A/ui/Spaces.kt, A/ui/AppSpaces.kt | T10-AIDE |
| MISC-22 | léger | « Sur la feuille de la basse, la rangée "Quand" montre la suite. » | A/guide/TrackSheet.kt | T10-COULEURS |
| MISC-23 | léger | « En mode Simple, Plus ne montre pas la tuile Recette. » | A/ui/AppSpaces.kt ; A/ui/TopBar.kt (L4) | T10-AIDE |
| MISC-24 | léger | « En turc, "Tuner" est traduit. » | A/analysis/AnalysisViews.kt (clé) et I/tr/ | T10-PLACE |
| A4-G6 | moyen | « En grande police, la bande Jouer dit en entier qui est en solo. » | A/ui/PlayStrip.kt | T10-AIDE |
| T3 | moyen | « Sur tablette, la recherche de sons montre les noms en entier. » | A/library/LibraryScreen.kt | T10-POLICE |
| T8 | moyen | « Sur tablette, les tranches du mixeur occupent la largeur. » | A/mixer/Console.kt, A/mixer/SimpleMix.kt | T10-PLACE (SimpleMix dans T10-POLICE) |
| T9 | moyen | « Sur tablette, la grille du piano roll remplit la hauteur. » | A/synth/PianoRoll.kt | après L3 |
| T10 | léger | « En paysage sur tablette, Remix, Instruments réels et l'accordeur occupent l'écran. » | A/remix/RemixScreen.kt, A/instruments/RealInstruments.kt, A/analysis/AnalysisViews.kt ; Acid (L2) | T10-PLACE (RemixScreen dans T10-MOTS ; Acid après L2) |
| T11 | léger | « Les cartes de l'accueil ont la même forme. » | A/onboarding/LaunchChoice.kt | après L4 |
| T13 | léger | « Sur l'écran Sons du synthé, "Effets →" se lit en entier. » | A/synth/SynthScreen.kt | T10-PLACE |
| T14 | léger | « Le nom d'un effet tient sur une ligne. » | A/mixer/EffectsBox.kt | T10-COULEURS |
| T15 | léger | « Le nom du morceau dans la barre du haut n'est coupé que si la place manque vraiment. » | A/ui/TopBar.kt | après L4 |
| T16 | léger | « Sur le panneau MIDI, "Changer" est aligné avec ses voisins. » | A/midi/ControllerUi.kt, A/midi/KnobHintUi.kt | T10-POLICE |
| T17 | léger | « En paysage sur tablette, le clavier a une taille jouable. » | A/synth/ScaleKeys.kt | après L3 |

### Légers de l'annexe 4 (police 130 %)

| Id | Phrase d'acceptation | Fichiers | Lot |
|---|---|---|---|
| A4-L2 | « "50 %" tient sur une ligne dans une case de pas. » | A/rhythm/RhythmScreen.kt | après L6 |
| A4-L3 | « Dans la boîte d'effets, aucun texte ne passe sur un curseur. » | A/mixer/EffectsBox.kt | T10-COULEURS |
| A4-L4 | « Les étiquettes des versions tiennent sur deux lignes au plus. » | A/record/SongVersionsSheet.kt | T10-POLICE |
| A4-L5 | « Les sous-titres d'Instruments réels, d'Ajouter une piste et des styles se lisent en entier. » | A/synth/TrackAdd.kt, A/instruments/RealInstruments.kt ; NewProjectPage (L4) | T10-POLICE (RealInstruments dans T10-PLACE ; NewProjectPage après L4) |
| A4-L6 | « "Changer le son" tient sur une ligne. » | A/padlive/PadModes.kt | T10-PLACE |
| A4-L7 | « Au mixage de la batterie, je lis "Charley" en entier. » | A/mixer/SimpleMix.kt | T10-POLICE |
| A4-L8 | « "Trommelrand" a la taille de ses voisins. » | A/rhythm/RhythmScreen.kt | après L6 |
| A4-L9 | « En néerlandais, le titre de Bienvenue tient sur deux lignes. » | A/onboarding/Welcome.kt | après L4 |
| A4-L10 | « En néerlandais, "Mezelf horen" a de l'air dans son bouton. » | A/audiotracks/AudioTracksScreen.kt | T10-POLICE |

Les légers 12 à 24 du rapport (langues et tailles, racines A et B, divers, tablettes) sont des regroupements d'annexe. Leurs lignes utiles sont reprises au-dessus quand elles ont un fichier libre. Le reste va au tour de correction avec mo27.

### Défauts du banc (pas de l'appli)

| Id | Constat | Fichier du banc | Lot |
|---|---|---|---|
| BANC-1 | Bienvenue blanc sur blanc : le test ne pose aucun fond. | T/…/BrandTest.kt:368 | après L5 (banc) |
| BANC-2 | Mix simple tout blanc : même cause. | T/…/Tour9MixCapturesTest.kt:62 (aussi le fond de MISC-15) | après L5 (banc) |
| BANC-3 | « INSTRUMENT_BOIS » : le test met l'id en majuscules. | T/…/ScreenshotTest.kt:1223 | après L5 (banc) |
| BANC-4 | Aucune capture en russe. | jeu de captures i18n (I18nScreenshotTest) | après L5 (banc) |

## 2. Doublons et lots en vol

Doublons d'un défaut du plan (§ 2), à ne pas rouvrir :

| Ici | Doublon de | Lot du plan |
|---|---|---|
| mo14 (barres du piano roll à 130 %) | F115 (et D06a) | L3 |
| mo15 (barre des modes du Live à 130 %) | LIVE-200 | L2 |
| mo18 (barre du bas nl, « Ongedaan maken ») | V10 | L4 |
| mo22 (mixeur nl, « Automatiseren ») | T35 | L3 |

Doublons internes au rapport, déjà fusionnés dans une seule ligne ci-dessus :
- MISC-03 = G-2 ;
- MISC-08 = mo4 ;
- MISC-09 = mo5 ;
- annexe 4 G1 = mo1, G2 = G-3, G3 = G-4, G4 = G-1, G5 = G-5 ;
- annexe 4 M1 à M10 = mo14 à mo23 ;
- T1, T4 à T7, T18 = mo2 ;
- T2, T12, MISC-18 = mo3.

Dans les fichiers d'un lot en vol, à rejouer après son entrée puis à trier :
- **après L2** : G-3, mo11, mo12, mo13, mo20, la part Acid de T10.
- **après L3** : T9, T17, la part PianoRoll de MISC-17.
- **après L4** (14 lignes) : G-2, mo1, mo10, MISC-04, MISC-10, MISC-11, MISC-12, T11, T15, A4-L9, et les parts L4 de mo3, mo4, MISC-07, MISC-23, T18, A4-L5.
- **après L6** : MISC-19, A4-L2, A4-L8, la part Rythme de mo7.
- **après L5 (banc)** : BANC-1 à BANC-4.

## 3. Les graves : rejouables ? banc ou appli ?

Les sept graves sont rejouables, et tous sont des défauts de l'appli. Aucun ne vient du banc. Chacun se rejoue avec une capture existante, sans siège.

- **G-1** : appli. Se rejoue avec la capture `scale130_fr_audio_tracks` (UiScaleScreenshotTest). Les boutons −50/−5/+5/+50 ont une largeur fixe qui casse à 1,3 (principe 16).
- **G-2** : appli. Se rejoue avec `nav_land_launch` (NavScreenshotTest:117, `launch()`, préfixe `land_`). La même mise en place en portrait montre la carte pleine : c'est la mise en page paysage de LaunchChoice, pas une donnée vide du test. Après L4.
- **G-3** : appli. Se rejoue avec `scale130_fr_record_bar`. Après L2.
- **G-4** : appli. Se rejoue avec `scale130_fr_live_pads`. Les mots sont cassés dans LivePadsCard, qui n'est pas un fichier de L2.
- **G-5** : appli. Se rejoue avec `help_labels` à 130 % (Spotlight et PlayStrip). Les étiquettes sont placées en position fixe sans tenir compte de leur taille.
- **G-6** : appli. Se rejoue avec `ScreenshotTest.mixerEffects()` (ScreenshotTest.kt:1421, w400dp-h1300dp, touche `fx_chip_0_1`, inserts COMPRESSOR et EQ). Les deux réglages nommés « Temps » viennent de M/Effects.kt:272/279/486. La boîte les dessine l'un sur l'autre, et la carte est coupée par la hauteur.
- **G-7** : appli, texte seul. Les nombres sont justes : songBpm 120 suit projectBpm 174. C'est la phrase qui trompe (« projet », et le sens du « suit »). Gravité proposée : moyen, car rien n'est cassé ni perdu. Phrase proposée : « La chanson (120 BPM) se cale sur le tempo de ton morceau (174 BPM), sans changer de hauteur. »

Preuves « banc » : les trois défauts du banc (BANC-1 à 3) sont prouvés par la lecture du test, sans banc, dans la critique à l'aveugle du rapport. Le test ne pose pas de fond, ou met l'id en majuscules, et l'appli fait autrement. Aucun grave n'est rangé « banc ».

Une capture est le banc de L5 (UiScaleScreenshotTest et ScreenshotTest), donc un lot ne la modifie pas. Il prouve son rouge et son vert par son propre test `Tour10<Lot>…Test.kt` à fontScale 1,3, qui lit la mise en page : nombre de lignes, coupure, chevauchement des bornes.

## 4. Lots pleins

Règles communes, tirées du § 3 du plan :
- branche `eq/tour-10-<lot>` ;
- tests neufs dans `T/…/Tour10<Lot>…Test.kt` ;
- textes neufs dans `I/<langue>/tour10<lot>.json`, plus une ligne dans `I18n.AREAS` ;
- `app/screenshots/` n'est à personne ;
- U/Pace.kt est en lecture seule ;
- DECISIONS, PROGRESS, REVIEW et THIRD_PARTY sont au chef.

Interdits pour tous les lots :
- les fichiers de L2, L3, L4, L5 et L6 (listés au § 2 du plan) ;
- les fichiers d'un autre lot ci-dessous ;
- U/Theme.kt ;
- M/Effects.kt (lecture seule).

Chaque lot vise le tour de correction, après P4 (les lots neufs y vont, d'après le plan).

### T10-POLICE : grande police et mise en page (14 défauts)

Défauts : G-1, G-4, mo17, mo19, mo21, mo23, T3, T16, MISC-14 (part AudioTracks), A4-L4, A4-L5 (part TrackAdd), A4-L7, A4-L10, plus la part dB de mo26 dans SimpleMix.

Fichiers permis :
- A/audiotracks/AudioTracksScreen.kt
- A/session/LivePadsCard.kt
- A/record/Takes.kt
- A/record/SongVersionsSheet.kt
- A/midi/KnobPages.kt
- A/midi/ControllerUi.kt
- A/midi/KnobHintUi.kt
- A/library/SoundShelfBrowser.kt
- A/library/LibraryScreen.kt
- A/synth/TrackAdd.kt
- A/mixer/SimpleMix.kt
- I/<langue>/tour10police.json
- T/…/Tour10Police*Test.kt

Interdits : A/record/RecordBar.kt (L2), A/ui/AppRoot.kt (L4), U/*.

Tests de fin : `./gradlew :app:testDebugUnitTest --tests '*Tour10Police*'`. Le test rend chaque écran touché à fontScale 1,3, en fr et en nl, et vérifie que :
- chaque bouton cité tient sur une ligne, sans « … » ;
- les quatre boutons de G-1 ont la même hauteur ;
- tous les « Remettre en rythme » ont la même taille.

Ajouter `verifyRoborazziDebug` limité à ces écrans. On regarde soi-même les captures avant et après.

### T10-COULEURS : vert, accents et effets (9 défauts, 14 avec le détail de mo2)

Défauts : G-6, mo2 (T1, T4 à T7), mo3 (part EffectsPanel, T2), mo7 (part EffectsBox et TrackSheet), mo24, MISC-22, T14, A4-L3, mo1 (part SongChords).

Fichiers permis :
- A/mixer/EffectsBox.kt
- A/mixer/EffectsPanel.kt
- A/mixer/QuickFx.kt
- A/mixer/WhatPlays.kt
- A/live/LiveFx.kt
- A/live/LiveFxUi.kt
- A/session/SongChords.kt
- A/rhythm/AloneListen.kt
- A/guide/TrackSheet.kt
- I/<langue>/tour10couleurs.json
- T/…/Tour10Couleurs*Test.kt

Interdits :
- A/mixer/MixerScreen.kt (L3), A/library/WizardScreen.kt (L4), A/ui/ModeChoice.kt (T10-AIDE) ;
- U/Theme.kt : on prend les couleurs existantes, sans en créer.

Tests de fin : `--tests '*Tour10Couleurs*'`. Les tests vérifient trois choses :
- aucune puce choisie et aucun bouton d'action ne prend la couleur « joue » (lecture des couleurs de fond par les sémantiques ou par un témoin de couleur) ;
- `mixerEffects` : un seul curseur par réglage, et la carte est entière dans la hauteur ;
- la boîte d'effets à 1,3 : aucun texte ne chevauche un curseur.

### T10-MOTS : lexique et textes (9 défauts)

Défauts : G-7, mo4 (hors ShareSheet), mo5, mo8, mo9, mo29, mo30 (boîte Remix), MISC-06 et T10 (part Remix).

Fichiers permis :
- A/remix/RemixScreen.kt
- A/export/MyExports.kt
- A/export/SaveProjectZip.kt
- A/projects/ProjectsScreen.kt
- A/settings/SettingsScreen.kt
- A/guide/GuideViewModel.kt
- A/guide/GuidePanel.kt
- A/live/LiveRemixCells.kt (clé « Chanson » seulement)
- les fichiers I/*/ existants qui portent ces clés (seul lot autorisé à les modifier)
- I/<langue>/tour10mots.json
- T/…/Tour10Mots*Test.kt

Interdits :
- A/export/ShareSheet.kt (L4) ;
- A/ui/PlayStrip.kt (T10-AIDE) : s'il faut changer une clé, on la demande à T10-AIDE.

Tests de fin : `--tests '*Tour10Mots*'`, plus le test de lexique existant. Les tests vérifient trois choses :
- aucun texte visible ne contient « projet » (sauf « Mes projets »), « Renvoyer » ni « export » ;
- la phrase de G-7 avec les deux tempos ;
- « Chanson », « Solo » et les noms de pads sont traduits dans chaque langue.

### T10-AIDE : aide et navigation (12 défauts)

Défauts : G-5, A4-G6, mo16, MISC-05, MISC-07 (hors TopBar), MISC-13, MISC-16, MISC-17 (part ModeChoice), MISC-20, MISC-21, MISC-23 (hors TopBar), et mo3 (part ModeChoice, MISC-18).

Fichiers permis :
- A/learn/Spotlight.kt
- A/ui/PlayStrip.kt
- A/ui/ModeChoice.kt
- A/ui/ThumbBar.kt
- A/ui/AppSpaces.kt
- A/ui/Spaces.kt
- I/<langue>/tour10aide.json
- T/…/Tour10Aide*Test.kt

Interdits : A/ui/TopBar.kt et A/ui/AppRoot.kt (L4), A/ui/UnderTopBar.kt (T10-PLACE).

MISC-20 touche aussi UnderTopBar : la part PlayStrip se fait ici, la part UnderTopBar dans T10-PLACE.

Tests de fin : `--tests '*Tour10Aide*'`. Les tests vérifient quatre choses :
- les étiquettes d'aide à 1,3 en fr et en nl, en Simple et en Complet : aucune intersection des bornes entre deux étiquettes, ni entre une étiquette et son bouton ;
- un seul ▶, un seul Partager et un seul ⋮ par espace ;
- la même icône Plus partout ;
- en Simple, pas de tuile Recette.

### T10-PLACE : place, rangées coupées et tablettes (13 défauts)

Défauts : mo6, mo7 (composant), mo25, mo26 (UnderTopBar, CutScreen), mo28, mo30 (Coup 9, Plaits), T8 (Console), T10 (RealInstruments, accordeur), T13, MISC-20 (part UnderTopBar), MISC-24, A4-L6, A4-L5 (part RealInstruments).

Fichiers permis :
- U/FadingScroll.kt
- U/ScrollHint.kt
- U/RollingText.kt
- U/SoundTile.kt
- A/ui/UnderTopBar.kt
- A/remix/CutScreen.kt
- A/rhythm/KitAndPadSheets.kt
- A/synth/SynthScreen.kt
- A/mixer/Console.kt
- A/instruments/RealInstruments.kt
- A/analysis/AnalysisViews.kt
- A/padlive/PadModes.kt
- I/<langue>/tour10place.json
- T/…/Tour10Place*Test.kt

Interdits :
- A/padlive/PadLiveScreen.kt (L2), A/rhythm/RhythmScreen.kt (L6) ;
- les écrans des autres lots : ils branchent eux-mêmes le fondu sur leurs rangées.

Tests de fin : `--tests '*Tour10Place*'`, plus les tests des composants U/ touchés. Les tests vérifient quatre choses :
- une rangée qui dépasse montre l'indice (fondu ou « → n autres ») ;
- Découper : les tuiles 4 à 6 ne passent pas sous la rangée ;
- Plaits : une seule poignée sur Déclin ;
- en Simple, ni Hz, ni dB, ni « mes. ».

### T10-SUITE-L4 : après l'entrée de L4 (14 lignes)

Ce lot regroupe les lignes « après L4 » de la partie 2. On le rejoue d'abord sur l'intégration avec L4 entré, et on garde seulement ce qui reste.

Fichiers permis (ceux de L4, une fois L4 fermé) :
- A/onboarding/LaunchChoice.kt
- A/onboarding/Welcome.kt
- A/ui/TopBar.kt
- A/ui/AppRoot.kt
- A/ui/PartHeader.kt
- A/session/SessionScreen.kt
- A/export/ShareSheet.kt
- A/projects/NewProjectPage.kt
- A/library/WizardScreen.kt
- T/…/Tour10SuiteL4*Test.kt

Tests de fin : `--tests '*Tour10SuiteL4*'`. Les tests vérifient quatre choses :
- en paysage, la carte Continuer a un titre, un nom et une action ;
- à 1,3, les noms des parties et le nom du morceau se lisent en entier ;
- Partager montre un indice quand il y a une suite ;
- « Mes fichiers » est lisible à 200 %.

### Vont au tour de correction sans lot propre (moins de 6 par zone)

- après L2 : G-3, mo11, mo12, mo13, mo20, Acid (T10) ;
- après L3 : T9, T17, MISC-17 (PianoRoll) ;
- après L6 : MISC-19, A4-L2, A4-L8, mo7 (Rythme) ;
- mo27 (actions en texte nu), trop dispersé : à éclater par fichier quand les lots ci-dessus sont fermés ;
- BANC-1 à BANC-4 : au banc, après L5.

## Compteur

- Lots : 6 (T10-POLICE, T10-COULEURS, T10-MOTS, T10-AIDE, T10-PLACE, T10-SUITE-L4).
- Doublons du plan : 4 (F115, LIVE-200, V10, T35).
- Graves rejouables : 7 sur 7, tous de l'appli (G-7 proposé en moyen).
- Défauts du banc : 4, au banc après L5.

## Ce qui n'est pas vert

- Rien n'est rejoué dans ce tri : les verdicts viennent de la lecture du code et des tests, pas d'un rejeu.
- Deux fichiers sont à confirmer au rejeu : U/TrackChip.kt pour mo29, et A/synth/SynthScreen.kt pour le curseur Plaits de mo30.
- mo27 n'a pas de lot : il touche trop d'écrans de lots différents.
