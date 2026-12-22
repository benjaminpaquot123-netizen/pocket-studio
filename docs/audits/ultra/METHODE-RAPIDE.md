# Méthode rapide : réparer beaucoup plus vite, sans compter le quota

Demande de Benjamin (2026-12-22) : « Trouve une méthode pour qu'on sache réparer beaucoup plus rapidement j'ai pas de limite de quotat ».

État : **fini le 2026-12-22** (écrit en Petit Poucet ; miettes au § 1, méthode au § 3, textes proposés au § 4, à faire tout de suite au § 5). Ce fichier est une proposition : il ne devient une règle que quand le chef l'écrit, datée, dans `CLAUDE.md` ou `docs/REGLES-CHEF.md`.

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

## 2. Diagnostic

1. **Les réparateurs vont vite.** Un lot s'écrit en 1,9 h (médiane), quelle que soit sa taille. Ce n'est pas là que le temps part, et plus de dix réparateurs ne font rien gagner dans le calcul.
2. **La porte est le goulot.** Un passage au portail prend 84 min, à la file, sur une machine ; cette nuit un paquet de trois lots a pris 135 min, un paquet joué lot par lot 330 min. Seize lots finis attendaient à 07 h.
3. **« Après = entré » fait attendre toute la chaîne.** Un lot qui partage un fichier avec un autre attend que l'autre soit écrit, puis qu'il passe la porte. À chaque maillon, on repaie la file.
4. **Une CI complète sur deux est rouge au premier passage** (52 %), et vingt de ces trente-deux rouges ne viennent pas d'un vrai défaut du code (tests instables, gardes).
5. **Des règles d'économie freinent encore** : mode économie par défaut, ratio temps contre quota, seuils de coût, un seul lot banc à la fois, Fable sur accord au cas par cas.

## 3. La méthode rapide

Principe : **le quota achète du temps, jamais de la sécurité.** Tout ce qui attend ou se joue à la file pour une raison de prix passe côte à côte ; tout ce qui garde l'appli juste reste tel quel.

