# REP-BARRES : rapport

Branche `eq/rep-barres`, base `87921097b` (paquet 43) avec les têtes finies de REP-RVM, REP-ASSISTANT et REP-TESTS. Code `80b5aaf24`. État : les 14 défauts de la fiche sont pris, 12 « tenté », 2 « déjà fait » (dont DIALOG-129 pour le bouton du morceau seulement).

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| TUTOB-63 | À 200 %, 360 dp, je lis la lettre de la partie en entier dans la barre du haut, jamais « … ». | tenté |
| T17-115 | L'aide dit où est « Partager » sur l'écran que je vois, dans les 15 langues. | tenté |
| T17-116 | L'aide compte les onglets du Mode simple comme ils sont à l'écran, Mix compris. | tenté |
| T17-86 | Dans Mes projets, deux cartes du même morceau se distinguent d'un coup d'œil (date, raison de la copie). | tenté |
| L-C6 | À 200 %, les noms de la barre du bas ont tous la même taille. | tenté |
| L-M10 | L'appli dit « morceau » partout où elle parle de mon morceau. | tenté |
| SEA-71 | Néerlandais, petit téléphone, barre du pouce : « Annuler » s'écrit à la taille de ses voisins. | tenté |
| T18-LICENCES | Dans les Réglages, « Licences » ouvre la liste des logiciels libres de l'appli. | tenté |
| T17-54 | Quand l'appli range « Mon premier rythme » dans la corbeille, elle me le dit une fois. | tenté |
| T17-137 | Dans la liste des parties, deux parties n'ont pas le même nom (« Fill 1 », « Fill 2 »). | tenté |
| T17-93 | Après avoir supprimé le morceau ouvert, le message dit lequel s'ouvre, et « Annuler » rouvre l'ancien. | tenté |
| T17-102 | Après avoir jeté la copie, le message « Copie faite… Touche-la pour l'ouvrir » disparaît. | tenté |
| DIALOG-50 | Quand je rouvre un projet depuis Mes projets, la barre du haut a la même disposition qu'avant (360 dp, Simple). | déjà fait |
| DIALOG-129 | Quand le morceau du style joue après « Créer et écouter », le gros bouton du haut montre ■, pas ▶. | déjà fait pour « le morceau » (barre du pouce) ; le ▶ du haut, « cette partie », n'est pas changé |

## Rouge puis vert
- TUTOB-63, L-C6, SEA-71 : rouge `f394b230b`, vert `d4ac1b5e1`.
- T17-115, T17-116 : rouge `5fc690d9f`, vert `b8221345a`.
- L-M10 : rouge `1577a9ca3`, vert `b941e21af`.
- T18-LICENCES : rouge `a813aa5d4`, vert `d03c9f433`.
- T17-86, T17-54, T17-93, T17-102 : rouge `07f486cab`, vert `17421606c` ; puis `dc43e2bd3`, après avoir regardé les captures : la phrase du morceau ouvert prend toute la largeur de la carte ; puis `5b1a3bfc5`, après la première relecture : la réouverture vaut pour la visite qui l'a demandée, « OK » attend la fin de la restauration.
- T17-137 : rouge `1deb8d432`, vert `b2f65451e`.
- DIALOG-50 : vert d'emblée, preuve `RepBarresSceneNamesTest#theBarIsLaidOutTheSameOnceTheProjectIsReopened` (la barre seule, avant et après la réouverture simulée ; le trajet par « Mes projets » n'est pas joué).
- DIALOG-129 : preuve `Zone3Round2Test#theSongsButtonSaysStopWhileTheNewSongPlays` (`52c943008`). Écrit d'abord sur le bouton du haut, ce test était rouge ; voir `docs/decisions/rep-barres.md` (décision « 2B »).

