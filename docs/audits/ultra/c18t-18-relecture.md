# Relecture neuve : lot C18T-18

relu : fa32d91a6b7338fa53890b8d5eabbcaaf5212242

## Relecture à la porte du paquet 50

Lecture seule, tête fa32d91a6b, contre la tête du paquet 78bd264476. Aucun test ni compilation joué, aucune capture regardée.

- Fusion : refaite à blanc ; seule différence, le retrait des marqueurs de conflit. Les 14 langues ont les mêmes 9 clés du lot, JSON valides, aucune clé perdue ni en double.
- Code : le paquet n'a touché aucun des fichiers de code du lot ; les fonctions et imports appelés existent dans la tête.
- Depuis l'ancienne relecture (29da466791), hors fusion : seul son texte a été ajouté. « fichiers » correspond au diff.
- Dépôt public : ni secret, ni audio, ni nom interdit, ni lien symbolique.
- Gêne : « Plus de place » est dit à tort quand une copie se fond dans une note plus longue ou plus forte.
- Gêne : très dézoomé, une note ne se glisse plus d'un ou deux pas.
- Détail : rouleau ouvert avec « Sélectionner » déjà actif, la grille peut bouger une fois.
- Détail : deux pistes de même nom partagent la mesure touchée.

## Relecture d'avant l'absorption
relu alors sur 29da466791fecd5639f2c2239f435bc56bd27223

Le code a été lu à a28b660b. Depuis, seul le rapport du lot a changé : `git diff --stat a28b660b 29da4667` ne montre que `docs/audits/ultra/c18t-18-rapport.md`, aucun fichier de code ni de test.

Relecture du lot C18T-18, par le sous-agent de la deuxième relecture, qui n'a pas écrit le code. Lecture seule : rien changé dans le dépôt, aucun gradle, aucun test du projet lancé, aucun écran regardé.

## Ce qui a été relu

- En détail : `git diff 7a782402 a28b660b` (deux commits, « rouge » puis « vert » : `PianoRoll.kt` et `C18t18RollTest.kt` seulement).
- Pour le reste du lot (`72c45a1e..7a782402` sur `app`, `project-model`, `docs/decisions`) : la lecture complète de la deuxième relecture vaut toujours, ces fichiers n'ont pas bougé ailleurs.

## Le grave de la deuxième relecture : réparé à la lecture

- Défaut (à 7a782402) : « Dupliquer » ne disait plus « Plus de place » quand une copie était perdue et qu'une autre recouvrait une note de même hauteur. Le message retenait les notes d'avant le raccourcissement, pas celles posées. Prouvé alors en rejouant le calcul du modèle hors du dépôt.
- Correction : `app/src/main/java/com/pocketstudio/app/synth/PianoRoll.kt:504-509`. `laidDown` est calculé d'abord ; le même résultat est annoncé et posé, et le nombre de copies perdues est gardé (`:202-206`). La barre et le menu de l'appui long passent par ce même chemin (`:719`, `:1758`).
- Test : `aCopyLostBesideAShortenedOneIsSaid` reprend le scénario par le vrai bouton de la barre. À la lecture, il serait rouge sans la correction. Il ne passe pas par le menu, qui appelle la même fonction.

## La correction casse-t-elle autre chose ? Rien trouvé

- Notes posées et choix après « Dupliquer » : mêmes valeurs qu'avant, seul l'ordre du calcul change.
- Annuler : toujours un seul geste ; les notes changent, le message s'en va.
- Boucle allongée : le message s'en va (`isAbout` compare la longueur, `:843`).
- Aucune copie possible : le résultat n'est pas recalculé, rien n'est posé, le message porte sur les notes en place, comme avant.
- Copie identique à une note déjà là : les notes ne changent pas, le message s'affiche quand même s'il y a une copie perdue.

## Trouvailles qui tiennent toujours (toutes mineures)

1. **« Plus de place : allonge la boucle » dit à tort.** `project-model/src/main/kotlin/com/pocketstudio/model/NoteEdits.kt:109` et `:129` : une copie fondue dans une note déjà là, plus longue ou plus forte, compte comme perdue. Ancien pour la barre, étendu par le lot au menu de l'appui long.
2. **Très dézoomé, une note ne se glisse plus d'un ou deux pas.** `PianoRoll.kt:1609` : quand un pas est plus étroit que le seuil du doigt, un petit décalage rend le temps d'origine. Il faut zoomer.
3. **Rouleau ouvert ou tourné avec « Sélectionner » déjà actif.** `PianoRoll.kt:684-691` : les hauteurs gardées repartent à 0 ; la grille peut bouger une fois en quittant le choix et, sur tablette, la rangée des groupes manque jusque-là. Ampleur non mesurée.
4. **Reste de la mesure touchée.** `PianoRoll.kt:460-463` : deux pistes de même nom partagent la mesure touchée ; `targetBar` n'est pas lié à la piste (ancien comportement). Le bouton nomme toujours la mesure.

Réparées depuis la première relecture, à la lecture : le vieux repère du zoom, la mesure touchée gardée entre pistes de noms différents, le test du demi-ton par les vrais boutons.

## Le rapport du lot (`docs/audits/ultra/c18t-18-rapport.md`), vérifié : rien de faux trouvé

- Commits cités : ils existent, dans l'ordre dit, rouge avant vert. Tests cités : tous existent ; la classe `C18t18RollTest` en compte bien 25. `project-model` n'a pas changé depuis 7297aa2f.
- Journaux : garde transverse verte (48 classes, 754 tests) et self-test vert (391 verts, 0 rouge, 168 sautés), conformes au rapport.
- Tests du lot et anciens tests du piano roll : `old.log` finit par une réussite, mais ne donne ni la liste ni le nombre des tests joués. Le script qui le produit demande bien ces classes ; le nombre de 25 vient du code, pas du journal.
- Résumé des relectures : fidèle. `theChordIsWholeInTheProjectToo` est bien dit garde, pas preuve.
- Les quatre mineurs restants sont dits honnêtement. Deux précisions manquent, sans rendre le texte faux : pour le (3), sur tablette la rangée des groupes manque jusqu'à la fin du choix ; pour le (4), `targetBar` n'est pas lié à la piste (ancien comportement).

## Pas vérifié (demande un lancement)

- Aucun test relancé par cette relecture : seuls les journaux ont été lus ; les hauteurs réelles des rangées sur téléphone et tablette (dont 600 dp) ; le message à l'écran.

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave
