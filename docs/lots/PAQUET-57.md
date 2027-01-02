# Paquet 57

Branche `eq/paquet-57`, départ ce41f8d425f4c864aaaebeb8f88fcd93cf7cdf68 (code du paquet 56, CI 1255 verte). Tenu au fil de l'eau.

## Départ
- Les 16 têtes de la fiche sont celles des branches distantes (vérifié une par une).
- Juge sur la base, sans résumé de self-test : **1175 écarts** (le résumé absent en compte un).

| Lot | Tête reçue |
|---|---|
| P-55 | `f794d8c7cee4c54b0adc46b648ef40fe3ca6e0a1` |
| P-47 | `0d5abb492a592e220abb249ec6e60092e3972fe8` |
| P-44 | `c9d7cb613453f79c805df867be5529ade65857cd` |
| P-58 | `731fa005c24812084d938644a1f0c4355fca087d` |
| REP-GEL | `7532a51fc00bac5adec343ef11dfbbf95f9881fd` |
| P-24 | `0381c0354ddcf932742b7eeb46a930e512559380` |
| REP-GEL-2 | `6b6303a8c63d68112bb5ecf61ef209b74b69aecc` |
| P-17 | `a95b3558246c40dee705dd2c50073ea97b96d3df` |
| P-48 | `98e35f1341a702c847b6bc9d22d468f614a05034` |
| P-25 | `1e1498897606a7e4022c1caa2c74edf33d43cbfd` |
| P-23 | `74e4d41be205d3cecff2cb0d5eb7e0aa9b7193b8` |
| P-20 | `db2024531fc9ba941cf4736e3dfacc8c6a984dac` |
| P-26 | `3bd50bbd8a6292b4b5460c124da04adda0cb3e45` |
| P-21 | `e2b3f5cb70b81e1d79717228e35f38773f37e551` |
| P-65 | `3fe67fa722912432ea6fda821d7853e23231cc15` |
| P-31 | `df640056a7120eb11df2fb68c4649452b5bd00a1` |

## Ascendance constatée
P-55 est dans P-47, lui dans P-44, lui dans P-58, lui dans REP-GEL. P-26, P-24, P-20, P-21 et P-65 partent de P-58 ; REP-GEL-2, P-17, P-48, P-25, P-31 et P-23 partent de REP-GEL. Aucun de ces onze n'en contient un autre.

## Pré-vol de chaque lot seul sur la base de départ
Les 16 sont refusés. Un refus n'est dit « dû aux bases » que s'il disparaît une fois les bases entrées.

## Ordre
Changé par rapport à la proposition de la fiche :
1. P-55, P-47, P-44, P-58, REP-GEL : l'ordre de leur ascendance.
2. P-24, REP-GEL-2, P-17, P-48, P-25, P-23 : hors de la zone du tuto.
3. P-20, P-26, P-21, P-65 : le tuto et ses voisins, groupés.
4. P-31 en queue, pour pouvoir le décrocher sans défaire les autres.

## Relais
Chaque lot reçoit la tête du relais d'avant, le premier celle du paquet. Conflits : seulement les quatre fichiers annoncés (`tuto-sweep/` pris du côté du paquet, union pour `garde-classes.txt`).

Erreur à moi, réparée avant tout push : les seize premiers commits de relais, restés locaux, nommaient un modèle dans leur message, ce que la fiche interdit. Je les ai recréés avec les mêmes parents d'origine, le même contenu (arbre git identique, vérifié un par un) et un message propre. Les premiers tests et les premières relectures ont été lancés sur les anciens sha ; ils valent pour les nouveaux, à arbre identique :

| Lot | Ancien sha local, jamais poussé | Relais |
|---|---|---|
| P-55 | `f544a4b192` | `c62f115a16` |
| P-47 | `6a5dc2fff4` | `65a8ce4bbe` |
| P-44 | `41bcbb62ff` | `7c057bbb47` |
| P-58 | `7b17e9ec9f` | `ac164bb83a` |
| REP-GEL | `c6739276d6` | `1cee32a3c8` |
| P-24 | `5d13e48384` | `8142ed010a` |
| REP-GEL-2 | `8717a8039a` | `a66269450c` |
| P-17 | `cfe2738232` | `2367bf5667` |
| P-48 | `41eb997c1a` | `a480c0068f` |
| P-25 | `c8f8a874ed` | `92c2d079ad` |
| P-23 | `19879eebaa` | `f455b39889` |
| P-20 | `405f1908e6` | `50875b55ca` |
| P-26 | `d6caa14750` | `57b2d115ba` |
| P-21 | `8d922aa033` | `c8383a1c83` |
| P-65 | `cd16e4e535` | `28f75f003e` |
| P-31 | `d0a6054ed3` | `5f54083094` |

