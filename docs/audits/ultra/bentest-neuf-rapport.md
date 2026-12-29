# Lot BENTEST-NEUF (rapport)

Base : 63a5f050a. Branche : `eq/bentest-neuf`. Tout est « tenté » : rien n'a été vu sur le téléphone de Benjamin.

## Ce qui change

- L'accueil de BenStudio Test montre 7 paquets et un seul bouton, « Générer le rapport ». Les anciens menus sont partis.
- 6 paquets de 50 contrôles et un dernier de 45 : 345 contrôles. Avant : 369, dont 24 doublons retirés.
- Aucun contrôle n'est retiré comme « déjà sûr ». 91 contrôles ont réussi au moins une fois sur le téléphone de Benjamin, dont 9 annulés depuis (échec ou signalement ensuite) et 3 douteux ; tous portent sur du code modifié depuis : la règle de la fiche demande alors de les garder. Détail : `bentest-neuf-retires.tsv` et `bentest-neuf-preuves.tsv`.
- 86 contrôles réussis étaient déjà sortis de l'appli avant ce lot. Ils n'y reviennent pas.

tests: *BoutonMicroTest *BoutonsV37Test *InAppDriverTest *LotHBenTestTest *MenuTest1215Test *MenuUniqueTest *MenusV19Test *MoteurSeul2Test *MoteurSeul3Test *MoteurSeulTest *PaquetsEcranTest *PaquetsTest *PastilleTest *PreparerChansonsTest *ProgrammeV23Test *RecetteRepriseTest *RepRobotPoliceTest *RepRobotRapportTest *RetestApresEclairTest *RetestCandidatsTest *ScenariosRemixDureeTest *ScenariosRemixTest *V17BenTestTest

## Chemins

chemin: Accueil, les paquets et le bouton du rapport | test: PaquetsEcranTest#theHomeHoldsThePacksAndOneReportButton
chemin: Accueil, paquet vert, avec ❌, arrêté en route | test: PaquetsEcranTest#aFinishedPackSaysDoneAndACutOneSaysHowFar
chemin: Paquet joué par le robot, puis une question à la fois | test: PaquetsEcranTest#aPackIsPlayedByTheRobotThenAskedOneQuestionAtATime
chemin: Paquet repris où il en était | test: PaquetsEcranTest#aPackGoesOnWhereItWas
chemin: Paquet, chansons du Remix absentes | test: PaquetsEcranTest#whatIsNotPreparedCanBePassed
chemin: Annonce de ce qui part | test: PaquetsEcranTest#theReportSaysWhatLeavesBeforeSending
chemin: Rapport sans paquet vert | test: PaquetsEcranTest#nothingGreenIsSaidAndNothingIsSent
chemin: Accueil et question, grand texte et petit écran | test: PaquetsEcranTest#bigTextOnASmallScreenKeepsEverythingWithinReach
chemin: Liste des paquets, 50 au plus, sans doublon | test: PaquetsTest#fiftyChecksAPackOnlyTheLastMayHoldFewerAndNoneTwice
chemin: Contrôles gardés ou sortis avec leur raison | test: PaquetsTest#noCheckIsLostAndNoneIsUnknown
chemin: Réponses après fermeture de l'appli | test: PaquetsTest#theAnswersOutliveTheApp
chemin: Contenu du rapport | test: PaquetsTest#theReportTakesTheGreenPacksOnlyWithAllTheirAnswers
chemin: Contrôles minutés, « Reste près du téléphone » | test: PaquetsEcranTest#theTimedQuestionsAreAnnouncedBeforeTheyStart
chemin: Rapport illisible | test: PaquetsEcranTest#aBrokenReportIsNotSaidToBeEmpty
chemin: Réponse d'une autre version dans le rapport | test: PaquetsTest#anAnswerOfAnotherVersionSaysWhichOne
chemin: Paquet refait, premier essai laissé de côté | test: PaquetsTest#aPackDoneAgainLeavesItsFirstTryBehind
chemin: Paquet refait puis passé, sans l'ancien échec | test: PaquetsTest#aPackDoneAgainThenPassedShowsNoOldFailure
chemin: Contrôle coupé puis réussi, trace de la coupure gardée | test: PaquetsTest#aCheckCutThenPlayedAgainKeepsTheTraceOfTheCut
chemin: Réponses illisibles, dites comme une erreur | test: PaquetsTest#unreadableAnswersAreAnErrorNotAnEmptyReport

## Trouvé par la relecture neuve et corrigé dans ce lot

