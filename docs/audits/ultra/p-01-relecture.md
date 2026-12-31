# Relecture P-01
relu : 85df435fd83574604e46bac08d969c0183f8d459

Avant le relais du paquet 54, le lot seul avait été relu sur a27605860aead1088f02649be4d3adb1753971eb.

Méthode : lu, non joué. Diff complet contre `origin/eq/t18-10`, fiche, tests, décisions, 14 catalogues, rapport du lot, rapport et relevés d'écran du siège p01a. `PianoRoll.kt` lu par tranches. Aucun test, aucune compilation, aucune CI lancés par moi. Entre le commit joué par le siège (229b05d3) et le commit relu, rien ne change dans `app`, `project-model` ni `scripts`.

## Constats

1. **Mineur** : `PianoRoll.kt:1246`. Après « Tout voir » sur une piste, la hauteur de ligne reste quand on change de piste. Si les notes de la nouvelle piste ne tiennent pas, les plus graves restent sous le bord (D4 du siège). Pas classé grave : « Tout voir » ou un défilement suffit d'après le code, et à la taille d'origine une quinzaine de lignes tiennent. Mais R-10-bas n'est pas tenu dans ce cas.
2. **Mineur** : `PianoRoll.kt:1246`, rapport ligne 107. L'explication de D4 est juste sur la cause : « Tout voir » touché sur Mélodie (commande 71), jamais sur Accords, lignes de 47 px, 11 lignes environ en vue. Elle est imprécise sur « la grille se place au milieu » : le code se place autour de la note du milieu de la liste, pas du milieu de l'étendue. À l'écran 79, Do♯3 est tout en haut ; tout ce qui manque est en bas (Ré2 coupé, Do♯2 caché).
3. **Mineur** : `PianoRoll.kt:1295-1303` et `:1511`. La place perdue sous le bord de la page est calculée au moment du placement. Si l'on fait ensuite défiler la page ou grossir les lignes, des notes graves peuvent repasser sous le bord.
4. **Mineur** : `NoteEdits.kt:112-131`. Une mesure choisie par son numéro, dont la dernière note déborde d'un temps ou plus sur la hauteur d'une note du début, se recopie une mesure plus loin que la suivante. C'est voulu pour ne pas couper la note, mais aucun test ne joue ce cas avec une mesure choisie par son numéro.
5. **Mineur** : `PianoRoll.kt:2153-2175`, écrans 150 et 151. Le bouton de tonique dit « Do♯ » et le message écrit « Mi♭3, Si♭3, Si♭2 » (écriture de Ré♭ majeur). Même règle que les touches, donc pas une erreur du message, mais les deux écritures se voient sur le même écran.
6. **Mineur** : `PianoRoll.kt:2153-2175`. Au-delà de trois notes changées, le message finit par « … » : les autres ne sont pas nommées.
7. **Mineur** : `PianoRoll.kt:1092-1150`. Un geste parti d'une barre de force non choisie change les autres notes, même quand un choix existe. Voulu et dit, mais un choix ne protège plus le reste.
8. **Mineur** : `PianoRoll.kt:643-661`. Pendant un tuto, « Tout voir » ne remonte pas la page : R-10-toutvoir n'y est pas tenu. Le rapport le dit.
9. **Mineur** : `C18t18RollTest#plusDePlaceGoesOnceTheLoopIsLonger`. Le nom ne correspond plus à ce que le test joue (boucle déjà à 256 pas).

Explication de D9 : confirmée. Le message (écran 151) est donné en Do♯ majeur ; « Ré♯3, La♯2 » se lisent aux écrans 156 et 157, après trois « Annuler », revenus en Mi majeur. Le message et les touches passent par la même fonction, `Harmony.noteName`.

## Défauts, un par un

1. R-10-toutvoir : tenu hors tuto (constat 8).
2. R-10-bas : tenu quand les notes tiennent dans la vue ; sinon non (constats 1 et 3).
3. R-10-cheval : tenu ; le trou restant fait moins d'une mesure, sauf note tenue (constat 4).
4. R-10-boucle1 : tenu, la boucle s'allonge pour recevoir la copie.
5. V1-258 : tenu ; si aucune croix n'est dans les lignes en vue, la ligne en nomme une hors de la vue (dit).
6. V2-254 : vert d'emblée ; le test compte les pixels du chevron, le siège confirme.
7. V2-300 : vert d'emblée ; le test simule le panneau, c'est le siège (point j) qui le prouve dans l'appli.
8. V2-376 : tenu, toutes les notes cachées sont comptées.
9. V2-378 : tenu.
10. V2-400 : tenu.
11. V2-410 : tenu jusqu'à trois notes, puis « … » (constat 6).
12. V2-426 : tenu (constat 7).
13. V1-206 : tenu ; le test est correct et le siège l'a vu (36 puis 35 notes).

Catalogues : 2 textes dans chacune des 14 langues, nombres gardés partout. Régressions cherchées à la lecture : Annuler, piste changée, zoom, choix, boucle, tablette ; rien de bloquant ni de grave trouvé. Rotation et tablette n'ont pas été jouées par moi.

## Fusion de relais du paquet 54, relue par un relecteur neuf

### Relecture d'empilement p-01, tête 85df435fd8 (fusion = 070aef8484 + ce179fa695)
Lu et vu :
- `git show --remerge-diff 85df435fd8` : 28 conflits, tous dans `i18n/<langue>/p_01.json` et `p_04.json` (plein contre `{}`). Le côté plein est gardé à chaque fois ; les clés de p-04 restent toutes.
- Aucun fichier de code du lot changé aussi par le dessous ; aucune fonction dont la déclaration a changé appelée à l'ancienne (script).
- `NoteEdits.kt:112-131` `duplicate` : la boucle qui recule la copie se termine (l'écart dépasse vite la fin de toute note) ; `:198` `grownTo` sort de `pasteOnBar` sans changer son calcul. Seul appel de l'appli : `PianoRoll.kt:563`. Les anciens appels sans `barTicks` (`C18t61ModelTest.kt:93,102`, `NoteEditsTest.kt:29,114,119`) gardent l'ancien chemin.
- `T1810DuplicateTest.kt` relu à la main contre la nouvelle règle : ses attentes tiennent toujours.
- `C18t18RollTest.kt:138-165,431-444` : trois tests déplacés sur la boucle la plus longue, avec la phrase d'acceptation citée ; ils vérifient toujours « Plus de place ».
- `PianoRoll.kt:884` croix du tuto, `:919` couloir de force par piste, `:1123-1137` force des notes choisies ou des autres, `:1296-1344` place sous la dernière ligne, `:2172` notes ramenées dans la gamme : rien qui touche p-04.
- i18n : +2 clés dans les 14 langues, JSON valides, aucun doublon.
- « fichiers: » (`docs/audits/ultra/p-01-rapport.md:6`) : dit vrai, dans les deux sens, pour app et modèle. Pas de commit docs ajouté ici.
- Siège `p01a` : textes et mesures seulement (tsv, json, md, txt), pas d'audio ; aucun secret trouvé par recherche (les écrans n'ont pas été lus un à un).
Constats :
- mineur : posé sur la fusion ce179fa695, pas sur af14ef288b : le complément « fichiers: » du rapport de p-04 manque dans cette tête. Fusionner aussi `eq/p-04`.
Pas vérifié : aucun test joué par moi, aucune compilation, aucun geste ni capture.

Verdict : 0 bloquant, 0 grave
