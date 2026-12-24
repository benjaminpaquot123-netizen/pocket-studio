# Lot C18T-32 : rapport

Base f1a4dcbd20c4f58d94c1e20df0f521e038e4b1d0 (`eq/c18t-21` fini, qui contient `eq/base-c18t`), avec `eq/c18t-30`, puis `ccr-80af1a1b-mn0wec` fusionnée. Code final 55a7aa96e85b7c78f268b535b9303bc1f19dceff. État : **tenté**.

tests: --tests '*C18t32*' --tests '*F11WizardTest' --tests '*StyleFamiliesFoldedTest' --tests '*WizardPlainWordsTest'
fichiers: app/src/main/java/com/pocketstudio/app/library/PackStore.kt, app/src/main/java/com/pocketstudio/app/library/SoundLibraryViewModel.kt, app/src/main/java/com/pocketstudio/app/library/StyleFamilies.kt, app/src/main/java/com/pocketstudio/app/library/WizardScreen.kt, app/src/test/java/com/pocketstudio/app/journey/C18t32RetourAssistantTest.kt, app/src/test/java/com/pocketstudio/app/library/C18t32AssistantTest.kt, app/src/test/java/com/pocketstudio/app/library/C18t32BibliothequeTest.kt, app/src/test/java/com/pocketstudio/app/library/C18t32EcouteTest.kt, docs/decisions/c18t-32.md, project-model/src/main/resources/i18n/ar/c18t_32.json, project-model/src/main/resources/i18n/de/c18t_32.json, project-model/src/main/resources/i18n/en/c18t_32.json, project-model/src/main/resources/i18n/es/c18t_32.json, project-model/src/main/resources/i18n/hi/c18t_32.json, project-model/src/main/resources/i18n/id/c18t_32.json, project-model/src/main/resources/i18n/it/c18t_32.json, project-model/src/main/resources/i18n/ja/c18t_32.json, project-model/src/main/resources/i18n/ko/c18t_32.json, project-model/src/main/resources/i18n/nl/c18t_32.json, project-model/src/main/resources/i18n/pl/c18t_32.json, project-model/src/main/resources/i18n/pt-BR/c18t_32.json, project-model/src/main/resources/i18n/tr/c18t_32.json, project-model/src/main/resources/i18n/zh-CN/c18t_32.json
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt project-model/src/main/resources/i18n/*/c18t_01.json project-model/src/main/resources/i18n/*/c18t_07.json project-model/src/main/resources/i18n/*/c18t_10.json project-model/src/main/resources/i18n/*/c18t_30.json

