# Contre-audit de l'audit expert du plan de débogage

Date : 2026-12-09. Rôle : contre-auditeur, lecture seule (aucun code touché, rien compilé, aucun test lancé, aucun téléphone).
Objet : l'audit expert `origin/eq/audit-plan-expert` (bbf8ac90 : `AUDIT-PLAN.md`, `METHODE-ANDROID.md`, `POUR-BENJAMIN.md`), qui audite le plan `origin/eq/plan-debogage` (40a054a4), et les décisions qui en sortent (`docs/DECISIONS.md`, ligne du 2026-12-09 20 h 51).
Code lu : la tête de l'intégration (df1999db). Faits d'outils (licences, versions, notices) : relus en ligne ce jour, sur les pages officielles ; ce qui n'a pas pu l'être est écrit « non vérifié ».
Verdicts : **confirmé**, **faux**, **exagéré**, **incomplet**. « Lecture d'expert » = un avis de métier, sans preuve dans le code.

## 0. Verdict global

- **L'audit est bon dans sa direction.** Presque toutes ses citations de code sont exactes (27 points confirmés sur 40 contrôlés). Ses trois idées fortes tiennent : juger le son sur les coupures comptées et non sur le « pire bloc », vérifier la sonde avant de la croire, poser les sondes avant la version 27.
- **Il contient treize erreurs de détail** : douze lignes du § 1 marquées faux, exagéré ou incomplet, plus la citation mal rangée de la ligne 1 (une quarantième ligne reste « non vérifiée »). Aucune ne renverse une décision du 20 h 51.
- **Quatre décisions sont à reformuler, deux à rendre conditionnelles, quatre éléments à retirer** (§ 6). Le plus important : deux des quatre nouveaux critères d'arrêt ne tiennent pas tels qu'ils sont écrits (« tampon final = tampon de départ » ne prouve rien ; « 99e centile ≤ 50 % » n'est pas mesurable aujourd'hui sur le téléphone).
- **Un point d'ordre presse** : sortir « ≤ 70 % » du critère ne change rien tant que le code du robot continue à mettre au rouge tout geste à 70 % (§ 3, point 1). C'est à régler dans le lot R2, ouvert en ce moment.

## 1. Les affirmations de l'audit, une par une

### A. Sondes, seuils, chiffres de la version 26

