# Paquet 42 (réparations) : pré-vol vert, CI complète à suivre

Branche `eq/paquet-42`, partie de l'intégration `8020c3ce8` (paquet 41 compris). Tête jouée au pré-vol : `71db9a5a6`. Ajouté ensuite : l'intégration `17c2afc68` (18 commits, `docs/` seulement, fusion `cb26bb65d`) et ce rapport.

## Lots entrés, dans l'ordre, tous par le portail

| Lot | Sha du lot | Commit de fusion | Traces |
|---|---|---|---|
| REP-T17-REPRISE | `3efabca86` | `d8e88a8cbe0ea2b298b31507f28bb9f066d54fb9` | `portail/2026-12-22-rep-t17-reprise` |
| REP-BANC-SIEGES | `cb46c1e9c` | `73fdba4aa54e519d455565a17dea506b76379dda` | `portail/2026-12-22-rep-banc-sieges` |
| REP-GUIDE | `0be514c73` | `020aac514e110c77524f680a73dcc756bb4123fa` | `portail/2026-12-22-rep-guide` |

Shas vérifiés sur le dépôt distant. **Aucune fusion de lot à la main**, donc aucun pardon à écrire. Aucun conflit. Pour chaque lot, au portail (`PS_JUGE_BOOST=1`) : 13 rejeux tenus sur 13, self-test sans rouge, tests ciblés verts. `purge-orphans.py` : 0 texte retiré.

La machine a redémarré pendant l'entrée de REP-BANC-SIEGES, avant ses rejeux et ses traces. Cette fusion inachevée (`1c6cdbf9d`, jamais poussée) a été retirée, puis le lot est repassé en entier par le portail.

## Raccords entre lots

- **`recensement-acceptes.tsv`, `GuideScreenshotTest.spot`, HELP 30 → 38** (`71db9a5a6`). `ScreenScanTest` joué deux fois : juste avant REP-GUIDE (`98096606b`), vert avec 27 ; juste après (`617c47379`), 38, seul rouge de la classe. L'écart vient donc de REP-GUIDE : la page descend à la partie entourée, et la liste des parties remplit l'écran (17 flèches et « ⋯ » de partie au lieu de 4). Ce sont les mêmes boutons que ceux des parties du haut, sans « ? » eux non plus. Les textes trop pâles du même écran baissent, de 16 à 10. Vert ensuite dans la garde transverse.
- **`selftest-sauts-connus.txt`, `BenchShareMenuPicksTest#drive`** (`b505c85d5`). C'est bien le point d'entrée de siège hérité de `HumanTester`, joué seulement avec `-Phuman.dir` ; les deux vrais tests de la classe tournent. Ligne écrite avant l'entrée du lot : sans elle, le self-test du portail aurait refusé la fusion. Self-test entier avec cette ligne, au portail de REP-GUIDE (`020aac514`) : 359 verts, 0 rouge, 0 en quarantaine, 136 sautés. Il n'a pas été rejoué après le raccord du recensement, qui ne touche pas le banc.

## Pré-vol du paquet (sur `71db9a5a6`)

| Étape | Résultat |
|---|---|
| `scripts/ci/controles-rapides.sh` | vert |
| `scripts/bench/garde-transverse.sh` | vert, 14 classes, 551 tests |
| `:project-model:test` en entier | vert, 409 classes, 1 627 tests, 2 sautés |
| classes de `garde-classes.txt`, plus celles des trois lots et `GuideScreenshotTest` | vert, 69 classes, 362 tests, 20 sautés |

Pas rejoué après la fusion de l'intégration : elle ne change que `docs/`. Aucun test sauté pour l'assemblage ; le seul saut déclaré est le point d'entrée de siège ci-dessus.

## Pré-vol de fusion (`pre-vol.sh`) : RECALÉ à tort

