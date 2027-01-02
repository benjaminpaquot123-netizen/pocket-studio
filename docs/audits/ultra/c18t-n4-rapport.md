# C18T-N4 : restes des lots finis, fichiers libres, deuxième série (rapport)

Base : tête finie de `eq/c18t-43` (d24bfdbd2), puis les têtes finies de 22 (683b91914) et de 32 (3dff0069d), puis l'intégration `ccr-80af1a1b-mn0wec` (fusion 2bc32af4e). Branche : `eq/c18t-n4`. Tout est « tenté » (pas encore constaté par un testeur neuf). Choix : `docs/decisions/c18t-n4.md`.

tests: *C18tN4WindowButtonsTest *C18tN4NameFieldTest *C18tN4QuotesTest *C18tN4ImportTempoTest *C18tN4TakeNameTest
fichiers: ui-components/src/main/java/com/pocketstudio/ui/Windows.kt app/src/main/java/com/pocketstudio/app/audiotracks/AudioTracksScreen.kt app/src/main/java/com/pocketstudio/app/projects/NewProjectPage.kt app/src/main/java/com/pocketstudio/app/library/LibraryScreen.kt app/src/main/java/com/pocketstudio/app/remix/SongImportSheet.kt app/src/main/java/com/pocketstudio/app/rhythm/TakeVault.kt project-model/src/main/kotlin/com/pocketstudio/model/DefaultNames.kt project-model/src/main/kotlin/com/pocketstudio/model/LivePads.kt

Et `project-model/src/main/resources/i18n/*/c18t_43.json` (14 langues, 1 clé neuve). Test du modèle, joué par `:project-model:test` : `C18tN4ModelTest`.

## Défauts

corrige: V1-082 | gravité: moyen
corrige: V1-235 | gravité: mineur
corrige: V1-181 | gravité: mineur
corrige: remix-125 | gravité: mineur

Deux points sans numéro (restes de 22 et de 74) sont tentés aussi.

Phrases d'acceptation :

