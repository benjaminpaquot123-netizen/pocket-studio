# Rapport du lot C18T-BASE2 (correcteur, 2026-12-24)

Fusion commune, aucun défaut neuf à réparer, aucune ligne écrite en dehors des conflits. Branche `eq/c18t-base2`, partie de `60fdc71490` (C18T-RVM).

## Les fusions, dans l'ordre de la fiche
| Tête | Fusion | Fichiers | Conflits |
|---|---|---|---|
| `ddd9353f46` (`eq/c18t-77`, avec 57A) | `eafe44c2ae` | 20 | aucun |
| `3acdcdc7cc` (`eq/c18t-n12`) | `091dbe4cc3` | 23 | `Scenes.kt`, `PadLiveScreen.kt` |
| `6ff4194757` (`eq/c18t-n10`) | `0d4b43f790` | 45 | `SongImportSheet.kt`, `C18tN4ImportTempoTest.kt` |

L'appli et les tests compilent après chacune ; chacune a été poussée.

## Chaque conflit et son choix
- `project-model/…/Scenes.kt`, `withBeatsPerBar` : les deux côtés gardés. N12 : la mémoire des boucles agrandies pendant l'essai d'une mesure (`grown`). Départ : les versions du morceau et les passages Remix suivent la mesure (`kept`, C18-remix-116). Le résultat garde les deux.
- `app/…/padlive/PadLiveScreen.kt` : les deux côtés avaient les mêmes déclarations (`padWithRoom`, `SOUNDS_LAND_MS`) dans un autre ordre ; une seule de chaque, dans l'ordre de la tête 77 (`padWithRoom`, puis `SOUNDS_LAND_MS`), sans effet sur l'appli.
- `app/…/remix/SongImportSheet.kt` : même choix que 76B (`fd464cab3`), la version du départ : longueur calculée par `remixSteps`. Les deux côtés partaient ici du même contenu que 76B.
- `app/…/remix/C18tN4ImportTempoTest.kt` : les tests des deux côtés gardés.
- `LiveCells.kt`, annoncé par la fiche : git n'y a vu aucun conflit ; les lignes de N12 et du départ y sont.

## Fonctions sorties de RhythmViewModel
Rien à reporter dans les `Rvm*.kt`, vérifié tête par tête :
- 77 : la fusion ne touche ni `RhythmViewModel.kt` ni un `Rvm*.kt` ; sa tête précédente était déjà dans le découpage.
- N12, N10 : fusionnées à blanc avec le commit d'avant le découpage (`5b1bf5b190`), elles redonnent exactement le même `RhythmViewModel.kt` (`06088c824a`). Aucun commit de ces têtes sur ce fichier ne manque au départ.

Catalogues de langues : seul `c18t_76.json` change (14 langues), par N10 ; aucun conflit.

tests: C18t57aCutAskedTest, C18t76aFavorisTest, C18t76aTelechargeTest, C18tN10CopieTest, C18tN10DureePerfTest, C18tN10FavorisTest, C18tN10InstrumentsTest, C18tN10MessageTest, C18tN10NomsTest, C18tN10PadManquantTest, C18tN10PriseArmeeTest, C18tN12ChordsAskTest, C18tN12CopiesTest, C18tN12HeardCellTest, C18tN12LiveRemixTest, C18tN12SceneNameTest, C18tN12TakeUndoBackTest, C18tN3TelechargementTest, C18tN4ImportTempoTest, C18tN6LiveRemixTest, GestureBudgetTest, Zone3Round2Test

