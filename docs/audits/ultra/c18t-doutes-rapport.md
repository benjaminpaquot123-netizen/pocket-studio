# C18T-DOUTES : les 55 doutes du tri, joués un par un

Code testé : `ddcdae6119ab8c917058e1a718a624fdfd34ed0f` (`eq/base-c18t`). Aucun code de l'appli, du moteur, aucun catalogue ni fiche touché : cinq fichiers de tests et ce rapport.

**46 confirmés, 6 écartés, 3 non jouables.** (32 défauts V1 : 27 confirmés, 5 écartés. 23 soupçons : 19 confirmés, 1 écarté, 3 non jouables.)

## Comment lire

- Confirmé = le test est rouge et son témoin `control…` est vert. Écarté = le test est vert. Non jouable = la raison est dite.
- « Déjà réparé ? » : tous les tests ont été rejoués sur une pile jetable, jamais poussée, des 39 branches `eq/c18t-NN` publiées à ce moment, sauf C18T-31 encore au travail : 01 à 21, 25, 36, 38, 39, 40, 48, 58 à 63, 67, 70, 73, 75, 92, 93. **Deux défauts y sont réparés : S04 et S20.** S19 l'est à moitié. Tout le reste y est aussi rouge que sur la base.
- « Lot » : le lot encore à venir qui tient déjà le fichier principal (section « Fichiers permis » de sa fiche). « + X » = fichier qu'il faut lui ajouter, tenu par aucun lot à venir ou par un autre. `RhythmViewModel.kt` et `AppRoot.kt` sont des chaînes : un seul lot à la fois.
- « Ancien test contraire » : cherché par mots et par balises, pas prouvé en réparant. « aucun trouvé » ne promet donc rien de plus. « à garder vert » = il ne dit pas le contraire, mais une réparation trop large le casserait.
- Chemins : A/ = `app/src/main/java/com/pocketstudio/app/`, U/ = `ui-components/src/main/java/com/pocketstudio/ui/`, PM/ = `project-model/src/main/kotlin/com/pocketstudio/model/`, RVM = `A/rhythm/RhythmViewModel.kt`. Les lignes sont celles de la base.
- Tests : `C18tDoutesSonsTest` (Sons), `C18tDoutesEcransTest` (Écrans), `C18tDoutesMiseEnPageTest` (Page), `C18tDoutesSiegesTest` (Sièges), `C18tDoutesSieges2Test` (Sièges2), `C18tDoutesModelTest` (Modèle). Le nom commence par le numéro du défaut (`s02_…`, `v1_046_…`), sauf dans Modèle.

## 1. Confirmés (46)

### Soupçons (19)

