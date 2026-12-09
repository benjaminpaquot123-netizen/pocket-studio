# Classement des défauts : BenStudio Test v26

Les 19 défauts de `BASE.md`, rangés par priorité, puis regroupés en lots possibles (une zone = un lot, un fichier = un seul lot). Rien n'est réparé ici.

Règle de priorité : gravité d'abord (bloquant > grave > moyen > gêne), puis nombre de recettes touchées, puis facilité.

## 1. Priorités

| rang | id | gravité | catégorie | recettes touchées | facilité | qui | pourquoi à ce rang |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | V26-01 | bloquant | robot-banc | 51 (50 non mesurés + 1 non concluant) | moyenne | robot | Deux feuilles restées ouvertes cachent la moitié du passage : tant qu'il reste, 51 recettes sur 107 ne disent rien. |
| 2 | V26-03 | grave | robot-banc | 15 | facile | robot | La garde CPU transforme 15 recettes sans rapport avec le son en « ratées » : 15 promesses non jugées. |
| 3 | V26-10 | grave | son-moteur | 15 (3 styles) | difficile (mesurer avant de toucher) | appli | Seul défaut de son mesuré sur 15 lectures : jusqu'à 98 % du temps d'un bloc et 2 trous pendant CMA-99. Pire qu'en v25. |
| 4 | V26-02 | grave | robot-banc | 61 | facile (une ligne, `B/Carnet.kt`) | robot | Faux vert : le carnet dit « réussi » pour ce qui n'a pas été mesuré. |
| 5 | V26-11 | grave | tuto | 4 | moyenne | à trancher | Le chapitre 2 parle d'une carte de kit qui ne vient pas (troisième passage de suite). |
| 6 | V26-14 | grave | tuto | 1 | facile | appli | Le tuto des courbes parle d'un « Drop » absent et finit sur une phrase qui ne dit pas où agir. |
| 7 | V26-15 | grave | son-moteur | 1 | moyenne | à trancher | Bibliothèque de sons muette au toucher (ou garde du robot trop pressée). |
| 8 | V26-12 | grave | guide | 1 | moyenne | à trancher | Étape Acid du guide jamais atteinte (troisième passage de suite). |
| 9 | V26-17 | moyen | son-moteur | 3 | moyenne | à trancher | Pad Live muet 3 s après ▶ ; deux des trois recettes ne parlent pas du son. |
| 10 | V26-05 | moyen | robot-banc | 2 | moyenne | à trancher | Le robot ne passe pas en Mode simple (« sortie de l'appli »). |
| 11 | V26-06 | moyen | robot-banc | 3 | moyenne | à trancher | Grille des pas hors écran : robot ou barre du Guide (T12-18). |
| 12 | V26-07 | moyen | robot-banc | 3 | facile | à trancher | `part_open_0` introuvable sur « Parties ». |
| 13 | V26-09 | moyen | robot-banc | 1 | facile | à trancher | `tuto_do` introuvable à l'étape Am7. |
| 14 | V26-13 | moyen | interface-écran | 1 (chaque passage) | facile | à trancher | Deux touchers pour fermer la bienvenue (troisième passage de suite). |
| 15 | V26-16 | gêne | interface-écran | 2 | facile | appli | La famille choisie ne change pas la liste (« Fête » partout). |
| 16 | V26-18 | gêne | interface-écran | 1 | moyenne | à trancher | Choix du son d'un pad vide sans écoute. |
| 17 | V26-19 | gêne | interface-écran | 1 | facile | à trancher | Pas de « ×N » sur les parties à bouts. |
| 18 | V26-08 | gêne | robot-banc | 1 | facile | à trancher | Pad sans nom lisible. |
| 19 | V26-04 | gêne | robot-banc | 1 | facile | robot | Grande police jamais réglée. |

## 2. Lots possibles

Les lots v26 seuls sont trop petits (règle : 6 à 15 défauts par zone) ; chaque lot ci-dessous se remplit avec les défauts encore ouverts du tri v25 et du tour 12 sur la même zone (voir `docs/audits/ultra/tri-v25/CLASSEMENT.md`). Si le lot v25 de la zone est déjà ouvert, les défauts v26 attendent sa fin (un fichier = un lot).

| lot | zone et fichiers | défauts v26 | à joindre (tri v25) | total | remarque |
| --- | --- | --- | --- | --- | --- |
| R2 robot du banc | `B/Remise.kt`, `B/InAppDriver.kt`, `B/RecetteReprise.kt`, `B/Carnet.kt`, `B/Garde.kt`, `B/Feux.kt` | V26-01, 02, 03, 04, 05, 06, 07, 08, 09 | — | 9 | Plein. En premier. Les « à trancher » (05 à 09) se tranchent ici par un test rouge ; s'ils sont dans l'appli, ils passent au lot de leur zone. |
| son | `C/Engine.cpp`, `C/Mixer.cpp`, `C/Effects.cpp`, `C/Sequencer.h`, `A/padlive/PadLiveController.kt` (lecture), `A/library/LibraryScreen.kt` (écoute) | V26-10, 15, 17 | T12-05, T12-71 | 5 | Petit : lot de fin de liste, ou après le lot R2 (qui dira si 15 et 17 sont le robot). V26-10 se mesure d'abord (`scripts/live-bench.sh`, techno, acid_techno, pop ; rouge si pire bloc > 70 %). `A/padlive/` est aussi dans le lot « remix et Pad Live » du tri v25 : ne pas ouvrir les deux en même temps. |
| tuto 1 | `A/tuto/TutoPanel.kt`, `A/tuto/TutoController.kt`, `A/tuto/TutoReadability.kt`, `A/tuto/TutoResume.kt`, `A/rhythm/RhythmScreen.kt` | V26-11 (= V25-05, déjà dans tuto 1), V26-14 | T12-06 à 16 | 13 | Un seul lot tuto à la fois, après le balayage du robot. |
| guide | `A/guide/GuidePanel.kt`, `GuideNav.kt`, `GuideGlow.kt`, `GuideViewModel.kt`, `GuideChecks.kt`, `A/ui/DoneBar.kt` | V26-12 (= V25-06, déjà dedans) | T12-04, 18 à 21, 74 | 7 | Inchangé par rapport au tri v25. |
| synthé, sons, mix, voix | `A/library/SoundShelfBrowser.kt` et les fichiers du lot v25 (`A/synth/`, `A/mixer/`, `A/record/`, `A/audiotracks/`) | V26-16, V26-18 | lot v25 (14 défauts) | 16 | Un de trop : V26-18 peut aller au lot coquille (sa feuille vit dans `A/ui/AppRoot.kt`). |
| coquille et écrans | `A/ui/AppRoot.kt`, `A/onboarding/Welcome.kt`, `A/session/SessionScreen.kt` et les fichiers du lot v25 | V26-13 (= V25-08), V26-19 | lot v25 (13 défauts) | 14 | Plein. |

Total v26 : 19 = 9 (R2) + 3 (son) + 2 (tuto 1) + 1 (guide) + 2 (synthé-sons) + 2 (coquille).

## 3. Ordre conseillé

1. Lot R2 (robot) : sans lui, le prochain passage ne juge toujours que 45 recettes sur 107, et 15 de ses « ratés » ne sont que la garde CPU.
2. Rejouer BenStudio Test après R2 : 51 recettes jamais mesurées peuvent montrer de nouveaux défauts (liste dans `NON-MESURES.md`).
3. Lots appli dans l'ordre du tri v25 (remix et Pad Live, guide, export, coquille, synthé-sons, tuto 1 puis tuto 2), avec les ajouts v26 ci-dessus ; le lot son se mesure d'abord.
