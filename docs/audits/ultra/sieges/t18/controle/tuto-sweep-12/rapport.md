code testé : ae7ae779704d8148fae45b053f4fca967c489e29

# Balayage complet du tuto (robot du banc, lot T18-12 relayé), 2026-12-31

Tant que les sièges sont suspendus, ce balayage tient lieu de siège de contrôle (CLAUDE.md, « Le tuto est une seule zone »). Joué par la discussion du paquet 56, avec `scripts/bench/tuto-sweep.sh`, sur la branche du lot après sa fusion avec le paquet.

- bloqués : 0
- graves neufs : 0
- finitions : 27 (8 « déjà fait » à tort, 5 noms cités absents, 14 textes coupés à l'écran). Validation et texte identiques ligne à ligne au balayage de `sieges/c18t/controle/tuto-sweep/` ; à l’écran, 7 lignes sont les mêmes textes à une autre hauteur (de 5 à 42 pixels) et 2 finitions ont disparu (fr et ja, phone360, police 100). Aucune finition neuve.
- BUILD SUCCESSFUL, 0 rouge ; 32 cas sautés : les cas `drive` hérités du siège, qui demandent `-Phuman.dir`.

Pas mesuré : le parcours d'une vraie personne ; à l'écran, seule l'étape de la grille techno est dessinée.
