# P-41 : relecture finale

relu : 19adf5478ee61d2c00eb08db4bcbb4da3c6cc812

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

Verdict : 0 bloquant, 0 grave
