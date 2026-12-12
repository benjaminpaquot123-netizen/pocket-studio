# Plan d'action de la reprise (2026-12-12)

Demande de Benjamin (2026-12-12) : « Maintenant prévois un plan d'action … à la reprise du boulot je serai full quotat
donc on peut ouvrir autant de conversation que possible pour que ça aille vite mais tout en gardant en ligne de vue les
audit pour bien travailler ».

Ce fichier est une **proposition**. Il ne change aucune règle : tout chiffre neuf (plafond, quota) ne vaut qu'une fois
écrit, daté, par le chef dans `docs/REGLES-CHEF.md`. Rien ne démarre sans le mot de reprise de Benjamin.
Sources : `REGLES-CHEF.md`, `EN-COURS.md`, `PLAN-ROBOT.md`, `ACCELERER.md` (§ 1.3 à 1.5), `CAUSE-PAQUETS-ROUGES.md`,
`ERREURS-PASSEES.md`, `INSTABLES.md`, `METHODE-AUDIT-COMPLET.md`, `V29-TRI.md`, `tri-tour16/TRI.md`, `docs/RETOURS.md`,
`docs/PROMESSES.md`, `docs/PLAN-REPRISE.md`, `docs/DECISIONS.md`.

## 1. Tout le travail ouvert

| N° | Travail | Taille | Source | État |
|---|---|---|---|---|
| A | CI complète de l'intégration (la dernière branche rangée l'a été en `[skip ci]`) | 1 CI | DECISIONS 2026-12-12 | à lancer en premier |
| B | Réglages 2 à 5 de la méthode + garde du marbre (avec le premier lot banc) | 4 lots banc, à la file | REGLES-CHEF « Réglages de la méthode » | attend la reprise |
| C | Paquet 20 : COQUILLE-7, RESTES-4, MOTEUR-CHARGE-2 (les trois « fini ») | pré-vol + 1 CI | EN-COURS | attend B (choix 1A) |
| D | TUTO-8 : 7 bloquants et graves uniques du tour 16 | 1 lot, zone tuto | `tri-tour16/TRI.md` | attend B (choix 1A) |
| E | Robot BenStudio Test : 25 défauts D1 à D25 | 11 lots (R1, R2, R3, R4a, R4b, R5, R6a, R6b, R7, R8, R9) | PLAN-ROBOT | aucun lot ouvert |
| F | Instables restants : 5 tests ou familles (mon compte sur le registre), plus `moteur_v21_loadburst` à passer au compteur de travail | 2 lots banc (dont 1 en zone tuto) | INSTABLES, PROMESSES l. 93 | à ouvrir |
| G | Tri v29, côté appli (préfixe « v29- ») : moteur v29-A4, v29-B1 et pistes v29-H1 à H3 (v29-A1 à A3 sont « tentés » par MOTEUR-CHARGE-2, à constater), fluidité et mémoire (v29-C1 à C3), export vidéo (v29-D1, v29-D2, à confirmer), vrais bugs probables (v29-G4 : 3 défauts) | 3 ou 4 lots après un nouveau tri | V29-TRI, EN-COURS | attend un rapport fiable |
| H | À trier côté appli depuis le plan robot : CMA-89, voie audio rapide refusée, « Moteur seul » à revoir sur deux styles ; D24 seulement si R8 le trouve vert d'emblée | dans G | PLAN-ROBOT « à trier » | attend |
| I | Restes bloqués : CMA-62, DIALOG-126, SONS-01 ; GUIDE-2 à réécrire ; recette « dnb break » | 1 lot de restes | EN-COURS | attend |
| J | Lot CAPTURES (124 captures périmées au dernier compte, paquet 17), puis T5 (captures bloquantes) | 1 lot + 1 lot banc | EN-COURS, REGLES-CHEF | attend |
| K | Suite du méta-audit 3 : EN-COURS en une page (Q3), découpe de `AppRoot.kt` et de `RhythmViewModel.kt` (V8, un lot par fichier), T2 à T4, Q2 (chef à mémoire courte) | 5 ou 6 lots | REGLES-CHEF, PROMESSES l. 107 | attend B |
| L | Retours d'écran non faits : grand vide sous « Simple ou Pro ? » (2026-11-14) ; studio qui apparaît une demi-seconde avant l'accueil (2026-11-21) | dans un lot coquille | RETOURS | à faire |
| M | Retours de son non faits : pop (kick, mélodie), ligne acid absente d'un style, kicks et styles des écoutes de novembre ; pages d'écoute promises ; second dépôt privé pour les sons (geste de Benjamin) | chantier des sons | RETOURS, PROMESSES | **en pause depuis 2026-11-28** : seulement sur un mot de Benjamin |
| N | Promesses de suivi : BenStudio Test à un seul menu, compteur clair et « Retester », scénarios ciblés après le rapport complet, catalogue de scénarios à agrandir, avant-après MP3 du moteur allégé, contrôles de recette joués par le robot plutôt qu'à la main | dans E, C et la boucle du § 4 | PROMESSES l. 7 à 13, 82, 89, 104 ; RETOURS 2026-12-09 | attend |
| N2 | Cases anciennes à fermer ou à ranger par le chef : tours de testeurs 12 et 15, série 2 du tuto, « relancer le même audit que le premier », rapport du 2026-11-21 | 1 passage de tri docs | PROMESSES l. 53, 90, 94 ; RETOURS | à trier |
| O | Idée gardée : potards MIDI assignés selon l'écran (2026-10-22) | 1 lot | RETOURS | après tout le reste |
| P | Étapes E2, G, H, I, I2, J (gel, APK d'audit, Audit, Play Store, fin) | hors de ce plan | PLAN-REPRISE | après tout le reste, sur demande |

Issues GitHub ouvertes : **aucune** (vu le 2026-12-12). Seule entrée ouverte : la PR de test n° 60 du tour 9, à ne pas
fusionner. Total à lancer sans attendre de nouvelle décision : environ **30 lots** (B 4, D 1, E 11, F 2, I 1, J 2,
K 5 ou 6, G 3 ou 4), plus les lots de correction.

## 2. Combien de discussions en même temps

**Proposition : 6 discussions au travail au plus, en plus du chef, atteintes en deux marches (4 au plus pendant les
réglages, puis 6). 8 seulement si deux mesures sont vertes. Pas 10.**

Règle en vigueur que cette proposition change, et que seul Benjamin lève (REGLES-CHEF, 2026-12-11 et choix 1A) : « une
seule discussion au travail en plus du chef », et les réglages « un lot banc à la fois par une discussion neuve (c'est
alors la seule discussion au travail) ». Sans réponse « oui » à la question 1 du § 5, les vagues 1 à 4 se font avec la
seule colonne « Banc et CI », et le robot commence à la vague 5.

Ce qui borne, du plus dur au plus souple :

1. **Les fichiers.** Un fichier = un seul lot ouvert, et un fichier d'un paquet pas encore entré compte comme ouvert.
   Le travail ne se découpe qu'en **sept couloirs** qui ne se touchent pas : banc et CI (1 lot à la fois, règle
   écrite) ; robot BenStudio Test (2, parfois 3 : tableau du § 3) ; tuto (1, zone unique) ; moteur (1, une équipe à la
   fois) ; coquille et écrans (1, tant que `AppRoot.kt` et `RhythmViewModel.kt` ne sont pas découpés : huit gênes sur
   douze passaient par eux, ACCELERER § 1.5) ; docs et méthode (1) ; sons (1, en pause). Somme hors sons : 7 à 8.
   Dix discussions voudraient dix couloirs : ils n'existent pas, les deux de trop se marcheraient dessus.
2. **Les paquets et la CI.** Trois lots par paquet, une CI par paquet, médiane verte de 34 min (25 visées après le
   réglage 5). Une CI seule n'attend pas ; à trois CI en même temps, chaque job attend 6 à 7,5 min (mesuré, ACCELERER
   § 1.5). Six discussions finissent environ deux paquets par heure : deux CI de front, jamais plus de trois.
3. **Le chef.** Chaque « fini » le réveille (archiver, cocher, ouvrir le suivant) ; un réveil à froid coûte 1,23 $ et
   le chef a déjà coûté 12 264 $ au total. Au-delà de 6, les réveils se chevauchent et la file s'écrit moins bien.
