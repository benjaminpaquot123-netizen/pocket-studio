# Tour 10 · lot T10-PROJETS (correcteur)

Branche `eq/tour-10-projets`, base `bfe12b4f`.

## Défaut 6 · RemixChantier10Test instable

- Rouge (avant correction) : `build/chantier10` absent, `testDebugUnitTest --tests RemixChantier10Test -Proborazzi.test.verify=true`
  → `eachFixOfTheCutEndIsOneTouch` échoue : « The original file (app/build/chantier10/share_overrun_pro.png) was not found ».

## Défaut 5 · NavScreenshotTest instable

- Rouge (avant correction) : 4 passages de toute la classe en comparaison (`-Proborazzi.test.compare=true --rerun`),
  `sons_synth_take_actual.png` sort en deux versions différentes (empreintes md5 distinctes) : la barre du Guide montre
  « Ajoute une mélodie 34 % » (analyse d'avant la prise) ou l'étape suivante à 40 % (analyse d'après).
