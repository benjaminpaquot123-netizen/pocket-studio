# Tour 18, paquet 1, discussion 1 : état

## Lot A : fini (2026-12-22)
- Code testé : `eb427df5b6a8c252325b72b383bf361c16dab83d` (appli et banc de `2ddcf9692bad837b60b644f8502695148da03e23`, seuls des fichiers de sièges en plus).
- Self-test : vert, 359 verts, 0 rouge, 0 en quarantaine, 136 sautés. Le même a servi aux six sièges : d, e, f n'ont pas été refusés.
- Sièges finis : 6 (a à f). Coupés par le banc : 0. À rejouer : 0.

| Siège | Gestes comptés | Verdict du banc | Création (dite par le siège) | Fonctions notées |
|---|---|---|---|---|
| Aa | 58 | réussie | en partie | 6 sur 6 |
| Ab | 82 | non : aucun fichier audio lisible | finie | 6 sur 6 |
| Ac | 75 | réussie | finie | 6 sur 6 |
| Ad | 92 | réussie | en partie | 6 sur 6 |
| Ae | 125 | partielle : pas 3 parties et 2 min | en partie | 6 sur 6 |
| Af | 73 | partielle : manque le son | finie | 6 sur 6 |

Total : 505 gestes, 36 fonctions notées sur 36.

### À trancher par le tri (rien n'est tranché ici)
- Ab : le banc ne cite que trois vidéos mp4 et dit « aucun fichier audio lisible » ; le siège dit avoir vu ses fichiers .m4a à l'écran (#86, #93, #95).
- Af : le siège dit avoir changé le son sur son premier morceau (#34) ; le banc a fini sur le second. Cause possible, pas vérifiée.
- Ad : le sélecteur du banc n'offre qu'une chanson, le remix de deux chansons est donc impossible à jouer.

### Incidents et écarts à la consigne
- Aucun plantage ni gel. Premier écran attendu de 45 à 157 s au démarrage du banc ; plafond d'images atteint, écrans lus alors en texte.
- Siège e : un premier sous-agent, lancé avant que le banc ouvre ce siège, a été arrêté avant tout geste ; un sous-agent neuf l'a joué en entier.
- d et f sont partis avant la fin de b, a et c étant déjà finis sans arrêt du banc ; jamais plus de trois sièges à la fois.
- Plusieurs sièges ont enchaîné des gestes dans un même appel : liste dans `lotA/incidents-lot.tsv`.
- Les captures d'écran et les journaux de compilation ne sont pas dans git (2,7 Go) : seul le texte y est.

### Coût
Environ 20 $ au total depuis l'ouverture, lot A compris. C'est une estimation : `get_session` ne donne plus de montant ; calcul fait sur les jetons des journaux de la discussion et des sous-agents, au tarif public. Sous le seuil de 45 $.

## Lot B : joué (2026-12-22), un siège à rejouer
- Code testé : `8a416633a656f9f60bd3fce6f82d27a8ebc14e80` (appli et banc de `2ddcf9692bad837b60b644f8502695148da03e23`, seuls des fichiers de sièges en plus).
- Self-test : vert, 359 verts, 0 rouge, 0 en quarantaine, 136 sautés. Le même a servi aux six sièges : d, e, f n'ont pas été refusés.
- Sièges finis : 5 (a, c, d, e, f). Coupé par le banc avant 100 gestes : 1 (b, à 87 gestes comptés) ; son rapport est complet et gardé, mais il se rejoue une fois dans `lotB-rejeu/b/`.

| Siège | Gestes comptés | Verdict du banc | Création (dite par le siège) | Fonctions notées |
|---|---|---|---|---|
| Ba | 110 | réussie | finie | 6 sur 6 |
| Bb | 87, coupé | réussie | en partie | 6 sur 6 (dont REM-006 « pas jugé ») |
| Bc | 77 | réussie | finie | 6 sur 6 |
| Bd | 114, budget épuisé | partielle : un son sur une seule piste avec des notes | finie | 6 sur 6 |
| Be | 108 | réussie | finie | 6 sur 6 |
| Bf | 100 | partielle : manque la basse | finie | 6 sur 6 |

Total : 596 gestes, 36 lignes de fonction sur 36.

### À trancher par le tri (rien n'est tranché ici)
- Bf : le siège dit ses quatre notes de basse aux pas demandés, sol et fa posés sous le do ; il dit que le banc les attend au-dessus, et que la fiche ne donne pas l'octave.
- Ba : profil Pro, passé en Simple et à 130 % en cours de route pour atteindre des boutons hors de portée du pouce ; SYN-092 « pas jugé ».

### Incidents et écarts à la consigne
- Bb : arrêté par le banc, « rien ne change (5 écrans identiques) », après quatre glissés identiques envoyés d'affilée sans lire les réponses. Le siège le dit lui-même : sa façon de jouer, pas un gel.
- Aucun plantage ni gel signalé ; plafond d'images atteint, écrans lus alors en texte.
- e et f sont partis avant d, leurs places s'étant ouvertes avant ; jamais plus de trois sièges à la fois.
- Plusieurs sièges ont enchaîné des gestes dans un même appel (`lotB/incidents-lot.tsv`) et relu leur propre journal ; Ba et Bd ont lancé un `git status`, Bf a lu le corrigé du banc après « fin ». Aucun ne dit avoir lu du code.
- Captures et journaux de compilation hors de git, comme au lot A.
