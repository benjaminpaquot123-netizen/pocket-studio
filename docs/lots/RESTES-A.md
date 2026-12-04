# Lot RESTES-A (correcteur, branche eq/restes-a, base origin/ccr-80af1a1b-mn0wec)

| Défaut | État | Preuve |
|---|---|---|
| 1. Acidcore grave 1 (Fin d'une partie sans pad muette) | fait | `PartIntents.kt` ; rouge fa7d4992, vert c038f5e8 (`PartIntentsTest`) |
| 2. REV-73 supprimer une scène vide | en partie : fonctions du view model faites (`canRemoveScene`, `removeEmptyScene`) | rouge 0848efc9, vert df739b3b, puis après relecture rouge 61e6cdd9, vert 499dc640 (passages Remix suivent leur scène, scène avec passage Remix gardée, refus pendant un enregistrement) (`RestesARemoveSceneTest`) ; reste : le bouton vit dans `SessionScreen.kt:998` / `TopBar.kt:733`, hors liste |
| 3. Trap N3 « 5 parties » pour 8 passages | fait | `ShareSheet.kt` : « 8 passages · 5 parties différentes » ; rouge da970ba1, vert 0b8c1cd4 (`RestesAShareNameAndPartsTest`) ; contredit CS-8 (tour 13) : `Tour9L8ShareWordsTest` et `Tour8ShareListenAndPartsTest` adaptés (les passages sont dits comme passages, jamais comme parties) |
| 4. T14 N16 vrai nom au partage | fait | ligne « « Partager » renomme « Mon projet 1 » en « My song » » ; même commits ; captures `partage/loop_*`, `tour9-L8/share_ar` (1c41e284) |
| 5. T14 N3 message manquant | reste | le message vient de `TutoController.kt:1129` (tuto, interdit) |
| 5. T14 N4 fiche « force » à l'appui long | fait | `RhythmScreen.kt` ; rouge 2864b278, vert 9ce71b29 (`RestesAForceSheetStaysTest`) |
| 6. T14 N25 fiche Golpe reste ouverte | fait | même correction que N4 (le tick du tuto né de l'appui long ne ferme plus la fiche) |
| 7. L09 C10 volume M4A | déjà fait | LOT-COMPO-SORTIE-2, commit 38bb6082 |
| 8. L34 reste 8 pliage hindi / dakuten | fait | `PackCatalog.kt` ; rouge 6eab9eec, vert 3db5235c (`RestesAFoldTest`) |
| 9. L34 reste 6 « projet » dans AppRoot | fait | 7 textes montrés ; rouge e5286ad3, vert 6fee6d02 (`RestesAAppRootSongWordTest`) ; « Mes projets » (nom d'écran) et « Nouveau projet » (nom sur disque) gardés ; traductions reprises telles quelles |
| 10. REV-1 fin | reste | dépend du StreamSwitch de L15, pas encore dans la base |
| 10. REV-169, REV-34 | reste | description introuvable dans les docs du dépôt |

Tests de fin : `I18nCatalogTest` vert ; tests ciblés et existants des fichiers touchés verts (partage, fiche force, Tour9L4, T11R, ProjectsSafety) ; self-test du banc vert (382 verts, 0 rouge, 166 sautés ; le premier passage rouge venait d'une compilation lancée en même temps, relancé seul) ; relecture neuve par sous-agent : rien de grave hors le défaut Remix de REV-73, corrigé ; restent deux détails acceptés (nom vide affiché « » au partage, un tick du tuto avalé 1,5 s après l'appui long).
