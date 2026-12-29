# Lot BENTEST-NEUF (rapport)

Base : 63a5f050a. Branche : `eq/bentest-neuf`. Tout est « tenté » : rien n'a été vu sur le téléphone de Benjamin.

## Ce qui change

- L'accueil de BenStudio Test montre 7 paquets et un seul bouton, « Générer le rapport ». Les anciens menus sont partis.
- 6 paquets de 50 contrôles et un dernier de 45 : 345 contrôles. Avant : 369, dont 24 doublons retirés.
- Aucun contrôle n'est retiré comme « déjà sûr ». 91 contrôles ont réussi au moins une fois sur le téléphone de Benjamin, dont 9 annulés depuis (échec ou signalement ensuite) et 3 douteux ; tous portent sur du code modifié depuis : la règle de la fiche demande alors de les garder. Détail : `bentest-neuf-retires.tsv` et `bentest-neuf-preuves.tsv`.
- 86 contrôles réussis étaient déjà sortis de l'appli avant ce lot. Ils n'y reviennent pas.

tests: *BoutonMicroTest *BoutonsV37Test *CheckApkTest *InAppDriverTest *LotHBenTestTest *MenuTest1215Test *MenuUniqueTest *MenusV19Test *MoteurSeul2Test *MoteurSeul3Test *MoteurSeulTest *PaquetsEcranTest *PaquetsTest *PastilleTest *PreparerChansonsTest *ProgrammeV23Test *RecetteRepriseTest *RepRobotPoliceTest *RepRobotRapportTest *RetestApresEclairTest *RetestCandidatsTest *ScenariosRemixDureeTest *ScenariosRemixTest *V17BenTestTest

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
chemin: Question, double toucher sur ✅, ❌ ou Passer | test: PaquetsEcranTest#aDoubleTouchAnswersTheCheckOnScreenOnly
chemin: Dernière question, double toucher, retour à l'accueil | test: PaquetsEcranTest#aDoubleTouchOnTheLastCheckOpensNothingAtHome
chemin: Consignes, vrai chemin et vrais noms | test: PaquetsTest#everyOrderSaysWhatToDoWithNamesTheAppHas
chemin: Accueil, un seul bouton d'autorisation | test: PaquetsEcranTest#oneButtonAsksForWhatIsMissing
chemin: Préparation, « Passer ce contrôle » | test: PaquetsEcranTest#oneCheckIsNotSaidAsMany
chemin: Contrôle de l'APK, accueil neuf accepté | test: CheckApkTest#theNewHomeGoesThrough
chemin: Contrôle de l'APK, sans bouton du rapport refusé | test: CheckApkTest#aHomeWithoutItsReportButtonIsRefused
chemin: Contrôle de l'APK, ancien menu refusé | test: CheckApkTest#aMenuOfBeforeIsRefused
chemin: Fenêtre qui s'ouvre sous le doigt | test: PaquetsEcranTest#aWindowTakesNoTouchAsItOpens
chemin: Fenêtre refermée, accueil dessous | test: PaquetsEcranTest#aWindowClosedLeavesNoTouchToTheHome

## Trouvé par la relecture neuve et corrigé dans ce lot

corrige: M1 | gravité: moyen | rejeu: PaquetsTest#aQuestionLeftWithoutAnAnswerIsNeverACross
corrige: M2 | gravité: moyen | rejeu: PaquetsEcranTest#theTimedQuestionsAreAnnouncedBeforeTheyStart
corrige: M3 | gravité: moyen | rejeu: PaquetsTest#anAnswerOfAnotherVersionSaysWhichOne
corrige: m3 | gravité: mineur | rejeu: PaquetsTest#aPackDoneAgainLeavesItsFirstTryBehind
corrige: m4 | gravité: mineur | rejeu: PaquetsEcranTest#aBrokenReportIsNotSaidToBeEmpty
corrige: R1 | gravité: moyen | rejeu: PaquetsTest#aCheckCutThenPlayedAgainKeepsTheTraceOfTheCut
corrige: R2 | gravité: mineur | rejeu: PaquetsTest#aPackDoneAgainThenPassedShowsNoOldFailure
corrige: R3 | gravité: mineur | rejeu: PaquetsTest#unreadableAnswersAreAnErrorNotAnEmptyReport


## Retour de la simulation (demande du chef, 2026-12-29)

corrige: D1 | gravité: grave | rejeu impossible : le banc de rejeu pilote BenStudio, pas l'écran de BenStudio Test ; la preuve est PaquetsEcranTest#aDoubleTouchAnswersTheCheckOnScreenOnly, rouge avant et vert après
corrige: D2 | gravité: moyen | rejeu: PaquetsTest#everyOrderSaysWhatToDoWithNamesTheAppHas
corrige: S3 | gravité: mineur | rejeu: PaquetsEcranTest#oneButtonAsksForWhatIsMissing
corrige: S4 | gravité: mineur | rejeu: PaquetsEcranTest#oneCheckIsNotSaidAsMany
corrige: S5 | gravité: moyen | rejeu: CheckApkTest#theNewHomeGoesThrough
corrige: T2 | gravité: moyen | rejeu: PaquetsEcranTest#aWindowTakesNoTouchAsItOpens
corrige: T3 | gravité: mineur | rejeu: PaquetsEcranTest#aFingerDownSinceTheCheckBeforeAnswersNothing
corrige: T4 | gravité: mineur | rejeu: PaquetsEcranTest#aTouchBesideAWindowLeavesItOpen

