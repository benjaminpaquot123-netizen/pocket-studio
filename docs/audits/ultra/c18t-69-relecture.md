# C18T-69 : relecture neuve
relu : 18e38506

Relecteur neuf, en lecture seule, sans lancer de test : les scénarios sont lus dans le code, aucun n'est rejoué. Deux relectures neuves avant celle-ci : la première, sur `d90d4566`, avait trouvé 1 grave (la batterie d'une partie coupée, à l'énergie 4, se décalait d'une mesure à la variation), corrigé par `1934baf9`, preuve `C18t69MadeItsOwnTest#aPartAtEnergyFourThatStartsOnItsSecondBarStillDoes` ; la deuxième, sur `1934baf9`, 0 bloquant et 0 grave, deux gênes corrigées par `b5c98f5d`. Aucun code changé depuis `b5c98f5d`.

## Les 8 phrases
1. C18-rythme-197 : tenue ; l'avis du menu de la frise énumère les raisons (noté au rapport).
2. C18-rythme-357 : tenue dans les cas courants ; pas quand les 24 scènes sont prises (choix écrit dans les décisions), ni pour un vieux projet déjà à « 2 » (constat 2).
3. C18-rythme-359 : tenue.
4. C18-rythme-428 : tenue jusqu'à 1024 mesures en 4/4 ; au-delà, la fiche dit la vraie raison.
5. C18-rythme-280 : tenue.
6. C18-rythme-282 : tenue.
7. C18-rythme-295 : tenue (limite d'une note par scène, notée au rapport).
8. C18-rythme-366 : tenue.

## Constats, non corrigés
1. Gêne, neuf. `variationOfPart` : une partie à « 2 » sur la 808 seule, rendue indépendante, joue sa couche « 808 » ; un coup de 808 ajouté ensuite dans la scène montrée ne s'entend qu'après « 3 » puis « 2 ». Remède : rafraîchir la couche quand la 808 de sa scène change.
2. Détail, neuf. `partEnergy` et `RhythmViewModel.partIntent` : un vieux projet enregistré à « 2 » garde sa 808 muette, bouton 2 allumé ; il faut toucher « 3 » puis « 2 ».
3. Détail, neuf. `variationOfPart` : si la variation prend la dernière scène libre, « 3 » rend la batterie de la partie d'origine, pas celle de la variation. Rien n'est perdu.
4. Détail, neuf, étroit. `isFillMadeItsOwn` : dans des scènes sans nom, une partie d'une mesure qui joue une autre batterie peut passer pour un roulement ; le break ou la fin prend alors la batterie de la partie d'avant.
5. Détail, neuf, rare. `withNamesSwapped` : avec deux scènes « Intro », la couche « Intro + » de l'autre peut changer de nom, et « 3 » rendre la mauvaise batterie. Remède : vérifier aussi `layersDrumsOf`.
6. Détail, ancien. La fin qui commence après la mesure 255 : son fondu est bon, mais le filtre du coup de la montée n'est pas écrit.

Rapport : aucune affirmation fausse trouvée. Non vérifié par le relecteur : les résultats de tests annoncés, le rendu audio, la qualité fine des traductions.

Verdict : 0 bloquant, 0 grave
