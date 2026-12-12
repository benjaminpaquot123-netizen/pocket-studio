# Méta-audit 3 : la méthode de débug (2026-12-12)

Demande de Benjamin (2026-12-12) : « Lance un audit sur la méthode de débug et si on saurait augmenter la trouvaille de bug tout en étant plus rapide sur la réparation et en consommant moins de quotat ».

Lecture seule. Rien n'a été changé dans l'appli, la CI, les réglages ni `CLAUDE.md` : tout ce qui suit est une proposition. Le chantier est en pause (Benjamin, 2026-12-11) ; rien ne s'ouvre sans son go.

Code lu : tête de l'intégration `42bf42abb` (paquet 19 entré). Période mesurée : du 4 au 11 décembre 2026, avec des rappels des tours 0 à 16.

## 1. En bref

Les trois réponses sont « oui », et pour la même raison : aujourd'hui l'effort part aux mauvais endroits.

1. **Trouver plus.** Les vrais bugs sont trouvés par Benjamin et par le robot sur son téléphone, pas par les vagues de testeurs IA. Sur 26 défauts que Benjamin a trouvés à la main, le banc en avait vu 9. Une vague de testeurs IA a coûté 102 $ pour zéro défaut grave. Pendant ce temps, huit sortes de détecteurs automatiques, qui ne coûtent aucun quota, ne sont pas branchés, et les tests de nuit regardent un code vieux de trois semaines.
2. **Réparer plus vite.** Une équipe répare son lot en 30 minutes ; le lot attend ensuite environ 2 heures à la porte. Seuls 18 paquets sur 50 sont verts du premier coup ; 8 à 10 heures par jour partent en paquets rouges. Deux causes font 28 rouges sur 33 : un test « de tout l'écran » que le lot n'avait pas joué (17), et un test instable (11). Les deux se règlent par une machine, pas par une règle de plus.
3. **Dépenser moins.** Un lot écrit très peu et relit énormément : 10 à 15 millions de jetons relus pour 50 000 à 90 000 écrits. Il fait 90 à 130 appels, et chaque appel repaie toute sa mémoire, dont 63 000 jetons de base avant la première ligne de code. La mémoire déborde et se résume 2 à 4 fois par lot. Ce qui multiplie les appels : le code exploré à petites touches (60 à 106 petites lectures par lot), dans des fichiers géants (700 000 et 388 000 signes pour les deux plus touchés). La règle « un lot au-dessus de 2 $ = une ligne » a sonné 287 fois sur 303 : elle ne sert plus. Le coût du chef en décembre n'est écrit nulle part.

Un point à savoir avant de choisir : à 3 équipes ou à 6, un bug réparé coûte pareil (2,96 $ contre 2,75 $, mesuré les 7 et 8 décembre). Le nombre d'équipes règle la vitesse, pas le prix du bug.

## 2. Comment l'audit a été fait

Cinq enquêtes en lecture seule (qui trouve les bugs, quels détecteurs existent, débit des réparations, quota, CI), sur les fichiers du dépôt, les 792 passages de CI relevés par l'API GitHub et les coûts notés dans `EN-COURS.md`. Les chiffres forts ont été recomptés à la main : coûts des 303 lots, passages de CI de décembre, table des défauts cachés, réglages, déclencheurs de la CI.

- **Mesuré** : compté dans un fichier ou une API.
- **Estimé** : calculé à partir de mesures ; le calcul est dit.
- **Pas mesuré** : personne ne le note aujourd'hui (liste au § 8).

Coût de cet audit : 13,4 $ au moment d'écrire ce rapport (compteur de la discussion), environ 17 $ à la fin (estimé).

Une correction en route, gardée ici parce qu'elle sert de leçon : la première version de ce rapport disait qu'une équipe lisait 69 000 jetons en arrivant, d'après la taille des fichiers. Une sonde dans les journaux de deux lots a montré que non (§ 5.2). Un chiffre calculé sur le papier se vérifie dans un vrai journal avant de servir.

## 3. Trouver plus de bugs

### 3.1 Qui trouve quoi aujourd'hui

