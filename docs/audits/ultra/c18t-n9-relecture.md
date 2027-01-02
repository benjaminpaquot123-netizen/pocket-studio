# C18T-N9 : relecture neuve

relu : 23cc847784e1b6f4bb5d3810ff0b59c5f4b84857

(Première relecture sur 5f7c6459, ci-dessous ; la fusion du relais puis la reprise de C18T-R50 ont été relues ensuite par deux autres relecteurs neufs, à la fin.)

Je n'ai lancé aucun test ni Gradle. J'ai lu le code et, à la fin, les journaux de tests que l'équipe avait déjà produits (constat 1).

## Vérifié point par point
1. **Basson et Guide** : bon. `GuideStart.isBass`, `GuideTracks` et `TrackRoles.bassTrackIds` écartent tous le basson.
2. **Basson en mélodie** : bon. `mainTrackOf` et `recordTrackOf` l'acceptent. Un cas limite : constat 5.
3. **Version publiée** : bon. Deux lignes de `ci.yml` changent (885, 905) ; aucun job, étape ni limite. NUMBER et FIX n'ont qu'une ligne chacun dans `AppInfo.kt`. Aucun lecteur de l'ancienne forme ne casse (`UpdateChecker.kt`, `local-release.sh`, `real-projects.sh`, `upgrade-fixtures/make.sh`, `ci.yml:69`).
4. **Nom du kit** : bon dans la place d'un pad. Au-delà, « … » vient de la limite de 40 signes d'un son, comme le brouillon le dit. Les anciens noms coupés à 18 lettres gardent leur coche.
5. **Nom traduit** : tenu depuis la bibliothèque. Pas encore depuis la feuille du pad, les couches et le choix du pad live (`AppRoot.kt`, interdit au lot, déclaré). Export, renommage, tempo, colonnes du Live et « Mes sons » passent par un affichage qui retire la marque.
6. **Clavier flottant à 130 %** : bon à la lecture.

**Brouillon du rapport** : les numéros de ligne d'`AppRoot.kt` (381, 3770, 3780, 6290, 6338) sont exacts, et les lignes proposées paraissent compilables. Les lignes 6290 et 6338 vont bien ensemble. Les deux tests de `C18t65KitTest` étaient bien déjà rouges avant ce lot, d'après l'ancien code.

## Constats
1. **moyen** : trois tests ciblés sont rouges dans le journal de l'équipe (`cible.txt`), et un quatrième dans `langues.txt`.
   - `C18t65KitTest#aLongKitNameIsNotCutInTheMiddleOfAWord` (l.136) et `#aLongKitNameOfOneWordSaysItGoesOn` (l.139) exigent encore la coupe à 18 lettres. Le brouillon les dit remplacés, mais ils sont toujours là : la CI du paquet sera rouge tant qu'ils ne sont pas recalés.
   - `C18t04LiveKeysTest#theNamesShowUnderTheBlackKeysInBigLetters` (l.144) : « Do is shown (0, 0, 0, 0) ». Absent du brouillon. Rouge hérité et déjà connu (`docs/audits/ultra/EN-COURS.md:873`) : à citer dans le rapport.
   - `I18nCatalogTest#noTranslationIsLeftUnused` : 12 traductions que rien n'affiche. Absent du brouillon. Le lot ne retire aucun texte, donc sans doute antérieur, non prouvé.
2. **mineur** : `KitAndPadSheets.kt` (`PadSheetUi.current`) et `LibraryScreen.kt:219-222` comparent des noms traduits sans savoir si le son est à moi. Scénario : en anglais, mon fichier « Low tom » est sur un pad ; la tuile « Tom grave » de l'appli est cochée à tort.
3. **mineur** : `LivePadsFullScreen.kt:873-886` (`familyOf`, interdit au lot) lit la famille d'un pad live dans le nom traduit. Scénario : dans une langue dont le mot n'est pas reconnu, un « Charley » posé depuis la bibliothèque perd sa couleur et son icône ; le nom français brut était reconnu. À noter dans « À savoir ».
4. **mineur** : `RhythmViewModel.kt:2387-2396` (`nameOfItsOwn`) coupe avant d'ajouter « (pad 12) ». La marque se perd donc dès 32 lettres environ. Le brouillon dit « 40 signes ou plus » : à corriger.
5. **mineur** : `GuideNav.kt:197` et 219. Une piste grave « Basse et basson » passe `highEnough`, alors que son nom dit aussi « basse » : `recordTrackOf` peut la proposer. Piste : `isBassoonName(nom) && !isBassName(nom)`.
6. **mineur** : `SoundLibraryViewModel.kt:1393`. Les sons choisis dans l'assistant ne sont pas marqués : en anglais, leur nom reste français sur le pad. Le brouillon ne cite que `AppRoot.kt`.
7. **mineur** : le brouillon cite `docs/decisions/c18t-n9.md`, absent du commit relu, et `@VERIF@` reste à remplir.
8. **mineur** : aucun test ne passe par `AppRoot` (`C18tN9NamesTest` refait lui-même la coupe à « · »), ni ne pose un nom marqué dans une case, une piste ou un pad live. Une régression là ne se verrait pas.

## Seconde relecture neuve : la fusion 96689667 (520899ff + 9b5d195f)

- Conflits (`LiveFx.kt:36-51`, `SongTimeline.kt:197-200`) : fusion automatique refaite et comparée, rien de perdu. Les quatre imports arrivés sont présents ; `isUnderWay` a, pour le passage du remix, la même condition que le côté arrivé, et y ajoute batterie, 303, voix et instruments. Les tests de `splitSongPart` des deux côtés sont là.
- Fusions automatiques : les 10 fichiers du lot sont identiques avant et après ; les 14 `c18t_44.json` gardent leurs textes ; aucune clé en double dans un même catalogue (non cherché d'un fichier à l'autre).
- Aucun marqueur de conflit, aucun lien symbolique.
- Résultats lus sur le disque : modèle 2082 tests, 1 rouge ; appli 798 tests, 3 rouges, tous nommés au rapport. Leur caractère hérité repose sur le rapport, non rejoué.
- Mineur, `c18t-n9-rapport.md:61` : les rouges n'étaient pas renommés à cet endroit. Fait depuis.

## Troisième relecture neuve : la reprise de C18T-R50 (23cc8477)

Lecture seule, aucun test lancé par le relecteur. Conflit bien résolu : tout l'apport de 79b62cb58d est là, les deux cas de l'ancien `keptAs` sont repris. Vérifiés à la lecture : 18e signe = espace, textes de l'appli plus longs que 18, coût de `I18n.table` (en cache).

1. Moyen, déjà là avant : `KitAndPadSheets.kt:179-183`, hors français la tuile d'un pack au nom traduit n'est pas cochée (`RhythmViewModel.kt:8297`).
2. Mineur : `KitAndPadSheets.kt:182`, deux longs noms qui se lisent pareil ne cochent aucune tuile ; avant, leurs 18 lettres les séparaient. Sans effet avec les packs fournis.
3. Mineur : `KitAndPadSheets.kt:117`, un ancien « Sélection Drum & bass » s'affiche « Sélection Drum &… ».
4. Mineur : `KitAndPadSheets.kt:102`, le commentaire ne dit pas le cas d'un nom neuf de 18 lettres pile.
5. Mineur : `C18t65KitTest.kt`, commentaire de `theTileOfAPackOfALongNameIsMarked` périmé.
6. Mineur : sans test, le 18e signe = espace, une autre langue, deux packs qui se lisent pareil.

Verdict : 0 bloquant, 0 grave
