# Paquet 52 : le train A (journal, tenu au fil de l'eau)

Base : intégration `62be7f230ea6d93657cd514283a9e3b99fe7f1fd`. Branche `eq/paquet-52`. Discussion TRAIN-A.

**État, 2026-12-25, 10:30Z : assemblé, 23 zones entrées, aucun lot décroché ; six morceaux de pré-vol verts, reste `prevol-controles`, puis la CI. Voir la dernière section ; les §§ 1 à 4 sont l'histoire du début.**

## 1. Ce qui est fait
- Les neuf têtes de la fiche sont aux sha dits, toutes relues « 0 bloquant, 0 grave ».
- `eq/c18t-rvm`, dans l'atelier de TRAIN-A seulement (**pas poussé**) : `e1ec8245cd` y fusionne l'intégration (conflits de
  `remix/StemBoardRouter.kt` et `rhythm/KitAndPadSheets.kt` résolus), puis `db1650692d` rend 10 formes plurielles (arabe, polonais) et
  purge 3 phrases orphelines dans les 14 langues.
- Relecture neuve de `e1ec8245cd` : 0 bloquant, 2 graves de traduction, réparés par `db1650692d`. Puis relecture neuve de
  `db1650692d` et `1505100174` (KNOWN_SKIPS, « fichiers: ») : 0 bloquant, 0 grave, 1 mineur ancien (`shards.py` ne vérifie pas le nombre
  de sauts, seulement le nom de la classe). Lecture seule : aucun test lancé par le relecteur.
- Tests ciblés sur `e1ec8245cd` : 216 joués, 1 rouge (`CountWordsTest#everyCountHasItsFormsInEveryLanguage`). Sur `db1650692d` :
  CountWordsTest, C18t03EnvoisTest, I18nCatalogTest verts ; `purge-orphans.py --check` : 0.
- Les neuf têtes fusionnent sans conflit avec `e1ec8245cd` (essai une par une, pas toutes ensemble).

## 2. Pourquoi la porte refuse
`pre-vol.sh --avant-relecture c18t rvm` sur la tête résolue : RECALÉ, 5 points.

**a. Décisions d'autres lots (pré-vol, règle 2) : aucun ordre ne la satisfait.** rvm porte 24 fichiers `docs/decisions/` d'autres lots.
Faire entrer d'abord ses 14 lots un à un ne suffit pas : essayés sur l'intégration, seuls 28a, 42 et 76a n'en portent aucun ; 29, 45, 47a,
71, 79, 81, 91a, n6, n7, n8 et n9 en portent, dont celles de lots du train B (22, 43, 50, 53, 74, 78, 82) qui n'entrent pas ici. Les sept
têtes et base2 en portent de 25 à 31. Les textes sont ceux des lots d'origine (tête ou version plus ancienne), sauf `c18t-46.md`, différent.

**b. Un fichier, un lot ouvert (`lots-ouverts.sh`), mesuré paire par paire** (premier fichier commun seulement) :
- rvm : 57a (`RemixScreen.kt`), 74 (`AudioTracksScreen.kt`), n12 (`PadLiveScreen.kt`, lui-même dans base2).
- base2 (rvm supposé entré) : essayé contre 74, 57a, 43, 53, 50, 24 : aucun refus.
- Les six têtes c18t (rvm et base2 supposés entrés) se refusent entre elles sur `RhythmViewModel.kt` : toutes les paires, sauf 56 et 90.
- Avec le train B (22, 24, 43, 50, 53, 57a, 74, 78, 82, n3, n5) : 74 bloque les six ; 24 bloque 56 (`AppRoot.kt`).
- T18-01 : pas mesuré.

Le remède du paquet 50 (le voisin absorbe la tête) demande d'écrire et de pousser 57a, 74, 24, n12 et les têtes sœurs : le script lit
`origin/` d'abord. TRAIN-A n'a le droit de pousser que `eq/paquet-52`. Et ce remède ne règle pas le point a.

**c. Réparé dans `1505100174` (local), pré-vol pas rejoué depuis :** siège `C18t57aTutoKitQueueTest` dans KNOWN_SKIPS, ligne « fichiers: »
du rapport complète. Le balayage du tuto (« controle: ») attend la tête assemblée : joué avant, il serait à refaire.

