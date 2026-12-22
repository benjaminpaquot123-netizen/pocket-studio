# CHERCHE-18, zone « remix »

Code cherché : `3d7ac8d15` (paquets `remix`, `record`, `analysis`, `generate`). Tests rouges neufs, dans
`app/src/test/java/com/pocketstudio/app/`. Rien n'est réparé. Tous les défauts ont été relus par une relecture neuve (le 13, réfuté, est sorti de la liste : l'écran n'a pas ce bouton « Annuler »). Chemins courts : `remix/…` = `app/src/main/java/com/pocketstudio/app/remix/…`,
`PM/…` = `project-model/src/main/kotlin/com/pocketstudio/model/…`.

## Défauts prouvés

### C18-remix-01 (gêne) : « Mesures » s'arrête à la 64e mesure
- Écran : « Découper la chanson ». Gestes : chanson de 100 mesures vue en entier, menu, « Mesures ».
- On voit : les 64 premières mesures coupées, plus rien après, aucun mot.
- Cause : `PM/SongCuts.kt:311` (`Cuts.bars` s'arrête à `MAX_PIECES`), `remix/CutModel.kt:317`.
- Acceptation : « Quand je coupe une longue chanson en mesures, elle est coupée jusqu'à la fin, ou l'écran me dit où il s'est arrêté et pourquoi. »
- Test : `Cherche18RemixPlafondTest#barsOnALongSongReachItsEndOrSayTheyStop`

### C18-remix-02 (grave) : recouper le début fait disparaître les bouts de la fin
- Écran : « Découper la chanson ». Gestes : 60 bouts, zoom sur les 8 premières mesures, « Attaques » (32 bouts trouvés).
- On voit : le début est recoupé ; hors de l'écran, les 20 derniers bouts de la chanson ont disparu, aucun mot (de l'atelier aussi). ↶ les rend tant que la découpe reste ouverte, mais rien ne dit qu'il le faut.
- Cause : `PM/SongCuts.kt:173` (`ordered` jette ce qui dépasse 64, depuis la fin), appelé par `replaceIn` `:271`.
- Acceptation : « Quand je recoupe un passage, mes bouts des autres passages restent ; s'il y en a trop, l'écran le dit et ne jette rien. »
- Test : `Cherche18RemixPlafondTest#attacksOnTheBeginningKeepTheEndsPieces`

### C18-remix-03 (gêne) : « Couper ici » muet au 65e bout
- Écran : « Découper la chanson ». Gestes : 64 bouts, tête au milieu de l'un, « Couper ici ».
- On voit : rien, aucun mot.
- Cause : `PM/SongCuts.kt:187` ; `remix/CutScreen.kt:737` ignore la réponse de `cutHere`.
- Acceptation : « Couper ici coupe, ou me dit que la piste a déjà 64 bouts. »
- Test : `Cherche18RemixPlafondTest#aCutWithSixtyFourPiecesIsMadeOrRefusedInWords`

