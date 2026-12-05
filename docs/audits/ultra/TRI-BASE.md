# TRI-BASE : les 963 clés « nouveau » de base.tsv regroupées en défauts uniques

Lecteur-trieur, 2026-12-05, base `ccr-80af1a1b-mn0wec` (`216e3905`). Aucun code touché. Détail clé par clé : `TRI-BASE.tsv`.

## Compteur (défauts uniques, vus de l'utilisateur)

- Bugs déjà corrigés (preuve citée) : **43** défauts (79 clés)
- Faux défauts ou voulus (banc 7, voulu 4, idée 6) : **17** (22 clés)
- Bugs encore à corriger : **513** (862 clés) : 12 bloquants, 58 graves, 287 gênes, 156 détails

Total : 573 défauts uniques pour 963 clés (≈ 1.7 clés par défaut).

## Méthode et limites

- Descriptions reprises des rapports des sièges (`sieges/tour-0` à `tour-9`) avec la même lecture que `scripts/bench/fuse-reports.py` ; 959 clés retrouvées, 4 clés du tour 0/4 sans texte (classées ouvertes).
- Tri par zone (7 trieurs), puis fusion entre zones (60 groupes absorbés, gravité = la pire des membres).
- « corrigé » = ligne de `corrections.tsv` / `verdicts.tsv`, test nommé ou lecture du code actuel citée ; certaines lignes sources sont « tenté » (pas encore constaté par un testeur neuf) : c'est écrit dans la preuve. En cas de doute : ouvert.
- Limite : le clone n'a que 295 commits, la recherche dans l'historique a peu servi ; beaucoup de défauts des tours 0 à 6 sont peut-être corrigés par des refontes sans preuve écrite : ils restent ouverts. Un rejeu des groupes ouverts des tours 0-6 sur la version actuelle ferait sans doute baisser le compte.

## Contrôles

- Chaque clé « nouveau » de départ apparaît exactement une fois dans TRI-BASE.tsv : **OK** (963 lignes / 963 clés).
- Totaux du compteur = somme des groupes ; groupes ouverts par gravité = groupes ouverts : **OK**.
- Chaque groupe ouvert dans exactement un lot, aucun fichier dans deux lots (hors séries séquentielles) : **OK**.
- base.tsv : 101 clés passées de « nouveau » à corrigé/banc/voulu/idée, preuve en note.

## Lots proposés (42)

Séquentiels : tuto L01, L28, L29, L30, L40, L41 (un seul à la fois) ; SessionScreen L13 puis L34 ; CutScreen L17 puis L35 ; PianoRoll L03 puis L37 ; TopBar L25 puis L42. Textes traduits hors tuto : L36, L38, L39 (par langue).

