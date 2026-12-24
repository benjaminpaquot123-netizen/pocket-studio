# Tour 18, paquet 3, discussion 3 : état

- Commit testé (figé) : `308c62f7447d11ffa23755ca7d52f796996da0ff` (appli et banc). Aucune fusion jusqu'au « fini » ; les commits de cette branche n'ajoutent que ce dossier.
- 12 sièges : lots E et F. Lot E fini (6 sièges). À jouer : lot F (6).
- Les rapports du lot E écrivent `b2c20444` : c'est ce même code, plus les seuls textes de découpe de la discussion.

| Siège | État | Gestes | Création | Note |
|---|---|---|---|---|
| Ea | fini | 109 | en partie | mission partielle (moins de 3 parties, partage fait) ; 6 fonctions sur 6 (RYT-087 et RYT-091 « pas jugé » : boutons hors du pouce gauche) |
| Eb | fini | 74 | finie | mission réussie ; 6 sur 6 (SYN-106 « pas jugé » : le sélecteur du banc ne propose aucun fichier) |
| Ec | fini | 91 | finie | mission réussie ; 6 sur 6 |
| Ed | fini, budget de gestes atteint | 117 | en partie | mission partielle selon le banc (« un son sur une seule piste avec des notes ») ; le testeur dit ses 3 buts atteints ; 6 sur 6 (MOR-096 « pas jugé ») |
| Ee | fini | 102 | en partie | mission partielle (même motif que Ed) ; 6 sur 6 |
| Ef | fini, arrêté par le testeur | 61 | en partie | mission partielle (premier son en 4 gestes, visé 1) ; 6 sur 6 (LIV-053 et LIV-073 « pas jugé », LIV-057 « en partie ») |

## Lot E
- Self-test vert : 369 verts, 0 rouge, 0 en quarantaine, 136 sautés. Banc : 14 min 27.
- Aucun arrêt par le banc, aucun plantage, aucun gel. Ordre d'ouverture : a, b, c, puis e, f, d.
- `incidents-lot.tsv` : 12 « fichiers hors des sièges » = les briefs, retouchés par le coordinateur (consignes de conduite ajoutées) pendant le banc ; ce ne sont pas les testeurs.
- Écarts de conduite, avoués dans les rapports : des gestes partis ensemble sans lire l'écran entre deux (les six sièges, surtout Ec, écrans 61 à 72), et une première commande avec `ls`, `git status` ou `git log`. Aucun code de l'appli lu. Briefs du lot F durcis : un seul appel par message.
- Coût : environ 53 $ au tarif supposé (sièges 49 $, discussion depuis sa coupure 4 $). Ce tarif surestime : P1 D3 annonçait ainsi 88 $, le chef a relevé 47,07 $ ; recalé, environ 28 $. Au-dessus du seuil de 45 $ dans le premier calcul, dessous dans le second, et limites de prix levées par Benjamin le 2026-12-22 : le lot F part.

## À trancher par le tri
- « Hors du pouce » : Ea (main gauche) et Ef (une main) n'ont pas pu ouvrir la bibliothèque, le choix du pack ni « Kaydet ». Limite de portée simulée par le banc : à confirmer avant de le dire défaut.
- SYN-106 (Eb) : aucun fichier son proposé par le banc.
- Missions « synthe » de Ed et Ee : « partielle » selon le banc, alors que les testeurs ont vu un son choisi et gardé.
