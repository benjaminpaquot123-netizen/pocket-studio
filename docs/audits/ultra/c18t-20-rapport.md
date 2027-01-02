# C18T-20 : prises du Live (rapport)

Base : `eq/c18t-13` 7f23caf37, `eq/c18t-05` c09224b9f et l'intégration fusionnées. Branche : `eq/c18t-20`. Tout est « tenté » (pas encore constaté par un testeur neuf). Choix : `docs/decisions/c18t-20.md`.

tests: *C18t20LiveBriqueTest *C18t20LiveCoupeeTest *C18t20LiveCoupsTest *C18t20LiveForceTest *C18t20LivePadsTest *C18t20LivePriseTest *C18t20LiveRetourTest *C18t20LiveSonTest
fichiers: app/src/main/java/com/pocketstudio/app/audio/PadBounce.kt app/src/main/java/com/pocketstudio/app/padlive/PadLiveController.kt app/src/main/java/com/pocketstudio/app/padlive/PlayedTake.kt app/src/main/java/com/pocketstudio/app/rhythm/ProjectOpening.kt app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt app/src/test/java/com/pocketstudio/app/C18t20LiveCoupsTest.kt app/src/test/java/com/pocketstudio/app/C18t20LiveForceTest.kt app/src/test/java/com/pocketstudio/app/C18t20LivePriseTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t20LiveBriqueTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t20LiveCoupeeTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t20LivePadsTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t20LiveRetourTest.kt app/src/test/java/com/pocketstudio/app/padlive/C18t20LiveSonTest.kt docs/audits/ultra/c18t-20-rapport.md docs/audits/ultra/c18t-20-relecture.md docs/decisions/c18t-20.md project-model/src/main/kotlin/com/pocketstudio/model/LivePadTake.kt project-model/src/main/kotlin/com/pocketstudio/model/PadLive.kt project-model/src/main/kotlin/com/pocketstudio/model/Performance.kt project-model/src/main/resources/i18n/ar/c18t_20.json project-model/src/main/resources/i18n/de/c18t_20.json project-model/src/main/resources/i18n/en/c18t_20.json project-model/src/main/resources/i18n/es/c18t_20.json project-model/src/main/resources/i18n/hi/c18t_20.json project-model/src/main/resources/i18n/id/c18t_20.json project-model/src/main/resources/i18n/it/c18t_20.json project-model/src/main/resources/i18n/ja/c18t_20.json project-model/src/main/resources/i18n/ko/c18t_20.json project-model/src/main/resources/i18n/nl/c18t_20.json project-model/src/main/resources/i18n/pl/c18t_20.json project-model/src/main/resources/i18n/pt-BR/c18t_20.json project-model/src/main/resources/i18n/tr/c18t_20.json project-model/src/main/resources/i18n/zh-CN/c18t_20.json project-model/src/test/kotlin/com/pocketstudio/model/LivePadTakeTest.kt
fichiers: app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt project-model/src/main/resources/i18n/*/c18t_05.json project-model/src/main/resources/i18n/*/c18t_13.json

