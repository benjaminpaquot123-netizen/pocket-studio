relu : aec452f63ede9994084b6b93ec2167a4502314b9

# Relecture neuve : lot C18T-77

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

Après cette lecture : seuls le rapport et les décisions ont changé (`docs/`), aucun code.

Verdict : 0 bloquant, 0 grave
