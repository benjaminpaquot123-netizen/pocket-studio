# CHERCHE-18, zone « live » : défauts trouvés

Code cherché : `3d7ac8d15` (même appli que `3412c5719`). Rapport en cours d'écriture.

## Miettes (pistes non prouvées)

- a. `PadLiveController.kt:94` pad MIDI « Tenir », page changée pendant l'appui : le relâcher vise la page neuve.
- b. `loadPack(quiet=true)` rendu si un pack est déjà en route : la page suivante reste vide.
- c. Étoiles de défi et page écrites par `editQuietly` : un « Annuler » d'une modification plus ancienne les enlève.
- d. `PlayedTake.placeOnPad` : prise lâchée avant que le son soit rangé ; mémoire pleine = prise perdue.
- e. `placeOnPad` : temps bornés à 64 pour une prise de 16 mesures à plus de 4 temps.
- f. `PlayedTake.collect` : tempo lu à la fin de la prise.
- g. `PlayedTake.arm` : prise effacée avant de savoir si l'enregistrement part.
- h. `takeName()` ne regarde que les pads live : deux briques du même nom.
- i. Défi ouvert, un de ses pads vidé : défi impossible à finir.
- j. `PlaybackService` : refus du focus audio ignoré.
- l. `PerfShare.shareStems` : pad sans fichier sauté en silence.
- E1. `PadLiveController.kt:123` : un « Coup » du groupe qui sonne est rejoué au lieu d'être coupé.
- E2. `RhythmViewModel.kt:6014` : boucles au tempo du projet en direct, à leur vitesse d'origine dans « Pads live ».
- E3. `Performance.kt:377` : effet allumé sur le dernier temps d'une prise, jamais éteint dans la suite.
- E4. `RhythmViewModel.kt:5136` : « Tout remettre » pendant l'attente d'un effet : un temps d'effet écrit.
- E5. `RhythmViewModel.kt:5052` : « Drop » pendant l'attente d'un effet : idem sur le premier temps du Drop.
- E7. `RhythmViewModel.kt:6120` : pad vidé ou remplacé pendant une prise : ce qu'il a joué disparaît.
- E8. `LivePadTake.kt:61` : deux taps rapides sur un « Coup » : deux fois le coup au même endroit.
- E9. `RhythmViewModel.kt:5643` : boucle en attente quand on appuie sur ● : absente de la prise.
