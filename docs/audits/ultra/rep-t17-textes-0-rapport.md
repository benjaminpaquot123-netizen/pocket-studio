# REP-T17-TEXTES-0 : rapport

Branche `eq/rep-t17-textes-0`, partie de `eq/rep-textes-0` (`724e3986`, pas encore entré), intégration `9453c95b` fusionnée (textes seuls). Code `dd3e419b`.

Phrase d'acceptation : « l'appli affiche et fait exactement la même chose qu'avant, dans les 14 langues ».

## Fait
- `I18n.AREAS` : les 12 zones `rep_t17_…` de la fiche, dans son ordre, à la suite des zones de REP-TEXTES-0.
- 168 fichiers `{}` : 12 zones, 14 dossiers de langue. `LangTest` n'a pas changé.

## Rouge puis vert
- `LangTest#everyLanguageHasItsCatalogAndANativeName` : rouge en `604ae72f` (« en/rep_t17_prises.json missing »), vert en `dd3e419b`.

## À savoir pour les lots REP-T17
- Une clé déjà traduite ailleurs se corrige dans son fichier d'origine, jamais par une seconde traduction ; chaque clé neuve va dans les 14 langues.
- Ce lot n'entre qu'avec ou après REP-TEXTES-0. Il n'ajoute aucun fichier du tuto ; ceux de REP-TEXTES-0 (`tuto_rep*`) font réclamer au pré-vol leur siège de contrôle, reporté par le mode boost du chef.
- Tant que REP-TEXTES-0 n'est pas entré, le pré-vol contre l'intégration voit aussi ses fichiers (`I18n.kt` partagé, 280 fichiers, `StemBoardScreen.kt`, `RemixScreen.kt`) : refus attendu, la ligne « fichiers: » n'est pas élargie pour le contourner.

## Tests
tests: :project-model:test, *AppTextsTest
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt, project-model/src/main/resources/i18n/*/rep_t17_*.json
chemin: Toute l'appli, dans les 14 langues | test: AppTextsTest#everyDataTextHasItsTranslations

- `:project-model:test` entier : vert en `dd3e419b`.
- `*AppTextsTest` : vert en `dd3e419b`, 1 test.
- `garde-transverse.sh` : VERT en `dd3e419b`, 14 classes, 551 tests.
- `PS_JUGE_BOOST=1 pre-vol.sh rep t17-textes-0` : lancé après la relecture, résultat dans le message au chef.
