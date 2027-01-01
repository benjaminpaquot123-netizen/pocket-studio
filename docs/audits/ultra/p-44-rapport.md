# P-44 : rapport (ouvrir un morceau, sons du téléphone, assistant)
Branche `eq/p-44`, base `0d5abb492a592e220abb249ec6e60092e3972fe8`. Dernier code : `2101100be1f40bdbd8ee8dc508e362f3235fe9aa`.
État : 20 points ; 14 tentés, dont 4 partiels ; 3 déjà faits ; 3 non pris.

tests: P44KitNameTest, P44LibraryWordsTest, P44NotKeptTest, P44OpeningTest, P44PadSoundTest
fichiers: app/src/main/java/com/pocketstudio/app/library/LibraryScreen.kt, app/src/main/java/com/pocketstudio/app/library/MySoundLibrary.kt, app/src/main/java/com/pocketstudio/app/rhythm/KitAndPadSheets.kt, app/src/main/java/com/pocketstudio/app/rhythm/ProjectOpening.kt, app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt, app/src/test/java/com/pocketstudio/app/library/P44LibraryWordsTest.kt, app/src/test/java/com/pocketstudio/app/library/P44NotKeptTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18tN10CopieTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P44KitNameTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P44OpeningTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P44PadSoundTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/Project.kt, project-model/src/main/resources/i18n/ar/p_44.json, project-model/src/main/resources/i18n/de/p_44.json, project-model/src/main/resources/i18n/en/p_44.json, project-model/src/main/resources/i18n/es/p_44.json, project-model/src/main/resources/i18n/hi/p_44.json, project-model/src/main/resources/i18n/id/p_44.json, project-model/src/main/resources/i18n/it/p_44.json, project-model/src/main/resources/i18n/ja/p_44.json, project-model/src/main/resources/i18n/ko/p_44.json, project-model/src/main/resources/i18n/nl/p_44.json, project-model/src/main/resources/i18n/pl/p_44.json, project-model/src/main/resources/i18n/pt-BR/p_44.json, project-model/src/main/resources/i18n/tr/p_44.json, project-model/src/main/resources/i18n/zh-CN/p_44.json, project-model/src/test/kotlin/com/pocketstudio/model/P44FillTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/P44OldInstrumentTest.kt
Tests du modèle, à part : `P44FillTest`, `P44OldInstrumentTest`.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| S-02-3 | « Une sauvegarde rate, puis je normalise la prise : à la réouverture, je ne la retrouve pas en double. » | tenté |
| S-76-2 | « J'ouvre un projet à qui il manque des sons et une prise : l'appli me dit les deux, et rien de plus que ce qui manque. » | tenté |
| S-81-6 | « Quand un message est déjà affiché, l'appli me dit quand même sur quelle piste sont mes pads live. » | partiel : vrai à l'ouverture d'un morceau ; à la fin d'une prise Live, non (voir plus bas) |
| S-n10-5 | « Un son non chargé faute de mémoire n'est pas dit illisible. » | tenté |
| S-59-1 | « Je change les accords : un crash ou un roulement partagé par deux parties suit dans les deux. » | non pris : la cause est dans `ChordTrack.kt`, hors de la fiche |
| S-59-2 | « Je décoche puis recoche une partie de l'assistant : ma « Basse 2 » en tierces ou à l'octave, et une mesure que j'ai changée à la main, restent comme je les ai laissées. » | non pris : même fichier |
| S-59-3 | « Quand je change de style ou d'accords avec l'assistant, la 303, la mélodie, la 808 et la basse faites à la main suivent les accords, ou l'appli dit qu'elle n'y touche pas. » | non pris : même fichier |
| S-68-2 | « « Depuis ma prise » reprend aussi ce que la partie jouait d'une autre scène. » | déjà fait, preuve : `C18t83DepuisPriseTest#fromMyTakeFindsTheVoiceLaunchedOverAnotherScene`, ancien test, vert |
| S-82-5 | « Dans un vieux projet, l'instrument que je vois est celui qui sonne et prend de la place. » | tenté (un son échantillonné caché reste écrit dans le morceau, sans être chargé) |
| S-n12-2 | « « Remplir » va jusqu'au bout de la partie, même après l'avoir raccourcie. » | tenté |
| S-n4-3 | « Un son manquant que seule une version gardée nomme est signalé comme les autres. » | partiel : à l'ouverture, oui ; à l'import d'un fichier de morceau, non |
| S-n9-2 | « Le nom de mon kit se lit en entier sur sa puce et sur ses pads. » | partiel : un nom de plus de 23 signes est encore coupé sur les pads |
| S-n9-4 | « Mon fichier « Low tom » ne coche pas la tuile « Tom grave » de l'appli. » | partiel : dans la fiche du pad, oui ; dans la bibliothèque, non |
| S-n3-4 | « Je ferme la bibliothèque juste quand un message d'erreur arrive, ou l'appli est tuée juste après : je le lis une fois, ni zéro ni deux. » | tenté (limite plus bas) |
| N-06-1 | « Un changement de ma bibliothèque ne s'enregistre pas alors que j'ai déjà quitté l'écran : l'appli me le dit tout de suite. » | tenté |
| N-n10-1 | « J'ouvre un morceau repris de sa copie où il manque un son et une ancienne prise : les deux me sont dits. » | tenté |
| N-02-2 | « L'appli me rend ma dernière prise à l'ouverture : le message dit où elle est vraiment, sur sa piste ou dans « Prises ». » | tenté |
| N-02-4 | « Rien à l'écran : l'appli fermée entre l'écriture du son recousu et la sauvegarde ne laisse pas un fichier son en trop. » | tenté |
| S-02-4 | « J'ouvre un morceau avec une prise en attente sur une piste de huit prises : l'appli me dit si la plus ancienne s'en va. » | déjà fait, preuve : `P44OpeningTest#theOldestTakePushedOutIsNamed`, vert d'emblée |
| S-20-2 | « Un son de pad est illisible à la réouverture d'une prise : l'appli me le dit. » | déjà fait, preuve : `P44OpeningTest#aPadThatCannotBeReadIsSaid`, vert d'emblée |

