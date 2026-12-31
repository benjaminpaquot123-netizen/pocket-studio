# BENTEST-SIMU : rapport du vérificateur

tests: *SimuPiloteTest *SimuBenjaminTest *SimuConsignesTest
fichiers: app/src/test/java/com/pocketstudio/bentest/SimuBenjaminTest.kt, app/src/test/java/com/pocketstudio/bentest/SimuConsignesTest.kt
chemin: BenStudio Test, accueil et liste des paquets | test: SimuBenjaminTest#p1_theHomeShowsOnlyThePacksAndTheReport
chemin: BenStudio Test, « Passer » sur un petit écran à 200 % | test: SimuBenjaminTest#p6_isPasserSeenOnASmallScreenInBigText
chemin: BenStudio Test, rapport des paquets verts | test: SimuBenjaminTest#p4_theReportTakesOnlyTheGreenPacks
chemin: Consigne CMA-47, tuto déjà avancé, depuis l'accueil | test: SimuConsignesTest#cma47_fromHomeOnTheDropBars
chemin: Consigne CMA-39, enregistrer avec le son choisi | test: SimuConsignesTest#cma39_recordWithTheSoundIChose
chemin: Consigne CMA-11, boutons d'envoi entiers | test: SimuConsignesTest#cma11_wholeSendButtons
chemin: Consigne CMA-75, un seul geste sans lever le doigt | test: SimuConsignesTest#cma75_oneGestureWithoutLifting

## Phase D : rejeu sur 35ee03cf86ca45ec4b627dbeea0211e55b81566a

Joué sous Robolectric (vrai `AppRoot`, vrais touchers, faux robot dans les parcours). Ni téléphone, ni émulateur : ce n'est pas un essai de Benjamin.

**Verdict : rouge, un seul point, CMA-47 quand les chapitres 1 à 8 sont déjà faits.** Tout le reste demandé est vert.

Dernier passage `Simu*` : 49 tests, 48 verts, 1 rouge (celui-ci).

### Rouge
- **CMA-47, morceau du tuto déjà avancé.** Le morceau a 128 mesures. Le graphe s'ouvre sur « mes. 1 à 64 » et ne nomme aucune partie ; ni la consigne ni le tuto ne disent où est le Drop (mesures 33 à 64, la moitié droite de ce qui est montré).
  - Une courbe qui monte puis redescend sur tout le graphe montré est refusée, sans explication : le tuto répète sa consigne. Benjamin répondrait ❌ alors que l'étape marche.
  - Mesures dessinées et réponse de l'appli : 33-64, 33-62, 29-64, 26-64, 36-60, 39-57, 45-54 validées ; 20-64, 2-32, 2-62 refusées. La tolérance est donc large dès qu'on sait où dessiner.
  - L'onglet « Structure » a une règle des mesures avec les parties, mais il s'ouvre sur l'Intro (mesures 1 à 15 à l'écran) : il faut défiler, et la consigne n'y envoie pas dans ce cas.
  - Test : `cma47_fromHomeAcrossTheGraph`, laissé rouge. Phrase d'acceptation proposée : « Quand je suis la consigne avec un tuto déjà avancé, je sais sur quelles mesures dessiner, sans chercher. »
  - Captures (`app/build/simu-captures/`, non commitées) : `d-CMA-47-a-l-oeil-graphe`, `-courbe`, `-fin`, `d-CMA-47-structure`.

