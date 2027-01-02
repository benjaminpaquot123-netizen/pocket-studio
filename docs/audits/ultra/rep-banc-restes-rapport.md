# REP-BANC-RESTES : rapport

tests: *RepRvmExportTest, *FoldsStartAfreshBetweenClassesTest, *FoldsAsJustStartedTest, *L35WizardFoldsTest, *BenchPermissionAskedAgainTest, *BenchPristine*
fichiers: scripts/bench/rapport-zone.py scripts/bench/selftest.sh scripts/bench/pre-vol.sh scripts/bench/fusion-equipes.sh scripts/bench/ci-rouge.sh scripts/bench/test_fusion_bases.py scripts/bench/test_ci_rouge_relances.py scripts/bench/test_pre_vol.sh scripts/bench/test_selftest_couvre.sh scripts/bench/test_stable.py scripts/ci/controles-rapides.sh app/src/test/java/com/pocketstudio/app/human/BenchPristine.kt app/src/test/java/com/pocketstudio/app/human/HumanTester.kt app/src/test/java/com/pocketstudio/app/rhythm/RepRvmExportTest.kt app/src/test/java/com/pocketstudio/app/library/L35WizardFoldsTest.kt docs/audits/ultra/rep-banc-restes-rapport.md docs/audits/ultra/rep-banc-restes-relecture.md
chemin: scripts/bench/rapport-zone.py | test: scripts/bench/test_fusion_bases.py
chemin: scripts/bench/selftest.sh | test: scripts/bench/test_selftest_couvre.sh
chemin: scripts/ci/controles-rapides.sh | test: scripts/bench/test_selftest_couvre.sh
chemin: scripts/bench/pre-vol.sh | test: scripts/bench/test_pre_vol.sh
chemin: scripts/bench/fusion-equipes.sh | test: scripts/bench/test_fusion_bases.py
chemin: scripts/bench/ci-rouge.sh | test: scripts/bench/test_ci_rouge_relances.py
chemin: Partager, un nom tapé | test: RepRvmExportTest#aNameTypedWhenSharingLeavesUndoUnlit
chemin: Partager, un ancien geste annulé | test: RepRvmExportTest#anOlderEditUndoneKeepsTheSharedName
chemin: Partager, un nom changé bien avant | test: RepRvmExportTest#aRenameMadeWellBeforeASharingStaysAnUndoStep
chemin: Partager, Annuler pendant le rendu | test: RepRvmExportTest#cancelDuringAShareStopsItAndClosesItsWindow
chemin: Banc, une carte laissée pliée | test: FoldsStartAfreshBetweenClassesTest#aCardLeftFoldedIsOpenForTheNextClass
chemin: Banc, une permission redemandée | test: BenchPermissionAskedAgainTest#aSecondQuestionWaitsForItsOwnAnswer

Branche `eq/rep-banc-restes`, partie de `eq/rep-banc-fusion` (27da37e2d) ; l'intégration (f137a5091) et les têtes de
`rep-banc-instables`, `rep-banc-etiquette`, `rep-banc-relais` et `rep-rvm` y sont fusionnées. Aucun code de l'appli
touché. Chaque point a son commit « rouge: » puis « vert: ».

## État des sept points

| Repère | État | Rouge | Vert |
|---|---|---|---|
| CHEMIN-BANC | tenté | 523d23f62 | de3b749a8 |
| TESTS-JOUES | tenté | 041db6c10 | 436004f3a |
| TUYAU-CASSE | tenté | 12a1801e7 | 2c27444da |
| CI-SONS | tenté | 5391bc875 | 9df964021 |
| RVM-ATTENTE | tenté, cause du quatrième test trouvée | f4b25c955 | baf631aac |
| PLIS-NEUFS | tenté, sans porte dans `ui-components` | b5e68a3c1 | 34c5eee00 |
| T17-81 | tenté | 3bfeeb39f | 53e78e872 |

## CHEMIN-BANC
Un endroit du banc se prouve par `scripts/…/test_x.py` ou `.sh` présent dans la branche. Fichier absent, ou pas un
test : refusé, avec la raison. `Classe#méthode` se juge comme avant.
Limite : seule la ligne `chemin:` connaît les scripts. Un script écrit sur la ligne `tests:` deviendrait un filtre
Gradle : y mettre seulement des filtres Gradle (une puce qui commence par « tests : » est lue comme cette ligne). Le
contrôle prouve qu'un test existe et peut finir en échec, pas qu'il prouve bien l'endroit : cela reste au relecteur.

## TESTS-JOUES
`selftest.sh` joue `test_fusion_bases.py`, `test_ci_rouge_relances.py` et `test_verifie_fiches.py` ;
`controles-rapides.sh` joue `scripts/ci/test_shards.py` et `test_garde_transverse.sh`. `test_selftest_couvre.sh` refuse
qu'un des cinq disparaisse.

## TUYAU-CASSE
Sous `pipefail`, `grep -q` ferme le tuyau dès sa première ligne trouvée ; si le texte est long, `printf` meurt et le
contrôle répond « absent ». Rouge sans hasard : en mode boost, un lot qui écrit « corrigé » sur 2 000 lignes passait
le portail. Les deux scripts lisent maintenant le tuyau jusqu'au bout.

Les autres, vus et non touchés (hors de ma liste), à trier par le chef :
- dans les contrôles : `pret.sh` 63, 64, 69, 190, 196 ; `porte-paquet.sh` 52 et `tampon.sh` 50 (tenus par
  REP-BANC-PORTE-LARGE) ; `garde-integration.sh` 136, 137, 153, et 120 (`grep -Eqv`) ; `audit-emulator.sh` 42, 96 ;
