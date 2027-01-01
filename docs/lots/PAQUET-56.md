# Paquet 56

Branche `eq/paquet-56`, départ b83ea458bee0c79d4fc3f63b1be56fdafc7a8f71 (paquet 55 entré, CI 1253 verte). Tenu au fil de l'eau.

## Départ
- Les 14 têtes de la fiche sont celles des branches distantes (vérifié une par une).
- Juge sur la base, sans résumé de self-test : **1180 écarts** (l'outil recopie 1179 de la dernière trace ; écart expliqué dans `PAQUET-55.md`).

| Lot | Tête reçue |
|---|---|
| T18-09 | `c30aa921f56c0da4a50a1736cc6cbd99d09d4e8b` |
| T18-15 | `193aefc1ba73336ec58cfc85e34718e795c0a1eb` |
| T18-18 | `9e6764945e93fe45a5b51a21384928ed7c3ce6b6` |
| P-35 | `a8e6c471de484ee72f8089d70f22479b987f5c33` |
| P-40 | `f56ae578ab0b4c995007b082878feecd4eb0a3bf` |
| P-68 | `8bfd47063e40255abf5f100594360fb2de2b3fe3` |
| T18-12 | `6d9808656a4c7f11a2a2f8ccd893194c45e86718` |
| P-49 | `f8503a6a5917775fe30c6fe3636df96c6c62299a` |
| P-14 | `354100433e6834c7a7086910c37f0f9fca5e9bd0` |
| P-41 | `4b9459dcd72836fc8da9a5b977d904f430ade752` |
| P-08 | `125cc367261f4375f27fe7f2d0507d4e94e6f756` |
| P-36 | `2c4baa84b13286b81d32bca958ea6587d1b7ee34` |
| P-10 | `d5923decd4adfc41341074df5a66ae52b5dc9643` |
| P-42 | `b33834fcb6e2e84def02a9682945b6b513b89d2e` |
| P-57 (ajouté par le chef en route) | `34713fdd33bd2e9a6feb1244a830b9c13a08bf7b` |

## Ascendance constatée
T18-12 contient T18-09 ; P-49 contient T18-15 et P-68 ; P-14 contient les huit autres lots de la pile. Les cinq lots à part n'en contiennent aucun.

## Pré-vol de chaque lot seul sur la base de départ
PRÊT : P-40, P-36, P-42. Les 11 autres sont refusés ; un refus n'est dit « dû aux bases » que s'il disparaît une fois les bases entrées.

## Ordre
Changé par rapport à la proposition de la fiche :
1. P-40, P-36 et P-42 d'abord : PRÊTS sans relais. P-42 avant P-68 et P-41, qui ont de toute façon besoin d'un relais.
2. T18-09, T18-12, T18-18, puis T18-15 : T18-12 contient T18-09, et T18-15 partage des fichiers avec les trois autres.
3. P-35, P-41, P-08, P-10, puis P-68 ; enfin P-49 (contient T18-15 et P-68) et P-14 (contient la pile).

Une porte lit d'abord les branches distantes : celle de T18-09, seule, a été refusée une fois (`RhythmViewModel.kt` partagé avec l'ancienne tête de T18-15). Rien n'a été fusionné. Les relais testés sont poussés avant de la rejouer.

