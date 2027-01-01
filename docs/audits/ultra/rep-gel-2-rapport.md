# REP-GEL-2 : rapport (les points laissés par REP-GEL)
Branche `eq/rep-gel-2`, base `7532a51fc00bac5adec343ef11dfbbf95f9881fd`. Dernier code : `c8ace51178b95834b29674a8932c4782821e41e2`.
État : 4 points ; 4 tentés ; 0 non pris. Un des trois chemins du point 1 (fin de l'écoute seule) était déjà juste.

tests: RepGel2FrozenTest, RepGel2PadWordsTest, RepGel2TakeNameTest
fichiers: app/src/main/java/com/pocketstudio/app/midi/AutoKnobsVm.kt, app/src/main/java/com/pocketstudio/app/padlive/PadLiveRoute.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveLaunch.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPerformance.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaceOnLive.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaceOnLivePad.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemToLive.kt, app/src/main/java/com/pocketstudio/app/rhythm/TakeVault.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootLivePage.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootPadLive.kt, project-model/src/main/kotlin/com/pocketstudio/model/Freeze.kt, project-model/src/main/kotlin/com/pocketstudio/model/Remix.kt, project-model/src/main/resources/i18n/ar/board.json, project-model/src/main/resources/i18n/ar/c18t_03.json, project-model/src/main/resources/i18n/ar/c18t_55.json, project-model/src/main/resources/i18n/ar/learn.json, project-model/src/main/resources/i18n/ar/remix3.json, project-model/src/main/resources/i18n/ar/remixroute.json, project-model/src/main/resources/i18n/ar/song.json, project-model/src/main/resources/i18n/de/board.json, project-model/src/main/resources/i18n/de/c18t_03.json, project-model/src/main/resources/i18n/de/c18t_55.json, project-model/src/main/resources/i18n/de/learn.json, project-model/src/main/resources/i18n/de/remix3.json, project-model/src/main/resources/i18n/de/remixroute.json, project-model/src/main/resources/i18n/de/song.json, project-model/src/main/resources/i18n/en/board.json, project-model/src/main/resources/i18n/en/c18t_03.json, project-model/src/main/resources/i18n/en/c18t_55.json, project-model/src/main/resources/i18n/en/learn.json, project-model/src/main/resources/i18n/en/remix3.json, project-model/src/main/resources/i18n/en/remixroute.json, project-model/src/main/resources/i18n/en/song.json, project-model/src/main/resources/i18n/es/board.json, project-model/src/main/resources/i18n/es/c18t_03.json, project-model/src/main/resources/i18n/es/c18t_55.json, project-model/src/main/resources/i18n/es/learn.json, project-model/src/main/resources/i18n/es/remix3.json, project-model/src/main/resources/i18n/es/remixroute.json, project-model/src/main/resources/i18n/es/song.json, project-model/src/main/resources/i18n/hi/board.json, project-model/src/main/resources/i18n/hi/c18t_03.json, project-model/src/main/resources/i18n/hi/c18t_55.json, project-model/src/main/resources/i18n/hi/learn.json, project-model/src/main/resources/i18n/hi/remix3.json, project-model/src/main/resources/i18n/hi/remixroute.json, project-model/src/main/resources/i18n/hi/song.json, project-model/src/main/resources/i18n/id/board.json, project-model/src/main/resources/i18n/id/c18t_03.json, project-model/src/main/resources/i18n/id/c18t_55.json, project-model/src/main/resources/i18n/id/learn.json, project-model/src/main/resources/i18n/id/remix3.json, project-model/src/main/resources/i18n/id/remixroute.json, project-model/src/main/resources/i18n/id/song.json, project-model/src/main/resources/i18n/it/board.json, project-model/src/main/resources/i18n/it/c18t_03.json, project-model/src/main/resources/i18n/it/c18t_55.json, project-model/src/main/resources/i18n/it/learn.json, project-model/src/main/resources/i18n/it/remix3.json, project-model/src/main/resources/i18n/it/remixroute.json, project-model/src/main/resources/i18n/it/song.json, project-model/src/main/resources/i18n/ja/board.json, project-model/src/main/resources/i18n/ja/c18t_03.json, project-model/src/main/resources/i18n/ja/c18t_55.json, project-model/src/main/resources/i18n/ja/learn.json, project-model/src/main/resources/i18n/ja/remix3.json, project-model/src/main/resources/i18n/ja/remixroute.json, project-model/src/main/resources/i18n/ja/song.json, project-model/src/main/resources/i18n/ko/board.json, project-model/src/main/resources/i18n/ko/c18t_03.json, project-model/src/main/resources/i18n/ko/c18t_55.json, project-model/src/main/resources/i18n/ko/learn.json, project-model/src/main/resources/i18n/ko/remix3.json, project-model/src/main/resources/i18n/ko/remixroute.json, project-model/src/main/resources/i18n/ko/song.json, project-model/src/main/resources/i18n/nl/board.json, project-model/src/main/resources/i18n/nl/c18t_03.json, project-model/src/main/resources/i18n/nl/c18t_55.json, project-model/src/main/resources/i18n/nl/learn.json, project-model/src/main/resources/i18n/nl/remix3.json, project-model/src/main/resources/i18n/nl/remixroute.json, project-model/src/main/resources/i18n/nl/song.json, project-model/src/main/resources/i18n/pl/board.json, project-model/src/main/resources/i18n/pl/c18t_03.json, project-model/src/main/resources/i18n/pl/c18t_55.json, project-model/src/main/resources/i18n/pl/learn.json, project-model/src/main/resources/i18n/pl/remix3.json, project-model/src/main/resources/i18n/pl/remixroute.json, project-model/src/main/resources/i18n/pl/song.json, project-model/src/main/resources/i18n/pt-BR/board.json, project-model/src/main/resources/i18n/pt-BR/c18t_03.json, project-model/src/main/resources/i18n/pt-BR/c18t_55.json, project-model/src/main/resources/i18n/pt-BR/learn.json, project-model/src/main/resources/i18n/pt-BR/remix3.json, project-model/src/main/resources/i18n/pt-BR/remixroute.json, project-model/src/main/resources/i18n/pt-BR/song.json, project-model/src/main/resources/i18n/tr/board.json, project-model/src/main/resources/i18n/tr/c18t_03.json, project-model/src/main/resources/i18n/tr/c18t_55.json, project-model/src/main/resources/i18n/tr/learn.json, project-model/src/main/resources/i18n/tr/remix3.json, project-model/src/main/resources/i18n/tr/remixroute.json, project-model/src/main/resources/i18n/tr/song.json, project-model/src/main/resources/i18n/zh-CN/board.json, project-model/src/main/resources/i18n/zh-CN/c18t_03.json, project-model/src/main/resources/i18n/zh-CN/c18t_55.json, project-model/src/main/resources/i18n/zh-CN/learn.json, project-model/src/main/resources/i18n/zh-CN/remix3.json, project-model/src/main/resources/i18n/zh-CN/remixroute.json, project-model/src/main/resources/i18n/zh-CN/song.json
Tests du modèle, à part : `RepGel2DeadTextsTest`, `RepGel2NamesTest`.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| REP-GEL-2-1 a | « Un instrument est gelé, le morceau joue ; une prise du morceau se termine, la partie tourne en boucle : l'instrument gelé s'entend toujours. » | tenté |
| REP-GEL-2-1 b | « Un instrument est gelé, le morceau joue ; je prends la main dans le Live : l'instrument gelé s'entend toujours. » | tenté |
| REP-GEL-2-1 c | « Un instrument est gelé ; j'arrête l'écoute seule d'un son, la partie tourne en boucle : l'instrument gelé s'entend toujours. » | déjà fait : deux tests verts d'emblée, `RepGel2FrozenTest#theEndOfTheFrozenSoundHeardAloneLeavesTheInstrumentHeard` et `#theEndOfASoundHeardAloneOverTheSongLeavesTheInstrumentHeardInTheLoop` |
| REP-GEL-2-2 | « Aucune traduction morte ne reste : les trois textes sont partis des 14 langues. » | tenté |
| S-55-3 | « Un pad du Live se dit partout « pad A1 », jamais « pad live 1 ». » | tenté |
| S-n9-2 | « Un nom aussi long que celui d'un pad (60) est entier dans une cellule du Remix, sur une piste gelée et sur une prise en attente. » | tenté |

corrige: REP-GEL-2-1 | gravité: grave | rejeu impossible : défaut lu dans le code, jamais joué par un siège, donc aucun parcours à rejouer ; preuve par RepGel2FrozenTest rouge (15d6c0ed57 et d8dea40168) puis vert (34bf09e67b et 876b0a6884)
corrige: REP-GEL-2-2 | gravité: mineur
corrige: S-55-3 | gravité: mineur
corrige: S-n9-2 | gravité: mineur

## Chemins
chemin: morceau en lecture, un pad lancé dans le Live | test: RepGel2FrozenTest#aPadLaunchedLeavesTheFrozenInstrumentHeard
chemin: morceau en lecture, une piste du Live arrêtée | test: RepGel2FrozenTest#aTrackOfTheLiveStoppedLeavesTheFrozenInstrumentHeard
chemin: prise du morceau, sa fin | test: RepGel2FrozenTest#theEndOfATakeOverTheSongLeavesTheFrozenInstrumentHeard
chemin: prise sur la partie en boucle, sa fin | test: RepGel2FrozenTest#theEndOfATakeOverTheLoopedPartLeavesTheFrozenInstrumentHeard
chemin: un son posé sur un pad du Live | test: RepGel2PadWordsTest#aSoundPutOnAPadOfPageASaysItsPage
chemin: un pad de batterie envoyé au Live | test: RepGel2PadWordsTest#aDrumPadSentToTheLiveSaysItsPageTwice
chemin: bibliothèque de sons, son titre | test: RepGel2PadWordsTest#theLibrarysTitleSaysThePage
chemin: contrôleur MIDI, le pad touché | test: RepGel2PadWordsTest#aControllersPadSaysThePage
chemin: prise gardée en attente, son nom | test: RepGel2TakeNameTest#aTakesNameAsLongAsAPadsIsWhole

## Rouge puis vert
- `15d6c0ed57` rouge: a track launched live over the song leaves a frozen instrument heard (S-85-1, RepGel2FrozenTest#aPadLaunchedLeavesTheFrozenInstrumentHeard)
- `34bf09e67b` vert: a track launched live over the song leaves a frozen instrument heard (S-85-1, RepGel2FrozenTest#aPadLaunchedLeavesTheFrozenInstrumentHeard)
- `d8dea40168` rouge: a take over the song plays a frozen instrument once, during and after it (S-85-1, RepGel2FrozenTest#theEndOfATakeOverTheSongLeavesTheFrozenInstrumentHeard)
- `876b0a6884` vert: a take over the song plays a frozen instrument once, during and after it (S-85-1, RepGel2FrozenTest#theEndOfATakeOverTheSongLeavesTheFrozenInstrumentHeard)
- `088733e14b` rouge: three texts nobody says any more leave the 14 languages (RepGel2DeadTextsTest#theTextsTheBoardNoLongerSaysAreGone)
- `a5db248c55` vert: three texts nobody says any more leave the 14 languages (RepGel2DeadTextsTest#theTextsTheBoardNoLongerSaysAreGone)
- `76bad87f01` rouge: a Live pad is said by its page everywhere, « pad A1 » (S-55-3, RepGel2PadWordsTest#aSoundPutOnAPadOfPageASaysItsPage)
- `f7f2068615` vert: a Live pad is said by its page everywhere, « pad A1 » (S-55-3, RepGel2PadWordsTest#aSoundPutOnAPadOfPageASaysItsPage)
- `fb7b1f15f9` rouge: a sound's name is whole in a remix cell, on a frozen track and on a waiting take (S-n9-2, RepGel2NamesTest#aKitsNameIsWholeInARemixCell, RepGel2TakeNameTest#aTakesNameAsLongAsAPadsIsWhole)
- `c8ace51178` vert: a sound's name is whole in a remix cell, on a frozen track and on a waiting take (S-n9-2, RepGel2NamesTest#aKitsNameIsWholeInARemixCell, RepGel2TakeNameTest#aTakesNameAsLongAsAPadsIsWhole)

Les preuves (XML du rouge) sont dans `rouges-constates/<sha du vert>/`.
Étiquette fausse dans quatre titres de commit : les rouges et verts du point 1 disent « S-85-1 ». Ce n'est pas le défaut de ce nom (celui-là est à P-35) ; il faut lire REP-GEL-2-1.

## Ce qui a été changé
- Point 1 b : `RvmLiveLaunch.kt`, en quittant le morceau pour le Live, chaque instrument gelé reçoit les notes de la scène que sa case joue. Une case arrêtée ne reçoit rien.
- Point 1 a : la fin d'une prise du morceau passe par ce même départ. En plus, `RvmPerformance.kt` coupe le son gelé quand la prise reprend le morceau à sa marque : sinon il jouait par-dessus son instrument.
- Point 2 : les trois textes retirés des 14 langues. Le point 3 en a rendu six autres morts, retirés aussi (`learn.json`, `remix3.json`, `remixroute.json`, `song.json`).
- Point 3 : aucun texte neuf ; les phrases « pad %s » existaient déjà dans les 14 langues. `c18t_17.json` reste vide.
- Point 4 : la limite passe de 40 à 60 lettres (`PadSample.MAX_NAME`).

## Anciens tests changés
- S-55-3, « pad live 3 » devient « pad A3 » : `C18t57bSaidTest`, `C18t57bStemToLiveSaidTest`, `T1815StemToLiveTest`, `C18t49AllerVoirTest`, `T1818ClavierTest`, `PadLivePagesSoundTest`, `P34ControllerTest`, et au modèle `F61TextsTest`, `F62PolishWordsTest`, `Tour6LanguagesTest`.
- S-n9-2, 60 lettres au lieu de 40 : `C18tN7RemixNameTest`, `C18tN8NamesTest#aFrozenTracksNames`, `C18tN4TakeNameTest`.

## Points laissés, avec la ligne voulue
1. **S-55-3** : « pad live » reste comme nom commun, sans numéro, et dans le journal technique. `StemBoardRouter.kt` l. 448 dit encore « Les pads live %s tiennent maintenant d'autres sons… », avec les bons noms (« A1, A2 ») : hors de la fiche ; voulu « Les pads %s tiennent… ». `app/src/benTest/…/RecetteReprise.kt` l. 63 cite « pad live 1 » : voulu « pad A1 ». Le testeur du banc (`HumanTester.kt` l. 866 à 872 et 2577) dit aussi « pad live N » dans ses propres phrases : hors de la fiche.
2. **S-n9-2**, encore coupés à 40, hors de la fiche : `SoundLibraryViewModel.kt` l. 1724, 1776, 1791 et 1795, `Tracks.kt` l. 426, et `DefaultNames.stemPad` l. 99 (lot P-23). Voulu : `PadSample.MAX_NAME` à la place de 40.
3. **REP-GEL-2-1** : `NativeEngine.leaveSong()` est aussi appelé dans `RvmLiveDrive.kt` l. 107 et `RvmExport.kt` l. 115. Ces deux-là préparent un rendu à part (estimation du gain, export), pas ce qu'on entend en direct : lus, pas essayés.
4. **« Couper » et « Seule » d'une piste gelée, moyen, trouvé par la relecture, lu et pas essayé.** Geler déplace ces deux boutons sur la piste audio ; hors du morceau c'est l'instrument qui joue, avec ses propres boutons. Trois effets :
   - je coupe une piste gelée puis je prends la main dans le Live ou je lance une prise : l'instrument se remet à sonner. **Effet neuf de ce lot sur ces deux chemins** (avant, il y était muet, comme tout instrument gelé) ; « ⟳ Partie » le fait depuis REP-GEL.
   - « Seule » sur la piste gelée : en quittant le morceau, plus aucune piste ne s'entend. Ancien.
   - une piste coupée avant le gel puis rallumée sur la piste audio reste muette dans la boucle. Ancien.
   Voulu, pour tous les chemins à la fois, dans `RvmMixerPush.kt` l. 47 et 48 (hors de la fiche) : pour la bande d'un instrument gelé, envoyer `mute` et `solo` de la bande de sa piste audio (`Freeze.audioOf(p, id)`), prouvé d'abord par un test rouge.
5. **Estimation du gain, mineur, ancien, lu** : `RvmLiveDrive.kt` l. 102 à 107 mesure la partie forte sans l'instrument gelé.

## Vérifications de fin
- `:project-model:test` en entier sur `c8ace51178` : 2 751 tests, 0 rouge.
- Grand passage de l'appli sur le même code (`*RepGel*`, P58, P44, P47, P55 et les anciens tests des fichiers touchés) : 999 tests, 3 rouges, nommés plus bas.
- P44, P47, P55 et P58 rejoués ensuite à part : 114 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh` : sortie 0, 48 classes, 757 tests, partie langues comprise (`I18nCatalogTest`, rouge sur la base, est vert).
- `scripts/bench/selftest.sh` : vert, 401 verts, 0 rouge, 168 sautés, sur `f6455827aa` (même code que `c8ace51178`).
- Pas fait : siège de testeur IA, balayage du tuto, captures, écoute réelle, téléphone. Le son est prouvé sur le moteur simulé seulement.

## Ce qui n'est pas vert
1. `C18t85GelTest#control_theInstrumentTakesOverFromItsFrozenSoundWhenThePartLoops` : déjà rouge sur la base, nommé par la fiche.
2. `BoutStaysUntilPlacedTest#refusedTwiceStaysOnePiece` (« List is empty », l. 68) : rouge ici, et rouge aussi sur la base `7532a51fc0`, rejouée. Pas dû à ce lot, absent de la liste de la fiche.
3. `P44OpeningTest#aPadTooBigForTheMemoryIsNotSaidUnreadable` : rouge une fois dans le grand passage, vert rejoué seul deux fois ici et une fois sur la base, vert encore dans le passage à part. Instable ; cause non prouvée (le test dépend de la mémoire libre, c'est une supposition).