| # | Affirmation (lieu dans l'audit) | Verdict | Preuve |
|---|---|---|---|
| 1 | `Feux.kt` écrit que le pire bloc ne suit pas ce qu'on entend (§ 0, ligne 11 ; repris par la décision) | **Confirmé, avec une citation mal rangée** | `app/src/benTest/java/com/pocketstudio/bentest/Feux.kt:56` : « the phone's run read 100-130 % blocks with no dropout heard » : c'est bien le pire bloc. La seconde citation (« 2.3 blocks on nearly every song, even at low load ») est à `Feux.kt:64` et parle de **l'écart entre deux appels**, pas du pire bloc. Le fond reste juste : les deux grandeurs sont notées comme sourdes à l'oreille. |
| 2 | Les seuils de `Feux.kt` sont des valeurs de départ | **Confirmé** | `Feux.kt:16` : « starting values, set again after the first full run ». |
| 3 | « Trois seuils existent pour la même grandeur : 50/80, 70/150, 70 rouge » (§ 3, ligne 95) | **Incomplet** | Il y en a quatre en code vivant, et un mort. `Feux.pireBloc` (50/80, `Feux.kt:24`) n'est appelé par aucun code d'appli, seulement par `app/src/test/java/com/pocketstudio/bentest/ToutTesterTest.kt:83` : code mort. Vivants : 70 % orange et 150 % rouge (`Feux.blocVrai`, `Feux.kt:57` ; `Feux.depasses`, `Feux.kt:89`), 100 % rouge pour T10-CPU (`ScenariosTour10.kt:355`), et surtout **orange promu en rouge** pour tout geste délégué (`ScenariosTour10.kt:298`). C'est cette promotion qui a fait tomber les 15 recettes à 77-98 %, pas un seuil du plan. |
| 4 | La sonde du téléphone lit l'horloge murale (§ 2.2) | **Confirmé** | `engine/src/main/cpp/core/Engine.cpp:1692` et `:1807-1808` (`steady_clock`, puis `load_.add`). |
| 5 | « Un bloc de 2 ms », « sur 40 s il y a 20 000 blocs » (§ 2.2) | **Faux pour le téléphone (facteur 2)** | V26-10 écrit 3,8 blocs = 15,3 ms et « tampon de 8 ms » pour 2 blocs (`AudioHost.h:226`, `tunedBursts_ = 2`) : le bloc du téléphone vaut environ 4 ms (192 échantillons). 40 s = 10 000 blocs. 2 ms est le bloc par défaut du banc Linux `ps_live` (96 échantillons). Sans effet sur le raisonnement, mais tous les comptes de blocs de l'audit sont à diviser par deux. |
| 6 | Chiffres V26-10 : pire bloc 77 à 98 %, écart jusqu'à 15,3 ms pour un tampon de 8 ms, 2 coupures sur CMA-99, 0 ailleurs | **Confirmé, chemin à corriger** | `origin/eq/tri-v26:docs/audits/ultra/tri-v26/BASE.md:51`. Ce dossier **n'existe pas sur l'intégration** : il n'est lisible que sur la branche `eq/tri-v26`. « 57 % de non mesurés » : `BASE.md:7` (61 sur 107). |
| 7 | « Écart 15,3 ms, tampon 8 ms, 0 coupure : les trois ne peuvent pas être vrais ensemble » (§ 0 ligne 12, § 2.2) | **Exagéré** | Ils peuvent l'être : l'écart se mesure de début d'appel à début d'appel (`core/CallbackLoad.h`), donc des appels livrés par paquets donnent un grand écart sans trou ; la capacité réelle du tampon dépasse sa taille réglée (`bufferCapacity` et `bufferSize` sont deux champs de `StreamInfo`, `NativeEngine.kt:1280`) ; le compteur peut aussi sous-compter. L'audit le reconnaît lui-même au § 8 (« une hypothèse forte, pas un constat »). La conclusion reste bonne : vérifier la sonde d'abord. |
| 8 | « `ps_live` donne déjà moyenne, 99e et 99,9e centile ; le téléphone, non » | **Confirmé, avec un oubli** | `engine/bench/ps_live.cpp:748` ; `CallbackLoad.h` (63 lignes) n'a ni histogramme ni centile. Oubli : `ps_live` mesure le **temps de calcul du fil** (`ps_live.cpp:144`, `CLOCK_THREAD_CPUTIME_ID`), le téléphone le **temps écoulé**. Ce ne sont pas les mêmes grandeurs : un seuil pris sur l'un ne se reporte pas sur l'autre. Et l'en-tête du banc dit de sa ligne de charge : « Never a flag: one run on a shared machine is noisy » (`ps_live.cpp:35`). |
| 9 | Le juge des trous est le compteur d'Android « après la mise en route, déjà fait par `countableXruns` » (§ 2.2, ligne 58) | **Faux sur « déjà fait »** | `countableXruns` (`engine/src/main/cpp/android/AudioHost.h:59`, garde de 500 ms `:24`) ne sert qu'au réglage automatique du tampon. Le compte que juge le robot (`Ecoute.bilan(reads, first.xruns)`, dans `ToutTester.kt`) est la différence brute du compteur du flux (`AudioHost.cpp:157`, `:592`). Si le flux se rouvre pendant la passe, les coupures de démarrage y entrent. |
| 10 | « Tampon final égal au tampon de départ » comme critère (§ 2.3, ligne 72) | **Incomplet (critère trop mou)** | `engine/src/main/cpp/core/OutputTuning.h:18` : le tampon ne grossit que sur une coupure comptée ; `:25` et `:30` : il rend un bloc après 10 s calmes. Une coupure à la 2e minute laisse donc « final = départ ». Et `Ecoute.kt:167` ne garde que le dernier tampon lu. Voir § 2. |
| 11 | La version de test est optimisée comme la vraie (§ 2.1) | **Confirmé** | `app/build.gradle.kts:33`. |
| 12 | La mesure de latence a déjà fait grossir le tampon de 2 à 5 blocs | **Confirmé (déjà traité)** | `AudioHost.cpp:603`. |
| 13 | « Des milliers de commandes d'un coup », `commandsUntil` (§ 4.1) | **Confirmé** | `AudioHost.cpp:298` ; `Engine.cpp:1685` et `:1712`. |
| 14 | L'aide à la performance est activée ; « vérifier qu'elle reçoit bien la durée visée » | **Confirmé ; la réparation est sans doute une simple vérification** | `AudioHost.cpp:114` (`setPerformanceHintEnabled(true)`). Lecture d'expert : une fois cette aide activée, la bibliothèque chronomètre probablement chaque appel elle-même et le rapporte au système. **Non vérifié sur la 1.11.0.** |
| 15 | Aucune affinité de cœur ni trace système dans le moteur ou l'appli | **Confirmé** | Recherche par mots (`sched_setaffinity`, `ATrace_`, `androidx.tracing`, `Trace.beginSection`, `ProfilingManager`) : rien. |
| 16 | Le robot lit déjà la chaleur et l'économie d'énergie | **Confirmé** | `Robot.kt:734` (`economieEnergie()`), `:772` (`chaleur()`). |
| 17 | `lufsMax` est le niveau court le plus fort | **Confirmé** | `Ecoute.kt:62`. |
| 18 | « La latence de 92,8 ms de v21 venait d'une sortie partagée » | **Confirmé** | `docs/RETOURS.md:298`. |
| 19 | « Une fois sur sept », « 24 min excluent une coupure toutes les 8 min » | **Confirmé** | Calcul refait : e⁻² = 0,135 ; e⁻³ = 0,05, soit 95 % de confiance. |
| 20 | Le plan ne prévoyait les sondes « qu'au lot son, après v27 » (§ 0, ligne 13) | **Faux dans la lettre, juste dans la conclusion** | Le plan ne prévoit aucune sonde neuve sur le téléphone (`PLAN.md`, étape 3 et § 4). Raison de plus de les poser avant v27. |

### B. Le lot « sondes »

| # | Affirmation | Verdict | Preuve |
|---|---|---|---|
| 21 | Fichiers : `CallbackLoad.h`, deux lignes d'`Engine.cpp`, `AudioHost`, le pont JNI | **Confirmé, liste incomplète** | Tous existent. Mais la chaîne jusqu'au rapport passe aussi par `JniBridge.cpp:1024-1029` (tableau de 6 nombres, à lecteur unique), `NativeEngine.kt`, `EngineHealth.kt` (fenêtre de 250 ms, `:55`), `Robot.kt` (`lire()`), `Ecoute.kt` (`Lu`, `Bilan`, texte), `ToutTester.kt` (`ecouter`), `Feux.kt`, plus un test hôte et les tests du robot. |
| 22 | Le lot tient en « 2 à 3 h » | **Exagéré (optimiste)** | Compter **4 à 6 h** avec la méthode du projet (rouge puis vert, self-test, garde transverse, relecture). Bonne nouvelle oubliée par l'audit : l'état du flux arrive déjà côté Kotlin (`StreamInfo`, `NativeEngine.kt:1280` : fréquence, bloc, tampon, capacité, exclusif, MMAP, coupures, réouvertures) et l'état du téléphone aussi (ligne 16). Il ne manque que leurs lignes dans le rapport. La part native se réduit à la répartition des blocs, au temps de calcul du fil et au plus petit et plus grand nombre d'échantillons demandés. |
| 23 | Temps de calcul du fil : « environ 1 µs : seulement en version bentest, ou un bloc sur 16 » | **Incomplet** | Ordre de grandeur plausible (lecture d'expert ; l'audit le dit lui-même estimé, § 8). Deux lectures par bloc de 4 ms sont négligeables. Mais « un bloc sur 16 » casse ce qu'on cherche : savoir, pour chaque bloc long, s'il a calculé ou attendu. À mesurer à chaque bloc, en version de test seulement. |

### C. Outils : licences, versions, adéquation (relus en ligne)

| # | Affirmation | Verdict | Preuve |
|---|---|---|---|
| 24 | `ProfilingManager` : « Android 15 et plus, donc bon pour Android 17 » | **Confirmé pour la version** | Notice officielle : disponible à partir d'Android 15 (API 35). Le téléphone est sous Android 17 (`tri-v26/BASE.md:5`). Projet : `minSdk = 31`, `targetSdk = 37` (`app/build.gradle.kts:64-65`) : il faut une garde de version, ou l'enveloppe AndroidX (`androidx.core` 1.15.0 ou plus ; le projet a déjà la 1.19.1, `gradle/libs.versions.toml:8`). |
| 25 | « Il peut même filmer ce qui se passe à l'intérieur pendant une minute… Aucun geste en plus pour toi » (`POUR-BENJAMIN.md` de l'audit, point 7) | **Exagéré** | Notice officielle : les demandes sont limitées en nombre et « not guaranteed to be filled » ; lever la limite demande une commande par câble, que Benjamin n'utilise pas ; la trace est réduite au processus de l'appli ; l'enregistrement ne démarre pas tout de suite et rien ne prévient quand il démarre ; le fichier reste dans le stockage de l'appli (effacé après 5 jours) : le rapport doit le joindre lui-même. Toutes les réglages de trace ne sont pas permis. **Non vérifié** : la durée maximale, et si la fréquence des cœurs et l'activité des autres applis survivent au filtrage. L'audit avait écrit « à vérifier à la mise en place » : c'est vérifié, et c'est moins sûr qu'annoncé. Bonus non vu par l'audit : sous Android 17, la même demande peut ajouter des piles d'appels échantillonnées. |
| 26 | `trace_processor` (Perfetto), Apache 2.0 | **Confirmé** | Dernière version lue : v59.1. Outil Linux (téléchargement officiel ou paquet Python), rien n'entre dans l'appli. |
| 27 | OboeTester : Apache 2.0, dans le dépôt d'Oboe, sur Google Play | **Confirmé, usage à revoir** | Même dépôt, même licence qu'Oboe ; présent sur le Play Store. Dernière version d'Oboe lue : 1.11.2 (le projet utilise la 1.11.0, `gradle/libs.versions.toml:12`). Deux réserves : (a) le « test de trous » et le « test de latence aller-retour » cités par l'audit demandent probablement de reboucler la sortie vers l'entrée (câble ou adaptateur) : **non vérifié**, la notice d'usage n'a pas été lue ; (b) le test de latence va contre la consigne de Benjamin du 2026-12-09 (« La latence tu stop »). |
| 28 | RealtimeSanitizer, « à partir de Clang 20 », « 2 à 4 h » | **Confirmé pour la version, incomplet pour le coût** | La CI et cette machine ont Clang 18 (jobs `ubuntu-latest`, aucun compilateur choisi dans `.github/workflows/ci.yml`) : il faut installer un Clang 20 dans un job neuf. Aucune source trouvée ne le donne pour Android : tests hôte Linux seulement. |
| 29 | Valgrind, « GPL 2.0 ou ultérieure » | **Faux pour la version actuelle** | Depuis la 3.26.0, Valgrind est sous GPL version 3. Sans conséquence (outil de test, GPL acceptée). |
| 30 | LeakCanary, Apache 2.0 | **Confirmé** | La dernière étiquette publiée est une version alpha ; la dernière version stable est **non vérifiée**. |
| 31 | libebur128 (MIT), « 30 min, si ce n'est pas déjà fait » | **Confirmé : c'est déjà fait** | `THIRD_PARTY.md:42` (1.2.6, MIT, utilisée par `engine/bench/ps_measure`). Coût réel proche de zéro. |
| 32 | `androidx.tracing`, Apache 2.0 | **Non vérifié en ligne** | Absente du projet (`gradle/libs.versions.toml`). À relire le jour où elle entre. |
| 33 | CI : sanitizers ASan/UBSan, TSan sur `thread_tests` seulement ; trois tests instables | **Confirmé** | `.github/workflows/ci.yml` ; `docs/audits/ultra/INSTABLES.md:13-19`. |

### D. Testeurs IA, temps, kick

