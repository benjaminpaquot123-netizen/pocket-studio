# Point de reprise (2026-12-24, après l'entrée du paquet 50)

Écrit par une équipe LECTEUR, en lecture seule, sur `0d761abebcf97547aff9275359dad2c83d65f0c7` (tête de l'intégration). Aucun test, aucune compilation, aucune CI lancés.
**[V]** = vérifié par moi (git ou lecture de l'API GitHub). **[N]** = repris des notes du chef (`RESTES-REPRISE.md`, `PAQUET-50.md`, `EN-COURS.md`), non revérifié. Rien ici n'est « corrigé » : aucun testeur n'a constaté une seule réparation, tout est « tenté ».

## 1. Pour Benjamin, en une demi-page

- **Ce qui est entré dans l'appli** : le paquet 50, soit 58 lots de réparations d'un coup. Sa vérification complète est verte (CI 1244, puis CI 1245 sur l'intégration). C'est du solide côté machines.
- **Ce qui est fini mais attend encore à la porte** : 45 branches de travail (43 lots de réparation, dont 4 du tour 18, plus 2 branches techniques). Dedans, la quasi-totalité des fautes **grosses** tentées : elles sont réparées sur le papier, mais **pas encore dans l'appli**.
- **Ce qui n'est pas commencé** : 11 lots des fiches C18T et 14 lots du tour 18, soit environ 230 fautes **moyennes**, plus une quarantaine de restes dans les lots finis (comptes incertains, détail en § 3). Les **petites** (environ 500) ne se réparent pas, selon ta consigne.
- **Ce qui n'est pas vert, sans fard** : personne n'a encore **constaté** une réparation (ni testeur, ni toi sur le téléphone) ; 859 images de contrôle sont périmées et personne ne les a regardées ; le « juge » du chantier garde 121 écarts en dette ; la vérification de nuit est rouge (l'appli a gelé au démarrage sur le téléphone simulé, cause pas tranchée) et aucune nuit n'a tourné sur le code du paquet 50.
- **Où on reprend** : à ton « continue », on fait d'abord entrer le grand découpage du fichier central (il est fini, il attend), parce que tout le reste s'appuie dessus ; puis on ouvre les équipes quatre par quatre sur les seules fautes grosses et moyennes. Le goulot connu : un seul gros fichier d'écran (`AppRoot.kt`) que 12 lots veulent toucher l'un après l'autre.
- **Ce que toi seul peux faire** : rien avant la reprise. Ensuite, tester sur ton téléphone quand une version te sera proposée, sur ton « go ».

## 2. Où on en est

### Repères [V]
- Intégration : branche `ccr-80af1a1b-mn0wec`, tête `0d761abebcf97547aff9275359dad2c83d65f0c7` (trois commits de notes au-dessus du paquet). `main` : `608b7f7a132382ccc93fa5685d1d1a89317fa8d2`.
- Paquet 50 : `eq/paquet-50` `c2c13c9a770b7ee4cc7481926da5dddbca3e2e0c`, ancêtre de l'intégration. CI 1244 (run 51654538706) verte ; CI 1245 sur l'intégration, même sha, verte ; CI 1243 rouge (sur d9a67056cc, réparée depuis). CI 1240 annulée, 1241 et 1242 vertes.
- Issues GitHub ouvertes : 0.
- Le découpage de `RhythmViewModel.kt` **n'est pas entré** : sur l'intégration le fichier fait 13 989 lignes et il n'y a aucun `Rvm*.kt` ; sur `eq/c18t-rvm` il fait 3 531 lignes à côté de 151 fichiers `rhythm/Rvm*.kt`.
- `ui/AppRoot.kt` : 6 228 lignes sur l'intégration.

### Entrés par le paquet 50 : 58 lots [V]
58 commits « Portal traces of the merge of NN (c18t) » dans `072d4edc35..c2c13c9a77` : 02 à 09, 11 à 21, 25, 26, 27, 30 à 34, 36 à 40, 44, 46, 48, 51, 55, 58 à 70, 72, 73, 75, 80, 92, 93, N1, N2. Leurs branches n'ont plus aucun commit propre hors de l'intégration (de même 01 et 10, entrés avant).

### Finis, pas entrés : 45 branches [V]
Chaque sha ci-dessous est la tête de `eq/c18t-<nom>` (ou `eq/t18-<nn>`) sur le serveur, non ancêtre de l'intégration.

**Sur la base découpée (30 branches, 7 têtes à fusionner : 56, 52, 87, 90, 35, 47b, T18-01)**
- `rvm` (le découpage) `60fdc714900e6cd67753c3f2aad045548f0ac0f0`. Il contient 14 lots d'avant :
  - 28a `759ed8860dbca7f30485708f59322a17dac3885f` · 29 `77ed28e583bd0daf255606e03f574e21006d151c`
  - 42 `f99a20b64a2d2db2827751be5cc4f49ab338dfeb` · 45 `71782fe1c0048c6a2945818598644faeba7ed018`
  - 47a `f769f9c4553366e748f65b98636046f25972a412` · 71 `9026ef8c03d5eb6fc2b1fc92c8819934e7968835`
  - 76a `c77df5b2cb1be9a5074c9d1fc36e781f5e71ae78` · 79 `ccb8e315f08f219ba6d7ba5c33b3d86929efca41`
  - 81 `dafa43e7d9ebfd00bdcc6e0abeaeb636fa9f0c9d` · 91a `3f3aa45326c5ceb22aabddfbac554b12d5c9bc74`
  - n6 `4187fb741249307c797cf0efda5bd56a80cef593` · n7 `3623dd23f507a11f5d797800bc2ed8a0a23ef28d`
  - n8 `b9226922da06e3bd59ff6778da372669873a3e1c` · n9 `6ea050c98b9d80ebcac6f2cf6e1e19677e7c1df9`
- `base2` `9edabfe11a4084f69886eff555506a550c3596c1` = `rvm` plus :
  - 77 `ddd9353f46f50e3e742730028fc6a64966d38edc` · n4 `e3d959ff306c46bdddf3e80c9b6bbe6bd7c0716b`
  - n10 `6ff4194757a04455c2423ec61a16c0a7f46aa08d` · n12 `3acdcdc7ccf142643db94bccb048879a16823032`
- Têtes posées sur `base2` : 56 `46f94bc2e7c63bae5a8caaa689cba362646fbc49` (contient n11 `caa119e27fadcc6566d5d0328e1a8e5d7d1ecf6d` et 85) · 52 `b1527ddb9999da1fa8716c92846be969f81273c8` · 87 `98b844fcc5b49b4b0802d8952c0785fcbbb52c9c` · 90 `0350298f0c88f51c8ff07b06bbf344fdb3da5eb1` (contient 85 `fa6458892be7626ac6438b61afdb6908fc9d87ba`) · 35 `20ff69295ef3e5e7648869cfa71907e0c05ee058` (contient 23 `dbc33f185c1adb08c38109fc00d460b70377bc61`) · T18-01 `f0126e5775ea030d3f780167e17c147d153393a8`.
- Sur le découpage sans `base2` : 47b `a9e4f11618e81d88a0e1f713ecab6a04238c479e`.

**Sur l'ancien grand fichier, contenus dans aucune tête découpée (15 branches, 14 têtes)**
- 22 `44c1fc9cf7fd9b94d5d7ccd518af1cda36f9812d` · 43 `2ba5d785ab4b3a28bdbeeb7532e1154c958c6c2f`
- 50 `2db9f2dfaeebed6f4c8098ed49ce37dfc1722caf` · 53 `6b6473f69e47a569b76d42666c4cc3f01d29397a`
- 57a `67129b314266c7e8c47a79296bf20992fc43c9f8` · 74 `9c8854103126917dbeffdf2388c100a4b35c02ea`
- 78 `ccf940f55b249a5be52cf1ef76a91c3ef452d053` · 82 `8f0ee03fc1fe71c123030856a0ef4d8e36232f3c`
- n3 `4786426570052732041e12fcc5cdf8f2fa982e21` · n5 `e70fa390d211dd71d45be3faf858bb45b19957a2`
- 24 `f85ccacbfcdb6ad4132b01dea026755529b673ad` (contient 76b `11f556b495c7f5e8b60150f1093a72fb90159450`)
- T18-02 `e77317e08a4fb2fc1c93a6ecabd64c0bc44a9701` · T18-05 `4852fe96fb1a7e71e9791fef85ad00d48f7966bb` · T18-10 `70d285cd38c405dfdddffb82ff3feeba5243354e`

Autres branches hors intégration, hors compte [V pour les sha, N pour le sens] : `eq/c18t-r50` `171ceefef2` (réparations de clôture du paquet 50, dites reprises dedans : non vérifié commit par commit), `eq/c18t-ailleurs` `e0d85794f3`, `eq/c18t-doutes` `1e5c44a77d`, `eq/t18-zones` `740ac05f69`.

### En attente, jamais ouverts
- C18T : 28B, 41, 49, 54, 57B, 83, 84, 86, 88, 89, 91B (11 lots).
- Tour 18 : T18-03, 04, 06, 07, 08, 09, 11 à 18 (14 lots) ; fiches sur `eq/tour-18-fiches` `fc3ec6ab1c3539b12d20fc26e182de0ddd0b4224`.

### Écarts avec les notes du chef [V]
1. `RESTES-REPRISE.md` range une trentaine de lots sous « autres finis » sans dire qu'ils ne sont **pas entrés** : git les montre tous hors de l'intégration (liste ci-dessus).
2. Sept sha notés ne sont plus la tête de leur branche (la branche a avancé après le « fini », par des fusions de porte et des relectures) : 82 (noté 85878be76c), n5 (53a01c837a), 43 (d24bfdbd27), 81 (5e5765ab3d), 22 (683b919140), 78 (143d92790c), 53 (af000d4551). Les têtes vraies sont ci-dessus ; les sha notés existent et en sont des ancêtres.
3. Le sha de 56 manque dans `RESTES-REPRISE.md` (il est dans `EN-COURS.md`).
4. Les notes disent la CI 51654538706 « en cours » : elle est verte, et la CI 1245 aussi.
5. Les notes disent la nuit « à regarder » : elle est **rouge** (passage 47, run 51642375329).
6. Le bloc « Ce qui n'est pas vert » en tête d'`EN-COURS.md` parle encore du « paquet 10 » (672 captures) : périmé.
7. Les notes disent le lot 84 « libre d'abord » ; sa fiche dit « Après : 62, 83 » et 83 n'est pas ouvert.
8. Les fiches C18T ne sont **pas sur l'intégration** : elles sont dans `docs/lots/C18T-NN.md` de `eq/cherche-tri-2` (`7bb06313e776686b82f630ad7c5c6b3e0fc6ee3b`), et écrites pour le fichier d'avant le découpage.
9. `GestureBudgetTest` et `Zone3Round2Test`, « à ajouter » selon les notes, sont toujours absents de `scripts/bench/garde-classes.txt`.
10. Six tests dits instables manquent à `INSTABLES.md` : `Coquille2SeatTest`, `BenchTour1Test`, `RemixLeftThumbSeatTest`, `C18t13RemixSonSurPisteTest`, `C18t20LivePriseTest`, `BenchSeparationWaitTest`.
11. Coût de CHERCHE-18 RYTHME : 357,74 $ dans une note, « 320 $ » dans l'autre.

## 3. Ce qui reste

### Grosses : aucune sans tentative [N], aucune constatée
- **Tentées et entrées avec le paquet 50** : S20 (lot 21), C18-rythme-139 (lot 70), V1-001 à 003 (commit 2a62c4572, présent dans l'intégration [V]).
- **Tentées, pas encore dans l'appli** (19 à mon compte, incertain) : C18-rythme-224 (79) · C18-live-123 (23) · S10 (87) · trois graves du tuto Acid house et V1-256 (N11) · V2-001, 002, 003 (N12) · « Recaler » et `punch` (74 ; l'étirement natif n'est pas prouvé) · C18-rythme-220 et 465 (81) · trois graves du lot 78 · C18-remix-141 (28A) · C18-rythme-355 (82).
- Incertain : le compteur donné à Benjamin à 11:16Z disait « 1 grosse pas commencée » ; les notes ne disent ni laquelle ni quand elle a été prise.

### Moyennes, par lot (comptes des fiches [V sur les fiches], moitiés B incertaines)
| Lot | Sujet | Gênes | Attend (fiche) |
|---|---|---|---|
| 28B | calage et tempo, part du grand fichier | ≈ 6 + 3 restes de 28A | 14, 23, 28A |
| 41 | jouer en direct | 13 | 25, 35, 38 |
| 49 | Remix : revenir au bon endroit (+ le retour de C18-remix-89) | 13 | 11, 30, 36, 43, 45, 46 |
| 54 | pistes et messages | 10 | 44, 52, 53 |
| 57B | restes du grand fichier | ≈ 6 | 55, 56 ; derrière 28B, 91B |
| 83 | partir, s'arrêter, boucler | 12 | 77, 82 |
| 84 | écouter seul, chanson séparée | 9 | 62, **83** |
| 86 | courbes, effets, fin du morceau | 12 | 37, 85 |
| 88 | découper, poser un fichier, 3 et 5 temps | 12 | 87 |
| 89 | sons gardés et versions | 8 | **88** |
| 91B | clips du Live, part du grand fichier | ≈ 8 [N] ; 10 à ma lecture de la fiche | 90 |

Total C18T en attente : environ 110 à 115 (incertain à cause des trois moitiés).

Tour 18, 14 fiches en attente, 121 gênes (148 en fiche moins les 27 des fiches 01, 02, 05, 10), par rang d'importance du tri : T18-04 (9), 11 (9), 07 (9), 09 (10), 08 (11), 14 (10, tuto), 03 (6), 12 (11), 06 (9), 13 (8), 15 (8), 18 (6), 17 (9), 16 (6). Une part est « à rejouer d'abord » (28 sur les 18 fiches). Ce tri s'est fait par lecture du code, sans test.

Restes moyens dans des lots finis (une quarantaine, incertain) [N] : 85 (327 et 310 en partie ; 374, 378, 440, `normalizeAudioBody` ; non pris 375, 396, 441) · 87 (444 en partie, 423 non tenu) · 90 (137 en partie, 293 non pris) · 52 (C18-live-16 en partie, trois points hors liste) · 35 (trois vieilles gênes, bannière sur « Arrêter » en gros texte) · 47B (C18-live-118 en partie) · N11 (AIL-36 et V1-258 en partie, 2 moyens) · 56 (reste de V1-055, 3 moyens neufs) · T18-10 (4 gênes) · 23 (C18-remix-55, 66) · 76B (380) · 24 (C18-parcours-04 en partie) · T18-01 (prise unique non placée) · T18-02 (V2-015) · N12 (mesure à 5/4).

À part : 14 retours des testeurs que le tri propose de garder tels quels, sauf deux : V1-086 (contraire à une décision écrite : il faut une ligne datée du chef) et V1-057 (un mot, joint à 47B). Aussi AIL-23 et AIL-46 [N].

### Petites : environ 495, non réparées par consigne
Environ 80 dans les fiches C18 [N] et 415 des testeurs du tour 18 (`DETAILS.md` sur `eq/tour-18-fiches`).

## 4. Ce qui n'est pas vert

1. **Aucune réparation constatée.** Les 58 lots entrés et les 45 finis sont « tentés ». Les sièges de testeurs sont arrêtés (consigne du 24/12) ; le test sur téléphone de la dernière version Remix est attendu [N].
2. **Les grosses tentées sont presque toutes hors de l'appli** (§ 3) : tant que le prochain train n'est pas entré, l'appli de l'intégration les porte encore.
3. **Aucune tête finie ne se fusionne proprement dans l'intégration d'aujourd'hui** [V, essais `git merge-tree` en mémoire, aucune branche touchée] : toutes les têtes découpées, plus 24, 76b, T18-02, 05, 10, butent sur `remix/StemBoardRouter.kt` et `rhythm/KitAndPadSheets.kt` ; 43, 53, 57a (et 47a, 77, n4, n8 pris seuls) butent sur `padlive/PadLiveScreen.kt`. Propres pris seuls : 22, 50, 74, 78, 82, n3, n5, n11.
4. **Captures** : 859 périmées sur le paquet 50 (748 différentes, 111 sans référence), jamais regardées ; 274 captures de Pad Live sautées ; `real_instruments.png` [N].
5. **Juge du chantier** : 121 écarts neufs en dette (74 « vert sans rouge », 47 « rouge sans vert ») [N]. Le passe-droit daté qui les couvre **expire le 2026-12-25 à 23:59** [V, `EN-COURS.md`] : à la reprise, le morceau « traces » sera rouge tant que la dette n'est pas payée ou qu'une ligne neuve n'est pas datée.
6. **Nuit rouge** : passage 47 sur le code d'avant le paquet 50 : gel de l'écran principal 10 s après un démarrage à froid, téléphone simulé très chargé ; surcharge ou vrai défaut, pas tranché. **Aucune nuit n'a tourné sur le code du paquet 50** [V].
7. **Tests instables** : onze nommés dans les notes, six absents d'`INSTABLES.md` (§ 2) ; l'artefact des relances de la CI 1236 n'a pas été lu ; les « filtres » du paquet 50 n'ont été verts qu'au deuxième passage (1 rouge sur 4 118 au premier) [N].
8. **Bases et lots finis pas verts** [N] : `base2` (CountWordsTest ×2, C18t04LiveKeysTest, C18t25PartSheetTest, I18nCatalogTest) ; 52 (I18nCatalogTest, 17 clés) ; T18-01 (7 rouges hérités non rejoués) ; le découpage (515 classes non rejouées après son dernier commit ; version optimisée et téléphone non vérifiés) ; T18-10 (pré-vol recalé : siège de contrôle du tuto manquant) ; 35 (mention du self-test introuvable) ; 47B (garde et self-test non rejoués après son dernier mot) ; garde « langues » rouge sur plusieurs lots.
9. **Entrés avec un pré-vol recalé par leurs bases** [N] : C18T-04, 06, 09, 18, 80. Aussi `RepRestesCWordsTest.noFrenchWordIsDead`, `Coquille5BackFromNotesTest`, 23 tests sautés des filtres jamais examinés.
10. **Un défaut revient** : la protection de C18-parcours-04 (lot 24) fait revenir C18-remix-89 ; 24 ne doit pas entrer avant sa réparation (`RemixScreen.kt`, `songInUse`, lot 49) [N].
11. **Garde-fous incomplets** : deux classes absentes de `garde-classes.txt` (§ 2, écart 9) ; c'est exactement la cause de la CI 1243 rouge (pré-vol vert, CI rouge).
12. **Papiers périmés** : écarts 1 à 8 du § 2 ; une liste de décisions du 24/12 n'est pas encore dans `DECISIONS.md` [N].
13. **Audit du tour 18 incomplet** : vague 3 annulée, 346 fonctions sur 594 non jugées [N].
14. **Vieux restes** [N] : T17-33, 43, 55 ; promesses P099, P028, P120 ; « musique coupée à l'ouverture des sons » sans cause connue ; une trentaine de lignes « finition » du tuto ; LP-24 et LP-26 (téléphone) ; 4 mineurs de MARGE ; `incidents-lot.tsv` vide.

## 5. L'ordre de reprise

### Avant tout (dette, par des discussions, jamais le chef)
- a. Vérifier que le clone est complet (`git rev-parse --is-shallow-repository`), sinon `git fetch --unshallow` avant tout test.
- b. Payer ou redater la dette du juge (121 écarts, « Discussion B » des notes) : le passe-droit sera expiré.
- c. Ajouter `GestureBudgetTest` et `Zone3Round2Test` à `garde-classes.txt` (ils arrivent avec le lot 77).
- d. Rejouer la nuit sur la tête de l'intégration, pour savoir si le gel du passage 47 est un vrai défaut.
- e. Ranger les papiers : écarts du § 2, bloc « pas vert » d'`EN-COURS.md`, six instables.
- f. Amener les 25 fiches en attente sur l'intégration et les **récrire** : bases (têtes du § 2), et fichiers `Rvm*.kt` à la place de `RhythmViewModel.kt` (tableau « lot vers fichiers » de `docs/audits/ultra/c18t-rvm-rapport.md` sur `eq/c18t-rvm` ; pour les fiches T18, ce tableau n'existe pas : à faire).

### Le prochain train : deux étages (recommandé)
- **Train A, le découpage** : les 7 têtes découpées (56, 52, 87, 90, 35, 47b, T18-01), qui portent 30 branches. Le conflit sur `StemBoardRouter.kt` et `KitAndPadSheets.kt` se règle une seule fois, en entrant `rvm` puis `base2`. Seul le lot 74 a des commits propres dans l'ancien grand fichier parmi les lots hors découpage [V] : rien d'autre à porter.
- **Train B, les 14 têtes d'avant** : 22, 50, 78, 82, n3, n5 (propres aujourd'hui) ; 74 (à porter sur `RvmAudioEdit.kt`, conflit connu avec 85) ; 43, 53, 57a (`PadLiveScreen.kt` ; conflit connu 50 × N12) ; 24 avec 76b (quatre conflits connus avec `base2`, et **pas avant** la réparation de C18-remix-89) ; T18-02, 05, 10.
- Dette avant leur CI : b et c ci-dessus ; un siège de contrôle neuf du tuto pour T18-10 ; 53 seulement avec N11 (seul, il bloque un débutant au chapitre 2 d'un tuto) ; une ligne d'`I18n.AREAS` par zone `t18_NN` ; pré-vol sur la tête fusionnée ; les 859 captures en dernier.
- Raison des deux étages : le paquet 50 a demandé 39 portes pour 62 lots assemblés et 8 wagons décrochés ; le découpage débloque tout le reste et doit entrer sans attendre les cas tordus.

### Fichiers partagés entre lots en attente [V sur les fiches et le rapport du découpage]
- `ui/AppRoot.kt` : 49, 54, 83, 88, 89, puis T18-11, 13, 14, 15, 16, 17, 18. **Une seule file de 12 lots** (57B n'y touche plus si sa fiche récrite tient). La fonction `AppRoot()` pèse déjà 64 479 octets sur 65 535 permis [fiche 49].
- `session/SessionScreen.kt` : 41, 49, 54, T18-08 · `remix/StemBoardRouter.kt` : 49, 88, T18-15 · `remix/RemixScreen.kt` : 49, T18-15 · `rhythm/RhythmScreen.kt` et `acid/AcidScreen.kt` : 54, 88, T18-11, 12, 14 · `live/LiveScreen.kt` : 41, T18-07 · `PartIntents.kt`, `Scenes.kt` : 41, T18-08 · `remix/CutScreen.kt` : 49, T18-03, 11.
- Fichiers `Rvm` communs : 28B × 84, 91B · 41 × 54, 57B, 83 · 54 × 57B, 83, 88 · 57B × 84, 89 · 83 × 84 · 88 × 91B. Le lot 86 n'en partage aucun avec un lot en attente.
- Le reste de `RhythmViewModel.kt` (3 531 lignes : champs et façades) est voulu par 28B, 57B, 83, 84, 89, 91B : à la lettre de la règle, une seconde file (voir § 6, changement 2).
- Le tuto reste une seule zone : T18-14 seul, après N11.

### Les quatre premières ouvertures (recommandé)
1. **86** depuis la tête de 90 : moteur et fichiers `Rvm` à lui seul.
2. **41** depuis la tête de 35.
3. **28B** depuis la tête de 35 (elle contient 23 et 28A).
4. **88** depuis la tête de 87, dès que le train A est assemblé (il touche `StemBoardRouter.kt`, un des deux fichiers en conflit).
Ces quatre n'ont aucun fichier commun, à une condition : que la fiche récrite de 28B ne garde que des fichiers `Rvm` (à vérifier en la récrivant).

### La suite, chaque lot empilé sur les têtes finies qu'il attend
- **91B** après 28B et 88 ; il ouvre le relais T18-04, 06, 07, 08, 09, 12.
- **89** après 88 ; **49** après 41 et 88, sur la tête de 24 portée (il répare d'abord C18-remix-89), puis T18-03.
- **83** après 41 et 89 (il lui faut 82, à fusionner) ; **84** après 83 et 28B ; **54** après 41, 49, 83, 88 ; **57B** en dernier des C18T.
- File `AppRoot.kt` : 88, 89, 49, 83, 54, puis T18-11, 14, 17, 16, 18, 13, 15.
- **Lot technique recommandé** : découper `AppRoot.kt` comme on a découpé le grand fichier (deux heures pour celui-là [N]), dès qu'une tête contient 24 et 76b (seuls finis non entrés, hors têtes découpées, qui y ont des commits propres [V]). Faisabilité à faire dire par l'équipe dans sa première demi-heure ; sinon la file reste.
- Arrêt : quand tout est entré, prévenir Benjamin ; une version de test seulement sur son « go ».

## 6. La méthode

### Ce qui a fait gagner du temps
- Le relais (un lot part de têtes finies sans attendre leur entrée) : les dix places sont restées pleines.
- Le découpage du grand fichier : un fichier, une file ; 151 fichiers, des lots côte à côte.
- Couper un lot en deux (28, 47, 57, 91) pour ne pas laisser un grave derrière un fichier occupé.
- Décrocher un wagon plutôt que bloquer le train ; les bases communes déjà calculées (porte 32 : 3 min, contre 1 h 35 pour la 31).
- La relecture neuve et le siège de contrôle : deux graves attrapés avant l'entrée (N12, 74), et le blocage du lot 53 que le robot du tuto ne voyait pas.

### Ce qui en a fait perdre
- 39 portes pour un seul train ; six voisins hors train qui bloquaient ; le nœud des textes (57 zones de catalogue vides, faux partages).
- Un clone tronqué : fausse référence du juge, puis 121 écarts en dette ; un `--unshallow` lancé pendant des tests.
- Une classe absente de `garde-classes.txt` : pré-vol vert, CI 1243 rouge. Un job de CI coupé à sa limite de 15 min (CI 1240).
- Une machine jamais démarrée (lot 28A), un « fini » annulé par son auteur (N11).
- Des notes qui ne disent pas « pas entré », sept sha périmés, des fiches hors de l'intégration : ce point a dû tout revérifier par git.

### Cinq changements proposés (le chef range ; textes prêts à dater)
1. **État par git.** Raison : § 2, écarts 1 à 6. Texte : « État par git (date) : à chaque entrée de paquet et avant tout arrêt, une discussion (jamais le chef) tire de git le tableau des lots : entré, fini pas entré, en attente, avec la tête poussée de chaque branche. `RESTES-REPRISE.md` et le bloc « Ce qui n'est pas vert » d'`EN-COURS.md` se récrivent depuis ce tableau dans le même réveil. Un sha noté qui n'est plus la tête de sa branche se corrige. »
2. **Fichier de couture.** Raison : six lots en attente veulent le reste de `RhythmViewModel.kt`, pour une ligne ou deux chacun. Texte : « Fichier de couture (date, à l'essai) : ce qui reste de `rhythm/RhythmViewModel.kt` après son découpage peut être touché par plusieurs lots ouverts, seulement pour y ajouter un champ ou une ligne de façade, jamais pour changer une ligne existante ; la fiche le dit. C'est une exception voulue à « Un fichier = un seul lot ouvert ». Au premier conflit qui coûte plus d'un quart d'heure, retour à la file. »
3. **Fiches sur l'intégration, récrites après un découpage.** Raison : 25 fiches nomment un fichier qui n'existe plus tel quel, 11 ne sont que sur une branche de côté. Texte : « Fiches (date) : toute fiche de lot vit sur l'intégration (`docs/lots/`) dès la fin du tri. Un lot technique qui découpe ou renomme un fichier récrit, avant son « fini », les lignes « Fichiers » et « Après » de chaque fiche pas encore ouverte. »
4. **Clone complet.** Raison : la fausse référence du juge et sa dette. Texte : « Clone complet (date) : toute discussion de paquet, de juge ou de mesure commence par `git rev-parse --is-shallow-repository` ; sur « true », `git fetch --unshallow` avant le premier test, jamais pendant. `porte-paquet.sh` et le morceau « traces » refusent un clone tronqué. »
5. **Train par étages, branche gelée.** Raison : 39 portes, 8 wagons décrochés. Texte : « Étages (date, à l'essai) : un train de plus de 20 têtes se coupe en étages qui entrent l'un après l'autre, les bases communes d'abord. La branche d'un lot ne bouge plus dès que sa porte a commencé : une correction attend l'étage suivant. Toute classe de test notée « à ajouter » à `garde-classes.txt` y entre avant le pré-vol de l'étage. »

Non proposé comme règle, mais à trancher par le chef : la décision V1-086, et le sort des 14 « à part ».
