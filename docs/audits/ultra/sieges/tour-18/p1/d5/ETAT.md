# Tour 18, paquet 1, discussion 5 : état

- Commit testé : `fcffa326ceaef2db7b505b4c0b97d63460e15fed` (code de l'appli et du banc = `ab641c27d` ; départ `2ddcf9692`, plus les seuls briefs).
- Lot J joué sur `1de4640534423052c6f9f794d02bf90622d4bf17` : même code de l'appli et du banc (`ab641c27d`), seuls les textes du lot I en plus.
- Self-test du lot J : vert, 365 verts, 0 rouge, 142 sautés.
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

## Lot J : 6 sièges finis, 0 coupé, 0 à rejouer
| Siège | Gestes | Images | Fin | Mission (banc) | Création | Fonctions notées |
|---|---|---|---|---|---|---|
| a | 77 | 15 | finie par le siège | partielle (4 chapitres sur 17, sans Bravo) | finie | 6 / 6 |
| b | 185 | 21 | finie par le siège | partielle (7 chapitres sur 12, sans Bravo) | en partie | 6 / 6 |
| c | 155 | 17 | finie par le siège | partielle (2 chapitres sur 14, sans Bravo) | en partie | 6 / 6 |
| d | 199 | 28 | finie par le siège | partielle (14 chapitres sur 15, sans Bravo) | en partie | 5 / 5 |
| e | 108 | 19 | finie par le siège | partielle (7 chapitres sur 17, sans Bravo) | finie | 5 / 5 |
| f | 221 | 38 | finie par le siège | réussie (13 chapitres sur 13, Bravo) | finie | 6 / 6 |

Total : 945 gestes, 34 fonctions notées.

## Incidents du banc, lot J
- Aucun gel, aucun plantage, aucun moteur absent ; aucun siège arrêté par le budget.
- d : export réussi, mais pas de fenêtre de partage sur le banc ; le siège pense que son Bravo manque à cause de cela : à vérifier sur un vrai appareil.
- b : la moitié « tout le beat en un chapitre » de TUT-015 n'est pas jugée (chapitre pas trouvé).
- e : a attendu environ 11 minutes pour rien au début (deux attentes posées avant son premier geste). Les 864 s de son rapport comptent aussi l'attente normale d'une place : ce n'est pas une lenteur du banc.
- e : `fin` fait vers la moitié du budget, par erreur (« Bravo » d'une étape pris pour celui de la fin) ; chapitres 8 à 17 non joués. Pas une coupure du banc, donc pas de rejeu.
- f : gestes 202 à 228 enchaînés en boucle, sans relire l'écran ; un toucher de trop au 227.
- Images refusées par le plafond ; plusieurs gestes dans un même appel (liste : `lotJ/incidents-lot.tsv`).
- Outils hors `human-act.py` : lecture du brief et de leurs propres fichiers (T12-47, connu). b, c, d et e ont aussi lu cet ETAT.md ou listé les dossiers voisins.

## Coût
- `get_session` ne donne aucun prix. Estimation par la droite de `PRIX.md` (14,87 $ + 3,02 c par geste), pas mesurée : environ 33 $ après le lot I (sous la limite de 45 $), environ 61 $ pour toute la discussion (1 544 gestes).
- Jetons des 12 sièges : 130,7 M lus en cache, 2,65 M écrits en cache, 0,47 M produits.

## Total de la discussion
12 sièges finis, 0 coupé, 1 544 gestes, 70 fonctions notées. Rien à jouer.
