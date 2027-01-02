# Lot C18T-30 : rapport

Base acdd3dfd (`eq/c18t-07` fini, qui contient `eq/base-c18t`), puis `ccr-80af1a1b-mn0wec` fusionnée. Code final 3cedb4cc. État : **tenté**.

tests: --tests '*C18t30*' --tests '*VerifiedDownloadTest' --tests '*TopBarTest' --tests '*SeparationProgressLinkTest'
fichiers: app/src/main/java/com/pocketstudio/app/download/VerifiedDownload.kt, app/src/main/java/com/pocketstudio/app/onboarding/LaunchChoice.kt, app/src/main/java/com/pocketstudio/app/remix/RemixFromHome.kt, app/src/main/java/com/pocketstudio/app/remix/SeparationService.kt, app/src/main/java/com/pocketstudio/app/report/ErrorText.kt, app/src/test/java/com/pocketstudio/app/C18t30ChansonTest.kt, app/src/test/java/com/pocketstudio/app/C18t30DestinationTest.kt, app/src/test/java/com/pocketstudio/app/C18t30LimiteTest.kt, app/src/test/java/com/pocketstudio/app/C18t30MenageTest.kt, app/src/test/java/com/pocketstudio/app/C18t30NotificationGenererTest.kt, app/src/test/java/com/pocketstudio/app/C18t30NotificationTest.kt, app/src/test/java/com/pocketstudio/app/C18t30PlaceModeleTest.kt, app/src/test/java/com/pocketstudio/app/C18t30PreteTest.kt, app/src/test/java/com/pocketstudio/app/C18t30ServiceTest.kt, app/src/test/java/com/pocketstudio/app/C18t30VideTest.kt, project-model/src/main/resources/i18n/ar/c18t_30.json, project-model/src/main/resources/i18n/de/c18t_30.json, project-model/src/main/resources/i18n/en/c18t_30.json, project-model/src/main/resources/i18n/es/c18t_30.json, project-model/src/main/resources/i18n/hi/c18t_30.json, project-model/src/main/resources/i18n/id/c18t_30.json, project-model/src/main/resources/i18n/it/c18t_30.json, project-model/src/main/resources/i18n/ja/c18t_30.json, project-model/src/main/resources/i18n/ko/c18t_30.json, project-model/src/main/resources/i18n/nl/c18t_30.json, project-model/src/main/resources/i18n/pl/c18t_30.json, project-model/src/main/resources/i18n/pt-BR/c18t_30.json, project-model/src/main/resources/i18n/tr/c18t_30.json, project-model/src/main/resources/i18n/zh-CN/c18t_30.json, docs/decisions/c18t-30.md
fichiers: app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt

Ligne ajoutée le 2026-12-24 par PRÉPA-50 à la demande du chef : ces fichiers sont dans la branche par ses fusions (textes et écrans d'autres lots, intégration), aucun commit du lot ne les écrit.

chemin: Accueil, bandeau de la chanson prête, toucher | test: C18t30PreteTest#theHomeSaysTheSongIsReadyAndATouchOpensIt
chemin: Accueil, bandeau après ouverture | test: C18t30PreteTest#onceOpenedItIsNotSaidAgain
chemin: Accueil, bandeau d'une chanson supprimée | test: C18t30PreteTest#aSongDeletedSinceIsNotSaidToBeReady
chemin: Remix, modèle de séparation sans réseau | test: C18t30ServiceTest#aDownloadWithoutNetworkIsSaidInPlainFrench
chemin: Générer un son, modèle sans réseau | test: C18t30ServiceTest#theGenerationModelWithoutNetworkIsSaidInPlainFrench
chemin: Remix, séparation arrêtée par Android | test: C18t30ServiceTest#aSeparationStoppedByAndroidsDailyLimitKeepsSayingSo
chemin: Générer un son, modèle sans la place | test: C18t30PlaceModeleTest#theSoundGeneratorsModelIsNotStartedWithoutTheRoomForIt
chemin: Remix, modèle de séparation sans la place | test: C18t30PlaceModeleTest#theSeparationsModelIsNotStartedWithoutTheRoomForIt
chemin: Remix, nombre de Mo à libérer | test: C18t30PlaceModeleTest#theMoToFreeAreTheOnesMissing
chemin: Remix, reprise avec juste la place du reste | test: C18t30PlaceModeleTest#onlyWhatIsStillToComeNeedsRoom
chemin: Remix, vieille chanson de la liste rechoisie | test: C18t30MenageTest#aSongStillInTheListIsFoundAgainWithoutSeparatingItAgain
chemin: Remix, téléchargement coupé par la limite d'Android | test: C18t30LimiteTest#whatCameBeforeAndroidsDailyLimitIsKept
chemin: Remix, téléchargement coupé par le réseau | test: C18t30LimiteTest#whatCameBeforeACutConnectionIsKept
chemin: Remix, même chanson sous un nouveau nom | test: C18t30ChansonTest#theSameSongSeparatedAgainUnderItsNewNameTakesIt
chemin: Notification pendant la lecture de la chanson | test: C18t30NotificationTest#theNotificationSaysTheSongIsBeingRead
chemin: Notification du modèle de Générer un son, toucher | test: C18t30NotificationGenererTest#theGenerationModelsNotificationDoesNotOpenTheRemixPage
chemin: Notification de lecture après une séparation, toucher | test: C18t30NotificationGenererTest#thePlaybacksNotificationNeverOpensTheRemixPage
chemin: Dans quel morceau ?, tous abîmés | test: C18t30DestinationTest#projectsThatCannotBeReadAreNotSaidToBeNone
chemin: Dans quel morceau ?, un abîmé | test: C18t30DestinationTest#aProjectLeftOutOfTheListIsSaid
chemin: Que faire de la chanson, Un morceau vide | test: C18t30VideTest#anEmptySongHasNothingPlacedAndTheSongWaitsInTheRemix
chemin: Un morceau vide, rouvert | test: C18t30VideTest#openedAgainItIsStillEmpty

corrige: V1-105 | gravité: moyen
corrige: C18-remix-29 | gravité: moyen
corrige: C18-remix-195 | gravité: moyen
corrige: C18-remix-198 | gravité: moyen
corrige: C18-remix-28 | gravité: mineur
corrige: C18-remix-121 | gravité: mineur
corrige: C18-remix-40 | gravité: mineur
corrige: C18-remix-68 | gravité: mineur
corrige: C18-remix-86 | gravité: mineur
corrige: C18-remix-26 | gravité: mineur
corrige: V1-200 | gravité: mineur

Déjà faits : aucun. Non pris : aucun des 11 (les restes ci-dessous).

## Rouge d'abord
- Avant les corrections : `*C18t30*`, 23 tests, 16 rouges ; les 7 verts sont des contrôles et des garde-fous. Chaque défaut a au moins un rouge.
- La première relecture a trouvé un moyen plus ancien que le lot : la notification de lecture ou d'export pouvait ouvrir le Remix (même code de demande que la séparation). Un test de plus, rouge puis vert, et trois tests musclés.

## Laissé, vu par la relecture (mineurs)
- Une chanson déjà vue dans Sons › Remix d'un projet ouvert peut encore être annoncée « est prête » à l'accueil. Il faut appeler `SeparationProgressLink.seen()` dans `RemixScreen.kt`, hors de la liste.
- Relance dans les secondes qui suivent un arrêt par Android : l'ancienne passe peut écrire son échec par-dessus la nouvelle et effacer son dossier de travail. La course existait avant ; rare (limite de 6 h par jour).
- Même fenêtre au téléchargement : un dernier bloc peut gâter la reprise ; l'empreinte le voit et tout repart de zéro.
- Téléphone plein pendant la lecture d'une chanson : le ménage passe alors avant la recherche ; une 4e chanson ou plus ancienne, sans projet, est séparée à nouveau.

## Clés orphelines (hors de ma liste, à retirer par le chef)
Dans `mixer.json`, toutes langues : « erreur de réseau » et « erreur de lecture ou de réseau ».

## Vérifications
- Sur le code final 3cedb4cc : `*C18t30*`, `*C18t07*`, VerifiedDownloadTest, TopBarTest et SeparationProgressLinkTest, 87 tests, 0 rouge.
- Sur 1962e4ea (avant la retouche du code de demande des notifications) : les classes `*remix*`, onboarding et les autres anciennes classes des fichiers touchés, 1137 tests, 0 rouge. Pas rejouées depuis, sauf celles ci-dessus et celles de la garde.
- `:project-model:test` en entier, sur 1962e4ea : 1707 tests, un seul rouge, `I18nCatalogTest#noTranslationIsLeftUnused` (9 clés orphelines : 7 héritées, 2 de ce lot, dites plus haut). Rien n'a changé dans ce module depuis.
- `garde-transverse.sh` sur le code final : 48 classes, 754 tests ; rouges : le même `I18nCatalogTest`, et `Tour8KeyboardBigFontTest#phone360At200`, hérité.
- Self-test sur le code final : vert, 391 verts, 0 rouge, 168 sautés.
- Écrans touchés regardés en entier (bandeau de l'accueil, « Que faire de… », « Dans quel morceau ? ») : mêmes formes que leurs voisins. Aucune capture commitée.
- Zones de texte : 563d42d340 était déjà dans la base (cherry-pick vide, sauté).
