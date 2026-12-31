# Paquet 55

Branche `eq/paquet-55`, départ e2662ff56c46c640960bb3634bebaba6668ff2eb (code du paquet 54, CI 1251 verte). Tenu au fil de l'eau.

## Départ
- Les 18 têtes de la fiche sont celles des branches distantes (vérifié une par une).
- Juge sur la base : **1189 écarts** (conforme à l'annonce).

| Lot | Tête reçue |
|---|---|
| T18-11 | `7cf5cbe59d13249b2b78d92407dc023abcc1f338` |
| P-39 | `1202f2e2b10fb52b45ebfb3074849ee492353e31` |
| REP-RESTES-NOTES | `aa65d939996082d45bcb513b67359b3500cb5b66` |
| T18-14 | `ab2dff43c9f3461195b3ce03edb39ab523b3e68d` |
| REP-RESTES-MIX | `a3c3aae48c7ac169fa8ba37f0ca0b5eba1f528d9` |
| BENTEST-NEUF | `35ee03cf86ca45ec4b627dbeea0211e55b81566a` |
| BENTEST-SIMU | `7d06064b64d6bddf672262f3fb15aa5024fafd8e` |
| BENTEST-CMA47 | `b31bed85e7a23e69080682028918eb2f23b5c109` |
| BENTEST-SIMU2 | `038c1c17a16ef588db6a54ef954d1e8a6846e417` |
| REP-FILTRE | `d59f1528b7dc7aeef6ac9aa20913d96d0fc23d29` |
| REP-PAGE-AUDIO | `c943e4e56713bdbf69a083fbfeef4f74ef4463d9` |
| REP-RESTES-ECRANS | `8d251b2a975b28dcec688c60a288bf6f59db51ae` |
| REP-TUTO-6 | `78acbb98dbcf0533cd31b20c8b6c6f55d54905e4` |
| REP-TUTO-7 | `767d357ecb2ab13ccfde2da98099074f9f34a0cc` |
| P-34 | `942162519b53002aa60ee9340c7997291e07ee53` |
| P-06 | `b40b136b6ceac57f4958121385770a71a30a9156` |
| P-09 | `0558db13d975bbc9e3ae7fd577625a0101c3f3b6` |
| REP-DEMO | `60f12704ef077524f40a1c5f2f48b6616872d8e6` |

## Ascendance constatée
- T18-14 contient T18-11, P-39 et REP-RESTES-NOTES. BENTEST : NEUF, SIMU, CMA47, SIMU2, empilés dans cet ordre.
- REP-FILTRE contient T18-14, REP-RESTES-MIX et les quatre BENTEST. REP-PAGE-AUDIO ne contient que REP-RESTES-MIX.
- REP-RESTES-ECRANS contient les mêmes que REP-FILTRE, plus REP-PAGE-AUDIO, mais **pas** REP-FILTRE. REP-TUTO-6 contient tout, REP-TUTO-7 aussi.
- P-34, P-06, P-09, REP-DEMO, empilés ; REP-DEMO contient aussi T18-14.

## Pré-vol de chaque lot seul sur la base de départ
PRÊT : REP-RESTES-NOTES, P-34. Les 16 autres sont refusés ; un refus n'est dit « dû aux bases » que s'il disparaît une fois les bases entrées (voir « Entrées »).

## Entrées
| Rang | Lot | Entrée | Relais | Juge après |
|---|---|---|---|---|
| 1 | REP-RESTES-NOTES | ed39ba8fa0 | aucun | voir rang 2 |
| 2 | P-34 | 51c0a116c0 | aucun | 1193 (rangs 1 et 2 ensemble) |
| 3 | P-06 | 4689da4783 | aucun | voir rang 4 |
| 4 | P-09 | 994f0a0314 | aucun | 1196 (rangs 3 et 4 ensemble) |

Ordre changé : la colonne B d'abord, car T18-11 demandait un relais et P-39 est retenu.
Refus dus aux bases, constatés (disparus au pré-vol rejoué après la base) : les 12 preuves de rouge absentes et les fichiers hors liste de P-09, une fois P-06 entré.

## Juge : ce qui a monté (1189, puis 1196)
- 4 « fusion sans trace du portail » : une par entrée ; à revérifier après le morceau `traces`.
- `d3ea97e3dd` et `e723c11c5b` (P-34) : vert sans rouge du même test avant lui.
- `e6286fa899` (P-06) : rouge sans vert du même test après lui.

## Retenus
- P-39, refus de la porte à cause de `eq/p-40` seul (au travail) : « deux lots ouverts touchent « project-model/src/test/kotlin/com/pocketstudio/model/i18n/F60bTextsTest.kt » : eq/p-39 et eq/p-40 ; un fichier = un seul lot ouvert, le second attend l'entrée du premier ». Dit au chef ; remède proposé : `eq/p-40` fusionne la tête de `eq/p-39` (essai à blanc sans conflit). Retient aussi T18-14, REP-FILTRE, REP-RESTES-ECRANS, REP-TUTO-6, REP-TUTO-7, REP-DEMO.
- BENTEST-NEUF, refus à cause de `eq/bentest-v37` (et v374 à v377, anciennes versions de BenStudio Test) : demandé au chef si elles sont abandonnées.
