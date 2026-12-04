# Tri des restes du tour 10 : liste gelée avant la prochaine BenStudio Test

Lecteur-trieur, 2026-12-01, base `ccr-80af1a1b-mn0wec` (`cc3ce93dd`). Aucun code touché.

Sources balayées : `EN-COURS.md` (restes, reportés, bloqués, hors lot, tentés du tour 10), `PLAN-TOUR-10.md`,
`verdicts.tsv` (lignes « ouvert »), `docs/RETOURS.md` (non faits), `TRI-ECRANS-10.md` et `sieges/tour-10/`,
issues GitHub ouvertes (REST : seule la #60, aperçu d'APK, pas un défaut), rapports des branches
`eq/tour-10-*` pas encore entrées (l4, l6, l7, mots, aide, place2, projets, bentest).

Abréviations : `A/` = `app/src/main/java/com/pocketstudio/app/`, `PM/` = `project-model/src/main/kotlin/com/pocketstudio/model/`,
`I/` = `project-model/src/main/resources/i18n/`, `U/` = `ui-components/src/main/java/com/pocketstudio/ui/`,
`T/` = `app/src/test/java/com/pocketstudio/app/`, `R/` = ressources de l'appli. Gravité : B bloquant, G grave, M moyen, F finition.
`TRI:n` = ligne de `TRI-ECRANS-10.md` ; `PLAN:n` = ligne de `PLAN-TOUR-10.md`.

**Compte : 110 défauts répartis en 8 lots, plus 15 points à part (Benjamin, un testeur ou le chef).**

## Ordre conseillé et dépendances

Les branches pas encore entrées tiennent ces fichiers : l4 (ShareSheet, RhythmViewModel, SessionScreen, TopBar,
AacEncoder), l6 (RhythmScreen, TutoController, TutoPanel, TutoChecks/Kind/Play, `I/*/tuto_*.json`), l7 (`scripts/bench/*`,
`scripts/ci/shards.py`), mots (MyExports, SaveProjectZip, GuidePanel, LiveRemixCells, ProjectsScreen, RemixScreen,
SettingsScreen, I18n.kt, `I/*/{extract,home,mixer,partage,tour10mots}.json`), aide (Spotlight, AppSpaces, ModeChoice,
PlayStrip, Spaces), place2 (AnalysisViews, Console, SynthScreen, `I/tr/audio.json`, `I/tr/tools.json`), projets
(ProjectsViewModel), bentest (aucun fichier de l'appli).

| Ordre | Lot | Zone | Défauts | Part après l'entrée de |
|---|---|---|---|---|
| 1 | **B** | banc et CI | 14 | l7 |
| 2 | **R** | rythme, pads, prises, Live | 15 | l6 (RhythmScreen) |
| 3 | **S** | synthé, piano roll, mix, acid, session | 14 | l4 (SessionScreen) et place2 (SynthScreen) |
| 4 | **C** | coquille (barres, espaces, AppRoot) | 14 | l4 (TopBar) et aide (AppSpaces, Spaces, PlayStrip) |
| 5 | **E** | accueil, choix du mode, partage, guide | 13 | l4 (ShareSheet, RhythmViewModel), aide (ModeChoice), mots (GuidePanel voisin) |
| 6 | **T1** | tuto : panneau et contrôleur | 15 | l6 |
| 7 | **T2** | tuto : textes, parcours, AppRoot | 15 | T1 **et** C fermés (AppRoot, TutoController) |
| 8 | **CAP** | captures, tests d'écran instables | 10 | tous les autres (les captures se réenregistrent en dernier) |

B, R, S, C et E n'ont aucun fichier commun entre eux et peuvent tourner ensemble dès que leurs prérequis sont entrés.
T1 peut tourner avec B, R, S, C, E (aucun fichier commun). Le tuto reste un seul lot à la fois : T2 attend la fin de T1.
CAP touche les tests d'écran de tout le monde et `U/LinkRow.kt` (transverse) : il part seul, à la fin.

## Lot B : banc et CI (14)

Fichiers : `scripts/bench/*` (dont `porte-paquet.sh`, `selftest.sh`, `lots-ouverts.sh`, `tuto-sweep.sh`, `fiche.sh`),
`scripts/bench/garde-integration.sh` (neuf), `scripts/ci/shards.py`, `scripts/ci/audio-thread-lint.py` (neuf),
`.github/workflows/ci.yml`, `docs/audits/ultra/verdicts.tsv`. Interdits : tout le code de l'appli.

| ID | Phrase d'acceptation | Grav. | Fichiers probables | Source | État |
|---|---|---|---|---|---|
| G2 | Chaque fusion de premier parent de l'intégration est un « Merge team … » ou un « Portal traces … » ; sinon « Quick checks » est rouge. | M | `garde-integration.sh` (neuf), `ci.yml` | PLAN:417 | ouvert |
| G7 | Le numéro de version de la CI vaut numéro d'exécution + 100, pareil sur les cinq lignes, vérifié par `shards.py policy`. | M | `ci.yml` (l. 167, 286, 361, 457, 589), `shards.py` | PLAN:422 | ouvert |
| G14 | « Quick checks » échoue si le chemin de rendu du moteur prend un verrou, écrit un log ou appelle JNI (outil open source existant cité). | M | `audio-thread-lint.py` (neuf), `ci.yml` | PLAN:429 | ouvert |
| B8 | Le juge du banc n'a plus de trou sans propriétaire : chacun est bouché ou écrit comme voulu. | M | `scripts/bench/fiche.sh`, portail | PLAN:109 | ouvert |
| B11 | Chaque job de la CI finit en moins de 30 minutes, mesuré sur trois CI ; les 6 lignes de `tour-9-ci-rapide.md` sont dans `DECISIONS.md`. | M | `shards.py`, `ci.yml`, `docs/DECISIONS.md` | PLAN:112 | ouvert |
| PP-33 | `porte-paquet.sh` ne bloque plus sur la seule ligne « M docs/audits/registre-echecs.tsv » d'un arbre propre. | M | `scripts/bench/porte-paquet.sh:33` | rapport l7 | ouvert |
| SELF-REL | `selftest.sh` joue aussi `test_release_demandee` ; `test_pre_vol` (≈ 6 min) a sa place écrite (selftest ou CI). | M | `selftest.sh`, `test_release_demandee.sh`, `test_pre_vol.sh` | rapport l7 | ouvert (après l7) |
| LO-ABAND | `lots-ouverts.sh` ne compte plus une branche abandonnée comme lot ouvert. | F | `lots-ouverts.sh` | rapport l7 | ouvert |
| BOOST | La ligne « boost: actif » expire seule à l'heure dite. | F | `scripts/bench/` (boost) | rapport l7 | ouvert |
| TUTO-BANC | Le robot `tuto-sweep.sh` couvre les 5 façons d'approcher une étape qu'il rate aujourd'hui. | M | `scripts/bench/tuto-sweep.sh` | tri tuto tour 10 | ouvert |
| T5-Cb-67 | Le banc entend le remix (`remixHeard`) ; un garde-fou empêche le retour du faux rouge. | M | `scripts/bench/` (oracle remix) | verdicts.tsv | ouvert |
| T5-Ad-13 | Verdict tranché (appli ou banc) par un test sans banc, écrit dans `verdicts.tsv`. | M | oracle Pad Live du banc | verdicts.tsv | non tranché |
| T5-Ca-1 | Idem pour T5-Ca-1 (Pad Live). | M | oracle Pad Live du banc | verdicts.tsv | non tranché |
| VERD-MAJ | Les 8 lignes « banc » déjà constatées ✅ sur le téléphone (T4-16, T5-Dc-4, T5-Fb-73, T5-Ac-61, T5-Db-16, T5-Fa-5, T5-Cc-41b, T5-Ab-14) sont fermées dans `verdicts.tsv`. | F | `verdicts.tsv` | verdicts.tsv | administratif |

## Lot R : rythme, pads, prises, Live (15)

Fichiers : `A/rhythm/RhythmScreen.kt`, `A/rhythm/KitAndPadSheets.kt`, `A/padlive/PadLiveScreen.kt`, `A/padlive/PadModes.kt`,
`A/padlive/PartyMode.kt`, `A/padlive/Challenge.kt`, `A/record/RecordBar.kt`, `A/record/Takes.kt`, `A/live/LiveScreen.kt`,
`A/midi/ControllerUi.kt`. Interdits : RhythmViewModel (E), AppRoot (C, T2), TutoPanel (T1).

| ID | Phrase d'acceptation | Grav. | Fichiers probables | Source | État |
|---|---|---|---|---|---|
| G-3 | Voir TRI:26 : la barre d'enregistrement fait ce qu'elle dit. | G | `A/record/RecordBar.kt` | TRI:26 | ouvert |
| mo17 | Voir TRI:52 (prises). | M | `A/record/Takes.kt`, `RecordBar.kt` | TRI:52, projets D7 bloqué | ouvert |
| mo30-C9 | Le texte du « Coup 9 » tient dans sa feuille (pads). | M | `KitAndPadSheets.kt`, `RhythmScreen.kt:1153-1175` | TRI:65, place2 bloqué | ouvert |
| MISC-19 (+A4-L8) | Voir TRI:84 (grille rythme). | F | `RhythmScreen.kt` | TRI:84 | ouvert |
| A4-L2 | Le « 50 % » de la grille rythme se lit et dit ce qu'il règle. | F | `RhythmScreen.kt` | TRI:106 | ouvert |
| KICK-NOM | Le pad du kick échantillonné (KICK_SAMPLE) porte un nom à l'écran. | M | `RhythmScreen.kt`, `KitAndPadSheets.kt` | EN-COURS restes | ouvert |
| T8-tuto | La grille ne bouge pas toute seule pendant que je lis la consigne du tuto (rejouer d'abord). | F | `RhythmScreen.kt` | PLAN:161 | ouvert |
| N3 | Aucune case barrée sans explication dans la grille du tuto (rejouer d'abord). | F | `RhythmScreen.kt` | PLAN:162 | ouvert |
| mo6+mo7 | Les rangées du rythme et du contrôleur MIDI restent dans la zone d'estompage (rien ne déborde). | M | `RhythmScreen.kt`, `A/midi/ControllerUi.kt` | TRI:41-42, place | ouvert |
| mo11 | Voir TRI:46 (Pad Live). | M | `PadLiveScreen.kt` | TRI:46 | ouvert |
| mo12 | Voir TRI:47 (Pad Live). | M | `PadLiveScreen.kt` | TRI:47 | ouvert |
| mo13 | Voir TRI:48 (Pad Live). | M | `PadLiveScreen.kt` | TRI:48 | ouvert |
| T5-Ad-43 | En ouvrant Pad Live, aucun pad ne joue tout seul. | M | `PadLiveScreen.kt` | verdicts.tsv (tel-05 ❌) | ouvert |
| mo15 | Voir TRI:50 (Live ; ce n'est pas LIVE-200). | M | `A/live/LiveScreen.kt` | TRI:50 | ouvert |
| ANIM-R | Pad Live, mode fête, défi et le point REC n'animent plus chaque image quand rien ne bouge. | M | `PadLiveScreen.kt`, `PartyMode.kt`, `Challenge.kt`, `RecordBar.kt` | EN-COURS « écrans exportés » | ouvert |

## Lot S : synthé, piano roll, mix, acid, session (14)

Fichiers : `A/synth/TrackBar.kt`, `A/synth/SynthScreen.kt`, `A/synth/PianoRoll.kt`, `A/synth/ScaleKeys.kt`,
`A/mixer/MixerScreen.kt`, `A/acid/AcidScreen.kt`, `A/session/SessionScreen.kt`, `A/ui/PartHeader.kt`, `A/help/Glossary.kt`,
`I/tr/song.json`. Interdits : `A/mixer/Console.kt` et `SimpleMix.kt` (C), AppRoot.

| ID | Phrase d'acceptation | Grav. | Fichiers probables | Source | État |
|---|---|---|---|---|---|
| N22 | Quand je pose un accord dans le piano roll, je l'entends (rejouer d'abord). | M | `PianoRoll.kt` | PLAN:75 | bloqué au tour 10 |
| T9+T17 | Voir TRI:93 (piano roll, gammes). | M | `PianoRoll.kt`, `ScaleKeys.kt` | TRI:93 | ouvert |
| MISC-17-piano | Le piano roll ne parle plus du « tuto Facile » de travers (partie piano de MISC-17). | F | `PianoRoll.kt` | TRI:83 | ouvert |
| T13 | La barre de piste tient sans chevauchement (lignes 280-289). | F | `TrackBar.kt:280-289` | TRI:96, place bloqué | ouvert |
| mo30-Plaits | Le texte de Plaits tient à sa place dans le synthé. | M | `SynthScreen.kt` | TRI:65 | ouvert |
| mo22 | Voir TRI:57 (mixeur ; ce n'est pas T35). | M | `MixerScreen.kt` | TRI:57 | ouvert |
| T5-Fb-13 | Pendant la lecture, le curseur d'automation avance avec la musique. | M | `MixerScreen.kt` (automation) | verdicts.tsv (tel-14 ❌) | ouvert |
| mo20 | Voir TRI:55 (Acid). | M | `AcidScreen.kt` | TRI:55 | ouvert |
| T10-Acid | Partie Acid de T10 (les autres écrans de T10 sont faits). | F | `AcidScreen.kt` | TRI:94 | ouvert |
| mo1 | Voir TRI:36 (session, en-tête de partie). | M | `SessionScreen.kt`, `PartHeader.kt` | TRI:36 | ouvert |
| mo10 | Voir TRI:45 (session). | M | `SessionScreen.kt` | TRI:45 | ouvert |
| MISC-24b | Le glossaire n'a plus de mot anglais oublié. | F | `A/help/Glossary.kt` | sieges/tour-10 place.md:15 | ouvert |
| MISC-24-tr | En turc, « Tuner » n'apparaît plus dans aucune phrase. | F | `I/tr/song.json` | rapport place2 | ouvert |
| ANIM-S | Acid et piano roll n'animent plus chaque image quand rien ne bouge. | M | `AcidScreen.kt`, `PianoRoll.kt` | EN-COURS « écrans exportés » | ouvert |

## Lot C : coquille (14)

Fichiers : `A/ui/AppRoot.kt`, `A/ui/Spaces.kt`, `A/ui/AppSpaces.kt`, `A/ui/TopBar.kt`, `A/ui/ThumbBar.kt`, `A/ui/PlayStrip.kt`,
`A/ui/UnderTopBar.kt`, `A/mixer/SimpleMix.kt`, `A/library/LibraryScreen.kt`, `U/RollingText.kt`. Interdits : tuto, ModeChoice (E).

| ID | Phrase d'acceptation | Grav. | Fichiers probables | Source | État |
|---|---|---|---|---|---|
| F131-cov | Le retour arrière est couvert : AppRoot passe `backOn = !showTimeline && !guideOpen && guideSpot == null && !helpLabels`, avec son test. | M | `AppRoot.kt` | rapport place2 (bloqué) | ouvert |
| MISC-07 | Voir TRI:76 (barre du pouce, espaces, barre du haut). | M | `ThumbBar.kt`, `AppSpaces.kt`, `TopBar.kt` | TRI:76 | ouvert |
| MISC-12 | « Octave : » se lit en entier là où AppRoot l'affiche. | M | `AppRoot.kt` | TRI:79 | ouvert |
| MISC-14 | « ‹ Audio » : vérifier d'abord (bentest dit qu'il n'existe plus) ; fermer ou corriger. | F | `AppRoot.kt` | TRI:81 | à vérifier |
| MISC-20 | Voir TRI:85 (sous la barre du haut, bande de lecture). | F | `UnderTopBar.kt`, `PlayStrip.kt` | TRI:85 | ouvert |
| MISC-21 | Le menu ⋮ est à la même place et de la même forme partout. | F | `ThumbBar.kt`, `Spaces.kt`, `AppSpaces.kt` | TRI:86 | ouvert |
| MISC-23 | En mode Simple, la tuile « Recette » n'apparaît plus. | F | `AppSpaces.kt`, `TopBar.kt` | TRI:88 | ouvert |
| A4-L6 | Voir TRI:110. | F | `AppSpaces.kt:574-591` | TRI:110, place2 bloqué | ouvert |
| mo25 | Voir TRI:60 (texte défilant de la barre du haut et de la bibliothèque). | M | `TopBar.kt`, `LibraryScreen.kt`, `U/RollingText.kt` | TRI:60, place bloqué | ouvert |
| mo26 | Le nombre de mesures tient dans la bande de lecture (BarsFitting). | M | `PlayStrip.kt`, `UnderTopBar.kt`, `SimpleMix.kt` | TRI:61, place bloqué | ouvert |
| mo9-Solo | « Solo on Batterie » est traduit (plus d'anglais dans la bande). | M | `PlayStrip.kt` | rapport mots | ouvert |
| mo30-Remix | La boîte « La chanson dépasse la fin… » du remix tient et se lit en entier. | M | `AppRoot.kt` | rapport mots | ouvert |
| D4-TabLight | Le cône de lumière d'onglet ne rend plus `Tour6GuideCoquilleLookTest` instable (20 passages verts). | M | `Spaces.kt` | rapport projets (bloqué) | ouvert |
| mo4-esp | Plus de « l'export »/mot technique dans les espaces (`AppSpaces.kt:252`, `:277`). | M | `AppSpaces.kt` | rapport mots | ouvert |

## Lot E : accueil, choix du mode, partage, guide (13)

Fichiers : `A/onboarding/LaunchChoice.kt`, `A/onboarding/Welcome.kt`, `A/ui/ModeChoice.kt`, `A/projects/NewProjectPage.kt`,
`A/ui/RenameProjectBar.kt`, `A/remix/RemixFromHome.kt`, `A/padlive/PlayedTakeSheet.kt`, `A/export/ShareSheet.kt`,
`A/rhythm/RhythmViewModel.kt`, `PM/guide/GuideParcours.kt`, `A/guide/GuideGlow.kt`, `A/live/LiveXy.kt`, `A/library/WizardScreen.kt`.
Interdits : AppRoot, AppSpaces (C), RhythmScreen (R).

| ID | Phrase d'acceptation | Grav. | Fichiers probables | Source | État |
|---|---|---|---|---|---|
| G-2 (=MISC-03) | Voir TRI:25 (écran de lancement). | G | `LaunchChoice.kt` | TRI:25 | ouvert |
| R204 | Après « J'apprends », je ne vois jamais d'écran vide avant « Simple ou Pro ? ». | M | `ModeChoice.kt`, `NewProjectPage.kt` | RETOURS 204 | ouvert |
| T5-DEMO-VIDE | Sans projet, « Retour » arrête la démo de l'accueil. | M | `Welcome.kt` | verdicts.tsv | ouvert |
| mo3 (=T2, T12, MISC-18) | Voir TRI:38 (choix du mode, nouveau projet). | M | `ModeChoice.kt`, `LaunchChoice.kt`, `NewProjectPage.kt` | TRI:38 | ouvert |
| mo4-reste | Plus aucun mot technique ou anglais restant : `ModeChoice.kt:285`, `RenameProjectBar.kt:62`, `NewProjectPage.kt:122/150/328`, `ShareSheet.kt:586/591`, `LaunchChoice.kt:316`, `RemixFromHome.kt:145`, `PlayedTakeSheet.kt:83`, `RhythmViewModel.kt:6145`, `GuideParcours.kt:230`. | M | ces fichiers | TRI:39, rapport mots | ouvert |
| MISC-04 | Voir TRI:73 (partage). | F | `ShareSheet.kt` | TRI:73 | ouvert |
| MISC-11 | Voir TRI:78 (partage). | M | `ShareSheet.kt` | TRI:78 | ouvert |
| MISC-17-mode | Le choix du mode ne promet plus un « tuto Facile » qui n'existe pas. | F | `ModeChoice.kt` | TRI:83 | ouvert |
| T11 | Voir TRI:95 (lancement). | F | `LaunchChoice.kt` | TRI:95 | ouvert |
| A4-L5b | Partie « nouveau projet » de A4-L5 (le reste est fermé par `49792fb76`). | F | `NewProjectPage.kt` | TRI:109 | ouvert |
| A4-L9 | Voir TRI:113 (bienvenue). | F | `Welcome.kt` | TRI:113 | ouvert |
| mo2 | Voir TRI:37 (pavé XY du Live et assistant de la bibliothèque). | M | `LiveXy.kt`, `WizardScreen.kt` | TRI:37 | ouvert |
| ANIM-Guide | La lueur du guide n'anime plus chaque image quand rien ne bouge. | M | `GuideGlow.kt` | EN-COURS « écrans exportés » | ouvert |

## Lot T1 : tuto, panneau et contrôleur (15)

Fichiers : `A/tuto/TutoPanel.kt`, `A/tuto/TutoController.kt`, `A/tuto/TutoReadability.kt`, `PM/tuto/TutoChecks.kt`.
Interdits : textes du tuto (T2), RhythmScreen (R), AppRoot (C). Tests : `T/tuto/*` ciblés, `Tour10TutoPaceTest` (neuf) pour ANIM-7.

| ID | Phrase d'acceptation | Grav. | Fichiers probables | Source | État |
|---|---|---|---|---|---|
| D06b | En 360 dp à 200 %, le panneau laisse voir les notes à poser ; en Pro, « Reste à jouer » est aligné. | B | `TutoPanel.kt` (`lowRoom`) | PLAN:149 | ouvert |
| V4 | Sur 360 dp ou pliable, à 200 % comme à 130 %, en fr, de et ja, je vois les cases à remplir au-dessus du panneau. | G | `TutoPanel.kt` | PLAN:148 | ouvert |
| S17 | « Je le fais » sur l'étape de note longue fait la note une fois et valide, sans boucler. | G | `TutoChecks.kt`, `TutoController.kt:647` | PLAN:127 | ouvert |
| TUTO-G5 | Voir `sieges/tour-10/rapport-tuto.md:74` (lisibilité du panneau). | G | `TutoPanel.kt`, `TutoReadability.kt` | rapport-tuto:74 | ouvert |
| SWIPE | Un glissement vertical sur le panneau replié ne fait pas défiler la page derrière. | M | `TutoPanel.kt` | PLAN:151 | ouvert |
| REVENIR | « Revenir à l'étape » n'apparaît pas quand il n'y a plus d'étape (avec son test). | F | `TutoPanel.kt` | PLAN:152 | ouvert |
| ANIM-7 | L'anneau qui montre la case à toucher pulse sans faire ramer. | M | `TutoPanel.kt:2037-2039, 2173-2175` | PLAN:153 | ouvert |
| N13 | En arabe, les chiffres et la courbe du panneau sont dans le bon sens. | F | `TutoPanel.kt` | PLAN:156 | ouvert |
| N15 | L'avertissement de « Suivant » ne remplace pas la consigne. | M | `TutoPanel.kt` | PLAN:157 | ouvert |
| N20 | En arrivant au chapitre 5, le panneau du chapitre 4 est refermé. | M | `TutoController.kt` | PLAN:160 | ouvert |
| N6 | Un seul bouton « Copier » pendant l'étape de copie (rejouer d'abord). | F | `TutoPanel.kt` | PLAN:163 | ouvert |
| V10b | À 200 %, la consigne du chapitre 11 et « Partager » du tuto se lisent en entier. | M | `TutoPanel.kt` | PLAN:168 | ouvert |
| F020 | Quand la consigne passe à l'action suivante, le compteur d'étape avance aussi. | M | `TutoPanel.kt`, `TutoChecks.kt` | PLAN:135 | ouvert |
| #116 | Voir `PLAN-TOUR-10.md` (reste L6). | M | `TutoPanel.kt`/`TutoController.kt` | PLAN (reste L6) | ouvert |
| TUTO-M1 | En ja, hi et fr, la consigne techno tient dans le panneau (côté panneau ; textes en T2). | M | `TutoPanel.kt` | rapport-tuto | ouvert |

## Lot T2 : tuto, textes et parcours (15)

Fichiers : `R/tutos/*.json`, `I/*/tuto*.json`, `A/tuto/TutoController.kt` (FIN-1, N14), `A/tuto/TutoReadability.kt` (FIN-4),
`PM/tuto/TutoChecks.kt` (N16), `PM/tuto/TutoKit.kt`, `A/ui/AppRoot.kt` (TUTO-G4), `T/tuto/TutoJourneyTest.kt`.
Part après T1 et C. Le tuto n'entre qu'après un balayage complet de `tuto-sweep.sh` (0 chapitre bloqué, 0 grave neuf).

| ID | Phrase d'acceptation | Grav. | Fichiers probables | Source | État |
|---|---|---|---|---|---|
| D16 | À la fin d'un tuto, je ne lis plus la promesse « pistes séparées » (24 tutos, 14 langues). | G | `R/tutos/*.json`, `I/*/tuto*.json` | PLAN:150 | ouvert |
| TUTO-G4 | Voir `rapport-tuto.md:69` (techno, chapitre 3 : le kit attendu est sous le doigt). | G | `AppRoot.kt`, `PM/tuto/TutoKit.kt`, `TutoPanel.kt` | rapport-tuto:69 | ouvert |
| F060r | La piste que la consigne nomme porte ce nom à l'écran (synthwave : « Tom », pas « Rim »). | M | `scripts/packs/recipes`, recettes de style | PLAN:134 | ouvert |
| N16 | « Encore N notes » compte toutes les notes demandées (ch. 7 Pro : 9 accords, 4 visibles). | M | `TutoChecks.kt`, `TutoPanel.kt` | PLAN:136 | ouvert |
| N14 (+TUTO-G3r) | Après une frappe adoucie, le tuto dit ce qui reste ; plus de case adoucie vue en reste (3 vues). | M | `TutoController.kt` | PLAN:137, tri tuto | rejouer d'abord |
| JT-1 | `TutoJourneyTest` (jump up) donne le même verdict 20 fois de suite. | M | `T/tuto/TutoJourneyTest.kt` | PLAN:132 | ouvert |
| V11 (+N17) | T24, T26, T38 et la consigne du swing (N17 = F091) rejoués par le robot : réglés ou rouverts avec capture. | M | rejeu | PLAN:141, 158 | rejouer d'abord |
| HT-FIN | En hard techno, la percussion à poser est nommée dans la consigne. | F | `R/tutos/hard_techno.json` (~l. 357) | PLAN:154 | ouvert |
| N12 | La consigne de l'intro dit le bon nombre de mesures (8 ou 16). | F | `R/tutos/*.json` | PLAN:155 | ouvert |
| N19 | En chinois, « piano roll » porte le même nom dans le tuto et dans l'appli. | F | `I/zh-CN/tuto*.json` | PLAN:159 | ouvert |
| FIN-1 | « Montre-moi » dure assez pour voir le geste (5 étapes trop courtes). | F | `TutoController.kt` | PLAN:164 | ouvert |
| FIN-2 (=TUTO-L1) | Les consignes tiennent dans le panneau à 100 % (180 trop longues). | F | textes | PLAN:165 | ouvert |
| FIN-3 (=TUTO-M2) | Le nom cité dans la consigne existe à l'écran (51 absents ; pl, de, ja, ar, ko, id, tr). | M | textes | PLAN:166 | ouvert |
| FIN-4 | Aucun texte du tuto coupé (35) : `TutoReadabilityBudgetTest` vert. | F | `TutoReadability.kt`, textes | PLAN:167 | ouvert |
| mo9-hi | En hindi, les noms de pads du tuto sont ceux de l'appli (afrobeats, uk_garage, amapiano ; textes Facile/Pro). | F | `I/hi/tuto_*.json` | rapport mots, rapport l6 | ouvert |

## Lot CAP : captures et tests d'écran (10), en dernier

Fichiers : tests d'écran (`T/ScreenshotTest.kt`, `T/I18nScreenshotTest.kt`, `T/nav/NavScreenshotTest.kt`,
`T/onboarding/BrandTest.kt`, `T/mixer/Tour9MixCapturesTest.kt`, `app/src/test/java/com/pocketstudio/bentest/ScenariosVraisEcransTest.kt`),
références d'images, `U/LinkRow.kt` (mo27). Tous les autres lots fermés avant.

| ID | Phrase d'acceptation | Grav. | Fichiers probables | Source | État |
|---|---|---|---|---|---|
| mo27 | Les boutons-liens orange ont la même forme sur tous les écrans. | M | `U/LinkRow.kt`, `T/ui/LinkRowEverywhereTest.kt` | TRI:62 | ouvert (transverse) |
| CAP-NAV | Les 30 captures de `NavScreenshotTest` correspondent à leurs références (23 diffèrent). | M | `NavScreenshotTest.kt`, références | rapport projets | ouvert |
| CAP-AIDE | Captures Nav*, UiScale et choix du mode réenregistrées et regardées. | F | références | rapport aide | ouvert |
| CAP-PLACE | Captures piano_roll_*, drum_poly_chance, song_chords_strip, track_frozen, cut_* réenregistrées et regardées. | F | références | rapport place | ouvert |
| CAP-INSTAB | Tour6GuideCoquilleLook, NavScreenshot et RemixChantier10 donnent le même résultat 20 fois de suite. | M | ces tests | EN-COURS restes | ouvert |
| SCEN-VRAIS | `ScenariosVraisEcransTest` « aucun autre projet visible » est vert de façon stable. | M | `ScenariosVraisEcransTest.kt` | EN-COURS restes | ouvert |
| BANC-1 | Le test de marque vérifie le vrai écran (l. 368). | banc | `BrandTest.kt:368` | sieges/tour-10 | ouvert |
| BANC-2 (+MISC-15) | La capture de mix du tour 9 vérifie ce qu'elle dit (l. 62). | banc | `Tour9MixCapturesTest.kt:62` | sieges/tour-10 | ouvert |
| BANC-3 | `ScreenshotTest.kt:1223` capture le bon état. | banc | `ScreenshotTest.kt:1223` | sieges/tour-10 | ouvert |
| BANC-4 | La capture russe de `I18nScreenshotTest` est lisible et juste. | banc | `I18nScreenshotTest.kt` | sieges/tour-10 | ouvert |

## Lot I18N : textes traduits restés de côté au tour 9 (7), après CAP (deux fichiers du tuto)

Rangé par le chef (G13, 2026-12-02). Rejeu d'abord : un défaut déjà juste se ferme « non reproduit ».

| ID | Phrase d'acceptation | Grav. | Fichiers probables | Source | État |
|---|---|---|---|---|---|
| F078 (t9-L5b-F078) | La liste « il manque » ne se contredit pas (es, « Faltan »). | F | `R/tutos/lofi.json`, `R/i18n/es/tuto_*.json` | corrections.tsv | ouvert |
| F081 (t9-L5b-F081) | Le message dit simplement combien de coups enlever (ko). | F | `R/i18n/ko/audit1z56.json` | corrections.tsv | ouvert |
| F084 (t9-L5b-F084) | Le même geste a le même mot partout (es, boutons stop). | F | `R/i18n/es/home.json` | corrections.tsv | ouvert |
| F086 (t9-L5b-F086) | L'explication « Pourquoi ? » parle du bon réglage (nl). | F | `R/tutos/uk_garage.json`, `R/i18n/nl/tuto_*.json` | corrections.tsv | ouvert |
| F087 (t9-L5b-F087) | Chapitre et partie ont deux mots différents (tr). | F | `R/i18n/tr/audit1z56b.json` | corrections.tsv | ouvert |
| F089, F099 (t9-L5b-F089, t9-L5b-F099) | Le message de partage ne se répète pas et son bouton est traduit (« Tamam » en turc), plus de « OK » en dur. | F | `app/…/ShareSongUi.kt`, `R/i18n/*/share*.json` | corrections.tsv | ouvert |
| F093 (t9-L5b-F093) | La consigne dit « appui long » seulement quand il faut un appui long (zh). | F | `R/i18n/zh-CN/audit1z56.json` | corrections.tsv | ouvert |

## Hors plan (G13, rangé par le chef le 2026-12-02)

Classement L09 (2026-12-04), chacun : fait (commit), sans objet, ou renvoyé à un lot nommé.

| ID | Classement | Preuve |
|---|---|---|
| F035 | sans objet (non reproduit) | `Tour9TutoAfterTheDemoTest` vert au tour 9, gardé comme garde-fou. |
| F038 | sans objet (non reproduit) | `Tour9TutoGoToThePartTest` vert au tour 9, gardé comme garde-fou. |
| F041 | sans objet (tranché pour le test) | La phrase contredit `Tour6TutoCellsPanel100Test` (cases guides exigées sur « Passer à 2 mesures ») ; le chef a tranché (DECISIONS 2026-12-02). |
| R30 | sans objet (idée long terme : MIDI) | Pas un défaut. |
| R42 | sans objet (idée long terme : refaire l'audit) | Pas un défaut. |
| R43 | sans objet (idée long terme : « son pro ») | Pas un défaut. |
| R207 à R231 | sans objet côté code ; renvoyés à la ligne SONS-207-231 ci-dessous (avis de Benjamin à l'oreille) | Goût des sons ; les sons libres sont entrés, rien à coder sans son nouvel avis. |

## À part : ce qui ne se corrige pas sans Benjamin, un testeur ou le chef (15)

| ID | Ce qu'il faut | Qui | Source |
|---|---|---|---|
| T4-26 | Essai §8 n°5 sur le téléphone (grave). | Benjamin | verdicts.tsv |
| T5-Fc-31 | Essai §8 n°3 sur le téléphone. | Benjamin | verdicts.tsv |
| T5-PREMIER-ECRAN | Premier écran, essai tel-20. | Benjamin | verdicts.tsv |
| R205 | Flash du studio après le logo : non reproduit par l4, à regarder sur le téléphone. | Benjamin | RETOURS 205 |
| R206 | Rapport du robot (CPU, latence, images lentes) : demande une BenStudio Test. | Benjamin | RETOURS 206 |
| SONS-207-231 | Goût des sons (kicks, styles) : sons libres entrés (craquements, kicks-libres), à juger à l'oreille ; afrobeats et jungle sous 3 dB à réentendre. | Benjamin | RETOURS 207-231, EN-COURS |
| SON-4 | Non reproduit par l1 : à réentendre sur le téléphone. | Benjamin | rapport l1 |
| T10-LOFI | Non reproduit par l1 : à réentendre. | Benjamin | rapport l1 |
| SON-2 | À constater sur le téléphone. | Benjamin | tour 10 |
| T10-OPENSL | À constater sur le téléphone. | Benjamin | tour 10 |
| T10-PAD6 | Partiel au banc ; le reste sur le téléphone. | Benjamin | rapport bentest |
| D17 | Non reproduit par l4 : un testeur neuf confirme ou ferme. | testeur | rapport l4 |
| D3 | Non reproduit (plantage SlotTable du Nightly 20) : un testeur ou le Nightly confirme. | testeur | rapport projets |
| B10 | « Nightly real use » tourné sur la tête d'intégration, résultat dans `TESTS-REELS.md`. | chef | PLAN:111 |
| G13 | `plan-couvre` trouve 28 retours ouverts absents du plan : le chef les range. | chef | rapport l7 |

Non-reproduits sans suite (fermés si aucun testeur ne les revoit) : SON-4, T10-LOFI (ci-dessus), D06a, U27 (l3), D18 (l6), F131 rejeu (l4, couvert par F131-cov).
Idées long terme, pas des défauts : RETOURS 30, 42, 43 (MIDI, refaire l'audit, « son pro »).

## Tentés, à constater (ne pas refaire ; pour les testeurs)

- l1 : SON-1, T10-CPU. l4 : N18, T10-M4A, N23, F105, F106, F107 (+MISC-10/T15). l6 : REV-1/2/3, D05, D07, MIN-5, F031, TUTO-G1, TUTO-G2, TUTO-G3 (+G3bis).
- aide : G-5, mo16 (+MISC-05), mo18 (=V10). mots : G-7, mo5 (=MISC-09), mo8, mo29, MISC-06, MISC-13, MISC-16. place2 : T8 mixeur tablette, A4-G6.
- projets : D1 (p5, 1 rouge sur 60). banc : B7.

## Déjà fermés sur la base (sha)

`b8c300dad` : G-1, G-4, mo19, mo21, mo23, T3, T16, A4-L4, A4-L7, A4-L10 · `0b87f2ff1` : G-6 · `d2b273ab2` : mo14 (=F115) ·
`795bab845` : mo24, MISC-22, T14, A4-L3 · `3fde47e46` : mo28 · `978aa2392` : MISC-24 (sauf turc, voir MISC-24-tr) ·
`49792fb76` : A4-L5 (tuile de son et ajout de piste ; reste A4-L5b).

## Mineurs laissés (pas dans les lots, à reprendre si Benjamin les signale)

119,96 affiché « 120,0 » ; colonne du Remix qui saute en paysage ; bandeau du guide allemand coupé à 200 % ; SOFT_LINE (l6) ;
libellé d'aide perdu quand les 20 places sont prises ; ▾ et tempo sous 300 dp ; l'onglet Rythme de l'aide n'explique rien.

## Ce qui n'est pas vert

- 8 branches du tour 10 ne sont pas encore entrées : tous les lots ci-dessus dépendent de leur entrée (tableau d'ordre).
- Plusieurs phrases « Voir TRI:n » renvoient à `TRI-ECRANS-10.md` : la fiche de chaque lot recopie la phrase exacte de cette ligne.
- T5-Ad-13, T5-Ca-1 et MISC-14 ne sont pas tranchés ; N22, N14, V11, N17, T8-tuto, N3, N6 demandent un rejeu d'abord.
- Rien ici n'est « corrigé » : les tentés attendent un testeur neuf.
