# Relecture neuve : lot C18T-04

relu : 519f9fc544d01e7e360fb3816415bff88eb6b02f

## Relecture à la porte du paquet 50

Lecture seule, tête 519f9fc544 contre 78bd264476. Aucun test joué.

- Fusion : refaite à blanc ; seuls des marqueurs de conflit et un bloc de zones en double ont été retirés, rien d'ajouté à la main. Aucune phrase perdue ; « Voir les autres pistes » existe dans les 14 langues.
- Code : relu en entier. `SynthScreen.kt` a aussi changé sur la branche : son réglage des grandes lettres est toujours là. Une note se relâche sur la piste qui l'a jouée, donc pas de note coincée. Rien au thread audio.
- Depuis la relecture précédente : seule la relecture a changé.
- La liste « fichiers » couvre tout le lot, mais nomme encore I18n.kt et le dossier i18n, qui ne diffèrent plus de la branche (détail).
- Dépôt public : ni secret, ni audio, ni nom de chanson, de pack ou de vendeur, ni lien symbolique.
- Détail : la flèche de la barre des pistes n'a que 24 dp de large, le minimum.
- Détail, dit par le lot : pas de bouton « Gamme et accords » sur un téléphone couché.

## Relecture d'avant l'absorption
Relu alors sur 8daf274353ac23557204c0d38437ff2571d60c39

