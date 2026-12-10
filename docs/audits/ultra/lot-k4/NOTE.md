# Lot K4 : les tests chronométrés d'engine_tests jugés au travail compté

Date : 2026-12-09. Branche : eq/lot-k4 (tête du paquet 2 : r2bis + sondes + K4).

## Ce qui change
- Nouvelle cible `engine_tests_counted` (engine/host-tests/CMakeLists.txt) : les objets `ps_core_counted`
  (moteur compilé avec `-fsanitize-coverage=trace-pc`) d'abord, puis la bibliothèque
  `engine_tests_counted_main` (counted_clock.cpp, qui inclut engine_tests.cpp), puis ps_core ;
  même `--wrap` de `steady_clock::now`. Lancée par `scripts/host-tests.sh` juste après engine_tests.
- Ordre de lien : les copies inline gardées sont celles du premier objet lié. Dans cost_count, le
  fichier de test passe avant les objets comptés ; y inclure engine_tests faisait tomber le budget
  808 de K3 de 1,802 à 0,789. cost_count n'a donc pas changé (cible, lien, budgets).
- `threadSeconds()` en mode compté = blocs / 2^30 ; `CHECK_COST(valeur, mesure)` : barre = 1,4 × la
  mesure comptée (GCC 13) ; `CHECK_COUNTED(cond)` pour les rapports entre coûts. En build normal, ces
  verdicts ne font qu'imprimer (indicatif).
- counted_clock.cpp lance chacun des 17 tests deux fois et compare les coûts comptés au bit près.

## Sites (17 tests)
engine_tests.cpp : round_trip (best 3.293126), full_kit (0.052812), acid (0.002817), synth_voices
(0.003811), synth_unison (0.005915), eight_inserts (project 0.102871, everything 0.254900, idle
0.024847, idle > 0 et loaded > 1,5 × idle comptés), plaits (0.000321, le modèle le plus lourd).
Fichiers .inc inclus dans engine_tests (hors fiche réécrite, choix recommandé : ils font partie
d'engine_tests) : audit4:179 (0.127420), hardtechno:68-69 (comptés), layers:464-470 (rapports
3.242824 / 1.671873 / 1.627223 / 1.525930), moteur17:253-254 (0.124765, 0.130021), multizone:376
(0.013785), restes:508 (0.028421), review3539:63 (1.912e-06) et :237 (0.122235), studio:746
(0.056263), tempo:299 (0.066220). livefade:164 ne lit aucune horloge : rien à changer.

## K4-3 (déterminisme)
Cause : avec 1e-9 par bloc, l'arrondi des derniers bits dépendait du compte de départ (g_ticks ne
repart pas de zéro entre deux tests). Avec 2^30, toute lecture et toute différence est exacte :
deux passages donnent les mêmes valeurs au bit près (0 écart sur les 17 tests).

## Preuves
- Mutation (locale, annulée, jamais commitée) : 400 000 tours de boucle dans `Engine::process`
  après le top de charge → 8 tests rouges (full_kit, eight_inserts, a4, kit_v3, m17, r3539 eight
  multizone, restes, tempo4e). Ceux qui n'appellent pas Engine::process (acid, synth, plaits…)
  mesurent leur propre classe.
- K4-2 : mutation 808 (chaque échantillon calculé deux fois dans DrumKit) → cost_count 808 à
  2,815 M blocs/s, barre 2,523 : rouge. Sans mutation : 1,802.
- Sous charge : 20/20 verts (voir plus bas).
- Durée : environ 4 min pour engine_tests_counted (17 tests × 2) sur 4 cœurs.

## Après la relecture
- Corrigé : un nom de la liste qui ne correspond à aucun test échoue (plus de passe muette) ; les
  échecs sont remis à zéro à chaque test ; un nom inconnu ou une option dit « rien de jugé ici » ;
  commentaires remis d'aplomb.
- Gardé tel quel : `idle > 0` et `worst > 0` restent jugés en compté seulement (la garde refuse toute
  durée lue et jugée au mur, même un signe) ; en build normal et sous ASan, ils s'impriment.
- Sous charge (4 `yes` + 4 passages côte à côte, 4 cœurs) : 20/20 verts. `./scripts/host-tests.sh`
  entier : vert (35 « ALL PASSED », la cible comptée verte). Garde verte.
