# Rapport du lot C18T-01 (correcteur)

Branche `eq/c18t-01`, partie de `eq/paquet-47` avec `eq/rep-t17-sons`. État : « tenté », jamais « corrigé » (un testeur neuf doit le constater).
Zones de texte c18t_01 à c18t_57 déclarées d'abord : 563d42d3. Rouges : b62427f2, faa540d8, 607b2d56. Verts : a18a0006, 327f8b87, 9bf45c0b. Aucun « déjà fait ».

| Défaut | État | Preuve (rouge avant, vert après) |
|---|---|---|
| C18-langues-24 | tenté en partie (4 textes), le reste bloqué | C18t01QuotedButtonsTest#theTapeStopHelpNamesItsKnob (ar), theProChainButtonNamesTheEffects (ko), theRenameLineNamesTheShareButton (ja), theCopiedPartNamesTheEmptyButton (nl) |
| C18-langues-28 | tenté | C18t01GuideTextsTest#theHeaderSaysOneTrackInTheSingular ; `CountWordsTest` perd ses 4 dispenses « jamais 1 » |
| V1-220 | tenté | C18t01WordsTest#theDreamMacroTakesTheRightKoreanParticle |
| V1-152 | tenté | C18t01GuideTextsTest#theAdviceOnTheBassIsInPlainWords, theAdviceNeverContradictsItself, eachFaultHasItsOwnAdvice, thePraiseIsTrueOfARiffOnOneNote |
| V1-265 | tenté en partie (grille, assistant, kit), le reste bloqué | C18t01CymbalNameTest#theTutorialsKitSound, theAssistantsShapedCymbal ; C18t01WordsTest#theKitsCymbalHasOneNameInEveryLanguage, theAssistantNamesTheCymbalAsTheGridDoes |
| V1-137 | bloqué : hors liste | aucun test commité, le défaut est réel |
| V1-175 | bloqué : la source est hors liste | test rouge de b62427f2 retiré, voir plus bas |

## Bloqué : à remettre dans une fiche

- **C18-langues-24, restes.** `c18t_01.json` ne peut pas les corriger : `I18nCatalogTest` interdit deux traductions d'une même clé. À changer dans leur propre fichier :
  - `I/ko/model.json` : « Stop »을 → « 정지 »를 (le test coréen de ce lot en est dispensé, en clair dans sa table) ;
  - `I/ar/tools.json` : «Velocity» → «قوة الضربة» ;
  - `I/*/padlive.json` : ja 「ヒット」 → 「ショット」, ko ‘한 번’ → ‘원샷’, pt-BR “toque” → “batida” ;
  - `I/*/remixbout.json` : ja 「この部分を聴く」 → 「パーツを試聴」, zh-CN 「听这一段」 → 「试听片段」 ;
  - `I/hi/masterpro.json:43` : “इफ़ेक्ट” → “इफ़ेक्ट्स” ; `I/hi/restes.json:66` : “शेयर करें” → “शेयर करो” (dispensés dans le test de ce lot).
- **V1-175.** `StyleRecipes.kt` est permis, mais un script l'écrit depuis `scripts/packs/recipes/techno_hard.json`, hors liste. Changer le Kotlin seul rend `StyleRecipesUpToDateTest` rouge (essayé, annulé). Remède : dans la recette, « le plus rapide de tous » → « l'un des plus rapides », régénérer par `scripts/packs/recipes_to_kotlin.py`, traduire la nouvelle phrase en 14 langues.
- **V1-137.** « Annuler » sert à la fois à renoncer (une cinquantaine de dialogues, « Anuluj » y est juste) et à défaire (bandeaux). Changer sa traduction dans `pl/home.json` rendrait les dialogues faux. Remède : écrire `tr("Annuler (défaire)")` (« Cofnij ») dans les bandeaux, tous hors liste : `WorkshopDock.kt:277`, `WorkshopScreen.kt:503`, `ProjectsScreen.kt:243`, `LiveScreen.kt:961` et `:978`, `AppRoot.kt:262`, `TempoBanner.kt:69`, `PadLivePages.kt:365`, `SynthScreen.kt:904` ; puis les phrases polonaises qui citent « Anuluj » pour défaire (`aide1.json:3`, `restes.json:18`, `tuto.json:81`, `song.json:18`).
- **V1-265, restes.**
  - Le Guide, « Voilà ce que j'ai mis », écrit encore « CRASH » au-dessus des effets du pad (vu sur la capture). Cause : `GuideTracks.kt:130` prend le nom dans `KIT_PADS`, et `DefaultNames.shown` ne peut pas le traduire sans traduire aussi une piste que l'utilisateur a appelée « Crash ». Remède : `KIT_VOICES` traduit à cet endroit.
  - Les cours disent encore « la ride » : `tutos/{acid_techno,jungle,dnb,hard_techno,liquid_dnb,detroit,trance}.json`, `I/*/tuto_bass.json`, `I/*/tuto_techno.json`, et dix explications de `StyleRecipes.kt` (source générée).
  - Un ancien projet dont le pad est enregistré « Ride » garde ce nom : le nom seul ne le distingue pas d'un son que l'utilisateur a appelé ainsi.
  - En français, une partie renommée « Cymbale » s'enregistre « Crash », et le Guide la prend alors pour une mesure de batterie seule (voir `docs/decisions/c18t-01.md`). Remède : ne pas reconvertir ce mot à la saisie, `TopBar.kt:346` et `SessionScreen.kt:1503`, hors liste.

