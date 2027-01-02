# Lot AIDE-RESTES-1

- TUTOB-34 (ar) : fait. `ar/tuto.json:212` dit « امسح %d ضربة هنا (علامات × حمراء) », même forme que pour 1 coup. Preuve : `AideRestes1ArabicEraseTest`.
- LP-71 : fait. `RecetteModel.kt` lit `recette.<langue>.json` / `changelog.<langue>.txt` quand ils existent et sont du même jalon (même id et mêmes points, même version), sinon le français. Fichiers hi fournis. Preuve : `AideRestes1RecetteHindiTest`. À chaque nouveau jalon : réécrire aussi les fichiers hi, sinon l'hindi retombe sur le français.
- SONS-37 (fr) : bloqué. `PianoRoll.kt:699-700` : toute aide ou étiquette nouvelle est un texte français neuf ; `I18nCatalogTest.everyTextHasItsTranslations` exige sa traduction dans les 13 `i18n/*/synth.json` (hors liste, `en/synth.json` interdit). Aucun texte déjà traduit n'explique le legato. Il faut un lot qui ouvre les 13 `synth.json`.
- CMA-96 : bloqué. `Glossary.kt:17` : la version de a4bda9317 ajoute un texte Mode simple traduit dans `i18n/*/aide1.json` (13 fichiers absents de HEAD, hors liste). Il faut un lot qui ouvre ces fichiers.
- Relecture : la garde « même jalon » compare l'id, les points et la version ; un texte français changé sans nouvel id ni version garde l'ancien hindi. Fichiers hi supprimés = repli français, le test ne rougit pas.
