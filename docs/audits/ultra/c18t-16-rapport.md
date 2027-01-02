# C18T-16 : rapport (Mix : effets, courbes, master)

Branche `eq/c18t-16`, base `eq/base-c18t` `ddcdae6119`, intégration `27794fe5` déjà dedans. Code `2d03ae0210d8d552131a08063c338476fbd610f5`.
État : douze points tentés, un bloqué (V1-246), aucun « déjà fait ».

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| C18-morceau-23 | Je déplace un effet : ce sont toujours ses réglages à lui qui restent ouverts. | tenté |
| C18-morceau-25 | Après « Mettre la chaîne pro », les quatre étages sont « en place ». | tenté |
| V1-045 | Je touche « Mettre la chaîne pro » : un message ou un état visible dit qu'elle est en place. | tenté |
| V1-122 | J'ouvre le Mix : le volume général est visible, même avec les courbes ouvertes. | tenté |
| C18-morceau-36 | En 3/4, le texte dit un tiers de mesure, ou ne dit rien. | tenté |
| C18-morceau-14 | Quand je change d'outil, ma ligne commencée est oubliée. | tenté |
| V1-215 | Je règle le pan : un bouton « Centre » visible le remet au milieu d'un toucher. | tenté |
| C18-morceau-34 | Un réglage a le même chiffre partout. | tenté |
| C18-morceau-26 | L'ordre que je lis est l'ordre qui joue. | tenté |
| C18-morceau-17 | Une piste muette a son vumètre à zéro, en Simple comme en Pro. | tenté |
| V1-245 | Je lance la lecture : sous « Sortie », le niveau remplace « Appuie sur ▶ ». | tenté |
| V1-146 | J'exporte sans limiteur : le bilan dit que c'est normal, sans avertissement orange. | tenté |
| V1-246 | En mode Simple, chaque texte envoie vers un onglet qui existe avec ce nom à l'écran. | bloqué : le texte vu est hors de ma liste (voir plus bas) |

## Bloqué : V1-246
- Le lot nomme l'onglet « Morceau » en Simple dans la carte d'export du Mix (`mixer/MixerScreen.kt`), et les deux tests de la fiche sont verts. Mais le mode Simple ne montre jamais cette carte (`AppRoot.kt` y met `SimpleMixTab`) : l'utilisateur ne voit aucune différence.
- Le texte qu'il voit est dans `audiotracks/AudioTracksScreen.kt`, ligne 310 : « crée d'abord un morceau (Structure) ». Fichier hors de ma liste : une fiche doit le prendre. À trier avec lui : `RhythmViewModel.kt` lignes 11778 et 12528, `session/TimelineScreen.kt` ligne 697 (visibles en Simple : non établi).

