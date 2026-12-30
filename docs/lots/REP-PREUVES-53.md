# REP-PREUVES-53 : solder de vieux « vert sans rouge constaté »

Rôle : banc, preuves seulement. Branche `eq/rep-preuves-53`, partie de `ed6d21b6eb` (`eq/paquet-53`).

## Pourquoi
« Le juge du chantier ne monte pas » : intégration 1194 écarts, paquet 53 avec ses 9 preuves 1202. Dix de ses lignes ne peuvent pas être prouvées. On solde donc de vieilles dettes équivalentes, déjà dans l'intégration.

## Acceptation
Le juge, joué sur `eq/paquet-53b` (`c918cc9511`) plus les 9 preuves plus celles de ce lot, donne 1194 ou moins.

## Règles
Test joué pour de vrai sur le parent (rouge pour le défaut annoncé), puis sur le vert. Vert sur le parent ou ne compile pas : écarté et noté. Aucun test, script ni règle modifié.

## Fichiers
`docs/audits/ultra/rouges-constates/<sha>/`, ce fichier, `docs/audits/ultra/rep-preuves-53-rapport.md` et `-relecture.md`, `docs/decisions/rep-preuves-53.md`.
