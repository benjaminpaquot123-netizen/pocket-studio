# CHERCHE-18, zone « remix »

Code cherché : `3d7ac8d15` (paquets `remix`, `record`, `analysis`, `generate`). Tests rouges neufs, dans
`app/src/test/java/com/pocketstudio/app/`. Rien n'est réparé. Chemins courts : `remix/…` = `app/src/main/java/com/pocketstudio/app/remix/…`,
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
- On voit : le début est recoupé ; hors de l'écran, les 20 derniers bouts de la chanson ont disparu, aucun mot.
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
- Cause : `remix/CutModel.kt:223` et `:230` (temps le plus proche hors du bout), `PM/SongCuts.kt:197` et `:206` (`coerceIn` au minimum).
- Acceptation : « Fin et Début posent le bord là où est la tête ou sur un temps à l'intérieur du bout, jamais une miette. »
- Tests : `Cherche18RemixOutilsTest#endOnAPhraseOffTheBeatNeverLeavesASliver`, `#startNearTheEndOfAPhraseOffTheBeatNeverLeavesASliver`

### C18-remix-07 (gêne) : ↶ défait la coupe d'une autre piste, sans qu'on le voie
- Écran : « Découper la chanson ». Gestes : couper la voix, passer sur la batterie, ↶.
- On voit : rien ne bouge sur la batterie ; la coupe de la voix est perdue.
- Cause : `remix/CutModel.kt:202` et `:471` (une seule histoire pour les quatre pistes, la piste montrée ne suit pas).
- Acceptation : « ↶ défait ce que je vois, ou me ramène sur la piste où il défait. »
- Test : `Cherche18RemixOutilsTest#undoWhileTheDrumsAreShownNeverUndoesTheVoiceUnseen`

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
- Écran : « Découper la chanson », piste jamais coupée. Gestes : ouvrir, « Couper ici » pendant que l'appli cherche.
- On voit : la coupe apparaît, puis disparaît quand les coupes automatiques arrivent.
- Cause : `remix/CutScreen.kt:263-275`, `remix/CutModel.kt:257` (`firstCuts` remplace sans regarder ce qui a été fait entre-temps).
- Acceptation : « Ce que je coupe pendant que l'appli cherche reste. »
- Test : `Cherche18RemixCoupesPresseesTest#aCutMadeByHandWhileTheFirstCutsAreSoughtStays`

