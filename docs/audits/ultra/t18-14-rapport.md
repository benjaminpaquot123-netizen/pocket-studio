# T18-14 : tuto, 10 gênes et 1 reste (rapport)

Base : `eq/rep-restes-notes` à aa65d93999, plus `eq/t18-11` (dd0573e048) et `eq/p-39` (8230cdbdb4), et l'intégration refusionnée depuis (des textes seulement). Code final : 10ac1d1b42f1282ceabd533dbd04ced0e7a4ee8f. Choix et retours arrière : `docs/decisions/t18-14.md`.

tests: *T1814*
fichiers: app/src/main/java/com/pocketstudio/app/learn/Spotlight.kt app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt app/src/main/java/com/pocketstudio/app/ui/AppRootTutoDoors.kt app/src/main/java/com/pocketstudio/app/ui/AppRootTutoKit.kt app/src/main/java/com/pocketstudio/app/ui/AppRootTutoLine.kt app/src/main/java/com/pocketstudio/app/ui/AppRootTutoState.kt app/src/test/java/com/pocketstudio/app/tuto/T1814DouxTest.kt app/src/test/java/com/pocketstudio/app/tuto/T1814ListeTest.kt app/src/test/java/com/pocketstudio/app/tuto/T1814PanneauTest.kt app/src/test/java/com/pocketstudio/app/tuto/T1814PaysageTest.kt app/src/test/java/com/pocketstudio/app/tuto/T1814RelireTest.kt docs/decisions/t18-14.md project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt project-model/src/main/resources/i18n/ar/t18_14.json project-model/src/main/resources/i18n/ar/tuto_hiphop.json project-model/src/main/resources/i18n/ar/tuto_rep3.json project-model/src/main/resources/i18n/de/t18_14.json project-model/src/main/resources/i18n/de/tuto_hiphop.json project-model/src/main/resources/i18n/de/tuto_rep3.json project-model/src/main/resources/i18n/en/t18_14.json project-model/src/main/resources/i18n/en/tuto_hiphop.json project-model/src/main/resources/i18n/en/tuto_rep3.json project-model/src/main/resources/i18n/es/t18_14.json project-model/src/main/resources/i18n/es/tuto_hiphop.json project-model/src/main/resources/i18n/es/tuto_rep3.json project-model/src/main/resources/i18n/hi/t18_14.json project-model/src/main/resources/i18n/hi/tuto_hiphop.json project-model/src/main/resources/i18n/hi/tuto_rep3.json project-model/src/main/resources/i18n/id/t18_14.json project-model/src/main/resources/i18n/id/tuto_hiphop.json project-model/src/main/resources/i18n/id/tuto_rep3.json project-model/src/main/resources/i18n/it/t18_14.json project-model/src/main/resources/i18n/it/tuto_hiphop.json project-model/src/main/resources/i18n/it/tuto_rep3.json project-model/src/main/resources/i18n/ja/t18_14.json project-model/src/main/resources/i18n/ja/tuto_hiphop.json project-model/src/main/resources/i18n/ja/tuto_rep3.json project-model/src/main/resources/i18n/ko/t18_14.json project-model/src/main/resources/i18n/ko/tuto_hiphop.json project-model/src/main/resources/i18n/ko/tuto_rep3.json project-model/src/main/resources/i18n/nl/t18_14.json project-model/src/main/resources/i18n/nl/tuto_hiphop.json project-model/src/main/resources/i18n/nl/tuto_rep3.json project-model/src/main/resources/i18n/pl/t18_14.json project-model/src/main/resources/i18n/pl/tuto_hiphop.json project-model/src/main/resources/i18n/pl/tuto_rep3.json project-model/src/main/resources/i18n/pt-BR/t18_14.json project-model/src/main/resources/i18n/pt-BR/tuto_hiphop.json project-model/src/main/resources/i18n/pt-BR/tuto_rep3.json project-model/src/main/resources/i18n/tr/t18_14.json project-model/src/main/resources/i18n/tr/tuto_hiphop.json project-model/src/main/resources/i18n/tr/tuto_rep3.json project-model/src/main/resources/i18n/zh-CN/t18_14.json project-model/src/main/resources/i18n/zh-CN/tuto_hiphop.json project-model/src/main/resources/i18n/zh-CN/tuto_rep3.json project-model/src/main/resources/tutos/boom_bap.json project-model/src/main/resources/tutos/drill.json project-model/src/main/resources/tutos/grime.json project-model/src/main/resources/tutos/jersey_club.json project-model/src/main/resources/tutos/lofi.json project-model/src/main/resources/tutos/phonk.json project-model/src/main/resources/tutos/trap.json project-model/src/test/kotlin/com/pocketstudio/model/T1814OctaveTest.kt project-model/src/test/kotlin/com/pocketstudio/model/T1814OffsetTest.kt project-model/src/test/kotlin/com/pocketstudio/model/tuto/TutoSocleTest.kt

