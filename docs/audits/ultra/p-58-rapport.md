# P-58 : rapport (noms donnés par l'appli, barres, volets)
Branche `eq/p-58`, base `c9d7cb613453f79c805df867be5529ade65857cd`. Dernier code : `bb2dff5166febd32b40ae420bebd78ef4806a4f9`.
État : 21 points ; 17 tentés, dont 3 partiels ; 3 déjà faits ; 1 non pris.

tests: P58DownloadTest, P58FirstOpeningTest, P58FoldTitleTest, P58HomeTest, P58SoundBrowserTest, P58WordsTest
fichiers: app/src/main/java/com/pocketstudio/app/download/VerifiedDownload.kt, app/src/main/java/com/pocketstudio/app/onboarding/LaunchChoice.kt, app/src/main/java/com/pocketstudio/app/sounds/SoundBrowser.kt, app/src/main/java/com/pocketstudio/app/ui/AppSpaces.kt, project-model/src/main/kotlin/com/pocketstudio/model/DefaultNames.kt, project-model/src/main/kotlin/com/pocketstudio/model/Tracks.kt, project-model/src/main/resources/i18n/ar/mysounds.json, project-model/src/main/resources/i18n/ar/p_58.json, project-model/src/main/resources/i18n/de/mysounds.json, project-model/src/main/resources/i18n/de/p_58.json, project-model/src/main/resources/i18n/en/mysounds.json, project-model/src/main/resources/i18n/en/p_58.json, project-model/src/main/resources/i18n/es/mysounds.json, project-model/src/main/resources/i18n/es/p_58.json, project-model/src/main/resources/i18n/hi/mysounds.json, project-model/src/main/resources/i18n/hi/p_58.json, project-model/src/main/resources/i18n/id/mysounds.json, project-model/src/main/resources/i18n/id/p_58.json, project-model/src/main/resources/i18n/it/mysounds.json, project-model/src/main/resources/i18n/it/p_58.json, project-model/src/main/resources/i18n/ja/mysounds.json, project-model/src/main/resources/i18n/ja/p_58.json, project-model/src/main/resources/i18n/ko/mysounds.json, project-model/src/main/resources/i18n/ko/p_58.json, project-model/src/main/resources/i18n/nl/mysounds.json, project-model/src/main/resources/i18n/nl/p_58.json, project-model/src/main/resources/i18n/pl/mysounds.json, project-model/src/main/resources/i18n/pl/p_58.json, project-model/src/main/resources/i18n/pt-BR/mysounds.json, project-model/src/main/resources/i18n/pt-BR/p_58.json, project-model/src/main/resources/i18n/tr/mysounds.json, project-model/src/main/resources/i18n/tr/p_58.json, project-model/src/main/resources/i18n/zh-CN/mysounds.json, project-model/src/main/resources/i18n/zh-CN/p_58.json, ui-components/src/main/java/com/pocketstudio/ui/Components.kt, app/src/test/java/com/pocketstudio/app/C18tN9NamesTest.kt, app/src/test/java/com/pocketstudio/app/RepApprootPresetStarsTest.kt, app/src/test/java/com/pocketstudio/app/download/P58DownloadTest.kt, app/src/test/java/com/pocketstudio/app/onboarding/P58FirstOpeningTest.kt, app/src/test/java/com/pocketstudio/app/onboarding/P58HomeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t65KitTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t66KitNameTest.kt, app/src/test/java/com/pocketstudio/app/sounds/P58SoundBrowserTest.kt, app/src/test/java/com/pocketstudio/app/ui/P58FoldTitleTest.kt, app/src/test/java/com/pocketstudio/app/ui/P58WordsTest.kt, app/src/test/java/com/pocketstudio/app/ui/RepMotsWholeWordsTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t66DefaultNamesTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/P58NamesTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/P58TracksTest.kt
Tests du modèle, à part : `P58NamesTest`, `P58TracksTest`.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| S-66-4 | « Les noms donnés par l'appli (« Sélection Reggaeton », « Reste 1 ») s'affichent dans ma langue. » | tenté |
| S-66-5 | « Un son que j'ai nommé moi-même « Snare (pad 9) » garde son nom dans toutes les langues. » | tenté |
| S-66-7 | « En hindi, un nom raccourci garde sa dernière voyelle. » | déjà fait, preuve : `P58NamesTest#aHindiNameKeepsItsLastVowel`, vert d'emblée, et `P05NamesTest` |
| S-76-5 | « Je change de langue : un son déjà posé sur une piste s'affiche dans la nouvelle. » | partiel : au-delà de 23 lettres sur une piste, la marque se perd encore |
| S-82-6 | « La première ouverture de la bibliothèque ne fige pas l'écran. » | tenté |
| S-90-4 | « Une piste d'un vieux projet nommée par l'appli dans une autre langue s'affiche dans la mienne. » | tenté |
| S-assistant-1 | « J'appelle ma piste « Loop » ou « Double » : son nom s'affiche comme je l'ai écrit. » | tenté |
| S-t17sons-3 | « Un ancien morceau ouvert en anglais montre les noms de ses pads en anglais. » | partiel : un seul mot étranger (« Snare + ») ne bouge pas, il peut être de l'utilisateur |
| S-73-4 | « Quand je supprime une piste, la ligne du Guide qui n'en parlait que pour ses silences s'en va de l'historique. » | tenté |
| S-90-3 | « Je reviens à une version gardée du morceau : la piste copiée se tait là où l'original se tait. » | tenté |
| S-30-2 | « Deux téléchargements du même modèle partent ensemble : le fichier obtenu est bon. » | tenté |
| S-89-3 | « Le bouton pour regarder un ancien son avec ses effets dit ce qu'il fait, pas « Déjà dans tes favoris ». » | tenté (le message qui suit la touche n'a pas changé, voir plus bas) |
| S-n7-5 | « Je déplace la lecture au milieu d'une mesure : la barre du haut dit aussi le temps. » | non pris : la cause est dans `PlayStrip.kt` et `RvmPlayedPart.kt`, hors de la fiche |
| S-accueil-2 | « Je reviens à l'accueil après un arrêt de l'appli ou un changement de projet dans Pad Live : la page est à la même hauteur. » | tenté (un reste mineur, voir plus bas) |
| S-mots-1 | « Japonais et chinois à 130 % : le titre du volet des pas n'est pas coupé. » | tenté |
| S-planche-1 | « Le Guide écrit le vrai chemin des sons du mode où je suis. » | déjà fait, preuve : `P58WordsTest#theGuideWritesThePathOfTheMode`, vert d'emblée |
| S-retour-1 | « Le bouton « ← » dit où il me ramène vraiment (Mix, Rythme, Synthé, Envoyer, Timeline). » | tenté |
| N-tuto4-2 | « Page Live, musique arrêtée : « départ » nomme la partie que ▶ de cette page va jouer. » | déjà fait, preuve : `P58WordsTest#theLivePageNamesThePartItsButtonPlays`, vert d'emblée |
| N-approot-2 | « J'étoile un son tout fait puis je le garde : il n'est qu'une fois dans « Favoris ». » | tenté |
| S-70-1 | « En 3/4 ou en 2/4, j'ajoute ma première piste : sa boucle fait la longueur de la partie, pas 16 pas. » | tenté |
| S-n9-2 | « Le nom de mon kit se lit en entier sur sa puce et sur ses pads. » | partiel : les pads live et les pistes audio gardent 40 lettres au plus, et la tuile d'un ancien kit n'est plus cochée |

