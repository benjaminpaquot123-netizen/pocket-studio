# Lot REP-FILTRE (correcteur, branche eq/rep-filtre)

Base : T18-14 (3b42e9a7c9), plus `eq/bentest-simu2` et `eq/rep-restes-mix`. Tout est « tenté » : c'est à un testeur neuf de le constater.

| Point | Phrase d'acceptation | Preuve |
|---|---|---|
| S2-1 | Quand je viens de choisir « Coupure », je vois « Morceau » en entier, sans chercher. | `SimuCma47EtatsTest#songButtonShownAfterTheSetting*` |
| S2-2 | Quand je dessine ma courbe, elle suit mon doigt du début à la fin, le graphe ne bouge pas. | `SimuCma47EtatsTest#theGraphStaysUnderTheFinger*` |
| S2-3 | En très grande police, je lis « Chapitres » en entier à chaque étape. | `SimuCma47EtatsTest#veryLargeText*`, `RepFiltreRowWordsTest` |
| 4 | Quand ma courbe n'est pas sur le Drop, le tuto me dit où la dessiner. | `RepFiltreTutoTest`, `RepFiltreModelTest` |
| 5 | Quand je touche « Créer la partie « Drop » », le Drop est dans le morceau, je peux dessiner tout de suite. | idem |
| 6 | Depuis « Chapitres » sur un morceau vide, l'appli pose mes parties, et la courbe dessinée comme elle le dit valide l'étape. | idem |
| 7 | Après « Poser ce qui manque », je lis tout de suite quel volume régler. | `RepFiltreTutoTest` |

Rapport : `docs/audits/ultra/rep-filtre-rapport.md`. Choix : `docs/decisions/rep-filtre.md`.
