# Correctif P4b : « Mes projets » vide après 20 s de chargement

Branche `eq/correctif-p4b-projets`, partie de `eq/paquet-p4b` (b87ceef2).

## Défauts
1. CI 46707717312, shard 3/6 : `ScenariosVraisEcransTabletteTest#theSongIsLeftWhilePlayingForAnotherProjectThenComesBackIntact`, « aucun autre projet visible dans « Mes projets » » (Scenarios.kt:1862). Troisième fois en un jour.
2. `ProjectSwitchLoopTest.twentyFiveProjectSwitchesNeverCrash` rouge en local chez un autre (« no project_p-… on: … Mes projets … »).

Phrase utilisateur : « en revenant sur Mes projets, mes autres projets sont toujours là ».

## Cause : l'appli, pas le test
- En CI, le test rouge a duré 20,8 s, contre 3,9 s pour le même test sur téléphone dans la même CI.
- `ProjectsViewModel.init` attendait `ClosingSaves.awaitIdle(10 s)` puis `TakeVault.app.awaitIdle(10 s)` avant de lire quoi que ce soit. Ces attentes servent seulement au ménage du premier projet inutilisé.
- Le `refresh()` de l'écran passe dans la même file, derrière ce travail. Tant qu'une sauvegarde de fermeture ou une prise traînait, l'écran restait jusqu'à 20 s sur « Chargement de la liste… ».
- 20 s, c'est exactement la limite d'attente du pilote `tags()` (de5907a9f) : le scénario lisait donc une liste encore vide.
- Sur une machine de CI chargée, la sauvegarde de fermeture du morceau qu'on quitte en pleine lecture est lente. Les 20 s se remplissaient, d'où un rouge qui va et vient.
- Le défaut 2 suit le même chemin : on bascule de projet, puis on revient sur « Mes projets ». `reachTag` attend la fin du chargement, puis ne trouve pas la ligne.

## Correction (appli)
- `ProjectsViewModel.init` publie la liste des projets et la corbeille tout de suite, juste après le ménage rapide.
- Seul l'effacement du premier projet inutilisé attend encore les sauvegardes. `loading` reste vrai jusqu'à la fin de ce ménage, donc l'invariant de `UnusedStarterTest` tient.
- Le premier projet qui peut encore être effacé n'apparaît jamais dans cette liste anticipée (nouveau `CurrentProject.pendingStarter`, fichier dépôt de l'écran).
- La liste est relue après cet effacement.
- Aucun délai ajouté, et le test n'a pas changé. Il attend un état observable : la roue de chargement disparaît dès qu'une liste est affichée.

## Preuve
- Rouge (1fc3f6bf) : `ProjectsListWhileSavesCloseTest` garde une sauvegarde de fermeture en cours. Résultat : `ProjectsUi(projects=[], loading=true…)` au bout de 3 s.
- Vert (d4428c90) : l'autre projet est listé pendant que la sauvegarde tourne. Les 37 tests `app/src/test/.../projects/*` sont verts.
- Boucles de 10 tours et classe `ScenariosVraisEcransTest` : voir le bas du fichier.

## Commits
- 1fc3f6bf rouge: project list waits for closing saves before showing
- d4428c90 vert: project list waits for closing saves before showing
