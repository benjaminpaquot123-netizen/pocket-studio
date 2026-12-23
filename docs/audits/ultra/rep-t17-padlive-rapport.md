# REP-T17-PADLIVE : rapport

Branche `eq/rep-t17-padlive`, code `9c6d5e2d` (intégration `27794fe5`, `eq/rep-t17-prises` `4f0a536e` et `eq/rep-padlive` `50591ca0` contenues). État : 13 défauts sur 14 « tenté », 1 non pris (T17-29).

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| T17-05 | Je réussis le défi 1 en tenant le téléphone d'une seule main. | tenté |
| T17-64 | Le retour ferme le défi et me laisse sur mes pads. | tenté |
| T17-65 | Le retour replie « Plus » et me laisse sur mes pads. | tenté |
| T17-28 | Dans Pad Live, quand « Annuler » du pack s'en va, aucun autre bouton ne prend sa place. | tenté |
| T17-29 | Pendant « Préparation… », toucher un pad encore vide n'ouvre pas la liste des sons. | non pris |
| T17-34 | J'ouvre un défi : « Écouter » et « À moi ! » sont visibles sans défiler. | tenté |
| T17-55 | Dans Pad Live, avant de toucher, je sais ce que garde « REC » et ce que garde l'autre bouton rouge, et où je le retrouve. | tenté, avec deux limites ci-dessous |
| T17-45 | « Vider » un pad live montre « Annuler » sur la page des pads, sans passer par « Plus ». | tenté dans Pad Live ; question « Vider ? » sur les deux autres écrans |
| T17-87 | Un pad ou une pastille dit « vide » seulement si rien ne joue quand je le touche. | tenté |
| T17-130 | Dès que la prise compte ses mesures, le message « appuie sur ▶ » a disparu. | tenté |
| T17-84 | Je lis le nom du pack en entier dans le Pad Live, dans toutes les langues et à 100 % de taille de texte. | tenté |
| T17-121 | En allemand, le défi dit « Bumm » sur le kick, pas sur le Clap. | tenté |
| T17-46 | Un pack qui remplace mes pads dit que ma prise part aussi. | tenté |
| T17-99 | Quand j'ai choisi où ranger ma prise, l'appli me dit d'abord où elle est ; elle ne parle du tempo que s'il a changé. | tenté |

## Rouge puis vert
- T17-05, T17-121 : rouge `5c326dcd`, vert `7a9126eb`.
- T17-64, T17-65, T17-28, T17-99, T17-34 : rouge `8fa20947`, vert `35aaa9f6`.
- T17-55, T17-45, T17-46, T17-87, T17-130, T17-84 : rouge `7cbbe55f`, vert `d15c9247`.
- T17-55, suite des captures (la ligne cachait les effets, téléphone couché) : rouge `7c882a82`, vert `5842ec7b`. Dans ce rouge, `bothTakesAreSaidLyingDown`, test neuf de ce lot, défile d'abord jusqu'à la ligne.
- T17-28, suite de la relecture neuve : rouge `f5b54f60`, vert `8a1ac97a`. Après un pack ou un pad vidé, « Partager » revient sous « Plus » pour la perf gardée ; une perf faite pendant les 12 s de « Annuler » retire ce « Annuler » (il aurait défait la perf) et affiche sa ligne.
- **Retour de la CI 1235** (`Lot6PadKeptBandTest#padsKeepSizeAndPlaceWhenTheKeptBandShows`, rejoué rouge sur `2d73565c`) : rouge `0a9f0fb3` (`RepT17PadliveStillPadsTest`), vert `f6c621cd`, sans toucher à `Lot6PadKeptBandTest`. Voir plus bas.
- Hindi, nom d'onglet entre guillemets : `8a1ac97a` y met des guillemets français, `I18nCatalogTest` rougit, `4f958d86` met ceux du hindi.

