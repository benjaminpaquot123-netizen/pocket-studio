# Liste connue (gelée le 2026-12-04)

Tri TRI-CONNUS (lecteur-trieur, aucun code touché). Objectif de Benjamin : « corriger tout ce qui est connu, puis faire la v19 ».
Sources lues en entier : docs/RETOURS.md, docs/PROMESSES.md, docs/REVIEW.md, docs/audits/ultra/EN-COURS.md, docs/lots/*.md, issues GitHub ouvertes, rapports v16 et v18.
Chemins courts : A/ = app/src/main/java/com/pocketstudio/app/, T/ = app/src/test/java/com/pocketstudio/app/, C/ = engine/src/main/cpp/core/, M/ = project-model/src/main/kotlin/com/pocketstudio/model/, EJ/ = moteur côté Kotlin.

## Comptes

| État | Nombre |
|---|---|
| OUVERT | 390 (dont 31 graves, 0 bloquant) en 35 lots, plus GH-60 (action du chef) |
| DÉJÀ DANS UN LOT EN COURS | 63 |
| DÉJÀ FAIT | 57 listés + environ 309 non listés (cases cochées, constats verts) |
| DOUBLON | 26 |
| IDÉE | 42 |
| BESOIN DE BENJAMIN | 49 |

Prudence : environ 30 « FAIT » de RETOURS.md (surtout le tuto RET-112 à RET-125) sont « fait » sans commit cité : à constater par le prochain testeur, pas à rouvrir. Les vieux points de REVIEW.md sont « OUVERT » faute de commit trouvé : chaque lot commence par un rejeu ; ce qui est déjà réglé se note « déjà fait <sha> » dans le fini, sans travail.

## Lots proposés (pour les OUVERT)

Ordre conseillé : graves et son d'abord, moteur une équipe à la fois (L10 → L11 → L12 → L13 → L14, L15 jamais en même temps qu'eux), tuto un lot à la fois (L32 → L33), textes à la fin (L34). Un fichier n'est que dans un lot ; « fichiers interdits » = ceux d'un autre lot ou d'un lot en cours.

Lots en cours qui tiennent des fichiers : SON-DNB (StyleRecipes.kt, BodyHeardTest.kt, recipes/bass.json, techno.json) → L16 après ; CHARGE-MOTEUR (Mixer, Synth, charge_tests.inc) → L10 après ; ECRANS-RESTES → L17 après ; RETOUR-V18 (robot de la BenStudio Test) → L07 après.

| Ordre | Lot | Défauts | Graves | Attend |
|---|---|---|---|---|
| 1 | L01 TESTS-CREUX (tests qui ne vérifient rien) | 10 | 4 | — |
| 2 | L16 SON-RECETTES (styles qui sonnent faux) | 13 | 5 | Après la fermeture de SON-DNB (StyleRecipes.kt, bass.json, techno.json). Avant-après audio par style, MP3 en Artifact privé. |
| 3 | L10 MOTEUR-CHARGE-RESTES (mixeur, chaîne master) | 15 | 0 | Après la fermeture de CHARGE-MOTEUR (mêmes fichiers). Moteur = une équipe à la fois. |
| 4 | L02 APPAREIL (tests sur téléphone simulé, fermeture de l'activité) | 9 | 3 | — |
| 5 | L03 CONSTRUCTION (CI, Gradle, CMake) | 8 | 0 | Respecter la règle « CI rapide » (job < 30 min, limite ≤ 50, aucun test perdu). |
| 6 | L17 COQUILLE (AppRoot, AppSpaces, thème, barre) | 14 | 5 | Après la fermeture d'ECRANS-RESTES. Seul lot qui touche AppRoot.kt. |
| 7 | L32 TUTO-A (tuto, côté écrans) | 13 | 3 | Tuto = un seul lot à la fois ; entre après tuto-sweep.sh complet (0 chapitre bloqué, 0 grave neuf). |
| 8 | L04 BANC-HUMAIN (testeur robot, scans d'écran) | 14 | 1 | Banc : réparation prouvée rouge avant, vert après ; scripts/bench/selftest.sh vert. |
| 9 | L07 BANC-BENTEST (robot de la BenStudio Test) | 10 | 0 | Attendre la fin de RETOUR-V18 (R2-R5 touchent le même robot). |
| 10 | L29 PROJETS (ouvrir, importer, échantillons, packs) | 15 | 3 | Sauvegarde sans perte : revue neuve obligatoire. |
| 11 | L19 PARTAGE (feuille de partage) | 9 | 0 | ShareSheet.kt est un fichier partagé de la carte : seul ce lot l'ouvre. |
| 12 | L22 PADS LIVE | 9 | 0 | RET-177 : test sur téléphone de Benjamin à la fin. |
| 13 | L11 MOTEUR-COEUR-A (lanceur de clips, files, pads) | 10 | 2 | Après L10 (moteur = une équipe à la fois). |
| 14 | L05 BANC-TESTS (tests d'audit divers) | 14 | 0 | — |
| 15 | L26 RYTHME (boîte à rythmes) | 9 | 1 | — |
| 16 | L27 SESSION (forme du morceau, accords) | 10 | 0 | — |
| 17 | L21 LIVE (écran Live) | 10 | 0 | — |
| 18 | L12 MOTEUR-COEUR-B (séquenceur et restes du cœur) | 10 | 1 | Après L11. |
| 19 | L15 MOTEUR-APPLI (AudioHost, JNI, latence, aperçu) | 12 | 0 | JNI = une équipe moteur à la fois : pas en même temps que L10 à L14. |
| 20 | L20 EXPORT-FICHIERS (WAV, FLAC, AAC, MIDI) | 10 | 1 | — |
| 21 | L24 GUIDE (fiches de piste) | 13 | 0 | — |
| 22 | L25 SYNTH et PIANO ROLL | 12 | 0 | — |
| 23 | L23 REMIX | 13 | 0 | — |
| 24 | L28 MORCEAU et TIMELINE | 10 | 2 | Après L17 (TimelineScreen.kt). |
| 25 | L33 TUTO-B (tuto, contenus et contrôles) | 12 | 0 | Après L32 (tuto = un lot à la fois). |
| 26 | L13 SON-DSP-A (instruments) | 12 | 0 | Après L12. Avant-après audio par scripts/live-bench.sh. |
| 27 | L14 SON-DSP-B (stems, filtres, découpe) | 13 | 0 | Après L13. |
| 28 | L18 MIXEUR et petits composants | 9 | 0 | — |
| 29 | L30 MODELE (project-model) | 8 | 0 | — |
| 30 | L31 SERVICES (journal, mise à jour, rapport de bug, génération, séparation) | 8 | 0 | — |
| 31 | L06 TESTS-DIVERS (couverture qui manque) | 10 | 0 | — |
| 32 | L08 BANC-SCRIPTS (outils de mesure) | 11 | 0 | Banc : rouge avant, vert après ; selftest vert. |
| 33 | L34 MOTS (traductions, textes) | 13 | 0 | Après L17, L29 et L32 (mêmes fichiers pour les textes). |
| 34 | L09 DOCS (texte seul, pour le chef) | 10 | 0 | Texte seul : la CI du parent compte. Peut être fait par le chef ou une petite discussion. |
| 35 | L35 DIVERS (à localiser d'abord) | 11 | 0 | En dernier. Rejeu d'abord : plusieurs sont peut-être déjà réglés. |

### L01 — TESTS-CREUX (tests qui ne vérifient rien) (ordre 1, 10 défauts)

- Fichiers : T/ui/Tour8PlusRowsFitTest.kt, T/guide/Tour8GuideNoEmptyStepTest.kt, T/human/OrdinaryTestsLeaveNothingTest.kt, T/remix/RemixSongEverywhereTest.kt, T/human/HumanRemixJourneyTest.kt, T/live/, T/mixer/, app/src/test/java/com/pocketstudio/bentest/ScenariosVraisEcransTest.kt (seulement pour LOT-STABLE-2-1)
- Interdits : tout app/src/main (tests seulement ; si le code de l'appli doit changer : « bloqué »), AppRoot.kt, app/screenshots/ ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| REV-258 | docs/REVIEW.md:1223 | Tour8PlusRowsFitTest vérifie vraiment les tuiles « + » | grave | ci | T/ui/Tour8PlusRowsFitTest.kt |
| REV-259 | docs/REVIEW.md:1224 | Tour8GuideNoEmptyStepTest mesure le vide de 6 dp | grave | ci | T/guide/Tour8GuideNoEmptyStepTest.kt |
| REV-260 | docs/REVIEW.md:1225 | OrdinaryTestsLeaveNothingTest attrape un fil lancé tard | grave | ci | T/human/OrdinaryTestsLeaveNothingTest.kt |
| LOT-STABLE-2-1 | docs/lots/STABLE-2.md:14 | Le test tablette « on quitte le morceau pendant qu'il joue » passe à chaque fois | grave | ci | app/src/test/.../Scenarios.kt, A/AppRoot.kt |
| EC-26 | docs/audits/ultra/EN-COURS.md:57 | RemixSongEverywhereTest « voix entendue seule » passe à chaque CI (rouge 8 fois) | gêne | ci | T/remix/RemixSongEverywhereTest.kt |
| REV-154 | docs/REVIEW.md:854 | placePunch testé; SongArrangementTest sans délai de 600 ms | gêne | ci | app/src/test/ |
| REV-165 | docs/REVIEW.md:954 | LiveVmTest et RenderWaitsForInstrumentsTest stables dans la suite complète | gêne | ci | T/live/ |
| REV-25 | docs/REVIEW.md:179 | La disposition des vumètres et le solo avec bandes inutilisées sont testés | gêne | ci | T/mixer/ |
| REV-274 | docs/REVIEW.md:1267 | Le retour à 1 du clignotement testé en Compose | gêne | ci | app/src/test/ |
| REV-224 | docs/REVIEW.md:1143 | « Les ondes ne viennent jamais » expliqué | gêne | ci | app/src/test/.../HumanRemixJourneyTest.kt |

### L16 — SON-RECETTES (styles qui sonnent faux) (ordre 2, 13 défauts)

- Fichiers : scripts/packs/recipes/*.json, scripts/packs/recipes_to_kotlin.py, M/StyleRecipes.kt, M/ LoopSpec, app/src/main/assets/instruments.json, C/DrumKit* (RET-219 seulement), tests de recettes
- Interdits : C/ hors DrumKit, app/src/main/java ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : Après la fermeture de SON-DNB (StyleRecipes.kt, bass.json, techno.json). Avant-après audio par style, MP3 en Artifact privé.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| PRO-49 | docs/PROMESSES.md:49 | L'acidcore a de nouveaux sons mélodiques (303, leads) | grave | son | scripts/packs/recipes/acidcore.json, M/StyleRecipes.kt |
| RET-208 | docs/RETOURS.md:208 | acid_house : la basse ne fait plus kick et les pistes n'entrent pas toutes d'un coup | grave | son | scripts/packs/recipes/acid_house.json, M/StyleRecipes.kt |
| RET-219 | docs/RETOURS.md:219 | Le kick house tape fort aux écouteurs, mélodie avec un effet piquant | grave | son | scripts/packs/recipes/house.json, C/DrumKit* |
| RET-229 | docs/RETOURS.md:229 | tech house : plus de volume et un kick qui tape | grave | son | scripts/packs/recipes/tech_house.json |
| RET-282b | docs/RETOURS.md:282 | Les mélodies des styles ne sont plus toutes le même vieux son de clavier 80 | grave | son | scripts/packs/recipes/*.json, M/StyleRecipes.kt |
| EC-40 | docs/audits/ultra/EN-COURS.md:64 | recipes_to_kotlin.py gère le champ db (hors fiche SON-NIVEAUX) | gêne | son | scripts/packs/recipes_to_kotlin.py |
| LOT-SON-INTEGRATION-M2-1 | docs/lots/SON-INTEGRATION-M2.md:34 | La recette « flûte » inutilisée est retirée ou réutilisée | gêne | son | app/src/main/assets/instruments.json |
| LOT-SON-NIVEAUX-1 | docs/lots/SON-NIVEAUX.md:21 | Un test fige le niveau par défaut des boucles (fader LOOP_DB) | gêne | banc | app/src/test/, model LoopSpec |
| LOT-SON-NIVEAUX-2 | docs/lots/SON-NIVEAUX.md:21 | Un niveau de boucle hors limites ne peut pas entrer dans l'appli (LoopSpec.db borné côté Kotlin) | gêne | son | LoopSpec (model) |
| PRO-14 | docs/PROMESSES.md:14 | Résonance acid house plafonnée (~0,75) dans le break | gêne | son | scripts/packs/recipes/house.json |
| RET-218 | docs/RETOURS.md:218 | Le carillon trap ne fait plus mal aux oreilles (plus bas, adouci) | gêne | son | scripts/packs/recipes/trap.json, M/StyleRecipes.kt |
| REV-172 | docs/REVIEW.md:984 | Perte au téléphone ≤ 4 LU (lo-fi, boom bap, afro house, deep house) | gêne | son | project-model/ (recettes) |
| REV-185 | docs/REVIEW.md:1030 | Drop − Break ≥ +4 (acidcore, gabber, hard techno, trance) | gêne | son | project-model/ (recettes) |

### L10 — MOTEUR-CHARGE-RESTES (mixeur, chaîne master) (ordre 3, 15 défauts)

- Fichiers : C/Mixer.cpp, C/Mixer.h, C/MasterChain*, C/Saturator*, C/Synth.cpp, C/Synth.h, C/DriveShaper.h, engine/host-tests/ (charge_tests.inc et nouveaux tests)
- Interdits : app/, JNI, les autres fichiers de C/ ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : Après la fermeture de CHARGE-MOTEUR (mêmes fichiers). Moteur = une équipe à la fois.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| LOT-CHARGE-MOTEUR-3 | origin/eq/charge-moteur:docs/lots/CHARGE-MOTEUR.md:60 | Charger un preset remet à zéro le repos des inserts (postQuiet_) | gêne | moteur | C/Mixer* |
| LOT-CHARGE-MOTEUR-4 | origin/eq/charge-moteur:docs/lots/CHARGE-MOTEUR.md:62 | Le test de réveil d'un insert endormi échoue sans le saut (test fort) | gêne | moteur | engine/host-tests/ |
| LOT-CHARGE-MOTEUR-5 | origin/eq/charge-moteur:docs/lots/CHARGE-MOTEUR.md:62 | Le saut du post-traitement du synthé a son propre test | gêne | moteur | engine/host-tests/, C/Synth* |
| LOT-CHARGE-MOTEUR-6 | origin/eq/charge-moteur:docs/lots/CHARGE-MOTEUR.md:61 | Les « 2 s » de repos valent 2 s quelle que soit la fréquence | gêne | moteur | C/Mixer* |
| REV-137 | docs/REVIEW.md:767 | Saturator::update ne recalcule pas 64 sinus à chaque réglage | gêne | moteur | C/Saturator* |
| REV-139 | docs/REVIEW.md:769 | La latence du master (68 trames) est celle de la doc | gêne | moteur | C/MasterChain*, docs/ |
| REV-141 | docs/REVIEW.md:771 | Panneau pas muet pendant la rampe de gain; MasterChain sans allocations | gêne | moteur | C/MasterChain* |
| LOT-KICK-CORRIGE-1 | docs/lots/KICK-CORRIGE.md:19 | Le Club garde du punch sans écraser le kick (vrai limiteur multibande) | gêne | son | C/MasterChain* |
| REV-173 | docs/REVIEW.md:986 | Les morceaux d'avant S7 ont leur Intro au niveau de l'export | gêne | son | C/Mixer.cpp |
| REV-42 | docs/REVIEW.md:323 | Les inserts de batterie traitent aussi les envois des pads | gêne | son | C/Mixer.cpp |
| REV-45 | docs/REVIEW.md:378 | Le limiteur ne travaille pas ~8 dB en permanence | gêne | son | C/ (MasterChain) |
| REV-105 | docs/REVIEW.md:593 | La garde de déplacement et la charge (temps CPU) sont testées | gêne | ci | engine/host-tests/ |
| REV-12 | docs/REVIEW.md:69 | Le vidage de file et le service audio ont leurs tests | gêne | ci | engine/host-tests/, app/src/test/ |
| REV-142 | docs/REVIEW.md:772 | Table du kit v2, carte étape suivante, test read16 | gêne | ci | engine/host-tests/, app/src/test/ |
| REV-174 | docs/REVIEW.md:992 | Étalement rallumé testé; rendu direct v3 bit à bit testé | gêne | ci | engine/host-tests/ |

### L02 — APPAREIL (tests sur téléphone simulé, fermeture de l'activité) (ordre 4, 9 défauts)

- Fichiers : A/MainActivity.kt, app/src/androidTest/ (EnduranceTest.kt, JourneyTest.kt), app/screenshots/ (par recordRoborazziDebug seulement, jamais à la main)
- Interdits : AppRoot.kt (EC-25 : si AppRoot doit changer, « bloqué », il passe à L17), .github/ ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| LOT-SHELL-1 | docs/lots/SHELL.md:5 | Fermer l'appli ne la fait jamais planter (Compose SlotTable) | grave | autre | A/MainActivity.kt, app/src/androidTest/ |
| EC-25 | docs/audits/ultra/EN-COURS.md:53 | L'appli ne plante plus (Compose SlotTable) à la fermeture de l'activité (D3) | grave | ci | A/MainActivity.kt; A/ui/AppRoot.kt; app/src/androidTest/ |
| REV-213 | docs/REVIEW.md:1125 | Endurance sur émulateur : ▶ fait avancer le transport | grave | ci | app/src/androidTest/.../EnduranceTest.kt |
| EC-24 | docs/audits/ultra/EN-COURS.md:31 | Le test d'endurance ne dépasse plus 5 s sur le fil principal à la 1re manche (5588 ms sur émulateur) | gêne | ci | app/src/androidTest/java/com/pocketstudio/app/EnduranceTest.kt |
| REV-14 | docs/REVIEW.md:93 | Le test de rééchantillonnage sur émulateur vérifie le son, pas seulement le nom | gêne | ci | app/src/androidTest/ |
| REV-158 | docs/REVIEW.md:891 | Une prise au clavier en mode complet est vérifiée sur l'émulateur | gêne | ci | app/src/androidTest/.../JourneyTest.kt |
| EC-22 | docs/audits/ultra/EN-COURS.md:377 | La CI ne signale plus de captures périmées (6 restantes, Build/screenshots) | gêne | ci | app/screenshots/ |
| LOT-CAPTURES-6 | docs/lots/CAPTURES.md | Captures périmées tour10-L4/f105_tuto_200 et nav/land_guide_plan réenregistrées | gêne | ci | app/screenshots/ |
| LOT-CAPTURES-7 | docs/lots/CAPTURES.md | Changements de capture sans cause écrite (tablette Piano→Stabs, « mes. »→« en boucle », couleurs des cartes) | gêne | écrans | app/screenshots/ |

### L03 — CONSTRUCTION (CI, Gradle, CMake) (ordre 5, 8 défauts)

- Fichiers : .github/workflows/ci.yml, .github/workflows/nightly.yml, app/build.gradle.kts, engine/third_party/open303.cmake, scripts/packs/libraries.json, T/bench/RealProjectsTest.kt
- Interdits : app/src/main, engine/src, scripts/ci/shards.py (sauf pour respecter « policy ») ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : Respecter la règle « CI rapide » (job < 30 min, limite ≤ 50, aucun test perdu).

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| EC-31 | docs/audits/ultra/EN-COURS.md:57 | Le Nightly RealProjectsTest ne finit plus en « classMethod FAILED » | gêne | ci | T/bench/RealProjectsTest.kt; .github/workflows/nightly.yml |
| LOT-AUDIT-0-2 | docs/lots/AUDIT-0.md:52 | Le fichier de correspondance R8 est joint à chaque Release pour lire les plantages | gêne | ci | .github/workflows/ci.yml |
| LOT-AUDIT-3-5 | docs/lots/AUDIT-3.md | Étapes émulateur du lot lancées | gêne | ci | .github/workflows/ci.yml |
| LOT-RESTES-2 | docs/lots/RESTES.md:72 | La compilation sur plusieurs ABI ne lance pas deux récupérations de sous-modules en même temps | gêne | ci | engine/third_party/open303.cmake |
| REV-3 | docs/REVIEW.md:37 | Chaque branche a son propre aperçu, une PR n'écrase pas l'aperçu d'une autre | gêne | ci | .github/workflows/ci.yml |
| REV-4 | docs/REVIEW.md:38 | Le numéro de version ne repart jamais en arrière si le workflow est recréé | gêne | ci | app/build.gradle.kts (ciVersionCode), .github/workflows/ci.yml |
| EC-42 | docs/audits/ultra/EN-COURS.md:110 | Les sons du catalogue ne dépendent plus de commits de branches eq/ (passer à une étiquette) | gêne | autre | scripts/packs/libraries.json; app/build.gradle.kts |
| LOT-BANC-COMPO-1 | docs/lots/BANC-COMPO.md (B5) | Export du banc sans -Pbench.render donne le vrai morceau, pas un son de test | gêne | banc | app/build.gradle.kts, app/src/test/java/** |

### L17 — COQUILLE (AppRoot, AppSpaces, thème, barre) (ordre 6, 14 défauts)

- Fichiers : A/ui/AppRoot.kt, A/ui/AppSpaces.kt, A/ui/theme/, A/ui/PlayStrip.kt, A/ui/ (barre compacte), A/acid/AcidLook.kt, A/synth/TrackBar.kt, A/timeline/TimelineScreen.kt (StructureSwitch seulement), ui-components/ thème
- Interdits : RhythmViewModel.kt, app/screenshots/ (record par Gradle seulement) ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : Après la fermeture d'ECRANS-RESTES. Seul lot qui touche AppRoot.kt.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| REV-261 | docs/REVIEW.md:1229 | Une première piste supprimée : comportement des pistes séparées confirmé | gêne | export | A/ui/AppRoot.kt (mixerStrips) |
| REV-37 | docs/REVIEW.md:265 | Après Annuler, une piste samplée ne joue pas le synthé un instant | grave | son | A/AppRoot / engine sync |
| LOT-AUDIT-1-1 | docs/lots/AUDIT-1.md (D-1-08) | Textes lisibles partout : contraste AA (titre de partie sur vert, dialogue, Suivre/Boucle, flèches Acid, bibliothèque, piano roll 1/8, pads plein écran) | grave | écrans | A/ui/theme/, ui-components/ |
| REV-194 | docs/REVIEW.md:1056 | La rangée de pistes de Sons défile jusqu'à la piste ouverte | grave | écrans | A/ui/AppSpaces.kt (SonsHeader) |
| REV-225 | docs/REVIEW.md:1144 | La barre Pro ne saute pas entre onglets (411 dp) | grave | écrans | A/ui/AppRoot.kt |
| REV-236 | docs/REVIEW.md:1166 | Les pastilles à deux lignes de Sons ne sont pas rognées à grande police | grave | écrans | A/ui/AppSpaces.kt, acid/AcidLook.kt, synth/TrackBar.kt |
| LOT-ECRANS-RESTES-2 | origin/eq/ecrans-restes:docs/lots/ECRANS-RESTES.md:18 | À 200 %, le sélecteur « Ligne du temps / Parties » laisse voir les outils et le bouton ⛶ | gêne | écrans | AppSpaces.kt (StructureSwitch), TimelineScreen.kt |
| LOT-ECRANS-RESTES-3 | origin/eq/ecrans-restes:docs/lots/ECRANS-RESTES.md:19 | À 200 %, les noms de la barre compacte ont tous la même taille | gêne | écrans | A/ui/ (barre compacte) |
| LOT-FIX-TE2-1 | docs/lots/FIX-TE2.md:15 | Changer de mesure dans la barre de lecture ne refait pas ~100 mesures de texte quand rien ne tient | gêne | écrans | A/ui/PlayStrip.kt |
| LOT-SESSION-SYNTH-1 | docs/lots/SESSION-SYNTH.md:20 | Renommer une partie depuis la ligne du temps marche dans l'appli (pas seulement en test) | gêne | écrans | A/AppRoot.kt |
| REV-199 | docs/REVIEW.md:1077 | Pas de course entre choix du mode et `follow` | gêne | écrans | A/ui/AppRoot.kt |
| REV-223 | docs/REVIEW.md:1142 | Contrastes WCAG AA (Morceau, dialogue, ligne du temps, Acid 303, piano roll) | gêne | écrans | app/src/main/java/com/pocketstudio/ui/ (thème) |
| REV-40 | docs/REVIEW.md:296 | Toutes les cibles à toucher font au moins 48 dp | gêne | écrans | A/ui/ |
| REV-41 | docs/REVIEW.md:297 | Un bouton « Tout déplier » existe | gêne | écrans | A/ui/ |

### L32 — TUTO-A (tuto, côté écrans) (ordre 7, 13 défauts)

- Fichiers : A/tuto/ (TutoController.kt, TutoPanel.kt), A/rhythm/RhythmScreen.kt, scripts/bench/tuto-sweep.sh, T/…/RhythmHeadTutoTest.kt, i18n ja (clés du tuto)
- Interdits : RhythmViewModel.kt (L26), AppRoot.kt ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : Tuto = un seul lot à la fois ; entre après tuto-sweep.sh complet (0 chapitre bloqué, 0 grave neuf).

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| EC-34 | docs/audits/ultra/EN-COURS.md:70 | Techno : le balayage du tuto ne trouve plus aucun grave (4 restants) | grave | tuto | A/rhythm/RhythmScreen.kt; scripts/bench/tuto-sweep.sh |
| LOT-TUTO-RESTES-1 | docs/lots/TUTO-RESTES.md:11 | Dans Batterie, les cases de la ligne Tom ne sont pas coupées par le défilement (t9-d02) | grave | tuto | A/rhythm/RhythmScreen.kt |
| REV-264 | docs/REVIEW.md:1233 | L'anneau du tuto ne se pose pas sur une case couverte par un roulement | gêne | tuto | A/rhythm/RhythmScreen.kt |
| LOT-RHYTHM-TETE-1 | docs/lots/TUTO-ECRANS.md:24 | Le robot du banc reprend le tuto sans 9 « amenées ratées » (« le tuto repris n'est jamais venu ») | gêne | banc | scripts/bench/tuto-sweep.sh, T/human/ |
| PRO-53 | docs/PROMESSES.md:53 | Série 2 de tests du tuto et correction de tous ses défauts | grave | tuto | A/tuto/ |
| EC-36 | docs/audits/ultra/EN-COURS.md:63 | Tuto fr/ja : la bulle du tuto tient sur 2 lignes sans couper | gêne | tuto | TutoPanel.kt |
| LOT-TUTO-ECRANS-4 | docs/lots/TUTO-ECRANS.md:20 | À 200 %, les flèches du tuto gardent leurs mots | gêne | tuto | A/tuto/TutoPanel.kt |
| LOT-TUTO-ECRANS-5 | docs/lots/TUTO-ECRANS.md:23 | Aucun texte coupé dans les 5 finitions du balayage (arabe, pliable, 200 %) | gêne | tuto | A/tuto/ |
| LOT-TUTO-RESTES-2 | docs/lots/TUTO-RESTES.md:15 | Le piano roll ne refait pas un saut de plus quand le panneau du tuto ne bouge pas | gêne | tuto | A/tuto/TutoController.kt, TutoPanel.kt |
| LOT-AUDIT-1-5 | docs/lots/AUDIT-1.md (MINEUR 7) | L'étape « pompe » du tuto se valide comme décrit | gêne | tuto | A/tuto/ |
| LOT-D-2 | docs/lots/D.md | La basse ne déborde pas au-dessus du Sub (passe-haut du tuto) | gêne | son | A/tuto/ |
| REV-252 | docs/REVIEW.md:1200 | Japonais : virgules, mots non expliqués, champ 曲名 | gêne | mots | A/tuto/TutoController.kt, i18n ja |
| LOT-TUTO-ECRANS-1 | docs/lots/TUTO-ECRANS.md:14 | RhythmHeadTutoTest[de] passe à chaque fois au milieu des autres tests | gêne | ci | app/src/test/.../RhythmHeadTutoTest.kt |

### L04 — BANC-HUMAIN (testeur robot, scans d'écran) (ordre 8, 14 défauts)

- Fichiers : T/human/HumanTester*.kt, T/human/LiveSongRecorder.kt, T/human/ScreenText.kt, T/human/BenchPartySounds*, T/audit/ScreenScanTest.kt, T/…/LayoutScan.kt, T/…/SpotChecks.kt, app/src/test/resources/audit/recensement-acceptes.tsv
- Interdits : app/src/main, T/human/OrdinaryTestsLeaveNothingTest.kt et HumanRemixJourneyTest.kt (L01) ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : Banc : réparation prouvée rouge avant, vert après ; scripts/bench/selftest.sh vert.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| REV-238 | docs/REVIEW.md:1172 | LayoutScan CUT remesure à la vraie largeur et refuse hors NATIVE | grave | banc | app/src/test/.../LayoutScan.kt |
| LOT-AUDIT-1-2 | docs/lots/AUDIT-1.md | Les ondes s'affichent toujours dans le Remix (HumanRemixJourneyTest stable) | gêne | banc | app/src/test/java/**/HumanRemixJourneyTest.kt |
| LOT-AUDIT-2-2 | docs/lots/AUDIT-2.md | Règle des 3 touches vérifiée (copie de brique, coupe Remix, Live Remix, accords) | gêne | banc | app/src/test/java/**/Human* |
| LOT-OUTIL-ECOUTE-1 | docs/lots/OUTIL-ECOUTE.md:17 | L'enregistrement du banc nomme la piste de mélodie (niveau de la mélodie seule mesurable) | gêne | banc | T/human/LiveSongRecorder.kt |
| LOT-SESSION-SYNTH-2 | docs/lots/SESSION-SYNTH.md:31 | Le siège du banc voit les notes dessinées dans la grille (« Grille des notes : N notes ») | gêne | banc | T/human/ScreenText.kt |
| LOT-ULTRA-P0-A-1 | docs/lots/ULTRA-P0-A.md:57 | Sur le banc, les questions de permission d'Android sont dans la langue du siège | gêne | banc | T/human/HumanTester* |
| LOT-ULTRA-P0-A-4 | docs/lots/ULTRA-P0-A.md:59 | Sur le banc, les pads du Pad Live se taisent quand on quitte Pad Live, et les pads de batterie s'entendent | gêne | banc | T/human/BenchPartySounds* |
| LOT-ULTRA-P0-B-1 | docs/lots/ULTRA-P0-B.md:28 | Les « sans ? » sont triés « évident / à expliquer » et les plafonds baissent | gêne | banc | app/src/test/resources/audit/recensement-acceptes.tsv |
| LOT-ULTRA-P0-B-2 | docs/lots/ULTRA-P0-B.md:30 | Le recensement des écrans lit tous les états et toutes les tailles, pas seulement 400 x 890 | gêne | banc | T/audit/ScreenScanTest.kt |
| LOT-ULTRA-P0-B-3 | docs/lots/ULTRA-P0-B.md:31 | Les notes en pointillé du clavier ont une vraie vérification de cible visible | gêne | banc | app/src/test/.../SpotChecks.kt |
| REV-233 | docs/REVIEW.md:1152 | slowWorkDone ne coûte pas 120 s par « attends » | gêne | banc | T/human/HumanTester.kt |
| REV-237 | docs/REVIEW.md:1168 | LayoutScan voit coupé + ellipsé et l'axe horizontal | gêne | banc | app/src/test/.../LayoutScan.kt |
| REV-246 | docs/REVIEW.md:1187 | remixHeard voit la coupure de la colonne chanson; T5-Ad-13, T5-Ca-1, T5-DEMO-VIDE tranchés | gêne | banc | app/src/test/.../HumanTester.kt |
| REV-266 | docs/REVIEW.md:1238 | Banc : reachTag, aim, attente projects_loading ne passent pas en silence | gêne | banc | T/human/HumanTester.kt |

### L07 — BANC-BENTEST (robot de la BenStudio Test) (ordre 9, 10 défauts)

- Fichiers : app/src/benTest/java/com/pocketstudio/bentest/ (Robot.kt, Retest.kt, Sorties.kt, Scenarios.kt), app/src/test/java/com/pocketstudio/bentest/ScenariosTest.kt
- Interdits : app/src/main, ScenariosVraisEcransTest.kt (L01) ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : Attendre la fin de RETOUR-V18 (R2-R5 touchent le même robot).

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| LOT-BENTEST-V16-1 | docs/lots/BENTEST-V16.md:72 | Contrôles C1/C5/C11/FIX-TE2 justes même si la partie est repliée ; C4 juste sans groupe | gêne | banc | app/src/benTest/java/com/pocketstudio/bentest/ |
| LOT-BENTEST-V17-2 | docs/lots/BENTEST-V17.md | Appli tuée entre deux tests : l'accueil propose « Reprendre » | gêne | banc | app/src/benTest/java/com/pocketstudio/bentest/Robot.kt |
| LOT-BENTEST-V17-3 | docs/lots/BENTEST-V17.md | « Envoyer le rapport maintenant » ne fausse pas le test en cours | gêne | banc | app/src/benTest/java/com/pocketstudio/bentest/Robot.kt |
| LOT-BENTEST-V17-4 | docs/lots/BENTEST-V17.md | Un plantage lu pendant un test rejoué reste un plantage, pas une note | gêne | banc | app/src/benTest/java/com/pocketstudio/bentest/Retest.kt |
| LOT-BENTEST-V18-1 | docs/lots/BENTEST-V18.md | La note « studio rouvert » n'est écrite qu'après lecture d'un écran prêt | gêne | banc | app/src/benTest/java/com/pocketstudio/bentest/Robot.kt |
| V16-11 | docs/rapports/v16/rapport.md:53,295,335-336 | L'appli ne passe plus au fond toute seule pendant un test (industrial techno « chronométrage faussé : sortie de l'appli », endurance interrompue par une sortie) | gêne | banc | app/src/benTest/java/com/pocketstudio/bentest/Sorties.kt, app/src/benTest/java/com/pocketstudio/bentest/Rapport.kt, app/src/benTest/java/com/pocketstudio/bentest/Reprise.kt |
| V18-9 | docs/rapports/v18/rapport.md:129-136 | Chaque note du carnet porte le nom de son étape (3+2 notes « retour en haut du Mix » sans nom d'étape) | gêne | banc | app/src/benTest/java/com/pocketstudio/bentest/Scenarios.kt:335, app/src/benTest/java/com/pocketstudio/bentest/Carnet.kt |
| EC-27 | docs/audits/ultra/EN-COURS.md:57 | ScenariosTest « chaque effet va sur une tranche » passe à chaque CI | gêne | ci | app/src/test/java/com/pocketstudio/bentest/ScenariosTest.kt |
| EC-28 | docs/audits/ultra/EN-COURS.md:57 | ScenariosTest « effet sans place non mesuré » passe à chaque CI | gêne | ci | app/src/test/java/com/pocketstudio/bentest/ScenariosTest.kt |
| EC-29 | docs/audits/ultra/EN-COURS.md:81 | Tablette : le morceau quitté pendant la lecture revient intact, l'autre projet est visible dans Mes projets | gêne | ci | app/src/test/java/com/pocketstudio/bentest/ScenariosVraisEcransTest.kt; A/projects/ |

### L29 — PROJETS (ouvrir, importer, échantillons, packs) (ordre 10, 15 défauts)

- Fichiers : A/projects/ (ProjectSession.kt, ProjectsViewModel.kt), A/sample/, A/packs/ZipPack.kt, A/rhythm/ZipPack.kt, A/History.kt
- Interdits : project-model (L30), AppRoot.kt ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : Sauvegarde sans perte : revue neuve obligatoire.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| REV-13 | docs/REVIEW.md:92 | Le rééchantillonnage « meilleur » est mis en cache, pas refait à chaque fois | gêne | moteur | A/sample/ |
| REV-91 | docs/REVIEW.md:530 | Les dates suivent le format de la langue | gêne | mots | A/projects/ |
| REV-123 | docs/REVIEW.md:691 | Ouvrir un projet ne fige pas l'écran jusqu'à 3 s | grave | projets | A/projects/ProjectSession.kt |
| REV-19 | docs/REVIEW.md:142 | Importer un son de 2 min ne fait pas un pic de 110 Mo | grave | projets | A/sample/ |
| REV-76 | docs/REVIEW.md:491 | L'import d'un zip limite le nombre de fichiers | grave | projets | A/projects/ (import zip) |
| LOT-AUDIT-3-3 | docs/lots/AUDIT-3.md | L'import de pack ne décompresse pas les entrées ignorées | gêne | projets | A/rhythm/ZipPack.kt |
| LOT-KICK-CORRIGE-2 | docs/lots/KICK-CORRIGE.md:72 | Un morceau créé depuis la bibliothèque, un remix ou une mission du guide garde sa propre batterie (on ne lui ajoute pas un kick) | gêne | projets | A/projects/ProjectsViewModel.kt |
| LOT-KICK-CORRIGE-4 | docs/lots/KICK-CORRIGE.md:74 | Un morceau vide enregistré avant la mise à jour est jeté, pas mis à la corbeille | gêne | projets | A/projects/ |
| LOT-TUTO-ECRANS-3 | docs/lots/TUTO-ECRANS.md:19 | Le nom choisi sert aussi pour « Fais-moi un morceau », « J'apprends », les styles en un geste et les rythmes de départ | gêne | projets | A/projects/ |
| REV-121 | docs/REVIEW.md:680 | Sauvegarde nuage au-delà de 25 Mo; renommage « illisible » | gêne | projets | A/projects/ |
| REV-134 | docs/REVIEW.md:743 | Une vieille copie locale du catalogue ne passe pas devant l'index épinglé | gêne | projets | A/packs/ |
| REV-15 | docs/REVIEW.md:94 | La limite de durée d'un son importé est claire et suffisante | gêne | projets | A/sample/ |
| REV-221 | docs/REVIEW.md:1137 | Couche depuis « Tous les sons… »; ZipPack ne décompresse pas les entrées ignorées | gêne | projets | A/packs/ZipPack.kt |
| REV-229 | docs/REVIEW.md:1147 | Effacement du premier projet intact sans corbeille; message du sauvetage juste | gêne | projets | A/projects/ |
| REV-9 | docs/REVIEW.md:66 | L'annulation illimitée ne fait pas grossir la mémoire sans fin | gêne | projets | A/History.kt |

### L19 — PARTAGE (feuille de partage) (ordre 11, 9 défauts)

- Fichiers : A/export/ShareSheet.kt, A/padlive/PerfShare.kt
- Interdits : A/synth/TrackBar.kt (L17), A/tuto/, les autres fichiers de A/export/ (L20) ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : ShareSheet.kt est un fichier partagé de la carte : seul ce lot l'ouvre.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| LOT-CAPTURES-5 | docs/lots/CAPTURES.md | courseStyleForTest hors du code de production ; R2 remet setCourseStyle(null) en finally | gêne | autre | A/export/ShareSheet.kt |
| LOT-AIDE-1 | docs/lots/AIDE.md:73 | La feuille Partager (mode simple) dit quand la cible de volume n'est pas atteinte | gêne | export | A/export/ShareSheet.kt |
| LOT-C-1 | docs/lots/C.md | La ligne des droits (RightsLine) apparaît sous la feuille Partager | gêne | export | A/export/ShareSheet.kt |
| LOT-COMPO-SORTIE-3 | docs/lots/COMPO-SORTIE.md | Fin de la feuille Partager : pas le rapport .txt, tient compte de staleFor | gêne | export | A/export/ShareSheet.kt |
| REV-84 | docs/REVIEW.md:511 | La feuille de partage s'ouvre tout de suite | gêne | export | A/export/ShareSheet.kt |
| REV-222 | docs/REVIEW.md:1141 | La feuille Partager du Mode simple dit quand la cible n'est pas atteinte; « ? » dans Pad Live | gêne | écrans | A/export/ShareSheet.kt |
| REV-257 | docs/REVIEW.md:1212 | Feuille de partage sans vide de 60 px; « + Piste » sans flèche à 130 %; 10 captures réenregistrées | gêne | écrans | A/export/ShareSheet.kt, synth/TrackBar.kt |
| REV-232 | docs/REVIEW.md:1148 | Hash du projet pas recalculé à chaque modif; bloc kit visible tuto replié | gêne | écrans | A/export/, tuto/ |
| LOT-FIX-3-1 | docs/lots/FIX-3.md | Annuler un partage Pad Live attend la fin de la tâche avant de la lâcher | gêne | export | A/padlive/PerfShare.kt:197-200 |

### L22 — PADS LIVE (ordre 12, 9 défauts)

- Fichiers : A/padlive/ (PadLiveController.kt, PadLiveScreen.kt ; pas PerfShare.kt), A/session/LivePadsFullScreen.kt, A/guide/TrackSheet.kt, A/guide/GuideListen.kt
- Interdits : A/synth/PianoRoll.kt (L25), A/rhythm/ (L26), A/padlive/PerfShare.kt (L19) ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : RET-177 : test sur téléphone de Benjamin à la fin.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| REV-219 | docs/REVIEW.md:1135 | PerfShare.cancel() suit le schéma de l'export | gêne | export | A/padlive/ |
| RET-177 | docs/RETOURS.md:177 | Le tempo se cale au premier son du Live et se règle depuis le pad | gêne | live | A/padlive/PadLiveController.kt, A/session/LivePadsFullScreen.kt |
| REV-215 | docs/REVIEW.md:1126 | Pistes séparées de la perf avec le volume de la tranche; noms longs à 360 dp | gêne | live | A/padlive/ |
| REV-245 | docs/REVIEW.md:1186 | Défi niveau 2 : couleurs des ronds distinctes | gêne | live | A/padlive/ |
| REV-241 | docs/REVIEW.md:1179 | Aucun dB en Mode simple (boîte d'effets de Pad Live, fiche de piste, écoute de référence) | gêne | mots | A/padlive/, guide/TrackSheet.kt, guide/GuideListen.kt |
| EC-50 | docs/audits/ultra/EN-COURS.md:238 | Point REC, PadLive, Fête, Défi, Acid, Tuto, lueur du guide et piano ne redessinent plus à chaque image | gêne | écrans | A/padlive/; A/synth/PianoRoll.kt |
| LOT-AIDE-2 | docs/lots/AIDE.md:73 | La barre du Pad Live (titre, tempo, REC) a son bouton « ? » d'aide | gêne | écrans | A/padlive/PadLiveScreen.kt |
| LOT-AUDIT-3-1 | docs/lots/AUDIT-3.md | Couches : choisir la couche depuis « Tous les sons… » et sur un pad calé au tempo | gêne | écrans | A/padlive/ |
| LOT-D2-5 | docs/lots/D2.md | FitText sur Fête, pads live et Rythme | gêne | écrans | A/padlive/, rhythm/ |

### L11 — MOTEUR-COEUR-A (lanceur de clips, files, pads) (ordre 13, 10 défauts)

- Fichiers : C/ClipLauncher*, C/LongFxPool*, C/SpscQueue.h, fichiers de C/ nommés par chaque défaut (grep), engine/host-tests/ (nouveaux tests)
- Interdits : C/Mixer*, C/MasterChain*, C/Synth*, C/Saturator* (L10), app/ ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : Après L10 (moteur = une équipe à la fois).

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| REV-46 | docs/REVIEW.md:380 | Changer le tempo ne fait pas cliquer les pads calés sur le tempo | grave | live | C/ |
| REV-22 | docs/REVIEW.md:159 | Les pads live ne perdent pas de coups au-delà de 64 en attente | gêne | live | C/ (pads live) |
| REV-101 | docs/REVIEW.md:589 | La réverbe empruntée n'est pas vidée dans le rappel audio | grave | moteur | C/ (LongFxPool) |
| REV-111 | docs/REVIEW.md:631 | La file des lancements ne déborde pas | gêne | moteur | C/ (ClipLauncher) |
| REV-112 | docs/REVIEW.md:632 | Les clips « une fois » sont exacts | gêne | moteur | C/ (ClipLauncher) |
| REV-24 | docs/REVIEW.md:178 | La file de commandes 4096 est surveillée, rien ne déborde en silence | gêne | moteur | C/SpscQueue.h |
| REV-100 | docs/REVIEW.md:588 | Les moteurs privés ne préparent pas toute la réserve (~28 Mo) | gêne | moteur | C/ |
| REV-103 | docs/REVIEW.md:591 | La table des cases de scène est purgée | gêne | moteur | C/ |
| REV-11 | docs/REVIEW.md:68 | Les lectures de test du moteur sont atomiques | gêne | moteur | C/ |
| REV-113 | docs/REVIEW.md:633 | automationBefore tient compte de lecture/départ | gêne | moteur | C/ |

### L05 — BANC-TESTS (tests d'audit divers) (ordre 14, 14 défauts)

- Fichiers : app/src/test/java/** : seulement les classes de test nommées par chaque défaut (voir la source) et T/…/Tour9L8ShareWordsTest.kt
- Interdits : app/src/main (dont A/padlive/ pour LOT-AUDIT-2-4 : « bloqué » si l'appli doit changer), fichiers de L01, L04, L06 ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| LOT-AUDIT-2-3 | docs/lots/AUDIT-2.md | Test d'écran : rotation pendant une coupe | gêne | banc | app/src/test/java/** |
| LOT-AUDIT-2-4 | docs/lots/AUDIT-2.md | Le banc sait jouer le Pad Live | gêne | banc | app/src/test/java/**, A/padlive/ |
| LOT-AUDIT-3-2 | docs/lots/AUDIT-3.md | Tests de mutation couvrent commitQuietEdits et redo | gêne | banc | app/src/test/java/** |
| LOT-AUDIT-3-4 | docs/lots/AUDIT-3.md | 50 mutants survivants tués par des tests | gêne | banc | app/src/test/java/** |
| LOT-B-7 | docs/lots/B.md | Le banc fait avancer une prise ● REC | gêne | banc | app/src/test/java/** |
| LOT-D-6 | docs/lots/D.md | La prise micro est testable par le banc | gêne | banc | app/src/test/java/** |
| LOT-D-7 | docs/lots/D.md | Dix doigts testés ailleurs que sur Pad Live | gêne | banc | app/src/test/java/** |
| LOT-E-2 | docs/lots/E.md | Matrice d'export complète (MATRIX_SECONDS=1000) | gêne | banc | app/src/test/java/** |
| LOT-SON-NIVEAUX-3 | docs/lots/SON-NIVEAUX.md:21 | Le test du niveau des boucles tourne sur un vrai morceau jungle, pas sur une copie de trap | gêne | banc | app/src/test/ |
| LOT-UI-RESTES-1 | docs/lots/UI-RESTES.md:20 | Un test vérifie le style et le tempo d'un morceau vide créé (createEmpty) | gêne | banc | app/src/test/ |
| LOT-UI-RESTES-2 | docs/lots/UI-RESTES.md:20 | Tour9L8ShareWordsTest cherche « 23 » dans la bonne ligne, pas dans tout l'écran | gêne | banc | app/src/test/.../Tour9L8ShareWordsTest.kt |
| REV-234 | docs/REVIEW.md:1153 | Tour3*RenameIdleTest stable au milieu des Bench* | gêne | banc | app/src/test/ |
| REV-239 | docs/REVIEW.md:1173 | Plafonds CONTRAST des dialogues rebaissés | gêne | banc | app/src/test/ |
| REV-254 | docs/REVIEW.md:1202 | Tour6TutoLineGoTest n'hérite pas d'indices; shareMenu pas bloqué | gêne | banc | app/src/test/ |

### L26 — RYTHME (boîte à rythmes) (ordre 15, 9 défauts)

- Fichiers : A/rhythm/RhythmViewModel.kt (sections nommées seulement), A/rhythm/DrumPattern.kt, autres fichiers de A/rhythm/ nommés par les défauts
- Interdits : A/rhythm/RhythmScreen.kt (TUTO-A), A/rhythm/ZipPack.kt (L29), A/padlive/ (L22) ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| REV-61 | docs/REVIEW.md:399 | Tourner le téléphone n'arrête pas l'enregistrement micro d'un pad | grave | live | A/rhythm/ |
| LOT-RESTES-1 | docs/lots/RESTES.md:71 | « Jouer depuis la partie choisie » suit la bonne partie après suppression, déplacement ou changement de morceau | gêne | live | A/rhythm/RhythmViewModel.kt |
| REV-147 | docs/REVIEW.md:806 | Le mode Drop n'est pas remis à zéro (m13); chooseKit ne vide pas les pads (m14) | gêne | projets | A/rhythm/ |
| LOT-AUDIT-1-8 | docs/lots/AUDIT-1.md | Écart Drop−Break d'au moins 4 LU ; basse techno industrielle ; attaque régulière (B6) | gêne | son | A/rhythm/ |
| LOT-B-4 | docs/lots/B.md | Les packs utilisent leurs propres sons, pas ceux de l'appli | gêne | son | A/rhythm/ |
| LOT-D-3 | docs/lots/D.md (MINEUR 5) | Les triolets ne débordent pas (DrumPattern.sanitized) | gêne | son | A/rhythm/DrumPattern.kt |
| LOT-D-4 | docs/lots/D.md (MINEUR 8) | 808 trap juste | gêne | son | A/rhythm/ |
| REV-217 | docs/REVIEW.md:1132 | Fête, carte des pads live et Rythme utilisent FitText | gêne | écrans | A/rhythm/, padlive/ |
| REV-227 | docs/REVIEW.md:1145 | 295 éléments sans nom (256 dans la grille des pads); 6 724 « sans ? » triés | gêne | écrans | A/rhythm/ |

### L27 — SESSION (forme du morceau, accords) (ordre 16, 10 défauts)

- Fichiers : A/session/ (SongShape.kt, SongChords.kt, SessionScreen.kt ; pas LivePadsFullScreen.kt), A/ui/Pace.kt
- Interdits : A/session/LivePadsFullScreen.kt (L22), AppRoot.kt ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| LOT-COMPO-MODELE-1 | docs/lots/COMPO-MODELE.md | L'Intro finale est renommée « Fin » | gêne | projets | A/session/SongShape.kt |
| LOT-COMPO-MODELE-2 | docs/lots/COMPO-MODELE.md | Rétro/Groove : la première montée n'est pas que batterie | gêne | son | A/session/SongShape.kt |
| LOT-COMPO-MODELE-3 | docs/lots/COMPO-MODELE.md | Scènes identiques recopiées à la main regroupées | gêne | projets | A/session/ |
| LOT-COMPO-MODELE-4 | docs/lots/COMPO-MODELE.md | Le repli suit la partie, pas son numéro ; « mélange » montré ; Couplet copié sans ligne 303 ; test du repli au 2e appui | gêne | écrans | A/session/ |
| LOT-COMPO-SORTIE-6 | docs/lots/COMPO-SORTIE.md | scenesToggledAmong ne retire pas les parties hors morceau | gêne | projets | A/session/ |
| LOT-AUDIT-1-4 | docs/lots/AUDIT-1.md (MINEUR 3) | Changer de mode pendant le suivi ne crée pas de course | gêne | écrans | A/session/ |
| LOT-CAPTURES-3 | docs/lots/CAPTURES.md | La bande d'accords compte les parties, pas les groupes | gêne | écrans | A/session/SongChords.kt |
| LOT-CAPTURES-4 | docs/lots/CAPTURES.md | Le titre de ligne fusionnée ne déborde pas (maxLines) | gêne | écrans | A/session/ |
| LOT-SESSION-SYNTH-3 | docs/lots/SESSION-SYNTH.md:43 | La fiche d'une partie dans Session connaît le morceau (mêmes infos que dans la chronologie) | gêne | écrans | A/session/SessionScreen.kt |
| RET-206c | docs/RETOURS.md:206 | Les écrans (structure…) ne font plus d'images lentes | gêne | écrans | A/session/, A/ui/Pace.kt |

### L21 — LIVE (écran Live) (ordre 17, 10 défauts)

- Fichiers : A/live/
- Interdits : A/padlive/ (L22), engine/ ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| REV-102 | docs/REVIEW.md:590 | Double toucher sur la même case sans effet de bord | gêne | live | A/live/ |
| REV-114 | docs/REVIEW.md:634 | Des scènes déplacées pendant une prise restent justes | gêne | live | A/live/ |
| REV-116 | docs/REVIEW.md:646 | Effets tenus et grille quantisée; ambiance tenue avec TalkBack; fondu de crossover | gêne | live | A/live/ |
| REV-130 | docs/REVIEW.md:731 | Deux doigts sur une colonne du Live jouent juste | gêne | live | A/live/ |
| REV-216 | docs/REVIEW.md:1132 | Case Remix : « Écouter » dans le menu, passages qui suivent un déplacement | gêne | live | A/live/ |
| REV-268 | docs/REVIEW.md:1247 | Lumières des pads sur une horloge commune; respiration à l'heure | gêne | live | A/live/ |
| REV-66 | docs/REVIEW.md:435 | Le chrono d'une prise live ne compte pas la mesure de décompte | gêne | live | A/live/ |
| REV-83 | docs/REVIEW.md:510 | Une prise en « rester sur ma scène » se range au bon endroit | gêne | live | A/live/ |
| REV-117 | docs/REVIEW.md:647 | Les réglages d'effet vont dans la même étape d'annulation; la page ne se replie pas en défilant les puces | gêne | écrans | A/live/ |
| REV-77 | docs/REVIEW.md:492 | Tourner pendant une prise ne reconstruit pas le GM | gêne | live | A/ |

### L12 — MOTEUR-COEUR-B (séquenceur et restes du cœur) (ordre 18, 10 défauts)

- Fichiers : C/Sequencer*, fichiers de C/ nommés par chaque défaut (grep), engine/host-tests/ (nouveaux tests)
- Interdits : fichiers de L10 et L11, app/ ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : Après L11.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| REV-43 | docs/REVIEW.md:324 | Une note tenue n'est pas coupée à la mesure dans une ligne de 2 mesures | grave | son | C/ (Sequencer) |
| REV-119 | docs/REVIEW.md:668 | 16 voies d'automation; master pas en retard de ~30 ms; lancement glissé | gêne | moteur | C/ |
| REV-126 | docs/REVIEW.md:707 | DaisySP et Plaits n'ont pas un hasard partagé | gêne | moteur | C/ |
| REV-127 | docs/REVIEW.md:708 | Les effets au repos ne coûtent rien; pas de saut au retour du LFO | gêne | moteur | C/ |
| REV-129 | docs/REVIEW.md:729 | Les commandes ont une priorité | gêne | moteur | C/ |
| REV-145 | docs/REVIEW.md:800 | SetKitVersion ne remet pas tout à zéro (m6) | gêne | moteur | C/ |
| REV-48 | docs/REVIEW.md:383 | Un coup au changement de partie va à la nouvelle scène | gêne | moteur | C/ |
| REV-58 | docs/REVIEW.md:396 | La file ne refuse pas de commandes après 100 ms | gêne | moteur | C/ |
| REV-59 | docs/REVIEW.md:397 | Une resynchro complète ne se fait pas en un seul rappel audio | gêne | moteur | C/ |
| REV-71 | docs/REVIEW.md:468 | Pas d'événement de temps laissé en attente | gêne | moteur | C/ |

### L15 — MOTEUR-APPLI (AudioHost, JNI, latence, aperçu) (ordre 19, 12 défauts)

- Fichiers : A/audio/, A/latency/, A/preview/, engine/src/main/cpp/android/AudioHost*, engine/src/main/cpp/jni/, EJ/NativeEngine.kt, LiveDrive (grep)
- Interdits : engine/src/main/cpp/core/, AppRoot.kt ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : JNI = une équipe moteur à la fois : pas en même temps que L10 à L14.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| REV-65 | docs/REVIEW.md:420 | Le focus audio couvre aussi les pads live | gêne | live | A/audio/ |
| REV-72 | docs/REVIEW.md:483 | Débrancher le casque arrête aussi les pads live | gêne | live | A/audio/ |
| RET-206b | docs/RETOURS.md:206 | La latence aller-retour mesurée n'est plus rouge (958 ms) | gêne | moteur | engine/src/main/cpp/android/AudioHost* |
| REV-1 | docs/REVIEW.md:35 | Démarrer ou arrêter le son ne fige jamais l'écran (flux lancé hors du fil principal) | gêne | moteur | A/audio/ (AudioHost) |
| REV-128 | docs/REVIEW.md:728 | Les aperçus utilisent un moteur léger | gêne | moteur | A/preview/ |
| REV-152 | docs/REVIEW.md:825 | Le passage JNI est vérifiable | gêne | moteur | engine/src/main/cpp/jni/ |
| REV-171 | docs/REVIEW.md:980 | L'estimation du gain direct ne jette pas 21 Mo | gêne | moteur | A/ (LiveDrive) |
| REV-5 | docs/REVIEW.md:39 | La mesure de latence est rapide (pas de corrélation brute de ~100 ms) | gêne | moteur | A/latency/ |
| REV-6 | docs/REVIEW.md:40 | Tourner le téléphone ne coupe jamais le son, même brièvement | gêne | moteur | A/audio/ |
| REV-8 | docs/REVIEW.md:65 | Une file de commandes pleine ne perd pas de geste en silence (retour de nativePost lu) | gêne | moteur | engine/src/main/cpp/jni/, app/.../NativeEngine.kt |
| REV-169 | docs/REVIEW.md:974 | L'Intro en direct sonne aussi fort qu'à l'export (riddim, jersey club) | gêne | son | A/ (LiveDrive) |
| REV-34 | docs/REVIEW.md:229 | L'aperçu statique AudioTrack n'a pas de limites gênantes | gêne | son | A/preview/ |

### L20 — EXPORT-FICHIERS (WAV, FLAC, AAC, MIDI) (ordre 20, 10 défauts)

- Fichiers : A/export/ sauf ShareSheet.kt (ExportService.kt, ExportCheck.kt, AacEncoder.kt, AudioDecoder, CodecPump, Midi*.kt, Flac*.kt, WavExporter.kt)
- Interdits : A/export/ShareSheet.kt (L19), engine/ ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| REV-51 | docs/REVIEW.md:388 | Un long export en arrière-plan tient grâce à un service au premier plan | grave | export | A/export/ |
| LOT-B-6 | docs/lots/B.md | Pistes séparées hors pads et volume « Pads live » appliqué aux fichiers | gêne | export | A/export/ExportService.kt |
| LOT-COMPO-SORTIE-2 | docs/lots/COMPO-SORTIE.md (C10) | Le volume affiché d'un M4A tient compte du gain de protection | gêne | export | A/export/ExportCheck.kt:183, AacEncoder.kt |
| REV-156 | docs/REVIEW.md:873 | Mineurs d'export M4A (boxing du décodeur, copie restée dans Musique après annulation, END_MS, écart d'écoute, « Continuer » après import) | gêne | export | A/export/ (AudioDecoder, CodecPump) |
| REV-20 | docs/REVIEW.md:143 | L'export MIDI garde deux notes identiques qui se chevauchent | gêne | export | A/export/Midi*.kt |
| REV-36 | docs/REVIEW.md:247 | L'export FLAC compresse vraiment (LPC) | gêne | export | A/export/Flac*.kt |
| REV-60 | docs/REVIEW.md:398 | L'export MIDI contient arpèges et roulements | gêne | export | A/export/ |
| REV-62 | docs/REVIEW.md:400 | « Partager » marche pour un export de plus d'une heure | gêne | export | A/export/WavExporter.kt |
| REV-85 | docs/REVIEW.md:512 | La durée annoncée est celle de l'export | gêne | export | A/export/ |
| LOT-COMPO-SORTIE-4 | docs/lots/COMPO-SORTIE.md | Message de fin d'export au pluriel quand plusieurs fichiers | gêne | mots | A/export/ExportService.kt |

### L24 — GUIDE (fiches de piste) (ordre 21, 13 défauts)

- Fichiers : A/guide/ (GuideViewModel.kt, GuidePanel.kt, …)
- Interdits : A/guide/TrackSheet.kt et GuideListen.kt (L22), engine/ ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| REV-159 | docs/REVIEW.md:910 | fx.vocal/fx.sub; alerte « plus tard » mémorisée; pourcentage de l'assistant | gêne | autre | A/guide/ |
| REV-161 | docs/REVIEW.md:928 | Couche du dernier Drop avec le son du pack; « Ce qui joue » voit les pistes muettes; guide du morceau voit le Drop 1A | gêne | autre | A/guide/ |
| REV-175 | docs/REVIEW.md:997 | Une action du Guide ne se rejoue pas sur le morceau suivant; le Mode simple n'analyse pas deux fois | gêne | autre | A/guide/ |
| REV-228 | docs/REVIEW.md:1146 | « C'est fait » et « Annuler » du Guide quand rien n'a changé | gêne | autre | A/guide/GuideViewModel.kt |
| REV-181 | docs/REVIEW.md:1015 | Une référence de 120 s ne tient pas 46 Mo en mémoire | gêne | moteur | A/guide/ |
| REV-182 | docs/REVIEW.md:1019 | Le guide du morceau change de langue avec l'appli | gêne | mots | A/guide/ |
| REV-177 | docs/REVIEW.md:1007 | Défaire un Break ne laisse pas de point de courbe ni d'effet « joue dans » | gêne | projets | A/guide/ |
| REV-180 | docs/REVIEW.md:1010 | La référence est gardée avec le projet | gêne | projets | A/guide/ |
| REV-179 | docs/REVIEW.md:1009 | Throw, respiration du filtre et balance couvrent pistes et pads | gêne | son | A/guide/ |
| REV-176 | docs/REVIEW.md:1002 | La fiche du Guide se ferme au changement de projet; « Annuler » à portée | gêne | écrans | A/guide/ |
| REV-178 | docs/REVIEW.md:1008 | Une mesure du Guide en échec le dit | gêne | écrans | A/guide/ |
| REV-183 | docs/REVIEW.md:1020 | « Changer un son » et « Enregistre une mélodie » ont un bouton principal | gêne | écrans | A/guide/ |
| REV-184 | docs/REVIEW.md:1029 | Options du Guide, lien de la fiche et couches visibles sans défiler; 5e piste visible panneau ouvert | gêne | écrans | A/guide/GuidePanel.kt |

### L25 — SYNTH et PIANO ROLL (ordre 22, 12 défauts)

- Fichiers : A/synth/ (PianoRoll.kt ; pas TrackBar.kt), A/roll/PianoRoll*.kt, A/acid/ (pas AcidLook.kt)
- Interdits : A/synth/TrackBar.kt et A/acid/AcidLook.kt (L17), engine/ ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| REV-97 | docs/REVIEW.md:567 | ● sur le synthé n'allonge pas la scène à 4 mesures | gêne | live | A/synth/ |
| REV-163 | docs/REVIEW.md:952 | La puce des pads d'accords ne se confond pas avec les Pads du Live | gêne | mots | A/synth/ |
| REV-253 | docs/REVIEW.md:1201 | « Accords à toucher » donne le bon nombre | gêne | mots | A/synth/ |
| REV-118 | docs/REVIEW.md:658 | Le style acid ne se devine pas au nom; clavier au-dessus de Do8 | gêne | son | A/acid/ |
| REV-167 | docs/REVIEW.md:969 | Leads : test Plaits FM vélocité v3, « Piano FM » reconnu, noms Nappe/Nappes distincts | gêne | son | A/synth/ |
| LOT-SESSION-SYNTH-6 | docs/lots/SESSION-SYNTH.md:44 | Pendant le tuto, le piano roll ne reste pas bloqué sur une seule partie (singleFor) | gêne | tuto | A/roll/PianoRoll*.kt |
| REV-10 | docs/REVIEW.md:67 | La tête de lecture de l'acid suit sa propre longueur, pas le pas de la batterie | gêne | écrans | A/acid/ |
| REV-151 | docs/REVIEW.md:823 | La touche de dessin (m11) répond | gêne | écrans | A/synth/ |
| REV-164 | docs/REVIEW.md:953 | Couché, « Garder » d'une prise est visible sans défiler | gêne | écrans | A/synth/ |
| REV-18 | docs/REVIEW.md:141 | La voie de force du piano roll ne remplace pas toute la boucle | gêne | écrans | A/synth/PianoRoll.kt |
| REV-195 | docs/REVIEW.md:1060 | Les outils du piano roll ne passent pas sous « Partie : A » | gêne | écrans | A/synth/PianoRoll.kt |
| REV-38 | docs/REVIEW.md:294 | Le clavier suit la carte entière correctement | gêne | écrans | A/synth/ |

### L23 — REMIX (ordre 23, 13 défauts)

- Fichiers : A/remix/ (StemStore.kt, CutScreen.kt, TimeStretch, YIN), A/generate/ (partie écran de REV-89 seulement)
- Interdits : engine/, A/generate/ hors REV-89 (L29b) ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| LOT-D2-4 | docs/lots/D2.md | Une scène poussée ne renvoie pas le passage Remix | gêne | live | A/remix/ |
| REV-16 | docs/REVIEW.md:109 | Les longues pistes séparées ne restent pas toutes en mémoire | gêne | moteur | A/remix/StemStore.kt |
| LOT-D2-2 | docs/lots/D2.md | Briques supprimées ou déplacées : les passages suivent la brique | gêne | projets | A/remix/ |
| REV-122 | docs/REVIEW.md:681 | Un zip Remix énorme et un recalcul à chaque geste évités | gêne | projets | A/remix/ |
| REV-206 | docs/REVIEW.md:1102 | Pistes séparées : effets, couper/déplacer/fondus par piste | gêne | projets | A/remix/ |
| REV-75 | docs/REVIEW.md:490 | StemStore ne relit pas tous les projets et n'a pas de repère périmé | gêne | projets | A/remix/StemStore.kt |
| REV-150 | docs/REVIEW.md:821 | stretchPcm marche au-delà de 7 min | gêne | son | A/remix/ (TimeStretch) |
| REV-209 | docs/REVIEW.md:1110 | Hauteur de la voix en notes vérifiée sur la vraie voix | gêne | son | A/remix/ (YIN) |
| REV-21 | docs/REVIEW.md:158 | Arrêter l'écoute du Remix ne fait pas de clic | gêne | son | A/remix/ |
| REV-52 | docs/REVIEW.md:389 | Le Remix permet plus d'un repère et l'étirement ne fige pas | gêne | son | A/remix/ |
| REV-196 | docs/REVIEW.md:1061 | « → Pad » laisse choisir le pad; « → Pad / → Live » unifiés | gêne | écrans | A/remix/ |
| REV-263 | docs/REVIEW.md:1232 | La découpe ne défile pas vers un vieux message | gêne | écrans | A/remix/CutScreen.kt |
| REV-89 | docs/REVIEW.md:528 | Générer et Remix gardent leur défilement | gêne | écrans | A/generate/, remix/ |

### L28 — MORCEAU et TIMELINE (ordre 24, 10 défauts)

- Fichiers : A/song/, A/timeline/ (pas la partie StructureSwitch de TimelineScreen.kt : L17)
- Interdits : engine/ (REV-23 partie moteur : « bloqué »), AppRoot.kt ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : Après L17 (TimelineScreen.kt).

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| REV-23 | docs/REVIEW.md:177 | Une piste muette modifiée pendant la lecture du morceau reste muette | grave | moteur | A/song/, C/ |
| REV-99 | docs/REVIEW.md:587 | Le rééchantillonnage du morceau ne tourne pas sur le fil de l'écran | grave | moteur | A/song/ |
| REV-73 | docs/REVIEW.md:484 | On peut supprimer une scène vide | gêne | projets | A/song/ |
| REV-81 | docs/REVIEW.md:508 | songIndexAfterInsert est juste | gêne | projets | A/song/ |
| REV-82 | docs/REVIEW.md:509 | L'annulation se souvient de la partie « suivante » | gêne | projets | A/song/ |
| REV-95 | docs/REVIEW.md:552 | La voix du morceau ne reste pas sur sa mesure quand on insère | gêne | projets | A/song/ |
| REV-110 | docs/REVIEW.md:630 | La colonne Remix coupée apparaît dans la bande du morceau | gêne | écrans | A/song/ |
| REV-86 | docs/REVIEW.md:513 | Le menu ⋮ suit sa ligne après un déplacement | gêne | écrans | A/song/ |
| LOT-SESSION-SYNTH-4 | docs/lots/SESSION-SYNTH.md:43 | « Toutes les N » ferme la fiche au lieu de la laisser au-dessus de l'éditeur ouvert | gêne | écrans | A/timeline/ |
| LOT-SESSION-SYNTH-5 | docs/lots/SESSION-SYNTH.md:44 | « Jouée 1 fois… Modifier : » n'apparaît pas au-dessus d'un « Toutes les parties » grisé | gêne | écrans | A/timeline/ |

### L33 — TUTO-B (tuto, contenus et contrôles) (ordre 25, 12 défauts)

- Fichiers : project-model/src/main/resources/tutos/, M/tuto/TutoChecks.kt, app/src/main/assets/guides/, scripts/make_guides.py, T/tuto/ (TutoJourneyTest.kt, TutoMidsBench.kt), T/human/TutoAnchor.kt, app/src/test/resources/readability-facile-exceptions.txt, tuto-moment-exceptions.txt
- Interdits : A/tuto/ (sauf si L32 est fermé), AppRoot.kt ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : Après L32 (tuto = un lot à la fois).

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| LOT-SON-STYLES-3-1 | docs/lots/SON-STYLES-3.md:51 | La carte du guide jungle ne parle pas de « 808 » (la basse jungle est la Basse ronde) | gêne | mots | app/src/main/assets/guides/jungle.json, scripts/make_guides.py |
| EC-45 | docs/audits/ultra/EN-COURS.md:122 | Tuto : comportement G2b tranché et réparé sans casser les parcours | gêne | tuto | rapport t11-tuto.md; tutos |
| EC-46 | docs/audits/ultra/EN-COURS.md:122 | Tuto : comportement G7 tranché et réparé sans casser les parcours | gêne | tuto | rapport t11-tuto.md; tutos |
| LOT-AUDIT-1-3 | docs/lots/AUDIT-1.md (D-1-16) | Leçons Pro liquid dnb et jungle : médiums au bon niveau (−8,5 et −4,6 dB) | gêne | tuto | T/tuto/TutoMidsBench.kt, A/tuto/ |
| LOT-KICK-CORRIGE-3 | docs/lots/KICK-CORRIGE.md:73 | L'étape « sidechain » du guide ne se valide pas toute seule dès qu'une basse joue | gêne | tuto | app/src/main/assets/guides/, A/tuto/ |
| REV-198 | docs/REVIEW.md:1076 | Dans le tuto, la basse ne mange pas le grave de la Sub | gêne | tuto | project-model/src/main/resources/tutos/ |
| REV-201 | docs/REVIEW.md:1079 | Étape « pompe » (sidechain) dans le tuto des styles club | gêne | tuto | project-model/src/main/resources/tutos/ |
| REV-202 | docs/REVIEW.md:1080 | La 808 du trap tape dans le tuto | gêne | tuto | project-model/src/main/resources/tutos/trap.json |
| REV-262 | docs/REVIEW.md:1231 | « Je le fais » ne retire pas une courbe de l'utilisateur et l'étape se coche quand tout est plein | gêne | tuto | M/tuto/TutoChecks.kt |
| REV-275 | docs/REVIEW.md:1270 | Deux notes superposées dans le tuto : la douce n'est pas masquée; message de l'accord mixte | gêne | tuto | project-model/.../tuto/TutoChecks.kt |
| REV-255 | docs/REVIEW.md:1210 | Exceptions de lisibilité périmées refusées, avec plafond | gêne | ci | app/src/test/resources/readability-facile-exceptions.txt, tuto-moment-exceptions.txt |
| REV-267 | docs/REVIEW.md:1241 | TutoJourneyTest et TutoAnchor ne sautent pas d'étape en silence | gêne | ci | T/tuto/TutoJourneyTest.kt, human/TutoAnchor.kt |

### L13 — SON-DSP-A (instruments) (ordre 26, 12 défauts)

- Fichiers : C/Effects.cpp, C/Arp*, C/TinySoundFont*, C/ (808), fichiers de C/ nommés par chaque défaut, engine/host-tests/
- Interdits : fichiers de L10 à L12, project-model (recettes : L16), app/ ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : Après L12. Avant-après audio par scripts/live-bench.sh.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| REV-108 | docs/REVIEW.md:601 | Les potards par scène ne sautent pas à la dernière mesure | gêne | son | C/ |
| REV-125 | docs/REVIEW.md:706 | Chorus et LFO Mouvement repartent avec le transport; charleys en phase | gêne | son | C/Effects.cpp |
| REV-132 | docs/REVIEW.md:737 | Nouveau projet sans saut de gain; pas de clic en réécrivant la queue d'un pad; fondu d'échange pas tardif | gêne | son | C/ |
| REV-138 | docs/REVIEW.md:768 | Pas de saut de wetGain; pas de filtre en peigne pendant le fondu du gate | gêne | son | C/ |
| REV-140 | docs/REVIEW.md:770 | Compresseur en Auto par défaut, préréglage Punch, garde upgraded() testée | gêne | son | C/, project-model/ |
| REV-144 | docs/REVIEW.md:784 | Drop − Break, HIIR, table PLR | gêne | son | engine/, project-model/ |
| REV-146 | docs/REVIEW.md:801 | L'enveloppe de la 808 est juste (m7) | gêne | son | C/ (808) |
| REV-187 | docs/REVIEW.md:1034 | Leads : vélocité, mouvement des nappes, centroïde | gêne | son | C/, project-model/ |
| REV-190 | docs/REVIEW.md:1046 | Mono/Stéréo d'entrée sans saut; chorus stéréo garde sa queue au départ | gêne | son | C/ |
| REV-26 | docs/REVIEW.md:193 | L'arpégiateur n'oublie pas les touches tenues à l'arrêt | gêne | son | C/ (Arp) |
| REV-27 | docs/REVIEW.md:194 | Le pitch bend marche sur les instruments GM | gêne | son | C/ (TinySoundFont) |
| REV-57 | docs/REVIEW.md:395 | Le synthé GM ne manque pas de voix (48) | gêne | son | C/ (TinySoundFont) |

### L14 — SON-DSP-B (stems, filtres, découpe) (ordre 27, 13 défauts)

- Fichiers : C/StemPlayer*, C/SweepFilter*, C/Chopper*, fichiers de C/ nommés par chaque défaut, engine/host-tests/
- Interdits : fichiers de L10 à L13, A/layers/ et A/guide/ (partie appli : « bloqué ») ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : Après L13.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| REV-32 | docs/REVIEW.md:226 | Une voix relancée ne saute pas de panoramique | gêne | son | C/ |
| REV-33 | docs/REVIEW.md:227 | Le filtre balayé ne garde pas de saturation interne | gêne | son | C/ (SweepFilter) |
| REV-47 | docs/REVIEW.md:381 | Le Remix ne saute pas de position au changement de tempo | gêne | son | C/ (StemPlayer) |
| REV-53 | docs/REVIEW.md:391 | Ajouter ou retirer un effet ne fait pas de clic | gêne | son | C/ |
| REV-54 | docs/REVIEW.md:392 | Un son remplacé s'éteint en fondu, pas sec | gêne | son | C/ |
| REV-55 | docs/REVIEW.md:393 | Les pistes séparées démarrent en fondu | gêne | son | C/ (StemPlayer) |
| REV-56 | docs/REVIEW.md:394 | Le métronome passe après les effets du master comme attendu | gêne | son | C/ |
| REV-64 | docs/REVIEW.md:418 | Le roulement avec swing et les coups MIDI groupés jouent juste | gêne | son | C/ |
| REV-70 | docs/REVIEW.md:467 | Le Chopper suit le swing | gêne | son | C/ (Chopper) |
| REV-78 | docs/REVIEW.md:493 | Le filtre XY à 10 ms a la bonne coupure | gêne | son | C/ |
| REV-115 | docs/REVIEW.md:635 | Une boucle figée ne perd pas de détail; test Kotlin→moteur de bout en bout | gêne | son | app/, engine/ |
| REV-160 | docs/REVIEW.md:919 | Automation et sidechain tiennent compte des couches; couche rallumée relance ses notes | gêne | son | A/layers/, engine/ |
| REV-166 | docs/REVIEW.md:965 | Sub et basse sans exciteurs qui s'additionnent; carte « Le sub » sans saturation en plus; « Doubles-croches » sur une ligne | gêne | son | A/guide/, engine/ |

### L18 — MIXEUR et petits composants (ordre 28, 9 défauts)

- Fichiers : A/mixer/ (MixerScreen.kt, EffectsBox.kt), A/ui/HelpLabels*, A/ui/SelectAllTextField.kt, A/ui/LinkRow*
- Interdits : AppRoot.kt (REV-261 mixerStrips est dans L17), A/export/ ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| EC-37 | docs/audits/ultra/EN-COURS.md:91 | Le réglage P-g17 (mix/export) a un effet audible prouvé | gêne | export | A/mixer/ |
| REV-63 | docs/REVIEW.md:401 | Bouger un fader n'envoie pas tout le mixeur | gêne | moteur | A/mixer/ |
| EC-53 | docs/audits/ultra/EN-COURS.md:248 | T11-MIX-TAB (n°6) traité | gêne | écrans | A/mixer/ |
| LOT-COMPO-SORTIE-5 | docs/lots/COMPO-SORTIE.md | « Joue dans » visible même sur un morceau d'une partie ; effet audible hors morceau | gêne | écrans | A/mixer/EffectsBox.kt |
| REV-249 | docs/REVIEW.md:1192 | Coche « Sauvegardé » à 130 %; Mix à 200 % (axes, noms, « Lautstärke −14 ») | gêne | écrans | A/mixer/ |
| REV-265 | docs/REVIEW.md:1234 | fitProbe n'alloue pas à chaque recomposition | gêne | écrans | A/mixer/MixerScreen.kt |
| REV-162 | docs/REVIEW.md:951 | Les étiquettes « ? » de la barre du haut s'affichent toutes sur téléphone | gêne | écrans | A/ui/HelpLabels* |
| REV-230 | docs/REVIEW.md:1147 | « 1 » pas partagé entre un son et « Prise 1 »; curseur pas avalé (SelectAllTextField) | gêne | écrans | A/ui/SelectAllTextField.kt |
| REV-240 | docs/REVIEW.md:1174 | LinkRow a une marge; règle 13 (FLAC, Piste par piste hors Avancé) | gêne | écrans | A/ui/LinkRow, export/ |

### L30 — MODELE (project-model) (ordre 29, 8 défauts)

- Fichiers : project-model/src/main/kotlin/ (hors StyleRecipes.kt et LoopSpec : L16 ; hors tuto/ : TUTO-B), M/…/DefaultNames.kt, project-model drums
- Interdits : M/StyleRecipes.kt, M/tuto/, app/ (REV-35 partie A/rhythm : « bloqué ») ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| REV-120 | docs/REVIEW.md:669 | Un morceau de 1024 mesures garde un JSON raisonnable | gêne | projets | project-model/src/main/kotlin/ |
| REV-149 | docs/REVIEW.md:808 | MelodyBuilder a sa garde (m16) | gêne | projets | project-model/src/main/kotlin/ |
| REV-200 | docs/REVIEW.md:1078 | Un triolet ne déborde pas dans la boucle suivante | gêne | projets | project-model/ (sanitized) |
| REV-50 | docs/REVIEW.md:385 | Les longueurs du roll et de l'acid hors 4/4 ne sont pas forcées en multiples de 16 | gêne | projets | project-model/src/main/kotlin/ |
| REV-74 | docs/REVIEW.md:489 | La dernière scène vide n'est pas retirée si sa longueur a changé | gêne | projets | project-model/src/main/kotlin/ |
| REV-98 | docs/REVIEW.md:568 | Une boucle 3/4 d'une mesure ne devient pas deux; noms « Batterie Song » propres | gêne | projets | project-model/src/main/kotlin/ |
| REV-35 | docs/REVIEW.md:230 | La hauteur par coup va jusqu'à ±24 comme annoncé | gêne | son | project-model/.../drums, app/.../rhythm/ |
| REV-251 | docs/REVIEW.md:1196 | KIT_VOICES et DrumKitInfo.names ne divergent pas (test d'égalité) | gêne | projets | project-model/.../DefaultNames.kt |

### L31 — SERVICES (journal, mise à jour, rapport de bug, génération, séparation) (ordre 30, 8 défauts)

- Fichiers : A/journal/, A/update/, A/bugreport/, A/generate/ (hors partie de REV-89), A/separation/SeparationService.kt, un nouvel écran pour LOT-AUDIT-0-1
- Interdits : AppRoot.kt (brancher le nouvel écran : « bloqué », passe par L17), THIRD_PARTY.md (L09) ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| LOT-AUDIT-0-7 | docs/lots/AUDIT-0.md:19 | La séparation vérifie la permission avant d'agir (MissingPermission) | gêne | autre | A/separation/SeparationService.kt |
| REV-131 | docs/REVIEW.md:732 | Le journal ne pèse pas 2,7 Mo | gêne | autre | A/journal/ |
| REV-155 | docs/REVIEW.md:865 | Bugs mineurs du « Signaler un bug » (bitmaps, cache, 5 places, langue du journal, code mort, plantage natif écrasé) | gêne | autre | A/bugreport/ |
| REV-17 | docs/REVIEW.md:127 | Le journal ne s'écrit jamais sur le fil de l'écran | gêne | autre | A/journal/ |
| REV-2 | docs/REVIEW.md:36 | Une mise à jour lancée en arrière-plan laisse une notification pour finir l'installation | gêne | autre | A/update/ |
| REV-29 | docs/REVIEW.md:210 | « Annuler » dans la notification n'arrête que son propre travail | gêne | autre | A/generate/ |
| REV-30 | docs/REVIEW.md:211 | L'aperçu d'un son généré prend le focus audio et ne crée qu'une étape d'annulation | gêne | autre | A/generate/ |
| LOT-AUDIT-0-1 | docs/lots/AUDIT-0.md:51 | Un écran « Licences » liste les briques open source et leurs licences | gêne | écrans | A/ (nouvel écran), THIRD_PARTY.md |

### L06 — TESTS-DIVERS (couverture qui manque) (ordre 31, 10 défauts)

- Fichiers : T/generate/, T/audio/, T/song/, nouvelles classes de test sous app/src/test/java/com/pocketstudio/app/
- Interdits : app/src/main (dont synth/PianoRoll.kt), fichiers de L01, L04, L05 ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| REV-256 | docs/REVIEW.md:1211 | Tour7TutoPanelFoldTest ne passe pas sans cas; étapes de volume vérifiées; recordTall/TutoHints | gêne | ci | app/src/test/, app/.../synth/PianoRoll.kt |
| REV-28 | docs/REVIEW.md:209 | Les tests des vrais modèles tournent aussi en CI | gêne | ci | app/src/test/.../generate/ |
| REV-31 | docs/REVIEW.md:212 | L'écran Générer a ses tests de ViewModel | gêne | ci | T/generate/ |
| REV-44 | docs/REVIEW.md:325 | « Jouer ce sample au clavier » a son test Kotlin | gêne | ci | app/src/test/ |
| REV-7 | docs/REVIEW.md:42 | La reconnexion audio et l'écran de latence ont leurs tests | gêne | ci | T/audio/ |
| REV-79 | docs/REVIEW.md:494 | HeldKeysTest teste le vrai code, pas une copie | gêne | ci | app/src/test/ |
| REV-80 | docs/REVIEW.md:507 | La logique du morceau a ses tests de ViewModel | gêne | ci | T/song/ |
| REV-87 | docs/REVIEW.md:514 | La fenêtre « Nommer la scène » a son test | gêne | ci | app/src/test/ |
| REV-90 | docs/REVIEW.md:529 | Le mode couché à deux colonnes a sa capture | gêne | ci | app/src/test/ (Roborazzi) |
| REV-269 | docs/REVIEW.md:1250 | Mineurs du banc 0.22.1-c (JourneyDriverTest, chooseStyle 8 s, crête NaN) | gêne | banc | app/src/test/ |

### L08 — BANC-SCRIPTS (outils de mesure) (ordre 32, 11 défauts)

- Fichiers : scripts/bench/ (sauf tuto-sweep.sh), scripts/live-bench.sh, scripts/bench/seat-metrics.py, scripts/bench/audit-emulator.sh, engine/host-tests/ps_live*
- Interdits : scripts/bench/tuto-sweep.sh (TUTO-A), engine/src, app/src/main ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : Banc : rouge avant, vert après ; selftest vert.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| EC-23 | docs/audits/ultra/EN-COURS.md:379 | Le juge des paquets compare au paquet d'avant (portail-paquets.tsv vide : comparaison sautée) | gêne | banc | scripts/bench/portail-paquets.tsv; scripts/bench/porte-paquet.sh |
| EC-38 | docs/audits/ultra/EN-COURS.md:91 | Le rejeu banc t9-d02 cases de grille est stable | gêne | banc | scripts/bench/ |
| EC-41 | docs/audits/ultra/EN-COURS.md:109 | L'outil d'écoute donne aussi le niveau de la mélodie seule (.pslive sans numéro de piste) | gêne | banc | scripts/live-bench.sh; scripts/bench/ |
| LOT-AUDIT-0-5 | docs/lots/AUDIT-0.md:55 | L'écoute en direct rejoue aussi les copies étirées | gêne | banc | scripts/live-bench.sh, engine/host-tests/ |
| LOT-AUDIT-1-6 | docs/lots/AUDIT-1.md | Mesures « direct = export » et saccades par écran refaites | gêne | banc | scripts/live-bench.sh |
| LOT-ULTRA-P0-A-2 | docs/lots/ULTRA-P0-A.md:58 | L'oracle « reprendre 3 jours après » existe (le banc avance l'horloge) | gêne | banc | scripts/bench/seat-metrics.py |
| LOT-ULTRA-P0-A-3 | docs/lots/ULTRA-P0-A.md:58 | Les exports d'un siège sont mesurés (ffprobe, cibles de niveau) | gêne | banc | scripts/bench/seat-metrics.py |
| LOT-ULTRA-P0-A-5 | docs/lots/ULTRA-P0-A.md:61 | Un tour où tous les sièges ont la même langue est refusé | gêne | banc | scripts/bench/ |
| REV-157 | docs/REVIEW.md:885 | valloc/pvalloc comptés par ps_live | gêne | banc | engine/host-tests/ (ps_live) |
| REV-235 | docs/REVIEW.md:1157 | 43 citations ambiguës de corrections.tsv; fabrique-sieges.py ne tronque pas | gêne | banc | scripts/bench/ |
| LOT-ULTRA-P0-B-4 | docs/lots/ULTRA-P0-B.md:33 | Premier lancement vérifié sur émulateur : notifications, économie de batterie, premier modèle, installation par-dessus, bmgr | gêne | ci | scripts/bench/audit-emulator.sh, FirstLaunchTest |

### L34 — MOTS (traductions, textes) (ordre 33, 13 défauts)

- Fichiers : app/src/main/res/values-*/strings.xml, app/src/main/assets/i18n/, app/src/main/assets/plurals.json, ui-components/…/Components.kt, A/ui/TopBar.kt, A/bugreport/BugReportSheet.kt, A/export/ExportOptions.kt, A/master/
- Interdits : textes dans AppRoot.kt et ProjectsViewModel.kt : seulement après la fermeture de L17 et L29 ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : Après L17, L29 et L32 (mêmes fichiers pour les textes).

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| LOT-AUDIT-5-3 | docs/lots/AUDIT-5.md | Les 14 langues relues par des locuteurs natifs | gêne | mots | app/src/main/res/values-*/strings.xml |
| LOT-C-2 | docs/lots/C.md | Pluriels polonais et arabe justes pour « bouts » | gêne | mots | app/src/main/res/values-pl/, values-ar/ |
| LOT-COMPO-MODELE-5 | docs/lots/COMPO-MODELE.md | Lecteur d'écran : « Replier » ou « Déplier », pas « Replier Déplié » | gêne | mots | ui-components/src/main/java/**/Components.kt |
| LOT-TUTO-ECRANS-2 | docs/lots/TUTO-ECRANS.md:18 | « Nom du morceau : » suit la ponctuation de chaque langue | gêne | mots | i18n (14 langues), nouvelle clé « %s » |
| REV-124 | docs/REVIEW.md:692 | « Genereren » / « Van het apparaat » pas coupés à 130 %; « Taper » pas seul sur sa ligne | gêne | mots | app/src/main/java/, i18n nl |
| REV-212 | docs/REVIEW.md:1124 | Pluriels polonais et arabes de « bouts » | gêne | mots | app/src/main/assets/plurals.json |
| REV-250 | docs/REVIEW.md:1193 | Glossaires relus par un natif; article arabe; frenchOf | gêne | mots | app/src/main/assets/i18n |
| REV-92 | docs/REVIEW.md:531 | Plus de mots anglais « track » / « Colour mix » | gêne | mots | app/src/main/res/, assets i18n |
| LOT-ECRANS-RESTES-1 | origin/eq/ecrans-restes:docs/lots/ECRANS-RESTES.md:17 | Plus aucun « projet » à l'écran : « Renommer le morceau » dans la barre du haut, etc. | gêne | mots | A/ui/TopBar.kt, AppRoot.kt, ProjectsViewModel.kt, BugReportSheet.kt, ExportOptions.kt, TutoPanel.kt, ProjectOpening.kt, GuideDialog.kt |
| REV-242 | docs/REVIEW.md:1180 | Mots simples : « Tout remettre à normal », « Voir le réglage », « exporte ton morceau »… | gêne | mots | A/mixer/, guide/, tutos |
| REV-231 | docs/REVIEW.md:1148 | « 0 mesures » au bon pluriel; fold garde voyelles hindi et dakuten | gêne | mots | app/src/main/java/ |
| REV-88 | docs/REVIEW.md:527 | La fenêtre de nom est préremplie dans la langue de l'appli | gêne | mots | A/ |
| REV-243 | docs/REVIEW.md:1184 | « Niveau : à la cible (Auto (style)) » sans parenthèses doublées | gêne | mots | A/master/ |

### L09 — DOCS (texte seul, pour le chef) (ordre 34, 10 défauts)

- Fichiers : docs/lots/, docs/audits/, docs/audits/CARTE-FONCTIONS.md, THIRD_PARTY.md, docs/REVIEW.md
- Interdits : tout le code ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : Texte seul : la CI du parent compte. Peut être fait par le chef ou une petite discussion.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| EC-47 | docs/audits/ultra/EN-COURS.md:118 | Les 9 remarques de relecture du tour 11 sont triées | gêne | autre | docs/lots/ |
| LOT-AUDIT-2-1 | docs/lots/AUDIT-2.md | Carte des fonctions : les 40 cases vides remplies | gêne | banc | docs/audits/ |
| LOT-AUDIT-4-2 | docs/lots/AUDIT-4.md | Chiffres de fin de lot complétés | gêne | banc | docs/lots/AUDIT-4.md |
| REV-220 | docs/REVIEW.md:1136 | 40 cases vides de la carte des fonctions; rotation pendant la découpe testée | gêne | ci | docs/audits/CARTE-FONCTIONS.md, app/src/test/ |
| EC-32 | docs/audits/ultra/EN-COURS.md:47 | C10 (sortie de compo) reproduit ou classé sans objet | gêne | écrans | docs/lots/TRI-COMPO.md |
| EC-33 | docs/audits/ultra/EN-COURS.md:47 | C13 (sortie de compo) reproduit ou classé sans objet | gêne | écrans | docs/lots/TRI-COMPO.md |
| EC-49 | docs/audits/ultra/EN-COURS.md:147 | Défauts hors plan du tri 10 (F035, F038, F041, R30, R42, R43, R207 à R231) traités ou fermés | gêne | écrans | docs/audits/ultra/TRI-RESTES-10.md |
| PRO-10 | docs/PROMESSES.md:10 | Ad-libs hip-hop dans THIRD_PARTY | gêne | autre | THIRD_PARTY.md |
| REV-135 | docs/REVIEW.md:748 | Mineurs de la phase 31 | gêne | autre | voir REVIEW.md:748 |
| REV-136 | docs/REVIEW.md:753 | Mineurs de la phase 32 | gêne | autre | voir REVIEW.md:753 |

### L35 — DIVERS (à localiser d'abord) (ordre 35, 11 défauts)

- Fichiers : à trouver par grep, défaut par défaut ; seulement des fichiers qu'aucun lot ouvert ne tient
- Interdits : tout fichier d'un lot ouvert : « bloqué » ; et toujours app/screenshots/ à la main, AppRoot.kt hors L17, les fichiers des lots en cours.
- Note : En dernier. Rejeu d'abord : plusieurs sont peut-être déjà réglés.

| id | source | phrase d'acceptation | sév. | zone | fichiers probables |
|---|---|---|---|---|---|
| LOT-AUDIT-0-3 | docs/lots/AUDIT-0.md:53 | Lint propre : plus de ressources inutilisées ni de 25 lectures StateFlow.value en composition | gêne | autre | A/**, app/src/main/res/ |
| LOT-AUDIT-0-6 | docs/lots/AUDIT-0.md:24 | Plus d'avertissements Kotlin à la compilation (53) | gêne | autre | app/src/main/java/** |
| REV-39 | docs/REVIEW.md:295 | Les étiquettes de test ne sont pas en double | gêne | ci | app/src/main/java/ |
| REV-94 | docs/REVIEW.md:551 | Pas d'attente de 3 s au chargement | gêne | projets | A/ |
| REV-107 | docs/REVIEW.md:600 | L'aperçu « Avec le rythme » rend les effets des pads | gêne | son | A/ |
| LOT-D-5 | docs/lots/D.md | APK 228 : cymbale « une seule fois », outils du piano roll sous « Partie : A », « → Pad » vers le bon pad, rangée Sons défile vers la piste ouverte, « −100 dB » | gêne | écrans | A/ |
| REV-104 | docs/REVIEW.md:592 | L'alerte de charge s'éteint quand la charge baisse | gêne | écrans | A/ |
| REV-106 | docs/REVIEW.md:599 | Les potards de l'assistant laissent la main au doigt | gêne | écrans | A/ |
| REV-248 | docs/REVIEW.md:1191 | Coupures à 200 % : compteur mesure, Octave, PAS, Händeklatschen, Simple, Boucler, en-têtes Structure, Effets de Sons, grille du Live | gêne | écrans | app/src/main/java/ (voir LanguagesScanTest.OPEN) |
| REV-68 | docs/REVIEW.md:450 | Replier une carte de ligne ne cache pas « Utiliser cette ligne » | gêne | écrans | A/ |
| REV-69 | docs/REVIEW.md:451 | Un groupe replié se rouvre quand il le faut | gêne | écrans | A/ |

### Hors lot

| id | source | phrase d'acceptation | sév. | zone | action |
|---|---|---|---|---|---|
| GH-60 | GitHub PR #60 | La PR de test « [TEST - ne pas fusionner] Aperçu APK du tour 9 » (ouverte le 2026-11-21) est fermée sans fusion | gêne | ci | le chef ferme la PR de test #60 (aucun code) |

## Déjà dans un lot en cours (63)

| id | source | phrase d'acceptation | sév. | zone | état | preuve |
|---|---|---|---|---|---|---|
| RET-206 | docs/RETOURS.md:206 | La lecture des styles ne dépasse plus 100 % de charge ni ne décroche | grave | moteur | EN-LOT:CHARGE-MOTEUR | rouges de charge v18 confiés à CHARGE-MOTEUR (EN-COURS 15 h 2x) |
| RET-216 | docs/RETOURS.md:216 | La DnB sonne DnB (kick, basse, rythmique) | grave | son | EN-LOT:SON-DNB | eq/son-dnb ec2b682f « dnb kick clarity » |
| RET-217 | docs/RETOURS.md:217 | La dubstep a un kick plein et un wobble | grave | son | EN-LOT:SON-DNB | eq/son-dnb ec2b682f |
| RET-226 | docs/RETOURS.md:226 | Un kick dur et pur pour deep house et techno | grave | son | EN-LOT:SON-DNB | techno dans SON-DNB ; deep house à part |
| RET-272 | docs/RETOURS.md:272 | L'appli ne craque plus en jouant | bloquant | moteur | EN-LOT:CHARGE-MOTEUR | tentés 0d838c69c (fondu), ce88df050 (tampon) ; craquements par style dans CHARGE-MOTEUR |
| RET-282 | docs/RETOURS.md:282 | Retro techno : le kick tape | grave | son | EN-LOT:SON-DNB | ec2b682f « retro techno kick layer » sur eq/son-dnb |
| RET-284 | docs/RETOURS.md:284 | Retro techno avec kick, dubstep avec une nappe au début | grave | son | EN-LOT:SON-DNB | ec2b682f « dubstep intro pad, retro techno kick layer » |
| RET-291b | docs/RETOURS.md:291 | Deep house ne décroche plus ; pas de plantage fuite_memoire/images_temoin | grave | moteur | EN-LOT:CHARGE-MOTEUR | deep house 168 % (rapport v18) |
| RET-292 | docs/RETOURS.md:292 | Jump up, Liquid et Neurofunk ne sont plus une bouillie de kicks et de sons | grave | son | EN-LOT:SON-DNB | eq/son-dnb |
| PRO-59 | docs/PROMESSES.md:59 | Kicks libres par style avec avant-après | grave | son | EN-LOT:SON-DNB | paquet-kicks-libres ebaaa6291 ; kicks dans SON-DNB |
| REV-143 | docs/REVIEW.md:783 | Effets de saturation moins coûteux; pas de continu sur la basse synthé; 8 styles à la bonne sonie | gêne | son | EN-LOT:CHARGE-MOTEUR | CPU des effets de drive |
| REV-148 | docs/REVIEW.md:807 | Budgets CPU sur l'hôte tenus (m15) | grave | moteur | EN-LOT:CHARGE-MOTEUR | test de budget moteur |
| REV-189 | docs/REVIEW.md:1041 | CPU du chemin renderLeads mesuré sur le téléphone | gêne | moteur | EN-LOT:CHARGE-MOTEUR | redit L1046 |
| REV-197 | docs/REVIEW.md:1075 | Jungle : médiums du cours proches de l'assistant | gêne | tuto | EN-LOT:SON-DNB | redit L1143 D-1-16 |
| REV-208 | docs/REVIEW.md:1104 | Pire cas du Live tenu sur le téléphone | grave | moteur | EN-LOT:CHARGE-MOTEUR | mesure téléphone |
| REV-247 | docs/REVIEW.md:1191 | Barre du Guide d'une ligne à 200 % sur petit téléphone | gêne | écrans | EN-LOT:ECRANS-RESTES | E1 barre compacte à 200 % |
| REV-271 | docs/REVIEW.md:1259 | Le potard Sub du kick agit comme un oscillateur grave séparé | gêne | son | EN-LOT:SON-DNB | kicks |
| REV-272 | docs/REVIEW.md:1260 | Test de queue du kick non circulaire | gêne | ci | EN-LOT:SON-DNB | kicks |
| REV-273 | docs/REVIEW.md:1261 | Le kick ne remonte pas (hard techno, jump up, drill) | gêne | son | EN-LOT:SON-DNB | kicks |
| LOT-AUDIT-1-7 | docs/lots/AUDIT-1.md | Sons manquants des fiches de style (break, log drum, orgue M1, stabs, rewind/scratch) | gêne | son | EN-LOT:SON-DNB | sons et recettes dnb dans le lot |
| LOT-AUDIT-4-1 | docs/lots/AUDIT-4.md | Moteur sous budget CPU (s4_no_alloc_and_cpu 14,4-19,2 % pour 15 %, master_cpu_budget bruité, coût du journal de saturation) | grave | moteur | EN-LOT:CHARGE-MOTEUR | test de budget moteur dans le lot |
| LOT-AUDIT-5-1 | docs/lots/AUDIT-5.md:22 | La barre du haut en Pro ne saute pas (Sons sur 2 lignes puis 1 à 411 dp) | gêne | écrans | EN-LOT:ECRANS-RESTES | E1 barre compacte |
| LOT-CAPTURES-1 | docs/lots/CAPTURES.md (S2) | Barre à 200 % pas étirée | gêne | écrans | EN-LOT:ECRANS-RESTES | E1 |
| LOT-CAPTURES-2 | docs/lots/CAPTURES.md (S3) | Le fondu ne passe pas sur « Boucle » dans la chronologie | gêne | écrans | EN-LOT:ECRANS-RESTES | E2 |
| LOT-E-1 | docs/lots/E.md | master_cpu_budget et drive_effects_cpu stables | gêne | moteur | EN-LOT:CHARGE-MOTEUR | test de budget moteur |
| LOT-FIX-3-2 | docs/lots/FIX-3.md | m17 p99 sous sa borne | gêne | moteur | EN-LOT:CHARGE-MOTEUR | budget moteur |
| LOT-CHARGE-MOTEUR-1 | origin/eq/charge-moteur:docs/lots/CHARGE-MOTEUR.md:35 | Pas de pic de charge dans les passages denses (jump up), ADAA de DriveShaper | grave | moteur | EN-LOT:CHARGE-MOTEUR | section « Ce qui reste » |
| LOT-CHARGE-MOTEUR-2 | origin/eq/charge-moteur:docs/lots/CHARGE-MOTEUR.md:38 | Le départ du transport ne fait pas le pire bloc en techno et deep house | grave | moteur | EN-LOT:CHARGE-MOTEUR | section « Ce qui reste » |
| EC-1 | docs/audits/ultra/EN-COURS.md:16 | Le bouton Retour ferme d'abord la feuille du tempo avant de quitter l'écran (F131) | gêne | écrans | EN-LOT:RETOUR-V18 | EN-COURS l.15 lot ouvert eq/retour-v18 |
| EC-2 | docs/audits/ultra/EN-COURS.md:16 | Les contrôles robot MISC-23 et mo5 donnent un verdict net (plus « non concluant ») | gêne | banc | EN-LOT:RETOUR-V18 | l.15 R1-R5 |
| EC-3 | docs/audits/ultra/EN-COURS.md:16 | Un contrôle « non concluant » n'est plus compté parmi les réussis du rapport | gêne | banc | EN-LOT:RETOUR-V18 | l.15 R1-R5 |
| EC-4 | docs/audits/ultra/EN-COURS.md:16 | SON-1 : le morceau joue sans trou ni craquement sur le téléphone de Benjamin | grave | moteur | EN-LOT:CHARGE-MOTEUR | l.16 rouges v18 → lot CHARGE-MOTEUR |
| EC-5 | docs/audits/ultra/EN-COURS.md:16 | SON-3 : le son tient sans trou en lecture chargée | grave | moteur | EN-LOT:CHARGE-MOTEUR | l.16 |
| EC-6 | docs/audits/ultra/EN-COURS.md:16 | Phonk : le CPU reste sous le budget (T10-CPU), sans craquement | grave | moteur | EN-LOT:CHARGE-MOTEUR | l.16 |
| EC-7 | docs/audits/ultra/EN-COURS.md:16 | Liquid dnb joue sans trou ni craquement sur téléphone | grave | moteur | EN-LOT:CHARGE-MOTEUR | l.16 |
| EC-8 | docs/audits/ultra/EN-COURS.md:16 | Reggaeton joue sans trou ni craquement sur téléphone | grave | moteur | EN-LOT:CHARGE-MOTEUR | l.16 |
| EC-9 | docs/audits/ultra/EN-COURS.md:16 | Industrial techno joue sans trou ni craquement sur téléphone | grave | moteur | EN-LOT:CHARGE-MOTEUR | l.16 |
| EC-10 | docs/audits/ultra/EN-COURS.md:16 | Drill joue sans trou ni craquement sur téléphone | grave | moteur | EN-LOT:CHARGE-MOTEUR | l.16 |
| EC-11 | docs/audits/ultra/EN-COURS.md:16 | Deep house ne décroche plus (CPU 168 % mesuré sur téléphone) | bloquant | moteur | EN-LOT:CHARGE-MOTEUR | l.16 |
| EC-12 | docs/audits/ultra/EN-COURS.md:16 | Jungle joue sans trou ni craquement sur téléphone | grave | moteur | EN-LOT:CHARGE-MOTEUR | l.16 |
| EC-13 | docs/audits/ultra/EN-COURS.md:16 | Grime joue sans trou ni craquement sur téléphone | grave | moteur | EN-LOT:CHARGE-MOTEUR | l.16 |
| EC-14 | docs/audits/ultra/EN-COURS.md:16 | Jump up joue sans trou ni craquement sur téléphone | grave | moteur | EN-LOT:CHARGE-MOTEUR | l.16 |
| EC-15 | docs/audits/ultra/EN-COURS.md:23 | À 200 % de taille de texte, la barre compacte des onglets ne s'étire plus (S2) | gêne | écrans | EN-LOT:ECRANS-RESTES | l.23 S2 bloqué hors fiche → E1 |
| EC-16 | docs/audits/ultra/EN-COURS.md:23 | Les outils de la chronologie ont un fondu au bord quand ils défilent (S3) | gêne | écrans | EN-LOT:ECRANS-RESTES | l.23 → E2 |
| EC-17 | docs/audits/ultra/EN-COURS.md:12 | L'appli dit « morceau » et plus « projet » partout (9 fichiers du rapport mots.md) | gêne | mots | EN-LOT:ECRANS-RESTES | l.12 → E3 |
| EC-18 | docs/audits/ultra/EN-COURS.md:12 | Les noms de pads des tutos ne s'affichent plus en hindi | gêne | mots | EN-LOT:ECRANS-RESTES | l.12 → E4 |
| EC-19 | docs/audits/ultra/EN-COURS.md:80 | La carte du pad phonk ne dit plus « sous la cloche » à tort | gêne | tuto | EN-LOT:ECRANS-RESTES | l.80 tenté ccd582c0 → E5 |
| EC-20 | docs/audits/ultra/EN-COURS.md:80 | La carte d'ambiance grime n'est plus le texte générique « Petite pièce » | gêne | tuto | EN-LOT:ECRANS-RESTES | l.80 → E6 |
| EC-21 | docs/audits/ultra/EN-COURS.md:80 | Les textes anglais ne disent plus « icy and square/tight » | gêne | mots | EN-LOT:ECRANS-RESTES | l.80 → E7 |
| EC-39 | docs/audits/ultra/EN-COURS.md:64 | Jungle : le kick s'entend au-dessus de la basse (punch 2,98) | grave | son | EN-LOT:SON-DNB | l.64 constat |
| V16-3 | docs/rapports/v16/rapport.md:30-41 | Les correctifs SON-v15 (jungle, afrobeats, phonk, liquid dnb, deep house, pop, gabber, trap, grime, reggaeton sans trou) et C1 (énergie 2 garde un son), C2 (ligne acid du rétro techno) sont constatés sur le téléphone | grave | son | EN-LOT:CHARGE-MOTEUR | « sans trou » = même défaut que T10-CPU (V18-3) ; C1/C2 jamais mesurés : constat par Benjamin |
| V16-4 | docs/rapports/v16/rapport.md:47-57,59-71,76-83 | Chaque style joue sans pire bloc au-dessus de 100 % ni écart plus long que le tampon (30 styles orange : pire bloc 77-148 %, écarts 2,9-5,6 blocs pour un tampon de 2 ; lo-fi 148 %, afrobeats 127 %, jump up et amapiano 122 %) | grave | moteur | EN-LOT:CHARGE-MOTEUR | eq/charge-moteur 77b8ef37 « silent strips and idle synths cost the engine its budget » (pas encore constaté) |
| V16-5 | docs/rapports/v16/rapport.md:58,301 | Deep house joue 43 s sans aucun décrochage | grave | moteur | EN-LOT:CHARGE-MOTEUR | EN-COURS.md:16 et brief (deep house décrochage) ; revu en v18 à 168 % (V18-4) |
| V16-9 | docs/rapports/v16/rapport.md:87 | Ouvrir et fermer le projet 20 fois ne plante pas (fuite mémoire) | bloquant | moteur | EN-LOT:CHARGE-MOTEUR | brief et EN-COURS.md:17 (plantages fuite_memoire/images_temoin au lot) ; raison du plantage non lue en v16 (W4 FAIT:6af6fcee la note désormais) |
| V16-10 | docs/rapports/v16/rapport.md:92 | Le test « images lentes par écran, avec un écran témoin » va au bout sans plantage | bloquant | écrans | EN-LOT:CHARGE-MOTEUR | brief (plantage images_temoin au lot) |
| V18-1 | docs/rapports/v18/rapport.md:18 | Jouer et arrêter dix fois ne fait aucun écart plus long que le tampon (SON-1 : écart 3,0 blocs pour 2) | grave | moteur | EN-LOT:CHARGE-MOTEUR | EN-COURS.md:15-16 ; constat final par Benjamin |
| V18-2 | docs/rapports/v18/rapport.md:19 | Après un style lourd (phonk), le tampon revient et aucun bloc ne dépasse 100 % (SON-3 : 118 %) | grave | moteur | EN-LOT:CHARGE-MOTEUR | EN-COURS.md:15-16 ; constat final par Benjamin |
| V18-3 | docs/rapports/v18/rapport.md:20-24,26-28 | Phonk, liquid dnb, reggaeton, industrial techno, drill, jungle, grime, jump up jouent sans trou (T10-CPU : pire bloc 81-109 %, écarts 2,6-3,4 blocs pour un tampon de 2) | grave | moteur | EN-LOT:CHARGE-MOTEUR | eq/charge-moteur 77b8ef37 ; EN-COURS.md:16 ; constat final par Benjamin |
| V18-4 | docs/rapports/v18/rapport.md:25,88 | Deep house joue sans bloc au-dessus du seuil (T10-CPU : pire bloc 168 % contre 150 % permis) | grave | moteur | EN-LOT:CHARGE-MOTEUR | EN-COURS.md:16 (deep house 168 %) ; suite de V16-5 |
| V18-5 | docs/rapports/v18/rapport.md:30 | Feuille du tempo ouverte, Retour la ferme d'abord sans quitter l'écran (F131) | grave | écrans | EN-LOT:RETOUR-V18 | EN-COURS.md:15 (R1-R5, eq/retour-v18) |
| V18-6 | docs/rapports/v18/rapport.md:31,122 | Le contrôle MISC-23 (pas de Recette en Simple) trouve le menu et mesure vraiment (non concluant : ni tab_Plus ni top_more) | gêne | banc | EN-LOT:RETOUR-V18 | EN-COURS.md:15 |
| V18-7 | docs/rapports/v18/rapport.md:35,140 | Le contrôle mo5 (partout « Partager ») trouve le bouton et mesure vraiment (non concluant : top_share introuvable) | gêne | banc | EN-LOT:RETOUR-V18 | EN-COURS.md:15 |
| V18-8 | docs/rapports/v18/rapport.md:11,13 | Une étape « non concluante » n'est plus comptée parmi les réussies (11 réussies dont 2 non concluantes) | gêne | banc | EN-LOT:RETOUR-V18 | EN-COURS.md:15 (« non concluant » hors des réussies) |

## Déjà fait (listés) (57)

| id | source | phrase d'acceptation | sév. | zone | état | preuve |
|---|---|---|---|---|---|---|
| RET-95 | docs/RETOURS.md:95 | Le kick du Guide s'écoute seul en boucle | gêne | écrans | FAIT:sans-sha | « ▶ Écouter seule » présent (AudioTracksScreen.kt:169), sha hors du clone peu profond |
| RET-97 | docs/RETOURS.md:97 | La fenêtre des étapes du Guide luit légèrement au rythme d'un cœur | gêne | écrans | FAIT:sans-sha | GuideGlow cité dans PROGRESS.md:63 |
| RET-112 | docs/RETOURS.md:112 | « Écouter l'exemple » du tuto joue vraiment un son, l'étape ne se coche pas sans | grave | tuto | FAIT:sans-sha | tuto réécrit depuis (audits testeurs humains RETOURS:139, tuto-sweep 0 bloqué EN-COURS) ; à revérifier par le robot |
| RET-113 | docs/RETOURS.md:113 | La vidéo du Mode retours a une piste son | gêne | autre | FAIT:sans-sha | REVIEW.md:1085 : réglage de l'enregistreur du téléphone, pas l'appli |
| RET-115 | docs/RETOURS.md:115 | Le texte Facile dit quelle tonalité et gamme choisir sans jargon | gêne | tuto | FAIT:sans-sha | tuto réécrit (lots tuto 1-5, SON-TUTO db2ff1e2) ; à revérifier |
| RET-116 | docs/RETOURS.md:116 | Le panneau du tuto se distingue des cartes et garde son état ouvert/replié | gêne | tuto | FAIT:sans-sha | lots tuto successifs ; à revérifier par tuto-sweep |
| RET-117 | docs/RETOURS.md:117 | Le tuto jump up a son kit de batterie jump up et le panneau reste ouvert quand il faut | gêne | tuto | FAIT:sans-sha | kits par style (RETOURS:137 décision) ; à revérifier |
| RET-118 | docs/RETOURS.md:118 | « Montre-moi » pour la basse montre vraiment où la basse s'écrit | grave | tuto | FAIT:sans-sha | REVIEW.md:1107 n°20 Montre-moi fait (fx-fin 2026-11-02/03) |
| RET-119 | docs/RETOURS.md:119 | La barre du bas du tuto a de vrais boutons libellés, le principal mis en avant | gêne | tuto | FAIT:sans-sha | lots tuto ; à revérifier |
| RET-121 | docs/RETOURS.md:121 | Le projet du tuto démarre vide (pas de piste Synthé déjà là) | gêne | tuto | FAIT:sans-sha | audits testeurs humains tours 2-3 (RETOURS:139) ; à revérifier |
| RET-122 | docs/RETOURS.md:122 | « Je le fais » ne parle plus de « Guide » et la bulle ne cache plus l'écran | gêne | mots | FAIT:sans-sha | lots tuto ; à revérifier |
| RET-123 | docs/RETOURS.md:123 | Une étape « 2 mesures » règle ou dit la longueur de la boucle | gêne | tuto | FAIT:sans-sha | lots tuto ; à revérifier |
| RET-124 | docs/RETOURS.md:124 | Les cases en pointillé du tuto restent visibles hors de l'éclairage | gêne | tuto | FAIT:sans-sha | lots tuto ; à revérifier |
| RET-125 | docs/RETOURS.md:125 | « Je le fais » de la basse ouvre ou crée une piste Basse | grave | tuto | FAIT:sans-sha | lots tuto ; à revérifier |
| RET-129 | docs/RETOURS.md:129 | Le tuto ne passe plus seul à l'étape suivante dès que les cases sont posées | grave | tuto | FAIT:sans-sha | RETOURS:139 « plus de cible cachée ni d'avance automatique » |
| RET-160 | docs/RETOURS.md:160 | Un projet vide rouvert montre les pads dans Rythme | grave | écrans | FAIT:sans-sha | REVIEW.md:1091 n°5 ✅ « Fait (fx-l1, 2026-10-30) » |
| RET-168 | docs/RETOURS.md:168 | Les boutons du bas du Live ne sont plus « en tas » | gêne | live | FAIT:sans-sha | Live refait style B (DECISIONS.md:953, étape 4c) ; REVIEW n°8 sans coche |
| RET-175 | docs/RETOURS.md:175 | Une partie de Remix importée est trouvable et utilisable dans le projet | grave | écrans | FAIT:sans-sha | REVIEW n°15 sans coche ; Remix refait (RemixSongEverywhereTest, RemixBornTracksTest) ; à revérifier |
| RET-199 | docs/RETOURS.md:199 | Le choix de forme d'onde montre le dessin de l'onde et un mot (Brillant/Doux/Creux) | gêne | écrans | FAIT:sans-sha | « Brillant » présent dans SoundLooks.kt ; à revérifier |
| RET-204 | docs/RETOURS.md:204 | « Simple ou Pro ? » après « J'apprends » sans grand vide sombre | gêne | écrans | FAIT:44a51a0a | rouge 82b1c908, vert 44a51a0a (TUTO-ECRANS, entré) |
| RET-205 | docs/RETOURS.md:205 | Après le logo, le studio n'apparaît pas une demi-seconde avant l'accueil | grave | écrans | FAIT:sans-sha | lot « flash » tour 9 entré 2026-11-22 (PROGRESS.md:113, docs/decisions/tour-9-flash.md) ; sha hors du clone |
| RET-213 | docs/RETOURS.md:213 | boom_bap : ne sonne plus comme une vieille polyphonie | gêne | son | FAIT:598c4d9b | mélodies boom_bap/drill/lofi hors du piano (SON-STYLES-3 entré 5436d68e) ; à confirmer par Benjamin |
| RET-221 | docs/RETOURS.md:221 | Les kicks d'essai n'ont plus le son ondulant (sub qui bat contre le corps) | grave | son | FAIT:d4ea555c0 | DECISIONS.md:1657,1666 (sub sur sa propre phase, paquet-kick CI 656) |
| RET-270 | docs/RETOURS.md:270 | Après être sorti et revenu dans l'appli, le test reprend où il en était | gêne | banc | FAIT:22b08aacb | lot R910 (PROGRESS.md:69 : étape interrompue rejouée une fois) |
| RET-271 | docs/RETOURS.md:271 | Le kick ne sonne plus creux comme une planche qui rebondit | grave | son | FAIT:d4ea555c0 | DECISIONS.md:1657, entré en paquet-kick CI 656 ; à confirmer par Benjamin |
| RET-275 | docs/RETOURS.md:275 | Rapport 0.22.1-10 analysé | gêne | banc | FAIT:22b08aacb | analysé avec 0.22.1-9 par R910 |
| RET-277 | docs/RETOURS.md:277 | Pas de « baf » ni craquement quand le moteur démarre ou qu'on choisit un son | grave | moteur | FAIT:0d838c69c | OutputFade 10 ms (PROGRESS.md:67) ; tenté, à constater par Benjamin |
| RET-280 | docs/RETOURS.md:280 | Lo-fi hip hop 2 ne craque plus à fond | grave | son | FAIT:2b82f77e | lot CRAQ (rouge 9032e3d6), EN-COURS:126 |
| RET-283 | docs/RETOURS.md:283 | Les pages d'écoute ont une case garder/bof/non et une note | gêne | banc | FAIT:sans-sha | page M2 remplie avec notes (RETOURS:286) |
| RET-286 | docs/RETOURS.md:286 | boom_bap/drill/lofi changent de synthé ; kick afrobeats qui tape | grave | son | FAIT:598c4d9b | 598c4d9b (mélodies) et 9f185d39 (kick afrobeats), SON-STYLES-3 entré |
| RET-287 | docs/RETOURS.md:287 | La jungle n'a plus trop d'instruments | grave | son | FAIT:65164158 | 65164158 (drop allégé), 173e3a60 (kick dégagé), entré 5436d68e ; à confirmer par Benjamin |
| RET-290 | docs/RETOURS.md:290 | L'étape affichée du robot avance avec le compteur, envoi du rapport et confirmation de « Tout recommencer » | grave | banc | FAIT:4b3241bbf | BENTEST-V17 V1-V7 (EN-COURS 12 h 3x), entré c0dbabda |
| RET-291 | docs/RETOURS.md:291 | Le robot ne joue plus de contrôles hors liste, bulle hors du doigt, pas de cascade tab_Structure | grave | banc | FAIT:6db7d6a02 | BENTEST-V18 W1-W6 (6af6fcee), entré b4f570e6f |
| PRO-2 | docs/PROMESSES.md:2 | Le robot A2 (coupure, son pris par une autre appli) est dans la version test | gêne | banc | FAIT:sans-sha | robot-a2 entré, BenStudio Test v15-v18 livrées (EN-COURS) |
| PRO-4 | docs/PROMESSES.md:4 | Rappel 20 h : version test à jour | gêne | autre | FAIT:sans-sha | v18 livrée 2026-12-04 |
| PRO-6 | docs/PROMESSES.md:6 | gr-banc fusionné | gêne | banc | FAIT:sans-sha | dépassé : paquets entrés depuis (EN-COURS) |
| PRO-7 | docs/PROMESSES.md:7 | Compteur « Test N sur M » dans BenStudio Test | gêne | banc | FAIT:sans-sha | BenTestActivity.kt:186 « Test ${etat.numero} sur ${etat.total} » |
| PRO-8 | docs/PROMESSES.md:8 | Retester : cases cochées seules, Lancer en haut, Tout cocher | gêne | banc | FAIT:sans-sha | BenTestActivity.kt:242 « Tout cocher » |
| PRO-9 | docs/PROMESSES.md:9 | Retester propose les tests charge/parties/effets groupés par titres | gêne | banc | FAIT:sans-sha | BenTestActivity.kt:248-250 groupes et titres |
| PRO-13 | docs/PROMESSES.md:13 | Catalogue de ~400 scénarios BenStudio Test | gêne | banc | FAIT:sans-sha | v16 : « Test 83 sur 240 » + scénarios neufs v15-v18 ; à confirmer |
| PRO-15 | docs/PROMESSES.md:15 | CI des lots avec l'intégration | gêne | ci | FAIT:sans-sha | dépassé : une CI par paquet (CLAUDE.md) |
| PRO-16 | docs/PROMESSES.md:16 | Kick trap sans claquement ; captures « Tous les pads » | gêne | son | FAIT:85e8f5db | captures « Tous les pads » 85e8f5db ; claquement trap à réécouter |
| PRO-18 | docs/PROMESSES.md:18 | Audit V2 gr-banc/gr-l1 entré | gêne | banc | FAIT:sans-sha | dépassé |
| PRO-19 | docs/PROMESSES.md:19 | Une CI par paquet | gêne | ci | FAIT:sans-sha | règle dans CLAUDE.md |
| PRO-20 | docs/PROMESSES.md:20 | porte-paquet utilisé | gêne | ci | FAIT:sans-sha | scripts/bench/porte-paquet.sh existe |
| PRO-22 | docs/PROMESSES.md:22 | gr-styles fusionné, StyleRecipes régénéré | gêne | son | FAIT:sans-sha | dépassé par sons-packs-9 (b2d8c06a) |
| PRO-64 | docs/PROMESSES.md:64 | 100 % des défauts en cours finis avant BenStudio Test | gêne | autre | FAIT:sans-sha | dépassé par v17/v18 |
| PRO-69 | docs/PROMESSES.md:69 | Sons d'office, kick 3b, banc d'écoute piste 2, mélodies refusées | grave | son | FAIT:598c4d9b | mélodies 598c4d9b, kick afrobeats 9f185d39 ; banc d'écoute piste 2 à vérifier |
| LOT-COMPO-SORTIE-1 | docs/lots/COMPO-SORTIE.md (C9) | La notification d'export dit le dossier | gêne | export | FAIT:coché | texte « Sauvegardé dans Musique › BenStudio : %s » |
| EC-30 | docs/audits/ultra/EN-COURS.md:57 | shards.py ne dit plus « 0 rouge(s) » quand :project-model:test est rouge | gêne | ci | FAIT:dc50b4c6 | l.44 STABLE-2 D2-D5 corrigés (à confirmer : D2-D5 couvrent shards/nightly) |
| EC-35 | docs/audits/ultra/EN-COURS.md:63 | Tuto en arabe : la bulle et la tête du rythme s'affichent bien (ar bloqué) | gêne | tuto | FAIT:aa3e7517 | l.41 FIX-TE (LanguagesScanTest *_ar_2.0) |
| EC-43 | docs/audits/ultra/EN-COURS.md:111 | La carte de l'assistant montre l'instrument du style (lofi, pop, amapiano, liquid dnb, boom bap) | gêne | écrans | FAIT:2488015d9 | l.103 SONS-D'OFFICE (fichiers WizardScreen/StarterWizard) ; à constater |
| EC-44 | docs/audits/ultra/EN-COURS.md:111 | Les 3 packs des recettes manquant au catalogue (acidcore, jump up, voix) sont présents | gêne | son | FAIT:9df6e18a | l.110 sons-packs-9 (84 packs) ; à confirmer |
| EC-48 | docs/audits/ultra/EN-COURS.md:10 | plan-couvre : les 28 retours ouverts sont nommés au plan | gêne | banc | FAIT:coché | l.147 « G13 fait : plan-couvre vert sur TRI-RESTES-10 » |
| V16-1 | docs/rapports/v16/rapport.md:19-46 | Chaque contrôle de correctif (v15_fix_, v16_fix_) joue son vrai scénario au lieu de « contrôle joué hors de sa liste » | bloquant | banc | FAIT:6af6fcee | BENTEST-V18 W1 (docs/lots/BENTEST-V18.md, V18BenTestTest.aFixControlAlwaysPlaysItsRealScenario) ; non rejoué depuis |
| V16-6 | docs/rapports/v16/rapport.md:72-75,316-324 | Les styles Riddim, Trap, Drill, Phonk se lancent : le robot ne touche plus sous la pastille de retours (« touché sous une autre fenêtre ») | grave | banc | FAIT:6af6fcee | BENTEST-V18 W2 ; drill et phonk remesurés en v18 (rouges de charge, V18-3), riddim et trap pas encore mesurés |
| V16-7 | docs/rapports/v16/rapport.md:86,88-91,93-99,337-360 | Après une marque manquante, le robot revient à un écran connu : plus de cascade « nothing tagged tab_Structure / space_bar » sur endurance, démarrage à froid, arrêt brutal, export vidéo son, tampon large, dnb et jump up chauds, exports M4A/WAV/FLAC/vidéo 9:16, latence | bloquant | banc | FAIT:6af6fcee | BENTEST-V18 W3/W5 (eachTestIsPrecededByTheRobotsCleanUpAfterAFailure) |

## Doublons (26)

| id | source | phrase d'acceptation | sév. | zone | état | preuve |
|---|---|---|---|---|---|---|
| RET-130 | docs/RETOURS.md:130 | Idem pour les deux étapes suivantes | grave | tuto | DOUBLON:RET-129 | même défaut |
| RET-164 | docs/RETOURS.md:164 | Le projet vide s'ouvre directement sur les pads | gêne | écrans | DOUBLON:RET-160 | REVIEW n°5 |
| RET-161 | docs/RETOURS.md:161 | Après le logo, pas de page d'avant ni de clignotement avant l'accueil | grave | écrans | DOUBLON:RET-205 | même défaut revu le 2026-11-21 |
| RET-222 | docs/RETOURS.md:222 | Pas de petit son parasite dans les kicks | gêne | son | DOUBLON:RET-221 | même analyse (RETOURS:224) |
| RET-223 | docs/RETOURS.md:223 | Aucun des 20 kicks ne tape bien | grave | son | DOUBLON:RET-221 | même série |
| RET-234 | docs/RETOURS.md:234 | Les kicks house et tech house ne sonnent plus creux, comme un tambour | grave | son | DOUBLON:RET-271 | même kick creux |
| RET-241 | docs/RETOURS.md:241 | Le son d'origine à côté du son refait sur la page d'écoute | gêne | banc | DOUBLON:PRO-41 | « en cours » dans la source |
| RET-260 | docs/RETOURS.md:260 | L'acidcore reçoit un nouveau son mélodique | gêne | son | DOUBLON:PRO-49 | même demande |
| RET-262 | docs/RETOURS.md:262 | Les rendus ne sont plus parasités | grave | son | DOUBLON:RET-272 | craquements |
| RET-269 | docs/RETOURS.md:269 | Plus de parasites « radio d'à côté » par moments | grave | moteur | DOUBLON:RET-272 | craquements |
| RET-273 | docs/RETOURS.md:273 | Craquements même priorité que le kick | grave | moteur | DOUBLON:RET-272 | priorité |
| RET-274 | docs/RETOURS.md:274 | Craquements priorité n°1 | grave | moteur | DOUBLON:RET-272 | priorité |
| RET-281 | docs/RETOURS.md:281 | Boom bap 2 ne craque plus | grave | son | DOUBLON:RET-280 | même lot |
| RET-288 | docs/RETOURS.md:288 | Rappel jungle | gêne | son | DOUBLON:RET-287 | rappel |
| PRO-17 | docs/PROMESSES.md:17 | robot-a2 fusionné, v9 locale | gêne | banc | DOUBLON:PRO-2 | même |
| PRO-35 | docs/PROMESSES.md:35 | Audit Fable avant chaque usage sur les sons | gêne | banc | DOUBLON:PRO-34 | même |
| PRO-36 | docs/PROMESSES.md:36 | Audit Fable 5.2 de l'outil des sons | gêne | banc | DOUBLON:PRO-34 | même |
| PRO-39 | docs/PROMESSES.md:39 | Analyse des sons définitive | gêne | son | DOUBLON:PRO-38 | même |
| PRO-42 | docs/PROMESSES.md:42 | Page d'écoute où Benjamin coche les sons | gêne | banc | DOUBLON:PRO-41 | même |
| PRO-68 | docs/PROMESSES.md:68 | Sons 80 remplacés, kick qui tape style par style, avant-après | grave | son | DOUBLON:RET-282b | mélodies + kick |
| REV-49 | docs/REVIEW.md:384 | Piste muette éditée pendant la lecture | grave | moteur | DOUBLON:REV-23 | même défaut que L177 |
| REV-153 | docs/REVIEW.md:850 | Les longueurs de boucle ne sont pas forcées à 16 | gêne | projets | DOUBLON:REV-50 | même point |
| LOT-D-1 | docs/lots/D.md | Médiums jungle (7 dB) | gêne | tuto | DOUBLON:LOT-AUDIT-1-3 | même défaut |
| LOT-TUTO-ECRANS-6 | docs/lots/TUTO-ECRANS.md:24 | (9 amenées ratées du banc) | gêne | banc | DOUBLON:LOT-RHYTHM-TETE-1 | même constat |
| LOT-UI-RESTES-3 | docs/lots/UI-RESTES.md:20 | (test tablette instable) | grave | ci | DOUBLON:LOT-STABLE-2-1 | même test |
| EC-61 | docs/audits/ultra/EN-COURS.md:3 | Rendus sans kick absent ni parasite (pause du 28/11) | grave | son | DOUBLON:EC-39 | l.3 repris par KICK-PUNCH/KICK-CORRIGE ; reste jungle |

## Idées (pas des défauts) (42)

| id | source | phrase d'acceptation | sév. | zone | état | preuve |
|---|---|---|---|---|---|---|
| RET-30 | docs/RETOURS.md:30 | Les potards du clavier MIDI s'assignent seuls selon l'écran affiché | gêne | autre | IDÉE | « idée gardée de côté » (MIDI) ; AutoKnobsVm.kt existe déjà, peut-être fait |
| RET-42 | docs/RETOURS.md:42 | Relancer le même audit amateurs/pros et un plan pour des sons pros | gêne | autre | IDÉE | demande de méthode du 2026-10-23, dépassée par les tours 9 à 14 |
| RET-210 | docs/RETOURS.md:210 | deep_house : garder tel quel | gêne | son | IDÉE | consigne « garder », pas un défaut |
| RET-214 | docs/RETOURS.md:214 | trap avec carillon : garder | gêne | son | IDÉE | consigne « garder » |
| RET-215 | docs/RETOURS.md:215 | lofi : sans avis | gêne | son | IDÉE | pas d'avis, rien à faire |
| RET-225 | docs/RETOURS.md:225 | Étudier de vraies références avant de retoucher les sons | gêne | son | IDÉE | méthode |
| RET-227 | docs/RETOURS.md:227 | Playlist de référence pour le corps | gêne | son | IDÉE | référence d'écoute |
| RET-228 | docs/RETOURS.md:228 | Analyser les playlists techno | gêne | son | IDÉE | référence d'écoute |
| RET-231 | docs/RETOURS.md:231 | Analyser la vidéo « 120 sous-genres » | gêne | son | IDÉE | référence ; reçue en partie |
| PRO-31 | docs/PROMESSES.md:31 | Bibliothèque de sons de batterie par famille, avant-après | gêne | son | IDÉE | Benjamin : les kicks on abandonne (RETOURS:250) |
| PRO-33 | docs/PROMESSES.md:33 | Inventaire des 11 archives reçues | gêne | son | IDÉE | travail de sons, hors appli |
| PRO-34 | docs/PROMESSES.md:34 | Audit Fable de l'outil de mesure des sons | gêne | banc | IDÉE | outil absent du dépôt (scripts/sons/tout.py introuvable) |
| PRO-41 | docs/PROMESSES.md:41 | Page d'écoute de tous les types de sons, original à côté | gêne | banc | IDÉE | page privée hors appli |
| PRO-43 | docs/PROMESSES.md:43 | Refaire la batterie après l'étude brillance | gêne | son | IDÉE | dépassé par les kicks libres |
| PRO-44 | docs/PROMESSES.md:44 | Garder tous les sons reçus | gêne | autre | IDÉE | consigne de stock |
| PRO-47 | docs/PROMESSES.md:47 | Mesures et page de variantes par style | gêne | son | IDÉE | travail de sons |
| REV-93 | docs/REVIEW.md:545 | Instruments stéréo, automation d'instruments, clips libres, pistes par pad… | gêne | autre | IDÉE | « gardé pour plus tard » |
| REV-188 | docs/REVIEW.md:1035 | Couche médium sous reese/wobble; paire FM dans une recette; piano VCSL | gêne | son | IDÉE | pas fait du lot D |
| REV-191 | docs/REVIEW.md:1050 | Option « 1re fois seulement » sur un coup (cymbale d'entrée du Drop) | gêne | tuto | IDÉE | nouvelle fonction (redit L1059) |
| REV-192 | docs/REVIEW.md:1053 | Idées de Théo (temps d'écho visible, glissé en ms, legato) | gêne | tuto | IDÉE | idées |
| REV-203 | docs/REVIEW.md:1096 | Le Remix peut être enregistré dans une case du Live | gêne | live | IDÉE | reste grisé, fonction nouvelle |
| REV-205 | docs/REVIEW.md:1101 | Navigateur unique pour les sons de synthé | gêne | écrans | IDÉE | gros chantier laissé |
| REV-210 | docs/REVIEW.md:1120 | Dupliquer/inverser/transposer/étirer une piste de la chanson | gêne | projets | IDÉE | idée |
| REV-211 | docs/REVIEW.md:1121 | Séparation reprise à mi-chemin | gêne | projets | IDÉE | idée |
| REV-214 | docs/REVIEW.md:1126 | Vidéo de l'écran, Ableton Link | gêne | live | IDÉE | idée |
| REV-218 | docs/REVIEW.md:1130 | Spectre de la référence; dither mis en forme 96 kHz | gêne | export | IDÉE | idées |
| REV-244 | docs/REVIEW.md:1185 | Prévenir quand une prise allonge le morceau | gêne | live | IDÉE | idée |
| LOT-AIDE-3 | docs/lots/AIDE.md:49-65 | Bouton « Couper les infra-basses » et choix pour aller plus fort en Club | gêne | export | IDÉE | décision 1A prise, envie d'avenir |
| LOT-AUDIT-0-4 | docs/lots/AUDIT-0.md:54 | Outils LeakCanary, StrictMode, Jacoco, PIT branchés | gêne | ci | IDÉE | rien dans les .kts |
| LOT-AUDIT-4-3 | docs/lots/AUDIT-4.md | Réglage « énorme » sans 12 dB d'infra-basses | gêne | son | IDÉE | décision 1A, à reprendre en option |
| LOT-B-1 | docs/lots/B.md | MiniLab : lancer une rangée et « Enregistrer » depuis le clavier | gêne | live | IDÉE | MIDI |
| LOT-B-5 | docs/lots/B.md | Vidéo d'écran et Ableton Link | gêne | live | IDÉE | nouvelle fonction |
| LOT-C-3 | docs/lots/C.md | Voix en notes pour la basse ; dupliquer/étirer une piste ; reprise de séparation ; côte à côte | gêne | autre | IDÉE | envies |
| LOT-D-8 | docs/lots/D.md | Lumières des pads MiniLab | gêne | live | IDÉE | MIDI |
| LOT-D2-1 | docs/lots/D2.md | « Écouter » dans le menu d'une case du Remix | gêne | écrans | IDÉE | nouvelle fonction |
| LOT-D2-3 | docs/lots/D2.md | Départ ailleurs qu'à la mesure | gêne | live | IDÉE | envie |
| LOT-E-4 | docs/lots/E.md | Vidéo d'écran, spectre de référence en direct, dither à 96 kHz | gêne | export | IDÉE | envies |
| LOT-INTRO-2-2 | docs/lots/INTRO-2.md:50 | La lumière qui passe sur le nom se voit aussi sur « Studio » | gêne | écrans | IDÉE | choix de la spec, laissé tel quel |
| LOT-ULTRA-P0-A-6 | docs/lots/ULTRA-P0-A.md:25 | Un siège qui joue avec TalkBack | gêne | banc | IDÉE | envie d'avenir |
| LOT-ULTRA-P0-B-5 | docs/lots/ULTRA-P0-B.md:35 | Une « Santé du son » (décrochages, chaleur) à l'écran | gêne | écrans | IDÉE | Recette montre déjà « Décrochages audio » |
| EC-57 | docs/audits/ultra/EN-COURS.md:58 | Kick rétro-techno et nappe dubstep pour les compositeurs | gêne | son | IDÉE | l.58 en file |
| EC-58 | docs/audits/ultra/EN-COURS.md:340 | Shaker, cowbell, conga, 808 par style, Snare2 des packs dans l'appli | gêne | son | IDÉE | l.340 attend le go de Benjamin |

## Besoin de Benjamin (écoute, test sur téléphone) (49)

| id | source | phrase d'acceptation | sév. | zone | état | preuve |
|---|---|---|---|---|---|---|
| RET-43 | docs/RETOURS.md:43 | Les mélodies synthé ne sonnent plus amateur à l'écoute | grave | son | BENJAMIN | écoute subjective ; mélodies M2 refaites (598c4d9b) et validées en partie (RETOURS:289) |
| RET-207 | docs/RETOURS.md:207 | Les claps et autres sons ont du corps | gêne | son | BENJAMIN | écoute ; sons remplacés depuis (sons-packs-9, b2d8c06a) |
| RET-209 | docs/RETOURS.md:209 | house : plus de petit son rétro ringard toutes les dix secondes | gêne | son | BENJAMIN | écoute ; sons refaits depuis, à réécouter |
| RET-211 | docs/RETOURS.md:211 | tech_house : claps et intro moins ringards | gêne | son | BENJAMIN | écoute ; sons refaits depuis |
| RET-212 | docs/RETOURS.md:212 | afro_house : début et petit son moins ringards | gêne | son | BENJAMIN | écoute ; sons refaits depuis |
| RET-220 | docs/RETOURS.md:220 | Le kick tape sur tous les styles | grave | son | BENJAMIN | kick creux d4ea555c0, kicks libres, punch par style (SON-STYLES-3) ; seule l'écoute tranche |
| RET-230 | docs/RETOURS.md:230 | StudioKick suit la recette B (kick sombre 49 Hz) | gêne | son | BENJAMIN | kicks fabriqués abandonnés pour des kicks libres (RETOURS:250, paquet-kicks-libres ebaaa6291) |
| RET-261 | docs/RETOURS.md:261 | On entend le kick dans les musiques recréées | grave | son | BENJAMIN | punch du kick mesuré par style depuis (SON-STYLES-3, SON-NIVEAUX) ; à réécouter |
| PRO-5 | docs/PROMESSES.md:5 | Écoute groupée des nouveaux sons | gêne | son | BENJAMIN | écoute |
| PRO-11 | docs/PROMESSES.md:11 | Kick devant, corps et attaque du moteur (L12) écoutés | gêne | son | BENJAMIN | écoute A/B |
| PRO-21 | docs/PROMESSES.md:21 | gr-bass2 : grave, kick et largeur réussis | gêne | son | BENJAMIN | écoute |
| PRO-38 | docs/PROMESSES.md:38 | Finir l'analyse des sons | gêne | son | BENJAMIN | batterie attend Benjamin |
| PRO-70 | docs/PROMESSES.md:70 | Deuxième dépôt privé pour les sons | gêne | autre | BENJAMIN | Benjamin doit créer le dépôt |
| REV-67 | docs/REVIEW.md:436 | La notification marche sur MagicOS | gêne | autre | BENJAMIN | seul son téléphone Honor le montre |
| REV-96 | docs/REVIEW.md:561 | Sons à écouter sur le téléphone (phase 23) | gêne | son | BENJAMIN | écoute |
| REV-109 | docs/REVIEW.md:617 | Volume des styles lourds; deux filtres sur la nappe techno; vraie ride 909 | gêne | son | BENJAMIN | écoute |
| REV-133 | docs/REVIEW.md:738 | Break assez en dessous du Drop, charleys vifs, leads pas trop forts | gêne | son | BENJAMIN | écoute |
| REV-168 | docs/REVIEW.md:972 | Le Drop a de la largeur stéréo (deep house, dubstep, neurofunk, phonk) | gêne | son | BENJAMIN | M10 atteint pour 33/37 (L983), écoute en mono à faire |
| REV-170 | docs/REVIEW.md:975 | L'encodeur M4A du téléphone garde la crête | gêne | export | BENJAMIN | à confirmer sur le Honor |
| REV-186 | docs/REVIEW.md:1032 | Parcours Guide vérifié sur téléphone (processus tué, durée des mesures) | gêne | autre | BENJAMIN | téléphone |
| REV-193 | docs/REVIEW.md:1055 | Le master n'affiche pas « −100,0 dB » de gain | gêne | écrans | BENJAMIN | à vérifier sur téléphone (redit L1063) |
| REV-204 | docs/REVIEW.md:1098 | Lumières des pads du MiniLab 3 | gêne | live | BENJAMIN | essai avec le vrai MiniLab |
| REV-207 | docs/REVIEW.md:1103 | Étirement en direct mesuré sur le téléphone, qualité à l'oreille | gêne | son | BENJAMIN | écoute |
| REV-226 | docs/REVIEW.md:1144 | TalkBack, contacteur, daltonisme sur vrai appareil; 14 langues relues par des natifs | gêne | mots | BENJAMIN | appareil/natifs |
| REV-270 | docs/REVIEW.md:1255 | La latence de sortie est basse (flux exclusif obtenu, pas 82 ms) | grave | moteur | BENJAMIN | téléphone donne un flux partagé |
| LOT-AUDIT-3-6 | docs/lots/AUDIT-3.md | Bluetooth, MiniLab branché à chaud, MagicOS, Couches à l'oreille marchent sur le téléphone | gêne | autre | BENJAMIN | test sur téléphone |
| LOT-AUDIT-4-4 | docs/lots/AUDIT-4.md | Cinq écoutes sur le téléphone | gêne | son | BENJAMIN | écoute |
| LOT-AUDIT-5-2 | docs/lots/AUDIT-5.md | TalkBack, accès par contacteur et daltonisme vérifiés sur un appareil | gêne | écrans | BENJAMIN | test sur appareil |
| LOT-B-2 | docs/lots/B.md | L'horloge MIDI sortante tient sur un vrai appareil | gêne | live | BENJAMIN | test sur appareil |
| LOT-B-3 | docs/lots/B.md | Premier son en quelques secondes | gêne | autre | BENJAMIN | mesure sur téléphone |
| LOT-B-8 | docs/lots/B.md | Résultat du défi | gêne | autre | BENJAMIN | à constater |
| LOT-BENTEST-V15-1 | docs/lots/BENTEST-V15.md:79 | Le correctif D3 (SHELL) se voit à l'écran | gêne | écrans | BENJAMIN | « tenté, rien de visible » |
| LOT-BENTEST-V15-2 | docs/lots/BENTEST-V15.md | Listes œil et oreille de Benjamin | gêne | autre | BENJAMIN | à constater |
| LOT-BENTEST-V17-1 | docs/lots/BENTEST-V17.md | Correctifs V17 constatés sur le téléphone (cause V4 tentée) | gêne | autre | BENJAMIN | tenté |
| LOT-C-4 | docs/lots/C.md | 21 notes vocales justes à l'octave | gêne | son | BENJAMIN | écoute |
| LOT-D-9 | docs/lots/D.md | Tablette, clavier et rotation | gêne | écrans | BENJAMIN | test sur appareil |
| LOT-D2-6 | docs/lots/D2.md | Vérifications de Benjamin | gêne | autre | BENJAMIN | à constater |
| LOT-E-3 | docs/lots/E.md | Écoutes A/B et référence sur le téléphone | gêne | son | BENJAMIN | écoute |
| LOT-INTRO-2-1 | docs/lots/INTRO-2.md:49 | Sur le Honor, l'intro : 2 vibrations sur les 2 bonds, pas de saccade après le hold, corde, poussière et vignette visibles | gêne | écrans | BENJAMIN | constat téléphone demandé dans le lot |
| EC-51 | docs/audits/ultra/EN-COURS.md:240 | Latence ~80 ms en sortie partagée (choix du téléphone), OpenSL sans compteur de trous | gêne | moteur | BENJAMIN | l.240 choix fabricant, à constater sur téléphone |
| EC-52 | docs/audits/ultra/EN-COURS.md:248 | R56 : export 3x et retrait de partie corrects sur téléphone | grave | export | BENJAMIN | l.248 tenté, cause appli non trouvée |
| EC-54 | docs/audits/ultra/EN-COURS.md:102 | Phonk : une mélodie convaincante | gêne | son | BENJAMIN | l.102 M2 « peu convaincant » |
| EC-55 | docs/audits/ultra/EN-COURS.md:104 | Acidcore, minimal, gabber, industrial techno : un son de mélodie convaincant | gêne | son | BENJAMIN | l.104 M4 « rien de convaincant » |
| EC-56 | docs/audits/ultra/EN-COURS.md:96 | Boom bap B et drill B : un timbre de synthé vraiment différent | gêne | son | BENJAMIN | l.96 M2bis plus faibles |
| EC-59 | docs/audits/ultra/EN-COURS.md:373 | Étude du timbre mesurée sur la vraie collection, batterie refaite | gêne | son | BENJAMIN | l.373 discussion avec Benjamin à faire |
| EC-60 | docs/audits/ultra/EN-COURS.md:57 | 625 branches à ranger | gêne | ci | BENJAMIN | l.57 « rien sans Benjamin » |
| V16-2 | docs/rapports/v16/rapport.md:19-29,45-46 | Les correctifs écrans CS-G2 (dubstep, partir de zéro), CS-G1, P-g12, P-g15, CS-9, P-g7, CS-5, CS-7, P-G2, P-g10, C4, C5 (×2, ±1 mesure), C11, FIX-TE2 sont constatés verts sur le téléphone | grave | écrans | BENJAMIN | jamais mesurés (robot hors liste en v16, absents du retest v18 de 22 contrôles) |
| V16-8 | docs/rapports/v16/rapport.md:86,88-91,93-99 | Les 12 scénarios cassés par la cascade (endurance 10 min, démarrage à froid, sauvegarde après arrêt brutal, export vidéo avec son, tampon « Très sûr », dnb et jump up chauds, exports M4A/WAV/FLAC/vidéo 9:16, latence aller-retour) sont rejoués et verts | grave | autre | BENJAMIN | jamais mesurés depuis la réparation du robot (absents du retest v18) |
| V16-12 | docs/rapports/v16/rapport.md:10,100-257 | Le rapport « Tout tester » va au bout des 240 étapes (v16 : partiel, 82 sur 240, 158 pas faites) | gêne | banc | BENJAMIN | reprise et rejeu prévus par BENTEST-V17/V18 (W5 FAIT:6af6fcee) ; reste à faire jouer le reste sur le téléphone |

