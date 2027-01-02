# P-48 : rapport (Remix : la découpe et l'envoi sur les pads)

Branche `eq/p-48`, base `7532a51fc00bac5adec343ef11dfbbf95f9881fd` (REP-GEL), intégration `98ec2f9c8f2e1c2ce7b73f4b4808287ba5f703b7` fusionnée en `bf1869b8b8`.
État : 18 points ; 17 tentés ; 1 déjà fait (S-t1803-1) ; 0 non pris.

tests: P48CutScreenTest, P48RemixPageTest, P48RouterTest, P48SongPlaceTest, P48UpdateTest
fichiers: app/src/main/java/com/pocketstudio/app/remix/CutModel.kt, app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt, app/src/main/java/com/pocketstudio/app/remix/PadPick.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt, app/src/test/java/com/pocketstudio/app/CountWordsTest.kt, app/src/test/java/com/pocketstudio/app/remix/P14BoardTest.kt, app/src/test/java/com/pocketstudio/app/remix/P48CutScreenTest.kt, app/src/test/java/com/pocketstudio/app/remix/P48RouterTest.kt, app/src/test/java/com/pocketstudio/app/remix/P48SongPlaceTest.kt, app/src/test/java/com/pocketstudio/app/remix/P48UpdateTest.kt, app/src/test/java/com/pocketstudio/app/remix/RepPlancheRouterTest.kt, app/src/test/java/com/pocketstudio/app/remix/RetouchAsksTest.kt, app/src/test/java/com/pocketstudio/app/remix/StemBoardRouterTest.kt, app/src/test/java/com/pocketstudio/app/remix/StemBoardVmTest.kt, app/src/test/java/com/pocketstudio/app/ui/P48RemixPageTest.kt, project-model/src/main/resources/i18n/ar/c18t_42.json, project-model/src/main/resources/i18n/ar/p_14.json, project-model/src/main/resources/i18n/ar/p_48.json, project-model/src/main/resources/i18n/ar/remixc.json, project-model/src/main/resources/i18n/de/c18t_42.json, project-model/src/main/resources/i18n/de/p_14.json, project-model/src/main/resources/i18n/de/p_48.json, project-model/src/main/resources/i18n/de/remixc.json, project-model/src/main/resources/i18n/en/c18t_42.json, project-model/src/main/resources/i18n/en/p_14.json, project-model/src/main/resources/i18n/en/p_48.json, project-model/src/main/resources/i18n/en/remixc.json, project-model/src/main/resources/i18n/es/c18t_42.json, project-model/src/main/resources/i18n/es/p_14.json, project-model/src/main/resources/i18n/es/p_48.json, project-model/src/main/resources/i18n/es/remixc.json, project-model/src/main/resources/i18n/hi/c18t_42.json, project-model/src/main/resources/i18n/hi/p_14.json, project-model/src/main/resources/i18n/hi/p_48.json, project-model/src/main/resources/i18n/hi/remixc.json, project-model/src/main/resources/i18n/id/c18t_42.json, project-model/src/main/resources/i18n/id/p_14.json, project-model/src/main/resources/i18n/id/p_48.json, project-model/src/main/resources/i18n/id/remixc.json, project-model/src/main/resources/i18n/it/c18t_42.json, project-model/src/main/resources/i18n/it/p_14.json, project-model/src/main/resources/i18n/it/p_48.json, project-model/src/main/resources/i18n/it/remixc.json, project-model/src/main/resources/i18n/ja/c18t_42.json, project-model/src/main/resources/i18n/ja/p_14.json, project-model/src/main/resources/i18n/ja/p_48.json, project-model/src/main/resources/i18n/ja/remixc.json, project-model/src/main/resources/i18n/ko/c18t_42.json, project-model/src/main/resources/i18n/ko/p_14.json, project-model/src/main/resources/i18n/ko/p_48.json, project-model/src/main/resources/i18n/ko/remixc.json, project-model/src/main/resources/i18n/nl/c18t_42.json, project-model/src/main/resources/i18n/nl/p_14.json, project-model/src/main/resources/i18n/nl/p_48.json, project-model/src/main/resources/i18n/nl/remixc.json, project-model/src/main/resources/i18n/pl/c18t_42.json, project-model/src/main/resources/i18n/pl/p_14.json, project-model/src/main/resources/i18n/pl/p_48.json, project-model/src/main/resources/i18n/pl/remixc.json, project-model/src/main/resources/i18n/pt-BR/c18t_42.json, project-model/src/main/resources/i18n/pt-BR/p_14.json, project-model/src/main/resources/i18n/pt-BR/p_48.json, project-model/src/main/resources/i18n/pt-BR/remixc.json, project-model/src/main/resources/i18n/tr/c18t_42.json, project-model/src/main/resources/i18n/tr/p_14.json, project-model/src/main/resources/i18n/tr/p_48.json, project-model/src/main/resources/i18n/tr/remixc.json, project-model/src/main/resources/i18n/zh-CN/c18t_42.json, project-model/src/main/resources/i18n/zh-CN/p_14.json, project-model/src/main/resources/i18n/zh-CN/p_48.json, project-model/src/main/resources/i18n/zh-CN/remixc.json, project-model/src/test/kotlin/com/pocketstudio/model/i18n/L34WordsTest.kt

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| S-39-3 | Je mets un pad à jour puis je quitte l'écran : au retour, l'appli ne me propose pas de le refaire. | tenté |
| S-39-4 | Je pose un bout retouché sur un autre pad : l'offre de mettre à jour l'ancien pad reste. | tenté |
| S-42-2 | Je change de morceau, ou seulement les fondus d'un bout : « déjà sur le pad » reste juste. | tenté |
| S-42-5 | J'envoie plusieurs bouts dont un muet : il n'est pas marqué « Morceau ». | tenté |
| S-49-3 | L'appli se ferme pendant une pose : à la réouverture, elle me dit que le son n'est pas posé. | tenté |
| S-t17remix-2 | J'envoie des bouts sur les pads : l'appli nomme les sons qu'ils remplacent. | tenté |
| S-t17remix-4 | Un passage envoyé depuis une piste que je regarde se pose sous un nom que je reconnais. | tenté |
| S-46-2 | Le même bout est sur deux pads et je retire le dernier : l'appli me dit encore qu'il est sur le premier. | tenté |
| S-n6-5 | « Là où joue le morceau » pose le bout là où il joue quand je touche, et la question dit « les poser » quand j'en ai coché plusieurs. | tenté |
| S-42-9 | Les phrases qui comptent des bouts ou des briques s'accordent au singulier et au pluriel dans toutes les langues. | tenté |
| S-t1803-2 | « Garde l'ancien » s'en va dès que j'ai remis le bout dans le Live, et se dit encore après un redémarrage. | tenté ; la première moitié était déjà faite, preuve : `P48UpdateTest#theOldSoundIsNoLongerSaidOnceThePieceIsInTheLiveAgain` |
| S-39-5 | Je zoome et la coupe s'arrête à la limite : l'appli me dit les deux choses. | tenté |
| S-39-6 | Je demande « Attaques » puis je change de piste : le résultat m'attend sur la première, ou l'appli me dit qu'elle s'arrête. | tenté |
| S-39-7 | Je reviens sur une piste jamais touchée : ses premières coupes sont là tout de suite. | tenté |
| S-46-1 | Je touche « Boucle » puis ↶ : le son s'arrête de tourner aussi. | tenté |
| S-t1803-1 | Découpe, téléphone couché : les boutons d'envoi sont visibles sans défiler. | déjà fait, preuve : `P48CutScreenTest#lyingDownTheSendButtonsAreInSight`, vert d'emblée |
| S-39-8 | Android ferme l'appli : à mon retour, les pads savent encore leurs bornes et ↶ marche. | tenté (↷ et les pas au-delà de dix ne reviennent pas) |
| S-09-4 | Je coupe en mesures une chanson de plus de 64 mesures : mes anciens bouts placés après l'arrêt restent, ou l'appli me le dit. | tenté |

