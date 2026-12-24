# C18T-92 : rapport (Clavier zoomé, page voix, longueur des notes)

Branche `eq/c18t-92`, posée sur les têtes finies de `eq/c18t-04` (ddea3749), `eq/c18t-02` (8990b1ea) et `eq/c18t-16` (2e2e544a), fusionnées ici. Code `a381794f`.
État : trois points tentés, aucun « déjà fait », aucun bloqué.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| T17-24 (grand affichage) | La touche entière reste visible et jouable au-dessus des onglets, avant et après ma première note. | tenté |
| V1-246 | En mode Simple, chaque texte envoie vers un onglet qui existe avec ce nom à l'écran. | tenté, sur la page « Ma voix » |
| C18-morceau-34 (suite) | Un réglage a le même chiffre partout. | tenté |

## Rouge puis vert
- `c5d88f6b` rouge, `7ed9288b` vert.
- Rouge du Clavier (360 × 780 dp) : à 130 %, la touche va de 488 à 638 dp et le sol (Guide ou onglets) est à 520. À 115 %, elle finit à 638 pour un sol à 598 : ce zoom-là était cassé aussi. En 360 × 740 à 130 %, sol à 489.
- Vert : la touche va de 330 à 480 dp, à 115 comme à 130 %. À 100 %, rien ne bouge (408 à 558, sol à 604).
- `RepT17MixKeepTest#myFirstNoteMovesNoKeyInBigText` était rouge sur la base, il est vert.
- Page voix : 3 rouges (français, anglais, texte à 200 %). Longueur : 2 rouges (0,296 se lisait 29 %, au lieu de 30).
- Après une première relecture neuve : `ee4835bf` rouge, `a381794f` vert. L'astuce de latence de la page voix, en Simple, envoyait à « Plus › Latence », un onglet absent (3 rouges : français, anglais, 200 %) ; et avec l'interface à 85 %, le grand texte du téléphone à 130 % perdait « touches d'abord », un recul de `7ed9288b` (1 rouge).
- `C18t92SongTabNameTest#theFullAppKeepsStructure` (témoin) était d'abord faux : la carte ne sort qu'avec une piste. Corrigé avant le commit rouge, il n'a tourné dans sa bonne version que sur le code corrigé.

## Choix (retour arrière : annuler `a381794f`, puis `7ed9288b`)
- Clavier : les touches passent en premier quand texte du téléphone × taille de l'interface atteint 1,15, le seuil déjà en place. C'est le produit que fait déjà `Spaces.kt`, sauf sous 100 %, où la taille de l'interface ne retire rien au texte du téléphone.
- La piste de la fiche (`|| screenHigh < 330.dp`) n'est pas prise : elle change la disposition dès qu'un panneau rétrécit la page, même à 100 %. Je ne l'ai pas mesurée moi-même ; le rapport de REP-BARRE-PRISE la disait verte sur `RepT17MixKeepTest` et `Tour8KeyboardBigFontTest`.
- Page voix : en Simple, la carte dit le texte existant « Le morceau est vide : ajoute des parties dans « Mon morceau ». », déjà traduit. L'appli complète garde son texte avec « (Structure) » : aucune clé orpheline neuve.
- Astuce de latence : en Simple, elle dit « Réglages › Latence », puis « Mesurer le retard du micro pour des prises calées », trois textes déjà traduits, ceux que montrent ces pages. Le mot « Astuce » n'y est plus en Simple ; l'appli complète garde sa phrase.
- `PlayPanel.kt` : les deux pourcentages sont arrondis au lieu d'être tronqués.

## À savoir
- La fiche dit que `PlayPanel.kt` « coupe un texte ». C'est le chiffre qui était tronqué ; le texte, lui, se lisait en entier, à 100 et à 200 %.
- À 115 et 130 %, « Clavier / Notes » et « Vider » ne sont plus au-dessus des touches : c'est la disposition qui existait déjà pour le grand texte du téléphone.
- V1-246 : restent à trier `RhythmViewModel.kt` et `session/TimelineScreen.kt`, nommés par le rapport de C18T-16 (hors liste, non regardés ici).
- Aucun ancien test n'exigeait les comportements remplacés (cherché : « Structure » et le texte de la carte, l'ordre des touches au zoom, le pourcentage de longueur).
- En Simple, la carte « Enregistrer sur » ne dit plus mot pour mot pourquoi « Tout le morceau » est gris ; elle dit que le morceau est vide et où ajouter des parties.
- Écrans regardés en entier, sur `7ed9288b` : Clavier Simple à 100, 115 et 130 %, page voix en Simple. Aucune capture commitée. Pas essayé sur un téléphone.

