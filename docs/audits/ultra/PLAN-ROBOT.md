# Plan de préparation : réparer le robot (BenStudio Test)

Date : 2026-12-12 (relu et corrigé le même jour : voir la dernière section). Demande de Benjamin : « Fait un plan de préparation pour réparer le robot car comme je vais passer par benstudio test tout le temps pour économiser du quota il faut un robot qui fonctionne avec tout ce que tu as appris avec tous les rapports. »

Ce fichier est un plan : aucun code n'a été touché. Sources lues : les rapports de Benjamin v29 à v33 (zips hors dépôt ; v32 et v33 relus ligne à ligne), `RETOURS.md`, `DECISIONS.md`, `ERREURS-PASSEES.md`, `PLAN-APRES-ROBOT.md`, `PLAN-BANC-FIABLE.md`, les six `tour-9-robot*.md`, et le code du robot à la tête de `eq/plan-robot` (`app/src/benTest/java/com/pocketstudio/bentest/`, noté `bentest/` plus bas).

**Le constat, vérifié dans les carnets.** Le zip v33 contient deux passages collés : ses 5 687 premières lignes de carnet sont le carnet v32 entier, à l'octet près ; viennent ensuite 612 lignes propres à la v33.
- Passage v33 (paquet « rapide ») : 19 étapes jouées, 1 échec (« Dupliquer »), 2 non mesurés, 8 feux orange sans aucun décrochage ; aucune recette jouée, aucune fermeture de l'appli.
- Passage v32 (paquet complet, 131 tests) : 144 feux, dont 51 verts, 23 orange, 33 rouges et 37 non concluants ; 4 fermetures par Android ; recette : 23 ✅, 19 ❌.
- Le rapport v33 réaffiche le passage v32 comme s'il était du jour : ses « 19 ❌ sur 99 » sont les 19 ❌ de la v32 (122 moins les 23 ✅), son « plantage » de latence est la fermeture de la v32.

Presque tous ces rouges et ces gris parlent du robot ou du téléphone, pas de l'appli. Tant que c'est ainsi, chaque zip coûte une lecture complète pour très peu de vrais bugs, et le même faux échec se lit deux fois.

## 1. Les défauts du robot vus dans les rapports

« Qui » : R = le robot se trompe ; T = le téléphone (réglage) et le robot ne le voit pas ; A = vrai bug de l'appli possible, à trier une fois le robot réparé. « v32* » = joué pendant le passage v32, puis réaffiché tel quel dans le rapport v33 (un seul passage, pas deux).

