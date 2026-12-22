# REP-PADLIVE : relecture neuve

Relecteur : agent neuf, lecture seule, qui n'a pas écrit le code et n'a lancé aucun test. Deux passages : 4808170a (tout le lot), puis 0583285b (docs seulement depuis).

relu : 0583285b

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | moyen | À 130 %, le bouton du défi perd son mot (étoile seule) en en, nl, de, pl, tr, id, ja ; Tour11R2PadLiveDefiTest ne couvre pas ce cas. | choix du lot, écrit dans le rapport |
| 2 | moyen | `Challenge.kt:447`, `PadLivePages.kt:199` : textes qui peuvent rétrécir jusqu'à 8 sp, contre 14 sp dans `DESIGN.md` (principe 3). | ouvert ; taille rendue non mesurée |
| 3 | moyen, soupçonné | `PadLiveScreen.kt:357-365` : 360×640 à 130 %, défi, « Plus » et note ouverts, les pads tomberaient vers 41 dp. | ouvert, non prouvé, écrit dans le rapport |
| 4 | mineur | `PadLiveScreen.kt:362` : le panneau du défi peut changer de hauteur quand la note s'efface. | ouvert |
| 5 | mineur | `PlayedTake.kt` : une prise arrêtée par la limite peut afficher 17 mesures, puis 16. | ouvert, écrit dans le rapport |
| 6 | mineur | Nom gardé à chaque lettre, champ vide ignoré ; renommer peut changer la couleur et l'icône du pad. | ouvert |
| 7 | mineur | « Une seule annulation » (décisions, KDoc de `rename`) : vrai pour des lettres à moins de 0,6 s l'une de l'autre ; une pause crée une seconde étape. | ouvert, texte à préciser |
| 8 | mineur | `PlayedTake.kt` vers 233 : un collecteur par prise posée reste vivant tant que le pad reste. | ouvert, sans effet visible |
| 9 | mineur | La ligne du tempo n'est testée qu'à 100 % sur 780 dp ; 130 % et couché non prouvés. | ouvert, écrit dans le rapport |
| 10 | mineur | La ligne du tempo suit le projet : tempo baissé pendant l'essai, elle disparaît alors que le défi joue encore à 120. | ouvert |
| 11 | mineur | Rapport : résultat du self-test absent. | corrigé |

Vérifié sans rien à signaler : annulation, reprise et fermeture de `waitForPads` ; les phrases d'acceptation tiennent à la lecture, avec les réserves ci-dessus ; 14 traductions et leurs trois paramètres ; aucun ancien test modifié ; aucun fichier hors de la fiche ; ni audio, ni titre, ni secret, ni nom de modèle.

Verdict : 0 bloquant, 0 grave