Relecteur : agent neuf, qui n'a rien écrit dans l'appli, les tests ni le rapport de ce lot. Lecture seule, aucun test lancé. Trois passages : tout le lot à a1abb5386 ; la différence a1abb5386..71a13c6ba (36631ae5f rouge, 91ebb4072 vert, 71a13c6ba rapport) ; la différence 71a13c6ba..8daf27435, textes seuls.

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | moyen | V1-176 : le bouton « Gamme et accords ↓ » manquait dès que l'écran était couché, tablette comprise (`SynthScreen.kt:543`). | **Réglée** pour la tablette couchée : la condition devient `!landscape \|\| screenHigh >= TALL_LANDSCAPE` (440 dp), avec un test rouge puis vert. Limite restante, écrite dans le rapport et les décisions : pas de bouton sur un téléphone couché. |
| 2 | mineur | V1-081 : la décision changeait celle du 2026-10-20 sans la citer. | **Réglée** : `docs/decisions/c18t-04.md` cite l'ancien texte, conforme à `docs/DECISIONS.md:138`, et dit « remplace, pour ce cas ». |
| 3 | mineur | V1-081 : `theFloatingKeyboardFoldedByHandStaysFolded` fait défiler la page, il ne lance pas de lecture comme le dit la phrase d'acceptation. | **Ouverte**, dite dans le rapport (« À savoir ») : à constater avec une vraie lecture par un testeur neuf. |
| 4 | mineur | V1-061 : le cas « grandes lettres » du test (`font`) n'était jamais joué debout. | **Réglée** : `theKeysStayInSightWithTheScaleOpenInBigLetters` (130 %) ajouté, annoncé vert d'emblée. |
| 5 | mineur | V1-171 : aucun test du sens de la flèche dans une langue de droite à gauche. À la lecture, le code est bon. | **Ouverte**, dite dans le rapport. |
| 6 | mineur | Le commit vert fb1d51d29 retouchait deux tests du commit rouge sans que le rapport le dise. | **Réglée** : les deux retouches sont dites. La raison donnée est exacte : dans `HarmonyPanel` (`PianoRoll.kt`), « Tonique » ne s'affiche que si une gamme est choisie, « Progression » s'affiche toujours. |
| 7 | mineur | `ChordPads.kt:91` était présenté comme le même défaut que C18-live-26. | **Réglée** : le rapport parle d'une fragilité sans symptôme trouvé, ce qui correspond au code. |
| 8 | mineur | V1-176 : aucun test ne garde l'absence du bouton sur un téléphone couché, ni le seuil de 440 dp. De plus, le code regarde la hauteur de la page, pas le modèle d'appareil : une petite tablette couchée (1006 × 528 dp avant les barres de l'appli) pourrait ne pas avoir le bouton. | **Ouverte en partie** : la limite est maintenant dite clairement dans le rapport (« À savoir »). Restent la hauteur réelle à regarder sur la petite tablette couchée, et l'absence de test du seuil, que le rapport ne dit pas. |
| 9 | mineur | Rapport : la ligne V1-061 du tableau ne citait pas le nouveau test `…InBigLetters`. | **Réglée** : le test y est cité, avec « vert d'emblée ». |
| 10 | mineur (nouvelle) | Rapport, ligne du self-test : « rejoué sur 91ebb4072 » ; le tampon du self-test nomme en fait 71a13c6ba. Sans conséquence : entre les deux, seuls des textes changent. La parenthèse « après la seconde relecture, qui le dit encore non rejoué » ne vaut plus avec le présent texte. | **Ouverte**, texte seul. |

Vérifié sans rien à signaler :

Le troisième passage
- Aucun fichier de code n'a bougé depuis 71a13c6ba : seuls `docs/audits/ultra/c18t-04-rapport.md` et `docs/audits/ultra/c18t-04-relecture.md` changent. Le dossier `app` est identique à 91ebb4072, 71a13c6ba et 8daf27435.
- Self-test rejoué : le journal et le résumé disent 391 verts, 0 rouge, 0 en quarantaine, 168 sautés, sortie 0, et le tampon vert est posé. Les 168 sautés le sont tous pour la même raison : ils ne tournent que pendant un tour de sièges (`only with -Phuman.dir`).
- Juge du chantier : 934 écarts, dont les 3 de ce lot annoncés (f145a5167, feb6ca60e, 6de6b154d). Les commits 36631ae5f et 91ebb4072 n'en ajoutent aucun.

Le changement du second passage
- Pas de bascule en boucle autour du seuil : `screenHigh` et `harmonyBelow` se lisent sur la boîte entière, pas sur la page que le bouton raccourcit. C'est le même seuil que `tall` (`SynthScreen.kt:431`).
- Tutoriel : la condition `!TutoHints.active` n'a pas bougé, le bouton y reste absent.
- Couché, la grille mesure la hauteur de la boîte moins 64 dp : elle tient encore au-dessus du bouton aux tailles de lettres courantes. En très grandes lettres, l'écart estimé est de quelques dp.
- Clavier flottant : il demande que les sons soient en vue, et ils sont sous la carte « Gamme et accords » ; il ne se montre donc normalement pas avec le bouton.
- Le nouveau test de tablette couchée cherche le bouton que l'ancienne condition cachait : il devait bien être rouge avant 91ebb4072.
- Rapport : le code final, l'ordre des commits et le compte de 23 tests C18t04 (21 + 2) concordent avec le dépôt ; 442 (440 + 2) est cohérent. Les quatre fichiers changés sont dans la fiche.

Le reste du lot
- Note tenue : la relâche est retenue à l'appui et appelée dans `finally` ; au Live elle part sur la piste qui a joué ; au Synthé, `keysDown` retient la piste et les notes de l'accord. Tous les appels de `Keyboard`, `PlayKeys`, `PlayPanel` et `TrackBar` ont été relevés.
- Clavier : hauteur toujours bornée ; touches noires à 61 % tant que les noms ont leur place ; au Live, une octave sous 540 dp et deux au-delà.
- « Tonique » et « Gamme » sont sous les touches debout, dans la partie qui défile sur tablette couchée, absents avec les pads d'accords.
- Flèche des pistes : zone de 24 dp, marge d'au moins 8 dp aux trois endroits, 10 dp perdus comme annoncé ; « Voir les autres pistes » est traduit dans les 14 langues.
- « Bend » et « Modul. » tiennent sur une ligne.
- `Lot6UiTrackBarMoreTest` cite la phrase qui remplace l'ancienne ; les témoins verts d'emblée sont annoncés.
- Fichiers dans la fiche, hors cherry-pick des zones de textes ; 27794fe57 contenue ; états « tenté » ; aucun secret, aucun audio, aucun nom de modèle.

Non vérifiable par le relecteur :
- les résultats annoncés pour les tests de l'appli (23, 442 et 754 tests), dont je n'ai pas lu les journaux, et le fait que chaque test rouge l'était pour la bonne raison ; pour le self-test, j'ai lu le journal, le résumé et le tampon, sans le rejouer ;
- le rendu réel et les captures ; des captures de référence de tablette couchée en vue Notes peuvent changer, la page y perdant la hauteur du bouton (le rapport annonce des captures différentes) ;
- la hauteur réelle de la page du synthé sur une petite tablette couchée (remarque 8) ;
- le toucher de la flèche au bord de l'écran, près du geste retour ;
- le comportement sur un vrai téléphone, en lecture et en enregistrement.

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave
