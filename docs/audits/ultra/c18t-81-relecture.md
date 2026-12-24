relu : 0ed846ee686777abb286a1b7ae13bd7d87133925

# Relecture neuve du lot C18T-81

Relecteur neuf, en lecture seule : ni test ni Gradle lancé. « Échouerait sans la réparation » est jugé en lisant le code. Lu sur `fefa4d9f7` : la fiche, tout le diff de `RhythmViewModel.kt` (RVM) et de `WavExporter.kt` avec des tranches autour, les 11 classes de test, les 14 `c18t_81.json`, les décisions, le rapport, et la fusion `55c01105` (textes seulement). Depuis cette lecture, seuls le rapport et les décisions ont changé, pour y porter les constats ci-dessous ; aucun code ni test.

Une première relecture avait précédé, sur `dab2f9f0` (0 bloquant, 0 grave, 9 constats) : trois sont réparés dans `9ef701a7`, les autres sont au rapport.

## Par défaut
Les quinze défauts sont traités dans le code.
- 220, 221, 466, 42, 46, 49, 284, 468, 223, 464, 84 : réparés ; leurs tests échoueraient sans la réparation.
- 465 : réparé dans le cas principal ; restent deux cas limites (constats 1 et 2).
- 226 : réparé pour les pistes audio et le clavier ; reste un cas limite (constat 4).
- 298 : la garde est sur toutes les portes trouvées ; le test « toutes les portes » n'a jamais été vu rouge, le rapport le dit.
- 216 : déjà fait avant le lot, annoncé comme tel.

## Constats
1. Gêne, d'avant le lot, bord de 465 (RVM:3572) : un instrument encore en chargement au départ de l'export, changé pendant l'attente, est fermé à son arrivée ; le fichier sort avec le synthé de secours, sans avis.
2. Gêne, neuf (RVM:3602, 3552-3558, 2345-2349) : l'ancien instrument compte dans le plafond de 200 Mo jusqu'à la fin de l'export ; près du plafond, le nouveau est refusé avec un avis, et `afterRender` ne relance pas son chargement.
3. Mineur, neuf (`AppRoot.kt:5500-5503`, hors des fichiers du lot) : un instrument non installé choisi pour une piste gelée est refusé, mais son téléchargement part.
4. Mineur, reste de 226 (RVM:1266-1283 et 3262) : première piste supprimée, son demandé pour elle, piste ajoutée avant son arrivée : la piste neuve reprend le numéro 0 et reçoit le son.

Contrôlés sans défaut : export réussi jamais effacé, seules les copies de cet export sont retirées ; fermeture de l'écran ; première piste cachée qui renaît ; favoris synthé et Plaits sur piste gelée ; annulations de coroutine ; aucun verrou ni travail lourd ajouté sur le fil de l'interface ; langues ; liste des fichiers.

## Rapport et décisions
Conformes au code lu. L'effet du constat 2 manquait aux décisions : il y a été porté ensuite. Non contrôlés : l'exécution des tests et les totaux annoncés, un vrai téléphone, le reste de RVM.

Verdict : 0 bloquant, 0 grave