| Id | Gravité | Phrase d'acceptation | Mesuré (rouge) | Fichiers à réparer | Déjà réparé ? | Ancien test contraire | Lot |
|---|---|---|---|---|---|---|---|
| S10 | **grave** | « Un kit trop gros pour la mémoire : l'appli me le dit et je peux continuer à travailler. » | Sons : le manque de mémoire n'est pas rattrapé, sur le banc l'appli reste occupée pour toujours ; sur un téléphone, à la lecture, l'erreur non rattrapée la fermerait. `importPack` (RVM 8590-8625) la rattrape déjà | RVM `loadKit` 7773, `loadPackKit` 8052-8090 | non | aucun trouvé | C18T-87 |
| S20 | **grave** | « J'importe des notes depuis la piste 2 : elles vont sur la piste 2, même si je change de piste pendant le choix du fichier. » | Sons : l'import va TOUJOURS sur la première piste, même sans changer de piste (la cause du tri était trop étroite) | RVM `importMidi` 12893, PM/`MidiFile.kt` `importInto` ~320, appels A/`ui/AppRoot.kt` 1589 et 3814, A/`midi/MidiScreen.kt` 160-172, A/`synth/TranscribeCard.kt` 74 | **oui, « tenté »**, C18T-21 (`800d62b9a`, puis `8e0c619ff`) : la piste est retenue au moment où on demande ; les deux tests sont verts sur la tête `8e0c619ff`, rejouée exprès (à `4378ee82c`, changer de piste pendant la lecture détournait encore les notes) | `MidiFileTest`, `ReplaceClipTest#aMidiImportReplacesTheSynthClip` : à garder verts (projet neuf, première piste) | C18T-21 (= AIL-01) ; garder les tests |
| S01 | gêne | « La ligne « Fait : … · Annuler » défait ce qu'elle dit, ou elle n'est plus là. » | Sons : après une autre modification, son « Annuler » défait l'autre | RVM `_done` / `undoDone` 3972-3979, A/`ui/AppRoot.kt` 2909, 4612-4624 | non | `Tour9DoneBarGoesTest`, `DoneBarTouchThroughTest` : à garder verts | C18T-54 |
| S02 | gêne | « Je change de kit : aucun pad ne garde la voix du kit d'avant. » | Sons : `putKit` ne vide jamais `padVoices` | RVM `putKit` 7931, `loadPackKit` 8052 | non | `L26KitKeepsOwnSoundsTest` : à garder vert (mes propres sons restent) | C18T-87 |
| S04 | gêne | « J'enregistre deux cases au micro coup sur coup : la seconde s'arrête quand je la touche. » | Sons : la seconde ne s'arrête plus | RVM `recordAudioCell` 5779-5808, `stopCellRecording` 5858 | **oui, « tenté »**, C18T-13 (`e92fe6e67`, `b4ae92abe`) : vert sur la pile | aucun trouvé | rien à faire ; garder le test |
| S06 | gêne | « Je joue une note dans une boucle pleine : aucune autre ne disparaît, ou l'appli me le dit. » | Sons : à 512 notes, une ancienne s'efface sans un mot | RVM `writeNoteOff` ~9698-9742, PM/`Notes.kt` 92, 269 | non | `Review3539ModelTest` : à garder vert | C18T-91 (avec rythme-39) + `Notes.kt` (C18T-88) |
| S11 | gêne | « J'importe un son pendant qu'un kit arrive : il est sur le pad, ou l'appli me dit d'attendre. » | Sons : le son est perdu sans un mot | RVM `importSample` 8484, `loadKit` 7773 | non | aucun trouvé | C18T-87 |
| S14 | gêne | « Je bouge la sensibilité : les coupes que j'ai posées à la main restent. » | Sons : elles s'effacent | RVM `setSliceSensitivity` 8724 | non | aucun trouvé | C18T-88 |
| S15 | gêne | « Je touche « Vider · Mesure 1 » : c'est la mesure 1 qui se vide, même si la musique avance. » | Écrans : « Mesure 1 » lue, mesure 2 vidée | A/`rhythm/RhythmScreen.kt` ~1285-1291 | non | `Tour9L4ClearBarTest#oneTouchEmptiesTheBarShownOnly` : à garder vert | C18T-65 |
| S16 | gêne | « Je fige une piste : elle est figée, ou l'appli me dit pourquoi non. » | Sons : rien n'est figé, rien n'est dit. Rare : il faut que les huit pistes audio se remplissent pendant le gel | RVM `freezeTrack` 11774-11834 | non | aucun trouvé | C18T-85 |
| S23 | gêne | « Un volume qui suit une courbe me le dit en mode simple, et « Tout à zéro » aussi. » | Écrans : aucun mot sur la courbe | A/`mixer/SimpleMix.kt`, RVM `resetMixLevels` 9040-9046, A/`ui/AppRoot.kt` ~5745-5792 | non | aucun trouvé | C18T-86 (avec rythme-297) + `SimpleMix.kt`, `AppRoot.kt` |
| S25 | gêne | « Pendant « Écoute des notes… », j'importe un fichier MIDI : l'écoute se voit toujours. » | Sons : la progression disparaît, l'écoute continue cachée | RVM `importMidi` ~12893, `_transcription` 8166-8200 | non | aucun trouvé | C18T-91 |
| S28 | gêne | « Dans tous les tons, la voix de l'assistant chante la tonique et sa quinte. » | Modèle : la quinte n'est juste qu'en Do (dnb, jump up, phonk) | PM/`StarterWizard.kt` `vocalNotes` ~1371-1393 | non | aucun trouvé | **lot neuf** (`StarterWizard.kt` n'est qu'à C18T-01, fini) ; à voir avec rythme-352 et 353 de C18T-59 |
| S08 | détail | « Dans « Tous les pads », une case au-delà de la boucle ne se touche pas. » | Écrans : la case 12 d'une boucle de 8 pas répond | A/`rhythm/RhythmScreen.kt` `AllPadsGrid` 1969-2051 (2043) | non, C18T-63 compris | `RvmAllPadsGridTest#aTapStillTogglesOneCell` : à garder vert | C18T-65 |
| S09 | détail | « Un kit qui ne s'ouvre pas me le dit avec des mots simples. » | Sons : le message technique brut s'affiche | RVM `loadKit` 7773, `loadPackKit` 8052-8090 | non | aucun trouvé | C18T-87 |
| S19 | détail | « Quand j'annule tout après une prise, il ne reste aucune note. » | Sons : seulement si la 128e partie est posée pendant la prise | RVM `finishPerformance` 6100, `writeLiveNote` 5975 | **à moitié** : la prise très courte est vert sur la pile (C18T-20 a repris ce code) ; morceau plein : toujours rouge, avec le message « Le morceau est plein… » | aucun trouvé | C18T-80 |
| S22 | détail | « Un son trop court pour être calé au tempo : l'appli me le dit. » | Sons : seul le journal le sait. Vraie bibliothèque de calage, 48 kHz, 124 BPM : 60 ms et moins impossible, 70 ms et plus bon | RVM 8349-8375, A/`rhythm/RhythmScreen.kt` 1751 | non | aucun trouvé | C18T-88 |
| S26 | détail | « J'importe un second fichier pendant que le premier se prépare : il est pris, ou l'appli me dit d'attendre. » | Sons : ignoré sans un mot | RVM `importTrackSound` 3190, `useAsTrackSound` 3035 | non | aucun trouvé | C18T-89 |
| S29 | détail | « La ligne des Notes et la case éclairée du pad sont sur ce que j'entends, même après une coupe ou pendant un fill. » | Écrans : case 2 allumée quand on entend la 0 ; ligne sur la mesure 1 quand on entend la 4 | A/`rhythm/RhythmScreen.kt` `padPlayStep` 785-793, A/`ui/AppRoot.kt` ~3661-3670 et 3756, A/`synth/PianoRoll.kt` 1602-1609 | non | `BenchEngineTest#theGridsHeadTurnsWithTheDrumsUnderALongMelody` : à garder vert | C18T-77 (avec rythme-455) + `PianoRoll.kt` (C18T-53) |

