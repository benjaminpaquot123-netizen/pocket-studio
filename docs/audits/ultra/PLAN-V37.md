# Plan de la v37 : contrôler les corrections et couvrir toute l'appli, au moindre coût

Écrit le 2026-12-16 par la discussion PLAN-V37 (lecteur-trieur), sur la base `5ae20e9e9`.
But de Benjamin : « continuer avec la V37 avec de nouveaux scénarios et les contrôles des corrections pour pas perdre du temps mais sans dépenser de quota et en étant efficient pour débugger au maximum à moindre coût ».
Fichiers joints : `CONTROLES-V37.tsv` (458 corrections à contrôler) et `SCENARIOS-V37.tsv` (1 025 scénarios neufs).
Rien n'a été compilé, joué ni corrigé ici : ce plan lit, trie et compte.

## a. Le compteur du jour, en quatre lignes

| Ligne | Nombre | D'où il vient |
|---|---|---|
| Trouvés | 698 au moins | 573 de `TRI-BASE.md` (2026-12-05) + 73 tentés depuis hors base + mo11 + 25 ouverts avec id hors base + 20 restes sans id notés au journal + 6 constatés en v18 |
| Corrigés et constatés | 6 sur le téléphone | T10-PAD6, mo9, mo4, MISC-17, MISC-05, G-2 (rapport v18, `EN-COURS.md:367`). À côté : LP-78 (kick) et les mp3 des styles validés à l'oreille ; 60 fermés par le tri sur le code (43 déjà corrigés + 17 faux ou voulus), jamais vus au téléphone |
| Corrigés, à tester en v37 | 458 | lignes de `CONTROLES-V37.tsv` : 384 de la base + 73 hors base + mo11 |
| Encore à corriger | 174 au moins | 129 de la base (123 + 6 reclassés) + 25 avec id hors base + 20 restes sans id |

Vérification : 60 + 6 + 458 + 174 = 698.
- mo26 et mo11, constatés en v18, ont été re-signalés en v34 : ils ne comptent plus comme constatés.
- Les 6 reclassés « à corriger » : SEA-39, DIALOG-09 (lots finis, jamais entrés) ; TUTOA-21, TUTOB-31, TUTOA-24, TUTOA-16 (test rouge retiré par `01a6f82e`, correctif hors lot jamais fait).
- Non chiffrés : les restes CODE-REMIX, l'audit Remix lots 3 à 5, et les rapports v35 et v36 de Benjamin, absents du dépôt (`docs/PROGRESS.md:3`, `docs/PROMESSES.md:121`, `EN-COURS.md:734`).
- Des 174 : gravité connue pour la base seulement (117 détails, 10 gênes, 2 graves) ; hors base, 2 bloquants et 5 graves du tour 16.

### Les 458 contrôles (`CONTROLES-V37.tsv`)

- Qui les joue : robot sur téléphone 384, Benjamin (oreille, œil ou main) 65, banc gratuit 9.
- 95 ont déjà leur scénario `t10_rec_…` ; 289 restent à écrire (9 bloquants, 19 graves, 180 gênes, 27 détails, 54 non classés), sur 97 couples zone et fichier.
- Gravité : bloquant 12, grave 56, gêne 277, détail 39, non classé 74.
- À rejouer en premier, colonne « note » : 8 ratés en v36 pourtant classés « déjà fait » (LP-02, DIALOG-120, DIALOG-125, SONS-53, CMA-39, CMA-31, TUTOB-47, SONS-29) ; 4 preuves vertes sans le banc (LP-39, LP-05, LP-09, LP-53) ; 3 Remix non concluants (CMA-16, DIALOG-54, DIALOG-57).
- Chemin le moins cher pour un contrôle neuf : une ligne `Recette.Controle` et une ligne d'opérations `t10_rec_<ID>` (`RecetteRobot.kt:27-135`). La même recette tourne gratis au banc (`RecetteVraieAppliTest`), puis au téléphone à 0 $.

## b. Les scénarios neufs (`SCENARIOS-V37.tsv`, 1 025 lignes)

Chaque ligne a ses gestes et un oracle qui lit un résultat précis (un nombre, un texte, une crête), jamais « ça a l'air bien ».
Trois façons de jouer : **banc gratuit** 630, **robot sur téléphone** 310, **oreille de Benjamin seulement** 85.
Tous les ids commencent par `v37_` : le robot retire d'office tout id déjà vert (`Robot.kt:152-191`, `Scenarios.kt:2155-2160`), un id recyclé ne tournerait jamais.

