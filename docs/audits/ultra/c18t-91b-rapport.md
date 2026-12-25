# C18T-91B : boucles pleines, imports, micro, pads 9 à 16, mesures à 3 temps (rapport)

Base : 3b102432fa8ea0a314f8e5ed2f9331a5b6c6cc26 (tête finie du lot 88). Branche : `eq/c18t-91b`. Fusionné ensuite : 28B (f217b1ab565e2eebfbc4b3f12ef23cf950825108). Code testé : 0f7369f2d6e686b7055b4d763c33bfea3968c839. Tout est « tenté » (pas encore constaté par un testeur neuf).

tests: *C18t91bBoardRouterTest *C18t91bRefusalInSightTest *C18t91bAudioFilesTest *C18t91bCopyCellTest *C18t91bExportStaysTest *C18t91bFullClipTest *C18t91bLimitsTest *C18t91bMicClosesTest *C18t91bPadsTakeTest *C18t91bSongTempoTest
fichiers: app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmAddChord.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmDrumsToKit.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmImportAudio.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmImportMidi.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveCells.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmNotes.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmPadSamples.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmPerformancePads.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaceOnTrack.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmStemBoard.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmStemToLive.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmUseSong.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmWriteNoteOff.kt app/src/test/java/com/pocketstudio/app/remix/C18t91bBoardRouterTest.kt app/src/test/java/com/pocketstudio/app/remix/C18t91bRefusalInSightTest.kt app/src/test/java/com/pocketstudio/app/remix/RepPlancheRouterTest.kt app/src/test/java/com/pocketstudio/app/remix/StemBoardRouterTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t91bAudioFilesTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t91bCopyCellTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t91bExportStaysTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t91bFullClipTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t91bLimitsTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t91bMicClosesTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t91bPadsTakeTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t91bSongTempoTest.kt docs/audits/ultra/c18t-91b-rapport.md docs/decisions/c18t-91b.md project-model/src/main/kotlin/com/pocketstudio/model/Notes.kt project-model/src/main/kotlin/com/pocketstudio/model/Remix.kt project-model/src/main/resources/i18n/ar/c18t_91.json project-model/src/main/resources/i18n/de/c18t_91.json project-model/src/main/resources/i18n/en/c18t_91.json project-model/src/main/resources/i18n/es/c18t_91.json project-model/src/main/resources/i18n/hi/c18t_91.json project-model/src/main/resources/i18n/id/c18t_91.json project-model/src/main/resources/i18n/it/c18t_91.json project-model/src/main/resources/i18n/ja/c18t_91.json project-model/src/main/resources/i18n/ko/c18t_91.json project-model/src/main/resources/i18n/nl/c18t_91.json project-model/src/main/resources/i18n/pl/c18t_91.json project-model/src/main/resources/i18n/pt-BR/c18t_91.json project-model/src/main/resources/i18n/tr/c18t_91.json project-model/src/main/resources/i18n/zh-CN/c18t_91.json

## Défauts

corrige: C18-rythme-39 | gravité: moyen
corrige: S06 | gravité: moyen
corrige: C18-rythme-44 | gravité: moyen
corrige: R23 | gravité: moyen
corrige: C18-rythme-47 | gravité: moyen
corrige: S25 | gravité: moyen
corrige: C18-rythme-238 | gravité: moyen
corrige: C18-rythme-79 | gravité: moyen
corrige: C18-rythme-105 | gravité: moyen
corrige: C18-rythme-283 | gravité: moyen
corrige: C18-rythme-260 | gravité: moyen
corrige: C18-rythme-393 | gravité: moyen
corrige: C18-rythme-178 | gravité: moyen
corrige: C18-rythme-144 | gravité: moyen

Chaque phrase d'acceptation et son test :

