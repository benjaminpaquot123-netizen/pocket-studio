# Tour 18, paquet 1, discussion 3 : état

Commit testé : 2ddcf9692bad837b60b644f8502695148da03e23 (code de l'appli et du banc = ab641c27d3c585e44b331feef34b108725375c05), figé jusqu'au « fini ».
Les rapports écrivent 4f22d773 : c'est ce même code, plus les seuls textes de découpe de la discussion.

| Siège | État | Gestes | Création | Note |
|---|---|---|---|---|
| Ea | fini | 113 tours | finie | mission réussie, 6 fonctions sur 6 |
| Eb | coupé par le banc à 91 gestes, à rejouer une fois (lot G) | 91 | finie | « rien ne change (5 écrans identiques) » : feuille « Prêt à partager ? » en police 200, glissements refusés « doigt couvert » ; partage non atteint ; 6 fonctions notées sur 6 |
| Ec | fini | 81 tours | finie | mission réussie, 6 sur 6 |
| Ed | fini | 96 | finie | mission réussie, 6 sur 6 |
| Ee | fini | 106 | en partie | mission réussie, 6 sur 6 (TUT-096 « pas jugé » : le banc dit « rien ne joue ») |
| Ef | fini, budget de gestes atteint | 114 | finie | mission non réussie selon le banc, 6 sur 6 (SYN-050 « pas jugé » : le sélecteur du banc ne propose aucun son) |
| Fa | fini | 110 | finie | mission réussie, 6 fonctions sur 6 (SYN-106 « pas jugé » : le sélecteur du banc ne propose aucun fichier) |
| Fb | coupé par le banc à 26 gestes, à rejouer une fois (lot G) | 26 | non | « rien ne change (5 écrans identiques) » : appuis longs envoyés en série par le testeur, faute de conduite et non du banc ; 6 lignes de fonction, mais LIV-032, LIV-033 et LIV-037 pas cherchées |
| Fc | fini | 85 | finie | mission « non » selon le banc (aucune piste de synthé avec des notes), buts faits sur le 303 selon le testeur ; 6 sur 6 (SYN-004 « en partie ») |
| Fd | fini | 79 | finie | mission réussie, 6 sur 6 (REM-004 « en partie ») |
| Fe | fini | 109 | finie | mission partielle (premier son en 2 gestes, visé 1), 6 sur 6 |
| Ff | fini, budget de gestes atteint | 113 | finie | mission partielle selon le banc (2 pistes et 0 partie comptées, l'écran en montrait 6 et 3 : à vérifier au tri), 6 sur 6 |
| Ga | à jouer | - | - | rejeu de Eb, même profil, testeur neuf |
| Gb | à jouer | - | - | rejeu de Fb, même profil, testeur neuf |

## Lot E
- Self-test vert : 359 verts, 0 rouge, 136 sautés.
- 6 sièges sur un seul self-test avec `--max-workers=3` : marche. Gradle lance les suivants quand une place se libère, pas dans l'ordre alphabétique (e et f avant d). Banc : 12 min 14.
- Contrôle après les 3 premiers sièges : 1 arrêt par le banc sur 3, le lot continue. Aucun plantage, aucun gel.
- Écarts de conduite : plusieurs gestes envoyés dans un même appel (`incidents-lot.tsv`), et quelques `ls` ou `git status` hors `human-act.py`, avoués dans les rapports.
- Coût : environ 39 $, estimé d'après les jetons des 6 sous-agents et de la discussion, avec un tarif supposé ; `get_session` ne donne pas de prix. Sous les 45 $.

## Lot F
- Self-test vert : 359 verts, 0 rouge, 136 sautés. Banc : 11 min 04, aucun fichier hors des sièges, aucun plantage, aucun gel.
- 1 arrêt par le banc sur 6 (Fb).
- Écarts de conduite : gestes groupés dans un même appel (`incidents-lot.tsv`) ; quelques `ls`, `git status` ou lectures de `journal.txt` avoués ; Fc a vu ETAT.md (résultats du lot E) avant de jouer. Aucun code de l'appli lu.
- Les rapports écrivent 25b9225d : même code, plus les seuls textes du lot E.
- Coût : environ 35 $ pour les 6 sièges, même estimation à tarif supposé ; environ 77 $ depuis le début, discussion comprise.
