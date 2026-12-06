# Lot FIX-DNB-DROP : le Drop de la drum & bass repasse au-dessus de sa Montée au téléphone

CI 1035 rouge (job « Sound benches (song, trap,dnb) ») : « hard limit broken: Au téléphone, chaque Drop
de bass music au-dessus de la fin de sa Montée : ≥ +1,5 dB après passe-haut 300 Hz (pondéré K): dnb ».
Seul le bloc `dnb` de `scripts/packs/recipes/bass.json` est touché (`StyleRecipes.kt` régénéré par le chef).

## Cause

- Le premier Drop de la dnb est « maigre » à dessein (`SongShape.LEAN_DROP_STYLES`) : 8 mesures avec
  seulement la basse et la batterie, sans nappe ni lead.
- Depuis SON-DNB-MELODIE, la Montée porte une nappe chaude et un pluck plus présents dans les médiums ;
  au téléphone (passe-haut 300 Hz), la fin de Montée remonte et le Drop 1 ne la dépasse plus que de 1,23 dB.
- Ce qui manque au Drop 1 au téléphone : des médiums. La basse (Reese sans effet de caractère) n'en
  donne presque pas au-dessus de 300 Hz.

## Correction

- Effet de caractère « growl » sur la basse (une ligne : `"preset": "growl"` sur l'entrée fx `bass`).
  La basse gagne des harmoniques médiums, audibles au téléphone ; elle reste sur les mêmes notes.
- Mélodie, accords, kick, structure : inchangés (fa majeur conservé).

## Mesures (banc de la CI : `scripts/song-bench.sh --styles trap,dnb --ffmpeg --m4a --before docs/son/banc/apres-son8.json`)

Drop moins fin de Montée, dB (seuil : ≥ +1,5 au téléphone) :

| Version | Téléphone D1 / D2 / D3 | Pleine bande D1 / D2 / D3 |
|---|---|---|
| Avant (c1c745e3) | 1,23 / 2,42 / 2,40 | 4,84 / 4,80 / 4,84 |
| **Après (growl)** | **2,11 / 3,17 / 3,25** | 3,92 / 4,42 / 4,45 |

Variantes essayées (téléphone, D1 / D2 / D3) :

| Variante | D1 | D2 | D3 |
|---|---|---|---|
| balayage de la Montée 0,6 | 1,13 | 2,32 | 2,31 |
| boucle −18 / −24 dB | 1,23 | 2,42 | 2,40 (sans effet : la boucle n'est pas au rendu) |
| saturation sur la basse | 0,87 | 2,43 | 2,38 |
| fat_bass | 1,48 | 2,70 | 2,67 |
| fat_bass + réverbe caisse claire retirée | 1,48 | 2,72 | 2,68 |
| fat_bass + réverbe accords 0,15 | 1,49 | 2,71 | 2,66 |
| fat_bass + pompe des accords plus forte | 1,48 | 2,70 | 2,67 |
| reese_dnb | 1,00 | 2,60 | 2,51 |
| **growl (retenue)** | **2,11** | **3,17** | **3,25** |

- Banc complet de la CI en local après correction : code de sortie 0, aucune limite dure cassée ;
  trap inchangé (pas de Montée/Drop).
- Écoute en direct (`scripts/live-bench.sh --styles dnb --seconds 90`) : ok, 0 alerte ; lead seul −12,2 LUFS.

## Le kick (coup du kick sur le mix, `ps_measure --punch`, passe kick du même banc)

| Partie | Avant | Après |
|---|---|---|
| Intro | 17,44 | 17,03 |
| Drop | 4,10 | 4,45 |
| Fin | 22,70 | 22,25 |
| Drop, batterie seule | 9,63 | 9,63 |

- Le kick lui-même ne change pas (batterie seule identique) ; dans le Drop il ressort un peu plus.
- Le −0,4 dB de l'Intro et de la Fin vient de la basse plus riche ; il reste très au-dessus du seuil
  de 8,5 dB demandé. La mesure « punch mix » du lot d'avant (90 s en direct) n'a pas pu être rejouée :
  son outil n'est pas dans le dépôt, et `ps_live --solo 16` ne rend pas le kick seul (silence).

## Écoute

- MP3 avant/après (40 s avant, 1 s de pause, 40 s après ; joué par `ps_live`, de la fin de la Montée
  au premier Drop) en page Artifact privée, jamais dans git.

## Relecture neuve (sous-agent)

- OK : seule la ligne `"preset": "growl"` du bloc dnb change ; JSON valide ; « growl » est un preset de
  basse connu ; le générateur tourne (37 styles) et ne diffère que par cette ligne ; rien de sensible.
- À faire par le chef : régénérer `StyleRecipes.kt` à la fusion (sinon `StyleRecipesUpToDateTest` rouge).
