# Relecture neuve : REP-TUTO-2

relu : 2f0f40f7ebbca093c0d83b3c8569717355f12137

Relecture neuve de l'écart, paquet 47 (2026-12-22, un autre relecteur) : le filtre retiré, *I18nCatalogTest, vit dans project-model, joué en entier par son propre morceau ; aucun test perdu, aucun code changé. 0 bloquant, 0 grave. La relecture d'avant suit, inchangée.


Relecteurs : deux agents neufs, lecture seule, qui n'ont pas écrit le code. Le premier a lu c640332c (deux graves, réglés en b95b0c776) ; le second a lu 55d9127e6, puis la suite jusqu'à 46ab62d8e.

relu : 46ab62d8e

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | détail | Pendant une démo, « Chapitres » reste actif et la légende dit quand même « La démo garde la main. » | ouvert, dit dans le rapport |
| 2 | détail | Avec TalkBack, un double toucher pendant la démo ne donne pas le message, et la légende n'est pas annoncée d'elle-même. | ouvert, dit dans le rapport (non essayé) |
| 3 | détail | `RepTuto2WholeWordsTest` ne voyait pas une coupe dans le compteur (« 第 2 小 / 节 »). | réglé en c4389f2a, prouvé rouge en cassant le collage |
| 4 | détail | Ce test ne mesure à 130 % ni le panneau plié, ni la feuille « Tonalité », ni la légende de démo. | ouvert, dit dans le rapport |
| 5 | détail | S'il ne reste rien à poser nulle part, la ligne de la grille ne dit que le nom du pad. | ouvert, dit dans le rapport |
| 6 | détail | Le collage coréen pourrait écarter les lettres là où le style espace les caractères. | ouvert, à regarder sur un téléphone |
| 7 | détail | `RepTuto2ControllerTest` : une dernière ligne sans vérification. | réglé en c4389f2a |
| 8 | détail | Le rapport n'était pas encore dans la branche. | réglé |
| 9 | détail | `RepTuto2WholeWordsTest.kt:60` : le japonais « 1小節 / 目 » n'est pas vu par le test ; le code, lui, colle bien « 小節目 ». | ouvert |
| 10 | détail | Le rapport ne dit pas que `RepTuto2ControllerTest` a été rejoué après c4389f2a. | rejoué vert avec tous les `RepTuto2*`, avant ce commit |

Vérifié sans rien à signaler : l'ordre de T12-09, pas de fausse alerte pour T12-13, T12-17 et T17-76, l'affichage de TUTOB-51, TUTOB-58 (le toucher n'est pas mangé, remise à zéro à chaque démo), la garde de 500 ms du double toucher, le collage posé seulement au dessin et seulement en zh, ja et ko, les 14 langues avec les mêmes clés et paramètres, le motif du test renforcé, aucun fichier hors de la fiche, aucun test sauté, aucun secret.

Non vérifié par la relecture : les résultats des tests, du self-test et du robot (elle ne les a pas rejoués), et le rendu sur un téléphone.

Verdict : 0 bloquant, 0 grave
