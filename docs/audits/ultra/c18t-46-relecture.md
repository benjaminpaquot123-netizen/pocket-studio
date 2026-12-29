# Relecture neuve du lot C18T-46

relu : eb5e1671baff4db3e90573930e72eb2da52cbbab

Deux relecteurs neufs, lecture seule, aucun test lancé : le premier a lu `139c323a3..73291983d` en entier, le second `73291983d..b5ef05943` en détail puis l'ensemble du code de l'appli. Chemins : `app/src/main/java/com/pocketstudio/app/remix/`.

## Première lecture (73291983d), ce qui a été réparé depuis
1. **Mineur, C18-remix-131** : quand « Boucle » change les bornes du bout, le son était coupé et repris. Réparé dans `b5ef05943`.
2. **Mineur, effet de bord de C18-remix-152** : une piste vidée à la main, sans mode de coupe gardé, était recoupée au retour. Réparé dans `b5ef05943`.

## Trouvailles qui restent
1. **Mineur, « Boucle »** (`CutScreen.kt`, `ToolRow`) : j'écoute 5 mesures, « Boucle » en garde 4 ; le premier passage finit sa 5e mesure, hors du bout. Un second « Boucle » à cet instant ne trouve plus de bout sous la ligne : le son s'arrête mais le bout reste une boucle, ou un autre bout coché devient la boucle.
2. **Détail, déjà dans la base** (`CutScreen.kt`, `takeBack`) : ↶ juste après « Boucle » annule la boucle à l'écran, le son continue ; ▶ de la tuile relance puis arrête.
3. **Détail, déjà dans la base, C18-remix-152** : après la retouche du seul bout d'une piste, on y arrive sur « TES BOUTS · 0 » avec « Mesures » déjà écrit ; il faut toucher « Mesures ». S'il reste d'autres bouts, « Mesures » choisi depuis « Un bout » rend la liste existante, avec le trou du bout retouché (choix décrit par `CutShelf.retouch`).
4. **Détail, non confirmé** (`StemBoardRouter.kt`, `again` et `loopHeard`) : course très étroite si un lecteur de secours annonce sa fin hors du fil principal : silence au lieu de la boucle.
5. **Détail, V1-232** : un bout visible à moitié ou plus n'est pas compté comme caché (écrit dans les décisions).
6. **Détail, V1-233** : en très gros texte sans place, pas de puce ; ailleurs elle mord le coin de la vue d'ensemble (écrit dans les décisions).
7. **Détail, C18-remix-63** : même bout sur deux pads, ↶ du dernier : l'appli ne dit plus « Déjà sur un pad » alors que le premier le tient. Elle se tait, elle n'affirme rien de faux.
8. **Détail, planche** (`StemBoardScreen.kt`, `AnswerPlace.spot`) : le tout dernier repli pourrait couvrir « Sur un pad » sur une page bien plus courte que 520 dp ; aucun téléphone réel trouvé. Les autres actions de la carte peuvent être couvertes jusqu'à « OK ».
9. **Détail, planche** : le contenu se recompose à chaque pas du doigt qui choisit un passage ; coût non mesuré.
10. **Détail, « Un bout »** : une barre déplacée puis remise laisse un pas ↶ qui ne change rien (hors de la phrase AIL-22).
11. **Détail, C18-remix-169** : un trait tiré plus vers le haut que de côté est lâché jusqu'au lever du doigt, même là où la page ne défile pas.
12. **Détail, tests** : `C18t46LoopHeardTest` ne prouve ni la tête de lecture ni l'arrêt après « Boucle » ; `aStemEmptiedByHandStaysEmpty` vérifie le modèle, pas l'écran.

## Phrases d'acceptation (à la lecture)
- Tenues : V1-044, V1-073, V1-077, C18-remix-165, 156, 169, 21, 63, 151, 170, AIL-22, AIL-41 (déjà fait : `undo()` n'a pas changé).
- Tenues avec réserve : V1-232 (n° 5), V1-233 (n° 6), C18-remix-131 (n° 1), C18-remix-152 (n° 3).
- Non pris : V1-147 ; aucun reste trouvé dans le code ni les tests.

## Sain
- Arrêt par ▶ après « Boucle », rappels tardifs après `stop()`, « Boucle » pendant le chargement, lecture ratée.
- Gestes : la direction se décide une fois ; un pincement rend les coupes, les coches et ↶.
- Aucun test sauté ajouté ; `CutLocalNoteScrollTest` : une seule méthode adaptée, plus un sélecteur et des imports. Aucun fichier hors liste.

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de b5ef059433 à eb5e1671ba. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-46-rapport.md`).

Verdict : 0 bloquant, 0 grave
