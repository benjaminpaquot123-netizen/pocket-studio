# Méthode rapide : réparer beaucoup plus vite, sans compter le quota

Demande de Benjamin (2026-12-22) : « Trouve une méthode pour qu'on sache réparer beaucoup plus rapidement j'ai pas de limite de quotat ».

État : **en cours d'écriture** (Petit Poucet : les trouvailles s'écrivent ici au fur et à mesure). Ce fichier est une proposition : il ne devient une règle que quand le chef l'écrit, datée, dans `CLAUDE.md` ou `docs/REGLES-CHEF.md`.

Code lu : têtes de l'intégration `17c2afc68` (2026-12-22 06 h 23 UTC) puis `064cf5b2a` (07 h 32 UTC, paquet 42 entré). Rien n'a été lancé, compilé ni modifié dans l'appli ou le banc : lectures, mesures sur l'historique de git et de la CI, et un calcul avec le modèle du plan (`docs/audits/ultra/prep-reparations/simule.py`, non modifié).

## 1. Miettes (constats bruts, dans l'ordre où ils tombent)

### 1.1 La nuit du 21 au 22 décembre, lue dans la liste des discussions et dans git

Heures UTC, lues par `list_sessions` (création et dernière activité de chaque discussion) et par `git log` de l'intégration.

- Un lot de réparation dure de 1 h 17 à 3 h 27 : REP-MIX 23 h 45 → 01 h 02 ; REP-GUIDE 23 h 32 → 01 h 33 ; REP-COUPE 23 h 57 → 01 h 54 ; REP-TUTO-1 00 h 09 → 02 h 07 ; REP-PARTAGE 23 h 57 → 02 h 27 ; REP-RVM 23 h 45 → 03 h 01 ; REP-ROBOT 00 h 09 → 03 h 36.
- Seize lots étaient finis entre 01 h 02 et 04 h 22. À 07 h 07, **aucun** n'était dans l'intégration : depuis le 21 à 20 h, le seul code entré est le paquet 41 (trois lots, 01 h 57) ; tous les autres commits de l'intégration sont des textes.
- Cinq paquets (42 à 46) se préparent en même temps. Le 42, ouvert à 01 h 59, travaillait encore à 06 h 41 ; le 43, ouvert à 02 h 28, encore à 07 h 07 ; le 44 a un pré-vol rouge (06 h 23, remonté au lot du Pad Live).
- Donc : les réparateurs vont vite, **la porte d'entrée est le goulot**. Un défaut réparé à 01 h attend encore à 07 h.

### 1.2 Ce que la porte coûte, d'après les textes du dépôt

- `docs/DECISIONS.md:2119` (2026-12-22) : « un lot seul prend environ 2 h au portail, trois ensemble à peu près autant ».
- `docs/DECISIONS.md:2117` : « le self-test entier dure 32 min ».
- `docs/DECISIONS.md:2116` : « le portail prend environ 30 min par lot ».
- `scripts/bench/porte-paquet.sh:4` : le portail prenait 46 à 75 min par lot, presque tout dans le self-test du banc et les rejeux, rejoués pour chaque zone.
- `docs/audits/ultra/META-AUDIT-3.md:73` et `:76` (mesure du 2026-12-12, avant les réglages 3 et 5) : un lot = 30 min de travail, puis environ 118 min jusqu'à l'entrée ; « ce sont les entrées, pas les équipes, qui bouchent ». Débit : 8,2 défauts par heure à trois équipes, 18,8 à cinq ou six.

### 1.3 Pourquoi les paquets rougissent (inventaire des rapports existants)

