# BENTEST-CMA47 : rapport (2026-12-29)

Branche `eq/bentest-cma47`, base 7d06064b64d6bddf672262f3fb15aa5024fafd8e. Rien n'est dit « corrigé » ici : tout est « tenté », jusqu'à ce qu'un testeur neuf le constate.

## Tests du lot et chemins (pour le pré-vol)

tests: *SimuConsignesTest *SimuBenjaminTest *RecetteRepriseTest *PaquetsTest
fichiers: app/src/benTest/java/com/pocketstudio/bentest/BenTestActivity.kt, app/src/benTest/java/com/pocketstudio/bentest/RecetteReprise.kt, app/src/benTest/java/com/pocketstudio/bentest/RecetteRobot.kt, app/src/test/java/com/pocketstudio/bentest/SimuBenjaminTest.kt, app/src/test/java/com/pocketstudio/bentest/SimuConsignesTest.kt

chemin: CMA-47, consigne suivie depuis un tuto déjà avancé | test: SimuConsignesTest#cma47_fromHomeAcrossTheGraph
chemin: CMA-47, même consigne depuis un morceau vide | test: SimuConsignesTest#cma47_filterCurve
chemin: Écran d'une question, signe « ↓ La suite », 360×640 | test: SimuBenjaminTest#p7_moreBelowIsSaidOnASmallScreen
chemin: Écran d'une question, signe « ↓ La suite », 360×640 à 200 % | test: SimuBenjaminTest#p7_moreBelowIsSaidOnASmallScreenInBigText
chemin: Écran d'une question, signe « ↓ La suite », 392×852 | test: SimuBenjaminTest#p7_moreBelowIsSaidOnThePhone
chemin: Écran d'une question, signe « ↓ La suite », 392×852 à 200 % | test: SimuBenjaminTest#p7_moreBelowIsSaidOnThePhoneInBigText

## Rouge de départ (constaté avant d'écrire)

