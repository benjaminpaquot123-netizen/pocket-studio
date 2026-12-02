# Lot SON-MÉLODIES-M1 : d'autres sons de mélodie (famille dnb et 4 autres styles)

Rôle : banc, propositions de sons. Branche `eq/son-melodies-m1` (départ `eq/base-melodies`).
Résultat : `docs/sons/melodies/M1.json` (avant, A, B par style, mesures, perdants, ce qu'il faut changer pour intégrer).
La page d'écoute est privée ; son adresse n'est pas dans git.

## Ce qui a été fait
- 8 styles : dnb, liquid_dnb, neurofunk, jungle, jump_up, dubstep, synthwave, pop. Les notes ne changent pas.
- riddim : pas de mélodie dans la recette, rien à proposer sans changer les notes.
- 4 candidats par style, tous rendus par `rendre.sh --packs` (150 s, écoute en direct), mesurés par `mesurer.py`.
- Les 2 gardés par style : centre moins sec, timbre loin de « avant », aucune alerte, niveau à moins de 1,5 LUFS.
- Pistes utilisées : 1 (Plaits), 2 (pack de sélection), 3 (instrument échantillonné), 5 (synthé maison + fx). A n'est jamais la piste 5.
- Piste 4 non tentée : un synthé libre hors ligne demande plus de 10 min d'installation et un changement des outils.

## Choix (A / B)
| Style | A | B |
|---|---|---|
| dnb | cuivres (p3) | Essaim (p1) |
| liquid_dnb | keys du pack dnb (p2) | piano (p3) |
| neurofunk | stab du pack dnb (p2) | Log drum (p1) |
| jungle | Nappe d'accords (p1) | cordes (p3) |
| jump_up | Cloche (p1) | Reese DnB + distorsion (p5) |
| dubstep | harpe + écho dub (p3) | Basse neuro wobble (p5) |
| synthwave | bois + écho (p3) | Lead chiptune (p1) |
| pop | piano à queue (p3) | Marimba (p1) |

## À savoir
- Dans le banc, un son « pack:<id>:<genre> » joue le son de ce genre du pack choisi pour le style,
  pas forcément du pack nommé : les deux stabs proposés pour jump_up sonnaient pareil que le stab
  de neurofunk, ils sont écartés.
- Niveau : tous les candidats gardés sont à moins de 1 LUFS de « avant » (synthwave A : +0,9).
