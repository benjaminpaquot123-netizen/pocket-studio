# P-47 : rapport (Live, prises et cellules)
Branche `eq/p-47`, base `f794d8c7cee4c54b0adc46b648ef40fe3ca6e0a1`. Dernier code : `475d176501347a34a729a552a6a36f13ff6ae7d5`.
État : 14 points ; 11 tentés, dont 3 partiels ; 2 déjà faits ; 1 non pris.

tests: P47CaseMicroTest, P47CelluleAttendueTest, P47CelluleLanceeTest, P47DecompteRalentiTest, P47DeuxTouchesTest, P47EffetsTest, P47EnvoiUnPasTest, P47LettreVideTest, P47PartieSeuleTest, P47PoseDeuxSonsTest, P47ReglagesTest, P47VieilleCaseTest
fichiers: app/src/main/java/com/pocketstudio/app/live/LiveFx.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveCells.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveGrid.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRecordAudio.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRemixPush.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStage.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemToLive.kt, project-model/src/main/kotlin/com/pocketstudio/model/LiveCells.kt, project-model/src/main/kotlin/com/pocketstudio/model/PlayedMemory.kt, app/src/test/java/com/pocketstudio/app/LiveGesturesTest.kt, app/src/test/java/com/pocketstudio/app/LiveScreenTest.kt, app/src/test/java/com/pocketstudio/app/P47CaseMicroTest.kt, app/src/test/java/com/pocketstudio/app/P47EffetsTest.kt, app/src/test/java/com/pocketstudio/app/P47PartieSeuleTest.kt, app/src/test/java/com/pocketstudio/app/P47ReglagesTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t17LiveTest.kt, app/src/test/java/com/pocketstudio/app/remix/P47DeuxTouchesTest.kt, app/src/test/java/com/pocketstudio/app/remix/P47EnvoiUnPasTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P47CelluleAttendueTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P47CelluleLanceeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P47DecompteRalentiTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P47LettreVideTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P47PoseDeuxSonsTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P47VieilleCaseTest.kt, project-model/src/main/resources/i18n/ar/p_47.json, project-model/src/main/resources/i18n/de/p_47.json, project-model/src/main/resources/i18n/en/p_47.json, project-model/src/main/resources/i18n/es/p_47.json, project-model/src/main/resources/i18n/hi/p_47.json, project-model/src/main/resources/i18n/id/p_47.json, project-model/src/main/resources/i18n/it/p_47.json, project-model/src/main/resources/i18n/ja/p_47.json, project-model/src/main/resources/i18n/ko/p_47.json, project-model/src/main/resources/i18n/nl/p_47.json, project-model/src/main/resources/i18n/pl/p_47.json, project-model/src/main/resources/i18n/pt-BR/p_47.json, project-model/src/main/resources/i18n/tr/p_47.json, project-model/src/main/resources/i18n/zh-CN/p_47.json, project-model/src/test/kotlin/com/pocketstudio/model/P47LoopBarsTest.kt

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| S-67-1 | « Je chante dans une case puis j'attends avant de finir : le début chanté reste. » | partiel : au-delà de 5 min de prise, le début part ; et au haut-parleur, si le micro reprend la musique, elle compte comme du son |
| S-05-1 | « Je pose une prise de 3 ou 5 mesures dans une brique : elle tourne sur sa vraie longueur, sans mesure vide ni coupée. » | tenté |
| S-13-3 | « Une prise se pose dans la brique pendant qu'un autre son s'y cale : chacun va sur sa piste. » | tenté |
| S-80-3 | « Une cellule lancée à la main se cale comme les autres, même si la partie joue déjà sa scène. » | déjà fait, preuve : `P47CelluleLanceeTest#aCellLaunchedByHandIsWrittenFromItsOwnStart`, vert d'emblée (place écrite, moteur simulé) |
| S-88-4 | « J'annule ou je change la base au moment où une cellule 303 démarre : je n'entends pas l'ancienne ligne, ni ses notes transposées. » | non pris : la cause est dans `RvmAcid.kt`, hors de la fiche |
| S-13-4 | « Je ralentis le tempo pendant le décompte d'une longue prise de voix : elle ne s'arrête pas trop tôt. » | tenté |
| S-17-2 | « Je fais défiler les effets du Live en partant d'un bouton : l'effet ne s'allume pas, et un effet verrouillé reste comme il était. » | tenté (« Répéter » compris) |
| S-51-4 | « Je touche le titre au-dessus d'une puce d'effet : rien n'est choisi par erreur. » | tenté |
| C18-live-114 | « Je lance une lettre sans brique : l'appli dit qu'elle est vide. » | partiel : à l'écran, oui ; le pad d'un contrôleur MIDI ne dit encore rien |
| S-19-1 | « Je joue une partie seule, puis j'entre dans une autre partie : la chanson du Remix reste calée sur ce que j'entends. » | tenté |
| S-80-2 | « Deux touches du contrôleur donnent la même note : dans une case du Live et dans « Garder », chacune s'écrit juste. » | partiel : notes des instruments, oui ; cellule 303 et prise Live, non |
| C18-remix-96 | « Un seul ↶ défait tout l'envoi : le son et la grille agrandie. » | tenté |
| S-88-5 | « Je choisis une autre partie puis je modifie une cellule en attente : la partie démarre avec son propre contenu. » | déjà fait, preuve : `P47CelluleAttendueTest#aCellChangedOnceAnotherPartIsChosenLeavesThatPartAsItIs`, vert d'emblée |
| S-03-1 | « J'ouvre une vieille case Remix en 3/4 : l'anneau et la durée d'enregistrement suivent ce que j'entends. » | tenté |

