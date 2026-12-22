# Tour 18, paquet 1, discussion 4 : état

- Commit testé : `2ddcf9692bad837b60b644f8502695148da03e23` (code de l'appli et du banc = `ab641c27d`), figé. Les rapports citent `523b407e2` : le même code, avec seulement les briefs en plus. Ceux du lot H citent `c297325c` : le même code, avec en plus les textes du lot G.
- Lots : G (a à f) puis H (a à f).
- Sièges finis : 12 / 12 ; coupés par le banc : 0 ; à jouer : 0.
- Fonctions notées : 72 / 72, dont 2 « pas jugé » (SYN-122 chez G/b, LIV-077 chez H/f).
- Gestes : 1 118. Coût estimé : environ 49 $ (14,87 $ + 3,02 c par geste) ; une estimation, pas une mesure.

## Lot G : fini

- Self-test : 359 verts, 0 rouge, 0 en quarantaine, 136 sautés.
- **Deux vagues de 3 sièges sur un même self-test : ça marche.** d, e et f ont démarré sans refus, dès qu'une place se libérait.

| Siège | Gestes | Fin | Mission selon le banc | Fonctions notées |
|---|---|---|---|---|
| G/a | 81 | normale | partielle | 6 / 6 |
| G/b | 72 | normale | réussie | 6 / 6 (SYN-122 « pas jugé » : le micro de l'accordeur ne s'ouvre pas, peut-être le banc) |
| G/c | 112 | budget atteint | réussie | 6 / 6 |
| G/d | 112 | normale | partielle | 6 / 6 |
| G/e | 111 | budget atteint | partielle | 6 / 6 |
| G/f | 79 | normale | partielle | 6 / 6 |

- Gestes : 567. Aucun gel, moteur absent ni plantage dans `mesures.json`.
- Écarts de méthode (`incidents-lot.tsv`) : 2 gestes dans un même appel, une fois chez a (13-14), deux fois chez f (12-13, 49-50). Leurs rapports disent quels touchers à l'aveugle en viennent.
- Coût : `get_session` n'affiche aucun montant. Estimation par la droite de `PRIX.md` (14,87 $ + 3,02 c par geste) : environ 32 $, ouverture comprise ; ce n'est pas une mesure.
- Gardés dans git : rapports, journaux, mesures et textes des écrans. Les images (682 PNG, 105 Mo) restent hors de git et partiront avec la machine.

## Lot H : fini

- Self-test : 359 verts, 0 rouge, 0 en quarantaine, 136 sautés.

| Siège | Gestes | Fin | Mission selon le banc | Fonctions notées |
|---|---|---|---|---|
| H/a | 90 | normale | partielle (premier son en 19 gestes, préparation comprise) | 6 / 6 |
| H/b | 82 | normale | réussie | 6 / 6 |
| H/c | 110 | budget atteint | réussie | 6 / 6 |
| H/d | 57 | normale | réussie | 6 / 6 |
| H/e | 110 | normale | réussie | 6 / 6 |
| H/f | 102 | normale | réussie | 6 / 6 (LIV-077 « pas jugé » : l'écran du banc n'arrive qu'une fois le doigt levé, l'effet ne se voit pas agir) |

- Gestes : 551 (compte de `mesures.json`). Aucun gel, moteur absent ni plantage.
- **Écarts de méthode à peser au tri** (`incidents-lot.tsv`) : plusieurs gestes dans un même appel, 11 fois chez a, 1 fois chez e, 16 fois chez f. f dit que ses écrans #77 à #99 n'ont pas tous été lus en entier, et que le toucher à vide #99 vient de là. Sièges gardés, pas rejoués : la règle ne rejoue que ceux que le banc coupe.
- H/f a perdu environ 10 minutes au geste #56 sur une commande de son terminal, pas sur le banc.
- Gardés dans git : comme au lot G. Les images (672 PNG, 96 Mo) restent hors de git.