- `SimuConsignesTest.cma47*` sur la base : `cma47_fromHomeAcrossTheGraph` rouge (« la courbe est dessinée et l'étape ne se valide pas, alors que rien ne dit où sont les mesures du Drop »), les autres verts.
- Tests rouges écrits puis commités (`cc6f6203`, « rouge: … ») : `cma47_fromHomeAcrossTheGraph` et `cma47_filterCurve` suivent maintenant la même consigne, mot à mot, depuis les deux départs ; quatre tests `SimuBenjaminTest.p7_moreBelowIsSaid…` (360×640 et 392×852, à 100 et 200 %). Rouges constatés : « la consigne CMA-47 ne dit pas « Recommencer le tuto (nouveau morceau vide) » » ; « du texte sous le pli, aucun signe » à 75, 126, 3 et 126 questions sur 126.

## Défaut 1 (grave) : CMA-47 — tenté

**Cause de fond.** La consigne dépendait de l'état du cours « Pro · Acid techno » sur le téléphone :
- cours neuf : morceau vide, le tuto crée « Drop », la consigne le range « × 4 » ; le Drop est tout le morceau (8 mesures), une courbe sur tout le graphe valide l'étape ;
- cours déjà avancé (chapitres 1 à 8) : morceau de 128 mesures, graphe ouvert sur « mes. 1 à 64 », Drop aux mesures 33 à 64, que rien ne nomme ; une courbe sur tout le graphe est refusée sans un mot.
Benjamin ne peut pas savoir dans quel cas il est.

**Ce qui est tenté.** La consigne ramène toujours au même état : « Chapitres », puis, sous la liste, « Recommencer le tuto (nouveau morceau vide) », puis de nouveau « Chapitres », « Le geste du filtre », « Créer la partie « Drop » », « × 4 », et « Dessine sur tout le graphe une courbe qui monte puis redescend ». Ce bouton existe dans la feuille « Chapitres » dans tous les états du cours (`app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt:2508`, tag `tuto_restart`) et ouvre toujours un morceau vide (`app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt:2816`). Il n'y a plus de « si tu vois… ».
- `app/src/benTest/java/com/pocketstudio/bentest/RecetteReprise.kt:18` : la consigne.
- `app/src/benTest/java/com/pocketstudio/bentest/RecetteRobot.kt:49` : le robot fait le même chemin (`tap=tuto_chapters;tap=tuto_restart;pause=3000;vu=tuto_panel@60000;tap=tuto_chapters;tap=tuto_chapter_8`), lit la même étape et laisse la courbe au doigt (gris, jamais rouge).
- `SimuConsignesTest.consigne()` : un seul chemin de test pour les deux départs ; il vérifie que chaque bouton nommé est dans la consigne, que « Recommencer » ouvre un autre morceau au chapitre 1, que le robot passe par `tuto_restart` avant le chapitre, puis dessine la courbe sur tout le graphe et exige « Bravo, c'est réussi ».

**Ce que ça coûte.** À chaque passage de CMA-47, le robot d'abord, puis Benjamin, créent chacun un morceau vide de plus, et le cours « Pro · Acid techno » en route repart au chapitre 1. « J'apprends » rouvrira ensuite ce morceau neuf ; l'ancien cours ne se reprend plus que par « Mes projets » (qu'il y reste bien n'a pas été joué). La consigne dit qu'on repart d'un morceau vide.

**La vraie réparation est dans l'appli (hors de ma fiche, non faite).**
- `app/src/main/java/com/pocketstudio/app/mixer/AutomationCard.kt:855` : le graphe écrit « mes. 1 à 64 », sans le nom des parties. Acceptation : « Quand je suis la consigne avec un tuto déjà avancé, je sais sur quelles mesures dessiner, sans chercher. »
- Le chapitre « Le geste du filtre » refuse une courbe dessinée hors du Drop sans dire pourquoi. Acceptation : « Quand ma courbe n'est pas sur le Drop, le tuto me dit où la dessiner. »
- Le tuto crée la partie « Drop » sans la mettre dans le morceau (d'où le détour par « Structure », « Parties », « × 4 » dans la consigne). Acceptation : « Quand je touche « Créer la partie « Drop » », le Drop est dans le morceau, je peux dessiner tout de suite. »
Les trois tests de mesure `cma47_fromHomeOnTheDropBars`, `cma47_howFarFromTheDropBars` et `cma47_filterCurveAfterTheChaptersBefore` restent tels quels : ils gardent la preuve sur le morceau avancé.

## Défaut 2 (gêne) : la suite sous le pli — tenté

- `app/src/benTest/java/com/pocketstudio/bentest/BenTestActivity.kt` : sur l'écran d'une question (réponses fixes), les mots sont dans le cadre `ScrollHintBox` de l'appli (`ui-components/src/main/java/com/pocketstudio/ui/ScrollHint.kt`, règle 17 de `docs/DESIGN.md`) : fondu en bas et pastille « ↓ La suite » dans sa propre bande, juste au-dessus de ✅ ❌ ; elle s'en va quand on est en bas ; la toucher fait défiler. L'accueil et le paquet en cours ne changent pas.
- `SimuBenjaminTest.p7_*` : pour chaque question des paquets, aux quatre tailles : ✅ ❌ « Passer » entiers en haut et en bas ; signe présent s'il reste quelque chose plus bas ; signe absent quand tout tient ou quand on est en bas.
- Deux retouches de mes tests rouges après le rouge, sans les affaiblir : « être en bas » se mesure au vrai bas de la zone (le bouton « Ouvrir BenStudio pour essayer » visible ne suffit pas, il reste des lignes dessous) ; « tout est à l'écran » veut dire que rien ne défile (à 360×640, DIALOG-93 a ses trois textes en vue mais le bas du paquet dessous : le signe y est juste).
- Captures regardées en entier : `e-suite-telephone`, `e-suite-en-bas-telephone`, `e-suite-petit-grand-texte` (dans `app/build/simu-captures`, non commitées).

## Ce qui a été joué

- Famille `com.pocketstudio.bentest.*` entière sur l'arbre du commit « vert » (09638a327d40ec1e317e7b59186f84193a78a958) : 693 tests (les 689 d'avant et les 4 `p7_*`), 0 rouge, en 1 h 06. **À savoir** : Gradle a fini par une erreur de son propre rangement (`NoSuchFileException … in-progress-results-generic.bin`), sans écrire ses fichiers XML. Le compte vient du fichier brut qu'il a laissé (`results-generic.bin`) : 693 résultats, tous à l'état « réussi », aucun texte d'échec dedans. Ce n'est pas le résumé habituel de Gradle : la CI du paquet fera foi.
- Ciblés, avant ce grand tour : `cma47_fromHomeAcrossTheGraph` (77 s), `cma47_filterCurve` (97 s), `cma47_filterCurveAfterTheChaptersBefore`, `cma47_fromHomeOnTheDropBars`, `p5_*`, `p6_*` : verts.
- Après la relecture neuve (commit suivant : le départ avancé prouvé, « sous la liste ») : `SimuConsignesTest.cma47*` (5), `RecetteRepriseTest` et `PaquetsTest` : 29 tests, 0 rouge, par le résumé habituel de Gradle cette fois. La famille entière n'a pas été rejouée après ce petit commit (un test resserré et trois mots d'une consigne).
- `scripts/bench/garde-transverse.sh` : VERT, 48 classes, 757 tests, 16 min (sur l'arbre du commit « vert »).
- `scripts/bench/selftest.sh` : vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés.
- Relecture neuve : `docs/audits/ultra/bentest-cma47-relecture.md`.
- Pré-vol `scripts/bench/pre-vol.sh bentest cma47` : joué après la relecture ; son résultat est dans le message « fini » (il ne peut pas être écrit ici sans changer la branche après la relecture).

## Ce qui n'est pas vert

- Rien de rouge connu dans ce qui a été joué.
- Le défaut de fond reste dans l'appli (les trois points ci-dessus) : la consigne le contourne, elle ne le répare pas.

## Ce qui n'a pas été joué

- Aucun essai sur un vrai téléphone : ni la consigne, ni le robot de CMA-47 (classé « tuto », il ne se joue pas sous le simulateur ; seule sa recette est lue et comparée à la consigne).
- La carte du kit de sons (« Télécharger » / « Plus tard ») qui peut suivre le tuto sur un vrai téléphone après « Recommencer » : pas vérifié qu'elle ne gêne pas « Créer la partie « Drop » ». Avec cette consigne, ce cas devient celui de tout le monde.
- Très grande police avec l'en-tête du tuto réduit : pas établi que « Chapitres » reste affiché (risque d'avant le lot).
- Cours fini, cours quitté, autre cours en route : lus dans le code par le relecteur (la consigne reste faisable), pas joués.
- Que l'ancien morceau du cours reste dans « Mes projets » après « Recommencer ».
- La famille entière par le résumé habituel de Gradle (voir plus haut), et aucune CI.

## Remarques de la relecture laissées telles quelles (détails)

- `SimuBenjaminTest.suiteAnnoncee` prend la première zone défilante de l'écran pour celle des mots : vrai aujourd'hui, à resserrer si l'écran change d'ordre.
- Les captures de `courbe()` s'appellent `c-CMA-47-…`, celles de la consigne `e-CMA-47-…` : deux préfixes pour un même parcours.
