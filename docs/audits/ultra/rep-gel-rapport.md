# REP-GEL : rapport (l'instrument gelé, puis les restes de P-44, P-47, P-55, P-58)
Branche `eq/rep-gel`, base `731fa005c24812084d938644a1f0c4355fca087d`. Dernier code : `c5892b5848aa64a44b82c5d36214bc0d2862794c`.
État : 18 défauts ; 17 tentés ; 1 non pris (S-mix-2) ; aucun « déjà fait ».

tests: RepGelAcidTest, RepGelBeatTest, RepGelChordsSaidTest, RepGelChordsTriedTest, RepGelFrozenTest, RepGelHomeTest, RepGelKeptDryTest, RepGelKitTest, RepGelLayerNameTest, RepGelLetterTest, RepGelPadWordsTest, RepGelPadsSaidTest, RepGelPadsTabTest, RepGelTickedSoundTest, RepGelTwinKeysTest
fichiers: app/src/main/java/com/pocketstudio/app/library/LibraryScreen.kt, app/src/main/java/com/pocketstudio/app/library/SoundLibraryViewModel.kt, app/src/main/java/com/pocketstudio/app/midi/AutoKnobsVm.kt, app/src/main/java/com/pocketstudio/app/onboarding/LaunchChoice.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt, app/src/main/java/com/pocketstudio/app/remix/WorkshopScreen.kt, app/src/main/java/com/pocketstudio/app/rhythm/KitAndPadSheets.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAcid.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmChordTrial.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmKeptSounds.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmListenChoice.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveNotes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPerformancePads.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlayedPart.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStartRecording.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootHome.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootLibrary.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootProjects.kt, app/src/main/java/com/pocketstudio/app/ui/PlayStrip.kt, app/src/main/java/com/pocketstudio/app/ui/UnderTopBar.kt, app/src/test/java/com/pocketstudio/app/C18t55PadNamesTest.kt, app/src/test/java/com/pocketstudio/app/C18tN9NamesTest.kt, app/src/test/java/com/pocketstudio/app/RepGelLayerNameTest.kt, app/src/test/java/com/pocketstudio/app/RepT17SonsNamesTest.kt, app/src/test/java/com/pocketstudio/app/human/BenchPlayThenTabsTest.kt, app/src/test/java/com/pocketstudio/app/live/RepGelPadsTabTest.kt, app/src/test/java/com/pocketstudio/app/midi/RepGelLetterTest.kt, app/src/test/java/com/pocketstudio/app/onboarding/RepGelHomeTest.kt, app/src/test/java/com/pocketstudio/app/padlive/RepGelPadsSaidTest.kt, app/src/test/java/com/pocketstudio/app/remix/BusyPadAsksTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t03EnvoisTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t42AnnulerTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t42NomDuPadTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18tN12CopiesTest.kt, app/src/test/java/com/pocketstudio/app/remix/RepGelPadWordsTest.kt, app/src/test/java/com/pocketstudio/app/remix/StemBoardRouterTest.kt, app/src/test/java/com/pocketstudio/app/remix/StemBoardVmTest.kt, app/src/test/java/com/pocketstudio/app/remix/T1815WorkshopTest.kt, app/src/test/java/com/pocketstudio/app/remix/WhereUsedBadgeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepGelAcidTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepGelChordsSaidTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepGelChordsTriedTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepGelFrozenTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepGelKeptDryTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepGelKitTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepGelTwinKeysTest.kt, app/src/test/java/com/pocketstudio/app/ui/RepGelBeatTest.kt, app/src/test/java/com/pocketstudio/app/ui/RepGelTickedSoundTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/AudioTracks.kt, project-model/src/main/kotlin/com/pocketstudio/model/ChordTrack.kt, project-model/src/main/kotlin/com/pocketstudio/model/LivePads.kt, project-model/src/main/kotlin/com/pocketstudio/model/Project.kt, project-model/src/main/kotlin/com/pocketstudio/model/ProjectCatalog.kt, project-model/src/main/resources/i18n/ar/c18t_15.json, project-model/src/main/resources/i18n/ar/p_55.json, project-model/src/main/resources/i18n/de/c18t_15.json, project-model/src/main/resources/i18n/de/p_55.json, project-model/src/main/resources/i18n/en/c18t_15.json, project-model/src/main/resources/i18n/es/c18t_15.json, project-model/src/main/resources/i18n/es/p_55.json, project-model/src/main/resources/i18n/hi/c18t_15.json, project-model/src/main/resources/i18n/id/c18t_15.json, project-model/src/main/resources/i18n/it/c18t_15.json, project-model/src/main/resources/i18n/ja/c18t_15.json, project-model/src/main/resources/i18n/ko/c18t_15.json, project-model/src/main/resources/i18n/nl/c18t_15.json, project-model/src/main/resources/i18n/nl/p_55.json, project-model/src/main/resources/i18n/pl/c18t_15.json, project-model/src/main/resources/i18n/pt-BR/c18t_15.json, project-model/src/main/resources/i18n/tr/c18t_15.json, project-model/src/main/resources/i18n/zh-CN/c18t_15.json, project-model/src/test/kotlin/com/pocketstudio/model/C18tN8NamesTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/RepGelCopiesTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/RepGelImportTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/RepGelKitNamesTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/RepGelSecondBassTest.kt
Tests du modèle, à part : `RepGelCopiesTest`, `RepGelSecondBassTest`, `RepGelImportTest`, `RepGelKitNamesTest`.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| REP-GEL-1 | « Le morceau joue, un instrument est gelé, je touche un seul temps de la batterie : la partie boucle et l'instrument gelé s'entend toujours. » | tenté |
| S-n9-2 | « Le nom de mon kit se lit en entier sur sa puce et sur ses pads (pads live, pistes audio, couches) ; un ancien kit de plus de 23 lettres reste coché dans « Kit ▾ ». » | tenté |
| S-live-1 | « L'onglet des pads du morceau se lit en entier dans toutes les langues (`RepMotsWholeWordsTest#liveFont`). » | tenté |
| S-55-3 | « Les messages sur un pad du Live me disent sa page et son numéro (« pad B3 »), jamais « pad 19 » seul. » | tenté dans les fichiers de la fiche ; d'autres endroits restent, point laissé 2 |
| S-88-4 | « J'annule ou je change la base au moment où une cellule 303 démarre : je n'entends pas l'ancienne ligne, ni ses notes transposées. » | tenté |
| S-59-1 | « Je change les accords : un crash ou un roulement partagé par deux parties suit dans les deux. » | tenté |
| S-59-2 | « Je décoche puis recoche une partie de l'assistant : ma « Basse 2 » en tierces ou à l'octave, et une mesure que j'ai changée à la main, restent comme je les ai laissées. » | tenté |
| S-59-3 | « Quand je change de style ou d'accords avec l'assistant, la 303, la mélodie, la 808 et la basse faites à la main suivent les accords, ou l'appli dit qu'elle n'y touche pas. » | tenté : l'appli dit lesquelles elle laisse |
| S-81-6 | « Quand un message est déjà affiché, l'appli me dit quand même sur quelle piste sont mes pads live. » | tenté |
| S-n4-3 | « Un son manquant que seule une version gardée nomme est signalé comme les autres. » | tenté : aussi à l'import |
| S-n9-4 | « Mon fichier « Low tom » ne coche pas la tuile « Tom grave » de l'appli. » | tenté : aussi dans la bibliothèque |
| C18-live-114 | « Je lance une lettre sans brique : l'appli dit qu'elle est vide. » | tenté : aussi au contrôleur MIDI |
| S-80-2 | « Deux touches du contrôleur donnent la même note : dans une case du Live et dans « Garder », chacune s'écrit juste. » | tenté |
| S-mix-2 | « « Tu recevras… » nomme aussi les fichiers de réverbe et d'écho. » | non pris : la cause est dans `MixerScreen.kt` et `RvmReturnStems.kt`, hors de la fiche (point laissé 1) |
| S-89-3 | « Le bouton pour regarder un ancien son avec ses effets dit ce qu'il fait, pas « Déjà dans tes favoris ». » | tenté |
| S-t17sons-3 | « Un ancien morceau ouvert en anglais montre les noms de ses pads en anglais. » | tenté à la source : le nom est gardé en français et traduit à l'écran |
| S-n7-5 | « Je déplace la lecture au milieu d'une mesure : la barre du haut dit aussi le temps. » | tenté : « mes. 3.3/8 » pendant la lecture |
| S-accueil-2 | « Après Pad Live, j'ouvre un morceau puis l'accueil : il s'ouvre en haut ; au retour de Pad Live, il est où je l'avais laissé. » | tenté |

