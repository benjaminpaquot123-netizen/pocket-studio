relu : 7f6a389c535d19542bee6c3a16a77be7a786d0f3
# Relecture neuve du lot C18T-BASE2

## Ce qui a été lu, et comment
Lecture seule. Aucune compilation, aucun test lancé par les relectures. Il y en a eu deux.

**Première lecture** (à `0d4b43f79086b0a618c6c17267b57fa56f3f9efe`) : elle a lu les fusions.
- Les trois fusions `eafe44c2ae`, `091dbe4cc3`, `0d4b43f790`, refaites à blanc pour voir ce qui a été écrit à la main.
- Pour chaque tête, les lignes ajoutées ou retirées par ses commits, comparées par script au résultat de la fusion.
- Les différences de code des fichiers sensibles : Scenes, Project, PartIntents, LiveCells, PadLiveScreen, PadLivePages,
  PlayedTake, StemBoardRouter, SongImportSheet, et leurs appels.
- Les 14 catalogues `c18t_76.json`, les anciens tests modifiés, les marques de conflit, les liens symboliques.
- Les affirmations du rapport `docs/audits/ultra/c18t-base2-rapport.md`, sauf les résultats, alors en attente.

**Seconde lecture** (à `7f6a389c53`) : elle n'a pas refait la lecture des fusions. Elle a contrôlé :
- que seul le rapport du lot a changé depuis `0d4b43f790` (un fichier, 53 lignes) ;
- la section « Résultats » contre les résultats XML et les journaux des tests, recomptés par script ;
- les quatre rouges de `C18tN4ImportTempoTest` : origine, messages, cause, part du conflit de `SongImportSheet.kt` ;
- la phrase sur `PadLiveScreen.kt` ;
- si les textes cités par les rouges « annoncés par la fiche » viennent des têtes fusionnées.

## Ce qui est bon
Les fusions (première lecture) :
- Fusion 1 : aucun conflit. Fusions 2 et 3 : exactement les conflits annoncés.
- Fusions 1 et 2 : aucune ligne d'une tête n'est perdue.
- Fusion 3 : seule manque la variante de `madeFor` de l'autre côté (trois lignes). C'est le choix annoncé ; ses tests sont gardés.
- `Scenes.kt` (`withBeatsPerBar`, 605-685) garde les deux côtés : la mémoire des boucles allongées et celle des versions du
  morceau. Le nouveau champ `grown` est suivi quand on déplace, copie ou nettoie.
- `PadLiveScreen.kt` : `padWithRoom` (589) et `SOUNDS_LAND_MS` (592) déclarés une fois ; `KeptTakeUndo` branché (265-266).
- `LiveCells.kt` : les fusions n'y ont pas touché ; la version de la base, plus récente que celle de N12, est restée.
- `C18tN4ImportTempoTest.kt` : les tests des deux côtés sont là.
- RhythmViewModel : aucune des trois têtes n'y apporte de changement, donc rien à reporter dans les `Rvm*.kt`.
- Catalogues : valides, 9 clés chacun, les mêmes partout, aucun texte vide ni doublon.
- Aucun fichier supprimé, aucune marque de conflit, aucun lien symbolique, aucune déclaration en double trouvée.
- Anciens tests : les changements viennent tous des têtes, avec leur raison ; aucun n'est affaibli par une fusion.

Les résultats (seconde lecture) :
- Appli : 368 classes, 2 468 tests, 8 rouges, 413 sautés ; les noms des huit rouges sont ceux du rapport.
- `:project-model:test` : 2 415 tests, 1 rouge (`noTranslationIsLeftUnused`), 1 sauté, d'après le journal.
- Garde transverse : 48 classes, 757 tests, 0 rouge ; sortie en erreur pour la partie « langues » ; le seul rouge y est
  `noTranslationIsLeftUnused`.