corrige: S-39-3 | gravité: mineur
corrige: S-39-4 | gravité: mineur
corrige: S-42-2 | gravité: mineur
corrige: S-42-5 | gravité: mineur
corrige: S-49-3 | gravité: mineur
corrige: S-t17remix-2 | gravité: mineur
corrige: S-t17remix-4 | gravité: mineur
corrige: S-46-2 | gravité: mineur
corrige: S-n6-5 | gravité: mineur
corrige: S-42-9 | gravité: mineur
corrige: S-t1803-2 | gravité: mineur
corrige: S-39-5 | gravité: mineur
corrige: S-39-6 | gravité: mineur
corrige: S-39-7 | gravité: mineur
corrige: S-46-1 | gravité: mineur
corrige: S-39-8 | gravité: mineur
corrige: S-09-4 | gravité: mineur

## Chemins
chemin: Découpe, pad mis à jour puis écran quitté | test: P48UpdateTest#anUpdateThatArrivesWhileAwayIsNotOfferedAgain
chemin: Découpe, bout retouché posé sur un autre pad | test: P48UpdateTest#aRetouchedPiecePutOnAnotherPadLeavesTheOldOneToUpdate
chemin: Planche, même pad dans un autre morceau | test: P48RouterTest#theSamePadOfAnotherSongDoesNotHideThisOne
chemin: Planche, plusieurs bouts dont un muet | test: P48RouterTest#aSilentPieceAmongOthersIsNotMarkedInTheSong
chemin: Découpe, appli fermée pendant un envoi | test: P48UpdateTest#aSendCutShortByTheAppClosingIsSaidOnOpeningAgain
chemin: Atelier, envoi coupé sans ouvrir la découpe | test: P48RemixPageTest#aSendFromTheWorkshopLeavesItsMarkUntilItLands
chemin: Page Remix rouverte après un envoi coupé | test: P48RemixPageTest#theRemixPageSaysTheSendCutShort
chemin: Planche, bouts envoyés sur les pads de la batterie | test: P48RouterTest#theSoundsReplacedOnThePadsAreNamed
chemin: Planche, passage d'une piste regardée | test: P48RouterTest#aPassageOfATrackOnlyLookedAtLandsUnderItsWorkshopName
chemin: Planche, même bout sur deux pads puis ↶ | test: P48RouterTest#aPieceTakenOffItsLastPadIsStillSaidOnTheFirst
chemin: Question « Où le poser ? » | test: P48SongPlaceTest#whereTheSongPlaysIsReadAtTheTouch
chemin: Planche, messages qui comptent des bouts | test: P48RouterTest#theCountedPiecesAgreeInEveryLanguage
chemin: Découpe, « garde l'ancien » après une fermeture | test: P48UpdateTest#theOldSoundIsStillSaidOnceTheAppWasClosed
chemin: Découpe, coupe zoomée arrêtée à la limite | test: P48CutScreenTest#aZoomedCutThatStopsAtTheLimitSaysBoth
chemin: Découpe, « Attaques » puis autre piste | test: P48CutScreenTest#attacksAskedWaitOnTheirStem
chemin: Découpe, retour sur une piste jamais touchée | test: P48CutScreenTest#theFirstCutsOfAStemNeverTouchedAreThereOnComingBack
chemin: Découpe, « Attaques » sans résultat puis retour | test: P48CutScreenTest#attacksNotFoundAreStillSaidOnComingBack
chemin: Découpe, « Attaques » sans résultat puis premières coupes arrivées | test: P48CutScreenTest#attacksNotFoundAreStillSaidOnceTheFirstCutsCame
chemin: Découpe, premières coupes trouvées après le départ | test: P48CutScreenTest#firstCutsFoundOnceTheStemWasLeftAreThereOnComingBack
chemin: Découpe, « Boucle » puis ↶ | test: P48CutScreenTest#theLoopTakenBackGoesRoundNoMore
chemin: Découpe, téléphone couché | test: P48CutScreenTest#lyingDownTheSendButtonsAreInSight
chemin: Découpe, ↶ après une fermeture | test: P48UpdateTest#undoStillWorksOnceTheAppWasClosed
chemin: Découpe, « Mesures » sur une longue chanson | test: P48CutScreenTest#barsThatStopEarlySayThePiecesAfterAreGone

