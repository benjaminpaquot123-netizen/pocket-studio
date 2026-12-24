# Paquet 50 : préparation (PRÉPA-50)

Notes seulement, jamais fusionnées. « Prêt » = `pre-vol.sh c18t NN` sur la tête poussée, contre l'accueil prévu au § 1.

| Lot | Tête | Pré-vol |
|---|---|---|
| 58 | 565eba5ea9bcbfc9fa10895c25489b776adc8d35 | RECALÉ (1 à corriger, 9 à voir). Ne rien lancer avant d'avoir corrigé. |
| 60 | 716f4107a6cb5d0432f99a4043f13a807f2d6dcb | RECALÉ (1 à corriger, 9 à voir). Ne rien lancer avant d'avoir corrigé. |
| 62 | 5307cea831a858377ea6962beaaa094a5406712c | RECALÉ (1 à corriger, 9 à voir). Ne rien lancer avant d'avoir corrigé. |
| 63 | a30ba0d9cff35ac36feb3b9cf06ef1a75520a5e1 | PRÊT (9 à voir). |
| 12 | e25e5560a23a998da762c1245b2aaf05062189bc | PRÊT (9 à voir). |
| 14 | d0d7de634148418c87162bb60047af4827274882 | PRÊT (9 à voir). |
| 30 | a73341a84859ce1e03d3fe74392de1a20c9096c9 | PRÊT (9 à voir). |
| 36 | (pas encore modifiée) | en attente |
| 59 | 28ea5cbb21b0b5e9a042985709a7a6513b60f3cf | RECALÉ (1 à corriger, 9 à voir). Ne rien lancer avant d'avoir corrigé. |
| 61 | 57f587ceefad2e2d25a6ddbcb02127f5e560d053 | RECALÉ (1 à corriger, 9 à voir). Ne rien lancer avant d'avoir corrigé. |
| 93 | f41a7de7732ac07542b1e8ca9678d3fd9a335014 | PRÊT (9 à voir). |
| 19 | 8a764ca4b2f7c46ed5f84217585f085d7e47a31f | PRÊT (9 à voir). |
| 92 | ee418de5dcd4dfd7b9a2d015e4f5981e8ab77357 | PRÊT (9 à voir). |
| 20 | 4976c91965daf54f7feab6fc13bc3210f898e79e | PRÊT (9 à voir). |
| 31 | babf63f869ce1e8d5a64d7167a9446bc75ee393e | PRÊT (9 à voir). |
| 70 | e416b44809e37686f893325fcc10c69fecd459b6 | PRÊT (9 à voir). |
| 46 | 71ba23107ddf907ffb72b42f7557622b17f3155c | PRÊT (9 à voir). |
| 48 | (pas encore modifiée) | en attente |
| 67 | 3b50f3c9dd4722b065b92d1a24e66c6dbd927de9 | PRÊT (9 à voir). |
| 21 | 74d45980ec044adae0fd6abb34f3491a5b4730a2 | PRÊT (9 à voir). |
| 75 | 355ef486e20c1020f02c267157e973a5ead4d8c5 | PRÊT (9 à voir). |
| 32 | fce71874a8fa584958c9c7578f0dd3d5bdd3f8eb | PRÊT (9 à voir). |
| 51 | f3019655dfc5d100133fe460a6a1acee4a207825 | PRÊT (9 à voir). |
| 34 | 9389e9d2ee789986da45c4586492a4b73d5631e8 | PRÊT (9 à voir). |
| 55 | 0ab8ed281b4b6ce0fd3056f804eb2c1c95739bed | PRÊT (9 à voir). |
| 27 | 3866c2c4f4849926c41c44db20ee915beeaf556d | PRÊT (9 à voir). |
| 37 | d4df58896cb3076d7cd4c64535e49b496e26e21a | PRÊT (9 à voir). |
| n1 | dbc5e933b735cdfc91252a27588fae9a9d95d80a | PRÊT (9 à voir). |
| 33 | 169683afecab0f0658cc795c4b4ad0b884a92fe4 | RECALÉ (1 à corriger, 9 à voir). Ne rien lancer avant d'avoir corrigé. |
| 53 | (pas encore modifiée) | RECALÉ (1 à corriger, 9 à voir). Ne rien lancer avant d'avoir corrigé. |
| 78 | a22f3d172fbcaeba2654483d3f853392b54ebc6b | PRÊT (9 à voir). |
| 50 | 5ed4d32059fc27397d936d954356a737b3bc5975 | PRÊT (9 à voir). |

## Notes

- 59 à 63 : relecture neuve des fusions de 01 et 10, 0 bloquant, 0 grave. Aucune compilation dans ces relectures : la CI du paquet reste à passer.
- 62, moteur, mesuré : couches d'un pad rogné de 50 à 75 %, échantillons entendus 1200 / 600 / 2400 avant, 1200 / 2400 / 9600 après.
- 58 : refusé pour `I18n.kt` partagé avec 48. Faux partage : le commit « zones 58 to 91 » existe en plusieurs copies. Essai en clone sur l'accueil ddde9a20bc : avec 48, 68 et 69 fusionnés à la tête de 10, `lots-ouverts.sh` ne voit plus aucun fichier commun (code 0). 48 est fait ; 68 est à PORTE-50 ; 69 attend une décision. Autre voie, non essayée : 58 après 48, 68 et 69.
- 61 : point moyen connu, antérieur (« Coller » peut enlever la dernière note de la mesure copiée, `NoteEdits.kt:151`).
- 33 : refusé pour `RemixScreen.kt`, partagé avec 57a (lot en vol, b33ce42b76 du 24 à 04:22). Vrai partage ; la fusion d'essai des deux n'a pas de conflit de code.
- 48 : tête de 10 fusionnée (68c6c55380), relue à neuf (0 bloquant, 0 grave), rapport complété (a3018bc78c) ; le siège de contrôle reste à jouer.
- Moyen connu, à voir avant la CI du paquet : `I18nCatalogTest#noTranslationIsLeftUnused` doit rester rouge (9 clés inutilisées selon la relecture de 48, test non lancé) ; `scripts/i18n/purge-orphans.py`.
- 59, 60, 61, 62 : relus, poussés, refusés sur l'ancien accueil par le même nœud (60 et 62 contre 26, `c18t_63.json` ; 59 et 61 contre 68, `I18n.kt`). PORTE-50 défait ce nœud par la branche de 08 (`PAQUET-50.md`).
- Copies de « zones 58 to 91 » à ne jamais prendre comme parent d'une fusion sans fichier changé : `113649d70d` (code de 59 derrière) et `d9a0510f2f` (code de 25 derrière). Saines : `2050eff07f`, `e97317c0ec`, `934d1c3683`, `ba248bc1f9`, `c160595ad8`.
