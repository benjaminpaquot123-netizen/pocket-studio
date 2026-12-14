# Relecture tour 9 CYMBALE-RIDE
Relu : 177fe0eb

## Bloquant
- Aucun.

## Grave
- Grave — **corrigé (a0b76145)** : project-model/src/main/resources/tutos/acid_techno.json:13 et trance.json:23 : la nouvelle ride « x...x...x...x... » frappe la case 0 du pad Cymbale (lane 12 = `TutoChecks.CRASH_LANE`) ; dans le Drop, où la ride joue, la case que l'étape « crash » (acid_techno.json:320, trance.json:434, « touche la toute première case du pad de la cymbale ») demande de toucher est déjà allumée : `Crash.done` (TutoKind.kt:957) est vrai d'avance, le geste de transition disparaît, et l'élève qui suit le texte éteint la case. hard_techno (« ...x... ») n'a pas ce défaut. Aucun test ne couvrait ce croisement. Vérifié à a0b76145 : la ride passe à « ....x...x...x... » (cases 4, 8, 12, toujours hors des contretemps du charleston ouvert), la case 0 reste libre pour le crash, les textes restent vrais ; test `Tour9CymbalNotOnOpenHatTest#theRideLeavesTheCrashCellFree`.

## Mineur
- project-model/src/main/resources/tutos/hard_techno.json:142 : le textPro dit encore « la ride sur les contretemps » alors que le motif est passé à la dernière double-croche de chaque temps (3, 7, 11, 15) ; trance a été corrigé, pas hard_techno.
- project-model/src/main/kotlin/com/pocketstudio/model/PackKits.kt:33 : `cymbalOf` cherche un nom de cymbale dans toutes les sortes sauf loop et open_hat (kick, snare, vocal, lead, pad…) : une voix « Ride with me » ou un lead « Splash » finit sur le pad Cymbale ; restreindre aux sortes percussives (fx, perc, hat, foley…).
- project-model/src/main/kotlin/com/pocketstudio/model/PackKits.kt:25 : `isCymbal` ne teste que le début de mot : « Crash Snare » (une caisse claire) ou « China pad » sont pris pour des cymbales.
- app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt:4761 : `6, 12 -> if (lane == 12) "ride" else "open_hat"` est une branche tordue et un double de `MySounds.padKind` ; écrire `6 -> "open_hat"` / `12 -> "ride"` ou appeler `MySounds.padKind`.
- app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:7801 : le pad Cymbale sert aussi de crash (CRASH_LANE) ; avec la ride façonnée (quinte au-dessus, 0,3 s, gain 0,55), le coup de cymbale des transitions devient un petit tic de ride : cohérent avec l'assistant, mais l'étape « Un silence, une cymbale » y perd son effet.

Verdict : 0 bloquant, 0 grave
