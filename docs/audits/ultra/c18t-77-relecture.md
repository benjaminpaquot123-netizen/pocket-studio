relu : d6320a8208200a43ed92f71fd9b730b63daf03b0

# Relecture neuve : lot C18T-77

Deux relecteurs neufs : le lot à aec452f63, puis la fusion de C18T-n2 (f9f3fa513) et le rapport à 1ab6dba75.

Lecture seule par un relecteur neuf : aucun test lancé, aucun fichier modifié. « Tenu » veut dire : tenu à la lecture du code, pas constaté sur un téléphone.

## Par point
- Tenus : C18-rythme-322, 339, 383, 168, 272, 336, 416, 431, et les restes 10 à 15.
- C18-rythme-455 : tenu pour l'Acide et la grille de Notes ; la même famille reste fausse sur les pads à boucle propre (réserve 1).

## Réserves (toutes mineures)
1. Défaut d'avant le lot, rapport incomplet : il citait un seul endroit (`RhythmScreen.kt` 816 à 821), il y en a deux (aussi 1059, lu en 2149). Rectifié dans le rapport après cette lecture.
2. Neuf : transport arrêté, ■ du contrôleur ou l'arrêt de l'horloge externe coupe aussi les pads du Live qui bouclent seuls, comme le ■ de l'appli, sans afficher « Arrêt » (`AutoKnobsVm.kt` 332). Ajouté au rapport et aux décisions.
3. Neuf : vrai instrument pas encore chargé, la carte de réglages reste sur la page mais « Régler le son » a déjà quitté le menu (`TrackBar.kt` 425 à 427). Ajouté au rapport.
4. Neuf, cas étroit, non reproduit : deux refus identiques très rapprochés pourraient n'être dits qu'une fois (`SoundNotRead`). Ajouté au rapport.
5. Méthode : `PlaybackService.kt`, `LivePadsFullScreen.kt` et les restes 10 à 15 ne sont pas dans le fichier de la fiche. Le lot répond qu'ils viennent du message d'ouverture du chef ; ajouté au rapport.

## Tests
- 322 monte la page Remix, pas l'appli entière. 455 : départ de la piste posé à la main. 168 : écoute posée à la main. Reste 11 : refus provoqué à la main.
- 339 : aucun cas « vrai instrument chargé » ni « en cours de chargement ». Ajouté au rapport.

## Pas vérifié
Les tests et leurs chiffres n'ont pas été rejoués ; aucune capture regardée ; rien sur un téléphone, un appareil MIDI ou le vrai moteur ; un tuto qui demande les réglages du synthé sur une piste 808 ou à sample ; une double annonce possible de `SoundNotRead` sur une autre page.

Après cette première lecture : seuls le rapport et les décisions ont changé (`docs/`), aucun code.

## Fusion de C18T-n2 (f9f3fa513), second relecteur
- Propre : l'arbre est exactement celui de l'essai à blanc, aucune retouche à la main, rien de perdu d'un côté ni de l'autre.
- Cinq fichiers d'appli et du modèle entrent (lots 11 et 15), aucun commun avec ce lot ; `Challenge.kt` et la couleur du basson vont bien ensemble.
- Moyen, levé : `:project-model:test` en entier manquait après la fusion. Joué ensuite par le lot : 2 116 tests, un seul rouge, l'hérité.
- Mineurs : deux précisions du rapport, ajoutées ; `livePageColors` et `SPARE_COLORS` (`LivePadsFullScreen.kt` 942 et 955) n'ont plus d'appelant depuis le lot 15, à retirer plus tard.
- Pas vérifié : le fond des lots 11 et 15, le rendu à l'écran.

Après cette seconde lecture : seul le rapport a changé, aucun code.

## Retour du 2026-12-24 (6f3fe263 à b0a8da54), troisième relecteur, neuf
- Cause exacte ; changer les trois tests est légitime (demandé mot pour mot par 416), aucun défaut de l'appli masqué ; tests pas affaiblis ; comptes de touchers justes ; aucun fichier de l'appli touché.
- Mineurs : le retrait antérieur `53ad2823aa` était tu, le titre et la ligne « fichiers: » incomplets, le dossier « Mélodies » de la première piste fixé en dur par aucun test. Tous dits depuis dans le rapport.
- Pas vérifié : les tests n'ont pas été rejoués par le relecteur.

Après cette troisième lecture : seuls le rapport et les décisions ont changé, aucun code ni test.

## Fusion de C18T-57A (00cd644ba), quatrième relecteur, neuf
- Fusion exacte, rien de perdu ; dans `RemixScreen.kt`, les deux corrections vont ensemble dans les ordres suivis ; `cutClosed()` appelé deux fois est sans danger.
- Mineur, déjà là avant la fusion, non rejoué : la même chanson redécoupée après « Accueil » et un retour par un autre onglet (l. 357, 369-370). Dit dans le rapport.
- Mineur, théorique : une chanson demandée absente de la liste à l'ouverture laisserait l'ancien plateau jusqu'à la prochaine ouverture (l. 357, 362).

Après cette quatrième lecture : seul le rapport a changé, aucun code ni test.

Verdict : 0 bloquant, 0 grave
