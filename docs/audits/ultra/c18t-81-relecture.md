# Relecture neuve : lot C18T-81

relu : 195ec0d6f49ce9f7c363ebcb1f26529365e99bb2

## Relecture à la porte du paquet 50

Tête lue : 195ec0d6f4, contre a63c85360b. Lecture seule : aucun test joué.

- Fusions : les cinq (paquet, 60, 62, 68, 69) refaites avec `git merge-tree`. Un seul conflit, `PadLiveScreen.kt` : les deux déclarations interverties, `padWithRoom` et `SOUNDS_LAND_MS`, sont là une seule fois chacune, sans autre changement. Tout le reste est exactement la fusion propre des deux parents.
- Textes : aucune phrase perdue ni changée, aucune clé en double. 3184 JSON valides. `I18n.kt` identique au paquet, 91 zones une fois chacune. Aucun marqueur de conflit. La clé neuve du lot est remplie dans les 14 langues.
- Code du lot : `RhythmViewModel.kt` et `WavExporter.kt` n'ont pas bougé depuis l'ancienne relecture. Tous les commits du paquet sur `RhythmViewModel.kt` (lots 02, 07, 13, 20) étaient déjà dans la branche ; aucune fusion n'y a rien défait. Les fonctions appelées que j'ai cherchées existent. Moteur et callback audio non touchés par le lot.
- Points suivis à la lecture, sans défaut grave : copies d'un export annulé (seules les siennes partent), note d'attente d'une prise sur téléphone plein, son en route vers une piste supprimée, gain du direct après un changement de cible, refus sur piste gelée.
- Depuis « relu » (0ed846ee68) : seul le fichier de relecture a été ajouté, hors fusions. « fichiers: » correspond aux commits du lot. Les tests annoncés ont été joués sur `9ef701a7`, avant ces fusions : à rejouer sur la tête du paquet.
- Gêne, déjà écrite au rapport : près du plafond de mémoire, un gros instrument choisi pendant un export est refusé avec un avis, et n'est pas rechargé tout seul à la fin.
- Gêne, déjà écrite, d'avant le lot : un instrument encore en chargement au départ de l'export, puis changé, sort avec le son de secours, sans avis.
- Dépôt public : ni secret, ni audio, ni nom à cacher (noms inventés dans les tests), ni lien symbolique.

## Relecture d'avant l'absorption
relu alors sur 0ed846ee686777abb286a1b7ae13bd7d87133925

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

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave
