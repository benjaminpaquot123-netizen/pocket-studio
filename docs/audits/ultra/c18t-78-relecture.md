# Relecture neuve : lot C18T-78

relu : 2b6d646842aa9ab3c93510c4890cc52f63d31417

## Relecture à la porte du paquet 50

- Tête relue : 2b6d646842 (aussi 66, 68, 80). Lecture seule, aucun test joué, rien compilé.
- Fusion : la dernière est identique à une fusion refaite à neuf, sans conflit. Aucun marqueur, 3184 catalogues JSON valides, aucune phrase du paquet perdue ni changée, 91 zones dans `I18n.kt`, une fois chacune.
- Lots portés : tous leurs commits de code sont là ; il manque un commit de relecture de 68 et une fusion de 66, sans code. `PadLiveScreen.kt` ne diffère du paquet que par l'ordre de deux déclarations, présentes une fois chacune.
- Depuis l'ancienne relecture : aucun code du lot changé hors fusions. La liste « fichiers: » correspond.
- Code relu (`RhythmViewModel.kt`, `Scenes.kt`) : les fonctions appelées existent, aucune n'est en double, rien du paquet n'est défait. Le moteur ne reçoit que des commandes par sa file ; aucun code du thread audio n'est touché par le lot.
- Point creusé : la remise en place du morceau se sert de la même marque que la prise du Live. Tout arrêt, fin du morceau ou départ vers le Live l'efface avant que la prise pose la sienne : pas de prise bloquée trouvée.
- Gêne, connue du rapport : une prise au micro garde les anciennes places jusqu'à la partie suivante ; « Annuler » peut allumer « ⟳ Partie ».
- Détail, connu du rapport : un changement dans les 40 ms après une bascule, ou une file de commandes pleine, peut n'être rattrapé qu'à la partie suivante.
- Dépôt public : aucun fichier audio, lien symbolique ni secret trouvé ; noms de vendeurs cherchés par quelques motifs seulement, rien.

## Relecture d'avant l'absorption
relu alors sur 93388fe274d7497483f310cdf7596d72d0fcc7d0

## Relecture à la porte du paquet 50

- Fusion (93388fe274, avec a521e8e0d1) : refaite à blanc, un seul conflit, `PadLiveScreen.kt`. La version gardée est celle du lot ; le travail du paquet y est entier (une constante a seulement changé de place, sans doublon). Tous les autres fichiers sont identiques à la fusion automatique.
- Textes : JSON valides, aucune phrase perdue ni vidée, 91 zones distinctes dans `I18n.kt`, aucun marqueur de conflit. Toute phrase écrite en dur dans un `tr("…")` des fichiers Kotlin changés existe dans les langues.
- Code du lot (`RhythmViewModel.kt`, `Scenes.kt`) : la fusion ne le change pas, et aucune fonction disparue n'est encore appelée.
- Point creusé : la marque de position du morceau pouvait-elle annuler celle d'une prise du Live ? Non dans les chemins lus : l'arrêt, la fin du morceau et la sortie vers le Live l'effacent avant que la prise pose la sienne.
- Callback audio : les commits propres au lot ne touchent pas le moteur.
- Détail, déjà dit au rapport : une marque qui raterait son pas tomberait au double de ce pas ; file de commandes pleine ; retouche à moins de 40 ms d'un changement de partie.
- Détail : la différence avec le paquet contient aussi le code des lots posés dessous (48, 51, 55, 66, 68, 75, 80), non relu ligne à ligne ici.
- Depuis l'ancienne relecture : textes seulement, d'après les titres des commits (différence non rejouée). Les lignes « fichiers: » correspondent aux fichiers du lot.
- Aucun secret (recherche par motifs), fichier audio ni lien symbolique. Noms de chansons, de packs ou de vendeurs : rien vu dans le code lu, sans recherche dédiée.
- Lecture seule : aucun test joué.

