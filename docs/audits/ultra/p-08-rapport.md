# P-08 : Live, prises et grille (rapport)

Base : dd0573e0486699721a60c29436e915b310329999 (elle contient le paquet 52, 78733ee77a). Branche : `eq/p-08`. Code testé : 3ee37d7a7b. Tout est « tenté » (pas encore constaté par un testeur neuf).

tests: *P08SecondPartTest *P08PriseTest *P08GarderTest *P08OctaveTest *P08VolumeLiveTest

Dans project-model : `P08LastNotesTest`.

fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveDrive.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmLiveMute.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmNoteTakes.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmNotes.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmPlayed.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmWriteNoteOff.kt app/src/test/java/com/pocketstudio/app/nav/P08SecondPartTest.kt app/src/test/java/com/pocketstudio/app/remix/P08GarderTest.kt app/src/test/java/com/pocketstudio/app/remix/P08PriseTest.kt app/src/test/java/com/pocketstudio/app/rhythm/P08OctaveTest.kt app/src/test/java/com/pocketstudio/app/rhythm/P08VolumeLiveTest.kt project-model/src/main/kotlin/com/pocketstudio/model/LiveCells.kt project-model/src/main/kotlin/com/pocketstudio/model/PlayedMemory.kt project-model/src/main/resources/i18n/ar/c18t_91.json project-model/src/main/resources/i18n/ar/p_08.json project-model/src/main/resources/i18n/de/c18t_91.json project-model/src/main/resources/i18n/de/p_08.json project-model/src/main/resources/i18n/en/c18t_91.json project-model/src/main/resources/i18n/en/p_08.json project-model/src/main/resources/i18n/es/c18t_91.json project-model/src/main/resources/i18n/es/p_08.json project-model/src/main/resources/i18n/hi/c18t_91.json project-model/src/main/resources/i18n/hi/p_08.json project-model/src/main/resources/i18n/id/c18t_91.json project-model/src/main/resources/i18n/id/p_08.json project-model/src/main/resources/i18n/it/c18t_91.json project-model/src/main/resources/i18n/it/p_08.json project-model/src/main/resources/i18n/ja/c18t_91.json project-model/src/main/resources/i18n/ja/p_08.json project-model/src/main/resources/i18n/ko/c18t_91.json project-model/src/main/resources/i18n/ko/p_08.json project-model/src/main/resources/i18n/nl/c18t_91.json project-model/src/main/resources/i18n/nl/p_08.json project-model/src/main/resources/i18n/pl/c18t_91.json project-model/src/main/resources/i18n/pl/p_08.json project-model/src/main/resources/i18n/pt-BR/c18t_91.json project-model/src/main/resources/i18n/pt-BR/p_08.json project-model/src/main/resources/i18n/tr/c18t_91.json project-model/src/main/resources/i18n/tr/p_08.json project-model/src/main/resources/i18n/zh-CN/c18t_91.json project-model/src/main/resources/i18n/zh-CN/p_08.json project-model/src/test/kotlin/com/pocketstudio/model/P08LastNotesTest.kt

## Défauts : 17 corrigés, 2 déjà faits, 1 non pris

corrige: S-61-2 | gravité: moyen
corrige: C18-remix-42 | gravité: mineur
corrige: C18-remix-45 | gravité: mineur
corrige: C18-remix-46 | gravité: mineur
corrige: C18-remix-104 | gravité: mineur
corrige: C18-rythme-396 | gravité: mineur
corrige: C18-rythme-110 | gravité: mineur
corrige: S-80-5 | gravité: mineur
corrige: S-80-7 | gravité: mineur
corrige: S-81-4 | gravité: mineur
corrige: S-82-1 | gravité: mineur
corrige: S-91-6 | gravité: mineur
corrige: S-91-9 | gravité: mineur
corrige: S-prises-2 | gravité: mineur
corrige: S-35-2 | gravité: mineur
corrige: S-67-5 | gravité: mineur
corrige: N-23-1 | gravité: moyen

La gravité « mineur » (« détail » du tri) est la mienne quand la fiche n'en donnait pas : à reprendre du tri.

