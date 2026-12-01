# Plan du tour 10 : réparer tout ce qui est connu (appli, son, tuto)

Écrit le 2026-12-01 par un lecteur-trieur (aucun code de l'appli touché), sur la tête d'intégration
`ccr-80af1a1b-mn0wec` = `59b13ad4f`. Demande de Benjamin (2026-12-01) : un plan complet pour réparer en
autonomie toutes les erreurs connues, jouable par plusieurs discussions en parallèle sans conflit de fichiers.

Sources lues : `docs/PROGRESS.md`, `docs/audits/ultra/EN-COURS.md`, `docs/RETOURS.md` (retours non faits),
`docs/REVIEW.md`, `docs/PROMESSES.md`, `docs/TESTS-REELS.md`, `docs/audits/ultra/tour-9-tri/`, les séries tuto
0.22.1 (`docs/audits/ultra/sieges/tuto-0.22.1-*`), le balayage du tuto, les rapports 0.22.1, les `@KnownDefect`
du code, les issues GitHub ouvertes (une seule, n° 60, une PR d'essai : aucun bug). Chaque défaut ci-dessous a
été revu dans le code de l'intégration (tuto : dans `eq/paquet-tuto` `d52d9c6d9`, qui entre avant le lot tuto).

Abréviations de chemins : `A/` = `app/src/main/java/com/pocketstudio/app/`, `T/` = `app/src/test/java/com/pocketstudio/app/`,
`M/` = `project-model/src/main/kotlin/com/pocketstudio/model/`, `MT/` = `project-model/src/test/kotlin/com/pocketstudio/model/`,
`R/` = `project-model/src/main/resources/`, `C/` = `engine/src/main/cpp/core/`, `EJ/` = `engine/src/main/java/com/pocketstudio/engine/`,
`U/` = `ui-components/src/main/java/com/pocketstudio/ui/`.

## 1. En une page

- **94 défauts ouverts**, en 6 lots : son 8, pads et lumières 11, édition 9, coquille 9, banc et CI 12, tuto 45.
- **À lancer tout de suite, en parallèle** : L1 son-sortie, L2 pads-lumières, L3 édition, L4 coquille ; et L5 banc-CI
  comme cinquième discussion (décision du 2026-12-01 : toujours cinq discussions au travail).
- **Ensuite** : L6 tuto, dès que `eq/paquet-tuto` est entré dans l'intégration (le tuto est une seule zone, un lot à la fois).
- **Paquets** : P1 = L5 + L1 ; P2 = L2 + L3 + L4 ; P3 = L6 seul (contrôle par un débutant neuf) ; puis la grande
  vérification (CI complète + testeurs neufs) et un tour de correction.
- Aucun fichier n'est dans deux lots. Les fichiers des trois branches en vol (`eq/paquet-tuto`, `eq/paquet-kick`,
  `eq/kicks-libres-moteur`) ne sont dans aucun lot tant qu'elles ne sont pas entrées (liste au § 4.2).
- « Corrigé » ne se dira qu'après constat d'un testeur neuf ; d'ici là : « tenté ».

## 2. Défauts ouverts, dédoublonnés, par zone

Gravité : B = bloquant, G = grave, M = moyen, F = finition. « Où » = l'endroit vu dans le code (à confirmer par le rejeu).

### 2.1 Son et moteur (lot L1, 8 défauts)

| Id | Gr. | Phrase d'acceptation (vue de l'utilisateur) | Source | Où |
| --- | --- | --- | --- | --- |
| SON-1 | G | Quand je lance puis j'arrête la lecture dix fois de suite, je n'entends aucun craquement. | RETOURS (priorité n° 1 de Benjamin) ; « tenté » CI 646 et 650, jamais reproduit au banc | `C/OutputFade.h`, `engine/src/main/cpp/android/AudioHost.cpp` (ouverture, fermeture, reprise du flux) |
| SON-2 | G | Quand je tape un pad, j'entends le son tout de suite : l'aller-retour mesuré passe sous 70 ms (82 ms aujourd'hui), ou le journal dit pourquoi le téléphone l'impose. | Rapports 0.22.1 (9, 10), EN-COURS « LOT R910 » | `AudioHost.cpp:36-40, 62-88` (48 kHz forcé + conversion, exclusif demandé, partagé obtenu), `A/report/EngineHealth.kt` |
| SON-3 | M | Après un passage chargé, le retard du son revient à la normale dans la minute : le tampon ne reste pas grossi pour toujours. | EN-COURS « PAQUET SON SORTIE » (« sans jamais rétrécir ») | `AudioHost.cpp:556-571` (BufferTuner) |
| SON-4 | M | Je n'entends jamais de « radio d'à côté » (bruit étranger) pendant qu'un morceau joue ; sinon la cause est écrite et mesurée. | `docs/RETOURS.md:269`, inexpliqué | à reproduire (`scripts/live-bench.sh`), puis `AudioHost.cpp` |
| T10-CPU | G | Les neuf styles les plus lourds (phonk, liquid, reggaeton, industrial, drill, deep house, jungle, grime, jump up) jouent sans trou : aucun bloc ne coûte plus de 100 % du temps disponible. | `docs/TESTS-REELS.md` (pire bloc 130 %, trou de 5,51 blocs) | coupable non trouvé : mesurer d'abord (banc hôte par style) |
| T10-OPENSL | F | Sur un téléphone en OpenSL, la ligne « Santé du son » ne dit pas « aucun trou » sans le savoir : elle dit « non mesuré ». | Relecture du lot son | `A/report/EngineHealth.kt:31, 106` (`info.xruns`) |
| T10-PAD6 | M | Dans le Live, le pad 6 s'entend aussi fort que ses voisins (crête 0,034 aujourd'hui contre 0,47 à 0,57). | `docs/TESTS-REELS.md` | à trier : son ou branchement du pad |
| T10-LOFI | M | En lofi, le volume ne baisse pas tout seul à 4 s et à 9 s (ou la baisse est voulue et l'alerte du banc l'accepte par écrit). | `scripts/live-bench.sh`, alertes FONDU | à trier : effet voulu ou défaut |

