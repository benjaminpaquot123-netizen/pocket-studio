# Lot PETITS-V37 : relecture neuve

Relu : 1a57a70d (diff 9c40c1f4c..1a57a70d, 9 fichiers)

## Constats

- Aucun fichier interdit touché : `ExportService.kt` (où vit `ExportRun`) et `Coquille3SeatTest` sont intacts ; ni secret, ni audio, ni lien symbolique.
- D1 correct : `ScenariosRemix.MINUTES` somme les `estimeS` de `LISTE`, la liste que joue le bouton (`paquet = ScenariosRemix.PAQUET` → `ScenariosRemix.LISTE`), arrondie à la minute ; le test recalcule indépendamment par `Scenarios.liste(PAQUET)`, il suit donc tout ajout de scénario.
- D2 correct : `ExportRun.end(null)` remet `state` à null et oublie `cancel`, sans effet de bord ; placé en tête de `begin(o)`, il couvre tous les sièges.
- mineur : le KDoc de `ScenariosRemixDureeTest` dit « about 24 » minutes, le rapport dit 26 ; sans effet sur le test (valeur calculée).
- mineur : le commentaire ajouté dans `KNOWN_SKIPS` dit « skips outside a seat run », alors que le test se saute pendant un tour de sièges (`ps.human.dir` posé) ; même tournure que la ligne F01 existante, mais l'inverse des lignes L31 (« skips while the bench runs »).
- mineur : la ligne `KNOWN_SKIPS` est insérée hors de l'ordre alphabétique (après `BenchPlaceAndPadLiveTest`) ; sans effet, le dictionnaire n'est pas ordonné.
- mineur : le test D2 laisse `ExportService.start` s'appeler sous Robolectric via `ExportRun.begin` ; le `@After` remet `ExportRun` au repos, rien ne fuit vers la classe suivante.
- 1a57a70d correct : la ligne `BenchExportRunAtRestTest#drive` de `scripts/bench/selftest-sauts-connus.txt` a les quatre champs `<Class#method> | <why> | <date> | <who>` des voisines ; la classe existe (`app/src/test/java/com/pocketstudio/app/human/BenchExportRunAtRestTest.kt`) et hérite de `HumanTester`, qui porte `drive` (`HumanTester.kt:212`) : seule forme acceptée par `selftest-attendus.py --sauts-connus`. Le rapport ajoute le fichier à sa ligne « fichiers: » et une note de retour du portail ; rien d'autre ne change.
- mineur : le champ « qui » écrit `lot PETITS-V37` sans les guillemets « » des lignes voisines (`lot « T11-RESTES1 » (new bench class)`) ; sans effet, le champ n'est pas analysé.
- Non vérifié ici : le shard de `Coquille3SeatTest` (non lancé par l'équipe, plafond) ; à la CI du paquet.

Verdict : 0 bloquant, 0 grave
