# Tests instables

Un test de ce registre qui retombe se relance ; il ne devient jamais un « vrai rouge ».

- 2026-12-08 : RhythmHeadTutoTest.cellsInSightAt200[de] (« amenée tuto:techno:3 : les chapitres n'est jamais venu »), rouge une fois sur deux passages de la garde transverse du lot D, vert rejoué seul. Lot banc : après le rapport complet v24 de Benjamin.
- 2026-12-09 : moteur_v21_freqshift (engine/host-tests, « ratio < 0.6 », ligne 212), rouge en CI 1096 sur un moteur identique à la CI 1095 verte, vert à la relance. Lot banc : après le rapport complet v24 de Benjamin.
- 2026-12-09 : TutoKickSoundTest#theKickStepNowSaysShowsAndTicks (« Drum & bass » introuvable), rouge en CI 1096 (lot 6), vert à la relance. Lot banc : après le rapport complet v24 de Benjamin.
- 2026-12-09, lot I, preuve I1 : moteur_v21_freqshift rejoué 20 fois de suite sur une machine calme (4 cœurs, rien d'autre) : ratio médian 43 % une fois, 56 % une fois, 58 % cinq fois, 60 % douze fois, 61 % une fois ; la barre est à 60 % : le verdict suit l'horloge, pas le code. CI 1096 : 61 %.
- 2026-12-09, lot I, preuve I2 : TutoKickSoundTest#theKickStepNowSaysShowsAndTicks rejoué seul ici : rouge du premier coup, même message qu'en CI 1096 (« kit_chip » seulement dans l'arbre non fusionné : « Kit ▾ » coupé par le panneau). Cause : ce test ne fixe pas le catalogue des packs (ses voisins le font) ; le vrai catalogue arrive du réseau en temps réel, la carte du kit vient quand elle veut et grandit le panneau.
- 2026-12-09, lot I, preuve I3 : RhythmHeadTutoTest rejoué sous charge (8 boucles CPU, 4 cœurs) : rouge au 1er passage sur [de], même message. Journal : touche sur « Chapitres » (397 413), puis « tuto_chapters absent » 125 s : la carte du kit, arrivée du réseau juste après la touche, a pris la tête du panneau et « Chapitres » avec elle. Même cause que I2 : catalogue non fixé.
