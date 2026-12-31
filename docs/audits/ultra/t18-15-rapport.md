# T18-15 : rapport (page Remix et atelier)

Branche `eq/t18-15`, partie de dd0573e048, plus `eq/c18t-57b` (085988e96f, fusionnée par 5274d6617a : 66 fichiers hors docs, absents de dd0573e048). Le lot entre donc avec `eq/c18t-57b` ou après elle. L'intégration y est aussi fusionnée (3ad4c51050) ; elle n'a apporté que des textes.
État : neuf points tentés, un « déjà fait ». « Tenté » : rien n'a été vu sur un téléphone.

## Phrases d'acceptation et état
| Point | Ce que l'utilisateur voit | État |
|---|---|---|
| V2-042 | Après « Annuler », si la chanson joue encore, sa carte montre « Arrêter ». | tenté ; rejoué : la carte de la chanson restait sur « Écouter », le panneau du morceau disait juste |
| V2-051 | Je touche « → Live » : un message visible près du bouton dit sur quel pad le son est parti. | tenté |
| V2-058 | Je choisis un pad : ceux que mon rythme joue sont marqués, et un message dit quel son est remplacé. | tenté |
| V2-008 | Les pads à choisir dans l'atelier se voient en entier. | tenté |
| V2-092 | Quand j'envoie une chanson, je peux choisir « Nouveau morceau ». | tenté |
| V2-060 | En très grands caractères, je glisse vers le haut : la page défile jusqu'aux derniers réglages. | déjà fait : deux tests verts d'emblée (écran haut et écran court, à 200 %, doigt posé partout sur la page) |
| V2-124 | Un bout qui sert dans un autre morceau dit le nom de ce morceau. | tenté ; trois limites plus bas |
| V2-048 | L'aide dit qu'on reste appuyé sur un bout pour le déplacer. | tenté ; le geste marchait déjà, seule l'aide manquait |
| C18-remix-189 | La tonalité n'est annoncée que si on l'a prise. | tenté |
| C18-notes-20 | Un bouton MIDI déjà pris par l'appli peut être appris. | tenté ; une fois appris, il agit |

## Points laissés
- V2-124, bibliothèque (`ui/AppRootLibrary.kt` vers 139, lot T18-17) : un bout posé depuis la bibliothèque dans le Live ou sur une piste est rangé sans morceau, donc sans nom affiché. À ajouter là : `.inSong(rhythmVm.stemBoard.openSong())` sur les deux `PieceUse`.
- V2-124, page « Découper la chanson » (`remix/CutScreen.kt` vers 1174, lot T18-11) : ses endroits s'affichent encore sans nom de morceau. À mettre là : `usesSaid(actions.router()?.openSong())`.
- V2-124 : le même endroit (« Pad 5 ») utilisé dans deux morceaux ne garde que le dernier. Un autre morceau renommé garde son ancien nom jusqu'à la pose suivante.

