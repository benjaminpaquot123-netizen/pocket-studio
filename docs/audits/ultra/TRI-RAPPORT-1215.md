# Tri du rapport BenStudio Test v34 (2026-12-15)

## Debrief pour Benjamin (6 lignes)
1. Ton téléphone a joué 159 tests sur 160 : 82 bons, le reste se partage entre vrais défauts et ratés du robot.
2. Les 3 « plantages » n'en sont pas : l'appli a été fermée à la main (balayée), le robot l'a mal compté.
3. Le vrai souci du jour : la fenêtre « Mode de ce morceau » ne se ferme pas avec Retour et reste collée, même sur l'accueil ; elle a gâché une quinzaine de tests derrière elle.
4. Deuxième souci : certains écrans (Mix, Structure, Sons, Live) dessinent leurs images trop lentement, ça peut saccader.
5. Troisième : sur les styles drum & bass les plus chargés, le son a encore 1 ou 2 petits accrocs.
6. Le reste, c'est surtout le robot qui cherche des boutons qui ont changé de nom : on le remet à jour.

Base : rapport 0.22.34 (34), commit debdd395, téléphone Xiaomi Android 17, 159/160 joués. Code lu : intégration 0fdbdf9c3.
`A` = `app/src/main/java/com/pocketstudio/app`, `T` = `app/src/test/java/com/pocketstudio/app`, `B` = `app/src/benTest/java/com/pocketstudio/bentest`.

Compteur : 1 grave, 3 importants neufs en 4 lots (MODE 2, ECRANS-LENTS 4, MOTEUR 3, ROBOT 9) ; 4 notes pour les lots robot ouverts ; 3 mineurs.
Ce qui n'est pas vert : la fiche MODE attend l'entrée de cymbale-v2 (AppRoot.kt) et ecrans-1214-v2 (ModeChoice.kt) ;
la part Mix des écrans lents attend ecrans-1214-v2 (Console.kt, SimpleMix.kt).

---

## Classement de chaque défaut

