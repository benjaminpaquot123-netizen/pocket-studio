# Ordre des fiches P (2026-12-29)

32 fiches, 447 défauts. Compteur et liste complète : `INDEX.md`.

## 1. Libres tout de suite, toutes ensemble
**P-01, P-02, P-03, P-04, P-05, P-06, P-07, P-08, P-09, P-10**. Aucun fichier de code en commun entre elles, ni avec les lots ouverts (C18T-54, REP-RESTES-PLANCHE, REP-RESTES-PISTES, T18-07), ni avec les fiches T18-08, 09, 11 à 18, ni avec C18T-57.

Les plus utiles d’abord : P-03 et P-01 (restes de T18-06 et de T18-10), puis P-02, P-08, P-09, P-04, P-07, P-05, P-10, P-06.

- P-01 : y fusionner `eq/t18-10`. P-04 : `eq/t18-02` et `eq/t18-06`. Les autres : `eq/t18-06`.
- Hypothèse à tenir : au tri, REP-RESTES-PISTES n’avait pas de branche. Ses fichiers sont déduits de ses points (`AutomateSheet.kt`, `RvmMixer*.kt`, `GuidePanel.kt`, `TrackSheet.kt`). S’il doit toucher `Console.kt`, `EffectsBox.kt`, `QuickFx.kt`, `AutomationCard.kt` ou `SimpleMix.kt`, P-02 attend ; `MixerScreen.kt`, `MasterLoudness.kt`, `RvmExport*.kt` ou `RvmProjectName.kt`, P-03 attend ; `RvmStemToNotes.kt`, P-05 attend.

## 2. Celles qui attendent
Une fiche s’ouvre quand chaque lot des deux colonnes a dit « fini <sha> » ; elle part de leurs têtes. « Tour » : le rang le plus tôt possible ; deux fiches d’un même tour n’ont aucun fichier commun.

| Fiche | Écran | Défauts | Tour | Attend ces lots | Attend ces fiches |
|---|---|---|---|---|---|
| P-11 | Acide (303) | 11 | 1 | C18T-54, T18-12 | aucune |
| P-16 | Aide, barres du haut et du bas | 15 | 1 | C18T-54, T18-11, T18-14, T18-15, T18-18 | aucune |
| P-22 | Remix : la découpe | 14 | 1 | REP-RESTES-PLANCHE, T18-11, T18-15 | aucune |
| P-13 | Synthé et clavier | 13 | 2 | T18-16, T18-18 | P-01, P-06 |
| P-17 | Frise et accords du morceau | 10 | 2 | C18T-54, T18-09 | P-10 |
| P-19 | Écran Live | 19 | 2 | C18T-54, T18-07, T18-12, T18-13, C18T-57 | P-05 |
| P-21 | Guide et fiche de piste | 16 | 2 | REP-RESTES-PISTES, T18-16 | P-07 |
| P-24 | Voix et pistes audio | 15 | 2 | C18T-54, T18-18 | P-06, P-16 |
| P-30 | Mesures, parties et prises | 11 | 2 | C18T-54, T18-08 | P-05, P-08 |
| P-31 | Bibliothèque | 10 | 2 | T18-17 | P-04 |
| P-32 | Remix : poser un bout | 12 | 2 | aucun | P-22 |
| P-12 | Rythme | 12 | 3 | C18T-54, REP-RESTES-PISTES, T18-11, T18-12, T18-14 | P-09, P-10, P-30 |
| P-14 | Barre des pistes | 16 | 3 | C18T-54, REP-RESTES-PISTES, T18-07, T18-12, C18T-57, T18-14, T18-15, REP-RESTES-PLANCHE | P-13, P-19, P-05, P-30, P-32 |
| P-18 | Morceau et fiche de partie | 14 | 3 | C18T-54, T18-07, T18-08 | P-30 |
| P-20 | Pad Live, pads plein écran, projecteur | 18 | 3 | T18-13, T18-14, C18T-57 | P-02, P-19 |
| P-23 | Remix : écran et atelier | 19 | 3 | C18T-54, REP-RESTES-PISTES, C18T-57, T18-15 | P-10, P-19, P-32 |
| P-15 | Choisir un son, bibliothèque | 13 | 4 | C18T-54, C18T-57, T18-17 | P-04, P-14 |
| P-25 | Annuler, écouter, enregistrer les gestes | 16 | 4 | C18T-54, REP-RESTES-PISTES, T18-07, T18-12, C18T-57 | P-02, P-03, P-05, P-08, P-14, P-19 |
| P-26 | Accueil et cadre de l’appli (AppRoot) | 20 | 5 | toute la file T18, C18T-54, C18T-57 | P-04, P-15, P-18, P-13, P-12 |
| P-27 | Tuto : le panneau | 14 | 6 | T18-14 | P-26 |
| P-28 | Tuto : la conduite | 13 | 7 | T18-16 | P-27 |
| P-29 | Tuto : les cours | 11 | 8 | aucun | P-28, P-03, P-04, P-26 |

## 3. Les grands fichiers : une seule fiche ouverte à la fois
- `AppRoot.kt` : P-15 → P-26 → P-29 (après C18T-54, C18T-57 et la file T18). Toute autre fiche n’y touche pas : une ligne voulue s’écrit dans son rapport.
- `SessionScreen.kt` : P-18 → P-26.
- `RhythmScreen.kt` : P-12 → P-26 → P-27.
- `AcidScreen.kt` : P-11.
- Le tuto est une seule zone : P-27 → P-28 → P-29, et aucun autre lot du tuto (T18-14, T18-16) ouvert en même temps.