## Relecture d'avant l'absorption
relu alors sur 43025f9c0ebf589042d595c14df7b5b9c3abf917

Relecteur neuf, en lecture seule : ni test ni Gradle lancé. « Échouerait sans la réparation » est jugé en comparant le code d'avant et d'après. Lu : le code du lot (`a03199e3c6~1..adbf076f12`), le moteur, puis les trois tests ajoutés, le rapport, les décisions et la fusion de l'intégration, sur `7edd26084`. Depuis cette lecture, seuls le rapport et les décisions ont changé, pour y porter les précisions demandées ci-dessous ; aucun code ni test. RVM = `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt`.

Deux relectures avaient précédé : sur `a4edfaea0` (1 grave : un geste enregistré allumait « ⟳ Partie ») et sur `96fa40c8a` (0 bloquant, 0 grave, deux gênes sur la place des voix). Le grave et les deux gênes sont réparés, chacun avec son test rouge puis vert.

## Par défaut
Les quinze défauts sont traités dans le code.
- 389, 452, 456, 457, 469, 471, 472 : tests sur l'effet attendu, honnêtes.
- 250, 141, 470 : complétés par les trois tests ajoutés (partie déplacée, instrument supprimé, partie allongée en jouant) ; tous échoueraient sans la réparation.
- 140, 262, 458 : les tests vérifient que la partie suivante est renvoyée, pas ce qu'on entend.
- 367 : la première piste (`removeFirstTrack`) n'a pas de test ; le code la traite.
- 368 : preuve faible dans `C18t78FantomeTest` (la boucle coupée après l'allongement peut renvoyer les places) ; `C18t78PartieAllongeeTest` et `C18t78PositionDuMorceauTest` couvrent mieux.
- Le test de courbe de 250 vérifie qu'une commande part, pas sa valeur.
- Le moteur est simulé ; l'accord avec `Engine.cpp` et `AudioTracks.cpp` repose sur la lecture.

## Constats
1. Gêne, d'avant le lot (RVM:4390-4402, `splitSongPart`) : « Couper ici » avant la tête de lecture : la seconde moitié recommence à son début.
2. Gêne, d'avant le lot (RVM:11432 et 11446, `endAloneAfterOnePass`) : une scène jouée une seule fois sans morceau, allongée en route, s'arrête à l'ancienne longueur.
3. Mineur, neuf (RVM:4007-4012) : hors morceau, mesure changée dans les 40 ms après une bascule : la scène peut repartir à la barre suivante.
4. Mineur, neuf (RVM:4292, `Engine.cpp:988`) : une remise en place qui manque son pas tombe au double de ce pas, avec l'ancienne place. Très improbable ; tout nouvel envoi l'annule.
5. Mineur, d'avant le lot, étendu aux courbes par 389 (RVM:3645-3656 et 4462) : un point posé dans les 40 ms après un changement de partie peut laisser l'écran sur l'ancienne.
6. Mineur, d'avant le lot (RVM:4263 et 4676) : file de commandes pleine : places ou suite incomplètes jusqu'au prochain envoi.
7. Mineur, neuf (`C18t78VoixUneFoisTest.kt:123`) : le libellé « one bar » accompagne une attente de 64 pas ; message d'échec trompeur, vérification juste.

Contrôlés sans défaut : boucle de renvoi, appel pendant une modification, ■, prise Live, prise micro, partie retirée, export, moteur absent, coût par retouche.

## Rapport et décisions
Conformes au code ; les constats 1 à 6 y sont. Précisions demandées et portées ensuite : la remise en place manquée, la file pleine, « Annuler » sur une courbe, les commits de tests, l'exception de ↶ et de la mesure. Non contrôlés : les totaux des grands passages et le caractère hérité des rouges. La fusion de l'intégration ne change ni l'appli, ni le modèle, ni le moteur.

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de ac8338773f à 43025f9c0e. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-78-rapport.md`).

Verdict d'alors : 0 bloquant, 0 grave

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave
