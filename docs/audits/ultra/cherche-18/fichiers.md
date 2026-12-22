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

### C18-fichiers-15 (grave, perte de travail) : une liste de sons abîmée efface tous les sons de « Ma bibliothèque »
- Gestes et vue : la liste `index` abîmée (écriture coupée), ouvrir « Sons ». On voit la bibliothèque vide ; les fichiers son gardés de plus d'une heure sont effacés du téléphone, sans un mot.
- Cause : `PM/MySounds.kt:179-184` (`cleanUp` regarde `writable` avant d'avoir lu la liste, lue en `:196-205`), appelé par `A/library/MySoundLibrary.kt:38`.
- Acceptation : une liste illisible n'efface jamais un son : ils restent sur le téléphone et l'appli le dit.
- Rouge : `Cherche18FichiersMesSonsTest#aDamagedListNeverErasesTheKeptSounds` (témoin vert : `#controlAWholeListKeepsTheSounds`)

### C18-fichiers-16 (détail) : rouvrir « Sons » pendant un téléchargement fait retélécharger le pack suivant
- Gestes et vue : « Tout télécharger », fermer et rouvrir la feuille : le fichier en route du pack en attente est balayé, il repart de zéro (données mobiles comptées deux fois).
- Cause : `A/library/SoundLibraryViewModel.kt:314-316` (`idle` regarde `downloading`, pas la file `queue`, `:363`).
- Acceptation : rouvrir la feuille ne fait jamais retélécharger ce qui l'est déjà.
- Rouge : `Cherche18FichiersBibliothequeTest#openingTheLibraryAgainNeverSpoilsThePackBeingInstalled`

### C18-fichiers-17 (gêne) : un pack raté est effacé par le « C'est prêt » du suivant
- Gestes et vue : plusieurs packs demandés, l'un échoue, le suivant réussit : seul « C'est prêt » reste.
- Cause : `A/library/SoundLibraryViewModel.kt:425-429`.
- Acceptation : à la fin, l'appli nomme ce qui n'a pas pu être téléchargé.
- Rouge : `Cherche18FichiersBibliothequeTest#aPackThatFailedIsStillSaidWhenAnotherGetsThere`

### C18-fichiers-18 (gêne) : toucher un pack pendant « Tout télécharger » ne répond rien
- Gestes et vue : pendant le téléchargement, toucher « Télécharger » d'un pack : rien ne bouge à l'écran.
- Cause : `A/library/SoundLibraryViewModel.kt:405`, `A/ui/WizardScreen.kt:509-520`.
- Acceptation : le toucher répond : le pack passe devant, ou l'appli dit qu'il attend son tour.
- Rouge : `Cherche18FichiersBibliothequeTest#aPackAskedWhileAllAreDownloadingIsAnswered`

### C18-fichiers-19 (gêne) : un son renommé qui n'a pas pu s'écrire ne le dit pas
- Gestes et vue : stockage plein, renommer un son de « Ma bibliothèque » : l'ancien nom revient sans un mot.
- Cause : `A/library/MySoundLibrary.kt:77-79`, `A/library/SoundLibraryViewModel.kt:484-496`.
- Acceptation : si le nom n'a pas pu être gardé, l'appli le dit.
- Rouge : `Cherche18FichiersBibliothequeTest#aRenameThatCouldNotBeWrittenIsSaid`

### C18-fichiers-20 (gêne) : quitter l'assistant pendant qu'il prépare crée quand même le morceau
- Gestes et vue : « Créer », puis la croix pendant la préparation : le morceau est créé et s'ouvre après coup.
- Cause : `A/library/SoundLibraryViewModel.kt:1047` (`closeWizard` n'arrête pas le travail de `:1227-1251`), `A/ui/AppRoot.kt:941-962`.
- Acceptation : si je quitte, aucun morceau n'est créé ni ouvert.
- Rouge : `Cherche18FichiersBibliothequeTest#leavingTheAssistantWhileItPreparesCreatesNoSong`

### C18-fichiers-21 (détail) : Mode retours : la vidéo 10 passe avant la 2
- Gestes et vue : filmer onze morceaux de vidéo : l'ordre affiché est 1, 10, 11, 2, 3…
- Cause : `A/retours/Retours.kt:204` (tri par nom, numéro sans zéro devant : `A/retours/SegmentMuxer.kt:14`).
- Acceptation : les vidéos sont dans l'ordre où je les ai filmées.
- Rouge : `Cherche18FichiersRetoursTest#theTenthVideoIsNotTheSecond`

### C18-fichiers-22 (gêne) : Mode retours : les notes de deux enregistrements renvoient à la même « Vidéo 1 »
- Gestes et vue : deux enregistrements, une note dans chacun : le fichier de notes dit deux fois « Vidéo 1, à 0:00.0 ».
- Cause : `A/retours/Retours.kt:240-257` (la numérotation repart à 1 à chaque enregistrement).
- Acceptation : chaque note dit de quelle vidéo elle parle, sans doute possible.
- Rouge : `Cherche18FichiersRetoursTest#notesOfTwoRecordingsNameTwoVideos`

### C18-fichiers-23 (gêne) : Mode retours : le fichier de notes qui n'a pas pu se faire n'est pas dit
- Gestes et vue : stockage plein, ouvrir l'envoi : pas de fichier de notes, aucun mot ; « Tout effacer » peut ensuite jeter les notes jamais envoyées.
- Cause : `A/retours/Retours.kt:213`, `A/retours/RetoursUi.kt:341,362`.
- Acceptation : l'appli dit que les notes n'ont pas pu être préparées, avant tout effacement.
- Rouge : `Cherche18FichiersRetoursTest#aNotesFileThatCannotBeMadeIsSaid`

### C18-fichiers-24 (gêne, perte de travail) : Mode retours : une note qui n'a pas pu s'écrire est perdue sans un mot
- Gestes et vue : stockage plein, écrire une note, « OK » : la fenêtre se ferme, la note n'est nulle part.
- Cause : `A/retours/Retours.kt:182-193`, `A/retours/RetoursUi.kt:154`.
- Acceptation : si la note n'a pas pu être gardée, l'appli le dit et mes mots restent.
- Rouge : `Cherche18FichiersRetoursTest#aNoteThatCouldNotBeWrittenIsSaid`

### C18-fichiers-25 (gêne) : le nom tapé pour un morceau abandonné est donné au projet suivant
- Gestes et vue : « Fais-moi un morceau », taper « Pour Marie », quitter, puis créer un projet Live : il s'appelle « Pour Marie ».
- Cause : `A/projects/ProjectsViewModel.kt:203,225,500-519`, `A/ui/AppRoot.kt:941` (rien n'oublie le nom), saisi en `A/projects/NewProjectPage.kt:190`.
- Acceptation : un nom tapé puis abandonné ne sert à aucun autre projet.
- Rouge : `Cherche18FichiersCreationTest#aNameTypedForAnAbandonedSongIsNotGivenToAnotherProject`

### C18-fichiers-26 (détail) : téléphone plein : la création le dit en anglais technique
- Gestes et vue : « Nouveau projet impossible (write failed: ENOSPC (No space left on device)). »
- Cause : `A/projects/ProjectsViewModel.kt` (près de `:456`, `e.message` au lieu de `forUser()`, `A/report/ErrorText.kt:15-22`).
- Acceptation : l'appli dit en français que le téléphone est plein.
- Rouge : `Cherche18FichiersCreationTest#aFullPhoneIsSaidInPlainWords`

### C18-fichiers-27 (détail) : la même démo ouverte deux fois donne deux projets du même nom
- Gestes et vue : ouvrir deux fois une démo : deux lignes identiques dans « Mes projets ».
- Cause : `A/projects/ProjectsViewModel.kt:207` (`else -> project`, sans nom libre).
- Acceptation : deux projets créés l'un après l'autre se distinguent par leur nom.
- Rouge : `Cherche18FichiersCreationTest#theSameDemoOpenedTwiceMakesTwoNames`

### C18-fichiers-28 (grave, perte de travail) : projet illisible : sa « version d'avant » entière n'est pas proposée
- Gestes et vue : les deux fichiers du projet abîmés, la version d'avant intacte : la ligne « illisible » n'offre pas de la reprendre.
- Cause : `PM/ProjectCatalog.kt` (`info` rend `unreadable = true` sans `hasOpening`), `A/projects/ProjectsScreen.kt:396-413`.
- Acceptation : un projet illisible propose sa version d'avant quand elle existe.
- Rouge : `Cherche18FichiersCreationTest#anUnreadableProjectStillOffersItsVersionOfBefore`

### C18-fichiers-29 (grave, vie privée) : un nom de projet qui contient des guillemets « » sort dans le rapport public
- Gestes et vue : projet nommé « Live « nuit » de Marie » : l'issue publique garde « de Marie ».
- Cause : `A/report/LogTail.kt:44` (`«[^»]*»` s'arrête au premier »). Même fichier que 10.
- Acceptation : aucun morceau d'un nom de projet n'apparaît dans un rapport public.
- Rouge : `Cherche18FichiersCreationTest#aNameWithQuotesOfItsOwnIsNeverPublic`

### C18-fichiers-30 (détail) : un .zip raté laisse son demi-fichier
- Gestes et vue : téléphone plein, « Partager le projet » : l'échec est dit, mais le demi-fichier garde la place qui manque.
- Cause : `A/projects/ProjectsViewModel.kt` (près de `:344` et `:360`).
- Acceptation : un envoi raté rend la place qu'il a prise.
- Rouge : `Cherche18FichiersCreationTest#aZipThatFailedLeavesNoHalfFile`

### C18-fichiers-31 (détail) : un nom long coupé au milieu d'un emoji
- Gestes et vue : copier un projet ou garder un son au nom très long finissant par un emoji : le nom finit par « � ».
- Cause : `PM/ProjectCatalog.kt:372,415,423,464`, `PM/MySounds.kt:42,105,107`, `A/library/LibraryScreen.kt:373` (`take` au lieu de `takeWhole`, `PM/DefaultNames.kt:228`).
- Acceptation : un nom raccourci ne montre jamais de signe cassé.
- Rouge : `Cherche18FichiersCreationTest#aCopyNameIsNeverCutThroughAnEmoji`, `Cherche18FichiersMesSonsTest#aNameTooLongIsNeverCutThroughAnEmoji`

### C18-fichiers-32 (gêne) : « Annuler » le téléchargement de la mise à jour : la fenêtre revient
- Gestes et vue : toucher « Annuler » pendant le téléchargement : la fenêtre se rouvre à 20 %.
- Cause : `A/ui/MainViewModel.kt:60-64,79,83` (une avancée déjà partie réécrit l'état après l'arrêt), `A/update/UpdateInstaller.kt:63-73`.
- Acceptation : après « Annuler », la fenêtre reste fermée.
- Rouge : `Cherche18FichiersAnnulerMajTest#cancellingTheDownloadClosesItsWindowForGood`

### C18-fichiers-33 (gêne) : « Pistes séparées » d'une perf : un pad manque sans un mot
- Gestes et vue : le son d'un pad n'est plus lisible : l'appli dit « C'est prêt (fichiers : 1) » pour une perf à deux pads.
- Cause : `A/padlive/PerfShare.kt:166-181` (`?: continue`).
- Acceptation : l'appli nomme le pad qui n'a pas pu être mis dans les fichiers.
- Rouge : `Cherche18FichiersPerfTest#aPadWhoseSoundIsGoneIsSaid`

### C18-fichiers-34 (gêne) : deux exports à la fois : le second prend la notification et « Annuler » du premier
- Gestes et vue : « Pistes séparées » en cours, fermer la feuille, « Partager » le morceau : la notification change de nom ; son « Annuler » n'arrête plus le premier.
- Cause : `A/rhythm/RhythmViewModel.kt:12421-12456` (`startExport` ne regarde jamais `ExportRun.state`), `A/export/ExportService.kt:41-79` (un seul état, un seul arrêt).
- Acceptation : un second export attend ou dit qu'un autre est en cours, comme le fait déjà le Pad Live.
- Rouge : `Cherche18FichiersPerfTest#aSongExportNeverTakesTheNotificationOfThePadsFiles`

### C18-fichiers-35 (grave, perte de travail) : projet abîmé : la copie de secours entière n'est jamais utilisée
- Gestes et vue : les deux fichiers du projet ouvert abîmés, sa copie compacte intacte sur le téléphone : l'appli met le projet de côté et ouvre « Mon premier rythme ».
- Cause : `A/rhythm/ProjectOpening.kt:38-64` (la copie n'est jamais lue) ; le nouveau morceau garde le même identifiant, donc `PM/ProjectStore.kt:58-75` (`mirror`) écrase la copie à la première sauvegarde (lu, pas joué).
- Acceptation : si une copie entière existe, mon morceau revient et l'appli le dit.
- Rouge : `Cherche18FichiersCopieTest#aDamagedProjectComesBackFromItsWholeCopy`

### C18-fichiers-36 (gêne, perte de travail) : un son de synthé annoncé gardé alors qu'il ne l'est pas
- Gestes et vue : stockage plein, « Garder ce son » : « Son gardé dans tes favoris », mais rien n'est écrit ; il manque à la prochaine ouverture.
- Cause : `A/rhythm/RhythmViewModel.kt:10266-10275` (`editFavorites` avale l'échec).
- Acceptation : l'appli ne dit « gardé » que si le son est écrit ; sinon elle dit pourquoi.
- Rouge : `Cherche18FichiersCopieTest#aKeptSoundThatCouldNotBeWrittenIsSaid`

### C18-fichiers-37 (gêne) : Mode retours : une vidéo inachevée est proposée comme une vraie
- Gestes et vue : l'appli tuée pendant qu'elle filme, rouvrir : le fichier sans fin, illisible partout, est la « Vidéo 1 » à envoyer.
- Cause : `A/retours/Retours.kt:85,166,204,300` (l'état « en cours » ne vit qu'en mémoire).
- Acceptation : une vidéo coupée en route n'est pas proposée, ou l'appli dit qu'elle est incomplète.
- Rouge : `Cherche18FichiersRetoursTest#aVideoLeftUnfinishedIsNotOfferedAsAVideo`

## Soupçons

(à venir)

## Vu ailleurs

## Pas regardé

Total : 7 graves, 19 gênes, 11 détails, 0 soupçon
