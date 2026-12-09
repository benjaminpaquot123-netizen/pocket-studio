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

## Tour 12, moitié A (lots A à C, 8 sièges)

Source : `docs/audits/ultra/sieges/tour-12/moitie-a/RAPPORT.md` (branche `eq/tour-12-a`, tête e4423dea), code testé 3c6abd3a5 (le même que v25). Sièges : Aa fr, Ab ja, Ac ar 130 %, Ba de, Bb hi, Bc pt-BR tablette, Ca ko, Cb en. Buts atteints 22/24.

Conversion des gravités des sièges : `contourne-N` = moyen, `finition` = gêne (aucun « grave » ni « bloquant » dans la moitié A). `banc?` = le siège soupçonne le banc : « qui » vaut alors `à trancher`. Doublons fusionnés : la source cite chaque siège.

### Appli

| id | catégorie | gravité | phrase d'acceptation (vue de l'utilisateur) | preuve | sources | zone / fichiers probables | qui |
| --- | --- | --- | --- | --- | --- | --- | --- |
| T12-01 | export | moyen | Si je quitte (retour arrière) pendant un partage ou un export, je le retrouve en cours, ou un message clair me dit qu'il continue en arrière-plan ou qu'il a été arrêté. | Aa : partage bloqué à 33 % après un retour, impossible à rouvrir, disparaît sans rien dire sur « Arrêter » (`banc?: temps`). Cb : l'accueil dit « ■ Stopped · Your song is saved. » alors que l'export continue ; rien sur l'accueil ne montre l'export en cours. | T12 Aa, Cb | `A/export/ShareSongUi.kt`, `A/export/ExportService.kt`, `A/export/ShareSheet.kt` | à trancher |
| T12-02 | export | moyen | Quand je touche Annuler pendant un partage, il s'arrête et je reviens à l'écran d'avant. | Aa : « Annuler » laisse le partage à 100 % (`banc?: temps`). | T12 Aa | `A/export/ShareSongUi.kt`, `A/export/ShareSong.kt` | à trancher |
| T12-03 | export | gêne | Je vois ⤴ en haut à droite pour partager. | Aa : pas de ⤴ (promesse P027 non tenue). | T12 Aa | `A/ui/TopBar.kt`, `A/export/ShareSongUi.kt` | appli |
| T12-04 | guide | gêne | Je vois les vérifications avant le bouton Partager, et « Tout est fait » quand tout est bon. | Aa : vérifications cachées sous « ↓ La suite », « Tout est fait… » n'apparaît jamais (P039 non tenue). | T12 Aa | `A/guide/GuidePanel.kt` (« Tout est fait »), `A/export/ExportCheck.kt` | appli |
| T12-05 | son-moteur | gêne | Le volume annoncé est le même partout (guide, mix, partage). | Aa : −8,5 puis −9,6 annoncés (`banc?: son`). | T12 Aa | `A/mixer/MasterLoudness.kt`, `A/export/Loudness.kt`, `A/export/TargetReach.kt` | à trancher |
| T12-06 | tuto | moyen | La consigne du tuto suit l'étape où je suis, et ce qu'elle nomme est visible. | Ab : la consigne reste sur « コード », le curseur メロディ est caché. | T12 Ab | `A/tuto/TutoPanel.kt`, `A/tuto/TutoController.kt` | appli |
| T12-07 | tuto | moyen | Quand je touche l'indice, le piano roll montre la note visée. | Ab : toucher l'indice ne fait pas défiler le piano roll. | T12 Ab | `A/tuto/TutoController.kt`, `A/synth/PianoRoll.kt` (lu) | appli |
| T12-08 | tuto | moyen | La carte repliée d'un chapitre dit ce que j'ai fait dans ce chapitre. | Ab : elle n'affiche que « exemple sauté ». | T12 Ab | `A/tuto/TutoPanel.kt` | appli |
| T12-09 | tuto | moyen | Après la dernière case d'une étape, le tuto me dit la suite de l'étape (compteur ou message). | Ca : après les 2 cases du kick, plus de compteur ni de message ; il faut deviner « 2마디로 바꾸기 » (P059). | T12 Ca | `A/tuto/TutoController.kt`, `A/tuto/TutoPanel.kt` | appli |
| T12-10 | tuto | moyen | Les cases des notes douces se posent déjà douces, ou la consigne me le dit en entier avant que je tape. | Ca : ghost notes « o, 35% » posées à 100 %, à adoucir une par une (contourne-15) ; consigne de départ coupée (« 계속 읽기 »). | T12 Ca | `A/tuto/TutoController.kt`, `A/tuto/TutoReadability.kt`, `A/rhythm/RhythmScreen.kt` | appli |
| T12-11 | tuto | gêne | À la fin d'un chapitre, je vois un bouton pour passer au suivant, et l'ancien message s'en va. | Ab : « écoute l'exemple » reste, pas de bouton 次の章 (P059, réserve). | T12 Ab | `A/tuto/TutoPanel.kt` | appli |
| T12-12 | tuto | gêne | Une étape que j'ai faite est marquée comme faite par moi, même après un retour. | Ca : après un retour puis « 다음 단계 », le tuto dit que le morceau « avait déjà » ce qu'il fallait (P059). | T12 Ca | `A/tuto/TutoController.kt`, `A/tuto/TutoResume.kt` | appli |
| T12-13 | tuto | gêne | Après un mauvais bouton ou un mauvais choix, le tuto me dit quoi faire (par exemple quelle gamme il faut). | Ab : aucun indice après un mauvais bouton. Ca : F 메이저 au lieu de F 마이너, aucun message. | T12 Ab, Ca | `A/tuto/TutoController.kt` | appli |
| T12-14 | tuto | gêne | Écouter l'exemple ne change rien à mon morceau. | Ab : 例を聴く renomme un pad et allume 元に戻す (Annuler). | T12 Ab | `A/tuto/TutoController.kt` | appli |
| T12-15 | tuto | gêne | Le bouton porte le nom que la consigne lui donne. | Ab : bouton « コピー », consigne « 次の小節にコピー ». | T12 Ab | `A/tuto/TutoPanel.kt` ; textes `I/ja/` | appli |
| T12-16 | tuto | gêne | Dans le choix du tuto, le bouton pour commencer est visible sans dérouler. | Ca : « 배울래요 » caché sous « ↓ 4개 더 » (hésitation, écrans 2-3). | T12 Ca | `A/tuto/TutoPanel.kt` (choix du tuto) | appli |
| T12-17 | interface-écran | gêne | La feuille « Tonalité » montre ce qui est choisi, et l'en-tête suit mon choix. | Ca : feuille « 곡의 키 » rouverte sans F ni 메이저 marqués ; en-tête « F · 메이저 » après 마이너. | T12 Ca | à localiser (feuille de tonalité, `A/session/SongChords.kt` ?) | appli |
| T12-18 | guide | moyen | Je vois tout l'écran au-dessus de la barre du Guide : grille des notes entière, boutons des pads entiers (même en police 130 %). | Ac : boutons des pads coupés en deux par la barre du guide (police 130 %). Ba : grille des notes cachée sous la barre du Guide. | T12 Ac, Ba | `A/guide/GuidePanel.kt`, `A/ui/AppRoot.kt` (place réservée) | appli |
| T12-19 | guide | moyen | « ↓ La suite » me montre la suite de la page. | Ac : « ↓ المزيد » fait défiler le guide, pas la page. | T12 Ac | `A/guide/GuidePanel.kt`, `A/guide/GuideNav.kt` | appli |
| T12-20 | guide | moyen | Quand le guide me dit de toucher une partie, je la vois à l'écran. | Ac : « اضغط على جزء » mais rien à toucher. | T12 Ac | `A/guide/GuideNav.kt`, `A/guide/GuideGlow.kt` | appli |
| T12-21 | guide | gêne | Après « Continuer », l'ancien bandeau « Fait » ne revient pas. | Ba : « Erledigt » revient après « Weiter » (`banc?: temps`). | T12 Ba | `A/ui/DoneBar.kt`, `A/guide/GuidePanel.kt` | à trancher |
| T12-22 | interface-écran | moyen | Le bandeau « Nouveau son / Annuler » ne cache jamais la barre du haut. | Ba : « Neuer Sound / Abbrechen » couvre la barre du haut (`banc?: temps`). | T12 Ba | `A/ui/AppRoot.kt` (bandeaux), `A/ui/UnderTopBar.kt` | à trancher |
| T12-23 | interface-écran | gêne | En Mode simple, je vois 4 onglets, sans mixage. | Ac : 5 onglets dont المكس (P025 non tenue). | T12 Ac | `A/ui/AppSpaces.kt`, `A/ui/Spaces.kt` | appli |
| T12-24 | texte-langue | gêne | Les textes du Mode simple n'ont ni nombre faux (« 5 onglets ») ni mot de pro. | Ac : « 5 تبويبات », jargon pro (P015 non tenue) ; « باد/المكس ». | T12 Ac | `I/ar/`, textes du Mode simple | appli |
| T12-25 | texte-langue | gêne | Les noms de sons, de pistes, de sélections et de fichiers sont dans ma langue. | Restés en français : Doublure (Ac, Ba, Cb, jusque dans le nom du fichier exporté), Texture, Nappe 1 · Sélection Drill (coupé), Impact (Ac) ; Sélection House, Voix découpées, Voix 1 (Ba) ; Sélection Trap / Voix : ad-libs rap (Bb). | T12 Ac, Ba, Bb, Cb | `M/StyleRecipes.kt` (généré, jamais à la main : passer par son générateur), `M/SoundLibrary.kt`, `I/<langue>/` | appli |
| T12-26 | texte-langue | gêne | Tous les textes sont justes dans ma langue (pas de mot anglais ou français, pas de doublon, pas de pluriel faux). | ja : パートイントロ 2 sans guillemets, スタブ défini deux fois, « 上のバッジ » invisible, deux noms pour le morceau ; ar : حشوة ; de : « 1 Sounds », « Abbrechen » pour « Rückgängig » ; hi : « Latency » ; pt-BR : « Som de: Synth » ; ko : « two-step » (écran 28). | T12 Ab, Ac, Ba, Bb, Bc, Ca | `I/ja/`, `I/ar/`, `I/de/`, `I/hi/`, `I/pt-BR/`, `I/ko/` ; `A/ui/Plurals.kt` | appli |
| T12-27 | interface-écran | gêne | Aucun mot coupé en deux à la ligne. | Ab : « かん/たん » coupé sur deux lignes. | T12 Ab | à localiser | appli |
| T12-28 | interface-écran | gêne | Les réglages gauche/droite se lisent dans le bon ordre, aussi en écriture de droite à gauche. | Ac : L 30 / R 45 mélangés en arabe. | T12 Ac | `A/mixer/` (panoramique) | appli |
| T12-29 | interface-écran | gêne | Une nouvelle partie porte un nom lisible. | Ac : nouvelle partie nommée seulement « N ». | T12 Ac | `A/session/PartSheet.kt`, `A/session/SessionScreen.kt` | appli |
| T12-30 | interface-écran | gêne | Si le tempo tapé est trop grand, un message me le dit. | Ab : le champ s'arrête à 3 chiffres sans rien dire. | T12 Ab | `A/ui/TempoSheet.kt` | appli |
| T12-31 | interface-écran | gêne | Je vois la note du haut du piano roll en entier. | Ab : note du haut coupée. | T12 Ab | `A/synth/PianoRoll.kt` | appli |
| T12-32 | interface-écran | gêne | Vider une piste me demande confirmation ou se défait d'un geste. | Ba : « Leeren » efface 8 notes sans confirmation. | T12 Ba | `A/synth/SynthScreen.kt`, `A/synth/PianoRoll.kt` | appli |
| T12-33 | interface-écran | moyen | Le panneau des réglages du son reste ouvert tant que je règle, et toucher son titre le rouvre. | Bc (tablette) : « AJUSTES DO SOM » se replie tout seul, le titre ne le rouvre pas. | T12 Bc | `A/synth/SynthScreen.kt` | appli |
| T12-34 | interface-écran | gêne | La liste des sons s'ouvre sur la famille du son que je règle. | Bc : la liste montre Baixos au lieu de Leads ou Favoritos. | T12 Bc | `A/library/SoundShelfBrowser.kt` | appli |
| T12-35 | interface-écran | gêne | Je peux mettre un son en favori d'une étoile ☆. | Bc : pas de ☆ (le rapport compte pourtant P086 « tenue » : à trancher par un test). | T12 Bc | `A/library/SoundShelfBrowser.kt` | à trancher |
| T12-36 | interface-écran | gêne | Après ✕ dans le champ du nom, je peux taper le nom tout de suite. | Bc : le champ perd le curseur après ✕ (`banc?: clavier`). | T12 Bc | `A/ui/NameField.kt` | à trancher |
| T12-37 | sauvegarde-projet | moyen | Si je quitte pendant l'enregistrement, l'appli me prévient ou l'arrête. | Bb : un retour arrière laisse l'enregistrement tourner en cachette (P007, réserve). | T12 Bb | `A/record/RecordBar.kt`, `A/audiotracks/AudioTracksScreen.kt` | appli |
| T12-38 | sauvegarde-projet | moyen | Quand Annuler efface ma prise, le message le dit clairement et dit comment la retrouver. | Bb : message flou « पूर्ववत: ऑडियो ट्रैक ». | T12 Bb | `A/record/Takes.kt`, `M/History.kt` (libellés d'annulation) | appli |
| T12-39 | texte-langue | gêne | L'aide de l'écran voix parle de ce que je vois. | Bb : aide sur une grille, absente de l'écran voix. | T12 Bb | `A/audiotracks/AudioTracksScreen.kt`, `A/help/` | appli |
| T12-40 | interface-écran | gêne | Dans le mixage, je ne vois que les pistes que j'ai, ou je comprends d'où elles viennent. | Bb : piste « Acid 303 » inconnue. | T12 Bb | `A/mixer/MixerScreen.kt`, `A/mixer/SimpleMix.kt` | appli |
| T12-41 | export | gêne | Le résumé « Avancé » dit le format choisi. | Cb : FLAC affiché, WAV choisi. | T12 Cb | `A/export/ExportOptions.kt` | appli |
| T12-42 | export | gêne | Dans Mes exports, « Plus récent d'abord » met le plus récent en haut, chacun avec sa vraie heure. | Cb : le plus ancien en haut, toutes les heures à 4:20 PM. | T12 Cb | `A/export/MyExports.kt` | appli |
| T12-43 | export | gêne | Si les bits changent quand je décoche « Piste par piste », un mot me le dit. | Cb : 32-bit float devient 24 bits sans rien dire (P101). | T12 Cb | `A/export/ExportOptions.kt` | appli |
| T12-44 | export | gêne | L'aide de l'export dit ce qui est proposé en piste par piste et cite mes pistes (ou reste générique). | Cb : l'aide promet fondus et silences, absents en piste par piste (P099) ; elle cite « drums, acid, synth, remix », qui ne sont pas les pistes du morceau. | T12 Cb | `A/export/ExportOptions.kt`, `A/rhythm/StemExports.kt` (lu) | appli |
| T12-45 | export | gêne | Je trouve l'export piste par piste sans chercher : « Plus de fichiers » dit où il mène. | Cb : « More files » ne dit pas qu'il mène au piste par piste ; l'option est sous « Advanced » (hésitations écrans 5 et 10). | T12 Cb | `A/export/ShareSongUi.kt`, `A/export/ExportOptions.kt` | appli |

### Robot et banc

| id | catégorie | gravité | phrase d'acceptation | preuve | sources | zone / fichiers probables | qui |
| --- | --- | --- | --- | --- | --- | --- | --- |
| T12-46 | robot-banc | moyen | `BenchTutoAmeneeKitOfferTest#theChapterIsReached[fr pro]` passe à chaque passage, ou il est inscrit au registre des instables avec son lot banc. | Self-test du lot C : rouge (« amenée tuto:techno:3 : le tuto n'est jamais venu »), vert à la relance, vert aux lots A et B sur le même code. Absent de `INSTABLES.md` : à inscrire par le chef. Même chapitre et même carte que V25-05 : à regarder ensemble. | T12 lot C | `T/human/Bench*.kt` (amenée du tuto), `docs/audits/ultra/INSTABLES.md` (chef) | robot |
| T12-47 | robot-banc | moyen | Un siège ne lance que human-act : toute autre commande sur ses sorties est refusée ou signalée par la sortie de siège. | Bc : grep, head, cat, rm sur ses sorties (« Broken pipe ») ; Ca : lecture de 2 captures, grep, cat, ls, tail. La sortie de siège a quand même dit « 0 fichier hors des sièges ». | T12 Bc, Ca | `scripts/human-tester.sh`, script de sortie de siège | robot |
| T12-48 | robot-banc | gêne | La vue texte du banc montre chaque ligne une fois, et les notes pointées. | Ab : lignes doublées, notes pointées absentes du texte. | T12 Ab | `T/human/HumanTester.kt` (vue texte) | robot |
| T12-49 | robot-banc | gêne | Un export au banc finit en temps raisonnable (pas 215 s figé à 100 %, pas 2400 s au temps réel pour 8 pistes). | Aa : export figé à 100 % environ 215 s ; Ab : environ 40 s ; Cb : piste par piste au temps réel du banc, environ 40 « attends », environ 2400 s. À trancher : horloge du banc, ou export lent dans l'appli (alors lot export). | T12 Aa, Ab, Cb | horloge du banc (`T/human/`), sinon `A/export/ExportService.kt` | à trancher |
| T12-50 | robot-banc | gêne | Un écran s'affiche sans qu'il faille `attends 5`. | Bb : écran 8 vide jusqu'à `attends 5`. | T12 Bb | `T/human/HumanTester.kt` (attente de l'écran) | à trancher |

### Compte de la moitié A

| catégorie | bloquant | grave | moyen | gêne | total |
| --- | --- | --- | --- | --- | --- |
| tuto | 0 | 0 | 5 | 6 | 11 |
| export | 0 | 0 | 2 | 6 | 8 |
| interface-écran | 0 | 0 | 2 | 12 | 14 |
| guide | 0 | 0 | 3 | 2 | 5 |
| texte-langue | 0 | 0 | 0 | 4 | 4 |
| sauvegarde-projet | 0 | 0 | 2 | 0 | 2 |
| son-moteur | 0 | 0 | 0 | 1 | 1 |
| robot-banc | 0 | 0 | 2 | 3 | 5 |
| **total moitié A** | **0** | **0** | **16** | **34** | **50** |

Le rapport compte 15 « contourne » et 35 « finitions » par siège ; après fusion des doublons (barre du guide Ac + Ba, retour pendant l'export Aa + Cb, erreurs du tuto Ab + Ca, textes non traduits sur 4 sièges, aide de l'export) et ajout des incidents du banc et des hésitations, la base compte 50 lignes.

Liens avec v25 : T12-46 (amenée du kit du tuto) touche le même chapitre que V25-05 ; aucun autre doublon.

## Tour 12, moitié B

Absente à la limite de 18:10 (heure belge, 2026-12-09) : la branche `eq/tour-12-b` n'a que les fiches des sièges (Da à Fb) et le lot D en cours, pas de `RAPPORT.md`. Tri fini sans elle ; ses défauts seront à fondre ici (T12-51 et suivants) par un tri suivant.
