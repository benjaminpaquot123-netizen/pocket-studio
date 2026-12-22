# REP-PADLIVE : relecture neuve

Relecteur : agent neuf, lecture seule, qui n'a pas écrit le code et n'a lancé aucun test. Passages : 4808170a (tout le lot), 0583285b (docs), puis, pour la réparation du paquet 44, 9ed27313 et c707447b, chacun par un agent neuf. Depuis c707447b : l'intégration fusionnée et des docs ; aucun fichier de code du lot n'a changé.

relu : 818cf3a0

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | moyen | À 130 %, le bouton du défi perd son mot (étoile seule) en en, nl, de, pl, tr, id, ja ; Tour11R2PadLiveDefiTest ne couvre pas ce cas. | choix du lot, écrit dans le rapport |
| 2 | moyen | `Challenge.kt:447`, `PadLivePages.kt:199` : textes qui peuvent rétrécir jusqu'à 8 sp, contre 14 sp dans `DESIGN.md` (principe 3). | ouvert ; taille rendue non mesurée |
| 3 | moyen, soupçonné | `PadLiveScreen.kt:357-365` : 360×640 à 130 %, défi, « Plus » et note ouverts, les pads tomberaient vers 41 dp. | ouvert, non prouvé, écrit dans le rapport |
| 4 | mineur | `PadLiveScreen.kt:362` : le panneau du défi peut changer de hauteur quand la note s'efface. | ouvert |
| 5 | mineur | `PlayedTake.kt` : une prise arrêtée par la limite peut afficher 17 mesures, puis 16. | ouvert, écrit dans le rapport |
| 6 | mineur | Nom gardé à chaque lettre, champ vide ignoré ; renommer peut changer la couleur et l'icône du pad. | ouvert |
| 7 | mineur | « Une seule annulation » (décisions, KDoc de `rename`) : vrai pour des lettres à moins de 0,6 s l'une de l'autre ; une pause crée une seconde étape. | corrigé dans les décisions |
| 8 | mineur | `PlayedTake.kt` vers 233 : un collecteur par prise posée reste vivant tant que le pad reste. | ouvert, sans effet visible |
| 9 | mineur | La ligne du tempo n'est testée qu'à 100 % sur 780 dp ; 130 % et couché non prouvés. | ouvert, écrit dans le rapport |
| 10 | mineur | La ligne du tempo suit le projet : tempo baissé pendant l'essai, elle disparaît alors que le défi joue encore à 120. | ouvert |
| 11 | mineur | Rapport : résultat du self-test absent. | corrigé |
| 12 | grave | 9ed27313 : une phrase longue coupée dans la bande « Perf gardée » à 130 %. | corrigé en c707447b, revu : `RepPadliveMessageTest#everyWordIsWholeInTheKeptBand` |
| 13 | mineur | « Plus » ouvert avant le défi reste replié à sa fermeture. | ouvert, écrit dans les décisions |
| 14 | mineur | Pack en chargement avec « Perf gardée » : environ 20 dp sur les pads (calcul), déjà ainsi avant le lot. | ouvert, non prouvé |
| 15 | mineur | « Écouter » et « Partager » absents pendant les 3,5 s du message ; ✕ pendant un message relance ses 3,5 s. | choix du lot pour le premier, ouvert pour le second |
| 16 | mineur | Couché : bande non testée ; « À moi ! » avec « Plus » ouvert testé debout à 100 % seulement ; clavier par-dessus le champ du nom non vérifié. | ouvert |

Vérifié sans rien à signaler : annulation, reprise et fermeture de `waitForPads` ; les phrases d'acceptation tiennent à la lecture, avec les réserves ci-dessus ; 14 traductions et leurs trois paramètres ; aucun ancien test modifié ; aucun fichier hors de la fiche ; ni audio, ni titre, ni secret, ni nom de modèle.

Verdict : 0 bloquant, 0 grave