| N° | Ce que Benjamin voit | Versions | Cause probable (code du robot) | Qui, et la preuve |
|---|---|---|---|---|
| D1 | Le titre dit « BenStudio Test v26 » sur toutes les versions | v29 à v33 | `bentest/Recette.kt:7-9` : numéro 26 tapé à la main, affiché par `BenTestActivity.kt:227` ; le rapport, lui, lit le vrai nom (`Robot.kt:420`) | R : deux zips de versions différentes portent le même titre « v26 » avec deux commits différents |
| D2 | Le rapport d'une version commence par le carnet de la version d'avant ; « passage de 1209 min » | v33 | Le carnet n'est ni vidé ni rangé au changement de version (`Carnet.kt:35` `clear()` n'est appelé que par « Tout recommencer », `Robot.kt:345`) ; une ligne de carnet ne porte ni version ni numéro de passage ; la durée est une soustraction d'horloge (`Scenarios.kt:2588-2593`). Garder le carnet à la mise à jour était voulu (BENTEST-V17) : il faut le ranger à part, pas l'effacer | R, prouvé : le carnet v32 est le début du carnet v33 à l'octet près ; 1209 min 50 s = de la première ligne (la veille) à la dernière ; la ligne Latence « 65 466 s » = de son départ la veille à la fermeture du lendemain |
| D3 | 18 contrôles d'écran « non concluants : coupé par la garde » dès qu'une recette lance un style ; un contrôle de noms de pads ❌ pour « 1 décrochage » (CMA-99) | v32* | Un contrôle qui ne regarde que l'écran reçoit quand même le feu de charge audio : `Feux.kt:25-47` le passe en gris, `Rapport.kt:62-64` et `:242` l'écrivent « coupé » ; la recette s'arrête au lieu de finir son contrôle d'écran | R : 18 étapes, toutes « pire bloc vrai 72 à 107 % » (sous le seuil rouge de 150 %), sur des tests qui ne mesurent pas le son |
| D4 | La recette affiche « ❌ ça ne marche pas » quand c'est le robot qui n'a pas trouvé son bouton | v32* (19 ❌) | `RecetteRobot.kt:270` écrit tout feu rouge en `Recette.Reponse.NON` (`Recette.kt:36`), y compris « n'apparaît pas » (`ScenariosTour10.kt:148`) qui est rouge alors que « introuvable » (`:102`, `:327`) est gris | R pour au moins 7 des 19 (4 `tuto_kit`, 2 `wizard_style_packs`, 1 `padlive_settings`) : la liste des éléments vus montre un autre écran que l'attendu |
| D5 | « tuto_kit n'apparaît pas » (4 fois) ; « wizard_style_packs » (2 fois) ; « padlive_settings » (1 fois) | v32* | Recettes `RecetteRobot.kt:37, 39, 40, 44` (tuto), `:45-46` (assistant de style), `:56` (réglages Pad Live). Vu à l'écran : le studio au lieu du tuto ; l'assistant resté sur les familles ; le choix de son d'un pad au lieu des réglages | R probable (chemin périmé) ou A (l'écran ne s'ouvre pas) : le test rouge de chaque recette sur les vrais écrans tranche. Les recettes du tuto ont toutes été jouées volume coupé (lien non prouvé) |
| D6 | Un bouton manque, puis les 5 à 8 contrôles suivants ratent sur le même bouton | v16-v17 (onglet Structure), v23 (ouverture de la timeline), v32* (`remix_cut_thumb` 8 fois) | La remise existe déjà (`Remise.kt` : ferme plein écran, fenêtres, feuilles ; remet à zéro après trois échecs de suite sur la même cible), mais elle ne compte que les échecs de scénario, pas les feux rouges ou gris des recettes ; `Reprise.kt:31-50` ne classe « robot » qu'un « nothing tagged » qui suit un échec | R : même message sur 8 contrôles de suite, le premier seul apporte une information |
| D7 | « … est hors de l'écran : sa place ne se lit pas » (5 fois) | v32* | Le robot ne fait pas défiler jusqu'à l'élément avant de lire sa place : `ScenariosTour10.kt:201` et `:387` | R : l'élément existe (il est trouvé), il est seulement plus bas |
| D8 | Phrases en anglais dans le rapport : « nothing tagged … after 15000 ms » | toutes | `bentest/InAppDriver.kt:175` | R : texte du robot |
| D9 | « Dupliquer » rate au bout de 15 s, puis « renommer » et « supprimer la copie » sont non mesurés | v33 (seul échec propre à ce passage) | `Scenarios.kt:1487-1491` `versProjets()` attend l'écran des projets 15 s (attente par défaut) | La liste des éléments du premier échec montre le studio, onglet Structure, juste après le test « ajouter un break » ; le bouton `top_projects` est là, l'écran des projets ne vient pas. Ce n'est pas le Pad Live. R (toucher sans effet) ou A (le bouton ne répond pas dans cet état) : test rouge depuis cet état exact |
| D10 | Des « plantages » qui n'en sont pas : Android a fermé l'appli | v32 : 4 fermetures (latence, endurance, 2 recettes), dont 2 comptées « plantages » ; v33 : aucune, celle de latence est réaffichée | `Reprise.kt:31-50` : un arrêt compte « plantage de l'appli » dès que la raison n'est pas vide ; `:65-86` lit pourtant « tuée par Android ». Le rapport v32 écrit à la fois « 💥 plantage » et « rejouée » pour la même étape | T : les 4 raisons disent « SwipeUpClean » = l'appli balayée hors des applis récentes (geste, ou bouton « tout nettoyer ») ; le robot ne peut pas savoir lequel. Même sujet que l'ancien C13 |
| D11 | 6 étapes rouges « pas de son 3 s après le départ » (2 restent ❌ dans la recette) | v32* | `ScenariosTour10.kt:133-134` : le pas `sonne` veut « lecture en cours et crête > 0,001 ». Cette crête est lue dans le moteur (`EssaiEclair.kt:9-21`) : le volume du téléphone n'y change rien. Lors des 6 rouges le volume était à 80 puis 40 sur 150, et les crêtes lues valent 1e-36 à 1e-6 : le moteur ne jouait pas | **Pas T** (le plan d'origine accusait le volume à 0 : faux). R ou A, à trier recette par recette : écoute d'un son de la bibliothèque (DIALOG-16) ; bouton d'enregistrement du Pad Live puis `sonne` (LP-39, LP-05, LP-09) ; choix de son d'un pad resté ouvert après un échec d'avant (LP-29, LP-53 : voir D6) |
| D12 | « à faire avec la grande police » : le robot demande à Benjamin de changer la police et de relancer | v23 (2 fois), v32 (2 étapes) | `ScenariosTour10.kt:37` lit la police du téléphone, `:400` renvoie la consigne ; scénarios « grand;… » `:489-520`, `ScenariosV19.kt:36-37` | R si le robot peut agrandir la police de son propre écran sans toucher au téléphone (à prouver en JVM, voir R7) |
| D13 | Test « écran éteint » non concluant : « l'écran ne s'est pas éteint en 5 min » | v32 | `ToutTester.kt:441-456` : le robot relâche l'écran (`garderEcran(false)`) et attend 5 min que le téléphone se mette en veille tout seul ; il ne demande rien à Benjamin | T : la veille réglée sur le téléphone est plus longue que l'attente. Le robot peut lire ce délai avant d'attendre |
| D14 | Vidéo : « nothing tagged video_create after 30000 ms », puis « vidéo : pas de fichier » | v32 (pas rejoué en v33) | `ToutTester.kt:206-213` (attente du bouton), `Epreuves.kt:362` | À trier : A si l'écran d'export vidéo ne s'ouvre pas, R si le robot part du mauvais écran ; test rouge sur les vrais écrans d'abord |
| D15 | 4 tests « pas joué » sans dire pourquoi ; le carnet passe du test 17 au 19 puis au 21 sans une ligne pour le 18 et le 20 | v33 | `Scenarios.kt:2437` et `:2553` : aucune raison écrite (sans doute « pas dans le paquet rapide ») | R : le rapport doit dire « pas joué parce que … » |
| D16 | « capture pas prise, tags pas écrits » sur les tests de mémoire et d'images | v33 | `Scenarios.kt:2570` l'écrit même pour un test qui ne prend jamais de capture | R : phrase sans objet qui fait croire à une panne |
| D17 | Verdicts faux par mauvaise lecture d'un texte | v32* | `RecetteRobot.kt:104` (SONS-44 : « 1 note » refusé, motif « N notes ») ; `:102` (SONS-21 : la recette lit la tonalité sans l'avoir réglée) ; `:126` (CMA-39) et SEA-15 : « null » lu à la place d'un texte. Ces contrôles sont marqués « en attente » dans la recette et joués quand même | R pour SONS-44 et SONS-21 ; « null » peut être un vrai défaut d'affichage (A possible) : à trier |
| D18 | Le texte « pire bloc vrai … » écrit deux fois dans la même ligne | v33 | `Rapport.kt:248-249` ajoute la raison après un texte qui la contient déjà ; même doublon dans le détail du résumé (`Scenarios.kt`) ; à confirmer par le test rouge | R |
| D19 | Notes de remise à chaque test : « “Plus tard” touché, la bienvenue reste », « le studio n'est pas devant, il est rouvert », « retour en haut du Mix » 2 à 4 fois par test | v32, v33 (dès la 1re étape) | Remise à zéro (`Remise.kt`, `Scenarios.kt:1493` `versStudio()`) ; cause non vérifiée. Le robot s'en sort seul : c'est du bruit plus qu'une panne | R mineur, à confirmer |
| D20 | Après la fin d'une partie, seul « Tout recommencer » ramène au menu | v24 | `BenTestActivity.kt:335-342` montre déjà un bouton « Retour au menu » | R ; sans doute réglé, à rejouer |
| D21 | La pastille flottante de retours passe sous le doigt du robot | v16-v17 | Bulle affichée pendant le passage (`Robot.kt:318`) | R ; réglé depuis d'après les rapports suivants, garder son test |
| D22 | Le rapport du jour réaffiche les verdicts d'un passage d'avant sans le dire : 19 ❌ de recette, « plantage » de latence, 18 « coupé par la garde » | v33 | Rapport, résumé et recette sont bâtis sur tout le carnet et sur les réponses gardées ; aucun verdict ne porte sa version ni sa date | R, le plus coûteux : `RETOURS.md` écrit « SwipeUpClean, encore » pour une seule et même fermeture, et le premier jet de ce plan comptait « v32, v33 » pour huit défauts d'un seul passage |
| D23 | 8 étapes sur 19 « 🟠 à surveiller » sans aucun décrochage (pire bloc 72 à 121 %, écart 2,8 à 3,7 blocs) ; « indicatif v27 : N % des blocs lourds » sur chaque ligne | v33 (23 orange en v32) | Seuils d'orange de `Feux.kt` | À décider par le chef : mesure utile de l'appli (alors une ligne de synthèse, pas 8 oranges) ou bruit du robot |
| D24 | « Mémoire et images lentes » ❌ à chaque rapport | v21, v23, v32, v33 | Jamais trié : seuil du robot, variante de test plus lente que la vraie appli, ou appli | À trier une fois, par une mesure sans robot |
| D25 | Le volume change dix fois pendant le passage (110, 100, 0 coupé, 50, 0, 10, 110, 80, 40, 90 sur 150) ; le résumé écrit « Son : allumé », lu une seule fois | v32 | Le robot règle et remet lui-même le volume pour ses écoutes au micro (`MicroReel.kt:114-121`) ; Benjamin a pu aussi toucher les boutons : non tranché. Ne gêne que les tests qui écoutent par le micro (ancien C14) | R ou T, à confirmer |
| D26 | Le titre affiche « BenStudio Test v26 » alors que la v33 (0.22.33) est installée ; plusieurs numéros de version différents dans le code | v33 | Consigne de Benjamin (2026-12-13) : un seul numéro de version, lu à une seule source (versionName de la compilation), affiché sur la page d'accueil de BenStudio Test ; faire le tri dans le code pour supprimer les autres numéros écrits à la main | R, rangé dans R1 |

