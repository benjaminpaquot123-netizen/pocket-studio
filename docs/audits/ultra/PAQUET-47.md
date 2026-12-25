# Paquet 47 (grand train) : ENTRÉ, avec un rouge connu (Pad Live)

Entré dans l'intégration le 2026-12-23 à 13:06:20Z (a4433e741, qui contient la tête e703b6b1b), sur le « 1a » de Benjamin.
Du début à l'entrée : 22 h 59 pour 28 lots. Durées et comparaison en fin de fichier.

Branche `eq/paquet-47`, porte large (`porte-paquet.sh --large`, `PS_JUGE_BOOST=1`).

## Lots entrés, dans l'ordre

| Lot | Sha du lot |
|---|---|
| banc-rejeux | `b57ac7a9607f12d92a56bd8adf3774c5f0d8e2b0` |
| banc-relance | `0dcbaf960a06326093b7f66bcc7d94ecbe1caa87` |
| banc-instables | `e1190e8a2ad022782af7593c8cd1d97b63bad3e9` |
| morceau | `6cef10592815c25faba8f76ef2075fcbacf0d057` |
| robot | `be6d4703690ca1f986c744231b444b9b7023f1fe` |
| tests | `4edbfee9f177cb51e88c80b6caf6c09f67cffa14` |
| mix | `cbe558c6a63c18aacac845677de95af3d2d77de9` |
| coupe | `dcb667a39afbb223dca8944cf1365bdda2c9be79` |
| partage | `8c883711a04686125b5ef56f4c8e06f4c60905b5` |
| t17-petits | `5856d8fadb031c04e19880eb89b6f1a88f88a992` |
| accueil | `d5c4442af147ddc9df6e354711968c38d8ba23b1` |
| t17-prises | `8467d85354dd8d11aa04ee3e42074a56edc4e3f4` |
| aide | `bd40124ed365bfafc9b7509c9ce2fe3994c08e7c` |
| mots | `b762410ffb9a289b3a8891dd490396598e4107b8` |
| t17-mots | `87df11e80cebac4a12ac95cd427112787322f261` |
| t17-remix | `9e332b0c9d89fee3f90037001474b7745702b4db` |
| t17-padlive | `9afc7e34907253ed873d6add32e5c35f73a193fc` |
| t17-partage | `90405b0b443f693d3eeefa79929a7f9215d1c895` |
| barres | `61de32f365a90be46d473a3da26aeaf4c3af644a` |
| t17-live | `24be4a252ee7eebe58c503e3cbc915c311a5b532` |
| tuto-2 | `554ad6ece086ddfacdaf6d7cc8f89a14a02eced4` |
| restes-a | `18fd637c405aeebb2ffe877215627d391034be29` |
| restes-c | `089568523e3f3774776d814f1b0cce8734bd73ae` |
| tuto-3 | `d1dfc38c37903895dc9fb887f970bb7fc371e0a0` |
| synthe | `3d27e42499c8b4e781e45f975f7191cb586b938e` |
| banc-fusion | `8174123fa1629920c74095a3d5cfdffa7b598555` (à la main) |
| banc-etiquette | `65705a27f3d4afb083ffcaf8c12b2d96ff70955f` (à la main) |
| acid-coreen | `836b6fc45ea490f0dde614a6c07ac6b5cb0e4dfd` (à la main) |
| tuto-3, seconde entrée | `11ba4ab985585a80187a8a8afd6f8fc913e3f954` (par la porte, fusion `fb2a29dfb`) |
| aide, seconde entrée | `58be334a0565bcf066e526abf340c64d94213367` (par la porte, fusion `02555f5ec`) |
| t17-padlive, seconde entrée | `65e74d960fd20e83eefc6fd25950d5d93402017b` (par la porte, fusion `4a557fac0`) |

## Fusions à la main (huit pardons, accord de Benjamin du 2026-12-22)

