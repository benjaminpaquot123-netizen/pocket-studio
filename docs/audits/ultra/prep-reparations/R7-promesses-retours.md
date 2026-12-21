# R7 : promesses, retours de Benjamin, points restants des relectures

Code lu : 4d3fcdfd8 (2026-12-21). Lecture seule : les tests cités existent dans le dépôt, aucun n'a été rejoué ici.
Préfixes : A/ B/ C/ PM/ I/ U/ T/ comme dans la consigne. `BT/` = app/src/test/java/com/pocketstudio/bentest/.
Lignes regroupées quand la cause ou la réponse est la même. Remix v37 (RET-329, 330, 336 à 341) : voir R6. Fin de REVIEW.md (à partir de la ligne 1276) : voir R1, R4, R5.

## 1. RETOURS.md

| ID | Statut | Gravité | Phrase d'acceptation (vue de l'utilisateur, avec langue/taille/mode) | Preuve (fichier:ligne, test, commit) | Fichiers à toucher | Tests anciens touchés | Minutes |
|---|---|---|---|---|---|---|---|
| RET-30 | déjà fait | gêne | Les potards du clavier MIDI suivent l'écran ouvert | A/midi/KnobPages.kt, PM/midi/AutoKnobs.kt ; T/midi/AutoKnobsTest.kt ; 6ab6d5e37 (vrai clavier : téléphone) | | | |
| RET-42 | abandonné | détail | Relancer l'audit après la phase 33 | fait par les tours d'audit suivants (5 à 17) | | | |
| RET-43 | téléphone | gêne | Les mélodies ne sonnent pas « amateur » | oreille seulement | | | |
| RET-204 | déjà fait | gêne | Les cartes Simple / Pro commencent dans la moitié haute | A/ui/ModeChoice.kt:76 ; T/ModeChoiceFillsScreenTest.kt#theCardsStartInTheTopHalf ; c5df719c0 | | | |
| RET-205 | déjà fait | gêne | Du logo à l'accueil, aucun autre écran ne passe | A/ui/AppRoot.kt:1245, 2798 ; T/onboarding/Tour10CoquilleLaunchTest.kt:108, 111 ; dac36119e | | | |
| RET-206 | téléphone | gêne | Pas de bloc audio lent ni d'image lente sur le téléphone | doublon de MOTEUR-1215 et ECRANS-LENTS-1215 | | | |
| RET-207 à 223, 225 à 231 | téléphone | gêne | Les styles et les kicks sonnent comme demandé | écoutes de novembre ; MP3 par style et niveau du kick validés depuis par Benjamin (12-10, 12-15) ; 209 et 214 disaient « garder » | | | |
| RET-303, 304 | abandonné | détail | Rapports du robot v23 et v24 | doublons des lots F, G, H, entrés | | | |
| RET-305 | déjà fait | gêne | BenStudio Test revient à son menu après un scénario | B/Robot.kt:460-476, B/BenTestActivity.kt:219 ; BT/LotHBenTestTest.kt ; e9fd66a9a | | | |
| RET-306 | déjà fait | gêne | La grille du tuto tombe sur les bons pads | T/ui/F01TutoGridPadTest.kt | | | |
| RET-308, 310 | déjà fait | grave | Chaque style a son kick : plus de 808 ni de kick refusé | docs/audits/ultra/kick-tri/CHOIX.md ; fa414b915, 2b42f8ea2, 419ec5cda | | | |
| RET-316 à 318 | déjà fait | gêne | Kick pop qui tape, mélodie pop pas enfantine, acid audible, break DnB devant | project-model/src/test/kotlin/com/pocketstudio/model/StyleRecipesListenTest.kt ; d87374c74 | | | |
| RET-319, 320 | téléphone | gêne | Rapports du robot v32 et v33 | repli audio dit clairement : 7745b83aa ; reste : appareil | | | |
| RET-323 | déjà fait | gêne | La cymbale ne couvre plus le reste | 6c51a7235, paquet t9-3d2 (CI 1154) | | | |
| RET-324 | déjà fait | gêne | « Générer » dans l'Acid amène la grille à l'écran | T/acid/AcidGenerateBringsGridTest.kt:75, 78 ; c5df719c0 | | | |
| RET-328 | déjà fait | gêne | La batterie dépliée au Mix est visible | T/MixDrumsExpandVisibleTest.kt:46, 63 ; 87ca8fcc0 | | | |
| RET-332 | déjà fait | gêne | Les noms de la planche du Remix se lisent (Pro, Guide ouvert, 100 % et 130 %) | T/remix/BoardNamesReadableTest.kt:36, 38 ; a6c7e120e | | | |
| RET-321 | déjà fait | gêne | BenStudio Test affiche partout le même numéro de version que celui du build | B/Recette.kt:8-13 (lu de `AppInfo.versionName`), app/build.gradle.kts:69-71 ; BT/VersionUniqueTest.kt ; 00d8a2c5e, 251f42be1, 6f78433f0 | | | |
| RET-322 | téléphone | détail | Même version (réglé avec RET-321) ; « Démarrage automatique » de Xiaomi | réglage de l'appareil ; aucun texte d'aide trouvé dans B/ | | | |
| RET-326 | ouvert | gêne | Tuto techno, chapitre « Comprendre les parties », français, téléphone debout : après l'Intro vient l'Intro 2, puis le Drop ; « Déjà fait ! » ne s'affiche que sur une étape vraiment faite, jamais sur le Drop quand je viens d'écouter l'Intro | aucun correctif ni test trouvé (3c224cfa8 n'est que la note). Faute non prouvée ; code qui la permet : A/tuto/TutoController.kt:412-435 (`next()` coche l'exemple non écouté) puis ~1125 (`tick` va à la première étape non faite) ; « Déjà fait ! » : A/tuto/TutoPanel.kt:1198, 1454. Un double toucher de « Suivant » suffirait. Fiche C de TRI-RETOURS-1214.md l.59-75 | A/tuto/TutoController.kt, A/tuto/TutoPanel.kt (PM/tuto/TutoPlay.kt et project-model/src/main/resources/tutos/techno.json si la cause est là) | T/tuto/TutoTest.kt (listeningTicksOnceHeard…) ; tuto-sweep complet | 75 |
| RET-327 | ouvert | gêne | Même chapitre : Intro, Intro 2, Drop, Break, Montée s'affichent chacune à leur tour ; la Montée (première case de la deuxième ligne) n'est pas sautée | même cause probable que RET-326, même lot ; l'étape `map_montee` existe dans techno.json | les mêmes | les mêmes | avec RET-326 |

## 2. PROMESSES.md

| ID | Statut | Gravité | Phrase d'acceptation (vue de l'utilisateur, avec langue/taille/mode) | Preuve (fichier:ligne, test, commit) | Fichiers à toucher | Tests anciens touchés | Minutes |
|---|---|---|---|---|---|---|---|
| PROM-2, 4 à 11, 13, 15 à 22 | abandonné | détail | Consignes de lots de novembre | sans objet : lots clos | | | |
| PROM-14 | déjà fait | gêne | Plus de résonance trop forte dans les recettes de style | aucune résonance à 0,9 dans PM/StyleRecipes.kt (recherche vide) ; test : 4b03563af (résonance de l'acid house plafonnée) | | | |
| PROM-31, 33 à 36, 38, 39, 41 à 43, 47, 49, 59, 68, 69 | téléphone | gêne | Chantier des sons : les styles sonnent comme demandé | oreille de Benjamin | | | |
| PROM-44, 101 | abandonné | détail | Consignes permanentes | règles, pas des défauts | | | |
| PROM-53, 64, 86, 89 à 91, 94 | abandonné | détail | Consignes de lots passés | sans objet | | | |
| PROM-70 | abandonné | détail | Sons rangés dans un dépôt privé | attend que Benjamin crée le dépôt : rien à réparer | | | |
| PROM-82 | déjà fait | gêne | BenStudio Test : un seul menu à l'entrée | B/BenTestActivity.kt:298 ; BT/MenuUniqueTest.kt | | | |
| PROM-93 | déjà fait | détail | Le test de charge du moteur ne dépend plus du chrono de la machine | engine/host-tests/CMakeLists.txt:84, 118-120 ; ec8c781b9, 8c5ac7a22 | | | |
| PROM-98 | téléphone | détail | Une page de kicks par style | tri fait (RET-310) ; reste : dire à Benjamin quand le moment est bon (chef) | | | |
| PROM-104 | téléphone | gêne | Plus de décrochage en Jump up, DnB, House, Dubstep, Trance | entré : ba1d56512 (CI 1164) ; la mesure se fait sur l'appareil | | | |
| PROM-107 | ouvert | détail (équipe) | EN-COURS tient en une page ; AppRoot et RhythmViewModel découpés, sans changement à l'écran | docs/audits/ultra/EN-COURS.md 776 lignes ; A/ui/AppRoot.kt 5 828 lignes ; A/rhythm/RhythmViewModel.kt 13 018 lignes | docs/audits/ultra/EN-COURS.md (chef) ; A/ui/AppRoot.kt, A/rhythm/RhythmViewModel.kt (chacun seul dans son lot, après les réparations) | tous ceux des deux fichiers | 480 et plus |
| PROM-112 | déjà fait | gêne | Un seul numéro de version | voir RET-321 | | | |
| PROM-116 | déjà fait | gêne | Atelier de découpe : coupes enregistrées et mises dans le morceau | 1084d3f52, 35e428573, 26f16a137, 70c9e5920 ; les restes du remix sont dans R6 | | | |
| PROM-117, 123 | téléphone | gêne | Remix essayé sur les 2 chansons d'exemple | fichiers hors git, sur l'appareil | | | |
| PROM-122 | ouvert (doute) | gêne | Chaque chapitre de chaque tuto se joue de bout en bout, en Simple et en Pro | dernier balayage vert trouvé dans EN-COURS.md : 2026-12-08 (l.710, 715), avant RET-326/327 | aucun d'avance : lancer scripts/bench/tuto-sweep.sh après RET-326 | | 60 (balayage) |
| PROM-124 | déjà fait | gêne | « Préparer mes 2 chansons » mène au Remix, et les scénarios le savent après relance | B/BenTestActivity.kt:236, 518 ; B/ChansonsRemix.kt:25 ; B/ScenariosRemix.kt:12, 122 ; df0642ed9, 6348b237b | | | |
| PROM-129, 130 | abandonné | détail | Tours 17 et 18 | travail en cours du chef, pas des défauts | | | |

## 3. REVIEW.md (lignes 1 à 1275)

### Encore ouverts

| ID | Statut | Gravité | Phrase d'acceptation (vue de l'utilisateur, avec langue/taille/mode) | Preuve (fichier:ligne, test, commit) | Fichiers à toucher | Tests anciens touchés | Minutes |
|---|---|---|---|---|---|---|---|
| REV-L530 | ouvert | détail | « Versions du morceau » en japonais, allemand, néerlandais ou coréen : la date suit l'ordre de la langue (12/21 et non 21/12 en japonais) | A/record/SongVersionsSheet.kt:49 : `dd/MM HH:mm` pour toutes les langues ; « Mes projets » est déjà juste (A/projects/ProjectsScreen.kt:485-497). (Les textes traduits deux fois : sans effet) | A/record/SongVersionsSheet.kt | aucun test de `versionTime` | 20 |
| REV-L1032 | ouvert | gêne | Je change la langue dans les Réglages : le guide du morceau déjà ouvert se lit dans la nouvelle langue | PM/guide/GuideState.kt:54, 156 garde des textes bruts ; écrits par A/library/SoundLibraryViewModel.kt:1412, relus tels quels par A/ui/AppRoot.kt:927-929 | PM/guide/GuideState.kt, A/library/SongGuide.kt, A/library/SoundLibraryViewModel.kt, A/ui/AppRoot.kt | T/library/SongGuideRestoreTest.kt, SongGuideTest.kt, T/library/RtlPunctuationTest.kt, T/nav/GuideJourneyTest.kt | 90 |
| REV-L1153 | ouvert | gêne | Master Pro, cible « Club » pas atteinte : le bilan propose « Couper les infra-basses », et ce toucher monte le niveau (projet de test `enorme`) | le message existe (A/export/ExportBilan.kt:95-99, « moins fort que la cible ») ; la proposition n'existe nulle part (recherche « infra » vide dans A/ et les textes de PM/) | A/export/ExportBilan.kt, A/export/ShareSheet.kt, A/mixer/MasterLoudness.kt ; textes : 14 langues | tests du bilan d'export | 90 |
| REV-L1193 | ouvert | détail | Mix Simple : « Tout remettre à normal » au lieu de « Tout à zéro » ; « Autres fichiers » et « Voir le réglage » disent où ils mènent | A/mixer/SimpleMix.kt:234, A/help/ScreenHelp.kt:154 ; A/mixer/MixerScreen.kt:780, A/export/ShareSheet.kt:675 ; A/guide/GuidePanel.kt:610-660 | ces fichiers ; textes : 14 langues | tests qui citent ces mots | 45 |
| REV-L1209 | ouvert | détail (équipe) | Les noms des pads sont les mêmes dans la grille et dans les noms donnés d'office | PM/DefaultNames.kt:69 `KIT_VOICES` recopie A/rhythm/DrumKitInfo.kt:8 ; aucun test d'égalité | un test neuf dans T/rhythm/ | aucun | 10 |
| REV-L1072 | ouvert | détail | Tuto techno : la cymbale d'entrée du Drop ne sonne qu'à la première boucle, pas à chaque tour | pas d'option « une seule fois » sur un coup de batterie (seule la piste audio l'a : PM/AudioTracks.kt:112) ; demande le modèle et le moteur : plutôt une idée | PM/Project.kt, C/Sequencer, A/rhythm/, project-model/src/main/resources/tutos/ ; textes : 14 langues | tests du séquenceur et du format de projet | 180 |
| REV-L1091 | ouvert (doute) | détail | Un triolet posé au bout de la boucle, puis la boucle du pad raccourcie : aucun coup ne déborde sur le tour suivant | la pose est gardée (PM/Project.kt:366-368 `canSpread`), le raccourcissement non (`sanitized` 278-296, `withSteps` 303, `uncovered` 516) ; effet au son non prouvé (moteur non lu jusqu'au bout) | PM/Project.kt | tests de DrumPattern | 40 |
| REV-L1155 | ouvert (doute) | gêne | Textes lisibles (contraste AA) dans le Morceau et les dialogues, tous modes | seuls Bibliothèque/Remix et Partage ont un test (BenchContrastRemixLibraryTest, Tour10CoquilleShareContrastTest) ; rien pour le Morceau | à mesurer d'abord ; thème dans U/ et écrans A/session/ | captures | 90 |
| REV-L1157 | ouvert (doute) | gêne | Mode Pro, téléphone de 411 dp de large : la barre du bas ne bouge pas quand je change d'onglet | aucun correctif ni test trouvé qui cite 411 dp et la barre Pro | A/ui/AppRoot.kt ou A/ui/AppSpaces.kt | captures | 60 |
| REV-L1037 | ouvert (doute) | détail | Guide : « C'est fait » puis « Annuler » : la coche s'enlève, ou l'écran dit que cela ne s'annule pas | noté « voulu » dans REVIEW ; aucune comparaison trouvée dans A/guide/GuideViewModel.kt | A/guide/GuideViewModel.kt | tests du Guide | 40 |
| REV-L1042 | ouvert (doute) | détail | Guide, téléphone debout : la 3e option, « La fiche de la piste » et « Voir les couches » se trouvent sans chercher sous le pli | aucun correctif trouvé qui cite ce point | A/guide/GuidePanel.kt | captures du Guide | 60 |
| REV-L1074 | ouvert (doute) | détail | Tableau du Remix : « → Pad » me laisse choisir le pad | A/remix/StemBoardRouter.kt:655, 795 prend le premier pad libre ; choix voulu ou non : à trancher ; zone de R6 | A/remix/StemBoardRouter.kt | tests du tableau | 60 |
| REV-L1108 | ouvert (doute) | gêne | Live : les boutons du bas tiennent en une rangée d'onglets clairs | Live refait depuis ; aucun commit trouvé qui cite ce point ; zone de R6 | | | à mesurer |
| REV-L1115 | ouvert (doute) | gêne | Un Remix mis dans le projet se retrouve tout de suite | voir R6 (importation refaite, PROM-116) | | | voir R6 |
| REV-L1213 | ouvert (doute) | détail | Japonais : 小節, « ゴーストベース », リズム補正 et Plaits sont expliqués ; pas de champ « titre » qui gêne sous M4A/WAV | la virgule est réglée (A/tuto/TutoController.kt ~1291, `listedIn`) ; les mots n'ont pas été vérifiés | I/ja/ ; A/export/ShareSheet.kt | | 30 |
| REV-L1225 | ouvert (doute) | détail | Feuille de partage : pas de vide d'environ 60 px sous les boutons | aucun commit trouvé ; la flèche sur « + Piste » est réglée (A/synth/TrackBar.kt:190) | A/export/ShareSheet.kt | captures de partage | 30 |
| REV-L617, L630, L680, L993, L1005 | ouvert (doute) | détail | Restes d'anciennes phases : colonne Remix coupée absente de la frise du morceau ; projet illisible dont le renommage échoue, écrasé après deux sauvegardes ; niveau du direct non réestimé après un changement de son ; petit grésillement en tournant l'étalement | non rejoués ; pour L680, l'envoi du fichier tel quel existe (A/projects/ProjectsViewModel.kt:358-364), l'écrasement n'a pas été vérifié | selon le point | | 30 à 60 chacun |

### Déjà faits

| ID | Statut | Gravité | Phrase d'acceptation (vue de l'utilisateur, avec langue/taille/mode) | Preuve (fichier:ligne, test, commit) | Fichiers à toucher | Tests anciens touchés | Minutes |
|---|---|---|---|---|---|---|---|
| REV-L658 | déjà fait | gêne | L'export MIDI garde les roulements | PM/MidiFile.kt:118, 149 ; T/export/L20MidiTest.kt | | | |
| REV-L691 | déjà fait | gêne | Ouvrir un projet ne fige plus l'écran | A/projects/ProjectsViewModel.kt:57 (`Dispatchers.IO`), A/MainActivity.kt:102-104 ; à confirmer à la main sur un long projet | | | |
| REV-L1075 | déjà fait | gêne | Sons : la rangée défile jusqu'à la piste ouverte | A/synth/TrackBar.kt:174-182 ; T/synth/TrackBarRevealTest.kt ; ec6e8e781 | | | |
| REV-L1076 | déjà fait | gêne | Assistant : « Brillant », « Doux » au lieu de « Scie », « Triangle » ; plus de « −100 dB » au master | A/sounds/SoundLooks.kt:111-134, T/sounds/WaveWordsTest.kt:38, 55, T/library/WizardPlainWordsTest.kt:68 ; A/mixer/MasterLoudness.kt:277-279 | | | |
| REV-L1083 | déjà fait | gêne | Tuto drum & bass et jungle : les médiums du Drop restent ceux de l'assistant | 6ffec804d ; T/tuto/TutoMidsBench.kt | | | |
| REV-L1090 | déjà fait | détail | Choisir Simple ou Pro n'est plus écrasé par le suivi | A/ui/AppRoot.kt:1037 ; T/ui/L17CoquilleTest.kt:63, 76 (REV-199) | | | |
| REV-L1092 | déjà fait | détail | Une étape « pompe » dans les tutos club | étape `bass_pump` ; 12 tutos sur 37 en ont une ; project-model/src/test/kotlin/com/pocketstudio/model/tuto/TutoLot4Test.kt:249 | | | |
| REV-L1101 à 1104, 1116, 1125, 1126 (n° 1 à 4, 16, 24, 25) | déjà fait | gêne | Projets vides sur les pads, pas d'écran de passage, 303 trouvable en Simple, retour à l'accueil, tempo suivi, coupes multiples | 04eeea7b3, 3ae483535, A/ui/AppSpaces.kt:150-152 ; T/onboarding/Tour10CoquilleLaunchTest.kt:108 ; A/projects/ProjectsScreen.kt:169-173 ; A/ui/TempoBanner.kt, fc939bb36 | | | |
| REV-L1111 | déjà fait | gêne | Les anciens écrans suivent le nouveau Live | noté « aucun trou » dans REVIEW l.1142 | | | |
| REV-L1137 | déjà fait | détail | Pluriels polonais et arabes de « bouts » | I/pl/plurals.json, I/ar/plurals.json | | | |
| REV-L1179 | déjà fait | gêne | Tablette : les pastilles de piste ne sont plus coupées | pastille commune `com.pocketstudio.ui.TrackChip` (A/ui/AppSpaces.kt ~197) ; T/audit/SonsChipsTabletScanTest.kt | | | |
| REV-L1180 | déjà fait | détail | Un nom de piste coupé fait échouer la grille de captures | plus de tolérance de coupe pour « tracks » dans T/audit/CaptureMatrixTest.kt (la seule règle restante, l.185, parle de la taille des touches du clavier) | | | |
| REV-L1192 | déjà fait | gêne | Pas de « dB » en Simple | A/guide/TrackSheet.kt:643, 767 ; T/nav/SimpleNoDecibelTest.kt:125, 146, 177 | | | |
| REV-L1197 | déjà fait | détail | Pas de parenthèses doublées sur le niveau | A/export/ExportBilan.kt:88-94 (REV-243) | | | |
| REV-L1199 | déjà fait | gêne | Défi niveau 2 : chaque rond a sa couleur | A/padlive/Challenge.kt:101 ; à revoir à l'œil | | | |
| REV-L1223 | déjà fait | détail | Une exception périmée est refusée | T/tuto/TutoReadabilityBudgetTest.kt:70, project-model/src/test/kotlin/com/pocketstudio/model/tuto/TutoValidationMomentTest.kt:59 ; 94221107f | | | |
| REV-L1236 à 1238 | déjà fait | détail | Trois tests qui ne prouvaient rien mesurent vraiment | T/ui/Tour8PlusRowsFitTest.kt:85-122, T/guide/Tour8GuideNoEmptyStepTest.kt, T/human/OrdinaryTestsLeaveNothingTest.kt | | | |
| REV-L1241 | déjà fait | gêne | Tuto : les mêmes consignes de partie aux deux niveaux | Tour9TutoL5aQuotesTest#aPartLeavesOutTheSameThingsAtBothLevels ; 7f63beaa3 | | | |
| REV-L1243 à 1248 | déjà fait | gêne | « N parties différentes » ; courbes de l'utilisateur gardées ; découpe, rythme, Mix et Sons corrigés | A/export/ShareSheet.kt:581 ; PM/tuto/TutoChecks.kt ~1799 (F138, 59c46d03d) ; A/remix/CutScreen.kt:384-402 ; A/rhythm/RhythmScreen.kt:2000 ; A/mixer/MixerScreen.kt:439-452 ; A/synth/SynthScreen.kt:467 (tests non rejoués) | | | |
| REV-L1251 à 1255 | déjà fait | détail | Le robot de test dit ce qu'il n'a pas pu toucher | T/human/HumanTester.kt:1117-1195, T/tuto/TutoJourneyTest.kt:549-558, T/human/TutoAnchor.kt:29 | | | |
| REV-L760 à 767 | déjà fait | gêne | Restes du lot L09 | b7d4efec, f989123d, c77724b8, b8de6206, c66f0322, a3953644 | | | |

