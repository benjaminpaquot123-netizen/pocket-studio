# C18T-40 : rapport (clavier débranché, appel, son 5.1, rapports de bug, deux titres)

Branche `eq/c18t-40`, posée sur les têtes finies de `eq/c18t-92` (25cac421) et `eq/c18t-13` (7f23caf3), fusionnées ici : dans `AudioEdits.kt`, les réparations des trois lots sont gardées. Intégration f63bece5 fusionnée aussi (`790fead7`). Code `b96f668b`.
La ligne « Après » de la fiche (C18T-33) a été remplacée par le message d'ouverture du chef : 33, 43 et 77 partent de cette tête.
État : treize points tentés, aucun bloqué. Un demi-point « déjà fait » (C18-fichiers-10, noms avec crochet ou virgule).

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| C18-notes-13 | clavier débranché, les notes s'arrêtent quand je lâche la touche. | tenté |
| C18-live-80 | Pendant un appel, la musique ne part pas par-dessus. | tenté |
| C18-moteur-34 | Quand j'importe un fichier 5.1, la voix reste au milieu. | tenté |
| C18-fichiers-10 | aucun morceau de nom de fichier n'apparaît dans un rapport public, quel que soit le nom ; la cause du plantage reste lisible. | tenté, avec des limites (plus bas) ; `aFileNameWithABracketOrACommaIsNeverPublic` était vert d'emblée |
| C18-fichiers-11 | un nouveau rapport ne parle que de ce que je signale, ou me laisse retirer le plantage. | tenté |
| C18-fichiers-29 | aucun morceau d'un nom de projet n'apparaît dans un rapport public. | tenté, sauf guillemets allemands ou anglais imbriqués |
| C18-notes-17 | clavier débranché, les notes sont justes. | tenté |
| C18-notes-18 | la touche lâchée s'arrête, apprentissage en cours ou non. | tenté |
| C18-langues-14 | À 130 %, je lis le nom entier de chaque clavier branché. | tenté |
| C18-langues-21 | En allemand, le titre ne se coupe qu'entre deux mots. | tenté |
| C18-moteur-33 | Si je ne touche pas au début, l'attaque reste intacte. | tenté |
| C18-fichiers-12 | le rapport ne cite que les fichiers qu'il contient et dit lequel manque. | tenté |
| C18-fichiers-13 | les mots tapés pendant la préparation partent avec le rapport ou restent dans le champ. | tenté |

