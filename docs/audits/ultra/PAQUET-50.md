# Paquet 50 : LA PORTE (journal, tenu au fil de l'eau)

Base : intégration `9b03ff265` (paquet 51 dedans, banc-lots déjà entré, donc sauté). Branche `eq/paquet-50`.
Partage : cette discussion fait les lots en conflit et toutes les commandes de la porte ; PRÉPA-50 lève les refus sans conflit ;
ROUGES-50 répare les rouges du § 5, sauf la purge des clés orphelines (ici, en dernier). Queue : 44, 22, 81, 43.

| Heure (UTC) | Fait |
|---|---|
| 2026-12-24 | fiche copiée de l'essai `4b11f8c02d` |
| 2026-12-24 | porte 1 (02 03 04) refusée : 03 contre 48, `c18t_13.json` ; porte 1b : **02 et 04 entrés** (`6def0b773a`) |
| 2026-12-24 | porte 2 : **18 et 16 entrés** (`8140687f20`) |
| 2026-12-24 | porte 3 (05 09 17) refusée : 09 et 17 contre 66, `c18t_16.json` |
| 2026-12-24 | portes 4 et 5 : **05 entré** (`fd6cdcf78f`), **08 entré** (`ffa4ba8c19`) |
| 2026-12-24 | portes 6 à 9 : **03**, **38 09** (`586d0114b4`), **17** (`6e60646979`), **07 06** (`f99dbefa5b`) entrés |
| 2026-12-24 | porte 10 (15 25) refusée : 15 citait le filtre `*PartyMode*`, sans classe ; remplacé (`bd92d33852`), relu |
| 2026-12-24 | porte 12 : **25 entré** (`c70beedf1d`) ; porte 13 : **15 63 12 entrés** (`47eb06370f`) |
| 2026-12-24 | porte 14 (14 13 19) refusée à tort : la branche de 14 avait avancé pendant son pré-vol (ma faute) ; relancée telle quelle |
| 2026-12-24 | porte 15 : **14 13 19 entrés** (`f4a57e92d7`) |
| 2026-12-24 | porte 16 : **30 93 58 entrés** (`fe493a67e6`) |
| 2026-12-24 | porte 17 (36 73 39) refusée : 73 a deux bases communes avec le paquet depuis l'entrée de 58, le pré-vol prend l'ancienne et lui compte `c18t_63.json`. Depuis, chaque lot absorbe la tête juste avant sa porte (fusion propre seulement) |

**Ordre changé, et pourquoi.** Chaque lot racine a créé les 57 zones de textes vides dans un commit à lui (799 fichiers, aucune phrase).
Tant que ce commit-là n'est pas dans le paquet, `lots-ouverts.sh` compte tous les catalogues comme changés par les lots empilés dessus et
refuse un voisin qui n'y est pour rien. Les lots racines passent donc avant les empilés, un par un s'il le faut, chacun essayé avant par
`lots-ouverts.sh` sur une base simulée. Abandonné, jamais poussé : une fusion sans fichier changé sur la branche de 08 (puis de 17) pour y
ranger toutes les copies. Elle est inutile (05 puis 08 passent tels quels) et risquée : la copie de 17 est posée sur du vrai code, qu'une
telle fusion aurait annulé sans rien dire. Personne ne doit compter dessus.

**Remède au nœud des textes** (« deux lots ouverts touchent » `I18n.kt` ou un catalogue) : le lot absorbe la tête actuelle du paquet.
Fusion propre : pas de nouvelle relecture ; conflit résolu : relecture neuve. Ne jamais faire bouger la branche d'un lot pendant que son
groupe passe la porte. Ordre trouvé : 58 avant 73 ; 13, 14, 19 avant 39 et 40 ; 36 avant 64 ; 92 avant 40 ; 48 avant 75, 26 et 66.

**Remarques des relectures** (toutes « 0 bloquant, 0 grave »), à garder pour la lecture des rouges :
- 15 : classes voisines hors de ses `tests:`, laissées à la CI complète (HumanPadLivePersonasTest, CaptureMatrix*, Tour5AppProof4Test,
  BenchAmeneesTest, Tour11PadLiveVerdictsTest, A11yTargetsFixTest).
- 69 : `C18t25PartSheetTest#aFadeTooFarInTheSongIsNotSaidToLackACurve` contredit la 428 (§ 5.2) ; phrase orpheline de `c18t_25.json` (§ 5.3).
- 31 : `RepT17PadliveStillPadsTest#thePadsOnlyGrowWhilePlusFolds` rouge attendu, son retrait est dans 26 : les deux dans le même train.
- 39 : `CutLocalNoteScrollTest#theOldMessageBackUnderTheNoteDoesNotPullTheColumnDown` rouge attendu, mis à jour dans 46.
- 68 : sa gêne est réglée par 69 ; 58 : le 808 d'un pad n'est pas réimporté, sans le dire, s'il n'y a plus de place.
- 09 : « Enlever » retire tout ce qui est coché (V1-158, au chef de trancher) ; 38 : une phrase orpheline de `song.json` (purge du § 5.3).

---

# Paquet 50 : troisième train, répétition à blanc (lot TRAIN-3)

Branche d'essai `eq/train-3-essai`, partie de `ccr-80af1a1b-mn0wec` (`2eeb2d6538`). **Elle ne se fusionne jamais** : elle sert à trouver
conflits et rouges avant la vraie porte. Tête assemblée, code : `82b7b0099` (62 lots, aucune tête n'a bougé pendant l'essai).

## 1. Ordre d'entrée

Calculé avec `git merge-base --is-ancestor` : les indépendants d'abord, les empilés après ceux qu'ils contiennent.