## À savoir
- L-C6 : l'onglet « Mon morceau » rogné, vu au tour 17, appartient à la barre des onglets (`AppSpaces.kt`, `Spaces.kt`, interdits au lot) : non pris. Seule la barre du pouce est faite.
- L-M10 : les anciennes phrases en « projet » n'ont plus d'appel, mais restent dans `FrenchWords.kt`, `L34WordsTest.kt` et les catalogues, hors fiche ; le contrôle des orphelines ne les compte pas.
- L-C6 en mode complet : le bouton « Morceaux » (`ThumbProjectsButton`, `AppRoot.kt`, interdit au lot) est dans la même barre et choisit sa taille tout seul ; son mot peut rester plus gros que les autres. Le test pose la barre du pouce seule et ne le voit pas. À prendre par un lot qui tient `AppRoot.kt`.
- Hauteur de la barre à 200 % (`80b5aaf24`) : mes mots rapetissés l'avaient baissée de 13 dp, et `LanguagesScanTest[simple_keys_de_2.0]` était rouge (vert sur la base). La hauteur d'avant est rendue. Ce test ne gardait le vert que parce que la barre cache la pastille : « Akkord-Pads » est coupé en deux lignes dans la page Clavier à 200 % (`SynthScreen.kt:609`), défaut ancien, hors fiche.
- T17-93, reste possible : « Annuler », quitter « Mes projets », y revenir avant la fin de la restauration : le morceau s'ouvre tout seul. Fenêtre très courte. Un morceau ouvert vide et jamais touché s'efface toujours sans message (comportement ancien).
- T17-86 : l'origine de la troisième carte n'est pas trouvée. Les cartes se distinguent, mais le geste qui a créé la copie reste inconnu.
- L-M10 : seulement dans les fichiers de la fiche ; « Mes projets » reste le nom de l'écran.
- T18-LICENCES : `licenses_title`, `licenses_intro` et `licenses_back` des trois `strings.xml` ne servent plus (fichiers hors fiche, non touchés).
- Captures regardées, non commitées : les deux barres à 100, 130 et 200 % et en néerlandais, Mes projets à 100 et 160 %, Réglages, Licences.

