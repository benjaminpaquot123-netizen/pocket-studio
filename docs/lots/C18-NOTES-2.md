# C18-NOTES-2 : le clavier MIDI et les pistes gelées

Rôle : CORRECTEUR. Branche `eq/c18-notes-2`, partie de l'intégration `ccr-80af1a1b-mn0wec` ; fusionner `eq/cherche-notes` (tests rouges et rapport) avant de commencer.
Après : REP-RVM, REP-APPROOT, REP-T17-PRISES, et tout autre lot ouvert qui tient `AppRoot.kt` ou `RhythmViewModel.kt` (le chef vérifie dans `EN-COURS.md`). Aucun fichier commun avec C18-NOTES-1.
Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Détail de chaque défaut : `docs/audits/ultra/cherche-18/notes.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`. Lignes prises au code figé `3d7ac8d15`.

## Défauts, dans l'ordre (tests rouges déjà écrits ; vert d'emblée = « déjà fait »)
1. **C18-notes-12** (gêne) Je touche « Apprendre mes pads », puis je quitte la page sans « Terminé » : mon clavier joue. Où : A/ui/AppRoot.kt:1449-1454 et 4428 ; A/midi/MidiViewModel.kt:313, 450. Test : `Cherche18NotesControllerTest#leavingThePageGivesTheKeysBack`.
2. **C18-notes-13** (gêne) Clavier débranché pédale enfoncée : les notes jouées ensuite s'arrêtent quand je lâche la touche. Où : A/midi/MidiViewModel.kt:260-291. Test : `Cherche18NotesMidiTest#unpluggingWithThePedalDownLetsThePedalUp`.
3. **C18-notes-14** (gêne) « Vider dans la partie A » sur une piste gelée : ses notes restent et l'appli dit de la dégeler, comme la page Notes. Où : A/rhythm/RhythmViewModel.kt:8283 (la garde de 8221-8227 manque). Test : `Cherche18NotesFrozenTest#theTracksMenuKeepsAFrozenTracksNotes`.
4. **C18-notes-15** (gêne) ● sur une piste gelée : ses notes ne changent pas et l'appli dit pourquoi. Où : A/rhythm/RhythmViewModel.kt:9606, 9657-9690, 9841 (aucune garde de gel). Test : `Cherche18NotesTakeTest#aTakeLeavesAFrozenTracksNotes`. Remède conseillé : refuser la prise au départ, avec le message qui existe déjà (8225) ; pas de dégel tout seul.
5. **C18-notes-16** (gêne) J'associe la molette de modulation (ou la pédale) à un réglage : elle le bouge. Où : A/rhythm/RhythmViewModel.kt:2975-2980 rend la main avant de lire l'association. Test : `Cherche18NotesMidiTest#theModWheelLinkedToASettingMovesIt`.
6. **C18-notes-17** (détail) Clavier débranché molette poussée : les notes suivantes sont justes. Où : comme C18-notes-13 (la modulation aussi). Test : `Cherche18NotesMidiTest#unpluggingWithTheWheelPushedPutsTheKeysInTune`.
7. **C18-notes-18** (détail) Touche tenue pendant que je lance « Apprendre mes pads » : je la lâche, sa note s'arrête. Où : A/midi/MidiViewModel.kt:502. Test : `Cherche18NotesMidiTest#aKeyLetGoWhileLearningPadsEndsItsNote`.
8. **C18-notes-19** (détail) Potards automatiques éteints : « Apprendre » entend mon fader, ou n'est pas proposé. Où : A/midi/AutoKnobsVm.kt:153 avant 161 ; A/midi/ControllerUi.kt:139-170. « Éteint : les potards ne font rien » reste voulu (AutoKnobsTest:150). Test : `Cherche18NotesControllerTest#aFaderIsLearntWithTheAutomaticKnobsOff`.
9. **C18-notes-20** (détail) Fader déjà associé à un réglage : « Apprendre » l'entend, ou dit qu'il est pris. Où : A/ui/AppRoot.kt:1467-1470 ; A/rhythm/RhythmViewModel.kt:2990. La priorité de l'association reste voulue (DECISIONS). Test : `Cherche18NotesControllerTest#aFaderAlreadyLinkedToASettingIsHeardByTheCard`.
10. **C18-notes-21** (détail) ● sur une piste gelée d'une mesure : l'appli ne dit pas « Tu as 4 mesures ». Où : A/rhythm/RhythmViewModel.kt:9454-9457. Va avec C18-notes-15. Test : `Cherche18NotesTakeTest#aFrozenTracksLoopIsNotSaidToHaveGrown`.

## Fichiers permis
A/midi/{MidiViewModel,AutoKnobsVm,ControllerUi}.kt ; A/ui/AppRoot.kt ; A/rhythm/RhythmViewModel.kt ; T/midi/{Cherche18NotesControllerTest,Cherche18NotesMidiTest}.kt ; T/synth/{Cherche18NotesFrozenTest,Cherche18NotesTakeTest}.kt.
Neufs : tests `C18Notes2*Test.kt` ; `docs/decisions/c18-notes-2.md` ; `docs/audits/ultra/c18-notes-2-rapport.md` et `c18-notes-2-relecture.md`. Réutiliser les textes existants ; si un texte neuf est indispensable, zone `i18n/*/c18_notes_2.json` (14 langues), que le chef déclare dans `I18n.kt` avant l'ouverture.
## Interdits
Tout autre fichier, d'abord ceux de C18-NOTES-1 (`PianoRoll.kt`, `SynthScreen.kt`, `ScaleKeys.kt`, `AcidScreen.kt`, `NoteEdits.kt`), le moteur, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio, aucun test sauté, aucun test neuf qui hérite de `HumanTester`.

## Travail et tests de fin
Les rouges existent : une correction = un commit « vert: <sujet> ». Les soupçons du rapport ne sont pas à corriger.
Fin : `scripts/bench/gradle-file.sh :app:testDebugUnitTest` avec `--tests` pour `Cherche18NotesController*`, `Cherche18NotesMidi*`, `Cherche18NotesFrozen*`, `Cherche18NotesTake*`, `C18Notes2*`, AutoKnobsTest, ControllerTest, AcidAssist1MidiTest, ClearTrackTest, T12ClearTrackUndoTest, TakeLoopTest, TakeLoopLineTest, F18MelodyTakeTest ; puis `scripts/bench/garde-transverse.sh`, rapport, relecture neuve, pré-vol PRÊT.
Demander au chef, travailler en silence, regrouper ses lectures : comme dans `docs/lots/REP-SYNTHE.md`. Un seul message : « fini <sha> » ou « bloqué : … ».
