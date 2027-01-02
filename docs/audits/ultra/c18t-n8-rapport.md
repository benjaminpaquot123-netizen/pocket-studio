# C18T-N8 : restes du mastering, des noms coupés et des gros boutons (rapport)

Base : `eq/c18t-47a` (f769f9c45), puis `eq/c18t-n4` (a4054bec7, fusion f04c3a1ba). Branche : `eq/c18t-n8`. Tout est « tenté » (pas encore constaté par un testeur neuf). Choix : `docs/decisions/c18t-n8.md`.

tests: *C18tN8MasterProTest *C18tN8LiveLockTest *C18tN8PadNamesTest *C18tN8KnobPagesTest
fichiers: app/src/main/java/com/pocketstudio/app/mixer/MasterPro.kt app/src/main/java/com/pocketstudio/app/rhythm/PadSamples.kt app/src/main/java/com/pocketstudio/app/midi/KnobPages.kt project-model/src/main/kotlin/com/pocketstudio/model/LivePads.kt project-model/src/main/kotlin/com/pocketstudio/model/AudioTracks.kt project-model/src/main/kotlin/com/pocketstudio/model/Tracks.kt project-model/src/main/kotlin/com/pocketstudio/model/Freeze.kt

Test du modèle, joué par `:project-model:test` : `C18tN8NamesTest`. Aucun texte neuf, aucun catalogue touché.

## Défauts

corrige: rythme-344 | gravité: mineur

Les points sans numéro (quatre du mastering, un reste de C18T-74) sont tentés aussi.

Phrases d'acceptation :

