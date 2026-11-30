# BenStudio Test : tout tester

- Version : 0.22.1 (1)
- Commit : 8fbe69a50
- Appareil : Xiaomi 2611FPNFAG
- Android : 17 (API 37)
- Date : 2026-11-30 08:54

**Verdict : 5 réussies, 0 ratée, 0 plantage**

**Feux : 4 verts, 1 orange, 0 rouge**

| Étape | Feu | Résultat | Durée | Ce qu'il a vu |
|---|---|---|---|---|
| Curieux : ouvrir l'aide puis revenir | 🟢 vert | ✅ réussie | 1 s | page d'aide ouverte depuis « Plus », refermée par « retour » |
| Débutant motivé : jouer le Live et lire son compteur | 🟢 vert | ✅ réussie | 0 s | compteur « 1.1 mesure » en jouant, « ■ Arrêté » à l'arrêt |
| Moyen : une vidéo 9:16 d'un morceau house | 🟠 orange (pire bloc vrai 121 %, plus long écart 3,6 blocs (≈ 14,3 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 59 s | lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 50 % (lissée, pour info ; pire 59 %), pire bloc vrai 121 %, plus long écart 3,6 blocs (≈ 14,3 ms ; tampon 2 blocs de 4,0 ms), niveau -10.1 LUFS, alertes : aucune ; batterie 30.7 °C, bridage aucun, marge 0.49 ; Vidéo 9:16 de 4170 Ko en 39.57 s : relu, durée 30.06 s (attendue 30.00 s), crête -1.38 dBTP, image 720 x 1280 |
| Confirmé : une montée avant le Drop, puis annuler | 🟢 vert | ✅ réussie | 2 s | courbe de montée : 0 points, puis 3, enregistrée, 19 parties avant et après, puis 0 après « Annuler » |
| Pro : exporter les pistes séparées | 🟢 vert | ✅ réussie | 111 s | 8 pistes exportées, même longueur (écart 0.00 s) |

## Notes
- p2_aide_curieux : paquet;partie2
- p2_aide_curieux : son;coupé;volume média 10 sur 150
- p2_aide_curieux : remise à zéro : le studio n'est pas devant, il est rouvert
- p2_aide_curieux : Test 1 sur 5 : réussi
- p2_live_compteur : paquet;partie2
- p2_live_compteur : son;coupé;volume média 10 sur 150
- p2_live_compteur : Test 2 sur 5 : réussi
- p2_export_video_house : paquet;partie2
- p2_export_video_house : son;allumé;volume média 40 sur 150
- p2_export_video_house : Test 3 sur 5 : réussi
- p2_montee_confirme : paquet;partie2
- p2_montee_confirme : son;allumé;volume média 80 sur 150
- p2_montee_confirme : Test 4 sur 5 : réussi
- p2_export_pistes : paquet;partie2
- p2_export_pistes : son;allumé;volume média 80 sur 150
- p2_export_pistes : Test 5 sur 5 : réussi
