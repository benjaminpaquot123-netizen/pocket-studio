# Lot C18T-18 : piano roll (rapport)

Branche `eq/c18t-18`, base `eq/paquet-47` ad557a3e. Rouge f4bc372c, vert 99f4dd13 puis 7297aa2f ; après les relectures neuves : rouge 99db9d7f, vert 7a782402 ; rouge 6bb7e711, vert a28b660b. Tout est « tenté » : pas encore constaté par un testeur neuf.

- Tentés : les 13 défauts de la fiche. Déjà faits : aucun. Non pris : aucun.
- Rouge prouvé avant correction : 19 tests sur 21 côté appli et 4 sur 6 côté modèle ; les 4 autres sont des témoins verts.
- Un test a été réécrit après le rouge : `aPastePastTheLongestLoopSaysItCannotGrow` ne touchait pas la mesure 16, « Coller » choisissait donc une mesure à l'écran où tout tenait et il n'y avait rien à dire. Il la touche maintenant. Rejoué ainsi sur l'ancien code : rouge, avec le message attendu (19 rouges sur 21, comme avant).
- F47PasteTest et Tour9RollFinishTest passent sans changement.
- Limite : seuls ▲ et ▼ rendent un accord traversé. Des notes glissées au doigt sur d'autres restent réunies.
- Aussi nommées pour la lecture d'écran : les flèches de l'arpège (textes existants), hors des six boutons de la fiche.
- Captures regardées en entier, non commitées : 360, 392, 800 et 1280 dp, et 360 dp en lettres à 150 %.
- Relectures neuves : la première (bee81f7e) a trouvé 5 mineurs, trois traités (repère du zoom, mesure touchée gardée d'une piste à l'autre, demi-tons testés par les vrais boutons) ; la deuxième (7a782402) a trouvé un grave venu du lot, réparé : « Dupliquer » ne disait plus « Plus de place » quand une copie perdue s'accompagnait d'une copie raccourcie. Relecture finale sur a28b660b : 0 bloquant, 0 grave.
- `theChordIsWholeInTheProjectToo` était vert d'emblée : c'est une garde, pas une preuve de réparation.
- Restent, mineurs, non réparés : (1) « Plus de place : allonge la boucle » est dit à tort quand une copie se fond dans une note plus longue ou plus forte (ancien pour la barre, étendu au menu de la note) ; (2) très dézoomé, une note ne se glisse plus d'un ou deux pas, il faut zoomer ; (3) rouleau ouvert ou tourné avec « Sélectionner » déjà actif : la grille peut bouger une fois en quittant le choix, ampleur non mesurée ; (4) deux pistes de même nom partagent la mesure touchée.
- Fin de lot, sur a28b660b : tests du lot (25 côté appli) et anciens tests du piano roll verts ; garde transverse verte (48 classes, 754 tests) ; self-test vert (391 verts, 0 rouge, 168 sautés). `:project-model:test` entier vert sur 7297aa2f, `project-model` inchangé depuis.
- Sans test à lui : le départ au bout de 8 s du message « La boucle s'est allongée ».
- Clés orphelines : aucune.

tests: *C18t18RollTest *F47PasteTest *Tour9RollFinishTest
fichiers: app/src/main/java/com/pocketstudio/app/synth/PianoRoll.kt project-model/src/main/kotlin/com/pocketstudio/model/NoteEdits.kt project-model/src/main/kotlin/com/pocketstudio/model/Notes.kt app/src/test/java/com/pocketstudio/app/synth/C18t18RollTest.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t18ChordWalkTest.kt project-model/src/main/resources/i18n/ar/c18t_18.json project-model/src/main/resources/i18n/de/c18t_18.json project-model/src/main/resources/i18n/en/c18t_18.json project-model/src/main/resources/i18n/es/c18t_18.json project-model/src/main/resources/i18n/hi/c18t_18.json project-model/src/main/resources/i18n/id/c18t_18.json project-model/src/main/resources/i18n/it/c18t_18.json project-model/src/main/resources/i18n/ja/c18t_18.json project-model/src/main/resources/i18n/ko/c18t_18.json project-model/src/main/resources/i18n/nl/c18t_18.json project-model/src/main/resources/i18n/pl/c18t_18.json project-model/src/main/resources/i18n/pt-BR/c18t_18.json project-model/src/main/resources/i18n/tr/c18t_18.json project-model/src/main/resources/i18n/zh-CN/c18t_18.json docs/decisions/c18t-18.md docs/audits/ultra/c18t-18-rapport.md docs/audits/ultra/c18t-18-relecture.md