- Point 1 : « Je change de morceau de référence puis je ferme, et la sauvegarde de fermeture échoue : à la réouverture, la référence nommée par le projet existe toujours. » (C18tN8MasterProTest#aClosingSaveThatFailsLeavesTheReferenceTheFileNames, #theVersionBeforeTheSessionKeepsItsReference ; témoin #aReferenceNoFileNamesGoes).
- Point 2 : « Un projet illisible, ouvert vierge sous le même identifiant, ne perd pas ses fichiers de référence. » (#anUnreadableProjectSetAsideKeepsItsReferences, #anUnreadableProjectLeftInPlaceKeepsItsReferences, #anUnreadableProjectBackFromItsCopyKeepsItsReferences).
- Point 3 : « Je ferme pendant l'import d'une référence : aucun fichier que personne ne nomme ne reste. » (#closingDuringAnImportLeavesNoFile).
- Point 4 : « Un fichier de référence illisible : l'appli le dit, et ne joue jamais la référence précédente sous son nom. » (#anUnreadableReferenceIsSaidAndTheOneBeforeIsNotHeard, #aReferenceGoneNeverPlaysAnotherFile, #theOneBeforeIsNotHeardWhileTheNextIsRead).
- Point 6 : « Un nom long coupé ne casse jamais un emoji » (C18tN8NamesTest, C18tN8PadNamesTest, C18tN8MasterProTest#theReferencesNameKeepsItsEmojiWhole). `takeWhole` était déjà publique dans `DefaultNames.kt` : rien déplacé.
- Point 7 : « Sur un modèle de son qui n'écoute pas « Déclin » ou « Couleur », les gros boutons et les pages MIDI ne me les proposent pas. » (C18tN8KnobPagesTest).

## Déjà fait

- Point 5 (test seul) : verrou allumé, un doigt qui glisse hors du bouton avant de se lever ne verrouille rien, c'est voulu. Vert d'emblée (C18tN8LiveLockTest#aFingerSlidOffTheButtonLocksNothing ; témoin #aFingerLiftedOnTheButtonLocksIt).

## Chemins

chemin: Mix, mastering, changer la référence puis fermer | test: C18tN8MasterProTest#aClosingSaveThatFailsLeavesTheReferenceTheFileNames
chemin: Mix, mastering, projet illisible rouvert vierge | test: C18tN8MasterProTest#anUnreadableProjectSetAsideKeepsItsReferences
chemin: Mix, mastering, fermer pendant l'import | test: C18tN8MasterProTest#closingDuringAnImportLeavesNoFile
chemin: Mix, mastering, référence illisible | test: C18tN8MasterProTest#anUnreadableReferenceIsSaidAndTheOneBeforeIsNotHeard
chemin: Pad Live, verrou, doigt glissé hors du bouton | test: C18tN8LiveLockTest#aFingerSlidOffTheButtonLocksNothing
chemin: Rythme, nom d'un son importé | test: C18tN8PadNamesTest#anImportedFilesNameKeepsItsEmojiWhole
chemin: Gros boutons et pages MIDI, piste Plaits | test: C18tN8KnobPagesTest#aKnobSetToDecayFallsBackOnTheseModels

## À signaler, hors des fichiers du lot

- Un projet dupliqué nomme le même fichier de référence que l'original (`<original>~N.wav`). Changer la référence de l'original puis le fermer efface alors le fichier que la copie nomme : la copie le dit maintenant (point 4), mais ne l'entend plus. Lecture du code, non rejoué. La copie devrait avoir son propre fichier, dans `ProjectCatalog.kt` (interdit ici).
- Même coupe au milieu d'un emoji, `take` à remplacer par `takeWhole` : `SoundLibraryViewModel.kt:1655`, `:1707`, `:1721`, `:1725`, `RhythmViewModel.kt:572`, `:2443`, `MySounds.kt:129`, `:131`, `Remix.kt:288`, `CutShelf.kt:420`, `MultiInstruments.kt:42`, `:110`, `Layers.kt:96`, `:229`, `SoundPacks.kt:95`, `:97`, `AutoTempo.kt:11`, `Project.kt:191`, `:583`, `:652`, `ProjectCatalog.kt:93`, `:126`, `:146`, `:408`, `:451`, `:459`, `:506` ; à regarder aussi : `StemBoardRouter.kt:302`, `:316`, `:699`.
- Import d'un projet .zip (`ProjectCatalog.kt`, `importZip`) : la référence n'est pas dans le .zip mais son nom reste : l'appli dit maintenant qu'elle ne peut pas la lire ; si un fichier du même nom existe déjà ici, c'est lui qui jouerait (supposition, non rejoué). Existait avant.
- Apprentissage MIDI d'un bouton (`AppRoot.kt`, `learnTargets`, interdit) : la liste propose toujours les sept réglages Plaits « (piste choisie) », « Déclin » et « Couleur » compris, quel que soit le modèle. La cible suit la piste choisie, pas un modèle ; si la phrase du point 7 couvre aussi cet écran, elle y reste à tenir. Lecture du code.
- Référence d'un projet à la corbeille dont l'identifiant serait repris : non protégée (supposition). Existait avant.
- Pendant la lecture d'une nouvelle référence, l'écoute « Référence » se tait un court moment, sans que rien ne l'annonce.
- Clés orphelines : aucune de ce lot.

## Preuves

- Rouge avant : ada5258d8 (19 tests de l'appli, 15 rouges ; 7 tests du modèle, tous rouges), puis 9e0ecf779 (1 test) ; vert : 9166f0844, puis df8188b66. Le commit 00ccc97e5, nommé « vert », laissait `AbSameLevelTest#theReferenceLeavesTheEngineWithItsProject` rouge ; réparé dans df8188b66 sans toucher à cet ancien test.
- Première relecture (sur 9166f0844) : 0 bloquant, 0 grave ; son point 1 (l'ancienne référence encore entendue pendant la lecture de la suivante) est réparé, puis relu.
- Tests voisins des fichiers touchés (C18t47a*, C18t62PlaitsSilentKnobsTest, RestesPadliveKnobLegendTest, PadSamples*, Freeze*, WavExporterTest, *Knob*, *MasterPro*, ClosingSaves*, AudioTrack*, AbSameLevelTest, ControllerTest) : verts. Ceux du mastering rejoués sur le code final : 188 cas, 0 rouge.
- `:project-model:test` en entier (sur 9166f0844 ; le modèle et les textes n'ont pas changé depuis) : 2172 tests, 1 rouge hérité, 1 sauté.
- `garde-transverse.sh` sur le code final : 48 classes, 757 tests, verts. Sa part « langues » est rouge par le seul rouge hérité ci-dessous.
- Pad Live : les six classes CaptureMatrix* sur le code final, 470 cas, 0 rouge.
- `scripts/bench/selftest.sh` : son résultat est dans la relecture.

Rouge hérité, aucun texte du lot n'y est cité (le lot n'ajoute ni ne retire de texte) :
- `I18nCatalogTest#noTranslationIsLeftUnused` : 16 clés anglaises (home, rhythm, audio, mixer, record, tuto, padlive, restes, ultra1z1, ultra2z5, tour10mots, c18t_25).