| lot | titre | B/G/gêne/détail | fichiers | groupes |
|---|---|---|---|---|
| L01 | Tuto 1/6 (séquentiel) | 4/8/4/0 | PM/resources/i18n/*/tuto*.json ; PM/resources/tutos/*.json ; A/learn/Spotlight.kt ; A/tuto/TutoController.kt ; A/tuto/TutoPanel.kt ; A/tuto/TutoResume.kt ; PM/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt ; PM/kotlin/com/pocketstudio/model/tuto/TutoCourse.kt ; PM/kotlin/com/pocketstudio/model/tuto/TutoKit.kt ; A/tuto/TutoReadability.kt ; A/guide/GuideChecks.kt | TUTOA-14, TUTOA-25, TUTOA-29, TUTOB-22, SEA-06, SEA-72, SONS-05, SONS-49, TUTOA-26, TUTOA-27, TUTOB-24, CMA-32, CMA-36, CMA-41, CMA-44, TUTOA-09 |
| L02 | Mixage, effets, automation | 1/4/6/3 | A/mixer/Console.kt ; A/mixer/EffectsBox.kt | CMA-51, CMA-50, CMA-72, CMA-73, DIALOG-85, CMA-69, DIALOG-04, DIALOG-07, DIALOG-08, DIALOG-87, DIALOG-89, CMA-64, DIALOG-88, SONS-52 |
| L03 | Piano roll, synthé, enregistrement, MIDI 1/2 (séquentiel) | 1/4/4/0 | A/synth/PianoRoll.kt | SONS-58, SONS-15, SONS-33, SONS-44, SONS-64, CMA-31, SONS-14, SONS-37, SONS-40 |
| L04 | Morceau, parties, timeline | 1/3/6/0 | A/session/PartSheet.kt ; A/session/SongChords.kt ; A/ui/PartHeader.kt ; A/ui/RenameProjectBar.kt | DIALOG-36, DIALOG-34, DIALOG-71, SEA-83, DIALOG-35, DIALOG-37, DIALOG-38, DIALOG-39, DIALOG-40, SEA-08 |
| L05 | Rythme | 1/2/10/2 | A/rhythm/KitAndPadSheets.kt ; A/rhythm/RhythmScreen.kt | TUTOA-30, DIALOG-58, TUTOA-53, SONS-18, SONS-19, SONS-22, SONS-79, SONS-84, SONS-87, TUTOA-13, TUTOA-16, TUTOA-17, TUTOA-57, SONS-27, TUTOB-59 |
| L06 | Pads live, défis, prises | 1/1/11/0 | A/padlive/PadLiveScreen.kt ; A/padlive/PadLiveController.kt | LP-57, LP-39, DIALOG-137, LP-02, LP-05, LP-09, LP-12, LP-14, LP-29, LP-38, LP-48, LP-52, LP-58 |
| L07 | Pads live, défis, prises | 1/1/7/4 | A/padlive/Challenge.kt ; A/padlive/PadLiveRoute.kt ; A/padlive/PadModes.kt ; A/padlive/PerfShare.kt | LP-24, LP-28, LP-03, LP-33, LP-35, LP-41, LP-51, LP-54, LP-59, LP-23, LP-30, LP-55, SEA-79 |
| L08 | Barre du haut, coquille, choix du mode | 0/1/4/4 | A/ui/AppSpaces.kt ; A/ui/ThumbBar.kt | LP-68, DIALOG-69, DIALOG-98, LP-61, LP-77, DIALOG-70, DIALOG-95, SONS-70, TUTOB-44 |
| L09 | Accueil et projets | 1/0/8/4 | A/onboarding/LaunchChoice.kt ; A/onboarding/Welcome.kt ; A/projects/CurrentProject.kt | LP-26, DIALOG-109, SEA-18, SEA-28, SEA-75, SEA-76, SEA-77, SEA-78, SEA-80, DIALOG-106, SEA-73, SEA-74, SEA-84 |
| L10 | Piano roll, synthé, enregistrement, MIDI | 0/5/6/1 | A/acid/AcidScreen.kt ; A/midi/MidiScreen.kt ; A/record/RecordBar.kt ; A/synth/FloatingKeyboard.kt ; A/synth/ScaleKeys.kt ; A/rhythm/RhythmViewModel.kt ; A/midi/MidiViewModel.kt ; PM/kotlin/com/pocketstudio/model/NoteNames.kt | CMA-39, LP-62, SONS-21, SONS-38, SONS-48, CMA-27, LP-64, SONS-01, SONS-28, SONS-56, SONS-77, CMA-83 |
| L11 | Bibliothèque, assistant, sons | 0/3/10/2 | A/library/LibraryScreen.kt ; A/library/SoundLibraryViewModel.kt ; A/library/SoundShelfBrowser.kt ; A/sounds/SoundBrowser.kt ; PM/kotlin/com/pocketstudio/model/PackCatalog.kt | DIALOG-16, DIALOG-17, TUTOA-21, DIALOG-12, DIALOG-13, DIALOG-14, DIALOG-15, DIALOG-78, DIALOG-81, DIALOG-82, DIALOG-83, DIALOG-84, DIALOG-90, DIALOG-11, TUTOA-22 |
| L12 | Live (clips) | 0/3/2/5 | A/live/LiveScreen.kt ; engine/src/main/cpp/core/ClipLauncher.cpp ; PM/kotlin/com/pocketstudio/model/Live.kt ; A/live/LiveCellMenu.kt ; A/remix/StemBoardRouter.kt | CMA-102, LP-16, LP-22, CMA-103, LP-53, CMA-100, CMA-101, CMA-56, CMA-98, LP-15 |
| L13 | Morceau, parties, timeline 1/2 (séquentiel) | 0/2/10/0 | A/session/SessionScreen.kt ; ui-components/src/main/java/com/pocketstudio/ui/Adaptive.kt | SEA-01, SEA-05, CMA-84, DIALOG-140, DIALOG-62, SEA-02, SEA-07, SEA-10, SEA-11, SEA-12, SEA-13, SEA-15 |
| L14 | Mixage, effets, automation | 0/2/9/3 | A/mixer/AutomationCard.kt ; A/mixer/EffectsPanel.kt ; A/mixer/SimpleMix.kt | CMA-47, CMA-75, CMA-38, CMA-49, CMA-54, CMA-60, CMA-62, DIALOG-02, SEA-47, SONS-17, SONS-54, CMA-48, CMA-74, CMA-77 |
| L15 | Pistes audio, fiche piste, aides | 0/2/8/4 | A/audiotracks/AudioTracksScreen.kt ; A/guide/GuideViewModel.kt ; A/guide/TrackSheet.kt ; A/help/ScreenHelp.kt ; A/learn/GlossaryPage.kt ; A/guide/GuideNav.kt | DIALOG-131, TUTOA-47, CMA-63, CMA-85, CMA-86, CMA-87, CMA-89, CMA-92, CMA-97, DIALOG-09, CMA-90, CMA-93, LP-11, TUTOA-48 |
| L16 | Bibliothèque, assistant, sons | 0/2/8/5 | A/library/WizardScreen.kt ; PM/kotlin/com/pocketstudio/model/SoundLibrary.kt ; PM/kotlin/com/pocketstudio/model/StarterWizard.kt | DIALOG-123, DIALOG-125, CMA-99, DIALOG-113, DIALOG-114, DIALOG-118, DIALOG-120, DIALOG-126, LP-07, LP-78, DIALOG-112, DIALOG-115, DIALOG-117, DIALOG-127, DIALOG-129 |
| L17 | Remix, découpe, stems 1/2 (séquentiel) | 0/2/7/0 | A/remix/CutScreen.kt ; A/remix/StemBoardModel.kt ; PM/kotlin/com/pocketstudio/model/History.kt ; A/remix/CutWave.kt ; A/remix/CutModel.kt | CMA-04, CMA-13, CMA-03, CMA-05, CMA-06, CMA-10, CMA-11, CMA-14, CMA-23 |
| L18 | Barre du haut, coquille, choix du mode | 0/2/7/3 | A/ui/ModeChoice.kt ; A/ui/PlayStrip.kt | DIALOG-18, SEA-26, DIALOG-19, DIALOG-24, DIALOG-25, DIALOG-41, SEA-24, SEA-31, SEA-32, DIALOG-20, DIALOG-21, DIALOG-22 |
| L19 | Export et partage | 0/2/6/4 | A/export/ExportCheck.kt ; A/export/ExportOptions.kt ; A/export/MyExports.kt ; A/export/ShareSongUi.kt ; A/export/video/VideoSheet.kt | DIALOG-65, SEA-65, CMA-65, CMA-91, DIALOG-104, DIALOG-26, SEA-57, SEA-58, DIALOG-132, DIALOG-136, DIALOG-138, DIALOG-29 |
| L20 | Pads live, défis, prises | 0/2/5/5 | A/padlive/HeldFx.kt ; A/padlive/PadLivePages.kt ; A/padlive/PartyMode.kt ; A/padlive/PlayedTake.kt ; A/padlive/PlayedTakeSheet.kt ; A/padlive/PadLiveA11y.kt | LP-36, LP-46, LP-04, LP-32, LP-42, LP-43, LP-47, LP-06, LP-25, LP-34, LP-40, LP-45 |
| L21 | Piano roll, synthé, enregistrement, MIDI | 0/1/10/2 | A/midi/ControllerLegend.kt ; A/synth/ChordPads.kt ; A/synth/SynthScreen.kt ; A/synth/TakeLoop.kt ; A/synth/TrackAdd.kt ; A/synth/TrackBar.kt ; A/midi/KnobPages.kt | DIALOG-101, CMA-29, CMA-37, DIALOG-103, LP-63, SONS-29, SONS-32, SONS-35, SONS-36, SONS-47, SONS-51, SONS-45, SONS-46 |
| L22 | Remix, découpe, stems | 0/1/9/3 | A/analysis/AnalysisViews.kt ; A/remix/RemixScreen.kt ; A/remix/StemBoardScreen.kt ; A/remix/StemBoard.kt | CMA-08, CMA-16, CMA-17, CMA-53, DIALOG-54, DIALOG-57, SONS-06, SONS-57, SONS-60, SONS-72, CMA-18, CMA-21, SONS-59 |
| L23 | Mixage, effets, automation | 0/1/9/4 | A/mixer/MasterLoudness.kt ; A/mixer/MixerScreen.kt ; A/mixer/QuickFx.kt ; A/mixer/WhatPlays.kt ; A/export/ExportReport.kt | SEA-60, CMA-52, CMA-71, DIALOG-05, DIALOG-06, DIALOG-111, SEA-53, SEA-56, SEA-67, SEA-86, CMA-55, CMA-57, DIALOG-139, SEA-59 |
| L24 | Remix, découpe, stems | 0/1/8/3 | A/remix/RemixFromHome.kt ; A/remix/SeparationService.kt ; A/remix/SongImportSheet.kt ; A/remix/SeparationJob.kt | DIALOG-73, CMA-09, CMA-19, DIALOG-134, DIALOG-52, DIALOG-53, DIALOG-55, DIALOG-76, DIALOG-77, DIALOG-51, DIALOG-72, DIALOG-75 |
| L25 | Barre du haut, coquille, choix du mode 1/2 (séquentiel) | 0/1/8/0 | A/ui/TopBar.kt ; A/record/RecordChoice.kt | SEA-61, CMA-43, CMA-45, DIALOG-100, DIALOG-59, DIALOG-61, SEA-25, SEA-42, SONS-73 |
| L26 | Accueil et projets | 0/1/7/2 | A/projects/NewProjectPage.kt ; A/projects/ProjectsScreen.kt ; A/projects/ProjectsViewModel.kt | DIALOG-47, DIALOG-30, DIALOG-31, DIALOG-32, DIALOG-33, DIALOG-42, DIALOG-43, DIALOG-46, DIALOG-49, DIALOG-50 |
| L27 | Morceau, parties, timeline | 0/1/6/2 | A/session/TimelineScreen.kt ; A/ui/NameField.kt ; A/ui/TempoSheet.kt | LP-60, DIALOG-92, DIALOG-93, DIALOG-94, SEA-50, SEA-51, SEA-52, DIALOG-91, DIALOG-97 |
| L28 | Tuto 2/6 (séquentiel) | 0/0/15/0 | PM/resources/i18n/*/tuto*.json ; PM/resources/tutos/*.json ; A/learn/Spotlight.kt ; A/tuto/TutoController.kt ; A/tuto/TutoPanel.kt ; A/tuto/TutoResume.kt ; PM/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt ; PM/kotlin/com/pocketstudio/model/tuto/TutoCourse.kt ; PM/kotlin/com/pocketstudio/model/tuto/TutoKit.kt | CMA-70, SEA-09, SEA-37, SONS-16, SONS-30, SONS-50, SONS-61, SONS-78, SONS-83, TUTOA-11, TUTOA-15, TUTOA-23, TUTOA-24, TUTOA-32, TUTOA-33 |
| L29 | Tuto 3/6 (séquentiel) | 0/0/15/0 | PM/resources/i18n/*/tuto*.json ; PM/resources/tutos/*.json ; A/learn/Spotlight.kt ; A/tuto/TutoController.kt ; A/tuto/TutoPanel.kt ; A/tuto/TutoResume.kt ; PM/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt ; PM/kotlin/com/pocketstudio/model/tuto/TutoCourse.kt ; PM/kotlin/com/pocketstudio/model/tuto/TutoKit.kt | TUTOA-34, TUTOA-35, TUTOA-37, TUTOA-50, TUTOA-51, TUTOA-54, TUTOA-60, TUTOA-61, TUTOA-65, TUTOA-67, TUTOB-25, TUTOB-26, TUTOB-27, TUTOB-28, TUTOB-29 |
| L30 | Tuto 4/6 (séquentiel) | 0/0/12/3 | PM/resources/i18n/*/tuto*.json ; PM/resources/tutos/*.json ; A/learn/Spotlight.kt ; A/tuto/TutoController.kt ; A/tuto/TutoPanel.kt ; A/tuto/TutoResume.kt ; PM/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt ; PM/kotlin/com/pocketstudio/model/tuto/TutoCourse.kt ; PM/kotlin/com/pocketstudio/model/tuto/TutoKit.kt ; PM/kotlin/com/pocketstudio/model/tuto/TutoPlay.kt | TUTOB-30, TUTOB-31, TUTOB-32, TUTOB-33, TUTOB-34, TUTOB-42, TUTOB-46, TUTOB-53, TUTOB-56, TUTOB-57, TUTOB-62, TUTOB-66, CMA-40, SEA-44, SONS-63 |
| L31 | Guide | 1/0/9/1 | A/guide/GuidePanel.kt | CMA-104, CMA-58, SEA-22, SEA-39, SEA-43, SEA-62, TUTOA-43, TUTOA-44, TUTOA-45, TUTOB-37, TUTOA-46 |
| L32 | Barre du haut, coquille, choix du mode | 0/0/8/4 | A/ui/AppRoot.kt | CMA-80, DIALOG-80, SEA-03, SEA-04, SEA-19, SEA-38, SEA-40, SEA-87, DIALOG-01, DIALOG-79, SEA-30, SEA-48 |
| L33 | Export et partage | 0/0/8/5 | A/export/ExportService.kt ; A/export/ShareSheet.kt | DIALOG-66, SEA-14, SEA-16, SEA-54, SEA-63, SEA-64, SEA-66, SEA-70, CMA-76, DIALOG-67, DIALOG-68, LP-08, TUTOA-68 |
| L34 | Morceau, parties, timeline 2/2 (séquentiel) | 0/0/8/4 | A/session/SessionScreen.kt | SEA-17, SEA-20, SEA-23, SEA-33, SEA-34, SEA-68, SEA-85, TUTOB-54, SEA-36, TUTOB-51, TUTOB-61, TUTOB-65 |
| L35 | Remix, découpe, stems 2/2 (séquentiel) | 0/0/5/4 | A/remix/CutScreen.kt ; A/remix/PadPick.kt | DIALOG-141, LP-01, SONS-08, SONS-09, SONS-10, CMA-01, CMA-02, CMA-07, SONS-12 |
| L36 | Textes traduits et réglages | 0/0/4/9 | PM/resources/i18n/en/ (hors tuto*.json) ; PM/resources/i18n/ja/ (hors tuto*.json) ; PM/resources/i18n/pl/ (hors tuto*.json) ; A/recette/RecetteScreen.kt ; A/settings/LanguagePicker.kt ; app/src/main/assets/recette.json | CMA-96, DIALOG-10, LP-71, LP-72, CMA-20, CMA-95, DIALOG-108, LP-10, LP-19, LP-69, SEA-55, SONS-25, SONS-68 |
| L37 | Piano roll, synthé, enregistrement, MIDI 2/2 (séquentiel) | 0/0/4/4 | A/synth/PianoRoll.kt | SONS-42, SONS-43, SONS-53, TUTOB-47, CMA-34, SONS-31, SONS-39, SONS-71 |
| L38 | Textes traduits et réglages | 0/0/3/10 | PM/resources/i18n/*/ (hors tuto*.json, langues non listées ailleurs) ; PM/resources/i18n/hi/ (hors tuto*.json) ; PM/resources/i18n/id/ (hors tuto*.json) ; PM/resources/i18n/pt-BR/ (hors tuto*.json) ; A/settings/Notation.kt ; A/settings/SettingsScreen.kt | LP-75, LP-76, SEA-29, CMA-94, DIALOG-110, DIALOG-119, DIALOG-122, DIALOG-130, LP-49, LP-50, LP-56, LP-74, SONS-41 |
| L39 | Textes traduits et réglages | 0/0/0/13 | PM/resources/i18n/ar/ (hors tuto*.json) ; PM/resources/i18n/it/ (hors tuto*.json) ; PM/resources/i18n/ko/ (hors tuto*.json) ; PM/resources/i18n/nl/ (hors tuto*.json) ; PM/resources/i18n/tr/ (hors tuto*.json) ; PM/resources/i18n/zh-CN/ (hors tuto*.json) ; A/session/LivePadsCard.kt | DIALOG-116, DIALOG-124, DIALOG-23, LP-17, LP-65, SEA-27, SEA-35, SEA-46, SONS-23, SONS-26, SONS-34, SONS-65, SONS-85 |
| L40 | Tuto 5/6 (séquentiel) | 0/0/1/15 | PM/resources/i18n/*/tuto*.json ; PM/resources/tutos/*.json ; A/learn/Spotlight.kt ; A/tuto/TutoController.kt ; A/tuto/TutoPanel.kt ; A/tuto/TutoResume.kt ; PM/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt ; PM/kotlin/com/pocketstudio/model/tuto/TutoCourse.kt ; PM/kotlin/com/pocketstudio/model/tuto/TutoKit.kt | TUTOA-12, TUTOA-19, TUTOA-20, TUTOA-38, TUTOA-39, TUTOA-41, TUTOA-49, TUTOA-55, TUTOA-56, TUTOA-59, TUTOA-62, TUTOA-63, TUTOA-66, TUTOB-36, TUTOB-39, TUTOA-19b |
| L41 | Tuto 6/6 (séquentiel) | 0/0/0/11 | PM/resources/i18n/*/tuto*.json ; PM/resources/tutos/*.json ; A/learn/Spotlight.kt ; A/tuto/TutoController.kt ; A/tuto/TutoPanel.kt ; A/tuto/TutoResume.kt ; PM/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt ; PM/kotlin/com/pocketstudio/model/tuto/TutoCourse.kt ; PM/kotlin/com/pocketstudio/model/tuto/TutoKit.kt | TUTOB-40, TUTOB-41, TUTOB-43, TUTOB-45, TUTOB-48, TUTOB-49, TUTOB-50, TUTOB-52, TUTOB-58, TUTOB-60, TUTOB-64 |
| L42 | Barre du haut, coquille, choix du mode 2/2 (séquentiel) | 0/0/0/8 | A/ui/TopBar.kt | CMA-67, CMA-82, DIALOG-96, DIALOG-99, SEA-69, SEA-71, TUTOB-35, TUTOB-63 |

`A/` = app/src/main/java/com/pocketstudio/app/, `PM/` = project-model/src/main/.

## Groupes ouverts

| groupe | gravité | lot | fichiers | phrase d'acceptation | clés |
|---|---|---|---|---|---|
| TUTOA-14 | bloquant | L01 | A/tuto/TutoPanel.kt;A/tuto/TutoReadability.kt | Quand le tuto me demande de toucher une case, un bouton ou un pad, je le vois sans que la carte du tuto le cache. | 24 |
| TUTOA-25 | bloquant | L01 | A/tuto/TutoController.kt;A/tuto/TutoPanel.kt | Quand je touche « Je le fais » à une étape de Swing, le curseur Swing arrive sous mon doigt, hors du panneau. | 3 |
| TUTOA-29 | bloquant | L01 | A/tuto/TutoController.kt;A/mixer/SimpleMix.kt | Quand je touche « Je le fais » à l'étape du Mix, les deux pistes baissent ou on me montre où toucher. | 1 |
| TUTOB-22 | bloquant | L01 | A/tuto/TutoController.kt ; M/tuto/TutoChecks.kt ; A/acid/AcidScreen.kt | Quand je touche Montre-moi sur l'étape acide, je vois l'écran de la 303 s'ouvrir et la ligne s'écrire, puis l'étape se valide. | 4 |
| CMA-51 | bloquant | L02 | app/.../mixer/Console.kt, app/.../mixer/MixerScreen.kt, app/.../tuto/TutoPanel.kt | Pendant le tuto, quand je glisse le fader d'une piste, il bouge et l'étape avance. | 5 |
| SONS-58 | bloquant | L03 | app/.../tuto/TutoPanel.kt, app/.../synth/ChordPads.kt, project-model/.../tuto/TutoChecks.kt | Quand le tuto me demande l'accord en pointillé, je peux le toucher et il se pose ; « Montre-moi » le montre. | 2 |
| DIALOG-36 | bloquant | L04 | app/.../ui/PartHeader.kt | Quand je choisis la partie C dans le menu de l'en-tête, l'éditeur passe sur C. | 1 |
| TUTOA-30 | bloquant | L05 | A/rhythm/KitAndPadSheets.kt;project-model/src/main/resources/tutos/*.json | Quand l'étape demande de décaler un coup de +10 ms, la feuille du coup propose ce réglage. | 1 |
| LP-57 | bloquant | L06 | app/.../padlive/PadLiveScreen.kt | Quand je tape le tempo sur le pavé en paysage, je vois toutes les touches et la validation. | 1 |
| LP-24 | bloquant | L07 | app/.../padlive/Challenge.kt | Quand je touche le bouton jaune après l'exemple, je peux jouer mon essai ; il ne se termine pas avant que j'aie tapé. | 2 |
| LP-26 | bloquant | L09 | app/.../padlive/Challenge.kt, app/.../padlive/PadLivePages.kt | Quand j'ouvre un défi, j'arrive sur la page des pads qu'il utilise, pleins, avec le rythme dessiné. | 3 |
| SEA-43 | bloquant | L31 | app/.../guide/GuidePanel.kt; app/.../ui/AppRoot.kt | Quand la barre ou le panneau du Guide est ouvert, il ne cache ni un onglet (paysage), ni les tuiles de « Plus », ni le bas du clavier. | 5 |
| SEA-06 | grave | L01 | app/.../tuto/TutoController.kt; app/.../guide/GuideChecks.kt | Quand le tuto demande la tonalité La dorien, l'étape ne se valide que si la tonalité est vraiment La dorien. | 1 |
| SEA-72 | grave | L01 | app/.../tuto/TutoController.kt; project-model/src/main/resources/i18n/<lang>/tuto_*.json | Quand le tuto me dit de générer la ligne Acid, le bouton nommé existe et l'étape ne se coche qu'une fois la ligne générée. | 1 |
| SONS-05 | grave | L01 | project-model/.../tuto/TutoChecks.kt, project-model/src/main/resources/i18n/*/tuto_*.json | Quand j'écris la ligne de 303 demandée par le tuto, l'étape se coche, ou un message me dit ce qui ne va pas. | 2 |
| SONS-49 | grave | L01 | project-model/src/main/resources/i18n/*/tuto_*.json, project-model/.../tuto/TutoChecks.kt | Quand le tuto demande un Am7 en mesure 3, les pointillés forment un Am7 et mon Am7 compte. | 1 |
| TUTOA-09 | grave | L01 | project-model/src/main/resources/tutos/*.json ; A/tuto/TutoController.kt | Quand l'étape demande 4 cases sur le dernier temps, la démo montre ce geste-là (pas un roulement) et toucher ces 4 cases valide l'étape. | 1 |
| TUTOA-26 | grave | L01 | A/tuto/TutoController.kt | Quand je touche « Je le fais », la grille du pad et de la mesure nommés dans la carte s'ouvre, titre visible. | 3 |
| TUTOA-27 | grave | L01 | A/tuto/TutoController.kt;M/tuto/TutoChecks.kt | Quand je touche « Je le fais » à une étape de notes, il me montre la note qui manque, pas une note déjà posée. | 1 |
| TUTOB-24 | grave | L01 | A/synth/PianoRoll.kt ; A/tuto/TutoController.kt ; M/tuto/TutoChecks.kt | Quand il me reste des notes à poser, la grille me les montre ou une flèche me dit où aller. | 12 |
| CMA-50 | grave | L02 | app/.../mixer/Console.kt, app/.../mixer/MixerScreen.kt | Dans le Mix, quand je touche le nom d'une piste, ses effets et courbes s'ouvrent. | 4 |
| CMA-72 | grave | L02 | app/.../mixer/Console.kt, app/.../mixer/MixerScreen.kt | Dans le Mix, je trouve la tranche du pad (Caisse, Clap) et son envoi de réverb. | 2 |
| CMA-73 | grave | L02 | app/.../mixer/Console.kt | Dans le Mix, je vois qu'il y a d'autres tranches à droite et je peux y aller en glissant. | 2 |
| DIALOG-85 | grave | L02 | app/.../mixer/Console.kt, app/.../mixer/QuickFx.kt | Quand je choisis une ambiance sur une piste déjà réglée, l'appli me prévient avant d'écraser ma chaîne. | 1 |
| SONS-15 | grave | L03 | app/.../synth/PianoRoll.kt | Quand je tire le bord droit d'une note, elle s'allonge au lieu de se déplacer. | 1 |
| SONS-33 | grave | L03 | app/.../synth/PianoRoll.kt | Quand je glisse en mode Draw, une note de la longueur du glissé se pose et sonne. | 2 |
| SONS-44 | grave | L03 | app/.../synth/PianoRoll.kt | Quand je colle 5 notes, j'en ai 5 de plus et aucune note n'est effacée sans prévenir. | 1 |
| SONS-64 | grave | L03 | app/.../synth/PianoRoll.kt, project-model/.../tuto/TutoChecks.kt | Quand je tire une note longue sur la cible pointillée, la note s'allonge au lieu de faire défiler, et une note courte ne suffit pas. | 1 |
| DIALOG-34 | grave | L04 | app/.../ui/PartHeader.kt, app/.../session/SessionScreen.kt | Quand j'ajoute une partie, le morceau garde toutes ses parties d'avant dans le même ordre. | 1 |
| DIALOG-71 | grave | L04 | app/.../session/SongChords.kt | Quand j'applique une suite d'accords au morceau, la carte des accords montre la nouvelle suite. | 2 |
| SEA-83 | grave | L04 | app/.../ui/RenameProjectBar.kt; app/.../ui/AppRoot.kt | Quand je fais Retour avec le clavier ouvert sur le nom, seul le clavier se ferme : je reste dans le projet, la musique et le nom tapé restent. | 1 |
| DIALOG-58 | grave | L05 | app/.../rhythm/RhythmScreen.kt | Quand je pose un Roll ×4 sur un coup de charley existant, il est accepté. | 1 |
| TUTOA-53 | grave | L05 | A/rhythm/RhythmScreen.kt | Quand je touche une case de la 2e rangée, la grille ne saute pas et j'allume bien cette case. | 2 |
| LP-39 | grave | L06 | app/.../padlive/PadLiveScreen.kt, app/.../padlive/PlayedTake.kt | Quand je touche Annuler dans Pad Live juste après une prise, l'appli me dit ce qui sera effacé et me demande confirmation. | 2 |
| LP-28 | grave | L07 | app/.../padlive/PadLiveRoute.kt, app/.../ui/AppRoot.kt | Quand je touche la flèche retour de Pad Live, je reviens à l'accueil d'où je venais, et le retour du téléphone marche ensuite. | 1 |
| LP-68 | grave | L08 | app/.../ui/AppSpaces.kt | Quand j'ouvre Plus, la liste commence en haut et changer de mode demande une confirmation. | 1 |
| CMA-39 | grave | L10 | app/.../record/RecordBar.kt, app/.../synth/SynthScreen.kt | Ma mélodie enregistrée joue le son que j'ai choisi pour la mélodie (Marimba), pas un piano. | 1 |
| LP-62 | grave | L10 | app/.../midi/MidiScreen.kt, app/.../projects/ | Quand je veux importer un fichier MIDI, je trouve un bouton « Importer un MIDI ». | 1 |
| SONS-21 | grave | L10 | app/.../acid/AcidScreen.kt, app/.../rhythm/RhythmViewModel.kt (Acid) | Quand la tonalité du morceau est F ou A, la 303 part de cette note et « Génère » donne des notes de cette tonalité. | 2 |
| SONS-38 | grave | L10 | app/.../synth/ScaleKeys.kt, app/.../synth/PianoRoll.kt, project-model/src/main/resources/i18n/*/tuto_*.json | Quand je veux une tonalité (ex. la mineur, A dorien), je trouve où la régler, la gamme est surlignée et les accords la suivent ; le tuto me dit où c'est. | 3 |
| SONS-48 | grave | L10 | app/.../synth/TakeLoop.kt, app/.../record/RecordBar.kt, app/.../synth/SynthScreen.kt | Quand j'enregistre ma mélodie et que je joue des touches, mes notes sont gardées ; le bouton ne bouge pas sous mon doigt et le clavier reste visible avec le bouton d'enregistrement. | 9 |
| DIALOG-16 | grave | L11 | app/.../library/LibraryScreen.kt, app/.../library/SoundShelfBrowser.kt | Quand je touche un son de la bibliothèque, je l'entends tout de suite et la liste ne saute pas. | 1 |
| DIALOG-17 | grave | L11 | app/.../library/LibraryScreen.kt | Quand je pose un son de la liste Fête sur un pad, le pad le joue (pas de « Ce son n'a pas pu être lu »). | 1 |
| TUTOA-21 | grave | L11 | A/tuto/TutoPanel.kt;A/tuto/TutoController.kt | Quand je télécharge le kit du tuto, je vois la progression jusqu'au bout puis le nouveau kit, ou un message si ça échoue. | 3 |
| CMA-102 | grave | L12 | app/.../live/LiveScreen.kt, project-model/.../Live.kt | Quand je lance un bout de voix depuis le Live, je l'entends. | 1 |
| LP-16 | grave | L12 | app/.../live/LiveScreen.kt, app/.../live/LiveCellMenu.kt | Quand je lance une case Remix, seule ma case passe à « joue » ; les cases vides restent « vide » et la colonne n'est pas coupée d'office. | 2 |
| LP-22 | grave | L12 | app/.../live/LiveScreen.kt | Quand je touche « Annuler » sur ma prise du Live, l'appli me demande confirmation avant d'effacer la piste Pads live. | 1 |
| SEA-01 | grave | L13 | app/.../session/SessionScreen.kt | Quand j'ajoute une partie avec un bouton « + », la liste ne saute pas : le bouton suivant reste sous mon doigt et j'ajoute toutes les parties dans l'ordre sans glisser. | 11 |
| SEA-05 | grave | L13 | app/.../session/SessionScreen.kt; app/.../ui/PlayStrip.kt | Quand la lecture tourne sur un bloc, « Stop » l'arrête et « Lecture » repart, même après un déplacement de bloc. | 1 |
| CMA-47 | grave | L14 | app/.../mixer/AutomationCard.kt, project-model/src/main/resources/i18n/*/tuto_*.json | Dans l'étape des courbes, le tuto parle de parties qui existent et valide quand j'ai dessiné la courbe. | 1 |
| CMA-75 | grave | L14 | app/.../mixer/SimpleMix.kt | Un petit glissé sur un curseur du Mix simple le règle d'un pas, sans zone morte ni saut. | 1 |
| DIALOG-131 | grave | L15 | app/.../audiotracks/AudioTracksScreen.kt | Quand j'enregistre ma mélodie, aucune demande de notifications ne coupe la prise et la piste garde le son choisi. | 1 |
| TUTOA-47 | grave | L15 | A/guide/TrackSheet.kt;A/guide/GuideNav.kt | Quand le guide me fait changer le son de la mélodie, il ouvre la feuille de la piste Mélodie et mon choix va sur elle. | 1 |
| DIALOG-123 | grave | L16 | app/.../library/WizardScreen.kt | Quand je cherche Techno dans l'assistant d'une main, la liste descend et je peux l'ouvrir. | 1 |
| DIALOG-125 | grave | L16 | app/.../library/WizardScreen.kt | Quand je crée un morceau après le téléchargement des sons du style, il utilise ces sons (pas de « n'ont pas pu être lus »). | 1 |
| CMA-04 | grave | L17 | app/.../remix/CutScreen.kt, app/.../remix/StemBoardModel.kt | Quand je tire la fin du bout, seule la fin bouge et « Écouter le bout » annonce la nouvelle durée. | 1 |
| CMA-13 | grave | L17 | app/.../remix/CutScreen.kt, project-model/.../History.kt | Quand j'annule sur Découper, seul mon dernier réglage du bout est annulé, pas l'import de la chanson. | 1 |
| DIALOG-18 | grave | L18 | app/.../ui/ModeChoice.kt | Quand l'appli me demande « Simple ou Pro ? », je touche l'une ou l'autre carte du pouce, téléphone tenu d'une main. | 5 |
| SEA-26 | grave | L18 | app/.../ui/PlayStrip.kt; app/.../ui/TopBar.kt | Quand j'enlève la boucle ou que je touche Lecture pour écouter mon morceau, j'entends tout le morceau, pas l'intro en boucle. | 4 |
| DIALOG-65 | grave | L19 | app/.../export/ShareSongUi.kt, app/.../export/ShareSheet.kt | Quand je partage mon morceau, mon projet garde son nom et le chapitre du tuto ne se dit pas fini à tort. | 1 |
| SEA-65 | grave | L19 | app/.../export/ShareSheet.kt; app/.../export/MyExports.kt | Quand j'ouvre Mes exports après avoir exporté, mes fichiers sont là (ou « aucun fichier » s'il n'y en a pas). | 2 |
| LP-36 | grave | L20 | app/.../padlive/PlayedTake.kt, app/.../padlive/PadLiveController.kt | Quand j'arme l'enregistrement et tape un pad, la prise démarre (ou un mot me dit d'appuyer sur Jouer). | 2 |
| LP-46 | grave | L20 | app/.../padlive/PadLivePages.kt | Quand je change de pack, un bouton Annuler visible me rend mes pads d'avant. | 2 |
| DIALOG-101 | grave | L21 | app/.../synth/TrackAdd.kt | Quand j'ajoute une piste mélodie « dans la tonalité du morceau », ma gamme ne change pas. | 1 |
| CMA-08 | grave | L22 | app/.../remix/RemixScreen.kt, app/.../remix/StemBoardRouter.kt | Quand je reviens du Remix après avoir posé 2 bouts dans la chanson, je ne lis pas « Ta chanson est vide ». | 1 |
| SEA-60 | grave | L23 | app/.../mixer/MixerScreen.kt; app/.../export/ExportCheck.kt | Quand je viens d'exporter sans rien changer, je vois « Prêt à partager » et Annuler ne défait pas le choix de cible fait avant l'export. | 2 |
| DIALOG-73 | grave | L24 | app/.../remix/SongImportSheet.kt | Quand je touche « Annuler » dans l'import d'une chanson, rien n'est ajouté et je reste là où j'étais. | 1 |
| SEA-61 | grave | L25 | app/.../ui/TopBar.kt; app/.../export/ShareSheet.kt | Quand je partage depuis le haut, le fichier a la longueur et le format réglés dans Mix. | 1 |
| DIALOG-47 | grave | L26 | app/.../projects/ProjectsScreen.kt, app/.../projects/ProjectsViewModel.kt | Quand j'ouvre Mes projets, tous mes projets y sont, y compris celui que l'accueil dit sauvegardé. | 4 |
| LP-60 | grave | L27 | app/.../session/TimelineScreen.kt, app/.../padlive/PlayedTake.kt | Quand j'ai enregistré une prise de pads, son clip dans Structure montre la forme d'onde et sa case du Live n'est pas vide. | 1 |
| CMA-32 | gêne | L01 | project-model/src/main/resources/i18n/*/tuto_*.json, app/.../synth/PianoRoll.kt | Dans l'étape des accords, la note surlignée est celle que la carte me dit de toucher. | 1 |
| CMA-36 | gêne | L01 | app/.../learn/Spotlight.kt, app/.../ui/PlayStrip.kt | Avec « Étiqueter l'écran », chaque étiquette est à côté de son bouton, lisible, sans en couvrir une autre. | 4 |
| CMA-41 | gêne | L01 | project-model/src/main/resources/i18n/*/tuto_*.json, project-model/.../tuto/TutoChecks.kt | Quand la consigne dit d'écrire la note de fin de la mesure 2, la poser suffit (ou la consigne dit aussi de copier). | 1 |
| CMA-44 | gêne | L01 | app/.../tuto/TutoPanel.kt, app/.../synth/PianoRoll.kt | Après « Touche ici », je vois encore mes notes posées et la suivante. | 1 |
| CMA-69 | gêne | L02 | app/.../mixer/Console.kt | Une piste muette a son vumètre à zéro. | 1 |
| DIALOG-04 | gêne | L02 | app/.../mixer/EffectsBox.kt, app/.../mixer/EffectsPanel.kt | Quand je règle un envoi dans la boîte d'effets d'une piste, l'aide parle de cette piste-là, pas d'un autre instrument. | 1 |
| DIALOG-07 | gêne | L02 | app/.../mixer/EffectsBox.kt, app/.../ui/AppRoot.kt | Quand j'ouvre la boîte d'effets d'une piste, elle est vide tant que je n'ai rien posé (aucune « Pompe » ajoutée d'office). | 1 |
| DIALOG-08 | gêne | L02 | app/.../mixer/EffectsBox.kt, app/.../tuto/TutoPanel.kt | Quand je monte un envoi pendant le tuto, la carte du tuto reste visible et confirme l'étape. | 1 |
| DIALOG-87 | gêne | L02 | app/.../mixer/Console.kt, app/.../mixer/QuickFx.kt | Quand je pose une ambiance, le compteur « effets actifs » montre les effets ajoutés. | 1 |
| DIALOG-89 | gêne | L02 | app/.../mixer/Console.kt | Quand je fais défiler la feuille d'une piste, mon doigt ne règle pas le pad XY par erreur. | 1 |
| CMA-31 | gêne | L03 | app/.../synth/PianoRoll.kt, app/.../tuto/TutoPanel.kt | Quand je touche une note en pointillé au bord de la grille, c'est elle qui se pose, pas une fausse note à côté. | 1 |
| SONS-14 | gêne | L03 | app/.../synth/PianoRoll.kt | Quand je fais glisser sur la grille du piano roll vers le haut de l'écran, je peux remonter jusqu'aux outils sans viser la marge. | 1 |
| SONS-37 | gêne | L03 | app/.../synth/PianoRoll.kt | Quand je vois In time, Legato, Humanize ou Coller, une aide ou une étiquette me dit ce qu'ils font. | 1 |
| SONS-40 | gêne | L03 | app/.../synth/PianoRoll.kt, app/.../synth/SynthScreen.kt | Quand j'ouvre la grille des notes (tablette, téléphone, basse), je vois assez de rangées pour voir ma mélodie, même en « Tout voir ». | 3 |
| DIALOG-35 | gêne | L04 | app/.../ui/PartHeader.kt, app/.../session/SessionScreen.kt | Quand j'ajoute une nouvelle partie vide, elle a un nom lisible, elle est vraiment vide, la boucle ne s'allume pas et l'éditeur passe dessus. | 2 |
| DIALOG-37 | gêne | L04 | app/.../session/PartSheet.kt | Quand je change la longueur d'une partie, le champ fait la même chose pour chaque partie et rien n'apparaît sans explication. | 1 |
| DIALOG-38 | gêne | L04 | app/.../session/PartSheet.kt | Quand je duplique une partie, un message parle de cette copie (et dit si elle est liée), sans toast périmé qui cache le bouton. | 2 |
| DIALOG-39 | gêne | L04 | app/.../session/PartSheet.kt | Quand je touche « Éditer toutes les parties », un éditeur s'ouvre sur les parties ensemble. | 1 |
| DIALOG-40 | gêne | L04 | app/.../session/PartSheet.kt, app/.../session/SessionScreen.kt | Quand je renomme une partie en italien, le champ montre son nom actuel dans ma langue (« Ritornello »), pas « Refrain ». | 2 |
| SEA-08 | gêne | L04 | app/.../session/PartSheet.kt | Quand je choisis une portée dans la feuille d'une partie, la feuille reste ouverte pour que je choisisse l'action ou la longueur. | 1 |
| SONS-18 | gêne | L05 | app/.../rhythm/RhythmScreen.kt | Quand je glisse le doigt sur la grille des pas, les cases se remplissent, et le lecteur d'écran dit le nom et l'état de chaque case. | 1 |
| SONS-19 | gêne | L05 | app/.../rhythm/RhythmScreen.kt | Quand je joue un pad pendant la lecture, la grille ne bouge pas sous mon doigt. | 1 |
| SONS-22 | gêne | L05 | app/.../rhythm/RhythmScreen.kt | Quand je choisis la caisse, la grille des pas reste en place et visible au-dessus du Guide. | 1 |
| SONS-79 | gêne | L05 | app/.../rhythm/RhythmScreen.kt | Quand le bandeau « C'est fait : garder ce son / annuler » a servi, il part seul et ne cache pas les cases. | 1 |
| SONS-84 | gêne | L05 | app/.../rhythm/RhythmScreen.kt | Téléphone couché, je vois les 3 rangées de pads et les pas sans faire défiler. | 1 |
| SONS-87 | gêne | L05 | app/.../rhythm/RhythmScreen.kt, app/.../ui/AppRoot.kt | Quand je touche Retour sur la feuille des pas, elle se ferme et je reste dans le Rythme. | 1 |
| TUTOA-13 | gêne | L05 | A/rhythm/RhythmScreen.kt;A/tuto/TutoPanel.kt | Quand le tuto me parle d'une mesure, je vois le choix des mesures en entier, pas caché sous l'en-tête « Partie ». | 6 |
| TUTOA-16 | gêne | L05 | A/tuto/TutoPanel.kt;A/tuto/TutoReadability.kt | Quand la carte du kit ou une bannière s'affiche, je vois le bouton de téléchargement, « Plus tard » et la carte du dessous en entier. | 6 |
| TUTOA-17 | gêne | L05 | A/rhythm/RhythmScreen.kt | Quand je regarde les pads, je lis chaque nom en entier, les pastilles FX et R ne le couvrent pas. | 4 |
| TUTOA-57 | gêne | L05 | A/rhythm/RhythmScreen.kt | Quand je fais un appui long sur une case pointillée, le menu de force s'ouvre du premier coup. | 1 |
| DIALOG-137 | gêne | L06 | app/.../padlive/ | Quand j'ouvre l'aide « Pages et packs », elle parle des boutons que je vois. | 1 |
| LP-02 | gêne | L06 | app/.../padlive/PadLiveScreen.kt | Quand je change un son de pad dans sa fiche, le pad porte le nouveau son et l'historique note le changement. | 1 |
| LP-05 | gêne | L06 | app/.../padlive/PadLiveScreen.kt, app/.../padlive/PlayedTakeSheet.kt | Quand le bandeau de ma prise apparaît ou disparaît, la grille de pads ne bouge pas et garde sa taille. | 3 |
| LP-09 | gêne | L06 | app/.../padlive/PadLiveScreen.kt, app/.../padlive/PadLiveController.kt | Quand je touche « Fin » de l'enregistrement du set, la lecture s'arrête aussi. | 1 |
| LP-12 | gêne | L06 | app/.../padlive/PadLiveScreen.kt, app/.../padlive/PadLiveRoute.kt | Quand j'ouvre Pad Live, aucun pad ne joue tout seul. | 1 |
| LP-14 | gêne | L06 | app/.../padlive/PadLiveScreen.kt | Quand je tiens le téléphone d'une main, j'atteins les pads et le tempo sans zone vide au milieu. | 1 |
| LP-29 | gêne | L06 | app/.../padlive/PadLiveScreen.kt, app/.../library/SoundShelfBrowser.kt | Quand je touche un pad vide « + », on me propose des sons à écouter, pas une longue liste de texte. | 1 |
| LP-38 | gêne | L06 | app/.../padlive/PadLiveScreen.kt, app/.../padlive/Challenge.kt | Quand je veux ralentir pour un défi, je vois le tempo dans le cadre du défi et je peux le baisser vite. | 2 |
| LP-48 | gêne | L06 | app/.../padlive/PadLiveScreen.kt | Quand je touche Jouer en haut de Pad Live, je comprends ce qui va jouer (pads seuls ou musique du projet). | 1 |
| LP-52 | gêne | L06 | app/.../padlive/PadLiveScreen.kt | Quand je joue en paysage, « Tout couper » est visible, entier et à portée de pouce sans ouvrir « Plus ». | 2 |
| LP-58 | gêne | L06 | app/.../padlive/PadLiveScreen.kt, app/.../padlive/PadModes.kt | Quand je regarde les pads (texte agrandi ou défi ouvert), je lis le nom de chaque pad en entier. | 2 |
| LP-03 | gêne | L07 | app/.../padlive/Challenge.kt, app/.../padlive/PadLivePages.kt | Quand le pack ajoute les pads qui manquaient au défi, le défi démarre sans que je doive le fermer et le rouvrir. | 1 |
| LP-33 | gêne | L07 | app/.../padlive/PadLiveRoute.kt, app/.../ui/AppRoot.kt | Quand je reviens vers Pad Live, je retrouve Pad Live, pas le studio. | 1 |
| LP-35 | gêne | L07 | app/.../padlive/Challenge.kt | Quand je rate un défi, je vois quel pad ou quel moment était faux. | 1 |
| LP-41 | gêne | L07 | app/.../padlive/Challenge.kt | Quand c'est mon tour dans un défi, le pad à taper s'allume ou un repère avance au rythme. | 1 |
| LP-51 | gêne | L07 | app/.../padlive/PadModes.kt, app/.../padlive/PadLiveScreen.kt | Quand je touche le haut d'un pad, il joue son son comme le reste du pad. | 1 |
| LP-54 | gêne | L07 | app/.../padlive/PerfShare.kt, app/.../padlive/PadLiveScreen.kt | Quand j'écoute ma prise gardée, son bandeau reste visible ou l'écran dit où la retrouver. | 1 |
| LP-59 | gêne | L07 | app/.../padlive/Challenge.kt, app/.../padlive/PadLiveScreen.kt | Quand le défi est ouvert, je vois encore les effets et « Enregistrer ce que je joue », et le titre du défi est entier. | 1 |
| DIALOG-69 | gêne | L08 | app/.../ui/AppSpaces.kt | Quand j'ouvre les réglages d'une piste en Simple, j'y trouve « Renommer ». | 1 |
| DIALOG-98 | gêne | L08 | app/.../ui/ThumbBar.kt | Quand j'ouvre le menu « Plus » d'une main, j'atteins « Remix » du pouce. | 1 |
| LP-61 | gêne | L08 | app/.../ui/AppSpaces.kt, app/.../ui/TopBar.kt | Quand j'ouvre Plus ou Mes projets, je trouve « Mes exports » tout de suite. | 2 |
| LP-77 | gêne | L08 | app/.../ui/AppSpaces.kt, app/.../guide/ | Quand j'ouvre le guide de ma chanson depuis Plus, je vois le texte du guide. | 1 |
| DIALOG-109 | gêne | L09 | app/.../onboarding/Welcome.kt | Quand je choisis « enregistrer ma voix » à l'accueil, je peux enregistrer un couplet entier sans construire la structure avant. | 1 |
| SEA-18 | gêne | L09 | app/.../onboarding/LaunchChoice.kt; app/.../remix/RemixFromHome.kt | Quand une séparation Remix tourne, je vois sa progression sur l'accueil et sur Mon morceau, et je la retrouve en un toucher. | 2 |
| SEA-28 | gêne | L09 | app/.../onboarding/LaunchChoice.kt; app/.../onboarding/Welcome.kt | Quand j'ai déjà un projet, « Écouter une démo » reste visible sur l'accueil. | 1 |
| SEA-75 | gêne | L09 | app/.../onboarding/LaunchChoice.kt | Quand j'ouvre l'accueil, la carte « Continuer » montre le nom de mon projet, sa phrase d'aide entière, et rien n'est caché sous la barre du bas. | 2 |
| SEA-76 | gêne | L09 | app/.../onboarding/LaunchChoice.kt; app/.../tuto/TutoResume.kt | Quand j'ai un tuto en cours, l'accueil me propose « Reprendre le tuto : chapitre N ». | 1 |
| SEA-77 | gêne | L09 | app/.../onboarding/LaunchChoice.kt; app/.../projects/NewProjectPage.kt | Quand je touche « un style en une touche », le morceau se crée et joue sans quatre écrans de choix. | 1 |
| SEA-78 | gêne | L09 | app/.../onboarding/LaunchChoice.kt | Quand je cherche un jeu sur l'accueil, je vois une carte Défis avec son icône. | 1 |
| SEA-80 | gêne | L09 | app/.../onboarding/LaunchChoice.kt; app/.../projects/CurrentProject.kt | Quand je touche Continuer, je reviens sur la piste et la vue où j'étais. | 1 |
| CMA-27 | gêne | L10 | app/.../acid/AcidScreen.kt | Quand je touche une case de la 303, sa note change. | 1 |
| LP-64 | gêne | L10 | app/.../midi/MidiScreen.kt, app/.../midi/MidiViewModel.kt | Quand mon appareil ne gère pas le MIDI, la page le dit clairement une seule fois et les réglages MIDI sont grisés. | 3 |
| SONS-01 | gêne | L10 | app/.../acid/AcidScreen.kt, project-model/.../NoteNames.kt, project-model/src/main/resources/i18n/*/tuto_*.json | Quand le tuto me demande un B♭ (ou Si♭), je vois exactement ce nom sur la touche du clavier de la 303. | 2 |
| SONS-28 | gêne | L10 | app/.../synth/FloatingKeyboard.kt | Quand je lis l'étiquette d'octave, elle correspond aux touches affichées. | 1 |
| SONS-56 | gêne | L10 | app/.../record/RecordBar.kt | Pendant une prise, je peux annuler ce que je viens de jouer. | 1 |
| SONS-77 | gêne | L10 | app/.../record/RecordBar.kt, app/.../audiotracks/AudioTracksScreen.kt | Quand j'annule une prise micro, aucune piste vide ne reste. | 1 |
| DIALOG-12 | gêne | L11 | project-model/.../model/PackCatalog.kt, app/.../library/LibraryScreen.kt | Quand je cherche un son avec le mot courant de ma langue (ex. « alkış » en turc), je trouve le son (ici le clap). | 1 |
| DIALOG-13 | gêne | L11 | project-model/.../model/PackCatalog.kt | Quand je tape un mot sans ses lettres spéciales (ex. « cirpma » pour « çırpma »), la recherche trouve quand même le son. | 1 |
| DIALOG-14 | gêne | L11 | app/.../library/SoundShelfBrowser.kt | Quand j'ouvre un dossier de sons en grande police ou sur tablette, chaque nom de son se lit sans être coupé au milieu d'un mot. | 5 |
| DIALOG-15 | gêne | L11 | app/.../library/LibraryScreen.kt | Quand je glisse sur les onglets de familles de sons, la liste défile sans changer d'onglet. | 1 |
| DIALOG-78 | gêne | L11 | app/.../sounds/SoundBrowser.kt | Quand je cherche « keman » dans les sons du synthé, je trouve les cordes. | 1 |
| DIALOG-81 | gêne | L11 | app/.../sounds/SoundBrowser.kt, project-model/src/main/resources/i18n/*/ | Quand je choisis un son en mode Simple, les noms sont en mots de tous les jours, sans jargon. | 2 |
| DIALOG-82 | gêne | L11 | app/.../sounds/SoundBrowser.kt, app/.../synth/TrackBar.kt | Quand je garde un son sous un nouveau nom, la puce de la piste montre ce nom-là. | 2 |
| DIALOG-83 | gêne | L11 | app/.../sounds/SoundBrowser.kt | Quand je touche un son gardé, mes réglages non sauvés ne sont pas écrasés sans me demander. | 1 |
| DIALOG-84 | gêne | L11 | app/.../sounds/SoundBrowser.kt, app/.../library/SoundShelfBrowser.kt | Quand l'appli dit « touche ☆ sur un son », je vois une ☆ sur chaque tuile. | 2 |
| DIALOG-90 | gêne | L11 | app/.../sounds/SoundBrowser.kt | Quand le nom de son que je tape est déjà pris, l'appli propose de remplacer et garde mon nom tapé. | 3 |
| CMA-103 | gêne | L12 | app/.../live/LiveScreen.kt, app/.../record/RecordBar.kt | Quand je lance REC, la grille ne bouge pas et le pad sous mon doigt se lance. | 1 |
| LP-53 | gêne | L12 | engine/src/main/cpp/core/ClipLauncher.cpp, app/.../padlive/PadLiveScreen.kt | Quand une boucle joue déjà et que je touche un autre pad boucle, il attend la mesure suivante avec un anneau pâle. | 2 |
| CMA-84 | gêne | L13 | app/.../session/SessionScreen.kt, ui-components/.../Adaptive.kt | En paysage, l'écran du projet utilise toute la place et « Enregistrer » est visible. | 1 |
| DIALOG-140 | gêne | L13 | app/.../session/SessionScreen.kt, app/.../mixer/WhatPlays.kt | Quand je lis l'aide « Morceau » en Simple, elle décrit ce que je vois (et « Ce qui joue » montre qui joue où). | 1 |
| DIALOG-62 | gêne | L13 | app/.../session/SessionScreen.kt | Quand je renomme une partie qui revient plusieurs fois, l'appli me prévient que toutes ses occurrences changent (ou ne renomme que celle-ci). | 1 |
| SEA-02 | gêne | L13 | app/.../session/SessionScreen.kt | Quand j'ajoute ma première partie dans « Parties », je reste sur « Parties » pour enchaîner la suivante. | 1 |
| SEA-07 | gêne | L13 | app/.../session/SessionScreen.kt | Quand je regarde la liste des parties (grande police ou tablette), chaque nom de partie tient sur une ligne lisible. | 3 |
| SEA-10 | gêne | L13 | app/.../session/SessionScreen.kt | Quand j'ouvre la structure, je vois intro, couplet et refrain d'un coup d'œil sans six écrans de défilement. | 1 |
| SEA-11 | gêne | L13 | app/.../session/SessionScreen.kt | Quand « une fois de plus » est grisé, une phrase me dit pourquoi. | 1 |
| SEA-12 | gêne | L13 | app/.../session/SessionScreen.kt; app/.../export/ShareSheet.kt | Quand je compte les parties, le même nombre s'affiche sur tous les écrans. | 1 |
| SEA-13 | gêne | L13 | app/.../session/SessionScreen.kt | Quand j'ajoute la partie Montée (Build-up), elle entre avec la longueur que dit la consigne, pas 1 mesure. | 3 |
| SEA-15 | gêne | L13 | app/.../session/SessionScreen.kt | Quand je touche le « + » à côté d'une partie, je comprends qu'il ajoute une répétition (ou il ajoute une partie). | 1 |
| CMA-38 | gêne | L14 | app/.../mixer/SimpleMix.kt | Dans le Mix du Mode simple, je vois toutes mes pistes, Acid 303 comprise. | 1 |
| CMA-49 | gêne | L14 | app/.../mixer/AutomationCard.kt | Quand je glisse vers le haut sur la courbe, la page défile sans changer la courbe. | 1 |
| CMA-54 | gêne | L14 | app/.../mixer/AutomationCard.kt | Pendant la lecture, « Montrer le réglage » montre le Cutoff qui suit la courbe. | 1 |
| CMA-60 | gêne | L14 | app/.../mixer/EffectsPanel.kt | Avec un compresseur fort et la musique en lecture, la réduction de gain bouge. | 1 |
| CMA-62 | gêne | L14 | app/.../mixer/AutomationCard.kt | La courbe de la partie Break montre ses 8 mesures. | 1 |
| DIALOG-02 | gêne | L14 | app/.../mixer/AutomationCard.kt | Quand je choisis une courbe à automatiser, la piste et le réglage portent les mêmes noms que dans le tuto (ex. « Acid 303 » › « Cutoff »). | 1 |
| SEA-47 | gêne | L14 | app/.../ui/TopBar.kt | Quand j'annule deux fois de suite, mon deuxième appui annule encore : « Rétablir » ne prend pas la place d'« Annuler ». | 2 |
| SONS-17 | gêne | L14 | app/.../mixer/SimpleMix.kt, app/.../mixer/Console.kt | Quand la police est grande (130 à 200 %), je lis les noms des pistes du Mix sans coupure au milieu d'un mot. | 6 |
| SONS-54 | gêne | L14 | app/.../mixer/SimpleMix.kt, app/.../session/SessionScreen.kt | Quand le morceau a une piste Acid 303 et une piste Voix, je les retrouve sous ces noms dans Mon morceau et dans le Mix. | 2 |
| CMA-63 | gêne | L15 | app/.../guide/GuideViewModel.kt | Un solo voulu n'est pas marqué « À corriger » et ne fait pas reculer le Guide. | 1 |
| CMA-85 | gêne | L15 | app/.../audiotracks/AudioTracksScreen.kt | Quand je choisis une prise, elle ne se lance pas toute seule et les boutons ne changent pas de place. | 1 |
| CMA-86 | gêne | L15 | app/.../audiotracks/AudioTracksScreen.kt | Quand je touche la piste « Voix », c'est son écran qui s'ouvre. | 1 |
| CMA-87 | gêne | L15 | app/.../audiotracks/AudioTracksScreen.kt | Mes deux pistes de voix ont des noms différents et « Changer le son » n'est pas proposé pour un enregistrement micro. | 1 |
| CMA-89 | gêne | L15 | app/.../audiotracks/AudioTracksScreen.kt | Quand je touche le bouton d'enregistrement, l'enregistrement démarre (la page ne bouge pas sous mon doigt). | 1 |
| CMA-92 | gêne | L15 | app/.../audiotracks/AudioTracksScreen.kt | Quand je choisis une prise pendant la lecture du morceau entier, la lecture continue sur tout le morceau. | 1 |
| CMA-97 | gêne | L15 | app/.../help/, project-model/src/main/resources/i18n/pl/*.json | L'aide sur les pads décrit le bouton tel qu'il est à l'écran. | 1 |
| DIALOG-09 | gêne | L15 | app/.../learn/GlossaryPage.kt | Quand je touche « ▶ Écouter un exemple » dans une aide, l'exemple joue tout de suite et le bouton montre qu'il joue. | 2 |
| CMA-99 | gêne | L16 | project-model/.../SoundLibrary.kt, project-model/src/main/resources/i18n/*/model.json | Les pads gardent le même nom en Mode simple et en Pro. | 1 |
| DIALOG-113 | gêne | L16 | app/.../library/WizardScreen.kt | Quand je vois les 16 cases de rythme dans l'assistant, je peux les toucher, ou un texte dit que c'est un aperçu. | 1 |
| DIALOG-114 | gêne | L16 | app/.../library/WizardScreen.kt | Quand je touche Retour à l'étape 5 de l'assistant, je reviens à l'étape 4. | 1 |
| DIALOG-118 | gêne | L16 | app/.../library/WizardScreen.kt, project-model/.../model/StarterWizard.kt | Quand je choisis la forme « Court », le morceau créé a exactement les parties annoncées, nommées dans ma langue. | 1 |
| DIALOG-120 | gêne | L16 | app/.../library/WizardScreen.kt | Quand les sons du style se téléchargent, je vois l'avancement ou une erreur, avec un bouton Annuler. | 1 |
| DIALOG-126 | gêne | L16 | app/.../library/WizardScreen.kt, project-model/.../model/StarterWizard.kt | Quand l'assistant crée le morceau, les pistes et parties portent les noms qu'il annonçait (« Nappe / Accords », une seule ligne « Refrain »). | 1 |
| LP-07 | gêne | L16 | app/.../library/WizardScreen.kt, project-model/src/main/resources/i18n/ar/*.json | Quand j'utilise l'assistant en arabe, tout est en arabe et un même son porte un seul nom. | 1 |
| LP-78 | gêne | L16 | app/.../library/WizardScreen.kt, project-model/.../StarterWizard.kt | Quand l'assistant annonce un kit 909 et des effets, je les retrouve dans mon morceau. | 1 |
| CMA-03 | gêne | L17 | app/.../remix/CutScreen.kt | Quand je découpe d'une main (pouce gauche), j'atteins les outils, les poignées, les morceaux, la minicarte et « + » sans faire défiler. | 10 |
| CMA-05 | gêne | L17 | app/.../remix/CutScreen.kt | Quand j'envoie un bout sur les pads, le message « … est sur le pad live 1 » part seul sans pousser ni couvrir les boutons. | 2 |
| CMA-06 | gêne | L17 | app/.../remix/CutScreen.kt | Quand j'envoie un bout sur une piste, les puces Voix/Batterie restent et les 4 boutons d'envoi gardent leur nom. | 1 |
| CMA-10 | gêne | L17 | app/.../remix/CutScreen.kt | Quand j'ai choisi des morceaux, je vois comment en retirer un (bouton « Retirer » ou retoucher le morceau). | 1 |
| CMA-11 | gêne | L17 | app/.../remix/CutScreen.kt | En arrivant sur Découper, je vois la liste des phrases, le choix du mode et les destinations sans les chercher sous la forme d'onde ou le Guide. | 3 |
| CMA-14 | gêne | L17 | app/.../remix/CutScreen.kt | Quand je touche le bloc d'une phrase dans la forme d'onde, elle est choisie et « Sur les pads » s'active. | 3 |
| CMA-23 | gêne | L17 | app/.../remix/CutScreen.kt, app/.../guide/GuidePanel.kt | Quand j'envoie une voix sur un pad, le bouton est visible au-dessus du Guide et je lis « Voix 2 est sur le pad 3 ». | 1 |
| DIALOG-19 | gêne | L18 | app/.../ui/ModeChoice.kt, app/.../library/WizardScreen.kt | Quand j'utilise TalkBack au début, j'entends « Retour », « Fermer », « Écouter ce style » et le nom de la poignée du panneau. | 1 |
| DIALOG-24 | gêne | L18 | app/.../ui/ModeChoice.kt, app/.../ui/AppSpaces.kt | Quand je passe de Simple à Pro, chaque piste garde le même nom. | 1 |
| DIALOG-25 | gêne | L18 | app/.../ui/ModeChoice.kt, app/.../guide/ | Quand je passe d'un mode à l'autre, la progression du même projet affiche le même pourcentage. | 2 |
| DIALOG-41 | gêne | L18 | app/.../ui/PlayStrip.kt | Quand je touche « Jouer à partir d'ici » pendant la lecture, la lecture saute à cette partie (ou l'écran dit qu'elle attend la fin de la partie). | 1 |
| SEA-24 | gêne | L18 | app/.../ui/PlayStrip.kt; app/.../ui/ThumbBar.kt | Quand le morceau arrive à la fin, la lecture s'arrête ou reprend au début, le compteur ne dépasse jamais la dernière mesure. | 1 |
| SEA-31 | gêne | L18 | app/.../ui/PlayStrip.kt; app/.../ui/PartHeader.kt | Quand j'ouvre le choix de partie ou de position, chaque partie a un repère visuel (lettre, couleur) et la liste se comprend sans tout lire. | 3 |
| SEA-32 | gêne | L18 | app/.../ui/PlayStrip.kt | Quand je touche « écouter juste avant le premier grand moment », la lecture part juste avant ce moment, pas de l'intro. | 1 |
| CMA-65 | gêne | L19 | app/.../export/ExportOptions.kt | Quand j'exporte tout le morceau, mon fondu « Aucun » est gardé. | 1 |
| CMA-91 | gêne | L19 | app/.../export/ExportCheck.kt | La liste des pistes muettes cite toutes celles que j'ai coupées. | 1 |
| DIALOG-104 | gêne | L19 | app/.../export/video/VideoSheet.kt | Quand je crée la vidéo, je vois un pourcentage et une phrase complète jusqu'à la fin. | 2 |
| DIALOG-26 | gêne | L19 | app/.../export/MyExports.kt, app/.../export/ShareSheet.kt | Quand je renvoie un fichier depuis « Mes exports », la feuille de partage et l'envoi portent le nom du fichier, pas « · 1 » ou « · 2 ». | 4 |
| SEA-57 | gêne | L19 | app/.../export/MyExports.kt | Quand j'ouvre Mes exports, je vois quelle version est à jour et laquelle date d'avant un changement. | 2 |
| SEA-58 | gêne | L19 | app/.../export/MyExports.kt | Quand je regarde Mes exports, chaque fichier affiche sa vraie taille. | 1 |
| LP-04 | gêne | L20 | app/.../padlive/PadLivePages.kt, project-model/src/main/resources/i18n/*/padlive.json | Quand je choisis le pack Trap, tous ses pads sont remplis et nommés dans ma langue. | 1 |
| LP-32 | gêne | L20 | app/.../padlive/HeldFx.kt, app/.../padlive/PadLiveScreen.kt | Quand je touche le filtre grave ↔ aigu, je vois à l'écran que l'effet agit, et son nom est entier. | 3 |
| LP-42 | gêne | L20 | app/.../padlive/PartyMode.kt | Quand je suis en mode grands pads, je peux tout couper et garder les effets. | 1 |
| LP-43 | gêne | L20 | app/.../padlive/PartyMode.kt | Quand des boucles jouent en mode Fête, le bouton montre Stop et ne rajoute pas la musique du projet. | 1 |
| LP-47 | gêne | L20 | app/.../padlive/PadLivePages.kt, app/.../padlive/PadLiveA11y.kt | Quand je regarde à côté de A B C D, le bouton des packs porte un nom ou une icône. | 2 |
| CMA-29 | gêne | L21 | app/.../synth/SynthScreen.kt, app/.../export/ShareSheet.kt | Le bandeau « Nouveau son : … » part seul et ne cache ni le clavier ni « Mes fichiers ». | 2 |
| CMA-37 | gêne | L21 | app/.../synth/SynthScreen.kt | Après un glissé vertical, l'en-tête « Mélodie · Mesure » et ses puces restent visibles. | 1 |
| DIALOG-103 | gêne | L21 | app/.../synth/TrackBar.kt, app/.../synth/SynthScreen.kt | Quand j'ouvre les réglages d'une piste sur un pliable, je vois un seul transport et l'éditeur en entier. | 1 |
| LP-63 | gêne | L21 | app/.../midi/ControllerLegend.kt, app/.../midi/KnobPages.kt | Quand je change le réglage du bouton 1, le tableau de la page MIDI montre le nouveau réglage. | 1 |
| SONS-29 | gêne | L21 | app/.../synth/ChordPads.kt, app/.../synth/PianoRoll.kt, project-model/src/main/resources/i18n/*/tuto_*.json | Quand le tuto montre l'accord pointillé de la mesure 2, il est au même temps qu'en mesure 1 et mon toucher ne pose pas d'accord parasite. | 1 |
| SONS-32 | gêne | L21 | app/.../synth/SynthScreen.kt | Quand je touche Retour dans le synthé (éditeur de son ou Notes), je reviens d'un cran à la vue de la piste, puis à l'écran d'avant, sans quitter le projet d'un coup. | 2 |
| SONS-35 | gêne | L21 | app/.../synth/SynthScreen.kt | Quand je bouge un curseur du son, la liste reste à sa place et le curseur reste sous mon doigt. | 1 |
| SONS-36 | gêne | L21 | app/.../synth/SynthScreen.kt, app/.../synth/FloatingKeyboard.kt | Quand j'ouvre les réglages du son (petit téléphone ou pliable), je vois les curseurs sur une bonne hauteur sans que le clavier se rouvre seul. | 3 |
| SONS-47 | gêne | L21 | app/.../synth/TrackBar.kt, app/.../library/SoundShelfBrowser.kt | Quand je change le son d'une piste mélodique, le choix s'ouvre sur les sons de cette famille, pas sur les basses. | 1 |
| SONS-51 | gêne | L21 | app/.../synth/TakeLoop.kt | Quand ma prise est finie, le bandeau « 4 mesures » disparaît et dit la même chose en Simple et en Pro. | 1 |
| CMA-16 | gêne | L22 | app/.../remix/RemixScreen.kt | Sur Remix, je ne vois qu'un seul bouton pour chaque action (un ✂, un « Choisir une chanson », un « Télécharger le modèle »). | 3 |
| CMA-17 | gêne | L22 | app/.../remix/RemixScreen.kt | Sur Remix, la page utilise tout l'écran, sans fenêtre de 4 lignes à faire défiler. | 1 |
| CMA-53 | gêne | L22 | app/.../analysis/AnalysisViews.kt | Pendant la lecture, l'analyseur montre la courbe Graves · Médiums · Aigus. | 1 |
| DIALOG-54 | gêne | L22 | app/.../remix/RemixScreen.kt | Quand je coupe Batterie/Basse/Reste/Voix avec TalkBack, j'entends si chaque partie est active ou coupée. | 1 |
| DIALOG-57 | gêne | L22 | app/.../remix/RemixScreen.kt | Quand je télécharge le modèle de séparation, le choix de chanson s'ouvre une fois prêt, l'écran rappelle ma chanson et le guide parle du remix. | 1 |
| SONS-06 | gêne | L22 | app/.../remix/StemBoardScreen.kt, app/.../remix/StemBoard.kt | Quand je choisis un étirement sur le tableau des pistes séparées, je vois toujours les 4 courbes à une hauteur lisible. | 1 |
| SONS-57 | gêne | L22 | app/.../remix/StemBoardScreen.kt, app/.../remix/StemBoardRouter.kt | Quand je découpe sur les pads 9 à 14, le message me dit où les trouver. | 1 |
| SONS-60 | gêne | L22 | app/.../remix/StemBoardScreen.kt | Après la séparation, je vois et touche « Couper ce que je veux » au pouce, sans bouton flottant par-dessus. | 2 |
| SONS-72 | gêne | L22 | app/.../remix/StemBoardScreen.kt | Quand la chanson choisie est plus longue que le projet, l'appli me dit que la fin sera coupée. | 1 |
| CMA-52 | gêne | L23 | app/.../mixer/MixerScreen.kt, app/.../tuto/TutoPanel.kt | Pendant le tuto, « Automatiser » et les puces de volume cible (Club) restent au-dessus du panneau et répondent. | 3 |
| CMA-71 | gêne | L23 | app/.../mixer/MasterLoudness.kt, project-model/src/main/resources/i18n/*/tuto_*.json | Le tuto me fait régler le volume cible là où il se trouve, et le chapitre se coche quand je l'ai réglé. | 1 |
| DIALOG-05 | gêne | L23 | app/.../mixer/QuickFx.kt, app/.../mixer/EffectsBox.kt | Quand je garde le doigt sur une ambiance, morceau arrêté, j'entends l'ambiance pendant l'appui. | 1 |
| DIALOG-06 | gêne | L23 | app/.../mixer/QuickFx.kt, app/.../mixer/EffectsBox.kt | Quand j'ouvre les effets depuis Pad Live, le titre nomme Pad Live (ou sa piste), pas « Remix ». | 1 |
| DIALOG-111 | gêne | L23 | app/.../mixer/WhatPlays.kt | Quand j'ouvre « Ce qui joue », une piste muette ou une courbe d'une autre partie est signalée comme ne jouant pas ici. | 2 |
| SEA-53 | gêne | L23 | app/.../mixer/MixerScreen.kt | Quand j'ouvre l'onglet Mix en Pro, la page s'ouvre en haut sur les tranches de volume. | 2 |
| SEA-56 | gêne | L23 | app/.../mixer/MixerScreen.kt | Quand j'exporte en MIDI, la confirmation apparaît tout de suite là où je regarde. | 1 |
| SEA-67 | gêne | L23 | app/.../export/ShareSheet.kt; app/.../mixer/MixerScreen.kt; app/.../export/ExportReport.kt | Quand je choisis une cible de volume (Club, Streaming…), le texte et le niveau affichés correspondent à cette cible, en Simple comme en Pro. | 4 |
| SEA-86 | gêne | L23 | app/.../mixer/MixerScreen.kt | Quand je cherche l'export MIDI dans Mix › Exporter, je le vois sans deviner « Avancé » ni faire défiler. | 1 |
| CMA-09 | gêne | L24 | app/.../remix/RemixFromHome.kt, app/.../session/SessionScreen.kt | Depuis Ma chanson, je vois un bouton qui me ramène au Remix en cours. | 1 |
| CMA-19 | gêne | L24 | app/.../remix/SeparationService.kt, app/.../remix/SeparationJob.kt | Quand je sépare une chanson de 40 s, j'attends quelques minutes avec une seule barre et le temps restant. | 3 |
| DIALOG-134 | gêne | L24 | app/.../remix/SongImportSheet.kt | Quand l'avertissement « la fin sera coupée » s'affiche, je le ferme du pouce. | 1 |
| DIALOG-52 | gêne | L24 | app/.../remix/RemixFromHome.kt | Quand je choisis où mettre ma chanson, le choix recommandé est à portée du pouce. | 1 |
| DIALOG-53 | gêne | L24 | app/.../remix/RemixFromHome.kt, app/.../remix/SeparationJob.kt | Quand j'annule la séparation, elle s'arrête tout de suite et l'écran dit « annulé ». | 1 |
| DIALOG-55 | gêne | L24 | app/.../remix/RemixFromHome.kt | Quand je veux réutiliser une chanson déjà séparée, le bouton « Utiliser cette chanson » est à portée du pouce. | 1 |
| DIALOG-76 | gêne | L24 | app/.../remix/SongImportSheet.kt | Quand l'import allonge mon projet, un message me le dit. | 1 |
| DIALOG-77 | gêne | L24 | app/.../remix/SongImportSheet.kt | Quand je choisis que la chanson suive mon tempo, le message confirme ce choix-là. | 1 |
| CMA-43 | gêne | L25 | app/.../ui/TopBar.kt, app/.../synth/SynthScreen.kt | Quand j'annule, l'écran ne bouge pas et la grille reste où elle était. | 1 |
| CMA-45 | gêne | L25 | app/.../ui/TopBar.kt | Quand j'annule en Mode simple, un petit message me dit ce qui a été annulé. | 1 |
| DIALOG-100 | gêne | L25 | app/.../ui/TopBar.kt | Quand je touche « Aide » dans le menu ⋮ pendant le tuto, une aide s'ouvre. | 1 |
| DIALOG-59 | gêne | L25 | app/.../ui/TopBar.kt, app/.../session/PartSheet.kt | Quand j'ouvre le menu d'une partie (« A ▾ »), je peux la renommer de là, ou « Montre-moi » me mène à l'endroit. | 4 |
| DIALOG-61 | gêne | L25 | app/.../ui/TopBar.kt, app/.../tuto/ | Quand une étape du tuto demande le Drop, l'écran est sur le Drop. | 1 |
| SEA-25 | gêne | L25 | app/.../ui/TopBar.kt; app/.../ui/PlayStrip.kt | Quand le morceau joue, le compteur du haut avance avec la lecture. | 1 |
| SEA-42 | gêne | L25 | app/.../ui/TopBar.kt | Quand je veux ouvrir Mes projets depuis un morceau, un bouton à portée du pouce m'y emmène. | 1 |
| SONS-73 | gêne | L25 | app/.../ui/TopBar.kt, app/.../record/RecordChoice.kt | Quand je touche REC, les choix (micro, clavier, pads) sont toujours dans le même ordre. | 1 |
| DIALOG-30 | gêne | L26 | app/.../projects/NewProjectPage.kt, app/.../onboarding/LaunchChoice.kt | Quand je choisis Pro pour un nouveau morceau abandonné, la carte « Continuer » de mon ancien projet garde son mode. | 1 |
| DIALOG-31 | gêne | L26 | app/.../projects/NewProjectPage.kt | Quand j'écoute une démo puis quitte la liste, la démo s'arrête. | 1 |
| DIALOG-32 | gêne | L26 | app/.../projects/NewProjectPage.kt, app/.../ui/ModeChoice.kt | Quand je crée un deuxième morceau, l'appli ne me redemande pas « Simple ou Pro ? ». | 2 |
| DIALOG-33 | gêne | L26 | app/.../projects/NewProjectPage.kt | Quand je touche une démo dans « Nouveau morceau », elle s'ouvre (pas seulement l'écoute). | 1 |
| DIALOG-42 | gêne | L26 | app/.../projects/ProjectsScreen.kt | Quand je supprime un projet depuis mon projet, je reviens à un écran logique (Mes projets), pas à l'accueil. | 1 |
| DIALOG-43 | gêne | L26 | app/.../projects/ProjectsScreen.kt, app/.../ui/NameField.kt | Quand j'ouvre « Renommer » depuis Mes projets, je peux taper le nom tout de suite. | 1 |
| DIALOG-46 | gêne | L26 | app/.../projects/ProjectsScreen.kt, app/.../ui/AppRoot.kt | Quand j'ouvre Mes projets depuis le studio puis touche ←, je reviens dans mon morceau et la musique ne s'arrête pas sans le dire. | 3 |
| DIALOG-92 | gêne | L27 | app/.../ui/TempoSheet.kt | Quand je tape 112 sur le pavé du tempo, la feuille ne bouge pas entre deux chiffres. | 1 |
| DIALOG-93 | gêne | L27 | app/.../ui/TempoSheet.kt | Quand je glisse sur la feuille Tempo, elle défile sans taper de chiffre. | 1 |
| DIALOG-94 | gêne | L27 | app/.../ui/TempoSheet.kt, app/.../tuto/TutoPanel.kt | Quand le tuto est ouvert, je peux lire les textes de la feuille Tempo. | 1 |
| SEA-50 | gêne | L27 | app/.../session/TimelineScreen.kt; app/.../session/PartSheet.kt | Quand je fais un appui long sur une partie de la Timeline, j'ai la même fiche que dans Parties, avec Renommer, et « Insérer après » grisé dit pourquoi. | 1 |
| SEA-51 | gêne | L27 | app/.../session/TimelineScreen.kt | Quand je touche « Voir tout le morceau », tout le morceau tient à l'écran jusqu'à la dernière mesure et les noms de parties se lisent. | 2 |
| SEA-52 | gêne | L27 | app/.../session/TimelineScreen.kt; app/.../ui/AppRoot.kt | Quand le téléphone est déplié, la Timeline prend la place gagnée : plus de morceau ou des pistes plus hautes, sans transport en double ni bande vide. | 2 |
| CMA-70 | gêne | L28 | app/.../tuto/TutoPanel.kt | Après « Montre-moi », soit l'étape est validée, soit je peux refaire le geste avec un bouton « Je le fais ». | 1 |
| SEA-09 | gêne | L28 | app/.../tuto/TutoController.kt; project-model/src/main/resources/i18n/<lang>/tuto_*.json | Quand le tuto me dit où régler la longueur d'une partie, le geste décrit ouvre bien « Longueur » au lieu de lancer la lecture. | 1 |
| SEA-37 | gêne | L28 | app/.../tuto/TutoController.kt; app/.../session/SessionScreen.kt | Quand je fais une chanson courte intro, montée, moment fort, les parties se jouent dans cet ordre. | 1 |
| SONS-16 | gêne | L28 | project-model/.../tuto/TutoChecks.kt, project-model/src/main/resources/i18n/*/tuto_*.json | Quand le tuto demande une frappe sur deux plus douce, il ne valide pas tant que tout est à 100 % et me dit comment baisser la force. | 2 |
| SONS-30 | gêne | L28 | project-model/src/main/resources/i18n/*/tuto_*.json, app/.../synth/TrackBar.kt | Quand le tuto annonce une piste « basse analogique », la piste porte ce son et des réglages de basse. | 1 |
| SONS-50 | gêne | L28 | project-model/src/main/resources/i18n/*/tuto_*.json | Quand le tuto me dit de toucher les 2 notes de la mesure 1, il n'en reste pas une 3e à toucher ailleurs. | 1 |
| SONS-61 | gêne | L28 | project-model/.../tuto/TutoChecks.kt, app/.../rhythm/RhythmScreen.kt | Quand le tuto demande un swing précis, il valide à cette valeur (pas avant, pas jamais) et une marque me la montre sur le réglage. | 3 |
| SONS-78 | gêne | L28 | project-model/.../tuto/TutoChecks.kt, app/.../synth/TrackAdd.kt | Quand le tuto me fait créer la piste Basse, je n'ai pas deux basses sans savoir pourquoi. | 1 |
| SONS-83 | gêne | L28 | app/.../tuto/TutoPanel.kt, app/.../rhythm/RhythmScreen.kt | Quand le tuto me dit combien de cases il reste, je lis ce texte sans qu'un bandeau le cache. | 1 |
| TUTOA-11 | gêne | L28 | A/tuto/TutoController.kt;A/tuto/TutoPanel.kt | Quand un chapitre me dit « Bravo », je le vois coché dans la liste des chapitres, ou on me dit quelle écoute manque. | 5 |
| TUTOA-15 | gêne | L28 | A/tuto/TutoPanel.kt;A/tuto/TutoReadability.kt | Quand une nouvelle étape s'ouvre, je lis sa consigne et ce qui reste à faire sans ouvrir « Lire la suite ». | 4 |
| TUTOA-23 | gêne | L28 | A/tuto/TutoPanel.kt | Quand je touche « Plus tard » une fois, la carte du kit se ferme. | 1 |
| TUTOA-24 | gêne | L28 | A/tuto/TutoController.kt;M/tuto/TutoKit.kt | Quand le chapitre 2 annonce un kit, j'ai le kit entier annoncé, pas quatre pads seulement. | 1 |
| TUTOA-32 | gêne | L28 | A/tuto/TutoPanel.kt | Quand un exemple finit ou que mon morceau joue, le bouton sous mon doigt garde sa place et son rôle. | 2 |
| TUTOA-33 | gêne | L28 | A/tuto/TutoPanel.kt | Quand je suis sur une étape, je vois un seul bouton pour avancer et « Précédent » écrit en toutes lettres. | 2 |
| TUTOA-34 | gêne | L29 | A/tuto/TutoController.kt;A/tuto/TutoPanel.kt | Quand j'ai écouté l'exemple jusqu'au bout, l'appli ne me dit jamais que je l'ai sauté. | 2 |
| TUTOA-35 | gêne | L29 | A/tuto/TutoPanel.kt | Quand je touche la flèche de la carte, elle se replie et libère le piano. | 1 |
| TUTOA-37 | gêne | L29 | A/tuto/TutoPanel.kt | Quand je touche la liste des étapes restantes, je les vois toutes et j'y vais. | 2 |
| TUTOA-50 | gêne | L29 | I/tuto_*.json | Quand je suis en mode simple, le tuto emploie des mots de tous les jours et explique les chiffres comme −14. | 5 |
| TUTOA-51 | gêne | L29 | project-model/src/main/resources/tutos/*.json;M/tuto/TutoChecks.kt | Quand la consigne parle de deux mesures ou d'un bouton, ce bouton existe et l'étape demande bien les deux mesures. | 2 |
| TUTOA-54 | gêne | L29 | A/tuto/TutoPanel.kt;A/rhythm/KitAndPadSheets.kt | Quand j'ouvre la feuille de tonalité, rien n'est choisi d'avance et elle ne saute pas sous mon doigt. | 2 |
| TUTOA-60 | gêne | L29 | A/tuto/TutoController.kt | Quand une étape est déjà faite, je la vois cochée avant le « Bravo » du chapitre. | 1 |
| TUTOA-61 | gêne | L29 | A/tuto/TutoResume.kt;A/projects/ProjectsScreen.kt | Quand je lance un tuto alors qu'un autre est en cours, l'appli me prévient et me dit quel projet a un tuto. | 1 |
| TUTOA-65 | gêne | L29 | M/tuto/TutoChecks.kt;A/tuto/TutoPanel.kt | Quand il reste des rolls ou un triolet à poser, le tuto me le dit. | 1 |
| TUTOA-67 | gêne | L29 | A/tuto/TutoPanel.kt;A/tuto/TutoResume.kt | Quand je ferme le tutoriel fini, sa barre disparaît et libère le bouton du dessous. | 1 |
| TUTOB-25 | gêne | L29 | M/tuto/TutoChecks.kt ; A/tuto/TutoPanel.kt | Quand je pose une note, je vois le compteur baisser d'une note, le même nombre que la consigne. | 15 |
| TUTOB-26 | gêne | L29 | M/tuto/TutoCourse.kt ; I/tuto*.json ; M/tuto/TutoKit.kt | Quand la consigne nomme un pad ou une piste, je vois ce même nom à l'écran et c'est lui qui est ouvert. | 16 |
| TUTOB-27 | gêne | L29 | I/tuto*.json ; M/tuto/TutoCourse.kt | Quand la consigne utilise un mot de musicien, je vois sa petite explication. | 8 |
| TUTOB-28 | gêne | L29 | M/tuto/TutoCourse.kt ; I/tuto*.json | Quand je lis une étape, je vois une action à la fois et le geste à faire. | 4 |
| TUTOB-29 | gêne | L29 | A/tuto/TutoPanel.kt ; A/tuto/TutoReadability.kt | Quand je lis le panneau du tuto, je vois chaque phrase et chaque bouton en entier. | 9 |
| TUTOB-30 | gêne | L30 | A/tuto/TutoPanel.kt ; M/tuto/TutoKit.kt | Quand j'ai dit Plus tard ou chargé le kit, je ne vois plus l'offre du kit à chaque étape. | 4 |
| TUTOB-31 | gêne | L30 | M/tuto/TutoKit.kt ; A/tuto/TutoPanel.kt | Quand le tuto me propose un kit, je vois le même nom de kit sur le bouton Kit. | 2 |
| TUTOB-32 | gêne | L30 | A/tuto/TutoController.kt ; M/tuto/TutoCourse.kt | Quand je choisis un style à 132 BPM, je vois mon projet à 132. | 3 |
| TUTOB-33 | gêne | L30 | I/tuto*.json ; M/tuto/TutoCourse.kt | Quand je finis une partie, le message dit les instruments qui jouent vraiment. | 3 |
| TUTOB-34 | gêne | L30 | M/tuto/TutoCourse.kt ; I/tuto*.json | Quand je lis l'étape des coups à effacer, je vois une seule consigne qui dit ce qu'il y a à faire. | 2 |
| TUTOB-42 | gêne | L30 | A/tuto/TutoPanel.kt | Quand je suis sur Envoyer, je vois en entier le bouton pour revenir à mon étape. | 1 |
| TUTOB-46 | gêne | L30 | A/tuto/TutoController.kt ; A/session/SessionScreen.kt | Quand le morceau joue et que je touche Aller à la partie, la partie s'ouvre. | 1 |
| TUTOB-53 | gêne | L30 | A/tuto/TutoPanel.kt | Quand j'arrête la démo, le bouton touché arrête la démo et ne passe pas à la suite. | 1 |
| TUTOB-56 | gêne | L30 | M/tuto/TutoChecks.kt | Quand j'écoute mon résultat comme demandé, je vois l'étape réussie. | 1 |
| TUTOB-57 | gêne | L30 | A/tuto/TutoController.kt ; M/tuto/TutoPlay.kt | Quand je touche Montre-moi, je vois le doigt aller sur le bon réglage ou bouton. | 2 |
| TUTOB-62 | gêne | L30 | I/tuto*.json | Quand le tuto nomme un bouton, je vois un bouton de ce nom. | 2 |
| TUTOB-66 | gêne | L30 | M/tuto/TutoCourse.kt ; M/tuto/TutoChecks.kt | Quand l'étape me demande des coups, je vois combien et où, et elle ne se valide pas dès le premier. | 1 |
| CMA-104 | gêne | L31 | app/.../guide/GuidePanel.kt, app/.../tuto/TutoPanel.kt | En paysage, la bulle ne me renvoie pas vers une barre Guide qui n'est pas là. | 1 |
| CMA-58 | gêne | L31 | app/.../guide/GuidePanel.kt, app/.../ui/AppRoot.kt | Quand je touche « Aller au Build-up », l'en-tête montre le Build-up. | 1 |
| SEA-22 | gêne | L31 | app/.../guide/GuidePanel.kt; app/.../session/SessionScreen.kt | Quand le Guide est ouvert sur Mon morceau ou Structure, la liste des parties et ses boutons restent visibles et touchables. | 4 |
| SEA-39 | gêne | L31 | app/.../guide/GuidePanel.kt; app/.../mixer/MixerScreen.kt | Quand le Guide ou la carte du tuto est ouvert sur Mix, les curseurs et le bouton « Annuler » de la fabrication restent visibles. | 2 |
| SEA-62 | gêne | L31 | app/.../guide/GuidePanel.kt | Quand le Guide propose ses 4 boutons sur Envoyer, les 4 sont visibles au-dessus de la barre du bas. | 1 |
| TUTOA-43 | gêne | L31 | A/guide/GuidePanel.kt | Quand le guide s'ouvre, je vois la piste et les boutons qu'il me demande de toucher, à portée du pouce. | 2 |
| TUTOA-44 | gêne | L31 | A/guide/GuidePanel.kt;A/guide/GuideChecks.kt | Quand le guide me demande d'arranger les parties, il me montre comment au lieu de me dire de passer. | 1 |
| TUTOA-45 | gêne | L31 | A/guide/GuidePanel.kt | Quand le guide me donne une gamme, elle va avec les accords et les touches affichés. | 2 |
| TUTOB-37 | gêne | L31 | A/guide/GuidePanel.kt ; A/tuto/TutoController.kt | Quand je quitte le tuto, je ne vois pas un deuxième guide s'ouvrir. | 1 |
| CMA-80 | gêne | L32 | app/.../ui/AppRoot.kt | Quand je fais Retour depuis Réglages, je reviens sur l'écran d'où je venais. | 1 |
| DIALOG-80 | gêne | L32 | app/.../ui/AppRoot.kt, project-model/.../model/StarterWizard.kt | Quand j'ai choisi une ambiance joyeuse, la gamme annoncée et le clavier vont avec. | 1 |
| SEA-03 | gêne | L32 | app/.../ui/AppRoot.kt; app/.../session/SessionScreen.kt | Quand je crée une partie en copiant B, le message dit « copie de la partie B ». | 1 |
| SEA-04 | gêne | L32 | app/.../ui/AppRoot.kt; app/.../session/SessionScreen.kt | Quand un bandeau de confirmation apparaît, il ne cache pas les blocs ni le bas du contenu et disparaît seul ou au changement d'onglet. | 2 |
| SEA-19 | gêne | L32 | app/.../ui/AppRoot.kt; app/.../guide/GuidePanel.kt | Quand je regarde mes pistes, leurs noms sont ceux de ma chanson, l'octave affichée correspond aux touches et le pourcentage du Guide ne bouge pas tout seul. | 1 |
| SEA-38 | gêne | L32 | app/.../ui/AppRoot.kt | Quand je choisis un nouveau son pour la mélodie, je l'entends tout de suite. | 1 |
| SEA-40 | gêne | L32 | app/.../ui/AppRoot.kt | Quand je veux écouter la batterie seule en boucle, le bouton est à portée du pouce et répond. | 1 |
| SEA-87 | gêne | L32 | app/.../ui/AppRoot.kt | Quand je vois « G 30 », « D 45 », « FX » sur les pads, une aide me dit ce que ça veut dire. | 1 |
| DIALOG-66 | gêne | L33 | app/.../export/ShareSheet.kt, app/.../export/ExportService.kt | Quand j'ouvre Partager pendant qu'un export tourne, l'appli me dit qu'il est en cours et ne lance pas un second export. | 1 |
| SEA-14 | gêne | L33 | app/.../export/ShareSheet.kt | Quand j'ouvre l'onglet Envoyer, il s'ouvre en haut avec son titre visible. | 1 |
| SEA-16 | gêne | L33 | app/.../export/ShareSheet.kt | Quand j'ouvre Envoyer (Simple ou Pro, grande police), « Autres fichiers », son « ? » et « Envoyer le projet » se lisent en entier, sans être recouverts par les pastilles M4A/WAV. | 6 |
| SEA-54 | gêne | L33 | app/.../export/ExportService.kt; app/.../mixer/MixerScreen.kt | Quand j'exporte une boucle d'une mesure, elle est prête en quelques secondes. | 1 |
| SEA-63 | gêne | L33 | app/.../export/ShareSheet.kt; app/.../ui/RenameProjectBar.kt | Quand je renomme mon morceau depuis Envoyer, le champ et OK sont à portée du pouce et Retour ne perd pas le nom tapé sans prévenir. | 2 |
| SEA-64 | gêne | L33 | app/.../export/ShareSheet.kt | Quand je touche n'importe où sur le bouton Écouter de l'onglet Envoyer, le morceau joue. | 1 |
| SEA-66 | gêne | L33 | app/.../export/ShareSheet.kt; app/.../export/ExportOptions.kt | Quand je passe de Simple à Pro, le format choisi (M4A) reste le même. | 1 |
| SEA-70 | gêne | L33 | app/.../export/ShareSheet.kt | Quand je suis en Simple sur Envoyer, je peux faire défiler jusqu'à « Mes exports ». | 1 |
| SEA-17 | gêne | L34 | app/.../session/SessionScreen.kt | Quand je touche la flèche d'une carte, elle s'ouvre et sa flèche montre l'état ouvert. | 1 |
| SEA-20 | gêne | L34 | app/.../session/SessionScreen.kt; app/.../session/PartSheet.kt | Quand une partie est jouée une fois, la liste et sa fiche disent le même nombre de lectures. | 1 |
| SEA-23 | gêne | L34 | app/.../session/SessionScreen.kt | Quand le morceau joue, l'étiquette « en lecture » suit la partie qui joue vraiment. | 1 |
| SEA-33 | gêne | L34 | app/.../session/SessionScreen.kt | Quand je fais un appui long sur une partie à ajouter, les options s'ouvrent au lieu d'ajouter la partie. | 1 |
| SEA-34 | gêne | L34 | app/.../session/SessionScreen.kt | Quand je veux allonger la dernière partie (Fin), son bouton est visible et répond sans faire défiler. | 1 |
| SEA-68 | gêne | L34 | app/.../session/SessionScreen.kt; app/.../export/ShareSheet.kt | Quand j'ai des pistes et que la musique joue, l'appli ne me dit pas « Ton morceau est vide » sans expliquer qu'il faut ajouter des parties. | 2 |
| SEA-85 | gêne | L34 | app/.../session/SessionScreen.kt | Quand je regarde la liste des parties, elles sont dans l'ordre avec des lettres claires, sans doublons de nom ni « mélange » incompris. | 3 |
| TUTOB-54 | gêne | L34 | A/session/SessionScreen.kt ; M/tuto/TutoCourse.kt | Quand je fais une copie de Drop, la nouvelle partie est bien une copie de Drop. | 1 |
| DIALOG-141 | gêne | L35 | app/.../remix/CutScreen.kt | Quand je lis l'aide des outils de coupe, elle cite les boutons affichés. | 1 |
| LP-01 | gêne | L35 | app/.../remix/CutScreen.kt, app/.../live/LiveScreen.kt | Quand j'envoie un 2e bout au Live depuis Découper, il arrive dans la case B annoncée de sa colonne, avec son propre nom. | 2 |
| SONS-08 | gêne | L35 | app/.../remix/CutScreen.kt, app/.../remix/CutModel.kt, app/.../remix/PadPick.kt | Quand j'envoie sur les pads un bout déjà envoyé, l'appli me prévient ou réutilise son pad au lieu de créer une copie. | 2 |
| SONS-09 | gêne | L35 | app/.../remix/CutScreen.kt, app/.../remix/CutModel.kt | Quand je reviens sur la Découpe, je retrouve mon mode et mes bouts choisis, sans ancien message. | 2 |
| SONS-10 | gêne | L35 | app/.../remix/CutWave.kt, app/.../remix/CutScreen.kt | Quand j'utilise le lecteur d'écran sur la Découpe, chaque bout numéroté est un bouton nommé avec son état. | 5 |
| CMA-96 | gêne | L36 | project-model/src/main/resources/i18n/pl/nav.json, app/.../help/ | En Mode simple, l'aide ne cite que des boutons du Mode simple. | 1 |
| DIALOG-10 | gêne | L36 | app/.../settings/LanguagePicker.kt, app/.../guide/ | Quand je change de langue, toute l'interface passe dans la nouvelle langue, barre du guide comprise. | 3 |
| LP-71 | gêne | L36 | app/.../recette/RecetteScreen.kt, app/src/main/assets/recette.json | Quand l'appli est en hindi, la Recette et « Quoi de neuf » sont en hindi. | 1 |
| LP-72 | gêne | L36 | app/.../settings/LanguagePicker.kt | Quand j'ouvre le choix de la langue, la langue de mon téléphone est en haut. | 2 |
| SONS-42 | gêne | L37 | app/.../synth/PianoRoll.kt | Quand je suis à la mesure 2, la barre d'édition parle de la mesure 2. | 1 |
| SONS-43 | gêne | L37 | app/.../synth/PianoRoll.kt | Quand je colle, les notes vont là où la règle le montre, sans se poser par-dessus les notes existantes. | 1 |
| SONS-53 | gêne | L37 | app/.../synth/PianoRoll.kt | Quand j'ouvre « Notes » après une prise, je vois ma mélodie enregistrée. | 1 |
| TUTOB-47 | gêne | L37 | A/synth/PianoRoll.kt ; M/tuto/TutoChecks.kt | Quand le tuto me dit de toucher une note, je vois le cadre jaune sur cette note. | 1 |
| LP-75 | gêne | L38 | app/.../settings/SettingsScreen.kt | Quand je remets les réglages à zéro, l'appli demande confirmation puis dit ce qui a été remis. | 1 |
| LP-76 | gêne | L38 | app/.../settings/Notation.kt, app/.../settings/LanguagePicker.kt | Quand je change de langue puis reviens, mon choix 도레미 est gardé. | 1 |
| SEA-29 | gêne | L38 | project-model/src/main/resources/i18n/hi/*.json | Quand l'appli est en hindi en mode Simple, les mots sont de l'hindi courant, sans anglais translittéré ni jargon. | 1 |
| TUTOA-19b | gêne | L40 | A/tuto/TutoPanel.kt;A/learn/Spotlight.kt | Quand le panneau du tuto ou du Guide est ouvert, son fondu, son en-tête ou « Lire la suite » ne cachent aucun bouton ni texte de l'écran. | 3 |
| CMA-64 | détail | L02 | app/.../mixer/Console.kt | À 200 %, je lis en entier « Ce qui bouge… » sous la tranche. | 1 |
| DIALOG-88 | détail | L02 | app/.../mixer/Console.kt | Quand je lis une valeur de macro ou de placement, je vois son unité ou son échelle. | 2 |
| SONS-52 | détail | L02 | app/.../mixer/Console.kt | En arabe, les graduations du curseur s'écrivent « −12 », « −∞ », « +4 ». | 1 |
| SONS-27 | détail | L05 | app/.../rhythm/RhythmScreen.kt | Quand la rangée de tranches continue à droite, un signe me montre que je peux la faire glisser. | 1 |
| TUTOB-59 | détail | L05 | A/rhythm/RhythmScreen.kt | Quand j'ai posé des coups en trop, je vois toujours le nom du pad. | 1 |
| LP-23 | détail | L07 | app/.../padlive/Challenge.kt, app/.../padlive/PadLiveScreen.kt | Quand un défi est ouvert, je vois un seul tempo, le même en haut et dans le défi. | 1 |
| LP-30 | détail | L07 | app/.../padlive/Challenge.kt, app/.../padlive/PadLiveScreen.kt | Quand je ferme le défi, le panneau de droite redevient comme avant (effets dessinés). | 1 |
| LP-55 | détail | L07 | app/.../padlive/PerfShare.kt | Quand ma prise est gardée, « Écouter » et « Partager » sont dessinés comme des boutons. | 1 |
| SEA-79 | détail | L07 | app/.../padlive/Challenge.kt | Quand j'ouvre un défi, aucun son ne joue avant que je le demande. | 1 |
| DIALOG-70 | détail | L08 | app/.../ui/AppSpaces.kt | Quand je regarde le bouton qui coupe une piste, son mot dit qu'il coupe le son. | 1 |
| DIALOG-95 | détail | L08 | app/.../ui/ThumbBar.kt | Quand j'ouvre Remix depuis le menu, le titre garde sa casse et la tonalité est écrite dans ma langue. | 1 |
| SONS-70 | détail | L08 | app/.../ui/AppSpaces.kt | Sous la piste Audio, je lis un sous-titre utile et traduit, pas « Synth ». | 1 |
| TUTOB-44 | détail | L08 | A/rhythm/RhythmScreen.kt ; A/synth/SynthScreen.kt | Quand je regarde la rangée des pistes, je vois chaque bouton en entier. | 5 |
| DIALOG-106 | détail | L09 | app/.../onboarding/Welcome.kt, project-model/src/main/resources/i18n/*/ | Quand j'ouvre l'appli sur une tablette, le texte de bienvenue ne parle pas de poche ni de téléphone. | 1 |
| SEA-73 | détail | L09 | app/.../onboarding/LaunchChoice.kt | Quand je regarde la carte Remix de l'accueil, sa description se lit en entier. | 1 |
| SEA-74 | détail | L09 | app/.../onboarding/LaunchChoice.kt | Quand je regarde l'accueil, toutes les cartes ont des icônes de même forme et taille, textes alignés. | 1 |
| SEA-84 | détail | L09 | app/.../onboarding/Welcome.kt; app/.../onboarding/LaunchChoice.kt | Quand l'aide de l'accueil me dit où trouver les premiers pas, le chemin indiqué existe sur l'accueil. | 1 |
| CMA-83 | détail | L10 | app/.../record/RecordBar.kt | Je lis en entier « Tout le morceau » dans le choix « Enregistrer sur ». | 1 |
| DIALOG-11 | détail | L11 | app/.../library/LibraryScreen.kt, project-model/src/main/resources/i18n/*/ | Quand je supprime un pack, le texte annonce le bon nombre de touchers (confirmation comprise). | 1 |
| TUTOA-22 | détail | L11 | A/tuto/TutoPanel.kt | Quand le kit se télécharge, je ne vois plus « Plus tard ». | 2 |
| CMA-100 | détail | L12 | app/.../live/LiveScreen.kt | Dans le rail du Live, je lis « Acid 303 » en entier. | 1 |
| CMA-101 | détail | L12 | app/.../live/LiveScreen.kt | Le titre de la colonne de ma chanson se lit en entier. | 2 |
| CMA-56 | détail | L12 | app/.../live/LiveScreen.kt | Le rond en haut du Live dit ce qu'il compte, ou fait quelque chose quand je le touche. | 2 |
| CMA-98 | détail | L12 | app/.../live/LiveScreen.kt | En Pro, je lis en entier « Garder ce que je viens de jouer ». | 1 |
| LP-15 | détail | L12 | app/.../live/LiveScreen.kt | Quand j'ai coupé la colonne de la chanson dans le Live, aucun texte ne dit qu'elle joue avec la chanson. | 1 |
| CMA-48 | détail | L14 | app/.../mixer/AutomationCard.kt | Sur une courbe, je lis l'échelle en entier (18,0 kHz, 40 Hz, Temps). | 3 |
| CMA-74 | détail | L14 | app/.../mixer/SimpleMix.kt | Dans le Mix simple, toutes les colonnes sont entières et alignées, « Sortie » comprise. | 2 |
| CMA-77 | détail | L14 | app/.../mixer/SimpleMix.kt | À 130 %, je lis en entier le conseil en haut du Mix et « Normal » / « −2 » sous les curseurs. | 1 |
| CMA-90 | détail | L15 | app/.../audiotracks/AudioTracksScreen.kt | Après avoir choisi la partie A, l'option dit « partie A ». | 1 |
| CMA-93 | détail | L15 | app/.../audiotracks/AudioTracksScreen.kt | Dans chaque partie, je vois la forme d'onde de la prise et le texte ne chevauche pas la carte. | 1 |
| LP-11 | détail | L15 | app/.../help/, app/.../live/LiveScreen.kt | Quand j'affiche les légendes dans le Live, la légende du bouton ▶ est visible à l'écran. | 1 |
| TUTOA-48 | détail | L15 | A/guide/TrackSheet.kt | Quand je lis la fiche d'un effet, elle ne dit pas deux choses contraires. | 1 |
| DIALOG-112 | détail | L16 | app/.../library/WizardScreen.kt | Quand je veux fermer l'assistant, les deux choix ont une icône ou une couleur. | 1 |
| DIALOG-115 | détail | L16 | app/.../library/WizardScreen.kt, project-model/src/main/resources/i18n/*/ | Quand l'assistant me montre des sons, leurs noms sont dans ma langue (pas en anglais ni en français). | 3 |
| DIALOG-117 | détail | L16 | app/.../library/WizardScreen.kt, project-model/.../model/StarterWizard.kt | Quand l'assistant dit « couplet sans accords », la liste dessous ne contient pas la piste d'accords. | 2 |
| DIALOG-127 | détail | L16 | app/.../library/WizardScreen.kt | Quand je regarde les familles de styles, leurs noms se lisent bien (contraste suffisant). | 1 |
| DIALOG-129 | détail | L16 | app/.../library/WizardScreen.kt, app/.../ui/ThumbBar.kt | Quand le morceau du style joue, le gros bouton du haut montre qu'il joue (■), pas ▶. | 1 |
| DIALOG-20 | détail | L18 | app/.../ui/ModeChoice.kt | Quand je regarde la carte Simple, le bouton de téléchargement et la phrase sous lui se lisent en entier. | 1 |
| DIALOG-21 | détail | L18 | app/.../ui/ModeChoice.kt, project-model/src/main/resources/i18n/ar/ | Quand l'appli est en arabe, le nom de famille de style sur la carte est entièrement traduit. | 1 |
| DIALOG-22 | détail | L18 | app/.../ui/ModeChoice.kt | Quand je regarde la carte Pro, le bouton « Boucle » se voit en entier. | 1 |
| DIALOG-132 | détail | L19 | app/.../export/ShareSongUi.kt | Quand je ferme le partage sans envoyer, rien ne dit « envoyé ». | 1 |
| DIALOG-136 | détail | L19 | app/.../export/MyExports.kt | Quand je touche l'aide de « Mes exports », elle dit où sont les fichiers et comment renvoyer ou supprimer. | 1 |
| DIALOG-138 | détail | L19 | app/.../export/ShareSongUi.kt | Quand j'exporte en Club, le bilan mesure comme l'écran l'a promis (passage le plus fort). | 1 |
| DIALOG-29 | détail | L19 | app/.../export/MyExports.kt, app/.../export/ShareSongUi.kt | Quand je regarde mes fichiers exportés, chaque nom se lit avec son format, coupé seulement à la fin s'il est trop long. | 3 |
| LP-06 | détail | L20 | app/.../padlive/PlayedTakeSheet.kt | Quand ma prise est rangée sur un pad, je lis le message en entier, sans lettre rognée au bord. | 1 |
| LP-25 | détail | L20 | app/.../padlive/PadLivePages.kt | Quand je regarde le bouton des packs, je lis le nom du pack en entier. | 2 |
| LP-34 | détail | L20 | app/.../padlive/PlayedTake.kt, app/.../padlive/PadModes.kt | Quand j'ai plusieurs prises sur des pads, chacune a un nom distinct et je peux la renommer dans les réglages du pad. | 1 |
| LP-40 | détail | L20 | app/.../padlive/PlayedTakeSheet.kt | Quand j'ai annulé ma prise, le message « ta prise est sur B1 » disparaît. | 1 |
| LP-45 | détail | L20 | app/.../padlive/PlayedTake.kt, app/.../padlive/PadLiveScreen.kt | Quand j'enregistre une prise d'1 mesure, l'appli annonce partout la même longueur. | 1 |
| SONS-45 | détail | L21 | app/.../synth/SynthScreen.kt, project-model/src/main/resources/i18n/zh/*.json | Quand j'utilise le lecteur d'écran sur les réglages du son, chaque réglage a un nom parlant (« Sub » se lit comme l'oscillateur sub). | 1 |
| SONS-46 | détail | L21 | app/.../synth/TrackBar.kt | Quand je change le son d'une piste, son titre montre le son choisi. | 1 |
| CMA-18 | détail | L22 | app/.../remix/RemixScreen.kt | Après un nouvel import, Découper s'ouvre sans le message de l'envoi d'avant. | 1 |
| CMA-21 | détail | L22 | app/.../remix/RemixScreen.kt, project-model/src/main/resources/i18n/en/*.json | En anglais, le bouton « use … » se lit clairement, sans être collé au nom de la partie. | 1 |
| SONS-59 | détail | L22 | app/.../remix/StemBoardScreen.kt | Sur le panneau de la chanson séparée, chaque action n'a qu'un bouton. | 1 |
| CMA-55 | détail | L23 | app/.../mixer/MixerScreen.kt, app/.../mixer/MasterLoudness.kt | Sous les faders et le volume général, je lis l'unité (dB, LUFS, dBTP). | 2 |
| CMA-57 | détail | L23 | app/.../mixer/MixerScreen.kt | 16 mesures à 120 BPM affichent 32 s. | 1 |
| DIALOG-139 | détail | L23 | app/.../mixer/MasterLoudness.kt, project-model/src/main/resources/i18n/*/ | Quand je lis l'aide « Volume cible », les cibles citées existent dans l'appli. | 1 |
| SEA-59 | détail | L23 | app/.../mixer/MixerScreen.kt; app/.../export/ExportReport.kt | Quand j'exporte seulement la partie en boucle, le texte de la cible ne parle pas de « tout le morceau ». | 1 |
| DIALOG-51 | détail | L24 | app/.../remix/RemixFromHome.kt | Quand je choisis où mettre ma chanson en espagnol, les libellés sont naturels et le choix de tempo n'apparaît que si les tempos diffèrent. | 1 |
| DIALOG-72 | détail | L24 | app/.../remix/SongImportSheet.kt, app/.../guide/ | Quand le panneau Guide affiche une phrase, elle se lit en entier, ni coupée par la barre du bas ni rognée au bord. | 2 |
| DIALOG-75 | détail | L24 | app/.../remix/SongImportSheet.kt | Quand j'importe une chanson, je vois un seul bouton « Couper la chanson ». | 1 |
| DIALOG-49 | détail | L26 | app/.../projects/ProjectsScreen.kt | Quand je regarde la carte d'un projet Trap, sa description parle de ses vraies pistes (pas d'acid absent). | 1 |
| DIALOG-50 | détail | L26 | app/.../projects/ProjectsScreen.kt, app/.../ui/TopBar.kt | Quand je rouvre un projet depuis Mes projets, la barre du haut a la même disposition qu'avant. | 1 |
| DIALOG-91 | détail | L27 | app/.../ui/TempoSheet.kt, app/.../tuto/ | Quand la démo du tempo finit, le tempo revient à 120 pour que je le fasse moi-même. | 1 |
| DIALOG-97 | détail | L27 | app/.../ui/NameField.kt, app/.../ui/ThumbBar.kt | Quand je renomme, le bouton Annuler est écrit en toutes lettres et ne ressemble pas à « Effacer ». | 1 |
| CMA-40 | détail | L30 | project-model/src/main/resources/i18n/tr/tuto_*.json | Le Guide nomme le bouton de la 303 comme il est écrit à l'écran. | 1 |
| SEA-44 | détail | L30 | app/.../tuto/TutoPanel.kt | Quand je finis un chapitre, le message « Bravo » se lit en entier. | 1 |
| SONS-63 | détail | L30 | project-model/src/main/resources/i18n/de/tuto_*.json | En allemand, le tuto se lit naturellement (« Akkordspur », « in enger Lage », pas de « Blatt » ni « Tabelle »). | 2 |
| TUTOA-46 | détail | L31 | A/guide/GuidePanel.kt | Quand TalkBack lit la bulle du guide, il me laisse aussi atteindre le bouton et « Annuler ». | 1 |
| DIALOG-01 | détail | L32 | app/.../ui/AppRoot.kt | Quand j'ouvre la feuille de son de l'Acid, le bouton « Fermer » est bien séparé du texte de description. | 1 |
| DIALOG-79 | détail | L32 | app/.../ui/AppRoot.kt | Quand un bandeau s'affiche dans le choix de sons, il disparaît vite sans se poser sur une autre ligne. | 1 |
| SEA-30 | détail | L32 | app/.../ui/AppRoot.kt; app/.../ui/TopBar.kt | Quand je regarde l'onglet Mon morceau et le titre du projet, les deux se lisent en entier. | 1 |
| SEA-48 | détail | L32 | app/.../ui/AppRoot.kt | Quand l'appli est en arabe, la grille des pas va dans le même sens que celle de l'assistant. | 1 |
| CMA-76 | détail | L33 | app/.../export/ShareSheet.kt | Sur Partager, aucune image n'est collée au coin haut gauche. | 1 |
| DIALOG-67 | détail | L33 | app/.../export/ShareSheet.kt | Quand je choisis Club, l'explication se lit en entier, sans le bouton M4A dessus. | 1 |
| DIALOG-68 | détail | L33 | app/.../export/ShareSheet.kt | Quand je choisis la cible Auto, le volume annoncé correspond à ce que dit le tuto pour ce style. | 1 |
| LP-08 | détail | L33 | app/.../export/ShareSheet.kt | Quand je partage mon morceau, le niveau « −14 » est expliqué en mots simples. | 1 |
| TUTOA-68 | détail | L33 | A/export/ShareSheet.kt | Quand j'ouvre le partage, je lis le nom du morceau en entier. | 1 |
| SEA-36 | détail | L34 | app/.../session/SessionScreen.kt | Quand l'appli est en arabe, le bouton « + nouvelle partie (copie de …) » et « Ajouter : » se lisent en entier. | 1 |
| TUTOB-51 | détail | L34 | A/session/SessionScreen.kt | Quand je touche « longueurs conseillées », le message dit ce qui vient d'être fait. | 1 |
| TUTOB-61 | détail | L34 | A/session/SessionScreen.kt | Quand je regarde la carte des parties, chaque partie a sa couleur. | 1 |
| TUTOB-65 | détail | L34 | A/session/SessionScreen.kt | Quand je regarde le schéma des parties, je lis chaque case et le titre Énergie en entier. | 1 |
| CMA-01 | détail | L35 | app/.../remix/CutScreen.kt | Quand je découpe une chanson, je lis en entier le bouton de mode et « Écouter le bout … ». | 1 |
| CMA-02 | détail | L35 | app/.../remix/CutScreen.kt | Sur Découper, je lis en entier « 0:00 / 0:40 · début », sans que « Effets » le recouvre. | 2 |
| CMA-07 | détail | L35 | app/.../remix/CutScreen.kt | Sur Découper, je lis les chiffres de la règle des temps sans repère blanc collé dessus. | 1 |
| SONS-12 | détail | L35 | app/.../remix/CutScreen.kt | Quand je suis sur la Découpe, la pastille « REC · Noter · ⋯ » ne gêne pas et je comprends à quoi elle sert. | 1 |
| CMA-20 | détail | L36 | project-model/src/main/resources/i18n/en/*.json | En anglais, la phrase sur les pads du Remix se lit naturellement. | 1 |
| CMA-95 | détail | L36 | project-model/src/main/resources/i18n/pl/*.json | L'aide « Odpal » se lit en polonais correct et emploie le mot du bouton. | 1 |
| DIALOG-108 | détail | L36 | project-model/src/main/resources/i18n/pl/ | Quand l'appli est en polonais, les noms de sons sont traduits partout de la même façon (pas de « Clap », « Build-up » laissés). | 1 |
| LP-10 | détail | L36 | project-model/src/main/resources/i18n/ja/padlive.json, app/.../padlive/PadLiveScreen.kt | Quand l'appli est en japonais, la piste « Pads live » et les messages de prise sont traduits et naturels. | 2 |
| LP-19 | détail | L36 | project-model/src/main/resources/i18n/pl/*.json, app/.../record/RecordBar.kt | Quand j'enregistre dans le Live en polonais, la consigne est en mots entiers, sans abréviation. | 1 |
| LP-69 | détail | L36 | project-model/src/main/resources/i18n/pl/*.json | Quand l'appli est en polonais, je lis « 5 zakładek ». | 1 |
| SEA-55 | détail | L36 | project-model/src/main/resources/i18n/ja/*.json | Quand l'appli est en japonais, les termes de l'export et de TalkBack sont justes et cohérents. | 1 |
| SONS-25 | détail | L36 | project-model/src/main/resources/i18n/pl/*.json | En polonais, la phrase du pad est juste et d'un seul tenant (« Dla pada 1 … co 16 kroków »). | 1 |
| SONS-68 | détail | L36 | project-model/src/main/resources/i18n/pl/*.json, app/.../rhythm/RhythmScreen.kt | Quand je lis l'aide des roulements, elle annonce les mêmes choix que l'outil (×2, ×3, ×4). | 1 |
| CMA-34 | détail | L37 | app/.../synth/PianoRoll.kt, project-model/.../NoteNames.kt | La grille et le clavier donnent le même nom à la même note. | 1 |
| SONS-31 | détail | L37 | app/.../synth/PianoRoll.kt | Quand je pose une note sur une note de même hauteur, elles ne se chevauchent pas (fusion, coupure ou avertissement). | 1 |
| SONS-39 | détail | L37 | app/.../synth/PianoRoll.kt | Quand je veux 16 mesures, j'y arrive en quelques touchers (appui long ou choix direct). | 1 |
| SONS-71 | détail | L37 | app/.../synth/PianoRoll.kt | À 200 %, les noms des touches du piano roll ne se chevauchent pas. | 1 |
| CMA-94 | détail | L38 | project-model/src/main/resources/i18n/id/*.json | Le glossaire de l'aide se lit en indonésien naturel. | 1 |
| DIALOG-110 | détail | L38 | project-model/src/main/resources/i18n/*/ | Quand je vois un même réglage à deux endroits, il porte le même nom. | 1 |
| DIALOG-119 | détail | L38 | project-model/src/main/resources/i18n/*/ | Quand l'assistant présente la caisse claire, il donne la définition de la caisse claire. | 1 |
| DIALOG-122 | détail | L38 | project-model/src/main/resources/i18n/hi/ | Quand l'assistant est en hindi, titres et mots (couplet, refrain, mesure, caisse claire) sont en hindi. | 2 |
| DIALOG-130 | détail | L38 | project-model/src/main/resources/i18n/hi/ | Quand l'assistant est en hindi, il explique snare, mesure et groove avec des mots de tous les jours. | 1 |
| LP-49 | détail | L38 | project-model/src/main/resources/i18n/id/padlive.json | Quand l'appli est en indonésien, le message de prise dit « rekamanmu », sans anglais mélangé. | 1 |
| LP-50 | détail | L38 | project-model/src/main/resources/i18n/pt/padlive.json, app/.../padlive/PadLiveA11y.kt | Quand l'appli est en portugais, TalkBack dit « Fechar painel » et les effets ont un seul nom naturel. | 1 |
| LP-56 | détail | L38 | project-model/src/main/resources/i18n/id/padlive.json | Quand l'appli est en indonésien, les mesures s'appellent « birama » partout. | 1 |
| LP-74 | détail | L38 | app/.../settings/Notation.kt | Quand je choisis 도레미, les notes s'écrivent 도, 레, 미 et non Do3. | 1 |
| SONS-41 | détail | L38 | project-model/src/main/resources/i18n/id/*.json | Quand le motif est posé, la phrase dit ce qui a été copié, rien ne finit par « : ». | 1 |
| DIALOG-116 | détail | L39 | project-model/src/main/resources/i18n/ar/ | Quand l'assistant est en arabe, un bouton de son dit un nom puis une courte description, sans mot répété. | 1 |
| DIALOG-124 | détail | L39 | project-model/src/main/resources/i18n/ar/ | Quand l'appli est en arabe, les flèches suivent la lecture de droite à gauche et les virgules sont arabes. | 2 |
| DIALOG-23 | détail | L39 | project-model/src/main/resources/i18n/tr/ | Quand l'appli est en turc, la carte Pro dit « Canlı » comme sa description, pas « Live ». | 1 |
| LP-17 | détail | L39 | project-model/src/main/resources/i18n/tr/*.json, app/.../session/LivePadsCard.kt | Quand les pads se préparent, le texte dit « en préparation » et non « pads prêts » au-dessus de pads vides. | 1 |
| LP-65 | détail | L39 | project-model/src/main/resources/i18n/ko/*.json | Quand l'appli est en coréen, l'apprentissage des boutons porte le même nom partout. | 1 |
| SEA-27 | détail | L39 | project-model/src/main/resources/i18n/nl/*.json | Quand l'appli est en néerlandais, les phrases sont naturelles et « mineur » est dit comme l'écran qui l'explique. | 1 |
| SEA-35 | détail | L39 | project-model/src/main/resources/i18n/it/*.json | Quand l'appli est en italien, les notes s'écrivent à l'italienne (Re♭), pas « Ré♭ ». | 1 |
| SEA-46 | détail | L39 | project-model/src/main/resources/i18n/tr/*.json | Quand l'appli est en turc, les titres sont naturels (« Oraya git », « Burası »), sans « ayar » mal placé. | 1 |
| SONS-23 | détail | L39 | project-model/src/main/resources/i18n/ar/mots_simples.json | En arabe, le bouton de boucle est écrit en arabe (« تكرار »), pas « Loop ». | 1 |
| SONS-26 | détail | L39 | project-model/src/main/resources/i18n/it/*.json | En italien, je lis « sul pad 3 », jamais « su il pad ». | 1 |
| SONS-34 | détail | L39 | project-model/src/main/resources/i18n/zh/*.json | En chinois, le réglage d'unisson dit « 声部 », pas « 复音 ». | 1 |
| SONS-65 | détail | L39 | project-model/src/main/resources/i18n/it/*.json | En italien, le titre du tuto se comprend et tutoie comme ailleurs. | 1 |
| SONS-85 | détail | L39 | project-model/src/main/resources/i18n/nl/*.json | En néerlandais, les étiquettes sont claires et entières (pas « Delen » pour deux choses). | 1 |
| TUTOA-12 | détail | L40 | A/tuto/TutoPanel.kt | Quand TalkBack lit un chapitre fini dans la liste, j'entends son titre puis « fini ». | 2 |
| TUTOA-19 | détail | L40 | A/tuto/TutoPanel.kt;A/tuto/TutoReadability.kt | Quand la police est à 130 ou 200 %, je lis les textes, les onglets et les noms du tuto en entier. | 6 |
| TUTOA-20 | détail | L40 | I/tuto_*.json;A/rhythm/RhythmScreen.kt | Quand l'appli est en arabe, la consigne dit de quel côté est la première case. | 2 |
| TUTOA-38 | détail | L40 | A/tuto/TutoPanel.kt | Quand je regarde la barre du tuto, toutes ses étiquettes ont la même taille. | 1 |
| TUTOA-39 | détail | L40 | A/tuto/TutoPanel.kt | Quand je touche « Lire la suite » sous « Pourquoi ? », je lis la suite du texte. | 1 |
| TUTOA-41 | détail | L40 | I/tuto_*.json | Quand le tuto dit ce que la partie enlève, il cite toutes les pistes enlevées. | 1 |
| TUTOA-49 | détail | L40 | I/tuto_*.json | Quand je lis le tuto en turc ou en néerlandais, les phrases sont naturelles et sans faute. | 2 |
| TUTOA-55 | détail | L40 | A/tuto/TutoController.kt | Quand je touche « Je le fais », l'écran suivant s'affiche tout de suite, lisible par TalkBack. | 2 |
| TUTOA-56 | détail | L40 | A/tuto/TutoController.kt | Quand je règle le Cutoff dans le tuto, l'onglet garde le nom du son de ma piste. | 1 |
| TUTOA-59 | détail | L40 | A/tuto/TutoPanel.kt | Quand la partie dure 4 mesures, le compteur du tuto compte sur 4. | 1 |
| TUTOA-62 | détail | L40 | I/tuto_*.json | Quand l'appli est en allemand, les notes s'écrivent B et H comme en Allemagne. | 2 |
| TUTOA-63 | détail | L40 | I/tuto_*.json | Quand le titre du bouton change après un ajout, la consigne du tuto suit ce titre. | 1 |
| TUTOA-66 | détail | L40 | I/tuto_*.json | Quand le tuto résume mon parcours, il ne parle pas d'un bouton que je n'ai pas utilisé. | 1 |
| TUTOB-36 | détail | L40 | I/tuto*.json | Quand je lis le tuto en japonais, je vois « グルーヴ » et non « Groove ». | 2 |
| TUTOB-39 | détail | L40 | A/tuto/TutoPanel.kt | Quand j'ouvre la feuille de tonalité, je vois le bouton de retour en entier. | 1 |
| TUTOB-40 | détail | L41 | A/tuto/TutoPanel.kt | Quand je touche une note dans la feuille de tonalité, elle est choisie au premier toucher. | 1 |
| TUTOB-41 | détail | L41 | I/tuto*.json | Quand j'ouvre la liste des chapitres, je vois le mot « chapitres ». | 1 |
| TUTOB-43 | détail | L41 | A/tuto/TutoController.kt | Quand l'étape m'envoie sur Rythme, l'appli m'y emmène. | 1 |
| TUTOB-45 | détail | L41 | I/tuto*.json | Quand je finis une étape, le message ne confond pas étape et partie du morceau. | 1 |
| TUTOB-48 | détail | L41 | M/tuto/TutoCourse.kt | Quand l'étape me dit de passer à 2 mesures, je vois la grille d'une mesure avant. | 1 |
| TUTOB-49 | détail | L41 | I/tuto*.json ; A/synth/PianoRoll.kt | Quand le mode Accords est allumé sur la mélodie, la consigne me dit quoi en faire. | 1 |
| TUTOB-50 | détail | L41 | A/tuto/TutoPanel.kt | Quand je vois les deux boutons d'écoute, leur texte a la même taille. | 1 |
| TUTOB-52 | détail | L41 | I/tuto*.json | Quand l'étape me donne un réglage, je vois les mêmes unités que sur le curseur. | 1 |
| TUTOB-58 | détail | L41 | A/tuto/TutoController.kt | Quand je touche pendant une démo, un message me dit que la démo garde la main. | 1 |
| TUTOB-60 | détail | L41 | I/tuto*.json | Quand le tuto donne une longueur de partie, je vois le même nombre que la carte. | 1 |
| TUTOB-64 | détail | L41 | A/tuto/TutoPanel.kt | Quand une phrase est courte et entière, je ne vois pas « Lire la suite ». | 1 |
| CMA-67 | détail | L42 | app/.../ui/TopBar.kt, app/.../projects/ProjectsScreen.kt | Mes projets montre la longueur réelle du morceau (4 mesures), pas « Boucle d'1 mesure ». | 1 |
| CMA-82 | détail | L42 | app/.../ui/TopBar.kt | Je lis en entier le nom du jeu de sons choisi. | 1 |
| DIALOG-96 | détail | L42 | app/.../ui/TopBar.kt | Quand mon projet a un nom de moins de 20 lettres, il se lit en entier dans la barre du haut. | 4 |
| DIALOG-99 | détail | L42 | app/.../ui/TopBar.kt | Quand j'ouvre le menu ⋮ du studio, chaque ligne a une icône. | 1 |
| SEA-69 | détail | L42 | app/.../ui/TopBar.kt; app/.../export/ShareSheet.kt | Quand je compare les écrans, le nombre de mesures du morceau est le même partout. | 1 |
| SEA-71 | détail | L42 | app/.../ui/TopBar.kt | Quand l'appli est en néerlandais sur petit téléphone, l'étiquette « Ongedaan maken » se lit. | 1 |
| TUTOB-35 | détail | L42 | A/ui/TopBar.kt ; A/tuto/TutoController.kt | Quand je modifie une partie, je vois son nom en haut de l'écran. | 2 |
| TUTOB-63 | détail | L42 | A/ui/TopBar.kt | Quand je regarde la barre du haut, je lis le nom de la partie en entier. | 1 |

## Groupes fermés (corrigé, banc, voulu, idée)

| groupe | classement | preuve | clés |
|---|---|---|---|
| CMA-22 | corrigé | CutScreen.kt:715 « Sur les pads » (cut_to_pads) sans condition de mode, écran Découper du Mode simple (CutScreen.kt:210, 420) | 1 |
| CMA-35 | idée | suggestion : aide autre que des étiquettes (son, image) | 1 |
| CMA-59 | idée | suggestion : historique des exports et durée dans le rapport | 1 |
| CMA-79 | corrigé | zh-CN/model.json:55 « Bitcrusher », :92 « Chorus », :736 « Wobble » traduits | 1 |
| DIALOG-102 | idée | suggestion : créer une piste directement avec un son favori | 1 |
| DIALOG-105 | banc | corrections.tsv T3-17 banc : Accueil sans « Reprendre » (le banc fait un premier lancement) | 1 |
| DIALOG-121 | corrigé | corrections.tsv tour-2 n° 12 corrigé 66f4488 : aBeatPlaysOneTouchAfterTheStyle | 1 |
| DIALOG-128 | corrigé | code : app/.../library/WizardScreen.kt:161 (ListenButton contentDescription « Écouter ») | 1 |
| DIALOG-133 | idée | suggestion : aide du Défi en image, son ou voix | 2 |
| DIALOG-135 | corrigé | verdicts.tsv T5-Fa-11 corrigé : Tour5AppProof4Test#theSimpleShareReportSaysTheLevelOnce (88e36490) | 3 |
| DIALOG-142 | corrigé | corrections.tsv T3-14 corrigé 0bb71bf : theSimpleReportHasNoJargon (chiffres identiques = banc T3-14) | 1 |
| DIALOG-27 | voulu | verdicts.tsv T5-Cc-41c voulu (Tour5AppProof4Test#myExportsGivesEachFileItsTime) ; taille 1 KB = banc T5-Cc-41b | 1 |
| DIALOG-28 | corrigé | verdicts.tsv T5-Cd-68 corrigé : Tour5AppProofTest#myExportsListsTheProjectZipJustSent (f3c283e) | 1 |
| DIALOG-44 | banc | verdicts.tsv T4-19/T5-Dc-4/T5-Db-16/T5-Ac-61 banc fermé : Tour5AppProof3Test#theClearButtonEmptiesTheFieldAndKeepsItsCursor ; RECETTE tel-01 ✅ | 3 |
| DIALOG-45 | voulu | corrections.tsv T1-26e (NameFieldTest) et T3-16 (Zone3Round3FieldTest) : renommer remplace l'ancien nom, voulu | 1 |
| DIALOG-48 | idée | suggestion : option « garder le .zip sur le téléphone » | 1 |
| DIALOG-60 | banc | verdicts.tsv T5-Fb-73 banc fermé : Tour5AppProof3Test#aPartPickedWhileTheSongPlaysTakesOverOnTheNextBar | 1 |
| DIALOG-64 | banc | verdicts.tsv T5-Cc-41b banc fermé : Tour5AppProof3Test#myExportsSaysTheFilesOwnSize (faux encodeur du banc) | 1 |
| DIALOG-86 | idée | suggestion : garder sa propre chaîne d'effets en favori | 1 |
| LP-13 | voulu | verdicts.tsv T5-TEL10 voulu (prise gardée après Pad Live, tel-10 ✅ téléphone) | 1 |
| LP-18 | corrigé | verdicts.tsv T4-01 corrigé c423455d (Tour5AppProof3Test#liveStopAllStopsTheSong) | 2 |
| LP-20 | voulu | verdicts.tsv T5-Bb-58 voulu (Tour5AppProof2Test, annulation juste) | 1 |
| LP-21 | corrigé | verdicts.tsv T5-Ed-11 corrigé e6531060 (« ■ Tout » arrête aussi la musique du projet) | 2 |
| LP-31 | corrigé | verdicts.tsv T5-Ca-14 corrigé 3d30f11d (Tour5AppProof4Test#theChallengesDotsNameTheirPad) | 2 |
| LP-37 | banc | corrections.tsv tour-3 T3-02 banc 60c7a2f (Tour3AppProofTest#padLiveRowsAndStopAllGoToTheEngine, ▶ de ligne sans effet) | 1 |
| LP-44 | banc | verdicts.tsv T5-Ad-13 verdict banc (feuille invisible, Tour11PadLiveVerdictsTest#theTakesSheetIsDrawnWithItsButtons) | 1 |
| SEA-21 | corrigé | code: SessionScreen.kt:933 et :954 contentDescription tr("Plus d'actions") sur part_menu_* | 1 |
| SEA-45 | corrigé | corrections.tsv tour-9 F037 (tenté) 47ca6a1d Tour9TutoUndoMakesItToDoAgainTest#undoingThePartMakesTheStepToDoAgain | 1 |
| SONS-02 | corrigé | project-model/.../NoteNames.kt:22-29 (allemand : B→H, B♭→B, promesse t5-Bc-3) | 1 |
| SONS-20 | banc | tour-1-banc.md:28 (limite du banc : les pads touchés par le testeur ne s'entendent pas) | 3 |
| TUTOA-01 | corrigé | M/tuto/TutoChecks.kt:824 (SOFT_HITS_CHECKED, coups doux vérifiés ; DECISIONS 2026-12-01 lot 5 tuto) | 9 |
| TUTOA-02 | corrigé | corrections.tsv F033 dfcb7741 Tour9TutoDoItLeavesTheGestureTest | 2 |
| TUTOA-03 | corrigé | corrections.tsv F039 a77d9d13 T9L17KickPadHeardTest | 1 |
| TUTOA-04 | corrigé | corrections.tsv F088 403f41171 Tour9L5bTutoWordsTest.f088 | 1 |
| TUTOA-05 | corrigé | corrections.tsv F090 cfa4e6a3e | 1 |
| TUTOA-06 | corrigé | corrections.tsv F067 87f0c1c5 | 1 |
| TUTOA-07 | corrigé | corrections.tsv F060 e458bc72 Tour9TutoL5aPadsTest ; F063 669405e8 (t9-31) | 3 |
| TUTOA-08 | corrigé | corrections.tsv F080 644b936e detroitGapSpeaksOfNoBarTheGridCannotPick | 1 |
| TUTOA-10 | corrigé | corrections.tsv F059 644b936e (t9-07, t9-15 pointillés) | 2 |
| TUTOB-01 | corrigé | TutoController.kt:384 (heardSome = u.playing…) ; Tour9TutoListenHeardNotSkippedTest | 6 |
| TUTOB-02 | corrigé | corrections tour-9 D09 1dc12b717 ; T9D09CopyOneTouchTest | 7 |
| TUTOB-03 | corrigé | corrections tour-9 F032 76d693c0 ; T9L17WholeStepTest#aCymbalOnTheDropAndTheDrop2WantsBoth | 1 |
| TUTOB-04 | corrigé | corrections tour-9 F034 e50d28b0 ; T9L17DemoShowsTheGestureTest#aFillAskingForARollShowsARoll | 1 |
| TUTOB-05 | corrigé | corrections tour-9 F034 t9-08 80563220f ; T9F034DemoShowsThePartMadeTest | 1 |
| TUTOB-06 | corrigé | corrections tour-9 F058 7f63beaa ; Tour9TutoL5aQuotesTest | 2 |
| TUTOB-07 | corrigé | corrections tour-9 F074 3a56d6e1 ; Tour9TutoL5aPartNamesTest | 1 |
| TUTOB-08 | corrigé | corrections tour-9 F065 1b0b1476 ; Tour9PlainWordsL5aTest#theAcidWordsAreExplained | 1 |
| TUTOB-09 | corrigé | Tour9L13TutoOneWayOnTest#neverTwoWaysOnAndEachButtonSaysWhatItDoes (F005) | 2 |
| TUTOB-10 | corrigé | Tour9L13TutoNoDemoBySurpriseTest (F010, t9-24 gestes 82-90) | 1 |
| TUTOB-11 | corrigé | Tour9L13TutoWhyTest (F009, t9-01, t9-22) | 2 |
| TUTOB-12 | corrigé | Tour9L13TutoMineAfterPartTest (F008, t9-06) | 1 |
| TUTOB-13 | corrigé | Tour9L13TutoFoldKeptTest (F001, t9-04) ; Tour9L13TutoNeverFullScreenTest | 2 |
| TUTOB-14 | corrigé | corrections tour-9 D14 ; T9ReadMoreTest (t9-05) ; Tour9L13TutoReadAllTest | 2 |
| TUTOB-15 | corrigé | Tour9TutoMapInSightTest ; T9S3MapWholeTest ; T9S3MapComesBackTest | 2 |
| TUTOB-16 | corrigé | Tour9TutoKeySheetStillTest (T25) | 1 |
| TUTOB-17 | corrigé | Tour6TutoPanelAlreadyTest (N20, la cymbale jamais touchée) | 2 |
| TUTOB-18 | corrigé | Tour7TutoKitInSightTest ; Tour7TutoReadAllKitTest | 2 |
| TUTOB-19 | corrigé | T14N11GoToTheNamedPadTest | 1 |
| TUTOB-20 | corrigé | corrections tour-9 F092 | 1 |
| TUTOB-21 | corrigé | corrections tour-9 F091 | 1 |
