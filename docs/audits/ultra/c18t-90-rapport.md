# Rapport du lot C18T-90 (correcteur, 2026-12-24)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/c18t-90`, partie de `9edabfe11`, tête finie du lot 85 (`fa6458892`) fusionnée. L'intégration (`9b03ff265`) et `eq/base-c18t` (`ddcdae611`) sont déjà contenues dans la branche.
Rouges `6671ea9ae`, `06fe11b11`, `e00e4164b` ; verts `c3eba5534`, `ccfae08f3`, `eaae90b7c`, `eaca96a26`, puis `00ba86e91` (suites de la relecture).
Choix : `docs/decisions/c18t-90.md`. Aucun texte neuf.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| C18-rythme-72 | gêne | tenté | C18t90TrackShownTest#deletingTheTrackShownNeverShowsTheDeletedFirstTrack |
| C18-rythme-252 | gêne | tenté | C18t90ExampleTest#anExampleListenedToKeepsTheChosenTrack |
| C18-rythme-434 | gêne | tenté | C18t90TrackShownTest#undoingAnAddedTrackNeverShowsTheDeletedFirstTrack ; #redoingTheDeletionNeverShowsTheDeletedFirstTrack ; #undoingADuplicateNeverShowsTheDeletedFirstTrack |
| C18-rythme-251 | gêne | tenté | C18t90ExampleTest#anExampleListenedToLeavesTheSeparatedSongLoaded ; #anExampleWithItsOwnSongLeavesMineLoaded ; #aStemsVolumeAfterAnExampleDoesNotTakeTheSongAway |
| C18-rythme-97 | gêne | tenté | C18t90CopiedTrackTest (project-model) #aCopiedTrackIsSilentWhereItsModelIs ; #aCopiedTrackKeepsItsCurves ; #aCopiedTrackPlaysTheScenesOfItsModel ; C18t90TracksTest#aDuplicatedTracksCurveIsHeardAtOnce |
| C18-rythme-137 | gêne | en partie | C18t90TracksTest#aTrackIsAddedAfterTheFirstOfEightIsDeleted ; #aTrackIsDuplicatedAfterTheFirstOfEightIsDeleted |
| C18-rythme-294 | gêne | tenté | C18t90TracksTest#inEnglishMyMelodyIsFoundAgainAfterAnUntouchedRename |
| C18-rythme-305 | gêne | tenté | C18t90TracksTest#aMelodyTrackNamedInAnotherLanguageIsStillTheMelody ; #myMelodyTakesTheSoundOfTheMelodyNamedInEnglish |
| C18-rythme-293 | gêne | non pris | fichiers hors de la liste (voir « Lignes voulues ») |

Phrases d'acceptation :
- C18-rythme-72 : « Après une suppression, on voit une piste qui existe. »
- C18-rythme-252 : « Après une démo ou un exemple, la piste que j'avais choisie l'est toujours, et c'est elle que le clavier joue. »
- C18-rythme-434 : « Après Annuler ou Rétablir, la piste montrée est toujours une piste de la liste. »
- C18-rythme-251 : « Écouter une démo ou un exemple ne change rien à mon projet : ma chanson séparée reste chargée, avec ses ondes. »
- C18-rythme-97 : « Une piste dupliquée se tait dans les mêmes parties du morceau que l'originale et garde ses courbes. »
- C18-rythme-137 : « Après avoir supprimé une piste, n'importe laquelle des huit, on peut en ajouter une. »
- C18-rythme-294 : « Dans toutes les langues, valider « Renommer » sans rien changer ne change rien, et « Ma mélodie » reste la même piste. »
- C18-rythme-305 : « Une piste nommée « Mélodie » dans n'importe quelle langue de l'appli reste la piste de mélodie quand je change de langue. »

tests: C18t90TrackShownTest, C18t90ExampleTest, C18t90TracksTest

fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRemixPush.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTrackPush.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTracks.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t90ExampleTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t90TrackShownTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t90TracksTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt, project-model/src/main/kotlin/com/pocketstudio/model/Tracks.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t90CopiedTrackTest.kt

mesure avant: les tests rouges échouent sans la réparation (piste montrée 4 sur 6, exemple 3 sur 5, pistes 5 sur 10, piste copiée 2 sur 2), les témoins sont verts. Aucun point n'était « déjà fait ». Trois tests ajoutés après la réparation n'ont pas été vus rouges : `aDuplicatedTracksCurveIsHeardAtOnce`, `anExampleWithItsOwnSongLeavesMineLoaded` et le nom « Piste 8 ».

mesure après: sur `00ba86e91`, les 23 tests C18t90 de l'appli et les 7 de `project-model` sont verts, avec ceux du lot 85, DeleteEverywhereTest, StemBoardRouterTest, LongFxLimitTest, RvmOverviewRetryTest, C02MelodySoundTest, C04UndoSaysWhatTest, LibraryChoicesTest et SimpleMelodyTest ; `:project-model:test` entier (TracksTest compris) : un seul rouge, `I18nCatalogTest#noTranslationIsLeftUnused`, nommé d'avance par le chef. Garde transverse sur `00ba86e91` : partie appli verte (48 classes, 757 tests), partie langues rouge par ce même test hérité seulement. Self-test sur `00ba86e91` : vert (401 verts, 0 rouge).

chemin: Sons, la piste montrée supprimée après la première | test: C18t90TrackShownTest#deletingTheTrackShownNeverShowsTheDeletedFirstTrack
chemin: Sons, « + Piste » puis Annuler, la première piste supprimée | test: C18t90TrackShownTest#undoingAnAddedTrackNeverShowsTheDeletedFirstTrack
chemin: Glossaire, exemple écouté avec une autre piste choisie | test: C18t90ExampleTest#anExampleListenedToKeepsTheChosenTrack
chemin: Glossaire, exemple écouté avec une chanson séparée | test: C18t90ExampleTest#anExampleListenedToLeavesTheSeparatedSongLoaded
chemin: Sons, « Dupliquer » une piste qui a une courbe | test: C18t90TracksTest#aDuplicatedTracksCurveIsHeardAtOnce
chemin: Sons, « + Piste » après la première de huit supprimée | test: C18t90TracksTest#aTrackIsAddedAfterTheFirstOfEightIsDeleted
chemin: Sons, « Renommer » validé sans rien changer, en anglais | test: C18t90TracksTest#inEnglishMyMelodyIsFoundAgainAfterAnUntouchedRename
chemin: « Ma mélodie » avec une piste nommée dans une autre langue | test: C18t90TracksTest#aMelodyTrackNamedInAnotherLanguageIsStillTheMelody

corrige: C18-rythme-72 | gravité: moyen
corrige: C18-rythme-252 | gravité: moyen
corrige: C18-rythme-434 | gravité: moyen
corrige: C18-rythme-251 | gravité: moyen
corrige: C18-rythme-97 | gravité: moyen
corrige: C18-rythme-294 | gravité: moyen
corrige: C18-rythme-305 | gravité: moyen

## Anciens tests changés
- Aucun.

## En partie : C18-rythme-137
La piste vide de « + Piste » et « Dupliquer » passent. Refusent encore, quand la première de huit pistes est supprimée : les autres choix de « + Piste » (mélodie, accords, basse…), « Ma mélodie », la basse ou la voix d'une chanson mise en notes, et un son mis au clavier depuis le tableau des pistes. Le test de recherche `Cherche18RythmeJumeauxTest#aTrackIsAddedAfterTheFirstOfEightIsDeleted` passe par ce chemin : il reste rouge. Lignes voulues, ni compilées ni essayées, à livrer d'un seul bloc :
- `project-model/src/main/kotlin/com/pocketstudio/model/NewTracks.kt:98-99`
  `val added = project.addTrackOrFirst(kind.trackName) ?: return null`
  `val track = added.tracks.firstOrNull { t -> project.tracks.none { it.id == t.id } } ?: added.track(0)`
