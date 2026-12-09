# Base des défauts : BenStudio Test v25 + tour 12

Tri du 2026-12-09 (lecteur-trieur, temps « trier » : rien n'est réparé ici).

Sources :
- **v25** : rapport BenStudio Test v25 (commit 3c6abd3a5, téléphone de Benjamin, Android 17, passage de 4 min 40 s). 112 scénarios joués sur les 134 de la recette : 5 passés, 7 échoués, 16 non concluants, 84 non mesurés.
- **T12** : tour 12 des testeurs IA (moitiés A et B). Voir la section « Tour 12 » plus bas.

Légende :
- gravité : bloquant, grave, moyen, gêne ;
- « qui » : `appli` (le défaut est dans l'appli), `robot` (dans le robot du banc), `à trancher` (la preuve ne suffit pas à dire lequel ; la première étape du lot le tranche par un test rouge) ;
- chemins : `A/` = `app/src/main/java/com/pocketstudio/app/`, `B/` = `app/src/benTest/java/com/pocketstudio/bentest/`, `C/` = `engine/src/main/cpp/core/` (voir `docs/CARTE-CODE.md`).

## En tête : robot et banc

| id | catégorie | gravité | phrase d'acceptation (vue de l'utilisateur) | preuve (ce que le rapport a lu) | sources | zone / fichiers probables | qui |
| --- | --- | --- | --- | --- | --- | --- | --- |
| V25-01 | robot-banc | bloquant | Après un test qui ouvre la fenêtre « choix du tuto », le robot la ferme (ou la remise à zéro la ferme), et les tests suivants touchent leurs boutons. | Déjà connu, part au lot R. Dès le test 10 (TUTOA-61), `tuto_chooser`, `tuto_chooser_back` et `tuto_under_way` restent à l'écran ; ensuite, chaque toucher est noté « touché sous une autre fenêtre (un doigt ne l'atteindrait pas) ». | v25 : 83 non mesurés + 16 non concluants = 99 scénarios (liste dans `NON-MESURES.md` § 1) | `B/Remise.kt`, `B/InAppDriver.kt`, `B/RecetteReprise.kt` ; lu : `A/tuto/TutoPanel.kt` (la fenêtre) | robot |
| V25-02 | robot-banc | grave | Dans le carnet, un test que le robot n'a pas pu mesurer s'écrit « non mesuré », jamais « réussi ». | Carnet : 89 lignes « Test N sur 112 : réussi » pour seulement 5 passés. Les 84 non mesurés y sont écrits « réussi » (exemples : TUTOB-57 test 11, CMA-47 test 12). Code : `B/Carnet.kt` l. 248 écrit `if (failed) "raté" else "réussi"`. | v25 : 84 lignes fausses | `B/Carnet.kt` | robot |
| V25-04 | robot-banc | moyen | Une recette qui ne parle pas du son, coupée par la garde CPU avant son geste, est notée « non jugée (garde CPU) » et pas « échoué » ; le défaut CPU est noté à part. | SEA-83 (clavier et retour), DIALOG-07 (boîte d'effets) et TUTOA-47 (son de la mélodie) sont « échoué » à cause de « pire bloc vrai 81 à 86 % », sur l'écran Structure, avant le geste demandé. | v25 : SEA-83, DIALOG-07, TUTOA-47 | `B/Garde.kt`, `B/Feux.kt`, `B/RecetteReprise.kt` | robot |
| V25-07 | robot-banc | gêne | Une recette « en grande police » se joue en grande police (le robot règle la police, ou le dit à Benjamin avant de commencer). | « à faire avec la grande police (police à 1.0) » : le robot lit la police du téléphone et passe. | v25 : SEA-16 | `B/RecetteReprise.kt`, `B/Remise.kt` | robot |

## Appli (et à trancher)

| id | catégorie | gravité | phrase d'acceptation (vue de l'utilisateur) | preuve (ce que le rapport a lu) | sources | zone / fichiers probables | qui |
| --- | --- | --- | --- | --- | --- | --- | --- |
| V25-03 | son-moteur | grave | Quand un morceau Techno ou Acid Techno joue et que je suis sur l'écran Structure, le son ne fait aucun trou et aucun bloc audio ne dépasse 70 % du temps. | Mesures de 3 recettes (40 lectures chacune) : charge moyenne 0,24 à 0,53, pire bloc 0,81 à 0,86, plus long écart entre deux blocs 2,8 à 3,3 blocs (11 à 13 ms pour un tampon de 8 ms). Compteur de trous (`xruns`) déjà à 2 au début de ces mesures et resté à 2. Niveau de crête 0,87 (−1,2 dB), LUFS vers −10. | v25 : SEA-83 (techno), DIALOG-07 (techno), TUTOA-47 (acid_techno) | `C/Engine.cpp`, `C/Sequencer.h`, `C/Mixer.*`, `C/Effects.*` ; à mesurer aussi : `A/session/TimelineScreen.kt` (dessin de la ligne du temps pendant la lecture) | appli |
| V25-05 | tuto | grave | Au chapitre 2 du tuto Techno Pro, quand le texte annonce le kit, je vois la carte du kit (télécharger, ou « Mettre ces sons » s'il est déjà là) ; s'il n'y a pas de carte, le texte ne m'en parle pas. | Panneau du tuto ouvert (`tuto_panel`, `tuto_text` : « Si la carte du kit Techno s'affiche, elle télécharge les vrais sons… »), mais `tuto_kit` absent dans les 3 recettes. La carte n'apparaît que sous condition (`A/tuto/TutoPanel.kt` l. 676 `TutoKitCard`, fermée pour le style après « Plus tard »). À trancher : carte retenue à tort (appli), « Plus tard » touché avant par le robot, ou recette périmée. | v25 : TUTOB-31 (gêne), TUTOA-21 (grave), TUTOA-24 (gêne) | `A/tuto/TutoPanel.kt`, `A/tuto/TutoController.kt` ; côté robot : `B/RecetteReprise.kt` | à trancher |
| V25-06 | guide | grave | Quand le guide me dit de générer la ligne Acid, je vois sa carte avec le bouton nommé, et l'étape ne se coche qu'une fois la ligne générée. | « guide_card_start.bassline » n'apparaît pas. Capture : le guide est replié et affiche « Pose un rythme · 0 % » (étape du rythme), sur l'écran Batterie d'un projet neuf. Le robot n'a pas amené le guide jusqu'à l'étape Acid, ou l'appli ne la propose pas. | v25 : SEA-72 | `A/guide/GuidePanel.kt` (l. 443, `guide_card_<id>`), `A/guide/GuideViewModel.kt`, `A/guide/GuideChecks.kt` ; côté robot : `B/RecetteReprise.kt` | à trancher |
| V25-08 | interface-écran | moyen | Sur la bienvenue, un seul toucher sur « Plus tard » la ferme. | Note du robot : « “Plus tard” touché, la bienvenue reste : nouveau toucher ». | v25 : note du carnet (test 1) | `A/onboarding/Welcome.kt` ; côté robot : `B/InAppDriver.kt` | à trancher |

## Compte

| catégorie | bloquant | grave | moyen | gêne | total |
| --- | --- | --- | --- | --- | --- |
| robot-banc | 1 | 1 | 1 | 1 | 4 |
| son-moteur | 0 | 1 | 0 | 0 | 1 |
| tuto | 0 | 1 | 0 | 0 | 1 |
| guide | 0 | 1 | 0 | 0 | 1 |
| interface-écran | 0 | 0 | 1 | 0 | 1 |
| **total v25** | **1** | **4** | **2** | **1** | **8** |

Recettes qui passent sur le téléphone (v25) : GRILLE-PAD, LP-28, TUTOA-61, CMA-84, SONS-84.

## Tour 12

En attente des deux `RAPPORT.md` (branches `eq/tour-12-a` et `eq/tour-12-b`) : ils seront fondus ici (ids T12-xx, doublons avec v25 fusionnés).
