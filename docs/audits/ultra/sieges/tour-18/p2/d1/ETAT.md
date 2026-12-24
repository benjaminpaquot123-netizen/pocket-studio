# Tour 18, paquet 2, discussion 1 : état

- Départ : `308c62f7447d11ffa23755ca7d52f796996da0ff` (intégration, figé ; aucune fusion jusqu'au « fini »). Les commits de cette branche n'ajoutent que `T/p2/d1/`.
- Lot A : commit testé `c99446f121a220bd7eb6e9a221b8305b4e335976` (même code de l'appli et du banc que le départ, plus les seuls briefs).
- Self-test du lot A : vert, 369 verts, 0 rouge, 0 en quarantaine, 136 sautés.
- d, e, f sur le même self-test que a, b, c : accepté (un seul lancement, 3 sièges à la fois).
- Lot B : à jouer (6 sièges). La consigne des testeurs a changé entre les deux lots : un seul geste par appel, aucune sortie filtrée, écrit plus fermement (voir les incidents du lot A).

## Lot A : 6 sièges finis, 0 coupé par une panne, 0 à rejouer
| Siège | Gestes | Images | Fin | Mission (banc) | Création | Fonctions notées |
|---|---|---|---|---|---|---|
| a | 88 | 12 | finie par le siège | réussie | finie | 6 / 6 |
| b | 102 | 17 | finie par le siège | non (Spotify et club manquent) | en partie | 6 / 6 |
| c | 94 | 17 | finie par le siège | partielle (premier son en 6 gestes, visé 1) | en partie | 6 / 6 |
| d | 125 | 14 | finie par le siège | réussie | en partie | 6 / 6 |
| e | 111 | 19 | budget | non (aucun fichier exporté) | en partie | 6 / 6 |
| f | 85 | 16 | finie par le siège | réussie | finie | 6 / 6 |

Total : 605 gestes, 36 fonctions notées, dont 4 « pas jugé » : LIV-088, LIV-089, LIV-090 (c), ACC-064 (e).

## Incidents du banc, lot A
- Aucun gel, aucun plantage, aucun moteur absent.
- **Fiabilité des rapports** : les six sièges ont enchaîné plusieurs gestes dans un même appel malgré la consigne (liste : `lotA/incidents-lot.tsv`), et plusieurs ont filtré ou raccourci le texte des écrans. Au tri, un « introuvable » ou un « perdu » de ce lot se vérifie dans `screen-N.txt` avant d'être compté. c le dit lui-même : son filtre lui a caché un bouton.
- b : le banc dit « non » (Spotify et club manquent), alors que le siège dit avoir vu à l'écran les deux fichiers créés (#100, #106, listés au #108), sans les partager. Pas tranché : à vérifier au tri.
- e : arrêté par le budget à 111 gestes et 19 images sur 120 (les images comptent), avant l'export ; plus de 100 gestes, donc pas de rejeu.
- d : deux images ouvertes au-delà du plafond ; une faute de frappe de verbe au #24.
- Outils hors `human-act.py` : lecture du brief et de leurs propres fichiers (T12-47, connu) ; f a listé les dossiers du tour ; b a lancé un `git status`.

## Coût
- `get_session` ne donne aucun prix. Estimation par la droite de `PRIX.md` (14,87 $ + 3,02 c par geste), pas mesurée : environ 33 $ après le lot A (sous la limite de 45 $).

## Total à ce jour
6 sièges finis, 0 coupé, 6 à jouer (lot B) ; 605 gestes, 36 fonctions notées.