T1 à T4 viennent de la relecture des retours de la simulation. T1, tenté (aucun test ne le prouve) : CMA-11 (« Tes bouts » n'apparaît qu'après le menu aux ciseaux puis « Phrases » ; « Coupes : » n'est dit qu'à TalkBack), LP-62 (« Clavier MIDI ») et CMA-91 (« Partager », en bas). T2 : les fenêtres suivent la même règle qu'un écran, en s'ouvrant comme en se fermant. T3 : un doigt posé sur l'écran d'avant ne répond à rien. T4 : un toucher à côté d'une fenêtre ne la referme plus.

`PaquetsTest#everyOrderSaysWhatToDoWithNamesTheAppHas` prouve que chaque nom existe dans le code de l'appli, pas qu'il se voit à l'écran ni que le chemin est le bon : cela est vérifié à la lecture. CMA-91 vaut pour un téléphone tenu droit ; couché, « Partager » est une icône en haut. Sans le délai d'une demi-seconde, ✅, ❌ et « Passer » rougissent chacun (essai fait puis retiré).

- D1 : chaque nouvel écran ignore les touchers pendant une demi-seconde. Les tests joués en vrai double toucher l'étaient sur ✅, ❌ et « Passer ».
- D2 : 10 consignes réécrites (CMA-11, 16, 17, 37, 39, 47, 75, 91, 99 et LP-62). Le test cité prouve les noms seulement ; les chemins sont vérifiés à la lecture (voir T1). `recette.hi.json` n'a pas bougé : `recette.json` et lui ne contiennent aucune de ces consignes (seulement tel-10 à tel-20).
- Simulation (`SimuBenjaminTest`, `SimuPiloteTest` de 40c8502a4), jouée ici sans la modifier ni la commiter : 21 tests, 0 rouge.
- `check-apk.sh` : prouvé sur une fausse APK et de faux outils Android, jamais sur une vraie APK.

## Corrigé sans test

- m1 (écran tourné pendant la demande du micro) et m2 (appli coupée juste au départ d'un paquet) sont corrigés, mais sans test à eux : lus seulement.
- m5 (code sans bouton) est gardé exprès, voir `docs/decisions/bentest-neuf.md`.

## Vérifié

- Tout ce qui suit a été joué sur la même tête, 84b928aa4, sauf précision (seuls des textes changent après).
- Famille BenStudio Test entière (`com.pocketstudio.bentest.*` et `BenchRecetteTest`) : 648 tests, 0 rouge, 1 sauté (`BenchRecetteTest#drive`, un siège, sauté hors d'un tour de sièges).
- Tests de la simulation (`SimuBenjaminTest`, `SimuPiloteTest`), copiés tels quels le temps du rejeu puis retirés, avec les classes touchées : 68 tests, 0 rouge (joués juste avant ce commit, sur le même contenu).
- `scripts/bench/garde-transverse.sh` : 48 classes, 757 tests, verte.
- `scripts/bench/selftest.sh` : vert, 401 verts, 0 rouge, 168 sautés (aucun saut refusé par le self-test).
- Compilation : Kotlin debug avec `-PbenTest`, réussie. Aucune APK construite, numéro de version inchangé.
- Captures regardées en entier : `docs/audits/ultra/bentest-neuf-captures/`.

## Fichiers

- Neufs : `Paquets.kt` (règles et rapport), `PaquetsListe.kt` (les 7 paquets), `PaquetsTest.kt`, `PaquetsEcranTest.kt`, `EssaiPaquets.kt`.
- Refaits : `BenTestActivity.kt`, `Robot.kt`, `Pastille.kt`, `Carnet.kt` (une marque de plus).
- 21 fichiers de tests anciens suivent l'accueil neuf, en citant la demande de Benjamin.
- Rien n'est touché dans BenStudio, son moteur ou ses textes.
- Fiche élargie par le chef : `scripts/bentest/check-apk.sh`. Neuf : `CheckApkTest.kt`.

fichiers: app/src/benTest/, app/src/test/java/com/pocketstudio/bentest/, app/src/test/java/com/pocketstudio/app/human/BenchRecetteTest.kt, scripts/bentest/check-apk.sh

## Ce qui n'est pas vert

- La variante release n'est pas compilée.
- Aucun passage sur un vrai téléphone. 

## Limites

- Rien n'a été vu sur un vrai téléphone : ni la demande groupée du micro et des notifications, ni le délai d'une demi-seconde.
- Autorisation refusée pour de bon : un message dit d'aller dans les réglages du téléphone. Lu, sans test à lui.
- La simulation note aussi (O3) des mots techniques sur l'écran de question (« Coquille (AppRoot) », « non mesuré ») : pas demandé, pas touché.
- Les rapports des v35 et v36 ne sont pas dans le dépôt. Les 82 réussites de la v34 n'y sont pas nommées : impossible de les relier à un contrôle. Les 18 de la v26 le sont, et sont toutes dans les preuves.
- La v32 (4048211ee) n'est pas un ancêtre de la branche : son code est comparé depuis eae946c59.
- Un seul signalement de Benjamin est à la fois réparé et constaté sur son téléphone : SEA-72.
- La variante release n'est pas compilée : `:app:checkReleaseSigning` la refuse sans demande datée de Benjamin. Seul le Kotlin debug avec `-PbenTest` l'est.
- `MoteurSeul2Test` et `MoteurSeul3Test` vérifient maintenant que « Moteur seul » n'est plus dans le rapport.
- `Recette.rapport`, `ligne` et `parties` ne servent plus qu'aux tests.
- Écran des chansons du Remix : le texte ancien « (importe-la…) » reste au singulier.
- Un sous-agent de lecture a fait des `git fetch --depth=1` dans ma copie de travail, puis dit avoir remis `.git/shallow`. Rien n'en est commité.
