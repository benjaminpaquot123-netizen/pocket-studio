# Paquet 47 (grand train) : ÉTAT EN COURS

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
| prevol-controles | pas joué : attend l'intégration réparée | | |

Raccord d'assemblage : `c2e2063e9`. `test_garde_transverse.sh` avait 7 rouges depuis la fusion de banc-etiquette avec la
porte large ; aucune CI ne joue ce test. 0 rouge depuis, aucun contrôle assoupli.
Les trois classes rouges de la CI 1235 sont entrées dans `garde-classes.txt` (`855c97ca9`).

CI complète finale : pas encore lancée, la base (intégration) est rouge.

## Restes

- T17-55 (t17-padlive) : tenu en partie, la ligne des prises ne s'affiche pas sur plusieurs téléphones courants.
- Pad Live sur écran court : « Perf gardée » prend encore la place des pads, comme avant.

- « 1 » pâli par le fondu de défilement dans la grille : contraste 2,82:1.
- Relecture de tuto-3 : seize numéros exigés présents par le test, pas forcément visibles à l'écran ; à 320 dp deux numéros se frôlent (calculé).
- `verifie-chantier.py` : 4 min 15 par passage, surtout `_named_in` qui recompile ses expressions ; piste pour un lot du banc, gain non mesuré.

- T17-33 (synthe) : tenté en partie. La grille perd jusqu'à 98 dp à petite taille ou à 130 % (calculé, pas mesuré).
- Rapport de synthe : « environ 98 dp » vaut « jusqu'à 98 dp » (0 à taille normale).
- Siège de contrôle du tuto : couvert par le mode boost, dû à la vérification de fin.