## T17-29, non pris : ce qu'il faut pour l'entrer
`T/padlive/V36PadChangeSoundTest#changingAPadsSoundChangesThePadAndTheProject`, hors de ma liste, touche un pad vide pendant « Préparation… » et exige la liste des sons sous 10 s. C'est l'inverse de la phrase. Le verrou est donc retiré du code, avec ses tests.
Essayé et vert avec les deux points suivants (V36 et `PadLivePickTest` compris) :
1. dans `V36PadChangeSoundTest`, avant de toucher le pad : `assertTrue("the pads are ready", shell.reached(30_000) { !h.vm.liveStarting.value })` ;
2. dans `PadsGrid` (`PadLiveScreen.kt`) : tant que `ui.busy` est là et que la page n'a aucun son, le toucher est retenu ; la préparation finie, 300 ms après, la liste s'ouvre seulement si ce pad est resté vide.
Le verrou simple de `35aaa9f6` ne suffit pas : il rougit aussi `PadLivePickTest`.

## À savoir
- T17-55 : la ligne n'est pas affichée là où elle ferait bouger les pads (voir « Retour de la CI 1235 »), ni sur un écran court (moins de 700 dp) avec un texte de plus de 115 %. Dans ces cas, seul « Partager ma perf » dit la différence entre les deux prises. Téléphone couché et bas (360 dp), il faut défiler sous les effets pour la lire.
- T17-45 : `LivePadsActions` n'a pas d'annulation et se construit dans `AppRoot.kt`, interdit ici. Pour un vrai « Annuler » sur ces deux écrans, il faut ce fichier.
- **Vu, déjà là avant ce lot, hors fiche** : « Filtre » tenu sur un grand téléphone, le tempo « − 124 BPM + » s'écrit par-dessus le panneau du filtre (visible aussi sur l'ancienne capture `padlive_filter.png`).
- **Vu, déjà là avant ce lot, hors fiche** : téléphone couché (780 × 360), le bouton « Enregistrer ce que je joue » se lit « E .. ». Même image sur `4f0a536e`.
- **Rouge d'avant ce lot** : `Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade` (« the export is not running »), vert depuis la fusion de l'intégration `3412c571`. `TutoJourneyPart1/2/3Test#theWholeCourse`, annoncés rouges par le chef, n'ont pas été joués ici.
- T17-46 : une prise n'est reconnue que par son nom d'origine (« Ma prise 1 », en français ou dans la langue affichée). Renommée, elle n'est pas citée parmi les prises remplacées.
- Les boutons du défi sont testés au niveau 2, avant de jouer, en français, à 100 % de taille de texte.
- T17-05 et T17-121 (le kick d'abord, sous le pouce) sont prouvés dans le modèle : `PadChallengeTest#theFirstChallengesAreUnderTheThumbAndStartOnTheKick` et `#theKickLeadsWhereverItIs`.
- Pré-vol : tant que `eq/rep-t17-prises` n'est pas entré, il compte ses 27 fichiers comme hors de ma liste. Ce lot est empilé dessus et doit entrer après lui.
- Clés orphelines : aucune (`purge-orphans.py` : 0).
- Écrans regardés en français : Pad Live, défi ouvert et liste des packs, à 360 × 640, 411 × 914 et 780 × 360. La ligne « Annuler » après « Vider » et la question « Vider ? » sont prouvées par test, pas regardées en image.

## Retour de la CI 1235 : les pads rétrécissaient quand « Perf gardée » s'affichait
- Cause : la ligne de T17-55, ajoutée par ce lot, prenait la place gardée sous les pads pour les notes. Pas seulement à 360 × 780 en 130 % : aussi, par exemple, à 360 × 740 en taille normale, 384 × 832 en 115 % et 393 × 851 en 130 %.
- Correction, dans `PadLiveScreen.kt` : la ligne n'est placée que si les pads perdent, à l'arrivée d'une note, autant ou moins que sans elle. Le choix ne dépend pas de la note : rien ne saute quand elle arrive.
- Preuve : `RepT17PadliveStillPadsTest`, 20 tailles d'écran et de texte en français, puis trois tailles dans les 14 langues.
- Trouvé par la relecture, corrigé aussi : pendant que « Plus » se replie, la ligne se montrait 7 images puis disparaissait, et les pads sautaient. Le choix se fait maintenant sur la place finale. Rouge `cd7c438d`, vert `629b149c` (à 360 × 780, 130 %). Le rouge `f6fd4b12`, juste avant, ne compte pas : son test comptait une ligne non affichée.
- Trouvé par la relecture suivante, corrigé aussi : tenir « Filtre » avec un texte agrandi grandissait son bouton et bougeait les pads (101 cas sur 168 tailles essayées ; par exemple de 2 dp à 360 × 768 en 115 %, même sans la ligne). La barre du bouton se dessine maintenant dans sa marge du bas. Rouge `c655a464`, vert `9c6d5e2d`. Bouton tenu regardé en image, en taille normale.
- `RepT17PadliveWordsTest` vérifie maintenant que la ligne est vraiment affichée, et pas seulement mesurée, dans les 14 langues.
- Prix : la ligne disparaît sur ces écrans. Elle reste, en français, à 360 × 640, à partir de 360 × 760 en taille normale, et à 411 × 891 jusqu'à 130 %.
- **Reste, d'avant ce lot** : sur un écran court (360 × 640, ou 360 × 780 en 150 %), une note prend encore sa place aux pads. C'est un choix ancien, écrit dans `PadsGrid` ; mesuré aussi sans la ligne.
- Pourquoi c'est passé : `Lot6PadKeptBandTest` n'était ni dans mes tests ciblés, ni dans la garde transverse. Proposition au chef : l'ajouter à `scripts/bench/garde-classes.txt` (hors de ma liste).

## Tests
Verts sur `4f958d86` : `:project-model:test` en entier, `garde-transverse.sh` (14 classes, 551 tests), les tests de fin de la fiche sauf le rouge d'avant ce lot. La liste la plus large des tests de Pad Live a été jouée verte sur `d15c9247` seulement ; toutes les classes `*PadLive*`, `*F45*` et `*F15*` l'ont été de nouveau sur le code de `8a1ac97a`. Après la fusion de l'intégration `3412c571` (`5117d4b0`) : `*PadLive*`, `*RepPadlive*`, `*Challenge*`, `*F43*`, `*F45*`, V36 et `Coquille2SeatTest` verts.
Retour de la CI 1235, sur `9c6d5e2d` : tout le paquet `com.pocketstudio.app.padlive` (dont `Lot6PadKeptBandTest`), `garde-transverse.sh` (14 classes, 551 tests) et 14 familles de tests de Pad Live rangées ailleurs (`*Challenge*`, `*HumanPadLivePersonasTest`, `*StillPadsEverywhereTest`…) : verts ; `:project-model:test` en entier vert sur `d8b24424`, ce module n'a pas changé depuis. Écran regardé sur `d8b24424`, en français à 360 × 640 et 360 × 780 (100 et 130 %), sans et avec « Perf gardée ».
tests: *Lot6PadKeptBandTest, *RepT17Padlive*, *PadLiveChallengeTest, *ChallengeControllerTest, *Lot7ChallengePadTest, *PadLive1ReachTest, *F43PackButtonNamedTest, *PadLivePickTest, *V36PadChangeSoundTest, *T11RPadLiveFitTest, *PadLivePlayShowsTest, :project-model:test
fichiers: app/src/main/java/com/pocketstudio/app/padlive/Challenge.kt, app/src/main/java/com/pocketstudio/app/padlive/PadLivePages.kt, app/src/main/java/com/pocketstudio/app/padlive/PadLiveRoute.kt, app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt, app/src/main/java/com/pocketstudio/app/padlive/PerfShare.kt, app/src/main/java/com/pocketstudio/app/padlive/PlayedTake.kt, app/src/main/java/com/pocketstudio/app/session/LivePadsCard.kt, app/src/main/java/com/pocketstudio/app/session/LivePadsFullScreen.kt, app/src/test/java/com/pocketstudio/app/padlive/RepT17PadliveScreenTest.kt, app/src/test/java/com/pocketstudio/app/padlive/RepT17PadliveStillPadsTest.kt, app/src/test/java/com/pocketstudio/app/padlive/RepT17PadliveTakeTest.kt, app/src/test/java/com/pocketstudio/app/padlive/RepT17PadliveWordsTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/PadChallenge.kt, project-model/src/main/resources/i18n/ar/rep_t17_padlive.json, project-model/src/main/resources/i18n/de/rep_t17_padlive.json, project-model/src/main/resources/i18n/en/rep_t17_padlive.json, project-model/src/main/resources/i18n/es/rep_t17_padlive.json, project-model/src/main/resources/i18n/hi/rep_t17_padlive.json, project-model/src/main/resources/i18n/id/rep_t17_padlive.json, project-model/src/main/resources/i18n/it/rep_t17_padlive.json, project-model/src/main/resources/i18n/ja/rep_t17_padlive.json, project-model/src/main/resources/i18n/ko/rep_t17_padlive.json, project-model/src/main/resources/i18n/nl/rep_t17_padlive.json, project-model/src/main/resources/i18n/pl/rep_t17_padlive.json, project-model/src/main/resources/i18n/pt-BR/rep_t17_padlive.json, project-model/src/main/resources/i18n/tr/rep_t17_padlive.json, project-model/src/main/resources/i18n/zh-CN/rep_t17_padlive.json, project-model/src/test/kotlin/com/pocketstudio/model/PadChallengeTest.kt, docs/decisions/rep-t17-padlive.md, docs/audits/ultra/rep-t17-padlive-rapport.md, docs/audits/ultra/rep-t17-padlive-relecture.md
chemin: Pad Live, un défi joué et noté | test: PadLiveChallengeTest#theRhythmIsHeardWithItsPadsLitThenPlayedBackAndScored
chemin: Pad Live, défi ouvert, retour | test: RepT17PadliveScreenTest#backClosesTheChallenge
chemin: Pad Live, « Plus » ouvert, retour | test: RepT17PadliveScreenTest#backFoldsMore
chemin: Pad Live, « Annuler » du pack s'en va | test: RepT17PadliveScreenTest#theOldPerfDoesNotTakeThePlaceOfThePacksUndo
chemin: Pad Live, perf gardée puis pack, « Partager » sous « Plus » | test: RepT17PadliveScreenTest#theOldPerfKeepsItsShareUnderMore
chemin: Pad Live, perf faite pendant « Annuler » du pack | test: RepT17PadliveScreenTest#aNewPerfEndsThePacksUndo
chemin: Pad Live, prise rangée, puis le tempo | test: RepT17PadliveScreenTest#whereTheTakeIsComesBeforeTheTempo
chemin: Pad Live, tempo inchangé | test: RepT17PadliveScreenTest#aTempoThatDidNotChangeIsNotSaid
chemin: Pad Live, défi ouvert, « Écouter » et « À moi ! » | test: RepT17PadliveScreenTest#theChallengesButtonsShowOnASmallPhone
chemin: Pad Live, les deux boutons rouges | test: RepT17PadliveWordsTest#bothTakesAreSaidOnASmallPhone
chemin: Pad Live couché, effets entiers | test: RepT17PadliveWordsTest#lyingDownTheLineLeavesTheEffectsWhole
chemin: Partager ma perf, sans perf | test: RepT17PadliveWordsTest#noPerfSaysWhereTheOtherTakeIs
chemin: Pad Live, vider un pad | test: RepT17PadliveWordsTest#aClearedPadShowsItsUndo
chemin: Live, carte des pads, « Vider ? » | test: RepT17PadliveWordsTest#theCardsClearAsksASecondTouch
chemin: Pad Live, un pack enlève ma prise | test: RepT17PadliveWordsTest#aPackThatTakesMyTakeAwaySaysIt
chemin: Pad Live, page B en réserve | test: RepT17PadliveWordsTest#aPageWithItsPackInReserveIsNotEmpty
chemin: « Ta prise », pad libre | test: RepT17PadliveTakeTest#aPadThatWillPlayIsNotSaidEmpty
chemin: Pad Live, prise qui compte ses mesures | test: RepT17PadliveTakeTest#theWordToPressPlayLeavesWhenTheBarsCount
chemin: Pad Live, nom du pack | test: RepT17PadliveWordsTest#packNamesAreWholeAt360
