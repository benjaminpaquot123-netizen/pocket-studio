# SON-MELODIES-M3 : alternatives au synthé maison pour les mélodies

Fiche du chef (2026-12-02). Branche `eq/son-melodies-m3`, partie de `eq/base-melodies` 49e45bc85.
Résultat complet : `docs/sons/melodies/M3.json` (avant, A, B, piste, mesures, ce qu'il faut changer, perdants).

## Méthode
- 4 candidats par style (une passe `rendre.sh --packs` par colonne), puis `mesurer.py`.
- On garde les deux plus loin d'« avant » au timbre, de deux pistes différentes, A jamais piste 5,
  LUFS à 1,5 près, aucune alerte de l'écoute en direct (0 partout).
- Page privée : `extrait.py` + `page.py M3`, MP3 joints, notes dans la collection `choix`.

## Choix
| style | A | B |
|---|---|---|
| house | stab échantillon court (piste 2) | piano enregistré (piste 3) |
| afro_house | vibraphone Plaits (1) | flûte enregistrée (3) |
| disco | cuivres enregistrés (3) | machine à cordes Plaits (1) |
| amapiano | cloche Plaits (1) | pluck échantillon (2) |
| techno | stab échantillon sec (2) | cordes pizzicato (3) |
| detroit | cordes enregistrées (3) | stab métallique Plaits (1) |

## Rien à proposer
- acid_house : pas de mélodie dans la recette.
- acid_techno : mélodie coupée par défaut, on n'entend que la ligne acide (candidats identiques à avant).
- amapiano : candidats tous proches d'avant (< 1,3 dB) ; l'oreille tranche.

## Piste 4
Écartée : Surge XT doit être compilé, plus de 10 min d'installation.
