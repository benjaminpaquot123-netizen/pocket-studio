# Lot BENTEST-NEUF : relecture neuve

relu : 993707499069c91f5d98f4500bb3f0e03adcd705

Relecteur : un sous-agent qui n'a pas écrit le lot, en lecture seule, en cinq passes (le lot entier, puis chaque correction). Il n'a lancé aucun test : les résultats de tests sont ceux de l'équipe, dans `bentest-neuf-rapport.md`.

## Trouvé et réglé

- M1 (moyen) : une question restée sans réponse comptait comme un ❌. Elle est maintenant « passée ».
- M2 (moyen) : des questions minutées passaient toutes seules, téléphone posé. L'appli demande d'abord « Je suis là, on y va ».
- M3 (moyen) : une réponse donnée sur une autre version ne le disait pas. Le rapport le dit.
- R1 (moyen) : la trace d'un contrôle coupé par un plantage se perdait s'il réussissait ensuite. Elle reste, et le journal aussi.
- m1, m2 (mineurs) : écran tourné pendant la demande du micro, appli coupée au départ d'un paquet. Corrigés sans test à eux.
- m3, m4, R2, R3 (mineurs) : vieil essai mêlé au nouveau, rapport illisible dit « vide ». Corrigés avec test.
- m5 (mineur) : code sans bouton, gardé exprès (`docs/decisions/bentest-neuf.md`).
- Quatre erreurs de textes dans le rapport et les preuves (mineures), dont neuf réussites de la v26 oubliées. Rectifiées et recomptées par git.

## Reste ouvert

- Moyen, hors de la liste du lot : `scripts/bentest/check-apk.sh:53` exige quatre étiquettes disparues. À adapter avant la prochaine APK.
- Mineur : `ChansonsRemix.kt:27`, « (importe-la…) » au singulier pour deux chansons.
- Rien n'a été vu sur un vrai téléphone.

Verdict : 0 bloquant, 0 grave