Seize relectures neuves de fusion : 0 bloquant, 0 grave pour chacune. Leur texte est dans la relecture de chaque lot, section « Relais du paquet 57 ». Mineurs à reprendre un jour : deux façons de nommer un pad (« pad live 1 » et « pad A1 ») ; ↶ sans mot pour la chanson Remix retirée ; un bout nommé en français brut dans la bibliothèque ; `LivePadsActions.cut` non branché (P-20, dit partiel) ; `clipPreviewInSteps` sans appelant ; un commentaire périmé de `C18t85GelTest`.

## P-31
Relu en entier par un relecteur neuf, sans la conclusion attendue ni l'ancienne relecture : 0 bloquant, 0 grave, six mineurs, dont S-76-4 tenu en partie seulement (le son coché suit les « récents », communs à tous les pads) et un rapport imprécis sur la lecture des `pack.json` à partir de 200 étoiles.

## Rouges annoncés, premier passage
Joué une fois sur l'arbre de `5f54083094` (les seize lots) : `I18nCatalogTest` 13 sur 13 verts ; 74 tests de l'appli, 5 rouges, 2 sautés (les deux `drive`, qui demandent un tour de sièges). Les autres classes annoncées sont vertes. Origine cherchée dans l'historique, pas par un rejeu sur le commit et son parent :

| Rouge | Cause | Commit, lot |
|---|---|---|
| `P44OpeningTest#aPadTooBigForTheMemoryIsNotSaidUnreadable` | le mot attendu manque ; remède de la fiche à essayer | P-44 |
| `Coquille2SeatTest#p6_aTakeInABrickIsCountedAtTheLengthHeard` | la barre dit « mesure 4.1/4 » (le temps en plus), le test ne lit que « 4/4 » | `28ef308ebc`, REP-GEL |
| `PieceSheetTest#deletingAPieceASongUsesTakesNothingOutOfTheSong` | l'écran dit « Pad A5 du Live », le test attend « Pad 5 » | `294391375a`, REP-GEL |
| `CountWordsTest#everyCountHasItsFormsInEveryLanguage` | dix pluriels absents en polonais et en arabe | `f38aa9f7f0` et `8cc94bff79`, P-44 |
| `CountWordsTest#aCountedWordGoesThroughThePluralRule` | `LivePadsCard.kt:130`, « Pas moins de %1$d pads » | `997dc4b268`, P-20 |

Sur les 156 classes de tests neuves ou changées des seize lots, même arbre : 569 tests, 568 verts, un rouge non annoncé, `P20HelpLabelsTest#structure` : l'étiquette d'aide « projets » couvre 15 % du bouton d'enregistrement (limite 13,5 %). Il revient à chaque passage (3 sur 3) et il est vert sur P-20 seul (`db2024531f`) : il naît donc du mélange. Commit fautif en cours de mesure.

## Entrées par le portail
Un lot à la fois, pré-vol PRÊT pour chacun après ses bases.

| Lot | Fusion dans le paquet |
|---|---|
| P-55 | `862b682fdc` |
| P-47 | `23fd05eda1` |
| P-44 | `bf80e7eca4` |
| P-58 | `60036e117e` |
| REP-GEL | `b7e11d8bb5` |
| P-24 | `f6f1be6f77` |
| REP-GEL-2 | `32cba93428` |
| P-17 | `8cde86b854` |
| P-48 | `6b791f6535` |
| P-25 | `8b6eeaa5a6` |
| P-23 | `b936f3d50d` |
| P-20 | `7c6e82b32d` |
| P-26 | `3eed1967ec` |
| P-21 | `531d26701b` |
| P-65 | `8df63786b8` |
| P-31 | `1a92c7e2d4` |
| P-11 | `2eaaf757aa` |

P-47 a d'abord été refusé quand trois lots étaient présentés ensemble : ligne gardée dans `registre-echecs.tsv`, puis passé seul. P-48 : la branche distante `eq/p-zones` était signalée ; le chef a dit de la garder, pour elle seule.

P-31, premier pré-vol RECALÉ pour deux raisons de forme, toutes deux de ce paquet et non du lot : des changements de tests non commités dans son arbre, et l'ancienne relecture rangée à part (`p-31-relecture-1.md`) après le commit relu. L'ajout est relu à son tour.