- C18-rythme-39 : « Ajouter une note ou un accord à un clip plein n'efface aucune note, et l'appli dit que le clip est plein. » (C18t91bFullClipTest#aNoteAddedToAFullClipDropsNoOther). Aussi #aChordAddedToAFullClipDropsNoOther.
- S06 : « Je joue une note dans une boucle pleine : aucune autre ne disparaît, ou l'appli me le dit. » (C18t91bFullClipTest#aNotePlayedInAFullLoopDropsNoOther). La note jouée en trop n'est pas gardée ; pendant la prise, rien ne se dit (voir « Lignes voulues »).
- C18-rythme-44 : « Remplacer le fichier d'un clip posé sur le morceau le laisse à sa place dans le morceau. » (C18t91bAudioFilesTest#aFileInPlaceOfASongClipKeepsItsPlace).
- R23 : « Le clip remplacé garde aussi son volume et ses fondus. » (C18t91bAudioFilesTest#aFileInPlaceOfASongClipKeepsItsSettings).
- C18-rythme-47 : « Un fichier MIDI abîmé affiche « Ce fichier MIDI n'a pas pu être lu » (ou équivalent) quelle que soit la page. » (C18t91bAudioFilesTest#aBrokenMidiFileIsSaidOnAnyPage).
- S25 : « Pendant « Écoute des notes… », j'importe un fichier MIDI : l'écoute se voit toujours. » (C18t91bAudioFilesTest#aMidiFileImportedWhileListeningLeavesTheListeningShown).
- C18-rythme-238 : « Un fichier MIDI trop long ou à trop de canaux s'importe, et l'appli dit ce qui a été laissé de côté. » (C18t91bLimitsTest#aMidiFileTooLongSaysWhatWasLeftOut). Aussi #aMidiFileWithTooManyChannelsSaysOneWasLeftOut. Moitié appli ; la moitié modèle était faite.
- C18-rythme-79 : « Avec huit pistes audio dont une vide, les pads d'une prise Live se posent sur la piste vide. » (C18t91bPadsTakeTest#thePadsOfATakeUseAnEmptyAudioTrack).
- C18-rythme-105 : « Quand le projet prend le tempo de la chanson, mes boucles le prennent aussi. » (C18t91bSongTempoTest#theSongsTempoTakenMovesTheLoopsToo).
- C18-rythme-283 : « Huit pistes audio pleines : copier une case dit que les huit sont prises et qu'il faut en vider une. » (C18t91bCopyCellTest#copyingACellOfTheSameTrackDoesNotAskForTheSameTrack).
- C18-rythme-260 : « Dès que je quitte l'appli, elle n'écoute plus rien au micro. » (C18t91bMicClosesTest#theMicrophoneOfNotesFromSoundClosesWhenTheAppIsLeft). Aussi #theMicrophoneOfALiveCellClosesWhenTheAppIsLeft. AppRoot.kt n'est pas touché : la correction est dans `stopRecordingBody`, qu'il appelle déjà. La prise d'une piste audio continue exprès, avec sa notification.
- C18-rythme-393 : « Après un export, changer la façon d'écouter ou l'affichage du Live ne périme pas mon fichier : je peux toujours le partager. » (C18t91bExportStaysTest#loopingThePartIsNoChangeOfTheSong). Aussi #startingAgainAtTheEndIsNoChangeOfTheSong, #theLiveLaunchGridIsNoChangeOfTheSong, #theRowsOfLiveCellsAreNoChangeOfTheSong. Vérifié d'abord par recherche : aucun export ne lit `loopPart`, `songLoops`, `liveQuantum`, `liveQuantumFine` ni `liveRows`.
- C18-rythme-178 : « En 3/4, une boucle d'une mesure posée sur un pad live tourne sur 3 temps, et sur 5 temps en 5/4. » (C18t91bLimitsTest#aPieceOnALivePadInThreeFourLoopsOnWholeBars). Aussi #twoBarsToLiveInThreeFourLastSixBeats et C18t91bBoardRouterTest#fiveBeatsInThreeFourAreNotSaidCut. Les trois endroits ensemble, avec la coupe de « → Live ». Le 5/4 suit le même calcul, sans test à lui dans ce lot.
- C18-rythme-144 : « Un morceau demandé pendant qu'un son se prépare : l'appli dit d'attendre. » (C18t91bBoardRouterTest#aPieceAskedForWhileASoundIsPreparedAsksToWait).
- Reste du lot 88, `restageCell` : « Une case attend, je choisis une autre partie puis je modifie la case : la partie choisie n'est pas touchée. » (C18t91bCopyCellTest#aWaitingCellChangedAfterAnotherPartWasChosenLeavesThatPartAlone). La ligne voulue par le lot 88 est posée.

## En partie

- C18-rythme-239 : « Je touche « Rejouer la basse en notes », la voix, la 303 ou le kit : j'ai un résultat, ou une phrase qui dit pourquoi non. » Le kit répond (C18t91bLimitsTest#aKitFromAfterTheEndOfTheSongAnswers) ; il attend aussi que la chanson soit lue. La basse, la voix et la 303 répondaient déjà : « déjà fait », preuve C18t91bLimitsTest#replayingAStemAfterTheEndOfTheSongAnswers, vert d'emblée. Reste le message du kit, qui envoie toujours dans « Rythme », même hors du mode simple. Fichier interdit, `RvmLoadKit.kt:57` ; à la place du premier argument texte :
  - `if (simpleMode()) tr("Kit « %s » sur les pads : va dans Rythme (Annuler possible).", tr(kit.name)) else tr("Kit « %s » sur les pads : va dans Batterie (Annuler possible).", tr(kit.name))`
  - la phrase « … va dans Batterie … » est neuve : à ajouter dans `c18t_91.json`, 14 langues, avec cette ligne. Pas ajoutée ici : une phrase que rien ne montre rougit le test des catalogues.
- C18-rythme-467 : « Quand les pads 9 à 16 servent tous, le message le dit et dit comment en libérer un ; je le fais et la voix se coupe ; les pads 1 à 8 ne changent pas. » Fait pour la planche (C18t91bBoardRouterTest#theRefusalNamesPadsNineToSixteen, #aPadFromNineToSixteenEmptiedLiftsTheRefusal ; entière en grand texte, 14 langues et français : C18t91bRefusalInSightTest). Reste « couper la voix » du remix, fichier interdit `RvmStemSplit.kt:34-35`, qui dit encore « Tous les pads servent déjà ». Lignes voulues (phrases déjà dans les 14 langues) :
  - `if (simpleMode()) tr("Pads 9 à 16 tous pris : dans Rythme, vide un de ces pads (son et coups, partout).")`
  - `else tr("Pads 9 à 16 tous pris : dans Batterie, vide un de ces pads (son et coups, partout)."),`

## Non pris

- C18-rythme-98, 102, 277 et 291 : non pris (détail, consigne du 24/12).

## Lignes voulues dans des fichiers interdits au lot

- `i18n/<langue>/rep_planche.json` (14 langues) : retirer la clé « Tous les pads ont déjà un son : vide un pad dans Rythme, puis recommence. » ; `i18n/<langue>/remixroute.json` (14 langues) : retirer « Tous les pads ont déjà un son : vide un pad dans Batterie, puis recommence. ». Plus rien ne les montre depuis C18-rythme-467 ; elles s'ajoutent aux 5 clés déjà en trop dans `I18nCatalogTest#noTranslationIsLeftUnused`.
- S06, après la prise : la note laissée de côté n'est écrite que dans le journal de la prise. Pour le dire à l'écran une fois la prise finie, il faut `RvmNoteTakes.kt`, dans `takeEnded` : `if (takeDrops.any { "clip full" in it }) _notice.value = tr("La boucle est pleine (%d notes) : efface des notes pour en ajouter.", NoteClip.MAX_NOTES)`. Ligne non essayée ; `takeDrops` ne garde que les 4 premiers refus, donc un refus d'une autre sorte peut cacher celui-ci.
- `RvmStemToPad.kt:73` et `RvmRemixStart.kt:29` coupent toujours des mesures de 4 temps (`barFrames` sans second argument) : hors de la phrase de C18-rythme-178, comportement inchangé.

## Chemins

chemin: Rouleau de notes, note ajoutée dans une boucle de 512 notes | test: C18t91bFullClipTest#aNoteAddedToAFullClipDropsNoOther
chemin: Clavier, prise de notes dans une boucle pleine | test: C18t91bFullClipTest#aNotePlayedInAFullLoopDropsNoOther
chemin: Piste audio, clip « Tout le morceau », fichier remplacé | test: C18t91bAudioFilesTest#aFileInPlaceOfASongClipKeepsItsPlace
chemin: Piste audio, réglages du clip remplacé | test: C18t91bAudioFilesTest#aFileInPlaceOfASongClipKeepsItsSettings
chemin: Import d'un fichier MIDI abîmé, hors de Mélodie | test: C18t91bAudioFilesTest#aBrokenMidiFileIsSaidOnAnyPage
chemin: Audio vers notes, import MIDI pendant l'écoute | test: C18t91bAudioFilesTest#aMidiFileImportedWhileListeningLeavesTheListeningShown
chemin: Import d'un long fichier MIDI | test: C18t91bLimitsTest#aMidiFileTooLongSaysWhatWasLeftOut
chemin: Live, prise de pads, huit pistes audio dont une vide | test: C18t91bPadsTakeTest#thePadsOfATakeUseAnEmptyAudioTrack
chemin: Remix, tempo de la chanson pris par le projet | test: C18t91bSongTempoTest#theSongsTempoTakenMovesTheLoopsToo
chemin: Live, copier une case audio, huit pistes prises | test: C18t91bCopyCellTest#copyingACellOfTheSameTrackDoesNotAskForTheSameTrack
chemin: Audio vers notes « Au micro » et case audio du Live, appli quittée | test: C18t91bMicClosesTest#theMicrophoneOfNotesFromSoundClosesWhenTheAppIsLeft
chemin: Export, puis « Partie », « À la fin », « Lancer à », « Cases » | test: C18t91bExportStaysTest#loopingThePartIsNoChangeOfTheSong
chemin: Remix, « → Live » et planche, en 3/4 | test: C18t91bLimitsTest#aPieceOnALivePadInThreeFourLoopsOnWholeBars
chemin: Planche des pistes, demande pendant une préparation | test: C18t91bBoardRouterTest#aPieceAskedForWhileASoundIsPreparedAsksToWait
chemin: Remix, « kit » depuis une mesure après la fin de la chanson | test: C18t91bLimitsTest#aKitFromAfterTheEndOfTheSongAnswers
chemin: Planche, couper une voix, pads 9 à 16 tous pris | test: C18t91bBoardRouterTest#theRefusalNamesPadsNineToSixteen
chemin: Live, case en attente modifiée après le choix d'une autre partie | test: C18t91bCopyCellTest#aWaitingCellChangedAfterAnotherPartWasChosenLeavesThatPartAlone

## Tests anciens changés

- StemBoardRouterTest#morePhrasesThanFreePadsTheLongestGo et RepPlancheRouterTest#noPadFreeSaysTheTabOfTheModeSimpleToo : « Tous les pads ont déjà un son… » remplacé, par « Quand les pads 9 à 16 servent tous, le message le dit et dit comment en libérer un ; je le fais et la voix se coupe ; les pads 1 à 8 ne changent pas. »

## Tests joués

- Départ (2ae9538aee) : compilation verte. Avant les corrections : 38 tests neufs, 26 rouges ; les autres sont des témoins ou « déjà fait ». Le test du grand texte (C18-rythme-467) est venu après : 1 rouge sur 2.
- Après : `:project-model:test` entier et les tests de l'appli `C18t91b*`, StemBoardRouterTest, RepPlancheRouterTest, F58HindiSimpleTest, GlossaryTest et BoardAnswerInSightTest : 2513 tests, 1 rouge, `I18nCatalogTest#noTranslationIsLeftUnused` (rouge hérité ; 2 de ses 7 clés viennent de ce lot, voir « Lignes voulues »).
- Les anciens tests des fonctions touchées et les classes de `garde-classes.txt` (`CaptureMatrix*` compris) : 151 classes, 1234 tests, 0 rouge, 4 sautés. Joués sur eb5ae8d2c8, avant le raccourcissement de la phrase des pads 9 à 16.
- `scripts/bench/garde-transverse.sh`, rejouée en entier sur b2f71ed4d5 : 48 classes, 757 tests, « VERT » ; sa partie « langues » est rouge (code de sortie 1), pour le seul `noTranslationIsLeftUnused`.
- Après une première relecture (0 bloquant, 0 grave) : trois tests resserrés (le texte exact de l'avis ; sept pistes prises et une vide), une faute d'arabe et deux points de hindi corrigés. Rejoués ensuite : tous les `C18t91b*` et les tests des langues, verts sauf le même `noTranslationIsLeftUnused`. La garde entière n'a pas été rejouée après ces retouches : aucun code de l'appli n'a changé.
- Self-test : résultat dans la relecture.

## Limites

- Une boucle raccourcie garde ses notes cachées : elles comptent dans les 512. La boucle peut donc être dite pleine alors qu'on en voit moins.
- « Pendant une prise, rien ne se dit » : la ligne 1441 de `docs/DECISIONS.md` parle ici de « ■ Tout » du Live. La règle a été suivie quand même ; les textes les plus proches sont `docs/decisions/tour-6-guidecoquille.md:5` et `docs/decisions/c18t-n10.md:8`.
- Appli quittée : les tests vérifient les ordres envoyés au micro, pas un vrai téléphone. Rien n'a été écouté.
- Écran regardé en entier : la réponse de la planche en grand texte (français, allemand, indonésien). Les autres avis passent par des bandeaux déjà là ; je ne les ai pas capturés.
- Les traductions neuves n'ont pas été relues par quelqu'un dont c'est la langue.
- En 3/4, un bout envoyé au Live tourne sur des mesures justes, mais son départ (`startFrame`, Remix.kt) se compte encore en mesures de 4 temps, comme avant : il peut commencer au milieu d'une mesure. Hors de la phrase de C18-rythme-178.
