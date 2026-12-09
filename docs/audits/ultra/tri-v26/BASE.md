# Base des défauts : BenStudio Test v26

Tri du 2026-12-09 (lecteur-trieur, temps « trier » : rien n'est réparé ici).

Source : rapport BenStudio Test v26 (version 0.22.26, code testé 1cb4fdb9e sur `eq/bentest-v26`, téléphone de Benjamin, Android 17, passage de 19 min 29 s). v26 = v25 moins les 5 recettes réussies en v25 : 107 recettes jouées.

Verdict du rapport : **18 réussis, 27 ratés, 1 non concluant, 61 non mesurés** (107).

Comparaison : `docs/audits/ultra/tri-v25/` (BASE, CLASSEMENT, NON-MESURES).

Légende :
- gravité : bloquant, grave, moyen, gêne ;
- « qui » : `appli`, `robot`, `à trancher` (la preuve ne suffit pas ; la première étape du lot le tranche par un test rouge) ;
- lien v25 : « nouveau », « toujours là (V25-xx / T12-xx) », « réparé » ;
- chemins : `A/` = `app/src/main/java/com/pocketstudio/app/`, `B/` = `app/src/benTest/java/com/pocketstudio/bentest/`, `C/` = `engine/src/main/cpp/core/` (voir `docs/CARTE-CODE.md`).

## Les 7 ratés de v25 gardés exprès

| recette | v26 | défaut |
| --- | --- | --- |
| SEA-72 (guide, ligne Acid) | raté, même lecture qu'en v25 | V26-12 (= V25-06) |
| SEA-83 (clavier et Retour) | raté par la garde CPU, geste jamais joué | V26-10 + V26-03 (= V25-03 + V25-04) |
| DIALOG-07 (boîte d'effets) | raté par la garde CPU | V26-10 + V26-03 |
| TUTOA-47 (son de la mélodie) | raté par la garde CPU (acid_techno) | V26-10 + V26-03 |
| TUTOB-31 (nom du kit) | raté : `tuto_kit` absent | V26-11 (= V25-05) |
| TUTOA-21 (progression du kit) | raté : `tuto_kit` absent | V26-11 |
| TUTOA-24 (kit entier) | raté : `tuto_kit` absent | V26-11 |

Aucun des 7 ne passe. Réparés depuis v25 (raté puis réussi) : **0**. Régressions (réussi puis raté) : **0** (les 5 réussis de v25 ne sont pas rejoués). Les 100 autres recettes étaient non mesurées ou non concluantes en v25 : 18 passent (première mesure), 20 ratent (nouveaux ratés, dont 12 par la seule garde CPU).

Côté robot, **V25-01 est réparé** : la fenêtre « choix du tuto » ne bloque plus la suite (TUTOB-57 l'ouvre et réussit, les tests 9 à 20 sont mesurés). Mais deux autres fenêtres font le même domino (V26-01).

## Robot et banc

| id | catégorie | gravité | phrase d'acceptation (vue de l'utilisateur) | preuve (ce que le rapport a lu) | lien v25 | zone / fichiers probables | qui |
| --- | --- | --- | --- | --- | --- | --- | --- |
| V26-01 | robot-banc | bloquant | Après un test raté, la remise ferme toute feuille encore ouverte (Bibliothèque de sons, « Changer le son » de Pad Live, « C'est prêt ») et les tests suivants touchent leurs boutons. | Après DIALOG-16 (test 20, Bibliothèque de sons « Pour le pad 1 (Kick 3) » ouverte) : « fenêtre « sans repère connu » restée ouverte par-dessus le studio : elle est refermée », puis « remise ratée : touché sous une autre fenêtre : top_mode » ; tests 21 à 46 non mesurés (26). Après LP-29 (test 83, feuille `padlive_pick` « Changer le son » par-dessus l'accueil `launch`) : tests 84 à 107 non mesurés (24), « touché sous une autre fenêtre : launch_projects / launch_learn / launch_padlive ». SEA-57 : boîte « C'est prêt » (`share_bilan`) sur l'accueil, « touché sous une autre fenêtre : launch_new », rejoué une fois, non concluant. | nouveau (même famille que V25-01, réparé pour le choix du tuto) | `B/Remise.kt`, `B/InAppDriver.kt` ; lu : `A/library/LibraryScreen.kt`, `A/ui/AppRoot.kt` (`padlive_pick`), `A/export/ShareSongUi.kt` (`share_bilan`) | robot |
| V26-02 | robot-banc | grave | Dans le carnet, un test que le robot n'a pas pu mesurer s'écrit « non mesuré », jamais « réussi ». | Carnet : 79 lignes « Test N sur 107 : réussi » pour 18 réussis ; les 61 non mesurés y sont « réussi » (ex. DIALOG-17 test 21, LP-48 test 84). | toujours là (V25-02) | `B/Carnet.kt` | robot |
| V26-03 | robot-banc | grave | Une recette qui ne parle pas du son, coupée par la garde CPU avant son geste, est notée « non jugée (garde CPU) », pas « ratée » ; le défaut CPU est noté à part (V26-10). | 15 recettes ratées sur « pire bloc vrai 77 à 98 % », toutes sur l'écran Structure avant leur geste : SEA-83, DIALOG-07, TUTOA-47, CMA-65, CMA-91, DIALOG-65, SEA-61, DIALOG-73, SEA-31, DIALOG-26, DIALOG-66, SEA-58, DIALOG-104, SEA-67, CMA-99. Leur promesse n'est donc pas jugée. | toujours là (V25-04), passe de 3 à 15 recettes | `B/Garde.kt`, `B/Feux.kt`, `B/RecetteReprise.kt` | robot |
| V26-04 | robot-banc | gêne | Une recette « en grande police » se joue en grande police (le robot règle la police, ou le dit à Benjamin avant de commencer). | SEA-16 : « à faire avec la grande police (police à 1.0) … puis relance ». | toujours là (V25-07) | `B/RecetteReprise.kt`, `B/Remise.kt` | robot |
| V26-05 | robot-banc | moyen | Quand une recette demande le Mode simple, le choix du mode s'ouvre et le robot passe en Simple. | SEA-63, SEA-70 : « le mode Simple ne s'ouvre pas (nothing tagged mode_card_simple after 3000 ms) » ; carnet « sortie de l'appli (0 s) » trois fois pour chacune, notées « interrompu par l'utilisateur » (sortie de l'appli pendant l'essai : à trancher, robot ou geste sur le téléphone). | nouveau | `B/InAppDriver.kt`, `B/RecetteReprise.kt` ; lu : `A/ui/ModeChoice.kt` | à trancher |
| V26-06 | robot-banc | moyen | Sur Rythme, la grille des pas est à l'écran (au-dessus du Guide) et le robot lit sa place. | SONS-19, SONS-22, TUTOA-53 : « « step_cells » est hors de l'écran : sa place ne se lit pas ». | nouveau ; à voir avec T12-18 (grille sous la barre du Guide) | `B/RecetteReprise.kt` ; lu : `A/rhythm/RhythmScreen.kt`, `A/guide/GuideNav.kt` | à trancher |
| V26-07 | robot-banc | moyen | Le robot trouve le bouton d'ouverture de la première partie dans « Parties ». | DIALOG-38, DIALOG-62, SEA-34 : « « part_open_0 » introuvable (nothing tagged part_open_0 after 10000 ms) ». Capture SEA-15 du même écran : les parties à bouts (Drop, Break, Montée) montrent « Voir les bouts » et une flèche. | nouveau | `B/RecetteReprise.kt` ; lu : `A/session/SessionScreen.kt` | à trancher |
| V26-08 | robot-banc | gêne | Chaque pad de Pad Live porte son nom, lisible à l'écran et par le robot. | LP-02 : « « padlive_name_1 » sans texte ». | nouveau ; à voir avec T12-84 (bouton sans nom) | `A/padlive/PadLiveScreen.kt` ; `B/RecetteReprise.kt` | à trancher |
| V26-09 | robot-banc | moyen | À l'étape « Am7 en mesure 3 » du tuto, le bouton d'action du tuto est là et le robot le touche. | SONS-49 : « « tuto_do » introuvable (nothing tagged tuto_do after 10000 ms) » ; noté non concluant dans le tableau des feux, non mesuré au verdict. | nouveau | `B/RecetteReprise.kt` ; lu : `A/tuto/TutoPanel.kt` | à trancher |

## Appli (et à trancher)

| id | catégorie | gravité | phrase d'acceptation (vue de l'utilisateur) | preuve (ce que le rapport a lu) | lien v25 | zone / fichiers probables | qui |
| --- | --- | --- | --- | --- | --- | --- | --- |
| V26-10 | son-moteur | grave | Quand un morceau Techno, Acid Techno ou Pop joue et que je suis sur l'écran Structure, le son ne fait aucun trou et aucun bloc audio ne dépasse 70 % du temps. | 15 recettes : pire bloc vrai 77 à 98 % (98 % sur SEA-31), plus long écart entre deux blocs 2,7 à 3,8 blocs (jusqu'à 15,3 ms pour un tampon de 8 ms, DIALOG-07 et TUTOA-47) ; styles techno, acid_techno et pop (DIALOG-73, nouveau style touché). Compteur de trous (`xruns`) à 2 pendant les 40 lectures de CMA-99, 0 ailleurs ; crête −1,2 dB ; LUFS −12,5 à −8,7. | toujours là (V25-03), plus fort (v25 : 81 à 86 %) | `C/Engine.cpp`, `C/Mixer.cpp`, `C/Effects.cpp`, `C/Sequencer.h` (mesurer d'abord) ; `A/session/TimelineScreen.kt` si l'écran vole du temps au son | appli |
| V26-11 | tuto | grave | Au chapitre 2 du tuto Techno Pro, quand le texte annonce le kit, je vois la carte du kit (télécharger, ou « Mettre ces sons ») ; s'il n'y a pas de carte, le texte ne m'en parle pas. | TUTOB-31, TUTOA-21, TUTOA-24, TUTOA-16 : « « tuto_kit » n'apparaît pas ». Capture TUTOA-16 : chapitre 2/16 « Le kick et le grondement », texte « Si la carte du kit Techno s'affiche, elle télécharge les vrais sons… », aucune carte. | toujours là (V25-05) ; TUTOA-16 s'ajoute (non mesuré en v25) | `A/tuto/TutoPanel.kt` (`TutoKitCard`), `A/tuto/TutoController.kt` | à trancher |
| V26-12 | guide | grave | Quand le guide me dit de générer la ligne Acid, je vois sa carte avec le bouton nommé, et l'étape ne se coche qu'une fois la ligne générée. | SEA-72 : « « guide_card_start.bassline » n'apparaît pas » ; écran Batterie d'un projet neuf (`part_header`, `rhythm`, pads), même lecture qu'en v25. | toujours là (V25-06) | `A/guide/GuidePanel.kt`, `A/guide/GuideViewModel.kt`, `A/guide/GuideChecks.kt` ; côté robot `B/RecetteReprise.kt` | à trancher |
| V26-13 | interface-écran | moyen | Sur la bienvenue, un seul toucher sur « Plus tard » la ferme. | Note du robot au début : « « Plus tard » touché, la bienvenue reste : nouveau toucher ». | toujours là (V25-08) | `A/onboarding/Welcome.kt` ; côté robot `B/InAppDriver.kt` | à trancher |
| V26-14 | tuto | grave | Dans l'étape des courbes, le tuto parle d'une partie qui existe dans mon morceau ; s'il me propose de la créer, il me dit clairement où faire l'étape sinon. | CMA-47 : « tuto_text » dit « À toi : automatise la « Coupure » de la 303 sur le Drop… », le robot attendait « Morceau ». Capture : chapitre 9/12 « Le geste du filtre », « Il n'y a pas de partie « Drop » dans ton morceau : cette étape se fait dedans. » (« dedans » sans dire où), bouton « Créer la partie « Drop » ». | nouveau (non mesuré en v25) | `A/tuto/TutoPanel.kt` (l. 1733), `A/tuto/TutoController.kt` | appli |
| V26-15 | son-moteur | grave | Quand je touche un son dans la Bibliothèque de sons, je l'entends tout de suite et la liste ne saute pas. | DIALOG-16 : « pas de son 3 s après le départ (crête 2.1162998E-6) » ; écran `library`, `library_play`. | nouveau (non mesuré en v25) | `A/library/LibraryScreen.kt`, `A/library/SoundShelfBrowser.kt` ; côté robot `B/Garde.kt` | à trancher |
| V26-16 | interface-écran | gêne | Quand je choisis une famille (Kicks, Stabs…), la liste montre les sons de cette famille, pas le dernier dossier ouvert. | Captures DIALOG-16 (« Pour le pad 1 (Kick 3) », puce Kicks choisie) et LP-29 (puce « Stabs et hoovers ») : la liste montre le dossier « Fête » (Klaxon de DJ, Sifflet, Sirène…). | nouveau ; proche de T12-34 (liste ouverte sur la mauvaise famille) | `A/library/SoundShelfBrowser.kt` | appli |
| V26-17 | son-moteur | moyen | Dans Pad Live, ▶ Jouer fait entendre la musique dans les 3 secondes, et « Fin » de l'enregistrement du set l'arrête. | LP-05, LP-32, LP-09 : « pas de son 3 s après le départ » (crêtes 4,2e-14, 1,6e-14, 5,1e-19) ; écran `padlive`, `padlive_play`. LP-05 et LP-32 ne parlent pas du son (grille, filtre) : la garde a peut-être coupé avant le geste (famille V26-03). En v25, LP-28 (Pad Live) passait. | nouveau (non mesurés en v25) | `A/padlive/PadLiveScreen.kt`, `A/padlive/PadLiveController.kt` ; côté robot `B/Garde.kt` | à trancher |
| V26-18 | interface-écran | gêne | Quand je touche un pad vide « + » dans Pad Live, on me propose des sons que je peux écouter, pas seulement une liste de noms. | LP-29 : « pas de son 3 s après le départ (crête 0.0) ». Capture : feuille « Changer le son, le pad live 1 », liste de noms avec ☆ et « Poser », aucun bouton pour écouter. | nouveau (non mesuré en v25) | `A/ui/AppRoot.kt` (`padlive_pick`), `A/library/SoundShelfBrowser.kt` | à trancher |
| V26-19 | interface-écran | gêne | Quand je touche le « + » à côté d'une partie, je comprends qu'il ajoute une répétition (« ×N » visible), ou il ajoute une partie. | SEA-15 : « « part_repeats_0 » dit « null », pas « ^× » ». Capture : seules « A · Intro » (− ×2 +) et « M · Fin » (− ×1 +) ont un compteur ; les parties à bouts (Drop, Break, Montée) n'en ont pas. | nouveau (non mesuré en v25) | `A/session/SessionScreen.kt` ; côté robot `B/RecetteReprise.kt` (quelle partie viser) | à trancher |

## Compte

| catégorie | bloquant | grave | moyen | gêne | total |
| --- | --- | --- | --- | --- | --- |
| robot-banc | 1 | 2 | 4 | 2 | 9 |
| son-moteur | 0 | 2 | 1 | 0 | 3 |
| tuto | 0 | 2 | 0 | 0 | 2 |
| guide | 0 | 1 | 0 | 0 | 1 |
| interface-écran | 0 | 0 | 1 | 3 | 4 |
| **total v26** | **1** | **7** | **6** | **5** | **19** |

Liens : toujours là 8 (V25-02, 03, 04, 05, 06, 07, 08 ; V26-01 prolonge V25-01) ; nouveaux 11 ; défauts réparés côté robot : V25-01 (domino du choix du tuto).

## Recettes réussies en v26 (première mesure, non mesurées en v25)

TUTOB-57, DIALOG-47, SEA-28, LP-61, SEA-65, DIALOG-93, SEA-14, SEA-64, SEA-66, DIALOG-140, SEA-02, SEA-10, SEA-33, SEA-51, SEA-68, LP-04, LP-47, LP-12 (18). « Réussi » au sens du rapport ; « corrigé » seulement après constat d'un testeur neuf.
