# Rapport du lot C18T-39 (correcteur, 2026-12-23)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/c18t-39`, partie de `eq/c18t-19` `551bce71`, avec `eq/c18t-14` `b70069a1`, `eq/c18t-09` `33e93bf2` et la tête d'intégration `f63bece5`.
Rouge : `406bec4e` (28 tests, 21 rouges). Vert : `2f0a2c4c`.
Puis, après trois relectures : rouges `5853e1b7`, `aaef8d9f`, vert `0f83e4a8` ; rouge `96e640c6`, vert `e076a42c` ; rouge `72984e75`, vert `755eace3`. Quatrième relecture : 0 bloquant, 0 grave.
Verts dès leur écriture (gardes, pas des preuves de correction) : `C18t39PieceHeardTest#attacksAfterMyOwnZoomCutThePartShownAndSaySo`, `C18t39ToolNamesTest#theToolsOfOnePieceAreWhole_german` et `_frenchLargeText`.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| C18-remix-179 | gêne | tenté | C18t39LookTest#aPartOnlyLookedAtPutsNothingInTheWorkshop, C18t39LookTest#aPartOnlyLookedAtPutsNothingInTheWorkshopOnComingBack, C18t39LookTest#aSongOnlyLookedAtPutsNothingInTheWorkshopOnComingBack, C18t39LookTest#undoingAnotherPartPutsNothingOfTheOneLookedAtInTheWorkshop |
| C18-remix-09 | gêne | tenté | C18t39HurriedCutsTest#theLastAutoCutAskedIsTheOneKept, C18t39HurriedCutsTest#onePieceAskedLastDropsTheAttacksStillSought |
| C18-remix-82 | gêne | tenté | C18t39PieceHeardTest#attacksRightAfterOpeningCutTheWholeSongOrSayWhichPart, C18t39PieceHeardTest#attacksAfterMyOwnZoomCutThePartShownAndSaySo |
| C18-remix-178 | gêne | tenté | C18t39LineHeardTest#cutHereCutsAtTheLineJustPlaced, C18t39LineHeardTest#endHereTakesTheLineJustPlacedWhileThePieceIsHeard |
| C18-remix-81 | gêne | tenté | C18t39PieceHeardTest#removeTakesThePieceHeard, C18t39PieceHeardTest#loopTakesThePieceHeard |
| C18-remix-62 | gêne | tenté | C18t39UpdateKeptTest#theUpdateIsStillOfferedAfterLeavingTheCut, C18t39UpdateStemTest#theUpdateIsStillOfferedAfterALookAtTheDrums, C18t39UpdateKeptTest#theUpdateIsStillOfferedByAScreenOpenedAnew, C18t39UpdateKeptTest#theUpdateIsOfferedAgainOnceItIsUndone |
| C18-remix-24 | gêne | tenté | C18t39UpdateRefusedTest#anUpdateRefusedCanBeAskedAgain, C18t39UpdateKeptTest#anUpdateRefusedAfterAnUndoneOneIsStillOfferedOnComingBack, C18t39UpdateKeptTest#aSendUnderWayIsNotTakenForTheUpdate |
| C18-remix-10 | gêne | tenté | C18t39HurriedCutsTest#aCutMadeByHandWhileTheFirstCutsAreSoughtStays, C18t39HurriedCutsTest#aLoopMadeWhileThePiecesAreSoughtStays |
| V1-099 | gêne | tenté | C18t39MessagesTest#aMessageMovesNothingOnATallScreen, C18t39MessagesTest#aMessageMovesNothingOnAShortScreen, C18t39MessagesTest#aMessageMovesNothingAroundOnePiece, C18t39MessagesTest#aMessageMovesNothingInLargeText, C18t39MessagesTest#aMessageCoversNoToolOverThePiecesInTheLargestText, C18t39MessagesTest#aMessageCoversNoToolOverThePiecesInLargeText, C18t39MessagesTest#aMessageCoversNoToolAroundOnePieceInTheLargestText, C18t39MessagesTest#aLongMessageSlidIsStillThere |
| V1-031 | gêne | tenté | C18t39MessagesTest#undoStillTakesBackTheLastCutAfterAnotherTab, C18t39LookTest#undoStillTakesBackTheLastCutWhenAnotherPartWasLookedAt, C18t39LookTest#undoGoesBackOnItsOwnPartWhileThePassageFollowsOnAnother |
| C18-langues-05 | gêne | tenté ; moitié française à 130 % : déjà fait (C18t39ToolNamesTest#theCuttingToolsAreWhole_frenchLargeText, vert dès le rouge) | C18t39ToolNamesTest#theCuttingToolsAreWhole_german, C18t39ToolNamesTest#theToolsOfOnePieceAreWhole_german, C18t39ToolNamesTest#theToolsOfOnePieceAreWhole_frenchLargeText |
| C18-remix-108 | détail | tenté | C18t39PhraseGridTest#aPhraseFoundAfterThreeMinutesIsStillWhole |
| C18-remix-67 | détail | tenté | C18t39PhraseGridTest#undoingACutGivesBackItsNameInTheMenu, C18t39CutNameTest#theMenuNamesTheCutOfTheStemShown |
| V1-204 | détail | tenté | C18t39MessagesTest#theBannerAndTheTitleSayTheSameNumber |
| V1-248 | détail | non pris | voir plus bas |

tests: --tests '*C18t39*' --tests '*.remix.Cut*' --tests '*.remix.RetouchAsks*' --tests '*.remix.StemBoard*' --tests '*.remix.RepPlanche*' --tests '*.remix.TrackSend*' --tests '*.remix.C18t03*' --tests '*.remix.C18t14*' --tests '*C18t09Cut*' --tests '*F51Cut*'

fichiers: app/src/main/java/com/pocketstudio/app/remix/CutModel.kt, app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt, app/src/main/java/com/pocketstudio/app/remix/PadPick.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt, app/src/test/java/com/pocketstudio/app/audit/C18t39ToolNamesTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t39CutNameTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t39HurriedCutsTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t39LineHeardTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t39LookTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t39MessagesTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t39PhraseGridTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t39PieceHeardTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t39UpdateKeptTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t39UpdateRefusedTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t39UpdateStemTest.kt, app/src/test/java/com/pocketstudio/app/remix/CutCurrentMessageScrollTest.kt, app/src/test/java/com/pocketstudio/app/remix/CutSaysShelvedTest.kt, app/src/test/java/com/pocketstudio/app/remix/RetouchAsksTest.kt, docs/decisions/c18t-39.md, project-model/src/main/resources/i18n/ar/c18t_39.json, project-model/src/main/resources/i18n/de/c18t_39.json, project-model/src/main/resources/i18n/en/c18t_39.json, project-model/src/main/resources/i18n/es/c18t_39.json, project-model/src/main/resources/i18n/hi/c18t_39.json, project-model/src/main/resources/i18n/id/c18t_39.json, project-model/src/main/resources/i18n/it/c18t_39.json, project-model/src/main/resources/i18n/ja/c18t_39.json, project-model/src/main/resources/i18n/ko/c18t_39.json, project-model/src/main/resources/i18n/nl/c18t_39.json, project-model/src/main/resources/i18n/pl/c18t_39.json, project-model/src/main/resources/i18n/pt-BR/c18t_39.json, project-model/src/main/resources/i18n/tr/c18t_39.json, project-model/src/main/resources/i18n/zh-CN/c18t_39.json, docs/audits/ultra/c18t-39-rapport.md, docs/audits/ultra/c18t-39-relecture.md

chemin: Remix, écran de coupe, autre piste regardée | test: C18t39LookTest#aPartOnlyLookedAtPutsNothingInTheWorkshop
chemin: Remix, écran de coupe, retour après avoir regardé une piste | test: C18t39LookTest#aPartOnlyLookedAtPutsNothingInTheWorkshopOnComingBack
chemin: Remix, écran de coupe, retour après avoir regardé une chanson | test: C18t39LookTest#aSongOnlyLookedAtPutsNothingInTheWorkshopOnComingBack
chemin: Remix, écran de coupe, ↶ depuis une autre piste regardée | test: C18t39LookTest#undoingAnotherPartPutsNothingOfTheOneLookedAtInTheWorkshop
chemin: Remix, écran de coupe, deux découpes demandées de suite | test: C18t39HurriedCutsTest#theLastAutoCutAskedIsTheOneKept
chemin: Remix, écran de coupe, « Attaques » puis « Un bout » | test: C18t39HurriedCutsTest#onePieceAskedLastDropsTheAttacksStillSought
chemin: Remix, écran de coupe, « Attaques » dès l'arrivée | test: C18t39PieceHeardTest#attacksRightAfterOpeningCutTheWholeSongOrSayWhichPart
chemin: Remix, écran de coupe, « Attaques » après un zoom à deux doigts | test: C18t39PieceHeardTest#attacksAfterMyOwnZoomCutThePartShownAndSaySo
chemin: Remix, écran de coupe, « Couper ici » à la ligne posée pendant l'écoute | test: C18t39LineHeardTest#cutHereCutsAtTheLineJustPlaced
chemin: Remix, écran de coupe, « Un bout », « Fin ici » pendant l'écoute | test: C18t39LineHeardTest#endHereTakesTheLineJustPlacedWhileThePieceIsHeard
chemin: Remix, écran de coupe, « Enlever » pendant l'écoute | test: C18t39PieceHeardTest#removeTakesThePieceHeard
chemin: Remix, écran de coupe, « Boucle » pendant l'écoute | test: C18t39PieceHeardTest#loopTakesThePieceHeard
chemin: Remix, écran de coupe, « Mettre à jour aussi » après être sorti | test: C18t39UpdateKeptTest#theUpdateIsStillOfferedAfterLeavingTheCut
chemin: Remix, écran de coupe, « Mettre à jour aussi » après une autre piste | test: C18t39UpdateStemTest#theUpdateIsStillOfferedAfterALookAtTheDrums
chemin: Remix, écran de coupe rouvert à neuf, « Mettre à jour aussi » | test: C18t39UpdateKeptTest#theUpdateIsStillOfferedByAScreenOpenedAnew
chemin: Remix, écran de coupe, « Mettre à jour aussi » après « Annuler » | test: C18t39UpdateKeptTest#theUpdateIsOfferedAgainOnceItIsUndone
chemin: Remix, écran de coupe, mise à jour refusée | test: C18t39UpdateRefusedTest#anUpdateRefusedCanBeAskedAgain
chemin: Remix, écran de coupe, mise à jour refusée après une annulée | test: C18t39UpdateKeptTest#anUpdateRefusedAfterAnUndoneOneIsStillOfferedOnComingBack
chemin: Remix, écran de coupe, « Mettre à jour aussi » pendant un envoi | test: C18t39UpdateKeptTest#aSendUnderWayIsNotTakenForTheUpdate
chemin: Remix, écran de coupe, coupe faite pendant la recherche | test: C18t39HurriedCutsTest#aCutMadeByHandWhileTheFirstCutsAreSoughtStays
chemin: Remix, écran de coupe, « Boucle » pendant la recherche | test: C18t39HurriedCutsTest#aLoopMadeWhileThePiecesAreSoughtStays
chemin: Remix, écran de coupe, message, grand écran | test: C18t39MessagesTest#aMessageMovesNothingOnATallScreen
chemin: Remix, écran de coupe, message, écran court | test: C18t39MessagesTest#aMessageMovesNothingOnAShortScreen
chemin: Remix, écran de coupe, « Un bout », message | test: C18t39MessagesTest#aMessageMovesNothingAroundOnePiece
chemin: Remix, écran de coupe, message en gros texte | test: C18t39MessagesTest#aMessageMovesNothingInLargeText
chemin: Remix, écran de coupe, message à 200 % | test: C18t39MessagesTest#aMessageCoversNoToolOverThePiecesInTheLargestText
chemin: Remix, écran de coupe, message à 130 % | test: C18t39MessagesTest#aMessageCoversNoToolOverThePiecesInLargeText
chemin: Remix, écran de coupe, « Un bout », message à 200 % | test: C18t39MessagesTest#aMessageCoversNoToolAroundOnePieceInTheLargestText
chemin: Remix, écran de coupe, long message qu'on fait glisser | test: C18t39MessagesTest#aLongMessageSlidIsStillThere
chemin: Remix, écran de coupe, ↶ après un autre onglet | test: C18t39MessagesTest#undoStillTakesBackTheLastCutAfterAnotherTab
chemin: Remix, écran de coupe, ↶ après une autre piste regardée | test: C18t39LookTest#undoStillTakesBackTheLastCutWhenAnotherPartWasLookedAt
chemin: Remix, écran de coupe, ↶ sur sa propre piste | test: C18t39LookTest#undoGoesBackOnItsOwnPartWhileThePassageFollowsOnAnother
chemin: Remix, écran de coupe, outils en allemand à 360 dp | test: C18t39ToolNamesTest#theCuttingToolsAreWhole_german
chemin: Remix, écran de coupe, « Un bout » en allemand à 360 dp | test: C18t39ToolNamesTest#theToolsOfOnePieceAreWhole_german
chemin: Remix, écran de coupe, « Un bout » en français à 130 % | test: C18t39ToolNamesTest#theToolsOfOnePieceAreWhole_frenchLargeText
chemin: Remix, écran de coupe, « Phrases » en fin de chanson | test: C18t39PhraseGridTest#aPhraseFoundAfterThreeMinutesIsStillWhole
chemin: Remix, écran de coupe, menu « Coupes : » après ↶ | test: C18t39PhraseGridTest#undoingACutGivesBackItsNameInTheMenu
chemin: Remix, écran de coupe, menu « Coupes : » sur une autre piste | test: C18t39CutNameTest#theMenuNamesTheCutOfTheStemShown
chemin: Remix, écran de coupe, « N bouts rangés » et titre | test: C18t39MessagesTest#theBannerAndTheTitleSayTheSameNumber

corrige: C18-remix-179 | gravité: moyen
corrige: C18-remix-09 | gravité: moyen
corrige: C18-remix-82 | gravité: moyen
corrige: C18-remix-178 | gravité: moyen
corrige: C18-remix-81 | gravité: moyen
corrige: C18-remix-62 | gravité: moyen
corrige: C18-remix-24 | gravité: moyen
corrige: C18-remix-10 | gravité: moyen
corrige: V1-099 | gravité: moyen
corrige: V1-031 | gravité: moyen
corrige: C18-langues-05 | gravité: moyen
corrige: C18-remix-108 | gravité: mineur
corrige: C18-remix-67 | gravité: mineur
corrige: V1-204 | gravité: mineur

## Anciens tests qui exigeaient le défaut
- `CutCurrentMessageScrollTest#aNewMessageStillBringsTheColumnDown` devient `aNewMessageIsReadWithoutMovingTheColumn`, et sa recherche de la colonne écarte `cut_message`, qui défile maintenant lui-même : « Un message s'affiche en bas : la rangée des coupes et ↶ restent exactement à la même place. » (V1-099)
- `CutSaysShelvedTest#aCutSaysWhereThePiecesAreAndSeeOpensTheWorkshop` attend le nombre du titre : « Je range des bouts : le message et le titre annoncent le même nombre. » (V1-204)
- `RetouchAsksTest#aPieceThatServesElsewhereSaysSoAndUpdatesItsPadsOnAsk` attend l'arrivée du son : « Si la mise à jour est refusée, le bouton reste et je peux le retoucher. » (C18-remix-24)
- **Reste rouge, hors de ma liste, non modifié** : `CutLocalNoteScrollTest#theOldMessageBackUnderTheNoteDoesNotPullTheColumnDown`. Il cherche « le » seul élément qui défile, or le message défile aussi désormais ; et il exige, pour la note de l'écran, le même défilement que V1-099 supprime (« the note did not bring the column down to it »). Remplacement proposé : à cette ligne, attendre `scrolled() == 0f` avec `cut_message` affiché, et écarter `cut_message` de la recherche de la colonne, comme dans `CutCurrentMessageScrollTest`. À faire avant l'entrée du paquet, sinon il est rouge en CI.

## V1-248, non pris
Phrase demandée : « Je touche « Sur un pad » : l'appli me laisse choisir le pad. » `CutSpanJourneyTest` (l. 185-192), `CutStaleMessageTest` et `CutLeftThumbD2Test`, hors de la liste, exigent l'envoi direct sur le premier pad libre. `docs/DECISIONS.md` (2026-10-28) et `docs/decisions/rep-planche.md` (REV-L1074, le choix existe sur la planche) le veulent aussi. Il faut une décision. `RepPlancheRouterTest` n'est pas touché.

## Contrôles
Tests joués sur le code final (`755eace3` ; seuls des textes ont changé ensuite).
- Passage large (`*C18t39*`, `*remix*`, `*F51Cut*`, `*C18t09*`, `*C18t14*`, `*HelpCoverage*`, `*SameSendWords*`, `*AccessibilityScan*`, `*CaptureMatrix*`, `*BenchShortSeat*`) : 1456 cas, 282 sautés, 1 rouge (`CutLocalNoteScrollTest`, ci-dessus). Les classes `CaptureMatrix*` : 470 cas joués, verts.
- `:project-model:test` en entier : 1711 cas, 1 sauté, 1 rouge hérité.
- `scripts/bench/garde-transverse.sh` : 48 classes, 754 tests, 2 rouges hérités.
- `scripts/bench/selftest.sh` : vert (391 verts, 0 rouge, 0 en quarantaine, 168 sautés).
- Captures regardées en entier (non commitées), prises avant les deux derniers verts (`e076a42c`, `755eace3`) et non refaites depuis : « Un bout » et « Phrases » à 400 dp, « Un bout » à 200 % sur 430 dp de haut, allemand et français 130 % à 360 dp, couché 800 × 360. Aucun bouton caché par le message.

## Ce qui n'est pas vert
- `CutLocalNoteScrollTest#theOldMessageBackUnderTheNoteDoesNotPullTheColumnDown` : rouge à cause de ce lot, hors de ma liste (voir plus haut).
- Rouges hérités, non réparés : `I18nCatalogTest#noTranslationIsLeftUnused` (7 clés orphelines de `home.json`, `record.json`, `ultra1_export.json`, aucune de ce lot) ; `Tour8KeyboardBigFontTest#phone360At200`.
- Le message s'affiche au-dessus de la courbe, pas en bas : en bas il cachait les puces de piste. À 200 % sur un écran court, il couvre le haut de la courbe et défile ; si la courbe est hors de vue, il peut couvrir un outil jusqu'au toucher suivant.
- C18-remix-81 : « Enlever » prend le bout entendu si aucun n'est coché ; un bout coché (toucher la courbe le coche) part en premier, règle de `docs/decisions/c18t-09.md`. Deux phrases se contredisent : à trancher par le chef.
- C18-remix-62 : si la mise à jour arrive écran quitté puis qu'un autre envoi suit, elle reste proposée alors que le pad est à jour (la refaire ne perd rien). Après « Annuler » écran resté ouvert, elle ne revient qu'au prochain affichage de la coupe.
- C18-remix-62 : après « Sur un pad » d'un bout retouché, l'offre disparaît alors que l'ancien pad garde l'ancien son (règle d'avant le lot).
- C18-remix-82 : si la coupe s'arrête aussi à la limite de bouts, seul « Coupé jusqu'à… » s'affiche.
- « Attaques » demandé, puis autre piste avant la fin : le résultat est jeté sans un mot (en partie antérieur).
- C18-remix-179 : les premières coupes d'une piste jamais touchée sont cherchées de nouveau à chaque visite.
- C18-remix-62, V1-031 : les bornes des pads et le passé de ↶ se perdent si Android ferme l'appli.
- « Hier schneiden » et « Entfernen » sont entiers à 360 dp, mais touchent presque les bords de leur bouton.
- Rien vu sur un téléphone ; traductions non relues par un natif.
