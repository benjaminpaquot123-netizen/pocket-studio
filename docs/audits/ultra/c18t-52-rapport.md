# Rapport du lot C18T-52 (correcteur, Remix)

Branche `eq/c18t-52`, partie de `9edabfe11`. État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).
Rouge : e7d97be84 (33 tests neufs, 18 rouges, tous attendus). Vert : 08f349f98. Après une première relecture neuve (0 bloquant, 0 grave, 4 moyens) : rouge 5ff9bc8ab (5 tests neufs, 5 rouges), puis vert dans le commit suivant. Choix : `docs/decisions/c18t-52.md`.

| Défaut | État | Phrase d'acceptation | Preuve (rouge avant, vert après) |
|---|---|---|---|
| C18-remix-158 | tenté | Quand je pose un autre son sur la piste d'un instrument gelé, l'instrument rejoue ses notes. | C18t52FrozenTrackTest#aSoundFileOverTheFrozenSoundGivesTheNotesBack |
| C18-remix-119 | tenté | Un bout envoyé dans le morceau se pose à la mesure que l'appli m'annonce, même tard dans la chanson. | C18t52FarBarTest#aPieceOfBarEightyIsPutOnTheBarSaid |
| C18-remix-136 | tenté | En 3/4, la basse de ma chanson rejouée sur l'Acid 303 reste calée sur les mesures jusqu'au bout de la brique. | C18t52BassThreeBeatsTest#inThreeBeatsTheBassOfALongBrickLoopsOnTheBar |
| C18-remix-126 | tenté | Quand je demande la voix ou la basse en notes, j'ai toujours une piste ou une phrase qui dit pourquoi non. | C18t52NotesAfterEndTest#theVoiceInNotesAnswersFromABrickAfterTheSong |
| C18-remix-127 | tenté | Quand je demande la basse ou la voix en notes, elles arrivent dans la brique où je les ai demandées, même si une autre s'affiche entre-temps. | C18t52NotesBrickTest#theVoiceInNotesStaysInTheBrickItWasAskedFrom |
| C18-remix-77 | tenté | La voix mise en notes tombe sur les mêmes temps que dans la chanson. | C18t52NotesOnTheBarTest#theVoiceInNotesKeepsTheSongsBars |
| C18-remix-94 | tenté | Une boucle de la chanson envoyée dans le Live suit le tempo de mon projet, d'où que je l'envoie. | C18t52LoopToLiveTest#aLoopOfTheSongFollowsTheProjectsTempo |
| C18-remix-61 | tenté | Quand je mets un pad à jour, seul son son change : il garde mes réglages. | C18t52PadUpdateTest#updatingALivePadKeepsWhatWasSetOnIt |
| C18-remix-174 | tenté | Si le morceau choisi joue déjà cette chanson, la liste me le dit, et le choisir ne touche ni à mes cases, ni à mes volumes, ni à mes coupes. | C18t52SameSongTest#aProjectThatPlaysThisVerySongIsNotSaidToLoseIt |
| C18-remix-58 | tenté | Quand je change de chanson, mes cases Remix restent, ou l'appli me dit qu'elles partent. | C18t52OtherSongTest#anotherSongKeepsTheRemixCellsOrSaysTheyGo |
| C18-remix-85 | tenté | La carte ne règle que le bout qu'elle nomme ; quand son pad a changé de son, elle s'en va. | C18t52CutCardTest#theCardNeverChangesAnotherSoundThanTheOneItNames |
| C18-remix-147 | tenté | Je touche « → Pad » pendant le chargement : le bout arrive quand la chanson est prête, ou l'appli me dit d'attendre. | C18t52CutWhileReadingTest#aCutAskedWhileTheSongIsReadIsAnswered |
| point 3 (piste gelée) | tenté | Après l'import, l'instrument et le son importé s'entendent, et « Dégeler » n'enlève jamais un son importé. | C18t52FrozenTrackTest#unfreezingNeverTakesAwayAnImportedSound, #aGeneratedSoundOnTheEmptiedTrackDoesNotSilenceTheSynth, #theSynthHeardAloneIsStillHeardOnceItsFrozenSoundIsGone, #theSynthHeardAloneAndTheImportedSoundAreBothHeard |
| C18-live-16 | tenté en partie | Je vide une case : les autres briques gardent la leur. | C18t52SoundInBricksTest#aSoundKeptOutOfOneOfThreeBricksPlaysInTheOthers : le modèle sait le faire, le vidage d'une case ne s'en sert pas encore |

