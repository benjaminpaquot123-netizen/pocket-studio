# BenStudio Test : scénarios

Son : coupé

- Version : 0.22.1 (1)
- Commit : 8fbe69a50
- Appareil : Xiaomi 2611FPNFAG
- Android : 17 (API 37)
- Date : 2026-11-30 07:45

**Verdict : 13 passés, 3 échoués, 1 non mesuré** (passage de 6 min 22 s)

- Niveau moyen : 8 sur 9
- Niveau débutant : 3 sur 3
- Niveau pro : 2 sur 3
- Niveau mesure : 0 sur 2 (1 non mesuré)

| Scénario | Niveau | Résultat | Durée | Ce qu'il a lu |
|---|---|---|---|---|
| Partie 1 : exporter 3 fois en jouant, le même acid | moyen | ❌ échoué | 124 s | trois exports en jouant, trois fichiers différents : durées 306.13, 19.56, 18.90 s, crêtes -1.99, -1.83, -1.79 dBTP |
| Partie 1 : ↶ et ↷ ensemble, en haut et sous le pouce | débutant | ✅ passé | 2 s | ↶ et ↷ ensemble : thumb_undo + thumb_redo |
| Partie 1 : un ↶/↷ grisé n'est jamais touché | débutant | ✅ passé | 2 s | ↶ et ↷ touchés seulement actifs (thumb_undo, thumb_redo) ; ↷ grisé après « Rétablir », pas touché |
| Partie 1 : la phrase LUFS dit « Drop » | pro | ✅ passé | 6 s | « Drop : −9,7 LUFS au lieu de −7,5 : plus fort, le son s'écraserait. Le master s'arrête avant d'écraser les coups : le morceau garde son punch, un peu moins fort que la cible. » |
| Partie 1 : le compteur du Live à l'arrêt | débutant | ✅ passé | 0 s | compteur à l'arrêt : « ■ Arrêté » |
| Partie 1 : les noms du Live d'une seule taille | moyen | ✅ passé | 0 s | 3 noms du Live, une seule taille (12.46 sp) |
| Partie 1 : l'en-tête de Sons | moyen | ✅ passé | 2 s | Sons : son propre en-tête, sans la ligne du projet |
| Partie 1 : les noms des courbes de la Structure | pro | ✅ passé | 1 s | 5 courbes, aucune ne répète le nom d'une piste |
| Partie 1 : les lumières de lecture fluides | mesure | ❌ échoué | 33 s | images lentes : structure 7 % (598 images), sons 54 % (476 images), mix 73 % (386 images), live 100 % (594 images), projets 9 % (114 images) ; mémoire 546 Mo ; structure 7 %, sons 54 %, mix 73 %, live 100 %, projets 9 % |
| Partie 1 : le chemin de la latence | mesure | ⚪ non mesuré (son coupé) | 0 s | son coupé : remonte le volume pour mesurer la latence (volume média 20 sur 150) |
| Partie 1 : reggaeton après une relance | moyen | 🟠 passé, à surveiller | 23 s | studio relancé ; lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 57 % (lissée, pour info ; pire 66 %), pire bloc vrai 112 %, plus long écart 2,5 blocs (≈ 9,8 ms ; tampon 2 blocs de 4,0 ms), niveau -9.9 LUFS, alertes : aucune ; batterie 26.0 °C, bridage aucun, marge 0.35 ; pire bloc vrai 112 %, plus long écart 2,5 blocs (≈ 9,8 ms ; tampon 2 blocs de 4,0 ms) |
| Partie 1 : lofi après une relance | moyen | 🟠 passé, à surveiller | 29 s | studio relancé ; lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 47 % (lissée, pour info ; pire 60 %), pire bloc vrai 104 %, plus long écart 2,9 blocs (≈ 11,5 ms ; tampon 2 blocs de 4,0 ms), niveau -14.8 LUFS, alertes : aucune ; batterie 26.0 °C, bridage aucun, marge 0.37 ; pire bloc vrai 104 %, plus long écart 2,9 blocs (≈ 11,5 ms ; tampon 2 blocs de 4,0 ms) |
| Partie 1 : un morceau grime en M4A | moyen | 🟠 passé, à surveiller | 23 s | lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 40 % (lissée, pour info ; pire 48 %), pire bloc vrai 82 %, plus long écart 3,0 blocs (≈ 12,1 ms ; tampon 2 blocs de 4,0 ms), niveau -11.8 LUFS, alertes : aucune ; batterie 26.0 °C, bridage aucun, marge 0.38 ; M4A de 516 Ko en 5.04 s : relu, durée 16.41 s (attendue 16.34 s), crête -1.90 dBTP ; pire bloc vrai 82 %, plus long écart 3,0 blocs (≈ 12,1 ms ; tampon 2 blocs de 4,0 ms) |
| Partie 1 : un morceau disco en M4A | moyen | 🟠 passé, à surveiller | 29 s | lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 55 % (lissée, pour info ; pire 65 %), pire bloc vrai 120 %, plus long écart 3,2 blocs (≈ 12,9 ms ; tampon 2 blocs de 4,0 ms), niveau -12.4 LUFS, alertes : aucune ; batterie 26.7 °C, bridage aucun, marge 0.38 ; M4A de 624 Ko en 6.10 s : relu, durée 19.82 s (attendue 19.77 s), crête -1.52 dBTP ; pire bloc vrai 120 %, plus long écart 3,2 blocs (≈ 12,9 ms ; tampon 2 blocs de 4,0 ms) |
| Partie 1 : un morceau uk garage en M4A | moyen | 🟠 passé, à surveiller | 73 s | lecture par guide_option_drop : 9 s (en lecture 9 s), 0 décrochage(s), charge moyenne 46 % (lissée, pour info ; pire 58 %), pire bloc vrai 86 %, plus long écart 3,0 blocs (≈ 12,0 ms ; tampon 2 blocs de 4,0 ms), niveau -10.7 LUFS, alertes : aucune ; batterie 26.7 °C, bridage aucun, marge 0.38 ; M4A de 6175 Ko en 41.48 s : relu, durée 196.42 s (attendue 196.36 s), crête -1.22 dBTP ; pire bloc vrai 86 %, plus long écart 3,0 blocs (≈ 12,0 ms ; tampon 2 blocs de 4,0 ms) |
| Partie 1 : l'effet freq shift sur une piste | pro | ❌ échoué | 27 s | nothing tagged strip_sheet after 15000 ms |
| Partie 1 : retirer une partie puis annuler | moyen | ✅ passé | 2 s | 27 parties, puis 26, enregistré, puis 27 après « Annuler » |

