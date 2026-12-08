# Accélérer la fin de la reprise (analyse du 2026-12-08)

Branche : `eq/fable-vitesse`, partie de l'intégration `ccr-80af1a1b-mn0wec` (`768b4b33`). Rien de l'appli, du banc ni de la CI n'a été modifié : ce fichier est le seul changement.
Heures en UTC (la Belgique est une heure plus tard). « Mesuré » = lu par `gh api` (CI) ou chronométré ici ; « estimé » = calcul à partir de ces mesures, écrit comme tel. Les commandes pour tout refaire sont au § 6.

## 0. En bref

- Le 8 décembre, 23 CI de paquet ont fini ; **8 seulement étaient vertes au premier passage** (35 %). Sept paquets ont mis 14 h 07 en tout entre leur première CI et leur vert, pour 4 h 12 si chaque CI avait été verte d'emblée : **9 h 55 perdues**.
- Sur les 15 premiers passages rouges : **10 sont des tests qui tombent à l'identique en local** (le lot ne les avait pas lancés), **5 sont des tests instables** (trois fois le même le même jour).
- Les gros gains ne sont pas dans la vitesse de la CI (36 min quand elle est seule) : ils sont dans **ne plus lancer une CI qui va rougir**, **ne plus travailler à la file sur les mêmes fichiers**, et **préparer BenStudio Test pendant les réparations, pas après**.
- Estimation pour ce qui reste (12 gênes, fin du paquet 13, BenStudio Test, hors contrôles finaux) : **6 à 12 h avec la méthode du jour, 3 h à 4 h 30 avec les mesures ci-dessous**.

## 1. Les cinq mesures demandées

### 1.1 Temps perdu par paquet (mesuré)

CI de paquet du 8 décembre (`workflow_dispatch`), de la première CI lancée au vert :

