# BenStudio Test : tout tester

**Retest : 22 étapes**

- Version : 0.22.1 (18)
- Commit : b33050142
- Appareil : Xiaomi 2611FPNFAG
- Android : 17 (API 37)
- Date : 2026-12-04 15:18

**Verdict : 11 réussies, 12 ratées, 0 plantage**

**Feux : 9 verts, 0 orange, 12 rouges, 2 non concluantes**

| Étape | Feu | Résultat | Durée | Ce qu'il a vu |
|---|---|---|---|---|
| Ouverture du studio | 🟢 vert | ✅ réussie | 12 s | premier lancement (« Plus tard »), studio ouvert en Mode simple |
| Correctif SON-1 : jouer et arrêter dix fois | 🔴 rouge (« repetition:jouer » : plus long écart 3,0 blocs (≈ 12,1 ms ; tampon 2 blocs de 4,0 ms) [écran : track_bar,sons_Rythme,sons_Acide,sons_Audio,sons_Remix,track_bar_more,track_bar_more_icon,part_header]) | ❌ ratée | 9 s | « repetition:jouer » : plus long écart 3,0 blocs (≈ 12,1 ms ; tampon 2 blocs de 4,0 ms) [écran : track_bar,sons_Rythme,sons_Acide,sons_Audio,sons_Remix,track_bar_more,track_bar_more_icon,part_header] |
| Correctif SON-3 : le tampon revient après un style lourd | 🔴 rouge (« style:phonk » : pire bloc vrai 118 %, plus long écart 2,7 blocs (≈ 10,9 ms ; tampon 2 blocs de 4,0 ms) [écran : timeline_screen,timeline_tools_bar,structure_timeline,structure_parts,timeline_follow,timeline_loop,timeline_expand,timeline_ruler]) | ❌ ratée | 16 s | « style:phonk » : pire bloc vrai 118 %, plus long écart 2,7 blocs (≈ 10,9 ms ; tampon 2 blocs de 4,0 ms) [écran : timeline_screen,timeline_tools_bar,structure_timeline,structure_parts,timeline_follow,timeline_loop,timeline_expand,timeline_ruler] |
| Correctif T10-CPU : phonk sans trou | 🔴 rouge (« style:phonk » : pire bloc vrai 109 %, plus long écart 3,0 blocs (≈ 11,9 ms ; tampon 2 blocs de 4,0 ms) [écran : timeline_screen,timeline_tools_bar,structure_timeline,structure_parts,timeline_follow,timeline_loop,timeline_expand,timeline_ruler]) | ❌ ratée | 15 s | « style:phonk » : pire bloc vrai 109 %, plus long écart 3,0 blocs (≈ 11,9 ms ; tampon 2 blocs de 4,0 ms) [écran : timeline_screen,timeline_tools_bar,structure_timeline,structure_parts,timeline_follow,timeline_loop,timeline_expand,timeline_ruler] |
| Correctif T10-CPU : liquid dnb sans trou | 🔴 rouge (« style:liquid_dnb » : pire bloc vrai 103 %, plus long écart 2,6 blocs (≈ 10,6 ms ; tampon 2 blocs de 4,0 ms) [écran : timeline_screen,timeline_tools_bar,structure_timeline,structure_parts,timeline_follow,timeline_loop,timeline_expand,timeline_ruler]) | ❌ ratée | 15 s | « style:liquid_dnb » : pire bloc vrai 103 %, plus long écart 2,6 blocs (≈ 10,6 ms ; tampon 2 blocs de 4,0 ms) [écran : timeline_screen,timeline_tools_bar,structure_timeline,structure_parts,timeline_follow,timeline_loop,timeline_expand,timeline_ruler] |
| Correctif T10-CPU : reggaeton sans trou | 🔴 rouge (« style:reggaeton » : pire bloc vrai 96 %, plus long écart 3,1 blocs (≈ 12,2 ms ; tampon 2 blocs de 4,0 ms) [écran : timeline_screen,timeline_tools_bar,structure_timeline,structure_parts,timeline_follow,timeline_loop,timeline_expand,timeline_ruler]) | ❌ ratée | 23 s | « style:reggaeton » : pire bloc vrai 96 %, plus long écart 3,1 blocs (≈ 12,2 ms ; tampon 2 blocs de 4,0 ms) [écran : timeline_screen,timeline_tools_bar,structure_timeline,structure_parts,timeline_follow,timeline_loop,timeline_expand,timeline_ruler] |
| Correctif T10-CPU : industrial techno sans trou | 🔴 rouge (« style:industrial_techno » : pire bloc vrai 104 %, plus long écart 2,7 blocs (≈ 10,8 ms ; tampon 2 blocs de 4,0 ms) [écran : timeline_screen,timeline_tools_bar,structure_timeline,structure_parts,timeline_follow,timeline_loop,timeline_expand,timeline_ruler]) | ❌ ratée | 15 s | « style:industrial_techno » : pire bloc vrai 104 %, plus long écart 2,7 blocs (≈ 10,8 ms ; tampon 2 blocs de 4,0 ms) [écran : timeline_screen,timeline_tools_bar,structure_timeline,structure_parts,timeline_follow,timeline_loop,timeline_expand,timeline_ruler] |
| Correctif T10-CPU : drill sans trou | 🔴 rouge (« style:drill » : pire bloc vrai 95 %, plus long écart 3,4 blocs (≈ 13,5 ms ; tampon 2 blocs de 4,0 ms) [écran : space_rail,tab_Structure,tab_Sons,tab_Mix,timeline_screen,timeline_tools_bar,structure_timeline,structure_parts]) | ❌ ratée | 15 s | « style:drill » : pire bloc vrai 95 %, plus long écart 3,4 blocs (≈ 13,5 ms ; tampon 2 blocs de 4,0 ms) [écran : space_rail,tab_Structure,tab_Sons,tab_Mix,timeline_screen,timeline_tools_bar,structure_timeline,structure_parts] |
| Correctif T10-CPU : deep house sans trou | 🔴 rouge (pire bloc vrai 168 %, plus long écart 3,0 blocs (≈ 12,0 ms ; tampon 2 blocs de 4,0 ms), « style:deep_house » : pire bloc vrai 168 %, plus long écart 3,0 blocs (≈ 12,0 ms ; tampon 2 blocs de 4,0 ms) [écran : timeline_screen,timeline_tools_bar,structure_timeline,structure_parts,timeline_follow,timeline_loop,timeline_expand,timeline_ruler]) | ❌ ratée | 23 s | « style:deep_house » : pire bloc vrai 168 %, plus long écart 3,0 blocs (≈ 12,0 ms ; tampon 2 blocs de 4,0 ms) [écran : timeline_screen,timeline_tools_bar,structure_timeline,structure_parts,timeline_follow,timeline_loop,timeline_expand,timeline_ruler] |
| Correctif T10-CPU : jungle sans trou | 🔴 rouge (« style:jungle » : pire bloc vrai 81 %, plus long écart 2,9 blocs (≈ 11,5 ms ; tampon 2 blocs de 4,0 ms) [écran : timeline_screen,timeline_tools_bar,structure_timeline,structure_parts,timeline_follow,timeline_loop,timeline_expand,timeline_ruler]) | ❌ ratée | 15 s | « style:jungle » : pire bloc vrai 81 %, plus long écart 2,9 blocs (≈ 11,5 ms ; tampon 2 blocs de 4,0 ms) [écran : timeline_screen,timeline_tools_bar,structure_timeline,structure_parts,timeline_follow,timeline_loop,timeline_expand,timeline_ruler] |
| Correctif T10-CPU : grime sans trou | 🔴 rouge (« style:grime » : pire bloc vrai 100 %, plus long écart 3,4 blocs (≈ 13,4 ms ; tampon 2 blocs de 4,0 ms) [écran : timeline_screen,timeline_tools_bar,structure_timeline,structure_parts,timeline_follow,timeline_loop,timeline_expand,timeline_ruler]) | ❌ ratée | 15 s | « style:grime » : pire bloc vrai 100 %, plus long écart 3,4 blocs (≈ 13,4 ms ; tampon 2 blocs de 4,0 ms) [écran : timeline_screen,timeline_tools_bar,structure_timeline,structure_parts,timeline_follow,timeline_loop,timeline_expand,timeline_ruler] |
| Correctif T10-CPU : jump up sans trou | 🔴 rouge (« style:jump_up » : pire bloc vrai 106 %, plus long écart 2,8 blocs (≈ 11,0 ms ; tampon 2 blocs de 4,0 ms) [écran : timeline_screen,timeline_tools_bar,structure_timeline,structure_parts,timeline_follow,timeline_loop,timeline_expand,timeline_ruler]) | ❌ ratée | 15 s | « style:jump_up » : pire bloc vrai 106 %, plus long écart 2,8 blocs (≈ 11,0 ms ; tampon 2 blocs de 4,0 ms) [écran : timeline_screen,timeline_tools_bar,structure_timeline,structure_parts,timeline_follow,timeline_loop,timeline_expand,timeline_ruler] |
| Correctif T10-PAD6 : le pad 6 s'entend | 🟢 vert (crêtes rang 3 : 0.846, rang 4 : 0.019, rang 5 : 0.869) | ✅ réussie | 8 s | vérifié : crêtes rang 3 : 0.846, rang 4 : 0.019, rang 5 : 0.869 |
| Correctif F131 : Retour ferme la feuille d'abord | 🔴 rouge (« tempo_sheet » est encore à l'écran [écran : tempo_sheet,help_Régler le tempo,tempo_close,tempo_minus,tempo_display,tempo_plus,tempo_range,tempo_preset_70]) | ❌ ratée | 5 s | « tempo_sheet » est encore à l'écran [écran : tempo_sheet,help_Régler le tempo,tempo_close,tempo_minus,tempo_display,tempo_plus,tempo_range,tempo_preset_70] |
| Correctif MISC-23 : pas de Recette en Simple | ⚪ non concluant (ni tab_Plus ni top_more à l'écran) | ✅ réussie | 5 s | non mesuré : ni tab_Plus ni top_more à l'écran |
| Correctif mo26 : pas de Hz ni dB en Simple | 🟢 vert (aucun de « \b(Hz|dB)\b|mes\.|Acid 303 » ; aucun de « \b(Hz|dB)\b|mes\.|Acid 303 ») | ✅ réussie | 2 s | vérifié : aucun de « \b(Hz/dB)\b/mes\./Acid 303 » ; aucun de « \b(Hz/dB)\b/mes\./Acid 303 » |
| Correctif mo9 : aucun mot anglais | 🟢 vert (aucun de « Solo on|\bMute\b|\bUndo\b|\bRedo\b » ; aucun de « Solo on|\bMute\b|\bUndo\b|\bRedo\b ») | ✅ réussie | 4 s | vérifié : aucun de « Solo on/\bMute\b/\bUndo\b/\bRedo\b » ; aucun de « Solo on/\bMute\b/\bUndo\b/\bRedo\b » |
| Correctif mo4 : « morceau », pas « projet » | 🟢 vert (projects là ; aucun de « (?i)(?<!mes )\bprojets?\b(?! \(\.zip\)| pour l) ») | ✅ réussie | 4 s | vérifié : projects là ; aucun de « (?i)(?<!mes )\bprojets?\b(?! \(\.zip\)/ pour l) » |
| Correctif mo5 : partout « Partager » | ⚪ non concluant (« top_share » introuvable (nothing tagged top_share after 3000 ms)) | ✅ réussie | 3 s | non mesuré : « top_share » introuvable (nothing tagged top_share after 3000 ms) |
| Correctif MISC-17 : jamais « tuto Facile » | 🟢 vert (help_page là ; aucun de « (?i)tuto facile ») | ✅ réussie | 2 s | vérifié : help_page là ; aucun de « (?i)tuto facile » |
| Correctif MISC-05 : fermer le choix du mode | 🟢 vert (mode_card_pro là ; mode_switch_close là ; mode_switch absent) | ✅ réussie | 2 s | vérifié : mode_card_pro là ; mode_switch_close là ; mode_switch absent |
| Correctif G-2 : reprendre en paysage | 🟢 vert (launch_continue là ; ^tab_.+ là) | ✅ réussie | 5 s | vérifié : launch_continue là ; ^tab_.+ là |
| Correctif mo11 : titre et Défi du Live | 🟢 vert (padlive_title là ; padlive_challenge_open là) | ✅ réussie | 2 s | vérifié : padlive_title là ; padlive_challenge_open là |

## Notes
- robot : « Plus tard » touché, la bienvenue reste : nouveau toucher
- ouverture : Test 1 sur 23 : réussi
- t10_fix_son_1 : paquet;tous
- t10_fix_son_1 : son;allumé;volume média 60 sur 150
- t10_fix_son_1 : à l'écran : top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, track_bar, sons_Rythme, sons_Acide, sons_Audio, sons_Remix, track_bar_more, track_bar_more_icon, part_header, part_header_title, rhythm, pad_*, kit_chip, pads_hint, fold_Pas (+24)
- t10_fix_son_1 : indice;capture=captures/echec-t10_fix_son_1.jpg;tags=captures/echec-t10_fix_son_1-tags.txt
- t10_fix_son_1 : Test 2 sur 23 : raté
- t10_fix_son_3 : remise après un échec : studio rouvert
- t10_fix_son_3 : paquet;tous
- t10_fix_son_3 : son;allumé;volume média 50 sur 150
- t10_fix_son_3 : à l'écran : top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, timeline_screen, timeline_tools_bar, structure_timeline, structure_parts, timeline_follow, timeline_loop, timeline_expand, timeline_ruler, timeline_grid, timeline_header_drums, timeline_name_drums, timeline_mute_drums, timeline_solo_drums, timeline_header_inst:* (+28)
- t10_fix_son_3 : indice;capture=captures/echec-t10_fix_son_3.jpg;tags=captures/echec-t10_fix_son_3-tags.txt
- t10_fix_son_3 : Test 3 sur 23 : raté
- t10_fix_t10_cpu_phonk : remise après un échec : studio rouvert
- t10_fix_t10_cpu_phonk : paquet;tous
- t10_fix_t10_cpu_phonk : son;allumé;volume média 30 sur 150
- t10_fix_t10_cpu_phonk : à l'écran : top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, timeline_screen, timeline_tools_bar, structure_timeline, structure_parts, timeline_follow, timeline_loop, timeline_expand, timeline_ruler, timeline_grid, timeline_header_drums, timeline_name_drums, timeline_mute_drums, timeline_solo_drums, timeline_header_inst:* (+28)
- t10_fix_t10_cpu_phonk : indice;capture=captures/echec-t10_fix_t10_cpu_phonk.jpg;tags=captures/echec-t10_fix_t10_cpu_phonk-tags.txt
- t10_fix_t10_cpu_phonk : Test 4 sur 23 : raté
- t10_fix_t10_cpu_liquid_dnb : remise après un échec : studio rouvert
- t10_fix_t10_cpu_liquid_dnb : paquet;tous
- t10_fix_t10_cpu_liquid_dnb : son;allumé;volume média 30 sur 150
- t10_fix_t10_cpu_liquid_dnb : à l'écran : top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, timeline_screen, timeline_tools_bar, structure_timeline, structure_parts, timeline_follow, timeline_loop, timeline_expand, timeline_ruler, timeline_grid, timeline_header_drums, timeline_name_drums, timeline_mute_drums, timeline_solo_drums, timeline_lane_* (+28)
- t10_fix_t10_cpu_liquid_dnb : indice;capture=captures/echec-t10_fix_t10_cpu_liquid_dnb.jpg;tags=captures/echec-t10_fix_t10_cpu_liquid_dnb-tags.txt
- t10_fix_t10_cpu_liquid_dnb : Test 5 sur 23 : raté
- t10_fix_t10_cpu_reggaeton : remise après un échec : studio rouvert
- t10_fix_t10_cpu_reggaeton : paquet;tous
- t10_fix_t10_cpu_reggaeton : son;allumé;volume média 30 sur 150
- t10_fix_t10_cpu_reggaeton : à l'écran : top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, timeline_screen, timeline_tools_bar, structure_timeline, structure_parts, timeline_follow, timeline_loop, timeline_expand, timeline_ruler, timeline_grid, timeline_header_drums, timeline_name_drums, timeline_mute_drums, timeline_solo_drums, timeline_header_inst:* (+27)
- t10_fix_t10_cpu_reggaeton : indice;capture=captures/echec-t10_fix_t10_cpu_reggaeton.jpg;tags=captures/echec-t10_fix_t10_cpu_reggaeton-tags.txt
- t10_fix_t10_cpu_reggaeton : Test 6 sur 23 : raté
- t10_fix_t10_cpu_industrial_techno : remise après un échec : studio rouvert
- t10_fix_t10_cpu_industrial_techno : paquet;tous
- t10_fix_t10_cpu_industrial_techno : son;allumé;volume média 30 sur 150
- t10_fix_t10_cpu_industrial_techno : à l'écran : top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, timeline_screen, timeline_tools_bar, structure_timeline, structure_parts, timeline_follow, timeline_loop, timeline_expand, timeline_ruler, timeline_grid, timeline_header_drums, timeline_name_drums, timeline_mute_drums, timeline_solo_drums, timeline_lane_* (+27)
- t10_fix_t10_cpu_industrial_techno : indice;capture=captures/echec-t10_fix_t10_cpu_industrial_techno.jpg;tags=captures/echec-t10_fix_t10_cpu_industrial_techno-tags.txt
- t10_fix_t10_cpu_industrial_techno : Test 7 sur 23 : raté
- t10_fix_t10_cpu_drill : remise après un échec : studio rouvert
- t10_fix_t10_cpu_drill : paquet;tous
- t10_fix_t10_cpu_drill : son;allumé;volume média 30 sur 150
- t10_fix_t10_cpu_drill : à l'écran : space_rail, tab_Structure, tab_Mix, top_projects, top_mode, top_song, tab_Sons, timeline_screen, timeline_tools_bar, structure_timeline, structure_parts, timeline_follow, timeline_loop, timeline_lanes, timeline_height, timeline_zoom_in, timeline_zoom_out, timeline_fit, timeline_help, timeline_expand (+26)
- t10_fix_t10_cpu_drill : indice;capture=captures/echec-t10_fix_t10_cpu_drill.jpg;tags=captures/echec-t10_fix_t10_cpu_drill-tags.txt
- t10_fix_t10_cpu_drill : Test 8 sur 23 : raté
- t10_fix_t10_cpu_deep_house : remise après un échec : studio rouvert
- t10_fix_t10_cpu_deep_house : paquet;tous
- t10_fix_t10_cpu_deep_house : son;allumé;volume média 30 sur 150
- t10_fix_t10_cpu_deep_house : seuil;pire bloc vrai 168 % lu contre 150 % au plus
- t10_fix_t10_cpu_deep_house : à l'écran : top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, timeline_screen, timeline_tools_bar, structure_timeline, structure_parts, timeline_follow, timeline_loop, timeline_expand, timeline_ruler, timeline_grid, timeline_header_drums, timeline_name_drums, timeline_mute_drums, timeline_solo_drums, timeline_lane_* (+28)
- t10_fix_t10_cpu_deep_house : indice;capture=captures/echec-t10_fix_t10_cpu_deep_house.jpg;tags=captures/echec-t10_fix_t10_cpu_deep_house-tags.txt
- t10_fix_t10_cpu_deep_house : Test 9 sur 23 : raté
- t10_fix_t10_cpu_jungle : remise après un échec : studio rouvert
- t10_fix_t10_cpu_jungle : paquet;tous
- t10_fix_t10_cpu_jungle : son;allumé;volume média 30 sur 150
- t10_fix_t10_cpu_jungle : à l'écran : top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, timeline_screen, timeline_tools_bar, structure_timeline, structure_parts, timeline_follow, timeline_loop, timeline_expand, timeline_ruler, timeline_grid, timeline_header_drums, timeline_name_drums, timeline_mute_drums, timeline_solo_drums, timeline_lane_* (+27)
- t10_fix_t10_cpu_jungle : indice;capture=captures/echec-t10_fix_t10_cpu_jungle.jpg;tags=captures/echec-t10_fix_t10_cpu_jungle-tags.txt
- t10_fix_t10_cpu_jungle : Test 10 sur 23 : raté
- t10_fix_t10_cpu_grime : remise après un échec : studio rouvert
- t10_fix_t10_cpu_grime : paquet;tous
- t10_fix_t10_cpu_grime : son;allumé;volume média 30 sur 150
- t10_fix_t10_cpu_grime : à l'écran : top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, timeline_screen, timeline_tools_bar, structure_timeline, structure_parts, timeline_follow, timeline_loop, timeline_expand, timeline_ruler, timeline_grid, timeline_header_drums, timeline_name_drums, timeline_mute_drums, timeline_solo_drums, timeline_header_inst:* (+27)
- t10_fix_t10_cpu_grime : indice;capture=captures/echec-t10_fix_t10_cpu_grime.jpg;tags=captures/echec-t10_fix_t10_cpu_grime-tags.txt
- t10_fix_t10_cpu_grime : Test 11 sur 23 : raté
- t10_fix_t10_cpu_jump_up : remise après un échec : studio rouvert
- t10_fix_t10_cpu_jump_up : paquet;tous
- t10_fix_t10_cpu_jump_up : son;coupé;volume média 20 sur 150
- t10_fix_t10_cpu_jump_up : à l'écran : top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, timeline_screen, timeline_tools_bar, structure_timeline, structure_parts, timeline_follow, timeline_loop, timeline_expand, timeline_ruler, timeline_grid, timeline_header_drums, timeline_name_drums, timeline_mute_drums, timeline_solo_drums, timeline_lane_* (+27)
- t10_fix_t10_cpu_jump_up : indice;capture=captures/echec-t10_fix_t10_cpu_jump_up.jpg;tags=captures/echec-t10_fix_t10_cpu_jump_up-tags.txt
- t10_fix_t10_cpu_jump_up : Test 12 sur 23 : raté
- t10_fix_t10_pad6 : remise après un échec : studio rouvert
- t10_fix_t10_pad6 : paquet;tous
- t10_fix_t10_pad6 : son;coupé;volume média 20 sur 150
- t10_fix_t10_pad6 : Test 13 sur 23 : réussi
- t10_fix_f131 : paquet;tous
- t10_fix_f131 : son;coupé;volume média 20 sur 150
- t10_fix_f131 : à l'écran : top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, timeline_screen, timeline_tools_bar, structure_timeline, structure_parts, timeline_follow, timeline_loop, timeline_expand, timeline_ruler, timeline_grid, timeline_header_drums, timeline_name_drums, timeline_mute_drums, timeline_solo_drums, timeline_lane_* (+28)
- t10_fix_f131 : indice;capture=captures/echec-t10_fix_f131.jpg;tags=captures/echec-t10_fix_f131-tags.txt
- t10_fix_f131 : Test 14 sur 23 : raté
- t10_fix_misc_23 : remise après un échec : studio rouvert
- t10_fix_misc_23 : paquet;tous
- t10_fix_misc_23 : son;coupé;volume média 20 sur 150
- t10_fix_misc_23 : non_mesure;ni tab_Plus ni top_more à l'écran
- t10_fix_misc_23 : Test 15 sur 23 : réussi
- t10_fix_mo26 : paquet;tous
- t10_fix_mo26 : son;coupé;volume média 20 sur 150
- t10_fix_mo26 : Test 16 sur 23 : réussi
- t10_fix_mo9 : paquet;tous
- t10_fix_mo9 : son;coupé;volume média 20 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- t10_fix_mo9 : Test 17 sur 23 : réussi
- t10_fix_mo4 : paquet;tous
- t10_fix_mo4 : son;coupé;volume média 20 sur 150
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
-  : retour en haut du Mix (la carte d'export peut couvrir les pistes)
- t10_fix_mo4 : Test 18 sur 23 : réussi
- t10_fix_mo5 : paquet;tous
- t10_fix_mo5 : son;coupé;volume média 20 sur 150
- t10_fix_mo5 : non_mesure;« top_share » introuvable (nothing tagged top_share after 3000 ms)
- t10_fix_mo5 : Test 19 sur 23 : réussi
- t10_fix_misc_17 : paquet;tous
- t10_fix_misc_17 : son;coupé;volume média 20 sur 150
- t10_fix_misc_17 : Test 20 sur 23 : réussi
- t10_fix_misc_05 : paquet;tous
- t10_fix_misc_05 : son;coupé;volume média 20 sur 150
- t10_fix_misc_05 : Test 21 sur 23 : réussi
- t10_fix_g_2 : paquet;tous
- t10_fix_g_2 : son;coupé;volume média 20 sur 150
- t10_fix_g_2 : Test 22 sur 23 : réussi
- t10_fix_mo11 : paquet;tous
- t10_fix_mo11 : son;coupé;volume média 20 sur 150
- t10_fix_mo11 : Test 23 sur 23 : réussi
