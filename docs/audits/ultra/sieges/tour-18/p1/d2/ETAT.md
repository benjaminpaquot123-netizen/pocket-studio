# Tour 18, paquet 1, discussion 2 : état

- Commit testé (figé) : `2ddcf9692bad837b60b644f8502695148da03e23` (code de l'appli et du banc = `ab641c27d`). Les sièges du lot C écrivent `8df3d75e4` (ce commit plus les seules consignes des sièges), ceux du lot D `1362876e7` (le même, plus les textes du lot C).
- Lot C (a-f) : fini. 6 sièges finis, 0 coupé, 0 à rejouer, 6 fonctions notées sur 6 à chaque siège.
- Lot D (a-f) : fini. 6 sièges finis, 0 coupé, 0 à rejouer, 6 fonctions notées sur 6 à chaque siège.
- Discussion finie : 12 sièges sur 12, 1217 gestes, 0 coupé.

## Lot C

| Siège | Gestes | Mission (juge du banc) | Fin |
|---|---|---|---|
| a | 106 | réussie | par le testeur |
| b | 105 | partielle | par le testeur |
| c | 75 | partielle | par le testeur |
| d | 97 | partielle | par le testeur |
| e | 99 | partielle | par le testeur |
| f | 109 | partielle | par le testeur |

- Total : 591 gestes, 0 gel, 0 plantage. Self-test du lot : 359 verts, 0 rouge, 136 sautés.
- Les deux vagues de 3 passent sur le même self-test : aucun refus. Le banc ouvre le siège suivant dès qu'un siège finit, pas forcément dans l'ordre (a, b, c, puis f, e, d).
- Incidents : plusieurs gestes envoyés dans un seul appel par des testeurs (liste : `lotC/incidents-lot.tsv`) ; b : une bulle « Anladım » dite couverte par le banc (#81, #83, #89), à trancher au tri ; e : toucher un son gardé ne montre aucune écoute (#41), appli ou banc, à trancher au tri.
- Coût : ESTIMÉ, `get_session` ne donne aucun prix. Formule des tours passés (`PRIX.md` : 14,87 $ + 3,02 c par geste) : environ 33 $. Jetons comptés dans les journaux de la discussion et des 6 testeurs : 45,1 M relus du cache, 1,35 M écrits au cache, 0,21 M produits, soit environ 37 $ à un tarif non vérifié. Sous les 45 $ dans les deux cas.

## Lot D

| Siège | Gestes | Mission (juge du banc) | Fin |
|---|---|---|---|
| a | 120 | partielle | par le testeur |
| b | 114 | réussie | par le testeur |
| c | 111 | partielle | par le testeur |
| d | 81 | réussie | par le testeur |
| e | 101 | partielle | par le testeur |
| f | 99 | réussie | par le testeur |

- Total : 626 gestes, 0 gel, 0 plantage. Self-test du lot : 359 verts, 0 rouge, 136 sautés.
- Incidents : encore plusieurs gestes envoyés dans un seul appel, par les six testeurs, surtout a, d et f (liste : `lotD/incidents-lot.tsv`) : ils n'ont pas relu chaque écran entre deux gestes, à garder en tête au tri.
- a : le juge dit « pad Voix : non », mais le testeur a lu « Vocals 1 » sur le pad 1 et « Vocals 2 » sur le pad 2 (écrans 20 et 36) ; juge ou appli, à trancher au tri.
- b et e : après ✕ dans un champ, rien ne s'écrit sans retoucher le champ (b #78, e #74) ; b le compte en défaut, e en incident du banc ; à trancher au tri.
- f : le testeur a ouvert deux images hors du compte du banc (écrans 1 et 12, la seconde après un refus). Son défaut #68 s'appuie en partie sur l'écran 12 ; il dit l'avoir revu à l'écran 69, image accordée.
- Coût : ESTIMÉ, comme au lot C. Formule : environ 34 $. Jetons : environ 38 $ au même tarif non vérifié. Pour les deux lots : environ 67 $ (formule) ou 75 $ (jetons).