## Vérifications sur `a381794f`
- Tests du lot, `RepT17MixKeepTest`, `Tour8KeyboardBigFontTest` et anciens tests des écrans touchés : 211 tests, 0 rouge, 1 sauté (`drive`, une entrée de siège).
- Captures de référence (`ScreenshotTest`, `UiScaleScreenshotTest`, `WriteScreenshotTest`, `RecordScreenshotTest`, `NavScreenshotTest`, `LyingSheetsScreenshotTest`, `GuideScreenshotTest`), comparées pour de bon : 128 rouges. Avec les trois fichiers d'avant le lot : les mêmes nombres de rouges par classe, et des images identiques au pixel près, sauf `tempo_sheet`, un nom de fichier que deux classes écrivent. Ils ne viennent pas du lot ; leur cause n'est pas cherchée ici.
- `scripts/bench/garde-transverse.sh` : 48 classes, 754 tests, 0 rouge ; seule la ligne « langues » est rouge, par l'hérité ci-dessous. `Tour8KeyboardBigFontTest#phone360At200`, rouge dans les rapports des bases, est vert ici (cause non cherchée).
- `:project-model:test` en entier : 1713 tests, 1 rouge hérité, `I18nCatalogTest#noTranslationIsLeftUnused` (les 7 clés d'autres lots : 5 dans `home.json`, 1 dans `record.json`, 1 dans `ultra1_export.json`).
- `scripts/bench/selftest.sh` : vert, 391 verts, 0 rouge, 168 sautés.
- Intégration `87063a71` fusionnée ensuite. Un conflit dans `padlive/PadLiveScreen.kt` (hors liste) : chaque côté ajoutait une déclaration au même endroit (`SOUNDS_LAND_MS`, `padWithRoom`), les deux sont gardées, rien d'autre n'est touché. Rejoué sur la tête fusionnée : les tests ci-dessus et ceux de Pad Live, 1160 tests, 0 rouge, 138 sautés.

## Tests
tests: *C18t92*, *RepT17MixKeepTest, *Tour8KeyboardBigFontTest
fichiers: app/src/main/java/com/pocketstudio/app/synth/SynthScreen.kt, app/src/main/java/com/pocketstudio/app/synth/PlayPanel.kt, app/src/main/java/com/pocketstudio/app/audiotracks/AudioTracksScreen.kt, app/src/test/java/com/pocketstudio/app/synth/C18t92KeysZoomTest.kt, app/src/test/java/com/pocketstudio/app/synth/C18t92NoteLengthTest.kt, app/src/test/java/com/pocketstudio/app/audiotracks/C18t92SongTabNameTest.kt
fichiers: app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt project-model/src/main/resources/i18n/*/c18t_10.json project-model/src/main/resources/i18n/*/c18t_16.json

Ligne ajoutée le 2026-12-24 par PRÉPA-50 à la demande du chef : ces fichiers sont dans la branche par ses fusions (textes et écrans d'autres lots, intégration), aucun commit du lot ne les écrit.

chemin: Clavier du mode Simple, interface à 130 % | test: C18t92KeysZoomTest#theWholeKeyIsAboveTheTabsAt130
chemin: Clavier du mode Simple, interface à 115 % | test: C18t92KeysZoomTest#theWholeKeyIsAboveTheTabsAt115
chemin: Clavier du mode Simple, interface à 130 %, écran court | test: C18t92KeysZoomTest#theWholeKeyIsAboveTheTabsAt130OnAShortScreen
chemin: Clavier du mode Simple, interface à 100 % | test: C18t92KeysZoomTest#at100TheKeyboardKeepsItsOrder
chemin: Clavier du mode Simple, première note à 130 % | test: RepT17MixKeepTest#myFirstNoteMovesNoKeyInBigText
chemin: Page « Ma voix » du mode Simple, morceau vide | test: C18t92SongTabNameTest#theModeSimpleNamesItsOwnTab
chemin: Page « Ma voix » du mode Simple, en anglais | test: C18t92SongTabNameTest#inEnglishToo
chemin: Page « Ma voix » du mode Simple, texte à 200 % | test: C18t92SongTabNameTest#wholeAt200
chemin: Page « Ma voix » du mode Simple, astuce de latence | test: C18t92SongTabNameTest#theLatencyTipNamesTheWayOfTheModeSimple
chemin: Page « Ma voix » du mode Simple, astuce de latence en anglais | test: C18t92SongTabNameTest#theLatencyTipInEnglishToo
chemin: Page « Ma voix » du mode Simple, astuce de latence à 200 % | test: C18t92SongTabNameTest#theLatencyTipIsWholeAt200
chemin: Réglages du mode Simple, bouton Latence | test: C18t92SongTabNameTest#theWayOfTheTipExists
chemin: Clavier du mode Simple, interface à 85 %, texte du téléphone à 130 % | test: C18t92KeysZoomTest#thePhonesBigLettersStillPutTheKeysFirstAt85
chemin: Pistes audio de l'appli complète, morceau vide | test: C18t92SongTabNameTest#theFullAppKeepsStructure
chemin: Clavier, arpège, longueur des notes à 100 % | test: C18t92NoteLengthTest#theNearestPercentAt100
chemin: Clavier, arpège, longueur des notes à 200 % | test: C18t92NoteLengthTest#theNearestPercentAt200
corrige: T17-24 | gravité: moyen
corrige: V1-246 | gravité: mineur
corrige: C18-morceau-34 | gravité: mineur