| Fusion | Contenu | Raison |
|---|---|---|
| `fb616de948f390a777d839f1f7bb5fd95bbb770d` | porte large de7b9342b8f2cb04363f576be39bace13f4a590a | demande du chef |
| `55d27edebe31287c77ddb6c5467832238f1bb3aa` | socle du paquet 43, 87921097 | base commune des lots réparés |
| `ea7954f9f40eff2bb1cd324032a8c2df8c7f006e` | banc-fusion | seul refus : shards.py partagé avec tuto-3 |
| `32129209483417e5a59f460c7254abd4f485ab6e` | banc-etiquette | seul refus : garde-classes.txt partagé avec acid-coreen |
| `dbb5ddd255a9f258264a1a15dfe0e7fe6495d70e` | acid-coreen | seul refus : AcidScreen.kt partagé avec synthe, passé après |
| `1185b10d3110e5d8897d3f6629b416eadab943cc` | paquet 46, 4e97f0f6 | accord du chef ; ses traces ne sont pas une preuve |
| `eaf60bd6b1489e19b9337cb1eda1108558d637a4` | paquet 43, ee4834c4 | demande du chef |
| `36e173905242a53772808043750ed68828fc2426` | paquet 44, 53bd7bea | demande du chef |

Sans pardon nécessaire : 8ca102e47 (paquet 43, daa95ae5, un texte).

Fusions plus anciennes, reçues avec les paquets 43 et 46 : `d4eeb6148`, `3e5b70a22`, `0ed4b101e`.
Reports d'assemblage écrits dans ce paquet : `4a359f2d1` et `697ea487f` (textes orphelins et phrases mortes du train).

## Porte large jouée sur d1ac28afe (avant les réparations)

| Morceau | Résultat | Durée |
|---|---|---|
| rejeux-1 | vert | 2304 s |
| filtres | vert, 460 classes, 2016 tests | 2856 s |
| prevol-modele | vert, 424 classes, 1694 tests | 305 s |
| prevol-classes | vert, 172 tests, 4 sautés | 996 s |
| prevol-garde | vert | 1061 s |
| traces | vert, 28 lots et la seconde entrée de tuto-3 | 6358 s |

Balayage du tuto : 0 chapitre bloqué, 0 grave, 32 finitions.

## CI d'éclaireur 1235 : rouge, trois tests

Run 51157930892, sur la branche `eq/paquet-47-eclaireur` créée pour elle, au sha d1ac28afe.
Réparés en place, sur décision du chef : d'autres lots sont empilés sur ces deux lots, les retirer en déferait d'autres.

| Test | Lot fautif | Réparation |
|---|---|---|
| `Lot6PadKeptBandTest#padsKeepSizeAndPlaceWhenTheKeptBandShows` | t17-padlive (rejoué rouge sur sa branche) | `0a9f0fb32` (rouge), `f6c621cd8` (vert), puis deux retouches de relecture ; entrée par la fusion `4a557fac0` |
| `GlossaryTest#everyTermIsListedOnceAndShort` | aide | `bc4985804` (rouge), `4e6b35415` (vert) ; entrée par la fusion `02555f5ec` |
| `ProjectsSafetyTest#aCopyOrAZipIsRefusedWhenTheOpenProjectCouldNotBeSaved` | barres et le report `697ea487f` | `925e0712740a3a48300cdc6085dc8e6bf1863002`, un mot du test |

La CI 1234 (run 51097496971), lancée trop tôt sur cd0506e7, a été annulée.

## Porte large, second passage, sur b429a16ed (après les réparations)

| Morceau | Résultat | Durée | Machine |
|---|---|---|---|
| rejeux-1 | vert | 2304 s | 1 |
| filtres | vert, 463 classes, 2023 tests | 2826 s | 2 |
| prevol-modele | vert, 424 classes, 1694 tests | 336 s | 2 |
| prevol-garde | vert, 48 classes, 754 tests | 1061 s | 2 |
| prevol-classes | vert | 935 s | 1 |
| traces | vert, les deux entrées neuves | 471 s | 1 |
| prevol-controles | VERT, sur e703b6b1b (accord de Benjamin « 1a », 2026-12-23, base rouge) | 729 s | paquet |