- `docs/audits/ultra/META-AUDIT-3.md:82` : sur 33 paquets rouges, 17 viennent d'un test transverse que le lot n'avait pas joué, 11 d'un test instable, 4 d'une erreur de méthode, 1 d'une fuite d'état du banc. Aucun ne vient d'un conflit de fusion (`:87`).
- `docs/audits/ultra/META-AUDIT-3.md:98`, `:99`, `:108` : la relance automatique dans le job (V1) et la garde par étiquette (V2) feraient passer les paquets verts d'emblée de 36 % à environ 75 %. Les deux sont encore « à livrer » (`docs/REGLES-CHEF.md:67` et `:69`) ; la relance est éteinte dans `.github/workflows/ci.yml:271`.
- `docs/audits/ultra/ERREURS-PASSEES.md` : 21 des 40 dernières lignes sont des fusions à la main hors portail (pardonnées d'office, mais chacune coûte son rouge de garde) ; 8 sont un contrôle oublié au pré-vol.

### 1.4 Règles qui coûtent du temps et qui n'existent que pour le quota

- `CLAUDE.md:13` : « Mode économie de quota (par défaut, permanent) » et « une seule relecture par version ».
- `docs/REGLES-CHEF.md:35` : « on reste économe : une discussion à la fois » (au-dessus du ratio, ou gain de moins de 30 minutes).
- `docs/REGLES-CHEF.md:33` et `:34`, `CLAUDE.md:33` : seuils de coût et « rends la main ».
- `docs/REGLES-CHEF.md:25` : lots pleins de 6 à 15 défauts (frais fixes partagés).
- `docs/REGLES-CHEF.md:24` : Fable seulement après l'accord de Benjamin, à chaque fois.

### 1.5 Machines

- Correction d'une première miette fausse : les discussions de lot ne partent pas à froid. Elles tournent sur l'environnement « Parpocket-studio », qui a un script de préparation (`docs/DECISIONS.md:1535`) : une discussion neuve attend environ 6 min au départ, puis un test ciblé repart en 35 s. Seule cette discussion-ci (environnement `pocket-studio-android`, sans script) est froide.
- « Deux par deux » (`CLAUDE.md:53` : au-delà, Maven Central répond 429) : aucun 429 de Maven dans les 86 CI relues (§ 1.8) ; non vérifié pour les machines des discussions. Hypothèse : avec les dépendances déjà chargées par le script, la règle ne sert plus ; à prouver par un essai (quatre ouvertures d'un coup, lecture des journaux de départ).
- Une machine : 4 processeurs, 15 Go. `scripts/bench/gradle-file.sh` n'autorise qu'un Gradle à la fois par machine.

### 1.6 La porte, pièce par pièce

- `scripts/bench/entree-paquet.sh:136-159` : le pré-vol d'un paquet joue quatre étapes à la file sur une seule machine : `scripts/ci/controles-rapides.sh` (qui joue `garde-integration.sh --fetch`, ligne 45), `garde-transverse.sh`, `:project-model:test` en entier, puis les 40 lignes de `scripts/bench/garde-classes.txt`. Mesuré : 21 à 25 min. Chaque étape n'a besoin que d'un sha : elles ne sont à la file que parce qu'il n'y a qu'une machine.
- `scripts/bench/gradle-file.sh:20-66` : un seul Gradle à la fois par machine (`flock`), démons arrêtés avant et après chaque appel, attente de mémoire par pas de 15 s. Surcoût : environ 1 min par appel, 8 à 10 min par passage au portail (estimation).
- `scripts/bench/rejeu-defauts.sh:50-73` : les rejeux se jouent par lots de 6 sièges et **chaque lot de rejeux rejoue un self-test entier** (garde voulue : « a stamp names its lot »). 13 rejeux dans `docs/audits/ultra/rejeux/` = 3 lots = 3 self-tests entiers par passage au portail ; seul le premier est repris par le portail (`PS_REJEUX_SELFTEST`). Les deux autres (environ 42 min, déduit du code, à mesurer) prouvent le même banc trois fois sur le même sha.
- `scripts/bench/porte-paquet.sh` (`:4`, `:51-52`, `:99`, `:114`, `:119`, `:122`) : trois zones d'un coup avec un seul self-test ; exige « PRÉ-VOL : PRÊT » avant de fusionner ; rouge = retour au commit de départ, puis portail zone par zone. Décidé pour tous les paquets suivants (`docs/DECISIONS.md:2119`).
- `scripts/bench/lots-ouverts.sh` (boucle des paires) et `scripts/bench/pre-vol.sh:356-358` : deux branches ouvertes qui changent un même fichier dans leurs propres commits sont refusées, **même si l'une est empilée sur l'autre**, et un lot fini mais pas entré compte encore comme ouvert. Aucun interrupteur de dérogation. Conséquence : un successeur sur le même fichier ne peut pas s'ouvrir avant l'entrée du précédent sans rendre les deux pré-vols « pas PRÊT » ; `porte-paquet.sh:51-52` refuse alors le paquet.
- Précédent qui passe déjà : REP-TUTO-PARTIES est parti de la tête d'`eq/rep-tuto-1` (`docs/DECISIONS.md:2108`) ; aucun fichier de code commun entre leurs propres commits, donc le contrôle passe. Le relais sur des fichiers différents marche aujourd'hui ; le relais sur un même fichier demande un petit lot banc.
- `.github/workflows/ci.yml:304` et `:331` : l'artefact de résultats porte le même nom à chaque tentative ; une relance peut relire celui de la tentative d'avant (CI 1183 tentative 2, CI 1206 lot 9). Défaut à corriger (numéro de tentative dans le nom).

### 1.7 Le plan et ses chaînes

- `docs/audits/ultra/PLAN-REPARATIONS.md:31` : « « Après » = lots qui tiennent un fichier commun et doivent être **entrés** avant l'ouverture. » `:107` : une place se libère, le premier lot dont la colonne « Après » est entrée s'ouvre. C'est cette règle, plus que le nombre de discussions, qui fixe la durée : un successeur attend l'écriture du précédent **et** toute sa file à la porte.
- Exemple de cette nuit : REP-T17-PETITS attendait REP-GUIDE. GUIDE a dit « fini » à 01 h 33 UTC et est entré avec le paquet 42 à 07 h 32 ; T17-PETITS s'est ouvert à 07 h 32. Six heures d'attente pour un lot de 103 min.
- Fichiers partagés (`docs/audits/ultra/prep-reparations/verifie-fiches.py`) : `AppRoot.kt` 5 lots, `RhythmViewModel.kt` 4, `AppSpaces.kt` 2, `I18n.kt` 2. Plus longue chaîne restante : AIDE 141 min, APPROOT 171, T17-RETOUR 138, T17-ANNULER 138, T17-FEUILLES 108 (T17-ANNULER attend 13 lots). Le tuto : TUTO-2 120, TUTO-3 161, TUTO-4 102, TUTO-5 92, soit 475 min à la file. REP-CAPTURES (85 min) passe après tout le monde.
- À 07 h 00 UTC, dix lots avaient tous leurs précédents finis mais pas entrés (1 172 min d'écriture à l'arrêt) : AIDE, BARRES, MOTS, RESTES-A, SYNTHE, T17-MOTS, T17-PETITS, T17-PRISES, T17-REMIX, TUTO-2.
- Calcul avec le modèle du plan (mêmes durées de fiches ; détail et script dans `docs/audits/ultra/METHODE-RAPIDE-MODELE.md`). Ce sont des **prévisions**, pas des mesures. Pour ce qui reste ce matin (25 lots, 48,3 h d'écriture), durée totale en heures :

| Cas | Total | Hors tuto et captures |
|---|---|---|
| Porte un lot à la fois, comme le paquet 42 (330 min le paquet) | 74,2 | 67,2 |
| Porte par trois, comme le paquet 44 (135 min) : **le rythme réel de cette nuit** | 40,1 | 36,3 |
| Porte du plan (90 min, jamais tenue cette nuit) | 33,5 | 29,0 |
| Rythme réel + relais | 22,7 | 22,6 |
| Relais + un seul self-test pour tous les rejeux (porte 90) | 17,0 | 16,9 |
| Relais + pré-vol sur une deuxième machine (porte 60) | 16,3 | 13,8 |
| Relais + porte 45, 20 % de rouges, sans le palier « deux par deux » | 14,2 | 12,8 |
| Le même + relais au dernier « vert » (40 min plus tôt) | 11,2 | 10,8 |
| Le même + tests rouges écrits d'avance | 9,6 | 8,8 |
| Le même + trois guichets comptés à part des dix | 8,8 | 8,4 |
| Porte 45 sans relais | 20,5 | 18,2 |
| Relais + porte 135, 14 réparateurs et 3 guichets | 19,2 | 19,2 |
| Relais + porte 45, 14 réparateurs et 3 guichets | 14,2 | 12,7 |

- Ce que le calcul dit : le relais seul fait gagner 17 h ; la porte seule (45 min) en fait gagner 20 ; les deux ensemble 26 ; passer de 10 à 14 réparateurs ne fait rien gagner ; le relais « au dernier vert » ne paie que quand la porte est courte (à porte 90 : 17,0 h avec ou sans).
- Lots côte à côte sur un même fichier (le « boost plein » du 2026-11-19, `docs/DECISIONS.md:1547`) : 2 h de mieux au plus, avec le risque de conflits. Non retenu.
- Plan entier (43 lots, 80 h d'écriture), pour mémoire : plan actuel 34,5 h ; relais seul 19,6 ; porte 45 seule 25,7 ; 20 % de rouges seul 34,3 ; trois guichets seuls 32,4 ; tout ensemble 16,2 ; plancher (plus longue chaîne d'écriture) 15,2 h.

### 1.8 La CI (86 CI, numéros 1144 à 1229, du 13 au 22 décembre)

- Première passe des CI complètes : 30 vertes, 32 rouges (52 % de rouges). CI complète verte : médiane 23,8 min, neuf sur dix sous 39,4 min. 18 relances, 10 devenues vertes, 16 à 32 min chacune.
- Causes des 32 rouges : 11 tests instables ; 7 un contrôle seul (4 fois la garde de l'intégration sur une fusion à la main, 3 fois le contrôle des classes) ; 2 garde et instable ensemble ; 8 vrais rouges de test ; 1 panne extérieure (apt 403) ; 3 non tranchés. Aucun 429 de Maven.
- Instables qui reviennent : `LiveSongRecorder` (CI 1146, 1147, 1154, 1183), `Coquille3SeatTest` (1183, 1191, 1206).
- Un rouge de contrôle est connu à 5-8 min, la CI finit à 21-33 min. Deux CI complètes en même temps : 47 min (CI 1163). Deux fois le même sha : CI 1206 et 1207 (a262b713b).
- Environ 295 minutes-machine par CI pour 20 places : plancher vers 15 min.

### 1.9 Les lots (49 lots entrés, 23 paquets, du 12 au 22 décembre)

- Lot ouvert → « fini » : médiane 1,9 h (neuf sur dix sous 3,3 h). Dernier commit → fusionné dans un paquet : médiane 1,1 h, mais 10,6 h pour un sur dix. Paquet assemblé → entré : médiane 1,3 h. Premier commit → intégration : médiane 3,75 h, 24,6 h pour un sur dix.
- Portail : médiane 84 min par passage, dont 21 de self-test et 64 de rejeux, filtres et traces (10 passages).
- Où partent les heures : lots finis qui attendent d'entrer, environ 111 heures-lot sur 45 lots ; portail et entrée à la file, environ 33 h sur 22 paquets ; paquets rouges et boucles de correction, environ 13 h ; rouges instables ou extérieurs, environ 7 h.
- Paquet 42 : trois lots un par un, 4,6 h de portail (02 h 02 → 06 h 38 UTC), entré à 07 h 32, 5 h 33 après son ouverture. Paquet 44 : trois lots ensemble, 1,75 h (03 h 51 → 05 h 37).
- Taille des lots : 6 défauts ou moins = 2,0 h et 26 min par défaut ; 7 ou plus = 2,0 h et 13 min par défaut. Les lots pleins restent le bon choix.
- Déjà changé par le chef cette nuit (`docs/DECISIONS.md:2100` à `:2119`) : boost jusqu'au 2026-12-23 23 h 59, paquets empilés d'avance, `porte-paquet.sh` pour les paquets suivants, le retardataire sort du paquet, TUTO-PARTIES parti de la tête de TUTO-1.
- « Un fichier = un lot » a été remis le 2026-11-19 (`docs/DECISIONS.md:1551`, « boost éco ») pour une raison de quota (un lot de 3 défauts coûtait 4,6 $ par défaut). Cette raison ne tient plus.
