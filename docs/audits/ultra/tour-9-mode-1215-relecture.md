# Relecture neuve : lot MODE-1215 (tour 9)

Relu : 62d51030c

Relecteur : sous-agent neuf, n'a pas écrit le code. Diff relu : `git diff 79d463d91 62d51030c` (3 fichiers).

- ModeChoice.kt : BackHandler { close() } dans la fenêtre, inscrit après celui du studio, donc il passe en premier ; Retour ferme la fenêtre sans quitter le studio.
- AppRoot.kt : la fenêtre se ferme quand startingNew devient vrai et ne s'affiche pas par-dessus l'écran de départ ; modeSwitchOpen compte dans sheetOver, comme les autres fenêtres.
- Tests : les deux échouaient avant le correctif pour la bonne raison, verts après.

Mineurs (notés, pas bloquants) :
- theSheetNeverOutlivesTheStudio touche plus_home sous la fenêtre ouverte : chemin du robot, pas d'un doigt.

Verdict : 0 bloquant, 0 grave
