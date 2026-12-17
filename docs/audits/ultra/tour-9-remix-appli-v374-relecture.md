# Tour 9 · Remix appli v37.4 · relecture neuve

Branche `eq/remix-appli-v374` (partie de `origin/ccr-80af1a1b-mn0wec` à 7eaba68d). Relecture faite par un sous-agent neuf,
sans les conclusions du correcteur, sur le diff des quatre défauts.

## Défauts et preuves

| n° | Défaut | Rouge | Vert | Test |
|----|--------|-------|------|------|
| 1 | ▶ pendant le chargement de la chanson = silence | afaf2e28 | f84014d4 | `rvm/RemixPlayWhileLoadingTest` |
| 2 | « La chanson dépasse… » cache ▶ et les onglets | 13d15a7a | b43c8239 | `ui/RemixNoticeOverBarsTest` (remplace l'ancien `NoticeThumbTest` en fenêtre, cité DIALOG-134 ; `Tour11RemixNoticeTest` reste vert) |
| 3 | Découper rouvert d'une visite à l'autre | 0addcbec | c0f1564f | `remix/RemixHomeOnNewVisitTest` |
| 4 | Découper lisible (compte sur `cut_count`, aide sur une ligne) | rouge 4 | 01454a98 | `remix/CutScreenReadableTest` (+ `CutScreenTightTest` vert) |

## Trouvailles de la relecture et suite donnée

1. (moyen) `RhythmViewModel.kt` `stop()` : un ▶ qui attend la chanson n'était pas annulé par ■ ni par le retour à
   l'accueil ; la chanson partait seule plus tard, sur un autre écran. Corrigé : rouge 0ec26fd9
   (`aWaitingPlayIsCalledOffByStop`), vert a57c1ac9 (`stop()` annule l'attente et retire « Chargement des pistes… »).
2. (mineur) `togglePlay()` : une attente restée d'une chanson changée pendant son chargement faisait qu'un ▶ suivant
   annulait au lieu de jouer, et l'annulation effaçait n'importe quel message. Corrigé dans a57c1ac9 : on n'annule que
   si la chanson charge encore ; sinon l'attente périmée tombe et ▶ joue ; seul le message de chargement s'efface.
3. (mineur) La carte du message est maintenant dans la fenêtre de l'appli : elle passe sous les autres fenêtres
   (dialogues, feuilles) sauf les trois déjà exclues (`trackSheetKey`, `layersTrack`, `keptClash`). Accepté : c'est le
   but (ne plus rien cacher) ; un dialogue ouvert reste au-dessus et la carte réapparaît quand il se ferme.

## Garde transverse

Premier passage rouge : `ScreenScanTest` (RemixSongScreenshotTest matter CONTRAST 4 > 0, sons CONTRAST 6 > 1) : les
boutons de la carte en orange sur gris (3,63:1) et les textes sous la carte lus comme non couverts. Corrigé en 2086508b :
« Allonger le morceau » / « Annuler » en bouton plein, « Compris » en blanc, et `LayoutScan` traite la carte (`notice`)
comme un cache (comme sous un dialogue) ; ses propres mots gardent tous les contrôles. Aucun plafond du recensement
n'a monté. `ScreenScanTest` 324/0, `RemixNoticeOverBarsTest`, `NoticeThumbTest`, `Tour11RemixNoticeTest` verts.

## Ce qui n'est pas vert

Rien. Second passage de `scripts/bench/garde-transverse.sh` : VERT (14 classes, 551 tests, 9 min).
Captures relues en entier (`remix_song_sons`, `remix_matter`, `remix_stem_edits`, …) : la carte se pose au-dessus de
la barre du pouce, ▶ et les onglets restent visibles ; découpe en 480×420 couchée couverte par `CutScreenReadableTest`.
Pas d'APK compilée (hors fiche).

## Lot de correction (CI 1224, run 50104469868, sur 72dad2706)

| Rouge | Cause | Correction | Preuve |
|---|---|---|---|
| Unit shard 1/9 : `RemixSongEverywhereTest:112` | la carte du message (désormais dans la fenêtre de l'appli, en bas) restait après un changement d'onglet et prenait le toucher sur la frise | un onglet touché à la main renvoie le message (`AppRoot.kt`, barre des onglets) ; un message dit avec un saut d'onglet (import Remix) reste | `RemixNoticeOverBarsTest#anotherTabTakesTheNoticeAway` rouge puis vert ; `RemixSongEverywhereTest` 2/0 |
| Emulator smoke : `JourneyTest` « nothing tagged starter_wizard » | la même carte se posait sur « Que veux-tu faire ? » (dessiné dans la même fenêtre) et prenait le toucher sur « Nouveau morceau » | la carte attend tant que le studio est couvert (accueil, Mes projets) | `RemixNoticeOverBarsTest#theNoticeLeavesTheHomeScreenFree` rouge puis vert ; `JourneyPathsTest` 11/0 |

Commits : c6d69993b (rouge), 0340eac0f (vert). Le smoke sur émulateur ne se rejoue pas ici : sa cause est reproduite par le test Robolectric ci-dessus.