## 3. Décision demandée au chef
- **1 (recommandée) : assembler les neuf têtes à la main sur `eq/paquet-52`**, hors portail, par ordre écrit du chef. En échange : relecture
  neuve de chaque conflit, balayage du tuto, pré-vol de paquet entier et CI complète. Il faut une ligne de pardon par fusion dans
  `garde-integration.sh`, avec sa trace dans `ERREURS-PASSEES.md` et `docs/DECISIONS.md`. Aucune branche de lot n'est touchée.
- **2 : garder le portail.** Il faut alors le droit de pousser les branches de lots, plus une règle neuve pour les décisions portées par un lot
  empilé : la garde change, avec son test.

**Décision du chef (2026-12-25, `docs/DECISIONS.md`) : l'option 2.** Suite :
- Outil `eq/rep-banc-empiles`, tête `69f5e86e39` : le pré-vol et le portail (qui portait la même règle en double) acceptent la décision d'un
  autre lot si elle est identique à une version de la branche `eq/` de ce lot. Troisième relecture neuve : 0 bloquant, 0 grave, 1 mineur
  (une garde sans test). Self-test et contrôles rapides : en cours.
- Pile montée en local, pas poussée, aucun conflit : rvm, base2, 56, 52, 87, 90, 35, 47b, T18-01, chacune contenant la précédente.
- `c18t-46.md` remis au texte de l'intégration ; le choix V1-147 est écrit dans `docs/decisions/c18t-rvm.md`.
- Balayage du tuto sur rvm : lancé.

**Suite, 2026-12-25 vers 01:50Z.** Remplace les deux lignes « Pile montée » et « Balayage » ci-dessus :
- Balayage du tuto sur rvm (`e39e97f440`) : 0 bloqué, 0 grave, 31 finitions. À refaire sur la tête assemblée.
- Pile réempilée et poussée, par avances simples : rvm `d5cd44581a`, base2 `14ff38c2ef`, 56 `f69af9eaea`, 52 `83de3c4855` (a absorbé 23, que 35
  portait déjà), 87 `706705f31a`, 90 `6978d410cd`, 35 `64f05377cc`, 47b `f91d35ffb3`, T18-01 `641d4c2c3b` (sommet). Ni compilée ni testée.
- Voisines 57a `558ce9a64b`, 74 `33bf3a571a` et 24 `11c22be494` : fusionnées avec le sommet, en local. Conflits de 74 (`RhythmViewModel.kt`) et de
  24 (`AppRoot.kt`, `C18tN4ImportTempoTest.kt`) résolus à la main ; relecture neuve : 0 bloquant, 0 grave. Tests ciblés en cours, pas poussées.
- Lots ouverts, simulé porte par porte avec ces têtes : rvm, base2, 90, 35, 47b et T18-01 passent. Restent 56 (barré par 76b),
  52 (41, 86, 88, r50) et 87 (41, 86, 28b, r50). Ces six branches sont hors de mes droits : demandé au chef.
- 42 phrases orphelines au sommet (`tuto_house.json`, 3 clés, 14 langues), à purger à l'étape 2.
- Restes mineurs : `rhythm/RvmAudioEdit.kt` `normalizeAudioBody` n'a plus d'appelant (56) ; hypothèse non prouvée (90 et 35) :
  `rhythm/RvmTrackPush.kt:30` change de piste sans le `pedalUp()` de `selectTrack`.

**Suite, 2026-12-25 vers 02:20Z : les dix lots du train B déjà dans la pile** (demande du chef). Chaque tête d'origin a été fusionnée en
mémoire avec T18-01 `641d4c2c3b` ; « identique » veut dire que cette fusion ne change rien hors `docs/`.

| lot | tête | ce qu'elle a en plus de la pile | suite |
|---|---|---|---|
| 22 | `44c1fc9cf7` | sa relecture ; un conflit dans `PadLiveScreen.kt` (deux déclarations dans un autre ordre) ; code identique | fusionnée avec T18-01 : `c9d12513c0`, poussée |
| 43, 50, 53, 78 | `2ba5d785ab`, `2db9f2dfae`, `6b6473f69e`, `ccf940f55b` | leurs relectures (53 : aussi ses sièges de contrôle) ; code identique | tête entière prise |
| 57a | `67129b3142` | son siège dans KNOWN_SKIPS (déjà dans la pile) et sa relecture ; code identique | fusionnée : `558ce9a64b`, poussée |
| 82, n3, n5 | `8f0ee03fc1`, `4786426570`, `e70fa390d2` | rien | tête entière prise |
| 74 | `9c88541031` | **vrai code en plus, la pile avait une version plus vieille** : `AudioEdits.kt`, `AudioTracksScreen.kt`, `RhythmViewModel.kt`, `C18t74PassageTest`, `C18t74RealignTest` | fusionnée, conflit relu : `33bf3a571a` |