corrige: S-02-3 | gravité: mineur
corrige: S-76-2 | gravité: mineur
corrige: S-81-6 | gravité: mineur
corrige: S-n10-5 | gravité: mineur
corrige: S-82-5 | gravité: mineur
corrige: S-n12-2 | gravité: mineur
corrige: S-n4-3 | gravité: mineur
corrige: S-n9-2 | gravité: mineur
corrige: S-n9-4 | gravité: mineur
corrige: S-n3-4 | gravité: mineur
corrige: N-06-1 | gravité: mineur
corrige: N-n10-1 | gravité: mineur
corrige: N-02-2 | gravité: mineur
corrige: N-02-4 | gravité: mineur

## Chemins
chemin: Morceaux, ouvrir un morceau | test: P44OpeningTest#aTakeNormalisedAfterASaveThatFailedIsThereOnce
chemin: Sons, puce du kit | test: P44KitNameTest#theNameOfMyKitIsWholeOnItsChip
chemin: Sons, fiche d'un pad | test: P44PadSoundTest#myFileNamedLikeTheTranslationTicksNothing
chemin: Bibliothèque de sons | test: P44LibraryWordsTest#closedJustAsTheWordsComeTheyAreSaidNextTime
chemin: Toute l'appli, bibliothèque quittée | test: P44NotKeptTest#aChangeNotKeptIsSaidOutOfTheLibrary