## Tests rouges retirés

Le commit rouge b62427f2 avait cinq tests que le vert a18a0006 a retirés, parce que leur correction est hors liste : `theStrengthHelpNamesItsTool`, `theChallengeNamesTheHitPads`, `theCutHelpNamesTheListenButton`, `gabberIsNotTheFastestWhileAnotherStyleIsFaster` (à reprendre depuis b62427f2 avec les points ci-dessus) et `theShareLessonNamesTheVolumeLine` (faux défaut : en turc, la feuille de partage dit bien « Ses », exigé par `Tour6Tuto4TechnoTest#marksAndExportWordsSaid`).

## Ce qui n'est pas vert

- `I18nCatalogTest.noTranslationIsLeftUnused` : 5 clés orphelines de `home.json`, héritées, et une de ce lot, « Ride (cymbale) » (`model.json`, hors liste sauf ar). À purger par `scripts/i18n/purge-orphans.py`.
- Plus affichées sans que la garde le voie : trois en-têtes « … · %3$d pistes · … » et deux phrases « règles de mélodie » de `guide.json` ; `scripts/guides/make_guides.py:1221-1223` et `:1257-1258` les citent encore.
- `AccessibilityScanTest` (mixer_export), annoncé rouge et hérité. `F58HindiSimpleTest`, annoncé rouge, est sorti vert dans la suite entière.

## Mesuré, sur 9bf45c0b

- `:project-model:test` en entier : 1709 tests, 1 rouge (`noTranslationIsLeftUnused`, ci-dessus).
- Appli, tests ciblés (ligne « tests: », plus Tour9TutoRideShaped, Tour6SimpleMixPadName, Tour9TutoL5aKitReady et GuideScreenshotTest) : 51 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh` : 48 classes, 754 tests, verts ; sa partie « langues » est rouge (code 1) à cause des seules clés orphelines ci-dessus.
- `scripts/bench/selftest.sh` : joué sur le commit de ce rapport ; son résultat est dans la relecture.
- Captures du Guide regardées en entier sur a18a0006, non commitées.

## Pas vérifié

Rien n'a été vu sur un téléphone ; les textes neufs n'ont pas été relus par des natifs ; l'en-tête du Guide, le conseil sur la basse et la grille avec « Cymbale » n'ont pas été vus en capture, seulement par des tests.

tests: --tests '*C18t01*' --tests '*CountWordsTest' --tests '*WizardRide*' --tests '*Tour9CymbalPathsTest' --tests '*Tour9L15KitSoundNamesTest' --tests '*Tour9RenameFromChipTest' --tests '*L26KitKeepsOwnSoundsTest' --tests '*Tour10MotsTest'

fichiers: project-model/src/test/kotlin/com/pocketstudio/model/guide/C18t01GuideTextsTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/i18n/C18t01QuotedButtonsTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/i18n/C18t01WordsTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t01CymbalNameTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/DefaultNames.kt, project-model/src/main/kotlin/com/pocketstudio/model/StarterWizard.kt, project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideAnalyzer.kt, project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt, project-model/src/main/resources/i18n/ar/model.json, project-model/src/main/resources/i18n/ja/restes.json, project-model/src/main/resources/i18n/ko/masterpro.json, project-model/src/main/resources/i18n/ko/mixer.json, project-model/src/main/resources/i18n/nl/song.json, project-model/src/main/resources/i18n/*/c18t_*.json, app/src/test/java/com/pocketstudio/app/CountWordsTest.kt

chemin: batterie, pad 13, son du kit | test: C18t01CymbalNameTest#theTutorialsKitSound
chemin: batterie, pad 13, cymbale de l'assistant | test: C18t01CymbalNameTest#theAssistantsShapedCymbal
chemin: batterie, pad 13, voix du kit | test: C18t01CymbalNameTest#theKitsOwnVoice

Prouvés par un test du modèle (`project-model/src/test`), pas de l'appli, donc hors de la liste des chemins :

- assistant, ligne de la cymbale : `C18t01WordsTest#theAssistantNamesTheCymbalAsTheGridDoes`
- Guide, en-tête avec une piste : `C18t01GuideTextsTest#theHeaderSaysOneTrackInTheSingular`
- Guide, conseil sur la basse : `C18t01GuideTextsTest#theAdviceNeverContradictsItself`
- mixeur, macro « Rêve » en coréen : `C18t01WordsTest#theDreamMacroTakesTheRightKoreanParticle`

corrige: C18-langues-28 | gravité: mineur
corrige: V1-220 | gravité: mineur
corrige: V1-152 | gravité: mineur
