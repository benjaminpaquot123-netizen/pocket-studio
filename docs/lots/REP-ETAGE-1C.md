# REP-ETAGE-1C : la page Audio vide à 200 % de lettres

Rôle : CORRECTEUR. Branche `eq/rep-etage-1c`. Base : `eq/rep-etage-1b` `0602a7ba0c1e6ce4841799831bfbd384a55dd2b0`.

## Points de la fiche
1. « À 200 %, sur la page Audio du Mode simple, je vois la carte « Enregistrer sur » et le nom de l'onglet. »
2. « À 100 % et 130 %, « Enregistrer » reste sous mon doigt quand la musique part. »

Rouge de départ : `C18t92SongTabNameTest#wholeAt200` et `#theLatencyTipIsWholeAt200` (CI 1248), dû à la place gardée pour la note (CMA-89, `61e7f470c5`).

## Fichiers
- `app/src/main/java/com/pocketstudio/app/ui/AppRootTracks.kt`.
- Test neuf : `RepEtage1cAudioBigTextTest.kt`.
- `scripts/bench/garde-classes.txt` : + `C18t92SongTabNameTest`.
- `PartHeader.kt` et `AppRootTabVoice.kt` : non touchés.
