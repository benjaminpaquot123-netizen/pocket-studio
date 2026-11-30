# BenStudio Test : tout tester

- Version : 0.22.1 (1)
- Commit : f4ddb4bc0
- Appareil : Xiaomi 2611FPNFAG
- Android : 17 (API 37)
- Date : 2026-11-30 12:08

**Verdict : 75 passés, 3 échoués**

**Feux : 11 verts, 64 oranges, 3 rouges**

| Étape | Feu | Résultat | Durée | Ce qu'il a vu |
|---|---|---|---|---|
| Débutant : annuler puis rétablir | 🔴 rouge | ❌ ratée | 29 s | nothing tagged part_menu_1 after 15000 ms |
| Débutant : toucher un pad du Live | 🟢 vert | ✅ réussie | 2 s | pad live_pad_drums_0 : le son sort (crête 0.871) |
| Moyen : la musique continue au fond | 🟠 orange (plus long écart 3,0 blocs (≈ 11,9 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 8 s | au fond 8 s (lecture par thumb_play) : 8 s (en lecture 8 s), 0 décrochage(s), charge moyenne 31 % (lissée, pour info ; pire 36 %), pire bloc vrai 44 %, plus long écart 3,0 blocs (≈ 11,9 ms ; tampon 2 blocs de 4,0 ms), niveau -8.4 LUFS, alertes : aucune ; studio revenu |
| Latence aller-retour | 🔴 rouge (82.19 ms) | ✅ réussie | 6 s | 82.19 ms (mesures : 79.79, 82.19, 82.94) ; micro brut, exclusif (67392 échantillons reçus) ; sortie 192 x 2 échantillons, partagée, estimée 29.13 ms |
| Pro : une lecture de 2 minutes | 🟠 orange (pire bloc vrai 78 %, plus long écart 5,5 blocs (≈ 22,0 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 120 s | lecture par thumb_play : 116 s (en lecture 116 s), 0 décrochage(s), charge moyenne 33 % (lissée, pour info ; pire 37 %), pire bloc vrai 78 %, plus long écart 5,5 blocs (≈ 22,0 ms ; tampon 2 blocs de 4,0 ms), niveau -8.3 LUFS, alertes : aucune |
| Mémoire et images lentes | 🔴 rouge (chronométrage faussé : sortie de l'appli) | 💥 plantage |  |  |
| Débutant : un morceau techno | 🟠 orange (pire bloc vrai 97 %, plus long écart 3,2 blocs (≈ 12,6 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 21 s | lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 47 % (lissée, pour info ; pire 57 %), pire bloc vrai 97 %, plus long écart 3,2 blocs (≈ 12,6 ms ; tampon 2 blocs de 4,0 ms), niveau -9.8 LUFS, alertes : aucune ; batterie 29.4 °C, bridage aucun, marge 0.38 |
| Débutant : un morceau detroit | 🟠 orange (pire bloc vrai 83 %, plus long écart 3,6 blocs (≈ 14,4 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 14 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 40 % (lissée, pour info ; pire 52 %), pire bloc vrai 83 %, plus long écart 3,6 blocs (≈ 14,4 ms ; tampon 2 blocs de 4,0 ms), niveau -9.6 LUFS, alertes : aucune ; batterie 27.5 °C, bridage aucun, marge 0.38 |
| Débutant : un morceau acid techno | 🟠 orange (plus long écart 3,1 blocs (≈ 12,2 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 14 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 40 % (lissée, pour info ; pire 46 %), pire bloc vrai 68 %, plus long écart 3,1 blocs (≈ 12,2 ms ; tampon 2 blocs de 4,0 ms), niveau -10.2 LUFS, alertes : aucune ; batterie 27.5 °C, bridage aucun, marge 0.38 |
| Débutant : un morceau hard techno | 🟠 orange (pire bloc vrai 92 %, plus long écart 3,2 blocs (≈ 12,8 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 14 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 47 % (lissée, pour info ; pire 59 %), pire bloc vrai 92 %, plus long écart 3,2 blocs (≈ 12,8 ms ; tampon 2 blocs de 4,0 ms), niveau -11.5 LUFS, alertes : aucune ; batterie 27.5 °C, bridage aucun, marge 0.37 |
| Débutant : un morceau industrial techno | 🟠 orange (pire bloc vrai 108 %, plus long écart 2,8 blocs (≈ 11,1 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 15 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 47 % (lissée, pour info ; pire 58 %), pire bloc vrai 108 %, plus long écart 2,8 blocs (≈ 11,1 ms ; tampon 2 blocs de 4,0 ms), niveau -6.9 LUFS, alertes : aucune ; batterie 27.5 °C, bridage aucun, marge 0.38 |
| Débutant : un morceau retro techno | 🟠 orange (pire bloc vrai 100 %, plus long écart 4,6 blocs (≈ 18,4 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 15 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 46 % (lissée, pour info ; pire 58 %), pire bloc vrai 100 %, plus long écart 4,6 blocs (≈ 18,4 ms ; tampon 2 blocs de 4,0 ms), niveau -11.8 LUFS, alertes : aucune ; batterie 27.5 °C, bridage aucun, marge 0.38 |
| Débutant : un morceau acidcore | 🟠 orange (plus long écart 3,1 blocs (≈ 12,5 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 15 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 37 % (lissée, pour info ; pire 43 %), pire bloc vrai 65 %, plus long écart 3,1 blocs (≈ 12,5 ms ; tampon 2 blocs de 4,0 ms), niveau -10.0 LUFS, alertes : aucune ; batterie 27.5 °C, bridage aucun, marge 0.39 |
| Débutant : un morceau deep house | 🟠 orange (pire bloc vrai 104 %, plus long écart 3,1 blocs (≈ 12,4 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 14 s | lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 50 % (lissée, pour info ; pire 62 %), pire bloc vrai 104 %, plus long écart 3,1 blocs (≈ 12,4 ms ; tampon 2 blocs de 4,0 ms), niveau -8.9 LUFS, alertes : aucune ; batterie 27.5 °C, bridage aucun, marge 0.38 |
| Débutant : un morceau tech house | 🟠 orange (pire bloc vrai 96 %, plus long écart 2,7 blocs (≈ 11,0 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 14 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 50 % (lissée, pour info ; pire 64 %), pire bloc vrai 96 %, plus long écart 2,7 blocs (≈ 11,0 ms ; tampon 2 blocs de 4,0 ms), niveau -10.5 LUFS, alertes : aucune ; batterie 27.5 °C, bridage aucun, marge 0.39 |
| Débutant : un morceau acid house | 🟠 orange (plus long écart 3,0 blocs (≈ 11,8 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 15 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 33 % (lissée, pour info ; pire 39 %), pire bloc vrai 69 %, plus long écart 3,0 blocs (≈ 11,8 ms ; tampon 2 blocs de 4,0 ms), niveau -9.1 LUFS, alertes : aucune ; batterie 27.5 °C, bridage aucun, marge 0.40 |
| Débutant : un morceau uk garage | 🟠 orange (pire bloc vrai 88 %, plus long écart 2,7 blocs (≈ 10,9 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 15 s | lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 40 % (lissée, pour info ; pire 48 %), pire bloc vrai 88 %, plus long écart 2,7 blocs (≈ 10,9 ms ; tampon 2 blocs de 4,0 ms), niveau -10.7 LUFS, alertes : aucune ; batterie 27.5 °C, bridage aucun, marge 0.39 |
| Mesure : un morceau jump up | 🟠 orange (pire bloc vrai 102 %, plus long écart 3,0 blocs (≈ 12,0 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 14 s | lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 61 % (lissée, pour info ; pire 70 %), pire bloc vrai 102 %, plus long écart 3,0 blocs (≈ 12,0 ms ; tampon 2 blocs de 4,0 ms), niveau -12.9 LUFS, alertes : aucune ; batterie 27.5 °C, bridage aucun, marge 0.40 |
| Moyen : un morceau minimal | 🟠 orange (pire bloc vrai 89 %, plus long écart 3,4 blocs (≈ 13,6 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 14 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 42 % (lissée, pour info ; pire 50 %), pire bloc vrai 89 %, plus long écart 3,4 blocs (≈ 13,6 ms ; tampon 2 blocs de 4,0 ms), niveau -8.5 LUFS, alertes : aucune ; batterie 27.5 °C, bridage aucun, marge 0.40 |
| Mesure : un morceau gabber | 🟠 orange (pire bloc vrai 94 %, plus long écart 2,7 blocs (≈ 10,9 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 15 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 48 % (lissée, pour info ; pire 59 %), pire bloc vrai 94 %, plus long écart 2,7 blocs (≈ 10,9 ms ; tampon 2 blocs de 4,0 ms), niveau -13.5 LUFS, alertes : aucune ; batterie 27.5 °C, bridage aucun, marge 0.39 |
| Moyen : un morceau afro house | 🟠 orange (pire bloc vrai 91 %, plus long écart 3,4 blocs (≈ 13,4 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 15 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 46 % (lissée, pour info ; pire 58 %), pire bloc vrai 91 %, plus long écart 3,4 blocs (≈ 13,4 ms ; tampon 2 blocs de 4,0 ms), niveau -9.3 LUFS, alertes : aucune ; batterie 27.5 °C, bridage aucun, marge 0.39 |
| Mesure : un morceau speed garage | 🟠 orange (pire bloc vrai 100 %, plus long écart 2,8 blocs (≈ 11,0 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 14 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 51 % (lissée, pour info ; pire 62 %), pire bloc vrai 100 %, plus long écart 2,8 blocs (≈ 11,0 ms ; tampon 2 blocs de 4,0 ms), niveau -12.5 LUFS, alertes : aucune ; batterie 27.5 °C, bridage aucun, marge 0.40 |
| Moyen : un morceau amapiano | 🟠 orange (pire bloc vrai 81 %, plus long écart 3,3 blocs (≈ 13,2 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 15 s | lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 39 % (lissée, pour info ; pire 43 %), pire bloc vrai 81 %, plus long écart 3,3 blocs (≈ 13,2 ms ; tampon 2 blocs de 4,0 ms), niveau -13.1 LUFS, alertes : aucune ; batterie 27.5 °C, bridage aucun, marge 0.40 |
| Mesure : un morceau disco | 🟠 orange (pire bloc vrai 94 %, plus long écart 3,0 blocs (≈ 11,9 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 14 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 49 % (lissée, pour info ; pire 58 %), pire bloc vrai 94 %, plus long écart 3,0 blocs (≈ 11,9 ms ; tampon 2 blocs de 4,0 ms), niveau -10.4 LUFS, alertes : aucune ; batterie 27.5 °C, bridage aucun, marge 0.40 |
| Moyen : un morceau liquid dnb | 🟠 orange (pire bloc vrai 111 %, plus long écart 2,8 blocs (≈ 11,4 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 15 s | lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 64 % (lissée, pour info ; pire 71 %), pire bloc vrai 111 %, plus long écart 2,8 blocs (≈ 11,4 ms ; tampon 2 blocs de 4,0 ms), niveau -12.8 LUFS, alertes : aucune ; batterie 27.5 °C, bridage aucun, marge 0.40 |
| Mesure : un morceau neurofunk | 🟠 orange (pire bloc vrai 100 %, plus long écart 3,5 blocs (≈ 14,0 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 15 s | lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 55 % (lissée, pour info ; pire 66 %), pire bloc vrai 100 %, plus long écart 3,5 blocs (≈ 14,0 ms ; tampon 2 blocs de 4,0 ms), niveau -12.6 LUFS, alertes : aucune ; batterie 27.5 °C, bridage aucun, marge 0.39 |
| Moyen : un morceau jungle | 🟠 orange (pire bloc vrai 104 %, plus long écart 2,7 blocs (≈ 10,7 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 15 s | lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 62 % (lissée, pour info ; pire 67 %), pire bloc vrai 104 %, plus long écart 2,7 blocs (≈ 10,7 ms ; tampon 2 blocs de 4,0 ms), niveau -10.8 LUFS, alertes : aucune ; batterie 28.0 °C, bridage aucun, marge 0.40 |
| Mesure : un morceau riddim | 🟠 orange (pire bloc vrai 95 %, plus long écart 3,3 blocs (≈ 13,1 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 15 s | lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 53 % (lissée, pour info ; pire 66 %), pire bloc vrai 95 %, plus long écart 3,3 blocs (≈ 13,1 ms ; tampon 2 blocs de 4,0 ms), niveau -9.3 LUFS, alertes : aucune ; batterie 28.0 °C, bridage aucun, marge 0.39 |
| Moyen : un morceau trap | 🟠 orange (pire bloc vrai 80 %, plus long écart 3,5 blocs (≈ 14,1 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 14 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 41 % (lissée, pour info ; pire 53 %), pire bloc vrai 80 %, plus long écart 3,5 blocs (≈ 14,1 ms ; tampon 2 blocs de 4,0 ms), niveau -7.8 LUFS, alertes : aucune ; batterie 28.0 °C, bridage aucun, marge 0.40 |
| Mesure : un morceau drill | 🟠 orange (pire bloc vrai 108 %, plus long écart 3,0 blocs (≈ 12,1 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 14 s | lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 49 % (lissée, pour info ; pire 61 %), pire bloc vrai 108 %, plus long écart 3,0 blocs (≈ 12,1 ms ; tampon 2 blocs de 4,0 ms), niveau -12.3 LUFS, alertes : aucune ; batterie 28.0 °C, bridage aucun, marge 0.39 |
| Moyen : un morceau phonk | 🟠 orange (pire bloc vrai 130 %, plus long écart 3,1 blocs (≈ 12,5 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 15 s | lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 53 % (lissée, pour info ; pire 65 %), pire bloc vrai 130 %, plus long écart 3,1 blocs (≈ 12,5 ms ; tampon 2 blocs de 4,0 ms), niveau -8.3 LUFS, alertes : aucune ; batterie 28.0 °C, bridage aucun, marge 0.40 |
| Mesure : un morceau boom bap | 🟠 orange (pire bloc vrai 88 %, plus long écart 3,2 blocs (≈ 13,0 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 15 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 41 % (lissée, pour info ; pire 50 %), pire bloc vrai 88 %, plus long écart 3,2 blocs (≈ 13,0 ms ; tampon 2 blocs de 4,0 ms), niveau -16.0 LUFS, alertes : aucune ; batterie 28.0 °C, bridage aucun, marge 0.40 |
| Moyen : un morceau grime | 🟠 orange (pire bloc vrai 102 %, plus long écart 4,0 blocs (≈ 16,0 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 15 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 45 % (lissée, pour info ; pire 56 %), pire bloc vrai 102 %, plus long écart 4,0 blocs (≈ 16,0 ms ; tampon 2 blocs de 4,0 ms), niveau -11.8 LUFS, alertes : aucune ; batterie 28.0 °C, bridage aucun, marge 0.40 |
| Mesure : un morceau jersey club | 🟠 orange (pire bloc vrai 79 %, plus long écart 3,3 blocs (≈ 13,4 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 15 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 42 % (lissée, pour info ; pire 50 %), pire bloc vrai 79 %, plus long écart 3,3 blocs (≈ 13,4 ms ; tampon 2 blocs de 4,0 ms), niveau -10.2 LUFS, alertes : aucune ; batterie 28.0 °C, bridage aucun, marge 0.40 |
| Moyen : un morceau lofi | 🟠 orange (pire bloc vrai 92 %, plus long écart 2,9 blocs (≈ 11,6 ms ; tampon 2 blocs de 4,0 ms), fondu à 4 s, fondu à 9 s) | ✅ réussie | 23 s | lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 47 % (lissée, pour info ; pire 62 %), pire bloc vrai 92 %, plus long écart 2,9 blocs (≈ 11,6 ms ; tampon 2 blocs de 4,0 ms), niveau -13.1 LUFS, alertes : FONDU à 4 s (-19.7 LUFS sous -13.1, gain -4.6 dB) ; FONDU à 9 s (-19.2 LUFS sous -13.1, gain -4.6 dB) ; batterie 28.0 °C, bridage aucun, marge 0.38 |
| Mesure : un morceau reggaeton | 🟠 orange (pire bloc vrai 110 %, plus long écart 2,7 blocs (≈ 10,7 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 23 s | lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 58 % (lissée, pour info ; pire 69 %), pire bloc vrai 110 %, plus long écart 2,7 blocs (≈ 10,7 ms ; tampon 2 blocs de 4,0 ms), niveau -11.4 LUFS, alertes : aucune ; batterie 28.0 °C, bridage aucun, marge 0.40 |
| Moyen : un morceau afrobeats | 🟠 orange (pire bloc vrai 86 %, plus long écart 2,9 blocs (≈ 11,8 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 15 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 47 % (lissée, pour info ; pire 59 %), pire bloc vrai 86 %, plus long écart 2,9 blocs (≈ 11,8 ms ; tampon 2 blocs de 4,0 ms), niveau -9.5 LUFS, alertes : aucune ; batterie 28.0 °C, bridage aucun, marge 0.41 |
| Mesure : un morceau synthwave | 🟠 orange (pire bloc vrai 95 %, plus long écart 4,0 blocs (≈ 16,1 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 15 s | lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 52 % (lissée, pour info ; pire 63 %), pire bloc vrai 95 %, plus long écart 4,0 blocs (≈ 16,1 ms ; tampon 2 blocs de 4,0 ms), niveau -9.6 LUFS, alertes : aucune ; batterie 28.0 °C, bridage aucun, marge 0.41 |
| Moyen : un morceau pop | 🟠 orange (pire bloc vrai 92 %, plus long écart 3,7 blocs (≈ 14,9 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 15 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 48 % (lissée, pour info ; pire 60 %), pire bloc vrai 92 %, plus long écart 3,7 blocs (≈ 14,9 ms ; tampon 2 blocs de 4,0 ms), niveau -9.3 LUFS, alertes : aucune ; batterie 28.0 °C, bridage aucun, marge 0.41 |
| Pro : l'effet compressor sur une piste | 🟠 orange (pire bloc vrai 99 %, plus long écart 2,6 blocs (≈ 10,5 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 9 s | COMPRESSOR sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 44 % (lissée, pour info ; pire 58 %), pire bloc vrai 99 %, plus long écart 2,6 blocs (≈ 10,5 ms ; tampon 2 blocs de 4,0 ms), niveau -11.2 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet saturation sur une piste | 🟠 orange (pire bloc vrai 94 %, plus long écart 2,7 blocs (≈ 10,7 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | SATURATION sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 45 % (lissée, pour info ; pire 61 %), pire bloc vrai 94 %, plus long écart 2,7 blocs (≈ 10,7 ms ; tampon 2 blocs de 4,0 ms), niveau -9.8 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet chorus sur une piste | 🟠 orange (pire bloc vrai 86 %, plus long écart 2,8 blocs (≈ 11,3 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | CHORUS sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 43 % (lissée, pour info ; pire 58 %), pire bloc vrai 86 %, plus long écart 2,8 blocs (≈ 11,3 ms ; tampon 2 blocs de 4,0 ms), niveau -11.1 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet filter sur une piste | 🟠 orange (pire bloc vrai 94 %, plus long écart 2,7 blocs (≈ 10,8 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | FILTER sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 43 % (lissée, pour info ; pire 54 %), pire bloc vrai 94 %, plus long écart 2,7 blocs (≈ 10,8 ms ; tampon 2 blocs de 4,0 ms), niveau -10.5 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet pump sur une piste | 🟠 orange (pire bloc vrai 86 %, plus long écart 2,5 blocs (≈ 9,8 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | PUMP sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 41 % (lissée, pour info ; pire 53 %), pire bloc vrai 86 %, plus long écart 2,5 blocs (≈ 9,8 ms ; tampon 2 blocs de 4,0 ms), niveau -11.0 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet flanger sur une piste | 🟠 orange (pire bloc vrai 90 %, plus long écart 2,5 blocs (≈ 9,8 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 12 s | FLANGER sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 43 % (lissée, pour info ; pire 59 %), pire bloc vrai 90 %, plus long écart 2,5 blocs (≈ 9,8 ms ; tampon 2 blocs de 4,0 ms), niveau -10.6 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet phaser sur une piste | 🟠 orange (pire bloc vrai 91 %, plus long écart 2,7 blocs (≈ 10,7 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | PHASER sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 42 % (lissée, pour info ; pire 56 %), pire bloc vrai 91 %, plus long écart 2,7 blocs (≈ 10,7 ms ; tampon 2 blocs de 4,0 ms), niveau -11.0 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet gate sur une piste | 🟠 orange (pire bloc vrai 88 %, plus long écart 3,3 blocs (≈ 13,4 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | GATE sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 42 % (lissée, pour info ; pire 56 %), pire bloc vrai 88 %, plus long écart 3,3 blocs (≈ 13,4 ms ; tampon 2 blocs de 4,0 ms), niveau -10.3 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet tremolo sur une piste | 🟠 orange (pire bloc vrai 94 %, plus long écart 2,8 blocs (≈ 11,1 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | TREMOLO sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 42 % (lissée, pour info ; pire 55 %), pire bloc vrai 94 %, plus long écart 2,8 blocs (≈ 11,1 ms ; tampon 2 blocs de 4,0 ms), niveau -10.8 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet widener sur une piste | 🟠 orange (pire bloc vrai 88 %, plus long écart 2,6 blocs (≈ 10,5 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | WIDENER sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 41 % (lissée, pour info ; pire 54 %), pire bloc vrai 88 %, plus long écart 2,6 blocs (≈ 10,5 ms ; tampon 2 blocs de 4,0 ms), niveau -10.3 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet bitcrusher sur une piste | 🟠 orange (pire bloc vrai 88 %, plus long écart 2,7 blocs (≈ 10,9 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | BITCRUSHER sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 44 % (lissée, pour info ; pire 60 %), pire bloc vrai 88 %, plus long écart 2,7 blocs (≈ 10,9 ms ; tampon 2 blocs de 4,0 ms), niveau -10.6 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet param eq sur une piste | 🟠 orange (pire bloc vrai 90 %, plus long écart 2,7 blocs (≈ 11,0 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | PARAM_EQ sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 42 % (lissée, pour info ; pire 57 %), pire bloc vrai 90 %, plus long écart 2,7 blocs (≈ 11,0 ms ; tampon 2 blocs de 4,0 ms), niveau -10.3 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet robot sur une piste | 🟠 orange (pire bloc vrai 84 %, plus long écart 2,8 blocs (≈ 11,3 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | ROBOT sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 43 % (lissée, pour info ; pire 60 %), pire bloc vrai 84 %, plus long écart 2,8 blocs (≈ 11,3 ms ; tampon 2 blocs de 4,0 ms), niveau -11.1 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet wah sur une piste | 🟠 orange (pire bloc vrai 102 %, plus long écart 3,1 blocs (≈ 12,5 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 12 s | WAH sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 44 % (lissée, pour info ; pire 56 %), pire bloc vrai 102 %, plus long écart 3,1 blocs (≈ 12,5 ms ; tampon 2 blocs de 4,0 ms), niveau -11.3 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet vinyl sur une piste | 🟠 orange (pire bloc vrai 95 %, plus long écart 2,7 blocs (≈ 10,6 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | VINYL sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 43 % (lissée, pour info ; pire 60 %), pire bloc vrai 95 %, plus long écart 2,7 blocs (≈ 10,6 ms ; tampon 2 blocs de 4,0 ms), niveau -10.7 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet radio sur une piste | 🟠 orange (pire bloc vrai 90 %, plus long écart 3,1 blocs (≈ 12,4 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | RADIO sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 44 % (lissée, pour info ; pire 60 %), pire bloc vrai 90 %, plus long écart 3,1 blocs (≈ 12,4 ms ; tampon 2 blocs de 4,0 ms), niveau -10.9 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet chopper sur une piste | 🟠 orange (pire bloc vrai 93 %, plus long écart 2,7 blocs (≈ 10,8 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 12 s | CHOPPER sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 42 % (lissée, pour info ; pire 57 %), pire bloc vrai 93 %, plus long écart 2,7 blocs (≈ 10,8 ms ; tampon 2 blocs de 4,0 ms), niveau -10.8 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet distortion sur une piste | 🟠 orange (pire bloc vrai 93 %, plus long écart 2,9 blocs (≈ 11,8 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | DISTORTION sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 46 % (lissée, pour info ; pire 61 %), pire bloc vrai 93 %, plus long écart 2,9 blocs (≈ 11,8 ms ; tampon 2 blocs de 4,0 ms), niveau -9.5 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet echo sur une piste | 🟠 orange (pire bloc vrai 106 %, plus long écart 3,1 blocs (≈ 12,5 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | ECHO sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 42 % (lissée, pour info ; pire 56 %), pire bloc vrai 106 %, plus long écart 3,1 blocs (≈ 12,5 ms ; tampon 2 blocs de 4,0 ms), niveau -9.9 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet ping pong sur une piste | 🟠 orange (plus long écart 2,8 blocs (≈ 11,1 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | PING_PONG sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 29 % (lissée, pour info ; pire 42 %), pire bloc vrai 68 %, plus long écart 2,8 blocs (≈ 11,1 ms ; tampon 2 blocs de 4,0 ms), niveau -10.0 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet reverb sur une piste | 🟠 orange (pire bloc vrai 89 %, plus long écart 2,8 blocs (≈ 11,2 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | REVERB sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 41 % (lissée, pour info ; pire 59 %), pire bloc vrai 89 %, plus long écart 2,8 blocs (≈ 11,2 ms ; tampon 2 blocs de 4,0 ms), niveau -10.1 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet auto pan sur une piste | 🟠 orange (pire bloc vrai 92 %, plus long écart 2,8 blocs (≈ 11,3 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | AUTO_PAN sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 42 % (lissée, pour info ; pire 57 %), pire bloc vrai 92 %, plus long écart 2,8 blocs (≈ 11,3 ms ; tampon 2 blocs de 4,0 ms), niveau -10.2 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet ott sur une piste | 🟠 orange (pire bloc vrai 91 %, plus long écart 3,1 blocs (≈ 12,4 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | OTT sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 42 % (lissée, pour info ; pire 57 %), pire bloc vrai 91 %, plus long écart 3,1 blocs (≈ 12,4 ms ; tampon 2 blocs de 4,0 ms), niveau -11.0 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet freq shift sur une piste | 🟠 orange (pire bloc vrai 93 %, plus long écart 2,4 blocs (≈ 9,5 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | FREQ_SHIFT sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 43 % (lissée, pour info ; pire 57 %), pire bloc vrai 93 %, plus long écart 2,4 blocs (≈ 9,5 ms ; tampon 2 blocs de 4,0 ms), niveau -11.1 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet tape stop sur une piste | 🟠 orange (pire bloc vrai 87 %, plus long écart 3,5 blocs (≈ 13,9 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | TAPE_STOP sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 43 % (lissée, pour info ; pire 59 %), pire bloc vrai 87 %, plus long écart 3,5 blocs (≈ 13,9 ms ; tampon 2 blocs de 4,0 ms), niveau -10.2 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet wobble sur une piste | 🟠 orange (pire bloc vrai 89 %, plus long écart 2,6 blocs (≈ 10,4 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | WOBBLE sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 42 % (lissée, pour info ; pire 56 %), pire bloc vrai 89 %, plus long écart 2,6 blocs (≈ 10,4 ms ; tampon 2 blocs de 4,0 ms), niveau -11.0 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet clipper sur une piste | 🟠 orange (pire bloc vrai 95 %, plus long écart 2,7 blocs (≈ 10,6 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | CLIPPER sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 42 % (lissée, pour info ; pire 57 %), pire bloc vrai 95 %, plus long écart 2,7 blocs (≈ 10,6 ms ; tampon 2 blocs de 4,0 ms), niveau -10.4 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : l'effet bass exciter sur une piste | 🟠 orange (pire bloc vrai 91 %, plus long écart 2,8 blocs (≈ 11,4 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 11 s | BASS_EXCITER sur la piste 1, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 43 % (lissée, pour info ; pire 57 %), pire bloc vrai 91 %, plus long écart 2,8 blocs (≈ 11,4 ms ; tampon 2 blocs de 4,0 ms), niveau -10.5 LUFS, alertes : aucune ; retiré par « Annuler » |
| Pro : le tempo divisé par 2, trois fois | 🟠 orange (pire bloc vrai 84 %, plus long écart 2,9 blocs (≈ 11,6 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 16 s | tempo 116.00 puis 58.00 bpm, enregistré ; lecture par thumb_play : 3 s (en lecture 3 s), 0 décrochage(s), charge moyenne 39 % (lissée, pour info ; pire 43 %), pire bloc vrai 84 %, plus long écart 2,9 blocs (≈ 11,6 ms ; tampon 2 blocs de 4,0 ms), niveau -10.5 LUFS, alertes : aucune |
| Moyen : retirer une partie puis annuler | 🟢 vert | ✅ réussie | 4 s | 26 parties, puis 25, enregistré, puis 26 après « Annuler » |
| Moyen : dupliquer une partie puis annuler | 🟢 vert | ✅ réussie | 5 s | 26 parties, puis 27, enregistré, puis 26 après « Annuler » |
| Pro : une montée avant une partie, puis annuler | 🟢 vert | ✅ réussie | 2 s | courbe de montée : 0 points, puis 3, enregistrée, 26 parties avant et après, puis 0 après « Annuler » |
| Débutant : le pad 2 du Live | 🟢 vert | ✅ réussie | 2 s | pad live_pad_inst:2_0 : le son sort (crête 0.567) |
| Débutant : le pad 3 du Live | 🟢 vert | ✅ réussie | 2 s | pad live_pad_drums_1 : le son sort (crête 0.674) |
| Débutant : le pad 4 du Live | 🟢 vert | ✅ réussie | 2 s | pad live_pad_inst:0_1 : le son sort (crête 0.872) |
| Débutant : le pad 5 du Live | 🟢 vert | ✅ réussie | 2 s | pad live_pad_inst:2_1 : le son sort (crête 0.494) |
| Débutant : le pad 6 du Live | 🟢 vert | ✅ réussie | 2 s | pad live_pad_inst:3_1 : le son sort (crête 0.034) |
| Débutant : le pad 7 du Live | 🟢 vert | ✅ réussie | 2 s | pad live_pad_drums_2 : le son sort (crête 0.466) |
| Débutant : le pad 8 du Live | 🟢 vert | ✅ réussie | 2 s | pad live_pad_inst:0_2 : le son sort (crête 0.871) |

## Notes
- annuler_retablir : paquet;rates
- annuler_retablir : son;allumé;volume média 60 sur 150
- annuler_retablir : remise à zéro : le studio n'est pas devant, il est rouvert
- robot : « Plus tard » touché, la bienvenue reste : nouveau toucher
- annuler_retablir : à l'écran : top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, structure_timeline, structure_parts, session, fold_Le morceau, help_Morceau, song_help, song_add, add_part_*, add_part_new_copy, add_part_new_empty, song_what_plays, fold_Réglages du morceau, song_end_*, follow_* (+23)
- annuler_retablir : indice;capture=captures/echec-annuler_retablir.jpg;tags=captures/echec-annuler_retablir-tags.txt
- annuler_retablir : Test 1 sur 78 : raté
- pads_live : paquet;rates
- pads_live : son;allumé;volume média 80 sur 150
- pads_live : Test 2 sur 78 : réussi
- arriere_plan : paquet;rates
- arriere_plan : son;allumé;volume média 80 sur 150
- arriere_plan : Test 3 sur 78 : réussi
- latence : paquet;rates
- latence : son;allumé;volume média 80 sur 150
- latence : mode;micro brut, exclusif (67392 échantillons reçus) ; sortie 192 x 2 échantillons, partagée, estimée 29.13 ms
- latence : seuil;latence 82.19 ms lue contre 70 ms au plus
- latence : indice;capture=captures/echec-latence.jpg;tags=captures/echec-latence-tags.txt
- latence : Test 4 sur 78 : réussi
- lecture_longue : paquet;rates
- lecture_longue : son;allumé;volume média 80 sur 150
- lecture_longue : Test 5 sur 78 : réussi
- images : paquet;rates
- images : son;allumé;volume média 80 sur 150
- images : sortie de l'appli à l'étape images, revenue après 0 s
- images : indice;capture=captures/echec-images.jpg;tags=captures/echec-images-tags.txt
- style_techno : paquet;rates
- style_techno : son;allumé;volume média 80 sur 150
- style_techno : remise à zéro : le studio n'est pas devant, il est rouvert
- style_techno : Test 7 sur 78 : réussi
- style_detroit : paquet;rates
- style_detroit : son;allumé;volume média 80 sur 150
- style_detroit : Test 8 sur 78 : réussi
- style_acid_techno : paquet;rates
- style_acid_techno : son;allumé;volume média 90 sur 150
- style_acid_techno : Test 9 sur 78 : réussi
- style_hard_techno : paquet;rates
- style_hard_techno : son;allumé;volume média 90 sur 150
- style_hard_techno : Test 10 sur 78 : réussi
- style_industrial_techno : paquet;rates
- style_industrial_techno : son;allumé;volume média 90 sur 150
- style_industrial_techno : Test 11 sur 78 : réussi
- style_retro_techno : paquet;rates
- style_retro_techno : son;allumé;volume média 90 sur 150
- style_retro_techno : Test 12 sur 78 : réussi
- style_acidcore : paquet;rates
- style_acidcore : son;allumé;volume média 90 sur 150
- style_acidcore : Test 13 sur 78 : réussi
- style_deep_house : paquet;rates
- style_deep_house : son;allumé;volume média 90 sur 150
- style_deep_house : Test 14 sur 78 : réussi
- style_tech_house : paquet;rates
- style_tech_house : son;allumé;volume média 90 sur 150
- style_tech_house : Test 15 sur 78 : réussi
- style_acid_house : paquet;rates
- style_acid_house : son;allumé;volume média 90 sur 150
- style_acid_house : Test 16 sur 78 : réussi
- style_uk_garage : paquet;rates
- style_uk_garage : son;allumé;volume média 90 sur 150
- style_uk_garage : Test 17 sur 78 : réussi
- style_jump_up : paquet;rates
- style_jump_up : son;allumé;volume média 90 sur 150
- style_jump_up : Test 18 sur 78 : réussi
- style_minimal : paquet;rates
- style_minimal : son;allumé;volume média 90 sur 150
- style_minimal : Test 19 sur 78 : réussi
- style_gabber : paquet;rates
- style_gabber : son;allumé;volume média 90 sur 150
- style_gabber : Test 20 sur 78 : réussi
- style_afro_house : paquet;rates
- style_afro_house : son;allumé;volume média 90 sur 150
- style_afro_house : Test 21 sur 78 : réussi
- style_speed_garage : paquet;rates
- style_speed_garage : son;allumé;volume média 90 sur 150
- style_speed_garage : Test 22 sur 78 : réussi
- style_amapiano : paquet;rates
- style_amapiano : son;allumé;volume média 90 sur 150
- style_amapiano : Test 23 sur 78 : réussi
- style_disco : paquet;rates
- style_disco : son;allumé;volume média 90 sur 150
- style_disco : Test 24 sur 78 : réussi
- style_liquid_dnb : paquet;rates
- style_liquid_dnb : son;allumé;volume média 90 sur 150
- style_liquid_dnb : Test 25 sur 78 : réussi
- style_neurofunk : paquet;rates
- style_neurofunk : son;allumé;volume média 90 sur 150
- style_neurofunk : Test 26 sur 78 : réussi
- style_jungle : paquet;rates
- style_jungle : son;allumé;volume média 90 sur 150
- style_jungle : Test 27 sur 78 : réussi
- style_riddim : paquet;rates
- style_riddim : son;allumé;volume média 90 sur 150
- style_riddim : Test 28 sur 78 : réussi
- style_trap : paquet;rates
- style_trap : son;allumé;volume média 90 sur 150
- style_trap : Test 29 sur 78 : réussi
- style_drill : paquet;rates
- style_drill : son;allumé;volume média 70 sur 150
- style_drill : Test 30 sur 78 : réussi
- style_phonk : paquet;rates
- style_phonk : son;allumé;volume média 70 sur 150
- style_phonk : Test 31 sur 78 : réussi
- style_boom_bap : paquet;rates
- style_boom_bap : son;allumé;volume média 70 sur 150
- style_boom_bap : Test 32 sur 78 : réussi
- style_grime : paquet;rates
- style_grime : son;allumé;volume média 70 sur 150
- style_grime : Test 33 sur 78 : réussi
- style_jersey_club : paquet;rates
- style_jersey_club : son;allumé;volume média 70 sur 150
- style_jersey_club : Test 34 sur 78 : réussi
- style_lofi : paquet;rates
- style_lofi : son;allumé;volume média 70 sur 150
- style_lofi : Test 35 sur 78 : réussi
- style_reggaeton : paquet;rates
- style_reggaeton : son;allumé;volume média 70 sur 150
- style_reggaeton : Test 36 sur 78 : réussi
- style_afrobeats : paquet;rates
- style_afrobeats : son;allumé;volume média 70 sur 150
- style_afrobeats : Test 37 sur 78 : réussi
- style_synthwave : paquet;rates
- style_synthwave : son;allumé;volume média 70 sur 150
- style_synthwave : Test 38 sur 78 : réussi
- style_pop : paquet;rates
- style_pop : son;allumé;volume média 70 sur 150
- style_pop : Test 39 sur 78 : réussi
- effet_compressor : paquet;rates
- effet_compressor : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_compressor : Test 40 sur 78 : réussi
- effet_saturation : paquet;rates
- effet_saturation : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_saturation : Test 41 sur 78 : réussi
- effet_chorus : paquet;rates
- effet_chorus : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_chorus : Test 42 sur 78 : réussi
- effet_filter : paquet;rates
- effet_filter : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_filter : Test 43 sur 78 : réussi
- effet_pump : paquet;rates
- effet_pump : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_pump : Test 44 sur 78 : réussi
- effet_flanger : paquet;rates
- effet_flanger : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_flanger : Test 45 sur 78 : réussi
- effet_phaser : paquet;rates
- effet_phaser : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_phaser : Test 46 sur 78 : réussi
- effet_gate : paquet;rates
- effet_gate : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_gate : Test 47 sur 78 : réussi
- effet_tremolo : paquet;rates
- effet_tremolo : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_tremolo : Test 48 sur 78 : réussi
- effet_widener : paquet;rates
- effet_widener : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_widener : Test 49 sur 78 : réussi
- effet_bitcrusher : paquet;rates
- effet_bitcrusher : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_bitcrusher : Test 50 sur 78 : réussi
- effet_param_eq : paquet;rates
- effet_param_eq : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_param_eq : Test 51 sur 78 : réussi
- effet_robot : paquet;rates
- effet_robot : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_robot : Test 52 sur 78 : réussi
- effet_wah : paquet;rates
- effet_wah : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_wah : Test 53 sur 78 : réussi
- effet_vinyl : paquet;rates
- effet_vinyl : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_vinyl : Test 54 sur 78 : réussi
- effet_radio : paquet;rates
- effet_radio : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_radio : Test 55 sur 78 : réussi
- effet_chopper : paquet;rates
- effet_chopper : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_chopper : Test 56 sur 78 : réussi
- effet_distortion : paquet;rates
- effet_distortion : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_distortion : Test 57 sur 78 : réussi
- effet_echo : paquet;rates
- effet_echo : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_echo : Test 58 sur 78 : réussi
- effet_ping_pong : paquet;rates
- effet_ping_pong : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_ping_pong : Test 59 sur 78 : réussi
- effet_reverb : paquet;rates
- effet_reverb : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_reverb : Test 60 sur 78 : réussi
- effet_auto_pan : paquet;rates
- effet_auto_pan : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_auto_pan : Test 61 sur 78 : réussi
- effet_ott : paquet;rates
- effet_ott : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_ott : Test 62 sur 78 : réussi
- effet_freq_shift : paquet;rates
- effet_freq_shift : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_freq_shift : Test 63 sur 78 : réussi
- effet_tape_stop : paquet;rates
- effet_tape_stop : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_tape_stop : Test 64 sur 78 : réussi
- effet_wobble : paquet;rates
- effet_wobble : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_wobble : Test 65 sur 78 : réussi
- effet_clipper : paquet;rates
- effet_clipper : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_clipper : Test 66 sur 78 : réussi
- effet_bass_exciter : paquet;rates
- effet_bass_exciter : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- effet_bass_exciter : Test 67 sur 78 : réussi
- tempo_bas : paquet;rates
- tempo_bas : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- tempo_bas : Test 68 sur 78 : réussi
- partie_retirer : paquet;rates
- partie_retirer : son;allumé;volume média 70 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- partie_retirer : Test 69 sur 78 : réussi
- partie_dupliquer : paquet;rates
- partie_dupliquer : son;allumé;volume média 70 sur 150
-  : partie_dupliquer : le toucher sur « part_duplicate_1 » n'a rien fait et le bouton a disparu, essai 2
- partie_dupliquer : Test 70 sur 78 : réussi
- partie_montee : paquet;rates
- partie_montee : son;allumé;volume média 70 sur 150
- partie_montee : Test 71 sur 78 : réussi
- pad_2 : paquet;rates
- pad_2 : son;allumé;volume média 70 sur 150
- pad_2 : Test 72 sur 78 : réussi
- pad_3 : paquet;rates
- pad_3 : son;allumé;volume média 70 sur 150
- pad_3 : Test 73 sur 78 : réussi
- pad_4 : paquet;rates
- pad_4 : son;allumé;volume média 70 sur 150
- pad_4 : Test 74 sur 78 : réussi
- pad_5 : paquet;rates
- pad_5 : son;allumé;volume média 70 sur 150
- pad_5 : Test 75 sur 78 : réussi
- pad_6 : paquet;rates
- pad_6 : son;allumé;volume média 70 sur 150
- pad_6 : Test 76 sur 78 : réussi
- pad_7 : paquet;rates
- pad_7 : son;allumé;volume média 70 sur 150
- pad_7 : Test 77 sur 78 : réussi
- pad_8 : paquet;rates
- pad_8 : son;allumé;volume média 70 sur 150
- pad_8 : Test 78 sur 78 : réussi