Ligne ajoutée le 2026-12-24 par PRÉPA-50 à la demande du chef : ces fichiers sont dans la branche par ses fusions (textes et écrans d'autres lots, intégration), aucun commit du lot ne les écrit.

chemin: Assistant, l'appli fermée par Android puis rouverte | test: C18t32RetourAssistantTest#theAssistantComesBackAtTheSameStepWithMyChoices
chemin: Assistant fermé exprès, l'appli rouverte | test: C18t32RetourAssistantTest#aClosedAssistantStaysClosed
chemin: Bibliothèque, un pack touché pendant « Tout télécharger » | test: C18t32BibliothequeTest#aPackAskedWhileAllAreDownloadingIsAnswered
chemin: Bibliothèque, un pack que la file ne contient pas | test: C18t32BibliothequeTest#aPackTheQueueDoesNotHoldHasItsTurnAfterIt
chemin: Bibliothèque, un pack raté, un autre arrive | test: C18t32BibliothequeTest#aPackThatFailedIsStillSaidWhenAnotherGetsThere
chemin: Bibliothèque, un pack raté, la file finit | test: C18t32BibliothequeTest#aPackThatFailedAloneIsStillSaidWhenTheQueueEnds
chemin: Bibliothèque rouverte après la file | test: C18t32BibliothequeTest#whatTheQueueCouldNotFetchIsStillToReadWhenTheLibraryIsOpenedAgain
chemin: Bibliothèque, un pack arrêté | test: C18t32BibliothequeTest#theLibraryIsNotSaidUpToDateWithoutThePackThatWasStopped
chemin: Bibliothèque, file arrêtée, un pack attendait son tour | test: C18t32BibliothequeTest#aPackPromisedItsTurnIsNamedWhenTheQueueIsStopped
chemin: Bibliothèque rouverte pendant l'installation d'un pack | test: C18t32BibliothequeTest#openingTheLibraryAgainNeverSpoilsThePackBeingInstalled
chemin: Assistant, style, recherche par nom | test: C18t32AssistantTest#aStyleIsFoundByItsNameWithoutOpeningAFamily
chemin: Assistant, style, un nom qui n'existe pas | test: C18t32AssistantTest#aNameThatIsNoStyleIsSaid
chemin: Assistant, recherche ouverte, Retour du téléphone | test: C18t32AssistantTest#theBackGestureClosesTheSearchOnly
chemin: Assistant, style, très grand texte | test: C18t32AssistantTest#inVeryLargeTextTheSearchPushesNoFamilyOffTheScreen
chemin: Assistant, les ambiances quand les sons du style arrivent | test: C18t32AssistantTest#theMoodsStayPutWhenTheStylesSoundsArrive
chemin: Bibliothèque, écoute, casque débranché | test: C18t32EcouteTest#aLibraryPreviewStopsWhenTheHeadphonesAreUnplugged
chemin: Assistant, écoute ratée, page du bas | test: C18t32AssistantTest#aFailedPreviewIsSaidUnderTheFingersPage
chemin: Assistant, écoute ratée, page de la batterie | test: C18t32AssistantTest#aFailedPreviewIsSaidOnADrumsPage
chemin: Assistant, écoute ratée, puis changer de page | test: C18t32EcouteTest#aFailedPreviewIsSaidOnItsOwnPageOnly
chemin: Assistant, retour aux styles | test: C18t32AssistantTest#backAtTheStylesMyStyleIsInTheGroupIChoseItInAndInSight
chemin: Assistant, retour aux styles, dernier style d'une famille | test: C18t32AssistantTest#backAtTheStylesTheLastStyleOfAFamilyIsInSight
chemin: Assistant, première page, sous le titre | test: C18t32AssistantTest#theTextFollowsTheTitleClosely
chemin: Assistant, « Annuler » pendant un téléchargement | test: C18t32AssistantTest#cancellingADownloadPutsNoOtherChoiceUnderTheFinger
chemin: Assistant, un téléchargement qui finit | test: C18t32AssistantTest#aDownloadThatEndsMovesNothing
chemin: Assistant, longueur du morceau | test: C18t32AssistantTest#oneLengthSaysOneDuration
chemin: Assistant, nom d'un son | test: C18t32AssistantTest#aSoundsNameHasOnePairOfQuotes

corrige: C18-parcours-11 | gravité: moyen
corrige: C18-fichiers-18 | gravité: moyen
corrige: C18-fichiers-17 | gravité: moyen
corrige: V1-106 | gravité: moyen
corrige: V1-033 | gravité: moyen
corrige: C18-moteur-35 | gravité: moyen
corrige: C18-fichiers-16 | gravité: mineur
corrige: V1-163 | gravité: mineur
corrige: V1-142 | gravité: mineur
corrige: V1-141 | gravité: mineur
corrige: V1-139 | gravité: mineur
corrige: V1-162 | gravité: mineur
corrige: V1-181 | gravité: mineur

Déjà faits : aucun. Non pris : V1-181 hors de `WizardScreen.kt` (PartySounds.kt, LiveStarter.kt, PadLive.kt, LibraryScreen.kt vers 323 et 461, MySoundLibrary.kt vers 122).

## Rouge d'abord
- a24db25d « rouge » : chaque défaut a au moins un test rouge avant sa correction (69cd5f36 « vert »).
- La première relecture a trouvé que le bilan des packs manqués s'effaçait trop tôt : deux paires rouge puis vert de plus (jusqu'à 1172ab72).
- Le champ de recherche, toujours ouvert, poussait des boutons hors de l'écran en très grand texte : `L31GuideMelodyInReachTest#frenchPhoneAt200` et `L31PlusTilesSeenTest#hindiSmallPhoneAt200`, verts sur la base, rouges avec le lot, verts depuis abef2f39 (la recherche s'ouvre par un bouton).
- À savoir : `inVeryLargeTextTheSearchPushesNoFamilyOffTheScreen` était rouge parce que le bouton manquait ; sa vérification « la famille est visible » était déjà vraie. La vraie preuve du défaut, ce sont les deux tests ci-dessus.

