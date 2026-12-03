# SON-STYLES-3 : note de suivi

Lot : jungle (arrangement, kick), afrobeats (kick), mélodies boom_bap / drill / lofi, textes phonk / grime / EN.

## Mesures

| Défaut | Avant | Après |
|---|---|---|
| 1. Jungle : pistes jouées en même temps au Drop le plus chargé (morceau en une touche) | 13 | 10 (la ride part éteinte, le lead aussi ; la basse attend le Drop ; plus de couche Sub sous la basse ronde, déjà grave) |

## Punch du kick en direct (avec packs)

Outil : kick seul isolé (chaque pad sur sa tranche, tous muets sauf le kick, batterie en solo), coups lus sur une enveloppe lissée 10 ms ; montée = puissance du mix 40 ms après chaque coup contre 100 ms avant. Méthode différente de SON-NIVEAUX : on compare avant / après avec le même outil.

| Mesure | Avant | Après |
|---|---|---|
| Jungle, morceau entier | 4.21 dB | 5.31 dB |
| Jungle, batterie + basse | 4.08 dB | 5.20 dB (basses −3 dB, `BASS_TRIM_DB`) |
| Afrobeats, morceau entier | 2.36 dB | |

Défaut 2 : basses de la jungle 3 dB en arrière (`WizardMix.BASS_TRIM_DB`). Banc sans alerte. Basse seule après : −2.68 dB ; batterie seule : 7.86 dB. Mon outil ne donne pas les mêmes chiffres que SON-NIVEAUX (3.22 / 2.98 avant) : avant et après sont mesurés avec le même outil. `KickInTheMixTest` (hors liste, mais il fige les clés de `BASS_TRIM_DB`) suit le changement.
