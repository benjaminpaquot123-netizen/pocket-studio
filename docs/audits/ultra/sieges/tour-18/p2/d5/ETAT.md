# Tour 18, vague 2, paquet 2, discussion 5 : état

Code testé : lot I sur `dc9ee8d62fc28adfe40d756b580724344316135c` (appli et banc de `308c62f7447d11ffa23755ca7d52f796996da0ff`, seuls les fichiers de sièges ajoutés).

## Lot I : 6 sièges finis, 0 coupé
Self-test : vert, 369 verts, 0 rouge, 0 en quarantaine, 136 sautés (juge du chantier : 293 écarts, indicatif). Les six sièges ont tourné sur ce seul self-test, trois ouverts à la fois ; d, e et f n'ont pas été refusés.

| Siège | Gestes (mesures.json) | Images | Fin | Mission selon le banc | Création | Fonctions notées |
|---|---|---|---|---|---|---|
| a | 66 | 8 | fin | partielle (séparée : oui ; pad « Voix » : non) | finie | 6 sur 6 |
| b | 55 | 5 | fin | partielle (premier son en 4 gestes, visé 1) | finie | 6 sur 6, dont 2 « pas jugé » (LIV-069, LIV-073) |
| c | 83 | 5 | fin | réussie | en partie | 6 sur 6 |
| d | 87 | 8 | fin | partielle (2 pistes sur 6, 4 parties sur 8, export fait) | finie | 6 sur 6 |
| e | 38 | 5 | fin | réussie (étoiles : 3) | en partie | 6 sur 6 |
| f | 114 | 13 | budget atteint (120 gestes) | partielle (un son sur une piste avec des notes) | finie | 6 sur 6 |

Total : 443 gestes. REM-006 (mal jugée en vague 1) est notée par a : marche en partie, preuve #20.

Incidents du banc, déclarés par les testeurs (`incidents-lot.tsv` est vide) :
- c : le sélecteur de fichiers n'offre qu'une chanson, le remix de deux chansons n'a pas pu être joué.
- e : environ 1 s d'horloge par geste et un seul pad par `tape` : les défis à plusieurs pads sont jugés trop lents (le « 0 étoile » des défis 2 et 4 n'est pas un défaut).
- a, c, d : images refusées par le plafond, sans effet.

Écarts de conduite des testeurs, à peser au tri : des gestes envoyés par paires ou en rafale, sans lire l'écran entre deux, par a (43-44, 55-56, 63 à 66), c (22-23), d (une dizaine de fois entre #10 et #48), e (dix gestes en cinq paires, puis #26 à #29) et f (12-13, 22-25, 28-32).

À trancher par le tri :
- a : le banc dit « pad Voix : non », le testeur dit avoir posé la voix sur deux pads (écrans 46 et 55).
- b : le banc dit « partielle », le testeur dit les trois buts atteints.

Coût : `get_session` ne donne pas de prix. Estimation avec la droite de `PRIX.md` (14,87 $ + 3,02 c par geste) : environ 28 $, sous le seuil de 45 $.

## Lot J : à jouer