| Paquet | CI (dans l'ordre) | Première CI → vert | Perdu (contre 36 min) |
|---|---|---|---|
| l33h | 1068 rouge, 1069 rouge puis verte à la relance | 1 h 33 | 57 min |
| l33i | 1071 rouge, 1072 verte | 1 h 24 | 48 min |
| morceau | 1074 verte | 39 min | 3 min |
| paquet 11 | 1077 verte (lancée avec trois autres) | 65 min | 29 min |
| paquet 10 | 1076 rouge, 1080 rouge puis verte à la relance | 3 h 15 | 2 h 39 |
| paquet 12 | 1078 rouge, 1081 rouge puis verte à la relance, 1084 rouge, 1086 verte | 5 h 06 | 4 h 30 |
| divers-2 | 1088 rouge puis verte à la relance | 65 min | 29 min |
| **Total** | | **14 h 07** | **9 h 55** |

Médiane 84 min, moyenne 121 min par paquet. La chaîne cœur → paquet 13 (CI 1067, 1070, 1073, 1082, 1085, 1089, puis 1091 encore en cours à 17 h 05) n'est pas dans le tableau : commencée à 04 h 14, pas encore verte, soit plus de 12 h, et quatre lots de correction à la suite sur le paquet 13 (P13-R, R2, R3, R4) entre 12 h 42 et 16 h 39.

Où part le temps :

- **Une CI seule dure 35 à 37 min** (1086, 1089, 1080 et 1088 au premier passage). CI 1086, job par job : « Quick checks » 7,3 min, puis tout le reste attend derrière ; lots de tests 14,2 / 21,9 / 27,3 / 23,3 / 18,1 / 21,1 min ; sanitizers 24,1 ; écoute en direct 16,6 ; téléphone simulé 14,3 ; sons 9,3 / 13,7 / 19,9. Le chemin le plus long est « Quick checks » + le lot 3.
- **Plusieurs CI en même temps se gênent** (18 jobs chacune) : trois ensemble 42 à 50 min (1081, 1084, 1085 ; attente d'un job jusqu'à 17,8 min), quatre ensemble 47, 47, 65 et 67 min (1075 à 1078). Cela reste plus court qu'à la file (4 × 36 = 144 min) : **mettre les CI en série ne fait rien gagner**, il faut en lancer moins.
- **Cinq CI de l'intégration ont rejoué un code déjà vert** (1075, 1079, 1083, 1087, 1090 : 47 + 35 + 38 + 29 + 34 = **183 min de machines**). Elles partent seules à chaque entrée (`pull_request`), alors que la fusion d'entrée ne diffère de la tête verte du paquet que par des fichiers sous `docs/` (vérifié pour 469b22a5 → 4e1fae92, 465ce86a → 4564b2eb, db231f0f → 5cee31d8). Elles prennent des machines aux CI de paquet lancées au même moment (1083 avec 1084 et 1085). La 1087 a fini rouge sur un test instable et n'a été ni relancée ni lue.
- **Oubli de lancement** : CI des paquets 10 et 12 jamais lancées après une fusion ; 2 h d'attente selon le journal du chef (`EN-COURS.md`, entrée « 13:22 » ; `ERREURS-PASSEES.md`, ligne du 2026-12-08). Mesuré : 84 et 60 min entre la fin du rouge précédent et la création de la CI suivante (correction comprise).
- **Message à une discussion déjà archivée** (fiche élargie du paquet 13, `EN-COURS.md`) : un lot de plus (P13-R3).

### 1.2 Causes des rouges récents (mesuré)

Premiers passages rouges du 8 décembre, classés :

| Famille | CI | Nombre |
|---|---|---|
| Test qui tombe à l'identique en local (transverse : mots, langues, recensement, textes du tuto, trajets) | 1067, 1068, 1070, 1071, 1073, 1076, 1078, 1082, 1085, 1089 | 10 |
| Test instable (vert à la relance, sans changement de code) | 1069, 1080 (renommage d'un morceau), 1081 (téléphone simulé), 1084 (renommage, 3e fois), 1088 (écoute en direct) | 5 |

Trois de ces dix CI ont été lancées sur une tête dont les rouges étaient déjà écrits dans `EN-COURS.md` avant le lancement (1067 : « déjà signalés rouges sur sa base » ; 1076 et 1078 : rouges hérités de la chaîne).

Les quatre CI nommées dans la fiche :

| CI | Cause | Un test local de deux minutes l'aurait-il évitée ? |
|---|---|---|
| 1080 (paquet 10) | `Tour3StudioRenameIdleTest`, instable (déjà diagnostiqué le matin : `CAUSE-PAQUETS-ROUGES.md`, ligne 1 du tableau, vert en local) | Non : il est vert en local. Évitable autrement : la correction du test était écrite depuis le matin (règle 5 du même fichier) et n'était pas encore faite. |
| 1084 (paquet 12) | Le même test, une 3e fois dans la journée ; traité comme « vrai rouge » | Non. Coût : paquet 12 vert à 12 h 31 (CI 1081), rentré seulement après la CI 1086 à 14 h 25, soit 1 h 54, plus le lot RENAME-R (8,61 $). |
| 1088 (divers-2) | Écoute en direct instable (`LiveSongRecorder`), verte à la relance | Non. Une relance automatique des seuls jobs rouges aurait suffi (28 min à la main). |
| 1089 (paquet 13) | `F58HindiSimpleTest` : deux textes hindi en lettres latines venus du tuto 4 | **Oui.** Rejoué ici sur la tête rouge `e3c7f7bd` : `:project-model:test --tests '*.F58HindiSimpleTest'` tombe en **98 s**, au même endroit (`F58HindiSimpleTest.kt:24`). Le test est dans `:project-model`, que la garde transverse ne lance que pour deux classes ; un lot qui ne lance que les tests de l'appli ne peut pas le voir (`:app:testDebugUnitTest --tests '*.F58HindiSimpleTest'` répond « No tests found » en 36 s). Le module entier, lui, prend 6 min (§ 1.5). |

Constat sur la garde transverse (`scripts/bench/garde-transverse.sh`, 14 classes de l'appli + 2 de `:project-model`) : elle a été créée dans la journée et **sa liste a toujours un rouge de retard**. Après elle, sont encore tombées en CI des classes qui n'y sont pas : `Tour5BloquantsTest`, `ThumbBarBigTextTest`, `Coquille3SeatTest`, `Tour8KeyboardBigFontTest` (1073) ; `L29TutoNamesShownTest`, `T11T2TextsTest`, `Tour6Tuto4TechnoTest`, `Tour6TutoPadNamesTest` (1076) ; `BenchRecetteTest` (1085) ; `F58HindiSimpleTest` (1089). La règle « la liste grandit d'une classe à chaque paquet rouge » est tenue à la main, et aucune de ces dix classes n'y a été ajoutée.

### 1.3 Coût et durée par lot (mesuré, `EN-COURS.md`)

- Lots de 4 défauts du 8 décembre : **20 à 75 min** (F59 20 min, F60-B 24, F64 27, F61-B 29, F04 30, F53-B 34, SEA-R 36, TUTO-1 40, F53-C 64, TUTO-2 74), soit 5 à 19 min par défaut, et **3 à 16 $** (médiane vers 7 $).
- Lots de correction de paquet : 1,19 à 14,95 $ (P13-R3 1,19 ; P10-R 1,61 ; P13-R2 1,77 ; P10-R2 1,95 ; P13-R 2,45 ; CŒUR-R 4,42 ; P12-R 4,71 ; CŒUR-R2 7,07 ; CŒUR-R3 8,29 ; RENAME-R 8,61 ; REMIX-R 8,63 ; C02-R 14,95). **Douze lots de correction dans la journée, 65,65 $.**
- Lots qui n'avaient presque rien à réparer : L02 (0 sur 4, déjà faits, 2,66 $), DIVERS-1 (1 fait, 3 non reproduits, 6,47 $) ; DIVERS-2 : deux « already fixed » dans ses commits (`c45ac860`, `2860da85`).
- « Bloqué hors liste » fréquent sur les fiches étroites : F20 4 sur 4, F18 3 sur 4, F19 3 sur 4, F16 3 sur 4, F61-B 2 sur 4 ; L21 : 8 bloqués.
- Le coût par défaut baisse quand le lot grossit : 4,6 $ par défaut pour un lot de 3, 1,5 $ pour un lot de 14 (5 et 6 décembre).

### 1.4 Étapes de la méthode qui ne protègent plus rien

| Étape | Ce qu'elle coûte | Pourquoi elle ne protège plus |
|---|---|---|
| CI complète de l'intégration après chaque entrée | 29 à 47 min de machines, 5 fois le 8 décembre | Le code est déjà vert sur la tête du paquet ; la fusion n'ajoute que des fichiers sous `docs/`. La seule rouge (1087) était un instable, et personne ne l'a lue. |
| « Quick checks » bloquant pour tous les jobs (`needs: quick`, `.github/workflows/ci.yml`) | 5,2 à 7,3 min au début de chaque CI | **0 échec sur les 50 dernières CI lues** (1040 à 1090 : 48 succès, 2 annulations). Il ne « coûte » plus « une minute » comme le dit son commentaire : il en dure 7. |
| Liste de la garde transverse tenue à la main | Un paquet rouge par classe oubliée | Dix classes tombées après sa création n'y sont pas (§ 1.2). |
| « Deuxième rouge sur le même test = vrai rouge » | 1 h 54 et 8,61 $ (CI 1084) | Vrai pour un test inconnu, faux pour un instable déjà diagnostiqué et écrit. |
| Durées de tests du découpage (`scripts/ci/test-durations.tsv`) | Lots de tests de 14 à 27 min au lieu de 21 | 884 classes connues pour 1368 jouées : **35 % des classes comptent pour 3 s par défaut** (`shards.py`, `DEFAULT_SECONDS`). Le commentaire du workflow dit encore « about 12 minutes of tests each ». |
| « Pas de discussion pour moins de 6 défauts » | En fin de liste, empêche d'ouvrir un lot de 4 sur une zone libre | Utile quand la file est longue ; avec 12 gênes, elle force la file sur les fichiers du cœur. |
| L'équipe « s'archive seule » dès son « fini » | Un lot de correction neuf à chaque rouge (machine froide, relecture du contexte), et un message perdu vers une discussion archivée | La règle « réveiller le seul lot fautif avec l'extrait » ne peut pas s'appliquer à une discussion archivée. |

Ce qui protège toujours et ne doit pas bouger : la CI complète verte avant l'entrée, le portail, rouge puis vert par test ciblé, la relecture neuve, un fichier = un seul lot ouvert, le balayage du robot pour le tuto.

### 1.5 Parallélisme possible

- **Machines des discussions** (celle-ci : 4 cœurs, 15 Go, 54 Go de disque libres). Garde transverse sur machine neuve : **766 s (12,8 min)**, dont 10 min de tests d'après son propre compteur (« 14 classes, 548 tests, 10 min »), verte. Relancée sans changement de code : 71 s, mais Gradle a repris les résultats déjà à jour ; ce n'est pas la durée d'un rejeu après modification. Trois classes de l'appli seules, machine chaude : 96 s. Module `:project-model` entier (336 fichiers de tests), machine chaude et code déjà compilé : **366 s (6,1 min)**, vert sur l'intégration.
- **Maven Central (429)** : non mesuré ici (une seule machine). La règle « ouvrir deux par deux » reste.
- **Machines de la CI** : 18 jobs par CI. Seule, une CI ne fait attendre aucun job (médiane 0,0 min) ; à trois, médiane 6 à 7,5 min. Le plafond de jobs simultanés du compte (20, à ma connaissance) est une hypothèse, pas une mesure ; les attentes, elles, sont mesurées.
- **Fichiers partagés** : le paquet 13 touche `AppRoot.kt`, `RhythmViewModel.kt`, `RhythmScreen.kt`, `SynthScreen.kt` et `I18n.kt` (606 fichiers contre l'intégration). Huit des douze gênes passent par `AppRoot.kt` ou `RhythmViewModel.kt`, ou par des fichiers voisins : avec des lots de 4, elles se font à la file. Les textes, eux, sont déjà découpés par fichier et par langue (`project-model/src/main/resources/i18n/<langue>/<zone>.json`) : deux lots qui écrivent chacun dans leur fichier de textes ne se croisent pas.
- **BenStudio Test** : ses sources sont à part (`app/src/benTest/…/bentest/`, 9392 lignes, et `app/src/test/…/bentest/`). Aucune des douze gênes n'y touche : elle peut se préparer en même temps.

## 2. Les mesures, par gain estimé

Les gains sont des estimations pour ce qui reste à faire ; la preuve, elle, est mesurée.

### 1. Pré-vol local du paquet avant toute CI (gain estimé : 2 à 4 h)

- **Quoi.** Sur la tête fusionnée du paquet (pas sur chaque lot seulement), avant de lancer la CI : `scripts/bench/garde-transverse.sh`, puis `scripts/bench/gradle-file.sh :project-model:test` (module entier), puis les classes de l'appli tombées en CI et absentes de la garde, tenues dans un fichier (`scripts/bench/garde-classes.txt`, une classe par ligne ; aujourd'hui : `Tour5BloquantsTest`, `ThumbBarBigTextTest`, `Coquille3SeatTest`, `Tour8KeyboardBigFontTest`, `Tour6TutoPadNamesTest`, `BenchRecetteTest`). Pré-vol rouge, ou base connue rouge : pas de CI. À chaque CI rouge, toute classe rouge absente du fichier y entre dans le même réveil (à terme, écrit par `ci-rouge.sh`).
- **Preuve.** 10 des 15 premiers passages rouges tombent à l'identique en local ; 3 CI lancées sur des têtes connues rouges ; chaque rouge coûte une CI (35 à 67 min) plus un lot de correction (12 dans la journée, 65,65 $). Le pré-vol coûte 12,8 min mesurées pour la garde à froid, 6,1 min mesurées pour le module des textes, plus six classes (2 min de tests d'après le fichier des durées) : **21 à 25 min en tout** (somme de mesures séparées ; l'enchaînement complet n'a pas été chronométré d'une traite).
- **Risque.** Le pré-vol devient long, ou donne une fausse assurance (il ne joue pas les 1368 classes).
- **Garde-fou.** La CI complète reste obligatoire avant l'entrée ; le pré-vol ne remplace rien, il évite seulement de la lancer pour rien. Plafond : 30 min ; au-delà, on retire du fichier les classes vertes depuis 30 CI.

### 2. Deux lots larges et disjoints, et BenStudio Test en troisième discussion (gain estimé : 2 à 4 h)

- **Quoi.** Les douze gênes en deux lots de six sur des fichiers qui ne se croisent pas (§ 3), dans un seul paquet, une seule CI ; la préparation de BenStudio Test en parallèle (mesure 7). Fiches à liste de fichiers large (la zone entière, pas quatre fichiers).
- **Preuve.** Huit gênes sur douze sur les fichiers du cœur ; lots de 4 : 20 à 75 min chacun, donc à la file ; « bloqué hors liste » sur 15 défauts de cinq fiches étroites (§ 1.3) ; coût par défaut divisé par trois quand le lot grossit.
- **Risque.** Un lot de six qui traîne retarde tout le paquet ; mémoire de la discussion.
- **Garde-fou.** Règle existante « le paquet part sans le retardataire » ; commit à chaque défaut vert ; au-delà de 200 k, une discussion neuve reprend depuis `EN-COURS.md`.

### 3. Instables : relance automatique une fois, registre, réparation tout de suite (gain estimé : 1 à 2 h)

- **Quoi.** Quand une CI finit rouge, une seule relance des jobs rouges, tout de suite (`gh api -X POST repos/{owner}/{repo}/actions/runs/{run_id}/rerun-failed-jobs`), pendant que l'artefact se lit. Verte à la relance : le test entre dans un registre des instables (une ligne : test, CI, date) et son lot banc s'ouvre aussitôt. Un test du registre qui retombe n'est jamais un « vrai rouge » : on relance et on presse sa réparation.
- **Preuve.** 5 rouges sur 15 ; le même test trois fois le même jour (1069, 1080, 1084) alors que sa correction était écrite depuis le matin ; 1 h 54 et 8,61 $ pour la 1084 ; relances faites à la main 22 à 28 min après coup. Reste instable aujourd'hui : l'écoute en direct (`LiveSongRecorder`, CI 1087 et 1088) et le téléphone simulé (1081).
- **Risque.** Une relance qui cache une vraie faute intermittente de l'appli.
- **Garde-fou.** Une seule relance ; le registre est lu à chaque fin de tour ; deux occurrences = lot banc obligatoire avant le paquet suivant ; un test rouge deux fois de suite sur la même tête reste un rouge.

### 4. Entrée sans CI en double (gain estimé : 1 h, et des CI de paquet plus rapides)

- **Quoi.** Le message de la fusion d'entrée finit par `[skip ci]` quand la fusion ne diffère de la tête verte que par des documents : `git diff --quiet <sha vert> HEAD -- . ':!docs' ':!scripts/ci/test-durations.tsv'`.
- **Preuve.** 183 min de machines le 8 décembre sur cinq CI (§ 1.1), lancées en même temps que des CI de paquet qui ont alors mis 42 à 50 min au lieu de 36.
- **Risque.** Une différence de code passe sans CI ; l'intégration n'a plus de CI à elle.
- **Garde-fou.** La commande ci-dessus décide, pas l'œil : différence hors `docs/` = pas de `[skip ci]`. Une CI complète sur la tête de l'intégration avant toute fusion vers `main` et avant toute APK demandée ; « Nightly real use » continue de tourner.

### 5. La même discussion corrige son rouge (gain estimé : 30 à 60 min)

- **Quoi.** Une équipe ne s'archive plus à son « fini » : le chef l'archive quand la CI de son paquet est verte. Un rouge de paquet se renvoie, avec l'extrait, à la discussion qui a écrit le lot (machine chaude, contexte en tête).
- **Preuve.** Paquet 13 : quatre discussions de correction neuves à la suite en 4 h ; machine neuve 12,8 min pour la garde contre 96 s pour trois classes à chaud ; un message perdu vers une discussion archivée.
- **Risque.** Une discussion trop pleine corrige mal ; des discussions ouvertes en trop.
- **Garde-fou.** Au-delà de 200 k, discussion neuve (règle existante) ; `list_sessions(mine)` au ménage ; le plafond de trois discussions au travail compte seulement celles qui ont un lot ouvert.

### 6. `ci-attente` lance, vérifie et relance elle-même (gain estimé : 0 sans faute, 2 h par oubli évité)

- **Quoi.** Avant d'attendre : s'il n'y a aucune CI pour ce commit, la lancer (`gh api -X POST …/actions/workflows/<id>/dispatches -f ref=<branche>`) ; « absent » après 5 min = alerte, pas attente. À la fin rouge : la relance de la mesure 3. Avant d'écrire à une discussion : `get_session`, et ne rien envoyer à une discussion archivée.
- **Preuve.** 2 h d'attente d'une CI jamais lancée (journal du chef) ; `scripts/bench/ci-attente.sh` ne contient ni lancement ni relance, et attend « absent » comme « en cours » ; un lot de plus pour un message perdu.
- **Risque.** Deux CI lancées pour le même commit.
- **Garde-fou.** Le lancement ne se fait que si la liste des CI de ce commit est vide ; le groupe de concurrence du workflow est par branche.

### 7. BenStudio Test préparée pendant les réparations, contrôles pendant la dernière CI (gain estimé : 1 à 3 h)

- **Quoi.** Dès maintenant, un lot sur la seule zone `bentest` : un seul menu à l'entrée, la recette en paquets de 50 contrôles, le bouton unique « Générer le rapport », le test de version et le changelog dans le même lot (la CI 1043 était tombée sur ce test de version oublié). La liste des contrôles se remplit depuis les défauts déjà entrés ; les douze gênes s'y ajoutent à leur « fini ». Pendant la dernière CI : le robot du tuto et l'écoute en direct tournent sur deux machines. Après l'entrée : relecture des valeurs attendues, puis compilation locale depuis la tête de l'intégration.
- **Preuve.** Zone disjointe (§ 1.5) ; avec la méthode du jour ce lot ne commence qu'après la dernière entrée, puis paie sa propre CI (médiane 84 min du premier lancement au vert).
- **Risque.** Un contrôle écrit avant la fin d'une réparation attend une valeur fausse.
- **Garde-fou.** Le lot de relecture des valeurs attendues juste avant la compilation (déjà décidé dans `DECISIONS.md`) ; jamais de compilation depuis une tête intermédiaire de paquet (règle existante).

### 8. Tri « déjà fait » en dix minutes au début de chaque lot (gain estimé : 15 à 30 min)

- **Quoi.** Première étape d'un lot : le test rouge de chaque défaut, tous d'abord. Un test vert d'emblée = « déjà fait », avec le test en preuve ; on ne cherche pas plus loin.
- **Preuve.** L02 : 0 sur 4 à réparer ; DIVERS-1 : 1 sur 4 ; DIVERS-2 : au moins 2 sur 3 déjà faits ; ensemble 17 $ environ.
- **Risque.** Un test qui ne reproduit pas vraiment le défaut le déclare fait à tort.
- **Garde-fou.** La relecture neuve vérifie que le test suit la phrase d'acceptation ; « corrigé » ne se dit qu'au constat d'un testeur ou de Benjamin, comme aujourd'hui.

### 9. CI plus courte : durées à jour et « Quick checks » en parallèle (gain estimé : 10 min par CI, pour toute la suite du projet)

- **Quoi.** (a) Le job « Build, unit tests, screenshots » écrit le fichier des durées depuis les résultats de la CI (`shards.py durations`), publié en artefact ; il se commite à chaque entrée. (b) Un job « version » de quelques secondes donne le numéro de version ; « Quick checks » tourne à côté des autres au lieu de les faire attendre, et reste exigé pour le vert.
- **Preuve.** CI 1086 : 7,3 min d'attente derrière « Quick checks », 0 échec en 50 CI ; lots de tests de 14,2 à 27,3 min pour 95,4 min de tests, soit 21 min chacun une fois équilibrés ; le chemin le plus long devient sanitizers (24,1 min) : **36 → 26 min environ (estimé)**. Passer à 8 lots ne gagnerait rien (sanitizers domine) et ferait 20 jobs.
- **Risque.** Une vraie faute de « Quick checks » ne coupe plus la CI tôt : 17 jobs tournent pour rien.
- **Garde-fou.** 0 cas en 50 CI ; `python3 scripts/ci/shards.py policy` continue de vérifier les limites ; chaque job reste sous 30 min.
- **Quand.** Pas avant BenStudio Test : c'est un lot sur la CI qui paie sa propre CI. Il sert « toute la suite du projet ».

Écarté après mesure : **mettre les CI en série** (144 min contre 67 pour quatre CI) ; **plus de discussions** (la limite est dans les fichiers partagés, pas dans le nombre de mains) ; **alléger la CI de paquet** (elle reste la seule vérification complète).

## 3. Plan d'ordre

### Les deux lots de gênes

| Lot | Gênes | Fichiers (zone entière) |
|---|---|---|
| A, « cœur » (6) | CMA-85, SONS-77, LP-60, DIALOG-80, SONS-21, CMA-39 | `ui/AppRoot.kt`, `rhythm/RhythmViewModel.kt`, `padlive/*`, `Live.kt`, `acid/*`, `WizardAcid.kt`, `NewTracks.kt`, `record/RecordBar.kt`, `StarterWizard.kt` (project-model), un fichier de textes à lui |
| B, « synthé, mixage, tuto » (6) | CMA-89, CMA-92, SONS-29, DIALOG-94, SONS-84, CMA-10 | `synth/*`, console, `MixerScreen`, `AudioTracksScreen`, `ui/TempoSheet.kt`, `tuto/TutoPanel.kt`, `rhythm/RhythmScreen.kt`, `remix/CutScreen.kt`, `i18n/*/tuto_*.json`, un fichier de textes à lui |
| C, BenStudio Test | menu unique, paquets de 50, bouton de rapport, test de version, changelog | `app/src/benTest/…/bentest/*`, `app/src/test/…/bentest/*`, `changelog.txt` |

Deux points à trancher par le chef en écrivant les fiches (cinq minutes de lecture) : CMA-39 a besoin de `RhythmViewModel.kt` (lot A) et peut-être de `SynthScreen.kt` (lot B) : si oui, il passe en B après le « fini » de A, sans retenir le paquet ; le lot B contient deux gênes du tuto, donc il n'entre qu'après le balayage du robot.

### Ordre

1. **Maintenant.** CI 1091 du paquet 13 : verte → entrée avec `[skip ci]` ; rouge sur un instable → une relance des jobs rouges ; rouge sur un test → la discussion P13-R4 corrige, pré-vol local, nouvelle CI.
2. **En même temps.** Ouvrir C (zone à part, part de l'intégration). Préparer les fiches A et B.
3. **Dès que la tête du paquet 13 passe le pré-vol local** (sans attendre sa CI, règle existante « les lots suivants s'ouvrent avant sa CI ») : ouvrir A et B sur cette tête. Première étape de chaque lot : le tri « déjà fait ».
4. **Aux « fini » de A, B et C** : un seul paquet (trois lots), fusion, pré-vol local sur la tête fusionnée, balayage du robot pour le tuto, puis **une** CI. Pendant la CI : écoute en direct et robot du tuto sur deux machines.
5. **CI verte** : entrée par le portail avec `[skip ci]`, relecture des valeurs attendues de BenStudio Test, une CI complète sur la tête de l'intégration (elle sert aussi de garde-fou à la mesure 4), compilation locale, envoi à Benjamin.
6. **Ensuite** : le lot « vitesse » sur le banc et la CI (mesures 1, 3, 6 et 9 dans les scripts), pour la suite du projet.

### Durée estimée (hors sièges IA et hors compilation locale, non mesurés)

| Étape | Avant (méthode du jour) | Après |
|---|---|---|
| Fin du paquet 13 | 35 min à 2 h (une à trois CI) | 35 min à 1 h (relance automatique, même discussion) |
| Douze gênes : lots | 1 h 30 à 2 h 30 (trois lots de 4, deux à la file sur le cœur ; 20 à 75 min par lot) | 1 h à 1 h 50 (deux lots de 6 côte à côte ; 5 à 19 min par défaut), moins le tri « déjà fait » |
| Douze gênes : du premier lancement de CI au vert | 1 h 24 à 5 h (médiane et pire cas du 8 décembre ; 35 % de vert d'emblée) | 55 min à 1 h 30 (pré-vol 20 à 25 min, une CI de 36 min, une relance d'instable en marge) |
| BenStudio Test : lot, puis sa CI | 2 h 30 à 4 h, après tout le reste | 0 de plus (en parallèle, même paquet, même CI), puis 35 à 45 min pour la CI de l'intégration |
| **Total** | **6 à 12 h** | **3 h à 4 h 30** |

Ces totaux sont des estimations : les bornes viennent des durées mesurées le 8 décembre (§ 1), pas d'un essai de la nouvelle méthode. Le premier paquet joué ainsi donnera la vraie mesure ; s'il met plus de 2 h entre sa première CI et son vert, la mesure 1 n'a pas tenu et il faut relire son pré-vol.

## 4. Règles de `CLAUDE.md` à changer

Chaque ligne est prête à coller ; entre parenthèses, la ligne qu'elle remplace ou complète.

1. (Chef d'orchestre, « Entrée d'un lot », à ajouter après la garde transverse.) `Pré-vol de paquet (2026-12-08, docs/audits/ultra/ACCELERER.md) : avant de lancer la CI d'un paquet, sur sa tête fusionnée : scripts/bench/garde-transverse.sh, puis :project-model:test en entier, puis les classes de scripts/bench/garde-classes.txt ; pré-vol rouge ou base connue rouge = pas de CI ; toute classe rouge en CI absente de ce fichier y entre dans le même réveil.`
2. (Chef d'orchestre, « Paquet », après « Rouge : lire l'artefact… ».) `Rouge de CI : une seule relance des jobs rouges tout de suite (gh api -X POST …/actions/runs/<id>/rerun-failed-jobs), l'artefact se lit pendant ce temps ; verte à la relance = test instable, une ligne dans docs/audits/ultra/INSTABLES.md et son lot banc s'ouvre aussitôt ; un test de ce registre qui retombe se relance, il ne devient jamais un « vrai rouge ».`
3. (Chef d'orchestre, « Paquet », à la suite de « Verte : entrée par le portail… ».) `Le message de la fusion d'entrée finit par [skip ci] quand git diff --quiet <sha vert> HEAD -- . ':!docs' ':!scripts/ci/test-durations.tsv' ne trouve rien ; une CI complète sur la tête de l'intégration avant toute fusion vers main et avant toute APK ou BenStudio Test.`
4. (Chef d'orchestre, « Équipe », remplace « s'archive seule ».) `ne s'archive pas : le chef l'archive quand la CI de son paquet est verte ; un rouge de paquet revient, avec l'extrait, à la discussion qui a écrit le lot (au-delà de 200 k : une discussion neuve).`
5. (Chef d'orchestre, « Mémoire », remplace « Lot de correction, mesure, analyse, téléchargement : une discussion neuve ».) `Mesure, analyse, téléchargement : une discussion neuve, jamais le chef ni son sous-agent ; un lot de correction revient à la discussion du lot fautif tant qu'elle est sous 200 k.`
6. (Chef d'orchestre, remplace « lots pleins (8 à 15 défauts d'une zone, pas de discussion pour moins de 6) ».) `lots pleins (6 à 15 défauts d'une zone, fiche à la zone entière) ; en fin de liste (moins de 15 défauts ouverts), un lot de 4 peut s'ouvrir sur une zone libre.`
7. (Chef d'orchestre, « Réveils », à ajouter.) `Avant d'attendre une CI : vérifier qu'elle existe pour ce commit, sinon la lancer ; « absent » après 5 min = alerte. Avant d'écrire à une discussion : get_session, jamais de message à une discussion archivée.`
8. (Chef d'orchestre, « Fiche », à ajouter.) `Première étape de tout lot : le test rouge de chaque défaut ; un test vert d'emblée = « déjà fait », avec le test en preuve.`
9. (Rôles, ligne « Versions BenStudio Test », à compléter.) `BenStudio Test se prépare pendant les réparations, dans un lot sur la seule zone bentest ; relecture des valeurs attendues après la dernière entrée, puis compilation depuis la tête de l'intégration à la CI verte.`
10. (Vérifier avant de livrer, « CI rapide », à ajouter quand le lot « vitesse » sera entré.) `Le fichier des durées de tests se régénère depuis chaque CI verte (shards.py durations) et se commite à l'entrée ; « Quick checks » tourne à côté des autres jobs, plus devant.`

## 5. Ce qui n'est pas vert, ce qui n'a pas été mesuré

- Paquet 13 : CI 1089 rouge, CI 1091 en cours à la fin de cette analyse.
- CI 1087 de l'intégration : rouge sur l'écoute en direct, jamais relancée (la 1090, sur la tête suivante, est verte).
- Écoute en direct (`LiveSongRecorder`) et téléphone simulé : instables, sans lot de réparation ouvert à ma connaissance.
- Non mesuré : la durée de la compilation locale de BenStudio Test, celle des sièges IA, du robot du tuto et de l'écoute en direct ; l'effet réel de Maven 429 à trois machines ; le plafond de jobs simultanés du compte ; le pré-vol complet d'une traite (ses deux gros morceaux le sont : garde 12,8 min à froid, module des textes 6,1 min) ; la garde rejouée après un vrai changement de code sur machine chaude.
- Les gains du § 2 et les durées du § 3 sont des estimations. Les seules certitudes sont les mesures du § 1.

## 6. Refaire les mesures

- Liste des CI : `gh api "repos/{owner}/{repo}/actions/runs?per_page=100&page=1"` (numéro, événement, branche, sha, conclusion, heures, nombre de passages).
- Jobs d'une CI et de son premier passage : `gh api "repos/{owner}/{repo}/actions/runs/<id>/jobs?per_page=100"` et `…/runs/<id>/attempts/1/jobs?per_page=100` (nom, conclusion, `started_at`, `completed_at`).
- Classes connues du découpage : `grep -vc '^#' scripts/ci/test-durations.tsv` ; classes jouées : journal du job « Build, unit tests, screenshots » de la CI 1086 (« 1368 classes »).
- CI en double : `git diff --stat <tête verte du paquet> <fusion d'entrée>` (par exemple `465ce86a 4564b2eb`).
- Garde à froid et à chaud : `time scripts/bench/garde-transverse.sh` sur une machine neuve, puis une seconde fois.
- Test hors de l'appli : `scripts/bench/gradle-file.sh :app:testDebugUnitTest --tests '*.F58HindiSimpleTest'` (« No tests found »).
- Rouge de la CI 1089 en local : sur `e3c7f7bd`, `./gradlew :project-model:test --tests '*.F58HindiSimpleTest'` (rouge en 98 s).
- Module des textes en entier : `time scripts/bench/gradle-file.sh :project-model:test` (366 s).
- Coûts et durées des lots : `docs/audits/ultra/EN-COURS.md`, entrées du 5 au 8 décembre ; erreurs : `docs/audits/ultra/ERREURS-PASSEES.md`, lignes du 2026-12-08.