| Détecteur | Quota | Ce qu'il a rapporté (mesuré) | Limite |
|---|---|---|---|
| Benjamin, à la main | 0 $ (son temps) | 26 défauts cachés et environ 70 retours ; **tous** les vrais défauts de son | il ne peut pas tout essayer |
| Robot de BenStudio Test, sur son téléphone | 256 $ en décembre pour le construire, puis 0 $ par passage | v29 : 29 tests joués sur 31, 9 en échec ; seul à voir les craquements sur un vrai téléphone (charge 126 à 148 %, latence 83,9 ms) | il mesure mais n'alerte pas ; 4 relevés sur 14 venaient du robot lui-même |
| Vagues de testeurs IA (tours 14 à 16) | 254 $ | 11 défauts graves uniques : 4, puis **0 pour 102 $**, puis 7 | environ 23 $ le grave (estimé) ; 43 % des relevés du tour 16 étaient déjà connus ; 31 % des relevés jugés sont des artefacts du banc |
| Robot du banc (balayage des tutos) | 3,27 $ | 0 chapitre bloqué, 36 gênes | ses 3 « graves » étaient faux |
| CI, tests de nuit, relecture, écoute en direct | 0 $ | rendement jamais noté | voir § 8 |

Table des défauts cachés (`defauts-caches.tsv`), les 26 défauts trouvés par Benjamin : le banc en avait vu 9, à moitié 3, jamais 14. Raisons des ratés : texte à l'écran (4), hors de la mission donnée (4), affaire de jugement (3), fichier (2), son (2), moteur factice (1), temps (1) ; 6 sont hors de portée du banc.

Défauts qui reviennent après un « corrigé » : 2 confirmés et 5 probables (logo qui clignote, dnb, pads). Une réparation à 8 $ a été annoncée faite alors que la cause était dans le robot.

### 3.2 Ce qui manque (aucun quota à l'usage)

1. Aucune analyse automatique du code Kotlin (Android Lint, detekt, règles Compose) : rien dans la CI.
2. Aucune analyse automatique du code C++ du moteur (clang-tidy, cppcheck) ; le moteur Android ne refuse pas les avertissements.
3. Aucun test « à l'aveugle » du chargement des projets (libFuzzer, Jazzer) : un fichier abîmé n'est essayé que par deux tests écrits à la main.
4. La règle du thread audio (ni allocation ni verrou) n'est vérifiée que par une lecture de texte (`scripts/ci/audio-thread-lint.py`), jamais pendant que le moteur tourne (RealtimeSanitizer, cité dans ce script, demande un clang récent : à vérifier).
5. Les captures d'écran ne bloquent rien (`scripts/screenshot-diff.py` : « Never fails the build ») ; 113 à 192 captures périmées sont tolérées.
6. Les tests de nuit tournent sur `main`, figé depuis le 18 novembre. `CLAUDE.md` demande de les lancer à la main sur l'intégration à chaque rangement : le dernier date du 1er décembre, une quarantaine de paquets plus tôt.
7. Aucune mesure de ce que les tests couvrent (Kover), ni de leur mordant (pitest sur `project-model`).
8. Le « singe » rejoue chaque nuit les mêmes 1 500 gestes (graine 4242) ; deux parcours seulement sur téléphone simulé ; le workflow d'audit sur téléphone simulé (version finale, démarrage à froid) n'a jamais tourné.

### 3.3 Propositions