4. **Les machines neuves.** Maven Central refuse (429) au-delà de deux machines neuves à la fois : on ouvre **deux par
   deux**, la paire suivante quand la première a fini sa première compilation.

Les marches : **4 au plus** pendant les réglages 2 à 5 (un lot banc + deux ou trois lots robot, zone à part) ; **6**
dès que le réglage 5 est entré (entrée de paquet par un seul script, CI plus courte). On monte seulement si la marche
précédente a tenu : aucun paquet rouge sur un test transverse, aucun fichier touché par deux lots.
Passage à **8** : seulement après la découpe de `AppRoot.kt` et de `RhythmViewModel.kt` (deux couloirs d'écrans au lieu
d'un) et si l'attente des jobs de CI reste sous 8 min.

**Plafond de quota proposé** (mes estimations, à partir des coûts mesurés : lots récents 4 à 17 $, médiane vers 7 $ ;
2,82 $ par défaut réparé ; réveil du chef 1,23 $) :

- par lot : 10 $, ou 3 $ × le nombre de défauts de la fiche si c'est plus (règle déjà écrite, à l'essai sur les dix
  premiers lots : au-dessus, le lot rend la main) ;
- par vague de 6 lots : 60 $ de lots + 20 $ de chef = **80 $** ;
- par jour : **250 $** (trois vagues et leurs corrections) ;
- tout le plan, hors sons et hors Audit : de l'ordre de 400 à 600 $ (30 lots à 8 $, corrections, chef). Non mesuré.

À 80 % du plafond d'une vague ou d'un jour : on n'ouvre plus rien, on finit et on range ce qui est commencé, le lot le
plus cher reçoit « rends la main », et le chef écrit une ligne dans `DECISIONS.md`. Deux lots de suite au-dessus de
10 $ dans un même couloir : ses lots suivants se taillent plus petits. Trois jours de suite au plafond : question à
Benjamin, pas de relèvement tout seul.

## 3. L'ordre, vague par vague

Une vague = les lots ouverts ensemble. Dès qu'un lot dit « fini », le chef ouvre le suivant de la file dont les
fichiers sont libres (PLAN-TOUR-10 § 8.1, point 1) : les vagues ci-dessous donnent l'ordre, pas des rendez-vous.

