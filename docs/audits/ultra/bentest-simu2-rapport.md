# BENTEST-SIMU2 : rapport (2026-12-29)

tests: *SimuCma47EtatsTest
fichiers: app/src/test/java/com/pocketstudio/bentest/SimuCma47EtatsTest.kt
chemin: Mixeur, « Morceau » visible après le choix du réglage | test: SimuCma47EtatsTest#songButtonShownAfterTheSetting
chemin: Mixeur, le graphe reste sous le doigt | test: SimuCma47EtatsTest#theGraphStaysUnderTheFinger
chemin: Tuto, « Chapitres » en 360×640 à 200 % | test: SimuCma47EtatsTest#veryLargeTextChaptersAtTheStepSmall
chemin: Consigne CMA-47, cours fini | test: SimuCma47EtatsTest#aCourseFinished
chemin: Consigne CMA-47, cours quitté | test: SimuCma47EtatsTest#aCourseLeft
chemin: Consigne CMA-47, autre cours en route | test: SimuCma47EtatsTest#anotherCourseUnderWay

Code testé : b31bed85e7a23e69080682028918eb2f23b5c109 (tête finie d'eq/bentest-cma47). Aucun code de l'appli ni de BenStudio Test n'a été touché.
Tout ce qui suit est « constaté en simulation » (Robolectric, sans émulateur, sans son) : **le vrai téléphone n'a pas été joué**.
Tests ajoutés : `app/src/test/java/com/pocketstudio/bentest/SimuCma47EtatsTest.kt` (20 tests). Taille par défaut : 392×852 dp. Aucun test existant n'est modifié.

## 1. CMA-47, la consigne suivie mot à mot

| Départ | Taille | Résultat |
|---|---|---|
| Morceau vide ; tuto avancé (chapitres 1 à 8 faits) (`SimuConsignesTest.cma47*`, 5 tests) | 411×860 | vert, « Bravo, c'est réussi » |
| Cours fini, cours quitté, autre cours en route (`aCourseFinished`, `aCourseLeft`, `anotherCourseUnderWay`) | 392×852 | vert, « Bravo, c'est réussi », mais il faut remonter la page pour trouver « Morceau » (défaut S2-1) |
| Morceau vide et tuto avancé, police à 200 % (`veryLargeText`, `veryLargeTextFromChapterNine`) | 392×852 | verts, avec 2 remontées chacun |
| Morceau vide et tuto avancé, police à 200 % (`veryLargeTextSmall`, `veryLargeTextFromChapterNineSmall`) | 360×640 | **rouges** : la courbe dessinée n'est pas celle du doigt, l'étape ne se valide pas (défaut S2-2). Depuis le tuto avancé, un doigt serait sans doute arrêté plus tôt : le robot touche un « Chapitres » de 5 dp de large (S2-3) |

Un « vert » veut dire que l'étape se valide, pas que la courbe suit le doigt : elle ne le suit à aucune des tailles jouées (S2-2).

`SimuConsignesTest` ne voyait pas S2-1 : son geste de toucher fait défiler tout seul jusqu'au bouton (`performScrollTo`), ce qu'un doigt ne fait pas. Les parcours ajoutés gardent cette aide pour un bouton déjà visible mais coupé ; pour « Morceau », ils comptent les remontées.

Signe « ↓ La suite » aux quatre tailles (`SimuBenjaminTest.p7_*`) : 4 verts sur 4 (360×640 et 392×852, à 100 et à 200 %).

## Défauts trouvés

### S2-1 (moyen) : « Morceau » est caché au moment où la consigne le demande
- Où : `app/src/main/java/com/pocketstudio/app/mixer/AutomationCard.kt:508` (la page glisse d'elle-même jusqu'au graphe) ; la rangée « Boucle / Par partie / Morceau » est à la ligne 575 du même fichier.
- Ce que Benjamin verrait : il touche « Coupure », l'écran descend au graphe. La consigne dit « Morceau », mais ce bouton est passé au-dessus de l'écran. Il voit « Sur 1 mesure. » et « Sur toute la partie · 2 mes. », et peut les prendre pour ce qu'on lui demande. Il doit remonter la page (1 glissement en 392×852, 2 en 360×640), toucher, puis redescendre au graphe. Pire cas, 360×640 à 200 % : 5 remontées, puis 13 petits glissements pour revoir le graphe entier.
- Mesure : absent de l'écran en 392×852 et en 360×640 ; 6 dp visibles en 411×860.
- Tests rouges : `songButtonShownAfterTheSetting`, `…Wide`, `…Small`.
- Acceptation : « Quand je viens de choisir « Coupure », je vois « Morceau » en entier, sans chercher. »

### S2-2 (moyen ; grave en 360×640 à 200 %) : le graphe bouge sous le doigt au premier point
- Où : `app/src/main/java/com/pocketstudio/app/mixer/MixerScreen.kt:585` et `:597` à `:616`, la carte « Automatiser », au-dessus du graphe dans la même page. Au premier point, sa phrase « Rien ne bouge encore… » devient « 1 réglage bouge tout seul. », plus courte, et son bouton « Automatiser » devient « Voir les courbes », plus long.
- Mesuré : la carte change de hauteur exactement autant que le graphe se déplace : 148 à 130 dp en 392×852 et 411×860, 148 à 186 en 360×640 ; à 200 %, 302 à 267 en 392×852 et 337 à 267 en 360×640. Déduit du code, non mesuré à part : en 360×640, la carte grandit parce que les deux boutons passent l'un sous l'autre.
- Ce que Benjamin verrait : il commence sa courbe et le graphe glisse sous son doigt ; le trait fait un saut après le premier point.
- Mesure (graphe de 136 dp de haut) : 18 dp vers le haut en 392×852 et 411×860 ; 38 dp vers le bas en 360×640 ; à 200 %, 35 dp vers le haut en 392×852 et 70 dp en 360×640. Dans ce dernier cas, les points enregistrés sont 32, 0, 11, 23, 17, 0, 0, 0 % au lieu de 32, 44, 62, 80, 68, 50, 38, 20 % (le trait du doigt) : le chapitre refuse la courbe. En 392×852 à 100 %, tous les points sauf le premier sont 13 points trop bas. En 360×640 à 100 %, c'est l'inverse : 32, 72, 90, 100, 96, 78, 66, 48 %, environ 28 points trop haut, le sommet écrêté. Dans ces deux cas la courbe monte et descend quand même, et l'étape se valide : elle est fausse sans que rien ne le dise.
- Tests rouges : `theGraphStaysUnderTheFinger`, `…Wide`, `…Small`, `veryLargeTextSmall`, `veryLargeTextFromChapterNineSmall`.
- Acceptation : « Quand je dessine ma courbe, elle suit mon doigt du début à la fin, le graphe ne bouge pas. »

### S2-3 (moyen, 360×640 à 200 % seulement) : « Chapitres » écrasé en très grande police sur un petit écran
- Où : `app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt:2095` et `:2099` (la rangée « Précédent / Chapitres / Suivant »).
- Ce que Benjamin verrait : en 360×640 à 200 %, « Chapitres » n'est plus qu'une colonne de lettres minuscules de 5 dp de large, entre « Précédent » et « Suivant ». C'est le cas à l'étape du filtre, et aussi en ouvrant un tuto déjà au chapitre 9, là où la consigne demande « Chapitres » pour la première fois : il ne le trouverait sans doute pas. À l'étape du filtre, « Précédent » et « Suivant » sont aussi coupés en bas.
- Tests rouges : `veryLargeTextFirstChaptersSmall`, `veryLargeTextChaptersAtTheStepSmall`. Verts en 392×852.
- Acceptation : « En très grande police, je lis « Chapitres » en entier à chaque étape. »

### Remarques sans test (gêne d'aspect, 360×640 à 200 %)
- « Précédent » se coupe au milieu du mot (« Précéden / t »), « Lire la suite » passe derrière le grand bouton, le nom du morceau disparaît de la barre du haut. La liste des chapitres n'en montre que deux à la fois (elle défile bien).

## 2 et 3. Les classes Simu* et la famille com.pocketstudio.bentest.*

Une seule compilation Gradle à la fois, trois processus de test côte à côte (réglage passé par un fichier hors du dépôt), 53 min 25 s. Gradle a écrit tous ses résultats, sans planter : 93 fichiers XML lisibles, un par classe.

| | Classes | Tests | Rouges | Sautés |
|---|---|---|---|---|
| Famille entière | 93 | 709 | 8 | 0 |
| dont tests d'avant ce lot | 92 | 693 | **0** | 0 |
| dont `SimuCma47EtatsTest` (ajouté) | 1 | 16 | 8 | 0 |

- Simu* (compris dans la famille) : `SimuBenjaminTest` 22, `SimuConsignesTest` 22, `SimuPiloteTest` 9, tous verts ; `SimuCma47EtatsTest` 16, dont 8 rouges.
- Compte vérifié contre le code : chaque classe de test du dossier a son fichier XML, aucune ne manque.
- Après la relecture, 4 tests ont été ajoutés à `SimuCma47EtatsTest`, et des mesures imprimées. La famille entière n'a pas été rejouée ensuite : seul ce fichier de test a changé. Cette classe a été rejouée entière avec les deux premiers (18 tests, 9 rouges : les 8 mêmes et `veryLargeTextFromChapterNineSmall`) ; les deux derniers ont tourné à part (2 tests, 1 rouge : `veryLargeTextFirstChaptersSmall`).
- **Total, tous tours réunis : 713 tests différents, 10 rouges, 0 sauté.**
- Les 8 premiers rouges sont rouges dans chacun de leurs tours depuis que leur test est au point (trois au moins), donc pas « instables ». Les 2 derniers n'ont tourné qu'une fois chacun ; leurs mesures sont les mêmes que celles des autres tests du même cas.

## 4. Ce que le lot précédent n'avait pas joué

| Question | Constaté en simulation |
|---|---|
| La carte du kit de sons gêne-t-elle « Créer la partie « Drop » » ? | Non. Elle est au-dessus et ne le recouvre pas : carte 426 à 474 dp et bouton 556 à 608 en 392×852 ; carte 166 à 214 et bouton 340 à 392 en 360×640. Sans toucher la carte, la consigne va au bout. (Le kit proposé vient d'un faux catalogue de test, pas du réseau.) |
| « Chapitres » reste-t-il visible en très grande police ? | À 200 % en 392×852 : oui partout. En 360×640 : oui au chapitre 1, **non** quand le tuto est au chapitre 9, avant « Recommencer » comme à l'étape du filtre (S2-3). |
| Consigne faisable avec un cours fini, quitté, ou un autre cours en route ? | Oui, les trois vont jusqu'à « Bravo, c'est réussi », avec la gêne S2-1. |
| L'ancien morceau reste-t-il dans « Mes projets » après « Recommencer » ? | Oui : l'ancien et le neuf y sont, l'ancien s'ouvre et son cours n'a pas reculé (`theFormerSongStaysInMyProjects`). |

## 5. Le parcours entier

Constaté vert par `SimuBenjaminTest` (rejoué dans la famille) : l'accueil ne montre que les paquets et le rapport (`p1`) ; chaque paquet se joue jusqu'au bout (`p2`) ; un paquet arrêté n'est pas vert et reprend où il en était (`p3`) ; « Générer rapport » ne prend que les verts (`p4_theReportTakesOnlyTheGreenPacks`) ; rotation, appel, écran éteint et double toucher ne perdent rien (`p5`).

## Phrases d'acceptation

- « Quand je suis la consigne avec un tuto déjà avancé, je sais sur quelles mesures dessiner, sans chercher. » : **à moitié tenue**. Les mesures, oui : on dessine sur tout le graphe. « Sans chercher », non : il faut chercher « Morceau » (S2-1).
- « Quand il reste du texte plus bas, je le vois tout de suite, et le signe disparaît quand je suis en bas. » : tenue en simulation, aux quatre tailles.

## Verdict : rouge (S2-1, S2-2, S2-3)

BenStudio Test lui-même (paquets, vert, rapport, signe « La suite ») : aucun rouge. Les trois défauts sont dans l'appli, sur le chemin de la seule question CMA-47. En 392×852 à 100 %, Benjamin arrive au bout, mais en cherchant « Morceau » et avec un graphe qui bouge sous son doigt.

Comptes : 713 joués, 0 sauté, 10 rouges (3 pour S2-1, 5 pour S2-2, 2 pour S2-3).

## Ce qui n'est pas vert

- S2-1, S2-2 et S2-3 : 10 tests rouges, laissés rouges exprès sur la branche.

## Ce qui n'a pas été joué

- Le vrai téléphone, et tout ce qu'il est seul à dire : le son, le vrai toucher, la vitesse, la mise à jour réelle.
- « Télécharger » sur la carte du kit : le test vérifie seulement qu'aucun téléchargement ne part tout seul. « Plus tard » n'a pas été touché non plus.
- La famille entière d'un seul tour avec les 4 derniers tests ajoutés.
- Le geste de finir ou de quitter un cours : ces états sont posés tout faits au départ du test, seule la consigne est jouée ensuite.
- Le robot de BenStudio Test sur CMA-47 : classé « tuto », il ne se joue pas sous le simulateur.
- Les autres tailles d'écran, le téléphone couché et la tablette pour CMA-47.
- La garde transverse et le self-test du banc : pas demandés par la fiche, aucun code de l'appli n'a changé.
