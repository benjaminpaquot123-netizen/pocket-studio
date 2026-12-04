# Lot CHARGE-MOTEUR (correcteur moteur, 2026-12-04)

Branche `eq/charge-moteur`, base d9027435. État : **tenté** (rien n'est « corrigé » avant le téléphone de Benjamin).

## Mesure (C1 à C6)
Chaque bloc du callback chronométré (`ps_live --burst 192 --cpu-out`, 60 s, minimum de 2 passages), en % du temps
d'un bloc de 192 images sur la machine de test (le téléphone est 3,5 à 10 fois plus lent selon les styles : ces
chiffres sont un indicateur, pas le verdict).

| style | moyenne avant | moyenne après | pire bloc avant | pire bloc après |
|---|---|---|---|---|
| jump up | 10,1 | 6,5 | 19,6 | 21,5 |
| dubstep | 6,5 | 4,8 | 17,7 | 12,4 |
| techno | 5,3 | 4,8 | 11,0 | 13,3 |
| drum & bass | 6,5 | 4,9 | 24,4 | 11,8 |
| gabber | 5,7 | 4,6 | 32,4 | 12,3 |
| afro house | 6,1 | 5,4 | 19,1 | 12,3 |
| deep house | 5,8 | 5,1 | 18,4 | 10,7 |

## Cause trouvée
Profil (callgrind, build RelWithDebInfo) : une grosse part du temps partait dans des effets d'insert (saturation,
distorsion, clipper, compresseur…) et dans le post-traitement des synthés qui **tournaient sur du silence** :
pistes muettes pendant une partie, synthés sans note. Ils calculaient quand même leurs logarithmes (ADAA) à chaque
échantillon.

## Correction
- `Mixer` : un insert dont l'entrée est nulle et la sortie sous 1e-6 depuis 2 s est sauté (seulement les types qui
  retombent au repos sur du silence) ; tout changement de réglage, de porte ou d'insert le réveille.
- `Synth` : le post-traitement (drive, couche medium) est sauté dans le même cas, tant que la couche est stable.
- Aucun ajout d'allocation, de verrou, de log ni d'appel JNI dans le callback.
- Son : `live-bench --no-record` sur les 7 styles, 7/7 sans alerte, écart avec avant ≤ 0,001 dB : rien d'audible,
  donc pas de MP3.

## Ce qui reste (pourquoi « tenté »)
- Les moyennes baissent de 10 à 36 %, mais les pics des passages denses restent (jump up à 56,4 s : tout joue, rien
  à sauter). Le reste du coût lourd : les doubles logarithmes ADAA de `DriveShaper.h` et de la distorsion, pas
  touchés (risque de changer le son ; lot à part si le téléphone reste au-dessus de 80 %).
- Le bloc du départ du transport (1,01 s) reste le pire bloc de techno et deep house.

## C7 Deep house : décrochage
Le décrochage vers 38,1 s : `cpuWorst` 0,76 mais `gapWorst` 2,43. C'est un retard d'ordonnancement du système (le
callback arrive en retard), pas le calcul. `BufferTuner` agrandit alors le tampon à 3 blocs, comme prévu.

## C8 Les 2 plantages : pas reproductible
Cherché : les deux plantages (fuite_memoire 12:23:51, images_temoin 12:25:05) ont un texte de plantage vide, aucune
erreur Java, aucun rapport de sortie ; ils suivent la sortie de l'appli à 12:23:09 (« nothing tagged
tab_Structure »). `Passage.recover` (Carnet.kt) note PLANTAGE pour toute étape commencée et jamais finie : le plus
probable est un processus tué par le système en arrière-plan, pas un plantage du moteur.

## C9 Test qui garde le budget
`engine/host-tests/charge_tests.inc` :
- `charge_silent_strips_stay_in_budget` : un morceau avec 4 inserts lourds par piste et des synthés au repos ; les
  fenêtres où ils se taisent doivent coûter moins que celles où ils jouent. Rouge avant (×3,00 en moyenne, ×2,11 au
  pire bloc), vert après (×0,97 / ×0,99).
- `charge_quiet_strip_wakes_on_its_first_hit` : un insert endormi se réveille sur le premier coup (pic > 0,05).

## Relecture neuve (sous-agent, callback)
Rien de grave : aucune allocation, aucun verrou, aucun log ni JNI ajouté ; réveils couverts (réglage, porte,
échange d'insert) ; aucun des 9 types n'a de LFO ni d'état qui évolue sur du silence au-delà de 2 s.
Notes mineures, laissées : `postQuiet_` pas remis à zéro au chargement d'un preset (sans effet audible) ; 2 s
comptées en images à 48 kHz ; le test de réveil reste faible (il passerait aussi sans le saut) ; le saut du synthé
n'a pas de test à lui ; le test de budget est un rapport de temps (minimum de 3 passages contre le bruit de la CI).
