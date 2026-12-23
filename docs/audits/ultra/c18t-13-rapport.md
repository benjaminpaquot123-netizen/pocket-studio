# C18T-13 : cases audio du Live (rapport)

Base : `eq/c18t-02` 8990b1ea, puis `eq/c18t-04` ddea3749. Branche : `eq/c18t-13`. Tout est « tenté » (pas encore constaté par un testeur neuf). Choix : `docs/decisions/c18t-13.md`.

tests: *C18t13LiveGrilleTest *C18t13LiveMicroTest *C18t13LiveNoteTenueTest *C18t13LivePadsTest *C18t13LivePisteTest *C18t13LiveSuiteTest *C18t13RemixCaseMicroTest *C18t13RemixCasePoseeTest *C18t13RemixMorceauBougeTest *C18t13RemixPartieToucheeTest *C18t13RemixSonSurPisteTest
fichiers: app/src/main/java/com/pocketstudio/app/live/LiveNotes.kt app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt app/src/test/java/com/pocketstudio/app/C18t13LiveGrilleTest.kt app/src/test/java/com/pocketstudio/app/C18t13LiveMicroTest.kt app/src/test/java/com/pocketstudio/app/C18t13LiveNoteTenueTest.kt app/src/test/java/com/pocketstudio/app/C18t13LivePadsTest.kt app/src/test/java/com/pocketstudio/app/C18t13LivePisteTest.kt app/src/test/java/com/pocketstudio/app/C18t13LiveSuiteTest.kt app/src/test/java/com/pocketstudio/app/C18t13RemixCaseMicroTest.kt app/src/test/java/com/pocketstudio/app/C18t13RemixCasePoseeTest.kt app/src/test/java/com/pocketstudio/app/C18t13RemixMorceauBougeTest.kt app/src/test/java/com/pocketstudio/app/C18t13RemixPartieToucheeTest.kt app/src/test/java/com/pocketstudio/app/C18t13RemixSonSurPisteTest.kt docs/audits/ultra/c18t-13-rapport.md docs/audits/ultra/c18t-13-relecture.md docs/decisions/c18t-13.md project-model/src/main/resources/i18n/ar/c18t_13.json project-model/src/main/resources/i18n/de/c18t_13.json project-model/src/main/resources/i18n/en/c18t_13.json project-model/src/main/resources/i18n/es/c18t_13.json project-model/src/main/resources/i18n/hi/c18t_13.json project-model/src/main/resources/i18n/id/c18t_13.json project-model/src/main/resources/i18n/it/c18t_13.json project-model/src/main/resources/i18n/ja/c18t_13.json project-model/src/main/resources/i18n/ko/c18t_13.json project-model/src/main/resources/i18n/nl/c18t_13.json project-model/src/main/resources/i18n/pl/c18t_13.json project-model/src/main/resources/i18n/pt-BR/c18t_13.json project-model/src/main/resources/i18n/tr/c18t_13.json project-model/src/main/resources/i18n/zh-CN/c18t_13.json

## Défauts

corrige: C18-remix-130 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t13RemixCaseMicroTest#aLongTakeKeepsItsLastBars
corrige: C18-live-90 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t13LiveSuiteTest#theSecondAudioCellRecordedInARowCanBeEnded
corrige: C18-remix-142 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t13RemixCasePoseeTest#aTakeEndedWhileAnotherSoundIsPlacedIsKept
corrige: C18-live-15 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t13LiveGrilleTest#stopEndsTheCellRecording
corrige: C18-live-124 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t13LiveNoteTenueTest#aCellFilledWhileItWaitsPlaysWhatItShows
corrige: C18-live-92 | gravité: moyen
corrige: C18-live-93 | gravité: moyen
corrige: C18-live-79 | gravité: moyen
corrige: C18-live-28 | gravité: moyen
corrige: C18-remix-185 | gravité: moyen
corrige: C18-remix-190 | gravité: moyen
corrige: C18-remix-176 | gravité: moyen
corrige: C18-live-96 | gravité: mineur

## Chemins

