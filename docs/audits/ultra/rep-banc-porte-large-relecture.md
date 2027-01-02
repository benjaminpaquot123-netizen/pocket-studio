# Relecture neuve : lot REP-BANC-PORTE-LARGE

Relecteur : sous-agents neufs, à l'aveugle, un par passage ; aucun n'a écrit le lot. Les constats des quatre premiers passages sont corrigés (rapport du lot, commits « rouge » et « vert »). Ci-dessous les trois derniers.

relu : 98bf1b3808 (814ca928f en entier, puis les deltas df247fe0f et 98bf1b3808 ; après 98bf1b3808, des textes seulement)

| N° | Gravité | Constat | État |
|---|---|---|---|
| 5.1 | moyen | des lignes « echec » du registre se perdent quand les traces reviennent en arrière | corrigé (df247fe0f, 98bf1b3808), test |
| 5.2 | moyen, faux vert | un document modifié pendant un morceau laisse un tampon vert | corrigé (df247fe0f), test |
| 5.3 | moyen | un nom accentué sous `docs/` est pris pour du code | corrigé (df247fe0f), test |
| 5.4 | mineur | `PS_SELFTEST_LOAD=00` retire l'épreuve de charge | corrigé (df247fe0f), test |
| 5.5 | mineur | un refus pendant les traces laisse des commits locaux | corrigé (df247fe0f, 98bf1b3808) |
| 5.6 | mineur | registre supprimé : trace Python au lieu d'un refus | corrigé (df247fe0f), sans test |
| 5.7 | mineur | traces écrites à la main sous `portail/` non signalées | limite écrite au rapport |
| 6.1 | moyen | un arrêt demandé pendant les traces laisse des fichiers et un faux « ok » au registre | corrigé en partie (98bf1b3808), test ; reste 7.1 |
| 6.2 | moyen | le même refus, deux fois le même jour, ne garde qu'une ligne | corrigé (98bf1b3808), test |
| 6.3 à 6.5 | mineur | refus « code changé » sans retour en arrière ; ligne en double si le retour échoue ; nom non UTF-8 | corrigés (98bf1b3808), sans test |
| 6.6 | mineur | un nom à guillemets est pris pour du code (faux refus) | limite écrite au rapport |
| 7.1 | moyen | un arrêt entre l'écriture de `docs/DECISIONS.md` et le commit des traces laisse l'atelier à remettre à la main ; rejeu refusé, rien de perdu, pas de faux vert | ouvert, limite écrite au rapport |
| 7.2 | mineur | un second arrêt pendant le retour en arrière peut perdre une ligne du registre | ouvert |
| 7.3 | mineur | arrêt au clavier : pas de retour en arrière | ouvert, limite écrite au rapport |
| 7.4 à 7.6 | mineur | registre illisible en UTF-8 ; registre non suivi ; coupure juste après une poussée acceptée | ouverts |

Aucun chemin de faux vert trouvé aux deux derniers passages. Joué par le relecteur : essais jouets et la classe `Sentence2` ; ni les suites entières, ni le vrai portail.

Verdict : 0 bloquant, 0 grave
