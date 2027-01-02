# Relecture P-21
relu : 4ee7e87884eb6e949b6aca471199f9e192da8d42

## Méthode
Trois relecteurs neufs, en lecture seule, qui n'ont écrit ni le code ni les tests et n'ont lancé aucun test.
1. Tout le lot, sur `063cef4cec`.
2. Sur `9ac952d0a8` : la correction du constat grave, ses tests, ses preuves et le rapport, puis un survol du reste de l'appli. Aucun code n'a changé depuis.
3. Sur `4ee7e87884` : les seules retouches du rapport faites depuis `9ac952d0a8`, pas le code.

## Constats
1. **Grave, corrigé** (`36dc1d6f2b`), `TrackSheet.kt`, V2-391 : « Ramener » redemandait la banque du son avant qu'il soit revenu ; si une autre banque avait pris sa place, la piste jouait le synthé. Même chose pour le fichier d'un son joué au clavier. **corrigé**
2. **Mineur, laissé, hors fiche, au rapport** : un son gardé seulement dans l'historique ne compte pas comme utilisé (`ProjectCatalog.kt:598`, `LivePads.kt:191`).
3. **Mineur, laissé, au rapport** : l'historique plafonné se remplit plus vite (estimé) ; compte des parties refait sur le fil principal (coût non mesuré) ; hauteur minimale de la carte en S-08-1 (supposé) ; compte non testé pour une piste audio ni l'acid.
4. **Mineur, laissé** : trois tests sont moins larges que leur phrase. `theOpenBarNamesTheCardShown` ne joue pas le cas d'une alerte ; `theChainCopiedIsSaidOnTheScreenIAmOn` et le choix d'un son passent par le modèle, pas par le doigt.
5. **Mineur, laissé, au rapport** : V2-385, une alerte neuve attend que la carte lue soit quittée.
6. **Mineur, corrigé** : le rapport ne disait pas que le dernier vert change aussi la fermeture de `P21SoundBackTest`.
7. **Mineur, corrigé** : le rapport disait que la fiche exclut le balayage du tuto ; c'est la consigne d'ouverture, qui exclut les sièges et ne demande pas le balayage.
8. **Mineur, laissé** : `TrackSheet.kt`, fichier partagé, ne compte dans la zone du tuto que parce que le rapport contient le mot « tuto » (`scripts/bench/rapport-zone.py:55-59`).

## Règles
Vérifié, bon : fichiers tous permis ; sujets rouge et vert identiques mot pour mot ; parents exacts ; 14 langues ; aucun audio, image, secret, lien symbolique ni nom de modèle.

## Rouges constatés
rouge constaté : 0382b32cfbf31034598396ea9bd2f4e299ad816f : rejoué sur 5590cf5db70f3837bfd9d1dbb3ff3c53a0aea090 : `P21GuidePanelTest#noHundredPerCentWhileACardWaits`, `P21GuidePanelTest#goingDownToTheCardKeepsTheStep`, `P21GuidePanelTest#theCardIsOnScreenAtTheFirstTouch`, `P21GuidePanelTest#theOrderPlayedIsTheOneTheCardSays`, `P21GuidePanelTest#aSmallScreenInLargeTextKeepsThePageAbove`, `P21GuidePanelTest#theOpenBarNamesTheCardShown`, `P21GuidePanelTest#aMessageReadDoesNotComeBack` échoue (7 test(s) rouge(s) sur 8 joués), puis passe sur le vert
rouge constaté : 0b433f6c54eb7c680175c3a278ac1fe67c98503f : rejoué sur 2f46dc680eadb774b3799ef88b5aaed3286c209c : `P21TrackSheetTest#aPadIsCountedWhereItHasAHit`, `P21TrackSheetTest#aPartChangedInTheSheetIsInItsHistory`, `P21TrackSheetTest#theOtherPartsComeWhenTouched`, `P21TrackSheetTest#theSoundHasTheSameNameOnTheTabAndOnTheSheet`, `P21TrackSheetTest#theChainCopiedIsSaidOnTheScreenIAmOn`, `P21TrackSheetTest#theSheetCountsThePartsWhereTheTrackIsHeard`, `P21TrackSheetTest#hearingALayerAloneMovesNoButton`, `P21TrackSheetTest#aSoundKeptIsSaidWithItsName`, `P21TrackSheetTest#withNoCurveTheSheetOffersToDrawOne`, `P21TrackSheetTest#aSoundChosenFromTheSheetIsInItsHistory` échoue (10 test(s) rouge(s) sur 13 joués), puis passe sur le vert
rouge constaté : 36dc1d6f2b10c483f22cad627343e2123b46edd8 : rejoué sur 6be92110f86a6c6d248602683699a3dcb16d433d : `P21SoundBackTest#theFileOfASoundBroughtBackIsReadAgain`, `P21SoundBackTest#theBankOfASoundBroughtBackIsOpenAgain` échoue (2 test(s) rouge(s) sur 2 joués), puis passe sur le vert

## Pas vérifié
Les relecteurs n'ont rejoué aucun test : les totaux et les instabilités sont ceux du rapport. Ni le son réel, ni un vrai téléphone, ni la qualité des traductions.

Verdict : 0 bloquant, 0 grave