- **T1. Tests de nuit sur l'intégration, lancés par le script d'entrée de paquet** (une fois par jour au plus), puisque rien ne peut changer sur `main`. Gain : 30 minutes de charge, vitesse du moteur et usage réel sur le vrai code, chaque nuit. Garde-fou : un rouge de nuit = une ligne dans « Ce qui n'est pas vert ».
- **T2. Le robot de BenStudio Test alerte.** Seuils sur la charge, la latence et les coupures ; une ligne rouge en tête du rapport ; et le rapport porte de quoi diagnostiquer du premier coup (charge par scénario, sauts, modèle du téléphone, version). C'est le seul détecteur de la sorte de bug qui compte le plus pour Benjamin, et chaque aller-retour avec son téléphone coûte un jour.
- **T3. Analyse automatique avec « base gelée »** : Android Lint (qui sait aussi voir une traduction manquante), detekt, règles Compose, clang-tidy. Les défauts d'aujourd'hui sont gelés dans une liste ; seuls les nouveaux bloquent. Un lot banc ; licences à vérifier et `THIRD_PARTY.md` à tenir.
- **T4. Explorateurs de nuit** : singe à graine qui change chaque nuit (graine écrite pour rejouer), essai à l'aveugle du chargement de projet, thread audio surveillé en marche. Zéro quota ; un plantage trouvé arrive avec son rejeu.
- **T5. Captures bloquantes**, après le lot CAPTURES qui remet les périmées à zéro. Un lot qui change un écran réenregistre ses captures ; les autres écrans ne doivent pas bouger.
- **T6. Testeurs IA : petits et visés.** Garder la règle (seulement avant une BenStudio Test demandée) et la décision du 11 décembre (6 sièges ou 150 gestes). Ajouter : missions tirées de ce qui a changé depuis la dernière vague et des familles que le banc rate (texte à l'écran, hors mission) ; les « déjà connus » retirés par programme avant le tri ; le prix du défaut grave écrit après chaque vague ; une vague à zéro grave arrête la suivante.
- **T7. Un seul chiffre pour la trouvaille** : à chaque bug trouvé par Benjamin, une ligne « quel détecteur aurait dû le voir » (la table existe), et le contrôle manquant s'ajoute. Chiffre suivi : part des bugs de Benjamin qu'une machine avait vus avant lui. Aujourd'hui : 9 sur 26.

## 4. Réparer plus vite

### 4.1 Où passe le temps (mesuré, 7 au 11 décembre)

- 86 lots de défauts les 7 et 8 décembre : 604 $, 6,87 $ le lot au milieu. Sur 360 défauts inscrits dans les fiches : 214 réparés ou tentés (59 %), 79 « déjà faits » (22 %), 67 « bloqués, hors liste de fichiers » (19 %).
- De l'ouverture au « fini » : **30 minutes** au milieu. Du « fini » à l'entrée dans l'appli : **environ 118 minutes** (estimé). La chaîne du cœur (C02 à C04) : 12 à 13 heures.
- Paquets : 18 verts du premier coup sur 50 (36 %). De la première CI au vert : 66 minutes au milieu, 157 en moyenne. Temps perdu en paquets rouges : 8 à 10 heures par jour.
- Attentes pour rien : arrêt de 14 h 30 sur la limite de la semaine (7 au 8 décembre) ; CI de paquet jamais lancées (environ 2 h) ; fiche envoyée à une discussion archivée (1 h) ; relances de tests instables faites à la main avec 22 à 28 minutes de retard.
- Débit : 8,2 défauts réparés par heure à 3 équipes, 18,8 à 5 ou 6 équipes. Mais ce sont les entrées, pas les équipes, qui bouchent ; deux fichiers partagés (`AppRoot`, `RhythmViewModel`) mettent les lots à la file.

### 4.2 Pourquoi un paquet est rouge (33 premiers rouges)

| Cause | Nombre | Se voyait avant la CI ? |
|---|---|---|
| Un test « de tout l'écran » ou de toutes les langues cassé par un lot qui ne l'avait pas joué | 17 | oui, il casse aussi sur la machine de l'équipe |
| Test instable (vert à la relance) | 11 | non, mais une relance automatique suffit |
| Erreur de méthode ou de garde du chef | 4 | oui |
| Fuite d'état du banc | 1 | non |

Aucun rouge ne vient d'un conflit de fusion. Quatre rouges viennent d'un paquet empilé sur une base déjà rouge. La liste des classes de garde (`garde-classes.txt`) grandit toujours un rouge trop tard.

### 4.3 La CI (mesuré, décembre)

- 492 passages : 182 verts, 111 rouges, 199 annulés. Un passage vert : 34 minutes au milieu, 57 pour un sur dix.
- Sur l'intégration : 241 passages dont **172 annulés** (71 %), tous lancés par la PR nº 60 à chaque poussée, texte compris.
- Chemin le plus long : « Quick checks » 6,2 minutes (dont 4 min 30 de pré-vol), qui retient tous les autres jobs, puis un lot de tests de 22 à 25 minutes (il y en a 6).
- Relances : 43, dont 28 vertes (65 %). Aucune relance automatique : pas de greffon de relance dans Gradle.

### 4.4 Propositions

- **V1. Relance automatique des tests instables, dans le job.** Greffon Gradle `test-retry` (une seule relance, seulement sur les tests de l'appli) ; le job liste ce qui a été relancé et ajoute la ligne dans `INSTABLES.md`. Gain : 11 rouges sur 33, 20 à 28 minutes par paquet touché, un réveil du chef en moins. Garde-fou : jamais plus d'une relance ; un test relancé trois fois en sept jours ouvre son lot banc ; rien n'est sauté.
- **V2. Garde transverse par étiquette, pas par liste.** Marquer une fois pour toutes les tests qui parcourent tous les écrans, toutes les langues ou tous les textes, et faire jouer « tout ce qui porte l'étiquette » au pré-vol. Gain visé : les 17 rouges les plus fréquents. Garde-fou : un rouge de CI sur un test sans étiquette lui met l'étiquette dans le même réveil.
- **V3. Entrée de paquet par un seul script** : refus si la base n'est pas verte, pré-vol, lancement de la CI, attente, une relance des jobs rouges, verdict. Le chef ne se réveille qu'au verdict. Gain : les oublis ci-dessus (environ 2 h par jour), et « rien sur une base rouge » tenu par une machine. `ci-attente.sh` existe : on l'étend.
- **V4. CI plus courte** : les autres jobs ne patientent plus derrière « Quick checks » (6 minutes de moins) ; 9 lots de tests au lieu de 6 (environ 7 minutes de moins). Visé : 34 → 22 à 24 minutes (estimé).
- **V5. Pas de CI complète pour une poussée de texte sur l'intégration** (`paths-ignore` sur `docs/**` et `*.md` dans le déclencheur de PR). Gain : la plupart des 172 passages annulés. À mesurer : ces passages font-ils attendre les CI de paquet (plafond de jobs en même temps) ?
- **V6. Tri « rouge d'abord » et lots par fichier chaud.** 41 % des défauts d'une fiche n'étaient pas réparables par le lot (22 % déjà faits, 19 % hors liste). Le tri écrit le test rouge de chaque défaut avant d'ouvrir les lots : le « déjà fait » sort tout de suite, et le test dit dans quel fichier est la faute. Un fichier chaud = un lot qui prend tous ses défauts.
- **V7. Défaut qui revient : pas de troisième essai à l'aveugle.** Après deux « tenté » sans constat, une page de recherche de cause (ce qui a été essayé, ce qui a été mesuré) avant tout nouveau lot.

- **V8. Découper les deux fichiers géants pendant la pause**, quand aucun lot n'est ouvert dessus. `AppRoot.kt` (388 000 signes) : ses écrans rangés par fonction dans des fichiers du même dossier, sans changer une ligne de comportement. `RhythmViewModel.kt` (700 000 signes) : par domaine, une extraction à la fois. Gain : les lots ne font plus la file sur deux fichiers (5 équipes tombées à 2 le 8 décembre), les lectures visent juste. Garde-fou : un lot par fichier, seul sur son fichier ; tous les tests et les captures verts avant et après, sans en toucher un seul.

Gain d'ensemble (estimé) : si V1 et V2 tiennent, la part des paquets verts du premier coup passe de 36 % à environ 75 %, et le temps perdu de 8 à 10 heures par jour à 2 ou 3.

## 5. Dépenser moins de quota

### 5.1 Où part la dépense (303 lots du 4 au 11 décembre : 2 753 $, mesuré ; partage par famille estimé à 5 % près)

| Famille | Dépense | Part |
|---|---|---|
| Réparations de l'appli (185 lots, 7,07 $ au milieu) | 1 438 $ | 52 % |
| Son et moteur | 334 $ | 12 % |
| Vagues de testeurs IA (9 lots, 27,72 $ au milieu) | 283 $ | 10 % |
| BenStudio Test et son robot | 256 $ | 9 % |
| Banc, outils, CI | 187 $ | 7 % |
| Recherches de cause et audits au modèle le plus fort (10 lots) | 177 $ | 6 % |
| Tri, pré-vol, corrections de paquet | 75 $ | 3 % |

77 lots au-dessus de 10 $ font la moitié de la dépense (1 385 $). 287 lots sur 303 dépassent les 2 $ de la règle.

### 5.2 Constats

**Un lot vu de l'intérieur** (sonde sur deux lots du 11 décembre, journaux lus du début à la fin ; mesuré) :

| | COQUILLE-7 | RESTES-4 |
|---|---|---|
| Coût | 9,63 $ | 6,06 $ |
| Durée | 45 min | 37 min |
| Appels au modèle | 127 | 86 |
| Jetons relus en mémoire | 15,0 millions | 10,0 millions |
| Jetons mis en mémoire | 0,63 million | 0,41 million |
| Jetons écrits | 0,09 million | 0,05 million |
| Résumés de mémoire | 4 (en 13 minutes) | 2 |
| Petites lectures (git, grep, sed) | 106 | 60 |
| Commandes Gradle, texte reçu | 17, 8 855 signes | 19, 9 631 signes |

- **La base.** La mémoire d'une équipe pèse 63 000 jetons au premier appel, avant toute lecture de code : consignes du système, outils, `CLAUDE.md` (8 000 à 9 000), fiche. Elle est repayée à chaque appel : 127 × 63 000 = 8 millions sur les 15 relus, soit la moitié.
- **Les résumés.** Après un résumé, la mémoire repart d'environ 100 000 jetons, pas de 63 000 ; le seuil est à 144 000. Il reste 42 000 jetons de marge, d'où un résumé toutes les quatre à cinq minutes. Chaque résumé remet environ 100 000 jetons en mémoire : pour COQUILLE-7, environ 400 000 des 626 000 jetons mis en mémoire, soit un quart de son coût (estimé).
- **Les petites touches.** 106 lectures de 3 200 signes en moyenne, toutes par `sed`, `grep` ou `git` ; aucune par l'outil de lecture. Chacune paie toute la mémoire : environ 0,04 $ la lecture (estimé), quelle que soit sa taille.
- **Ce qui marche.** Les journaux Gradle arrivent bien résumés (9 000 signes pour 17 commandes) : la règle « résumé des journaux » tient.
- **Partage du coût d'un lot** (estimé avec les rapports de prix habituels, qui retombent à 1 à 4 % près sur les deux montants) : relecture environ la moitié, mise en mémoire environ 40 %, écriture environ 15 %.

**Autour du lot :**

- **Le journal `EN-COURS.md`** pèse 197 112 signes (696 lignes, 16 fois plus qu'il y a trois semaines) et `CLAUDE.md` demande à chaque équipe de le lire. Dans la sonde, les équipes n'en lisent que le haut, une seule fois (`head -60` : 17 260 signes ; `sed -n 1,80p` : environ 21 000), soit 9 à 10 % du fichier, et ne le relisent pas après un résumé. Il ne coûte donc pas cher en quota. Mais la rubrique « En arrivant » est à la ligne 366 : aucune des deux équipes ne l'a lue.
- **Des fichiers géants.** `RhythmViewModel.kt` : 700 000 signes, plus que la mémoire entière d'une équipe. `AppRoot.kt` : 388 000. Sept fichiers de l'appli sur 263 dépassent 100 000 signes. Ce sont aussi les deux fichiers qui mettent les lots à la file (§ 4.1).
- **La règle des 2 $ ne sert plus** : elle sonne 287 fois sur 303, donc personne ne l'entend.
- **Le chef.** Coût à vie : 12 264 $, dont la plus grande part date d'avant la mi-novembre. Son coût de décembre n'est écrit nulle part. Mesure courte du 11 décembre au soir : 1,51 $ en 55 minutes pour 4 réveils, soit 0,04 à 0,09 $ par geste à 120 000 à 150 000 jetons de mémoire. Il écrit le même état dans trois fichiers (39 à 222 commits de texte seul par jour).
- **`CLAUDE.md`** fait 8 000 à 9 000 jetons, chargés dans chaque discussion et chaque sous-agent ; trois chapitres de méthode se recouvrent, et `PLAN-TOUR-10` § 8.3 y comptait 20 doublons ou contradictions.
- **Vérifier coûte un cinquième** : testeurs IA et BenStudio Test font 539 $ (19,6 %).
- **Le nombre d'équipes ne change pas le prix du bug** : 2,96 $ à 3 équipes, 2,75 $ à 5 ou 6. Il change la vitesse, et le jour où la limite de la semaine est atteinte.

### 5.3 Propositions

- **Q1. Moins d'appels par lot.** Une ligne dans le gabarit de fiche : « regroupe tes lectures : plusieurs fichiers et plusieurs recherches dans un seul appel ». Et une fiche qui donne le fichier et les lignes de chaque défaut (le tri « rouge d'abord » de V6 les fournit). Gain (estimé) : un tiers d'appels en moins, soit 10 à 15 % du coût d'un lot. Preuve : le nombre d'appels par défaut réparé, lu dans le compteur de la discussion, avant et après.
- **Q2. Le chef passe la main à 100 000 jetons** à un chef neuf qui repart d'`EN-COURS.md`, et écrit une ligne par jour : date, coût cumulé (`get_session`). Gain : chaque geste du chef repaie moins de mémoire ; son coût devient enfin mesuré.
- **Q3. `EN-COURS.md` en une page, un état dans un seul fichier.** État seul (discussions ouvertes, lots suivants, ce qui attend Benjamin, ce qui n'est pas vert), 6 000 signes au plus, « En arrivant » en tête ; le journal part dans `EN-COURS-JOURNAL.md` ; `PROGRESS.md` y renvoie en dix lignes ; `DECISIONS.md` ne reçoit que les vraies décisions. Gain en quota pour les équipes : petit (2 à 4 % d'un lot, estimé), puisqu'elles coupent déjà. Le vrai gain : toutes lisent la même chose, consignes d'arrivée comprises, et le chef écrit une fois au lieu de trois. Garde-fou : la taille du fichier est vérifiée dans « Quick checks ».
- **Q4. Remplacer la règle des 2 $ par une alerte qui sert** : un lot qui passe 10 $ s'arrête et dit où il en est ; une discussion neuve reprend le reste. Suivre le prix par défaut réparé (2,82 $ aujourd'hui) plutôt que le prix par lot.
- **Q5. `CLAUDE.md` en deux** : les règles pour tous (courtes) et un fichier lu par le chef seul. Les règles datées de Benjamin restent mot pour mot ; elles changent seulement de fichier. Gain (estimé) : 6 000 jetons de moins sur les 63 000 de base, soit environ 3 % par lot, pour toujours. À faire par le chef, avec l'accord de Benjamin. **Mesuré à la découpe (2026-12-12, § 9)** : 10 000 signes de moins sur 26 208 (38 %, après la relecture à l'aveugle), soit environ 3 100 jetons (estimé d'après les signes) : un peu moins de 2 % par lot, pas 3 %.
- **Q6. Moins de vérification payante, plus de vérification gratuite** : T1 à T5 ne coûtent aucun quota à l'usage ; T6 divise les vagues par deux.
- **Q7. Moins de lots de correction** : 17 lots de correction de paquet ont coûté 82 $ (12 % des lots mesurés), plus 12,5 $ de recherche de cause. V1 et V2 en retirent la plus grande part.

## 6. Ce que les audits d'avant avaient demandé

| Demande (ACCELERER, AUDIT-REPRISE, CAUSE-PAQUETS-ROUGES, PLAN-TOUR-10) | État au 11 décembre |
|---|---|
| Pré-vol avant chaque CI de paquet | appliqué, à moitié efficace (trois paquets sont passés au travers) |
| Lots larges, BenStudio Test à part | appliqué |
| Une relance tout de suite, registre des instables | appliqué à la main ; la partie script n'existe pas |
| [skip ci] sur les entrées de texte | à moitié |
| Le lot fautif corrige lui-même | appliqué |
| Tri des « déjà faits » | appliqué (lots à 0,93 à 1,22 $) |
| CI plus courte | **pas appliqué** |
| Ne pas empiler sur du rouge | pas tenu le 8 décembre |
| Liste de garde à jour | toujours un rouge trop tard |
| Lots regroupés par fichier chaud | **pas appliqué** (56 lots de 4 défauts, 19 % de bloqués) |
| Un seul lot pour les captures | pas fait |
| Lecture d'arrivée courte | appliquée le 19 novembre ; le fichier a regrossi de 16 fois, les équipes s'en sortent en n'en lisant que le haut |
| Mémoire courte (seuil à 144 000) | posé ; donne 2 à 4 résumés par lot, effet net jamais mesuré |
| Durée de vie d'une heure pour la mémoire des sous-agents (METHODE-V4) | jamais posé ; à vérifier avant de le poser |

Leçon : ce qui a tenu, c'est ce qu'un script ou la CI impose. Ce qui dépend de la mémoire du chef retombe en deux semaines. D'où le parti pris de ce rapport : des machines, pas des règles en plus.

## 7. Ordre proposé à la reprise

| Nº | Changement | Sert à | Effort | Gain attendu |
|---|---|---|---|---|
| 1 | Q1 lectures groupées (une ligne dans le gabarit de fiche) | dépenser moins | dix minutes du chef | 10 à 15 % par lot (estimé) |
| 2 | V1 relance automatique des instables | vite | un lot banc | un rouge sur trois |
| 3 | V3 entrée de paquet par script, avec T1 tests de nuit sur l'intégration | vite, trouver | un lot banc | environ 2 h par jour ; la nuit teste le vrai code |
| 4 | V2 garde transverse par étiquette | vite | un lot banc | un rouge sur deux |
| 5 | V4 et V5 CI plus courte, pas de CI pour du texte | vite | un lot banc | 10 à 12 minutes par passage |
| 6 | Q2 et Q3 chef à mémoire courte, coût noté chaque jour, `EN-COURS.md` en une page | dépenser moins | règle du chef | à mesurer |
| 7 | V8 découpe des deux fichiers géants | vite, dépenser moins | deux lots, pendant la pause | plus de file sur deux fichiers |
| 8 | T2 robot de BenStudio Test qui alerte | trouver | un lot bentest | les bugs de son vus du premier coup |
| 9 | T3 analyse automatique à base gelée | trouver | un à deux lots banc | des familles entières de bugs, sans quota |
| 10 | T4 et T5 explorateurs de nuit, captures bloquantes | trouver | deux lots banc | plantages et écrans abîmés, sans quota |
| 11 | T6, Q4, Q5, V6, V7 règles | les trois | texte | tient la dépense |

Les numéros 1 à 5 tiennent en une demi-journée à une équipe, et se remboursent dès les paquets suivants.

## 8. Ce qu'on ne sait pas mesurer aujourd'hui

- Le coût du chef en décembre (estimé entre 10 et 30 % de la dépense ; à mesurer par Q2).
- Le prix d'un défaut « corrigé et constaté » : `EN-COURS.md` ne relie pas les montants aux constats.
- Ce que trouvent la CI, les tests de nuit, la relecture et l'écoute en direct.
- Les faux verts du banc (seuls les faux défauts sont comptés).
- Le coût des tours 0 à 13.
- Le plafond de jobs GitHub en même temps, et ce qu'il fait attendre.
- Ce qu'il y a dans les 63 000 jetons de base d'une équipe, hors `CLAUDE.md` (outils chargés d'office), et si on peut l'alléger.
- La bonne taille d'un lot : un résumé de mémoire remet 100 000 jetons en mémoire, une discussion neuve 63 000 ; à essayer sur un paquet, en dollars par défaut réparé.
- La durée de vie de la mémoire tampon (une heure aujourd'hui, d'après le prix payé) contre cinq minutes : moins cher à l'écriture, mais perdu à chaque attente longue. À mesurer avant d'y toucher.
- La sonde ne porte que sur deux lots : à refaire sur dix avant d'en tirer une règle.

## 9. Décisions de Benjamin (2026-12-12) et ce qui est appliqué

Benjamin : « 1a et il faut que toute les règles soit écris dans le marbre », puis « 2a ».

- **1A, l'ordre** : à la reprise, les cinq réglages du § 7 d'abord (le premier est déjà en vigueur ; les quatre autres, un lot banc à la fois, une seule discussion au travail), puis le paquet 20 et TUTO-8. Ce n'est pas le « go » : la pause tient jusqu'à lui.
- **2A, `CLAUDE.md` en deux** : fait. Les règles pour toutes restent dans `CLAUDE.md` (93 lignes, 16 208 signes) ; la part du chef est dans `docs/REGLES-CHEF.md`, avec la même force. Preuve : les 119 lignes non vides de l'ancien fichier se retrouvent toutes, une seule fois, octet pour octet, dans l'un des deux (73 restent, 46 passent au chef), ordre gardé.
- **« Dans le marbre »** : une règle permanente n'existe que si elle est écrite, datée, dans l'un de ces deux fichiers (la fiche du chef garde toute sa force pour son lot) ; aucune ne s'efface ni ne se réécrit sans une demande de Benjamin ou une ligne datée dans `docs/DECISIONS.md` qui cite l'ancien texte.
- **En vigueur dès maintenant** (texte seul) : lectures groupées (Q1, à l'essai, dans `CLAUDE.md` et dans le gabarit des fiches) ; ligne de coût dans `docs/DECISIONS.md` seulement au-dessus de 10 $ par lot, et prix d'un défaut réparé comme chiffre suivi (Q4) ; passage de main d'un lot trop cher (Q4, à l'essai : le chef écrit « rends la main ») ; ligne de coût du chef par jour (Q2, en partie) ; défaut qui revient (V7) ; vagues de testeurs petites et visées (T6) ; un seul chiffre pour la trouvaille (T7).
- **À livrer, chacun avec sa phrase d'acceptation** (`docs/REGLES-CHEF.md`, « Réglages de la méthode ») : V1, V3 avec T1, V2, V4 avec V5, puis Q3, V8, T2, T3, T4, T5, et le tri « rouge d'abord » (V6 : il change le rôle du trieur et le pré-vol). L'équipe qui livre un outil propose le texte de sa règle ; le chef l'écrit à l'entrée du paquet.
- **Pas écrit** : le passage de main du chef à 100 000 jetons (Q2). Un chef neuf change la discussion où Benjamin parle : c'est à lui de le dire, la question lui sera posée à ce moment-là.
- **Mesure ajoutée** : un réveil à froid du chef a coûté 1,23 $ (144 302 jetons remis en mémoire) le 2026-12-12 : chaque réveil évité du chef compte.
- **Relecture à l'aveugle** (un sous-agent neuf, 2026-12-12) : 12 remarques sur les lignes ajoutées, dont des phrases qui contredisaient des règles en place ; corrigées le jour même (détail : `docs/DECISIONS.md`). La preuve de la découpe est rejouée après correction : toujours 0 ligne perdue.

## 10. Ce qui n'est pas vert

- Les outils des réglages 2 à 5 ne sont pas construits : seules leurs règles et leurs phrases d'acceptation sont écrites.
- Rien n'est encore prouvé par la mesure : le tri « rouge d'abord » attend son outil ; les lectures groupées et le passage de main d'un lot trop cher sont à l'essai sur les dix premiers lots de la reprise.
- `docs/REGLES-CHEF.md` ne se recharge pas tout seul après un résumé de mémoire : cela tient à une consigne écrite en tête de `CLAUDE.md`, pas encore à une machine.
- La garde du marbre (un contrôle qui refuse une règle effacée) n'existe pas encore : elle part avec le premier lot banc de la reprise.
- Le chantier est en pause : paquet 20 (COQUILLE-7, RESTES-4, MOTEUR-CHARGE-2), recette dnb et lot TUTO-8 (7 défauts graves des tutos) attendent le go de Benjamin.
- Les gains « estimés » restent à prouver, chacun par la mesure dite dans sa ligne.
- Tests de nuit : verts, mais sur `main` seulement.
