# Tour 18, paquet 3, discussion 4 : état

- Commit testé (figé) : `308c62f7447d11ffa23755ca7d52f796996da0ff` (intégration, CI complète verte). Les commits suivants de la branche n'ajoutent que ce dossier (les rapports nomment `4e7f6d868`, même code) ; aucune fusion jusqu'au « fini ».
- Sièges finis : 12 / 12 (Ga à Gf, Ha à Hf). Gd, coupé par le banc à 5 gestes, a été rejoué une fois (`lotG-rejeu/`) et fini. Coupés restants : 0. À jouer : rien.
- Fonction mal jugée en vague 1 présente dans les briefs : LIV-077 (siège Gd), à noter en premier.

## Lot G : 5 sièges finis, 1 coupé, à rejouer
Self-test : 369 verts, 0 rouge, 0 en quarantaine, 136 sautés. a, b, c puis d, e, f joués sur ce même self-test, sans refus.

| Siège | Gestes | Fin | Mission selon le banc | Fonctions notées | Création |
|---|---|---|---|---|---|
| Ga | 101 | `fin` | synthe : partielle (un son sur une seule piste avec des notes) | 6 sur 6 | finie |
| Gb | 91 | `fin` | remix-voix : réussie | 6 sur 6 | finie |
| Gc | 96 | `fin` | mon-morceau : partielle (manque : mélodie) | 6 sur 6 | finie |
| Gd | 5 | coupé : « rien ne change (5 écrans identiques) » | padlive : « réussie » sur le seul premier son, à ne pas compter | 6 lignes, mais une seule jugée (LIV-068) | non |
| Ge | 104 | `fin` | mon-morceau : réussie | 6 sur 6 | finie |
| Gf | 117 | budget | synthe : partielle | 6 sur 6 | en partie (pastilles 46 à 50 pas vues) |

- Gestes : 514. Gels : 0, plantages : 0, fichiers écrits hors des sièges : 0 (`incidents-lot.tsv` vide).
- Coupure de Gd : Filtre, Écho et Roulement tenus à la suite ne laissent aucune trace dans l'écran rendu, une fois le doigt levé ; le banc compte « rien ne change » et ferme. Il avait prévenu au troisième écran identique et le testeur a continué. La consigne « LIV-077 en premier » y a mené tout droit : au rejeu, un geste qui change l'écran sera à glisser entre deux effets tenus.
- **Écarts de méthode à peser au tri**, dits par les testeurs eux-mêmes (`incidents-lot.tsv` ne les voit pas) : gestes ou lectures groupés dans un même envoi, 2 fois chez Ga, 7 chez Gb, 2 chez Gc (geste 23 joué sans avoir lu l'écran 23), 1 chez Gd, 2 chez Ge (dont un `echo` vide), 6 chez Gf. Gc a relu ses propres écrans, après `fin`, dans la transcription de sa session ; Gf a ouvert son `journal.txt` une fois en cours de partie, Ge aussi. Sièges gardés : la règle ne rejoue que ceux que le banc coupe.
- Coût estimé (14,87 $ par discussion + 3,02 c par geste, comme `prix.py`) : environ 30 $, sous la limite de 45 $. `get_session` n'affiche pas de montant : c'est une estimation, pas une mesure.
- Hors git : images, `etat/`, `junit/`, journaux du self-test.

## Lot H : 6 sièges finis
Self-test : 369 verts, 0 rouge, 0 en quarantaine, 136 sautés. a, b, c puis e, f, d joués sur ce même self-test, sans refus.

| Siège | Gestes | Fin | Mission selon le banc | Fonctions notées | Création |
|---|---|---|---|---|---|
| Ha | 98 | `fin` | projet-vide : partielle (2 pistes sur 6, 3 parties sur 8 ; export fait) | 6 sur 6 | finie |
| Hb | 54 | `fin` | synthe : non (aucune piste de synthé avec des notes) | 6 sur 6 | finie |
| Hc | 80 | `fin` | boucle-imposee : partielle (manque : rythme) | 6 sur 6 | en partie |
| Hd | 80 | `fin` | premier-morceau : partielle (moins de 3 parties ou de 2 min ; fichier partagé) | 6 sur 6 (RYT-004 en partie) | finie |
| He | 118 | `fin` | mon-morceau : partielle (manque : mélodie) | 6 sur 6 (ACC-021 en partie, TUT-082 pas jugé) | en partie |
| Hf | 85 | `fin` | mon-morceau : réussie | 6 sur 6 | finie |

- Gestes : 515. Gels : 0, plantages : 0, sièges coupés par le banc : 0. Les six se sont arrêtés d'eux-mêmes, sous leur budget de 120 : la règle du rejeu ne vise que les sièges coupés.
- La ligne « fichier écrit hors des sièges : mesures.json » d'`incidents-lot.tsv` vient du coordinateur, pas d'un testeur : `seat-metrics.py` lancé par erreur sur le dossier du lot pendant le jeu. Le fichier, vide de toute mesure, est retiré.
- À peser au tri : Hb dit avoir choisi, réglé et gardé un son sur Acid 303, le banc ne voit aucune piste de synthé avec des notes. Hc a tapé des coups tombés à côté des temps, calage du banc possible (`banc?: rythme`).
- Écarts de méthode dits par les testeurs : appels groupés dans un même message, 2 fois chez Ha (geste 100 joué sans avoir lu l'écran 100), 1 chez Hb, 2 chez Hc, 1 chez Hd (refusé par le banc), 1 chez He, 2 chez Hf (geste 68 joué sans avoir lu l'écran 68). He a perdu une partie de ses notes vers l'écran 82 et revérifié les gestes d'avant dans son journal. Hb a aussi relu sa propre transcription après `fin`.
- Coût estimé des deux lots : environ 46 $ (1 029 gestes), même calcul que plus haut.

## Rejeu de Gd : fini (2026-12-24)
- Pourquoi : coupé par le banc avant 100 gestes, donc rejoué une fois, par un testeur neuf, avec le même brief (seul le dossier change). **Les deux passages comptent pour un seul siège.** Le coordinateur avait prévenu le testeur de changer d'écran entre deux effets tenus.
- Self-test : 339 verts, 0 rouge, 0 en quarantaine, 106 sautés (un seul profil de siège ici, six dans les lots G et H).
- Résultat : 72 gestes, fini par le siège lui-même, padlive réussie, création finie, 6 fonctions sur 6. 0 gel, 0 plantage, 0 fichier hors du siège.
- LIV-077 (mal jugée en vague 1) : jugée cette fois, « marche: oui », les six effets tenus ; leur effet sur le son n'est pas jugé.
- Écarts dits par le testeur : gestes 16 et 17, puis 60 et 61, envoyés par paires (le 61 sans avoir lu l'écran 60).

## Total de la discussion
12 sièges finis sur 12, 72 lignes de fonction sur 72 (sans compter le double de Gd) : 60 « oui », 10 « en partie » (SYN-072, SYN-075, SYN-137, REM-021, REM-022, MOR-101, TUT-094, TUT-109, RYT-004, ACC-021), 2 « pas jugé » (MOR-098, TUT-082). 1 101 gestes, passage coupé de Gd compris. Coût estimé (pas mesuré) : environ 48 $.
