# Plan de préparation : réparer le robot (BenStudio Test)

Date : 2026-12-12. Demande de Benjamin : « Fait un plan de préparation pour réparer le robot car comme je vais passer par benstudio test tout le temps pour économiser du quota il faut un robot qui fonctionne avec tout ce que tu as appris avec tous les rapports. »

Ce fichier est un plan : aucun code n'a été touché. Sources lues : les rapports de Benjamin v29 à v33 (zips hors dépôt), `RETOURS.md`, `DECISIONS.md`, `ERREURS-PASSEES.md`, `PLAN-APRES-ROBOT.md`, `PLAN-BANC-FIABLE.md`, les six `tour-9-robot*.md`, et le code du robot à la tête de `eq/plan-robot` (`app/src/benTest/java/com/pocketstudio/bentest/`, noté `bentest/` plus bas).

Le constat en une phrase : dans le dernier rapport (v33), sur 131 contrôles de la recette joués par le robot, environ 45 verdicts parlent du robot ou du téléphone et pas de l'appli. Tant que c'est ainsi, chaque zip coûte une lecture complète pour très peu de vrais bugs.

## 1. Les défauts du robot vus dans les rapports

« Qui » : R = le robot se trompe ; T = le téléphone (réglage) et le robot ne le voit pas ; A = vrai bug de l'appli possible, à trier une fois le robot réparé.

