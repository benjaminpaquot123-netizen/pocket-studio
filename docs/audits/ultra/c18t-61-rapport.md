# Lot C18T-61 : écrire, coller, annuler (rapport)

Branche `eq/c18t-61`, base `eq/base-c18t` ddcdae61 avec `eq/c18t-18` 5cf21c4d. Rouge 348ca6b1, vert e67d86f1 ; après la première relecture neuve : rouge puis vert 2a3349c8 ; 21ac48f3 ne change qu'un commentaire de test et une phrase de décision. Tout est « tenté » : pas encore constaté par un testeur neuf.

- Tentés : les 7 défauts de la fiche. Déjà faits : aucun. Non pris : la moitié `removeTake` de C18-rythme-82 (RhythmViewModel, hors lot).
- Rouge prouvé avant correction : 9 tests sur 14 côté modèle, 5 sur 10 côté appli (le journal de l'appli ne garde que le nombre, pas les noms) ; puis 3 sur 18 côté modèle pour les cas de la relecture. `aCopyPastTheLoopsEndIsStillLost` et les témoins `control_` étaient verts d'emblée.
- Première relecture neuve (61fe0044) : 1 grave venu du lot (un accord tenu sur plusieurs mesures ne comptait que pour une), réparé ; deux boutons qui font naître chacun leur courbe demandaient encore 5 ↶, réparé aussi (2). Deuxième (2a3349c8) : 0 bloquant, 0 grave, 1 moyen, 3 mineurs.
- C18-rythme-82 est prouvé au modèle seulement, pas par une vraie prise au micro ou au clavier.

## Restent, non réparés

1. **« Coller » peut enlever la dernière note de la mesure copiée** (moyen) : si elle déborde sur la mesure suivante et que la première note collée a la même hauteur (808, basse), quand aucune autre mesure n'est libre en vue. C'est la phrase demandée (C18-rythme-156) qui rencontre `pasteReplacing` de `PianoRoll.kt` (F47), hors de la liste du lot. Un ↶ rend la note. Piste : dans `PianoRoll.kt`, raccourcir la note qui déborde au lieu de l'enlever.
2. **« Refaire » ou « Enlever » dans une seconde partie** (moyen, hors lot : `removeTake`) : la partie finit vide au lieu de rejouer la mélodie prise ailleurs. Le ↶ ordinaire rend tout.
3. Un seul mouvement très bref qui fait naître la courbe laisse 3 étapes (comme avant), et un bouton arrêté plus de 600 ms recommence une étape.
4. « Couper » touché entre deux boutons, le second neuf ou reposé, se fond avec leur geste (tout en moins de 600 ms ; voir la décision).
5. Trois boutons tournés à moins de 600 ms du départ d'une prise : l'annulation peut garder une étape de trop. Quasi théorique ; le départ reste atteint.
6. « Humaniser » sur une partie seulement d'un accord la décale encore du reste, comme avant.

## Fin de lot

- Lot : 10 tests côté appli, 18 côté modèle, verts. Anciens tests des fichiers touchés verts.
- `:project-model:test` entier sur 2a3349c8 : 1728 tests, 1 rouge hérité, `I18nCatalogTest.noTranslationIsLeftUnused` (7 clés d'autres lots : home, record, ultra1_export).
- Garde transverse : 48 classes, 754 tests ; 2 rouges hérités, le même `I18nCatalogTest` et `Tour8KeyboardBigFontTest#phone360At200` (réparé par C18T-10).
- Self-test sur 21ac48f3 : 391 verts, 0 rouge, 168 sautés.
- Aucun texte ni écran changé : ni catalogue i18n ni capture. Clés orphelines du lot : aucune.

tests: *C18t61RollTest *C18t61UndoTest *C18t18RollTest *F47PasteTest *SimpleMelodyTest
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/History.kt project-model/src/main/kotlin/com/pocketstudio/model/NoteEdits.kt project-model/src/main/kotlin/com/pocketstudio/model/SimpleMelody.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t61ModelTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t61RollTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t61UndoTest.kt docs/decisions/c18t-61.md docs/audits/ultra/c18t-61-rapport.md docs/audits/ultra/c18t-61-relecture.md

## Chemins

chemin: Mode simple, Ma mélodie, morceau coupé | test: C18t61UndoTest#myMelodyIsHeardWhenTheSongsMelodyIsMuted
chemin: Mode simple, Ma mélodie enregistrée dans une seconde partie | test: C18t61ModelTest#aMelodyRecordedInASecondPartIsHeardInIt
chemin: Piano roll, Copier puis Coller, dernière note qui déborde | test: C18t61RollTest#aBarWhoseLastNoteRingsOnIsPastedOnTheNextBar
chemin: Piano roll, Copier un accord tenu plusieurs mesures | test: C18t61ModelTest#aChordHeldOverSeveralBarsCountsThemAll
chemin: Piano roll, Dupliquer sur une note déjà là | test: C18t61RollTest#duplicatingOntoTheSameNoteDoesNotAskForALongerLoop
chemin: Piano roll, Humaniser, piste en arpège | test: C18t61ModelTest#aHumanisedChordStillPlaysItsArpeggio
chemin: Bouton glissé pendant l'enregistrement de sa courbe, ↶ | test: C18t61UndoTest#aDragThatDrawsACurveIsUndoneInTwoTouchesAtMost
chemin: 303, deux boutons tournés ensemble, ↶ | test: C18t61UndoTest#twoKnobsOfTheAcidTurnedTogetherAreUndoneInTwoTouchesAtMost
chemin: Deux boutons qui font naître leur courbe, ↶ | test: C18t61ModelTest#twoKnobsThatMakeTheirCurvesAreOneGesture

Dans les lignes suivantes, « gêne » du tri = moyen et « détail » = mineur (mots admis par le portail).

corrige: C18-rythme-82 | gravité: grave
corrige: C18-rythme-286 | gravité: moyen
corrige: C18-rythme-156 | gravité: moyen
corrige: C18-rythme-158 | gravité: moyen
corrige: C18-rythme-208 | gravité: moyen
corrige: C18-rythme-445 | gravité: moyen
corrige: C18-rythme-157 | gravité: mineur