## À savoir
- V2-092 : le choix et le bouton sont prouvés sur la feuille ; la création elle-même (`makeSongWith`) reprend le chemin de l'accueil et n'a pas de test à elle dans l'appli entière.
- V2-042, limite (détail) : quand le morceau joue, la carte montre « Arrêter », mais son horloge ne tourne pas et ses interrupteurs ne s'allument pas (TalkBack peut dire « À l'arrêt ») : ils ne suivent que l'écoute seule.
- C18-notes-20 : prouvé sur la fonction que l'appli appelle (`controllerMoved`), avec un faux récepteur, pas avec un clavier MIDI branché. La pédale apprise n'a pas de test. La molette ou la pédale apprise fait les deux : elle joue toujours les notes, et règle ce qu'on lui a appris.
- V2-051, limite (gêne) : un double envoi rapide, pour « → Live » comme pour « → Pad ». Toucher une autre piste pendant l'envoi de la première (moins d'une seconde) n'envoie rien, mais la réponse de la première s'affiche sous la seconde. Pour l'éviter, la page doit savoir qu'un envoi est en cours : à passer depuis `ui/AppRootTabRemix.kt` (lot T18-11).
- V2-051 : un envoi refusé (16 pads pris, passage trop long, chanson illisible) fait partir la carte du son précédent ; ce son reste sur son pad.
- C18-notes-20 : l'ancien réglage quitté n'est pas annoncé, et il revient avec « Annuler » : le bouton appris n'agit alors plus. De même dans un autre morceau qui utilise ce bouton : l'ancien réglage de ce morceau y gagne. Si la pédale est apprise en la relâchant pendant une prise, la prise n'entend pas ce relâchement (rare).
- Mots anciens de l'atelier en japonais et en chinois dans `atelier.json`, `restes.json` et `textes.json` : hors de ce lot.
- V2-051 : le bandeau du haut (« … est sur le pad live 3. ») reste ; la même phrase est maintenant aussi près du bouton.
- Rouge puis vert : 6552290d0b puis 2cc497629f (atelier), be78acfddf puis 88af8f7793 (page Remix, feuille d'envoi, MIDI), 5b27aa6f9f puis 503fbd672d (retouches après la relecture neuve), f90f923ff6 puis b1d634a3db (chanson en cours de lecture). Le test du commit 075adf5429 bouclait à cause de son montage : c'est f90f923ff6 qui prouve ce rouge.
- Captures regardées en entier : réponse sous « → Live » et sous « → Pad », carte avec « Arrêter », choix du pad marqué, feuille d'envoi avec chaque choix.

## Contrôles
- Tests de l'appli sur b1d634a3db : paquet remix entier et tests d'envoi, 1 211 tests, 0 rouge. Sur 503fbd672d, avec les tests des potards et des langues : 2 336 tests, 0 rouge.
- `:project-model:test` en entier, avant les retouches (seules deux phrases, ja et zh-CN, ont changé depuis) : 3 003 tests, 0 rouge.
- Garde transverse sur b1d634a3db : verte, 48 classes, 757 tests, 0 rouge.
- Self-test du banc sur b1d634a3db : vert, 401 verts, 0 rouge, 168 sautés.
- Relecture neuve, trois passages sur le code et un sur les textes : 0 bloquant, 0 grave (`t18-15-relecture.md`).
- Pré-vol (`pre-vol.sh t18 15`, depuis l'intégration) : les refus qui restent (décisions d'autres lots, fichiers hors liste, `engine/`) viennent des lots sur lesquels celui-ci est empilé (base dd0573e048 et fusion de `eq/c18t-57b`), pas encore entrés ; aucun commit propre au lot n'a touché ces fichiers. « gêne » de la fiche s'écrit « moyen » dans les lignes « corrige: » (mot du portail).
- Pas joué : `:app:testDebugUnitTest` en entier (c'est la CI du paquet), le téléphone, un vrai clavier MIDI.

tests: *T1815*
fichiers: app/src/main/java/com/pocketstudio/app/help/ScreenHelp.kt, app/src/main/java/com/pocketstudio/app/remix/PadPick.kt, app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt, app/src/main/java/com/pocketstudio/app/remix/SongImportSheet.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt, app/src/main/java/com/pocketstudio/app/remix/WorkshopDock.kt, app/src/main/java/com/pocketstudio/app/remix/WorkshopPieceSheet.kt, app/src/main/java/com/pocketstudio/app/remix/WorkshopScreen.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemToLive.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemToPad.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootMidi.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootRemix.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootRemixOpen.kt, project-model/src/main/kotlin/com/pocketstudio/model/CutShelf.kt, project-model/src/main/resources/i18n/ar/t18_15.json, project-model/src/main/resources/i18n/de/t18_15.json, project-model/src/main/resources/i18n/en/t18_15.json, project-model/src/main/resources/i18n/es/t18_15.json, project-model/src/main/resources/i18n/hi/t18_15.json, project-model/src/main/resources/i18n/id/t18_15.json, project-model/src/main/resources/i18n/it/t18_15.json, project-model/src/main/resources/i18n/ja/t18_15.json, project-model/src/main/resources/i18n/ko/t18_15.json, project-model/src/main/resources/i18n/nl/t18_15.json, project-model/src/main/resources/i18n/pl/t18_15.json, project-model/src/main/resources/i18n/pt-BR/t18_15.json, project-model/src/main/resources/i18n/tr/t18_15.json, project-model/src/main/resources/i18n/zh-CN/t18_15.json, app/src/test/java/com/pocketstudio/app/remix/T1815ImportTest.kt, app/src/test/java/com/pocketstudio/app/remix/T1815MidiLearnTest.kt, app/src/test/java/com/pocketstudio/app/remix/T1815RemixTest.kt, app/src/test/java/com/pocketstudio/app/remix/T1815StemToLiveTest.kt, app/src/test/java/com/pocketstudio/app/remix/T1815WorkshopTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/T1815PieceSongTest.kt
chemin: Remix, chanson du morceau qui joue, sa carte | test: T1815RemixTest#theSongPlayingInTheProjectIsStoppedFromItsCard
chemin: Remix, « → Live », message sous la piste | test: T1815RemixTest#aTrackSentToTheLiveIsAnsweredBesideItsButton
chemin: Remix, « → Live », pad nommé par l'appli | test: T1815StemToLiveTest#aTrackSentToTheLiveIsSaidOnTheRemixPage
chemin: Remix, « → Live », puis « Annuler » | test: T1815StemToLiveTest#onceUndoneThePageNoLongerSaysIt
chemin: Remix, « → Pad », son remplacé | test: T1815RemixTest#theSoundReplacedIsSaidBesideTheButton
chemin: « Sur quel pad ? », pads du rythme | test: T1815RemixTest#thePadsMyBeatPlaysAreMarkedInTheChoice
chemin: Remix en très grands caractères | test: T1815RemixTest#inVeryLargeTypeThePageScrollsToItsLastSettings
chemin: Remix en très grands caractères, écran court | test: T1815RemixTest#inVeryLargeTypeAShortPageScrollsToItsLastSettingsToo
chemin: Envoyer une chanson, « Nouveau morceau » | test: T1815ImportTest#aSongSentCanGoIntoANewSong
chemin: Envoyer une chanson depuis l'accueil | test: T1815ImportTest#fromTheHomeScreenNothingChanges
chemin: Envoyer une chanson sans prendre sa tonalité | test: T1815ImportTest#aKeyNotTakenIsNotSaid
chemin: Remix, « → Pad » annulé après un « → Live » | test: T1815RemixTest#anAnswerStaysUnderItsOwnTrack
chemin: Remix, « → Live », les 16 pads pris | test: T1815StemToLiveTest#withEveryPadTakenTheAnswerBeforeLeaves
chemin: Remix, « → Live » pendant la lecture de la chanson | test: T1815StemToLiveTest#whileTheSongIsReadTheAnswerBeforeLeaves
chemin: Apprendre la molette du clavier MIDI | test: T1815MidiLearnTest#theWheelLearntAsAFaderThenMovesTheVolume
chemin: Apprendre un bouton MIDI que le morceau utilise | test: T1815MidiLearnTest#aKnobTheSongUsesLearntAsAFaderLeavesItsOldSetting
chemin: Potards, « Apprendre » avec un bouton déjà pris | test: T1815MidiLearnTest#theKnobsOwnLearnButtonHearsAUsedControlToo
chemin: Atelier, choisir un pad | test: T1815WorkshopTest#thePadsToChooseAreWholeOnTheReferencePhone
chemin: Atelier, bout posé dans un autre morceau | test: T1815WorkshopTest#insideTheAppAPiecePutInAnotherSongSaysItsNameToo
chemin: Atelier, rester appuyé sur un bout | test: T1815WorkshopTest#aHeldPieceLiftsBeforeTheFingerMovesAndTheHelpSaysItCanBeCarried
corrige: V2-042 | gravité: moyen
corrige: V2-051 | gravité: moyen
corrige: V2-058 | gravité: moyen
corrige: V2-008 | gravité: moyen
corrige: V2-092 | gravité: moyen
corrige: V2-124 | gravité: moyen
corrige: V2-048 | gravité: moyen
corrige: C18-remix-189 | gravité: moyen
corrige: C18-notes-20 | gravité: moyen
ne corrige pas: V2-060 : déjà fait, deux tests verts d'emblée