- **R1. Le relais.** Un lot dont la colonne « Après » nomme d'autres lots s'ouvre dès qu'ils ont dit « fini <sha> », sans attendre leur entrée. Il part de leurs têtes finies : une seule, sa branche part d'elle ; plusieurs, elle part de l'intégration et fusionne chaque tête. Sa fiche nomme ces têtes avec leur sha et porte d'office : « si un précédent pousse une correction, fusionne sa tête avant ton « fini » (jamais de rebase) ». Il entre avec ou après ses précédents, jamais avant (c'est automatique : il les contient). Deux lots ne sont jamais au travail en même temps sur un même fichier : la règle « un fichier = un seul lot ouvert » garde son sens, on ne change que le moment où le suivant peut partir. Le tuto reste une seule zone, en relais lui aussi. Préalable : le lot banc BANC-RELAIS (§ 5).
- **R2. La porte large.** Toujours trois lots ensemble par `porte-paquet.sh` ; un guichet libre prend aussitôt les lots finis, trois au plus, sans attendre un troisième. Trois guichets, comptés à part des dix réparateurs. Un seul self-test pour tous les rejeux (lot banc). Le pré-vol du paquet sur une deuxième machine pendant le self-test et les rejeux (lot banc). Repli en 30 min au plus : dès qu'un lot est désigné fautif, le paquet repart sans lui. But mesuré : moins de 60 min du premier merge à l'entrée pour un paquet de trois, sur trois paquets de suite.
- **R2 bis. Faire le GitHub chez nous** (question de Benjamin, 2026-12-22 : « Tu sais pas faire le rôle de github ? Et une fois de temps en temps tu centralise tout. Pour gagner du temps »). GitHub fait deux métiers. L'étagère commune : chaque discussion vit sur sa machine et ne voit pas les autres, GitHub est le seul endroit partagé ; une poussée prend quelques secondes, ce n'est pas elle qui freine. L'inspecteur : la CI complète, 24 min sur une vingtaine de machines à la fois ; depuis « Vitrine directe » (2026-12-16) elle passe derrière l'entrée et ne fait plus attendre personne, et elle n'est exigée qu'avant main, une APK ou une BenStudio Test : le « de temps en temps » existe déjà. Ce qui fait attendre est notre porte à nous, jouée à la file sur une seule machine. L'idée s'applique donc là : ce que GitHub fait à vingt machines, la porte le fait à trois ou quatre. Le pré-vol et chaque lot de rejeux tournent chacun sur sa machine, sur la même tête ; l'entrée exige tous les verts sur le même sha ; la porte dure alors son plus long morceau, un self-test plus un lot de rejeux, 30 à 40 min (déduit, à mesurer). C'est le lot banc du pré-vol à côté (§ 5, point 2), élargi de « une deuxième machine » à « autant de machines que de morceaux ». Non retenu : retirer la CI de GitHub par paquet. Elle est gratuite, tourne derrière, dit quel paquet a cassé, et elle seule joue le téléphone simulé (nos machines n'ont pas de quoi : pas de `/dev/kvm`, vérifié sur celle-ci).
- **R3. Les tests rouges d'avance.** Pendant qu'un lot de la chaîne s'écrit, une discussion « tests seulement » écrit les tests rouges du lot suivant, sur la branche de ce lot (réglage « rouge d'abord », `docs/REGLES-CHEF.md`, ligne « Tri « rouge d'abord » (V6) »). Le réparateur les reprend tels quels. Gain prévu : 25 min par lot enchaîné (hypothèse). Et en fin de lot, la relecture neuve part en sous-agent dès le dernier « vert », pendant le self-test et la garde transverse ; si un contrôle fait changer le code, on relit le seul changement.
- **R4. Moins de rouges.** Lots banc côte à côte, fichiers disjoints : relance des seules classes rouges dans le même job, dans un dossier de résultats à part (réglage 2), avec le nom d'artefact par tentative ; garde transverse par étiquette (réglage 4) ; `LiveSongRecorder` et `Coquille3SeatTest` stabilisés ; la garde de l'intégration jugée avant de lancer la CI ; jamais deux CI complètes sur le même sha.
- **R5. Les fichiers chauds, juste après.** La découpe d'`AppRoot.kt` et de `RhythmViewModel.kt` reste après les réparations (`PLAN-REPARATIONS.md:199` tient : la faire au milieu coûterait plus que les 2 h qu'elle rendrait). Mais c'est le premier lot d'après : c'est elle qui empêche la prochaine série d'être lente.
- **R6. Le lot coincé.** 45 min sans commit, ou deux fois le même échec : « rends la main », une discussion neuve reprend la branche ; cause pas claire : Fable, sans attendre (accord permanent de Benjamin, 2026-12-22, texte P7 au § 4). Un lot se rend parce qu'il est coincé, jamais parce qu'il est cher.
- **R7. Le quota ne freine plus.** Le mode économie, le ratio et les seuils de coût cessent de décider (§ 4). Le prix se mesure et s'écrit toujours.

Ce qui ne bouge pas : rien sur une base rouge ; rouge puis vert ; self-test, pré-vol, garde transverse, relecture neuve ; tester, trier et réparer jamais mélangés ; dix réparateurs au plus ; lots pleins ; deux équipes au plus par machine ; le chef ne travaille pas ; aucune APK ni BenStudio Test sans le « go » de Benjamin ; CI complète verte avant toute fusion vers main.

Gain prévu pour ce qui reste (prévisions du modèle, § 1.7) :

| Étape | Durée restante |
|---|---|
| Rythme réel de cette nuit | environ 40 h |
| + le relais (R1) | environ 23 h |
| + la porte large (R2), porte de 60 à 90 min | 16 à 17 h |
| + moins de rouges (R4), porte de 45 min | environ 14 h |
| + relais au dernier « vert » et tests rouges d'avance (R3) | 10 à 11 h |

Plancher : la plus longue chaîne d'écriture, 13,1 h sans tests d'avance. À retirer du gain : 2 à 3 h pour faire entrer BANC-RELAIS avant le premier relais.

## 4. Textes de règles proposés (le chef les écrit, datés ; chaque ligne de `docs/DECISIONS.md` cite l'ancien texte)

- **P1, relais** (`CLAUDE.md`, « Travail à plusieurs discussions », ligne ajoutée sous « Un fichier = un seul lot ouvert ») : « Relais (Benjamin, 2026-12-22 : « Trouve une méthode pour qu'on sache réparer beaucoup plus rapidement j'ai pas de limite de quotat » ; mesures : `docs/audits/ultra/METHODE-RAPIDE.md`) : un lot dont la colonne « Après » nomme d'autres lots s'ouvre dès que chacun a dit « fini <sha> », sans attendre son entrée. Il part de leurs têtes finies, nommées avec leur sha dans sa fiche ; si un précédent pousse une correction, il fusionne sa tête avant son « fini », sans rebase ; il entre avec ou après eux. C'est l'exception voulue à « Un fichier = un seul lot ouvert » : deux lots ne sont jamais au travail ensemble sur un même fichier, sauf un lot empilé sur la tête finie de l'autre. Le tuto reste une seule zone : un seul de ses lots au travail à la fois. » Ancien texte à citer : `PLAN-REPARATIONS.md:31` (« « Après » = lots qui tiennent un fichier commun et doivent être **entrés** avant l'ouverture. ») et `:107` (« le premier lot dont la colonne « Après » est entrée s'ouvre »), qui passent à « finis » et « finie ». Retour arrière : « Après = entré ».
- **P2, mode vitesse** (`CLAUDE.md`, « Rôles », à la place de « Mode économie de quota (par défaut, permanent) : … une seule relecture par version, messages courts, pas de vérifications inutiles. ») : « Mode vitesse (Benjamin, 2026-12-22 : « j'ai pas de limite de quotat ») : entre deux façons de faire également sûres, on prend la plus rapide, sans plafond de prix. Le prix se mesure encore (`get_session`) et s'écrit ; il ne décide plus. Restent : une relecture neuve par lot, messages courts, tests ciblés chez les équipes. Retour au mode économie : sur un mot de Benjamin. »
- **P3, ratio et coûts** (`docs/REGLES-CHEF.md`, lignes « Ratio temps contre quota », « Coût » et « Coût, complément ») : le ratio (« une heure gagnée vaut jusqu'à 10 $ de plus, sans dépasser +50 % … au-dessus, ou si le gain est de moins de 30 minutes, on reste économe : une discussion à la fois ») est levé ; le coût d'un lot se note toujours à sa fermeture, mais n'ouvre plus de ligne dans `docs/DECISIONS.md`, ne change plus la taille des lots et ne déclenche plus « rends la main ». Texte : « « Rends la main » se dit à un lot coincé (45 min sans commit, même échec deux fois), jamais à un lot cher (2026-12-22). »
- **P4, guichets** (`docs/REGLES-CHEF.md`, « Chef d'orchestre », ligne ajoutée) : « Guichets (2026-12-22) : les discussions de paquet ne comptent pas dans les dix : dix réparateurs, plus trois guichets au plus. Un guichet libre prend aussitôt les lots finis, trois au plus, par `scripts/bench/porte-paquet.sh` ; repli en 30 min au plus quand un lot est désigné fautif. La durée de chaque porte (premier merge → entrée) s'écrit dans `EN-COURS.md`. » Complète le plafond de `CLAUDE.md` (« jusqu'à 10 discussions au travail en plus du chef »).
- **P5, lots banc côte à côte** (`docs/REGLES-CHEF.md`, « Ordre à la reprise » : « un lot banc à la fois par une discussion neuve ») : « plusieurs lots banc à la fois quand leurs fichiers sont disjoints (`scripts/bench/lots-ouverts.sh --libres`), hors vague de testeurs (2026-12-22) ».
- **P6, à l'essai, sans texte encore** : quatre ouvertures d'un coup, une fois ; sans 429 dans les journaux de départ, « toujours deux par deux » se retire par une ligne dans `docs/DECISIONS.md`.
- **Ligne de fiche pour un lot en relais** (gabarit `GABARIT-FICHES-V3.md`) : « Base : intégration <sha> + têtes finies de <lot A> (<sha>), <lot B> (<sha>). Si l'un d'eux pousse une correction, fusionne sa tête avant ton « fini ». »
- **P7, Fable, accord permanent** (`docs/REGLES-CHEF.md`, « Chef d'orchestre », à la place de la fin de la ligne « Plafond à la reprise ») : « Fable (Benjamin, 2026-12-22 : « 1a » à la question « Fable quand un lot est coincé ou qu'une cause n'est pas claire : A) accord permanent, on te le signale en une ligne à chaque fois ») : quand un lot est coincé (même rouge ou même refus deux fois, 45 min sans commit) ou qu'une cause n'est pas claire après une vraie recherche, le chef ouvre Fable sans attendre, sur une discussion neuve à fiche courte, et le signale à Benjamin en une ligne. Hors de ces deux cas, son accord reste demandé. » Ancien texte à citer : « Fable : seulement sur une discussion neuve à fiche courte, après l'accord de Benjamin, signalée en une ligne. » et, dans « Rôles », « proposer Fable sur telle discussion pour tel sujet ; il décide (2026-11-14) ». Retour arrière : l'accord demandé à chaque fois.

## 5. À faire tout de suite par le chef, dans cet ordre

1. Ouvrir **BANC-RELAIS** et le faire entrer en priorité, seul si besoin. Fichier : `scripts/bench/lots-ouverts.sh` et son test. Acceptation : « deux lots ouverts qui changent un même fichier passent le contrôle quand la tête de l'un est un ancêtre de l'autre ; deux lots côte à côte sur un même fichier sont toujours refusés ; `--libres` dit « libre » pour un fichier tenu seulement par les lots dont le nouveau lot part. » Test rouge d'abord. Tant qu'il n'est pas dans l'intégration, n'ouvrir aucun successeur sur un même fichier : sa branche poussée ferait refuser le pré-vol du précédent.
2. En même temps, les lots banc de R2 et R4 (fichiers disjoints, à vérifier par `--libres`) : un seul self-test pour tous les rejeux (`rejeu-defauts.sh`, `selftest.sh` ; acceptation : « les 13 rejeux se jouent derrière un seul self-test, dont le tampon nomme tous leurs dossiers ; un tampon copié d'ailleurs reste refusé ») ; pré-vol du paquet à côté (`entree-paquet.sh`, `porte-paquet.sh` ; acceptation : « le pré-vol du paquet tourne sur une deuxième machine pendant le self-test et les rejeux, sur la même tête ; l'entrée exige les deux verts sur le même sha ») ; réglage 2 avec le nom d'artefact par tentative (`ci.yml`) ; réglage 4.
3. Dès BANC-RELAIS entré : ouvrir en relais tous les lots dont les précédents sont finis, la plus longue chaîne d'abord (AIDE, puis APPROOT, T17-RETOUR, T17-ANNULER, T17-FEUILLES) et TUTO-2 sur la tête de TUTO-PARTIES. Chaque branche part d'une intégration qui contient BANC-RELAIS.
4. Une discussion « tests seulement » écrit d'avance les tests rouges du lot suivant de la chaîne `AppRoot.kt`.
5. Mesurer : durée de chaque porte et attente de chaque lot fini, dans `EN-COURS.md`, sur les trois premiers paquets ; comparer aux prévisions du § 3. Sans gain mesuré, la règle se retire par une ligne dans `docs/DECISIONS.md`.

## 6. Questions posées à Benjamin, et ses réponses (2026-12-22)

1. « Fable quand un lot est coincé ou qu'une cause n'est pas claire : A) accord permanent, on te le signale en une ligne à chaque fois (recommandé : plus personne n'attend ta réponse) ; B) on te demande à chaque fois, comme aujourd'hui. » Réponse de Benjamin : **« 1a »**. Texte de règle proposé : P7 au § 4.
2. « GitHub Pro, environ 4 dollars par mois : A) on reste comme ça (recommandé : le gain est petit, les vérifications de fond sont juste plus lentes) ; B) tu le prends : deux fois plus de places, les vérifications lancées ensemble ne se ralentissent plus. » Pas de réponse : l'option recommandée vaut (`docs/REGLES-CHEF.md`, « prends les décisions pour moi ») : on reste à 20 places. Retour arrière : il prend GitHub Pro quand il veut (47 min à plusieurs contre 24 seule, § 1.8).

## 7. Ce qui n'est pas vert

- Tous les gains sont des prévisions du modèle du plan ; aucun n'est mesuré. Mesure prévue au § 5, point 5.
- Le relais sur un même fichier ne marche pas avant l'entrée de BANC-RELAIS (2 à 3 h).
- Les 42 min de self-tests en double par portail sont déduites du code, pas chronométrées.
- « Deux par deux » inutile : hypothèse, à prouver par l'essai P6.
- La porte répartie sur trois ou quatre machines (30 à 40 min) est déduite, pas mesurée.
- La porte à 60 min demande deux lots banc qui n'existent pas encore ; d'ici là elle reste vers 135 min par paquet de trois.
- Ce fichier est une proposition : aucune règle n'est changée tant que le chef ne l'a pas écrite, datée.
