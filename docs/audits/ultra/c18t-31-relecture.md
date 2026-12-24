# Relecture C18T-31

relu : ebc59e9cbbcd428ca91b6a5f2a0ed0fa090c118b

## Méthode

- Lecture seule du diff `9e356186d..3382773d9` (`app`, `docs`, `project-model`), des douze classes de tests `C18t31*`, du rapport, des décisions et des appelants (`PadLiveRoute.kt`, `PlayedTake.kt`, `TempoSheet.kt`, passages utiles de `RhythmViewModel.kt`).
- Aucun test, script ni compilation lancé : « tenu » veut dire « tenu à la lecture du code et de son test », pas « rejoué ».
- La fin de `C18t31PadLiveCoucheTest` (boucle de `theLineDoesNotFlashWhilePlusFolds`) n'a été vue qu'en partie.

## Défauts

1. **Mineur, rapport inexact.** `docs/audits/ultra/c18t-31-rapport.md:50` : le chemin « Pad Live, un pack posé, « Gros pads », puis « Annuler » » cite `C18t31LivePadsEcranTest#undoAfterBigPadsNamesTheRightThing`. Ce test joue une prise puis change un pad ; il ne pose pas de pack. L'offre du pack après « Gros pads » n'a donc pas de test propre. À la lecture, le code la garde (`packUndo` est hissé avant la bascule, `PadLiveScreen.kt:229-263`). À faire : corriger la ligne ou ajouter le test.

2. **Mineur, tests peu exigeants.** `C18t31LiveAnnulerTest`, `undoingThePackAfterAnEffect…` et `undoingTheTakeAfterAnEffect…` : si l'offre a disparu, le test sort par `return` sans rien affirmer. C'est désormais le chemin normal, donc la disparition n'y est pas vérifiée. Celui de la prise ne vérifie pas non plus que la question existait avant l'effet. Ces tests étaient rouges avant la correction, et `C18t31LivePackTest` affirme bien la fin de l'offre sur une piste ajoutée : la preuve existe, mais ailleurs.

3. **Mineur, lisibilité.** `PadLiveScreen.kt`, mots du coin des pads : à taille de texte normale, ils peuvent descendre à 5,5 sp (8 sp en gros texte). Le mot est entier mais très petit, loin du principe 3 de `docs/DESIGN.md:8` (14 sp au moins ; ces étiquettes étaient déjà à 8 sp avant le lot). Choix écrit dans le rapport et les décisions. À regarder sur un vrai téléphone.

4. **Mineur, mot trompeur avec TalkBack.** `HeldFx.kt`, `HeldFxPanel` : un effet allumé par double toucher TalkBack reste allumé sans doigt, mais le panneau dit encore « Lâche : tout revient ». Il faut en fait un second double toucher. Déjà déclaré au rapport.

## Constats

### Par id

- C18-langues-03 : tenu.
- C18-langues-04 : tenu à taille de texte normale, au prix du défaut 3.
- C18-live-55 : tenu pour la prise, avec test ; pour le pack, tenu à la lecture seulement (défaut 1).
- C18-live-56 : tenu ; voir la réserve théorique sur `songCuts` plus bas.
- C18-live-57 : tenu.
- C18-live-59 : tenu.
- C18-live-66 : tenu.
- C18-live-67 : tenu.
- C18-live-70 : tenu.
- C18-live-71 : tenu.
- C18-live-104 : tenu.
- C18-live-106 : tenu.
- C18-live-122 : tenu.
- V1-238 : non réparé, volontairement ; fermé en faveur de C18-live-104 par décision du chef (`docs/decisions/c18t-31.md`).

### Points contrôlés sans défaut trouvé

- **Doigt perdu.** Si le bouton disparaît sous le doigt (« Gros pads », rotation), le `finally` du geste lâche l'effet : l'état hissé ne garde pas d'effet coincé.
- **Deux effets ensemble.** Lâcher « Roulement » ne touche pas au filtre ; lâcher « Filtre » remet la coupure et la résonance au repos.
- **Arabe.** Le glissement du roulement est inversé dans le même sens que l'affichage.
- **« Montée ».** La jauge s'arrête seulement au passage de lecture à arrêt.
- **Tempo.** Les quatre boutons utilisent `RepeatingIconButton`, qui garde son `onClick` : un double toucher TalkBack fait un pas. Seul `padlive_tempo_more` est testé.
- **Annulation.** `Project.undoKey()` (`PadLivePages.kt`, vers la ligne 354) ignore plusieurs champs. La page, les étoiles des défis, `liveFx`, `liveQuantum`, `loopPart` et les secondes du remix s'écrivent sans étape d'annulation : les ignorer est juste.

### Réserve théorique

`undoKey()` ignore aussi `songCuts`, alors qu'un réglage de coupe fait par l'utilisateur crée une étape d'annulation (`RhythmViewModel.kt:7849`). Ce réglage se fait dans l'écran de découpe, pas dans Pad Live, et je n'ai trouvé aucun chemin qui l'atteigne pendant une offre. Non compté comme défaut.

### À traiter par le chef à l'entrée

- **Rouge attendu.** `RepT17PadliveStillPadsTest#thePadsOnlyGrowWhilePlusFolds` (ligne 144) exige l'absence de la ligne des deux prises, soit le défaut réparé. Le rapport le déclare rouge et cite les deux tests qui le remplacent. Fichier hors de la liste du lot : à réécrire ou retirer avant la CI du paquet, sinon elle sera rouge.
- **Coût non mesuré.** `ReservedPages` compare l'identité du projet et `undoKey()` se recalcule à chaque changement de projet : Pad Live se redessine donc un peu plus souvent. Aucun ralentissement constaté, aucune mesure faite.

## Règles

- Fichiers : les quatre fichiers permis, douze tests neufs `C18t31*Test.kt`, le rapport et les décisions. Rien hors liste ; `project-model` non touché.
- Rouge avant vert : présent dans le journal pour chaque série (`1fdd76a15`, `9b5d5d8ab`, `5e6f659d9` puis `06ce08a08` ; `04251789c` puis `9db51831a` ; `7e30453f1` puis `93934be02` ; `f2f85c260` puis `8a5501b12`).
- Dépôt public : aucun audio, secret ni chanson dans le diff.
- Commits et commentaires de code en anglais, interface en français.
- Thread audio : moteur non touché.

## Hors périmètre

Non vérifié :

- l'exécution des tests, du self-test et de la garde transverse, ainsi que les chiffres donnés par le rapport ;
- les captures d'écran ;
- un vrai téléphone : toucher à deux doigts, TalkBack réel, arabe réel ;
- l'arrêt réel du son de « Montée » par le moteur à ■ (seule la jauge a été lue).

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de 3382773d97 à ebc59e9cbb. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-31-rapport.md`).

Verdict : 0 bloquant, 0 grave
