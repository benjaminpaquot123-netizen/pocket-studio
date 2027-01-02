# T18-02 : relecture neuve
relu : ef1ae6095d372cae2ab109f1bbfc348abea62850

Relecture par un agent neuf, en lecture seule, de `f5b7b105c..206d04c5f` (`app`, `project-model`), puis du rapport et des décisions. Aucun test, aucune compilation, aucune capture : les résultats annoncés sont ceux du rapport. Une première relecture, d'un autre agent, avait trouvé une gêne (fermer une famille relançait l'extrait en préparation), réparée avec un test rouge d'abord ; celle-ci est la dernière et juge la correction bonne.

## Phrases
- V2-026 : tenue ; la question survit à la rotation.
- V2-151 : tenue ; « Tes morceaux » au lieu de « Tes projets ».
- V2-015 : tenue sur la page « Nouveau morceau », pas sur la carte « Partir de zéro » du premier lancement (`onboarding/Welcome.kt:224`), déjà ainsi avant.
- V2-038 : tenue, à l'ambiance et au résumé.
- V1-083 : tenue, sauf un nom tapé identique au nom proposé, qui suit la liste.
- V2-122 : tenue, sauf le premier détail ci-dessous et les cas rares du rapport.

## Détails, non pris
- `library/WizardScreen.kt`, fermeture d'une famille : `preview` est une bascule. Un extrait qui finit tout seul dans l'image où l'en-tête est touché serait relancé. Déduit du code, non reproduit.
- Taper un mot dans la recherche cache les familles sans couper l'extrait ; le rapport ne cite que la fermeture de la recherche.
- `T1802NewNameTest#rightAfterAColdStartTheNameIsNew`, cité au rapport comme chemin de V1-083, était vert dès le départ : il ne prouve pas la correction. `T1802LateListTest` la prouve.

Traductions : les 14 `t18_02.json` comparés à la phrase de la Bibliothèque, aucune erreur vue (pas de relecteur natif).

## Relecture neuve pour le paquet 53 (2026-12-29)
Relecture d'un sous-agent neuf, par lecture seule (aucun test joué). Tête relue `ef1ae6095d` : le lot avec T18-05 et T18-04 fusionnés dessous.
- Textes : les 252 `t18_NN.json` comparés par script aux deux parents, aucune clé perdue, changée ou en double ; 1 clé en t18_02, 9 en t18_04, 4 en t18_05 dans les 14 langues. Une phrase par fichier regardée, pas toutes.
- Kotlin : seul `I18n.kt` est modifié des deux côtés, à l'identique. La fusion égale T18-05 plus les seuls 11 fichiers du lot ; aucun appel cassé trouvé. Fusion d'essai avec l'intégration : sans conflit.
- Petit : la base annoncée (rapport, ligne 3) ne dit pas l'empilement ; les tests cités datent d'avant la fusion, à prouver par le pré-vol du paquet.
- Petit : le rapport dit 17 phrases inutilisées ; un comptage approché en donne 3 sur la tête fusionnée, toutes de `tuto_house.json`, aucune du lot (rouge hérité).
- Déjà écrit : le retour Android ferme l'assistant sans demander (`AppRoot.kt:1370`, moyen) ; le nom est suivi 30 s au plus (`NewProjectPage.kt`, petit).

Verdict : 0 bloquant, 0 grave
