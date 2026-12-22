# Tour 18, paquet 1, discussion 5 : état

- Commit testé : `fcffa326ceaef2db7b505b4c0b97d63460e15fed` (code de l'appli et du banc = `ab641c27d` ; départ `2ddcf9692`, plus les seuls briefs).
- Self-test du lot I : vert, 359 verts, 0 rouge, 136 sautés.
- **d, e, f sur le même self-test que a, b, c : accepté.** Un seul lancement de `human-tester.sh` ouvre les 6 sièges, 3 à la fois ; un siège en attente s'ouvre dès qu'un autre finit.

## Lot I : 6 sièges finis, 0 coupé par une panne, 0 à rejouer
| Siège | Gestes | Images | Fin | Mission (banc) | Création | Fonctions notées |
|---|---|---|---|---|---|---|
| a | 107 | 17 | finie par le siège | réussie | finie | 6 / 6 |
| b | 106 | 19 | finie par le siège | réussie | finie | 6 / 6 |
| c | 110 | 21 | budget | partielle (club manque) | en partie | 6 / 6 |
| d | 111 | 18 | budget | partielle | finie | 6 / 6 |
| e | 109 | 4 | finie par le siège | partielle (basse et accords manquent) | en partie | 6 / 6 |
| f | 56 | 8 | finie par le siège | partielle (son manque) | finie | 6 / 6 |

Total : 599 gestes, 36 fonctions notées.

## Incidents du banc, lot I
- Aucun gel, aucun plantage, aucun moteur absent.
- c et d arrêtés par le budget vers 110 gestes, alors que 120 étaient annoncés : les images comptent dans le budget.
- Images refusées par le plafond (a, b, c, d, f) : écrans jugés au texte.
- e : RYT-079, RYT-081 et RYT-086 rendues « pas jugé » par le siège (boutons hors du pouce, ou écoute que le banc ne signale pas).
- Plusieurs gestes dans un même appel (liste : `lotI/incidents-lot.tsv`).
- Outils hors `human-act.py` : lecture du brief et de leurs propres fichiers (T12-47, connu). c a listé les noms des dossiers voisins et lancé un `git status` ; a a lu par erreur une partie des consignes du tour 8 après la fin de son test ; f a regardé `bench.log` avant de commencer.

## Coût
- `get_session` ne donne aucun prix. Estimation par la droite de `PRIX.md` (14,87 $ + 3,02 c par geste) : environ 33 $, sous la limite de 45 $. Pas mesuré.
- Jetons des 6 sièges : 49,3 M lus en cache, 0,98 M écrits en cache, 0,18 M produits.

## À jouer
- Lot J : a, b, c, d, e, f.