- S-61-2 : « Je touche « Refaire » ou « Enlever » sur une prise faite dans une seconde partie : les notes d'avant y reviennent. »
- C18-remix-42 : « Le nombre de notes annoncé pour ma prise est celui que je retrouve sur la piste. »
- C18-remix-45 : « « Comme joué » me rend toutes les notes de ma prise, là où je les ai jouées. »
- C18-remix-46 : « Je tiens une note plus d'un tour de boucle : elle dure tout le tour. »
- C18-remix-104 : « « Refaire » remet la 303 comme avant la prise, bouton compris. »
- C18-rythme-396 : « Après un changement de kit, le volume en direct est réglé de nouveau tout seul. »
- C18-rythme-110 : « Quand le Live rend le son à la première piste, le message dit son nom, jamais « inst:0 ». »
- S-80-5 : « J'annule puis refais l'ajout d'une piste : « Garder » me rend encore ce que j'y ai joué, et jamais ce que j'ai joué sur une autre piste. »
- S-80-7 : « Je rejoue plus fort un coup déjà là : l'appli me dit que sa force a changé. »
- S-81-4 : « Je change le volume visé : l'écoute part tout de suite au bon volume. »
- S-82-1 : « Pendant une prise, je reprends une note juste après un changement de partie : elle sonne à la bonne octave. »
- S-91-6 : « La boucle est dite pleine : l'appli me dit que des notes cachées comptent. »
- S-91-9 : « La boucle se remplit pendant ma prise : l'appli me le dit à la fin. »
- S-prises-2 : « J'essaie une touche après avoir joué, ou je fais une prise au clavier : « Garder » propose encore ce que j'ai joué avant. »
- S-35-2 : « Je garde ce que j'ai joué sur une piste gelée : l'appli refuse et me dit pourquoi, comme pour le reste. »
- S-67-5 : « Au-delà de 512 notes, l'appli garde mes dernières notes jouées, ou me dit que c'est plein. »
- N-23-1 : « Je gèle la piste alors que la carte de ma prise est encore ouverte : « Remettre en rythme » et « Comme joué » ne changent rien et me disent de dégeler. »

## Chemins

chemin: Live, seconde partie, prise, « Refaire » | test: P08SecondPartTest#redoingTheSecondPartsTakeGivesItsNotesBack
chemin: Clavier, prise de plusieurs tours, même touche | test: P08PriseTest#aNotePlayedAgainOnEachPassIsCountedOnce
chemin: Carte de la prise, « Remettre en rythme » puis « Comme joué » | test: P08PriseTest#asPlayedBringsBackEveryNoteOfTheTake
chemin: Clavier, prise, touche tenue | test: P08PriseTest#aKeyHeldLongerThanTheLoopIsNotWrittenShort
chemin: 303, prise, « Refaire » | test: P08PriseTest#redoingAnAcidTakePutsTheKnobBackToo
chemin: Rythme, autre kit, lecture | test: P08VolumeLiveTest#anotherKitMakesTheGainFoundAgain
chemin: Live, première piste coupée puis rendue | test: P08GarderTest#theFirstTrackHeardAgainFromTheLiveIsSaidByItsName
chemin: Clavier, piste ajoutée, ↶ puis ↷, « Garder » | test: P08GarderTest#aTrackUndoneThenRedoneStillHasWhatWasPlayedOnIt
chemin: Pads, prise sur un coup déjà là | test: P08PriseTest#aHitPlayedAgainLouderIsSaid
chemin: Table de mixage, volume visé libre, ▶ | test: P08VolumeLiveTest#aFreeTargetChangedIsHeardFromTheFirstBar
chemin: Live, prise, autre partie, note reprise | test: P08OctaveTest#aLowNoteTakenBackAfterAChangeOfPartGivesTheOctaveBack
chemin: Grille, boucle raccourcie et pleine | test: P08GarderTest#aFullLoopSaysItsHiddenNotesCount
chemin: Clavier, prise dans une boucle presque pleine | test: P08GarderTest#aLoopFullAfterFourKeysTooEarlyIsStillSaid
chemin: Clavier, jouer, essayer une touche ou ●, « Garder » | test: P08GarderTest#aKeyTriedAfterwardsLeavesThePhraseToKeep
chemin: Clavier, piste gelée, « Garder » | test: P08GarderTest#keepingOnAFrozenTrackIsRefusedAndSaid
chemin: Clavier et Live, plus de 512 notes | test: P08GarderTest#aLoopFullAfterFourKeysTooEarlyIsStillSaid
chemin: Carte de la prise ouverte, « Geler » | test: P08PriseTest#aTakeOnATrackFrozenSinceSaysToUnfreezeIt

S-67-5 : ce test d'appli couvre « me dit que c'est plein » ; « garde mes dernières notes » est prouvé dans project-model par P08LastNotesTest#whatWasJustPlayedKeepsItsLastNotes, que le portail ne sait pas lire ici.

## Déjà faits (test vert d'emblée)