corrige: M1 | gravité: moyen | rejeu: PaquetsTest#aQuestionLeftWithoutAnAnswerIsNeverACross
corrige: M2 | gravité: moyen | rejeu: PaquetsEcranTest#theTimedQuestionsAreAnnouncedBeforeTheyStart
corrige: M3 | gravité: moyen | rejeu: PaquetsTest#anAnswerOfAnotherVersionSaysWhichOne
corrige: m3 | gravité: mineur | rejeu: PaquetsTest#aPackDoneAgainLeavesItsFirstTryBehind
corrige: m4 | gravité: mineur | rejeu: PaquetsEcranTest#aBrokenReportIsNotSaidToBeEmpty
corrige: R1 | gravité: moyen | rejeu: PaquetsTest#aCheckCutThenPlayedAgainKeepsTheTraceOfTheCut
corrige: R2 | gravité: mineur | rejeu: PaquetsTest#aPackDoneAgainThenPassedShowsNoOldFailure
corrige: R3 | gravité: mineur | rejeu: PaquetsTest#unreadableAnswersAreAnErrorNotAnEmptyReport

- m1 (écran tourné pendant la demande du micro) et m2 (appli coupée juste au départ d'un paquet) sont corrigés, mais sans test à eux : lus seulement.
- m5 (code sans bouton) est gardé exprès, voir `docs/decisions/bentest-neuf.md`.

## Vérifié

- Famille BenStudio Test entière (`com.pocketstudio.bentest.*` et `BenchRecetteTest`) sur 6a7804a5e : 631 tests, 0 rouge, 1 sauté (`BenchRecetteTest#drive`, un siège, sauté hors d'un tour de sièges).
- Après la dernière correction (R1 à R3) : les classes touchées seulement, 54 tests, puis 29 après le dernier test ajouté, 0 rouge. La famille entière n'a pas été rejouée.
- `scripts/bench/garde-transverse.sh` sur 46bda949f : 48 classes, 757 tests, verte.
- `scripts/bench/selftest.sh` sur 71ae57a6a : vert, 401 verts, 0 rouge, 168 sautés (aucun saut refusé par le self-test).
- Compilation : Kotlin debug avec `-PbenTest`, réussie. Aucune APK construite, numéro de version inchangé.
- Captures regardées en entier : `docs/audits/ultra/bentest-neuf-captures/`.

## Fichiers

- Neufs : `Paquets.kt` (règles et rapport), `PaquetsListe.kt` (les 7 paquets), `PaquetsTest.kt`, `PaquetsEcranTest.kt`, `EssaiPaquets.kt`.
- Refaits : `BenTestActivity.kt`, `Robot.kt`, `Pastille.kt`, `Carnet.kt` (une marque de plus).
- 21 fichiers de tests anciens suivent l'accueil neuf, en citant la demande de Benjamin.
- Rien n'est touché dans BenStudio, son moteur ou ses textes.

## Ce qui n'est pas vert

- `scripts/bentest/check-apk.sh` n'est pas adapté à l'accueil neuf (hors de ma liste, voir juste dessous).
- La variante release n'est pas compilée.
- Aucun passage sur un vrai téléphone. Les tests du lot jumeau BENTEST-SIMU n'ont pas été joués ici.

## Pour le chef, avant la prochaine compilation

`scripts/bentest/check-apk.sh` (lignes 53 à 55, hors de ma liste) exige encore `bentest_controler`, `bentest_autres`, `bentest_reste` et `bentest_pourquoi`. L'accueil neuf ne les a plus : le script refusera l'APK tant qu'il n'attend pas `bentest_generer_rapport` à la place. Ne pas y mettre `bentest_paquet_1` : le numéro est ajouté pendant l'exécution, donc ce mot entier n'est sans doute pas dans l'APK (déduit du code, pas vérifié).

## Limites

- Rien n'a été vu sur un vrai téléphone.
- Les rapports des v35 et v36 ne sont pas dans le dépôt. Les 82 réussites de la v34 n'y sont pas nommées : impossible de les relier à un contrôle. Les 18 de la v26 le sont, et sont toutes dans les preuves.
- La v32 (4048211ee) n'est pas un ancêtre de la branche : son code est comparé depuis eae946c59.
- Un seul signalement de Benjamin est à la fois réparé et constaté sur son téléphone : SEA-72.
- La variante release n'est pas compilée : `:app:checkReleaseSigning` la refuse sans demande datée de Benjamin. Seul le Kotlin debug avec `-PbenTest` l'est.
- `MoteurSeul2Test` et `MoteurSeul3Test` vérifient maintenant que « Moteur seul » n'est plus dans le rapport.
- `Recette.rapport`, `ligne` et `parties` ne servent plus qu'aux tests.
- Écran des chansons du Remix : le texte ancien « (importe-la…) » reste au singulier.
- Un sous-agent de lecture a fait des `git fetch --depth=1` dans ma copie de travail, puis dit avoir remis `.git/shallow`. Rien n'en est commité.
