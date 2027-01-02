code testé : 28f75f003e3195bae848bc356edc48742b07f53d

# Balayage complet du tuto (robot du banc, lot P-65), 2027-01-02

Tant que les sièges sont suspendus, ce balayage tient lieu de siège de contrôle (CLAUDE.md, « Le tuto est une seule zone »). Joué par la discussion du paquet 57, sur la branche du lot relayée, avec `scripts/bench/tuto-sweep.sh`.

- bloqués : 0
- graves neufs : 0
- finitions : 27 (8 « déjà fait » à tort, 5 noms cités absents, 14 textes coupés à l'écran).
- étendue : 1927 étapes validées, 6761 textes, 15 langues, 32 cas à l'écran ; 34 tests joués, 0 rouge. Les 32 sautés sont les cas `drive` hérités du siège, qui demandent `-Phuman.dir`.

Comparé au balayage de P-21 (27 finitions), joué la même nuit : validation, textes, écran et comptes identiques à l'octet près. Deux sorties annexes diffèrent : le nombre de textes longs par cours, langue et largeur (`text-long200.tsv`) et un journal d'écran japonais ; aucune n'entre dans le compte. P-65 touche la zone du tuto par les fichiers `tuto/`, les cours et leurs traductions.

Pas mesuré : le parcours d'une vraie personne ; à l'écran, seule l'étape de la grille techno est dessinée.