controle: t18-14-tuto/a | code testé: 10ac1d1b42f1282ceabd533dbd04ced0e7a4ee8f | bloqués: 0 | graves neufs: 0
controle: t18-14-tuto/b | code testé: 10ac1d1b42f1282ceabd533dbd04ced0e7a4ee8f | bloqués: 0 | graves neufs: 0

## Défauts

Tous « tentés », état à constater par un testeur neuf.

corrige: V2-102 | gravité: moyen
corrige: V2-101 | gravité: moyen
corrige: V2-157 | gravité: moyen
corrige: V2-154 | gravité: moyen
corrige: V1-023 | gravité: moyen
corrige: V2-103 | gravité: moyen
corrige: V2-159 | gravité: moyen
corrige: V2-104 | gravité: moyen
corrige: V2-098 | gravité: moyen
corrige: V2-097 | gravité: moyen
corrige: p01a-D13 | gravité: mineur

1. V2-102, « Je vois en paysage les cases à remplir au-dessus du panneau replié ». Téléphone couché (800×360), le panneau replié passe sous l'écran ; il restait 460, 426 et 341 px libres au-dessus de lui à 100, 130 et 200 %, il en reste 568, 540 et 498 (sur 720). **À 200 %, les cases restent hors de vue** : les barres du haut prennent 420 px sur 720 (fichiers d'autres lots).
2. V2-101, « Je touche « Lire la suite » en paysage et je lis toute la consigne ». Elle tient entière à 100, 130 et 200 % (à 200 %, le bouton faisait 0 px de haut). Après ce geste, à 130 et 200 %, la carte des parties laisse sa place au texte.
3. V2-157, « J'arrive à « Regarde la carte » : je vois la carte des parties sans rien toucher. » Le panneau range d'abord son en-tête, « Pourquoi ? », puis l'offre du kit. Elle revient dès qu'il y a la place (ancien test `T9S3MapComesBackTest`, rougi en chemin par ce lot et réparé).
4. V2-154, « Je touche « Montre-moi » : le doigt fait le geste sur le bon bouton, et je le vois. » **En partie.** Tenu pour les cases, les boutons du son, ceux du lead et le volume ; un bouton caché en entier par le panneau n'a plus de doigt posé à côté. Sur le piano roll, il n'y a jamais de doigt, même debout : les notes s'écrivent seules, et on les voit maintenant (la page défile jusqu'aux numéros des mesures). « Reverb » et « Tempo » n'ont pas de doigt non plus, même debout (voir « Non pris »).
5. V1-023, « Je touche « Je le fais » : le panneau se replie, et la case à adoucir est visible et marquée. » Pointillés clairs sur le coup, un anneau sur le premier, la grille s'ouvre sur sa mesure ; debout et couché.
6. V2-103, « Je lis « Réussi » seulement quand chaque coup demandé est décalé ». Avant, la moitié suffisait.
7. V2-159, « Mon tuto est fini : je touche le chapitre 1 et je revois ses étapes. » Il se rouvre à lire, consigne par consigne. Ouvrir un tuto fini montre toujours la carte de fin.
8. V2-104, « Je vois les pointillés sur la note que la consigne nomme ». Dix consignes de sept tutos nommaient la bonne note une octave trop haut ; corrigées dans toutes les langues. La musique ne change pas.
9. V2-098, « Je touche « Plus tard » et je retrouve la carte du kit là où le tuto l'annonce ». Elle revient juste après l'étape qui l'annonce ; si les cases à remplir ne lui laissent pas la place, à la première étape qui la montre vraiment (en boom bap Pro, `snare_late`). Le premier siège avait montré qu'elle ne revenait pas là : réparé ; le dernier siège debout la voit à l'étape 5 (écrans 54 à 61). Reste : voir « Restes ».
10. V2-097, « Je quitte le tuto et l'onglet « Acid 303 » reste là, ou un mot me dit où le retrouver ». Un mot, tant que le tuto quitté est à reprendre et que la 303 est vide : « L'Acid 303 t'attend dans « … » : touche « + Piste », puis « Acid 303 ». »
11. p01a-D13, « La ligne « Mesure » se lit en entier. » Les définitions sont entières, ou repliées derrière « Lire la suite » (toujours là quand elles sont repliées), jamais coupées.

Trouvés par les premiers sièges de contrôle et réparés dans le lot, rouge puis vert :

- G1 (grave) : téléphone couché, les notes en pointillé du piano roll étaient sous le panneau. La page descend seule jusqu'à elles.
- M1 : téléphone couché, « Chapitres » montrait deux chapitres sur seize, depuis le premier. La liste s'ouvre sur le chapitre en cours, le précédent au-dessus ; les trois boutons sont au bout de la liste.
- M2 : téléphone couché, les derniers mots de la consigne étaient coupés à mi-lettres.

Trouvés par les seconds sièges (sur 8bd77d5884) et réparés dans le lot, rouge puis vert :

- G2 (grave) : téléphone couché, chapitre « Le mix », le curseur « Accords » que la consigne nomme restait sous le panneau. La page descend seule jusqu'à lui, et le doigt de « Montre-moi » glisse sur lui.
- Mix : « Accords » baissé, la consigne le demandait encore. Elle passe au volume suivant, et « Y aller » y emmène ; la page ne bouge pas seule.
- Téléphone couché, « Montre-moi » de la basse : les mesures 2 à 4 s'écrivaient hors de vue. Le piano roll suit la mesure qui s'écrit, puis revient où il était.
- Téléphone couché, « Le mix » ouvert dans un morceau vide : trois étages de boutons chassaient la consigne. Ils tiennent sur une rangée.

Trouvés par la première relecture neuve (sur fc946d09fd : 0 bloquant, 0 grave, 3 moyens, 10 mineurs) et réparés dans le lot, rouge puis vert :

- Mix : la consigne passée au volume suivant tirait la page sous le doigt, et ramenait au Mix quand on était parti ailleurs. Seule la consigne avance.
- Mix : la page défilée par l'utilisateur revenait à chaque changement de hauteur du panneau. Elle reste où il l'a mise.
- Tuto fini relu, puis passé à l'autre niveau pas fini : il restait « à relire ». Il redevient un tuto à faire.
- Définitions repliées et consigne entière : plus de bouton pour les lire. « Lire la suite » reste.
- Mix simple, volume d'un pad (« Clap ») : son curseur n'était pas trouvé. Il l'est.
- Sans test propre : téléphone debout mais court compté couché ; curseur plus haut que la place ; notes du morceau relues à chaque cran d'un curseur.

## Chemins

