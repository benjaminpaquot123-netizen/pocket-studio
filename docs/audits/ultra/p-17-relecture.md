# P-17 : relecture neuve

relu : 70c9e1593acad1f976c76867f7a6fa377f1f11a9

Lecteurs neufs, en lecture seule, qui n'ont pas écrit le lot :
- une première lecture du code sur `a0cdf83cbd` ; ses mineurs ont donné les quatre dernières paires rouge/vert ;
- une deuxième, neuve, de tout le code contre la base `7532a51fc0`, sur `83bab679ef` (dernier code) ;
- une troisième, neuve, des textes (rapport, décisions, rouges constatés), sur `7aa0ee38b9`, puis de leurs corrections sur `70c9e1593a`. Aucun code n'a changé après `83bab679ef`.

## Les points
| Point | Lecture |
|---|---|
| V2-173, V2-201 et V2-420, V2-272, V2-422, V2-439, V2-210, S-45-4, S-n7-3, S-morceau-1, S-n7-6, S-morceau-3 | tenus, chacun avec son test |
| V2-421 | tenu à l'arrêt ; pendant la lecture, seul « Ensuite : … » s'écrit |
| V2-397 | partiel : ligne du temps tenue, `LoopPartChip` (`PlayStrip.kt:549`) hors liste |
| S-45-9, V2-346 | déjà faits, prouvés par un test |

## Constats, tous mineurs, laissés
TS = `app/src/main/java/com/pocketstudio/app/session/TimelineScreen.kt`.
1. TS:713 et 837 : « Appui long puis glisser… » reste au-dessus de la grille ; quand elle part, la grille remonte.
2. TS:871 : sans loupes flottantes, « Ensuite » couvre le bas droit de la dernière piste jusqu'au départ de la partie ; les touchers passent au travers.
3. TS:871 : en portrait étroit, les loupes dans les outils, le mot long déborde sur la colonne des noms, 8 s.
4. TS:873 : pas de nombre de lignes maximal ; en grand texte à 320 dp, le mot monte sur la dernière piste.
5. TS:1706 : un faux fondu reste possible (par exemple 1 ; 1 ; 1 ; 0,2), comme avant le dernier réglage ; aucun test ne joue une forme à refuser.
6. `ChordTrack.kt:445`, `SongChords.kt:253` : une partie qui n'a qu'une 303 dit « trouvés dans tes notes », que les accords ne lisent pas.
7. TS:710 : la partie en cours redemandée, « Ensuite » part après 8 s même si elle n'a pas redémarré.
8. `docs/decisions/p-17.md:4` dit encore « sous les outils » ; la décision sur les deux mots, plus bas dans le même fichier, dit la place actuelle (en bas de la grille) et fait foi.

Les quatre constats de la lecture des textes sont corrigés dans `70c9e1593a`.

Pas vérifié par les lecteurs : ils n'ont lancé aucun test ; captures non vues, largeurs estimées ; justesse des 14 traductions (seules les clés et leurs marqueurs sont contrôlés) ; rien sur un téléphone ni avec TalkBack.