| # | Défaut (test du rapport) | Gravité | Zone, fichiers | Couvert ? |
|---|---|---|---|---|
| D1 | Retour ne ferme pas « Mode de ce morceau » (t10_moyen_mode_ferme) | grave | `A/ui/ModeChoice.kt` l.358-380, `A/ui/AppRoot.kt` l.2017-2022 | neuf → MODE (attend) |
| D2 | La même fenêtre reste par-dessus l'accueil après avoir quitté le studio ; ~15 tests suivants « touché sous une autre fenêtre » (charges neurofunk, hard techno, jungle, reggaeton ; paysage_retour, partage_jouer, retour_chaine, jouer_arreter_20/50, reprise_accueil, tuto_simple…) | grave | `A/ui/AppRoot.kt` l.2017 (`modeSwitchOpen` rememberSaveable au niveau racine) | neuf → MODE (attend) |
| D3 | Images lentes : Structure 41-84 %, Sons 50-52 %, Live 39-51 %, Projets 3-20 % (témoin 1 %) ; mémoire 743 Mo | important | `A/session/SessionScreen.kt`, `A/session/TimelineScreen.kt`, `A/library/SoundShelfBrowser.kt`, `A/live/LiveScreen.kt`, `A/projects/ProjectsScreen.kt` | neuf → ECRANS-LENTS |
| D4 | Images lentes Mix 87-91 % | important | `A/mixer/Console.kt`, `A/mixer/SimpleMix.kt` (pris par ecrans-1214-v2) | neuf → après ecrans-1214-v2 |
| D5 | Décrochages : DnB chaud 1, Jump up chaud 2 (pire bloc 119-137 %), phonk « se remet d'aplomb » 1, t10_fix_son_3 1 ; pire bloc > 100 % sur plusieurs styles froids | important | `engine/src/main/cpp/core/**` | neuf (son-styles-1214-v2 ne touche que les recettes) → MOTEUR |
| D6 | Flux « partagé, sans MMAP » sur tous les tests, alors que MOTEUR-1 demande d'abord l'exclusif + faible latence ; aucune raison lisible dans le rapport | important | `engine/src/main/cpp/android/AudioHost.cpp` | neuf → MOTEUR |
| D7 | Tempo doublé (tempo_haut, tempo_haut_lecture) : « le tempo ne monte pas : 174 bpm » | à confirmer | `B/Epreuves.kt` l.336, `B/Scenarios.kt` l.755-782 ; `A/ui/TempoSheet.kt` l.180 | neuf → ROBOT |
| D8 | `top_tempo_plus` introuvable (motive_tempo_plus, moyen_tempo_jouer) alors qu'il existe (`A/ui/PlayStrip.kt` l.217) | robot probable | `B/ScenariosTour10.kt` l.492, l.502 | neuf → ROBOT |
| D9 | `part_play_0`/`part_open_0` introuvables (cs_5, c5_mesure, c11, te2, changer_partie_10) : la Structure montre `song_section_*` | robot probable | `B/Scenarios.kt` l.1909-1915 ; `A/session/SessionScreen.kt` l.945-960, l.1050-1058 | neuf → ROBOT |
| D10 | « Les bouts d'une partie sont groupés » (v16_fix_c4) : aucun `song_section_open_` sur la ligne du temps | à confirmer | `B/Scenarios*.kt` ; `A/session/TimelineScreen.kt` | neuf → ROBOT |
| D11 | « Ligne du temps » reste sur « Parties » quand le morceau est vide (p_g2, p_g10) | robot probable (onglet grisé voulu) | `B/Scenarios*.kt` | neuf → ROBOT |
| D12 | Tuto : « Simple ou Pro ? » (`mode_step`) au lieu du choix du tuto (curieux_tuto_choix, motive_tuto_retour) | robot (étape voulue) | `B/ScenariosTour10.kt` | neuf → ROBOT |
| D13 | Mes projets puis Retour reste sur l'accueil (motive_projets_retour) ; dupliquer le morceau : `projects` jamais vu | à confirmer | `B/ScenariosTour10.kt`, `B/Scenarios.kt` ; `A/projects/ProjectsScreen.kt` l.404 | neuf → ROBOT |
| D14 | Pad Live : `padlive` encore à l'écran après `padlive_back` (mo11) ; padlive_retour | à confirmer | `B/ScenariosTour10.kt` l.465 | neuf → ROBOT |
| D15 | `tool_Aide` introuvable (curieux_aide) | robot probable | `B/ScenariosTour10.kt` l.482 | neuf → ROBOT |
| N1 | « Plantages » Reggaeton, ×2, Endurance, écran éteint = « SwipeUpClean » (appli balayée à la main) comptés « vrais bugs » | robot | `B/Rapport.kt` | note pour robot-r1-v2 |
| N2 | Le robot ne referme pas une fenêtre restée ouverte : un échec en entraîne 15 | robot | `B/Reprise.kt`, `B/InAppDriver.kt` | note pour robot-r2-v2 |
| N3 | Export vidéo avec son / 9:16 : `video_create` jamais vu en 30 s | à confirmer | `B/ToutTester.kt` l.212 ; `A/export/video/VideoSheet.kt` l.204 | note pour robot-r4a-v2, rejouer ensuite |
| N4 | Grande police et tablette non concluantes | robot | réglage du téléphone | à refaire, pas de lot |
| m1 | En Simple, TalkBack dit « Son de Acid 303 » sur le Mix (mo26) | mineur | `A/ui/MuteSolo.kt` l.86, `project-model/.../DefaultNames.kt` | pas de lot |
| m2 | « thumb_share » sous une autre fenêtre | mineur (suite de D2) | — | réglé par MODE |
| m3 | 26 feux orange (pire bloc 87-99 %, sans décrochage) | mineur | — | suit MOTEUR |

Rien de ce rapport n'est dans `TRI-RETOURS-1214.md` (ses fiches A-D : acid, mix, choix du mode au démarrage, remix, tuto techno, son des styles).

---

## Fiche MODE : fenêtre « Mode de ce morceau », 2 défauts (attend cymbale-v2 et ecrans-1214-v2)
Exception assumée au minimum de 4 : un seul écran, grave, qui bloque la recette.
Rôle : correcteur. Branche : `eq/tour-9-mode-1215` depuis l'intégration, une fois AppRoot.kt et ModeChoice.kt libres.
Lis CLAUDE.md, `docs/audits/ultra/EN-COURS.md`, cette fiche. Rouge puis vert (commit « rouge: », puis « vert: »).
- D1 « Dans le studio, je touche la puce du mode, puis Retour : la fenêtre « Mode de ce morceau » se ferme,
  je reste dans le studio. » `A/ui/ModeChoice.kt` l.358-380 (`ModeSwitchDialog`, `ScaledDialog onDismissRequest`).
  Rouge : `T/ui/ModeSwitchBackClosesTest#backClosesTheModeSheet`.