## Entrées
| Rang | Lot | Entrée | Relais | Juge après |
|---|---|---|---|---|
| 1 | P-40 | `b1ed04314b` | aucun | mesuré avec les deux suivants |
| 2 | P-36 | `b8eed0635b` | aucun | idem |
| 3 | P-42 | `64d671229a` | aucun | 1186 : 3 « fusion sans trace » (soldées par le morceau `traces`) et 3 de P-42 |
| 4 | T18-09 | `0f5bac5967` | aucun (porte rejouée une fois ses voisins poussés) | mesuré avec les suivants |
| 5 | T18-12 | `3ce4687357` | oui : 119 tests, 0 rouge, 1 sauté ; balayage du tuto neuf, 0 bloqué, 0 grave | idem |
| 6 | T18-18 | `b6f82cc938` | oui, joué avec T18-15 | idem |
| 7 | T18-15 | `3bb91b7e17` | oui : 150 tests, 0 rouge, 1 sauté | 1196 : 7 « fusion sans trace » et 9 dettes |
| 8 | P-35 | `c36963eb2b` | oui : 55 tests, 0 rouge, 0 sauté | mesuré avec les suivants |
| 9 | P-08 | `9d39b7e54b` | oui : 128 tests, 0 rouge, 0 sauté | idem |
| 10 | P-41 | `06b894d45d` | oui : 103 tests, 0 rouge | idem |
| 11 | P-10 | `65075a1d46` | oui : 109 tests, 0 rouge, 1 sauté (`RemixLeftThumbSeatTest`) | idem |
| 12 | P-68 | `77dea8c4d9` | oui : 31 tests et 120 du modèle, 0 rouge ; balayage du tuto neuf, 0 bloqué, 0 grave | 1208 : 12 « fusion sans trace » et 16 dettes |
| 13 | P-49 | `dc857fc72f` | oui : 62 tests, 0 rouge | mesuré avec le suivant |
| 14 | P-14 | `d5c0e1240e` | oui : 279 tests, 0 rouge, 1 sauté ; 17 du modèle, 2 rouges attendus (formes plurielles pl et ar, ôtées par P-57) | 1210 : 14 « fusion sans trace » et les 16 mêmes dettes |
| 15 | P-57 | `656eea8666` | oui : 234 tests, 1 rouge connu (`CountWordsTest`, venu de P-41, réparé ci-dessous) ; 19 du modèle, 0 rouge | 1212 : 15 « fusion sans trace » et 17 dettes (en plus : `fe1558db47`) |

Chaque relais a sa relecture neuve (0 bloquant, 0 grave), écrite dans la relecture du lot, « Relais du paquet 56 ».

P-68 : première porte refusée, rien fusionné. `garde-classes.txt`, touché par ses seules fusions, manquait à sa liste « fichiers: » ; déclaré avec sa raison, puis PRÊT.

### Croisement trouvé au relais de P-49
Deux rouges dans `P49CutAskTest` (`#turnedInTheWorkshopTheCutComesBackWithItsTicks`, `#theTicksOfASongGoneAreNotPutOnAnother`). P-10 a voulu qu'un toucher sur la courbe ne coche plus rien (`06b4e61c65`) ; ces deux tests cochaient par là. L'appli garde les deux comportements ; seul le geste des tests change : ils cochent par le numéro du bout.
Ces tests mordent encore : deux sabotages de `RemixScreen.kt` sur le code du relais, joués puis retirés. Coches non reprises à l'atelier : `#turnedInTheWorkshopTheCutComesBackWithItsTicks` rouge. Coches d'un morceau posées sur un autre : `#theTicksOfASongGoneAreNotPutOnAnother` rouge. Chaque fois 25 tests, 1 rouge, celui-là.

## Juge : les dettes
Mesuré sur la pile entière (tête relayée de P-14, avec P-35, P-41, P-08, P-10, P-68) : 16 dettes neuves, hors fusions.
- P-42 : 8261393c97, 2de861d021, dc9ad4e34b.
- T18-12 : 7a59cde03b.
- T18-15 : 2cc497629f, 88af8f7793, 6552290d0b, be78acfddf, f90f923ff6.
- P-41 : 19adf5478e, 2248b6771c, 7ca4fb139b, e2c76f12cc, a2bbefb6c4, 007b091d22.
- P-08 : a5e892bec3.
Cause commune : le vert ne nomme pas le test de son rouge. Elles se paient comme au paquet 53 : de vieux couples rouge et vert, rejoués pour de vrai, test entier au parent puis au vert.

## Corrections du paquet
Relues à neuf : `docs/audits/ultra/paquet-56-corrections-relecture.md`, 0 bloquant, 0 grave, 2 mineurs.
- `abd00e129a` : `CountWordsTest` connaît la limite en minutes de l'import d'un pack (toujours 2, jamais 1) ; les 105 classes neuves ont leur durée mesurée. Plan relu : 9 lots de 26,7 min, 2785 classes attendues, aucune sans durée. `shards.py selftest` et `policy` verts.
- `70e1fae2c0` : `P38MidiImportTest`, remède de `p-14-rapport.md`. La lecture du fichier attend maintenant que la piste soit touchée, au lieu de courir contre le disque. Assertions inchangées.
- `9c7194106e` : l'intégration (`4b4b5e3e9e`, papiers seuls) fusionnée.

## Pour le chef
- S-t1804-3 (dit « non pris » par P-08) et S-77-1 (dit « non pris » par P-41) sont déjà traités par P-34, entré au paquet 55 : ne pas les rouvrir.
- Le commit 2329d196e4 de cette branche porte par erreur une ligne qui nomme un modèle. Ni amend ni force-push permis : il reste, dit ici.