## Tests
tests: *RepBarres*, *Barre1GuideTextTest, *Tour6GuideAndTutoTest, *F07KeptStarterTest, *ProjectsListWhileSavesCloseTest, *TopBarTest, *Tour11TopBarNameTest, *Zone3Round2Test, *Tour5BloquantsTest, *LicensesScreenshotTest, :project-model:test
fichiers: app/src/main/java/com/pocketstudio/app/ui/TopBar.kt, app/src/main/java/com/pocketstudio/app/ui/ThumbBar.kt, app/src/main/java/com/pocketstudio/app/projects/ProjectsScreen.kt, app/src/main/java/com/pocketstudio/app/projects/ProjectsViewModel.kt, app/src/main/java/com/pocketstudio/app/export/ExportOptions.kt, app/src/main/java/com/pocketstudio/app/rhythm/ProjectOpening.kt, app/src/main/java/com/pocketstudio/app/report/BugReportSheet.kt, app/src/main/java/com/pocketstudio/app/settings/GuideDialog.kt, app/src/main/java/com/pocketstudio/app/settings/SettingsScreen.kt, app/src/main/java/com/pocketstudio/app/licenses/LicensesScreen.kt, project-model/src/main/resources/i18n/nl/audit1z56.json, project-model/src/main/resources/i18n/*/rep_barres.json, app/src/test/java/com/pocketstudio/app/human/Zone3Round2Test.kt, app/src/test/java/com/pocketstudio/app/RepBarresWordsTest.kt, app/src/test/java/com/pocketstudio/app/projects/RepBarresProjectsTest.kt, app/src/test/java/com/pocketstudio/app/settings/RepBarresGuideTest.kt, app/src/test/java/com/pocketstudio/app/settings/RepBarresLicensesTest.kt, app/src/test/java/com/pocketstudio/app/ui/RepBarresBarsTest.kt, app/src/test/java/com/pocketstudio/app/ui/RepBarresSceneNamesTest.kt
chemin: Barre du haut, la partie à 200 % | test: RepBarresBarsTest#thePartsLetterReadsWholeAt200
chemin: Barre du pouce à 200 % | test: RepBarresBarsTest#theThumbBarsWordsAllHaveTheSameSize
chemin: Barre du pouce en néerlandais | test: RepBarresBarsTest#theDutchUndoIsAsShortAsItsNeighbours
chemin: Premiers pas, Partager | test: RepBarresGuideTest#theHelpSaysWhereShareIsInEveryLanguage
chemin: Premiers pas, onglets du Mode simple | test: RepBarresGuideTest#theHelpCountsTheSimpleTabsAsTheScreenDoes
chemin: Mes projets, cartes du même morceau | test: RepBarresProjectsTest#threeCardsOfTheSameSongAreToldApart
chemin: Mes projets, « Mon premier rythme » rangé | test: RepBarresProjectsTest#theFirstBeatPutAwayIsSaidOnce
chemin: Mes projets, le morceau ouvert supprimé | test: RepBarresProjectsTest#theOpenSongDeletedSaysWhichOneOpensAndCancelOpensItAgain
chemin: Mes projets, la copie jetée | test: RepBarresProjectsTest#theCopysMessageGoesWithTheCopy
chemin: Partout, le mot « morceau » | test: RepBarresWordsTest#mySongIsNeverCalledAProject
chemin: Réglages, Licences | test: RepBarresLicensesTest#licencesInTheSettingsOpenTheListAndComeBack
chemin: Barre du haut, liste des parties | test: RepBarresSceneNamesTest#twoFillsAreNumberedInTheList
chemin: Barre du haut après réouverture | test: RepBarresSceneNamesTest#theBarIsLaidOutTheSameOnceTheProjectIsReopened
chemin: Après « Créer et écouter », le bouton du morceau | test: Zone3Round2Test#theSongsButtonSaysStopWhileTheNewSongPlays

Résultats :
- Tests ciblés de la fiche, sur `36e2f5b7e` : 83 tests, 0 rouge, 2 sautés (sièges).
- Voisins et textes (dont `CountWordsTest`, `TutoReadabilityBudgetTest`, `TutoLot4Test`), rejoués sur le code final : 33 classes, 195 tests, 3 sautés (sièges), 1 rouge, `Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade`. Course du banc, rouge connu, réparé par `13c99d7f3` sur `eq/rep-ci-42` : avec cette version du test par-dessus mon code, la classe est verte.
- `garde-transverse.sh` entier, sur `36e2f5b7e` : 14 classes, 551 tests, verts. Sa ligne « langues » est rouge pour les seules clés orphelines ci-dessous (`KoreanRegisterTest` vert).
- `:project-model:test` entier : 1633 tests, 2 rouges, 2 sautés. `I18nCatalogTest#noTranslationIsLeftUnused` (clés orphelines) et `F58HindiSimpleTest#hindiSimpleModeSaysTheseWordsInEverydayHindi` (`rep_coupe.json`, déjà rouge sur `87921097b`, à REP-COUPE).
- `selftest.sh` : vert, sur `36e2f5b7e` : 391 verts, 0 rouge, 0 en quarantaine, 168 sautés (sièges).
- Pré-vol lancé avant l'entrée des prédécesseurs : RECALÉ, car la branche porte aussi les lots de REP-RVM, REP-ASSISTANT, REP-TESTS et du paquet 43 (traces du portail, décisions, fichiers, zone tuto). Une fois ces quatre branches fusionnées dans une copie jetable de l'intégration, ce que la branche ajoute est exactement la liste « fichiers: », plus son rapport, sa relecture et ses décisions. À rejouer après leur entrée ; il peut encore compter leurs fichiers (cinq bases communes, il n'en prend qu'une).

Clés orphelines (5, dans 14 langues ; preuve : `purge-orphans.py` en retire 70, puis `I18nCatalogTest` est vert ; purge non commitée) :
- `home.json` : « ▶ joue tout le morceau ; … garde le doigt sur le nom pour le renommer. »
- `nav.json` : « Pour partager : ⤴ tout en haut à droite, sur chaque écran. »
- `partage.json` : « Le Mode simple (Réglages) n'en garde que quatre : Mon morceau, Rythme, Clavier, Partager. »
- `rep_rvm.json` : « L'ancien reste tel quel : … commence un projet dans « Mes projets » pour le garder. »
- `home.json` : « À télécharger seulement si tu veux ; chaque pack se supprime d'un geste pour libérer la place. » (de REP-ASSISTANT)
