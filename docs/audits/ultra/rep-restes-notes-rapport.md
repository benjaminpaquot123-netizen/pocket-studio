# REP-RESTES-NOTES : piano roll et modification des notes (rapport)

Base : l'intégration à dd0573e048 plus `eq/p-01` à 070aef8484, refusionnée depuis (des textes seulement). Code final : 4eb72bc08c. Choix et retours arrière : `docs/decisions/rep-restes-notes.md`.

tests: *RepRestesNotesRollTest*
fichiers: app/src/main/java/com/pocketstudio/app/synth/PianoRoll.kt app/src/test/java/com/pocketstudio/app/synth/RepRestesNotesRollTest.kt project-model/src/main/kotlin/com/pocketstudio/model/NoteEdits.kt project-model/src/main/resources/i18n/ar/p_01.json project-model/src/main/resources/i18n/de/p_01.json project-model/src/main/resources/i18n/en/p_01.json project-model/src/main/resources/i18n/es/p_01.json project-model/src/main/resources/i18n/hi/p_01.json project-model/src/main/resources/i18n/id/p_01.json project-model/src/main/resources/i18n/it/p_01.json project-model/src/main/resources/i18n/ja/p_01.json project-model/src/main/resources/i18n/ko/p_01.json project-model/src/main/resources/i18n/nl/p_01.json project-model/src/main/resources/i18n/pl/p_01.json project-model/src/main/resources/i18n/pt-BR/p_01.json project-model/src/main/resources/i18n/tr/p_01.json project-model/src/main/resources/i18n/zh-CN/p_01.json project-model/src/test/kotlin/com/pocketstudio/model/RepRestesNotesModelTest.kt 

controle: notes | code testé: 4eb72bc08c2891edddeffd4c5fc935bdb5381bc5 | bloqués: 0 | graves neufs: 0

## Défauts

Tous « tentés », état à constater par un testeur neuf.

corrige: S-61-1 | gravité: moyen
corrige: p01a-D1 | gravité: moyen
corrige: p01a-D3 | gravité: moyen
corrige: p01a-D5 | gravité: moyen
corrige: S-18-2 | gravité: moyen
corrige: S-18-3 | gravité: moyen
corrige: S-18-4 | gravité: moyen
corrige: S-61-5 | gravité: moyen
corrige: N-48-1 | gravité: moyen
corrige: p01a-D6 | gravité: mineur

1. S-61-1, « Je colle une mesure sur la suivante : une note tenue de la première qui déborde reste entière. » « Coller » ne retire que les notes qui commencent dans la mesure.
2. p01a-D1, « Gamme verrouillée, je touche une case hors gamme : la note se pose là où je touche, ou l'appli me dit où elle l'a mise et pourquoi. » Un message nomme la case touchée et la note posée, et dit comment l'avoir où l'on touche ; il vient tout de suite, jamais après un autre geste ; pareil au crayon et pour un accord.
3. p01a-D3, « « Dupliquer » sur une mesure déjà remplie : la copie ne s'empile pas en silence. » Elle se pose, un message le dit, avec « Annuler », pour une mesure comme pour plusieurs notes choisies. Aussi quand la boucle s'allonge ou manque de place (le message dit les deux), quand on duplique plusieurs fois de suite, quand la copie a été retouchée entre-temps, sous une note tenue, quand une note déjà là raccourcit la copie, et quand la dernière note déborde sur la mesure suivante. Repris six fois après relecture : les premières versions essayaient de deviner les cas à taire et en taisaient trop ; la règle finale ne devine plus rien.
4. p01a-D5, « Pendant le chapitre 5 du tuto, je touche à côté de la case demandée : j'ai une réponse. » « Rien à poser ici : touche les notes en pointillé. » Pareil sur une note déjà écrite.
5. S-18-2, « Piano roll très dézoomé : je peux glisser une note d'un ou deux pas. » La note, son bord et un groupe, dans le temps et en hauteur. Trouvé en chemin et réparé : après un pincement en hauteur seule, la touche se lisait avec l'ancienne hauteur des lignes. Corrigé en trois temps : le premier siège a montré qu'un glissement d'un ou deux pas effaçait la note ; la relecture de cette réparation a trouvé qu'une note montée droit dérivait dans le temps (grave), puis qu'elle reculait en passant la diagonale.
6. S-18-3, « J'ouvre ou je tourne le piano roll avec « Sélectionner » actif : la grille ne saute pas quand je quitte le choix. » Le défaut ne se voyait que sur tablette.
7. S-18-4, « Je passe à une autre piste du même nom : la mesure touchée n'est pas celle de la piste d'avant. »
8. S-61-5, « « Humaniser » décale un accord d'un bloc : ses notes restent ensemble. »
9. N-48-1, « J'ai choisi plusieurs notes et j'ouvre le menu de l'une : « Force » les règle toutes, ou dit qu'elle ne règle que celle-ci. » Il s'appelle alors « Force de cette note ».
10. p01a-D6, « La vue ne descend pas vers des notes très graves en laissant sortir celles que je regarde. » Corrigé deux fois : au chapitre 6, l'étape « touche « Copier » » faisait encore sortir Mi2 et Si1 (premier siège).

