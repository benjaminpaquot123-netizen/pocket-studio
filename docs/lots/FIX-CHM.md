# FIX-CHM : job « Emulator smoke test » rouge sur le paquet chm (CI 943)

## Causes

1. **ClosingWhilePlayingTest (« waited too long (20 s) for the screen turned »)** : vraie cause trouvée.
   Le test attendait une *nouvelle* activité après la rotation (`it !== old`). Or `MainActivity`
   déclare `android:configChanges="orientation|screenSize|…"` (manifeste) : une rotation ne recrée
   jamais l'activité, elle se redessine sur place. La condition ne pouvait donc jamais devenir vraie,
   dès la première manche tournée (manche 1).
2. **EnduranceTest (« waited too long (20 s) for the audio stream »)** : vraie cause trouvée en CI 955
   (encore rouge alors que ClosingWhilePlaying y était vert, donc pas une suite du point 1). Le journal
   de l'appli montre « Ouverture du projet : lu en 525 ms » puis plus rien : jamais « Premier plan : son
   ouvert ». Sous la règle de test Compose, l'écran ne se recompose que quand l'horloge du test avance ;
   `waitFor` attendait le son sans la faire avancer. Le jump up de l'assistant met une demi-seconde à
   s'ouvrir : son écran « Ouverture du projet… » ne laissait jamais place à l'appli, dont le démarrage
   ouvre le son. En CI 941 l'ouverture finissait avant le dernier `waitForIdle` (course gagnée par chance).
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
  (pic > 0,05 et > 2 × repos). Passé en CI 955.
- `EnduranceTest` : l'attente du son fait avancer l'horloge du test d'une image à chaque regard
  (`tick = { compose.mainClock.advanceTimeByFrame() }`, le crochet prévu par `RealUse.waitFor`).
  Même limite de 20 s, même condition (flux en marche et rappels audio reçus).

## Preuve

Voir le message « fini » au chef (numéro de CI du job émulateur).
