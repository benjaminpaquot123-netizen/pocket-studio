# Plan du tour 10 : réparer tout ce qui est connu (appli, son, tuto)

Écrit le 2026-12-01 par un lecteur-trieur (aucun code de l'appli touché), sur la tête d'intégration
`ccr-80af1a1b-mn0wec` = `59b13ad4f`. Demandes de Benjamin (2026-12-01) : un plan complet pour réparer en
autonomie toutes les erreurs connues, jouable par plusieurs discussions en parallèle sans conflit de fichiers ;
des règles pour que le chef garde toujours cinq discussions au travail sans user le quota (§ 8) ; la revue des
erreurs du passé, chacune avec sa règle et son garde-fou (§ 9 et `docs/audits/ultra/ERREURS-PASSEES.md`).

Sources lues : `docs/PROGRESS.md`, `docs/audits/ultra/EN-COURS.md`, `docs/RETOURS.md` (retours non faits),
`docs/REVIEW.md`, `docs/PROMESSES.md`, `docs/TESTS-REELS.md`, `docs/DECISIONS.md`, `docs/audits/ultra/METHODE-V4.md`,
`BOOST-ECO.md`, `docs/audits/AUDIT-ULTRA.md` § 13, `docs/audits/ultra/tour-9-tri/`, `corrections.tsv`, les séries
tuto 0.22.1 (`docs/audits/ultra/sieges/tuto-0.22.1-*`), le balayage du tuto, les rapports 0.22.1, les
`@KnownDefect` du code, les issues GitHub ouvertes (une seule, n° 60, une PR d'essai : aucun bug). Chaque défaut
ci-dessous a été revu dans le code de l'intégration (tuto : dans `eq/paquet-tuto` `d52d9c6d9`, qui entre avant le lot tuto).

Abréviations de chemins : `A/` = `app/src/main/java/com/pocketstudio/app/`, `T/` = `app/src/test/java/com/pocketstudio/app/`,
`M/` = `project-model/src/main/kotlin/com/pocketstudio/model/`, `MT/` = `project-model/src/test/kotlin/com/pocketstudio/model/`,
`R/` = `project-model/src/main/resources/`, `C/` = `engine/src/main/cpp/core/`, `EJ/` = `engine/src/main/java/com/pocketstudio/engine/`,
`U/` = `ui-components/src/main/java/com/pocketstudio/ui/`.

## 1. En une page

- **91 défauts ouverts**, en 6 lots : son 8, pads et lumières 11, édition 7, coquille 10, banc et CI 12, tuto 43.
  Plus **16 garde-fous** à créer (§ 9 : lot L7, 13 garde-fous ; lot L7b, 3 garde-fous qui touchent `ci.yml`), nés de la revue des erreurs du passé.
- **À lancer tout de suite, cinq discussions** : L1 son-sortie, L2 pads-lumières, L3 édition, L4 coquille, L5 banc-CI.
- **Ensuite, dans l'ordre de la file** (§ 4.3) : balayage frais du tuto, L6 tuto dès que `eq/paquet-tuto` est entré,
  L7 garde-fous dès que L5 est entré, rejeux automatiques des « tentés », écoute en direct.
- **Paquets** : P1 = L5 + L1 ; P2 = L2 + L3 + L4 ; P3 = L6 ; P4 = L7 ; puis la grande vérification et un tour de correction.
- Aucun fichier n'est dans deux lots ouverts en même temps. Les fichiers des trois branches en vol (`eq/paquet-tuto`,
  `eq/paquet-kick`, `eq/kicks-libres-moteur`) ne sont dans aucun lot tant qu'elles ne sont pas entrées (§ 4.2).
- **Constat** (décision du 2026-11-29 : plus aucun testeur IA) : tests ciblés, CI, robot du banc
  (`scripts/bench/tuto-sweep.sh`), écoute en direct (`scripts/live-bench.sh`), puis Benjamin sur son téléphone.
  « Corrigé » ne se dit qu'après ce constat ; d'ici là : « tenté ».

## 2. Défauts ouverts, dédoublonnés, par zone

Gravité : B = bloquant, G = grave, M = moyen, F = finition. « Où » = l'endroit vu dans le code (à confirmer par le rejeu).

### 2.1 Son et moteur (lot L1, 8 défauts)

| Id | Gr. | Phrase d'acceptation (vue de l'utilisateur) | Source | Où |
| --- | --- | --- | --- | --- |
| SON-1 | G | Quand je lance puis j'arrête la lecture dix fois de suite, je n'entends aucun craquement. | RETOURS (priorité n° 1 de Benjamin) ; « tenté » CI 646 et 650, jamais reproduit au banc | `C/OutputFade.h`, `engine/src/main/cpp/android/AudioHost.cpp` (ouverture, fermeture, reprise du flux) |
| SON-2 | G | Quand je tape un pad, j'entends le son tout de suite : l'aller-retour mesuré passe sous 70 ms (82 ms aujourd'hui), ou le journal dit pourquoi le téléphone l'impose. | Rapports 0.22.1 (9, 10), EN-COURS « LOT R910 » | `AudioHost.cpp:36-40, 62-88` (48 kHz forcé + conversion, exclusif demandé, partagé obtenu), `A/report/EngineHealth.kt` |
| SON-3 | M | Après un passage chargé, le retard du son revient à la normale dans la minute : le tampon ne reste pas grossi pour toujours. | EN-COURS « PAQUET SON SORTIE » (« sans jamais rétrécir ») ; revu par la critique | `C/OutputTuning.h` (BufferTuner, « never shrinks »), `AudioHost.cpp:556-571` |
| SON-4 | M | Je n'entends jamais de « radio d'à côté » (bruit étranger) pendant qu'un morceau joue ; sinon la cause est écrite et mesurée. | `docs/RETOURS.md:269`, inexpliqué | à reproduire (`scripts/live-bench.sh`), puis `AudioHost.cpp` |
| T10-CPU | G | Les neuf styles les plus lourds (phonk, liquid, reggaeton, industrial, drill, deep house, jungle, grime, jump up) jouent sans trou : aucun bloc ne coûte plus de 100 % du temps disponible. | `docs/TESTS-REELS.md` (pire bloc 130 %, trou de 5,51 blocs) | coupable non trouvé : mesurer d'abord (banc hôte par style) |
| T10-OPENSL | F | Sur un téléphone en OpenSL, la ligne « Santé du son » ne dit pas « aucun trou » sans le savoir : elle dit « non mesuré ». | Relecture du lot son | `A/report/EngineHealth.kt:31, 106` (`info.xruns`) |
| T10-PAD6 | M | Dans le Live, le pad 6 s'entend aussi fort que ses voisins (crête 0,034 aujourd'hui contre 0,47 à 0,57). | `docs/TESTS-REELS.md` | à trier : son ou branchement du pad |
| T10-LOFI | M | En lofi, le volume ne baisse pas tout seul à 4 s et à 9 s (ou la baisse est voulue et l'alerte du banc l'accepte par écrit). | `scripts/live-bench.sh`, alertes FONDU | à trier : effet voulu ou défaut |

### 2.2 Pads, défi, lumières (lot L2, 11 défauts)