Déjà fait, vert d'emblée sur le code de départ, le test en preuve :

- p01a-D2, « « Effacer » ne vide pas toutes mes notes sans que je le sache : une question, ou un message avec « Annuler » bien visible. » : « Notes effacées : N » et « Annuler », par-dessus la barre du haut (T17-39), `RepT17AnnulerRougesTest`. Le lot avait d'abord mis un second message sur la grille ; la relecture a montré qu'il doublait le premier et que son « Annuler » pouvait écrire dans une autre partie : retiré, `RepRestesNotesRollTest#effacerIsNotSaidTwice`.
- S-18-1, « Je copie des notes qui se fondent dans d'autres déjà là : l'appli ne me dit pas « Plus de place ». » : `RepRestesNotesModelTest#aCopyMergedIntoLongerAndStrongerNotesIsNotSaidLost` et `#aCopyMergedInAFullClipIsNotSaidLost`.

Voulu, laissé :

- p01a-D11, « Une note est choisie : ma première touche ailleurs fait quelque chose de clair. » : `docs/DECISIONS.md`, 2026-10-24, Phase 37, « toucher une note la choisit (toucher le vide la relâche) ».

## Chemins

chemin: grille, « Coller » après une note tenue | test: RepRestesNotesRollTest#aNoteHeldFromTheBarBeforeStaysWhole
chemin: grille, gamme verrouillée, touche hors gamme | test: RepRestesNotesRollTest#aTouchOutOfTheScaleSaysWhereTheNoteWent
chemin: grille, gamme verrouillée, crayon et accord | test: RepRestesNotesRollTest#aNoteDrawnOrAChordOutOfTheScaleSaysItToo
chemin: grille, « Effacer », un seul message | test: RepRestesNotesRollTest#effacerIsNotSaidTwice
chemin: grille, gamme verrouillée, message jamais en retard | test: RepRestesNotesRollTest#theScalesWordsNeverComeLate
chemin: grille, gamme verrouillée, autre piste vide | test: RepRestesNotesRollTest#theFirstTouchOnAnotherEmptyTrackIsAnswered
chemin: grille, « Dupliquer » sur une mesure remplie | test: RepRestesNotesRollTest#dupliquerOnAFilledBarSaysIt
chemin: grille, « Dupliquer », plusieurs notes, note tenue, place vide | test: RepRestesNotesRollTest#severalNotesCopiedOntoOthersAreSaid
chemin: grille, « Dupliquer » une mesure qui déborde | test: RepRestesNotesRollTest#aBarThatRunsOverTheNextOneSaysIt
chemin: grille, « Dupliquer », la boucle s'allonge | test: RepRestesNotesRollTest#aCopyThatMakesTheLoopLongerAndLandsOnNotesSaysBoth
chemin: grille, « Dupliquer », la boucle est au plus long | test: RepRestesNotesRollTest#aCopyCutByTheLongestLoopThatLandsOnNotesSaysBoth
chemin: grille, « Dupliquer », notes jouées et notes cachées | test: RepRestesNotesRollTest#playedNotesAndHiddenOnesCountWhenTheLoopGrows
chemin: grille, « Dupliquer », une mesure, deux fois de suite | test: RepRestesNotesRollTest#dupliquerTwiceOnFilledBarsSaysItTwice
chemin: grille, « Dupliquer », un passage, deux fois de suite | test: RepRestesNotesRollTest#aPassageDuplicatedTwiceOntoNotesSaysItTwice
chemin: grille, « Dupliquer », mesure prise au cadre, copie identique | test: RepRestesNotesRollTest#aBarChosenInAFrameIsAWholeBarAndTheSameNotesAreNotSaid
chemin: grille, « Dupliquer », copie retouchée puis redupliquée | test: RepRestesNotesRollTest#aCopyChangedThenCopiedAgainSaysIt
chemin: grille, « Dupliquer », note tenue qui remplit la mesure | test: RepRestesNotesRollTest#aHeldNoteThatFillsTheNextBarIsSaid
chemin: grille, « Dupliquer », copie raccourcie par les notes déjà là | test: RepRestesNotesRollTest#aCopyCutShortByTheNotesThereIsSaid
chemin: grille, « Dupliquer », « Annuler » garde l'arpège réglé depuis | test: RepRestesNotesRollTest#annulerOfTheCopyKeepsTheArpeggioSetSince
chemin: tuto, touche sur une note écrite à côté des pointillés | test: RepRestesNotesRollTest#aTouchOnAWrittenNoteBesideTheDottedOnesIsAnswered
chemin: tuto, accords en pointillé, touche à côté | test: RepRestesNotesRollTest#aTouchBesideTheDottedChordsIsAnswered
chemin: grille très dézoomée, glisser une note | test: RepRestesNotesRollTest#farOutANoteDragsByOneOrTwoSteps
chemin: grille très dézoomée, monter une note d'une ou deux lignes | test: RepRestesNotesRollTest#farOutANoteGoesUpByOneOrTwoRows
chemin: grille très dézoomée, tirer le bord d'une note | test: RepRestesNotesRollTest#farOutTheEndOfANoteGoesByOneStep
chemin: grille ouverte avec « Sélectionner », tablette | test: RepRestesNotesRollTest#openedWithAChoiceTheGridStaysOnATabletToo
chemin: grille, autre piste du même nom | test: RepRestesNotesRollTest#anotherTrackOfTheSameNameForgetsTheBarTouched
chemin: menu d'une note, plusieurs choisies | test: RepRestesNotesRollTest#forceSaysItIsThisNotesOnly
chemin: grille très dézoomée, montée droite avec dérive | test: RepRestesNotesRollTest#farOutANoteDrawnUpKeepsItsTime
chemin: grille très dézoomée, groupe choisi | test: RepRestesNotesRollTest#farOutAGroupFollowsTheFingerToo
chemin: grille très dézoomée, glissement rapide puis doigt immobile | test: RepRestesNotesRollTest#farOutAQuickDragThenAStillFingerMovesTheNote
chemin: grille très dézoomée, boucle de 256 pas, aller puis retour | test: RepRestesNotesRollTest#farOutOnTheLongestLoopTheNoteStopsOnEveryStep
chemin: grille très dézoomée, appui long | test: RepRestesNotesRollTest#farOutALongPressOpensTheMenu
chemin: grille très dézoomée, de côté puis vers le haut | test: RepRestesNotesRollTest#farOutANoteDrawnAsideThenUpStaysUnderTheFinger
chemin: grille très dézoomée, groupe, de côté puis vers le haut | test: RepRestesNotesRollTest#farOutAGroupDrawnAsideThenUpStaysUnderTheFinger
chemin: grille très dézoomée, touche brève | test: RepRestesNotesRollTest#farOutABriefTouchIsStillATouch
chemin: tuto, étape sans pointillé restant | test: RepRestesNotesRollTest#aStepWithNothingLeftToTouchLeavesTheViewAlone
chemin: tuto, notes demandées très graves | test: RepRestesNotesRollTest#aStepThatBeginsKeepsTheDottedNotesInSight

