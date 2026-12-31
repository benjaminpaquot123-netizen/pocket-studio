# Lot REP-TUTO-7 (correcteur, branche eq/rep-tuto-7), qui finit REP-TUTO-6

Base : 78acbb98db (tête de `eq/rep-tuto-6`, qui contient REP-FILTRE d59f1528b7 et REP-RESTES-ECRANS 8d251b2a97). Tout est « tenté » : c'est à un testeur neuf de le constater.

| Point | Phrase d'acceptation | Preuve |
|---|---|---|
| 1 | Même avec la ligne du tempo affichée, j'atteins « Enregistrer » et il marche. | `RepTuto7AudioTest` |
| 2 | Panneau du tuto replié, après « Créer la partie « Drop » », je lis quoi faire sans devoir toucher « Lire ». | `RepTuto7PanelTest` |
| RT6-7b, suite | Le bouton que le tuto me demande encore est sous mes yeux, sans le chercher. | `RepTuto7KnobTest` |
| 3a | Le graphique ne bouge pas quand je passe de 1 à 2 courbes. | déjà fait, plausible : `RepTuto7CurveCardTest` mesure la hauteur de la carte |
| 3b | « Mettre « Drop » dans le morceau » à 128 parties. | pas fait : reste |

Les 8 points de REP-TUTO-6 et leurs tests sont repris dans le rapport : `docs/audits/ultra/rep-tuto-7-rapport.md`.
