# Tour 18 : preuve de la couverture

Écrit par `couverture.py` ; ne pas retoucher à la main. Le détail, fonction par fonction : `couverture.tsv`.

| Règle | Demandé | Obtenu |
|---|---|---|
| Fonctions jouables vues | toutes (596) | 596 |
| Sièges par fonction | 2 au moins | 2 au moins, 3.0 en moyenne |
| Sièges par fonction essentielle (88) | 5 au moins | 5 au moins |
| Niveaux par fonction essentielle | 2 au moins | 2 au moins |
| Fonctions par siège | 3 à 6 | 5 à 6 |

Pas jouables au banc : 35 fonctions, listées à la fin de `FONCTIONS.md` pour le téléphone de Benjamin.

## Ce que chaque paquet apporte

« Notée » = vue par 2 sièges au moins depuis le premier paquet : `verdicts.py` peut alors rendre son verdict.

| Après le paquet | Sièges | Gestes | Fonctions vues | Fonctions notées | Essentielles notées | Essentielles à 5 sièges |
|---|---|---|---|---|---|---|
| 1 | 60 | 8240 | 275 | 69 (11 %) | 68 sur 88 | 0 |
| 2 | 120 | 16420 | 508 | 120 (20 %) | 87 sur 88 | 7 |
| 3 | 180 | 24560 | 592 | 258 (43 %) | 88 sur 88 | 44 |
| 4 | 240 | 32800 | 596 | 477 (80 %) | 88 sur 88 | 66 |
| 5 | 300 | 41800 | 596 | 596 (100 %) | 88 sur 88 | 88 |

## Le mélange

| Paquet | Niveau 0 | 1 | 2 | 3 | 4 | Simple | Pro | Premier lancement | Langues | Appareils |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | 2 | 14 | 17 | 16 | 11 | 22 | 36 | 2 | 15 | 7 |
| 2 | 1 | 14 | 18 | 16 | 11 | 26 | 34 | 0 | 15 | 7 |
| 3 | 7 | 13 | 17 | 12 | 11 | 35 | 25 | 0 | 15 | 7 |
| 4 | 3 | 14 | 18 | 14 | 11 | 31 | 27 | 2 | 15 | 7 |
| 5 | 16 | 12 | 12 | 16 | 4 | 34 | 24 | 2 | 15 | 7 |

Langues sur les 300 : fr 90, nl 15, hi 15, tr 15, zh-CN 15, id 15, ja 15, pt-BR 15, ko 15, es 15, en 15, ar 15, de 15, it 15, pl 15.

Appareils : phone 110, phone411 50, phone360 50, tablet8 25, foldable 25, tablet11Land 20, phoneLand 20.

Police du téléphone : 100 % 225, 130 % 55, 200 % 20.
