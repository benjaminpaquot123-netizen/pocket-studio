# Relecture neuve de dix-sept preuves rejouées du paquet 55 (deuxième série)
relu : 10ae3751138870f8add20bb5bd4f7e9c98495761

Le relecteur n'a rien rejoué : ni test, ni compilation. Il a lu les sorties. Les lignes « rouge constaté » disent ce que j'ai lu dans les XML déposés, comparé au code des deux commits.

## Ce qui est vérifié
- **Parents** : chacun des dix-sept verts a un seul parent, celui écrit dans `rouge.txt`, et se trouve dans l'histoire de la tête relue.
- **Appli** : chaque vert change au moins un fichier de l'appli (pour `4dae2bf3` et `d9485ae0`, dans `project-model/src/main` seulement). Aucun ne touche un fichier de test : les tests nommés sont donc les mêmes aux deux commits. Ils y existent, sans `@Ignore`.
- **XML** : chaque test nommé échoue dans `TEST-*.xml` sur une assertion du test, et passe, non sauté, dans `vert.xml`. Aucune erreur d'outil ni de compilation à la place d'un rouge.
- **Sorties brutes** : aucune ne manque. Les XML déposés sont identiques, octet pour octet, à ceux des rejeux.
- **Dates** : rejeux du 2026-12-31, de 07:12 à 11:14 UTC, après tous les commits ; le rouge toujours avant le vert.
- **Code** : les différences lues expliquent les passages au vert, avec les nuances ci-dessous.
- **Contenu** : ni secret, ni chemin personnel, ni nom de chanson trouvés dans les dix-sept dossiers (recherche par motifs et lecture des messages d'échec) ; machine « vm », projets d'essai aux noms fabriqués.

## Réserves sur les preuves
1. **Mineur, `4dae2bf3` et `76555e96`** : le vert ne change rien pour l'utilisateur. Le test compare le nom écrit dans `tr(…)` à une liste d'expressions admises ; le vert renomme `stem` en `first`, ou passe par `e.name`, deux noms déjà dans la liste. Le rouge est vrai, mais la preuve montre une règle d'écriture respectée, pas un défaut d'écran corrigé. Le test ne dit pas non plus que les textes de cette variable sont traduits.
2. **Mineur, `d80d04ed`, `7413dd42` et `c7445694`** : même test, même portée. Le texte est maintenant écrit en clair dans `tr("…")`, ce que les autres contrôles de traduction savent lire. L'icône changée par `c7445694` n'est pas couverte par ce test.
3. **Mineur, classe encore rouge après le vert, `I18nCatalogTest`** : `noTranslationIsLeftUnused` reste rouge pour `d80d04ed`, `7413dd42`, `4dae2bf3` et `76555e96`, avec le même message avant et après. Pour `feefdfb1`, il est rouge aussi des deux côtés dans le même passage (145 tests), hors de la classe nommée ; le XML déposé ne le montre pas. Ces verts ne l'ont pas causé et ne le corrigent pas.
4. **Mineur, classe encore rouge après le vert, `d9f3040d`** : `veryLargeTextFirstChaptersSmall` et `veryLargeTextChaptersAtTheStepSmall` restent rouges, avec le même message qu'au parent (« Chapitres » en très grande police). La preuve vaut pour le graphe sous le doigt, pas pour toute la classe.
5. **Mineur, `c158faa1`** : au parent, la fonction testée `TutoKit.away` est une ébauche, posée par le commit rouge, qui répond toujours « non ». Le rouge est donc obtenu d'avance. Le test prouve le calcul, pas la phrase affichée : le branchement dans `TutoPanel` et `AppRoot` est lu, non testé ici.
6. **Mineur, `c4a37ee6`** : le rouge porte aussi une erreur secondaire (moteur natif absent de la machine). L'échec principal est bien l'assertion du test, et le vert passe sans cette erreur.
7. **Mineur, `feefdfb1`** : le vert change aussi `AcidScreen.kt` et les textes hindi et polonais, que ce test ne couvre pas.
8. **Mineur, `ffe807f1`** : trois cas de `TabletLandscapeScreenshotTest` sont sautés des deux côtés, par une condition du test ; sans lien avec le cas nommé.

## Non mesuré
- Aucun rejeu de ma part : la bonne version du code pendant chaque rejeu se déduit des messages et des lignes ; les journaux n'écrivent pas le sha.
- L'état de ces tests sur la tête relue, après les fusions.
- Le rendu sur un vrai téléphone.

## Preuves
rouge constaté : d80d04ed929918e10649c033865a9cc4049c0487 : rejoué sur cf12c508569b27ec1849ffd5d29f76e74d194ea4 : I18nCatalogTest#everyTextPassedInAVariableComesFromACheckedSource rouge (ligne 149, « tr() with a variable whose texts nobody checks », TutoPanel.kt: TEMPO_LEFT ; 2 rouges sur 13), passé au vert
rouge constaté : feefdfb1079d58982f7250b6e9fb88ff101e2969 : rejoué sur deb1942d8a83b1a8a40d9d8b99f54e3a79cec639 : KoreanRegisterTest#noFormalEndings rouge (ligne 36, deux phrases coréennes au ton trop formel, dont « Verrou éteint… » ; 1 rouge sur 4), passé au vert
rouge constaté : ffe807f1eb6db5a0502de7e39847b891969c8f4b : rejoué sur 701a406969171481350f96e1864ff016584d9c6c : ScreenScanTest#census[ScreenshotTest.liveFx] rouge (ligne 135, « CONTRAST 3 > 0 », « ← Sombre » à 2.60:1 au lieu de 4.5:1 ; 3 rouges sur 324), passé au vert
rouge constaté : 7413dd42a4284b61f08c3401aada4481e04d1d7a : rejoué sur 828fc5c3a4f4910e8bb1911c5907656a9092fb1a : I18nCatalogTest#everyTextPassedInAVariableComesFromACheckedSource rouge (ligne 149, TutoPanel.kt: f ?: "Tous" ; 2 rouges sur 13), passé au vert
rouge constaté : 69157e1d89d0866c6572f2329dcd3e90028251cc : rejoué sur f5382b6c77344a505f83165baf9ff2b0399f2d04 : I18nCatalogTest#catalogsAreValidAndHaveTheSameKeysInEveryLanguage rouge (ligne 487, « area rep_t17_remix: en and pl differ » ; 1 rouge sur 13), passé au vert
rouge constaté : 4dae2bf3e466a722a146ef3907593a2a25ac09b4 : rejoué sur 0bc458700a94134f036277808891104f5d24aba7 : I18nCatalogTest#everyTextPassedInAVariableComesFromACheckedSource rouge (ligne 149, DefaultNames.kt: stem ; 2 rouges sur 13), passé au vert
rouge constaté : 76555e96e5999952273ffa3d8ff9605a6a763f57 : rejoué sur 32fc8d29215b77d6dfd764f9c9800bb8cecdbec7 : I18nCatalogTest#everyTextPassedInAVariableComesFromACheckedSource rouge (ligne 149, RealInstruments.kt: tried.entry.name ; 2 rouges sur 13), passé au vert
rouge constaté : c7445694bb08b4c0975e72d168fa6bffbc609db9 : rejoué sur 4c618d9f21dcfb584fc81fa35e8eaf45a7443988 : I18nCatalogTest#everyTextPassedInAVariableComesFromACheckedSource rouge (ligne 149, WorkshopScreen.kt: if (half) "Mes bouts" else "L'atelier" ; 1 rouge sur 13), passé au vert
rouge constaté : d9485ae0b43e2dab71decc7818074d7e8f35d52c : rejoué sur e63853d569b0c55682c7dd3838784ede44cdf2d3 : T11FillShowCountTest#theDemoLightsTheCellsTheWordsCount rouge (ligne 42, reggaeton et synthwave : 4 cases allumées, les mots en demandent 3 ; 1 rouge sur 1), passé au vert
rouge constaté : c158faa1f9a905b58ae8ac40d2beaffe50c0caaa : rejoué sur 96b00927e290b94b39d0635f505a7dbafe21df6b : T11KitAwayTest#theReadyStepDoesNotSayTheKitIsThereAfterLater rouge (ligne 28, « house: « Plus tard », the kit is away » ; 1 rouge sur 1), passé au vert
rouge constaté : 455d2b6135bc369396531320a63355ef34b5440c : rejoué sur 3537e38f17759e7dc01d8cc309fa79c88f7fd4f3 : T1814PanneauTest#readingOnNeverCutsADefinition rouge (ligne 272, « a line of the definitions cut », Mesure lue à 0.89 ; 2 rouges sur 12), passé au vert
rouge constaté : d45062cd43ce8f7de236df104bd78119740e0c71 : rejoué sur 9e87663007ce6b7118d131838b5689301e101bb2 : T1814PaysageTest#theNextVolumeIsOverTheFoldedPanel rouge (ligne 91, le volume suivant descend à 568 sous le haut du panneau ; 4 rouges sur 36), passé au vert
rouge constaté : d9f3040d63bfb6677409de98aa6324bd0fb67b62 : rejoué sur 53cb81c0234bffc2048d098398172e52b0660e37 : SimuCma47EtatsTest#theGraphStaysUnderTheFinger rouge (ligne 338, « le graphe a bougé sous le doigt », 787 attendu, 751 lu ; 10 rouges sur 20), passé au vert
rouge constaté : e1155b64a06ea3d97621dfe56056ae1553467ade : rejoué sur e66e270c60dbda4c9daba78e8b4ed5cdbdca8b0d : T11AppFlacLimiterTextTest#flacSaysTheLimiterStaysEverywhere rouge (ligne 42, export_no_limiter encore choisi en FLAC ; 1 rouge sur 2), passé au vert
rouge constaté : e08196a94b757327c7f046f71de8c503ae102f1b : rejoué sur 181a130ff904ec216ab1ba6bfd6bb31d28b79af7 : T11AppTallPartKeepsButtonsTest#aTallPartRowLeavesTheNextButtonInPlace rouge (ligne 68, bouton passé de 158 à 261 px ; 1 rouge sur 1), passé au vert
rouge constaté : c4a37ee65e74962aed3b2b62281a6b3ee3e55c5c : rejoué sur ec42c14711000a91c50f5a5c2adac47c41aa3041 : PartPlayWholeRowTest#theGeneralPlayWithPartLoopOnStillLoopsTheSceneAlone rouge (ligne 99, [part 0] attendu, [part 0 row 0] lu ; 1 rouge sur 3), passé au vert
rouge constaté : 4b490308a90668b54402c941d894f73bc85a9a3e : rejoué sur 7ae6046338bc6eeb78609b7c9d569fc704495768 : T11AppPartBeforeEndingTest#aNewPartGoesBeforeTheEnding rouge (ligne 41, « the ending stays last », Fin attendue, vide lu ; 2 rouges sur 2), passé au vert

Verdict : 0 bloquant, 0 grave