Joué dans `project-model/src/test` :

- « Humaniser », accord dont une note est choisie : `RepRestesNotesModelTest#humanizeKeepsAChordTogetherWhenOneOfItsNotesIsChosen`

## Test ancien changé

Aucun.

## Non pris

- p01a-D13, « La ligne « Mesure » se lit en entier. » : la ligne coupée est dans le panneau du tuto (`tuto/TutoPanel.kt`, fichier interdit), pas dans la grille. Les définitions, au bas des mots qui défilent, sont coupées quand le panneau est trop petit. Ligne voulue, **proposée sans l'avoir essayée** : `TutoPanel.kt:1088`, `if (!keep.examples || words.maxValue > 0) examplesFolded = true` (les définitions se plient au lieu d'être coupées, et reviennent avec « Lire la suite »).

## Preuves

- Rouges prouvés d'abord : 12 des 16 premiers tests, puis p01a-D6 (écran de 910 dp de haut) et S-61-5.
- `:project-model:test` en entier : 2476 tests, 1 rouge, venu du lot (`I18nCatalogTest#dutchAndEnglishWording`, guillemets espagnols et italiens). Réparé ; la suite entière a été rejouée verte ensuite (ci-dessous).
- Sur le code final 4eb72bc08c, tout a été rejoué :
  - les 67 classes de test qui citent la grille : 795 tests, 0 rouge, dont 274 sautés (générateurs de captures à la demande) ;
  - `:project-model:test` en entier, vraiment rejoué (hors cache) : 2476 tests, 0 rouge, 1 sauté ;
  - `scripts/bench/tuto-sweep.sh` : 0 chapitre bloqué, 0 grave. Finitions : 8 deja-fait-faux, 5 nom-cite-absent, 18 texte-coupe, les mêmes comptes que P-01 ;
  - `scripts/bench/garde-transverse.sh` : VERT, 48 classes, 757 tests.