| N° | Zone | Tête | Fusion d'essai |
|---|---|---|---|
| 1 | rep banc-lots | `424b0b65da` | `0f2cd237c` |
| 2 | c18t 11 | `2e976b3df` | `85c4184e6` |
| 3 | c18t 02 | `8990b1eaf` | `65b9adce6` |
| 4 | c18t 03 | `a24df7324` | `7b76d8060` |
| 5 | c18t 04 | `ddea3749f` | `b0c85ab39` |
| 6 | c18t 05 | `c09224b9f` | `56a1b903b` |
| 7 | c18t 06 | `8163963e1` | `0b2b0a5c3` |
| 8 | c18t 07 | `acdd3dfd6` | `b8e731a0e` |
| 9 | c18t 08 | `b4cab0817` | `0c054ed97` |
| 10 | c18t 09 | `33e93bf2b` | `39941d09d` |
| 11 | c18t 15 | `6a44655e9` | `fc0475782` |
| 12 | c18t 16 | `2e2e544a8` | `fa918dcb2` |
| 13 | c18t 17 | `8c0f39e46` | `21568d60b` |
| 14 | c18t 18 | `5cf21c4d8` | `15dacab79` |
| 15 | c18t 25 | `c976e9977` | `37d58ae10` |
| 16 | c18t 38 | `2b6e16fce` | `ddde9a20b` |
| 17 | c18t 58 | `da768d0f2` | `8b4b361e7` |
| 18 | c18t 60 | `ef19f79aa` | `515ff4ff2` |
| 19 | c18t 62 | `0c34af666` | `ecc3a4e31` |
| 20 | c18t 63 | `9ca86f82b` | `f7aa545a1` |
| 21 | c18t 12 | `2d79c5515` | `d975d927c` |
| 22 | c18t 14 | `b70069a1c` | `74bbe83e7` |
| 23 | c18t 30 | `911c1de3a` | `988578a2b` |
| 24 | c18t 36 | `54c709c74` | `b04898fd9` |
| 25 | c18t 59 | `c7a3dfb2c` | `9bdcc3c30` |
| 26 | c18t 61 | `fddb93bf2` | `31d36af59` |
| 27 | c18t 68 | `8f2ae8ced` | `2e5b97290` |
| 28 | c18t 73 | `e2d9836d2` | `a9879b20d` |
| 29 | c18t 93 | `52fab9109` | `dc13cf63b` |
| 30 | c18t 13 | `7f23caf37` | `5297c791f` |
| 31 | c18t 19 | `551bce716` | `3971dc3a3` |
| 32 | c18t 64 | `441e9b3ec` | `43bfa3447` |
| 33 | c18t 69 | `7fa4b5e74` | `2d7044a34` |
| 34 | c18t 65 | `dd1fba258` | `77ea3c125` |
| 35 | c18t 92 | `25cac421e` | `fbf1ae5ef` |
| 36 | c18t 20 | `17e78667a` | `18d87ecbd` |
| 37 | c18t 31 | `9d25b3b1b` | `cbd299a19` |
| 38 | c18t 39 | `139c323a3` | `54b786664` |
| 39 | c18t 40 | `41b3399d7` | `6a6946c91` |
| 40 | c18t 70 | `312ef071b` | `815ff1717` |
| 41 | c18t 46 | `eb5e1671b` | `a009f1d45` |
| 42 | c18t 48 | `25a7464d8` | `26ecd0273` |
| 43 | c18t 67 | `d68d5fe8a` | `a671b19ce` |
| 44 | c18t 21 | `f1a4dcbd2` | `42c571c15` |
| 45 | c18t 75 | `cda66a05d` | `223d5d2a5` |
| 46 | c18t 72 | `399969c40` | `892d86e28` |
| 47 | c18t 32 | `3dff0069d` | `dd4b9c753` |
| 48 | c18t 66 | `e7c2954be` | `5d631f379` |
| 49 | c18t 51 | `6963c5549` | `6a24ea9f4` |
| 50 | c18t 80 | `5fb5cf8e7` | `5c9508f13` |
| 51 | c18t 34 | `3d5611fe4` | `022138913` |
| 52 | c18t 55 | `3e5a6f781` | `b0f611578` |
| 53 | c18t n2 | `84295aa81` | `feac58b1a` |
| 54 | c18t 27 | `eb9f49e11` | `00b8098ea` |
| 55 | c18t 37 | `9d25d425e` | `c5b943e12` |
| 56 | c18t 26 | `afe07c6cb` | `0523f3512` |
| 57 | c18t n1 | `211d349c6` | `f0c245bb3` |
| 58 | c18t 33 | `6eb64e9fb` | `0983c006e` |
| 59 | c18t 53 | `af000d455` | `ac0555dac` |
| 60 | c18t 78 | `143d92790` | `2f2cd2810` |
| 61 | c18t 74 | `f952d23f1` | `38b4d0147` |
| 62 | c18t 50 | `ed0e31191` | `82b7b0099` |

- c18t-01 et c18t-10 sont déjà dans la base.
- 31 et 26 : 26 contient la tête de 31, donc 31 passe avant ou avec lui. La raison pour laquelle 31 ne peut pas entrer seul n'a pas été vérifiée.
- Douze têtes contiennent tout le reste : banc-lots, 11, 32, 33, n1, 74, n2, 78, 53, 65, 69, 50.
- Aucun commit des lots en vol, d'`ailleurs` ni de `doutes` dans les lots finis.
- `eq/c18t-ailleurs` et `eq/c18t-doutes` ne se fusionnent jamais.

## 2. Conflits

**Code : 2 distincts (3 arrêts).**

| Fichier | Lots | Résolution |
|---|---|---|
| `app/…/padlive/PadLiveScreen.kt`, vers les lignes 550 à 560 | 39 contre ce qui était entré ; le même revient à 74 | les deux gardés : `padWithRoom(height, room = NOTES_ROOM)` et `SOUNDS_LAND_MS = 300L`, une fois chacun |
| `app/…/remix/SongImportSheet.kt`, bouton « Mettre dans mon projet », vers la ligne 157 | n2 (AIL-42, plus de case libre) contre 11 (C18T-11, attendre les parties, passage en mesures) | les deux gardés : on attend les parties, puis `put(asked.copy(bricks = read.isNotEmpty() && partsWithoutBrick(project, read) == 0), read)` |

**Textes** : dans les catalogues `c18t_NN.json`, toujours un vide contre un rempli (le rempli gardé), jamais deux remplis. `I18n.kt` : liste des zones,
la plus longue gardée, 91 zones, chacune une fois. Contrôle sur la tête : 3184 JSON valides, aucune clé en double dans un fichier, aucune clé d'un lot perdue.

## 3. Commandes de la porte

Par trois au plus, dans l'ordre du § 1, chaque ligne après la mise à jour et la relecture des lots marqués « conflit » au § 6 :

```
scripts/bench/porte-paquet.sh --large eq/paquet-50 rep banc-lots
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t 11 02 03
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t 04 05 06
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t 07 08 09
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t 15 16 17
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t 18 25 38
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t 58 60 62
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t 63 12 14
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t 30 36 59
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t 61 68 73
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t 93 13 19
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t 64 69 65
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t 92 20 31
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t 39 40 70
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t 46 48 67
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t 21 75 72
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t 32 66 51
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t 80 34 55
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t n2 27 37
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t 26 n1 33
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t 53 78 74
scripts/bench/porte-paquet.sh --large eq/paquet-50 c18t 50
scripts/bench/entree-paquet.sh --morceaux eq/paquet-50
```

Pas jouées ici. `eq/paquet-50` est un nom proposé ; la branche n'existe pas.

## 4. Vérifications de la tête assemblée

Code testé : `82b7b0099` (les commits suivants ne touchent que ce fichier).

| Contrôle | Résultat | Durée |
|---|---|---|
| Compilation (modèle, appli, leurs tests) | verte | 8 min 42 |
| Tests du moteur, `engine_tests` et `engine_tests_counted` | verts, 0 échec ; aucun `rand`/`random` dans `libps_core.a` | 8 min, côte à côte |
| `lots-ouverts.sh c18t` sur la tête | aucun fichier commun entre les 11 lots encore ouverts | 8 s |
| `:project-model:test` en entier | 481 classes, 2 196 tests, **1 rouge**, 1 sauté | avec la ligne du dessous |
| `garde-transverse.sh` (ses classes), `garde-classes.txt`, les 312 classes `C18t*`, les autres tests touchés par un lot, les deux classes annoncées | 409 classes, 3 030 tests, **9 rouges**, 31 sautés (sièges et essais du banc surtout, aucune classe `C18t*`) ; aucune classe demandée sans résultat | 27 min 08 pour les deux lignes, trois machines virtuelles de front |
| Pré-vol des 61 lots, chacun sur la tête qui l'accueille | § 6 | environ 15 min à trois de front |

## 5. Rouges

### 5.1 `CountWordsTest`, deux tests : rouges seuls sur 03, 09, 25, 53 et 65

Logique du test rejouée hors Gradle sur la base (0 défaut), chaque lot et l'assemblage : chaque défaut est déjà là chez le premier lot
nommé, puis hérité par les lots empilés dessus ; l'assemblage n'en ajoute aucun.

| Test | Texte | Où | Lot fautif | Réparation proposée |
|---|---|---|---|---|
| `aCountedWordGoesThroughThePluralRule` | « Cette piste a déjà %d bouts, le maximum… » ; « Trop de bouts : une piste en garde %d au plus… » ; « Coupé jusqu'à %1$s seulement : une piste garde %2$d bouts au plus. » | `CutScreen.kt` 909, 910, 919 | 09 | limites jamais égales à 1 : les inscrire dans `never1` avec la raison |
| idem | « Rien n'a changé : un fondu se pose dans les %d premières mesures du morceau. » | `PartSheet.kt` 198, 208 | 25 | idem (longueur d'une courbe) |
| idem | « Le pad live %1$d tient maintenant « %2$s »… » | `StemBoardRouter.kt` 416 | 03 | un numéro de pad, pas un compte : `never1` avec cette raison |
| `everyCountHasItsFormsInEveryLanguage` | « Plus de brique libre pour les %d derniers bouts. » | `plurals.json` pl (few, many) et ar (two, few, many) | 03 | écrire les 5 formes |
| idem | « Transposée de %s demi-tons. » | idem | 65 | idem |
| idem | « %1$d pistes sur %2$d » et « cases à vider : %s » | idem | 53 | idem (10 formes) |

### 5.2 `C18t25PartSheetTest#aFadeTooFarInTheSongIsNotSaidToLackACurve` : 69

`a refusal is said:` vide (ligne 43). Le lot 69 (rythme-428) fait réussir le fondu après la mesure 256 ; l'ancien test exige son refus.
Écrit dans le rapport de 69 (ligne 17), qui n'a pas touché au fichier du lot 25. Réparation : remplacer l'ancien test par
`C18t69PartSheetTest#aFadePastBar256DoesNotSayTheSixteenCurvesAreTaken`, en citant la phrase de 428. 69 contient 25 : rouge seul sur 69.

### 5.3 `I18nCatalogTest#noTranslationIsLeftUnused` : clés orphelines, à purger en dernier

16 phrases × 14 langues = 224 clés (`scripts/i18n/purge-orphans.py --check`, sortie 1). Une seule purge, en queue de train, après le dernier lot :
faite plus tôt, un lot suivant en refait. Contrôle rejoué sur la tête seule des 12 lots nommés : chaque clé y est déjà orpheline (rouge seul). Les têtes seules en montrent d'autres, déjà réglées par l'assemblage (la base des lots les portait).

