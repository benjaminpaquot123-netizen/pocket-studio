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
| Fa à Ff | à jouer | - | - | - |

## Lot E
- Self-test vert : 359 verts, 0 rouge, 136 sautés.
- 6 sièges sur un seul self-test avec `--max-workers=3` : marche. Gradle lance les suivants quand une place se libère, pas dans l'ordre alphabétique (e et f avant d). Banc : 12 min 14.
- Contrôle après les 3 premiers sièges : 1 arrêt par le banc sur 3, le lot continue. Aucun plantage, aucun gel.
- Écarts de conduite : plusieurs gestes envoyés dans un même appel (`incidents-lot.tsv`), et quelques `ls` ou `git status` hors `human-act.py`, avoués dans les rapports.
- Coût : environ 39 $, estimé d'après les jetons des 6 sous-agents et de la discussion, avec un tarif supposé ; `get_session` ne donne pas de prix. Sous les 45 $.
