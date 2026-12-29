# P-02 : rapport (Mixer : effets, courbes, bandes)

Branche `eq/p-02`, base `416929e213` (tête finie de `eq/t18-06`, qui contient le paquet 52). Aucune fusion. Dernier code : `79d9cdb39b`.
État : dix-sept points tentés. Aucun bloqué ; V2-313, V2-287 et V2-165 ont un reste hors liste (« À savoir »).

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| V2-216 | Je regarde une tranche puis sa fiche : le nombre d'effets est le même. | tenté |
| V2-248 | Le compte des effets tient compte de l'ambiance, ou dit qu'elle est à part. | tenté (il en tient compte) |
| V2-255 | Éteindre la dernière partie ne me remet pas l'effet partout sans me le dire. | tenté |
| V2-313 | J'enregistre et j'ouvre les effets d'une piste : un voyant d'enregistrement reste visible. | tenté dans la fiche d'une tranche et celle des pads du Mix ; pas dans la fenêtre « Effets · nom », ni depuis Synthé ou Acide |
| V2-380 | Je touche « Remplacer » : l'ambiance choisie reste à l'écran. | tenté |
| V2-279 | Je lis dans la question tout ce qui va partir : effets, écho et courbe dessinée. | tenté |
| V2-379 | Je n'ai réglé aucun effet : la question ne dit pas que je l'ai fait. | tenté |
| V2-381 | Je retouche une ambiance : son nom reste, marqué « retouché ». | tenté |
| V2-382 | Je touche deux fois un curseur : il revient à la valeur de l'ambiance, ou l'aide dit qu'il revient à 0. | tenté (valeur de l'ambiance) |
| V2-383 | En grande police, je lis en entier les quatre bords du carré. | tenté |
| V2-342 | Je touche « Lisser » et je lis que toute la courbe a été lissée. | tenté |
| V2-343 | Je lis en entier les numéros de mesure et le mot « Partie ». | tenté |
| V2-344 | Je glisse sur le potard et sa valeur change. | tenté (toute la courbe se déplace) |
| V2-287 | Je vois le bouton « Morceau » quand l'étape me le demande. | tenté : repère posé, le tuto ne le vise pas encore |
| V2-286 | Je vois le nom de chaque piste avec son curseur en arrivant à l'étape. | tenté |
| V2-165 | Je lis « dB » ou un mot à côté du volume de chaque piste. | tenté dans la console ; pas dans le Mix simple |
| V2-417 | Je bouge la Sortie : je lis sa valeur comme sous les autres pistes. | tenté |

## Rouge puis vert
```
38cfb35bc5 rouge: the mixer's effects, curves and strips (P-02)
6706376475 vert: the mixer's effects, curves and strips (P-02)
507b09191c i18n: the mixer lot's four new texts in 14 languages (P-02)
1de0d2e611 rouge: the square's words and the parts' letters whole in big text (P-02)
023542df0a rouge: the parts' letters measured by their drawn size (P-02)
ccf90c0621 vert: the square's words and the parts' letters whole in big text (P-02)
82c90a8f50 test: the word under a second curve's grid after smoothing (P-02)
fa658a1ff1 docs: P-02 decisions
620bf2f09c rouge: a curve emptied after smoothing is no longer said smoothed (P-02)
8e815507f6 vert: a curve emptied after smoothing is no longer said smoothed, the undo button's own name in three languages (P-02)
4788a20e53 docs: P-02 decisions, after the fresh review
a3f8eefa0c rouge: undone twice, a curve is no longer said smoothed (P-02)
f437edacc1 vert: undone twice, a curve is no longer said smoothed (P-02)
26c4a038c4 docs: P-02 decisions, when the smoothed word goes
dd6c4c7ad5 rouge: the recording light stays in sight when the effects' sheet scrolls (V2-313)
79d9cdb39b vert: the recording light stays in sight when the effects' sheet scrolls (V2-313)
```
- `38cfb35bc5` : 24 tests, 21 rouges. Verts d'emblée : `everyBarNumberAndTheWordPartAreWhole` (100 %), `anEffectPutByHandTakesNoAmbiencesName` et `theTracksNamesStayOverTheirFadersWhenAStepOpens` (garde-fous, pas des preuves de défaut).
- `1de0d2e611` : trouvé en regardant les captures à 200 % : « Sombre » coupé en « Sombr / e » par notre premier correctif de V2-383, et les lettres des parties rognées en bas. Sa mesure des lettres était fausse (rouge aussi à 100 %) ; `023542df0a` la corrige : rouge à 200 % seulement (30 px pour une lettre de 48), vert avec `ccf90c0621`.
- `620bf2f09c` puis `a3f8eefa0c` : trouvés par les relectures : le mot « lissée » restait après « Vider », puis revenait après deux « Annuler ». Il ne se lit plus que sur la courbe exacte que « Lisser » a faite.
- `dd6c4c7ad5` : trouvé par la quatrième relecture : le voyant partait avec le défilement de la fiche. Il est maintenant dans son en-tête fixe, tranche et pads.
- `82c90a8f50` : test de plus, vert d'emblée (le mot sous la grille d'une deuxième courbe).

## À savoir : ce qui reste hors liste
- **À faire par le chef : `I18n.kt`** (interdit au lot), ajouter `"p_02",` dans `I18n.AREAS`. Sans cette ligne les 4 textes neufs restent en français dans les 14 autres langues, et `I18nCatalogTest#everyTextHasItsTranslations` est rouge (seul rouge de `:project-model:test`, et donc de la partie langues de la garde transverse). Essayé puis retiré : avec la ligne, tous les tests `*I18n*` sont verts.
- **V2-313** : `PlayedCurves` n'est posé que par `MixerScreen.kt` (vers la ligne 252, interdit). Depuis Synthé ou Acide, le voyant reste donc éteint. Ligne voulue : poser `PlayedCurves` au même niveau que ces écrans (`AppRoot.kt`).
- **V2-313, fenêtre « Effets · nom »** (`AppRoot.kt`, vers 1306, interdit ; ouverte par « Voir le réglage » ou « Ce qui joue ») : le voyant y est en tête de ce qui défile, il peut donc sortir de l'écran. Ligne voulue : `RecordingLight()` dans le titre de la fenêtre et `LocalRecordingSaid provides true` autour d'`EffectsBox`.
- **V2-313, place prise** : une ligne d'en-tête en plus pendant l'enregistrement ; téléphone couché avec police à 200 % : ni mesuré ni testé.
- **V2-287** : ligne voulue dans le tuto (interdit) : l'étape qui demande « Morceau » vise le repère `auto_mode_song`. Le test prouve que le repère amène la puce à l'écran, pas que l'étape le fait.
- **V2-165** : le Mix simple écrit encore « +3 » seul : `SimpleNoDecibelTest` y interdit « dB » et le mot vient de `levelWords` (`MixerScreen.kt`, interdit).
- **V2-382, page Live** : `LiveFx.kt:918` (interdit) appelle `MacroKnobs` sans `defaults` : là, deux touchers rendent encore la valeur de départ, pas celle de l'ambiance. Ligne voulue : lui passer les mêmes `defaults` que `QuickFx.kt`.
- **V2-342, limites** : « Lisser » une courbe déjà lisse, plate ou vide ne change rien et ne dit rien. Après avoir lissé la courbe 1 puis touché à la 2, la 1 dit encore « Annuler » alors que le premier « Annuler » défait la 2. Une partie ajoutée après coup, sans courbe à elle, pourrait lire « lissée » sur une grille vide (non vérifié). Le vrai enregistrement et le vrai « Annuler » ne sont pas joués par nos tests (simulés).
- **V2-342, hindi, japonais et néerlandais** : l'aide voisine, ancienne, nomme encore « Annuler » autrement que le bouton.
- **V2-287** : plusieurs courbes posent le même repère ; le dernier placé gagne. À régler avec le tuto.
- **V2-344** : un doigt posé sur le potard d'une courbe ne fait plus défiler la fiche.
- **V2-343** : quand deux numéros se toucheraient (200 %), le second est omis ; ceux qui restent sont entiers.
- **V2-381** : le nom posé reste tant qu'un seul de ses réglages reste, même si tout le reste a été refait à la main. Le nom retouché n'est pas gardé dans le projet : à la réouverture il est deviné au plus proche, trois réglages changés au plus.
- Textes : `p_02.json`, 14 langues, traductions non relues par des locuteurs. Une clé retirée de `mixer.json` (l'ancienne question).
- Anciens tests : aucun changé, aucun retiré.
- Gravité : la fiche dit « gêne » ; le pré-vol n'accepte pas ce mot, les lignes « corrige: » disent donc « moyen », comme T18-06.
- Captures regardées, non commitées : les écrans de 24 tests du lot, dont l'axe des mesures et le carré à 200 %. Vus par test seulement : le mot sous la grille d'une deuxième courbe. Pas essayé sur un téléphone, ni en arabe à l'écran.

## Vérifications
- `*P02*` : 28 tests, 0 rouge ; avec eux, sur `79d9cdb39b`, `*L02MixTest*`, `*Tour9MixFinishTest*`, `*C18t66PadSheetTest*`, `*EveryEffectStripSheetTest*`, `*F35MixTest*` : 0 rouge.
- Anciens tests des fichiers touchés : 0 rouge avant `ccf90c0621` ; sur `f437edacc1`, rejoués seulement `*CurvesFind*`, `*AutomationFinish*`, `*HelpCoverage*`, `*Tour10Police*` : 0 rouge.
- `:project-model:test` en entier (avant la correction de trois mots en hindi, japonais et néerlandais ; les tests de langues ont été rejoués après par la garde) : 2460 tests, 1 rouge (`everyTextHasItsTranslations`, ci-dessus), 1 sauté.
- `garde-transverse.sh` sur `79d9cdb39b` : appli verte, 48 classes, 757 tests ; partie langues rouge pour la même seule raison, donc sortie 1.
- `selftest.sh` en entier sur `79d9cdb39b` : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés, sortie 0.
- Pré-vol : `petites p-02` et `rep p-02` sont refusés, car l'outil cherche `eq/<tour>-<zone>` ; le nom juste pour cette branche est `pre-vol.sh p 02`.

## Tests
tests: *P02*
fichiers: app/src/main/java/com/pocketstudio/app/mixer/AutomationCard.kt, app/src/main/java/com/pocketstudio/app/mixer/Console.kt, app/src/main/java/com/pocketstudio/app/mixer/EffectsBox.kt, app/src/main/java/com/pocketstudio/app/mixer/QuickFx.kt, app/src/main/java/com/pocketstudio/app/mixer/SimpleMix.kt, app/src/test/java/com/pocketstudio/app/mixer/P02CurvesTest.kt, app/src/test/java/com/pocketstudio/app/mixer/P02EffectsTest.kt, app/src/test/java/com/pocketstudio/app/mixer/P02StripsTest.kt, docs/decisions/p-02.md, project-model/src/main/kotlin/com/pocketstudio/model/FxPresets.kt, project-model/src/main/resources/i18n/ar/mixer.json, project-model/src/main/resources/i18n/ar/p_02.json, project-model/src/main/resources/i18n/de/mixer.json, project-model/src/main/resources/i18n/de/p_02.json, project-model/src/main/resources/i18n/en/mixer.json, project-model/src/main/resources/i18n/en/p_02.json, project-model/src/main/resources/i18n/es/mixer.json, project-model/src/main/resources/i18n/es/p_02.json, project-model/src/main/resources/i18n/hi/mixer.json, project-model/src/main/resources/i18n/hi/p_02.json, project-model/src/main/resources/i18n/id/mixer.json, project-model/src/main/resources/i18n/id/p_02.json, project-model/src/main/resources/i18n/it/mixer.json, project-model/src/main/resources/i18n/it/p_02.json, project-model/src/main/resources/i18n/ja/mixer.json, project-model/src/main/resources/i18n/ja/p_02.json, project-model/src/main/resources/i18n/ko/mixer.json, project-model/src/main/resources/i18n/ko/p_02.json, project-model/src/main/resources/i18n/nl/mixer.json, project-model/src/main/resources/i18n/nl/p_02.json, project-model/src/main/resources/i18n/pl/mixer.json, project-model/src/main/resources/i18n/pl/p_02.json, project-model/src/main/resources/i18n/pt-BR/mixer.json, project-model/src/main/resources/i18n/pt-BR/p_02.json, project-model/src/main/resources/i18n/tr/mixer.json, project-model/src/main/resources/i18n/tr/p_02.json, project-model/src/main/resources/i18n/zh-CN/mixer.json, project-model/src/main/resources/i18n/zh-CN/p_02.json
chemin: Effets d'une piste, compte de la tranche et de la fiche | test: P02EffectsTest#theStripAndItsSheetCountTheSameEffects
chemin: Effets d'une piste, réglages d'ambiance comptés | test: P02EffectsTest#theSheetCountsTheAmbiencesQuickControls
chemin: Effets d'une piste, dernière partie éteinte | test: P02EffectsTest#theLastPartPutOutLeavesTheEffectNowhereAndSaysSo
chemin: Effets d'une piste, voyant d'enregistrement | test: P02EffectsTest#theRecordingLightStaysOverATracksEffects
chemin: Fiche de tranche et fiche des pads, voyant pendant le défilement | test: P02EffectsTest#theRecordingLightStaysWhenTheSheetScrolls
chemin: Effets d'une piste, « Remplacer » | test: P02EffectsTest#theAmbienceChosenStaysOnScreenAfterReplacing
chemin: Effets d'une piste, question avec écho et courbe | test: P02EffectsTest#theQuestionSaysEffectsEchoAndCurve
chemin: Effets d'une piste, question sans effet réglé | test: P02EffectsTest#theQuestionNeverSaysISetTheEffects
chemin: Effets d'une piste, ambiance retouchée | test: P02EffectsTest#anAmbienceTouchedUpKeepsItsNameMarked
chemin: Effets d'une piste, ambiance retouchée, fiche rouverte | test: P02EffectsTest#anAmbienceTouchedUpIsStillNamedWhenTheSheetOpensAgain
chemin: Effets d'une piste, effet mis à la main | test: P02EffectsTest#anEffectPutByHandTakesNoAmbiencesName
chemin: Effets d'une piste, deux touchers sur un curseur | test: P02EffectsTest#twoTouchesOnAKnobGiveTheAmbiencesValueBack
chemin: Carré des effets à 200 % | test: P02EffectsTest#theFourEdgesOfTheSquareAreReadWholeInBigText
chemin: Courbe d'une piste, « Lisser » | test: P02CurvesTest#smoothingSaysTheWholeCurveWasSmoothedAndTheGridStays
chemin: Deuxième courbe, « Lisser » | test: P02CurvesTest#smoothingASecondCurveSaysSoUnderItsGrid
chemin: Courbe lissée puis vidée | test: P02CurvesTest#aCurveEmptiedAfterSmoothingIsNoLongerSaidSmoothed
chemin: Courbe lissée puis annulée deux fois | test: P02CurvesTest#undoneTwiceTheCurveIsNoLongerSaidSmoothed
chemin: Courbe du morceau, mesures et parties | test: P02CurvesTest#everyBarNumberAndTheWordPartAreWhole
chemin: Courbe du morceau à 200 % | test: P02CurvesTest#everyBarNumberAndTheWordPartAreWholeInBigText
chemin: Potard d'une courbe dessinée | test: P02CurvesTest#aSlideOnTheDialMovesTheWholeCurve
chemin: Potard d'une courbe vide | test: P02CurvesTest#aSlideOnAnEmptyDialSetsAFlatCurve
chemin: Potard d'une courbe du morceau | test: P02CurvesTest#aSlideOnTheDialMovesTheSongsCurve
chemin: Puce « Morceau », repère du tuto | test: P02CurvesTest#theSongChipCanBeBroughtIntoViewByAStep
chemin: Console, volume des tranches | test: P02StripsTest#everyStripsVolumeSaysDb
chemin: Console, volume des tranches en grande police | test: P02StripsTest#everyStripsVolumeSaysDbInBigText
chemin: Mix simple, valeur de la Sortie | test: P02StripsTest#theOutputsValueIsReadUnderItsFader
chemin: Mix simple, une étape du tuto s'ouvre | test: P02StripsTest#theTracksNamesStayOverTheirFadersWhenAStepOpens
chemin: Mix simple ouvert sur une étape du tuto | test: P02StripsTest#theTracksNamesShowWhenTheMixOpensOnAStep
corrige: V2-216 | gravité: moyen
corrige: V2-248 | gravité: moyen
corrige: V2-255 | gravité: moyen
corrige: V2-313 | gravité: moyen
corrige: V2-380 | gravité: moyen
corrige: V2-279 | gravité: moyen
corrige: V2-379 | gravité: moyen
corrige: V2-381 | gravité: moyen
corrige: V2-382 | gravité: moyen
corrige: V2-383 | gravité: moyen
corrige: V2-342 | gravité: moyen
corrige: V2-343 | gravité: moyen
corrige: V2-344 | gravité: moyen
corrige: V2-287 | gravité: moyen
corrige: V2-286 | gravité: moyen
corrige: V2-165 | gravité: moyen
corrige: V2-417 | gravité: moyen