- `RvmTrackMaker.kt:25-26` (dans `RvmStemToNotes.kt:90-92`, les mêmes avec `q`)
  `val added = next.tracks.firstOrNull { t -> p.tracks.none { it.id == t.id } }?.id ?: 0`
  `val reuse = p.firstTrackDeleted && added != 0`
- `RvmStemToNotes.kt`, à la place de `r.copy(tracks = r.tracks.map { … })`, qui ne touche pas la première piste :
  `r.withTrack(r.track(added).copy(name = name, notes = com.pocketstudio.model.NoteClip(steps = steps, notes = notes)).let { if (voice) it.copy(synth = com.pocketstudio.model.SongMatter.VOICE_SOUND) else it })`
- `RvmStemBoard.kt:75` et `:85-88`
  `if (project.value.addTrackOrFirst() == null) return null`
  `val next = p.addTrackOrFirst(name) ?: return@edit p`
  `val added = next.tracks.firstOrNull { t -> p.tracks.none { it.id == t.id } } ?: next.track(0)`
  `val reuse = p.firstTrackDeleted && added.id != 0`
- Avec `NewTracks.kt`, sinon plantage au lieu du refus (la piste neuve cherchée par `.first` n'est pas dans `tracks` à la première place) : même recherche `firstOrNull { … }?.id ?: 0` dans `SimpleMelody.kt:25`, `RvmMelodyTrack.kt:43`, et `?: added.track(0)` dans `tuto/TutoChecks.kt` (`partTrack`, après son `NewTracks.add`, vers la ligne 1926 ; zone du tuto). `Tour7TutoShowOfferedShowsTest` est à rejouer.
- Imports à ajouter : `track` et `withTrack` (`RvmStemToNotes.kt`), `addTrackOrFirst` (`RvmStemBoard.kt`), `firstTrackDeleted` (`StemBoardRouter.kt`).
- `StemBoardRouter.kt:319` (lot 52 ; inutile sans les lignes de `RvmStemBoard.kt`)
  `if (p.addTrack() == null && !p.firstTrackDeleted) {`

## Non pris : C18-rythme-293
Le style se lit dans des fichiers hors de la liste. Ligne voulue dans `RvmTrackMaker.kt:20`, `RvmMelodyTrack.kt:38` et, avec `q`, `RvmStemToNotes.kt:84` :
  `val style = (p.style ?: com.pocketstudio.app.library.styleOfProject(p.name))?.let(com.pocketstudio.model.StarterWizard::style)`
Test de recherche : `Cherche18RythmeNouveauNeTest#aRenamedSongKeepsItsStyleForANewMelody` (cbe0a812a).
Signalé seulement, même défaut : `AppRoot.kt:1204` et `AppRoot.kt:6421`.

## Non pris (détail, consigne du 24/12)
- C18-rythme-109, C18-rythme-110, C18-rythme-115, C18-rythme-241, C18-rythme-255, C18-rythme-302.

## Restes mineurs
- 97 : un projet proche du maximum de courbes ne donne à la copie que celles qui tiennent, sans le dire.
- 97 : les versions gardées du morceau ne reçoivent pas les silences de la copie ; d'avant ce lot.
- 137 : à la première place, « Dupliquer » refuse une piste liée à une autre (« Sub », basse suivie), voulu (décision).
- 294 : une piste déjà enregistrée sous son nom traduit n'est pas renommée ; d'avant ce lot.
- 137 : la couleur de la piste remise en première place n'est tenue par aucun test, seul son nom l'est.
- 97 : rien n'a été essayé en dupliquant une piste gelée.
- Rien n'a été écouté sur un vrai téléphone : tout est prouvé par les tests, avec un moteur factice.
