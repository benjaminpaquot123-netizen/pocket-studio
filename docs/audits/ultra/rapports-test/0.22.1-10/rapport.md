# BenStudio Test : tout tester

- Version : 0.22.1 (1)
- Commit : f4ddb4bc0
- Appareil : Xiaomi 2611FPNFAG
- Android : 17 (API 37)
- Date : 2026-11-30 13:26

**Verdict : 6 passés, 0 échoué**

**Feux : 6 verts, 0 orange, 0 rouge**

| Étape | Feu | Résultat | Durée | Ce qu'il a vu |
|---|---|---|---|---|
| Curieux : regarder le tempo sans rien changer | 🟢 vert | ✅ réussie | 2 s | feuille du tempo ouverte puis fermée, tempo intact (116.00 bpm) |
| Débutant motivé : tempo + 3 fois puis − 3 fois | 🟢 vert | ✅ réussie | 3 s | tempo 116.00 → 119.00 → 116.00 bpm, enregistré |
| Moyen : une piste en muet et une en solo | 🟢 vert | ✅ réussie | 12 s | piste 1 en muet et piste 2 en solo ensemble, enregistrés, puis enlevés |
| Confirmé : dupliquer deux fois une partie | 🟢 vert | ✅ réussie | 6 s | 26 parties, deux fois dupliquée (28, enregistré), puis 26 après deux « Annuler » |
| Confirmé : tempo ×2 puis ÷2 | 🟢 vert | ✅ réussie | 2 s | tempo 116.00 → 232.00 → 116.00 bpm, enregistré |
| Pro : la boucle en WAV et en FLAC | 🟢 vert | ✅ réussie | 12 s | WAV 20.27 s et FLAC 20.27 s, même longueur (écart 0.00 s) |

## Notes
- v12_p2_tempo_regarder : paquet;partie2
- v12_p2_tempo_regarder : son;allumé;volume média 130 sur 150
- v12_p2_tempo_regarder : remise à zéro : le studio n'est pas devant, il est rouvert
- v12_p2_tempo_regarder : Test 1 sur 6 : réussi
- v12_p2_tempo_aller_retour : paquet;partie2
- v12_p2_tempo_aller_retour : son;allumé;volume média 130 sur 150
- v12_p2_tempo_aller_retour : Test 2 sur 6 : réussi
- v12_p2_muet_solo : paquet;partie2
- v12_p2_muet_solo : son;allumé;volume média 90 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- v12_p2_muet_solo : Test 3 sur 6 : réussi
- v12_p2_dupliquer_deux : paquet;partie2
- v12_p2_dupliquer_deux : son;allumé;volume média 90 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- v12_p2_dupliquer_deux : Test 4 sur 6 : réussi
- v12_p2_tempo_double_moitie : paquet;partie2
- v12_p2_tempo_double_moitie : son;allumé;volume média 90 sur 150
- v12_p2_tempo_double_moitie : Test 5 sur 6 : réussi
- v12_p2_export_wav_flac : paquet;partie2
- v12_p2_export_wav_flac : son;allumé;volume média 90 sur 150
- v12_p2_export_wav_flac : Test 6 sur 6 : réussi
