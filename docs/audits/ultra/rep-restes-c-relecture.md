# REP-RESTES-C : relecture neuve

relu : cfdbae7bf707218fee35265ff83c21ee9dc18382

Relecteur neuf, en lecture seule, sans test lancé. Une première relecture (sur 25167f23, 0 bloquant, 0 grave) avait montré que la condition de REGLAGE-MOT n'était pas remplie : le point a été défait en 077cc6bb, puis tout a été relu.

| # | Gravité | Où | Constat |
|---|---|---|---|
| 1 | mineur | `FrenchWords.kt` l. 34-35 (entrées retirées) | Deux clés de plus au rouge de `I18nCatalogTest.noTranslationIsLeftUnused` : « Voir le réglage : %s » (`nav.json`) et l'ancienne aide (`access.json`). « Tout à zéro » est orpheline aussi. La fiche interdit de les retirer ici ; `F63TextsTest` l. 44 et 48 change avec elles. |
| 2 | mineur | `eq/rep-t17-mots`, `eq/rep-t17-prises` | Ces branches emploient encore « Tout à zéro » (`SimpleMix.kt` l. 236 et 234) et « Voir le réglage : %s » (`GuidePanel.kt` l. 683). À la fusion, garder les textes de REP-AIDE, sinon le français perd « Tout remettre » et « Montrer le bouton : … » sans qu'un test le voie. |
| 3 | mineur | `RepRestesCPartContrastTest.kt` l. 64 | « ×2 » éteint n'est pas testé ; il a la même encre que « OK » éteint, qui l'est (environ 5,9:1 et 6,9:1 par calcul). |

Contrôlé sans rien trouver : REMISE-PRISE, APERCU-TICS (une seule conversion par chemin), PARTIE-CONTRASTE, `AutomationCard.kt` identique à 4e97f0f6 et son mot français revenu, CHIMBAL, TECHNO-ZH, MOTS-MORTS, fichiers de la fiche, exactitude du rapport et des décisions, aucun secret, audio ni nom de modèle.

Pas vérifié : les résultats des tests (lus dans le rapport), les rouges d'origine (jugés par lecture), les images Roborazzi de la fiche d'une partie, la remise dans une vraie BenStudio Test.

Verdict : 0 bloquant, 0 grave
