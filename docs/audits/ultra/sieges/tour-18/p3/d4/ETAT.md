# Tour 18, paquet 3, discussion 4 : état

- Commit testé (figé) : `308c62f7447d11ffa23755ca7d52f796996da0ff` (intégration, CI complète verte). Les commits suivants de la branche n'ajoutent que ce dossier (les rapports nomment `4e7f6d868`, même code) ; aucune fusion jusqu'au « fini ».
- Sièges finis : 5 / 12 (Ga, Gb, Gc, Ge, Gf). Coupé par le banc avant 100 gestes : 1 (Gd, à 5 gestes), à rejouer une fois. À jouer : lot H (6 sièges), puis le rejeu de Gd dans un petit lot à part (`lot-rejeu/`, avec son propre self-test).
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