fichiers: app/src/main/java/com/pocketstudio/app/instruments/RealInstruments.kt, app/src/main/java/com/pocketstudio/app/library/PackStore.kt, app/src/main/java/com/pocketstudio/app/library/SoundLibraryViewModel.kt, app/src/main/java/com/pocketstudio/app/live/LiveRemixCells.kt, app/src/main/java/com/pocketstudio/app/padlive/PadLivePages.kt, app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt, app/src/main/java/com/pocketstudio/app/padlive/PlayedTake.kt, app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt, app/src/main/java/com/pocketstudio/app/remix/PadPick.kt, app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt, app/src/main/java/com/pocketstudio/app/rhythm/ProjectOpening.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt, app/src/main/java/com/pocketstudio/app/session/SongChords.kt, app/src/main/java/com/pocketstudio/app/ui/TopBar.kt, app/src/test/java/com/pocketstudio/app/human/Zone3Round2Test.kt, app/src/test/java/com/pocketstudio/app/instruments/C18t76aTelechargeTest.kt, app/src/test/java/com/pocketstudio/app/instruments/C18tN10InstrumentsTest.kt, app/src/test/java/com/pocketstudio/app/library/C18t76aFavorisTest.kt, app/src/test/java/com/pocketstudio/app/library/C18tN10FavorisTest.kt, app/src/test/java/com/pocketstudio/app/library/C18tN10MessageTest.kt, app/src/test/java/com/pocketstudio/app/library/C18tN10NomsTest.kt, app/src/test/java/com/pocketstudio/app/library/C18tN3TelechargementTest.kt, app/src/test/java/com/pocketstudio/app/live/C18tN12LiveRemixTest.kt, app/src/test/java/com/pocketstudio/app/live/C18tN6LiveRemixTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18tN10DureePerfTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18tN10PadManquantTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18tN10PriseArmeeTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18tN12TakeUndoBackTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t57aCutAskedTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18tN12CopiesTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18tN4ImportTempoTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18tN10CopieTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18tN12HeardCellTest.kt, app/src/test/java/com/pocketstudio/app/session/C18tN12ChordsAskTest.kt, app/src/test/java/com/pocketstudio/app/ui/C18tN12SceneNameTest.kt, app/src/test/java/com/pocketstudio/app/ui/GestureBudgetTest.kt, docs/audits/ultra/PAQUET-50.md, docs/audits/ultra/c18t-21-rapport.md, docs/audits/ultra/c18t-21-relecture.md, docs/audits/ultra/c18t-43-relecture.md, docs/audits/ultra/c18t-46-relecture.md, docs/audits/ultra/c18t-50-relecture.md, docs/audits/ultra/c18t-57a-rapport.md, docs/audits/ultra/c18t-57a-relecture.md, docs/audits/ultra/c18t-61-rapport.md, docs/audits/ultra/c18t-61-relecture.md, docs/audits/ultra/c18t-67-rapport.md, docs/audits/ultra/c18t-67-relecture.md, docs/audits/ultra/c18t-70-rapport.md, docs/audits/ultra/c18t-70-relecture.md, docs/audits/ultra/c18t-77-rapport.md, docs/audits/ultra/c18t-77-relecture.md, docs/audits/ultra/c18t-n10-rapport.md, docs/audits/ultra/c18t-n10-relecture.md, docs/audits/ultra/c18t-n12-rapport.md, docs/audits/ultra/c18t-n12-relecture.md, docs/audits/ultra/c18t-n4-relecture.md, docs/audits/ultra/portes/paquet-50.txt, docs/decisions/c18t-57a.md, docs/decisions/c18t-77.md, docs/decisions/c18t-n10.md, docs/decisions/c18t-n12.md, project-model/src/main/kotlin/com/pocketstudio/model/PartIntents.kt, project-model/src/main/kotlin/com/pocketstudio/model/Project.kt, project-model/src/main/kotlin/com/pocketstudio/model/ProjectCatalog.kt, project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt, project-model/src/main/kotlin/com/pocketstudio/model/SoundMarks.kt, project-model/src/main/resources/i18n/ar/c18t_76.json, project-model/src/main/resources/i18n/de/c18t_76.json, project-model/src/main/resources/i18n/en/c18t_76.json, project-model/src/main/resources/i18n/es/c18t_76.json, project-model/src/main/resources/i18n/hi/c18t_76.json, project-model/src/main/resources/i18n/id/c18t_76.json, project-model/src/main/resources/i18n/it/c18t_76.json, project-model/src/main/resources/i18n/ja/c18t_76.json, project-model/src/main/resources/i18n/ko/c18t_76.json, project-model/src/main/resources/i18n/nl/c18t_76.json, project-model/src/main/resources/i18n/pl/c18t_76.json, project-model/src/main/resources/i18n/pt-BR/c18t_76.json, project-model/src/main/resources/i18n/tr/c18t_76.json, project-model/src/main/resources/i18n/zh-CN/c18t_76.json, project-model/src/test/kotlin/com/pocketstudio/model/C18tN10FavorisTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18tN10NomsTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18tN12MetreTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18tN12PartsTest.kt

chemin: Remix, « Mettre dans mon projet », tempo trop loin | test: C18tN4ImportTempoTest#itsLengthIsTheOneHeard
chemin: Remix, Découpe, « Envoyer encore » | test: C18tN12CopiesTest#sendAgainPutsACopyOnAnotherFreePadAndSaysWhich
chemin: Pad Live, boucle rangée, sortir, revenir, « annuler » | test: C18tN12TakeUndoBackTest#undoStillAsksOncePadLiveWasLeftAndOpenedAgain
chemin: Live, grille Remix, briques ajoutées en 3/4 | test: C18tN12LiveRemixTest#theBricksAddedInThreeFourLastABar

(Aucune ligne « corrige » : ce lot ne répare rien.)

## Résultats
Code testé : `0d4b43f790` (rien n'a changé dans le code depuis).
- 368 classes de l'appli (celles des lots 77, 57A, N12, N10, N4, RVM et celles des fichiers en conflit) : 2 468 tests, 8 rouges, 413 sautés.
- `:project-model:test` entier : 2 415 tests, 1 rouge, 1 sauté.
- Garde transverse : 48 classes, 757 tests verts ; elle sort en erreur pour sa partie « langues », à cause du seul `noTranslationIsLeftUnused`.
- Self-test : vert, 401 verts, 0 rouge, 168 sautés.

### Ce qui n'est pas vert
Cinq rouges annoncés par la fiche : `CountWordsTest` (2 méthodes), `C18t04LiveKeysTest#theNamesShowUnderTheBlackKeysInBigLetters`, `C18t25PartSheetTest#aFadeTooFarInTheSongIsNotSaidToLackACurve`, `I18nCatalogTest#noTranslationIsLeftUnused`.

Quatre rouges absents de la liste de la fiche, tous dans `C18tN4ImportTempoTest` : `aPartMadeTooShortIsNotSaidAsLongAsTheSong`, `aPartMadeTooLongIsNotSaidAsLongAsTheSong`, `aLongSongInBricksIsCountedAsTheBricksMade`, `theBricksOfALongSongTooFarAreCountedWhole`.
- Les trois premiers sont hérités : le fichier de test fusionné, joué sur le départ `60fdc71490` sans aucune fusion, donne les mêmes quatre rouges avec les mêmes messages, et ces trois tests sont déjà au départ.
- Le quatrième n'est rouge dans aucune tête : il arrive avec N10, verte seule d'après le rapport 76B (non rejoué ici). Il devient rouge dès qu'il rencontre le code du départ.
- Cause : 28A (`d91feb602f`, `heardStretchFor` dans `Remix.kt`) compte une chanson trop loin du tempo à sa vraie vitesse, donc la partie créée dure autant que la chanson. Ces tests attendent encore l'ancienne partie, trop courte ou trop longue.
- Rien touché : changer ce que ces tests attendent revient au lot du remix (remix-125). Même constat dans le rapport de 76B.
