# P-41 : relecture finale

relu : 3a3f8b038f4213346492009c86ac1c7f5980ebdf

Lecteur neuf, lecture seule : aucun test ni compilation lancés ; les tests sont jugés à la lecture.

## Vérifié

- La fiche P-41 (19 défauts), les décisions, le brouillon du rapport, le code propre au lot et ses appelants.
- S-07-5 : `savedWithTake` a deux appelants (copie et .zip). La phrase est dite dans les deux cas, et pas quand la pièce arrive à temps.
- S-10-2, S-10-4 : l'état final remplace toujours `Cancelling` ; `progress()` ne l'écrase pas.
- S-81-5 : l'attente de la fin d'export rend la mémoire, sans boucle ni fermeture pendant le rendu.
- S-82-4 : la limite « redit une fois à la réouverture » est vraie ; le panneau affiche toujours le refus quand on choisit la banque à la main.
- S-21-5 : « gardé » et « Remplacer » attendent l'écriture. « Son renommé » se dit tout de suite, hors de la phrase d'acceptation.
- S-n3-6, S-88-2, N-87-2 : comptes et noms cohérents ; une liste illisible n'est pas prise pour une liste vide.
- S-40-3, S-n8-6 : une touche déjà tenue se termine bien ; aucun réglage en double ni perdu.
- S-82-3, S-89-4, N-1-75-1 : clé de glisse et appelants corrects.
- Textes : les 4 phrases neuves sont dans les 14 catalogues, avec leurs variables.
- Tests P41* : ils visent leurs phrases et ont des témoins. `KeptSoundTest` n'est changé que pour attendre l'écriture.
- Règles : aucun nom de modèle dans les commits propres au lot ; ni audio, ni nom de pack réel, ni secret vus.
- Le rapport dit vrai ; les causes des trois points non pris sont là où il le dit. Non vérifiée : la mesure « 102 dp sur 114 » de S-44-3, qui demande un rendu.

## Constat

1. Mineur (traçabilité) : le commit `23b6c9c8a9` touche `I18n.kt` et des catalogues vides, hors de la liste de la fiche ; copie exacte de `e4b9d2364b` (`eq/p-zones`). Le brouillon n'en parlait pas. (Suite donnée par l'équipe : la ligne est dans le rapport.)

## Relais du paquet 56 (relecture neuve de la fusion)

Deux sous-agents neufs, en lecture seule. Le premier a relu la fusion 3a3f8b038f (`eq/paquet-56` dans ce lot) : les quatre textes de P-41 et les deux de P-42 sont dans les 14 langues ; `GenerateViewModel.kt` garde l'annulation du lot et l'absence de lecture automatique en arrière-plan du paquet. Le second a relu le rapport, écrit après la première relecture : tests cités, fichiers et sha exacts, aucun « corrigé » démenti par le code. Mineurs : S-77-1, dit « non pris », est fait depuis par P-34 (d794fde6a5) ; les catalogues vides p_42 à p_68 sont dits « hors de la liste » dans le rapport. Compilation et tests : non joués par les relecteurs.

Verdict : 0 bloquant, 0 grave