| Lot | Zones et écrans couverts | Banc | Robot |
|---|---|---|---|
| S0 | Banc transversal : selftest, les 2 tests instables joués 20 fois, garde transverse, ids neufs pas retirés d'office, `tuto-sweep.sh` | 5 | 0 |
| S1 | Tutos au banc : 548 chapitres de bout en bout + 18 cas spéciaux | 566 | 0 |
| S2 | Tutos au téléphone : 37 styles × 2 niveaux + 11 cas spéciaux | 0 | 85 |
| S3 | Pad Live, Live | 0 | 14 |
| S4 | Morceau, parties, timeline ; Tempo ; Coquille ; Mode Simple / Pro | 1 | 17 |
| S5 | Remix (séparation) ; Découpe et atelier | 1 | 11 |
| S6 | Effets ; Acid 303 ; Mix | 2 | 15 |
| S7 | Notes ; Accords ; Batterie ; MIDI | 4 | 15 |
| S8 | Enregistrer (voix) ; Enregistrer la performance ; Bibliothèque ; Export et Master pro | 2 | 17 |
| S9 | Nouveau morceau (37 styles) ; Guide (37 styles) ; Accueil et projets ; Réglages ; Aide et glossaire ; Licences et mise à jour ; Recette, rapport, retours | 2 | 92 |
| S10 | Son des styles (37 au banc, 37 au téléphone à froid puis à chaud) ; Performance ; Arrière-plan et lecture ; Latence ; Textes et langues ; Tablette, clavier physique, dix doigts | 47 | 44 |
| Total | 34 zones | 630 | 310 |

Feuille de Benjamin (85 points, aucun code à écrire) : 37 écoutes de tuto, 37 écoutes de style (frappe et couleur), 1 écoute du son d'ensemble, et 10 gestes que seule une main ou une oreille juge (Pad Live, Coquille, Remix, Découpe, Acid, Batterie, clavier MIDI, voix, export, arrière-plan). Les MP3 par style passent par la discussion principale.

Façon de jouer, d'où vient l'économie :
- Les 630 scénarios du banc tournent avant toute compilation. Un rouge au banc ne coûte pas une version.
- Au téléphone ne tournent que les 310 scénarios neufs, les 384 contrôles et les rouges ou gris d'avant : les verts de v34 et avant sont retirés d'office (`verts-avant.txt`, consigne « C », `EN-COURS.md:17`).
- Un scénario qui pose problème par sa propre faute se supprime, il ne se répare pas (`EN-COURS.md:252`).
- La latence garde un seul scénario de mesure : Benjamin a mis le sujet en attente (`EN-COURS.md:266`).

### Tutos (partie obligatoire : « Il faut s'assurer que les tutos soient parfaits avec les scénarios »)

**Ce qui existe.** 37 tutos, un par style, 548 chapitres, 1 713 étapes, deux niveaux (Facile 1 446 étapes, Pro 1 573), dans `project-model/src/main/resources/tutos/*.json`. Écran : `app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt`.
Styles et nombre de chapitres : acid_house 10, acid_techno 12, acidcore 12, afro_house 14, afrobeats 16, amapiano 13, boom_bap 14, deep_house 14, detroit 14, disco 14, dnb 17, drill 16, dubstep 17, gabber 14, grime 14, hard_techno 14, house 17, industrial_techno 14, jersey_club 15, jump_up 17, jungle 17, liquid_dnb 17, lofi 14, minimal 14, neurofunk 17, phonk 14, pop 16, reggaeton 16, retro_techno 13, riddim 16, speed_garage 15, synthwave 16, tech_house 15, techno 16, trance 14, trap 16, uk_garage 14.

**Les noms de la fiche.** « Tuto 1 », « Acid » et « Morceau » ne sont pas des fichiers : « TUTO 1 à 4 » sont des lots (`docs/lots/L30-TUTO-1.md`) ; Kick, Acid et Morceau sont des chapitres. Le plan les couvre ainsi :

