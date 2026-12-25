relu : 69008732a73673fd7811f47a066dda5d348483d9

# Relecture neuve du lot C18T-RVM

## Ce qui a été lu, et comment
Plusieurs passes, en lecture seule : aucun Gradle, aucun test lancé par le relecteur.
1. `a2810aa33c` (le découpage) : mon propre script, écrit sans regarder celui de l'auteur. L'ancienne classe a 886 fonctions : 472 gardent une façade d'une ligne, 402 privées partent entières, 12 restent. 874 déplacées, plus `makeStemBoardHost` : rien de perdu, corps identiques, à part les `::x` devenus `this::x` et le récepteur de `makeStemBoardHost`.
2. `0de589df89` (`@JvmName`), `docs/decisions/c18t-rvm.md` et le brouillon du rapport, chiffres comparés aux journaux.
3. `9ee7b38733` : depuis `0de589df89`, trois fichiers de textes seulement ; aucun code n'a changé depuis les mesures.
4. `69008732a7` : depuis `9ee7b38733`, seuls le rapport et cette relecture changent ; les six tests des lignes « chemin » existent, passent par du code déplacé et sont verts avant et après ; mes trois remarques sur ces lignes (un test qui ne visait pas du code déplacé, deux intitulés inexacts) sont reprises.

Vérifié aussi : paramètres des 472 façades passés dans l'ordre, aucune ne s'appelle elle-même ; champs, `init` et classes internes dans le même ordre ; pas d'homonyme gênant trouvé ; appels par réflexion ; règles R8 ; gardes qui lisent le code source.

## Mon erreur de première passe
J'avais noté `failedPlacing` « gardée » et la réflexion sans danger. C'était faux : passée de `private` à `internal`, elle change de nom une fois compilée, et deux tests de `C18t77LeftoversTest` l'appellent par ce nom. Ce sont les tests qui l'ont trouvé, pas moi. Le bon verdict sur `a2810aa33c` était 1 grave. `0de589df89` le corrige, sans toucher aux tests. J'ai ensuite repris tous les appels par nom : c'est la seule méthode de cette classe dans ce cas.

## Le rapport
- Les chiffres contrôlés concordent avec les journaux : 14 850 lignes devenues 3 531, 151 fichiers, 2 846 tests de l'appli avant et après, 7 rouges puis 9, les deux de plus étant ceux de `failedPlacing`.
- Mes cinq remarques sur le brouillon sont prises en compte.
- 520 noms demandés, 515 avec un résultat : quatre outils sans test, et `ShuffledOrderTest`, vide sans son option. Rien ne manque.
- Self-test : 401 verts, 0 rouge, 168 sautés, joué sur `d4a53cff73` ; le code est le même à `69008732a7`.

## Restes (mineurs)
- Des titres de section sont restés dans `RhythmViewModel.kt` au-dessus de façades.
- Quatre champs s'écrivent maintenant depuis tout le module : `liveDriveDb`, `liveDriveLevel`, `guideSyncs`, `lastTakeReport`.
- Une pile d'appels montre `Rvm…Kt.nomBody` au lieu de `RhythmViewModel.nom`.

## Pas vérifié
- L'APK release (R8), le téléphone, le coût d'un appel de plus par façade.
- Les 565 tests de l'appli et les 168 entrées du self-test sautés : ils ne prouvent rien ici.
- Les 515 classes n'ont pas été rejouées en entier après `0de589df89` ; seules les classes visées l'ont été, vertes.
- Je n'ai pas contrôlé que la liste couvre toutes les classes qui utilisent `RhythmViewModel`, ni que le tableau des 17 lots donne à chacun les bonnes fonctions.
- Je n'ai pas vu de trace des fautes plantées par l'auteur dans son contrôle, ni des 10 tests de `test_verifie_fiches.py`.
- La garde transverse sort en erreur pour sa partie « langues » (rouge hérité) ; ses 48 classes sont vertes.

Verdict : 0 bloquant, 0 grave
