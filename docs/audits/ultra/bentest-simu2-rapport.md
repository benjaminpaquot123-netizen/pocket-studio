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
- Mesure (graphe de 136 dp de haut) : 18 dp vers le haut en 392×852 et 411×860 ; 38 dp vers le bas en 360×640 ; à 200 %, 35 dp vers le haut en 392×852 et 70 dp en 360×640. Dans ce dernier cas, les points enregistrés sont 32, 0, 11, 23, 17, 0, 0, 0 % au lieu de 32, 44, 62, 80, 68, 50, 38, 20 % (le trait du doigt) : le chapitre refuse la courbe. En 392×852 à 100 %, tous les points sauf le premier sont 13 % trop bas ; la courbe monte et descend quand même, et l'étape se valide.
- Tests rouges : `theGraphStaysUnderTheFinger`, `…Wide`, `…Small`, `veryLargeTextSmall`.
- Acceptation : « Quand je dessine ma courbe, elle suit mon doigt du début à la fin, le graphe ne bouge pas. »

### S2-3 (léger) : « Chapitres » écrasé en très grande police sur un petit écran
- Où : `app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt:2095` et `:2099` (la rangée « Précédent / Chapitres / Suivant »).
- Ce que Benjamin verrait : en 360×640 à 200 %, à l'étape du filtre, « Chapitres » n'est plus qu'un « c » de 5 dp de large ; « Précédent » et « Suivant » sont coupés en bas. La consigne ne le demande pas à ce moment-là, d'où « léger ».
- Test rouge : `veryLargeTextChaptersAtTheStepSmall`.
- Acceptation : « En très grande police, je lis « Chapitres » en entier à chaque étape. »

### Remarques sans test (gêne d'aspect, 360×640 à 200 %)
- « Précédent » se coupe au milieu du mot (« Précéden / t »), « Lire la suite » passe derrière le grand bouton, le nom du morceau disparaît de la barre du haut. La liste des chapitres n'en montre que deux à la fois (elle défile bien).

## 2 et 3. Les classes Simu* et la famille com.pocketstudio.bentest.*

Une seule compilation Gradle, trois processus de test côte à côte (réglage passé par un fichier hors du dépôt), 53 min 25 s. Gradle a écrit tous ses résultats, sans planter : 93 fichiers XML lisibles, un par classe.

| | Classes | Tests | Rouges | Sautés |
|---|---|---|---|---|
| Famille entière | 93 | 709 | 8 | 0 |
| dont tests d'avant ce lot | 92 | 693 | **0** | 0 |
| dont `SimuCma47EtatsTest` (ajouté) | 1 | 16 | 8 | 0 |

- Simu* (compris dans la famille) : `SimuBenjaminTest` 22, `SimuConsignesTest` 22, `SimuPiloteTest` 9, tous verts ; `SimuCma47EtatsTest` 16, dont 8 rouges.
- Compte vérifié contre le code : chaque classe de test du dossier a son fichier XML, aucune ne manque.
- Les 8 rouges ont aussi été joués hors de la famille, dans des tours où seule cette classe tournait : même résultat à chaque fois, donc pas « instables ».

## 4. Ce que le lot précédent n'avait pas joué

| Question | Constaté en simulation |
|---|---|
| La carte du kit de sons gêne-t-elle « Créer la partie « Drop » » ? | Non. Elle est au-dessus et ne le recouvre pas : carte 426 à 474 dp et bouton 556 à 608 en 392×852 ; carte 166 à 214 et bouton 340 à 392 en 360×640. Sans toucher la carte, la consigne va au bout. |
| « Chapitres » reste-t-il visible en très grande police ? | Oui avant et après « Recommencer », aux deux tailles à 200 %. À l'étape du filtre : oui en 392×852, non en 360×640 (S2-3). |
| Consigne faisable avec un cours fini, quitté, ou un autre cours en route ? | Oui, les trois vont jusqu'à « Bravo, c'est réussi », avec la gêne S2-1. |
| L'ancien morceau reste-t-il dans « Mes projets » après « Recommencer » ? | Oui : l'ancien et le neuf y sont, l'ancien s'ouvre et son cours n'a pas reculé (`theFormerSongStaysInMyProjects`). |

## 5. Le parcours entier

Constaté vert par `SimuBenjaminTest` (rejoué dans la famille) : l'accueil ne montre que les paquets et le rapport (`p1`) ; chaque paquet se joue jusqu'au bout (`p2`) ; un paquet arrêté n'est pas vert et reprend où il en était (`p3`) ; « Générer rapport » ne prend que les verts (`p4_theReportTakesOnlyTheGreenPacks`) ; rotation, appel, écran éteint et double toucher ne perdent rien (`p5`).

## Phrases d'acceptation

- « Quand je suis la consigne avec un tuto déjà avancé, je sais sur quelles mesures dessiner, sans chercher. » : **à moitié tenue**. Les mesures, oui : on dessine sur tout le graphe. « Sans chercher », non : il faut chercher « Morceau » (S2-1).
- « Quand il reste du texte plus bas, je le vois tout de suite, et le signe disparaît quand je suis en bas. » : tenue en simulation, aux quatre tailles.

## Verdict : rouge (S2-1, S2-2, S2-3)

BenStudio Test lui-même (paquets, vert, rapport, signe « La suite ») : aucun rouge. Les trois défauts sont dans l'appli, sur le chemin de la seule question CMA-47. En 392×852 à 100 %, Benjamin arrive au bout, mais en cherchant « Morceau » et avec un graphe qui bouge sous son doigt.

Comptes : 709 joués, 0 sauté, 8 rouges (3 pour S2-1, 4 pour S2-2, 1 pour S2-3).

## Ce qui n'est pas vert

- S2-1, S2-2 et S2-3 : 8 tests rouges, laissés rouges exprès sur la branche.

## Ce qui n'a pas été joué

- Le vrai téléphone, et tout ce qu'il est seul à dire : le son, le vrai toucher, la vitesse, la mise à jour réelle.
- « Télécharger » sur la carte du kit : le test vérifie seulement qu'aucun téléchargement ne part tout seul. « Plus tard » n'a pas été touché non plus.
- Le geste de finir ou de quitter un cours : ces états sont posés tout faits au départ du test, seule la consigne est jouée ensuite.
- Le robot de BenStudio Test sur CMA-47 : classé « tuto », il ne se joue pas sous le simulateur.
- Les autres tailles d'écran, le téléphone couché et la tablette pour CMA-47.
- La garde transverse et le self-test du banc : pas demandés par la fiche, aucun code de l'appli n'a changé.