### C18-remix-04 (gêne) : « Couper ici » muet alors que la tête est dans une phrase
- Écran : « Découper la chanson », aimant « Au temps ». Gestes : tête près de la fin d'une phrase qui finit entre deux temps, « Couper ici ».
- On voit : rien, aucun mot : le temps le plus proche tombe dans le silence d'après.
- Cause : `remix/CutModel.kt:220` (`stuck(at)` sans vérifier qu'il reste dans le bout), `remix/CutScreen.kt:737`.
- Acceptation : « Quand la tête est dans un bout, Couper ici coupe ce bout, ou me dit pourquoi non. »
- Test : `Cherche18RemixOutilsTest#cutHereInsideAPhraseCutsThatPhraseOrSaysWhyNot`

### C18-remix-05 (détail) : « Couper ici » dans un silence ne dit rien
- Écran : « Découper la chanson ». Gestes : tête entre deux phrases, « Couper ici ».
- On voit : le bouton s'enfonce, rien ne bouge, aucun mot.
- Cause : `remix/CutScreen.kt:737` (réponse `false` de `cutHere` ignorée).
- Acceptation : « Si je coupe là où il n'y a pas de bout, l'écran me le dit. »
- Test : `Cherche18RemixOutilsTest#aToolInTheSilenceBetweenTwoPhrasesSaysWhyNothingHappens`

### C18-remix-06 (gêne) : « Début » et « Fin » laissent un bout de 50 ms
- Écran : « Découper la chanson », aimant « Au temps ». Gestes : phrase qui commence ou finit entre deux temps, tête dedans près de ce bord, « Fin » (ou « Début »).
- On voit : la phrase devient une miette de 50 ms.
- Cause : `remix/CutModel.kt:226` et `:233` (temps le plus proche hors du bout), `PM/SongCuts.kt:200` et `:209` (`coerceIn` au minimum).
- Acceptation : « Fin et Début posent le bord là où est la tête ou sur un temps à l'intérieur du bout, jamais une miette. »
- Tests : `Cherche18RemixOutilsTest#endOnAPhraseOffTheBeatNeverLeavesASliver`, `#startNearTheEndOfAPhraseOffTheBeatNeverLeavesASliver`

### C18-remix-07 (gêne) : ↶ défait la coupe d'une autre piste, sans qu'on le voie
- Écran : « Découper la chanson ». Gestes : couper la voix, passer sur la batterie, ↶.
- On voit : rien ne bouge sur la batterie ; la coupe de la voix est perdue. Si la batterie s'ouvrait pour la première fois, ses premières coupes et « Un bout » disparaissent aussi, et ne reviennent pas tant qu'on reste sur elle.
- Cause : `remix/CutModel.kt:202` et `:471` (une seule histoire pour les quatre pistes, la piste montrée ne suit pas).
- Acceptation : « ↶ défait ce que je vois, ou me ramène sur la piste où il défait. »
- Test : `Cherche18RemixOutilsTest#undoWhileTheDrumsAreShownNeverUndoesTheVoiceUnseen`, `#undoWhileTheDrumsAreShownKeepsTheirFirstCuts`

### C18-remix-08 (détail) : une boucle rognée hors du temps se dit toujours « boucle »
- Écran : « Découper la chanson ». Gestes : « Boucle », aimant sur « Libre », « Fin » entre deux temps.
- On voit : le signe ⟲ reste sur un bout qui ne tombe plus juste.
- Cause : `PM/SongCuts.kt:197`, `:206`, `:243` (gardent `loop = true`, alors que `split` et `replaceIn` l'enlèvent).
- Acceptation : « Un bout marqué boucle fait un nombre entier de temps. »
- Test : `Cherche18RemixOutilsTest#aLoopWhoseEndIsMovedOffTheBeatNoLongerSaysLoop`

### C18-remix-09 (gêne) : deux coupes automatiques de suite : la plus lente gagne
- Écran : « Découper la chanson ». Gestes : « Phrases », puis « Mesures » avant la fin de la recherche.
- On voit : les mesures, puis les phrases les remplacent alors que le menu dit « Mesures ».
- Cause : `remix/CutScreen.kt:242` (`autoCut` n'arrête pas la recherche d'avant, ne compare que la piste).
- Acceptation : « La dernière découpe demandée est celle que je garde. »
- Test : `Cherche18RemixCoupesPresseesTest#theLastAutoCutAskedIsTheOneKept`

### C18-remix-10 (gêne) : une coupe faite à la main pendant la première recherche est effacée
- Écran : « Découper la chanson », piste jamais coupée, mode « Phrases », « Mesures » ou « Attaques » (« Couper ici » n'est pas montré en « Un bout »). Gestes : « Couper ici » pendant que l'appli cherche.
- On voit : la coupe apparaît, puis disparaît quand les coupes automatiques arrivent.
- Cause : `remix/CutScreen.kt:263-275`, `remix/CutModel.kt:257` (`firstCuts` remplace sans regarder ce qui a été fait entre-temps).
- Acceptation : « Ce que je coupe pendant que l'appli cherche reste. »
- Test : `Cherche18RemixCoupesPresseesTest#aCutMadeByHandWhileTheFirstCutsAreSoughtStays`

### C18-remix-11 (gêne) : « Mettre à jour aussi » écrase un autre son du pad
- Écran : « Découper la chanson » (retouche d'un bout). Gestes : bout envoyé sur le pad live 5 ; dans un autre projet (ou après avoir mis « Mon solo » sur ce pad), « Mettre à jour aussi ».
- On voit : « Mon solo » est remplacé, sans question ; le message dit « Mis à jour », pas qu'un autre son est parti. ↶ le rend.
- Cause : `remix/StemBoardRouter.kt:345` (branche `LivePads` : ne regarde pas ce que le pad contient) ; `PM/CutShelf.kt:44` (l'usage ne dit pas de quel projet).
- Acceptation : « Mettre à jour ne remplace que ce même bout ; si le pad tient autre chose, on me demande. »
- Test : `Cherche18RemixEnvoisTest#anUpdateNeverCoversAnotherSoundOnThePad`

### C18-remix-12 (gêne) : plusieurs bouts, pads presque pleins : la question n'en garde qu'un
- Écran : « Découper la chanson ». Gestes : cocher 5 bouts, « Sur un pad », 2 pads libres.
- On voit : 2 posés, puis « quel pad ? » pour le seul dernier bout ; les deux autres sont oubliés sans un mot.
- Cause : `remix/StemBoardRouter.kt:513` (`sendPieces` : une route par bout), `:620` (`ask` écrase la question d'avant).
- Acceptation : « Tous les bouts sans pad libre me sont demandés, ou l'appli me dit combien n'ont pas trouvé de place. »
- Test : `Cherche18RemixEnvoisTest#morePiecesThanEmptyPadsAsksForAllTheOnesLeft`

### C18-remix-14 (détail) : plusieurs bouts « Dans le morceau » : l'atelier ne dit pas où ils sont
- Écran : « Découper la chanson », puis atelier. Gestes : cocher deux bouts, « Dans le morceau », ouvrir l'atelier.
- On voit : aucune marque sur ces deux bouts ; un bout mis seul a la sienne.
- Cause : `remix/StemBoardRouter.kt:528-547` (pas de `use`, contrairement à un seul bout, `:281-299`).
- Acceptation : « Plusieurs bouts mis dans le morceau ont dans l'atelier la même marque qu'un seul. »
- Test : `Cherche18RemixEnvoisTest#severalPiecesInTheSongSayWhereInTheWorkshop`

### C18-remix-15 (gêne) : la chanson choisie juste après « Annuler » est jetée
- Écran : Remix. Gestes : « Annuler » pendant une séparation, puis choisir une autre chanson tout de suite.
- On voit : « Un téléchargement de modèle est en cours : réessaie quand il sera fini. » alors qu'il n'y en a pas ; à la fin de l'ancienne passe, plus rien : la nouvelle chanson n'est jamais séparée.
- Cause : `remix/RemixScreen.kt:769` dit « annulé » aussitôt, mais `remix/SeparationService.kt:95` (`running`) reste vrai jusqu'à la fin de la passe ; la branche « else » jette la demande.
- Acceptation : « Après Annuler, je choisis une autre chanson et elle se sépare ; s'il faut attendre, l'écran dit pourquoi, avec la vraie raison. »
- Tests : `Cherche18RemixSeparationTest#aSongChosenRightAfterCancelIsNotAnsweredWithAModelDownload`, `Cherche18RemixSeparationTest#aSongChosenRightAfterCancelIsSeparatedOnceThePassEnds`

### C18-remix-16 (gêne) : la suppression d'une chanson peut être refusée sans un mot
- Écran : Remix. Gestes : mettre la chanson A dans le morceau, la remplacer par la chanson B (ou l'enlever avec ↶), puis poubelle de A, « Supprimer » (dans les 24 h). « Retirer du morceau », lui, ne bloque pas.
- On voit : la fenêtre promet l'effacement, se ferme, et la chanson est toujours là ; rien n'est dit.
- Cause : `remix/RemixViewModel.kt:222` (le refus ne va qu'au journal), `remix/StemStore.kt:182-184` (chanson épinglée 24 h, ou un projet illisible) ; la fenêtre ne regarde que les projets (`remix/RemixScreen.kt`, `DeleteStemsDialog`). Même chemin depuis l'atelier (non joué).
- Acceptation : « Quand une chanson ne peut pas être supprimée, l'écran me dit pourquoi et quand elle pourra l'être. »
- Test : `Cherche18RemixPageTest#aSongThatCannotBeDeletedYetSaysWhy`

### C18-remix-17 (gêne) : « Mesure suivante » continue après la fin de la chanson
- Écran : Remix, départ dans la chanson. Gestes : chanson de dix mesures, toucher « Mesure suivante » quinze fois.
- On voit : « mesure 16 » d'une chanson de dix mesures ; la chanson devient muette dans le morceau, aucun mot.
- Cause : `remix/RemixScreen.kt:851` (bouton toujours actif), `rhythm/RhythmViewModel.kt:6926` (limite de 999, pas la longueur de la chanson).
- Acceptation : « Le départ s'arrête à la dernière mesure de la chanson, ou l'écran me dit que la chanson est finie à cet endroit. »
- Test : `Cherche18RemixDepartTest#theSongsStartStopsAtItsLastBarOrSaysTheSongIsOver`

### C18-remix-18 (gêne) : « Supprimer le modèle » efface tout de suite, sans question
- Écran : Générer un son. Gestes : un toucher sur « Supprimer le modèle (libère N Mo) ».
- On voit : le modèle est effacé ; il faut retélécharger plusieurs centaines de Mo.
- Cause : `generate/GenerateScreen.kt:147`, `generate/GenerateViewModel.kt:98`.
- Acceptation : « Avant d'effacer un gros téléchargement, l'appli me demande si je suis sûr. »
- Test : `Cherche18RemixGenererTest#deletingTheSoundModelAsksFirst`

### C18-remix-19 (gêne) : « Jeter ce son » perd le son fabriqué, sans retour
- Écran : Générer un son. Gestes : un toucher sur « Jeter ce son », sous « Pad live » et « Piste audio ».
- On voit : le son, long à fabriquer, disparaît ; ni question, ni « Annuler ».
- Cause : `generate/GenerateScreen.kt:246`, `generate/GenerateViewModel.kt:171`.
- Acceptation : « Si je jette un son par erreur, je peux le reprendre, ou l'appli m'a demandé avant. »
- Test : `Cherche18RemixGenererTest#throwingTheSoundAwayAsksFirst`

### C18-remix-20 (gêne) : un bout repris avec ↶ ne peut plus être reposé si un autre a pris sa place
- Écran : découpe, tableau des pistes, atelier. Gestes : poser le bout A sur un pad, ↶ de l'appli, poser le bout B (même nom « Voix 1 », même pad), puis reposer A.
- On voit : « « Voix 1 » est déjà sur le pad live 1 : pas de copie. » alors que A n'est sur aucun pad ; A reste refusé tant que B est là.
- Cause : `remix/StemBoardRouter.kt:376-377` (`alreadyOnLivePad` ne compare que le pad et le nom ; `onLivePads` n'oublie jamais un envoi annulé), appelé à la ligne 247.
- Acceptation : « Un bout que j'ai annulé se repose quand je veux ; “déjà sur le pad” ne se dit que si ce son y est vraiment. »
- Test : `Cherche18RemixRenvoiTest#aPieceTakenBackCanBePutAfterAnotherOne`

### C18-remix-21 (détail) : un bout muet refusé est dit « Déjà sur un pad »
- Écran : découpe. Gestes : « Sur un pad » sur un bout muet, puis encore « Sur un pad ».
- On voit : d'abord « Ce bout de la piste est muet : rien n'a été posé. », puis la question « Déjà sur un pad » : c'est faux.
- Cause : `remix/CutScreen.kt:1053-1054` (l'envoi est noté avant d'avoir réussi), `remix/PadPick.kt:146-155` (seul un choix de pad fermé efface la note).
- Acceptation : « Un envoi refusé ne compte pas : l'appli ne me dit pas que le bout est déjà sur un pad. »
- Test : `Cherche18RemixRenvoiTest#aSilentPieceRefusedIsNotSaidToBeOnAPad`

### C18-remix-22 (détail) : « Découper la voix en phrases » laisse des phrases sans le dire
- Écran : tableau des pistes, voix. Gestes : « Découper la voix en phrases » sur une voix de douze phrases.
- On voit : « 8 phrases sur les pads 9 à 16. » ; les quatre phrases les plus courtes manquent, aucun mot.
- Cause : `remix/StemEditor.kt:136-139` (`take(max)`), `remix/StemBoardRouter.kt:673-685` (`left` ne compte que les phrases sans pad libre, pas celles au-delà de huit).
- Acceptation : « S'il y a plus de phrases que de pads, le message dit combien sont restées de côté. »
- Test : `Cherche18RemixRenvoiTest#phrasesLeftOutAreSaid`

### C18-remix-23 (détail) : l'écoute d'un long passage s'arrête à une minute sans le dire
- Écran : tableau des pistes. Gestes : choisir 90 secondes, « Écouter ».
- On voit : le son s'arrête à 60 s ; avec « Boucle », seule la première minute tourne ; aucun mot. L'envoi est coupé au même endroit, pour une autre raison : C18-remix-204.
- Cause : `remix/StemBoardRouter.kt:169-170` et `:749` (`PLAY_MAX_SECONDS`, limite de mémoire voulue, jamais dite).
- Acceptation : « J'entends tout le passage choisi, ou l'écran me dit que l'écoute s'arrête à une minute. »
- Test : `Cherche18RemixRenvoiTest#aLongStretchIsHeardToItsEndOrTheScreenSaysNo`

### C18-remix-24 (gêne) : « Mettre à jour aussi » disparaît même quand la mise à jour a été refusée
- Écran : découpe, bout retouché depuis l'atelier et posé sur un pad. Gestes : bouger la fin du bout, « Mettre à jour aussi » pendant qu'un autre son se prépare.
- On voit : « Patiente un instant, un son est en cours de préparation. », et le bouton n'est plus là : le pad garde l'ancien son, il faut rebouger le bout pour retrouver le bouton.
- Cause : `remix/CutScreen.kt:824-827` (`base` avance sans regarder la réponse de l'envoi).
- Acceptation : « Si la mise à jour est refusée, le bouton reste et je peux le retoucher. »
- Test : `Cherche18RemixGardeTest#anUpdateRefusedCanBeAskedAgain`

### C18-remix-25 (grave) : stockage plein, les bouts de l'atelier se perdent sans un mot
- Écran : découpe et atelier. Gestes : téléphone plein, découper des bouts, les nommer, fermer l'appli avant qu'une écriture ait réussi, revenir.
- On voit : les bouts sont montrés comme gardés ; au redémarrage ils n'y sont plus (l'atelier revient à la dernière liste écrite) ; rien n'a été dit avant ni après.
- Cause : `remix/CutShelfStore.kt:207` (la réponse de `CutShelfFile.save`, faux en cas d'échec, est jetée) ; l'atelier ne sait montrer que les listes abîmées (`remix/WorkshopScreen.kt:289-300`).
- Preuve : écriture refusée par le système de fichiers dans le test (même chemin que le disque plein), pas un vrai téléphone plein.
- À savoir pour réparer : ne pas passer par `health` (`StemStore.prune` ne nettoierait plus un téléphone déjà plein) ; un état « pas gardé » à part, et le test s'adapte.
- Acceptation : « Si mes bouts ne peuvent pas être gardés, l'appli me le dit tout de suite, avec la raison. »
- Test : `Cherche18RemixGardeTest#piecesThatCouldNotBeSavedAreSaid`

### C18-remix-26 (détail) : un morceau illisible manque dans « Dans quel morceau ? », et on lit « Aucun morceau pour l'instant. »
- Écran : Remix, « Que faire de cette chanson ? ». Gestes : avoir un morceau abîmé, choisir « Dans un morceau existant ».
- On voit : le morceau manque dans la liste, sans explication ; s'ils sont tous abîmés, « Aucun morceau pour l'instant. », alors que l'accueil les montre.
- Cause : `remix/RemixFromHome.kt:125` (filtre) et `:143-144` (la phrase).
- Acceptation : « Un morceau qui ne peut pas recevoir la chanson est dit, avec la raison ; l'appli ne dit jamais que je n'en ai aucun si j'en ai. »
- Tests : `Cherche18RemixDestinationTest#aProjectLeftOutOfTheListIsSaid`, `Cherche18RemixDestinationTest#projectsThatCannotBeReadAreNotSaidToBeNone`

### C18-remix-27 (gêne) : « Annuler » dans « Mettre dans mon projet » n'annule pas
- Écran : fenêtre « Mettre … dans mon projet », morceau encore sans parties (« Faire des briques » coché). Gestes : « Mettre dans mon projet » pendant « Je cherche les parties… », puis « Annuler ».
- On voit : la fenêtre se ferme, puis, quelques instants après, la chanson entre quand même, sans ses parties, et peut changer le tempo et la tonalité. Un petit message peut le dire ; ↶ l'enlève.
- Cause : `remix/SongImportSheet.kt:148` (`runCatching` avale l'arrêt demandé par la fermeture, `put` part quand même). Même promesse que DIALOG-73, chemin oublié.
- Acceptation : « Si je touche Annuler pendant que l'appli cherche les parties, la chanson n'entre pas dans mon projet. »
- Test : `Cherche18RemixImportTest#cancelWhileThePartsAreSoughtAddsNothing`

### C18-remix-28 (détail) : « Android a arrêté la séparation » s'efface aussitôt
- Écran : Remix. Gestes : séparation arrêtée par la limite d'Android (Android 15 et plus : 6 h de travail sans rouvrir l'appli, donc très rare).
- On voit : la barre disparaît, la page revient à « Choisir une chanson », sans la raison.
- Cause : `remix/SeparationService.kt:159-167` (`onTimeout` dit l'échec), puis `:141` (la passe qui finit écrit `Idle` par-dessus) ; `:269` (pendant le modèle, la barre remplace déjà le message). Lu, non joué : même chose pour le modèle de sons (`:89`).
- Acceptation : « Quand Android arrête la séparation, l'écran me dit pourquoi et le message reste. »
- Test : `Cherche18RemixServiceTest#aSeparationStoppedByAndroidsDailyLimitKeepsSayingSo`

### C18-remix-29 (gêne) : sans réseau, l'erreur est un texte technique en anglais
- Écran : Remix. Gestes : télécharger le modèle quand la connexion échoue.
- On voit : « Échec : Connection refused (connect failed). » (texte du test ; sur téléphone, un autre texte du système, en anglais lui aussi).
- Cause : `remix/SeparationService.kt:125-127` (`e.message` montré tel quel) ; `:82-84` pour le modèle de sons (lu, non joué). La phrase française existe déjà : `report/ErrorText.kt:15-16` (`forUser()`), dont les packs se servent.
- Acceptation : « Sans connexion, l'appli me dit en français que je n'ai pas de réseau et quoi faire, sans texte technique. »
- Test : `Cherche18RemixServiceTest#aDownloadWithoutNetworkIsSaidInPlainFrench`

### C18-remix-30 (détail) : sans aucun réseau, la question du modèle dit « Tu es en Wi-Fi. »
- Écran : Remix, modèle absent. Gestes : mode avion, « Choisir une chanson ».
- On voit : « Tu es en Wi-Fi. » ; l'échec ne vient qu'après avoir choisi la chanson.
- Cause : `remix/RemixScreen.kt:717-720` (`onMobileData` répond non quand il n'y a pas de réseau), `:735`.
- Acceptation : « Sans connexion, la question du modèle me dit que je n'ai pas de réseau, jamais que je suis en Wi-Fi. »
- Test : `Cherche18RemixImportTest#withoutAnyNetworkTheModelsQuestionNeverSaysWifi`

### C18-remix-31 (détail) : écouter une chanson séparée joue par-dessus la musique d'une autre appli
- Écran : Remix. Gestes : musique dans une autre appli, puis « Écouter » une chanson séparée.
- On voit : les deux jouent ensemble. « Générer un son » a déjà été réparé pour cela (REV-30), pas Remix.
- Cause : `remix/RemixViewModel.kt:122`, `:167` (la lecture part sans demander le son au téléphone).
- Acceptation : « Quand j'écoute une chanson séparée, la musique de l'autre appli se tait ou baisse, et revient quand j'arrête. »
- Test : `Cherche18RemixEcouteTest#listeningToASeparatedSongAsksForTheSound`

### C18-remix-32 (gêne) : l'accordeur n'entend pas les deux cordes graves d'une basse
- Écran : accordeur (« Accorde ta guitare, ta basse ou ta voix… »). Gestes : jouer le mi grave ou le la grave d'une basse.
- On voit : aucune note, quelle que soit la force du son ; le ré et le sol sont lus.
- Cause : `analysis/Spectrum.kt:82` (`sampleRate / 60` : rien n'est cherché sous 60 Hz ; mi = 41 Hz, la = 55 Hz), promesse dans `analysis/AnalysisViews.kt:143`.
- Acceptation : « Quand je joue le mi grave ou le la grave de ma basse, l'accordeur affiche la bonne note. »
- Test : `Cherche18RemixAccordeurTest#theTunerReadsABasssFourStrings`

### C18-remix-33 (gêne) : la chanson séparée démarre toute seule par-dessus mon morceau
- Écran : Remix. Gestes : « Écouter » une chanson séparée, puis ▶ du morceau pendant qu'elle charge.
- On voit : le chargement fini, la chanson séparée démarre quand même, par-dessus le morceau.
- Cause : `remix/RemixViewModel.kt`, `pause()` (`:211`) n'arrête pas le chargement en cours, et la fin de `start()` (`:167-168`) lance toujours la lecture. `ui/AppRoot.kt:4196` promet l'inverse.
- Acceptation : « Si je lance mon morceau pendant que « Écouter » charge, la chanson séparée ne démarre pas par-dessus. »
- Test : `Cherche18RemixEcouteSuiteTest#pausedWhileItLoadsTheSeparatedSongNeverStartsByItself`

### C18-remix-34 (gêne) : le bout écouté continue après avoir quitté l'atelier ou le tableau, ou après sa suppression
- Écran : Remix, atelier et tableau des pistes. Gestes : toucher un bout pour l'écouter, puis « ← » ; ou « ⋯ », « Supprimer » ; pareil avec un passage du tableau, puis « ← ».
- On voit : l'écran est fermé (ou le bout supprimé), le son continue jusqu'à sa fin (60 s au plus) ; plus aucun bouton d'arrêt sous les yeux, il faut lancer autre chose.
- Cause : `remix/RemixScreen.kt:335` et `:381` (`onClose` ne fait que fermer), `remix/WorkshopScreen.kt:123`, `:246` (`onRemoved`), `:263` (`removeSong`) ; « Retoucher », juste à côté, arrête bien le son.
- Acceptation : « Quand je quitte l'atelier ou le tableau des pistes, ou que je supprime le bout que j'écoute, le son s'arrête. »
- Test : `Cherche18RemixAtelierTest#leavingTheWorkshopStopsThePieceHeard`, `#deletingThePieceHeardStopsIt`, `#leavingTheTracksBoardStopsThePassageHeard`

### C18-remix-35 (détail) : un bout dupliqué arrive sur le pad avec la couleur de son jumeau
- Écran : Remix, atelier. Gestes : dupliquer un bout, donner une autre couleur à chacun, mettre les deux sur des pads.
- On voit : les deux pads prennent la même couleur.
- Cause : `remix/StemBoardRouter.kt`, `colorOf` : le bout est retrouvé par son début et sa fin, que les jumeaux partagent ; l'envoi ne dit pas lequel.
- Acceptation : « Quand je pose un bout que j'ai dupliqué, le pad prend la couleur de ce bout-là. »
- Test : `Cherche18RemixEnvoisSuiteTest#aCopyRecolouredGivesItsOwnColourToThePad`

### C18-remix-36 (gêne) : un passage de plus de 32 mesures est raccourci dans le Live sans le dire
- Écran : Remix, tableau ou atelier, chanson du projet. Gestes : choisir 40 mesures d'une chanson rapide (170 BPM, 56 s), « Dans le Live ».
- On voit : « « Voix » est dans la case Remix de la brique A. » ; la case ne joue que 32 mesures.
- Cause : `PM/Remix.kt:271-283` (`MAX_BARS`), message `remix/StemBoardRouter.kt` (branche `StemDestination.Live`), qui n'en parle pas.
- Acceptation : « Quand mon passage est trop long pour une case du Live, l'appli me dit qu'elle n'en garde que 32 mesures. »
- Test : `Cherche18RemixEnvoisSuiteTest#aPassageOfFortyBarsPutInTheLiveIsNotCutWithoutAWord`
- Déjà réparé sur la tête finie de REP-T17-REMIX, pas encore fusionnée (test rejoué vert le 2026-12-22) : à rejouer d'abord.

### C18-remix-37 (détail) : un bout que j'ai renommé perd son nom sur le pad
- Écran : Remix, atelier. Gestes : renommer un bout « Refrain », le mettre sur un pad du Live.
- On voit : le pad s'appelle « Voix 1 » (sa couleur, elle, suit).
- Cause : `remix/StemBoardRouter.kt:395` (`nextName` : le nom de l'atelier n'est jamais lu) ; même oubli `:258`, `:272`, `:285`, `:330` et `:534` pour les autres destinations (lu, non joué).
- Acceptation : « Quand je pose un bout que j'ai nommé « Refrain », le pad s'appelle « Refrain ». »
- Test : `Cherche18RemixEnvoisSuiteTest#aRenamedPieceKeepsItsNameOnThePad`
- Déjà réparé sur la tête finie de REP-T17-REMIX, pas encore fusionnée (test rejoué vert le 2026-12-22) : à rejouer d'abord.

### C18-remix-38 (détail) : importer un passage propose plus de mesures qu'il n'en reste
- Écran : mettre une chanson dans le projet, « Un passage ». Gestes : chanson de 20 mesures, départ à la mesure 17.
- On voit : « 8 mesures » proposées et demandées ; il n'en reste que 4.
- Cause : `remix/SongImportSheet.kt:99-102` (la longueur ne regarde ni la fin de la chanson ni le départ ; la durée écrite dessous, elle, est juste).
- Acceptation : « Quand je choisis un passage, l'appli ne me propose jamais plus de mesures qu'il n'en reste. »
- Test : `Cherche18RemixEnvoisSuiteTest#aPassageNeverAsksForMoreBarsThanTheSongHasLeft`

### C18-remix-39 (détail) : « Générer un son » ne s'annule pas pendant la vérification du modèle
- Écran : Générer un son. Gestes : « Générer », regarder pendant « Vérification du modèle… ».
- On voit : aucun bouton « Annuler » ; il n'arrive qu'à l'étape d'après.
- Cause : `generate/GenerateScreen.kt:205` (l'état `Checking` n'a pas de bouton) ; `generate/GenerateViewModel.kt:146` ne lit l'annulation qu'une fois le calcul lancé.
- Acceptation : « Dès que j'ai lancé la fabrication d'un son, je peux l'annuler. »
- Test : `Cherche18RemixChansonTest#theCheckOfTheSoundModelCanBeCancelled`

### C18-remix-40 (détail) : la même chanson choisie sous un nouveau nom garde l'ancien
- Écran : Remix. Gestes : séparer « Piste 01 », renommer le fichier « Ma chanson », le choisir de nouveau.
- On voit : la chanson prête s'appelle toujours « Piste 01 » ; « Ma chanson » n'est nulle part.
- Cause : `remix/SeparationService.kt:228` (la chanson déjà séparée est rendue telle quelle).
- Acceptation : « Quand je choisis de nouveau une chanson sous un autre nom, je la retrouve sous ce nom. »
- Test : `Cherche18RemixChansonTest#theSameSongSeparatedAgainUnderItsNewNameTakesIt`

### C18-remix-41 (gêne) : « Rien n'a été joué pendant la prise. » alors que des coups ont changé
- Écran : Rythme, prise de pads. Gestes : un rythme déjà écrit, ● Enregistrer, retaper un coup qui est déjà là (sa force change : 1 dans la grille, 0,9 au doigt, ou la nuance d'un clavier de pads), arrêter.
- On voit : « Rien n'a été joué pendant la prise. », sans « Garder » ni « Refaire » ; la force du coup a pourtant changé.
- Cause : `rhythm/RhythmViewModel.kt:9715` (un coup rejoué n'est pas noté) et `:9914` (`takeReplacedHits` pas regardé).
- Acceptation : « Quand je rejoue par-dessus un rythme déjà écrit, ma prise n'est pas dite vide, et je peux la garder ou la refaire. »
- Test : `Cherche18RemixPriseTest#aTakeThatReplaysHitsAlreadyThereIsNotSaidToBeEmpty`

### C18-remix-42 (détail) : « Ta prise : 4 notes » pour une seule note écrite
- Écran : Clavier, prise de notes. Gestes : ● Enregistrer, rejouer la même touche au même endroit à chaque tour de boucle, arrêter.
- On voit : le compte monte d'une note par tour ; la piste n'en a qu'une.
- Cause : `rhythm/RhythmViewModel.kt:10067` (`noteTaken` ajoute la note sans enlever celle de la prise qu'elle remplace ; compte montré : `:10076`, `:9908`).
- Acceptation : « Le nombre de notes que l'appli annonce pour ma prise est celui des notes que je retrouve sur la piste. »
- Test : `Cherche18RemixPriseTest#aNotePlayedAgainOnEachPassIsCountedOnce`

### C18-remix-43 (détail) : l'accordeur est vert et dit « trop haut de 5 cents »
- Écran : Audio, Accordeur. Gestes : jouer une note presque juste (entre 4,5 et 5 cents d'écart).
- On voit : la note et l'aiguille vertes (juste), et dessous « trop haut de 5 cents ».
- Cause : `analysis/AnalysisViews.kt:109` (écart exact, aussi `:161` pour la corde) et `:131-135` (écart arrondi). Même chose vers le bas (« trop bas »).
- Acceptation : « Quand l'accordeur passe au vert, il dit « juste ». »
- Test : `Cherche18RemixJusteTest#aNoteShownInTuneIsNotSaidTooHigh`

### C18-remix-44 (gêne) : « Sustain » s'entend mais ne s'enregistre pas
- Écran : Clavier (mode Pro), puce « Sustain ». Gestes : ● Enregistrer, allumer « Sustain », jouer une note, la lâcher, éteindre « Sustain » plus tard, arrêter.
- On voit : la note tenue à l'oreille est écrite courte, à la longueur du doigt ; avec une pédale MIDI, elle est écrite tenue.
- Cause : `rhythm/RhythmViewModel.kt:2928-2931` (`setSustain` ne parle qu'au moteur ; seul `:2976`, la pédale MIDI, appelle `recordSustain`). `movePlay` éteint aussi la puce sans passer par `setSustain`.
- Acceptation : « Ce que je joue avec « Sustain » allumé se réécoute tenu, comme je l'ai entendu. »
- Test : `Cherche18RemixNotesTest#theSustainOfTheScreenHoldsTheTakesNotesLikeThePedal`

### C18-remix-45 (détail) : « Remettre en rythme » puis « Comme joué » : une note a disparu
- Écran : Clavier, carte de la prise. Gestes : jouer la même touche deux fois très vite (entre une demi et une double-croche d'écart, les deux tombant sur la même case ; 100 ms à 120 BPM), arrêter, « Remettre en rythme », puis « Comme joué ».
- On voit : une seule note ; l'autre ne revient pas (« Annuler », lui, rend les deux). Dans le test, celle qui reste n'est même pas à sa place jouée.
- Cause : `rhythm/RhythmViewModel.kt:9946` et `:9964` (`editTakeNotes` : `sanitized()` fond les deux notes tombées au même endroit, `PM/Notes.kt:118`), alors que `takeInTime` promet « nothing is lost ».
- Acceptation : « « Comme joué » me rend toutes les notes de ma prise, là où je les ai jouées. »
- Test : `Cherche18RemixNotesTest#asPlayedBringsBackEveryNoteOfTheTake`

### C18-remix-46 (détail) : une touche tenue plus longtemps que la boucle est écrite toute courte
- Écran : Clavier, prise de notes. Gestes : ● Enregistrer, tenir une touche plus d'un tour de boucle (68 doubles-croches pour 4 mesures), lâcher, arrêter.
- On voit : une nappe tenue plus de 4 mesures devient une note d'un quart de mesure.
- Cause : `rhythm/RhythmViewModel.kt:9664-9672` (`writeNoteOff` : la longueur est prise modulo la boucle ; les tours entiers sont oubliés).
- Acceptation : « Une note que je tiens plus d'un tour est écrite sur tout le tour, jamais plus courte. »
- Test : `Cherche18RemixNotesTest#aKeyHeldLongerThanTheLoopIsNotWrittenShort`

### C18-remix-47 (gêne) : en 3/4, ce que je garde tourne sur une boucle bancale
- Écran : Clavier. Gestes : morceau en 3/4, jouer trois mesures librement, « Garder ce que je viens de jouer ».
- On voit : la boucle passe à 64 doubles-croches, soit cinq mesures et un tiers ; à chaque tour, la mélodie se décale contre la batterie. Une seule mesure jouée donne 16 au lieu de 12 (lu).
- Cause : `PM/PlayedMemory.kt:172` prend la longueur dans `NoteClip.LENGTHS_IN_STEPS` (`PM/Notes.kt:272` : 16, 32, 64, 128, 256, des mesures à quatre temps) ; le nombre de mesures `:173` est faux aussi.
- Acceptation : « Quand je garde ce que je viens de jouer, la boucle fait des mesures entières de mon morceau, en 3/4 comme en 4/4. »
- Test : `Cherche18RemixGarderTest#whatIsKeptInThreeFourLoopsOnWholeBars`

### C18-remix-48 (gêne) : atelier, « Le premier pad libre » muet quand tout est pris
- Écran : Remix, atelier. Gestes : les 16 pads du Live pris, toucher un bout, « Sur un pad », « Le premier pad libre ».
- On voit : le panneau des pads se ferme comme si le bout était posé, aucun mot ; pareil dans « Mes bouts ». La question « quel pad ? » est posée mais aucun écran ouvert ne la montre : elle attend. Contournement : toucher un pad pris propose « Remplacer ».
- Cause : `remix/WorkshopDock.kt:144` envoie `StemDestination.Pad()`, `remix/StemBoardRouter.kt:253` appelle `ask` (`:620`), qui efface le message et remplit `pick` ; `pick` n'est dessiné que par `remix/StemBoardScreen.kt:175` et `remix/CutScreen.kt:198`.
- Acceptation : « Quand aucun pad n'est libre, l'atelier me le dit ou me demande lequel remplacer. »
- Test : `Cherche18RemixAtelierPadsTest#theFirstFreePadWithNoneFreeAnswersInTheWorkshop`

### C18-remix-49 (gêne) : « Enlever » laisse la boucle rallongée
- Écran : Clavier, carte « Garder ce que je viens de jouer ». Gestes : boucle d'une mesure, jouer quatre mesures, garder, puis « Enlever ».
- On voit : les notes partent mais la boucle reste à quatre mesures, dont des vides. ↶ la remet, « Enlever » non.
- Cause : `rhythm/RhythmViewModel.kt:10018` (`removeTake` remet les notes, jamais `steps`).
- Acceptation : « Quand j'enlève ce que je viens de garder, ma boucle redevient comme avant, sa longueur aussi. »
- Test : `Cherche18RemixGarderTest#takingAwayWhatWasKeptGivesTheLoopBack`

### C18-remix-50 (gêne) : une brique qui n'a qu'un passage de la chanson est prise pour une brique libre
- Écran : page du morceau, carte « Briques » (« Nouvelle », « Dupliquer »), et « Nouvelle partie vide » en haut. Gestes : envoyer deux bouts « Dans le Live » (cases Remix des briques A et B, B pas dans le morceau), une batterie sur A, puis « Dupliquer » ou « Nouvelle ».
- On voit : la copie de A se pose sur B, s'appelle « Voix » et joue le passage de B ; une nouvelle partie, annoncée vide, joue déjà un passage.
- Cause : `project-model/…/model/Scenes.kt:433` (`firstEmptyScene`) écarte les prises et les briques du morceau, pas celles qui ont une case Remix. `canRemoveScene` (`rhythm/RhythmViewModel.kt:3724`), lui, les protège.
- Acceptation : « Une nouvelle partie ou une copie ne se pose jamais sur une brique où j'ai rangé un passage de la chanson. »
- Test : `Cherche18RemixBriquesTest#duplicatingNeverLandsOnABrickThatHoldsAPassage`, `Cherche18RemixBriquesTest#aNewPartHoldsNoPassageOfAnother`

### C18-remix-51 (gêne) : la copie d'une brique perd son passage de la chanson
- Écran : page du morceau, carte « Briques ». Gestes : une brique avec batterie et passage « Refrain », « Dupliquer ».
- On voit : la batterie est copiée, la case Remix de la copie est vide : lancée, elle joue toute la chanson au lieu du passage (`Project.remixCellOf`, `Remix.kt:295`, lu).
- Cause : `project-model/…/model/Scenes.kt:391-406` (`copySceneTo`) copie le contenu, les courbes et les effets, pas la case. Déplacer une brique (`moveScene`, REV-216) l'emporte.
- Acceptation : « Quand je duplique une brique, la copie joue le même passage de la chanson. »
- Test : `Cherche18RemixBriquesTest#aCopiedBrickKeepsItsPassage`

### C18-remix-52 (gêne) : un coup enregistré sur un pad à boucle courte ne s'entend jamais
- Écran : Rythme, « Enregistrer ». Gestes : « Ce pad boucle sur » 12 pas dans un rythme de 16 (réglage hors Mode simple), enregistrer, frapper ce pad vers la fin du rythme (pas 13 à 16), ou au tour suivant.
- On voit : la carte compte 1 coup, écrit au pas 14 d'un pad qui n'en joue que 12 : on ne l'entend pas tant que le pad garde sa boucle. Au tour suivant, un coup frappé au pas 6 du pad s'écrit au pas 2.
- Cause : `rhythm/RhythmViewModel.kt:9699` (`recordPad`) replie sur la longueur du rythme, pas sur celle du pad (`DrumLane.length`), alors que le moteur boucle le pad sur la sienne (`engine/…/core/Engine.h:883`). Même repli dans « Garder » (`PlayedMemory.kt:194`, lu).
- Acceptation : « Un coup que j'enregistre se réécoute là où je l'ai frappé, même sur un pad à boucle courte. »
- Test : `Cherche18RemixPriseSuiteTest#aHitRecordedOnAPadWithItsOwnLoopIsHeard`, `Cherche18RemixPriseSuiteTest#aHitRecordedOnThePadsSecondRoundIsWrittenWhereItWasStruck`

### C18-remix-53 (gêne) : « Refaire » une prise de basse acid efface les courbes dessinées depuis
- Écran : Clavier 303, puis Automation. Gestes : une prise en tournant un bouton, dessiner une courbe de volume sur une autre piste, « Refaire » sur la carte encore là.
- On voit : la courbe de volume a disparu, sans un mot (↶ la rend, une fois arrêtée la prise qui repart).
- Cause : `rhythm/RhythmViewModel.kt:10032` (`removeTake`) remet toutes les courbes du début de la prise, pas seulement celles que la prise a écrites.
- Acceptation : « « Refaire » n'enlève que ce que ma prise a écrit. »
- Test : `Cherche18RemixPriseSuiteTest#redoingAnAcidTakeKeepsTheCurvesDrawnSince`

### C18-remix-54 (détail) : « Calage de la chanson au tempo… » reste affiché alors que tout est calé
- Écran : Remix, « Caler au tempo » allumé. Gestes : chanson calée, tempo « + », puis tout de suite « − » (retour au tempo d'avant).
- On voit : « Calage de la chanson au tempo… » ne part plus, alors que la chanson est calée (jusqu'à un prochain calage, ou « Caler au tempo » éteint).
- Cause : `rhythm/RhythmViewModel.kt:6564-6567` (`stretchStems`) : le calage devenu inutile s'arrête sans remettre `_remixStretching` à faux ; affiché par `remix/RemixScreen.kt:836`.
- Acceptation : « Le message de calage s'en va dès qu'il n'y a plus rien à caler. »
- Test : `Cherche18RemixCalageTest#theFittingMessageGoesWhenTheTempoComesBack`

### C18-remix-55 (gêne) : « Refaire » ou « Enlever » après avoir déplacé la brique abîme l'autre brique
- Écran : Rythme ou Clavier, puis Morceau. Gestes : une prise dans la brique A, faire glisser A sur B et toucher « Échanger les parties », puis « Refaire » sur la carte encore là.
- On voit : le coup que l'autre brique avait à elle, au même endroit, disparaît ; ceux de la prise restent (↶ rend le coup).
- Cause : `rhythm/RhythmViewModel.kt:3759-3784` (`moveScene`, comme `removeEmptyScene` plus haut) ne suit pas les numéros de brique retenus par la prise (`takeHits`, `takeNotes`, `takeReplaced`, `takeReplacedHits`), que `removeTake` (10002) relit tels quels.
- Acceptation : « « Refaire » enlève ma prise là où elle est, même si j'ai déplacé sa brique, et ne touche à rien d'autre. »
- Test : `Cherche18RemixDeplaceTest#redoingATakeAfterMovingItsBrickTouchesTheRightBrick`

### C18-remix-56 (gêne) : un bout envoyé sur une piste ignore la mesure où la chanson entre
- Écran : Remix, un bout, « Dans le morceau ». Gestes : la chanson entre à la mesure 5 du morceau, envoyer un bout sur une piste, la musique arrêtée ; ou plusieurs bouts ensemble, même en lecture.
- On voit : le bout se pose quatre mesures trop tôt, loin de l'endroit où la chanson le joue, et le message annonce cette mauvaise mesure.
- Cause : `remix/StemBoardRouter.kt:836-843` (`StemRouting.stepOf`, lu aux lignes 286 et 535) n'ajoute jamais `Remix.atStep`, au contraire de la lecture (`PM/Remix.kt:145`).
- Acceptation : « Un bout envoyé sur une piste se pose là où la chanson le joue dans mon morceau. »
- Test : `Cherche18RemixMesureTest#aPieceSentToATrackLandsWhereTheSongPlaysIt`

### C18-remix-57 (gêne) : une case Remix du Live change de hauteur quand on change le tempo
- Écran : Live, case Remix remplie, la chanson au tempo du morceau (« Caler au tempo » éteint). Gestes : pendant la lecture, passer de 120 à 100.
- On voit : le passage n'est pas recalé : le moteur lit l'ancienne copie plus lentement, donc plus grave, tant que la lecture dure (relancer le Live, ↶ ou une retouche du remix le recale).
- Cause : `rhythm/RhythmViewModel.kt:11135` (`pushTempo`) ne renvoie les cases Remix que si la chanson suit le tempo, alors que les cases le suivent toujours (`live/LiveRemixCells.kt:49-68`) ; lecture ralentie : `engine/…/core/StemPlayer.cpp:675`.
- Acceptation : « Quand je change le tempo, mes cases Remix gardent leur hauteur. »
- Test : `Cherche18RemixCalageTest#aRemixCellIsFittedAgainWhenTheTempoMoves`

### C18-remix-58 (gêne) : changer de chanson vide toutes les cases Remix sans le dire
- Écran : Remix, puis Live. Gestes : remplir des cases Remix, « Jouer avec mon morceau » sur une autre chanson, puis « Mettre dans mon projet ».
- On voit : toutes les cases Remix du Live sont vides, aucun message (↶ les rend).
- Cause : `rhythm/RhythmViewModel.kt:6847` (`useSong`) fabrique un `Remix` neuf sans reprendre `cells` ni prévenir (« Retirer du morceau », `clearRemix` 6882, les vide aussi, sans le dire).
- Acceptation : « Quand je change de chanson, mes cases Remix restent, ou l'appli me dit qu'elles partent. »
- Test : `Cherche18RemixCalageTest#anotherSongKeepsTheRemixCellsOrSaysTheyGo`

### C18-remix-59 (gêne) : « Découper « B » » depuis « Tes chansons séparées » montre la chanson A
- Écran : Rythme, « Changer le son », « Tes chansons séparées ». Gestes : laisser ouverte la découpe (ou le tableau, ou l'atelier) de la chanson A dans Remix, aller sur Rythme, toucher « Découper « B » ».
- On voit : la découpe de A, sans un mot sur B ; celle de B s'ouvre toute seule plus tard, quand on quitte celle de A.
- Cause : `remix/RemixScreen.kt:411-415` (la demande `cutAsked` est lue après les `return` de l'atelier 331, de la découpe 358 et du tableau 374). Lu aussi : la même demande refaite ne repart pas (`ui/AppRoot.kt:853`, valeur inchangée).
- Acceptation : « Quand je demande à découper une chanson, c'est elle qui s'ouvre, même si une autre était ouverte. »
- Test : `Cherche18RemixOuvertureTest#theLibrarysCutOpensThatSongEvenWithAnotherCutOpen`

### C18-remix-60 (gêne) : après le ↶ de la barre du bas, « Retour » rouvre la découpe
- Écran : découpe de la chanson du morceau. Gestes : « Couper ici » (ou bouger « Fin »), ↶ de la barre du bas de l'appli (pas celui de la découpe), « Retour ».
- On voit : la découpe se rouvre aussitôt ; il faut un second « Retour ».
- Cause : `ui/AppRoot.kt:4312` redemande la découpe après ce ↶ ; `remix/RemixScreen.kt:411-415` ne lit la demande qu'une fois la découpe fermée, et la rouvre. Lu : ↷ passe par le même chemin.
- Acceptation : « « Retour » quitte la découpe du premier coup, même après ↶. »
- Test : `Cherche18RemixOuvertureTest#backLeavesTheCutAfterTheBarsUndo`

### C18-remix-61 (gêne) : « Mettre à jour aussi » efface les réglages du pad du Live
- Écran : Live, puis atelier et découpe. Gestes : mettre un bout sur le pad 5 du Live, baisser son volume et choisir « une fois », atelier, « Retoucher dans la chanson », bouger « Fin », « Mettre à jour aussi ».
- On voit : « Mis à jour : pad live 5. », mais le pad rejoue à plein volume et en boucle (↶ rend tout).
- Cause : `remix/StemBoardRouter.kt:345-354` passe par `putOnLivePad`, qui fabrique un pad neuf (`rhythm/RhythmViewModel.kt:7494-7496`) : volume, une fois, tenir, groupe, hauteur, à l'envers et fondus reviennent au départ.
- Acceptation : « Quand je mets un pad à jour, seul son son change : il garde mes réglages. »
- Test : `Cherche18RemixMiseAJourTest#updatingALivePadKeepsWhatWasSetOnIt`

### C18-remix-62 (gêne) : quitter la découpe fait oublier que le pad joue l'ancien bout
- Écran : découpe, bout retouché depuis l'atelier et posé sur un pad. Gestes : bouger « Fin », « Retour » sans toucher « Mettre à jour aussi », puis « Retoucher » encore.
- On voit : « Il sert à 1 endroit : Pad 5 », sans bouton « Mettre à jour aussi » : tout a l'air à jour, alors que le pad joue l'ancien bout.
- Cause : `remix/CutScreen.kt:803` (`base` repart des bornes déjà déplacées à chaque ouverture ; celles du pad ne sont gardées nulle part).
- Acceptation : « Tant que le pad joue l'ancien bout, l'écran me propose de le mettre à jour, même si je suis sorti entre-temps. »
- Même chose sans quitter l'écran : bouger « Fin ici », toucher « Batterie », puis « Voix » : le bouton a disparu aussi (`base` est jeté dès que la rangée sort de l'écran).
- Tests : `Cherche18RemixMiseAJourTest#theUpdateIsStillOfferedAfterLeavingTheCut`, `Cherche18RemixMiseAJourPisteTest#theUpdateIsStillOfferedAfterALookAtTheDrums` (témoin vert : `theUpdateIsOfferedOnceThePieceIsMoved`)

### C18-remix-63 (détail) : « Déjà sur un pad » pour un envoi annulé
- Écran : découpe. Gestes : cocher un bout, « Sur un pad », ↶ de la barre de l'appli (pas celui de la découpe), puis « Sur un pad » encore.
- On voit : la question « Déjà sur un pad », alors que le bout n'est plus sur aucun pad.
- Cause : `remix/PadPick.kt:145-155` (la note de l'envoi n'est effacée que par un choix de pad fermé), lue par `remix/CutScreen.kt:1053-1054`.
- Acceptation : « L'appli ne dit « Déjà sur un pad » que si le bout y est vraiment. »
- Test : `Cherche18RemixMiseAJourTest#aSendTakenBackIsNoLongerSaidToBeOnAPad`

### C18-remix-64 (détail) : après ↶, « Enlever » retire un autre bout que celui qui est coché
- Écran : découpe, « Phrases » ou « Mesures ». Gestes : cocher le bout 1 (sa case), écouter le bout 2, « Couper ici » pendant qu'il joue, décocher le bout 1, ↶ de la découpe (le bout 1 est de nouveau coché, seul), « Enlever ».
- On voit : le bout 2 part, le bout 1, seul coché, reste (↶ le rend).
- Cause : `remix/CutModel.kt:471-476` (`undo` rend les coches montrées, pas la liste `ticked` de la ligne 124, seule lue par `remove` 240).
- Acceptation : « « Enlever » retire les bouts que je vois cochés. »
- Test : `Cherche18RemixCocheTest#removeTakesThePieceTheUndoTickedAgain`

### C18-remix-65 (gêne) : un bout écouté dans la liste de la découpe rend « Écouter » muet
- Écran : page Remix, puis découpe. Gestes : « Écouter » sur la carte d'une chanson, l'arrêter, ouvrir sa découpe, « Coupes : » puis « Phrases », ▶ sur un bout de la liste, le laisser finir, « Retour », « Écouter » encore.
- On voit : le bouton dit « Arrêter », le compteur reste à 0:00, aucun son, jusqu'à ce qu'on quitte la page Remix ou qu'on écoute une autre chanson. Si la chanson jouait encore quand on touche ▶, elle est coupée net. La suite muette est lue dans le code ; le test prouve que l'écoute de la page n'est pas arrêtée.
- Cause : `remix/StemBoardRouter.kt:883-888` (`PlayFirst` n'arrête l'autre écoute que pour `play(sel)`, pas pour `play(sel, loop)`, appelé par `remix/CutScreen.kt:931` et `:745`) ; `remix/RemixViewModel.kt:118-127` croit la chanson encore chargée.
- Acceptation : « Quand j'écoute un bout, l'écoute de la chanson s'arrête, et « Écouter » la rejoue ensuite. »
- Test : `Cherche18RemixEcouteCoupeTest#aPieceHeardFromTheListStopsTheSongsListening`

### C18-remix-66 (gêne) : après une retouche des notes, « Refaire » garde l'ancienne prise et « Remettre en rythme » ne fait rien
- Écran : clavier, carte de la prise. Gestes : « Enregistrer ma mélodie », jouer, « Arrêter », « Notes », monter la prise d'une octave (ou déplacer une note), puis « Refaire » ; ou « Remettre en rythme ».
- On voit : « Refaire » enregistre par-dessus l'ancienne prise, qui reste. « Remettre en rythme » se dit fait, aucune note ne bouge. Si une seule note a été retouchée, elle seule échappe aux deux.
- Cause : `rhythm/RhythmViewModel.kt:9946-9973` (`editTakeNotes`) et `:10002` (`removeTake`) cherchent les notes exactes de la prise ; les retouches de la grille (`editNotes` 8221, `replaceNoteClip` 8261) ne les suivent pas et ne ferment pas la carte. `takeInTime` (9981) note la force même si rien n'a bougé.
- Acceptation : « Après avoir retouché mes notes, « Refaire » enlève bien ma prise et « Remettre en rythme » la cale, ou la carte s'en va. »
- Test : `Cherche18RemixRetouchePriseTest#recordAgainTakesAwayTheEditedTake`, `Cherche18RemixRetouchePriseTest#putInTimeMovesTheEditedTakeOrDoesNotSayIt`

### C18-remix-67 (détail) : « Coupes : » nomme la coupe d'une autre piste
- Écran : découpe, chanson au tempo connu. Gestes : Voix en « Phrases », puis toucher « Batterie » pour la première fois.
- On voit : la batterie est coupée en mesures, le menu dit toujours « Phrases », à chaque retour sur cette piste. Pareil après ↶ : « Phrases », « Mesures », ↶ rend les phrases, le menu dit encore « Mesures ».
- Cause : `remix/CutScreen.kt:680` montre `model.mode`, commun aux quatre pistes (`remix/CutModel.kt:146`) ; `firstCuts` (`remix/CutScreen.kt:263-275`) coupe avec la coupe propre à la piste sans y toucher.
- Acceptation : « Le menu « Coupes : » dit la coupe de la piste que je regarde. »
- Test : `Cherche18RemixEcouteCoupeTest#theMenuNamesTheCutOfTheStemShown`, `Cherche18RemixCochesTest#undoingACutGivesBackItsNameInTheMenu`

### C18-remix-68 (détail) : la notification ne dit pas que la chanson est en train d'être lue, quand le modèle est déjà là
- Écran : notification du téléphone. Gestes : modèle déjà là, séparer une chanson, baisser le volet pendant la lecture du fichier (notifications acceptées).
- On voit : « Préparation… », alors que la page Remix dit « Lecture de « … » ».
- Cause : `remix/SeparationService.kt:306-310` (`progress` ne publie que si le pourcentage change ; au départ il vaut déjà -1, comme « sans pourcentage », ligne 53).
- Acceptation : « La notification dit ce que l'appli fait, comme l'écran. »
- Test : `Cherche18RemixNotificationTest#theNotificationSaysTheSongIsBeingRead`

### C18-remix-69 (gêne) : changer le tempo fait oublier ce qu'on vient de jouer
- Écran : clavier ou pads, « Garder ce que je viens de jouer », musique arrêtée. Gestes : appli ouverte depuis dix minutes, jouer quelques notes, passer le tempo de 120 à 126, « Garder ce que je viens de jouer » ; ou baisser le tempo d'un seul cran et garder dans les 5 secondes.
- On voit : « Rien à garder : joue quelques notes d'abord. », aucune note gardée. Sans toucher au tempo, les mêmes notes sont gardées (test témoin vert).
- Cause : `rhythm/RhythmViewModel.kt:10156-10163` (à l'arrêt, `playedClock` multiplie tout le temps depuis l'ouverture par le tempo du moment : au bout de dix minutes, un cran déplace l'horloge de 40 pas) ; `pushTempo` (11128) ne prévient pas la mémoire ; `PM/PlayedMemory.kt:112-118` jette ce qui tombe hors des 8 dernières mesures ou après « maintenant ».
- Acceptation : « Je joue, je change le tempo, et « Garder ce que je viens de jouer » garde quand même mes notes. »
- Test : `Cherche18RemixMemoireTempoTest#oneTouchOfTheTempoDownKeepsWhatWasPlayed`, `#aFasterTempoKeepsWhatWasPlayed`
- Déjà réparé sur la tête finie de REP-T17-PRISES, pas encore fusionnée (test rejoué vert le 2026-12-22) : à rejouer d'abord.

### C18-remix-70 (gêne) : tableau des pistes, « Arrêter » disparaît pendant que le passage joue
- Écran : Remix, tableau des pistes d'une chanson. Gestes : choisir un passage, « Écouter », puis toucher une courbe.
- On voit : la sélection s'en va avec son bouton « Arrêter », le passage continue (60 s au plus) sans bouton d'arrêt : il faut choisir un passage, « Écouter », puis « Arrêter », ou attendre la fin.
- Cause : `remix/StemBoardScreen.kt:563` (le toucher appelle `clearSelection` sans arrêter l'écoute) ; le bouton n'existe qu'avec une sélection (`:645-675`).
- Acceptation : « Tant qu'un passage joue, je vois toujours de quoi l'arrêter, ou il s'arrête quand je le lâche. »
- Test : `Cherche18RemixTableauArretTest#touchingTheWaveNeverLeavesAPassagePlayingWithoutAStop`

### C18-remix-71 (détail) : la brique garde le nom du passage remplacé
- Écran : Live, colonne Remix. Gestes : dans la case d'une brique vide, autre que celle qu'on édite, mettre « Voix », puis « Batterie » (appui long sur la case) ; puis « Toute la chanson ici ».
- On voit : la case dit « Batterie », la brique s'appelle toujours « Voix » ; une fois la case vidée, la brique vide garde « Voix ».
- Cause : `live/LiveRemixCells.kt:208` (ne nomme la brique que si son nom est vide) ; `:225-230` (n'efface le nom que s'il est celui du passage du moment).
- Acceptation : « Une brique nommée par l'appli suit son passage ; un nom que j'ai écrit ne change jamais. »
- Test : `Cherche18RemixNomBriqueTest#aBrickNamedByItsPassageFollowsTheNextPassage`, `#aBrickWhosePassageWasReplacedThenTakenAwayKeepsNoPassagesName`

### C18-remix-72 (détail) : modèle abîmé, le message manque quand il faut et reste quand il ne faut plus
- Écran : « Générer un son », fichier du modèle abîmé mais de la bonne taille (rare). Gestes : « Générer », puis « Télécharger le modèle ».
- On voit : la carte « Télécharger le modèle » revient sans un mot. Une fois le modèle retéléchargé, « Modèle abîmé, supprimé : retélécharge-le. » s'affiche alors qu'il est bon, jusqu'au prochain changement de la phrase ou au prochain « Générer ».
- Cause : `generate/GenerateScreen.kt:107` montre `ModelCard`, qui ne dit que les erreurs de téléchargement (`:154-176`) ; `generate/GenerateViewModel.kt:135`, `:160`, `:179-188` gardent le message, que rien n'efface à la fin du téléchargement.
- Acceptation : « Si le modèle est abîmé, l'appli me dit pourquoi elle le redemande, et n'en parle plus une fois qu'il est remplacé. »
- Test : `Cherche18RemixModeleAbimeTest#theScreenSaysWhyTheModelIsAskedAgain`, `#onceDownloadedAgainTheModelIsNoLongerSaidToBeDamaged`

### C18-remix-73 (gêne) : la bande « où la chanson entre » ne suit plus le doigt
- Écran : page Remix, chanson posée dans un morceau en parties. Gestes : toucher la bande du morceau, toucher « Drop » (la chanson dépasse alors la fin du morceau), toucher ou glisser de nouveau la bande.
- On voit : au toucher, la chanson se pose avant l'endroit touché (3 mesures plus tôt dans le test : 336 au lieu de 384 doubles croches) ; au glissement, elle avance moins que le doigt. Un premier toucher, lui, tombe juste (test témoin vert).
- Cause : `remix/RemixScreen.kt:981` (l'échelle `total` change avec la place de la chanson) ; `:995-996` (les deux gestes gardent l'échelle du premier toucher, le dessin prend la neuve).
- Acceptation : « Où que je touche la bande, la chanson se pose sous mon doigt, à chaque fois. »
- Test : `Cherche18RemixBandeTest#aLaterTouchStillLandsUnderTheFinger`

### C18-remix-74 (gêne) : « Garder ce que je viens de jouer » perd tout si on réfléchit vingt secondes
- Écran : clavier ou pads, musique arrêtée. Gestes : jouer quelques notes, attendre 20 secondes (à 120), toucher « Garder ce que je viens de jouer », encore allumé.
- On voit : « Rien à garder : joue quelques notes d'abord. », le bouton s'éteint. Avec une attente plus courte, seul le début manque, sans un mot. En lecture aussi (lu, non joué).
- Cause : `PM/PlayedMemory.kt:112-118` compte les 8 mesures (16 s à 120) depuis le toucher du bouton, pas depuis la dernière note ; `rhythm/RhythmViewModel.kt:10156-10164` fait avancer l'horloge pendant le silence ; rien n'éteint le bouton quand la fenêtre est passée.
- Acceptation : « Tant que le bouton est allumé, il garde les 8 dernières mesures que j'ai jouées, même si j'ai attendu avant de le toucher. »
- Test : `Cherche18RemixMemoireAttenteTest#theButtonStillOnAfterTwentySecondsKeepsTheNotes`
- Déjà réparé sur la tête finie de REP-T17-PRISES, pas encore fusionnée (test rejoué vert le 2026-12-22) : à rejouer d'abord.

### C18-remix-75 (détail) : garder au clavier fait oublier les pads joués juste avant
- Écran : Rythme et clavier, musique arrêtée. Gestes : frapper des pads, aller au clavier, y jouer ou non, « Garder ce que je viens de jouer », revenir sur Rythme (l'inverse aussi).
- On voit : si j'ai joué au clavier, garder efface aussi les coups de pads : une fois la carte fermée, le bouton est éteint sur Rythme et ils sont perdus. Si je n'y ai rien joué, le bouton s'éteint seulement ; un nouveau coup de pad le rallume.
- Cause : `rhythm/RhythmViewModel.kt:10195-10227` (`keepPlayed` ne prend que l'instrument de l'écran, mais efface la mémoire et éteint le bouton pour tous). Voisin de T17-92 (le bouton offert à tort), à réparer ensemble.
- Acceptation : « Garder au clavier ne touche pas à ce que j'ai joué sur les pads : je peux encore le garder. »
- Test : `Cherche18RemixMemoireAttenteTest#keepingTheKeysLeavesThePadsToKeep`, `#nothingOnTheKeysDoesNotTakeThePadsButtonAway`
- Déjà réparé sur la tête finie de REP-T17-PRISES, pas encore fusionnée (test rejoué vert le 2026-12-22) : à rejouer d'abord.

### C18-remix-76 (gêne) : la chanson s'entend avant sa place quand on la fait partir plus loin
- Écran : page Remix, chanson séparée dans un morceau en parties. Gestes : « Mesure suivante » jusqu'à « Partir de la mesure 5 de la chanson », poser la chanson à la mesure 5 du morceau, ▶ depuis le début.
- On voit : dès la mesure 1 on entend les mesures 1 à 4 de la chanson, celles qu'on a sautées, alors que la bande la montre à partir de la mesure 5. Sans « Partir de la mesure… », le silence d'avant est respecté (test témoin vert). L'export passe par le même calcul (lu, non joué). Importer « un passage » et un morceau sans parties ne sont pas touchés.
- Cause : `PM/Remix.kt:143-146` (`remixStemStart` additionne le départ dans la chanson et l'attente avant sa place : le silence n'existe que si l'attente dépasse les mesures sautées) ; seul appel `rhythm/RhythmViewModel.kt:6695` ; le moteur ne se tait que pour un départ négatif (`engine/src/main/cpp/core/StemPlayer.cpp:446-450`).
- Acceptation : « Quelle que soit la mesure d'où part la chanson, je ne l'entends pas avant l'endroit où je l'ai posée. »
- Test : `Cherche18RemixEntreeTest#aSongStartedFurtherInStillWaitsForItsPlace`

### C18-remix-77 (gêne) : « Rejouer la voix en notes » tombe à côté du temps
- Écran : page Remix, chanson séparée dont le premier temps n'est pas à zéro seconde. Gestes : « Rejouer la voix en notes ».
- On voit : la mélodie arrive en retard sur la chanson et la batterie, du retard du premier temps, toujours moins d'un temps (0,25 s à 120, 2 doubles croches, dans le test ; juste quand le premier temps est à zéro, test témoin vert). « Rejouer la basse en notes » et « Rejouer la basse sur l'Acid 303 » passent par le même calcul (lu, non joué).
- Cause : `rhythm/RhythmViewModel.kt:7237-7241` (`stemToNotes` compte les mesures depuis le début du fichier, `pick * barFrames`, au lieu de les compter depuis `partStart`, `:7224`, l'endroit que la chanson joue au début de la partie). Le même décalage viendrait d'un départ avancé quand la chanson n'est pas calée au tempo, ou en 3/4 (lu, non joué).
- Acceptation : « La voix mise en notes tombe sur les mêmes temps que dans la chanson. »
- Test : `Cherche18RemixEntreeTest#theVoiceInNotesKeepsTheSongsBars`

### C18-remix-78 (gêne) : après un échec, le modèle téléchargé n'ouvre plus le choix de la chanson
- Écran : Remix, modèle absent. Gestes : « Télécharger le modèle », réseau coupé (ou « Annuler »), « Télécharger le modèle » encore, attendre la fin.
- On voit : le modèle arrive et rien ne s'ouvre. Au premier essai réussi, le choix de la chanson s'ouvre tout seul (test témoin vert).
- Cause : `remix/RemixScreen.kt:399` (l'ancien « Échec » ou « Annulé », encore affiché, efface la demande neuve de `:394` avant que le service n'annonce le téléchargement, toujours un peu plus tard : `remix/SeparationService.kt:187`).
- Acceptation : « Quand je relance le téléchargement et qu'il réussit, le choix de la chanson s'ouvre, comme la première fois. »
- Test : `Cherche18RemixDemandesTest#aDownloadAskedAgainAfterAFailureOpensTheSongsChoice`, `#aDownloadAskedAgainAfterACancelOpensTheSongsChoice`

### C18-remix-79 (gêne) : « Mes bouts » vidé offre un bouton qui ne fait rien
- Écran : « Mon morceau » ou Structure, « Mes bouts ». Gestes : supprimer la seule chanson (ou le dernier bout), « Découper une chanson ».
- On voit : la feuille reste sur « Pas encore de bouts » avec ce gros bouton ; on le touche, rien, aucun mot.
- Cause : `remix/MyPieces.kt:90-94` (la demi-feuille n'est pas branchée sur la découpe) ; `remix/WorkshopScreen.kt:115` et `:221` (l'action vide, le bouton affiché quand même).
- Acceptation : « Dans « Mes bouts » vidé, le bouton m'emmène découper une chanson, ou il n'est pas là. »
- Test : `Cherche18RemixDemandesTest#myPiecesEmptiedNeverOffersADeadButton`

### C18-remix-80 (gêne) : « Mes bouts » promet d'effacer les pistes d'une chanson et les garde
- Écran : « Mon morceau » ou Structure, « Mes bouts ». Gestes : poubelle d'une chanson qu'aucun morceau n'utilise, « Supprimer ».
- On voit : la question dit « Ses bouts et ses pistes séparées seront effacés. » Les bouts partent ; la chanson et la place qu'elle prend restent sur le téléphone, sans un mot.
- Cause : `remix/WorkshopScreen.kt:263` (`onDeleteSong`, vide par défaut `:116`), que `remix/MyPieces.kt:90-94` ne branche pas ; seul l'atelier entier le fait (`remix/RemixScreen.kt:344`). `projectSong` n'y est pas passé non plus : même promesse pour la chanson du projet ouvert, si aucun projet enregistré ne s'en sert encore (`WorkshopScreen.kt:261-262`, lu).
- Acceptation : « Quand « Mes bouts » me dit que les pistes seront effacées, elles le sont ; sinon il ne le dit pas. »
- Test : `Cherche18RemixDemandesTest#myPiecesNeverPromisesToEraseTheTracksItKeeps`

### C18-remix-81 (gêne) : pendant l'écoute, « Enlever » et « Boucle » prennent un autre bout que celui qu'on entend
- Écran : « Découper la chanson », plusieurs bouts, aucun coché. Gestes : ligne orange dans le bout 1, ▶ ; pendant le bout 3, « Enlever » (ou « Boucle »).
- On voit : le bout 1 part (ou tourne). « Couper ici », sur la même rangée, prend bien le bout entendu (test témoin vert), et l'aide promet la même chose pour les cinq outils : « Place la tête orange ou écoute, puis : … ».
- Cause : `remix/CutScreen.kt:741-743` (ces deux outils ne passent pas par `here()`, `:731`, comme les trois autres `:735-740`) ; `remix/CutModel.kt:174`.
- Acceptation : « Pendant que j'écoute, « Enlever » et « Boucle » prennent le bout que j'entends, comme « Couper ici ». »
- Test : `Cherche18RemixDemandesTest#removeTakesThePieceHeard`, `#loopTakesThePieceHeard`

### C18-remix-82 (gêne) : « Attaques » juste après l'ouverture ne coupe que quelques secondes de la chanson
- Écran : « Découper la chanson », qui s'ouvre sur « Un bout ». Gestes : ne rien zoomer, « Coupes », « Attaques ».
- On voit : seules les 8 premières secondes d'une chanson de 60 sont coupées en attaques ; le reste garde ses « Phrases », sans un mot.
- Cause : `remix/CutScreen.kt:247-248` (prend l'écran zoomé pour un choix de l'utilisateur) et `:285-293` (l'écran zoome tout seul à l'ouverture). La limite au passage affiché est voulue quand on a zoomé soi-même (DECISIONS, 2026-11-03), pas quand l'écran a zoomé seul (« Un bout », 2026-11-04). « Mes. X à Y » dit ce qui est montré, pas ce qui sera coupé. Lu : même cause pour « Mesures ».
- Acceptation : « Si je n'ai pas zoomé moi-même, « Attaques » coupe toute la chanson ; sinon l'écran dit que seule la partie montrée est coupée. »
- Test : `Cherche18RemixDemandesTest#attacksRightAfterOpeningCutTheWholeSongOrSayWhichPart`

### C18-remix-83 (gêne) : « Refaire » pendant que le micro enregistre efface la mélodie et n'enregistre rien
- Écran : Voix, carte de la dernière prise du clavier encore ouverte. Gestes : une prise au clavier, onglet Voix, « ● Enregistrer » au micro, puis « Refaire » sur la carte.
- On voit : les notes de la mélodie partent, la carte se ferme, aucune prise ne commence ; rien ne le dit. ↶ ne répond pas tant que le micro enregistre ; après, si je garde la voix, il enlève d'abord la voix et ne rend la mélodie qu'au coup suivant (lu). Les autres boutons de la barre, eux, sont grisés pendant le micro.
- Cause : `rhythm/RhythmViewModel.kt:9995-10000` (`redoTake` enlève la prise avant de savoir si la suivante peut partir) ; `:9846` (`recordTake` rend la main sans un mot quand le micro enregistre, ou une prise du Live, lue seulement) ; `record/RecordBar.kt:98` (la carte ne reçoit pas `enabled`, `:402`).
- Acceptation : « « Refaire » n'efface ma prise que si la nouvelle peut commencer. »
- Test : `Cherche18RemixRefaireTest#redoWhileTheMicrophoneRecordsNeverErasesTheMelody`

### C18-remix-84 (gêne) : « Refaire » enregistre sur une autre piste que celle de la prise
- Écran : Clavier ou Notes, mode complet, deux pistes d'instruments. Gestes : une prise sur la piste 1, choisir la piste 2, « Refaire » sur la carte restée là, jouer, arrêter.
- On voit : la prise de la piste 1 est effacée et la nouvelle s'écrit sur la piste 2, mêlée à ce qu'elle a.
- Cause : `rhythm/RhythmViewModel.kt:9995-10000` (`redoTake` relance `recordTake` sur la piste choisie du moment) ; `:1182-1190` (`selectTrack` laisse la carte ouverte).
- Acceptation : « « Refaire » réenregistre sur la piste de ma prise. »
- Test : `Cherche18RemixRefaireTest#redoRecordsOnTheTrackOfTheTake`

### C18-remix-85 (gêne) : la carte du dernier bout, sur la page Remix, règle un autre son que celui qu'elle nomme
- Écran : Remix, carte du bout envoyé sur un pad. Gestes : envoyer « Voix 1 » sur le pad 9, poser un autre son sur ce pad, revenir à Remix, bouger « Début ».
- On voit : la carte dit toujours « Voix 1 » sur le pad 9 ; son réglage change l'autre son, et son ▶ joue l'autre son (▶ : lu).
- Cause : `rhythm/RhythmViewModel.kt:7010` (`RemixCut` ne garde que le numéro du pad), `:7316-7325` (`editCut`, `playCut`) ; `ui/AppRoot.kt:4228-4232` (la carte prend le son du pad, quel qu'il soit).
- Acceptation : « La carte ne règle que le bout qu'elle nomme ; quand son pad a changé de son, elle s'en va. »
- Test : `Cherche18RemixCarteDuBoutTest#theCardNeverChangesAnotherSoundThanTheOneItNames`

### C18-remix-86 (détail) : la notification du modèle de « Générer un son » ouvre la page Remix
- Écran : notification du téléphone. Gestes (notifications déjà permises) : « Générer un son », télécharger le modèle, quitter l'appli, toucher la notification.
- On voit : l'appli s'ouvre sur Remix, qui ne parle pas de ce téléchargement.
- Cause : `remix/SeparationService.kt:340-343` (`openApp()` demande toujours Remix), `:364` ; le bouton « Annuler » de la même notification, lui, connaît sa tâche (`:353-358`).
- Acceptation : « Toucher la notification du modèle de « Générer un son » ne m'emmène pas sur Remix. »
- Test : `Cherche18RemixNotificationGenererTest#theGenerationModelsNotificationDoesNotOpenTheRemixPage`

### C18-remix-87 (gêne) : « Enlever » après « Garder » emporte aussi mes notes d'avant
- Écran : Clavier ou « Ma mélodie », carte de la prise. Gestes : écrire une note, rejouer la même touche au même endroit, tenue plus longtemps ou frappée plus fort, dans une phrase, « Garder ce que je viens de jouer », puis « Enlever ». Ou : garder une phrase plus longue que la boucle, puis « Enlever ».
- On voit : la phrase part, et ma note d'avant part avec elle ; dans le second cas, la note rangée après la fin de la boucle est perdue aussi.
- Cause : `rhythm/RhythmViewModel.kt:10217` (`keepPlayed` tient pour ajouté tout ce qui diffère), `:10230` (`takeReplaced` vidé : la note remplacée n'est pas retenue), `:10002` (`removeTake` enlève sans rendre) ; `PM/Notes.kt:118` (`merged`) et `:137` (`withSteps` ramène les notes cachées).
- Acceptation : « « Enlever » ne retire que la phrase gardée : toutes les notes que j'avais avant sont là. »
- Test : `Cherche18RemixEnleverGardeTest#takingAwayAPhraseOnTheSameKeyLeavesTheNoteThatWasThere`, `#takingAwayALongPhraseLeavesTheNotesKeptPastTheLoop`

### C18-remix-88 (gêne) : après une intro, « Garder » pose ma phrase deux mesures trop loin
- Écran : Clavier, morceau en lecture. Gestes : intro de 2 mesures, puis un couplet dont la mélodie boucle sur 4 mesures ; jouer dans la première mesure du couplet, « Garder ce que je viens de jouer ».
- On voit : la note est rangée dans la troisième mesure de la boucle, pas dans la première où je l'ai jouée. Avec ●, elle est bien dans la première.
- Cause : `rhythm/RhythmViewModel.kt:10156-10160` (`playedClock` compte depuis le début du morceau, jamais depuis le début de la partie) ; `PM/PlayedMemory.kt:174` (et `:190` pour les pads) en tire la place dans la boucle. ● se sert de la position de la partie (`playPosition`, `:9567`). `docs/DECISIONS.md:474` : « chaque note garde sa place dans la boucle entendue ».
- Acceptation : « Une phrase gardée tombe sur la mesure de la boucle où je l'ai jouée, quelle que soit la longueur de ce qui précède. »
- Test : `Cherche18RemixMemoirePartieTest#afterAnIntroOfTwoBarsTheNoteKeptIsInTheFirstBar`

### C18-remix-89 (gêne) : chanson retirée du morceau comme demandé, toujours impossible à supprimer
- Écran : Remix, carte d'une chanson séparée. Gestes : ouvrir l'appli sur un morceau enregistré où la chanson joue ; poubelle (« Retire-la d'abord… « Retirer du morceau » »), OK, « Retirer du morceau », le morceau s'enregistre, poubelle à nouveau.
- On voit : la même fenêtre, avec seulement « OK ». Il faut redémarrer l'appli, séparer une autre chanson ou passer par la page Remix de l'accueil.
- Cause : `remix/RemixViewModel.kt:44-51` (la liste n'est relue qu'au départ et à la fin d'une séparation), `:61` (`refreshSets` n'est appelé que par `remix/RemixFromHome.kt:223`) ; la fenêtre croit l'ancienne liste (`remix/RemixScreen.kt:1068-1080`), alors que `remix/StemStore.kt:182` accepterait. `docs/DECISIONS.md:176` ne veut ce refus que tant qu'un projet s'en sert.
- Acceptation : « Quand j'ai retiré la chanson du morceau comme l'appli me le demande, je peux la supprimer. »
- Test : `Cherche18RemixPoubelleTest#onceTakenOutOfTheProjectTheSongCanBeDeleted`

### C18-remix-90 (gêne) : supprimer une chanson rend ses bouts muets sans prévenir
- Écran : Remix, carte d'une chanson avec « L'atelier · 3 bouts ». Gestes : poubelle, « Supprimer ».
- On voit : la fenêtre ne parle que des pistes séparées. Les bouts restent dans l'atelier et dans « Mes bouts », et ne jouent plus.
- Cause : `remix/RemixScreen.kt:1068-1080` et `:1139`, `remix/RemixViewModel.kt:218-226` (`delete` ne regarde pas l'atelier) ; la poubelle de l'atelier, elle, compte les bouts et les emporte (`remix/WorkshopScreen.kt:258-265`). Reste noté et jamais fermé : `docs/decisions/tour-9-atelier-rangement.md:43` (« Va avec W12 »), que W12 n'a fait que pour l'atelier.
- Acceptation : « Avant de supprimer une chanson, l'appli me dit ce que deviennent mes bouts ; aucun bout muet ne reste. »
- Test : `Cherche18RemixPoubelleTest#deletingASongSaysWhatBecomesOfItsPieces`

### C18-remix-91 (gêne) : un pad joué un cheveu avant la partie suivante s'écrit au début de celle qui finit
- Écran : pads, morceau en lecture, ● allumé. Gestes : au dernier tour d'une partie, frapper le « 1 » de la suivante moins d'une demi-double-croche trop tôt.
- On voit : le coup est écrit au premier pas de la partie qui finit, celui de la suivante reste vide. Fenêtre étroite : dès que le moteur a changé de partie, c'est juste.
- Cause : `rhythm/RhythmViewModel.kt:9699` (`recordPad` arrondit 15,7 à 16, puis `floorMod` ramène à 0, dans la même partie) ; `:9577-9593` (`recordAt` ne traite que la partie d'avant). `docs/DECISIONS.md:346` : seul un coup « à plus d'une demi-double-croche avant » reste à la partie d'avant.
- Acceptation : « Un « 1 » frappé un cheveu trop tôt s'écrit au début de la partie qui commence. »
- Test : `Cherche18RemixBordsDePriseTest#aHitAHairBeforeTheNextPartIsOnItsFirstStep`

### C18-remix-92 (gêne) : changer de piste avec une touche tenue perd la note de la prise
- Écran : Clavier, prise en cours. Gestes : tenir une touche, changer de piste (gros bouton du clavier MIDI, ou un autre doigt), relâcher.
- On voit : la note entendue n'est sur aucune piste, et rien ne le dit.
- Cause : `rhythm/RhythmViewModel.kt:1184-1185` (`selectTrack` vide `heldNotes` et `sustained`) ; `:9655-9659` (`writeNoteOff` ne trouve plus la note). `docs/REVIEW.md:415` promet qu'elle « s'enregistre sur la piste où elle a commencé ».
- Acceptation : « Une note tenue pendant que je change de piste est écrite sur la piste où je l'ai commencée. »
- Test : `Cherche18RemixBordsDePriseTest#aNoteHeldWhileAnotherTrackIsChosenIsWritten`

### C18-remix-93 (détail) : sur une piste pleine, une prise efface une ancienne note sans le dire
- Écran : Clavier, prise. Gestes : piste à 512 notes, enregistrer une note de plus.
- On voit : la dernière note de la boucle a disparu ; la carte dit seulement « 1 note ».
- Cause : `rhythm/RhythmViewModel.kt:9684-9690` (`writeNoteOff` ajoute puis `sanitized()`) ; `PM/Notes.kt:91-93` (tri, puis coupe à 512). `docs/REVIEW.md:844` a traité la même coupe pour coller, dupliquer et « Garder », pas pour la prise.
- Acceptation : « Quand la piste est pleine, l'appli me le dit et ne retire jamais une note déjà là. »
- Test : `Cherche18RemixBordsDePriseTest#aTakeOnAFullTrackNeverDropsANoteAlreadyThere`

### C18-remix-94 (gêne) : « → Live » de la page Remix pose une boucle qui ne suit pas le tempo
- Écran : Remix, une piste de la chanson. Gestes : « → Live », puis un projet à un autre tempo que la chanson.
- On voit : le pad du Live reste à la longueur de la chanson (4,0 s relancées toutes les 4,8 s à 100 BPM : un trou à chaque tour, déduit des durées). La même boucle envoyée depuis le tableau des pistes suit le tempo.
- Cause : `rhythm/RhythmViewModel.kt:7345` (`stemToLive` appelle `sampleJob` sans tempo), `:8765` (`bpm = 0.0`) ; `PM/LivePads.kt:42` (`follows`). Bon chemin : `putOnLivePad`, `:7484-7500`. `docs/DECISIONS.md:963` : « les pads du morceau suivent aussi ».
- Acceptation : « Une boucle de la chanson envoyée dans le Live suit le tempo de mon projet, d'où que je l'envoie. »
- Test : `Cherche18RemixVersLeLiveTest#aLoopOfTheSongFollowsTheProjectsTempo`

### C18-remix-95 (gêne) : « Ramener » une version laisse les passages de la chanson et les voix sur les mauvaises briques
- Écran : Morceau ou Live, « Versions du morceau ». Gestes : une prise du Live garde une version ; échanger deux briques dont l'une porte un passage de la chanson ou une voix (« Échanger les parties ») ; « Ramener ».
- On voit : les briques reprennent leur ordre, le passage et la voix restent au numéro d'arrivée : ils jouent sur une autre brique.
- Cause : `PM/SongVersions.kt:110` (`restoreVersion` remet les briques sans toucher ce qui les désigne par leur numéro : `remix.cells`, `AudioClip.scene` ; `SongVersion`, `:12-21`, ne les garde pas) ; `rhythm/RhythmViewModel.kt:6291-6296`. Déplacer une brique, lui, emporte tout (`PM/Scenes.kt:336-359`). Même chose à lire, sans test : « Joue dans » d'un effet (`Insert.scenes`), les courbes par partie.
- Acceptation : « Quand je ramène une version, chaque passage de la chanson et chaque voix est sur la brique où il était. »
- Test : `Cherche18RemixVersionCaseTest#aVersionPutBackLeavesThePassageOnItsBrick`, `Cherche18RemixVersionsTest#aVersionPutBackLeavesTheVoiceOnItsBrick`

### C18-remix-96 (détail) : « → Live » sur un neuvième pad demande deux ↶
- Écran : Remix, puis Live. Gestes : les 8 pads du Live sont pris, « → Live », puis ↶.
- On voit : le son part, mais la grille reste à 12 pads ; un second ↶ la remet.
- Cause : `rhythm/RhythmViewModel.kt:7344` (`setLiveSize` fait sa propre étape, `:1079`, avant celle du son). `putOnLivePad` fait les deux en une (`:7485-7488`).
- Acceptation : « Un seul ↶ défait tout l'envoi : le son et la grille agrandie. »
- Test : `Cherche18RemixVersLeLiveTest#oneUndoTakesTheWholeGestureBack`

### C18-remix-97 (grave) : « Juste la voix sur mon beat » joue la voix sans le beat
- Écran : Remix, « Jouer avec mon morceau ». Gestes : un beat dans la brique A, morceau sans parties ; Sons › Remix › une chanson séparée › « Jouer avec mon morceau » › « Juste la voix sur mon beat » › « Mettre dans mon projet » (« Faire des briques avec ses parties » est déjà coché) ; ▶.
- On voit : le morceau joue les parties de la chanson sur des briques neuves et vides : la voix est seule, le beat de la brique A n'est dans aucune partie. Le choix qui promet le beat est justement celui qui l'enlève. Même chose avec « Toute la chanson ».
- Cause : `PM/SongSections.kt:102-117` (`withSongSections` ne prend que des briques vides), `PM/SongSections.kt:144` (case cochée dès que le morceau n'a pas de parties).
- Acceptation : « Quand je mets juste la voix sur mon beat, ▶ joue mon beat sous la voix, sans rien décocher. »
- Test : `Cherche18RemixVoixSurMonBeatTest#theVoiceAloneOnMyBeatIsHeardWithMyBeat` ; `#theWholeSongFromBriqueAIsHeardWithMyBeat`

### C18-remix-98 (gêne) : Sub et « Basse 2 » ne suivent plus une prise corrigée
- Écran : Clavier, piste avec une piste liée (Sub ou Basse 2). Gestes : enregistrer une prise, « Arrêter », puis « Remettre en rythme » ou « Refaire » ; ou « Garder ce que je viens de jouer ».
- On voit : la piste liée garde les anciennes notes : elle joue à côté de la mélodie, ou une prise jetée continue de sonner dessous. Le lien demande deux pistes égales : ensuite, plus rien ne la fait suivre.
- Cause : `rhythm/RhythmViewModel.kt:9946` (`editTakeNotes`), `:10002` (`removeTake`), `:10195` (`keepPlayed`) n'appellent pas `LinkedNotes.sync`, alors que `editTrackNotes` (`:8235`) et `followTakeNotes` (`:8249`) le font.
- Acceptation : « Quoi que je fasse de ma prise, la piste liée joue les mêmes notes. »
- Test : `Cherche18RemixPriseArretTest#theSubFollowsTheTakePutInTime` ; `#theSubLetsGoOfTheTakeRedone` ; `#theSubFollowsWhatIsKeptAfterwards`

### C18-remix-99 (gêne) : une prise sur une piste gelée s'écrit sans qu'on l'entende
- Écran : Clavier, piste gelée. Gestes : « Enregistrer », jouer, « Arrêter », ▶.
- On voit : les notes s'écrivent en silence dans la piste gelée ; le morceau joue toujours l'ancien son gelé, sans un mot. Avec une boucle d'une mesure, l'appli dit « Piste gelée… » mais la prise part quand même.
- Cause : `rhythm/RhythmViewModel.kt:9606` (`recordNoteOn`), `writeNoteOff` et `recordTake` sans `Freeze.isFrozen` ; `:9454-9460` (`toggleRecord`) ; ● toujours actif (`record/RecordBar.kt:463`).
- Acceptation : « Sur une piste gelée, ● me dit de la dégeler d'abord et n'enregistre rien. »
- Test : `Cherche18RemixPriseArretTest#aTakeOnAFrozenTrackIsRefusedAndSaysWhy`

### C18-remix-100 (gêne) : « Importer des notes » remplace l'air d'une autre piste
- Écran : Clavier, « Importer des notes ». Gestes : piste 1 › Notes › Importer des notes › Un son (ou Au micro) ; pendant l'attente, toucher la piste 2.
- On voit : les notes trouvées arrivent sur la piste 2 et remplacent son air ; la piste 1 reste comme avant. Si la piste 2 est gelée, les notes trouvées sont perdues.
- Cause : `rhythm/RhythmViewModel.kt:8180-8218` : la piste n'est lue qu'à la fin, par `editNotes` (`:8221-8229`).
- Acceptation : « Les notes trouvées arrivent sur la piste où je les ai demandées, même si j'en regarde une autre. »
- Test : `Cherche18RemixNotesImporteesTest#theNotesGoOnTheTrackTheyWereAskedForEvenIfAnotherIsShownMeanwhile`

### C18-remix-101 (détail) : ■ coupe à un pas la note encore tenue
- Écran : Clavier. Gestes : « Enregistrer », tenir une touche une mesure, puis ■ (ou la barre d'espace) sans la lâcher.
- On voit : la note gardée dure un seul pas au lieu d'une mesure. Avec « Arrêter » de la barre de prise, la longueur est juste.
- Cause : `rhythm/RhythmViewModel.kt:10635` (`toggleTransport` éteint la lecture avant `stopRecordingTake`, `:10657`), `:9561` (plus de position), `:9655` (`writeNoteOff` écrit un pas).
- Acceptation : « La note que je tiens quand j'arrête la musique garde sa vraie longueur. »
- Test : `Cherche18RemixPriseArretTest#aKeyHeldWhenTheMusicStopsKeepsItsLength`

### C18-remix-102 (détail) : « Garder ce que je viens de jouer » double une prise déjà gardée
- Écran : Clavier. Gestes : ▶ › « Enregistrer » › jouer › « Arrêter » › « Remettre en rythme » › rejouer une note › « Garder ce que je viens de jouer ».
- On voit : les notes de la prise reviennent une seconde fois, à côté de celles remises en rythme : on entend un bégaiement.
- Cause : `rhythm/RhythmViewModel.kt:10170` (`playedNoteOn` remplit la mémoire aussi pendant une prise).
- Acceptation : « Garder ce que je viens de jouer n'ajoute que ce qui n'est pas déjà dans ma prise. »
- Test : `Cherche18RemixPriseArretTest#whatIsKeptAfterwardsDoesNotDoubleTheTakeAlreadyKept`
- Déjà réparé sur la tête finie de REP-T17-PRISES, pas encore fusionnée (test rejoué vert le 2026-12-22) : à rejouer d'abord.

### C18-remix-103 (détail) : 303 : bouton tourné pendant la prise, « Rien n'a été joué »
- Écran : 303, morceau qui a déjà seize courbes. Gestes : « Enregistrer », tourner Coupure, « Arrêter ».
- On voit : la carte dit « Rien n'a été joué » ; la vraie raison (plus de place pour une courbe) n'est pas dite, alors qu'elle l'est quand on demande la courbe à la main.
- Cause : `rhythm/RhythmViewModel.kt:6482` (`recordGesture` sort sans rien dire), `:9912` (`takeEnded`) ; limite `PM/Automation.kt:314` ; le bon message : `rhythm/RhythmViewModel.kt:11771`.
- Acceptation : « Si le bouton que je tourne ne peut pas être gardé, l'appli me dit pourquoi. »
- Test : `Cherche18RemixPriseArretTest#anAcidTakeWithNoCurveLeftSaysWhy`

### C18-remix-104 (détail) : 303 : « Refaire » ne remet pas le bouton
- Écran : 303. Gestes : « Enregistrer », tourner Coupure, « Arrêter », « Refaire ».
- On voit : la courbe s'en va mais le bouton reste où la prise jetée l'avait mis : le son de départ est perdu.
- Cause : `rhythm/RhythmViewModel.kt:10032` (`removeTake` ne rend que les courbes), `:10412` (`setAcidSound` a écrit le son).
- Acceptation : « Refaire remet la 303 comme avant la prise, bouton compris. »
- Test : `Cherche18RemixPriseArretTest#redoingAnAcidTakePutsTheKnobBackToo`

### C18-remix-105 (grave) : ■ pendant l'enregistrement d'une case du Live fait perdre la prise
- Écran : Live. Gestes : l'appli ouverte depuis un moment, case vide, « Jouer et enregistrer ici », jouer deux mesures, ■ en haut (ou l'arrêt du clavier MIDI), puis finir la case (la toucher, « ■ Fin », ou quitter le Live).
- On voit : la case dit toujours qu'elle enregistre ; à la fin, « Rien n'a été joué : la case reste vide. » Tout ce que j'ai joué est perdu, « Garder ce que je viens de jouer » s'éteint aussi (lu). Avec l'appli ouverte depuis peu, la case garde trop de mesures (lu).
- Cause : `rhythm/RhythmViewModel.kt:10635-10693` (`toggleTransport` ne finit pas la case) ; `:5842-5871` (`stopCellRecording` lit `playedClock()`), `:10156-10163` (à l'arrêt, cette horloge est le temps depuis l'ouverture de l'appli, plus celui de la musique) ; `PM/LiveCells.kt` (`withRecordedCell` ne garde que les 16 dernières mesures). Même changement d'horloge que T17-02, autre chemin : la correction de T17-02 ne le répare pas (rejoué).
- Acceptation : « J'arrête la musique pendant que j'enregistre une case : ce que j'ai joué est dans la case. »
- Test : `Cherche18RemixCaseEnregistreeTest#stoppingTheMusicKeepsWhatTheCellRecorded`

### C18-remix-106 (gêne) : la pédale du clavier MIDI est entendue, mais pas gardée
- Écran : Live, clavier MIDI avec pédale. Gestes : case en enregistrement, pédale enfoncée, une note courte, pédale relevée plus tard, finir la case ; ou jouer pareil puis « Garder ce que je viens de jouer ».
- On voit : la note tenue pendant que je joue ressort courte (24 au lieu de 192).
- Cause : `rhythm/RhythmViewModel.kt:2966-2978` (`midiControl` ne donne la pédale qu'à la prise ●, `recordSustain`) ; `:5686-5690` (`liveNoteReleased`) et `:10176` (`playedNoteOff`) ne la lisent pas. Le 44 est le « Sustain » de l'écran dans la prise ● : une même réparation peut servir aux deux.
- Acceptation : « Une note tenue à la pédale est gardée aussi longue que je l'ai entendue. »
- Test : `Cherche18RemixCaseEnregistreeTest#aNoteHeldByThePedalIsHeldInTheCell`, `#aNoteHeldByThePedalIsHeldInWhatIsKeptAfterwards`

### C18-remix-107 (gêne) : « Enlever » retire un bout que je n'ai pas coché
- Écran : découpe, « Mesures » ou « Phrases », la tête sur le bout 1. Gestes : cocher le bout 3 (son numéro), tirer le trait de sa fin, « Enlever ». Autre chemin : cocher le bout 4, refaire « Mesures » (la coche s'éteint), toucher le bout 7, « Enlever ».
- On voit : le bout 3 reste coché mais c'est le bout 1 qui part ; sur l'autre chemin, c'est le 4 au lieu du 7 (↶ les rend).
- Cause : `remix/CutModel.kt:124`, `:237-243` : l'écran montre `chosen`, `remove` lit `ticked`, tenue à part ; `moveTo` (428-450) et `applyAuto` (317-320) ne mettent à jour que la première. Même racine que le 64 (↶) : une seule liste de coches réparerait les trois.
- Acceptation : « « Enlever » retire les bouts que je vois cochés, et aucun autre. »
- Test : `Cherche18RemixCochesTest#removeTakesTheTickedPieceEvenAfterItsEndWasMoved`, `#aTickClearedByANewCutNoLongerCountsForRemove`

### C18-remix-108 (détail) : « Phrases » glisse peu à peu à côté du temps
- Écran : découpe d'une chanson à 128 BPM, Voix. Gestes : « Coupes » › « Phrases », puis un bout après trois minutes.
- On voit : le début du mot est mangé : 33 ms de retard à 3:07. 128 est le pire cas ; 90, 100, 120 et 125 tombent juste.
- Cause : `remix/CutModel.kt:523` et `remix/StemBoardRouter.kt:672` arrondissent le temps à un nombre entier de pas de 8 échantillons, et l'écart s'ajoute à chaque temps.
- Acceptation : « Une phrase qui commence sur le temps est entière, au début comme à la fin de la chanson. »
- Test : `Cherche18RemixCochesTest#aPhraseFoundAfterThreeMinutesIsStillWhole`

### C18-remix-109 (gêne) : « Boucle » à côté d'un autre bout donne une boucle qui n'est pas en mesure
- Écran : découpe, « Phrases » ou « Attaques ». Gestes : la tête dans un bout serré contre le suivant, « Boucle ».
- On voit : une boucle ⟲ de 7 temps, ou de 1 temps et demi, qui se décale tout de suite.
- Cause : `PM/SongCuts.kt:393-402` (`loopPiece` choisit un nombre rond de temps, puis le rogne contre les voisins en gardant `loop = true`). Ne pas déborder sur le voisin est voulu (`SongCutsTest:119-122`) : choisir la longueur ronde qui tient. Même phrase que le 08, autre chemin.
- Acceptation : « Un bout marqué boucle fait un nombre entier de temps, et ne mange pas son voisin. »
- Test : `Cherche18RemixCochesTest#aLoopNextToAnotherPieceLastsAWholeNumberOfBeats`, `#aHitLoopedNextToAnotherLastsAWholeNumberOfBeats`

### C18-remix-110 (grave) : la prise chantée disparaît si je touche « Normaliser » pendant qu'elle s'enregistre
- Écran : Voix, piste qui a déjà une prise. Gestes : « Nouvelle prise », chanter, toucher « Normaliser » ou « Inverser » plus bas dans la même carte, arrêter.
- On voit : la nouvelle prise n'est ni sur la piste ni dans « Prises », et rien n'est dit. ↶ et la réouverture ne la rendent pas (lu) : le fichier part à la corbeille interne, effacée au bout de sept jours.
- Cause : `rhythm/RhythmViewModel.kt:2867-2899` (ces réglages ne regardent pas si le micro enregistre ; boutons jamais gris, `audiotracks/AudioTracksScreen.kt:584-588`) ; `PM/Takes.kt:61` (`withTake` refuse, le fichier de la piste a changé) ; `rhythm/RhythmViewModel.kt:2763-2782` (`placeTake` efface quand même la note de prise en attente). « Garder la sélection » et le passage refait ont le même chemin (lu).
- Acceptation : « Quoi que je touche pendant que je chante, ma prise est là quand j'arrête. »
- Test : `Cherche18RemixMicroTest#aTakeIsKeptWhenNormaliserIsTouchedWhileItRecords`, `#aTakeIsKeptWhenInverserIsTouchedWhileItRecords`

### C18-remix-111 (gêne) : « Refaire » un passage pendant qu'une autre partie joue fait chanter sur la mauvaise partie
- Écran : Voix. Gestes : une prise sur la partie A, choisir la partie B, ▶, puis « Refaire mes. 1-1 » de la prise de A.
- On voit : c'est la partie B qui joue pendant que je rechante le passage de A.
- Cause : `rhythm/RhythmViewModel.kt:2523-2530` (`recordPunch` appelle `selectScene`, qui en lecture ne fait que préparer la partie, `:3691` ; `recordAudio` arrête aussitôt la musique et l'attente est perdue). `docs/DECISIONS.md:750` promet que la musique repart au début de la partie.
- Acceptation : « Quand je refais un passage, j'entends la partie où il se trouve. »
- Test : `Cherche18RemixMicroTest#aPassageSungAgainWhileAnotherPartPlaysPlaysThePartOfTheTake`

### C18-remix-112 (gêne) : un réglage fait pendant qu'on rechante un passage est annulé
- Écran : Voix. Gestes : « Refaire mes. 1-1 », baisser le volume de la prise pendant l'enregistrement, laisser finir.
- On voit : le volume remonte tout seul à la fin (de 0,5 à 1,15). Pareil pour les fondus, le décalage et le départ (lu).
- Cause : `rhythm/RhythmViewModel.kt:2798-2825` (`placePunch` repart de la prise telle qu'elle était au début du passage) ; réglages actifs pendant la prise, `audiotracks/AudioTracksScreen.kt:600-680`.
- Acceptation : « Ce que je règle pendant que je rechante un passage reste réglé. »
- Test : `Cherche18RemixMicroTest#aVolumeSetWhileAPassageIsSungAgainStays`

### C18-remix-113 (gêne) : la fin de la chanson est coupée quand ses parties deviennent des briques
- Écran : Remix, « Jouer avec mon morceau ». Gestes : une chanson qui finit au début d'une mesure, projet sans parties, « Mettre dans mon projet » sans rien changer.
- On voit : la feuille dit que le morceau va s'allonger pour durer autant que la chanson, puis « La chanson dépasse la fin du morceau de 0:01 : sa fin sera coupée. » Moins d'une demi-mesure, et un bouton du message permet d'allonger.
- Cause : `remix/SongEnergy.kt:51` (une dernière mesure à moitié vide ne compte pas : bon pour trouver les parties) et `PM/SongSections.kt:115` (la durée du morceau est refaite avec ces mesures-là).
- Acceptation : « J'importe une chanson sans rien changer : je l'entends jusqu'à la dernière note. »
- Test : `Cherche18RemixFinDeChansonTest#theEndOfASongWhosePartsBecameBricksIsNotCut`

### C18-remix-114 (gêne) : en 3/4, les briques ne tombent pas sur les parties de la chanson
- Écran : Remix, « Jouer avec mon morceau », morceau en 3/4 sans parties. Gestes : « Mettre dans mon projet » sans rien changer.
- On voit : chaque brique dure les trois quarts de la partie qu'elle nomme (« Fin » commence au pas 480 au lieu de 640), et le dernier quart de la chanson est coupé (0:24).
- Cause : `PM/SongSections.kt:115` (les mesures trouvées, à quatre temps, sont posées comme des mesures du morceau).
- Acceptation : « Quelle que soit la mesure du morceau, la brique « Refrain » commence quand le refrain commence, et la chanson est entière. »
- Test : `Cherche18RemixFinDeChansonTest#inThreeBeatsABarTheBricksFallOnThePartsOfTheSong`, `#inThreeBeatsABarTheSongIsWhole`

### C18-remix-115 (détail) : la feuille annonce une coupe qui n'a pas lieu
- Écran : Remix, « Jouer avec mon morceau », chanson de plus de 256 mesures (près de 7 minutes, ou très rapide), briques cochées.
- On voit : « La fin de … sera coupée », alors que les briques la prennent entière.
- Cause : `remix/SongImportSheet.kt:165-187` (`importNotes` ne regarde pas si les briques sont cochées). La phrase reste juste sans briques ; elle vient de F53, qui ne couvre pas ce cas.
- Acceptation : « La feuille n'annonce une coupe que si la chanson sera coupée. »
- Test : `Cherche18RemixFinDeChansonTest#theSheetDoesNotAnnounceACutTheBricksAvoid`

### C18-remix-116 (gêne) : « Ramener » une version gardée en 4/4 dans un morceau passé en 3/4 : un trou après chaque brique
- Écran : Morceau, « Versions du morceau ». Gestes : morceau en 4/4, prise du Live (une version est gardée), « Réglages du morceau » › « Temps par mesure : » › « 3/4 », puis « Ramener ».
- On voit : chaque brique d'une mesure en dure deux, dont une grande partie en silence. Avant même de ramener, la liste annonce deux fois trop de mesures (« 4 mes. » pour 2).
- Cause : `PM/Scenes.kt:563-573` (`withBeatsPerBar` convertit briques et pistes, jamais `songVersions`) ; `PM/SongVersions.kt:110` ne convertit pas non plus, et une version ne retient pas sa mesure. Une boucle de 16 pas dans des mesures de 12 est arrondie à 24 (`PM/Scenes.kt:34`).
- Acceptation : « Quand je ramène une version après avoir changé la mesure, ses briques gardent leur nombre de mesures, et la liste annonce le bon. »
- Test : `Cherche18RemixVersionsTest#aVersionKeptIn44PutBackIn34HasBarsOfThreeBeats`, `#theListOfVersionsKeepsItsCountOfBars`

### C18-remix-117 (gêne) : « Ramener » une version rend la courbe d'un effet ou d'une piste retirés à ce qui a pris leur place
- Écran : Morceau, « Versions du morceau ». Gestes : un Filtre avec une courbe sur tout le morceau, prise du Live, « Retirer l'effet », ajouter un Chorus, « Ramener ». Ou bien : piste ajoutée avec une courbe de volume, prise du Live, « Supprimer la piste », « Ajouter une piste », « Ramener ».
- On voit : l'ancienne courbe du filtre bouge les réglages du chorus ; celle de la piste supprimée monte et baisse la piste neuve.
- Cause : `PM/SongVersions.kt:126-131` (`withSongCurvesOf`, `exists` ne regarde que le numéro de la piste, jamais l'effet) ; `addTrack` reprend le premier numéro libre (`PM/Tracks.kt:131`). Contraire à DECISIONS.md:179 et à `withoutStaleInsertLanes` (`PM/Automation.kt:342`).
- Acceptation : « Quand je ramène une version, une courbe ne revient que sur l'effet et la piste pour lesquels je l'ai dessinée. »
- Test : `Cherche18RemixVersionsTest#aVersionPutBackDoesNotDriveAnotherEffect`, `#aVersionPutBackDoesNotDriveANewTrack`

### C18-remix-118 (gêne) : l'autre prise d'une voix ne suit pas le morceau
- Écran : Voix (pistes audio). Gestes : deux prises sur « Tout le morceau » à partir de la mesure 2, « Insérer après la partie 1 » (ou passer en 3/4), puis « Prises (2) » et choisir l'autre.
- On voit : l'autre prise part à l'ancienne place, une mesure trop tôt (en 3/4 : au milieu d'une mesure). Celle qu'on entendait avait bien suivi.
- Cause : `PM/Arrangement.kt:38-51` et `PM/Scenes.kt:572` ne déplacent que `t.clip`, ni `previous` ni `older` ; `chooseTake` (`PM/AudioTracks.kt:317`) la rend telle quelle. Déplacer une brique, lui, emporte les trois (`PM/Scenes.kt:354`).
- Acceptation : « Quand je choisis une autre prise après avoir changé le morceau, elle part au même endroit que celle que j'entendais. »
- Test : `Cherche18RemixAutresPrisesTest#theOtherTakesFollowThePartsPutBefore`, `#theOtherTakesFollowTheMetre`

### C18-remix-119 (gêne) : un bout posé « à la mesure 80 » tombe à la mesure 64
- Écran : Remix, « Découper la chanson ». Gestes : dans « Morceau », retirer toutes les parties (la chanson séparée reste dans le projet), puis découper un bout de la mesure 80 et toucher « Dans le morceau ».
- On voit : le message dit « à la mesure 80 », mais le son est posé sur la toute fin de la mesure 64 et s'entend seize mesures trop tôt. Avant la mesure 64, tout va bien.
- Cause : sans partie, `rhythm/RhythmViewModel.kt:7461` pose un son de brique (`song = false`), dont le départ est borné à 1023 pas (`PM/AudioTracks.kt:160`, `MAX_START` `:224`) ; `remix/StemBoardRouter.kt:767` annonce le pas demandé, pas celui obtenu.
- Acceptation : « Un bout envoyé dans le morceau se pose à la mesure que l'appli m'annonce, même tard dans la chanson. »
- Test : `Cherche18RemixLoinTest#aPieceOfBarEightyIsPutOnTheBarSaid`

### C18-remix-120 (détail) : l'atelier tout replié après avoir supprimé la chanson ouverte
- Écran : Remix, atelier, au moins deux chansons. Gestes : ouvrir une chanson en touchant son nom, la supprimer (poubelle, confirmer).
- On voit : toutes les chansons restantes sont repliées, aucun bout à l'écran. Si l'on supprime la chanson ouverte d'office, sans l'avoir touchée, la suivante s'ouvre bien.
- Cause : `remix/WorkshopScreen.kt:141-145` (`else -> open` ne vérifie pas que la chanson existe encore) ; `:263` la supprime sans oublier `open`. Lu, non joué : même suite en enlevant le dernier bout de la chanson ouverte (`:139`).
- Acceptation : « Quand je supprime la chanson ouverte dans l'atelier, la suivante s'ouvre et je vois ses bouts. »
- Test : `Cherche18RemixAtelierSuiteTest#theNextSongOpensWhenTheOneTouchedIsDeleted`

### C18-remix-121 (détail) : le modèle arrêté par Android repart de zéro
- Écran : Remix, « Télécharger le modèle ». Gestes : Android arrête le téléchargement (Android 15 et plus : 6 h de travail sans rouvrir l'appli, donc très rare), puis relancer.
- On voit : tout repart de 0 % (174 Mo), alors qu'une connexion coupée, elle, reprend où elle en était. Lu, non joué : même chose pour le fichier en cours du modèle de « Générer un son » (359 Mo au plus).
- Cause : `remix/SeparationService.kt:160` (`onTimeout` lève le même drapeau que « Annuler »), puis `download/VerifiedDownload.kt:57-59` et `:83` (une annulation jette ce qui est arrivé).
- Acceptation : « Quand Android arrête le téléchargement du modèle, relancer reprend où il en était. »
- Test : `Cherche18RemixLimiteTest#whatCameBeforeAndroidsDailyLimitIsKept`

### C18-remix-122 (détail) : la recherche de l'atelier dit qu'un bout n'existe pas, alors qu'un filtre le cache
- Écran : Remix, atelier. Gestes : toucher « Batterie » (ou « Récents », ou un autre filtre), puis chercher le nom d'un bout de voix.
- On voit : « Aucun bout ne s'appelle « … » », ce qui est faux. « Tout montrer » efface aussi la recherche : il faut retaper le nom.
- Cause : `remix/WorkshopScreen.kt:149-151` (le filtre ET le nom), `:342` (la phrase ne parle que du nom), `:178` (« Tout montrer » vide les deux).
- Acceptation : « Quand un filtre cache le bout que je cherche, l'appli me le dit au lieu de dire qu'il n'existe pas. »
- Test : `Cherche18RemixAtelierChercheTest#aPieceHiddenByAFilterIsNotSaidMissing`

### C18-remix-123 (gêne) : un bout coupé pile sur la mesure se pose une double-croche trop tôt dans le morceau
- Écran : Remix, découpe ou atelier, « Dans le morceau ». Gestes : une chanson à 124 BPM, « Coupes : Mesures », musique arrêtée, envoyer la mesure 2 sur une piste ; ou plusieurs bouts ensemble, même en lecture.
- On voit : le bout part un seizième de mesure trop tôt (environ 0,12 s, il boite contre la batterie) et le message dit « à la mesure 1 ». Sur huit mesures, quatre tombent mal. Pareil à beaucoup de tempos (95, 110, 122, 126, 140, 174…) ; 90, 100, 120, 125 et 128 tombent juste.
- Cause : `remix/StemBoardRouter.kt:842` (`StemRouting.stepOf` coupe vers le bas avec une tolérance de 0,000001 pas) alors que les coupes sont arrondies à l'échantillon (`PM/SongCuts.kt:300` et `:312`), donc parfois un demi-échantillon avant le temps.
- Acceptation : « Un bout qui commence sur une mesure de la chanson se pose sur cette mesure, à tous les tempos, et le message la nomme. »
- Test : `Cherche18RemixPileMesureTest#atAHundredAndTwentyFourEachBarGoesOnItsBar`

### C18-remix-124 (détail) : « Annuler » après plusieurs bouts envoyés ensemble n'en reprend qu'un
- Écran : Remix, atelier, bandeau. Gestes : « Retoucher » un bout, « Coupes : Mesures », cocher trois bouts, « Dans le Live », toucher ← pendant qu'ils partent encore (chanson autre que celle du projet), puis « Annuler » dans le bandeau de l'atelier.
- On voit : le bandeau nomme les trois bouts avec un seul « Annuler » ; il répond « Annulé : le bout est retiré. », deux bouts restent sur les pads. Le ↶ de l'appli les enlève encore.
- Cause : `remix/StemBoardRouter.kt:594-602` (la fin du lot réunit les messages mais laisse `landed` au dernier bout), `:425-427` (`lastUse` ne garde que le dernier).
- Acceptation : « Quand j'envoie plusieurs bouts ensemble, “Annuler” les reprend tous, ou ne m'est pas proposé. »
- Test : `Cherche18RemixAnnulerLotTest#undoOfThreePiecesSentTogetherTakesTheThreeBack`

### C18-remix-125 (gêne) : une chanson trop loin de mon tempo est comptée plus courte qu'on ne l'entend
- Écran : page Remix, morceau et fichier partagé. Gestes : un projet rapide qui a déjà sa batterie (200 BPM dans le test), « Mettre dans mon projet » une chanson à moins de la moitié de ce tempo (90 BPM, 3 minutes), garder le tempo du projet.
- On voit : un message dit que la chanson est trop loin pour être calée (limite voulue, de la moitié au double) et elle joue à sa vitesse, 3:00 ; mais le projet la compte calée, 1:21 : la brique faite « aussi longue que la chanson » dure 1:22 et la coupe à moins de la moitié, l'alerte « la chanson dépasse la fin » se tait, la page continue de dire qu'elle « se cale sur le tempo ». Témoin vert : au double exactement, elle est calée et bien comptée. Lu, non joué : le fichier dure comme les parties, donc coupé pareil ; plus du double dans l'autre sens, un silence à la fin ; même mauvais compte quand la copie échoue faute de mémoire ; couper « Caler au tempo » rétablit le compte.
- Cause : `PM/Remix.kt:84-85` (`stretchFor` n'a pas de borne, et `remixSteps`, `remixSpans`, `withRemixPlaced`, `PM/RemixOverrun.kt:14-20`, `remixSecondsPerStep` de `PM/StemEdits.kt:103` s'en servent) alors que le lecteur renonce hors de 0,5 à 2 (`rhythm/RhythmViewModel.kt:6549-6552`, `:6592`, `:6644`) ; textes : `remix/RemixScreen.kt:1262-1263`, `remix/SongImportSheet.kt:169`.
- Acceptation : « Quand la chanson est trop loin de mon tempo pour être calée, sa longueur et la fin du morceau suivent ce que j'entends, et l'écran ne dit pas qu'elle est calée. »
- Test : `Cherche18RemixTropLoinTest#aSongTooFarToBeFittedLastsWhatIsHeard`, `#thePartMadeForItHoldsAllOfIt`

### C18-remix-126 (gêne) : « Rejouer la voix en notes » ne répond pas depuis une brique placée après la chanson
- Écran : page Remix, un morceau plus long que la chanson. Gestes : montrer une brique dont la première place est après la fin de la chanson (une outro), « Rejouer la voix en notes » ou « Rejouer la basse en notes ».
- On voit : rien, ni piste ni message, bouton pourtant allumé. Depuis une brique où la chanson joue, il répond (témoins verts). « Rejouer la basse sur l'Acid 303 » passe par la même fonction (lu, non joué).
- Cause : `rhythm/RhythmViewModel.kt:7226` (`stemToNotes` sort sans un mot quand la partie commence après la fin de la chanson, alors que la suite, `:7230-7240`, sait repartir du début) ; boutons toujours allumés, `remix/RemixScreen.kt:909-913`.
- Acceptation : « Quand je demande la voix ou la basse en notes, j'ai toujours une piste ou une phrase qui dit pourquoi non. »
- Test : `Cherche18RemixNotesApresFinTest#theVoiceInNotesAnswersFromABrickAfterTheSong`, `#theBassInNotesAnswersFromABrickAfterTheSong`

### C18-remix-127 (gêne) : la basse ou la voix en notes s'écrit dans la mauvaise brique si une autre s'affiche pendant l'analyse
- Écran : page Remix. Gestes : brique A montrée, « Rejouer la basse sur l'Acid 303 » (ou « Rejouer la voix en notes »), puis montrer la brique B avant la fin de l'analyse.
- On voit : la ligne Acid de B est remplacée par la basse de A, à la longueur de A, et A n'a rien ; pour la voix, la piste neuve joue dans B et reste vide dans A. Le message ne nomme pas la brique. Un ↶ rend B. Sans changer de brique, tout va bien (témoins verts). Lu, non joué : quand le morceau joue et que l'écran le suit, la brique change toute seule ; la basse sur une piste à elle passe par le même chemin.
- Cause : `rhythm/RhythmViewModel.kt:7213-7280` (`stemToNotes` compte les mesures avec la brique du geste, puis écrit par un `session.edit` simple, donc dans la brique montrée à la fin) ; les autres résultats tardifs gardent leur brique (`placeInCell`, `writeLiveNote`). Voulu : `docs/DECISIONS.md:987`, « la brique affichée ».
- Acceptation : « Quand je demande la basse ou la voix en notes, elles arrivent dans la brique où je les ai demandées, même si une autre s'affiche entre-temps. »
- Test : `Cherche18RemixNotesAutreBriqueTest#theBassOnThe303StaysInTheBrickItWasAskedFrom`, `#theVoiceInNotesStaysInTheBrickItWasAskedFrom`

### C18-remix-128 (détail) : « Refaire » un passage sur une piste pleine oublie la plus vieille prise sans le dire
- Écran : Voix, choix des prises. Gestes : une piste qui a déjà ses huit prises, « Refaire » la mesure 1.
- On voit : la plus vieille prise n'est plus dans la liste, sans un mot. Une prise entière, elle, prévient (« Huit prises gardées : la plus ancienne… Annuler la ramène. », témoin vert). La limite de huit est voulue, seule la phrase manque.
- Cause : `rhythm/RhythmViewModel.kt:2798-2836` (`placePunch` n'appelle pas `takeForgets` et n'écrit pas `_done`, comme le fait `placeTake`, `:2766-2778`) ; la coupe est dans `PM/AudioTracks.kt:44-48`.
- Acceptation : « Quand je refais un passage et que la piste a déjà huit prises, l'appli me dit laquelle est oubliée et qu'Annuler la ramène. »
- Test : `Cherche18RemixHuitPrisesTest#aPassageSungAgainOnAFullTrackSaysWhichTakeGoes`

### C18-remix-129 (gêne) : ce que je change pendant « Normaliser » est défait, et la prise que je viens de choisir s'en va
- Écran : Voix, une longue prise. Gestes : « Normaliser » ; pendant que « Normalisation… » s'affiche, choisir l'autre prise dans « Prises », ou bouger le volume, ou « Vider la piste ».
- On voit : à la fin, la prise choisie n'est plus ni sur la piste ni dans « Prises » (il reste la première, brute et normalisée, sous le même numéro) ; le volume revient à son ancienne valeur ; la piste vidée se remplit. Rien n'est dit. ↶ ramène tout, jusqu'à la fermeture du projet. « Inverser », « Garder la sélection » et « Recaler sur le tempo » suivent le même chemin (lu). La fenêtre est courte : une demi-seconde à deux secondes pour trois minutes de voix (estimé, non mesuré), presque rien pour une prise courte.
- Cause : `rhythm/RhythmViewModel.kt:2867-2905` (le réglage garde le son lu au toucher) et `:2241-2246` (`putClip` le remet entier, sans regarder si la piste a changé) ; boutons jamais gris (`audiotracks/AudioTracksScreen.kt:404`, `:584-588`).
- Acceptation : « Ce que je change sur une piste pendant qu'un son se prépare reste comme je l'ai mis, et aucune prise ne disparaît. »
- Test : `Cherche18RemixPendantNormaliserTest#theTakeChosenWhileNormaliserWorksIsNotLost`, `#theVolumeSetWhileNormaliserWorksStays`, `#aTrackEmptiedWhileNormaliserWorksStaysEmpty`

### C18-remix-130 (grave) : dans une case du Live, le micro s'arrête tout seul à 40 s et l'écran dit qu'il enregistre toujours

- Écran : Live, case vide d'une piste audio. Gestes : à 120 BPM, « Jouer et enregistrer ici », chanter une minute, puis « ■ Fin ».
- On voit : rien. À 40 s (50 s à 90 BPM, 30 s à 174) le micro se coupe, la prise se pose dans la case et se lance toute seule ; « ■ Fin » et le cadre rouge restent, aucun message. Tout ce qui est chanté ensuite est perdu : la case garde les 16 dernières mesures des 40 premières secondes, pas celles qu'on vient de chanter.
- Cause : `rhythm/RhythmViewModel.kt:5763-5795`, `recordAudioCell` borne le micro (`maxSeconds` = 16 mesures + 8 s) et, quand il revient seul, pose la prise sans vider `_cellRecording` ni rien dire. La règle écrite est l'inverse : « Pas de durée maximale », « on garde les dernières mesures » (`docs/DECISIONS.md:951`).
- Acceptation : « Je chante une minute dans une case du Live, je touche ■ Fin : la case joue les dernières mesures que j'ai chantées ; tant que ■ Fin est affiché, le micro écoute. »
- Test : `Cherche18RemixCaseMicroTest#theCellDoesNotSayItRecordsOnceTheMicrophoneHasStopped`, `#aLongTakeKeepsItsLastBars` (témoin vert : `#control_aShortTakeIsPlacedAtItsEnd`)

### C18-remix-131 (détail) : « Boucle » touché pendant qu'on écoute le bout coupe le son au lieu de le faire tourner

- Écran : Remix › « Découper la chanson ». Gestes : ▶ sur la vignette du bout qui est sous le trait orange, puis « Boucle » pendant qu'on l'entend.
- On voit : « Boucle » s'allume, le bout est bien marqué en boucle, mais le son s'arrête net. Il faut toucher ▶ de nouveau pour l'entendre tourner ; un second « Boucle » enlève la boucle. Bout pas encore lancé : « Boucle » le fait tourner tout de suite, comme l'aide le promet.
- Cause : `remix/CutScreen.kt:742-746` demande `play(bout, loop = true)` et `remix/StemBoardRouter.kt:159-163` lit « le même bout, déjà joué » comme un arrêt, sans regarder `loop`.
- Acceptation : « J'écoute un bout, je touche Boucle : il continue et tourne en rond. »
- Test : `Cherche18RemixBoucleEcouteeTest#loopTouchedWhileThePieceIsHeardLoopsIt` (témoin vert : `#control_loopTouchedInSilenceLoopsIt`)

### C18-remix-132 (gêne) : après « Accueil » puis « Continuer », le Remix rouvre la découpe laissée ouverte, même celle d'une autre chanson

- Écran : Mode simple, Remix › « Découper la chanson ». Gestes : laisser la découpe ouverte, « Plus » › « Accueil », « Continuer », « Plus » › « Remix ». Ou la même chose avec une autre chanson, découpée depuis « Bibliothèque de sons ».
- On voit : l'écran de découpe, pas la page du Remix. Avec l'autre chanson, le projet qui joue « Boys » rouvre sur « Nuit », et ce qu'on y coupe est pris dans la mauvaise chanson. « Retour » en sort. C'est la demande de Benjamin (v37.4, n° 3) qui ne tient pas dans l'appli entière : `RemixHomeOnNewVisitTest` rejoue un montage sans la clé fautive, donc reste vert.
- Cause : `ui/AppRoot.kt:3272-3278`, la clé `coverSeen` change au passage de l'accueil et fait oublier `drawnFor` (`:277-289`), qui renaît avec la visite neuve : aucun écart n'est vu, `CutVisits` garde la découpe ouverte. Prouvé en figeant cette clé dans un arbre d'essai. Derrière, une seconde cause : `closeApart` (`rhythm/RhythmViewModel.kt:6815`) n'est appelé que par la sortie de la découpe, jamais par `goHome` (`ui/AppRoot.kt:637-639`), et « Découper la chanson » rouvre alors « Nuit ».
- Acceptation : « Je quitte le studio pendant une découpe et j'y reviens : le Remix s'ouvre sur sa page, et “Découper la chanson” ouvre la chanson de mon projet. »
- Test : `Cherche18RemixChansonAPartTest#theProjectsCutIsNotStillOpenAfterHome`, `#anotherSongsCutIsNotStillOpenAfterHome` (témoin vert : `#control_closedFirstTheRemixPageCutsTheProjectsSong`)

### C18-remix-133 (grave) : chanter l'Intro après un Refrain pris un peu en avance coupe et perd la prise de l'Intro, et retire la voix du Refrain

- Écran : partout, le ● du haut avec le micro, dans un morceau. Gestes : montrer le Refrain, ●, chanter en partant un peu avant le « 1 » (40 ms suffisent), ■ ; montrer l'Intro (la partie juste avant), ●, chanter 8 secondes, ■.
- On voit : la prise de l'Intro remplace celle du Refrain sur la piste « Voix », sans un mot. Et de ces 8 secondes il reste 0,27 s, la fin : le début n'est jamais écrit, ni « Prises », ni « Annuler » ne le rendent. S'il reste moins d'un dixième de seconde, l'appli dit « La prise est trop courte ou le micro n'a rien donné. ». La voix du Refrain, elle, se retrouve dans « Prises ». Le Refrain chanté pile sur le « 1 », tout va bien.
- Cause : `rhythm/TakeVault.kt:123-139` (`store`) avance le début du clip de croches entières pour garder la levée (voulu, `docs/DECISIONS.md:726`), donc le clip du Refrain commence dans l'Intro. `PM/Takes.kt:111-114` (`micTrackFor`) croit alors reprendre le même passage et rend la même piste ; `PM/Takes.kt:18-19` (`takeStart`) garde le début de l'ancienne prise ; `rhythm/RhythmViewModel.kt:2680` (`cutFrames`) coupe tout ce qui est chanté avant. Règle écrite : « jamais une autre prise » (`docs/DECISIONS.md:216`).
- Acceptation : « Je chante le Refrain, puis l'Intro : les deux voix restent dans le morceau, et l'Intro est gardée du début à la fin. »
- Test : `Cherche18RemixVoixEnAvanceTest#theIntroSungAfterTheRefrainIsKeptWhole`, `#singingTheIntroNeverTakesTheRefrainAway` (témoin vert : `#control_onTimeTheIntroIsKeptWhole`, `#control_onTimeTheRefrainStaysWhenTheIntroIsSung`)

### C18-remix-134 (gêne) : rechanter une partie prise un peu en avance ajoute une seconde voix, et les deux chantent ensemble

- Écran : partout, le ● du haut avec le micro, dans un morceau. Gestes : montrer le Refrain, ●, chanter en partant un peu avant le « 1 », ■ ; encore ● sur le Refrain, rechanter, ■.
- On voit : la seconde prise part sur une nouvelle piste « Voix », et les deux voix se jouent l'une sur l'autre ; l'ancienne s'entend aussi pendant qu'on rechante. Chantée pile sur le « 1 », la seconde remplace la première. « Nouvelle prise », sur la piste, remplace bien.
- Cause : comme C18-remix-133 : le clip, avancé pour garder la levée, commence dans la partie d'avant, donc `PM/Takes.kt:111-115` (`micTrackFor`) ne reconnaît plus le même passage et prend une piste vide ; seule la piste enregistrée est coupée pendant la prise (`rhythm/RhythmViewModel.kt:2610-2612`).
- Acceptation : « Je rechante le Refrain : la nouvelle voix prend la place de l'ancienne, même si j'étais parti un peu avant le “1”. »
- Test : `Cherche18RemixVoixEnAvanceTest#singingTheRefrainAgainReplacesIt` (témoin vert : `#control_onTimeTheRefrainIsReplaced`)

### C18-remix-135 (gêne) : allonger l'Intro décale le Refrain, mais pas sa voix si elle part un peu avant le « 1 »

- Écran : Morceau. Gestes : chanter le Refrain en partant un peu avant le « 1 », puis toucher « + » sur les répétitions de l'Intro.
- On voit : le Refrain part quatre mesures plus tard, sa voix reste où elle était : elle chante sur l'Intro. « Annuler » remet tout. Chantée pile sur le « 1 », la voix suit.
- Cause : `PM/Arrangement.kt:41-50` (`followArrangement`) attache le clip à la partie où il commence ; avancé par la levée (`rhythm/TakeVault.kt:123-139`), il commence dans l'Intro. Déplacer ou retirer l'Intro passe par le même calcul (lu, non joué).
- Acceptation : « J'allonge l'Intro : la voix du Refrain se décale avec le Refrain, même si elle part un peu avant le “1”. »
- Test : `Cherche18RemixVoixEnAvanceTest#aLongerIntroMovesTheRefrainWithItsVoice` (témoin vert : `#control_onTimeALongerIntroMovesTheVoiceToo`)

### C18-remix-136 (gêne) : en 3/4, la basse rejouée sur l'Acid 303 se décale au bout de dix mesures

- Écran : Remix, « Rejouer la basse sur l'Acid 303 ». Gestes : morceau en 3/4 (Morceau, « Réglages du morceau », « Temps par mesure »), une brique de plus de dix mesures, puis ce bouton.
- On voit : la ligne fait 128 pas, soit dix mesures et deux temps : elle reprend au troisième temps de la mesure 11, et la basse reste décalée jusqu'à la fin de la brique. En 4/4, ou dans une brique plus courte, elle retombe juste.
- Cause : `rhythm/RhythmViewModel.kt:7221` (`stemToNotes`) borne la ligne à `AcidPattern.MAX_STEPS` (128) sans arrondir à la mesure ; le moteur boucle à cette longueur (`engine/src/main/cpp/core/AcidTrack.cpp:120`). Ailleurs l'appli coupe exprès à des mesures entières (`PM/Scenes.kt:553-562`). « Rejouer la basse en notes » a la même borne à 256, donc le même décalage après 21 mesures (lu, non joué).
- Acceptation : « En 3/4, la basse de ma chanson rejouée sur l'Acid 303 reste calée sur les mesures jusqu'au bout de la brique. »
- Test : `Cherche18RemixBasseTroisTempsTest#inThreeBeatsTheBassOfALongBrickLoopsOnTheBar` (témoin vert : `#control_inThreeBeatsTheBassOfAShortBrickLoopsOnTheBar`, `#control_inFourBeatsTheBassOfALongBrickLoopsOnTheBar`)

### C18-remix-137 (gêne) : la chanson placée sur le Drop n'y reste pas quand le morceau change avant lui

- Écran : Remix, « place-la au début de : Drop », puis Morceau. Gestes : poser la chanson séparée au début du Drop, puis allonger l'Intro, insérer une partie avant le Drop, ou enlever l'Intro.
- On voit : le Drop se déplace, la chanson reste à son ancienne mesure. Intro passée de 8 à 12 passages : elle entre quatre mesures avant le Drop ; Intro enlevée : huit mesures après. Une voix enregistrée au même endroit suit, elle. Rien n'est dit ; seuls le texte de Remix (« La chanson entre à la mesure… ») et la bande du Morceau le montrent.
- Cause : `PM/Arrangement.kt:23-114` (`followArrangement`) déplace les pistes audio et les courbes, jamais `remix.atStep` ; la lecture compte depuis cette place (`PM/Remix.kt:145`, `rhythm/RhythmViewModel.kt:6691-6697`). L'export et le déplacement d'une partie passent par le même calcul (lu, non joué). Une chanson placée au tout début (`atStep` 0) doit y rester.
- Acceptation : « Quand j'ai placé ma chanson au début du Drop, elle entre toujours au début du Drop, même si j'allonge, j'ajoute ou j'enlève une partie avant lui. »
- Test : `Cherche18RemixPlaceSuitTest#aLongerIntroKeepsTheSongOnTheDrop`, `#aPartInsertedBeforeKeepsTheSongOnTheDrop`, `#aRemovedIntroKeepsTheSongOnTheDrop` (témoin vert : `#control_aRecordedVoiceFollowsTheDrop`, `#control_aPartAddedAfterKeepsTheSongOnTheDrop`)

### C18-remix-138 (gêne) : « Fill » et « Couper » font repartir du début le passage de chanson d'une brique

- Écran : Morceau, feuille d'une partie, « Fill » ; ou « Couper » sur une partie réglée à sa propre longueur. Gestes : une brique qui boucle un passage de la chanson sur quatre mesures, une partie de huit mesures, puis « Fill ».
- On voit : sur la dernière mesure, l'Acid 303 continue où il en était (mesure 8), mais le passage de la chanson repart de sa première mesure. Pareil à la coupe d'une partie de six mesures après la deuxième. Quand la coupe tombe sur un multiple de la boucle, rien ne s'entend.
- Cause : `PM/PartIntents.kt:230-233` (`fillAtEnd`) et `PM/SongTimeline.kt:183-185` (`splitSongPart`) retiennent où en est chaque piste d'après `partKeys`, qui ne contient pas `SongPart.REMIX`. Le reste sait le faire : `PM/Scenes.kt:145` garde cette valeur pour le Remix et `rhythm/RhythmViewModel.kt:4406` l'envoie au moteur (lu jusqu'au moteur, son non mesuré).
- Acceptation : « Quand j'ajoute un Fill ou que je coupe une partie, le passage de ma chanson continue où il en était, comme les autres pistes. »
- Test : `Cherche18RemixPlaceSuitTest#aPassageOfTheSongGoesOnUnderTheFill`, `#aPassageOfTheSongGoesOnWhenThePartIsCut` (témoin vert : `#control_theAcidLineGoesOnUnderTheFill`, `#control_theAcidLineGoesOnWhenThePartIsCut`)

### C18-remix-139 (grave) : une deuxième case du Live enregistrée à la suite de la première : « ■ Fin » ne coupe plus le micro

- Écran : Live, deux cases vides de pistes audio. Gestes : « Jouer et enregistrer ici » sur la première ; pendant qu'elle enregistre, la même chose sur la deuxième ; chanter deux mesures, puis « ■ Fin ».
- On voit : l'écran dit que c'est fini, mais le micro écoute encore, jusqu'à 40 s après son départ (à 120 BPM). La deuxième case reste vide tout ce temps, puis reçoit d'un coup 16 mesures au lieu de 2, avec les bruits de la pièce, et se lance toute seule. Comme seules les 16 dernières mesures sont gardées, ce qu'on a chanté peut être coupé (déduit du code).
- Cause : `rhythm/RhythmViewModel.kt:5784`, la prise de la première case, qui finit juste après, vide `cellMic` alors que le micro de la deuxième y est déjà rangé (`:5768`) ; « ■ Fin » arrête alors un micro absent (`:5848`). Même défaut dans la branche d'erreur (`:5778-5783`, qui éteint l'enregistrement de l'autre case) et pour `cellMicDropped`, partagé. Différent du 130, où l'écran dit qu'il enregistre alors que le micro est coupé.
- Acceptation : « J'enregistre une case puis une autre à la suite : ■ Fin coupe le micro tout de suite, et chaque case garde juste ce que j'y ai chanté. »
- Test : `Cherche18RemixDeuxCasesMicroTest#finStopsTheMicrophoneOfTheSecondCell`, `#theSecondCellHoldsWhatWasSungIntoIt` (témoins verts : `#control_oneCellAlone`, `#control_oneCellAfterTheOther`)

### C18-remix-140 (gêne) : ▶ sur un bout court : environ 1,5 s de silence avant le son

- Écran : découpe, tableau des pistes, « Mes bouts », atelier, avec la chanson du projet. Gestes : « Écouter le bout », ou relâcher « Début » / « Fin », ou toucher un bout.
- On voit : le bouton dit que ça joue, mais rien ne sort pendant une seconde et demie ; puis le bout part. Vrai pour les bouts courts : ceux que le PC prépare en moins de 30 ms (jusqu'à 8 à 10 s de musique, mesuré ; 3 à 5 s sur un téléphone, estimé). « Boucle » et « Tes bouts » n'ont pas ce défaut (ils ont le 65), ni les bouts d'une autre chanson.
- Cause : `remix/StemBoardRouter.kt:883` (`PlayFirst.play` appelle `remixVm::stop`, branché à `ui/AppRoot.kt:3894` et `:4201`) ; `remix/RemixViewModel.kt:170-195` et `:245` : `stop()` rend toujours la place 30 ms plus tard, même si rien ne jouait, et vide la pré-écoute du moteur où le bout vient d'être posé. Le lecteur du téléphone prend le relais après 1500 ms (`guide/GuideListen.kt:89-165`).
- Acceptation : « Je touche ▶ sur un bout : il part tout de suite. »
- Test : `Cherche18RemixTravauxCroisesTest#aPieceJustPlayedStaysInTheEngine` (témoin vert : `#withoutTheRemixToStopThePieceStays`)

### C18-remix-141 (grave) : « Retirer du morceau » pendant « Calage de la chanson au tempo… » fige l'écran

- Écran : page Remix. Gestes : ajouter une chanson à un projet qui garde son tempo (ou changer le tempo, ou rouvrir le projet) ; pendant « Calage de la chanson au tempo… », toucher « Retirer du morceau » ou choisir une autre chanson.
- On voit : plus rien ne répond jusqu'à la fin du calage. Mesuré sur PC : 17 à 22 s pour une chanson de 4 min, 6 s pour 1 min. Au-delà de 5 s, le téléphone peut dire que l'appli ne répond pas. Seules les 600 premières ms y échappent.
- Cause : `engine/src/main/java/com/pocketstudio/engine/NativeStems.kt:16-43` : `extract`, `peaks`, `stretched` et `close` partagent un verrou, tenu pendant tout le calage ; `rhythm/RhythmViewModel.kt:6664` (`pushRemix`, atteint aussi par `useSong`) et `:6887` appellent `close()` sur le fil de l'écran. Le bouton n'est jamais grisé (`remix/RemixScreen.kt:922`). Lu, non joué : ouvrir un autre projet (`RhythmViewModel.kt:820`) passe par la même fermeture, et ▶ du tableau attend le même verrou.
- Acceptation : « Je retire ou je change la chanson pendant le calage : l'écran répond tout de suite. »
- Test : `Cherche18RemixTravauxCroisesTest#takingTheSongOffWhileItIsFittedDoesNotFreezeTheScreen` (témoin vert : `#takingTheSongOffOnceItPlaysIsImmediate`)

### C18-remix-142 (grave) : une prise au micro dans une case du Live est perdue sans un mot si un autre son est en train d'être posé

- Écran : Live, pistes audio. Gestes : « Jouer et enregistrer ici » sur une case vide ; toucher une autre case vide, « Un son de ma bibliothèque », choisir le son ; « ■ Fin » aussitôt.
- On voit : l'autre son arrive, la case chantée reste vide, aucun message. La fenêtre est courte pour une boucle (0,1 à 1,5 s, estimé), plusieurs secondes pour un long fichier. Lu, non joué : même perte en quittant le Live (`rhythm/RhythmViewModel.kt:5188`).
- Cause : `rhythm/RhythmViewModel.kt:5801` : `placeMicTake` appelle `audioJob` sans `always = true` et ne regarde pas son refus (`:2470-2471`), alors que le commentaire dit qu'une prise ne doit jamais être jetée.
- Acceptation : « Ce que j'ai chanté dans une case est toujours gardé, même si un autre son se pose en même temps. »
- Test : `Cherche18RemixCasePoseeTest#aTakeEndedWhileAnotherSoundIsPlacedIsKept` (témoin vert : `#aTakeEndedAloneIsKept`)

### C18-remix-143 (détail) : une chanson choisie pendant qu'une autre, illisible, se charge n'est jamais chargée

- Écran : page Remix, « Jouer avec mon morceau ». Gestes : choisir une chanson abîmée, puis une bonne pendant le chargement. Rare : il faut une chanson dont une piste est illisible, ou un manque de mémoire.
- On voit : la bonne chanson est dans le projet, mais sans son dessin, muette sur ▶, sans aucun message. Un réglage de la chanson (volume, muet, « Caler au tempo ») ou rouvrir le projet la charge enfin.
- Cause : `rhythm/RhythmViewModel.kt:6731-6738` : quand la première échoue, la branche sort sans relancer (`pushRemix()`), contrairement à la branche voisine (`:6739-6742`).
- Acceptation : « La chanson que je choisis se charge, même si celle d'avant était abîmée. »
- Test : `Cherche18RemixTravauxCroisesTest#theSecondSongLoadsThoughTheFirstCannotBeRead` (témoin vert : `#theSecondSongLoadsAfterTheFirst`)

### C18-remix-144 (gêne) : un bout envoyé pendant « Calage de la chanson au tempo… » est posé au tempo de la chanson

- Écran : découpe ou tableau des pistes, chanson et projet de tempos différents. Gestes : pendant le calage (17 à 22 s pour 4 min, sur PC), envoyer un bout sur un pad de batterie choisi, sur une piste d'instrument ou sur une piste audio.
- On voit : le message de réussite habituel, mais le bout dure 2,0 s au lieu de 2,4 s : il joue hors mesure, et rien ne le recale tout seul. Seule la piste audio le signale (« Enregistrée à 120 BPM… », avec « Recaler sur le tempo »). Ni la découpe ni le tableau ne montrent que le calage est en cours. Un pad live le recale bien.
- Cause : `rhythm/RhythmViewModel.kt:7376-7384` : sans copie calée, le bout est lu tel quel ; `busy()` (`:7398`) ignore le calage en cours ; `remix/StemBoardRouter.kt` ne regarde pas le tempo lu pour ces destinations. `docs/DECISIONS.md:810` promet « il tombe en mesure ».
- Acceptation : « Un bout envoyé pendant le calage arrive au tempo de mon morceau, ou l'appli me demande d'attendre. »
- Test : `Cherche18RemixEnvoiCalageTest#aPieceSentToAPadDuringTheFittingIsInTime`, `#aPieceSentToTheKeyboardDuringTheFittingIsInTime`, `#aPieceSentToATrackDuringTheFittingIsInTime` (témoins verts : les trois `…AfterTheFittingIsInTime`)

### C18-remix-145 (grave) : « Partager » pendant que la chanson se lit ou se cale : le fichier sort sans elle, ou à son ancien tempo, et l'appli dit « C'est prêt »

- Écran : fenêtre « Partager », et exporter. Gestes : ouvrir un projet qui contient une chanson et toucher « Partager » aussitôt ; ou changer le tempo (« Caler au tempo » actif), puis partager dans les secondes qui suivent.
- On voit : « Je prépare ton morceau… », puis « C'est prêt », sans avertissement. Le fichier n'a pas la chanson du tout (elle se lisait encore), ou l'a à son tempo d'origine ou d'avant (elle se calait encore) : elle ne va plus avec le reste. Mesuré sur PC avec le moteur, chanson de 4 min : 15,3 s de lecture à chaque ouverture, puis 17 à 29 s de calage. Non mesuré sur un téléphone. « Chargement des pistes… » et « Calage de la chanson au tempo… » ne se voient que sur la page Remix. Lu, non joué : la vidéo 9:16 passe par la même attente (`rhythm/RhythmViewModel.kt:12385`).
- Cause : `rhythm/RhythmViewModel.kt:12204-12216` : `awaitSoundsLoaded` attend 15 s en tout, lecture et calage ensemble, puis rend la main comme si tout était prêt ; `startExport` (`:12485`) continue ; `pushRemix` (`:6639`) donne alors au rendu aucune chanson, ou la mauvaise copie (`playRatio`, `:6597`). `docs/DECISIONS.md:515` veut l'inverse : jamais un son remplaçant dans le rendu.
- Acceptation : « Je partage juste après avoir ouvert mon projet ou changé le tempo : le fichier contient ma chanson, au bon tempo, ou l'appli me dit d'attendre. »
- Test : `Cherche18RemixPendantAttenteTest#aSongSharedWhileItIsReadIsInTheFile`, `#aSongSharedWhileItIsFittedIsInTime` (témoins verts : `#aSongSharedOnceReadIsInTheFile`, `#aSongSharedOnceFittedIsInTime`)

### C18-remix-146 (gêne) : changer le tempo pendant un export « Piste par piste » : les pistes de la chanson ne vont plus avec les autres

- Écran : page Mix, carte d'export, « Piste par piste ». Gestes : une chanson calée au tempo du projet ; lancer l'export ; pendant qu'il tourne, changer le tempo dans la barre du haut. Ramener le tempo à celui de la chanson suffit, sans aucun délai.
- On voit : batterie et instruments sortent au tempo du départ, les pistes de la chanson faites ensuite au nouveau tempo. À la fin, la carte dit « Le morceau a changé depuis cet export », mais pas que les pistes ne vont pas ensemble ; elles sont déjà copiées dans Musique.
- Cause : `rhythm/RhythmViewModel.kt:6639-6650` : le projet est figé au départ, mais `pushRemix(p)` relit à chaque piste la copie calée du direct (`stretched`, `stretchedFor`) ; `setTempo` (`:11106`) ne regarde pas l'export en cours.
- Acceptation : « Je touche au tempo pendant un export piste par piste : toutes les pistes restent au tempo du départ. »
- Test : `Cherche18RemixPendantAttenteTest#theTempoChangedDuringATrackByTrackExportLeavesTheSongAsItWas`, `#theSongsOwnTempoSetDuringATrackByTrackExportLeavesTheSongAsItWas` (témoin vert : `#theSameExportLeftAloneKeepsTheSong`)

### C18-remix-147 (gêne) : pendant « Chargement des pistes… », « → Pad » fait choisir un pad, puis rien n'arrive

- Écran : page Remix, carte de la chanson, juste après l'ouverture du projet (15 s pour 4 min, sur PC). Gestes : « → Pad », choisir le pad.
- On voit : la question se ferme, aucun son sur le pad, aucun message ; il faut tout refaire plus tard. La ligne « Chargement des pistes… » est plus haut sur la carte, sans lien avec le bouton. Lu, non joué : même silence pour « → Live », « Mettre la voix sur les pads », « Faire un kit avec la batterie », « Rejouer la basse en notes », « Rejouer la basse sur l'Acid 303 » et « Rejouer la voix en notes ».
- Cause : `val source = stems ?: return` sans un mot : `rhythm/RhythmViewModel.kt:7040`, `:7076`, `:7148`, `:7214`, `:7329` ; aucun de ces boutons n'est grisé (`remix/RemixScreen.kt:877-913`).
- Acceptation : « Je touche "→ Pad" pendant le chargement : le bout arrive quand la chanson est prête, ou l'appli me dit d'attendre. »
- Test : `Cherche18RemixPendantAttenteTest#aCutAskedWhileTheSongIsReadIsAnswered` (témoin vert : `#aCutAskedOnceTheSongIsReadIsAnswered`)

### C18-remix-148 (détail) : atelier, une chanson touchée pendant un tri ne montre rien, mais se plie ou s'ouvre en cachette

- Écran : l'atelier, avec les bouts de deux chansons. Gestes : toucher une puce de piste (« Voix »), toucher le titre d'une chanson, puis revenir à tout montrer.
- On voit : la flèche propose de replier, le toucher ne change rien à l'écran. Le tri enlevé, la chanson qui était ouverte est repliée (ou une autre s'est ouverte à sa place). Rien n'est perdu : un toucher la rouvre. Même code avec la recherche (lu, non joué).
- Cause : `remix/WorkshopScreen.kt:183` : pendant un tri, tout est déplié d'office ; la ligne reste pourtant touchable (`:375`) et `onFold` (`:187`) change quand même la chanson ouverte.
- Acceptation : « Pendant un tri, toucher le titre d'une chanson la replie tout de suite, ou ne change rien du tout. »
- Test : `Cherche18RemixAtelierTriTest#theOpenSongTouchedUnderAFilterAnswers`, `#theFoldedSongTouchedUnderAFilterAnswers` (témoins verts : `#aFilterAloneChangesNothing`, `#withoutAFilterTheSongFoldsAtOnce`)

### C18-remix-149 (détail) : importer un .zip qui contient sa chanson ne remplace pas une chanson à moitié là

- Écran : Projets, importer un .zip. Gestes : le téléphone garde un dossier incomplet de la même chanson (il manque une piste ou sa fiche) ; importer la sauvegarde du projet, l'ouvrir.
- On voit : « Projet importé », puis, à l'ouverture, « Les pistes de « … » ne sont plus sur l'appareil […]. Sépare à nouveau le morceau. » Le .zip les apportait pourtant. Réimporter ne change rien ; séparer une chanson, puis réimporter, répare. Cas très rare : lu, non joué, il faut que l'appli ait été tuée pendant qu'elle effaçait une chanson (`remix/StemStore.kt:178`, `:185`) ou juste à la fin d'une séparation (`remix/SeparationService.kt:298-299`).
- Cause : `PM/ProjectCatalog.kt:393` : `if (target.exists()) return` ne regarde pas si la chanson déjà là est complète ; la bonne copie est ensuite effacée (`:382`).
- Acceptation : « J'importe ma sauvegarde avec sa chanson : la chanson joue, même si le téléphone en gardait un reste incomplet. »
- Test : `Cherche18RemixZipAbimeTest#aSongWithoutItsCardIsRepairedByTheZip`, `#aSongMissingATrackIsRepairedByTheZip` (témoins verts : `#aSongNotThereComesWithTheZip`, `#aWholeSongIsKept`)

### C18-remix-150 (gêne) : sur la batterie, la basse ou le reste, « Un bout » est posé sur un seul temps, parfois à côté des temps

- Écran : « Découper la chanson », « Un bout ». Gestes : une chanson au tempo connu, dont le premier temps ne tombe pas à 0 s ; montrer « Batterie », une piste jamais découpée, puis « Écouter le bout ».
- On voit : à 120 BPM, premier temps à 0,2 s : un bout d'un seul temps (une demi-seconde), tout au début de la chanson, au lieu d'une mesure. Premier temps à 0,3 s : un seul temps aussi, et ses deux bords à côté des temps, malgré l'aimant. La longueur est écrite juste (« 1 temps »), « Fin » se tire à la main. La voix n'est pas touchée (elle part des phrases). Cas courant : l'analyse rend un premier temps entre 0 et un temps, rarement 0 (`engine/src/main/cpp/core/Analysis.cpp:104-108`) ; aucune vraie chanson mesurée. Avec REP-COUPE (le bout choisi suit d'une piste à l'autre), ce bout-là se verrait au retour dans la découpe, qui rouvre sur la dernière piste (lu, non joué).
- Cause : `PM/SongCuts.kt:158` (`firstSpan` prend la première coupe trouvée, qui est le reste d'avant la première mesure dès qu'il dépasse 50 ms), puis `spanOnGrid`, appelé par `remix/CutModel.kt:280`, l'étire à un temps et ramène à 0 un début négatif, hors des temps.
- Acceptation : « Quand la découpe pose « Un bout » toute seule sur la batterie, la basse ou le reste, il fait au moins une mesure et commence sur un temps. »
- Test : `Cherche18RemixPoseBoutTest#theFirstPieceIsAWholeBarWhenTheFirstBeatComesLate`, `#theFirstPieceIsOnTheBeatsWhenTheFirstBeatComesLate` (témoin vert : `#theFirstPieceIsABarWhenTheSongStartsOnItsBeat`)

### C18-remix-151 (détail) : un petit bout coché s'annonce « 0:00 au total »

- Écran : « Découper la chanson », « Coupes » › « Attaques ». Gestes : ne cocher qu'un petit bout (0,4 s).
- On voit : « 1 bout choisi · 0:00 au total ». La ligne du bout, elle, dit bien ses dixièmes.
- Cause : `remix/CutScreen.kt:1036` coupe les dixièmes (`substringBefore('.')`), que `boardClock` donne (`remix/StemBoardModel.kt:278`). Le total est toujours coupé vers le bas (3,9 s : « 0:03 »).
- Acceptation : « Quand je coche un petit bout, le total ne dit jamais 0:00. »
- Test : `Cherche18RemixPoseBoutTest#aShortPieceTickedDoesNotTellNothing` (témoin vert : `#aLongPieceTickedTellsItsLength`)

### C18-remix-152 (détail) : après « Retoucher dans la chanson », « Coupes › Mesures » montre une liste vide

- Écran : Remix › « Découper la chanson ». Gestes : une chanson dont seule la voix est déjà découpée dans l'atelier ; ouvrir un projet d'avant l'atelier qui porte ses propres bouts de batterie de cette chanson, puis « Découper la chanson » ; dans l'atelier, sur un de ces bouts de batterie, ⋯ › « Retoucher dans la chanson » ; toucher « Coupes », puis « Mesures ».
- On voit : « Tes bouts · 0 » et une liste vide, sans un mot, alors que le menu dit « Mesures ». Attendu : les mesures de toute la chanson (30 dans le test). La liste vide est rangée : les premières coupes de cette piste ne viendront plus toutes seules. Rien n'est perdu.
- Cause : `PM/CutShelf.kt:351-358` (`retouch` range une piste jamais coupée avec une liste vide) ; `remix/CutModel.kt:166` (`cutYet` la prend pour une piste déjà coupée, car elle n'est pas égale à la piste entière) ; `remix/CutScreen.kt:281` et le choix du menu (vers `:305`) ne lancent donc aucune coupe. Même cause pour les autres pistes.
- Acceptation : « Après avoir retouché un bout, Mesures me montre les mesures de toute la chanson. »
- Test : `Cherche18RemixRetoucheCoupesTest#theBarsAreThereAfterARetouch` (témoin vert : `#theBarsAreThereWhenNothingWasRetouched`). Le test part de l'atelier déjà rempli ; le passage par le vieux projet a été lu, pas joué.

### C18-remix-153 (détail) : le champ du nom garde un nom que le bout n'a pas pris
- Écran : atelier, fiche d'un bout. Gestes : avec un bout « Refrain » et un bout « Refrain 2 », ouvrir le second, écrire « Refrain », OK.
- On voit : le champ dit « Refrain », alors que le bout s'appelle toujours « Refrain 2 » (vrai nom de retour quand on rouvre la fiche). Rien n'est perdu.
- Cause : `remix/WorkshopPieceSheet.kt:171` (le champ ne se recale que si le nom du bout change) et `PM/CutShelf.kt:228-230` (le nom libre redonne « Refrain 2 » : rien ne change, le champ n'est pas prévenu).
- Acceptation : « Après OK, le champ dit toujours le nom que le bout porte vraiment. »
- Test : `Cherche18RemixNomDuBoutTest#theFieldSaysTheNameThePieceKept` (témoin vert : `theFieldSaysTheNumberANewNameWasGiven`)

### C18-remix-154 (gêne) : « Faire un kit avec la batterie » fait taire la basse 808 du morceau
- Écran : page Remix. Gestes : dans un morceau dont la basse est l'808 du pad 2 (assistant trap, drill, phonk ; « Kit ▾ »), importer une chanson à la batterie marquée, toucher « Faire un kit avec la batterie ».
- On voit : « Kit « … » sur les pads 1, 2 : tes pas le jouent déjà. » La ligne de basse est devenue une ligne de kicks ; rien ne dit que l'808 est partie. ↶ la rend.
- Cause : `rhythm/RhythmViewModel.kt:7147-7200` (`drumsToKit` pose un second kick sur la ligne 2 sans regarder `padVoices`) ; `engine/src/main/cpp/core/Engine.cpp:1080` (un son posé passe avant la voix). `DECISIONS.md:987` met bien le kit sur « Kick 2 », sans parler de l'808. Le relecteur l'aurait mis au bas des graves.
- Acceptation : « Faire un kit avec la batterie garde ma basse 808, ou me dit qu'il la remplace. »
- Test : `Cherche18RemixKitBatterieTest#theBassOf808IsNotSilencedWithoutAWord` (témoin vert : `controlWithoutAn808BothKicksLand`)

### C18-remix-155 (détail) : « tes pas le jouent déjà » alors qu'il n'y a aucun pas
- Écran : page Remix. Gestes : importer une chanson dans un morceau neuf, sans batterie, toucher « Faire un kit avec la batterie », puis ▶ du Rythme.
- On voit : « … tes pas le jouent déjà. », mais la grille est vide et rien ne joue le kit.
- Cause : `rhythm/RhythmViewModel.kt:7190` (la phrase ne regarde pas les pas).
- Acceptation : « Quand ma grille est vide, l'appli ne dit pas que mes pas jouent déjà le kit. »
- Test : `Cherche18RemixKitBatterieTest#withoutAnyStepNothingIsSaidToPlayIt` (témoin vert : `controlWithStepsTheySayTheyPlayIt`)

### C18-remix-156 (gêne) : le numéro d'un bout étroit ne se coche qu'en son plein milieu
- Écran : « Découper la chanson ». Gestes : zoomer jusqu'à des bouts larges comme un doigt (environ 30 dp), toucher le numéro d'un bout un peu à côté de son milieu.
- On voit : le bout n'est pas coché, et la ligne orange se déplace.
- Cause : `remix/CutWave.kt:204` (le trait de coupe se saisit à 12 dp sur toute la hauteur, bande des numéros comprise) et `:263` (`onNumber` exige qu'aucun trait ne soit saisi). `DECISIONS.md:1300` veut que le numéro coche « sans bouger la tête orange ».
- Acceptation : « Quand je touche le numéro d'un bout, même près d'une coupe, il se coche et la ligne orange ne bouge pas. »
- Test : `Cherche18RemixNumeroTest#aTouchOnTheNumbersEdgeStillTicksThePiece` (témoin vert : `controlATouchOnTheNumbersMiddleTicksThePiece`)

### C18-remix-157 (gêne) : « Fichier son » fait disparaître la prise chantée qui jouait
- Écran : « Voix ». Gestes : une piste avec deux prises, la 2 joue ; toucher « Fichier son » et choisir un fichier.
- On voit : le fichier joue, la prise 2 n'est plus dans « Prises », et rien ne le dit. « Nouvelle prise », juste à côté, la garde. Avec une seule prise, elle part de même.
- Cause : `rhythm/RhythmViewModel.kt:2246` (`putClip` remplace le son sans le ranger dans `previous` ni `older`) ; `withTake` (`PM/Takes.kt:82-84`) et `chooseTake` (`PM/AudioTracks.kt:322`) le rangent. `DECISIONS.md:475` : « toutes les prises sont gardées ». ↶ la rend tant que le projet reste ouvert.
- Acceptation : « Quand je pose un fichier son sur une piste où j'ai chanté, ma prise reste dans « Prises ». »
- Test : `Cherche18RemixSonSurPisteTest#theTakePlayingStaysInTheTakesUnderASoundFile` (témoin vert : `controlTheTakePlayingStaysUnderANewTake`)

### C18-remix-158 (gêne) : un son posé sur la piste d'un instrument gelé rend l'instrument muet dans tout le morceau
- Écran : « Voix », « Générer un son ». Gestes : geler le synthé, puis « Fichier son » sur sa piste « ❄ » ; ou bien « Vider la piste », puis générer un son et « Piste audio ».
- On voit : le nouveau son joue, le synthé se tait dans le morceau et dans l'export ; sa pastille dit encore « ❄ Gelée ». « Dégeler » enlèverait le son posé.
- Cause : `rhythm/RhythmViewModel.kt:2246` et `:2238` (`putClip` et `clearAudioClip` gardent `frozenFrom`) ; `PM/Freeze.kt:26-36` tient pour gelé tout son de cette piste ; `:4393` retire alors les notes. Une prise au micro, elle, efface `frozenFrom` (`PM/Takes.kt:83`, « no longer the frozen sound »).
- Acceptation : « Quand je pose un autre son sur la piste d'un instrument gelé, l'instrument rejoue ses notes. »
- Test : `Cherche18RemixSonSurPisteTest#aSoundFileOverTheFrozenSoundGivesTheNotesBack`, `#aGeneratedSoundOnTheEmptiedTrackDoesNotSilenceTheSynth` (témoins verts : `controlFrozenThenEmptiedTheNotesComeBack`, `controlATakeOverTheFrozenSoundGivesTheNotesBack`)

### C18-remix-159 (gêne) : en arabe, le bout soulevé fuit le doigt
- Écran : l'atelier, ou « Mes bouts » sur le morceau. Gestes : appli en arabe, appui long sur un bout, le glisser vers « Dans le Live ».
- On voit : l'étiquette du bout part à l'opposé du doigt (255 dp plus loin dans la preuve ; rien au milieu de l'écran, le pire aux bords). La cible s'allume pourtant au bon endroit et le bout est bien posé.
- Cause : `remix/WorkshopDrag.kt:122-129` (`WorkshopLifted`, `Modifier.offset` retourné de droite à gauche), dessiné en `remix/WorkshopScreen.kt:240` ; `mixer/QuickFx.kt:355` force déjà la gauche à droite pour le même besoin. Contraire à X1, « le bout volant suit le doigt » (`CODE-REMIX-1215.md`). Même famille que live-29 et live-59.
- Acceptation : « Dans toutes les langues, le bout soulevé reste sous mon doigt. »
- Test : `Cherche18RemixBoutPorteTest#inArabicTheLiftedPieceFollowsTheFinger` (témoin vert : `inFrenchTheLiftedPieceFollowsTheFinger`)

### C18-remix-160 (gêne) : « Mes bouts » sur le morceau : un bout porté au doigt n'atteint pas les pads 9 à 16
- Écran : « Mes bouts », la demi-feuille sous le morceau. Gestes : appui long sur un bout, le tenir sur « Sur un pad » ; les 16 pads s'ouvrent ; aller vers le pad 16.
- On voit : les pads 9 à 16 sont sous le bord du panneau, qui ne défile pas tant que le doigt porte le bout. Contournement : lâcher sur « Sur un pad », faire défiler, puis toucher le pad ; ou ouvrir la page entière.
- Cause : `remix/WorkshopScreen.kt:199` (panneau limité à 40 %) et `:237` ; `remix/MyPieces.kt:84` et `:118` ; `remix/WorkshopDrag.kt:77-81` ; `remix/WorkshopDock.kt:194-235`. Limite en partie déjà écrite dans `CODE-REMIX-1215.md`, X1 (« pas de défilement automatique du dock pendant le glisser ») ; ce qui est neuf : dans la demi-feuille, elle rend la moitié des pads inatteignable. `MyPiecesHalfSheetTest#aPieceDraggedOnAPartOfTheSongIsPutThereWithoutLeavingTheSong` la cache, car il fait défiler pendant le port.
- Acceptation : « Quand je porte un bout, je peux le lâcher sur n'importe lequel des 16 pads. »
- Test : `Cherche18RemixBoutPorteTest#overTheSongAPieceCarriedByTheFingerReachesTheLastPads` (témoins verts : `overTheSongAPieceCarriedByTheFingerReachesTheFirstPads`, `onItsWholePageAPieceCarriedByTheFingerReachesTheLastPads`)

### C18-remix-161 (gêne) : le nom tapé pour un bout est perdu si on touche le morceau au-dessus
- Écran : « Mes bouts » sur le morceau. Gestes : « ⋯ » d'un bout, taper « Couplet », toucher le morceau au-dessus de la feuille.
- On voit : tout se ferme et le bout garde son ancien nom, sans un mot. Fermer la même fiche par son propre voile, elle, garde le nom.
- Cause : `remix/MyPieces.kt:73` et `:77-81` (`my_pieces_scrim`) ; le nom n'est écrit que par `keep()` et `close()` (`remix/WorkshopPieceSheet.kt:169-178`), contrairement à son commentaire (`:149-155`). Autre cause que le 153.
- Acceptation : « Le nom que je tape est gardé, quelle que soit la façon dont je ferme. »
- Test : `Cherche18RemixBoutPorteTest#aNameTypedIsKeptWhenTheSongAboveIsTouched` (témoin vert : `aNameTypedIsKeptWhenTheVeilOfTheSheetIsTouched`)

### C18-remix-162 (détail) : les pads ouverts dans l'atelier se referment quand on tourne le téléphone
- Écran : l'atelier. Gestes : choisir un bout, « Sur un pad », tourner le téléphone.
- On voit : le panneau des pads est refermé ; il faut toucher « Sur un pad » de nouveau.
- Cause : `remix/WorkshopScreen.kt:230-238` (le panneau vit dans deux branches, debout et couché) ; `remix/WorkshopDock.kt:85-86` (`panel`, `asking`).
- Acceptation : « Quand je tourne le téléphone, les pads ouverts le restent. »
- Test : `Cherche18RemixBoutPorteTest#thePadsOpenStayOpenWhenThePhoneIsTurned` (témoin vert : `thePadsOpenStayOpenWhenTheScreenOnlyGetsShorter`)

### C18-remix-163 (gêne) : tableau des pistes : faire défiler la page depuis une courbe change le passage choisi, et la page bouge à peine
- Écran : « Ouvrir le tableau des pistes », debout, quand la page défile (mode Pro, Guide ouvert, petit écran). Gestes : choisir un passage, puis glisser le doigt vers le haut en partant d'une courbe.
- On voit : le passage soigneusement choisi est remplacé par un temps d'une autre piste, et la page n'avance que de 14 dp quand le doigt en fait 120. Contournement : défiler depuis les boutons du bas, ou fermer le Guide.
- Cause : `remix/StemBoardScreen.kt:555` (distance parcourue, sans regarder la direction), `:576-587` (choisit aussitôt), `:604-617` (`follow` garde le geste pour lui) ; la page qui défile est en `:231`.
- Acceptation : « Glisser vers le haut fait défiler la page, même depuis une courbe, et mon passage reste choisi ; glisser de côté choisit toujours. »
- Test : `Cherche18RemixDoigtTableauTest#slidingThePageUpWithAFingerOnACurveKeepsTheStretchChosen`, `#slidingThePageUpWithAFingerOnACurveMovesThePage` (témoin vert : `slidingAlongACurveOnTheSamePageStillChooses`)

### C18-remix-164 (détail) : tableau des pistes : un pincement commencé près d'une poignée déplace la fin du passage
- Écran : le tableau des pistes. Gestes : un doigt se pose près d'une poignée et bouge un peu, le second arrive, on écarte pour zoomer.
- On voit : le passage a changé de longueur (fin au temps 85 au lieu de 70). Le même pincement parti d'ailleurs remet tout en place.
- Cause : `remix/StemBoardScreen.kt:568-575` ignore la réponse de `follow` ; la branche voisine (`:583-586`) remet le passage (« it was a pinch, not a selection »). `docs/lots/FIX-2.md:8` croyait ce retour arrière déjà partout.
- Acceptation : « Zoomer à deux doigts ne change jamais le passage choisi. »
- Test : `Cherche18RemixDoigtTableauTest#aPinchBegunNearAHandleLeavesTheStretchAsItWas` (témoin vert : `aPinchBegunAwayFromTheHandlesLeavesTheStretchAsItWas`)

### C18-remix-165 (gêne) : téléphone couché, « Sur quel pad ? » cache la dernière rangée
- Écran : la question du pad, depuis le tableau des pistes, la découpe ou la page Remix. Gestes : téléphone couché (800 × 360 dp), demander un pad, chercher le pad 16.
- On voit : le pad 16 n'est pas à l'écran et rien ne défile ; par calcul, toute la rangée 13 à 16. Contournement : redresser le téléphone.
- Cause : `remix/PadPick.kt:43` (colonne sans défilement), ouverte par `remix/StemBoardScreen.kt:175`, `remix/CutScreen.kt:199` et `remix/RemixScreen.kt:926`. Contraire à la règle 22 de `docs/DESIGN.md` ; `remix/RemixFromHome.kt:131` a déjà le bon modèle. Voisin de live-43, autre fichier.
- Acceptation : « Téléphone couché, je peux choisir n'importe lequel des 16 pads. »
- Test : `Cherche18RemixCoucheTest#lyingDownTheLastPadCanBeChosen` (témoins verts : `lyingDownTheFirstPadCanBeChosen`, `standingUpTheLastPadCanBeChosen`)

### C18-remix-166 (détail) : téléphone couché sur l'Acide, « Que veux-tu enregistrer ? » : le décompte est posé sur la 303
- Écran : le ● du haut, depuis l'onglet Acide. Gestes : téléphone couché, toucher ●.
- On voit : « Enregistrer ce que je joue sur la 303 » n'a plus que 12 dp de haut sur 52, « Décompte » est dessiné par-dessus et mord sur « Les pads » ; rien ne défile. Sans la 303 (les autres onglets), tout tient. Contournement : « Enregistrer les boutons », ou redresser le téléphone.
- Cause : `record/RecordChoice.kt:56` (colonne sans défilement, quatre choix et le décompte), ouverte par `ui/AppRoot.kt:2889`. Contraire à la règle 22 de `docs/DESIGN.md`.
- Acceptation : « Téléphone couché, chaque choix de la question est entier et à sa place. »
- Test : `Cherche18RemixCoucheTest#lyingDownTheChoiceOfThe303IsWhole`, `#lyingDownTheCountInBelowThe303HasItsOwnPlace` (témoins verts : `lyingDownTheMicrophoneIsWhole`, `lyingDownTheCountInOfTheRecordQuestionIsWhole`, `standingUpTheRecordQuestionIsWhole`, `standingUpTheCountInBelowThe303HasItsOwnPlace`)

### C18-remix-167 (détail) : en arabe, la légende du spectre dit l'inverse de ses barres
- Écran : le spectre du Mixage. Gestes : appli en arabe, regarder la légende sous les barres.
- On voit : les barres vont des graves (gauche) aux aigus (droite), la légende met « graves » à droite et « aigus » à gauche.
- Cause : `analysis/AnalysisViews.kt:60-73` (barres dessinées de gauche à droite, légende en une seule phrase). Contraire à son commentaire (« lows on the left, highs on the right ») et à la règle des courbes de gauche à droite dans toutes les langues (`docs/decisions/t13-mix-export.md:14`).
- Acceptation : « Dans toutes les langues, le mot "graves" est sous les barres des graves. »
- Test : `Cherche18RemixCoucheTest#inArabicTheLegendOfTheSpectrumFollowsItsBars` (témoin vert : `inFrenchTheLegendOfTheSpectrumFollowsItsBars`)

### C18-remix-168 (gêne) : atelier : un autre doigt touche un bout pendant que j'en porte un, et c'est l'autre qui est posé
- Écran : l'atelier. Gestes : appui long sur le bout A, le porter vers « Dans le Live » ; pendant ce temps, le pouce qui tient le téléphone touche le bout B ; lâcher.
- On voit : l'étiquette sous le doigt dit A, le bas de l'écran dit déjà « Où mettre « B » ? », et c'est B qui part dans le Live. Les pads et les parties passent par le même envoi (lu, non joué). Contournement : « Annuler », puis refaire.
- Cause : `remix/WorkshopScreen.kt:166` (`hear`) et `:189` (« ⋯ ») changent le bout choisi même pendant un port ; `remix/WorkshopDrag.kt:83-87` lâche sans dire quel bout était porté, et `remix/WorkshopDock.kt:88-92` envoie le bout choisi. Contraire à X1 (« Le bout soulevé devient le bout choisi »).
- Acceptation : « Le bout que je porte est celui qui est posé, même si un autre doigt touche un autre bout ou son « ⋯ ». »
- Test : `Cherche18RemixDeuxDoigtsTest#thePieceCarriedIsTheOnePutEvenWhenAnotherFingerTouchesAnotherPiece` (témoins verts : `thePieceCarriedIsTheOnePutWhenAnotherFingerTouchesNothing`, `thePieceCarriedAloneIsTheOnePut`)

### C18-remix-169 (gêne) : découpe : glisser vers le haut depuis une courbe ne fait pas défiler la page, et peut déplacer une coupe
- Écran : « Découper la chanson », quand la page défile (jusqu'à 800 dp de place ; le téléphone de référence en laisse 700). Gestes : glisser le doigt vers le haut en partant de la grande courbe ou de la vue d'ensemble.
- On voit : la page n'avance pas du tout (0 dp pour 120 dp de doigt). Parti juste à côté d'un trait, le même geste déplace la coupe d'un temps, et c'est enregistré. Contournement : défiler depuis la ligne « Mes. x à y » ; ↶ rend la coupe.
- Cause : `remix/CutWave.kt:239-249` (distance parcourue, sans regarder la direction ; `moveTo` suit le doigt, puis le geste est gardé dans tous les cas) ; `:110-128` (la vue d'ensemble se recentre dès l'appui et garde le geste). Même famille que le 163.
- Acceptation : « Glisser vers le haut fait défiler la page, même depuis la grande courbe, un trait ou la vue d'ensemble, et rien ne change dans mes coupes ; glisser de côté déplace toujours la chanson ou le trait. »
- Test : `Cherche18RemixDoigtDecoupeTest#slidingUpFromTheBigCurveMovesThePage`, `#slidingUpFromTheBigCurveMovesThePageOnTheReferencePhone`, `#slidingUpFromTheWholeSongMovesThePage`, `#slidingUpBesideALineLeavesTheCutsAsTheyWere` (témoins verts : `slidingUpFromTheLineAboveTheCurveMovesThePage`, `slidingUpFromTheLineAboveTheCurveMovesThePageOnTheReferencePhone`, `slidingUpFarFromAnyLineLeavesTheCutsAsTheyWere`, `oneFingerAloneStillMovesTheLine`)

### C18-remix-170 (détail) : découpe : pincer après avoir glissé un doigt sur un trait laisse la coupe déplacée
- Écran : « Découper la chanson ». Gestes : un doigt se pose sur un trait et glisse un peu, le second arrive, on écarte pour zoomer.
- On voit : l'image zoome, et la coupe est restée déplacée d'un temps (119 au lieu de 120). Contournement : ↶.
- Cause : `remix/CutWave.kt:231-235` : le second doigt appelle `model.endMove()` (`remix/CutModel.kt:458`), qui enregistre le déplacement au lieu de le rendre. L'en-tête de `CutZoomGestureTest` promet l'inverse (« none of it leaves an undo step or a save behind »). Même famille que le 164.
- Acceptation : « Zoomer à deux doigts ne change jamais mes coupes, même si le premier doigt a glissé sur un trait ; il n'y a rien à annuler. »
- Test : `Cherche18RemixDoigtDecoupeTest#aPinchAfterASmallSlideOnALineLeavesTheCutsAsTheyWere` (témoins verts : `aPinchWithoutASlideLeavesTheCutsAsTheyWere`, `oneFingerAloneStillMovesTheLine`)

### C18-remix-171 (détail) : atelier : « Annuler » efface aussi le badge d'un envoi plus ancien, toujours en place
- Écran : l'atelier, « Où mettre « X » ? ». Gestes : envoyer le même bout deux fois dans la même partie (ou sur un quatrième endroit), puis « Annuler » du bandeau.
- On voit : le bout ne dit plus où il est, alors que le premier envoi joue toujours ; avec quatre pads, le plus ancien des trois endroits n'est pas rendu. La même liste sert à « Mettre à jour aussi » après une retouche (lu, non joué). Contournement : reposer le bout.
- Cause : `PM/CutShelf.kt:296` (l'endroit déjà là est déplacé, et la liste coupée à trois) et `:300` (`unused` retire l'endroit au lieu de rendre la liste d'avant), appelé par `remix/StemBoardRouter.kt:456`. Le plafond de trois, lui, est voulu (`WhereUsedBadgeTest`).
- Acceptation : « Après « Annuler », le bout affiche exactement les endroits qu'il affichait avant cet envoi. »
- Test : `Cherche18RemixBadgesAnnulesTest#undoingTheSecondPutInTheSamePartKeepsTheBadgeOfTheFirst`, `#undoingAFourthPutGivesTheThreePlacesBack` (témoin vert : `undoingAPutElsewhereLeavesTheOtherBadge`)

### C18-remix-172 (détail) : atelier : après « Annuler », « Le premier pad libre » pose une copie d'un bout déjà sur un pad
- Écran : l'atelier, « Dans le Live ». Gestes : un bout sur le premier pad libre, le même sur un autre pad, « Annuler », puis encore « Le premier pad libre ».
- On voit : une copie se pose sur un deuxième pad, au lieu de « est déjà sur le pad live 1 : pas de copie ». Contournement : ↶, ou vider le pad.
- Cause : `remix/StemBoardRouter.kt:373` (`onLivePads` ne retient qu'un pad par bout), `:400` (le nouvel envoi l'écrase), `:457` (« Annuler » l'efface). Même table que le 20, effet inverse.
- Acceptation : « Tant que ce bout est sur un pad live, « Le premier pad libre » me dit lequel et ne pose pas de copie, même si j'ai annulé un autre envoi. »
- Test : `Cherche18RemixBadgesAnnulesTest#undoingASecondPadDoesNotMakeTheFirstOneForgotten` (témoin vert : `aSecondTouchOnFirstFreePadMakesNoCopy`)

### C18-remix-173 (détail) : supprimer une chanson : le conseil parle d'un seul morceau quand il y en a deux, et ne vaut rien pour la corbeille
- Écran : page Remix, poubelle d'une chanson jouée par deux morceaux, ou par un morceau mis à la corbeille.
- On voit : « joue dans « Morceau deux », « Morceau un ». Retire-le d'abord de ce morceau » ; et pour « Vieux morceau (corbeille) », « Retirer du morceau », un bouton qu'on ne peut pas atteindre sans restaurer ce morceau. Contournement : trouver seul qu'il faut vider la corbeille.
- Cause : `remix/RemixScreen.kt:1069-1076` (une seule phrase fixe) ; `PM/ProjectCatalog.kt:206` ne donne que des noms. Le refus, corbeille comprise, est voulu (`DECISIONS.md:176`) ; la phrase, non. Voisins sur la même fenêtre : 16, 89, 90.
- Acceptation : « La fenêtre nomme chaque morceau qui joue la chanson et me dit quoi faire pour chacun, corbeille comprise. »
- Test : `Cherche18RemixPoubelleTest#aSongPlayedByAProjectInTheBinSaysWhatToDoWithTheBin`, `#aSongPlayedByTwoProjectsIsNotAskedOutOfOneOnly` (témoin vert : `aSongPlayedByOneProjectNamesIt`)

### C18-remix-174 (gêne) : depuis l'accueil, remettre une chanson dans le morceau qui la joue déjà efface ses cases et ses réglages
- Écran : l'accueil, Remix, une chanson, « Dans un morceau existant », un morceau qui joue déjà cette chanson. Gestes : le choisir, confirmer la feuille.
- On voit : la liste annonce « a déjà une chanson : elle sera remplacée », comme pour une autre ; ensuite les cases Remix sont vides et les volumes des pistes remis à neuf (0,4 redevient 0,8), sans un mot. Le départ et les coupes partent aussi (lu, non joué). Contournement : ↶, ou ouvrir le morceau directement.
- Cause : `rhythm/RhythmViewModel.kt:6846-6855` (`useSong` fabrique un `Remix` neuf même pour la même chanson) ; `remix/RemixFromHome.kt:159` (la phrase dès que `hasRemix`, sans regarder quelle chanson ; `PM/ProjectCatalog.kt:18` n'en garde pas l'identifiant) ; parcours : `ui/AppRoot.kt:1978`. Voisin : le 58 (une autre chanson).
- Acceptation : « Si le morceau choisi joue déjà cette chanson, la liste me le dit, et le choisir ne touche ni à mes cases, ni à mes volumes, ni à mes coupes. »
- Test : `Cherche18RemixDestinationTest#aProjectThatPlaysThisVerySongIsNotSaidToLoseIt`, `Cherche18RemixCalageTest#theSameSongPutAgainKeepsItsCellsAndItsVolumes` (témoin vert : `Cherche18RemixDestinationTest#aProjectThatPlaysAnotherSongIsSaidToLoseIt`)

### C18-remix-175 (détail) : tableau des pistes : rester appuyé près d'une poignée, sans glisser, déplace le bord du passage
- Écran : le tableau des pistes, un passage choisi. Gestes : poser un doigt à côté d'une poignée (moins de 24 dp), le tenir sans bouger, le lever.
- On voit : le bord saute sous le doigt (un passage qui finissait à 70 finit à 77). Contournement : ramener la poignée.
- Cause : `remix/StemBoardScreen.kt:541-575` : près d'une poignée, l'appui long tombe dans `follow`, qui appelle `move(x)` tout de suite (`:592-594`). `docs/lots/FIX-2.md:7-8` pose la règle « ne bouge qu'après le seuil » et croyait ce tableau conforme. Voisin : le 164, même branche, autre cause.
- Acceptation : « Tant que je ne fais pas glisser le doigt, le passage choisi ne change pas, même si je reste appuyé près d'une poignée. »
- Test : `Cherche18RemixDoigtTableauTest#aFingerHeldStillBesideAHandleLeavesTheStretchAsItWas` (témoin vert : `aShortTouchBesideAHandleLeavesTheStretchAsItWas`)

### C18-remix-176 (gêne) : prise micro : le tempo changé pendant le décompte fait dire « hors tempo » à une voix qui ne l'est pas
- Écran : les pistes audio, une voix qu'on enregistre. Gestes : lancer l'enregistrement, changer le tempo pendant le décompte (bouton du tempo, puis une pastille), chanter, arrêter.
- On voit : « Enregistrée à 120 BPM » pour une voix chantée à 100 ; « Recaler » étire alors une voix juste, et refaire un passage est refusé (lus, non joués). La coupe d'une reprise et la fin d'un passage refait se calculent aussi à l'ancien tempo (lu, non joué). Rare. Contournement : ne pas toucher « Recaler » (↶ le défait), ou refaire la prise.
- Cause : `rhythm/RhythmViewModel.kt:2566` (le plan de la prise fige le tempo dès le toucher, `takeRequest` date avec lui) ; aucune voie du tempo (`:11100-11167`) ne regarde si une prise est en cours. Voisin : le soupçon 29 (case du Live, autre chemin).
- Acceptation : « Si je touche au tempo pendant que j'enregistre ma voix, l'appli ne me dit jamais qu'une voix chantée sur le nouveau tempo est à recaler. »
- Test : `Cherche18RemixSonSurPisteTest#aTakeSungAfterTheTempoChangedInTheCountInIsNotSaidOutOfTempo` (témoin vert : `controlATempoChangedAfterTheTakeIsSaid`)

### C18-remix-177 (détail) : « Générer » : le son écouté continue quand on quitte l'appli
- Écran : Sons, Voix, « Générer ». Gestes : écouter le son fabriqué, puis revenir à l'accueil du téléphone.
- On voit : le son continue jusqu'à sa fin (11 s au plus), alors que les autres écoutes s'arrêtent. Un son fini pendant l'absence se lancerait seul : la page se croit encore à l'écran (prouvé) ; le départ du son est lu, non joué, et Android peut geler l'appli avant. Contournement : arrêter l'écoute avant de sortir.
- Cause : `ui/AppRoot.kt:1315-1332` (l'arrêt de l'appli coupe la bibliothèque, Remix et la prise, rien pour `generateVm`) ; `:4002-4008` (`visible` ne redevient faux qu'en changeant de page) ; `generate/GenerateViewModel.kt:161`. Contraire au commentaire de `GenerateViewModel.kt:78` ; Remix s'arrête, lui (`DECISIONS.md:706`).
- Acceptation : « Quand je quitte l'appli, le son généré que j'écoute s'arrête, et un son fini pendant mon absence ne part pas tout seul. »
- Test : `Cherche18RemixGenererQuitterTest#theSoundListenedToStopsWhenTheAppIsLeft`, `#aSoundReadyWhileTheAppIsLeftDoesNotPlayByItself` (témoin vert : `controlAnotherPageStopsTheSound`)

### C18-remix-178 (gêne) : la ligne orange posée pendant l'écoute est ignorée
- Écran : « Découper la chanson ». Gestes : en « Un bout », toucher la courbe puis « Début ici » (le bout se joue tout seul) ; pendant qu'il joue, toucher la courbe à la fin voulue ; « Fin ici ». Même chose avec ▶, un toucher sur la courbe, « Couper ici ».
- On voit : la fin se pose là où ça joue, pas sur la ligne que je viens de poser ; « Couper ici » coupe un autre bout que celui touché. L'aide dit pourtant « touche la courbe puis « Début ici » ou « Fin ici » » (`help/ScreenHelp.kt:93`). Contournement : arrêter l'écoute avant, tirer la barre, ou ↶.
- Cause : `remix/CutScreen.kt:732` et `:756` : `here()` rend l'endroit qui joue dès que ça joue ; un toucher de la courbe (`remix/CutWave.kt:255-269`) ne bouge que la ligne. Agir là où ça joue reste voulu quand on n'a rien touché depuis.
- Acceptation : « Le dernier geste gagne : « Début ici », « Fin ici » et « Couper ici » agissent à la ligne que je viens de poser, sinon là où ça joue. »
- Test : `Cherche18RemixLigneEcouteTest#endHereTakesTheLineJustPlacedWhileThePieceIsHeard`, `#cutHereCutsAtTheLineJustPlaced` (témoins verts : `#controlEndHereTakesTheLineOnceTheSoundIsOver`, `Cherche18RemixDemandesTest#controlCutHereCutsThePieceHeard`)

### C18-remix-179 (gêne) : regarder une autre piste remplit l'atelier
- Écran : « Découper la chanson ». Gestes : sur une chanson jamais découpée, couper une fois dans la Voix ; toucher ensuite « Batterie », seulement pour regarder.
- On voit : les coupes automatiques de la batterie (neuf bouts dans le test, 64 au plus) sont dans l'atelier, alors qu'on n'y a rien coupé. Contournement : les supprimer un à un dans l'atelier ; ↶ n'aide pas.
- Cause : `remix/CutModel.kt:79` : `touched` vaut pour toute la chanson, pas par piste ; `firstCuts` (`:257-264`), lancé à chaque piste montrée (`remix/CutScreen.kt:281`), range donc ses coupes. La règle écrite est de ne rien ranger à l'ouverture (`docs/audits/ultra/CODE-REMIX-1215.md:6`).
- Acceptation : « Regarder une piste ne range rien dans l'atelier : ses bouts y entrent quand j'y touche. »
- Test : `Cherche18RemixRegarderTest#aPartOnlyLookedAtPutsNothingInTheWorkshop` (témoin vert : `#controlAPartCutByHandIsInTheWorkshop`)

### C18-remix-180 (gêne) : un ▶ qui attend la chanson part tout seul plus tard
- Écran : Remix, et la barre du haut. Gestes : ▶ pendant « Chargement des pistes… », puis « Retirer du morceau » avant la fin ; plus tard, mettre une autre chanson. Ou : ▶ pendant le chargement, une prise lancée par ●, puis ■ avant la fin.
- On voit : le bandeau « Chargement des pistes… » reste alors que plus rien ne charge ; la chanson mise plus tard démarre toute seule ; dans le second cas, la musique repart seule après ■. Contournement : toucher ▶ (ou ■) une fois de plus.
- Cause : `playWhenStemsReady` (`rhythm/RhythmViewModel.kt:10487`) n'est remis à faux ni par `clearRemix` (`:6882-6892`), ni quand la chanson chargée n'est plus celle du projet (`:6737-6741`), ni par ● ou par le ■ d'un morceau qui joue (`:9443-9482`, `:10465`). Le commentaire de `:10493` promet pourtant « the song changed ».
- Acceptation : « Si je touche ▶ pendant le chargement, puis que je retire la chanson ou touche ■, « Chargement des pistes… » s'en va et rien ne démarre tout seul ensuite. »
- Test : `Cherche18RemixAttenteTest#theSongTakenOutTakesItsLoadingMessageAway`, `#anotherSongPutLaterDoesNotStartByItself`, `#recordingThenStopIsTheLastWord` (témoin vert : `#controlAnotherSongPutWithoutAWaitDoesNotStart`)

### C18-remix-181 (gêne) : casque débranché pendant « Écouter », la chanson passe sur le haut-parleur
- Écran : page Remix. Gestes : ▶ du projet arrêté, « Écouter » une chanson séparée au casque ; débrancher le casque (ou couper le Bluetooth) sans quitter l'appli.
- On voit : la chanson continue tout haut sur le haut-parleur ; avec ▶ du projet, elle s'arrête (`docs/DECISIONS.md:148`). Contournement : « Arrêter ».
- Cause : `remix/RemixViewModel.kt:118-170` joue sans `PlaybackService`, seul à écouter « casque débranché » (`playback/PlaybackService.kt:72`, `:113`) ; et ses arrêts ne coupent que le morceau, la prise et les pads (`rhythm/RhythmViewModel.kt:10885-10897`).
- Acceptation : « Si je débranche mon casque pendant « Écouter », la chanson s'arrête, comme avec ▶. »
- Test : `Cherche18RemixCasqueTest#headphonesOutStopsTheSongListenedTo` (témoin vert : `ChaosAndroidTest#headphonesOutOrACallStopTheSongButANotificationDoesNot`)

### C18-remix-182 (grave) : « Nouvelle prise » sur une partie plus tôt coupe et perd le début de ce qu'on chante

- Écran : Voix (pistes audio), « Nouvelle prise », avec ou sans morceau. Gestes, dans un morceau : montrer le Refrain, « Enregistrer », chanter, ■ ; montrer l'Intro, « Nouvelle prise » sur la même piste, chanter dès le « 1 », ■. Sans morceau : prise sur la partie A, « Commence à la mesure » 3, montrer la partie B, « Nouvelle prise », chanter, ■.
- On voit : tout ce qui est chanté avant la place de l'ancienne prise disparaît. Sur un peu plus de 5 secondes chantées, il reste 1,06 s, posée à la place de l'ancienne. L'écran avait pourtant dit « la prise commence sur le premier temps », et ne dit rien à la fin. Ni ↶ ni « Prises » ne rendent le début : il n'est jamais écrit. Si l'on s'arrête avant la place de l'ancienne prise, plus rien n'est gardé (lu, non joué). Contournement : chanter sur une piste vide, ou prendre le ● du haut.
- Cause : `PM/Takes.kt:18-19` (`takeStart`) garde le début de l'ancienne prise dès qu'il est après le départ, sans regarder si c'est la même partie ; `TakeAnchor` (`PM/Takes.kt:11`) ne la connaît pas. `rhythm/RhythmViewModel.kt:2565` s'en sert, puis `cutFrames` (`:2680`) coupe le chant avant de l'écrire (`rhythm/TakeVault.kt:126-143`). Garder la place est voulu pour le même passage rechanté (`PM/Takes.kt:14-17`, `docs/DECISIONS.md:216`), pas pour un autre. Différent du 133 : pas besoin de partir en avance, et « Nouvelle prise » ne passe pas par `micTrackFor`.
- Acceptation : « Je refais une prise sur une autre partie, ou depuis une partie plus tôt : elle est gardée dès son premier temps. »
- Test : `Cherche18RemixAutrePartieTest#inASongAnEarlierPartIsKeptFromItsFirstBeat`, `#anotherPartIsKeptFromItsFirstBeat` (témoins verts : `#control_inASongTheSamePartSungAgainIsKeptWhole`, `#control_anotherPartIsKeptWholeWhenTheFirstTakeWasNotMoved`, `#control_theSamePartSungAgainKeepsItsPlace`)

### C18-remix-183 (détail) : « Instrument » et « Dans le Live » refusent un long bout en parlant d'un pad

- Écran : tableau des pistes (« Instrument », « Dans le Live ») et Découpe (« Dans le Live »), avec la chanson du projet. Gestes : choisir un bout de plus de deux minutes, toucher l'un de ces boutons.
- On voit : « Trop long pour un pad : 120 secondes au plus. Choisis un morceau plus court. » On n'a pas demandé de pad : l'un fait un instrument, l'autre remplit une case Remix. Contournement : couper le bout en deux.
- Cause : `remix/StemBoardRouter.kt:233-235` et `:522-523` : tout ce qui n'est pas une piste reçoit la phrase du pad.
- Acceptation : « Quand un bout est trop long pour l'endroit que j'ai choisi, l'appli me parle de cet endroit, pas d'un pad. »
- Test : `Cherche18RemixTropLongTest#anInstrumentNeverSpeaksOfAPad`, `#theLiveCellNeverSpeaksOfAPad` (témoin vert : `#control_aPadSaysItIsTooLongForAPad`)

### C18-remix-184 (détail) : importer un passage : revenu du bout de la chanson, le départ tombe au milieu d'un groupe de mesures
- Écran : mettre une chanson dans le projet, « Seulement un passage », « De la mesure ». Gestes : chanson de 30 mesures ; « + » jusqu'au bout, puis « − ».
- On voit : à l'aller 1, 5, 9 … 29, 30 ; au retour 26, 22, 18 … 2. Les mesures 25, 21, 17 ne reviennent plus, et le passage pris est décalé. Contournement : redescendre à 1, puis remonter.
- Cause : `remix/SongImportSheet.kt:99` (le bout, 30, n'est pas un départ de la suite ; le « − » part de lui). Voisin du 38 (la longueur, `:102`), mais autre réparation.
- Acceptation : « Quand je vais au bout de la chanson et que je reviens avec −, je retombe sur les mêmes départs qu'à l'aller. »
- Test : `Cherche18RemixPassageTest#backFromTheEndTheStartsAreTheSameAsOnTheWay` (témoin vert : départ au milieu, `#control_backFromTheMiddleTheStartsAreTheSame`)

### C18-remix-185 (gêne) : une partie ajoutée, retirée ou répétée pendant que je chante : ma voix se pose à côté de sa partie
- Écran : Pistes audio, puis Morceau. Gestes : un morceau de plusieurs parties, enregistrer une voix sur la dernière ; pendant la prise, aller dans Morceau et répéter, retirer ou insérer une partie avant celle que je chante ; arrêter.
- On voit : la voix est posée à l'ancienne place (pas 32 alors que sa partie commence au pas 48, 64 ou 0), sans un mot. Contournement : la remettre avec « Commence à la mesure ».
- Cause : `rhythm/RhythmViewModel.kt:2563-2566` (départ figé en pas au toucher), `:2661-2687` (rendu tel quel) ; aucune garde dans `:3943` (insérer), `:4003` (dupliquer), `:4017` (déplacer), `:4089` (retirer), `:4119` (répéter), alors que `:3764` et `:3984` demandent d'arrêter d'abord. Même réparation pour le soupçon 56 (« Refaire un passage »).
- Acceptation : « Si je change les parties d'avant pendant que je chante, ma voix reste sur la partie où je l'ai chantée (ou l'appli me demande d'abord d'arrêter). »
- Test : `Cherche18RemixMorceauBougeTest#aPartInsertedBeforeWhileSingingKeepsTheVoiceOnItsPart`, `#aPartRemovedBeforeWhileSingingKeepsTheVoiceOnItsPart`, `#aPartLengthenedBeforeWhileSingingKeepsTheVoiceOnItsPart` (témoins verts : `#control_theSongUntouchedTheVoiceIsOnItsPart`, `#control_aPartInsertedOnceTheTakeIsPlacedMovesTheVoiceWithItsPart`)

### C18-remix-186 (gêne) : un passage de 8 mesures fait un morceau de 9 mesures
- Écran : Remix, « Mettre … dans mon projet », projet sans parties. Gestes : « Seulement un passage », « 8 mesures », « Mettre dans mon projet ».
- On voit : environ une fois sur deux, selon le tempo et le premier temps de la chanson (45 tempos ronds sur 96 entre 80 et 175 dans le test), la partie créée fait 9 mesures : la chanson se tait toute la neuvième, à chaque tour et dans l'export. Contournement : raccourcir la partie à la main dans Morceau.
- Cause : `PM/SongSections.kt:150-155` coupe en secondes exactes, `PM/Remix.kt:78` et `:88` arrondissent à l'échantillon, et `:126-136` (`ceil(… - 1e-6)`) compte alors un pas de trop, que `:220-229` monte à une mesure entière. `PM/RemixOverrun.kt` admet déjà ce pas d'arrondi, pas ici.
- Acceptation : « Quand je prends 8 mesures d'une chanson, mon morceau fait 8 mesures, quels que soient son tempo et son premier temps. »
- Test : `Cherche18RemixMesuresTest#eightBarsAt110MakeASongOfEightBars`, `#eightBarsMakeASongOfEightBarsWhateverTheTempo` (témoin vert : `#control_eightBarsAt120MakeASongOfEightBars`)

### C18-remix-187 (détail) : en 3/4, un passage de 8 mesures fait un morceau de 11 mesures
- Écran : Remix, « Mettre … dans mon projet », projet sans parties réglé sur 3 temps par mesure. Gestes : « Seulement un passage », « 8 mesures », « Mettre dans mon projet ».
- On voit : une partie de 11 mesures, dont le dernier temps est muet ; la feuille ne dit pas qu'elle compte des mesures de 4 temps. Contournement : demander moins de mesures et raccourcir la partie.
- Cause : `PM/SongSections.kt:151` et `remix/SongImportSheet.kt:58`, `:99`, `:102` comptent toujours 4 temps. Distinct du 186 (un arrondi, en 4/4 aussi) ; même famille que le 114 (les briques) : à trancher ensemble.
- Acceptation : « En 3/4, quand je prends 8 mesures d'une chanson, mon morceau fait 8 mesures et la chanson les remplit. »
- Test : `Cherche18RemixMesuresTest#inThreeBeatsABarEightBarsMakeASongOfEightBars` (témoin vert : `#control_eightBarsAt120MakeASongOfEightBars`)

### C18-remix-188 (détail) : la tonalité prise à la chanson laisse la 303 vide sur Do
- Écran : Remix, puis Acid 303. Gestes : projet vide, « Mettre dans mon projet » avec « Mes synthés et basses jouent en Fa mineur » coché (ou, de l'accueil, un nouveau morceau avec cette chanson) ; ouvrir la 303.
- On voit : « Note de base » Do, alors que le projet est en Fa mineur ; la même tonalité choisie à la main met la base sur Fa. Contournement : choisir la note de base, ou « Générer », qui se recale.
- Cause : `rhythm/RhythmViewModel.kt:6849` et `remix/RemixFromHome.kt:84` écrivent l'harmonie sans le recalage de `setHarmony` (`:8069-8083`, règle SONS-21).
- Acceptation : « Quand mon projet prend la tonalité de la chanson, une 303 encore vide part de cette note, comme quand je choisis la tonalité moi-même. »
- Test : `Cherche18RemixMesuresTest#theEmpty303StartsFromTheSongsKey`, `#theEmpty303StartsFromTheSongsKeyFromHome` (témoin vert : `#control_theEmpty303StartsFromTheKeyChosenByHand`)

### C18-remix-189 (détail) : « Morceau calé » annonce une tonalité que le projet n'a pas prise
- Écran : Remix, le message après « Mettre dans mon projet ». Gestes : le projet prend le tempo de la chanson, la case « Mes synthés et basses jouent en La mineur » n'est pas cochée.
- On voit : « Morceau calé : 113 BPM, La mineur », alors que la tonalité du projet n'a pas bougé. Contournement : regarder le panneau Harmonie.
- Cause : `ui/AppRoot.kt:1630-1633` ajoute toujours la tonalité de la chanson, sans regarder `choice.setKey`.
- Acceptation : « Le message ne cite que ce que mon projet a vraiment pris : la tonalité seulement si je l'ai laissée cochée. »
- Test : `Cherche18RemixTonaliteDiteTest#aKeyLeftOutIsNotNamed` (témoin vert : `#control_aKeyTakenIsNamed`)

### C18-remix-190 (gêne) : changer de partie pendant que je chante : la musique part ailleurs, ma voix reste sur l'ancienne partie
- Écran : Pistes audio, prise au micro en cours. Gestes : a) sans morceau, enregistrer sur la partie A, toucher B dans la puce du haut (Mode simple : « Partie : A »), arrêter ; b) prise sur tout le morceau : « Jouer depuis » une autre partie, la puce du haut, ou « ⟳ Partie » (celle-ci seulement si la partie ne se répète pas).
- On voit : la musique passe à l'autre partie (à la mesure suivante, ou à la fin de la partie en cours pour « Jouer depuis »), l'appli laisse faire sans un mot ; à l'arrêt, la voix est posée d'un bloc sur A, ou d'un trait dans le morceau : ce qui a été chanté sur B sonne sur autre chose. Contournement : arrêter, et refaire la prise sans toucher aux parties.
- Cause : la place de la prise est figée au départ (`rhythm/RhythmViewModel.kt:2566`, rendue telle quelle `:2661-2687`) ; `selectScene` (`:3691`), `playSongPart` (`:4262`) et `setLoopPart` (`:3454`) ne regardent pas la prise, alors que `moveScene` (`:3764`) et `partIntent` (`:3984`) refusent ; la prise du morceau n'écarte que les boucles (`:4452`), pas la partie demandée. Boutons : `ui/AppRoot.kt:2839`, `:2877`, `:2900`, `:5189-5191`, `:5243`, `ui/TopBar.kt:731`, `ui/UnderTopBar.kt:70-75`. Même famille que le 185 (là, le morceau est modifié ; ici, la lecture est déplacée).
- Acceptation : « Pendant que je chante, la musique reste sur la partie (ou le morceau) où ma voix sera posée ; si je touche une autre partie, l'appli me dit d'arrêter d'abord. »
- Test : `Cherche18RemixPartieToucheeTest#anotherPartTouchedWhileSingingTheVoiceIsWhereTheMusicWas`, `#playFromAnotherPartWhileSingingTheSongKeepsTheSongInOrder`, `#anotherPartTouchedWhileSingingTheSongKeepsTheSongInOrder`, `#loopThePartWhileSingingTheSongKeepsTheSongInOrder` (témoins verts : `#control_nothingTouchedTheVoiceIsOnItsPart`, `#control_nothingTouchedTheSongGoesOnInOrder`)

### C18-remix-191 (détail) : chanson sans tempo trouvé : « Partir de la mesure 5 » s'affiche, mais elle part toujours du même endroit
- Écran : page Remix, chanson du morceau dont l'appli n'a trouvé aucun tempo (piste batterie muette ; rare : le plus souvent un tempo est trouvé, même faux). Gestes : « Mesure suivante » quatre fois, puis toucher une forme d'onde au milieu.
- On voit : « Partir de la mesure 5 de la chanson », alors que le départ n'a pas bougé (chaque appui ajoute pourtant un pas d'annulation) ; la forme d'onde touchée ne fait rien, sans un mot, sous le texte « touche une forme d'onde pour partir de là ». Contournement : aucun trouvé sur cette page.
- Cause : `PM/Remix.kt:78` (sans tempo, une mesure vaut 0) et `:88` (le départ ne bouge donc pas) ; `remix/RemixScreen.kt:843-854` montre la ligne sans condition, alors que « Caler au tempo » se cache (`:823`) ; `rhythm/RhythmViewModel.kt:6634` sort sans un mot. Même cause (tempo 0) que les soupçons 13 et 36.
- Acceptation : « Quand l'appli ne connaît pas le tempo de la chanson, je peux quand même choisir d'où elle part, ou l'écran me dit que ce n'est pas possible ; il n'affiche jamais une mesure qu'on n'entend pas. »
- Test : `Cherche18RemixSansTempoTest#aBarThatIsNotHeardIsNotShown`, `#aWaveTouchedMovesTheStartOrSaysWhy` (témoins verts à 120 BPM : `#controlAt120TheStartMoves`, `#controlAt120AWaveTouchedMovesTheStart`)

### C18-remix-192 (gêne) : calage raté une fois faute de mémoire : rallumer « Caler au tempo » ne réessaie pas et ne dit rien
- Écran : page Remix, « Caler au tempo ». Gestes : une chanson à un autre tempo que le morceau, mémoire presque pleine : l'appli dit que le calage n'a pas pu se faire ; fermer d'autres applis, éteindre puis rallumer « Caler au tempo ».
- On voit : aucun nouvel essai, aucun message ; la chanson joue toujours à son tempo, décalée. Contournement à deviner : changer le tempo du morceau (lu, non joué) ou relancer l'appli. Le texte « se cale sur le tempo » resté affiché est compté au 125.
- Cause : `rhythm/RhythmViewModel.kt:6544`, `:6570` : l'échec est retenu et jamais oublié ; `:6548` sort sans un mot, `:6644` écarte la copie ; `setRemixFollowTempo` (`:6616`) ne l'efface pas. Ne pas réessayer quand on bouge un volume est voulu (commentaire de `:6548`).
- Acceptation : « Si le calage a raté faute de mémoire, rallumer « Caler au tempo » réessaie, et me le redit si ça rate encore. »
- Test : `Cherche18RemixCalageRateTest#switchedOffAndOnItTriesAgain`, `#stillNoMemoryItSaysSoAgain` (témoins verts : `#controlAVolumeMovedTriesNothing`, `#controlWithoutFailureItIsFittedAgain`)

### C18-remix-193 (gêne) : la batterie glisse à côté de la chanson quand son tempo n'est pas rond
- Écran : Remix, puis Rythme. Gestes : dans un projet vide, choisir une chanson dont le tempo tombe entre deux dixièmes (vieux disque, morceau ralenti ou accéléré : 93,75 BPM), poser une batterie, écouter jusqu'au bout.
- On voit : calée au début, la batterie s'écarte peu à peu : 128 ms au bout de 4 minutes à 93,75 BPM, 118 ms à 101,25, 94 ms à 127,55 (écart calculé sur le tempo lu par le moteur, l'appli n'est pas jouée ; plus le tempo est lent, plus ça glisse). Une chanson à 90 ou 124 ne bouge pas. Contournement : aucun réglage du tempo lu ; changer le tempo du projet garde l'erreur.
- Cause : `engine/src/main/cpp/core/Analysis.cpp:100` (tempo arrondi à 0,1 BPM alors que `:65-97` a mesuré une période précise) ; repris tel quel par `rhythm/RhythmViewModel.kt:6849-6853` et `PM/Remix.kt:78`. Sans cette ligne, la même mesure donne 0 ms partout. À la réparation : garder une décimale à l'écran, ne coller au nombre rond que s'il est très proche, revoir les seuils de 0,05 (`PM/Remix.kt:85`, `remix/RemixScreen.kt:823`). Pas C18-remix-108 (pas de 8 échantillons, « Phrases »).
- Acceptation : « Je mets une chanson dans un projet vide et j'ajoute une batterie : à la fin de la chanson, elle tombe toujours sur le temps. »
- Test : `engine/host-tests/cherche18_remix_tempo_precis.cpp` (mesure à lancer seule, commande en tête du fichier ; témoins verts : 90 et 124 BPM)

### C18-remix-194 (détail) : « Dans quelle partie ? » montre deux boutons identiques
- Écran : Remix, atelier des bouts. Gestes : un morceau Intro, Refrain, Couplet, Refrain ; choisir un bout, « Dans une piste ».
- On voit : deux boutons « Refrain », sans numéro ni mesure, qui mènent à deux endroits ; TalkBack dit deux fois la même chose. Contournement : compter les boutons, ou lire la mesure dite après la pose puis « Annuler ».
- Cause : `remix/StemBoardRouter.kt:435-438` ne donne que le nom et `remix/WorkshopDock.kt:240-268` l'affiche tel quel ; les autres choix de partie numérotent (`audiotracks/AudioTracksScreen.kt:295`, `:632`, `export/video/VideoSheet.kt:244`). Numéroter dans `DockParts` : `DropOnPartTest` attend les noms seuls de `songParts()`.
- Acceptation : « Quand une partie revient dans mon morceau, chaque bouton de « Dans quelle partie ? » dit laquelle c'est, avec son numéro. »
- Test : `Cherche18RemixPartiesJumellesTest#aPartThatComesBackIsToldFromItsTwin` (témoin vert : `#controlTheSecondRefrainIsItsOwnPlace`)

### C18-remix-195 (gêne) : un modèle se télécharge sans regarder s'il y a la place
- Écran : « Générer » (environ 858 Mo) et Remix (174 Mo). Gestes : téléphone presque plein, lancer le téléchargement du modèle.
- On voit : le téléchargement démarre sans rien dire et s'arrêtera en route une fois le téléphone plein, le bout déjà reçu restant sur l'appareil (lu, pas joué sur un disque vraiment plein). Contournement : libérer de la place, puis relancer.
- Cause : `remix/SeparationService.kt:185` (`ensureModel`) et `:196` (`downloadGeneration`) ne regardent jamais la place ; les packs (`library/PackStore.kt:196-199`) et la séparation elle-même (`SeparationService.kt:231`, trop tard) le font. À la réparation : ne compter que ce qui reste à recevoir, sinon une reprise serait refusée à tort. Le texte technique de l'échec est C18-remix-29.
- Acceptation : « S'il n'y a pas la place pour le modèle, l'appli me le dit avant de commencer, avec le nombre de Mo à libérer. »
- Test : `Cherche18RemixPlaceModeleTest#theSoundGeneratorsModelIsNotStartedWithoutTheRoomForIt`, `#theSeparationsModelIsNotStartedWithoutTheRoomForIt` (témoin vert : `#controlWithTheRoomTheDownloadStarts`)

### C18-remix-196 (gêne) : l'appli fermée pendant que je refais une mesure, ma voix devient le petit bout chanté
- Écran : Voix. Gestes : une prise de plusieurs mesures, « Refaire mes. 1-1 », fermer l'appli (balayée) pendant que ça enregistre, rouvrir le projet.
- On voit : la piste ne joue plus que le bout chanté (1 s au lieu de 6), et le message dit seulement que la dernière prise a été gardée. Contournement : la voix entière est dans « Prises ». Quitter pour l'accueil ou un autre projet attend la fin de la prise, donc rien à craindre là (lu).
- Cause : ni `TakeVault.Request` ni `PendingTake` (`PM/Takes.kt:27-42`) ne savent que c'est un passage refait ; `rhythm/RhythmViewModel.kt:12881-12886` (`onCleared`) le note comme une prise entière et `rhythm/ProjectOpening.kt:71-90` le pose par `withTake` (`PM/Takes.kt:51-85`), qui remplace tout. Même fin par « ■ » puis appli fermée avant `placePunch`, et par le service (`playback/PlaybackService.kt:183-189`) (lu).
- Acceptation : « Si l'appli se ferme pendant que je refais un passage de ma voix, je retrouve ma voix entière sur la piste, et ce que je venais de chanter n'est pas perdu. »
- Test : `Cherche18RemixPassageFermeTest#theWholeTakeStillPlaysWhenTheAppGoesWhileOneBarIsSungAgain` (témoin vert : `#controlAPlainTakeLeftTheSameWayIsOnItsTrack`)

### C18-remix-197 (gêne) : « Copie d'avant la dernière séance » revient sans sa chanson, l'appli l'a jetée
- Écran : Remix, puis Mes projets. Gestes : ouvrir un projet qui joue la chanson X, « Retirer du morceau », séparer d'autres chansons (trois au plus ; une seule suffit si X n'était plus parmi les 3 dernières), puis « Mes projets › ⋮ › Copie d'avant la dernière séance » et ouvrir la copie.
- On voit : « Copie faite », puis la chanson muette et « Les pistes de « X » ne sont plus sur l'appareil… Sépare à nouveau le morceau. » Contournement : séparer de nouveau le même fichier, s'il est encore sur le téléphone (lu).
- Cause : `PM/ProjectCatalog.kt:206-216` (`stemSetUsers`) lit les projets et la corbeille, jamais la copie d'ouverture (`project.open.json`, `PM/ProjectStore.kt:91-100`) ; `remix/StemStore.kt:163-179` (`prune`) croit donc X libre. Même trou lu, non joué : ↶ après « Retirer du morceau » quand une séparation est passée entre-temps.
- Acceptation : « Tant que l'appli me propose la copie d'avant la séance, la chanson que joue cette copie reste sur le téléphone. »
- Test : `Cherche18RemixMenageTest#theSongOfTheCopyBeforeTheSessionStaysOnThePhone` (témoin vert : `#controlTheSongNoCopyPlaysAnyMoreGoes`)

### C18-remix-198 (gêne) : je rechoisis une chanson déjà séparée, l'appli la jette puis la sépare de nouveau
- Écran : Remix. Gestes : une chanson séparée depuis longtemps (plus parmi les 3 dernières), encore dans la liste parce qu'un projet la jouait ; « Retirer du morceau », puis choisir de nouveau le même fichier.
- On voit : toute la séparation recommence, alors qu'une chanson déjà séparée revient d'habitude tout de suite. Si on annule, ou si la place ou la mémoire manque, elle est perdue (lu). Contournement : toucher sa carte dans la liste au lieu de rechoisir le fichier.
- Cause : `remix/SeparationService.kt:220` fait le ménage avant de chercher la chanson demandée (`:226-228`).
- Acceptation : « Si je choisis une chanson que l'appli a encore, elle s'ouvre tout de suite, sans être séparée une deuxième fois. »
- Test : `Cherche18RemixMenageTest#aSongStillInTheListIsFoundAgainWithoutSeparatingItAgain` (témoin vert : `#controlARecentSongIsFoundAgainAtOnce`)

### C18-remix-199 (gêne) : je copie ou je sauvegarde mon morceau pendant que je chante, la voix n'est pas dans la copie
- Écran : Mes projets, menu ⋯ du morceau ouvert. Gestes : une voix est en train de s'enregistrer, « Plus › Mes projets › ⋯ › Dupliquer » ou « Partager le morceau (.zip) ».
- On voit : la copie ou le .zip se fait sans un mot, mais sa piste de voix est vide (si on refaisait une voix, elle a l'ancienne prise : lu). Le morceau ouvert, lui, garde la voix. Même trou lu, non joué : juste après l'arrêt, pendant « Écriture de la prise… », et par « Prêt à partager ? » › .zip. Contournement : arrêter la prise, attendre, puis copier ou partager.
- Cause : `ui/AppRoot.kt:1183` et `export/SaveProjectZip.kt:36-40` n'appellent que `flushNow()` ; `keepTake()` (`rhythm/RhythmViewModel.kt:2842-2846`), prévu aussi « quand on partage » d'après son commentaire, n'est appelé qu'au retour à l'accueil et au changement de projet (`ui/AppRoot.kt:648`, `:676`).
- Acceptation : « Quand je duplique ou partage mon morceau pendant que je m'enregistre, la prise s'arrête, elle est gardée, et elle est aussi dans la copie ou dans le .zip. »
- Test : `Cherche18RemixCopiePendantPriseTest#theSongCopiedWhileTheVoiceRecordsHasTheVoice`, `#theZipMadeWhileTheVoiceRecordsHasTheVoice` (témoins verts : `#control_theSongCopiedAfterTheTakeHasTheVoice`, `#control_theZipMadeAfterTheTakeHasTheVoice`, `#control_theOpenSongKeepsTheVoice`)

### C18-remix-200 (détail) : j'envoie un deuxième passage de voix dans le Live, le message dit « Voix », la case dit « Voix 2 »
- Écran : Remix, tableau des pistes séparées. Gestes : une voix est déjà dans la colonne Remix du Live ; choisir un autre passage de Voix et l'envoyer dans « Live ».
- On voit : « « Voix » est dans la case Remix de la brique B. », alors que la case de la brique B s'appelle « Voix 2 » (suivi de son nombre de mesures). La lettre de la brique, elle, est juste.
- Cause : `remix/StemBoardRouter.kt:329-332` calcule le vrai nom et le donne à la case, puis met `label` dans le message ; le pad et la piste audio disent le vrai nom (`:402`). Toujours là sur la tête de REP-T17-REMIX (lu, `:344-349`).
- Acceptation : « Quand j'envoie un deuxième passage de voix dans le Live, le message dit le nom que je lis sur la case : « Voix 2 ». »
- Test : `Cherche18RemixNomDeCaseTest#aSecondVoiceIsSaidByTheNameOfItsCell` (témoin vert : `#control_anotherStemIsSaidByTheNameOfItsCell`)

### C18-remix-201 (grave) : j'envoie un petit bout « Dans le Live », et mon morceau ne joue plus que ce bout à la place de la chanson
- Écran : Remix, tableau des pistes séparées, page de découpe ou atelier. Gestes : projet vide, y mettre une chanson séparée en entier (elle fait le morceau, sur la brique A), choisir une mesure de Voix, « Dans le Live », puis jouer le morceau.
- On voit : le message dit seulement « « Voix » est dans la case Remix de la brique A. » ; le morceau boucle cette mesure de voix du début à la fin, la chanson ne s'entend plus. Le partage passe par le même code (lu). Avec la découpe en briques proposée à l'import, seules les parties de la brique A sont remplacées (lu). Contournement : ↶, ou appui long sur la case du Live, « Toute la chanson ici », ou envoyer sur un pad du Live.
- Cause : `remix/StemBoardRouter.kt:323` prend la première brique libre (`PM/Remix.kt:292`, `firstFreeRemixCell`) sans regarder si le morceau la joue, alors que `withRemixPlaced` (`PM/Remix.kt:223-232`) a justement mis la chanson sur A ; `rhythm/RhythmViewModel.kt:4408-4410` envoie alors la case et `Engine.cpp:1403` coupe la chanson. « La première brique libre » est voulu (`docs/DECISIONS.md:1110`, `docs/lots/D2.md:9`), et qu'un passage remplace la chanson dans sa brique aussi (`:1108`) ; l'effet sur le morceau n'est écrit nulle part. À la réparation : première brique libre que le morceau ne joue pas, ou le dire et demander ; les tests anciens `StemBoardVmTest#aStretchInTheLivesRemixColumn`, `StemBoardRouterTest` et `RemixCellTest` attendent la brique A.
- Acceptation : « Quand j'envoie un bout « Dans le Live », mon morceau continue de jouer ma chanson comme avant. »
- Test : `Cherche18RemixPassageDansMorceauTest#aPassageSentToTheLiveLeavesTheSongInTheMorceau`, `#theSongIsStillWhatTheEnginePlaysAfterASendToTheLive` (témoins verts : `#control_theSongIsWhatTheEnginePlaysBeforeTheSend`, `#control_theSamePassageOnALivePadLeavesTheSong`)

### C18-remix-202 (gêne) : une partie qui ne joue qu'un passage est dessinée avec toute la chanson et ses quatre pistes
- Écran : page du morceau, la Structure. Gestes : un passage de voix dans la case Remix de la brique B, B dans le morceau ; regarder cette partie.
- On voit : le dossier de la chanson et ses quatre pistes, avec leurs ondes, comme si la chanson jouait là ; on n'entend que le passage de voix. La grille du Live, elle, dit « Voix » et ses mesures. Contournement : regarder la grille du Live.
- Cause : `PM/Remix.kt:197-210` (`remixSpans`) et `PM/StemEdits.kt:120-135` (`remixStemSpans`) ne regardent que si la partie joue la colonne Remix, jamais la case (`remixCellOf`) ; dessiné par `ui/AppRoot.kt:4790-4815` (`remixRows`). Mêmes fonctions que C18-remix-125.
- Acceptation : « Dans une partie qui joue un passage, la frise montre ce passage, pas les quatre pistes de la chanson. »
- Test : `Cherche18RemixPassageDansMorceauTest#theStructureShowsThePassageNotTheFourTracksOfTheSong` (témoin vert : `#control_theStructureShowsTheFourTracksWhereTheSongIsHeard`)

### C18-remix-203 (gêne) : « Allonger le morceau » rejoue un passage en boucle, et la fin de la chanson ne s'entend jamais
- Écran : « Prêt à partager ? » (ou l'avis sur la chanson qui dépasse). Gestes : une chanson plus longue que le morceau, la dernière partie sur une brique qui a un passage dans sa case Remix, « Allonger le morceau ».
- On voit : les parties ajoutées bouclent le passage, la fin de la chanson n'est nulle part, et l'avertissement disparaît comme si c'était réglé. Contournement : ↶, ou « Toute la chanson ici » sur cette brique.
- Cause : `PM/RemixOverrun.kt:37-50` (`withSongLengthenedForRemix`) recopie la dernière partie avec sa brique et n'enlève que les coupures du son ; `:14-20` (`remixOverrunSteps`) ne compare que des longueurs. Le commentaire promet pourtant la chanson entendue là. Sans morceau, la boucle devenue morceau (`rhythm/RhythmViewModel.kt:6975-6980`) a le même trou (lu, non joué). Réparer le 201 ne suffit pas : un passage peut être posé depuis le Live.
- Acceptation : « Après « Allonger le morceau », j'entends la chanson jusqu'à sa fin. »
- Test : `Cherche18RemixPassageDansMorceauTest#theMorceauMadeLongerPlaysTheEndOfTheSong` (témoin vert : `#control_theMorceauMadeLongerWithoutAPassagePlaysTheEndOfTheSong`)

### C18-remix-204 (grave) : un passage de plus d'une minute envoyé dans le morceau est coupé à 60 s, sans un mot

- Écran : Remix, tableau des pistes et écran de coupe. Gestes : chanson séparée, glisser le doigt sur la courbe de la voix sur deux minutes (ou « Découper la chanson » › « Un bout », « Début ici », « Fin ici »), « Dans le morceau ». Pareil vers un pad avec 90 s ; et avec 55 s de la chanson du morceau, à 120, quand elle suit le tempo d'un morceau à 100 (66 s une fois calée).
- On voit : « « Voix 1 » est sur une nouvelle piste audio, à la mesure 1 » ; la piste s'arrête au bout de 60 s, la suite manque. L'appli annonce pourtant cinq minutes au plus sur une piste et deux sur un pad, et refuse seulement au-delà. L'écoute s'arrête aussi à une minute (C18-remix-23) : elle ne révèle rien. Contournement : couper le passage en bouts de moins d'une minute, les cocher ensemble, « Dans le morceau ».
- Cause : `engine/src/main/cpp/android/JniBridge.cpp:292-303` (`stemsExtract` rend 60 s au plus par lecture) ; `rhythm/RhythmViewModel.kt:7562-7569` (`StemReading.read`) demande tout en une fois ; `remix/StemBoardRouter.kt:708` (`cutOf`) prend la longueur rendue sans la comparer. Les limites acceptées sont dans `StemBoardRouter.kt:233-239` et `:522-531`, écrites dans `docs/DECISIONS.md:102` et `:217`.
- Acceptation : « Quand j'envoie un passage de deux minutes dans mon morceau, je l'entends en entier, ou l'appli me dit qu'elle l'a coupé. »
- Test : `Cherche18RemixPassageLongTest#twoMinutesOfVoiceInTheMorceauLastTwoMinutes`, `#ninetySecondsOnAPadLastNinetySeconds`, `#aPassageUnderAMinuteInASlowerMorceauKeepsItsEnd` (témoins verts : `#control_fortySecondsInTheMorceauLastFortySeconds`, `#control_aShortPassageInASlowerMorceauKeepsItsEnd`). Le faux moteur lit son plafond dans `JniBridge.cpp` : lire en plusieurs fois ou lever le plafond le rend vert ; les gestes à l'écran sont lus, non joués.

### C18-remix-205 (détail) : la poubelle d'une chanson nomme deux fois le morceau ouvert

- Écran : Remix, chansons séparées. Gestes : une chanson jouée par le morceau ouvert et déjà enregistré, rouvrir l'appli dessus, page Remix, toucher la poubelle de la chanson.
- On voit : « « Boys » joue dans le morceau ouvert, « Mon premier rythme » » : un seul morceau, dit comme deux. Juste après avoir mis la chanson, avant que la liste soit relue, le message est juste. Contournement : aucun besoin, il suffit de la retirer du morceau ouvert.
- Cause : `remix/RemixScreen.kt:1069` ajoute « le morceau ouvert » à `usedBy`, qui le compte déjà (`remix/StemStore.kt:59-88`, `ProjectCatalog.kt:206-217`) ; `distinct()` compare deux textes différents.
- Acceptation : « Quand une chanson joue dans mon morceau ouvert, la poubelle me le nomme une seule fois. »
- Test : `Cherche18RemixPoubelleTest#theOpenProjectIsNamedOnce` (témoin vert : `#aSongPlayedByOneProjectNamesIt`).

### C18-remix-206 (gêne) : un bout déplacé après la fin d'une chanson finie reste muet

- Écran : Morceau, ligne d'une piste de la chanson. Gestes : la chanson du Remix a fini, la musique continue ; appui long sur la ligne, « Déplacer ce bout d'une mesure plus tard », autant de fois qu'il faut pour que le bout soit devant la musique.
- On voit : la frise montre le bout plus loin, la musique passe dessus et on n'entend rien. Contournement : arrêter, puis relancer.
- Cause : `engine/src/main/cpp/core/StemPlayer.cpp:472` a arrêté la chanson et sa place n'avance plus ; `:318-336` (`commitClips`) ne change ensuite que l'endroit de la fin ; la chanson renvoyée par `rhythm/RhythmViewModel.kt:6639` (`pushRemix`) est ignorée, c'est la même (`StemPlayer.cpp:187`).
- Acceptation : « Quand je déplace un bout de la chanson plus loin que l'endroit où est la musique, je l'entends quand elle y arrive, même si la chanson avait fini. »
- Test : `engine/host-tests/cherche18_remix_bout_apres_fin.cpp` (mesure à lancer seule, commande en tête : 0,000 ; témoin vert dans la même mesure : le même geste avant la fin, 0,050)

### C18-remix-207 (grave) : la chanson du Remix ne suit pas quand le morceau recommence ou saute à une autre partie

- Écran : Morceau. Gestes : une chanson du Remix dans un morceau en parties ; « À la fin : recommencer », ou « Boucle » sur des parties de la ligne du temps, ou toucher une autre partie pendant la lecture.
- On voit : au retour, la batterie et les pistes audio reprennent à leur place, mais la chanson continue tout droit : muette au deuxième tour si elle a fini, ou décalée d'autant si elle dure encore ; au saut, elle ne va pas à l'endroit de la partie. Contournement : pour un saut, ■, choisir la partie, ▶ ; pour écouter en boucle, aucun simple.
- Cause : `engine/src/main/cpp/core/Engine.cpp:897-898` ne place la chanson qu'au premier pas de la lecture ; `:1219-1230` (et `:913-920`) replace les pistes audio par `songJump()`, rien pour les pistes de la chanson. L'appli ne compense pas (`rhythm/RhythmViewModel.kt:4355`, `:4485` ; `setStemStart` ne sert qu'au ▶ suivant, `:6692`).
- Acceptation : « Quand mon morceau recommence ou que je saute à une autre partie, la chanson reprend à l'endroit du morceau, comme mes pistes audio. »
- Test : `engine/host-tests/cherche18_remix_morceau_boucle.cpp` (mesure à lancer seule, commande en tête : 0,000 au deuxième tour et au saut ; témoins verts dans la même mesure : premier tour, et la même musique en piste audio dans les deux cas, 0,200)

### C18-remix-208 (gêne) : une piste de la chanson qu'on n'entend pas compte encore dans sa fin

- Écran : Morceau, puis « Prêt à partager ? ». Gestes : ne garder que la voix (les trois autres pistes coupées, à zéro, ou la voix en solo), couper la voix à la fin du morceau, « Enlever ce bout » sur la suite, puis partager.
- On voit : « La chanson dépasse la fin du morceau de 0:48 : sa fin sera coupée. », alors que la seule piste entendue finit avec le morceau ; « Allonger le morceau » ajoute 24 mesures où la chanson se tait. Contournement : ignorer l'avis ; ↶ après « Allonger ».
- Cause : `PM/StemEdits.kt:84-86` (`heardEnd`) prend la fin la plus lointaine des quatre pistes sans regarder muet, volume ni solo ; `PM/Remix.kt:128-136` et `PM/RemixOverrun.kt:14-50` s'en servent ; `PM/Remix.kt:163-174` ne traite que « toutes muettes ». L'avis : `export/ShareSheet.kt:259`.
- Acceptation : « Seules les pistes de la chanson que j'entends comptent pour dire qu'elle dépasse la fin du morceau. »
- Test : `Cherche18RemixPisteMuetteTest#theStemsSwitchedOffDoNotMakeTheSongTooLong`, `#theVoiceInSoloIsTheOnlyOneCounted`, `#lengtheningAddsNoSilentPart` dans `:project-model:test` (témoins verts : `control_theStemsHeardAreCounted`, `control_everyStemCutThereSaysNothing`)

### C18-remix-209 (grave) : « Piste par piste » : le passage d'une case Remix sort entier dans chaque fichier de la chanson, ou dans aucun si ses pistes sont coupées

- Écran : Partager, « Piste par piste ». Gestes : une chanson séparée ; dans le Live, un passage dans la case Remix d'une brique que le morceau joue ; exporter piste par piste.
- On voit : pendant cette brique, le même passage est dans le fichier de chaque piste de la chanson non coupée, donc quatre fois en général ; remis ensemble dans un autre logiciel, il est alors quatre fois trop fort. Si les quatre pistes de la chanson sont coupées, l'export du morceau a le passage, mais aucun fichier ne l'a. Contournement : couper à la main le passage dans trois des quatre fichiers ; aucun quand il n'est nulle part.
- Cause : `rhythm/RhythmViewModel.kt:12034-12045` (`describe`) ne coupe que les trois autres pistes, les cases Remix restent ; `engine/src/main/cpp/core/StemPlayer.cpp:687-757` (`RemixCells::render`) ne regarde ni coupure, ni volume, ni solo ; `rhythm/StemExports.kt:86-87` (`remixStemExports`) saute les pistes coupées sans regarder les cases. Promesse : `rhythm/StemExports.kt:17-25` (les fichiers additionnés font le mix) ; `docs/DECISIONS.md:1106`, `:1278`. À la réparation : `RemixCell.stem` dit de quelle piste vient le passage ; pour un passage de toute la chanson, choisir (un fichier à lui). Pas C18-remix-146 (tempo changé pendant l'export).
- Acceptation : « J'exporte piste par piste un morceau avec un passage dans une case Remix : le passage est dans un seul fichier, et les fichiers remis ensemble font mon morceau. »
- Test : `engine/host-tests/cherche18_remix_piste_par_piste.cpp` (mesure à lancer seule, commande en tête : 4,00 fois le mix ; témoin vert dans la même mesure : la chanson, 1,00), `Cherche18RemixPisteParPisteTest#thePassageHasAFileWhenTheStemsAreOff` (témoin vert : `#control_theStemsOnGiveFourFiles`)

### C18-remix-210 (gêne) : case Remix changée pendant que le morceau joue : la partie suivante joue autre chose que ce qui est montré, ou rien

- Écran : Live, colonne Remix, pendant que le morceau joue. Gestes : morceau A puis B, un passage dans la case Remix de B ; ▶ ; pendant A, appui long sur la case de B, « Toute la chanson ici ». Ou l'inverse : mettre un passage dans la case de B pendant A.
- On voit : l'écran annonce toute la chanson, mais B ne joue ni le passage ni la chanson ; dans l'autre sens, B joue toute la chanson au lieu du passage. Contournement : ■ puis ▶.
- Cause : la partie suivante est préparée dès le début de celle qui joue (`rhythm/RhythmViewModel.kt:4436-4467`) ; `live/LiveRemixCells.kt:159-187` (`place`, `clear`) n'appelle que `liveRemixPushed` (`rhythm/RhythmViewModel.kt:4566-4571`), qui ne renvoie que la brique qui joue ; `restageIfEditingUpcoming` (`:4323-4339`) sort quand la partie préparée n'est pas celle montrée. Au passage à B, `Engine.cpp:1404-1418` (`applyRemix`) coupe la chanson pour une case dont le son est parti : le silence est lu dans le moteur, l'envoi faux est joué. Le commentaire `:4318-4322` promet que les retouches arrivent dans la copie en attente. Même garde que C18-rythme-262, autre geste ; pas C18-rythme-155.
- Acceptation : « Je change une case Remix pendant que le morceau joue : quand sa partie arrive, j'entends ce que l'écran montre. »
- Test : `Cherche18RemixCaseSuivanteTest#givingTheSongBackToTheNextBrickIsHeardThere`, `#aPassagePutInTheNextBrickIsHeardThere` (témoin vert : `#control_theSameChangeBeforePlayIsHeard`)

### C18-remix-211 (gêne) : tempo changé pendant l'intro, sans « Caler au tempo » : la chanson entre à côté

- Écran : barre du haut, pendant la lecture. Gestes : « Caler au tempo » éteint, chanson posée plus loin (mesure 3) ; ▶ depuis le début ; changer le tempo pendant l'intro.
- On voit : la chanson entre à l'heure prévue pour l'ancien tempo, donc avant ou après sa mesure. Contournement : ■ puis ▶.
- Cause : l'attente est comptée en échantillons au tempo du ▶ (`PM/Remix.kt:143-146`) ; `SetTempo` n'en dit rien aux pistes de la chanson (`engine/src/main/cpp/core/Engine.cpp:146-151`) ; `rhythm/RhythmViewModel.kt:11135` ne renvoie la chanson que si elle est calée, et la même chanson renvoyée est ignorée (`engine/src/main/cpp/core/StemPlayer.cpp:186-191`). Renvoyer la place ne suffirait pas : elle ne sert qu'au ▶ suivant. Avec « Caler au tempo », l'attente est bien recomptée (`:186-211`).
- Acceptation : « Même si je change le tempo pendant l'intro, la chanson entre à la mesure où je l'ai posée. »
- Test : `engine/host-tests/cherche18_remix_tempo_intro.cpp` (mesure à lancer seule, commande en tête : déjà 0,200 avant la mesure 3 ; témoin vert dans la même mesure : tempo changé avant ▶)

## Soupçons
Lus dans le code, jamais joués : non comptés comme défauts.
1. Découpe demandée depuis une chanson dont les pistes ne se chargent jamais : le bouton resterait sur « Chargement des pistes… », et la découpe pourrait s'ouvrir plus tard par surprise (`remix/RemixScreen.kt:315-325`, `cutFor`).
2. « Écouter » une chanson séparée dont un fichier est illisible : la lecture s'arrête, l'erreur ne va qu'au journal (`remix/RemixViewModel.kt:158-162`).
3. « Mettre à jour aussi » avec plusieurs bouts posés : les bouts muets ne sont pas comptés dans le message (`remix/StemBoardRouter.kt`, `putPiecesOn`).
4. Pad choisi d'avance dans le Live, puis page quittée sans envoyer : le pad visé resterait gardé pour l'envoi suivant (`liveTarget`).
5. Appli tuée deux fois pendant une séparation : le message « interrompue » serait perdu (`remix/SeparationJob.kt`, `markRunning` et `recover`).
6. Générer un son : texte coupé à 300 caractères sans le dire (`generate/GenerateViewModel.kt:65`).
7. Générer un son : appli tuée, le son fabriqué et le texte sont perdus (seulement en mémoire, `generate/GenerateViewModel.kt`).
8. Accordeur : la dernière note reste affichée dans le silence, sans fin, alors que le code promet « un moment » (`rhythm/RhythmViewModel.kt:8945-8946`) ; non jouable sans le vrai micro.
9. Partager : aucun rappel des droits quand la chanson n'est là que par des bouts posés (`remix/RightsNotice.kt`, `setId == null`) ; voulu ou non, à trancher.
10. Carte de prise encore ouverte, puis « Ramener » une version du morceau : la carte reste, et « Enlever » agirait sur la version remise (`rhythm/RhythmViewModel.kt:6291`, `restoreSongVersion` ne ferme pas la carte).
11. Brique déplacée ou retirée pendant que « Dans le Live » prépare un passage : il se poserait sur la mauvaise brique, le numéro étant pris avant (`remix/StemBoardRouter.kt:323-331`, `live/LiveRemixCells.kt`, `choose`).
12. Morceau en 3/4 : le menu de la case Remix compte ses mesures à quatre temps (`live/LiveRemixCellMenu.kt:53-57`, 240/BPM) ; voulu ou non, à trancher.
13. Chanson sans tempo connu : l'appli dit quand même « la chanson s'y cale » alors qu'elle ne suit pas le tempo (`AppRoot.kt:1632`, `rhythm/RhythmViewModel.kt:6850`).
14. Passer le morceau de 4/4 à 3/4 : ni les cases Remix ni l'entrée de la chanson ne sont converties (`PM/Scenes.kt`, `withBeatsPerBar`).
15. « Un bout » envoyé, supprimé dans l'atelier, puis un geste dans la découpe : il reviendrait dans l'atelier sous un nom neuf (`PM/CutShelf.kt:240-256`, `remove` laisse la découpe comme elle est quand le bout est libre). « Un bout » est toujours rangé par choix : voulu ou non, à trancher.
16. L'atelier rejoue sans boucle un bout réglé « Boucle » (`remix/WorkshopScreen.kt:167`), alors que la découpe le joue en boucle (`remix/CutScreen.kt:931`) ; voulu ou non, à trancher.
17. Chanson envoyée « Dans un nouveau projet » depuis l'accueil : le « morceau vide » promis (`remix/RemixFromHome.kt:138`) reçoit une partie aussi longue que la chanson, pistes muettes (`:90`) ; voulu ou non, à trancher.
18. « Garder ce que je viens de jouer » après avoir supprimé la piste jouée : la mémoire serait vidée et l'appli dirait « Rien n'a été enregistré », alors qu'on a joué (`rhythm/RhythmViewModel.kt`, mémoire du jeu).
19. Carte d'une prise de pads vue depuis le Clavier : « Refaire » relancerait une prise de pads, pas de clavier (`record/RecordBar.kt:386-408`, `redoTake`).
20. Touche d'un clavier MIDI tenue pendant qu'on change de piste : le relâcher serait compté sur la nouvelle piste (`rhythm/RhythmViewModel.kt`, `midiNote`) ; non jouable sans vrai clavier.
21. « Retoucher » un bout dont les pistes ne se chargent pas, puis découper une autre chanson : « Retour » ouvrirait l'atelier de la première (`remix/RemixScreen.kt`, `cutBack`).
22. Atelier vide avec des chansons séparées mais aucune dans le morceau : « Découper une chanson » ne ferait que fermer l'atelier (`remix/RemixScreen.kt:336-342`) ; voulu ou non, à trancher.
23. Générer un son : « Pad N » et « Piste audio » sans un mot de réussite (`ui/AppRoot.kt:4017-4021`), et « Générer un autre essai » remplace le précédent sans retour (`generate/GenerateViewModel.kt:150`) ; voulu ou non, à trancher.
24. Micro annulé puis ● touché de nouveau dans la seconde : la seconde prise partirait sans micro ou serait refusée (`rhythm/RhythmViewModel.kt`) ; non jouable sans vrai micro.
25. « Garder ce que je viens de jouer » aux pads, boucle d'une mesure : plusieurs mesures jouées se replient sur une seule (DECISIONS.md:474 ne tranche pas) ; voulu ou non, à trancher.
26. Chanson en attente d'être posée dont les pistes sont illisibles : rien n'est dit (`ui/AppRoot.kt:1646-1650`).
27. Accueil, page Remix de « Que veux-tu faire ? » : après un choix de fichier annulé, l'attente resterait armée (`remix/RemixFromHome.kt:205-245`, `startedHere`).
28. « Faire des briques avec ses parties » sans assez de briques libres : rien ne se fait et rien n'est dit (`PM/SongSections.kt`, `withSongSections` rend `null`).
29. Tempo changé pendant l'enregistrement d'une case du Live au micro : le son serait coupé avec le tempo de la fin et daté avec celui du début (`rhythm/RhythmViewModel.kt`, `placeMicTake`).
30. Atelier : un bout et sa copie aux mêmes bornes s'allumeraient ensemble, et toucher la copie arrêterait le bout au lieu de la jouer (`remix/WorkshopScreen.kt:163-168`, `:404` : reconnu par ses bornes).
31. Clavier, « Arpège » allumé pendant une prise : les touches tenues sont écrites, pas l'arpège entendu (`rhythm/RhythmViewModel.kt:10171`) ; voulu ou non, à trancher.
32. « Nouvelle prise » sur une piste qui portait une boucle de la bibliothèque : la voix garderait le réglage « suit le tempo » et serait étirée (`PM/AudioTracks.kt`, `withTake`, `fit` gardé) ; voulu ou non, à trancher.
33. Séparer une chanson dont le fichier n'a pas d'extension mais un point dans son titre : le nom serait coupé au point (`remix/RemixViewModel.kt:85`, `substringBeforeLast('.')`).
34. Couper le début ou la fin d'une voix qui tourne en boucle : la longueur de la boucle ne changerait pas, d'où un blanc (`rhythm/RhythmViewModel.kt:2899-2905`, `loopSteps` gardé) ; voulu ou non, à trancher.
35. « Dans le morceau » pour un seul bout, dans un projet sans morceau dont la brique tourne depuis un moment : le bout se poserait au nombre de pas joués depuis ▶ (mesure 25 par exemple), donc très loin ; avec deux bouts, à la mesure 1 (`remix/StemBoardRouter.kt:286` et `:535`). Le message donne la mesure, et un test ancien protège ce choix quand il y a un morceau. Lu, non joué.
36. Page Remix, chanson sans tempo connu : « → Pad » et « → Live » auraient l'air actifs mais ne feraient rien et ne diraient rien (`remix/RemixScreen.kt:877-878`, `rhythm/RhythmViewModel.kt:7043` : zéro mesure à copier).
37. La notification « … est séparé » resterait après qu'on a supprimé cette chanson (`remix/SeparationService.kt:313-343`).
38. Atelier : un bout choisi puis caché par un filtre serait encore nommé par « Où mettre « X » ? », donc envoyé sans être vu (`remix/WorkshopScreen.kt:154`, `:224-229`).
39. L'accordeur ouvert pendant une prise resterait sur « Le micro n'a pas pu être ouvert… » une fois la prise finie (`rhythm/RhythmViewModel.kt:8930-8935`, `ui/AppRoot.kt` vers `:4051`) ; le moteur natif manque aux tests pour le jouer.
40. Tableau des pistes : « Fondu » changé pendant qu'un passage joue garderait l'ancien fondu à l'écoute (`remix/StemBoardScreen.kt:661`).
41. Tableau des pistes : « Découper la voix en phrases » avec un passage choisi couperait toute la chanson, sans le dire (`remix/StemBoardScreen.kt:712-713`).
42. Tableau et atelier : « Annuler » du bandeau effacé par « Patiente un instant… » si l'on touche un autre envoi trop vite (`remix/StemBoardRouter.kt:438`, `:735-741`).
43. ▶ en attente du chargement, puis l'appli quittée : la musique partirait seule au retour (`ui/AppRoot.kt:1315-1331`, `rhythm/RhythmViewModel.kt:10500-10505`) ; même cause que le 180, non joué.
44. ● pendant « Chargement des pistes… » démarrerait la prise sans la chanson et sans prévenir (`rhythm/RhythmViewModel.kt:9437-9480`).
45. ↷ ne refermerait ni le message du tableau ni la carte de découpe, alors que ↶ le fait.
46. Kit tiré de la batterie et voix en phrases : les pads libres seraient choisis avant le travail ; un pad rempli entre-temps serait recouvert.
47. Un son généré qui finit pendant que ▶ joue partirait par-dessus le morceau (`generate/GenerateViewModel.kt`).
48. Découpe : les coches resteraient après une nouvelle coupe automatique ou « Enlever » (`remix/CutModel.kt:124`, `:237-243`) ; un bout refait aux mêmes bornes repartirait coché.
49. Fiche d'un bout : « Supprimer » ne garderait pas le nom tapé juste avant ; « Annuler » rendrait l'ancien (`remix/WorkshopPieceSheet.kt:259`).
50. Accueil, Remix : « Choisir une chanson » annulé, puis l'écran recréé : la question « Que faire de … ? » reviendrait pour la chanson d'avant (`remix/RemixFromHome.kt:222-233`).
51. « Annuler » pendant la reconnaissance d'une chanson déjà séparée : elle serait dite « séparée » quand même (`remix/SeparationService.kt`, `separate()`).
52. « Annuler » tout à la fin de « Créer un son » : le son d'avant serait remplacé quand même (`generate/GenerateViewModel.kt:143-150`).
53. Nom d'un son créé, coupé à 32 caractères : un emoji à cheval laisserait un caractère cassé (`generate/GenerateViewModel.kt:30`) ; même coupe à 40 pour une chanson (`remix/RemixFromHome.kt:82`).
54. Écoute hors du moteur : le repère de fin posé sur la toute dernière image pourrait ne pas revenir sur certains téléphones, et ■ resterait affiché (`audio/PcmPlayer.kt`).
55. Découper une chanson à 3 temps : la barre de mesure et les durées dites sont comptées à 4 temps (`remix/CutScreen.kt:652`, `:841` ; `project-model/…/SongCuts.kt:139`).
56. « Refaire un passage » d'une voix, avec une partie ajoutée avant pendant la prise : les mesures refaites tomberaient à côté (`rhythm/RhythmViewModel.kt`, `Punch.from`).
57. « Enregistrer » d'une piste audio pendant une performance du Live ou une case en train de s'enregistrer : aucune des deux n'est regardée (`rhythm/RhythmViewModel.kt:2540`).
58. Fin d'un morceau chanté : la dernière syllabe perdrait la durée de la latence du micro.
59. Un son généré juste avant que le projet change : il irait dans l'autre projet, comme au 181 (`generate/GenerateViewModel.kt:226`).
60. « Dans un morceau existant » : la chanson est retirée de l'attente avant d'être lue ; illisible ou supprimée entre-temps, le projet s'ouvrirait sans elle et sans un mot (`ui/AppRoot.kt:1646-1649`) ; si le projet choisi ne s'ouvre pas, elle se proposerait à une ouverture suivante (`remix/RemixFromHome.kt:100-108`).
61. Tonalité cochée dans un projet qui a déjà des notes : seul le panneau d'harmonie change (`rhythm/RhythmViewModel.kt:6849`), malgré « Mes synthés et basses jouent en … » ; peut-être voulu.
62. Nouvelle partie ou nouvelle place dans le morceau pendant une prise : aucune garde (`rhythm/RhythmViewModel.kt:3810`, `newScene` ; `newSongPart`) ; même famille que les 185 et 190.
63. ● puis « Au micro » juste après une prise longue : ce chemin n'attend pas l'écriture de la prise d'avant, le bouton direct si (`ui/AppRoot.kt:2893` contre `:2874`) ; fenêtre courte.
64. Morceau, ↶ pendant « Écriture de la prise… » : il resterait coloré et ne ferait rien, sans un mot (`ui/AppRoot.kt`, vers 5173 ; `rhythm/RhythmViewModel.kt:11226`).
65. Le ↶ du 7 pourrait aussi effacer les premières coupes automatiques de la piste montrée (`remix/CutScreen.kt`, `LaunchedEffect(model.stem)` ; `remix/CutModel.kt:257-264`).
66. Casque touché sur une piste coupée : elle se réentend sans l'avis « La chanson dépasse la fin… », que le haut-parleur donne (`rhythm/RhythmViewModel.kt:6925` contre `:6894-6900`).
67. Boucle sans morceau et chanson de plus de 256 mesures : « Allonger le morceau » s'arrêterait à une partie de 256 mesures (`rhythm/RhythmViewModel.kt:6977-6979`).
68. Générer, « Sur le Live » : son posé sans tempo, il ne suivrait pas un tempo changé après (`rhythm/RhythmViewModel.kt:2350`, `:8765`) ; même famille que le 94.
69. Générer : « Une séparation ou un téléchargement est en cours » resterait affiché après la fin de ce travail, jusqu'à un nouveau texte.
70. Générer, « Annuler » : rien ne changerait à l'écran tant que le calcul n'a pas rendu la main ; durée à mesurer sur un téléphone.
71. Modèle de « Générer » téléchargé à moitié puis abandonné : « Supprimer le modèle » ne paraît que s'il est complet, la place prise n'est pas rendue (`generate/GenerateScreen.kt:145`, `GenerateFooter`).
72. Séparer avec un téléphone presque plein : la chanson est décodée dans le cache (`remix/SeparationService.kt:223`) avant que la place soit regardée (`:231`) : texte technique au lieu de « Stockage plein ».
73. « Versions du morceau » touché juste après une prise ne regarde pas si elle est encore en train de s'écrire (`rhythm/RhythmViewModel.kt:6291`), au contraire de ses voisins ; fenêtre très courte.
74. « Générer » écrit un tempo entier dans son exemple (« 93 BPM » pour un projet à 93,8 : `GenerateUi.projectBpm`).
75. « Déjà sur un pad » suit l'atelier ouvert, pas le projet : pad vidé, ou projet rouvert, la question se pose à tort ou ne se pose plus (`remix/PadPick.kt:95`, `:146-150`).
76. Dupliquer un projet dont la dernière voix attend encore d'être rangée (appli fermée pendant l'enregistrement) : la copie n'a pas cette voix (`PM/ProjectCatalog.kt:113-120` ne copie que `samples/`) ; l'original la garde.
77. Le nom d'un bout en train d'être écrit se perd si la fenêtre s'en va (même famille que le soupçon 49).
78. Une deuxième séparation demandée pendant la première ne dit rien ; aucun chemin simple trouvé pour y arriver.
79. « Sur un pad » refusé faute de pad libre : le bout serait quand même noté « déjà sur un pad », et l'envoi suivant poserait la question à tort (`remix/CutScreen.kt:996`, `:1054` notent avant de savoir). Voisin du soupçon 75.
80. Atelier : deux fois de suite la même phrase, la deuxième disparaîtrait trop vite, les 6 s ne repartent pas (`remix/WorkshopDock.kt:104-109`, l'effet suit le texte).
81. « Relancer » une séparation interrompue pendant le téléchargement du modèle de génération : refusée, et l'accès au fichier est rendu (`remix/SeparationService.kt:146-151`, `remix/RemixViewModel.kt:99-105`) ; il faudrait rechoisir la chanson.
82. Une chanson de 7 minutes et moins d'une demi-seconde de trop serait refusée avec « Morceau trop long (7:00) : 7 minutes au maximum. » (`remix/SeparationService.kt:428-431`).
83. Tes coupes : un bout coché, supprimé, puis « Annuler » : il reviendrait décoché (`PM/CutShelf.kt:275-293`).
84. « Allonger le morceau » s'arrêterait sans un mot à 128 parties, la fin de la chanson toujours coupée (`PM/RemixOverrun.kt:43`).
85. Coupes relues du disque : un bout trop court écarté décalerait les bouts cochés d'après (`PM/SongCuts.kt:68-77`).
86. Live, les quatre pistes de la chanson coupées et un passage dans la case : la colonne serait montrée coupée alors que le passage s'entend, et son haut-parleur rouvrirait toute la chanson au lieu de couper le passage (`rhythm/RhythmViewModel.kt:4757-4793`).
87. Boucle exportée sans morceau : si seules des pistes coupées de la chanson durent plus loin, l'export finirait par un blanc (`PM/Remix.kt:180`, `rhythm/RhythmViewModel.kt:11831`). Même cause que C18-remix-208.
88. « Refaire » un passage : si la voix change pendant le court collage du passage (« Normaliser », autre prise), le passage chanté serait perdu sans un mot, son attente retirée quand même (`rhythm/RhythmViewModel.kt:2822-2832`). Famille de C18-remix-110 : à jouer avec sa réparation.

## Vu ailleurs
- Voix : une boucle de la bibliothèque qui suit le tempo est dite « Enregistrée à 140 BPM… elle ne tombe plus pile », et « Refaire un passage » s'y refuse (`PM/AudioTracks.kt:218`, `tempoDiffers` ignore `follows` ; `audiotracks/AudioTracksScreen.kt:569`). Lu, non joué.
- Morceau, appui long sur une piste séparée : à 32 bouts, « Couper … à la mesure N » reste actif et ne fait rien (`session/TimelineScreen.kt:1953-1957`, `StemEdits.kt:44`). Lu, non joué.
- Même menu : déplacer un bout sur un autre cache celui de dessous sans le dire (`StemEdits.kt:54-61`). Lu, non joué.
- Voix, « Refaire un passage » après avoir déplacé la prise de la mesure 1 à la mesure 5 : le bouton dit encore « Refaire mes. 1-4 », et ce qu'on rechante là serait perdu (`audiotracks/AudioTracksScreen.kt:718-719`, mesures retenues par fichier seul ; `audio/AudioEdits.kt:99`). Lu, non joué ; à regarder en premier, un chant peut se perdre.
- Morceau en 3/4 : les notes tirées d'un enregistrement ou d'un fichier MIDI prennent la même liste de longueurs à quatre temps que C18-remix-47 (`PM/Transcription.kt:28`, `PM/MidiFile.kt:329`). Lu, non joué.
- Morceau hors 4/4 (3/4, 5/4, 7/4), une mesure comptée d'office à 16 pas, cinq endroits lus, non joués :
  - Notes, « Créer : Accords », « Ligne de basse », « Arpège » : un accord tous les quatre temps, pas à chaque mesure (`PM/Notes.kt:230-262`, `rhythm/RhythmViewModel.kt:8091-8112`).
  - Acide, « Longueur : 1 mesure » : 16 pas au lieu de 12 en 3/4 (`rhythm/RhythmViewModel.kt:10376`, `acid/AcidScreen.kt:245-252`).
  - « Accords du morceau » : une boucle d'une mesure reste sur le premier accord dans une partie de deux mesures (`PM/ChordTrack.kt:225`).
  - Import d'un fichier MIDI : la mélodie et la batterie arrondies à 16 pas, donc au milieu d'une mesure (`PM/MidiFile.kt`, `importInto`).
  - « Génère-moi un pattern » : la ligne acide rallongée à 32 pas (`PM/Acid.kt:153`, `PM/WizardAcid.kt:112`).
- Zone morceau (lu, non joué) : « Garder la sélection » sur une boucle qui suit le tempo la décale quand le projet n'est pas à son tempo : `rhythm/RhythmViewModel.kt:2899-2905` coupe en secondes du fichier et `afterCutStart` (`PM/AudioTracks.kt:183`) compte au tempo du projet, sans regarder `follows`.
- Synthé, importer un son du téléphone pour la piste 1 puis toucher la piste 2 pendant le décodage : le son se poserait sur la piste 2 (`rhythm/RhythmViewModel.kt:3184-3197`, `:3030`). Lu, non joué.
- Clavier MIDI : associer un réglage à la molette (CC 1) ou à la pédale (CC 64) est accepté et affiché, mais ne ferait rien (`rhythm/RhythmViewModel.kt:2973-2986`). Lu, non joué.
- Pads, « Garder dans ma bibliothèque » d'un son « Calé au tempo » : gardé avec le tempo du projet, alors que le fichier gardé est à son tempo d'origine (`rhythm/RhythmViewModel.kt:3113-3115`). Lu, non joué.
- Pads, « Découpe » : toucher « Grille » avant la fin de l'analyse laisserait « Sur les pads » gris (`rhythm/RhythmViewModel.kt:8674-8678`, `:8708-8724`). Lu, non joué.
- Remix, Mode simple : après l'ajout d'une chanson, le message « Ta boucle devient un morceau aussi long que la chanson… » se pose sur « Découper la chanson » et prend le toucher jusqu'à « Compris » (place des messages dans `ui/AppRoot.kt`, même famille que T17-57).
- Morceau, couper en deux une partie répétée : une voix de brique réglée « une fois par partie » se rejouerait au début de la seconde moitié (`PM/SongTimeline.kt:187-190`, rien n'est retenu dans ce cas ; `rhythm/RhythmViewModel.kt:4406`). Lu, non joué.
- Morceau, après la coupe d'une partie à sa propre longueur : la forme d'onde d'une voix de brique serait dessinée là où rien ne joue (`PM/AudioTracks.kt:343-368`, `audioSpans` ne regarde pas `fromBars`). Lu, non joué.
- Partager (ou « La scène » à l'export), projet sans morceau : une boucle du Live qui suit le tempo est comptée à sa durée d'origine. Une boucle de 8 mesures à 120 BPM, projet passé à 121 : le fichier ferait 9 mesures ; une de 16 mesures ramenée à 100 BPM : il s'arrêterait à 14 (`PM/AudioTracks.kt:197` et `:286`, `follows` ignoré). Lu, non joué ; à regarder en premier, le fichier partagé serait faux.
- Pad Live, pages B à D : quand la page A n'a aucune boucle calée, changer le tempo ne recalerait pas celles des autres pages (`rhythm/RhythmViewModel.kt:11131`, `live.clips` au lieu de `live.all`). Lu, non joué.
- Zone 3 (`notes`), Notes › « Importer des notes » › « Un fichier MIDI », ouvert depuis la piste 2 : le premier canal irait toujours sur la piste 1 et remplacerait son air, hors de l'écran, sans un mot ; la carte parle pourtant du piano roll montré. ↶ le rendrait (`ui/AppRoot.kt:3720`, `rhythm/RhythmViewModel.kt:12801-12820`, `PM/MidiFile.kt:318`). À regarder en premier. Lu, non joué.
- Zone 3 (`notes`), même carte : ce qui dépasse 16 mesures (un son long, un .mid de 20 mesures, « Au micro » au-dessus de 128 BPM) serait jeté sans un mot (`PM/Transcription.kt:28-29`, `rhythm/RhythmViewModel.kt:8208-8210`). La limite est voulue, pas le silence. Lu, non joué.
- Zone 4 (morceau), « Voix » : poser un autre fichier sur une piste réglée sur « Tout le morceau » (mesure 9, volume, fondus) la remet en boucle à la mesure 1, réglages perdus, et l'avis « boucle au bout de 64 mesures » se tait, car il regarde l'ancien son (`rhythm/RhythmViewModel.kt:2246` et `:2307`). Lu, non joué.
- Zone 6 (`live`), prise du Live jouée aux pads, huit pistes audio déjà prises et une autre limite dépassée dans la même prise (plus de 16 réglages, ou morceau plein) : l'avis « les pads live de cette prise n'ont pas été gardés » (`rhythm/RhythmViewModel.kt:6011`) serait aussitôt remplacé par l'autre (`:6131`) ; les pads manqueraient sans un mot. Lu, non joué.
- Doublons entre zones, vus en comparant les rapports le 2026-12-22 (textes seulement, code non relu) : 41 défauts d'ici ont la même cause qu'un défaut d'un autre rapport ; une seule réparation suffit pour les deux. Au chef de choisir le lot qui la porte. Le numéro d'abord d'ici, puis C18- de l'autre zone : 41 = rythme-88 ; 42 = rythme-89 ; 44 = rythme-261 ; 45 = rythme-32 ; 46 = rythme-30 ; 47 = rythme-24 ; 50 = live-19, rythme-147 ; 51 = live-20, rythme-108 ; 52 = rythme-26 ; 53 = rythme-114 ; 54 = rythme-214 ; 55 = rythme-31 ; 66 = rythme-233 ; 69 = rythme-27 ; 71 = live-42 ; 77 = rythme-112 ; 84 = rythme-161 ; 87 = rythme-29 ; 91 = rythme-267 ; 92 = rythme-28 ; 95 = rythme-148 ; 98 = rythme-159 ; 99 = rythme-160, notes-15 ; 103 = rythme-199 ; 105 = live-15, rythme-34 ; 106 = rythme-270 ; 111 = rythme-41 ; 114 = rythme-209 ; 116 = rythme-142 ; 117 = rythme-198 ; 118 = rythme-146, rythme-96 ; 126 = rythme-239 ; 127 = rythme-212 ; 128 = rythme-92 ; 129 = rythme-45 ; 130 = live-91 ; 138 = rythme-201 ; 139 = live-90 ; 142 = rythme-95 ; 155 = rythme-101 ; 158 = rythme-43.
- Zone `moteur`, C18-moteur-22 (une piste de la chanson coupée s'entend au départ) : même chose dans les fichiers de « Piste par piste », où chaque piste commence par un reste des trois autres. Mesuré ici sur le moteur, réglages posés à l'arrêt comme le fait l'export : `engine/host-tests/cherche18_remix_muet_au_depart.cpp` (0,150 au lieu de 0, 93 ms ; témoins verts : une demi-seconde plus tard, et le ▶ suivant). Non recompté.
- Mes projets : la même démo ouverte deux fois donne deux projets du même nom (`ui/AppRoot.kt:1139`, `projects/ProjectsViewModel.kt:204-208`), alors que la décision du 2026-10-22 veut « jamais deux noms pareils ». Lu, non joué.

## Pas regardé
- Rien sur un vrai téléphone : ni vraie séparation, ni vraie génération, ni appel entrant, ni disque vraiment plein. Les preuves sont des tests de l'appli sur ordinateur.
- Téléphone couché : regardé pour les questions de la zone (162, 165, 166), pas avec de gros textes ; à voir : « Quel modèle ? » et « Supprimer cette chanson ? » (`remix/RemixScreen.kt:724-752`, `:1068-1095`), sans défilement.
- La qualité du son séparé et les clics aux coupes : aucun rendu mesuré. Seuls niveaux, tempo et piste coupée au départ sont mesurés sur le moteur (`engine/host-tests/cherche18_remix_*.cpp`).
- L'export vidéo d'un projet avec chanson, et la place des coupes de l'atelier dans le .zip partagé : pas relus à part.
- Langues autres que le français : l'arabe en partie seulement (159, 167) ; le reste, et les gros textes, laissés aux lots REP-COUPE et REP-T17-MOTS.

Total : 16 graves, 126 gênes, 68 détails, 88 soupçons
