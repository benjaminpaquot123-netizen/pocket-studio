# T18-07 : rapport (Live : cases, prise et pads)

Branche `eq/t18-07`, base `416929e213` (tête finie de T18-06), aucune fusion. Dernier code : `5929cadc27`.
État : neuf défauts tentés, dont V2-036 en partie (voir « À savoir »). Aucun bloqué, aucun « déjà fait ». Le reste du lot 89 n'est pas pris (voir « À savoir »).

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| V2-083 | J'annule ma prise : la question ne nomme que ce qui part vraiment. | tenté |
| V2-049 | Panneau d'un pad ouvert, je fais retour : le panneau se ferme et je reste dans le Live. | tenté |
| V2-005 | Je vide une case : un « Annuler » apparaît sur le même écran et nomme la case. | tenté |
| V2-080 | Le morceau arrive au bout : mes boucles de pads continuent, ou un mot dit pourquoi elles s'arrêtent. | tenté (un mot le dit) |
| V2-012 | J'enregistre dans une case : elle reste visible jusqu'à la fin de la prise. | tenté |
| V2-011 | Je pose un son dans une case : il est dans cette case, ou l'appli dit dans quelle colonne il va. | tenté |
| V2-035 | Je touche « ■ Tout » pendant la musique : le bouton montre que l'arrêt attend, jusqu'à l'arrêt. | tenté (l'attente musicale reste) |
| V2-036 | À l'arrêt, avant de toucher ●, l'écran dit que la partie affichée va jouer. | tenté, en partie : outils repliés seulement |
| V2-037 | Téléphone couché, le nom de chaque piste se lit en entier au-dessus de sa colonne. | tenté |

## Rouge puis vert
```
9c50179934 rouge: V2-083 the question on undoing a take names only what goes (T1807UndoTakeTest#aTakeWithoutPadsNamesNoPadTrack)
ad6c55e1a6 rouge: V2-049 back closes a pad's settings before leaving the Live (T1807BackTest#backClosesThePadsSettingsFirst)
026901ff76 rouge: V2-005 an emptied cell is named with its undo (T1807ClearCellTest#anEmptiedCellIsNamedWithItsUndo)
b8de9e1cbd rouge: V2-080 pad loops cut by the end of the song are said (T1807SongEndPadsTest#aLoopCutByTheSongsEndIsSaid)
ec301b7532 rouge: V2-012 the cell being recorded stays in view (T1807RecordingCellSeenTest#theLastRowComesIntoView)
b550311172 rouge: V2-011 a sound put in another column than the one touched says where (T1807PlacedWhereTest#aSoundPutInADrumCellSaysTheColumnItWentTo)
766044ab91 rouge: V2-035 the stop of all shows that it waits (T1807StopAllWaitsTest#theStopOfAllThatWaitsIsShown)
bf44b0f84f rouge: V2-036 stopped, the take's line says which part record will play (T1807ArmSaysTest#withoutASong)
1307e5e2f0 rouge: V2-037 lying down, the track names are readable whole (T1807NamesWholeTest#eightTracks)
bc4c591e3c rouge: V2-049 back closes a pad's settings before leaving the Live (T1807BackTest#backClosesThePadsSettingsFirst)
14918b30b5 vert: V2-083 the question on undoing a take names only what goes (T1807UndoTakeTest#aTakeWithoutPadsNamesNoPadTrack)
bff19208c9 vert: V2-049 back closes a pad's settings before leaving the Live (T1807BackTest#backClosesThePadsSettingsFirst)
53cf64c3fa vert: V2-005 an emptied cell is named with its undo (T1807ClearCellTest#anEmptiedCellIsNamedWithItsUndo)
341fc9bba8 vert: V2-080 pad loops cut by the end of the song are said (T1807SongEndPadsTest#aLoopCutByTheSongsEndIsSaid)
aac55b07a4 vert: V2-012 the cell being recorded stays in view (T1807RecordingCellSeenTest#theLastRowComesIntoView)
1b11e5c728 vert: V2-011 a sound put in another column than the one touched says where (T1807PlacedWhereTest#aSoundPutInADrumCellSaysTheColumnItWentTo)
06961bd066 vert: V2-035 the stop of all shows that it waits (T1807StopAllWaitsTest#theStopOfAllThatWaitsIsShown)
4e560affd4 vert: V2-036 stopped, the take's line says which part record will play (T1807ArmSaysTest#withoutASong)
f200c92993 vert: V2-037 lying down, the track names are readable whole (T1807NamesWholeTest#eightTracks)
1ec360fa85 docs: T18-07 decisions
039dc5f512 rouge: V2-011 a pads' take put in any free column says nothing (T1807PlacedWhereTest#aTakePutInAnyFreeColumnSaysNothing)
e8de155179 rouge: V2-049 settings folded out of sight cost no back (T1807BackTest#settingsOutOfSightCostNoBack)
d8b495a636 rouge: V2-080 the word on the pads' loops names no song that is not there (T1807SongEndPadsTest#withoutASongNoSongIsNamed)
3de4736f71 vert: V2-011 a pads' take put in any free column says nothing (T1807PlacedWhereTest#aTakePutInAnyFreeColumnSaysNothing)
8ee0b3261d vert: V2-049 settings folded out of sight cost no back (T1807BackTest#settingsOutOfSightCostNoBack)
5929cadc27 vert: V2-080 the word on the pads' loops names no song that is not there (T1807SongEndPadsTest#withoutASongNoSongIsNamed)
```
- Les six derniers viennent de la relecture neuve : une prise de pads mise « dans une brique » recevait un faux mot sur la colonne (grave) ; des réglages repliés mangeaient un retour ; « Le morceau est fini » se disait sans morceau.
- V2-049 a deux commits rouges : le second corrige le test (`live_panel` au lieu de `live_panel_fold`, qui existe panneau ouvert ou non) vise l'onglet « Pads » au lieu d'« Effets » (portée réduite, voir plus bas), et a été prouvé rouge sur l'ancien code.
- Le vert de V2-036 ajoute trois tests à `T1807ArmSaysTest` (`theChoicesKeepTheirPlace`, `…OnABiggerPhone`, `…LyingDown`). Ils ont trouvé une régression de ma première version : couché, « Ajouter à la suite » était coupé dans sept langues, et le choix passait à la ligne en portugais. Réparé avant le commit vert.