### 1. Le diff des tests par BENTEST-NEUF
Aucune vérification retirée ni contournée. Renforcés : « Passer » (0 coupé exigé, 200 % ajouté), CMA-75 (suivi pendant le glissement), CMA-39 (jusqu'à la prise gardée). Changements normaux, le texte ayant changé : fin de CMA-47, « Tes bouts » de CMA-11.
Un affaiblissement, sans effet aujourd'hui : `p6_everyNamedButtonExistsInTheApp` cherche plus large. Ne passent que grâce à cela « Acid techno », « Le geste du filtre », « Créer la partie « Drop », « + … · Drop », « Supersaw », « Mélodies » et « ↓ … autres » ; tous sont touchés ou vus à l'écran dans `SimuConsignesTest`.
Trois points étaient trop indulgents ; tests plus stricts ajoutés : boutons trouvés par étiquette technique (CMA-39), « visible » au lieu de « entier » (CMA-11), deux gestes au lieu d'un (CMA-75).

### 2. Les consignes, mot pour mot
| Consigne | Résultat |
|---|---|
| CMA-47, morceau vide | vert : « Drop » créé, mis dans le morceau, « × 4 », courbe, étape réussie |
| CMA-47, chapitres 1 à 8 faits, depuis l'accueil | le chemin marche et reprend le même morceau ; **rouge** pour l'endroit où dessiner |
| CMA-39 | vert : 3 notes, une seule piste « Ma mélodie », son Supersaw, avant comme après « Garder » |
| CMA-11 | vert à 3 tailles : les deux menus, les trois boutons d'envoi et la pastille sont entiers |
| CMA-75 | vert, d'un seul geste sans lever le doigt : premier pas à 1,5 mm, pas de 0,05, aucun saut, dans les deux sens |

### 3. Réponses et parcours
- ✅, ❌ et « Passer » : **0 coupé sur 126** à 360×640 et 392×852, à 100 % et 200 %. Téléphone couché (852×392, en plus) : 0 aussi.
- Les parcours (paquets, vert, rapport des seuls verts, reprise après fermeture ou arrêt forcé, mise à jour) : tous verts.
- Réserve, pas un rouge : la barre fixe laisse moins de place au texte, et rien ne signale qu'il continue dessous. Il faut défiler pour tout lire :

| Écran | consigne pas entière | « Ouvrir BenStudio pour essayer » pas entier |
|---|---|---|
| 392×852, 100 % | 0 sur 126 | 3 |
| 360×640, 100 % | 4 | 75 |
| 392×852, 200 % | 110 | 126 |
| 360×640, 200 % | 126 | 125 |
| couché, 100 % | 126 | 126 |

### 4. Autres consignes réécrites depuis la phase C
Aucune autre : seules CMA-11, 39, 47 et 75 ont changé. Les consignes jouées en phase C (CMA-16, 37, 91, 99, LP-62) ont été rejouées : vertes.

### Pas joué, pas vérifié
- Le son lui-même : la réécoute de CMA-39 n'est vérifiée que par les notes et le nom du son ; l'horloge de lecture est simulée.
- Le vrai robot, le vrai doigt, le vrai partage du rapport, l'installation sur un téléphone.
- Les 689 tests annoncés par BENTEST-NEUF : non rejoués ici. Les autres consignes du catalogue : non suivies une à une.
- Défaut de l'appli signalé par BENTEST-NEUF, toujours là : le tuto crée « Drop » sans le mettre dans le morceau ni le dire ; la consigne le contourne.
- Relecture neuve : pas faite, la fiche la demande quand tout est vert.

## Phase C (2026-12-29) : ROUGE, trois consignes sur dix

Code testé : `8fc4e5229c0dfb2f3eee073b4ddfbe72f8a322bd` (eq/bentest-neuf), fusionné sans changement dans eq/bentest-simu (d02cc7f4).

**Comment c'est vu.** Tout sous **Robolectric** (écrans simulés sur l'ordinateur, vrais touchers simulés). **Rien n'a été essayé sur un téléphone ni sur un émulateur.** Pour BenStudio Test, un faux robot rend les verdicts. Pour les consignes, c'est le vrai BenStudio (`AppRoot`), sans moteur de son, avec une fausse chanson de 64 s.

Tests : `SimuPiloteTest` 9 sur 9 verts ; `SimuBenjaminTest` 15 sur 15 verts (les 12 parcours, plus 3 neufs) ; `SimuConsignesTest` (neuf) 8 sur 13 verts, 5 rouges pour trois consignes.

### Ce qui ne marche pas

**R1. CMA-47, la courbe du filtre (grave).** Test : `SimuConsignesTest.cma47_filterCurve`.
- Pas : « J'apprends », « Pro », « Acid techno », « Chapitres », « Le geste du filtre ».
- Vu : « Il n'y a pas de partie « Drop » dans ton morceau : cette étape se fait dedans. » et un bouton « Créer la partie « Drop » ». **Pas de « Y aller »**, que la consigne demande de toucher. La consigne nomme donc une partie qui n'existe pas.
- Si l'on crée la partie puis déplie le panneau, « Y aller » arrive, et tous les boutons nommés existent. Mais « Morceau » dit « Morceau vide : la courbe suit les mesures depuis le début de la lecture. » : aucune mesure du Drop à viser. Courbe dessinée au doigt (monte puis redescend, 8 points) : **l'étape ne se valide pas**, elle reste à 2/2 avec « Y aller » (regardé quelques secondes après le geste).
- Pas essayé : faire les chapitres 1 à 8 avant, au lieu de sauter au 9 comme la consigne le dit. Je ne sais donc pas si c'est l'appli ou seulement la consigne qui est en faute.

**R2. CMA-39, « Marimba » (grave).** Test : `SimuConsignesTest.cma39_recordMarimba`.
- Pas : Mode simple, « Clavier », « Changer le son », chercher « Marimba ».
- Vu : pas dans la liste, ni dans les six dossiers ; la recherche répond « Aucun son trouvé : essaie un autre mot. » L'enregistrement qui suit n'a donc pas pu être joué.
- Piste, lue dans le code : Marimba n'est listé que si la piste joue le moteur Plaits (`SoundLibrary.kt:159`).

**R3. CMA-11, « Tes bouts » (gêne).** Tests : `SimuConsignesTest.cma11_cut` (411 × 860), `cma11_cutReferencePhone` (392 × 852), `cma11_cutSmallScreen` (360 × 640).
- Vu : les deux menus sont là dès l'ouverture, les trois boutons d'envoi aussi après « Phrases ». Mais **le titre « Tes bouts » et la liste des bouts ne sont pas à l'écran** ; à la place, l'onde et la pastille « ↓ 16 autres ». La toucher amène la liste aux trois tailles (« Voix 1 », « Voix 2 »…), jamais le titre.
- Attendu par la consigne : les voir « sans les chercher ».

### « Passer » en 360 × 640 : oui, il peut le rater
Test : `p6_isPasserSeenOnASmallScreen`, tous les paquets, 126 questions (le plus que le robot puisse laisser).
- 360 × 640 : « Passer » n'est pas entier à l'écran à **75 questions sur 126** ; rien ne dit qu'il faut défiler (parfois un bouton coupé en bas le laisse deviner). À 10 questions, ✅ ou ❌ aussi est coupé.
- 392 × 852 : 1 question sur 126 (CMA-11, la plus longue : le bas du bouton est coupé, le mot se lit) ; ✅ et ❌ toujours là.
- Le défilement l'atteint toujours. Observation, pas un rouge : cela ne gêne qu'un petit écran.

### Ce qui marche

| Point | Preuve |
|---|---|
| D1, double toucher | corrigé en simulation : ✅, ❌ et « Passer » à 80, 200, 350 et 450 ms n'écrivent qu'une réponse, la bonne. Sur un paquet, il mène au même écran qu'un simple ; sur « Générer le rapport », il ouvre une fois « Ce qui part », sans rien envoyer |
| Les 12 parcours de la phase B | verts, captures regardées entières ; O2 (« ces 1 contrôle ») corrigé |
| D2 : plus aucun « Va dans … et regarde » dans la recette | recherche dans les fichiers, et `p6_everyNamedButtonExistsInTheApp` vert |
| LP-62 | « Importer des notes » est là, au bout du chemin écrit |
| CMA-16, CMA-17 avec une chanson | un seul bouton par action, page entière |
| CMA-37 | « mes. » et ses numéros restent au-dessus de la grille |
| CMA-91 | les deux pistes coupées sont citées, en Simple et en Pro |
| CMA-99 | mêmes noms de pads dans les deux modes |
| CMA-75 | ni saut ni blocage. Nuance : les 8 premiers dp (environ 1,3 mm) ne bougent rien avant la fin du geste, alors que le texte dit « dès le début du geste ». À sentir au téléphone |