Ligne ajoutée le 2026-12-24 par PRÉPA-50 à la demande du chef : ces fichiers sont dans la branche par ses fusions (textes et écrans d'autres lots, intégration), aucun commit du lot ne les écrit.

## Défauts

corrige: C18-live-74 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t20LivePadsTest#aTakeRefusedByTheBricksIsKept
corrige: C18-live-03 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t20LivePriseTest#aLoopWaitingWhenRecordIsPressedIsInTheTake
corrige: C18-live-04 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t20LiveCoupeeTest#aTakeTheAppCouldNotFinishKeepsItsPadsOrSaysSo
corrige: C18-live-125 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t20LiveForceTest#aLoopInItsMiddleWhenTheTakeStartsKeepsItsPlace
corrige: C18-live-02 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t20LivePriseTest#aPadClearedDuringATakeKeepsWhatItPlayed
corrige: C18-live-95 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t20LiveBriqueTest#aTakeOfFiveBarsIsHeardWhole
corrige: C18-live-47 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t20LivePriseTest#aHitOfTheSameGroupIsNotPlayedAgain
corrige: C18-live-131 | gravité: moyen
corrige: C18-live-87 | gravité: moyen
corrige: C18-live-05 | gravité: moyen
corrige: C18-live-06 | gravité: moyen
corrige: C18-live-09 | gravité: moyen
corrige: C18-live-14 | gravité: mineur
corrige: V1-230 | gravité: mineur
corrige: C18-live-134 | gravité: mineur

Phrases d'acceptation :

- C18-live-74 : « Si ma prise ne peut pas être rangée, l'appli me le dit et je l'ai encore. » (C18t20LivePadsTest#aTakeRefusedByTheBricksIsKept)
- C18-live-03 : « Toute boucle entendue pendant la prise est dans la prise. » (C18t20LivePriseTest#aLoopWaitingWhenRecordIsPressedIsInTheTake)
- C18-live-04 : « L'appli s'arrête en pleine prise : à la réouverture, les pads que j'ai joués y sont (au pire, l'appli me dit qu'ils manquent). » (C18t20LiveCoupeeTest#aTakeTheAppCouldNotFinishKeepsItsPadsOrSaysSo)
- C18-live-125 : « Ma prise garde les boucles déjà lancées là où je les entendais. » (C18t20LiveForceTest#aLoopInItsMiddleWhenTheTakeStartsKeepsItsPlace)
- C18-live-02 : « Ce que j'ai joué pendant la prise y est, même si j'ai vidé le pad ensuite. » (C18t20LivePriseTest#aPadClearedDuringATakeKeepsWhatItPlayed)
- C18-live-95 : « Ma prise mise dans une brique tourne en entier, sans rien couper ni ajouter, qu'elle dure 3, 5 ou 8 mesures. » (C18t20LiveBriqueTest#aTakeOfFiveBarsIsHeardWhole)
- C18-live-47 : « Le groupe fait ce que son texte annonce. » (C18t20LivePriseTest#aHitOfTheSameGroupIsNotPlayedAgain)
- C18-live-131 : « Une boucle déjà lancée garde dans ma prise la force avec laquelle je l'ai frappée. » (C18t20LiveForceTest#aLoopStruckSoftlyBeforeTheTakeKeepsItsStrength)
- C18-live-87 : « Un coup entendu avant le début de la prise n'est pas dans la prise. » (C18t20LiveCoupsTest#hitsPlayedBeforeTheTakeBeginsAreNotInIt)
- C18-live-05 : « J'annule une prise pendant que ses pads s'écrivent : rien n'en revient, et « Rétablir » la rend. » (C18t20LiveRetourTest#undoWhileTheTrackIsWrittenTakesAllAwayToo)
- C18-live-06 : « J'annule ma prise par ↶ : l'écran ne dit plus qu'elle est gardée. » (C18t20LiveRetourTest#aTakeUndoneIsNoLongerSaidWritten)
- C18-live-09 : « Ma nouvelle version ne joue que ce que j'y ai joué ; les pads de la prise d'avant ne se perdent pas, ↶ les rend. » (C18t20LiveCoupeeTest#aNewVersionWithoutPadsDoesNotPlayThePadsOfTheTakeBefore)
- C18-live-14 : « L'appli ne m'annonce la fin de la prise que si elle va vraiment s'arrêter. » (C18t20LivePriseTest#replacingALongSongDoesNotSayTheSongIsFull)
- V1-230 : « J'enregistre 7 mesures : la boucle fait 7 mesures, ou la mesure 8 est remplie. » (C18t20LiveBriqueTest#aTakeOfSevenBarsLoopsOverSeven)
- C18-live-134 : « Un son que je pose pendant la préparation d'un pack y est encore après, ou l'appli me dit d'attendre. » (C18t20LiveSonTest#aSoundPutWhileThePackIsPreparedStays)

## Chemins

chemin: Pad Live, prise rangée dans une brique, refus | test: C18t20LivePadsTest#aTakeRefusedByTheBricksIsKept
chemin: Live, ● pendant qu'une boucle attend son départ | test: C18t20LivePriseTest#aLoopWaitingWhenRecordIsPressedIsInTheTake
chemin: Live, appli fermée en pleine prise, réouverture | test: C18t20LiveCoupeeTest#aTakeTheAppCouldNotFinishKeepsItsPadsOrSaysSo
chemin: Live, boucle déjà lancée avant ● | test: C18t20LiveForceTest#aLoopInItsMiddleWhenTheTakeStartsKeepsItsPlace
chemin: Live, pad vidé pendant la prise | test: C18t20LivePriseTest#aPadClearedDuringATakeKeepsWhatItPlayed
chemin: Pad Live, prise de 5 mesures dans une brique | test: C18t20LiveBriqueTest#aTakeOfFiveBarsIsHeardWhole
chemin: Pad Live, deux pads du même groupe | test: C18t20LivePriseTest#aHitOfTheSameGroupIsNotPlayedAgain
chemin: Live, boucle frappée doucement avant ● | test: C18t20LiveForceTest#aLoopStruckSoftlyBeforeTheTakeKeepsItsStrength
chemin: Live, coup joué avant le début de la prise | test: C18t20LiveCoupsTest#hitsPlayedBeforeTheTakeBeginsAreNotInIt
chemin: Live, ↶ pendant « Écriture des pads live… » | test: C18t20LiveRetourTest#undoWhileTheTrackIsWrittenTakesAllAwayToo
chemin: Live, ↶ après une prise | test: C18t20LiveRetourTest#aTakeUndoneIsNoLongerSaidWritten
chemin: Live, « Nouvelle version » sans pads | test: C18t20LiveCoupeeTest#aNewVersionWithoutPadsDoesNotPlayThePadsOfTheTakeBefore
chemin: Live, remplacer un long morceau | test: C18t20LivePriseTest#replacingALongSongDoesNotSayTheSongIsFull
chemin: Pad Live, prise de 7 mesures dans une brique | test: C18t20LiveBriqueTest#aTakeOfSevenBarsLoopsOverSeven
chemin: Pad Live, son posé pendant la préparation d'un pack | test: C18t20LiveSonTest#aSoundPutWhileThePackIsPreparedStays
chemin: Pad Live, prise de 3 mesures dans une brique | test: C18t20LiveBriqueTest#aTakeOfThreeBarsLoopsWithoutAHole
chemin: Live, nouvelle version jouée pendant l'écriture des pads de la prise d'avant | test: C18t20LiveRetourTest#aNewVersionPlayedWhileThePadsOfTheTakeBeforeAreWrittenKeepsItsOwn
chemin: Live, prise « à la suite » jouée pendant cette écriture, puis ↶ d'une autre modification | test: C18t20LiveRetourTest#aTakeWrittenAfterDoesNotLoseThePadsOfTheTakeBefore
chemin: Live, nouvelle version pendant l'écriture des pads, puis ↶ de cette version | test: C18t20LiveRetourTest#aNewVersionPlayedWhileThePadsOfTheTakeBeforeAreWrittenKeepsItsOwn
chemin: Live, ↶ de la deuxième prise pendant l'écriture des pads de la première, puis ↷ | test: C18t20LiveRetourTest#thePadsOfATakeWrittenLateLeaveRedoAlone
chemin: Live, dernière piste audio prise pendant l'écriture des pads | test: C18t20LiveRetourTest#noAudioTrackLeftWhenThePadsAreWrittenIsSaid
chemin: Live, boucle en route remplacée par un son plus court | test: C18t20LivePriseTest#aShorterSoundPutOnALoopPlayingIsInTheTakeAtOnce
chemin: Live, boucle en route remplacée par un son plus long | test: C18t20LivePriseTest#aLongerSoundPutOnALoopPlayingComesWhenItIsHeard

## Preuves

- Avant correction (160aa8991) : 23 tests C18t20 joués, 16 rouges, 7 témoins verts. Après : tous verts.
- Deux relectures neuves ont trouvé quatre graves de plus (pads de deux prises écrits en même temps, ↶ et ↷ pendant l'écriture, son remplacé par un autre de longueur différente) : chacun a eu son test rouge, puis sa correction.
- Classes voisines rejouées sur ff4a2f0df : vertes (prises, export, Live, Pad Live, plages, captures ScreenshotTest).
- Sur ff4a2f0df : self-test vert (391 verts, 0 rouge) ; `*CaptureMatrix*` verts ; garde-transverse (48 classes, 754 tests) : rouge pour les deux seuls rouges hérités ci-dessous.
- `:project-model:test` en entier : 1717 tests, un seul rouge, hérité.
- Déjà faits : aucun des 15.
- Ancien test qui exigeait le défaut : `LivePadTakeTest#aPadStoppedBeforeItStartsLeavesNothingAndNothingPastTheEnd` voulait qu'une boucle lancée avant ● compte du début de la prise ; il demande maintenant la ligne où elle est vraiment partie (C18-live-125).
- Hors liste : `padlive/PadLiveScreen.kt` n'a que la résolution d'un conflit de fusion avec l'intégration, les deux côtés gardés (`SOUNDS_LAND_MS`, `padWithRoom`).

## Rouges hérités

- `I18nCatalogTest.noTranslationIsLeftUnused` : 8 clés orphelines d'autres lots (home ×5, record « Enregistrer les boutons », padlive « Prêt : ça part à la mesure », ultra1_export « Enregistrer ce que je joue sur la 303 »). Aucune de `c18t_20`.
- `Tour8KeyboardBigFontTest#phone360At200` (réparé par le lot C18T-10).

## Non prouvé, restes

- Aucune écoute sur téléphone ni avec le vrai moteur : tests JVM, moteur remplacé.
- `#theVersionBeforeATakeComesBackWithoutItsPads` (test de recherche, non copié) reste rouge : « à trancher avec C18-live-09 », la piste doit voyager avec sa version (`SongVersions.kt`, hors liste).
- « Tout couper » laisse sonner les coups déjà partis dans la prise : l'ancien test l'exige.
- Anciens, hors phrases : projet fermé pendant « Écriture des pads live… » après « Fin », pads perdus sans le dire ; chaque nouvelle version avec pads prend une piste audio de plus sur 8 ; un son de pad illisible est sauté sans le dire ; la longueur seule d'une boucle changée pendant la prise n'est pas suivie ; les pads d'un contrôleur hors de Pad Live n'ont pas la coupure de groupe.
- Un simple réglage changé sur un son de la page pendant la préparation d'un pack part avec ce son : le pack remplace la page.
- Mineurs de la dernière relecture, laissés : `c18t-20-relecture.md`, « Constats » (nom de fichier d'un pad rechargé dans « Pistes séparées », un seul son illisible non dit à la réouverture, notice « sur la piste audio » quand la prise est déjà remplacée, courses de quelques millisecondes, longue « Fin » d'un pad vidé, deux preuves à renforcer).
