# Relecture neuve du lot C18T-N12

relu : 9ed89575978080db4eab77f1e0348941cdbc4862

## Constats

Les pas sont comptés à partir de 0. « Longueur N » = la puce de N mesures. « Simulé » = modèle Python de `withSteps`, `fill` et `withBeatsPerBar`, comparé à 27dcb921a.

1. **gêne** (élargie par ce lot, non avouée) : des coups effacés reviennent. `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:12103-12111` (`clearPad`) et `project-model/src/main/kotlin/com/pocketstudio/model/Project.kt:381` et `~401`.
   - Gestes : boucle 4/4 d'une mesure, pad 2 aux pas 4 et 12 ; 3/4 ; Longueur 2 ; « Effacer » le pad 2 ; Longueur 1 ; retour en 4/4.
   - Attendu : pad 2 vide, comme lorsqu'on efface sans avoir agrandi. Obtenu : le coup du pas 12 revient. À 27dcb921a, le pad restait vide.
   - Sans changer la longueur après « Effacer », il revenait déjà à 27dcb921a (pas 12 et 28).
   - Variante : tout effacer pad par pad, Longueur 1, écrire un autre rythme, Longueur 2, retour en 4/4 : les anciens coups se mêlent au nouveau rythme.
   - Cause : « Effacer » vide les coups visibles, pas `metreBefore.under`, que `withSteps` garde maintenant plus longtemps.
   - Pas un grave : rien de l'utilisateur ne se perd, le coup se voit et s'efface à nouveau. Piste : vider aussi `under` pour ce pad.
   - Même risque, vu à la lecture seulement : `MidiFile.kt:436` (import MIDI) et `PartIntents.kt:178` (`withoutHitsOn`).

2. **mineur** (régression, non avouée) : « Remplir » s'arrête en route. `project-model/src/main/kotlin/com/pocketstudio/model/Project.kt:419`.
   - Gestes : 4/4 d'une mesure, pad 1 au pas 0 ; 3/4 ; Longueur 2 ; coup du pad 1 au pas 14 ; Longueur 1 ; remplir le pad 2 tous les 2 pas ; Longueur 2.
   - Attendu, et obtenu à 27dcb921a : pad 2 rempli de 0 à 22. Obtenu : il s'arrête au pas 14.
   - Rare : seulement si aucun coup caché n'est au pas 16 ou plus loin.

3. **gêne** (ancien, identique à 27dcb921a, non avoué) : des coups de la mesure 2 manquent après un essai plus long et un raccourcissement. `Project.kt:375-405`.
   - Gestes : boucle 4/4 de 2 mesures, coups au début de la mesure 2 (pas 18 et 20) et rien plus loin ; 5/4, 6/4 ou 7/4 ; Longueur 1 ; retour en 4/4 ; Longueur 2.
   - Attendu : la mesure 2 d'origine. Obtenu : ces coups manquent en 4/4 ; ils restent dans la mémoire de l'autre mesure.
   - Hors de la phrase d'acceptation au sens strict : on raccourcit, on n'agrandit pas l'original.

4. **gêne** (ancien, identique à 27dcb921a, non avoué) : trois mesures enchaînées déplacent des coups. `project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt:601-674`.
   - Gestes : 4/4 de 2 mesures, pad 1 aux pas 0, 12 et 26 ; 3/4 ; Longueur 1 ; 2/4 ; Longueur 4 ; retour en 4/4.
   - Attendu : 12 et 26 à leur place. Obtenu : 0, 16, 24, 38, 48 ; rien au pas 12 ni au pas 26.
   - Sur 40 000 suites tirées au sort, cette famille d'écarts tombe de 377 à 82 avec ce lot.

5. **mineur** (ancien, identique) : passer par deux autres mesures après avoir retiré un coup à la main ajoute parfois un coup répété (10 cas sur 50 000 suites). `Scenes.kt:601-674`.

6. **Déjà avoués dans le rapport, toujours ouverts** : mesure plus longue, boucle agrandie qui revient décalée (**gêne**, ancien) ; Pad Live quitté pendant le rangement de la boucle (**gêne**) ; coups cachés qui reviennent quelques pas plus loin (**mineur**).

## Suites de la première relecture

- **corrigé** : le grave (boucle agrandie pendant l'essai, retouchée à la main, puis encore agrandie ou raccourcie). Simulé : 4/4 aux pas 0, 6, 13 ; 3/4 ; Longueur 2 ; coup au pas 15 ; Longueur 4 ; retour en 4/4. Avant, le coup du pas 13 était perdu ; maintenant 0, 6, 13, 16, 19, 22, 29, 32, 38, 45, 48, 51, 54, 61. Avec Longueur 1 au lieu de 4, 0, 6 et 13 sont là aussi. Sur 34 562 suites à un seul essai plus court : 0 perte, contre 1 076 à 27dcb921a.

## Vérifié sans défaut

- Phrase d'acceptation, essai d'une mesure plus courte : aucune perte trouvée en simulation.
- Aucun plantage du modèle ni longueur invalide sur 50 000 suites (boucles jusqu'à 16 mesures, coups ajoutés et retirés).
- Aller-retour immédiat entre la mesure d'avant et la mesure essayée : aucun écart sur 120 000 suites.
- À la lecture : effacer une cellule Live, enregistrer en Live et vider la scène ne laissent pas de coup fantôme.
- Points 1 à 3 et 5 à 9 : code inchangé depuis 27dcb921a (`git diff` : seuls `Project.kt`, `Scenes.kt`, `C18tN12MetreTest.kt` et les textes bougent).
- Rapport et décisions : la phrase « ne les perd plus non plus » est confirmée en simulation ; les limites des constats 2 et 4 de la première relecture sont écrites. Il manque les constats 1 à 5 ci-dessus.

## Méthode

- Lecture du code et du `git diff 27dcb921a..HEAD`, puis suites de gestes jouées dans un modèle Python réécrit à la main (2 pads), avant et après le lot. Rien n'a été modifié dans le dépôt.
- Pas exécuté : le vrai code Kotlin, aucun test gradle. Les chiffres de tests du rapport et l'origine des 2 rouges de `GestureBudgetTest` ne sont pas revérifiés.
- Pas simulé : vélocité, triolets, boucles propres à un pad, copies « Fill ». Enregistrement, relecture du projet et copie de scène : lus seulement.
- Points 1 à 3 et 5 à 9 : constatés inchangés, pas relus à neuf. Aucun geste n'a été joué sur l'appli.

Verdict : 0 bloquant, 0 grave