| N° | Ce que Benjamin voit | Versions | Cause probable (code du robot) | Qui, et la preuve |
|---|---|---|---|---|
| D1 | Le titre dit « BenStudio Test v26 » sur toutes les versions | v29 à v33 | `bentest/Recette.kt:7-9` : numéro 26 tapé à la main, affiché par `BenTestActivity.kt:227` ; le rapport, lui, lit le vrai nom (`Robot.kt:420`) | R : deux zips de versions différentes portent le même titre « v26 » avec deux commits différents |
| D2 | Le rapport d'une version contient des lignes de la version d'avant ; « passage de 1209 min » | v32, v33 | Le carnet n'est jamais vidé au changement de version (`Carnet.kt:35` `clear()` n'est appelé que par « Tout recommencer ») ; la durée est une soustraction d'horloge (`Scenarios.kt:2588-2593`) qui compte la nuit | R : le carnet du zip v33 commence par des lignes datées de la veille, jouées sous v32 |
| D3 | 18 contrôles d'écran « non concluants : coupé par la garde » dès qu'une recette lance un style | v32 (3), v33 (18 sur 131) | Un contrôle qui ne regarde que l'écran reçoit quand même le feu de charge audio : `Feux.kt:33-47` le passe en gris, `Rapport.kt:62-64` l'écrit « coupé » ; la recette s'arrête au lieu de finir son contrôle d'écran | R : les 18 lignes citent toutes « pire bloc vrai 72 à 107 % » (sous le seuil rouge de 150 %) sur des tests qui ne mesurent pas le son |
| D4 | La recette affiche « ❌ ça ne marche pas » quand c'est le robot qui n'a pas trouvé son bouton | v32 (19 ❌), v33 (19 ❌, 0 ✅) | `RecetteRobot.kt:270` écrit tout feu rouge en `Recette.Reponse.NON` (`Recette.kt:36`), y compris « n'apparaît pas » (`ScenariosTour10.kt:148`) qui est rouge alors que « introuvable » (`:102`, `:327`) est gris | R pour au moins 8 des 19 : la capture jointe montre un autre écran que celui attendu (voir D5, D6) |
| D5 | « tuto_kit n'apparaît pas » (5 fois) ; « wizard_style_packs » (2 fois) ; « padlive_settings » | v32, v33 | Recettes écrites sur un ancien chemin : `RecetteRobot.kt:37-46` (tuto : la liste des chapitres ne mène plus à `tuto_kit`), `:46` (assistant de style), `:23` (réglages Pad Live cherchés depuis l'écran de choix) | R : la liste des éléments vus sur la capture montre le studio (barre des pistes, pads), pas le tuto ; à confirmer par le test rouge de chaque recette |
| D6 | Un bouton manque, puis les 5 à 8 contrôles suivants ratent sur le même bouton | v16-v17 (onglet Structure), v23 (ouverture de la timeline), v33 (`remix_cut_thumb` 8 fois) | Après un échec, la remise à l'état de départ ne ferme pas l'écran resté ouvert ; `Reprise.kt:44-49` ne classe « robot » qu'un « nothing tagged » qui suit un échec, pas les verdicts de recette | R : même message sur 8 contrôles de suite, le premier seul apporte une information |
| D7 | « … est hors de l'écran : sa place ne se lit pas » (5 fois) | v33 | Le robot ne fait pas défiler jusqu'à l'élément avant de lire sa place : `ScenariosTour10.kt:201` et `:387` | R : l'élément existe (il est trouvé), il est seulement plus bas |
| D8 | Phrases en anglais dans le rapport : « nothing tagged … after 15000 ms » | toutes | `bentest/InAppDriver.kt:175` | R : texte du robot |
| D9 | « Dupliquer » rate au bout de 15 s, puis les tests suivants deviennent gris | v33 | `Scenarios.kt:1487-1491` `versProjets()` attend l'écran des projets 15 s (attente par défaut) ; aucun essai de retour au studio avant | A possible (l'écran des projets ne s'ouvre pas ?) ou R (mauvais point de départ) : la capture du premier échec tranche ; test rouge à écrire depuis l'état « Pad Live ouvert » |
| D10 | Deux « plantages » qui n'en sont pas : Android a fermé l'appli pendant le test long (nettoyeur du téléphone) | v32 (2), v33 (2 : latence, endurance) | `Reprise.kt:35-50` : un arrêt compte « plantage de l'appli » dès que la raison n'est pas vide ; `Reprise.kt:62-83` lit pourtant bien « tuée par Android » avec le nom du nettoyeur | T : la raison de sortie écrite par Android nomme le nettoyeur du téléphone, pas une erreur de l'appli |
| D11 | 6 rouges « pas de son 3 s après le départ » alors que le volume du téléphone était à 0 | v33 ; déjà vu en novembre (C14) | Le volume est lu et noté (`EssaiEclair.kt:102`) mais ne bloque pas : `ScenariosTour10.kt:133` met rouge quand même | T : la note du carnet juste avant dit « volume média 0 sur 150, coupé » |
| D12 | « à faire avec la grande police » : le robot demande à Benjamin de changer la police et de relancer | v23 (2 fois), v33 | `ScenariosTour10.kt:37` lit la police du téléphone, `:400` renvoie la consigne ; scénarios « grand;… » `:489-520`, `ScenariosV19.kt:36-37` | R : le robot peut agrandir la police de son propre écran sans toucher au téléphone ; deux passages manuels évités |
| D13 | Test « écran éteint » : le robot attend que Benjamin éteigne l'écran ; non concluant sinon | 11-21, v32, v33 | `Robot.kt:574` garde l'écran allumé, `ToutTester.kt:464-465` attend l'extinction | R : un test qui dépend d'un geste de Benjamin ne doit pas être dans le passage automatique |
| D14 | Vidéo : « nothing tagged video_create after 30000 ms », puis « vidéo : pas de fichier » | v32, v33 | `ToutTester.kt:212-213` (attente du bouton), `Epreuves.kt:362` | À trier : A si l'écran d'export vidéo ne s'ouvre pas, R si le robot part du mauvais écran ; test rouge sur les vrais écrans d'abord |
| D15 | 4 tests « pas joué » sans dire pourquoi | v33 | `Scenarios.kt:2437` et `:2553` : aucune raison écrite | R : le rapport doit dire « pas joué parce que … » |
| D16 | « capture pas prise, tags pas écrits » sur les tests de mémoire et d'images | v33 | `Scenarios.kt:2570` l'écrit même pour un test qui ne prend jamais de capture | R : phrase sans objet qui fait croire à une panne |
| D17 | Verdicts faux par mauvaise lecture d'un texte : « 1 note » refusé (attendu « N notes »), « Do » refusé, « null » affiché | v33 | Expressions des recettes dans `RecetteRobot.kt` (contrôles de sélection, de tonalité, de piste audio) | R : le texte lu est correct en français, c'est le motif attendu qui est trop étroit |
| D18 | Le texte « pire bloc vrai … » écrit deux fois dans la même ligne | v33 | `Rapport.kt:248` ajoute la raison après un texte qui la contient déjà (à confirmer par le test rouge) | R |
| D19 | « Plus tard » touché, l'écran de bienvenue reste ; « remise après un échec : le studio n'est pas devant » | v33 | Remise à zéro (`Remise.kt`, `Scenarios.kt:1493-1498` `versStudio()`) qui ne vérifie pas son résultat | R, à confirmer |
| D20 | Après la fin d'une partie, seul « Tout recommencer » ramène au menu | v24 | `BenTestActivity.kt:335-342` | R ; à rejouer, peut-être déjà réglé |
| D21 | La pastille flottante de retours passe sous le doigt du robot | v16-v17 | Bulle affichée pendant le passage (`Robot.kt:319`) | R ; réglé depuis d'après les rapports suivants, garder son test |

