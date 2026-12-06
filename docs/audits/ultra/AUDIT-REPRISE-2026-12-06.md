# Audit de reprise : ce qui reste à corriger, et comment le faire moins cher

Fait le 2026-12-06 au soir, pendant la pause, sur la tête de l'intégration `408568d0e`. Lecture seule : rien n'a été relancé. Sources : `FILE-PRIORITE.md`, `EN-COURS.md`, `docs/PROGRESS.md`, les passages de CI 1041 à 1053.

## 1. Ce qui reste

| Quoi | Combien | Où |
|---|---|---|
| Deux rouges de CI à lever avant toute entrée | 2 | branche `eq/l31-ci` (`512d4604`, porte L30-TUTO-1/2/3 et L31-GUIDE-1, finis, pas entrés) |
| Vague 1 : bloquants et graves | 6 + 47 = 53 défauts, 9 lots (P01 à P09) | `FILE-PRIORITE.md` |
| Vague 2 : gênes | 235 défauts, 39 lots (P10 à P48) | idem |
| Vague 3 : détails | 149 défauts, 25 lots (P49 à P73) | idem |
| Restes connus à replacer en vague 2 | 8 | en tête de `FILE-PRIORITE.md` |
| Hors file | test de vitesse moteur fragile ; 7 à 9 captures périmées ; migration des tests v1 vers la règle Compose v2 ; FIX-SESSION-SYNTH (push à autoriser) | `EN-COURS.md` |

Total de la file : 437 défauts, 73 lots, aucune case cochée.

Les deux rouges de `eq/l31-ci` : (1) `CountWordsTest`, formes plurielles pl/ar de « Efface %d coups ici (croix rouges) » ; (2) « Unit tests (shard 1/6) » coupé à 45 min (24 min avant L30).

## 2. Ce que ça coûte au rythme actuel

- 101 lots mesurés dans `EN-COURS.md` : 1 081 $, soit 10,7 $ par lot en moyenne.
- À ce prix : vague 1 ≈ 100 $, vague 2 ≈ 420 $, vague 3 ≈ 270 $. Toute la file ≈ 780 $, sans compter les lots de réparation de CI.
- Rendement très inégal : L02-MIXAGE 9 corrigés sur 14 pour 11,77 $ ; L01-TUTO 4 corrigés sur 16 pour 25,49 $ (9 « tentés »). Les gros lots de tuto coûtent deux fois plus et corrigent deux fois moins.

## 3. Où part le temps : la CI

Sur les neuf derniers paquets (CI 1043 à 1053), six rouges. Aucun ne vient d'un défaut de l'appli :

| CI | Cause |
|---|---|
| 1041 | 3 tests de traduction (hi, en, ko) |
| 1043 | test de version `V19BenTestTest` |
| 1046 | test de vitesse `moteur_v21_freqshift.cpp:188`, sensible à la charge du runner |
| 1047 | `Coquille2SeatTest` compare un texte entier, changé par un autre lot |
| 1048 | `TutoLot4Test` et `TutoReadabilityBudgetTest` (cliquet dépassé de 1) |
| 1049 | `TutoReadabilityBudgetTest` (exceptions devenues inutiles) |
| 1052 | `CountWordsTest`, pluriels pl/ar |
| 1053 | shard 1/6 coupé à 45 min |

Chaque rouge coûte 35 à 50 minutes de CI, un paquet qui n'entre pas, et un « défaut 7 » ajouté au lot suivant. Six sur huit sont des tests de textes que le lot aurait pu lancer lui-même en deux minutes.

## 4. Où part l'argent : les mêmes fichiers rouverts

Nombre de lots de la file qui touchent le même fichier :

| Fichier | Lots |
|---|---|
| `ShareSheet.kt` | 12 |
| `TutoPanel.kt`, `SessionScreen.kt` | 11 |
| `PadLiveScreen.kt` | 10 |
| `TopBar.kt`, `AppRoot.kt` | 9 |
| `PianoRoll.kt`, `RhythmScreen.kt` | 8 |
| `MixerScreen.kt`, `SynthScreen.kt`, `CutScreen.kt` | 7 |

