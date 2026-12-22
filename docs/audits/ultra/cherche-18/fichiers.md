# CHERCHE-18, zone « fichiers »

Code cherché : `3d7ac8d15` (figé). Rien n'est réparé ; chaque test rouge est un fichier neuf. `A/` = `app/src/main/java/com/pocketstudio/app/`, `PM/` = `project-model/src/main/kotlin/com/pocketstudio/model/`.
État : fini (quatre passages ; les deux derniers n'ont rien prouvé de neuf). Relu par des relecteurs neufs : aucun défaut réfuté, un doublon retiré (03), des gravités et des phrases corrigées.
Rejouer : `./gradlew :app:testDebugUnitTest --tests '*Cherche18Fichiers*'` et `:project-model:test --tests '*Cherche18Fichiers*'` (rouges voulus ; les `#control…` sont verts).
Lots écrits : `docs/lots/C18-FICHIERS-1.md` à `C18-FICHIERS-4.md`.

## Défauts prouvés

### C18-fichiers-01 (grave, perte de travail) : la version d'avant la séance revient sans ses sons
- Écran : Mes projets, menu d'un morceau, « Revenir à la version d'avant la séance ».
- Gestes et vue : retirer un son enregistré, quitter, rouvrir le morceau et repartir sans rien enregistrer de neuf (la première sauvegarde remplacerait la version d'avant), puis demander la version d'avant. « Copie faite… », mais le son n'y est pas. Il reste 7 jours dans un dossier caché qu'aucun écran ne montre, puis il est effacé.
- Cause : `A/rhythm/RhythmViewModel.kt:8335-8349` (le ménage ne garde pas les sons de la version d'ouverture), `A/rhythm/PadSamples.kt:54-79` (mis de côté dans `samples-retired`), `PM/ProjectCatalog.kt:80-93` (ne copie que `samples/`).
- Acceptation : la version d'avant la séance s'ouvre et joue tous les sons qu'elle avait ; s'il en manque un, l'appli le dit.
- Rouge : `Cherche18FichiersProjetsTest#theVersionBeforeTheSessionComesBackWithItsSounds`

### C18-fichiers-02 (détail) : la version d'avant la séance oublie son mode
- Écran : Mes projets. La copie ne garde pas le mode d'affichage du morceau, alors que « Dupliquer » le garde.
- Cause : `A/projects/ProjectsViewModel.kt:369-375` (`duplicate` le fait, `:248`, par `ProjectModes.copy`).
- Acceptation : la copie s'ouvre dans le même mode que le morceau.
- Rouge : `Cherche18FichiersProjetsTest#theVersionBeforeTheSessionKeepsTheMode`

### C18-fichiers-03 : retiré, doublon de T17-86
- `docs/lots/REP-BARRES.md` (n° 4) tient déjà « deux versions d'avant portent le même nom ». Non compté. Le test `Cherche18FichiersProjetsTest#twoVersionsOfBeforeHaveTwoNames` peut servir à ce lot.

### C18-fichiers-04 (détail) : un morceau importé prend un nom déjà pris
- Écran : Mes projets. Sauvegarder un morceau en .zip, l'importer sur le même téléphone : deux morceaux jumeaux.
- Cause : `A/projects/ProjectsViewModel.kt:378`, `PM/ProjectCatalog.kt:327` (pas de nom libre).
- Acceptation : le morceau importé prend un numéro si son nom existe déjà.
- Rouge : `Cherche18FichiersProjetsTest#anImportedProjectNeverTakesANameAlreadyThere`

### C18-fichiers-05 (gêne) : le .zip d'un remix sans sa chanson séparée ne le dit pas
- Écran : Mes projets, « Sauvegarder le morceau en .zip », pour un remix dont la chanson séparée manque déjà. Aucun mot : je crois avoir une sauvegarde entière.
- Cause : `PM/ProjectCatalog.kt:288` (ne compte manquants que les sons `sampleFiles` ; ni la chanson, ni les prises, ni les versions), `A/projects/ProjectsViewModel.kt:338`.
- Acceptation : l'appli dit que la chanson n'est pas dans le .zip, avant que je le partage.
- Rouge : `Cherche18FichiersProjetsTest#aZipWithoutItsSeparatedSongSaysSo`

### C18-fichiers-06 (gêne) : un remix importé sans sa chanson est annoncé entier
- Écran : Mes projets, import. « Morceau importé… Touche-le pour l'ouvrir », puis un remix muet.
- Cause : `A/projects/ProjectsViewModel.kt:378` (le message ne regarde que `missingSounds`), `PM/ProjectCatalog.kt` (`importZip` : `moveStems` ne rapporte rien).
- Acceptation : le message d'import dit que la chanson du remix manque.
- Rouge : `Cherche18FichiersProjetsTest#aRemixImportedWithoutItsSongSaysSo`

### C18-fichiers-07 (gêne) : annuler l'installation est dit comme une panne
- Écran : mise à jour, puis « Annuler » dans la fenêtre d'Android : « Mise à jour impossible : INSTALL_FAILED_ABORTED: User rejected permissions ».
- Cause : `A/update/InstallResultReceiver.kt:39-41` (branche `else`, aucun cas pour `STATUS_FAILURE_ABORTED`).
- Acceptation : si j'annule, l'appli ne dit rien ou dit « annulée » ; jamais de texte anglais.
- Rouge : `Cherche18FichiersMiseAJourTest#cancellingTheInstallIsNotSaidAsAFailure`

### C18-fichiers-08 (détail) : une mise à jour ratée parle anglais technique, ou dit « null »
- Écran : mise à jour qui échoue. Le texte brut d'Android est montré ; sans texte, « Mise à jour impossible : null ».
- Cause : la même branche que 07 : les réparer ensemble.
- Acceptation : chaque échec se dit en français simple, avec quoi faire ; jamais le texte d'Android, jamais « null ».
- Rouge : `Cherche18FichiersMiseAJourTest#aFailureWithoutWordsNeverSaysNull`, `#aFailureIsSaidInPlainWords`

### C18-fichiers-09 (gêne) : mise à jour prête pendant mon absence, notifications refusées : rien ne le dit
- Écran : lancer la mise à jour, sortir de l'appli, revenir : aucune fenêtre, aucun mot, la mise à jour attend pour rien.
- Cause : `A/update/InstallResultReceiver.kt:47-51` ; `installUpdate` de `A/ui/MainViewModel.kt` oublie l'état après l'envoi, et rien ne le rattrape au retour.
- Acceptation : à mon retour dans l'appli, elle me dit que la mise à jour attend mon accord et rouvre la confirmation.
- Rouge : `Cherche18FichiersRetourMajTest#anUpdateReadyWhileAwayIsSaidOnTheWayBack` (témoin vert : `#controlAnUpdateReadyInFrontOpensTheConfirmation`)

### C18-fichiers-10 (gêne, vie privée) : un nom de fichier avec une parenthèse sort dans le rapport public
- Écran : signaler un bug. Le ticket prérempli garde `<chemin>(demo Zoulou).wav`, ou `<document>)%20d'un%20soir%20Zoulou.wav` (on peut encore le voir avant d'envoyer).
- Cause : `A/report/LogTail.kt:30` et `:32` (le motif s'arrête à `, ; : ( ) [ ] « » "`). Même fichier que PLANTAGE-NOMS (`docs/lots/REP-RESTES-B.md:8`), autre trou.
- Acceptation : aucun morceau de nom de fichier n'apparaît dans un rapport public, quel que soit le nom ; la cause du plantage reste lisible.
- Rouge : `Cherche18FichiersRapportTest#aFileNameWithABracketOrACommaIsNeverPublic`, `#aDocumentAddressWithABracketIsNeverPublic`

### C18-fichiers-11 (gêne) : un rapport ordinaire emporte le plantage d'un rapport fermé
- Écran : ouvrir le rapport d'un plantage, le fermer, signaler autre chose : le plantage est encore joint. Un bandeau le dit, mais rien ne permet de l'ôter.
- Cause : `A/report/BugReportViewModel.kt:86-102` (`close` garde le plantage, `request` ne l'ôte pas).
- Acceptation : un nouveau rapport ne parle que de ce que je signale, ou me laisse retirer le plantage.
- Attention : la copie en mémoire est la seule qui reste après « Envoyer » du bandeau ; proposer de l'ôter, ne pas l'effacer à la fermeture.
- Rouge : `Cherche18FichiersRapportTest#anOrdinaryReportDoesNotCarryTheCrashOfAReportClosed`

### C18-fichiers-12 (détail, très rare) : le rapport annonce un fichier projet qu'il n'a pas
- Écran : partager un rapport. `report.md` cite `project.json`, le .zip ne l'a pas.
- Cause : `A/report/BugReportViewModel.kt:220-245`.
- Acceptation : le rapport ne cite que les fichiers qu'il contient et dit lequel manque.
- Rouge : `Cherche18FichiersRapportTest#aProjectFileThatCouldNotBeMadeIsNotAnnounced`

### C18-fichiers-13 (détail) : ce que je tape pendant la préparation du rapport est perdu
- Écran : « Partager », puis continuer d'écrire (le champ reste ouvert) : les mots, et une image ajoutée à ce moment, disparaissent. Fenêtre courte.
- Cause : `A/report/BugReportViewModel.kt:245` (l'état entier est remis à neuf).
- Acceptation : les mots tapés pendant la préparation partent avec le rapport ou restent dans le champ.
- Rouge : `Cherche18FichiersRapportTest#wordsTypedWhileTheReportIsPreparedAreNotLost`

### C18-fichiers-14 (gêne, rare) : les morceaux de la sauvegarde du téléphone ne reviennent jamais si le premier essai rate
- Écran : téléphone neuf, Android ramène les copies ; première ouverture avec un stockage plein, je fais de la place, je rouvre : « Mes projets » vide, aucun mot. Les copies sont toujours là : silence, pas destruction.
- Cause : `A/rhythm/ProjectOpening.kt:217-227` (`KEY_SET_UP` posé même après un échec), `PM/ProjectCatalog.kt:172-180` (échec avalé) et `:263-265` (un dossier laissé vide compte comme « connu »).
- Acceptation : dès qu'il y a de la place, mes morceaux reviennent à l'ouverture suivante, et l'appli le dit.
- Rouge : `Cherche18FichiersOuvertureTest#projectsOfTheBackupComeBackOnceThereIsRoomAgain`, `#aProjectOfTheBackupHalfWrittenComesBackOnceThereIsRoomAgain` (témoin vert : `#controlProjectsOfTheBackupComeBack`)

### C18-fichiers-15 (grave, perte de travail) : une liste de sons illisible efface tous les sons de « Ma bibliothèque »
- Écran : « Sons ». La liste est illisible (stockage abîmé, ou erreur de lecture passagère ; pas une écriture coupée, qui est protégée) : la bibliothèque est vide et les sons gardés de plus d'une heure sont effacés du téléphone, sans un mot. Les morceaux gardent leurs propres copies.
- Cause : `PM/MySounds.kt:179-184` (`cleanUp` regarde `writable` avant d'avoir lu la liste, lue en `:196-205`), appelé par `A/library/MySoundLibrary.kt:38`.
- Acceptation : une liste illisible n'efface jamais un son : ils restent sur le téléphone et l'appli le dit.
- Rouge : `Cherche18FichiersMesSonsTest#aDamagedListNeverErasesTheKeptSounds` (témoin vert : `#controlAWholeListKeepsTheSounds`)

### C18-fichiers-16 (détail) : rouvrir « Sons » fait retélécharger le pack en cours d'installation
- Écran : « Tout télécharger », fermer et rouvrir la feuille pendant qu'un pack se déballe : son dossier est balayé, l'installation rate, son .zip est jeté et repart de zéro.
- Cause : `A/library/SoundLibraryViewModel.kt:314-316` (`idle` ignore la file `queue`), `:359-373` (`downloadAll` ne pose jamais `downloading`), `A/library/PackStore.kt:118-126` (le dossier `.part`).
- Acceptation : rouvrir la feuille ne fait jamais retélécharger ce qui l'est déjà.
- Rouge : `Cherche18FichiersBibliothequeTest#openingTheLibraryAgainNeverSpoilsThePackBeingInstalled`

### C18-fichiers-17 (gêne) : un pack raté est effacé par le « C'est prêt » du suivant
- Écran : « Télécharger les sons du style », un pack échoue, le suivant réussit : seul « C'est prêt » reste.
- Cause : `A/library/SoundLibraryViewModel.kt:425-429`.
- Acceptation : à la fin, l'appli nomme ce qui n'a pas pu être téléchargé.
- Rouge : `Cherche18FichiersBibliothequeTest#aPackThatFailedIsStillSaidWhenAnotherGetsThere`

### C18-fichiers-18 (gêne) : dans l'assistant, toucher « Télécharger » pendant « Tout télécharger » ne répond rien
- Écran : « Fais-moi un morceau » pendant que tout se télécharge : le bouton d'un pack est visible, le toucher ne fait rien (dans « Sons », il est caché).
- Cause : `A/library/SoundLibraryViewModel.kt:405` (sortie muette si `queue` existe), `A/library/WizardScreen.kt:509-520`.
- Acceptation : le toucher répond : le pack passe devant, ou l'appli dit qu'il attend son tour.
- Rouge : `Cherche18FichiersBibliothequeTest#aPackAskedWhileAllAreDownloadingIsAnswered`

### C18-fichiers-19 (gêne) : un son renommé qui n'a pas pu s'écrire ne le dit pas
- Écran : « Ma bibliothèque », stockage plein, renommer un son : l'ancien nom revient sans un mot. Pareil (lu) pour changer sa famille ou le supprimer.
- Cause : `A/library/MySoundLibrary.kt:77-79`, `A/library/SoundLibraryViewModel.kt:484-496`.
- Acceptation : si le changement n'a pas pu être gardé, l'appli le dit.
- Rouge : `Cherche18FichiersBibliothequeTest#aRenameThatCouldNotBeWrittenIsSaid`

### C18-fichiers-20 (gêne) : quitter l'assistant pendant qu'il prépare crée quand même le morceau
- Écran : « Créer », puis la croix pendant la préparation (fenêtre courte) : le morceau est créé et s'ouvre après coup.
- Cause : `A/library/SoundLibraryViewModel.kt:1047` (`closeWizard` n'arrête pas le travail de `:1227-1251`), reçu en `A/ui/AppRoot.kt:951-964`.
- Acceptation : si je quitte, aucun morceau n'est créé ni ouvert.
- Rouge : `Cherche18FichiersBibliothequeTest#leavingTheAssistantWhileItPreparesCreatesNoSong`

### C18-fichiers-21 (détail) : Mode retours : la vidéo 10 passe avant la 2
- Écran : envoi des retours, onze vidéos : 1, 10, 11, 2, 3…
- Cause : `A/retours/Retours.kt:204` (tri par nom, numéro sans zéro devant : `A/retours/SegmentMuxer.kt:14`).
- Acceptation : les vidéos sont dans l'ordre où je les ai filmées.
- Rouge : `Cherche18FichiersRetoursTest#theTenthVideoIsNotTheSecond`

### C18-fichiers-22 (gêne) : Mode retours : les notes de deux enregistrements renvoient à la même « Vidéo 1 »
- Écran : deux enregistrements, une note dans chacun : les deux notes disent « Vidéo 1 » ; la feuille d'envoi, elle, numérote par rang dans la liste. Seules la date et l'heure de la note les départagent.
- Cause : `A/retours/Retours.kt:240-257` (la numérotation repart à 1), `A/retours/RetoursUi.kt` (près de `:345`, rang de la liste, .zip compté).
- Acceptation : le numéro de vidéo d'une note est celui que montre la feuille d'envoi.
- Rouge : `Cherche18FichiersRetoursTest#notesOfTwoRecordingsNameTwoVideos`

### C18-fichiers-23 (gêne) : Mode retours : le fichier de notes qui n'a pas pu se faire n'est pas dit
- Écran : stockage plein, ouvrir l'envoi. Sans vidéo : « Rien à envoyer ». Avec une vidéo : pas de fichier de notes, aucun mot, et « Tout effacer » peut jeter des notes jamais envoyées.
- Cause : `A/retours/Retours.kt:213`, `A/retours/RetoursUi.kt:341,362`.
- Acceptation : l'appli dit que les notes n'ont pas pu être préparées, avant tout effacement.
- Rouge : `Cherche18FichiersRetoursTest#aNotesFileThatCannotBeMadeIsSaid`

### C18-fichiers-24 (détail) : Mode retours : « Note enregistrée » alors qu'elle n'est pas écrite
- Écran : stockage plein, écrire une note, « OK » : l'appli dit qu'elle est enregistrée. Elle ne vit qu'en mémoire : perdue si l'appli se ferme avant l'envoi.
- Cause : `A/retours/Retours.kt:182-193`, `A/retours/RetoursUi.kt:154`.
- Acceptation : si la note n'a pas pu être gardée, l'appli le dit et mes mots restent.
- Rouge : `Cherche18FichiersRetoursTest#aNoteThatCouldNotBeWrittenIsSaid`

### C18-fichiers-25 (gêne) : le nom tapé pour un morceau abandonné est donné au projet suivant
- Écran : « Fais-moi un morceau », taper « Pour Marie », quitter, puis dans les 15 minutes ouvrir un Live, un remix ou une mission : il s'appelle « Pour Marie ». (« Nouveau projet » n'est pas touché.)
- Cause : `A/library/SoundLibraryViewModel.kt:1047` (`closeWizard` n'oublie pas le nom), `A/projects/ProjectsViewModel.kt:203,225,500-519`, demandé en `A/projects/NewProjectPage.kt:190`.
- Acceptation : un nom tapé puis abandonné ne sert à aucun autre projet.
- Rouge : `Cherche18FichiersCreationTest#aNameTypedForAnAbandonedSongIsNotGivenToAnotherProject` (passe par `closeWizard()` : réparer dans `AppRoot` seul ne le verdit pas)

### C18-fichiers-26 (détail) : téléphone plein : la création le dit en anglais technique
- Écran : « Nouveau projet impossible (write failed: ENOSPC (No space left on device)). »
- Cause : `A/projects/ProjectsViewModel.kt` (près de `:456`, `e.message` au lieu de `forUser()`, `A/report/ErrorText.kt:15-22`).
- Acceptation : l'appli dit en français que le téléphone est plein.
- Rouge : `Cherche18FichiersCreationTest#aFullPhoneIsSaidInPlainWords`

### C18-fichiers-27 (détail) : la même démo ouverte deux fois donne deux projets du même nom
- Écran : accueil, puis Mes projets : deux lignes identiques. Contraire à `docs/DECISIONS.md:348` ; piste pour la « troisième carte non trouvée » de T17-86.
- Cause : `A/projects/ProjectsViewModel.kt:207` (`else -> project`, sans nom libre).
- Acceptation : deux projets créés l'un après l'autre se distinguent par leur nom.
- Rouge : `Cherche18FichiersCreationTest#theSameDemoOpenedTwiceMakesTwoNames`

### C18-fichiers-28 (gêne) : projet illisible : sa version d'avant, entière, n'est pas proposée
- Écran : Mes projets, les deux fichiers du projet abîmés, la version d'avant intacte : la ligne « illisible » n'offre pas de la reprendre. Rien n'est effacé.
- Cause : `PM/ProjectCatalog.kt:49` (`info` rend `unreadable` sans `hasOpening`), `A/projects/ProjectsScreen.kt:396-413`.
- Acceptation : un projet illisible propose sa version d'avant quand elle existe.
- Rouge : `Cherche18FichiersCreationTest#anUnreadableProjectStillOffersItsVersionOfBefore`

### C18-fichiers-29 (gêne, vie privée) : un nom de projet qui contient des guillemets « » sort dans le rapport public
- Écran : signaler un bug, projet nommé « Live « nuit » de Marie » : le ticket garde « de Marie ».
- Cause : `A/report/LogTail.kt:44` (`«[^»]*»` s'arrête au premier »). Même fichier que 10 : les réparer ensemble.
- Acceptation : aucun morceau d'un nom de projet n'apparaît dans un rapport public.
- Rouge : `Cherche18FichiersCreationTest#aNameWithQuotesOfItsOwnIsNeverPublic`

### C18-fichiers-30 (détail) : un .zip raté laisse son demi-fichier
- Écran : téléphone plein, « Partager le projet » : l'échec est dit, mais le demi-fichier garde la place qui manque.
- Cause : `A/projects/ProjectsViewModel.kt` (près de `:344`, chemin du test ; près de `:360`, celui de l'écran, lu).
- Acceptation : un envoi raté rend la place qu'il a prise.
- Rouge : `Cherche18FichiersCreationTest#aZipThatFailedLeavesNoHalfFile`

### C18-fichiers-31 (détail) : un nom long coupé au milieu d'un emoji
- Écran : copier un projet ou garder un son au nom très long finissant par un emoji : le nom finit par « � ».
- Cause : `PM/ProjectCatalog.kt:372,415,423,464` et `NewProjectName.ask` (31a) ; `PM/MySounds.kt:42,105,107`, `A/library/LibraryScreen.kt:373` (31b) : `take` au lieu de `takeWhole` (`PM/DefaultNames.kt:228`, règle de `docs/DECISIONS.md:1237`).
- Acceptation : un nom raccourci ne montre jamais de signe cassé.
- Rouge : 31a `Cherche18FichiersCreationTest#aCopyNameIsNeverCutThroughAnEmoji` ; 31b `Cherche18FichiersMesSonsTest#aNameTooLongIsNeverCutThroughAnEmoji`

### C18-fichiers-32 (gêne) : « Annuler » le téléchargement de la mise à jour : la fenêtre revient
- Écran : toucher « Annuler » pendant le téléchargement : la fenêtre se rouvre à 20 %.
- Cause : `A/ui/MainViewModel.kt:60-64,79,83` (une avancée déjà partie réécrit l'état après l'arrêt), `A/update/UpdateInstaller.kt:63-73`.
- Acceptation : après « Annuler », la fenêtre reste fermée.
- Rouge : `Cherche18FichiersAnnulerMajTest#cancellingTheDownloadClosesItsWindowForGood`

### C18-fichiers-33 (gêne) : « Pistes séparées » d'une perf : un pad manque sans un mot
- Écran : Pad Live. Le son d'un pad n'est plus lisible : « C'est prêt (fichiers : 1) » pour une perf à deux pads.
- Cause : `A/padlive/PerfShare.kt:166-181` (`?: continue`).
- Acceptation : l'appli nomme le pad qui n'a pas pu être mis dans les fichiers.
- Rouge : `Cherche18FichiersPerfTest#aPadWhoseSoundIsGoneIsSaid`

### C18-fichiers-34 (gêne) : deux exports à la fois : le second prend la notification et « Annuler » du premier
- Écran : « Pistes séparées » du Pad Live en cours, fermer la feuille, exporter le morceau depuis la carte du Mix : la notification change de nom, son « Annuler » n'arrête plus le premier, et la fin de l'un éteint celle de l'autre. Fenêtre courte.
- Cause : `A/rhythm/RhythmViewModel.kt:12421-12456` (`startExport` ne regarde pas `ExportRun.state`), `A/export/ExportService.kt:41-79` (un seul état, un seul arrêt), `A/padlive/PadLiveRoute.kt:199-202` (fermer n'arrête pas le travail).
- Acceptation : un second export attend ou dit qu'un autre est en cours, comme le fait déjà le Pad Live.
- Rouge : `Cherche18FichiersPerfTest#aSongExportNeverTakesTheNotificationOfThePadsFiles`

### C18-fichiers-35 (gêne, rare) : projet abîmé : la copie de secours entière n'est jamais utilisée
- Écran : ouverture de l'appli. Le projet ouvert est illisible (ses trois fichiers), sa copie compacte est intacte : l'appli le met de côté et ouvre « Mon premier rythme ».
- Cause : `A/rhythm/ProjectOpening.kt:38-64` (la copie n'est jamais lue) ; le nouveau morceau garde le même identifiant, donc `PM/ProjectStore.kt:58-75` (`mirror`) écrase la copie à la première sauvegarde (lu, pas joué).
- Acceptation : si une copie entière existe, mon morceau revient et l'appli le dit.
- Rouge : `Cherche18FichiersCopieTest#aDamagedProjectComesBackFromItsWholeCopy`

### C18-fichiers-36 (gêne, perte de travail) : un son de synthé annoncé gardé alors qu'il ne l'est pas
- Écran : synthé, stockage plein, « Garder ce son » : « Son gardé dans tes favoris », mais rien n'est écrit ; il manque à la prochaine ouverture. Vaut pour tous les favoris.
- Cause : `A/rhythm/RhythmViewModel.kt:10266-10275` (`editFavorites` avale l'échec), annoncé avant l'écriture en `:1559` et `:1581`.
- Acceptation : l'appli ne dit « gardé » que si le son est écrit ; sinon elle dit pourquoi.
- Rouge : `Cherche18FichiersCopieTest#aKeptSoundThatCouldNotBeWrittenIsSaid`

### C18-fichiers-37 (gêne) : Mode retours : une vidéo inachevée est proposée comme une vraie
- Écran : l'appli tuée pendant qu'elle filme, rouvrir : le dernier morceau, sans fin et illisible partout, est proposé à l'envoi.
- Cause : `A/retours/Retours.kt:85,166,204,300` (l'état « en cours » ne vit qu'en mémoire).
- Acceptation : une vidéo coupée en route n'est pas proposée, ou l'appli dit qu'elle est incomplète.
- Rouge : `Cherche18FichiersRetoursTest#aVideoLeftUnfinishedIsNotOfferedAsAVideo`

### C18-fichiers-38 (gêne) : un fichier dit « dans Mes fichiers » n'y est pas
- Écran : téléphone presque plein (la copie dans Musique rate). (a) la fin de « Prêt à partager ? » ; (b) « Partager mon morceau », puis fermer le menu d'Android sans choisir : « Pas envoyé. Le fichier est dans Mes fichiers : … », et « Voir mes fichiers » ouvre une liste où il n'est pas.
- Cause : `A/export/ExportService.kt:88-92` (`exportDoneText`, `inMusic` faux), `A/export/ShareSheet.kt:1191-1195` ; `A/export/ShareSongUi.kt:80,207-209` (`shareBack` ne reçoit pas `savedInMusic`, connu en `:64`).
- Acceptation : si la copie a échoué, l'appli ne dit jamais « Mes fichiers » ; elle dit de garder le fichier par le menu de partage, et ne propose pas « Voir mes fichiers ».
- Tests anciens remplacés : `ExportDoneShowsFileTest` (cas `inMusic=false`) et `ShareNotSentTest#backWithNothingSentSaysSoOnce`. Modèle déjà honnête : `zipSavedLines` (`A/export/SaveProjectZip.kt`).
- Rouge : `Cherche18FichiersPartageTest#aFileSaidInMyFilesIsThere` (a), `#aSongNotSentIsNotSaidInMyFilesEither` (b ; une réparation qui ajoute un paramètre à `shareBack` adapte cet appel)

### C18-fichiers-39 (détail) : « Partager » ouvre le menu d'Android sur un fichier disparu
- Écran : exporter le morceau, ne rien changer, attendre plus d'une heure sans fermer l'appli, faire une vidéo ou les pistes d'une perf (elles balaient les vieux exports), revenir au Mix, « Partager ».
- Cause : `A/export/WavExporter.kt:108-137` (`share` ne vérifie pas que le fichier existe) ; même trou, lu, en `A/export/video/VideoSheet.kt:234`.
- Acceptation : si le fichier n'est plus là, l'appli le dit à l'écran et propose de refaire l'export (ou envoie la copie de Musique) ; jamais un menu sur un fichier disparu, jamais un bouton muet. (Piège : rendre `false` verdit le test, mais `A/ui/AppRoot.kt:3778-3784` ne fait alors qu'écrire au journal.)
- Rouge : `Cherche18FichiersPartageTest#aFileGoneSinceIsNotOfferedToTheOtherApp`

## Soupçons
Lus, jamais joués : aucun ne compte comme défaut.
1. Vidéo : le texte de fin peut dire une copie dans Musique qui a raté (`A/export/video/VideoSheet.kt:152`, `VideoExport.kt:210`).
2. Pad Live touché avant la lecture de la liste : un second projet « Live » (`A/ui/AppRoot.kt:1883-1893`).
3. « Fermé deux fois en ouvrant » dit à tort (`A/rhythm/ProjectOpening.kt`, `RESCUE_AFTER = 2`), peut-être voulu.
4. Simple ou Pro choisi dans Réglages sans effet sur le morceau suivant (`A/ui/AppRoot.kt:4377`, `:2078`), peut-être voulu.
5. Un projet importé perd son mode ; un .zip refait avec un dossier autour est refusé (`PM/ProjectCatalog.kt`, `importZip`).
6. Chanson d'un remix importé : une cible déjà là, même partielle, est gardée ; un `renameTo` raté est ignoré (`PM/ProjectCatalog.kt:388-398`).
7. Corbeille : une copie coupée laisse une entrée partielle ; un projet restauré sous un autre identifiant perd journaux et mode (`PM/ProjectCatalog.kt`, `delete`, `restore`).
8. `CurrentProject.takeDeleteLater` oublie la demande avant d'avoir effacé.
9. Deux prises en attente à l'ouverture : le second message remplace le premier (`ProjectOpener`).
10. Un fichier de plantage illisible lu sans garde au démarrage (`CrashReporter.pendingCrash`, `A/ui/MainViewModel.kt:27`).
11. Un plantage Kotlin cache un plantage natif ; `JournalFiles.startSession` remplace le journal précédent.
12. L'écoute d'un pack ignore l'adresse de rechange (`A/library/PackStore.kt`, `preview`).
13. Deux téléchargements à la fois du même fichier écrivent le même `.part` (`A/download/VerifiedDownload.kt`).
14. Deux exports dans la même seconde ont le même nom (`WavExporter.newFile`).
15. Un morceau nommé seulement en emojis s'exporte « pocket-studio », l'ancienne marque.
16. Fin de copie dans Musique (`IS_PENDING=0`) non vérifiée : fichier invisible annoncé gardé (`copyInto`).
17. « Sauvegarder en .zip » : l'état « gardé » se perd à la rotation (`A/export/SaveProjectZip.kt`, `remember`).
18. Menu de partage qui ne s'ouvre pas : rien n'est dit (`ShareSongUi.kt`, `VideoSheet.kt:234`, `MyExports`).
19. « Mes fichiers » : une lecture ratée se lit « Rien ici » ; les fichiers d'une installation précédente n'y sont pas.
20. Texte d'erreur brut dans « Le morceau n'a pas pu être préparé (…) » (`SoundLibraryViewModel.kt:1248,1289`) et « Ce son n'a pas pu être gardé (…) » (`RhythmViewModel.kt:3139,3179`).
21. Étiquettes d'un M4A : le fichier entier passe en mémoire (`Metadata.tag`) ; tonalité « Abm » mal lue (`keyOf`).
22. Renommer un projet qui disparaît pendant ce temps : la fenêtre se ferme sans un mot (`ProjectsScreen.kt`).
23. Mode retours : « Arrêter » sans enregistreur vivant (`RetoursService`, `ACTION_STOP`).
24. Une piste que j'ai nommée « Bass » ou « Voice » est traduite à l'écran (`DefaultNames.shown`).
25. Son gardé abîmé ou absent : toucher sa tuile ne fait rien et ne dit rien (`A/library/MySoundsOnKeys.kt`).
26. Un WAV plus court que son en-tête : conversion en M4A ou FLAC arrêtée par une erreur brute (`WavPcm.open`).
27. Plusieurs pistes exportées : une seule copie ratée fait dire que rien n'est dans Musique (`RhythmViewModel.kt:12692,12703`).

## Vu ailleurs
- `rythme` et `notes` : 34 et 36 sont causés dans `A/rhythm/RhythmViewModel.kt` ; tous les favoris (synthé, acid) ont le trou de 36.
- `live` : 33 et 34 passent par `A/padlive/PerfShare.kt` et `PadLiveRoute.kt`.
- `morceau` : la carte d'export du Mix est une des entrées de 34 et de 39.

## Pas regardé
- `settings/GuideDialog.kt`, `Notation.kt`, `FoldPrefs.kt`, `LanguagePicker.kt` ; `SongGuide.kt` survolé seulement.
- Tout ce qui demande un vrai téléphone : MediaCodec (vidéo, M4A, FLAC), stockage vraiment plein, appel entrant, messages d'Android quand les notifications sont refusées (09), durée réelle des fenêtres courtes (13, 20, 34).
- Si l'écran Remix dit déjà, avant l'export, que la chanson manque (05).
- La CI n'a pas été lancée (interdit de la fiche) : seuls les tests `Cherche18Fichiers*` ont été joués, un par un.

Total : 2 graves, 23 gênes, 13 détails, 27 soupçons