C18-remix-174, second volet (choisir ne touche à rien) : C18t52OtherSongTest#theSameSongPutAgainKeepsItsCellsAndItsVolumes. C18-remix-126, la basse : C18t52NotesAfterEndTest#theBassInNotesAnswersFromABrickAfterTheSong.
C18-remix-127, brique déplacée ou remplacée pendant l'analyse : C18t52NotesBrickTest#theVoiceInNotesFollowsTheBrickMovedMeanwhile, #theVoiceInNotesNeverLandsInTheBrickThatTookItsPlace ; pendant la lecture de la chanson (seconde relecture neuve, rouge cbc601612 puis vert) : #theVoiceInNotesFollowsTheBrickMovedWhileTheSongIsRead. C18-remix-119, après la mesure 256 : C18t52FarBarTest#aPieceOfBarThreeHundredStartsOnTheLastBarSaid.

## Déjà fait

- `C18tN6LiveRemixTest#theCellPutOnTheFirstPartMadeItsOwnIsTheOnePlayed` : vert au départ comme à la fin (4 tests, 0 rouge).

## En partie : lignes voulues hors de la liste (C18-live-16)

Le champ `notIn` et `belongsTo` sont dans `AudioTracks.kt`. Restent, non testées :
- `LiveCells.kt:302`, `clearCell`, branche AUDIO, à la place de `else t.copy(clip = if (other == null) null else …)` :
  `else t.copy(clip = t.clip?.let { c -> if (c.song || c.scene != null) null else if (other != null) c.copy(scene = other) else c.copy(notIn = c.notIn + scene) })`
  Il faut encore ôter le son quand plus aucune brique utilisée ne le joue.
- `Scenes.kt`, `moveScene` : `fun AudioClip.moved() = copy(scene = scene?.let(map), notIn = notIn.map(map).toSet())`.
- `Scenes.kt`, `removeEmptyScene` et toute fonction qui renumérote les briques : même suivi de `notIn` (non vérifié une à une).
- `RvmAudioScene.kt`, `setAudioSceneBody` : `c.copy(scene = scene, notIn = emptySet())`, pour que « Toutes » veuille dire toutes.

## Non pris

- C18-remix-96, C18-remix-188, C18-remix-191 : non pris (détail, consigne du 24/12).
- Hors liste, même silence que C18-remix-147 : `RvmStemSplit.kt:28` (« Découper la voix en phrases ») et `RvmDrumsToKit.kt:26` (« La batterie en kit ») font `val source = stems ?: return`. Ligne voulue : `val source = songStems() ?: return whenSongRead { splitVoiceBody() }` (et `drumsToKitBody()`), après le test de `_sampleTask`.
- Vu en relecture, mineur, laissé : une brique déplacée ET modifiée pendant l'attente n'est plus suivie : dite disparue si une brique connue a pris sa place, sinon les notes vont dans la case neuve laissée à son ancienne place ; une brique sans nom copiée dans une case neuve puis modifiée : les notes vont à la copie ; « → Live » qui agrandit la grille demande deux « Annuler » (déjà vrai au départ).
- Hors liste : une prise enregistrée par-dessus un son gelé (`Takes.kt:121`) enlève la marque du gel sans rendre « Couper » et « Seule » à l'instrument. Lu, non testé. `Freeze.released` sait le faire.

