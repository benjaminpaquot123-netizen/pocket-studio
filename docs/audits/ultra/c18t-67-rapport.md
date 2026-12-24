# C18T-67 : ce que je joue est ce qui reste (rapport)

Base : `eq/c18t-20` 17e78667a, `eq/c18t-08` b4cab0817 et `eq/c18t-58` da768d0f2 fusionnés. Branche : `eq/c18t-67`. Tout est « tenté » (pas encore constaté par un testeur neuf). Choix : `docs/decisions/c18t-67.md`.

tests: *C18t67ShortLoopTest *C18t67LateCellTest
fichiers: app/src/main/java/com/pocketstudio/app/synth/TakeLoop.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t67LateCellTest.kt app/src/test/java/com/pocketstudio/app/synth/C18t67ShortLoopTest.kt project-model/src/main/kotlin/com/pocketstudio/model/LiveCells.kt project-model/src/main/kotlin/com/pocketstudio/model/Performance.kt project-model/src/main/kotlin/com/pocketstudio/model/PlayedMemory.kt project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideStart.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t67GuideSoundTest.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t67LiveTakeTest.kt project-model/src/test/kotlin/com/pocketstudio/model/LiveCellsTest.kt docs/decisions/c18t-67.md docs/audits/ultra/c18t-67-rapport.md docs/audits/ultra/c18t-67-relecture.md
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt project-model/src/main/resources/i18n/*/c18t_01.json project-model/src/main/resources/i18n/*/c18t_05.json project-model/src/main/resources/i18n/*/c18t_08.json project-model/src/main/resources/i18n/*/c18t_13.json project-model/src/main/resources/i18n/*/c18t_20.json

Ligne ajoutée le 2026-12-24 par PRÉPA-50 à la demande du chef : ces fichiers sont dans la branche par ses fusions (textes et écrans d'autres lots, intégration), aucun commit du lot ne les écrit.

## Défauts

corrige: C18-rythme-394 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t67LateCellTest#aCellEndedLongAfterTheLastNoteKeepsItsNotes
corrige: C18-rythme-25 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t67LiveTakeTest#keptAfterNineBarsHoldsTheNotesJustPlayed
corrige: C18-rythme-190 | gravité: moyen
corrige: C18-rythme-320 | gravité: moyen
corrige: C18-rythme-414 | gravité: moyen
corrige: C18-rythme-432 | gravité: mineur

Phrases d'acceptation :

- C18-rythme-394 : « Live : je m'arrête de jouer et finis la case plus tard, ce que j'ai joué y est ; si c'est plus long que la case, elle garde les dernières mesures jouées. » (C18t67LateCellTest#aCellEndedLongAfterTheLastNoteKeepsItsNotes)
- C18-rythme-25 : « « Garder » après plus de huit mesures garde toujours les dernières notes jouées ; ce sont les plus anciennes qui partent. » (C18t67LiveTakeTest#keptAfterNineBarsHoldsTheNotesJustPlayed)
- C18-rythme-190 : « Une prise ajoutée à la suite s'entend au niveau du morceau, même si le morceau finissait par un fondu. » (C18t67LiveTakeTest#aTakeAddedAfterAFinIsHeard)
- C18-rythme-320 : « Une prise Live garde la courbe « Sur toute la partie » telle que je l'ai entendue, jusqu'à mon geste. » (C18t67LiveTakeTest#aWholePartCurveIsKeptAsHeardUpToTheGesture)
- C18-rythme-414 : « Changer le son de la première piste coche la carte du son ; un morceau déjà commencé ne se coche pas tout seul. » (C18t67GuideSoundTest#changingTheFirstTracksSoundTicksTheCard)
- C18-rythme-432 : « Après ● au Clavier, la mélodie déjà là s'entend jusqu'au bout des 4 mesures, en 5/4 aussi. » (C18t67ShortLoopTest#aMelodyShorterThanTheBarOfFiveFourSoundsTheSameOnceGrown)

## Chemins

chemin: Live, case jouée puis finie bien plus tard | test: C18t67LateCellTest#aCellEndedLongAfterTheLastNoteKeepsItsNotes
chemin: Clavier, ● sur une mélodie d'une demi-mesure | test: C18t67ShortLoopTest#aHalfBarMelodySoundsTheSameOnceGrown
chemin: Clavier, ● sur une boucle de 4/4 en 5/4 | test: C18t67ShortLoopTest#aMelodyShorterThanTheBarOfFiveFourSoundsTheSameOnceGrown

## Preuves

- Avant correction (880d59e92) : 38 tests C18t67 joués, 25 rouges, 13 témoins verts. Après : tous verts.
- Un test du lot a été précisé dans le commit vert : `keptWhileStoppedHoldsTheLastNote` demandait un compte de notes faux pour deux notes à huit mesures pile ; il vérifie maintenant quelles notes restent.
- La relecture a trouvé un fondu dessiné en deux fois, presque muet entre les deux : test rouge, puis correction (`aFadeResumedFromNearSilenceIsStillAFade`).
- `:project-model:test` entier (sur 956ba0342) : 1795 tests, 1 rouge, hérité. Appli, classes C18t67, C18t20, Live, Take et Guide (sur 956ba0342) : 1229 tests, 1 rouge, hérité.
- Garde transverse (sur ddf822e8b) : 48 classes, 754 tests, 2 rouges hérités.
- Self-test (sur ddf822e8b) : 391 verts, 0 rouge, 0 en quarantaine, 168 sautés ; tampon écrit.
- Déjà faits : aucun des 6.
- Ancien test qui exigeait le défaut : `LiveCellsTest#padsPlayedGoIntoTheDrumCell` voulait que les coups des mesures 1 et 5 partent d'une case finie à la mesure 20. Il demande maintenant qu'ils y soient tous, phrase d'acceptation de 394 en commentaire (décision du chef).
- `I18n.kt` et les catalogues ne changent que par les deux fusions demandées (eaf90ea87, b6317ebaa) ; aucun texte neuf dans ce lot.

## Non pris

- C18-rythme-394 au micro : une case audio finie longtemps après le dernier son perd encore le début chanté. `LiveCells.micCut` compte depuis la fin du micro, et `RhythmViewModel.recordAudioCell` ne garde que la longueur de la case plus 8 secondes (`RhythmViewModel.kt`, `CellMicrophone(keepSeconds = …)`, puis `placeMicTake`). `RhythmViewModel.kt` est interdit à ce lot.

## Rouges hérités

- `I18nCatalogTest.noTranslationIsLeftUnused` : 9 clés orphelines d'autres lots (home, record, padlive, ultra1_export). Aucune de ce lot, qui n'a pas de catalogue.
- `GuideViewModelTest#theStylesSoundsComeFirstAndTheStepAgreesWithThePercent` : absent de la liste des consignes. Il cherche le mot « mélodie » ; la phrase « %s : rien à changer. Les notes laissent des silences… » de `GuideAnalyzer.kt` a été réécrite sans ce mot par C18T-01 (a18a00064). Établi par lecture de l'historique, pas rejoué sur la base.
- `Tour8KeyboardBigFontTest#phone360At200` : annoncé dans les consignes.

## Non prouvé, restes

- Aucune écoute sur téléphone ni avec le vrai moteur ; la courbe de 320 est comparée au moteur par lecture de `Engine.cpp`.
- 25, 190, 320 et 414 sont prouvés sur le modèle, pas par l'appli de bout en bout.
- Une courbe « Sur toute la partie » que je ne touche pas pendant la prise n'est pas réécrite : elle repart à chaque partie du morceau (ancien ; la phrase dit « jusqu'à mon geste »).
- Mineurs laissés : `c18t-67-relecture.md`, « Constats ».
