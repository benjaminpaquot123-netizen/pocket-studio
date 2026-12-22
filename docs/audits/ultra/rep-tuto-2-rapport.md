# REP-TUTO-2 : rapport

Branche `eq/rep-tuto-2`, code testé `b95b0c776`.

| Défaut | État | Preuve |
|---|---|---|
| T12-09 | tenté | `RepTuto2GridLineTest#afterTheLastCellTheLineSaysWhatComesNext` : rouge df4b4702, vert 8627cade |
| T12-13 | tenté | `RepTuto2ControllerTest#aWrongScaleIsToldTheOneAskedFor` : mêmes commits |
| T12-17 | tenté : la tonalité actuelle est marquée, sans être donnée pour choisie | `RepTuto2KeySheetTest#openedAgainItMarksTheSongsKeyAndTheHeaderFollows` : mêmes commits |
| T17-76 | tenté | `RepTuto2KeySheetTest#theScaleAloneIsTakenAtOnceAndTheAskedKeyIsSaid` : mêmes commits |
| T12-67 | déjà fait | `RepTuto2KeySheetTest#theSongsChordsFollowTheKeyChosenInTheSheet` : vert dès df4b4702, avant tout changement |
| T12-27b | tenté | `RepTuto2WholeWordsTest#noWordIsCutAt130` : rouge df4b4702 ; vert b95b0c776 (à 8627cade, le test ne voyait pas les coupes à l'endroit du collage : trouvé par la première relecture). Après la seconde, il voit aussi une coupe dans le compteur (« 第 2 小 / 节 ») : prouvé rouge en cassant le collage exprès, vert sur le vrai code |
| TUTOB-51 | tenté | `RepTuto2ControllerTest#theAdvisedLengthsAreSaidOnceLaid` : rouge df4b4702, vert 8627cade |
| TUTOB-58 | tenté dans le panneau ; les cases, hors du panneau, ne disent rien (`AppRoot.kt` interdit) | `RepTuto2DemoTouchTest#aTouchDuringTheDemoSaysItKeepsTheHand` : mêmes commits |
| TUTO-DOUBLE | tenté | `RepTuto2ControllerTest#aDoubleTouchOnDoneGoesOneStepOn` et `#doneThenNextAtOnceGoesOneStepOn` : mêmes commits |

Après le commit rouge, le test des longueurs a été retouché : il attend maintenant que le contrôleur ait fini son regard en arrière-plan. La phrase qu'il vérifie n'a pas changé.

## Tests
tests: *RepTuto2*, *RepTuto1*, *Tour6TutoPanelListenSkipTest, *Tour9L14TutoPanelTest, *T11N6OneCopyButtonTest, *RhythmHeadTutoTest, *Tour9TutoKeySheetStillTest, *T14N8ShowMeKeyTest, *L28TutoShowMeThenDoTest, *L29Tuto2KeySheetEmptyTest, com.pocketstudio.app.CountWordsTest, *TutoReadabilityBudgetTest, *TutoLot4Test, *Coquille2SeatTest, *I18nCatalogTest
fichiers: app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt, app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt, app/src/test/java/com/pocketstudio/app/tuto/RepTuto2ControllerTest.kt, app/src/test/java/com/pocketstudio/app/tuto/RepTuto2DemoTouchTest.kt, app/src/test/java/com/pocketstudio/app/tuto/RepTuto2GridLineTest.kt, app/src/test/java/com/pocketstudio/app/tuto/RepTuto2KeySheetTest.kt, app/src/test/java/com/pocketstudio/app/tuto/RepTuto2WholeWordsTest.kt, project-model/src/main/resources/i18n/*/tuto_rep2.json (14), docs/decisions/rep-tuto-2.md
chemin: Tuto, feuille « Tonalité du morceau » | test: RepTuto2KeySheetTest#openedAgainItMarksTheSongsKeyAndTheHeaderFollows
chemin: Tuto, ligne de la grille | test: RepTuto2GridLineTest#afterTheLastCellTheLineSaysWhatComesNext
chemin: Tuto, panneau pendant « Montre-moi » | test: RepTuto2DemoTouchTest#aTouchDuringTheDemoSaysItKeepsTheHand
chemin: Tuto, panneau à 130 % | test: RepTuto2WholeWordsTest#noWordIsCutAt130

- Liste de la fiche, sur b95b0c776 : tout vert sauf `Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade`, rouge aussi sur l'intégration nue (3ddd2756c, même ligne 199) : il ne vient pas de ce lot, REP-CI-42 le tient.
- `garde-transverse.sh` entier, sur b95b0c776 : VERT, 14 classes, 551 tests.
- Robot du tuto, sur b95b0c776 : 0 chapitre bloqué, 0 grave ; finitions : 8 deja-fait-faux, 5 nom-cite-absent, 19 texte-coupe, les mêmes nombres qu'à REP-TUTO-1.
- Self-test du banc : 391 verts, 0 rouge, 168 sauts connus, sur le code de 55d9127e6 (le même `src/main` que b95b0c776). Son tampon final est refusé (« le code a changé pendant le selftest ») parce qu'un commit de `docs/` est entré pendant qu'il tournait ; le code, lui, n'a pas bougé.
- Captures regardées, non commitées : feuille « Tonalité », panneau et ligne de la grille, en français à 100 %, en coréen, japonais et chinois à 130 %. Le panneau pendant une démo n'a pas été regardé en image.
- Aucune clé orpheline (`I18nCatalogTest` vert).

controle: tuto-sweep | code testé: b95b0c776 | bloqués: 0 | graves neufs: 0

## Ce qui n'est pas vert
- Restes de la seconde relecture, tous de gravité « détail », non corrigés :
  - pendant une démo, « Chapitres » répond et la légende dit quand même « La démo garde la main. » ;
  - avec TalkBack, un double toucher pendant la démo ne donne sans doute pas le message (non essayé) ;
  - `RepTuto2WholeWordsTest` ne mesure à 130 % ni le panneau plié, ni la feuille « Tonalité », ni la légende de démo ;
  - s'il ne reste ni case ici, ni autre pad, ni copie, ni autre mesure, la ligne de la grille ne dit que le nom du pad (affichage à ce moment non établi) ;
  - le collage coréen pourrait écarter un peu les lettres là où le style espace les caractères : à regarder sur un téléphone.
- `Coquille2SeatTest#n2`, voir plus haut.
- Rien de vu sur un téléphone ; le siège de contrôle du tuto n'est pas joué (mode boost).
- Un mot chinois ou japonais sans nombre peut encore passer à la ligne au milieu ; « Mots simples » n'est pas traité (hors de la fiche).
- Pendant une démo, toucher une case hors du panneau ne dit rien.
- Les traductions n'ont pas été relues par un natif.
