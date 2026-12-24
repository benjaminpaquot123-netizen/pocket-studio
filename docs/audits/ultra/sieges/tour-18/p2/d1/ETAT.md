# Tour 18, paquet 2, discussion 1 : état

- Départ : `308c62f7447d11ffa23755ca7d52f796996da0ff` (intégration, figé ; aucune fusion jusqu'au « fini »). Les commits de cette branche n'ajoutent que `T/p2/d1/`.
- Lot A : commit testé `c99446f121a220bd7eb6e9a221b8305b4e335976` (même code de l'appli et du banc que le départ, plus les seuls briefs).
- Self-test du lot A : vert, 369 verts, 0 rouge, 0 en quarantaine, 136 sautés.
- d, e, f sur le même self-test que a, b, c : accepté (un seul lancement, 3 sièges à la fois).
- Lot B : commit testé `286cb39bb3f6c82fce4bef4bcd1594098b5ea126` (même code de l'appli et du banc ; seuls les textes du lot A en plus). Self-test vert à 06:09 UTC : 369 verts, 0 rouge, 0 en quarantaine, 136 sautés. La consigne des testeurs a changé entre les deux lots : un seul geste par appel, aucune sortie filtrée, écrit plus fermement (voir les incidents du lot A).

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

## Lot B : 6 sièges finis, 0 coupé, 0 à rejouer
| Siège | Gestes | Images | Fin | Mission (banc) | Création | Fonctions notées |
|---|---|---|---|---|---|---|
| a | 87 | 7 | finie par le siège | partielle (premier son en 5 gestes, visé 1) | finie | 6 / 6 |
| b | 99 | 8 | finie par le siège | partielle (3 parties et 2 min : non ; partage : oui) | en partie | 6 / 6 |
| c | 105 | 5 | finie par le siège | réussie | finie | 6 / 6 |
| d | 67 | 5 | finie par le siège | partielle (un son sur une seule piste) | finie | 6 / 6 |
| e | 86 | 5 | finie par le siège | réussie | finie | 6 / 6 |
| f | 89 | 7 | finie par le siège | réussie | en partie | 6 / 6 |

Total : 533 gestes, 36 fonctions notées, dont 5 « pas jugé » : LIV-011, LIV-016 (a), RYT-042, RYT-045 (e), REM-072 (f).

## Incidents du banc, lot B
- Aucun gel, aucun plantage, aucun moteur absent.
- **Fiabilité des rapports** : la nouvelle consigne a tenu. Contrôlé dans l'historique des six testeurs : aucun geste enchaîné dans un même appel, aucune sortie filtrée. Restent un ou deux tours par siège où deux appels sont partis ensemble ; chaque siège les nomme dans son rapport.
- a a lu les 60 premières lignes de `docs/audits/ultra/EN-COURS.md` avant de jouer (état des lots, quelques défauts connus) : siège pas tout à fait neuf ; il dit ne pas s'en être servi. c dit aussi en avoir lu le début.
- e : le sélecteur de fichiers du banc ne propose ni fichier audio ni pack .zip : RYT-042 et RYT-045 ne peuvent pas être jugées ici.
- d : « Compris » refusé deux fois par le banc (« un autre élément est dessiné par-dessus »), alors que l'image le montre au-dessus (#59, #60). Le banc dit « partielle », le siège dit avoir vu les trois buts à l'écran. Les deux points : pas tranchés, à vérifier au tri.
- b : « Riduci » a agrandi le panneau une fois (#39), pas reproduit (#100) ; pas compté comme défaut.
- Outils hors `human-act.py` : lecture de la consigne et de leurs propres fichiers (T12-47, connu) ; e a relu l'historique de sa discussion pour ses numéros d'écran.

## Coût
- `get_session` ne donne aucun prix. Estimation par la droite de `PRIX.md` (14,87 $ + 3,02 c par geste), pas mesurée : environ 49 $ pour les 1 138 gestes, au-dessus du repère de 45 $.

## Total de la discussion
12 sièges finis, 0 coupé, 0 à jouer ; 1 138 gestes ; 72 fonctions notées, dont 9 « pas jugé ».
