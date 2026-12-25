# Tour 10 · lot T10-PROJETS (correcteur)

Branche `eq/tour-10-projets`, base `bfe12b4f`.

## Défaut 1 · p5, le projet Live rouvert sur Pad Live

- Cause : ouvrir un autre projet efface le modèle de « Mes projets » avant que l'écran soit reconstruit ; un écran encore
  dessiné sur lui demandait la liste à un ouvrier déjà arrêté : « Chargement de la liste… » pour toujours.
- Correction : `ProjectsViewModel` lit sa file avec un ouvrier à lui après l'effacement, une opération à la fois
  (après la fin du premier, relecture neuve). Rouge `2b9466e9` (ProjectsClearedModelTest), vert `d26749a7`, relecture `3c4d925e`.
- Preuve : 19 verts sur 20 puis 40 verts de suite (60 passages, 1 rouge, au 20e de la première série, liste jamais
  chargée en 60 s). Cause de ce dernier rouge non trouvée : **tenté**. Le test dit désormais ce que fait chaque fil
  quand une ligne n'apparaît pas (`3291aee7`), pour le prochain rouge.

## Défaut 2 · ScenariosVraisEcransTest instable

- Cause : les scénarios lisaient « Mes projets » avant que sa liste soit chargée (lue hors du fil principal).
- Correction : `Vrai.tags()` attend que « Chargement de la liste… » disparaisse (20 s au plus, une condition, pas un délai).
  Rouge `71656dee`, vert `de5907a9`.
- Preuve : 20 passages de toute la classe, 20 verts.

## Défaut 3 · Nightly 20, plantage SlotTable à la fermeture

- **Non reproduit** : `ProjectSwitchLoopTest` (`6600e637`) ouvre deux projets tour à tour 25 fois depuis « Mes projets »,
  chacun joué un moment : vert, aucun plantage. Le test reste comme garde-fou.

## Défaut 4 · Tour6GuideCoquilleLookTest instable

- Cause : sous l'onglet Sons, le cône lumineux (`TabLight`, `Spaces.kt`) est dessiné à partir de positions notées sans
  redemander de dessin : l'image dépend du moment réel des redessins (pixel différent, horloge Compose figée).
- **Bloqué : fichier Spaces.kt pour défaut 4** (hors de la liste de ce lot).

## Défaut 5 · NavScreenshotTest instable

- Rouge (avant correction) : 4 passages de toute la classe en comparaison (`-Proborazzi.test.compare=true --rerun`),
  `sons_synth_take_actual.png` sort en deux versions différentes (empreintes md5 distinctes) : la barre du Guide montre
  « Ajoute une mélodie 34 % » (analyse d'avant la prise) ou l'étape suivante à 40 % (analyse d'après).
- Cause : la capture partait avant que le Guide relise le morceau après la prise (attente de 300 ms puis analyse sur un
  autre fil) ; l'attente ne couvrait que la toute première analyse.
- Correction : `shot()` attend que la barre du Guide montre ce que dit une analyse du morceau tel qu'il est (étape,
  pourcentage, compte), et échoue sinon. Rouge `83e9da35`, vert `16b436ee`, relecture `3c4d925e`.
- Preuve : 10 passages de toute la classe en comparaison, les 40 captures identiques à chaque passage. Les écarts avec les
  images de référence (23 sur 30) ne viennent pas de ce lot : références non touchées.

## Défaut 6 · RemixChantier10Test instable

- Rouge (avant correction) : `build/chantier10` absent, `testDebugUnitTest --tests RemixChantier10Test -Proborazzi.test.verify=true`
  → `eachFixOfTheCutEndIsOneTouch` échoue : « The original file (app/build/chantier10/share_overrun_pro.png) was not found ».
- Cause : les captures « share_overrun » sont des aperçus sans image de référence ; en mode vérification, Roborazzi les
  cherchait et échouait sur une construction propre.
- Correction : ces captures sont toujours enregistrées (`RoborazziTaskType.Record`). Vert `e8f1799d`.
- Preuve : 10 passages en vérification, `build/chantier10` effacé avant, 10 verts.

## Défaut 7 · mo17, « Remettre en rythme » de même taille

- **Bloqué : fichier RecordBar.kt pour défaut 7** (le bouton est dessiné là, hors de la liste de ce lot).

## Relecture neuve

Sous-agent neuf : rien de grave. Deux remarques appliquées (`3c4d925e`) : un seul ouvrier à la fois après l'effacement,
et une barre du Guide jamais relue fait échouer la capture au lieu de la prendre. Remarque laissée : les opérations en
attente finissent aussi après l'effacement (voulu : c'est la liste demandée par l'écran encore ouvert).
