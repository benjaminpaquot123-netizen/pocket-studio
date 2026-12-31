relu : ce56fbd03415dddcfe721aada8e421897153bf7e

# Relecture neuve : REP-DECOUPE-APPROOT

## Ce qui a été lu, et comment
Quatre passages, en lecture seule. Le premier a relu le code et les tests à `6aa4e2f23e` (base `8c4c15c747`). Le deuxième a relu `3fe36e665c` : depuis, seuls le rapport et les décisions du lot ont changé (`git diff --stat`), le code est le même. Le troisième a relu `5ccdd74b8f` : seules trois lignes du rapport ont changé depuis `3fe36e665c` (`git diff`). Le quatrième relit cette tête : seuls cette relecture et le dossier du balayage du tuto ont été ajoutés.

Premier passage :
- **Code déplacé** : mon propre script recolle les 95 morceaux, `kept` et `tracksUiOf` à leur place et compare ligne à ligne avec l'ancien `AppRoot()`, commentaires compris (retrait et lignes vides libres). Rien de perdu, doublé, changé ni déplacé. Ce qui reste en écart est expliqué : reprises et poses de noms, `Shell`, `tracksUiOf` sortie en fonction à part (corps comparé seul : identique). À côté d'`AppRoot()` : rien de perdu.
- **Noms partagés** : chaque nom repris sous le même nom ; aucun lu avant d'être posé, aucun jamais posé, aucune pose sous condition dans un morceau ; aucun ancien nom local caché par un autre.
- **Compose** : tous les morceaux sont `@NonRestartableComposable` (sauf `GuideLine`, qui rend une valeur : même effet). Les deux seuls `return` de l'ancienne fonction sont restés dans `AppRoot.kt`. Aucune variable `var` simple devenue une copie. Receveurs `ColumnScope` / `BoxScope` présents là où `weight` et `align` servent ; aucune `AnimatedVisibility` dans ces fichiers. Ordre des effets et des retours : celui du texte, donc inchangé.
- **R8, réflexion, conflits** : aucune règle ne nomme `AppRoot` ; le seul accès par réflexion suit le nouveau fichier ; aucun doublon de nom dans le paquet `ui`.
- **Tests et scripts** : ceux qui lisaient `AppRoot.kt` lisent maintenant tous les `AppRoot*.kt` et exigent d'en trouver plus de 50. Les tests qui balaient toutes les sources (effets, icônes, « OK », réglages) prennent les nouveaux fichiers d'office.
- **`oneSoundBrowser`** : non affaiblie. La liste et la recherche n'ont pas été élargies. Le renommage est juste : la fonction ouvre les fichiers du téléphone, elle ne montre aucun son de l'appli.
- **Script de l'auteur** : lu après le mien ; aucun trou qui change la conclusion.
- **Tableau « Qui touche quoi »** : les 66 fichiers y sont, sans nom inventé. Sondé contre les fiches P-15, P-26, P-29 (`eq/tri-petites`) et T18-11 à T18-18 (`eq/tour-18-fiches`).

Deuxième passage, chiffres du rapport comparés aux fichiers de résultats, recomptés par mon propre script :
- **Avant / après** : 4 374 tests des deux côtés, 759 sautés, 3 rouges puis 2. Aucun test perdu ni ajouté. Un seul résultat change : `ArchitectureRulesTest#oneSoundBrowser`, de rouge à vert. Les deux rouges restants échouent avec le même message avant et après.
- **Redessins** : `PlayingRecomposeTest` et `FrameBudget1215Test` verts ; leurs onze comptes de redessins sont identiques avant et après.
- **Tests et chemins cités** : les onze classes de la ligne « tests: » et les sept chemins ont tourné, sont verts, aucun sauté.
- **Tuto** : 1 927 étapes, 0 bloqué, 0 grave ; 31 remarques de finition, avec les mêmes comptes que le balayage déjà rangé dans le dépôt.
- **Garde transverse** : 48 classes, 757 tests, verte. **Self-test** : 401 verts, 0 rouge, 168 sautés, joué sur le même code.
- **Tableau** : 66 fichiers, chacun nommé une fois.

Troisième passage : les 19 classes manquantes ont tourné sur le code découpé. Recompté : 19 classes, 604 tests, 0 rouge, 2 sautés (un dans `HumanLucasBugsTest`, un dans `Tour5BloquantsTest`). Les lignes changées du rapport disent exactement cela.

Quatrième passage, dossier `sieges/rep/controle/tuto-sweep/` : ses quatre fichiers de résultats sont ceux du balayage, octet pour octet ; mêmes 31 finitions que le balayage du 2026-12-25, quatre textes coupés étant 36 pixels plus bas ; la partie écran rejouée avant la découpe rend les mêmes 18 lignes, donc cet écart ne vient pas d'elle. Son `rapport.md` dit exactement cela.

## Trouvailles
Du premier passage :
1. **Moyen, barre du haut rejouée plus souvent** : écrit honnêtement (rapport, « Le plan » et « Restes mineurs » ; décisions). La cause et le remède y sont. Les comptes de redessins mesurés ne montrent aucun écart. Reste ouvert comme petit reste de vitesse.
2. **Moyen, partages incomplets** : traité. Le tuto entier, `AppRootProjectsPage.kt`, `AppRootGuideGo.kt`, `AppRootTrackSheet.kt` et `AppRootLibrary.kt` sont dans la liste ; la phrase trop affirmée sur T18-17 et P-15 a disparu.
3. **Mineur, « le moindre test d'écran le voit »** : traité, la phrase dit maintenant « tout test qui affiche ce morceau ».
4. **Mineur, commentaire périmé dans `CutSurvivesModeSwitchTest.kt:32`** : non corrigé, écrit dans « Restes mineurs ».
5. **Mineur, rapport à finir** : traité, rapport et décisions complets et commités.

Neuve, au deuxième passage :
6. **Moyen, 19 classes de tests demandées n'avaient pas tourné** : traité. Leur nom était mal écrit dans la liste, et le rapport annonçait 692 classes comparées au lieu de 665. Les 19 ont été jouées depuis, sans aucun rouge ; le rapport dit maintenant 665 classes comparées avant et après, plus ces 19 jouées après seulement, toutes nommées.

## Pas vérifié
- Les 19 classes ajoutées n'ont pas de mesure d'avant ; elles sont vertes, donc sans conséquence.
- `:project-model:test` : le journal ne montre aucun rouge, mais les résultats détaillés ont été remplacés par une passe suivante ; le chiffre « 2 466 tests, 1 sauté » n'est donc pas recompté.
- Les tailles `javap` du rapport.
- Le tableau contre les fiches : sondé, pas refait en entier.
- Aucun test ni compilation lancé par la relecture ; aucune capture regardée.

## Relecture neuve pour le paquet 53 (2026-12-29)
Relecture d'un sous-agent neuf, par lecture seule (aucun test joué). Tête relue `dce5d9df42` ; depuis `0900365ed5`, seul le rapport a changé.
- Zones de textes : `6e72810763` (p_01 à p_40) et `0e2774a85d` (t18_01 à t18_18), déclarées et présentes dans les 14 langues. Classes et méthodes nommées présentes.
- Découpe : l'ancien `AppRoot.kt` comparé aux 66 fichiers, aucune ligne perdue, 96 morceaux dans l'ordre d'origine ; les 12 déclarations publiques le restent.
- Petit : « fichiers: » ne nomme pas `docs/audits/ultra/prep-reparations/verifie-fiches.py` (changé par `3f1c9dfd83`), ni les fichiers des 17 lots portés dessous, dont le code n'est pas relu ici.
- Petit, déjà écrit : la barre du haut se redessine plus souvent, coût non mesuré à part ; un écran mis de côté juste avant la mise à jour rouvre une fois à son état de départ.
- Petit : `CutSurvivesModeSwitchTest.kt:31`, commentaires qui citent d'anciennes lignes.

## Relecture neuve pour le paquet 53 (2026-12-29)
Tête relue : `ce56fbd03415dddcfe721aada8e421897153bf7e`.

Compte : 0 bloquant, 0 grave, 3 gênes, 3 détails.

