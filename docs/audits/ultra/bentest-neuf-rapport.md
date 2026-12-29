# Lot BENTEST-NEUF (rapport)

Base : 63a5f050a. Branche : `eq/bentest-neuf`. Tout est « tenté » : rien n'a été vu sur le téléphone de Benjamin.

## Ce qui change

- L'accueil de BenStudio Test montre 7 paquets et un seul bouton, « Générer le rapport ». Les anciens menus sont partis.
- 6 paquets de 50 contrôles et un dernier de 45 : 345 contrôles. Avant : 369, dont 24 doublons retirés.
- Aucun contrôle n'est retiré comme « déjà sûr ». 91 contrôles ont réussi au moins une fois sur le téléphone de Benjamin, dont 9 annulés depuis (échec ou signalement ensuite) et 3 douteux ; tous portent sur du code modifié depuis : la règle de la fiche demande alors de les garder. Détail : `bentest-neuf-retires.tsv` et `bentest-neuf-preuves.tsv`.
- 86 contrôles réussis étaient déjà sortis de l'appli avant ce lot. Ils n'y reviennent pas.

tests: *BoutonMicroTest *BoutonsV37Test *CheckApkTest *InAppDriverTest *LotHBenTestTest *MenuTest1215Test *MenuUniqueTest *MenusV19Test *MoteurSeul2Test *MoteurSeul3Test *MoteurSeulTest *PaquetsEcranTest *PaquetsTest *PastilleTest *PreparerChansonsTest *ProgrammeV23Test *RecetteRepriseTest *RepRobotPoliceTest *RepRobotRapportTest *RetestApresEclairTest *RetestCandidatsTest *ScenariosRemixDureeTest *SimuBenjaminTest *SimuConsignesTest *SimuPiloteTest *ScenariosRemixTest *V17BenTestTest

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

chemin: Question, réponses entières sur petit écran | test: SimuBenjaminTest#p6_isPasserSeenOnASmallScreen
chemin: Question, réponses entières sur le téléphone | test: SimuBenjaminTest#p6_isPasserSeenOnThePhone
chemin: Question, police 200 %, petit écran | test: SimuBenjaminTest#p6_isPasserSeenOnASmallScreenInBigText
chemin: Question, police 200 %, téléphone | test: SimuBenjaminTest#p6_isPasserSeenOnThePhoneInBigText
chemin: Question, le texte garde de la place en police 200 % | test: PaquetsEcranTest#theBiggestTextLeavesRoomForTheWords
chemin: Consigne CMA-47 suivie sur un morceau vide | test: SimuConsignesTest#cma47_filterCurve
chemin: Consigne CMA-47 suivie, chapitres 1 à 8 faits | test: SimuConsignesTest#cma47_filterCurveAfterTheChaptersBefore
chemin: Consigne CMA-39 suivie jusqu'à la prise gardée | test: SimuConsignesTest#cma39_recordWithTheSoundIChose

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

## Phase C de la simulation (demande du chef, 2026-12-29)

corrige: R1 | gravité: grave | rejeu impossible : le banc de rejeu pilote BenStudio, pas les consignes de BenStudio Test ; la preuve est SimuConsignesTest#cma47_filterCurve, rouge avant et vert après
corrige: R2 | gravité: grave | rejeu impossible : le banc de rejeu pilote BenStudio, pas les consignes de BenStudio Test ; la preuve est SimuConsignesTest#cma39_recordWithTheSoundIChose, rouge avant et vert après
corrige: R3 | gravité: mineur | rejeu: SimuConsignesTest#cma11_cutSmallScreen
corrige: P1 | gravité: moyen | rejeu: SimuBenjaminTest#p6_isPasserSeenOnASmallScreen
corrige: R4 | gravité: grave | rejeu impossible : le banc de rejeu pilote BenStudio, pas le robot de BenStudio Test ; la preuve est SimuConsignesTest#cma47_filterCurve, rouge avant et vert après
corrige: R5 | gravité: mineur | rejeu: SimuConsignesTest#cma39_recordWithTheSoundIChose
corrige: O2 | gravité: mineur | rejeu: PaquetsEcranTest#oneCheckIsNotSaidAsMany