Défauts anciens (novembre, liste C1 à C15 de `PLAN-APRES-ROBOT.md`) marqués « tentés » au tour 9 et jamais constatés par un rapport : oracle de montée (C8), nom des pads du Live (C11), piste non nettoyée (C10), latence sans permission micro (C5), fermeture à la main comptée plantage (C13 : revenu en D10), volume bas (C14 : voir D25), écart divisé par un bloc variable (C3), phrase de réussite mal lue (C2). Ils restent « tentés ».

Pour le tri de l'appli (pas des défauts du robot) : CMA-89 (une piste audio change de place à l'écran) ; MMAP refusé et « Moteur seul » à revoir sur techno et pop.

## 2. Ce qu'on a appris (ce qui a été tenté et a raté)

1. **Annoncer « réparé » sans avoir joué la partie.** v19 : la réparation du Pad Live (8 $) a été annoncée faite ; Benjamin a renvoyé la v19, toujours 2 fois 4 minutes de pads. La vraie cause était ailleurs (le robot attendait un studio qui ne vient pas quand le projet Pad Live est ouvert). Règle déjà écrite : une réparation du robot reste « tentée » tant qu'elle n'a pas joué, sur un appareil ou un émulateur, les premières minutes de la partie que Benjamin lance.
2. **Changer la version sans son test.** Deux fois (CI 1043 et 1094 rouges) : `V19BenTestTest` et `RecetteRepriseTest` vérifient le numéro. Le numéro tapé à la main est la cause de D1 : il doit disparaître, pas être corrigé une fois de plus.
3. **Tester le robot sous Robolectric seulement.** Vidéo, démarrage à froid, arrêt brutal y sont « non mesurés » : le robot paraît vert en CI et rate sur le téléphone. Les tests JVM prouvent la logique (classement, textes, compteurs), pas le chemin sur le vrai écran.
4. **Les recettes écrites à la main vieillissent.** Chaque changement d'écran de l'appli casse une recette sans rien casser en CI (D5). ROBOT-V21 les a déjà réparées une fois à la main ; sans test qui vérifie que les éléments nommés existent encore, elles ont re-vieilli.
5. **Un échec en entraîne d'autres.** v16-v17 (28 hors liste après un onglet manquant), v23, v32 (8 fois le même bouton). La remise a déjà été reprise quatre fois (v18, v19, v21, v25) : il faut l'étendre aux recettes, pas la réécrire.
6. **Le téléphone n'est pas un banc.** Appli balayée des récentes (v32, 4 fois), volume qui bouge, police, veille de l'écran, micro, MMAP refusé. Le robot note ces états mais joue quand même.
7. **La garde de charge est allée trop loin.** v26 a ajouté « coupé par la garde » pour ne plus mettre rouge une charge du téléphone. Résultat en v32 : 18 contrôles d'écran perdus. Il ne faut pas une garde de plus : une mesure de charge ne décide pas d'un contrôle qui ne porte pas sur le son.
8. **Un rapport qui mélange deux passages ne se lit pas.** v33 : compteurs de la v32, durée de 20 heures, lignes de la veille. Le chef et le premier jet de ce plan s'y sont trompés (D22).
9. **Les gros lots coûtent cher.** Coûts relevés dans `DECISIONS.md` : 30,52 $ pour le lot qui avait pris un rapport entier plus trois retours de CI, 28,2 $ pour un lot non coupé, 5,63 $ pour un lot de 4 défauts. Règle déjà prise : un lot BenStudio Test = 3 ou 4 défauts, compilation locale sans attendre la CI.
10. **Compiler dans un dossier neuf rate deux fois** sans `local.properties` ni sous-modules : `git submodule update --init` et `local.properties` avant toute compilation locale.
11. **Accuser le téléphone sans regarder la mesure.** Le premier jet rangeait « pas de son » sous « volume à 0 » ; la mesure vient du moteur et le volume était à 80 (D11). Un verdict « c'est le téléphone » se prouve comme un verdict « c'est le banc » : par la ligne du carnet et le code de la mesure.

