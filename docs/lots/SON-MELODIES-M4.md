# SON-MELODIES-M4 : mélodies des styles techno durs

Fiche du chef (2026-12-02). Branche `eq/son-melodies-m4`. Résultat : `docs/sons/melodies/M4.json`.

## Méthode
- `packs.sh` puis 5 colonnes rendues par `rendre.sh --packs` (avant + 4 candidats par style), écoute en direct, 0 alerte partout.
- `mesurer.py` : on garde les 2 candidats les plus loin d'avant au timbre, de pistes différentes, A jamais piste 5, LUFS à 1,5 près.
- Page d'écoute : `extrait.py` (même passage de 20 s, -16 LUFS) et `page.py`, publiée en page privée (adresse donnée au chef, jamais dans git).

## Choix
| Style | Avant | A | B |
|---|---|---|---|
| hard_techno | Supersaw | harpe instrument enregistré (piste 3, 2,99 dB) | Nappe d'accords Plaits (piste 1, 3,1 dB) |
| trance | Lead trance | piano Splendid enregistré (piste 3, 8,62 dB) | Piano FM Plaits (piste 1, 3,66 dB) |

Perdants : hard_techno Essaim (piste 1, moins loin que la Nappe), Supersaw + jet + EQ (piste 5, 0,73 dB) ; trance Lead filtré (piste 1, 2,42 dB), Lead trance + wide_alive (piste 5, 1,87 dB).

## Rien à proposer
- acidcore, minimal : mélodie coupée par défaut (`defaults.lead = false`), écart 0 dB pour les 4 candidats.
- gabber : mélodie masquée par le kick saturé, moins de 0,1 dB d'écart pour les 4 candidats.
- industrial_techno : riff de 2 notes par 2 mesures, moins de 0,4 dB d'écart pour les 4 candidats.
Pour ces deux derniers, il faudrait d'abord rendre la mélodie audible (niveau, longueur du riff) avant de changer son timbre.

## Piste 4
Écartée : Surge XT demande une compilation de plus de 10 min, et un instrument multi-notes neuf demanderait de modifier `instruments.json` (interdit ici).
