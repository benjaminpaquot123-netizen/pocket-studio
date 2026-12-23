# Rapport du lot REP-COUPE (2026-12-22)

État : « tenté » (un testeur neuf le constatera).

tests: *RepCoupe*, com.pocketstudio.app.remix.*, *Coquille2SeatTest
fichiers: app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt, app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt, app/src/main/java/com/pocketstudio/app/remix/CutWave.kt, app/src/main/java/com/pocketstudio/app/remix/CutModel.kt, project-model/src/main/resources/i18n/*/rep_coupe.json, app/src/test/java/com/pocketstudio/app/remix/RepCoupePanelTest.kt, app/src/test/java/com/pocketstudio/app/remix/RepCoupeCutTest.kt, app/src/test/java/com/pocketstudio/app/remix/RepCoupeSongKeepsPlayingTest.kt

## Tentés (rouge puis vert)
- T12-52 : à 130 % sur 360 × 480 dp, les quatre haut-parleurs sont entiers à l'arrivée.
  chemin: Remix, chanson dans le projet | test: RepCoupePanelTest#theFourSpeakersAreSeenOnArrival
- T15-R12 : le bout choisi reste quand on change de piste, même vers une piste qui avait le sien ; ce dernier n'est pas touché tant qu'on regarde, et reste à l'atelier ensuite.
  chemin: Remix, Découper, Un bout | test: RepCoupeCutTest#anotherTrackKeepsMyPiece
- T15-R14 (« Coupée » à l'arrêt) : « À l'arrêt » tant que rien ne joue.
  chemin: Remix, chansons séparées | test: RepCoupePanelTest#noPartIsSaidMutedWhileNothingWasListenedTo
- T15-R16 : une ligne nomme les pistes coupées.
  chemin: Remix, chanson dans le projet | test: RepCoupePanelTest#aMutedVoiceIsSaid
- CMA-07 : aucun pixel de la ligne orange dans la règle des mesures.
  chemin: Remix, Découper, Un bout | test: RepCoupeCutTest#thePlayHeadLeavesTheRulerToItsNumbers

## Déjà faits (vert d'emblée, le test est la preuve)
- T15-R8 : chemin: Remix, tempo | test: RepCoupePanelTest#theTempoSwitchSaysWhatItDoesInSpanish
- T15-R14 (« ← » au premier appui) : chemin: Remix, Découper | test: RepCoupeCutTest#theArrowClosesAtTheFirstTouch
- T15-R2 : chemin: Remix, Découper | test: RepCoupeSongKeepsPlayingTest#cuttingTheProjectsSongMutesNothing
- T15-R7 : chemin: Remix, Découper, Un bout | test: RepCoupeCutTest#barsAndSecondsAgree (preuve partielle : mesures et secondes du bout ; les autres écrans de l'atelier, hors liste, non comparés)
- T15-R11 : chemin: Remix, placement | test: RepCoupePanelTest#onlyPartsOfTheSongAreNamed (preuve partielle : les places calculées, pas la phrase à l'écran)
- DIALOG-20 : chemin: Remix, pt-BR 200 % | test: RepCoupePanelTest#theSentenceOverTheButtonReadsWhole
- CMA-01 : chemin: Remix, Découper, arabe 130 % | test: RepCoupeCutTest#theButtonsReadWholeInArabic

## Non pris
- T15-R10 : le code est dans `RhythmViewModel.kt` et le Live, hors de la liste du lot.
- SONS-12 : proposé à l'abandon (la pastille ne sert pas à Benjamin).

Clés orphelines : aucune (I18nCatalogTest vert en entier).

## Restes mineurs connus (T15-R12)
- Un envoi refusé depuis une piste seulement regardée y pose quand même le passage (l’ancien bout reste à l’atelier).
- Après « Annuler » sur une autre piste, déplacer son bout revenu peut en faire un second à l’atelier : un double, jamais une perte.
