# Lot RESTES-C (correcteur, branche eq/restes-c, base ccr-80af1a1b-mn0wec 91f92c1d6)

La branche contient d'abord la fusion de `origin/eq/restes-a` (061ca3ad) : les fonctions du view model de REV-73 en dépendent.

| Défaut | État | Preuve |
|---|---|---|
| 1. REV-73 bouton (« Supprimer » une partie vide inutilisée) | fait | `SessionScreen.kt` (Structure : « Supprimer » à la place de « Vider ») et `TopBar.kt` (menu de la pastille de partie) ; rouge 2adb0fa2, vert 288308a9 (`RestesCRemoveSceneButtonTest`) ; captures `app/screenshots/restes-c/structure_remove_scene.png`, `topbar_remove_scene.png` regardées en entier (70426c07) |
| 2. Fin REV-1 : `start()` hors du fil d'interface | fait | `AppRoot.kt` (`SoundOpener`, ouverture du son sur le fil de `StreamSwitch`, suite sur le fil principal) ; rouge 0cfea772, vert 30ee74f3 |
| 3. `mixerVisit` et état de vue écrits par un effet | fait | `AppRoot.kt` (`rememberMixerVisit`, `LaunchedEffect`) ; rouge fc61efbe, vert f989123d |
| 4. Annuler juste après le remplissage des pads Live | fait | `RhythmViewModel.fillLivePads` passe par `editEverywhere` ; rouge 2ddb41c1, vert b7d4efec (`RestesCFillLivePadsTest`) |
| 5. `drawPreview` ne parcourt que les passages visibles | fait | `TimelineScreen.kt` (`previewPasses`) ; rouge b817df33 (« 4096 passages parcourus pour un écran »), vert a3953644 (`RestesCPreviewPassesTest`, comparé passage par passage à l'ancienne boucle) |
| 6. « Un projet vide que j'ai renommé reste dans Mes projets. » | fait | `ProjectCatalog.isUntouched` : un nom autre que « Nouveau projet » / « Mon projet [N] » compte comme touché ; rouge b8de6206, vert c77724b8 (`ProjectCatalogTest.aBlankProjectTheUserRenamedIsTouched`) |
| 6. Test `PadClock` | fait | `PadClockTest` (4 tests), c66f0322 |

Reste hors liste : `ProjectsViewModel.blankBeforeTheNewKick` compare encore sans le nom (anciens projets vides) ; `KoreanRegisterTest` (project-model) rouge à cause de `ko/restes.json` venu de RESTES-A (« Partager » renomme…), hors de ce lot.

Tests de fin : tests ciblés verts ; tests `*Timeline*`, `OldBlankProjectTest`, `ProjectsSafetyTest` verts ; `shards.py selftest` et `policy` OK ; 0 lien symbolique ; self-test du banc vert (382 verts, 0 rouge, 166 sautés).

Relecture neuve (sous-agent) : rien de grave. Détails acceptés : course très brève sur un aller-retour arrière-plan / premier plan pendant l'ouverture du son (`AppRoot.kt` `SoundOpener`) ; plafond de 4096 passages retiré quand le zoom est connu (borné par la largeur de l'écran) ; le numéro de visite du Mixeur change à la sortie ; `canRemoveScene` lu sans abonnement (se met à jour avec la partie courante).