- Le passage d'avant avait 2 rouges venus du lot (`C18t48NotesTest`, l'appui long n'ouvrait plus le menu quand la vue bougeait sous le doigt) : réparés par e723c11c5b. Ce commit « vert: » n'a pas de « rouge: » à lui, son test rouge est l'ancien test.
- Ces suites ont tourné avec trois processus de test côte à côte (réglage de la machine, hors du dépôt). Le self-test a gardé ses conditions d'origine.
- `scripts/bench/selftest.sh` : vert, 341 verts, 0 rouge, 108 sautés.
- Sièges de contrôle, quatre lancements :
  - un essai refusé par l'outil avant tout geste (nom de dossier hors de la forme attendue), sans mesure ;
  - un siège complet sur 0f585be34b (156 écrans, 0 bloqué, 0 grave) : il a montré que S-18-2 et p01a-D6 ne tenaient pas, réparés depuis ; pas gardé, son code n'est plus celui du lot ;
  - un siège sur e723c11c5b, autre testeur (147 écrans, 0 bloqué, 0 grave) : remplacé, le code de « Dupliquer » a changé depuis ;
  - un siège neuf sur le code final, autre testeur : 149 écrans, 0 bloqué, 0 grave neuf, `docs/audits/ultra/sieges/rep/controle/notes/`. « Dupliquer » sur une mesure remplie : dit, deux fois de suite aussi, et « Annuler » remet tout ; vers un endroit vide, rien n'est dit. Le banc y a noté un incident : ce rapport-ci, complété pendant que le testeur jouait ; aucun fichier de l'appli ni du banc. Glisser d'un pas, de deux pas, monter d'une et de deux lignes, un groupe de deux pas : arrivées exactes, tout dézoomé.
- Pas constatés par un siège : S-18-3 sur tablette et S-18-4 avec deux pistes du même nom (les tests les couvrent).

## Pré-vol

- `pre-vol.sh --avant-relecture rep restes-notes`, joué depuis la tête de l'intégration (758927e850) sur la branche à 9a83898c9e : rapport, corrections, siège de contrôle et fusion sans conflit acceptés. RECALÉ sur trois points, tous dus aux bases (dd0573e048 et `eq/p-01`), pas encore dans l'intégration :
  1. décisions d'autres lots (c18t, t18, rep-decoupe-approot) ;
  2. fichiers hors de la liste : ceux de ces bases ;
  3. `engine/` sans « mesure avant » : ce lot n'y change aucun fichier.
- Preuve : `git diff --name-only 3c3d2f7a70 HEAD` (depuis la fusion de P-01) ne montre, hors textes de l'intégration, que les fichiers de la ligne « fichiers: ».
- Joué depuis la branche elle-même, il dit PRÊT, mais il se compare alors à lui-même : ce résultat ne compte pas.

## Clés orphelines

Aucune clé retirée. Les clés neuves sont toutes lues, dans `p_01.json`, 14 langues.

## Restes