## 3. Les lots de réparation, dans l'ordre

Règles communes : zone `bentest` seule (jamais le code de l'appli) ; un fichier = un seul lot ouvert ; tests rouges en JVM sous `app/src/test/java/com/pocketstudio/bentest/` (59 classes aujourd'hui) ; chaque lot finit par les classes `bentest` que son lot touche et par `scripts/bench/garde-transverse.sh`. `scripts/bench/garde-classes.txt` ne contient aujourd'hui qu'une classe du robot (`RecetteRepriseTest`) : chaque lot propose au chef d'y ajouter ses tests neufs. Aucun lot ne compile d'APK : une seule APK à la fin (section 4). Un test rouge qui sort vert en JVM alors que le défaut est dans un rapport ne vaut pas « déjà fait » : le défaut passe à la preuve sur émulateur (section 4).

| Fichier partagé | Lots, dans l'ordre |
|---|---|
| `Rapport.kt` | R1, puis R3 |
| `Robot.kt` | R1, puis R7 |
| `RecetteRobot.kt`, `Recette.kt` | R1 (`Recette.kt`), R2, puis R6a, R6b |
| `InAppDriver.kt` | R2, puis R5 |
| `ScenariosTour10.kt` | R3, puis R5, puis R7 |
| `ToutTester.kt` | R4a, puis R8 |
| `Scenarios.kt` | R4b, puis R5 |

