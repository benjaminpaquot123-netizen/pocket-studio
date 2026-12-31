# REP-ETAGE-1B : deux rouges derrière les 105 classes du morceau « filtres »

Rôle : CORRECTEUR. Branche `eq/rep-etage-1b`. Base : `eq/paquet-53b` `fe86f946af0077b9904f682cb7a8d5ea0dacbec2`.

## Points de la fiche
1. `journey.T1802NewNameTest`, « home: not in time » : « Quand je fais Retour depuis une chanson neuve, je reviens à l'accueil, quoi que j'aie fait avant. »
2. `journey.C18t32RetourAssistantTest#theAssistantIsStillThereAfterAKill` : « Quand Android ferme l'appli pendant l'assistant, je le retrouve, ou l'appli me dit pourquoi. »

## Fichiers
- Cause du point 1 : `app/src/main/java/com/pocketstudio/app/projects/ProjectGate.kt`.
- Cause du point 2 : `C18t32RetourAssistantTest.kt` (le test, pas l'appli).
- Test neuf : `RepEtage1bRetourOuvertureTest.kt`.
- `AppHarness.kt` et `ProjectSession.kt` : hors de cause, non touchés.

## Interdits de la fiche
`app/src/benTest` et ses tests, zone tuto, `AppRootOverlays.kt`, `rhythm/RhythmScreen.kt`, `learn/Spotlight.kt`, `I18n.kt`.
