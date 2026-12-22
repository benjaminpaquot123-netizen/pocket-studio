# REP-ASSISTANT : rapport

Branche `eq/rep-assistant`, code `2faf9338` (intégration `07d3a80d` fusionnée). État : fiche faite, 13 défauts sur 13 (11 tentés, 2 déjà faits), aucun point non pris.

## Rouge puis vert
- T12-25, T17-108 : rouge `d61a6182`, vert `e5d58c8d`.
- T15-Hb1, T12-27a, DIALOG-11, DIALOG-112, DIALOG-117, DIALOG-119, L-C2, LP-74 : rouge `b19aa7ad`, vert `ceba0a0d`.
- L-B8 (tests seulement) : `e1056bfa`.

## Tentés
- **T12-25, T17-108** : « Doublure », « Texture » et « Boucle » s'affichent dans la langue, 14 langues.
- **T15-Hb1** : les nouveaux sons arrivés en retard se posent sous la liste, ils ne la poussent plus.
- **T12-27a** : à 130 %, aucun mot coupé en deux dans l'assistant.
- **DIALOG-112** : « Changer », « Quitter », « Continuer » ont un contour ; « Changer » est aligné sur la barre de progression.
- **DIALOG-117** : le couplet d'un rap dont les accords jouent se dit « avec les accords ».
- **DIALOG-119** : la caisse claire a sa définition, plus celle du kick.
- **L-C2** : ■ dit le nom du son ou du style qu'il arrête.
- **DIALOG-11** : la phrase des packs ne promet plus « d'un geste ».
- **LP-74** : en coréen, 도레미 écrit 도, 레, 미.
- **L-B8** : une étape absente rend rouges les trois sièges de l'assistant.

## Déjà faits (test en preuve, code inchangé)
- **REV-L1209** : `RepAssistantKitVoicesTest`.
- **DIALOG-115** : `RepAssistantTextsTest#theSoundsOfThePartsAreInTheUsersLanguage`, `RepAssistantScreenTest#aPartsSoundsAreNamedInTheLanguage` et `#theDrumSoundsAreNamedInTheLanguage`.

## Clé orpheline (laissée, à purger à l'entrée du paquet)
- `*/home.json` : « À télécharger seulement si tu veux ; chaque pack se supprime d'un geste pour libérer la place. »

## Ce qui n'est pas vert
- `I18nCatalogTest#noTranslationIsLeftUnused` : cette seule clé. Après `purge-orphans.py` (annulé ensuite), `:project-model:test` entier est vert, 1633 tests. La ligne « ROUGE langues » de la garde transverse vient de là.
- Hors de la fiche, laissé : `WizardPlainWordsTest#inTheModeSimpleTheKickStepExplainsTwoStepAndHidesTheLetters` rougit selon l'ordre des classes (`--tests '*Wizard*'`), vert quand elle est seule. Même rouge sur l'intégration `07d3a80d` sans ce lot. Cause non cherchée.

## Tests
tests: RepAssistant*, F02MelodySoundTest, Tour8NewPartShownTest, Tour8RepeatsHelpTest, Tour8PlusRowsFitTest, Restes3TalkBackNamesTest, :project-model:test
fichiers: app/src/main/java/com/pocketstudio/app/library/WizardScreen.kt, app/src/main/java/com/pocketstudio/app/library/PlainWords.kt, app/src/main/java/com/pocketstudio/app/library/LibraryScreen.kt, project-model/src/main/kotlin/com/pocketstudio/model/StarterWizard.kt, project-model/src/main/kotlin/com/pocketstudio/model/DefaultNames.kt, project-model/src/main/kotlin/com/pocketstudio/model/NoteNames.kt, project-model/src/main/resources/i18n/*/rep_assistant.json, app/src/test/java/com/pocketstudio/app/library/RepAssistantScreenTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepAssistantKitVoicesTest.kt, app/src/test/java/com/pocketstudio/app/session/Tour8NewPartShownTest.kt, app/src/test/java/com/pocketstudio/app/session/Tour8RepeatsHelpTest.kt, app/src/test/java/com/pocketstudio/app/ui/Tour8PlusRowsFitTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/i18n/RepAssistantNamesTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/i18n/RepAssistantTextsTest.kt
chemin: Fais-moi un morceau | test: RepAssistantScreenTest#noWordIsCutInTwoAt130
chemin: Fais-moi un morceau, étape caisse claire | test: RepAssistantScreenTest#theSnaresStepExplainsTheSnareNotTheKick
chemin: Bibliothèque de sons | test: RepAssistantScreenTest#theNewSoundsNeverPushTheListWhenTheyComeLate

- Tests de l'appli de la fiche : verts. Pré-vol « textes » (CountWordsTest, TutoReadabilityBudgetTest, TutoLot4Test, Coquille2SeatTest) : vert.
- `garde-transverse.sh` : appli verte, 14 classes, 551 tests ; langues : la clé orpheline ci-dessus. Jouée avant l'alignement de « Changer » (deux marges) ; rejoués après : les tests de la fiche, sauf `:project-model:test`, que ce changement ne touche pas.
- Siège de contrôle du tuto : pas joué (le lot touche `PlainWords.kt`, zone tuto). Sans `PS_JUGE_BOOST=1`, le pré-vol le réclame ; la ligne « boost: actif » du 2026-12-22 le reporte à la vérification de fin.
- Captures regardées en entier (360 dp, 100 % et 130 %) : bibliothèque, étapes 1, 2, 4 et 9 de l'assistant. Non commitées.
