# Lot BENTEST-SIMU : relecture neuve

relu : 0137c73f419c7835d577c74171b54e4d61e85137

Relecteur : un sous-agent qui n'a pas écrit le lot, en lecture seule. Relu : les deux commits du lot jusqu'à b45cc714b4, puis le complément jusqu'à la tête, depuis 35ee03cf86ca45ec4b627dbeea0211e55b81566a. **Aucun test lancé** : les résultats restent ceux de l'équipe.

## Vérifié

- Trois fichiers changés, tous permis ; l'appli et `app/src/benTest` sont identiques à la base. Aucun lien symbolique suivi par git.
- Aucun test retiré, sauté ou affaibli par ce lot : que des ajouts, et deux mesures de plus dans `passerSousLesYeux`, dont l'exigence « 0 coupé » n'a pas bougé.
- 9 + 18 + 22 = 49 tests : c'est le compte du rapport. Les lignes « tests: » et « fichiers: » sont exactes (le rapport lui-même n'y est pas, comme chez BENTEST-CMA47).
- Les tests neufs vérifient l'essentiel de ce que dit le rapport : CMA-75 d'un seul geste, CMA-39 par les mots et sur une seule piste, boutons de CMA-11 entiers à trois tailles, téléphone couché.
- CMA-47 : les dix zones dessinées par le test donnent bien les mesures citées dans le rapport. Le test rouge et `cma47_fromHomeOnTheDropBars` jugent la réussite de la même façon : seul l'endroit du trait change.
- « Seules CMA-11, 39, 47 et 75 ont changé » : vrai dans `RecetteReprise.kt`. L'affaiblissement signalé chez BENTEST-NEUF (`p6_everyNamedButtonExistsInTheApp`) existe bien, et les noms cités sont touchés ou lus dans `SimuConsignesTest`.
- Aucun nom de modèle, secret, chanson, pack ou vendeur dans les lignes ajoutées.

## Rouge laissé exprès (défaut constaté, pas défaut du lot)

- `cma47_fromHomeAcrossTheGraph` : tuto déjà avancé, rien ne dit où sont les mesures du Drop. Le rapport le dit rouge, en tête.
- Ce lot seul est donc rouge : **il ne peut entrer qu'avec BENTEST-CMA47** (commit 09638a327d), dont la branche contient déjà cette tête. Ce lot-là change la consigne et réécrit ce test ; sa réparation n'est pas jugée ici.

## Complément : sept lignes « chemin: »

- Depuis b45cc714b4, seuls le rapport (7 lignes) et cette relecture ont bougé. Les sept tests nommés existent, avec `@Test`, dans la classe dite, et chacun joue l'écran annoncé. Aucune ligne fausse.
- Une précision (détail) : la ligne CMA-47 nomme le test vert, qui dessine déjà sur les bonnes mesures ; elle ne montre pas le rouge `cma47_fromHomeAcrossTheGraph`, dit juste dessous.

## Défauts du lot : 6 détails (celui du complément et ces cinq)

- `cma47_fromHomeAcrossTheGraph` passerait aussi au vert si l'écran ou la consigne citait seulement des mesures (`ok || situe`), sans que l'étape se valide.
- `cma47_fromHomeOnTheDropBars` : son commentaire dit les mesures « lues là où l'appli les dit » ; elles sont écrites en dur (0,515 à 0,97).
- `cma47_howFarFromTheDropBars` mesure sans juger (il le dit) : la tolérance citée n'est protégée par aucun test. De même, « 1,5 mm » et « pas de 0,05 » (CMA-75) viennent du journal ; le test exige 2 mm et moins de 0,08.
- « Entier » veut dire non coupé par l'écran ou son cadre ; un bouton caché sous un autre élément ne serait pas vu. Pour ✅, ❌ et « Passer », seule la hauteur est contrôlée.
- Le rapport ne dit pas que `PaquetsTest` a reçu le même élargissement que `p6_everyNamedButtonExistsInTheApp`.

## Pas pu vérifier

- Les 48 verts et le rouge, les chiffres du tableau des écrans, les 128 mesures, les captures (absentes de cet atelier), et tout ce qui demande un vrai téléphone.

Verdict : 0 bloquant, 0 grave
