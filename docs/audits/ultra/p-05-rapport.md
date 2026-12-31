# P-05 : rapport (Projets : noms, zip, rangement)

Branche `eq/p-05`, base `416929e213` (T18-06 finie, paquet 52 compris), puis l'intégration `9586e71eec` (textes seulement, sans conflit). Puis les zones de textes du chef (`ba13e4e6f9`, repris en `f68c183081`). Dernier code : `63a2bb4eb5`.
État : six points tentés, un en partie (C18-fichiers-31), quatre déjà faits. Aucun bloqué.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| V1-127 | Je copie une copie : son nom garde ses mots entiers et ses parenthèses fermées. | tenté |
| V1-153 | En polonais, je copie deux fois un morceau : le nom de la deuxième copie est aussi en polonais. | tenté |
| C18-rythme-302 | La piste faite avec la basse ou la voix d'une chanson a un nom dans la langue de l'appli ; une piste nommée par moi reste telle quelle. | tenté |
| C18-remix-149 | J'importe ma sauvegarde avec sa chanson : la chanson joue, même si le téléphone en gardait un reste incomplet. | tenté |
| C18-parcours-08 | Dans Mes projets, chaque morceau que l'appli ajoute a un nom à lui. | tenté |
| C18-fichiers-30 | Un envoi raté rend la place qu'il a prise. | tenté |
| C18-fichiers-31 | Un nom raccourci ne montre jamais de signe cassé. | en partie : fichiers interdits, lignes voulues plus bas |
| C18-fichiers-02 | La copie s'ouvre dans le même mode que le morceau. | déjà fait : `P05ProjectsTest#theCopyOpensInTheModeOfItsSong` |
| C18-fichiers-26 | L'appli dit en français que le téléphone est plein. | déjà fait : `P05ProjectsTest#aFullPhoneIsSaidInFrench` |
| V2-361 | Appli en anglais, l'accueil montre le nom du projet en anglais. | déjà fait : `P05ProjectsTest#theHomeSaysTheProjectsNameInEnglish` |
| C18-rythme-85 | Après un arrêt brutal, si une voix et une prise du Live ont été gardées, l'appli dit les deux. | déjà fait : `P05TwoTakesTest#twoTakesRecoveredTogetherAreBothSaid` |

## Rouge puis vert
```
069138c08c rouge: P05NamesTest#aCopyOfACopyKeepsWholeWordsAndClosedParentheses and the names, .zip and tidying of the songs list
f0921116b1 vert: P05NamesTest#aCopyOfACopyKeepsWholeWordsAndClosedParentheses and the names, .zip and tidying of the songs list
c9093bdf83 vert: P05NamesTest#theCutSparesTheLastWordsSigns, a name all in one parenthesis stays closed and a copy's name is free as shown
e16d3d2f1d rouge: P05ProjectsTest#aNameWithoutWordsGetsNoStrayParenthesis and #theNameTypedOfTheSongReplacedStaysAsTyped
404be13575 vert: P05ProjectsTest#aNameWithoutWordsGetsNoStrayParenthesis and #theNameTypedOfTheSongReplacedStaysAsTyped
c02fd035e9 rouge: P05NamesTest#parenthesesInsideOneAnotherAreAllClosed
63a2bb4eb5 vert: P05NamesTest#parenthesesInsideOneAnotherAreAllClosed
```
- `c9093bdf83` ajoute deux détails de V1-127 (nom tout entier dans une parenthèse, nom de copie libre tel qu'affiché). Ces deux contrôles ont été écrits avec leur correction : pas de rouge à eux.
- `404be13575` porte aussi `P05NamesTest#aParenthesisAfterSignsIsNeverLeftOpenNorInvented`, constaté rouge pendant la réparation (une première version plantait quand la coupe tombait sur la parenthèse), jamais commité rouge.
- `P05NamesTest#anImportedDefaultNameIsFreeAsShown`, `P05ProjectsTest#aZipImportedTwiceGivesTwoNames`, `P05ZipSongTest#aSongMissingATrackIsRepairedByTheZip` et `#aSongWithAnEmptyTrackIsRepairedByTheZip` étaient rouges aussi avant la correction.

## À faire dans des fichiers interdits (C18-fichiers-31)
- `app/src/main/java/com/pocketstudio/app/sounds/SoundBrowser.kt:319` (KeptNameField), ligne voulue, avec l'import `com.pocketstudio.model.takeWhole` :
  `value = text, onValueChange = { onText(it.takeWhole(com.pocketstudio.model.Favorites.NAME_MAX)) },`
- `app/src/main/java/com/pocketstudio/app/library/LibraryScreen.kt:428`, même import :
  `value = name, onValueChange = { name = it.takeWhole(com.pocketstudio.model.MySounds.MAX_NAME) },`
- `app/src/main/java/com/pocketstudio/app/export/ShareSheet.kt:1242` : `setName = { edited = it.takeWhole(ProjectCatalog.MAX_NAME) },`
- `app/src/main/java/com/pocketstudio/app/export/ShareSong.kt:85` : `return clean.takeWhole(ProjectCatalog.MAX_NAME)`
- `app/src/main/java/com/pocketstudio/app/rhythm/RvmProjectName.kt:50` (P-03) : `val clean = name.trim().takeWhole(com.pocketstudio.model.ProjectCatalog.MAX_NAME)`
- `app/src/main/java/com/pocketstudio/app/rhythm/RvmProjectName.kt:61` (P-03) : `shareTakesRename(name.trim().takeWhole(com.pocketstudio.model.ProjectCatalog.MAX_NAME))`
- Autres coupes simples, même remède (`take(` devient `takeWhole(`), relevées par recherche, pas suivies jusqu'à l'écran : `rhythm/RvmKeptSounds.kt:277`, `rhythm/RvmKeptNames.kt:37`, `remix/RemixFromHome.kt:82`, `remix/StemBoardRouter.kt:334`, `:348`, `:880`, et dans `project-model` `SoundLibrary.kt:266-268`, `:278`, `CutShelf.kt:437`, `:482`, `Layers.kt:96`, `:229`, `MultiInstruments.kt:110`, `SoundPacks.kt:95`, `:97`, `AutoTempo.kt:11`, et `padlive/PerfShare.kt:238`. Il peut en rester d'autres. Le défaut n'est fini qu'avec elles.

## À savoir
- Une première relecture neuve, sur `77a9768a13`, a trouvé huit mineurs, aucun grave. Réparés depuis : la parenthèse fermante jamais ouverte (« -----…) »), le nom tapé égal à celui du morceau remplacé, la voix sans test, ce rapport. Non pris : un morceau rendu par la corbeille ou par « Annuler » peut reprendre un nom déjà repris ; « Mon projet 1 » importé une deuxième fois devient « Mon projet 1 2 » ; l'export MIDI (`MidiFile.kt:100`) écrit le nom français de la piste avec la marque invisible, neuve sur ces pistes.
- Une deuxième relecture neuve, sur `f29cfb8d90` : 0 bloquant, 0 grave, sept mineurs. Réparé depuis : deux parenthèses l'une dans l'autre, une seule refermée. Ajoutées plus haut : des coupes simples oubliées. Non pris, en plus de ceux ci-dessus : une parenthèse jamais fermée tôt dans le nom fait perdre la suite (« A :( une longue phrase… » copié devient « A… (copie) ») ; une piste gelée garde le nom de la langue du moment (`rhythm/RvmFreeze.kt:56`, interdit), alors qu'il était toujours en français avant ce lot.
- C18-rythme-302 : les pistes créées avant ce lot n'ont pas la marque de l'appli et gardent leur nom français. Rien ne dit qui les a nommées.
- C18-remix-149 : si le .zip n'a pas lui-même la chanson entière, celle du téléphone reste. Un son coupé en route mais non vide n'est vu que si un autre fichier de la chanson manque (la carte s'écrit en dernier). Prouvé sur des fichiers, pas à l'écoute.
- C18-parcours-08 : le nom tapé pour un morceau neuf prend aussi « … 2 » s'il est déjà pris.
- Aucun texte neuf, aucune clé orpheline ; les seuls catalogues ajoutés sont les zones vides `p_01` à `p_40` du chef. Aucun écran changé, donc aucune capture regardée. Pas essayé sur un téléphone.
- Ancien test changé : `ProjectCatalogTest#zipRoundTripKeepsTheProjectAndItsSounds` attend « Voyage 2 » : « Dans Mes projets, chaque morceau que l'appli ajoute a un nom à lui. »
- `C18t24ParcoursTest#aZipMadeFromShareSaysTheSoundItLacks` : rouge une fois (attente de 15 s dépassée) quand 258 tests tournaient avec ceux de `project-model` ; vert trois fois sur trois seul, puis vert dans les deux séries suivantes. Pas rejoué sur la base : instable, cause non prouvée.
- Gravité : « moyen » sur les lignes « corrige: », le mot que le pré-vol accepte.

## Vérifications
- Sur `63a2bb4eb5` : `:project-model:test` en entier, P05 et sept anciennes classes des fichiers touchés : 0 rouge.
- Avant le dernier détail de V1-127 : P05 et une quarantaine d'anciennes classes (258 tests), 1 rouge, celui ci-dessus.
- `garde-transverse.sh` : verte sur `63a2bb4eb5`, 48 classes, 757 tests.
- `selftest.sh` : vert sur `63a2bb4eb5`, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés, tous connus.
- Pré-vol `p 05` (le nom `petites p-05` cherche une branche qui n'existe pas) : son résultat est dans le message de fin. La base `416929e213` (T18-06) n'est pas encore entrée : le pré-vol compte aussi les fichiers des lots de dessous (`engine/`, `i18n/`, écrans), que ce lot n'a pas touchés.

## Tests
tests: *P05*
fichiers: app/src/main/java/com/pocketstudio/app/projects/ProjectsViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemToNotes.kt, project-model/src/main/kotlin/com/pocketstudio/model/DefaultNames.kt, project-model/src/main/kotlin/com/pocketstudio/model/MySounds.kt, project-model/src/main/kotlin/com/pocketstudio/model/ProjectCatalog.kt

Ajouté au paquet 54 : fichiers écrits par ce lot et oubliés de la ligne au-dessus (code inchangé).

fichiers: app/src/test/java/com/pocketstudio/app/projects/P05ProjectsTest.kt, app/src/test/java/com/pocketstudio/app/remix/P05ZipSongTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P05TrackNameTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P05TwoTakesTest.kt, project-model/src/main/resources/i18n/*/p_05.json, project-model/src/test/kotlin/com/pocketstudio/model/P05NamesTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/ProjectCatalogTest.kt
chemin: Mes projets, copie d'une copie | test: P05ProjectsTest#aCopyOfACopyFromTheListKeepsItsWords
chemin: Mes projets, version d'avant la séance, puis sa copie | test: P05ProjectsTest#aCopyOfTheVersionBeforeTheSessionFromTheListSaysBoth
chemin: Mes projets, nom sans mots, copié | test: P05ProjectsTest#aNameWithoutWordsGetsNoStrayParenthesis
chemin: Mes projets, deuxième copie, autres langues | test: P05ProjectsTest#theSecondCopyFromTheListReadsInPolish
chemin: Mes projets, .zip importé deux fois | test: P05ProjectsTest#aZipImportedTwiceGivesTwoNames
chemin: Accueil et Mes projets, morceau ajouté par l'appli | test: P05ProjectsTest#eachSongTheAppAddsHasANameOfItsOwn
chemin: Mes projets, morceau remplacé | test: P05ProjectsTest#theSongReplacedGivesItsNameBack
chemin: Nouveau morceau, nom tapé, morceau remplacé | test: P05ProjectsTest#theNameTypedOfTheSongReplacedStaysAsTyped
chemin: Mes projets, sauvegarde en .zip ratée | test: P05ProjectsTest#aFailedZipLeavesNothingBehind
chemin: Mes projets, morceau illisible envoyé, envoi raté | test: P05ProjectsTest#aFailedRawZipLeavesNothingBehind
chemin: Nouveau morceau, nom trop long | test: P05ProjectsTest#aShortenedNameForANewSongNeverShowsABrokenSign
chemin: Mes sons, nom gardé trop long | test: P05ProjectsTest#aSoundKeptInTheLibraryNeverShowsABrokenSign
chemin: Remix, la basse en notes, nom de la piste | test: P05TrackNameTest#theTrackOfTheBassInNotesIsTranslated
chemin: Remix, la voix en notes, nom de la piste | test: P05TrackNameTest#theTrackOfTheVoiceInNotesIsTranslated
chemin: Mes projets, .zip avec sa chanson, reste incomplet | test: P05ZipSongTest#aSongWithoutItsCardIsRepairedByTheZip
corrige: V1-127 | gravité: moyen
corrige: V1-153 | gravité: moyen
corrige: C18-rythme-302 | gravité: moyen
corrige: C18-remix-149 | gravité: moyen
corrige: C18-parcours-08 | gravité: moyen
corrige: C18-fichiers-30 | gravité: moyen
corrige: C18-fichiers-31 | gravité: moyen
