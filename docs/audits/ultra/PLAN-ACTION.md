# Plan d'action de la reprise (2026-12-12)

Demande de Benjamin (2026-12-12) : « Maintenant prévois un plan d'action … à la reprise du boulot je serai full quotat
donc on peut ouvrir autant de conversation que possible pour que ça aille vite mais tout en gardant en ligne de vue les
audit pour bien travailler ».

Ce plan **décide** le plafond de discussions de la reprise (§ 2) : la phrase ci-dessus vaut le oui de Benjamin
(`DECISIONS.md`, 2026-12-12 : « le plan fixe le nouveau plafond »). Il ne réécrit aucune règle lui-même : le chef
écrit le plafond, daté, dans `docs/REGLES-CHEF.md` (§ 2, « Proposition au chef »). Rien ne démarre sans le mot de
reprise de Benjamin.
Sources : `REGLES-CHEF.md`, `EN-COURS.md`, `PLAN-ROBOT.md`, `ACCELERER.md` (§ 1.3 à 1.5), `CAUSE-PAQUETS-ROUGES.md`,
`ERREURS-PASSEES.md`, `INSTABLES.md`, `METHODE-AUDIT-COMPLET.md`, `V29-TRI.md`, `tri-tour16/TRI.md`, `docs/RETOURS.md`,
`docs/PROMESSES.md`, `docs/PLAN-REPRISE.md`, `docs/DECISIONS.md`, `.github/workflows/ci.yml`.

## 1. Tout le travail ouvert