### 2.2 Pads, défi, lumières (lot L2, 11 défauts)

| Id | Gr. | Phrase d'acceptation | Source | Où |
| --- | --- | --- | --- | --- |
| ANIM-1 | M | Pendant un enregistrement, le voyant rouge clignote sans ralentir l'écran (pas commun de 33 ms). | EN-COURS « PAQUET EXPORT ÉCRANS » (restent animées à chaque image) | `A/record/RecordBar.kt:192-194` |
| ANIM-2 | M | Dans Pad Live, les pads qui pulsent ne font pas ramer le téléphone. | idem | `A/padlive/PadLiveScreen.kt:248-249, 610` |
| ANIM-3 | M | Le mode Fête anime ses lumières sans à-coups. | idem | `A/padlive/PartyMode.kt:144-145` |
| ANIM-4 | M | Le défi anime ses points sans à-coups. | idem | `A/padlive/Challenge.kt:516-520` |
| ANIM-5 | M | L'écran Acid anime son pas courant sans à-coups. | idem | `A/acid/AcidScreen.kt:498-502` |
| ANIM-6 | M | Le halo du guide brille sans ralentir l'écran. | idem | `A/guide/GuideGlow.kt:67-72` |
| REV-8 | M | Le test des lumières mesure vraiment la cadence (il rougit si une animation repasse à chaque image). | `docs/REVIEW.md` | `T/perf/LightsFramePaceTest.kt` (peut être vert par défaut sous Robolectric) |
| T5-DEFI-COULEURS | G | Dans le défi, chaque point a la couleur d'un seul pad : je sais lequel taper. | `@KnownDefect` `T/human/Tour5AppProof4Test.kt:243` | `A/session/LivePadsFullScreen.kt` (`livePadColor`), `A/padlive/Challenge.kt` |
| T5-DEFI-TENDANCE | M | Quatre touches à 500 ms d'écart sur un défi à 90 BPM ne sont pas dites « trop lentes ». | `@KnownDefect` `T/padlive/ChallengeControllerTest.kt:177` | `M/PadChallenge.kt` |
| T5-DEFI-ECOUTE | M | Une touche sur le temps qui suit le dernier coup de l'exemple est comptée. | `@KnownDefect` `T/padlive/ChallengeControllerTest.kt:220` | `M/PadChallenge.kt` |
| LIVE-200 | F | Dans le Live à 200 %, le sous-titre du compteur se lit en entier. | Tour 9, finitions L8 | `A/live/LiveScreen.kt:904` (`live_counter`) |

### 2.3 Édition : synthé, piano roll, découpe, Mix (lot L3, 9 défauts)