- **Nouveau sommet : `eq/c18t-74` `ee0225137a`** : T18-01 plus les dix têtes entières. Hors `docs/`, il est identique à `33bf3a571a`. Poussé.
  Relecture neuve de `c9d12513c0` et `ee0225137a` : 0 bloquant, 0 grave, 0 moyen, 0 mineur, aucune ligne perdue (lecture seule, rien d'exécuté). T18-01 ne bouge pas ; les dix lots passent la porte après lui, 74 en dernier.
- Voisines : 41 `6248806098`, 86 `478972006a` et 24 `77cb1adb0b` ont absorbé ce sommet, sans conflit, en local ; tests en cours. 28b et 88 se
  fusionnent avec lui sans conflit (essai en mémoire) ; leurs équipes le font. 76b avance ensuite jusqu'à 24.
- Lots ouverts, simulé porte par porte, ces six voisines ayant absorbé `ee0225137a` et r50 étant abandonnée : les 19 lots passent.
- Tests ciblés verts : 74 `33bf3a571a` 45 joués, 24 `11c22be494` 68 joués, 57a `558ce9a64b` 32 joués dont 1 sauté (un siège). Les codes de
  57a et de T18-01 sont identiques : ce point de la pile compile.
- r50 : ses 12 lignes absentes de `plurals.json` sont contrôlées, rien de perdu : 10 servent au lot 53 et sont dans la pile (remises par `db1650692d` : 53 entre donc après elle), 2 ne
  changent que d'une virgule de fin. Correction : seuls ses commits de code propres sont dans l'intégration (son rapport et sa relecture ne vivent que sur sa branche, qui reste) ; ses copies de 50, 53, 74 et 78 vivent
  dans leurs branches.
- Outil `eq/rep-banc-empiles` : self-test complet vert sur `69f5e86e39` (401 verts, 0 rouge, 168 sautés). Un essai des portes dans un clone
  jetable a montré que le pré-vol recalculait les ancêtres communs à chaque fichier changé depuis la relecture (1 700 à 6 200 par lot
  empilé, 0,5 s chacun : base2 pas fini en 8 min) ; corrigé, rouge puis vert, `26eba0a8a3`, relecture neuve en cours. La règle ne change pas.
  Cet essai employait pour l'outil une relecture factice : il ne prouve rien pour l'entrée, il est jeté et sera rejoué avec la vraie.

## 4. Pas fait
Étapes 2, 4 et 5 de la fiche.

## 5. Dette du juge (étape 3, en cours)
121 écarts au départ. Le juge accepte un rejeu : test rouge sur le parent du vert, vert sur le vert ; il solde alors le vert et un rouge
qui cite ce test. 25 dossiers de preuves sont rangés dans `rouges-constates/` ; le nombre exact d'écarts restants sera compté par la
fonction du juge sur la tête assemblée. Pas ce chemin pour `a9fe88c` (il efface un fichier de test), ni pour les tests du moteur (le juge ne
les lit pas dans `rouges-constates/`), ni pour les paires sans code.

### Tri des 174 écarts, 2026-12-25 (04:50Z), sur `818de87a64` (64 des 121 d'origine, 110 des lots du paquet)
Tri fait par script sur l'historique, puis à la main pour (c). Limite : le script voit qu'un rouge du même lot précède, pas qu'il porte sur le même défaut ; seul un rejeu le prouve.
« Le test existe sur la tête » est vérifié. « Il y est vert » : `filtres` joue une partie de ces classes ; les 86 autres, jouées à part sur `e8c885a283` : 461 joués, 0 rouge, 1 sauté. Deux de ces 86 n'ont pas de rapport : `TutoJourneyTest` est une classe abstraite, `C18t03EnvoisSuiteTest` n'existe plus sur la tête (voir (c)).

- **(a) fusion sans trace : 0.** Le morceau « traces » ne solde donc aucun des 174.
- **(b) rouge et vert dont le sujet diffère : 150.**
  - 72 rouges sans vert du même sujet : feb6ca6 8488615 b4132c4 8f6df1c 55d3d30 b0df247 2642b7c 82552f7 aaef8d9 1e875b2 86b64b3 25fadcf 559f4de 64c6081 f615301 8840fa0 1fdd76a 5e6f659 7e30453 f2f85c2 48b253d 22f2200 a03199e 5cc7319 129cd1a 6e57890 6e5fac7 c986227 86861ad 3a8d13a 171fef4 9bf4461 eb426cb 8245f40 86c884c 68ee744 a39acbe e52cb19 af0fc3c dd831ca 0c2abbc 669b9c5 bd82f09 1e94f0b 3de6e87 2025709 d93bfb9 6e8a865 44ef435 640b1f5 aefb8c3 6b6ca8b ebeccf7 7f0ad5d cc08fd3 f155cf1 44baafc e7d97be 5e4abb8 965266f e00e416 a4a44ea 410c52c 5f0ccc1 bbf0c97 8c8ed26 5bb20a4 633ffc2 31673c0 41e8f7d 6eb93a3 8490bd9
  - 28 verts dont le rouge est le commit d'avant : 6de6b15 28257ea 98a35d6 394b9fa 06ce08a 93934be b324ab1 116a7f7 a4edfae 96fa40c dab2f9f 9ef701a 18d457e b1c9f0f f095980 0258479 bb25a5b 5e4309a e84be05 e6643ab fbfcadf 513361b 98c581c 9b1aa01 4ae2f32 08f349f f0ff96f 93b64fc
  - 50 verts dont le rouge est plus haut dans le lot, d'autres verts entre les deux (souvent des suites de relecture) : **lien non prouvé**, ce sont les plus faibles de (b) : f145a51 7297aa2 d324017 feefdfb d24074c 8adbcd6 c0b3b61 217f9d5 8810f21 2d15b27 ff0b2ed 21a936c 1de5438 5918bf6 c1f24a7 062333f ffe807f 6d19cb7 4dae2bf 03b7f0c bfbe5fc d80d04e 5a16d3b 04a3eff a87a7d5 6d9d931 bd16d65 e6fed6b e9773e7 bf7ea1d 156450e f7753f9 b86eca8 b33bca7 df8188b 3bfa120 e71e068 76555e9 13d59b5 847568c eaae90b eaca96a 00ba86e febe884 fdad0a3 f4a0a88 d4ec58b ccfa0ff 20c5cca 60cb398
- **(c) vert sans rouge prouvé, ou test absent : 21.**
  - Test écrit dans le même commit que la réparation, aucun rouge avant : `56bfafe92c` (C18T-55, `C18t55ShareTest#noLimiterStandsOnTheWavLineInBigText`), `9418fd6563` (C18T-44, `C18t44NewsTest#theNewsLinesAreKeptFromThePurge`), `3a607da81a` (réparation du paquet 50, `C18t04LiveKeysTest#aSlidingFingerHoldsItsNote` et `…InBigLetters`), `66f9060a3b` (réparation du paquet 50, `C18t65KitTest`, noms de kit), `23cc847784` (C18T-N9, le même, repris), `cec0fa6859` (C18T-42, `C18t42LisibleTest#theLargestLettersKeepTheTitleWhole`).
  - Aucun test nommé ni ajouté, textes ou règle des pluriels : `03d9817f50` (réparation du paquet 50), `124d3fda27` (C18T-45), `7c0dbe557e` (C18T-42, dit `CountWordsTest`), `db1650692d` (nettoyage du paquet, `CountWordsTest` et `I18nCatalogTest`, rouges vus avant lui dans ce paquet).
  - Test ancien changé avec la réparation : `f466276822` (réparation du paquet 50, `C18t03EnvoisTest`, rejoué sans rouge), `5ccf7e07d3` (C18T-47A, `C18t47aLiveFxTest`).
  - Aucun code d'appli, un ancien test aligné : `3296fd443f` (réparation du paquet 50, `C18t25PartSheetTest`), `4940ddc3e7` (réparation du paquet 50, `WhereUsedBadgeTest`).
  - Rejoués sur leur parent, **pas rouges** avec les tests joués : `2522f0e964` et `3d4cfef656` (C18T-33, `C18t33PoubelleTest`), `02c0184515` (C18T-34, `C18t34NewSongTest`), `b96f668b24` (C18T-40, `C18t40ReportTest`).
  - Test absent de la tête : `c3a7589ba7` (rouge) et `a9fe88c11f` (vert) (C18T-03, `C18t03EnvoisSuiteTest#aCopyRecolouredGivesItsOwnColourToThePad`), `be57cc6093` (C18T-87, `C18t87PadLoopTest`). Le vert retire le test ; les rapports des lots le disent et **ne disent pas ces défauts corrigés** (C18-remix-35 « bloqué », C18-rythme-423 « toujours là »).
- **(d) autre : 3**, un rouge plus haut mais aucun code d'appli dans le vert (tests ou traductions seulement) : ef75b25 4d267a9 8111d2c

## Entrées par la porte, 2026-12-25 (03:15Z)
- Entrés sur `eq/paquet-52`, dans l'ordre, par la vraie porte : `rep-banc-empiles` (`26eba0a8a3`), `rvm`, `base2`, 85, n11, 56. Tête `e702b84473`. 85, n11 et 23 entrent sous leur nom : 56 porte leur code, la porte le refusait tant qu'ils n'étaient pas déclarés.
- Voisines poussées avec le sommet `ee0225137a`, tests ciblés verts : 41 `6248806098` (70 joués), 86 `478972006a` (114), 24 et 76b `77cb1adb0b` (99). 28b et 88 l'absorbent chez leurs équipes, consigne du chef.
- 23 : a absorbé 85 (`3cea3bdc07`, sans conflit) et déclaré ses tests ; relecture neuve de `d71e91c02d` : 0 bloquant, 0 grave ; 67 tests joués, 0 rouge ; poussée avec l'accord du chef (`4cd433af0c`).
- **Gêne laissée pour un lot suivant** (accord du chef, antérieure à ce paquet) : les prises ignorent le gel de piste (`RvmNoteTakes.kt:371` et `:267-272`). Piste gelée, « Remettre en rythme », « Comme joué » et « Refaire » changent quand même les notes et les renvoient au moteur ; « Refaire » relance l'enregistrement sur la piste gelée (`RvmToggleRecord.kt:73`).
- Répétition de toutes les portes dans un clone jetable : passent 52, 87, 90, 47b, T18-01, 50, 53, 57a, 78, 82, n3, n5. Refusés, sans défaut dans l'appli, en cours de remise en règle :
  - 23 et 35 : un filtre de tests qui ne vise aucune classe (`*MoveScene*`, `*AudioScene*`), et pour 35 ses 11 classes de tests absentes de « fichiers: » ;
  - 22 : sa relecture nomme la tête d'avant la fusion de T18-01 ;
  - 43 : `PadLiveScreen.kt` hors liste, venu d'autres lots ; il absorbe 22 (`3c9347c782`, sans conflit, même code que 22) ;
  - 74 : `RvmAudioEdit.kt` absent de « fichiers: » (le découpage y a déplacé `realignTake`), et sa relecture nomme l'ancienne tête.
  Dans ce clone, les lots refusés ont été fusionnés à la main pour continuer : leur porte n'y est donc pas prouvée.

## Assemblage fini, 2026-12-25 (04:15Z)
- Tous les lots prévus sont entrés par la vraie porte, dans l'ordre : outil, rvm, base2, 85, n11, 56, 23, 52, 87, 90, 35, 47b, T18-01, 22, 43, 50, 53, 57a, 78, 82, n3, n5, 74. Aucun décroché. 28b et 88 avaient absorbé `ee0225137a` chez leurs équipes. Pas dans ce paquet : 24, 76b, T18-02, T18-05, T18-10.
- Papiers remis en règle avant l'entrée, chacun avec une relecture neuve (0 bloquant, 0 grave) et ses tests verts : 23 `865f2787ac` (5 joués), 35 `4738451e2f` (40), 22 `99d244f2d1` et 43 `547440580d` (559 joués, 278 sièges sautés, même code), 74 `cb12a2a2c7` (45, joués sur `ee0225137a`, même code). `eq/c18t-74` ne gagne que des textes : le sommet à absorber reste `ee0225137a`.
- L'intégration `d917e8b19d` (deux commits de textes) est absorbée.

## Étape 2, nettoyage
- Rouges hérités, rejoués sur le code du sommet : `C18t04LiveKeysTest`, `C18t25PartSheetTest`, `WhereUsedBadgeTest`, `MuteSoloEverywhereTest`, `C18tN6LiveRemixTest` et `C18tN3PartsModelTest` sont verts une fois tout assemblé. Restaient `CountWordsTest` (1 test) et `I18nCatalogTest#noTranslationIsLeftUnused`.
- `CountWordsTest` : dix formes plurielles manquaient (polonais, arabe), ajoutées. Orphelines : 42 traductions retirées. `GestureBudgetTest` et `Zone3Round2Test` sont dans `garde-classes.txt`. Après : `CountWordsTest`, ces deux classes et `:project-model:test` entier verts (2 485 joués).
- Relecture neuve des trois commits (`7ee80c7946`, `5162a31168`, `b05da1d34c`, repris ici `7ce2e8525c`, `00cf2efd03`, `fdf64e1821`) : 0 bloquant, 0 grave, 1 mineur : remplacer les deux lignes de `garde-classes.txt` par l'étiquette `GardeTransverse` quand ces fichiers seront libres. L'arabe et le polonais n'ont pas été relus par un locuteur natif.

## Étape 4, pré-vol : premier tour, 2026-12-25 (05:45Z)

- `818de87a64` : `prevol-modele` vert, `prevol-garde` vert. `prevol-classes` refusé, sans tampon, ni vert ni rouge connu : `tampon.sh` (`here`) prend le numéro du commit dans son empreinte de début et de fin, donc **tout** commit fait pendant un morceau le refuse, même de `docs/` seul. Deux commits de texte de cette discussion en sont la cause. Règle tenue depuis : rien ne se commite dans cet atelier pendant un morceau.
- `53ae129c89` : `filtres` **rouge**, 2519 joués, 1 rouge : `C18t82BanksTest#aBankChosenWhileAnotherOpensShowsItsOwnState`. Cause : `VerifiedDownload.verify` lit la taille du fichier puis l'ouvre ; un fichier parti entre les deux lançait une erreur que personne ne rattrape. Réparé dans l'appli, pas dans ce test : rouge `39637dfde5`, vert `09fef336c2`.
- Relecture neuve de cette réparation : 0 bloquant, 1 grave, 2 mineurs. Le grave (un fichier présent mais impossible à ouvrir aurait été dit absent, donc effacé) est réparé : un rouge et le vert `65a511d560`. Mineurs laissés, antérieurs : une banque disparue est dite « abîmée » (`RvmSoundBanks.kt:81`) ; un fichier du modèle de génération disparu fait effacer tout le modèle (`GenerateViewModel.kt:193`).
- Le code a changé : tous les morceaux sont à rejouer, les deux verts compris.

## Étape 4, pré-vol : second tour, 2026-12-25 (07:05Z)

- `e8c885a283` : `prevol-classes` vert. Balayage du tuto vert : 0 chapitre bloqué, 0 grave, 31 finitions (8 « déjà fait » faux, 5 noms cités absents, 18 textes coupés), le même compte que sur `rvm`.
- `filtres` **rouge**, 2519 joués, 1 rouge, un autre que la première fois : `C18t56PliTest#apresJeLeFaisLEtapeSuivanteSOuvre`, « the step is ticked ». `VerifiedDownload` n'y est plus.
- Cause : l'attente du test, pas l'appli. Le regard du tuto (`TutoController.check`) répond depuis `Dispatchers.Default`, en temps réel ; ce test n'attendait qu'en temps simulé. Preuve : un cas neuf qui occupe ces fils exprès, `sousChargeLEtapeSuivanteSOuvreAussi`, donne le même échec avant ; avec une attente réelle bornée à 30 s, les trois cas sont verts, joués trois fois. Les assertions n'ont pas changé : une étape jamais cochée reste rouge. Ce test est neuf dans ce paquet (lot 56), aucun test ancien n'a été touché.
- Relecture neuve de ce changement : 0 bloquant, 0 grave, 4 mineurs. Fermé : la charge est attendue à la fin du cas. Déjà prouvé : le cas neuf était bien rouge sans l'attente. Laissés : l'attente avance aussi l'horloge simulée, donc une coche plus lente que 4 s simulées ne serait plus vue ; la dernière assertion est négative et passerait si « Étape suivante » ne faisait rien (antérieur).
- Second passage de relecture sur `65a511d560` (banque présente mais impossible à ouvrir) : grave levé, 0 bloquant, 0 grave. **Gêne laissée**, antérieure et déduite à la lecture : `readBank` (`RvmSoundBanks.kt:77-82`) ne rattrape pas l'erreur d'une banque présente mais impossible à ouvrir.
- Les morceaux du second tour sont arrêtés ; tous repartent sur la nouvelle tête, `filtres` d'abord.
- Dates des preuves rangées : le script écrivait « 2026-12-24 » partout ; corrigées d'après l'heure du rapport de chaque rejeu.

## Étape 4, pré-vol : troisième tour, 2026-12-25 (09:30Z)

- `2dd2b81549` : **cinq morceaux verts sur cinq**, tampons poussés : `filtres` (2005 s), `prevol-classes` (1310 s), `prevol-garde` (1275 s), `prevol-modele` (424 s), `rejeux-1` (3391 s). Depuis, des textes sous `docs/` seulement.
- Pas joués : `traces`, `prevol-controles` (le dernier, sur la tête finale), CI. Le balayage du tuto vert date de `e8c885a283` : depuis, un seul fichier de code a changé, un test (`C18t56PliTest.kt`), rien dans l'appli.
- Juge sur `69d66c1312` : la première écriture disait « 1306 écarts, contre 1192 ». **Chiffre faux** : 1306 venait d'un script de cette discussion, qui compte les paires brutes sans retirer celles que le juge excuse. Le vrai juge, lu dans le journal du portail : **1225 contre 1192** (`portail/2026-12-24-c18t-44`), une hausse de 33 et non de 114. Il montait quand même : sans boost, `traces` aurait été refusé.
- Dette : **155 des 174 restent** : 136 de (b), 16 de (c), 3 de (d). Les rejeux de (b) continuent.
- Dette (c), tests neufs joués sur le code d'avant la réparation (fait pour ce journal, le juge ne l'accepte pas) : rouges sur `56bfafe92c` (1), `3a607da81a` (3), `66f9060a3b` (4), `cec0fa6859` (1). `9418fd6563` : son test nomme une constante que la réparation ajoute, il ne compile pas avant ; pas de rouge possible ainsi.
- Preuves écrites pour les réparations du paquet 50 : `PAQUET-50.md` § 5.1 à 5.7.

