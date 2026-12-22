# REP-BANC-RELAIS : rapport

Branche `eq/rep-banc-relais`, code `b7e7f596a`. Le lot ne touche que le contrôle « un fichier = un seul lot ouvert » et son test ; rien dans l'appli. États : « tenté ».

| Phrase de la fiche | État | Rouge → vert |
|---|---|---|
| 1. Deux lots empilés sur un même fichier passent | tenté | e59722f3e → 1d15dc1ed |
| 2. Deux lots côte à côte sont toujours refusés, même partis d'un même troisième lot | tenté | e59722f3e → 1d15dc1ed ; da5a102b7 → 7edaa5643, insuffisant ; 6afe6a2a5 → 62371e7d4 |
| 3. `--libres --depuis <branche ou commit>` : libre si seuls les lots de départ tiennent le fichier | tenté | e59722f3e → 1d15dc1ed |
| 4. Une correction du prédécesseur donne « fusionne la tête de X » | tenté | e59722f3e → 1d15dc1ed ; 8d3bfcdd5 → fd9c7bec7 ; 9c5a0a93a → b89fc41c1, remplacé ; bce9edf50 → b7e7f596a |

Aussi corrigés : `--branche` inconnue est une erreur (c'était un faux vert), noms de fichiers accentués, `--depuis` vide.

## Contrôles, sur b7e7f596a (le 2026-12-22)
- `scripts/bench/test_lots_ouverts.sh` : 0 rouge. `scripts/bench/selftest.sh` : 391 verts, 0 rouge, 168 sautés.
- `scripts/ci/controles-rapides.sh` (la fiche écrit `scripts/bench/controles-rapides.sh`, qui n'existe pas) : premier passage ROUGE, lancé en même temps que le self-test : `test_pre_vol.sh`, cas « G4: no « fichiers: » line », où la branche a été prise pour une « branche en vol ». Rejoué seul aussitôt, `test_pre_vol.sh` est vert. Cause non trouvée ; ni ce test ni `pre-vol.sh` ne sont changés par ce lot. Second passage entier : vert.
- 296 histoires git au hasard contre un oracle à part, sur 62371e7d4 (depuis, seul le texte d'un conseil a changé) : toutes paires comparées, aucun conflit raté, aucun refus à tort. L'oracle ne connaît ni les renommages ni les fichiers changés dans un commit de fusion.
- Vitesse sur le vrai dépôt (13 lots ouverts) : environ 1,1 s ; l'ancien script : 1,4 s à la relecture.

## Un choix à connaître
Dans une chaîne `un`, `deux`, `trois`, quand `deux` a fusionné une correction de `un`, `trois` est refusé jusqu'à ce qu'il fusionne `deux` (le message le dit), et `un` aussi tant que `trois` ne l'a pas fait. Git montre exactement le même graphe pour deux lots côte à côte réunis par un troisième, que la fiche veut toujours refuser : laisser passer l'un, c'était laisser passer l'autre. Ce refus remplace l'attente contraire des tests « review 2 » écrits plus tôt dans ce lot.

## Ce qui n'est pas vert ou pas pris
- `scripts/bench/pre-vol.sh` (hors liste) ajoute toujours « le second lot attend l'entrée du premier », ce qui contredit « fusionne la tête de X », et ne montre pas la note quand le contrôle passe.
- `--branche` sur un lot corrigé dont le relais n'a encore aucun commit ne voit pas son propre conflit avec un tiers ; la comparaison de toutes les paires, elle, le refuse.
- De même, `--branche` sur un relais ne redit pas le conflit du lot sur lequel il est empilé : seul le pré-vol de ce lot-là le refuse. Les faire entrer dans l'ordre.
- Anciens, non pris : un renommage ne compte que le nouveau nom (conflit non vu, et `--libres` dit libre à tort) ; un fichier changé seulement dans un commit de fusion n'est pas vu.
- Un prédécesseur déjà entré puis corrigé : refus simple, sans conseil.
- Aucun test de l'appli n'exerce ce script : la ligne « chemin » ci-dessous nomme un test du self-test du banc, rejoué vert, parce que le format en demande un ; elle ne prouve pas ce lot.
- Les premiers commits du lot portent une ligne « Co-Authored-By » qui nomme un modèle, contre la consigne ; ni amend ni force-push : ils restent.

## Pour le portail
tests: aucun : lot du banc seul, aucun code de l'appli touché (preuve : scripts/bench/test_lots_ouverts.sh)
fichiers: scripts/bench/lots-ouverts.sh, scripts/bench/test_lots_ouverts.sh
chemin: banc, hors appli (self-test rejoué, ne prouve pas ce lot) | test: BenchSelfTest#aPadLiveLineSaysThePadsLightAsDrawn
