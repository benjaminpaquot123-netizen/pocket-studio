# Lot SON-MÉLODIES-M2bis : autre son de mélodie pour 4 styles

Retour de Benjamin sur M2 (A et B refusés pour boom_bap, drill, lofi, afrobeats) :
« Il faut prendre un autre son de synthé car ça sonne pareil qu'avant ».
Même mélodie, autre son ; propositions dans `docs/sons/melodies/M2bis.json`.

## Méthode
- Packs installés par `scripts/son/melodies/packs.sh`, rendus par `rendre.sh --packs` (écoute en direct).
- Jusqu'à 4 candidats par style, mesurés par `mesurer.py` (niveau, côtés sur le centre, écart de timbre, alertes).
- En plus, sur la piste de la mélodie isolée (`ps_live --solo`) : centroïde spectral et attaque
  (enveloppe à 1 ms, attaque = temps de 10 % à 90 % du pic après chaque début de note).
  Les deux valeurs, celles d'« avant » à côté, sont écrites dans le JSON.
- Gardés : les 2 plus loin d'« avant » (timbre, centroïde ou attaque), sans alerte, à ±1,5 LUFS
  d'« avant » (tous à ±0,4 au plus), A et B de pistes différentes, aucun son déjà pris (M1, M3, M4,
  sons gardés de M2) ni refusé en M2.

## Pistes
- Piste 3 (instrument échantillonné `lib:`) : épuisée, les instruments installés sont déjà pris.
- Piste 4 (synthé libre) : abandonnée, aucun ne s'installe en moins de 10 min (pas de paquet prêt,
  compilation trop longue).
- D'où une piste notée « 2h » : son pluck, stab, keys ou pad d'un pack machine hors sélections `sel_*`.
  Écart à la fiche, à valider par le chef ; avant d'intégrer, ce pack doit être connu du
  convertisseur des recettes et présent sur le téléphone.

## Choix (A / B)
| Style | A | B |
|---|---|---|
| boom_bap | stab synthwave sec (piste 2) | clavier DX7 rond (2h) |
| drill | cloche FM brillante (piste 1) | stab drill sombre (piste 2) |
| lofi | nappe Juno douce (2h) | lead filtré piqué (piste 1) |
| afrobeats | pluck EDM rond (piste 2) | pluck DX7 boisé (2h) |

## Perdants
| Style | Candidat | Raison |
|---|---|---|
| boom_bap | Lead filtré | écart de timbre 0,58 dB, trop proche ; pris pour lofi |
| boom_bap | pluck de la sélection rnb | écart 0,78 dB, trop proche |
| drill | stab de la sélection trap | écart 0,77 dB, trop proche |
| drill | stab Juno | écart 1,33 dB mais piste 2h, A et B ont déjà mieux en pistes 1 et 2 |
| lofi | nappe Jupiter | sombre, attaque lente (48 ms), moins loin que la nappe Juno |
| lofi | Cloche FM | prise pour drill |
| lofi | (mallet) | refusé par le convertisseur des recettes, remplacé |
| afrobeats | Rhodes FM | écart 1,04 dB, attaque proche d'avant (32 contre 29 ms) |
| afrobeats | pluck de la sélection techno | même piste que A, le pluck DX7 donne une autre source |

## Rien ne convainc
Aucun style vide. Les plus fragiles : boom_bap B et drill B (écart de timbre autour de 1 dB) ;
le centroïde et l'attaque restent nettement différents d'« avant ».
