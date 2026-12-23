# C18T-04 : relecture neuve
Relu : 71a13c6ba5e04e8a92b23ddc7e08288c1a1a5761

Relecteur : agent neuf, qui n'a rien écrit dans ce lot. Lecture seule, aucun test lancé. Deux passages : tout le lot à a1abb5386, puis la différence a1abb5386..71a13c6ba (36631ae5f rouge, 91ebb4072 vert, 71a13c6ba rapport).

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | moyen | V1-176 : le bouton « Gamme et accords ↓ » manquait dès que l'écran était couché, tablette comprise (`SynthScreen.kt:543`). | **Réglée** pour la tablette couchée : la condition devient `!landscape \|\| screenHigh >= TALL_LANDSCAPE` (440 dp), avec un test rouge puis vert. Limite restante, écrite dans le rapport et les décisions : pas de bouton sur un téléphone couché. |
| 2 | mineur | V1-081 : la décision changeait celle du 2026-10-20 sans la citer. | **Réglée** : `docs/decisions/c18t-04.md` cite l'ancien texte, conforme à `docs/DECISIONS.md:138`, et dit « remplace, pour ce cas ». |
| 3 | mineur | V1-081 : `theFloatingKeyboardFoldedByHandStaysFolded` fait défiler la page, il ne lance pas de lecture comme le dit la phrase d'acceptation. | **Ouverte**, dite dans le rapport (« À savoir ») : à constater avec une vraie lecture par un testeur neuf. |
| 4 | mineur | V1-061 : le cas « grandes lettres » du test (`font`) n'était jamais joué debout. | **Réglée** : `theKeysStayInSightWithTheScaleOpenInBigLetters` (130 %) ajouté, annoncé vert d'emblée. |
| 5 | mineur | V1-171 : aucun test du sens de la flèche dans une langue de droite à gauche. À la lecture, le code est bon. | **Ouverte**, dite dans le rapport. |
| 6 | mineur | Le commit vert fb1d51d29 retouchait deux tests du commit rouge sans que le rapport le dise. | **Réglée** : les deux retouches sont dites. La raison donnée est exacte : dans `HarmonyPanel` (`PianoRoll.kt`), « Tonique » ne s'affiche que si une gamme est choisie, « Progression » s'affiche toujours. |
| 7 | mineur | `ChordPads.kt:91` était présenté comme le même défaut que C18-live-26. | **Réglée** : le rapport parle d'une fragilité sans symptôme trouvé, ce qui correspond au code. |
| 8 | mineur (nouvelle) | V1-176 : aucun test ne garde l'absence du bouton sur un téléphone couché, ni le seuil de 440 dp. De plus, la décision et le rapport parlent de « téléphone » et de « tablette », alors que le code regarde la hauteur de la page : une petite tablette couchée (1006 × 528 dp avant les barres de l'appli) pourrait passer sous 440 dp et ne pas avoir le bouton. Hauteur réelle non mesurée. | **Ouverte**, à regarder sur la petite tablette couchée. |
| 9 | mineur (nouvelle) | Rapport : la ligne V1-061 du tableau ne cite pas le nouveau test `…InBigLetters`, nommé seulement dans « Ce qui a changé en route ». | **Ouverte**, texte seul. |

Vérifié sans rien à signaler :

Le changement du second passage
- Pas de bascule en boucle autour du seuil : `screenHigh` et `harmonyBelow` se lisent sur la boîte entière, pas sur la page que le bouton raccourcit. C'est le même seuil que `tall` (`SynthScreen.kt:431`).
- Tutoriel : la condition `!TutoHints.active` n'a pas bougé, le bouton y reste absent.
- Couché, la grille mesure la hauteur de la boîte moins 64 dp : elle tient encore au-dessus du bouton aux tailles de lettres courantes. En très grandes lettres, l'écart estimé est de quelques dp.
- Clavier flottant : il demande que les sons soient en vue, et ils sont sous la carte « Gamme et accords » ; il ne se montre donc normalement pas avec le bouton.
- Le nouveau test de tablette couchée cherche le bouton que l'ancienne condition cachait : il devait bien être rouge avant 91ebb4072.
- Rapport : le code final, l'ordre des commits et le compte de 23 tests C18t04 (21 + 2) concordent avec le dépôt ; 442 (440 + 2) est cohérent. Le self-test non rejoué après 91ebb4072 est dit franchement. Les quatre fichiers changés sont dans la fiche.

Le reste du lot
- Note tenue : la relâche est retenue à l'appui et appelée dans `finally` ; au Live elle part sur la piste qui a joué ; au Synthé, `keysDown` retient la piste et les notes de l'accord. Tous les appels de `Keyboard`, `PlayKeys`, `PlayPanel` et `TrackBar` ont été relevés.
- Clavier : hauteur toujours bornée ; touches noires à 61 % tant que les noms ont leur place ; au Live, une octave sous 540 dp et deux au-delà.
- « Tonique » et « Gamme » sont sous les touches debout, dans la partie qui défile sur tablette couchée, absents avec les pads d'accords.
- Flèche des pistes : zone de 24 dp, marge d'au moins 8 dp aux trois endroits, 10 dp perdus comme annoncé ; « Voir les autres pistes » est traduit dans les 14 langues.
- « Bend » et « Modul. » tiennent sur une ligne.
- `Lot6UiTrackBarMoreTest` cite la phrase qui remplace l'ancienne ; les témoins verts d'emblée sont annoncés.
- Fichiers dans la fiche, hors cherry-pick des zones de textes ; 27794fe57 contenue ; états « tenté » ; aucun secret, aucun audio, aucun nom de modèle.

Non vérifiable par le relecteur :
- les résultats annoncés (23, 442 et 754 tests, self-test, 934 écarts), et le fait que chaque test rouge l'était pour la bonne raison ;
- le rendu réel et les captures ; des captures de référence de tablette couchée en vue Notes peuvent changer, la page y perdant la hauteur du bouton (le rapport annonce des captures différentes) ;
- la hauteur réelle de la page du synthé sur une petite tablette couchée (remarque 8) ;
- le toucher de la flèche au bord de l'écran, près du geste retour ;
- le comportement sur un vrai téléphone, en lecture et en enregistrement.

Verdict : 0 bloquant, 0 grave