### Téléphone ou abandonnés

| ID | Statut | Gravité | Phrase d'acceptation (vue de l'utilisateur, avec langue/taille/mode) | Preuve (fichier:ligne, test, commit) | Fichiers à toucher | Tests anciens touchés | Minutes |
|---|---|---|---|---|---|---|---|
| REV-L1049, 1117, 1268, 1274 et passes TalkBack (L1157) | téléphone | gêne | Direct et export pareils, latence, rebond des kicks rapides, lecture d'écran | appareil et oreille | | | |
| REV-L1066, 1134 et « plus tard » des phases 2 à 24 | abandonné | détail | Écho visible, legato, reprise d'une séparation, vidéo de l'écran, Ableton Link | idées, pas des défauts | | | |
| REV-L1093 | abandonné | détail | 808 du trap | les 808 sont supprimées (RET-310) | | | |
| REV-L1214 | abandonné | détail | « Accords à toucher : 9 » pour 4 accords | le texte n'existe plus | | | |
| REV-L1242 | abandonné | détail | Première piste cachée | voulu : A/ui/AppRoot.kt:3828 | | | |
| REV-L1204 à 1206, 1259 à 1275 | abandonné | détail | Notes sur la police à 200 % et notes acceptées | acceptées par écrit | | | |

Notes de style du code écartées : environ 60.

## Ce que je n'ai pas pu vérifier

- Rien n'a été rejoué (ni Gradle, ni CI) : un test cité existe, je ne l'ai pas vu vert aujourd'hui.
- La cause de RET-326/327 : le code permet le saut, le geste exact de Benjamin n'est pas connu. La voie « toucher une case de la carte des parties » n'a pas été lue. Commencer par le test rouge.
- Les lignes « ouvert (doute) » : recherche dans le code et les commits sans résultat clair, pas de mesure à l'écran.
- « Déjà fait » lus dans le code ou les commits sans test vérifié : REV-L691, L1111, L1137, L1197, L1199, L1243 à 1248, L760 à 767.
- Tout ce qui s'écoute, et les décrochages, demandent le téléphone.
- Phases anciennes de REVIEW (l.34-43, 62-70 : rotation, installation, touches tenues) : pas rejouées.

## Tests rouges qui tiennent en 15 minutes

1. **REV-L530** : T/record/SongVersionsDateTest.kt : `versionTime` d'un autre jour en japonais, allemand et néerlandais suit l'ordre et le séparateur de `shortDate`. Rouge attendu : `dd/MM` partout.
2. **RET-326/327** : T/tuto/TechnoMapIntro2NotSkippedTest.kt : cours techno, étape `map_intro`, exemple joué jusqu'au bout puis « Suivant » : l'étape est `map_intro2`, sans « Déjà fait ! » ; puis Drop, Break, Montée. S'il est vert d'emblée, ajouter le double toucher de « Suivant » et le toucher d'une case de la carte.
3. **REV-L1209** : T/rhythm/KitVoicesMatchTest.kt : `KIT_VOICES` égale les 16 noms de `DrumKitInfo.names` en français (garde : vert possible d'emblée, il empêche l'écart futur).

Correction du 2026-12-21 (sondage) : REV-L630, REV-L993 et REV-L1005 sont **déjà faits** (preuves dans `DEJA-FAITS.md`) ; REV-L680 est **confirmé** (`A/rhythm/ProjectOpening.kt:46-58`) ; REV-L617 (volume de cinq styles) reste à mesurer à l'oreille, hors lots.