| Lot après lequel la clé devient orpheline (ordre du § 1) | Fichier et phrase |
|---|---|
| 05 | `padlive.json` : Prêt : ça part à la mesure |
| 06 | `ultra1z1.json` : Leurs pistes (voix, batterie, basse, le reste) se découpent en bouts pour tes pads ; « Garder » les range ici. |
| 30 | `mixer.json` : erreur de lecture ou de réseau |
| 30 | `mixer.json` : erreur de réseau |
| 69 | `c18t_25.json` : Rien n'a changé : le fondu est déjà là, ou les 16 courbes sont prises. |
| 48 | `ultra2z5.json` : Touche une case : ajoute une note. Touche une note : l'enlève. Appui long : son menu (copier, supprimer…). Gli |
| 32 | `restes.json` : Toutes les parties, sans les longues reprises : un titre d'environ 3 minutes. |
| 34 | `home.json` : Mise à jour impossible : %s |
| 55 | `audio.json` : Enregistrée à %1$d BPM, le morceau est à %2$d BPM : elle ne tombe plus pile sur le temps. |
| 55 | `record.json` : Recaler sur le tempo (%d BPM) |
| 55 | `rhythm.json` : Pad %d : qu'est-ce que tu mets dessus ? |
| 27 | `tour10mots.json` : Reprendre ton morceau sur un autre appareil : « Partager » › « Sauvegarder le morceau en .zip » (un .zip avec  |
| 26 | `padlive.json` : ▶ : lance la musique du projet et les pads allumés, en rythme. ■ arrête tout. |
| 26 | `padlive.json` : ▶ joue la musique du projet et les pads allumés. Touche un pad pour le lancer. |
| 53 | `tuto.json` : Presque fini ! |
| 50 | `restes.json` : Garde le doigt sur un effet : il joue tant que tu appuies, puis tout revient. Filtre et Roulement : monte le d |

### 5.4 `C18t65KitTest`, trois tests : seulement une fois assemblé (65 et 66) — NEUF, absent de la fiche

- `aLongKitNameIsNotCutInTheMiddleOfAWord` : attendu « Un kit au nom… », lu « Un kit au nom vraiment… ».
- `aLongKitNameOfOneWordSaysItGoesOn` : attendu « Superpercussionnis… », lu « Superpercussionnistes ».
- `theTileOfAPackOfAVeryLongNameIsMarked` : attendu la tuile marquée, lu aucune.

Cause : deux réparations du même défaut (C18-rythme-253). Le lot 66 (`0bc458700`, `DefaultNames.kitPad`) garde maintenant 23 lettres et pose
lui-même « … » après un mot entier. Le lot 65 (`KitAndPadSheets.kt`, `KIT_NAME_KEPT = 18`) croit encore les noms coupés net à 18 lettres.
Le 65 n'a pas le code du 66 ; joué sur la tête seule du 65 (`dd1fba258`), `C18t65KitTest` est vert.
**Vrai défaut pour l'utilisateur** : un pack au nom de plus de 23 lettres perd sa marque dans « Kit ▾ » (le troisième test). Les deux autres
sont des textes attendus dépassés : le nouveau nom est plus complet.
Réparation proposée (lot 65, après avoir absorbé 66) : `KitSheetContent` compare le nom affiché à celui que donne
`DefaultNames.kitPad(nom, 0)` avant « · », en gardant la règle des 18 lettres pour les projets déjà enregistrés ; mettre à jour les deux textes attendus.

### 5.5 `WhereUsedBadgeTest#eachTileSaysWhereItsPieceServesTheLatestFirst` : 55

Attendu « Live · Refrain · Pad 5 », lu « Live · Refrain · Pad 5 du Live ». Le lot 55 (`faac7404f`, `WorkshopScreen.kt`) a changé exprès le mot en
« Pad %d du Live ». **Rouge seul** : rejoué sur la tête du 55 (`3e5a6f781`).
Réparation proposée : le test ancien suit le nouveau texte (ligne 92), avec la phrase d'acceptation du 55 qui le remplace. Le chef l'a confié au lot 42
« s'il touche ses marques » : la cause n'est pas dans le 42, elle est dans le 55.

### 5.6 `MuteSoloEverywhereTest#everyScreenWithMuteOrSoloUsesTheSharedButtons` : 36

« A screen draws its own mute / solo icon: [RhythmScreen.kt] ». Le lot 36 (`ffcf73692`, `RhythmScreen.kt` l. 754) dessine un haut-parleur barré sur
les pads coupés. **Rouge seul** : la règle du test, appliquée au
fichier du 36, échoue ; elle passe sur la base. Rejoué rouge aussi sur le 55, qui porte le 36.
Réparation proposée : cette icône est un simple témoin, pas un bouton ; la sortir dans un petit composant de `MuteSolo.kt` (tenu par le lot 45) et l'appeler
depuis `RhythmScreen.kt`. Ne pas élargir le test.

### 5.7 `C18t04LiveKeysTest#theNamesShowUnderTheBlackKeysInBigLetters` : la rencontre de 04 et de 38

« Do is shown (Rect 0, 0, 0, 0) » : en 360 × 640 dp et lettres à 130 %, le nom de la touche est hors de l'écran.

| Tête jouée seule | Porte 04 | Porte 38 | Résultat |
|---|---|---|---|
| 92 `25cac421e` | oui | non | vert |
| 48 `25a7464d8` | oui | non | vert |
| 34 `3d5611fe4` | oui | oui | **rouge** |
| 51 `6963c5549` | oui | oui | **rouge** |

Le 38 n'a pas ce test, le 04 n'a pas le code du 38 : le rouge naît de leur rencontre, puis tous les lots partis des deux l'héritent (78 compris).
Cause, lue dans le code : le 38 (V1-100) laisse le panneau du Live descendre à `PANEL_MIN_BIG = 200.dp` en grandes lettres, en comptant sur le
défilement. Or l'onglet Notes (`LiveScreen.kt` l. 2124, `LiveNotes`) est une colonne sans défilement : les touches sortent du bas.
**Vrai défaut pour l'utilisateur**, pas un test dépassé.
Réparation proposée (lot 38, ou le tenant de `LiveScreen.kt` et `LiveNotes.kt`) : faire défiler l'onglet Notes, ou lui garder un minimum assez haut pour
ses touches ; ne pas toucher au test, sauf un « faire défiler jusqu'au nom » si le défilement est choisi.

### 5.8 Qui répare quoi

| Rouge | Lot | Seul ou assemblé | Nature |
|---|---|---|---|
| `CountWordsTest` (2) | 03, 09, 25, 53, 65 | seul | formes du pluriel |
| `C18t25PartSheetTest` (1) | 69 (rejoué rouge sur `7fa4b5e74`) | seul | test ancien à remplacer |
| `I18nCatalogTest` (1) | 12 lots, purge en dernier | seul | 16 clés orphelines |
| `C18t65KitTest` (3) | 65 après 66 | **assemblé seulement** | vrai défaut, 2 textes attendus à suivre |
| `WhereUsedBadgeTest` (1) | 55 | seul | test ancien à suivre |
| `MuteSoloEverywhereTest` (1) | 36 | seul | règle « partout » |
| `C18t04LiveKeysTest` (1) | 38 avec 04 | à la rencontre des deux | vrai défaut |

Pas joué : la CI de GitHub, les captures (Roborazzi), les classes de l'appli hors des filtres ci-dessus, le balayage du tuto et les rejeux. Pas prouvé non plus :
les réparations proposées, qui sont des pistes.

## 6. Pré-vol des lots : relectures et rapports à refaire

Chaque lot joué par `scripts/bench/pre-vol.sh c18t NN` sur la tête qui l'accueille. « Deux lots ouverts » n'a pas été contrôlé lot par lot
(seulement sur la tête finale, § 4). Prêts tels quels : **13, 26, 40, 64, 65, 66, 69, 72, 73, 80**.

| Motif de refus | Lots | À faire |
|---|---|---|
| Conflit de textes seulement (un catalogue vide contre un rempli, `I18n.kt`) | 11, 02, 03, 04, 05, 06, 07, 08, 09, 15, 16, 17, 18, 25, 38, 68 | le lot absorbe la tête (le rempli gardé, 91 zones), puis relecture neuve |
| Conflit de code | 39, 74 (`PadLiveScreen.kt`), n2 (`SongImportSheet.kt`) | idem, résolution du § 2, relecture neuve du fichier |
| Relecture dépassée par des fusions des lots 01 et 10 seulement (textes) | 59, 60, 61, 62, 63 | relecture neuve de la fusion |
| Changé après « relu : », mais seulement ses propres textes (rapport, décisions) | 11, 02, 05, 07, 08, 12, 14, 19, 20, 30, 33, 37, 39, 46, 58, 67, 75, 93, n1, n2 | une ligne « relu : » sur la tête ; aucun code à relire |
| Pas de ligne « fichiers: » | 05 | l'écrire |
| Ligne « fichiers: » incomplète, code : `PadLiveScreen.kt` | 38, 30, 92, 20, 39, 74 | compléter |
| Ligne « fichiers: » incomplète, classes de test | 02 (11 fichiers), n2 (5) | compléter |
| Ligne « fichiers: » incomplète, textes seulement | 11, 08, 15, 17, 18, 59, 61, 68, 31, 70, 48, 67, 21, 32, 51, 34, 55, 27, 33, 78, 50 (et 02, 38, 92, 20, 39, 74) | compléter, ou empiler le lot sur sa base fusionnée |
| `engine/` touché sans ligne « mesure avant: » | 03, 62 | mesurer, l'écrire |
| Zone du tuto sans ligne « controle: » | 36 (`RhythmScreen.kt`), 48 (`PianoRoll.kt`), 53 (`PianoRoll.kt` et le tuto) | siège de contrôle du tuto sur la branche |

Aucun rapport n'a été refusé pour une ligne « chemin: ».

### Suite du journal (portes 18 à 20)
- Porte 18 : 36, 73 et 39 entrés (tête 9fdf8f0a85). La file fait maintenant absorber la tête du paquet à chaque lot juste avant sa porte.
- Porte 19 : 11, 92 et 20 refusés à cause de 11 seul (`SongImportSheet.kt` partagé avec n2, encore ouvert). Remède : n2 est posé sur 11 (479b21335d), relu à neuf : 0 bloquant, 0 grave. Le bouton « Mettre dans mon projet » attend les parties (11) et ne fait de briques que si chaque partie a sa place (n2).
- Remarque du relecteur de n2, à trier après le train (gêne, cas rare) : import validé pendant « Je cherche les parties… » avec trop peu de briques libres : la chanson entre sans briques et sans le dire, et au-delà de 256 mesures sa fin est coupée.
- 33 attend 57a (`RemixScreen.kt`) ; signalé au chef.
- 48 est le verrou de la fin : 75 26 66 51 34 55 27 37 n1 attendent son entrée (PRÉPA-50).

### Suite du journal (portes 20 à 23)
- Porte 20 : 11 refusé contre `eq/c18t-57a` (`SongImportSheet.kt`), un lot hors du train. 11 sort de la file ; 92, 20 et 59 repassent sans lui.
- Porte 21 : 92, 20 et 59 entrés (b4cd700f3a). Porte 22 : 40, 64 et 31 entrés (a63c85360b).
- Voisins hors du train, dits au chef : `SongImportSheet.kt` bloque 11 et n2 (57a, 77, 79, 82, n4, n5, n8, n9, n10) ; `PartIntents.kt` bloque 68 et 69 (76a, n3, n6) ; `RemixScreen.kt` bloque 33 (57a). Remède : ces lots prennent la tête de n2, de 68 et 69, de 33. Pas touchés sans son accord.
- 74, 22, 81, 43 et 44 ont pris le paquet (a63c85360b), puis 60, 62, 68 et 69 (44 : aussi 31). Conflit seulement dans `PadLiveScreen.kt` pour 22, 81 et 43, deux déclarations interverties. Relus à neuf : 0 bloquant, 0 grave chacun. La réunion des cinq compile ; leurs tests n'ont pas été rejoués.
- Remarques à trier après le train : 22, un effet relâché, retouché puis relâché dans le tout dernier temps d'une prise peut rester allumé si le morceau continue (`writeTake`, `Performance.kt`, lu, pas rejoué) ; 44, l'annonce de mise à jour dit encore « Nouvelle version 0.… » (`AppRoot.kt`).
- 48 : siège b recalé, 3 graves dans le tuto Acid house, siège témoin en cours chez PRÉPA-50 pour savoir s'ils existaient avant lui.
- ROUGES-50 : réparations finies sur `eq/c18t-r50` (171ceefef2), à prendre une fois les lots entrés.

### Suite du journal (portes 23 à 26)
- Porte 23 : 61, 21 et 67 entrés (86159dcad0). Porte 24 : 46, 32 et 65 entrés (eff2db58a8). Porte 25 : 72 et 70 entrés (a521e8e0d1). Porte 26 : 60 et 62 entrés.
- 60 et 62 semblaient bloqués par `eq/c18t-91a` (hors du train). Fausse piste : il suffisait que 80 prenne la tête du paquet (e7dc1e0d69, fusion propre).
- Porte 27 (48 75 37) refusée : 37 est posé sur 51 et 55, qui passent donc avant lui. Ma faute d'ordre ; relancée 48 75 51, puis 55 37 34.
- 48 prêt (b42d528770) : ses 3 graves du tuto Acid house existaient avant lui, prouvé par le siège témoin de PRÉPA-50.
- **Wagon décroché : 53** (siège c53/b : chapitre 2 d'Acid house bloqué, défaut neuf du lot, V1-256), avec **22 et 81** posés dessus.
- 78 et 50 ont pris a521e8e0d1 (conflit : deux déclarations interverties dans `PadLiveScreen.kt`), relus à neuf : 0 bloquant, 0 grave.
- Voisins hors du train, mesurés paire par paire ; remplace la liste d'avant. 33 : 57a. 68, 69, 78 et 74 : 76a et n3. 74 : aussi n4, n8 et n10. n2 et 11 : n4, n8 et n10. Demandé au chef ; branches pas touchées sans son accord.

### Suite du journal (portes 28 à 30)
- Porte 28 (48 75 51) refusée : les contrôles jugent chaque lot contre le paquet d'avant la porte ; un lot empilé passe donc dans une porte suivante, jamais avec sa base. File refaite par étages.
- Porte 29 : 48 entré (3c6a167199). Porte 30 : 75 et 51 entrés (61c819afe5).
- Voisins hors du train libérés : 57a (0b83f7992c) a pris 33 et n2 ; n4, n8 et n10 ont pris 74 et n2. 76a (c77df5b2cb) et n3 (4786426570) ont reçu 68 et 69 de ma main, avec l'accord du chef, sans conflit ; 74 n'y entrait pas proprement (`PadLiveScreen.kt`), il n'y est donc pas.
- Décrochés : 53, avec 22, 45 et 81 qui le contiennent.
- Essai à blanc de la réunion (presque tous les lots, les sept corrections de ROUGES-50, la purge) : tout compile, les 248 filtres de tests, les classes de garde et la partie 1 des contrôles rapides sont verts. Ce n'est qu'un essai : les morceaux restent à jouer.

### Suite du journal (portes 31 et 32)
- Porte 31 : 55, 34 et 66 entrés (3c8048a610), en 1 h 35 environ. Cause : pour chaque fichier arrivé après la relecture, le contrôle recalcule les bases communes du lot et du paquet (jusqu'à 14 bases, 3 000 fichiers). Remède sans rien enlever au contrôle : le lot prend la tête du paquet, puis une vraie relecture neuve.
- Relus ainsi à neuf, 0 bloquant et 0 grave chacun : 26, 50, n2, 78, 44, 43, 37, 27, 80, n1 et 33. Aucun test joué par ces relectures.
- Porte 32 : 37, 27 et 80 entrés (34e84b6731), en 3 minutes environ. 55, 34 et 66 étaient entrés entre la tête relue et la tête présentée de 37, 27 et 80 : seule la fusion, propre, a été vérifiée.
- **74 sort de la file : 1 grave.** « Recaler » ne fait rien sur une boucle étirée alors que l'écran demande d'y toucher (`AudioTracksScreen.kt`, `offTempo`, contre `realignTake`). Le chef confirme ; son auteur répare. 43 et 44 ne contiennent pas 74.
- Voisins hors du train, remesurés avec les têtes neuves de 43, 44, 78, n2, 50 et 26 : aucun refus, 74, 22 et 81 restés ouverts compris.
- Remarques à trier après le train : 27, un nom finissant par un nombre allume le renommage et « Refaire l'export » perd le nom tapé ; 80, après ↶ puis ↷ d'une piste ajoutée, « Garder » n'a plus ce qui y avait été joué ; 33, un téléchargement relancé qui échoue à l'identique reste armé ; n1, une prise décalée au départ doux sort plus faible pendant 5 ms.

### Suite du journal (portes 33 à 37, décrochés)
- Porte 33 : n1 et 26 entrés (66c38d54e2). Porte 34 : 50 refusé, `PadLiveScreen.kt` partagé avec `eq/c18t-n12`, un lot fini né après l'essai. La fusion de 50 dans n12 est en conflit : rien n'est poussé.
- Porte 35 : 68 et 11 refusés à cause de 11 seul (`SongImportSheet.kt`, 82). 82 (8f0ee03fc1) et n5 (e70fa390d2) ont pris la tête de n2, fusion propre, accord du chef. Porte 36 : 68 entré (a4cc27c336).
- Erreur à moi : mes essais « paire par paire » acceptaient 11 contre 82, que le vrai contrôle refuse. La ligne « aucun refus » plus haut ne vaut donc rien ; remesuré avec toutes les branches ouvertes présentes.
- **Wagons décrochés : 50, 74, 78 et 43**, en plus de 53, 22, 45 et 81. 74 : encore un grave (« Refaire » allonge la boucle d'un pas) ; 78 et 43 changent `RhythmViewModel.kt` comme lui. Décision du chef.
- Répétition de la réunion réduite (68 69 33 11 n2 44, les sept réparations de ROUGES-50, la purge) : aucun conflit, 206 clés orphelines retirées, tout compile, `:project-model:test` vert. Une répétition seulement.
- Porte 37 : 69 et 33 entrés (354f63e740). Porte 38 : 11 entré (b89c0b7b4a). Porte 39 : n2 et 44 entrés (be04c03f2a). **58 lots entrés, plus aucun à attendre.**
- Clôture : les sept commits de code de ROUGES-50 repris dans l'ordre, sans conflit, puis la purge (206 clés orphelines : 14 phrases dans 14 langues, 10 clés de pluriel ; `--check` à 0). Chacun a sa ligne « correction: » dans `portes/paquet-50.txt`.

### Morceaux de la porte (code de fffe1c2df)
| Morceau | Machine | Résultat |
|---|---|---|
| rejeux-1 (avec le self-test) | 1 | vert, 3451 s |
| filtres | 2 | vert, 1867 s |
| prevol-classes | 3 | vert, 845 s |
| traces, prevol-garde, prevol-modele, prevol-controles | 1, 2, 2, 3 | joués après cette note : voir leurs tampons sur `eq/porte/paquet-50/…` |

### Relecture neuve de la clôture (sept réparations et purge)
relu : 9c169a904b91e607afc18a4dc85cdcb218b10ec1 (plage be04c03f2a..9c169a904b). Aucun test joué par le relecteur.
- Reprises identiques aux originaux (`git patch-id`, sept sur sept). Purge : 14 phrases dans 14 langues et 6 formes de pluriel (10 clés), aucune encore écrite dans l'appli.
- Mineur : `RepPadliveMessageTest.kt:146` montre encore une phrase purgée ; ce cas ne mesure plus que le français.
- Mineur, déjà là avant : `KitAndPadSheets.kt:113-116`, un pack au nom de 18 lettres pile s'affiche coupé (« Sélection Boom… »).
- Mineur : `LiveNotes.kt:163-168`, dans un panneau très bas il peut falloir défiler pour lire « Retouche-la pour arrêter ».
- Mineur : `C18t04LiveKeysTest.kt`, `everyKeyPlaysUnderASlidingFinger` passe sans rien dire une touche absente en « Gamme ».
Verdict : 0 bloquant, 0 grave

### « traces » : ROUGE en 393 s, sur 4808319c68 (sans boost)
- Refus : « the judge goes up (915 → 1192) ». Le portail a tout défait, rien n'est posé, aucune zone tracée.
- Une part est fausse : le 915 (trace de `rep-banc-lots`) vient d'un clone à l'historique incomplet, plus de 330 de ses lignes disent « introuvable ». Rejoué ici avec tout l'historique et le même résumé : 1091 sur l'intégration 9b03ff265, 1270 sur le paquet.
- Une part est vraie : 179 de plus, soit 58 « fusion sans trace » (que « traces » règle au fil des lots) et **121 écarts neufs** : 74 « vert » sans rouge du même test, 47 « rouge » sans vert.
- Par lot : 21×16 31×10 n2×9 19×9 08×9 13×7 46×5 03×5 73×4 59×4 72×3 44×3 37×3 18×3 04×3 75×2 55×2 48×2 36×2 33×2 07×2, et un chacun pour 68 66 40 39 38 34 26 15 06 ; 7 viennent des réparations de ROUGES-50.
- Dans l'exemple regardé (`06c9f2f` rouge, `032a173` vert), la paire existe mais les deux sujets diffèrent d'une parenthèse. Les autres n'ont pas été lus un par un.
- Rien contourné : ni PS_JUGE_BOOST, ni ligne ajoutée à `juge-ecarts-voulus.tsv` (gelé). Décision demandée au chef.

### « traces » : réponse du chef, option A
- Intégration `072d4edc35` fusionnée (textes seuls : ligne de boost datée jusqu'au 2026-12-25 23:59, décision, leçon). Historique complet : `--is-shallow-repository` dit false.
- « traces » se rejoue avec PS_JUGE_BOOST=1, pour ce seul morceau. Lu dans `fusion-equipes.sh` : à l'étape traces, le boost ne change que la hausse du juge ; captures, siège du tuto et états du registre ne sont lus qu'aux étapes contrôle et fusion, passées sans boost.

#### Dette du juge : les 121 écarts neufs (à solder par un lot à part)
Comptés par `verifie-chantier.py --resume` : tête `4808319c68` moins intégration `9b03ff265`, sans les « fusion sans trace ». « clôture » = hors des fusions de lots (commits de ROUGES-50).

| Lot | Commit | Sujet | Écart |
|---|---|---|---|
| 03 | `3da48ea` | vert: a piece heard stops when the Remix page is left (C18T-03, review) | vert sans rouge |
| 03 | `8c43d17` | rouge: a piece heard goes on once the Remix page is left (C18T-03, review) | rouge sans vert |
| 03 | `a9fe88c` | vert: pieces of the song sent to the Live, the pads and the tracks (C18T-03) | vert sans rouge |
| 03 | `c0b3b61` | vert: the Polish count of pieces left reads right for every number (C18T-03) | vert sans rouge |
| 03 | `c3a7589` | rouge: pieces of the song sent to the Live, the pads and the tracks (C18T-03, 14 points) | rouge sans vert |
| 04 | `6de6b15` | vert: C18T-04 V1-151 the black keys stop above the names; V1-171 the arrow beside the row, never over a chip | vert sans rouge |
| 04 | `f145a51` | vert: C18T-04 the track row's arrow is 24 dp wide to the touch | vert sans rouge |
| 04 | `feb6ca6` | rouge: C18T-04 V1-151 the black keys hide the names of a squeezed piano | rouge sans vert |
| 06 | `1de5438` | vert: library and kept sounds, buttons on the right and folders back (C18T-06) | vert sans rouge |
| 07 | `1e5601c` | vert: C18T-07 refused creations said, Pad Live's own song, takes in copies, files gone, ways back home | vert sans rouge |
| 07 | `78e9ceb` | rouge: C18T-07, new songs refused in silence, Back to the home screen, copies made during a take, files gone | rouge sans vert |
| 08 | `1d23c9d` | vert: V1-067 a remix's own drums are a rhythm | vert sans rouge |
| 08 | `7b393ab` | vert: V1-064 V1-148 V1-180 another sound under the hint, the ways out in sight, the count on one line | vert sans rouge |
| 08 | `892ba1f` | vert: C18-tuto-06 C18-tuto-07 V1-068 a choice is made once, or its reason is said | vert sans rouge |
| 08 | `9e15ddf` | rouge: another sound to touch, ways out in view, plan count at 200 % (V1-064, V1-148, V1-180) | rouge sans vert |
| 08 | `d2500f1` | vert: C18-tuto-04 a check asked for during the Guide's measure is heard | vert sans rouge |
| 08 | `ea35168` | rouge: melody's sound without a melody, remix's own drums (V1-068, V1-067) | rouge sans vert |
| 08 | `eb22f25` | rouge: Guide buttons touched while it measures (C18-tuto-04, 06, 07) | rouge sans vert |
| 08 | `f73a987` | vert: V1-068 « Le son de la mélodie » opens a melody, never a pad or a bass | vert sans rouge |
| 08 | `fc96811` | vert: V1-148 the ways out leave the mix's faders whole above the panel (Coquille7GuideOnMixTest was red) | vert sans rouge |
| 13 | `172c1be` | rouge: the song and the tempo touched while a voice is sung (C18T-13) | rouge sans vert |
| 13 | `8488615` | rouge: the cells of the Live that record (C18T-13) | rouge sans vert |
| 13 | `8f6df1c` | rouge: « Écouter » during a voice take stops the music (C18T-13) | rouge sans vert |
| 13 | `a06b7b0` | rouge: headphones out, app away: the engine stops under the Pad Live take (C18-live-79) | rouge sans vert |
| 13 | `b4132c4` | rouge: headphones out during a Pad Live take (C18T-13) | rouge sans vert |
| 13 | `b4ae92a` | vert: « Écouter » during a voice take, headphones out with the app away (C18T-13) | vert sans rouge |
| 13 | `e92fe6e` | vert: the audio cells of the Live and the song held while a voice is sung (C18T-13) | vert sans rouge |
| 15 | `8840fa0` | rouge: C18t15PaceTest#aBouncedTouchIsNotSaidTooFast (C18-live-69) | rouge sans vert |
| 18 | `7297aa2` | vert: the piano roll's news of a longer loop leaves by itself | vert sans rouge |
| 18 | `99f4dd1` | vert: piano roll, the 13 defects of lot C18T-18 | vert sans rouge |
| 18 | `f4bc372` | rouge: piano roll, the 13 defects of lot C18T-18 (19 app tests and 4 model tests red) | rouge sans vert |
| 19 | `217f9d5` | vert: C18T-19, a deleted track fades out and comes back silent | vert sans rouge |
| 19 | `21a936c` | vert: C18T-19, a track given back costs a song load no more than its share | vert sans rouge |
| 19 | `2642b7c` | rouge: C18T-19, eleven engine tests for the song, the tracks, the pump and the synth | rouge sans vert |
| 19 | `28257ea` | vert: C18T-19, the Remix song follows the arrangement, its pieces never click | vert sans rouge |
| 19 | `2d15b27` | vert: C18T-19, a started note ends on its written step after a tempo change | vert sans rouge |
| 19 | `82552f7` | rouge: C18T-19, two notes that touch slide into each other after a tempo change | rouge sans vert |
| 19 | `8810f21` | vert: C18T-19, the pump follows the kick shifted off its step | vert sans rouge |
| 19 | `98a35d6` | vert: C18T-19, notes that touch stay apart through tempo changes | vert sans rouge |
| 19 | `ff0b2ed` | vert: C18T-19, synth curves glide and a slide goes back to the key still held | vert sans rouge |
| 21 | `032a173` | vert: the version before the session keeps its sounds (C18-fichiers-01, model) | vert sans rouge |
| 21 | `06c9f2f` | rouge: the version before the session keeps its sounds | rouge sans vert |
| 21 | `14d5cf2` | rouge: notes imported on the second track, cell copied into the next part | rouge sans vert |
| 21 | `22b5e0a` | rouge: a sound removed from a damaged list, a message about a removed sound, a whistle filed with the kicks | rouge sans vert |
| 21 | `25fadcf` | rouge: a Remix cell in the files of a track by track export | rouge sans vert |
| 21 | `269d97e` | vert: the refused second share says « partage », never « export » (Tour11NoTechWordTest) | vert sans rouge |
| 21 | `26dde7b` | vert: a take's pads sound as they were played, in time and at their pitch (C18-moteur-29, C18-live-01) | vert sans rouge |
| 21 | `559f4de` | rouge: export notice, kept sound, pages, new pad sound, drum kit | rouge sans vert |
| 21 | `5918bf6` | vert: a kept sound that could not be written is said after « gardé »; old remix export tests get a song they can read | vert sans rouge |
| 21 | `64c6081` | rouge: the kept whistle, tests that wait for the right project | rouge sans vert |
| 21 | `800d62b` | vert: shared songs wait for their sounds and keep their tempo, remix passages in one file, MIDI on the track shown, next part, kit, kept sounds (C18T-21) | vert sans rouge |
| 21 | `845bb09` | vert: a sound removed from a damaged list, a whistle filed with the kicks, a pad's settings kept for its new sound (C18T-21, model) | vert sans rouge |
| 21 | `86b64b3` | rouge: a song shared while it loads or while the tempo moves | rouge sans vert |
| 21 | `ef75b25` | vert: a remix passage in one file only, the files add up to the mix; a kept cry is no kick (C18-remix-209, V1-166) | vert sans rouge |
| 21 | `f193fab` | rouge: pad sounds in a take keep their pitch, length and beat | rouge sans vert |
| 21 | `f615301` | rouge: a cancel after the end blocks the next share (the test now waits for the share) | rouge sans vert |
| 26 | `03b7f0c` | vert: Pad Live, the name field and the words of ▶ (C18T-26) | vert sans rouge |
| 31 | `0425178` | rouge: the pads written after a take, and a pack of one pad, end the undo offers (C18T-31) | rouge sans vert |
| 31 | `06ce08a` | vert: Pad Live's words, take line, low pads, undo, held effects and tempo (C18T-31) | vert sans rouge |
| 31 | `1fdd76a` | rouge: Pad Live's words, undo, held effects and riser (C18T-31) | rouge sans vert |
| 31 | `5e6f659` | rouge: the red button lying down, whole in every language (C18T-31) | rouge sans vert |
| 31 | `7e30453` | rouge: the red button is cut lying down on a 640 dp wide phone | rouge sans vert |
| 31 | `8a5501b` | vert: the red button is whole at every width lying down, « Plus » open too | vert sans rouge |
| 31 | `93934be` | vert: the red button is whole lying down on a 640 dp wide phone, its help said by the bar | vert sans rouge |
| 31 | `9b5d5d8` | rouge: Pad Live's words, take line and low pads in every language (C18T-31) | rouge sans vert |
| 31 | `9db5183` | vert: the pads written after a take, and a pack of one pad, keep the undo offers (C18T-31) | vert sans rouge |
| 31 | `f2f85c2` | rouge: the red button is still cut in two languages on a 761 dp wide phone lying down | rouge sans vert |
| 33 | `2522f0e` | vert: the number of pieces is known as the delete window opens | vert sans rouge |
| 33 | `3d4cfef` | vert: « Supprimer » waits for the number of pieces, the Turkish date says « from that day » | vert sans rouge |
| 34 | `02c0184` | vert: a real choice at the same place is never swallowed (C18T-34) | vert sans rouge |
| 36 | `8adbcd6` | vert: C18T-36 the Turkish beat is a beat, report completed after its first review | vert sans rouge |
| 36 | `d24074c` | vert: C18T-36 a bar chosen by hand still shows under a held finger | vert sans rouge |
| 37 | `48b253d` | rouge: C18T-37 instrument voices and audio tracks (nine defects) | rouge sans vert |
| 37 | `6d19cb7` | vert: C18T-37 effect knob curves move without steps | vert sans rouge |
| 37 | `b324ab1` | vert: C18T-37 instrument voices and audio tracks (eight of the nine defects) | vert sans rouge |
| 38 | `ffe807f` | vert: C18T-38 le badge ne prend plus la hauteur du panneau | vert sans rouge |
| 39 | `aaef8d9` | rouge: un long message qu'on fait glisser reste là | rouge sans vert |
| 40 | `b96f668` | vert: C18T-40, the app's own library keeps its name in the public report | vert sans rouge |
| 44 | `0f6f1c8` | rouge: C18T-44, fresh review: the rail's names with a bigger phone font in each language, the song's name next to the mode chip | rouge sans vert |
| 44 | `4129de4` | vert: C18T-44, fresh review: the rail's names whole with a bigger phone font, the mode chip judged on the row drawn | vert sans rouge |
| 44 | `9418fd6` | vert: C18T-44, the news lines are written in the code, so the purge of unused translations keeps them | vert sans rouge |
| 46 | `363ed31` | vert: cut curve gestures, sixteen pads lying down, bars after a retouch (C18T-46) | vert sans rouge |
| 46 | `4fb24be` | rouge: cut curve, chip, messages, destinations (C18T-46) | rouge sans vert |
| 46 | `5c4e3ce` | rouge: C18T-46, a loop whose ends move cuts what is heard; a stem emptied by hand is cut again | rouge sans vert |
| 46 | `b10f1eb` | vert: chip above the curve, steady send bar, board's answer over the page, a place asked first, pads told as they are | vert sans rouge |
| 46 | `b5ef059` | vert: C18T-46, a loop whose ends move follows what is heard; a stem emptied by hand stays empty | vert sans rouge |
| 48 | `d324017` | vert: the strength in the note's menu has its name and value; the lot's decisions | vert sans rouge |
| 48 | `feefdfb` | vert: Korean in the app's register, the density's value reads AA under the pinned button | vert sans rouge |
| 55 | `1e875b2` | rouge: a workshop piece sits on a Live pad, not a drum pad (C18T-55) | rouge sans vert |
| 55 | `56bfafe` | vert: V1-240 the « Sans limiteur » button stands on the WAV line, big text included | vert sans rouge |
| 59 | `3baeff0` | vert: the song's chords move the 808, takes, late followers and the Sub; examples and demo in key; slow strums whole | vert sans rouge |
| 59 | `57b512b` | rouge: the song's chords (808, Sub, 3/4, takes, late followers, 303), examples and strum | rouge sans vert |
| 59 | `c9100dd` | rouge: a bass held on one note, a Sub left out alone, asked to follow later | rouge sans vert |
| 59 | `edfa29f` | vert: a bass held on one note, a Sub left out alone, asked to follow later; the 303 too | vert sans rouge |
| 66 | `4dae2bf` | vert: the stem of a cut comes from a checked source (C18-rythme-299), decisions of the lot | vert sans rouge |
| 68 | `22f2200` | rouge: the part sheet's buttons keep what the part sounds like | rouge sans vert |
| 72 | `20e12b7` | rouge: a kit silenced by another sound, and the files of a track by track export | rouge sans vert |
| 72 | `394b9fa` | vert: a kit silenced by another sound, a pad fitted after a demo, a name with a dot | vert sans rouge |
| 72 | `ce095b0` | vert: the files of a track by track export | vert sans rouge |
| 73 | `241f5fa` | rouge: a copied track keeps its own notes | rouge sans vert |
| 73 | `55d3d30` | rouge: nothing of a deleted track is left to the next one | rouge sans vert |
| 73 | `794a77d` | vert: a copied track keeps its own notes; nothing of a deleted track is left to the next one; an added or copied track ducks under the kick | vert sans rouge |
| 73 | `b0df247` | rouge: an added or copied track ducks under the kick | rouge sans vert |
| 75 | `8ca9ad5` | vert: C18T-75 arpeggiator and sustain left on, shown in the simple notes view | vert sans rouge |
| 75 | `c2e4830` | rouge: C18T-75 arpeggiator and sustain left on, unseen in the simple notes view | rouge sans vert |
| clôture | `03d9817` | vert: the cut's limits and the fade's bars go through the plural rule, with the missing Polish and Arabic forms | vert sans rouge |
| clôture | `3296fd4` | vert: the old test on a fade past bar 256 follows C18T-69, and keeps « no curve is lacking » past bar 1024 | vert sans rouge |
| clôture | `3a607da` | vert: Live notes, the keys keep their height in a low panel, the settings scroll above | vert sans rouge |
| clôture | `4940ddc` | vert: the shelf's badge test follows « Pad 5 du Live » (C18T-55) | vert sans rouge |
| clôture | `66f9060` | vert: « Kit ▾ » marks a pack of a long name, its name ends after a whole word, saved projects too | vert sans rouge |
| clôture | `dc30b97` | vert: the crossed speaker on a cut pad comes from the shared MuteSolo | vert sans rouge |
| clôture | `f466276` | vert: a live pad's number is no longer read as a count, « Le pad live 7 : il tient maintenant… » | vert sans rouge |
| n2 | `0463b7a` | vert: the tuner gives a low note with a loud second partial its own octave (AIL-45) | vert sans rouge |
| n2 | `062333f` | vert: the simple mix can say a drum sound is cut (AIL-51, the drawing only) | vert sans rouge |
| n2 | `14e9358` | vert: a mains hum lowers no right note, and a hurried import says the bricks are full (AIL-45, AIL-42) | vert sans rouge |
| n2 | `191d9d3` | rouge: a mains hum lowers a right note, and a hurried import says nothing of the full bricks (AIL-45, AIL-42) | rouge sans vert |
| n2 | `29cf523` | vert: a rise cut by a shorter loop is described as it is heard (AIL-34) | vert sans rouge |
| n2 | `30b4fc0` | vert: a bassoon is not treated as a bass (AIL-36) | vert sans rouge |
| n2 | `c1f24a7` | vert: a name typed then the piece deleted comes back with the undo (AIL-43) | vert sans rouge |
| n2 | `cb38820` | vert: the import sheet says beforehand that the parts have no free brick (AIL-42) | vert sans rouge |
| n2 | `cd6feda` | rouge: C18T-N2 small free files (cut rise, bassoon, no room for bricks, erased name, tuner octave, cut pad) | rouge sans vert |

Atelier de « traces » : un clone neuf à l'historique complet (toutes les branches), juge rejoué dessus : sortie identique ligne à ligne (1270 écarts), 94 s au lieu de 360 s. L'ancien atelier traînait 4,5 millions d'objets git en vrac.

### État des morceaux avant les contrôles rapides
| Morceau | Tête jouée | Verdict | Durée |
|---|---|---|---|
| rejeux-1 (self-test compris) | `fffe1c2df7` | vert | 3451 s |
| filtres | `fffe1c2df7` | vert | 1867 s |
| prevol-garde | `fffe1c2df7` | vert | 1062 s |
| prevol-classes | `fffe1c2df7` | vert | 845 s |
| prevol-modele | `4808319c68` | vert | 396 s |
| traces, sans boost | `4808319c68` | rouge (915 → 1192) | 393 s |
| traces, avec le boost daté | `063453f6ad`, pousse `5a5a0cdd07` | vert | 6135 s |

- Même empreinte de code partout : `d37d1029ae`.
- Le boost n'a parlé qu'une fois : « 02 : the judge goes up (915 → 1192) — said, not refused ». Aucune ligne « deferred » ni « accepted in boost mode ». Les 57 lots suivants passent sans lui, le compte finit à 1192.
- Reste `prevol-controles`, joué sur la tête qui porte ces lignes ; son verdict va au chef par message, pas ici (un commit de plus l'obligerait à se rejouer).

### CI complète n° 1243 : ROUGE, et sa correction (accord du chef, 24 décembre, 18:22 UTC)
- Tête d9a67056cc, deux passages (la relance unique est consommée). Un seul rouge : `T4PadNamesClearOfFxTest`, 5 cas, « no FX badge » ; « Build, unit tests, screenshots » rouge par ricochet, « Publish APK » sauté. Captures périmées : 859, avertissement seulement.
- Cause : mise en scène périmée, pas un défaut de l'appli. Depuis C18T-36 (V1-144, ffcf73692f) la pastille « FX » ne parle plus du volume ; le test ne baissait que le volume (`.copy(volume = 0.6f)`).
- Correction : 4abff99994, un envoi d'effet à la place, assertions inchangées ; la classe entre dans `garde-classes.txt`, elle n'y était pas (d'où un pré-vol vert et une CI rouge).

### Relecture neuve de la correction
relu : 3de25fe7f52c3c3efc55a436af827b7fcec20e43 (plage d9a67056cc..3de25fe7f5). Aucun test joué par le relecteur.
- La mise en scène n'affaiblit pas le test : un pad visible sans pastille le fait toujours échouer. Aucun autre test ni texte ne suppose « volume seul = FX ».
- Mineur : étiqueter la classe `GardeTransverse` plus tard et retirer sa ligne de la liste dans le même commit.
- Mineur, hérité de C18T-36, à contrôler : un style house ou techno dont le tuto annonce « FX » pose-t-il bien un vrai effet sur un pad au départ ?
Verdict : 0 bloquant, 0 grave

### Morceaux rejoués sur 3de25fe7f5 (code 33968f790f99)
| Morceau | Machine | Verdict | Durée |
|---|---|---|---|
| rejeux-1 (self-test compris) | 1 | vert | 3286 s |
| prevol-classes (avec T4PadNamesClearOfFxTest) | 3 | vert | 1060 s |
| prevol-garde | 3 | vert | 1031 s |
| prevol-modele | 3 | vert | 335 s |
| filtres, 1er passage | 2 | rouge | 1843 s |
| filtres, 2e passage, en entier | 2 | vert | 1686 s |
| traces, sans boost, les 58 déjà posées gardées | 1 | vert | 5 s |

- Rouge du 1er passage : un seul test sur 4118, `C18t07CreationsTest#controlTheCrossOfTheAssistantOverMyProjectsGivesThemBack`, « home: not in time » (ligne 264). Cause probable, pas prouvée : un « git fetch --unshallow » lancé pendant les tests. Ensuite vert seul, en classe entière, puis dans le morceau entier au calme. Ligne ajoutée à `INSTABLES.md`.
- Reste `prevol-controles`, joué sur la tête qui porte ces lignes ; son verdict va au chef par message.
