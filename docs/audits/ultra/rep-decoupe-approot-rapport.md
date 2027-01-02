# Rapport du lot REP-DECOUPE-APPROOT (découpe d'AppRoot.kt à l'identique)

Lot technique : rien ne change pour l'utilisateur, sauf la réparation du test rouge hérité `ArchitectureRulesTest#oneSoundBrowser`.

## Faisable : oui. Le plan

- Base mesurée (`6e72810763`) : `AppRoot.kt` 6 742 lignes ; `AppRoot()` 64 018 octets sur 65 535 (`javap`, compilation debug).
- Fichiers neufs `app/src/main/java/com/pocketstudio/app/ui/AppRoot*.kt`, un par zone (même idée que `Rvm*.kt`).
- Fonctions de haut niveau : déplacées telles quelles, `private` devient `internal`.
- Morceaux d'`AppRoot()` : chacun devient une fonction de son fichier, corps recopié mot pour mot. L'état partagé passe par un
  objet `Shell` (refait à chaque passage d'`AppRoot()`) ; en tête de chaque fonction, les noms utilisés sont repris en variables
  locales, le corps ne change donc pas d'un caractère. Les fonctions portent `@NonRestartableComposable` : une lecture d'état y
  redessine la même portée qu'un code écrit sur place. Une exception, dans « Restes mineurs » : la barre du haut.
- Pourquoi l'objet `Shell` et pas des paramètres : un lot qui a besoin d'un état de plus ajoute une ligne dans son fichier, sans
  revenir dans `AppRoot.kt`.
- Coupures choisies d'après les fiches en attente : accueil, projets, bibliothèque, import de chanson, sons, Pad Live, Live,
  barre du haut, barre du bas, chaque onglet, guide, tuto (kit, démarrage), avis, micro, export.
- Preuve : `scripts/bench/approot-identique.py` compare chaque ligne et chaque corps d'avant avec les fichiers d'après.

## Fait
`AppRoot.kt` passe de 6 742 à 320 lignes ; 66 fichiers `ui/AppRoot*.kt` au total. `AppRoot()` garde la charpente : l'ordre des morceaux, la fenêtre (`Scaffold`), le choix de l'onglet.

| Mesure (`javap`, classes debug, taille du code de la méthode) | Avant | Après |
|---|---|---|
| `AppRoot()` | 64 018 octets | 1 642 octets |
| plus gros morceau tiré d'elle (contenu des onglets avant ; onglet Rythme après) | 29 412 octets | 10 080 octets |
| marge avant la limite de 65 535 octets par méthode | 1 517 octets | 63 893 octets |

Ce qu'il faut savoir pour écrire dans ces fichiers :
- `AppRootShell.kt` porte les noms que les morceaux partagent. Un morceau commence par les reprendre (`val tab by shell.tabState`), jusqu'au repère `// --- as it was in AppRoot()` ; ensuite, c'est le code d'avant, mot pour mot.
- Un morceau ne voit que ce qui est déclaré au-dessus de lui dans `AppRoot()`, comme avant. Lire un nom trop tôt arrête l'appli à l'ouverture, avec un message clair : tout test qui affiche ce morceau le voit.
- Un état de plus pour un seul morceau : dans son fichier, rien d'autre. Un état partagé entre deux morceaux : une ligne de plus dans `AppRootShell.kt`, le seul petit fichier où deux lots peuvent se croiser.
- Ne pas garder `shell` dans une lambda : la reprendre en tête, comme les voisins. Sinon un écran se redessinerait trop souvent (`FrameBudget1215Test`, `PlayingRecomposeTest`).

## Code déplacé identique : la preuve
`python3 scripts/bench/approot-identique.py` (moins d'une seconde) remet chaque morceau à l'endroit où `AppRoot()` l'appelle et compare avec l'ancien fichier :
- 142 déclarations à côté d'`AppRoot()` : chacune présente une seule fois, identique ;
- 96 morceaux recollés : les 4 140 lignes d'`AppRoot()`, dans le même ordre, identiques (seuls le retrait et les lignes vides sont libres) ;
- ce que la découpe ajoute ne dit que des noms : chaque nom est posé une seule fois, juste après sa déclaration, et repris sous le même nom ; aucun n'est caché par un autre.
- seule différence admise : `rememberPadSoundPicker` s'appelle `rememberPadFileImport`.
- Contrôle du script (`selftest`) : cinq fautes plantées (valeur changée, ligne perdue, morceau appelé deux fois, deux morceaux échangés, un nom pris pour un autre), cinq vues.
- Ce que le script ne voit pas : quand l'écran se redessine. C'est le travail de `FrameBudget1215Test` et `PlayingRecomposeTest`.

## Le rouge réparé
`ArchitectureRulesTest#oneSoundBrowser` : `rememberPadSoundPicker` n'est pas un choix de sons, il ouvre seulement les fichiers du téléphone pour le pad. Il s'appelle maintenant `rememberPadFileImport` : c'est le seul mot du code qui change. La liste des choix de sons n'est pas élargie ; le test dit en plus que cet accès aux fichiers est unique et porte ce nom.

Aucune ligne « corrige » : aucun défaut vu par l'utilisateur n'est réparé ici.

tests: ArchitectureRulesTest, BoardSongHeadTest, RestesAAppRootSongWordTest, C18t89KeptAcidTest, AppRootZipSenderTest, PlayingRecomposeTest, FrameBudget1215Test, C18t07CreationsTest, C18t30NotificationGenererTest, RepT17RetourRougesTest, GuideJourneyTest

fichiers: app/src/main/java/com/pocketstudio/app/ui/AppRoot*.kt, app/src/test/java/com/pocketstudio/app/ArchitectureRulesTest.kt, app/src/test/java/com/pocketstudio/app/remix/BoardSongHeadTest.kt, app/src/test/java/com/pocketstudio/app/restes/RestesAAppRootSongWordTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t89KeptAcidTest.kt, app/src/test/java/com/pocketstudio/app/ui/AppRootZipSenderTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/i18n/I18nCatalogTest.kt, scripts/bench/approot-identique.py, scripts/bench/pret.sh, project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt, project-model/src/main/resources/i18n/*/p_*.json, project-model/src/main/resources/i18n/*/t18_*.json

chemin: Ma bibliothèque, retour vers « Changer le son » | test: RepT17RetourRougesTest#t17_20_backFromTheLibraryGivesChangeTheSoundBack
chemin: Pad Live, flèche de retour vers Mes projets | test: RepT17RetourRougesTest#t17_08_theArrowOfPadLiveGivesMyProjectsBack
chemin: Ligne du temps, retour depuis les notes d'un bloc | test: RepT17RetourRougesTest#t17_09_backFromTheNotesOfABlockGivesTheTimelineBack
chemin: Le Guide, du premier morceau à l'export | test: GuideJourneyTest#aFirstSongFollowedThroughTheGuideToTheExportThenResumedThreeDaysLater
chemin: Accueil, retour depuis les missions | test: C18t07CreationsTest#backFromMissionsGivesTheHomeScreenBack
chemin: Accueil, croix de l'assistant | test: C18t07CreationsTest#theCrossOfTheAssistantGivesTheHomeScreenBack
chemin: Remix ouvert par la notification de la séparation | test: C18t30NotificationGenererTest#theSeparationsNotificationOpensTheRemixPage

mesure avant: base `6e72810763`, 665 classes de l'appli : 4 374 tests, 3 rouges, 759 sautés.
mesure après: `6aa4e2f23e`, les mêmes : 4 374 tests, 2 rouges, 759 sautés ; un seul résultat change, `ArchitectureRulesTest#oneSoundBrowser`, de rouge à vert.

controle: tuto-sweep | code testé: 6aa4e2f23e | bloqués: 0 | graves neufs: 0

## Anciens tests et outils changés
- `RestesAAppRootSongWordTest`, `AppRootZipSenderTest`, `BoardSongHeadTest` : lisent tous les `AppRoot*.kt` au lieu du seul `AppRoot.kt`, et exigent d'en trouver plus de 50. Même règle, plus de fichiers.
- `ArchitectureRulesTest` et `I18nCatalogTest` : les entrées qui nommaient `AppRoot.kt` nomment le fichier où le code est parti.
- `C18t89KeptAcidTest` : appelle sa fonction dans `AppRootSoundsKt`.
- `pret.sh` (niveau 3) et `verifie-fiches.py` (fichiers partagés) : `AppRoot*.kt` comptent comme `AppRoot.kt`.
- `approot-identique.py` n'est pas dans les contrôles rapides : il n'a de sens que jusqu'au premier lot qui change ces fichiers.

## Déjà faits
Aucun.

## Non pris
Aucun.

## Trouvé en route
- C18T-57B : aucune fiche trouvée dans `docs/lots/` ; sa ligne du tableau n'a pas pu être remplie.

## Restes mineurs
- Barre du haut : quand toute la racine se rejoue (par exemple à la partie suivante pendant la lecture), son code se rejoue aussi, même si elle ne montre rien de neuf. Cause : `simpleTracksActions` et `guideActions` sont des objets neufs à chaque passage de la racine, et `kept(shell)` les compare. L'affichage est le même ; le coût n'est pas mesuré à part. À reprendre dans un lot de vitesse : retenir ces deux objets.
- `CutSurvivesModeSwitchTest.kt:32` : un commentaire cite encore `AppRoot.kt:2723`, ligne disparue.
- Clés de `rememberSaveable` : voir `docs/decisions/rep-decoupe-approot.md`.
- `AppRootShell.kt` : 249 noms. C'est long, mais chacun est une ligne simple.
- Les fiches P-15, P-26 et P-29 disent encore « `AppRoot()` est presque à la taille maximale ». C'est fini, et leurs « fichiers permis » nomment `AppRoot.kt` : à remplacer par les fichiers du tableau.

## Clés orphelines
Aucune neuve : aucun texte ne change.

## Tests joués
- Avant et après, les mêmes 665 classes de l'appli (dont les 48 de la garde transverse) : comparées test par test.
- Après seulement, 19 classes de plus, oubliées au premier passage (nom mal écrit dans la liste, vu par la relecture) : les six `CaptureMatrix*`, `TutoJourneyPart1Test` à `Part3Test`, `GlossaryTest`, `HumanLucasBugsTest`, `Lot6PadKeptBandTest`, `PadLive1PartyTakeTest`, `PadLiveTouchCountTest`, `ProjectsSafetyTest`, `RepPadliveCoucheTest`, `Tour10MotsTest`, `Tour5BloquantsTest`, `Tour9L5bTutoWordsTest`. 604 tests, 0 rouge, 2 sautés (deux sièges, qui ne jouent que dans un tour de sièges).
- `:project-model:test` entier, après seulement : 2 466 tests, 0 rouge, 1 sauté.

- Balayage du tuto (`tuto-sweep.sh`) : 1 927 étapes, 15 langues, 0 chapitre bloqué, 0 grave.
- Garde transverse : 48 classes, 757 tests, verte. Self-test du banc : vert.

## Ce qui n'est pas vert
Deux rouges déjà là avant la découpe, avec les mêmes tests sur la base : `C18t24ParcoursTest#aZipMadeFromShareSaysTheSoundItLacks` et `Cma89RecordStaysPutTest#recordStaysUnderTheFingerAsTheMusicStarts`. Non touchés.

## Qui touche quoi
| Fichier | Contenu | Lots en attente qui le touchent |
|---|---|---|
| `AppRoot.kt` | la charpente | aucun |
| `AppRootShell.kt` | les noms partagés | un lot qui ajoute un état partagé |
| `AppRootNotices.kt` | avis, « Fait : … », petites fenêtres | P-26 |
| `AppRootTakeLoop.kt` | le bandeau de prise | P-26 |
| `AppRootTopBar.kt`, `AppRootRecord.kt` | barre du haut ; ●, ses choix, le micro | T18-11, T18-18 |
| `AppRootThumbBar.kt` | barre du pouce | T18-11 |
| `AppRootNav.kt` | onglets, espaces, ce qui est ouvert par-dessus | T18-11 (feuille du tempo) |
| `AppRootTabRemix.kt` | le Remix | T18-11 (découpe), T18-13 (« openLive ») |
| `AppRootRemixOpen.kt`, `AppRootRemix.kt` | Remix ouvert, chanson importée, bouts | T18-15 |
| `AppRootProjects.kt`, `AppRootProjectsPage.kt` | quitter un projet ; « Mes projets » | T18-11 (export en cours) ; P-26 |
| `AppRootShare.kt` | partage, vidéo, « Envoyer » | aucun |
| `AppRootLive.kt`, `AppRootLivePage.kt` | le Live | T18-11 |
| `AppRootLiveOpen.kt`, `AppRootLivePadsPage.kt`, `AppRootPadLivePage.kt`, `AppRootPadLiveOpen.kt`, `AppRootPadLive.kt` | ouverture du Live, pads joués, Pad Live | T18-13 |
| `AppRootPadLivePick.kt` | le son d'un pad de Pad Live | P-15 |
| `AppRootHomeChoices.kt` | « Que veux-tu faire ? » : la page | T18-15, P-26 |
| `AppRootHomeAsk.kt` | ce que ses choix demandent (Remix, mode) | T18-15 |
| `AppRootHome.kt` | ses missions | T18-16 |
| `AppRootStart.kt`, `AppRootWelcome.kt`, `AppRootMode.kt` | démarrage, premier lancement, Simple ou Pro | P-26 |
| `AppRootWizard.kt` | l'assistant | P-26 |
| `AppRootLibrary.kt` | « Ma bibliothèque » | T18-17 |
| `AppRootTrackSheet.kt` | la feuille d'une piste | T18-16 (« reuse »), T18-18 (« changeSound ») |
| `AppRootSoundSheets.kt` | feuilles du kit, de L'Acid | T18-18, P-26 |
| `AppRootSounds.kt` | le choix d'un son | P-26 |
| `AppRootTracks.kt` | les pistes, « + Piste » | T18-18 (« changeSound »), P-26 (« addAcid ») |
| `AppRootEffects.kt` | la fenêtre « Effets » | P-26 |
| `AppRootTimeline.kt`, `AppRootTimelineOpen.kt` | la Ligne du temps | P-26 |
| `AppRootSceneInfo.kt` | ce que la feuille d'une partie en dit | P-26 |
| `AppRootTabRythme.kt` | l'onglet Rythme (curseurs d'un pad) | P-26 |
| `AppRootTabMorceau.kt`, `AppRootTabNotes.kt`, `AppRootTabMix.kt`, `AppRootTabAcide.kt`, `AppRootTabPlus.kt`, `AppRootTabAudio.kt`, `AppRootTabs.kt` | les autres onglets | aucun |
| `AppRootTabVoice.kt`, `AppRootFiles.kt` | « Ma voix », les fichiers du téléphone | P-26 (« punch ») |
| `AppRootGuide.kt`, `AppRootGuideGo.kt` | boutons du Guide ; « Y aller » | T18-16 ; P-26 (sa bulle) |
| `AppRootGuideState.kt`, `AppRootGuideLine.kt` | le Guide en marche, sa ligne | aucun |
| `AppRootTutoLine.kt` | le panneau du tuto | T18-14, P-29, P-26 (arrêt de l'extrait) |
| `AppRootOverlays.kt` | doigt du tuto, bulle du Guide, étiquettes | T18-14 |
| `AppRootTutoOpen.kt` | le tuto ouvert, recommencé | P-26 |
| `AppRootTuto.kt`, `AppRootTutoState.kt`, `AppRootTutoKit.kt`, `AppRootTutoDoors.kt` | le reste du tuto | P-29, T18-14 |
| `AppRootMix.kt`, `AppRootMidi.kt`, `AppRootEngine.kt`, `AppRootModels.kt`, `AppRootPhone.kt`, `AppRootBack.kt`, `AppRootSheetsOpen.kt` | mixeur, MIDI, moteur, retour, versions, journal | aucun |

Partages restants entre deux lots en attente (d'après les fiches ; chaque correcteur vérifie avant d'ouvrir) :
- T18-11 : `AppRootTabRemix.kt` avec T18-13 ; `AppRootTopBar.kt` et `AppRootRecord.kt` avec T18-18 ; `AppRootProjects.kt` et `AppRootProjectsPage.kt` avec P-26 ;
- T18-16 : `AppRootTrackSheet.kt` avec T18-18 et sans doute P-26 ; `AppRootGuide.kt` et `AppRootGuideGo.kt` avec P-26 ;
- P-26 : `AppRootHomeChoices.kt` avec T18-15 ; `AppRootSoundSheets.kt` et `AppRootTracks.kt` avec T18-18 ;
- Tuto (`AppRootTuto*.kt`) : T18-14, P-29 et P-26, une seule zone, un lot à la fois ;
- À surveiller : `AppRootLibrary.kt` (T18-13 et P-15 peuvent y passer) ; `AppRootShell.kt` si un lot ajoute un état partagé.

## Paquet 53 (écrit après coup par la discussion du paquet, 2026-12-29)
La ligne « fichiers: » nomme aussi les zones de textes que la branche apporte (`6e72810763` et `0e2774a85d`, « Claude zones » : `I18n.kt`, `p_NN.json`, `t18_NN.json`). Aucun code changé.
