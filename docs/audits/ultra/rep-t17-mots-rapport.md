# Rapport du lot REP-T17-MOTS (2026-12-22)

État : « tenté » (un testeur neuf le constatera).

tests: *RepT17Mots*, *T11RRecordBarTest, *AideRestes1RecetteHindiTest
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/i18n/EverydayWords.kt, app/src/main/java/com/pocketstudio/app/studio/StudioScreen.kt, app/src/main/assets/recette.json, project-model/src/main/resources/i18n/ar/record.json, project-model/src/main/resources/i18n/ar/learn.json, project-model/src/main/resources/i18n/ar/partage.json, project-model/src/main/resources/i18n/ar/model.json, project-model/src/main/resources/i18n/en/record.json, project-model/src/main/resources/i18n/es/record.json, project-model/src/main/resources/i18n/es/guide.json, project-model/src/main/resources/i18n/id/record.json, project-model/src/main/resources/i18n/id/learn.json, project-model/src/main/resources/i18n/id/partage.json, project-model/src/main/resources/i18n/it/learn.json, project-model/src/main/resources/i18n/it/partage.json, project-model/src/main/resources/i18n/ja/record.json, project-model/src/main/resources/i18n/ja/nav.json, project-model/src/main/resources/i18n/ja/song.json, project-model/src/main/resources/i18n/ko/tour10mots.json, project-model/src/main/resources/i18n/nl/record.json, project-model/src/main/resources/i18n/nl/song.json, project-model/src/main/resources/i18n/pt-BR/record.json, project-model/src/main/resources/i18n/pt-BR/model.json, project-model/src/test/kotlin/com/pocketstudio/model/i18n/RepT17MotsTextsTest.kt, app/src/test/java/com/pocketstudio/app/studio/RepT17MotsScreensTest.kt

## Tentés (rouge puis vert)
« chemin » : prouvé à l'écran ; « catalogue » : prouvé sur le texte traduit, dans `project-model`, sans test d'écran.
- T17-89 : « Refaire » et « Rétablir » ont chacun leur mot dans les 14 langues ; « Refaire » se lit en entier à 360 dp et 130 % dans les sept langues changées.
  catalogue: Enregistrer, prise finie | test (project-model): RepT17MotsTextsTest#takeAgainIsNotRedo
  chemin: Enregistrer, prise finie, arabe | test: RepT17MotsScreensTest#redoReadsInFullArabic
  chemin: Enregistrer, prise finie, anglais | test: RepT17MotsScreensTest#redoReadsInFullEnglish
  chemin: Enregistrer, prise finie, espagnol | test: RepT17MotsScreensTest#redoReadsInFullSpanish
  chemin: Enregistrer, prise finie, indonésien | test: RepT17MotsScreensTest#redoReadsInFullIndonesian
  chemin: Enregistrer, prise finie, japonais | test: RepT17MotsScreensTest#redoReadsInFullJapanese
  chemin: Enregistrer, prise finie, néerlandais | test: RepT17MotsScreensTest#redoReadsInFullDutch
  chemin: Enregistrer, prise finie, portugais | test: RepT17MotsScreensTest#redoReadsInFullPortuguese
- T17-90 : « recommencer » ne se lit plus comme « Rétablir » (ja, nl).
  catalogue: Morceau, « À la fin » | test (project-model): RepT17MotsTextsTest#startingOverIsNotRedo
- T17-114 : 4音中1音, « 1 son sur 4 ».
  catalogue: Couches, japonais | test (project-model): RepT17MotsTextsTest#japaneseLayersReadOneOutOfFour
- T17-120 (en partie) : plus de « chimbal » dans model.json.
  catalogue: Sons et styles, portugais | test (project-model): RepT17MotsTextsTest#portugueseModelSaysHiHatOnly
- T17-138 (en partie : le français) : plus de jalon de chantier ni de compte dans le titre du suivi.
  chemin: Suivi des essais | test: RepT17MotsScreensTest#theChecklistShowsNoSiteMilestone
- T17-140 : « Añádelas ».
  catalogue: Guide, espagnol | test (project-model): RepT17MotsTextsTest#spanishPartsAreFeminine
- T17-142 : « Bombo » une seule fois ; le même doublon part aussi de « El bombo (el bombo) » et de « 底鼓（底鼓） ».
  catalogue: Assistant, Mode simple | test (project-model): RepT17MotsTextsTest#theSimpleModeNeverRepeatsAWordInParentheses, RepT17MotsTextsTest#otherParenthesesStay
- T17-147 : « الأفلام » en arabe, « Film » en indonésien et en italien, comme les dossiers voisins de la phrase.
  catalogue: Partager, Mes fichiers | test (project-model): RepT17MotsTextsTest#theVideosFolderIsNamedLikeItsNeighbours
- T17-149 : « Industrial techno » ; « Retro techno » avait le même mélange.
  catalogue: Styles, arabe | test (project-model): RepT17MotsTextsTest#arabicTechnoStylesUseOneScript
- T17-150 : « Volume » traduit, le mot et le nom du curseur.
  chemin: Son de test | test: RepT17MotsScreensTest#volumeIsInTheAppsLanguage
- T17-152 : un seul nom pour le .zip en coréen.
  catalogue: Partager, coréen | test (project-model): RepT17MotsTextsTest#koreanZipHasOneName

## Déjà faits
Aucun.

## Non pris
- T17-122 : « Nouveau son » est dans `RhythmViewModel.kt` (1727, 1739, 3353, 9753, 10277) et `I18n.kt:266`, interdits.
- T17-126 : doute. Les trois mots italiens nomment trois endroits différents ; aucune contradiction constatée.
- T17-120, reste : « chimbal » dans pt-BR `padlive.json`, `restes.json`, `audit1z56.json`, `tuto.json`, hors liste.
- T17-138, reste : le même jalon dans `recette.hi.json:3`, hors liste. En hindi, l'ancien titre s'affiche encore.
- T17-149, voisin : « 工业 techno » et « 复古 techno » en chinois, hors liste.
- T17-147, voisins : « Music › » et « Documents › » en arabe, indonésien et italien dans `extract`, `mixer`, `ultra1_export`, hors liste.

## Vu en passant, hors des phrases du lot
- Son de test : le nom parlé du curseur « Fréquence » et le mot « Buffer » ne sont pas traduits.
- Japonais, 130 % : « ✓ リズムを整える », à côté de « Refaire », était déjà coupé dans un mot avant ce lot.

- « Refaire un passage » et « Refaire la mes. %d » (`record.json`) gardent le mot de « Rétablir » en ar, en, es, id, nl et pt-BR : hors de la phrase de T17-89, qui vise le bouton de la prise.
- Mode simple, chinois : « “采样”（Sample） » (`tools.json`) se lit encore deux fois « 采样 », à cause des guillemets.
- Arabe : une description de `model.json` dit encore « الـTechno الصناعي » ; le nom du style, lui, est réglé.

## Ce qui n'est pas vert
- `Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade` : rouge deux fois ici ; déjà noté par le chef au paquet 42 et confié à REP-CI-42. Les 10 autres tests joués de la classe sont verts, un se saute.

Clés orphelines : aucune (`purge-orphans.py --check` : 0).
