# C18T-74 : relecture neuve
relu : 86f738b6ba

Relecteur neuf, en lecture seule, sans lancer de test. Code lu : `8172048379..e26865130a`. Ensuite, le rapport à `81aea6cd49`, la fusion du paquet 49 à `ff0f8e90e`, puis le rapport final à `86f738b6ba`. Les fichiers du lot n'ont pas changé depuis `e26865130a`.

Avant cette relecture, un grave avait été signalé : « Refaire un passage » restait offert sur une boucle étirée au tempo du morceau, alors que le passage serait allé dans « Prises » sans un mot. **Corrigé** par `e26865130a` : le bouton est gris et la phrase le dit, test `C18t74PunchTest#noPassageIsPromisedInAStretchedLoop`. Le relecteur n'a pas trouvé ce grave lui-même ; il a lu la correction, qui tient (suite : constat 1).

Fusion du paquet 49 : rien de perdu dans `PadLiveScreen.kt`, où seul l'ordre de deux déclarations change par rapport à la branche. Aucun code arrivé par le paquet n'appelle ni ne suppose l'ancien comportement des fonctions changées par le lot.

## Les 11 défauts de la fiche et les 4 points en plus
1. C18-rythme-22 : tenue, la boucle qui suit le tempo n'est plus dite « pas au tempo » (effet de bord : constat 1).
2. C18-rythme-200 : tenue, un bout ne recule que d'une mesure entière, sinon le bouton est gris.
3. C18-rythme-323 : tenue, sauf un changement fait pendant le gel (constat 2).
4. C18-rythme-326 : tenue, une voix garde sa vitesse.
5. C18-rythme-343 : tenue dans la chanson ; **pas tenue** pour « Seule » quand on joue une partie seule (constat 3).
6. C18-rythme-379 : tenue, à moins d'une demi-croche près à un autre tempo.
7. C18-rythme-382 : tenue, l'aller-retour d'octave rend la hauteur d'avant.
8. C18-rythme-459 : tenue, sauf un changement fait pendant le gel (constat 2).
9. C18-rythme-13 : tenue dans les fichiers permis ; des noms sont encore coupés à 40 ailleurs, hors liste.
10. C18-rythme-23 : tenue, une boucle longue en 5 temps revient sur un premier temps.
11. C18-rythme-165 : tenue, la frise dessine la voix là où elle s'entend.
12. C18-rythme-139 : tenue, en 3/4 et 2/4 compris.
13. Reste de C18T-68 : tenue pour la voix (limite : constat 7) ; moitié Remix **non prise**, écrite dans le rapport.
14. Reste de V1-231 : tenue, le passage prend le nom de la nouvelle prise.
15. Nom d'un pad à 60 lettres : tenue.

## Constats
1. gêne, vient du lot, `AudioTracksScreen.kt:694` et `RhythmViewModel.realignTake` (hors de ce qui était permis) : sur une boucle étirée, « Refaire » est gris et dit de recaler d'abord la prise, mais « Recaler sur le tempo » n'est plus offert. Il n'y a plus de chemin pour y refaire un passage. Aucun son ne change, rien n'est perdu.
2. gêne, vient du lot, `RhythmViewModel.freezeTrack` (interdit au lot) : la signature est prise avant le rendu, le contexte après ; une longueur de partie ou un kick changé pendant le gel n'est pas vu.
3. gêne, vient du lot : une piste « Seule » gelée donne un silence total quand on joue une partie seule. Avant, c'était la chanson qui se taisait.
4. gêne, déjà là : un passage rechanté dans une boucle au tempo du projet s'étire si le tempo change ensuite.
5. détail, vient du lot, `Freeze.kt` : une piste coupée puis gelée avec l'ancienne version revient audible au dégel. Un appui sur « Couper » suffit.
6. détail, vient du lot, `Takes.kt` et `AudioTracks.kt` : « Prise précédente » ne rend pas à la partie sa reprise du fil si la voix d'avant était en « Toutes les parties » ou « Tout le morceau » ; avec plusieurs sons importés sur une même piste, elle peut prendre l'un pour l'autre. Annuler rend tout.
7. détail, limite du lot : une prise rangée directement dans « Prises » puis choisie à la main reste muette dans une partie qui joue une autre scène ; le menu de la frise le règle.

Vérifié sans défaut, à la lecture : une piste coupée ne se gèle pas en silence, une voix que l'utilisateur a fait taire le reste, un ancien gel n'est pas dit périmé par la mise à jour, un nouveau son d'instrument ne reprend pas la note d'origine de l'ancien. Aucun fichier interdit touché, aucun texte neuf.

## Rapport du lot
Fidèle au code et aux constats, limites comprises. Les écarts relevés à `81aea6cd49` sont corrigés ; `rapport-zone.py` l'accepte, corrections comprises. Aucun écart restant.
Lu dans les journaux, sans rejouer : 2786 tests avec 1 rouge après la fusion ; garde transverse, 48 classes et 757 tests, même rouge côté langues ; self-test, 401 verts, 0 rouge, 168 sautés. Le rouge, `I18nCatalogTest#noTranslationIsLeftUnused`, est bien hérité : aucune des 6 traductions ne vient d'un texte retiré par ce lot.

## Non vérifié par le relecteur
- Les « rouge puis vert » : lus, jamais rejoués.
- Les deux rouges des 76 classes voisines (`C18t04LiveKeysTest`, dit rouge sur la base ; `C18t13RemixSonSurPisteTest`, dit instable).
- Les captures, et à l'oreille l'étirement, le gel et le dégel.
- Le pré-vol complet et la CI.
- Sans test repéré : les constats 1 et 5.

Verdict : 0 bloquant, 0 grave