chemin: tuto couché, cases à remplir, panneau replié | test: T1814PaysageTest#theCellsToFillAreOverTheFoldedPanel
chemin: tuto couché, cases à remplir, 130 % | test: T1814PaysageTest#theCellsToFillAreOverTheFoldedPanelInLargeLetters
chemin: tuto couché, « Lire la suite » | test: T1814PaysageTest#readOnShowsTheWholeInstruction
chemin: tuto couché, « Lire la suite », 130 % | test: T1814PaysageTest#readOnShowsTheWholeInstructionInLargeLetters
chemin: tuto couché, « Lire la suite », 200 % | test: T1814PaysageTest#readOnShowsTheWholeInstructionInTheLargestLetters
chemin: tuto couché, « Regarde la carte » | test: T1814PaysageTest#theMapShowsWithNothingTouched
chemin: tuto couché, « Regarde la carte », 130 % | test: T1814PaysageTest#theMapShowsWithNothingTouchedInLargeLetters
chemin: tuto couché, « Regarde la carte », 200 % | test: T1814PaysageTest#theMapShowsWithNothingTouchedInTheLargestLetters
chemin: tuto couché, « Montre-moi », cases | test: T1814PaysageTest#theFingerTouchesTheCells
chemin: tuto couché, « Montre-moi », bouton du son | test: T1814PaysageTest#theFingerDragsTheSoundsKnob
chemin: tuto couché, « Montre-moi », bouton du son, 130 % | test: T1814PaysageTest#theFingerDragsTheSoundsKnobInLargeLetters
chemin: tuto couché, « Montre-moi », boutons du lead | test: T1814PaysageTest#theFingerDragsTheLeadsKnobs
chemin: tuto couché, « Montre-moi », volume | test: T1814PaysageTest#theFingerDragsTheVolume
chemin: tuto couché, « Montre-moi », notes du piano roll | test: T1814PaysageTest#theNotesWriteThemselvesInSight
chemin: tuto couché, piano roll, notes en pointillé | test: T1814PaysageTest#theDottedNotesAreOverTheFoldedPanel
chemin: tuto couché, piano roll, notes en pointillé, 130 % | test: T1814PaysageTest#theDottedNotesAreOverTheFoldedPanelInLargeLetters
chemin: tuto couché, piano roll, avec la barre des retours | test: T1814PaysageTest#theDottedNotesAreOverTheFoldedPanelAndTheFeedbackStrip
chemin: tuto couché, derniers mots de la consigne | test: T1814PaysageTest#theLastWordsOfTheChapterAreNotCutThroughTheirLetters
chemin: tuto couché, mix, curseur nommé | test: T1814PaysageTest#theVolumeToLowerIsOverTheFoldedPanel
chemin: tuto couché, mix, curseur nommé, 130 % | test: T1814PaysageTest#theVolumeToLowerIsOverTheFoldedPanelInLargeLetters
chemin: tuto couché, mix, curseur nommé, avec la barre des retours | test: T1814PaysageTest#theVolumeToLowerIsOverTheFoldedPanelAndTheFeedbackStrip
chemin: tuto couché, mix, curseur nommé, « Montre-moi » | test: T1814PaysageTest#theFingerSlidesOnTheFader
chemin: tuto couché, mix, avec la barre des retours | test: T1814PaysageTest#theFingerSlidesOnTheFaderOverTheFeedbackStrip
chemin: tuto couché, mix, volume suivant | test: T1814PaysageTest#theLineGoesOnToTheNextVolume
chemin: tuto couché, mix, page après le volume suivant | test: T1814PaysageTest#theLineGoingOnLeavesThePageWhereItIs
chemin: tuto couché, autre onglet après le volume | test: T1814PaysageTest#theLineGoingOnDoesNotBringTheMixBack
chemin: tuto couché, mix, page bougée par l'utilisateur | test: T1814PaysageTest#thePageMovedByTheUserStaysWhenThePanelChanges
chemin: tuto couché, Mix simple, volume d'un pad | test: T1814PaysageTest#thePadsVolumeIsOverTheFoldedPanel
chemin: tuto fini, l'autre niveau pas fini | test: T1814RelireTest#anotherLevelNotFinishedIsNotReadAgain
chemin: tuto couché, « Montre-moi », mesures de la basse | test: T1814PaysageTest#theBarWrittenIsInSight
chemin: tuto couché, « Poser ce qui manque » | test: T1814PaysageTest#whatIsMissingLeavesRoomForTheInstruction
chemin: tuto couché, « Poser ce qui manque », avec la barre des retours | test: T1814PaysageTest#whatIsMissingLeavesRoomForTheInstructionOverTheFeedbackStrip
chemin: tuto couché, « Poser ce qui manque », 130 % | test: T1814PaysageTest#whatIsMissingLeavesRoomForTheInstructionInLargeLetters
chemin: tuto, coup à adoucir | test: T1814DouxTest#theHitToSoftenIsMarkedOverTheFoldedPanel
chemin: tuto couché, coup à adoucir | test: T1814DouxTest#theHitToSoftenIsMarkedOverTheFoldedPanelLyingDown
chemin: tuto fini, « Chapitres », chapitre 1 | test: T1814RelireTest#aChapterTouchedInTheFinishedCourseShowsItsSteps
chemin: panneau du tuto fini, un chapitre relu | test: T1814PanneauTest#aChapterOfTheFinishedCourseIsReadAgain
chemin: carte du kit, « Plus tard » | test: T1814PanneauTest#theKitsCardLeftForLaterIsBackAfterTheReadyStep
chemin: carte du kit, avec un motif à écrire | test: T1814PanneauTest#theKitsCardIsBackOverAPatternToWriteToo
chemin: carte du kit, rangée juste avant l'étape | test: T1814PanneauTest#theKitsCardPutAwayJustBeforeTheReadyStepIsBackToo
chemin: carte du kit, étape comprise | test: T1814PanneauTest#theKitsCardIsBackOnceTheReadyStepIsUnderstood
chemin: carte du kit, jamais répondue | test: T1814PanneauTest#theKitsCardNeverAnsweredIsThereOnceTheReadyStepIsUnderstood
chemin: carte du kit, rien fait avant | test: T1814PanneauTest#theKitsCardIsBackWithNothingDoneBefore
chemin: « Quitter le tuto », acid | test: T1814PanneauTest#quittingAnAcidCourseSaysWhereItsMachineWaits
chemin: « Quitter le tuto », autre style | test: T1814PanneauTest#quittingAnotherCourseSaysNothingOfIt
chemin: panneau du tuto, définitions | test: T1814PanneauTest#theDefinitionsAreWholeOrFolded
chemin: tuto couché, « Chapitres », chapitre en cours | test: T1814ListeTest#theChapterBeingPlayedIsInSight
chemin: tuto couché, « Chapitres », place de la liste | test: T1814ListeTest#theChaptersHaveTheRoomOnAPhoneOnItsSide
chemin: tuto, « Chapitres », dernier chapitre | test: T1814ListeTest#theLastChapterIsInSightUpright

