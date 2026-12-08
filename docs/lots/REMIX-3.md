# Lot REMIX-3 (branche eq/l33-remix3, base b6de6c41)

| Défaut | État | Commits (rouge → vert) | Ce qui change |
|---|---|---|---|
| LP-01 : un 2e bout envoyé au Live arrive dans la case B annoncée, avec son nom | fait | dd025ce2 → 414f9e4c | `LiveRemixCells` place la brique dans la case annoncée de sa colonne ; la grille affiche le nom du bout (`gridLabel`). |
| DIALOG-134 : l'avertissement « la fin sera coupée » se ferme du pouce | fait | 7529c5bc → 9bbcd071 | `NoticeDialog` (AppRoot) est posé en bas de l'écran. |
| SONS-08 : un bout déjà envoyé sur les pads n'est pas recopié | fait | 5292ea62 → 5cdf3219 | `StemBoardRouter` réutilise le pad live existant et le dit (« déjà sur le pad live N : pas de copie »). Test ancien changé : `StemBoardRouterTest.aStretchGoesOnTheFirstFreePadNeverTheKick` prend une autre sélection (cité dans 5cdf3219). |
| SEA-18 : la séparation Remix en cours se voit sur l'accueil et sur Mon morceau, un toucher l'ouvre | fait | fafccb7d → 211b1cd2 | `SeparationProgressLink` (RemixFromHome) : nom, pourcentage, barre ; affiché sur l'accueil (LaunchChoice) et en haut de l'onglet Morceau (AppRoot). Nouvelle zone i18n `remix3` (14 langues). |

## Notes (hors liste, rien touché)
- LP-01 : le plus propre serait que `scenesInUse` (project-model `Scenes.kt:382`) compte les cases remix ; fichier hors liste.
- `RemixCell.label()` (`live/LiveRemixCellMenu.kt:157`) n'est plus appelé ; fichier hors liste.
- `SessionScreen.kt` (`RemixBack`, tag `session_back_remix`) n'a pas de progression ; le lien de Mon morceau passe par AppRoot.
- `I18nCatalogTest` : deux rouges déjà là sans ce lot (`en/nav.json` : deux phrases « Ta prise peut durer 4 mesures… » plus affichées ; `AppRoot.kt` : `SoundPacks.KIND_LABELS.getValue(k)` sans source vérifiée). Aucun des deux fichiers ou lignes n'est touché par ce lot.

## Relecture neuve (rien de grave ; mineurs notés)
- `StemBoardRouter.cellName` compte aussi la case remplacée : remplacer l'unique « Voix » de la brique A donne « Voix 2 ».
- `StemBoardRouter.onLivePads` vit en mémoire seulement (perdue au redémarrage) et compare par nom.
- `withBrickFor` donne le nom du bout à la brique ; il reste si la brique n'est plus vide quand on vide la case.
- `LaunchChoice` lit l'état de séparation deux fois (redondant, sans effet).

## Vérifications de fin
- `shards.py selftest` et `policy` : OK ; `selftest.sh --cas` : verts ; tests ciblés (LiveRemixCellTest, remix.*, NoticeThumbTest, Tour11RemixNoticeTest, Tour11LaunchCardsTest, F53cBackToRemixTest) : verts.
- `garde-transverse.sh` : 482 tests, 2 rouges déjà présents sur la base b6de6c41 (rejoués sur la base, mêmes messages) : `RhythmHeadTutoTest.cellsInSightAt200[ar]` et `T14Tuto4GridTextsWholeTest.noTextOfTheGridIsCut[ar phone360 pro 200]` (tuto, hors liste).
