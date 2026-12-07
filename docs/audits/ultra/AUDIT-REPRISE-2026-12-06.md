# Audit de reprise : ce qui reste à corriger, et comment le faire moins cher

Fait le 2026-12-06 au soir, pendant la pause, sur la tête de l'intégration `408568d0e`. Lecture seule : rien n'a été relancé. Sources : `FILE-PRIORITE.md`, `EN-COURS.md`, `docs/PROGRESS.md`, les passages de CI 1041 à 1053.

## 1. Ce qui reste

| Quoi | Combien | Où |
|---|---|---|
| Deux rouges de CI à lever avant toute entrée | 2 | branche `eq/l31-ci` (`512d4604`, porte L30-TUTO-1/2/3 et L31-GUIDE-1, finis, pas entrés) |
| Vague 1 : bloquants et graves | 6 + 47 = 53 défauts, 9 lots (P01 à P09) | `FILE-PRIORITE.md` |
| Vague 2 : gênes | 235 défauts, 39 lots (P10 à P48) | idem |
| Vague 3 : détails | 149 défauts, 25 lots (P49 à P73) | idem |
| Restes connus à replacer en vague 2 | 8 | en tête de `FILE-PRIORITE.md` |
| Hors file | test de vitesse moteur fragile ; 7 à 9 captures périmées ; migration des tests v1 vers la règle Compose v2 ; FIX-SESSION-SYNTH (push à autoriser) | `EN-COURS.md` |

Total de la file : 437 défauts, 73 lots, aucune case cochée.

Les deux rouges de `eq/l31-ci` : (1) `CountWordsTest`, formes plurielles pl/ar de « Efface %d coups ici (croix rouges) » ; (2) « Unit tests (shard 1/6) » coupé à 45 min (24 min avant L30).

## 2. Ce que ça coûte au rythme actuel

- 101 lots mesurés dans `EN-COURS.md` : 1 081 $, soit 10,7 $ par lot en moyenne.
- À ce prix : vague 1 ≈ 100 $, vague 2 ≈ 420 $, vague 3 ≈ 270 $. Toute la file ≈ 780 $, sans compter les lots de réparation de CI.
- Rendement très inégal : L02-MIXAGE 9 corrigés sur 14 pour 11,77 $ ; L01-TUTO 4 corrigés sur 16 pour 25,49 $ (9 « tentés »). Les gros lots de tuto coûtent deux fois plus et corrigent deux fois moins.

## 3. Où part le temps : la CI

Sur les neuf derniers paquets (CI 1043 à 1053), six rouges. Aucun ne vient d'un défaut de l'appli :

| CI | Cause |
|---|---|
| 1041 | 3 tests de traduction (hi, en, ko) |
| 1043 | test de version `V19BenTestTest` |
| 1046 | test de vitesse `moteur_v21_freqshift.cpp:188`, sensible à la charge du runner |
| 1047 | `Coquille2SeatTest` compare un texte entier, changé par un autre lot |
| 1048 | `TutoLot4Test` et `TutoReadabilityBudgetTest` (cliquet dépassé de 1) |
| 1049 | `TutoReadabilityBudgetTest` (exceptions devenues inutiles) |
| 1052 | `CountWordsTest`, pluriels pl/ar |
| 1053 | shard 1/6 coupé à 45 min |

Chaque rouge coûte 35 à 50 minutes de CI, un paquet qui n'entre pas, et un « défaut 7 » ajouté au lot suivant. Six sur huit sont des tests de textes que le lot aurait pu lancer lui-même en deux minutes.

## 4. Où part l'argent : les mêmes fichiers rouverts

Nombre de lots de la file qui touchent le même fichier :

| Fichier | Lots |
|---|---|
| `ShareSheet.kt` | 12 |
| `TutoPanel.kt`, `SessionScreen.kt` | 11 |
| `PadLiveScreen.kt` | 10 |
| `TopBar.kt`, `AppRoot.kt` | 9 |
| `PianoRoll.kt`, `RhythmScreen.kt` | 8 |
| `MixerScreen.kt`, `SynthScreen.kt`, `CutScreen.kt` | 7 |