| Nom | Ce que c'est | Scénarios |
|---|---|---|
| Tuto 1 (Kick…) | Le tuto techno, 16 chapitres : La vitesse et la couleur du morceau (4 étapes) ; Le kick et le grondement (4) ; Le clap (2) ; Les charleys (5) ; La basse (6) ; Le stab (3) ; Le riff (4) ; Ta première partie : le Groove (2) ; Comprendre les parties (7) ; Construis tes parties (7) ; Range tes parties (2) ; Les transitions (3) ; Les effets (4) ; Le mix : les volumes (3) ; Le mastering (1) ; Partage ton morceau (2) | `v37_tuto_techno_01_bases` … `v37_tuto_techno_16_export`, `v37_tuto_tel_techno_f` et `_p` |
| Acid | Chapitre `acid` (« La 303 d'abord » dans acid_house) et les tutos acid_house, acid_techno (bases, drums, acid, groove, structure, parts, arrange, transitions, fx, mix, master, export), acidcore | `v37_tuto_acid_house_…`, `v37_tuto_acid_techno_…`, `v37_tuto_acidcore_…` |
| Morceau | Chapitres `structure`, `parts`, `arrange` et `transitions` des 37 styles | un scénario par chapitre et par style |
| Les intros | Chapitre `bases` des 37 styles et la carte d'entrée `map_intro` (`TutoPanel.kt:1304`) | `v37_tu_intros_tel`, `v37_tu_carte` |
| La suite de « La basse » | « La basse » → Suivant → Y aller → « Créer la piste Accords » → « Le stab » s'ouvre à l'étape 1. Aucune recette n'y arrive aujourd'hui : les deux s'arrêtent avant (`RecetteRobot.kt:37-49`) | `v37_tu_suite_basse` (banc), `v37_tu_suite_basse_tel` (robot) |
| La fin | Écran `tuto_end` (`TutoPanel.kt:1905`), export en moins de 30 s, partage ouvert une fois, « Bravo » lu | `v37_tu_fin`, `v37_tu_export` (37 styles), `v37_tu_export_tel` (techno, dnb, reggaeton) |

**Chaque étape a son oracle**, choisi par son type de vérification (comptes sur les 1 713 étapes) :

| Type d'étape | Nombre | Ce que l'oracle lit |
|---|---|---|
| écoute | 375 | l'extrait joue (crête au-dessus du seuil du banc, aucun silence), puis « Suivant » avance le compteur |
| à la main, sans mesure | 164 | la carte se lit, « Suivant » avance le compteur |
| notes | 207 | les notes sont lues sur la piste visée |
| partie | 204 | la règle (moins dense, pleine, différente, sans kick, sans basse) est lue dans la partie nommée |
| ligne de rythme | 200 | les pas sont lus sur la ligne visée |
| morceau | 74 | l'ordre ou les longueurs des parties sont lus |
| valeur changée | 62 | la valeur lue n'est plus celle du départ |
| envoi d'effet | 54 | l'envoi lu est au-dessus de zéro |
| effet inséré | 38 | l'effet est lu dans la chaîne |
| tempo, tonalité, nom de partie, niveau sonore, partage | 37 chacun | la valeur lue est celle demandée ; pour le partage : export fini en moins de 30 s, « Bravo » lu |
| courbe | 31 | la courbe est lue (montée ou vague) et la zone à dessiner est visible, pas sous le panneau |
| trou, crash, roulement | 29, 24, 24 | le trou avant la partie, le crash au premier temps, le roulement en fin de partie sont lus |
| swing, piste, décalage, force, triolets, master | 19, 13, 4, 3, 2, 1 | swing au-dessus de zéro ; la piste existe après « Créer la piste … » ; décalage différent de zéro ; deux forces différentes ; grille en triolets ; réglage changé |

À chaque étape en plus : la coche est vue, le compteur n/N est juste, la cible est visible et pas sous le panneau, « Je le fais » fait l'étape, le ✕ ferme.

**Les cas spéciaux** (29 scénarios `v37_tu_…`) : création de piste (une centaine de chapitres la demandent, `TutoPanel.kt:771-775`), reprise après fermeture, changement de style et de niveau en route, quitter, rotation, liste des chapitres, « Je le fais », le ✕, la cible, 15 langues, tablette, tempo 130, les 375 écoutes, et un scénario par défaut du tour 16 (`v37_tu_t16_03`, `_04`, `_06`, `_07`), plus `v37_tu_bal7`, `v37_tu_velo`, `v37_tu_grille`, `v37_tu_conseil`.

**Le contrôle gratuit d'aujourd'hui et ses trous.** `scripts/bench/tuto-sweep.sh` reste la mesure de référence, critère inchangé : 0 chapitre bloqué, 0 grave neuf. Il vérifie chaque étape par le modèle, sans écran, et les textes en 15 langues ; à l'écran, il ne joue qu'une seule amenée (`Tour9TutoSweepScreenTest.kt:62-76`). Il ne voit donc pas : un chapitre joué de bout en bout à l'écran, le son, les 375 écoutes, l'enchaînement d'un chapitre au suivant, la reprise, la fin. Le lot S1 comble ces trous au banc, le lot S2 au téléphone.

**Les défauts tuto connus.** Corrigés, à contrôler : 63 lignes « Tuto » dans `CONTROLES-V37.tsv`. Encore à corriger : T16-01 à T16-07 (lot TUTO-8 jamais ouvert, `tri-tour16/TRI.md:19-25`) dont deux bloquants (T16-03 : espagnol, reggaeton, chapitre 12, un pad qui n'existe pas ; T16-04 : Mix, les curseurs ne sont jamais validés) ; TUTOA-16, TUTOA-21, TUTOA-24, TUTOB-31 ; puis 28 détails (`TutoPanel.kt` 12, textes des tutos 11, `TutoController.kt` 5).

**Règle de la zone.** Le tuto est une seule zone : un lot à la fois, et il n'entre qu'après le balayage complet.

## c. Le plan de coût

Repères mesurés (`EN-COURS.md`, `META-AUDIT-3.md:38,72,163`, `DECISIONS.md:1973,2054,2061`) : lot de correction 7,27 $ de médiane, soit 2,82 $ par défaut réparé ; lot banc ou robot 5,58 $ ; tri court 1,08 à 1,42 $ ; paquet 2,40 $ ; reprise d'un paquet rouge 0,90 à 4,71 $ ; balayage du banc 3,27 $ ; compilation d'une BenStudio Test 3,97 à 10,84 $ (médiane 7,67 $) ; passage du robot au téléphone 0 $.

**Ce qui est gratuit** (machine de la CI ou banc, aucun téléphone) : les 630 scénarios du banc, les 9 contrôles « banc », `tuto-sweep.sh`, `selftest.sh`, la garde transverse, les recettes jouées par `RecetteVraieAppliTest`.
**Ce qui demande le téléphone** (0 $ de quota une fois la version compilée, mais du temps de Benjamin) : 310 scénarios robot, 384 contrôles robot, puis 85 + 65 points pour Benjamin, regroupés en une seule feuille.

Ordre des lots. Deux à trois discussions en parallèle au plus, un fichier par lot, plafond en dollars écrit dans chaque fiche.

| Vague | Lots (en parallèle sur la même ligne) | Coût visé |
|---|---|---|
| 0 | Faire entrer ce qui est déjà payé : RESTES-4, COQUILLE-7, `eq/banc-sonne-v36`, `eq/banc-pristine-v36` (un paquet) ∥ tri-rejeu des 174 à corriger : jouer le test rouge de chacun avant toute fiche (22 % de « déjà faits » par le passé) ∥ S0 : réparer les deux tests instables | 2,40 + 4 + 5,58 ≈ 12 $ |
| 1 | S1 : un seul test du banc piloté par les fichiers des tutos (566 scénarios) ∥ S2 : un scénario générique du robot qui joue n'importe quel tuto (85) ∥ recettes des 28 bloquants et graves sans contrôle | 8 à 16 + 8 + 11 ≈ 27 à 35 $ |
| 2 | TUTO-8 (T16-01 à 07), puis le correctif hors lot (SONS-21, TUTOA-16, -21, -24, TUTOB-31) : tuto = un lot à la fois ∥ les 2 graves et 10 gênes de la base, par fichier | 20 + 14 + 34 ≈ 68 $ |
| 3 | Balayage tuto, pré-vol, paquet ; compilation de la v37 **seulement au go de Benjamin** | 3,27 + 2,40 + 7,67 ≈ 13 $ |
| 4 | Pendant que Benjamin joue : S3 à S10 (8 lots robot, un fichier neuf par lot) ∥ recettes des 261 gênes et détails restants, une recette par écran (97 écrans, lots de 15) | 45 à 64 + 39 ≈ 84 à 103 $ |
| 5 | Les 117 détails, par fichier, lots de 4 à 6 défauts, après le rapport v37 | 2,82 $ par défaut |

Chemin le moins cher vers une v37 : les vagues 0 à 3, environ **120 à 130 $**, zéro siège IA. La vague 4 remplit la v37 suivante sans attendre. La vague 5 se décide sur le rapport de Benjamin : un détail qu'il ne voit pas peut attendre.

Tailles et couloirs :
- Lot de correction : 4 à 6 défauts d'un même fichier (`DECISIONS.md:2054,2063`), arrêt à 10 $ (`META-AUDIT-3.md:163`).
- Lot de recettes : 15 recettes, plafond 8 $. Proposition : chaque lot écrit dans son propre fichier neuf, sinon tous se disputent `RecetteRobot.kt`.
- Lots S3 à S10 : un fichier neuf par lot dans `app/src/benTest/…`, aucun fichier partagé.
- Fichiers les plus demandés par les corrections restantes, donc à ne jamais ouvrir en double : `TutoPanel.kt` 12, textes des tutos 11, `LiveScreen.kt` 5, `TutoController.kt` 5, `TopBar.kt` 5, `ShareSheet.kt` 4, `CutScreen.kt` 4.
- Décisions qui attendent Benjamin, sans coût : DIALOG-61, le paquet 20 et TUTO-8 « sur le go » (`EN-COURS.md:30`), la pause après les tutos (`EN-COURS.md:31`).

## d. Les cinq premières sources de gaspillage, et leur correctif

| # | Gaspillage | Mesure | Correctif concret |
|---|---|---|---|
| 1 | Lots trop gros | 77 lots au-dessus de 10 $ = 1 385 $, environ 841 $ d'excès (`META-AUDIT-3.md:124`) ; ATELIER-FABLE 52,55 $, AUDIT et CODE-REMIX 146,88 $ (`DECISIONS.md:2054`) | Plafond en dollars dans chaque fiche (correction 10, robot 8, portail 3, audit 15) ; « rends la main » au plafond ; 4 à 6 défauts d'un même fichier ; jamais audit et code dans la même discussion |
| 2 | Sièges IA payants | 254 $ aux tours 14 à 16, dont une vague à 102 $ pour zéro grave ; sur 26 défauts trouvés par Benjamin, le banc en avait vu 9 (`META-AUDIT-3.md:13,39`) | Zéro siège IA en v37 : le robot (0 $ par passage) et le balayage (3,27 $) contrôlent, Benjamin juge ce que seule une oreille juge |
| 3 | Paquets rouges sur un test transverse non joué | 18 paquets sur 50 verts du premier coup ; 17 rouges pour ce motif (`META-AUDIT-3.md:14`) ; 94,50 $ de reprises (`:166`) et 10 à 14 h de CI ; 4 h perdues faute de `shards.py selftest` au pré-vol (`ERREURS-PASSEES.md:230`) | Le portail refuse de lancer la CI sans la trace du pré-vol : garde transverse + `shards.py selftest` + classes de garde |
| 4 | « Déjà faits » et « bloqués hors liste » | 79 + 67 sur 360 défauts, soit 41 % des fiches (`META-AUDIT-3.md:72`), environ 85 $ | Un tri-rejeu à 1 à 4 $ joue le test rouge de chaque défaut et vérifie fichier et lignes avant qu'une fiche parte (vague 0) |
| 5 | Tests instables | 11 rouges de paquet (`META-AUDIT-3.md:14`), 75,63 $ en 9 lots et 43 relances (`INSTABLES.md:32-36`) | Réparer avant la v37 les deux récurrents (`BenchSelfTest#theScreenInTextWritesWhatIsDrawnNotTalkBacksNames`, `LiveSongRecorder#recordsTheLivePlaybackOfEveryStyle`) et les prouver par 20 passages (lot S0) |

Vus aussi, hors des cinq :
- Corrections annoncées puis re-signalées (FIX-PADLIVE, 8 $, `ERREURS-PASSEES.md:187` ; 20 ratés en v36) : chaque correction a sa recette, jouée au banc avant l'envoi. « Corrigé » ne se dit qu'une fois constaté.
- Travail payé jamais entré (RESTES-4, COQUILLE-7, deux branches du banc v36) et 84,43 $ de tour 16 dont les 7 défauts n'ont jamais été réparés : vague 0.
- Version compilée hors fiche (v35, `ERREURS-PASSEES.md:226`) : la compilation reste au go de Benjamin.

## Ce qui n'est pas vert

- Rien de ce plan n'est joué : 289 contrôles et 1 025 scénarios restent à écrire. Les nombres viennent des fichiers lus, pas d'un passage.
- Les rapports v35 et v36 de Benjamin ne sont pas dans le dépôt : les 20 ratés de v36 sont repris du journal, la liste peut être incomplète.
- Paquet 31 : `5ae20e9e9` est la tête de `eq/paquet-31`, aucune ligne ne dit qu'il est entré.
- 74 contrôles n'ont pas de gravité, 20 restes n'ont pas d'id : le tri-rejeu de la vague 0 les classe.
- Les coûts sont des médianes passées, pas des devis. Le runner tuto du banc (S1) est le lot le plus incertain : s'il passe 8 $, le couper en deux (étapes à mesure, puis écoutes).
- Le libellé de `v37_tu_creer_piste` dit « 98 chapitres » ; le compte exact est 100.
