# FIX-MO (2026-12-04) : CI 964 de eq/paquet-mo, 4 rouges

Branche : eq/fix-mo (depuis eq/paquet-mo).

| Test | Cause réelle | Correction |
|---|---|---|
| project-model I18nCatalogTest#everyTextHasItsTranslations | Lot RVM (KitAndPadSheets.kt, LOT-AUDIT-3-1) : nouvelle phrase « Pad calé au tempo : ses couches ne jouent pas… » sans traduction (pas L30). | Phrase traduite dans les 14 `i18n/<langue>/restes.json`. |
| app library.SongGuideTest#theGuideNamesTheSectionsAndHowToPlayTheSong | Lot L30 : la scène « Fin » de l'assistant s'ajoutait aux titres après l'Intro de l'outro ; le résumé disait « … Drop → Intro → Fin ». | `StarterWizard.songSectionTitles` : la scène « Fin » compte comme l'Intro de l'outro (comme `key()` le fait déjà) ; le résumé redit « … Drop → Fin ». `SongShapeTest` remis à son attente d'avant le paquet. |
| app onboarding.OnboardingUiTest#clubMusicShowsItsFourSectionsWithTheBreak | Même cause que la ligne du dessus. | Même correction. |
| app audit.ScreenScanTest#census[LyingPhoneTwoPanesScreenshotTest.settings] | Lot REV-90 : `settings` redéclarée dans la classe couchée, donc recensée ; (1) le recensement la rejoue en téléphone debout (400 dp), où l'assertion « deux colonnes » ne peut pas tenir ; (2) écran absent de `recensement-acceptes.tsv`, plafond 0 contre 15 aides. | (1) `inspect` : sous 640 dp, on vérifie une seule colonne ; la taille couchée reste tenue par les images de la classe (verifyRoborazzi). (2) Une ligne dans le tsv, plafond HELP 15, comme `ScreenshotTest.settings` et ses variantes tablette. |

Hors liste stricte : `app/src/test/resources/audit/recensement-acceptes.tsv` (une ligne ; le fichier de plafonds du test 4).

Vérifié : tests ciblés verts, `:project-model:test` entier vert, classes app `library.*`, `onboarding.*`, `audit.ScreenScanTest`, `LyingPhoneTwoPanesScreenshotTest` vertes ; self-test du banc.

Relecture neuve (sous-agent) : aucun problème grave. Classe couchée à 800 dp, donc sa vérification des deux colonnes reste entière ; `songSectionTitles` n'a qu'un appelant (`songSummary`) ; les 14 JSON sont valides et leur clé est identique. Petit point laissé : une scène « Intro » placée ailleurs qu'en tête afficherait « Intro » au lieu de « Fin » (cas théorique, l'assistant commence toujours par l'Intro).
