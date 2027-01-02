# REP-GUIDE : relecture neuve

Relecteur : agent neuf, lecture seule, qui n'a pas écrit le code. Cinq passages : 21eca03e, 61b7d720, 04b20cdc, 7755a450, puis 93f842bd.

relu : 93f842bd

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | grave | Les noms des macros passaient par `tr(Macros.NAMES[i])`, invisible pour `I18nCatalogTest`. | corrigé en 8da391f5 (mots écrits en clair, test vert) |
| 2 | moyen | Quatre écrans du Guide au-dessus du recensement « ? » à cause de « ↓ Les choix » : à corriger dans `GuidePanel.kt`, pas en relevant les plafonds. | corrigé en 997166a4 (`HelpAbout`, back 36, panel 37, plan 42, review 42) |
| 3 | mineur | Le rapport disait mal ce que lit la fiche d'une piste qui n'a que des envois. | corrigé en 0b7284fe |
| 4 | gêne | La partie entourée est loin du début dans le morceau d'essai ; le remède est dans `SessionScreen.kt`, hors liste. | ouvert, au chef (écrit dans le rapport) |
| 5 | mineur | Captures de référence pas refaites. | ouvert, écrit dans le rapport |
| 6 | mineur | « 136 joués, 4 sautés » se lit mal : 136 tests, dont 131 verts, 1 rouge et 4 sautés (sièges du banc, joués seulement avec `-Phuman.dir`). Le journal de ce passage ne nomme pas le rouge ; celui de la garde le nomme : « spot ». | précisé ici |

Rouge compté à part : `ScreenScanTest`, cas `GuideScreenshotTest.spot` (38 > 30), causé par la correction de T12-20. Relever ce plafond dans `recensement-acceptes.tsv` (hors liste) est honnête : aucun contrôle nouveau. À faire par le chef avant ou avec l'entrée du lot, sinon la CI du paquet sera rouge.

Vérifié sans rien à signaler : fusions de l'intégration en docs seulement ; aucun fichier hors de la fiche ; `HelpAbout` lu par les seuls tests ; mesures du recensement relues sur le disque ; tests sautés déclarés dans `shards.py`. Non vérifié par le relecteur : le compte de 27 d'avant le lot sur « spot ».

Verdict : 0 bloquant, 0 grave