## Laissé, vu par la relecture
- **Moyen**, non corrigé : dans l'assistant, le message d'un pack raté (ou « Pas téléchargé : … ») reste au bas de toutes les pages, jusqu'à 140 dp, et revient à la réouverture, jusqu'à un nouveau téléchargement ou un passage par la bibliothèque. Gêne en paysage ou en grand texte non mesurée.
- Les suivants sont mineurs.
- C18-fichiers-18 : le pack attend son tour, il ne passe pas devant (la file est dans un autre fichier). Un pack déjà arrivé reste nommé « dans la file d'attente » jusqu'à la fin de la file ; le téléchargement automatique de l'assistant peut montrer ce message sans aucun toucher. Une mise à jour d'un pack déjà installé, demandée pendant la file, est écartée.
- C18-fichiers-17 : un téléchargement neuf, même automatique, efface un bilan pas encore lu ; un bilan lu seulement dans l'assistant revient dans la bibliothèque. Un pack repris avec succès peut encore être nommé en échec si un autre téléchargement tournait à la reprise.
- C18-fichiers-16 : une course étroite reste possible dans `refreshPacks`.
- V1-141 : un vide réduit reste sous le texte (familles à portée du pouce). V1-139 : la place de la carte reste vide une fois les sons arrivés.
- V1-163 : le message n'a pas de croix ; il part au changement de page.
- V1-162 : la durée affichée une fois le morceau créé n'est pas contrôlée.
- C18-moteur-35 : casque débranché pendant la toute première préparation d'un extrait, l'écoute part sur le haut-parleur. Le lecteur du Guide, du tuto et du Pad Live n'est pas vérifié au débranchement.
- Accessibilité : les messages de l'assistant ne sont pas annoncés d'eux-mêmes par TalkBack ; la croix de la recherche dit « Effacer » alors qu'elle la ferme ; la loupe ne dit pas si la recherche est ouverte.
- Hors liste, à trier par le chef : dans « Mes projets », une écoute de démo ratée semble rester muette (`AppRoot.kt` vers 1222, lu, non rejoué) ; la carte du kit du tuto (`AppRoot.kt` vers 3101) peut montrer comme une erreur le message « Dans la file d'attente » (lu, non rejoué).
- Banc : un siège qui ouvre la recherche puis fait défiler la page peut se figer (`HumanTester.followTextDialogs` coupe les attentes dès qu'un champ de texte est dans une fenêtre). Aucun siège ne le fait aujourd'hui.

## Clés orphelines (hors de ma liste, à retirer par le chef)
Dans `restes.json`, toutes langues : « Toutes les parties, sans les longues reprises : un titre d'environ 3 minutes. »

## Vérifications
Toutes jouées sur le code final, sauf mention.
- Garde transverse entière, 28 classes de sièges qui passent par l'assistant, `C18t32*` et les anciens tests du lot, en une passe : 1030 tests, 48 sautés, 1 rouge : `Coquille2SeatTest#a6_aLoopMadeAsLongAsTheSongIsSaid` (« no import_go on », la feuille « Mettre dans mon projet » pas encore là).
- Ce rouge n'est pas expliqué jusqu'au bout. Il porte sur la feuille du Remix, que le lot ne touche pas ; la classe rejouée seule trois fois est verte trois fois (12 tests), et elle était verte dans la même grosse passe sur 19ebb4cf, juste avant les derniers changements. Cause probable, non prouvée : la charge (trois machines de test à la fois).
- `Tour8KeyboardBigFontTest#phone360At200`, rouge hérité avant la fusion, est vert depuis la fusion de l'intégration.
- `:project-model:test` entier : 1776 tests, 1 rouge, `I18nCatalogTest#noTranslationIsLeftUnused` : 5 textes orphelins, 4 d'autres lots et 1 du mien (ci-dessus).
- Self-test du banc : 401 verts, 0 rouge, 168 sautés.
- Première lecture neuve de la tête fusionnée (19ebb4cf) : 0 bloquant, 0 grave. Deux de ses trois points moyens sont corrigés ensuite, rouge puis vert (12e7b22e, 55a7aa96), le troisième reste (premier point de « Laissé ») : le Retour du téléphone fermait tout l'assistant quand la recherche était ouverte ; un pack à qui l'appli avait promis son tour disparaissait sans un mot quand on arrêtait la file.
- Pas fait : aucun essai sur un vrai téléphone, ni casque réel débranché (joué par le signal d'Android dans un test).
