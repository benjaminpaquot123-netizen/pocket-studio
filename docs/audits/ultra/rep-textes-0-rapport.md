# REP-TEXTES-0 : rapport

Branche `eq/rep-textes-0`, base `b016718f`, code `43ab6d07`. État : **bloqué**, un test hors de la liste de fichiers est rouge.

Phrase d'acceptation : « l'appli affiche et fait exactement la même chose qu'avant, dans les 14 langues ».

## Fait
- `I18n.AREAS` : les 20 zones de la fiche, dans son ordre, juste avant `"plurals"`.
- `StemBoard(...)` : paramètre facultatif `onLive`, après `onSee`, non utilisé ; `RemixScreen.kt` passe `onLive = actions.openLive`.

## Bloqué
- `LangTest#everyLanguageHasItsCatalogAndANativeName` (`LangTest.kt:34-36`) exige `i18n/<langue>/<zone>.json` pour chaque zone de `AREAS`. Rouge : « en/rep_planche.json missing ». La fiche compte sur des fichiers absents : c'est vrai pour l'appli (table vide), pas pour ce test.
- Remède proposé : 280 fichiers `{}` (20 zones, 14 dossiers de `project-model/src/main/resources/i18n/`). Le test garde sa force. Ces fichiers sont hors de la liste permise : au chef de l'autoriser. L'autre voie, assouplir `LangTest`, affaiblit un garde-fou.

## À savoir pour les lots REP
- À la fusion des zones, la dernière gagne : une clé déjà traduite dans une zone placée après `rep_*` se corrige dans son fichier d'origine, pas dans le fichier du lot.

## Tests
tests: :project-model:test, *StemBoardScreenTest
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardScreen.kt, app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt
chemin: Remix, tableau des pistes | test: StemBoardScreenTest#slidingAlongTheVoiceChoosesWholeBeatsThenListensAndSendsToAFreePad

- `:project-model:test` entier : 1627 tests, 1 rouge (ci-dessus).
- `*StemBoardScreenTest` : vert.
- `garde-transverse.sh` : VERT, 14 classes, 551 tests.
- `pre-vol.sh rep textes-0` : non lancé, la relecture porte un bloquant ouvert.
