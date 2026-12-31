# Lot BENTEST-NEUF : relecture neuve

Relu : f64544d2044369e4b5686371202959c2c050a360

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

## Retours de la simulation, relus en quatre passes de plus

- CMA-11 (moyen) : la consigne sautait une étape, puis citait « Coupes : », un mot que seul TalkBack dit. Réécrite deux fois.
- Fenêtres (moyen) : un double toucher traversait la fenêtre qui s'ouvre ou se ferme. Corrigé avec test.
- Mineurs : doigt resté posé, toucher à côté d'une fenêtre (corrigés avec test) ; LP-62, CMA-91, message des réglages (corrigés à la lecture) ; phrases du rapport trop sûres d'elles (rectifiées).
- `scripts/bentest/check-apk.sh`, resté ouvert à la première relecture, attend maintenant l'accueil neuf.

## Phase C de la simulation, relue en trois passes

- CMA-47, le robot (grave) **corrigé** : il ouvrait le cours en Facile, où l'étape n'existe pas, et aurait mis un faux ❌. Il prend Pro ; un test compare le scénario à l'écran.
- CMA-39 (mineur) : si « Supersaw » n'est pas à l'écran, le robot rend la main, et la consigne nomme le dossier « Mélodies » puis « Passer ».
- Mineurs corrigés : recherche des noms trop large, libellés composés exceptés dans un seul des deux tests, deux phrases du rapport plus fortes que leur preuve.
- Les chiffres et la phrase d'historique ajoutés au rapport après la dernière passe viennent des journaux de l'équipe ; le relecteur ne les a pas revus.

## Reste ouvert

- CMA-11, 39, 47 et 75 sont suivies à l'écran par un test. Les autres consignes : les noms existent dans l'appli, leur chemin n'est pas prouvé ici.
- Les scénarios robot de CMA-39 et CMA-47 n'ont pas été joués par le robot sur un téléphone.
- Mineur, estimé : téléphone couché et police 200 %, la barre de réponses prend plus de la moitié de la hauteur.

- Mineur : `ChansonsRemix.kt:27`, « (importe-la…) » au singulier pour deux chansons.
- Rien n'a été vu sur un vrai téléphone.

Verdict : 0 bloquant, 0 grave
