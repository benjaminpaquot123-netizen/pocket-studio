# Relecture neuve du lot T18-10

relu : 4f9b7972b2da8854c7f229a925f0a6bc7e26625f

Relecture par lecture du code et calcul à la main. Aucun test lancé.

## Constats

1. **Gêne (calculé)** : `PianoRoll.kt:329-337` et `:647-648`. « Tout voir » ne remonte la page que si les lignes tomberaient sous 5 dp. Avec un mince morceau de grille en vue, il écrase les notes au lieu de remonter la grille. Exemple : accords de 57 à 67 (13 lignes à montrer), 70 dp de grille en vue : lignes d'environ 5,4 dp, la page ne bouge pas. Toutes les notes tiennent, mais elles sont très fines à toucher, et cette hauteur reste quand on fait ensuite défiler la page.

2. **Gêne (calculé)** : `PianoRoll.kt:1271` et `:1289`. Notes tout en bas du clavier, page qui coupe le bas de la grille : le défilement de la grille bute à sa fin. Exemple : grille de 380 dp, lignes de 20 dp, 300 dp en vue : la ligne la plus basse visible est 28 ; une basse sur 24 à 27 reste sous le bord au retour, et il faut faire défiler la page. V2-131 est donc fausse dans ce cas limité. `rowToFrame` connaît cette limite, `openTop` non. Le rapport n'en parle pas.

3. **Gêne (calculé)** : `NoteEdits.kt:113-114`. Phrase à cheval sur une barre : des notes du pas 8 au pas 24 (une mesure de long, en 4/4) se copiaient au pas 24 ; elles se copient maintenant au pas 40, avec une mesure vide entre les deux. Le rapport le dit (« laisse un trou »), mais le classe en détail. Aucun test de `T1810DuplicateTest` ne couvre ce cas.

4. **Gêne (lu)** : `PianoRoll.kt:555`, `NoteEdits.kt:115`. Boucle d'une seule mesure (la longueur par défaut selon le commentaire de `PianoRoll.kt:652`) : « Dupliquer » ne pose rien, l'appli dit d'allonger la boucle, puis il faut recommencer. « Coller », lui, allonge la boucle tout seul. Le rapport le dit.

5. **Détail (lu)** : `PianoRoll.kt:660-675`. Le second cadrage n'est pas coupé pendant un tuto ; seule la remontée de la page l'est (`:648`). Le « Jamais pendant un tuto » du rapport n'est vrai que pour la page. Ce second contrôle mesure aussi `clipNow.notes` sans les notes en pointillés.

6. **Détail (calculé)** : `PianoRoll.kt:646`. Le plancher de 5 dp peut être arrondi vers le haut : sur un écran à 1,5 pixel par dp, 7,5 devient 8 pixels. Avec des notes très écartées (environ 60 lignes ou plus), la plus basse peut être rognée. Le rapport prévient déjà pour les notes très écartées.

7. **Détail (lu)** : `PianoRoll.kt:551-559`. La mesure choisie par son numéro reste en mémoire. Si elle n'a qu'une note, un appui long sur cette note puis « Dupliquer » la copie une mesure plus loin, et non juste derrière.

8. **Détail (lu)** : `docs/decisions/t18-10.md`, V2-072, dit « une mesure suivante » sans dire que la copie part deux mesures plus loin quand des notes commencent dans deux mesures ; le rapport le dit.

Points regardés sans défaut trouvé :
- `openTop` : jamais de minimum au-dessus du maximum ; clip vide placé comme avant (76, ou 57 pour une basse) ; quand toute la mélodie tient dans les lignes vues, chaque branche la montre entière, sauf la limite du constat 2.
- Second cadrage : une seule fois, pas de boucle, abandonné si l'on a zoomé entre-temps.
- Duplication : en 3/4 la mesure compte 12 pas ; une dernière note qui dépasse un peu la barre n'ajoute pas de mesure ; un motif d'une demi-mesure ou moins se copie toujours juste derrière ; notes hors boucle comptées et dites. `T1810DuplicateTest`, relu, vérifie bien les trois premiers points.
- Aide : 14 langues, deux phrases chacune, et le mot cité pour « Aucune » est celui du bouton dans chaque langue. `PianoRollRound2Test` ne change que la phrase attendue, avec V2-095 citée en commentaire.
- « Aucune » avec l'outil « Dessiner » : le bouton vide le choix (`PianoRoll.kt:971`), et la touche suivante enlève la note, comme le dit l'aide.

## Verdict par phrase

- V2-121 : tenue (lu). V2-146 : tenue (lu) ; renommer la piste remet la longueur à 1/8, dit dans le rapport.
- V2-131 : tenue quand la mélodie tient dans les lignes vues, sauf notes tout en bas du clavier sur une grille coupée (constat 2).
- V2-072 : tenue si la boucle a au moins deux mesures et si la phrase dépasse une demi-mesure ou est choisie par son numéro (constats 3 et 4).
- V2-143 : tenue dans les cas courants (constats 1 et 6).
- V2-145 : tenue ; l'aide décrit le vrai geste (doigt tenu 0,3 s sur une case vide), geste inchangé.
- V2-095 : tenue ; l'aide annonce les deux touches, geste inchangé.

Rapport et décisions : conformes au code sur ce que j'ai pu relire, sauf les imprécisions des constats 5 et 8 et l'oubli du constat 2.

## Non vérifié

- Aucun test, garde, self-test ni balayage du tuto relancé : les chiffres du rapport, les « rouge puis vert » et les rouges hérités sont pris tels quels. Les commits « rouge » existent bien avant leurs « vert » dans l'historique.
- Rien vu sur un écran ni sur un téléphone ; la part de grille réellement visible selon les appareils n'est pas mesurée.
- Qualité des traductions par un locuteur ; clé orpheline de `ultra2z5.json`.

Verdict : 0 bloquant, 0 grave