| # | Affirmation | Verdict | Preuve |
|---|---|---|---|
| 34 | « Zéro défaut de son trouvé en trois semaines » par les testeurs IA | **Confirmé sur le fond** | `origin/eq/audit-ia-gsm` (5ed16f67), `AUDIT-IA-GSM.md` § 2 : neuf défauts de son et de charge trouvés par Benjamin, neuf « Non » dans la colonne « vu par une IA avant lui ». « Trois semaines » est approximatif : les neuf lignes de ce tableau vont du 2026-11-30 au 2026-12-09, soit dix jours. |
| 35 | « 25 à 35 h perdues » (attribué à `audit-ia-gsm`, pour le son) | **Exagéré dans l'attribution** | Le chiffre vient du plan (`PLAN.md:28` et `:164`) et couvre **tous** les tours de sièges IA et les grands tris, pas le son seul. |
| 36 | « Environ 5 h d'équipe et 10 min de téléphone posé par version » (§ 6) | **Exagéré (sous-compté)** | Équipe : 7 à 9 h avant v27 (§ 4). Téléphone : un passage = 3 × 40 s + passe à vide 40 s + 10 min + tours de chauffe = 12 à 13 min. |
| 37 | Le kick : priorité n° 2 de Benjamin (2026-11-30) | **Confirmé** | `docs/RETOURS.md:271-274` (craquements en n° 1, kick juste après). |
| 38 | Kicks libres : « tenté », rebond ramené près de 0 dB sur deux styles | **Confirmé** | `docs/audits/ultra/KICKS-LIBRES.md:3`, `:14`. Réserve du fichier lui-même : bruit de mesure de 0,2 dB, jusqu'à ±1,2 dB sur un style (`:132`, `:184`). |
| 39 | « `ps_live` ne dira jamais si le téléphone tient » | **Confirmé** | Ligne 8. Conséquence pour la décision « craquements mesurés sur Linux » : § 6. |
| 40 | La boîte noire rejouable s'appuie sur un format et un enregistreur du projet, « aujourd'hui un test, à porter » | **Confirmé** | Format lu par `engine/bench/ps_live.cpp` ; l'enregistreur est `app/src/test/java/com/pocketstudio/app/bench/LiveSongRecorder.kt`, un test qui tourne sur Linux avec un faux téléphone. Le porter dans l'appli est une réécriture de sa partie enregistrement : « 4 à 6 h » est un plancher (lecture d'expert). |

## 2. Les quatre nouveaux critères d'arrêt du son

| Critère adopté | Juste ? | Mesurable par le code actuel ? | Trop dur ou trop mou ? | Formulation proposée |
|---|---|---|---|---|
| **0 coupure sur environ 24 min, dont 10 min d'affilée** | **Oui.** C'est la grandeur que l'oreille entend, et la statistique est bonne (ligne 19). | **Oui** : compteur du flux, réouvertures (`restarts`), et l'appli sait dire quand le compteur ne vaut rien (`EngineHealth.kt:119`, `xrunsKnown`). | **Juste, mais sans règle pour le cas « une seule coupure »** : un téléphone peut en produire une sans que le moteur y soit pour rien, et le critère ne fermerait jamais. Le contenu de la passe compte : « le morceau le plus lourd » (audit § 2.4) doit être nommé, sinon le critère est mou. | « 0 coupure sur deux passages (environ 12 min chacun, dont 10 d'affilée sur le morceau le plus lourd du tri v26). Valable seulement si : flux AAudio, aucune réouverture pendant la passe, même état du flux aux deux passages (exclusif, MMAP, bloc, fréquence). Une seule coupure isolée : la passe se rejoue une fois (« Refaire les ratés ») ; 0 à la relance = accepté et noté ; une coupure aux deux = rouge. » |
| **Tampon final = tampon de départ** | **Non, tel quel.** | Oui, mais il ne lit que la dernière valeur (`Ecoute.kt:167`). | **Trop mou** : le tampon revient seul à sa taille après 10 s calmes (ligne 10). Et redondant : il ne grossit que sur une coupure déjà comptée. | « Tampon de départ = le réglage (2 blocs) ; plus grand tampon lu pendant la passe = tampon de départ. » Ce n'est plus un critère de plus, c'est un **contrôle du compteur** : un tampon qui a grossi avec 0 coupure comptée prouve que le compte est faux. Coût : quelques lignes Kotlin dans le rapport. |
| **99e centile ≤ 50 %** | **Oui comme marge, non comme juge** : l'oreille n'entend pas une marge. | **Non.** Aucune répartition sur le téléphone aujourd'hui (ligne 8). Dépend du lot « sondes ». Et six tranches ne donnent pas un centile mais des parts. | **Inconnu, donc ni l'un ni l'autre** : aucune mesure ne dit où tombe un téléphone sain. En temps écoulé, un fil dérangé gonfle le chiffre sans que le moteur coûte plus. | « Au plus 1 % des blocs à 50 % ou plus », lu à côté du temps de calcul du fil et de la passe à vide. **Indicatif (orange au plus) en v27**, fixé comme critère seulement sur les chiffres de v27 (règle de `Feux.kt:16`). |
| **Passe à vide** | **Oui.** C'est le seul contrôle de la sonde elle-même. | **Oui** : un métronome seul, lu par `ecouter` avec les colonnes actuelles (pire bloc, écart, coupures). 30 min de travail, plausible. | **Juste**, à condition d'écrire avant ce qu'on attend. 40 s vérifient la sonde, pas le bruit de fond du téléphone. | « À vide, 0 coupure et un écart attendu sous 2 blocs (valeur de départ). Si la passe à vide dépasse déjà cet écart, aucun chiffre d'écart de la version n'est jugé : c'est la sonde ou le téléphone, pas le morceau. » `Feux.kt:64` laisse penser qu'elle lira environ 2,3 blocs : c'est justement ce qu'il faut savoir. |

## 3. Ce que l'audit a oublié ou mal ordonné

1. **Le seuil de 70 % vit dans le code, pas dans le plan.** Sortir « ≤ 70 % » du critère d'arrêt ne change rien pour v27 si rien d'autre ne bouge : la promotion orange → rouge (`ScenariosTour10.kt:298`) fera retomber les mêmes recettes. À faire ensemble, dans le lot R2 (défaut V26-03) : cette promotion ne fait plus échouer un geste sur le seul pire bloc ; la phrase d'acceptation de V26-10 (`tri-v26/BASE.md:51`, « aucun bloc audio ne dépasse 70 % ») est réécrite et cite le test qu'elle remplace (règle de `CLAUDE.md`) ; la règle « rouge si pire bloc > 70 % » de `tri-v26/CLASSEMENT.md:38` est mise à jour ; `Feux.pireBloc` (mort) est retiré ; le 100 % de T10-CPU est gardé ou aligné, mais dit. À noter : la liste de fichiers de V26-03 dans le tri désigne `Garde.kt`, qui ne garde que les plantages (106 lignes, rien sur la charge) : le bon fichier est `ScenariosTour10.kt`.
2. **Le compte des coupures n'est pas protégé contre une réouverture du flux** (ligne 9). À écrire dans le critère (§ 2), sans code neuf : `restarts` est déjà lu.
3. **Des compteurs cumulés plutôt que des maxima remis à zéro.** Les maxima actuels se lisent par un seul lecteur (`JniBridge.cpp:1029`, `takeWorstBlock`). Pour la répartition, des compteurs qui ne font que monter (un par tranche) se lisent par n'importe qui et donnent la « répartition par tranche de 2 min » par simple différence, côté Kotlin, sans code natif de plus (lecture d'expert).
4. **Le temps de calcul du fil décide de la suite, donc il passe avant la trace.** Si un bloc long a calculé tout du long, le moteur est trop lourd et la trace système n'apprend rien (le profil se fait sur Linux). S'il a attendu, c'est le téléphone qui dérange le fil, et alors seulement la trace vaut ses 4 à 6 h. L'audit range les deux à la suite sans condition.
5. **OboeTester ne valide pas le compteur** : il lit le même compteur d'Android. Ce qu'il apporte, c'est le comportement du téléphone avec une autre appli que la nôtre. Utile seulement si la passe à vide de v27 n'est pas propre. Le demander à Benjamin d'office coûte un quart d'heure pour une réponse dont on n'aura peut-être pas besoin, et son chemin exact n'est pas vérifié (règle du 2026-11-08).
6. **Le lot « sondes » touche `Engine.cpp` et `JniBridge.cpp`.** Règle « un fichier = un seul lot ouvert » : il ne s'ouvre qu'une fois ces fichiers libres. Les lots devant lui dans la file (« Moteur seul », K3) peuvent les tenir : à contrôler dans `EN-COURS.md` au moment d'ouvrir (leurs fiches n'ont pas été lues ici).
7. **« Mesuré sur Linux » ne vaut que pour une moitié des craquements** : ceux qui viennent du contenu (clics, crête vraie). Ceux qui viennent d'un retard du téléphone ne se voient que sur le téléphone (ligne 39).
8. **La passe longue ne dit pas sur quelle sortie elle joue.** Un casque sans fil change le flux et rend le compte sans valeur. Pas de sonde neuve : « même état du flux » (exclusif, MMAP, bloc) suffit à le prouver, c'est déjà dans le critère proposé.

