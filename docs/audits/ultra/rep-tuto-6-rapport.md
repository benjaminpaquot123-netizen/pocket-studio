# REP-TUTO-6 : rapport partiel (main rendue au chef, 2026-12-31)

Base : d59f1528b7 (REP-FILTRE), plus 8d251b2a97 (REP-RESTES-ECRANS), fusion 9a8678bd63. Code de ce rapport : 7d7e40166fe8ebe558a04f5964e3b200430ccb43.
Les 8 points ont leur code ou leur preuve et leurs tests ciblés verts. Tout est « tenté ». **La « Fin » de la fiche n'est pas jouée** : voir « Ce qui n'est pas vert ou pas joué ».

tests: *L31PlusTilesSeenTest *RepTuto6* *SimuConsignesTest
fichiers: app/src/benTest/java/com/pocketstudio/bentest/RecetteReprise.kt app/src/main/java/com/pocketstudio/app/mixer/AutomationCard.kt app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt app/src/main/java/com/pocketstudio/app/ui/AppRootTabAudio.kt app/src/main/java/com/pocketstudio/app/ui/AppRootTutoDoors.kt app/src/main/java/com/pocketstudio/app/ui/AppRootTutoLine.kt app/src/main/java/com/pocketstudio/app/ui/AppSpaces.kt app/src/test/java/com/pocketstudio/app/guide/L31PlusTilesSeenTest.kt app/src/test/java/com/pocketstudio/app/tuto/RepTuto6GraphTest.kt app/src/test/java/com/pocketstudio/app/tuto/RepTuto6ReachTest.kt app/src/test/java/com/pocketstudio/app/ui/RepTuto6AudioTest.kt app/src/test/java/com/pocketstudio/bentest/SimuConsignesTest.kt project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoKind.kt project-model/src/test/kotlin/com/pocketstudio/model/tuto/RepTuto6ModelTest.kt 

## Points de la fiche

1. Tuile de la page « + » (540×1170, 200 %) : rouge puis vert, `L31PlusTilesSeenTest#hindiSmallPhoneAt200WithTheTuto`.
2. « Enregistrer », Mode complet, 130 % × 200 %, message fermé : rouge puis vert, `RepTuto6AudioTest` (4 tests : français, allemand, néerlandais, après la ligne du tempo). Dans cet état, « Retour » devient une flèche à côté des onglets et les lettres des barres sont plafonnées. **Reste** : tant que la ligne du tempo est là (12 s, elle part seule), « Enregistrer » est hors d'atteinte ; il faudrait `TempoBanner.kt`, `UnderTopBar.kt` ou `ThumbBar.kt`, hors de ma liste.
3. `BenchAmeneesProfilesTest#theAmeneeIsReady[tuto:jersey_club:8 zh-CN foldable 200 pro]` : « déjà fait ». Rouge sur 8d251b2a97 seul, vert sur la fusion 9a8678bd63. Cause dans l'appli : le panneau repris était là, mais sans « Chapitres », sa tête ayant été repliée faute de place. Réparé par REP-FILTRE, c05a7b4562 (`TutoPanel.kt`, `ActionBar` ; commit trouvé par recherche dans l'historique, pas par un rejeu commit à commit). Pas rejoué en charge.
4. Courbe sur les trois quarts des mesures distinctes : rouge puis vert, `RepTuto6ModelTest#aCurveIsInPlaceFromThreeQuartersOfTheBarsAtBothDensities`.
5. Panneau déplié couché, « où dessiner » passe avant la consigne : rouge puis vert, `RepTuto6GraphTest#whereToDrawIsReadUnfoldedLyingDown`. **Reste** : panneau replié, « Partie « Drop » créée… » cache toujours la consigne jusqu'à « Lire » (essayé puis retiré par REP-FILTRE).
6. « Aller dans la partie » et « Mettre « Drop » dans le morceau » laissent le graphique en vue : rouge puis vert, `RepTuto6GraphTest` (3 tests).
7. (a) Parties ajoutées à la suite, couché : rouge puis vert, `RepTuto6ReachTest#everyPartIsAddedWithoutASwipeLyingDown` ; petit téléphone debout : vert d'emblée. (b) « Résonance » lue repliée : rouge puis vert, `#theKnobLeftIsReadOnTheFoldedLine`.
8. CMA-47 dit « touche trois fois le « + » de la ligne du Drop, pour lire « × 4 » » : rouge puis vert, `SimuConsignesTest#cma47_filterCurve`. Le test touche le « + » de la ligne du Drop lue à l'écran et vérifie × 2, × 3, × 4.