## Chemins

chemin: Piano roll, note glissée vers le haut | test: C18t18RollTest#aNoteDraggedUpKeepsItsTime
chemin: Piano roll, note glissée de côté | test: C18t18RollTest#aNoteDraggedSidewaysKeepsItsPitch
chemin: Piano roll, Zoom + | test: C18t18RollTest#zoomKeepsTheBarInSight
chemin: Piano roll, ▲ ½ ton puis ▼ ½ ton sur un accord | test: C18t18RollTest#upThenDownASemitoneKeepsTheChord
chemin: Piano roll, Coller au bout de la boucle | test: C18t18RollTest#aPasteThatMakesTheLoopLongerSaysIt
chemin: Piano roll, Coller, boucle à sa longueur maximale | test: C18t18RollTest#aPastePastTheLongestLoopSaysItCannotGrow
chemin: Piano roll, mesure touchée puis Coller | test: C18t18RollTest#theBarTouchedIsTheOnePastedOn
chemin: Piano roll, mesure touchée puis Coller, en lecture | test: C18t18RollTest#theBarTouchedIsTheOnePastedOnWhilePlaying
chemin: Piano roll, aide sous la grille | test: C18t18RollTest#howToChooseTheBarIsSaid
chemin: Piano roll, boutons lus par la lecture d'écran | test: C18t18RollTest#everyButtonOfTheChosenNotesHasASpokenName
chemin: Piano roll, menu d'une note, Dupliquer | test: C18t18RollTest#theMenusDuplicateSaysThereIsNoRoom
chemin: Piano roll, boucle allongée après « Plus de place » | test: C18t18RollTest#plusDePlaceGoesOnceTheLoopIsLonger
chemin: Piano roll, outils des notes choisies (téléphone) | test: C18t18RollTest#theGridStaysWhenTheSelectionsToolsCome
chemin: Piano roll, outils des notes choisies (petit téléphone) | test: C18t18RollTest#theGridStaysOnASmallPhone
chemin: Piano roll, outils des notes choisies (tablette) | test: C18t18RollTest#theGridStaysOnATablet
chemin: Piano roll, ▲ ½ ton plusieurs fois | test: C18t18RollTest#theNoteMovedBySemitonesStaysInSight
chemin: Gamme, Mettre les notes dans la gamme | test: C18t18RollTest#theNotesPutInTheScaleAreLitAndThePageStays
chemin: Piano roll, Supprimer | test: C18t18RollTest#deleteIsInSightAsSoonAsANoteIsChosen
chemin: Piano roll, Supprimer (petit téléphone) | test: C18t18RollTest#deleteIsInSightOnASmallPhone
chemin: Piano roll, zoom sans effet puis défilement | test: C18t18RollTest#aZoomThatChangedNothingIsForgotten
chemin: Piano roll, mesure touchée puis autre piste | test: C18t18RollTest#theBarTouchedIsForgottenOnAnotherTrack
chemin: Piano roll, ▲ puis ▼ ½ ton sur un accord, dans le projet | test: C18t18RollTest#theChordIsWholeInTheProjectToo
chemin: Piano roll, Dupliquer, une copie raccourcie et une perdue | test: C18t18RollTest#aCopyLostBesideAShortenedOneIsSaid

Dans les lignes suivantes, « gêne » du tri = moyen et « détail » = mineur (mots admis par le portail).

corrige: C18-notes-02 | gravité: moyen
corrige: C18-notes-03 | gravité: moyen
corrige: C18-notes-04 | gravité: moyen
corrige: C18-notes-05 | gravité: moyen
corrige: V1-013 | gravité: moyen
corrige: V1-014 | gravité: moyen
corrige: C18-langues-26 | gravité: moyen
corrige: C18-notes-06 | gravité: mineur
corrige: C18-notes-07 | gravité: mineur
corrige: V1-145 | gravité: mineur
corrige: V1-207 | gravité: mineur
corrige: V1-208 | gravité: mineur
corrige: V1-247 | gravité: mineur
