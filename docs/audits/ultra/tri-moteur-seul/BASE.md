# Tri « Moteur seul » v27 : base brute

Entrée : zip de rapport envoyé par Benjamin le 2026-12-10 (lien hors dépôt), 4 fichiers, 969 octets décompressés.

| Fichier | Taille | Contenu |
|---|---|---|
| rapport.md | 505 o | « BenStudio Test : essai éclair », Version 0.22.27 (27), Commit bd0b74782, Xiaomi 2611FPNFAG, Android 17 (API 37), 2026-12-10 08:21, « Rapport : partiel : 0 joué sur 5 » |
| mesures.json | 186 o | `steps: []`, `reads: []` |
| carnet.tsv | 0 o | vide |
| journal.json | 278 o | un seul événement : 08:18:05 « Démarrage 0.22.27 (dev) » ; `errors: []`, `health: []` |

Verdict écrit par le rapport : 0 réussie, 0 ratée, 0 plantage, 5 pas faites (Ouverture du studio, Style House, Export M4A, Cinq écrans, Une question).

## Chiffres « Moteur seul »

Aucun. Le zip ne contient ni `moteur-seul/rapport.tsv`, ni ligne de morceau, ni mesure de charge, de coupure, de tampon ou de kick. Aucun passage du robot v27 non plus (carnet vide).

## Pourquoi (lecture du code, commit 8b8f3960d)

- `MoteurSeul.kt:34,144,175-177` : chaque morceau ajoute une ligne à `filesDir/moteur-seul/rapport.tsv`, et nulle part ailleurs.
- `Robot.kt:436-466` (`writeReport`, appelé par « Envoyer le rapport ») : le zip prend rapport.md, mesures.json, carnet.tsv, journal.json, plantage.txt, recette.md, captures, sons ; jamais `moteur-seul/rapport.tsv`. Le passage par défaut est `ECLAIR` (`Robot.kt:120`), d'où le titre « essai éclair » d'un carnet vide.
- `MoteurSeulEcran.kt:64` dit pourtant « Une ligne par morceau est ajoutée au rapport de ce téléphone. »

Colonnes du fichier interne (`MoteurSeul.kt:114`) : date, version, song, commands, xruns, worst_block_pct, mean_load_pct, peak_db, non_finite, latency_ms, mic_gaps, seconds.