| Id | Gr. | Phrase d'acceptation | Source | Où |
| --- | --- | --- | --- | --- |
| ANIM-8 | M | Dans le piano roll, la tête de lecture avance sans à-coups et sans faire ramer. | EN-COURS « PAQUET EXPORT ÉCRANS » | `A/synth/PianoRoll.kt:938-940` |
| F115 | F | Les noms de touches et de mesures se lisent sans se chevaucher, même à 200 %. | Tri tour 9 | `A/synth/PianoRoll.kt`, `A/synth/ScaleKeys.kt` |
| F142 | F | Après un enregistrement, l'espacement du synthé revient à la normale. | Tri tour 9 = REVIEW n° 10 | `A/synth/SynthScreen.kt:435-448` (`recordTall`) |
| D06a | B | En 360 dp à 200 %, les notes en pointillé à poser se voient au-dessus du panneau du tuto. | Tri tour 9 (reste de D06), côté piano roll | `A/synth/PianoRoll.kt` (`TutoRollHint`) |
| N22 | M | Quand je pose un accord dans le piano roll, je l'entends. | Série tuto 4 (N22) | `A/synth/PianoRoll.kt` (à rejouer d'abord) |
| U27 | F | La note mise en avant est bien celle que je dois toucher, pas sa voisine. | Série tuto 4 (U27) | `A/synth/PianoRoll.kt` (à rejouer d'abord) |
| F139 | F | L'écran de découpe ne défile que vers le message du moment. | Tri tour 9 = REVIEW n° 9 | `A/remix/CutScreen.kt:240-245` (`arrived`) |
| CACHE-B20 | M | Quand je touche « Voir le réglage », l'envoi de réverbe est à l'écran. | `@KnownDefect` `T/nav/HiddenDefectsGuardTest.kt:102` | `A/mixer/AutomationCard.kt` (`send_0_0`) |
| T35 | F | Dans le Mix en Avancé à 200 %, le titre se lit en entier. | Reste tuto connu (fiche du chef) | `A/mixer/MixerScreen.kt:224, 623` (`WholeTitle` existe : probablement réglé, capture à faire) |

### 2.4 Coquille : démarrage, barre du haut, Structure, partage (lot L4, 9 défauts)

| Id | Gr. | Phrase d'acceptation | Source | Où |
| --- | --- | --- | --- | --- |
| R205 | M | Au lancement, je passe du logo à l'accueil sans voir le studio clignoter entre les deux. | `docs/RETOURS.md:205` | `A/ui/AppRoot.kt:431, 870-873` (`rememberLaunchGate`), `A/onboarding/LaunchChoice.kt`, `Welcome.kt` |
| F105 | M | L'indicateur du haut nomme la partie que j'édite, avec ses mesures en entier, et ▶ part de cette partie. (Comprend T31 « Intro mesure 1/128 ».) | Tri tour 9, série tuto 4 | `A/ui/TopBar.kt`, `A/ui/PartHeader.kt`, `A/rhythm/RhythmViewModel.kt` |
| F106 | M | La phrase d'aide de la Structure se lit sous la barre du haut, même avec 8 parties en Avancé. | Tri tour 9 | `A/session/SessionScreen.kt`, `A/ui/TopBar.kt` |
| F107 | F | Le nom du projet et « Enregistré » tiennent dans la barre. | Tri tour 9 | `A/ui/RenameProjectBar.kt`, `A/ui/TopBar.kt` |
| F131 | G | Retour ferme d'abord la feuille ou l'éditeur ouvert ; il ne sort du projet qu'en dernier. | Tri tour 9 | `A/ui/AppRoot.kt` (`homeBack`) |
| V10 | M | À 200 %, les onglets du bas se lisent en entier pendant un tuto. | Séries tuto (reste de T2) | `A/ui/AppRoot.kt` (barre d'onglets) |
| N18 | M | En créant un morceau, on me demande mon niveau (aussi en Pro), et « House » se voit sans faire défiler. | Série tuto 4 (N18) | `A/library/WizardScreen.kt` ou `A/projects/NewProjectPage.kt` (à rejouer d'abord) |
| N23 | F | La feuille d'export se lit bien : contraste d'au moins 4,5 pour 1 (2,85 aujourd'hui). | Série tuto 4 (N23) | `A/export/ShareSheet.kt` |
| T10-M4A | F | Mon export M4A dure la même durée que le WAV, à 0,02 s près (0,06 s de trop aujourd'hui). | `docs/TESTS-REELS.md` | `A/export/AacEncoder.kt`, `A/export/CodecPump.kt` |

### 2.5 Banc, tests et CI (lot L5, 12 défauts)

| Id | Gr. | Phrase d'acceptation (vue du chef et des équipes) | Source | Où |
| --- | --- | --- | --- | --- |
| B1 | G | Le pré-vol affiche l'état de la CI (aujourd'hui toujours vide). | Relecture du banc | `scripts/bench/pre-vol.sh:113` lit « ci_build » + espace, `scripts/bench/ci-etat.sh:81` écrit une tabulation |
| B2 | M | Un job sauté (Packs) n'est pas compté rouge, et un `gh` en panne donne « inconnu », pas le silence. | idem | `scripts/bench/ci-etat.sh:32-36` (`state_of`) |
| B3 | M | Le test du portail passe aussi sur un clone coupé. | EN-COURS (L9) | `scripts/bench/test_portail4.py` |
| B4 | M | `Coquille2SeatTest.p5` donne le même verdict 20 fois de suite. | EN-COURS (L9) | `T/ui/Coquille2SeatTest.kt` |
| B5 | M | Les captures instables ne changent plus d'un passage à l'autre : `shell_audio_pages_end_*`, `130_land_nav_sheet_share`, `sons_synth_take`, `share_overrun_*`, `tempo_sheet`, `nl_tempo_sheet`, `tracks`. | CI récentes | `T/ScreenshotTest.kt`, `T/UiScaleScreenshotTest.kt`, `T/I18nScreenshotTest.kt` (horloge, attentes) |
| B6 | M | `RemixSongEverywhereTest` ne rougit plus au hasard (rouge sur un commit de texte seul, CI 46587830857, lot 4/6). | CI | `T/remix/RemixSongEverywhereTest.kt:84` (`awaitTag("stem_…_vocals")`) |
| B7 | M | `aMelodyTakeLeftForPadLiveIsKept` : la cause du rouge est prouvée (appli ou banc) et réglée du bon côté. | EN-COURS | `T/human/Tour5…Test.kt` (banc) ; si c'est l'appli : une ligne au chef |
| B8 | M | Le juge du banc n'a plus de trous sans propriétaire (134 aujourd'hui) : chacun est bouché ou écrit comme voulu. | `scripts/bench/fiche.sh`, portail | `scripts/bench/` |
| B9 | F | L'écran « 24 parties occupées » est connu du banc (`screenLines`). | Relecture du banc | `T/human/` |
| B10 | M | « Nightly real use » a tourné sur la tête d'intégration et son résultat est dans `docs/TESTS-REELS.md` (aujourd'hui : seulement main `608b7f7a1`, dernier vert le 2026-11-30). | CLAUDE.md, TESTS-REELS | `.github/workflows/nightly.yml` (lancement à la main par le chef au rangement de P1) |
| B11 | M | Chaque job de la CI finit en moins de 30 minutes, c'est mesuré sur trois CI ; les 6 lignes de `docs/decisions/tour-9-ci-rapide.md` sont dans `docs/DECISIONS.md`. | PROMESSES, CLAUDE.md « CI rapide » | `scripts/ci/shards.py` (mesure ; `ci.yml` est en vol : ne pas y toucher avant l'entrée de `eq/paquet-kick`) |
| B12 | F | Les 4 captures « Tous les pads » ne diffèrent plus. | `docs/PROMESSES.md` l. 16 | `app/screenshots/`, `T/ScreenshotTest.kt` |

### 2.6 Tuto (lot L6, 45 défauts, une seule zone)

Tranche a : la validation des étapes (22).

| Id | Gr. | Phrase d'acceptation | Source | Où |
| --- | --- | --- | --- | --- |
| D03 | B | Quand je touche « Montre-moi » sur une étape acid, l'éditeur 303 s'ouvre avec la ligne écrite, et cette ligne valide l'étape. | Tri tour 9 | `A/tuto/TutoController.kt:415, 647, 697, 810`, `M/tuto/TutoKind.kt:415-433`, `M/tuto/TutoChecks.kt:1023-1030, 1329`, `R/tutos/acid_house.json`, `acid_techno.json`, `acidcore.json` |
| D07 | B | Quand je règle detune ou glide comme demandé, l'étape se valide ; « Montre-moi » ne remet pas la valeur à zéro. | Tri tour 9 | `TutoChecks.kt:653, 669, 1490`, `TutoKind.kt:596-600` |
| V1 | G | Quand j'arrive à l'étape « variation » sans rien toucher, elle n'est pas cochée ; elle se coche après mon propre changement (16 étapes, 11 styles). | Balayage du tuto (« déjà fait » faux) ; reste de S67 | `M/tuto/TutoPlay.kt:129-130` (`takenBack`) |
| V2 | G | Quand je pose 1 seule case de shaker sur les 4 demandées, l'étape n'est pas cochée ; à 4, elle l'est. (Comprend « validée 1 sur n ».) | `docs/RETOURS.md` (« maracas »), balayage | `TutoKind.kt:642-644` (`DrumsChanged`, `any`) |
| V3 | G | Quand je pose les bonnes notes toutes à la même force alors que la consigne en demande une plus douce (ou plus forte), l'étape reste ouverte et me dit laquelle changer ; une fois la nuance faite, elle se coche. (8 étapes : basse amapiano, liquid, pop, tech house ; nappe disco, lofi ; lead disco, jersey club.) | Fiche du chef, balayage (« vélocité ») | `TutoKind.kt:462-471`, `TutoChecks.kt:912-916` (`notesExact` ne lit que la hauteur et le départ), `TutoController.kt` (aide « reste à adoucir ») |
| D18 | G | En reggaeton, chapitre 12 : quand je touche 3 cases de timbales à la suite juste avant le dernier temps, l'étape se coche, sans case « ×4 ». | Tri tour 9 | `TutoKind.kt:752-760`, `TutoChecks.kt:994, 1003`, `R/tutos/reggaeton.json` |
| S17 | G | « Je le fais » sur l'étape de note longue fait la note une fois et valide, sans tourner en boucle. | Tri tour 9 (seconde moitié) | `TutoChecks.kt`, `TutoController.kt:647` (`doIt`) |
| D05 | G | Le pad nommé dans la consigne est celui qui est vérifié ; un roulement posé sur le dernier temps au lieu de l'endroit demandé ne valide pas. | Tri tour 9 | `M/StarterWizard.kt:43-47, 63`, `TutoChecks.kt:803` (`laneMatches`), `R/tutos/*.json` |
| REV-1 | M | « Je le fais » sur l'étape de courbe n'efface pas la courbe que j'ai déjà dessinée. | `docs/REVIEW.md` | `TutoChecks.kt:1641-1646` (`withPartCurve`) |
| REV-2 | M | Un test du tuto qui ne trouve pas sa cible rougit, il ne passe pas en silence. | `docs/REVIEW.md` | `T/human/TutoAnchor.kt:16, 26` (`skipped = {}`) et ses appelants `T/tuto/T9*.kt` |
| REV-3 | M | Le test du parcours rougit si un bouton du tuto ne fait rien (aujourd'hui il passe quand l'étape est déjà faite). | `docs/REVIEW.md` | `T/tuto/TutoJourneyTest.kt:506-509` |
| JT-1 | M | `TutoJourneyTest` (jump up) donne le même verdict 20 fois de suite. | CI | `T/tuto/TutoJourneyTest.kt` |
| F031 | M | En Facile, une frappe douce ou un accent demandé se vérifie comme en Pro, ou la consigne ne le demande pas. | Tri tour 9 (au chef : option recommandée = ne pas le demander en Facile) | `TutoChecks.kt:831, 838` |
| F032 | M | En synthwave, le tom demandé se pose sur une ligne qui s'appelle « Tom », pas « Rim ». | Tri tour 9 | `R/tutos/synthwave.json`, `M/StarterWizard.kt` |
| F020 | M | Quand la consigne passe à l'action suivante, le compteur d'étape avance aussi. | Tri tour 9 | `A/tuto/TutoPanel.kt`, `TutoChecks.kt` |
| N16 | M | Le compteur « Encore N notes » compte toutes les notes demandées, pas seulement les lignes visibles (chapitre 7 Pro : 9 accords, 4 visibles). | Série tuto 4 ; reste de D06 côté panneau | `TutoChecks.kt` (compteur de notes), `TutoPanel.kt` |
| N14 | M | Après une frappe adoucie, le tuto me dit ce qui reste à faire (il ne reste pas muet). | Série tuto 4 (peut-être réglé par l'aide « reste à adoucir » : rejouer) | `TutoController.kt` |
| N21 | F | La ligne du clap porte son nom dans la grille du tuto. | Série tuto 4 | `A/rhythm/RhythmScreen.kt` (à rejouer d'abord) |
| #116 | M | « Je le fais » ouvre le bon écran (le Mix, pas les effets de Sons) ; vérifié dans les 14 langues. | Rapport 0.22.1 n° 116 (italien) | `TutoController.kt` (cible de l'étape) |
| D15 | M | Je ne peux pas passer l'exemple sans l'avoir écouté. | Tri tour 9 (garde « Tour 9, T1 » déjà posée `TutoController.kt:366-369` : rejeu seulement) | rejeu |
| V11 | M | T24, T26 et T38 des séries : rejoués par un débutant neuf, chacun est constaté réglé ou rouvert avec sa capture. | Séries tuto (deux lectures contraires) | rejeu d'abord |
| MIN-5 | F | Une case hors écran ne s'adoucit pas sans mon geste ; l'aide change de langue avec l'appli en cours d'étape. | Relecture du lot 5 | `TutoController.kt`, `TutoChecks.kt` (`leftToLater`) |

Tranche b : le panneau et les textes (23).

| Id | Gr. | Phrase d'acceptation | Source | Où |
| --- | --- | --- | --- | --- |
| V4 | G | Sur un écran étroit (360 dp, pliable) à 200 % comme à 130 %, en français, allemand et japonais, je vois les cases à remplir au-dessus du panneau du tuto. (= T9-JA, recouvre T38.) | Balayage (« grille cachée » 20, « consigne dépliée » 3), CI | `A/tuto/TutoPanel.kt`, `A/rhythm/RhythmScreen.kt` (`gridInSight`) ; test rouge existant `T/tuto/T9PanelTargetTest.kt` (japonais) |
| D06b | B | En 360 dp à 200 %, le panneau laisse voir les notes à poser ; en Pro, « Reste à jouer » est aligné. | Tri tour 9 (reste de D06), côté panneau | `TutoPanel.kt` (`lowRoom`) |
| D17 | G | Toucher « Télécharger le kit UK Garage » charge le kit ou affiche une erreur claire. | Tri tour 9 (douteux banc : vérifier hors banc d'abord) | `TutoPanel.kt:442-458`, `A/ui/AppRoot.kt:2634` (si la faute est là : après l'entrée de L4) |
| D16 | G | À la fin d'un tuto, je ne lis plus la promesse « pistes séparées » (24 tutos, 14 langues). | Tri tour 9 (décidé : corriger les textes) | `R/tutos/*.json`, `R/i18n/*/tuto*.json` |
| SWIPE | M | Un glissement vertical sur le panneau replié ne fait pas défiler la page derrière. | Tour 9, reste de L12 | `TutoPanel.kt` |
| REVENIR | F | « Revenir à l'étape » n'apparaît pas quand il n'y a plus d'étape (avec son test). | Tour 9, reste de L13 | `TutoPanel.kt` |
| ANIM-7 | M | L'anneau qui montre la case à toucher pulse sans faire ramer. | EN-COURS « PAQUET EXPORT ÉCRANS » | `TutoPanel.kt:2037-2039, 2173-2175` |
| HT-FIN | F | En hard techno, la percussion à poser est nommée dans la consigne. | Balayage | `R/tutos/hard_techno.json` (vers la ligne 357) |
| N12 | F | La consigne de l'intro dit le bon nombre de mesures (8 ou 16, comme le morceau). | Série tuto 4 | `R/tutos/*.json` |
| N13 | F | En arabe, les chiffres et la courbe du panneau sont dans le bon sens. | Série tuto 4 | `TutoPanel.kt` |
| N15 | M | L'avertissement de « Suivant » ne remplace pas la consigne : je peux encore la lire. | Série tuto 4 | `TutoPanel.kt` |
| N17 | F | La consigne du swing donne une valeur que le réglage accepte (33 % écrit, 55 à 80 % possible). | Série tuto 4 | `R/tutos/*.json` |
| N19 | F | En chinois, « piano roll » porte le même nom dans le tuto et dans l'appli. | Série tuto 4 | `R/i18n/zh-CN/tuto*.json` |
| N20 | M | En arrivant au chapitre 5, le panneau du chapitre 4 est refermé. | Série tuto 4 | `TutoController.kt` |
| T8 | F | La grille ne bouge pas toute seule pendant que je lis la consigne. | Série tuto (à rejouer d'abord) | `RhythmScreen.kt`, `TutoPanel.kt` |
| N3 | F | Aucune case barrée sans explication dans la grille du tuto. | Série tuto (à rejouer d'abord) | `RhythmScreen.kt` |
| N6 | F | Un seul bouton « Copier » à l'écran pendant l'étape de copie. | Série tuto (à rejouer d'abord) | `TutoPanel.kt` |
| FIN-1 | F | « Montre-moi » dure assez pour voir le geste (5 étapes trop courtes). | Balayage | `TutoController.kt` |
| FIN-2 | F | Les consignes tiennent dans le panneau à 100 % (180 trop longues). | Balayage | `R/tutos/*.json`, `R/i18n/*/tuto*.json` |
| FIN-3 | F | Le nom cité dans la consigne existe à l'écran (51 noms absents). | Balayage | `R/tutos/*.json` |
| FIN-4 | F | Aucun texte du tuto n'est coupé (35) : `TutoReadabilityBudgetTest` est vert. | Balayage, CI | `A/tuto/TutoReadability.kt`, `T/tuto/TutoReadabilityBudgetTest.kt`, textes |
| V10b | M | À 200 %, la consigne du chapitre 11 et le bouton « Partager » du tuto se lisent en entier. | Séries tuto (reste de T2), côté panneau | `TutoPanel.kt` |
| F041 | F | Abandonné au tour 9 : le chef dit s'il se rouvre ; sinon il sort de la liste. | Tri tour 9 | au chef |

## 3. Les lots

Règles communes (elles s'ajoutent aux fiches de `docs/AIDE-FUSIONS-TESTS.md` et au boost éco) :
- Branche `eq/tour-10-<lot>` partie de la tête d'intégration du moment. Hors de sa liste de fichiers, on ne touche à rien : une ligne au chef.
- Rejeu d'abord pour tout bloquant ou grave ; commit « rouge: sujet » puis « vert: même sujet » ; tests ciblés seulement ; self-test du banc ; relecture neuve en dernier commit ; un seul message au chef (« fini <sha> » ou « bloqué »).
- Tests neufs dans des fichiers neufs préfixés `Tour10<Lot>…Test.kt` (jamais dans le fichier de test d'un autre lot). Un fichier de test existant n'appartient qu'au lot qui le cite.
- Captures : un lot ne réenregistre que les écrans qu'il a changés ; `app/screenshots/` n'appartient à personne (conflit = réenregistré et regardé au rangement, `docs/CARTE-CODE.md` § 3). Captures regardées en entier, sans la pastille de retours.
- Textes neufs : dans un fichier `R/i18n/<langue>/tour10<lot>.json` à soi (14 langues) et sa ligne dans `I18n.AREAS` (conflit = garder les deux lignes). Les fichiers `tuto*.json` sont au seul lot tuto.
- `docs/audits/ultra/verdicts.tsv` : chaque lot ne change que les lignes de ses `@KnownDefect` (lignes distinctes, conflit = garder les deux).
- `U/Pace.kt` : en lecture pour tous (`rememberMovingFade`, `withInfiniteMovingFrame`, modèle `A/ui/TopBar.kt:682-695`) ; seul L2 peut y ajouter une aide.
- Thread audio : aucune allocation, aucun verrou, aucun log, aucun appel JNI dans le callback (L1 surtout).

### L1 son-sortie (8 défauts, § 2.1) : tout de suite
- **Fichiers** : `engine/src/main/cpp/android/AudioHost.cpp`, `AudioHost.h`, `C/OutputFade.h`, `A/report/EngineHealth.kt`, `engine/host-tests/outputfade_tests.inc`, `engine/host-tests/buffertuner_tests.inc`, un script de mesure neuf `scripts/bench/cout-blocs.sh`.
- **Ne pas toucher** (en vol) : `engine/host-tests/engine_tests.cpp`, `studio_tests.inc`, `CMakeLists.txt`, `C/DrumKit.*`, `C/StudioVoices.h`, `C/FreeKicks.*`, `EJ/NativeEngine.kt`, `M/PadVoices.kt`, `M/StudioDrums.kt`. Si le coupable de T10-CPU, T10-PAD6 ou T10-LOFI est dans l'un d'eux : mesure et preuve écrites, une ligne au chef, la correction part après l'entrée des kicks.
- **Ordre** : mesurer avant de corriger (T10-CPU : coût par bloc et par style ; SON-2 : part du micro, part de la sortie, essai sans 48 kHz forcé ; SON-1 et SON-4 : reproduction par `scripts/live-bench.sh`, 10 départs-arrêts).
- **Tests qui prouvent la fin** : `./scripts/host-tests.sh` (cas neufs : le tampon rétrécit après N blocs sans trou ; fondu à chaque ouverture, fermeture et reprise ; aucun bloc > 100 % sur les 9 styles, seuil écrit) ; `./gradlew :app:testDebugUnitTest --tests 'com.pocketstudio.app.report.*'` ; `./scripts/live-bench.sh` sur les 9 styles, lofi et le pad 6 (aucune alerte fondu, silence ou saut non voulue).
- **Constat final** : SON-1, SON-2 et SON-4 ne se constatent que sur le téléphone de Benjamin (un test demandé dans la conversation, un à la fois).

### L2 pads-lumières (11 défauts, § 2.2) : tout de suite
- **Fichiers** : `A/padlive/PadLiveScreen.kt`, `PartyMode.kt`, `Challenge.kt`, `M/PadChallenge.kt`, `A/session/LivePadsFullScreen.kt`, `A/record/RecordBar.kt`, `A/acid/AcidScreen.kt`, `A/guide/GuideGlow.kt`, `A/live/LiveScreen.kt`, `U/Pace.kt`, `T/perf/LightsFramePaceTest.kt`, `T/live/BlinkPaceTest.kt`, `T/padlive/ChallengeControllerTest.kt`, `T/human/Tour5AppProof4Test.kt`.
- **Ne pas toucher** : `A/ui/TopBar.kt` (L4), `A/synth/*` (L3), `A/tuto/*` (L6).
- **Tests** : `./gradlew :app:testDebugUnitTest --tests 'com.pocketstudio.app.perf.LightsFramePaceTest' --tests 'com.pocketstudio.app.live.BlinkPaceTest' --tests 'com.pocketstudio.app.padlive.*' --tests 'com.pocketstudio.app.human.Tour5AppProof4Test'` ; `./gradlew :project-model:test --tests '*PadChallenge*'`. REV-8 d'abord : le test de cadence doit rougir sur une animation à chaque image avant de servir de preuve aux six ANIM. Les trois `@KnownDefect` du défi s'enlèvent (le garde dit « no longer fails »). Capture du Live à 200 %.

### L3 édition (9 défauts, § 2.3) : tout de suite
- **Fichiers** : `A/synth/PianoRoll.kt`, `ScaleKeys.kt`, `SynthScreen.kt`, `A/remix/CutScreen.kt`, `A/mixer/AutomationCard.kt`, `A/mixer/MixerScreen.kt`, `T/nav/HiddenDefectsGuardTest.kt`.
- **Ne pas toucher** : `A/tuto/TutoPanel.kt` et `T/tuto/*` (L6 : D06a se prouve par un test neuf `Tour10EditionRollHintTest`, pas dans `T9PanelTargetTest`), `A/ui/AppRoot.kt` (L4), `U/Pace.kt` (L2).
- **Tests** : `./gradlew :app:testDebugUnitTest --tests 'com.pocketstudio.app.synth.*' --tests 'com.pocketstudio.app.nav.HiddenDefectsGuardTest' --tests 'com.pocketstudio.app.mixer.*' --tests 'com.pocketstudio.app.remix.Tour10*'` ; captures : piano roll à 200 % (français, allemand), Mix en Avancé à 200 % (T35 : si le titre est entier, le défaut se ferme par la capture, sans code) ; `@KnownDefect` CACHE-B20 enlevé. N22 et U27 : rejeu d'abord, « pas reproduit » s'écrit avec la capture.

### L4 coquille (9 défauts, § 2.4) : tout de suite
- **Fichiers** : `A/ui/AppRoot.kt`, `TopBar.kt`, `PartHeader.kt`, `RenameProjectBar.kt`, `A/onboarding/LaunchChoice.kt`, `Welcome.kt`, `A/session/SessionScreen.kt`, `A/rhythm/RhythmViewModel.kt`, `A/library/WizardScreen.kt`, `A/projects/NewProjectPage.kt`, `A/export/ShareSheet.kt`, `AacEncoder.kt`, `CodecPump.kt`.
- **Ne pas toucher** : `A/rhythm/RhythmScreen.kt` et `A/tuto/*` (L6), `A/mixer/*` (L3), `A/session/LivePadsFullScreen.kt` (L2), `A/export/ExportService.kt` (durée d'export, tenté, à constater).
- **Tests** : `./gradlew :app:testDebugUnitTest --tests 'com.pocketstudio.app.ui.Tour10*' --tests 'com.pocketstudio.app.onboarding.*' --tests 'com.pocketstudio.app.session.*' --tests 'com.pocketstudio.app.export.*'` ; F131 : rejeu d'abord (feuille ouverte, éditeur ouvert, tuto ouvert, puis Retour) ; R205 : test qui lit la première image après le logo ; F105, F106, F107, V10 : captures 360 dp à 130 % et 200 %, 8 parties en Avancé ; N23 : contraste mesuré ; T10-M4A : durée du M4A contre le WAV.

### L5 banc-CI (12 défauts, § 2.5) : tout de suite, cinquième discussion (rôle banc, ne touche pas l'appli)
- **Fichiers** : `scripts/bench/pre-vol.sh`, `ci-etat.sh`, `test_portail4.py`, `fiche.sh`, `scripts/ci/shards.py`, `T/ui/Coquille2SeatTest.kt`, `T/remix/RemixSongEverywhereTest.kt`, `T/ScreenshotTest.kt`, `T/UiScaleScreenshotTest.kt`, `T/I18nScreenshotTest.kt`, `T/human/HumanTester.kt` et les fichiers `T/human/Tour5*Test.kt` sauf `Tour5AppProof4Test.kt` (L2), `.github/workflows/nightly.yml`.
- **Ne pas toucher** : `.github/workflows/ci.yml`, `scripts/soak.sh` (en vol, `eq/paquet-kick`), `T/human/TutoAnchor.kt` et `T/tuto/*` (L6), tout `app/src/main`.
- **Tests** : `scripts/bench/selftest.sh` vert ; chaque réparation du banc a son test rouge avant, vert après ; `python3 scripts/bench/test_portail4.py` sur un clone coupé ; `python3 scripts/ci/shards.py policy` ; B4, B5, B6 : 20 passages de suite du test seul, 0 rouge ; B7 : preuve par un test sans banc. B10 et la copie des décisions (B11) : gestes du chef au rangement de P1.

### L6 tuto (45 défauts, § 2.6) : dès que `eq/paquet-tuto` est entré ; un seul lot ouvert, deux tranches à la suite dans la même discussion
- **Fichiers** : `A/tuto/TutoController.kt`, `TutoPanel.kt`, `TutoReadability.kt`, `TutoResume.kt`, `M/tuto/*` (`TutoChecks.kt`, `TutoKind.kt`, `TutoPlay.kt`, `TutoCourse.kt`), `M/StarterWizard.kt`, `A/rhythm/RhythmScreen.kt`, `R/tutos/*.json`, `R/i18n/*/tuto*.json`, `R/tuto-moment-exceptions.txt`, `T/tuto/*`, `MT/tuto/*` (sauf `TutoCourseTest.kt` tant que `eq/kicks-libres-moteur` n'est pas entré), `T/human/TutoAnchor.kt`, `T/human/BenchTutoAnchorTicksTest.kt`, `T/TutoScreenshotTest.kt`.
- **Ne pas toucher** : `A/synth/PianoRoll.kt` (L3), `A/ui/AppRoot.kt` (L4 ; D17 : si la faute est dans AppRoot, elle se corrige après l'entrée de P2), `M/PadVoices.kt`.
- **Tranche a (validation)** d'abord, commit par défaut ; puis **tranche b (panneau et textes)**. Si la mémoire de la discussion passe 150 k à la fin de la tranche a : elle pousse, écrit « fini a <sha> », et la tranche b part dans une discussion neuve (toujours un seul lot tuto ouvert).
- **Tests** : `./gradlew :project-model:test --tests 'com.pocketstudio.model.tuto.*'` ; `./gradlew :app:testDebugUnitTest --tests 'com.pocketstudio.app.tuto.*'` ; `I18nCatalogTest` ; `scripts/bench/tuto-sweep.sh build/tuto-sweep` : « déjà fait faux » 0, « vélocité » 0, « validée 1 sur n » 0, « grille cachée » 0, « consigne dépliée » 0, « texte coupé » 0 ; `T9PanelTargetTest` (japonais) et `TutoReadabilityBudgetTest` verts ; captures pliable 200 % (japonais, techno chapitre 3).
- **Entrée** : seulement après le rejeu de ses chapitres par un débutant neuf sur la branche du lot (0 chapitre bloqué, 0 grave neuf), puis 6 sièges tuto (3 débutants, 3 pros, modèle `docs/audits/ultra/sieges/tuto-0.22.1-*`) à la grande vérification.

## 4. Ordre de fusion

### 4.1 Paquets (trois lots au plus, une CI par paquet, téléphone simulé compris)
1. **P1 = L5 + L1** : le banc réparé d'abord (le pré-vol et l'état de la CI servent à tous les paquets suivants), avec le son qui ne touche aucun écran. Au rangement : « Nightly real use » lancé à la main sur la tête d'intégration (B10).
2. **P2 = L2 + L3 + L4** : les trois lots d'écrans, aucun fichier commun ; captures réenregistrées et regardées au rangement.
3. **P3 = L6 seul** : le tuto, après son contrôle par un débutant neuf.
4. **Grande vérification** : CI complète + testeurs neufs (au moins un siège par niveau : curieux, débutant motivé, moyen, confirmé, pro) + 6 sièges tuto ; `scripts/bench/selftest.sh` vert avant.
5. **Tour de correction** : un lot par zone qui a des refus, mêmes règles ; liste gelée, on s'arrête quand elle est vide.

Si un lot de P2 traîne, le paquet part sans lui (deux lots) plutôt que d'attendre : le retardataire prend le paquet suivant.

### 4.2 Fichiers en vol, interdits jusqu'à l'entrée de leur branche
- `eq/paquet-tuto` (`d52d9c6d9`) : `A/tuto/TutoController.kt`, `T/tuto/TutoJourneyTest.kt`, `M/tuto/TutoChecks.kt`, `TutoCourse.kt`, `TutoKind.kt`, `R/i18n/*/tuto.json`, `MT/tuto/Tour9TutoSoftWordsTest.kt`.
- `eq/paquet-kick` (`157dcb525`) : `.github/workflows/ci.yml`, `engine/host-tests/engine_tests.cpp`, `studio_tests.inc`, `C/DrumKit.cpp`, `C/StudioVoices.h`, `scripts/soak.sh`.
- `eq/kicks-libres-moteur` (`ce7f6750c`) : `THIRD_PARTY.md`, `engine/host-tests/CMakeLists.txt`, `engine_tests.cpp`, `freekicks_tests.inc`, `studio_tests.inc`, `engine/src/main/cpp/CMakeLists.txt`, `C/DrumKit.*`, `C/FreeKicks.*`, `C/StudioVoices.h`, `EJ/NativeEngine.kt`, `engine/third_party/freekicks.cmake`, `M/PadVoices.kt`, `M/StudioDrums.kt`, `MT/DrumFeelTest.kt`, `MT/tuto/TutoCourseTest.kt`, `scripts/packs/tests/test_no_audio_in_git.py`.

### 4.3 Lancement
- **Maintenant, cinq discussions** : L1, L2, L3, L4, L5 (fiche dans le message d'ouverture, équipes muettes, fermées seules).
- **Dès l'entrée de `eq/paquet-tuto`** : L6 prend la place du premier lot fini.
- **Places libres ensuite** (pour garder cinq discussions sans ouvrir un second lot sur un même fichier) : testeurs neufs qui constatent les « tentés » du § 5, le débutant neuf du tuto, puis les sièges de la grande vérification.

## 5. À faire constater (tentés, à ne pas refaire)

Par un testeur neuf, puis par Benjamin sur son téléphone, un test à la fois dans la conversation :
craquements au départ et à l'arrêt (CI 646, 650) ; premier export puis exports suivants de même durée (ExportSpan) ;
retrait d'une partie ; annuler et rétablir sur un morceau sans partie ; images lentes et lumières (grille de 33 ms) ;
« plantage » à la sortie de l'appli ; reprise vers 20 % ; onglet Mix visible dans le tuto ; « Simple ou Pro ? » sans vide
(`A/ui/ModeChoice.kt:96-98`, `docs/RETOURS.md:204`) ; et, du tour 9 : F136, S30, S34, S56, S76, D01, D02, D04, D08,
D10 à D14, finitions des lots L1, L2, L4, L6, L7, L8.

## 6. Hors plan

- Kicks : `eq/kicks-libres-moteur`, `eq/paquet-kick` (kick creux, afrobeats Post-refrain) : une discussion y travaille.
- `eq/paquet-tuto` : CI en cours ; ses défauts ne sont pas recomptés ici.
- Chantier des sons en pause (Benjamin, 2026-11-28) : `eq/son-integration`, acidcore, packs, parasites des rendus, les rouges du Grand Remplacement (`eq/tour-9-gr-l1b`), les promesses d'écoute et de page privée.
- Promesses d'organisation (BenStudio Test, restes du Robot A2, catalogue de 400 scénarios) et l'idée de branchement MIDI automatique (une fonction neuve, pas un défaut).
- Déjà réglés ou abandonnés, vérifiés : T1, T3, T6, T7, T9, T13 à T15, T19, T21 à T23, T25, T27, T28, T32, T34, T36, T37, N1, N2, N7 à N9, N11, U23, D02, D09, D13, D14 ; T12 (décision), T29 (voulu), T10 et T11 (banc), N10 = T4 ; « Freq shift introuvable » (réglé par R56).

## 7. Doutes à lever par le rejeu, pas par le plan

- T10-CPU : aucun coupable connu. Si la mesure montre la batterie (`C/DrumKit.cpp`, `C/StudioVoices.h`), la correction attend l'entrée des kicks.
- SON-2 : la sortie partagée peut être imposée par le téléphone ; alors l'acceptation devient « le journal le dit, et on a gagné ce qui pouvait l'être ».
- T10-PAD6, T10-LOFI : peut-être voulus ; à trier par la mesure.
- T35, D15, N14, V11 : probablement réglés ; un rejeu les ferme.
- F031 et F041 : une décision du chef (options recommandées écrites dans le tableau).
- Chiffres du balayage (180, 51, 35, 20, 5, 3) : à relire sur un balayage frais de la tête qui contient `eq/paquet-tuto`.

## 8. Critique à l'aveugle

(À remplir après la relecture par un sous-agent neuf.)

## 9. Ce qui n'est pas vert

- Rien de ce plan n'est réparé : 94 défauts ouverts, 0 corrigé, 0 tenté.
- `eq/paquet-tuto`, `eq/paquet-kick` et `eq/kicks-libres-moteur` ne sont pas entrés : L6 attend le premier ; L1 est borné par les deux autres.
- CI de l'intégration : dernière verte connue 46603337585 sur `adf796411` ; les têtes suivantes ne changent que `docs/`.
- « Nightly real use » n'a pas tourné sur l'intégration (B10).
- Quatre `@KnownDefect` encore posés (trois du défi, CACHE-B20) ; deux tests du tuto rouges connus (`T9PanelTargetTest` japonais, `TutoReadabilityBudgetTest`).
