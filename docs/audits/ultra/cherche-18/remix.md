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

## Soupçons

## Vu ailleurs

## Pas regardé