- C18-remix-41 : « Je refais une prise qui avait remplacé des coups : elle se refait au bon endroit et rien d'autre ne s'efface. » Preuve : P08PriseTest#redoingATakeThatReplacedHitsGivesThemBack.
- S-prises-1 : « « Enlever » les notes gardées rend aussi à la boucle sa longueur d'avant. » Preuve : P08GarderTest#takingAwayWhatWasKeptGivesTheLoopsBackTheirLength.

## Non pris

- S-t1804-3 : « À la neuvième prise faite à un autre passage, je lis aussi où elle est allée. » Le message est dans `RvmPlaceTake.kt`, hors de ma fiche. Seul `placeTake` est en cause : un passage refait reste à sa place. Lignes voulues, mot pour mot, à la place de la ligne 98 (`if (forgotten == null && …`) et des deux suivantes :

```kotlin
    if (old != null && new != null && !samePlace(old, new)) {
        val gone = _done.value.takeIf { forgotten != null }
        val kept = tr("La prise d'avant, à un autre passage, ne joue plus : elle est gardée dans « Prises » de cette piste.")
        _done.value = listOfNotNull(kept, gone).joinToString(" ")
    }
```

  Aucune clé neuve : les deux phrases existent dans les 14 langues. Test à écrire avec : neuf prises, la dernière dans une autre partie ; les deux phrases sont lues.

## Anciens tests changés

Aucun.

## Vérifications

- `:project-model:test` en entier, sur 3ee37d7a7b : 2467 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh`, sur 3ee37d7a7b : VERT, 48 classes, 757 tests.
- `scripts/bench/selftest.sh`, sur 3ee37d7a7b : vert, 401 verts, 0 rouge, 168 sautés connus.
- Tests ciblés de l'appli sur 3ee37d7a7b (P08, prises, pédale, Live et CountWordsTest) : 530 tests, 1 rouge (CountWordsTest, hérité, ci-dessous).
- Captures : aucun écran dessiné par le lot (messages seulement, aucun fichier de dessin touché) ; aucune capture regardée.

## Rouges hérités ou instables

- CountWordsTest#aCountedWordGoesThroughThePluralRule reste rouge pour `RvmAcidPages.kt:29,38,39` seulement : hors de ma fiche, fichier identique à la base. Mes lignes (`RvmNotes.kt`) sont corrigées.
- C18t35RefaireTest#redoWhileTheMicrophoneRecordsNeverErasesTheMelody : rouge une fois pendant le lot (UnsatisfiedLinkError sur NativeEngine.recordFinish, appelé par TakeVault.discard après la fin du test), vert aux autres passages. Cela ressemble à une course du test ; je ne l'ai pas prouvé sur la base.

## Relectures : réparé

La première relecture (a5e892bec3) a trouvé 1 grave et 2 gênes, réparés avec un test rouge puis vert dans P08PriseTest : touche tenue au ■ écrite en double croche ; même note refrappée ; note fusionnée retouchée qui perdait l'autre ; « Enlever » sur une piste gelée.

## Laissé, à trier (0 bloquant, 0 grave)

Neufs, dus au lot :

- `RvmNoteTakes.kt:215-224`, gêne : deux notes fusionnées par « Remettre en rythme », force ou longueur retouchée, puis « Remettre en rythme » de nouveau : les deux notes reviennent, mais le réglage est perdu, sans phrase. Choix noté dans les décisions.
- `RvmWriteNoteOff.kt:34-35`, gêne : note commencée dans une partie et encore tenue au ■ dans une autre : elle peut durer au-delà de la fin de la première partie (un tour au plus). Avant : une double croche, faux aussi.
- `RvmPlayed.kt:74`, détail : même hauteur tenue au clavier MIDI puis frappée sur la page « Notes » du Live : la note de la prise s'arrête à cette frappe.

Déjà là avant le lot :

- `RvmNoteTakes.kt:211-214`, gêne : note fusionnée déplacée, ou dont force et longueur changent toutes deux : plus reconnue, la seconde note ne revient pas.
- `RvmNoteTakes.kt`, gêne : fusion, force changée, « Comme joué », ↶, « Comme joué » : une seule note rendue ; ↷ rend l'autre.
- `RvmNoteTakes.kt:344-346`, gêne : prise au clavier sur deux pistes dont l'autre a été gelée depuis : « Refaire » retire ses notes sous le son gelé.
- Détail : après « Comme joué », la première note garde la longueur la plus grande de la fusion.
- Détail : « Garder » sur une piste pleine efface de la mémoire les notes qui n'ont pas trouvé de place ; la phrase est dite.
- Détail : boucle à 512 notes : les notes recouvertes en trop sont coupées, celles de l'utilisateur passent d'abord.
- Détail : la première piste (numéro 0) après ↶ ne profite pas de la mise de côté de S-80-5.