corrige: S-66-4 | gravité: mineur
corrige: S-66-5 | gravité: mineur
corrige: S-76-5 | gravité: mineur
corrige: S-82-6 | gravité: mineur
corrige: S-90-4 | gravité: mineur
corrige: S-assistant-1 | gravité: mineur
corrige: S-t17sons-3 | gravité: mineur
corrige: S-73-4 | gravité: mineur
corrige: S-90-3 | gravité: mineur
corrige: S-30-2 | gravité: mineur
corrige: S-89-3 | gravité: mineur
corrige: S-accueil-2 | gravité: mineur
corrige: S-mots-1 | gravité: mineur
corrige: S-retour-1 | gravité: mineur
corrige: N-approot-2 | gravité: mineur
corrige: S-70-1 | gravité: mineur
corrige: S-n9-2 | gravité: mineur

## Chemins
chemin: Bibliothèque, première ouverture | test: P58FirstOpeningTest#theNamesAreBuiltBeforeTheLibraryOpens
chemin: Téléchargements | test: P58DownloadTest#twoDownloadsOfOneFileBothEndWithTheRightFile
chemin: Accueil | test: P58HomeTest#backFromPadLiveTheHomeIsWhereItWasLeft
chemin: Synthé, sons et « Favoris » | test: P58SoundBrowserTest#aStarredSoundThenKeptIsOnceInFavoris
chemin: Barre du haut, « ← » | test: P58WordsTest#theWayBackNamesItsScreen
chemin: Rythme, volet des pas | test: P58FoldTitleTest#theStepsTitleIsWholeWithThePhonesLargeFont

