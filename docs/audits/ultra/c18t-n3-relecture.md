# C18T-N3 : relecture neuve
relu : 5fb6b2d58a6d65f89b92410c9909b1ff6eafa507

## Méthode
Lecture seule : les changements du lot, leurs appelants, les six tests neufs, les 14 traductions, le rapport et ses journaux. Rien compilé, aucun test rejoué. Rien essayé sur un téléphone, ni écouté avec TalkBack.

## Phrases d'acceptation
1. V1-126, « Décompte » : tenue à la lecture, aux deux endroits. À 200 %, le mot est sous le chiffre.
2. Téléchargement raté : tenue à la lecture pour Suivant, Retour, choix d'un style, fermeture et réouverture. « Pas téléchargé » suit la même règle ; un nouvel échec se redit. Réserve : constat 2.
3. TalkBack : la croix et la loupe sont tenues. En taille de texte normale il n'y a pas de loupe, mais un bouton « Chercher un style ». Pour l'annonce des messages, le réglage est posé mais son effet n'est pas prouvé : constat 1.
4. Sons hors de la liste : tenue. La phrase est dite une fois. Le code neuf ne supprime aucun fichier son. Un son écrit depuis moins d'une heure est écarté, donc pas de fausse alerte pendant qu'on garde un son.
5. Chanson sur le Drop : non pris, et la raison tient. `Remix.kt:39` ne garde qu'un nombre, 0 dans les deux cas ; `Arrangement.kt:66` ne peut pas les distinguer, et `aSongPlacedAtTheStartStaysThere` impose que le premier reste à 0. Il faut un champ de plus dans le projet. Le défaut reste donc présent.
6. « Fill à la fin » : tenue dans les cas courants, y compris après enregistrement et réouverture (`Scenes.kt:154` garde le départ du fill). Cas rares : constats 3 et 4.
7. V1-181 : tenue pour « … est dans ta bibliothèque ». Les guillemets doublés restent possibles ailleurs, le rapport le dit.
8. V1-228, déjà fait : d'accord pour la barre de lecture. `PlayStrip.kt:108` borne la mesure au total, et `barNow` (`RhythmViewModel.kt:3740`) la ramène déjà dans la boucle. Les horloges en minutes de la frise et de l'arrangement ne comptent que dans le morceau. Le texte d'origine de V1-228 n'est pas dans la branche : je n'ai pas pu vérifier qu'il visait bien cette barre.

## Fichiers et secrets
Les fichiers du lot sont tous dans sa liste ; les autres viennent de la fusion de l'intégration. Aucun secret, aucun audio, aucun nom de vendeur trouvé, à la lecture et par recherche. Rien d'autre n'est modifié dans le dossier de travail.

## Vérifications du rapport
- 641 tests distincts de l'appli, 0 rouge : retrouvé dans les listes de résultats.
- Modèle : 2035 tests, 1 rouge, 1 sauté : retrouvé. Les 10 clés inutiles ne viennent pas du lot.
- Garde transverse : 48 classes, 757 tests, partie langues rouge sur ce même test : retrouvé.
- Self-test : 401 verts, 0 rouge, 168 sautés : retrouvé.
- Commits rouges puis verts : présents, dans l'ordre annoncé. Les rouges n'ont pas été rejoués.
- Bases 83961e208 et 3dff0069 : bien dans la branche.

## Constats
1. Moyen, à vérifier sur téléphone. `WizardScreen.kt:378` et `:403` : l'annonce est posée sur un texte qui n'existe pas avant le message. Scénario : TalkBack allumé, un téléchargement rate, le bandeau apparaît ; TalkBack peut ne rien dire, car ce réglage annonce surtout un texte déjà là qui change. Le test vérifie le réglage, pas l'annonce. Remède possible : garder la zone toujours présente, vide sans message.
2. Mineur. `SoundLibraryViewModel.kt`, `turnPage` : un téléchargement rate, je fais Suivant puis Retour : le message n'est plus sur la page où il a raté. Le test le demande ainsi ; le rapport ne le dit pas clairement.
3. Mineur. `PartIntents.kt`, `endsOnFill` : « Drop 1 » suivi du seul fill resté de « Drop 2 » (le reste de « Drop 2 » retiré) : « Fill à la fin » est grisé à tort, car les numéros sont ignorés.
4. Mineur. Même fonction : le départ de la 303 sert de repère. `withScene` (`Scenes.kt:551`) l'efface si je fais jouer une autre 303 à la partie du fill : le fill n'est plus reconnu, l'appli en propose un second.
5. Mineur. `MySoundLibrary.kt`, `troubleRead` : à la fermeture de la bibliothèque, un petit fichier est lu et écrit sur le fil de l'écran. Et si je ferme juste quand la phrase arrive, elle compte comme lue et ne revient pas.
6. Mineur. `WizardScreen.kt:252` : TalkBack dit « Chercher un style, ouvert » : compréhensible, mais mal accordé avec « la recherche ».

Verdict : 0 bloquant, 0 grave