- S-61-1 : si une note collée a la même hauteur que la note tenue, les deux se chevauchent à l'écran et le moteur arrête la première quand la seconde part.
- N-48-1 : la capture d'écran ne montrait pas le menu ouvert ; seul le test le couvre.
- S-61-5 : une note non choisie bouge avec l'accord dont une voisine est choisie (décision).
- p01a-D1 : une note glissée vers une ligne hors gamme reste à sa place, sans message (la phrase parle de la touche ; vu par le second siège, moyen).
- « Dupliquer » : une mesure d'une seule note, retouchée puis dupliquée de nouveau, ne dit rien (une note seule ne dit jamais rien). Une copie dont la fin déborde de peu sur une mesure remplie le dit, même si sa mesure à elle était vide. Le message suit la piste, pas la partie : après un passage à une autre partie aux notes identiques, son « Annuler » écrirait dans celle-ci (très rare).
- « Annuler » du message de « Dupliquer » est une modification de plus : « Annuler » de la barre du haut la défait.
- Pas testés à part : le bouton « Coller » lui-même (la règle derrière l'est), « je tourne » le téléphone (S-18-3), le glisser en hauteur d'un groupe, un second pincement pendant un cadre.
- Double toucher rapide sur un pointillé : la note s'écrit, puis « Rien à poser ici » s'affiche ; sans dégât.
- Une première relecture neuve du code (0 bloquant, 1 grave) a donné les commits « the piano roll after its review » et « a bar copied while its last note… ». Son passage suivant : 0 bloquant, 0 grave. Une autre a relu les réparations de S-18-2 et p01a-D6 jusqu'à fdb1e4caa2 (0 bloquant, 1 grave, réparé, puis 0 bloquant, 0 grave) ; e723c11c5b a été lu par une relecture d'ensemble, qui a trouvé un grave (p01a-D3 muet quand la boucle s'allonge). Quatre relectures ciblées de « Dupliquer » ont ensuite trouvé d'autres silences, chacun réparé, un test rouge d'abord. La relecture finale relit le tout.
- Fichiers venus des bases dans la branche : ceux de `eq/p-01` (070aef8484, fusion 3c3d2f7a70). Le lot seul : `git diff 3c3d2f7a70 HEAD -- app project-model`.
- Vus par le premier siège dans ces fichiers, hors des quatorze phrases, laissés : « Coller » sur une mesure remplie ajoute ses notes sans le dire (« Dupliquer » le dit) ; après « Coller », le bouton propose la mesure suivante alors qu'une autre reste marquée ; au chapitre 7, des lignes d'environ 6 dp. Et ailleurs : en Pro, la grille est presque cachée par le panneau du tuto ; « La basse 2/3 » en Pro après l'avoir finie en Simple.
- S-18-2, limites laissées : un ou deux pas de côté puis une ligne vers le haut dans le même geste, tout dézoomé, ne garde que la hauteur ; sur une boucle de 256 pas tout dézoomée (un pas fait moins de 2 dp), un glissement direct d'un seul pas reste une touche, qui efface la note : sortir plus loin puis revenir, ou zoomer. Un appui long dont le doigt roule de plus de 2 dp entraîne la note au lieu d'ouvrir le menu (tout dézoomé, à 128 et 256 pas ; avec un doigt qui roule un peu plus, aussi à 64 pas ou sur des lignes très basses). Et le bord : à 128 pas tout dézoomé, un doigt posé juste après la fin d'une note, pas dessus, et tiré d'un ou deux pas écrit une petite note à côté au lieu d'allonger (moyen, « Annuler » la retire) ; posé sur la fin de la note, il l'allonge. Vu par la relecture finale, écrit ici après elle.
- Vus par le troisième siège, laissés (les autres redisent les sièges d'avant). Dans `PianoRoll.kt` : dézoomé, une note prise par sa moitié droite s'allonge au lieu de se déplacer (moyen ; règle F17 d'avant le lot, la moitié gauche la déplace) ; après « Coller mes. 4 », le bouton propose la 6 puis la 8 (moyen) ; page défilée, le début du message de gamme est coupé en haut (mineur) ; « La boucle s'est allongée… » seul n'a pas d'« Annuler », la flèche ↶ remet tout ; après l'« Annuler » d'un message, ↶ remet la copie (mineur) ; le message de « Dupliquer » ne nomme pas la mesure (mineur).
- Vus par le second siège, laissés. Dans `PianoRoll.kt` : la mesure verte et « Coller mes. N » désignent la mesure en vue quand aucune n'a été touchée, et changent en zoomant (moyen) ; « Coller » sur une mesure remplie reste muet (moyen, comme au premier siège) ; « Zoom − » jamais grisé ; supprimer des notes choisies sans message ; « Humaniser » sans message ; au retour sur une piste, la grille est à une autre hauteur (mineurs). Tuto, hors de la liste des fichiers : au chapitre 6, le panneau de l'étape « Copier » ne laisse qu'environ 11 lignes et cache les quatre Mi1 déjà posés (moyen ; la vue, elle, ne bouge plus) ; au chapitre 7, consigne repliée sans l'instruction, lignes de 9 px à la mesure 2 (moyens), grille cachée à la dernière étape (mineur).