### Défauts V1 (27) : aucun lot fini n'en répare un seul

| Id | Gravité | Phrase d'acceptation | Mesuré (rouge) | Fichiers à réparer | Ancien test contraire | Lot |
|---|---|---|---|---|---|---|
| V1-023 | gêne | « Je touche « Je le fais » : la case à adoucir est marquée, je la vois tout de suite. » | Sièges2 `v1_023_theCellToSoftenIsMarked` : la case 15, demandée, est dessinée comme la 13, que personne ne demande (0 % d'écart ; témoin : 68 % pour une case à poser). L'anneau fait le tour de la grille entière. L'autre moitié du tri est écartée : le panneau se replie et la case est visible (`v1_023_theCellIsAboveTheFoldedPanel`, vert) | A/`tuto/TutoController.kt` 771-790 et 967, `TutoHints`, A/`rhythm/RhythmScreen.kt` 1160 (ne marque que les cases vides) | aucun trouvé | C18T-53 (zone tuto) + `RhythmScreen.kt` (C18T-65) |
| V1-030 | gêne | « Je choisis un son : « Fermer » reste où il est, « Annuler » est ailleurs. » | Sièges : les deux boutons au même endroit | A/`ui/AppRoot.kt` 4609-4627, A/`ui/DoneBar.kt` 88, A/`library/SoundShelfBrowser.kt` 345 | `Barre1DoneBarQuickTest` (`overTopBar`) : à garder vert | C18T-54 + `DoneBar.kt` |
| V1-041 | gêne | « Le morceau joue, j'écoute un son seul dans le Mix, je reviens : le morceau continue en entier, partie après partie. » | Le morceau jouait avant l'écoute seule. Sièges2 `v1_041_theSongPlaysWholeAfterOneSoundAlone` (le test à verdir) : au retour sur « Mon morceau », la boucle tourne toujours. `v1_041_playStartsTheSongAfterOneSoundAlone` : la première touche sur ▶ l'ARRÊTE, il en faut une seconde ; ce test accepte aussi le morceau déjà reparti au retour. Cause lue : quitter le Mix appelle `stopAlone` (A/`ui/AppRoot.kt` 2869), qui laisse la boucle parce que la musique jouait avant ; `toggleWholeSong` voit « ça joue » sans « ⟳ Partie » et arrête | RVM `toggleAlone` 10803, `stopAlone` 10843, `toggleWholeSong` 10644 | aucun trouvé. `docs/DECISIONS.md:1255` veut que la musique continue, `:379` parle de « ⟳ Partie », pas de ce chemin. `SelfLoopEndsAtStopTest`, `SongButtonFromStartTest` : à garder verts | C18T-83 : même réparation que C18-rythme-371 |
| V1-046 | gêne | « Téléphone couché, le champ du nom a sa hauteur normale. » | Sièges : 12 dp de haut | A/`session/SessionScreen.kt` 1541, A/`ui/TopBar.kt` 717-775, A/`ui/NameField.kt` | aucun trouvé | C18T-45 + `NameField.kt`, `TopBar.kt` (C18T-44) |
| V1-050 | gêne | « Rien de commencé : pas de « Continuer ». Sinon, je reprends mon morceau où j'en étais. » | Sièges : « Reprendre » rouvre l'assistant au début (la moitié « rien de commencé » n'est pas jouée) | A/`ui/AppRoot.kt` `startMissionsNow` 1999-2012, A/`onboarding/LaunchChoice.kt` 412-450, PM/`guide/GuideStart.kt` | `LaunchFlowTest#myFirstSongAsksTheModeFirst` : à garder vert (rien de commencé) | C18T-56 + `LaunchChoice.kt` (C18T-44), `GuideStart.kt` (C18T-67, fini) |
| V1-065 | gêne | « Guide ouvert, la page Partager défile jusqu'à son dernier bouton, où que je glisse. » | Sièges2 : le vide sous la page ne défile pas | A/`export/ShareSheet.kt` 760-783, `snapHeight` ~870 | `ShareSheetSnapTest#aWholeLineOfRowsIsCutBetweenItsRows` : à garder vert, le vide vient de cette règle | C18T-27 |
| V1-082 | gêne | « Je touche n'importe où sur le bouton orange du modèle : il télécharge et la fenêtre reste. » | Sièges2 : en bas à droite, « Plus tard » est posé dessus, invisible | U/`Windows.kt` 80, 226-250 (`ScaledAlertDialog`, 30 fichiers s'en servent), A/`remix/RemixScreen.kt` 755-776, `RemixFromHome.kt` 234 | `ScaledWindowsTest` : à garder vert | **lot neuf** pour `Windows.kt` (cause commune) ; C18T-33 si on ne répare que cette fenêtre |
| V1-088 | gêne | « Lettres à 200 % : je lis le nom de chaque onglet du bas. » | Sièges : 10,7 dp de haut au lieu de 48 | A/`ui/Spaces.kt` 183-204, 304-330 | `EcransRestesTabBarTest` : à garder vert | C18T-44 |
| V1-091 | gêne | « Je glisse n'importe où sur la page Partager : elle descend. » | Sièges2 : la moitié basse ne répond pas | A/`export/ShareSheet.kt` 710-765 | `ShareSheetSnapTest` : à garder vert | C18T-27 |
| V1-104 | gêne | « Après une recherche, retour me rend la liste ; le choix des sons reste ouvert. » | Sièges2 : tout le choix se ferme. Depuis un dossier, sans recherche, le retour est déjà bon (témoin) | A/`library/SoundShelfBrowser.kt` 380-414, 484 | aucun trouvé | C18T-54 |
| V1-110 | gêne | « Dans « Découper la chanson », je touche le tempo : son panneau s'ouvre tout de suite. » | Sièges : rien ne change à l'écran | A/`ui/UnderTopBar.kt` 75-130, A/`ui/AppRoot.kt` 2900, 3003, A/`remix/CutScreen.kt` 584 | aucun trouvé | C18T-49 + `UnderTopBar.kt` |
| V1-114 | gêne | « Je touche « Y aller » : « + B · Intro » se voit en entier au-dessus du tuto. » | Sièges : 14 px visibles sur 86 | A/`session/SessionScreen.kt` 655, A/`tuto/TutoPanel.kt` 820, A/`learn/Spotlight.kt` | aucun trouvé | C18T-53 + `Spotlight.kt` |
| V1-150 | détail | « En coréen, le nom du pad est en coréen, une seule fois. » | Sièges : nom latin dans le titre | A/`mixer/Console.kt` 551-565, A/`rhythm/KitAndPadSheets.kt` 249, A/`ui/AppRoot.kt` 790, 873, PM/`DefaultNames.kt` 62 | aucun trouvé | C18T-66 + `KitAndPadSheets.kt` (C18T-65), `Console.kt` (aucun lot à venir), `AppRoot.kt` |
| V1-169 | détail | « Dans Clavier, je ferme le panneau du son d'un pad : je reste dans Clavier. » | Sièges : je tombe dans Rythme | A/`ui/AppRoot.kt` 1125, 1155, 5338, A/`guide/GuidePanel.kt` 684 | aucun trouvé | C18T-43 |
| V1-181 | détail | « Le nom d'un son n'a qu'une paire de guillemets. » | Sièges : guillemets doublés (le nom est enregistré avec « … ») | PM/`PartySounds.kt` 41-48, PM/`LiveStarter.kt` 39, PM/`PadLive.kt` 244, A/`onboarding/WizardScreen.kt` 163-166 | `AutoTempoTest` cite « Go go go! » en commentaire seulement | **lot neuf** (`PadLive.kt` : C18T-26) |
| V1-182 | détail | « Chanson dépliée, je reconnais chaque haut-parleur. » | Sièges : 60 x 8 px | A/`session/TimelineScreen.kt` 1077-1165, A/`ui/MuteSolo.kt` | `MuteSoloEverywhereTest` : à garder vert | C18T-45 + `MuteSolo.kt` |
| V1-184 | détail | « Mon morceau commence par « Intro », « Intro 2 » vient après. » | Sièges : un Gabber commence par « Intro 2 » | PM/`PartIntents.kt` 146-155, PM/`StarterWizard.kt` | `PartIntentsTest` lignes 50 et 59 (les variations s'appellent « Intro 2 », « Intro 3 ») : à garder verts, c'est la première partie qui doit garder « Intro » | C18T-69 + `StarterWizard.kt` |
| V1-190 | détail | « Nom du pad sur deux lignes : « 4 mesures » dessous se lit en entier. » | Sièges2 : ligne rognée | A/`padlive/PadLiveScreen.kt` ~710, 892-899 | aucun trouvé | C18T-50 (C18T-31 tient le fichier, au travail) |
| V1-194 | détail | « Dans Structure, « 16 mes. » se lit en entier. » | Page : « 16 mes » sans sa fin | A/`session/SessionScreen.kt` 1143-1158 | `Tour9StructureLabelsTest` : à garder vert | C18T-45 |
| V1-195 | détail | « Je supprime un morceau : le message se lit jusqu'à « corbeille (30 jours) ». » | Page : coupé | A/`projects/ProjectsScreen.kt` 231-256 | `RepBarresProjectsTest` : à garder vert | C18T-24 ou C18T-34 |
| V1-201 | détail | « En allemand à 130 %, « Durchgänge » tient sur une ligne. » | Page : le mot se casse sur la page Partager ; entier dans « Versions » | A/`export/ShareSheet.kt` ~570-583 | aucun trouvé | C18T-27 |
| V1-211 | détail | « En grand texte, l'onglet « Mon morceau » garde un écart avec le bord. » | Page : collé au bord | A/`ui/Spaces.kt` 119 | aucun trouvé | C18T-44 |
| V1-216 | détail | « Je touche « Streaming » : les formats et « Partager » restent visibles. » | Sièges : téléphone couché, ils sortent de l'écran | A/`export/ShareSheet.kt` 740-960 | `ShareSheetSnapTest` : à garder vert | C18T-27 |
| V1-223 | détail | « « Parties différentes » s'écrit en mots entiers. » | Page : haché sur la page Partager ; entier dans « Versions » | A/`export/ShareSheet.kt` ~570-583 | aucun trouvé | C18T-27 |
| V1-225 | détail | « « Mettre dans mon projet » me dit combien de pistes vides il cache. » | Sièges2 : pas un mot. Cause corrigée : rien n'est effacé, `simpleTracks` les cache | A/`ui/AppRoot.kt` 5704-5730, RVM `useSong` ~6828-6900 | `RemixBornTracksTest#noEmptyTrackInAProjectBornFromARemix` exige qu'elles soient cachées : à garder vert, il ne manque que le message | C18T-54 |
| V1-228 | détail | « Une partie tourne en boucle : le temps affiché ne dépasse jamais la durée. » | Sièges2 : 40 s lues sur 2 s | A/`session/SessionScreen.kt` `SongClock` 813-853, A/`session/TimelineScreen.kt` 783, A/`ui/PlayStrip.kt` 101 | aucun trouvé | C18T-45 + `PlayStrip.kt` (C18T-44) |
| V1-235 | détail | « Je touche « Renommer » : le curseur est dans le champ et le clavier s'ouvre. » | Sièges : pas de curseur | A/`ui/AppSpaces.kt` 886-901, A/`ui/NameField.kt` 37-80 ; même oubli possible dans `PadModes` 123, `AudioTracksScreen` 478, `ProjectsScreen` 288 et 311, `TrackBar` 311, `NewProjectPage` 276 (lu, pas joué) | `F31RenameBackTest` : à garder vert | C18T-43 + `NameField.kt` |

## 2. Écartés (6), verts sur la base et sur la pile

| Id | Preuve (test vert) | Ce qui se passe vraiment |
|---|---|---|
| S12 | `s12_cuttingASoundThatCannotPlaySaysWhy` | « Découper » n'est pas dessiné tant que le son n'est pas prêt |
| V1-011 | `v1_011_theThumbBarKeepsItsButtons`, `…onTheSeatsPage` | ↶ ↷ et Partager restent entiers. Remarque : « Morceaux » est énorme à côté de « Annuler / Rétablir », tout petits |
| V1-042 | `v1_042_itsMiddleSaves`, `…itsBottomSaves` | Milieu et bas du bouton répondent |
| V1-049 | `v1_049_theSongGoesOnAfterTheSounds` | Le morceau continue. Seule l'écoute unique s'arrête au bout, c'est voulu (T12-71). Joué avec le choix des sons de Rythme, pas celui du Pad Live |
| V1-170 | `v1_170_slidingBackUpInTheListKeepsTheSheet` | La feuille reste ouverte. Tirer sa poignée la ferme, c'est voulu |
| V1-179 | `v1_179_aSoundChangedMovesTheGuideOn` | Le Guide avance quand le son d'une piste ajoutée change. Ne vaut PAS pour la première piste : c'est C18-rythme-414 (C18T-67), que ce vert ne ferme pas |

## 3. Non jouables (3)

| Id | Pourquoi |
|---|---|
| S13 | Il faut la vraie bibliothèque des banques SoundFont pendant un chargement ; absente des tests de l'appli sur cette machine (`releaseUnusedFonts`, RVM 7679) |
| S21 | La reconnaissance des notes ne tourne pas sur la machine. À la lecture, `transcribeJob` écrit bien sur la piste montrée à l'arrivée : le risque reste entier, à réparer avec S20 |
| S24 | Aucun geste n'y mène aujourd'hui : tous les instruments du dépôt sont en version 1 |

## 4. Après la première relecture (`34c93912a`)

Elle a trouvé un verdict faux : V1-023, écarté sur un test qui serait resté vert où que soit l'anneau. Le test qui compare la case à sa voisine est rouge : V1-023 passe en confirmé. V1-041 est maintenant joué jusqu'à ▶, une seule touche. Les phrases, lots et chemins qu'elle corrige sont repris dans les tableaux.

Son deuxième passage (`73017c485`) refusait encore la phrase de V1-041 : elle contredisait C18-rythme-371, du même lot. La phrase est refaite et le test accepte cette réparation-là.

## 5. Ce qui n'est pas vert, ce qui n'est pas vérifié

- Les 46 confirmés sont rouges ici : **cette branche ne se fusionne pas** (consigne de la fiche). Le lot qui répare copie la méthode et son témoin.
- `python3 scripts/ci/shards.py selftest` réclamera `C18tDoutesSiegesTest` et `C18tDoutesSieges2Test` dans KNOWN_SKIPS si on les copie tels quels. Pas ajoutés : fichier hors de ma liste.
- Rouges hérités de la base, pas de ce lot : `Tour8KeyboardBigFontTest#phone360At200`, `I18nCatalogTest#noTranslationIsLeftUnused` (7 clés orphelines).
- C18T-31 n'est pas dans la pile (au travail) : V1-190 y est à rejouer. C18T-21 n'avait pas encore publié sa relecture neuve au moment du rejeu ; seul `C18tDoutesSonsTest` a été rejoué sur sa dernière tête, les autres classes sur `4378ee82c`.
- Moitié « instruments GM » de S09, S10 et S11 non jouée (même raison que S13) : seuls les kits de pack et les fichiers importés le sont.
- La gravité des soupçons est la mienne : le tri n'en donnait pas. Celle des V1 est celle du tri.