## Balayages du tuto par lot
P-55, P-26, P-21 et P-65, chacun sur sa branche relayée : 0 bloqué, 0 grave, 27 finitions. Le balayage de la tête finale reste à jouer.

## P-11, dix-septième lot
Resté dehors d'abord (`EN-COURS.md` de l'intégration, 2027-01-02 à 03:35Z, `506b700600` : « P-11 n'entre pas »), puis demandé par le chef à 04:31Z, une fois fini et vérifié (`c1a1f88d7c`).
- Tête reçue : `1a42744df169c0cb5a1a5b1d45440b4f880dc999` ; relais `dc52926c3c`, deux conflits annoncés seulement (`tuto-sweep/rapport.md`, `garde-classes.txt`).
- Relecture neuve de la fusion : 0 bloquant, 0 grave. À jouer sur la tête : `P20MixFaderTest` (le panneau du tuto passe autrement sur deux rangées).
- Balayage du tuto sur le relais : 0 bloqué, 0 grave, 27 finitions ; relu, 0 bloquant, 0 grave.
- Pré-vol PRÊT, portail passé au premier essai.
- Dettes : trois verts sans preuve, annulés ensuite par le lot (`0dff911291`, `ff396ca12d`, `7a0c4d7bd6`).

## Décisions du chef (2027-01-02, 04:28Z et 04:31Z)
- Les cinq rouges ci-dessous vont à un lot à part, REP-PAQUET-57 (`eq/rep-paquet-57`, parti de `804451979`) ; il entre ici avant le pré-vol large. Pas de CI avant.
- Le juge ne monte pas : on rejoue de vraies vieilles dettes, avec preuve.
- V1-168 (P-31) reste ouvert, pour le lot suivant.

## Rouges sur la tête à seize lots
`e160dcaf23`, remèdes compris : 140 tests, 5 rouges, 2 sautés (`drive`). `P44OpeningTest`, `P57*` et les autres classes annoncées sont vertes. Les deux premiers commits et le dernier sont mesurés : vert sur le parent, rouge sur le commit. `CountWordsTest` était déjà rouge avant les siens, pour d'autres phrases (dont `RvmPackImport.kt:113`, réparée depuis) : ce qui est constaté, c'est que chaque phrase fautive y apparaît avec le commit nommé. Le parent de `8cc94bff79` ne compile pas ; sa phrase est absente du commit d'avant par lecture.

| Rouge | Commit | Lot |
|---|---|---|
| `PieceSheetTest#deletingAPieceASongUsesTakesNothingOutOfTheSong` | `294391375a` | REP-GEL |
| `Coquille2SeatTest#p6_aTakeInABrickIsCountedAtTheLengthHeard` | `28ef308ebc` | REP-GEL |
| `CountWordsTest#everyCountHasItsFormsInEveryLanguage` | `8cc94bff79` puis `f38aa9f7f0` (cinq formes chacun) | P-44 |
| `CountWordsTest#aCountedWordGoesThroughThePluralRule` | `997dc4b268` | P-20 |
| `P20HelpLabelsTest#structure` | `e4b9df2035` avec P-20 (vert sans ce commit, rouge avec) | P-17 et P-20 ensemble |

## Juge
1175 au départ ; 1191 mesuré sur la pile entière des relais (`5f54083094`) : 16 « rouge sans vert ». Quatorze viennent de REP-GEL et P-55, deux de P-48 (`6f8486b385`, `9e2f68dea0`). Treize des quatorze sont un même test rouge réécrit plusieurs fois : le vert existe, il n'en ferme qu'un. Impayables tels quels, rien n'a été fabriqué.

À seize lots, sur `e160dcaf23` : **1207** = 1175 + 16 fusions sans trace, que le morceau « traces » doit solder, + les mêmes 16 « rouge sans vert ».

À dix-sept lots, sur `a8b8e5b32d` et les preuves suivantes : **1177** mesuré = 1160 + 17 fusions sans trace, que « traces » doit encore solder (attendu, pas constaté). P-11 y ajoute deux « rouge sans vert » (`03192aa1b3`, `b535170d78`) et un vert sans rouge (`f3112227d5`) ; les trois verts annoncés par sa fiche n'y figurent pas sous ces noms.

Dettes payées : 19 vieux verts, rejoués rouges sur leur parent et verts sur eux-mêmes (`rouges-constates/`), 5 en Python, 14 dans le modèle. Essayées et laissées en dette :
- `53213d060b` et `1ca3fc6903` : le vert change aussi le test nommé, la preuve est refusée par le juge.
- `cc094f47a1` : encore rouge sur le vert lui-même.