Ordre : R1, R2, puis R3 et R6a en même temps (aucun fichier commun), R6b, R4a, R4b, R5, R7, R8, R9. Un lot par discussion neuve. R1 et R2 rendent le rapport lisible ; R3 et R6 enlèvent le plus de faux échecs (18 gris et une quinzaine de ❌).

### R1. Un passage, une version, un carnet (D1, D2, D22, D26)
Fichiers : `Recette.kt` (objet de version, réponses gardées), `BenTestActivity.kt` (le titre), `Carnet.kt`, `Robot.kt` (ouverture du carnet), `Rapport.kt` (en-tête et section des passages d'avant), tests `V19BenTestTest.kt`, `RecetteRepriseTest.kt`.
- Acceptation 1 : « En ouvrant BenStudio Test, le titre donne le même numéro de version que la ligne “Version” du rapport. »
- Acceptation 2 : « Après une mise à jour, le rapport ne compte que ce qui a été joué avec la nouvelle version ; le carnet d'avant est gardé dans le zip, dans un fichier à part. »
- Acceptation 3 : « Chaque ❌, chaque plantage et chaque “non concluant” du rapport et de la recette dit sa version et sa date ; ce qui n'a pas été rejoué aujourd'hui est rangé sous “Passages d'avant, pas rejoués” et ne compte pas dans le verdict du jour. »
- Tests rouges : `VersionUniqueTest` (plus aucun numéro tapé à la main dans `bentest/`) ; `CarnetParVersionTest` (un carnet écrit sous une version, ouvert sous une autre : l'ancien est rangé à part) ; un carnet « passage complet puis passage rapide » : le verdict du jour ne compte que le second. Une reprise après fermeture reste le même passage.
- Remplace : les contrôles de numéro de `V19BenTestTest` et `RecetteRepriseTest` (à citer dans la fiche).

### R2. Qui est en faute : robot, téléphone ou appli (D4, D6 pour le compte, D10, D8)
Fichiers : `Reprise.kt`, `RecetteRobot.kt` (écriture du verdict, lignes 260-275 seulement), `InAppDriver.kt` (le message), test neuf `ClassementFauteTest.kt`.
- Acceptation 1 : « Dans la recette, un contrôle que le robot n'a pas su faire (élément introuvable, hors de l'écran, coupé) s'écrit “🤖 le robot n'a pas pu vérifier”, jamais “❌ ça ne marche pas”. »
- Acceptation 2 : « Une appli balayée des applis récentes s'écrit “le téléphone a fermé l'appli (balayée ou nettoyée)”, ne compte pas dans les plantages, et n'est plus écrite à la fois “plantage” et “rejouée”. Au retour, le robot le dit à l'écran. »
- Acceptation 3 : « Quand le même élément manque plusieurs fois de suite, le rapport le dit une fois : “même cause que le contrôle d'avant”. »
- Acceptation 4 : « Plus aucune phrase en anglais dans le rapport. »
- Limite à écrire dans la fiche : un « n'apparaît pas » après des gestes réussis ne se classe pas tout seul (recette périmée ou appli). Il reste ❌ avec « à confirmer » ; c'est R6 qui enlève les recettes périmées.
- Tests rouges : un cas par classe, pris tels quels dans le carnet v32 (sans nom de morceau ni de projet) : élément introuvable, « n'apparaît pas » avec un autre écran, les 4 sorties « SwipeUpClean », vraie exception de l'appli (doit rester « appli »).

### R3. La charge audio ne décide plus des contrôles d'écran (D3, D18, D23)
Fichiers : `Feux.kt`, `Rapport.kt`, `ScenariosTour10.kt` (le pas `scen=style:` seulement), tests `RapportGardeTest.kt`, `Tour10BenTestTest.kt`.
- Acceptation 1 : « Un contrôle qui regarde seulement l'écran va jusqu'au bout et donne ✅ ou ❌ même si le téléphone est chargé ; la charge et les décrochages s'écrivent en note à côté. »
- Acceptation 2 : « “Coupé par la garde” n'apparaît plus que sur les tests qui mesurent le son. »
- Acceptation 3 : « Aucune raison n'est écrite deux fois dans une ligne. »
- Acceptation 4 (si le chef tranche D23 ainsi) : « Un test sans décrochage n'est pas orange pour sa seule charge ; la charge est résumée en une ligne. »
- Tests rouges : recette d'écran avec un pas « style » dont la charge est orange, puis avec 1 décrochage (attendu : le contrôle continue) ; ligne de rapport avec raison doublée. Remplace : le cas de `RapportGardeTest` qui attend le gris pour une recette d'écran (à citer).

### R6a. Les recettes périmées (D5) et R6b. Les textes et le son (D17, D11)
Fichiers : `RecetteRobot.kt` (les lignes de recettes), tests `RecetteVraieAppliTest.kt`, test neuf `RecettesElementsTest.kt`. Deux discussions, l'une après l'autre.
- R6a, acceptation 1 : « Les contrôles du tuto, de l'assistant de style et des réglages Pad Live ouvrent le bon écran avant de vérifier. »
- R6a, acceptation 2 (garde durable, à écrire en premier) : « Si un écran de l'appli change de nom d'élément, un test le dit en CI avant que Benjamin ne lance le robot. »
- R6b, acceptation 1 : « “1 note” est accepté ; la recette de tonalité règle la tonalité avant de la lire ; un contrôle “en attente” n'est pas joué. »
- R6b, acceptation 2 : « Un contrôle “le son sort” lance vraiment une lecture avant d'écouter ; s'il reste rouge, le rapport dit si la lecture était partie. »
- Tests rouges : chaque recette fautive jouée sur les vrais écrans (comme `RecetteVraieAppliTest`) ; `RecettesElementsTest` : tout nom d'élément cité par une recette existe dans le code de l'appli (recherche de texte, sans lancer l'appli). Un rouge qui reste rouge sur les vrais écrans avec une recette juste = défaut de l'appli : il sort de ce plan avec sa preuve (« null », son de la bibliothèque, enregistrement du Pad Live).

### R4a. Avant le départ (D25, D13) et R4b. Le rapport qui dit tout (D15, D16, durée de D2, D18 côté résumé)
- R4a, fichiers : `EssaiEclair.kt`, `MicroReel.kt`, `ToutTester.kt` (écran éteint seulement), test neuf `AvantDepartTest.kt`.
  - « Le robot ne touche au volume que pour ses écoutes au micro, l'écrit, et le remet ; le rapport donne le volume au départ, à la fin et à chaque changement. »
  - « Le test “écran éteint” lit d'abord le délai de veille du téléphone : s'il dépasse son attente, il écrit “pas joué : veille réglée à N min” au lieu d'attendre 5 minutes pour rien. »
  - Tests rouges : volume changé en cours de passage (attendu : une ligne par changement) ; veille à 10 min (attendu : « pas joué », avec la raison).
- R4b, fichiers : `Scenarios.kt` (rapport : lignes 2437-2600 seulement), test `ScenariosTest.kt`.
  - « Chaque “pas joué” est suivi de sa raison. » « La durée du passage ne compte que le temps où le robot jouait. » « La première page liste l'état du téléphone : volume, police, veille, micro, batterie, mode économie, mode audio obtenu, fermetures par Android. »
  - Tests rouges : carnet avec un trou de 18 heures (attendu : durée sans le trou) ; test de mémoire sans capture (attendu : pas de « capture pas prise ») ; test hors paquet (attendu : « pas joué : hors du paquet rapide »).

### R5. Trouver un élément plus bas, revenir à un état connu (D7, D6, D19, D9)
Fichiers : `InAppDriver.kt` (défilement), `ScenariosTour10.kt` (pas `pos`, `tap`), `Remise.kt`, `Scenarios.kt` (`versProjets`, `versStudio`, `dupliquer`), tests `InAppDriverTest.kt`, `ScenariosRemiseTest.kt`.
- Acceptation 1 : « Un bouton plus bas dans la page est trouvé : le robot fait défiler tout seul. »
- Acceptation 2 : « Après un contrôle de recette raté ou non concluant, le suivant part du studio, tout panneau fermé ; si le retour échoue, le robot relance l'appli une fois et l'écrit. »
- Acceptation 3 : « “Dupliquer” marche en partant du studio, onglet Structure, juste après un break ajouté (l'état du rapport v33) ; s'il rate, le rapport dit sur quel écran le robot était. »
- Acceptation 4 : « Les notes de remise ne s'écrivent qu'une fois par test. »
- Tests rouges : élément présent mais hors du cadre ; recette ratée en laissant le choix de son d'un pad ouvert, puis recette suivante ; `dupliquer` lancé depuis l'état de l'acceptation 3.

### R7. La police, sans Benjamin (D12)
Fichiers : `ScenariosV19.kt`, `ScenariosTour10.kt` (scénarios « grand;… »), `Robot.kt` (réglage d'affichage du robot), test `Tour10BenTestTest.kt`.
- Acceptation : « Les contrôles en grande police se jouent dans le même passage, sans changer les réglages du téléphone et sans relancer. »
- Test rouge : scénario « grand » lancé avec la police du téléphone à 1.0 (attendu : il se joue, avec l'échelle demandée).
- Porte de sortie : si la police ne peut pas s'agrandir sans toucher au code de l'appli, le lot s'arrête là. Ces contrôles sortent du passage automatique, rangés « à faire à la main », et ne comptent plus « non concluants ».

### R8. La vidéo et les images lentes (D14, D24) et R9. Le reste (D20, D21, anciens C)
- R8, fichiers `ToutTester.kt` (vidéo), `Epreuves.kt` : d'abord le test rouge sur les vrais écrans. Vert d'emblée = défaut de l'appli ou du téléphone, il sort de ce plan et va au tri de l'appli. Acceptation : « Le test vidéo donne un fichier lisible, ou dit sur quel écran il s'est arrêté, capture jointe. » D24 : une mesure des images lentes sans robot (même écran, même téléphone ou émulateur) dit si le rouge vient du robot.
- R9 : rejouer D20, D21 et les points C « tentés » par leurs tests existants ; aucun travail neuf si verts. Les mineurs du tour 9 (`arreter()` hors `finally` dans `Epreuves.kt`, tampon remis à 2, `quitterEnJouant` qui peut ouvrir un vrai projet, sonde lue par trois lecteurs) y entrent, le troisième en premier : le robot ne doit jamais ouvrir un projet de Benjamin.

## 4. Prouver que le robot est fiable avant de l'envoyer

**Avant de compiler l'APK** (tout en JVM, sans téléphone) :
1. Tests `bentest` verts, garde transverse verte, `scripts/bentest/check-apk.sh` vert.
2. **Rejeu des vieux carnets.** Un test neuf (`RejeuCarnetsTest`) relit le carnet du passage v32 et le carnet « v32 puis v33 collés », nettoyés de tout nom de morceau ou de projet et rangés en texte dans les ressources de test. Il vérifie le rapport produit : le verdict du jour ne compte que les 19 étapes de la v33 ; les 4 fermetures « SwipeUpClean » sont « téléphone » ; 0 « coupé par la garde » sur un contrôle d'écran ; 0 « ❌ ça ne marche pas » pour un élément introuvable ; les 6 « pas de son » ne sont pas rangés « téléphone » ; 0 phrase en anglais ; chaque verdict a sa version et sa date. C'est l'auto-test du robot : l'outil de mesure se vérifie avant de mesurer.
3. **Trois défauts plantés.** Trois tests donnent au robot une fausse appli avec un défaut connu (un bouton absent, un silence du moteur, une exception) : le robot doit dire « appli » les trois fois. Et trois pannes plantées du robot ou du téléphone (élément plus bas, appli balayée, veille trop longue) : il doit dire « robot » ou « téléphone » les trois fois.
4. **Bornes chiffrées** (déjà adoptées dans `DECISIONS.md` pour se fier au robot) : non mesurés ≤ 10 % des tests joués ; zéro « réussi » sans mesure.

**Après compilation, avant l'envoi à Benjamin** : les cinq premières minutes de la partie que Benjamin lancera sont jouées sur l'émulateur de la CI (ou en local), et le zip produit est relu. Sinon la réparation reste « tentée » et le message à Benjamin le dit. L'émulateur prouve le chemin, pas le téléphone : le premier envoi demande donc le paquet « rapide » seul ; le passage complet ne se demande que si le rapide revient sans ligne « robot ».

**Ce qu'un rapport doit contenir pour ne pas être rejoué pour rien** (tout en première page, lisible sans ouvrir les autres fichiers) :
- la version et le commit (les mêmes que le titre), le paquet joué, la date, la durée vraie ;
- ce qui est du jour et ce qui vient d'un passage d'avant, séparés, chacun avec sa version ;
- l'état du téléphone au départ et à la fin : volume, police, veille, micro autorisé, économie de batterie, mode audio obtenu ;
- **trois compteurs séparés** : « bugs de l'appli », « le robot n'a pas pu vérifier », « le téléphone a gêné » ; plus « pas joué » avec la raison ;
- pour chaque ligne des deux premiers compteurs : l'étape exacte, la capture, la liste des éléments vus, les 20 dernières lignes du carnet ;
- chaque fermeture de l'appli avec la raison donnée par Android, mot pour mot.

**Séparer « bug du robot » et « bug de l'appli » dans chaque rapport**, règle de tri en quatre questions, dans l'ordre :
1. Le téléphone a-t-il gêné, preuve dans le carnet (fermeture par Android, veille, permission, volume pour un test au micro) ? Oui : « téléphone ». Un volume bas n'explique jamais un silence mesuré dans le moteur.
2. Le robot a-t-il pu faire son geste (élément trouvé, écran attendu dans la liste des éléments vus) ? Non : « robot ». Un seul défaut pour toute une suite d'échecs sur le même élément.
3. Le geste est fait et l'appli répond mal (mauvais texte, silence alors que la lecture est lancée, exception avec sa trace) : « appli ».
4. Dans le doute : « robot », et un test JVM sans robot tranche (règle du banc : « c'est l'outil » se prouve par un test sans l'outil, jamais par une impression).

Seul le compteur « appli » ouvre des défauts au tri de l'appli. Le compteur « robot » ouvre un lot de ce plan. But chiffré : sur le premier passage complet d'après R1 à R6, moins de 5 lignes « robot », puis 0.

## 5. Ce que Benjamin fait sur son téléphone (une fois)

1. Dans les applications récentes, appui long sur BenStudio Test : **cadenas** (verrouiller). C'est la cause prouvée des 4 fermetures de la v32.
2. Pendant un passage : ne pas balayer l'appli, ne pas appuyer sur « tout nettoyer », ne pas toucher aux boutons de volume.
3. Paramètres, Applications, BenStudio Test : **Démarrage automatique** activé.
4. Même page, Économie de batterie : **Aucune restriction**.
5. Autoriser le **micro** (et les **alarmes et rappels** si BenStudio Test le demande).
6. Téléphone **branché**, **Ne pas déranger** activé (pas le mode Silencieux, qui peut couper le son des médias), volume média vers la moitié au départ.
7. Lancer, poser le téléphone, envoyer le zip à la fin. Rien d'autre.

Les noms de menus sont ceux de HyperOS et peuvent avoir changé sous Android 17 : si un réglage ne se trouve pas en une minute, Benjamin le dit et on passe. La veille de l'écran n'est pas à régler (R4a s'en charge).

## Ce qui n'est pas vert

- Rien n'est réparé : ce fichier est un plan.
- À confirmer par leur test rouge avant d'y croire : D9 et D14 (robot ou appli ?), D11 et D5 recette par recette, D18, D19, D20, D21, D25 (qui change le volume).
- À décider par le chef : D23 (les oranges sans décrochage) ; à trier une fois : D24.
- Les points C de novembre restent « tentés », jamais constatés par un rapport.
- Les rapports v29 à v31 n'ont été lus que pour le titre et le mode « Moteur seul ».

## Relecture (Fable élevé)

Relecture du 2026-12-12 par une discussion qui n'a pas écrit le plan, code `bentest/` et carnets v32 et v33 en main.
- Trouvé : le carnet v33 commence par le carnet v32 entier (à l'octet près). Le premier jet comptait donc deux fois le même passage : colonne « Versions » refaite (« v32* »), constat du début réécrit avec les vrais chiffres, D22 ajouté et rangé dans R1.
- D11 retourné : « pas de son » ne vient pas du volume (mesure lue dans le moteur, volume à 80 puis 40) ; il passe de « téléphone » à « robot ou appli », dans R6b. Leçon 11 ajoutée.
- D13 corrigé : le robot attend la veille automatique, il ne demande rien à Benjamin. D9 corrigé : le studio était devant, pas le Pad Live ; test rouge et acceptation refaits.
- D10 : 4 fermetures en v32 et aucune en v33, toutes « balayée des récentes ». D5 : 4 fois et non 5, lignes exactes. D3, D6, D17 à D21 : lignes et preuves précisées. Leçon 9 : le lot à 30,52 $ avait pris un rapport entier, pas 2 défauts.
- Ajoutés : D23 (oranges sans décrochage), D24 (images lentes jamais triées), D25 (volume qui bouge, que le robot règle aussi lui-même).
- Lots : tableau « fichier partagé, lots dans l'ordre » (l'ancienne liste citait des fichiers non partagés) ; R4 coupé en deux et R6 en deux (règle des 3 ou 4 défauts) ; R6 avancé ; porte de sortie pour R7 ; limite de R2 écrite ; `garde-classes.txt` n'a qu'une classe du robot.
- Section 4 : rejeu sur les deux carnets réels, bornes de `DECISIONS.md`, premier envoi en paquet « rapide ». Section 5 : cadenas en tête, volume, menus incertains.
- Reste incertain : D9, D14, D11 et D5 (robot ou appli) tant que leur test rouge n'existe pas ; qui change le volume (D25) ; le lien entre volume coupé et tuto ; la faisabilité de R7 en JVM ; les libellés HyperOS ; les tests 18 et 20 absents du carnet v33 ; v29 à v31 non relus ; « contrôles en attente joués » (D17) vu une fois, à revérifier.
