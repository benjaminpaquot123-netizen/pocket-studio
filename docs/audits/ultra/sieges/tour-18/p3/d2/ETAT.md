# Tour 18, paquet 3, discussion 2 : état

- Commit testé (figé) : `308c62f7447d11ffa23755ca7d52f796996da0ff` (code de l'appli et du banc). Les rapports du lot C citent `682634913` : le même code, avec seulement les briefs en plus.
- Lots : C (a à f), fini, puis D (a à f), à jouer.
- Sièges finis : 6 / 12 ; coupés par le banc : 0 ; à jouer : 6 (lot D).
- Fonctions notées : 36 / 72, dont 2 « pas jugé » (TUT-130 chez C/a, SYN-128 chez C/d).
- Aucune des 17 fonctions mal jugées en vague 1 n'est dans les briefs de cette discussion.

## Lot C : fini

- Self-test : 369 verts, 0 rouge, 0 en quarantaine, 136 sautés. Les six sièges ont joué sur ce seul self-test, aucun refus.

| Siège | Gestes | Fin | Mission selon le banc | Création | Fonctions notées |
|---|---|---|---|---|---|
| C/a | 110 | normale | partielle (« manque : basse ») | finie | 6 / 6 (TUT-130 « pas jugé » : modèle resté à 0 %, peut-être le réseau du banc) |
| C/b | 88 | normale | réussie | finie | 6 / 6 |
| C/c | 76 | normale | réussie | finie | 6 / 6 |
| C/d | 78 | normale | partielle (une seule piste de synthé) | finie | 6 / 6 (SYN-128 « pas jugé » : réglage grisé, le banc est un appareil sans MIDI) |
| C/e | 108 | normale | partielle (une seule piste de synthé) | en partie | 6 / 6 |
| C/f | 99 | normale | partielle (« pad Voix : non ») | finie | 6 / 6 |

- Gestes : 559 (compte de `mesures.json`). Aucun gel, moteur absent ni plantage.
- Banc contesté par deux testeurs, à trancher au tri : C/a a vu ses quatre notes de basse (écran 76), C/f a vu deux bouts de voix sur des pads (écrans 14, 67, 71).
- **Écarts de méthode déclarés par les testeurs** : des gestes partis ensemble, sans lire l'écran d'entre-deux. C/a : les trois chiffres du tempo (écrans 4 à 6) ; C/b : 13-14 ; C/c : 16 à 18 ; C/e : 80 ; C/f : écrans 65, 81 et 85 (celui de 85 a raté sa cible pour cette raison). `incidents-lot.tsv` est vide : il ne voit que les gestes groupés dans un même appel, pas des appels envoyés ensemble.
- Coût : `get_session` n'affiche aucun montant. Estimation par la droite de `PRIX.md` (14,87 $ + 3,02 c par geste) : environ 32 $, ouverture comprise ; ce n'est pas une mesure.
- Gardés dans git : rapports, journaux, mesures et textes des écrans et des sons. Les images (612 PNG, 91 Mo) restent hors de git et partiront avec la machine.
