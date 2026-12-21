# REP-PLANCHE : le tableau du Remix et l'import (rapport)

Fiche : `docs/lots/REP-PLANCHE.md`. Branche : `eq/rep-planche`. Rien n'est « corrigé » : tout ce qui suit est « tenté » ou « déjà fait », à constater par un testeur neuf.

## Défauts

- **T12-51** (grave), tenté : la réponse de la planche est fixe, sous la partie qui défile, avec « Voir » vers le Live. Rouge 7ff5c396, vert 2f69887a ; puis, après une première relecture neuve, les boutons entiers à 200 % : rouge fee67563, vert f6f58c33.
- **T12-57** (gêne), tenté : même carte pour « → Piste », « Voir » mène au morceau. Mêmes commits.
- **L-R6** (gêne, doute), déjà fait : appli entière, une chanson séparée dans un nouveau projet, trois allers-retours Simple ↔ Pro, puis `remix_open_board` en Simple ouvre les quatre pistes (`RepPlancheStemsTest`, vert d'emblée pour les deux sortes de projet). Limite : aucun moteur natif dans un test JVM, donc les courbes de la chanson sont posées une fois par le test, avant les allers-retours ; leur lecture sur le téléphone n'est pas prouvée ici.
- **T12-86** (détail), tenté : en Simple, « À jouer dans Rythme. » (« Ritmo » en espagnol) ; même chose pour « vide un pad dans Rythme » ; « Diğer › Bloklar » en turc. Rouge 7d0a72a5, vert 2b12abab. Reste hors de la fiche : `settings/GuideDialog.kt:82` écrit « Sons › Batterie » sans regarder le mode (texte dans `nav.json`).
- **T15-R5** (détail), bloqué : la phrase qui nomme les sons de réserve remplacés change des messages fixés mot pour mot par `StemBoardRouterTest.kt` (chop, bouts envoyés aux pads) et `StemBoardVmTest.kt:150`, hors de la fiche. À donner avec ces deux fichiers : les noms se lisent par `padName(p, lane)` avant `host.putOnPads`.
- **DIALOG-51** (détail), tenté : plus de choix du tempo, ni de phrase qui l'annonce, quand les deux tempos s'écrivent pareil. Rouge 7d0a72a5, vert 2b12abab.
- **T15-R13** (détail, doute), déjà fait : une piste prend le nom de son propre stem, même après une « Voix » (`aStretchOnATrackTakesItsOwnStemsName`). Piste pour la suite : l'écran de découpe se rouvre sur la dernière piste choisie (`CutScreen.kt`, `CutVisits`, hors de la fiche), ce qui peut expliquer le « Voix » vu par le siège.
- **REV-L1074** (détail, doute), déjà fait : « Choisir le pad » est sur la planche et demande même s'il reste des pads libres.

À savoir : planche courte (Mode Pro, Guide ouvert) : la réponse cache la planche jusqu'à « OK » ; à 200 %, il ne reste qu'une ligne visible du message, le reste défile dedans.

La feuille d'import n'a pas été regardée sur une capture (les captures du dialogue sortent vides dans le test) : sa présence et son absence sont prouvées par les tests seulement.

À savoir aussi : après « Choisir le pad » sur un pad de batterie, le message n'a pas de « Voir » (la planche n'a pas de chemin vers l'onglet des pads ; il viendrait d'`AppRoot.kt`).

corrige: T12-51 | gravité: grave | rejeu impossible : aucun rejeu du banc n'envoie un bout de chanson depuis la planche ; gardé par RepPlancheBoardTest et BoardAnswerInSightTest

## Tests et chemins

tests: *RepPlanche* *BoardAnswerInSightTest *BusyPadAsksTest *StemBoardScreenTest *BoardActionsVisibleTest *TrackSendSaysWhereTest *CutSurvivesModeSwitchTest *RemixHomeOnNewVisitTest *F53ImportNotesTest *RemixSongEverywhereTest *StemBoardRouterTest *StemBoardVmTest *F53bBoardLanesTest

chemin: Remix, planche, « → Pad », puis « Voir » | test: RepPlancheBoardTest#aPadInPro
chemin: Remix, planche en Simple, grand texte, « → Pad » | test: RepPlancheBoardTest#aPadInSimpleLargeText
chemin: Remix, planche, « → Piste », puis « Voir » | test: RepPlancheBoardTest#aTrackInPro
chemin: Remix, planche courte, texte à 200 % | test: RepPlancheBoardTest#aTrackInProLargestText
chemin: Remix, planche, écoute ratée après « → Pad » | test: RepPlancheRouterTest#aPassageThatCannotBeReadOffersNoWayToTheLive
chemin: Remix, planche téléphone couché | test: RepPlancheBoardTest#aTrackLyingDown
chemin: Remix en Simple après Simple ↔ Pro, « Ouvrir » la planche | test: RepPlancheStemsTest#simpleProSimpleStillShowsTheStems
chemin: Remix, planche en Simple, « Découper la voix en phrases » | test: RepPlancheRouterTest#theWayToThePadsIsTheOneOfTheModeSimple
chemin: Remix, planche en Simple, aucun pad libre | test: RepPlancheRouterTest#noPadFreeSaysTheTabOfTheModeSimpleToo
chemin: Import d'une chanson, même tempo | test: RepPlancheImportTest#theSameTempoAsksNothing
chemin: Import d'une chanson, autre tempo | test: RepPlancheImportTest#anotherTempoStillAsks

fichiers: app/src/main/java/com/pocketstudio/app/remix/StemBoardScreen.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt, app/src/main/java/com/pocketstudio/app/remix/RemixFromHome.kt, app/src/main/java/com/pocketstudio/app/remix/SongImportSheet.kt, project-model/src/main/kotlin/com/pocketstudio/model/RemixVoice.kt, project-model/src/main/resources/i18n/tr/padlive.json, project-model/src/main/resources/i18n/*/rep_planche.json, app/src/test/java/com/pocketstudio/app/remix/RepPlanche*Test.kt, app/src/test/java/com/pocketstudio/app/remix/BoardAnswerInSightTest.kt, app/src/test/java/com/pocketstudio/app/remix/TrackSendSaysWhereTest.kt
