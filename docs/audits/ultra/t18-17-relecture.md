# T18-17 : relecture neuve de la réparation du 2026-12-30
relu : b0d6f81edd585017fdb14042dc7258853009328f
rouge constaté : 1a958fba37732a264538e2c62a36434cea5ae377 : rejoué sur 9b8a466e206fec8f2997ceb7f5a31dc4da39df51 : T1816LayersBackTest, « the sounds are still there » ; vert sur 1a958fba37

Relecture par un agent neuf, en lecture seule : la réparation (`70940cd110..8b63b0b113`), puis les textes jusqu'à la tête ci-dessus, où le code est le même. Il n'a joué aucun test ; le rouge a été rejoué par l'équipe. Les neuf phrases du lot avaient été relues avant, par un autre agent, sur `73ea5c6cb2` (0 bloquant, 0 grave) : voir ce fichier à `6d62f5f72b`.

## Phrases
- V1-104 : tenue dans la bibliothèque (recherche remplie, dossier de pack). Réserve : la bibliothèque ne s'ouvre jamais seule dans un pack aujourd'hui ; ce cas n'est joué que sur un écran monté pour le test. « Ma bibliothèque » ouverte seule ferme au premier retour, comme décidé.
- V2-096 : tenue. Entré soi-même dans un dossier, on remonte d'abord d'un cran.
- T17-21 : tenue. Hors de la bibliothèque, la condition est redevenue celle d'avant le lot.
- Tests : aucun affaibli ; les deux tests V1-104 gardent leurs vérifications.

## Gêne, non prise
- Carte « Sons » repliée avec une recherche remplie : le premier retour vide la recherche cachée, rien ne bouge à l'écran. Vient du lot d'origine, écrit dans le rapport.

## Détails
- Pris : la phrase de la décision sur l'assistant ; la rotation après le retour ; `vert.xml` rejoué après le commit vert.
- Non pris : dans le rapport, « 19 sur 19 » date d'avant la réparation ; les classes `T1817*` ont maintenant 22 tests. Le contrôle sur la vraie bibliothèque ne vérifie pas qu'un second retour sort. Des trois tests vus rouges, seul celui de V2-096 est classé.

## Pas vérifié
- L'écran d'où venait le constat V1-104 : si c'était le pad du Live, le défaut y reste entier.
- Les nombres « 454 », « 23 » et « 222 » du rapport, faute de journal lu. Rien n'a été essayé sur téléphone.

Verdict : 0 bloquant, 0 grave