## Rouge puis vert
- `8ce04a68` rouge (29 tests, 22 rouges), `a11cd7fa` vert.
- Après une première relecture neuve : `8b73f6af` rouge (2 tests), `12992f28` vert : des noms sans extension, avec virgule ou deux-points restaient publics.
- Après une deuxième : `ef30ebf8` rouge, `e8d774b9` vert : ma correction effaçait des causes et ne rendait pas la main sur une ligne de marques répétées. Le rouge de `aLongLineOfMarksIsReadAtOnce` est un blocage : passage coupé à 580 s, sans verdict JUnit.
- `b96f668b` : une exception pour les bibliothèques du système, ajoutée dans `e8d774b9`, est retirée (inutile dans l'appli, trois reculs). Les trois lignes d'exemple qu'elle servait sortent de `theCauseAfterAFileStaysReadable`, qui passe désormais aussi par `LogTail.redact`, comme dans l'appli.
- Un exemple d'adresse de `C18t40ReportTest` finit par `(v2).wav` au lieu de `(v2)` depuis le premier rouge : une adresse finie par « ) » laisse cette seule parenthèse après `<document>`.

## Choix
Les choix, limites et retours arrière sont dans `docs/decisions/c18t-40.md`.

## À savoir
- Rapport public, noms encore visibles en partie : « Nuit: Zoulou » sans cause derrière ; un nom qui contient un mot de cause ou une durée ; une extension suivie de « : » au milieu du nom ; une adresse `content://` avec de vrais espaces, sans extension ou avec « : » ; guillemets allemands ou anglais imbriqués.
- Rapport public, causes parfois perdues après un chemin : une cause inconnue sans « : », ou suivie d'une cause connue ou d'une durée ; la fin d'une ligne sur une bibliothèque du système. Les lignes de la bibliothèque de l'appli (`/data/app/`) restent entières.
- Appel : le moteur part juste avant le service qui demande le son, un très court bout de musique peut passer. Non essayé sur un téléphone.
- Pads appris : si l'apprentissage finit avant qu'on lâche, un relâcher part quand même, comme avant le lot. Aucun test ne couvre ce cas.
- Pendant « Prendre une capture » d'un rapport de plantage, rouvrir la fiche par « Signaler un bug » au lieu de la pastille retire le plantage (suite de la décision C18-fichiers-11).
- Son 5.1 : ordre des canaux d'Android ; celui d'un Ogg ou d'un Opus n'a pas été vérifié.
- Aucun ancien test n'exigeait un comportement remplacé : ceux des fichiers touchés sont restés verts.
- Écrans regardés en entier : lecture en arrière-plan (allemand à 100, 115 et 130 %, français à 130 %), MIDI (français à 130 %), fiche de rapport après un plantage (français à 100 %). Aucune capture commitée.

## Non pris (hors liste)
- Prévenir à l'écran que la lecture s'arrête à cause d'un appel : `AppRoot.kt`.
- Garder sous la main le plantage d'un rapport fermé sans envoi : `AppRoot.kt` l'oublie dès « Envoyer ».
- Pédale tenue, « Apprendre » un bouton, câble débranché : le relâcher est appris comme bouton (neuf au débranchement ; un vrai relâcher faisait déjà pareil). Remède dans `RhythmViewModel.midiControl`.
- Clés orphelines : aucune de ce lot, aucun texte de catalogue écrit.

## Vérifications sur `b96f668b`
- Tests du lot et anciens tests des fichiers touchés, avec `ScreenshotTest` et `BugReportScreenshotTest` : 293 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh` : 48 classes, 754 tests, 0 rouge ; seule la ligne « langues » est rouge, par l'hérité `I18nCatalogTest#noTranslationIsLeftUnused` (les 7 clés d'autres lots : 5 dans `home.json`, 1 dans `record.json`, 1 dans `ultra1_export.json`).
- `scripts/bench/selftest.sh` : vert, 391 verts, 0 rouge, 168 sautés.
- `:project-model:test` en entier non joué : aucun catalogue écrit.

## Tests
tests: *C18t40*, com.pocketstudio.app.report.*, com.pocketstudio.app.midi.*, *AppLogTest, *PadLiveMidiTest, *LiveMidiJourneyTest, *C18t13LivePadsTest
fichiers: app/src/main/java/com/pocketstudio/app/audio/AudioDecoder.kt, app/src/main/java/com/pocketstudio/app/audio/AudioEdits.kt, app/src/main/java/com/pocketstudio/app/midi/MidiScreen.kt, app/src/main/java/com/pocketstudio/app/midi/MidiViewModel.kt, app/src/main/java/com/pocketstudio/app/playback/BackgroundScreen.kt, app/src/main/java/com/pocketstudio/app/playback/PlaybackService.kt, app/src/main/java/com/pocketstudio/app/report/BugReportSheet.kt, app/src/main/java/com/pocketstudio/app/report/BugReportViewModel.kt, app/src/main/java/com/pocketstudio/app/report/LogTail.kt, app/src/test/java/com/pocketstudio/app/C18t40CallTest.kt, app/src/test/java/com/pocketstudio/app/C18t40KeyboardTest.kt, app/src/test/java/com/pocketstudio/app/C18t40ReportTest.kt, app/src/test/java/com/pocketstudio/app/C18t40SoundTest.kt, app/src/test/java/com/pocketstudio/app/C18t40WordsTest.kt
chemin: Clavier branché, câble retiré pédale enfoncée | test: C18t40KeyboardTest#unpluggingWithThePedalDownLetsThePedalUp
chemin: Clavier branché, câble retiré molette poussée | test: C18t40KeyboardTest#unpluggingWithTheWheelPushedPutsTheKeysInTune
chemin: Clavier branché, « Apprendre mes pads » avec une touche tenue | test: C18t40KeyboardTest#aKeyLetGoWhileLearningPadsEndsItsNote
chemin: Pad Live, pad du clavier tenu puis câble retiré | test: C18t40KeyboardTest#aHeldPadIsLetGoWhileLearningAndWhenUnplugged
chemin: Lecture lancée pendant un appel | test: C18t40CallTest#playDuringACallDoesNotPlayOverIt
chemin: Import d'un son 5.1 | test: C18t40SoundTest#theVoiceOfAFiveOneFileStaysInTheMiddle
chemin: Import des autres sons à plusieurs canaux | test: C18t40SoundTest#everySurroundShapeKeepsItsSides
chemin: Couper un son sans toucher au début | test: C18t40SoundTest#keepingTheStartOfASoundKeepsItsAttack
chemin: Page MIDI, français à 130 % | test: C18t40WordsTest#thePluggedKeyboardKeepsItsName_frenchLargeText
chemin: Page lecture en arrière-plan, allemand | test: C18t40WordsTest#theNotificationTitleIsNotSplit_german
chemin: Page lecture en arrière-plan, toutes les langues, 100, 115 et 130 % | test: C18t40WordsTest#theTitlesOfThePlaybackPageAreWholeEverywhere
chemin: Rapport public, nom de fichier de toute forme | test: C18t40ReportTest#noFileNameOfAnyShapeIsPublic
chemin: Rapport public, cause après un fichier | test: C18t40ReportTest#theCauseAfterAFileStaysReadable
chemin: Rapport public, adresse d'un document | test: C18t40ReportTest#aDocumentAddressWithABracketIsNeverPublic
chemin: Rapport public, nom de projet avec guillemets | test: C18t40ReportTest#aNameWithQuotesOfItsOwnIsNeverPublic
chemin: Fiche « Signaler un problème » après un plantage fermé | test: C18t40ReportTest#anOrdinaryReportDoesNotCarryTheCrashOfAReportClosed
chemin: Fiche « Signaler un problème », croix « Retirer » | test: C18t40ReportTest#theCrashCanBeTakenOutOfTheReport
chemin: Rapport partagé, projet impossible à joindre | test: C18t40ReportTest#aProjectFileThatCouldNotBeMadeIsNotAnnounced
chemin: Fiche « Signaler un problème », mots tapés pendant la préparation | test: C18t40ReportTest#wordsTypedWhileTheReportIsPreparedAreNotLost
corrige: C18-notes-13 | gravité: moyen
corrige: C18-live-80 | gravité: moyen
corrige: C18-moteur-34 | gravité: moyen
corrige: C18-fichiers-10 | gravité: moyen
corrige: C18-fichiers-11 | gravité: moyen
corrige: C18-fichiers-29 | gravité: moyen
corrige: C18-notes-17 | gravité: mineur
corrige: C18-notes-18 | gravité: mineur
corrige: C18-langues-14 | gravité: mineur
corrige: C18-langues-21 | gravité: mineur
corrige: C18-moteur-33 | gravité: mineur
corrige: C18-fichiers-12 | gravité: mineur
corrige: C18-fichiers-13 | gravité: mineur
