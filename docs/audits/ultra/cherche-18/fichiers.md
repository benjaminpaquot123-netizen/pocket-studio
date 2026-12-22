# CHERCHE-18, zone « fichiers »

Code cherché : `3d7ac8d15` (figé). Rien n'est réparé ; chaque test rouge est un fichier neuf. `A/` = `app/src/main/java/com/pocketstudio/app/`, `PM/` = `project-model/src/main/kotlin/com/pocketstudio/model/`.
État : en cours. Rejouer : `./gradlew :app:testDebugUnitTest --tests '*Cherche18Fichiers*'`.

## Défauts prouvés

### C18-fichiers-01 (grave, perte de travail) : la version d'avant la séance revient sans ses sons
- Écran : Mes projets, menu d'un morceau, « Revenir à la version d'avant la séance ».
- Gestes : ouvrir un morceau qui a un son enregistré, retirer ce son, quitter, demander la version d'avant.
- On voit : « Copie faite… Touche-la pour l'ouvrir », mais le son n'est pas dans la copie ; l'original est effacé après 7 jours.
- Cause : `A/rhythm/RhythmViewModel.kt:8335-8349` (le ménage des sons ne garde pas ceux de la version d'ouverture), `A/rhythm/PadSamples.kt:54-79` (mis de côté dans `samples-retired`), `PM/ProjectCatalog.kt:80-93` (ne copie que `samples/`).
- Acceptation : la version d'avant la séance s'ouvre et joue tous les sons qu'elle avait ; s'il en manque un, l'appli le dit.
- Rouge : `Cherche18FichiersProjetsTest#theVersionBeforeTheSessionComesBackWithItsSounds`

### C18-fichiers-02 (détail) : la version d'avant la séance oublie son mode
- On voit : la copie ne garde pas le mode d'affichage du morceau, alors que « Dupliquer » le garde.
- Cause : `A/projects/ProjectsViewModel.kt:369-375` (pas de `ProjectModes.set`).
- Acceptation : la copie s'ouvre dans le même mode que le morceau.
- Rouge : `Cherche18FichiersProjetsTest#theVersionBeforeTheSessionKeepsTheMode`

### C18-fichiers-03 (détail) : deux versions d'avant portent le même nom
- On voit : deux « Nuit (avant la séance) », impossible de savoir laquelle est laquelle. Voisin de T17-86, autre chemin.
- Cause : `A/projects/ProjectsViewModel.kt:369-375` (pas de nom libre).
- Acceptation : la deuxième copie prend un numéro.
- Rouge : `Cherche18FichiersProjetsTest#twoVersionsOfBeforeHaveTwoNames`

### C18-fichiers-04 (détail) : un morceau importé prend un nom déjà pris
- Gestes : sauvegarder un morceau en .zip, l'importer sur le même téléphone. On voit deux morceaux jumeaux.
- Cause : `A/projects/ProjectsViewModel.kt:378`, `PM/ProjectCatalog.kt:327` (pas de nom libre).
- Acceptation : le morceau importé prend un numéro si son nom existe déjà.
- Rouge : `Cherche18FichiersProjetsTest#anImportedProjectNeverTakesANameAlreadyThere`

### C18-fichiers-05 (gêne, perte de travail) : le .zip d'un remix sans sa chanson séparée ne le dit pas
- Gestes : un remix dont la chanson séparée manque, « Sauvegarder le morceau en .zip ». Aucun mot.
- Cause : `PM/ProjectCatalog.kt:288` (ne compte manquants que les sons `sampleFiles`), `A/projects/ProjectsViewModel.kt:338`.
- Acceptation : l'appli dit que la chanson n'est pas dans le .zip, avant que je le partage.
- Rouge : `Cherche18FichiersProjetsTest#aZipWithoutItsSeparatedSongSaysSo`

### C18-fichiers-06 (gêne) : un remix importé sans sa chanson est annoncé entier
- On voit : « Morceau importé… Touche-le pour l'ouvrir », puis un remix muet.
- Cause : `A/projects/ProjectsViewModel.kt:378` (`missingSounds` ne regarde que `sampleFiles`).
- Acceptation : le message d'import dit que la chanson du remix manque.
- Rouge : `Cherche18FichiersProjetsTest#aRemixImportedWithoutItsSongSaysSo`

### C18-fichiers-07 (gêne) : annuler l'installation est dit comme une panne
- Gestes : mise à jour, puis « Annuler » dans la fenêtre d'Android. On voit « Mise à jour impossible : INSTALL_FAILED_ABORTED: User rejected permissions ».
- Cause : `A/update/InstallResultReceiver.kt:39-41` (aucun cas pour `STATUS_FAILURE_ABORTED`).
- Acceptation : si j'annule, l'appli ne dit rien ou dit « annulée » ; jamais de texte anglais.
- Rouge : `Cherche18FichiersMiseAJourTest#cancellingTheInstallIsNotSaidAsAFailure`

### C18-fichiers-08 (détail) : « Mise à jour impossible : null »
- Cause : `A/update/InstallResultReceiver.kt:39-41` (message d'Android absent).
- Acceptation : une panne sans explication se dit en français, sans « null ».
- Rouge : `Cherche18FichiersMiseAJourTest#aFailureWithoutWordsNeverSaysNull`

### C18-fichiers-09 (gêne) : mise à jour prête, notifications refusées : rien ne le dit
- Cause : `A/update/InstallResultReceiver.kt:47-51`.
- Acceptation : notifications refusées, je suis quand même averti que la mise à jour attend mon accord.
- Rouge : `Cherche18FichiersMiseAJourTest#anUpdateReadyWithNotificationsRefusedIsStillSaid`

### C18-fichiers-10 (grave, vie privée) : un nom de fichier avec une parenthèse sort dans le rapport public
- On voit, dans l'issue publique : `<chemin>(demo Zoulou).wav`.
- Cause : `A/report/LogTail.kt:30` (le chemin s'arrête à `, ; : ( ) [ ] « » "`). Distinct de PLANTAGE-NOMS (`docs/lots/REP-RESTES-B.md:8`), même fichier.
- Acceptation : aucun morceau de nom de fichier n'apparaît dans un rapport public, quel que soit le nom.
- Même trou pour l'adresse d'un document partagé (`LogTail.kt:32`) : `<document>)%20d'un%20soir%20Zoulou.wav`.
- Rouge : `Cherche18FichiersRapportTest#aFileNameWithABracketOrACommaIsNeverPublic`, `#aDocumentAddressWithABracketIsNeverPublic`

### C18-fichiers-11 (gêne) : un rapport ordinaire emporte le plantage d'un rapport fermé
- Gestes : ouvrir le rapport d'un plantage, le fermer, puis signaler autre chose.
- Cause : `A/report/BugReportViewModel.kt:86-102` (`close` garde le plantage, `request` ne l'ôte pas).
- Acceptation : un nouveau rapport ne parle que de ce que je signale.
- Rouge : `Cherche18FichiersRapportTest#anOrdinaryReportDoesNotCarryTheCrashOfAReportClosed`

### C18-fichiers-12 (détail) : le rapport annonce un fichier projet qu'il n'a pas
- On voit : `report.md` cite `project.json`, le .zip n'a que `report.md` et `journal.json`.
- Cause : `A/report/BugReportViewModel.kt:220-245`.
- Acceptation : le rapport ne cite que les fichiers qu'il contient et dit lequel manque.
- Rouge : `Cherche18FichiersRapportTest#aProjectFileThatCouldNotBeMadeIsNotAnnounced`

### C18-fichiers-13 (gêne) : ce que je tape pendant la préparation du rapport est perdu
- Gestes : « Partager », puis continuer d'écrire pendant la préparation (le champ reste ouvert).
- Cause : `A/report/BugReportViewModel.kt:245` (l'état entier est remis à neuf).
- Acceptation : les mots tapés pendant la préparation partent avec le rapport ou restent dans le champ.
- Rouge : `Cherche18FichiersRapportTest#wordsTypedWhileTheReportIsPreparedAreNotLost`

### C18-fichiers-14 (grave, perte de travail) : les morceaux de la sauvegarde du téléphone ne reviennent jamais si le premier essai rate
- Gestes : téléphone remis à neuf, la sauvegarde d'Android ramène les copies des morceaux ; première ouverture avec un stockage plein, puis je fais de la place et je rouvre.
- On voit : « Mes projets » vide, aucun mot, alors que les copies sont toujours sur le téléphone.
- Cause : `A/rhythm/ProjectOpening.kt:217-227` (`KEY_SET_UP` posé même quand `restoreFromBackup` a échoué), `PM/ProjectCatalog.kt:180` (échec avalé) et `:176` (un dossier vide laissé par l'échec compte comme « connu »).
- Acceptation : dès qu'il y a de la place, mes morceaux reviennent à l'ouverture suivante, et l'appli le dit.
- Rouge : `Cherche18FichiersOuvertureTest#projectsOfTheBackupComeBackOnceThereIsRoomAgain` (témoin vert : `#controlProjectsOfTheBackupComeBack`)

## Soupçons

(à venir)

## Vu ailleurs

## Pas regardé

Total : 3 graves, 6 gênes, 5 détails, 0 soupçon