| Vague | Banc et CI (1) | Robot (2 ou 3) | Appli et tuto | Découpes | Paquets et CI |
|---|---|---|---|---|---|
| 0 | CI complète de l'intégration (travail A) | | | | verte, ou réparée avant tout le reste |
| 1 (3 disc.) | Réglage 2 (+ garde du marbre) | R1, R4a | | | banc seul ; robot A = R1, R4a |
| 2 (4 disc.) | Réglage 3 | R2, R4b, R8 | | | banc seul ; robot B = R2, R4b, R8 |
| 3 (3 disc.) | Réglage 4 | R3, R6a | | | banc seul ; robot C = R3, R6a |
| 4 (3 disc.) | Réglage 5 | R5, R6b | | | banc seul ; robot D = R5, R6b |
| 5 (6 disc.) | EN-COURS en une page (Q3, touche « Quick checks ») | R7, R9 | **Paquet 20** (pré-vol et CI par le chef) ; **TUTO-8** ; restes (I) | `RhythmViewModel.kt` | paquet 20 ; robot E = R7, R9 ; tuto seul après balayage |
| 6 (4 disc.) | Instables (lot 1) | preuve avant envoi (PLAN-ROBOT § 4) | lot CAPTURES | `AppRoot.kt`, après l'entrée du paquet 20 | appli = restes + découpes ; **BenStudio Test v34 sur le « go » de Benjamin** |
| 7 (3 disc.) | Instables (lot 2, zone tuto), T2 | | retours d'écran (L), après la découpe d'`AppRoot.kt` | | Benjamin teste ; tri du rapport |
| 8 (jusqu'à 6) | T3, T4, T5 | scénarios ciblés (N) | lots G par zone (moteur, export, écrans) | | un paquet par trois lots, boucle du § 4 |

Ce qui attend quoi :

- **B avant C et D** : choix 1A de Benjamin, respecté (paquet 20 et TUTO-8 en vague 5, après l'entrée du réglage 5).
  Lancer le robot pendant les réglages demande son « oui » (question 1 du § 5) ; sinon il commence à la vague 5.
- **Banc et robot** : un lot R ne touche ni `scripts/bench/garde-classes.txt` ni `scripts/ci/shards.py` (fichiers du
  couloir banc) : il donne ses classes de test neuves dans son « fini », le chef les fait entrer par le lot banc suivant.
- **R4b** dépend du carnet refait par R1 (durée de D2) : il part après l'entrée du paquet A.
- **Le moteur** : aucun lot moteur neuf avant l'entrée du paquet 20 (MOTEUR-CHARGE-2 y est).
- **Les découpes** : chacune gèle son fichier. La fiche de TUTO-8 et celle des restes interdisent le fichier en cours
  de découpe ; si TUTO-8 en a besoin, la découpe attend TUTO-8. `AppRoot.kt` ne se découpe qu'après l'entrée du paquet 20
  (COQUILLE-7 le touche sans doute).
- **TUTO-8** : entre seul, après `scripts/bench/tuto-sweep.sh` (0 chapitre bloqué, 0 grave neuf).
- **Lots G** : aucun avant un rapport BenStudio Test fait par le robot réparé (§ 4). v29-D1 et v29-D2 se rejouent d'abord.
- **R8 vert d'emblée** = défaut de l'appli : il passe au tri appli, pas au robot.
- **Rien n'entre** pendant qu'un tri est en cours sur le commit que ce tri lit.

Tableau « fichier → lot » du robot (zone `bentest`, d'après PLAN-ROBOT ; chaque fichier se suit de gauche à droite, le
lot suivant ne part qu'après l'entrée du paquet du précédent) :

| Fichier | Ordre des lots |
|---|---|
| `Recette.kt`, `BenTestActivity.kt`, `Carnet.kt` | R1 |
| `Robot.kt` | R1 → R7 |
| `Rapport.kt` | R1 → R3 |
| `Reprise.kt` | R2 |
| `RecetteRobot.kt` | R2 → R6a → R6b |
| `InAppDriver.kt` | R2 → R5 |
| `Feux.kt` | R3 |
| `ScenariosTour10.kt` | R3 → R5 → R7 |
| `EssaiEclair.kt`, `MicroReel.kt` | R4a |
| `ToutTester.kt` | R4a → R8 |
| `Scenarios.kt` | R4b → R5 |
| `Remise.kt` | R5 |
| `ScenariosV19.kt` | R7 |
| `Tour10BenTestTest.kt` | R3 → R7 |
| `Epreuves.kt` | R8 → R9 |
| tests de R6 (`RecetteVraieAppliTest.kt`, `RecettesElementsTest.kt`) | R6a → R6b |
| autres fichiers de R9 | à lister par le chef : R9 part seul si un doute reste |

Les autres fichiers de tests des lots R n'appartiennent qu'à un lot chacun (PLAN-ROBOT). PLAN-ROBOT donne l'ordre R1,
R2, (R3 et R6a), R6b, R4a, R4b, R5, R7, R8, R9. Ici R4a, R4b et R8 avancent parce que leurs fichiers sont libres, sans
retarder R2 : c'est le seul écart, à confirmer par le chef (question 2 du § 5). Aucune APK par lot.

Autres fichiers à un seul lot : `scripts/ci/…` et `.github/workflows/…` (réglages, l'un après l'autre) ;
`StyleRecipes.kt` (généré, jamais à la main ; recette « dnb break » dans le lot de restes) ; `app/screenshots/`
(lot CAPTURES seul) ; `docs/audits/ultra/EN-COURS.md` (le chef, ou le lot « une page » seul).

BenStudio Test : **une seule compilation**, à la fin des lots R, depuis la tête de l'intégration, après pré-vol vert,
et **jamais sans le « go » de Benjamin**. Premier envoi : le paquet « rapide » seul ; le complet seulement si le
rapide revient sans ligne « robot ». Aucune APK release dans ce plan.

## 4. Les audits en ligne de mire

La boucle, toujours dans cet ordre, jamais mélangée (METHODE-AUDIT-COMPLET, règle 1) :

1. **Tester** : Benjamin lance BenStudio Test sur son téléphone (c'est l'audit qui coûte le moins de quota). Le rapport
   nomme le commit testé. Pas de vague de sièges IA par défaut (84,43 $ la dernière) : seulement petite et visée, avant
   une BenStudio Test demandée, si une zone n'est pas couverte par le robot.
2. **Trier** : une discussion neuve « lecteur-trieur » lit le rapport avec les quatre questions de PLAN-ROBOT et
   remplit les trois compteurs (appli / le robot n'a pas pu vérifier / le téléphone a gêné). Seule la colonne « appli »
   ouvre des défauts, chacun avec sa phrase d'acceptation. Tri « rouge d'abord » (V6) : un test vert d'emblée = déjà fait.
3. **Réparer** : lots par zone, rouge puis vert, à partir d'un tri fini. Trois réparations au plus par paquet, puis la
   vérification complète.
4. **Constater** : « corrigé » seulement quand la BenStudio Test suivante (ou un testeur neuf) le montre ; avant, « tenté ».
   Deux « tenté » sur un même défaut = une page de cause avant tout nouvel essai (V7).

Pourquoi le robot passe d'abord : aujourd'hui une grande part des lignes rouges d'un rapport viennent du robot ou du
téléphone, pas de l'appli. Tant que ce n'est pas réparé (but : moins de 5 lignes « robot » après R1 à R6, puis 0), un
rapport ne peut pas servir d'audit. Preuve avant envoi (PLAN-ROBOT § 4) : tests bentest verts, garde transverse,
`scripts/bentest/check-apk.sh`, rejeu des vieux carnets, trois défauts plantés et trois pannes plantées retrouvés,
« non mesurés » à 10 % au plus, zéro « réussi » sans mesure.

Garde-fous, chacun tiré d'une erreur passée :

| N° | Garde-fou | D'où il vient |
|---|---|---|
| G1 | Garde transverse (`scripts/bench/garde-transverse.sh`) avant chaque « fini » d'un lot qui touche l'interface ou un texte ; un lot de correction la rejoue entière | CAUSE-PAQUETS-ROUGES § 3 |
| G2 | Pré-vol de paquet sur la tête fusionnée : garde transverse, `:project-model:test` entier, classes de `garde-classes.txt` ; rouge = pas de CI | CLAUDE.md 2026-12-08 |
| G3 | Aucun lot posé sur un lot dont la garde n'est pas verte ; rien sur une base rouge | paquets empilés, bissection |
| G4 | Une phrase d'acceptation qui change un comportement cite le test ancien qu'elle remplace ; phrase française changée = recherche dans les tests | CAUSE-PAQUETS-ROUGES, ERREURS-PASSEES |
| G5 | Avant d'ouvrir un lot : `scripts/bench/lots-ouverts.sh` et liste des discussions (pas de doublon, pas deux lots sur un fichier) ; chemins de la fiche vérifiés par `ls` | ERREURS-PASSEES |
| G6 | Aucun complément par message : hors liste = « bloqué », fiche neuve | ERREURS-PASSEES |
| G7 | CI rouge : lire l'artefact (`ci-rouge.sh`), chercher le test dans INSTABLES et dans les dernières CI rouges avant d'ouvrir une correction (7,14 $ déjà perdus sur un instable) | ERREURS-PASSEES |
| G8 | Un rouge de paquet revient à la discussion qui a écrit le lot, avec l'extrait ; elle n'est archivée qu'à la CI verte | CLAUDE.md, ACCELERER § 1.4 |
| G9 | Une CI verte n'attend pas : entrée par le portail dans le même réveil ; le paquet part sans le retardataire | PLAN-TOUR-10 § 8.1 |
| G10 | Fusion par le portail seulement (`portail-file.sh`, `porte-paquet.sh`, `garde-integration.sh`), référence nommée, pas de `push -f` | ERREURS-PASSEES |
| G11 | Le banc se vérifie avant de mesurer (`scripts/bench/selftest.sh`) ; « c'est le banc » se prouve par un test sans banc | CLAUDE.md 2026-11-06 |
| G12 | Tout test ou capture neuf : `python3 scripts/ci/shards.py selftest` et `policy` ; tout texte neuf : ses 14 traductions | ERREURS-PASSEES |
| G13 | Un instable n'est « fait » qu'avec des passages dans l'ordre et la charge de la CI | INSTABLES |
| G14 | Le robot n'ouvre jamais un projet de Benjamin (premier point de R9) ; dépôt public : aucun audio, aucun nom de morceau, de pack ou de vendeur, aucun lien privé | PLAN-ROBOT, CLAUDE.md |
| G15 | Mesures, analyses et téléchargements : une discussion neuve, jamais le chef ; au-delà de 200 k, une discussion neuve | CLAUDE.md |
| G16 | Deux machines neuves à la fois ; un verrou `flock` si deux équipes compilent sur une machine | ERREURS-PASSEES |
| G17 | Compteur unique en trois lignes et « ce qui n'est pas vert » à chaque point ; après chaque grosse vague, on audite aussi la méthode | METHODE-AUDIT-COMPLET |

## 5. Ce que Benjamin fait

Une fois, au départ :

- dire le mot de reprise ;
- répondre aux questions groupées : (1) la règle « une seule discussion au travail » est-elle levée, et les lots
  robot peuvent-ils partir en même temps que les réglages ? (2) R4a, R4b et R8 avancés dans l'ordre : d'accord ? (3) plafond de 6 discussions, 250 $ par jour : d'accord ? (4) Q2 : un chef à
  mémoire courte (discussion principale neuve à la reprise) ? (5) le chantier des sons (travail M) : maintenant, ou
  après le robot ?

Une fois, sur le téléphone, avant la première BenStudio Test (PLAN-ROBOT § 5) : cadenas sur l'appli dans les récentes,
démarrage automatique, batterie « aucune restriction », micro, alarmes et rappels autorisés, téléphone branché, Ne pas
déranger, volume à moitié.

À chaque BenStudio Test : dire « go », installer, lancer, poser le téléphone sans y toucher (ne pas balayer l'appli,
ne pas toucher au volume), envoyer le zip.
De temps en temps : écouter un avant-après quand un lot de son ou de moteur en produit un.

## 6. Ce qui n'est pas vert, et les incertitudes

- La pause : DECISIONS note un « go » le 2026-12-12, puis « Ne répare rien ». Ce plan attend un mot de reprise net.
- L'intégration n'a pas eu de CI complète depuis le rangement en `[skip ci]` : elle peut être rouge sans qu'on le sache.
- Paquet 20 : trois lots « fini », jamais passés en pré-vol ni en CI ensemble.
- Robot : D5, D9, D11, D14, D18 à D21 et D25 restent à confirmer par leur test rouge ; D24 à trier ; les rapports v29 à
  v31 n'ont pas été relus ; les fichiers de R9 ne sont pas tous listés.
- Le plafond de 6 est un raisonnement sur les couloirs, pas une mesure : la dernière marche tenue était 5 (2026-12-01),
  puis 3, 2 et 1. Les montants du § 2 sont des estimations.
- Le plafond de jobs simultanés du compte de CI est une hypothèse (ACCELERER § 1.5) ; le 429 de Maven n'a pas été
  mesuré au-delà de deux machines.
- Les réglages 2 à 5 n'existent pas encore : la marche à 6 en dépend.
- Paquet 20 : v29-A1 à A3 et les percussions de la DnB y sont « tentés », pas constatés.
- Lots G : leur nombre dépend d'un tri à refaire sur un rapport fiable ; export vidéo « à confirmer ».
- Restes bloqués (CMA-62, DIALOG-126, SONS-01), GUIDE-2, captures périmées, instables : pas réparés.
- Tuto en arabe bloqué et autres restes du 2026-12-03 (PROGRESS) : non replacés dans une vague, à trier avec le lot I.
- Chantier des sons : en pause, aucun retour de son n'est traité par ce plan.
- Lectures partielles pour écrire ce plan : `EN-COURS.md` (haut seulement), `RETOURS.md` (cases ouvertes seulement),
  `PLAN-TOUR-10.md` (§ 8.1), `ACCELERER.md` (§ 1.3 à 1.5).
