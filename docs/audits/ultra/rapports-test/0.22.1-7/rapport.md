# BenStudio Test : tout tester

- Version : 0.22.1 (1)
- Commit : 8fbe69a50
- Appareil : Xiaomi 2611FPNFAG
- Android : 17 (API 37)
- Date : 2026-11-30 07:45

**Verdict : 15 réussies, 2 ratées, 0 plantage**

**Feux : 8 verts, 5 oranges, 3 rouges, 1 non concluante**

| Étape | Feu | Résultat | Durée | Ce qu'il a vu |
|---|---|---|---|---|
| Partie 1 : exporter 3 fois en jouant, le même acid | 🔴 rouge (trois exports différents) | ❌ ratée | 124 s | trois exports en jouant, trois fichiers différents : durées 306.13, 19.56, 18.90 s, crêtes -1.99, -1.83, -1.79 dBTP |
| Partie 1 : ↶ et ↷ ensemble, en haut et sous le pouce | 🟢 vert | ✅ réussie | 2 s | ↶ et ↷ ensemble : thumb_undo + thumb_redo |
| Partie 1 : un ↶/↷ grisé n'est jamais touché | 🟢 vert | ✅ réussie | 2 s | ↶ et ↷ touchés seulement actifs (thumb_undo, thumb_redo) ; ↷ grisé après « Rétablir », pas touché |
| Partie 1 : la phrase LUFS dit « Drop » | 🟢 vert | ✅ réussie | 6 s | « Drop : −9,7 LUFS au lieu de −7,5 : plus fort, le son s'écraserait. Le master s'arrête avant d'écraser les coups : le morceau garde son punch, un peu moins fort que la cible. » |
| Partie 1 : le compteur du Live à l'arrêt | 🟢 vert | ✅ réussie | 0 s | compteur à l'arrêt : « ■ Arrêté » |
| Partie 1 : les noms du Live d'une seule taille | 🟢 vert | ✅ réussie | 0 s | 3 noms du Live, une seule taille (12.46 sp) |
| Partie 1 : l'en-tête de Sons | 🟢 vert | ✅ réussie | 2 s | Sons : son propre en-tête, sans la ligne du projet |
| Partie 1 : les noms des courbes de la Structure | 🟢 vert | ✅ réussie | 1 s | 5 courbes, aucune ne répète le nom d'une piste |
| Partie 1 : les lumières de lecture fluides | 🔴 rouge (structure 7 %, sons 54 %, mix 73 %, live 100 %, projets 9 %) | ✅ réussie | 33 s | images lentes : structure 7 % (598 images), sons 54 % (476 images), mix 73 % (386 images), live 100 % (594 images), projets 9 % (114 images) ; mémoire 546 Mo |
| Partie 1 : le chemin de la latence | ⚪ non concluant (son coupé : remonte le volume pour mesurer la latence (volume média 20 sur 150)) | ✅ réussie | 0 s | non mesuré : son coupé : remonte le volume pour mesurer la latence (volume média 20 sur 150) |
| Partie 1 : reggaeton après une relance | 🟠 orange (pire bloc vrai 112 %, plus long écart 2,5 blocs (≈ 9,8 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 23 s | studio relancé ; lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 57 % (lissée, pour info ; pire 66 %), pire bloc vrai 112 %, plus long écart 2,5 blocs (≈ 9,8 ms ; tampon 2 blocs de 4,0 ms), niveau -9.9 LUFS, alertes : aucune ; batterie 26.0 °C, bridage aucun, marge 0.35 |
| Partie 1 : lofi après une relance | 🟠 orange (pire bloc vrai 104 %, plus long écart 2,9 blocs (≈ 11,5 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 29 s | studio relancé ; lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 47 % (lissée, pour info ; pire 60 %), pire bloc vrai 104 %, plus long écart 2,9 blocs (≈ 11,5 ms ; tampon 2 blocs de 4,0 ms), niveau -14.8 LUFS, alertes : aucune ; batterie 26.0 °C, bridage aucun, marge 0.37 |
| Partie 1 : un morceau grime en M4A | 🟠 orange (pire bloc vrai 82 %, plus long écart 3,0 blocs (≈ 12,1 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 23 s | lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 40 % (lissée, pour info ; pire 48 %), pire bloc vrai 82 %, plus long écart 3,0 blocs (≈ 12,1 ms ; tampon 2 blocs de 4,0 ms), niveau -11.8 LUFS, alertes : aucune ; batterie 26.0 °C, bridage aucun, marge 0.38 ; M4A de 516 Ko en 5.04 s : relu, durée 16.41 s (attendue 16.34 s), crête -1.90 dBTP |
| Partie 1 : un morceau disco en M4A | 🟠 orange (pire bloc vrai 120 %, plus long écart 3,2 blocs (≈ 12,9 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 29 s | lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 55 % (lissée, pour info ; pire 65 %), pire bloc vrai 120 %, plus long écart 3,2 blocs (≈ 12,9 ms ; tampon 2 blocs de 4,0 ms), niveau -12.4 LUFS, alertes : aucune ; batterie 26.7 °C, bridage aucun, marge 0.38 ; M4A de 624 Ko en 6.10 s : relu, durée 19.82 s (attendue 19.77 s), crête -1.52 dBTP |
| Partie 1 : un morceau uk garage en M4A | 🟠 orange (pire bloc vrai 86 %, plus long écart 3,0 blocs (≈ 12,0 ms ; tampon 2 blocs de 4,0 ms)) | ✅ réussie | 73 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 46 % (lissée, pour info ; pire 58 %), pire bloc vrai 86 %, plus long écart 3,0 blocs (≈ 12,0 ms ; tampon 2 blocs de 4,0 ms), niveau -10.7 LUFS, alertes : aucune ; batterie 26.7 °C, bridage aucun, marge 0.38 ; M4A de 6175 Ko en 41.48 s : relu, durée 196.42 s (attendue 196.36 s), crête -1.22 dBTP |
| Partie 1 : l'effet freq shift sur une piste | 🔴 rouge | ❌ ratée | 27 s | nothing tagged strip_sheet after 15000 ms |
| Partie 1 : retirer une partie puis annuler | 🟢 vert | ✅ réussie | 2 s | 27 parties, puis 26, enregistré, puis 27 après « Annuler » |

## Notes
- p1_export_lecture_3x : paquet;partie1
- p1_export_lecture_3x : son;coupé;volume média 0 sur 150
- p1_export_lecture_3x : remise à zéro : le studio n'est pas devant, il est rouvert
- p1_export_lecture_3x : à l'écran : mixer, top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, export_result, export_saved, export_summary, export_verdict, export_report, help_Volume perçu (LUFS), export_target, export_loss, export_short, export_pro_readings, help_Mesures pro, share, top_bar (+24)
- p1_export_lecture_3x : indice;capture=captures/echec-p1_export_lecture_3x.jpg;tags=captures/echec-p1_export_lecture_3x-tags.txt
- p1_export_lecture_3x : Test 1 sur 17 : raté
- p1_annuler_paire : paquet;partie1
- p1_annuler_paire : son;coupé;volume média 20 sur 150
- p1_annuler_paire : Test 2 sur 17 : réussi
- p1_gris_jamais : paquet;partie1
- p1_gris_jamais : son;coupé;volume média 20 sur 150
- p1_gris_jamais : Test 3 sur 17 : réussi
- p1_lufs_drop : paquet;partie1
- p1_lufs_drop : son;coupé;volume média 20 sur 150
- p1_lufs_drop : Test 4 sur 17 : réussi
- p1_live_compteur_arrete : paquet;partie1
- p1_live_compteur_arrete : son;coupé;volume média 20 sur 150
- p1_live_compteur_arrete : Test 5 sur 17 : réussi
- p1_live_noms_taille : paquet;partie1
- p1_live_noms_taille : son;coupé;volume média 20 sur 150
- p1_live_noms_taille : Test 6 sur 17 : réussi
- p1_sons_entete : paquet;partie1
- p1_sons_entete : son;coupé;volume média 20 sur 150
- p1_sons_entete : Test 7 sur 17 : réussi
- p1_structure_pistes : paquet;partie1
- p1_structure_pistes : son;coupé;volume média 20 sur 150
- p1_structure_pistes : Test 8 sur 17 : réussi
- p1_lumieres_images : paquet;partie1
- p1_lumieres_images : son;coupé;volume média 20 sur 150
- p1_lumieres_images : indice;capture=captures/echec-p1_lumieres_images.jpg;tags=captures/echec-p1_lumieres_images-tags.txt
- p1_lumieres_images : Test 9 sur 17 : réussi
- p1_latence_chemin : paquet;partie1
- p1_latence_chemin : son;coupé;volume média 20 sur 150
- p1_latence_chemin : non_mesure;son coupé : remonte le volume pour mesurer la latence (volume média 20 sur 150)
- p1_latence_chemin : Test 10 sur 17 : réussi
- p1_style_relance_reggaeton : paquet;partie1
- p1_style_relance_reggaeton : son;coupé;volume média 20 sur 150
- p1_style_relance_reggaeton : Test 11 sur 17 : réussi
- p1_style_relance_lofi : paquet;partie1
- p1_style_relance_lofi : son;coupé;volume média 20 sur 150
- p1_style_relance_lofi : Test 12 sur 17 : réussi
- p1_export_m4a_grime : paquet;partie1
- p1_export_m4a_grime : son;coupé;volume média 20 sur 150
- p1_export_m4a_grime : Test 13 sur 17 : réussi
- p1_export_m4a_disco : paquet;partie1
- p1_export_m4a_disco : son;coupé;volume média 20 sur 150
- p1_export_m4a_disco : Test 14 sur 17 : réussi
- p1_export_m4a_uk_garage : paquet;partie1
- p1_export_m4a_uk_garage : son;coupé;volume média 20 sur 150
- p1_export_m4a_uk_garage : Test 15 sur 17 : réussi
- p1_effet_freq_shift : paquet;partie1
- p1_effet_freq_shift : son;coupé;volume média 20 sur 150
-  : bandeau 0 : la feuille ne s'ouvre pas, essai 2
-  : bandeau 0 : la feuille ne s'ouvre pas, essai 3
-  : bandeau 0 : la feuille ne s'ouvre pas, essai 4
- p1_effet_freq_shift : à l'écran : mixer, top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, help_WAV, FLAC, M*A, export_format_M*a, export_format_Wav, export_target, help_Volume visé, export_target_STREAMING, export_target_CLUB, export_target_AUTO, export_target_OFF, export_target_hint, export_fade_None, export_fade_Short, export_fade_Long (+27)
- p1_effet_freq_shift : indice;capture=captures/echec-p1_effet_freq_shift.jpg;tags=captures/echec-p1_effet_freq_shift-tags.txt
- p1_effet_freq_shift : Test 16 sur 17 : raté
- p1_partie_retirer : paquet;partie1
- p1_partie_retirer : son;coupé;volume média 20 sur 150
- p1_partie_retirer : Test 17 sur 17 : réussi