corrige: S-67-1 | gravité: moyen
corrige: S-05-1 | gravité: mineur
corrige: S-13-3 | gravité: mineur
corrige: S-13-4 | gravité: mineur
corrige: S-17-2 | gravité: mineur
corrige: S-51-4 | gravité: mineur
corrige: C18-live-114 | gravité: mineur
corrige: S-19-1 | gravité: mineur
corrige: S-80-2 | gravité: mineur
corrige: C18-remix-96 | gravité: mineur
corrige: S-03-1 | gravité: mineur

## Chemins
chemin: Live, case au micro, silence avant d'arrêter | test: P47CaseMicroTest#whatWasSungFirstIsKept
chemin: Live, deux sons posés en même temps dans une brique | test: P47PoseDeuxSonsTest#aSoundPlacedWhileAnotherLandsInItsCellSaysWhereItWent
chemin: Audio, tempo ralenti pendant le décompte | test: P47DecompteRalentiTest#aTempoSlowedInTheCountInLeavesTheTakeItsBars
chemin: Live, Effets, défilement parti d'un effet | test: P47EffetsTest#aScrollFromAnEffectOfATrackDoesNotTurnItOn
chemin: Live, Effets, défilement parti de « Répéter » | test: P47EffetsTest#aScrollFromTheRepeatDoesNotTurnItOn
chemin: Live, Effets, toucher très court sur une page qui défile | test: P47EffetsTest#aQuickTouchOnAScrollingPageIsHeardAMoment
chemin: Live, « Répéter », second doigt juste après un toucher court | test: P47EffetsTest#aFingerRightAfterAQuickTouchStillRepeats
chemin: Audio, prise qui va jusqu'au bout de ses mesures | test: P47DecompteRalentiTest#theLastBarIsRecordedToItsEnd
chemin: Live, Effets, titre d'un réglage touché | test: P47ReglagesTest#aTouchOnASettingsTitleChoosesNothing
chemin: Live, lettre sans brique | test: P47LettreVideTest#aLetterWithoutAPartSaysItIsEmpty
chemin: Morceau, partie seule puis une autre, chanson du Remix | test: P47PartieSeuleTest#theSongStartsOnItsPlaceWhenAPartHeardAloneGoesIntoTheSong
chemin: Live, case enregistrée, deux touches d'une même note | test: P47DeuxTouchesTest#inACellBeingRecordedEachKeyIsWritten
chemin: Live, case enregistrée au clavier MIDI, même note deux fois | test: P47DeuxTouchesTest#inACellBeingRecordedTwoMidiKeysAreWritten
chemin: « Garder », même note deux fois sous la pédale | test: P47DeuxTouchesTest#underThePedalBothKeysEndWithIt
chemin: Remix, « → Live » puis ↶ | test: P47EnvoiUnPasTest#oneUndoTakesBackTheSoundAndTheBiggerGrid
chemin: Remix, vieille case en 3/4 | test: P47VieilleCaseTest#aCellCutInThreeTurnsOnSixBeats

