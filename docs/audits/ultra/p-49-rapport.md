# P-49 : rapport (Remix : la planche et l'écoute, petits défauts)

Branche `eq/p-49`, base `8bfd47063e40255abf5f100594360fb2de2b3fe3` (tête de P-68) et tête finie `193aefc1ba73336ec58cfc85e34718e795c0a1eb` de T18-15, fusionnée sans conflit par `fea7a045ae819e073f7593f3583e17a3c5973c9f`. Dernier code : `466d31d47be07e7f8b08181cb8cadb04952ca60e`.
État : 15 points tentés, 4 déjà faits (un test chacun), 0 non pris.

tests: P49BinTest, P49BoardTest, P49CutAskTest, P49CutModelTest, P49RemixPageTest, P49RemoveHeardTest
fichiers: app/src/main/java/com/pocketstudio/app/remix/CutModel.kt, app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt, app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardScreen.kt, project-model/src/main/resources/i18n/*/p_49.json, app/src/test/java/com/pocketstudio/app/remix/P49BinTest.kt, app/src/test/java/com/pocketstudio/app/remix/P49BoardTest.kt, app/src/test/java/com/pocketstudio/app/remix/P49CutAskTest.kt, app/src/test/java/com/pocketstudio/app/remix/P49CutModelTest.kt, app/src/test/java/com/pocketstudio/app/remix/P49RemixPageTest.kt, app/src/test/java/com/pocketstudio/app/remix/P49RemoveHeardTest.kt

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| S-24-2 | Une fenêtre liste les morceaux qui tiennent ma chanson : le morceau ouvert n'y est nommé qu'une fois. | tenté |
| S-28b-1 | Ma chanson est trop loin du tempo pour le suivre : la phrase qui le dit est en ambre, pas en gris. | déjà fait, preuve : `P49RemixPageTest#aSongTooFarFromTheTempoSaysSoInAmber` |
| S-33-3 | La connexion change pendant la fenêtre du modèle : le texte suit, et il ne dit « Tu es en Wi-Fi » que si c'est vrai. | tenté (deux phrases neuves : câble, Wi-Fi compté) |
| S-33-4 | Je tourne le téléphone ou je change de chanson pendant une demande de coupe : elle n'est ni perdue ni appliquée à la mauvaise chanson. | tenté |
| S-33-5 | Je touche une bande tout au bord droit : la chanson y reste visible, pas réduite à un trait. | tenté |
| S-33-6 | Un refus « joue dans… » s'affiche : il part dès que la raison a disparu, sans retoucher la corbeille. | tenté |
| S-42-6 | Sur la planche, je glisse vers le haut depuis la règle : la page défile. | tenté |
| S-42-7 | Le téléphone interrompt mon geste : mon passage choisi reste. | tenté |
| S-42-8 | Je coupe une piste pendant que la planche est ouverte : « coupée » s'affiche aussitôt. | tenté |
| S-46-5 | Un message s'affiche sur la planche : je peux encore toucher toutes les actions de la carte. | tenté |
| S-49-2 | Je pose un son de la planche sur un pad de batterie : un bouton « Voir » m'y emmène. | déjà fait, preuve : `P49BoardTest#aSoundPutOnADrumPadHasItsWayThere` |
| S-planche-2 | Planche courte à 200 % : une flèche me dit que le message continue plus bas. | tenté |
| S-46-4 | Je déplace une barre puis je la remets : ↶ ne compte pas un pas pour rien. | tenté |
| S-coupe-2 | Un envoi refusé depuis une piste que je regardais seulement n'y pose rien. | tenté |
| S-coupe-3 | Après « Annuler » sur une autre piste, déplacer le bout revenu n'en crée pas un double à l'atelier. | déjà fait, preuves : `P49CutModelTest#undoneFromTheVoiceThenMovedThePieceIsThereOnce`, `#undoneFromAThirdTrackThenMovedThePieceIsThereOnce` |
| S-09-6 | Sur une chanson très courte, le premier bout tombe sur un temps, et le message d'une coupe trop courte dit la vraie raison. | tenté |
| S-39-2 | J'écoute un bout et je touche « Enlever » : c'est ce bout-là qui part, pas un autre coché. | tenté |
| N-77-1 | Je redécoupe la même chanson de la bibliothèque après « Accueil » et un retour par un autre onglet : c'est elle qui s'ouvre, pas celle du projet. | tenté |
| S-24-1 | Seule la version d'avant tient ma chanson : l'appli me dit quoi faire pour la supprimer. | déjà fait, preuve : `P49BinTest#aSongOnlyTheVersionFromBeforeHoldsSaysHowToFreeIt` |

corrige: S-24-2 | gravité: mineur
corrige: S-33-3 | gravité: mineur
corrige: S-33-4 | gravité: mineur
corrige: S-33-5 | gravité: mineur
corrige: S-33-6 | gravité: mineur
corrige: S-42-6 | gravité: mineur
corrige: S-42-7 | gravité: mineur
corrige: S-42-8 | gravité: mineur
corrige: S-46-5 | gravité: mineur
corrige: S-planche-2 | gravité: mineur
corrige: S-46-4 | gravité: mineur
corrige: S-coupe-2 | gravité: mineur
corrige: S-09-6 | gravité: mineur
corrige: S-39-2 | gravité: mineur
corrige: N-77-1 | gravité: mineur

## Chemins
chemin: Remix, téléphone tourné pendant la demande de coupe | test: P49CutAskTest#turnedInTheWorkshopTheCutComesBackWithItsTicks
chemin: Remix, téléphone tourné après la demande du modèle | test: P49CutAskTest#turnedAfterAskingForTheModelTheSongsChoiceStillOpens
chemin: Remix, autre chanson pendant une demande de coupe | test: P49CutAskTest#aSongAskedForThenLeftDoesNotTakeTheCutOfTheNextOne
chemin: Remix, même chanson redécoupée après « Accueil » | test: P49CutAskTest#theSameSongCutAgainAfterHomeIsTheOneThatOpens
chemin: Remix, fenêtre du modèle, la connexion change | test: P49RemixPageTest#theModelsWindowFollowsTheConnection
chemin: Remix, fenêtre du modèle, téléphone sur câble | test: P49RemixPageTest#aCableIsNotSaidToBeWifi
chemin: Remix, fenêtre du modèle, Wi-Fi compté | test: P49RemixPageTest#aMeteredWifiIsSaidToBeOne
chemin: Remix, bande touchée au bord droit | test: P49RemixPageTest#aTouchAtTheRightEdgeKeepsTheSongInSight
chemin: Remix, liste des morceaux qui tiennent la chanson | test: P49BinTest#theOpenProjectAndItsOwnCopyFromBeforeAreNamedOnce
chemin: Remix, refus de la corbeille | test: P49BinTest#aRefusalGoesOnceItsReasonHasGone
chemin: Planche, glisser depuis la règle | test: P49BoardTest#slidingUpFromTheRulerMovesThePage
chemin: Planche, glissé interrompu | test: P49BoardTest#aSlideTakenAwayByThePhoneKeepsTheStretch
chemin: Planche, poignée interrompue | test: P49BoardTest#aHandleTakenAwayByThePhoneKeepsTheStretch
chemin: Planche, piste coupée pendant qu'elle est ouverte | test: P49BoardTest#aTrackMutedWhileTheBoardIsOpenSaysSo
chemin: Planche en Pro, message affiché | test: P49BoardTest#everyActionIsReachableUnderAMessageInPro
chemin: Planche courte à 200 %, message affiché | test: P49BoardTest#everyActionIsReachableUnderAMessageOnAShortPageLargestText
chemin: Planche courte à 200 %, message plus long que sa place | test: P49BoardTest#aMessageLongerThanItsRoomSaysItGoesOn
chemin: Découpe, « Un bout », barre remise en place puis ↶ | test: P49CutModelTest#aBarOfThePieceMovedThenPutBackIsNoUndoStep
chemin: Découpe, envoi refusé depuis une piste regardée | test: P49CutModelTest#aRefusedSendFromATrackWhoseOwnBarsAreTheSamePutsNothingThere
chemin: Découpe, première coupe d'une chanson très courte | test: P49CutModelTest#theFirstPieceOfAVeryShortSongIsOnABeat
chemin: Découpe, bout trop court pour être coupé | test: P49CutModelTest#aPieceTooShortToCutSaysSo
chemin: Découpe, « Enlever » pendant l'écoute d'un bout | test: P49RemoveHeardTest#thePieceHeardAloneGoesNotTheTickedOne
chemin: Découpe, le bouton dit quel bout partira | test: P49RemoveHeardTest#theButtonSaysBeforehandWhichPieceGoes
chemin: Découpe, l'écoute ne fait pas bouger la page | test: P49RemoveHeardTest#listeningToAPieceMovesNothingOnThePage

## Rouge puis vert
- `a19b80634b` rouge: P-49 a cut or a model asked for outlives a turned phone and stays on its own song, S-33-4 (P49CutAskTest#turnedInTheWorkshopTheCutComesBackWithItsTicks, #theTicksOfASongGoneAreNotPutOnAnother, #aSongAskedForThenLeftDoesNotTakeTheCutOfTheNextOne, #turnedAfterAskingForTheModelTheSongsChoiceStillOpens, #aSecondFailureLikeTheFirstLeavesNothingArmed)
- `74c205a491` vert: P-49 a cut or a model asked for outlives a turned phone and stays on its own song, S-33-4 (P49CutAskTest#turnedInTheWorkshopTheCutComesBackWithItsTicks, #theTicksOfASongGoneAreNotPutOnAnother, #aSongAskedForThenLeftDoesNotTakeTheCutOfTheNextOne, #turnedAfterAskingForTheModelTheSongsChoiceStillOpens, #aSecondFailureLikeTheFirstLeavesNothingArmed)
- `2805872604` rouge: P-49 a send refused from a track only looked at puts nothing there, S-coupe-2 (P49CutModelTest#aRefusedSendFromATrackWhoseOwnBarsAreTheSamePutsNothingThere)
- `64d0a8b937` vert: P-49 a send refused from a track only looked at puts nothing there, S-coupe-2 (P49CutModelTest#aRefusedSendFromATrackWhoseOwnBarsAreTheSamePutsNothingThere)
- `5cef829197` rouge: P-49 a gesture taken away by the phone keeps the stretch chosen on the board, S-42-7 (P49BoardTest#aStillFingerTakenAwayByThePhoneKeepsTheStretch, #aSlideTakenAwayByThePhoneKeepsTheStretch, #aHandleTakenAwayByThePhoneKeepsTheStretch, #aSlideTakenAwayWithNothingChosenChoosesNothing)
- `f5ca449ec7` vert: P-49 a gesture taken away by the phone keeps the stretch chosen on the board, S-42-7 (P49BoardTest#aStillFingerTakenAwayByThePhoneKeepsTheStretch, #aSlideTakenAwayByThePhoneKeepsTheStretch, #aHandleTakenAwayByThePhoneKeepsTheStretch, #aSlideTakenAwayWithNothingChosenChoosesNothing)
- `a10cb42909` rouge: P-49 the library song cut again after Accueil is the one that opens, N-77-1 (P49CutAskTest#theSameSongCutAgainAfterHomeIsTheOneThatOpens)
- `5ace962597` vert: P-49 the library song cut again after Accueil is the one that opens, N-77-1 (P49CutAskTest#theSameSongCutAgainAfterHomeIsTheOneThatOpens)
- `f4db1e8ff1` rouge: P-49 the open project is named once in the list of what holds a song, S-24-2 (P49BinTest#theOpenProjectAndItsOwnCopyFromBeforeAreNamedOnce)
- `3b14a2e537` vert: P-49 the open project is named once in the list of what holds a song, S-24-2 (P49BinTest#theOpenProjectAndItsOwnCopyFromBeforeAreNamedOnce)
- `3a61cd2708` rouge: P-49 the model's window follows the connection and only says Wi-Fi on Wi-Fi, S-33-3 (P49RemixPageTest#theModelsWindowFollowsTheConnection, #aCableIsNotSaidToBeWifi)
- `4d15f8d4a9` vert: P-49 the model's window follows the connection and only says Wi-Fi on Wi-Fi, S-33-3 (P49RemixPageTest#theModelsWindowFollowsTheConnection, #aCableIsNotSaidToBeWifi)
- `18f0655af0` rouge: P-49 a touch at the right edge of the strip keeps the song in sight, S-33-5 (P49RemixPageTest#aTouchAtTheRightEdgeKeepsTheSongInSight)
- `e123b5b345` vert: P-49 a touch at the right edge of the strip keeps the song in sight, S-33-5 (P49RemixPageTest#aTouchAtTheRightEdgeKeepsTheSongInSight)
- `8b954de395` rouge: P-49 the refusal to delete a song goes with its reason, S-33-6 (P49BinTest#aRefusalGoesOnceItsReasonHasGone)
- `b9ca37b509` vert: P-49 the refusal to delete a song goes with its reason, S-33-6 (P49BinTest#aRefusalGoesOnceItsReasonHasGone)
- `f560e2467b` rouge: P-49 sliding up from the board's ruler moves the page, S-42-6 (P49BoardTest#slidingUpFromTheRulerMovesThePage)
- `18caf1bee0` vert: P-49 sliding up from the board's ruler moves the page, S-42-6 (P49BoardTest#slidingUpFromTheRulerMovesThePage)
- `7ffc5516a4` rouge: P-49 a track muted while the board is open says so at once, S-42-8 (P49BoardTest#aTrackMutedWhileTheBoardIsOpenSaysSo)
- `e25b10074c` vert: P-49 a track muted while the board is open says so at once, S-42-8 (P49BoardTest#aTrackMutedWhileTheBoardIsOpenSaysSo)
- `352ee7d81d` rouge: P-49 every action of the board's card stays in reach under a message, S-46-5 (P49BoardTest#everyActionIsReachableUnderAMessageInPro, #everyActionIsReachableUnderAMessageInProLargeText, #everyActionIsReachableUnderAMessageOnAShortPage, #everyActionIsReachableUnderAMessageOnAShortPageLargestText)
- `ff69788517` vert: P-49 every action of the board's card stays in reach under a message, S-46-5 (P49BoardTest#everyActionIsReachableUnderAMessageInPro, #everyActionIsReachableUnderAMessageInProLargeText, #everyActionIsReachableUnderAMessageOnAShortPage, #everyActionIsReachableUnderAMessageOnAShortPageLargestText)
- `37141c5039` rouge: P-49 a message longer than its room says it goes on, S-planche-2 (P49BoardTest#aMessageLongerThanItsRoomSaysItGoesOn)
- `abf14e1fb0` vert: P-49 a message longer than its room says it goes on, S-planche-2 (P49BoardTest#aMessageLongerThanItsRoomSaysItGoesOn)
- `2b912ccb41` rouge: P-49 a bar put back where it was is no undo step, S-46-4 (P49CutModelTest#aBarOfThePieceMovedThenPutBackIsNoUndoStep, #aBarOfAPassageLookedAtMovedThenPutBackLeavesTheTrackAlone)
- `28f2c80b56` vert: P-49 a bar put back where it was is no undo step, S-46-4 (P49CutModelTest#aBarOfThePieceMovedThenPutBackIsNoUndoStep, #aBarOfAPassageLookedAtMovedThenPutBackLeavesTheTrackAlone)
- `e203080cfa` rouge: P-49 the first piece of a very short song is on a beat and a piece too short to cut says so, S-09-6 (P49CutModelTest#theFirstPieceOfAVeryShortSongIsOnABeat, #aPieceTooShortToCutSaysSo)
- `f561c6225e` vert: P-49 the first piece of a very short song is on a beat and a piece too short to cut says so, S-09-6 (P49CutModelTest#theFirstPieceOfAVeryShortSongIsOnABeat, #aPieceTooShortToCutSaysSo)
- `5a22bfe58c` rouge: P-49 the piece heard alone is the one removed and the button names it, S-39-2 (P49RemoveHeardTest#thePieceHeardAloneGoesNotTheTickedOne, #theButtonSaysBeforehandWhichPieceGoes)
- `69a9a41157` vert: P-49 the piece heard alone is the one removed and the button names it, S-39-2 (P49RemoveHeardTest#thePieceHeardAloneGoesNotTheTickedOne, #theButtonSaysBeforehandWhichPieceGoes)
- `0bdab1977b` test: P-49 four defects already gone, each held by its test, S-coupe-3, S-28b-1, S-49-2, S-24-1
- `f788589fdb` rouge: P-49 the button naming the piece heard moves nothing on the page and is spoken in full, S-39-2 (P49RemoveHeardTest#listeningToAPieceMovesNothingOnThePage, #theButtonIsSpokenInFull)
- `466d31d47b` vert: P-49 the button naming the piece heard moves nothing on the page and is spoken in full, S-39-2 (P49RemoveHeardTest#listeningToAPieceMovesNothingOnThePage, #theButtonIsSpokenInFull)

Preuves des rouges : `docs/audits/ultra/rouges-constates/<sha du vert>/` (`rouge.txt` et le XML JUnit). Chaque rouge a été vu avant sa correction, sur le code de l'appli de son commit « rouge: ». Le test `aMeteredWifiIsSaidToBeOne` est entré avec la correction de S-33-3 : il n'a pas été vu rouge. Le saut de page pendant l'écoute (dernier couple rouge/vert) venait de ma première correction de S-39-2 ; vu sur les captures, corrigé.

## Ligne datée proposée pour S-39-2 (`docs/decisions/c18t-09.md`, sous la règle « Enlever »)
> - 2026-12-31 · **« Enlever » pendant l'écoute d'un bout seul** : c'est le bout écouté qui part, même si d'autres sont cochés ; les coches des autres restent. Tant que l'écoute dure, le bouton porte la corbeille et le nom de ce bout (« Bout 2 »), et le lecteur d'écran dit « Enlever le bout 2 ». Hors de l'écoute, la règle de C18T-09 reste entière : tous les bouts montrés cochés, sinon celui sous la ligne orange. Remplace, pour la seule écoute d'un bout, « retire tous les bouts montrés cochés, et aucun autre » et la ligne C18-remix-81 de `c18t-46.md` (« pendant l'écoute, « Enlever » retire d'abord un bout coché, sinon le bout entendu »). Retour arrière : `CutModel.remove(heard)`, `ToolRow` dans `CutScreen.kt`.

## Captures regardées en entier (jamais commitées)
Découpe sans écoute et pendant l'écoute (411 dp ; 360 dp à 130 % et 200 % ; appli en allemand, mais ce rendu de test est resté en français) ; planche avec un message, à quatre hauteurs de page, en Pro (411 dp), en page haute (411 × 640) et en page courte (360 × 480 à 200 %).
- Vu et corrigé : « Enlever le bout 2 » sur deux lignes dépassait ses voisins et faisait bouger la page.
- Vu, laissé (hors des 19 points) : découpe à 360 dp et 200 %, la grande courbe n'a presque plus de hauteur ; planche courte, le message posé en bas recouvre la puce « ↓ N autres » tant qu'on n'a pas défilé.
- Pas regardé en image : la fenêtre du modèle, la bande touchée, le refus de la corbeille et la phrase « Ce bout est trop court pour être coupé. » (tenus par leurs tests).

## À savoir
- S-coupe-2 : les bouts cochés gardent la règle d'aujourd'hui ; seul le bout posé par l'écran sur une piste seulement regardée est concerné.
- S-33-3, S-33-6, S-42-8 : l'écran relit l'état à intervalle (500, 500 et 200 ms), donc « aussitôt » veut dire moins d'une demi-seconde.
- S-39-2 : le bout écouté doit être joué seul ; pendant l'écoute de toute la chanson, « Enlever » suit l'ancienne règle.
- `CutScreen.kt` garde les cinq appels `AutoRow` demandés ; `CutWave.kt` n'est pas touché.
- Aucun ancien test changé par le lot ; au relais du paquet 56, le geste d'un test du lot a changé (section en fin de rapport).

- Laissés, vus par la relecture (tous mineurs, `p-49-relecture.md`) : si l'écoute finit juste avant l'appui, « Enlever » suit déjà l'ancienne règle (↶ le rattrape) ; les relectures à intervalle ne s'arrêtent sans doute pas en arrière-plan (non mesuré) ; une coupe demandée alors que la liste des chansons est encore vide serait perdue (déjà là avant le lot, non rejoué).

## Vérifications de fin
Sur `ba38e1f10` (même code) :
- `*P49*`, les anciens tests des écrans touchés et T1815* : 573 tests, 0 rouge, 1 sauté (`drive`, l'entrée d'un siège).
- `:project-model:test` en entier : vert. Le compte n'est pas gardé (la garde a réécrit les résultats).
- `scripts/bench/garde-transverse.sh` : vert, 48 classes, 757 tests.
- `scripts/bench/selftest.sh` : vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés ; le juge du chantier compte 1754 écarts (non comparés à la base).
- Le rouge hérité jersey_club:8 zh-CN n'a pas été cherché à part.
- Pré-vol : lancé après la relecture, son résultat est dans le message de fin.

## Relais du paquet 56
La branche a repris le paquet 56 et ses douze lots déjà entrés (dernière fusion `a4d78b364b`) ; T18-15 y est à sa tête relayée. Deux tests du lot sont alors devenus rouges : `P49CutAskTest#turnedInTheWorkshopTheCutComesBackWithItsTicks` et `#theTicksOfASongGoneAreNotPutOnAnother` (« some ticked, some not: [false, false, false] »). Cause : P-10 veut qu'un toucher sur la courbe ne coche plus rien (`06b4e61c65`, `P10CutTouchTest`), et ces deux tests cochaient par là. L'appli garde les deux comportements, aucun code d'appli n'est changé.

Seul le geste des tests change (`800faecd68`) : ils cochent par le numéro du bout. Une coche posée ainsi est gardée par le projet ; pour que le premier test morde encore sur ce que seule la page sait, il coupe ensuite le bout en deux à la tête de lecture : les deux moitiés sont cochées et le projet n'en garde aucune (vérifié par une assertion neuve).

Joué sur `800faecd68` :
- appli, `P49CutAskTest`, `P49RemoveHeardTest`, `P49CutModelTest`, `CutZoomGestureTest`, `P10SlantTest`, `P10CutTouchTest`, `T1811CutTest` : 62 tests, 0 rouge, 0 sauté ;
- sur cette même tête fusionnée avec P-14 : toutes les classes `P49*`, dans les 279 tests du relais de P-14, 0 rouge ;
- deux sabotages de la correction (`RemixScreen.kt`, coches perdues ; coches posées sur une autre chanson) sont en file ; leur résultat est écrit dans `docs/lots/PAQUET-56.md`.
