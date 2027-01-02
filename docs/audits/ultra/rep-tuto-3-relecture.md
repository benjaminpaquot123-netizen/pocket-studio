# REP-TUTO-3 : relecture finale

relu : cefb5de2dd7d9dfaec82a724f008f4a6448ae199

Relecture neuve de l'écart, paquet 47 (2026-12-22, un autre relecteur) : RhythmScreen.kt, TutoJourneyTest.kt, RepTuto3GridTest.kt, l'oracle t9-d02-cases-grille et la ligne « fichiers: », 4 remarques : le test des 16 numéros exige leur présence, pas qu'ils soient à l'écran ; les pointillés suivent TutoHints.cells, pas tutoActive ; à 320 dp de large les deux numéros d'une case se frôlent (calculé, pas mesuré) ; l'oracle, sous docs/, n'est pas dans la ligne « fichiers: ». 0 bloquant, 0 grave. La relecture d'avant suit, inchangée.


relu : 305d249a8d2d581048f069c786e1adfbd7191492

Relecture neuve de l'écart, paquet 47 (2026-12-22, un autre relecteur) : les cinq filtres retirés vivent dans project-model, joué en entier par son propre morceau ; ligne 53 reformulée, même sens ; aucun code changé. 0 bloquant, 0 grave. La relecture d'avant suit, inchangée.


relecteur : agent neuf, lecture seule, n'a pas écrit le code

relu : 5a9acc5f6c2de73a7553e533ebc2b9d528f51c26

Suite de la relecture de b8db75ea par le même relecteur ; ici, tout ce qui a changé depuis (`a4764f51`, `82e60366`, fusion `a5f0c0b9`, `5a9acc5f`).

## Vérifié (par lecture)

- `retro_techno.json:250` : « Écoute l'Intro : le kick, les charleys et le zap. » dit les briques jouées (`kick,hat,open_hat,perc`), comme l'étape où on la construit.
- Cette phrase dans les 14 langues : présente une seule fois, sens juste, mêmes mots que l'étape « crée l'Intro » ; l'ancienne phrase est retirée partout et aucun tuto ne s'en sert.
- `RhythmScreen.kt:1221` : `ownerHit == null` retire le numéro des cases qu'un triolet couvre ; sa case de départ n'en avait déjà pas (3 coups). La condition garde `tutoActive` : hors tuto, rien ne change.
- Les deux tests échouent bien, à la lecture, sur le code d'avant : le numéro de la case couverte existait ; « la 909 » ne couvre plus le zap. « batterie » et « rythme » couvrent toujours les percussions.
- Rapport contre git : commits et ordre rouge puis vert justes ; liste « fichiers: » identique aux commits du lot, plus ce fichier ; après `82e60366`, seuls des textes de `docs/` changent, comme il le dit.
- Lot entier, déjà relu sur b8db75ea : fiche, décisions, phrases d'Intro et de Fin des 37 styles, `4fe1380b` et `22ec2416` en entier.
- Dans ce qui a changé : aucun audio, secret ni nom de modèle.

## Pas vérifié

- Aucun test, Gradle ni banc lancé (consigne) : les chiffres du rapport (1652 tests, 551 tests, robot du tuto) ne sont pas rejoués. Aucune capture regardée, rien écouté.
- Traductions de `02ae0274` et `a6e78be9` : échantillon seulement. Aucune relecture par un locuteur natif.

## Constats

| N° | Gravité | Constat (fichier:ligne) | État |
|---|---|---|---|
| 1 | gêne | `retro_techno.json:250` : l'Intro disait « la 909 seule » et jouait aussi le zap. | réglé à la lecture (`82e60366`), test compris |
| 2 | gêne | `RhythmScreen.kt:1221` : numéro posé sur une case couverte par un triolet. | réglé à la lecture (`82e60366`), test compris ; pas vu en image, déclaré |
| 3 | gêne | Allemand, 11 phrases cassées du type « tippe auf „Kopieren“ folgt / transponiert… » (`i18n/de/tuto_house.json:185`, `tuto_techno.json:451`, `tuto_autres.json:29`…). | ouvert, ancien ; les onze sont maintenant déclarées |
| 4 | gêne | Beaucoup d'écoutes d'Intro et de Fin jouent des briques choisies (`parts:`), pas la vraie partie du morceau. | permis par la fiche, déclaré |
| 5 | détail | En arabe à 200 %, une case 1 à marque propre perd « 1 → ». | ouvert ; dit dans les décisions et le rapport |
| 6 | détail | `acf3f328` et `a6e78be9`, commits verts, changent aussi un test. | dit dans le rapport, exact |
| 7 | détail | `4fe1380b` et `22ec2416` n'ont pas de commit rouge. | déclaré |
| 8 | détail | dnb : « un son de basse reese », sans guillemets, échappe au test du son affiché. | ouvert, déclaré |
| 9 | détail | techno, `map_drop2` : « avec toute son énergie » alors que le Drop 2 perd le Rim. | ouvert, déclaré |
| 10 | détail | Espagnol « casilla(s) » : acceptation tenue en partie. | ouvert, déclaré |
| 11 | détail | Restes de langue : clap de l'Intro gabber, « हर मुखड़ा से », « حشوة » hors liste, « padinde », « %16 swing » répété. | ouverts, déclarés |

Aucun constat neuf. Non faits et déclarés : n° 7, onglet Mix du n° 15, guide néerlandais du n° 11. Rouges hérités déclarés : `F58HindiSimpleTest`, `I18nCatalogTest.noTranslationIsLeftUnused` (« ROUGE langues » dans la garde transverse).

Verdict : 0 bloquant, 0 grave

## Relecture neuve de bb3272e3 (rouge du paquet 47, 2026-12-22)

0 bloquant, 0 grave, 0 gêne, 2 remarques. Test non affaibli ; la garde reste testée par `RepTuto2ControllerTest` (deux touchers à 200 ms). Remarques : commentaire inexact sur le délai (corrigé) ; la limite de 500 ms et le vrai bouton ne sont pas essayés en double toucher (laissé).

## Relecture neuve de a231fe9e..a3214a54 (deuxième rouge du paquet 47, 2026-12-22)

rejeu changé : t9-d02-cases-grille : relu, l'oracle n'est pas assoupli (« 1 1 » = temps 1 et case 1 ; « [état « » juste après le nom refuse toujours « coupé »). Aucun autre oracle ne cite une case par son chiffre.

0 bloquant, 0 grave, 4 remarques. Le « 1 » à 2,82:1 du rejeu : expliqué ensuite par la capture (fondu de défilement). Test qui pouvait passer sans numéro à l'écran : réglé, les 16 numéros sont exigés. Contraste de « 1 → » en arabe non mesuré, et numéro du temps sur un coup très doux (ancien) : laissés, dits dans le rapport. Relu sans lancer de test.

Verdict : 0 bloquant, 0 grave