## À savoir
- V2-036 : si le panneau du bas est ouvert et que le morceau est vide, ou couché avec un panneau ouvert, l'appli cache déjà la ligne de la prise : seul TalkBack dit alors ce que ● va jouer (sur le bouton).
- V2-036, aussi : petit écran à grandes lettres (morceau vide ou couché), et tant que la ligne « Morceau écrit » est là avant un second ● (là, TalkBack ne le dit pas non plus).
- V2-005 : pendant une prise, l'appli retire exprès toutes les lignes « Annuler » (`AppRoot.kt`, règle d'avant). Le test lit le mot dans le modèle de l'écran, pas la ligne dessinée.
- V2-083 : annulée dans l'instant où la piste des pads s'écrit encore, la prise ne nomme pas ses pads.
- V2-011 : deux colonnes de même nom ne se distinguent pas dans le mot.
- Allemand : « ● ab A » (à partir de A) faute de largeur pour « spielt ».
- V2-012 : la grille va vers la case au début de la prise et quand la place change. Si je la fais défiler au doigt pendant la prise, elle ne revient pas d'elle-même.
- V2-049 : « Pads » seulement. Pour « Effets », `RepT17LiveTest#backClosesTheEffectsSettingsAndStaysInTheLive` garde sa règle.
- V2-080 : les boucles s'arrêtent comme avant ; le mot ne vient que si une boucle sonnait, pas pour un son court.
- Lot 89, `restoreSongVersionBody` : non pris. Tous les appels passent par `restoreSongVersionOrSay` (`RvmMoveScene.kt:64`), qui le dit déjà. Rien de visible à réparer.
- Textes : `t18_07.json`, 14 langues, 8 phrases, traductions non relues par des locuteurs. L'ancienne phrase de la question de la prise, remplacée, est retirée des 14 `song.json` (sa zone), seule touche hors de la liste de la fiche.
- Anciens tests : aucun changé, aucun retiré.
- Gravité : le pré-vol n'accepte pas « gêne », les lignes « corrige: » disent « moyen », comme T18-05 et T18-06.
- Captures regardées en entier, non commitées : debout sans et avec morceau, « ■ Tout » en attente, allemand à 360 dp, couché sans et avec morceau. Pas essayé sur un téléphone.

