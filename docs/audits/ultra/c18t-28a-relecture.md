relu : 3637a5cacc11d3ab5ce9127c570a691419f01131

Troisième relecture neuve du lot C18T-28A : le diff `a4d0616e4..18858f6c5`, `NativeStems.kt` en entier, ses appelants dans `app/src/main`, et l'ancien `NativeStems.kt` (`f0189ba3d`) pour comparer. Sondes hors dépôt, sur le vrai `NativeStems.kt` avec un faux moteur. Aucun Gradle lancé, rien essayé sur un téléphone. Ce qui vient d'une relecture d'avant est dit à chaque fois.

Complément du 2026-12-24 : le diff `18858f6c5..3637a5cac` (trois fusions et deux commits de rapport). Aucun fichier de `app/`, `engine/` ni `project-model/` n'y change : les constats sur le code, faits à 18858f6c5, valent pour cette tête sans nouvelle lecture du code.

## Vérifié
- **Fusions** `c7995789d` (intégration, paquet 51), `d1f9822a2` (N1) et `24b608c27` (33) : chacune est identique, fichier pour fichier, à la fusion automatique de ses deux parents, sans conflit. Rien de perdu, rien d'ajouté. N1 et 33 n'apportent que des textes ; le paquet 51, des scripts de CI et de banc, des textes et une ligne de `CLAUDE.md`.
- **Rapport comparé aux résultats** : 1962 tests de `project-model`, un seul rouge, `I18nCatalogTest#noTranslationIsLeftUnused` ; 88 tests de l'appli, 0 rouge, dont 13 `C18t28a*`, passés après la fusion du paquet 51 ; écoute en direct 37 « ok » ; self-test 401 verts, 0 rouge, 168 sautés ; 846, 518 et 757 tests, bien d'avant la réparation « un seul calage », comme le rapport le dit. Tout concorde.
- **Self-test** : passé sur `c7995789d`. Hors `docs/`, le contenu testé est le même que celui de la tête ; seuls quatre textes ont changé depuis.
- Ligne « fichiers: » : elle correspond au diff avec l'intégration, plus `c18t-28a-relecture.md`, pas encore dans la branche.
- Pas revérifié : les 502 tests du moteur (aucune trace regardée) et que le rouge `I18nCatalogTest` est hérité (repris de la fiche).
- Grave de la deuxième relecture (plusieurs calages ensemble) : **corrigé**, constaté par sonde à 18858f6c5, code inchangé depuis. Avec `NativeStems.kt` de `a4d0616e4`, le test compte 4 calages en même temps ; avec celui de la tête, 1, et aucune des 4 copies n'est perdue. Le verrou `stretching` est commun à toute l'appli : deux chansons différentes passent aussi l'une après l'autre.
- Écran : `stretched` n'a que deux appelants, `stretchStems` (`RhythmViewModel.kt:7013`) et `ExportHold.take` (vers 6967), tous deux sur `Dispatchers.Default`. `close`, `extract` et `peaks` ne prennent pas le verrou commun. Aucun chemin trouvé où l'écran attend un calage (`letGo`, `clearRemix`, `pushRemix`, `onCleared`).
- Blocage mutuel : aucun trouvé. L'ordre est toujours `stretching`, puis `lock`, tenu un instant ; `close` ne prend que `lock` ; la mémoire est rendue hors de `lock`.
- Fuite, double libération : aucune trouvée à la lecture. La chanson est rendue une seule fois, par `close` ou par le dernier calcul fini. Un calage qui attendait une chanson fermée est refusé (`check`), et les deux appelants rattrapent ce refus.
- Attente d'un export ou d'une nouvelle chanson : pas plus longue qu'avant le lot. Même chanson : les calages passaient déjà un par un. Autre chanson ou autre projet : avant, l'écran restait figé jusqu'à la fin du calage en cours, et la suite ne commençait qu'après ; maintenant l'écran répond et seul le nouveau calage attend.
- Les deux nouveaux tests prouvent la réparation : rouges tous les deux avec le code de `a4d0616e4`. Si on met le verrou commun à l'intérieur de `use`, le second devient rouge : il garde bien l'ordre des deux verrous.
- Stabilité : 24 lancements en même temps, 24 verts. Les pauses fixes (500 et 300 ms) peuvent, sur une machine très lente, laisser passer un défaut, mais pas créer un faux rouge ; seules les attentes de 10 s le pourraient, sur une machine presque arrêtée.
- Points 2, 3 et 4 de la deuxième relecture : repris dans le rapport. Point 2 : `stretchFor` gardé vers 7105, avec la raison. Point 3 : les lignes à 45 % après « Couper », à vérifier par 28B. Point 4 : `importNotes`, dit déjà là avant le lot. Les lignes citées sont les bonnes.
- Repris des relectures d'avant, non rejoué : moteur (76, 193, 211, N1), « Couper », 203, AIL-44.

## Constats
1. **mineur**, dû au lot (141), nouveau. `RhythmViewModel.kt`, `pushRemix` puis `loadStems` (vers 7120-7190). Scénario : je change de chanson pendant le calage de la première. Avant, la nouvelle n'était lue qu'une fois le calage fini, l'écran figé ; maintenant elle est lue pendant qu'il finit, donc les deux sont en mémoire ensemble. C'est bien moins que plusieurs calages, et le prix d'un écran qui répond. Preuve : lecture ; mémoire non mesurée. Écrit dans le rapport.
2. **mineur**, déjà là. `NativeStems.kt:53` : si je change plusieurs fois le tempo pendant un calage, ceux qui attendent leur tour pour un tempo abandonné sont faits quand même, l'un après l'autre, avant ou après le bon. La deuxième relecture proposait de les sauter. Le rapport le dit maintenant (« commencé ou en attente »). Preuve : le test compte les 4 copies faites ; même ordre un par un avant le lot.
3. Levé : le chiffre 518 est maintenant daté d'avant la réparation dans le rapport, et un passage neuf (88 tests) est ajouté.
4. **mineur**, dû au lot (deuxième relecture, constat 3), encore vrai. `StemEdits.kt:116` : après « Couper » sur une chanson trop loin, les lignes des pistes s'arrêtent à 45 % du morceau. Ligne inchangée, vérifié par lecture ; sonde non rejouée. Écrit dans le rapport, pour 28B.
5. **mineur**, déjà là (deuxième relecture, constat 4), encore vrai. `SongImportSheet.kt`, `importNotes` : annonce qu'une chanson trop loin « suivra ton tempo ». Vérifié par lecture. Écrit dans le rapport.
6. **mineur**, déjà là (première relecture, constats 2 à 4 ; deuxième, 5 à 7). `StemPlayer.cpp`, `retime` et `install` : entrée décalée si le tempo change pendant le décompte sans suivi du tempo, si une copie arrive dans la même case que ce changement, ou avec du swing sur une case impaire. Fichier non touché depuis ; non rejoué. Écrit dans le rapport.

Le moyen de la deuxième relecture (constat 2, demande à 28B pour la ligne 7105) est levé : le texte du rapport est corrigé.

Aucun défaut neuf sur cette tête.

Verdict : 0 bloquant, 0 grave
