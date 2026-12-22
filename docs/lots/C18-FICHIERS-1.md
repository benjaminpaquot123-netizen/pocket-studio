# C18-FICHIERS-1 : mes projets, l'ouverture et la sauvegarde

Rôle : CORRECTEUR. Branche `eq/c18-fichiers-1`, partie de l'intégration `ccr-80af1a1b-mn0wec` du moment.
Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, PM/ = `project-model/src/main/kotlin/com/pocketstudio/model/`, PMT/ = `project-model/src/test/kotlin/com/pocketstudio/model/`.
**Après :** REP-BARRES (`ProjectsViewModel`, `ProjectsScreen`, `ProjectOpening`), REP-RVM (`ProjectOpening`). Les autres fichiers sont libres.
Détail, gestes et causes : `docs/audits/ultra/cherche-18/fichiers.md` (branche `eq/cherche-fichiers`), titre `C18-fichiers-NN`. Les lignes citées sont celles de `3d7ac8d15` : les retrouver par le nom de la fonction.
## Défauts, dans l'ordre (tous prouvés par un test rouge)
1. **01** (grave) La version d'avant la séance s'ouvre et joue tous les sons qu'elle avait ; s'il en manque un, l'appli le dit. Où : A/rhythm/PadSamples.kt:54-79, PM/ProjectCatalog.kt:80-93. Rouge : `Cherche18FichiersProjetsTest#theVersionBeforeTheSessionComesBackWithItsSounds`.
2. **14** (gêne) Dès qu'il y a de la place, les morceaux de la sauvegarde du téléphone reviennent à l'ouverture suivante, et l'appli le dit. Où : A/rhythm/ProjectOpening.kt:217-227, PM/ProjectCatalog.kt:172-180, 263-265. Rouge : `Cherche18FichiersOuvertureTest` (deux rouges, un témoin).
3. **35** (gêne) Projet abîmé : si sa copie de secours est entière, il revient et l'appli le dit. Où : A/rhythm/ProjectOpening.kt:38-64, PM/ProjectStore.kt:58-75. Rouge : `Cherche18FichiersCopieTest#aDamagedProjectComesBackFromItsWholeCopy`.
4. **28** (gêne) Un projet illisible propose sa version d'avant quand elle existe. Où : PM/ProjectCatalog.kt:49, A/projects/ProjectsScreen.kt:396-413. Rouge : `Cherche18FichiersCreationTest#anUnreadableProjectStillOffersItsVersionOfBefore`.
5. **05** (gêne) L'appli dit que la chanson séparée n'est pas dans le .zip, avant que je le partage. Où : PM/ProjectCatalog.kt:288, A/projects/ProjectsViewModel.kt:338. Rouge : `Cherche18FichiersProjetsTest#aZipWithoutItsSeparatedSongSaysSo`.
6. **06** (gêne) Le message d'import dit que la chanson du remix manque. Où : `importZip`, ProjectsViewModel.kt:378. Rouge : `Cherche18FichiersProjetsTest#aRemixImportedWithoutItsSongSaysSo`.
7. **02** (détail) La copie d'avant la séance garde le mode du morceau. Où : ProjectsViewModel.kt:369-375. Rouge : `Cherche18FichiersProjetsTest#theVersionBeforeTheSessionKeepsTheMode`.
8. **04** (détail) Un morceau importé prend un numéro si son nom existe déjà. Où : ProjectsViewModel.kt:378. Rouge : `Cherche18FichiersProjetsTest#anImportedProjectNeverTakesANameAlreadyThere`.
9. **27** (détail) La même démo ouverte deux fois donne deux noms. Où : ProjectsViewModel.kt:207. Rouge : `Cherche18FichiersCreationTest#theSameDemoOpenedTwiceMakesTwoNames`.
10. **26** (détail) Téléphone plein : dit en mots simples (`forUser()`). Où : ProjectsViewModel.kt, près de :456. Rouge : `Cherche18FichiersCreationTest#aFullPhoneIsSaidInPlainWords`.
11. **30** (détail) Un .zip raté rend sa place, sur les deux chemins (`exportZip`, `exportRaw`). Où : ProjectsViewModel.kt:344, 360. Rouge : `Cherche18FichiersCreationTest#aZipThatFailedLeavesNoHalfFile`.
12. **31a** (détail) Un nom de projet raccourci ne montre jamais de signe cassé (`takeWhole`). Où : PM/ProjectCatalog.kt:372, 415, 423, 464, `NewProjectName.ask`. Rouge : `Cherche18FichiersCreationTest#aCopyNameIsNeverCutThroughAnEmoji`.
01 : le garder dans `PadSamples` (il voit le dossier du projet, donc la version d'ouverture) ; s'il faut `RhythmViewModel.kt:8335-8349`, « bloqué » pour ce point. 02, 04, 27 : partir du nom libre posé par T17-86 (REP-BARRES).
## Fichiers permis
`A/projects/{ProjectsViewModel,ProjectsScreen}.kt` ; `A/rhythm/{ProjectOpening,PadSamples}.kt` ; `PM/{ProjectCatalog,ProjectStore}.kt`
Neufs : tests `C18Fichiers1*Test.kt` ; textes `project-model/src/main/resources/i18n/*/c18_fichiers_1.json` (14 langues ; le chef déclare la zone avant d'ouvrir le lot) ; `docs/decisions/c18-fichiers-1.md` ; `docs/audits/ultra/c18-fichiers-1-rapport.md` et `-relecture.md`.
## Interdits
Tout autre fichier, d'abord `RhythmViewModel.kt`, `AppRoot.kt`, `DefaultNames.kt` (l'appeler seulement), `TopBar.kt`, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté, aucun test neuf qui hérite de `HumanTester`.
## Travail et tests de fin
Première étape : recopier de la branche `eq/cherche-fichiers` les seules méthodes citées ici (et leurs témoins `#control…`) dans tes tests neufs, les jouer. Ne jamais faire entrer un `Cherche18Fichiers*Test.kt` entier : il porte aussi les rouges d'autres lots. Vert d'emblée = « déjà fait ».
Commit « rouge: <sujet> », puis « vert: <même sujet> ». État « tenté », jamais « corrigé ». Les détails passent en dernier. Clé orpheline d'un autre json : la citer, ne pas la retirer. Captures regardées, pas commitées.
Fin : `scripts/bench/gradle-file.sh :app:testDebugUnitTest` avec `--tests` pour `C18Fichiers1*` et : ProjectsSafetyTest, ProjectsTrashTest, ProjectsQueueTest, ProjectsListWhileSavesCloseTest, ZeroProjectsTest, NewProjectNameTest, F07KeptStarterTest, MySoundZipTest, Review3539AppTest, WeekInTheLifeTest ; `scripts/bench/gradle-file.sh :project-model:test` ; `scripts/bench/garde-transverse.sh` en entier ; rapport ; relecture neuve seule dans le dernier commit ; `ANDROID_HOME=/opt/android-sdk scripts/bench/pre-vol.sh c18 fichiers-1` dit PRÊT.
**Demander au chef.** Fichier hors liste, doute sur une phrase, conflit : laisser ce point, finir le reste, le dire dans le seul message. Jamais de question à Benjamin.
**Travailler en silence.** Un seul message au chef, à la fin : « fini <sha> » et les points laissés, ou « bloqué : … ». **Regrouper ses lectures**, par tranches de lignes.
