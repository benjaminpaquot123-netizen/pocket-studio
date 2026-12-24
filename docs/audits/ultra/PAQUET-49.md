# Paquet 49 (second train) : ASSEMBLAGE À BLANC

Base : `eq/paquet-47` `e703b6b1bc237bf3d69bcd5e29a6a1c12534e66b`. Essai : branche `eq/train-2-essai` (17 fusions, puis la purge des
textes). L'essai ne sert pas de paquet : la porte rejoue tout par ses outils, aucune fusion à la main sur `eq/paquet-49`.
Ni la porte ni la CI ne sont lancées : elles attendent le mot du chef.

**Mise à jour (20 h 25 UTC) : la porte est passée, voir « La porte est finie » plus bas ; ce qui précède raconte l'essai.**

## Lots, dans l'ordre joué (aucune tête n'a bougé)

| N° | Lot | Sha du lot | Fusion d'essai | Pré-vol sur la tête qui l'accueille |
|---|---|---|---|---|
| 1 | banc-restes | `e383b74355a1fadd98faa9c2da4363ea8b32e067` | `29b0febab` | RECALÉ : A, B |
| 2 | banc-restes-2 | `deccc6987f9b5bdaac58a0b08c12edfc091f83b8` | conflit | RECALÉ : C1 |
| 3 | banc-traces | `013d8422b7f7340961ba20a1f8c3fe642fe9be5f` | `fcc6e3d49` | PRÊT |
| 4 | banc-partage | `e5328ce20f724937f601c6ba33772596fa4e3161` | `cab9d7eff` | PRÊT |
| 5 | approot | `0a4987a0edce68991deb7a36af784525ef7ed0a6` | `5ecef68d3` | PRÊT |
| 6 | t17-retour | `464d6c71ebbbb26143fc76dd1eb01073ad72a064` | `7d11d45c7` | PRÊT |
| 7 | t17-mix | `77f0ec6ffcb4890c4fe6792f7435c1e2ab67edd2` | conflit | RECALÉ : C2 (et D, qui tombe avec l'ordre proposé) |
| 8 | t17-annuler | `2c86eff50a6707a20ec5adbc825b77422d30c67d` | `62fc21692` | RECALÉ : A |
| 9 | t17-sons | `597e5bb454e0af0daf24a1ad11a79b9b4df6e639` | `df0920331` | RECALÉ : A |
| 10 | restes-b | `15a741168504aabdb7ae6621e8e6985675eff019` | rien à fusionner | contenu dans mix et annuler |
| 11 | v1-graves | `2a62c4572adf1150922a98fe21a728318cff6fd9` | `960ee01e9` | RECALÉ : A |
| 12 | t17-liste | `986356e9684cb3f406580999e6268bb4259bcef1` | `0c8798540` | PRÊT |
| 13 | t17-feuilles | `8d6682110b8978c3b139428315d0ed4a11a2fcd0` | `954c0524e` | RECALÉ : A |
| 14 | c18t 10 | `5ae50180c6db9f32cc567efe7cf608e14e4be8f8` | `896604ae6` | RECALÉ : E, F |
| 15 | barre-prise | `15657631a52e2cc71fc401285238c8e80701714c` | `bd0a62f5d` | RECALÉ : A |
| 16 | tuto-4 | `127228d80d5b6383d8d1b359ebec4e4d1d80d7ba` | `62103f670` | PRÊT |
| 17 | tuto-5 | `efed0f14e4787623f0774772b3b50f3535d38234` | `259c0ffc2` | PRÊT |

## Refus attendus, et ce qui les lève

- **A, « changé après la relecture »** (six lots) : la relecture est à remettre à jour (nouveau « relu : ») sur la branche du lot.
  annuler, sons, v1-graves, feuilles, barre-prise : seuls le rapport ou la décision du lot ont bougé (textes).
  banc-restes : une fusion de l'intégration a apporté du code de l'appli après `6a07ee1e0c`.
- **B, lignes « chemin: » de banc-restes** : le lecteur de rapports de la base refuse un test du banc ; la version que ce lot
  apporte l'accepte (les lots 2 à 4 passent après lui). Le lot est donc refusé par l'outil qu'il répare : au chef de choisir.
- **C1, conflit** : `scripts/bench/test_garde_transverse.sh`, même réparation des deux côtés (train `c2e2063e9`, lot `9b4aadfdf`).
  Résolu dans l'essai par la version du lot ; le script y dit « 0 rouge(s) ».
- **C2, conflit** : `PadLiveScreen.kt`, `PadLiveBottomRow`. Résolu dans l'essai par le fichier de `ddcdae6119` (base-c18t).
  C1 et C2 demandent que le lot fusionne la tête et résolve sur sa branche, puis une relecture ; sinon une fusion à la main, donc un pardon.
- **D, mix porte la décision et les fichiers de restes-b** : disparaît si restes-b entre AVANT mix (essayé : mix dit alors PRÊT).
  Le conflit C2 passe à restes-b, qui a aussi le refus « deux lots ouverts » avec `eq/rep-t17-padlive-2` (`PadLiveScreen.kt`).
- **E, « deux lots ouverts »** : `I18n.kt`, entre `eq/c18t-01` et `eq/c18t-10`.
- **F, fichier hors liste** : `PadLiveScreen.kt` manque à la ligne « fichiers: » du rapport de c18t 10.

## Ordre et commandes proposés pour la porte

À lancer une par une, sur le mot du chef, atelier propre sur `eq/paquet-49`, `ANDROID_HOME=/opt/android-sdk`. Trois zones au plus par appel ;
la première qui refuse arrête la suite. Seul changement d'ordre : restes-b passe avant mix.

```
export ANDROID_HOME=/opt/android-sdk PS_JUGE_BOOST=1
scripts/bench/porte-paquet.sh --large eq/paquet-49 rep banc-restes
scripts/bench/porte-paquet.sh --large eq/paquet-49 rep banc-restes-2 banc-traces banc-partage
scripts/bench/porte-paquet.sh --large eq/paquet-49 rep approot t17-retour restes-b
scripts/bench/porte-paquet.sh --large eq/paquet-49 rep t17-mix t17-annuler t17-sons
scripts/bench/porte-paquet.sh --large eq/paquet-49 rep v1-graves t17-liste t17-feuilles
scripts/bench/porte-paquet.sh --large eq/paquet-49 c18t 10
scripts/bench/porte-paquet.sh --large eq/paquet-49 rep barre-prise tuto-4 tuto-5
python3 scripts/i18n/purge-orphans.py        # puis commit par chemin
scripts/bench/entree-paquet.sh --morceaux eq/paquet-49
```

Non vérifié : le pré-vol de chaque lot a été joué seul sur la tête d'essai qui le précède, jamais trois zones dans un même appel.
banc-restes est seul dans son appel pour que les suivants soient lus par les outils qu'il apporte.

## Résultats sur la tête d'essai (2026-12-23, début 12:38 UTC)

| Vérification | Résultat | Durée |
|---|---|---|
| compilation (`259c0ffc2`) | verte | 8 min 40 |
| `:project-model:test` entier et 204 filtres de l'appli, dont les six CaptureMatrix* (`f271659cb`) | 707 classes, 3901 tests, 16 rouges, 298 sautés | 25 min |
| `tuto-sweep.sh` (`f271659cb`) | 0 chapitre bloqué, 0 grave, 32 finitions (autant qu'au paquet 47) | 5 min |

Les tests de l'appli ont tourné sur trois files (réglage de la machine, hors dépôt), le balayage sur deux.

Rouges connus (15) : les 14 cas Pad Live de CaptureMatrixPhone360 (12), Phone411 (1) et Tablet8 (1), ligne « ● REC : ta perf… » ;
`RepT17MixKeepTest#myFirstNoteMovesNoKeyInBigText`.

Rouge neuf (1) : `RepRestesATextsTest#aPackIsOptionalInJapaneseNotToBeDownloadedSomeDay` (project-model), « no translation: Plus de sons %s :
un pack de %d sons (%s), à télécharger seulement si tu veux. » Lot en cause : t17-sons, qui a changé cette phrase dans `WizardScreen.kt`
(« … un pack de %2$s (%3$s)… ») ; la purge enlève l'ancienne clé, que ce test lit encore. Sans la purge, c'est
`I18nCatalogTest.noTranslationIsLeftUnused` qui la refuserait. À réparer par un lot : le test lit la nouvelle phrase. Non réparé ici.

Sautés : 274 sont les captures de PadLiveScreenshotTest et PadLiveSmallPhoneScreenshotTest (condition de départ non remplie) : ces
captures ne sont donc PAS prouvées ici. Les 24 autres sont surtout des sièges, qui demandent `-Phuman.dir`.

`Tour8KeyboardBigFontTest`, rouge dans le rapport de base-c18t (`phone360At200`), est vert ici.

## Textes

- Purge : 98 traductions, 7 clés en 14 langues (cinq de home.json, une de record.json, une de ultra1_export.json), commit d'essai `f271659cb`.
- Seconde lecture d'une clé enlevée : `RepT17MixBarHeightTest` (ligne 51, « Enregistrer les boutons ») : vert, mais mesure désormais
  le français à la place de l'allemand et de l'anglais.
- Mots morts de `FrenchWords.kt` : déjà partis dans l'assemblage (3 entrées restent), `RepRestesCWordsTest` vert. Rien à enlever.
- `registre-echecs.tsv` : fusionné par union (réglage local de git), aucune ligne perdue ; ses 13 lignes répétées étaient déjà dans la base.

## Contrôles rapides sur la tête d'essai

Tous les contrôles de `controles-rapides.sh` sont verts, joués côte à côte, sauf `garde-integration.sh`, non joué : l'essai est fait de
fusions à la main, qu'il refuse par nature. Restent pour la porte : self-test complet, rejeux, garde transverse, traces.

## À savoir avant la porte

- `eq/paquet-47` a avancé d'un commit de texte pendant l'essai (`9f87cd69c`, PAQUET-47.md seul) ; il se fusionne sans conflit avec l'essai.
  `eq/paquet-49` part toujours de `e703b6b1`.
- `eq/rep-t17-padlive-2` (les 14 cas Pad Live) et `eq/c18t-92` (RepT17MixKeepTest) ne sont pas dans l'essai.
- Durée de l'assemblage à blanc : 12:38 à 13:40 UTC, environ 1 h.

## Ce qui n'est pas vert

Les 16 rouges ci-dessus ; les refus A, B, C1, C2, E, F du pré-vol ; les 274 captures Pad Live non jouées.

## Avant la porte : les refus levés (2026-12-23, 14 h UTC)

Base : l'intégration `f63bece5d3` est fusionnée dans `eq/paquet-49` (`fd5ce24c0f`), avec la réparation Pad Live.
Chaque tête ci-dessous a une relecture neuve à « 0 bloquant, 0 grave » ; les autres lots n'ont pas bougé.

| Lot | Nouvelle tête | Ce qui a changé |
|---|---|---|
| approot | `c9b2b615cef224559c2ed7eae070fbf40782f718` | relecture à jour (une fusion de textes l'avait périmée) |
| t17-mix | `b421c73fa70fc426391c97221ebf99ec0b7505e7` | `RepT17MixBarHeightTest` mesure l'allemand et l'anglais, plus le français |
| t17-annuler | `ac83f1c0657954d1a8a0a936c65aa2f28ecaa2dc` | relecture à jour |
| v1-graves | `39f517a2433ea3d380b6bc52ecaa01772533e0e9` | relecture à jour |
| t17-feuilles | `3f1d6ff1c2d529b5252dd33967e92e25575e9f48` | relecture à jour |
| c18t-10 | `af6267af343e264cba1ef4d95f54d386208ccb3b` | c18t-01 fusionné dessous, `PadLiveScreen.kt` déclaré |
| barre-prise | `e6c317c163d3e968d7abb659282b225a110008ec` | relecture à jour |

- **restes-b** : fusionne la tête du paquet et `eq/rep-t17-padlive-2` jusqu'à `385175ad02` (noms des pads entiers en gros texte).
- **t17-sons** : la phrase japonaise livrée finissait par ce que `RepRestesATextsTest` interdit (« à télécharger un jour »). Corrigé sur
  la branche du lot avec l'accord du chef, test rouge puis vert. c18t-10, tuto-4 et tuto-5 sont posés dessus : il ne pouvait pas se décrocher.
- **c18t-92** : attend le train suivant. Seule sa réparation de T17-24 (`SynthScreen.kt`) est reprise, sur `eq/rep-t17-mix`.

## Où en est la porte (2026-12-23, 15 h UTC)

Entrés, tête `beda727472` : banc-restes, banc-restes-2, banc-traces, banc-partage, approot, t17-retour, restes-b (`29c5d86971`),
t17-mix (première passe, `b421c73fa7`), t17-annuler, v1-graves, t17-liste, t17-feuilles, t17-sons (`7f70cee3bd`), tuto-4, tuto-5.

En attente, dans cet ordre, chacun relu à « 0 bloquant, 0 grave » :

| Zone | Tête | Ce qui la retient |
|---|---|---|
| rep banc-lots | à venir | lot ouvert par le chef : `lots-ouverts.sh` prend le même patch recopié pour deux lots ouverts |
| c18t 01 | `2050821089eefbda5ec88c6fe69f12e06345631c` | seul refus : « deux lots ouverts », `I18n.kt` ; attend banc-lots |
| c18t 10 | `8069dbc63a9c8093321fb84133c7b88dd1db6b04` | le même ; ses deux autres refus viennent de l'absence de 01 |
| rep t17-mix, seconde passe | `9fb2dbc4f34f0ae854f80da37583ee46eef1b2e7` | après c18t-10, jamais avant : sans lui, `phone360At200` est rouge |
| rep barre-prise | `e6c317c163d3e968d7abb659282b225a110008ec` | après c18t-10 |

Joué sur t17-mix posé sur c18t-10, c18t-01 et cette tête : 122 tests de l'appli, 0 rouge, 1 sauté ; 30 de `:project-model`, 1 rouge
(`noTranslationIsLeftUnused`, huit clés orphelines que la purge enlève). Tant que cette seconde passe n'est pas entrée,
`myFirstNoteMovesNoKeyInBigText` reste rouge sur la tête du paquet.

**t17-padlive-2** `3a08c6331abbea6c6c334cfed333bba917cc7a7e` est entré ensuite par la porte (tête du paquet `b7fa77d03cfee2d821aa49e6a863f0c51cc8c796`). Refusé une
première fois, son rapport ayant bougé après sa relecture ; relu à neuf avec l'accord du chef : 0 bloquant, 0 grave.

**banc-lots, essai de sa tête du moment** (`e0d25d338e`, pas encore finie) : c18t-01 et c18t-10 restent refusés sur `I18n.kt`. La cause est
un second commit recopié, « zones: c18t text zones 58 to 91 », porté par c18t-58 à 62. Ces cinq lots mis de côté dans un clone jetable, 01 passe,
puis 10 avec 01 dans la base. Dit au chef.

**Ce qui le lève, avec l'accord du chef** : ce second commit est recopié sur eq/c18t-01 (`5ed3d7c0f0`) et eq/c18t-10 fusionne cette tête
(`5870994821`) ; relectures neuves : 0 bloquant, 0 grave chacune. Posé dans le paquet lui-même, il laissait 01 refusé (l'outil retire les
commits de la base par leur sha, pas par leur patch) et le mettait en conflit. Essayé avec l'outil à `76cdc8480c`, aucun lot mis de côté :
01, puis 10, t17-mix et barre-prise sont acceptés, sans conflit. `:project-model:test` entier sur cet arbre purgé : 1718 tests, 0 rouge, 1 sauté.

Rejoué avec l'outil à `548678153c` et les têtes du moment : même résultat. t17-mix : la case du grave n° 21, levé depuis C18T-10, disait encore
« ouvert » et aurait fait refuser le lot ; un relecteur neuf l'a vérifié et remis d'accord (`9fb2dbc4f3`, 0 bloquant, 0 grave).

Répétition générale sur l'arbre jetable (paquet `cd2e6e9318`, puis 01, 10, t17-mix, barre-prise et la purge de 112 traductions) :
- `CaptureMatrix*`, `padlive.*`, StillPadsEverywhere, Lot6PadKeptBand (avant la purge) : 999 tests, 0 rouge, 274 sautés (captures du Pad Live, non prouvées) ;
- contrôles rapides : un seul rouge, `test_porte_large.py` « traces … closed terminal », dû au lancement sous `nohup` (le signal HUP y est ignoré) :
  rejoué seul, vert sans `nohup`, rouge avec. La liste, arrêtée là, a été reprise à la ligne suivante jusqu'au bout : tout vert.
  Leçon : ne jamais lancer `controles-rapides.sh` sous `nohup` ; environ 23 min en entier.
Ce sont des répétitions : le pré-vol du paquet se joue sur sa vraie tête.

**padlive-couche** `2a037c10bb2ef098a8e933ed3b6c94efd941f4d2`, wagon ajouté par le chef, est entré par la porte au premier essai (tête du paquet
`0e39a2294e0c82c9bc7d889181de1b9fb6718a83`).

**REP-BANC-LOTS** `d7afa5b1e265812a389040fc43667f95a673a580` est entré par la porte (tête du paquet `a03d0e4603`).

**Six lots finis d'autres trains mis à jour** (décision du chef : pas de fusion à la main dans le paquet). Chacun fusionne c18t-01 `2050821089`
et c18t-10 `8069dbc63a` (36 par la nouvelle tête de 63). **À relire à l'entrée de leur propre train.**

| Lot | Nouvelle tête |
|---|---|
| c18t 59 | `c7a3dfb2cca5879b314e45088ad7b7f9c0a7db8f` |
| c18t 60 | `ef19f79aa7c59382d388669b3e55a6be8ae72f6e` |
| c18t 61 | `fddb93bf2c31e9bf3a0782562599c22b2c6ad12a` |
| c18t 62 | `0c34af666ef6b0eef42c54295e94369a3deaf1dd` |
| c18t 63 | `9ca86f82b704563dbfc9dac80e5f0ba1f5e42456` |
| c18t 36 | `54c709c749f3423daf805d623b03e0bfe030e4cb` |

Conflits : des catalogues seulement, toujours un vide contre un rempli (le rempli gardé). Contrôlé sur les six : 3184 JSON valides, 91 zones C18T
sans doublon, « Cymbale » là. Sur 36 (qui contient 63) : appli et tests compilés ; tests I18n de `:project-model`, 14 dont 1 rouge,
`noTranslationIsLeftUnused` (clés orphelines, réglées par la purge). Les cinq autres n'ont pas été compilés.

Pour les trains suivants (relecture de c18t-01) : les lots restés à 57 zones (02, 11, 20, 25, 92, 93 essayés) entreront en conflit sur `I18n.kt`
(garder la liste jusqu'à 91) et sur `c18t_01.json` (garder la version de c18t-01), ainsi que c18t-59 à 62 sur `c18t_01.json` ; `c18t_60.json` et
`c18t_62.json` : garder la version remplie de leur lot.

### Joué à blanc (arbre jetable, jamais poussé : paquet, puis c18t-01, c18t-10, t17-mix, barre-prise et la purge)

| Contrôle | Résultat |
|---|---|
| `:project-model:test` entier (sans padlive-2) | 1718 tests, 0 rouge, 1 sauté |
| 85 classes de l'appli : classes du train, garde-classes, tuto 1 à 3, accessibilité, parcours remix (sans padlive-2) | 1004 tests, 0 rouge, 8 sautés, 29 min |
| Captures `CaptureMatrix*` et Pad Live (avec padlive-2) | 1006 tests, 0 rouge, 274 sautés : captures du Pad Live, non prouvées |
| `garde-transverse.sh` (avec padlive-2) | VERT, 48 classes, 757 tests, 17 min |
| `test_pre_vol.sh` au calme | 141 verts, 0 rouge (il avait été coupé par le temps) |
| `test_entree_paquet.py` au calme | 26 sur 26 (il avait été coupé par le temps) |

C'est une répétition : elle ne remplace pas le pré-vol sur la tête finale du paquet. `controles-rapides` n'y a pas été joué.

## La porte est finie (2026-12-23, 20 h 25 UTC)

Tous les lots du train sont entrés. Les quatre derniers, après la mise à jour de c18t-64 par son auteur : c18t-01 (`e189891008`), c18t-10
(`ae5acc8a1e`), t17-mix deuxième passe (`d5f1a5fa06`), barre-prise (`2743b167f8`). Aucun wagon décroché.

Deux corrections du paquet, dites sur sa fiche :

- `eb672507e8`, test seul : `GuideViewModelTest#theStylesSoundsComeFirstAndTheStepAgreesWithThePercent` cherchait « mélodie », mot que C18T-01 a
  retiré exprès du verdict. Il lit maintenant les deux formes de la phrase (« rien à changer » ou « À faire : »). Rouge avant, 9 sur 9 après.
- `4662f976fc` : 112 traductions orphelines retirées (8 phrases, 14 langues), par `scripts/i18n/purge-orphans.py`.

| Morceau, joué sur `6b85ccfa9` en mode boost | Résultat |
|---|---|
| rejeux-1 (avec le self-test) | vert, 2556 s |
| filtres | vert, 1871 s |
| prevol-classes | vert, 1510 s |
| prevol-garde | vert, 1061 s |
| prevol-modele | vert, 305 s |
| traces | vert, 1634 s |

`prevol-controles` se joue en dernier, sur la tête finale ; son résultat et celui des classes touchées vont au chef, pas ici (une note de plus
obligerait à le rejouer).

## Fusion à la main (la seule)

**banc-restes** `f700588175e84bd8be3de98c173df3b3856fcf1d`, relu 0/0, fusionné par `b5f50eae7cb07621cf8e3e3d75eecbc23e7e3af1` (sans conflit). La porte ne le refuse
que pour ses six lignes « chemin: », qui nomment des scripts du banc : l'outil qui les lit est celui que ce lot répare
(`rapport-zone.py` du paquet : 6 refus ; le sien : 0, sur le même rapport). Pardon : chez le chef. Ses six filtres de tests sont dans
la fiche du paquet.

## CI 1238 (run 51434509945) sur 204de419c : rouge, réparé dans le banc

- Rouges : `Oracles1215Test#theRobotJudgesTheRealAppRight` [R5_p_g2_vide] et [R5_p_g10_vide] (lot 5/9) ; « Build, unit tests, screenshots » rouge à cause d'eux seuls.
- Lot : approot (T17-49). Pas hérité : la classe est verte sur l'intégration f63bece5d (20 tests, 0 rouge). Les « hérités » du rapport v1-graves venaient de 0b6cea0e, qui contenait déjà approot.
- Cause : « Ligne du temps » d'un morceau vide n'est plus désactivée, elle répond « Ajoute d'abord une partie au morceau ». Le robot ne la voyait plus grisée et jugeait rouge.
- Réparation : ff5301d702, banc seul, rien dans l'appli : un morceau sans partie = « non concluant ». 9 classes du robot et d'approot : 90 tests, 0 rouge. Oracles1215Test entre dans garde-classes.txt.
- Le code a bougé : les sept morceaux de la porte sont à rejouer, puis la CI complète.
- 672 captures de référence périmées (649 sur l'intégration) : simple avertissement.

### Relecture neuve de la correction du banc (2026-12-23, après 22:31Z)

relu : ff5301d702 et 90d552d91f, par un relecteur neuf, en lecture seule (aucun test rejoué par lui).

- La condition ajoutée lit le même projet en mémoire que l'appli : gris seulement quand le morceau n'a aucune partie. Morceau non vide avec une ligne du temps cassée : le robot touche et rend rouge, le défaut reste vu.
- P-G2, P-g10 et SEA-51 retrouvent leur « non concluant » d'avant T17-49 sur un morceau vide ; aucun verdict changé à tort trouvé, aucun autre endroit du robot en retard.
- Petit, noté : `Oracles1215Test` est entrée à la main dans `garde-classes.txt:31` ; la voie normale est l'étiquette `GardeTransverse` dans sa source. Protection identique ; à ranger dans un prochain lot du banc.
- Petit, ancien : `ScenariosTour10.kt:102` regarde le bouton une seule fois, sans l'attendre ; un écran très lent donnerait un faux rouge. Déduit du code, pas reproduit.
- Petit : ces recettes ne lisent pas la phrase affichée sur un morceau vide ; `RepApprootRougesTest.kt:161` la couvre.
- Précisions : la preuve des deux rouges de la CI 1238 est dans son essai 1 (l'essai 2 a été annulé, le run s'affiche donc « cancelled ») ; le changement de l'appli est b2d04805c0 (3eb4feeabf est son commit rouge), contenu dans 0b6cea0e et absent de l'intégration f63bece5d3.

Verdict : 0 bloquant, 0 grave

### CI 1239 : verte (2026-12-23, 23:22Z)

- Run 51457667317 sur 36633d40c7cb81d70a53b678d2ccfc3da28355e4, essai 1 : 23 travaux, 0 rouge, aucune relance. Les deux rouges de la CI 1238 sont partis.
- Les sept morceaux de la porte sont verts sur le même code (60f5be5dcb17) ; `prevol-controles` rejoué sur cette tête exacte (1119 s).
- Juge : 1068 écarts, 1069 avant. Aucun lot décroché : les 18 lots, c18t-01 compris, sont dans le paquet.
- Pas vert : 672 captures de référence périmées, 649 sur l'intégration (CI 1237), soit 23 de plus ; je n'ai pas regardé lesquelles. La CI n'en fait qu'un avertissement, mais `entree-paquet.sh --large` finit pour cette seule raison sur « ROUGE : n'entre pas » (code 1) : le juge et la CI sont verts. La CI 1237 du premier train a eu le même verdict « fermé ». Au chef de trancher l'entrée.
- Ce commit et le verdict d'`EN-COURS.md` sont des textes seuls, posés après la CI.