Relecture neuve des 19 : 0 bloquant, 0 grave, cinq réserves mineures (`docs/audits/ultra/paquet-57-preuves-relecture.md`), dont deux décomptes de `rouge.txt` qui comptent des lignes de XML et non des tests (`229b144235`, `231663c47e`), et quatre preuves qui ne couvrent qu'une partie de leur vert.

## Après P-11
Sur `a467b15bd1` : `P20MixFaderTest` et les sept classes `P11*`, 74 tests, 0 rouge, 0 sauté. Leurs durées sont mesurées, à écrire dans `test-durations.tsv` après l'entrée de REP-PAQUET-57.

## Remèdes de tests
Trois passages de 85 tests chacun : `P44OpeningTest` et les classes `P57*` vertes les trois fois ; seul rouge, `P20HelpLabelsTest#structure` ci-dessus.

## Dettes notées à l'entrée
- Verts `983ae6a414` et `45b013ccd1` de P-25 : leur parent ne compile pas seul, pas de rouge rejouable.
- Verts de P-24 sans preuve (`92a21ac60c`, `82dae2756f`, `5e711f73e3`) : annulés et refaits avec preuve (`e0860e6e45`, `5e1dae7da6`, `2495a7c2c8`).

## REP-PAQUET-57, dix-huitième lot
Entré par le portail : `037f5a0216` (sha vérifié par le chef) fusionné en `f0c9fd0daa`, sans conflit ni relais ; tête `76a448409e`. Rapport : `docs/audits/ultra/rep-paquet-57-rapport.md`.

Deux rouges hérités restent, rendus par le chef au même lot pour une deuxième passe, non réparés ici :
- `RepT17RetourRougesTest#t17_20_backFromTheLibraryGivesChangeTheSoundBack`
- `F58HindiSimpleTest#hindiSimpleModeSaysTheseWordsInEverydayHindi`

Pas de CI avant elle. En attendant, sur `76a448409e` : garde-transverse, `:project-model:test` entier, classes de `garde-classes.txt`, puis classes filtrées des lots, pour trouver d'un coup tout autre rouge. Ces passages ne comptent pas comme morceaux de la porte large : la deuxième passe les périmera.

### Résultats (code de `76a448409e`)
| Passage | Tests | Rouges | Sautés |
|---|---|---|---|
| garde-transverse, 48 classes | 757 | 0 | 27 |
| `:project-model:test` entier | 2780 | 1 (`F58HindiSimpleTest`, connu) | 1 |
| classes de `garde-classes.txt`, 64 | 991 | **2, neufs** | 8 |
| classes filtrées des lots, 137 | 611 | 0 | 1 |
| `*P17*`, `*RepMorceauTimelineTest`, `RepT17RetourRougesTest`, avec les deux L31 | 80 | 3 : `t17_20` (connu) et les deux neufs | 2 |

Deux rouges neufs, constants (rejoués seuls, encore rouges) :
- `guide.L31GuideMelodyInReachTest#frenchPhoneAt200` : « nothing to touch: wizard_style_techno »
- `guide.L31PlusTilesSeenTest#hindiSmallPhoneAt200` : « nothing to touch: wizard_style_choose_techno »

Commit fautif mesuré : `1106c82748` (P-26, V2-319), la ligne « Le Guide t'accompagne… » dans l'en-tête de `WizardScreen.kt`. Vert sur son parent `6aaf152eda`, rouge sur lui, vert sur la tête quand cette seule ligne n'est pas montrée (atelier jetable). Dans les deux, à 200 %, le morceau est déjà ouvert sur le Rythme alors que le test cherche encore le style. Lecture, pas mesure : la ligne descend la liste, et le toucher du test tombe sur un autre bouton, sans doute « Créer et écouter ». Reste à trancher par la réparation : le test vise mal, ou la page gêne aussi un vrai doigt à 200 %.

## REP-PAQUET-57, deuxième passe
Entrée par le portail : `7c9cd2c3ad` (sha vérifié par le chef) fusionné en `d143b3643a`, sans conflit ; tête `5414a2cdb0`. Sur cette tête : `RepT17RetourRougesTest`, `F58HindiSimpleTest` et les autres tests de langue du modèle, `CountWordsTest`, `P20HelpLabelsTest`, `PieceSheetTest`, `Coquille2SeatTest` : 235 tests, 0 rouge, 1 sauté. `shards.py selftest` : OK.

Restent les deux rouges L31 (V2-319, `1106c82748`). Pas de CI tant qu'ils sont là (consigne du chef : « Un autre rouge : entre quand même ce sha, et envoie-moi la liste, sans CI »).