- V1-082 : « Dans une fenêtre, un bouton n'est jamais posé, invisible, par-dessus un autre : le doigt sur le bouton orange fait ce que dit le bouton orange. » (C18tN4WindowButtonsTest#noButtonLiesOverAnother : 360, 411 et 640 dp couché, police 1 / 1,3 / 2, interface 1 / 1,3 ; rouge dans 11 cas sur 18 avant ; témoin #controlShortButtonsStaySideBySide). Cause : la rangée de Material inverse les lignes mais pas leurs hauteurs. ScaledWindowsTest reste vert, non modifié. La part de `RemixScreen.kt` n'est pas touchée (57A).
- V1-235, reste : « Je touche « Renommer » : le curseur est dans le champ et le clavier s'ouvre. » pour une piste de voix et pour le nom d'un nouveau morceau (C18tN4NameFieldTest#renamingAnAudioTrackPutsTheCursorInTheField, #namingTheNewSongPutsTheCursorInTheField).
- V1-181, reste : « Le nom du son s'affiche avec les guillemets de la langue de l'appli. » (C18tN4QuotesTest : « Découper » et « quitte ta bibliothèque »).
- remix-125 : le choix du tempo, à l'import d'un morceau, dit la même règle que le reste de l'appli : calé de la moitié au double, sinon il garde sa vitesse, et c'est dit (C18tN4ImportTempoTest#aSongTooFarFromMyTempoIsNotSaidToFollowIt, #itsLengthIsTheOneHeard, #aPartMadeTooShortIsNotSaidAsLongAsTheSong, #aPartMadeTooLongIsNotSaidAsLongAsTheSong, #theChoiceDoesNotSayTheSongFitsMyTempo ; trois témoins).
- Reste de 22 : « Quand des sons sont retirés d'un projet, les passages gardés dans les versions de la chanson ne les réclament plus. » (C18tN4ModelTest#theVersionsAskNoMoreForASoundTakenOut ; témoin #controlWhatStillPlaysStaysInTheVersion : les passages et pads encore jouables restent). Les pads des versions sont nettoyés aussi : même fuite.
- Reste de 74 : « Un nom long ne se coupe plus au milieu d'un caractère ou d'un emoji. » pour le nom d'une piste séparée et celui d'une prise gardée (C18tN4ModelTest#aStemsPadNameIsNeverCutInAnEmoji, C18tN4TakeNameTest). `takeWhole` existait déjà, publique, dans `DefaultNames.kt`.

## Déjà fait

- V1-046, pour les fichiers de ce lot : téléphone couché (640 x 360 dp), police et interface à 1 et 1,3, les champs `audio_name_field`, `new_project_name_field` et `rename_project_field` sont entiers, 87 dp de haut ou plus (C18tN4NameFieldTest#lyingDown…, 5 tests verts d'emblée). Le champ écrasé est celui de la structure (`scene_name_field`, `SessionScreen.kt`), tenté par le lot 45.
- V1-181, `PadLive.kt` : déjà fait par le lot 26 (C18tN4ModelTest#aBuiltInSoundsNameCarriesNoQuotes, vert d'emblée ; C18t26NamesTest#aPacksSoundIsSavedWithoutQuotes).
- V1-235, `ProjectsScreen.kt` : le champ demande déjà le curseur.

## Chemins

chemin: Une fenêtre à deux boutons longs, grande police | test: C18tN4WindowButtonsTest#noButtonLiesOverAnother
chemin: Voix, « Options », « Renommer » | test: C18tN4NameFieldTest#renamingAnAudioTrackPutsTheCursorInTheField
chemin: Nouveau morceau, toucher son nom | test: C18tN4NameFieldTest#namingTheNewSongPutsTheCursorInTheField
chemin: Bibliothèque, guillemets du nom | test: C18tN4QuotesTest#aSeparatedSongsNameHasOnePairOfQuotes
chemin: Bibliothèque, guillemets du nom | test: C18tN4QuotesTest#inEnglishItHasTheEnglishQuotes
chemin: Bibliothèque, guillemets du nom | test: C18tN4QuotesTest#aSoundThatLeavesTheLibraryHasOnePairOfQuotes
chemin: Remix, « Mettre dans mon projet », tempo trop loin | test: C18tN4ImportTempoTest#theChoiceDoesNotSayTheSongFitsMyTempo

## Non pris / en partie

- Point 6, « Y12 » : introuvable dans `docs/audits/ultra` et `docs/decisions` ; seul remix-125 est pris.
- V1-235, `padlive_name_field` (`PadModes.kt`) : volontairement laissé sans curseur (voir décisions).
- Reste de 74, même coupe `take(40)` à remplacer par `takeWhole(40)`, non prise : `LivePads.kt:56` (nom d'un pad live ; fichier du lot, pas nommé par la fiche) et, hors des fichiers du lot, `Remix.kt:288`, `RhythmViewModel.kt:572`, `SoundLibraryViewModel.kt:1655`, `:1707`, `:1721`, `:1725`, `PadSamples.kt:44`, `AudioTracks.kt:158`, `Tracks.kt:60` et `:338`, `Project.kt:583` et `:652`, `Freeze.kt:71`, `ProjectCatalog.kt:93`, `:126`, `:146` (`MAX_NAME`).
- Point 8, « Un onglet touché tout de suite après l'autre ne laisse pas l'ancienne bulle » : non pris. Rien n'est dans `GuidePanel.kt` ; la cause est `GuideBubblePlace` dans `AppRoot.kt` (interdit) : un onglet touché dans les 600 ms devient la page de départ. Lecture du code, non rejoué. Le délai sert à laisser le Guide mener lui-même à la page ; proposition, dans le `LaunchedEffect(targets)` : prendre pour départ la page visée par le Guide, pas celle lue après le délai (lire `val from = here` avant `delay(GUIDE_SETTLE_MS)` ne suffit que si la page du Guide est déjà affichée à ce moment : à prouver par un test).
- Point 8, « Quand un son du Guide ne peut pas être posé, l'appli le dit sur l'écran où je suis, pas seulement dans Rythme. » : non pris, demande `AppRoot.kt`. L'échec va dans `sampleTask` (`SampleTask.Failed`), que seules quelques pages affichent. Ligne voulue dans `GuidePadSheet` d'`AppRoot.kt` : `LaunchedEffect(sampleTask) { (sampleTask as? SampleTask.Failed)?.let { libraryVm.notice(it.message) } }`, avec `val sampleTask by rhythmVm.sampleTask.collectAsStateWithLifecycle()` (`libraryVm.notice` est déjà employé là pour « Un son est encore en train d'être posé »). Non compilée.

## À signaler

- `Project.sampleFiles` ne compte pas les fichiers nommés seulement par une version (`versionSampleFiles`) : un son manquant que seule une version nomme n'est pas repéré, donc pas retiré. Hors des fichiers du lot.
- remix-125, hors des fichiers du lot : `remixStepsUntil` (`Remix.kt`) et `withSongSections` comptent la chanson comme calée même au-delà du double. Dans un projet sans structure, la partie créée est donc trop courte (chanson de 2:00 à 70 BPM, projet à 160 : 0:53) ou trop longue (170 BPM dans 80 : 4:15) ; la fenêtre d'import ne dit plus « autant que la chanson » dans ce cas et annonce la coupure. Mais l'avis d'après, `useSong` (`RhythmViewModel.kt`, « Ta boucle devient un morceau aussi long que la chanson (0:53) »), reste faux. Voulu : `stretchFor` rend 1.0 quand `songBpm / projectBpm !in 0.5..2.0` (`Remix.kt`), à vérifier avec `stretchStems`, qui s'appuie sur ce rapport pour dire « trop loin ». La fenêtre lit la partie que fait `withRemixPlaced` : elle suivra.
- Même cause (`stretchFor` sans borne), projet avec structure et chanson trop lente : la fenêtre annonce la coupure, mais `remixOverrunSteps` (`RemixOverrun.kt`) n'en voit pas : aucun avis ensuite, ni « Allonger le morceau ».
- Fenêtre d'import, « Faire des briques » dans un projet à 3 temps sans structure : la longueur annoncée ne compte pas que `withSongSections` (`SongSections.kt`) fait des briques en mesures du projet, plus courtes que celles de la chanson. Existait avant.
- Fenêtre d'import, chanson trop rapide dans un projet sans structure : rien de faux n'est dit, mais la partie plus longue que la chanson n'est pas annoncée (il faudrait une phrase neuve ; le défaut part avec la borne de `stretchFor`).
- `AppRoot.kt`, après « Mettre dans mon projet » : l'avis « Ton morceau garde son tempo (…) : la chanson s'y cale, sans changer de hauteur. » part aussi quand le tempo est trop loin. Voulu : la même borne de 0,5 à 2 dans sa condition.
- Clavier du téléphone ouvert en paysage : non mesuré, le clavier est factice en test.
- Clés orphelines : aucune de ce lot.

## Preuves

- Rouge avant : 4790d5ec7 ; vert : 392fc904e. Le test des champs de nom et celui des fenêtres ont d'abord été réparés (attente sans fin avec le curseur ; toucher dans l'arrondi du bouton) avant d'être tenus pour rouges.
- Première relecture (sur 392fc904e) : 1 grave, la longueur annoncée à l'import dans un projet sans structure ; réparé, rouge e7f3a7f4d (2 tests), vert 29ffcff4b, puis relecture refaite.
- Captures regardées en entier (jamais commitées), 360 x 780 : fenêtre à deux boutons (police 1, 1,3, 2) et feuille d'import au tempo trop loin (police 1 et 1,3).
- Sur le code final : tests du lot, `ScaledWindowsTest`, `F53ImportNotesTest`, `SongImportScreenshotTest` verts (67 cas joués avec `CountWordsTest`, 2 rouges hérités).
- `garde-transverse.sh` sur le code final : 48 classes, 757 tests, verts. Sa part « langues » est rouge par le seul rouge hérité ci-dessous.
- `:project-model:test` en entier (sur 392fc904e ; le modèle et les textes n'ont pas changé depuis) : 2145 tests, 1 rouge hérité, 1 sauté.

Rouges hérités, aucun ne cite un fichier ou un texte du lot :
- `I18nCatalogTest#noTranslationIsLeftUnused` : 15 clés anglaises (home, rhythm, audio, mixer, record, tuto, padlive, restes, ultra1z1, ultra2z5, tour10mots, c18t_25).
- `CountWordsTest#everyCountHasItsFormsInEveryLanguage` : `plurals.json` (pl, ar…) ; `#aCountedWordGoesThroughThePluralRule` : `PartSheet.kt`, `StemBoardRouter.kt`…
