# Lot C18T-71 : changer la mesure et la boucle (rapport)

Branche `eq/c18t-71`, partie de `eq/c18t-45` 71782fe1, avec `eq/c18t-81` 5e5765ab3 fusionnée (6a6e9bb39). Rouges e7cca5f30, 74dc02d20, b1b9af837 ; verts 43ea9c7aa (mesure), 0d00b1a81 (pads), 69b7df171 (parties, copies, « Drop 808 »). Puis, sur les constats de la relecture, trois paires rouge puis vert, vertes en bd1afdc80 (temps travaillé dans la mesure essayée, boucle agrandie), 373c8cfa3 (case vidée) et 253bcbeef (case copiée). Tout est « tenté » : pas encore constaté par un testeur neuf.

- Tentés : les 12 défauts de la fiche, dont **C18-rythme-174 en partie**, et le reste « Drop 808 » (174 : trois endroits interdits à ce lot, plus bas). Déjà faits : aucun. Clés orphelines du lot : aucune, aucun texte ajouté.
- Rouge prouvé avant réparation, côté modèle : 25 tests sur 49, les 24 autres sont des témoins ou des gardes. Deux tests ajoutés dans le commit vert (parties faites par la grille du Live et par le Guide) : rouges avec les anciennes lignes `Scene()` de `LiveCells.kt` et `GuideActions.kt`, verts avec les nouvelles.
- Côté appli : les 5 tests de `C18t71GesturesTest` sont rouges avec les anciens fichiers du modèle, verts avec les nouveaux.
- « Drop 808 » tout court se lisait déjà dans la langue de l'appli (808 y passait pour un numéro de partie). Ce qui restait en français, et qui est réparé : « Crash 808 », « Drop 2 808 » et les autres noms de cette famille.
- Ancien projet ouvert puis enregistré sans changement : `C18t71MetreTest#aProjectWithoutTheMemoryIsReadAndWrittenUnchanged` et `C18t71ScenesTest#aProjectWithAFillIsReadUnchangedAndReadBackTheSame`. Projet neuf relu à l'identique : `C18t71MetreTest#aProjectSavedInTheMetreTriedIsReadBackTheSame`.

## Lignes voulues dans des fichiers interdits (C18-rythme-174 en partie, « Drop 808 »)

En 3/4, 5/4, etc., une partie neuve créée par le premier de ces chemins peut encore durer 16 pas (déduit du code). Dans les deux autres, la partie ajoutée est aussitôt remplacée par une copie : aucun défaut vu, lignes à prendre par cohérence.
- `app/src/main/java/com/pocketstudio/app/live/LiveRemixCells.kt:271` : `p.allScenes.let { all -> all + List((scene + 1 - all.size).coerceAtLeast(0)) { p.newScene() } }`. `newScene` est `internal` dans `Scenes.kt` : ce lot devra aussi la rendre publique (retirer `internal`) et l'importer.
- `project-model/src/main/kotlin/com/pocketstudio/model/PartIntents.kt:146` : `val slots = syncScenes().let { p -> p.copy(scenes = p.allScenes + List((to + 1 - p.allScenes.size).coerceAtLeast(0)) { p.newScene() }) }`
- `project-model/src/main/kotlin/com/pocketstudio/model/PartIntents.kt:419` : `val list = synced.allScenes + List((slot + 1 - synced.allScenes.size).coerceAtLeast(0)) { synced.newScene() }`

`app/src/main/java/com/pocketstudio/app/ui/TopBar.kt`, `storedSceneLabel`, après la ligne `ENERGY_SUFFIX` : `if (shown.endsWith(" 808")) return storedSceneLabel(shown.removeSuffix(" 808")) + " 808"`. « Drop 808 » y est déjà reconnu. Sans cette ligne, hors du français, « Renommer » validé tel quel depuis la barre du haut enregistre le nom traduit de « Crash 808 » ou « Drop 2 808 » : la partie devient un nom tapé et ne suit plus la langue. L'affichage, lui, est réparé partout.

## Limites

