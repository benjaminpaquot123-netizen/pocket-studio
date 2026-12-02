# Lot SCEN-TAB : rapport (branche eq/lot-scen-tab, 2026-12-02)

Défaut : CI 46827691088, shard 4/6, `ScenariosVraisEcransTabletteTest#theSongIsLeftWhilePlayingForAnotherProjectThenComesBackIntact`.
L'erreur est « aucun autre projet visible dans « Mes projets » ». Les projets connus sont `autre_robot` et `nav-test-…`, mais seul le projet ouvert s'affiche. Le test est rouge au premier passage et vert au rejeu du shard.

## Verdict : **bloqué, cause introuvable** (rien de commité dans l'appli ni dans les tests)

## Ce qui a été essayé : rien ne reproduit l'échec
- Le test seul, en local : vert.
- Le test sous charge (6 processus qui prennent tout le processeur) : vert.
- `autre_robot` vieilli, pour qu'il ne soit plus en tête de liste : vert.
- La fabrique de ViewModel par défaut qui garde une ancienne Application : écarté. AppHarness ne force sa propre fabrique que pour `launchChoice` et `noProject`.
- La pompe Compose (`AndroidUiDispatcher.scheduledTrampolineDispatch`) forcée bloquée en plein test : vert. L'état du modèle de « Mes projets » contient `autre_robot` dès 1 s environ ; les `refresh` passent à 817 ms et 2109 ms.
- **Shard 4 entier, dans l'ordre exact de la CI** (154 classes, `-Pshard.classes`) : 154 classes vertes, et la cible passe en 4,058 s.

## Ce que dit le message de la CI
L'écran affiche seulement la ligne du projet ouvert. Donc `ProjectsViewModel.state.projects` ne contenait que lui, ou l'écran n'a pas été recomposé après la mise à jour. Or `catalog.list()` liste `autre_robot` dès que `project.json` existe, et le test l'écrit avant d'ouvrir « Mes projets ».

## Pistes non testées, pour la suite
1. `scheduledFrameDispatch` d'AndroidUiDispatcher resté bloqué par une classe précédente. Les lignes d'une LazyColumn ont besoin d'une frame de mesure. `BenchPristine.reviveComposePump` relance les drapeaux avant chaque test, mais un blocage en plein test n'est pas couvert.
2. L'activité sous STARTED : `collectAsStateWithLifecycle` (AppRoot.kt:911, hors liste) n'enverrait plus les nouveaux états.
3. La file du modèle (`operations`, un seul ouvrier) tenue par une opération longue laissée par une classe précédente. Exemples : une suppression ou une duplication qui attend `ClosingSaves`, ou le ménage du premier projet qui attend jusqu'à 10 s. Le `refresh` de l'écran passerait alors après les 20 s du test.

Pour avancer, il faut une trace de l'état du modèle **sur la CI** elle-même. Exemple : faire imprimer à `quitterEnJouant` (`app/src/benTest/.../Scenarios.kt`, hors liste) `ProjectsViewModel.state` et l'opération en cours de la file au moment de l'échec. Ou proposer Fable sur ce sujet.