## Rouge puis vert
```
e0e1020b zones: c18t text zones c18t_01 to c18t_57, declared with their empty files in 14 languages
6ad2dc16 rouge: Mix effects, curves and master (C18T-16)
65a0b2ff vert: Mix effects, curves and master (C18T-16)
5289fdb0 docs: C18T-16 decision
2fd6ef39 rouge: Mix, what the C18T-16 review found
3e964c5f vert: Mix, what the C18T-16 review found
2d03ae02 fix: the tutorial frames the Mix's master card itself
```
- La première relecture neuve (`5289fdb0`) disait 0 bloquant, 0 grave, avec des mineurs. Six tests rouges en sont sortis, verts depuis `3e964c5f` : effet ouvert suivi quand la chaîne pro le déplace, message quand le master est plein, étage en double, volume général d'un remix, verdict du bilan d'après le fichier écrit (deux tests).
- `Tuto7Cma52MixAbovePanelTest#germanSmallPhoneAt200` a rougi sur `3e964c5f` par ce lot (amener le volume poussait « Club » hors de l'écran). Vert depuis `2d03ae02` : pendant le tuto, le Mix ne se cadre pas sur le volume.
- `AbSameLevelTest` est changé comme le dit la fiche.

## À savoir
- V1-122 : tenu en 411 × 891 et téléphone couché, mesuré sans les barres de l'appli. Sur petit écran, en grand texte, Guide ouvert ou dans un remix, le volume peut passer sous le pli : sa place n'est pas réservée.
- « Ce qui joue » › « Volume général » : dans un remix dont la sortie a des effets, il mène à la carte de ces effets, pas au volume. Arriver sur le Mix depuis un autre onglet par ce chemin peut ne pas faire défiler : c'était déjà ainsi avant le lot.
- V1-146 : le verdict vient du fichier (WAV en 32 bits flottants). Si les bits ont été choisis à la main, seule la pastille renseigne, et la toucher après l'export change le verdict. Un champ dans `RhythmViewModel.kt` le réglerait (hors liste).
- « Mettre la chaîne pro » coûte plusieurs « Annuler », un par étage posé, réveillé ou déplacé. Un étage en double n'est listé qu'une fois.
- C18-morceau-17 : un son de batterie coupé seul en Pro garde son niveau dans la batterie dépliée du Simple.
- C18-morceau-34 : tenu au Mix ; `synth/PlayPanel.kt` lignes 103 et 105 tronque encore (hors liste).
- Clés orphelines par ce lot : aucune.
- Captures regardées en entier, aucune commitée. Pas essayé sur un téléphone.

## Vérifications sur `2d03ae02`
- C18t16 et anciens tests des fichiers touchés : 317 tests, 0 rouge. `ScreenshotTest` et `UiScaleScreenshotTest` : 274, 0 rouge.
- `garde-transverse.sh` : ROUGE par les seuls rouges hérités. 48 classes, 754 tests, 1 rouge `Tour8KeyboardBigFontTest#phone360At200` ; et « langues ».
- `:project-model:test` en entier : 1704 tests, 1 rouge `I18nCatalogTest#noTranslationIsLeftUnused` (7 clés orphelines d'autres lots : 5 dans `home.json`, 1 dans `record.json`, 1 dans `ultra1_export.json`).
- `selftest.sh` : vert, 391 verts, 0 rouge, 168 sautés (tous connus).

## Tests
Les zones de textes vides `c18t_01` à `c18t_57` et leur déclaration viennent du commit du chef repris tel quel (`e0e1020b`) ; le lot n'écrit que `c18t_16.json`.
tests: *C18t16*, *AbSameLevelTest
fichiers: app/src/main/java/com/pocketstudio/app/export/ExportBilan.kt, app/src/main/java/com/pocketstudio/app/mixer/AutomationCard.kt, app/src/main/java/com/pocketstudio/app/mixer/Console.kt, app/src/main/java/com/pocketstudio/app/mixer/EffectsBox.kt, app/src/main/java/com/pocketstudio/app/mixer/EffectsPanel.kt, app/src/main/java/com/pocketstudio/app/mixer/MasterLoudness.kt, app/src/main/java/com/pocketstudio/app/mixer/MasterPro.kt, app/src/main/java/com/pocketstudio/app/mixer/MixerScreen.kt, app/src/main/java/com/pocketstudio/app/mixer/SimpleMix.kt, app/src/test/java/com/pocketstudio/app/export/AbSameLevelTest.kt, app/src/test/java/com/pocketstudio/app/export/C18t16NoLimiterTest.kt, app/src/test/java/com/pocketstudio/app/mixer/C18t16ChainStateTest.kt, app/src/test/java/com/pocketstudio/app/mixer/C18t16ChainTest.kt, app/src/test/java/com/pocketstudio/app/mixer/C18t16MixTest.kt, app/src/test/java/com/pocketstudio/app/mixer/C18t16MixerTest.kt, app/src/test/java/com/pocketstudio/app/mixer/C18t16SendWordsTest.kt, app/src/test/java/com/pocketstudio/app/mixer/C18t16WaltzTest.kt, app/src/test/java/com/pocketstudio/app/nav/C18t16EffectsTest.kt, app/src/test/java/com/pocketstudio/app/nav/C18t16SimpleOutTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt, project-model/src/main/resources/i18n/*/c18t_*.json
chemin: Mix, déplacer un effet ouvert | test: C18t16ChainTest#theOpenEffectStaysOpenWhenMoved
chemin: Mix, « Mettre la chaîne pro » déplace l'effet ouvert | test: C18t16ChainStateTest#theOpenEffectStaysOpenWhenTheProChainMovesIt
chemin: Mix, chaîne pro avec un étage coupé | test: C18t16EffectsTest#theProChainWakesAStageThatReadsAbsent
chemin: Mix, sous « Mettre la chaîne pro » | test: C18t16ChainStateTest#theChainPutInPlaceIsSaidByItsButton
chemin: Mix, « Mettre la chaîne pro » sans place libre | test: C18t16ChainStateTest#aFullMasterSaysWhyTheChainIsNotWhole
chemin: Mix, à l'ouverture, téléphone debout | test: C18t16MixerTest#theGeneralVolumeIsInSightWhenTheMixOpens
chemin: Mix, à l'ouverture, téléphone couché | test: C18t16MixerTest#theGeneralVolumeIsInSightLyingDown
chemin: « Ce qui joue », Volume général, dans un remix | test: C18t16MixerTest#whatPlaysLandsOnTheGeneralVolumeOfARemix
chemin: Mix, courbes, morceau en 3/4 | test: C18t16WaltzTest#aBeatOfAWaltzIsNotAQuarterOfItsBar
chemin: Mix, courbes, ligne commencée puis autre outil | test: C18t16MixTest#aLineLeftHalfwayDoesNotEndAtTheNextTouch
chemin: Mix, courbes, ligne commencée puis zone | test: C18t16MixTest#aLineLeftHalfwayIsNotAZonesFirstTouch
chemin: Mix, pan d'une piste | test: C18t16MixerTest#aVisibleCentreButtonPutsThePanBack
chemin: Mix, envois d'une piste | test: C18t16SendWordsTest#aSendOfTwentyNineReadsTwentyNine
chemin: Mix, liste de la chaîne pro | test: C18t16EffectsTest#theProChainIsInTheOrderItShows
chemin: Mix, chaîne pro avec un étage en double | test: C18t16EffectsTest#aStageThereTwiceStillGivesTheChainInOneTouch
chemin: Mix du mode Simple, piste muette | test: C18t16MixTest#aMutedTracksMeterStaysDownInTheSimpleMix
chemin: Mix du mode Simple, Sortie | test: C18t16SimpleOutTest#theLevelReplacesPressPlayAsSoonAsItSounds
chemin: Export WAV sans limiteur, bilan | test: C18t16NoLimiterTest#withoutTheLimiterTheReportSaysItIsNormal
chemin: Export WAV sans limiteur, crêtes gardées | test: C18t16NoLimiterTest#peaksKeptWholeAreNormalToo
corrige: C18-morceau-23 | gravité: moyen
corrige: C18-morceau-25 | gravité: moyen
corrige: V1-045 | gravité: moyen
corrige: V1-122 | gravité: moyen
corrige: C18-morceau-36 | gravité: mineur
corrige: C18-morceau-14 | gravité: mineur
corrige: V1-215 | gravité: mineur
corrige: C18-morceau-34 | gravité: mineur
corrige: C18-morceau-26 | gravité: mineur
corrige: C18-morceau-17 | gravité: mineur
corrige: V1-245 | gravité: mineur
corrige: V1-146 | gravité: mineur
ne corrige pas: V1-246 : le texte vu en Simple est dans AudioTracksScreen.kt, hors de la liste