## Vérifications
- Sur `5929cadc27` (code final) : `*T1807*` et les anciens tests de Live et de prises (152 joués, 1 rouge hérité), `garde-transverse.sh` vert (757 tests), `:project-model:test` entier vert, `selftest.sh` vert (401 verts, 0 rouge, 168 sautés).
- Sur `f200c92993` (avant les réparations de la relecture, pas rejoué depuis) : les classes hors `live/` qui touchent ce code, 1086 tests dont 276 sautés, 2 rouges hérités.
- Rouges hérités, aucun touché : `ArchitectureRulesTest#oneSoundBrowser` (connu) ; `L22PadLiveTempoTest#theFirstLoopOnAPadSaysItsTempoInPadLiveAndTheBarMovesIt` et `C18t20LiveRetourTest#noAudioTrackLeftWhenThePadsAreWrittenIsSaid`, tous deux rejoués rouges à l'identique sur `416929e213`. Le premier contredit la règle C18-rythme-314 (`42130b9353`) : un tempo choisi depuis n'est plus repris.

## Tests
tests: *T1807*
fichiers: app/src/main/java/com/pocketstudio/app/live/LiveScreen.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveCells.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStage.kt, project-model/src/main/resources/i18n/ar/song.json, project-model/src/main/resources/i18n/ar/t18_07.json, project-model/src/main/resources/i18n/de/song.json, project-model/src/main/resources/i18n/de/t18_07.json, project-model/src/main/resources/i18n/en/song.json, project-model/src/main/resources/i18n/en/t18_07.json, project-model/src/main/resources/i18n/es/song.json, project-model/src/main/resources/i18n/es/t18_07.json, project-model/src/main/resources/i18n/hi/song.json, project-model/src/main/resources/i18n/hi/t18_07.json, project-model/src/main/resources/i18n/id/song.json, project-model/src/main/resources/i18n/id/t18_07.json, project-model/src/main/resources/i18n/it/song.json, project-model/src/main/resources/i18n/it/t18_07.json, project-model/src/main/resources/i18n/ja/song.json, project-model/src/main/resources/i18n/ja/t18_07.json, project-model/src/main/resources/i18n/ko/song.json, project-model/src/main/resources/i18n/ko/t18_07.json, project-model/src/main/resources/i18n/nl/song.json, project-model/src/main/resources/i18n/nl/t18_07.json, project-model/src/main/resources/i18n/pl/song.json, project-model/src/main/resources/i18n/pl/t18_07.json, project-model/src/main/resources/i18n/pt-BR/song.json, project-model/src/main/resources/i18n/pt-BR/t18_07.json, project-model/src/main/resources/i18n/tr/song.json, project-model/src/main/resources/i18n/tr/t18_07.json, project-model/src/main/resources/i18n/zh-CN/song.json, project-model/src/main/resources/i18n/zh-CN/t18_07.json

Ajouté au paquet 54 : fichiers écrits par ce lot et oubliés de la ligne au-dessus (code inchangé).

