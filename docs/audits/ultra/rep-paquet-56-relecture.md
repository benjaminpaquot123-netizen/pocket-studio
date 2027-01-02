# Relecture REP-PAQUET-56
relu : 08800e04c2fdc00dc1e83b93757e5a4b67476e46

## Méthode
Deux relecteurs neufs, en lecture seule ; aucun n'a écrit le code ni lancé de test.
1. Le premier a relu `9810d88b9..438368c43`. Son grave sur la planche a demandé une nouvelle correction (`5543d7638`).
2. Le second a relu `9810d88b9..bcb8e3c37`, tout le code final du lot, puis `bcb8e3c37..4340b7290` (un commentaire, la décision, le rapport) et les six dossiers de preuves. Depuis, seules quatre phrases du rapport et de la décision ont changé, à sa demande ; elles n'ont pas été relues.

## Constats sur le code
1. **Grave, corrigé** (premier relecteur), `StemBoardScreen.kt` : en Pro avec le Guide ouvert, un message avec « Voir » couvrait des actions de la carte à toutes les positions de la page. Venait de ce lot (`68843fdc1`). **corrigé** par `5543d7638`.
2. **Hérité, hors du compte de ce verdict, mais grave et ouvert**, `rhythm/RvmListenChoice.kt` (fichier interdit, donc bloqué) : un temps touché seul fait boucler la partie et laisse muet l'instrument gelé. Au rapport, section « Bloqué », avec les lignes voulues. Le lot ne le crée pas ; il lui faut son propre lot.
3. **Mineur**, `AnswerPlace.spot` : sur une page très courte, le message peut passer un moment sur « Sur un pad » pendant qu'on glisse. Dit grave d'abord, car le commentaire et la décision affirmaient le contraire ; ramené à mineur par le relecteur une fois ces textes rendus exacts, le test prouvant que le bouton se dégage toujours en glissant. Le code n'a pas changé. Écart passager à V1-077.
4. **Mineur, déjà là avant le lot**, `CutModel.kt` : ↶ ne remet pas `lookedFrom` à jour ; après ↶ vers la piste ouverte, un envoi refusé peut ne rien garder à l'atelier. Laissé.
5. **Mineur, déjà là**, `CutModel.switchStem` : une piste atteinte en mode « Phrases » compte comme regardée. Laissé.
6. **Mineur**, `C18t89LimitsTest` : ces tests ne vérifient pas eux-mêmes que « gardé » attend l'écriture, et l'attente ne distingue pas le mot du 303 du même mot déjà affiché. `P41SonsGardesTest` tient la règle.
7. **Mineur** : le message reste rétréci de la largeur de « Retour » quand il finit juste sous l'en-tête.
8. **Mineur**, trous de tests : droite à gauche jamais joué ; « Retour » à 200 % essayé seulement avec « Voir » ; « Voir » dans une langue longue à 200 % non essayé.

## Vérifié, bon
- Atelier : une seule entrée après deux refus, après un aller-retour aussi ; rien sur une piste seulement regardée.
- Piste vide : `P35EmptyTrackTest` prouve qu'elle ne fait pas boucler la partie.
- Sons gardés : « gardé » est dit après l'écriture, « Annuler » n'est pas offert pour un autre son.
- Planche : chaque action se dégage en glissant, « Retour » n'est jamais couvert, aucune boucle de mise en page trouvée.
- Anciens tests : aucune vérification retirée ; attentes et gestes ajoutés seulement.
- Preuves : chaque `rouge.txt` concorde avec son XML et nomme le bon parent.
- Périmètre : deux fichiers d'appli, tous deux permis.

## Rouges constatés
Rejoués par le correcteur ; les relecteurs n'ont comparé que les preuves.
rouge constaté : baf052ff88c05970e998968d59088893200c42ca : rejoué sur 14bb8cd75ee6f835f3dde54f304f22768520c392 : `RepPaquet56CutTest#refusedTwiceOnTheTrackOpenedItIsThereOnce` échoue (5 test(s) rouge(s) sur 16), puis passe sur baf052ff8 (avec `#backOnTheTrackOpenedItIsStillThereOnce` et les trois anciens tests du point 3)
rouge constaté : 68843fdc16bd70689776aa915dc76cc9b6591b24 : rejoué sur 9a819fc912320443be19fbf946ac708316e9b1f7 : `RepPaquet56BoardTest#backStaysClearOfAMessageInPro` échoue (2 test(s) rouge(s) sur 3), puis passe sur 68843fdc1 (avec `#backStaysClearOfAMessageInProLargeText` ; joué juste avant ce commit, avec la même appli)
rouge constaté : 6d4e8d4654f24d36cec74e4f7c96a50b2b336c10 : rejoué sur 059f90ec5fa1f9f35aad189374c9492d11fbf3d5 : `RepPaquet56CutTest#leftBeforeItsFirstBarsTheTrackLookedAtGetsNothing` échoue (1 test(s) rouge(s) sur 5), puis passe sur 6d4e8d465
rouge constaté : 4b4369cd6a612a69c92c6bb909f11212793c5d17 : rejoué sur 06dcac0aa18d610c9834f01ec08abd677030b7f8 : `RepPaquet56CutTest#leftBeforeItsFirstBarsTheTrackLookedAtGetsNothing` échoue (1 test(s) rouge(s) sur 5), puis passe sur 4b4369cd6 (« sent from the voice expected:<1> but was:<0> »)
rouge constaté : b569d05f7580274f95e81dd795f18dd0696d1335 : rejoué sur 2dabcff74881aff31b3e0b1ec215059639c75dc3 : `RepPaquet56BoardTest#theMessageIsReadInProLargestText` échoue (1 test(s) rouge(s) sur 4), puis passe sur b569d05f7 (le parent est un commit de test, pas le « rouge: » `6ce98e9b3`, qui était vert)
rouge constaté : 5543d7638bfe8854c9e6b438767543fb8f3caf46 : rejoué sur 33aa036e1dec679263303c176f0365f8fc60c0af : `RepPaquet56BoardTest#everyActionIsReachableUnderAMessageWithSeeInPro` échoue (7 test(s) rouge(s) sur 10), puis passe sur 5543d7638 (le parent est un commit de test ; le « rouge: » `eb42e2e1c` avait déjà 4 rouges sur 8)

Verdict : 0 bloquant, 0 grave
