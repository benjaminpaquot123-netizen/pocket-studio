# Lot MOTEUR-CHARGE-2 : charge du moteur par bloc (2026-12-11)

Branche `eq/lot-moteur-charge-2`, base `f25d49cf`. Commits : `dc03663d` (rouge : outils de mesure),
`d72a3697` (vert : moteur).

## Mesure

`scripts/bench/charge-comptee.sh --cmds DIR [--threshold P] style...` compile `ps_live_counted`
(horloge = nombre de blocs de base exécutés, `-fsanitize-coverage=trace-pc`, appels libm pondérés),
joue chaque style 60 s en blocs de 192 trames et donne le pire bloc. Échelle téléphone = compté × 4,16
(acid v30 : 71-77 % au téléphone). Code de sortie 1 si un style dépasse le seuil.

## Pire bloc, échelle du téléphone (60 s, 192 trames)

| Style | Avant | Après | Gain |
|---|---|---|---|
| Jump up | 128 % | 75 % | 1,71× |
| Liquid DnB | 108 % | 76 % | 1,42× |
| DnB | 98 % | 68 % | 1,43× |
| House | 96 % | 48 % | 2,0× |
| Dubstep | 95 % | 60 % | 1,57× |
| Neurofunk | 94 % | 59 % | 1,59× |
| Techno | 85 % | 46 % | 1,87× |
| Trance | 83 % | 42 % | 1,97× |
| Jungle | 79 % | 39 % | 2,0× |
| Pop | 78 % | 50 % | 1,56× |

Avant, le pire bloc était partout le bloc de départ (1,0 s : toutes les cibles recalculées, toutes les
voix rendues). Après, c'est un bloc de musique dense.

- Défaut 1 (Jump up, DnB, Dubstep, House, Trance) : plus aucun bloc au-dessus du budget (seuil 100 %).
  Le but de 70 % est tenu sauf par **Jump up (75 %)** et Liquid DnB (76 %, hors liste). Le gain sur
  Jump up est de 1,71×, pas les 2× attendus.
- Défaut 2 (Techno, Pop) : 46 % et 50 %, sous 70 %.

### Pourquoi Jump up reste à 75 %
Ce qui reste est du calcul par échantillon : l'ADAA de `DriveShaper` (~75 k ticks par bloc),
les oscillateurs DaisySP (~55 k, dans `engine/third_party`, hors du lot : leur phase est privée,
on ne peut pas sauter osc2/sub sans les modifier), `SoftClipper`, `Saturator`, le compresseur
multibande. Le compteur gonfle le code scalaire à branches compilé par GCC (le téléphone compile
avec clang et vectorise) ; remplacer `std::fill` par `memset` aurait seulement trompé le compteur,
ce n'est pas fait. Piste suivante : une version vectorisée de l'ADAA de `DriveShaper`, ou toucher
DaisySP (lot à part).

## Ce qui a changé (son inchangé)

- `Mixer` : cibles recalculées une fois par bloc quand elles ont changé ; inserts silencieux sautés ;
  crête du bloc prise dans la boucle de copie quand la tranche n'a pas été remodelée ; nettoyage NaN
  sans branche.
- `Synth` : boucles de rendu sur les seules voix vivantes ; réglages des voix appliqués paresseusement
  après `setParam`.
- `TruePeak` : les trois FIR de phase en une passe.

Non-régression (rendu 60 s, ancien contre nouveau) : house et trance identiques au bit près ; jump up
-153,5 dB, dnb -154,0 dB, dubstep -153,5 dB, techno -178,2 dB, pop -152,5 dB (critère : -60 dB).
Relecture neuve : ni allocation, ni verrou, ni log, ni JNI dans le callback ; drapeaux paresseux
appliqués avant chaque morceau de bloc.

## Défaut 3 : la « salade de percu » (DnB, Jump up, Liquid, Neurofunk, Jungle)

1. **Les décrochages** : avant, les cinq styles dépassaient ou frôlaient le budget au téléphone
   (Jump up 128 %, Liquid 108 %, DnB 98 %, Neurofunk 94 %, Jungle 79 %) : des blocs perdus hachent
   les attaques. Après : 39 à 76 %, plus aucun bloc perdu. Cette part est réglée par le lot.
2. **Le contenu** : le rendu hors ligne est identique avant et après (`scripts/bench/salade.py`,
   mêmes chiffres à la décimale près), donc le reste de la salade est dans le morceau. Sur le DnB,
   la piste à attaques aiguës (canal 8, centre spectral 4,3 kHz) a 70 % de ses attaques hors de la
   grille des doubles croches, et la boucle de break `sel_dnb` y joue à plein niveau
   (`project-model/src/main/kotlin/com/pocketstudio/model/StyleRecipes.kt:936`) par-dessus le kit
   programmé, alors que Liquid DnB (l. 975) et Jungle (l. 1040) la baissent de 20 dB. Correction
   dans la recette, hors des fichiers du lot : **bloqué**.

`salade.py` sur le mix entier ne départage pas encore les styles (la House droite lit aussi ~38 %
hors grille : basses et nappes comptent comme attaques) ; il est utile sur une piste seule
(`ps_live --solo`). À affiner avant d'en faire un critère.

## Tests de fin
- `./scripts/host-tests.sh` : vert.
- `charge-comptee.sh` : voir le tableau.
- `scripts/live-bench.sh` sur les sept styles (jump up, dnb, dubstep, house, trance, techno, pop) : 7/7 sans alerte.
- `scripts/bench/selftest.sh` : vert (384 verts, 0 rouge, 0 en quarantaine).
- Relecture neuve (sous-agent) : rien de grave (pas d'allocation, de verrou, de log ni de JNI dans le callback).
- Avant/après audio : page Artifact privée https://claude.ai/artifact/CTLKh9CTGEqGGw5oDD7Zgk (MP3 hors git).