## Rouge puis vert
- `ec61cb9237` rouge: S-02-3 a take normalised after a save that failed is there once (P44OpeningTest#aTakeNormalisedAfterASaveThatFailedIsThereOnce)
- `f3c073f74e` rouge: N-02-2 the take given back is said where it is (P44OpeningTest#theTakeKeptInPrisesIsSaidThere)
- `a3a7edc8b3` rouge: N-02-4 a joined sound left by an opening cut short is not left over (P44OpeningTest#aJoinedSoundLeftByAnOpeningCutShortIsNotLeftOver)
- `7501594767` rouge: S-76-2 and N-n10-1 a song back from its copy says the sound and the old take missing (P44OpeningTest#aSoundAndAnOldTakeMissingAreBothSaid)
- `0413b0f004` rouge: S-n4-3 a sound only a kept version names is said missing too (P44OpeningTest#aSoundOnlyAKeptVersionNamesIsSaidToo)
- `5cfbb22bcd` rouge: S-81-6 the track of the live pads is said beside the other words (P44OpeningTest#theTrackOfTheLivePadsIsSaidBesideTheOtherWords)
- `3ae38e5242` rouge: S-n10-5 a pad too big for the memory is not said unreadable (P44OpeningTest#aPadTooBigForTheMemoryIsNotSaidUnreadable)
- `bedadbf695` rouge: S-n12-2 « Remplir » goes to the end of a part made shorter (P44FillTest#fillReachesTheEndOfAPartMadeShorter)
- `fb50e6bef8` test: S-02-4 and S-20-2 were already said at the opening (P44OpeningTest#theOldestTakePushedOutIsNamed, #aPadThatCannotBeReadIsSaid)
- `73bf23467d` vert: S-02-3 a take normalised after a save that failed is there once (P44OpeningTest#aTakeNormalisedAfterASaveThatFailedIsThereOnce)
- `b5b1f8bb67` vert: N-02-2 the take given back is said where it is (P44OpeningTest#theTakeKeptInPrisesIsSaidThere)
- `10b4bfc3f3` vert: N-02-4 a joined sound left by an opening cut short is not left over (P44OpeningTest#aJoinedSoundLeftByAnOpeningCutShortIsNotLeftOver)
- `8cc94bff79` vert: S-76-2 and N-n10-1 a song back from its copy says the sound and the old take missing (P44OpeningTest#aSoundAndAnOldTakeMissingAreBothSaid)
- `2a32181f61` vert: S-n4-3 a sound only a kept version names is said missing too (P44OpeningTest#aSoundOnlyAKeptVersionNamesIsSaidToo)
- `6125c5f531` vert: S-81-6 the track of the live pads is said beside the other words (P44OpeningTest#theTrackOfTheLivePadsIsSaidBesideTheOtherWords)
- `f38aa9f7f0` vert: S-n10-5 a pad too big for the memory is not said unreadable (P44OpeningTest#aPadTooBigForTheMemoryIsNotSaidUnreadable)
- `94a793f347` vert: S-n12-2 « Remplir » goes to the end of a part made shorter (P44FillTest#fillReachesTheEndOfAPartMadeShorter)
- `b401e2842a` rouge: S-82-5 an old song lets go of the instrument hidden under the one seen (P44OldInstrumentTest#theInstrumentSeenIsTheOnlyOneThatTakesRoom)
- `b319a4e358` rouge: S-n9-2 the name of my kit is whole on its chip (P44KitNameTest#theNameOfMyKitIsWholeOnItsChip)
- `752b3f4ef7` rouge: S-n9-4 my file named like a translated sound ticks no tile of the app (P44PadSoundTest#myFileNamedLikeTheTranslationTicksNothing)
- `2b4c801b56` rouge: S-n3-4 words of the library are said once, not zero times nor twice (P44LibraryWordsTest#closedJustAsTheWordsComeTheyAreSaidNextTime)
- `f350a40ba4` rouge: N-06-1 a library change not kept is said once the library is left (P44NotKeptTest#aChangeNotKeptIsSaidOutOfTheLibrary)
- `a47542397b` vert: S-82-5 an old song lets go of the instrument hidden under the one seen (P44OldInstrumentTest#theInstrumentSeenIsTheOnlyOneThatTakesRoom)
- `98943b9aa6` vert: S-n9-2 the name of my kit is whole on its chip (P44KitNameTest#theNameOfMyKitIsWholeOnItsChip)
- `acd785288e` vert: S-n9-4 my file named like a translated sound ticks no tile of the app (P44PadSoundTest#myFileNamedLikeTheTranslationTicksNothing)
- `b55f0db478` vert: S-n3-4 words of the library are said once, not zero times nor twice (P44LibraryWordsTest#closedJustAsTheWordsComeTheyAreSaidNextTime)
- `bf0a9ea5c5` vert: N-06-1 a library change not kept is said once the library is left (P44NotKeptTest#aChangeNotKeptIsSaidOutOfTheLibrary)
- `fcd4e1dc53` docs: P-44 decisions
- `a10080fe17` docs: red seen for the thirteen greens of P-44
- `ddf0d587a9` rouge: S-82-5 a track frozen before its solo stays up to date (P44OldInstrumentTest#aTrackFrozenBeforeItsSoloIsStillUpToDate)
- `8d45dcf169` rouge: S-n3-4 a new change not kept is not taken for the one read (P44LibraryWordsTest#aNewChangeNotKeptIsNotTakenForTheOneRead)
- `35b20cb885` rouge: N-06-1 a second change not kept is not written twice (P44NotKeptTest#aSecondChangeNotKeptIsNotWrittenTwice)
- `363ccdc79d` vert: S-82-5 a track frozen before its solo stays up to date (P44OldInstrumentTest#aTrackFrozenBeforeItsSoloIsStillUpToDate)
- `b569338625` vert: S-n3-4 a new change not kept is not taken for the one read (P44LibraryWordsTest#aNewChangeNotKeptIsNotTakenForTheOneRead)
- `2101100be1` vert: N-06-1 a second change not kept is not written twice (P44NotKeptTest#aSecondChangeNotKeptIsNotWrittenTwice)
- `df18446315` docs: P-44 decisions, the joined sound in its own words
- `8439a6bc40` docs: red seen for the three last greens of P-44

Preuves des rouges : `docs/audits/ultra/rouges-constates/<sha du vert>/`, une par vert (16), chacun rejoué sur son parent. Pour les quatre premiers, `C18tN10CopieTest.kt` a été remis à sa version de la base, seulement pour compiler.
Découpage imparfait : `b55f0db478` (S-n3-4) contient aussi le compteur d'écran ouvert de N-06-1 (`screenOn`) ; `bf0a9ea5c5` porte le reste. Un amend est interdit.

## Ancien test changé
`C18tN10CopieTest#control_theSoundPlayingMissingIsSaidAsBefore` : il voulait que l'ancienne prise absente soit tue quand un son manque. La phrase qui le remplace : N-n10-1, « les deux me sont dits ».

## Points laissés, avec la ligne voulue
- **S-59-1** (`ChordTrack.kt`, `withChordsOf`, l. 493-511) : `copies.add(copy)` ne laisse une copie suivre que la première scène qui la joue. Voulu : quand les scènes qui la partagent changent pour des accords différents, une copie par scène, et la partie du morceau pointe vers la sienne.
- **S-59-2** (`ChordTrack.kt`, `doublingAgain`, l. 168-197) : la doublure est réécrite d'un seul bloc. Voulu, l. 192-196 : garder l'écart de chaque mesure et la réécrire avec cet écart, au lieu de `double(it)`.
- **S-59-3** (`ChordTrack.kt`, `onChords` l. 218-242, `acidOnChords` l. 243-259, `follows808` l. 330) : une ligne trop loin des accords est laissée sans un mot. Voulu : `withChordsOf` rend la liste des pistes laissées, et `RvmChordTrial.kt:148` la dit.
- **S-81-6** (`RvmPerformancePads.kt`, vers l. 139, hors de la fiche) : `val said = on?.let { tr("Les pads live de ta prise sont sur la piste audio « %s ».", it) }`, puis `lose(said)` si `lost != null`.
- **S-n4-3** (`ProjectCatalog.kt:436`, hors de la fiche) : `val missing = (read.sampleFiles + read.versionSampleFiles).filterNot { … }.toSet() + read.takesNotIn(dir)`.
- **S-n9-2** (`DefaultNames.kt:121` et `:127`, hors de la fiche) : agrandir `KIT_ROOM` dans `kitPad`, avec la limite de 40 signes d'un nom de son.
- **S-n9-4** (`AppRootLibrary.kt`, vers l. 194, interdit) : passer à la bibliothèque `libProject.drums.lanes[lane].sample?.name`, le nom gardé, et comparer celui-là dans `LibraryScreen.kt`.

## À savoir
- S-n9-2 : un nom de 18 lettres juste qui n'est le nom d'aucun kit du téléphone est encore lu comme coupé : les vieux morceaux les coupaient là.
- S-n3-4 : « Ce changement n'a pas pu être gardé » n'est qu'en mémoire. Si l'appli est tuée avant qu'il s'affiche, il est perdu : le téléphone n'a justement pas pu écrire.
- S-n3-4 (relecture) : deux échecs de suite sans réussite entre eux, le premier lu et le second juste avant la fermeture : le second n'est pas redit, la même phrase était encore à l'écran. Et si, disque lent, une réussite et un échec tombent dans la même image, la phrase déjà lue peut être redite une fois. Rien n'est perdu.
- S-n4-3 (relecture) : pour un son que seule une version gardée nomme, le message dit « Choisis-le à nouveau » alors qu'aucun pad du morceau ouvert n'est vide : il faut d'abord reprendre cette version.

## Captures regardées en entier (jamais commitées)
Écran Sons, 360 dp, texte normal, à 130 % et à 200 % : « Kit : Ma batterie de rue » en entier aux deux premières tailles. À 200 %, la puce est sous le Guide, à faire défiler, comme avant le lot. Message « Ce changement n'a pas pu être gardé… » lisible au-dessus du Guide, à 100 % et à 130 %.

## Vérifications de fin
Jouées sur `8439a6bc40` (dernier code `2101100be1`, le reste n'est que texte et preuves) :
- `:project-model:test` entier : 2709 tests, 0 rouge.
- Les 248 noms de classes voisines de l'appli (P44 comprises) : 7269 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh` : 48 classes, 757 tests, vert.
- `scripts/bench/selftest.sh` : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés par le banc lui-même (aucun par ce lot).
- CI du paquet : pas encore passée, elle appartient au chef.
