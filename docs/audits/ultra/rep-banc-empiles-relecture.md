# REP-BANC-EMPILES : relecture neuve

relu : 26eba0a8a3477936648e8541f5540defd9cca313

Cinq lectures, chacune par un agent neuf qui n'a pas écrit le code. Les trois premières portent sur la règle des lots empilés (la dernière sur `69f5e86e39`), la quatrième sur `2961f7e894` (`eq/c18t-r50` abandonnée), la cinquième sur la tête ci-dessus (les ancêtres communs demandés une fois par branche).

## Trouvé, puis corrigé avant la tête relue
- Trois points moyens dans la règle des lots empilés, corrigés, chacun avec son rouge puis son vert ; la troisième lecture n'en trouve plus.

## Mineurs, laissés
- `scripts/bench/decisions-empilees.sh:39` : une garde sans test à elle.
- `scripts/bench/pre-vol.sh:79` et `:345` : une même base est encore calculée deux fois par branche ; constant, sans effet sur la lenteur corrigée.
- Le test du nombre de demandes ne porte que sur un ancêtre commun unique, pas sur le cas de plusieurs ancêtres.
- La décision renvoie à `docs/audits/ultra/PAQUET-52.md`, qui n'entre qu'avec le paquet.

## Vérifié
- Cinquième lecture : aucune différence de décision trouvée entre l'ancien et le nouveau pré-vol, à la lecture ; le nouveau cas joué seul est rouge avec l'ancien, vert avec le nouveau.
- Quatrième lecture : la ligne n'écarte que `eq/c18t-r50` ; ses commits de code sont dans l'intégration, son rapport et sa relecture ne vivent que sur sa branche.

## Pas vérifié par les lecteurs
- `test_pre_vol.sh` en entier sur la tête relue : arrêté chez le lecteur à 125 verts, 0 rouge ; joué en entier et vert par l'équipe.
- Le self-test complet (401 verts, 0 rouge, 168 sautés) est de `69f5e86e39`, avant le changement du pré-vol ; il se rejoue sur la tête du paquet.

Verdict : 0 bloquant, 0 grave
