# C18T-N9 : rapport (restes du basson, des noms de sons et du numéro de version)

Branche `eq/c18t-n9`, posée sur la tête finie de `eq/c18t-n5` (53a01c837), avec les têtes finies de `eq/c18t-65` (dd1fba258) et `eq/c18t-92` (25cac421), déjà contenues dans la base : aucun conflit. L'intégration 9b03ff265 y est aussi. Code `5f7c64593`.
État : six points tentés, dont V1-150 en partie (le reste est dans `AppRoot.kt`, interdit).

## Phrases d'acceptation et état
| N° | Défaut | Phrase | État |
|---|---|---|---|
| 1 | AIL-36, reste | Une piste nommée « Basson » n'est jamais prise pour la basse par le Guide. | tenté |
| 2 | AIL-36, reste | Un basson grave peut être proposé comme mélodie quand c'est la piste mélodique du morceau. | tenté ; la règle des notes graves reste pour les autres noms |
| 3 | V1-268, reste | Le nom de la version publiée est celui que l'appli affiche, plus jamais « 0.22.N ». | tenté ; aucune publication lancée pour le voir en vrai |
| 4 | C18-rythme-253, reste | Un kit au nom long garde son nom entier quand je le pose ; « … » n'apparaît que là où la place manque vraiment. | tenté ; reste la limite de 40 signes d'un son (voir « Non pris ») |
| 5 | V1-150, reste | En anglais, un son de la bibliothèque posé sur un pad porte son nom traduit ; un fichier à moi garde le sien. | en partie : posé depuis l'écran Bibliothèque ; pas depuis les autres listes (`AppRoot.kt`) |
| 6 | Titre du clavier flottant | À 130 % de taille d'interface, le titre du clavier flottant ne se coupe pas. | tenté |

## Rouge puis vert
- `80ba638c` rouge, `0675efae` vert. Vus rouges avant : « Basson » pris pour la basse ; un basson grave jamais proposé ; « 0.0.N » et « 0.22.N » ; un nom de kit coupé à 18 lettres et sa tuile non cochée ; « Tom grave » en français sur un pad en anglais ; le titre du clavier coupé à 130 %.
- `0ef55e02` rouge, `5f7c6459` vert : manque de mon propre correctif. En anglais, la feuille du pad ne cochait plus un son du kit posé depuis la bibliothèque.
- Verts d'emblée : `aKitNameTooLongEndsOnceAfterAWord`, `theTileOfAnOlderSongsKitIsMarked` et les tests `control…`. Ce sont des témoins, pas des preuves.
- Tests recalés après leur commit rouge : `C18tN9FloatTitleTest` (sa première mesure comptait un titre entier comme coupé) et un témoin de `C18tN9ModelTest`, réduit à trois noms.

## Choix (détail : `docs/decisions/c18t-n9.md`)
- Un son de l'appli posé depuis la bibliothèque garde son nom français suivi d'une marque invisible (U+2060). L'appli sait alors le traduire, même si la langue change après. Un fichier à moi n'est pas marqué.
- Un nom de kit s'affiche tel que le pad le garde. Dans un morceau déjà enregistré, un nom coupé net à 18 lettres finit par « … » après un mot entier, et sa tuile reste cochée (voir « Accord avec C18T-R50 »).
- `ci.yml` lit NUMBER et FIX dans `AppInfo.kt`. Commandes jouées sur le vrai fichier avec le code 4321 : « Version 37.7.4321 » et « 37.7.4321 ». Le versionCode reste en fin de nom.

## Non pris (hors liste), lignes voulues mot pour mot
Ces lignes n'ont été ni compilées ni testées.
- `AppRoot.kt:381` : `if (!done(pcm, com.pocketstudio.model.DefaultNames.ofLibrary(option.name.substringBefore(" · ")))) libraryVm.notice(tr("Un son est encore en train d'être posé ou enregistré : réessaie dans un instant."))`
- `AppRoot.kt:3770` : `if (!rhythmVm.placeOnPad(pcm, com.pocketstudio.model.DefaultNames.ofLibrary(option.name.substringBefore(" · ")), oneShot = true)) {`
- `AppRoot.kt:3780` : `if (!rhythmVm.addPadLayer(lane, pcm, com.pocketstudio.model.DefaultNames.ofLibrary(option.name.substringBefore(" · ")))) {`
- `AppRoot.kt:6338` : `val name = own?.name ?: com.pocketstudio.model.DefaultNames.ofLibrary(option.name.substringBefore(" · "))`
- `AppRoot.kt:6290`, la coche du pad live, à poser avec la ligne 6338, sinon la coche se perd : `.firstOrNull { o -> o.name.substringBefore(" · ") == n || o.name == n || (o.ref !is com.pocketstudio.app.library.SoundRef.Mine && com.pocketstudio.model.DefaultNames.ofLibrary(o.name.substringBefore(" · ")) == n) }?.ref`
- `app/build.gradle.kts:53`, `val phase = 22` : plus personne ne la lit, à retirer. Le commentaire de `ci.yml:62` dit encore « v0.<phase>.<code> ».
- Un son garde 40 signes en tout (`PadSamples.kt`, `Project.kt`) : un nom de kit qui ne tient pas dans cette place finit encore par « … » après un mot entier. Le garder en entier demande de changer le modèle.