Raccord d'assemblage : `c2e2063e9`. `test_garde_transverse.sh` avait 7 rouges depuis la fusion de banc-etiquette avec la
porte large ; aucune CI ne joue ce test. 0 rouge depuis, aucun contrôle assoupli.
Les trois classes rouges de la CI 1235 sont entrées dans `garde-classes.txt` (`855c97ca9`).

## CI complète 1236 : ROUGE, 14 cas, une seule cause

Run 51323752768, sha e703b6b1b, lancée à 11:43:14Z, finie vers 12:12Z (29 min). 19 jobs verts,
3 rouges : tests 8/9, tests 9/9, et « Build, unit tests, screenshots », rouge à cause des deux autres.
Aucune relance : le rouge est le même ici et sur GitHub.

| Classe (`screenFits`) | Cas rouges |
|---|---|
| CaptureMatrixPhone360Test | 12 : padlive fr, de, it, pl, tr, id, hi, ar, ja, ko, zh-CN, pseudo (taille 1.0) |
| CaptureMatrixPhone411Test | 1 : padlive en, taille 1.3 |
| CaptureMatrixTablet8Test | 1 : padlive es, taille 1.0 |

Extrait (phone360 fr) : « OVERLAP « Pad Live » over « ● REC : ta perf, dans Morceau · En dessous : ta boucle… » (22 x 23 dp) ».
Lot fautif, prouvé : seconde entrée de REP-T17-PADLIVE (`4a557fac0`). Les six classes CaptureMatrix, 470 cas :
0 rouge sur 01b812725 (juste avant), 14 sur e703b6b1b.
Cause probable, lue et non prouvée : `PadLiveUpright` mesure la ligne des deux prises sans la poser quand
elle ne tient pas ; elle reste dans l'arbre des tests, par-dessus le titre.
Réparation ouverte à part par le chef : `eq/rep-t17-padlive-2`, partie de e703b6b1b.
Les trois classes manquent à `garde-classes.txt` : reste à faire.

## Restes

- T17-55 (t17-padlive) : tenu en partie, la ligne des prises ne s'affiche pas sur plusieurs téléphones courants.
- Pad Live sur écran court : « Perf gardée » prend encore la place des pads, comme avant.

- « 1 » pâli par le fondu de défilement dans la grille : contraste 2,82:1.
- Relecture de tuto-3 : seize numéros exigés présents par le test, pas forcément visibles à l'écran ; à 320 dp deux numéros se frôlent (calculé).
- `verifie-chantier.py` : 4 min 15 par passage, surtout `_named_in` qui recompile ses expressions ; piste pour un lot du banc, gain non mesuré.

- T17-33 (synthe) : tenté en partie. La grille perd jusqu'à 98 dp à petite taille ou à 130 % (calculé, pas mesuré).
- Rapport de synthe : « environ 98 dp » vaut « jusqu'à 98 dp » (0 à taille normale).
- Siège de contrôle du tuto : couvert par le mode boost, dû à la vérification de fin.

## Durées du paquet 47 : MESURÉ

Heures UTC, lues dans le journal git, les tampons de la porte et GitHub. Début : ouverture de la discussion.

| Étape | De | À | Durée |
|---|---|---|---|
| Assemblage des 28 lots (première à dernière fusion de lot) | 22/12 15:12 | 15:32 | 20 min |
| Autres fusions à la main et pardons | 15:32 | 16:03 | 31 min |
| Porte, premier passage (d1ac28afe), somme des morceaux | | | 13 880 s, 3 h 51 |
| CI d'éclaireur 1235 (rouge, trois tests) | 20:09:31 | 20:40:14 | 30 min 43 s |
| Réparations des trois rouges et raccord | 20:40 | 22:45 | 2 h 05 |
| Porte, second passage (b429a16ed), somme des morceaux | | | 7 933 s, 2 h 12 |
| Le même second passage, à l'horloge, deux machines | 22:45:27 | 23/12 00:05:53 | 1 h 20 |
| Attente : base rouge, décision de Benjamin | 00:05:53 | 11:23:39 | 11 h 18 |
| prevol-controles (e703b6b1b) | | | 729 s, 12 min |
| CI complète 1236 (rouge, 14 cas) | 11:43:14 | 12:11:55 | 28 min 41 s |
| Attente : décision d'entrer malgré ce rouge | 12:11:55 | 13:06:20 | 54 min |
| **Total, du début à l'entrée** | 22/12 14:07:41 | 23/12 13:06:20 | **22 h 58 min 39 s** |
| Total sans les deux attentes | | | 10 h 46 |

Les lignes ne s'additionnent pas : des morceaux tournaient côte à côte, sur trois machines au premier passage.
La durée de chaque morceau est dans les deux tableaux de porte plus haut.
Passages repris : les six morceaux du premier passage ont été rejoués après les réparations (le code avait changé) ;
seules les traces ont été reprises en partie (deux entrées neuves, 471 s au lieu de 6358 s). Prix de la reprise : 2 h 12 de machine.
Temps de porte total, prevol-controles compris : 22 542 s, soit 6 h 16 de machine.
La CI 1234, lancée trop tôt puis annulée (9 min), n'a rien apporté.

## Comparaison avec les paquets 42 à 44

### Mesuré (puis divisé par le nombre de lots)

| Paquet | Lots | Ouverture → entrée | Portail ou porte | Par lot |
|---|---|---|---|---|
| 42 | 3 | 01:59 → 07:32, 5 h 33 ; CI 1230 rouge ensuite, rentré corrigé à 12:12 | 330 min, un lot après l'autre | 110 min |
| 43 | 3 | ouvert à 02:28, jamais entré seul : ses trois lots sont dans les 28 du 47 | 110 min, passe commune seule (son premier portail lot par lot, 02:33 → 07:40, en plus) | 37 min |
| 44 | 3 | 03:02 → 12:12, 9 h 10 | 135 min, passages repris compris | 45 min |
| 47 | 28 | 22 h 59 | 376 min de machine, reprise et pré-vol compris | **13 min** |

Du début à l'entrée, par lot : 111 min pour le 42 (première entrée), 183 min pour le 44, 49 min pour le 47 (23 min sans les attentes).

Limites : la porte du 47 est comptée en temps de machine et comprend son pré-vol ; les chiffres des 42 à 44 viennent de
leurs rapports et ne comptent pas le pré-vol (21 à 25 min chacun, `METHODE-RAPIDE.md`). Les lots n'ont pas la même taille.
Les 42 à 44 avançaient en même temps : leurs durées ne s'additionnent pas.

### Estimé (calcul, jamais joué)

- Portail : 28 lots au rythme du 44 (45 min par lot) auraient pris 21 h. La porte large en a pris 6 h 16 : gain estimé
  d'environ **14 h 45 de portail**. Au rythme de la passe commune du 43 (37 min), le gain tombe à environ 11 h ; au rythme
  du 42 (110 min), il monte à environ 45 h.
- Du début à l'entrée : aucun gain chiffré. Le 47 a duré plus longtemps que chacun des 42 et 44, et on ne sait pas combien de
  paquets de trois auraient avancé ensemble. Son avantage est le nombre de lots entrés, pas la durée.
- Ce qui a coûté le plus : les deux attentes de décision, 12 h 12 sur 22 h 59, soit 53 % (mesuré). Ensuite la reprise après la
  CI 1235, environ 3 h 25 de 20:40 à 00:05 (mesuré) ; sans les trois rouges, elle disparaissait (estimé).

## Ce qui n'est pas vert

- CI 1236 : 14 cas CaptureMatrix, tous Pad Live ; le paquet est entré avec ce rouge connu, sur le « 1a » de Benjamin.
  Réparation à part : `eq/rep-t17-padlive-2`.
- À faire par un prochain lot : ajouter CaptureMatrixPhone360Test, CaptureMatrixPhone411Test et CaptureMatrixTablet8Test à
  `scripts/bench/garde-classes.txt` (pas fait ici, textes seuls).
- `test_garde_transverse.sh` n'est joué par aucune CI.
- La branche `eq/paquet-47-eclaireur` (d1ac28afe) existe encore : à supprimer sur accord du chef.
