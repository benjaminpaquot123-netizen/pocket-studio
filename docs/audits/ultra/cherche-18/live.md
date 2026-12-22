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
- S1. `RhythmViewModel.kt:5346` : « ■ Tout » puis ■ d'une colonne : la lecture continue en silence.
- S2. `RhythmViewModel.kt:10635`, `5842` : ■ pendant l'enregistrement d'une case : prise perdue ou musique qui repart en quittant.
- S3. `Scenes.kt:433` : « Dupliquer » et « Nouvelle partie » prennent une brique qui porte un passage Remix.
- S4. `RhythmViewModel.kt:5809` : prise au micro posée dans une autre colonne, mais l'ancienne colonne est lancée.
- S5. `LiveRemixCellMenu.kt:53` : hors 4 temps, « Début : mesure N » faux.
- S6. `LiveScreen.kt:380` : Retour avec un menu de case ouvert quitte tout le Live.
- S7. `LiveScreen.kt:426` : « Copier une autre case » se ferme sur une case refusée.
- S8. `RhythmViewModel.kt:5736` : enregistrer une case audio pendant qu'un son se range : lecture lancée, rien d'enregistré.
- S9. `Scenes.kt:391` : le passage Remix ne suit pas une brique dupliquée.
- S10. `LiveCells.kt:275` : « Vider la case » vide toutes les cases du clip.
- S11. `LiveScreen.kt:1302` : glisser depuis une case Remix coupée au Mix la remet au son.
- S12. `RhythmViewModel.kt:5539` : choix « Nouvelle version » en attente de prise : alerte « Plus aucune partie » fausse.
- S14. `Performance.kt:315` : « Cases » (nombre de lignes) revient en arrière avec « Annuler la prise ».

Miettes, passage 3 (rouges) :
- `Pads#aTakeRefusedByTheBricksIsKept` : PlayedTake.kt `placeInBrick` rend la prise avant que `placeInCell` ait fini ; huit pistes audio prises : prise perdue, « Ta prise est dans une brique » dit quand même.
- `Perf#aFullPhoneIsSaidInWords` : PerfShare.kt:188-192 montre `e.message` brut (chemin et anglais).
- `Grille#aColumnSilencedByASoloInMixIsShownMuted` : RhythmViewModel.kt:4758 `liveCutElsewhere` ignore le solo.
- `playback/Cherche18LiveAppelTest#playDuringACallDoesNotPlayOverIt` : PlaybackService.kt:114 ignore la réponse de `requestAudioFocus`.
