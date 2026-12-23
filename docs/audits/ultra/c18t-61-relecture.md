relu : 7d734da208c734909ac034502306b1b86f3addd6

Le code a été lu et rejoué à 2a3349c8. Depuis, aucun code de l'appli ni du modèle n'a changé : seulement des tests, une phrase de décision et les textes du lot. `git diff 420c88c6 7d734da2` est lu en entier : `C18t61SecondPartTest.kt` (neuf), deux tests de plus dans `C18t61RollTest.kt`, un dans `C18t61UndoTest.kt`, le rapport.

Relecture du lot C18T-61 par un relecteur neuf, qui n'a pas écrit ce code. Aucun gradle ni script du projet lancé, aucun écran regardé. Les calculs ont été rejoués hors du dépôt, sur les fichiers des commits nommés.

## Ce qui a été relu

- En détail : `History.kt`, `NoteEdits.kt`, `SimpleMelody.kt`, les tests `C18t61*`, la décision et le rapport.
- Pour les conséquences : les appels dans `PianoRoll.kt` et `RhythmViewModel.kt`, hors de la liste du lot.

## Constats

1. **Moyen, ouvert : « Coller » peut enlever la dernière note de la mesure copiée.** `NoteEdits.kt:151` (`toClipboard`) compte maintenant une seule mesure quand la dernière note déborde ; `PianoRoll.kt:188` (`pasteBarInSight`) propose alors la mesure suivante, et `PianoRoll.kt:239` (`pasteReplacing`) enlève la note qui y sonne encore à la même hauteur. Rejoué : avec 1, 1,3 ou 2 mesures en vue, la note du pas 12 disparaît ; avec 4 en vue, la mesure 3 est proposée et rien ne se perd. Avant le lot, aucune perte dans ce cas.
   Jugé acceptable ici : la phrase d'acceptation C18-rythme-156 impose la mesure suivante, l'effacement est dans un fichier interdit au lot, un ↶ rend la note, et le rapport le dit (point 1). À confier à un lot qui tient `PianoRoll.kt`.
2. **Mineur, ouvert et écrit : « Couper » entre deux boutons.** `History.kt:84` : un bouton, un second, « Couper », puis les deux boutons, le tout en moins de 600 ms : un seul ↶ défait tout, « Couper » compris. La phrase de décision, fausse à 2a3349c8, est maintenant juste.
3. **Mineur, ouvert et écrit : trois boutons autour du départ d'une prise.** `History.kt:128` (`commitFrom`) : l'annulation peut garder une étape de trop ; le départ reste atteint. Quasi théorique.
4. **Mineur, réparé :** le commentaire de `C18t61ModelTest.kt` est revenu au-dessus de son test.
5. **Mineur, texte du rapport :** il dit « ● Enregistrer », une touche, arrêt. Le test touche bien « ● », l'arrêt et « Garder », mais il joue la note par `synthNoteOn` et change de partie par `selectScene` (`C18t61SecondPartTest.kt:40` et `:65`), sans toucher ni le clavier ni l'écran. Ce sont les fonctions que ces gestes appellent ; la preuve tient, la phrase dit un peu trop.

## Les tests ajoutés côté appli

- Seconde partie : prouve son chemin. Deux prises par l'appli, puis ce que joue chacune des trois parties ; la troisième, sans prise, garde la première mélodie. Lu dans le projet, pas écouté.
- Accord tenu : prouve son chemin (le bouton dit « mes. 3 » ; « mes. 2 » avant la seconde correction, message lu). Il était juste avant le lot : c'est un garde du grave de la première relecture.
- « Humaniser » : prouve son chemin. Le hasard ne le rend pas instable : même calcul rejoué 100 000 fois, 0 rouge avec le code du lot, 95 % de rouges avec l'ancien.
- Deux courbes : prouve son chemin (après deux ↶, un bouton restait à 0,1 ; message lu). Il vérifie qu'une courbe est née, pas les deux.
- Témoins : `control_aDragIsUndoneInOneTouch` passe par la même fonction, élargie à plusieurs boutons, avec les mêmes gestes et la même attente ; les autres n'ont pas bougé. Le nouveau, `control_oneTakeIsHeardInEveryPart`, garde la règle ancienne (une seule prise s'entend partout).
- « Rejeu impossible » : vrai pour l'essentiel. Le défaut vient d'une recherche dans le code, avec un test du modèle. Le banc saurait faire les gestes, mais pas juger : son texte du son nomme la partie jouée, pas les notes, et la ligne du temps dessine la scène de chaque piste sans texte lisible par le banc.

## Ce qui tient

- Rouge puis vert, rejoués pour `C18t61ModelTest` : 9 échecs sur 14 avant le lot, 3 sur 18 avant la seconde correction, 18 sur 18 verts à 420c88c6.
- Annuler et rétablir : 2 × 400 000 suites de gestes au hasard, ancienne et nouvelle versions comparées. Le départ est toujours atteint, ↶ puis ↷ rend le même état, un bouton seul se comporte comme avant, jamais plus d'étapes qu'avant, aucun geste avalé après 600 ms de silence.
- Coller et dupliquer (`NoteEdits.kt:118`, `laid`) : 200 000 clips au hasard, aucun écart. Un accord tenu 4 mesures compte bien pour 4 : le grave de la première relecture est réparé.
- `SimpleMelody.kt:22` et `:58` : rien trouvé à la lecture.

## Le rapport, comparé aux journaux

- Conformes : 5 rouges sur 10 côté appli, 1728 tests et 1 rouge (`I18nCatalogTest`, 7 clés de home, record et ultra1_export), garde de 48 classes et 754 tests avec ses 2 rouges, self-test 391 verts, 0 rouge, 168 sautés.
- Conformes aussi : 8 rouges sur 15 avec le modèle d'avant le lot, 2 sur 15 avec celui d'avant la seconde correction (les deux nommés), construction verte à la tête.
- Une seule inexactitude, le constat 5. Une précision : la course des 1728 tests finit à la minute du commit 2a3349c8, elle est donc partie juste avant lui.

## Pas vérifié

- Les tests côté appli n'ont pas été rejoués ; leur vert vient des journaux du lot. Celui de la tête ne donne pas de nombre, et celui des 8 rouges n'en nomme plus que 2 ; les 6 autres sont déduits.
- Que les 2 rouges de la garde soient hérités, et que C18T-10 répare celui du clavier ; que le self-test ait tourné sur 21ac48f3 (le journal lu ne nomme pas le commit).
- C18-rythme-82 par une vraie prise au micro ou au clavier, ni à l'oreille.

Verdict : 0 bloquant, 0 grave