Joués dans `project-model/src/test` :

- V2-103 : `T1814OffsetTest#everyHitAskedForIsMovedBeforeItIsDone`
- V2-104 : `T1814OctaveTest#everyNoteNamedWithItsOctaveIsOneOfTheLine` et `#everyLanguageNamesTheSameNotes`

## Test ancien changé

`TutoSocleTest#aHitPlayedLate` : il voulait « Réussi » à la moitié des coups décalés ; la phrase de V2-103 le remplace, citée dans le test.

## Non pris

Chacun demande un fichier interdit au lot ; lignes proposées **sans les avoir essayées**.

- V2-154, doigt sur les notes : il faudrait un repère (« spot ») du piano roll dans `synth/PianoRoll.kt`.
- V2-154, « Reverb » et « Tempo » : `guide/GuideNav.kt:113` ne donne pas de repère à ces deux réglages.
- V2-097, garder l'onglet : `ui/AppSpaces.kt`, et l'ancien `Tour9TutoNoAcidChipTest` veut l'inverse.
- Commentaire devenu inexact, `project-model/…/tuto/TutoKind.kt:410` : remplacer « at least half the role's hits played late (early) » par « each hit the step asks for played late (early) ».
- Techno (`techno.json`), siège a : l'étape de la pompe se contredit d'un chapitre à l'autre (écrans 98 et 138 du premier siège) ; et « Pompe » n'est pas signalée dans la liste d'effets.

## Preuves

Toutes sur 10ac1d1b42 (code final) :

- Appli : les classes de test qui nomment les fichiers du lot, tout `tuto.*` et `*Architecture*` : 1 725 tests, 0 rouge.
- `:project-model:test` entier : vert.
- `garde-transverse.sh` : VERT (48 classes, 757 tests).
- `tuto-sweep.sh` : 0 chapitre bloqué, 0 grave ; finitions : 8 « deja-fait-faux », 5 « nom-cite-absent », 18 « texte-coupe ».
- `selftest.sh` : 349 verts, 0 rouge, 0 en quarantaine, 116 sautés.
- Deux sièges neufs, 0 bloqué, 0 grave neuf chacun. Couché (techno, Pro, 199 écrans) : cases, consigne entière, notes en pointillé, « Chapitres », carte des parties et mix OUI ; « Montre-moi » OUI sauf une étape (voir « Restes »). Debout (boom bap, Pro, 166 gestes) : coup à adoucir, « Réussi », note nommée, carte du kit et « Chapitres » OUI ; « en avance » pas vu.
- Au siège debout, dix-huit appels ont fait 2 à 6 gestes d'un coup, contre la consigne d'un geste à la fois (`incidents-lot.tsv`) ; parmi eux, la fin de l'étape « en retard » (85 à 90) et la carte du kit au chapitre rouvert (150 à 162). Chaque geste a quand même son écran enregistré.
- Deux tours de sièges avant celui-ci (9ee1c92344, 8bd77d5884) ont trouvé un grave chacun, G1 puis G2, réparés ; leurs pièces ne sont pas commitées.
- Pas joués en siège : V2-097, V2-159 et p01a-D13 (tenus par leurs tests seuls), et les lettres à 130 et 200 % (tests seuls).

