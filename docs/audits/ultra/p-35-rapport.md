# P-35 : Remix, séparer, découper, accorder (rapport)

Base : dd0573e048, intégration fusionnée jusqu'à 8e308cdff5. Branche : `eq/p-35`. Tout est « tenté » (pas encore constaté par un testeur neuf). Choix : `docs/decisions/p-35.md`.

tests: *P35SeparationTest *P35StemTempoTest *P35TunerTest *P35EmptyTrackTest *P35LivePadsTest *P35SlicerTest *P35SongWordsTest *P35WaveformTest
fichiers: app/src/main/java/com/pocketstudio/app/analysis/Spectrum.kt app/src/main/java/com/pocketstudio/app/remix/SeparationService.kt app/src/main/java/com/pocketstudio/app/remix/StemStore.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmSlicer.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmSongFollow.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmStemBoard.kt app/src/main/java/com/pocketstudio/app/rhythm/Slicer.kt app/src/main/java/com/pocketstudio/app/rhythm/Waveform.kt project-model/src/main/kotlin/com/pocketstudio/model/RemixOverrun.kt app/src/test/java/com/pocketstudio/app/P35SeparationTest.kt app/src/test/java/com/pocketstudio/app/P35StemTempoTest.kt app/src/test/java/com/pocketstudio/app/analysis/P35TunerTest.kt app/src/test/java/com/pocketstudio/app/rhythm/P35EmptyTrackTest.kt app/src/test/java/com/pocketstudio/app/rhythm/P35LivePadsTest.kt app/src/test/java/com/pocketstudio/app/rhythm/P35SlicerTest.kt app/src/test/java/com/pocketstudio/app/rhythm/P35SongWordsTest.kt app/src/test/java/com/pocketstudio/app/rhythm/P35WaveformTest.kt project-model/src/test/kotlin/com/pocketstudio/model/P35RemixLengthTest.kt project-model/src/main/resources/i18n/*/p_35.json

Test du modèle, joué par `:project-model:test` : `P35RemixLengthTest`. Un texte neuf, dans `p_35.json` (14 langues).

## Corrigés (tentés)

corrige: S-30-1 | gravité: mineur
corrige: S-30-3 | gravité: mineur
corrige: S-10-3 | gravité: mineur
corrige: S-n2-2 | gravité: mineur
corrige: S-28a-3 | gravité: mineur
corrige: S-85-1 | gravité: mineur
corrige: S-88-3 | gravité: mineur
corrige: N-1-62-2 | gravité: mineur

En partie seulement, non comptés ci-dessus : S-42-1, S-28a-5, S-49-4 (voir plus bas).

## Déjà faits (test vert d'emblée)

- S-28a-6 : P35RemixLengthTest#aSongTooFarFromTheTempoIsDrawnUpToItsCut.
- S-n4-5 : P35SongWordsTest#theSongTooFarFromTheTempoIsSaidWithTheLengthHeard. L'avis est toutefois remplacé aussitôt à l'écran par « trop loin… » (hors liste).
- S-91-5 : P35SongWordsTest#theVoiceCutSaysThePadsItFilled.

## Chemins

chemin: Remix, un bout envoyé sur un pad au-delà du 16 | test: P35LivePadsTest#aPieceLandsOnPadSeventeenAndBeyond
chemin: Remix, séparation arrêtée puis relancée | test: P35SeparationTest#theOldFailureIsNotShownOnTheNewSeparation
chemin: Remix, séparation relancée dans un service refait | test: P35SeparationTest#theOldFailureIsNotShownOnANewService
chemin: Remix, téléphone plein, chanson déjà séparée | test: P35SeparationTest#onAFullPhoneASongAlreadySeparatedIsFoundAgain
chemin: Notification, attente d'une séparation annulée | test: P35SeparationTest#theWaitForACancelledSeparationSaysWhy
chemin: Notification, attente d'un téléchargement annulé | test: P35SeparationTest#theWaitForACancelledDownloadSaysWhy
chemin: Remix, liste des chansons, tempo précis | test: P35StemTempoTest#aSongAnalysedBeforeGetsTheFinerTempoOnce
chemin: Ouverture de l'appli ou d'un projet pendant le calcul du tempo | test: P35StemTempoTest#theAnalysisHoldsUpNothing
chemin: Téléchargement du modèle de sons après une séparation arrêtée | test: P35SeparationTest#aDownloadWaitingForTheOldSeparationIsShownAndCancelled
chemin: Accordeur, ronflement du secteur | test: P35TunerTest#aMainsHumAloneIsNoNote
chemin: Accordeur, note grave faible | test: P35TunerTest#aNoteWithAWeakLowPartialIsNotSaidAnOctaveUp
chemin: Rythme, piste vide ajoutée | test: P35EmptyTrackTest#anEmptyTrackAddedDoesNotLoopThePart
chemin: Prise de mélodie sur une piste neuve, une autre partie montrée | test: P35EmptyTrackTest#aTakeOnANewTrackStillBringsTheSoundToThePartShown
chemin: Chanson abandonnée pendant qu'elle attend un téléchargement annulé | test: P35SeparationTest#aSongGivenUpWhileItWaitsForTheDownloadIsNoLongerShown
chemin: Découpe d'un long son | test: P35SlicerTest#inALongSoundAnAttackNearACutByHandIsFound
chemin: Onde, second doigt pendant le défilement | test: P35WaveformTest#aSecondFingerDuringAPageScrollDoesNotZoomTheWave

## En partie, avec la ligne voulue (fichiers hors liste)

- **S-42-1** : `RvmStemToLive.kt` l. 28-35 et `RvmPlaceOnLive.kt` l. 13-18 cherchent la première case libre par `live.clips.indexOfFirst { it == null }`, donc sur les 16 premiers pads seulement. Voulu : chercher sur toutes les pages, jusqu'à `LivePads.ALL`.
- **S-28a-5** : « Allonger » ne rejoue plus le passage, mais rien ne prévient encore. Voulu : dans `RvmRemixStart.kt` (`lengthenSongForRemixBody`, l. 47-64), quand la chanson revient inchangée, poser l'avis « Plus de brique libre… » (phrase de `StemBoardRouter.kt` l. 415) ; dans `AppRootNotices.kt` l. 504, appeler `dismissNotice()` avant `lengthenSongForRemix()`, sinon l'avis est effacé ; même appel à revoir dans `ShareSheet.kt` l. 1300.
- **S-49-4** : la page Remix ne dit la raison que pour une séparation annulée (`RemixScreen.kt` l. 765). Voulu : y montrer aussi « Le téléchargement annulé finit de s'arrêter : « %s » passe juste après. » (phrase déjà dans `p_35.json`). La notification, elle, le dit dans les deux cas.

## Limites connues

- Accordeur : un parasite hors secteur, exactement une octave sous la note, donne le même signal qu'une note grave faible ; il peut encore être lu une octave trop bas. Un ronflement très fort (environ un tiers de la note ou plus) peut aussi encore tromper.
- S-30-3 : la chanson est reconnue à son nom ; un fichier renommé, téléphone plein, est encore séparé à nouveau.
- S-28a-3 : la liste et tout ce qui lit une chanson pendant le calcul (quelques secondes par ancienne chanson, durée non mesurée sur un téléphone) montrent encore l'ancien tempo ; le nouveau vient à la lecture suivante. Pour l'avoir sans rouvrir : dans `RemixViewModel.kt` (hors liste), relire la liste quand le calcul finit.
- S-28a-3 : une ancienne chanson choisie à nouveau attend ce calcul avant de s'ouvrir, sans annulation pendant ces secondes : voulu, elle s'ouvre ainsi avec le bon tempo.
- S-85-1 : la correction vaut quand la partie montrée est celle qu'on entend. Si une autre partie est montrée, une piste vide ajoutée y amène encore le son, comme avant : une prise de mélodie en a besoin. Et quand c'est la même partie, la toute première prise sur une piste neuve ne fait plus boucler la partie : la chanson continue, comme pour une prise sur une mélodie déjà là (non couvert par un test).
- S-88-3 : le calcul est testé (`Slicer`), pas son branchement dans `detectSlices()` : hors du téléphone, la recherche d'attaques native ne rend rien.
- Écrans : aucune mise en page ne change ; la notification se lit par son test, pas par une capture.

## Vérifications

- Rouge vu une fois, pas de ce lot : `C18t30NotificationGenererTest#theGenerationModelsNotificationDoesNotOpenTheRemixPage` (« no notification at all »). Course du test : le travail finit avant que la notification soit lue. Prouvé sur la base dd0573e048 en ralentissant `onStartCommand` de 0,5 s : même échec. Rejoué cinq fois sur ce lot : vert.
- Régression de ce lot, trouvée par le self-test et corrigée : `Tour4AppProofTest#aMelodyTakeAfterTheBarLineGoesToThePartShown` et `#aMelodyTakeAcrossTheBarLineKeepsItsThreeNotes`, rouges à cause de la première correction de S-85-1 (rouges 2 fois sur 2 ici, verts 2 fois sur 2 sur la base). Rouge 5a0f406757, vert 1d7e03a8b1.
- Mineurs de la relecture corrigés au même moment : chanson abandonnée qui restait sur « Lecture de… », raison de l'attente aussi dite pour le modèle de sons, téléphone plein qui relançait l'analyse du tempo à chaque lecture de la liste. Le premier a son test ; les autres non. La raison dite est « annulée » même quand c'est Android qui a arrêté la séparation.
- `P35*`, `Tour4AppProofTest`, `C18t30*`, `C18t49*`, `C18t28a*`, `SeparationService*`, `StemStore*`, `Generation*` : verts sur 1d7e03a8b1.
- `:project-model:test` en entier : 2 468 tests, aucun rouge (modèle et textes inchangés depuis).
- `scripts/bench/garde-transverse.sh` : VERT (48 classes, 757 tests), rejouée sur 1d7e03a8b1.
- `scripts/bench/selftest.sh` : vert sur 42699ccb9b (401 verts, 0 rouge, 168 sautés).