## À savoir
- Un son posé avant ce lot n'a pas la marque : il garde son nom français.
- Un lecteur qui afficherait le nom brut montrerait le français, sans signe visible en plus. Aucun trouvé en cherchant les usages dans le code.
- Un nom de 40 signes ou plus perd la marque à l'enregistrement ; dès 32 environ quand « (pad 12) » s'y ajoute (`RhythmViewModel.kt:2387`). Il reste alors en français.
- Sons choisis par l'assistant (`SoundLibraryViewModel.kt:1393`, interdit) : pas marqués, donc toujours en français sur le pad.
- `LivePadsFullScreen.kt:873` (interdit) devine couleur et icône d'un pad live dans le nom traduit : dans une langue dont le mot n'y est pas reconnu, un son marqué peut perdre les siennes.
- En anglais, un fichier à soi nommé « Low tom » peut faire cocher la tuile « Tom grave » de l'appli : la coche compare des noms, pas l'origine.
- Une piste grave nommée « Basse et basson » peut maintenant être proposée comme mélodie.
- Aucun test ne passe par `AppRoot.kt` : la pose jusqu'au pad est refaite dans le test, pas jouée.
- Lecteurs de l'ancien nom de version, vérifiés en lisant le code : `UpdateChecker.kt`, `scripts/local-release.sh`, `scripts/real-projects.sh`, `scripts/upgrade-fixtures/make.sh`, `ci.yml:69`. Ils prennent ce qui suit le dernier point, ou ne lisent pas ce nom. Aucun ne casse.
- Anciens tests qui exigeaient le défaut : `C18t65KitTest#aLongKitNameIsNotCutInTheMiddleOfAWord` et `#aLongKitNameOfOneWordSaysItGoesOn` attendent la coupe à 18 lettres. Déjà rouges à mon départ (rejoués avec l'ancien `KitAndPadSheets.kt`), remplacés par `C18tN9NamesTest#aKitNameThatFitsIsWhole` et `#theTileOfAKitNameTooLongIsMarked`. `#theTileOfAPackOfAVeryLongNameIsMarked`, rouge à mon départ, est vert.
- Aucune phrase neuve, aucun catalogue touché. Clés orphelines à cause de ce lot : aucune.
- Aucune capture faite, rien essayé sur un vrai téléphone.

## Vérifications sur `5f7c64593`
- `scripts/bench/garde-transverse.sh` : partie appli verte, 48 classes, 757 tests. La partie langues est rouge sur le seul `I18nCatalogTest#noTranslationIsLeftUnused`, hérité : 12 traductions orphelines, comme dans le rapport de C18T-N5. Le script sort donc en erreur.
- `:project-model:test` en entier : 1 seul rouge, ce même test.
- Tests ciblés de l'appli : 735 tests, 3 rouges hérités : les deux de `C18t65KitTest` nommés plus haut, et `C18t04LiveKeysTest#theNamesShowUnderTheBlackKeysInBigLetters` (annoncé par la fiche, pas rejoué sur la base).
- `scripts/bench/selftest.sh` : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés.
- `python3 scripts/ci/shards.py policy` : OK.
- Les six `CaptureMatrix*` ne sont pas rejouées : aucun fichier du Pad Live n'est touché.

## Tests
tests: *C18tN9*, *C18t65*, *C18t66*, *C18t36*, *C18tN5*, *T14KitNameFollowsStyleTest, *RepAssistantKitVoicesTest, *L35FloatChordPadsTagsTest, *C18t04*, *SimpleMixWholeWordsTest, *Tour8KeyboardBigFontTest, *VersionUniqueTest, *LivePads*, *PadSheet*, *Guide*, com.pocketstudio.app.library.*
Fusion du relais, après la première relecture : `eq/c18t-n2` 9b5d195f, qui apporte aussi le lot 11 et le paquet 50 (fusion 96689667, sans rebase). Deux conflits, gardés de notre côté : les imports et un commentaire de `LiveFx.kt` ; `SongTimeline.kt`, où la version du lot 70 (`isUnderWay`) couvre aussi le passage du morceau que gardait l'autre côté. Aucun fichier de ce lot n'a changé. Rejoués après la fusion : `:project-model:test` entier (2082 tests), la garde transverse, 798 tests ciblés de l'appli : les quatre mêmes rouges hérités, aucun neuf : `I18nCatalogTest#noTranslationIsLeftUnused`, `C18t04LiveKeysTest#theNamesShowUnderTheBlackKeysInBigLetters` et les deux de `C18t65KitTest`. Self-test : 401 verts, 0 rouge (un premier passage s'était arrêté en rouge parce qu'un commit de ce rapport est tombé pendant son contrôle du tampon ; rejoué sans y toucher).

### Accord avec C18T-R50 (commit 23cc8477)

- `a632704b79` était déjà là, arrivé avec N2 : reprise vide. `79b62cb58d` est repris par `cherry-pick -x`, un conflit dans `KitAndPadSheets.kt`. Sa version est gardée, avec ses tests, sans en changer un seul.
- Deux règles se contredisaient sur un seul cas : un nom de 18 lettres pile. Sur les pads, rien ne le distingue d'un ancien nom coupé net à 18. Choix : un nom que l'appli connaît (« Sélection Boom bap ») reste entier ; un nom inconnu se lit comme un ancien nom coupé.
- Cas changé dans mon test `C18tN9NamesTest#aKitNameThatFitsIsWhole` : l'ancien texte attendait « Superpercussionnis » entier. Il attend maintenant « Superpercussionniste » entier, et `#aKitNameOfEighteenLettersReadsAsAnOlderSongs` attend « Superpercussionnis… ». Phrase qui le remplace : « Un kit d'un morceau déjà enregistré, au nom coupé à 18 lettres, finit par « … ». »
- Reste donc : un kit à moi dont le nom fait 18 lettres pile perd son dernier mot sur la puce (sa tuile reste cochée, son nom sur les pads est entier).
- Tests après cette reprise : `C18t65KitTest` entier vert, cas « saved before » compris ; 806 tests ciblés de l'appli, 1 rouge hérité, `C18t04LiveKeysTest#theNamesShowUnderTheBlackKeysInBigLetters` ; garde transverse : partie appli verte, partie langues rouge sur le seul `I18nCatalogTest#noTranslationIsLeftUnused`, hérité. Self-test non rejoué depuis (vert sur la fusion 96689667 ; aucun fichier du banc touché ensuite).
- Vu par la relecture, laissé : hors français, la tuile de « Sélection Boom bap » n'est pas cochée, car la puce est traduite et la tuile non (`RhythmViewModel.kt:8297`, interdit ; moyen, déjà là avant). Mineurs : deux longs noms qui se lisent pareil ne cochent aucune tuile ; un ancien « Sélection Drum & bass » s'affiche « Sélection Drum &… » ; le commentaire de `KitAndPadSheets.kt:102` ne dit pas le cas des 18 lettres ; celui de `C18t65KitTest#theTileOfAPackOfALongNameIsMarked` est périmé.

fichiers: app/src/test/java/com/pocketstudio/app/rhythm/C18t65KitTest.kt, .github/workflows/ci.yml, app/src/main/java/com/pocketstudio/app/guide/GuideNav.kt, app/src/main/java/com/pocketstudio/app/library/LibraryScreen.kt, app/src/main/java/com/pocketstudio/app/rhythm/KitAndPadSheets.kt, app/src/main/java/com/pocketstudio/app/synth/FloatingKeyboard.kt, app/src/test/java/com/pocketstudio/app/C18tN9NamesTest.kt, app/src/test/java/com/pocketstudio/app/synth/C18tN9FloatTitleTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/DefaultNames.kt, project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideStart.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18tN9ModelTest.kt
chemin: Guide, mélodie du morceau, basson grave | test: C18tN9NamesTest#aLowBassoonIsTheMelody
chemin: Notes de la version publiée, numéro | test: C18tN9NamesTest#theReleaseHasTheAppsVersionName
chemin: Notes de l'aperçu, numéro | test: C18tN9NamesTest#thePreviewsNotesSayTheAppsVersionName
chemin: Rythme, puce « Kit », nom long | test: C18tN9NamesTest#aKitNameThatFitsIsWhole
chemin: Rythme, feuille « Kit ▾ », tuile au nom long | test: C18tN9NamesTest#theTileOfAKitNameTooLongIsMarked
chemin: Bibliothèque, « Poser » un son du kit, en anglais | test: C18tN9NamesTest#aKitSoundPlacedFromTheLibraryIsTranslatedOnItsPad
chemin: Bibliothèque, coche du son du pad | test: C18tN9NamesTest#theKitSoundOnAPadIsMarkedInTheLibrary
chemin: Bibliothèque, coche du son du pad live | test: C18tN9NamesTest#theKitSoundOnALivePadIsMarkedInTheLibrary
chemin: Rythme, feuille du pad, son coché | test: C18tN9NamesTest#theKitSoundOnAPadIsMarkedInThePadsSheet
chemin: Clavier flottant, titre à 130 % | test: C18tN9FloatTitleTest#theTitleIsWholeAt130
chemin: Clavier flottant, titre à 130 %, petit téléphone | test: C18tN9FloatTitleTest#theTitleIsWholeAt130OnASmallPhone
corrige: AIL-36 | gravité: mineur
corrige: V1-268 | gravité: mineur
corrige: C18-rythme-253 | gravité: mineur
corrige: V1-150 | gravité: mineur
