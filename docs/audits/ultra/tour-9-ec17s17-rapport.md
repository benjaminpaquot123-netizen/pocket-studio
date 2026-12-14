# Tour 9, lot EC17S17 : rapport (branche de paquet `eq/tour-9-ec17s17`)

Branche `eq/tour-9-ec17s17`, depuis `eq/ec17-s17` (ae27b0f6), intégration `ccr-80af1a1b-mn0wec` (3d636267) fusionnée. Détail du lot : `docs/audits/ultra/tour-9-ec17-s17-rapport.md`.

- t6-ec17 (Remix, page courte à 200 %) : la carte de la chanson garde son « Découper ce que je veux » (`RemixScreen.kt`). Rouge puis vert : `Ec17ThumbRowAfterSeparationTest`.
- t9-s17 (tuto ch.5 detroit, lead_do) : déjà fait côté appli, `S17TutoRollBringsDottedTest` vert d'emblée (les notes pointillées viennent en vue, une note touchée fait passer de 10 à 9).
- Oracle du rejeu t9-s17 réécrit (faute de l'oracle, pas de l'appli) : voir « rejeu changé » plus bas.

tests: com.pocketstudio.app.remix.Ec17ThumbRowAfterSeparationTest com.pocketstudio.app.synth.S17TutoRollBringsDottedTest com.pocketstudio.app.remix.F53bCutAtThumbTest
fichiers: app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt app/src/test/java/com/pocketstudio/app/remix/Ec17ThumbRowAfterSeparationTest.kt app/src/test/java/com/pocketstudio/app/synth/S17TutoRollBringsDottedTest.kt scripts/bench/rejeu-defauts.sh docs/audits/ultra/rejeux/ docs/audits/ultra/banc/BANC-REJEUX.md docs/audits/ultra/tour-9-ec17s17-rapport.md docs/audits/ultra/tour-9-ec17s17-relecture.md docs/audits/ultra/tour-9-ec17-s17-rapport.md docs/audits/ultra/tour-9-ec17-s17-relecture.md docs/audits/ultra/tour-9-banc-rejeux-rapport.md docs/audits/ultra/tour-9-banc-rejeux-relecture.md

rejeu changé : t9-s17-glisse-pointille : l'oracle venait d'un siège à 2 notes restantes (« Falta tocar 1 ») et son glissé visait un bouton « Continuar lendo » absent après l'amenée tuto:detroit:5, où il en reste 10 ; nouveaux gestes (tuto_need, tuto_notes_left, toucher la première note pointillée Lá3 à 108 648), nouvel oracle « Faltam tocar 9 notas pontilhadas », absent « Faltam tocar 10 notas pontilhadas » ; même chemin que S17TutoRollBringsDottedTest.

## Verdicts des rejeux (rejeu-defauts.sh, intégration + eq/tour-9-bancrejeux + ce lot)

t6-ec17-un-bout-courbe : oracle tenu
t9-s17-glisse-pointille : oracle tenu

## Chemins

- chemin: Remix, page courte à 200 %, carte de la chanson | test: Ec17ThumbRowAfterSeparationTest#theSongsCardOffersItsCutAt200
- chemin: Remix, page normale, rangée du pouce | test: F53bCutAtThumbTest#cutIsAtTheThumbInFrench
- chemin: tuto ch.5 detroit, rouleau, notes pointillées | test: S17TutoRollBringsDottedTest#theDottedNotesComeInSightAndTakeTheTouch

Ce qui n'est pas vert : rien de connu (selftest du banc combiné : voir le message de fin).
