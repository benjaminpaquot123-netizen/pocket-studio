# BenStudio Test : scénarios

Son : allumé

- Version : 0.22.1 (1)
- Commit : f4ddb4bc0
- Appareil : Xiaomi 2611FPNFAG
- Android : 17 (API 37)
- Date : 2026-11-30 13:26

**Verdict : 6 passés, 0 échoué** (passage de 0 min 39 s)

- Niveau curieux : 1 sur 1
- Niveau débutant motivé : 1 sur 1
- Niveau moyen : 1 sur 1
- Niveau confirmé : 2 sur 2
- Niveau pro : 1 sur 1

| Scénario | Niveau | Résultat | Durée | Ce qu'il a lu |
|---|---|---|---|---|
| Curieux : regarder le tempo sans rien changer | curieux | ✅ passé | 2 s | feuille du tempo ouverte puis fermée, tempo intact (116.00 bpm) |
| Débutant motivé : tempo + 3 fois puis − 3 fois | débutant motivé | ✅ passé | 3 s | tempo 116.00 → 119.00 → 116.00 bpm, enregistré |
| Moyen : une piste en muet et une en solo | moyen | ✅ passé | 12 s | piste 1 en muet et piste 2 en solo ensemble, enregistrés, puis enlevés |
| Confirmé : dupliquer deux fois une partie | confirmé | ✅ passé | 6 s | 26 parties, deux fois dupliquée (28, enregistré), puis 26 après deux « Annuler » |
| Confirmé : tempo ×2 puis ÷2 | confirmé | ✅ passé | 2 s | tempo 116.00 → 232.00 → 116.00 bpm, enregistré |
| Pro : la boucle en WAV et en FLAC | pro | ✅ passé | 12 s | WAV 20.27 s et FLAC 20.27 s, même longueur (écart 0.00 s) |

## Mesures
- Curieux : regarder le tempo sans rien changer : tempo avant 116.00, tempo apres 116.00, disque 116.00
- Débutant motivé : tempo + 3 fois puis − 3 fois : tempo avant 116.00, tempo haut 119.00, tempo apres 116.00, montees 3
- Moyen : une piste en muet et une en solo : muet 1 true, solo 2 true, disque true, enleves true
- Confirmé : dupliquer deux fois une partie : parties avant 26, parties apres 28, disque 28, apres annuler 26
- Confirmé : tempo ×2 puis ÷2 : tempo avant 116.00, tempo double 232.00, tempo apres 116.00
- Pro : la boucle en WAV et en FLAC : wav s 20.27, flac s 20.27, ecart s 0.00, wav crete -1.11, flac crete -1.11
