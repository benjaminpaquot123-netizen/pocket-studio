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

## Deuxième cause, trouvée en boucle
- Première correction (d4428c90) : 9 tours verts sur 10. Le tour 7 était rouge, sur tablette, en 8 s.
- La liste anticipée était lue à la création du modèle, avant que le scénario écrive son autre projet. Le `refresh()` attendait ensuite derrière le ménage, jusqu'à 20 s. La liste affichée était donc périmée.
- Dans le test des 25 bascules, l'écran « Mes projets » se dessinait parfois sur un modèle déjà effacé (activité reconstruite deux fois). Il ne demandait jamais la liste, d'où « Chargement » pour de bon (défaut 2).
- Cette demande perdue vient d'AppRoot (hors de ma liste de fichiers) : à regarder par un autre lot.

## Correction (appli, version finale)
- L'attente des sauvegardes de fermeture (2 × 10 s au plus) se fait hors de la file, dans la portée qui survit au modèle.
- La liste est lue à la fin du démarrage du modèle, puis à chaque `refresh()`, tout de suite.
- Le premier projet, qui peut encore être effacé, n'est pas listé et `loading` reste vrai jusqu'à la fin du ménage. L'invariant de `UnusedStarterTest` tient, même sur les chemins d'erreur.
- Hors liste : `CurrentProject.kt` (dépôt de l'écran) gagne `pendingStarter`.
- Scénario (Scenarios.kt) : il attend qu'un autre projet connu s'affiche (état observable, 20 s au plus) avant de le lire. Aucune pause fixe.

## Preuve
- Rouge 1fc3f6bf, puis vert d4428c90 : la liste s'affiche pendant une sauvegarde de fermeture.
- Rouge e5926daf, puis vert a23ab847 : un projet écrit après l'ouverture de la liste est listé pendant que le premier projet attend. Une liste s'affiche aussi sans aucune demande de l'écran.
- Boucle de 10 tours (25 bascules, scénario téléphone, scénario tablette) : 10 verts sur 10.
- Les 39 tests `projects/*` et les classes `ScenariosVraisEcransTest` et `ScenariosVraisEcransTabletteTest` entières : 83 tests verts.
- Relecture neuve : rien de grave. Ses petits points sont corrigés :
  - `loading` sur les chemins d'erreur ;
  - une attente qui échoue ne laisse plus « Chargement » ;
  - le test se range derrière lui.
- Restent deux points acceptés :
  - un ménage peut garder le modèle 20 s après son effacement ;
  - une sauvegarde qui démarre juste après l'attente n'est pas attendue (fenêtre déjà là avant).

## Commits
- 1fc3f6bf rouge: project list waits for closing saves before showing
- d4428c90 vert: project list waits for closing saves before showing
- c298e5e8 docs: P4b fix report (in progress)
- e5926daf rouge: project list read once, stale while the first project waits
- a23ab847 vert: project list read once, stale while the first project waits
- 29d02a6c review: projects loading never ends before the first project's clean-up

## Correctif 2 (CI 46727126553, tranche 2/6)

- **Rouge** : `Coquille2SeatTest#p5_aProjectsListStillLoadingIsWaitedForBeforeItsRowIsTouched` et `#p5_aProjectsListHeldInRealTimeIsWaitedFor`, « the list is not held, nothing is proven » ; reproduit en local (2 tests, 2 échecs).
- **Cause** : depuis le correctif 1, le modèle lit la liste dès sa création. Le crochet `beforeOperationForTest`, posé après, ne retient que la lecture suivante ; la liste déjà affichée, « Chargement de la liste… » n'apparaît plus (il ne s'affiche que liste vide).
- **Choix** : côté test. `ProjectsViewModel.listNotReadYetForTest()` remet le modèle dans l'état d'un modèle tout juste créé (liste pas lue, « chargement ») ; les deux tests l'appellent avec le crochet, puis ouvrent « Mes projets ». La lecture demandée par l'écran passe par le crochet (600 ms ou 40 s) : la liste est réellement tenue, l'assertion reste entière. L'appli ne change pas (pas de « chargement » à chaque ouverture de l'écran).
- **Relecture neuve** : OK ; risque d'instabilité relevé (une opération déjà en cours pouvait relire la liste par-dessus l'état forcé) : le forçage passe par la file des opérations, dans l'ordre, sans le crochet. Classe Coquille2 rejouée : 11 verts.
- **Commits** : 9ee9a9ea (vert ; pas de test neuf, le rouge est celui des deux tests existants), puis « Fresh review of correctif P4b-2 ».
- **Tests** : les 2 tests visés verts ; `Coquille2SeatTest` 12 (11 verts, `drive` sauté comme toujours) ; `ProjectsListWhileSavesCloseTest` 3 verts ; `ScenariosVraisEcransTabletteTest#theSongIsLeftWhilePlayingForAnotherProjectThenComesBackIntact` vert ; `ProjectSwitchLoopTest.twentyFiveProjectSwitchesNeverCrash` vert.
