relu : 211d349c6634459c9492404d50f021231ae29135

# Relecture neuve du lot C18T-N1 (2026-12-24)

Relecteur neuf, sans part dans le code. Lu : le diff du moteur entre `9d25d425ee` et `76d6c29ba5`. Sondes compilées dans une copie, contre l'ancien et le nouveau moteur. Deux relectures avaient eu lieu avant, sur `9c9787a92c` et `ba456baef0` : leurs constats et leur suite sont dans le rapport du lot.

## Vérifié
- Suite `engine_tests` entière : 0 échec. Les quinze tests du lot passent aussi sous ASan et UBSan, sans alerte.
- Aucun test ancien retiré ni assoupli ; sous `engine/`, seuls les fichiers permis sont touchés.
- AIL-05, AIL-06 : ▶ redonné et ■ ▶ d'un coup, à 12 instants, sans grille, au 1/16 et au temps, à 60, 120 et 174 BPM. Sans swing, même durée que sans relance à 0,003 temps près (avant : 1,8 à 4,9 temps). Un vrai ■ arrête le lancer.
- AIL-29 et « Tout remettre » : 9 scénarios, sinus de 50 à 1000 Hz, 10 phases, 14 délais. Pire saut : 1,5 fois le pas du son, hors les mineurs 2 et 3 (avant : jusqu'à 286 fois).
- Effets de fin puis ▶ redonné : la musique revient en 0,5 à 1 mesure.
- N1-04 : départ en plein son, premier échantillon à 0,015 au plus (avant : 0,80). Prise non décalée, ou décalée plus tard : attaque intacte.
- Cas non visés : 40 parties au hasard sur 40 identiques au bit près.
- Temps réel : 0 allocation comptée pendant le rendu ; ni verrou ni journal à la lecture ; aucun NaN.

## Pas vérifié
Écoute à l'oreille, téléphone, export, écoute en direct du banc, TSan, vraies prises enregistrées. Boucle de chanson et saut de partie : lus, pas sondés.

## Constats
- Bloquant : aucun. Grave : aucun.
- Moyen, dû au lot : `AudioTracks.cpp:184` et `:199`. Une prise décalée dont le son commence dans la première milliseconde après le nouveau départ et monte en douceur (0,5 ms ou plus, ou son grave) reçoit la montée de 5 ms : -2,6 à -4,9 dB sur 5 ms. Intacte si l'attaque est franche ou tombe plus tard.
- Mineur 1, dû au lot : prise coupée pile sur la première image de son : même effet (-5,2 dB).
- Mineur 2, reste réduit par le lot : `LiveEffects.cpp:315`, « Tout remettre » dans les 5 ms qui suivent un second frein : saut de 0,317 au pire (0,786 avant).
- Mineur 3, sans doute déjà là avant, non isolé : « Inverser » quelques images avant la fin du redémarrage de la bande : saut de 0,022.
- Mineur 4, dû au lot : `Mixer.cpp:1268`, avec un swing de 0,6, un lancer relancé dure jusqu'à 0,15 temps de plus.
- Mineur 5, choix assumé : `LiveEffects.cpp:424`, la musique revient au bout du temps qui restait, pas forcément sur une barre.

Conseil : le lot peut entrer ; le moyen se règle à part.

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de 76d6c29ba5 à 211d349c66. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-n1-rapport.md`, `c18t-n1.md`).

Verdict : 0 bloquant, 0 grave
