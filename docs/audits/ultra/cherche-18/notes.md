# Cherche 18 : zone « notes » (synth, acid, midi, learn)

Code cherché, figé : `3d7ac8d15`. Branche `eq/cherche-notes`. Chemins sous `app/src/main/java/com/pocketstudio/app/`.
État : EN COURS (miettes ; numéros définitifs après la relecture neuve).

## Prouvés par un test rouge, pas encore relus

- « Accords » allumé après avoir joué : la touche joue encore une note seule. `synth/SynthScreen.kt:238`, `Key` ~1056. `Cherche18NotesKeysTest#chordsTurnedOnAreHeardOnTheKeys`
- « Forme d'onde » écrase aussi l'oscillateur 2. `synth/SynthScreen.kt:785`. `Cherche18NotesKeysTest#theFirstWaveLeavesTheSecondAlone` (à peser : voulu ?)
- Note hors grille glissée vers le haut : recalée dans le temps. `synth/PianoRoll.kt` ~1427. `Cherche18NotesRollTest#aNoteDraggedUpKeepsItsTime`
- Note hors gamme glissée de côté : hauteur changée. `synth/PianoRoll.kt` ~1431. `...RollTest#aNoteDraggedSidewaysKeepsItsPitch`
- Zoom + fait sortir la mesure regardée. `synth/PianoRoll.kt:497`. `...RollTest#zoomKeepsTheBarInSight`
- Sélectionner : un pincement lent vide le choix. `synth/PianoRoll.kt` ~1243. `...RollTest#aPinchKeepsTheSelection` (témoin à ajouter)
- « Dupliquer » du menu sans place : rien n'est dit. `synth/PianoRoll.kt` ~1576. `...RollTest#theMenusDuplicateSaysThereIsNoRoom`
- « Plus de place » reste après avoir allongé la boucle. `synth/PianoRoll.kt:688`. `...RollTest#plusDePlaceGoesOnceTheLoopIsLonger`
- Le choix passe à une autre piste. `synth/PianoRoll.kt` ~437, `synth/SynthScreen.kt:338`. `...RollTest#theSelectionStaysWithItsTrack` (à rejouer par le vrai chemin)

## Réfuté

- « Tout voir » puis toucher écrirait à côté : test vert.