Chaque lot relit ces gros fichiers depuis zéro (mémoire courte), et la règle « un fichier = un seul lot ouvert » interdit de les mener de front. `AppRoot.kt` est le pire : la plupart des « laissés » des lots L01, L02, L28 y renvoient (« → lot AppRoot »), et ce lot n'existe toujours pas.

## 5. Recommandations, dans l'ordre

1. **L31-CI élargi, seul, en premier.** Les deux rouges, plus : rendre le test de vitesse `freqshift` insensible à la charge (mesure relative répétée ou seuil large), et rééquilibrer les shards (les nouveaux tests Compose de L30 hors du shard 1). But : une CI qui ne rougit plus que pour de vrais défauts.
2. **Pré-vol « textes » obligatoire dans chaque fiche**, avant le « fini » : `I18nCatalogTest`, `CountWordsTest`, `TutoReadabilityBudgetTest`, `TutoLot4Test`, `Coquille2SeatTest`. Deux minutes dans le lot contre quarante en CI. Aurait évité cinq des huit rouges ci-dessus.
3. **Un lot « AppRoot » tôt** (juste après P01) : les 8 restes connus (TUTOB-31, TUTOA-61, grille sur le mauvais pad, TUTOB-57, DIALOG-07, TUTOA-24, TUTOB-22, SEA-72…). Tant qu'il n'existe pas, chaque lot en laisse deux ou trois de plus.
4. **Vague 2 regroupée par fichier pour les six fichiers chauds** (un lot ShareSheet, un lot TutoPanel, un lot SessionScreen, un lot PadLiveScreen, un lot TopBar, un lot PianoRoll) au lieu de les rouvrir 8 à 12 fois. Le découpage par zone reste pour le reste. Gain attendu : une dizaine de lots et beaucoup de relectures.
5. **Lots de tuto : 6 défauts au plus, jamais 16** (c'est déjà la règle de `FILE-PRIORITE.md` ; L01-TUTO à 16 défauts est le contre-exemple à ne pas refaire).
6. **Vague 1 en paires qui ne se touchent pas**, si Benjamin rouvre deux équipes : (P01, P04), (P02, P06), (P03, P05), (P07, P09), puis P08. Cinq passes au lieu de neuf ; P01, les bloquants, part toujours en premier. En l'état de la consigne « une seule équipe », l'ordre P01 à P09 reste bon, sauf P07 et P08 qui partagent `PianoRoll.kt`, `RecordBar.kt`, `SynthScreen.kt` : les fondre en deux lots par fichier plutôt que par zone.
7. **Vague 3 : s'arrêter avant, sauf les textes.** Benjamin, le 6 décembre : « bloquants, ensuite intermédiaire et puis c'est tout ». Les 25 lots de détails (≈ 270 $) ne sont donc pas à faire. Exception rentable : P69 à P73 (traductions, fichiers par langue, sans risque de conflit) peuvent tenir en deux lots.
8. **Captures périmées** : un seul lot, à la toute fin de la vague 2, pas avant (chaque lot d'écran en périme de nouvelles).

## 6. Hygiène, sans urgence

- `main` a 3 907 commits de retard sur l'intégration (dernière fusion : 18 novembre). « Nightly real use » est vert, mais il teste ce vieux `main`. À fusionner au prochain jalon vert, ou lancer le Nightly à la main sur l'intégration.
- Environ 800 branches distantes (`aud/*`, `eq/*`). Ménage à faire un jour, sur accord de Benjamin (suppression = irréversible).
- PR #60 : brouillon de test pour l'APK du tour 9, à ne pas fusionner.
- MOTEUR-V21 : discussion « à garder », inchangé.

## 7. Ce qui n'est pas vert

- `eq/l31-ci` : deux rouges (pluriels pl/ar, shard 1 trop long). Quatre lots finis attendent derrière.
- 437 défauts ouverts, dont 6 bloquants et 47 graves.
- Test de vitesse moteur : vert, mais rougit au hasard selon la charge.