Défauts anciens (novembre, liste C1 à C15 de `PLAN-APRES-ROBOT.md`) marqués « tentés » au tour 9 et jamais constatés par un rapport : oracle de montée (C8), nom des pads du Live (C11), piste non nettoyée (C10), latence sans permission micro (C5), fermeture à la main comptée plantage (C13), volume bas (C14 : revenu en D11), écart divisé par un bloc variable (C3), phrase de réussite mal lue (C2). Ils restent « tentés ».

## 2. Ce qu'on a appris (ce qui a été tenté et a raté)

1. **Annoncer « réparé » sans avoir joué la partie.** v19 : la réparation du Pad Live (8 $) a été annoncée faite ; Benjamin a renvoyé la v19, toujours 2 fois 4 minutes de pads. La vraie cause était ailleurs (le robot attendait un studio qui ne vient pas quand le projet Pad Live est ouvert). Règle déjà écrite : une réparation du robot reste « tentée » tant qu'elle n'a pas joué, sur un appareil ou un émulateur, les premières minutes de la partie que Benjamin lance.
2. **Changer la version sans son test.** Deux fois (CI 1043 et 1094 rouges) : `V19BenTestTest` et `RecetteRepriseTest` vérifient le numéro. Le numéro tapé à la main est la cause de D1 : il doit disparaître, pas être corrigé une fois de plus.
3. **Tester le robot sous Robolectric seulement.** Vidéo, démarrage à froid, arrêt brutal y sont « non mesurés » : le robot paraît vert en CI et rate sur le téléphone. Les tests JVM prouvent la logique (classement, textes, compteurs), pas le chemin sur le vrai écran.
4. **Les recettes écrites à la main vieillissent.** Chaque changement d'écran de l'appli casse une recette sans rien casser en CI (D5). Aucun test ne vérifie que les éléments nommés par une recette existent encore.
5. **Un échec en entraîne d'autres.** v16-v17 (28 hors liste après un onglet manquant), v23, v33 (8 fois le même bouton). Sans retour à un état connu après chaque échec, un rapport compte 8 défauts pour un seul.
6. **Le téléphone n'est pas un banc.** Nettoyeur qui tue l'appli (v32, v33), volume à 0 (v33), police, écran, micro, MMAP refusé (v32). Le robot note ces états mais joue quand même et accuse l'appli.
7. **La garde de charge est allée trop loin.** v26 a ajouté « coupé par la garde » pour ne plus mettre rouge une charge du téléphone. Résultat en v33 : 18 contrôles d'écran perdus. Une mesure de charge ne doit pas décider d'un contrôle qui ne porte pas sur le son.
8. **Un rapport qui mélange deux versions ne se lit pas.** v33 : compteurs faux, durée de 20 heures, lignes de la veille.
9. **Les gros lots coûtent cher et se voient mal.** Coûts relevés : 30,52 $ pour un lot de 2 défauts mal cadré, 10,84 $ et 7,75 $ pour des lots courts. Règle déjà prise : un lot BenStudio Test = un rapport de Benjamin, 3 ou 4 défauts au plus, compilation locale sans attendre la CI.
10. **Compiler dans un dossier neuf rate deux fois** sans `local.properties` ni sous-modules : `git submodule update --init` et `local.properties` avant toute compilation locale.

## 3. Les lots de réparation, dans l'ordre

