# Relecture neuve du lot C18T-N12

relu : 27dcb921ac7401f173e5bc4a4ff0d4f101c5a0b3

Relecture sans modifier le dépôt. Aucun test ni Gradle lancé : les résultats de tests cités par le rapport du lot ne sont pas revérifiés ici. Pour les mesures, le calcul de `withSteps`, `inMetre` et `Grown.tried` a été recopié pour un seul pad dans un petit script hors du dépôt, puis joué : c'est une simulation, pas le vrai code.

## Constats

1. **Grave. Point 4 : un coup se perd encore si on agrandit, retouche, puis change encore la longueur pendant l'essai.**
   - Où : `project-model/src/main/kotlin/com/pocketstudio/model/Project.kt`, `withSteps` (375 à 404), lignes `val grown = …` et `val metre = …`.
   - Scénario :
     1. Boucle 4/4 d'une mesure, un coup sur le 4e temps (pas 13, compté depuis 0).
     2. Essai du 3/4, puis Longueur 2.
     3. Un coup posé à la main dans la mesure 2, puis Longueur 4.
     4. Retour en 4/4 : le coup du pas 13 n'est plus dans aucune mesure, sans message.
   - Cause : après la retouche, les coups ne sont plus égaux à `over`, donc `grown` est nul. Comme `under` n'est pas vide, `metre` est nul aussi. Le second changement de longueur efface donc `metreBefore`, seul endroit où le coup était gardé. `MetreBefore.grown` ne se crée qu'au changement de mesure : c'est trop tard.
   - Même perte en revenant à Longueur 1 après la retouche. `docs/decisions/c18t-n12.md` le dit (« Raccourcir après avoir retouché les mesures ajoutées ne change pas »), mais les Limites du rapport ne citent aucun de ces deux cas. La seule limite écrite pour le point 4 est la boucle trop longue (256 pas).
   - Vérifié : lecture du code et simulation. Sans la seconde longueur, ou sans la retouche, le coup revient bien. Chemin de l'interface lu : puces « Longueur » (`RhythmScreen.kt:1002`), `setDrumBars` (`RhythmViewModel.kt`, vers 11933), `withSteps`.
   - `withSteps` n'a pas changé dans ce lot : le défaut est ancien, mais il contredit la phrase « rien ne se perd, que je garde ou que j'annule l'essai ». « Annuler », touché assez de fois, rend le coup.
   - Test manquant : agrandir, retoucher, agrandir (ou raccourcir), puis revenir à la mesure d'avant.

2. **Gêne. Point 4, mesure plus longue : la boucle agrandie revient décalée.**
   - Où : `Project.kt`, `withSteps` (`metre.leftOut.isEmpty() -> null`), et `Scenes.kt`, `convert` dans `withBeatsPerBar`.
   - Scénario : boucle 4/4 avec des coups aux pas 0, 6 et 13. Essai du 5/4, Longueur 2, retour en 4/4. La mesure 2 commence au pas 16 mais garde les places du 5/4 : on y trouve 16, 20 et 26, au lieu de 16, 22 et 29.
   - Rien n'est effacé : les coups des pas 33 et 36 restent cachés après la fin, et le 5/4 revient pareil si on y retourne. Mais le rythme n'est plus celui d'avant.
   - Vérifié : lecture et simulation. Ce comportement existait avant le lot. La phrase cite 3/4 et 6/8, et le rapport ne parle pas des mesures plus longues.

3. **Gêne, déjà avouée. Point 3 : sortir de Pad Live pendant que la boucle se range encore.**
   - Où : `app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt`, `KeptTakeUndo.again` (vers 1509), qui jette la note quand `placing` est vrai.
   - Au retour, « annuler » efface la boucle sans question. La fenêtre est courte : le temps que la boucle arrive sur son pad.
   - Vérifié : lecture. C'est écrit dans les Limites du rapport.

4. **Mineur. Point 4 : des coups cachés d'une ancienne boucle raccourcie peuvent se déplacer.**
   - Où : `Scenes.kt`, `Grown.tried`.
   - Scénario : boucle 4/4 raccourcie avant l'essai, avec des coups gardés cachés en mesure 2. Puis 3/4, agrandir, retour en 4/4 : ces coups peuvent revenir quelques pas plus loin.
   - Vérifié : suivi à la main seulement. Cas rare.

5. **Mineur. Le rapport est incomplet sur le point 4.**
   - Il faut y ajouter les cas des constats 1 et 2, si le constat 1 n'est pas réparé avant l'entrée.

## Vérifié sans défaut trouvé

- **État** : HEAD est bien le commit demandé, l'arbre est propre.
- **Fusions** : `b24f520b2` et `cde15b493` n'ont aucune retouche à la main. Dans `abf3e4bf2`, `c689dc78f` et `95d89ebe7`, les conflits (`SynthScreen.kt`, `engine_tests.cpp`) gardent les deux côtés ; aucun marqueur oublié.
- **Point 1** : la copie va sur le premier pad live libre et le message dit « pad live N ». Aucun pad libre : l'appli le dit et ne propose rien. Plus de bouts que de pads : les bouts sans pad sont annoncés. Les tests vérifient les pads remplis et le message.
- **Point 2** : retour, toucher à côté et glissement passent par la question. Seule la feuille elle-même la ferme dans `AppRoot.kt`. L'essai est tenu par le ViewModel et l'ouverture de la feuille est sauvegardée : une rotation ne perd que la question affichée. Le texte principal de la question est déjà dans les catalogues de langues.
- **Point 3**, hors du constat 3 : la mémoire est un ViewModel du propriétaire courant, et la note tombe si les pads, le tempo ou le morceau ont changé. Un changement fait dehors est annulé sans la question de la boucle, ce qu'un test vérifie.
- **Point 4**, cas simples : 3/4 agrandi puis 4/4 ; agrandi, retouché une fois, puis 4/4 ; agrandi deux fois sans retouche, puis 4/4 : les coups reviennent. Suivis à la main sans défaut : passage par 5/4 ou 2/4, scène copiée, déplacée, remplacée ou supprimée, mémoire périmée. Un fichier abîmé est filtré par `isClean` (tailles et pas vérifiés).
- **Point 5** : `grownTo`, `copyScene` et `fillAtEnd` passent par `newScene()`, à la mesure du morceau. `SongSections.kt` crée encore des briques sans elle : c'est dans les Limites du rapport.
- **Point 6** : la copie se place après l'original. S'il ne reste qu'une brique avant lui, les noms sont échangés. Les autres appels de `freeSceneSlot` gardent leur comportement. La limite sur les copies déjà enregistrées est écrite.
- **Point 7** : reposer un passage dans la case fait jouer le nouveau. Rien ne se répare à l'ouverture, et le rapport le dit. L'ancien contrôle de `C18tN6LiveRemixTest` exigeait l'inverse de la phrase : son remplacement est justifié et cité. Le contrôle « brique d'un autre genre » reste.
- **Point 8** : `storedSceneLabel` défait bien ce que `Scene.shownLabel` affiche pour « Crash 808 », « Drop 2 808 » et « Drop B ». Le test passe toutes les langues.
- **Point 9** : `drumsHeardStep` part du départ de la batterie donné par le moteur, la même valeur que la grille du Live. Sans moteur ou avec une valeur impossible, il revient à l'ancien calcul. Le test regarde la case dessinée, avec un moteur simulé.
- **Rapport et décisions** : hors du point 4, les affirmations contrôlables par lecture sont exactes. Non vérifiés : les chiffres de tests et l'origine des 2 rouges de `GestureBudgetTest`.

Verdict : 0 bloquant, 1 grave