### C18-remix-11 (grave) : « Mettre à jour aussi » écrase un autre son du pad
- Écran : « Découper la chanson » (retouche d'un bout). Gestes : bout envoyé sur le pad live 5 ; dans un autre projet (ou après avoir mis « Mon solo » sur ce pad), « Mettre à jour aussi ».
- On voit : « Mon solo » est remplacé, sans question.
- Cause : `remix/StemBoardRouter.kt:345` (branche `LivePads` : ne regarde pas ce que le pad contient) ; `PM/CutShelf.kt:44` (l'usage ne dit pas de quel projet).
- Acceptation : « Mettre à jour ne remplace que ce même bout ; si le pad tient autre chose, on me demande. »
- Test : `Cherche18RemixEnvoisTest#anUpdateNeverCoversAnotherSoundOnThePad`

### C18-remix-12 (gêne) : plusieurs bouts, pads presque pleins : la question n'en garde qu'un
- Écran : « Découper la chanson » ou atelier. Gestes : cocher 5 bouts, « Vers les pads », 2 pads libres.
- On voit : 2 posés, puis « quel pad ? » pour le seul dernier bout ; les deux autres sont oubliés sans un mot.
- Cause : `remix/StemBoardRouter.kt:513` (`sendPieces` : une route par bout), `:620` (`ask` écrase la question d'avant).
- Acceptation : « Tous les bouts sans pad libre me sont demandés, ou l'appli me dit combien n'ont pas trouvé de place. »
- Test : `Cherche18RemixEnvoisTest#morePiecesThanEmptyPadsAsksForAllTheOnesLeft`

### C18-remix-13 (gêne) : « Annuler » après plusieurs bouts n'en retire qu'un
- Écran : « Découper la chanson ». Gestes : 4 bouts vers les pads, « Annuler » sur le message.
- On voit : un seul pad se vide, trois bouts restent.
- Cause : `remix/StemBoardRouter.kt:513` (4 étapes d'annulation), `:440` (`undoLast` en défait une).
- Acceptation : « Annuler reprend tout ce que mon geste a posé. »
- Test : `Cherche18RemixEnvoisTest#undoAfterSeveralPiecesTakesThemAllBack`

### C18-remix-14 (gêne) : plusieurs bouts « sur une piste » : ni « Annuler », ni marque dans l'atelier
- Écran : « Découper la chanson » ou atelier. Gestes : deux bouts, « Vers une piste ».
- On voit : ils entrent dans le morceau, mais sans « Annuler », et l'atelier ne dit pas où ils sont ; un bout seul a les deux.
- Cause : `remix/StemBoardRouter.kt:528-547` (ni `landed`, ni `use`).
- Acceptation : « Plusieurs bouts mis dans le morceau ont le même Annuler et la même marque qu'un seul. »
- Test : `Cherche18RemixEnvoisTest#severalPiecesInTheSongCanBeTakenBackAndSayWhereInTheWorkshop`

### C18-remix-15 (gêne) : la chanson choisie juste après « Annuler » est jetée
- Écran : Remix. Gestes : « Annuler » pendant une séparation, puis choisir une autre chanson tout de suite.
- On voit : « Un téléchargement de modèle est en cours : réessaie quand il sera fini. » alors qu'il n'y en a pas ; à la fin de l'ancienne passe, plus rien : la nouvelle chanson n'est jamais séparée.
- Cause : `remix/RemixScreen.kt:769` dit « annulé » aussitôt, mais `remix/SeparationService.kt:95` (`running`) reste vrai jusqu'à la fin de la passe ; la branche « else » jette la demande.
- Acceptation : « Après Annuler, je choisis une autre chanson et elle se sépare ; s'il faut attendre, l'écran dit pourquoi, avec la vraie raison. »
- Tests : `Cherche18RemixSeparationTest#aSongChosenRightAfterCancelIsNotAnsweredWithAModelDownload`, `Cherche18RemixSeparationTest#aSongChosenRightAfterCancelIsSeparatedOnceThePassEnds`

### C18-remix-16 (gêne) : la suppression d'une chanson peut être refusée sans un mot
- Écran : Remix. Gestes : préparer une chanson pour le morceau, la retirer, puis poubelle, « Supprimer » (dans les 24 h).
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

### C18-remix-19 (détail) : « Jeter ce son » perd le son fabriqué, sans retour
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
- On voit : « 8 phrases sur les pads 9 à 16. » ; les quatre dernières phrases manquent, aucun mot.
- Cause : `remix/StemEditor.kt:136-139` (`take(max)`), `remix/StemBoardRouter.kt:673-685` (`left` ne compte que les phrases sans pad libre, pas celles au-delà de huit).
- Acceptation : « S'il y a plus de phrases que de pads, le message dit combien sont restées de côté. »
- Test : `Cherche18RemixRenvoiTest#phrasesLeftOutAreSaid`

### C18-remix-23 (détail) : l'écoute d'un long passage s'arrête à une minute sans le dire
- Écran : tableau des pistes. Gestes : choisir 90 secondes, « Écouter ».
- On voit : le son s'arrête à 60 s ; avec « Boucle », seule la première minute tourne ; aucun mot. L'envoi, lui, n'est pas coupé ici.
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
- Écran : découpe et atelier. Gestes : téléphone plein, découper des bouts, les nommer, fermer l'appli, revenir.
- On voit : les bouts sont montrés comme gardés ; au redémarrage ils n'y sont plus (l'atelier revient à la dernière liste écrite) ; rien n'a été dit avant ni après.
- Cause : `remix/CutShelfStore.kt:207` (la réponse de `CutShelfFile.save`, faux en cas d'échec, est jetée) ; l'atelier ne sait montrer que les listes abîmées (`remix/WorkshopScreen.kt:289-300`).
- Preuve : écriture refusée par le système de fichiers dans le test (même chemin que le disque plein), pas un vrai téléphone plein.
- Acceptation : « Si mes bouts ne peuvent pas être gardés, l'appli me le dit tout de suite, avec la raison. »
- Test : `Cherche18RemixGardeTest#piecesThatCouldNotBeSavedAreSaid`

### C18-remix-26 (détail) : un morceau illisible manque dans « Dans quel morceau ? », et on lit « Aucun morceau pour l'instant. »
- Écran : Remix, « Que faire de cette chanson ? ». Gestes : avoir un morceau abîmé, choisir « Dans un morceau existant ».
- On voit : le morceau manque dans la liste, sans explication ; s'ils sont tous abîmés, « Aucun morceau pour l'instant. », alors que l'accueil les montre.
- Cause : `remix/RemixFromHome.kt:124` (filtre) et `:144-148` (la phrase).
- Acceptation : « Un morceau qui ne peut pas recevoir la chanson est dit, avec la raison ; l'appli ne dit jamais que je n'en ai aucun si j'en ai. »
- Tests : `Cherche18RemixDestinationTest#aProjectLeftOutOfTheListIsSaid`, `Cherche18RemixDestinationTest#projectsThatCannotBeReadAreNotSaidToBeNone`

## Soupçons
Lus dans le code, jamais joués : non comptés comme défauts.
1. Découpe demandée depuis une chanson dont les pistes ne se chargent jamais : le bouton resterait sur « Chargement des pistes… », et la découpe pourrait s'ouvrir plus tard par surprise (`remix/RemixScreen.kt:315-325`, `cutFor`).
2. « Écouter » une chanson séparée dont un fichier est illisible : la lecture s'arrête, l'erreur ne va qu'au journal (`remix/RemixViewModel.kt:158-162`).
3. « Retoucher » un bout dont la chanson n'est plus dans la liste : rien ne s'ouvre, rien n'est dit (`ui/AppRoot.kt:4312`).
4. Atelier : une recherche ou un filtre cache le bout choisi, qui reste choisi pour l'envoi (`remix/WorkshopScreen.kt:146-178`).
5. Un passage de plus de 32 mesures envoyé au Live tourne sur 32 mesures ; dit ou non : pas vérifié (`RemixCell.MAX_BARS`).
6. « Mettre à jour aussi » avec plusieurs bouts posés : les bouts muets ne sont pas comptés dans le message (`remix/StemBoardRouter.kt`, `putPiecesOn`).
7. Pad choisi d'avance dans le Live, puis page quittée sans envoyer : le pad visé resterait gardé pour l'envoi suivant (`liveTarget`).
8. Appli tuée deux fois pendant une séparation : le message « interrompue » serait perdu (`remix/SeparationJob.kt`, `markRunning` et `recover`).
9. Générer un son : pas d'« Annuler » pendant « Vérification du modèle… » (`generate/GenerateScreen.kt`).
10. Générer un son : texte coupé à 300 caractères sans le dire (`generate/GenerateViewModel.kt:65`).
11. Générer un son : appli tuée, le son fabriqué et le texte sont perdus (seulement en mémoire, `generate/GenerateViewModel.kt`).
12. Découpe jamais coupée : un ↶ peut ne rien changer à l'écran (`remix/CutModel.kt:195`).
13. Import d'une chanson : la longueur annoncée peut dépasser ce qui reste après le départ choisi (`remix/SongImportSheet.kt`).
14. Séparer une deuxième fois la même chanson sous un autre nom garde l'ancien nom (`remix/StemStore.kt`).

## Vu ailleurs
- Morceau, appui long sur une piste séparée : à 32 bouts, « Couper … à la mesure N » reste actif et ne fait rien (`session/TimelineScreen.kt:1953-1957`, `StemEdits.kt:44`). Lu, non joué.
- Même menu : déplacer un bout sur un autre cache celui de dessous sans le dire (`StemEdits.kt:54-61`). Lu, non joué.

## Pas regardé
- `generate/T5Tokenizer.kt` (découpage du texte pour le modèle).
- Rien sur un vrai téléphone : ni vraie séparation, ni vraie génération, ni appel entrant, ni disque vraiment plein. Les preuves sont des tests de l'appli sur ordinateur.
- Rotation : l'appli ne recrée pas l'écran (manifeste, ligne 54), donc pas cherchée plus loin.
- Le son lui-même (qualité de la séparation, clics aux coupes) : aucun rendu mesuré.
- Langues autres que le français, et gros textes : laissés aux lots REP-COUPE et REP-T17-MOTS.
