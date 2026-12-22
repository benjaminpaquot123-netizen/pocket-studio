# Cherche 18, zone « langues » (code figé 3d7ac8d15)

Rapport en cours d'écriture (Petit Poucet) : la dernière ligne « Total » ne vaut qu'une fois présente.

## Miettes prouvées (à faire réfuter)
- `project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideAnalyzer.kt:151-158` : « %3$d pistes » sans singulier ; un projet neuf (une piste) affiche « Nouveau projet · 0:02 · 1 pistes · étape 2/21 ». Rouge : `Cherche18LanguesNombresTest#theGuideHeaderSaysOneTrackInTheSingular`.
- `GuideAnalyzer.kt:148` : `"%d:%02d".format` sans langue ; téléphone réglé en arabe d'Égypte = chiffres arabes dans la durée, chiffres latins à côté. Rouge : `Cherche18LanguesNombresTest#theGuideHeaderKeepsOneSetOfDigitsOnAnArabicPhone`.

## Balayages propres
- Formes du pluriel de `trCount` complètes dans les 14 langues ; aucun `%` invalide (1 151 appels) ; aucune écriture étrangère à la langue.
- Aucune clé en double contradictoire dans les catalogues fusionnés (`mots_simples.json` n'en fait pas partie : il ne sert qu'au Mode simple).
