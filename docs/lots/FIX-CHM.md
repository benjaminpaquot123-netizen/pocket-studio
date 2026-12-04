# FIX-CHM : job « Emulator smoke test » rouge sur le paquet chm (CI 943)

## Causes

1. **ClosingWhilePlayingTest (« waited too long (20 s) for the screen turned »)** : vraie cause trouvée.
   Le test attendait une *nouvelle* activité après la rotation (`it !== old`). Or `MainActivity`
   déclare `android:configChanges="orientation|screenSize|…"` (manifeste) : une rotation ne recrée
   jamais l'activité, elle se redessine sur place. La condition ne pouvait donc jamais devenir vraie,
   dès la première manche tournée (manche 1).
2. **EnduranceTest (« waited too long (20 s) for the audio stream »)** : suite du point 1 (hypothèse
   forte). Le test précédent a été coupé au milieu d'une rotation, musique en marche ; son nettoyage
   arrête le moteur, et l'activité suivante n'a jamais rouvert le son (aucun « Premier plan : son
   ouvert » dans le journal). En CI 941, sans ClosingWhilePlayingTest, EnduranceTest était vert.
3. **SmokeTest REV-14 (« peak 0.871, quiet before 0.871 »)** : le niveau « de repos » était lu une seule
   fois, 1,8 s après l'arrêt ; il valait le plafond du limiteur, donc quelque chose sonnait encore.
   Cause exacte non prouvée sans émulateur (queue du morceau, ou son resté en marche après les tests
   d'avant, dont le test coupé du point 1).

## Changements (app/src/androidTest seulement)

- `ClosingWhilePlayingTest` : la rotation attend la *même* activité, reprise, dans la nouvelle
  orientation (`it === old`). Plus strict qu'avant : une recréation inattendue ferait échouer le test.
  La preuve de L02 reste : rotation aller-retour musique en marche, puis « la musique continue ».
- `SmokeTest` (REV-14) : le repos se mesure jusqu'à un vrai silence (pic < 0,02 sur 300 ms, au plus
  10 s) au lieu d'une lecture unique. Si la sortie ne se tait jamais, le journal dit quelles pistes
  sonnent encore (`mixerMeters`) et le test échoue comme avant. L'assertion est inchangée
  (pic > 0,05 et > 2 × repos).

## Preuve

Voir le message « fini » au chef (numéro de CI du job émulateur).