Trois refus « fichier(s) hors de la liste ». Faux : même défaut que dans `PAQUET-41.md` (`pre-vol.sh:257`, deux ancêtres communs, il garde celui d'avant REP-TEXTES-0). Comparé à la tête, chaque lot n'apporte que ses fichiers. Le portail ne fait pas ce contrôle et n'a rien refusé.

## Ce qui n'est pas vert, ce qui reste

- **CI complète** : rouge, voir « CI complète » ci-dessous.
- **Siège de contrôle du tuto** : pas joué (mode boost). Il reste dû à la vérification de fin, avant toute BenStudio Test.
- **Juge** : 473 → 1448 écarts à l'entrée de REP-T17-REPRISE, puis 1449 avec REP-BANC-SIEGES (`e66101595`, « rouge sans vert du même test après lui »). Dit, non refusé (boost). Le saut de 473 à 1448 n'est pas expliqué ici.
- **Base** : paquet 41, CI 1229 : après sa relance, tout vert sauf la garde des fusions, dont les pardons sont écrits depuis (`EN-COURS.md`, 02:46Z). La CI complète de ce paquet-ci doit le confirmer ; `garde-integration.sh` est verte sur cette tête fusionnée.
- **Commits des lots** : huit commits déjà poussés nomment un modèle dans leur ligne `Co-Authored-By` (six de REP-T17-REPRISE, deux de REP-BANC-SIEGES : `eb1e37454`, `e66101595`). Non réécrits.
- REP-T17-REPRISE : deux touches très rapides sur « Recommencer le tuto » pourraient créer deux morceaux vides.
- REP-BANC-SIEGES : durée d'un export sur un vrai téléphone non mesurée ; compteur d'export arrêté vers 98 % dans les longs rendus du banc ; le self-test ne joue pas `RepBancSieges*` (la CI, si) ; `RepBancSiegesScreenTest#anOpeningWithTheBenchAtRestIsShownAsItIsAfterAGesture` peut rougir à tort sur une machine très chargée ; cause de T12-50 et doublon T12-48 non prouvés ; aucun siège rejoué.
- REP-GUIDE : les anciens morceaux gardent leur langue ; avec des sections repliées, le guide entoure encore « Ajouter » (il faudrait toucher `SessionScreen.kt`) ; « Aucun effet » suivi de « Envois… » pour une piste qui n'a que des envois ; captures de référence `guide_spot` et du panneau non refaites (simple avertissement en CI).

## CI complète (CI 1230, run 51001193890, tête `cd508f7c5`) : ROUGE

Une seule relance des jobs rouges : 19 tests rouges à la première tentative, 18 à la seconde, les mêmes moins un. Lots de tests rouges : 6/9, 7/9, 8/9, 9/9. Aucun des 18 n'est instable : ils retombent aussi rejoués seuls sur cette machine.

| Tests | Message | Lot fautif | Preuve (rejeu ciblé) |
|---|---|---|---|
| `TutoJourneyPart1Test`, `Part2Test`, `Part3Test`, `theWholeCourse` : 17 parcours (afro_house, disco, drill, grime, pop, reggaeton, uk_garage, acid_house, amapiano, boom_bap, lofi, synthwave, trap, afrobeats, jersey_club, phonk en Facile ; hard_techno en Pro) | « targets not seen: [part_play_0, part_play_1, …] coupé en haut, sous l'en-tête » | REP-GUIDE | `98096606b` (juste avant) : 0 rouge ; `617c47379` (juste après) : 17 |
| `Coquille2SeatTest#n2_theExportsCancelIsWholeWhileTheSoundIsMade` | « the export is not running » (ligne 199) | REP-BANC-SIEGES | `8020c3ce8` (intégration) et `d8e88a8cb` (après REP-T17-REPRISE) : verts ; `98096606b` (après REP-BANC-SIEGES) : rouge |

Pistes, non prouvées :
- REP-GUIDE : dans `GuideNav.kt`, `song.parts` vise maintenant toutes les parties (`part_play_0`, `part_play_1`, …) au lieu de la première seule (T12-20). Le tuto entourerait une partie restée sous l'en-tête.
- REP-BANC-SIEGES : `HumanTester.exportSeconds` (T12-49) donne du vrai temps à l'export pendant « attends 1 » ; il serait déjà fini quand le test regarde.

Vert à la relance (pour `INSTABLES.md`, déjà au registre) : `HumanLucasBugsTest#aPackIsNamedOnceWhenItsSoundsCannotBeRead`.

Trou du pré-vol : ni `TutoJourneyPart1Test`, `Part2Test`, `Part3Test` ni `Coquille2SeatTest` ne sont dans `scripts/bench/garde-classes.txt`, donc le pré-vol vert ne les avait pas joués. Ils sont à y ajouter (règle du 2026-12-08).
