# C18-FICHIERS-3 : bibliothèque de sons et assistant « Fais-moi un morceau »

Rôle : CORRECTEUR. Branche `eq/c18-fichiers-3`, partie de l'intégration `ccr-80af1a1b-mn0wec` du moment.
Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, PM/ = `project-model/src/main/kotlin/com/pocketstudio/model/`, PMT/ = `project-model/src/test/kotlin/com/pocketstudio/model/`.
**Après :** REP-GUIDE et REP-T17-SONS (`SoundLibraryViewModel`), REP-ASSISTANT (`LibraryScreen`, `WizardScreen`), REP-BARRES (`WizardScreen`). Les autres fichiers sont libres.
Détail, gestes et causes : `docs/audits/ultra/cherche-18/fichiers.md` (branche `eq/cherche-fichiers`), titre `C18-fichiers-NN`. Les lignes citées sont celles de `3d7ac8d15` : les retrouver par le nom de la fonction.
## Défauts, dans l'ordre (tous prouvés par un test rouge)
1. **15** (grave) Une liste de sons illisible n'efface jamais un son : ils restent sur le téléphone et l'appli le dit. Où : PM/MySounds.kt:179-184, 196-205, A/library/MySoundLibrary.kt:38. Rouge : `Cherche18FichiersMesSonsTest#aDamagedListNeverErasesTheKeptSounds` (un témoin).
2. **20** (gêne) Si je quitte l'assistant pendant qu'il prépare, aucun morceau n'est créé ni ouvert. Où : A/library/SoundLibraryViewModel.kt:1047, 1227-1251. Rouge : `Cherche18FichiersBibliothequeTest#leavingTheAssistantWhileItPreparesCreatesNoSong`.
3. **25** (gêne) Un nom tapé puis abandonné ne sert à aucun autre projet. Où : `closeWizard` (SoundLibraryViewModel.kt:1047) appelle `NewProjectName.ask(null)`. Rouge : `Cherche18FichiersCreationTest#aNameTypedForAnAbandonedSongIsNotGivenToAnotherProject`.
4. **17** (gêne) À la fin des téléchargements, l'appli nomme le pack qui n'a pas pu venir. Où : SoundLibraryViewModel.kt:425-429. Rouge : `Cherche18FichiersBibliothequeTest#aPackThatFailedIsStillSaidWhenAnotherGetsThere`.
5. **18** (gêne) Dans l'assistant, toucher « Télécharger » pendant « Tout télécharger » répond : le pack passe devant, ou il attend son tour. Où : SoundLibraryViewModel.kt:405, A/library/WizardScreen.kt:509-520. Rouge : `Cherche18FichiersBibliothequeTest#aPackAskedWhileAllAreDownloadingIsAnswered`.
6. **19** (gêne) Nom, famille ou suppression d'un son qui n'a pas pu être gardé : l'appli le dit. Où : A/library/MySoundLibrary.kt:77-79, SoundLibraryViewModel.kt:484-496. Rouge : `Cherche18FichiersBibliothequeTest#aRenameThatCouldNotBeWrittenIsSaid` (le nom ; écrire les deux autres).
7. **16** (détail) Rouvrir « Sons » ne fait jamais retélécharger un pack en cours d'installation. Où : SoundLibraryViewModel.kt:314-316, 359-373, A/library/PackStore.kt:118-126. Rouge : `Cherche18FichiersBibliothequeTest#openingTheLibraryAgainNeverSpoilsThePackBeingInstalled`.
8. **31b** (détail) Un nom de son raccourci ne montre jamais de signe cassé (`takeWhole`). Où : PM/MySounds.kt:42, 105, 107, A/library/LibraryScreen.kt:373. Rouge : `Cherche18FichiersMesSonsTest#aNameTooLongIsNeverCutThroughAnEmoji`.
25 : ne pas oublier le nom quand la création réussit (le morceau le prend après la fermeture de l'assistant : vérifier l'ordre par un test).
## Fichiers permis
`A/library/{SoundLibraryViewModel,MySoundLibrary,PackStore,LibraryScreen,WizardScreen}.kt` ; `PM/MySounds.kt`
Neufs : tests `C18Fichiers3*Test.kt` ; textes `project-model/src/main/resources/i18n/*/c18_fichiers_3.json` (14 langues ; le chef déclare la zone avant d'ouvrir le lot) ; `docs/decisions/c18-fichiers-3.md` ; `docs/audits/ultra/c18-fichiers-3-rapport.md` et `-relecture.md`.
## Interdits
Tout autre fichier, d'abord `AppRoot.kt`, `ProjectsViewModel.kt`, `NewProjectPage.kt`, `DefaultNames.kt` (l'appeler seulement), `RhythmViewModel.kt`, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté, aucun test neuf qui hérite de `HumanTester`.
## Travail et tests de fin
Première étape : recopier de la branche `eq/cherche-fichiers` les seules méthodes citées ici (et leurs témoins `#control…`) dans tes tests neufs, les jouer. Ne jamais faire entrer un `Cherche18Fichiers*Test.kt` entier : il porte aussi les rouges d'autres lots. Vert d'emblée = « déjà fait ».
Commit « rouge: <sujet> », puis « vert: <même sujet> ». État « tenté », jamais « corrigé ». Les détails passent en dernier. Clé orpheline d'un autre json : la citer, ne pas la retirer. Captures regardées, pas commitées.
Fin : `scripts/bench/gradle-file.sh :app:testDebugUnitTest` avec `--tests` pour `C18Fichiers3*` et : AutoStylePacksTest, PackInstallTest, PackReadyNoteTest, Dialog125DownloadedStyleSoundsTest, MySoundsScreenTest, MySoundZipTest, MySoundsJourneyTest, F10LibraryTest, F11WizardTest, QuickCreateTest, BenchPackCatalogueLeakTest, NewProjectNameTest ; `scripts/bench/gradle-file.sh :project-model:test` ; `scripts/bench/garde-transverse.sh` en entier ; rapport ; relecture neuve seule dans le dernier commit ; `ANDROID_HOME=/opt/android-sdk scripts/bench/pre-vol.sh c18 fichiers-3` dit PRÊT.
**Demander au chef.** Fichier hors liste, doute sur une phrase, conflit : laisser ce point, finir le reste, le dire dans le seul message. Jamais de question à Benjamin.
**Travailler en silence.** Un seul message au chef, à la fin : « fini <sha> » et les points laissés, ou « bloqué : … ». **Regrouper ses lectures**, par tranches de lignes.