| Id | Gr. | Phrase d'acceptation | Source | Où |
| --- | --- | --- | --- | --- |
| ANIM-1 | M | Pendant un enregistrement, le voyant rouge clignote sans ralentir l'écran (pas commun de 33 ms). | EN-COURS « PAQUET EXPORT ÉCRANS » (restent animées à chaque image) ; revu par la critique | `A/record/RecordBar.kt:192-194` |
| ANIM-2 | M | Dans Pad Live, les pads qui pulsent ne font pas ramer le téléphone. | idem | `A/padlive/PadLiveScreen.kt:248-249, 610` |
| ANIM-3 | M | Le mode Fête anime ses lumières sans à-coups. | idem | `A/padlive/PartyMode.kt:144-145` |
| ANIM-4 | M | Le défi anime ses points sans à-coups. | idem | `A/padlive/Challenge.kt:516-520` |
| ANIM-5 | M | L'écran Acid anime son pas courant sans à-coups. | idem | `A/acid/AcidScreen.kt:498-502` |
| ANIM-6 | M | Le halo du guide brille sans ralentir l'écran. | idem | `A/guide/GuideGlow.kt:67-72` |
| REV-8 | M | Le test des lumières mesure vraiment la cadence (il rougit si une animation repasse à chaque image). | `docs/REVIEW.md` ; DECISIONS 2026-12-01 (vert d'office sous Robolectric) | `T/perf/LightsFramePaceTest.kt` ; modèle qui marche : `T/live/BlinkPaceTest.kt` (boucles extraites, 120 Hz) |
| T5-DEFI-COULEURS | G | Dans le défi, chaque point a la couleur d'un seul pad : je sais lequel taper. | `@KnownDefect` `T/human/Tour5AppProof4Test.kt:243` | `A/session/LivePadsFullScreen.kt` (`livePadColor`), `A/padlive/Challenge.kt` |
| T5-DEFI-TENDANCE | M | Quatre touches à 500 ms d'écart sur un défi à 90 BPM ne sont pas dites « trop lentes ». | `@KnownDefect` `T/padlive/ChallengeControllerTest.kt:177` | `M/PadChallenge.kt` |
| T5-DEFI-ECOUTE | M | Une touche sur le temps qui suit le dernier coup de l'exemple est comptée. | `@KnownDefect` `T/padlive/ChallengeControllerTest.kt:220` | `M/PadChallenge.kt` |
| LIVE-200 | F | Dans le Live à 200 %, le sous-titre du compteur se lit en entier. | Tour 9, finitions L8 | `A/live/LiveScreen.kt:904` (`live_counter`) |

### 2.3 Édition : synthé, piano roll, Mix (lot L3, 7 défauts)

| Id | Gr. | Phrase d'acceptation | Source | Où |
| --- | --- | --- | --- | --- |
| ANIM-8 | M | Dans le piano roll, la tête de lecture avance sans à-coups et sans faire ramer. | EN-COURS « PAQUET EXPORT ÉCRANS » | `A/synth/PianoRoll.kt:938-940` |
| F115 | F | Les noms de touches et de mesures se lisent sans se chevaucher, même à 200 %. | Tri tour 9 | `A/synth/PianoRoll.kt`, `A/synth/ScaleKeys.kt` |
| D06a | B | En 360 dp à 200 %, les notes en pointillé à poser se voient au-dessus du panneau du tuto. | Tri tour 9 (reste de D06), côté piano roll | `A/synth/PianoRoll.kt` (`TutoRollHint`) |
| N22 | M | Quand je pose un accord dans le piano roll, je l'entends. | Série tuto 4 (N22) | `A/synth/PianoRoll.kt` (à rejouer d'abord) |
| U27 | F | La note mise en avant est bien celle que je dois toucher, pas sa voisine. | Série tuto 4 (U27) | `A/synth/PianoRoll.kt` (à rejouer d'abord) |
| CACHE-B20 | M | Quand je touche « Voir le réglage », l'envoi de réverbe est à l'écran. | `@KnownDefect` `T/nav/HiddenDefectsGuardTest.kt:102` | `A/mixer/AutomationCard.kt` (`send_0_0`) |
| T35 | F | Dans le Mix en Avancé à 200 %, le titre se lit en entier. | Reste tuto connu (fiche du chef) | `A/mixer/MixerScreen.kt:224, 623` (`WholeTitle` existe : probablement réglé, capture à faire) |

F139 (découpe) et F142 (espacement du synthé) sont déjà « tentés » dans le code (`A/remix/CutScreen.kt:236-249`,
`A/synth/SynthScreen.kt:446-448`) : ils sont au § 5, à constater.

### 2.4 Coquille : démarrage, barre du haut, Structure, partage, kit (lot L4, 10 défauts)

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
| D17 | G | Toucher « Télécharger le kit UK Garage » charge le kit ou affiche une erreur claire. | Tri tour 9 (douteux banc : vérifier hors banc d'abord) | `A/ui/AppRoot.kt:2656` (`libraryVm.downloadPack`), `A/library/SoundLibraryViewModel.kt:385` |

### 2.5 Banc, tests et CI (lot L5, 12 défauts)

| Id | Gr. | Phrase d'acceptation (vue du chef et des équipes) | Source | Où |
| --- | --- | --- | --- | --- |
| B1 | G | Le pré-vol affiche l'état de la CI (aujourd'hui toujours vide). | Relecture du banc ; revu par la critique | `scripts/bench/pre-vol.sh:113` lit « ci_build » + espace, `scripts/bench/ci-etat.sh:81` écrit une tabulation. Test rouge : la vraie sortie de `ci-etat.sh` donnée à la ligne 113 |
| B2 | M | Un job sauté (Packs) n'est pas compté rouge, et un `gh` en panne donne « inconnu », pas le silence. | idem | `scripts/bench/ci-etat.sh:32-36` (`state_of`) |
| B3 | M | Le test du portail passe aussi sur un clone coupé. | EN-COURS (L9) | `scripts/bench/test_portail4.py` |
| B4 | M | `Coquille2SeatTest.p5` donne le même verdict 20 fois de suite. | EN-COURS (L9) | `T/ui/Coquille2SeatTest.kt` |
| B5 | M | Les captures instables ne changent plus d'un passage à l'autre : `shell_audio_pages_end_*`, `130_land_nav_sheet_share`, `sons_synth_take`, `share_overrun_*`, `tempo_sheet`, `nl_tempo_sheet`, `tracks`. | CI récentes | `T/ScreenshotTest.kt`, `T/UiScaleScreenshotTest.kt`, `T/I18nScreenshotTest.kt` (horloge, attentes) |
| B6 | M | `RemixSongEverywhereTest` ne rougit plus au hasard (rouge sur un commit de texte seul, CI 46587830857, lot 4/6). | CI | `T/remix/RemixSongEverywhereTest.kt:84` (`awaitTag("stem_…_vocals")`) |
| B7 | M | `aMelodyTakeLeftForPadLiveIsKept` : la cause du rouge est prouvée (appli ou banc) et réglée du bon côté. | EN-COURS | `T/human/Tour5…Test.kt` (banc) ; si c'est l'appli : « bloqué » au chef |
| B8 | M | Le juge du banc n'a plus de trous sans propriétaire (134 aujourd'hui) : chacun est bouché ou écrit comme voulu. | `scripts/bench/fiche.sh`, portail | `scripts/bench/` |
| B9 | F | L'écran « 24 parties occupées » est connu du banc (`screenLines`). | Relecture du banc | `T/human/HumanTester.kt:622` (ajout seulement, signature inchangée) |
| B10 | M | « Nightly real use » a tourné sur la tête d'intégration et son résultat est dans `docs/TESTS-REELS.md` (aujourd'hui : seulement main `608b7f7a1`, dernier vert le 2026-11-30). | CLAUDE.md, TESTS-REELS | `.github/workflows/nightly.yml` (lancement à la main par le chef au rangement de P1) |
| B11 | M | Chaque job de la CI finit en moins de 30 minutes, c'est mesuré sur trois CI ; les 6 lignes de `docs/decisions/tour-9-ci-rapide.md` sont dans `docs/DECISIONS.md`. | PROMESSES, CLAUDE.md « CI rapide » | `scripts/ci/shards.py` (mesure ; `ci.yml` est en vol : ne pas y toucher avant l'entrée de `eq/paquet-kick`) |
| B12 | F | Les 4 captures « Tous les pads » ne diffèrent plus. | `docs/PROMESSES.md` l. 16 | `app/screenshots/`, `T/ScreenshotTest.kt` |

### 2.6 Tuto (lot L6, 43 défauts, une seule zone)

Tranche a : la validation des étapes (22).

| Id | Gr. | Phrase d'acceptation | Source | Où |
| --- | --- | --- | --- | --- |
| D03 | B | Quand je touche « Montre-moi » sur une étape acid, l'éditeur 303 s'ouvre avec la ligne écrite, et cette ligne valide l'étape. | Tri tour 9 | `A/tuto/TutoController.kt:415, 647, 697, 810`, `M/tuto/TutoKind.kt:415-433`, `M/tuto/TutoChecks.kt:1023-1030, 1329`, `R/tutos/acid_house.json`, `acid_techno.json`, `acidcore.json` |
| D07 | B | Quand je règle detune ou glide comme demandé, l'étape se valide ; « Montre-moi » ne remet pas la valeur à zéro. | Tri tour 9 | `TutoChecks.kt:653, 669, 1490`, `TutoKind.kt:596-600` |
| V1 | G | Sur une étape « variation » : je fais la variation, elle se coche ; j'annule mon changement, elle se décoche (16 étapes, 11 styles). | Balayage du tuto (« déjà fait » faux) ; reste de S67 ; revu par la critique | `M/tuto/TutoPlay.kt:129-130` (la coche d'une étape `changed:` ne s'enlève jamais) |
| V2 | G | Quand je pose 1 seule case de shaker sur les 4 demandées, l'étape n'est pas cochée ; à 4, elle l'est. (Comprend « validée 1 sur n ».) | Balayage du tour 9, « compte-faux » (house Facile, chapitre 12, étape 3) ; `EN-COURS.md:58` | `TutoKind.kt:642-644` (`DrumsChanged`, `any`) |
| V3 | G | Quand je pose les bonnes notes toutes à la même force alors que la consigne en demande une plus douce (ou plus forte), l'étape reste ouverte et me dit laquelle changer ; une fois la nuance faite, elle se coche. (8 étapes : basse amapiano, liquid, pop, tech house ; nappe disco, lofi ; lead disco, jersey club.) | Fiche du chef, balayage (« vélocité ») | `TutoKind.kt:462-471`, `TutoChecks.kt:912-916` (`notesExact` ne lit que la hauteur et le départ), `TutoController.kt` (aide « reste à adoucir ») |
| D18 | G | En reggaeton, chapitre 12 : quand je touche 3 cases de timbales à la suite juste avant le dernier temps, l'étape se coche, sans case « ×4 ». | Tri tour 9 | `TutoKind.kt:752-760`, `TutoChecks.kt:994, 1003`, `R/tutos/reggaeton.json` |
| S17 | G | « Je le fais » sur l'étape de note longue fait la note une fois et valide, sans tourner en boucle. | Tri tour 9 (seconde moitié) | `TutoChecks.kt`, `TutoController.kt:647` (`doIt`) |
| D05 | G | Le pad nommé dans la consigne est celui qui est vérifié ; un roulement posé sur le dernier temps au lieu de l'endroit demandé ne valide pas. | Tri tour 9 | `M/StarterWizard.kt:43-47, 63`, `TutoChecks.kt:803` (`laneMatches`), `R/tutos/*.json` |
| REV-1 | M | « Je le fais » sur l'étape de courbe n'efface pas ma courbe du morceau entier (reste de F138 : les courbes par scène sont déjà gardées). | `docs/REVIEW.md` ; F138 tenté `094c2f1a` | `TutoChecks.kt` (`withPartCurve`, cas `songPerBeat`) |
| REV-2 | M | Un test du tuto qui ne trouve pas sa cible rougit, il ne passe pas en silence. | `docs/REVIEW.md` | `T/human/TutoAnchor.kt:16, 26` (`skipped = {}`) et ses appelants `T/tuto/T9*.kt` |
| REV-3 | M | Le test du parcours rougit si un bouton du tuto ne fait rien (aujourd'hui il passe quand l'étape est déjà faite). | `docs/REVIEW.md` | `T/tuto/TutoJourneyTest.kt:506-509` |
| JT-1 | M | `TutoJourneyTest` (jump up) donne le même verdict 20 fois de suite. | CI | `T/tuto/TutoJourneyTest.kt` |
| F031 | M | En Facile, une frappe douce ou un accent demandé se vérifie comme en Pro, ou la consigne ne le demande pas. | Tri tour 9 (au chef : option recommandée = ne pas le demander en Facile) | `TutoChecks.kt:831, 838` |
| F060r | M | La piste que la consigne nomme porte ce nom à l'écran (en synthwave, le tom se pose sur une ligne « Tom », pas « Rim »). Reste de F060 : le nom des pistes par la voix de la recette. | Tri tour 9 (`corrections.tsv` : F060 tenté `e458bc72`, reste « padName/kitPad » ; F032 tenté, travail partiel validé) | `R/tutos/synthwave.json`, `M/StarterWizard.kt` |
| F020 | M | Quand la consigne passe à l'action suivante, le compteur d'étape avance aussi. | Tri tour 9 | `A/tuto/TutoPanel.kt`, `TutoChecks.kt` |
| N16 | M | Le compteur « Encore N notes » compte toutes les notes demandées, pas seulement les lignes visibles (chapitre 7 Pro : 9 accords, 4 visibles). | Série tuto 4 ; reste de D06 côté panneau | `TutoChecks.kt` (compteur de notes), `TutoPanel.kt` |
| N14 | M | Après une frappe adoucie, le tuto me dit ce qui reste à faire (il ne reste pas muet). | Série tuto 4 (peut-être réglé par l'aide « reste à adoucir » : rejouer) | `TutoController.kt` |
| N21 | F | La ligne du clap porte son nom dans la grille du tuto. | Série tuto 4 | `A/rhythm/RhythmScreen.kt` (à rejouer d'abord) |
| #116 | M | « Je le fais » ouvre le bon écran (le Mix, pas les effets de Sons) ; vérifié dans les 14 langues. | Rapport 0.22.1 n° 116 (italien) | `TutoController.kt` (cible de l'étape) |
| D15 | M | Je ne peux pas passer l'exemple sans l'avoir écouté. | Tri tour 9 (garde « Tour 9, T1 » déjà posée `TutoController.kt:366-369` : rejeu seulement) | rejeu |
| V11 | M | T24, T26 et T38 des séries : rejoués par le robot du banc, chacun est constaté réglé ou rouvert avec sa capture. | Séries tuto (deux lectures contraires) | rejeu d'abord |
| MIN-5 | F | Une case hors écran ne s'adoucit pas sans mon geste ; l'aide change de langue avec l'appli en cours d'étape. | Relecture du lot 5 | `TutoController.kt`, `TutoChecks.kt` (`leftToLater`) |

Tranche b : le panneau et les textes (21).

| Id | Gr. | Phrase d'acceptation | Source | Où |
| --- | --- | --- | --- | --- |
| V4 | G | Sur un écran étroit (360 dp, pliable) à 200 % comme à 130 %, en français, allemand et japonais, je vois les cases à remplir au-dessus du panneau du tuto. (= T9-JA, recouvre T38.) | Balayage (« grille cachée » 20, « consigne dépliée » 3), CI | `A/tuto/TutoPanel.kt`, `A/rhythm/RhythmScreen.kt` (`gridInSight`) ; test rouge existant `T/tuto/T9PanelTargetTest.kt` (japonais) |
| D06b | B | En 360 dp à 200 %, le panneau laisse voir les notes à poser ; en Pro, « Reste à jouer » est aligné. | Tri tour 9 (reste de D06), côté panneau | `TutoPanel.kt` (`lowRoom`) |
| D16 | G | À la fin d'un tuto, je ne lis plus la promesse « pistes séparées » (24 tutos, 14 langues). | Tri tour 9 (décidé : corriger les textes) | `R/tutos/*.json`, `R/i18n/*/tuto*.json` |
| SWIPE | M | Un glissement vertical sur le panneau replié ne fait pas défiler la page derrière. | Tour 9, reste de L12 | `TutoPanel.kt` |
| REVENIR | F | « Revenir à l'étape » n'apparaît pas quand il n'y a plus d'étape (avec son test). | Tour 9, reste de L13 | `TutoPanel.kt` |
| ANIM-7 | M | L'anneau qui montre la case à toucher pulse sans faire ramer. | EN-COURS « PAQUET EXPORT ÉCRANS » | `TutoPanel.kt:2037-2039, 2173-2175` |
| HT-FIN | F | En hard techno, la percussion à poser est nommée dans la consigne. | Balayage | `R/tutos/hard_techno.json` (vers la ligne 357) |
| N12 | F | La consigne de l'intro dit le bon nombre de mesures (8 ou 16, comme le morceau). | Série tuto 4 | `R/tutos/*.json` |
| N13 | F | En arabe, les chiffres et la courbe du panneau sont dans le bon sens. | Série tuto 4 | `TutoPanel.kt` |
| N15 | M | L'avertissement de « Suivant » ne remplace pas la consigne : je peux encore la lire. | Série tuto 4 | `TutoPanel.kt` |
| N17 | F | La consigne du swing donne une valeur que le réglage accepte (33 % écrit, 55 à 80 % possible). = F091, tenté `644b936e`, déjà dans l'intégration : rejeu d'abord. | Série tuto 4 ; `tour-9-tri/finitions.tsv` (F091) | `R/tutos/*.json` |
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

## 3. Les lots

Règles communes (elles s'ajoutent aux fiches de `docs/AIDE-FUSIONS-TESTS.md` et aux règles du § 8) :
- Branche `eq/tour-10-<lot>` partie de la tête d'intégration du moment. Hors de sa liste de fichiers, on ne touche à rien : « bloqué : il me faut tel fichier » au chef.
- Rejeu d'abord pour tout bloquant ou grave ; commit « rouge: sujet » puis « vert: même sujet » (si le garde-fou automatique de la discussion refuse un commit rouge : test et code dans un seul commit vert, la sortie rouge collée dans le message) ; tests ciblés seulement ; self-test du banc ; relecture neuve en dernier commit ; un seul message au chef (« fini <sha> » ou « bloqué »).
- Tests neufs dans des fichiers neufs préfixés `Tour10<Lot>…Test.kt` (jamais dans le fichier de test d'un autre lot). Un fichier de test existant n'appartient qu'au lot qui le cite.
- Aucun lot ne dépend du test d'un autre lot : chaque lot qui touche une animation écrit son propre test de cadence, sur le modèle de `T/live/BlinkPaceTest.kt` (boucle extraite, jouée à 120 Hz).
- Captures : un lot ne réenregistre que les écrans qu'il a changés ; `app/screenshots/` n'appartient à personne (conflit = réenregistré et regardé au rangement, `docs/CARTE-CODE.md` § 3). Captures regardées en entier, sans la pastille de retours.
- Textes neufs : dans un fichier `R/i18n/<langue>/tour10<lot>.json` à soi (14 langues) et sa ligne dans `I18n.AREAS` (conflit = garder les deux lignes). Les fichiers `tuto*.json` sont au seul lot tuto.
- `docs/audits/ultra/verdicts.tsv` : chaque lot ne change que les lignes de ses `@KnownDefect` (lignes distinctes, conflit = garder les deux).
- `U/Pace.kt` : en lecture pour tous (`rememberMovingFade`, `withInfiniteMovingFrame`, modèle `A/ui/TopBar.kt:682-695`) ; seul L2 peut y ajouter une aide.
- `docs/DECISIONS.md`, `docs/PROGRESS.md`, `docs/REVIEW.md`, `THIRD_PARTY.md` : au chef seul.
- Thread audio : aucune allocation, aucun verrou, aucun log, aucun appel JNI dans le callback (L1 surtout).

### L1 son-sortie (8 défauts, § 2.1) : tout de suite
- **Fichiers** : `engine/src/main/cpp/android/AudioHost.cpp`, `AudioHost.h`, `C/OutputFade.h`, `C/OutputTuning.h`, `A/report/EngineHealth.kt`, `engine/host-tests/outputfade_tests.inc`, `engine/host-tests/buffertuner_tests.inc`, un script de mesure neuf `scripts/bench/cout-blocs.sh`.
- **Ne pas toucher** (en vol) : `engine/host-tests/engine_tests.cpp`, `studio_tests.inc`, `CMakeLists.txt`, `C/DrumKit.*`, `C/StudioVoices.h`, `C/FreeKicks.*`, `EJ/NativeEngine.kt`, `M/PadVoices.kt`, `M/StudioDrums.kt`. Si le coupable de T10-CPU, T10-PAD6 ou T10-LOFI est dans l'un d'eux : mesure et preuve écrites dans le rapport de zone, et la correction part dans un lot L1b après l'entrée des kicks (§ 4.3).
- **Ordre** : la mesure d'avant d'abord, écrite dans le rapport de zone (T10-CPU : coût par bloc et par style ; SON-2 : part du micro, part de la sortie, essai sans 48 kHz forcé ; SON-1 et SON-4 : reproduction par `scripts/live-bench.sh`, 10 départs-arrêts ; afrobeats et lofi : niveau avant le lot).
- **Tests qui prouvent la fin** : `./scripts/host-tests.sh` (cas neufs : le tampon rétrécit après N blocs sans trou ; fondu à chaque ouverture, fermeture et reprise ; aucun bloc > 100 % sur les 9 styles, seuil écrit) ; `./gradlew :app:testDebugUnitTest --tests 'com.pocketstudio.app.report.*'` ; `./scripts/live-bench.sh` sur les 9 styles, lofi et le pad 6 (aucune alerte fondu, silence ou saut non voulue).
- **Limite dite d'avance** : SON-1, SON-2 et SON-4 ne se constatent que sur le téléphone de Benjamin (un test demandé dans la conversation, un à la fois), et trois défauts peuvent dépendre des fichiers des kicks. Le lot peut donc finir avec moins de six corrections prouvées ici : il rend alors des mesures, pas des « tentés » sans preuve.

### L2 pads-lumières (11 défauts, § 2.2) : tout de suite
- **Fichiers** : `A/padlive/PadLiveScreen.kt`, `PartyMode.kt`, `Challenge.kt`, `M/PadChallenge.kt`, `A/session/LivePadsFullScreen.kt`, `A/record/RecordBar.kt`, `A/acid/AcidScreen.kt`, `A/guide/GuideGlow.kt`, `A/live/LiveScreen.kt`, `U/Pace.kt`, `T/perf/LightsFramePaceTest.kt`, `T/live/BlinkPaceTest.kt`, `T/padlive/ChallengeControllerTest.kt`, `T/human/Tour5AppProof4Test.kt`.
- **Ne pas toucher** : `A/ui/TopBar.kt` (L4), `A/synth/*` (L3), `A/tuto/*` (L6), `T/human/Tour5AppProofTest.kt` (L5, le garde des `@KnownDefect` périmés).
- **Tests** : `./gradlew :app:testDebugUnitTest --tests 'com.pocketstudio.app.perf.LightsFramePaceTest' --tests 'com.pocketstudio.app.live.BlinkPaceTest' --tests 'com.pocketstudio.app.padlive.*' --tests 'com.pocketstudio.app.human.Tour5AppProof4Test'` ; `./gradlew :project-model:test --tests '*PadChallenge*'`. REV-8 d'abord : le test de cadence doit rougir sur une animation à chaque image avant de servir de preuve aux six ANIM. Les trois `@KnownDefect` du défi s'enlèvent (le garde dit « no longer fails »). Capture du Live à 200 %.

### L3 édition (7 défauts, § 2.3) : tout de suite
- **Fichiers** : `A/synth/PianoRoll.kt`, `ScaleKeys.kt`, `A/mixer/AutomationCard.kt`, `A/mixer/MixerScreen.kt`, `T/nav/HiddenDefectsGuardTest.kt`.
- **Ne pas toucher** : `A/synth/SynthScreen.kt` et `A/remix/CutScreen.kt` (F142 et F139 tentés, à constater), `A/tuto/TutoPanel.kt` et `T/tuto/*` (L6 : D06a se prouve par un test neuf `Tour10EditionRollHintTest`, pas dans `T9PanelTargetTest`), `A/ui/AppRoot.kt` (L4), `U/Pace.kt` (L2).
- **Tests** : `./gradlew :app:testDebugUnitTest --tests 'com.pocketstudio.app.synth.*' --tests 'com.pocketstudio.app.nav.HiddenDefectsGuardTest' --tests 'com.pocketstudio.app.mixer.*'` ; ANIM-8 : test neuf `Tour10EditionPaceTest` (boucle extraite, 120 Hz) ; captures : piano roll à 200 % (français, allemand), Mix en Avancé à 200 % (T35 : si le titre est entier, le défaut se ferme par la capture, sans code) ; `@KnownDefect` CACHE-B20 enlevé. N22 et U27 : rejeu d'abord, « pas reproduit » s'écrit avec la capture.

### L4 coquille (10 défauts, § 2.4) : tout de suite
- **Fichiers** : `A/ui/AppRoot.kt`, `TopBar.kt`, `PartHeader.kt`, `RenameProjectBar.kt`, `A/onboarding/LaunchChoice.kt`, `Welcome.kt`, `A/session/SessionScreen.kt`, `A/rhythm/RhythmViewModel.kt`, `A/library/WizardScreen.kt`, `A/library/SoundLibraryViewModel.kt`, `A/projects/NewProjectPage.kt`, `A/export/ShareSheet.kt`, `AacEncoder.kt`, `CodecPump.kt`.
- **Ne pas toucher** : `A/rhythm/RhythmScreen.kt` et `A/tuto/*` (L6), `A/mixer/*` (L3), `A/session/LivePadsFullScreen.kt` (L2), `A/export/ExportService.kt` (durée d'export, tenté, à constater).
- **Tests** : `./gradlew :app:testDebugUnitTest --tests 'com.pocketstudio.app.ui.Tour10*' --tests 'com.pocketstudio.app.onboarding.*' --tests 'com.pocketstudio.app.session.*' --tests 'com.pocketstudio.app.export.*' --tests 'com.pocketstudio.app.library.Tour10*'` ; F131 : rejeu d'abord (feuille ouverte, éditeur ouvert, tuto ouvert, puis Retour) ; R205 : test qui lit la première image après le logo ; F105, F106, F107, V10 : captures 360 dp à 130 % et 200 %, 8 parties en Avancé ; N23 : contraste mesuré ; T10-M4A : durée du M4A contre le WAV ; D17 : d'abord un test sans banc (`Tour10CoquilleKitDownloadTest` : kit absent, réseau coupé, réseau présent), « pas reproduit hors banc » s'écrit avec sa preuve.

### L5 banc-CI (12 défauts, § 2.5) : tout de suite, cinquième discussion (rôle banc, ne touche pas l'appli)
- **Fichiers** : `scripts/bench/pre-vol.sh`, `ci-etat.sh`, `test_portail4.py`, `test_pre_vol.sh`, `fiche.sh`, `scripts/ci/shards.py`, `T/ui/Coquille2SeatTest.kt`, `T/remix/RemixSongEverywhereTest.kt`, `T/ScreenshotTest.kt`, `T/UiScaleScreenshotTest.kt`, `T/I18nScreenshotTest.kt`, `T/human/HumanTester.kt` et les fichiers `T/human/Tour5*Test.kt` sauf `Tour5AppProof4Test.kt` (L2), `.github/workflows/nightly.yml`.
- **Ne pas toucher** : `.github/workflows/ci.yml`, `scripts/soak.sh` (en vol, `eq/paquet-kick`), `T/human/TutoAnchor.kt` et `T/tuto/*` (L6), tout `app/src/main`. Dans `HumanTester.kt` et `Tour5AppProofTest.kt` : des ajouts seulement ; ni la signature de `screenLines()` ni la conduite du garde des `@KnownDefect` périmés (`Tour5AppProofTest.kt:423`) ne changent, car les tests de L2 et de L6 les lisent.
- **Tests** : `scripts/bench/selftest.sh` vert ; chaque réparation du banc a son test rouge avant, vert après ; `python3 scripts/bench/test_portail4.py` sur un clone coupé ; `python3 scripts/ci/shards.py policy` ; B4, B5, B6 : 20 passages de suite du test seul, 0 rouge ; B7 : preuve par un test sans banc. B10 et la copie des décisions (B11) : gestes du chef au rangement de P1.

### L6 tuto (43 défauts, § 2.6) : dès que `eq/paquet-tuto` est entré ; un seul lot ouvert, deux tranches à la suite
- **Fichiers** : `A/tuto/TutoController.kt`, `TutoPanel.kt`, `TutoReadability.kt`, `TutoResume.kt`, `M/tuto/*` (`TutoChecks.kt`, `TutoKind.kt`, `TutoPlay.kt`, `TutoCourse.kt`), `M/StarterWizard.kt`, `A/rhythm/RhythmScreen.kt`, `R/tutos/*.json`, `R/i18n/*/tuto*.json`, `R/tuto-moment-exceptions.txt`, `T/tuto/*`, `MT/tuto/*` (sauf `TutoCourseTest.kt` tant que `eq/kicks-libres-moteur` n'est pas entré), `T/human/TutoAnchor.kt`, `T/human/BenchTutoAnchorTicksTest.kt`, `T/TutoScreenshotTest.kt`.
- **Ne pas toucher** : `A/synth/PianoRoll.kt` (L3), `A/ui/AppRoot.kt` (L4), `M/PadVoices.kt`, `T/perf/LightsFramePaceTest.kt` (L2 ; ANIM-7 se prouve par un test neuf `Tour10TutoPaceTest`).
- **Tranche a (validation)** d'abord, commit par défaut ; puis **tranche b (panneau et textes)**. Si la mémoire de la discussion passe 150 k à la fin de la tranche a : elle pousse, écrit « fini a <sha> », et la tranche b part dans une discussion neuve (toujours un seul lot tuto ouvert).
- **Tests** : `./gradlew :project-model:test --tests 'com.pocketstudio.model.tuto.*'` ; `./gradlew :app:testDebugUnitTest --tests 'com.pocketstudio.app.tuto.*'` ; `I18nCatalogTest` ; `scripts/bench/tuto-sweep.sh build/tuto-sweep` : « déjà fait faux » 0, « vélocité » 0, « validée 1 sur n » 0, « grille cachée » 0, « consigne dépliée » 0, « texte coupé » 0 ; `T9PanelTargetTest` (japonais) et `TutoReadabilityBudgetTest` verts ; captures pliable 200 % (japonais, techno chapitre 3).
- **Entrée** : seulement après le balayage complet du robot du banc sur la branche du lot (toutes langues, appareils, tailles de texte : 0 chapitre bloqué, 0 grave neuf). C'est le contrôle du tuto depuis la décision du 2026-11-29 ; il remplace le débutant neuf (contradiction avec CLAUDE.md signalée au § 8.3).

### L7 garde-fous (13 garde-fous : G1 à G16 moins G2, G7, G14 ; § 9.2) : dès que L5 est entré (mêmes fichiers du banc)
- **Fichiers** : `scripts/bench/fusion-equipes.sh`, `pre-vol.sh`, `portail-file.sh`, `sortie-de-siege.py`, `test_portail3.py`, `test_portail4.py`, `test_pre_vol.sh`, `test_porte_paquet.py` (G9), `scripts/ci/shards.py`, les scripts neufs `scripts/bench/lots-ouverts.sh`, `ci-attente.sh`, `plan-couvre.py` ; `app/build.gradle.kts` (G12, fichier de construction, aucun code de l'appli). Interdit : `.github/workflows/ci.yml` (L7b).
- **Tests** : chaque garde-fou a un cas jouet rouge avant, vert après, dans les tests du banc (`test_portail3.py`, `test_portail4.py`, `test_pre_vol.sh`) ; `scripts/bench/selftest.sh` vert ; `python3 scripts/ci/shards.py policy`.
- **L7b (G2, G7, G14)** : les trois garde-fous qui touchent `.github/workflows/ci.yml` (plus `scripts/bench/garde-integration.sh` et `scripts/ci/audio-thread-lint.py`, neufs) partent après l'entrée de `eq/paquet-kick`, qui tient `ci.yml`, et seulement une fois L7 entré (G7 touche aussi `scripts/ci/shards.py`, fichier de L7). Trois garde-fous ne font pas un lot plein : L7b se joint à L1b (§ 4.3) dans une seule discussion ; si L7 est encore ouvert à ce moment-là, c'est L7 qui les prend et L7b n'existe pas.

## 4. Ordre de fusion

### 4.1 Paquets (trois lots au plus, une CI par paquet, téléphone simulé compris)
1. **P1 = L5 + L1** : le banc réparé d'abord (le pré-vol et l'état de la CI servent à tous les paquets suivants), avec le son qui ne touche aucun écran. Au rangement : « Nightly real use » lancé à la main sur la tête d'intégration (B10).
2. **P2 = L2 + L3 + L4** : les trois lots d'écrans, aucun fichier commun ; captures réenregistrées et regardées au rangement.
3. **P3 = L6 seul** : le tuto, après le balayage complet du robot sur sa branche.
4. **P4 = L7** (et L7b + L1b s'ils existent) : les garde-fous.
5. **Grande vérification** : `scripts/bench/selftest.sh` vert, puis CI complète, balayage complet du tuto, « Nightly real use » et écoute en direct (`scripts/live-bench.sh`) sur la tête d'intégration. Les sièges IA (un par niveau, plus 6 sièges tuto) ne reviennent qu'avant une BenStudio Test demandée par Benjamin.
6. **Tour de correction** : un lot par zone qui a des refus, mêmes règles ; liste gelée, on s'arrête quand elle est vide.

Si un lot d'un paquet traîne, le paquet part sans lui plutôt que d'attendre : le retardataire prend le paquet suivant.

### 4.2 Fichiers en vol, interdits jusqu'à l'entrée de leur branche
- `eq/paquet-tuto` (`d52d9c6d9`) : `A/tuto/TutoController.kt`, `T/tuto/TutoJourneyTest.kt`, `M/tuto/TutoChecks.kt`, `TutoCourse.kt`, `TutoKind.kt`, `R/i18n/*/tuto.json`, `MT/tuto/Tour9TutoSoftWordsTest.kt`.
- `eq/paquet-kick` (`157dcb525`) : `.github/workflows/ci.yml`, `engine/host-tests/engine_tests.cpp`, `studio_tests.inc`, `C/DrumKit.cpp`, `C/StudioVoices.h`, `scripts/soak.sh`.
- `eq/kicks-libres-moteur` (`ce7f6750c`) : `THIRD_PARTY.md`, `engine/host-tests/CMakeLists.txt`, `engine_tests.cpp`, `freekicks_tests.inc`, `studio_tests.inc`, `engine/src/main/cpp/CMakeLists.txt`, `C/DrumKit.*`, `C/FreeKicks.*`, `C/StudioVoices.h`, `EJ/NativeEngine.kt`, `engine/third_party/freekicks.cmake`, `M/PadVoices.kt`, `M/StudioDrums.kt`, `MT/DrumFeelTest.kt`, `MT/tuto/TutoCourseTest.kt`, `scripts/packs/tests/test_no_audio_in_git.py`.
- Ces branches touchent aussi `docs/REVIEW.md` et `docs/DECISIONS.md` : fichiers du chef, aucun lot n'y écrit.
- Ordre entre elles, à tenir par le chef : `eq/paquet-kick` et `eq/kicks-libres-moteur` ouvrent quatre fichiers en
  commun (`engine_tests.cpp`, `studio_tests.inc`, `C/DrumKit.cpp`, `C/StudioVoices.h`). `eq/paquet-kick` entre
  d'abord (sa CI tourne), `eq/kicks-libres-moteur` se rebase dessus avant sa propre CI. Les deux écrivent dans
  `docs/DECISIONS.md`, que le pré-vol (`pre-vol.sh:294`) et `fusion-equipes.sh:124` refusent à une équipe : le chef
  reprend ces lignes lui-même. Non vérifié ici : si ces branches passent par ce portail.

### 4.3 Lancement et file d'attente (toujours cinq discussions, jamais deux lots sur un fichier)
- **Maintenant** : L1, L2, L3, L4, L5 (fiche dans le message d'ouverture, équipes muettes, fermées seules), ouvertes deux par deux : au-delà de deux machines neuves à la fois, Maven Central répond 429 (`docs/audits/AUDIT-ULTRA.md`).
- **File, dans l'ordre ; chaque place libérée prend le premier travail dont les fichiers sont libres** :
  1. A2 : balayage frais du tuto sur la tête qui contient `eq/paquet-tuto` (rôle banc ; rafraîchit les chiffres 180, 51, 35, 20, 5, 3 avant L6).
  2. L6 tuto, dès que `eq/paquet-tuto` est entré.
  3. L7 garde-fous, dès que P1 (donc L5) est entré.
  4. A1 : rejeux automatiques des « tentés » du § 5 (rôle banc, seulement des fichiers de test neufs `Tour10Constat…Test.kt` et des rejeux sous `docs/audits/ultra/rejeux/`).
  5. A3 : écoute en direct et « Nightly real use » sur l'intégration (B10), résultat dans `docs/TESTS-REELS.md` par le chef.
  6. L1b : corrections de T10-CPU, T10-PAD6, T10-LOFI dans les fichiers des kicks, une fois les kicks entrés (seulement si L1 les a prouvées là, et jointes à L7b pour ne pas ouvrir une discussion pour moins de 6 défauts).
  7. Les lots du tour de correction.
- **Limite honnête** : « toujours cinq » ne passe pas avant « un fichier = un seul lot » ni avant « pas de discussion pour moins de 6 défauts ». File vide = on reste à moins de cinq et le chef l'écrit en une ligne dans `EN-COURS.md` ; on n'ouvre jamais une discussion vide pour remplir une place.

## 5. À faire constater (tentés, à ne pas refaire)

Par les rejeux automatiques (A1), puis par Benjamin sur son téléphone, un test à la fois dans la conversation :
craquements au départ et à l'arrêt (CI 646, 650) ; premier export puis exports suivants de même durée (ExportSpan) ;
retrait d'une partie ; annuler et rétablir sur un morceau sans partie ; images lentes et lumières (grille de 33 ms) ;
« plantage » à la sortie de l'appli ; reprise vers 20 % ; onglet Mix visible dans le tuto ; « Simple ou Pro ? » sans vide
(`A/ui/ModeChoice.kt:96-98`, `docs/RETOURS.md:204`) ; et, du tour 9 : F030 (signe moins en arabe), F032, F060, F078,
F081, F084, F086, F087, F089, F091, F093, F099 (tentés par le lot L16), F136, F138, F139, F142, S30, S34, S56, S76,
D01, D02, D04, D08, D10 à D14, F-TXT, F-COUPE, F-AUTRE, les finitions des lots L1 à L8 ; F035 et F038 (« pas pris :
non reproduit », garde verte : un rejeu les ferme).

## 6. Hors plan

- Kicks : `eq/kicks-libres-moteur`, `eq/paquet-kick` (kick creux, afrobeats Post-refrain) : une discussion y travaille.
- `eq/paquet-tuto` : CI en cours ; ses défauts ne sont pas recomptés ici.
- Chantier des sons en pause (Benjamin, 2026-11-28) : `eq/son-integration`, acidcore, packs, parasites des rendus, les rouges du Grand Remplacement (`eq/tour-9-gr-l1b`), les promesses d'écoute et de page privée.
- Promesses d'organisation (BenStudio Test, restes du Robot A2, catalogue de 400 scénarios) et l'idée de branchement MIDI automatique (une fonction neuve, pas un défaut).
- Déjà réglés ou abandonnés, vérifiés : T1, T3, T6, T7, T9, T13 à T15, T19, T21 à T23, T25, T27, T28, T32, T34, T36, T37, N1, N2, N7 à N9, N11, U23, D02, D09, D13, D14 ; T12 (décision), T29 (voulu), T10 et T11 (banc), N10 = T4 ; « Freq shift introuvable » (réglé par R56).

## 7. Doutes à lever par le rejeu ou par le chef, pas par le plan

- T10-CPU : aucun coupable connu. Si la mesure montre la batterie (`C/DrumKit.cpp`, `C/StudioVoices.h`), la correction attend l'entrée des kicks (L1b).
- SON-2 : la sortie partagée peut être imposée par le téléphone ; alors l'acceptation devient « le journal le dit, et on a gagné ce qui pouvait l'être ».
- T10-PAD6, T10-LOFI : peut-être voulus ; à trier par la mesure.
- T35, D15, N14, N17, V11 : probablement réglés ; un rejeu les ferme.
- F031 : décision du chef (recommandé : ne pas demander la nuance en Facile). F041 : abandonné au tour 9, hors de la liste sauf si le chef le rouvre.
- R205, T35, D16 et les défauts de L4 n'ont pas été revus par la critique : le rejeu d'abord vaut pour eux aussi.
- Chiffres du balayage (180, 51, 35, 20, 5, 3) : à relire sur le balayage frais A2.

## 8. Règles du chef d'orchestre

But (Benjamin, 2026-12-01 : « tu dois tjs avoir 5 discussions ») : cinq discussions au travail, sans user le quota ni
perdre de temps. Ce que les mesures disent (`METHODE-V4.md`, `BOOST-ECO.md`) : le coût d'une action est à peu près la
taille de la mémoire de la discussion ; les relectures font 68 à 80 % de la dépense, les réécritures de mémoire (réveil
après plus d'une heure, sous-agent qui attend plus de 5 minutes) 15 à 44 %, le texte 5 à 10 %.

### 8.1 Les sept points

1. **Remplacement immédiat.** La file d'attente est écrite dans `EN-COURS.md` (un tableau : discussion, lot, branche,
   fichiers, état ; dessous, les lots suivants avec leurs fichiers). À chaque « fini », dans le même réveil : archiver,
   cocher la ligne, ouvrir le premier lot de la file dont les fichiers sont libres. Le chef ne réfléchit pas au réveil :
   il lit la file. Mesure d'origine : le 18 novembre, une seule discussion travaillait pendant une heure de CI.
2. **Réveils au moindre coût.** Le chef n'est réveillé que par un message de discussion ou par l'attente de la CI d'un
   paquet (une seule attente en arrière-plan par paquet, script `ci-attente.sh`, G8). Une seule minuterie de secours à
   moins d'une heure, qui fait un seul `list_sessions(children)`. À un réveil qui n'est pas un jalon : aucun texte,
   aucune lecture de journal. Mesures : 7 réveils en 8 minutes = 1,44 $ ; un réveil « L18 s'est présentée » = 0,10 $
   pour rien ; un réveil après plus d'une heure coûte dix actions.
3. **CI → fusion → lot suivant sans attente.** Les lots suivants sont ouverts avant de lancer la CI d'un paquet. La CI
   part dès que la tête du paquet contient l'intégration. Verte : entrée par le portail, fiche de reprise, archivage
   des discussions du paquet et ouverture des suivantes, le tout dans le même réveil. Rouge : lire l'artefact
   (`scripts/bench/ci-rouge.sh`), réveiller seulement le lot fautif avec l'extrait. Un paquet ne court pas après la
   tête (81 fusions de l'intégration dans les lots pour 38 entrées, 15 novembre) et part sans le retardataire. Mesure
   d'origine : deux CI vertes ont attendu 36 minutes.
4. **Fiches et messages courts.** Fiche de 40 lignes au plus, dans le message d'ouverture : rôle, branche, défauts
   avec leur phrase d'acceptation, fichiers exacts, fichiers interdits, tests qui prouvent la fin. La discussion lit
   CLAUDE.md, `EN-COURS.md` et sa fiche, rien d'autre (la lecture d'arrivée de 80 000 signes est finie). Pas de
   « prêt », un seul message (« fini <sha> » ou « bloqué : … »). Aucun complément par message : un besoin hors liste
   = « bloqué », et le chef réécrit la fiche.
5. **Sous-agent ou discussion neuve.** Sous-agent : une lecture longue, une relecture, une critique à l'aveugle, moins
   de 5 minutes, sans attente (il ne garde que la conclusion hors du chef). Discussion neuve : tout ce qui écrit du
   code, mesure, télécharge ou dure. Jamais de lot de correction en sous-agent du chef (458 millions de jetons réécrits
   le 19 novembre). Une discussion de plus de 200 k ne reçoit plus de travail : une neuve reprend depuis `EN-COURS.md`.
6. **Hors du chef.** Le chef distribue, lit des conclusions, fusionne par le portail, tient `EN-COURS.md`,
   `PROGRESS.md` et `DECISIONS.md`, et parle à Benjamin (à sa demande, ou quand lui seul peut agir). Toute analyse,
   mesure, téléchargement, lecture de code ou de journal se fait ailleurs.
7. **Ni doublon ni conflit.** Avant d'ouvrir : `list_sessions(mine)` et la file de `EN-COURS.md` (une discussion
   existe-t-elle déjà pour ce travail ?), puis `lots-ouverts.sh` (G3 : aucun fichier commun entre branches ouvertes).
   Tests neufs dans des fichiers neufs ; textes neufs dans un fichier par lot ; fichiers partagés (`AppRoot.kt`,
   `TutoPanel.kt`, `ci.yml`) à un seul lot à la fois ; le tuto est un seul lot.

Lots pleins : 8 à 15 défauts d'une zone, jamais de discussion pour moins de 6 (4,6 $ par défaut pour un lot de 3,
1,5 $ pour un lot de 14). Mesure tenue par le chef : coût par défaut de chaque lot à sa fermeture (`get_session`,
`usage.cost_usd`) ; cible moins de 2 $.

### 8.2 Texte prêt à coller dans CLAUDE.md

Il remplace 8 864 signes de CLAUDE.md par 4 868, soit 55 % (comptes faits par script, § 10) : les puces « Mode boost »,
« Boost éco », « Équipes muettes et fermées seules », « Mémoire courte », « Fable », « Discussions », « Surveillance
par événement », « Rotation et surveillance des discussions », « Ménage des discussions » ; les sections « Travail en
équipes (auto-surveillance) » (avec sa puce « Travail hors du chef ») et « Rythme de croisière » ; les puces
« Fusionner » et « Dire » de « Travail à plusieurs discussions ». Ne changent pas : les puces « Critique à l'aveugle »
et « Chaque erreur signalée par Benjamin », les quatre premières puces de « Travail à plusieurs discussions » (dont
les interdits : jamais de push sur l'intégration ni sur `main`, pas de PR, rien de destructif, aucun secret),
« Méthode de travail », « Méthode d'audit complet », « Thread audio », « Vérifier avant de livrer », « Livraison »,
« Compact instructions ». C'est le chef qui colle ; ce lot n'a pas touché CLAUDE.md.

À faire en collant, sinon CLAUDE.md se contredit encore (seconde critique) :
- rayer deux phrases des puces qui restent : « En arrivant, une discussion répond d'abord : prêt… » (la suite sur
  les rôles reste) et « il n'entre que si un débutant neuf a rejoué ses chapitres » (remplacée par le balayage complet
  du robot du banc, tant que les sièges IA sont suspendus) ;
- deux scripts cités n'existent qu'après le lot L7 (`lots-ouverts.sh`, `ci-attente.sh`) : d'ici là, le chef compare
  à la main les listes de fichiers de `EN-COURS.md` et pose un seul réveil à 50 minutes par CI ;
- l'alerte « file de compilation bloquée » n'est pas reprise : la section « Méthode de travail », qui reste, la
  couvre (test Gradle figé plus de 20 minutes, démon bloqué).

```markdown
## Chef d'orchestre (Benjamin, 2026-12-01 : « tu dois tjs avoir 5 discussions »)
Mesures et raisons : `docs/audits/ultra/PLAN-TOUR-10.md` § 8 ; erreurs et garde-fous : `docs/audits/ultra/ERREURS-PASSEES.md`.
- Cinq discussions au travail, en Opus 5.5, ouvertes deux par deux (au-delà de deux machines neuves à la fois, Maven Central répond 429). Fable : seulement sur une discussion neuve à fiche courte, après l'accord de Benjamin, signalée en une ligne.
- Un fichier = un seul lot ouvert ; le tuto = un seul lot ; lots pleins (8 à 15 défauts d'une zone, pas de discussion pour moins de 6). File vide : rejeux automatiques, ou moins de cinq ; jamais une discussion vide.
- La file est dans `docs/audits/ultra/EN-COURS.md` : discussions ouvertes (lot, branche, fichiers, état) et lots suivants. À chaque « fini », dans le même réveil : archiver, cocher, ouvrir le premier lot dont les fichiers sont libres (`scripts/bench/lots-ouverts.sh`). Avant d'ouvrir : `list_sessions(mine)`, pour ne rien ouvrir en double.
- Fiche : dans le message d'ouverture, 40 lignes au plus (rôle, branche, défauts et phrases d'acceptation, fichiers exacts, fichiers interdits, tests de fin, outil open source existant si elle crée un outil). Aucun complément par message : hors liste = « bloqué », le chef réécrit la fiche.
- Équipe : muette (fin de tour « ok ») ; lit ce fichier, `EN-COURS.md` et sa fiche ; pas de « prêt » ; rouge puis vert (le rouge se prouve par son test ciblé, jamais par une CI entière), self-test, relecture neuve ; finit sa liste ; un seul message (« fini <sha> » ou « bloqué : … ») ; n'attend pas sa CI ; s'archive seule.
- Réveils : par événement seulement (message d'une discussion, fin d'une CI). Une attente par paquet (`scripts/bench/ci-attente.sh`), une seule minuterie de secours à moins d'une heure (un seul `list_sessions(children)`). Réveil sans jalon : aucun texte, aucun journal lu, sauf discussion en échec ou muette depuis 45 min.
- Paquet : trois lots au plus sur une branche de paquet ; les lots suivants s'ouvrent avant sa CI ; la CI (téléphone simulé compris ; le juge du chantier ne monte pas) part dès que la tête contient l'intégration (texte seul sous `docs/` : la CI du parent compte). Verte : entrée par le portail, `EN-COURS.md` et `PROGRESS.md` dans le même commit, discussions du paquet archivées, suivantes ouvertes, dans le même réveil. Rouge : lire l'artefact (`scripts/bench/ci-rouge.sh`), réveiller le seul lot fautif avec l'extrait. Le paquet part sans le retardataire ; on ne fusionne que la tête poussée ; l'ordre du plan se suit (y déroger = une ligne dans `docs/DECISIONS.md`).
- Entrée d'un lot : tests ciblés, self-test et relecture neuve verts, puis la CI de son paquet. Rien sur une base rouge, rien sur `main`, aucun test sauté.
- Mémoire : un lot = une discussion neuve ; au-delà de 200 k, plus de travail neuf (une neuve reprend depuis `EN-COURS.md`). Sous-agent : lecture longue, relecture ou critique à l'aveugle, moins de 5 minutes, sans attente. Lot de correction, mesure, analyse, téléchargement : une discussion neuve, jamais le chef ni son sous-agent ; ses fichiers à lire passent par une branche `eq/…`, jamais d'échantillons achetés. Deux équipes sur une même machine : un verrou `flock` pour les compilations.
- Le chef distribue, lit des conclusions, fusionne, tient `EN-COURS.md`, `PROGRESS.md`, `DECISIONS.md`, et parle à Benjamin : à sa demande, ou quand lui seul peut agir (heures belges, un compteur en trois lignes, captures « après » pour le design, « Ce qui n'est pas vert », une ligne « Rythme » : plus de 30 minutes d'attente pour rien se disent, avec ce qu'on change). Devant un rouge : l'artefact d'abord.
- Constat : tests ciblés, CI, robot du banc (`scripts/bench/tuto-sweep.sh`), écoute en direct, puis Benjamin sur son téléphone ; « tenté » jusque-là. Sièges IA : seulement avant une BenStudio Test que Benjamin demande.
- APK : jamais sans demande de Benjamin ; d'un commit à la CI verte, par la CI. Seule exception : BenStudio Test, compilée en local (autre paquet, DECISIONS 2026-11-22).
- Ménage à chaque réveil utile et à chaque début de session : `list_sessions(mine)`, archiver ce qui a fini (y compris les discussions de Benjamin terminées), prendre dans l'équipe une discussion neuve de Benjamin. Ne jamais archiver une discussion marquée « à garder » dans `EN-COURS.md`.
- Coût : à la fermeture d'un lot, son coût par défaut (`get_session`, `usage.cost_usd`) dans `EN-COURS.md` ; au-dessus de 2 $, une ligne dans `docs/DECISIONS.md` et la taille des lots change.
- Chaque erreur nouvelle : une ligne dans `docs/audits/ultra/ERREURS-PASSEES.md`, avec sa règle et son garde-fou. À chaque fin de tour, ce tableau se relit (audit de la méthode). Une décision qui dit « fait » cite son commit. Un « go » de Benjamin qui peut se lire de deux façons : une question numérotée avant d'agir.
```

### 8.3 Règles actuelles contradictoires ou inutiles (à trancher par le chef en collant)

| Sujet | Ce qui se contredit dans CLAUDE.md (ou avec DECISIONS) | Proposition |
| --- | --- | --- |
| Nombre de discussions | « 31 au plus », « 5 à 7 zones, jamais plus », « jamais plus de deux sur une même machine », et DECISIONS 2026-12-01 « toujours 5 » (absent de CLAUDE.md) | Cinq. Retirer 31 ; « deux sur une machine » ne vaut que pour deux équipes dans un même conteneur |
| Entrée d'un lot | « CI complète verte sur une tête qui le contient » contre le boost « sans sa CI complète » ; le boost est dit « pendant la réparation du tour 9 », jamais déclaré fini, et `PS_JUGE_BOOST=1` marche toujours | La ligne « Entrée d'un lot » du § 8.2 ; boost fermé, sauf ligne datée « boost: actif » dans `EN-COURS.md` (G9) |
| Plusieurs lots sur un fichier | Permis par « Mode boost », interdit par « Boost éco », les deux encore écrits | Interdit (G3) |
| Constat par testeur | « corrigé seulement quand un testeur l'a constaté », « le tuto n'entre que si un débutant neuf a rejoué », « au moins un siège par niveau » contre DECISIONS 2026-11-29 « plus aucun testeur IA » | La ligne « Constat » du § 8.2 ; ajouter « tant que les sièges IA sont suspendus » aux trois phrases qui restent ailleurs |
| APK | « une fois tout le plan terminé », « sur sa demande explicite », « BenStudio Test compilées en local », « toute APK vient de la CI, jamais d'une construction locale », DECISIONS 2026-11-29 « ne compile rien sans ma demande » | Une seule phrase : sur demande de Benjamin, d'un commit à la CI verte, par la CI ; BenStudio Test fait exception (local, autre paquet : DECISIONS 2026-11-22) |
| versionCode | « numéro d'exécution de la CI + 100 » contre `ci.yml` : `VERSION_CODE: ${{ github.run_number }}` (lignes 167, 286, 361, 457, 589) | G7 : corriger l'un des deux |
| Points à Benjamin | « prévenir aux grands jalons » (écrit trois fois), « chaque point porte une ligne Rythme » contre DECISIONS 2026-11-19 « seulement quand je te le demande » | À sa demande, ou quand lui seul peut agir |
| Retours | « répondre en une phrase noté » contre « Noté suivi d'une petite blague » | Garder la seconde (la plus récente) |
| Arrivée d'une discussion | « répond d'abord prêt : nom ; … » contre « sans prêt » | Pas de « prêt » |
| Surveillance | « Monitor relancé à chaque expiration » contre « jamais une minuterie périodique » et « le chef n'écrit rien à un réveil » ; « réveil à 50 min + rappel de 10 min » contre « une seule minuterie de secours » | L'attente par paquet et une minuterie de secours |
| Compactage | « vers 200 k », « vérifié à 144 k », BOOST-ECO « /autocompact 120k » ; « fiche de reprise avant 150 k » alors que le compactage tombe à 144 k | Écrire le chiffre réel (144 k) et « fiche de reprise à chaque fusion » |
| PR | « une PR par phase, l'agent fusionne la PR » contre « pas de PR » pour les discussions et les fusions par paquet (périmé depuis la méthode v3) | Dire que les PR ne valent que pour `main` |
| Sous-agent ou discussion | « une discussion neuve plutôt qu'un sous-agent », « discussion neuve ou sous-agent », « aucun lot de correction en sous-agent » | La ligne « Mémoire » du § 8.2 |
| Fable | Écrit trois fois (rôles, « Fable », « Discussions ») | Une fois |
| Minuterie de 2 h | Citée comme remplacée dans « Surveillance par événement » | Retirer la mention |
| Rouge puis vert | Règle « rouge: puis vert: » contre le garde-fou automatique d'une discussion qui a refusé un commit rouge (2026-11-27) | La règle commune du § 3 : un seul commit vert, sortie rouge dans le message |
| Fiche de reprise | `EN-COURS.md` dit encore « RÉPARATION du tour 9 » et un « Prochain départ » du 2026-11-24 | À réécrire par le chef au collage (G5 l'impose ensuite) |
| Règles annoncées | DECISIONS 2026-12-01 dit les règles du chef « collées dans CLAUDE.md » : elles n'y sont pas encore | Coller le § 8.2 |
| Interdits annoncés | « Compact instructions » dit que les interdits (dépôt public, chansons de Benjamin, `git add` par chemin, branches permises) « sont dans ce fichier » : ils n'y sont pas, seules les fiches les portent | Les écrire une fois dans CLAUDE.md (une ligne) ; G6 les garde ensuite |
| Une seule équipe | DECISIONS 2026-11-29 « une seule équipe à la fois » contre DECISIONS 2026-12-01 « toujours 5 » ; `EN-COURS.md` porte encore la première | Périmée : cinq |
| Correction dite faite | DECISIONS 2026-11-25 « porte.sh exporte ANDROID_HOME » : ni ce script ni cette ligne n'existent dans `scripts/bench/` | G15 la crée ; G13 vérifie les chemins cités dans les décisions du tour |

## 9. Erreurs du passé

Tableau complet, à tenir à jour à chaque erreur nouvelle : `docs/audits/ultra/ERREURS-PASSEES.md` (erreur, date, règle
et endroit, garde-fou présent / partiel / absent).

### 9.1 Bilan

60 erreurs relevées dans 16 familles (compte fait par script sur le tableau, après la seconde critique). Garde-fou
présent : 10. Partiel (il existe mais se contourne, ou personne ne l'appelle) : 18, dont 12 complétés par un
garde-fou G. Absent : 32, dont 12 reçoivent un garde-fou G, 2 sont réglés par un défaut du plan (B1 au lot L5, REV-8
au lot L2) et 18 ne peuvent avoir qu'une règle, parce que ce sont des gestes du chef hors du dépôt (ouvrir, archiver,
réveiller, dépenser, lire un « go ») : elles sont dans le texte du § 8.2. En tout 16 garde-fous, G1 à G16.

### 9.2 Lot L7 : les garde-fous à créer (chacun prouvé par un cas jouet rouge avant, vert après)

| N° | Garde-fou | Erreur qu'il empêche | Où |
| --- | --- | --- | --- |
| G1 | `fusion-equipes.sh` appelle `alerte-repetition.py note <tour> <zone> echec\|ok` à chaque refus et à chaque entrée | Même échec relancé cinq fois sans alerte (personne n'appelait `note`) | `scripts/bench/fusion-equipes.sh`, test dans `test_portail4.py` |
| G2 | `garde-integration.sh`, joué dans « Quick checks » : chaque fusion de premier parent de l'intégration est un « Merge team … » ou un « Portal traces … » du portail | Fusion à la main hors portail (`1656c7932`) | script neuf, `ci.yml` |
| G3 | `lots-ouverts.sh` : compare deux à deux les fichiers changés des branches `eq/<tour>-*` non entrées ; sortie 1 au premier fichier commun ; appelé par le pré-vol et par le chef avant d'ouvrir | Deux lots sur un même fichier (P6/P7, 5 correcteurs, lot 4 ÉCRANS) | script neuf, `pre-vol.sh`, `test_pre_vol.sh` |
| G4 | Le pré-vol lit la ligne « fichiers: » du rapport de zone et recale tout fichier du diff hors de cette liste (`docs/` excepté) | Fichier touché hors liste, complément par message | `pre-vol.sh`, `rapport-zone.py` en lecture |
| G5 | `portail-file.sh` refuse (sortie 2) si le dernier commit qui change `EN-COURS.md` est plus vieux que la dernière fusion | Fiche de reprise en retard d'un tour | `portail-file.sh`, `test_portail3.py` |
| G6 | Le pré-vol recale tout fichier ajouté de plus de 5 Mo, tout `.wav`, `.mp3`, `.flac`, `.zip` hors d'une liste blanche (au départ : les fichiers audio déjà suivis par l'intégration et ceux des branches en vol, dont `docs/sons/kicks-libres/`), et tout motif de secret (`SIGNING_PASSWORD=`, `ghp_`, `BEGIN PRIVATE KEY`) | Morceau de Benjamin dans le dépôt public, 286 Mo dans une branche, noms de packs | `pre-vol.sh` |
| G7 | `VERSION_CODE: ${{ github.run_number + 100 }}` (ou CLAUDE.md corrigé), et `shards.py policy` vérifie que les cinq lignes sont pareilles | Numéro de version local contre CI (APK 234 contre 223) | `ci.yml`, `scripts/ci/shards.py` |
| G8 | `ci-attente.sh <sha>` : attend la CI d'un commit (REST), joue `paquet-verifie.sh`, rend la main au premier état final | CI vertes qui attendent 36 minutes, réveils en rafale | script neuf (faux `gh` par `PS_PAQUET_GH`) |
| G9 | `PS_JUGE_BOOST=1` refusé sans ligne datée « boost: actif » dans `EN-COURS.md` | Boost jamais refermé, contrôles sautés sans le dire | `fusion-equipes.sh`, `pre-vol.sh`, `test_porte_paquet.py` |
| G10 | `sortie-de-siege.py verifie` refuse un siège qui n'a pas atteint son oracle | 12 sièges arrêtés avant l'oracle (dort tant que les sièges IA sont suspendus) | `sortie-de-siege.py` |
| G11 | Le pré-vol exige une ligne « mesure avant: » dans le rapport de zone d'un lot qui touche `engine/` (lots ouverts après l'entrée de L7 ; les branches en vol n'y sont pas soumises) | Export 306 s imputé à l'appli, afrobeats 1,83 dB non mesuré avant le lot | `pre-vol.sh` |
| G12 | `assembleRelease` hors CI refusé sans une demande datée de Benjamin écrite dans `docs/PROMESSES.md` | Compilation sans demande (2026-11-28), APK locale | `app/build.gradle.kts` (`checkReleaseSigning`) |
| G13 | `plan-couvre.py <plan>` : chaque retour non fait de `RETOURS.md`, chaque `@KnownDefect` et chaque « pas pris » a son identifiant dans le plan ou dans son « hors plan » ; et chaque chemin `scripts/…` cité dans une décision du tour existe | Défaut signalé plusieurs fois absent du lot, lots oubliés, correction décidée mais jamais écrite (2026-11-25) | script neuf, joué par le lecteur-trieur |
| G14 | `audio-thread-lint.py`, joué dans « Quick checks » : aucun verrou, log ni appel JNI dans le chemin de rendu de `C/` | Aucun incident daté ; aujourd'hui seules les allocations sont comptées | script neuf, `ci.yml` |
| G15 | Le pré-vol recale si `ANDROID_HOME` est vide ou si le SDK n'est pas sur le disque, avec la phrase à suivre | Portail rouge « classe n'a pas tourné » pour une machine mal prête (2026-11-25) | `pre-vol.sh`, `test_pre_vol.sh` |
| G16 | `shards.py` refuse un test sauté ou `@Ignore` qui n'est pas dans une liste connue et datée (à vérifier d'abord : ce que le compte actuel laisse passer) | Tests sautés comptés mais pas refusés (2026-11-25) | `scripts/ci/shards.py` |

Avant d'écrire G6 et G14 : chercher et citer l'outil open source existant (règle d'or ; par exemple gitleaks pour les
secrets), et écrire pourquoi on écrit le sien si on l'écrit.

### 9.3 Erreurs sans garde-fou possible dans le dépôt (règle seulement, dite comme telle)

Discussions finies laissées ouvertes ; doublon de discussions ; analyse faite dans la principale ; réveils après plus
d'une heure ; lots en sous-agents du chef ; lecture d'arrivée trop longue ; analyse non critiquée à l'aveugle ; nom de
« 🤘 La fucking liste des promesses 🤘 » écorché ; page privée créée en double ; captures regardées à moitié ; outil
écrit alors qu'un outil libre existait ; heure creuse ; machine bloquée par un téléchargement ; relecture qui classe
« moyen » un défaut grave ; commit « rouge: » refusé deux fois par le garde d'une discussion ; fausse alerte du
lanceur des sons ; plus de deux machines neuves à la fois ; méthode pas relue après une séance ; « go » de Benjamin
lisible de deux façons. Chacune a sa ligne dans le texte du § 8.2 ou dans une règle de CLAUDE.md qui reste. Un crochet du harnais pourrait en garder quelques-unes
(l'archivage, les réveils) : c'est un changement de configuration, donc une décision du chef et de Benjamin, pas de ce plan.

## 10. Critique à l'aveugle

**Première critique (plan des défauts), par un sous-agent neuf.** Neuf corrections intégrées : F139 et F142 déjà
tentés (§ 5) ; REV-1 réduit au reste de F138 ; la ligne « F032 » était le reste de F060 (F060r) ; N17 = F091 déjà
tenté ; F035, F038 et les « tentés » du lot L16 cités au § 5 ; `C/OutputTuning.h` ajouté à L1 ; phrase de V1 et source
de V2 corrigées ; F041 sorti du compte (décision du chef) ; D17 passé à L4 (la touche est dans `AppRoot.kt:2656`).
Dépendances entre lots retirées (tests de cadence, `screenLines`, garde des `@KnownDefect`). Six défauts revérifiés
ouverts dans le code : SON-3, B1, ANIM-1, V1, V2, V3 ; les quatre `@KnownDefect` et environ 80 chemins existent.
Une remarque refusée : F078 à F099 n'étaient pas oubliés, le lot L16 les a tentés.

**Seconde critique (règles du chef et erreurs du passé), par un autre sous-agent neuf.** Seize corrections
intégrées. Trois graves : deux phrases de CLAUDE.md qui restaient contredisaient le texte à coller (« prêt », débutant
neuf du tuto : à rayer en collant, § 8.2) ; la règle « fichiers à lire par une branche `eq/…`, jamais d'échantillons
achetés » avait disparu ; la ligne APK oubliait l'exception BenStudio Test. Moyennes : règles remises dans le texte
(verrou `flock`, téléphone simulé, juge du chantier, rouge prouvé par son test ciblé, 30 minutes d'attente à dire,
captures « après ») ; deux scripts cités n'existent qu'après L7 ; les interdits annoncés mais pas écrits dans
CLAUDE.md (§ 8.3) ; liste blanche de G6 et portée de G11 pour ne pas recaler les branches en vol ; ordre entre les
deux branches du kick (§ 4.2) ; `shards.py` pour G7 ; cinq erreurs oubliées ajoutées au tableau (« go » ambigu,
correction décidée jamais écrite, fausse alerte du lanceur, plus de deux machines neuves, méthode pas relue).
Mineures : comptes refaits par script (60 lignes ; 8 864 signes remplacés par 4 868), ligne B1 passée à « absent »
(garde mort), références du boost corrigées, `test_porte_paquet.py` ajouté à L7, « une seule équipe » dite périmée.
Vérifié juste par le critique : G15 et G16 sont nécessaires, G1, les cinq lignes `VERSION_CODE`, `shards.py policy`,
le compactage à 144 k, L5 puis L7 à la suite sur les mêmes fichiers, les sept points du § 8.1. Pas vérifié : les
fichiers de L1 à L4 contre G12 (`app/build.gradle.kts`), le passage des branches en vol par le portail, et 48 des
60 lignes du tableau (12 relues). Aucune remarque refusée.

## 11. Ce qui n'est pas vert

- Rien de ce plan n'est réparé : 91 défauts ouverts, 0 corrigé, 0 tenté ; 16 garde-fous à créer, 0 créé.
- `eq/paquet-tuto`, `eq/paquet-kick` et `eq/kicks-libres-moteur` ne sont pas entrés : L6 attend le premier ; L1 et L7 sont bornés par les deux autres.
- CI de l'intégration : dernière verte connue 46603337585 sur `adf796411` ; les têtes suivantes ne changent que `docs/`.
- « Nightly real use » n'a pas tourné sur l'intégration (B10).
- Quatre `@KnownDefect` encore posés (trois du défi, CACHE-B20) ; deux tests du tuto rouges connus (`T9PanelTargetTest` japonais, `TutoReadabilityBudgetTest`).
- Le texte du § 8.2 n'est pas dans CLAUDE.md, et `EN-COURS.md` n'a pas encore sa file : gestes du chef.
- L1 peut finir avec moins de six corrections prouvées hors du téléphone de Benjamin.
- Les règles de CLAUDE.md sur les testeurs contredisent la décision du 2026-11-29 (§ 8.3).
