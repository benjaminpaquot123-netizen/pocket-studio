# REP-BANC-SIEGES : relecture neuve

Relecteur : agent neuf, lecture seule, qui n'a pas écrit le code ; aucun test ni gradle lancé par lui, seulement `shards.py selftest` et `policy` (OK) et la lecture des résultats. Quatre passages : 261834f4, a9a1832b, fa5c919c, puis 2e6917a6 (docs seulement depuis fa5c919c).

relu : 2e6917a6664e942d3fc96742c3864957b58fd420

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | moyen | `BenchEngine.kt` : un ps_render figé n'était plus signalé. | corrigé (arrêté à 5 min, dit) |
| 2 | moyen | `HumanTester.kt` : l'attente d'ouverture après un geste était muette. | corrigé (écrite au journal) |
| 3 | moyen | `exportSeconds` : « N vraies secondes au plus » était faux. | corrigé (temps réel) |
| 4 | moyen | Rapport : un rendu simulé présenté comme un vrai. | corrigé |
| 5 | mineur | `RepBancSiegesScreenTest`, test « au repos » : faux rouge possible si le geste dépasse 10 s. | en partie, écrit au rapport |
| 6 | mineur | Boucle active non arrêtée en fin de test. | corrigé |
| 7 | mineur | ps_render orphelin possible après une interruption. | corrigé |
| 8 | mineur | Compteur du banc arrêté à 98 % vers 80 s de rendu. | ouvert, écrit au rapport |
| 9 | mineur | Notes en pointillé comptées hors des rangées dessinées. | corrigé |
| 10 | mineur | Rapport : source d'une règle non citée. | corrigé |
| 11 | mineur | Le self-test ne joue pas les classes `RepBancSieges*`. | ouvert, écrit au rapport (la CI les joue) |
| 12 | mineur | `RepBancSiegesScreenTest`, test « banc occupé » : faux rouge si le geste est lent. | corrigé en dd127c2c |
| 13 | mineur | Le temps d'attente écrit comptait aussi la recherche de l'écran. | corrigé en dd127c2c |
| 14 | mineur | Même test que 12 : si le geste dépasse à lui seul 10 s, il est vert sans rien prouver (la ligne « MESURE T12-50 » le montre). | ouvert |
| 15 | mineur | `openingWaited` garde la valeur précédente si un geste lève une exception ; sans effet aujourd'hui. | ouvert |

Reste avant l'entrée, hors du code du lot : le self-test du banc est rouge dans le dépôt (391 verts, 1 rouge : `BenchShareMenuPicksTest#drive`, saut absent de `scripts/bench/selftest-sauts-connus.txt`, fichier hors de la fiche). Le vert avec la ligne en plus n'est prouvé que par un verdict rejoué sur une copie, pas par un self-test complet.

Vérifié sans rien à signaler : aucun test sauté ni perdu, aucun fichier hors de la fiche, sections du rapport exactes, ni donnée privée, ni secret, ni audio.

Verdict : 0 bloquant, 0 grave