## Rouges constatés
Rejoués par le correcteur, journaux dans `docs/audits/ultra/rouges-constates/`.
rouge constaté : 6f6954d43361037ed35ab423b3beec44937bb58c : rejoué sur 9ed87f98bacf6810f6afa4e4c3017e0c6e50bd2a : P17ClockTest#theLengthIsRoundedAsEverywhereElse : java.lang.AssertionError: [0:00 / 0:01, 1 mesure]
rouge constaté : e4b9df2035e46e8e0806e09401b4705b38a0e3a4 : rejoué sur ce4db38c591ead7f601e626450d85869489227bb : P17ZoomClearTest#theZoomButtonsNeverLieOverATrack : java.lang.AssertionError: before any scroll: tracks until 891.0, buttons from 835.0
rouge constaté : 48c14ed0a291ce5232f49d891b8d05b138c9b07b : rejoué sur e989acc82e4975bf12bfeb11ff70e5e70d8e9bef : P17LoopNameTest#onItSaysWhichPartsItLoops : org.junit.ComparisonFailure: expected:<[Boucle de A à B]> but was:<[]> (et 2 autre(s) rouge(s) de la même classe)
rouge constaté : 1dcf1f492b129469f740b107a31eec126360841b : rejoué sur 53b66c9526b31b72cbcb2f1b68a89b78fd3568f9 : P17NextSaidTest#aTouchOnALaterBarSaysWhatComesNext : java.lang.AssertionError: expected:<[Ensuite : A]> but was:<[]> (et 2 autre(s) rouge(s) de la même classe)
rouge constaté : 943e0a35bfe26df9160c81305f9126bad2a6b93c : rejoué sur 2baa79315e30a61af548fde4d43d5842c21951b8 : P17PartStartSaidTest#aBarInsideAPartSaysThePartStartsOver : java.lang.AssertionError: expected:<[La lecture part du début de la partie.]> but was:<[]> (et 1 autre(s) rouge(s) de la même classe)
rouge constaté : fb483e5ebb2c7230ceb9f976bf502d3258b60bb7 : rejoué sur 3255fd463989b95add6a95345f9066c367e24642 : P17SpeakerSaidTest#theSpeakerSaysTheTrackIsCutInTheWholeSong : java.lang.AssertionError: expected:<[Batterie : piste coupée dans tout le morceau.]> but was:<[]>
rouge constaté : d2865d7ddb6ac03d643c515ff255c61416f694fa : rejoué sur 8f283b92b2d0e9c2c19a1a3e9996ab8799190c40 : P17HelpOnceTest#theHelpSaysOnceHowToOpenAPart : java.lang.AssertionError: [• Toucher une case : couper ou remettre la piste dans cette partie., • Deux touches sur une case : l'ouvrir dans son éditeur, sur cette partie., 
rouge constaté : 0baf86f76f50401dd88b76b90ac297126d7be095 : rejoué sur 4aa808665ff88dc46795e140f3623f6744b41132 : P17ReadingDirectionTest#anArabicSheetReadsFromTheRight : java.lang.AssertionError: title 22.5, close 366.0
rouge constaté : e516c9ca150b53b3018d2fb00a4d03a9817c061a : rejoué sur c2e755a88a6ae2289da0ffccf72d3f3deff2acf0 : P17PartNumberTest#theRulerSaysTheSheetsNumber : java.lang.AssertionError: expected:<[Jouer depuis la partie 4, Jouer depuis la partie 1]> but was:<[Jouer depuis la partie 1, Jouer depuis la partie 2]> (et 2 autre(s) rouge(s) de la même classe)
rouge constaté : c383a05250ec643bfa27030f171edfc88b731a4c : rejoué sur 29179921b3b4de7283c1e06eb2808464c05b39af : P17TallRowsTest#aWideScreen598HighKeepsTheTallRows : java.lang.AssertionError: rows of 132.0 dp (et 1 autre(s) rouge(s) de la même classe)
rouge constaté : 5007bcc6f4f8de1d8479a5381767d48b7b74500a : rejoué sur 2b2006bb361bcfa83631ad577e0ef762860bc929 : P17NoNotesYetTest#anEmptyPartSaysItHasNoNotesYet : java.lang.AssertionError: [A  ·  trouvés dans tes notes]
rouge constaté : 87320c9d60c244bb667ed6f595b0f35943dbe2de : rejoué sur be79a1cf1f4780660cc18511156027c07ee8a49d : P17FadeShownTest#aFadeInWhoseEndsWereMovedStillShows : java.lang.AssertionError: [] (et 2 autre(s) rouge(s) de la même classe)
rouge constaté : a0cdf83cbd08786b806b4d506d5cad1fb89fba54 : rejoué sur 856ba9453a6392f473389ede936c4100860edbb0 : P17TightNotesTest#twoNotesAStepStayTwoNotes : java.lang.AssertionError: 1 notes read: [0.33333334] (et 1 autre(s) rouge(s) de la même classe)
rouge constaté : 6ef71d3446b58b5e10fe26e23af40fe5ca6ac3fa : rejoué sur 76467cc8efdd4f428c32e92e190c8668412f9b9d : P17NextSaidTest#thePartLoopedAloneDropsTheWordOnceItPlays : java.lang.AssertionError: it plays: the word goes expected:<[]> but was:<[Ensuite : A]>
rouge constaté : 84536fae7e967f5627d2b8ca2436f561a45bf120 : rejoué sur 4453b50ba172846d2d0d4366b07fda646a0fecc2 : P17SpeakerSaidTest#theWordMovesNothingUnderTheFinger : java.lang.AssertionError: expected:<233.0> but was:<277.0>
rouge constaté : 54604c2c2a9273ed95919b3ba2c2cc3baf2ad469 : rejoué sur 542f14c75da831c11de6c9836c6ed0b6f5c1a010 : P17FadeShownTest#aFadeInWithAPointOverItsLoudEndStillShows : java.lang.AssertionError: []
rouge constaté : 83bab679ef73c342194a3950050768e413d5c24e : rejoué sur ee5c5c237ba53ed827318809b4c1c51fd8b1d34c : P17NoNotesYetTest#aPartWithA303LineIsNotSaidEmpty : java.lang.AssertionError: [A  ·  pas encore de notes] expected:<[]> but was:<[A  ·  pas encore de notes]>

Verdict : 0 bloquant, 0 grave