- **CMA-47 : c'est la consigne.** L'étape se valide quand le Drop est rangé dans le morceau et fait 8 mesures. Prouvé dans deux états : morceau vide, et chapitres 1 à 8 faits (là, l'ancienne consigne marchait déjà). La nouvelle dit de ranger le Drop.
- **CMA-39 : c'est la consigne.** « Marimba » n'existe que sur une piste d'un autre synthé ; la recherche ne parcourt que la liste de la piste ouverte (`AppRoot.kt:5785-5825`), comme prévu par le code. La nouvelle consigne prend « Supersaw », suivie jusqu'à la prise gardée : trois notes sur une piste neuve, avec ce son. Le test simule l'horloge et la lecture : il prouve les notes et le son de la piste, pas ce qu'on entend.
- **Le robot suit les mêmes consignes** (trouvé par la relecture neuve). CMA-47 (R4) : il ouvrait le cours en Facile, où cette étape n'existe pas, et aurait mis un faux ❌ ; il prend Pro. CMA-39 (R5) : si « Supersaw » n'est pas à l'écran quand la liste s'ouvre, il rend la main au lieu de dire ❌, et la consigne dit de toucher « Passer ».
- **CMA-11** : la consigne dit ce qu'on voit aux trois tailles : les trois envois sans défiler, et la pastille « ↓ … autres » si elle est là.
- **Réponses** (P1) : bouton coupé sur 0 question sur 126, dans les quatre cas (360×640, 392×852, et chacun en police 200 %). Avant : « Passer » coupé 75 fois sur petit écran, 1 fois sur le téléphone, et 126 fois en police 200 %.
- **O2** était déjà corrigé au tour d'avant.
- **Autres consignes réécrites**, toutes suivies dans l'appli : CMA-75 corrigée (le curseur ne part qu'après un ou deux millimètres, puis avance par petits pas). CMA-16, 17, 37, 91, 99 et LP-62 : rien à changer.

### Défaut d'appli trouvé, pas réparé (hors fiche)

- Où : `project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt:1716` et `:2815`, `TutoKind.kt:633`.
- Constat : « Le geste du filtre », ouvert depuis « Chapitres » sur un morceau vide, crée la partie « Drop » sans la ranger dans le morceau. L'étape ne dit ni de l'y ajouter ni de l'allonger, et ne se valide pas.
- Phrase d'acceptation : « J'ouvre « Le geste du filtre » depuis « Chapitres » sur un morceau vide : l'appli me dit de ranger mes parties (ou les pose), et la courbe dessinée comme elle le dit valide l'étape. »

### Tests de la simulation qui ont suivi

- Le commit 41c334bc0 est entré avec `cma39_recordWithTheSoundIChose` rouge (la consigne disait « Leads », l'écran dit « Mélodies ») ; corrigé au commit suivant, 1f0359a49.
- `cma39_recordMarimba` devient `cma39_recordWithTheSoundIChose` : même parcours, son de la nouvelle consigne, et le son de la piste enregistrée est vérifié en plus.
- `cma47_filterCurve` suit le nouveau chemin ; le même test avec les chapitres faits est ajouté.
- `cma11_*` : l'attente porte sur les envois sans défiler et sur la pastille, plus sur la liste visible d'emblée.
- `cma75_smallSlide` : vérifie en plus que le curseur bouge pendant le geste.
- `p6_isPasserSeen*` : comptait seulement ; échoue maintenant dès une réponse coupée.
- `p6_everyNamedButtonExistsInTheApp` et `PaquetsTest#everyOrderSaysWhatToDoWithNamesTheAppHas` cherchent aussi dans les cours et dans trois fichiers de noms (styles, sons, mots du mode Simple), lus en entier. Quatre libellés que l'appli compose (« Créer la partie « Drop », « + … · Drop », « ↓ … autres », « × 4 ») sont exceptés dans les deux : `SimuConsignesTest` les lit ou les touche à l'écran.

## Corrigé sans test

- m1 (écran tourné pendant la demande du micro) et m2 (appli coupée juste au départ d'un paquet) sont corrigés, mais sans test à eux : lus seulement.
- m5 (code sans bouton) est gardé exprès, voir `docs/decisions/bentest-neuf.md`.

## Vérifié

- Tout ce qui suit a été joué sur la même tête, 1f0359a49 (seuls des textes changent après).
- Famille BenStudio Test entière (`com.pocketstudio.bentest.*` et `BenchRecetteTest`) : 689 tests, 0 rouge, 1 sauté (`BenchRecetteTest#drive`, un siège, sauté hors d'un tour de sièges).
- Les tests de la simulation (`SimuBenjaminTest`, `SimuConsignesTest`, `SimuPiloteTest`) sont dans la branche et dans ce compte.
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

- Les scénarios robot de CMA-39 et CMA-47 sont comparés à l'écran par un test, pas joués par le robot sur un téléphone.
- Téléphone couché et police 200 % : la barre de réponses prend plus de la moitié de la hauteur (estimé, pas mesuré) ; la question se lit en défilant.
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
