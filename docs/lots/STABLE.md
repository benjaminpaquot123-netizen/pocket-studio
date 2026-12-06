# Lot STABLE (2026-12-03, eq/stable)

État : bloqué (aucun des trois rouges ne se reproduit sur la machine ; rien corrigé dans l'appli).

## D3 : plantage Compose (SlotTable) en fermant l'activité
- Test ajouté : `ProjectSwitchLoopTest.enduranceRoundsThenClosingNeverCrash` (commit 17ca9428) : les tours de la nuit
  (projet ouvert depuis « Mes projets », lecture, boucle de partie, pads du Live, arrière-plan puis retour, rotation),
  puis l'appli fermée sans avaler l'erreur (`HumanTester.closeApp`).
- Résultat : vert (166 s). Pas de rouge en JVM, donc pas de « rouge: » ni de correctif (pistes non prouvées :
  drapeaux Compose `isLinkBufferComposerEnabled`, préchargement pausable de LazyColumn, dans MainActivity).
- Il faut un rouge reproductible : émulateur (EnduranceTest, androidTest) ou artefact de la nuit avec le geste exact.

## ScenariosVraisEcrans « aucun autre projet visible » et Coquille2Seat p5
- 20 passages de suite (`--rerun`), téléphone + tablette + les 4 tests p5 : 20/20 verts (journal : scratchpad loop/summary).
- Lecture de l'artefact CI 898 : l'échec est dans la variante tablette ; le modèle tenait les deux projets
  (loading=false, busy=false), l'écran n'en montrait qu'un : l'état collecté par l'écran était en retard sur le modèle.
- Cause : non trouvée. Le rouge ne vient qu'en CI, au milieu des autres classes du même lot parallèle (shard) :
  à chercher en rejouant le shard entier, pas la classe seule. Piste : `collectAsStateWithLifecycle` (AppRoot) en pause
  quand l'activité Robolectric n'est pas STARTED ; non prouvée, donc rien changé.

## Captures qui changent toutes seules
- Tour6GuideCoquilleLook, NavScreenshot, RemixChantier10 : deux enregistrements de suite donnent des fichiers
  identiques (0 différence). Trois captures diffèrent de celles du dépôt (nav/guide_ready, launch, launch_simple) :
  périmées, non réenregistrées (consigne), remises en l'état.