## Rouge puis vert
- `9e2f68dea0` rouge, `8cc65efcd0` vert : S-39-5, S-39-6, S-39-7, S-46-1, S-09-4, S-n6-5
- `42ae4ddeda` rouge, `b0d494a2a3` vert : S-42-2, S-42-5, S-t17remix-2, S-t17remix-4, S-46-2, S-42-9
- `6f8486b385` rouge, `55a99c4494` vert : S-39-3, S-39-4, S-49-3, S-t1803-2, S-39-8
- `8181abb099` rouge, `781d127cc9` vert : compléments de la relecture neuve (S-49-3, S-39-6, S-39-7)
- `4b6df587fb` rouge, `dc9a7f00b3` vert : second passage de la relecture (S-39-6)

Deux verts ont deux rouges du même sujet : le premier (`04a576aae8`, `c8a9c58750`) était mal posé ou incomplet, le second est le parent du vert et c'est lui qui a été rejoué. `c8a9c58750` envoyait son premier bout dans le Live au lieu d'un pad.
Un vert couvre plusieurs défauts : ils partagent les mêmes lignes. Chaque défaut a son test. Preuves : `docs/audits/ultra/rouges-constates/<vert>/`.

## Conflits de la fusion
Les quatre annoncés : `garde-classes.txt` (union) et les trois fichiers de `tuto-sweep/` (version de l'intégration). Aucun dans l'appli.

## Anciens tests changés
Chacun cite dans le code la phrase qui le remplace.
- `P14BoardTest`, `RepPlancheRouterTest`, `StemBoardRouterTest`, `StemBoardVmTest` : « À la place de : … » (S-t17remix-2).
- `P14BoardTest`, `L34WordsTest`, `CountWordsTest` : le compte accordé entre entier dans la phrase (S-42-9) ; `CountWordsTest` perd quatre exceptions devenues inutiles.
- `RetouchAsksTest` : « Pad A5 » au lieu de « Pad 5 ». Rouge hérité de P-55 (S-55-3), aligné ici.

## Textes
`p_48.json`, 14 langues. Anciennes clés remplacées, retirées de `remixc.json`, `c18t_42.json` et `p_14.json`.

## Limites
- Après une fermeture, ↷ ne revient pas et ↶ garde ses dix derniers pas.
- Un envoi vers « Ma bibliothèque » coupé par la fermeture n'est pas signalé : il ne pose rien dans le projet.
- La mémoire de la découpe reste sur ce téléphone : elle ne suit pas un projet copié ailleurs.
- Un projet supprimé laisse son petit fichier de mémoire jusqu'à ce que trente autres le remplacent ; la marque d'un envoi coupé, quelques octets, y reste si le projet est supprimé sans avoir été rouvert.
- À l'ouverture, cette mémoire se lit sur le fil de l'écran : un petit fichier, une fois par projet.


## Vérifications
Code testé : `dc9a7f00b34751dfe67d8a332d2532edbe159180`.
- Tests du lot : P48CutScreenTest, P48RouterTest, P48SongPlaceTest, P48UpdateTest, P48RemixPageTest, tous verts.
- Anciennes classes qui touchent la découpe ou la planche, avec CountWordsTest : 798 tests, 1 rouge hérité (plus bas), 137 sautés (les captures, que leur classe ne joue que sur demande).
- Tests des lots de la base (RepGel, P-14, P-44, P-47, P-55, P-57, P-58) et RetouchAsksTest : verts.
- `:project-model:test` en entier : 2745 tests, 1 rouge hérité, 1 sauté.
- Garde transverse entière : 48 classes de l'appli, 757 tests, verte ; sa partie « langues » est rouge du seul rouge hérité d'I18nCatalogTest.
- Self-test du banc sur `a979cda769` : vert, 401 verts, 0 rouge, 168 sautés (tous connus du banc).
- Écran de la découpe regardé en entier sur captures (avant les deux derniers verts : ils changent des textes et le temps où un message reste, pas la mise en page ; le message bref de la page Remix n'a pas été capturé) : rien ne dépasse, rien ne se coupe.

## Ce qui n'est pas vert
Deux rouges hérités, aucun du lot.
- `I18nCatalogTest#noTranslationIsLeftUnused` : trois vieux textes de `board.json`, `c18t_03.json` et `c18t_55.json`, connus de la consigne.
- `CountWordsTest#everyCountHasItsFormsInEveryLanguage` : formes polonaises et arabes absentes de `plurals.json` (fichier interdit au lot) pour « Il manque %d pads dans ta prise… » et « %d sons manquent… ». Vient de P-44 (`8cc94bff79`). Rejoué sur la base fusionnée `bf1869b8b8` : 2 tests, 1 rouge, même message.