## Pré-vol

`pre-vol.sh --avant-relecture t18 14`, joué depuis la tête de l'intégration (e071d3bcb1) sur b6995c4ae3 : **RECALÉ, 2 refus, tous deux dus aux bases** (elles ne sont pas encore dans l'intégration) :

- fichiers hors de la liste : 1 404 fichiers de `eq/rep-restes-notes`, `eq/t18-11` et `eq/p-39`. Aucun commit propre au lot n'en touche un seul, et les huit fusions de la branche sont automatiques, sans retouche (`git show --remerge-diff` vide).
- `engine/` sans « mesure avant » : même cause ; aucun commit du lot ne touche au moteur.

Le reste est « ok » : rapport accepté, sièges du tuto acceptés, fusion sans conflit, `shards.py selftest` et `policy`. À rejouer quand les bases seront entrées.

## Clés orphelines

Aucune du lot : les consignes remplacées ont perdu leur ancienne clé dans les quatorze langues. Héritées : trois clés de `tuto_house.json` (`I18nCatalogTest#noTranslationIsLeftUnused`).

## Restes

Dans ce que le lot a touché :

- V2-098 : chapitre 2 rouvert par « Chapitres », la carte du kit se montre à l'étape 2 et non à la 5, et revient à chaque réouverture même après un second « Plus tard » (siège debout, 149, 158, 163).
- V2-154 : à « Copier sur les mesures suivantes », partie 1/2, « Montre-moi » réécrit la mesure 1 au lieu de montrer la copie (siège couché, 90 à 98) ; la partie 2/2 montre bien les mesures 2 à 4.
- V2-102 : à 200 % couché, les cases restent hors de vue ; « Précéden/t » et « Chapitre/s » se coupent sur deux lignes.
- Piano roll, page défilée par l'utilisateur : quand le panneau change de hauteur et qu'il reste moins de 40 dp de rangées, elle se remet en place. `synth/PianoRoll.kt` (interdit) le faisait déjà avant le lot (l. 898 à 921).
- V1-023 : l'anneau du coup à adoucir ne dit pas « appui long » ; la consigne, si (constat 8 de la relecture, choix de design).
- V2-157 et V2-098 : si la carte des parties et l'offre du kit se disputent la même place, l'offre attend l'étape suivante (constat 9 de la relecture, possible, non observé).
- p01a-D13 : quand la consigne remplit juste la place entre les cases et le panneau (kick, 130 %), « Lire la suite » n'est pas là et les définitions restent repliées : la consigne entière passe avant (V1-129, `C18t53TutoAppTest#theKicksWordsAndItsTwoRowsAreInSightAt130`).
- Tests : ceux des pointillés mesurent des rangées, pas les pointillés un à un ; celui de la carte des parties ne dit rien de l'offre du kit (constat 7).
- Le lien de session dans les messages de commit d'un dépôt public : au chef de trancher (constat 13).
- V2-103 : l'étape ne dit pas quels coups restent à décaler (debout, 82 à 88).

Vus par les sièges, hors des onze défauts, non traités (moyens) :

- Chapitre 2 rouvert depuis la mélodie : l'écran reste sur la grille de la Mélodie (debout, 148, 149).
- « Exemple passé sans l'écouter. » ou la fin d'une écoute prend la place de la consigne (debout, 118, 119, 135 à 137).
- « Bravo » : « Arrêter » ne coupe pas le morceau du premier coup (couché, 46, 47, 55 à 57).
- Mix couché : noms des pistes cachés, pas de chiffre en dB sur les curseurs (169, 179).
- Chapitre 9 affiché 8/9 après une seule étape validée (157, 160).
- Les finitions sont dans les deux `rapport.md` des sièges.

Rouge hérité, constaté avant le code final : `L31PlusTilesSeenTest#hindiSmallPhoneAt200WithTheTuto`, vert à aa65d93999, rouge à 3c3aa359b4, la fusion de `eq/t18-11` ; ses fichiers (`TopBar.kt` et voisins) sont interdits au lot.