## Rouge puis vert
- `711d9459f8` rouge: a Guide line only about a deleted track's silences goes (S-73-4, P58TracksTest#aLineOnlyAboutTheDeletedTracksSilencesGoes)
- `f73bb79a1a` vert: a Guide line only about a deleted track's silences goes (S-73-4, P58TracksTest#aLineOnlyAboutTheDeletedTracksSilencesGoes)
- `2b70ac4c87` rouge: a copied track is silent like its model in the versions kept (S-90-3, P58TracksTest#theCopyIsSilentWhereItsModelIsInAVersionKept)
- `2c1ff93481` vert: a copied track is silent like its model in the versions kept (S-90-3, P58TracksTest#theCopyIsSilentWhereItsModelIsInAVersionKept)
- `2231a74911` rouge: the first track added is as long as the part (S-70-1, P58TracksTest#theFirstTrackAddedIsAsLongAsThePart)
- `fe64aa0123` vert: the first track added is as long as the part (S-70-1, P58TracksTest#theFirstTrackAddedIsAsLongAsThePart)
- `c0e9de0ebc` rouge: the rest of a song and a cut pack name follow the language (S-66-4, P58NamesTest#theRestOfASongIsSaidInTheLanguage)
- `f294866218` vert: the rest of a song and a cut pack name follow the language (S-66-4, P58NamesTest#theRestOfASongIsSaidInTheLanguage)
- `6a34a5a075` rouge: a numbered sound the user named keeps its name (S-66-5, P58NamesTest#aSoundTheUserNamedKeepsItsNameInEveryLanguage)
- `519eccbcd7` vert: a numbered sound the user named keeps its name (S-66-5, P58NamesTest#aSoundTheUserNamedKeepsItsNameInEveryLanguage)
- `b93f0d588c` rouge: a library sound on a track follows the language (S-76-5, P58NamesTest#aSoundOnATrackFollowsTheLanguage)
- `53c3290f26` vert: a library sound on a track follows the language (S-76-5, P58NamesTest#aSoundOnATrackFollowsTheLanguage)
- `6dc817c2f5` rouge: a track saved under a translated name follows the language (S-90-4, P58NamesTest#aTrackNamedByTheAppInAnotherLanguageIsSaidInMine)
- `d3183386e1` vert: a track saved under a translated name follows the language (S-90-4, P58NamesTest#aTrackNamedByTheAppInAnotherLanguageIsSaidInMine)
- `f8e4de4ece` rouge: a track called Loop or Double keeps its name (S-assistant-1, P58NamesTest#aTrackTheUserCallsLoopStaysLoop)
- `cfa3d1bf4a` vert: a track called Loop or Double keeps its name (S-assistant-1, P58NamesTest#aTrackTheUserCallsLoopStaysLoop)
- `aca34fb5c9` rouge: the layer of an old song follows the language (S-t17sons-3, P58NamesTest#anOldSongsLayerIsSaidInTheLanguage)
- `6020142c34` vert: the layer of an old song follows the language (S-t17sons-3, P58NamesTest#anOldSongsLayerIsSaidInTheLanguage)
- `5913cbc158` rouge: the kit's name is whole on its chip and its pads (S-n9-2, P58NamesTest#aKitsNameIsWholeOnEveryPad)
- `f126466dc7` vert: the kit's name is whole on its chip and its pads (S-n9-2, P58NamesTest#aKitsNameIsWholeOnEveryPad)
- `c5e36d32e7` rouge: the library's first opening does not freeze the screen (S-82-6, P58FirstOpeningTest#theNamesAreBuiltBeforeTheLibraryOpens)
- `de2e4a7ac2` vert: the library's first opening does not freeze the screen (S-82-6, P58FirstOpeningTest#theNamesAreBuiltBeforeTheLibraryOpens)
- `d9deccc406` rouge: two downloads of one file end with the right file (S-30-2, P58DownloadTest#twoDownloadsOfOneFileBothEndWithTheRightFile)
- `8585ad5efe` vert: two downloads of one file end with the right file (S-30-2, P58DownloadTest#twoDownloadsOfOneFileBothEndWithTheRightFile)
- `f15ab60e8d` rouge: the home comes back at the height it was left (S-accueil-2, P58HomeTest#backAfterTheAppWasEndedTheHomeIsWhereItWasLeft)
- `7a92c67497` vert: the home comes back at the height it was left (S-accueil-2, P58HomeTest#backAfterTheAppWasEndedTheHomeIsWhereItWasLeft)
- `8234be183e` rouge: a starred sound then kept is once in Favoris (N-approot-2, P58SoundBrowserTest#aStarredSoundThenKeptIsOnceInFavoris)
- `b79c1c389a` vert: a starred sound then kept is once in Favoris (N-approot-2, P58SoundBrowserTest#aStarredSoundThenKeptIsOnceInFavoris)
- `d9c0dd1643` rouge: an old sound's button says what it does (S-89-3, P58SoundBrowserTest#anOldSoundsButtonSaysWhatItDoes)
- `686dd314a7` vert: an old sound's button says what it does (S-89-3, P58SoundBrowserTest#anOldSoundsButtonSaysWhatItDoes)
- `1d58a9c7a5` rouge: the way back names its screen (S-retour-1, P58WordsTest#theWayBackNamesItsScreen)
- `2e2d446738` vert: the way back names its screen (S-retour-1, P58WordsTest#theWayBackNamesItsScreen)
- `165cfe8c59` rouge: the steps' title is not cut in Japanese and Chinese at 130 % (S-mots-1, P58FoldTitleTest#theStepsTitleIsWholeWithThePhonesLargeFont)
- `d0d7128f7e` vert: the steps' title is not cut in Japanese and Chinese at 130 % (S-mots-1, P58FoldTitleTest#theStepsTitleIsWholeWithThePhonesLargeFont)
- `0b61895904` docs: red seen for the 17 greens of P-58, and its decisions
- `169f3b6b6d` docs: P-58 report
- `e59c48af4a` rouge: a copied track gets no curve of an effect replaced since (S-90-3, P58TracksTest#theCopyKeepsNoCurveOfAnEffectReplacedSince)
- `7a061da8bb` vert: a copied track gets no curve of an effect replaced since (S-90-3, P58TracksTest#theCopyKeepsNoCurveOfAnEffectReplacedSince)
- `f5c51a33ee` rouge: a song opened from My projects leaves no height to the home (S-accueil-2, P58HomeTest#aSongOpenedFromMyProjectsLeavesNoHeight)
- `16d8a63f62` vert: a song opened from My projects leaves no height to the home (S-accueil-2, P58HomeTest#aSongOpenedFromMyProjectsLeavesNoHeight)
- `a181283c11` rouge: a starred sound kept with effects stays in Favoris (N-approot-2, P58SoundBrowserTest#aStarredSoundKeptWithEffectsStaysInFavoris)
- `b9e0c05965` vert: a starred sound kept with effects stays in Favoris (N-approot-2, P58SoundBrowserTest#aStarredSoundKeptWithEffectsStaysInFavoris)
- `6b6ba8a837` docs: red seen for 3 more greens of P-58, decisions corrected
- `9d14682711` rouge: the starred sound is back when its kept one is replaced (N-approot-2, P58SoundBrowserTest#aKeptSoundReplacedWithEffectsGivesTheStarredOneBack)
- `e095cd0d57` vert: the starred sound is back when its kept one is replaced (N-approot-2, P58SoundBrowserTest#aKeptSoundReplacedWithEffectsGivesTheStarredOneBack)
- `39a4d5ed2d` docs: red seen for the last green of P-58, decisions
- `05fb2ec3b9` test: the kit's name rules tried on names longer than the new room (S-n9-2)
- `536775b358` test: a kit name saved ended at eighteen signs is not cut again (S-n9-2)
- `8a67e6b0aa` rouge: a starred sound of another list shows its own name (N-approot-2, P58SoundBrowserTest#theStarredSoundOfAnotherListHasItsOwnName)
- `c9e305a098` vert: a starred sound of another list shows its own name (N-approot-2, P58SoundBrowserTest#theStarredSoundOfAnotherListHasItsOwnName)
- `d13b1aeae5` docs: red seen for the last green of P-58, decisions
- `8ea22653aa` docs: P-58 decision on an older kit's tile
- `4f2193925e` docs: P-58 report
- `bb2dff5166` docs: the comment on a numbered rest says tracks too (S-66-4)
- `4e11034834` docs: P-58 report, the red of S-76-5 named as it was seen

Preuves des rouges : `docs/audits/ultra/rouges-constates/<sha du vert>/`, une par vert (22), chacun rejoué sur son parent : la classe entière du test, ou toutes les classes P58 du module pour `16d8a63f62`, `7a061da8bb`, `b9e0c05965`, `c9e305a098` et `e095cd0d57`. Le rouge écrit en clair est celui du défaut du commit. **Une exception de nom, S-76-5** : les sujets `b93f0d588c` / `53c3290f26` citent `P58NamesTest#aSoundOnATrackFollowsTheLanguage`, qui était déjà verte avant la correction ; le rouge constaté est celui de sa voisine, `P58NamesTest#aPacksSoundOnATrackFollowsTheLanguage` (même défaut, même commit). **Neuf `vert.xml`** (`f73bb79a1a`, `2c1ff93481`, `f294866218`, `519eccbcd7`, `53c3290f26`, `d3183386e1`, `cfa3d1bf4a`, `6020142c34`, `b79c1c389a`) montrent un autre rouge : ils ont été joués avec la correction du commit et, déjà ajouté dans la même classe, le test du défaut suivant, pas encore commité. Ils ne viennent donc pas de l'arbre exact du commit vert ; la méthode de leur défaut y est verte.

## Ancien test changé
- `C18t66DefaultNamesTest` : « Snare (pad 9) » et « 클랩 (pad 9) » quittent la liste des noms traduits. Phrase qui les remplace : S-66-5, « Un son que j'ai nommé moi-même « Snare (pad 9) » garde son nom dans toutes les langues. » « Reste 1 » quitte la liste des noms jamais traduits : S-66-4, « Les noms donnés par l'appli (« Sélection Reggaeton », « Reste 1 ») s'affichent dans ma langue. »
- `C18tN9NamesTest#aKitNameTooLongEndsOnceAfterAWord` et `C18t66KitNameTest` : le nom d'un kit a plus de place. Phrase : S-n9-2, « Le nom de mon kit se lit en entier sur sa puce et sur ses pads. »
- `C18t65KitTest` : mêmes règles de coupe, essayées sur des noms de plus de 43 lettres, et un test de plus : « Un kit au nom vraiment long » se lit en entier. Un nom enregistré avec l'ancienne place, fini par « … », a aussi son test. Même phrase. Trouvé rouge seulement au dernier tour complet : il manquait à mes listes de classes.
- `RepApprootPresetStarsTest#theKeptAndTheStarredShareOneFolder` : il étoilait et gardait le même son et l'attendait deux fois. Il garde maintenant un autre son. Phrase : N-approot-2, « J'étoile un son tout fait puis je le garde : il n'est qu'une fois dans « Favoris ». »
- `RepMotsWholeWordsTest` : l'exception du titre du volet des pas est retirée, le test est plus sévère. Phrase : S-mots-1, « Japonais et chinois à 130 % : le titre du volet des pas n'est pas coupé. »

## Points laissés, avec la ligne voulue
- **S-n7-5** (`ui/PlayStrip.kt` et `rhythm/RvmPlayedPart.kt`, hors de la fiche) : `beat: Int? = null` dans `PlayPosition` ; `BarsFitting(pos.bar, pos.bars, pos.beat, color)` dans `PlayStrip.kt` (l. 415, 476, 487, 489) ; dans `RvmPlayedPart.kt`, un flux du temps à côté de `playBar` (`pollPositionBody` l. 105, `barNow` l. 113, où le reste de la division est perdu) ; puis `stripPosition` de `UnderTopBar.kt` (l. 136) le passe.
- **S-t17sons-3, à la source** (`SoundLibraryViewModel.kt`, l. 1782, hors de la fiche) : il enregistre encore le nom traduit suivi de « + ». Voulu : enregistrer le nom français, que `DefaultNames.shown` traduit. Un seul mot étranger (« Snare + ») ne bouge pas : il peut être de l'utilisateur.
- **S-89-3, le message après la touche** (`RvmKeptSounds.kt`, l. 62 et 71, hors de la fiche) : il dit encore « Ce son est déjà dans tes favoris ». Voulu, quand `markedDry` vient d’écrire : dire que le son est gardé sans effets.
- **S-n9-2, pads live, pistes audio et couches** (`LivePads.kt` l. 58, `AudioTracks.kt` l. 177, `Project.kt` l. 766, hors de la fiche) : leur limite est de 40 signes. Depuis ce lot, un nom « kit · pad » peut aller jusqu'à 60. Au-delà de 40, il y est coupé net : le nom du pad est amputé et ne se traduit plus. Avant ce lot, c'est le nom du kit qui était raccourci. Voulu : `DefaultNames.fitted(name, 40)` à ces trois endroits, ou la limite à 60 comme `PadSample.MAX_NAME`.
- **S-n9-2, la tuile d'un ancien kit** (`KitAndPadSheets.kt`, l. 194, hors de la fiche ; régression mineure due à ce lot) : un de mes kits de plus de 23 lettres, posé avant ce lot, garde son nom raccourci dans le morceau. Sa puce se lit comme avant, mais sa tuile dans « Kit ▾ » n'est plus cochée, jusqu'à ce que je le repose. Voulu, un repli à part après ce `singleOrNull`, pour ne décocher aucune autre tuile : `?: kits.singleOrNull { current.endsWith("…") && it.name.startsWith(current.removeSuffix("…")) }`.
- **S-76-5** : une piste ne garde que 24 signes. Au-delà de 23, la marque invisible se perd et le nom reste dans la langue où il a été posé. Voulu : garder la marque à part du nom, dans le projet.

## À savoir
- S-90-3 et S-accueil-2 ont deux paires rouge/vert, N-approot-2 quatre : les relectures neuves y avaient trouvé des cas oubliés.
- **S-accueil-2, reste mineur** : après Pad Live, j'ouvre un morceau depuis « Mes projets », puis l'accueil : il s'ouvre à l'ancienne hauteur, pas en haut. De même si l'appli est arrêtée pendant la page. La cause est dans des fichiers interdits : `AppRootHome.kt` (l. 70) et `AppRootProjects.kt` (l. 124) appellent le même `launch.settled()`. Voulu : dans `switchProject`, un `launch.settled(song = id)` qui oublie la hauteur, sauf quand l'appel vient de `openPadLiveHome`.
- `RepMotsWholeWordsTest#liveFont` était déjà rouge sur la base `c9d7cb6134`, rejoué avant tout changement : « Pads van het nummer » sur 2 lignes dans `live_tab_Pads` (nl, es, de, ar). Le texte vient de `p_55.json` (P-55). Pas touché.
- S-mots-1 : le titre d'un volet rapetisse dès que la taille du téléphone multipliée par celle de l'appli atteint 130 %. Cela vaut pour tous les volets.
- Trois méthodes vertes d'emblée (S-planche-1, N-tuto4-2 et leur contrôle) sont entrées avec le commit rouge de S-retour-1, dans la même classe.

## Vérifications de fin
- `:project-model:test` en entier (`39a4d5ed2d`, le modèle n'a pas changé depuis) : 2 727 tests, 0 rouge, 1 sauté (`VoiceNotesFileCheck`, pas du lot).
- Appli, P58 et classes des fichiers touchés (`39a4d5ed2d`) : 995 tests, 4 rouges : `RepMotsWholeWordsTest#liveFont` (base) et trois de `C18t65KitTest`, adaptés depuis (voir « Ancien test changé »).
- Rejoué sur `d13b1aeae5` : `C18t65KitTest`, `C18t66KitNameTest`, `C18tN9NamesTest`, P58 et toutes les classes qui nomment le navigateur de sons : 280 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh` sur ce même code : verte, 48 classes, 757 tests.
- `scripts/bench/selftest.sh` sur `d13b1aeae5` : vert, 401 verts, 0 rouge, 168 sautés (liste connue du banc).
- Pas vu : aucun siège IA, aucun balayage du tuto, rien sur un vrai téléphone.

- Après ces contrôles : un seul commentaire de `DefaultNames.kt` corrigé, aucune ligne de code ; les tests de noms du modèle rejoués dessus, verts.

## Ce qui n'est pas vert
- `RepMotsWholeWordsTest#liveFont` (base, P-55).
