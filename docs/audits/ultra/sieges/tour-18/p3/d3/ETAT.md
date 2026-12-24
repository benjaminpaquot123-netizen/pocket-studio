# Tour 18, paquet 3, discussion 3 : état

- Commit testé (figé) : `308c62f7447d11ffa23755ca7d52f796996da0ff` (appli et banc). Aucune fusion jusqu'au « fini » ; les commits de cette branche n'ajoutent que ce dossier.
- 12 sièges : lots E et F. 12 finis, 0 coupé, 0 à jouer.
- Les rapports écrivent `b2c20444` (lot E) et `c248f3c9` (lot F) : c'est ce même code, plus les seuls textes de la discussion.
- 72 fonctions notées sur 72 : 57 marchent, 6 en partie, 9 pas jugées, 0 cassée.

| Siège | État | Gestes | Création | Note |
|---|---|---|---|---|
| Ea | fini | 109 | en partie | mission partielle (moins de 3 parties, partage fait) ; 6 fonctions sur 6 (RYT-087 et RYT-091 « pas jugé » : boutons hors du pouce gauche) |
| Eb | fini | 74 | finie | mission réussie ; 6 sur 6 (SYN-106 « pas jugé » : le sélecteur du banc ne propose aucun fichier) |
| Ec | fini | 91 | finie | mission réussie ; 6 sur 6 |
| Ed | fini, budget de gestes atteint | 117 | en partie | mission partielle selon le banc (« un son sur une seule piste avec des notes ») ; le testeur dit ses 3 buts atteints ; 6 sur 6 (MOR-096 « pas jugé ») |
| Ee | fini | 102 | en partie | mission partielle (même motif que Ed) ; 6 sur 6 |
| Ef | fini, arrêté par le testeur | 61 | en partie | mission partielle (premier son en 4 gestes, visé 1) ; 6 sur 6 (LIV-053 et LIV-073 « pas jugé », LIV-057 « en partie ») |
| Fa | fini | 74 | finie | mission partielle (premier son en 2 gestes, visé 1) ; 6 sur 6 (LIV-029, LIV-033, LIV-037 « pas jugé » : l'effet ne s'entend pas au banc) |
| Fb | fini | 57 | finie | mission partielle (premier son en 5 gestes, visé 1) ; 6 sur 6 (LIV-001 « en partie ») |
| Fc | fini | 111 | finie | mission partielle (même motif que Ed) ; 6 sur 6 (TUT-115 « en partie ») |
| Fd | fini | 66 | finie | mission réussie ; 6 sur 6 |
| Fe | fini | 74 | finie | mission réussie ; 6 sur 6 (ACC-117 « en partie ») |
| Ff | fini | 110 | finie | mission réussie ; 6 sur 6 (RYT-083 et RYT-084 « en partie ») |

## Lot E
- Self-test vert : 369 verts, 0 rouge, 0 en quarantaine, 136 sautés. Banc : 14 min 27.
- Aucun arrêt par le banc, aucun plantage, aucun gel. Ordre d'ouverture : a, b, c, puis e, f, d.
- `incidents-lot.tsv` : 12 « fichiers hors des sièges » = les briefs, retouchés par le coordinateur (consignes de conduite ajoutées) pendant le banc ; ce ne sont pas les testeurs.
- Écarts de conduite, avoués dans les rapports : des gestes partis ensemble sans lire l'écran entre deux (les six sièges, surtout Ec, écrans 61 à 72), et une première commande avec `ls`, `git status` ou `git log`. Aucun code de l'appli lu. Briefs du lot F durcis : un seul appel par message.
- Coût : environ 53 $ au tarif supposé (sièges 49 $, discussion depuis sa coupure 4 $). Ce tarif surestime : P1 D3 annonçait ainsi 88 $, le chef a relevé 47,07 $ ; recalé, environ 28 $. Au-dessus du seuil de 45 $ dans le premier calcul, dessous dans le second, et limites de prix levées par Benjamin le 2026-12-22 : le lot F part.

## Lot F
- Self-test vert : 369 verts, 0 rouge, 0 en quarantaine, 136 sautés. Banc : 13 min 53. Ordre d'ouverture : a, b, c, puis e, f, d.
- Aucun arrêt par le banc, aucun plantage, aucun gel, aucun fichier hors des sièges.
- Fe : `moteur_absent` vaut 4 dans les mesures (le journal de l'appli, affiché dans son rapport de bug, écrit « son NON ouvert (moteur absent) » : le banc tourne sans moteur audio ; ce n'est pas un plantage).
- Écarts de conduite, avoués : malgré le brief durci, des appels envoyés ensemble une à quatre fois par siège, dont un geste parti sans lire l'écran d'avant chez Fa, Fc, Fd et Ff ; et une première commande avec `ls`, `git status` ou `git log`. Aucun code de l'appli lu.
- Coût au tarif supposé : sièges F 51 $ ; total des deux lots et de la discussion depuis sa coupure 107 $, soit environ 57 $ recalé comme ci-dessus (déduction, pas une mesure).

## À trancher par le tri
- LIV-029, LIV-033, LIV-037 : à juger à l'oreille, pas par un siège.
- Fe : le banc a compté le rapport de bug partagé comme fichier de la mission ; le testeur dit avoir aussi partagé le morceau (écran 74).
- Missions « padlive » de Fa et Fb : « partielle » pour le seul nombre de gestes avant le premier son.
- « Hors du pouce » : Ea (main gauche) et Ef (une main) n'ont pas pu ouvrir la bibliothèque, le choix du pack ni « Kaydet ». Limite de portée simulée par le banc : à confirmer avant de le dire défaut.
- SYN-106 (Eb) : aucun fichier son proposé par le banc.
- Missions « synthe » de Ed, Ee et Fc : « partielle » selon le banc, alors que les testeurs ont vu un son choisi et gardé.
