# C18-NOTES-1 : le clavier de Sons, la grille des notes et la ligne acide

Rôle : CORRECTEUR. Branche `eq/c18-notes-1`, partie de l'intégration `ccr-80af1a1b-mn0wec` ; fusionner `eq/cherche-notes` (tests rouges et rapport) avant de commencer.
Après : REP-SYNTHE (`PianoRoll.kt`, `SynthScreen.kt`, `ScaleKeys.kt`, `AcidScreen.kt`) et REP-RVM (`PianoRoll.kt`, `Notes.kt`), et tout autre lot ouvert qui tient ces fichiers (le chef vérifie dans `EN-COURS.md`). Aucun fichier commun avec C18-NOTES-2.
Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Détail de chaque défaut : `docs/audits/ultra/cherche-18/notes.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, PM/ = `project-model/src/main/kotlin/com/pocketstudio/model/`. Lignes prises au code figé `3d7ac8d15`.

## Défauts, dans l'ordre (tests rouges déjà écrits ; vert d'emblée = « déjà fait »)
1. **C18-notes-01** (gêne) Dès que j'allume « Accords », la touche suivante joue un accord ; éteint, une note. Où : A/synth/SynthScreen.kt:1069-1074, 238 ; A/synth/ScaleKeys.kt:158 environ. Modèle : `rememberUpdatedState`, PianoRoll.kt:1666. Test : `Cherche18NotesKeysTest#chordsTurnedOnAreHeardOnTheKeys`.
2. **C18-notes-02** (gêne) Une note glissée tout droit vers le haut garde son moment exact. Où : A/synth/PianoRoll.kt:1428. Test : `Cherche18NotesRollTest#aNoteDraggedUpKeepsItsTime`.
3. **C18-notes-03** (gêne) Une note hors gamme glissée tout droit de côté garde sa hauteur. Où : A/synth/PianoRoll.kt:1431. Test : `Cherche18NotesRollTest#aNoteDraggedSidewaysKeepsItsPitch`.
4. **C18-notes-04** (gêne) Après Zoom « + » ou « − », la mesure regardée est toujours à l'écran. Où : A/synth/PianoRoll.kt:461-468, 497, 501 ; repère du pincement : 1121. Test : `Cherche18NotesRollTest#zoomKeepsTheBarInSight`.
5. **C18-notes-05** (gêne) Monter puis redescendre une note d'un accord d'un demi-ton rend l'accord entier. Où : PM/NoteEdits.kt:27 environ. Un groupe glissé « walks over the notes on its way » (PianoRoll.kt:183-186) : le garder. Test : `Cherche18NotesRollTest#upThenDownASemitoneKeepsTheChord`.
6. **C18-notes-06** (détail) « Dupliquer » du menu d'une note dit aussi qu'il n'y a plus de place. Où : A/synth/PianoRoll.kt:1575 environ ; modèle : 707. Test : `Cherche18NotesRollTest#theMenusDuplicateSaysThereIsNoRoom`.
7. **C18-notes-07** (détail) « Plus de place » s'en va dès que la boucle est plus longue. Où : A/synth/PianoRoll.kt:688. Test : `Cherche18NotesRollTest#plusDePlaceGoesOnceTheLoopIsLonger`.
8. **C18-notes-08** (détail) En changeant de piste, rien n'est choisi. Où : A/synth/PianoRoll.kt:428, 439 ; A/synth/SynthScreen.kt:338. Le test ne donne que d'autres notes à la grille : si le remède passe par l'identité de la piste (`key`), l'adapter en gardant sa phrase et le dire au rapport. Test : `Cherche18NotesRollTest#theSelectionStaysWithItsTrack`.
9. **C18-notes-09** (détail) Au plus bas, « Octave plus bas » est gris ; au plus haut, « Octave plus haut » aussi (test à ajouter). Où : A/acid/AcidScreen.kt:405, 409. Test : `Cherche18NotesAcidTest#octaveDownIsGreyAtTheLowest`.
10. **C18-notes-10** (détail) Enlever l'accent ou le slide d'un pas muet le laisse muet (slide : test à ajouter). Où : A/acid/AcidScreen.kt:400, 401. Test : `Cherche18NotesAcidTest#takingTheAccentOffASilentStepKeepsItSilent`.
11. **C18-notes-11** (détail) Au bout, le bouton de la note de base est gris, en bas comme en haut (haut : test à ajouter). Où : A/acid/AcidScreen.kt:415, 417 ; bornes : PM/Acid.kt:77. Test : `Cherche18NotesAcidTest#theBaseNoteIsGreyAtItsLowest`.

## Fichiers permis
A/synth/{PianoRoll,SynthScreen,ScaleKeys}.kt ; A/acid/AcidScreen.kt ; PM/NoteEdits.kt ; T/synth/{Cherche18NotesRollTest,Cherche18NotesKeysTest}.kt ; T/acid/Cherche18NotesAcidTest.kt.
Neufs : tests `C18Notes1*Test.kt` ; `docs/decisions/c18-notes-1.md` ; `docs/audits/ultra/c18-notes-1-rapport.md` et `c18-notes-1-relecture.md`. Aucun texte neuf attendu.
## Interdits
Tout autre fichier, d'abord ceux de C18-NOTES-2 (`MidiViewModel.kt`, `AutoKnobsVm.kt`, `ControllerUi.kt`, `AppRoot.kt`, `RhythmViewModel.kt`), `Notes.kt`, `Harmony.kt`, `Acid.kt`, le moteur, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio, aucun test sauté, aucun test neuf qui hérite de `HumanTester`.

## Travail et tests de fin
Les rouges existent : une correction = un commit « vert: <sujet> ». Les soupçons du rapport ne sont pas à corriger.
Fin : `scripts/bench/gradle-file.sh :app:testDebugUnitTest` avec `--tests` pour `Cherche18NotesRoll*`, `Cherche18NotesKeys*`, `Cherche18NotesAcid*`, `C18Notes1*`, F17RollGesturesTest, F17ScaleKeyTest, F47PasteTest, F47DottedEdgeTest, F47RollScrollTest, L25SynthRollTest, PianoRollZoomTest, PianoRollRound2Test, RepRvmRollTest, RollKeyTest, SessionSynthRollTapsTest, Synth6RollTest, T12ChordModeAcrossTracksTest, V36SimpleRollTest, V36AcidRootTest, T9L17AcidTapTest, Tour11SAcidHeaderTest ; `:project-model:test` pour NoteEditsTest, NoteClipboardTest, Review3539ModelTest, RecordTakesTest ; puis `scripts/bench/garde-transverse.sh`, rapport, relecture neuve, pré-vol PRÊT.
Demander au chef, travailler en silence, regrouper ses lectures : comme dans `docs/lots/REP-SYNTHE.md`. Un seul message : « fini <sha> » ou « bloqué : … ».