- D2 « Si je quitte le studio (accueil, Mes projets) pendant que la fenêtre est ouverte, elle ne me suit pas :
  l'accueil est libre, chaque bouton répond. » `A/ui/AppRoot.kt` l.2017-2022 (`modeSwitchOpen`, rememberSaveable
  à la racine : le remettre à faux en quittant le studio, et ne pas la montrer hors studio).
  Rouge : `T/ui/ModeSwitchBackClosesTest#theSheetNeverOutlivesTheStudio`.
Fichiers permis : ces deux fichiers, le test neuf. Interdits : `B/**`, `A/tuto/**`, `A/remix/**`, `A/mixer/**`, `A/acid/**`.
Fin : tests ciblés, `scripts/bench/garde-transverse.sh`, `scripts/bench/pre-vol.sh tour-9 mode-1215`,
capture Roborazzi du studio après Retour (écran entier, sans pastille REC), relecture neuve.
Pas de ligne dans docs/DECISIONS.md. Un seul message : « fini <sha> » ou « bloqué : … ».

## Fiche ECRANS-LENTS : images lentes, 4 écrans (mesure d'abord)
Rôle : correcteur avec mesure. Branche : `eq/tour-9-ecrans-lents-1215`. Une discussion neuve.
Lis CLAUDE.md, `docs/audits/ultra/EN-COURS.md`, cette fiche. Diagnostic mesuré avant toute correction.
Défauts (rapport v34, « Images lentes par écran, avec un écran témoin » : témoin 1 %) :
- E1 « Sur la Structure (ligne du temps et parties), pendant la lecture, l'écran reste fluide. »
  `A/session/SessionScreen.kt`, `A/session/TimelineScreen.kt` (41-84 % d'images lentes).
- E2 « La bibliothèque de sons défile sans à-coup. » `A/library/SoundShelfBrowser.kt` (50-52 %).
- E3 « Le Live reste fluide pendant que je joue. » `A/live/LiveScreen.kt` (39-51 %).
- E4 « Mes projets s'affiche sans à-coup. » `A/projects/ProjectsScreen.kt` (jusqu'à 20 %).
Rouge : un test par écran qui compte les recompositions pendant 4 s de lecture simulée
(`T/perf/FrameBudget1215Test#structure|sounds|live|projects`, seuil écrit d'après la mesure du témoin).
Piste à vérifier d'abord : état lu trop haut (position de lecture lue par tout l'écran au lieu d'un seul nœud).
Fichiers permis : ces 5 fichiers, le test neuf. Interdits : `A/mixer/**` (pris), `A/ui/AppRoot.kt`, `A/ui/ModeChoice.kt`,
`A/remix/**`, `B/**`. Le Mix (87-91 %) : bloqué jusqu'à l'entrée de ecrans-1214-v2, le noter dans le « fini ».
Fin : tests ciblés, garde transverse, `scripts/bench/pre-vol.sh tour-9 ecrans-lents-1215`, captures des 4 écrans
inchangées (Roborazzi), relecture neuve. Pas de ligne dans docs/DECISIONS.md. Un seul message.

## Fiche MOTEUR : charge des styles lourds et flux exclusif, 3 défauts
Rôle : correcteur avec banc. Branche : `eq/tour-9-moteur-1215`. Une discussion neuve.
Lis CLAUDE.md, `docs/audits/ultra/EN-COURS.md`, cette fiche. Mesure avant correction (`scripts/live-bench.sh`).
- M1 « Drum & bass et jump up, joués à chaud, ne décrochent jamais : pire bloc sous 100 %. » (1 et 2 décrochages,
  pire bloc 119-137 %.) `engine/src/main/cpp/core/**`. Rouge : host-test de charge sur ces deux styles.
- M2 « Après un style lourd (phonk), le son repart sans accroc. » Même zone. Rouge : host-test enchaînement.
- M3 « Quand le téléphone refuse l'exclusif, le rapport dit pourquoi ; quand il l'accepte, le flux est exclusif. »
  Le v34 dit « partagé, sans MMAP » partout. `engine/src/main/cpp/android/AudioHost.cpp` (ouverture du flux).
  Rouge : test de l'ordre des demandes et de la raison écrite.
Règles du thread audio (CLAUDE.md) : aucune allocation, aucun verrou, aucun log dans le callback. Rendu identique.
Fichiers permis : `engine/src/main/cpp/**`, `engine/host-tests/**`. Interdits : `project-model/**` (StyleRecipes pris),
`app/**`, `B/**`. Fin : `./scripts/host-tests.sh`, `scripts/live-bench.sh` sur dnb, jump up, phonk ; un MP3 avant-après
par style (40 s, 1 s, 40 s) en Artifact privé, url dans le « fini » ; `scripts/bench/pre-vol.sh tour-9 moteur-1215` ;
relecture neuve. Pas de ligne dans docs/DECISIONS.md. Un seul message.

## Fiche ROBOT : oracles et repères des scénarios, 9 défauts
Rôle : correcteur du robot (n'écrit pas dans `app/src/main`). Branche : `eq/tour-9-robot-oracles-1215`.
Lis CLAUDE.md, `docs/audits/ultra/EN-COURS.md`, cette fiche. Pour chaque défaut, d'abord un test qui dit
« appli » ou « robot » (Robolectric sur l'écran réel) ; si c'est l'appli : ne pas corriger, l'écrire dans le « fini ».
- R1 (D7) « Le test du tempo doublé lit le tempo monté. » `B/Epreuves.kt` l.336, `B/Scenarios.kt` l.755-782.
- R2 (D8) « Le robot trouve le « + » du tempo de la barre. » `B/ScenariosTour10.kt` l.492, l.502.
- R3 (D9) « Le robot joue une partie par son ▶, que la Structure montre des parties ou des sections. »
  `B/Scenarios.kt` l.1909-1915 (accepter `song_section_play_*`).
- R4 (D10) « Le test des bouts groupés cherche le bon repère. » `B/Scenarios*.kt` (v16_fix_c4).
- R5 (D11) « Avec un morceau vide, le robot ne compte pas l'onglet grisé comme une faute. » (p_g2, p_g10)
- R6 (D12) « Le robot passe « Simple ou Pro ? » avant le choix du tuto. » `B/ScenariosTour10.kt`.
- R7 (D13) « Mes projets puis Retour, et Dupliquer : l'oracle attend le bon écran. »
- R8 (D14) « Pad Live : Retour quitte bien, l'oracle attend la fin de l'animation. » `B/ScenariosTour10.kt` l.465.
- R9 (D15) « Le robot trouve l'Aide. » `B/ScenariosTour10.kt` l.482.
Rouge : `T/../bentest/Oracles1215Test` (un cas par défaut, sur le texte des scénarios et les repères réels).
Fichiers permis : `B/Scenarios.kt`, `B/ScenariosTour10.kt`, `B/Epreuves.kt`, le test neuf.
Interdits : `app/src/main/**`, et pris par robot-r1/r2/r4a-v2 : `B/BenTestActivity.kt`, `Carnet.kt`, `Ecoute.kt`,
`Rapport.kt`, `Recette.kt`, `Robot.kt`, `InAppDriver.kt`, `RecetteRobot.kt`, `Reprise.kt`, `EssaiEclair.kt`, `MicroReel.kt`, `ToutTester.kt`.
Fin : tests ciblés, `scripts/bench/pre-vol.sh tour-9 robot-oracles-1215`, relecture neuve.
Pas de ligne dans docs/DECISIONS.md. Un seul message : « fini <sha> » (+ la liste « appli » trouvée) ou « bloqué : … ».

---

## Notes pour les lots robot ouverts (pas de fiche ici : leurs fichiers sont pris)
- robot-r1-v2 (`Rapport.kt`) : « tuée par Android : SwipeUpClean » = appli balayée à la main, jamais « plantage » ni « vrai bug ».
- robot-r2-v2 (`Reprise.kt`, `InAppDriver.kt`) : à la remise après un échec, fermer toute fenêtre connue restée ouverte
  (`mode_switch_close`), sinon un échec en entraîne quinze.
- robot-r4a-v2 (`ToutTester.kt` l.212) : export vidéo, `video_create` jamais vu en 30 s ; à rejouer une fois R4a entré.
- Recette suivante : grande police au maximum et mode tablette, puis rejouer les 15 tests gâchés par D2.