## Tests changés

`C18tN4ImportTempoTest`, quatre méthodes. La chanson trop loin du tempo joue à sa vraie vitesse et la partie créée dure maintenant autant qu'elle : rien n'est coupé. Anciennes attentes, mot pour mot :
- `aPartMadeTooShortIsNotSaidAsLongAsTheSong` : `assertTrue("$said", said.none { "autant que la chanson" in it })` et `assertTrue("$said", said.any { "La fin de Slow sera coupée" in it && "1:08" in it })`.
- `aPartMadeTooLongIsNotSaidAsLongAsTheSong` : `assertEquals("$said", listOf(tooFar), said)`.
- `aLongSongInBricksIsCountedAsTheBricksMade` : `assertEquals(292, made.song.sumOf { it.bars ?: 0 })` et `assertTrue("$said", said.any { "La fin de Long sera coupée" in it && "9:23" in it })`.
- `theBricksOfALongSongTooFarAreCountedWhole` : `assertTrue("$said", said.any { "La fin de Long sera coupée" in it && "10:19" in it })`.
Les noms des quatre méthodes sont gardés. Compte refait : 667 mesures à 160 BPM font 16:40 pour 1000 s de chanson ; 734 mesures font 18:21 pour 1100 s.

## Ce qui n'est pas vert