- Self-test : vert, 401 verts, 0 rouge, 168 sautés.
- Fichiers par fusion : 20, 23 et 45, comme annoncé. Les trois fusions ont été poussées l'une après l'autre (journal git).
- `PadLiveScreen.kt` : la phrase est corrigée. L'ordre est bien celui de la tête 77 (557 puis 560 chez elle, 589 puis 592
  dans le résultat), inverse de celui du départ (585 puis 588).

Les quatre rouges de `C18tN4ImportTempoTest` : **tests dépassés, pas un défaut de la fusion.**
- Trois étaient dans le fichier au départ ; `theBricksOfALongSongTooFarAreCountedWhole` est le seul ajouté, par N10 (`78b22360aa`).
- Le fichier fusionné, joué sur le départ `60fdc71490` sans fusion : 10 tests, les quatre mêmes rouges, messages identiques.
- Cause confirmée dans le code : `d91feb602f` est dans le départ, pas dans N10. `remixSteps` y passe par
  `heardStretchFor` ; `withRemixPlaced` et `withSongSections` s'en servent. La partie créée dure donc ce qu'on entend :
  2:00 pour 2:00, et 667 mesures (16:40) là où le test en attend 292.
- La phrase affichée, « Ton morceau va s'allonger pour durer autant que la chanson », est donc devenue vraie.
- Le conflit de `madeFor` n'y est pour rien : `SongImportSheet.kt` est identique au fichier du départ. Deux des tests ne
  passent pas par les lignes en conflit, un troisième échoue avant d'appeler `importNotes`, et pour le quatrième l'autre
  variante passe aussi par `remixSteps` (`withSongSections`), donc trouverait aussi la chanson entière.

## Constats
Aucun bloquant, aucun grave, aucune gêne pour l'utilisateur. Trois détails :
- **`CountWordsTest#everyCountHasItsFormsInEveryLanguage` : le rouge est annoncé, mais la fusion l'allonge.** Le rapport ne
  le dit pas. Deux des six phrases citées arrivent avec N10 (`c9e0a1db20`) et n'existent pas au départ : « Il manque %d pads
  dans ta prise… » (`ProjectOpening.kt:221`) et « %d anciennes prises manquent… » (`ProjectOpening.kt:341`). Il leur manque
  les formes de pluriel polonaises et arabes dans `plurals.json`. Sans effet visible : N10 a écrit ces textes sans accord
  (son rapport, point 13). Celui qui réparera ce rouge doit compter six phrases, pas quatre.
- **Garde transverse, « 757 tests verts »** : 730 verts et 27 sautés, aucun rouge.
- **Message de la fusion `0d4b43f790`** : il dit que la longueur calculée « sert les cas des deux côtés ». C'est inexact, les
  quatre rouges le montrent ; le rapport, lui, est juste. Rien à refaire dans l'historique.

À savoir pour le lot du remix : le commentaire de `SongImportSheet.kt:259` (« counted as if the song were fitted: too short,
or too long ») est dépassé lui aussi. Déjà au départ.

Déjà dans la tête N10, donc pas un constat des fusions : `repairFromCopy(id, onlyTakes)` (`ProjectCatalog.kt:220`) n'est
jamais appelé avec `onlyTakes` par l'appli (`ProjectsViewModel.kt:509`).

## Pas vérifié
- « L'appli et les tests compilent après chacune » : pas recontrôlé fusion par fusion ; la tête finale compile, ses tests ont tourné.
- Les cinq rouges « annoncés par la fiche » n'ont pas été rejoués sur le départ, et la fiche n'a pas été lue.
- N10 verte seule : repris du rapport 76B (9 sur 9), non rejoué ; le rapport le dit.
- Le détail XML de `:project-model:test` entier n'est plus là (la garde l'a remplacé) : nombres lus dans le journal seulement.
- Que le téléphone joue bien une chanson trop loin du tempo à sa vraie vitesse : lu dans le code, pas écouté.
- Les nouveaux fichiers de test n'ont pas été lus ligne à ligne ; les rapports des têtes ont été survolés.

Verdict : 0 bloquant, 0 grave