## 4. Ce que l'audit coûte, et ce qu'on peut encore couper

| Poste | Chiffre de l'audit | Recompté | Remarque |
|---|---|---|---|
| Lot « sondes » | 2 à 3 h | 4 à 6 h | Ligne 22. |
| Passe à vide et passe longue | 1 h | 1 à 1,5 h | La répartition par tranche vient des compteurs cumulés. |
| Mesures de qualité sur Linux | 1 h | 1 h | libebur128 est déjà là. |
| Application du changement de critère dans le robot et le tri | non compté | 1 h dans R2 | § 3, point 1. |
| **Total avant v27** | **environ 5 h** | **7 à 9 h** | Le gain reste réel : une version de mesure ratée coûte une demi-journée de Benjamin. |
| Téléphone posé | 10 min par version | 12 à 13 min par passage | 25 min si les deux passages doivent tenir dans une même version. |
| Trace système (v28) | 4 à 6 h | 4 à 6 h, **seulement si v27 le demande** | § 3, point 4. |
| Boîte noire (après clôture) | 4 à 6 h | non recompté | |

Coupes encore possibles, en plus de celles de l'audit :

- **La trace système devient conditionnelle** : 4 à 6 h rendues si v27 montre un moteur simplement trop lourd, ou un son propre.
- **OboeTester devient conditionnel** : un quart d'heure de Benjamin rendu si la passe à vide est propre ; le test de latence sort dans tous les cas.
- **RealtimeSanitizer, Callgrind, LeakCanary, rapports du compilateur d'interface** : rien avant la clôture (aucun ne répond à un défaut de la liste gelée ; le premier demande un compilateur absent de la CI).
- **« 99,9e centile ≤ 100 % »** (audit § 3) : non adopté, à ne pas adopter : une ligne d'information suffit.
- À **ne pas** couper : la passe à vide, la passe longue, le temps de calcul du fil (c'est lui qui rend la trace conditionnelle), la comparaison avec l'écran Structure (peu chère, et V26-10 tombe sur cet écran).

## 5. Licences et versions relues en ligne

| Outil | Licence | Version lue | Entre dans l'appli ? | À retenir |
|---|---|---|---|---|
| Oboe | Apache 2.0 | 1.11.2 (projet : 1.11.0) | Oui (déjà) | Pas de raison de monter de version pour ce plan. |
| OboeTester | Apache 2.0 (dépôt d'Oboe) | celle du Play Store | Non (appli à part) | Pas de ligne dans `THIRD_PARTY.md` tant que rien n'est embarqué. |
| Perfetto `trace_processor` | Apache 2.0 | v59.1 | Non (outil Linux) | Une ligne le jour où un script l'appelle. |
| `ProfilingManager` | API du système | Android 15 et plus | Oui (appel système) | Enveloppe `androidx.core` déjà présente (1.19.1). |
| `androidx.tracing` | non vérifié en ligne | 2.0.5 citée par la notice | Oui si adoptée | Absente du projet. |
| RealtimeSanitizer | celle de Clang | Clang 20 et plus | Non (tests Linux) | Clang 18 sur la CI. Android : non confirmé. |
| Valgrind / Callgrind | **GPL 3** depuis la 3.26.0 | 3.26.0 | Non | L'audit disait GPL 2.0 ou ultérieure. |
| LeakCanary | Apache 2.0 | dernière étiquette : une alpha | Version de test seulement | Stable à choisir le jour venu. |
| libebur128 | MIT | 1.2.6 (déjà au projet) | Non (banc) | Déjà dans `THIRD_PARTY.md:42`. |

## 6. Liste finale pour les décisions du 20 h 51 : garder, changer, retirer

### Garder

1. **« Pire bloc ≤ 70 % » sort du critère d'arrêt**, avec ses quatre compléments du § 3, point 1 (sinon la décision reste sur le papier).
2. **0 coupure sur environ 24 min dont une passe de 10 min**, avec les conditions de validité et la règle de la coupure isolée du § 2.
3. **La passe à vide**, avec sa valeur attendue écrite avant.
4. **Le lot « sondes » avant v27.**
5. **Le kick, premier chantier d'après la clôture**, une ligne dans le critère d'arrêt, et une question d'écoute par style à Benjamin dans v28 (l'état « tenté » des kicks libres n'attend que son oreille).
6. **La boîte noire rejouable après la clôture.**
7. **Les testeurs IA ne jugent plus le son.**
8. **Licences vérifiées avant `THIRD_PARTY.md`** : c'est fait ici (§ 5), sauf les trois « non vérifié ».

### Changer

1. **« Tampon final = tampon de départ »** devient : « tampon de départ = réglage (2 blocs) et plus grand tampon lu = tampon de départ, aucune réouverture du flux », comme contrôle du compteur.
2. **« 99e centile ≤ 50 % »** devient : « au plus 1 % des blocs à 50 % ou plus », indicatif en v27, critère seulement après les chiffres de v27, lu avec le temps de calcul du fil et la passe à vide.
3. **Le lot « sondes »** : compté 4 à 6 h ; natif = répartition en compteurs cumulés, temps de calcul du fil à chaque bloc (version de test), plus petit et plus grand nombre d'échantillons demandés ; Kotlin = lignes d'état au début et à la fin (flux, chaleur, économie d'énergie, réouvertures), tampon de départ et plus grand tampon. Il s'ouvre quand `Engine.cpp` et `JniBridge.cpp` sont libres. Rien dans le fil audio n'alloue, ne verrouille ni n'écrit de journal : des compteurs atomiques seulement, prouvés par un test hôte.
4. **« Craquements et kick mesurés sur Linux »** devient : « craquements de contenu (clics, crête vraie) et kick mesurés sur Linux ; coupures jugées sur le téléphone seulement ; l'oreille de Benjamin juge à la fin (le bruit de mesure du kick va de 0,2 à 1,2 dB) ».
5. **La trace système de v28** devient : « seulement si les sondes de v27 montrent un fil dérangé ; au mieux, jamais un critère ; enveloppe AndroidX, enregistrement en boucle lancé avant la passe longue et arrêté sur une coupure, code de refus écrit dans le rapport, fichier joint par le rapport ».
6. **« 10 min d'OboeTester groupées avec le go v27 »** devient : « demandé avec le go v28, seulement si la passe à vide de v27 n'est pas propre ; chemin exact vérifié avant ; sans le test de latence ».
7. **La raison écrite** (« Feux.kt le dit sourd à l'oreille ») : citer `Feux.kt:56` pour le pire bloc et `Feux.kt:64` pour l'écart.
8. **Le temps de téléphone** : écrire 12 à 13 min par passage, pas 10.

### Retirer

1. **Tout critère d'arrêt qui dépendrait d'une trace** : Android peut la refuser.
2. **L'option « un bloc sur 16 »** pour le temps de calcul du fil.
3. **Le test de latence d'OboeTester** (consigne de Benjamin du 2026-12-09).
4. **RealtimeSanitizer, Callgrind et LeakCanary** de tout ce qui précède la clôture ; et, déjà coupé par l'audit, l'écran « version d'avant → cette version ».

## 7. Limites de ce contre-audit

- Lecture seule : rien compilé, aucun test lancé, aucun téléphone. Les coûts recomptés sont des estimations de métier.
- Les numéros de ligne valent pour la tête de l'intégration df1999db ; le tri v26 se lit sur `origin/eq/tri-v26` (a80eed5e).
- Lectures en ligne partielles. Restent **non vérifiés** : la dernière version stable de LeakCanary, la licence d'`androidx.tracing`, la durée maximale et le contenu exact d'une trace prise par l'appli, RealtimeSanitizer sur Android, le rapport de durée d'Oboe 1.11.0 au système, les conditions exactes des tests d'OboeTester.
- Les fiches des lots ouverts (R2, « Moteur seul ») n'ont pas été lues : le § 3, point 1, dit ce que R2 doit couvrir, pas ce qu'il couvre.
- Un seul contre-lecteur.
