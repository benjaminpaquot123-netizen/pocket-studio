# Relecture neuve du lot T18-10

relu : b6a93aa48243c8df0b6d90c370d7517508ea4b9c

Relecture par lecture du code et des papiers du siège de contrôle. Aucun test lancé. Remplace la relecture de 4f9b7972.

## Constats
Tête relue : `b6a93aa48243c8df0b6d90c370d7517508ea4b9c`. Base : `5b1bf5b19`. Lecture seule, rien lancé. `PianoRoll.kt` = `app/src/main/java/com/pocketstudio/app/synth/PianoRoll.kt`.

1. **Gêne** (lu) — `project-model/src/main/kotlin/com/pocketstudio/model/NoteEdits.kt`, `duplicate` : dans une boucle d'une mesure, une phrase de plus d'une demi-mesure vise la mesure 2, qui n'existe pas. Rien n'est copié ; l'appli affiche « Plus de place : allonge la boucle… » (`PianoRoll.kt`, `sayPlace`). Avant, une phrase plus courte que la mesure était copiée en partie. Déclaré dans « Points laissés ».
2. **Gêne** (lu) — même fonction : la copie d'une phrase à cheval sur deux mesures avance de mesures entières et peut laisser un trou. Déclaré par le lot.
3. **Gêne** (lu) — `PianoRoll.kt:647-648` : si les notes sont trop étalées pour la bande visible, « Tout voir » reprend l'ancien calcul (hauteur entière de la grille). Pendant le tuto, la page ne remonte pas (`!tutoOn`) : des notes peuvent rester cachées. Déclaré par le lot.
4. **Détail** (lu) — `T1810RollTest.kt:248-270` : aucun essai de « Tout voir » ni d'ouverture de la grille avec la carte du tuto par-dessus.
5. **Détail** (lu) — `PianoRoll.kt:430-432` : la longueur est rangée par numéro et nom de piste. Renommer une piste la remet à 1/8 (déclaré).
6. **Détail** (lu) — papiers du siège : voir plus bas, l'argument « ancien » saute une étape.

Rien trouvé sur : plantage (bornes de `openTop`, `PianoRoll.kt:1198-1214`, cohérentes, clip vide traité), perte de notes, thread audio (aucun fichier moteur touché).
Traductions (lu) : `t18_10.json` a les 2 mêmes clés dans les 14 langues ; le mot cité pour « Aucune » est celui du bouton dans chacune. Les anciennes clés sont retirées de `c18t_48.json` et `synth.json`. Les 17 autres `t18_NN.json` sont vides.

## Verdict par phrase
Tenue = d'après le code et les tests lus ; aucun test relancé.
- **V2-121** (durée courte sur une autre piste) : tenue. Vue aussi par le siège (écrans 170-171).
- **V2-146** (longueur gardée après le clavier) : tenue, déjà bonne avant le lot.
- **V2-131** (notes visibles au retour sur la grille) : tenue hors tuto. Sous la carte du tuto, non (écrans 74 et 92), pour une cause extérieure au lot.
- **V2-072** (la phrase dupliquée repart mesure 2) : tenue si la boucle a une mesure 2 (constat 1).
- **V2-143** (« Tout voir ») : tenue dans les cas testés ; pas garantie si les notes sont très étalées ou pendant le tuto (constat 3).
- **V2-145** (aide du cadre) : tenue, par l'aide seule ; un test montre que le geste décrit marche.
- **V2-095** (aide des deux touches) : tenue, par l'aide seule ; un test montre que le geste décrit marche.

Les tests vérifient des résultats réels (place des notes, rangées entières visibles, texte exact et traduit). `PianoRollRound2Test` ne change que le texte d'aide remplacé, au nom de V2-095.

## Siège de contrôle
- **13 chapitres, 0 bloqué : exact** (lu). `mesures.json` : réussie, 40 étapes, 13 chapitres sur 13, pas de plantage ; écran 160 : « Tuto fini : bravo ! ».
- **« Corrigé » du siège** : écrans 166, 170-172, 178-179, 181-182, 186 et 188 conformes (lu). Pour V2-072, le nombre de notes (36 puis 42) concorde ; la place de la copie n'est pas vérifiée à l'image.
- **Ancienneté du défaut classé grave au chapitre 12 : défaut ancien, non corrigé, hors du lot T18-10 ; preuve solide mais incomplète (pas rejoué sur la base).**
  - Écrans 149-153 conformes au rapport (lu) : Mélodie à −5, la carte la redemande ; « Lire » puis « Y aller » amènent « Accords ».
  - c36 a (écrans 146-149) et c36 b (écran 57) décrivent le même symptôme, sur « Accords » (lu).
  - `54c709c7` est bien ancêtre de la base ; le dossier `tuto` est identique entre la base et HEAD (lu).
  - Non dit par le siège : entre `54c709c7` et la base, ce dossier a changé (3 fichiers, +275 −99 : `TutoController.kt`, `TutoPanel.kt`, `TutoResume.kt`). Le symptôme n'a pas été rejoué sur la base.
  - Le lot ne touche ni au tuto ni au Mix : rien dans son diff ne peut le créer. « Pas neuf » tient.
- **Ligne « controle: » : vraie** (lu). Le code testé `6dff00539` est celui du siège, 0 bloqué, 0 grave neuf.
- **Appli identique entre `6dff00539` et HEAD : oui** (lu). Diff vide sur `app`, `project-model`, `engine`, `scripts` ; seuls des fichiers de `docs/` changent.
- **Écrans 74 et 92, bande vide : ne vient pas du cadrage de ce lot** (calculé, pas rejoué sur la base).
  - Les rangées passent à 8 px, le minimum, à l'écran 66, au début d'une étape. À cet endroit le code qui les resserre est le pliage du tuto (`PianoRoll.kt:1351-1357`), identique à la base ; « Tout voir » n'a pas été touché avant l'écran 172.
  - 85 rangées de 8 px = 680 px pour une grille de 380 dp (570 px) : elle ne défile que de 110 px. Elle est à fond : Si5, coupé, est la première rangée visible.
  - La carte ne laisse voir que Si5 à Sol4 ; les notes sont plus bas. L'ancien placement aurait buté au même endroit.
- **Limite avouée par le siège** : gestes envoyés en série et écrans lus en partie, surtout après le 60. La seconde lecture ajoutée compense en partie ; personne n'a rejoué.

## Non vérifié
- Aucun test, aucune compilation, aucune CI lancés ; les « rouge puis vert » du lot ne sont pas rejoués.
- Bande vide et grave du chapitre 12 : aucun rejeu sur la base.
- `selftest-resume.txt` donne une empreinte de code (`2053ec8e…`, un arbre git, pas un commit) ; je ne l'ai pas rattachée à `6dff00539`.
- Qualité fine des 14 traductions : lues vite, pas par un locuteur. Écrans du siège : une partie seulement, en texte.

Verdict : 0 bloquant, 0 grave
