# Tour 18 : prix, durée et plan de vitesse

Chiffres sortis de `prix.py` ; le relancer si les sièges changent. **300 sièges : environ 1 490 $** (1 720 $ si chaque siège va au bout de son budget), **5,7 heures de sièges** avec le plan retenu, contre 41 heures sur une seule machine. (Avant la vague 1 : 1 400 $ et 1 640 $ ; après la vague 1 : 1 630 $ et 1 860 $.)

## D'où viennent les chiffres

- Coûts réels : tour 15 moitié A (8 sièges, 454 gestes, 27,72 $), tour 15 moitié B (8 sièges, 733 gestes, 38,07 $), tour 16 (12 sièges, 2 305 gestes, 84,43 $). Vague 1 du tour 18 (12 sièges par discussion) : d1 1 188 gestes et environ 43 $, d2 1 217 et environ 75 $, d3 1 249 et 47,07 $ (relevé après coup ; d'abord estimé 88 $ à un tarif supposé trop haut). Vague 2 : paquet 2 d2 1 050 gestes et environ 50 $, d4 1 014 et environ 53 $ ; paquet 3 d1 1 025 et environ 53 $, d5 1 451 et environ 64 $. **Sauf 47,07 $, ces prix sont des estimations** (jetons comptés : `get_session` ne donne pas de prix). N'entrent pas dans la droite : les discussions qui n'ont donné que le résultat de la formule elle-même (vague 1 d4 et d5 ; vague 2 paquet 2 d1 et d5, paquet 3 d2 et d4) et les deux comptées au tarif supposé trop haut (d3 des paquets 2 et 3). Droite recalculée : 18.49 $ par discussion + 3.00 c par geste joué (écarts : +4.38 $, +2.40 $, +3.17 $, +11.11 $, -20.02 $, +8.87 $, -0.03 $, -4.11 $, -3.78 $, -2.00 $)
- **Tour 17 : aucun coût lisible** au moment du calcul (sa branche ne contient que les sièges et les briefs). Quand son rapport sort, ajouter son point dans `REAL` de `prix.py` et relancer.
- Durées réelles : self-test 18 à 25 min, siège de 200 à 230 gestes en 12 à 14 min, trois à la fois ; lot de 3 sièges, environ 32 min.
- Supposé, jamais mesuré : 15 min pour ouvrir une machine, 2 min par siège et 3 min par lot autour du jeu, et **deux vagues de 3 sièges sur un même self-test**. Si ce dernier point ne passe pas au premier lot, on revient à des lots de 3 : même prix à peu près, 40 min de plus par discussion.
- Pas compté : le tri et les corrections. Repères du journal : 2,57 $ pour le dernier tri-rejeu, 4 à 10 $ par lot de 4 défauts corrigés.

## Par siège et par paquet

| Paquet | Sièges | Gestes (budget) | Discussions | Prix | Par siège | Durée sur 5 machines |
|---|---|---|---|---|---|---|
| 1 | 60 | 8220 | 5 | 295 $ | 4.91 $ | 1.8 h |
| 2 | 60 | 8200 | 5 | 294 $ | 4.90 $ | 1.8 h |
| 3 | 60 | 8120 | 5 | 292 $ | 4.87 $ | 1.8 h |
| 4 | 60 | 8260 | 5 | 296 $ | 4.93 $ | 1.8 h |
| 5 | 60 | 9000 | 5 | 314 $ | 5.23 $ | 2.0 h |

Total : 300 sièges, 41800 gestes de budget, 139 par siège, 34276 joués au rythme du tour 16. Si tous les budgets sont joués jusqu'au bout : 1716 $.

## Le plan de vitesse

Règle de Benjamin : jusqu'à 10 $ de plus par heure gagnée, sans dépasser +50 % du prix.

| Plan | Discussions | Durée des sièges | Prix | Surcoût par heure gagnée, contre 1 machine | Contre 5 machines | Ratio |
|---|---|---|---|---|---|---|
| 1 machine | 25 | 40.9 h | 1490 $ | - | - | tenu |
| 5 machines, paquet par paquet | 25 | 9.1 h | 1490 $ | 0 $ | - | tenu |
| 10 machines, paquet par paquet (6 sièges par machine) | 50 | 6.2 h | 1952 $ | 13 $ | 156 $ | dépassé |
| 5 machines pour le paquet 1, puis 10 pour 2+3, puis 10 pour 4+5 | 25 | 5.7 h | 1490 $ | 0 $ | 0 $ | tenu |

**Choix du ratio : 5 machines pour le paquet 1, puis 10 machines pour les paquets 2+3 ensemble, puis 10 pour 4+5.** Le prix ne bouge pas, parce que chaque discussion reste pleine (12 sièges) ; ce qui coûte, c'est d'ouvrir une discussion pour 6 sièges seulement. Mettre 10 machines sur un seul paquet coûte 462 $ de plus pour 3 heures gagnées sur le plan à 5 machines : refusé.

Ce que ce choix fait perdre : le paquet 3 joue la même version que le paquet 2, et le 5 la même que le 4. On corrige donc deux fois en route au lieu de quatre. Pour corriger entre chaque paquet, prendre la ligne « 5 machines » : même prix, 3,4 heures de plus.

## Ce qui baisse le prix sans perdre de couverture

| Levier | Gain | Remarque |
|---|---|---|
| Des discussions pleines (12 sièges) plutôt que 8 comme au tour 15 | environ 190 $ | déjà dans le plan |
| S'arrêter dès que la création est finie et les fonctions notées | environ 65 $ par tranche de 10 gestes en moins par siège (264 sièges, sans les tutos) | déjà dans les consignes |
| Les 36 sièges de tuto s'arrêtent à 150 gestes au lieu de 250 quand tout est noté | environ 90 $ | la fabrique exige un budget de 250, pas de le dépenser |
| Lire l'écran en texte, 1 image pour 20 gestes comme au tour 16 | non chiffré | la consigne en permet 4 fois plus ; aucun tour n'a mesuré le prix d'une image à part |
| Rejouer un siège déjà joué (`rejeu=`) pour vérifier une correction, au lieu d'un siège neuf | environ 4,70 $ par vérification | un rejeu prouve que ça marche, il ne dit pas si c'est facile à trouver |
| La règle d'arrêt : un paquet qui n'apprend plus rien n'est pas suivi du prochain | environ 295 $ par paquet | voir la fiche |

Les sièges scriptés seuls ne remplacent personne ici : 66 fonctions avancées ont déjà un test automatique qui prouve qu'elles marchent, mais la question de Benjamin est aussi « facile d'accès », et cela, seul un siège qui cherche peut le dire.

## La variante plus petite (à côté, sans remplacer les 300)

**Les paquets 1 à 3 : 180 sièges, environ 880 $, 3,7 heures.** 594 fonctions sur 598 vues au moins une fois, les 88 essentielles notées, mais 263 fonctions seulement (43 %) ont les deux avis qu'il faut pour un verdict. Rien à refaire si on veut la suite : les paquets 4 et 5 la complètent.
