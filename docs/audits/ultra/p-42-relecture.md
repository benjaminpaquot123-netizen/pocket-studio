# Relecture neuve du lot P-42

relu : d9c536c52da5ab28b71f62b8a443334f84b4fea2

## Ce qui a été lu

- Premier passage : tout le code de production, les tests P42 et les textes `p_42.json` de `c401ae05e..71e0749ecd`, les appelants qui préparent ou posent un son, les dossiers de `rouges-constates/`, les brouillons du rapport et des décisions.
- Second passage, même relecteur : `71e0749ecd..d20c8d897c` (tests retouchés, rapport, décisions ; aucun code de production changé).
- Derniers passages, même relecteur : `d20c8d897c..639241e5f9`, puis `639241e5f9..d9c536c52d` (documents et preuves seulement).
- Par lecture seulement : aucun test lancé par le relecteur. Le cherry-pick eab4e8029f n'est pas relu.

## Constats

### Bloquant

Aucun.

### Grave

Aucun.

### Moyen

1. **S-72-2 : le ménage des sons abandonnés vient à la fin du chargement d'un autre kit** (`RvmPutKit.kt:36`), et ne vient pas si celui-ci échoue aussi. Le code voulu est hors fiche ; le rapport disait trop, il est corrigé (Limites). Le défaut reste donc **réparé en partie**.

### Mineur

2. Le test des langues du « Rumble » acceptait le « 8 » de « 808 » : **réglé**, test resserré.
3. `vert.xml` des roulements venait d'un code qui portait déjà la réparation suivante : **réglé**, rejoué avec `SongTimeline.kt` de b92fe2a08f.
4. S-70-3 était présenté plus large que son rouge : **réglé** dans le rapport.
5. L'attente de dix minutes repart à chaque son neuf : **dit** dans les Limites.
6. **Reste ouvert, sans effet aujourd'hui.** `DrumArrangement.kt` raccourcit, dans la mesure du roulement, tout coup étalé qui en couvre un autre, même loin du roulement. Aucun style actuel n'en pose un (`StyleRecipes.kt:64` et `:98`). Le témoin `P42FillTest#control_aSpreadHitAwayFromTheRollKeepsItsLength` nettoie la chanson avant le roulement, alors que `StarterWizard.kt` la nettoie après : il ne garde pas ce cas. À reprendre si un style met un jour un coup sous un triolet avant un roulement.
7. `vert-model.xml` de b8b032e297 avait tourné avant son commit : **réglé**, rejoué (8 tests, 0 rouge).
8. Le rapport disait que 8261393c97 ne met à jour qu'un ancien test, il en touche trois : **réglé**.

## Rouges constatés

rouge constaté : b92fe2a08f092d76cdfeb0d5d96029054b707d43 : rejoué sur dc9ad4e34b8b6460ff0830546184c36d1620c105 : 5 tests de P42FillTest rouges, dont « pad 9, bar 31 expected:<[1, 8, 13]> but was:<[0, 5, 12]> »
rouge constaté : b8b032e2975a6854c2a7abaf05f1133aebfd9cd4 : rejoué sur b92fe2a08f092d76cdfeb0d5d96029054b707d43 : la mélodie d'une partie recoupée reprend au début, « expected:<[2, 0, 1, 2, 0, 1, 2]> but was:<[2, 0, 1, 2, 0, 2, 0]> »
rouge constaté : ac7126a1381666ad044caf02ce8cf5c07b8e4445 : rejoué sur d63e5f6bcb44396a48fee894ad4ffc13a2f80bd3 : le bouton coréen dit « 곡을 .zip으로 저장 »
rouge constaté : dd11afda94cb920e7a7bbafd80dc035506513d41 : rejoué sur ac7126a1381666ad044caf02ce8cf5c07b8e4445 : 3 tests de P42SonAbandonneTest rouges, « still in memory »
rouge constaté : 662ac655419b0ae59fecf2e04f133ac905a6fddc : rejoué sur dd11afda94cb920e7a7bbafd80dc035506513d41 : 3 tests de P42RumbleKitTest rouges, le message s'arrête à « Fait : kit House sur les 16 pads »

Le commit 8261393c97 (« vert: the Korean .zip button's older test… ») ne change que des tests : c'est l'ancien test T17-152, rouge dans la suite entière à 71e0749ecd parce qu'il demandait l'ancien mot. Pas de preuve à part.

## Contrôles de fin

- Self-test : vert sur d20c8d897c (401 verts, 0 rouge, 0 en quarantaine, 168 sautés). Les deux commits d'après ne changent que des documents et des preuves ; il n'a pas été rejoué dessus.
- Juge du chantier : trois écarts de plus que la base, dans des titres de commits déjà poussés (2de861d021, dc9ad4e34b, 8261393c97) ; détail au rapport, « Ce qui n'est pas vert ».

Verdict : 0 bloquant, 0 grave