corrige: REP-GEL-1 | gravité: grave | rejeu impossible : défaut lu dans le code, jamais joué par un siège, donc aucun parcours à rejouer ; preuve par RepGelFrozenTest rouge (789e1f7dd2) puis vert (b3c1119302)
corrige: S-n9-2 | gravité: mineur
corrige: S-live-1 | gravité: mineur
corrige: S-55-3 | gravité: mineur
corrige: S-88-4 | gravité: mineur
corrige: S-59-1 | gravité: mineur
corrige: S-59-2 | gravité: mineur
corrige: S-59-3 | gravité: mineur
corrige: S-81-6 | gravité: mineur
corrige: S-n4-3 | gravité: mineur
corrige: S-n9-4 | gravité: mineur
corrige: C18-live-114 | gravité: mineur
corrige: S-80-2 | gravité: mineur
corrige: S-89-3 | gravité: mineur
corrige: S-t17sons-3 | gravité: mineur
corrige: S-n7-5 | gravité: mineur
corrige: S-accueil-2 | gravité: mineur

## Chemins
chemin: batterie, morceau en lecture | test: RepGelFrozenTest#oneHitTouchedLeavesTheFrozenInstrumentHeard
chemin: Rythme, « Kit ▾ » | test: RepGelKitTest#aKitOfALongNamePutBeforeStaysTicked
chemin: Live, onglets | test: RepGelPadsTabTest#theTabOfTheSongsPadsIsWholeInEveryLanguage
chemin: atelier de découpe, envoi sur un pad | test: RepGelPadWordsTest#aPieceSentToAPadSaysItsPageAndItsNumber
chemin: Live, cellule 303 | test: RepGelAcidTest#undoneAsACellStartsLeavesItsOwnLine
chemin: assistant, accords | test: RepGelChordsSaidTest#theLinesMadeByHandAreNamed
chemin: pads live à l'écran | test: RepGelPadsSaidTest#theTrackOfMyPadsIsSaidAfterTheWordsOnScreen
chemin: bibliothèque de sons | test: RepGelTickedSoundTest#myFileNamedLikeTheTranslationTicksNoTile
chemin: contrôleur MIDI, lettres | test: RepGelLetterTest#aLetterWithoutAPartSaysItIsEmpty
chemin: prise Live au contrôleur | test: RepGelTwinKeysTest#inTheLivesTakeEachKeyIsWritten
chemin: favoris | test: RepGelKeptDryTest#anOldSoundIsSaidKeptWithoutEffects
chemin: assistant de sons, doubler | test: RepGelLayerNameTest#theDoubledSoundsNameIsKeptInFrenchWhateverTheLanguage
chemin: barre du haut | test: RepGelBeatTest#movedToTheMiddleOfABarTheTopSaysTheBeatToo
chemin: accueil | test: RepGelHomeTest#aSongOpenedAfterPadLiveLeavesTheHomeAtItsTop

## Rouge puis vert
- `789e1f7dd2` rouge: the frozen instrument is heard when one hit makes the part loop (REP-GEL-1, RepGelFrozenTest#oneHitTouchedLeavesTheFrozenInstrumentHeard)
- `b3c1119302` vert: the frozen instrument is heard when one hit makes the part loop (REP-GEL-1, RepGelFrozenTest#oneHitTouchedLeavesTheFrozenInstrumentHeard)
- `80753239ea` rouge: a long kit name put before stays ticked in the kit sheet (S-n9-2, RepGelKitTest#aKitOfALongNamePutBeforeStaysTicked)
- `a560c88665` rouge: the Live's pads tab is whole in every language (S-live-1, RepGelPadsTabTest#theTabOfTheSongsPadsIsWholeInEveryLanguage)
- `bedb572c44` rouge: the Live's pads tab is whole in every language (S-live-1, RepGelPadsTabTest#theTabOfTheSongsPadsIsWholeInEveryLanguage)
- `14bb6d7823` vert: the Live's pads tab is whole in every language (S-live-1, RepGelPadsTabTest#theTabOfTheSongsPadsIsWholeInEveryLanguage)
- `88acfc6f9d` vert: a long kit name put before stays ticked in the kit sheet (S-n9-2, RepGelKitTest#aKitOfALongNamePutBeforeStaysTicked)
- `591699cc48` rouge: a Live pad is said by its page and number everywhere (S-55-3, RepGelPadWordsTest#aPieceSentToAPadSaysItsPageAndItsNumber)
- `c43bfa2683` rouge: a Live pad is said by its page and number everywhere (S-55-3, RepGelPadWordsTest#aPieceSentToAPadSaysItsPageAndItsNumber)
- `294391375a` vert: a Live pad is said by its page and number everywhere (S-55-3, RepGelPadWordsTest#aPieceSentToAPadSaysItsPageAndItsNumber)
- `9ff5c5aec9` rouge: the 303 line that starts keeps its notes and its base (S-88-4, RepGelAcidTest#theBaseMovedAsACellStartsLeavesItsOwnLine)
- `aa7e91ebdc` rouge: the 303 line that starts keeps its notes and its base (S-88-4, RepGelAcidTest#theBaseMovedAsACellStartsLeavesItsOwnLine)
- `51c7e9006c` rouge: a part undone as its 303 cell starts keeps its notes, and its last ones their height (S-88-4, RepGelAcidTest#undoneAsACellStartsLeavesItsOwnLine)
- `6ae0b2e65c` vert: a part undone as its 303 cell starts keeps its notes, and its last ones their height (S-88-4, RepGelAcidTest#undoneAsACellStartsLeavesItsOwnLine)
- `9c40bbd7b9` rouge: a crash or a fill shared by two parts follows the chords of both (S-59-1, RepGelCopiesTest#aCrashSharedByTwoPartsFollowsInBoth)
- `a2c931aef4` vert: a crash or a fill shared by two parts follows the chords of both (S-59-1, RepGelCopiesTest#aCrashSharedByTwoPartsFollowsInBoth)
- `c38513143c` rouge: a second bass made by hand stays as it was left when it is unticked, then ticked again (S-59-2, RepGelSecondBassTest#aSecondBassInThirdsStaysInThirds)
- `75471c3a1d` vert: a second bass made by hand stays as it was left when it is unticked, then ticked again (S-59-2, RepGelSecondBassTest#aSecondBassInThirdsStaysInThirds)
- `2cff9193b6` rouge: new chords say which lines made by hand they leave as they are (S-59-3, RepGelChordsSaidTest#theLinesMadeByHandAreNamed)
- `1b7df69c9d` rouge: new chords say which lines made by hand they leave as they are (S-59-3, RepGelChordsSaidTest#theLinesMadeByHandAreNamed)
- `95e4dae5c7` vert: new chords say which lines made by hand they leave as they are (S-59-3, RepGelChordsSaidTest#theLinesMadeByHandAreNamed)
- `136de6084c` rouge: S-81-6: the track of my live pads is said after the words on screen (RepGelPadsSaidTest#theTrackOfMyPadsIsSaidAfterTheWordsOnScreen)
- `d6e49fd203` vert: S-81-6: the track of my live pads is said after the words on screen (RepGelPadsSaidTest#theTrackOfMyPadsIsSaidAfterTheWordsOnScreen)
- `62c16057bd` rouge: S-n4-3: a sound only a kept version names is counted missing in a song brought in (RepGelImportTest#aSoundOnlyAKeptVersionNamesIsCounted)
- `04ff39a572` rouge: S-n9-2: a kit's name is whole on live pads, audio takes and layers (RepGelKitNamesTest#aKitsNameIsWholeOnALivePad)
- `d4eac507a6` rouge: S-n9-2: a kit's name is whole on live pads, audio takes and layers (RepGelKitNamesTest#aKitsNameIsWholeOnALivePad)
- `10256881d4` vert: S-n4-3: a sound only a kept version names is counted missing in a song brought in (RepGelImportTest#aSoundOnlyAKeptVersionNamesIsCounted)
- `01c212f7c7` vert: S-n9-2: a kit's name is whole on live pads, audio takes and layers (RepGelKitNamesTest#aKitsNameIsWholeOnALivePad)
- `434c4b2a1d` rouge: C18-live-114, a controller's pad on a letter without a part says it is empty (RepGelLetterTest#aLetterWithoutAPartSaysItIsEmpty)
- `1e8fbe820d` vert: C18-live-114, a controller's pad on a letter without a part says it is empty (RepGelLetterTest#aLetterWithoutAPartSaysItIsEmpty)
- `62effdadce` rouge: S-89-3, an old favourite kept again without effects is said so (RepGelKeptDryTest#anOldSoundIsSaidKeptWithoutEffects)
- `08be540367` vert: S-89-3, an old favourite kept again without effects is said so (RepGelKeptDryTest#anOldSoundIsSaidKeptWithoutEffects)
- `97ea20f22f` rouge: S-t17sons-3, the assistant's doubled sound keeps its French name (RepGelLayerNameTest#theDoubledSoundsNameIsKeptInFrenchWhateverTheLanguage)
- `dad9e8d237` vert: S-t17sons-3, the assistant's doubled sound keeps its French name (RepGelLayerNameTest#theDoubledSoundsNameIsKeptInFrenchWhateverTheLanguage)
- `708421675d` rouge: S-n9-4, my file named like a translation ticks no tile of the library (RepGelTickedSoundTest#myFileNamedLikeTheTranslationTicksNoTile)
- `d8ca21f668` rouge: S-n9-4, my file named like a translation ticks no tile of the library (RepGelTickedSoundTest#myFileNamedLikeTheTranslationTicksNoTile)
- `0c346a3111` vert: S-n9-4, my file named like a translation ticks no tile of the library (RepGelTickedSoundTest#myFileNamedLikeTheTranslationTicksNoTile)
- `8f3791f811` rouge: S-80-2, two keys of the same note are each written in the Live's take and the 303's cell (RepGelTwinKeysTest#inTheLivesTakeEachKeyIsWritten)
- `42864a8d4e` vert: S-80-2, two keys of the same note are each written in the Live's take and the 303's cell (RepGelTwinKeysTest#inTheLivesTakeEachKeyIsWritten)
- `7c62973fdf` rouge: Je déplace la lecture au milieu d'une mesure, la barre du haut dit aussi le temps (S-n7-5, RepGelBeatTest#movedToTheMiddleOfABarTheTopSaysTheBeatToo)
- `04dbbd2679` rouge: Je déplace la lecture au milieu d'une mesure, la barre du haut dit aussi le temps (S-n7-5, RepGelBeatTest#movedToTheMiddleOfABarTheTopSaysTheBeatToo)
- `d0be96e0fd` rouge: Je déplace la lecture au milieu d'une mesure, la barre du haut dit aussi le temps (S-n7-5, RepGelBeatTest#movedToTheMiddleOfABarTheTopSaysTheBeatToo)
- `28ef308ebc` vert: Je déplace la lecture au milieu d'une mesure, la barre du haut dit aussi le temps (S-n7-5, RepGelBeatTest#movedToTheMiddleOfABarTheTopSaysTheBeatToo)
- `a76db5be1b` rouge: a song opened after Pad Live leaves the home at its top (S-accueil-2, RepGelHomeTest#aSongOpenedAfterPadLiveLeavesTheHomeAtItsTop)
- `91bc7a9a4e` vert: a song opened after Pad Live leaves the home at its top (S-accueil-2, RepGelHomeTest#aSongOpenedAfterPadLiveLeavesTheHomeAtItsTop)
- `51fe5fe4ef` rouge: the song opened again under the home moves nothing (S-accueil-2, RepGelHomeTest#theSongOfBeforeOpenedAgainUnderTheHomeMovesNothing)
- `b6885ede6f` rouge: the song opened again under the home moves nothing (S-accueil-2, RepGelHomeTest#theSongOfBeforeOpenedAgainUnderTheHomeMovesNothing)
- `c1670d5b8c` rouge: the song opened again under the home moves nothing (S-accueil-2, RepGelHomeTest#theSongOfBeforeOpenedAgainUnderTheHomeMovesNothing)
- `17b9c7c322` rouge: the song opened again under the home moves nothing (S-accueil-2, RepGelHomeTest#theSongOfBeforeOpenedAgainUnderTheHomeMovesNothing)
- `bdd068b918` vert: the song opened again under the home moves nothing (S-accueil-2, RepGelHomeTest#theSongOfBeforeOpenedAgainUnderTheHomeMovesNothing)

### Rouges refaits
Plusieurs sujets ont plus d'un commit rouge ; seul le dernier compte, et c'est lui qui est rejoué dans `rouges-constates/`.
- S-live-1 (`a560c88665`) : le premier ne compilait pas.
- S-55-3, S-59-3, S-n9-2, S-n9-4, S-n7-5 : la mise en scène du premier test était fausse (morceau trop court, tuile introuvable, horloge immobile) ; il échouait pour une autre raison.
- S-88-4 : `9ff5c5aec9` et `aa7e91ebdc` portent un autre sujet. Le test attendait à tort la vieille base ; il est devenu un contrôle.
- S-accueil-2, deuxième paire, trouvée par la première relecture neuve (voir plus bas) : `51fe5fe4ef` était vert d'emblée, `b6885ede6f` et `c1670d5b8c` rouges par la faute du test (la liste d'attente rouvrait déjà le morceau). `17b9c7c322` est le bon.
- S-n4-3 : la preuve déposée d'abord était celle d'un autre test ; `5b9a617ebe` l'a remplacée par un vrai rejeu sur le parent du vert.

## Ce que la première relecture neuve a trouvé (sur `902d6d13aa`)
Un grave, dû à ce lot : au retour de Pad Live, l'accueil s'affichait au bon endroit puis sautait en haut dès que le morceau d'avant se rouvrait dessous. Corrigé (`bdd068b918`). Quatre mineurs, corrigés dans `e00d4f6a13` : la phrase des accords en allemand et en néerlandais, l'arabe de l'onglet (« باد الأغنية » ; le pluriel déborde de sa place), un commentaire, un test qui ne regardait que les deux premiers pas.

## Anciens tests changés
- S-55-3, « pad live 5 » devient « pad A5 » : `StemBoardRouterTest`, `StemBoardVmTest`, `BusyPadAsksTest`, `C18t42AnnulerTest`, `C18tN12CopiesTest`, `C18t03EnvoisTest`, `WhereUsedBadgeTest`, `T1815WorkshopTest`, `C18t42NomDuPadTest`, `C18t55PadNamesTest`.
- S-n7-5, « mesure 2.3/176 » : `BenchPlayThenTabsTest#theBarCounterGoesOnWhileTheSongPlays` (test du banc), la lecture seule.
- S-n9-2, 60 lettres au lieu de 40 : `C18tN8NamesTest`. S-t17sons-3, nom gardé en français : `RepT17SonsNamesTest#theLayersPadIsNamedInTheLanguage`. S-n9-4, la tuile se coche par le son et non par son nom traduit : `C18tN9NamesTest#theKitSoundOnAPadIsMarkedInTheLibrary`.

## Points laissés, avec la ligne voulue
1. **S-mix-2, non pris** : `StemExports.kt` seul ne suffit pas. `MixerScreen.kt` l. 1084 ajoute déjà les fichiers de retour ; les mettre aussi dans `StemPlan.made` les nommerait deux fois. Voulu : `feedsReturn` en `internal` dans `RvmReturnStems.kt`, un champ `returns` dans `StemPlan` rempli par `feedsReturn(0)` et `feedsReturn(1)`, et `it + plan.returns` dans `MixerScreen.kt` l. 1084. Seul cas encore faux : un envoi qui n'existe que sur une couche. « Qui joue où » est déjà fait par P-55.
2. **S-55-3, autres endroits** : `AppRootLivePage.kt` l. 88, `AppRootPadLive.kt` l. 58, 60 et 73, `RvmPlaceOnLivePad.kt` l. 54, `RvmStemToLive.kt` l. 38 et 51, `AutoKnobsVm.kt` l. 375 (« Pad live %d », que la fiche ne visait pas) ; et, trouvés par la deuxième relecture, `PadLiveRoute.kt` l. 286 (« le pad live %d »), `RvmPlaceOnLive.kt` l. 28 et 36, `RvmPlaceOnLivePad.kt` l. 41 (« Pose du son sur le pad live %d… »). Les tests `C18t57bSaidTest` (l. 95, 108, 117) et `T1818ClavierTest` (l. 338) attendent encore l'ancien texte et changent avec eux. Voulu : le nom du pad (« A5 ») à la place de `pad + 1`. La recette `app/src/benTest/java/com/pocketstudio/bentest/RecetteReprise.kt` l. 63 cite encore « pad live 1 » : voulu « pad A1 ».
3. **Trois traductions mortes, dues à ce lot** (elles rougissent `I18nCatalogTest#noTranslationIsLeftUnused`). Voulu : les retirer des 14 langues, dans des fichiers interdits à ce lot. `board.json` : « Mis à jour : pad live %d. » ; `c18t_03.json` : « Le pad live %1$d : il tient maintenant « %2$s », il n'est pas remplacé. » ; `c18t_55.json` : « Pad %d du Live ».
4. **REP-GEL-1, même défaut probable ailleurs, lu et pas écouté** : `NativeEngine.leaveSong()` est aussi appelé directement dans `RvmPerformance.kt` l. 249, `RvmLiveLaunch.kt` l. 55 et `RvmAlone.kt` l. 175. Voulu, après chacun : `Freeze.frozenIds(project.value).forEach { pushNotes(project.value.track(it).notes, it) }`, prouvé d'abord par un test rouge.
5. **S-n9-2** : d'autres noms restent coupés à 40 : `Remix.kt` l. 333, `Freeze.kt` l. 167, `TakeVault.kt` l. 143 et `DefaultNames.stemPad`. Voulu : la limite de 60 et `DefaultNames.fitted`.

## À savoir
- S-88-4 : après une partie enlevée, la nouvelle base part au départ appris de la cellule suivante (environ 30 ms).
- S-n4-3 : le message dit « Choisis-le à nouveau » alors qu'il faut d'abord reprendre la version (déjà dit par P-44).
- S-n9-4 : un fichier à moi nommé exactement « Tom grave » coche encore la tuile ; un pad enregistré autrefois sous un nom déjà traduit ne la coche plus.
- S-80-2 : pendant l'enregistrement ordinaire d'une piste, rien n'a changé. Une touche de la 303 dont le « relâché » se perd reste tenue jusqu'à la fin de la case.
- S-n7-5 : à l'arrêt, ou quand la place manque, la barre dit la mesure seule.

## Vérifications de fin
- Grand passage sur `e00d4f6a13` (`*RepGel*`, P58, P44, P47, P55, P57, P14, P08, les anciens tests des fichiers touchés, `RepMotsWholeWordsTest`) : 312 classes, 6 809 tests, dont 4 696 sautés d'eux-mêmes (les images de `ScreenshotTest`, non jouées hors enregistrement) ; 2 113 joués, 1 rouge (voir plus bas). Aucun test `RepGel` sauté.
- `:project-model:test` en entier : 2 745 tests, 1 rouge, 1 sauté.
- `scripts/bench/garde-transverse.sh` : sortie 1. Partie appli verte (48 classes, 757 tests) ; partie langues rouge par le seul `I18nCatalogTest`.
- `scripts/bench/selftest.sh` : premier passage sur `e00d4f6a13` **rouge** (400 verts, 1 rouge), dû à ce lot : `BenchPlayThenTabsTest#theBarCounterGoesOnWhileTheSongPlays` lisait « mesure N/T », et S-n7-5 écrit maintenant « mesure 2.3/176 ». L'appli est juste ; la lecture du test accepte le temps (`c5892b5848`), son exigence reste la même (la mesure avance, sans dépasser le total). Deuxième passage, entier, sur `c5892b5848` : vert, 401 verts, 0 rouge, 168 sautés. Le grand passage n'a pas été refait après ce commit, qui ne touche que ce test.
- Captures regardées en entier : onglets du Live en allemand et en arabe à 130 % (entiers, serrés), atelier, barre du haut. Pas regardées : l'espagnol, le néerlandais et l'accueil.
- Pas fait : siège de testeur IA, balayage du tuto, téléphone réel.

## Ce qui n'est pas vert
1. `I18nCatalogTest#noTranslationIsLeftUnused` : dû à ce lot, trois traductions mortes dans des fichiers interdits (point laissé 3). Il rend rouge aussi la partie langues de la garde transverse.
2. `C18t85GelTest#control_theInstrumentTakesOverFromItsFrozenSoundWhenThePartLoops` : déjà rouge sur la base, nommé par la fiche.
3. `P57FermeSansMemoireTest#aMarkCutShortStillSaysIt` : rouge une fois sur `902d6d13aa`, vert au passage suivant (instable connu de la fiche).