Chaque lot relit ces gros fichiers depuis zéro (mémoire courte), et la règle « un fichier = un seul lot ouvert » interdit de les mener de front. `AppRoot.kt` est le pire : la plupart des « laissés » des lots L01, L02, L28 y renvoient (« → lot AppRoot »), et ce lot n'existe toujours pas.

## 5. Recommandations, dans l'ordre

1. **L31-CI élargi, seul, en premier.** Les deux rouges, plus : rendre le test de vitesse `freqshift` insensible à la charge (mesure relative répétée ou seuil large), et rééquilibrer les shards (les nouveaux tests Compose de L30 hors du shard 1). But : une CI qui ne rougit plus que pour de vrais défauts.
2. **Pré-vol « textes » obligatoire dans chaque fiche**, avant le « fini » : `I18nCatalogTest`, `CountWordsTest`, `TutoReadabilityBudgetTest`, `TutoLot4Test`, `Coquille2SeatTest`. Deux minutes dans le lot contre quarante en CI. Aurait évité cinq des huit rouges ci-dessus.
3. **Un lot « AppRoot » tôt** (juste après P01) : les 8 restes connus (TUTOB-31, TUTOA-61, grille sur le mauvais pad, TUTOB-57, DIALOG-07, TUTOA-24, TUTOB-22, SEA-72…). Tant qu'il n'existe pas, chaque lot en laisse deux ou trois de plus.
4. **Vague 2 regroupée par fichier pour les six fichiers chauds** (un lot ShareSheet, un lot TutoPanel, un lot SessionScreen, un lot PadLiveScreen, un lot TopBar, un lot PianoRoll) au lieu de les rouvrir 8 à 12 fois. Le découpage par zone reste pour le reste. Gain attendu : une dizaine de lots et beaucoup de relectures.
5. **Lots de tuto : 6 défauts au plus, jamais 16** (c'est déjà la règle de `FILE-PRIORITE.md` ; L01-TUTO à 16 défauts est le contre-exemple à ne pas refaire).
6. **Dix équipes : voir la section 8.** Elle remplace l'idée des paires.
7. **Vague 3 : s'arrêter avant, sauf les textes.** Benjamin, le 6 décembre : « bloquants, ensuite intermédiaire et puis c'est tout ». Les 25 lots de détails (≈ 270 $) ne sont donc pas à faire. Exception rentable : P69 à P73 (traductions, fichiers par langue, sans risque de conflit) peuvent tenir en deux lots.
8. **Captures périmées** : un seul lot, à la toute fin de la vague 2, pas avant (chaque lot d'écran en périme de nouvelles).

## 6. Hygiène, sans urgence

- `main` a 3 907 commits de retard sur l'intégration (dernière fusion : 18 novembre). « Nightly real use » est vert, mais il teste ce vieux `main`. À fusionner au prochain jalon vert, ou lancer le Nightly à la main sur l'intégration.
- Environ 800 branches distantes (`aud/*`, `eq/*`). Ménage à faire un jour, sur accord de Benjamin (suppression = irréversible).
- PR #60 : brouillon de test pour l'APK du tour 9, à ne pas fusionner.
- MOTEUR-V21 : discussion « à garder », inchangé.

## 8. Dix équipes en parallèle (Benjamin, 2026-12-06 au soir : « À la reprise ça sera dix équipes en parallèle »)

Version 2, après relecture par un relecteur neuf le même soir (Benjamin : « Fait relire ta méthode pour 10 équipes »). La première version se trompait sur trois points ; ils sont corrigés ici et listés en 8.5.

### 8.1 Mesure de départ

Avec le découpage actuel de `FILE-PRIORITE.md` et la règle « un fichier = un seul lot ouvert, le tuto = une seule zone », dix équipes ne trouvent pas dix lots libres : trois lots de front en moyenne sur les vagues 1 et 2 (48 lots, 16 passes), deux au mieux sur la vague 1. Cause : 16 des 48 lots touchent le tuto, et les fichiers chauds de la section 4 sont partagés par 7 à 12 lots.

### 8.2 Les couloirs (une file de lots par couloir)

Un couloir est une liste de fichiers et une **file de lots**, pas une équipe à vie : chaque lot reste une discussion neuve (règle des 200 k), qui lit la note de fin du lot précédent du même couloir. Un seul lot ouvert par couloir.

Charge mesurée par le relecteur sur les 437 défauts (part propre / borne haute si l'on compte les défauts à cheval / bloquants et graves) :

| Couloir | Fichiers propres | Défauts |
|---|---|---|
| 0. Commun (une seule équipe, ou le chef) | `ui/*` partagé (`TempoSheet`, `RenameProjectBar`, `NameField`, `Plurals.kt`, `MainViewModel`, `UnderTopBar`), `project-model/*` hors i18n, `ui-components/*`, `engine/*`, `StyleRecipes.kt` (généré), `learn/`, `help/`, `settings/`, `analysis/`, `recette/`, `report/`, `audio/`, `playback/`, `instruments/`, `generate/`, `retours/`, tests à la racine de `app/src/test` | à compter au tri |
| 1a. Tuto, moteur et panneau | `tuto/*` (code), `guide/*` | 50 / 133 / 36 à partager entre 1a et 1b |
| 1b. Tuto, leçons | `tutos/*.json`, `i18n/*/tuto_*.json`, un style par lot | idem |
| 2. Coquille | `AppRoot.kt`, `TopBar.kt`, `AppSpaces.kt`, `ModeChoice.kt`, `PlayStrip.kt`, `ThumbBar.kt` | 29 / 84 / 18 |
| 3. Accueil, projets et Rythme | `onboarding/*`, `projects/*`, `rhythm/*` sauf `RhythmViewModel.kt` | 24 / 71 / 29 |
| 4. Export et partage | `export/*` | 28 / 60 / 18 |
| 5. Morceau | `session/*`, `PartHeader.kt`, `PartSheet.kt` | 28 / 78 / 12 |
| 6. Pads live et Live | `padlive/*`, `live/*` | 26 / 66 / 24 |
| 7. Piano roll et synthé | `synth/*`, `record/*`, `midi/*`, `acid/*` | 30 / 78 / 24 |
| 8. Mixage et bibliothèque | `mixer/*`, `library/*`, `sounds/*` | 42 / 102 / 18 |
| 9. Remix et pistes audio | `remix/*`, `audiotracks/*` | 32 / 65 / 11 |

`RhythmViewModel.kt` (12 412 lignes, appelé depuis 18 dossiers) n'appartient à aucun couloir d'écran : il va au couloir 0, un lot à la fois. Les deux couloirs tuto ne se marchent pas dessus tant que 1a ne touche pas aux leçons et 1b pas au code ; le balayage du robot reste commun (un seul à la fois, avant l'entrée de l'un ou de l'autre).

### 8.3 Règles qui vont avec

1. **L31-CI élargi passe seul, avant tout** (recommandation 1) : dix équipes sur une CI qui rougit au hasard, c'est dix fois la relance.
2. **Un lot de tri ensuite** (texte seul, une discussion) : il réécrit `FILE-PRIORITE.md` par couloir à partir de `TRI-BASE.md`. Aujourd'hui 41 des 48 lots des vagues 1 et 2 touchent plusieurs couloirs (P01 en touche cinq) : chaque défaut va au couloir du fichier où se fait la correction, l'autre couloir reçoit une ligne « à raccorder ». Un défaut qui n'a de correction que dans le couloir 0 y va.
3. **Traductions : une zone par couloir, pas de maître des textes.** Le français est la clé dans le code, il n'y a pas de dossier `i18n/fr/`, et `I18nCatalogTest` refuse à la fois une phrase sans ses 14 traductions et une traduction en avance. Donc : le lot de tri crée un fichier par couloir dans chaque langue (`couloir2.json`…) et l'inscrit une fois dans `I18n.AREAS` ; chaque équipe traduit ses phrases neuves dans sa zone, dans son lot. Les zones existantes ne se touchent que depuis le couloir 0.
4. **Cliquets à compteur exact** (`TutoReadabilityBudgetTest.FACILE_FROZEN = 374`, la liste `never1` de `CountWordsTest`) : deux lots parallèles qui les bougent se cassent l'un l'autre. Seul le couloir 1a (tuto) ou le couloir 0 les modifie ; le lot L31-CI les passe si possible en « ne monte jamais » plutôt qu'en égalité.
5. **Paquets de deux ou trois lots** (`CLAUDE.md` : trois au plus). Avec un risque de rouge de 30 % par lot, un paquet de quatre n'est vert qu'une fois sur quatre. Pré-vol « textes » (recommandation 2) obligatoire dans chaque fiche.
6. **CI de front** : trois CI = environ 51 jobs en même temps. Le plafond de jobs simultanés du compte GitHub n'est pas vérifié : à mesurer au premier paquet double, avant d'en lancer trois.
7. **Ouverture deux par deux**, et pas plus de six machines neuves par heure (Maven Central, 429) : avec des lots d'une heure, le renouvellement continu plafonne lui aussi vers six à huit équipes.
8. **Taille des lots à trancher par le chef** : `CLAUDE.md` dit « 8 à 15 défauts, pas moins de 6 », `FILE-PRIORITE.md` dit « 6 au plus » pour le tuto. Proposition : 6 à 8 partout, 6 au plus en tuto.
9. **Mémoire du chef** : conclusions d'une ligne seulement, relais à une discussion neuve dès 200 k.
10. **Captures** : la CI compare sans rougir (`compareRoborazziDebug`), donc les captures périmées s'accumulent en silence ; un seul lot à la fin (recommandation 8).

### 8.4 Combien d'équipes, vraiment

- **Six équipes de front, c'est tenable dès la reprise** (après L31-CI et le lot de tri) : huit à dix couloirs ouverts à tour de rôle, paquets de deux ou trois, deux CI de front.
- **Dix, seulement si** : le plafond de jobs GitHub le permet, le tuto tient bien en deux couloirs, et le couloir 0 ne devient pas le bouchon. À essayer après deux paquets verts à six, pas avant.
- Coût : le prix par défaut ne baisse pas, la vitesse monte. Vagues 1 et 2 ≈ 520 $, en huit à dix passes à six équipes.

`CLAUDE.md` dit encore « trois discussions au travail en plus du chef » : à remplacer à la reprise, par le chef, avec la date et le nombre retenu.

### 8.5 Ce que la relecture a corrigé

| Version 1 | Constat | Version 2 |
|---|---|---|
| Dix couloirs « qui ne partagent aucun fichier » | Faux : 41 lots sur 48 à cheval, onze dossiers sans couloir, `RhythmViewModel.kt` partout | Couloir 0 « commun », tri par fichier de correction |
| « Chaque équipe garde son couloir du début à la fin » | Contredit « un lot = une discussion neuve » | Un couloir = une file de lots |
| Maître des textes et `i18n/fr/attente-*.json` | Pas de dossier `fr`, et le test de catalogue le refuse | Une zone de traduction par couloir |
| Paquets de trois ou quatre | Règle : trois au plus ; quatre = vert une fois sur quatre | Deux ou trois |
| Tuto en un seul couloir | 50 à 133 défauts : c'est le bouchon | Deux couloirs tuto, Accueil et Rythme fusionnés |
| « Dix » | CI et Maven plafonnent | Six d'abord, dix après preuve |

## 9. Deuxième relecture, « pour démonter » (Fable, 2026-12-06 tard ; Benjamin : « par un qui sait le démonter »)

Lecture seule, cinq minutes, chiffres remesurés. La section 8 ne tient pas telle quelle : **ce qui limite, ce n'est pas le nombre de couloirs, c'est la porte d'entrée (la CI)**. Cette section fait foi là où elle contredit la section 8.

### 9.1 Constats

1. **Bloquant : la règle 8.3-3 (une zone de traduction par couloir) est inapplicable.** Reformuler une phrase laisse l'ancienne orpheline dans sa zone d'origine, et `I18nCatalogTest.noTranslationIsLeftUnused` rougit tant qu'elle n'est pas retirée des 14 langues, ce que la règle réservait au couloir 0. Mesure : 40 des 42 commits de traduction depuis le 20 novembre touchent une zone existante ; 33 zones sur 78 servent au moins trois couloirs.
2. **Grave : la même phrase dans deux couloirs.** `aFrenchTextHasOneTranslationAcrossAreas` exige 14 traductions identiques (138 phrases déjà en double : « Fermer », « Continuer », « Nom »). Deux équipes vertes chacune, rouges ensemble. Les pluriels n'ont qu'une zone en dur, `plurals` : c'est le rouge actuel de `eq/l31-ci`.
3. **Bloquant : la porte d'entrée est en série.** Chaque paquet entré périme la CI des autres (« une tête qui contient l'intégration du moment »). Sur les 40 derniers passages : 24 CI de paquet, 11 vertes, soit 38 % de vert par essai ; CI verte en 33 min. Débit : environ **deux lots entrés par heure**, quand six équipes en produisent six.
4. **Grave : le tri par texte ne dit pas où se fait la correction.** Vagues 1 et 2 : 288 défauts, 77 à cheval (27 %), 39 touchent le couloir 0. `RhythmViewModel.kt` : cité par un seul défaut, modifié par 38 commits depuis le 20 novembre.
5. **Grave : le couloir 1b (leçons) est vide** : 0 défaut propre, 7 à cheval ; 1a en a 8. `TutoChecks`, `TutoCourse`, `TutoKit` sont dans `project-model`, et le balayage du robot met de toute façon le tuto en file.
6. **Mineur : le tableau 8.2 est faux** (la colonne bloquants et graves totalise 190 pour 53 réels ; le couloir 0 n'est pas compté). Offre propre par couloir : 8 à 34 défauts ; à 7 par lot, la moitié des couloirs est vide après trois passes.

### 9.2 Ce qui change (version 3)

1. **D'abord le taux de vert, pas le nombre d'équipes.** L31-CI élargi contient en plus : un script qui retire les traductions orphelines (rouge puis vert), joué par le chef à l'assemblage de chaque paquet ; `:project-model:test` sur la tête assemblée avant de lancer la CI.
2. **Traductions** : on garde les zones existantes. Pré-vol de chaque lot : chercher la phrase dans toutes les zones et recopier les traductions déjà là. `plurals.json` et les cliquets au couloir 0 seulement.
3. **Un seul couloir tuto**, avec `project-model/.../tuto/` et `tuto*.json`.
4. **Un lot « couloir 0 » par passe**, nourri par les « bloqués hors liste » des autres lots, groupés.
5. **Montée par paliers, sur preuve** :
   - reprise : **trois équipes** (comme aujourd'hui) pendant que L31-CI répare la porte ;
   - quatre à cinq quand cinq paquets de suite sont verts à plus de 80 % ;
   - six avec des paquets empilés (le paquet B se bâtit sur A sans attendre son entrée), pendant trois passes au plus, tant que les couloirs ont de quoi manger ;
   - **dix : non, tant que la porte prend 33 minutes.** Il n'y a ni le débit ni assez de défauts par couloir.

### 9.3 Non vérifié

Durée réelle d'un lot ; le « 30 % de rouge par lot » ; le plafond de jobs GitHub à plusieurs CI de front ; les fichiers de correction réels (le tri ne lit que `TRI-BASE.md`).

## 7. Ce qui n'est pas vert

- `eq/l31-ci` : deux rouges (pluriels pl/ar, shard 1 trop long). Quatre lots finis attendent derrière.
- 437 défauts ouverts, dont 6 bloquants et 47 graves.
- Test de vitesse moteur : vert, mais rougit au hasard selon la charge.
- `FILE-PRIORITE.md` n'est pas découpée par couloir (trois lots libres de front en moyenne) : lot de tri à faire avant d'ouvrir.
- Section 8 contredite par la section 9 : dix équipes ne tient pas, la CI n'est verte que 38 % du temps (11 sur 24).