Règles communes : zone `bentest` seule (jamais le code de l'appli) ; un fichier = un seul lot ouvert, donc les lots qui partagent un fichier se suivent, ils ne se croisent pas ; tests rouges en JVM sous `app/src/test/java/com/pocketstudio/bentest/` ; chaque lot finit par `scripts/bench/garde-transverse.sh` et les classes `bentest` de `scripts/bench/garde-classes.txt`. Aucun lot ne compile d'APK : une seule APK à la fin (section 4).

L'ordre suit ce qui fausse le plus de lignes d'un rapport. Les lots R1 à R4 rendent le rapport lisible ; R5 à R7 enlèvent les faux échecs ; R8 et R9 sont du tri.

### R1. Une version, un carnet (D1, D2)
Fichiers : `Recette.kt` (objet de version seulement), `BenTestActivity.kt` (le titre), `Carnet.kt`, `Robot.kt` (ouverture du carnet), tests `V19BenTestTest.kt`, `RecetteRepriseTest.kt`.
- Acceptation 1 : « En ouvrant BenStudio Test, le titre donne le même numéro de version que la ligne “Version” du rapport. »
- Acceptation 2 : « Après une mise à jour de BenStudio Test, le premier rapport ne contient aucune ligne jouée avec l'ancienne version, et dit “carnet de la version d'avant mis de côté”. »
- Tests rouges : `VersionUniqueTest` (le titre vient du nom de version de l'appli ; plus aucun numéro tapé à la main dans `bentest/`) ; `CarnetParVersionTest` (un carnet écrit sous une version, ouvert sous une autre, repart vide et l'ancien est gardé à part).
- Remplace : les contrôles de numéro de `V19BenTestTest` et `RecetteRepriseTest` (à citer dans la fiche).

### R2. Qui est en faute : robot, téléphone ou appli (D4, D6, D10, D8)
Fichiers : `Reprise.kt`, `RecetteRobot.kt` (écriture du verdict, lignes 260-275 seulement), `InAppDriver.kt` (le message), test neuf `ClassementFauteTest.kt`.
- Acceptation 1 : « Dans la recette, un contrôle que le robot n'a pas su faire s'écrit “🤖 le robot n'a pas pu vérifier”, jamais “❌ ça ne marche pas”. »
- Acceptation 2 : « Une fermeture par le nettoyeur du téléphone s'écrit “le téléphone a fermé l'appli (nettoyeur)” et ne compte pas dans les plantages de l'appli. »
- Acceptation 3 : « Quand le même élément manque plusieurs fois de suite, le rapport le dit une fois : “même cause que le contrôle d'avant”. »
- Acceptation 4 : « Plus aucune phrase en anglais dans le rapport. »
- Tests rouges : un cas par classe, pris tels quels dans le carnet v33 (lignes recopiées sans nom de morceau) : élément introuvable, « n'apparaît pas » avec un écran qui n'est pas celui attendu, sortie « tuée par Android » avec nettoyeur, vraie exception de l'appli (doit rester « appli »).

### R3. La garde de charge ne décide plus des contrôles d'écran (D3, D18)
Fichiers : `Feux.kt`, `Rapport.kt`, `ScenariosTour10.kt` (le pas `scen=style:` seulement), tests `RapportGardeTest.kt`, `Tour10BenTestTest.kt`.
- Acceptation 1 : « Un contrôle qui regarde seulement l'écran va jusqu'au bout et donne ✅ ou ❌ même si le téléphone est chargé ; la charge s'écrit en note à côté. »
- Acceptation 2 : « “Coupé par la garde” n'apparaît plus que sur les tests qui mesurent le son. »
- Acceptation 3 : « Aucune raison n'est écrite deux fois dans une ligne. »
- Tests rouges : recette d'écran avec un pas « style » dont la charge est orange (attendu : le contrôle continue) ; ligne de rapport avec raison doublée. Remplace : le cas de `RapportGardeTest` qui attend le gris pour une recette d'écran (à citer).

### R4. Le contrôle avant départ et le rapport qui dit tout (D11, D13, D15, D16, D2 pour la durée)
Fichiers : `EssaiEclair.kt`, `Scenarios.kt` (rapport : lignes 2437-2600 seulement), `ToutTester.kt` (écran éteint seulement), test neuf `AvantDepartTest.kt`, `ScenariosTest.kt`.
- Acceptation 1 : « Si le volume est à 0 ou coupé, le robot le monte lui-même pour ses tests de son puis le remet ; s'il ne peut pas, il écrit “son non testé : volume coupé” et ne met aucun rouge. »
- Acceptation 2 : « Chaque “pas joué” est suivi de sa raison. »
- Acceptation 3 : « La durée du passage ne compte que le temps où le robot jouait. »
- Acceptation 4 : « Le robot ne demande plus d'éteindre l'écran pendant un passage automatique : ce test est rangé à part, “à faire à la main”. »
- Acceptation 5 : « La première page du rapport liste l'état du téléphone : volume, police, micro, nettoyeur vu ou non, batterie, mode économie. »
- Tests rouges : volume 0 puis pas « sonne » (attendu : aucun rouge) ; carnet avec un trou de 10 heures (attendu : durée sans le trou) ; test de mémoire sans capture (attendu : pas de phrase « capture pas prise »).

### R5. Trouver un élément plus bas, revenir à un état connu (D7, D6, D19, D9)
Fichiers : `InAppDriver.kt` (défilement), `ScenariosTour10.kt` (pas `pos`, `tap`), `Remise.kt`, `Scenarios.kt` (`versProjets`, `versStudio`, `dupliquer`), tests `InAppDriverTest.kt`, `ScenariosRemiseTest.kt`.
- Acceptation 1 : « Un bouton plus bas dans la page est trouvé : le robot fait défiler tout seul. »
- Acceptation 2 : « Après un contrôle raté, le suivant part du studio ; si le retour au studio échoue, le robot relance l'appli une fois et l'écrit. »
- Acceptation 3 : « “Dupliquer” marche en partant de n'importe quel écran, Pad Live compris ; s'il rate, la capture montre où le robot était. »
- Tests rouges : élément présent mais hors du cadre ; échec laissé sur un panneau ouvert, puis contrôle suivant ; `dupliquer` lancé avec le projet Pad Live devant. Après R2 (même fichier `InAppDriver.kt`) et R3, R4 (mêmes fichiers `ScenariosTour10.kt`, `Scenarios.kt`).

### R6. Les recettes périmées (D5, D17)
Fichiers : `RecetteRobot.kt` (les lignes de recettes), tests `RecetteVraieAppliTest.kt`, test neuf `RecettesElementsTest.kt`.
- Acceptation 1 : « Les contrôles du tuto, de l'assistant de style et des réglages Pad Live ouvrent le bon écran avant de vérifier. »
- Acceptation 2 : « “1 note”, “Do” et les autres textes français corrects sont acceptés. »
- Acceptation 3 (garde durable) : « Si un écran de l'appli change de nom d'élément, un test le dit en CI avant que Benjamin ne lance le robot. »
- Tests rouges : chaque recette fautive jouée sur les vrais écrans (comme `RecetteVraieAppliTest`) ; `RecettesElementsTest` : tout nom d'élément cité par une recette existe dans le code de l'appli (recherche de texte, sans lancer l'appli). Après R2 (même fichier).

### R7. La police, sans Benjamin (D12)
Fichiers : `ScenariosV19.kt`, `ScenariosTour10.kt` (scénarios « grand;… »), `Robot.kt` (réglage d'affichage du robot), test `Tour10BenTestTest.kt`.
- Acceptation : « Les contrôles en grande police se jouent dans le même passage, sans changer les réglages du téléphone et sans relancer. »
- Test rouge : scénario « grand » lancé avec la police du téléphone à 1.0 (attendu : il se joue, avec l'échelle demandée). Après R5.

### R8. La vidéo (D14) et R9. Le reste (D20, D21, anciens C)
- R8, fichiers `ToutTester.kt` (vidéo), `Epreuves.kt` : d'abord le test rouge sur les vrais écrans. Vert d'emblée = défaut de l'appli, il sort de ce plan et va au tri de l'appli. Acceptation : « Le test vidéo donne un fichier lisible, ou dit sur quel écran il s'est arrêté, capture jointe. »
- R9 : rejouer D20, D21 et les points C « tentés » par leurs tests existants ; aucun travail neuf si verts. Les mineurs du tour 9 (`arreter()` hors `finally` dans `Epreuves.kt`, tampon remis à 2, `quitterEnJouant` qui peut ouvrir un vrai projet, sonde lue par trois lecteurs) y entrent, le troisième en premier : le robot ne doit jamais ouvrir un projet de Benjamin.

Ordre : R1, R2, R3, R4 (un par discussion neuve, l'un après l'autre : ils se partagent `Recette.kt`, `RecetteRobot.kt`, `Rapport.kt`, `Scenarios.kt`), puis R5, R6, R7, puis R8, R9. Chaque lot : 3 ou 4 défauts au plus.

## 4. Prouver que le robot est fiable avant de l'envoyer

**Avant de compiler l'APK** (tout en JVM, sans téléphone) :
1. Tests `bentest` verts, garde transverse verte, `scripts/bentest/check-apk.sh` vert.
2. **Rejeu des vieux carnets.** Un test neuf (`RejeuCarnetsTest`) relit des carnets des rapports v32 et v33, nettoyés de tout nom de morceau et rangés en texte dans les ressources de test, et vérifie le rapport produit : 0 « ❌ ça ne marche pas » d'origine robot, 0 plantage pour une fermeture par le nettoyeur, 0 « coupé par la garde » sur un contrôle d'écran, 0 phrase en anglais, une seule version. C'est l'auto-test du robot : l'outil de mesure se vérifie avant de mesurer.
3. **Trois défauts plantés.** Trois tests donnent au robot une fausse appli avec un défaut connu (un bouton absent, un silence, une exception) : le robot doit dire « appli » les trois fois. Et trois pannes plantées du robot ou du téléphone (volume 0, élément plus bas, appli tuée) : il doit dire « robot » ou « téléphone » les trois fois.

**Après compilation, avant l'envoi à Benjamin** : les cinq premières minutes de la partie que Benjamin lancera sont jouées sur l'émulateur de la CI (ou en local), et le zip produit est relu. Sinon la réparation reste « tentée » et le message à Benjamin le dit.

**Ce qu'un rapport doit contenir pour ne pas être rejoué pour rien** (tout en première page, lisible sans ouvrir les autres fichiers) :
- la version et le commit (les mêmes que le titre), la date, la durée vraie ;
- l'état du téléphone au départ et à la fin : volume, police, micro autorisé, alarmes exactes, démarrage automatique, économie de batterie, mode audio obtenu ;
- **trois compteurs séparés** : « bugs de l'appli », « le robot n'a pas pu vérifier », « le téléphone a gêné » ; plus « pas joué » avec la raison ;
- pour chaque ligne des deux premiers compteurs : l'étape exacte, la capture, la liste des éléments vus, les 20 dernières lignes du carnet ;
- chaque fermeture de l'appli avec la raison donnée par Android, mot pour mot.

**Séparer « bug du robot » et « bug de l'appli » dans chaque rapport**, règle de tri en quatre questions, dans l'ordre :
1. Le téléphone a-t-il gêné (volume, nettoyeur, écran, permission) ? Oui : « téléphone », on ne lit pas plus loin.
2. Le robot a-t-il pu faire son geste (élément trouvé, écran attendu sur la capture) ? Non : « robot ». Un seul défaut pour toute une suite d'échecs sur le même élément.
3. Le geste est fait et l'appli répond mal (mauvais texte, silence avec volume correct, exception avec sa trace) : « appli ».
4. Dans le doute : « robot », et un test JVM sans robot tranche (règle du banc : « c'est l'outil » se prouve par un test sans l'outil, jamais par une impression).
Seul le compteur « appli » ouvre des défauts au tri de l'appli. Le compteur « robot » ouvre un lot de ce plan. But chiffré : sur le premier rapport d'après R1 à R6, moins de 5 lignes « robot » sur un passage complet, puis 0.

## 5. Ce que Benjamin fait sur son téléphone (une fois)

1. Paramètres, Applications, BenStudio Test : **Démarrage automatique** activé.
2. Même page, Économie de batterie : **Aucune restriction**.
3. Dans les applications récentes, appui long sur BenStudio Test : **cadenas** (verrouiller), pour que le nettoyeur ne la ferme pas.
4. Pendant un passage : ne pas appuyer sur « tout nettoyer », ne pas balayer l'appli.
5. Autoriser le **micro** et les **alarmes et rappels** quand BenStudio Test le demande.
6. Téléphone **branché**, **Ne pas déranger** activé, volume média vers la moitié (après R4 le robot le règle seul).
7. Lancer, poser le téléphone, envoyer le zip à la fin. Rien d'autre.

## Ce qui n'est pas vert

- Rien n'est réparé : ce fichier est un plan.
- À confirmer par leur test rouge avant d'y croire : D9 et D14 (robot ou appli ?), D18, D19, D20, D21, la cause exacte de D5 pour chaque recette.
- Les points C de novembre restent « tentés », jamais constatés par un rapport.
- Les rapports v29 à v31 n'ont été lus que pour le titre et le mode « Moteur seul » ; la colonne « versions » s'appuie surtout sur v32, v33 et `RETOURS.md`.
