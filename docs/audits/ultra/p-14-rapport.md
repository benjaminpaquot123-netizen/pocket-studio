# P-14 : rapport (barre des pistes, petits défauts)

Branche `eq/p-14`, base `f8503a6a5917775fe30c6fe3636df96c6c62299a` (tête de P-49) et têtes finies fusionnées dans l'ordre : T18-12 `6d9808656a4c7f11a2a2f8ccd893194c45e86718`, P-40 `f56ae578ab0b4c995007b082878feecd4eb0a3bf`, T18-18 `9e6764945e93fe45a5b51a21384928ed7c3ce6b6`, P-35 `a8e6c471de484ee72f8089d70f22479b987f5c33`. Dernier code : `45147f64b36f5f62742e0a1ddb4bc9b335868e6f`.
État : 14 points tentés en entier, 2 partiels (V2-334, S-42-3), 4 déjà faits (un test chacun), 0 laissé en entier. Les restes sont dans des fichiers interdits ou absents de la fiche : plus bas, avec la ligne voulue.

tests: P14BoardTest, P14EditedMarkTest, P14FittingTest, P14KeptLevelTest, P14KeptNameTest, P14SearchTest, P14StyleKeptTest, P14SynthTopTest, P14TrackBarTest, P14TrackPlacesTest, P14TrackUndoTest
fichiers: app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmClearTrackNotes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmKeptNames.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmMelodyTrack.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSampled.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemBoard.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemToNotes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSynthPreset.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTrackChoice.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTrackMaker.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTrackPush.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTracks.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmUseInstrument.kt, app/src/main/java/com/pocketstudio/app/synth/SynthScreen.kt, app/src/main/java/com/pocketstudio/app/synth/TrackBar.kt, app/src/test/java/com/pocketstudio/app/remix/P14BoardTest.kt, app/src/test/java/com/pocketstudio/app/remix/P14FittingTest.kt, app/src/test/java/com/pocketstudio/app/remix/StemBoardRouterTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P14EditedMarkTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P14KeptLevelTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P14KeptNameTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P14StyleKeptTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P14TrackPlacesTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P14TrackUndoTest.kt, app/src/test/java/com/pocketstudio/app/sounds/P14SearchTest.kt, app/src/test/java/com/pocketstudio/app/synth/P14SynthTopTest.kt, app/src/test/java/com/pocketstudio/app/synth/P14TrackBarTest.kt, docs/decisions/p-14.md, project-model/src/main/kotlin/com/pocketstudio/model/NewTracks.kt, project-model/src/main/kotlin/com/pocketstudio/model/SimpleMelody.kt, project-model/src/main/kotlin/com/pocketstudio/model/SoundLibrary.kt, project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt, project-model/src/main/resources/i18n/ar/p_14.json, project-model/src/main/resources/i18n/ar/remixroute.json, project-model/src/main/resources/i18n/de/p_14.json, project-model/src/main/resources/i18n/de/remixroute.json, project-model/src/main/resources/i18n/en/p_14.json, project-model/src/main/resources/i18n/en/remixroute.json, project-model/src/main/resources/i18n/es/p_14.json, project-model/src/main/resources/i18n/es/remixroute.json, project-model/src/main/resources/i18n/hi/p_14.json, project-model/src/main/resources/i18n/hi/remixroute.json, project-model/src/main/resources/i18n/id/p_14.json, project-model/src/main/resources/i18n/id/remixroute.json, project-model/src/main/resources/i18n/it/p_14.json, project-model/src/main/resources/i18n/it/remixroute.json, project-model/src/main/resources/i18n/ja/p_14.json, project-model/src/main/resources/i18n/ja/remixroute.json, project-model/src/main/resources/i18n/ko/p_14.json, project-model/src/main/resources/i18n/ko/remixroute.json, project-model/src/main/resources/i18n/nl/p_14.json, project-model/src/main/resources/i18n/nl/remixroute.json, project-model/src/main/resources/i18n/pl/p_14.json, project-model/src/main/resources/i18n/pl/remixroute.json, project-model/src/main/resources/i18n/pt-BR/p_14.json, project-model/src/main/resources/i18n/pt-BR/remixroute.json, project-model/src/main/resources/i18n/tr/p_14.json, project-model/src/main/resources/i18n/tr/remixroute.json, project-model/src/main/resources/i18n/zh-CN/p_14.json, project-model/src/main/resources/i18n/zh-CN/remixroute.json, project-model/src/test/kotlin/com/pocketstudio/model/P14TrackPlacesModelTest.kt, docs/audits/ultra/p-14-rapport.md, docs/audits/ultra/p-14-relecture.md, docs/audits/ultra/sieges/petites/controle/tuto-sweep-14-lot/rapport.md, docs/audits/ultra/sieges/petites/controle/tuto-sweep-14-lot/comptes.txt, docs/audits/ultra/sieges/petites/controle/tuto-sweep-14-lot/validation.tsv, docs/audits/ultra/sieges/petites/controle/tuto-sweep-14-lot/text.tsv, docs/audits/ultra/sieges/petites/controle/tuto-sweep-14-lot/screen.tsv

