# REP-BANC-REJEUX : relecture neuve

relu : 3aaf81ea9561fa658e4c78bfb299c951a83e875c

Relecture neuve de l'écart, paquet 47 (2026-12-22, un autre relecteur) : seuls des textes sous docs/ ont changé depuis 67c08ce0 (rapport, EN-COURS) ; un détail : le rapport, ligne 30, cite 3475 au lieu de 3476. 0 bloquant, 0 grave. La relecture d'avant suit, inchangée.


Relecteur : un agent neuf, en lecture seule, qui n'a pas écrit le code. Trois passages : 5fc2c772 (le lot entier), c06aaffa (le delta), 67c08ce02 (le delta final). Essais dans un clone jetable, avec un faux Gradle. Question posée d'abord : comment un faux tampon pourrait passer.

relu : 67c08ce02

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | gêne | Un rejeu du dépôt corrigé pendant le self-test sortait « tenu » avec ses anciens gestes. | tenté, rouge 134ccd845, vert c06aaffa |
| 2 | gêne | Rien n'était contrôlé après la dernière série : un geste changé pendant elle passait. | tenté, mêmes commits |
| 3 | gêne | Un nom avec « / » payait le self-test, puis était refusé à tort. | tenté, mêmes commits ; « ./ » et « .. » en 8c29abf50 |
| 4 | gêne | Aucun test ne gardait l'empreinte prise avant les tests. | tenté, mêmes commits ; la mutation du relecteur rougit |
| 5 | gêne | Deux noms proches partageaient un dossier du lot : faux « tenu » (défaut ajouté par c06aaffa). | tenté, rouge 6a209eacb, vert 8c29abf50 |
| 6 | détail | Tampon effacé pendant la dernière série, avec un geste changé : « tenu ». | tenté, mêmes commits, puis 67c08ce02 |
| 7 | détail | Même cas, mais tampon vidé au lieu d'effacé : « tenu ». Il faut deux gestes volontaires dans un dossier temporaire privé. | reste, écrit dans le rapport |
| 8 | détail | Tampon réécrit exprès, empreinte recalculée à la main : accepté. | limite d'avant, écrite dans les décisions |
| 9 | détail | Code de l'appli changé pendant la dernière série : verdict gardé. | limite d'avant, écrite dans le rapport |
| 10 | détail | Un nom comme « _g/./x » est refusé avec une raison inexacte (« hors de … »). | reste, sans danger |

Vérifié juste : un seul self-test pour 13 rejeux, tampon aux 13 noms ; sont refusés un tampon copié d'un autre lot, d'un autre commit, d'un code changé, effacé avant une série, ou auquel manque un dossier ; self-test rouge : aucun rejeu joué ; les 13 joués une fois chacun, en 6 + 6 + 1. Protections retirées une à une (contrôle des dossiers, contrôle d'après, comparaison au dépôt, collision, « .. ») : le test rougit à chaque fois. Le relecteur n'a joué ni le vrai self-test ni les 13 vrais rejeux : ils sont mesurés dans le rapport.

Verdict : 0 bloquant, 0 grave
