code testé : c62f115a165a01b8a775d591f06d9e274c4f2cd6

# Balayage complet du tuto (robot du banc, lot P-55), 2027-01-02

Tant que les sièges sont suspendus, ce balayage tient lieu de siège de contrôle (CLAUDE.md, « Le tuto est une seule zone »). Joué par la discussion du paquet 57, sur la branche du lot relayée, avec `scripts/bench/tuto-sweep.sh`.

- bloqués : 0
- graves neufs : 0
- finitions : 27 (8 « déjà fait » à tort, 5 noms cités absents, 14 textes coupés à l'écran).
- étendue : 1927 étapes validées, 6761 textes, 15 langues, 32 cas à l'écran ; 34 tests joués, 0 rouge. Les 32 sautés sont les cas `drive` hérités du siège, qui demandent `-Phuman.dir`.

Comparé au balayage de P-10 (31 finitions) : validation et textes identiques ligne à ligne ; à l'écran, quatre lignes de moins et aucune neuve. Ces quatre lignes étaient la seconde ligne d'un texte déjà listé : les mêmes textes restent coupés à l'arrivée sur l'étape, ils ne le sont plus après « Lire la suite ». Des 14 restantes, sept sont dessinées 5 ou 6 points plus bas, et le français Pro pliable 200 % 31 points plus haut (cause non cherchée). Le balayage de P-14, que le lot portait avant la fusion, donne le même `screen.tsv` à l'octet près : l'écart avec P-10 ne vient pas de P-55.

Pas mesuré : le parcours d'une vraie personne ; à l'écran, seule l'étape de la grille techno est dessinée.
