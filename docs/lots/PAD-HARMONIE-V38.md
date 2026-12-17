# Lot PAD-HARMONIE-V38 (correcteur, branche eq/pad-harmonie-v38, base de46b32a)

## PAD-VIDE : fait
- Cause : `LiveScreen.kt` `LivePadCell` dessinait le remplissage « en file », la bordure et la flèche « → » dès que `pending`, sans regarder `hasContent` (la sémantique « en attente » le faisait déjà).
- Correction : `waits = pending && hasContent` pour ces trois dessins et pour le point du pad vide. `touchable` inchangé.
- `LivePadsFullScreen.kt` et `PadLiveScreen.kt` : déjà justes (pad vide = pinceau vide), rien changé.
- Test : `app/src/test/java/com/pocketstudio/app/live/V38EmptyPadNeverWaitsTest.kt` (rouge 50aa6708, vert 1b3b5b00) : toute la rangée B en file, seuls les pads vides gardent leurs pixels de repos, le pad plein change.
- Vérifs : `com.pocketstudio.app.live.*` + `Lot6PadWaitingRingTest` (253 tests) verts ; `scripts/bench/garde-transverse.sh` VERT (14 classes, 551 tests).

## HARMONIE-303 : bloqué
- `RhythmViewModel.setHarmony` (l. 8034) recale volontairement la base (`acid.root`) de la 303 sur la tonique : c'est SONS-21 (v36), gardé par `app/src/test/java/com/pocketstudio/app/acid/V36AcidRootTest.kt`, qui le vérifie sur un projet dont la 303 est déjà écrite (`songWithTracks`, ligne générée avec des notes).
- La phrase demandée l'interdit sur une 303 écrite : la corriger casse ce test ancien, hors de la liste de fichiers ; la phrase ne cite pas le test qu'elle remplace.
- Notes, longueur et départ : `setHarmony` n'y touche pas (seule la base change, ce qui transpose ce qu'on entend).
- Pistes pour une fiche neuve : (a) ne suivre la tonique que tant que la 303 n'a aucune note, et réécrire `V36AcidRootTest` sur une 303 vide ; ou (b) caler la base au geste « + Acid 303 » (`AppRoot.kt:2157`, `addAcid`) et retirer le recalage de `setHarmony`.

## Relecture neuve (sous-agent, à l'aveugle) : OK
- Aucun défaut. Remarque gardée telle quelle : `touchable = hasContent || pending` (LiveScreen.kt:1573) laisse un pad vide en attente s'éclairer au toucher ; hors phrase, non changé.
