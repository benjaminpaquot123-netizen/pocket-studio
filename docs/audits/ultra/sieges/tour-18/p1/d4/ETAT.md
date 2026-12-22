# Tour 18, paquet 1, discussion 4 : état

- Commit testé : `2ddcf9692bad837b60b644f8502695148da03e23` (code de l'appli et du banc = `ab641c27d`), figé. Les rapports citent `523b407e2` : le même code, avec seulement les briefs en plus.
- Lots : G (a à f) puis H (a à f).
- Sièges finis : 6 / 12 ; coupés par le banc : 0 ; à jouer : 6 (lot H).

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
