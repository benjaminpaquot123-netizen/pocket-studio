# Tour 18, paquet 1, discussion 2 : état

- Commit testé (figé) : `2ddcf9692bad837b60b644f8502695148da03e23` (code de l'appli et du banc = `ab641c27d`). Les sièges écrivent `8df3d75e4` : c'est ce commit plus les seules consignes des sièges.
- Lot C (a-f) : fini. 6 sièges finis, 0 coupé, 0 à rejouer, 6 fonctions notées sur 6 à chaque siège.
- Lot D (a-f) : à jouer.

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
