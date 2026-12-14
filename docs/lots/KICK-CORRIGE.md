# Lot KICK-CORRIGE (note de suivi)

Branche `eq/kick-corrige`. Mesures par `scripts/son/kick_punch.sh` (« leve » = puissance des 40 ms après chaque kick contre la traîne juste avant).

## Projet neuf (« Partir de zéro »)

| Variante | Avant | Après |
|---|---|---|
| morceau de référence, sortie Club | 1,17 dB (−8,22 LUFS) | 4,67 dB (−9,50 LUFS) |
| morceau, sortie normale | 2,09 dB | 11,27 dB (−15,46 LUFS) |
| kick seul | 3,64 dB | 54,47 dB |
| après, sans la place faite au kick | — | 2,50 dB |

- K1 tenu : kick seul 54,47 > 12 ; morceau 4,67 > 3. Kick 1 = kick enregistré libre (le kit v1 ne change pas).
- K3 tenu : la basse et l'acide se poussent sous Kick 1 (bus Musique : graves 100 %, reste 30 %, retour 0,7) : +2,17 dB (4,67 contre 2,50), demandé 0,8.
- K2 **bloqué** : en Club, le kick lève 4,67 dB contre 11,27 en sortie normale. Le Club écrase les crêtes pour gagner de la sonie (écart crête/sonie du mix 16,9 dB) : punch et sonie s'échangent.
  - Clipper plus doux (attaque 0,2, 8 dB) : 3,77 dB à −8,34 LUFS, et casse le test `limiter_looks_ahead`.
  - Retour lent : 4,96 dB mais −11,5 LUFS (sonie perdue).
  - Options pour le chef : (A) garder le Club fort (état actuel) ; (B) un Club « punch » moins fort de ~3 LU ; (C) un vrai limiteur multibande, lot à part.
- À signaler : le projet neuf en Club sort à −9,5 LUFS contre −8,22 avec l'ancien kick (crête du kick enregistré plus haute).
- Captures Roborazzi : aucune touchée. Moteur (`MasterChain`) : inchangé.

## Les 37 styles (aucun ne passe par le projet neuf)

| Rang | Style | Partie | Leve avant (dB) | Leve après (dB) | Écart |
|---|---|---|---|---|---|
| 1 | phonk | Refrain | 0.09 | 0.09 | +0.00 |
| 2 | jungle | Drop | 2.25 | 2.25 | +0.00 |
| 3 | liquid_dnb | Drop | 2.27 | 2.27 | +0.00 |
| 4 | deep_house | Drop | 2.33 | 2.33 | +0.00 |
| 5 | pop | Refrain | 2.67 | 2.67 | +0.00 |
| 6 | afrobeats | Refrain | 2.71 | 2.71 | +0.00 |
| 7 | gabber | Drop | 2.77 | 2.77 | +0.00 |
| 8 | techno | Drop | 3.09 | 3.09 | +0.00 |
| 9 | disco | Drop | 3.11 | 3.11 | +0.00 |
| 10 | retro_techno | Drop | 3.14 | 3.14 | +0.00 |
| 11 | acidcore | Drop | 3.17 | 3.17 | +0.00 |
| 12 | speed_garage | Drop | 3.17 | 3.17 | +0.00 |
| 13 | trance | Drop | 3.32 | 3.32 | +0.00 |
| 14 | dubstep | Drop | 3.35 | 3.35 | +0.00 |
| 15 | amapiano | Drop | 3.57 | 3.57 | +0.00 |
| 16 | tech_house | Drop | 3.61 | 3.61 | +0.00 |
| 17 | reggaeton | Post-refrain | 3.71 | 3.71 | +0.00 |
| 18 | drill | Refrain | 3.85 | 3.85 | +0.00 |
| 19 | dnb | Drop | 3.86 | 3.86 | +0.00 |
| 20 | detroit | Drop | 3.93 | 3.93 | +0.00 |
| 21 | grime | Refrain | 4.09 | 4.09 | +0.00 |
| 22 | trap | Refrain | 4.10 | 4.10 | +0.00 |
| 23 | house | Drop | 4.29 | 4.29 | +0.00 |
| 24 | synthwave | Refrain | 4.44 | 4.44 | +0.00 |
| 25 | jersey_club | Refrain | 4.89 | 4.89 | +0.00 |
| 26 | uk_garage | Refrain | 5.15 | 5.15 | +0.00 |
| 27 | acid_house | Drop | 5.28 | 5.28 | +0.00 |
| 28 | minimal | Drop | 5.28 | 5.28 | +0.00 |
| 29 | lofi | Refrain | 5.30 | 5.30 | +0.00 |
| 30 | afro_house | Drop | 5.62 | 5.62 | +0.00 |
| 31 | boom_bap | Refrain | 6.02 | 6.02 | +0.00 |
| 32 | acid_techno | Drop | 6.21 | 6.21 | +0.00 |
| 33 | hard_techno | Drop | 6.24 | 6.24 | +0.00 |
| 34 | industrial_techno | Drop | 6.25 | 6.25 | +0.00 |
| 35 | neurofunk | Drop | 6.66 | 6.66 | +0.00 |
| 36 | riddim | Drop | 6.93 | 6.93 | +0.00 |
| 37 | jump_up | Drop | 9.38 | 9.38 | +0.00 |

Pire écart : 0,00 dB (seuil −0,3).

Tests : host-tests ALL PASSED ; :project-model:test vert ; ZeroProjectsTest, *tuto*, *ProjectsViewModel* verts ; selftest vert (382 verts, 0 rouge).

## Relecture neuve (sous-agent)

Rien de grave : projets enregistrés et démos intacts, valeurs dans les bornes de `sanitized()`, sauvegarde sans perte. À suivre :
- « vide » = sans batterie : un projet créé depuis la bibliothèque, un remix ou une mission du guide reçoit aussi le kick et la place faite au kick ;
- le prédicat guide « sidechain » est vrai dès qu'une basse joue (l'étape acid_techno reste gardée par « by_hand|changed:sidechain ») : un balayage du tuto conseillé ;
- un projet vide enregistré avant ce lot ne compte plus comme « intact » (il part à la corbeille au lieu d'être jeté).

Écoute : https://claude.ai/artifact/1SZe7K5vwpLR3V6o2B83zi
