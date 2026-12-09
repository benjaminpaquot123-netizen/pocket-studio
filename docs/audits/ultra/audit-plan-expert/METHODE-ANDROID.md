# Déboguer au mieux une appli comme celle-ci sur Android (mission 2)

Date : 2026-12-09. Branche : `eq/audit-plan-expert`. Lecture seule.
Le cas : un studio de musique mobile, moteur C++ temps réel et interface Compose, **un seul testeur humain qui ne code pas**, une IA qui code et teste sur Linux **sans téléphone**. Téléphone de test : Android 17.

## 1. Le principe

Trois faits commandent tout le reste.

1. **L'IA est aveugle au téléphone.** Elle ne voit que ce que le téléphone rapporte. Chaque passage de Benjamin doit donc rapporter le plus de preuves possible, lisibles par une machine, sans geste de plus pour lui.
2. **Le temps de Benjamin est la ressource la plus chère.** Une version de test ratée coûte une demi-journée. Tout ce qui peut se décider sur Linux doit s'y décider, et ce qu'il trouve à l'oreille doit pouvoir se rejouer sur Linux.
3. **Le son temps réel ne se juge pas à la moyenne.** Un bloc en retard sur vingt mille s'entend. Il faut des répartitions, des durées longues, et un outil de mesure vérifié avant de s'en servir.

De là, quatre questions à se poser devant chaque pratique : donne-t-elle des yeux sur le téléphone ? rend-elle un défaut rejouable ? déplace-t-elle une décision vers Linux ? vérifie-t-elle la mesure ?

## 2. Ce que le projet fait déjà, et bien

| Pratique | Où | Jugement |
|---|---|---|
| Cœur du moteur sans Android, testé sur Linux | `engine/host-tests/`, `scripts/host-tests.sh` | Excellent. C'est la base de tout le reste. |
| Rejeu des commandes de l'appli par blocs de 96 échantillons, alertes silence, fondu, saut, allocation dans le callback | `engine/bench/ps_live.cpp`, `scripts/live-bench.sh` | Excellent, et rare. Donne déjà moyenne, 99e et 99,9e centile du coût sur Linux. |
| Tests sous AddressSanitizer et UndefinedBehaviorSanitizer ; fils du moteur sous ThreadSanitizer | `ci.yml`, `scripts/host-tests-tsan.sh` | Bon. Il manque le contrôle « temps réel » (pratique 5). |
| Plantages du moteur et blocages relus au lancement suivant | `CrashReporter.kt`, `Robot.kt`, `Reprise.kt` (`ApplicationExitInfo`) | Bon : Benjamin n'a rien à recopier. Petit complément en pratique 6. |
| Coût mesuré contre un noyau de référence, pas contre l'horloge | `engine/host-tests/cost_ratio.h` | Bonne idée, à finir (K3). |
| Robot dans l'appli, rapport unique, feux | `app/src/benTest/…` | Bon principe, outil encore peu fiable (57 % de non mesurés en v26). |
| Mesures sur le téléphone : coupures, charge, latence aller-retour, images lentes, chaleur | `AudioHost`, `RoundTripMeter`, `Robot.kt` | Les briques existent. Elles ne sont pas réunies dans chaque rapport, ni vérifiées. |
| Version de test optimisée comme la vraie | `app/build.gradle.kts` | Bon : les chiffres valent pour l'appli. |
| CI en lots parallèles, registre des tests instables, captures d'écran comparées | `scripts/ci/shards.py`, `INSTABLES.md`, Roborazzi | Bon. |
| Téléphone simulé en CI | `ci.yml`, job de fumée | Bon pour « ça démarre ». Ne dit rien du son. |
| Testeurs IA (sièges) | `docs/audits/` | Utile pour l'interface. **Zéro défaut de son trouvé** en trois semaines (`audit-ia-gsm`). Ne pas leur demander ça. |

Ce qui manque tient en une phrase : **le téléphone ne raconte pas assez, et ce qu'il raconte n'est pas rejouable.**

## 3. Les pratiques qui rapportent le plus, par ordre de gain

### 1. Un rapport de son complet à chaque passage (les « sondes »)

