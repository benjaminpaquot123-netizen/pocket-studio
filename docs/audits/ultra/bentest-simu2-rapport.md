# BENTEST-SIMU2 : rapport (2026-12-29)

Code testé : b31bed85e7a23e69080682028918eb2f23b5c109 (tête finie d'eq/bentest-cma47). Aucun code de l'appli ni de BenStudio Test n'a été touché.
Tout ce qui suit est « constaté en simulation » (Robolectric, sans émulateur, sans son) : **le vrai téléphone n'a pas été joué**.
Tests ajoutés : `app/src/test/java/com/pocketstudio/bentest/SimuCma47EtatsTest.kt` (16 tests). Taille par défaut : 392×852 dp. Aucun test existant n'est modifié.

## 1. CMA-47, la consigne suivie mot à mot

| Départ | Taille | Résultat |
|---|---|---|
| Morceau vide ; tuto avancé (chapitres 1 à 8 faits) (`SimuConsignesTest.cma47*`, 5 tests) | 411×860 | vert, « Bravo, c'est réussi » |
| Cours fini, cours quitté, autre cours en route (`aCourseFinished`, `aCourseLeft`, `anotherCourseUnderWay`) | 392×852 | vert, « Bravo, c'est réussi », mais il faut remonter la page pour trouver « Morceau » (défaut S2-1) |
| Tuto avancé, police à 200 % (`veryLargeText`) | 392×852 | vert, avec 2 remontées |
| Tuto avancé, police à 200 % (`veryLargeTextSmall`) | 360×640 | **rouge** : la courbe dessinée n'est pas celle du doigt, l'étape ne se valide pas (défaut S2-2) |

`SimuConsignesTest` ne voyait pas S2-1 : son geste de toucher fait défiler tout seul jusqu'au bouton (`performScrollTo`), ce qu'un doigt ne fait pas.

Signe « ↓ La suite » aux quatre tailles (`SimuBenjaminTest.p7_*`) : 4 verts sur 4 (360×640 et 392×852, à 100 et à 200 %).

## Défauts trouvés

### S2-1 (moyen) : « Morceau » est caché au moment où la consigne le demande
- Où : `app/src/main/java/com/pocketstudio/app/mixer/AutomationCard.kt:508` (la page glisse d'elle-même jusqu'au graphe) ; la rangée « Boucle / Par partie / Morceau » est à la ligne 575 du même fichier.
- Ce que Benjamin verrait : il touche « Coupure », l'écran descend au graphe. La consigne dit « Morceau », mais ce bouton est passé au-dessus de l'écran. Il voit « Sur 1 mesure. » et « Sur toute la partie · 2 mes. », et peut les prendre pour ce qu'on lui demande. Il doit remonter la page (1 glissement en 392×852, 2 en 360×640), toucher, puis redescendre au graphe.
- Mesure : absent de l'écran en 392×852 et en 360×640 ; 6 dp visibles en 411×860.
- Tests rouges : `songButtonShownAfterTheSetting`, `…Wide`, `…Small`.
- Acceptation : « Quand je viens de choisir « Coupure », je vois « Morceau » en entier, sans chercher. »

### S2-2 (moyen ; grave en 360×640 à 200 %) : le graphe bouge sous le doigt au premier point
- Où : `app/src/main/java/com/pocketstudio/app/mixer/MixerScreen.kt:585` (la phrase « Rien ne bouge encore… » devient « 1 réglage bouge tout seul. », plus courte) et `Console.kt:293` (l'icône « Ce qui bouge sur cette piste » qui apparaît). Ces deux blocs sont au-dessus du graphe dans la même page et changent dès le premier point. C'est l'explication la plus probable : les deux changements sont constatés à l'écran, la part de chacun n'est pas mesurée.
- Ce que Benjamin verrait : il commence sa courbe et le graphe glisse sous son doigt ; le trait fait un saut après le premier point.
- Mesure (graphe de 136 dp de haut) : 18 dp vers le haut en 392×852 et 411×860 ; 38 dp vers le bas en 360×640 ; à 200 %, 35 dp vers le haut en 392×852 et 70 dp en 360×640. Dans ce dernier cas, les points enregistrés sont 32, 0, 11, 23, 17, 0, 0, 0 % au lieu d'une montée puis d'une descente : le chapitre refuse la courbe.
- Tests rouges : `theGraphStaysUnderTheFinger`, `…Wide`, `…Small`, `veryLargeTextSmall`.
- Acceptation : « Quand je dessine ma courbe, elle suit mon doigt du début à la fin, le graphe ne bouge pas. »

### S2-3 (léger) : « Chapitres » écrasé en très grande police sur un petit écran
- Où : `app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt:2095` et `:2099` (la rangée « Précédent / Chapitres / Suivant »).
- Ce que Benjamin verrait : en 360×640 à 200 %, à l'étape du filtre, « Chapitres » n'est plus qu'un « c » de 5 dp de large ; « Précédent » et « Suivant » sont coupés en bas. La consigne ne le demande pas à ce moment-là, d'où « léger ».
- Test rouge : `veryLargeTextChaptersAtTheStepSmall`.
- Acceptation : « En très grande police, je lis « Chapitres » en entier à chaque étape. »