- Boucle agrandie pendant l'essai d'une mesure, puis mesure changée sans l'avoir raccourcie : les coups que la mesure avait laissés de côté ne reviennent pas (gravité moyenne, choix écrit dans la décision ; les remettre changerait la boucle agrandie). Raccourcir avant de changer de mesure les rend, sauf si on a changé quelque chose dans les mesures ajoutées.
- Boucle très longue (plafond de 256 pas) retouchée dans une mesure essayée, puis passée par une troisième : elle peut perdre des mesures ; les coups au-delà restent enregistrés, mais ne s'entendent plus (mineur).
- À voir par un autre lot, déduit du code et non rejoué : `TutoChecks.kt:2189` compare `it.drums == crash` en entier. Une scène « Crash » passée par une autre mesure porte `metreBefore`, n'est plus reconnue, et une deuxième peut être créée.
- Choix écrits dans `docs/decisions/c18t-71.md`, dont la ligne datée qui précise DECISIONS.md:813.
- Fin de lot : sur 253bcbeef, `:project-model:test` entier, 2219 tests, 1 rouge hérité ; anciens tests ciblés de l'appli et tests du lot, 641 tests, 0 rouge ; garde transverse : 48 classes d'appli, 757 tests, 0 rouge, sa partie langues rouge par le même rouge hérité ; self-test complet : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés (tests de sièges, qui se sautent hors d'un tour).
- Rouge hérité, annoncé dans les consignes, non réparé : `I18nCatalogTest#noTranslationIsLeftUnused` (15 traductions orphelines d'autres lots).
- Rien n'a été écouté ni regardé à l'écran : aucun écran n'est modifié, les preuves portent sur les pas, les longueurs et les noms.

tests: *C18t71GesturesTest
fichiers: app/src/test/java/com/pocketstudio/app/rhythm/C18t71GesturesTest.kt docs/decisions/c18t-71.md project-model/src/main/kotlin/com/pocketstudio/model/LiveCells.kt project-model/src/main/kotlin/com/pocketstudio/model/Project.kt project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideActions.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t71MetreTest.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t71PadsTest.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t71ScenesTest.kt

## Chemins

chemin: Rythme, changer la mesure (5/4, 3/4) puis revenir au 4/4 | test: C18t71GesturesTest#aTimeSignatureTriedAndUndoneGivesTheBeatBack
chemin: Rythme, ⇢ sur un pad à boucle propre, puis sur un triolet en fin de boucle | test: C18t71GesturesTest#thePadShiftedTurnsInItsOwnLoopAndKeepsItsTriplet
chemin: Rythme, rafale depuis un coup accordé | test: C18t71GesturesTest#aBurstPlaysTheHitHeld
chemin: Parties, ouvrir une partie neuve en 3/4 | test: C18t71GesturesTest#aNewPartIsOneBarInThreeFour
chemin: Barre du haut et page des scènes, « Drop 808 » dans chaque langue | test: C18t71GesturesTest#drop808IsReadInTheLanguageAndATypedNameIsNot

Côté modèle : C18t71PadsTest (2, 9, 11, 460), C18t71MetreTest (111, 120, 143, 337, 384), C18t71ScenesTest (174, 325, 409, « Drop 808 »).

Dans les lignes suivantes, « gêne » du tri = moyen et « détail » = mineur (mots admis par le portail). « Drop 808 » n'a pas de numéro dans la consigne.

corrige: C18-rythme-2 | gravité: moyen
corrige: C18-rythme-11 | gravité: moyen
corrige: C18-rythme-120 | gravité: moyen
ne corrige pas: C18-rythme-174 : en partie seulement (gravité moyen), trois lignes hors de la liste du lot, écrites plus haut
corrige: C18-rythme-384 | gravité: moyen
corrige: C18-rythme-409 | gravité: moyen
corrige: C18-rythme-460 | gravité: moyen
corrige: C18-rythme-9 | gravité: mineur
corrige: C18-rythme-111 | gravité: mineur
corrige: C18-rythme-143 | gravité: mineur
corrige: C18-rythme-325 | gravité: mineur
corrige: C18-rythme-337 | gravité: mineur