- **Quoi.** Chaque rapport BenStudio Test porte, pour chaque lecture : la répartition des blocs (6 cases), le temps de calcul à côté du temps d'horloge, la taille des appels, l'état du flux au début et à la fin (exclusif ou partagé, chemin direct, tampon, fréquence, sortie), l'état du téléphone (chaleur, batterie, économie d'énergie). Plus une passe à vide qui donne le plancher du téléphone.
- **Pourquoi en premier.** C'est ce qui manque pour lire V26-10. Sans cela, on répare au jugé. Avec, un seul passage range le défaut dans la bonne case (moteur lourd, écran, cœur lent, flux mal ouvert).
- **Outil.** Aucun à ajouter : Oboe (Apache 2.0, déjà dans le projet) donne tout l'état du flux ; `CLOCK_THREAD_CPUTIME_ID` est dans Linux ; `PowerManager` donne la chaleur.
- **Par rapport à l'existant.** Aujourd'hui : un maximum par fenêtre (`CallbackLoad.h`) et trois seuils différents dans `Feux.kt`.
- **Coût.** 2 à 3 h. Détail dans `AUDIT-PLAN.md` § 2.3.

### 2. Une trace système prise par l'appli elle-même, lue sur Linux

- **Quoi.** Pendant la passe longue de « Moteur seul », l'appli demande à Android une trace de 30 à 60 s et la joint au rapport. Sur Linux, l'IA l'interroge en SQL : sur quel cœur tournait le fil audio, à quelle fréquence, combien de temps il a attendu son tour, qui l'a dérangé (l'écran, le ramasse-miettes, la compilation de fond).
- **Pourquoi.** C'est la seule façon de **voir** le téléphone sans l'avoir. Elle remplace des jours d'hypothèses. Cœur par cœur et gigue du réveil en sortent sans une ligne de sonde.
- **Outil.** Perfetto et son `trace_processor` (Apache 2.0). Côté téléphone : `ProfilingManager` (Android 15 et plus, donc bon pour Android 17). Android limite le nombre de demandes par heure et filtre la trace à l'appli : **à vérifier dans la documentation à la mise en place**. Solution de repli sans code : la tuile « Traçage système » des options pour les développeurs (quatre gestes de Benjamin, trace complète).
- **En plus, presque gratuit.** Des marques dans la trace depuis l'interface (`androidx.tracing`, Apache 2.0) : « lecture lancée », « écran Structure ouvert ». Jamais depuis le callback audio.
- **Par rapport à l'existant.** Rien de tel aujourd'hui (aucune trace dans le moteur ni l'appli).
- **Coût.** 3 à 4 h pour la demande et le fichier joint, 1 à 2 h pour trois requêtes prêtes (`scripts/`). À faire pour v28, pas v27.

### 3. Une boîte noire rejouable

- **Quoi.** En version de test, l'appli garde en continu les 2 à 5 dernières minutes de commandes envoyées au moteur, avec leur heure, au format que `ps_live` lit déjà. Un bouton « J'ai entendu un défaut » l'écrit dans le rapport. Sur Linux, le fichier se rejoue à l'identique.
- **Pourquoi.** Tous les défauts de son des trois semaines ont été trouvés par l'oreille de Benjamin. Aujourd'hui son constat est une phrase ; demain c'est un fichier que l'IA rejoue cent fois, avec les alertes de `ps_live` et les sanitizers. Fin du « je n'arrive pas à reproduire ».
- **Outil.** Celui du projet : le format `.pslive` et `LiveSongRecorder` (aujourd'hui un test, à porter dans la version bentest). Rien à installer.
- **Garde-fous.** L'enregistrement se fait côté interface, là où les commandes partent (jamais dans le callback). Le fichier vient d'un projet de Benjamin : **jamais dans git**, envoyé par la conversation seulement. Limite : un son de pack absent sur Linux se rejoue avec le kit de base.
- **Par rapport à l'existant.** `ps_live` rejoue des morceaux fabriqués par les tests, pas ce que Benjamin a joué.
- **Coût.** 4 à 6 h.

### 4. Étalonner le téléphone avec un outil de référence

- **Quoi.** Une fois, Benjamin lance sur son téléphone l'appli de test d'Oboe : test de trous (2 min) et test de latence aller-retour (1 min). On note le plancher du téléphone, mesuré par un outil qui n'est pas le nôtre.
- **Pourquoi.** Règle du projet : « un verdict "c'est le banc" se prouve par un test sans banc ». Si l'outil de référence lit 0 trou au même tampon et que nous en lisons, la faute est chez nous. S'il en lit aussi, c'est le téléphone, et on cesse de chercher. Même chose pour la latence, arrêtée faute de données.
- **Outil.** OboeTester (Apache 2.0, dans le dépôt d'Oboe, disponible sur Google Play).
- **Par rapport à l'existant.** Nos sondes n'ont jamais été comparées à une référence.
- **Coût.** 10 min de Benjamin, une fois ; 0 h de code.

### 5. Faire respecter la règle du thread audio par la machine

- **Quoi.** Un contrôle de plus sur les tests Linux du moteur, RealtimeSanitizer : le compilateur signale toute allocation, tout verrou et tout appel bloquant dans une fonction marquée « temps réel ».
- **Pourquoi.** La règle « ni allocation ni verrou dans le callback » est aujourd'hui tenue par la relecture et par l'alerte ALLOC de `ps_live` (allocations seulement). Un verrou ou un appel système caché dans une bibliothèque passe. Ce sont des défauts qui ne craquent qu'une fois par heure sur le téléphone : introuvables par Benjamin, immédiats pour l'outil.
- **Outil.** LLVM (Apache 2.0 avec exception LLVM) : `-fsanitize=realtime`, à partir de Clang 20. **Version de Clang de la CI à vérifier.**
- **Par rapport à l'existant.** ASan, UBSan et ThreadSanitizer tournent déjà en CI. ThreadSanitizer ne couvre que `thread_tests` : y ajouter un rejeu `ps_live` d'un morceau, avec le fil qui poste les commandes, serait un petit plus (1 h).
- **Coût.** 2 à 4 h (installer Clang 20, marquer `Engine::process`, un job sous 30 min).

### 6. Mémoire : le seul plantage que le téléphone ne raconte pas encore

- **Quoi.** Le rapport lit déjà les plantages du moteur et les blocages (`CrashReporter.kt`). À compléter par deux choses : l'arrêt « tué par manque de mémoire » dit en clair dans le rapport du robot, et un détecteur de fuites dans la version de test, son résumé joint au rapport.
- **Pourquoi.** Un studio de musique charge beaucoup de sons ; une fuite ne se voit qu'après vingt minutes d'usage, exactement la durée du robot.
- **Outil.** `ApplicationExitInfo` (API d'Android, déjà utilisée) ; LeakCanary (Apache 2.0), version de test seulement.
- **Par rapport à l'existant.** Aucun détecteur de fuites vu dans `app/build.gradle.kts`. La lecture « manque de mémoire » est à vérifier dans `Reprise.kt` avant d'ouvrir quoi que ce soit.
- **Coût.** 1 à 2 h. Gain modeste : à faire seulement si un rapport montre une appli tuée sans raison.

### 7. Un coût de calcul sans horloge, exact au chiffre près

- **Quoi.** Compter les instructions exécutées par le moteur sur les trois morceaux figés. Même programme, mêmes commandes : même nombre, à chaque fois, sur toute machine.
- **Pourquoi.** Les tests de budget à l'horloge sont la moitié du registre des instables (`master_cpu_budget`, `moteur_v21_loadburst`, `charge_silent_strips_stay_in_budget`). Un compte d'instructions ne tremble pas : une hausse de 3 % est une vraie hausse.
- **Outil.** Valgrind, outil Callgrind (GPL 2.0 ou ultérieure, usage en test seulement, rien n'est distribué).
- **Par rapport à l'existant.** `cost_ratio.h` réduit le bruit sans l'annuler. À garder pour les tests courants ; Callgrind pour le chiffre de référence des trois morceaux. Si K3 est déjà vert vingt fois de suite, cette pratique peut attendre.
- **Coût.** 2 à 3 h. Lent (30 à 50 fois), donc seulement trois morceaux courts, dans un job à part.

### 8. Savoir ce que l'écran redessine pendant la lecture

- **Quoi.** Le compilateur Compose écrit, à la compilation sur Linux, la liste des éléments d'écran qu'il ne sait pas éviter de redessiner. Plus un compteur de redessins sur Structure pendant 40 s de lecture, dans le rapport du robot.
- **Pourquoi.** V26-10 tombe sur Structure, avec 49 % d'images lentes relevées plus tôt. Si l'écran redessine toute la grille à chaque pas, il prend le processeur au son. Cela se trouve sans téléphone.
- **Outil.** Rapports du compilateur Compose (Apache 2.0, option de compilation). Le robot lit déjà les images lentes (`FrameMetrics`).
- **Par rapport à l'existant.** Les images lentes sont comptées, pas expliquées.
- **Coût.** 1 h pour activer et lire ; la réparation dépend de ce qu'on trouve.

### 9. Le pont téléphone-Linux

- **Quoi.** Pour les trois morceaux figés, le téléphone et Linux doivent donner la même crête et le même niveau, à 0,5 dB près.
- **Pourquoi.** C'est ce qui autorise à corriger sur Linux un défaut entendu sur le téléphone. Si le pont casse, le téléphone ne joue pas ce qu'on croit (fréquence, conversion, réglage de sortie) et tout le banc Linux mesure autre chose.
- **Outil.** Celui du projet (`ps_live`, « Moteur seul »). Vérification unique des mesures de niveau : libebur128 (MIT).
- **Coût.** 1 h, dans le lot « Moteur seul ».

## 4. Ce qu'il vaut mieux ne pas faire

| Idée | Pourquoi non |
|---|---|
| Juger le son sur le téléphone simulé | Son horloge audio n'a rien de réel : aucun chiffre de trou ou de latence n'y vaut. Le garder pour « ça démarre ». |
| Plus de testeurs IA pour le son | Zéro défaut de son trouvé en trois semaines, 25 à 35 h perdues. |
| Louer des téléphones en ligne | Payant, pas open source, et un seul téléphone compte : celui de Benjamin. |
| Mesures de performance d'interface par câble (Macrobenchmark, simpleperf) | Bons outils (Apache 2.0), mais ils demandent un câble et quelqu'un pour le tenir. La trace de la pratique 2 donne 80 % de la réponse sans câble. |
| Ajouter des seuils à l'horloge en CI | C'est la source des tests instables. Rapport à une référence ou compte d'instructions seulement. |
| Automatiser ce que Benjamin fait en trois minutes | Sa consigne : « sans trop perdre de temps si c'est juste pour automatiser ». |

## 5. Ordre de mise en place proposé

| Quand | Pratiques | Coût |
|---|---|---|
| Paquet 1 (avant v27) | 1 (sondes), 9 (pont), 4 (étalonnage, 10 min de Benjamin avec v27) | 3 à 4 h |
| Avant v28 | 2 (trace), 8 (redessins) | 5 à 7 h |
| Après la clôture | 3 (boîte noire), 5 (contrôle temps réel), 7 (instructions), 6 (mémoire, si besoin) | 9 à 15 h |

La boîte noire est troisième en gain mais vient après la clôture : la liste est gelée, et elle sert surtout à ce que Benjamin trouvera ensuite en jouant librement. Si v28 laisse un défaut de son entendu et non reproduit, elle passe devant tout le reste.

## 6. Limites

- Licences données de mémoire d'expert, sans relecture en ligne pendant cet audit : Perfetto, Oboe, OboeTester, `androidx.tracing`, LeakCanary, le compilateur Compose sont en Apache 2.0 ; LLVM en Apache 2.0 avec exception ; Valgrind en GPL 2.0 ou ultérieure ; libebur128 en MIT. À revérifier, avec la dernière version, au moment d'écrire `THIRD_PARTY.md` (règle d'or).
- `ProfilingManager` : limites de fréquence et filtrage de la trace à vérifier avant d'ouvrir le lot.
- RealtimeSanitizer : demande Clang 20 ; la version de la CI n'a pas été regardée.