## Mesures
- Partie 1 : exporter 3 fois en jouant, le même acid : ecart s 287.23, ecart db 0.20
- Partie 1 : ↶ et ↷ ensemble, en haut et sous le pouce : annuler thumb_undo
- Partie 1 : un ↶/↷ grisé n'est jamais touché : annuler thumb_undo, retablir thumb_redo, retablir grise apres true
- Partie 1 : la phrase LUFS dit « Drop » : phrase Drop : −9,7 LUFS au lieu de −7,5 : plus fort, le son s'écraserait. Le master s'arrête avant d'écraser les coups : le morceau garde son punch, un peu moins fort que la cible., cible drop true
- Partie 1 : le compteur du Live à l'arrêt : compteur ■ Arrêté
- Partie 1 : les noms du Live d'une seule taille : noms 3, min sp 12.46, max sp 12.50
- Partie 1 : l'en-tête de Sons : ligne projet false
- Partie 1 : les noms des courbes de la Structure : pistes 3, courbes 5, doublons 0
- Partie 1 : retirer une partie puis annuler : parties avant 27, parties apres 26

## Indices
- Partie 1 : exporter 3 fois en jouant, le même acid : capture captures/echec-p1_export_lecture_3x.jpg, tags captures/echec-p1_export_lecture_3x-tags.txt
- Partie 1 : les lumières de lecture fluides : seuil dépassé : structure 7 %, sons 54 %, mix 73 %, live 100 %, projets 9 % ; capture captures/echec-p1_lumieres_images.jpg, tags captures/echec-p1_lumieres_images-tags.txt
- Partie 1 : l'effet freq shift sur une piste : capture captures/echec-p1_effet_freq_shift.jpg, tags captures/echec-p1_effet_freq_shift-tags.txt