Prouvé par un test du modèle (`project-model/src/test`), donc hors de la liste des chemins : Live, prise de 3 ou 5 mesures posée dans une brique, `P47LoopBarsTest#aTakeOfWholeBarsKeepsItsLength`.

## Rouge puis vert
- `d0f4e15169` rouge: S-67-1 what is sung first in a cell stays when the take waits (P47CaseMicroTest#whatWasSungFirstIsKept)
- `b949d5e360` rouge: S-05-1 a take of three or five bars keeps its length in a part (P47LoopBarsTest#aTakeOfWholeBarsKeepsItsLength)
- `765cc84af5` rouge: S-13-3 a sound placed while another lands in its cell says where it went (P47PoseDeuxSonsTest#aSoundPlacedWhileAnotherLandsInItsCellSaysWhereItWent)
- `ca35e78efb` rouge: S-13-4 a tempo slowed in the count-in leaves the take its bars (P47DecompteRalentiTest#aTempoSlowedInTheCountInLeavesTheTakeItsBars)
- `9fdbda6c0e` rouge: S-17-2 a scroll that starts on an effect turns nothing on and lets no lock go (P47EffetsTest#aScrollFromAnEffectOfATrackDoesNotTurnItOn)
- `98fabb24c9` rouge: S-51-4 a touch on a settings title chooses nothing (P47ReglagesTest#aTouchOnASettingsTitleChoosesNothing)
- `d34ad332c3` rouge: C18-live-114 a letter without a part says it is empty (P47LettreVideTest#aLetterWithoutAPartSaysItIsEmpty)
- `c8791e4fd2` rouge: S-19-1 a part heard alone that goes into the song leaves the remix on its place (P47PartieSeuleTest#theSongStartsOnItsPlaceWhenAPartHeardAloneGoesIntoTheSong)
- `e74201b2c7` rouge: S-80-2 two keys of the same note are both written (P47DeuxTouchesTest#inACellBeingRecordedEachKeyIsWritten)
- `f3fe06fc8a` rouge: C18-remix-96 one undo takes back the sound sent and the bigger grid (P47EnvoiUnPasTest#oneUndoTakesBackTheSoundAndTheBiggerGrid)
- `44cd142944` rouge: S-03-1 an old cell cut in three turns on its own beats (P47VieilleCaseTest#aCellCutInThreeTurnsOnSixBeats)
- `e7ca42cf71` test: already right, a cell launched by hand (S-80-3) and a part chosen over a waiting cell (S-88-5)
- `91a4fd2b5f` vert: S-67-1 what is sung first in a cell stays when the take waits (P47CaseMicroTest#whatWasSungFirstIsKept)
- `dfda28c578` vert: S-05-1 a take of three or five bars keeps its length in a part (P47LoopBarsTest#aTakeOfWholeBarsKeepsItsLength)
- `d658873604` vert: S-13-3 a sound placed while another lands in its cell says where it went (P47PoseDeuxSonsTest#aSoundPlacedWhileAnotherLandsInItsCellSaysWhereItWent)
- `d4b13a3982` vert: S-13-4 a tempo slowed in the count-in leaves the take its bars (P47DecompteRalentiTest#aTempoSlowedInTheCountInLeavesTheTakeItsBars)
- `fc26f5e48c` vert: S-17-2 a scroll that starts on an effect turns nothing on and lets no lock go (P47EffetsTest#aScrollFromAnEffectOfATrackDoesNotTurnItOn)
- `296c928816` vert: S-51-4 a touch on a settings title chooses nothing (P47ReglagesTest#aTouchOnASettingsTitleChoosesNothing)
- `39cd1410ef` vert: C18-live-114 a letter without a part says it is empty (P47LettreVideTest#aLetterWithoutAPartSaysItIsEmpty)
- `5c40131cf1` vert: S-19-1 a part heard alone that goes into the song leaves the remix on its place (P47PartieSeuleTest#theSongStartsOnItsPlaceWhenAPartHeardAloneGoesIntoTheSong)
- `173116d363` vert: S-80-2 two keys of the same note are both written (P47DeuxTouchesTest#inACellBeingRecordedEachKeyIsWritten)
- `51b77469ee` vert: C18-remix-96 one undo takes back the sound sent and the bigger grid (P47EnvoiUnPasTest#oneUndoTakesBackTheSoundAndTheBiggerGrid)
- `06078cec37` vert: S-03-1 an old cell cut in three turns on its own beats (P47VieilleCaseTest#aCellCutInThreeTurnsOnSixBeats)
- `c0e703c3af` vert: S-13-3 a sound placed while another lands in its cell says where it went (P47PoseDeuxSonsTest#aSoundPlacedWhileAnotherLandsInItsCellSaysWhereItWent)
- `230fc4206e` docs: what loopBars keeps, in its own words (S-05-1)
- `be675aef14` rouge: S-80-2 two MIDI keys of the same note, or two under the pedal, are both written (P47DeuxTouchesTest#inACellBeingRecordedTwoMidiKeysAreWritten)
- `a52f7a351f` rouge: S-17-2 a scroll from the repeat pads does not turn the repeat on (P47EffetsTest#aScrollFromTheRepeatDoesNotTurnItOn)
- `63c7333090` rouge: S-03-1 an old cell in four is left as it was (P47VieilleCaseTest#aCellCutInFourIsLeftAsItWas)
- `79840fde0b` vert: S-80-2 two MIDI keys of the same note, or two under the pedal, are both written (P47DeuxTouchesTest#inACellBeingRecordedTwoMidiKeysAreWritten)
- `959f514a30` vert: S-17-2 a scroll from the repeat pads does not turn the repeat on (P47EffetsTest#aScrollFromTheRepeatDoesNotTurnItOn)
- `250dee936b` vert: S-03-1 an old cell in four is left as it was (P47VieilleCaseTest#aCellCutInFourIsLeftAsItWas)
- `154b61a52b` test: P-47 helpers, a sandbox of its own, and the press that waits on a page that scrolls (S-17-2)
- `6eed00c814` docs: P-47 decisions
- `cb43761353` docs: red seen for the fifteen greens of P-47

Preuves des rouges : `docs/audits/ultra/rouges-constates/<sha du vert>/`, une par vert (18), chacun rejoué sur son parent.
S-13-3 a deux « vert » du même sujet : une ligne de la correction manquait au premier (`d658873604`), le second (`c0e703c3af`) la porte. Un amend est interdit.

- `47b3cb7941` docs: P-47 decisions, the repeat, the MIDI keys and what is left
- `90d3ae4a67` docs: P-47 report
- `9a918c0bec` rouge: S-13-4 a take that fills its bars keeps the end of the last one (P47DecompteRalentiTest#theLastBarIsRecordedToItsEnd)
- `0c3d1ac243` rouge: S-17-2 a quick touch on a page that scrolls is heard a moment (P47EffetsTest#aQuickTouchOnAScrollingPageIsHeardAMoment)
- `54b9169c85` vert: S-13-4 a take that fills its bars keeps the end of the last one (P47DecompteRalentiTest#theLastBarIsRecordedToItsEnd)
- `8de3382504` vert: S-17-2 a quick touch on a page that scrolls is heard a moment (P47EffetsTest#aQuickTouchOnAScrollingPageIsHeardAMoment)
- `a84c447638` rouge: S-17-2 a finger right after a quick touch still repeats (P47EffetsTest#aFingerRightAfterAQuickTouchStillRepeats)
- `475d176501` vert: S-17-2 a finger right after a quick touch still repeats (P47EffetsTest#aFingerRightAfterAQuickTouchStillRepeats)
- `c87afa2dcc` docs: red seen for the last three greens of P-47
- `616f390fbf` docs: P-47 decisions, the end of a take and the quick touch

## Anciens tests changés
`LiveGesturesTest` et `LiveScreenTest` (le hachoir d'une piste, touché puis lâché aussitôt) : l'horloge avance de 100 ms avant la comparaison ; les listes attendues n'ont pas changé. Même phrase S-17-2 que ci-dessous.
`C18t17LiveTest` : le doigt reste 100 ms avant que le test regarde l'effet. La phrase qui le remplace : S-17-2, « Je fais défiler les effets du Live en partant d'un bouton : l'effet ne s'allume pas ».

## Points laissés, avec la ligne voulue
- **S-88-4, non pris** (`RvmAcid.kt`, hors de la fiche). Entre le départ de la cellule dans le moteur et le moment où l'appli l'apprend, il y a environ 30 ms. Ligne voulue au début de `pushAcid` (`RvmAcid.kt:125`), et de même avant le `setAcidRoot` de `shiftAcidRootBody` : `if (!pushingPart && !NativeEngine.isCapturing && _transport.value.playing) drainLaunches()`. Deuxième moitié, même fichier : `sendHeardLine` sort quand la scène n'existe plus, mais `setAcidRoot` part quand même.
- **S-67-1, prise de plus de 5 min** : le micro de la case (`RhythmViewModel.kt:3514`, interdit) retient les 5 dernières minutes. Ligne voulue : s'arrêter et le dire à 5 min.
- **S-67-1, au haut-parleur** : si le micro reprend la musique à plus de 0,02, elle compte comme du son et la fin de la prise est gardée au lieu du début. Au casque, rien à craindre. Réglage : `lastSoundOf`.
- **S-80-2, cellule 303 et prise Live** (`RvmLiveNotes.kt:73-80`, hors de la fiche) : `acidKeyOn`, `acidKeyOff` et `liveKeysHeld` ne comptent qu'une touche par note. Voulu : une entrée par touche, comme `PlayedMemory`.
- **C18-live-114, contrôleur MIDI** (`midi/AutoKnobsVm.kt`, vers la ligne 355, hors de la fiche) : `if (a.row !in p.allScenes.indices) return null` se tait. Ligne voulue : appeler `launchRow(a.row)`, qui le dit.

## À savoir
- S-17-2 : sur une page du Live qui défile, un effet s'allume 90 ms après le doigt. Sur une page qui tient à l'écran, tout de suite, comme avant.
- S-17-2 : un toucher de moins de 90 ms sur une page qui défile s'entend 90 ms.
- S-17-2 : un doigt resté plus de 90 ms sur un effet avant de défiler l'allume jusqu'au défilement ; sur « Répéter », la répétition part et la page ne défile pas, comme avant le lot.
- S-17-2, « Répéter » : si un second doigt se pose avant que le premier soit levé, seul le premier compte, comme avant le lot.
- S-67-1 : le micro d'une case laissé ouvert 5 min garde environ 57,6 Mo en mémoire, et environ 115 Mo au moment d'arrêter.
- S-13-4 : le micro s'ouvre pour la prise la plus longue, soit environ 57 Mo réservés pendant la prise. La prise finit d'elle-même dans la seconde qui suit sa dernière mesure, comme avant le lot. Un premier état du lot coupait jusqu'à une seconde de la dernière mesure : trouvé à la relecture, corrigé (`54b9169c85`).
- S-80-2 : si un lâcher se perd, les notes suivantes de même hauteur ont la durée de leur voisine.
- S-03-1 : une case sans tempo connu (`bpm` à 0) reste lue à quatre temps.

## Captures regardées en entier (jamais commitées)
Live en 400 × 640, panneau Effets : page « Appui » (filtre DJ), rangée des pistes, page « Répéter » avec 1/4 tenu (allumé, seul), réglages des effets ouverts. Rien ne bouge dans la mise en page : le lot ne change que ce que fait le doigt.
Pas capturé : le message d'une lettre sans brique. Il passe par l'avis habituel de l'appli ; son texte est prouvé par `P47LettreVideTest`. Le pad Live n'est pas touché : `CaptureMatrix*` n'a pas été joué en plus de la garde.

## Vérifications de fin
Sur le code de `475d176501347a34a729a552a6a36f13ff6ae7d5` (après lui, des textes seulement), sauf `:project-model:test`, joué sur `154b61a52b` : aucun fichier de ce module n'a changé depuis.
- `--tests '*P47*'` et les anciens tests des fichiers touchés (P55, P57, P14, P10, P08, P34, P37, P39, LiveFx, LiveGestures, LiveScreen, Played et les autres) : 1548 tests, 1 rouge, connu de la base : `C18t85GelTest#control_theInstrumentTakesOverFromItsFrozenSoundWhenThePartLoops`.
- `:project-model:test` en entier : 2703 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh` : VERT, 48 classes, 757 tests.
- `scripts/bench/selftest.sh` : vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés.
- `scripts/ci/shards.py` `policy` et `selftest` : joués.

Ce qui n'est pas vert : ce seul rouge de la base, S-88-4 (non pris) et les trois partiels ci-dessus. Aucun essai sur un vrai téléphone.