| N° | Travail | Taille | Source | État |
|---|---|---|---|---|
| A | CI complète de l'intégration (la dernière branche rangée l'a été en `[skip ci]`) | 1 CI | DECISIONS 2026-12-12 | à lancer en premier |
| B | Réglages 2 à 5 de la méthode + garde du marbre (avec le premier lot banc) | 4 lots banc, à la file | REGLES-CHEF « Réglages de la méthode » | attend la reprise |
| C | Paquet 20 : COQUILLE-7, RESTES-4, MOTEUR-CHARGE-2 (les trois « fini »). Jusqu'à son entrée il tient `RhythmViewModel.kt`, `MixerScreen.kt`, `SimpleMix.kt`, l'aide et les textes (`Help.kt`, `I18n.kt`, `LearnLayer.kt`, `tuto.json`…), `Mixer.*`, `Synth.*` | pré-vol + 1 CI | EN-COURS, branches des trois lots | attend B (choix 1A) |
| D | TUTO-8 : 7 bloquants et graves uniques du tour 16 (T16-01 à T16-07 ; T16-01 et T16-02 : d'abord un test sans banc) | 1 lot, zone tuto | `tri-tour16/TRI.md` | attend B, puis l'entrée de C |
| E | Robot BenStudio Test : 25 défauts D1 à D25 ; rapports v32 et v33 rangés sans réparation | 11 lots (R1, R2, R3, R4a, R4b, R5, R6a, R6b, R7, R8, R9) | PLAN-ROBOT, RETOURS 2026-12-12 | aucun lot ouvert |
| F | Instables restants : 5 tests ou familles (compte du premier jet, pas recompté), `moteur_v21_loadburst` à passer au compteur de travail, `Tour3StudioRenameIdleTest` s'il n'est pas déjà corrigé | 2 lots banc (dont 1 en zone tuto) | INSTABLES, PROMESSES l. 93, CAUSE-PAQUETS-ROUGES § 3 | à ouvrir |
| G | Tri v29, côté appli (préfixe « v29- ») : moteur v29-A4, v29-B1 et pistes v29-H1 à H3 (v29-A1 à A3 sont « tentés » par MOTEUR-CHARGE-2, à constater), fluidité et mémoire (v29-C1 à C3 ; revus en v32 et v33 : pire bloc au-dessus de 100 %, images lentes), export vidéo (v29-D1, v29-D2, à confirmer), vrais bugs probables (v29-G4 : 3 défauts) | 3 ou 4 lots après un nouveau tri | V29-TRI, EN-COURS, RETOURS | attend un rapport fiable |
| H | À trier côté appli depuis le plan robot : CMA-89, voie audio rapide refusée, « Moteur seul » à revoir sur deux styles ; D24 seulement si R8 le trouve vert d'emblée | dans G | PLAN-ROBOT « à trier » | attend |
| I | Restes bloqués : CMA-62, DIALOG-126, SONS-01 ; GUIDE-2 à réécrire ; recette « dnb break » | 1 lot de restes | EN-COURS | attend l'entrée de C |
| J | Lot CAPTURES (124 captures périmées au dernier compte, paquet 17), puis T5 (captures bloquantes) | 1 lot + 1 lot banc | EN-COURS, REGLES-CHEF | après C et D |
| K | Suite du méta-audit 3 : EN-COURS en une page (Q3), découpe de `AppRoot.kt` puis de `RhythmViewModel.kt` (V8, un lot par fichier, l'un après l'autre), T2 à T4, Q2 (chef à mémoire courte) | 5 ou 6 lots | REGLES-CHEF, PROMESSES l. 107 | attend B |
| L | Retours d'écran non faits : grand vide sous « Simple ou Pro ? » (2026-11-14) ; studio qui apparaît une demi-seconde avant l'accueil (2026-11-21) | dans un lot coquille | RETOURS | à faire |
| M | Retours de son non faits : pop (kick, mélodie), ligne acid absente d'un style, kicks à revoir et à trier, styles des écoutes de novembre ; pages d'écoute et « avant-après » promises ; second dépôt privé pour les sons (geste de Benjamin) | chantier des sons | RETOURS, PROMESSES | **en pause depuis 2026-11-28** : seulement sur un mot de Benjamin |
| N | Promesses de suivi : BenStudio Test à un seul menu, vrai retour au menu qui garde ce qui est fait, compteur clair et « Retester », scénarios ciblés après le rapport complet, catalogue de scénarios à agrandir, avant-après MP3 du moteur allégé, contrôles de recette joués par le robot plutôt qu'à la main | dans E, C et la boucle du § 4 | PROMESSES l. 7 à 13, 82, 89, 104 ; RETOURS 2026-12-09 | attend |
| N2 | Cases anciennes à fermer ou à ranger par le chef : cases de novembre encore ouvertes en tête de PROMESSES, tours de testeurs 12 et 15, série 2 du tuto, « relancer le même audit que le premier », rapport du 2026-11-21 | 1 passage de tri docs | PROMESSES l. 53, 90, 94 ; RETOURS | à trier |
| O | Idée gardée : potards MIDI assignés selon l'écran (2026-10-22) | 1 lot | RETOURS | après tout le reste |
| P | Étapes E2, G, H, I, I2, J (gel, APK d'audit, Audit, Play Store, fin) | hors de ce plan | PLAN-REPRISE | après tout le reste, sur demande |

Issues GitHub ouvertes : **aucune** (revu le 2026-12-12 par l'API). Seule entrée ouverte : la PR de test n° 60 du
tour 9, à ne pas fusionner. Total à lancer sans nouvelle décision : environ **30 lots** (B 4, D 1, E 11, F 2, I 1,
J 2, K 5 ou 6, G 3 ou 4), plus les lots de correction.

## 2. Combien de discussions en même temps

**Décision : 6 discussions au travail au plus, en plus du chef. 4 au plus tant que le réglage 5 n'est pas entré. 8
seulement après les deux découpes, si l'attente des jobs de CI reste sous 8 min. Pas 10.**

« Autant que possible » : avec un quota plein, ce qui borne n'est plus la dépense, ce sont les fichiers, la CI et le
chef. Précédent : le 2026-12-06, « dix équipes en parallèle » a été relu deux fois et ramené à « reprise à trois
équipes, montée par paliers sur preuve » (DECISIONS), parce que le découpage ne donnait que trois lots libres de front.

Ce qui borne, du plus dur au plus souple :

1. **Les fichiers.** Un fichier = un seul lot ouvert, et un fichier d'un paquet pas encore entré compte comme ouvert
   (ERREURS-PASSEES, 2026-12-05). Le travail se découpe en **sept couloirs** qui ne se touchent pas : banc et CI (1 lot
   à la fois, règle écrite) ; robot BenStudio Test (3 puis 2 : tableau du § 3) ; tuto (1, zone unique) ; moteur (1) ;
   coquille et écrans (1, tant que `AppRoot.kt` et `RhythmViewModel.kt` ne sont pas découpés : huit gênes sur douze
   passaient par eux, ACCELERER § 1.5) ; docs et méthode (1) ; sons (1, en pause). Pendant les réglages, seuls deux
   couloirs sont libres (banc, robot) : 1 + 3 = **4**. Ensuite banc, robot, tuto, coquille, moteur, docs : **6**.
2. **Les paquets et la CI.** Trois lots par paquet, une CI par paquet, médiane verte de 34 min (25 visées après le
   réglage 5). La CI ne s'annule pas entre branches (un groupe par branche, `ci.yml`), mais à trois CI en même temps
   chaque job attend 6 à 7,5 min (mesuré, ACCELERER § 1.5). Six discussions remplissent deux paquets : **deux CI de
   front, jamais plus de trois**, et jamais la CI d'un paquet pendant qu'un réglage de la CI est en train d'entrer.
3. **Le chef.** Chaque « fini » le réveille (archiver, cocher, ouvrir le suivant) ; un réveil à froid coûte 1,23 $ et
   le chef a déjà coûté 12 264 $ au total. Au-delà de 6, les réveils se chevauchent et les fiches s'écrivent moins bien.
4. **Les machines neuves.** Maven Central refuse (429) au-delà de deux machines neuves à la fois : on ouvre **deux par
   deux**, la paire suivante quand la première a fini sa première compilation.

Monter d'une marche (4 → 6 → 8) demande une preuve : les deux derniers paquets verts, sans rouge sur un test
transverse ni fichier touché par deux lots. Un paquet rouge pour l'une de ces deux causes : on redescend d'une marche.

**Proposition au chef** (lui seul écrit dans `REGLES-CHEF.md`, daté, avec la ligne de `DECISIONS.md` qui cite l'ancien
texte). Remplacés : « Une seule discussion au travail en plus du chef : le moteur (Benjamin, 2026-12-11 …) » et, dans
« Ordre à la reprise », « (c'est alors la seule discussion au travail, règle du 2026-12-11) ». Gardés tels quels : un
lot banc à la fois, les ouvertures deux par deux, le modèle des équipes, le choix 1A (réglages, puis paquet 20, puis
TUTO-8), le « go » avant toute BenStudio Test. Lecture retenue ici : 1A ordonne les réglages, le paquet 20 et TUTO-8 ;
le robot, zone à part planifiée après 1A, avance en même temps que les réglages. Si le chef lit 1A plus strictement,
le robot commence après le réglage 5 et rien d'autre ne change. Les lots R de 3 ou 4 défauts sont un écart voulu à
« lots pleins (6 à 15 défauts) » (PLAN-ROBOT, leçon 9) : à écrire aussi.

**Garde-fous de dépense** (décision du plan, estimations : lots récents 1 à 17 $, médiane vers 7 $ ; 2,82 $ par
défaut réparé ; réveil du chef 1,23 $) :

- par lot : 10 $, ou 3 $ × le nombre de défauts de la fiche si c'est plus (règle déjà écrite, à l'essai sur les dix
  premiers lots : au-dessus, le lot rend la main) ;
- par vague de 6 lots : 60 $ de lots + 20 $ de chef = **80 $** ; par jour : **250 $** (trois vagues et leurs corrections) ;
- tout le plan, hors sons et hors Audit : de l'ordre de 400 à 600 $ (30 lots à 8 $, corrections, chef). Non mesuré.

À 80 % du plafond d'une vague ou d'un jour : on n'ouvre plus rien, on finit et on range ce qui est commencé, le lot le
plus cher reçoit « rends la main », et le chef écrit une ligne dans `DECISIONS.md`. Deux lots de suite au-dessus de
10 $ dans un même couloir : ses lots suivants se taillent plus petits. Trois jours de suite au plafond : question à
Benjamin, pas de relèvement tout seul.

## 3. L'ordre, vague par vague

Dès qu'un lot dit « fini », le chef ouvre dans le même réveil le premier lot de la file dont les fichiers sont libres
(REGLES-CHEF). Les colonnes « Banc » et « Robot » avancent chacune à son pas : les vagues donnent l'ordre, pas des
rendez-vous.

| Vague | Banc et CI (1) | Robot | Appli et tuto | Paquets et CI |
|---|---|---|---|---|
| 0 | CI complète de l'intégration (travail A) | | | verte, ou réparée avant tout le reste |
| 1 (4 disc.) | Réglage 2 (+ garde du marbre) | R1, R2, R4a | | réglage seul ; robot A = R1, R2, R4a |
| 2 (4 disc.) | Réglage 3 | R3, R6a, R4b, après l'entrée de A | | réglage seul ; robot B |
| 3 (4 disc.) | Réglage 4 | R5, R6b, R8, après l'entrée de B | | réglage seul ; robot C |
| 4 (3 disc.) | Réglage 5 | R7, R9, après l'entrée de C | | réglage seul ; robot D |
| 5 (4 à 6) | EN-COURS en une page (Q3, touche « Quick checks ») | preuve avant envoi (PLAN-ROBOT § 4) | **Paquet 20** : pré-vol et CI par le chef, en premier ; découpe d'`AppRoot.kt` ; puis, paquet 20 entré : **TUTO-8** et restes (I) | paquet 20 ; **BenStudio Test v34 sur le « go » de Benjamin** |
| 6 (jusqu'à 6) | Instables (lot 1), T2 | | découpe de `RhythmViewModel.kt` (paquet 20 et découpe d'`AppRoot.kt` entrés) ; lot CAPTURES après TUTO-8 | tuto seul après balayage ; Benjamin teste, puis tri du rapport |
| 7 (jusqu'à 6) | Instables (lot 2, zone tuto, après TUTO-8), T3, T4 | scénarios ciblés (N) | retours d'écran (L), après la découpe d'`AppRoot.kt` | un paquet par trois lots |
| 8 (6, puis 8) | T5 | | lots G par zone (moteur, export, écrans), après le tri | boucle du § 4 |

Ce qui attend quoi :

- **B avant C et D** : choix 1A de Benjamin, respecté (paquet 20 après l'entrée du réglage 5, TUTO-8 ensuite).
- **C avant D, I et la découpe de `RhythmViewModel.kt`** : COQUILLE-7 tient `RhythmViewModel.kt` et l'écran du Mix
  (T16-04 y tombe), RESTES-4 tient `tuto.json`, `LearnLayer.kt` et les textes. Aucun lot du paquet 20 ne touche
  `AppRoot.kt` : sa découpe peut partir dès la vague 5.
- **Les découpes** : une à la fois (lots cœur, ERREURS-PASSEES 2026-12-08), chacune gèle son fichier. Les fiches de
  TUTO-8 et des restes interdisent le fichier en découpe ; si TUTO-8 en a besoin, la découpe attend TUTO-8.
- **Banc et robot** : un lot R ne touche ni `scripts/bench/garde-classes.txt` ni `scripts/ci/shards.py` (couloir
  banc) : il donne ses classes neuves dans son « fini », le chef les fait entrer par le lot banc suivant.
- **Le moteur** : aucun lot moteur neuf avant l'entrée du paquet 20 (MOTEUR-CHARGE-2 y est).
- **TUTO-8** : entre seul, après `scripts/bench/tuto-sweep.sh` (0 chapitre bloqué, 0 grave neuf).
- **Lots G** : aucun avant un rapport BenStudio Test fait par le robot réparé (§ 4). v29-D1 et v29-D2 se rejouent d'abord.
- **R8 vert d'emblée** = défaut de l'appli : il passe au tri appli, pas au robot.
- **Trois temps** : un rapport ou un tri porte sur un commit nommé ; ce qui entre après ne compte pas pour lui.

Tableau « fichier → lot » du robot (zone `bentest`, d'après PLAN-ROBOT) : sur chaque ligne, le lot suivant ne s'ouvre
qu'après l'**entrée** du paquet du précédent (un fichier d'un paquet pas entré compte comme ouvert).

| Fichier | Ordre des lots |
|---|---|
| `Robot.kt` | R1 → R7 |
| `Rapport.kt` | R1 → R3 |
| `RecetteRobot.kt` | R2 → R6a → R6b |
| `InAppDriver.kt` | R2 → R5 |
| `ScenariosTour10.kt` | R3 → R5 → R7 |
| `Tour10BenTestTest.kt` | R3 → R7 |
| `ToutTester.kt` | R4a → R8 |
| `Scenarios.kt` | R4b → R5 (R4b attend aussi R1 : durée de D2, carnet refait) |
| `Epreuves.kt` | R8 → R9 |
| tests de R6 (`RecetteVraieAppliTest.kt`, `RecettesElementsTest.kt`) | R6a → R6b |
| un seul lot : `Recette.kt`, `BenTestActivity.kt`, `Carnet.kt` (R1) ; `Reprise.kt` (R2) ; `Feux.kt` (R3) ; `EssaiEclair.kt`, `MicroReel.kt` (R4a) ; `Remise.kt` (R5) ; `ScenariosV19.kt` (R7) | |
| autres fichiers de R9 | à lister par le chef : R9 part seul si un doute reste |

D'où les quatre paquets : A (R1, R2, R4a : aucun fichier commun), B (R3, R6a, R4b), C (R5, R6b, R8), D (R7, R9).
PLAN-ROBOT donne R1, R2, (R3 et R6a), R6b, R4a, R4b, R5, R7, R8, R9 : seuls R4a, R4b et R8 avancent, leurs fichiers
étant libres. PLAN-ROBOT range `Recette.kt` (R1) avec `RecetteRobot.kt` (R2) : la fiche de R2 interdit `Recette.kt` ;
s'il en a besoin, « bloqué », et il part après l'entrée de R1. Aucune APK par lot.

Autres fichiers à un seul lot : `scripts/ci/…` et `.github/workflows/…` (réglages, l'un après l'autre) ;
`StyleRecipes.kt` (généré, jamais à la main ; recette « dnb break » dans le lot de restes) ; `app/screenshots/`
(lot CAPTURES seul) ; `docs/audits/ultra/EN-COURS.md` (le chef, ou le lot « une page » seul).

BenStudio Test : **une seule compilation**, à la fin des lots R, en local depuis la tête de l'intégration (jamais une
tête intermédiaire de paquet), après pré-vol vert, et **jamais sans le « go » de Benjamin**. Premier envoi : le paquet
« rapide » seul ; le complet seulement si le rapide revient sans ligne « robot ». Aucune APK release dans ce plan.

## 4. Les audits en ligne de mire

La boucle, toujours dans cet ordre, jamais mélangée (METHODE-AUDIT-COMPLET, règle 1) :

1. **Tester** : Benjamin lance BenStudio Test sur son téléphone (c'est l'audit qui coûte le moins de quota). Le rapport
   nomme le commit testé. Pas de vague de sièges IA par défaut (84,43 $ la dernière) : seulement petite et visée (6
   sièges de 250 gestes ou 12 de 150 au plus), avant une BenStudio Test demandée, si le robot ne couvre pas une zone.
2. **Trier** : une discussion neuve « lecteur-trieur » lit le rapport avec les quatre questions de PLAN-ROBOT et
   remplit les trois compteurs (appli / le robot n'a pas pu vérifier / le téléphone a gêné). Seule la colonne « appli »
   ouvre des défauts, chacun avec sa phrase d'acceptation. Tri « rouge d'abord » (V6) : un test vert d'emblée = déjà fait.
3. **Réparer** : lots par zone, rouge puis vert, à partir d'un tri fini. Trois réparations au plus par paquet, puis la
   vérification complète.
4. **Constater** : « corrigé » seulement quand la BenStudio Test suivante (ou un testeur neuf) le montre ; avant, « tenté ».
   Deux « tenté » sur un même défaut = une page de cause avant tout nouvel essai (V7).

Pourquoi le robot passe d'abord : aujourd'hui une grande part des lignes rouges d'un rapport viennent du robot ou du
téléphone, pas de l'appli. Tant que ce n'est pas réparé (but : moins de 5 lignes « robot » après R1 à R6, puis 0), un
rapport ne peut pas servir d'audit. Une réparation du robot reste « tentée » tant qu'elle n'a pas joué, sur un
appareil ou un émulateur, les premières minutes de la partie que Benjamin lance (PLAN-ROBOT, leçon 1). Preuve avant
envoi (PLAN-ROBOT § 4) : tests bentest verts, garde transverse, `scripts/bentest/check-apk.sh`, rejeu des vieux
carnets, trois défauts plantés et trois pannes plantées retrouvés, « non mesurés » à 10 % au plus, zéro « réussi »
sans mesure.

Garde-fous, chacun tiré d'une erreur passée (dates = lignes d'ERREURS-PASSEES) :

| N° | Garde-fou | D'où il vient |
|---|---|---|
| G1 | Garde transverse (`scripts/bench/garde-transverse.sh`) avant chaque « fini » d'un lot qui touche l'interface ou un texte ; un lot de correction la rejoue entière ; sa liste gagne une classe à chaque paquet rouge sur un test transverse absent | CAUSE-PAQUETS-ROUGES § 3, CLAUDE.md |
| G2 | Pré-vol de paquet sur la tête fusionnée : `shards.py selftest` et `policy` en premier, garde transverse, `:project-model:test` entier, classes de `garde-classes.txt` ; pré-vol rouge ou base rouge = pas de CI | CLAUDE.md 2026-12-08, 2026-12-10 |
| G3 | Aucun lot posé sur un lot dont la garde n'est pas verte ; le chef compile la tête fusionnée avant d'ouvrir un lot dessus ; un lot qui retire ou renomme une fonction cherche ses appels (`git grep`) dans les branches ouvertes du même paquet ; un paquet bâti sur un autre refusionne l'intégration après l'entrée de celui-ci, avant sa CI | CAUSE § 3, 2026-12-09, 2026-12-11 |
| G4 | Une phrase d'acceptation qui change un comportement cite le test ancien qu'elle remplace, sinon « bloqué », pas « fini » ; phrase française changée = recherche dans les tests | CAUSE-PAQUETS-ROUGES § 3 |
| G5 | Avant d'écrire une fiche : chaque défaut cherché dans les lots des paquets pas entrés (pas de défaut fait deux fois) ; `scripts/bench/lots-ouverts.sh` (il ne voit pas les branches finies pas encore fusionnées : les comparer une à une) et liste des discussions ; point d'entrée cherché dans `AppRoot.kt` et `RhythmViewModel.kt` ; chemins vérifiés par `ls` ; chaque commande de la fiche lancée une fois chez le chef | 2026-12-05, 2026-12-08 |
| G6 | Ouverture d'un lot : `git fetch origin` juste avant de créer la branche, `git ls-remote` de la branche avant d'ouvrir la discussion ; ensuite aucun complément par message : hors liste = « bloqué », fiche neuve | 2026-12-08, CLAUDE.md |
| G7 | CI rouge : lire l'artefact (`ci-rouge.sh`), chercher le test dans INSTABLES et dans les dernières CI rouges de l'intégration avant d'ouvrir une correction (7,14 $ perdus sur un instable) ; une seule relance | 2026-12-05, REGLES-CHEF |
| G8 | Un rouge de paquet revient, avec l'extrait, à la discussion qui a écrit le lot, tant qu'elle n'est pas archivée et reste sous 200 k ; archivée ou au-delà : un lot neuf, jamais de réveil d'une discussion archivée | CLAUDE.md, 2026-12-03 |
| G9 | Une CI verte n'attend pas : entrée par le portail dans le même réveil ; le paquet part sans le retardataire ; après chaque push d'une branche de paquet, lancer la CI et vérifier qu'un run existe avant `ci-attente.sh` | REGLES-CHEF « Paquet », 2026-12-08 |
| G10 | Fusion par le portail seulement (`portail-file.sh`, `porte-paquet.sh`, `garde-integration.sh`) ; la garde se lance seule, sans tuyau, et son code de sortie arrête la chaîne ; toute fusion s'appelle « Merge team … » ; conflit : résoudre les seuls blocs en conflit, jamais un fichier entier ; pas de `push -f` | 2026-12-02, 2026-12-04, 2026-12-11 |
| G11 | Le banc se vérifie avant de mesurer (`scripts/bench/selftest.sh`) ; « c'est le banc » ou « c'est le téléphone » se prouve par un test sans banc ou par la ligne du carnet, jamais par une impression | CLAUDE.md 2026-11-06, PLAN-ROBOT leçon 11 |
| G12 | Tout test ou capture neuf : `python3 scripts/ci/shards.py selftest` et `policy`, et la classe qui saute inscrite dans `KNOWN_SKIPS` dès sa création (le selftest seul ne le voit pas) ; tout texte neuf : ses 14 traductions | 2026-12-05, 2026-12-10 |
| G13 | Un instable n'est « fait » qu'avec des passages dans l'ordre et la charge de la CI (lot de tests complet), jamais sur la classe seule | 2026-12-04 |
| G14 | Une équipe ne joue que ses classes ciblées, jamais un groupe entier (c'est la CI du paquet) ; jamais de changement de branche dans un dépôt qui compile : `git worktree` | 2026-12-06, 2026-12-10 |
| G15 | Le robot n'ouvre jamais un projet de Benjamin (premier point de R9) ; dépôt public : aucun audio, aucun nom de morceau, de pack ou de vendeur, aucun lien privé | PLAN-ROBOT, CLAUDE.md |
| G16 | Mesures, analyses et téléchargements : une discussion neuve, jamais le chef ; au-delà de 200 k, une discussion neuve | CLAUDE.md |
| G17 | Deux machines neuves à la fois ; un verrou `flock` si deux équipes compilent sur une machine | ERREURS-PASSEES (non datée), CLAUDE.md |
| G18 | Compteur unique en trois lignes et « ce qui n'est pas vert » à chaque point ; après chaque grosse vague, on audite aussi la méthode | METHODE-AUDIT-COMPLET |

## 5. Ce que Benjamin fait

Une fois, au départ : dire le mot de reprise, et répondre à deux questions que lui seul peut trancher : (1) Q2 : un
chef à mémoire courte (discussion principale neuve à la reprise) ? (2) le chantier des sons (travail M) : maintenant,
ou après le robot ? Le plafond et l'ordre des lots R sont décidés ici (§ 2 et 3) : rien à répondre.

Une fois, sur le téléphone, avant la première BenStudio Test (PLAN-ROBOT § 5) : cadenas sur l'appli dans les récentes,
démarrage automatique, batterie « aucune restriction », micro, alarmes et rappels autorisés, téléphone branché, Ne pas
déranger, volume à moitié.

À chaque BenStudio Test : dire « go », installer, lancer, poser le téléphone sans y toucher (ne pas balayer l'appli,
ne pas toucher au volume), envoyer le zip.
De temps en temps : écouter un avant-après quand un lot de son ou de moteur en produit un.

## 6. Ce qui n'est pas vert, et les incertitudes

- La pause : DECISIONS note un « go » le 2026-12-12, puis « Ne répare rien ». Ce plan attend un mot de reprise net.
- L'intégration n'a pas eu de CI complète depuis le rangement en `[skip ci]` : elle peut être rouge sans qu'on le sache.
- Paquet 20 : trois lots « fini », jamais passés en pré-vol ni en CI ensemble ; v29-A1 à A3 et les percussions de la
  DnB y sont « tentés », pas constatés.
- Robot : D5, D9, D11, D14, D18 à D21 et D25 restent à confirmer par leur test rouge ; D24 à trier ; les rapports v29 à
  v31 n'ont pas été relus ; les fichiers de R9 ne sont pas tous listés.
- Le plafond de 6 est un raisonnement sur les couloirs, pas une mesure : depuis le 2026-12-03 le chantier a tenu 3,
  puis 2, puis 1. Les montants du § 2 sont des estimations.
- Le plafond de jobs simultanés du compte de CI est une hypothèse (ACCELERER § 1.5) ; le 429 de Maven n'a pas été
  mesuré au-delà de deux machines ; la durée d'un lot n'est pas mesurée.
- Les réglages 2 à 5 n'existent pas encore : la marche à 6 en dépend.
- Lots G : leur nombre dépend d'un tri à refaire sur un rapport fiable ; export vidéo « à confirmer ».
- Restes bloqués (CMA-62, DIALOG-126, SONS-01), GUIDE-2, captures périmées, instables : pas réparés.
- Tuto en arabe bloqué et autres restes du 2026-12-03 (PROGRESS) : non replacés dans une vague, à trier avec le lot I.
- Chantier des sons : en pause, aucun retour de son n'est traité par ce plan.

## Relecture (Fable élevé)

Trouvé et corrigé :
- « Question 1 » remplacée par la décision du § 2 (4, puis 6, puis 8 sur preuve) ; le changement de texte de
  `REGLES-CHEF.md` est écrit comme proposition au chef ; l'ordre des lots R n'est plus une question à Benjamin.
- Vagues du robot : l'ancien ordre ouvrait R8, R4b, R3, R6a, R5, R7 et R9 avant l'entrée du paquet qui tenait leurs
  fichiers ; refait en quatre paquets A à D, sans deux lots sur un fichier.
- Paquet 20 : COQUILLE-7 tient `RhythmViewModel.kt` (pas `AppRoot.kt`, vérifié sur les trois branches) ; TUTO-8, les
  restes et la découpe de `RhythmViewModel.kt` passaient en même temps que lui : ils attendent son entrée.
- Garde-fous : G2, G3, G5, G6, G9, G10, G12 et G14 complétés par les leçons manquantes ; sources de G9, G13, G17 corrigées.
- Inventaire : rapports v32 et v33, retour au menu, tri des kicks, cases de novembre ajoutés ; issues revues par l'API.

Reste incertain :
- G8 suit CLAUDE.md ; ERREURS-PASSEES (2026-12-03) dit « un rouge de paquet ouvre un lot neuf » : au chef de trancher.
- DECISIONS (2026-12-12) parle de « deux discussions », REGLES-CHEF d'« une seule » : la proposition remplace les deux.
- Non relus en entier : `CARTE-CODE.md`, `V29-TRI.md`, le registre d'INSTABLES (les « 5 » de F), le code de TUTO-8 et de R9.
