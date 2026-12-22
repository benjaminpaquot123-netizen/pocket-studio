# Plan des réparations (PREP-REPARATIONS, 2026-12-21)

Base lue : intégration `ccr-80af1a1b-mn0wec` à 32bd4b9ad. Audit de lecture : rien n'est réparé, aucun siège joué. « Fait » veut dire réparé et gardé, pas constaté par un testeur.

## 1. En bref

- **183 défauts ouverts** : 0 bloquant, 3 graves, 65 gênes, 115 détails. 89 sont des doutes (« ouvert (doute) ») : le lot commence par les rejouer, et une bonne part sortira « déjà fait » (3 des 4 vieux doutes sondés l'étaient).
- **27 fiches prêtes** dans `docs/lots/REP-*.md` : 26 lots et un micro-lot d'ouverture (REP-TEXTES-0). Aucun fichier n'est dans deux lots d'une même vague (prouvé par `verifie-fiches.py`).
- **Recommandation : 10 discussions, chef non compris : 8 lots et 2 discussions d'entrée** (chacune mène un paquet, l'un empilé sur l'autre). Environ 25 h après la fin de la vague du tour 17, 330 à 420 $.
- **Ce qui part tout de suite** : REP-TEXTES-0, puis les 10 lots de la vague 1, pendant que le tour 17 finit. Ils s'écrivent sur leurs branches ; rien n'entre avant la fin de cette vague de testeurs.
- **Le goulot** n'est pas le nombre de discussions : c'est la chaîne du tuto (5 lots l'un après l'autre) et l'entrée des paquets.
- Les 3 graves : T16-01 et T16-02 (partage du dernier chapitre du tuto, REP-BANC-SIEGES), T12-51 (« → Pad » : on ne voit pas où est parti le son, REP-PLANCHE). Ils entrent dans le premier paquet.

Relancer les contrôles :
```
python3 docs/audits/ultra/prep-reparations/verifie-fiches.py            # fiches contre plan, conflits, ordre
python3 docs/audits/ultra/prep-reparations/verifie-fiches.py selftest   # 10 fautes plantées, 10 vues
python3 docs/audits/ultra/prep-reparations/simule.py                    # comparaison 4, 6, 8, 10
scripts/bench/lots-ouverts.sh rep                                       # lots en cours : fichiers communs, branches réelles
```

## 2. Préfixes et preuves

A/ = `app/src/main/java/com/pocketstudio/app/` ; T/ = `app/src/test/java/com/pocketstudio/app/` ; B/ = `app/src/benTest/java/com/pocketstudio/bentest/` ; BT/ = `app/src/test/java/com/pocketstudio/bentest/` ; PM/ = `project-model/src/main/kotlin/com/pocketstudio/model/` ; TM/ = `project-model/src/test/kotlin/com/pocketstudio/model/` ; I/ = `project-model/src/main/resources/i18n/` ; RS/ = `project-model/src/main/resources/` ; U/ = `ui-components/src/main/java/com/pocketstudio/ui/` ; C/ = `engine/src/main/cpp/core/`.

Preuves complètes, dans `docs/audits/ultra/prep-reparations/` : `R1-tuto.md`, `R2-tuto-details.md`, `R3-instruments.md`, `R4-coquille.md`, `R5-morceau-export.md`, `R6-live-remix-moteur.md`, `R7-promesses-retours.md`, `R8-banc.md`. Défauts déjà faits, avec leur preuve : `DEJA-FAITS.md` (192 lignes) et les lignes « déjà fait » des R1 à R8.

## 3. Les lots

Durée = 15 min + 0,4 × minutes estimées par les lecteurs (mesuré : 5 à 19 min par défaut). Prix = 3 $ + 1,2 $ par défaut (mesuré dans `EN-COURS.md` : environ 7 $ pour 4 défauts, 1,5 $ par défaut dans un lot de 14). « Après » = lots qui tiennent un fichier commun et doivent être **entrés** avant l'ouverture.

| Vague | Lot | Sujet | Défauts | Durée | Prix | Après |
|---|---|---|---|---|---|---|
| 0 | [REP-TEXTES-0](../../lots/REP-TEXTES-0.md) | déclarer les 20 fichiers de textes neufs (`I18n.kt`) ; passer le fil de « Voir » après « → Pad » (T12-51) | 0 | 25 min | 4 $ | rien |
| 1 | [REP-COUPE](../../lots/REP-COUPE.md) | l'écran Remix et l'écran de découpe | 13 : 4 gênes, 9 détails | 135 min | 19 $ | rien |
| 1 | [REP-BANC-SIEGES](../../lots/REP-BANC-SIEGES.md) | le banc des sièges : ce que HumanTester fait et lit | 6 : 2 graves, 1 gêne, 3 détails | 135 min | 10 $ | rien |
| 1 | [REP-GUIDE](../../lots/REP-GUIDE.md) | le Guide | 6 : 3 gênes, 3 détails | 125 min | 10 $ | rien |
| 1 | [REP-ROBOT](../../lots/REP-ROBOT.md) | le robot de BenStudio Test | 6 : 4 gênes, 2 détails | 125 min | 10 $ | rien |
| 1 | [REP-PLANCHE](../../lots/REP-PLANCHE.md) | la planche des stems (Remix), l'import d'une chanson | 8 : 1 grave, 2 gênes, 5 détails | 120 min | 13 $ | rien |
| 1 | [REP-MIX](../../lots/REP-MIX.md) | la table de mixage, la feuille « Qui joue où », l'export du mixeur | 9 : 4 gênes, 5 détails | 115 min | 14 $ | rien |
| 1 | [REP-RVM](../../lots/REP-RVM.md) | RhythmViewModel : ses messages, ses garde-fous, et le projet illisible | 8 : 5 gênes, 3 détails | 115 min | 13 $ | rien |
| 1 | [REP-PARTAGE](../../lots/REP-PARTAGE.md) | la feuille Partager, le bilan d'export, Mes exports | 7 : 1 gêne, 6 détails | 110 min | 11 $ | rien |
| 1 | [REP-PADLIVE](../../lots/REP-PADLIVE.md) | Pad Live et ses défis | 10 : 2 gênes, 8 détails | 110 min | 15 $ | rien |
| 1 | [REP-TUTO-1](../../lots/REP-TUTO-1.md) | le tuto : ce que fait le chapitre (TutoController) | 7 : 7 gênes | 105 min | 11 $ | rien |
| 2 | [REP-MOTS](../../lots/REP-MOTS.md) | les mots coupés ou étrangers, le Live, les pistes audio | 11 : 2 gênes, 9 détails | 135 min | 16 $ | COUPE, GUIDE, MIX, RVM |
| 2 | [REP-ASSISTANT](../../lots/REP-ASSISTANT.md) | l'assistant « Fais-moi un morceau », Mes sons et les noms donnés d'office | 12 : 3 gênes, 9 détails | 120 min | 17 $ | rien |
| 2 | [REP-AIDE](../../lots/REP-AIDE.md) | les aides « ? », le projecteur, le glossaire | 8 : 1 gêne, 7 détails | 110 min | 13 $ | GUIDE, MIX, PARTAGE |
| 2 | [REP-BANC-SCRIPTS](../../lots/REP-BANC-SCRIPTS.md) | les scripts du banc des sièges | 4 : 4 détails | 105 min | 8 $ | rien |
| 2 | [REP-MORCEAU](../../lots/REP-MORCEAU.md) | le Morceau, la frise, le Rythme, les pistes audio | 7 : 3 gênes, 4 détails | 105 min | 11 $ | rien |
| 2 | [REP-TUTO-2](../../lots/REP-TUTO-2.md) | le tuto : ce que dit le panneau (TutoPanel) | 7 : 5 gênes, 2 détails | 105 min | 11 $ | TUTO-1 |
| 2 | [REP-TESTS](../../lots/REP-TESTS.md) | les tests qui tombent sans raison | 5 : 3 gênes, 2 détails | 100 min | 9 $ | rien |
| 2 | [REP-ECOUTE](../../lots/REP-ECOUTE.md) | l'écoute en direct et le moteur | 4 : 2 gênes, 2 détails | 90 min | 8 $ | rien |
| 2 | [REP-SYNTHE](../../lots/REP-SYNTHE.md) | la grille des notes, le synthé, l'acid | 6 : 1 gêne, 5 détails | 80 min | 10 $ | RVM |
| 3 | [REP-TUTO-3](../../lots/REP-TUTO-3.md) | le tuto : les textes des parcours | 8 : 3 gênes, 5 détails | 120 min | 13 $ | BANC-SIEGES, MIX, MOTS, TUTO-1, TUTO-2 |
| 3 | [REP-APPROOT](../../lots/REP-APPROOT.md) | la coquille : AppRoot et AppSpaces | 6 : 5 gênes, 1 détail | 115 min | 10 $ | AIDE, MIX |
| 3 | [REP-BARRES](../../lots/REP-BARRES.md) | les barres du haut et du pouce, Mes projets, le mot « morceau » | 7 : 1 gêne, 6 détails | 105 min | 11 $ | ASSISTANT, MIX, RVM, TESTS |
| 3 | [REP-ACCUEIL](../../lots/REP-ACCUEIL.md) | l'accueil et la bienvenue | 5 : 1 gêne, 4 détails | 80 min | 9 $ | rien |
| 4 | [REP-TUTO-4](../../lots/REP-TUTO-4.md) | le tuto : les gestes de « Fais-le pour moi » à revoir | 6 : 1 gêne, 5 détails | 95 min | 10 $ | ACCUEIL, AIDE, GUIDE, TUTO-1, TUTO-2, TUTO-3 |
| 5 | [REP-CAPTURES](../../lots/REP-CAPTURES.md) | les captures d'écran périmées | 1 : 1 gêne | 85 min | 4 $ | tous les autres |
| 5 | [REP-TUTO-5](../../lots/REP-TUTO-5.md) | le tuto : les finitions du panneau | 6 : 6 détails | 85 min | 10 $ | AIDE, BARRES, TUTO-1, TUTO-2, TUTO-3, TUTO-4 |

21 lots sur 26 dépassent les 90 minutes visées (jusqu'à 135). C'est assumé : graves et gênes seules demandent 62 minutes par lot en moyenne, les détails sont en fin de liste, et « rends la main » les coupe sans rien perdre. Quatre lots ont moins de 6 défauts (BANC-SCRIPTS, ECOUTE, ACCUEIL, TESTS), plus REP-CAPTURES qui n'a qu'une tâche : c'est la séparation des fichiers qui l'impose.

`StemBoardScreen.kt` et `RemixScreen.kt` : REP-TEXTES-0 d'abord (un paramètre facultatif, rien de visible), puis REP-PLANCHE pour l'un et REP-COUPE pour l'autre.

Doublons probables, comptés deux fois et toujours dans le même lot : T16-02 et T12-49, T18-STEM et L-R1, T12-85 et SEA-73. Une seule correction chacun.

Un seul propriétaire pour chaque fichier que tout le monde touche : `I18n.kt` = REP-TEXTES-0 ; `RhythmViewModel.kt` = REP-RVM ; `AppRoot.kt` et `AppSpaces.kt` = REP-APPROOT ; `TopBar.kt` = REP-BARRES ; `Spaces.kt` : aucun lot n'en a besoin, il reste libre pour le tour 17. `scripts/ci/shards.py` : REP-BANC-SIEGES, puis REP-TUTO-3.

Textes et captures, pour que dix lots ne se marchent pas dessus :
- chaque lot écrit ses textes dans son propre fichier `I/<langue>/rep_<lot>.json` (`tuto_repN.json` pour le tuto), déjà déclaré par REP-TEXTES-0 ;
- une clé devenue orpheline dans le json d'un autre n'est pas retirée par le lot : il la cite dans son « fini », et la discussion d'entrée lance `python3 scripts/i18n/purge-orphans.py` une fois sur le paquet fusionné, avant le pré-vol. D'ici là, le seul rouge admis dans un lot est `I18nCatalogTest.noTranslationIsLeftUnused`, et seulement pour ces clés-là ;
- les textes du tuto restent aux seuls lots tuto : la part tuto de REV-L1213 (japonais) et de T12-24 (arabe) est faite par REP-TUTO-3, avec les mots choisis par REP-PARTAGE et REP-MOTS ;
- aucun lot ne commite de capture (la comparaison de la CI ne bloque pas) ; REP-CAPTURES les refait toutes, en tout dernier.

## 4. Le tour 17

La vague TOUR-17-LIBRE joue le code 3cae7f63c. Règle : pendant une vague, rien n'entre dans l'appli ni dans le banc.

- **Partent sans l'attendre** : REP-TEXTES-0, les 10 lots de la vague 1 et 5 de la vague 2 qui n'attendent personne (ASSISTANT, TESTS, ECOUTE, MORCEAU, BANC-SCRIPTS). Les 4 autres (AIDE, MOTS, SYNTHE, TUTO-2) attendent l'entrée d'un lot de la vague 1, donc la fin de la vague de testeurs. Pendant la vague, les lots partent de la tête de `eq/rep-textes-0` (micro-lot testé, non entré), puis fusionnent l'intégration avant leur « fini ».
- **Attendent son tri** : REP-APPROOT, REP-BARRES, REP-ACCUEIL. Ce sont les fichiers de navigation, donc ceux que le tour 17 visera. Le tri ajoute ses défauts à ces trois fiches **avant** leur ouverture, jamais par message ; au-delà de 15 défauts, un second lot suit le premier.
- **Places gardées** : après la vague 1, il reste des places libres pour des lots `T17-…` neufs. Avant d'en ouvrir un : `scripts/bench/lots-ouverts.sh --libres <fichiers>`. Un défaut du tour 17 qui tombe dans un fichier d'un lot ouvert attend l'entrée de ce lot.
- **Un grave du tour 17** passe avant les vagues 2 et 3.
- Le tour 18 (300 sièges) ne part qu'une fois les réparations entrées, sur un commit nommé : sinon il re-trouve ce qui est déjà réparé.

## 5. Vagues et entrées

Ouverture **en continu**, pas par vagues fermées : une place se libère, le premier lot dont la colonne « Après » est entrée s'ouvre. Toujours deux par deux, 10 min entre deux paires (Maven Central répond 429 au-delà).

Ordre d'ouverture de la vague 1 : PLANCHE + BANC-SIEGES, puis GUIDE + MIX, RVM + PARTAGE, COUPE + TUTO-1, ROBOT + PADLIVE. Tant que le tour 17 empêche toute entrée, les deux places d'entrée servent à deux lots : les 10 lots partent d'un coup.
Ensuite, dès qu'une place est libre : ASSISTANT, TESTS, ECOUTE, MORCEAU, BANC-SCRIPTS (aucun prédécesseur), puis les autres selon « Après ».

Paquets de 3 lots au plus (P1 a en plus le micro-lot), dans cet ordre :

| Paquet | Lots | Pourquoi là |
|---|---|---|
| P1 | REP-TEXTES-0 (seul ou en tête), REP-PLANCHE, REP-BANC-SIEGES, REP-GUIDE | les 3 graves d’abord |
| P2 | REP-MIX, REP-RVM, REP-PARTAGE | ils libèrent 6 lots |
| P3 | REP-COUPE, REP-TUTO-1, REP-ASSISTANT | libère MOTS et TUTO-2 |
| P4 | REP-TESTS, REP-ECOUTE, REP-PADLIVE | libère BARRES |
| P5 | REP-AIDE, REP-ROBOT, REP-SYNTHE | libère APPROOT |
| P6 | REP-TUTO-2, REP-MOTS, REP-MORCEAU | libère TUTO-3 et ACCUEIL |
| P7 | REP-BARRES, REP-APPROOT, REP-BANC-SCRIPTS | après le tri du tour 17 |
| P8 | REP-TUTO-3, REP-ACCUEIL |  |
| P9 | REP-TUTO-4 |  |
| P10 | REP-TUTO-5 |  |
| P11 | REP-CAPTURES | seul, après tout le reste, tour 17 compris |

- Les lots `T17-…` prennent une place dans P7 et après, ou un paquet à eux s'ils portent un grave.
- Un lot en retard ne retient pas son paquet : il passe au suivant, sauf s'il est dans la colonne « Après » d'un lot du même paquet.
- Deux paquets à la fois, **empilés** : le paquet k+1 est construit sur la tête du paquet k. Si k est rouge, k+1 est reconstruit après sa réparation. `scripts/bench/entree-paquet.sh` refuse un paquet qui ne contient pas la tête de l'intégration : k+1 passe son pré-vol pendant la CI de k, et n'entre qu'après lui.
- Chaque paquet : fusion de l'intégration du moment, purge des clés orphelines, `garde-transverse.sh`, `:project-model:test`, classes de `garde-classes.txt`, puis CI. Vérifier que la CI est bien partie (un oubli a déjà coûté 2 h).
- Un rouge revient à la discussion qui a écrit le lot, avec l'extrait : on n'archive un lot que paquet vert.

Vérification de fin, avant toute BenStudio Test :
- [ ] siège de contrôle du tuto, reporté par le mode boost du 2026-12-22 (REP-TEXTES-0 et lots REP-TUTO).

## 6. Combien de discussions ?

Calcul par `simule.py`, une prévision et pas une mesure. Hypothèses : durées des fiches, entrée d'un paquet 90 min (mesuré : pré-vol 21 à 25 min, CI 35 à 67 min), 35 % des paquets rouges une fois (hypothèse, plus douce que le passé), 90 min pour réparer, graves d'abord. Heure 0 = fin de la vague du tour 17, sans compter l'avance prise pendant qu'elle joue. Le chef ne travaille pas lui-même : chaque entrée occupe une discussion, comptée dans le total.

| Discussions | dont lots | Tout fini | Hors tuto et captures | Avec 6 lots du tour 17 | Prix | Fichiers en conflit |
|---|---|---|---|---|---|---|
| 4 (1 entrée) | 3 | 29 h | 19 h | 32 h | ~345 $ | 0 |
| 6 (2 entrées) | 4 | 26 h | 15 h | 27 h | ~355 $ | 0 |
| 8 (2 entrées) | 6 | 27 h | 17 h | 26 h | ~355 $ | 0 |
| **10 (2 entrées)** | **8** | **24,5 h** | **14 h** | **25 h** | **~355 $** | **0** |

**Réponse recommandée : 10.** Deux vérités à ne pas cacher :
- de 6 à 10, le gain n'est que d'une à deux heures, dans la marge d'erreur du calcul : le tuto se fait à la file, et les paquets entrent un par un ;
- 10 ne coûte pas plus cher (mêmes lots, mêmes paquets) et n'ajoute aucun conflit de fichier. Il sert surtout maintenant, pendant que le tour 17 ferme la porte : 10 lots s'écrivent en même temps au lieu d'attendre.

Le levier qui compte plus que le nombre : la deuxième discussion d'entrée (28 h avec une seule, 24,5 h avec deux, à 10 discussions). Quand il n'y a plus de lot ouvrable, on ne remplit pas les places pour les remplir.

**Prix prévu** : lots 296 $ + REP-TEXTES-0 4 $ + 11 à 14 paquets à environ 4 $ (hypothèse) + 4 réparations à 1 à 5 $ (mesuré 0,90 à 4,71 $) : environ 355 à 365 $, fourchette 330 à 420 $. Hors lots du tour 17. Les doutes qui sortent « déjà fait » le feront baisser.

**Si le quota serre** : la décision du 2026-12-11 (`docs/DECISIONS.md:2018`) ne réparait que bloquants et graves. Ce plan prépare tout, dans l'ordre graves, gênes, détails. S'arrêter après les gênes : 24 lots, environ 154 $ au lieu de 296 $ (REP-BANC-SCRIPTS et REP-TUTO-5 n'ont que des détails). Recommandé : tout faire, parce que rouvrir plus tard 24 discussions pour les mêmes fichiers repaierait leur lecture d'arrivée.

## 7. Tests rouges

Trois graves ouverts, deux prouvés en rouge. Ces commits sont dans la branche `eq/prep-reparations` et annulés juste après, pour ne pas laisser la base rouge ; la fiche dit de commencer par `git cherry-pick <sha>`.

| Défaut | Commit rouge | Test | Rejoué |
|---|---|---|---|
| T16-01 (REP-BANC-SIEGES) | `644734a0cc7eca291b5987f32be73d6aee9ed72d` | `T/human/BenchShareMenuPicksTest.kt` | rouge pour la bonne raison ; c'est un siège : l'ajouter à `KNOWN_SKIPS`, daté, dans le même commit |
| T12-51 et T12-57 (REP-PLANCHE) | `e61df7f34459c92955cdd51d4422c6d339c5cff0` | `T/remix/BoardAnswerInSightTest.kt` (100 et 130 %) | rouge pour la bonne raison |
| T16-02 (REP-BANC-SIEGES, doute) | aucun | la durée et l'écran d'arrivée ne se rejouent pas en 15 min | à faire par le lot |

Rouges courts (15 min au plus) repérés, à écrire par leur lot : T12-12, T12-11, RET-326, RET-327 (TUTO-1) ; T12-74, T12-41 (MIX) ; SONS-31 (RVM) ; DIALOG-136 (PARTAGE) ; L-R3 (PADLIVE) ; DIALOG-51 (PLANCHE) ; TUTOA-48 (GUIDE) ; V25-07, L-B2, L-B4a (ROBOT) ; L-T8 (SYNTHE) ; T12-25, LP-74, DIALOG-117, REV-L1209 (ASSISTANT) ; L-M1, REV-L530 (MORCEAU) ; DIALOG-97 (MOTS) ; TUTOB-63 (BARRES) ; TUTOA-62 (TUTO-3) ; SEA-73, T12-85 (ACCUEIL).

## 8. Décisions prises (option recommandée, le chef peut les renverser avant l'ouverture)

- DIALOG-61 : le message dit où il agit, sans jamais changer la partie choisie.
- T12-17 : la tonalité en cours est marquée. L-M10 : « morceau » partout, « Mes projets » reste le nom de l'écran.
- T12-81 : renommer au moment du partage n'entre pas dans « Annuler ». REV-L1074 : premier pad libre gardé, plus « Changer de pad ».
- T12-45 : éclaircir le texte seulement. T15-R12 : garder le passage, changer seulement la source.
- TUTOB-66 : à fermer si le chef confirme que le choix libre est voulu.
- Lots tuto : pas plus de 2 langues de textes neufs par défaut (2026-12-08) ; `tuto-sweep.sh` complet avant chaque entrée.
- TUTOB-41 et TUTOB-35 : le défaut principal est fait, le lot n'a que le reste.

## 9. Hors des lots

**Au téléphone de Benjamin (ne se tranche pas sur Linux)**
- Graves à réécouter : V25-03 (jamais reproduit sur Linux, critère dans `docs/audits/ultra/lot-r2bis/V26-10.md`) ; L-R7 côté appli (corrigé dans la BenStudio Test v37.7 livrée le 2026-12-18).
- Son et latence : SON-2, SON-4, SONS-207 à 231, T10-LOFI, T10-OPENSL, T10-PAD6, T4-26, T5-Fc-31, B10, D3, D17, G13, REV-L1049, L1117, L1268, L1274.
- Écran et gestes : T5-PREMIER-ECRAN, R205, R206, T12-42, L-B3, L-M8 (vu rouge en v20-1, à revoir), durée de T16-02, passes TalkBack.
- Retours et promesses à cocher par lui : RET-43, 206, 207 à 223, 225 à 231, 319, 320, 322 ; PROM-31, 33 à 36, 38, 39, 41 à 43, 47, 49, 59, 68, 69, 98, 104, 117, 123.

**Pas de lot, avec la raison**
- PROM-107 (découper `AppRoot.kt` et `RhythmViewModel.kt`) : après toutes les réparations, sinon il bloque tout le monde.
- REV-L1072 : une idée de 3 h, pas un défaut. L-C9 : après son-styles-v2, reporté. REV-L1115 (retrouver un Remix mis dans le projet) : l'import a été refait depuis (PROM-116), à constater au téléphone.
- REV-L1108 (boutons du bas du Live sur une rangée) : le Live a été refait depuis ; à regarder sur une capture, puis lot seulement si c'est encore vrai.
- REV-L617 (volume de hard techno, neurofunk, riddim, acidcore) : se mesure au rendu puis à l'oreille ; une discussion de mesure, pas un correcteur.
- CMA-82 : doublon de LP-25. PROM-122 : réglé par le balayage du tuto de REP-TUTO-1.
- **Thèmes « contourné » du tour 16** (`prep-reparations/R1-tuto.md:52-69`), gardés au rapport sans réparation par la règle du tri du tour 16. Tous « ouvert (doute) » : la grille ou les accords qui sautent de 50 à 100 px quand la consigne change ; le panneau qui cache ce qu'il faut toucher ; la flèche « ← » de la liste des styles placée ailleurs ; les noms arabes du tambourin et du shaker ; « Mesure 2 » demandée sans être dite ; « Je le fais » et « Montre-moi » sans effet visible ; cas isolés (rangées de 8 px, cases sans numéro, « 0 sur 8 »). Recommandé : si le tour 17 les revoit, un lot tuto après REP-TUTO-5.

**Abandonnés ou sans objet**
- Voulu ainsi : T12-59, T12-60 (F046), T12-77 (`A/export/ShareSong.kt:75-78`), T12-54 (`A/ui/AppRoot.kt:4161-4165`), T12-03 (`DESIGN.md` principe 14), REV-L1242.
- Contredit une décision : T12-22 (C09), T12-23 (`DECISIONS.md:783`), T12-72 (`DECISIONS.md:745` et 1714).
- N'existe plus : DIALOG-49, BANC-4 (pas de russe), REV-L1093, REV-L1214.
- Autres, raison dans R1 à R8 : MISC-14, L-M3, LP-15, L-B9, F041, R30, R42, R43, RET-42, RET-303, RET-304, REV-L1066, L1134, L1204 à 1206, L1259 à 1275, PROM-2, 4 à 11, 13, 15 à 22, 44, 53, 64, 70, 86, 89 à 91, 94, 101, 129, 130.

**Notes périmées à corriger par le chef** : `EN-COURS.md` l. 740 (écrans lents) et l. 745 (A2, A8, A9 dits restants) alors que les commits sont dans l'arbre ; des lignes « bloqué » déjà réglées dans les rapports UI-RESTES, TUTO-ECRANS et BENTEST-V16 (détail dans R5 et R8).

## 10. Risques

1. **Rouge sur un test d'une autre zone** : c'est la cause la plus fréquente des paquets rouges (I18nCatalogTest, KoreanRegisterTest, tuto en arabe). Parade : `garde-transverse.sh` dans chaque fiche, et `:project-model:test` en entier.
2. **Fiche trop étroite** : un fichier oublié fait dire « bloqué ». Les tests anciens touchés viennent d'une recherche de texte, la liste peut manquer un nom. Le chef vérifie avec `lots-ouverts.sh --libres` avant de réécrire la fiche.
3. **Doutes déjà faits** : 89 lignes. Un test vert d'emblée ferme la ligne ; il ne faut rien « réparer » pour rien.
4. **Branches parties d'une base non entrée** pendant le tour 17 : la base n'ajoute que des noms de fichiers à une liste et un paramètre facultatif sans effet, le risque est faible ; tout lot fusionne l'intégration avant « fini ».
5. **Chaîne du tuto** : un lot tuto rouge retarde tous les suivants. Ne jamais en ouvrir deux.
6. **Paquets empilés** : un rouge en bas oblige à refaire celui du dessus. Au-delà de 2 rouges de suite, revenir à un paquet à la fois.
7. **Le tour 17 peut trouver un grave** dans un fichier d'un lot ouvert : on attend l'entrée du lot, on ne modifie pas sa fiche en route.

## 11. Ce qui n'a pas pu être vérifié

- Les défauts ont été jugés en lisant le code, les tests et l'historique. Seuls les deux tests rouges du § 7 ont tourné. Aucune CI, aucun self-test du banc, aucun siège, aucune écoute.
- « Déjà fait » : sondage de 12 lignes sur les 165 premières, une seule est tombée (SONS-01, dont le test est `@Ignore` ; elle est rouverte dans REP-TUTO-3). Le reste peut cacher un ou deux cas semblables.
- « Déjà fait » par lecture seulement, sans test qui les nomme : L-T5, « Notes fantômes », TUTOB-49, TUTOB-65, CAP-AIDE, CAP-PLACE, L-B4(c), PROM-112, REV-L691, L1111, L1137, L1197, L1199.
- La justesse des mots (T12-24, T12-26) demande un lecteur de chaque langue. Les défauts d'affichage à 130 % ne se tranchent que sur capture.
- RET-326 et RET-327 : le geste exact de Benjamin n'est pas connu ; le code permet le saut.
- Les instables (REP-TESTS) n'ont pas été reproduits. Les 316 captures périmées viennent d'une CI du 2026-12-17.
- `pre-vol.sh rep <zone>` : essayé dans une copie jetable jusqu'aux contrôles du rapport et de la relecture, acceptés ; son passage complet avec le SDK Android n'a pas été mené.
- `verifie-fiches.py` ne voit pas : un fichier oublié dans une fiche, une phrase d'acceptation fausse, un conflit de sens entre deux lots sans fichier commun, un nom de test juste mais hors sujet.
- T12-38 : le message d'annulation ne s'affiche qu'en Simple (`A/ui/AppRoot.kt:3129`) ; le cas Pro reste à trancher.
- Durées et prix : modèle tiré des coûts passés, pas une mesure. Le prix d'une discussion d'entrée est une hypothèse.

**Ce qui n'est pas vert** : les 3 graves (T12-51, T16-01, T16-02), les 4 instables de REP-TESTS côté CI, les 316 captures périmées.

## Relecture neuve

Faite le 2026-12-21 par un sous-agent qui n'avait rien écrit, sur f63b5867b. Corrigé depuis :
- T12-51 ne pouvait pas être fini par REP-PLANCHE sans un fichier de REP-COUPE : le fil est posé par REP-TEXTES-0 ;
- les fiches disent maintenant d'où partir pendant le tour 17, donnent l'appel exact du pré-vol, son rapport et sa relecture, le pré-vol « textes » et le seul rouge admis ;
- « demander au chef et attendre » contredisait `CLAUDE.md` : un seul message, à la fin ;
- REP-PARTAGE et REP-MOTS avaient des textes du tuto dans leur zone : retirés ;
- 34 numéros des tours 9 et 11 n'avaient aucun statut : ajoutés à `DEJA-FAITS.md` avec leur test (F084 et F086 : un rapport seulement) ;
- cinq contrôles de plus dans `verifie-fiches.py`, chacun avec sa faute plantée.

Ces corrections ont repassé les contrôles automatiques, pas une seconde relecture.

## 12. Les 183 défauts ouverts

La phrase d'acceptation et l'endroit sont coupés ici ; la version complète est dans la fiche du lot et dans le rapport cité.

| ID | Statut | Gravité | Lot | Phrase d'acceptation | Où, preuve | Rapport |
|---|---|---|---|---|---|---|
| T12-51 | ouvert | grave | REP-PLANCHE | Tableau des pistes, « → Pad » : je vois tout de suite un message qui dit où est le son, et je peux y aller (Simple et Pro, 130 %) | Le son va sur un pad live et le message le dit (« … est sur le pad live N », A/remix/StemBoardRouter.kt:389-401), mais tout en bas de la carte qui … | R6 |
| T12-57 | ouvert | gêne | REP-PLANCHE | Tableau des pistes, « → Piste » : le message et « Voir » sont visibles sans défiler (360 dp, 100 et 130 %) | Le message dit où (35e428573, TrackSendSaysWhereTest) mais reste sous le bord : A/remix/StemBoardScreen.kt:724-736, dernière ligne de la carte. … | R6 |
| T15-R13 | ouvert (doute) | détail | REP-PLANCHE | « → Piste » range la piste de batterie au nom de son stem, pas sous « Voix » | siège Ic, tour 15 ; chemin dans StemBoardRouter.kt, à trouver | (reste) |
| T12-86 | ouvert | détail | REP-PLANCHE | Le chemin donné existe dans mon mode : « Ritmo » en espagnol simple, « Diğer » en turc. | A/remix/StemBoardRouter.kt:611 dit « Sons › Batterie » quel que soit le mode (I/es/f53.json:6) ; même chemin dans I/es/nav.json … | R3 |
| T15-R5 | ouvert | détail | REP-PLANCHE | « Découper la voix en phrases » pose sur les pads 9 à 16 inoccupés et dit quels sons de réserve sont remplacés | voulu : PM/RemixVoice.kt:16 (`padIsFree`) ; il ne manque que la phrase | (reste) |
| L-R6 | ouvert (doute) | gêne | REP-PLANCHE | Après une séparation en nouveau projet, même après plusieurs Simple ↔ Pro, je retrouve en Simple un bouton clair vers mes pistes séparées | Point B4 de docs/audits/ultra/TRI-RETOURS-1214.md:49-52 : son test rouge `StemsSurviveModeSwitchTest` n'a jamais été écrit (nom présent dans le seul … | R6 |
| DIALOG-51 | ouvert | détail | REP-PLANCHE | À l'import, le choix du tempo ne s'affiche que si celui de la chanson diffère de celui du morceau ; destination en espagnol naturel | A/remix/SongImportSheet.kt:69-77 : les deux choix apparaissent dès que `info.bpm > 0`, même égaux. La moitié « espagnol » est bonne … | R6 |
| REV-L1074 | ouvert (doute) | détail | REP-PLANCHE | Tableau du Remix : « → Pad » me laisse choisir le pad | A/remix/StemBoardRouter.kt:655, 795 prend le premier pad libre ; choix voulu ou non : à trancher ; zone de R6 | R7 |
| T12-52 | ouvert | gêne | REP-COUPE | Chanson dans le morceau, 360 dp, 130 % : je trouve les haut-parleurs de chaque piste séparée sans chercher | A/remix/RemixScreen.kt:868-881 : les lignes `stem_mute_N` viennent après le placement, la mesure de départ et « Vers le pad ». Les tests les … | R6 |
| T15-R8 | ouvert (doute) | gêne | REP-COUPE | En espagnol, « Ajustar al tempo » dit ce qu'il fait, et on voit si c'est déjà calé | A/remix/RemixScreen.kt:832-833 (`followTempo`) | (reste) |
| T15-R14 | ouvert (doute) | gêne | REP-COUPE | Dans la découpe, « ← » ferme au premier appui ; « Coupée » ne s'affiche pas quand rien ne joue | siège Hb ; A/remix/CutScreen.kt | (reste) |
| T15-R7 | ouvert (doute) | détail | REP-COUPE | Remix : une même chanson affiche des longueurs qui concordent (pas « 8 mesures », « Batterie · 10 » et « 4 mesures » pour 19 s) | sièges Ic, Gb ; A/remix/RemixScreen.kt et CutModel.kt | (reste) |
| T15-R10 | ouvert (doute) | détail | REP-COUPE | La case Remix lancée montre qu'elle attend la mesure, et ne revient pas de « prête » à « vide » après l'envoi au Live | siège Hc ; A/remix/RemixViewModel.kt | (reste) |
| T15-R11 | ouvert (doute) | détail | REP-COUPE | Aucune phrase ne nomme « Drop 2 » quand le morceau n'a pas cette partie | siège Hc ; A/remix/, à trouver | (reste) |
| T15-R12 | ouvert (doute) | détail | REP-COUPE | Dans la découpe, changer de stem garde mon bout choisi | A/remix/CutModel.kt:189 (`stemCuts`), CutScreen.kt:636-637 ; recommandé : garder le passage, changer seulement la source | (reste) |
| T15-R16 | ouvert (doute) | détail | REP-COUPE | Si la voix coupée reste coupée dans le nouveau projet, l'écran le dit | voulu : A/remix/RemixViewModel.kt:115 (`heardFor`) ; une ligne à l'écran suffit | (reste) |
| T15-R2 | ouvert (doute) | gêne | REP-COUPE | Découper depuis un projet ouvert ne coupe pas le son des autres parties | réglé depuis la bibliothèque (A8, CutFromLibraryLeavesSongTest) ; chemin « dans le projet » non lu | (reste) |
| DIALOG-20 | ouvert (doute) | détail | REP-COUPE | En portugais du Brésil, police 200 %, petit téléphone : le bouton du Remix et la phrase juste au-dessus se lisent en entier. | Bouton : fait (A/remix/RemixScreen.kt:507, 545, deux lignes et mots entiers ; T/remix/RemixThumbWordsTest.kt). Phrase à moitié cachée derrière le … | R4 |
| CMA-01 | ouvert (doute) | détail | REP-COUPE | Découpe en arabe, 130 % : le bouton de mode et « Écouter le bout … » se lisent en entier | Corrigé pour fr et pt-BR (A/remix/CutScreen.kt ~722-726, ~783-792 ; 716da1714, fdfc395ea ; CutBigTextTest, CutBoutBigTextTest) ; l'arabe, où le … | R6 |
| CMA-07 | ouvert (doute) | détail | REP-COUPE | Sur la Découpe, les chiffres de la règle des temps se lisent sans repère collé dessus | Les barres blanches du bout partent sous la règle (A/remix/CutWave.kt:443-445, `top = ruler`) : elles ne touchent plus les chiffres. Reste le trait … | R6 |
| SONS-12 | ouvert (doute) | détail | REP-COUPE | Sur la Découpe, la pastille « REC · Noter · ⋯ » ne couvre aucun bouton | `Retours.keepClear` (A/retours/Retours.kt:82) n'est renseigné que par Pad Live (A/padlive/PadLivePages.kt:64-67). À proposer en abandon : Benjamin ne … | R6 |
| T16-01 | ouvert | grave | REP-BANC-SIEGES | Au banc, je choisis une appli dans le menu de partage : le dernier chapitre se coche | T/human/HumanTester.kt:1651-1654 : toucher une appli écrit une note, sans appeler `ShareSent.picked()`, que l'appli attend depuis SHARE-1 (acb15a7e8 … | R1 |
| T16-02 | ouvert (doute) | grave | REP-BANC-SIEGES | Un export du tuto finit en quelques secondes, sans rester à « 100 % » | Banc soupçonné, pas prouvé : incident T12-49 connu ; T/export/Tour9LongShareTest finit son export. Le temps réel d'encodage ne se mesure que sur … | R1 |
| T12-49 | ouvert (doute) | gêne | REP-BANC-SIEGES | Export d'un morceau de 8 pistes : le compteur ne reste pas figé à 100 % ; au banc, l'export finit en temps raisonnable | Tri du tour 16 : 8 sièges (TRI.md:13) et T16-02 « banc ? à prouver » (TRI.md:20, noté grave) ; aucun commit trouvé qui le règle (dernier sur l'export … | R8 |
| T12-50 | ouvert (doute) | détail | REP-BANC-SIEGES | Banc : après un geste, l'écran s'écrit sans avoir à taper « attends 5 » | Seul le premier écran est attendu (T/human/HumanTester.kt:688, :704 `firstScreen`) ; écran vide après un geste encore noté au tour 9 (t9-07, t9-27) | R8 |
| T12-48 | ouvert (doute) | détail | REP-BANC-SIEGES | Banc : la vue texte écrit chaque ligne une seule fois et dit les notes pointées | T/human/ScreenText.kt : seul le nombre de notes dessinées est dit (29449adb9), rien sur les pointées ; ligne doublée revue au tour 9, sortie … | R8 |
| T15-Ia | ouvert (doute) | détail | REP-BANC-SIEGES | Au banc, la feuille « Ta prise » arrive au bon coup, et « Écouter un exemple » du glossaire s'entend | siège Ia, tour 15 : banc soupçonné ; prouver sans banc, sinon le dire dans le « fini » | (reste) |
| T12-47 | ouvert | détail | REP-BANC-SCRIPTS | Banc : une commande autre que human-act lancée par un siège est refusée, ou signalée par la sortie de siège | scripts/bench/sortie-de-siege.py:11-12 ne regarde que les fichiers changés ; rien sur les commandes dans scripts/ ; tri-tour16/TRI.md:13 : 9 sièges | R8 |
| T12-88 | ouvert | détail | REP-BANC-SCRIPTS | Banc : `mesures.json` existe quand le siège écrit son rapport, et ses buts disent le même verdict que lui | scripts/human-tester.sh:70-79 : seat-metrics.py ne part qu'à la fin du lot (trap EXIT). L'écart de verdict n'est pas rejouable | R8 |
| T12-89 | ouvert | détail | REP-BANC-SCRIPTS | Banc : le self-test finit dans la limite du shell (10 min), ou reprend où il s'est arrêté | scripts/bench/selftest.sh : 4 passes Gradle enchaînées, sans reprise (seulement `--cas`) ; docs/AIDE-FUSIONS-TESTS.md:100 dit environ 40 min. … | R8 |
| T12-87 | ouvert (doute) | détail | REP-BANC-SCRIPTS | Banc : le premier « regarde » d'un siège répond en moins d'une minute | scripts/human-act.py:185 attend jusqu'à 900 s ; un banc absent est dit tout de suite (:178-184) et le démarrage est mesuré (HumanTester.kt:228), mais … | R8 |
| T12-41 | ouvert | gêne | REP-MIX | Quand j'ai choisi WAV, « Avancé » fermé ne dit pas « FLAC » ; il dit le format choisi. | A/mixer/MixerScreen.kt:756 : « FLAC » est toujours écrit, choisi ou non (seule la couleur change) | R5 |
| T12-44 | ouvert | gêne | REP-MIX | Export « Piste par piste » : l'aide nomme mes pistes et dit ce que je vais recevoir | A/mixer/MixerScreen.kt:830-833 : liste figée « (batterie, acide, synthé, remix) », quelles que soient mes pistes (voix, pistes audio et instruments … | R6 |
| T12-74 | ouvert | gêne | REP-MIX | « Qui joue où » ne cite que des pistes qui ont des notes ou un son dans la partie. | A/mixer/WhatPlays.kt:122-133 : seule l'acid vide est écartée ; un synthé vide est cité | R3 |
| T12-28 | ouvert (doute) | gêne | REP-MIX | En arabe, « L 30 » et « R 45 » se lisent dans le bon ordre et du bon côté du curseur. | A/rhythm/RhythmScreen.kt:1780-1784, A/mixer/AutomationCard.kt:328-329 : aucune marque de sens, alors que `ltrNumber` existe (PM/i18n/I18n.kt:455) … | R3 |
| T12-43 | ouvert | détail | REP-MIX | Si les bits changent quand je décoche « Piste par piste », un mot me le dit. | A/export/ExportOptions.kt:54-60 (`bitsFor` : 32 sans limiteur, sinon 24) : seul le résumé change, aucun mot | R5 |
| DIALOG-70 | ouvert | détail | REP-MIX | Simple, mixage d'une piste : le bouton qui coupe la piste dit ce que fait un toucher (« Couper » / « Remettre »), pas seulement « Son » / « Muet » | A/ui/MuteSolo.kt:54 (`tr("Muet") else tr("Son")`), posé par A/ui/AppSpaces.kt:703 | R4 |
| T12-45 | ouvert (doute) | détail | REP-MIX | « Plus de fichiers » dit qu'il mène au piste par piste. | Le sous-titre le dit (A/export/ShareSheet.kt:675, d95dde56f, 2026-10-23) mais il existait déjà quand le testeur a hésité ; l'option reste sous « … | R5 |
| DIALOG-110 | ouvert (doute) | détail | REP-MIX | Quand je vois un même réglage à deux endroits, il porte le même nom. | Plainte d'origine introuvable (seulement TRI-BASE.tsv:153) ; candidat : « Envoi vers la réverbe » (A/mixer/WhatPlays.kt:211) contre « réverbe %d %% » … | R4 |
| CMA-74 | ouvert (doute) | détail | REP-MIX | Dans le Mix simple, toutes les colonnes sont entières et alignées, « Sortie » comprise. | A/mixer/SimpleMix.kt:483 : « Sortie » fait 16 dp de plus que les pistes (l. 302, 375) ; la rangée défile (l. 260), une colonne coupée au bord est … | R4 |
| REV-L1153 | ouvert | gêne | REP-PARTAGE | Master Pro, cible « Club » pas atteinte : le bilan propose « Couper les infra-basses », et ce toucher monte le niveau (projet de test `enorme`) | le message existe (A/export/ExportBilan.kt:95-99, « moins fort que la cible ») ; la proposition n'existe nulle part (recherche « infra » vide dans A/ … | R7 |
| DIALOG-136 | ouvert | détail | REP-PARTAGE | Quand je touche l'aide de « Mes fichiers » (ancien « Mes exports »), elle dit où sont les fichiers et comment renvoyer ou supprimer. | A/export/MyExports.kt:146 : l'aide dit « Retrouver et partager » et l'endroit (`where()`, 128-129), rien sur supprimer. | R5 |
| T12-79 | ouvert | détail | REP-PARTAGE | Chaque cible montre son volume visé en chiffres, et la crête ne montre jamais un tiret sans explication. | Chiffres et explication présents sur les puces du Mix (A/mixer/MasterLoudness.kt:174-184) ; reste A/export/ShareSheet.kt:609-611 : « crête — dBTP » … | R5 |
| CMA-76 | ouvert (doute) | détail | REP-PARTAGE | Sur Partager, aucune image n'est collée au coin haut gauche (téléphone, 360 dp). | Rien trouvé dans A/export/ShareSheet.kt qui dessine une image à cet endroit, et aucun test ne le garde : une capture tranche. | R5 |
| T12-42 | ouvert (doute) | détail | REP-PARTAGE | « Plus récent d'abord » met le plus récent en haut, chacun avec sa vraie heure. | Tri fait : A/export/MyExports.kt:73, 82 (date décroissante, à la seconde). Heures toutes égales : sans doute l'horloge du banc … | R5 |
| REV-L1213 | ouvert (doute) | détail | REP-PARTAGE | Japonais : 小節, « ゴーストベース », リズム補正 et Plaits sont expliqués ; pas de champ « titre » qui gêne sous M4A/WAV | la virgule est réglée (A/tuto/TutoController.kt ~1291, `listedIn`) ; les mots n'ont pas été vérifiés | R7 |
| REV-L1225 | ouvert (doute) | détail | REP-PARTAGE | Feuille de partage : pas de vide d'environ 60 px sous les boutons | aucun commit trouvé ; la flèche sur « + Piste » est réglée (A/synth/TrackBar.kt:190) | R7 |
| T12-82 | ouvert | gêne | REP-PADLIVE | Défi ouvert, « Plus » ouvert, un pack chargé, 360×640 : les pads gardent une taille que le doigt touche (48 dp au moins) | A/padlive/PadLiveScreen.kt:357 : la hauteur gardée aux pads tombe à 0 dès que « Plus » est ouvert (`!more`) | R6 |
| L-R3 | ouvert | gêne | REP-PADLIVE | Si la pose du kit du défi échoue, « Les pads du défi arrivent… » disparaît | A/padlive/PadLiveRoute.kt ~83 : l'effet n'a pas `liveStarting` en clé ; Challenge.kt:161 reste sur Preparing quand `fillLiveStarter` échoue sans … | R6 |
| LP-55 | ouvert | détail | REP-PADLIVE | Quand ma prise du Live est gardée, « Écouter » et « Partager » sont dessinés comme des boutons. | A/padlive/PadLiveScreen.kt ~1124-1129 (`PerfLine`) : deux `TextButton`, du texte sans fond ni contour | R5 |
| LP-23 | ouvert | détail | REP-PADLIVE | Quand un défi est ouvert avec un projet à 150, je lis un seul tempo, ou le défi dit pourquoi il va moins vite (toutes langues, téléphone 360 dp) | A/padlive/Challenge.kt `ChallengePanel` (état prêt : `challengeBpm` borne à 80-120, affiché sans dire le tempo du projet) … | R6 |
| LP-25 | ouvert | détail | REP-PADLIVE | Dans Pad Live, le bouton des packs montre le nom du pack en entier (japonais, 360 dp, 130 %) | A/padlive/PadLivePages.kt ~187-207 : nom en `titleMedium`, `maxLines = 1`, points de suspension, aucun rétrécissement. F43PackButtonNamedTest ne lit … | R6 |
| LP-34 | ouvert | détail | REP-PADLIVE | Je peux renommer ma prise dans les réglages du pad (Pad Live). | Noms distincts : fait (A/padlive/PlayedTake.kt:198-201, fe37cf549). Renommer : rien dans A/padlive | R4 |
| LP-06 | ouvert (doute) | détail | REP-PADLIVE | Quand ma prise est rangée sur un pad, je lis le message en entier, sans lettre rognée à gauche. | A/padlive/PlayedTakeSheet.kt:104 : texte sans marge propre, posé sur toute la largeur (A/padlive/PadLiveScreen.kt:345) ; marge du parent et courbe … | R4 |
| LP-40 | ouvert (doute) | détail | REP-PADLIVE | Quand j'annule ma prise, « Ta prise est sur le pad B1 » disparaît tout de suite. | Le message ne s'efface qu'après 3,5 s (A/padlive/PlayedTakeSheet.kt:99-107) ; rien trouvé qui l'efface à l'annulation. Si confirmer prend plus de 3,5 … | R4 |
| LP-45 | ouvert (doute) | détail | REP-PADLIVE | Une prise d'une mesure dans Pad Live affiche la même longueur partout | Pendant la prise : mesures commencées (A/padlive/PlayedTakeSheet.kt:46) ; après : durée arrondie (A/padlive/PlayedTake.kt). Deux calculs, aucun test | R6 |
| LP-30 | ouvert (doute) | détail | REP-PADLIVE | Je ferme le défi : le panneau de droite de Pad Live redevient comme avant | Le code paraît bon (A/padlive/PadLiveScreen.kt:521-527, a2d12f953), mais aucun test ne ferme le défi pour vérifier le retour (PadLive1ReachTest ne … | R6 |
| T12-38 | ouvert | gêne | REP-RVM | Quand Annuler efface ma prise, le message dit « ta prise » et me montre ↷ pour la retrouver, 14 langues. | A/rhythm/RhythmViewModel.kt:11169, 13003-13021 : seulement « les pistes audio » ou « les notes » | R3 |
| REV-L680 | ouvert | gêne | REP-RVM | Un projet que l'appli n'arrive pas à lire n'est jamais écrasé, même si le mettre de côté échoue | A/rhythm/ProjectOpening.kt:46-58 : si `renameTo` échoue, un projet neuf s'ouvre sous le même id et la sauvegarde écrit dessus ; modèle … | (reste) |
| T12-02 | ouvert (doute) | gêne | REP-RVM | Quand je touche Annuler pendant un partage, il s'arrête et je reviens à l'écran d'avant. | A/rhythm/RhythmViewModel.kt:12722-12731 : la fenêtre se ferme tout de suite, le rendu est annulé. Mais aucun test ne le prouve : ExportLengthTest:68 … | R5 |
| T12-56 | ouvert (doute) | gêne | REP-RVM | Pad Live ne reste jamais sur « Préparation… » : il s'ouvre, ou dit pourquoi | L'état est toujours vidé (A/rhythm/RhythmViewModel.kt:2365-2397, `finally`), mais l'échec est muet (journal seul, l.2386-2393) et rien ne borne … | R6 |
| T12-69 | ouvert (doute) | gêne | REP-RVM | « Arrêter » pendant un enregistrement arrête l'enregistrement et la lecture d'un seul geste, comme annoncé. | ■ du haut arrête les deux ; mais arrêter par le bouton d'enregistrement (`recordTake`, A/rhythm/RhythmViewModel.kt:9801-9804, puis 9476) laisse la … | R5 |
| L-C3 | ouvert | détail | REP-RVM | Quand j'annule la suppression d'un favori, un autre favori ajouté entre-temps reste. | A/rhythm/RhythmViewModel.kt:10250 garde toute la liste et 10258-10262 la remet entière ; idem renommage l. 1659. Fenêtre : tant que l'avis est … | R4 |
| SONS-31 | ouvert | détail | REP-RVM | Quand je pose ou j'allonge une note sur une autre de même hauteur, elles ne se chevauchent pas (la première est coupée). | PM/Notes.kt:148 (`add`) et 118-128 (`merged` ne fusionne que même départ et même hauteur) ; A/rhythm/RhythmViewModel.kt:8230 … | R3 |
| T12-81 | ouvert (doute) | détail | REP-RVM | Exporter n'allume pas « Annuler ». | L'export travaille sur une copie (RhythmViewModel.kt:12310-12312) ; « Annuler » s'allume seulement si le partage renomme le projet … | R5 |
| REV-L1032 | ouvert | gêne | REP-GUIDE | Je change la langue dans les Réglages : le guide du morceau déjà ouvert se lit dans la nouvelle langue | PM/guide/GuideState.kt:54, 156 garde des textes bruts ; écrits par A/library/SoundLibraryViewModel.kt:1412, relus tels quels par … | R7 |
| TUTOA-48 | ouvert | gêne | REP-GUIDE | Quand un son n'a que des macros (« Petite pièce », « Croustillant », « Distorsion », « Sous l'eau »), sa fiche ne dit pas à la fois « Aucun effet » et « C'est la chaîne … | A/guide/TrackSheet.kt:298 et :329 ; PM/guide/GuideSheets.kt:104-111 (chaîne sans les cases vides) et :127 (nom du préréglage quand même) ; ces 4 … | R2 |
| T12-20 | ouvert (doute) | gêne | REP-GUIDE | Quand le guide me dit de toucher une partie, la partie est à l'écran et entourée (arabe, Mode simple, téléphone). | A/guide/GuideNav.kt:102 vise `part_play_0`, puis des replis ; aucun test trouvé qui prouve que la partie est amenée à l'écran | R3 |
| REV-L1037 | ouvert (doute) | détail | REP-GUIDE | Guide : « C'est fait » puis « Annuler » : la coche s'enlève, ou l'écran dit que cela ne s'annule pas | noté « voulu » dans REVIEW ; aucune comparaison trouvée dans A/guide/GuideViewModel.kt | R7 |
| REV-L1042 | ouvert (doute) | détail | REP-GUIDE | Guide, téléphone debout : la 3e option, « La fiche de la piste » et « Voir les couches » se trouvent sans chercher sous le pli | aucun correctif trouvé qui cite ce point | R7 |
| T12-21 | ouvert (doute) | détail | REP-GUIDE | Après « Continuer » dans le guide, l'ancien bandeau « Fait » ne revient pas (allemand). | Le toucher suivant le ferme : A/ui/AppRoot.kt:2804, A/ui/DoneBar.kt:107-121, test `frenchTheNextTouchLetsTheMessageGo` … | R3 |
| V25-07 | ouvert | gêne | REP-ROBOT | Robot, téléphone en police normale : avant de commencer, le robot dit à Benjamin quels tests demandent la grande police ; aucun ne passe gris sans avoir été annoncé | La recette citée (SEA-16) est retirée (226320ec9), mais d'autres passent gris en route : B/ScenariosTour10.kt:88 (mot « grand »), :534, :542, :564 … | R8 |
| L-B1 | ouvert | gêne | REP-ROBOT | Robot, « Remix » : chaque scénario de son écoute dans la durée, et un son qui s'éteint, saute ou baisse après son départ est noté rouge | B/ScenariosTour10.kt:134-144 : « sonne » et « crete » se contentent du premier instant de son (crête > 0,001 en 3 s) ; docs/lots/REMIX-SON-V377.md … | R8 |
| L-B2 | ouvert | gêne | REP-ROBOT | Robot, Découpe, « Boucle » : la boucle qui s'entend est notée verte ; une boucle qui continue après le second appui est notée rouge | Faux rouge établi par lecture : B/ScenariosRemix.kt:78 emploie « sonne », qui exige le transport (`playing` = `currentStep() >= 0` … | R8 |
| L-R7 | ouvert | gêne | REP-ROBOT | Le robot de BenStudio Test écoute la chanson assez longtemps pour entendre qu'elle s'arrête | docs/lots/REMIX-SON-V377.md:9-11 et « Hors zone » : lectures coupées à 0,3-6 s, pas de contrôle du niveau dans la durée ; `remix_boucle` faux rouge … | R6 |
| L-B4a | ouvert | détail | REP-ROBOT | Robot, rapport : la raison d'une fermeture de l'appli se lit en français, sans phrase anglaise d'Android | B/Reprise.kt:91 colle la description d'Android telle quelle ; seuls balayages et nettoyages sont traduits (:98) | R8 |
| L-B4b | ouvert | détail | REP-ROBOT | Robot, rapport : après un plantage, le journal de l'appli d'avant (applog-previous.txt) est joint | A/report/AppLog.kt:26-36 l'écrit ; aucun « applog » dans B/ | R8 |
| L-T8 | ouvert | gêne | REP-SYNTHE | J'écris une note trop courte sur une longue note pointillée : le pointillé reste, je vois qu'il faut l'allonger | A/synth/PianoRoll.kt:926-928 filtre par hauteur et début seulement ; depuis 9abe2d7f2 (TM/tuto/P01CLongNoteLengthTest) la note courte ne valide pas | R1 |
| CMA-34 | ouvert | détail | REP-SYNTHE | Dans une gamme à bémols, la grille et le clavier donnent le même nom à la même note (« Mi♭ » des deux côtés), toutes langues. | Grille : `harmony.noteName`, A/synth/PianoRoll.kt:1645, 1681-1683. Clavier toujours en dièses : A/synth/SynthScreen.kt:1068, A/synth/ScaleKeys.kt:99 … | R3 |
| SONS-39 | ouvert | détail | REP-SYNTHE | De 1 à 16 mesures, j'y arrive en trois touchers au plus (appui long ou choix direct), téléphone et tablette. | A/synth/PianoRoll.kt:477-488 : − et + d'une mesure à la fois, rien d'autre | R3 |
| MISC-12 | ouvert (doute) | détail | REP-SYNTHE | En Mode simple et à 200 %, je lis « Octave 4 » en entier, clavier flottant compris (360 dp). | « Octave : » n'existe plus dans AppRoot ; affichage par `OctaveControl` (A/synth/SynthScreen.kt:875-892, une ligne, sans retour), qui partage sa … | R3 |
| T10-Acid | ouvert (doute) | détail | REP-SYNTHE | Sur tablette couchée, l'écran Acid remplit la largeur, sans case géante ni texte coupé. | Code présent (A/acid/AcidScreen.kt:328-329, 476), aucun test en tablette couchée | R3 |
| SONS-45 | ouvert (doute) | détail | REP-SYNTHE | En chinois et en hindi, le lecteur d'écran dit un nom parlant pour la sous-basse. | Chaque curseur a un nom (A/synth/SynthScreen.kt:957, U/Components.kt:432) ; restent « Sub 贝斯 » (I/zh-CN/synth.json:213) et « Sub बेस » | R3 |
| T12-36 | ouvert (doute) | gêne | REP-MORCEAU | Après ✕ dans le champ du nom, le clavier est là et je tape tout de suite. | A/ui/NameField.kt:98-152 : ✕ vide le texte sans redemander le focus ; si le champ l'avait déjà, il a pu le garder. Aucun test sur ✕ trouvé | R3 |
| REV-L1155 | ouvert (doute) | gêne | REP-MORCEAU | Textes lisibles (contraste AA) dans le Morceau et les dialogues, tous modes | seuls Bibliothèque/Remix et Partage ont un test (BenchContrastRemixLibraryTest, Tour10CoquilleShareContrastTest) ; rien pour le Morceau | R7 |
| T15-Hb2 | ouvert (doute) | gêne | REP-MORCEAU | La feuille Tempo ne bouge pas sous le doigt pendant que je règle | siège Hb, tour 15 ; A/ui/TempoSheet.kt | (reste) |
| L-M1 | ouvert | détail | REP-MORCEAU | Sur téléphone déplié, le zoom et la hauteur des pistes passent en grand en même temps, et « Pistes hautes » change toujours quelque chose. | A/session/TimelineScreen.kt:611 (600 dp de haut) contre 984 (480 dp) ; 335-336 : à la hauteur maximale, « Pistes hautes » donne la même hauteur | R5 |
| T12-30 | ouvert | détail | REP-MORCEAU | Quand je tape un 4e chiffre au tempo, l'appli me dit qu'il est trop grand. | A/ui/TempoSheet.kt:77 ignore le 4e chiffre sans rien dire ; « Entre 40 et 300 » est toujours affiché et passe en ambre hors limites (234-242) | R3 |
| REV-L530 | ouvert | détail | REP-MORCEAU | « Versions du morceau » en japonais, allemand, néerlandais ou coréen : la date suit l'ordre de la langue (12/21 et non 21/12 en japonais) | A/record/SongVersionsSheet.kt:49 : `dd/MM HH:mm` pour toutes les langues ; « Mes projets » est déjà juste (A/projects/ProjectsScreen.kt:485-497). … | R7 |
| SEA-69 | ouvert (doute) | détail | REP-MORCEAU | Quand je compare Structure, Ligne du temps, la barre de lecture et « Mes projets », le nombre de mesures du morceau est le même partout. | Trois calculs séparés : A/session/SessionScreen.kt:182 et 520 (`barsOf`), PM/Scenes.kt:690 (`songBars`, arrondi au-dessus : Ligne du temps … | R5 |
| T12-25 | ouvert | gêne | REP-ASSISTANT | « Doublure » et « Texture » sont dans ma langue sur les pistes et le mixage, 14 langues. | PM/StarterWizard.kt:1506, 1514 ; absents de `DefaultNames.EXACT` (PM/DefaultNames.kt:31-46) et sans clé dans aucune langue. « Nappe 1 » et « Voix 1 » … | R3 |
| T15-Hb1 | ouvert (doute) | gêne | REP-ASSISTANT | « Changer le son » : le bloc « Nouveaux sons » n'arrive pas en retard et ne pousse pas la liste sous mon doigt | A/library/LibraryScreen.kt:593 ; vu à 258 px de décalage | (reste) |
| DIALOG-112 | ouvert | détail | REP-ASSISTANT | Assistant, étape style : les deux raccourcis du haut se reconnaissent comme des boutons (icône ou contour) | A/library/WizardScreen.kt:211-218 : deux TextButton sans icône ni contour | R4 |
| DIALOG-117 | ouvert | détail | REP-ASSISTANT | Boom bap, Lo-fi hip-hop ou Grime : si l'assistant dit « couplet sans accords », la liste dessous ne contient pas la piste d'accords. | PM/StarterWizard.kt:155 dit « sans accords » pour tout le rap, mais l. 2064 garde les accords au couplet quand ils sont la signature du style … | R4 |
| DIALOG-119 | ouvert | détail | REP-ASSISTANT | Quand l'assistant (Mode simple) présente la caisse claire, la définition donnée est celle de la caisse claire, pas celle du kick. | A/library/WizardScreen.kt:438-441 passe aussi le conseil à `PlainWordsLines` (A/library/PlainWords.kt:85-92), qui définit chaque mot rencontré : un … | R4 |
| L-C2 | ouvert | détail | REP-ASSISTANT | Avec TalkBack, le ■ de l'assistant dit quel son il arrête. | A/library/WizardScreen.kt:160 (« Arrêter l'écoute » seul, alors que ▶ a son nom l. 162). Seconde moitié faite : l'action de la poignée du clavier est … | R4 |
| DIALOG-11 | ouvert | détail | REP-ASSISTANT | Bibliothèque, packs, toutes langues : la phrase ne promet pas « d'un geste » alors qu'une confirmation suit | A/library/LibraryScreen.kt:481 « se supprime d'un geste » ; confirmation l.544-550 | R4 |
| LP-74 | ouvert | détail | REP-ASSISTANT | En coréen, quand je choisis 도레미, les notes s'écrivent 도, 레, 미 et non Do3. | PM/NoteNames.kt:14-22 : arabe et portugais ont leur table, le coréen tombe dans `else -> names` ; le réglage promet 도레미 (I/ko/audit1z56.json:18). Le … | R4 |
| L-B8 | ouvert | détail | REP-ASSISTANT | Tests de l'assistant : une étape (famille, style, choix) qui ne s'affiche pas rend le test rouge | T/session/Tour8NewPartShownTest.kt:57 et T/session/Tour8RepeatsHelpTest.kt:60 : `if (reachTag(t) != null) tap(t)`, sans sinon … | R8 |
| T12-27a | ouvert (doute) | gêne | REP-ASSISTANT | À 130 %, l'assistant ne coupe aucun mot en deux | A/library/WizardScreen.kt:712 (part de T12-27) | (reste) |
| REV-L1209 | ouvert | détail | REP-ASSISTANT | Les noms des pads sont les mêmes dans la grille et dans les noms donnés d'office | PM/DefaultNames.kt:69 `KIT_VOICES` recopie A/rhythm/DrumKitInfo.kt:8 ; aucun test d'égalité | R7 |
| DIALOG-115 | ouvert (doute) | détail | REP-ASSISTANT | Quand l'assistant me montre des sons, leurs noms sont dans ma langue (vu en arabe, espagnol, néerlandais). | Arabe fait (53213d060, F58ArabicWizardTest). Pour les autres langues : A/library/WizardScreen.kt:1069 affiche `tr(sound.name)` sans passer par … | R4 |
| T12-75 | ouvert (doute) | gêne | REP-AIDE | Chaque étiquette d'aide touche presque ce qu'elle montre et reste dans l'écran (néerlandais, téléphone). | A/learn/Spotlight.kt:279-430 : le code refuse une place hors de l'écran, mais peut poser l'étiquette deux hauteurs plus loin ; tests existants … | R3 |
| SEA-59 | ouvert | détail | REP-AIDE | Quand j'exporte seulement la partie en boucle, le texte de la cible ne parle pas de « tout le morceau ». | A/mixer/MasterLoudness.kt:135-137 (« sur tout le morceau ») ; `TargetPicker` (163) ne sait pas ce qu'on exporte ; appelé par … | R5 |
| DIALOG-139 | ouvert | détail | REP-AIDE | Quand je lis l'aide « Volume cible » au moment de partager, chaque cible citée est proposée sur cet écran. | A/help/ScreenHelp.kt:105-115 cite Apple Music et Libre et dit « la même au partage » ; le partage ne propose que quatre choix … | R4 |
| REV-L1193 | ouvert | détail | REP-AIDE | Mix Simple : « Tout remettre à normal » au lieu de « Tout à zéro » ; « Autres fichiers » et « Voir le réglage » disent où ils mènent | A/mixer/SimpleMix.kt:234, A/help/ScreenHelp.kt:154 ; A/mixer/MixerScreen.kt:780, A/export/ShareSheet.kt:675 ; A/guide/GuidePanel.kt:610-660 | R7 |
| LP-11 | ouvert (doute) | détail | REP-AIDE | J'affiche les légendes (« ? » du haut) dans le Live : celle du bouton ▶ est visible à l'écran (360 dp) | Vue hors écran en haut au tour 3 (y 13) ; aucun test ne lit la place des légendes du Live (BugReportFlowTest ouvre `help_labels` sans la lire) ; code … | R6 |
| L-C1 | ouvert | détail | REP-AIDE | Aucun effet visible : une vieille phrase traduite pour rien ne traîne plus. | A/help/ScreenHelp.kt:22 (commentaire) ; ancienne clé encore en I/en/ultra3z5.json:3, la neuve est en I/en/aide1.json:3 | R4 |
| L-C4 | ouvert (doute) | détail | REP-AIDE | Quand je ferme l'aide juste après ▶, l'exemple ne joue pas. | La préparation compte déjà comme « joue » (A/learn/LearnViewModel.kt:85, A/learn/LearnLayer.kt:74-79) et fermer l'arrête (U/Help.kt:97-99 … | R4 |
| L-C11 | ouvert (doute) | détail | REP-AIDE | Quand je change de mode, l'aide « Brique » déjà à l'écran suit le nouveau mode. | A/help/Glossary.kt:20 lit le réglage sans l'observer ; lu par A/library/WizardScreen.kt:835 et A/session/SessionScreen.kt:1160. Le commentaire l. … | R4 |
| DIALOG-97 | ouvert | gêne | REP-MOTS | Renommer un projet, 360 dp : on distingue « effacer le nom » de « annuler » (pas deux ✕ côte à côte) | A/ui/RenameProjectBar.kt : `rename_project_cancel` = Icons.Filled.Close, à côté du ✕ « Effacer » du champ (NameField.kt) | R4 |
| T12-26 | ouvert | détail | REP-MOTS | Le bouton qui défait se lit « Rückgängig » en allemand ; hindi, portugais, chinois, japonais et arabe n'ont plus de mot étranger ni obscur. | de : « Annuler » donne « Abbrechen » sur la ligne « Fait » (A/ui/DoneBar.kt, `done_undo`), alors que « Annulé » donne « Rückgängig » … | R3 |
| T12-27 | ouvert (doute) | gêne | REP-MOTS | À 130 %, aucun mot coupé en deux : « かんたん », « 第 2 小节 », « + 音轨 », « Compartir », « Un trozo », « + Traccia ». | Endroits : A/tuto/TutoPanel.kt:1097, 2320, A/tuto/TutoResume.kt:44, A/rhythm/RhythmScreen.kt:1275, A/library/WizardScreen.kt:712 … | R3 |
| CMA-93 | ouvert (doute) | détail | REP-MOTS | Dans chaque partie, je vois la forme d'onde de la prise et le texte ne chevauche pas la carte. | Forme d'onde dans l'éditeur de la prise seulement si ses mesures sont lues (AudioTracksScreen.kt:580) ; chevauchement non mesurable à la lecture | R5 |
| CMA-83 | ouvert (doute) | détail | REP-MOTS | À 360 dp et à 200 %, je lis en entier « Tout le morceau » dans « Enregistrer sur ». | A/audiotracks/AudioTracksScreen.kt:279-288 : rangée qui défile, « La partie … » d'abord ; un nom de partie long pousse « Tout le morceau » au bord … | R5 |
| CMA-90 | ouvert (doute) | détail | REP-MOTS | Après avoir choisi la partie A, l'option dit « La partie A ». | Le libellé suit la partie : A/audiotracks/AudioTracksScreen.kt:282 et 600-603 ; aucun test trouvé | R5 |
| T12-39 | ouvert (doute) | détail | REP-MOTS | L'aide de l'écran voix parle de ce que je vois. | Le « ? » du titre parle bien des pistes audio (A/audiotracks/AudioTracksScreen.kt:190 liste vide, 398 sur chaque piste, A/help/Glossary.kt:338-341) … | R5 |
| CMA-100 | ouvert (doute) | détail | REP-MOTS | Dans le rail du Live, je lis « Acid 303 » en entier, à 100 et à 200 %, téléphone. | A/live/LiveScreen.kt:608-637 : case de 48 dp, 2 lignes, sans rétrécissement ; entier à 100 % d'après le code, coupure probable à 200 % ; aucun test … | R3 |
| CMA-101 | ouvert (doute) | détail | REP-MOTS | Le titre de la colonne de ma chanson se lit en entier dans le Live et sur la Découpe (360 dp) | Live : noms à taille commune sur 2 lignes (A/live/LiveScreen.kt ~1370-1430 ; LiveColumnNamesOneSizeTest, LiveWholeWordsTest), jamais testé avec un … | R6 |
| T12-24 | ouvert (doute) | détail | REP-MOTS | En arabe, Mode simple, les onglets ont des mots courants, sans mot de pro. | Le nombre d'onglets est juste et calculé (A/ui/ModeChoice.kt:65, A/settings/SettingsScreen.kt:62) ; restent « باد » (nappe, et aussi pad) et « المكس … | R3 |
| TUTOB-41 | ouvert | détail | REP-MOTS | En hindi, « chapitre » s'écrit pareil partout | I/hi/nav.json:310 écrit « चैप्टर », le reste « अध्याय » | (reste) |
| L-R2 | ouvert | gêne | REP-ECOUTE | L'écoute en direct du banc joue aussi un morceau avec une chanson séparée | engine/bench/ps_live.cpp:39 et 702-704 : « STEMS » ne sait que vider ; docs/lots/REMIX-SON-V377.md:20 | R6 |
| L-R1 | ouvert | détail | REP-ECOUTE | Une piste du Remix déjà finie ne repart pas toute seule quand je change le tempo pendant la lecture | C/StemPlayer.cpp:221-235 : tout paquet remis pendant la lecture relance (`playing_ = true`), même la même chanson à un autre tempo. Introduit par … | R6 |
| T18-STEM | ouvert | gêne | REP-ECOUTE | Un stem que j'ai arrêté reste arrêté quand je change le tempo | C/StemPlayer.cpp (`install`), dit par REMIX-SON-V377 | (reste) |
| REV-L1091 | ouvert (doute) | détail | REP-ECOUTE | Un triolet posé au bout de la boucle, puis la boucle du pad raccourcie : aucun coup ne déborde sur le tour suivant | la pose est gardée (PM/Project.kt:366-368 `canSpread`), le raccourcissement non (`sanitized` 278-296, `withSteps` 303, `uncovered` 516) ; effet au … | R7 |
| INST-Tour5BloquantsTest | ouvert (doute) | gêne | REP-TESTS | Une mélodie en cours d'enregistrement reste dans le morceau quand on part sur Pad Live | INSTABLES:38 (« Grille des notes : 0 note ») ; T/human/Tour5BloquantsTest.kt:216 ; aucun correctif trouvé depuis (edafa2b6e, 2026-12-01). Banc ou … | R8 |
| INST-ProjectGate | ouvert | gêne | REP-TESTS | L'essai sur émulateur est vert sans relance | INSTABLES:52 (CI 1222) ; A/projects/ProjectGate.kt:142. Cause probable, non rejouée : app/src/androidTest garde la règle Compose v1 (SmokeTest.kt:48 … | R8 |
| INST-LiveSongRecorder | ouvert (doute) | gêne | REP-TESTS | Le banc du son joue tous les styles sans erreur | Tombé 3 fois (INSTABLES:32, :36, :43), non reproduit ensuite (:50) ; instrumenté par 4af287441 (nomme le morceau). Attendre la prochaine retombée | R8 |
| INST-RecetteVraieAppliTest | ouvert | détail | REP-TESTS | Le cas DIALOG-80 est vert quel que soit l'ordre des tests | INSTABLES:45 ; recette B/RecetteRobot.kt:56 ; aucun correctif trouvé | R8 |
| INST-HumanLucasBugsTest | ouvert | détail | REP-TESTS | Pack abîmé, mode Simple : le message « pas pu être lu » est attendu, puis lu | INSTABLES:53 ; T/human/HumanLucasBugsTest.kt ~:270 : `act("attends 3")` puis une seule lecture de l'écran, au lieu d'attendre le message | R8 |
| RET-326 | ouvert | gêne | REP-TUTO-1 | Tuto techno, chapitre « Comprendre les parties », français, téléphone debout : après l'Intro vient l'Intro 2, puis le Drop ; « Déjà fait ! » ne s'affiche que sur une … | aucun correctif ni test trouvé (3c224cfa8 n'est que la note). Faute non prouvée ; code qui la permet : A/tuto/TutoController.kt:412-435 (`next()` … | R7 |
| RET-327 | ouvert | gêne | REP-TUTO-1 | Même chapitre : Intro, Intro 2, Drop, Break, Montée s'affichent chacune à leur tour ; la Montée (première case de la deuxième ligne) n'est pas sautée | même cause probable que RET-326, même lot ; l'étape `map_montee` existe dans techno.json | R7 |
| T12-11 | ouvert | gêne | REP-TUTO-1 | Quand j'ai entendu mon résultat puis l'exemple (toutes langues), « Écoute maintenant l'exemple » disparaît du bandeau Bravo | A/tuto/TutoController.kt:1034-1045 pose `made` ; `tick` (1136) n'efface que la ligne « sauté » ; `BravoBanner` montre `made` d'abord … | R1 |
| T12-12 | ouvert | gêne | REP-TUTO-1 | Je fais une étape, je reviens dessus : le tuto dit « Tu as déjà fait cette étape. », pas « Ton morceau avait déjà… » | `alreadyWords` (A/tuto/TutoPanel.kt:1470-1474) ne distingue pas une étape cochée par mes gestes ; `already` vient de `saved.done` … | R1 |
| T15-Ha | ouvert (doute) | gêne | REP-TUTO-1 | En allemand, « Takt 2 · 12 Kästchen → » mène à la mesure 2, et le doigt montre encore où taper aux chapitres 3 et 4 | siège Ha, tour 15 ; A/tuto/TutoPanel.kt, A/tuto/TutoController.kt | (reste) |
| T12-14 | ouvert (doute) | gêne | REP-TUTO-1 | J'écoute l'exemple : mon morceau ne change pas et « Annuler » ne s'allume pas | Lu : `listen` (A/tuto/TutoController.kt:959-1006) ne modifie pas le projet ; mais aucun test ne l'affirme (nom du pad, Annuler) | R1 |
| TUTOB-43 | ouvert (doute) | gêne | REP-TUTO-1 | Quand l'étape m'envoie sur Rythme, l'appli m'y emmène (mode simple, depuis Envoyer). | Plainte connue par une seule ligne (TRI-BASE.tsv:936). A/tuto/TutoController.kt:488-540 (goFor) semble y mener ; T11DoItOpensTheMixTest prouve le … | R2 |
| T12-09 | ouvert | gêne | REP-TUTO-2 | Après la dernière case d'une étape (téléphone, ko, Simple), la ligne de la grille me dit en mots la suite, pas seulement un bouton | En partie : le rouleau le dit (A/tuto/TutoPanel.kt:597) ; `TutoGridLine` (429 et suivantes) n'a plus de statut quand il ne reste rien ici, seulement … | R1 |
| T12-13 | ouvert | gêne | REP-TUTO-2 | Je choisis Fa majeur au lieu de Fa mineur : le tuto me dit quelle gamme il faut | `noteFor` (A/tuto/TutoController.kt:616-627) ne parle que des boutons de synthé et du tempo ; une mauvaise gamme ne dit rien | R1 |
| T12-17 | ouvert | gêne | REP-TUTO-2 | Quand je rouvre la feuille « Tonalité » du tuto (coréen, téléphone), elle marque la tonalité choisie, et l'en-tête suit mon choix. | A/tuto/TutoPanel.kt ~2447-2505 : tant que la tonalité n'est pas celle demandée, aucune puce n'est marquée alors que l'en-tête en nomme une … | R5 |
| T12-67 | ouvert (doute) | gêne | REP-TUTO-2 | « Accords du morceau » montre les accords de la tonalité choisie (italien). | A/session/SongChords.kt:92-119 calcule tout depuis la tonalité du projet ; si le choix dans la feuille du tuto n'est pas posé (T12-17), elle montre … | R5 |
| T12-27b | ouvert (doute) | gêne | REP-TUTO-2 | À 130 %, le tuto ne coupe aucun mot en deux (« 第 2 小节 ») | A/tuto/TutoPanel.kt:1097, 2320 ; A/tuto/TutoResume.kt:44 (part de T12-27) | (reste) |
| TUTOB-51 | ouvert | détail | REP-TUTO-2 | Quand je touche « longueurs conseillées » dans le tuto, un message dit les longueurs qui viennent d'être posées. | A/tuto/TutoController.kt:757-803 : message pour une partie, un parcours, une basse, rien pour les longueurs (TutoNeed.Lengths). Le vieux message qui … | R2 |
| TUTOB-58 | ouvert | détail | REP-TUTO-2 | Quand je touche pendant une démo, un message me dit que la démo garde la main. | A/tuto/TutoPanel.kt:1515-1519 (seulement « Regarde, je le fais… »), :1736, :1746, :1828, :1830 (boutons grisés, sans explication au toucher) | R2 |
| TUTOA-62 | ouvert | gêne | REP-TUTO-3 | Tuto en allemand, notation en lettres : le texte écrit « B » et « H » comme les touches, jamais « B♭ ». | Les touches sont justes (PM/NoteNames.kt:23-29, GermanNoteNamesTest#germanSaysHAndB, b0f882044), mais 16 textes allemands disent encore « B♭ » (ex. … | R2 |
| TUTOA-41 | ouvert | gêne | REP-TUTO-3 | Drill Pro, chapitre des parties : quand je crée le Pré-refrain, le texte cite tout ce qui est enlevé : kick, 808 et accords. | RS/tutos/drill.json (chapitre 10, Pré-refrain : « sans kick ni 808 », alors que `keep` = snare, hat, perc, lead : les Accords partent aussi) ; même … | R2 |
| TUTOA-20 | ouvert | gêne | REP-TUTO-3 | En arabe, la consigne « première case » dit de quel côté elle est (à gauche), même à 200 % avec le tuto ouvert. | I/ar/tuto_autres.json:68, :322, tuto_bass.json:82, tuto_hiphop.json:121, :166 (« أول خانة » sans côté) ; A/rhythm/RhythmScreen.kt:975-985 : le repère … | R2 |
| SONS-01 | ouvert | détail | REP-TUTO-3 | Tuto Acidcore : les notes s'écrivent comme sur les touches du 303 (« Fa# »), dans les 14 langues | RS/tutos/acidcore.json:128 (étape `acid_do`) écrit « Fa♯ », « Do♯ » ; retirer le `@Ignore` de TM/tuto/Preuves1AcidKeyNamesTest.kt:52 et sa ligne dans … | (reste) |
| T12-66 | ouvert (doute) | détail | REP-TUTO-3 | Le son que le tuto annonce porte le nom que je lis sur la piste | « Supersaw » cité dans dnb.json:273 et grime.json:192 comme son de la piste « Mélodie » ; pas de test trouvé qui compare au nom affiché. La partie … | R1 |
| TUTOA-66 | ouvert | détail | REP-TUTO-3 | Pop, dernier chapitre : quand le tuto parle du volume, il ne cite pas « Fais-moi un morceau », bouton que je n'ai pas utilisé. | RS/tutos/pop.json (chapitre 15, étape loudness : « un peu moins fort que la démo de « Fais-moi un morceau » ») ; même phrase dans … | R2 |
| TUTOB-66 | ouvert | détail | REP-TUTO-3 | À une étape de variation, je vois où je peux ajouter des coups | `DrumsChanged` (PM/tuto/TutoKind.kt:744-775) ne donne aucun pointillé : choix libre, les mots disent combien et sur quel pad (e604de67e … | R1 |
| TUTOA-49 | ouvert (doute) | détail | REP-TUTO-3 | Quand je lis le tuto en turc ou en néerlandais, les phrases sont naturelles et sans faute. | TRI-BASE.tsv:778-779 sans la phrase attendue ; I/tr/guide.json:30 « Izgaraya git » existe toujours. Il faut une relecture par quelqu'un qui parle la … | R2 |
| DIALOG-61 | ouvert (doute) | gêne | REP-TUTO-4 | Au tuto, « Fais-le pour moi » sur un geste d'une autre partie du morceau dit ou montre où il agit, sans changer la partie choisie par l'utilisateur en douce | Rouge fd789033e, vert 6fda69f16, puis retiré par 629e6df3f (contraire à Tour9TutoDoItLeavesTheGestureTest et Tour8TutoGesturesDoItTest) ; « reste à … | R4 |
| T12-64 | ouvert (doute) | détail | REP-TUTO-4 | Au chapitre 5 (zh-CN), l'écran affiché derrière le panneau est celui dont la consigne parle | T/tuto/T11N20ChapterFiveTest prouve le panneau et l'étape, pas l'espace affiché derrière | R1 |
| TUTOB-48 | ouvert (doute) | détail | REP-TUTO-4 | Quand l'étape me dit de passer à 2 mesures, la grille d'une mesure ne me demande pas d'abord des cases. | A/tuto/TutoController.kt:917-929 : les pointillés sont donnés même quand le besoin est « Passer à 2 mesures ». L29Tuto2TwoBarsTest garde le bouton et … | R2 |
| DIALOG-91 | ouvert (doute) | détail | REP-TUTO-4 | Quand la démo du tempo finit, le tempo revient à 120 pour que je le fasse moi-même (tuto). | Aucun retour à la valeur de départ trouvé après la démo : A/tuto/TutoController.kt:1463, 1471 (durées seulement) | R4 |
| DIALOG-72 | ouvert (doute) | détail | REP-TUTO-4 | Le panneau Guide montre chaque phrase en entier, ni sous la barre du bas ni rognée au bord (japonais, turc, 360 dp, 130 %) | Le panneau défile, avec bords fondus et « ↓ La suite » (A/guide/GuidePanel.kt:240-308) ; GuideBarWholeTextTest ne couvre que la barre, en pt-BR et hi … | R6 |
| TUTOB-35 | ouvert | détail | REP-TUTO-4 | Une partie absente du morceau ne fait pas afficher le nom d'une autre en haut | coin restant de `indexOfFirst` ; A/ui/PlayStrip.kt:99-125 (si la faute est dans RhythmViewModel.kt : bloqué) | (reste) |
| T12-01 | ouvert | gêne | REP-APPROOT | Si je reviens à l'accueil pendant un partage ou un export, un message me dit qu'il continue ou qu'il s'arrête. | Moitié faite : notification et « Un partage est déjà en cours » (A/export/ShareSheet.kt ~1144 ; F30ShareRunningTest). Mais `goHome` … | R5 |
| T12-40 | ouvert | gêne | REP-APPROOT | Dans le mixage, « Acid 303 » et « Remix » ne sont là que s'ils existent dans mon morceau, ou une phrase dit d'où ils viennent. | A/ui/AppRoot.kt:4716-4729 (`mixerStrips`) ajoute toujours les deux ; aucun filtre trouvé dans A/mixer/SimpleMix.kt. Attention : la règle D7 veut les … | R3 |
| T12-68 | ouvert (doute) | gêne | REP-APPROOT | Enregistrer ne change pas la longueur de la boucle sans me le dire. | Un message existe (A/ui/AppRoot.kt:4500-4520 : « Tu as 4 mesures pour jouer ta mélodie, puis elle recommence. ») mais ne dit pas que la boucle, et … | R5 |
| T12-37 | ouvert (doute) | gêne | REP-APPROOT | Si je quitte pendant l'enregistrement, l'appli me prévient ou l'arrête. | Vers l'accueil, la prise est arrêtée et gardée : A/ui/AppRoot.kt:648-649 (`keepTake`, `stop`) ; Zone3Round3LogicTest:46 (b804a222a). Ce code est … | R5 |
| REV-L1157 | ouvert (doute) | gêne | REP-APPROOT | Mode Pro, téléphone de 411 dp de large : la barre du bas ne bouge pas quand je change d'onglet | aucun correctif ni test trouvé qui cite 411 dp et la barre Pro | R7 |
| T12-35 | ouvert (doute) | détail | REP-APPROOT | Je peux mettre en favori d'une étoile ☆ chaque son que je choisis, synthé compris. | ☆ sur les tuiles qui ont une clé (A/library/SoundShelfBrowser.kt:528-535, 69ec47b5f, test library/ShelfBrowserTest.kt:145) ; les sons de synthé tout … | R3 |
| TUTOB-63 | ouvert | gêne | REP-BARRES | À 200 %, 360 dp, je lis la lettre de la partie en entier dans la barre du haut, jamais « … ». | A/ui/TopBar.kt:240 (52 dp fixes), :685-704 (il reste environ 18 dp à la lettre, Ellipsis) ; TopBarTest ne regarde qu'à 100 % | R2 |
| L-C6 | ouvert | détail | REP-BARRES | À 200 %, les noms de la barre du bas ont tous la même taille. | A/ui/ThumbBar.kt:131 et 168 : chaque mot rapetisse seul (`minScale = 0.5f`), sans taille commune. Rendu non regardé | R4 |
| L-M10 | ouvert | détail | REP-BARRES | L'appli dit « morceau » partout où elle parle de mon morceau. | « projet » reste dans A/ui/TopBar.kt:391, 426 (« Renommer le projet »), A/projects/ProjectsViewModel.kt (13 lignes, dont 108, 147, 171) … | R5 |
| DIALOG-50 | ouvert (doute) | détail | REP-BARRES | Quand je rouvre un projet depuis Mes projets, la barre du haut a la même disposition qu'avant (360 dp, Simple). | La disposition se recalcule selon la place et le nom (A/ui/TopBar.kt:446-483) ; aucun test ne compare avant et après réouverture | R4 |
| DIALOG-129 | ouvert (doute) | détail | REP-BARRES | Quand le morceau du style joue après « Créer et écouter », le gros bouton du haut montre ■, pas ▶. | Plainte de siège notée « banc contredit ? » ; départ de lecture A/library/WizardScreen.kt:378-383 ; état du bouton non rejoué. Un test rouge tranche … | R4 |
| SEA-71 | ouvert | détail | REP-BARRES | Néerlandais, petit téléphone, barre du pouce : « Annuler » s'écrit à la taille de ses voisins | A/ui/ThumbBar.kt:175-185 rapetisse jusqu'à la moitié ; I/nl/audit1z56.json:17 « Ongedaan maken » (deux mots longs) | R4 |
| T18-LICENCES | ouvert | détail | REP-BARRES | Dans les Réglages, « Licences » ouvre la liste des logiciels libres de l'appli | A/licenses/LicensesScreen.kt:34 : écran appelé par son seul test ; ouvrir depuis A/settings/SettingsScreen.kt | (reste) |
| T12-85 | ouvert | gêne | REP-ACCUEIL | Sur l'accueil en turc, 130 %, la carte Pad Live se lit en entier et se touche une fois amenée à l'écran | A/onboarding/LaunchChoice.kt:598-599, même limite de 3 lignes (Défis aussi, l.529-530). La carte est touchable : page défilante l.349, « ↓ N de plus … | R6 |
| SEA-73 | ouvert | détail | REP-ACCUEIL | Sur l'accueil, la phrase de la carte Remix se lit en entier (360 dp, 130 %, toutes langues) | A/onboarding/LaunchChoice.kt:626-627 : `maxLines = 3` et points de suspension ; à 130 % la colonne (~184 dp) demande 4 lignes (calcul, pas mesuré). … | R6 |
| DIALOG-106 | ouvert | détail | REP-ACCUEIL | Accueil, français, 1er lancement : les phrases « dans ta poche » et « chanson du téléphone » se comprennent sans image ni sous-entendu | A/onboarding/Welcome.kt:196 et vers 228 | R4 |
| SEA-84 | ouvert | détail | REP-ACCUEIL | Accueil, toutes langues : la phrase qui renvoie à l'aide nomme un bouton visible sur cet écran, ou dit « dans l'appli, ⋮ › Aide » | A/onboarding/Welcome.kt:252 dit « ⋮ › Aide » ; pas de ⋮ sur l'accueil | R4 |
| T12-16 | ouvert (doute) | détail | REP-ACCUEIL | Sur petit téléphone en ko, « J'apprends » se voit sans dérouler en ouvrant « Nouveau morceau » | Ce n'est pas le choix du tuto : A/projects/NewProjectPage.kt:137-160 met les styles, « Fais-moi un morceau » et le nom avant « J'apprends » (ordre … | R1 |
| L-B6 | ouvert | gêne | REP-CAPTURES | Les captures de référence montrent l'appli d'aujourd'hui : la CI dit « 0 différente, 0 sans référence » | 316 = docs/audits/ultra/EN-COURS.md:416, :419 (CI 1225, 2026-12-17). Évolution : 11 à 13 (09-12), 121 à 124 (11-12), 309 (CI 1211), 316. Comptage … | R8 |
| T12-15 | ouvert | détail | REP-TUTO-5 | Le bouton de la grille porte le même nom que la consigne (« Copier sur les mesures suivantes », vu en ja) | A/tuto/TutoPanel.kt vers 475 (`tuto_grid_copy`, « Copier ») contre 767-790 (`needLabel`) | R1 |
| T12-63 | ouvert (doute) | détail | REP-TUTO-5 | En zh-CN à 100 %, le premier caractère de la consigne est entier | Rien ne le prouve : T/tuto/L29TutoPanelWholeTest joue fr et de, T/tuto/T11Fin2ConsignesFitTest mesure la hauteur seule | R1 |
| TUTOA-38 | ouvert (doute) | détail | REP-TUTO-5 | Quand je regarde la barre du tuto, toutes ses étiquettes ont la même taille (néerlandais, 130 %). | A/tuto/TutoPanel.kt:1100-1126 : « Hoofdstukken » rétrécit seul pour tenir dans 78 dp ; A/ui/ThumbBar.kt:168-171 : chaque mot rétrécit seul, jusqu'à … | R2 |
| TUTOA-59 | ouvert (doute) | détail | REP-TUTO-5 | Quand la partie dure 4 mesures, le compteur du tuto compte sur 4. | A/tuto/TutoPanel.kt:460 et A/rhythm/RhythmScreen.kt:949 : le compteur suit la longueur du motif, pas celle dite par l'étape. Tour6TutoBuildBarsTest … | R2 |
| TUTOA-55 | ouvert (doute) | détail | REP-TUTO-5 | Quand je touche « Je le fais », l'écran suivant s'affiche tout de suite, et TalkBack dit ce que l'anneau montre. | A/tuto/TutoPanel.kt:2571-2583 : l'anneau n'a pas de texte pour TalkBack ; lenteur non mesurable en lecture (TRI-BASE.tsv:791-792) | R2 |
| TUTOB-39 | ouvert (doute) | détail | REP-TUTO-5 | Quand j'ouvre la feuille de tonalité (coréen, petite hauteur), je vois « Revenir au tuto » en entier. | A/tuto/TutoPanel.kt:2520-2540 : bouton en dernier d'une feuille qui défile ; aucun test ne vérifie qu'il est visible sans défiler | R2 |