## 4. Fichiers communs à deux fiches (toujours l’une après l’autre)
Vérifié par script : chaque paire ci-dessous est ordonnée par les colonnes « Attend », directement ou de proche en proche.

| Fiches | Fichiers |
|---|---|
| P-01 → P-13 | `A/synth/PianoRoll.kt` |
| P-02 → P-20 | `A/mixer/SimpleMix.kt` |
| P-02 → P-25 | `A/mixer/Console.kt` |
| P-03 → P-25 | `A/export/ExportOptions.kt`, `A/export/ShareSheet.kt`, `A/mixer/MixerScreen.kt` |
| P-03 → P-29 | `A/mixer/MasterLoudness.kt` |
| P-04 → P-15 | `A/library/WizardScreen.kt` |
| P-04 → P-26 | `A/library/WizardScreen.kt` |
| P-04 → P-29 | `PM/StyleRecipes.kt`, `scripts/packs/recipes/techno_hard.json` |
| P-05 → P-14 | `A/rhythm/RvmStemToNotes.kt` |
| P-05 → P-19 | `PM/DefaultNames.kt` |
| P-05 → P-23 | `PM/DefaultNames.kt` |
| P-05 → P-25 | `A/rhythm/RvmStemToNotes.kt` |
| P-05 → P-30 | `A/rhythm/RvmStemToNotes.kt` |
| P-06 → P-13 | `A/synth/FloatingKeyboard.kt` |
| P-06 → P-24 | `A/record/RecordBar.kt` |
| P-08 → P-25 | `A/rhythm/RvmNoteTakes.kt`, `A/rhythm/RvmWriteNoteOff.kt` |
| P-08 → P-30 | `A/rhythm/RvmStemToLive.kt` |
| P-09 → P-12 | `A/rhythm/RvmChooseKit.kt`, `A/rhythm/RvmLoadPackKit.kt` |
| P-10 → P-12 | `A/rhythm/RvmDrumPattern.kt` |
| P-10 → P-17 | `PM/ChordTrack.kt` |
| P-10 → P-23 | `A/remix/RemixFromHome.kt`, `A/rhythm/RvmUseSong.kt` |
| P-22 → P-14 | `A/remix/StemBoardRouter.kt` |
| P-16 → P-24 | `A/record/RecordChoice.kt` |
| P-22 → P-23 | `A/remix/WorkshopDock.kt` |
| P-22 → P-32 | `A/remix/CutScreen.kt`, `A/remix/PadPick.kt`, `A/remix/StemBoardRouter.kt`, `A/remix/WorkshopDock.kt` |
| P-30 → P-12 | `PM/Project.kt` |
| P-13 → P-14 | `A/synth/SynthScreen.kt` |
| P-13 → P-15 | `A/synth/SynthScreen.kt` |
| P-19 → P-14 | `A/rhythm/RhythmViewModel.kt` |
| P-30 → P-14 | `A/rhythm/RvmStemToNotes.kt` |
| P-32 → P-14 | `A/remix/StemBoardRouter.kt` |
| P-30 → P-18 | `A/rhythm/RvmSongParts.kt`, `PM/PartIntents.kt` |
| P-19 → P-20 | `A/session/LivePadsCard.kt` |
| P-19 → P-23 | `PM/DefaultNames.kt` |
| P-19 → P-25 | `A/rhythm/RhythmViewModel.kt` |
| P-32 → P-23 | `A/remix/WorkshopDock.kt` |
| P-30 → P-25 | `A/rhythm/RvmStemToNotes.kt` |
| P-30 → P-26 | `A/rhythm/RvmSongParts.kt` |
| P-12 → P-26 | `A/rhythm/RhythmScreen.kt` |
| P-12 → P-27 | `A/rhythm/RhythmScreen.kt` |
| P-14 → P-15 | `A/synth/SynthScreen.kt` |
| P-14 → P-25 | `A/rhythm/RhythmViewModel.kt`, `A/rhythm/RvmStemToNotes.kt` |
| P-14 → P-28 | `PM/tuto/TutoChecks.kt` |
| P-14 → P-29 | `PM/tuto/TutoChecks.kt` |
| P-18 → P-26 | `A/rhythm/RvmSongParts.kt`, `A/session/SessionScreen.kt` |
| P-15 → P-26 | `A/library/WizardScreen.kt`, `A/ui/AppRoot.kt` |
| P-15 → P-29 | `A/ui/AppRoot.kt` |
| P-26 → P-27 | `A/rhythm/RhythmScreen.kt` |
| P-26 → P-29 | `A/ui/AppRoot.kt` |
| P-27 → P-28 | `A/tuto/TutoController.kt`, `A/tuto/TutoPanel.kt` |
| P-27 → P-29 | `A/tuto/TutoController.kt`, `A/tuto/TutoPanel.kt` |
| P-28 → P-29 | `A/tuto/TutoController.kt`, `A/tuto/TutoPanel.kt`, `PM/tuto/TutoChecks.kt` |

## 5. À savoir
- Textes : chaque fiche a son fichier neuf `p_NN.json` par langue. Retirer une ancienne clé touche une zone partagée : si deux fiches ouvertes retirent dans la même zone, la deuxième fusionne la tête de la première avant son « fini ».
- Si une fiche a besoin d’un fichier hors de sa liste : « non pris », avec la ligne voulue dans son rapport ; le chef la range dans la fiche qui a ce fichier.
- AIL-23 (P-15) et C18-rythme-374 (P-24) demandent un choix de comportement ; la recommandée est écrite dans leur fiche ou se décide au rouge, avec une ligne dans `docs/decisions/`.