## Étape 4, traces et dette, 2026-12-25 (10:25Z)

- `traces` **vert** sur `7563869b2b`, 23 zones sur 23, en 1998 s, avec `PS_JUGE_BOOST=1` pour ce seul morceau (accord du chef, ligne « boost: actif 2026-12-25 » de l'intégration). Le journal du portail ne dit qu'un assouplissement, la montée du juge ; ni siège du tuto reporté, ni état écrit par un lot, ni capture sautée. Le chef a confirmé après la correction du chiffre.
- Vrai juge (`verifie-chantier.py`, résumé de la trace `2026-12-25-t18-01`) après trois preuves de plus (`98c581c`, `116a7f7`, `a4edfae`) : **1219 écarts**, soit 27 de plus que 1192.
- **Des 174 : 25 soldés, 149 non prouvés, 0 rouge** sur la tête. Les 149 : 130 de (b), 16 de (c), 3 de (d). « Non prouvé » veut dire : le test est vert aujourd'hui, mais personne n'a montré qu'il était rouge avant la réparation d'une façon que le juge accepte.
- Quatre des 16 de (c) ont quand même un rouge vu, le test neuf joué sur l'ancien code : `56bfafe`, `3a607da`, `66f9060`, `cec0fa6`, rangés dans `rouges-constates/`. Le juge ne les solde pas.
- Rejoués sur leur parent sans rouge : **non prouvés, à ne pas compter comme réparés.** Le code reste, rien n'est cassé.
  - `2522f0e` et `3d4cfef` (C18T-33, C18-remix-90) : supprimer une chanson séparée en touchant « Supprimer » très vite. L'utilisateur pourrait effacer avant d'avoir lu « Ses bouts de l'atelier partiront avec elle ». Le test ne touche pas assez vite pour le montrer. `3d4cfef` corrige aussi un texte turc.
  - `b96f668` (C18T-40) : dans le rapport de bug public, une ligne sur la bibliothèque de l'appli. L'utilisateur verrait le nom de cette bibliothèque masqué, donc une cause de panne moins lisible.
  - `02c0184` (C18T-34), d'abord dans ce groupe, est prouvé depuis.
- Anciens tests alignés sans code, dette écrite avec la phrase nouvelle :
  - `3296fd4` (`C18t25PartSheetTest`), C18-rythme-428 : « Un fondu va au bout de sa partie, même après la mesure 256 ; au-delà de ce qu'une courbe sait tenir (1024 mesures en 4/4), la fiche donne cette limite. »
  - `4940ddc` (`WhereUsedBadgeTest`), V1-213 : « Je lis un message sur un pad : il précise « pad du Live » ou « pad de Batterie ». »
- **Toujours ouverts, non réparés par ce paquet** : C18-remix-35 et C18-rythme-423 (tests retirés par `a9fe88c` et `be57cc6`).
- Pas encore joués : une partie des rejeux de (b), et les tests neufs de `23cc847`, `5ccf7e0`, `2522f0e`, `3d4cfef`, `b96f668` sur l'ancien code. Ils se jouent pendant la CI ; un vrai rouge y vaut un rouge de pré-vol.
- `prevol-controles` : **rouge** sur `8023f37264`, un seul test, `test_porte_large.py` `Sentence2.test_traces_stopped_by_the_keyboard_or_a_closed_terminal_start_again_alone` (0 au lieu de 129). Cause : le lancement, pas le paquet. TRAIN-A l'avait lancé sous `nohup`, qui fait ignorer le signal HUP à tout ce qu'il démarre ; ce test vérifie l'arrêt sur HUP. Preuve, même commit, ce test seul : vert sans `nohup`, rouge avec. Rejoué sans `nohup`, sans toucher au test. **Règle proposée** : ne jamais lancer un morceau de la porte sous `nohup`.

## Clôture : CI et rejeux, 2026-12-25 (15:15Z), écrite sur `eq/paquet-52-preuves`

Cette branche ne porte que des documents. L'entrée vise `78733ee77ac67602548a89b56eef3e93e8193913` exactement ; ces preuves se rangent après elle.

- **CI 1246 (run 51773250762) verte sur `78733ee77`, 24 travaux sur 24.** 871 captures périmées (la fiche disait 859), elles ne bloquent pas. Aucun lot décroché.
- **Rejeux finis, aucun vrai rouge** : aucun test vert avant une réparation et rouge après elle.
- Vrai juge : 1192 écarts sur l'intégration de départ, **1219** sur `78733ee77`, **1194** avec les preuves de cette branche.
- **Des 174 : 50 prouvés, 124 non prouvés, 0 rouge.** 25 étaient prouvés sur la tête du paquet, 25 le sont en plus ici. Les 124 : 105 de (b), 16 de (c), 3 de (d).
- Rejoués sans rouge sur le parent, donc **non prouvés** : `28257ea` `98a35d6` `7297aa2` `feefdfb` `e9773e7` `b33bca7` `4dae2bf` `20c5cca` `8adbcd6` `d80d04e` `ffe807f` `76555e9` `c0b3b61` `217f9d5` `8810f21` `2d15b27` `ff0b2ed` `21a936c` `a87a7d5` `04a3eff`, et avant la CI `2522f0e` `3d4cfef` `5e4309a` `7c0dbe5` `b96f668`.
- Rouge vu puis vert, mais refusé par le juge : `b86eca8` (`C18t43ShellTest#aTrackThatRecordsIsNotDeletedWithoutAQuestion`) et `062333f` (1 test). Ils restent dans les non prouvés.
- `e71e068` : son parent ne compile pas (`AppRoot.kt:2530`), pas prouvable par ce chemin.
- Tests neufs joués sur l'ancien code : rouges pour `23cc847` (3) et `b96f668` (1), rangés dans `rouges-constates/`, que le juge ne solde pas ; **pas de rouge** pour `5ccf7e0`, `2522f0e` et `3d4cfef`, dont les tests ne montrent donc pas le défaut.
- Toujours ouverts, non réparés par ce paquet : C18-remix-35 et C18-rythme-423. Arabe et polonais pas relus par un natif.
