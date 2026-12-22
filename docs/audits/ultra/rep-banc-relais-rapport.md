# REP-BANC-RELAIS : rapport

Branche `eq/rep-banc-relais`, code `7edaa5643`. Le lot ne touche que le contrôle « un fichier = un seul lot ouvert » et son test ; rien dans l'appli. États : « tenté ».

| Phrase de la fiche | État | Rouge → vert |
|---|---|---|
| 1. Deux lots empilés sur un même fichier passent | tenté | e59722f3e → 1d15dc1ed |
| 2. Deux lots côte à côte sont toujours refusés, même partis d'un même troisième lot | tenté | e59722f3e → 1d15dc1ed ; da5a102b7 → 7edaa5643 |
| 3. `--libres --depuis <branche ou commit>` : libre si seuls les lots de départ tiennent le fichier | tenté | e59722f3e → 1d15dc1ed |
| 4. Une correction du prédécesseur donne « fusionne la tête de X » | tenté | e59722f3e → 1d15dc1ed ; 8d3bfcdd5 → fd9c7bec7 ; 9c5a0a93a → b89fc41c1 |

Aussi corrigés : `--branche` inconnue est une erreur (c'était un faux vert), noms de fichiers accentués, `--depuis` vide.

## Contrôles, sur 7edaa5643 (le 2026-12-22)
- `scripts/bench/test_lots_ouverts.sh` : 0 rouge. `scripts/bench/selftest.sh` : 391 verts, 0 rouge, 168 sautés. `scripts/ci/controles-rapides.sh` : vert (la fiche écrit `scripts/bench/controles-rapides.sh`, qui n'existe pas).
- 494 histoires git au hasard contre un oracle à part : aucun conflit raté quand on compare toutes les paires.
- Vitesse sur le vrai dépôt (14 lots ouverts, mesurée juste avant la dernière correction) : environ 1,0 s, contre 1,6 s pour l'ancien script ; mêmes verdicts sur les 21 branches du tour.

## Ce qui n'est pas vert ou pas pris
- `scripts/bench/pre-vol.sh` (hors liste) ajoute toujours « le second lot attend l'entrée du premier », ce qui contredit « fusionne la tête de X », et ne montre pas la note quand le contrôle passe.
- `--branche` sur un lot corrigé dont le relais n'a encore aucun commit ne voit pas son propre conflit avec un tiers ; la comparaison de toutes les paires, elle, le refuse.
- Un prédécesseur déjà entré puis corrigé : refus simple, sans conseil.
- Aucun test de l'appli n'exerce ce script : la ligne « chemin » ci-dessous nomme un test du self-test du banc, rejoué vert, parce que le format en demande un ; elle ne prouve pas ce lot.
- Les premiers commits du lot portent une ligne « Co-Authored-By » qui nomme un modèle, contre la consigne ; ni amend ni force-push : ils restent.

## Pour le portail
tests: aucun : lot du banc seul, aucun code de l'appli touché (preuve : scripts/bench/test_lots_ouverts.sh)
fichiers: scripts/bench/lots-ouverts.sh, scripts/bench/test_lots_ouverts.sh
chemin: banc, hors appli (self-test rejoué, ne prouve pas ce lot) | test: BenchSelfTest#aPadLiveLineSaysThePadsLightAsDrawn
