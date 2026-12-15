# Audit du robot de test (le banc) : voir plus, se tromper moins, aller plus vite

Date : 2026-12-15. Rôle : lecteur-auditeur, lecture seule. Code lu : tête de l'intégration `0fdbdf9c`, plus les trois lots robot pas encore entrés (`eq/tour-9-robot-r1` `e2620fd58`, `-r2` `d5f8e5d7e`, `-r4a` `547fdb504`).

## Résumé pour Benjamin (5 lignes)

1. Le robot voit déjà beaucoup de choses, mais quand un test échoue il ne garde presque rien : une phrase coupée, une image, pas la vraie cause. Il faut souvent rejouer pour comprendre.
2. Première amélioration : à chaque échec, garder « la boîte noire » (l'erreur complète, tout ce qui était à l'écran, les dernières images, les dernières secondes de son, et ce que le téléphone dit d'un plantage).
3. Deuxième amélioration : supprimer les fausses alertes à la racine (le robot touche puis attend que l'écran soit calme ; les tests n'ont plus besoin d'Internet ; un test n'est plus rouge à cause de celui d'avant).
4. Troisième amélioration : gagner du temps sans rien retirer. Aujourd'hui le banc refait trois fois la même vérification de lui-même et redémarre son outil de compilation à chaque appel : 30 à 50 minutes à gagner par passage (estimation).
5. Rien de tout cela ne refait le plan R1 à R9 : ce sont 20 points en plus, classés du plus rentable au moins rentable, et 9 retouches à apporter aux lots déjà prévus.

## 0. Comment lire ce fichier

- Chemins courts : `bentest/` = `app/src/benTest/java/com/pocketstudio/bentest/` ; `human/` = `app/src/test/java/com/pocketstudio/app/human/` ; `bench/` = `scripts/bench/`.
- Chaque point : **constat** (fichier:ligne), **gain**, **coût**, **acceptation** (vue de l'utilisateur), **test** qui le prouverait. La lettre dit la question de la fiche : V = voir plus (Q1), F = moins de faux (Q2), T = temps (Q3).
- Coût : petit = un lot de moins d'une heure ; moyen = un lot plein ; grand = deux lots ou plus.
- Aucun temps n'a été chronométré pour cet audit (lecture seule, aucune compilation). Les gains en minutes sont des **estimations**, appuyées sur les mesures déjà écrites dans `ACCELERER.md` et dans les scripts ; chaque point dit laquelle.
- Les trois plus rentables : **1** (un seul auto-test par passage de rejeux), **3 + 4** (la preuve complète à chaque échec), **5 à 8** (fin des faux rouges et des faux verts). Le point 2 est petit et sûr : à faire dans la foulée du 1.

## 1. Liste priorisée (du plus rentable au moins rentable)

### 1. [T] Un seul auto-test par passage de rejeux, au lieu d'un par lot de six

- Constat : `bench/rejeu-defauts.sh:50-54` découpe les rejeux par 6 sièges ; `:67` relance un `selftest.sh` **complet** pour chaque lot ; seul celui du premier lot est réutilisé par le portail (`:74-76`). Avec 13 rejeux (dossier `docs/audits/ultra/rejeux`), cela fait 3 auto-tests complets. `bench/porte-paquet.sh:4-5` rappelle que l'ancien portail prenait 46 à 75 min par lot, presque tout dans l'auto-test et les rejeux, et `:12` promet « UN auto-test avec les rejeux » : la promesse n'est pas tenue à l'intérieur de `rejeu-defauts.sh`.
- Gain : 2 auto-tests de moins par passage du portail, soit de l'ordre de 20 à 40 min (estimation, la durée du portail d'aujourd'hui n'est pas mesurée : un auto-test fait 3 ou 4 passes Gradle en série, point 10). Le code du banc ne change pas entre deux lots du même passage : le rejouer ne protège rien.
- Coût : petit (un script et son test).
- Acceptation : « Quand le banc rejoue ses 13 défauts connus, il se vérifie lui-même une seule fois, et le passage dure nettement moins longtemps. »
- Test : test shell à côté de `bench/test_pre_vol.sh`, avec un faux `selftest.sh` qui compte ses appels : 13 rejeux → compteur à 1 (rouge aujourd'hui : 3). Garde-fou : si un fichier du banc change entre deux lots (empreinte `git` des dossiers `bench/` et `human/`), l'auto-test repart.

### 2. [F] Des scripts qui ne peuvent plus dire « vert » à tort

- Constat :
  - `bench/tuto-sweep.sh:11` : `… | grep -E "^e:|BUILD|FAILED" || true` : un échec de compilation sort 0, le balayage du tuto continue sur un ancien binaire.
  - `bench/garde-transverse.sh:39` : la sortie de `:project-model:test` part à `/dev/null` ; en rouge, on lit « ROUGE langues » et les deux classes possibles, sans savoir laquelle ni quel test (il faut relancer pour savoir).
  - `bench/rejeu-defauts.sh:80` : `human-tester.sh … || true` : un siège qui plante avant son oracle ressemble à un oracle manqué.
  - `bench/selftest.sh:131-133` : chaque passe Gradle n'affiche rien (`>/dev/null`) ; son journal existe (`selftest-gradle-<nom>.log`), mais le rouge n'en cite aucune ligne.
  - Verdicts lus par recherche d'une phrase française dans un journal : `bench/porte-paquet.sh:52` (« PRÉ-VOL : PRÊT »), `bench/portail-file.sh:69` (« chantier : N écarts »), `bench/rejeu-defauts.sh:48` (« oracle tenu »). Une phrase reformulée change le verdict en silence.
- Gain : fin d'une classe de faux verts ; un rouge de garde se lit du premier coup (une relance de garde transverse = 12,8 min mesurées, `ACCELERER.md` § 1.5).
- Coût : petit.
- Acceptation : « Si la compilation casse, le balayage du tuto s'arrête en rouge et montre la ligne d'erreur. Quand la garde est rouge, elle nomme le test tombé. »
- Test : tests shell avec un faux `gradlew` qui écrit `e: …` et sort 1 : `tuto-sweep.sh` doit sortir ≠ 0 (rouge aujourd'hui) ; `garde-transverse.sh` doit imprimer le nom de la classe rouge. Pour les verdicts : chaque script écrit une ligne machine fixe (`VERDICT=PRET`, `ECARTS=3`) et les lecteurs lisent celle-là.

### 3. [V] À chaque échec, la preuve complète (erreur, endroit, écran entier)

- Constat :
  - `bentest/Carnet.kt:277-278` : un échec n'écrit que `t.message.take(400)` : ni le nom de l'erreur, ni l'endroit du code. `bentest/ScenariosTour10.kt:102, 286, 327` coupent à 80 caractères ; `bentest/EssaiEclair.kt:248` aussi.
  - `bentest/InAppDriver.kt:191-202` : `ecran()` ne rend que les noms des éléments visibles : pas leurs textes, pas leur place, pas leur état (coché, désactivé), pas la fenêtre où ils sont. `one()` (`:172-176`) dit « nothing tagged X » sans dire ce qu'il y avait à la place.
  - `bentest/Garde.kt:62-80` : les indices d'un échec = une image et la liste des noms.
- Gain : un échec se comprend sans rejouer. Aujourd'hui un « bouton introuvable » ne dit pas si l'écran était le mauvais, si une fenêtre le couvrait ou si le texte avait changé : c'est le motif des défauts D5, D6, D9, D14 du plan robot, tous marqués « à confirmer par leur test rouge ».
- Coût : moyen (un lot : `Carnet.kt`, `InAppDriver.kt`, `Garde.kt`, `Rapport.kt`). À ouvrir après R5 : ces fichiers sont déjà pris par R1, R2 et R5. Recoupe en partie R5 (acceptation 3) et R8 (« dit sur quel écran », capture jointe) : à lire ensemble.
- Acceptation : « Quand une étape échoue, le rapport montre le nom de l'erreur, l'endroit du robot où elle est née, et la liste de tout ce qui était à l'écran avec les textes, fenêtre par fenêtre. »
- Test : test JVM dans `app/src/test/java/com/pocketstudio/bentest/` : une étape qui lève une `IllegalStateException` depuis une fonction connue → le fichier d'indices contient le nom de la classe, la première ligne de pile du paquet `bentest`, et le texte d'un bouton présent à l'écran (rouge aujourd'hui sur les trois).

### 4. [V] La boîte noire d'un plantage ou d'un gel

- Constat :
  - `bentest/Robot.kt:228-232` lit la raison de sortie du système (`getHistoricalProcessExitReasons`) mais pas sa trace (`getTraceInputStream`) ; une erreur de lecture est avalée et devient « appli tuée » sans détail.
  - `bentest/InAppDriver.kt:41` : « main thread busy » après 10 s, sans la pile du fil principal : on sait que l'appli est figée, pas où.
  - `bentest/Garde.kt:36-43` : seule l'exception Kotlin non attrapée laisse des indices ; un plantage du moteur (natif) ou un gel ne laisse ni image ni liste.
  - Aucun journal du système n'est gardé : seulement `AppLog.dump` (`bentest/Robot.kt:853`).
- Gain : les fermetures de l'appli (D10 : 4 en v32) et les gels deviennent lisibles : quel fil bloquait, quelle fonction du moteur est tombée.
- Coût : moyen. Tout existe dans Android, rien à ajouter comme bibliothèque : trace d'un gel depuis Android 11, trace d'un plantage natif depuis Android 12 (le système peut ne rien rendre : l'écrire alors en clair), pile de tous les fils par `Thread.getAllStackTraces()`, journal du processus par `logcat --pid` (une appli lit son propre journal sans permission).
- Acceptation : « Après un plantage ou un gel, le rapport du passage suivant contient ce que le téléphone en a noté : qui bloquait, ou quelle partie du moteur est tombée. Si le téléphone n'a rien gardé, le rapport le dit. »
- Test : test JVM avec une fausse raison de sortie portant une trace → le zip contient `mort-trace.txt` ; un fil principal bloqué 10 s → le message d'échec contient la ligne de pile de la fonction bloquante (rouge aujourd'hui).

### 5. [F] Toucher, puis attendre que l'écran soit calme ; et le dire quand il ne l'est pas

- Constat :
  - `bentest/InAppDriver.kt:343-371` : `press()` envoie l'appui, puis attend une seule image (17 ms, `:395`). Le contrôle suivant peut lire l'écran d'avant : c'est le bloquant « taps sans attente → faux verts » de l'audit du 2026-12-09 (`EN-COURS.md`), qui n'est dans aucun lot R.
  - `bentest/InAppDriver.kt:320-333` : `settle()` attend 2 s au plus, puis **sort en silence** si l'écran bouge encore.
  - Attentes à durée fixe au lieu d'une condition : `bentest/ScenariosTour10.kt` (16 fixes pour 22 à condition ; `PAUSE_MS` 600 ms à 7 endroits, `:103, 117, 185, 198, 287, 328, 343` ; rotation 1 500 ms, `:115, 116, 275`), `bentest/ToutTester.kt` (18 pour 12 ; `:229, 422, 429`), `bentest/Scenarios.kt:1621, 1625`.
  - `bentest/ScenariosTour10.kt:370` : `attendre` change toute erreur de la condition en « faux » : une erreur du robot devient « l'appli n'a pas réagi ».
- Gain : fin des faux verts de lecture trop tôt et des faux rouges sur téléphone lent ; quelques secondes gagnées par scénario (estimation ; les pauses fixes deviennent des attentes qui finissent dès que c'est prêt).
- Coût : moyen (`InAppDriver.kt` puis les scénarios, à ranger avec R5 qui touche déjà les mêmes fichiers).
- Acceptation : « Le robot ne juge jamais un écran qui bouge encore : il attend, et s'il ne se calme pas il écrit “l'écran bougeait encore” au lieu d'un verdict. »
- Test : test JVM : un bouton qui ouvre un panneau avec 300 ms d'animation, contrôle juste après l'appui → vert seulement si le panneau est lu ouvert (rouge aujourd'hui) ; un écran animé sans fin → note « bouge encore » dans le carnet.

### 6. [F] Banc JVM : une seule attente partagée, qui laisse une image quand elle expire

- Constat (compté par recherche, non rejoué) : environ 135 fichiers de `app/src/test/java/` (133 à 139 selon la recherche) définissent leur propre `waitFor` ou `await` ; `Thread.sleep` dans 233 fichiers. Presque toutes ces boucles ont une échéance à l'horloge du mur (20 à 60 s, parfois 7 s) alors que le temps de l'appli avance sur une horloge virtuelle, avec du vrai travail sur d'autres fils : le résultat dépend de la charge de la machine. Quatre instables encore ouverts d'`INSTABLES.md` (entrées du 2026-12-10) sont de cette famille, et un cinquième test porte le même motif :
  - `Tour8PlusRowsFitTest` (dans `app/src/test/java/com/pocketstudio/app/ui/` ; `waitFor` l.47, 60 s),
  - `T4GhostLongPressMenuTest` (l.48, 58 : l'horloge virtuelle n'avance que la première seconde),
  - `CutLeftThumbD2Test` et `CutF20bThumbTest` (boucle de 80 « attends 1 » sans échec en fin de boucle),
  - `Tour3RenameIdleTest.kt:110-132` (7 s, 3 essais).
  À l'expiration : au mieux la liste des noms, souvent seulement « not in time », **jamais d'image**.
- Gain : la classe « attente au temps » se règle en un endroit ; chaque expiration donne sa cause du premier coup (un rouge instable coûte une relance de 28 à 57 min, `ACCELERER.md` § 1.1-1.2).
- Coût : grand si tout migre ; moyen par étapes : écrire l'aide, y passer d'abord les instables ouverts, puis interdire toute nouvelle copie privée.
- Acceptation : « Quand un test du banc attend trop longtemps, il dit ce qu'il attendait, ce qu'il y avait à l'écran, et joint une image. »
- Test : un test dont la condition n'est jamais vraie → l'erreur contient les noms et textes d'écran et le chemin d'une image qui existe ; un test de recensement compte les `waitFor` privés et refuse que le nombre monte (cliquet, départ : le nombre recompté le jour du lot).
- Remarque : l'aide compte en tours de boucle sur l'horloge virtuelle, avec l'horloge du mur seulement comme filet large ; c'est la même idée que la correction des seuils du moteur (« compter le travail, pas le temps », `INSTABLES.md`, lots I, K, K2 et K3).

### 7. [F] Le catalogue des sons figé pour tous les tests, pas test par test

- Constat : `app/src/main/java/com/pocketstudio/app/library/PackStore.kt:32, 133` offre déjà le point d'attache ; `app/src/test/java/com/pocketstudio/app/testutil/PinnedPackCatalogue.kt:19-35` ne sert qu'à 2 tests (`PackStoreTest`, `nav/AcidScreenshotTest`). Les sièges, eux, attendent la fin du vrai réseau : `human/HumanTester.kt:180` et `:2657` (30 s au plus par attente). `bench/rejeu-defauts.sh:77-79` porte un contournement « provisoire » (`-Pdefault.sounds=0`).
- Gain : la classe « catalogue non figé » disparaît au lieu d'être réglée cas par cas (`INSTABLES.md`, « RÉGLÉ I2 et I3 ») ; les tests ne dépendent plus d'Internet ; jusqu'à 30 s d'attente en moins par siège quand le réseau traîne (borne lue dans le code, non mesurée).
- Coût : moyen (épingler dans `StrictTestApplication`, qui est déjà l'application de tous les tests ; garder un seul test qui lit le vrai catalogue).
- Acceptation : « Les tests donnent le même résultat avec ou sans Internet. »
- Test : un siège joué avec toute connexion sortante refusée (fabrique de connexions de test qui lève une erreur) : vert, et le compteur d'appels réseau reste à 0 (rouge aujourd'hui).

### 8. [F] Un test n'est plus rouge à cause du test d'avant

- Constat : `human/BenchPristine.kt:232-245` : `uncaughtError(test)` donne au test **en cours** toute erreur tardive, y compris celle « du test d'avant terminé » (c'est écrit dans son message). C'est le rouge `LiveSongRecorder` de la CI 1146 et la fuite `TutoKickSoundTest` après `TutoFingerDragTest` (CI 1097). Aucune relance en ordre mélangé n'est régulière, alors que l'option existe (`app/build.gradle.kts:177-182`, `-Pshuffle=<graine>`).
- Gain : le rouge porte le nom du vrai fautif ; les fuites d'état se trouvent avant la CI d'un paquet.
- Coût : moyen (`BenchPristine.kt`, `StrictTestApplication`).
- Acceptation : « Quand un test laisse traîner une erreur, c'est lui qui est rouge, pas le suivant. »
- Test : deux tests à la suite, le premier lance un travail qui lève une erreur 100 ms après sa fin → le rouge nomme le premier (aujourd'hui : le second). En plus : un passage de nuit avec `-Pshuffle` et graine écrite dans le résumé, sur les classes de `bench/garde-classes.txt`.

### 9. [T][F] Relance automatique des seuls tests du registre des instables

- Constat : `INSTABLES.md:3` : « Un test de ce registre qui retombe se relance ; il ne devient jamais un “vrai rouge”. » La relance se fait à la main, CI entière : 28 à 57 min perdues par rouge instable (`ACCELERER.md` § 1.1, 1.2 ; sa mesure 3 le proposait déjà le 2026-12-08). Aucun outil de relance dans `app/build.gradle.kts` ni dans `gradle/libs.versions.toml`.
- Gain : 28 à 57 min par rouge instable (mesuré), sans intervention.
- Coût : petit. Outil libre : extension Gradle « test-retry » (§ 3), une relance, limitée par filtre aux classes du registre.
- Acceptation : « Un test connu comme instable qui tombe est rejoué tout de suite, une fois ; la CI reste verte et son résumé dit lequel a été rejoué. Un test hors registre qui tombe reste rouge. »
- Test : `python3 scripts/ci/shards.py policy` vérifie que la liste des classes relançables est exactement celle du registre ; un test planté qui échoue une fois sur deux : vert s'il est au registre, rouge sinon.
- Garde-fou : le résumé de CI compte les relances ; trois relances du même test en sept jours = une ligne « à réparer » (sinon le registre devient un tapis).

### 10. [T] Gradle : ne plus tuer les démons à chaque appel, ne plus attendre par tranches de 30 s

- Constat :
  - `bench/gradle-file.sh:24-30` : `stop_daemons()` (arrêt de Gradle, du démon Kotlin et des workers, puis 2 s) est appelée **avant** (`:34`) et **après** (`:63`) chaque appel : chaque appel repart à froid.
  - `:49-58` : la fin d'un appel est guettée par `sleep 30` : jusqu'à 30 s perdues par appel.
  - `:62` : le journal est écrasé à chaque appel et seules 25 lignes sont montrées.
  - Les `pkill -f` visent toute la machine, donc aussi le Gradle d'une autre équipe.
  - `bench/selftest.sh:149-165` : 3 ou 4 passes Gradle en série, toutes avec `--rerun` (`:132`) ; une passe sature tous les cœurs exprès (`:157-158`).
  - `bench/test_release_demandee.sh:14` appelle `./gradlew` sans passer par la file.
- Gain : de l'ordre de 1 min par appel (démarrage à froid + attente moyenne de 15 s), soit 8 à 10 min par passage du portail pour 8 à 10 appels (estimation).
- Coût : petit à moyen. Risque connu : la mémoire (15 Go, `PLAN-BANC-FIABLE.md`). Garder la garde des 6 Go libres (`:36-43`) et n'arrêter les démons que si elle est franchie.
- Acceptation : « Deux vérifications à la suite sur la même machine : la seconde démarre tout de suite, sans relancer l'outil de compilation. »
- Test : test shell avec un faux `gradlew` : mémoire large → 0 arrêt de démon entre deux appels (aujourd'hui 2 par appel) ; un appel de 2 s rend la main en moins de 5 s (aujourd'hui jusqu'à 30) ; mémoire courte → les démons sont bien arrêtés.

### 11. [V][T] `ci-rouge.sh` : tout ce qu'il faut pour comprendre un rouge de CI sans ouvrir le journal

- Constat : `bench/ci-rouge.sh:68-80` donne, par test rouge : classe, méthode, durée, **première ligne du message coupée à 400**, lot, rang, trois classes d'avant. Il manque la pile, la sortie du test, l'image et le différentiel des captures, et les tests de `:project-model` (rangés au lot 0, `scripts/ci/shards.py:469`). Les rapports de chaque lot, images comprises, sont pourtant gardés à chaque fois, 3 jours (`.github/workflows/ci.yml:280, 289-293`) : `ci-rouge.sh` ne s'en sert pas. Seul le rapport fusionné n'est gardé qu'en cas d'échec (`:321-327`).
- Gain : un lot de correction part avec la cause, pas avec une phrase ; moins d'allers et retours « rouge de paquet → extrait → discussion du lot ».
- Coût : petit.
- Acceptation : « Le résumé d'une CI rouge donne, pour chaque test tombé : l'erreur, l'endroit du code, les dernières lignes écrites par le test, et le lien de l'image quand il y en a une. »
- Test : test shell avec un résultat de test d'exemple (échec + sortie) : la sortie contient les 15 premières lignes de pile du paquet de l'appli et les 20 dernières lignes de sortie (rouge aujourd'hui).

### 12. [V] Des images fidèles, les dernières avant l'échec, et un zip qui garde d'abord les preuves

- Constat :
  - `bentest/Robot.kt:993-1012` : la capture redessine chaque vue dans une image (`v.draw`), demi-taille : ombres, surfaces et vidéo ne sont pas fidèles ; une erreur rend « faux » sans raison (`:1012`).
  - Une image n'est prise qu'à l'échec (`bentest/Scenarios.kt:238-243`, `Garde.kt:79`, `Oreille.kt:186`) : on voit l'écran d'après, jamais ce qui y a mené.
  - `bentest/RapportZip.kt:17` : 15 Mo, remplis dans l'ordre d'arrivée ; `Robot.kt:468-469` y met tout `captures/` et `sons/` : un zip plein peut laisser dehors les indices d'un échec.
- Gain : une capture ratée dit pourquoi ; un échec montre son histoire.
- Coût : moyen (`Robot.kt`, `RapportZip.kt`). Outil : `PixelCopy` d'Android (copie de ce qui est vraiment affiché), anneau des 5 dernières images en petite taille, vidé à l'échec.
- Acceptation : « À chaque échec, le rapport montre les 5 dernières images d'avant, telles que le téléphone les affichait. Si le zip est plein, ce sont les sons longs qui restent dehors, jamais les preuves d'un échec. »
- Test : `RapportZipTest` : 20 Mo de fichiers dont 3 d'échec → les 3 sont dans le zip et la liste des absents ne nomme que des sons (rouge aujourd'hui selon l'ordre) ; un échec après 8 étapes → 5 images numérotées.
- Lien : à ranger avec R8 (D14, D24), en ajoutant `Robot.kt` et `RapportZip.kt` à sa liste de fichiers, après R7 (qui tient `Robot.kt` avant lui).

### 13. [V] Le son : garder les dernières secondes exactes, et dire à quel endroit du morceau

- Constat :
  - L'écoute juge sur les compteurs du moteur (`bentest/Ecoute.kt:10-16, 90-98` : silence, fondu, saut) ; aucune copie des échantillons de la sortie ; le spectre passe seulement par le micro (`bentest/MicroReel.kt:21-34`, `Spectre.kt:16-20`), donc avec la pièce et le haut-parleur dedans.
  - `bentest/Guet.kt:15` : `maxExtraits = 1` : un seul extrait de 2 s par écoute, le premier ; les anomalies suivantes n'ont pas de son.
  - Les mesures sont datées à l'heure du téléphone (`bentest/Ecoute.kt:282`, `ToutTester.kt:124`, `Epreuves.kt:492`) et la position du séquenceur ne sert que de oui/non (`bentest/Robot.kt:498`) : on ne peut pas dire « le trou est à la mesure 12 ». Sondes toutes les 250 ms au mieux (`bentest/Ecoute.kt:292`).
- Gain : un trou, un saut ou une saturation s'écoute et se situe du premier coup, sans rejouer le morceau ni dépendre du micro ; D11 (« pas de son 3 s après le départ ») se tranche par l'écoute.
- Coût : grand (un lot moteur, un lot robot). Dans le moteur : un anneau de 4 s alloué au départ, rempli dans le rappel audio par simple copie (aucune allocation, aucun verrou, aucun journal : règles du thread audio), figé par un drapeau atomique à l'anomalie et lu par le robot hors du thread audio ; le compteur d'échantillons joués et la position du séquenceur ajoutés à la sonde. La capture du son par le système (lecture de ce que joue l'appli) demande un accord à l'écran à chaque passage : écartée.
- Acceptation : « Quand le robot remarque un trou ou un saut, le rapport contient les 4 secondes exactes de son d'avant et dit à quelle mesure du morceau c'est arrivé. »
- Test : test du moteur sur Linux (`engine/host-tests/`) : un silence injecté à l'échantillon N → l'anneau figé le contient au bon décalage, compteur de travail du rappel inchangé (`cost_count.cpp`) ; test JVM du robot : trois anomalies → trois extraits (rouge aujourd'hui : un).
- Interdit rappelé : ces extraits restent dans le rapport du téléphone, jamais dans git.

### 14. [V] Les erreurs que le robot avale se comptent dans le rapport

- Constat : `runCatching` sans trace : 63 dans `bentest/Scenarios.kt`, 46 dans `Robot.kt`, 22 dans `MoteurSeul.kt`, 20 dans `ScenariosTour10.kt` (comptés par recherche). Les plus gênants :
  - `bentest/Robot.kt:496` (une sonde ratée disparaît),
  - `:438, 440` (carnet illisible = liste vide),
  - `:530` (état du téléphone),
  - `:1012` (capture),
  - `bentest/Epreuves.kt:505`.
- Gain : un vide dans le rapport devient « le robot n'a pas pu mesurer, voici pourquoi », donc classé « robot » et non « appli » : c'est la matière première du lot R2.
- Coût : petit à moyen (une aide `avale("quoi") { … }` qui compte et note, puis les cinq endroits ci-dessus ; le reste au fil des lots).
- Acceptation : « Si le robot rate une de ses propres mesures, la première page du rapport le dit, avec le nombre et la raison. »
- Test : test JVM : la sonde lève une erreur deux fois → le rapport porte « mesures ratées par le robot : 2 (sonde : …) » (rouge aujourd'hui : rien).

### 15. [F] Le robot qui plante ou se bloque moins lui-même (à joindre à R9)

- Constat :
  - `bentest/MicroReel.kt:47` : lecture du micro bloquante ; l'échéance n'est regardée qu'entre deux lectures (`:46`) : un micro muet bloque le robot sans limite.
  - `bentest/Robot.kt:944` ajoute l'écouteur d'images à une fenêtre et `:950` le retire d'une autre référence, erreur avalée : fuite si l'écran a été recréé ; `:931` : le fil des images n'est jamais arrêté.
  - Valeurs forcées (`!!`) : `bentest/ToutTester.kt:234`, `Epreuves.kt:121, 353, 452`, `Ecoute.kt:139`, `MoteurSeul.kt:420-421`, `Scenarios.kt:686-687, 2026`. `first()`/`last()` sur des listes peut-être vides : `MoteurSeul.kt:371, 404, 416`, `Scenarios.kt:1040, 1522, 2592`, `ScenariosTour10.kt:312`, `Ecoute.kt:105-106`.
  - `bentest/Remise.kt` : attentes fixes (`idle(800)` en `:45, 71, 99` ; `awaitGone(…, 2_000)` en `:167, 201`).
- Gain : moins de passages perdus (un passage complet dure près de 20 min, `bentest/Scenarios.kt:2045`) ; une mesure absente devient une ligne « pas mesuré », pas un arrêt.
- Coût : moyen. Après l'entrée de R4a, qui touche aussi `MicroReel.kt`.
- Acceptation : « Si le micro ne répond pas, le robot attend 5 secondes, l'écrit, et continue la suite du passage. »
- Test : test JVM avec un micro de test qui ne rend jamais de données → l'étape finit « pas mesuré : micro muet » en moins de 6 s (aujourd'hui : bloqué) ; une liste de sondes vide → ligne « pas mesuré », pas d'erreur.

### 16. [F] Les listes écrites à la main suivent l'appli toutes seules

- Constat : `bentest/InAppDriver.kt:388` (`PLEIN_ECRAN = setOf("padlive")`), `bentest/Remise.kt:123-143` (`FEUILLES`, les panneaux que le robot sait fermer) et `:176-178` (`FENETRES`, qui ne connaît que `tuto_chooser`) sont des listes écrites à la main. Un panneau neuf dans l'appli = une remise à zéro qui échoue, puis 5 à 8 contrôles qui ratent derrière (le mécanisme de D6).
- Gain : une classe de fautes « robot » disparaît à chaque nouvel écran de l'appli.
- Coût : petit (un test de recensement). À écrire comme une retouche de R5 (D6, même fichier `Remise.kt`), sur le modèle du recensement de R6a ; pas un lot à part.
- Acceptation : « Quand l'appli gagne un nouveau panneau, le robot sait le fermer ; sinon un test rouge le réclame avant la livraison. »
- Test : test JVM qui relève dans les sources de l'appli les noms de panneaux et de fenêtres (les `testTag` des feuilles et dialogues) et exige que chacun soit dans `FEUILLES` ou `FENETRES`, ou dans une liste d'exceptions motivées.

### 17. [T] Deux processus de test en local quand la mémoire le permet

- Constat : `app/build.gradle.kts:164` : 4 processus seulement avec `-Phuman.dir`, sinon un seul ; pas de `forkEvery`. La garde transverse : 766 s sur machine neuve dont 10 min de tests (`ACCELERER.md` § 1.5), sur 4 cœurs.
- Gain : 3 à 4 min par garde transverse ou pré-vol (estimation : 10 min de tests → 6 à 7 à deux processus).
- Coût : petit, mais **après** le point 6 : tant que les attentes dépendent de l'horloge du mur, plus de charge = plus de faux rouges. Mémoire : 2 × 2 Go de tas (3 Go avec le banc audio, `:200`), compatible avec la garde des 6 Go.
- Acceptation : « La garde transverse joue les mêmes 548 tests en moins de 10 minutes. »
- Test : son propre compteur (« 14 classes, 548 tests, N min ») ; trois passages verts de suite avant d'en faire la valeur par défaut.

### 18. [V] Le rapport dit ce que valent ses propres mesures d'images

- Constat : `bentest/Robot.kt:987` : une image est « lente » au-delà de 16,7 ms, quel que soit l'écran, alors que le taux de rafraîchissement est déjà relevé (`:824`). Sur un écran à 120 images par seconde, le seuil devrait être 8,3 ms : la moitié des images lentes passe inaperçue ; à l'inverse, D24 (« Mémoire et images lentes ❌ à chaque rapport ») n'est jamais trié. Fenêtre de mesure : 5 s seulement (`bentest/ToutTester.kt:494`, `Epreuves.kt:463`).
- Gain : D24 se trie par une mesure juste, et la ligne nomme l'écran fautif.
- Coût : petit (seuil = durée d'une image du téléphone). Outil possible : JankStats d'AndroidX (§ 3), qui rattache chaque image lente à l'écran en cours.
- Acceptation : « La ligne “images lentes” dit sur quel écran, combien, et par rapport à la vitesse réelle de l'écran du téléphone. »
- Test : test JVM de la règle : 100 durées de 12 ms → 0 lente à 60 Hz, 100 lentes à 120 Hz (rouge aujourd'hui : 0 dans les deux cas).
- Lien : à mettre dans R8 (D24), pas dans un lot à part.

### 19. [F] Un passage du robot en ordre mélangé, de temps en temps

- Constat : les scénarios de `bentest/Scenarios.kt` et les contrôles de `bentest/ScenariosTour10.kt` se jouent toujours dans le même ordre, sans graine (aucun mélange dans `bentest/` : 0 `shuffle`, vérifié par recherche). Une dépendance entre deux scénarios (un état laissé par le précédent, sujet de `Remise.kt` et de D19) ne se voit donc jamais.
- Gain : les fautes de remise à zéro se trouvent en banc, pas chez Benjamin.
- Coût : petit (option du banc JVM seulement ; sur le téléphone l'ordre reste fixe pour comparer les versions).
- Acceptation : « Le robot donne les mêmes verdicts quel que soit l'ordre de ses tests. »
- Test : `RejeuCarnetsTest` (PLAN-ROBOT § 4) joué avec trois graines écrites dans le carnet : mêmes verdicts ; une graine rouge se rejoue à l'identique.

### 20. [T] Le carnet ne se relit plus en entier à chaque étape

- Constat : `bentest/Carnet.kt:32` : `lines()` relit et redécoupe tout le fichier, plusieurs fois par étape (`:221-308`) : le coût grandit avec le carré du nombre de lignes.
- Gain : un long passage ne ralentit plus en avançant (non mesuré : petit sur un passage court, visible sur un passage de plusieurs milliers de lignes).
- Coût : petit. Garder la liste en mémoire ; l'écriture synchronisée de `:19-29` reste, c'est elle qui survit à un plantage. À faire **après** R1, qui réécrit `lines()`.
- Acceptation : « Le robot va aussi vite à la fin d'un long passage qu'au début. »
- Test : test JVM : un carnet de 5 000 lignes, 100 étapes → une seule lecture du fichier (rouge aujourd'hui : plusieurs par étape).

Deux rappels qui ne sont pas des points : les limites de la CI (`.github/workflows/ci.yml:219-227`, lots à 45 min ; `:588`, émulateur à 50 min) sont au ras de la règle « au plus 50, viser 30 », sujet déjà traité dans `ACCELERER.md` § 1.4 ; et les suites de scripts de `bench/selftest.sh:89-106` tournent en série, mais la plus longue ne fait que 75 s (`test_pre_vol.sh` et ses 6 min n'y sont pas, `:107`) : rien à gagner qui vaille un lot.

## 2. Doublons avec R1 à R9 : rien de reproposé, neuf retouches

Les sujets D1 à D26 du `PLAN-ROBOT.md` ne sont pas repris ci-dessus. Retouches conseillées aux lots prévus ou déjà écrits :

| Lot | Retouche | Raison |
|---|---|---|
| R1 (écrit, pas entré) | Indexer le carnet sur le numéro de version (`versionCode`) et non sur le nom (`versionName`) ; mettre à jour `assets/changelog.txt` (encore « v26 ») | Deux compilations du même nom partagent le carnet : le défaut D1 peut revenir |
| R1 + R4a | À un nouveau passage sous R1, la première ligne du carnet ne change pas : `SuiviVolume` (R4a) ne réécrit pas sa ligne `depart` | Couplage vu à la lecture des deux branches ; à tester ensemble à l'entrée |
| R2 (écrit, pas entré) | Classer par un type (une énumération posée là où l'erreur naît), pas par des mots cherchés dans le message (`Reprise.fauteRobot`, `FAUTES_ROBOT`, table `ANGLAIS`) | Une phrase reformulée change le verdict en silence ; même faiblesse dans `bentest/Remise.kt:113-117` |
| R2 | « Pas pu vérifier » ne doit pas compter comme passé ; `Reprise.messageRetour` n'a pas d'appelant | Un contrôle non fait affiché comme réussi est un faux vert |
| R3 | `bentest/Feux.kt:25-58` classe en cherchant des mots français (« pire bloc vrai », « plus long écart ») : passer les nombres, pas les phrases | Même raison que R2 ; R3 touche déjà ce fichier |
| R4a (écrit, pas entré) | Une veille réglée sur « jamais » (valeur négative) n'est pas contrôlée ; pas de ligne `fin` du volume pour micro, oreille, scénarios, guides ; le cache statique `DERNIERS` survit d'un passage à l'autre | Lu dans la branche |
| R4b | Ajouter à la première page : mémoire libre du téléphone, place libre, ne pas déranger, mode avion, langue, mode sombre | Absents de l'état relevé (`bentest/Robot.kt:640-664, 824-873, 913-926`) ; la police et le mode économie y sont déjà |
| R5 | Y joindre le point 16 (recensement des panneaux que le robot sait fermer) ; prévoir que les points 3 et 5 passent juste après lui | Même fichier `Remise.kt` et même défaut D6 ; `InAppDriver.kt` est à R2 puis R5 |
| R8, R9 | R8 : points 12 et 18 dans le même lot, en ajoutant `Robot.kt` et `RapportZip.kt` à sa liste de fichiers (après R7) ; R9 : y joindre le point 15, après l'entrée de R4a | Mêmes défauts (D14, D24) ; les fichiers manquent aux listes d'aujourd'hui |

À signaler au chef : `EN-COURS.md` ligne 4 dit « paquet bancrejeux + robot-r2 + robot-r4a ENTRÉ », mais à la tête de l'intégration (`0fdbdf9c`) les tests de R2 et de R4a (et ceux de R1) sont absents (`ClassementFauteTest`, `AvantDepartTest`, `VersionUniqueTest`, `CarnetParVersionTest` : 0 fichier). La fiche de cet audit a raison (« pas encore intégrés ») ; la ligne d'`EN-COURS.md` est à corriger.

## 3. Outils libres qui feraient mieux qu'un code maison

Versions relevées le 2026-12-15 sur les dépôts officiels (Maven Central, Google Maven, portail Gradle). (m) = licence citée de mémoire, à confirmer dans `THIRD_PARTY.md` à l'ouverture du lot.

| Outil | Licence | Dernière version | Pour quel point | Avis |
|---|---|---|---|---|
| Extension Gradle « test-retry » | Apache-2.0 (m) | 1.6.6 (2026-09) | 9 | À prendre : relance dans la même tâche, limitable à une liste de classes ; absent du projet |
| Compose `ui-test-junit4`, API v2 | Apache-2.0 (m) | 1.13.1 ; le projet a 1.12.1 (BOM 2026.09.00) | 6 | À étudier : la v2 met les tâches en file jusqu'à l'attente explicite, une seule horloge ; déjà disponible en 1.12.1. Migration par étapes |
| Robolectric | MIT | 4.18.1 ; le projet a 4.17 | 6, 8 | Mise à jour simple, à faire hors paquet (toutes les captures à revérifier) |
| Roborazzi | Apache-2.0 | 1.82.0 ; le projet a 1.76.0 | 11 | Idem ; ses images de différence sont à joindre au résumé de CI |
| JankStats (`androidx.metrics:metrics-performance`) | Apache-2.0 (m) | 1.0.0 | 18 | À prendre à la place du compteur maison de `Robot.kt:937-987` : images lentes rattachées à l'écran |
| Plateforme Android : trace de sortie (`ApplicationExitInfo`), `PixelCopy`, `Thread.getAllStackTraces` | fait partie d'Android | Android 11 (gel), Android 12 (plantage natif) | 4, 12 | À prendre : aucune bibliothèque à ajouter |
| ANR-WatchDog | MIT | 1.4.0 (2019) | 4 | À écarter : plus entretenu ; la trace du système fait mieux |
| ACRA | Apache-2.0 (m) | 5.14.2 | 4 | À écarter : fait pour envoyer des rapports par réseau ; le robot écrit déjà son zip |
| LeakCanary | Apache-2.0 (m) | 2.14 | 15 | Option : seulement dans la variante de test, pour D24 côté mémoire ; pas prioritaire |
| Macrobenchmark, `androidx.tracing`, Perfetto | Apache-2.0 (m) | 1.5.0 / 2.0.5 / 1.0.1 | 18 | Option pour plus tard : mesure le démarrage et les images sur un vrai téléphone, mais demande un ordinateur branché ; hors du robot embarqué |
| Maestro, UI Automator | Apache-2.0 (m) | 2.14.0 / 2.4.1 | (aucun) | À écarter pour remplacer le robot : pilotent de l'extérieur, sans accès au moteur audio ni au carnet ; UI Automator seulement si un jour il faut toucher les réglages du téléphone (R7, grande police) |
| Gradle | Apache-2.0 (m) | 9.9.4 ; le projet a 9.8.1 | 9, 10 | Mise à jour utile : la 9.9 ne rejoue que les tests tombés lors d'une relance ; cache de configuration déjà activé (`gradle.properties:1-4`) |
| ccache / sccache | GPL-3.0+ (m) / Apache-2.0 (m) | 4.14.4 / 0.21.0 | (CI) | Déjà en place en CI (ccache) ; rien à changer. À noter : ccache n'est pas dans `THIRD_PARTY.md` (outil de compilation seulement) |
| Oboe | Apache-2.0 | 1.11.2 ; le projet a 1.11.0 | 13 | Pas de capture de sortie fournie : l'anneau du point 13 reste maison, dans le cœur du moteur. La capture par le système exige un accord à l'écran : écartée |
| Extension de mélange des classes de test | non confirmée | non confirmée | 8, 19 | À écarter : l'option maison `-Pshuffle` existe déjà et suffit |

Rappel de la règle d'or : trois échecs sérieux sur un de ces outils = solution suivante et une ligne dans `DECISIONS.md`.

## 4. Ordre conseillé

1. Tout de suite, lots petits et sans risque pour l'appli : 1, 2, 9, 10, 11 (scripts et CI ; le 9 touche aussi `app/build.gradle.kts` et `gradle/libs.versions.toml`).
2. Avec les lots robot déjà prévus : 16 avec R5, puis 5, puis 3 et 4 (un lot « preuve d'échec ») ; 12 et 18 avec R8 ; 14 après R2 ; 15 avec R9.
3. Banc JVM, un par un et dans cet ordre : 7, 8, 6, puis 17.
4. Plus tard : 13 (moteur), 19, 20.

## 5. Ce qui n'est pas vert

- Aucun gain n'a été chronométré pour cet audit : les minutes et secondes des points 1, 5, 7, 10 et 17 sont des estimations ; seuls les chiffres cités d'`ACCELERER.md` sont mesurés.
- Comptages faits par recherche de texte, non rejoués : environ 135 fichiers avec leur attente maison, 233 fichiers avec `Thread.sleep`, les totaux de `runCatching`. Relecture neuve du 2026-12-15 : 48 références relues dans le code, une douzaine corrigées ; les autres lignes citées n'ont pas été relues une par une.
- Les numéros de ligne des tests instables du point 6 viennent d'une lecture déléguée et n'ont pas été relus un par un. Les dernières versions des outils du § 3 n'ont pas été revérifiées par le relecteur.
- Licences marquées (m) : de mémoire, non relues ce jour. L'option de filtre par classe de « test-retry » est citée de mémoire.
- Les branches R1, R2 et R4a ont été lues par différence, sans être compilées ni jouées.
- Incohérence d'`EN-COURS.md` ligne 4 (§ 2) : signalée, non corrigée (hors de ma liste de fichiers).
- Aucun test rouge n'a été écrit : cet audit ne livre que des phrases d'acceptation et des tests à écrire ; chaque point reste « proposé ».