- dans les tests du banc : `test_lots_ouverts.sh` 32, 67 ; `test_pret.sh` 33 ; `test_fusion_touche_lot.sh` 20 ;
  `test_garde_integration.sh` 38 ; `test_garde_transverse.sh` 102, 111, 113
  (joué maintenant par `controles-rapides.sh` : sorties courtes, aucun faux rouge vu) ; `test_selftest_couvre.sh` 13, 15, 19, 24
  (dans un `bash -c` sans `pipefail` : sans danger) ;
- hors de `scripts/bench` : `scripts/check-jni.sh` 55, `scripts/local-release.sh` 21, `scripts/host-tests.sh` 15 ;
- des `… | head -1`, même famille : `pre-vol.sh` 61, 67, 237, 291, 444, 453 ; `fusion-equipes.sh` 95, 120.

## CI-SONS
`ci-rouge.sh` nomme les rouges de « Sound benches » et ceux de `project-model` de la première tentative ; quand la
première tentative n'est pas lisible, il l'écrit. Sans les rapports de l'appli il sort en 2, comme avant, même après
avoir dit un rouge de `project-model` : lire le texte, pas le seul code de sortie. Vérifié sur deux vraies CI : 49755392513 (4 rouges et l'instable des
bancs de son, tous dits) et 49144241747 (avant : sortie 2, muet ; maintenant : lue).
`test_stable.py` : son faux `gh` refuse désormais tout ce qui n'est pas `gh run` ; aucune vérification changée.

## RVM-ATTENTE
Les tests qui partagent arrêtent leur partage et attendent `!vm.export.value.running` avant de finir ; la fermeture du
test refuse un partage qui lui survit. Rouge : les trois tests nommés, chacun « the share outlives its test ».

### `#cancelDuringAShareStopsItAndClosesItsWindow` : cause trouvée, c'est le test
- `vm.export` est un état dérivé (`combine … stateIn`, `RhythmViewModel.kt:11820`) : il suit le vrai état un tour de
  boucle principale plus tard.
- Si le rendu démarre avant la première vérification de `waitUntil`, celui-ci rend la main sans avoir donné ce tour :
  le test lit l'état d'avant le partage. Sonde jetable (non commitée) : état vrai « fenêtre ouverte, en cours », état
  lu « fermée, arrêté », puis les deux d'accord après un seul tour.
- Fréquence : 9 fois sur 60 au calme, 23 fois sur 60 machine chargée (8 boucles de calcul), toujours sur « its window
  is shown ».
- Remède : `untilItRenders()` attend le début du rendu, puis donne un tour. Aucune vérification retirée ni changée.
- Pas de commit rouge propre à ce point : la course ne se provoque pas à coup sûr, la preuve est la mesure.
- Après : la classe jouée 40 fois au calme et 40 fois sous charge, 720 tests, 0 rouge.

Dix passages de suite après la fusion de l'intégration (`--rerun`, une JVM neuve chaque fois) : 10 verts sur 10, 9 tests
à chaque fois. Une première série, avant ce remède, avait 1 rouge sur 10 (ce quatrième test).

## PLIS-NEUFS
`BenchPristine` rouvre les cartes du magasin de plis par défaut et vide le cache des hauteurs, au début de la règle et
au rangement entre deux classes. Pas de porte dans `ui-components` : l'accès passe par la réflexion. Si un nom change
un jour dans `Components.kt`, le banc l'écrit (« folds not put back ») et `FoldsStartAfreshBetweenClassesTest` rougit.

## T17-81
Android ne pose qu'une question de permission à la fois ; le robot répondait sans dire au système que la première
était close, et la suivante était refusée d'office avant d'être posée (reçu : non, non ; attendu : un seul non). Le
robot clôt maintenant la demande avant de donner la réponse, comme le téléphone. Une question restée sans réponse reste
posée, comme sur le téléphone. Le test joue la livraison de la réponse, pas la fenêtre du robot.

## Preuves
- Classes touchées et voisines (plis, assistant, permissions, `BenchPristine*`, `BenchSeatOptions`,
  `BenchPlaceAndPadLive`) après la fusion : 0 rouge ; 2 sautés, les sièges `drive`, connus.
- `test_fusion_bases.py`, `test_ci_rouge_relances.py`, `test_stable.py`, `test_portail4.py`, `test_porte_paquet.py`,
  `test_pre_vol.sh`, `test_selftest_couvre.sh`, `controles-rapides.sh` : verts.
- `selftest.sh` sur 55a7c255e : vert, 392 verts, 0 rouge, 0 en quarantaine, 168 sautés (tous dans la liste des sauts
  connus). Coupé trois fois par la limite de 10 minutes de l'outil, repris où il en était.
- `garde-transverse.sh` (jouée car `BenchPristine` touche toutes les classes) : VERT, 48 classes, 754 tests.

## Rouges hérités, notés, non réparés
`Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade`, `TutoJourneyPart1/2/3Test#theWholeCourse` (réparés
par REP-CI-42, pas encore entrés), `F58HindiSimpleTest`, `AccessibilityScanTest` mixer_export. Non rejoués ici.

## Règle d'usage proposée
« Lot de banc : chaque endroit du rapport se prouve par `chemin: <endroit> | test: scripts/…/test_x.py` (ou `.sh`) ; la
ligne `tests:` ne porte que des filtres Gradle. Dans un script sous `pipefail`, jamais `… | grep -q` : `grep …
>/dev/null`, ou un texte donné par `<<<`. »