Mineur fait : une courbe « Par partie » vide ne retire plus « Mettre « Drop » dans le morceau » (`RepTuto6ModelTest#anEmptyCurvePerPartKeepsTheWayIntoTheSong`, rouge puis vert).
Mineurs pas faits : le graphique qui bouge de 1 à 2 courbes ; le même bouton à 128 parties.

## Test instable : cause trouvée

- Classe et méthodes : `com.pocketstudio.app.tuto.RepTuto6ReachTest#everyPartIsAddedWithoutASwipeLyingDown` et `#theKnobLeftIsReadOnTheFoldedLine` (tests neufs de ce lot).
- Reproduire : retirer `Thread.sleep(20)` de `tick()`, recopier une quarantaine de fois `@Test fun zzN() = addsInARow()` dans la classe, puis `scripts/bench/gradle-file.sh :app:testDebugUnitTest --tests '*RepTuto6ReachTest'`. Vu : 2 échecs sur 40 copies à un passage, 0 au suivant, puis 2 rouges à un autre. Seul et à froid, il est vert.
- Écarté : un défilement de l'appli interrompu ou à refaire. Une sonde a montré le défilement réussir chaque fois qu'il était lancé ; ma reprise en trois essais, inutile, est retirée.
- Cause : le tuto calcule la partie suivante sur `Dispatchers.Default` (`TutoController.kt:283`), en temps réel ; le test avançait en temps simulé et touchait avant la réponse.
- Réparation, dans les tests seulement : 20 ms de temps réel par pas (`RepTuto6ReachTest`, `RepTuto6GraphTest`), aucune vérification changée. Ensuite : 43 verts sur 43 en un passage, copies retirées depuis. Un seul passage de cette taille : à surveiller en charge.

## Tests du lot précisés après leur commit rouge

- `RepTuto6ReachTest`, `RepTuto6GraphTest` : l'attente ci-dessus.
- `RepTuto6AudioTest` : attend « Sauvegardé » avant de mesurer.
- `SimuConsignesTest` : la ligne du Drop se lit à l'écran ; la première version lisait le morceau d'avant « Recommencer ».

## Ce qui n'est pas vert ou pas joué

- Vert sur le code final : les 12 classes ciblées (`RepTuto6*`, `RepFiltreTutoTest`, `RepFiltreRowWordsTest`, `L31PlusTilesSeenTest`, `SpacesTest`, `Tour9AddKeepsPlaceTest`, `T9S4AddButtonsStayTest`, `F14AddPartsInARowTest`, `RepPageAudioReachTest`, `RepEtage1cAudioBigTextTest`).
- Vert juste avant le dernier nettoyage de `SessionScreen.kt` (reprise du défilement retirée), pas rejoué depuis : les tests CMA-47 de `SimuConsignesTest`, `com.pocketstudio.app.tuto.*` (le seul rouge était l'instable ci-dessus), les tests `tuto` de project-model.
- **Pas joué** : `SimuCma47EtatsTest` et la famille bentest entière, `tuto-sweep.sh`, les deux sièges, `garde-transverse.sh`, `:project-model:test` entier, `selftest.sh`, la relecture neuve, le pré-vol. Pas de `docs/lots/REP-TUTO-6.md`.
- Rouges hérités (fiche et rapport REP-FILTRE), pas rejoués ici : CountWordsTest ×2, test_portes_bases.py, `L31GuideMelodyInReachTest#frenchPhoneAt200`, `SimuBenjaminTest#p5` instable, `SimuConsignesTest#cma11_cut`, `#cma11_cutSmallScreen`, `#cma11_cutReferencePhone`.
