# REP-T17-LIVE : relecture neuve

Relecteur : agent neuf, lecture seule. Aucun test lancé, rien vu à l'écran, rien mesuré : « vérifié » = lu dans le code ; « supposé » = déduit du code, à confirmer par un test.

relu : 89c43dc2

| n° | gravité | constat (fichier:ligne) | état |
|---|---|---|---|
| 1 | moyen | `LiveScreen.kt:946` : au-dessus de la police 130 %, la note de prise a droit à 4 lignes sans que l'affichage garde leur place : la grille peut bouger au départ de la prise et pendant la prise, quand un avertissement remplace la note. Au départ, elle bougeait déjà avant le lot ; le passage de 2 à 4 lignes vient du lot. Écrit dans la décision. | code vérifié ; mouvement supposé |
| 2 | moyen | `F62PolishWordsTest.kt:36` (project-model, hors liste) lit la clé orpheline « Pads enregistrés, pas M : pour un break, utilise ■. » : la purger à l'entrée du paquet fait tomber ce test. Dit au rapport ; à régler dans le même geste que la purge. | vérifié |
| 3 | mineur | `LiveScreen.kt:974-990` : la forme de la ligne « Morceau écrit » dépend de la présence d'Annuler. Il disparaît dès qu'autre chose change après la prise (`RhythmViewModel.kt:6244`) : la ligne peut alors passer de deux étages à un, et la grille monter d'un cran sous le doigt. Avant le lot, deux lignes au plus : hauteur presque fixe. Aucun test ne joue ce passage. | code vérifié ; mouvement supposé |
| 4 | mineur | `LiveScreen.kt:974-990` : la ligne de fin de prise peut être plus haute qu'avant le lot (trois lignes à côté des boutons, ou deux étages ; deux lignes au plus avant) et n'est pas comptée dans la place gardée (`TakeBanner`, 871-883) : la grille peut descendre un peu quand la prise finit. Prix de la phrase entière ; la décision ne dit pas ce mouvement. | code vérifié ; mouvement supposé |
| 5 | mineur | `besideButtons` (`LiveScreen.kt:1004`) recopie à la main la largeur des boutons (24 dp de marges, 48 dp pour ✕, 2 dp de jeu) et la liste des boutons, déjà écrite dans `choices`. Juste aujourd'hui ; un bouton ajouté ou une marge changée d'un seul côté ramènerait des mots coupés. | vérifié |
| 6 | mineur | `RepT17LiveTest.kt:250` : le test neuf « une seule rangée » ne joue que le français, à 411 dp, sans « Versions ». Annuler absent n'est joué nulle part dans le lot. Les mots entiers sont, eux, cherchés dans les 14 langues à 360 dp, 316 dp, 130 % et 200 %, avec les trois boutons. | vérifié |
| 7 | mineur | `besideButtons` refuse seulement une coupe hors d'un espace : « 3 » peut finir une ligne et « parties » ouvrir la suivante, ou « : » ouvrir une ligne. Aucun mot n'est coupé. | code vérifié ; rendu supposé |
| 8 | mineur | `RepT17LiveTest.kt`, `gridStays` : le paramètre `fromReady` trompe, la suite commence à « Prêt » (`Armed`), jamais au repos (`Ready`). La place de la grille n'est jouée ni à 200 %, ni à 130 % sur 316 dp. | vérifié |
| 9 | mineur | L'avertissement de limite n'est cherché coupé par aucun test du lot : `gridStays` ne regarde que la place de la grille. Long, il pourrait être coupé sur un petit écran ; avant le lot, il était déjà limité à deux lignes, sans rapetisser. | trou vérifié ; coupe supposée |
| 10 | mineur | Portugais, `pt-BR/rep_t17_live.json` : « Sair para o take: … » se lit aussi « sortir vers la prise ». « Sair encerra o take » serait net. | vérifié |
| 11 | mineur | La note ne dit plus que les pads, eux, sont enregistrés (l'ancienne le disait) ; la décision n'explique pas cette perte. | vérifié |
| 12 | mineur | `rep-t17-live-rapport.md` : le dernier couple rouge / vert et la tête du code y sont maintenant (constat précédent réglé). Restes : le rouge `efb105ac` n'est pas nommé, seul son vert l'est, et la garde transverse et `:project-model:test` sont donnés sans le sha joué. | vérifié |
| 13 | mineur | Déjà là avant le lot : « Break : ■ » se lit à côté de « ■ Arrêter » (même signe, deux effets), et `LiveCellMenu.kt:193` (hors liste) garde « ■ Fin » pour arrêter l'enregistrement d'une case. Pour un autre lot. | vérifié |

## Le point neuf : `besideButtons` et la ligne « Morceau écrit »

- Mesure : même style de texte (`labelLarge`), mêmes marges et même largeur minimale que les vrais boutons, ✕ à 48 dp, 2 dp de jeu pour les arrondis. La phrase est mesurée dans un peu moins de place qu'elle n'en aura. Pas d'écart trouvé.
- Coupe : la phrase n'a plus de limite de lignes, donc jamais de « … ». Une coupe hors d'un espace envoie la phrase au-dessus des boutons.
- Annuler absent : la mesure ne le compte pas, comme l'affichage. Voir n° 3.
- Arabe : langue et style passent par la même mesure ; rien n'est placé à gauche ou à droite en dur.
- Police 200 % et petit écran : place restante nulle ou trop étroite = phrase au-dessus, boutons à la ligne s'il le faut.
- Fantôme : « Morceau écrit » n'est jamais dessiné en fantôme ; la place gardée ne le mesure pas (n° 4).
- Coût : quatre petites mesures au plus, gardées en mémoire d'un affichage à l'autre, seulement tant que la ligne est là. Négligeable, par lecture.
- Aucune mesure « intrinsèque » dans `LiveScreen.kt` : pas de plantage à craindre de ce côté.

## Constats de la relecture précédente (faite sur caeec899)

- Encore valables : ses n° 1, 2, 3, 4, 5, 6, 8 et 9 (ici n° 1, 2, 8, 9, 10, 11 et 13).
- Son n° 7 (rapport en retard) : réglé pour le second couple rouge / vert ; le dernier est réglé aussi ; petits restes au n° 12.
- Son n° 10 (deux étages) : réduit, la phrase reste à côté des boutons quand elle y tient ; le reste est au n° 4.

## Sans défaut trouvé, par lecture

- T17-06, T17-19, T17-67, T17-69, T17-133, T17-136, T17-145, T17-146 : le code répond à la phrase d'acceptation. T17-68 : non pris, dit « bloqué » au rapport.
- T17-06 : l'ancienne chanson est bien gardée dans « Versions » (`SongVersions.kt`, `keepingVersion`), la promesse du dialogue est vraie.
- Le saut entre « Prêt » et REC avec un morceau déjà écrit est donné comme antérieur au lot ; cette mesure n'a pas été refaite ici.

## Le rapport, relu à 89c43dc2

- De `31903b48` à `89c43dc2`, un seul fichier change : `rep-t17-live-rapport.md`. Aucun code, aucun test, aucun texte de l'appli.
- Les 30 lignes « chemin: » nomment 30 tests qui existent tous dans `RepT17LiveTest.kt`, qui en a 30.
- États, points laissés et limites de la grille : conformes au code et à la décision ; rien de promis en trop.
- Les résultats de tests (nombres, verts, rouges, et le rouge dit hérité de `F58HindiSimpleTest`) sont ceux de l'équipe : non rejoués ici.

Verdict : 0 bloquant, 0 grave
