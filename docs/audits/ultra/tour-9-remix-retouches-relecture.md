# Tour 9, lot REMIX-RETOUCHES : relecture neuve
relu : 72c6e27b

## Diff lu
`git diff 734611fb 72c6e27b -- app/` : LibraryScreen.kt, CutScreen.kt, CutWave.kt, StemBoardScreen.kt, les 10 tests neufs (R1 à R9) et 13 captures. Rien sous `engine/`. Aucun test sauté ni désactivé. Aucun Gradle relancé ici (consigne de la relecture) : lecture seule.

## Bloquant
Aucun.

## Grave
Aucun.

## Moyen
- M1, CutScreen.kt:405 (R6) : la condition de la puce lit `scroll.value == 0` directement dans le corps de `curve()` ; en mode serré avec des bouts cachés, chaque image de défilement recompose toute la colonne (courbe, outils, bouts, barre d'envoi ; le compteur `cutCurveCompositions` monte à chaque image). À mettre dans un `derivedStateOf { scroll.value == 0 }`.
- M2, CutScreen.kt:389, 806 et 466-494 (R6) : en mode serré, les bouts vivent dans leur propre liste défilante (`heightIn(max = 240.dp)` + `verticalScroll(list)`). `PiecesBelow` les compte contre la fenêtre de la colonne extérieure et ne fait défiler que celle-ci : un bout coupé par la liste intérieure mais placé dans la fenêtre extérieure n'est pas compté, et toucher « ↓ N autres » ne fait pas monter un bout caché dans la liste intérieure (la puce disparaît dès que la colonne a bougé, le bout reste caché). Le nombre affiché peut donc être faux.
- M3, CutWave.kt:80 (R4) : le 6e bout, cyan `0xFF00ACC1`, est proche de la puce « Reste » (`0xFF4FC3F7`, bleu clair) : 12° de teinte, distance RVB 98, juste au-dessus du seuil de 80 du test. Le test passe, mais à l'œil sur un petit point « aucun bout n'a la couleur d'une puce » est fragile.

## Mineur
- m1, CutScreen.kt:853 (R5, a11y) : la case porte le nom « Bout %d » alors que la tuile affiche « Voix 1 » ; TalkBack dit deux noms différents pour le même bout.
- m2, CutScreen.kt:841 : marge de fin du texte 44 dp, case de 48 dp : le nom peut passer 4 dp sous la case.
- m3, CutScreen.kt:470 (`PiecesBelow.items`) : entrées jamais retirées (pas de `DisposableEffect`, au contraire de `scrollHintItem`) ; des coordonnées détachées restent tenues après une suppression de bouts (sautées par `isAttached`, fuite bornée).
- m4, CutScreen.kt:405 : la puce flotte sur le coin bas-droite de la colonne, donc sur une tuile ou un bouton à demi visible ; un toucher là fait défiler au lieu de jouer (le défaut que `ScrollHintBox` a corrigé au tour 5). Choix écrit dans le commentaire, à faire jouer par un testeur.
- m5, StemBoardScreen.kt:219-226 (R1, R2) : le tableau consomme tous les glissés ; la page ne défile qu'en glissant sur les actions ou par la puce. Et `actionsHeight` vaut 0 à la première image : le tableau prend toute la hauteur puis rétrécit (un saut d'une image à chaque sélection).
- m6, CutScreen.kt:813 : chaque tuile appelle `recount()` à chaque image de défilement (n² petit, même schéma que `ScrollHintState`).

## Points vérifiés sans constat
- R3 : `cutStemColor` lit `stemColor(Demucs.STEMS[...])`, l'ordre `drums, bass, other, vocals` correspond à 0, 1, 2, 3 (`VOCALS_STEM` = 3).
- R4 : voisins côte à côte (i, i+1) et dessus-dessous (i, i+3) toujours différents avec 6 couleurs.
- R5 : `cut_piece_N` est sur la case de 48 dp (toggleable, rôle Checkbox) ; la tuile entière joue / arrête (`cut_piece_play_N`, rôle Button) ; les tests anciens qui cliquent `cut_piece_N` ou lisent son `ToggleableState` (A11yTargetsFixTest, F51CutTest, CutJourneyTest, HelpCoverageTest) restent valides.
- R7 : nom calculé à l'affichage par `StemStore.label` (passé par `tr`), rien d'enregistré.
- R9 : la phrase « Touche un son pour l'écouter… » reste sous la carte « Sons » (ligne 213) et sort de `MySoundsCard` ; « À moi » passe par `tr` ; crayon (48 dp) au-dessus de « Poser ».
- Aucun texte français visible hors `tr()` / `trCount()` dans le diff.

Verdict : 0 bloquant, 0 grave
