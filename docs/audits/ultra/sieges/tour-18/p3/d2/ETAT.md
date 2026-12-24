# Tour 18, paquet 3, discussion 2 : état

- Commit testé (figé) : `308c62f7447d11ffa23755ca7d52f796996da0ff` (code de l'appli et du banc). Les rapports citent `682634913` (lot C) et `cc3d34cc0` (lot D) : le même code, avec seulement des fichiers de ce dossier en plus.
- Lots : C (a à f) et D (a à f), finis. Rien ne reste à jouer.
- Sièges finis : 12 / 12 ; coupés par le banc : 0 ; rejoués : 0 ; gestes : 1 111.
- Fonctions notées : 72 / 72, dont 5 « pas jugé » (TUT-130 chez C/a, SYN-128 chez C/d, LIV-062 et LIV-063 chez D/a, MOR-019 chez D/e).
- Coût des deux lots : environ 48 $, estimé par la droite de `PRIX.md` (14,87 $ + 3,02 c par geste), pas mesuré : `get_session` n'affiche aucun montant.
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

## Lot D : fini

- Self-test : 369 verts, 0 rouge, 0 en quarantaine, 136 sautés. Les six sièges ont joué sur ce seul self-test, aucun refus.

| Siège | Gestes | Fin | Mission selon le banc | Création | Fonctions notées |
|---|---|---|---|---|---|
| D/a | 105 | normale | partielle (premier son en 2 gestes, visé : 1) | en partie | 6 / 6 (« pas jugé » : LIV-062, aucun fichier son dans le sélecteur du banc ; LIV-063, modèle resté à 0 %, peut-être le réseau du banc) |
| D/b | 99 | normale | réussie | finie | 6 / 6 (RYT-031 « en partie ») |
| D/c | 74 | normale | partielle (« pad Voix : non ») | finie | 6 / 6 |
| D/d | 106 | normale | partielle (« un son sur une seule piste avec des notes ») | finie | 6 / 6 (MOR-119 et MOR-123 « en partie ») |
| D/e | 112 | normale | réussie | finie | 6 / 6 (MOR-019 « pas jugé » : le banc ne sait pas faire « appui long puis glisser » d'un trait) |
| D/f | 56 | normale | non (niveaux : streaming −14,1 LUFS, crête 1,0 dBTP ; club −10,9 LUFS, crête 3,3 dBTP) | finie | 6 / 6 (REM-101 « en partie ») |

- Gestes : 552 (compte de `mesures.json`). Aucun gel, moteur absent ni plantage.
- À trancher au tri :
  - D/c a retrouvé trois phrases de voix sur les live-pads 1 à 3 (écrans 29, 46, 47), alors que le banc dit « pad Voix : non » ; même désaccord que C/f.
  - D/d a choisi un son, changé un réglage et gardé le son (écrans 55, 74, 83, 106), alors que le banc dit « partielle ».
  - D/f : les deux fichiers sont faits, c'est leur niveau qui manque la cible. Le testeur soupçonne aussi que le « morceau de l'ami » est son propre export resservi par le banc (écran 27).
- **Écarts de méthode déclarés par les testeurs**, malgré la consigne « un seul appel par message ». Gestes partis ensemble : D/a 6-7 ; D/b 9-10 et 89-90 ; D/d 104-105 (le second a raté le curseur, refait) ; D/e 10-11 (le second, à l'aveugle, a touché un pad). Image ou notes demandées avec un geste : D/c, D/d, D/e, D/f. `incidents-lot.tsv` est vide : il ne voit pas ces appels envoyés ensemble.
- Gardés dans git : comme au lot C. Les images (617 PNG, 82 Mo) restent hors de git. Pour les deux lots, les commandes, `meta`, self-tests et `junit` sont gardés aussi ; images et journaux bruts de Gradle sont écartés par le `.gitignore` de ce dossier.
