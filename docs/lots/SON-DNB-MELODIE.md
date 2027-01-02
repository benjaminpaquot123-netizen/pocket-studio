# Lot SON-DNB-MELODIE : la mélodie de la drum & bass, refaite

Retour de Benjamin (2026-12-05) : « La mélodie de drum and bass, elle fait peur, elle est bizarre,
il faut la refaire. » Seul le bloc `dnb` de `scripts/packs/recipes/bass.json` est touché
(et `StyleRecipes.kt`, regénéré).

## Cause

- Les accords étaient joués par la nappe du pack, qui contient déjà des accords enregistrés : joués
  en accords de septième, ils empilaient un accord sur un autre, hors de la tonalité (31 % de
  l'énergie de la mélodie hors gamme).
- Les septièmes sombres contenaient des secondes mineures et des tritons ; le lead frottait un demi-ton
  ou un triton contre les accords 21 % de son temps ; l'ambiance par défaut était « sombre ».

## Correction (M1)

- Ambiance par défaut : joyeuse ; progression I–V–vi–IV en fa majeur (la classique, positive).
- Accords : triades jouées par « Nappe chaude » (une note par touche) ; la nappe du pack est retirée.
- Lead : « Pluck » (doux), un riff sur les notes des accords, au lieu du « Supersaw ».
- Test `DnbMelodyMusicalTest` (rouge `0ed7b777`, vert `ac1be974`) : instrument d'accords à une note,
  lead dans la gamme, aucun demi-ton ni triton dans les accords, frottement du lead ≤ 5 %, ambiance
  par défaut non sombre.

## Mesures (banc d'écoute en direct, 90 s ; punch = coup du kick, dB)

| Version | punch mix | punch grave | punch téléphone | hors gamme |
|---|---|---|---|---|
| Avant | 7,41 | 28,03 | 0,84 | 31,0 % |
| v1 | 11,87 | 24,92 | 6,35 | 3,8 % |
| v2 | 8,32 | 31,67 | 1,25 | 3,1 % |
| v3 | 8,59 | 31,01 | 1,32 | 3,1 % |
| **v4 (retenue)** | **9,10** | **31,19** | **1,65** | **1,7 %** |
| v5 | 9,29 | 31,71 | 2,23 | 2,6 % |
| Après (branche, v4) | 9,01 | 33,19 | 0,91 | 1,7 % |

- M2 : les trois punchs de v4 sont au-dessus d'avant ; v1 perdait 3 dB de grave (écartée).
  Aucune couche ajoutée au kick. v4 a le moins d'énergie hors gamme.
- Banc sur la branche : 0 alerte ; mélodie seule −11,4 LUFS avant, −12,1 après (un peu plus en retrait,
  plus douce) ; le punch au téléphone reste au-dessus d'avant (0,91 contre 0,84), de peu.

## Suites pour le chef (hors de ce lot)

- Le conseil du lead (`lead_tip`) décrit encore un « synthé large » : un texte neuf demande ses
  traductions et la regénération de `guides/dnb.json` (fichiers interdits ici).
- D'autres styles jouent aussi une nappe du pack en accords (liquid_dnb, hiphop drill, house,
  techno_hard) : même risque d'accord sur accord, à mesurer.
