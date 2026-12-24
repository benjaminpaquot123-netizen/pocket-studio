# Relecture C18T-67

relu : 07ebe0c02584b6529db9d53613ef2a0977eb757a

## Méthode

Relecteur neuf, lecture seule de `b6317ebaa..ddf822e8b` (880d59e92, 956ba0342, adb4ef520, ddf822e8b) : le diff, les appelants dans l'appli, la comparaison avec `Engine.cpp` pour 320, et les tests face à leur phrase. Aucun test lancé, aucune écoute, aucun rendu : les constats viennent du code. `MODEL` = `project-model/src/main/kotlin/com/pocketstudio/model`, `APP` = `app/src/main/java/com/pocketstudio/app`.

## Défauts

- C18-rythme-394 : **tenu** (notes, 303, batterie). La case se compte depuis la dernière chose jouée ; plus long que la case, elle garde les dernières mesures jouées. Les cases audio au micro ne sont pas couvertes (constat 3).
- C18-rythme-25 : **tenu**. La fenêtre finit toujours sur la mesure de la dernière note, 8 mesures au plus. Exception très rare au-delà de 512 notes (constat 5).
- C18-rythme-190 : **tenu** pour « Fin », « Fondu de sortie », les fondus dessinés d'une pente et ceux repris depuis un palier à 0,2 ou moins. Un palier plus haut est le niveau du morceau : choix écrit dans `docs/decisions/c18t-67.md`. Restent des dessins irréguliers (constat 1).
- C18-rythme-320 : **tenu** pour le réglage touché. Même calcul que le moteur (`step - sceneStart_`, modulo `loopSteps`) ; seul un départ, un échange de scène ou une rangée entière fait repartir la courbe. Une courbe jamais touchée reste à part (constat 2).
- C18-rythme-414 : **tenu**. Un morceau déjà commencé ne se coche pas seul ; y changer ensuite le son de la première piste ne coche pas non plus (choix écrit).
- C18-rythme-432 : **tenu**. La boucle est répétée jusqu'au bout des 4 mesures, en 5/4 aussi. Exception : notes cachées (constat 6).

## Dernière correction (956ba0342..ddf822e8b)

`backAfterFade` remonte maintenant la descente en une seule boucle et traverse les paliers à 0,2 ou moins. Pas de régression trouvée dans les cas courants : le palier du bas est toujours à 0,2 ou moins quand la fonction agit, donc encore traversé ; le palier à 0,7 reste le niveau du morceau ; les points laissés après la fin sont lus comme avant. Par lecture, le nouveau test échoue bien sur l'ancien code (niveau 0,2, fin 0,1 : rien ne changeait).

## Constats restants

1. **Mineur, neuf** : `MODEL/Performance.kt:507-521`, `backAfterFade`, fondus dessinés de façon irrégulière.
   - Un petit rebond près du silence (1 → 0,18 → 0,19 → 0,05) arrête la remontée à 0,19 : la prise ajoutée est presque muette. Seul un palier exactement plat est traversé.
   - À l'inverse, un morceau tenu exprès à 0,2 ou moins après un début plus fort, puis fondu à 0, voit sa prise revenir au niveau du début : effet de la dernière correction, conforme au choix écrit.
2. **Moyen, ancien** : `MODEL/Performance.kt:383` et suivantes, `writeTake`. Une courbe « Sur toute la partie » jamais touchée pendant la prise n'est pas réécrite : si la prise commence au milieu de sa boucle, ou si une piste lancée seule crée une partie, elle repart à chaque partie et diffère de l'entendu. Lu comme hors de la phrase 320 (« jusqu'à mon geste ») ; avec une lecture plus large, 320 serait « en partie ».
3. **Moyen, ancien, hors de la fiche** : `MODEL/LiveCells.kt:87`, `micCut`. Chanter dans une case au micro puis attendre plus que la case : la coupe se compte depuis la fin du micro, le début chanté part.
4. **Mineur, neuf** : `MODEL/LiveCells.kt:194-195`. Case de 16 mesures, dernier coup un cheveu avant la 17e barre, finie plus tard : le coup se replie sur le premier pas, et disparaît si la même piste y a déjà un coup.
5. **Mineur, ancien** : `MODEL/LiveCells.kt:205` et `MODEL/PlayedMemory.kt:206`. Au-delà de 512 notes, ce sont les plus récentes qui partent.
6. **Mineur, ancien** : `APP/synth/TakeLoop.kt:28`. Une boucle raccourcie à une mesure avec des notes cachées n'est pas répétée avant ● : un trou peut rester.
7. **Mineur, ancien** : les prises ajoutées après un fondu avant ce lot restent très basses.

## Tests

- Chaque test vise sa phrase au niveau du modèle ; 394 a aussi un test de bout en bout dans l'appli. Manque le bout en bout pour 25, 190 et 320.
- `LiveCellsTest` : un témoin que la fiche disait « à garder vert » a été modifié ; son ancienne attente contredisait la phrase 394, c'est justifié.
- Non vérifié : la comparaison du son de la première piste après sauvegarde et rechargement (414).

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de ddf822e8b2 à 07ebe0c025. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-67-rapport.md`).

Verdict : 0 bloquant, 0 grave
