# Lot C2 · BenStudio Test (v23)

Branche `eq/bentest-v23`, base `c4284483`. Chaque défaut : un test rouge d'abord, puis le vert.

| Défaut | Cause, en une phrase | État | Preuve |
|---|---|---|---|
| D1 | Le programme v23 reprenait les 74 scénarios déjà réussis au lieu des 4 ratés. | corrigé (test) | `ProgrammeV23Test`, commits c3458baa → 78545e15 |
| D1 suite | « Tout tester » proposait encore 12 étapes du robot que la v23 avait vues vertes. | corrigé (test) | `ProgrammeV23Test`, commits 9baf5ef4 → baac8e7d |
| D2 | Quand l'appli passait en arrière-plan, le robot continuait et ratait le scénario au lieu d'attendre son retour. | corrigé (test) | `PauseSortieTest`, commits d68408fc → 4a02400c |
| D3 | L'écran de BenStudio Test passait devant le studio pendant une sortie, et le robot perdait le studio. | corrigé (test) | `PauseSortieTest`, commits 65053f5b → b948f30d |
| D4 | Retiré du lot par le chef : il part au lot D (moteur). | retiré | commits 9a3a2616 et 02f348d1 annulés par 89b25436 et eb7e28a1 |
| D5 Structure | La partie en cours redessinait toute sa ligne à chaque pas, parce que son remplissage n'avait pas son propre calque. | corrigé (test) : 134 recompositions au lieu de toute la ligne à chaque pas | `PlayingRecomposeTest.structurePartsDrawTheStepInTheirOwnLayers`, commits acf4772d → f1c961b4 |
| D5 Sons | Les cases vides suivaient la tête de lecture, et chaque pad se recomposait entier (nom compris) quand il s'allumait. | **corrigé (test)** : seules les cases avec un coup suivent la tête ; la lumière du pad a sa propre portée (`PadGlow`). `AppRoot.kt` n'apparaît pas dans la mesure : pas touché. | 257 → 150 recompositions sur 60 pas ; `PlayingRecomposeTest` : `SONS_MAX` 400 → 180 |
| D6 | Il n'y avait aucun repère de la course entière : une pastille « Partie x/y · Test n / total » s'affiche maintenant en haut (les « parties » seulement pour « Tout tester »), dans la bande de l'heure, au-dessus du studio pendant les scénarios du robot, et sur l'écran des contrôles. Elle ne cache aucun bouton visé par le robot, ne prend aucun toucher, et le robot ne la lit pas. Aucun crochet dans `src/main`. | corrigé (test) | `PastilleTest`, commits 414f71a9 → b4637fd1 ; captures `app/build/outputs/roborazzi/c2/` (contrôle, Structure, Sons) |
| D7 P-G2 | Le robot cherchait le bouton de la chronologie dans l'onglet Structure, où il n'existe pas : on y passe par l'interrupteur « Chronologie ». | corrigé (test) | `RecettesV23Test.pG2…`, commits 5ed33e3d → b294a99e |
| D7 P-g10 | Le menu d'une partie ne s'ouvre que par un appui long sur la partie, et le robot ne savait pas faire d'appui long. | corrigé (test) | `RecettesV23Test.pG10…`, commits 5ed33e3d → b294a99e |
| D7 REV-73 | Le robot lisait le nom de la scène seulement dans l'arbre fusionné, où le texte du bouton est caché par son conteneur. | corrigé (test) | `RecettesV23Test.rev73…`, commits 5ed33e3d → b294a99e |
| CS-5 | La recette attendait l'ancienne fiche de partie, qui se fermait après « Fill à la fin ». Avec le lot D, la fiche reste ouverte, dit « Fait », et « Fermer » la ferme. | mis à jour (à constater une fois le lot D entré) | `ScenariosV15.kt` CS-5, V15BenTestTest + ScenariosTest verts |

Pas d'APK construite (consigne du lot).