`P14TrackPlacesModelTest` vit dans `project-model` ; il n'est donc pas dans la ligne « tests: ».

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| C18-rythme-137 | J'ai huit pistes et j'efface la première : tous les choix de « + Piste » en ajoutent une. | tenté |
| C18-rythme-293 | Je renomme mon morceau puis j'ajoute une mélodie : elle garde le son du style choisi au départ. | tenté ; le même défaut reste à deux endroits interdits, plus bas |
| V2-192 | Je supprime une piste : la voisine est choisie ; Annuler choisit la piste revenue. | tenté |
| V2-334 | J'ajoute une piste vide : un message le dit et la page s'ouvre en haut. | tenté, partiel : la piste ajoutée par genre (« Basse », « Mélodie »…) sans mélodie écrite ne dit rien, plus bas |
| V2-310 | Je choisis une piste : son onglet reste entier à l'écran. | tenté |
| V2-345 | Je change un réglage et je lis encore le nom de mon son, avec un signe « modifié ». | tenté (jusqu'à trois réglages changés) |
| V2-360 | Je tape un nom de piste puis fais retour : le nom est encore là quand je rouvre. | tenté (menu d'une piste ; trois autres champs à faire, plus bas) |
| V2-365 | En Simple, le menu d'une piste me dit où trouver les couches. | tenté |
| V2-195 | Je vide une piste : un message dit combien de notes sont parties, avec Annuler. | tenté |
| C18-rythme-115 | Annuler me ramène sur une autre piste : l'arpégiateur montré allumé joue sur elle. | tenté |
| C18-rythme-392 | « Au hasard » ou un autre son, au synthé comme au clavier échantillonné, change le son mais garde le volume que j'ai réglé. | tenté |
| C18-rythme-153 | Je règle la note d'origine : le message « Note d'origine introuvable » disparaît. | tenté |
| S-28b-2 | Une chanson se cale au tempo : je peux continuer à me servir de la planche. | tenté |
| S-42-3 | J'annule un envoi : les marques des pads reviennent justes, et l'appli me dit s'il reste des bouts. | tenté, partiel : bouts jumeaux, plus bas |
| S-42-4 | Il n'y a plus de pad libre : le message parle des bouts qui restent vraiment, pas des « dernières ». | tenté ; quatre lignes mortes à ôter dans `plurals.json`, plus bas |
| N-76b-1 | Sur un son réglé à la main, je touche « Annuler » après un essai, ou « Au hasard » : la recherche de sons reste ouverte. | tenté : les deux gestes étaient déjà bons (preuves : `P14SearchTest#annulerBackToASoundSetByHandLeavesTheSearchOpen`, `#auHasardLeavesTheSearchOpen`) ; le reste, une autre piste qui montrait la recherche de la première, est corrigé |
| V2-197 | Je parcours les couleurs avec le lecteur d'écran : chacune dit son nom. | déjà fait, preuve : `C18tN5TrackColourTest#everyColourHasAName` |
| V2-249 | La piste porte le nom de mon son enregistré. | déjà fait, preuve : `P14KeptLevelTest#theTrackTakesTheNameOfMySound` |
| C18-notes-21 | Le bandeau « boucle agrandie » n'apparaît que si la boucle a vraiment grandi. | déjà fait, preuves : `C18t35PisteGeleeTest` (ligne 80), `TakeLoopTest` |
| C18-rythme-216 | Je vide la piste pendant « Écriture de la prise… » : le passage que je viens de chanter est gardé. | déjà fait, preuve : `C18t81CalculTest#aRedoneBarIsNeverLostWhenTheTrackIsEmptied` |

corrige: C18-rythme-137 | gravité: mineur
corrige: C18-rythme-293 | gravité: mineur
corrige: V2-192 | gravité: mineur
corrige: V2-334 | gravité: mineur
corrige: V2-310 | gravité: mineur
corrige: V2-345 | gravité: mineur
corrige: V2-360 | gravité: mineur
corrige: V2-365 | gravité: mineur
corrige: V2-195 | gravité: mineur
corrige: C18-rythme-115 | gravité: mineur
corrige: C18-rythme-392 | gravité: mineur
corrige: C18-rythme-153 | gravité: mineur
corrige: S-28b-2 | gravité: mineur
corrige: S-42-3 | gravité: mineur
corrige: S-42-4 | gravité: mineur
corrige: N-76b-1 | gravité: mineur

## Chemins
chemin: « + Piste », huit pistes, la première effacée | test: P14TrackPlacesTest#everyKindAddsOneOnceTheFirstOfEightIsDeleted
chemin: « + Piste » avec mélodie écrite, la première effacée | test: P14TrackPlacesTest#aWrittenMelodyAddsOneOnceTheFirstOfEightIsDeleted
chemin: Simple, « Ma mélodie », la première effacée | test: P14TrackPlacesTest#myMelodyTakesThePlaceOfTheFirstOfEight
chemin: Planche, bout envoyé sur une piste, la première effacée | test: P14TrackPlacesTest#aPieceOfASongTakesThePlaceOfTheFirstOfEight
chemin: Planche, voix en notes, la première effacée | test: P14TrackPlacesTest#aVoiceInNotesTakesThePlaceOfTheFirstOfEight
chemin: Morceau renommé, mélodie ajoutée | test: P14StyleKeptTest#aRenamedSongKeepsItsStyleForANewMelody
chemin: Piste supprimée puis « Annuler » | test: P14TrackUndoTest#deletingATrackChoosesItsNeighbourAndUndoChoosesItAgain
chemin: Première piste supprimée puis « Annuler » | test: P14TrackUndoTest#deletingTheFirstTrackChoosesTheNextOneAndUndoChoosesItAgain
chemin: « + Piste », piste vide | test: P14TrackUndoTest#anEmptyTrackAddedIsSaid
chemin: Clavier, piste ajoutée page descendue | test: P14SynthTopTest#aTrackAddedOpensItsKeyboardPageAtTheTop
chemin: Notes, piste ajoutée page descendue | test: P14SynthTopTest#aTrackAddedOpensItsNotesPageAtTheTop
chemin: Barre des pistes, grands caractères | test: P14TrackBarTest#theChosenChipStaysWholeWithAWideSoundButton
chemin: Barre des pistes, nom tapé puis Retour | test: P14TrackBarTest#aNameTypedThenRetourIsThereAgain
chemin: Simple, menu d'une piste | test: P14TrackBarTest#theSimpleMenuSaysWhereTheLayersAre
chemin: Son gardé, un réglage tourné | test: P14KeptNameTest#aSettingTurnedKeepsTheNameWithAMark
chemin: Son gardé modifié, onglet de la piste | test: P14EditedMarkTest#theNameAndItsMarkAreReadWholeOnTheTab
chemin: Menu d'une piste, « Vider » | test: P14TrackUndoTest#emptyingATrackSaysHowManyNotesWent
chemin: Arpégiateur allumé, « Annuler » change de piste | test: P14TrackUndoTest#theArpeggiatorShownOnPlaysOnTheTrackUndoComesBackTo
chemin: Synthé, autre son, volume réglé | test: P14KeptLevelTest#anotherSynthSoundKeepsTheVolumeISet
chemin: Clavier échantillonné, autre son, volume réglé | test: P14KeptLevelTest#anotherSampledSoundKeepsTheVolumeISet
chemin: Instrument de pack puis retour au synthé, volume réglé | test: P14KeptLevelTest#aPacksInstrumentKeepsTheVolumeISet
chemin: Volume d'un son gardé, son gardé puis bibliothèque | test: P14KeptLevelTest#theVolumeOfAKeptSoundGoesWithIt
chemin: Volume d'un son gardé, le même son déjà sur la piste | test: P14KeptLevelTest#theVolumeOfAKeptSoundAlreadyThereGoesWithIt
chemin: Volume d'un son gardé, volume réglé, puis « Annuler » | test: P14KeptLevelTest#theVolumeISetComesBackAfterAnUndo
chemin: Volume d'un son gardé, piste supprimée, numéro repris | test: P14KeptLevelTest#theVolumeOfADeletedTrackStaysGone
chemin: Volume d'un son gardé, volume réglé, son gardé ensuite | test: P14KeptLevelTest#keepingASoundDoesNotLoseTheVolumeISet
chemin: Note d'origine réglée à la main | test: P14KeptLevelTest#theMessageAboutTheNoteGoesOnceTheNoteIsSet
chemin: Note d'origine, « Annuler » enlève la piste | test: P14KeptLevelTest#theMessageAboutTheNoteGoesWithItsTrack
chemin: Planche pendant un calage au tempo | test: P14FittingTest#theBoardServesWhileASongIsFitted
chemin: Planche, « Annuler » un envoi, bout retouché depuis | test: P14BoardTest#aPieceMovedSinceItWasSentLosesItsMark
chemin: Planche, « Annuler » arrêté en route | test: P14BoardTest#anUndoStoppedOnItsWaySaysWhatIsLeft
chemin: Planche, plus assez de pads libres | test: P14BoardTest#aVoiceOnFullPadsSpeaksOfThePhrasesReallyLeft
chemin: Recherche de sons ouverte, autre piste choisie | test: P14SearchTest#anotherTrackSetByHandDoesNotShowTheSearchOfTheFirst

## Rouge puis vert
- `19ebac842b` rouge: P-14 every way of adding a track adds one once the first of eight is deleted, C18-rythme-137 (P14TrackPlacesTest#everyKindAddsOneOnceTheFirstOfEightIsDeleted)
- `7bd1db72c1` rouge: P-14 a renamed song keeps the style it was made from for a new melody, C18-rythme-293 (P14StyleKeptTest#aRenamedSongKeepsItsStyleForANewMelody)
- `f6cede3d7d` vert: P-14 every way of adding a track adds one once the first of eight is deleted, C18-rythme-137 (P14TrackPlacesTest#everyKindAddsOneOnceTheFirstOfEightIsDeleted)
- `2119d6fb83` vert: P-14 a renamed song keeps the style it was made from for a new melody, C18-rythme-293 (P14StyleKeptTest#aRenamedSongKeepsItsStyleForANewMelody)
- `1947565203` rouge: P-14 deleting a track chooses its neighbour and an undo chooses the track that came back, V2-192 (P14TrackUndoTest#deletingATrackChoosesItsNeighbourAndUndoChoosesItAgain)
- `eab3f0c707` rouge: P-14 an empty track added is said, V2-334 (P14TrackUndoTest#anEmptyTrackAddedIsSaid)
- `7e77637aad` rouge: P-14 emptying a track says how many notes went, V2-195 (P14TrackUndoTest#emptyingATrackSaysHowManyNotesWent)
- `5977d98c08` rouge: P-14 the arpeggiator shown on plays on the track an undo comes back to, C18-rythme-115 (P14TrackUndoTest#theArpeggiatorShownOnPlaysOnTheTrackUndoComesBackTo)
- `3441b1cbab` rouge: P-14 another sound keeps the volume the user set, C18-rythme-392 (P14KeptLevelTest#anotherSynthSoundKeepsTheVolumeISet)
- `3a9317823f` rouge: P-14 the message about the note of origin goes once the note is set, C18-rythme-153 (P14KeptLevelTest#theMessageAboutTheNoteGoesOnceTheNoteIsSet)
- `6ca8050469` vert: P-14 deleting a track chooses its neighbour and an undo chooses the track that came back, V2-192 (P14TrackUndoTest#deletingATrackChoosesItsNeighbourAndUndoChoosesItAgain)
- `283a98ec09` vert: P-14 an empty track added is said, V2-334 (P14TrackUndoTest#anEmptyTrackAddedIsSaid)
- `59090bc3b8` vert: P-14 emptying a track says how many notes went, V2-195 (P14TrackUndoTest#emptyingATrackSaysHowManyNotesWent)
- `d79b9190cf` vert: P-14 the arpeggiator shown on plays on the track an undo comes back to, C18-rythme-115 (P14TrackUndoTest#theArpeggiatorShownOnPlaysOnTheTrackUndoComesBackTo)
- `354cc78dd9` vert: P-14 another sound keeps the volume the user set, C18-rythme-392 (P14KeptLevelTest#anotherSynthSoundKeepsTheVolumeISet)
- `a4f1a6425b` vert: P-14 the message about the note of origin goes once the note is set, C18-rythme-153 (P14KeptLevelTest#theMessageAboutTheNoteGoesOnceTheNoteIsSet)
- `60f618d525` rouge: P-14 the board serves while a song is fitted to the tempo, S-28b-2 (P14FittingTest#theBoardServesWhileASongIsFitted)
- `1ea0317195` rouge: P-14 undoing a send clears the marks of the pieces it put and says what is left, S-42-3 (P14BoardTest#aPieceMovedSinceItWasSentLosesItsMark, P14BoardTest#anUndoStoppedOnItsWaySaysWhatIsLeft)
- `a0f4849cd5` rouge: P-14 no free pad left the message speaks of the phrases really left, S-42-4 (P14BoardTest#aVoiceOnFullPadsSpeaksOfThePhrasesReallyLeft)
- `ed9c3d40a4` rouge: P-14 the chosen track's tab stays whole on the screen, V2-310 (P14TrackBarTest#theChosenChipStaysWholeWithAWideSoundButton)
- `fcafbb96da` rouge: P-14 a track's name typed then Retour is there again, V2-360 (P14TrackBarTest#aNameTypedThenRetourIsThereAgain)
- `a13462f77d` rouge: P-14 the simple menu of a track says where the layers are, V2-365 (P14TrackBarTest#theSimpleMenuSaysWhereTheLayersAre)
- `abbacc91e0` rouge: P-14 a track added opens its page at the top, V2-334 (P14SynthTopTest#aTrackAddedOpensItsKeyboardPageAtTheTop, P14SynthTopTest#aTrackAddedOpensItsNotesPageAtTheTop)
- `c873203624` rouge: P-14 a kept sound turned keeps its name with a mark, V2-345 (P14KeptNameTest#aSettingTurnedKeepsTheNameWithAMark, P14KeptNameTest#aPlaitsSoundTurnedKeepsTheNameWithAMark, P14KeptNameTest#anEffectAddedKeepsTheNameWithAMark)
- `1d1781ff35` rouge: P-14 another track set by hand does not show the search of the first, N-76b-1 (P14SearchTest#anotherTrackSetByHandDoesNotShowTheSearchOfTheFirst)
- `77bcd3b8ec` vert: P-14 the board serves while a song is fitted to the tempo, S-28b-2 (P14FittingTest#theBoardServesWhileASongIsFitted)
- `e51e4826ab` vert: P-14 undoing a send clears the marks of the pieces it put and says what is left, S-42-3 (P14BoardTest#aPieceMovedSinceItWasSentLosesItsMark, P14BoardTest#anUndoStoppedOnItsWaySaysWhatIsLeft)
- `ec13cb3c39` vert: P-14 no free pad left the message speaks of the phrases really left, S-42-4 (P14BoardTest#aVoiceOnFullPadsSpeaksOfThePhrasesReallyLeft)
- `548ba9e734` P-14: the Spanish phrase keeps the language's own quotes
- `751c0e2243` P-14: the Italian phrase keeps the language's own quotes
- `5ccc8d5419` vert: P-14 the chosen track's tab stays whole on the screen, V2-310 (P14TrackBarTest#theChosenChipStaysWholeWithAWideSoundButton)
- `5256e4f8cf` vert: P-14 a track's name typed then Retour is there again, V2-360 (P14TrackBarTest#aNameTypedThenRetourIsThereAgain)
- `2237477a2b` vert: P-14 the simple menu of a track says where the layers are, V2-365 (P14TrackBarTest#theSimpleMenuSaysWhereTheLayersAre)
- `74a26d3d41` vert: P-14 another track set by hand does not show the search of the first, N-76b-1 (P14SearchTest#anotherTrackSetByHandDoesNotShowTheSearchOfTheFirst)
- `fc139c5fad` vert: P-14 a track added opens its page at the top, V2-334 (P14SynthTopTest#aTrackAddedOpensItsKeyboardPageAtTheTop, P14SynthTopTest#aTrackAddedOpensItsNotesPageAtTheTop)
- `38780eefd7` vert: P-14 a kept sound turned keeps its name with a mark, V2-345 (P14KeptNameTest#aSettingTurnedKeepsTheNameWithAMark, P14KeptNameTest#aPlaitsSoundTurnedKeepsTheNameWithAMark, P14KeptNameTest#anEffectAddedKeepsTheNameWithAMark)
- `177daa8635` docs: P-14 the choices made
- `8f5dc29258` rouge: V2-345 the edited mark is read whole on the tab (P14EditedMarkTest#theNameAndItsMarkAreReadWholeOnTheTab)
- `adb417107f` vert: V2-345 the edited mark is read whole on the tab (P14EditedMarkTest#theNameAndItsMarkAreReadWholeOnTheTab)
- `5233316e40` rouge: P-14 an empty track of a kind added is said, V2-334 (P14TrackUndoTest#anEmptyTrackOfAKindIsSaid)
- `825857e848` rouge: P-14 the volume set stays through a pack's instrument and a library sound also kept, C18-rythme-392 (P14KeptLevelTest#aPacksInstrumentKeepsTheVolumeISet, P14KeptLevelTest#aLibrarySoundAlsoKeptKeepsTheVolumeISet)
- `9677bfde15` rouge: P-14 the message about the note of origin goes with its track, C18-rythme-153 (P14KeptLevelTest#theMessageAboutTheNoteGoesWithItsTrack)
- `4f4d0302fd` rouge: P-14 a library sound with only its volume set never takes a kept sound's name, V2-345 (P14KeptNameTest#aLibrarySoundAsItIsNeverTakesTheNameOfAKeptOneNearIt)
- `a30e8af405` vert: P-14 an empty track of a kind added is said, V2-334 (P14TrackUndoTest#anEmptyTrackOfAKindIsSaid)
- `3452ec740e` vert: P-14 the volume set stays through a pack's instrument and a library sound also kept, C18-rythme-392 (P14KeptLevelTest#aPacksInstrumentKeepsTheVolumeISet, P14KeptLevelTest#aLibrarySoundAlsoKeptKeepsTheVolumeISet)
- `1d8cf4021e` vert: P-14 the message about the note of origin goes with its track, C18-rythme-153 (P14KeptLevelTest#theMessageAboutTheNoteGoesWithItsTrack)
- `f0c60935b7` vert: P-14 a library sound with only its volume set never takes a kept sound's name, V2-345 (P14KeptNameTest#aLibrarySoundAsItIsNeverTakesTheNameOfAKeptOneNearIt)
- `d28a4c2055` P-14 the Turkish of a track added says a track
- `3fda44dc0c` docs: P-14 decisions follow the first review
- `f612bd7c03` P-14 takes back the message of a track of a kind added, V2-334
- `e8e4a346ff` docs: P-14 the red proofs replayed on each parent commit
- `72f29b2f5b` rouge: P-14 the volume of a kept sound does not stay on the next one, C18-rythme-392 (P14KeptLevelTest#theVolumeOfAKeptSoundGoesWithIt)
- `52c847bf59` vert: P-14 the volume of a kept sound does not stay on the next one, C18-rythme-392 (P14KeptLevelTest#theVolumeOfAKeptSoundGoesWithIt)
- `1e810c5500` docs: P-14 the last red proof and the choices about volumes
- `3dbb1640d5` rouge: P-14 the volume of a kept sound already there, after an undo or on a deleted track's number, C18-rythme-392 (P14KeptLevelTest#theVolumeOfAKeptSoundAlreadyThereGoesWithIt, #theVolumeISetComesBackAfterAnUndo, #theVolumeOfADeletedTrackStaysGone)
- `b84b181659` vert: P-14 the volume of a kept sound already there, after an undo or on a deleted track's number, C18-rythme-392 (P14KeptLevelTest#theVolumeOfAKeptSoundAlreadyThereGoesWithIt, #theVolumeISetComesBackAfterAnUndo, #theVolumeOfADeletedTrackStaysGone)
- `3054f7291d` docs: P-14 the red proof of the kept sounds' volumes
- `14a4c3571c` rouge: P-14 a sound kept at the volume I set does not lose it, C18-rythme-392 (P14KeptLevelTest#keepingASoundDoesNotLoseTheVolumeISet)
- `45147f64b3` vert: P-14 a sound kept at the volume I set does not lose it, C18-rythme-392 (P14KeptLevelTest#keepingASoundDoesNotLoseTheVolumeISet)
- `2a12382bc7` docs: P-14 the red proof of the volume kept with a sound

Preuves des rouges : `docs/audits/ultra/rouges-constates/<sha du vert>/` (`rouge.txt` et le XML JUnit). Chaque preuve vient d'un rejeu de tous les tests `P14*` sur le commit parent du vert, dans une copie de travail à part. Deux (`52c847bf59` et `45147f64b3`) ont été joués dans l'arbre même de leur commit rouge, juste avant de le poser, sur leur seule classe ; `b84b181659` a été rejoué sur son parent `3dbb1640d5`, la branche reposée dessus. Le dossier de `a30e8af405` prouve un test et une ligne retirés depuis par `f612bd7c03` : il ne vaut plus que pour l'histoire. Des tests témoins, verts avant comme après, sont nommés « control » ou « Control » dans les classes.

## Conflits des fusions
- T18-18, `app/src/main/java/com/pocketstudio/app/ui/AppRootMidi.kt` : les deux côtés gardés (`controllerMoved` avec `hasLearnt`, et `KeysOfTheComputer`).
- P-35, `app/src/main/java/com/pocketstudio/app/rhythm/RvmSlicer.kt` : `cutsAfterSearch(found, was, now, max, same)` garde les deux réglages, `same = Slicer.sameFor(durée)`.
- T18-12 et P-40 : aucun. Rejeu des tests des deux lots qui touchent `RvmSlicer.kt` et `AppRootMidi.kt` : 235 tests, 0 rouge.
- Relais du paquet 56 : voir la section de ce nom, en fin de rapport.

## Ancien test changé
`StemBoardRouterTest#morePhrasesThanFreePadsTheLongestGo` : sa fin « Plus de pad libre pour la dernière. » devient « 1 phrase plus courte est restée de côté. », remplacée par la phrase de S-42-4 (citée dans le test). C18-rythme-128 est revu comme la fiche le demande : `keptSynthName` reste le nom du son gardé exact, et le nom affiché porte la marque dès qu'un réglage change ; aucune ligne de son test n'a dû bouger.

## Points laissés, avec la ligne voulue
1. **S-42-4, deux tests rouges de ce fait** (`I18nCatalogTest#noTranslationIsLeftUnused`, déjà rouge pour trois clés de tuto_house.json, et `#pluralFormsBelongToACountAndALanguagesCategory`) : la phrase « les dernières » n'existe plus, mais ses formes plurielles restent dans un fichier interdit. À ôter par le chef : `i18n/pl/plurals.json:28-29` (`"Plus de pad libre pour les %d dernières.|few"` et `|many`) et `i18n/ar/plurals.json:128-130` (`|two`, `|few`, `|many`).
2. **S-42-3, bouts jumeaux** : deux bouts aux mêmes bornes portant des marques différentes ne se distinguent pas dans l'atelier. Il faudrait marquer par numéro de bout dans `CutShelfStore.kt` / `CutShelf` : `fun used(setId: String, id: Long, use: …)` à la place des bornes. Fichiers absents de la fiche.
3. **C18-rythme-293 ailleurs** : deux endroits devinent encore le style par le nom. Lignes voulues : `ui/AppRootPadLivePick.kt:65`, `val styleId = project.style ?: com.pocketstudio.app.library.styleOfProject(project.name)` ; `ui/AppRootLibrary.kt:177`, `styleId = libProject.style ?: com.pocketstudio.app.library.styleOfProject(libProject.name),`.
4. **V2-360 ailleurs** : le nom tapé se perd encore dans `ui/AppSpaces.kt:948` (`simple_track_name_field`), `projects/ProjectsScreen.kt` (vers la ligne 355, `project_rename_ok`) et `audiotracks/AudioTracksScreen.kt:553`. Même remède que `draft` dans `TrackBar.kt`.
5. **V2-310** : la rangée des effets du Live (`live/LiveFx.kt`) peut avoir le même défaut ; non mesuré.

6. **V2-334, piste ajoutée par genre sans mélodie écrite** : la page s'ouvre en haut, mais aucun message. Il a été écrit (`a30e8af405`, rouge `5233316e40`), puis retiré dans `f612bd7c03` : `AppHarness.songWithTracks` ajoute deux pistes par ce chemin, et tous les écrans d'essai bâtis dessus s'ouvraient sous « Piste « … » ajoutée. », posé sur la barre du haut (garde transverse rouge : LanguagesScanTest 50, ScreenScanTest 8, et d'autres). Lignes voulues : dans `app/src/test/java/com/pocketstudio/app/nav/AppHarness.kt` (absent de la fiche), `dismissDone()` après `addTrackOf(TrackKind.Melody)` ; puis dans `RvmTrackMaker.kt`, `addTrackOfBody`, `else saidDone(tr("Piste « %s » ajoutée.", com.pocketstudio.model.DefaultNames.shown(project.value.track(id).name)))`.

## Captures regardées en entier (jamais commitées)
Barre des pistes, menu d'une piste en Simple et en Pro, onglet d'un son gardé modifié, à 100 % et 200 %.
- Vu et corrigé : « Ma basse · modifié » était coupé sur l'onglet (« Ma basse · m… ») ; le signe passe devant, « ✎ Ma basse », et le menu le dit en toutes lettres.
- Pas regardé en image : les messages de la planche, « Piste « … » ajoutée. » et la page qui s'ouvre en haut (tenus par leurs tests).

## À savoir
- V2-334 : la page remonte sans doute aussi quand « Annuler » ramène une piste supprimée (lu dans `TopForAddedTrack`, non joué) ; accepté, la piste montrée change elle aussi.
- V2-345 : au-delà de trois réglages changés, le nom part. Un son de la bibliothèque dont seul le volume a changé garde son propre nom.
- C18-rythme-392 : « volume réglé » veut dire un volume qu'aucun son de la bibliothèque n'a. Un volume réglé pile sur une de ces valeurs est pris pour celui du son (rare, laissé).
- S-28b-2 : seuls les envois qui ont besoin de la copie calée attendent encore.
- Laissés, vus par la relecture : le brouillon d'un nom de piste (V2-360) peut se remontrer dans un autre projet dont la piste a le même numéro et le même nom ; rien n'est renommé sans « OK ». N-76b-1 est prouvé sur le composant de recherche, pas sur l'écran entier. En néerlandais, guillemets “ ” et ‘ ’ mêlés dans `p_14.json`.
- C18-rythme-392 : le volume venu avec un son gardé part avec lui. Limites : un volume réglé à la main pile sur celui d'un son gardé compte comme celui du son ; un son gardé retouché, morceau rouvert depuis, garde son volume ; après plusieurs « Annuler », ou sur une piste copiée qui reprend un numéro libéré, un ancien volume peut revenir.
- C18-rythme-137 : « Ma mélodie » qui reprend la place de la première piste effacée a le son du modèle, pas ses effets.
- C18-rythme-293, « voix en notes » (`RvmStemToNotes.kt:115`) : même correction que les deux autres chemins, mais sans test à elle ; tenue par la relecture seulement.
- V2-249 : la preuve part d'un pad envoyé au clavier, pas d'une prise au micro.
- S-28b-2 : si le calage finit pendant un envoi groupé, les premiers bouts peuvent être refusés et les suivants posés, avec le seul message « Patiente un instant… ». Déduit du code, jamais reproduit.

## Vérifications de fin
Toutes jouées sur `2a12382bc76e382a7214385a7eb3be4186824146` (le code est celui de `45147f64b36f5f62742e0a1ddb4bc9b335868e6f`, le commit suivant n'ajoute que des textes).
controle: tuto-sweep-14-lot | code testé: 2a12382bc76e382a7214385a7eb3be4186824146 | bloqués: 0 | graves neufs: 0
- `scripts/bench/selftest.sh` : vert, 401 verts, 0 rouge, 168 sautés.
- `scripts/bench/garde-transverse.sh` : partie appli verte (48 classes, 757 tests) ; partie langues rouge pour les deux seuls tests de `I18nCatalogTest` du point laissé 1.
- `:project-model:test` en entier : 2661 tests, 1 sauté, 2 rouges, les mêmes deux.
- Tests `P14*` et anciens tests des fichiers touchés : 2165 tests, 415 sautés (sièges hors tour), 5 rouges :
  - `ShelfUndoTest#anotherPieceAfterASendKeepsTheFirst` et `C18t85GelTest#control_theInstrumentTakesOverFromItsFrozenSoundWhenThePartLoops` : déjà rouges à l'identique sur la base fusionnée `685c3956a2`.
  - `P35StemTempoTest#nothingElseChanges` : instable sous charge ; vert rejoué seul avec `P38MidiImportTest`.
  - `P38MidiImportTest#theTrackDeletedMeanwhileTakesNoOther` et `#aNewTrackUnderItsNumberTakesNothing` : instables, défaut du test. Verts aux trois tours précédents ; rejoués seuls, le second est encore tombé une fois, le premier est passé. Cause : le test croit supprimer la piste pendant l'import, mais la lecture du fichier peut finir avant que `importMidi` rende la main (`withContext` ne suspend alors pas), donc avant la suppression. Mesuré sur la base `685c3956a2`, sans rien de P-14, par un test jetable sous charge : 30 imports sur 150 finis avant le retour de l'appel. Remède : dans `P38MidiImportTest.kt` (absent de la fiche), faire attendre la lecture du fichier jusqu'à la suppression.

Pré-vol : lancé après la relecture, son résultat est dans le message de fin.

## Relais du paquet 56
La branche a repris P-49 et, par elle, les douze lots déjà entrés au paquet 56 (fusions `983aa7743ce4485999fa6a0f6aa72b61c82cf6c4`, puis `ef7cb926690a78dc1e10ff6dbd425677ef77abf4`). Ce qui est écrit plus haut date d'avant ; joué sur le code de `ef7cb92669` :
- appli, classes P14, P49, T1809, T1812, T1815, T1818, P35 et P68 : 279 tests, 0 rouge, 1 sauté ;
- `:project-model`, `I18nCatalogTest` et `KoreanRegisterTest` : 17 tests, 2 rouges, les deux du point laissé 1 (pluriels polonais et arabes). Le paquet les ôte après l'entrée du lot.
- Le balayage du tuto n'a pas été rejoué sur cette fusion : celui de `2a12382b` reste le contrôle du lot, et un balayage neuf est joué sur la tête finale du paquet.
