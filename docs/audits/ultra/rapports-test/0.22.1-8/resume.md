# BenStudio Test : scénarios

Son : allumé

- Version : 0.22.1 (1)
- Commit : 8fbe69a50
- Appareil : Xiaomi 2611FPNFAG
- Android : 17 (API 37)
- Date : 2026-11-30 08:54

**Verdict : 5 passés, 0 échoué** (passage de 2 min 55 s)

- Niveau curieux : 1 sur 1
- Niveau débutant motivé : 1 sur 1
- Niveau moyen : 1 sur 1
- Niveau confirmé : 1 sur 1
- Niveau pro : 1 sur 1

| Scénario | Niveau | Résultat | Durée | Ce qu'il a lu |
|---|---|---|---|---|
| Curieux : ouvrir l'aide puis revenir | curieux | ✅ passé | 1 s | page d'aide ouverte depuis « Plus », refermée par « retour » |
| Débutant motivé : jouer le Live et lire son compteur | débutant motivé | ✅ passé | 0 s | compteur « 1.1 mesure » en jouant, « ■ Arrêté » à l'arrêt |
| Moyen : une vidéo 9:16 d'un morceau house | moyen | 🟠 passé, à surveiller | 59 s | lecture par guide_option_drop : 10 s (en lecture 10 s), 0 décrochage(s), charge moyenne 50 % (lissée, pour info ; pire 59 %), pire bloc vrai 121 %, plus long écart 3,6 blocs (≈ 14,3 ms ; tampon 2 blocs de 4,0 ms), niveau -10.1 LUFS, alertes : aucune ; batterie 30.7 °C, bridage aucun, marge 0.49 ; Vidéo 9:16 de 4170 Ko en 39.57 s : relu, durée 30.06 s (attendue 30.00 s), crête -1.38 dBTP, image 720 x 1280 ; pire bloc vrai 121 %, plus long écart 3,6 blocs (≈ 14,3 ms ; tampon 2 blocs de 4,0 ms) |
| Confirmé : une montée avant le Drop, puis annuler | confirmé | ✅ passé | 2 s | courbe de montée : 0 points, puis 3, enregistrée, 19 parties avant et après, puis 0 après « Annuler » |
| Pro : exporter les pistes séparées | pro | ✅ passé | 111 s | 8 pistes exportées, même longueur (écart 0.00 s) |

## Mesures
- Curieux : ouvrir l'aide puis revenir : aide fermee true
- Débutant motivé : jouer le Live et lire son compteur : en jeu 1.1 mesure, arrete ■ Arrêté
- Confirmé : une montée avant le Drop, puis annuler : montee avant 0, montee apres 3, parties 19
- Pro : exporter les pistes séparées : fichiers 8, ecart s 0.00
