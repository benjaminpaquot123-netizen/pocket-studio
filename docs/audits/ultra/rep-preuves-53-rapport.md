# Rapport du lot REP-PREUVES-53 (banc, preuves seulement)

Branche `eq/rep-preuves-53`, partie de `ed6d21b6eb`. Aucun code, test, script ni règle changé : seulement des rejeux de vieux verts déjà dans l'intégration.

tests: aucun : le lot n'ajoute que des preuves et des textes, rien à rejouer dans l'appli

## Le juge (`scripts/bench/verifie-chantier.py`)

| Arbre | Écarts |
|---|---|
| intégration `e4f58ab1f5` | 1194 |
| `eq/paquet-53b` (`c918cc9511`) seul | 1214 |
| le même, plus les 9 preuves du paquet 53 (avant) | 1202 |
| le même, plus les 9 preuves de ce lot (après) | **1188** |

Neuf preuves ferment quatorze lignes : les neuf verts, et cinq vieux « rouge sans vert du même test après lui » dont le test est maintenant vu rouge puis vert : `b9a38cbac0`, `b03ed4fe3c`, `8ca3e26f5e`, `9b863d3e63`, `fb1d7ea5d4`. Aucune ligne neuve n'apparaît.

Piège de mesure : le juge se lance avec `--root` et `--resume` **absolus**. Avec un chemin relatif, il compte 4 écarts de trop (les `mutation.patch` de `rouges-mutes` ne se retrouvent plus).

## Les neuf preuves

Chaque test a été joué pour de vrai sur le parent (rouge), puis sur le vert (vert), sans le modifier.

| Vert | Parent | Défaut | Test | Vu sur le parent |
|---|---|---|---|---|
| `e69fc7bf21282d50b8264bdea484dbaa3f8c95f0` | `bad52d10e2` | T17-26 | `RepT17MixCurveTest#theGridStaysUnderMyFingerFromTheFirstPoint` | java.lang.AssertionError: the grid moved under the finger expected:<DpRect(left=72.0.dp, top=504.0.dp, right=344.0.dp, bottom=640.0.dp)> but was:<DpRect(left=72.0.dp, top=462.0.dp, right=344.0.dp, bottom=598.0.dp)> |
| `c45c254f56f1dcd9c848e0d4a7462429cc5b5617` | `e69fc7bf21` | T17-35 | `RepT17MixSimpleTest#thePlayOfEachTrackIsInSightOrSaid` | java.lang.AssertionError: ▶ at 634.5.dp is under the fold (624.0) and nothing says the page goes on |
| `06e2d6a9743475501bac7289a58d7201c558011c` | `c45c254f56` | T17-78 | `RepT17MixConsoleTest#seeItsSoundsListsTheDrumSoundsUnderThisName` | java.lang.AssertionError: Failed to assert the following: (Text + InputText + EditableText contains 'Voir ses sons' (ignoreCase: false)) |
| `53af8d8d05d79ba36c4701954c55a0294b82bd51` | `d84fdcb960` | T12-41 | `RepT17MixExportTest#advancedClosedSaysTheFormatChosen` | java.lang.AssertionError: Wav expected:<[WAV]> but was:<[FLAC]> |
| `37b4ede8e38648995fd9bc0cae8789c8cfccf854` | `9b863d3e63` | L-T8 | `RepSyntheRollTest#aShortNoteOnALongDottedOneKeepsTheDots` | java.lang.AssertionError: no line says a note is left |
| `2cfe6b972f67e73a8f4ef9557d1d171a10cee058` | `5f518bbd7f` | SONS-39 | `RepSyntheRollTest#sixteenBarsInTwoTouchesOnAPhone` | java.lang.AssertionError: Failed to inject touch input. |
| `e5ad97798d8cfe41705f6bf619c65bf316c77268` | `393302e22e` | MISC-12 (l'octave) | `RepSyntheScreenTest#theOctaveIsWholeOnTheFloatingKeyboard` | java.lang.AssertionError: « Clavier » is broken over lines expected:<1> but was:<3> |
| `d04c7857a0303c777d0081337d314258e4cc9e57` | `e5ad97798d` | SONS-45 | `RepSyntheSubTest#theSubBassHasASpeakingName` | java.lang.AssertionError: zh-CN: « Sub 贝斯 » |
| `db2830417ec4bbd179b861142ec3b233ed42a8df` | `fb1d7ea5d4` | V1-004 | `RepV1WholeSongCellTest#aPassageStillPlaysOnceTheDrumsOfItsBrickAreEmptied` | org.junit.ComparisonFailure: expected:<[prêt]> but was:<[vide]> |

## Joués et écartés

- `ba2eb1cff3` (parent `1357a66dd1`) : les sept classes RepT17Mix sont vertes sur le parent.
- `3769a7b794` (parent `59d962276d`) : les quatre classes RepSynthe sont vertes sur le parent.
- `28257ea0fb`, `217f9d56ed`, `8810f21ae3` (C18T-19) : non joués. `2d15b273eb`, `ff0b2ed244`, `21a936c1e6`, `98a35d616d` : non joués, ils ne changent que le moteur C++, dont le juge ne lit pas les tests.

## Comment c'est joué

Deux arbres jetables, un Gradle chacun, `./gradlew :app:testDebugUnitTest --rerun --tests …` (et `:project-model:test`), sans `gradle-file.sh`, qui n'en laisse passer qu'un.

## Ce qui n'est pas vert

- Il reste 1188 écarts au juge ; ce lot n'en solde que quatorze.
- Ces commits anciens ont d'autres tests rouges, que des verts suivants ont soldés ou non : ce lot ne juge que le test nommé.
- `db2830417e` rend rouge `RepV1WholeSongCellTest#theWholeSongMakesTheBrickAPassageHadLost`, vert sur son parent. Ce test exigeait le défaut V1-004 ; `rep-v1-graves-rapport.md` dit qu'il a été remplacé.
