# Lot C18T-61 : écrire, coller, annuler (rapport)

Branche `eq/c18t-61`, base `eq/base-c18t` ddcdae61 avec `eq/c18t-18` 5cf21c4d. Rouge 348ca6b1, vert e67d86f1 ; après la première relecture neuve : rouge puis vert 2a3349c8 ; 21ac48f3 ne change qu'un commentaire de test et une phrase de décision. Tout est « tenté » : pas encore constaté par un testeur neuf.

- Tentés : les 7 défauts de la fiche. Déjà faits : aucun. Non pris : la moitié `removeTake` de C18-rythme-82 (RhythmViewModel, hors lot).
- Rouge prouvé avant correction : 9 tests sur 14 côté modèle, 5 sur 10 côté appli (le journal de l'appli ne garde que le nombre, pas les noms) ; puis 3 sur 18 côté modèle pour les cas de la relecture. `aCopyPastTheLoopsEndIsStillLost` et les témoins `control_` étaient verts d'emblée.
- Première relecture neuve (61fe0044) : 1 grave venu du lot (un accord tenu sur plusieurs mesures ne comptait que pour une), réparé ; deux boutons qui font naître chacun leur courbe demandaient encore 5 ↶, réparé aussi (2). Deuxième (2a3349c8) : 0 bloquant, 0 grave, 1 moyen, 3 mineurs.
- Après le pré-vol, 5 tests de plus côté appli (4 chemins qui n'étaient prouvés qu'au modèle, et un témoin), rejoués avec les anciens fichiers du modèle : 8 rouges sur 15 avant le lot (noms et messages lus), 2 sur 15 avant la seconde correction (accord tenu, deux courbes), 15 sur 15 verts maintenant. Aucun code de l'appli n'a changé pour eux.
- C18-rythme-82 est prouvé par deux prises dans l'appli de test (« ● Enregistrer » puis arrêt, touchés à l'écran), partie 1 puis partie 2 ; la note, sa place dans la mesure et le changement de partie sont donnés par le test, sans moteur audio ni vrai téléphone.

## Restent, non réparés

1. **« Coller » peut enlever la dernière note de la mesure copiée** (moyen) : si elle déborde sur la mesure suivante et que la première note collée a la même hauteur (808, basse), quand aucune autre mesure n'est libre en vue. C'est la phrase demandée (C18-rythme-156) qui rencontre `pasteReplacing` de `PianoRoll.kt` (F47), hors de la liste du lot. Un ↶ rend la note. Piste : dans `PianoRoll.kt`, raccourcir la note qui déborde au lieu de l'enlever.
2. **« Refaire » ou « Enlever » dans une seconde partie** (moyen, hors lot : `removeTake`) : la partie finit vide au lieu de rejouer la mélodie prise ailleurs. Le ↶ ordinaire rend tout.
3. Un seul mouvement très bref qui fait naître la courbe laisse 3 étapes (comme avant), et un bouton arrêté plus de 600 ms recommence une étape.
4. « Couper » touché entre deux boutons, le second neuf ou reposé, se fond avec leur geste (tout en moins de 600 ms ; voir la décision).
5. Trois boutons tournés à moins de 600 ms du départ d'une prise : l'annulation peut garder une étape de trop. Quasi théorique ; le départ reste atteint.
6. « Humaniser » sur une partie seulement d'un accord la décale encore du reste, comme avant.

## Fin de lot

- Lot : 15 tests côté appli, 18 côté modèle, verts. Anciens tests des fichiers touchés verts.
- `:project-model:test` entier sur 2a3349c8 : 1728 tests, 1 sauté, 1 rouge hérité, `I18nCatalogTest.noTranslationIsLeftUnused` (7 clés d'autres lots : home, record, ultra1_export).
- Garde transverse : 48 classes, 754 tests ; 2 rouges hérités, le même `I18nCatalogTest` et `Tour8KeyboardBigFontTest#phone360At200` (réparé par C18T-10).
- Self-test sur 21ac48f3 (seuls des tests et des textes ont changé depuis) : 391 verts, 0 rouge, 168 sautés.
- Aucun texte ni écran changé : ni catalogue i18n ni capture. Clés orphelines du lot : aucune.

tests: *C18t61RollTest *C18t61UndoTest *C18t61SecondPartTest *C18t18RollTest *F47PasteTest *SimpleMelodyTest
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/History.kt project-model/src/main/kotlin/com/pocketstudio/model/NoteEdits.kt project-model/src/main/kotlin/com/pocketstudio/model/SimpleMelody.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t61ModelTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t61RollTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t61UndoTest.kt app/src/test/java/com/pocketstudio/app/nav/C18t61SecondPartTest.kt docs/decisions/c18t-61.md docs/audits/ultra/c18t-61-rapport.md docs/audits/ultra/c18t-61-relecture.md
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt project-model/src/main/resources/i18n/*/c18t_01.json project-model/src/main/resources/i18n/*/c18t_10.json project-model/src/main/resources/i18n/*/c18t_18.json

Ligne ajoutée le 2026-12-24 par PRÉPA-50 à la demande du chef : ces fichiers sont dans la branche par ses fusions (textes d'autres lots), aucun commit du lot ne les écrit.

## Chemins

chemin: Mode simple, Ma mélodie, morceau coupé | test: C18t61UndoTest#myMelodyIsHeardWhenTheSongsMelodyIsMuted
chemin: Mode simple, Ma mélodie enregistrée dans une seconde partie | test: C18t61SecondPartTest#aMelodyTakenInTheSecondPartIsHeardInIt
chemin: Piano roll, Copier puis Coller, dernière note qui déborde | test: C18t61RollTest#aBarWhoseLastNoteRingsOnIsPastedOnTheNextBar
chemin: Piano roll, Copier un accord tenu plusieurs mesures | test: C18t61RollTest#aChordHeldOverTwoBarsIsPastedAfterThem
chemin: Piano roll, Dupliquer sur une note déjà là | test: C18t61RollTest#duplicatingOntoTheSameNoteDoesNotAskForALongerLoop
chemin: Piano roll, Humaniser, piste en arpège | test: C18t61RollTest#anArpeggioGoesOnAfterHumaniser
chemin: Bouton glissé pendant l'enregistrement de sa courbe, ↶ | test: C18t61UndoTest#aDragThatDrawsACurveIsUndoneInTwoTouchesAtMost
chemin: 303, deux boutons tournés ensemble, ↶ | test: C18t61UndoTest#twoKnobsOfTheAcidTurnedTogetherAreUndoneInTwoTouchesAtMost
chemin: Deux boutons qui font naître leur courbe, ↶ | test: C18t61UndoTest#twoKnobsThatDrawTheirCurvesAreUndoneInTwoTouchesAtMost

Dans les lignes suivantes, « gêne » du tri = moyen et « détail » = mineur (mots admis par le portail).

corrige: C18-rythme-82 | gravité: grave | rejeu impossible : défaut trouvé par un test du modèle, aucun siège ne l'a joué, et il s'entend sans rien écrire à l'écran (un rejeu ne juge que du texte) ; preuve par C18t61SecondPartTest#aMelodyTakenInTheSecondPartIsHeardInIt, rouge puis vert
corrige: C18-rythme-286 | gravité: moyen
corrige: C18-rythme-156 | gravité: moyen
corrige: C18-rythme-158 | gravité: moyen
corrige: C18-rythme-208 | gravité: moyen
corrige: C18-rythme-445 | gravité: moyen
corrige: C18-rythme-157 | gravité: mineur
