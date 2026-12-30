# Rapport : REP-FILTRE (en cours, bloqué sur un droit de fichier)

Tout est « tenté ». Branche `eq/rep-filtre`. Ce rapport sera complété sur la tête finale.

## Ce qui bloque : le point 5 contredit un ancien parcours

- Point 5 : « Quand je touche « Créer la partie « Drop » », le Drop est dans le morceau. » C'est fait.
- `SimuCma47EtatsTest.kt:266` et `SimuConsignesTest.kt:635` touchent ensuite le premier bouton qui contient « · Drop », pour ajouter le Drop. Le Drop étant déjà là, ce premier bouton est la carte « Accords du morceau » : sa feuille s'ouvre et le parcours s'arrête.
- Rouges : 12 dans `SimuCma47EtatsTest`, 2 dans `SimuConsignesTest` (`cma47_filterCurve`, `cma47_fromHomeAcrossTheGraph`).
- Preuve : copies jetables des deux classes, sans ce geste et avec le « + » cherché au pouce : les 14 parcours vont jusqu'au bout. 12 au premier essai ; les 2 autres (360×640, 200 %) après le retrait d'un ajout à moi (voir « Restes »).
- La consigne CMA-47 de `RecetteReprise.kt:18` demande aussi d'ajouter le Drop : suivie à la lettre, elle le mettrait deux fois.

Ces trois fichiers sont hors de la liste du lot : rien n'y a été changé.

## Rouges hérités, prouvés sur 6a07889175 (la tête des fusions)

- `SimuConsignesTest#cma11_cut`, `#cma11_cutSmallScreen`, `#cma11_cutReferencePhone` : le test attend « Voix 1 » / « Voix 2 », l'écran Découper dit « Bout 1, Bout 2, ↓ 16 autres ». Ils viennent des fusions, dans des fichiers interdits au lot.

## Restes

- Panneau replié, « Partie « Drop » créée (copie du Groove). » cache la consigne jusqu'à « Lire ». Essayé puis retiré : repliée, la consigne cite « Automatiser un réglage », et le parcours en petit écran à 200 % touchait cette phrase au lieu du bouton.
- Le Drop entre à « × 1 » (2 mesures) : la courbe dessinée sur tout le graphe valide l'étape, mais on n'en entend que le début tant que la partie n'est pas allongée.

## Pas encore fait

Famille `com.pocketstudio.bentest` sur la tête finale, garde-transverse, tuto-sweep, self-test, les deux sièges, la relecture neuve, le pré-vol.