### Non vérifié
- Tout ce qui demande un vrai téléphone : vrai robot, son, micro, partage reçu, mise à jour d'APK, fenêtres d'accord d'Android, arrêt forcé par le système.
- CMA-39 : l'enregistrement et le son rejoué (arrêté avant par R2).
- LP-62 : le choix de fichiers d'Android lui-même.
- CMA-16 sans chanson : « Choisir une chanson » (la machine simulée annonce 0 Go de mémoire, l'appli le cache).
- CMA-75, la sensation du doigt.
- Les consignes que l'équipe n'a pas réécrites : seuls les noms de boutons cités ont été cherchés dans les textes de l'appli.

Pas de relecture neuve ni de « fini » : la fiche les demande quand tout est vert.

---

# Phase B

Code testé : `00036cb73a60aaea275fac53bd5f8d6e33ba812b` (eq/bentest-neuf), fusionné sans changement dans eq/bentest-simu (b1bb5f53), le 2026-12-29.

**Comment c'est vu.** Tout ce qui suit est joué sous **Robolectric** (l'écran de BenStudio Test simulé sur l'ordinateur, vrais touchers, 360 × 640). **Rien n'a été essayé sur un téléphone, ni sur un émulateur** (pas de `/dev/kvm` ici). Le robot de l'appli ne peut pas travailler sous Robolectric (BenStudio n'y démarre pas) : il est remplacé par un faux robot qui rend les mêmes verdicts dans les mêmes fichiers.

Tests : `SimuPiloteTest` (l'outil, 9 sur 9 verts) et `SimuBenjaminTest` (12 parcours : 10 verts, 2 rouges).

## Verdict : ROUGE, deux défauts

### D1. Un double toucher répond à deux contrôles (grave)
- Test : `SimuBenjaminTest.p5_aDoubleTouchAnswersOneControl`.
- Pas : ouvrir le paquet 1, laisser le robot finir, toucher deux fois vite « ✅ Ça marche » à la première question.
- Vu : deux réponses écrites (`t10_rec_sea_72` et `t10_rec_tutob_31`) ; l'écran est à la question 3 sur 12. La question 2 est notée ✅ sans avoir été lue, et rien ne permet d'y revenir, sauf refaire tout le paquet.
- Attendu : une seule réponse, l'écran à la question 2.
- Piste : rien ne garde les boutons de `Question` (`BenTestActivity.kt:358-379`) ni `Robot.repondre` (`Robot.kt:172`).

### D2. Des consignes ne se font pas telles qu'écrites
Test : `SimuBenjaminTest.p6_everyNamedButtonExistsInTheApp` (14 constats). « 3.6 » = sixième question du paquet 3 dans ce parcours.

| Consigne | Vu | Attendu |
|---|---|---|
| LP-62 (3.6) « Je trouve un bouton « Importer un MIDI » » | aucun texte de ce nom dans l'appli ; les vrais : « Un fichier MIDI (.mid) » (`TranscribeCard.kt:76`) et « Importer des notes » (`MidiScreen.kt:178`). Suivie à la lettre, elle donne un faux ❌ | le vrai nom, et où il est |
| CMA-37 (6.21) et 2.25 « Va dans « Piano roll, synthé, enregistrement » » ; 2.6 « Va dans « Export et partage » » | ce sont des noms de zones de la recette, aucun bouton ne s'appelle ainsi | le vrai chemin |
| CMA-75 (3.17), CMA-37 (6.21) « Va dans … et regarde », alors qu'il faut faire glisser | le geste à faire n'est pas dans « Le geste ». **Ces deux-là sont toujours posées à Benjamin** | dire le geste |
| 1.6, 2.1, 2.6, 2.25, 2.28, 5.7, 6.29 « Va dans « X » et regarde » | consigne vague ; posée seulement si le robot n'a pas pu juger | dire quoi toucher |

Le test cite aussi « Mélodie · Mesure » (6.21) : non vérifié. Une ligne « Basse · mesure 2/8 » existe dans le piano roll, mais c'est celle du tuto (`PianoRoll.kt:2126`) ; hors du tuto, je ne l'ai pas trouvée. À regarder en même temps que CMA-37.

## Les six points

| Point | État | Preuve |
|---|---|---|
| 1. Accueil : paquets et « Générer le rapport » seuls | marche | `p1`, capture entière regardée. En plus, tant qu'ils sont refusés : « Autoriser le micro » et « Autoriser les notifications » (voir O1) |
| 2. 50 au plus, aucun doublon, tout jouable jusqu'au bout | marche, avec le faux robot | `p2` : 6 × 50 + 45 = 345, sans blocage ; attentes et plantages du vrai robot : non vérifié |
| 3. Vert si fini, ❌ comptés, arrêté = pas vert et reprise au même contrôle | marche | `p2`, `p3` (retour, arrêt forcé, robot coupé à 5 sur 50 : rien n'est rejoué). L'arrêt forcé est simulé : le processus n'est pas vraiment tué |
| 4. Rapport : paquets verts et rien d'autre | marche | `p2`, `p4` : fichier zip ouvert, comparé réponse par réponse pour 0, 1, plusieurs verts, vert avec ❌, moitié de paquet : 0 écart. Aucun vert : « Le rapport ne prend que les paquets finis. Finis-en un, puis reviens ici. » Le partage est lancé ; l'arrivée chez l'application choisie : non vérifié |
| 5. Vraie vie | **ne marche pas** pour le double toucher (D1) ; le reste marche | appel ou écran éteint, retour, rotation, grand texte (× 2), 360 dp, mise à jour par-dessus v37.7 avec d'anciens résultats, deuxième envoi identique, projets intacts. Micro refusé : les contrôles se passent. Fenêtre d'accord d'Android, vraie mise à jour d'APK : non vérifié |
| 6. Consignes faisables telles qu'écrites | **ne marche pas** (D2) | les autres noms cités existent dans les textes de l'appli. « Au bon endroit » : non vérifié (demande BenStudio en marche) |

## Observations (pas des défauts bloquants)
- O1. « Autoriser les notifications » n'est pas nommé dans la fiche, qui permet « accords micro ». Avec les deux boutons, deux paquets seulement se voient à l'ouverture sur un petit écran.
- O2. « Passer ces 1 contrôle » (préparation du paquet 6).
- O3. « Coquille (AppRoot) » et « non mesuré » s'affichent sur l'écran de question : mots techniques.
- O4. `scripts/bentest/check-apk.sh:53-55` réclame encore d'anciens repères de l'accueil (`bentest_controler`, `bentest_autres`, `bentest_reste`, `bentest_pourquoi`) : lu, pas lancé ; il refuserait l'APK.
- O5. Chaque ❌ est écrit deux fois dans `rapport.md` (résumé, puis paquet) : voulu par le code (`Paquets.kt:191-196`).

## Captures regardées, entières
Accueil neuf, à moitié, tout vert, après mise à jour, en grand texte ; première question des paquets 1 à 6 ; préparations des paquets 1, 4, 5, 6 et 7 ; robot au travail, robot coupé ; annonce du rapport, « Aucun paquet vert » ; double toucher ; rotation. Rien de coupé ni de superposé ; les écrans de question défilent sur 360 × 640. En grand texte, une question se lit entière, mais les boutons de réponse demandent de défiler (le test les atteint et finit les paquets 1 et 7).
