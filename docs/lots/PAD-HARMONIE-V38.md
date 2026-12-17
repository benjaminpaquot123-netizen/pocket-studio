# Lot PAD-HARMONIE-V38 (correcteur, branche eq/pad-harmonie-v38, base de46b32a)

## PAD-VIDE : fait
- Cause : `LiveScreen.kt` `LivePadCell` dessinait le remplissage « en file », la bordure et la flèche « → » dès que `pending`, sans regarder `hasContent` (la sémantique « en attente » le faisait déjà).
- Correction : `waits = pending && hasContent` pour ces trois dessins et pour le point du pad vide. `touchable` inchangé.
- `LivePadsFullScreen.kt` et `PadLiveScreen.kt` : déjà justes (pad vide = pinceau vide), rien changé.
- Test : `app/src/test/java/com/pocketstudio/app/live/V38EmptyPadNeverWaitsTest.kt` (rouge 50aa6708, vert 1b3b5b00) : toute la rangée B en file, seuls les pads vides gardent leurs pixels de repos, le pad plein change.
- Vérifs : `com.pocketstudio.app.live.*` + `Lot6PadWaitingRingTest` (253 tests) verts ; `scripts/bench/garde-transverse.sh` VERT (14 classes, 551 tests).

## HARMONIE-303 : fait (fiche réécrite par le chef, piste (a))
- Phrase : « Quand je change l'harmonie, une 303 qui a déjà des notes garde sa base, ses notes, sa longueur et son départ. Une 303 encore vide suit la tonique. » Remplace SONS-21 sur une 303 écrite.
- Correction : `RhythmViewModel.setHarmony` ne recale la base que si aucune note (`gate`) n'existe dans `p.acid` ni dans l'`acid` d'aucune partie.
- Test : `V36AcidRootTest` réécrit (303 vidée par `removeAcidLine` : suit F / A) + cas neuf d'une 303 écrite qui ne bouge plus (base, notes, longueur, départ, dans toutes les parties). Rouge cf5fc38e, vert 39436133.
- Vérifs : `com.pocketstudio.app.acid.*`, `F17ScaleKeyTest`, `Lot6VmChordsSaidTest`, `C04ChordCardShowsNewSuiteTest`, `Review3539AppTest`, `HumanThreeTouchesTest` verts ; garde-transverse VERT.
- Relecture neuve : OK. Remarques non changées : une note cachée au-delà de la longueur compte comme « écrite » (prudent) ; déjà avant ce lot, une 303 vide ne recale que `p.acid.root`, pas celui des parties.

## Relecture neuve PAD-VIDE (sous-agent, à l'aveugle) : OK
- Aucun défaut. Remarque gardée telle quelle : `touchable = hasContent || pending` (LiveScreen.kt:1573) laisse un pad vide en attente s'éclairer au toucher ; hors phrase, non changé.
