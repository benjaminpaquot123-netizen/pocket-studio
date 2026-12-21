# REP-TEXTES-0 : rapport

Branche `eq/rep-textes-0`, base `b016718f`, code `65ec3376` (intégration `04d36b9a` fusionnée). État : fiche faite ; reste au chef le siège de contrôle du tuto, demandé par le portail.

Phrase d'acceptation : « l'appli affiche et fait exactement la même chose qu'avant, dans les 14 langues ».

## Fait
- `I18n.AREAS` : les 20 zones de la fiche, dans son ordre, juste avant `"plurals"`.
- `StemBoard(...)` : paramètre facultatif `onLive`, après `onSee`, non utilisé ; `RemixScreen.kt` passe `onLive = actions.openLive`.

- 280 fichiers `{}` : 20 zones, 14 dossiers de langue. `LangTest` n'a pas changé.

## Rouge puis vert
- `LangTest#everyLanguageHasItsCatalogAndANativeName` : rouge en `43ab6d07` (« en/rep_planche.json missing »), vert en `65ec3376`.

## Au chef
- 70 des 280 fichiers (`tuto_rep1` à `tuto_rep5`) sont dans la zone tuto de `rapport-zone.py` : pré-vol et portail exigent un siège de contrôle. `PS_JUGE_BOOST=1` n'est pas dans la fiche de ce lot, et la ligne « boost: actif » de `EN-COURS.md` a expiré le 2026-12-16 : non employé ici.

## À savoir pour les lots REP
- À la fusion des zones, la dernière gagne : une clé déjà traduite dans une zone placée après `rep_*` se corrige dans son fichier d'origine, pas dans le fichier du lot.

## Tests
tests: :project-model:test, *StemBoardScreenTest
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardScreen.kt, app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt, project-model/src/main/resources/i18n/*/rep_*.json, project-model/src/main/resources/i18n/*/tuto_rep*.json
chemin: Remix, tableau des pistes | test: StemBoardScreenTest#slidingAlongTheVoiceChoosesWholeBeatsThenListensAndSendsToAFreePad

- `:project-model:test` entier : vert en `65ec3376`.
- `*StemBoardScreenTest` : vert en `43ab6d07` (code de l'appli inchangé depuis).
- `garde-transverse.sh` : VERT, 14 classes, 551 tests.
- `pre-vol.sh rep textes-0` : RECALÉ, voir « Au chef ».