fichiers: app/src/test/java/com/pocketstudio/app/live/T1807ArmSaysTest.kt, app/src/test/java/com/pocketstudio/app/live/T1807BackTest.kt, app/src/test/java/com/pocketstudio/app/live/T1807ClearCellTest.kt, app/src/test/java/com/pocketstudio/app/live/T1807NamesWholeTest.kt, app/src/test/java/com/pocketstudio/app/live/T1807PlacedWhereTest.kt, app/src/test/java/com/pocketstudio/app/live/T1807RecordingCellSeenTest.kt, app/src/test/java/com/pocketstudio/app/live/T1807SongEndPadsTest.kt, app/src/test/java/com/pocketstudio/app/live/T1807StopAllWaitsTest.kt, app/src/test/java/com/pocketstudio/app/live/T1807UndoTakeTest.kt
chemin: Live, « Annuler la prise », prise sans pads | test: T1807UndoTakeTest#aTakeWithoutPadsNamesNoPadTrack
chemin: Live, « Annuler la prise », piste des pads renommée | test: T1807UndoTakeTest#theTrackOfTheTakesPadsIsNamedAsItIsCalled
chemin: Live, « Annuler la prise », pads d'une prise d'avant | test: T1807UndoTakeTest#theSoundOfAnOlderTakeIsNotSaidGone
chemin: Live, « Annuler la prise », prise ajoutée à la suite | test: T1807UndoTakeTest#aTakeAddedAtTheEndTakesAwayOnlyItsParts
chemin: Live, réglages d'un pad, retour | test: T1807BackTest#backClosesThePadsSettingsFirst
chemin: Live, panneau « Pads », retour | test: T1807BackTest#backFoldsThePadsPanelFirst
chemin: Live sur tablette, retour | test: T1807BackTest#onATabletThePadsStayBesideTheGrid
chemin: Live, « Vider la case » | test: T1807ClearCellTest#anEmptiedCellIsNamedWithItsUndo
chemin: Live, « Vider la case » d'une case vide | test: T1807ClearCellTest#anEmptyCellSaysNothing
chemin: Fin du morceau, une boucle de pad sonne | test: T1807SongEndPadsTest#aLoopCutByTheSongsEndIsSaid
chemin: Fin du morceau, aucun pad | test: T1807SongEndPadsTest#noPadNoWord
chemin: Fin du morceau, un son court | test: T1807SongEndPadsTest#aShortSoundIsNoLoop
chemin: Live, enregistrer dans la dernière ligne | test: T1807RecordingCellSeenTest#theLastRowComesIntoView
chemin: Live, enregistrer dans la dernière colonne | test: T1807RecordingCellSeenTest#theLastColumnComesIntoView
chemin: Live couché, enregistrer dans la dernière ligne | test: T1807RecordingCellSeenTest#theLastRowComesIntoViewLyingDown
chemin: Live, un son posé dans une case de batterie | test: T1807PlacedWhereTest#aSoundPutInADrumCellSaysTheColumnItWentTo
chemin: Live, un son posé dans une case audio libre | test: T1807PlacedWhereTest#inTheCellTouchedNothingIsSaid
chemin: Live, une case copiée sur une piste prise | test: T1807PlacedWhereTest#aCopiedSoundOnATakenTrackSaysTheColumnToo
chemin: Live, « ■ Tout » pendant la musique | test: T1807StopAllWaitsTest#theStopOfAllThatWaitsIsShown
chemin: Live, « ■ Tout » pendant un lancement en attente | test: T1807StopAllWaitsTest#aLaunchThatWaitsIsNoStop
chemin: Live, « ■ » d'une seule piste | test: T1807StopAllWaitsTest#oneTracksStopIsNotTheStopOfAll
chemin: Live, « ■ Tout » une fois arrêté | test: T1807StopAllWaitsTest#onceStoppedItWaitsNoMore
chemin: Live à l'arrêt, sans morceau | test: T1807ArmSaysTest#withoutASong
chemin: Live à l'arrêt, avec un morceau | test: T1807ArmSaysTest#withASong
chemin: Live couché à l'arrêt, sans morceau | test: T1807ArmSaysTest#withoutASongLyingDown
chemin: Live couché à l'arrêt, avec un morceau | test: T1807ArmSaysTest#withASongLyingDown
chemin: Live à l'arrêt, très gros texte | test: T1807ArmSaysTest#withASongInVeryBigText
chemin: Live, choix de la prise, 14 langues | test: T1807ArmSaysTest#theChoicesKeepTheirPlace
chemin: Live, choix de la prise, téléphone plus grand | test: T1807ArmSaysTest#theChoicesKeepTheirPlaceOnABiggerPhone
chemin: Live couché, choix de la prise | test: T1807ArmSaysTest#theChoicesKeepTheirPlaceLyingDown
chemin: Live couché, six pistes | test: T1807NamesWholeTest#sixTracks
chemin: Live couché, huit pistes | test: T1807NamesWholeTest#eightTracks
chemin: Live couché, petit téléphone | test: T1807NamesWholeTest#aSmallPhone
chemin: Pad Live, prise mise « dans une brique » | test: T1807PlacedWhereTest#aTakePutInAnyFreeColumnSaysNothing
chemin: Live, réglages d'un pad repliés, retour | test: T1807BackTest#settingsOutOfSightCostNoBack
chemin: Fin d'une brique jouée une fois, sans morceau | test: T1807SongEndPadsTest#withoutASongNoSongIsNamed
corrige: V2-083 | gravité: moyen
corrige: V2-049 | gravité: moyen
corrige: V2-005 | gravité: moyen
corrige: V2-080 | gravité: moyen
corrige: V2-012 | gravité: moyen
corrige: V2-011 | gravité: moyen
corrige: V2-035 | gravité: moyen
corrige: V2-036 | gravité: moyen
corrige: V2-037 | gravité: moyen
