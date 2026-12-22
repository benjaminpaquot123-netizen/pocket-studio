# Relecture neuve du lot REP-T17-ANNULER
Relu : ef8f8217df0e6a2b180018a213d3f9fee01cef31

Relecteur : un sous-agent neuf, en lecture seule, qui n'a pas écrit le lot. Deux passages. Le correcteur a recopié ses constats ici.

## Passages
- Premier, sur `59f59ed34` : 0 bloquant, 1 grave. « Vider » d'une courbe ouverte depuis un bouton : le message et « Annuler » étaient cachés derrière la fiche « Automatiser ».
- Second, sur `ef8f8217d` : la fiche se ferme avant le message, un test le garde. Grave levé.

## Non vérifié par le relecteur
Rien n'a été joué : ni test ni capture. Restent à voir à l'écran : la place réelle des messages, le grand texte, la rotation, l'arrêt audible des pads par « ■ Tout ».

## Mineurs
1. T17-40, certain : une courbe créée le long du morceau et encore vide, puis « Vider » : « Courbe effacée. » alors que rien n'était dessiné ; elle repasse en mode boucle. Pareil dans le Mix. Pour redessiner après « Vider », il faut rouvrir la fiche.
2. T17-38, certain, hors liste : cocher une partie dans la fiche de la piste (`guide/TrackSheet.kt:515`) : message derrière la fiche.
3. T17-38, certain : une partie répétée dans le morceau donne la même phrase (`RhythmViewModel.kt:3874`), sans dire laquelle.
4. T17-31, certain : « Écouter seul » depuis la fiche d'un pad (`AppRoot.kt:3607`, `rhythm/KitAndPadSheets.kt:249`) : message derrière, lu à la fermeture.
5. T17-31, supposé : « Ce son ne joue pas dans « X » » peut être faux si la partie montrée contient le son sans être dans le morceau (`RhythmViewModel.kt:10800`).
6. T17-44, certain : son choisi dans la fiche d'un pad pendant « Écouter seul » (`KitAndPadSheets.kt:254`) : message et « Annuler » derrière.
7. T17-44, cosmétique : le même son reposé dit « « Kick » … à la place de « Kick » » (`RhythmViewModel.kt:2326`).
8. T17-43, en partie ancien : tant qu'une suppression peut s'annuler, `FavoriteRemoved` montre aussi tout autre message, avec un « Annuler » qui ramène le son gardé (de même `AppRoot.kt:4640`).
9. T17-43, ancien : la croix du navigateur des couches (`guide/TrackSheet.kt:776`) ne supprime rien.
10. T17-39, hors de la phrase : « Vider dans la partie … » (`synth/TrackBar.kt:240`) efface les notes sans rien dire.
11. T17-57, ancien et voulu : la petite barre « Fait… · Annuler » reste au pied du Live 2,5 s (`AppRoot.kt:4628`).
12. T17-57, supposé : la place de la carte n'est pas remesurée à la rotation (`NoticePlace`).
13. T17-96, supposé : « Tes sons » se dit pour tout son posé sur un pad, peut-être aussi un son posé par le tuto (`RhythmViewModel.kt:7886`).
14. Tests, comparés à `da18b3a5f` : exigence gardée. T17-31 appelle l'action du bouton, T17-56 fait défiler d'abord, T17-40 compte les « Annuler » courts. Le nouveau test T17-40 annule par le modèle, pas par le bouton ; la courbe vide n'est pas testée. Le test de T17-81, retiré de la fiche, reste dans le fichier.

Verdict : 0 bloquant, 0 grave