- `I18nCatalogTest.noTranslationIsLeftUnused` : 17 clés sans emploi, aucune de ce lot (il n'a retiré aucune phrase) ; annoncé hérité par la fiche. À cause de lui seul, `:project-model:test` et la partie « langues » de la garde transverse restent rouges.

## Mesuré

- Appli, paquet remix et tous les tests qui citent les fonctions touchées : 1075 tests, 4 sautés, 0 rouge. Joué avant la dernière correction (une fonction de `RvmStemToNotes.kt`) ; après elle, `*C18t52*` : 39 tests, 0 rouge.
- `:project-model:test` en entier : 2415 tests, 2 rouges : celui ci-dessus, et `KoreanRegisterTest` à cause d'une phrase de ce lot, réécrite puis rejouée verte.
- `scripts/bench/garde-transverse.sh` : 48 classes, 757 tests, verts.
- La liste « Dans quel morceau ? » a été regardée en entier, en français, à 400 × 800.
- Self-test : résultat dans la relecture.
- Pad Live (`PadLiveScreen.kt`) n'est pas touché : classes CaptureMatrix non jouées.

## Pas vérifié

- Rien n'a été entendu ni vu sur un téléphone.
- `usedBy` donne des noms de morceaux : si deux morceaux portent le même nom, la liste peut dire « joue déjà cette chanson » à tort.
- Un projet où un son avait déjà été posé sur une piste gelée avant ce lot garde sa marque : rien ne le distingue d'un vrai gel.

tests: --tests '*.C18t52*' --tests '*.C18tN4ImportTempoTest' --tests '*.C18tN6LiveRemixTest' --tests '*.StemBoardVmTest' --tests '*.RemixVoiceVmTest' --tests '*.RemixKeepsTheSongTest'

fichiers: app/src/main/java/com/pocketstudio/app/remix/RemixFromHome.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaceOnTrack.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemBoard.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemToLive.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemToNotes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemToPad.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmUseSong.kt, app/src/test/java/com/pocketstudio/app/remix/C18t52BassThreeBeatsTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t52CutCardTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t52CutWhileReadingTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t52FarBarTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t52FrozenTrackTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t52LoopToLiveTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t52NotesAfterEndTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t52NotesBrickTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t52NotesOnTheBarTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t52OtherSongTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t52PadUpdateTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t52SameSongTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t52SoundInBricksTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18tN4ImportTempoTest.kt, docs/audits/ultra/c18t-52-rapport.md, docs/decisions/c18t-52.md, project-model/src/main/kotlin/com/pocketstudio/model/AudioTracks.kt, project-model/src/main/resources/i18n/ar/c18t_52.json, project-model/src/main/resources/i18n/de/c18t_52.json, project-model/src/main/resources/i18n/en/c18t_52.json, project-model/src/main/resources/i18n/es/c18t_52.json, project-model/src/main/resources/i18n/hi/c18t_52.json, project-model/src/main/resources/i18n/id/c18t_52.json, project-model/src/main/resources/i18n/it/c18t_52.json, project-model/src/main/resources/i18n/ja/c18t_52.json, project-model/src/main/resources/i18n/ko/c18t_52.json, project-model/src/main/resources/i18n/nl/c18t_52.json, project-model/src/main/resources/i18n/pl/c18t_52.json, project-model/src/main/resources/i18n/pt-BR/c18t_52.json, project-model/src/main/resources/i18n/tr/c18t_52.json, project-model/src/main/resources/i18n/zh-CN/c18t_52.json, project-model/src/main/kotlin/com/pocketstudio/model/Freeze.kt

chemin: audio, un son posé sur la piste d'un instrument gelé | test: C18t52FrozenTrackTest#aSoundFileOverTheFrozenSoundGivesTheNotesBack
chemin: Remix, un bout de la mesure 80 envoyé dans le morceau | test: C18t52FarBarTest#aPieceOfBarEightyIsPutOnTheBarSaid
chemin: Remix, la basse en notes sur l'Acid 303 en 3/4 | test: C18t52BassThreeBeatsTest#inThreeBeatsTheBassOfALongBrickLoopsOnTheBar
chemin: Remix, la voix en notes depuis une brique après la fin de la chanson | test: C18t52NotesAfterEndTest#theVoiceInNotesAnswersFromABrickAfterTheSong
chemin: Remix, la voix en notes, une autre brique affichée pendant l'attente | test: C18t52NotesBrickTest#theVoiceInNotesStaysInTheBrickItWasAskedFrom
chemin: Remix, la voix en notes d'une chanson dont le premier temps n'est pas à zéro | test: C18t52NotesOnTheBarTest#theVoiceInNotesKeepsTheSongsBars
chemin: Remix, « → Live » | test: C18t52LoopToLiveTest#aLoopOfTheSongFollowsTheProjectsTempo
chemin: Remix, mettre à jour un pad Live | test: C18t52PadUpdateTest#updatingALivePadKeepsWhatWasSetOnIt
chemin: accueil Remix, « Dans quel morceau ? » | test: C18t52SameSongTest#aProjectThatPlaysThisVerySongIsNotSaidToLoseIt
chemin: Remix, une autre chanson choisie | test: C18t52OtherSongTest#anotherSongKeepsTheRemixCellsOrSaysTheyGo
chemin: Remix, la carte du dernier bout coupé | test: C18t52CutCardTest#theCardNeverChangesAnotherSoundThanTheOneItNames
chemin: Remix, « → Pad » pendant le chargement | test: C18t52CutWhileReadingTest#aCutAskedWhileTheSongIsReadIsAnswered
chemin: audio, « Dégeler » après un import | test: C18t52FrozenTrackTest#unfreezingNeverTakesAwayAnImportedSound

corrige: C18-remix-158 | gravité: moyen
corrige: C18-remix-119 | gravité: moyen
corrige: C18-remix-136 | gravité: moyen
corrige: C18-remix-126 | gravité: moyen
corrige: C18-remix-127 | gravité: moyen
corrige: C18-remix-77 | gravité: moyen
corrige: C18-remix-94 | gravité: moyen
corrige: C18-remix-61 | gravité: moyen
corrige: C18-remix-174 | gravité: moyen
corrige: C18-remix-58 | gravité: moyen
corrige: C18-remix-85 | gravité: moyen
corrige: C18-remix-147 | gravité: moyen