## Ce qui a été vérifié
1. **Lignes d'AppRoot.kt : rien de perdu, doublé ou changé sans explication.** `AppRoot.kt` du paquet est le même fichier, octet pour octet, que celui d'où part la découpe (`6e72810763`) : aucun des 18 lots ne l'a changé après. Mes scripts (`lines.py`, `pair.py`, `order.py`) replacent les 6 355 lignes non vides hors imports dans les 66 fichiers, par suites de lignes. Écarts, tous expliqués :
   - 124 lignes « var x by … » écrites en deux (`xState`, puis `by xState`) ;
   - `rememberPadSoundPicker` devenu `rememberPadFileImport` (sa déclaration et son appel) ;
   - `tracksUiOf` qui reçoit `shell` (sa déclaration et deux appels) ; « AppTab.Outils -> PlusSpace( » coupé en deux ;
   - en plus : reprises et poses de noms, `Shell`, en-têtes et appels des morceaux, repères, commentaires, `return guidePill`.
   - imports : 12 perdus, tous sans usage dans un code identique ; 12 ajoutés, pour les types de `Shell` et les en-têtes.
   Le script du lot, rejoué ici : identique, 96 morceaux dans l'ordre ; ses cinq fautes plantées sont vues.
2. **Les 18 lots : rien de perdu.** Comparaison à trois sur tous les fichiers, avec les six bases communes : aucun fichier mélangé, aucune version laissée tomber. Hors `AppRoot*.kt`, la tête est le paquet plus les seuls changements du lot.
   - `I18n.kt` : seulement `p_01` à `p_40` ajoutés à la liste. `C18t89KeptAcidTest` : seulement le nom de la classe (`AppRootSoundsKt`).
   - `ArchitectureRulesTest` : noms de fichiers, plus une vérification neuve ; règle non affaiblie. `BoardSongHeadTest` : lit les 66 fichiers.
   - JSON : 560 fichiers `p_NN.json` (40 fois 14 langues), tous vides (`{}`) : des places réservées, un fichier par petit lot à venir. Tous les JSON se lisent ; les textes chargés sont identiques à ceux du paquet, clé par clé, dans les 14 langues. Deux fichiers n'ont pas les mêmes clés partout (`plurals.json`, `mots_simples.json`) : déjà ainsi dans le paquet.
   - Le reste : rapport, décisions, relecture, balayage, `approot-identique.py`, `pret.sh`, `verifie-fiches.py` (ses 10 tests passent).
3. **Signatures : toujours bonnes.** Le code balayé (`6aa4e2f23e`) contenait déjà 17 lots et les `Rvm*.kt` ; dossiers `ui/` et `rhythm/` identiques depuis. Seul REP-RESTES-PLANCHE est arrivé après : 9 fichiers de l'appli, plus `SongSections.kt`. Les fonctions qu'appellent les morceaux (`RemixScreen`, `StemBoardUi`) gardent leur forme ; les autres changements sont internes ou ajoutés avec une valeur par défaut.
4. **Tests qui lisent la source.** `BoardSongHeadTest`, `RestesAAppRootSongWordTest` et `AppRootZipSenderTest` lisent tous les morceaux et en exigent plus de 50. `ArchitectureRulesTest` et `I18nCatalogTest` nomment les bons fichiers. Aucun autre test ni script ne lit le seul `AppRoot.kt`.

## Constats
- **Gêne 1, balayage du tuto plus ancien que la tête** (`docs/audits/ultra/rep-decoupe-approot-rapport.md`, ligne « controle: ») : joué sur `6aa4e2f23e`, il n'a pas vu REP-RESTES-PLANCHE :
  `remix/` (CutScreen, CutShelfStore, PadPick, RemixScreen, StemBoard, StemBoardRouter, StemBoardScreen, WorkshopPieceSheet, WorkshopScreen), `SongSections.kt` et `c18t_49.json` dans 14 langues. Le code du tuto n'a pas bougé et la découpe a été vue entière. « 0 bloqué, 0 grave » vaut donc pour `6aa4e2f23e`, pas pour cette tête. À rejouer sur la tête, ou à écrire tel quel.
  Même à jour, sa partie écran n'ouvre qu'un chapitre (`tuto:techno:3`, `Tour9TutoSweepScreenTest.kt`) en 5 langues ; ses 1 927 étapes sont jouées sur le projet, sans écran. Il ne prouve rien sur la planche ni la découpe de chanson.
- **Gêne 2, barre du haut redessinée plus souvent** (`AppRoot.kt:140`, `kept(shell)`, et `AppRootTopBar.kt`) : écrit dans le rapport, coût non mesuré à part. « Sans changement de comportement » est vrai pour l'affichage, pas pour ce travail en plus.
- **Gêne 3, état d'écran perdu une fois à la mise à jour** (`docs/decisions/rep-decoupe-approot.md`, dernière ligne) : un écran mis de côté par Android juste avant rouvre à son départ. Écrit par le lot ; projets non touchés.
- **Détail 1** : `CutSurvivesModeSwitchTest.kt:31-32` cite des lignes d'`AppRoot.kt` disparues.
- **Détail 2** : la ligne « fichiers: » du rapport oublie `docs/audits/ultra/prep-reparations/verifie-fiches.py`.
- **Détail 3** : `docs/audits/ultra/rep-decoupe-approot-relecture.md:1` dit « relu : dce5d9df42 » : elle ne couvre pas la fusion.

## Ce que cette relecture n'a pas vu
- Rien n'a été compilé ni joué sur cette tête (sauf deux petits scripts Python) : la compilation est déduite des signatures. Aucune capture regardée.
- Le fond des 18 lots n'est pas relu, seulement leur présence. Les redessins et les tailles `javap` ne sont pas remesurés.
- Les deux rouges anciens du rapport (`C18t24ParcoursTest#aZipMadeFromShareSaysTheSoundItLacks`, `Cma89RecordStaysPutTest`) : état sur cette tête inconnu.

Verdict : 0 bloquant, 0 grave