chemin: Live, case audio, une minute chantée puis ■ Fin | test: C18t13RemixCaseMicroTest#aLongTakeKeepsItsLastBars
chemin: Live, case audio, le micro s'arrête de lui-même | test: C18t13RemixCaseMicroTest#theCellDoesNotSayItRecordsOnceTheMicrophoneHasStopped
chemin: Live, deux cases audio enregistrées à la suite | test: C18t13LiveSuiteTest#theSecondAudioCellRecordedInARowCanBeEnded
chemin: Live, ■ Fin pendant qu'un autre son se pose | test: C18t13RemixCasePoseeTest#aTakeEndedWhileAnotherSoundIsPlacedIsKept
chemin: Live, ■ pendant l'enregistrement d'une case | test: C18t13LiveGrilleTest#stopEndsTheCellRecording
chemin: Live, ■ puis la case gardée | test: C18t13LiveGrilleTest#aCellEndedAfterStopKeepsWhatWasPlayed
chemin: Live, ■ puis quitter la page | test: C18t13LiveGrilleTest#leavingAfterStopDoesNotStartTheMusic
chemin: Live, case en attente remplie | test: C18t13LiveNoteTenueTest#aCellFilledWhileItWaitsPlaysWhatItShows
chemin: Live, case en attente vidée | test: C18t13LiveNoteTenueTest#aCellEmptiedWhileItWaitsIsSilent
chemin: Live, rangée en attente, case vidée | test: C18t13LiveNoteTenueTest#aCellEmptiedWhileItsRowWaitsIsSilent
chemin: Live, case audio, prise rangée sur une autre piste | test: C18t13LiveGrilleTest#aMicTakePlacedOnAnotherTrackIsHeard
chemin: Notification de lecture, case audio qui enregistre | test: C18t13LiveMicroTest#thePhoneIsToldTheCellUsesTheMicrophone
chemin: Pad Live, casque débranché pendant une prise | test: C18t13LivePadsTest#headphonesOutDuringATakeEndsTheTake
chemin: Live, « Notes », texte sous les touches | test: C18t13LivePisteTest#notesSaidToGoIntoTheCellAreInIt
chemin: Live, « Notes » pendant qu'une case audio enregistre | test: C18t13LivePisteTest#theKeysAreNotSaidToGoIntoAnAudioCell
chemin: Structure, une partie insérée avant pendant la voix | test: C18t13RemixMorceauBougeTest#aPartInsertedBeforeWhileSingingKeepsTheVoiceOnItsPart
chemin: Structure, une partie retirée avant pendant la voix | test: C18t13RemixMorceauBougeTest#aPartRemovedBeforeWhileSingingKeepsTheVoiceOnItsPart
chemin: Structure, une partie rallongée avant pendant la voix | test: C18t13RemixMorceauBougeTest#aPartLengthenedBeforeWhileSingingKeepsTheVoiceOnItsPart
chemin: Parties, une autre touchée pendant la voix | test: C18t13RemixPartieToucheeTest#anotherPartTouchedWhileSingingTheVoiceIsWhereTheMusicWas
chemin: Structure, ▶ d'une autre partie pendant la voix | test: C18t13RemixPartieToucheeTest#playFromAnotherPartWhileSingingTheSongKeepsTheSongInOrder
chemin: Morceau, « ⟳ Partie » pendant la voix | test: C18t13RemixPartieToucheeTest#loopThePartWhileSingingTheSongKeepsTheSongInOrder
chemin: Micro, tempo touché pendant le décompte | test: C18t13RemixSonSurPisteTest#aTakeSungAfterTheTempoChangedInTheCountInIsNotSaidOutOfTempo
chemin: Live, enregistrer une case pendant qu'un son se prépare | test: C18t13LiveGrilleTest#recordingAnAudioCellWhileASoundIsPreparedIsSaid
chemin: Pad Live, casque débranché pendant une prise, appli en arrière-plan | test: C18t13LivePadsTest#appAwayTheEngineStopsOnceTheTakeIsOver
chemin: Guide, « Écouter » et « Depuis le début » pendant la voix | test: C18t13RemixPartieToucheeTest#listeningToTheSongWhileSingingIsRefusedAndTheMusicGoesOn
chemin: Live, case audio, micro repris par le téléphone | test: C18t13RemixCaseMicroTest#aMicrophoneTakenAwayEndsTheCellAndKeepsTheTake

## Preuves

- `*C18t13*` : 42 tests verts. Lecture, Pad Live et « Écouter » d'avant : verts (510 tests avec les nôtres).
- 83 anciennes classes voisines, plus ViewModelFuzz, ChaosAndroid, PairwiseInteractions, WeekInTheLife : jouées sur e92fe6e6, avant les deux dernières corrections (« Écouter », casque avec l'appli en arrière-plan). Rouges hérités seulement.
- `:project-model:test` entier : 1713 tests, un seul rouge, hérité.
- `garde-transverse.sh` entière, sur b4ae92ab : 754 tests, deux rouges, hérités. Après elle, seule la durée d'attente du moteur est passée de 10 à 12 s ; `*C18t13*` rejoué.

## Rouges hérités, non touchés

- I18nCatalogTest.noTranslationIsLeftUnused : 7 clés orphelines d'autres lots (en/home.json : 5 ; en/record.json « Enregistrer les boutons » ; en/ultra1_export.json « Enregistrer ce que je joue sur la 303 »). Aucune de ce lot.
- Tour8KeyboardBigFontTest#phone360At200.
- Oracles1215Test#theRobotJudgesTheRealAppRight[R5_p_g2_vide] et [R5_p_g10_vide] : absents de la liste de la fiche ; mêmes rouges avec le code d'avant les corrections du lot (172c1be0).

## Non prouvé, laissé

- Vrai téléphone : casque débranché, micro écran éteint, appel entrant.
- « Rien n'a été entendu » se dit aussi quand le seul son était au début d'une très longue prise, sorti des mesures gardées.
- « Pose du son… » peut disparaître pendant qu'une seconde pose travaille encore ; rien n'est perdu.
- « Annuler » avant l'ouverture d'un micro en panne : « Le micro ne répond pas » s'affiche quand même.
