# REP-BANC-PORTE-LARGE : la porte d'un paquet jouée en morceaux sur plusieurs machines

Rôle : CORRECTEUR (banc). Branche `eq/rep-banc-porte-large`.
Base : intégration du moment. REP-BANC-REJEUX (ouvert) change `rejeu-defauts.sh` : tu n'y touches pas ; s'il est fini avant ton « fini », fusionne sa tête et rejoue tes tests. Règles : `CLAUDE.md`, `docs/audits/ultra/EN-COURS.md` ; raison et mesures : `docs/audits/ultra/METHODE-RAPIDE.md` (R2, R2 bis) et `docs/audits/ultra/PLAN-ACTION-RAPIDE.md`.

## Défaut
La porte d'un paquet se joue à la file sur une seule machine : le portail (`porte-paquet.sh` : self-test, rejeux, filtres, traces ; 84 min de médiane, 135 pour trois lots), puis le pré-vol (`entree-paquet.sh`, quatre étapes à la file, 21 à 25 min). Rien ne permet de jouer un morceau ailleurs et de prouver qu'il a été joué sur le même code.

## Phrases d'acceptation
1. Après les fusions, la tête du paquet se pousse sur sa branche `eq/…` ; chaque morceau de la porte (le pré-vol, en un ou plusieurs morceaux ; le self-test et les rejeux, par lots ; les filtres ; les traces) peut se jouer seul, sur une autre machine, à partir de ce sha.
2. Chaque morceau rend un tampon qui nomme le paquet, le morceau, le code joué et son verdict ; il arrive à la machine d'entrée par une branche `eq/…`, jamais par un message recopié.
3. L'entrée dit « vert » seulement quand tous les morceaux attendus sont verts sur le même code ; un morceau manquant, rouge ou joué sur un autre code est nommé dans une phrase française, et l'entrée est refusée.
4. Un tampon copié d'un autre paquet ou d'un autre commit est refusé.
5. La liste des morceaux couvre tout : un test prouve qu'aucune étape du pré-vol et aucun rejeu n'est dans zéro morceau ni dans deux.
6. Sans option, sur une seule machine, les deux scripts font comme aujourd'hui (mêmes étapes, mêmes verdicts, mêmes codes de sortie) : leurs tests existants restent verts ; on y ajoute, on n'y change rien.
7. Ni fusion ni poussée sur l'intégration, comme aujourd'hui.

## Fichiers permis
`scripts/bench/entree-paquet.sh`, `scripts/bench/porte-paquet.sh`, `scripts/bench/tampon.sh`, `scripts/bench/test_entree_paquet.py`, `scripts/bench/test_porte_paquet.py`, un test neuf `scripts/bench/test_porte_large.py`. Interdits : `rejeu-defauts.sh`, `selftest.sh` (REP-BANC-REJEUX), `lots-ouverts.sh` (REP-BANC-RELAIS), `garde-transverse.sh`, `garde-classes.txt` (REP-BANC-ETIQUETTE), `fusion-equipes.sh`, `ci.yml`. Hors liste = « bloqué ».

## Outil existant
Aucun outil neuf : `scripts/bench/tampon.sh` scelle déjà un lot, l'arbre du code hors `docs/` (`tampon.sh code`) et ses résultats ; le réutiliser.

## Preuves
Commit « rouge: … » puis « vert: … » pour chaque phrase. `scripts/ci/controles-rapides.sh` vert. Un essai réel sur une tête de paquet déjà entrée, les morceaux joués depuis trois clones comme s'ils venaient de trois machines : durée de chaque morceau et du plus long dans le « fini ». Relecture neuve en dernier, qui cherche comment un morceau non joué, ou joué sur un autre code, pourrait passer pour vert. Ton « fini » propose le texte de la règle d'usage (qui joue quel morceau, sur combien de machines).

Demander au chef, travailler en silence, regrouper ses lectures : comme dans `docs/audits/ultra/GABARIT-FICHES-V3.md`.
