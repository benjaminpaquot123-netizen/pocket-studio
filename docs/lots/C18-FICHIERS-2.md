# C18-FICHIERS-2 : rapport de bug sans noms privés, mise à jour qui parle clair

Rôle : CORRECTEUR. Branche `eq/c18-fichiers-2`, partie de l'intégration `ccr-80af1a1b-mn0wec` du moment.
Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, PM/ = `project-model/src/main/kotlin/com/pocketstudio/model/`, PMT/ = `project-model/src/test/kotlin/com/pocketstudio/model/`.
**Après :** REP-RESTES-B (`LogTail` : PLANTAGE-NOMS), REP-BARRES (`BugReportSheet`). Les autres fichiers sont libres.
Détail, gestes et causes : `docs/audits/ultra/cherche-18/fichiers.md` (branche `eq/cherche-fichiers`), titre `C18-fichiers-NN`. Les lignes citées sont celles de `3d7ac8d15` : les retrouver par le nom de la fonction.
## Défauts, dans l'ordre (tous prouvés par un test rouge)
1. **10** (gêne, vie privée) Aucun morceau de nom de fichier dans un rapport public, quel que soit le nom ; la cause du plantage reste lisible. Où : A/report/LogTail.kt:30, 32. Rouge : `Cherche18FichiersRapportTest#aFileNameWithABracketOrACommaIsNeverPublic`, `#aDocumentAddressWithABracketIsNeverPublic`.
2. **29** (gêne, vie privée) Aucun morceau d'un nom de projet dans un rapport public, même avec des « ». Où : A/report/LogTail.kt:44. Rouge : `Cherche18FichiersCreationTest#aNameWithQuotesOfItsOwnIsNeverPublic`.
3. **11** (gêne) Un nouveau rapport ne parle que de ce que je signale, ou me laisse retirer le plantage. Où : A/report/BugReportViewModel.kt:86-102, bandeau de BugReportSheet.kt. Rouge : `Cherche18FichiersRapportTest#anOrdinaryReportDoesNotCarryTheCrashOfAReportClosed`.
4. **09** (gêne) À mon retour dans l'appli, elle dit que la mise à jour attend mon accord et rouvre la confirmation. Où : A/update/InstallResultReceiver.kt:47-51, `installUpdate` de A/ui/MainViewModel.kt. Rouge : `Cherche18FichiersRetourMajTest#anUpdateReadyWhileAwayIsSaidOnTheWayBack` (un témoin).
5. **32** (gêne) Après « Annuler » le téléchargement, la fenêtre reste fermée. Où : A/ui/MainViewModel.kt:60-64, 79, 83. Rouge : `Cherche18FichiersAnnulerMajTest#cancellingTheDownloadClosesItsWindowForGood`.
6. **07** (gêne) Si j'annule l'installation, l'appli ne dit rien ou dit « annulée ». Où : InstallResultReceiver.kt:39-41. Rouge : `Cherche18FichiersMiseAJourTest#cancellingTheInstallIsNotSaidAsAFailure`.
7. **08** (détail) Chaque échec d'installation se dit en français simple, avec quoi faire ; jamais le texte d'Android, jamais « null ». Où : la même branche. Rouge : `Cherche18FichiersMiseAJourTest#aFailureWithoutWordsNeverSaysNull`, `#aFailureIsSaidInPlainWords`.
8. **13** (détail) Les mots tapés pendant la préparation du rapport partent avec lui ou restent dans le champ. Où : BugReportViewModel.kt:245. Rouge : `Cherche18FichiersRapportTest#wordsTypedWhileTheReportIsPreparedAreNotLost`.
9. **12** (détail) Le rapport ne cite que les fichiers qu'il contient et dit lequel manque. Où : BugReportViewModel.kt:220-245. Rouge : `Cherche18FichiersRapportTest#aProjectFileThatCouldNotBeMadeIsNotAnnounced`.
11 : après « Envoyer » du bandeau, la copie en mémoire est la seule qui reste : offrir de l'ôter, ne pas l'effacer à la fermeture. 09 : que le message d'Android soit caché notifications refusées vient de la documentation, pas d'un essai sur téléphone.
## Fichiers permis
`A/report/{LogTail,BugReportViewModel,BugReportSheet}.kt` ; `A/update/{InstallResultReceiver,UpdateInstaller}.kt` ; `A/ui/MainViewModel.kt` ; `A/MainActivity.kt` (09 : le retour au premier plan, seulement si besoin)
Neufs : tests `C18Fichiers2*Test.kt` ; textes `project-model/src/main/resources/i18n/*/c18_fichiers_2.json` (14 langues ; le chef déclare la zone avant d'ouvrir le lot) ; `docs/decisions/c18-fichiers-2.md` ; `docs/audits/ultra/c18-fichiers-2-rapport.md` et `-relecture.md`.
## Interdits
Tout autre fichier, d'abord `AppRoot.kt`, `AppLog.kt`, `RhythmViewModel.kt`, `ProjectsViewModel.kt`, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté, aucun test neuf qui hérite de `HumanTester`.
## Travail et tests de fin
Première étape : recopier de la branche `eq/cherche-fichiers` les seules méthodes citées ici (et leurs témoins `#control…`) dans tes tests neufs, les jouer. Ne jamais faire entrer un `Cherche18Fichiers*Test.kt` entier : il porte aussi les rouges d'autres lots. Vert d'emblée = « déjà fait ».
Commit « rouge: <sujet> », puis « vert: <même sujet> ». État « tenté », jamais « corrigé ». Les détails passent en dernier. Clé orpheline d'un autre json : la citer, ne pas la retirer. Captures regardées, pas commitées.
Fin : `scripts/bench/gradle-file.sh :app:testDebugUnitTest` avec `--tests` pour `C18Fichiers2*` et : InstallResultReceiverTest, BugReportFlowTest, BugReportCleanupTest, BugReportViewModelTest, BugReportTextTest, JournalLogicTest, AppLogTest, Tour5AppProofTest ; `:project-model:test --tests '*I18nCatalogTest'` ; `scripts/bench/garde-transverse.sh` en entier ; rapport ; relecture neuve seule dans le dernier commit ; `ANDROID_HOME=/opt/android-sdk scripts/bench/pre-vol.sh c18 fichiers-2` dit PRÊT.
**Demander au chef.** Fichier hors liste, doute sur une phrase, conflit : laisser ce point, finir le reste, le dire dans le seul message. Jamais de question à Benjamin.
**Travailler en silence.** Un seul message au chef, à la fin : « fini <sha> » et les points laissés, ou « bloqué : … ». **Regrouper ses lectures**, par tranches de lignes.
