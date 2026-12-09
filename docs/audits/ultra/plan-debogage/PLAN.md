# Plan de débogage : aller au plus court vers « ça marche et ça sonne sur le téléphone de Benjamin »

Date : 2026-12-09. Rôle : planificateur (lecture et analyse, aucun code touché). Base lue : tête `dd2979688` de l'intégration.
Demande de Benjamin : « Fait un plan […] pour optimiser au mieux le débogage. Car ça fait 3 semaines et je ne veux pas perdre du temps. »
Sa règle d'automatisation (DECISIONS, 2026-12-09) : « le maximum doit être fait automatiquement, mais sans trop perdre de temps si c'est juste pour automatiser ». Dans ce plan : on n'automatise que ce qui se rembourse avant la fin du débogage.

Résumé pour Benjamin : `POUR-BENJAMIN.md` (12 lignes).

## 0. Le constat en une page

- En trois semaines (depuis le 2026-11-18) : 4 811 commits sur l'intégration, 236 lots avec un coût noté (environ 2 100 $ en somme brute), une douzaine de versions BenStudio Test (v15 à v26).
- Où sont allés ces commits : 2 237 touchent `docs/` (46 %), 1 613 les tests de l'appli, 1 078 l'appli, 144 le robot BenStudio Test, **97 le moteur (2 %)**.
- Or le défaut le plus grave encore ouvert est un défaut de son (V26-10 : jusqu'à 98 % du temps d'un bloc sur Structure, 2 trous, pire qu'en v25), et tous les vrais défauts de son de ces trois semaines (craquements, kick, trous dans 11 styles, latence 92,8 ms, charge) ont été trouvés par Benjamin sur son téléphone, jamais par les sièges IA ni par la CI (`audit-ia-gsm`).
- La seule mesure qui compte, le téléphone de Benjamin, passe aujourd'hui par un robot qui ne juge que 28 % de ses recettes (v26 : 30 sur 107 ; v25 : 12 sur 112) et qui écrit « réussi » pour ce qu'il n'a pas mesuré (V26-02).

Conclusion : on a beaucoup travaillé autour du problème (méthode, tris, testeurs, paquets) et peu dessus. Le plan remet le son et la mesure sur téléphone au centre, et coupe le reste jusqu'à la clôture.

## 1. Diagnostic chiffré : où le temps est parti

Les heures sont des **estimations** bâties sur les mesures citées (elles sont écrites « mesuré » quand c'est le cas). Ce sont des heures de travail ou d'attente de discussions, pas des heures de Benjamin, sauf mention. Limites en fin de section.

### Top 5 des pertes

| # | Perte | Heures estimées (3 semaines) | Preuves |
|---|---|---|---|
| 1 | **Paquets rouges et CI rejouées** | 40 à 55 h de paquets en attente | Mesuré le 8 décembre (`ACCELERER.md` § 1) : 23 CI de paquet, 8 vertes au premier passage (35 %) ; 14 h 07 entre première CI et vert pour 4 h 12 idéales, soit **9 h 55 perdues en un jour** ; 12 lots de correction, 65,65 $ ; chaîne cœur → paquet 13 : plus de 12 h. Le 4 décembre au soir : 8 CI rouges en 5 heures (943, 946, 958, 961, 964, 965, 976, 980). Les 5 et 6 : au moins 6 rouges (1035, 1037, 1039, 1043, 1046, 1047). Cause (`CAUSE-PAQUETS-ROUGES.md`) : des tests transverses que les lots ne lançaient pas, et des lots empilés sur un lot jamais vert. 10 rouges sur 15 tombaient à l'identique en local. |
| 2 | **Robot BenStudio Test non fiable** | 35 à 45 h, dont environ 6 h de Benjamin | 12 versions en une dizaine de jours (v15 à v26), chacune = un lot (5 à 11 $), une compilation, un paquet, une CI, un passage de Benjamin, un tri. Résultat : v25 juge 11 % des recettes, v26 28 % (domino de deux feuilles restées ouvertes : 51 recettes muettes) ; 61 « réussi » sans mesure ; la garde CPU compte 15 « ratés » jamais joués ; FIX-PADLIVE (8 $) annoncé réparé en v19 et en v20, toujours cassé ; un défaut de 306 s imputé à l'appli alors que le banc le causait. L'audit du robot dit « NON en l'état », 3 bloquants. |
| 3 | **Testeurs IA et grands tris** | 25 à 35 h | Tours 10, 12, 14, 15 : pendant chaque vague, rien n'entre dans l'appli. Coûts notés : 44,53 $ (tour 14 tutos), 27,72 $ (tour 15 moitié A), 12,53 $ ; tris : 17,35 $ et 16,18 $. Rendement : 21 % d'écart entre siège et oracle, les sièges n'entendent rien ; le tri du 5 décembre sort 963 clés → 573 défauts → 513 ouverts en 35 lots, liste qui regrossit à chaque tour au lieu de se vider. |
| 4 | **Lots étroits, « bloqué hors liste », « déjà fait », lots refaits** | 15 à 25 h | Fiches F16, F18, F19 : 3 bloqués sur 4 ; F20 : 4 sur 4 ; L21 : 8 sur 10 ; L02 : 0 à réparer sur 4 ; L01-TUTO : 4 corrigés sur 16 pour 25,49 $. Dans le journal du 4 décembre, presque chaque « fini » renvoie 3 à 8 défauts « aux restes », qui redeviennent des lots. L29-TUTO-1 a rejoué tout le groupe Tuto deux fois (environ 3 h 30). Coût par défaut mesuré : 4,6 $ dans un lot de 3, 1,5 $ dans un lot de 14. |
| 5 | **Tests instables (seuil à l'horloge, réseau, téléphone simulé)** | 15 à 20 h | 5 premiers passages rouges sur 15 le 8 décembre, le même test trois fois le même jour (1 h 54 et 8,61 $ pour la seule CI 1084) ; lot d'analyse des instables : 35,27 $, « tenté » ; FIX-P4C 11,95 $ et FIX-CV19B 7,14 $ bloqués sans reproduire ; K puis K2 (bloqué à 8 sur 10) puis K3 à ouvrir ; `master_cpu_budget` retombé en CI 1099 après sa réparation. |

Hors podium, mais réel : **la méthode elle-même, 15 à 20 h**. Messages envoyés à des discussions archivées (5 fois, au moins 3 h 30 mesurées), deux CI jamais lancées (2 h), la même faute de procédure répétée malgré sa ligne dans `ERREURS-PASSEES.md` (déclaration des tests sautés : 5 fois ; titre de la fusion d'entrée : 4 fois ; chemins faux dans une fiche : 4 fois ; chacune coûte une CI, environ 40 min), six documents de méthode en neuf jours, plus de 400 lignes de décisions en trois semaines (jusqu'à 51 par jour), un journal `EN-COURS.md` de 482 lignes que chaque discussion lit en arrivant.

### Ce que ça dit

1. Les pertes 1, 4 et 5 ont déjà leur remède, adopté le 8 décembre (pré-vol de paquet, lots larges, relance unique, registre des instables). Il faut le **tenir**, pas en inventer un autre.
2. Les pertes 2 et 3 n'ont pas de remède en place : c'est là que le plan agit. Le robot se répare d'abord (trois défauts suffisent à rendre le passage lisible), et un test du son sans écran (« Moteur seul ») sort le verdict du son du robot.
3. Le goulot n'est pas le nombre de mains (`ACCELERER.md` : « la limite est dans les fichiers partagés ») : c'est le nombre d'allers-retours jusqu'au téléphone de Benjamin, et ce que chaque aller-retour apprend.

### Limites de ce diagnostic

- Le journal d'avant le 4 décembre est archivé et n'a pas été relu (fiche : « pas plus ») ; pour les semaines 47 et 48, seuls `git log`, `ERREURS-PASSEES.md` et `DECISIONS.md` ont servi.
- La somme des coûts (236 lots, environ 2 100 $) est une addition brute des montants notés dans `EN-COURS.md` ; quelques lots y sont cités deux fois.
- Les durées de CI n'ont pas été remesurées par l'API : elles viennent d'`ACCELERER.md` (8 décembre).
- Les heures du tableau sont des ordres de grandeur ; seules les lignes marquées « mesuré » sont des mesures.

## 2. Plan d'action (10 étapes)

Principe : trois vagues de lots à zones disjointes, trois paquets, **deux versions BenStudio Test** (trois au plus) au lieu de douze. Durées estimées d'après les mesures du 8 décembre (lot large : 1 à 2 h ; pré-vol : 25 min ; CI seule : 36 min).

### Étape 1 : geler et couper (chef, 30 min, tout de suite)

- **But.** Une liste fermée, plus rien qui la regrossit.
- **Quoi.** Liste gelée = les 19 défauts du tri v26 et les restes déjà rangés dans ses lots (R2 : 9 ; son : 5 ; tuto 1 : 13 ; guide : 7 ; synthé, sons, mix, voix : 16 ; coquille : 14) + K3. Les rapports de la vague 15 en cours vont dans une « liste d'après » ; seul un bloquant ou un grave rejoué par un test entre dans la liste gelée.
- **Sortie mesurable.** Un tableau de 7 lignes (lot, zone, nombre de défauts, état) en tête d'`EN-COURS.md` ; une ligne dans `DECISIONS.md`.
- **On arrête.** Les tours de sièges IA (après la vague 15, plus aucun avant la clôture), les grands tris, les lots de captures périmées (une seule fois, à la clôture), les documents de méthode.

### Étape 2 : lot R2, le robot dit vrai (zone `bentest`, 2 à 3 h)

- **But.** Qu'un passage de 20 minutes de Benjamin juge au moins 90 % des recettes.
- **Quoi, dans l'ordre.** V26-01 (les feuilles restées ouvertes se ferment avant la recette suivante), V26-02 (le carnet n'écrit jamais « réussi » sans mesure : une ligne dans `Carnet.kt`), V26-03 (la garde CPU compte à part, elle ne transforme plus une recette en « ratée »). Puis V26-04 à 09, tranchés par un test rouge : faute de l'appli → défaut passé au lot de sa zone ; scénario bancal → **supprimé**, pas réparé (Benjamin : « Les scénarios qui ont des problèmes, supprime-les, pas besoin de les réparer »).
- **Fichiers.** `Remise.kt`, `InAppDriver.kt`, `RecetteReprise.kt`, `Carnet.kt`, `Garde.kt`, `Feux.kt` et leurs tests.
- **Sortie mesurable.** Le rejeu du carnet v26 sur Linux donne : non mesurés ≤ 10 %, zéro « réussi » sans mesure, la garde CPU dans sa propre ligne ; `scripts/bench/selftest.sh` vert.
- **On arrête.** Les versions du robot « pour voir » : plus de version tant que ces trois chiffres ne sont pas tenus sur Linux.

### Étape 3 : lot « Moteur seul » (zone `bentest`, fichiers neufs, + `engine/bench` en lecture ; 3 à 5 h)

L'idée de Benjamin, retenue par le chef. Presque tout existe déjà : il s'agit d'assembler, pas d'inventer.

- **But.** Un verdict sur le son en 3 minutes, sans écran, sans robot, comparable d'une version à l'autre et entre Linux et le téléphone.
- **Morceaux fixes.** Trois fichiers de commandes figés dans le dépôt, un par style où V26-10 est tombé, écrits par le générateur de l'appli avec le kit de base seulement (ni pack, ni chanson de Benjamin, aucun audio dans git). Même format que celui que `ps_live` rejoue déjà (`engine/bench/ps_live.cpp`, commandes enregistrées par `LiveSongRecorder`).
- **Sur le téléphone.** Une entrée « Moteur seul » dans « Autres tests » : aucun écran de l'appli ouvert, les commandes vont droit au moteur, 40 s par morceau. Elle lit ce que le moteur donne déjà : coupures (`xruns`), charge du pire bloc et charge moyenne (`cpuLoad`), niveau de crête, valeur non finie ; puis une mesure de latence aller-retour (mesure seule : la réparation reste arrêtée, voir étape 9) et une écoute au micro des trous (brique d'« Écoute au micro »). Un seul bouton, un écran de résultat à feux (seuils de `Feux.kt` : vert sous 50 %, rouge au-dessus de 80 %).
- **Comparer.** Une ligne par passage dans le rapport : version, morceau, coupures, pire bloc, moyenne, crête, latence ; l'écran montre « version d'avant → cette version ». Sur Linux, les mêmes trois morceaux passent par `ps_live` et un petit fichier de référence (des chiffres, pas de son) garde la dernière valeur.
- **Ce que ça tranche tout de suite.** V26-10 tombe « sur l'écran Structure ». Si « Moteur seul » est vert sur le même morceau et que Structure est rouge, la faute est dans l'écran (ou ses commandes vers le moteur), pas dans le calcul du son : le lot son sait où chercher sans tâtonner.
- **Sortie mesurable.** Test Linux : les trois morceaux rejoués deux fois donnent le même nombre de commandes et un niveau égal à 0,1 dB près ; sur téléphone : trois lignes dans le rapport, lues par Benjamin en moins de 3 minutes.
- **Automatiser, oui ou non.** Oui : un lot de 3 à 5 h remplace, pour le son, un passage complet (version + 20 min à 1 h de robot + tri) à chaque essai ; remboursé au premier usage. Non pour le reste : pas de nouveau job de CI, pas de tableau de bord, pas de courbes ; le côté Linux réutilise `ps_live` tel quel.
- **On arrête.** De demander au robot de juger le son (c'est la garde CPU qui a coupé 15 recettes en v26).

### Étape 4 : lot K3, plus aucun seuil à l'horloge (zone `engine/host-tests`, 2 à 3 h)

- **But.** Qu'un rouge de CI veuille toujours dire « vraie faute ».
- **Quoi.** `moteur_v21_loadburst` et `charge_silent_strips_stay_in_budget` passent au compteur de travail (`cost_ratio.h`, comme le lot K) ; `master_cpu_budget`, retombé en CI 1099, y repasse ; K2 (8 sur 10) se ferme dans K3.
- **Sortie mesurable.** Aucune comparaison à une durée d'horloge dans `engine/host-tests` ; 20 rejeux verts de suite de chaque test du registre, sur une machine chargée.
- **On arrête.** Les lots d'analyse des instables (35 $ pour « tenté ») : un test au registre se convertit au compteur de travail ou se réécrit, dans un lot de 2 h, sans enquête.

**Paquet 1 = R2 + « Moteur seul » + K3** (zones disjointes : fichiers `bentest` distincts, `host-tests`). Pré-vol, une CI. Estimé : une demi-journée du premier lot au vert.

### Étape 5 : BenStudio Test v27, « version de mesure » (sur le « go » de Benjamin ; 30 min de son temps)

- **But.** La première mesure propre : le son sans écran, et un passage de robot lisible.
- **Quand.** Dès que le paquet 1 est entré et que la CI de l'intégration est verte. On n'attend pas le lot son : c'est v27 qui lui dit où chercher.
- **Ce que Benjamin fait.** « Moteur seul » (3 min), « Essai éclair » (5 min), puis le robot, téléphone posé (20 min). Un seul rapport.
- **Sortie mesurable.** Trois lignes « Moteur seul » sur le vrai téléphone ; robot : non mesurés ≤ 10 %.
- **On arrête.** Les versions à la chaîne (v24, v25, v26 en 24 h) : une version ne part que si elle apporte une mesure qu'on n'a pas.

### Étape 6 : lot son (zone `engine` cœur ; mesure : demi-journée ; réparation : demi-journée à un jour, incertain)

- **But.** Zéro trou, pire bloc sous 70 % sur les trois morceaux, sur le téléphone.
- **Quoi.** D'abord mesurer, dès le premier jour, sans attendre v27 : `scripts/live-bench.sh` sur les trois styles et les trois morceaux fixes dans `ps_live`, pour voir quelle partie du moteur prend le temps du bloc (rouge si pire bloc > 70 %, comme le tri v26 le demande). Puis réparer selon ce que v27 dit (moteur ou écran Structure). V26-15 et V26-17 : après R2, qui dit si c'est le robot ; T12-05 et T12-71 dans le même lot.
- **Fichiers.** `Engine.cpp`, `Mixer.cpp`, `Effects.cpp`, `Sequencer.h` ; si v27 accuse l'écran : le fichier de l'écran Structure passe du lot coquille au lot son, par la fiche.
- **Sortie mesurable.** Linux : coût relatif des trois morceaux en baisse, chiffre écrit avant et après ; `scripts/host-tests.sh` vert ; téléphone (v28) : pire bloc ≤ 70 %, 0 coupure, deux passages de suite.
- **On arrête.** De corriger le son « à l'aveugle » puis d'attendre le robot : chaque essai passe par les trois morceaux fixes.
- **Règles du thread audio** (CLAUDE.md) : inchangées, non négociables.

### Étape 7 : trois lots d'appli larges, côte à côte (2 h chacun environ)

- **But.** Vider la liste gelée côté écrans pendant que le son se mesure.
- **Lots et zones** (tri v26, § 2) : **guide** (7 défauts, `guide/*`, `ui/DoneBar.kt`) ; **coquille et écrans** (14, `ui/AppRoot.kt`, `onboarding/Welcome.kt`, `session/SessionScreen.kt`) ; **synthé, sons, mix, voix** (16, `library/SoundShelfBrowser.kt`, `synth/`, `mixer/`, `record/`, `audiotracks/`). V26-18 va au lot coquille (sa feuille vit dans `AppRoot.kt`).
- **Méthode.** Fiche à la zone entière ; première étape : le test rouge de chaque défaut, vert d'emblée = « déjà fait » ; garde transverse avant « fini ».
- **Sortie mesurable.** Par lot : nombre de défauts « rouge puis vert », « déjà fait » (test en preuve), « tenté » ; zéro « bloqué hors liste ».
- **On arrête.** Les lots de moins de 6 défauts, sauf K3 et le lot son, et les « restes » renvoyés de lot en lot : un défaut qui sort de la zone se note une fois dans la liste d'après, il ne rouvre pas un lot.

**Paquet 2 = guide + coquille + son (mesure et premier correctif)**, puis **paquet 3 = synthé + tuto 1 + son (suite)**.

### Étape 8 : lot tuto 1, seul sur sa zone (13 défauts ; 2 à 3 h)

- **But.** Les deux graves du tuto (V26-11 : la carte du kit qui ne vient pas, troisième passage de suite ; V26-14 : le « Drop » absent) et T12-06 à 16.
- **Fichiers.** `tuto/TutoPanel.kt`, `TutoController.kt`, `TutoReadability.kt`, `TutoResume.kt`, `rhythm/RhythmScreen.kt`.
- **Sortie mesurable.** `scripts/bench/tuto-sweep.sh` : 0 chapitre bloqué, 0 grave neuf, joué **une** fois, sur la tête fusionnée du paquet 3.
- **On arrête.** Tuto 2 et la suite : dans la liste d'après, sauf demande de Benjamin.

### Étape 9 : BenStudio Test v28, « version candidate » (sur le « go » ; 45 min de son temps)

- **But.** Constater sur le téléphone ce qui est « tenté ».
- **Contenu.** Les trois paquets, CI complète verte sur la tête de l'intégration, relecture des valeurs attendues.
- **Ce que Benjamin fait.** « Moteur seul » (3 min), « Essai éclair » (5 min), « Questions à l'oreille » (10 min), le robot (20 min), puis il joue librement un quart d'heure.
- **Question posée à ce moment, pas avant** (une seule, numérotée) : la latence. « Moteur seul » aura donné deux séries de chiffres ; Benjamin dit s'il donne son « go » au lot F (« La latence tu stop ça attendra que j'ai fais tout les scénario pour avoir plus de data »).
- **Ses retours** : rangés dans `docs/RETOURS.md`, puis **un seul** paquet de corrections ; les graves d'abord, le reste dans la liste d'après.
- **On arrête.** Plus de trois versions pour cette clôture : si v29 ne tient pas le critère du son, on s'arrête et on lui montre les chiffres (voir § 4).

### Étape 10 : clôture (une demi-journée)

- **Quoi.** Sur la dernière version : « Tout tester » (1 h, téléphone posé) et « Écoute au micro » (5 min) ; captures périmées réenregistrées une seule fois ; trois CI vertes de suite sur l'intégration ; `PROGRESS.md` et la liste d'après à jour ; un seul point de méthode (ce qui a tenu, ce qui a coûté).
- **Sortie mesurable.** Le critère d'arrêt du § 4, ligne par ligne.
- **On arrête.** Le débogage. La liste d'après devient le plan de la phase suivante, triée par Benjamin.

### Calendrier estimé

| Jour | Discussions (3) | Paquet | Benjamin |
|---|---|---|---|
| J1 matin | R2, « Moteur seul », K3 | paquet 1 en CI l'après-midi | rien |
| J1 après-midi | son (mesure Linux), guide, coquille | paquet 2 | « go » v27, puis 30 min de test |
| J2 | son (réparation), synthé, tuto 1 | paquet 3 | rien |
| J3 | corrections du paquet 3 s'il rougit | CI de l'intégration | « go » v28, 45 min de test, question latence |
| J4 | un paquet de corrections de ses retours | clôture | « Tout tester », verdict |

Quatre jours si chaque paquet est vert au premier ou au deuxième passage. Le 8 décembre, avant le pré-vol, c'était 35 % au premier passage : le premier paquet joué ainsi dira si le pré-vol tient. Si un paquet met plus de 2 h entre sa première CI et son vert, le chef le dit en une ligne et relit son pré-vol avant le paquet suivant.

### Quand appeler Benjamin (cinq fois, pas une de plus)

1. « Go » pour compiler v27. 2. Tester v27 (30 min). 3. « Go » pour v28, avec la question sur la latence. 4. Tester v28 (45 min). 5. Le verdict de clôture.
Entre-temps : rien (« News uniquement quand je t'en demande »), sauf un morceau produit à lui faire écouter.

## 3. Méthode allégée (propositions ; rien n'est changé dans `CLAUDE.md`)

### À garder tel quel (ça protège, preuve dans `ACCELERER.md` § 2)

CI complète verte avant toute entrée ; portail ; rouge puis vert sur un test ciblé ; relecture neuve ; un fichier = un seul lot ; pré-vol de paquet ; garde transverse ; relance unique d'un rouge ; balayage du robot avant toute entrée du tuto ; trois discussions ; règles du thread audio ; jamais de compilation sans le « go ».

### À simplifier ou à suspendre jusqu'à la clôture

| Règle d'aujourd'hui | Ce qu'elle coûte (preuve) | Proposition |
|---|---|---|
| Tours de sièges IA | Perte n° 3 : 25 à 35 h, entrées gelées pendant chaque vague, 21 % d'écart avec l'oracle, aucun défaut de son trouvé | Suspendus jusqu'à la clôture. Le robot réparé, « Moteur seul » et Benjamin suffisent. Un tour de contrôle après, seulement si Benjamin le demande. |
| « Au-dessus de 2 $ par défaut : une ligne dans DECISIONS et la taille des lots change » | 228 coûts notés sur 236 dépassent 2 $ ; 28 lignes « au-dessus de 2 » en trois semaines ; la règle sonne à chaque lot, donc elle ne dit plus rien | Un seul seuil utile : coût par défaut réparé au-dessus de 5 $, ou lot au-dessus de 20 $ → une ligne. Le coût reste noté à la fermeture. |
| `EN-COURS.md` en journal minute par minute | 482 lignes, lues par chaque discussion à l'arrivée (236 lots) | Un tableau de 30 lignes au plus : discussions ouvertes, paquets en CI, file, « pas vert ». Le journal part en archive à chaque entrée de paquet, pas chaque matin. |
| Une ligne dans `DECISIONS.md` pour tout | Plus de 400 lignes en trois semaines, jusqu'à 51 par jour ; fichier de 726 Ko | N'y écrire que ce qui change une règle, un choix de Benjamin ou l'ordre du plan. Le reste est déjà dans `git log` et `EN-COURS.md`. |
| Une ligne dans `ERREURS-PASSEES.md` avec « garde-fou : règle seulement » | La même faute revient malgré sa ligne : tests sautés non déclarés 5 fois, titre de fusion 4 fois, chemins de fiche faux 4 fois ; 13 CI perdues, environ 9 h | Ces trois contrôles entrent dans le pré-vol (un script d'une heure, remboursé au deuxième oubli). Pour toute autre erreur : une ligne seulement si elle peut se vérifier par une commande. |
| « Hors de sa liste de fichiers : bloqué, le chef réécrit la fiche » | F20 : 4 bloqués sur 4 ; L21 : 8 sur 10 ; des « restes » qui refont des lots | Fiche à la zone entière (déjà adopté). En plus : un fichier voisin, libre selon `lots-ouverts.sh`, peut être touché pour 20 lignes au plus, noté dans le « fini ». |
| Audit de la méthode à chaque fin de tour | Six documents de méthode en neuf jours, celui-ci compris | Un seul point de méthode, à la clôture. D'ici là : tenir les règles du 8 décembre. |
| Lots de captures périmées en cours de route | Lots à 8,95 $ et 15,99 $, et les captures se périment de nouveau au paquet suivant (154, puis 11, puis 13) | Une seule passe, à la clôture. D'ici là, le nombre de périmées se note, c'est tout. |
| Versions BenStudio Test à chaque réparation du robot | Perte n° 2 : 12 versions, dont plusieurs n'ont rien appris | Une version = une mesure qu'on n'a pas. Deux prévues, trois au plus. |
| « Quick checks » devant les autres jobs | 5 à 7 min par CI, 0 échec en 50 CI | Ne rien changer maintenant : le lot coûterait sa propre CI (environ 1 h 30) pour gagner 40 min sur les six CI qui restent. À faire après la clôture, pour la suite du projet. |
| 54 269 fichiers et 164 Mo sous `docs/audits` | Chaque machine neuve les clone | Archiver hors de l'intégration à la clôture, pas avant (ce serait un chantier de plus). |

### Automatiser ou pas (règle de Benjamin du 2026-12-09)

| Oui, ça se rembourse avant la fin | Non, pas maintenant |
|---|---|
| « Moteur seul » (étape 3) | Un job de CI pour « Moteur seul » |
| Les trois contrôles de procédure dans le pré-vol | Le lot « vitesse » de la CI (durées, « Quick checks ») |
| Rejeu du carnet v26 comme test du robot (étape 2) | Réparer les scénarios bancals du robot : on les supprime |
| | Un outil de suivi des coûts ou des heures : le tableau de 30 lignes suffit |

## 4. Critère d'arrêt : quand dire « c'est fini, on passe à la suite »

Les cinq lignes doivent être vraies sur la même version, installée sur le téléphone de Benjamin :

1. **Son.** « Moteur seul », les trois morceaux, deux passages de suite : 0 coupure, pire bloc ≤ 70 %, aucune valeur non finie. « Écoute au micro » : aucun trou.
2. **Robot.** Un passage complet : non mesurés ≤ 10 %, zéro « réussi » sans mesure, 0 raté classé bloquant ou grave.
3. **Liste gelée.** 0 bloquant et 0 grave ouverts ; les moyens et les gênes qui restent sont dans la liste d'après, que Benjamin a vue.
4. **CI.** Trois CI complètes vertes de suite sur l'intégration, sans relance ; aucun test du registre des instables retombé.
5. **Benjamin.** Après « Essai éclair », « Questions à l'oreille » et un quart d'heure de jeu libre, il dit oui.

Garde-temps, pour ne pas refaire trois semaines : si la ligne 1 n'est pas tenue à la troisième version (v29), on arrête de corriger et on lui pose une question numérotée, chiffres de « Moteur seul » à l'appui (continuer sur le son seul, ou accepter l'état et passer à la suite). Même chose si un même lot revient rouge deux fois : une ligne au chef, qui le dit à Benjamin.

## 5. Ce qui n'est pas vert aujourd'hui

- Son : V26-10 (jusqu'à 98 % d'un bloc sur Structure, 2 trous), V26-15 et V26-17 à trancher.
- Robot v26 : 57 % de recettes non mesurées, « réussi » sans mesure, garde CPU qui coupe 15 recettes.
- Instables ouverts : `master_cpu_budget`, `moteur_v21_loadburst`, `charge_silent_strips_stay_in_budget`, `BenchTutoAmeneeKitOfferTest` ; K2 bloqué à 8 sur 10.
- Tuto et guide : V26-11 et V26-12 ratent pour le troisième passage de suite.
- Captures : 13 périmées au paquet v26.
- Latence : lot F mis de côté, attend le « go » de Benjamin.
- Ce plan : toutes les durées de la partie 2 sont des estimations ; rien n'a été essayé.
