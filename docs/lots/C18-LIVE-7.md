# C18-LIVE-7 : les cases du Live, leurs menus et TalkBack

Rôle : CORRECTEUR. Branche `eq/c18-live-7`, partie de l'intégration `ccr-80af1a1b-mn0wec` du moment. Ne pas fusionner `eq/cherche-live` : les tests rouges de tous les lots y sont mêlés ; les lire par `git show origin/eq/cherche-live:<chemin>`.
**Après : REP-T17-LIVE, REP-MOTS (`LiveScreen.kt`). Aucun fichier commun avec les autres C18-LIVE : peut marcher à côté.**
Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, PM/ et TM/ = `project-model/src/{main,test}/kotlin/com/pocketstudio/model/`, RVM = A/rhythm/RhythmViewModel.kt. Lignes notées sur `3d7ac8d15`.

## Défauts, dans l'ordre (tests déjà écrits ; vert d'emblée = « déjà fait », avec le test en preuve)
1. **C18-live-37** (gêne) Retour ferme d’abord ce qui est ouvert ; le Live reste là. Aujourd'hui : Retour quitte le Live au lieu de fermer le menu ou la copie. Où : A/live/LiveScreen.kt:381, A/live/LiveCellMenu.kt:64. Tests : `…EcranTest#backClosesTheCellMenuFirst`, `…EcranTest#backEndsTheCopyModeFirst`.
2. **C18-live-38** (gêne) La mesure écrite est celle que j’ai choisie, en 3 temps aussi. Aujourd'hui : « Début : mesure N » est faux hors 4 temps. Où : A/live/LiveRemixCellMenu.kt:54, 57 (`/240.0` : toujours 4 temps ; PM/Remix.kt:286 fait juste). Tests : `…EcranTest#aPassageInThreeFourSaysTheBarItStartsAt`.
3. **C18-live-39** (gêne) Je change la piste du passage : sa longueur ne bouge pas. Aujourd'hui : choisir une autre piste du passage change sa longueur. Où : A/live/LiveRemixCellMenu.kt:81 (une longueur hors de 1, 2, 4, 8, 16 devient 4). Tests : `…EcranTest#anotherStemKeepsTheLengthOfThePassage`.
4. **C18-live-40** (gêne) Faire défiler ne change pas le son. Aujourd'hui : faire défiler la grille depuis une case coupée rallume la piste. Où : A/live/LiveScreen.kt:1304 (`heard` part dès l’appui, avant de savoir si le doigt glisse). Tests : `…EcranTest#scrollingFromACutSongCellLeavesMixAlone`.
5. **C18-live-41** (détail) Si une case ne convient pas, je peux en choisir une autre aussitôt. Aujourd'hui : « Copier une autre case » se ferme sur une case refusée. Où : A/live/LiveScreen.kt:429. Tests : `…EcranTest#aRefusedCopyLetsYouChooseAnother`.
6. **C18-live-42** (gêne) La brique porte le nom du passage qu’elle joue, et plus aucun nom quand il s’en va ; le nom que j’ai écrit moi-même ne bouge pas. Aujourd'hui : la brique garde le nom d’un passage de chanson remplacé. Où : A/live/LiveRemixCells.kt:201-212 (`withBrickFor` ne nomme qu’une brique sans nom) et 225-230 (`withoutBrickFor` compare avec le nouveau nom), appelés l. 174 et 183. Tests : `…CaseTest#anotherPassageRenamesTheBrick`, `…CaseTest#noPassageNameStaysOnTheEmptyBrick`.
7. **C18-live-43** (gêne) Téléphone couché, chaque choix du menu se voit en entier et se touche. Aujourd'hui : téléphone couché, le menu d’une case vide est écrasé. Où : A/live/LiveCellMenu.kt:65-112 (`EmptyCellMenu` ne défile pas). Tests : `…CaseTest#theEmptyCellMenuFitsLyingDown`.
8. **C18-live-44** (détail) Avec TalkBack, chaque ■ dit le nom de sa piste. Aujourd'hui : tous les ■ de colonne disent « Arrêter la piste » sans dire laquelle. Où : A/live/LiveScreen.kt:1663 (l’appel, l. 1245-1248, connaît pourtant `c.name`). Tests : `…CaseTest#theStopsSayTheirTrack`.
9. **C18-live-45** (détail) Avec TalkBack, la brique dit qu’elle joue ou qu’elle attend. Aujourd'hui : le bouton d’une brique ne dit pas qu’elle joue ou attend. Où : A/live/LiveScreen.kt:1451-1489 (`current` et `waiting` ne sont que dessinés). Tests : `…CaseTest#aBrickSaysItPlaysOrWaits`.

« … » = `Cherche18Live`. Gestes et preuves : `docs/audits/ultra/cherche-18/live.md`.

## Fichiers permis
`A/live/{LiveScreen,LiveCellMenu,LiveRemixCellMenu,LiveRemixCells}.kt`.
Tests rouges déjà écrits, sur `eq/cherche-live` : `T/live/Cherche18LiveEcranTest.kt`, `T/live/Cherche18LiveCaseTest.kt`. Recopier dans les fichiers neufs du lot les seuls tests cités plus haut (et ce dont ils ont besoin), sans changer ce qu'ils vérifient ; ne jamais commiter un fichier `Cherche18*`. Neufs : tests `C18LiveCases*Test.kt` ; textes `project-model/src/main/resources/i18n/*/c18_live_7.json` (14 langues ; zone à déclarer par le chef dans `I18n.kt` avant l'ouverture) ; `docs/decisions/c18-live-7.md` ; `docs/audits/ultra/c18-live-7-rapport.md` et `c18-live-7-relecture.md`.
## Interdits
`LiveXy.kt`, `LiveFx.kt`, `LiveNotes.kt` (C18-LIVE-3), `RhythmViewModel.kt` (C18-LIVE-1, 2, 5), `A/padlive/*`, le moteur. Et tout autre fichier, d'abord `TopBar.kt`, `Spaces.kt`, `AppRoot.kt`, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté.

## Travail et tests de fin
Par défaut : commit « rouge: <sujet> » (le test recopié, joué rouge), puis « vert: <même sujet> ». État écrit « tenté », jamais « corrigé ». Les détails passent en dernier. Un test ancien qui contredit une phrase d'acceptation : le citer dans le rapport avant d'y toucher. C18-live-40 : ne rendre le son qu’une fois le geste confirmé. C18-live-42 : comparer avec le nom de l’ancien passage, un nom écrit à la main reste.
Fin : `scripts/bench/gradle-file.sh :app:testDebugUnitTest` avec `--tests` pour `C18LiveCases*` et `LiveScreenTest`, `LiveCellJourneyTest`, `LiveRemixCellTest`, `F12DLiveTest`, `LivePressTest`, `LiveGesturesTest` ; `./gradlew :project-model:test --tests '*I18nCatalogTest'` ; `scripts/bench/garde-transverse.sh` en entier.
Puis rapport, relecture neuve par un sous-agent seule dans le dernier commit (« Verdict : 0 bloquant, 0 grave »), et `scripts/bench/pre-vol.sh c18 live-7` dit PRÊT.

**Demander au chef.** Fichier hors liste, doute sur une phrase, conflit : laisser ce point, finir le reste, le dire dans le seul message. **Travailler en silence.** Un seul message à la fin : « fini <sha> » ou « bloqué : … ». **Regrouper ses lectures.** Tout demander en un appel, par tranches ; jamais en entier un fichier de plus de 2 000 lignes.
