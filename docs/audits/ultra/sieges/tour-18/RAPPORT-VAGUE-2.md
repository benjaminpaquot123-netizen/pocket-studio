# Tour 18, vague 2 (paquets 2 et 3) : rapport du lecteur-trieur

1. **Bloquants neufs : 0. Graves neufs : 3** (paquet 2 : **3**, paquet 3 : **0**). C'est le nombre que lit la règle d'arrêt. Les trois sont confirmés au rejeu (section 3).
2. Autres neufs : 154 gênes et 281 détails ; 26 défauts neufs sont vus dans les deux paquets.
3. Connus retrouvés : 138 défauts, à part, jamais comptés neufs.
4. Missions réussies / en partie / non : curieux 3/6/0, débutant motivé 11/13/1, moyen 16/17/1, confirmé 9/19/3, pro 7/13/1. Total : **46 / 68 / 6** sur 120. Créations finies : 87, en partie : 33.
5. Fonctions touchées : 521, avec 689 notes qui comptent. 73 bonnes, 71 à améliorer, 0 cassée, **377 pas jugées** (dont REM-078 : une seule note, « ne marche pas », c'est V2-001).
6. Vagues 1 et 2 ensemble : 594 fonctions, 122 bonnes, 126 à améliorer, 0 cassée, **346 pas jugées**.
7. Banc : aucun arrêt général, aucune discussion au banc cassé, 0 gel, 0 plantage. Il s'est souvent trompé sur les missions de synthé, de voix et d'export (section 11).
8. Coût : environ 527 $, estimation (section 13).
9. **Règle d'arrêt : je propose de ne pas lancer la vague suivante** ; le paquet 2 est juste au seuil (3), je lis la moyenne, 1,5 (section 1).

Tout vient des 120 sièges des paquets 2 et 3, joués sur `308c62f7447d11ffa23755ca7d52f796996da0ff`. Ec (paquet 2) et Gd (paquet 3) ont été rejoués ; seul leur rejeu compte dans les notes. Les dix branches de sièges sont parties du code joué et n'ont touché que leur dossier. Les testeurs ont noté 845 défauts ; il en reste 438 neufs et 138 connus une fois les doublons, les goûts et les erreurs du banc retirés.

## 1. Ce que dit la règle d'arrêt

La règle : une vague qui trouve moins de 3 défauts graves ou bloquants neufs **par paquet** arrête la suite. Un banc cassé dans deux discussions de la même vague arrête tout.

| | Bloquants neufs | Graves neufs | Seuil | Résultat |
|---|---|---|---|---|
| Paquet 2 | 0 | 3 | 3 | juste au seuil |
| Paquet 3 | 0 | 0 | 3 | sous le seuil |
| Vague 2, moyenne par paquet | 0 | 1,5 | 3 | sous le seuil |

Pour mémoire, la vague 1 en avait trouvé 3 en un paquet. Le banc n'est cassé dans aucune discussion.

La règle ne dit pas quoi faire quand un paquet est au seuil et l'autre dessous. Je lis la moyenne : elle est sous 3, et le dernier paquet n'a rien trouvé de grave.

**Ma proposition : ne pas lancer la vague 3.** Mieux vaut réparer les 3 graves, puis lever trois limites du banc (le pouce, le sélecteur de fichiers vide, l'appui long suivi d'un glissé). Elles expliquent la plupart des fonctions rencontrées sans pouvoir être jugées (fin de la section 7).

À peser contre cette proposition : 346 fonctions n'ont toujours pas de verdict, le plus souvent parce qu'un seul siège les a notées. Le chef propose, Benjamin tranche.

**Ce qui ferait tomber cette proposition** : quatre gênes sont à la limite du grave. Si toutes étaient reclassées, le paquet 2 monterait à 5 et le paquet 3 à 2, donc 3,5 en moyenne : au-dessus du seuil. Trois reclassées suffisent à atteindre le seuil. Je les laisse en gênes, parce que l'utilisateur voit ce qui se passe ou peut contourner, mais le choix se discute :
- V2-151 : un pack de sons s'efface sans question (p3/d5 Ia, `library/WizardScreen.kt:451`) ;
- V2-138 : « réutiliser un motif » (TUT-115) ouvre la mauvaise page ; contourné en 16 gestes (p3/d3 Fc, `ui/AppRoot.kt:2224`) ;
- V2-016 : le message « Nouveau pattern » pose son « Annuler » sur « ▶ cette partie », et la ligne neuve part (p2/d1 Bd) ;
- V2-081 : « Jeter » efface la prise de pads sans question (p2/d4 Hb) ; le bouton dit ce qu'il fait, et le code le veut ainsi.

## 2. Graves neufs

### V2-001 : « Envoyer encore » promet une copie sur un autre pad et ne la fait pas

- **Ce que voit l'utilisateur** : un bout de sa chanson est déjà sur un pad. L'appli dit « l'envoyer encore en fait une copie sur un autre pad ». Il touche « Envoyer encore » : elle répond que le bout est déjà sur un pad, « pas de copie ». C'est la fonction REM-078, la seule notée « ne marche pas » de la vague.
- **Preuve** : p2/d3 Fe #31 et #33, écrans 31, 32, 34 et 38 (pads 4 à 8 vides) ; p2/d3 Ef #18, écrans 19 à 22 ; p2/d3 Fa, écran 13. Trois sièges, même discussion.
- **Rejeu** : confirmé (section 3).
- **Cause, lue dans le code** : la question promet la copie (`A/remix/PadPick.kt:158-173`), puis l'envoi la refuse si le bout est déjà posé (`A/remix/StemBoardRouter.kt:257-263` ; voir aussi `A/remix/CutScreen.kt:1003-1006`).
- **Contournement** : passer par la bibliothèque du Live (Ef #48-54). Rien ne l'indique.
- **Phrase d'acceptation** : « Je touche « Envoyer encore » : une copie arrive sur un autre pad libre, et le message dit lequel. »
- **Fichiers probables** : les trois ci-dessus.

### V2-002 : dans « Accords du morceau », retour jette les accords essayés

- **Ce que voit l'utilisateur** : il change des accords, les écoute, fait retour. Le morceau revient sans message, avec les anciens accords. Son travail est perdu.
- **Preuve** : p2/d4 Ha #25 (pose « La »), #27 (change « Texture »), #28 (retour) ; en rouvrant, « Appliquer » est éteint et les anciens accords sont là (écrans 29 à 31).
- **Rejeu** : confirmé (section 3).
- **Cause, lue dans le code** : fermer la feuille appelle `cancelChords()` sans rien demander (`A/session/SongChords.kt:119-132`).
- **Phrase d'acceptation** : « J'essaie d'autres accords et je fais retour : l'appli me demande si je les garde, ou ils sont encore là quand je rouvre. »
- **Fichiers probables** : `A/session/SongChords.kt`.

### V2-003 : dans Pad Live, « annuler » efface une boucle rangée, sans question, après une sortie

- **Ce que voit l'utilisateur** : il range une prise sur un pad. « Annuler » pose d'abord une question, c'est bien. Il sort de Pad Live, revient, touche « annuler » : cette fois la boucle disparaît tout de suite.
- **Preuve** : p2/d4 Hb #28 (range sur le pad B8), #33 (la question s'affiche), #36-37 (sort et revient), #39 (« annuler ») ; écran 39 : B8 plein ; écran 41 : B8 vide.
- **Rejeu** : confirmé (section 3).
- **Cause, lue dans le code** : la note « ceci est une prise » vit dans l'écran et se perd quand on le quitte (`A/padlive/PadLiveScreen.kt:331`) ; sans elle, « annuler » agit sans demander (`:343-346`).
- **Phrase d'acceptation** : « Je range une boucle, je sors de Pad Live, je reviens et je touche « annuler » : l'appli me demande avant d'effacer la boucle. »
- **Fichiers probables** : `A/padlive/PadLiveScreen.kt`.

## 3. Rejeux faits par le trieur

Les trois graves ont été rejoués sur le code joué par les testeurs, dans une copie de chaque siège, après un auto-test vert de ce dossier (369 verts, 0 rouge, sans dérogation). Les gestes sont ceux du siège. Les écrans en texte ont été comparés par script à ceux du siège (sans les positions ni les identifiants) ; le trieur a lu lui-même ceux qui prouvent les trois graves. La seule fonction notée « ne marche pas » de la vague (REM-078) en fait partie.

| Siège, gestes | Défaut | Résultat du rejeu |
|---|---|---|
| p2/d3 Fe, #1 à #40 | V2-001 | **Confirmé.** 40 écrans sur 41 identiques. La question promet une copie (écran 31), « Envoyer encore » est touché au #31 et au #33, et les pads 4 à 8 restent vides (écran 38). |
| p2/d4 Ha, #1 à #35 | V2-002 | **Confirmé.** « Sol » et « La » choisis (#23, #25), retour (#28) : aucune question. La feuille rouverte montre les accords d'avant et « Appliquer » éteint (écran 30). |
| p2/d4 Hb, #1 à #45 | V2-003 | **Confirmé.** 45 écrans sur 46 identiques. Après sortie et retour, « annuler » (#39) n'ouvre aucune question ; le pad B8 est plein à l'écran 39, absent à l'écran 41. |
| p2/d3 Eb, #1 à #62 | connus C18-rythme-187 (grave), C18-morceau-08 | 60 écrans sur 63 identiques, dont ceux des preuves : les défauts se reproduisent. |
| p2/d3 Fc, #1 à #62 | connus C18-live-133, T17-57 | 62 écrans sur 63 identiques, dont ceux des preuves : les défauts se reproduisent. |
| p3/d5 Ic, export | REM-118, plage à exporter | **Rejeu nul.** Il a pris un autre chemin dès l'écran 5. La note d'Ic reste « à ne pas croire » (section 7). |

- **Ha, deux passages.** Le premier a dévié à l'écran 3 : les packs déjà téléchargés du siège manquaient dans la copie, et la page des styles était plus courte. Au second, un seul geste a changé (#3, la famille « Autres » touchée là où elle était). Les autres gestes sont ceux du siège et touchent les mêmes boutons du #22 au #35. Le morceau tiré n'a pas les mêmes instruments (Orgue au lieu de Stabs) : 22 écrans sur 33 diffèrent donc, mais pas la perte des accords.
- **Auto-test, deux passages.** Le premier a eu un rouge : `BenchSeparationWaitTest`, une attente finie en 20,2 s pour 20 s permises (cause probable, pas prouvée : machine chargée). Ce test est vert joué seul, puis vert dans l'auto-test complet rejoué du début. C'est un seuil de temps très juste, pas un banc cassé, mais il peut refuser un dossier à tort.
- **Numéros de gestes.** Pour V2-050, V2-138, V2-140 et V2-152, le numéro cité vient du rapport du siège ; le journal compte un à trois gestes d'écart.

## 4. Gênes neuves

Les numéros V2-089 et V2-125 n'existent plus : doublons, fondus dans V2-009 et V2-008. Dans les tables, `A/` veut dire `app/src/main/java/com/pocketstudio/app/`. Un « ? » devant un fichier : cause supposée, pas lue. Les preuves disent paquet/discussion, siège, numéro de geste. « Parent » : défaut connu qui ressemble, sans être le même.

| N° | Paquet | Défaut | Preuve | Phrase d'acceptation | Fichiers probables |
|---|---|---|---|---|---|
| V2-004 | 2 | Dans « Rythme », « Plus » glisse à gauche et le Guide prend sa place : j'ouvre le Guide en visant « Plus ». | p2/d1 Aa #65, écrans 65-66 | « Plus » est au même endroit dans tous les onglets. | A/ui/ThumbBar.kt:161 |
| V2-005 | 2 et 3 | « Vider la case · Annuler possible » : aucun « Annuler » sur les briques, et ailleurs il ne dit pas quelle case revient. | p2/d1 Ba #86-88, écran 86 ; p2/d1 Aa #77, écrans 78-80 ; parent C18-rythme-109 ; p3/d4 Hc #64, écran 65 ; proche de C18-rythme-109 | Je vide une case : un « Annuler » est là, sur le même écran, et nomme la case. | A/live/LiveCellMenu.kt:132 ; A/rhythm/RhythmViewModel.kt:13211 ; A/rhythm/RhythmViewModel.kt:13216 ; A/rhythm/RhythmViewModel.kt:11351 |
| V2-006 | 2 | Dans « Partager », glisser depuis le bas ne fait rien : le bloc M4A/WAV est fixe et rien ne le dit. | p2/d1 Ab #51-56, #64, écrans 50, 51, 56 ; p2/d1 Ab écran 95 ; p2/d1 Ae #110-111 | Je glisse depuis le bas de « Partager » : la page descend jusqu'à la vidéo. | A/export/ShareSheet.kt:745 ; A/export/ShareSheet.kt:679 |
| V2-007 | 2 | J'ajoute le refrain : la page saute, la partie ajoutée est hors de vue et rien ne le dit. | p2/d1 Ab #48, écrans 43, 48 | J'ajoute une partie : je la vois dans le morceau, ou un message la nomme. | A/session/SessionScreen.kt:788 |
| V2-008 | 2 et 3 | « Sur quel pad ? » s'ouvre sous le bord : seul un filet des boutons dépasse. | p2/d1 Ad #26, écrans 26, 43, 108 ; « le panneau ne défile pas » = banc (glissés refusés) ; p2/d1 Ad #37, #47, #114 (voir aussi V2-090) ; p3/d2 Cf C/f #64, écran 64 ; p3/d5 Id #21, écran 21 | Je touche « Sur un pad » : les pads à choisir sont visibles en entier. | A/remix/WorkshopScreen.kt:200 ; A/remix/WorkshopScreen.kt:238 ; A/remix/WorkshopDock.kt:115 ; A/remix/WorkshopDock.kt:120 |
| V2-009 | 2 | Mettre un solo fait descendre toute la liste : mon toucher suivant tombe à côté. | p2/d1 Ae #68-69, écrans 68-69 (y 737 → 815) ; p2/d4 Hf #39, écran 40 | Je mets un solo : les boutons des pistes restent en place. | A/ui/PlayStrip.kt:560 ; A/ui/UnderTopBar.kt:77 ; A/ui/PlayStrip.kt:546 |
| V2-010 | 2 et 3 | « Tout remettre à la normale » laisse la « Sortie » à +5 et annonce que les volumes sont remis. | p2/d1 Af #63-64, écran 64 ; Project.kt:805 exclut la Sortie ; p3/d5 Ie #34, écrans 34 et 46 ; atStartVolumes saute la Sortie (MASTER) | Je touche « Tout remettre à la normale » : la « Sortie » revient aussi, ou l'appli dit qu'elle n'est pas touchée. | A/rhythm/RhythmViewModel.kt:9036 ; A/rhythm/RhythmViewModel.kt:9041 ; project-model/src/main/…/Project.kt:805 ; A/mixer/SimpleMix.kt:241 |
| V2-011 | 2 | Je choisis un son pour une case du Live : il part dans une nouvelle colonne « Audio 1 », ma case reste vide. | p2/d1 Ba #15-18, écran 18 | Je pose un son dans une case : il est dans cette case, ou l'appli me dit où il va. | A/rhythm/RhythmViewModel.kt:5928 |
| V2-012 | 2 | Pendant la prise dans une case du Live, la grille cache la case qu'il faut retoucher pour finir. | p2/d1 Ba #81, écran 82 | Pendant ma prise, la case que j'enregistre reste visible. | A/live/LiveCellMenu.kt:190 ; ? A/live/LiveScreen.kt:994 |
| V2-013 | 2 | Pendant un tuto, son panneau couvre la moitié du menu « Plus », et rien ne dit qu'il y a une suite. | p2/d1 Bb #101-102, écrans 40, 101 ; parent V1-094 | Pendant un tuto, j'ouvre « Plus » : je vois « Aide », ou un signe qu'il y a une suite. | A/ui/AppSpaces.kt:430 |
| V2-014 | 2 | Après « Nouvelle partie (copie de B) », le morceau ne contient que B et C : la partie A, la seule avec le rythme, manque sans un mot. | p2/d1 Bc #59, écrans 59-65 ; p2/d5 Id #12, écran 13 | Je copie B : le morceau joue A, B et C, ou l'appli me dit que A n'y est pas. | A/session/SessionScreen.kt:793 ; A/session/SessionScreen.kt:786 |
| V2-015 | 2 | « Je pars de zéro » crée le morceau tout de suite ; le choix « Style du morceau vide » est dessous, hors écran. | p2/d1 Bc #7-8 | Avant de créer un morceau vide, je vois son style et je peux le changer. | A/projects/NewProjectPage.kt:174 ; A/projects/NewProjectPage.kt:309 |
| V2-016 | 2 | Le message « Nouveau pattern » pose son « Annuler » sur « ▶ cette partie » : je veux écouter et ma ligne neuve est retirée. | p2/d1 Bd #36-37, écrans 36-37, 62-63 ; « Rétablir » rend la ligne ; parents T17-57, V1-017 | Je touche « ▶ cette partie » juste après « Écris-moi une ligne » : la ligne joue, elle n'est pas retirée. | A/rhythm/RhythmViewModel.kt:10473 ; A/rhythm/RhythmViewModel.kt:547 ; ? A/ui/AppRoot.kt:4546 ; ? A/ui/DoneBar.kt:75 |
| V2-017 | 2 et 3 | Toucher une case pleine de l'Acid monte sa note, même quand la case est gardée par le cadenas. | p2/d1 Bd #23, écrans 22-23, 26, 56 ; monter au toucher est voulu (CMA-27), seule la case gardée est fautive ; parent T17-04 ; p3/d4 Hb #14 (C→C#), #15 (A→A#, case 🔒), écrans 15 et 16 ; code relu | Je touche une case gardée : sa note ne change pas. | A/acid/AcidScreen.kt:309 ; A/acid/AcidScreen.kt:315-319 |
| V2-018 | 2 | « Tous les pads » s'allume, mais la grille reste repliée. | p2/d1 Be #66, écran 67 | Je touche « Tous les pads » : la grille s'ouvre. | A/rhythm/RhythmScreen.kt:906 |
| V2-019 | 2 | À la taille 130 %, la courbe et la liste des bouts de la découpe sont écrasées : aucun bout visible. | p2/d1 Bf #34, #91, écrans 34, 41, 90, 91 ; contourné en 9 gestes | À la taille 130 %, je vois la courbe et au moins un bout à cocher. | A/remix/CutScreen.kt:440 |
| V2-020 | 2 | Dans la découpe, le « Annuler » du bas change l'aimant et laisse les coupes ; « Rétablir » ne remet rien. | p2/d1 Bf #38-40 | Je touche « Annuler » après une découpe : la découpe est défaite, et « Rétablir » la remet. | ? A/remix/CutScreen.kt:694 |
| V2-021 | 2 | « Annuler : le tempo » retire aussi toute la structure du morceau, sans le dire | p2/d2 Ca #74, écrans 75 et 76 | Je touche Annuler : le message nomme tout ce qui est défait, tempo et structure compris. | A/rhythm/RhythmViewModel.kt:13215 |
| V2-022 | 2 | Pendant la préparation des pads, « Sons de l'appli » me ramène à la grille et mon choix est perdu | p2/d2 Ca #57, écran 58 ; T17-29 réparé seulement dans A/padlive/PadLiveScreen.kt:501 ; pendant la préparation, vu une seule fois | Je touche « Sons de l'appli » pendant la préparation : l'appli attend, ou la liste des sons reste ouverte. | A/session/LivePadsFullScreen.kt:271 |
| V2-023 | 2 | Dans la vue Curseurs de la 303, deux touchers bougent la valeur au lieu de remettre le réglage de départ | p2/d2 Cb #46, écrans 47 et 48 | Je touche deux fois un curseur de la 303 : il revient au réglage de départ, comme dans le Panneau. | A/acid/AcidScreen.kt:484 |
| V2-024 | 2 | Je choisis « Pads » pour enregistrer : le décompte part mais aucun pad n'est à l'écran | p2/d2 Cc #21, écrans 22 et 88 | Je choisis d'enregistrer aux pads : les pads sont sous mes doigts avant la fin du décompte. | A/record/RecordChoice.kt:50 |
| V2-025 | 2 | Le Retour du téléphone mène à l'accueil et coupe la musique au lieu de revenir à l'onglet d'avant | p2/d2 Cc #78, écran 79 ; peut-être voulu (N16), à trancher | Je fais Retour après avoir changé d'onglet : je reviens à l'onglet d'avant et la musique continue. | A/ui/AppRoot.kt:2840 |
| V2-026 | 2 | ✕ à l'étape 2 de l'assistant perd le style et le climat choisis, sans demander | p2/d2 Cd #66, écrans 67 et 71 ; la question ne vient qu'à partir de l'étape 3 | Je touche ✕ après avoir choisi un style : l'appli demande avant de perdre mes choix. | A/library/WizardScreen.kt:226 |
| V2-027 | 2 | Des réglages du son, remonter jusqu'à « Vider » demande dix glissés autour de la grille | p2/d2 Ce #39, écran 40 ; une part vient des glissés tombés dans la grille | Je suis en bas des réglages du son : je reviens en haut de la page en deux gestes au plus. | ?A/synth/TrackBar.kt |
| V2-028 | 2 | Hors de Mix, rien ne dit que la création des fichiers continue | p2/d2 Cf #58, écran 59 | Je change d'onglet pendant la création des fichiers : un signe montre qu'elle avance. | ?A/ui/TopBar.kt ; ?A/ui/AppRoot.kt |
| V2-029 | 2 et 3 | Glisser dans le pad XY loin du point fait défiler la page au lieu de changer le son | p2/d2 Da #55, écrans 56, 57 et 70 ; p3/d4 Gc #74, 77, 78, écrans 75, 78, 79 ; code : voulu (F024), mais la phrase sous le carré ne le dit pas | Je glisse n'importe où dans le pad : le son suit mon doigt, ou la phrase dit de partir du point. | A/mixer/QuickFx.kt:262 ; A/mixer/QuickFx.kt:306-312 ; 344 |
| V2-030 | 2 et 3 | Poser une ambiance retire aussi la courbe d’un effet de la piste, et la question n’en parle pas. | p3/d4 Gc #35, écran 27 (courbe là) et 88 (partie) ; code : withoutStaleInsertLanes ; ↶ la rend ; p2/d2 Da #15, écrans 26, 27 et 76 (6, puis 5, puis 4 mouvements) ; withoutStaleInsertLanes les retire | Je pose une ambiance sur une piste qui a une courbe : la question dit que la courbe part aussi. | A/rhythm/RhythmViewModel.kt:9307-9317 ; A/mixer/QuickFx.kt:118 ; A/mixer/QuickFx.kt:119 ; A/rhythm/RhythmViewModel.kt:9314 |
| V2-031 | 2 | Rien ne dit que la boucle se choisit par un appui long puis un glissé ; un simple glissé fait défiler | p2/d2 Db #30, écrans 30 et 53 ; p2/d2 Db #32, écrans 32 et 35 | J'allume la boucle : une phrase dit comment choisir au doigt les mesures à faire tourner. | A/session/TimelineScreen.kt:1237 ; A/session/TimelineScreen.kt:1270 |
| V2-032 | 2 et 3 | J'ouvre une partie pendant la lecture, et la page passe seule à celle qui joue | p2/d2 Dc #58, écrans 58, 59 et 62 ; p3/d4 Hd #30, écrans 30 (Takt 2) et 31 (Takt 1), revu 81 ; part du temps du banc pas tranchée ; proche de C18-rythme-217 | J'ouvre une partie pendant la lecture : elle reste ouverte jusqu'à ce que j'en choisisse une autre. | ?A/rhythm/RhythmViewModel.kt ; A/rhythm/RhythmScreen.kt:799 |
| V2-033 | 2 et 3 | « Dupliquer » un bloc de 16 mesures n'en copie que le premier bout de 7 | p2/d2 Dc #39, écrans 39 et 81 ; p2/d2 Dc #34, écrans 34 et 56 ; p3/d2 Cc C/c #36-42, écran 38 ; p3/d4 Ge #72-73 et #75-76, écrans 73, 74, 77 ; proche de V1-004 | Je duplique un bloc : la copie a la longueur affichée sur le bloc. | ?A/session/PartSheet.kt ; ?A/session/SessionScreen.kt:1048 ; ?A/session/PartSheet.kt:396 ; A/session/SessionScreen.kt:1013 |
| V2-034 | 2 | « Toutes les 4 » ferme la fiche sans dire que mes changements vaudront pour les quatre | p2/d2 Dc #18, écrans 18 et 79 | Je touche « Toutes les 4 » : un message dit que mes changements valent pour les quatre passages. | A/session/SessionScreen.kt:1048 ; texte déjà écrit dans A/session/PartSheet.kt:246 |
| V2-035 | 2 | « ■ Tout » attend le prochain départ sans dire que l'arrêt est en attente | p2/d2 Dd #53, écrans 48 et 53 | Je touche « ■ Tout » : la musique s'arrête, ou un mot dit quand elle s'arrêtera. | A/live/LiveScreen.kt:1769 |
| V2-036 | 2 et 3 | REC du Live fait partir toutes les pistes d'un coup, sans prévenir | p2/d2 Dd #44, écran 44 ; p3/d3 Fb #46, écran 46, revu écran 61 | Je touche REC à l'arrêt : l'enregistrement part du silence, ou l'appli dit que tout va jouer. | ?A/live/LiveScreen.kt ; ? A/rhythm/RhythmViewModel.kt:5327 ; A/live/LiveScreen.kt:821 |
| V2-037 | 2 | Téléphone couché, les noms des pistes au-dessus des colonnes du Live sont illisibles | p2/d2 Dd #17, écrans 17 et 38 | Téléphone couché, je lis le nom de chaque piste au-dessus de sa colonne. | ?A/live/LiveScreen.kt |
| V2-038 | 2 et 3 | « Pas de mélodie pour l'instant » retire aussi la 303 d'un style Acid, sans le dire | p2/d2 De #10, écrans 10 et 11 ; p3/d4 He #30, écrans 37 et 38 | Je choisis « Pas de mélodie » : la ligne acide reste, ou l'appli dit qu'elle part aussi. | A/library/WizardScreen.kt:995 ; project-model/src/main/…/StarterWizard.kt:660 |
| V2-039 | 2 | Passer la boucle acide à 2 mesures allonge tout le morceau de 96 à 110 mesures, sans message | p2/d2 De #26, écrans 23, 27 et 46 | J'allonge la boucle de la 303 : la durée du morceau ne bouge pas, ou un message dit la nouvelle. | ?A/rhythm/RhythmViewModel.kt |
| V2-040 | 2 | La phrase et l'interrupteur qui renomment aussi le morceau sont coupés sous les boutons M4A et WAV | p2/d2 Df #20, écrans 21 et 57 | Je change le nom au partage : je vois en entier la phrase et l'interrupteur qui renomment le morceau. | A/export/ShareSheet.kt:542 |
| V2-041 | 2 | J'annule le partage, mais le morceau est renommé quand même, sans un mot | p2/d2 Df #27, écran 28 | J'annule le partage : le morceau garde son ancien nom, ou un message dit le nouveau. | A/rhythm/RhythmViewModel.kt:12938 |
| V2-042 | 2 | Je retire la chanson, puis « Annuler » : elle continue de jouer alors que la carte montre « Écouter » et 0:00. | p2/d3 Ea #41, écran 42, revu écran 51 | Je touche « Annuler » pendant l'écoute de la chanson retirée : l'écoute s'arrête, ou le bouton montre « Arrêter ». | A/rhythm/RhythmViewModel.kt:6905 ; ? A/remix/RemixScreen.kt:1336 |
| V2-043 | 2 | L'appui long sur une partie en plusieurs bouts la déplie au lieu d'ouvrir son menu Fill, Break, Montée. | p2/d3 Eb #19, écran 20 ; p2/d3 Fb #30, écran 30, revu écran 30 | Je reste appuyé sur une partie faite de plusieurs bouts : son panneau s'ouvre, comme pour une partie simple. | A/session/SessionScreen.kt:577 ; ? A/session/SessionScreen.kt:1065 |
| V2-044 | 2 et 3 | Le retour pendant la préparation du morceau ne dit pas si l'export est annulé. | p2/d4 Hf #47, écran 48 ; p2/d3 Ed #28, écran 28, revu écran 68 ; p3/d5 Ic #25, écran 26 | Je fais retour et l'appli me dit si l'export continue ou s'arrête. | A/export/ShareSongUi.kt:152 ; A/rhythm/RhythmViewModel.kt:12938 ; A/rhythm/RhythmViewModel.kt:12933 ; A/mixer/MixerScreen.kt:1056 |
| V2-045 | 2 | « Mettre à jour aussi » ne change que le pad : la partie A garde l'ancien bout, et la phrase qui le disait disparaît. | p2/d3 Ee #91, écran 94, revu écran 119 | Je touche « Mettre à jour aussi » : la partie prend aussi la nouvelle coupe, ou l'écran redit qu'elle garde l'ancienne. | A/remix/CutScreen.kt:836 ; A/remix/StemBoard.kt:63 |
| V2-046 | 2 | « Mettre à jour aussi » est sous le bord : on lit que le pad est ancien sans voir le bouton. | p2/d3 Ee #89, écran 89, revu écran 115 | Je change un bout déjà posé : « Mettre à jour aussi » est visible sans défiler. | A/remix/CutScreen.kt:836 |
| V2-047 | 2 | « Aller aux pads » retrouve l'ancien panneau d'ajout du pad 1, qui cache la grille et mon bout. | p2/d3 Ee #76, écran 76, revu écran 79 | Je touche « Aller aux pads » : la grille s'affiche, aucun ancien panneau ne la couvre. | ? A/ui/AppRoot.kt:814 |
| V2-048 | 2 | Rien n'explique qu'un bout se glisse sur un pad, et l'appui long de l'atelier n'a rien montré. | p2/d3 Ee #61, écran 61 ; geste non prouvé cassé : appui long seul, sans glisser (REM-084 pas jugé) | Je reste appuyé sur un bout : il se soulève sous mon doigt, et l'aide dit que je peux le glisser. | A/remix/WorkshopScreen.kt:442 ; A/help/ScreenHelp.kt:97 |
| V2-049 | 2 et 3 | Panneau d'un pad ouvert, le retour du téléphone sort du Live au lieu de fermer le panneau. | p2/d3 Ee #70, écran 70 ; parents T17-20 et T17-64 ; p3/d1 Ad #42, écran 43 | Panneau d'un pad ouvert, je fais retour : le panneau se ferme et je reste dans le Live. | A/live/LiveScreen.kt:383 ; ? A/ui/AppRoot.kt:814 ; ? A/live/LiveScreen.kt:383 ; ? A/session/LivePadsFullScreen.kt:156 |
| V2-050 | 2 | En arabe, l'onde va de gauche à droite mais les poignées de droite à gauche : « Garder la sélection » coupe le mauvais bout. | p2/d3 Ef #92, écran 96, revu écran 99 ; perte réparable par « Annuler » | En arabe, je tire la poignée placée sous la fin du son : c'est la fin qui est enlevée. | A/audiotracks/AudioTracksScreen.kt:608-610 |
| V2-051 | 2 | Sur la page Remix, « → Live » ne montre aucune réponse là où j'ai touché. | p2/d3 Fa #53, écran 54, revu écran 55 ; « → Pad » : même manque, connu T12-51 ; p2/d3 Fe #68, écran 68 ; « → Pad » : même manque, connu T12-51 | Je touche « → Live » : un message visible dit où le son est parti. | A/remix/RemixScreen.kt:933 ; A/rhythm/RhythmViewModel.kt:7364 |
| V2-052 | 2 | L'énergie 4 dit « Fait » mais reste à 3, puis accuse un morceau plein avec deux parties. | p2/d3 Fb #84, écran 86, revu écran 85 ; marche après des kicks, écrans 107-108 ; parents C18-morceau-09 et C18-rythme-280 | Je touche l'énergie 4 : la partie y passe, ou l'écran dit la vraie raison tout de suite. | A/session/PartSheet.kt:166-170 ; project-model/src/main/…/PartIntents.kt:437 |
| V2-053 | 2 | « Monter » ne déplace que le premier bout d'une partie : son Fill reste derrière. | p2/d3 Fb #34, écran 35, revu écran 48 ; parent V1-054 ; p2/d3 Fb #37, écran 37 ; p2/d4 Ha #10, écran 11 | Je touche « Monter » sur une partie en plusieurs bouts : elle bouge en entier. | A/session/SessionScreen.kt:577 et 1051 ; A/session/SessionScreen.kt:577 ; 1127 |
| V2-054 | 2 | « Toutes les 2 » ferme le panneau et lance une boucle, sans qu'on lise ce qu'on modifie. | p2/d3 Fb #16, écran 16, revu écran 27 | Je touche « Toutes les 2 » : l'écran dit que je modifie les deux parties, et où. | A/session/PartSheet.kt:210 ; A/session/PartSheet.kt:246 |
| V2-055 | 2 | « + B · Couplet » ajoute un couplet d'une seule mesure, à une autre énergie que le premier. | p2/d3 Fb #88, écran 88, revu écran 93 | J'ajoute une partie déjà réglée : elle reprend la longueur et l'énergie de la première. | A/session/SessionScreen.kt:769 ; project-model/src/main/…/Scenes.kt:622 |
| V2-056 | 2 | Ma piste « Mélodie » vide est choisie, mais ● refuse à cause des huit pistes, ou écrit dans une autre piste. | p2/d3 Fd #42, écran 42, revu écran 45 | Ma piste vide est choisie : ● enregistre dedans, même avec huit pistes. | A/rhythm/RhythmViewModel.kt:1172 ; ? A/rhythm/RhythmViewModel.kt:1159 |
| V2-057 | 2 | Au Clavier, changer de gamme ne dit pas que les notes déjà posées ne bougent pas. | p2/d3 Fd #25, écran 26, revu écran 71 ; phrase vue seulement en vue Notes (#108) | Je change de gamme au Clavier : un mot dit que les notes déjà posées ne bougent pas. | A/synth/PianoRoll.kt:1819 |
| V2-058 | 2 | « → Pad » propose 16 pads déjà pris sans marque, et le son que joue mon rythme est remplacé sans message. | p2/d3 Fe #65, écran 65 ; « Annuler » le remet (#66) | Je choisis un pad : ceux que mon rythme joue sont marqués, et un message dit quel son est remplacé. | A/remix/PadPick.kt:41 ; A/rhythm/RhythmViewModel.kt:7041 |
| V2-059 | 2 | En très grands caractères, la découpe ne montre aucun bout à cocher et ne défile pas. | p2/d3 Ff #46, écran 46, revu écran 55 ; 360 dp, police 200 %, Guide replié ; p2/d3 Ff #53, écran 53 ; p2/d3 Ff #33, écran 33, revu écran 70 | En très grands caractères, je vois et je coche au moins un bout à la fois. | ? A/remix/CutScreen.kt:336 ; ? A/remix/WorkshopScreen.kt:186 ; ? A/remix/WorkshopDock.kt:115 ; ? A/remix/RemixScreen.kt:892 |
| V2-060 | 2 | En très grands caractères, la page reste bloquée : le bas de la carte des pistes n'est jamais visible. | p2/d3 Ff #84, écran 84, revu écran 93 ; parent C18-remix-169 | En très grands caractères, je glisse vers le haut : la page défile jusqu'aux derniers réglages. | ? A/remix/RemixScreen.kt:1336 |
| V2-061 | 2 | Dans la ligne du temps, toucher un bout l'éteint au lieu de l'ouvrir. | p2/d3 Ff #80, écran 80 ; voulu et dit par T17-38, « Annuler » le remet | Je touche un bout dans la ligne du temps : il s'ouvre ou se choisit, sans changer le son. | A/session/TimelineScreen.kt:1466 ; A/rhythm/RhythmViewModel.kt:3875 |
| V2-062 | 2 | Changer un air chanté ou une prise en notes existe, mais tout en bas de la page Notes, sans aucun mot ailleurs. | p2/d3 Ga #70, écran 71, revu écran 115 ; le testeur était dans Notes (écrans 60-63) sans descendre sous la grille | Je cherche à chanter une mélodie : ● ou l'aide me mène à « Importer des notes ». | A/synth/SynthScreen.kt:401 ; A/synth/TranscribeCard.kt:39-45 |
| V2-063 | 2 | En grands caractères, « Arrêter et garder » est sous le bord pendant que je chante. | p2/d3 Ga #16, écran 15 ; p2/d3 Ga #39, écran 38 | En grands caractères, je lance une prise : « Arrêter et garder » est à l'écran. | A/audiotracks/AudioTracksScreen.kt:369 ; ? A/record/RecordBar.kt:145 |
| V2-064 | 2 | La phrase « C'est prêt : le pack… » s'affiche en haut de la liste, hors de l'écran où j'ai touché « Télécharger ». | p2/d4 Ga #18, écrans 24 et 85 | Je lis « C'est prêt » là où je viens de toucher « Télécharger », sans remonter. | A/library/SoundLibraryViewModel.kt:447 ; ? A/library/LibraryScreen.kt:533 |
| V2-065 | 2 | « Voir ses sons » d'un pack me ramène en haut de la page : les sons trouvés restent cachés plus bas. | p2/d4 Ga #72, écran 73 | Je touche « Voir ses sons » et les sons du pack sont sous mes yeux. | A/library/LibraryScreen.kt:533 |
| V2-066 | 2 | Le ✕ d'une version du morceau la supprime sans question ni message. | p2/d4 Hc #41, écrans 41 et 58 ; un ↶ du morceau existe (lu) ; p2/d4 Gb #46, écran 45 ; p2/d4 Gd #26, écrans 26 et 28 ; p2/d4 Gd #56, écran 57 ; p2/d4 Gf #26, écrans 27 et 72 | Je supprime une version et l'appli me propose de la reprendre. | A/record/SongVersionsSheet.kt:157 ; A/rhythm/RhythmViewModel.kt:6324 ; ? écran seul vu ; cause pas cherchée |
| V2-067 | 2 | Je chante sur le « Refrain 2 » : ma voix du premier refrain se tait partout, sans un mot (elle reste dans « Prises »). | p2/d4 Gc #78, écrans 85 et 92 ; même effet que C18-remix-133 (cause : départ en avance), ici sans avance signalée | Je chante une autre partie : la première voix reste, ou l'appli me dit qu'elle est remplacée et où la reprendre. | project-model/src/main/…/Takes.kt:51-82 |
| V2-068 | 2 | La liste annonce « C · Refrain » pour 8 mesures, mais le dernier passage est « G · Refrain 2 ». | p2/d4 Gc #22, écrans 58 et 66 | La liste donne à chaque refrain son vrai nom. | ? A/session/SessionScreen.kt |
| V2-069 | 2 | L'astuce m'envoie dans « Plus › Latence », qui n'existe pas en mode Simple. | p2/d4 Gc #86, écrans 87 et 111 | L'astuce ne cite que ce que je peux ouvrir dans mon mode. | A/audiotracks/AudioTracksScreen.kt:242 |
| V2-070 | 2 | « Ma bibliothèque », ouverte depuis ma voix, s'intitule « À mettre sur le pad 1 (Kick) ». | p2/d4 Gd #67, écran 68 | Le titre dit où ira le son que je choisis. | A/library/LibraryScreen.kt:127 |
| V2-071 | 2 | Avec la police à 200, « Enregistrer » passe sous les textes : il faut le chercher. | p2/d4 Gd #6, écran 7 ; p2/d4 Gd #30, écrans 31 et 34 ; p2/d4 Gd #78, écrans 79 et 80 | Je vois « Enregistrer » sans défiler, même en grande police. | ? A/audiotracks/AudioTracksScreen.kt:340 ; A/audiotracks/AudioTracksScreen.kt:537 ; ? A/audiotracks/AudioTracksScreen.kt |
| V2-072 | 2 | « Dupliquer » colle la copie juste derrière la dernière note, pas au début de la mesure suivante. | p2/d4 Ge #93, écrans 26 et 95 | Je duplique ma phrase d'une mesure et elle repart sur la mesure 2. | project-model/src/main/…/NoteEdits.kt:88-93 |
| V2-073 | 2 et 3 | En mode Simple, les ambiances d’effets sont introuvables et rien ne dit où elles sont. | p3/d4 Gc #8, écrans 9, 16, 20, 21, 24 ; p2/d4 Ge #50, écran 51 ; p2/d4 Gf #14, écrans 11, 13 et 15 ; p3/d5 Ib #85, écrans 85, 87, 90 | En Simple, je trouve les ambiances d’une piste, ou une phrase dit qu’elles sont en Pro. | ? A/mixer/QuickFx.kt ; A/synth/TrackBar.kt:129 ; 257 ; ? A/mixer/EffectsBox.kt |
| V2-074 | 2 | Le texte dit que les effets « s'ajoutent à la suite », mais le mien arrive en n° 3, au milieu. | p2/d4 Gf #33, écrans 34 et 82 | Mon effet se place où le texte le dit. | A/mixer/EffectsBox.kt:492 |
| V2-075 | 2 | Le Guide se déplie seul et couvre mon morceau. | p2/d4 Gf #8, écran 9 ; p2/d4 Hf #8, écrans 9 et 59 | Le Guide reste replié tant que je ne le touche pas. | ? A/guide/GuidePanel.kt |
| V2-076 | 2 | Je ne trouve pas comment n'afficher qu'une seule piste. | p2/d4 Ha #82, écran 83 | J'affiche une seule piste depuis son nom. | ? A/session/SessionScreen.kt |
| V2-077 | 2 | J'ai changé les accords du refrain, mais « Refrain 2 » et « Refrain 3 » gardent les anciens, sans que rien le dise. | p2/d4 Ha #37, écrans 38 et 79 ; p2/d4 Ha #36, écrans 37 et 96 | L'appli me dit quelles parties changent et lesquelles gardent leurs accords. | A/session/SongChords.kt:159 |
| V2-078 | 2 | « Tu écoutes les nouveaux accords » s'affiche alors que la boucle joue le couplet, pas la partie changée. | p2/d4 Ha #23, écran 24 | J'entends bien la partie dont je change les accords. | A/session/SongChords.kt:165 |
| V2-079 | 2 | « + A » fait une brique d'une seule mesure alors que ma boucle en dure trois. | p2/d4 Hb #52, écrans 53, 55 et 85 ; famille de C18-live-95 (4 au lieu de 3) | La brique dure autant que ma boucle. | ? A/session/SessionScreen.kt:776 ; ? A/rhythm/RhythmViewModel.kt:3908 |
| V2-080 | 2 | Les pads lancés avec ▶ s'arrêtent d'un coup quand le morceau arrive au bout, sans explication. | p2/d4 Hb #91 et #95, écrans 95 et 98 ; tiennent sans ▶ (écran 103) | Mes boucles de pads tournent jusqu'à ce que je les arrête, ou l'appli dit pourquoi elles s'arrêtent. | A/rhythm/RhythmViewModel.kt:4532 |
| V2-081 | 2 | « Jeter » efface la prise de pads aussitôt, sans question ni retour possible. | p2/d4 Hb #19, écrans 20 et 33 | Je touche « Jeter » par erreur et je peux reprendre ma prise. | A/padlive/PlayedTakeSheet.kt:106 |
| V2-082 | 2 | « Annuler » de ma prise disparaît quand je supprime une autre version. | p2/d4 Hc #42, écrans 42 et 59 | Je peux encore annuler ma prise après avoir rangé mes versions. | A/live/LiveScreen.kt:961 |
| V2-083 | 2 | La question annonce que la piste « Pads live » va partir, alors qu'elle reste. | p2/d4 Hc #51, écrans 51 et 65 | La question dit exactement ce qui va partir. | A/live/LiveScreen.kt:895-903 |
| V2-084 | 2 | À 130 %, le texte grandit mais les pads rapetissent, de 116 à 72 px. | p2/d4 Hd #71, écrans 73 et 82 | En grands textes, les pads gardent au moins leur taille. | A/padlive/PadLiveScreen.kt:559 ; 616 |
| V2-085 | 2 | Je change le son d'« Acid 303 » : aucun message, et la piste garde son ancien nom. | p2/d4 He #52, écrans 53 et 55 | La piste ou un message me dit le nouveau son. | project-model/src/main/…/DefaultNames.kt ; ? A/rhythm/RhythmViewModel.kt:1728 |
| V2-086 | 2 | ▶ « Morceau » ne joue que la boucle A, sans expliquer pourquoi. | p2/d4 He #13, écran 14 | Je touche ▶ « Morceau » et je sais ce qui joue. | ? A/ui/PlayStrip.kt |
| V2-087 | 2 | Après l'envoi, le choix du volume visé n'est plus visible. | p2/d4 He #44, écrans 45, 47 et 48 | Je retrouve le choix du volume avant un second envoi. | A/mixer/MasterLoudness.kt:267 ; ? A/export/ShareSheet.kt |
| V2-088 | 2 | Après « Descendre », la fiche montre l'autre partie : un second appui annule le premier. | p2/d4 Hf #34, écrans 35 et 36 | Je touche deux fois « Descendre » et ma partie descend de deux places. | A/session/SessionScreen.kt:594 ; A/session/PartSheet.kt:383 |
| V2-090 | 2 et 3 | Dans « Découper la chanson », les boutons qui envoient le bout choisi sont cachés sous le bas de l'écran | p2/d5 Ia #41, écran 42 ; p2/d5 Ic #12, écrans 13 et 14 ; p3/d2 Cf C/f #57, écran 57 ; p3/d2 Dc D/c #8, écrans 8 et 56 | Je vois « Sur un pad », « Dans le morceau » et « Dans le Live » sans faire défiler dès qu'un bout est choisi | A/remix/CutScreen.kt:1059 ; A/remix/CutScreen.kt:1063 ; A/remix/CutScreen.kt:1064 ; A/remix/CutScreen.kt:1072 |
| V2-091 | 2 et 3 | Le retour depuis « Changer le son » ferme aussi les réglages du pad | p2/d5 Ib #31, écran 32 ; p3/d2 Da D/a #9, écran 9 ; parent de V1-104 | Je reviens de « Changer le son » et je retrouve les réglages du même pad | A/padlive/PadModes.kt:111 ; ? A/ui/AppRoot.kt ; ? A/padlive/PadLiveScreen.kt |
| V2-092 | 2 | « Mettre dans mon projet » ne propose pas de créer un nouveau morceau pour la chanson | p2/d5 Ic #26, écrans 27 et 65 | Je choisis entre le morceau ouvert et un nouveau morceau quand j'envoie une chanson | A/remix/SongImportSheet.kt:47 ; A/ui/AppRoot.kt:1729 |
| V2-093 | 2 | Les − et + du défi changent le tempo du morceau sans le dire, et il reste changé après | p2/d5 Ie #12, écrans 12 et 41 | Je ralentis un défi, je le ferme, et mon morceau a gardé son tempo | A/padlive/Challenge.kt:201 ; A/padlive/Challenge.kt:445 ; A/padlive/Challenge.kt:672 |
| V2-094 | 2 | Entrer dans Pad Live et en sortir laisse un projet que je n'ai pas demandé | p2/d5 Ie #3, écran 3 | J'entre dans Pad Live, j'en sors sans rien jouer, et aucun projet neuf n'apparaît | A/ui/AppRoot.kt:1335 ; A/ui/AppRoot.kt:2013 ; ? A/projects/ProjectsViewModel.kt |
| V2-095 | 2 | Toucher une note sélectionnée ne l'enlève pas, alors que l'aide dit « Touche une note : elle s'enlève » | p2/d5 If #109, écran 110 | Je touche une note sélectionnée et elle s'enlève du premier coup, ou l'aide me dit qu'il faut deux touches | A/synth/PianoRoll.kt:708 |
| V2-096 | 2 et 3 | Dans la liste des sons d'une couche, le retour ferme tout le panneau des couches. | p3/d3 Fc #43, écran 43 (voisin V1-104) ; p2/d5 If #10, écran 11 | Dans la liste des sons d'une couche, je fais retour : le panneau des couches est là. | ? A/guide/TrackSheet.kt ; ? A/sounds/SoundBrowser.kt |
| V2-097 | 2 | Quitter le tuto fait disparaître sans un mot l'onglet « Acid 303 » tant que la piste est vide | p2/d5 Ja #30, écran 30 | Je quitte le tuto et l'onglet « Acid 303 » reste là, ou un mot me dit où le retrouver | A/tuto/TutoController.kt:373 ; ? A/ui/AppRoot.kt |
| V2-098 | 2 | Après « Plus tard », la carte du kit promise « plus loin » ne revient jamais | p2/d5 Je #59, écrans 1 et 59 | Je touche « Plus tard » et je retrouve la carte du kit là où le tuto l'annonce | project-model/src/main/…/tuto/TutoKit.kt:99 ; project-model/src/main/…/tuto/TutoKit.kt:160 ; A/ui/AppRoot.kt:2481 |
| V2-099 | 2 | Le pack téléchargé est « prêt », mais rien ne dit comment mettre le kit entier sur les pads | p2/d5 Je #90, écran 90 | Je touche un bouton après le téléchargement et le kit entier est sur mes pads | A/library/SoundLibraryViewModel.kt:446 |
| V2-100 | 2 et 3 | « 1 coup en trop ici » apparaît, la grille descend de 48 px et mon doigt coche une autre case | p3/d5 Jf #28, écrans 26 (y 469), 27 et 28 (y 517), 184 ; p2/d5 Je #30, écrans 28 et 30 | Je coche une case de trop et je retouche au même endroit : elle s'efface, la grille n'a pas bougé. | A/rhythm/RhythmScreen.kt:2119 ; A/rhythm/RhythmScreen.kt:2110 |
| V2-101 | 2 et 3 | En paysage, « Lire la suite » ouvre un panneau où la consigne n'est plus visible | p2/d5 Jf #145, écran 145 ; p3/d5 Jc #3, écrans 3, 16, 123 et 151 | Je touche « Lire la suite » en paysage et je lis toute la consigne | A/tuto/TutoPanel.kt:910 ; A/tuto/TutoPanel.kt:933 ; A/tuto/TutoPanel.kt:936 ; A/tuto/TutoPanel.kt:949 |
| V2-102 | 2 et 3 | En paysage, le panneau replié du tuto cache une grande partie de la grille à remplir | p2/d5 Jf #28, écrans 28 et 171 ; p3/d5 Jc #9, écrans 9 et 122 | Je vois en paysage les cases à remplir au-dessus du panneau replié | ? A/tuto/TutoPanel.kt:890 ; A/tuto/TutoPanel.kt:933 ; A/tuto/TutoPanel.kt:1695 |
| V2-103 | 2 | « Réussi » s'affiche avant que tous les coups demandés soient décalés | p2/d5 Jf #119, écrans 119 et 121 | Je lis « Réussi » seulement quand chaque coup demandé est décalé | project-model/src/main/…/tuto/TutoChecks.kt:1055 |
| V2-104 | 2 | La consigne demande Ré2, mais les pointillés sont sur Ré1 | p2/d5 Jf #172, écran 172 | Je vois les pointillés sur la note que la consigne nomme | A/tuto/TutoController.kt:542 ; A/ui/AppRoot.kt:2562 ; ? project-model/src/main/…/tuto/TutoChecks.kt |
| V2-105 | 3 | Pendant la boucle de « cette partie », toucher « le morceau » (il montre ■) arrête tout quand le morceau est encore vide, sans le dire | p3/d1 Aa #39, écrans 39 et 40 | Je touche « le morceau » alors qu’il est vide : un message me dit d’y poser une partie, et la boucle continue. | ? A/ui/PlayStrip.kt ; ? A/ui/TopBar.kt |
| V2-106 | 3 | « Nouvelle partie vide » crée une partie qui n’entre pas dans le morceau, sans un mot | p3/d1 Aa #55, écran 61 | Je touche « Nouvelle partie vide » : la partie est posée dans le morceau, ou un message me dit comment l’y ajouter. | A/ui/TopBar.kt:758 ; A/ui/AppRoot.kt:5365 ; A/session/SessionScreen.kt:803 |
| V2-107 | 3 | Le ⋮ d’un groupe replié ouvre les réglages du premier bout seulement : 16 mesures demandées, la partie en fait 17 | p3/d1 Aa #66, écran 68 | J’ouvre le ⋮ d’un groupe replié : la fiche dit quel bout elle règle, ou règle tout le groupe. | A/session/SessionScreen.kt:1127 ; A/session/PartSheet.kt:362 |
| V2-108 | 3 | Je cherche « neuro » pour la caisse claire : le seul son proposé est un kick | p3/d1 Aa #18, écran 19 | Je cherche un son pour la caisse claire : les caisses claires viennent d’abord, ou l’appli dit que le résultat est d’une autre famille. | A/library/SoundShelfBrowser.kt:314 ; A/library/SoundShelfBrowser.kt:430 |
| V2-109 | 3 | Mes projets ouvert depuis le morceau : le retour rend l’accueil, pas le morceau | p3/d1 Aa #84, écran 85 | J’ouvre Mes projets depuis mon morceau et je fais retour : je retrouve mon morceau. | A/ui/AppRoot.kt:1203 |
| V2-110 | 3 | De retour sur l’onglet Mix, la page est remontée tout en haut et l’export en cours n’est plus visible | p3/d1 Ae #27, écrans 28 et 82 ; p3/d1 Ac #69, écran 70 | Je reviens sur l’onglet Mix : la page est à la hauteur où je l’avais laissée. | ? A/mixer/MixerScreen.kt ; ? A/export/ShareSheet.kt |
| V2-111 | 3 | Des boucles de pads jouent encore, mais la page Structure ne dit pas ce qui joue et ses deux ▶ semblent à l’arrêt | p3/d1 Ad #57, écran 58 | Des boucles de pads jouent et je vais dans Structure : l’appli nomme ce qui joue et me donne un bouton pour l’arrêter. | ? A/ui/PlayStrip.kt ; ? A/ui/TopBar.kt |
| V2-112 | 3 | Chaque pas touché dans Acid 303, et chaque coup en mode Force, fait défiler la page : la grille part sous le doigt | p3/d1 Af #103 et #43, écrans 103 et 106 ; p3/d1 Af #42, écran 42 | Je touche plusieurs pas à la suite : la grille ne bouge pas entre deux touchers. | A/acid/AcidScreen.kt:157 ; A/rhythm/RhythmScreen.kt:1304 ; A/rhythm/RhythmScreen.kt:1308 |
| V2-113 | 3 | En mode Place, le curseur règle le coup 5 alors que j’ai touché le coup 11 en dernier | p3/d1 Af #50, écran 50 | Je touche un coup puis « Place » : le curseur règle ce coup-là. | ? A/rhythm/RhythmScreen.kt:1297 |
| V2-114 | 3 | Le Guide promet un clavier qui reste dans la gamme, il ouvre toutes les touches noires | p3/d1 Ba #7 et #9, écrans 7 et 8 ; voisin V1-005 (gamme choisie), ici pas choisie | J’ouvre le clavier depuis la carte du Guide : il est déjà réglé sur la gamme du morceau. | ? A/guide/GuidePanel.kt ; A/settings/Settings.kt:32 ; ? A/synth/SynthScreen.kt |
| V2-115 | 3 | « Enregistrer » allumé, le volume bougé sur la boucle ne s’enregistre pas, alors que la carte le promet | p3/d1 Bc #89 et #43, écrans 67 et 90 | J’enregistre pendant la boucle et je bouge le volume : il s’enregistre, ou la carte dit d’avance que le volume demande tout le morceau. | A/rhythm/RhythmViewModel.kt:6454 ; A/rhythm/RhythmViewModel.kt:6522 ; A/mixer/AutomationCard.kt:440 |
| V2-116 | 3 | Un geste enregistré sur une boucle de 8 mesures est replié dans une courbe de 1 mesure, sans avertissement | p3/d1 Bc #45, écran 53 | J’enregistre un réglage sur une boucle de 8 mesures : la courbe fait 8 mesures. | A/rhythm/RhythmViewModel.kt:6527 ; A/mixer/AutomationCard.kt:588 |
| V2-117 | 3 | Une piste choisie, toucher « Espace » n’ouvre pas le pavé du morceau : le bouton porte le même nom pour la piste et pour tout le morceau | p3/d1 Bd #65 et #66, écrans 66 et 67 | Une piste est choisie et je touche « Espace » : le pavé qui s’ouvre dit sur quoi il agit, et je le vois. | A/live/LiveFx.kt:172 |
| V2-118 | 3 | Le cadenas dit que l’effet s’arrête quand le doigt part, mais le pavé « Espace » reste noyé | p3/d1 Bd #39 et #69, écrans 40 et 70 | Cadenas ouvert, je lève le doigt du pavé « Espace » : la réverbe et l’écho reviennent comme avant. | A/live/LiveFx.kt:310 ; A/live/LiveXy.kt:295 |
| V2-119 | 3 | « Retirer » un effet dans le Guide me renvoie à une autre carte | p3/d1 Be #41, écrans 42 et 53 ; p3/d1 Be #91, écran 92 | Je touche « Retirer » : je reste dans la liste des effets de la même piste. | A/guide/GuidePanel.kt:895 ; A/guide/GuidePanel.kt:276 ; ? A/guide/GuideViewModel.kt:285 ; ? A/guide/GuideViewModel.kt |
| V2-120 | 3 | Le réglage « Groupe d'étouffement » manque sur certains pads, sans un mot. | p3/d2 Ca C/a #45, écrans 38 et 45 | Je vois « Groupe d'étouffement » sur chaque pad, ou une ligne qui dit pourquoi ce pad ne l'a pas. | A/rhythm/RhythmScreen.kt:1735 ; 1775 ; 1785 |
| V2-121 | 3 | La durée de note choisie sur une piste reste sur la suivante : ma note trop longue est effacée au toucher d'après. | p3/d2 Ca C/a #68-69, écran 69 | Je passe à une autre piste et ma première note a la durée courte de départ, ou la durée en cours est bien visible. | A/synth/PianoRoll.kt:403 |
| V2-122 | 3 | Quand je ferme une famille de styles, son extrait continue sans bouton d'arrêt visible. | p3/d2 Cc C/c #8-9, écran 8 | Je ferme la famille et l'extrait s'arrête, ou un bouton ■ reste à l'écran. | ? A/library/WizardScreen.kt:392 |
| V2-123 | 3 | Après l'import d'un fichier MIDI, rien ne dit où les notes sont allées. | p3/d2 Cd C/d #63-64, écrans 64, 78 et 79 | J'importe un fichier MIDI et je lis combien de notes sont entrées et sur quelle piste. | A/rhythm/RhythmViewModel.kt:12893-12924 ; project-model/src/main/…/MidiFile.kt:335 |
| V2-124 | 3 | Un bout est marqué « A » ou « Pad 5 » alors qu'il sert dans un autre morceau. | p3/d2 Cf C/f #84, écrans 35, 61, 71 et 84 ; p3/d5 Id #84, écran 84 | Je lis où sert le bout dans le morceau ouvert, ou le nom de l'autre morceau. | A/remix/WorkshopPieceSheet.kt:135 ; 237-243 ; A/remix/WorkshopScreen.kt:283 |
| V2-126 | 3 | Quand les effets sont ouverts, les 16 pads perdent leur nom : juste une note ♪. | p3/d2 Da D/a #69, écrans 69 et 74 à 76 | J'ouvre les effets et je lis encore le nom de chaque pad. | ? A/padlive/PadLiveScreen.kt:419 ; 462 |
| V2-127 | 3 | Le double toucher sur un point de la courbe efface le point d'à côté. | p3/d2 Dd D/d #30 et #37, écran 38 | Je touche deux fois un point et c'est ce point qui disparaît. | A/mixer/AutomationCard.kt:924 ; 938-945 |
| V2-128 | 3 | Pendant la lecture, la courbe revient seule à l'endroit joué. | p3/d2 Dd D/d #91, écran 92 | Je déplace la courbe pendant la lecture et elle reste où je l'ai mise. | A/mixer/AutomationCard.kt:634-639 |
| V2-129 | 3 | Après « Annuler » dans le partage, le nom que j'ai tapé est revenu à l'ancien. | p3/d2 Df D/f #40-42, écran 42 | Je touche « Annuler » à la question et le nom que j'ai tapé est encore là. | A/export/ShareSheet.kt:1114 ; 1156 ; 1178 |
| V2-130 | 3 | « Écouter seul » boucle la partie en cours (Intro) alors que la prise commence à la mesure 9 : on ne l'entend pas. | p3/d3 Eb #74, écran 74 | Je touche « Écouter seul » sur une prise posée mesure 9 : j'entends la prise. | ? A/audiotracks/AudioTracksScreen.kt ; ? A/rhythm/RhythmViewModel.kt:3630 |
| V2-131 | 3 | La « Grille des notes » s'ouvre autour de Do4, vide, alors que mes notes sont une octave plus bas. | p3/d3 Ec #67, revu écran 86 ; bon écran 99 | Je reviens sur « Grille des notes » : mes notes sont visibles sans défiler. | A/synth/PianoRoll.kt:966 |
| V2-132 | 3 | Depuis Notes, enregistrer une mélodie démarre sans clavier à l'écran. | p3/d3 Ed #112, écran 113 | Depuis Notes, j'enregistre « Une mélodie au clavier » : le clavier est à l'écran avant la première mesure. | ? A/synth/SynthScreen.kt:514 |
| V2-133 | 3 | Téléphone couché, le Mix s'ouvre déjà défilé : les curseurs n'ont pas de nom à l'écran. | p3/d3 Ed #34, écran 35 | Téléphone couché, j'ouvre le Mix : je lis le nom de chaque piste avec son curseur. | ? A/mixer/SimpleMix.kt |
| V2-134 | 3 | Dans Notes, les réglages prennent la page : il ne reste qu'un filet de grille en bas. | p3/d3 Ee #10, écran 11, revu écran 59 (voisin V1-239) | Je touche « Notes » : je vois assez de grille pour poser une note sans défiler. | ? A/synth/PianoRoll.kt:660 |
| V2-135 | 3 | Fermer la feuille « Changer le son » sans rien choisir laisse une autre piste choisie au Clavier. | p3/d3 Ee #81, écran 95 | J'ouvre « Changer le son » d'une autre piste et je ferme : au Clavier, ma piste est toujours choisie. | ? A/ui/AppRoot.kt ; A/ui/AppSpaces.kt:808 |
| V2-136 | 3 | « Continuer » rouvre Pad Live sans la prise que je venais de faire à réécouter. | p3/d3 Fa #17, écran 17 (prise non cherchée ailleurs ; voisin T17-55) | Je reviens dans Pad Live par « Continuer » : je peux réécouter ma dernière prise. | ? A/padlive/PlayedTakeSheet.kt:44 |
| V2-137 | 3 | Au Live, l'écran annonce « Montée, départ mesure 57/176 » mais ▶ joue « Drop en boucle ». | p3/d3 Fb #30 et #33, écrans 30 et 33 | Au Live, je touche ▶ : la partie qui joue est celle que l'écran annonçait. | A/ui/PlayStrip.kt:103-131 ; A/rhythm/RhythmViewModel.kt:10591 |
| V2-138 | 3 | « Réutiliser ce motif dans une autre partie » ouvre la page des parties sans emporter le motif ni dire quoi faire. | p3/d3 Fc #52, écran 52 ; copier-coller réussi écrans 68-73 | Je touche « Réutiliser ce motif dans une autre partie », je choisis une partie : le motif y est. | A/ui/AppRoot.kt:2224 ; A/guide/TrackSheet.kt:382 |
| V2-139 | 3 | La capture du rapport de bug ne montre pas la feuille ouverte à l'écran. | p3/d3 Fe #33, revu écran 37 | Une feuille est ouverte, je touche 📸 : la capture montre la feuille comme je la vois. | A/report/BugReportSheet.kt:361-365 |
| V2-140 | 3 | Appli en hindi, le rapport de bug est tout en français. | p3/d3 Fe #41, écran 41 (peut être voulu : le rapport est lu en français) | Appli en hindi, je relis mon rapport de bug dans ma langue avant de l'envoyer. | A/report/BugReport.kt:116 |
| V2-141 | 3 | Pendant une recherche, choisir une famille ne change rien ; en choisir une autre vide la recherche. | p3/d3 Ff #31, écran 31 (voisin C18-rythme-380) | Pendant une recherche, je touche une famille : la liste se filtre et le mot tapé reste. | ? A/library/SoundShelfBrowser.kt:390-431 |
| V2-142 | 3 | « Favoris » et « Récents » disparaissent selon la famille, et le texte dit de toucher ☆ alors que j'ai des favoris. | p3/d3 Ff #100, écran 100 | J'ai un favori : « Favoris » reste visible, ou l'écran dit qu'il est dans une autre famille. | A/library/SoundShelfBrowser.kt:437-450 |
| V2-143 | 3 | « Tout voir » grossit les lignes et montre moins de notes qu'avant. | p3/d3 Ff #92, écran 92 | Je touche « Tout voir » : toutes mes notes tiennent à l'écran. | A/synth/PianoRoll.kt:505-520 |
| V2-144 | 3 | « Poser » un autre son sur un pad qui jouait en « Coup » le remet en « Boucle » et son volume à 100 %, sans le dire. | p3/d4 Gd (rejeu) #43 (pad vide : coup), #46, #51-53, écrans 51 et 53 ; code relu : le pad est refait de zéro | Je pose un autre son sur un pad réglé en « Coup » à 70 % : il reste en « Coup » à 70 %, ou un message dit ce qui change. | A/rhythm/RhythmViewModel.kt:8816-8818 |
| V2-145 | 3 | Avec « Choisir », glisser pour tracer un cadre fait défiler la page : il faut d’abord tenir le doigt, et l’aide ne le dit pas. | p3/d4 Ga #38, 39, 44, 91, écran 92 ; code : un glissé parti avant 300 ms est rendu au défilement ; p3/d5 Ib #35, écran 35 ; essayé une seule fois, à rejouer avant de réparer | Avec « Choisir », je trace un cadre autour de mes notes : elles sont choisies ; ou l’aide me dit de tenir le doigt d’abord. | A/synth/PianoRoll.kt:1274-1300 ; A/synth/PianoRoll.kt:707 ; ? A/synth/PianoRoll.kt:449 |
| V2-146 | 3 | Passer de « Notes » au clavier et revenir perd l’outil « Choisir », la longueur de note et le pas de la grille. | p3/d4 Ga #88 et #101, écrans 89 et 102 | Je vais au clavier et je reviens dans « Notes » : mon outil, ma longueur et mon pas sont restés. | A/synth/PianoRoll.kt:449-456 |
| V2-147 | 3 | Sur la ligne du temps, glisser le bloc de la chanson ne fait rien et rien ne dit où la déplacer. | p3/d4 Gb #35 et #92, écrans 41 et 93 ; code : toucher, double toucher, appui long, aucun glissé | Je glisse un bloc : il se déplace ; ou une phrase me dit où le déplacer. | A/session/TimelineScreen.kt:1460-1482 |
| V2-148 | 3 | « Reprendre Mon premier morceau » recommence à « Étape 1 : choisis un style ». | p3/d4 Ge #92, écrans 92, 93, 109 ; code relu. Le morceau n’est pas perdu | Je touche « Reprendre Mon premier morceau » : je retrouve le morceau et l’étape où j’étais. | A/onboarding/LaunchChoice.kt:247 ; 414 ; A/ui/AppRoot.kt:2141-2145 ; 2165-2170 |
| V2-149 | 3 | Téléphone couché, la barre de partie pousse la grille des pas hors de l’écran. | p3/d4 Ha #53, écran 54 | Couché, j’ouvre la batterie : je vois la grille des pas sans défiler. | ? A/rhythm/RhythmScreen.kt |
| V2-150 | 3 | « 1/4 » touché sur la mesure 4 change aussi la mesure 3, alors que « Vider » ne vise que la mesure affichée. | p3/d4 Hc #36, écrans 38 et 41 ; code relu ; ↶ le rend | Je remplis la mesure affichée : les autres ne changent pas, ou le bouton dit qu’il remplit tout. | A/rhythm/RhythmViewModel.kt:11514-11517 ; project-model/src/main/…/Project.kt:323 ; A/rhythm/RhythmScreen.kt:1262-1277 |
| V2-151 | 3 | Dans l'assistant, « Supprimer » efface un pack de sons d'un coup, sans question ni « Annuler » | p3/d5 Ia #22, écrans 22-23 et 60 ; un pack se retélécharge, donc pas grave | Je touche « Supprimer » sur un pack dans l'assistant : l'appli me demande de confirmer, comme dans la Bibliothèque. | A/library/WizardScreen.kt:451 ; A/library/WizardScreen.kt:609 ; A/library/LibraryScreen.kt:544 |
| V2-152 | 3 | Après « ▲ octave », mes notes sortent de la grille visible et rien ne me dit où elles sont | p3/d5 Ib #42, écran 45 (vu à l'image), non revu | Je touche « ▲ octave » : la grille se déplace et mes notes restent sous mes yeux. | A/synth/PianoRoll.kt:742 ; A/synth/PianoRoll.kt:743 |
| V2-153 | 3 | Guide ouvert, la ligne du temps montre une seule piste, les boutons de zoom posés dessus | p3/d5 If #43, écrans 43 et 76 | J'ouvre la ligne du temps avec le Guide : je vois au moins trois pistes, sans bouton posé dessus. | A/session/TimelineScreen.kt:856 |
| V2-154 | 3 | « Montre-moi » pose le doigt à côté, le vrai bouton est caché sous le panneau | p3/d5 Jc #114, écrans 6, 23 et 114 | Je touche « Montre-moi » : le doigt fait le geste sur le bon bouton, et je le vois. | A/ui/AppRoot.kt:2513 ; A/ui/AppRoot.kt:4652 |
| V2-155 | 3 | « Montre-moi : l'appli l'écrit pour toi », mais la ligne s'efface et l'étape reste à faire | p3/d5 Jd #70, écrans 71, 72 et 77 | Je touche « Montre-moi » sur la ligne acide : elle reste écrite, ou le texte dit que c'est à moi de l'écrire. | project-model/src/main/resources/tutos/acid_techno.json:132 ; A/tuto/TutoController.kt:105 |
| V2-156 | 3 | Le tuto entoure « Écris-moi une ligne », puis refuse la ligne écrite sans dire quoi toucher | p3/d5 Jd #78, écrans 79 et 87 | Je touche le bouton entouré : l'étape est réussie, ou l'écran me dit de toucher les cases jaunes. | A/tuto/TutoController.kt:1376 ; A/acid/AcidScreen.kt:175 |
| V2-157 | 3 | « Regarde la carte » : le panneau du tuto cache la carte | p3/d5 Je #24, écrans 25 et 28 ; carte vers y 321-460, panneau y 60-432 | J'arrive à « Regarde la carte » : je vois la carte des parties sans rien toucher. | project-model/src/main/resources/tutos/house.json:344 ; A/tuto/TutoPanel.kt:933 |
| V2-158 | 3 | Je touche l'énergie « 1 · nappes » : rien ne change et la feuille ne dit rien | p3/d5 Je #109, écrans 110, 112, 131 et 132 ; p3/d5 Je #111, écrans 112 et 122 | Je choisis une énergie impossible : la feuille me dit tout de suite pourquoi. | A/session/PartSheet.kt:253 ; A/rhythm/RhythmViewModel.kt:4005 ; project-model/src/main/…/PartIntents.kt:437 ; A/session/PartSheet.kt:166 |
| V2-159 | 3 | Tuto fini, toucher un chapitre ne le rouvre pas | p3/d5 Jf #170, écrans 170 et 172 | Mon tuto est fini : je touche le chapitre 1 et je revois ses étapes. | A/tuto/TutoController.kt:415 ; A/tuto/TutoController.kt:201 ; A/tuto/TutoPanel.kt:1172 |

## 5. Détails neufs

Mêmes conventions qu'à la section 4.

| N° | Paquet | Défaut | Preuve | Phrase d'acceptation | Fichiers probables |
|---|---|---|---|---|---|
| V2-160 | 2 | L'icône des réglages de la piste n'a pas de mot et ressemble à celle du Mix. | p2/d1 Aa écrans 33-34, 75 | Je lis un mot sous l'icône des réglages de la piste. | ? A/ui/AppSpaces.kt:777 |
| V2-161 | 2 | Pour la vidéo, deux « Refrain » ont le même nom, et la partie choisie est cachée à droite. | p2/d1 Ab écrans 69, 110 ; parent C18-remix-194 | J'ouvre « Quelle partie ? » : la partie choisie est visible et se distingue des autres. | A/export/video/VideoSheet.kt:165 |
| V2-162 | 2 | « Mes bouts » n'a ni filtre ni recherche pour 72 bouts. | p2/d1 Ad #93, écran 103 ; p2/d1 Ad #126, écran 126 | Dans « Mes bouts », je retrouve un bout par son nom. | A/remix/WorkshopScreen.kt:171 ; A/library/SoundShelfBrowser.kt:353 |
| V2-163 | 2 | Après avoir annulé une pose, le bout dit toujours « Pad 1 », qui porte un autre bout. | p2/d1 Ad écrans 22, 30, 41, 64, 76 ; inverse de C18-remix-171 | J'annule une pose : le bout ne dit plus « Pad 1 ». | A/remix/StemBoardRouter.kt:505 |
| V2-164 | 2 et 3 | Je pose « Voix · Bout 1 », le message dit « Voix · Phrase 1 ». | p2/d1 Ad écrans 45, 50 ; parent C18-remix-37 ; p3/d5 Id #23, écran 23 | Je pose un bout : le message porte son nom. | A/remix/StemBoardRouter.kt:451 ; A/remix/CutShelfStore.kt:301 |
| V2-165 | 2 et 3 | Dans la bande de la piste, « -2.7 » et « +0.0 » n'ont ni nom ni unité. | p2/d1 Ae écrans 57-58 ; p2/d1 Af écrans 19-20, 82 ; p3/d3 Fc #94, écran 94 ; p3/d5 Ie #10, écrans 10 et 50 | Je lis « dB » ou un mot à côté du volume. | A/mixer/MixerScreen.kt:187 ; A/mixer/SimpleMix.kt:416 ; ? ; ? A/mixer/SimpleMix.kt:453 |
| V2-166 | 2 | Le « ● » de « Touche ● pour enregistrer ta prise » est coupé au bord. | p2/d1 Ba écran 18, image du testeur | Je vois le rond rouge en entier. | A/live/LiveScreen.kt:994 |
| V2-167 | 2 | En coréen, les mots des boutons sont coupés en deux. | p2/d1 Ba écrans 3, 64, images du testeur ; parents C18-langues-04, 09 | En coréen, chaque mot reste entier à la ligne. | A/padlive/PlayedTakeSheet.kt:50 |
| V2-168 | 2 | Le lexique ne connaît ni « tonalité » ni « FX », que l'appli emploie. | p2/d1 Bb #65, #73 ; p2/d1 Bb écran 23 ; p2/d1 Bb écrans 51, 63 ; parents T17-07, T17-113 | Je cherche « tonalité » dans le lexique : je lis sa définition. | A/learn/GlossaryPage.kt:89 ; A/tuto/TutoPanel.kt:1851 ; A/tuto/TutoPanel.kt:2589 ; A/help/ScreenHelp.kt:180 |
| V2-169 | 2 | « À la maison » ressemble à un bouton, mais rien ne se passe au toucher. | p2/d1 Bb #69, écrans 69-71 | Je touche « À la maison » : la variante joue, ou elle ne ressemble pas à un bouton. | ? A/tuto/TutoPanel.kt |
| V2-170 | 2 | En italien, le tuto dit « cassa » et « charleston », les pads « Kick » et « Hi-hat ». | p2/d1 Bb écrans 27, 99 ; parent T17-120 (portugais) | Le tuto et les pads emploient le même mot pour le même son. | ? A/tuto/TutoPanel.kt |
| V2-171 | 2 | Les étiquettes du « ? » se posent sur d'autres boutons. | p2/d1 Bb #92, écrans 20, 92 ; parent LP-11 | J'ouvre « ? » : chaque étiquette est près de son bouton et ne couvre rien. | A/learn/Spotlight.kt:342 |
| V2-172 | 2 | En italien, « Simple » est coupé en haut de l'écran. | p2/d1 Bb écrans 9, 101, image du testeur | Je lis « Simple » en entier en haut de l'écran. | ? A/ui/TopBar.kt |
| V2-173 | 2 | Les loupes de la Ligne du temps couvrent les parties G et H. | p2/d1 Bc écran 77 ; p2/d2 Db #16, écran 16 ; p2/d2 De #108, écrans 19 et 109 | Je vois toutes mes parties, les loupes ne couvrent rien. | A/session/TimelineScreen.kt:856 |
| V2-174 | 2 | La phrase sous les cases de l'Acid n'explique ni « ↑ » ni « ↑↑ ». | p2/d1 Bd écrans 36, 62 | Je lis sous les cases ce que veulent dire « ↑ » et « ↑↑ ». | A/acid/AcidScreen.kt:299 |
| V2-175 | 2 | « Sur un pad » pose le bout sur un pad du Live, alors que « Dans le Live » est un autre bouton. | p2/d1 Bf #54, #61, écrans 53-54, 59 | Avant de toucher, je sais où « Sur un pad » pose mon bout. | ? A/remix/WorkshopDock.kt ; ? A/remix/CutScreen.kt |
| V2-176 | 2 | Dans la découpe, je lis la durée du bout, jamais son début ni sa fin. | p2/d1 Bf écrans 21, 30 ; parent C18-remix-151 | Je choisis un bout : je lis où il commence et où il finit. | A/remix/CutScreen.kt:785 |
| V2-177 | 2 | Accordage et Onde n'affichent pas la même valeur en Panneau et en Curseurs | p2/d2 Cb #44, écrans 43, 46 et 49 | Je passe de Panneau à Curseurs : chaque réglage de la 303 affiche la même valeur. | A/acid/AcidScreen.kt:484 |
| V2-178 | 2 | « Lance la lecture et tourne un bouton » s'affiche alors que la lecture tourne déjà | p2/d2 Cb #32, écrans 33 et 34 | J'arme l'enregistrement pendant la lecture : la consigne dit seulement de tourner un bouton. | A/acid/AcidScreen.kt:469 |
| V2-179 | 2 | Deux touchers remettent la valeur d'usine, pas celle de mon son gardé, et rien ne le dit | p2/d2 Cb #39, écran 40 | Je touche deux fois un bouton : il revient à la valeur de mon son, ou le message dit que c'est celle d'usine. | A/acid/AcidScreen.kt:573 |
| V2-180 | 2 | La carte de mon son dit « Carré » alors que l'onde est réglée sur un mélange | p2/d2 Cb #42, écrans 43 et 61 | Je garde un son à l'onde mélangée : sa carte annonce la même onde que le bouton Onde. | ?A/sounds/SoundBrowser.kt |
| V2-181 | 2 | Deux boutons « Enregistrer » sur la page de la 303, sans la différence entre notes et mouvements | p2/d2 Cb #13, écrans 6, 14 et 43 | Je lis les deux boutons d'enregistrement : chacun dit ce qu'il enregistre. | A/ui/AppRoot.kt:3661 ; A/record/RecordChoice.kt:72 |
| V2-182 | 2 | « Effacer » vide le pad sur toutes les mesures sans dire ce qui est parti | p2/d2 Cc #41, écran 42 | Je touche « Effacer » : un message dit combien de coups sont partis, avec Annuler. | A/rhythm/RhythmScreen.kt:1286 |
| V2-183 | 2 | L'assistant annonce une guitare, mais propose une marimba et aucune guitare | p2/d2 Cd #37, écrans 38 et 40 ; p2/d2 Cd #33, écran 34 | Je lis le texte d'une étape : l'instrument qu'il annonce est bien celui proposé. | ?A/library/WizardScreen.kt ; ?project-model/src/main/…/StarterWizard.kt |
| V2-184 | 2 | « 22 autres sons » rouvre presque la même liste que « Pour ce style » | p2/d2 Cd #17, écrans 18 et 20 | J'ouvre « autres sons » : je vois des sons que « Pour ce style » ne montre pas. | A/library/SoundShelfBrowser.kt:137 |
| V2-185 | 2 | Des noms de sons restent en français (« Caisse claire », « Phrase de basse ») dans l'appli en portugais | p2/d2 Cd #17, écrans 18, 20, 28 et 42 | J'utilise l'appli en portugais : les noms des sons sont en portugais, résumé compris. | project-model/src/main/…/SoundLibrary.kt:162 |
| V2-186 | 2 | Je coupe « Créer cette piste » : tout disparaît sans dire ce que devient la piste | p2/d2 Cd #35, écran 36 | Je coupe « Créer cette piste » : une phrase dit que le morceau se fera sans elle. | A/library/WizardScreen.kt:1107 |
| V2-187 | 2 et 3 | Le résumé de l'assistant donne le son de la basse mais pas le motif choisi | p2/d2 Cd #42, écrans 43 et 45 ; p3/d4 Hf #60, écran 61 | Je lis le résumé : le motif de basse que j'ai choisi y est écrit. | ?A/library/WizardScreen.kt ; ? A/library/WizardScreen.kt:850-875 |
| V2-188 | 2 | Le petit tour promis à la création n'est qu'un Guide qui commence par le kick | p2/d2 Cd #45, écrans 46 et 47 | Je crée le morceau : le petit tour annoncé me montre comment le jouer en entier et écouter chaque partie. | ?A/library/WizardScreen.kt ; ?A/guide/GuidePanel.kt |
| V2-189 | 2 | Après avoir téléchargé un pack, le shaker choisi d'office reste un son intégré | p2/d2 Cd #21, écrans 22 et 28 | Je télécharge un pack : l'assistant prend ses sons, ou dit pourquoi il garde un son intégré. | ?A/library/WizardScreen.kt |
| V2-190 | 2 | Le message du Guide montre « Garder {bpm} BPM » avec les accolades | p2/d2 Ce #92, écran 93 | Je garde le tempo depuis le Guide : le message dit « Fait : Garder 120 BPM ». | A/guide/GuideViewModel.kt:446 ; A/guide/GuideViewModel.kt:470 |
| V2-191 | 2 | Je remets une carte du Guide à plus tard et l'appli dit « Fait : Plus tard » | p2/d2 Ce #90, écrans 91 et 92 | Je touche « Plus tard » : le message dit que la carte est remise à plus tard, sans « Fait ». | A/guide/GuideViewModel.kt:446 |
| V2-192 | 2 | Après suppression d'une piste, c'est la première, vide, qui est choisie, et Annuler ne rend pas la bonne | p2/d2 Ce #68, écrans 69 et 72 | Je supprime une piste : sa voisine est choisie ; Annuler choisit de nouveau la piste revenue. | A/rhythm/RhythmViewModel.kt:1267 |
| V2-193 | 2 | Garder le nom d'un son fait sauter la page vers Volume et Effets | p2/d2 Ce #26, écran 27 | Je garde un son sous un nom : la page reste où j'étais. | ?A/sounds/SoundBrowser.kt |
| V2-194 | 2 | Le bouton « Clavier » flottant et l'onglet « Clavier » ont le même nom mais font deux choses | p2/d2 Ce #37, écran 38 | Je lis le bouton flottant : son nom dit qu'il ouvre le petit clavier. | ?A/ui/AppRoot.kt |
| V2-195 | 2 et 3 | « Vider dans la partie A » efface les notes sans message ni Annuler proposé | p2/d2 Ce #14, écran 15 ; clearNotes le dit déjà (:8325) ; p3/d3 Ee #26, écran 27 | Je vide une piste : un message dit combien de notes sont parties, avec Annuler. | A/rhythm/RhythmViewModel.kt:8329 ; A/synth/TrackBar.kt:242 |
| V2-196 | 2 | Guide replié, les noms sous les boutons de la barre du bas deviennent minuscules | p2/d2 Ce #86, écrans 52, 87 et 93 | Je replie le Guide : les noms de la barre du bas restent aussi lisibles que Guide ouvert. | A/ui/ThumbBar.kt:131 |
| V2-197 | 2 | Les huit pastilles de couleur d'une piste n'ont pas de nom | p2/d2 Ce #33, écrans 34 et 86 | Je parcours les couleurs avec le lecteur d'écran : chacune dit son nom. | ?A/synth/TrackBar.kt |
| V2-198 | 2 | Le bilan dit quatre fois que le fichier est moins fort que la cible, jamais pourquoi ni quoi faire | p2/d2 Cf #69, écrans 70, 71 et 73 ; p2/d5 Jd #53, écrans 53 et 61 | Je lis « moins fort que la cible » : la raison et le geste à faire sont écrits à côté. | A/export/ExportBilan.kt:97 ; raison déjà écrite dans A/export/TargetReach.kt:49 ; A/export/ExportBilan.kt:49 ; A/export/ExportBilan.kt:122 |
| V2-199 | 2 | « Volume : −7,5 » affiche la cible, alors que le fichier est mesuré à −10,6 | p2/d2 Cf #73, écrans 51, 70 et 74 | Je lis le volume avant de partager : je vois le mot « cible », ou la valeur mesurée. | A/export/ShareSheet.kt:590 |
| V2-200 | 2 | « Graves · Médiums · Aigus » est groupé à gauche, pas sous les zones du dessin | p2/d2 Cf #43, écrans 44 et 45 | Je regarde le spectre : chaque mot est sous sa zone. | A/analysis/AnalysisViews.kt:77 |
| V2-201 | 2 | En lecture, toucher la règle programme le saut à la fin de la partie, sans l'écrire | p2/d2 Db #20, écrans 20 et 28 | Je touche une mesure plus loin : l'écran dit « Ensuite : … » comme dans la vue normale. | A/session/TimelineScreen.kt:1250 |
| V2-202 | 2 | Ma boucle s'éteint quand je quitte la grande vue | p2/d2 Db #54, écrans 53 et 54 | Je quitte la grande vue : ma boucle reste allumée, ou un mot dit qu'elle s'arrête. | ?A/session/TimelineScreen.kt:836 |
| V2-203 | 2 | En mode Simple, Annuler et Rétablir sont dans l'ordre inverse du mode Pro | p2/d2 Db #87, écrans 87, 98 et 100 | Je passe de Simple à Pro : Annuler reste à gauche de Rétablir. | ?A/ui/TopBar.kt:203 |
| V2-204 | 2 | Changer le son d'une piste change les accords affichés du morceau | p2/d2 Dc #22, écrans 25, 27 et 28 | Je change le son d'une piste : les accords du morceau restent les mêmes. | ?project-model/src/main/…/ChordTrack.kt:103 (basse reconnue pour deviner) |
| V2-205 | 2 | « Retirer la partie du morceau » ferme la fiche sans message | p2/d2 Dc #34, écrans 34 et 56 | Je retire une partie : un message le dit, avec Annuler. | A/session/PartSheet.kt:396 |
| V2-206 | 2 | Le haut annonce « Drop 4 en boucle » alors que la boucle est éteinte | p2/d2 Dc #56, écrans 56 et 58 ; parent de V1-069, sans l'arrêt | Je joue le morceau sans boucle : le haut n'écrit pas « en boucle ». | ?A/ui/TopBar.kt |
| V2-207 | 2 | Les bulles d'aide du Live sont décalées d'une colonne et se chevauchent | p2/d2 Dd #38, écran 38 | J'affiche les légendes du Live : chacune est au-dessus de son bouton, sans rien couvrir. | A/live/LiveScreen.kt:1769 |
| V2-208 | 2 | Le texte de REC parle d'un bouton M, mais l'écran montre un haut-parleur | p2/d2 Dd #44, écrans 44 et 61 | Je lis l'aide de REC : elle nomme le bouton comme je le vois. | ?A/live/LiveScreen.kt ; traduction rep_t17_live.json:5 |
| V2-209 | 2 | « Départ : 1 mesure » passe au choix suivant à chaque toucher, sans montrer la liste | p2/d2 Dd #35, écrans 35 et 37 | Je touche « Départ » : je vois tous les choix et je prends le mien. | ?A/live/LiveScreen.kt |
| V2-210 | 2 | « Trouvés dans tes notes » s'affiche même pour une partie sans aucune note | p2/d2 De #49, écran 50 | J'ouvre les accords d'une partie vide : l'appli dit qu'il n'y a pas encore de notes. | A/session/SongChords.kt:201 ; project-model/src/main/…/ChordTrack.kt:35 |
| V2-211 | 2 | « Groove, avec la basse » s'affiche alors que cette partie n'a pas de basse | p2/d2 De #86, écrans 17, 87 et 95 | Je lis le nom d'une partie : il ne cite que des pistes qui y jouent. | project-model/src/main/…/StarterWizard.kt:157 |
| V2-212 | 2 | Le bouton Coupure reste à 25 alors que sa courbe monte | p2/d2 De #105, écrans 105 à 107 | J'écoute une montée : le bouton Coupure bouge avec la courbe, ou dit qu'une courbe le pilote. | ?A/acid/AcidScreen.kt |
| V2-213 | 2 | Je viens d'ajouter la piste 303, mais Annuler reste gris | p2/d2 De #22, écran 23 | J'ajoute la piste 303 : Annuler la retire. | ?A/rhythm/RhythmViewModel.kt |
| V2-214 | 2 | Le titre dit « Pas 3 » sans la mesure, qui change seule avec la lecture | p2/d2 De #41, écran 42 | J'ouvre un pas : le titre dit sa mesure et son numéro. | ?A/acid/AcidScreen.kt |
| V2-215 | 2 | Le bilan dit « moins fort que la cible » et, juste dessous, « trop fort par endroits » | p2/d2 Df #60, écran 61 | Je lis le bilan : un seul avis dit s'il faut monter, baisser ou envoyer. | A/export/ExportCheck.kt:292 ; A/export/ExportBilan.kt:97 |
| V2-216 | 2 | Mix écrit « 3 » effets sous la chanson, sa fiche dit « Effets en place : 1 sur 8 ». | p2/d3 Ea #45, écran 45, revu écran 59 | Je regarde une tranche puis sa fiche : le nombre d'effets est le même. | A/mixer/EffectsBox.kt:214 ; A/mixer/Console.kt:288 |
| V2-217 | 2 | « Retirer du morceau » ne dit rien : ni que la chanson est gardée, ni qu'« Annuler » la ramène. | p2/d3 Ea #39, écran 39, revu écran 57 | Je touche « Retirer du morceau » : un message dit que la chanson est retirée, reste dans Remix, et « Annuler » la remet. | A/remix/RemixScreen.kt:972 ; A/rhythm/RhythmViewModel.kt:6905 |
| V2-218 | 2 | Les curseurs des quatre pistes de la chanson n'écrivent aucune valeur. | p2/d3 Ea #19, écran 19 | Je regarde les quatre pistes de la chanson dans Mix : chaque curseur écrit sa valeur. | A/remix/RemixScreen.kt:1336 |
| V2-219 | 2 | La montée ajoutée porte le nom du bout d'avant : rien ne dit « montée ». | p2/d3 Eb #22, écran 23 | J'ajoute une montée : son bout s'appelle « Montée » dans la liste des parties. | project-model/src/main/…/PartIntents.kt:279 |
| V2-220 | 2 | Sur la première partie, « Montée avant » est grisé sans dire pourquoi. | p2/d3 Eb #15, écran 16 | Je regarde « Montée avant » grisé : une phrase dit qu'il faut une partie avant. | A/session/PartSheet.kt:218-219 |
| V2-221 | 2 | Dans l'assistant, « Créer et écouter » est coupé par le bas de l'écran. | p2/d3 Eb #8, écran 9 | J'ouvre la carte d'un style : « Créer et écouter » est visible en entier. | A/library/WizardScreen.kt:417 |
| V2-222 | 2 | La liste dit que la Fin dure 4 mesures, la brique du même nom dit 8. | p2/d3 Eb #33, écran 34 | Je lis la durée d'une partie : la liste et la brique s'accordent, ou disent ce qu'elles comptent. | ? A/session/SessionScreen.kt:574 |
| V2-223 | 2 | Toucher le nom de ma prise ne fait rien et aucune action n'est visible à côté. | p2/d3 Ec #19, écran 22 | Je touche ma prise : ses actions (couper, refaire, retirer) apparaissent. | ? A/audiotracks/AudioTracksScreen.kt:563 |
| V2-224 | 2 | Le Guide cache le bas de la carte de la prise et l'onde retient le doigt : la page ne défile pas. | p2/d3 Ec #18, écran 21 ; le testeur ne sait pas si la page était à sa fin | Je glisse vers le haut depuis l'onde de ma prise : la page défile jusqu'au bout de la carte. | ? A/audiotracks/AudioTracksScreen.kt:607 |
| V2-225 | 2 | Dans l'assistant, le style « Minimal » se lit « Minim / al ». | p2/d3 Ec #12, écran 13 | Je lis le nom de chaque style en un seul morceau. | ? A/library/WizardScreen.kt:388 |
| V2-226 | 2 | Sur deux lignes, le texte du bouton « Micro : ta voix, une guitare… » n'est pas aligné. | p2/d3 Ec #13, écran 15 | Je lis le bouton du micro sur deux lignes : les deux lignes sont alignées. | ? A/audiotracks/AudioTracksScreen.kt |
| V2-227 | 2 | « Créer le fichier de 8 mesures » donne 15 s au lieu d'environ 11, sans dire que la fin du son est ajoutée. | p2/d3 Ed #53, écran 54, revu écran 86 ; durée mesurée au banc, à confirmer sur le téléphone | Je crée une boucle de 8 mesures : le fichier dure 8 mesures, ou l'écran dit ce qui est ajouté à la fin. | A/export/ExportSpan.kt:20 et 41 |
| V2-228 | 2 et 3 | Le fondu de 8 s reste choisi quand on passe à une boucle d'environ 11 s, sans un mot. | p2/d3 Ed #50, écran 50 ; p3/d5 Ic #47, écran 47 | Je passe à la boucle avec un fondu long : l'écran me prévient, ou remet « Aucun ». | A/export/ExportSpan.kt:40 ; ? A/export/ExportOptions.kt ; A/mixer/MixerScreen.kt:900 |
| V2-229 | 2 | Renvoyer un bout retaillé dans le Live ajoute une case B du même nom que la case A. | p2/d3 Ee #43, écran 48 | Je renvoie un bout retaillé dans le Live : il remplace l'ancien, ou les deux cases ont des noms différents. | A/remix/StemBoardRouter.kt:388 |
| V2-230 | 2 | Le « + » d'un pad vide ne parle ni de mes bouts découpés ni de l'atelier. | p2/d3 Ee #69, écran 69, revu écran 76 ; Ef #48-54 : les bouts sont cachés dans Ma bibliothèque | Je touche « + » sur un pad vide : « Mes bouts » est proposé. | A/ui/AppRoot.kt:817-822 |
| V2-231 | 2 | Ouvert depuis un bout, « Fondu d'entrée » agit sur toute la partie. | p2/d3 Ef #87, écran 91 | J'ouvre le menu d'un bout : le fondu porte sur ce bout, ou le bouton dit « toute la partie ». | A/session/PartSheet.kt:220 |
| V2-232 | 2 | Après « Dans le Live » ou « Sur un pad », aucun « Voir » pour aller à l'endroit rempli. | p2/d3 Ef #57, écran 60, revu écran 18 | J'envoie un bout dans le Live : le message propose « Voir », comme après « Dans le morceau ». | A/remix/StemBoardRouter.kt:388 |
| V2-233 | 2 | « Voix » reste en français dans l'appli en arabe. | p2/d3 Ef #45, écran 47, revu écran 58 | En arabe, je lis le nom de chaque piste de la chanson en arabe. | A/remix/StemBoardRouter.kt:826 |
| V2-234 | 2 | Rouvrir la découpe remet l'aimant sur « Au temps », sans le dire. | p2/d3 Ef #56, écran 59 | Je règle l'aimant sur « À la mesure » et je rouvre la découpe : il y est encore. | A/remix/CutScreen.kt:689 ; A/remix/PadPick.kt:92 |
| V2-235 | 2 | En arabe, « 1 % » se coupe de part et d'autre du titre et la barre part de la gauche. | p2/d3 Ef #2, écran 3 | En arabe, je lis le pourcentage d'un seul tenant et la barre avance depuis la droite. | A/remix/RemixScreen.kt:672 |
| V2-236 | 2 | Deux cartes de l'atelier au même passage s'allument et se marquent ensemble ; le message peut nommer l'autre. | p2/d3 Fa #17, écran 18 ; p2/d3 Fe #71, écran 71 | J'écoute ou j'envoie un bout : seule sa carte change, et le message porte son nom. | A/remix/WorkshopScreen.kt:165 ; A/remix/WorkshopScreen.kt:405 |
| V2-237 | 2 | « Sur quel pad ? » désigne tantôt les pads du Live, tantôt ceux du Rythme, sous le même titre. | p2/d3 Fa #35, écran 36, revu écran 55 | Je lis « Sur quel pad ? » : le titre dit s'il s'agit du Live ou du Rythme. | A/remix/PadPick.kt:41 ; A/remix/WorkshopDock.kt:198 et 304 |
| V2-238 | 2 | La structure vide parle d'intro, couplet et refrain, mais n'offre que « + A » et « nouvelle partie vide ». | p2/d3 Fb #64, écran 64 | Ma structure est vide : je peux ajouter une intro, un couplet ou un refrain par leur nom. | ? A/session/SessionScreen.kt:769 |
| V2-239 | 2 | Le panneau « Le son » garde l'ancien nom du son que je viens de renommer. | p2/d3 Fd #103, écran 103, revu écran 106 | Je renomme mon son : le panneau « Le son » écrit le nouveau nom. | A/synth/SynthScreen.kt:686 |
| V2-240 | 2 | « Enregistrement » se coupe au milieu du mot pendant la prise. | p2/d3 Fd #55, écran 56 | Pendant la prise, je lis « Enregistrement » d'un seul tenant. | ? A/record/RecordBar.kt |
| V2-241 | 2 | « Dans le Live » remplit une case Remix, c'est « Sur un pad » qui remplit les pads du Live. | p2/d3 Fe #46, écran 46 | Je lis les deux boutons d'envoi : chacun dit où va le bout, case ou pad du Live. | A/remix/StemBoardRouter.kt:388 ; A/remix/StemBoardScreen.kt:701 |
| V2-242 | 2 | L'aide de la découpe parle d'une tête orange, elle est bleue à l'écran. | p2/d3 Fe #49, écran 49, revu écran 25 | Je lis l'aide de la découpe : la couleur citée est celle que je vois. | A/help/ScreenHelp.kt:87 ; A/remix/CutWave.kt:185 |
| V2-243 | 2 | Toucher les mots « Caler au tempo » ne bascule pas l'interrupteur. | p2/d3 Ff #35, écran 35 | Je touche « Caler au tempo » : l'interrupteur bascule. | A/remix/RemixScreen.kt:892-893 |
| V2-244 | 2 | « Annuler » est à moitié caché par « Mettre dans mon projet ». | p2/d3 Ff #21, écran 21 | J'importe une chanson : « Annuler » se voit en entier. | A/remix/SongImportSheet.kt:154 |
| V2-245 | 2 | Un son s'appelle « Caisse claire 1 » alors que l'appli est en polonais. | p2/d4 Ga #32, écran 33 | Je lis le nom de chaque son dans ma langue. | ? project-model/src/main/…/SoundLibrary.kt:162 |
| V2-246 | 2 | Le son que je viens d'écouter dans la liste n'est pas mis en évidence. | p2/d4 Ga #15, écran 16 | Je vois d'un coup d'œil quel son je viens d'écouter. | ? A/library/LibraryScreen.kt |
| V2-247 | 2 | Après ↶, « Annulé : la batterie » ne dit pas quel changement est parti. | p2/d4 Gb #48, écrans 31 et 47 | Je lis ce qui a été défait (le volume, la couche, le rythme). | A/rhythm/RhythmViewModel.kt:11351 ; 13211 |
| V2-248 | 2 | « Effets en place : 0 sur 8 » alors que je viens de mettre une ambiance. | p2/d4 Gb #20, écran 20 | Le compte des effets tient compte de l'ambiance, ou dit qu'elle est à part. | A/mixer/EffectsBox.kt:214 |
| V2-249 | 2 | La piste faite avec un son pris au micro s'appelle « Synthé ». | p2/d4 Gb #52, écrans 52 et 71 | La piste porte le nom de mon son enregistré. | ? A/rhythm/RhythmViewModel.kt |
| V2-250 | 2 | Pendant que ma voix s'enregistre, rien ne le dit dans « Plus ». | p2/d4 Gc #75, écran 76 | Je vois partout que la prise tourne. | ? A/ui/AppRoot.kt |
| V2-251 | 2 | Sous « Joue », aucun choix n'est allumé avant que je touche. | p2/d4 Gc #25, écran 26 | Je vois quel choix est en place. | A/audiotracks/AudioTracksScreen.kt:673 |
| V2-252 | 2 | Trois lignes « C · Refrain » identiques : je ne sais pas laquelle est laquelle. | p2/d4 Gc #17, écrans 17 et 73 | Chaque passage se distingue (numéro ou mesure). | A/audiotracks/AudioTracksScreen.kt:660 |
| V2-253 | 2 | « Volume au max » et « À l'envers » agissent sans rien dire. | p2/d4 Gd #36 et #38, écran 37 ; p2/d4 Ge #35, écrans 28 et 36 | Un mot me dit que ma prise a changé. | ? A/audiotracks/AudioTracksScreen.kt ; A/synth/PianoRoll.kt:771 |
| V2-254 | 2 | « Basse en fantôme » est hors de l'écran : rien ne montre qu'il y a une suite. | p2/d4 Ge #14, écran 15 | Je vois qu'il y a d'autres boutons à faire défiler. | A/synth/PianoRoll.kt:622 |
| V2-255 | 2 | Dans « Joue dans », éteindre la dernière lettre rallume « Tout ». | p2/d4 Gf #20, écrans 21 et 71 ; p2/d4 Gf #81, écrans 27 et 82 | Éteindre la dernière partie ne me remet pas l'effet partout sans me le dire. | project-model/src/main/…/Effects.kt:547 ; A/mixer/EffectsBox.kt:243 ; 337 |
| V2-256 | 2 | L'en-tête dit que « Modifier » m'emmène au réglage, mais les lignes de courbe n'ont pas ce bouton. | p2/d4 Ha #16, écrans 17 et 82 | Chaque ligne a son « Modifier », ou l'en-tête ne le promet pas. | A/mixer/WhatPlays.kt:208 ; 289 ; 377 |
| V2-257 | 2 | La feuille des sons se ferme dès le premier son touché : pas moyen d'en comparer plusieurs. | p2/d4 Ha #55, écran 56 | J'essaie plusieurs sons sans rouvrir la feuille. | ? écran seul vu ; cause pas cherchée |
| V2-258 | 2 | « Mélange de pistes d'autres parties », « Bout 2 » et « Partie 5 » : trois façons de nommer la même chose. | p2/d4 Ha #39, écrans 40 et 97 | Une partie porte le même nom partout. | A/session/SessionScreen.kt:1013 |
| V2-259 | 2 | « Pads live » reste en français dans une autre langue. | p2/d4 Hb #67, écran 68 ; p2/d4 Hc #26, écran 35 | Je lis ce nom dans ma langue. | project-model/src/main/…/DefaultNames.kt:24 ; A/rhythm/RhythmViewModel.kt:5994 ; 6019 |
| V2-260 | 2 | Un ancien message revient quand je rouvre Pad Live. | p2/d4 Hb #60, écrans 61 et 87 | Je ne vois que les messages de ce que je viens de faire. | ? A/padlive/PadLiveScreen.kt:318-324 |
| V2-261 | 2 | Deux colonnes du Live portent le même nom « Pads live ». | p2/d4 Hc #32, écrans 32 et 65 | Chaque prise a son nom. | A/rhythm/RhythmViewModel.kt:5994 ; 6019 |
| V2-262 | 2 | Le conseil du Live couvre la grille. | p2/d4 Hc #35, écran 35 | Je lis le conseil sans qu'il cache mes cases. | ? A/live/LiveScreen.kt |
| V2-263 | 2 | « Arrêter » et « Tout arrêter » se chevauchent. | p2/d4 Hc #16, écran 16 | Les deux boutons sont séparés. | ? A/live/LiveScreen.kt:1769 |
| V2-264 | 2 | La lettre « A » d'une scène est rognée. | p2/d4 Hc #35, écrans 35 et 65 ; p2/d4 Hf #14, écrans 15 et 37 | Je lis la lettre en entier. | ? A/live/LiveScreen.kt ; ? A/session/SessionScreen.kt |
| V2-265 | 2 | Le message « Nouveau son » couvre le dossier et le titre. | p2/d4 He #21, écrans 21 et 57 | Le message ne cache pas ce que je lis. | A/ui/AppRoot.kt:5691 |
| V2-266 | 2 | « ne joue plus dans D · Break » : je ne sais pas si je l'ai voulu ni comment revenir. | p2/d4 Hf #20, écrans 21 et 22 | Le message dit ce qui a changé et comment revenir. | A/rhythm/RhythmViewModel.kt:3875 |
| V2-267 | 2 | Le bouton « Annuler » de la séparation descend juste au moment où je veux le toucher | p2/d5 Ia #18, écrans 19 et 22 | Je touche « Annuler » pendant la séparation, au même endroit du début à la fin, et elle s'arrête du premier coup | ? A/remix/RemixScreen.kt:800 |
| V2-268 | 2 et 3 | Le titre des briques du Live est coupé | p2/d5 Ia #52, écran 53 ; p2/d5 Ib #38, écran 39 ; p3/d2 De D/e #85, écran 85 (image) ; p3/d3 Fb #8, écran 8 (voisin T17-67 : titre absent) | Je lis le titre des briques en entier, dans toutes les langues | A/live/LiveScreen.kt:718 ; A/live/LiveScreen.kt:1059-1062 ; ? A/live/LiveScreen.kt:705 |
| V2-269 | 2 | L'aide de Pad Live parle d'un carré rouge alors que les couleurs pour daltoniens sont choisies | p2/d5 Ib #36, écran 37 | Je lis dans l'aide la couleur que je vois vraiment à l'écran | A/help/ScreenHelp.kt:38 ; A/padlive/PadLiveScreen.kt:1342 |
| V2-270 | 2 | La durée écrite sur un pad est coupée | p2/d5 Ib #51, écran 52 | Je lis la durée entière de la boucle sur chaque pad | A/ui/Plurals.kt:7 ; ? A/session/LivePadsFullScreen.kt |
| V2-271 | 2 | Un texte parle de « Rythme, Acide ou Synthé » alors que les onglets portent d'autres noms | p2/d5 Id #29, écran 30 | Je lis dans le texte les mêmes noms que sur les onglets | A/ui/AppRoot.kt:4780 |
| V2-272 | 2 | Le même morceau dure 0:05 en plein écran et 0:06 ailleurs | p2/d5 Id #76, écrans 77, 79 et 65 | Je lis la même durée partout pour le même morceau | A/session/TimelineScreen.kt:769 ; A/session/SessionScreen.kt:754 ; ? A/mixer/MasterLoudness.kt:343 |
| V2-273 | 2 | Après un défi raté, rien ne permet de ralentir sur l'écran du résultat | p2/d5 Ie #21, écrans 21 et 35 | Je ralentis le défi depuis le résultat raté, sans devoir d'abord rejouer | A/padlive/Challenge.kt:485 ; A/padlive/Challenge.kt:540 |
| V2-274 | 2 | En japonais, le bouton « Tout couper » est tronqué en plein écran | p2/d5 Ie #42, écrans 42 et 21 | Je lis « Tout couper » en entier en japonais | A/session/LivePadsFullScreen.kt:410 |
| V2-275 | 2 | En Simple, régler le son n'amène qu'à « Changer le son » | p2/d5 If #56, écran 57 | Je touche le réglage du son en Simple et j'arrive sur des réglages, ou le bouton dit « Changer le son » | A/synth/SynthScreen.kt:266 ; A/synth/SynthScreen.kt:337 |
| V2-276 | 2 | La page ne défile pas quand le doigt part à côté du bouton flottant « Clavier » | p2/d5 If #69, écrans 70 et 76 | Je glisse depuis la bande vide à côté du bouton « Clavier » et la page défile | A/synth/FloatingKeyboard.kt:65 ; A/synth/SynthScreen.kt:543 |
| V2-277 | 2 | Le bouton de partage touche le bord de l'écran | p2/d5 If , écrans 4 et 107 | Je vois le bouton de partage avec la même marge que ses voisins | ? A/ui/AppSpaces.kt |
| V2-278 | 2 | Un chapitre jamais ouvert affiche déjà 7/9 | p2/d5 Ja #82, écrans 82 et 96 ; aussi Jc écran 96 | Je vois 0 étape faite sur un chapitre que je n'ai jamais ouvert, ou un mot m'explique ce qui est déjà fait | A/tuto/TutoPanel.kt:2355 |
| V2-279 | 2 | La question « Remplacer tes effets ? » ne dit pas que l'écho et la courbe partent aussi | p2/d5 Jb #89, écrans 37, 89 et 90 | Je lis dans la question tout ce qui va partir : effets, écho et courbe dessinée | A/mixer/QuickFx.kt:113 |
| V2-280 | 2 | La fenêtre des effets de la mélodie dit « Pour : Basse » | p2/d5 Jb #26, écran 26 | J'ouvre les effets de la mélodie et je lis « Pour : Mélodie » | A/mixer/QuickFx.kt:132 |
| V2-281 | 2 | Le Guide demande de placer les accords mais met en avant « Garder ces places » | p2/d5 Jb #76, écran 76 | Je vois d'abord le bouton qui place la piste que le Guide me demande de placer | project-model/src/main/…/guide/GuideAnalyzer.kt:392 |
| V2-282 | 2 | Les notes à écrire, annoncées en pointillé, ont un trait plein sur la 303 | p2/d5 Jc #51, écran 62 | Je distingue d'un coup d'œil les notes à écrire de celles déjà écrites | ? A/acid/AcidScreen.kt |
| V2-283 | 2 | « Encore : Fin. » ne dit pas quoi faire avec les parties proposées | p2/d5 Jc #110, écrans 110 et 112 | Je lis une phrase entière qui me dit quelle partie il reste à poser | A/tuto/TutoController.kt:1403 |
| V2-284 | 2 | « Il reste l'étape 3 » s'affiche alors qu'il en reste cinq | p2/d5 Jc #96, écrans 96 et 90 | Je lis le vrai nombre d'étapes qui restent, ou « reprendre à l'étape 3 » | A/tuto/TutoPanel.kt:2368 |
| V2-285 | 2 | Rien n'annonce que la liste des chapitres continue, le dernier est caché | p2/d5 Jc #37, écrans 37, 96 et 120 | Je vois un signe que la liste continue, ou les 12 chapitres | A/tuto/TutoPanel.kt:2352 |
| V2-286 | 2 | Au chapitre du mix, les noms des pistes sont cachés au-dessus des curseurs à régler | p2/d5 Jd #19, écran 19 | Je vois le nom de chaque piste avec son curseur en arrivant à l'étape | ? A/mixer/Console.kt |
| V2-287 | 2 | Le bouton « Morceau » demandé pour la courbe est caché | p2/d5 Jd #15 | Je vois le bouton « Morceau » quand l'étape me le demande | ? A/mixer/AutomationCard.kt |
| V2-288 | 2 | La consigne cite « le piano » et « la boucle », qui n'existent pas dans la table de mixage | p2/d5 Jd #24, écran 24 | Je lis dans la consigne les noms des pistes que je vois | ? project-model/src/main/…/tuto |
| V2-289 | 2 | Deux compteurs se suivent : « Étape 2/2 · 1/2 » | p2/d5 Jd #11 | Je lis un seul compteur, ou je sais ce que compte le second | A/tuto/TutoPanel.kt:2538 |
| V2-290 | 2 | En Simple, le menu Kit ne mène pas à la bibliothèque de packs | p2/d5 Je #61, écran 61 ; parent C18-rythme-288 | Je trouve dans le menu Kit un chemin vers les autres packs | A/rhythm/KitAndPadSheets.kt:185 |
| V2-291 | 2 | Le bouton pour remplir est caché sous le volet du tuto | p2/d5 Je #28, écrans 28 et 36 | Je vois le bouton « Tout remplir » quand l'étape me le demande | ? A/tuto/TutoPanel.kt:933 |
| V2-292 | 2 | Une case de plus est demandée en mesure 2 sans que le texte l'explique | p2/d5 Je #21, écran 21 | Je lis dans la consigne tous les coups à poser, dans les deux mesures | ? project-model/src/main/…/tuto/TutoChecks.kt |
| V2-293 | 2 | Le texte dit d'effacer 4 cases après « Tout remplir », mais il n'y a rien à effacer | p2/d5 Je #42, écran 42 | Je touche « Tout remplir » et j'obtiens ce que le texte annonce | ? A/tuto/TutoController.kt |
| V2-294 | 2 | La consigne demande de passer à 2 mesures alors que c'est déjà fait | p2/d5 Je #43, écran 43 | Je ne lis plus « Passe à 2 mesures » quand j'y suis déjà | ? A/tuto/TutoController.kt:917 |
| V2-295 | 2 et 3 | En anglais, les packs ne sont pas dans l'ordre alphabétique | p2/d5 Je #85, écran 85 ; p3/d3 Ff #34, écran 34 | Je lis les packs dans l'ordre alphabétique de ma langue | A/library/LibraryScreen.kt:500 |
| V2-296 | 2 | Un chapitre finit par « Fait » sans le bravo promis | p2/d5 Je #55, écran 55 ; promesse P059 | Je lis un bravo à la fin de chaque chapitre que je termine | A/tuto/TutoPanel.kt:1682 |
| V2-297 | 2 | L'étape s'est faite dans la partie Intro au lieu de la partie du cours | p2/d5 Jf #143, écran 143 | Je suis ramené à la bonne partie avant de faire l'étape | ? A/tuto/TutoController.kt |
| V2-298 | 2 | Le panneau replié garde le message du geste d'avant | p2/d5 Jf #193, écran 193 | Je nomme une partie et je lis le message de ce geste-là | A/tuto/TutoController.kt:691 ; A/tuto/TutoPanel.kt:1619 |
| V2-299 | 2 | La consigne d'une étape décrit déjà une étape suivante | p2/d5 Jf #169, écrans 169 et 172 | Je lis seulement ce que je dois faire à cette étape | ? project-model/src/main/…/tuto |
| V2-300 | 2 | « Touche ici » amène la note à poser sous le panneau du tuto | p2/d5 Jf #181, écran 181 | Je touche « Touche ici » et la note à poser apparaît au-dessus du panneau | A/synth/PianoRoll.kt:1914 |
| V2-301 | 2 | En paysage, aucun pad n'est visible à l'arrivée | p2/d5 Jf #205, écran 204 | Je vois au moins une rangée de pads en paysage | ? A/rhythm/RhythmScreen.kt |
| V2-302 | 3 | Dupliquer une partie voisine d’elle-même la range en « bouts » dans une seule ligne, sans message ni explication | p3/d1 Aa #48, écran 49 | Je duplique une partie : un message dit où est la copie, et le mot « bouts » est expliqué. | A/session/SessionScreen.kt:1105 |
| V2-303 | 3 | « Partie : A » est coloré comme un bouton mais ne réagit pas au toucher | p3/d1 Aa #53, écran 54 | Je touche « Partie : A » : la liste des parties s’ouvre, ou le texte n’a pas la couleur d’un bouton. | A/ui/PartHeader.kt:81 ; A/ui/AppRoot.kt:5367 |
| V2-304 | 3 | En très grands caractères, « + Nouvelle partie » est coupé en deux par la barre du Guide | p3/d1 Aa #43, écrans 44 et 61 (police 200) | En très grands caractères, je fais défiler la page : « + Nouvelle partie » s’affiche en entier au-dessus de la barre du Guide. | ? A/session/SessionScreen.kt |
| V2-305 | 3 | Panneau « Effets » fermé, rien ne montre qu’un effet est en place | p3/d1 Ad #7, écran 8 | Je ferme le panneau « Effets » avec un effet en place : le bouton « Effets » le montre. | ? A/live/LiveScreen.kt |
| V2-306 | 3 | Toucher « Piste par piste » fait sauter la page, le bouton n’est plus sous le doigt | p3/d1 Ae #35, écrans 36 et 62 | Je touche « Piste par piste » : le bouton reste en place et les nouvelles options s’affichent. | ? A/export/ExportOptions.kt |
| V2-307 | 3 | Avec « Piste par piste », la case « Rapport avec le fichier » disparaît sans explication | p3/d1 Ae #59, écrans 52, 60 et 64 | Je choisis « Piste par piste » : la case du rapport reste visible, grisée, avec sa raison. | A/export/ExportOptions.kt:236 |
| V2-308 | 3 | Les pas de la batterie ne disent que « vide », sans leur pad ni leur numéro | p3/d1 Af #48, écrans 48 et 77 | Avec le lecteur d’écran, je touche un pas : il dit son pad, son numéro et son état. | ? A/rhythm/RhythmScreen.kt |
| V2-309 | 3 | En arabe, la couleur du curseur part du mauvais côté et dépasse la poignée | p3/d1 Bb #28, écran 28 et image 23 ; p3/d3 Fd #27, écran 33 (34 %) | En arabe, la partie colorée d’un curseur va du bord droit jusqu’à la poignée. | ? A/synth/SynthScreen.kt ; ui-components/src/main/java/com/pocketstudio/ui/Components.kt:487-494 |
| V2-310 | 3 | L’onglet de la piste choisie sort de l’écran, plus rien ne nomme la piste | p3/d1 Bb #36, écrans 37 et 49 ; p3/d1 Bd #42, écrans 43 et 49 | Je choisis une piste : son onglet reste entier à l’écran. | A/synth/TrackBar.kt:180 ; A/live/LiveFx.kt:172 |
| V2-311 | 3 | Dans l’appli en arabe, les pistes séparées s’appellent « Reste 1 », « Basse », « Voix » | p3/d1 Bb #10, écrans 10, 19 et 21 | Dans une autre langue, les pistes séparées portent des noms dans cette langue. | A/rhythm/RhythmViewModel.kt:13068 ; A/remix/StemBoardRouter.kt:826 |
| V2-312 | 3 | Le bouton dit « → Live » quand l’aide de la page parle de « → المباشر » | p3/d1 Bb #15, écrans 15 et 18 | Le bouton et l’aide de la même page emploient le même mot. | A/remix/RemixScreen.kt:933 |
| V2-313 | 3 | Dans le panneau des effets, rien ne dit que mes gestes s’enregistrent | p3/d1 Bc #45, écrans 46 et 61 | J’enregistre et j’ouvre les effets d’une piste : un voyant d’enregistrement reste visible. | ? A/mixer/EffectsBox.kt |
| V2-314 | 3 | Le message « Écoute tout le morceau… » cache des boutons et reste après que j’ai suivi son conseil | p3/d1 Bc #89, écrans 90 et 93 ; durée à revoir hors du banc | Je lance tout le morceau comme demandé : le message disparaît. | A/rhythm/RhythmViewModel.kt:6522 |
| V2-315 | 3 | L’icône de courbe « 2 » sous une piste ressemble à un bouton mais n’ouvre rien | p3/d1 Bc #49, écran 50 | Je touche l’icône de courbe d’une piste : ses courbes s’ouvrent. | A/mixer/Console.kt:293 |
| V2-316 | 3 | Les valeurs du panneau de piste du Live perdent leur « % » | p3/d1 Bd #46, écrans 49 et 65 (image) | Les valeurs du panneau s’affichent en entier, « % » compris. | A/live/LiveFx.kt:669 |
| V2-317 | 3 | Le titre « L’effet » est coupé en espagnol | p3/d1 Bd #9, écrans 10 et 43 (image) | En espagnol, le titre du panneau s’affiche en entier. | A/live/LiveFx.kt:106 |
| V2-318 | 3 | La carte promet « d’abord sans, puis avec » mais l’écoute fait « avec, puis sans » | p3/d1 Be #36, écrans 37 et 40 | J’écoute la comparaison d’un effet : l’ordre joué est celui que la carte annonce. | A/guide/GuideListen.kt:297 |
| V2-319 | 3 | Le premier morceau avec le Guide s’ouvre sur l’écran ordinaire, sans un mot du Guide | p3/d1 Be #57, écran 58 | Je choisis de faire mon premier morceau avec le Guide : l’écran suivant dit que le Guide m’accompagne. | A/onboarding/LaunchChoice.kt:414 ; ? A/projects/NewProjectPage.kt |
| V2-320 | 3 | « Le réglage est ici » reste affiché après un changement d’onglet | p3/d1 Be #77, écran 78 | Je change d’onglet : la bulle « Le réglage est ici » disparaît. | A/ui/AppRoot.kt:2820 ; A/guide/GuidePanel.kt:989 |
| V2-321 | 3 | La barre du Guide nomme « La Kick » alors que la carte affichée est une autre | p3/d1 Be #97, écrans 98 et 112 | La barre du Guide nomme la carte affichée, ou dit que c’est la prochaine étape. | A/guide/GuidePanel.kt:132 ; A/guide/GuidePanel.kt:149 |
| V2-322 | 3 | À l’arrêt, le bandeau dit toujours « boucle en cours » | p3/d1 Bf #35, écran 36 | J’arrête la lecture : le bandeau ne dit plus que la boucle est en cours. | A/ui/PlayStrip.kt:352 |
| V2-323 | 3 | « Autre tirage des coups au hasard » ne montre aucun signe que c'est fait. | p3/d2 Cb C/b #33, écrans 33 et 35 | Je touche le bouton du nouveau tirage et je lis ou vois que le tirage a changé. | A/rhythm/RhythmScreen.kt:921-923 |
| V2-324 | 3 | « Tout le temps en ×2 » pose des coups qui montent alors que « Égal » est marqué. | p3/d2 Cb C/b #31, écran 31 | Je touche « Tout le temps en ×2 » et les coups ont la forme marquée comme choisie. | A/rhythm/RhythmScreen.kt:1512 |
| V2-325 | 3 | « 6 sur le temps » est grisé sur certains coups, sans raison. | p3/d2 Cb C/b #19, écran 19 | Je vois à côté du bouton gris pourquoi ce coup ne peut pas l'avoir. | A/rhythm/RhythmScreen.kt:1490-1497 |
| V2-326 | 3 | Une coche verte se voit à côté de presque tous les styles, sans dire qu'elle veut dire « sons téléchargés ». | p3/d2 Cc C/c #10, écrans 10 et 74 | Je lis à l'écran ce que veut dire la coche verte, sans la prendre pour un style choisi. | A/library/WizardScreen.kt:399-402 |
| V2-327 | 3 | La visite dit que le ▶ du haut joue tout le morceau ; il s'appelle « cette partie ». | p3/d2 Cc C/c #55, écran 55 ; p3/d2 Dc D/c #65, écran 65 ; p3/d3 Ec #80, revu écran 84 (voisin V1-125 : le ⋮) ; p3/d4 Hd #56, écran 57 | Je lis dans la visite rapide où sont ▶, ↶ et ↷ sur mon écran, et ce que joue chaque ▶. | A/settings/GuideDialog.kt:53 ; 56 ; A/library/SongGuide.kt:124 ; ? A/settings/GuideDialog.kt |
| V2-328 | 3 | La page dit que l'appareil ne gère pas le MIDI, puis de brancher un clavier. | p3/d2 Cd C/d #13, écrans 17 et 27 | Sur un appareil sans MIDI, je ne lis plus « Branche ton clavier ». | A/midi/MidiScreen.kt:94 ; A/midi/ControllerUi.kt:106 |
| V2-329 | 3 | « Voir et changer les potards » est grisé sans raison à côté. | p3/d2 Cd C/d #27-28, écrans 28 et 29 | Je lis à côté du bouton gris pourquoi il ne s'ouvre pas. | A/midi/ControllerUi.kt:165 ; A/midi/KnobHintUi.kt:271 |
| V2-330 | 3 | Depuis les notes du Synthé, le bouton « Clavier » est hors de l'écran. | p3/d2 Cd C/d #38, écran 39 ; p3/d5 Ib #23, écran 23 | Je passe des notes au clavier sans remonter la page. | ? A/synth/SynthScreen.kt:349 ; 366 ; ? A/synth/SynthScreen.kt:211 |
| V2-331 | 3 | Les touches du piano passent sous la barre du bas. | p3/d2 Cd C/d #6, écrans 7 et 43 | J'ouvre le clavier et je vois les touches entières. | ? A/synth/SynthScreen.kt:393 |
| V2-332 | 3 | Après avoir gardé un son, la page saute plus bas. | p3/d2 Cd C/d #58, écran 59 | Je garde mon son et la page reste là où je réglais. | ? A/synth/SynthScreen.kt:280 ; 414 |
| V2-333 | 3 | La vitesse du balayage calé sur le tempo s'affiche en %, pas en temps. | p3/d2 Ce C/e #39, écran 40 | Je lis la vitesse calée en temps ou en mesures. | A/synth/SynthScreen.kt:145 |
| V2-334 | 3 | Une piste vide se crée sans message et la page reste au milieu. | p3/d2 Ce C/e #54, écran 55 | J'ajoute une piste et je lis qu'elle est créée, avec le haut de sa page sous les yeux. | A/rhythm/RhythmViewModel.kt:1208-1223 ; A/synth/TrackAdd.kt:90 |
| V2-335 | 3 | Le bouton « − » du nombre de pads est gris sans raison. | p3/d2 Da D/a #98, écrans 50, 98 et 107 | Je lis pourquoi je ne peux pas réduire : la dernière rangée n'est pas vide. | ? A/padlive/PadLiveScreen.kt |
| V2-336 | 3 | Les réglages du pad s'ouvrent déjà descendus, le nom du pad est caché. | p3/d2 Da D/a #84, écran 84 | J'ouvre les réglages du pad et je vois d'abord son nom. | ? A/rhythm/RhythmScreen.kt:314 |
| V2-337 | 3 | Les noms des sons proposés sont coupés. | p3/d2 Db D/b #28, écrans 28 et 30 | Je lis en entier le nom de chaque son proposé. | ? A/rhythm/RhythmScreen.kt |
| V2-338 | 3 | Trois phrases envoyées ensemble portent « Bout 1 », « Phrase 3 », « Phrase 6 ». | p3/d2 Dc D/c #29, écrans 29 et 46 | J'envoie trois phrases et leurs noms suivent la même règle. | A/remix/StemBoardRouter.kt:414 ; 444 ; 664 |
| V2-339 | 3 | En passant de « Phrases » à « Mesures », des bouts que je n'ai pas choisis sont cochés. | p3/d2 Dc D/c #36, écrans 36 et 40 | Je change de découpe et rien n'est coché sans que je l'aie choisi. | A/remix/CutModel.kt:321-328 ; A/remix/CutScreen.kt:1043 |
| V2-340 | 3 | La boucle d'un pad joue encore, mais l'écran n'a que des ▶. | p3/d2 Dc D/c #49, écrans 49 à 57 ; parent de T17-69 | Je vois un ■ tant qu'un pad joue. | ? A/remix/CutScreen.kt |
| V2-341 | 3 | En très grande police, un seul réglage du son se voit à la fois. | p3/d2 Dd D/d #60, écrans 61 et 103 | En police 200, je vois au moins deux réglages du son à la fois. | ? A/synth/SynthScreen.kt |
| V2-342 | 3 | « Lisser » change toute la courbe sans le dire. | p3/d2 Dd D/d #24, écran 28 | Je touche « Lisser » et je lis que toute la courbe a été lissée. | A/mixer/AutomationCard.kt:648-653 ; 836 |
| V2-343 | 3 | Sous la courbe, les numéros et le mot « Partie » sont coupés. | p3/d2 Dd D/d #7, écrans 7 et 96 (image) | Je lis en entier les numéros de mesure et le mot « Partie ». | A/mixer/AutomationCard.kt:672 |
| V2-344 | 3 | Glisser sur le potard de l'automation fait défiler la feuille. | p3/d2 Dd D/d #71, écran 71 | Je glisse sur le potard et sa valeur change. | ? A/mixer/AutomationCard.kt:562 |
| V2-345 | 3 | Après un réglage, la piste ne porte plus le nom de mon son. | p3/d2 Dd D/d #106, écrans 105 et 106 | Je change un réglage et je lis encore le nom de mon son, avec un signe « modifié ». | A/synth/TrackBar.kt:74-95 |
| V2-346 | 3 | L'aide « ? » ne dit comment déplacer une partie qu'en plein écran. | p3/d2 De D/e #81, écrans 62, 69, 81 et 87 | Je touche « ? » sur la ligne du temps et je lis comment déplacer une partie. | A/session/TimelineScreen.kt:921 |
| V2-347 | 3 | En 3/4, la grille de l'Acid garde 16 cases. | p3/d2 De D/e #24, écrans 24 et 27 | En 3/4, je vois 12 cases par mesure, ou une ligne qui dit pourquoi 16. | ? A/acid/AcidScreen.kt |
| V2-348 | 3 | « Ce qui joue dans H » suit le morceau alors que j'ai choisi de rester sur ma partie. | p3/d2 De D/e #102, écran 102 | Je reste sur la partie F et tout l'écran parle de F. | A/session/SessionScreen.kt:690 |
| V2-349 | 3 | Les étiquettes du « ? » se chevauchent sur la ligne du temps. | p3/d2 De D/e #62, écran 62 (image seule) | Je touche « ? » et aucune étiquette n'en cache une autre. | ? A/session/TimelineScreen.kt |
| V2-350 | 3 | La tuile « 2 sons favoris » change de place quand le bloc « Nouveaux sons » passe en haut. | p3/d3 Ea #42, écrans 16, 18 et 42 | Je rouvre la bibliothèque : la tuile des favoris est à la même place qu'avant. | ? A/library/LibraryScreen.kt:600 |
| V2-351 | 3 | Dans Rythme, « Changer le son » ne se voit qu'en repliant les pas ou en descendant la page. | p3/d3 Ea #7, revu écran 78 | J'ouvre Rythme : je vois « Changer le son » sans replier ni défiler. | ? A/rhythm/RhythmScreen.kt |
| V2-352 | 3 | Dans « Tous les pads », toucher le nom d'une ligne ne fait rien. | p3/d3 Ea #25, écrans 24 et 25 identiques ; p3/d4 Hc #22, écran 23 | Dans « Tous les pads », je touche le nom d'une ligne : le pad se choisit et sonne. | ? A/rhythm/RhythmScreen.kt:906 ; ? A/rhythm/RhythmScreen.kt |
| V2-353 | 3 | Le « ? » pose des étiquettes sur le mauvais bouton : « Volumes » sur « Partager », « Fichier son ou vidéo » sur « Mix ». | p3/d3 Eb #40, revu écran 43 (voisins T12-75, T17-80) | Je touche « ? » : chaque étiquette est à côté du bouton qu'elle nomme. | ? A/learn/Spotlight.kt:279-430 |
| V2-354 | 3 | « Fichier son » est caché sous la barre du Guide. | p3/d3 Eb #11, écran 11 (voisin V1-063 : autre bulle) | Guide ouvert, je vois « Fichier son » en entier et je peux le toucher. | ? A/guide/GuidePanel.kt:411 ; ? A/audiotracks/AudioTracksScreen.kt:455 |
| V2-355 | 3 | La prise dit « sur tout le morceau » alors que j'ai choisi la partie C et qu'elle part mesure 9. | p3/d3 Eb #17, écran 17 | Je choisis « C · Refrain » pour ma prise : l'écran dit qu'elle part de là. | ? A/audiotracks/AudioTracksScreen.kt |
| V2-356 | 3 | Le conseil « Mets des écouteurs » arrive après le départ du décompte. | p3/d3 Ec #59, écran 59 | Je lis « Mets des écouteurs » avant que le décompte parte. | A/audiotracks/AudioTracksScreen.kt:249-254 |
| V2-357 | 3 | « Tu as 4 mesures pour jouer ta mélodie… » couvre les boutons des pistes pendant toute la prise. | p3/d3 Ec #29, écran 30 | Pendant ma prise, le bandeau ne cache aucun bouton de piste, ou s'en va seul. | A/ui/AppRoot.kt:5615 |
| V2-358 | 3 | Pendant une prise, ↶ n'a pas de nom et n'enlève qu'un coup à la fois. | p3/d3 Ec #20, revu écran 95 | Pendant une prise, je lis sous ↶ ce qu'il enlève : le dernier coup. | ? |
| V2-359 | 3 | Deux boutons « Accords » : éteint dans Notes, encore allumé au-dessus du clavier. | p3/d3 Ed #110, écran 116 | J'éteins « Accords » : il est éteint partout, ou les deux boutons portent deux noms. | A/synth/SynthScreen.kt:766 ; A/synth/PianoRoll.kt:620 |
| V2-360 | 3 | Le retour dans « Renommer la piste » perd le nom tapé. | p3/d3 Ee #45, écrans 45 à 47 (voisin T17-47 : autres fenêtres) ; p3/d3 Fd #32, écran 32 | Je tape un nom de piste puis fais retour : le nom est gardé, ou encore là quand je rouvre. | A/synth/TrackBar.kt:304-317 ; A/ui/AppSpaces.kt:888-905 |
| V2-361 | 3 | Appli en anglais, l'accueil dit « Mon projet 1 » en français. | p3/d3 Ee #88, revu écran 90 | Appli en anglais, l'accueil montre le nom du projet en anglais. | ? A/projects/ProjectsViewModel.kt:508-509 |
| V2-362 | 3 | La carte « Le son » dit « Pluck bass » alors que la piste porte un autre nom de son. | p3/d3 Ee #69, écran 69 | La carte « Le son » et la piste disent le même nom. | ? A/synth/SynthScreen.kt |
| V2-363 | 3 | Dans « Gros pads », toucher un pad vide ne fait rien et ne dit rien. | p3/d3 Ef #46, écrans 46 et 47 identiques | Dans « Gros pads », je touche un pad vide : un choix de son s'ouvre, ou un mot explique. | ? A/padlive/PadLiveScreen.kt:1313 |
| V2-364 | 3 | « Régler les pads » s'ouvre au milieu, sans le nom du pad réglé. | p3/d3 Fb #40, écrans 40 et 41 | Je touche « Régler les pads » : le panneau s'ouvre en haut et nomme le pad. | A/session/LivePadsCard.kt:177 |
| V2-365 | 3 | En mode Simple, rien ne dit que les couches d'un son existent en Pro. | p3/d3 Fc #20, écran 20 (voisin V1-093) | En Simple, le menu d'une piste me dit où trouver les couches. | ? A/synth/TrackBar.kt:242 |
| V2-366 | 3 | « Joue dans 22 parties sur 22 » compte aussi les parties où la piste n'a aucune note. | p3/d3 Fc #50, écran 50, revu écran 77 | La fiche de la piste compte seulement les parties où je l'entends. | A/guide/TrackSheet.kt:451 et 511 |
| V2-367 | 3 | Copier une chaîne d'effets vers une piste ne montre aucun message. | p3/d3 Fc #80, revu écran 109 | Je copie la chaîne vers une piste : je lis « Chaîne copiée » sur l'écran où je suis. | A/rhythm/RhythmViewModel.kt:1482-1489 (message écrit ; pas vu : ? caché derrière la fiche) |
| V2-368 | 3 | « Garder ce son dans mes favoris » ne dit rien et renomme la piste « Mon son 1 ». | p3/d3 Fc #46, écrans 46, 48 et 50 ; p3/d4 Gf #38, écrans 39, 41, 74 | Je touche « Garder ce son dans mes favoris » : un message le confirme et dit son nom. | A/guide/TrackSheet.kt:381 ; A/rhythm/RhythmViewModel.kt:1493 ; ? A/guide/TrackSheet.kt |
| V2-369 | 3 | « Écouter seul » pousse les boutons : « Enlever » prend la place de « Changer le son ». | p3/d3 Fc #33, écran 33 | Je touche « Écouter seul » sur une couche : les autres boutons ne bougent pas. | ? A/guide/TrackSheet.kt |
| V2-370 | 3 | La pastille « Va sur l'écran à montrer » couvre la barre du bas. | p3/d3 Fe #30, écran 30 | La pastille de capture ne couvre aucun bouton de la barre du bas. | A/report/BugReportSheet.kt:307-333 |
| V2-371 | 3 | En gros texte, « 132 BPM » est rogné. | p3/d3 Fe #4, écran 4 | En gros texte, je lis le tempo en entier. | ? A/ui/TopBar.kt |
| V2-372 | 3 | La liste des packs se déplace sous le doigt à la fin d'un téléchargement. | p3/d3 Ff #37, écran 37 | Un téléchargement finit : les packs de la liste ne bougent pas. | ? A/library/LibraryScreen.kt:500 |
| V2-373 | 3 | Un pad en boucle passé en « Coup » se tait mais reste allumé jusqu’au prochain toucher. | p3/d4 Gd (rejeu) #55-57, revu écran 72 | Je passe en « Coup » un pad qui tourne : dès qu’il se tait, il s’éteint. | A/rhythm/RhythmViewModel.kt:1088 ; ? A/padlive/PadModes.kt:67 |
| V2-374 | 3 | L’aide « Pages et packs » annonce un ▾ sur le bouton du style, qui n’en a pas. | p3/d4 Gd (rejeu) #26, écran 26 | Je lis l’aide des Pads live : le signe qu’elle décrit est celui du bouton. | A/help/ScreenHelp.kt:25-26 |
| V2-375 | 3 | Une piste neuve s’ouvre au milieu de sa page, sur les sons ; « Clavier / Notes » est hors de l’écran. | p3/d4 Ga #71, écran 72 ; fichier non cherché plus loin | J’ajoute une piste : sa page s’ouvre en haut. | ? A/ui/AppRoot.kt |
| V2-376 | 3 | Raccourcir la boucle de 2 à 1 mesure cache des notes sans le dire. | p3/d4 Ga #53, écrans 54 et 55 ; rien n’est perdu | Je raccourcis la boucle : un mot dit que des notes sont cachées et reviennent avec « + ». | ? A/synth/PianoRoll.kt |
| V2-377 | 3 | En revenant dans la partie A, 4 notes sont déjà choisies, sans que je les aie choisies là. | p3/d4 Ga #56, écran 57 ; « Effacer » les enlèverait, ↶ les rend | Je change de partie : aucune note n’est choisie d’avance. | ? A/synth/PianoRoll.kt:457 |
| V2-378 | 3 | « Effacer », désactivé, est dessiné en clair comme un bouton actif. | p3/d4 Ga #91, écrans 39 et 92 | Rien n’est choisi : « Effacer » est gris comme ses voisins. | ? A/synth/PianoRoll.kt |
| V2-379 | 3 | L’ambiance dit remplacer « les effets que tu as réglés » alors qu’ils viennent du morceau tout prêt. | p3/d4 Gc #34, écrans 35 et 72 | Je n’ai réglé aucun effet : la question ne dit pas que je l’ai fait. | A/mixer/QuickFx.kt:110-119 |
| V2-380 | 3 | Après « Remplacer », la page saute et l’ambiance choisie sort de l’écran. | p3/d4 Gc #56, écrans 57 et 73 | Je touche « Remplacer » : l’ambiance choisie reste à l’écran. | ? A/mixer/QuickFx.kt |
| V2-381 | 3 | Un réglage retouché, plus rien ne dit quelle ambiance j’ai posée. | p3/d4 Gc #59, écran 61 | Je retouche une ambiance : son nom reste, marqué « retouché ». | ? A/mixer/QuickFx.kt |
| V2-382 | 3 | Deux touchers sur « Saleté » la mettent à 0 au lieu de la valeur de l’ambiance, sans explication. | p3/d4 Gc #58, écran 59 | Je touche deux fois un curseur : il revient à la valeur de l’ambiance, ou l’aide dit qu’il revient à 0. | ? A/mixer/QuickFx.kt |
| V2-383 | 3 | En grande police, « Sombre » et « Brillant » sont coupés au bord du carré. | p3/d4 Gc #74, images 75 et 79 | En grande police, je lis en entier les quatre bords du carré. | ? A/mixer/QuickFx.kt |
| V2-384 | 3 | « Sauter » une vérification l’affiche « C’est vérifié ». | p3/d4 Ge #56, écrans 56 et 57 ; la carte a pu changer sous le doigt (temps du banc) | Je touche « Sauter » : l’étape est dite sautée, jamais faite. | ? A/guide/GuidePanel.kt |
| V2-385 | 3 | L’étape du Guide change toute seule quand je descends à la carte ou allonge une partie. | p3/d4 Ge #52 et #71, écrans 53 et 72 | Je descends à la carte : l’étape reste la même. | ? A/guide/GuidePanel.kt |
| V2-386 | 3 | Le Guide dit « ✓ fait » pour les volumes et, dessous, « Pas à leur place ». | p3/d4 Ge #64, écran 65 | L’étape des volumes est dite faite : aucune piste n’est « pas à sa place » dessous. | project-model/src/main/…/guide/GuideAnalyzer.kt:458 |
| V2-387 | 3 | En Simple, la carte du Guide emploie « Master », « LUFS », « faders », « mono » sans les expliquer. | p3/d4 Ge #49, écran 50 | En Simple, chaque mot technique de la carte est expliqué ou remplacé. | ? project-model/src/main/…/guide/GuideAnalyzer.kt |
| V2-388 | 3 | La liste dit « Refrain », sa fiche « Refrain 2 ». | p3/d4 Ge #75, écran 76 ; proche de V1-004 | J’ouvre une carte : la fiche porte le même nom. | ? A/session/SessionScreen.kt |
| V2-389 | 3 | Venu de l’Accueil, « retour » mène à la page « Plus » du morceau. | p3/d4 Ge #109, écran 110 | J’ouvre une page depuis l’Accueil : retour me ramène à l’Accueil. | ? A/ui/AppRoot.kt |
| V2-390 | 3 | « Ta touche à toi » se valide sans rien faire et parle de « fill » sans l’expliquer. | p3/d4 Ge #45, écran 46 ; « C’est fait » touché exprès sans rien faire | L’étape « Ta touche à toi » me dit quoi faire et explique « fill ». | ? project-model/src/main/…/guide/GuideAnalyzer.kt |
| V2-391 | 3 | « Chaque choix fait ici se note ici » : l’historique de la fiche reste vide. | p3/d4 Gf #37, écrans 38 et 104 ; ↶ marche quand même | Je change un son ou une partie dans la fiche : le choix apparaît dans son historique. | ? A/guide/TrackSheet.kt |
| V2-392 | 3 | Après « ■ Arrêter » dans la fiche, le morceau reprend en boucle sur une seule partie sans le dire. | p3/d4 Gf #19-20, écran 41 | J’arrête l’écoute de la fiche : le morceau reprend comme avant, ou la fiche dit ce qui joue. | ? A/guide/TrackSheet.kt |
| V2-393 | 3 | « → 45 de plus » ressemble à un bouton mais ne fait rien. | p3/d4 Gf #22 (texte), la rangée se glisse #23 | Je touche « → 45 de plus » : les parties suivantes arrivent. | A/guide/TrackSheet.kt:283 |
| V2-394 | 3 | Retirer un favori fait quitter « Favoris » pour « Basses ». | p3/d4 Gf #93, écran 94 | Je retire un favori : je reste dans « Favoris ». | ? A/synth/ |
| V2-395 | 3 | Après un essai vidé puis quitté, « Renommer » s’ouvre vide. | p3/d4 Gf #88, écrans 86 et 89 | Je rouvre « Renommer » : le nom actuel est dans le champ. | ? A/synth/ |
| V2-396 | 3 | La fiche et la pastille de la piste donnent deux noms au même son. | p3/d4 Gf #98, écrans 97 et 99 ; proche de C18-rythme-154 | Le son de ma piste porte le même nom partout. | ? A/guide/TrackSheet.kt |
| V2-397 | 3 | Couché, deux boutons « Boucle » sur le même écran font deux choses différentes. | p3/d4 Ha #96, écrans 97 et 98 | Chaque bouton « Boucle » a un nom qui dit ce qu’il boucle. | ? A/session/TimelineScreen.kt |
| V2-398 | 3 | « Note de base » est rangée sous les réglages d’une case alors qu’elle déplace toute la ligne. | p3/d4 Hb #33, écrans 34 et 37 | Je trouve « Note de base » près du titre de la ligne. | A/acid/AcidScreen.kt:423 |
| V2-399 | 3 | « Nouveau motif : il remplace l’ancien » ne dit pas que les cases protégées sont restées. | p3/d4 Hb #30, écrans 31 et 53 | Je génère un motif : le message dit que mes cases 🔒 n’ont pas bougé. | A/rhythm/RhythmViewModel.kt:10473 |
| V2-400 | 3 | La barre de force des notes ne montre pas sa valeur. | p3/d4 Hc #61, écran 62 | Je règle la force d’une note : je lis sa valeur. | ? A/synth/PianoRoll.kt |
| V2-401 | 3 | Pendant une boucle de partie, le temps affiché dépasse la fin : « 0:55 / 0:04 ». | p3/d4 Hd #68, écrans 69 et 70 | La partie tourne en boucle : le temps affiché reste dans la durée. | ? A/session/TimelineScreen.kt |
| V2-402 | 3 | Le chronomètre passe de 1 à 2 sans dire ce qu’il règle. | p3/d4 Hd #27, écran 28 | Je touche le chronomètre : un mot dit ce que le chiffre règle. | ? A/rhythm/RhythmScreen.kt |
| V2-403 | 3 | La fiche dit que l’Acid 303 joue dans 34 parties sur 34, « Ce qui joue » la montre absente de trois. | p3/d4 He #117, écrans 100, 102, 118 | La fiche et « Ce qui joue » donnent le même compte. | A/guide/TrackSheet.kt:511 ; ? A/mixer/WhatPlays.kt:381 |
| V2-404 | 3 | La fiche conseille une acide qui bouge, puis dit « Aucune courbe ne la fait bouger » sans dire comment faire. | p3/d4 He #118, écran 119 | La fiche dit qu’aucune courbe ne bouge : elle propose le geste pour en ajouter une. | A/guide/TrackSheet.kt:360 |
| V2-405 | 3 | Dans l’assistant, le bouton d’écoute de la ligne sort de l’écran quand on règle son son. | p3/d4 He #61, écran 63 | Je règle le son de la ligne : l’écoute reste à portée. | A/library/WizardScreen.kt:497 ; 727 |
| V2-406 | 3 | L’assistant annonce « une petite visite » qui ne vient pas. | p3/d4 He #72, écran 74 | L’assistant annonce une visite : elle s’ouvre. | A/library/WizardScreen.kt:870 |
| V2-407 | 3 | « ↓ La carte » ne montre la carte du Guide qu’au deuxième toucher. | p3/d4 He #111, écran 112 ; proche de V1-066, autre bouton | Je touche « ↓ La carte » : la carte est à l’écran du premier coup. | ? A/guide/GuidePanel.kt |
| V2-408 | 3 | Le morceau créé a une « Intro » de plus avant la fin que le plan du résumé. | p3/d4 Hf écrans 60 et 78 | Le plan de mon morceau est celui du résumé. | ? project-model/src/main/…/StarterWizard.kt ; ? A/library/WizardScreen.kt |
| V2-409 | 3 | Le morceau créé contient « Sub » et « Doublure », jamais annoncées. | p3/d4 Hf #76, écrans 77 et 88 | Le résumé nomme toutes les pistes du morceau. | project-model/src/main/…/StarterWizard.kt:1531 |
| V2-410 | 3 | « Mettre la note hors gamme dans la gamme » change une note sans dire laquelle | p3/d5 Ib #74, écran 74 | Je mets une note dans la gamme : un message me dit laquelle et où elle est allée. | A/synth/PianoRoll.kt:1824 |
| V2-411 | 3 | Avec une partie ou des mesures choisies, le bouton dit encore « Créer le fichier du morceau » | p3/d5 Ic #75, écrans 39, 75, 81 | Je choisis les mesures 36 à 42 : le bouton dit qu'il crée le fichier de ces mesures. | A/mixer/MixerScreen.kt:1071 |
| V2-412 | 3 | À l'export, les parties s'appellent « Partie 1 », « Partie 2 », sans leur nom, une touche par partie | p3/d5 Ic #38, écrans 39 et 51 ; p3/d5 Ic #46, écrans 46 et 55 | Je choisis une partie à exporter dans une liste qui donne son nom (Intro, Refrain). | A/export/ExportOptions.kt:175 ; A/mixer/MixerScreen.kt:916 |
| V2-413 | 3 | Choisir une mesure sur 176 au curseur est imprécis, sans bouton + ni − | p3/d5 Ic #34, écran 37 | Je règle la mesure de fin au + et au −, une mesure à la fois. | A/export/ExportOptions.kt:185 |
| V2-414 | 3 | « L'écoute n'a pas pu démarrer. » ne dit pas pourquoi | p3/d5 Ic #58, écran 59 ; l'échec même peut venir du banc, seul le message sans raison est retenu | Je lance l'écoute d'un fichier : elle joue, ou l'écran me dit la raison. | A/export/MyExports.kt:221 |
| V2-415 | 3 | « Dans un nouveau morceau » : je lance la lecture, silence, et l'explication est plus bas | p3/d5 Id #72, écran 73 | J'ouvre la chanson dans un nouveau morceau : je l'entends, ou un mot visible dit que tout est coupé. | A/remix/RemixFromHome.kt:137 ; A/remix/RemixFromHome.kt:77 |
| V2-416 | 3 | « Faire un morceau avec cette chanson » garde « Reste » coupé de mon écoute d'avant, sans le dire | p3/d5 Id #43, écran 43 | Je fais un morceau avec la chanson : toutes les parties sonnent, ou l'écran dit laquelle est coupée. | A/remix/RemixScreen.kt:175 |
| V2-417 | 3 | Sous la Sortie, « Bien » s'affiche pareil à −1 et à +5, sans chiffre | p3/d5 Ie #25, écrans 25 et 48 | Je bouge la Sortie : je lis sa valeur comme sous les autres pistes. | A/mixer/SimpleMix.kt:163 ; A/mixer/SimpleMix.kt:550 |
| V2-418 | 3 | Rien ne dit que deux appuis remettent une piste à Normal | p3/d5 Ie #29, écrans 26, 29 et 53 | J'ouvre le « ? » du Mix : il dit qu'un double appui remet une piste à Normal. | A/mixer/SimpleMix.kt:234 |
| V2-419 | 3 | Une mélodie presque muette, et le Mix dit « Aucun conseil pour l'instant » | p3/d5 Ie #30, écrans 31 et 56 ; niveaux mesurés par le banc, à vérifier | Je baisse une piste à −50 : le conseil me dit qu'on ne l'entend presque plus. | A/mixer/SimpleMix.kt:570 |
| V2-420 | 3 | En plein écran, toucher une partie pendant la lecture ne dit pas qu'elle viendra après | p3/d5 If #41, écrans 41 et 43 | Je touche une partie en plein écran pendant la lecture : un mot dit qu'elle jouera ensuite. | A/session/TimelineScreen.kt:1251 |
| V2-421 | 3 | Je touche la mesure 21 et la lecture part du début de la partie | p3/d5 If #40, écran 40 ; comportement voulu par le code, dit seulement au lecteur d'écran | Je touche une mesure : la lecture part de là, ou un mot dit qu'elle part du début de la partie. | A/session/TimelineScreen.kt:1251 ; A/session/TimelineScreen.kt:1280 |
| V2-422 | 3 | En arabe, la carte d'une partie ouverte en plein écran est alignée à gauche | p3/d5 If #30, écrans 11, 30 et 51 | En arabe, j'ouvre une partie en plein écran : les titres sont à droite, comme ailleurs. | ? A/session/TimelineScreen.kt:761 ; A/session/PartSheet.kt:328 |
| V2-423 | 3 | « Y aller » amène un curseur coupé, sans son cercle | p3/d5 Jb #124, écran 125 | Je touche « Y aller » : le curseur entouré est visible en entier. | ? A/ui/AppRoot.kt:2513 ; ? A/mixer/SimpleMix.kt:272 |
| V2-424 | 3 | « Bravo, c'est réussi ! » est coupé dans la pastille repliée | p3/d5 Jb #26, écrans 27 et 30 | Le panneau est replié et l'étape réussie : je lis « Bravo » en entier. | A/tuto/TutoPanel.kt:1656 |
| V2-425 | 3 | Le bouton dit « Avec le tuto Simple », le tuto s'appelle « Facile » | p3/d5 Jb #170, écrans 171, 177 et 179 | Je touche le bouton du tuto : le niveau porte le même nom sur le bouton et dans le tuto. | A/ui/ModeChoice.kt:171 ; A/tuto/TutoPanel.kt:2428 |
| V2-426 | 3 | Une autre note est choisie : la barre de force que je glisse ne bouge pas, sans un mot | p3/d5 Jb #47, écran 48 | Je glisse la force d'une note non choisie : elle change, ou un mot me dit pourquoi non. | A/synth/PianoRoll.kt:889 |
| V2-427 | 3 | La liste des chapitres s'ouvre sur le chapitre 1, pas sur le mien | p3/d5 Jc #94, écrans 94 et 154 | J'ouvre « Chapitres » : mon chapitre est à l'écran. | A/tuto/TutoPanel.kt:2351 |
| V2-428 | 3 | Le bouton « Club » dit −7,5 avant le choix et −8 après ; la consigne dit −8 | p3/d5 Jc #150, écrans 150, 152 et 156 | Je lis le même chiffre pour « Club » dans la consigne et sur le bouton, avant et après. | A/mixer/MasterLoudness.kt:191 ; A/mixer/MasterLoudness.kt:277 |
| V2-429 | 3 | Après une durée tapée, « + » ajoute 8 mesures au lieu d'une, sans le dire | p3/d5 Jc #74, écrans 74 et 75 | Je touche « + » sur une partie : je lis combien de mesures il ajoute. | ? A/session/PartSheet.kt:197 ; ? A/session/SessionScreen.kt:946 |
| V2-430 | 3 | « Je le fais » veut dire tantôt l'appli, tantôt moi | p3/d5 Jc #33, écrans 33 et 83 ; ambigu aussi en français | Je lis le bouton : je sais que c'est à moi de faire le geste. | A/tuto/TutoPanel.kt:1598 |
| V2-431 | 3 | « Étape suivante » mène à un chapitre déjà fait au lieu du premier à faire | p3/d5 Jd #64, écran 64 ; parent de V1-022 | Je finis un chapitre repris : « Suivant » mène au premier chapitre pas encore fait. | A/tuto/TutoController.kt:467 ; A/tuto/TutoController.kt:415 |
| V2-432 | 3 | La consigne dit « Kick studio », le pad s'appelle « Kick » après le kit téléchargé | p3/d5 Jd #19, écrans 19 et 22 | Je télécharge le kit proposé : la consigne cite le nom que porte le pad. | project-model/src/main/resources/tutos/acid_techno.json:58 |
| V2-433 | 3 | « Écoute l'Intro » lance ma boucle entière et coche l'étape aussitôt | p3/d5 Jd #123, écran 124 | Je touche « Écouter » à l'étape de l'Intro : j'entends une intro, et l'étape se coche après. | ? A/ui/AppRoot.kt:3081 ; ? A/tuto/TutoController.kt:1116 |
| V2-434 | 3 | L'accueil annonce l'étape 5/11 alors que j'en suis à 8/11 | p3/d5 Jd #167, écrans 163, 167 et 200 ; bouton de l'accueil jamais touché | Je reviens à l'accueil : « Continuer le tuto » annonce l'étape où j'en suis. | A/tuto/TutoResume.kt:44 |
| V2-435 | 3 | Après « Réduire », le texte reste au milieu, son début caché | p3/d5 Jd #22, écran 22 | Je touche « Réduire » : le texte revient à son début. | A/tuto/TutoPanel.kt:1090 ; A/tuto/TutoPanel.kt:1341 |
| V2-436 | 3 | L'avis « Rien n'a changé » reste posé sur les onglets et prend mes touchers | p3/d5 Je #112 à #118, écrans 112 à 119 ; le « Compris » sans réponse est le banc | Un avis est affiché : je touche l'onglet « Rythme » et il s'ouvre. | ? A/ui/AppRoot.kt:6121 |
| V2-437 | 3 | « Pas dans l'ordre : le morceau commence par Intro » s'affiche sous « Bravo », l'Intro étant la première | p3/d5 Je #115, écrans 108, 116 et 133 | Mon Intro est en premier et le chapitre fini : aucun reproche d'ordre ne s'affiche. | A/tuto/TutoController.kt:1342 ; A/tuto/TutoController.kt:1404 ; project-model/src/main/…/tuto/TutoChecks.kt:1423 |
| V2-438 | 3 | Un chapitre déjà fait ne montre plus sa consigne | p3/d5 Je #34, écrans 35 et 39 ; parent de T12-12 | Je rouvre un chapitre fini : je peux relire sa consigne. | A/tuto/TutoPanel.kt:1551 ; A/tuto/TutoController.kt:158 |
| V2-439 | 3 | Le haut-parleur barré ne dit pas s'il coupe la piste ici ou partout | p3/d5 Je #125, écrans 126 et 127 | Je touche le haut-parleur d'une piste : un mot dit si elle est coupée ici ou dans tout le morceau. | ? A/session/TimelineScreen.kt:1138 |
| V2-440 | 3 | Le tuto annonce un Break sans batterie, celui qu'il fait créer garde charley et percussion | p3/d5 Jf #129, écrans 114 et 129 | La description du Break et la partie créée disent la même chose. | project-model/src/main/resources/tutos/dubstep.json:336 ; project-model/src/main/resources/tutos/dubstep.json:400 |

## 6. Défauts déjà connus, retrouvés

Jamais comptés comme neufs. « Réparation annoncée » : une branche le dit réparé, mais ce tri ne l'a pas prouvé. « Test rouge seulement » : la branche contient le test, pas la correction. « Aucune branche trouvée » : cherché dans les rapports de réparation et dans le rapport de la vague 1.

| Numéro | Gravité vue | Défaut | Preuve | Branche qui le répare | État |
|---|---|---|---|---|---|
| T12-40 | gêne | « Acid 303 » est dans le Mix alors que la piste n'existe pas | p2/d1 Af #11 ; p2/d1 Bc #78 ; p2/d3 Ea #48 ; p2/d4 Hd #37 ; p3/d1 Ab #47 ; p3/d3 Ee #32 ; p3/d3 Fd #65 ; p3/d4 Gc #67 ; p3/d4 Hc #75 ; p3/d5 Ib #84 ; p3/d5 Jf #158 | eq/rep-approot | réparation annoncée |
| C18-rythme-109 | gêne | Annuler une partie copiée dit « les accords » | p2/d1 Bc #62 ; p2/d2 Db #109 ; p2/d3 Fd #31 ; p2/d5 Ia ; p2/d5 Id ; p3/d1 Bf #49 ; p3/d4 Gb #85 ; p3/d5 Jb #82 | · | aucune branche trouvée |
| V1-029 | gêne | « Aller aux pads » ouvre « Briques » | p2/d1 Ad #29 ; p2/d1 Bf #55 ; p2/d3 Ee #48 ; p2/d3 Fa #18 ; p2/d5 Ia ; p2/d5 Ic ; p3/d2 Cf #70 | · | aucune branche trouvée |
| V1-066 | gêne | « Plus bas » fait descendre la page, pas la carte | p2/d2 De #92 ; p3/d1 Ac #53 ; p3/d1 Ba #37 ; p3/d1 Be #11 ; p3/d3 Eb #78 ; p3/d3 Ec #51 ; p3/d4 Ge #101 | · | aucune branche trouvée |
| T17-57 | gêne | Le message couvre la tuile que je viens de poser. | p2/d3 Ee #107 ; p2/d3 Fc #54 ; p2/d4 Hb #69 ; p3/d2 Da #69 ; p3/d4 Gd (rejeu) #61 | eq/rep-rouges-t17-annuler | test rouge seulement |
| V1-006 | gêne | Le message « Favori supprimé » couvre les touches jusqu'à « Compris » | p2/d2 Cb #59 ; p2/d3 Fd #42 ; p3/d2 Ce #55 ; p3/d3 Ed #63 ; p3/d4 Ga #71 | eq/c18t-43 | réparation annoncée |
| T17-73 | gêne | En Simple, « Régler le son de la piste » ne mène à aucun réglage. | p2/d3 Fd #103 ; p2/d5 If ; p3/d3 Ee #61 ; p3/d5 Ib #94 | eq/rep-synthe | réparation annoncée |
| V1-171 | gêne | La flèche au bout de la barre des pistes ressemble à un bouton et ne fait rien. | p2/d1 Bc #50 ; p2/d3 Fd #32 ; p2/d4 Gb #83 ; p3/d2 Ca #64 | eq/c18t-04 | réparation annoncée |
| C18-langues-01 | gêne | Téléphone couché, les noms des onglets sont illisibles | p2/d2 Dd #10 ; p3/d3 Ed #6 ; p3/d4 Ha #64 | eq/c18t-44 | réparation annoncée |
| C18-rythme-56 | gêne | « Tous les pads » garde les noms d'usine | p2/d1 Be #67 ; p2/d3 Fa #82 ; p3/d2 Db #19 | eq/c18t-64 | réparation annoncée |
| T12-02 | gêne | Annuler l'export ferme toute la feuille sans un mot | p2/d2 Db #77 ; p2/d5 Jb ; p2/d5 Jd | eq/rep-rvm | réparation annoncée |
| T16-04 | gêne | La consigne reste sur « Accords » une fois ce curseur baissé | p2/d5 Jd #21 ; p3/d5 Jb #126 ; p3/d5 Jc #141 | · | aucune branche trouvée |
| T17-83 | gêne | Le volume annoncé n'est pas celui du fichier club | p2/d1 Ab #106 ; p2/d4 Ga #102 ; p3/d2 Df #48 | eq/rep-t17-partage | réparation annoncée |
| V1-020 | gêne | La confirmation « Retirer la partie du morceau » s'ouvre sous le bord de l'écran. | p2/d3 Eb #36 ; p3/d4 Gb #89 ; p3/d5 If #31 | eq/c18t-25 | réparation annoncée |
| V1-025 | gêne | La visite promet la force à l'appui long sur une note, le menu ne l'a pas. | p3/d2 Cb #48 ; p3/d4 Hc #57 ; p3/d4 Hd #48 | eq/c18t-48 | réparation annoncée |
| V1-032 | gêne | À l'arrêt, aucun message : la prise est plus bas, hors de l'écran. | p2/d3 Ec #15 ; p3/d3 Eb #25 ; p3/d3 Ec #62 | eq/c18t-02 | réparation annoncée |
| V1-211 | détail | L'onglet « Mon morceau » touche le bord gauche. | p2/d3 Fd #80 ; p2/d4 Ha #5 ; p3/d1 Ac #11 | eq/c18t-44 | réparation annoncée |
| V1-242 | gêne | « Au hasard » ne dit pas quel son est sorti et la liste change de famille | p2/d2 Cb #10 ; p3/d1 Ab #19 ; p3/d3 Ed #71 | · | aucune branche trouvée |
| C18-langues-03 | gêne | « Coup » coupé. | p2/d4 Hb #1 ; p3/d2 Da #2 | eq/c18t-31 | réparation annoncée |
| C18-langues-20 | détail | Les noms sont coupés dans « Tous les pads ». | p3/d2 Db #19 ; p3/d4 Hc #19 | eq/c18t-36 | réparation annoncée |
| C18-morceau-08 | gêne | « Fondu de sortie » est refusé en accusant 16 courbes qui n'existent pas. | p2/d3 Eb #51 ; p2/d3 Eb #47 | eq/c18t-25 | réparation annoncée |
| C18-rythme-255 | détail | « 808 modernes » en français dans la recherche. | p2/d4 Ga #72 ; p3/d3 Ff #30 | · | aucune branche trouvée |
| C18-rythme-371 | gêne | Après « Écouter seul », la partie reste en boucle | p2/d1 Aa #12 ; p3/d3 Eb #75 | · | aucune branche trouvée |
| C18-rythme-416 | gêne | « Changer le son » d'une mélodie s'ouvre sur les basses | p2/d2 Ce #79 ; p3/d2 Ce #44 | · | aucune branche trouvée |
| CMA-101 | détail | En grands caractères, les noms de colonnes du Live restent minuscules. | p2/d3 Ef #39 ; p2/d3 Ef #22 | eq/rep-mots | réparation annoncée |
| T17-52 | détail | Dans « Ma voix », on me dit « touche la grille » alors qu'il n'y a pas de grille. | p2/d4 Gc #13 ; p3/d3 Eb #30 | eq/rep-t17-petits | bloquée, dit la branche |
| V1-005 | gêne | « Toujours dans la gamme » : le clavier joue et garde un ré# hors gamme. | p3/d3 Ec #96 ; p3/d4 Ga #85 | eq/c18t-48 | réparation annoncée |
| V1-013 | gêne | « Coller » allonge la partie de 4 à 10 mesures sans un mot. | p3/d3 Fc #68 ; p3/d4 Ga #35 | eq/c18t-18 | réparation annoncée |
| V1-019 | gêne | Un pad vide du Pad Live ne propose ni micro ni fichier. | p3/d2 Da #15 ; p3/d3 Ef #37 | eq/c18t-43 | réparation annoncée |
| V1-062 | gêne | « Gros pads » ne montre pas la prise en cours | p2/d1 Ac #19 ; p3/d1 Ad #28 | eq/c18t-50 | réparation annoncée |
| V1-065 | gêne | Guide présent, l’onglet Partager n’est qu’une bande en haut | p3/d1 Ac #67 ; p3/d1 Ac #59 | eq/c18t-27 | réparation annoncée |
| V1-080 | gêne | Mon son au micro tourne en boucle au lieu de jouer une fois. | p3/d2 Da #55 ; p3/d3 Ef #31 | · | aucune branche trouvée |
| V1-097 | détail | « Garder » ferme la prise sans dire où elle est | p2/d2 Cc #29 ; p2/d3 Ga #53 | · | aucune branche trouvée |
| V1-138 | détail | Annuler une suppression de piste dit « la structure du morceau » | p3/d1 Ab #26 ; p3/d3 Ee #102 | · | aucune branche trouvée |
| V1-144 | détail | « FX » sur un pad qui a 0 effet | p2/d1 Ae #101 ; p3/d2 Db #46 | eq/c18t-36 | réparation annoncée |
| V1-191 | gêne | « Ma mélodie » créée sans le dire au lieu de la piste choisie. | p3/d3 Ed #81 ; p3/d3 Ee #7 | · | aucune branche trouvée |
| V1-199 | gêne | « Montre-moi » montre la valeur puis la retire sans dire que c'est à moi | p3/d5 Jd #59 ; p3/d5 Jf #11 | eq/c18t-53 | réparation annoncée |
| V1-204 | détail | « 46 bouts rangés » à côté de « Tes bouts · 39 ». | p2/d3 Fe #9 ; p3/d2 Cf #13 | eq/c18t-39 | réparation annoncée |
| V1-221 | détail | « + C · Refrain » se glisse avant la fin, sans message. | p2/d3 Eb #30 ; p3/d1 Ac #33 | · | aucune branche trouvée |
| C18-langues-07 | détail | « Tout couper » est coupé pendant une prise | p2/d1 Ad #30 | eq/c18t-36 | réparation annoncée |
| C18-live-111 | détail | « Remettre » ne change rien sur le pavé d’une piste | p3/d1 Bd #64 | eq/c18t-17 | réparation annoncée |
| C18-live-119 | gêne | Quitter Pad Live laisse la prise tourner | p2/d1 Ba #46 | eq/c18t-57a | réparation annoncée |
| C18-live-133 | gêne | Changer le son d'un pad efface son mode, son groupe et son volume. | p2/d3 Fc #30 | eq/c18t-21 | réparation annoncée |
| C18-live-37 | détail | Le retour ferme le menu et quitte aussi le Live. | p3/d2 De #90 | eq/c18t-38 | réparation annoncée |
| C18-live-41 | détail | La copie se ferme sur une case refusée | p2/d1 Ba #22 | eq/c18t-38 | réparation annoncée |
| C18-live-95 | gêne | « mesure 1/4 » pour une prise de trois. | p2/d4 Hb #48 | eq/c18t-20 | réparation annoncée |
| C18-parcours-08 | détail | Deux cartes de morceau ont le même nom et les mêmes chiffres. | p3/d2 Df #27 | · | noté par le lot c18t-ailleurs, pas réparé |
| C18-parcours-12 | détail | Retour depuis « J’apprends » ouvre l’éditeur, pas l’accueil | p3/d1 Bb #49 | eq/c18t-07 | réparation annoncée |
| C18-remix-178 | gêne | « Fin ici » prend la ligne de lecture, pas l'endroit touché. | p3/d2 Dc #18 | eq/c18t-39 | réparation annoncée |
| C18-remix-179 | détail | Des bouts de batterie jamais demandés sont mêlés aux miens. | p3/d2 Dc #37 | eq/c18t-39 | réparation annoncée |
| C18-remix-42 | détail | « Ta prise : 7 notes » puis 6 dans la grille. | p3/d3 Ec #44 | · | aucune branche trouvée |
| C18-remix-60 | gêne | Il faut deux « Retour » pour quitter la découpe | p2/d1 Bf #42 | · | aucune branche trouvée |
| C18-remix-79 | gêne | Le bouton « Découper une chanson » de « Mes bouts » vide ne fait rien | p3/d5 Id #87 | eq/c18t-14 | réparation annoncée |
| C18-remix-81 | gêne | « Boucle » fait tourner un autre bout que celui entendu. | p2/d3 Fe #16 | eq/c18t-39 | réparation annoncée |
| C18-remix-97 | grave | « Juste la voix, sur mon beat » joue la voix sans le beat. | p3/d4 Gb #81 | eq/c18t-11 | réparation annoncée |
| C18-rythme-05 | détail | Les claps d'un pack s'affichent dans le désordre : 7, 8, 1, 6… | p3/d3 Ff #72 | · | aucune branche trouvée |
| C18-rythme-110 | détail | Le message nomme une piste « inst:0 » | p3/d5 If #21 | · | aucune branche trouvée |
| C18-rythme-117 | gêne | ▶ sur une piste sans note dans cette partie joue du silence, sans un mot | p3/d5 Ie #12 | eq/c18t-62 | réparation annoncée |
| C18-rythme-128 | gêne | Un son favori dont on tourne « Coupure » ne se garde plus. | p3/d4 Gf #54 | · | aucune branche trouvée |
| C18-rythme-154 | détail | Un son gardé fait d’un son tout prêt ne se renomme pas. | p3/d4 Gf #43 | · | aucune branche trouvée |
| C18-rythme-182 | gêne | Instruments « bientôt disponible ». | p2/d4 He #19 | eq/c18t-76a | réparation annoncée |
| C18-rythme-183 | détail | Tous les sons du même nom sont cochés à la fois. | p3/d2 Db #30 | · | aucune branche trouvée |
| C18-rythme-187 | grave | Le volume général reste à −∞ dB pendant la montée, loin du début du morceau. | p2/d3 Eb #21 | · | aucune branche trouvée |
| C18-rythme-244 | détail | Le son garde son nom français dans une autre langue | p2/d1 Be #16 | eq/c18t-73 | réparation annoncée |
| C18-rythme-288 | détail | « Kit ▾ » envoie vers « Sons », absent en Simple. | p3/d4 Hd #4 | eq/c18t-65 | réparation annoncée |
| C18-rythme-301 | détail | En anglais, des pads s'appellent « Caisse » et « Charley ». | p2/d3 Fa #61 | eq/c18t-66 | réparation annoncée |
| C18-rythme-36 | détail | « Vider » fait passer la courbe du morceau à la boucle. | p3/d2 Dd #46 | · | aucune branche trouvée |
| C18-rythme-390 | gêne | Choisir une ambiance enlève l'écho sans demander | p2/d5 Jb | eq/c18t-60 | réparation annoncée |
| C18-rythme-393 | gêne | « Boucler » fait dire que le morceau a changé et retire « Partager ». | p2/d3 Ed #66 | · | aucune branche trouvée |
| C18-rythme-61 | gêne | « 4 mesures » annoncées, 8 écrites | p2/d1 Bd #66 | · | aucune branche trouvée |
| C18-rythme-62 | gêne | Une mélodie de 4 mesures en 3/4 affiche une boucle de 11. | p3/d2 De #31 | eq/c18t-73 | réparation annoncée |
| T12-15 | détail | Le bouton « Copier » ne porte pas le nom cité par la consigne | p3/d5 Jf #89 | eq/rep-tuto-5 | réparation annoncée |
| T16-07 | gêne | La grille à dessiner est sous le panneau du tuto | p2/d5 Jd | · | aucune branche trouvée |
| T17-115 | détail | La visite place « Partager » en haut sur tablette, il est en bas. | p3/d2 Ca #114 | eq/rep-barres | réparation annoncée |
| T17-120 | détail | « Charley » en français dans la liste portugaise. | p3/d4 Hc #47 | eq/rep-t17-mots | réparation annoncée, en partie |
| T17-122 | détail | « Nouveau son » ne donne pas le nom de la liste. | p3/d4 Gc #13 | eq/rep-t17-mots | réparation annoncée |
| T17-24 | détail | Les touches descendent pendant la prise. | p2/d3 Fd #52 | eq/c18t-92 | réparation annoncée |
| T17-25 | gêne | « Arrêter et garder » saute de place. | p2/d4 Gd #12 | eq/rep-approot | réparation annoncée |
| T17-33 | gêne | « Notes » montre des réglages, la grille est plus bas. | p3/d2 Cc #44 | eq/rep-synthe | réparation annoncée |
| T17-37 | gêne | La partie visible d’une carte coupée en bas de l’accueil ne répond pas. | p3/d4 Ha #3 | eq/rep-accueil | dite « déjà faite », mais revue par ce siège sur le code joué |
| T17-38 | gêne | Toucher un bloc coupe la piste dans la partie. | p3/d4 Gb #36 | eq/rep-rouges-t17-annuler | test rouge seulement |
| T17-39 | détail | « Effacer » enlève toutes les notes d'un coup, sans question. | p3/d2 Cc #47 | eq/rep-t17-annuler | réparation annoncée |
| T17-55 | gêne | Une prise de pad est prise pour une perf | p2/d1 Ac #15 | eq/rep-t17-padlive | réparation annoncée |
| T17-94 | gêne | Une prise allonge chaque refrain et tout le morceau sans chiffre. | p2/d3 Fb #112 | eq/rep-t17-prises | réparation annoncée |
| TUTOB-51 | détail | « Mettre les durées conseillées » ne dit pas lesquelles | p3/d5 Je #90 | eq/rep-tuto-2 | réparation annoncée |
| V1-002 | grave | « Retour » pendant la création de la vidéo ne dit rien | p2/d1 Ab #90 | eq/rep-v1-graves | réparation annoncée |
| V1-004 | gêne | Le ⋮ de « B » ouvre la fiche de « G · Groove 2 ». | p3/d3 Fe #9 | eq/c18t-45 | réparation annoncée |
| V1-012 | gêne | La chanson importée ne suit pas le changement de tempo. | p3/d4 Gb #51 | · | renvoyé au lot 28B |
| V1-014 | gêne | Toucher la mesure 1 ne change pas « Coller mes. 4 ». | p3/d4 Ga #81 | eq/c18t-18 | réparation annoncée |
| V1-017 | détail | Le message « Mélodie écrite » reste et couvre la bulle du guide. | p3/d2 De #24 | eq/c18t-43 | réparation annoncée |
| V1-022 | gêne | Le chapitre se rouvre à l'étape 1 déjà faite | p2/d5 Jf | · | aucune branche trouvée |
| V1-035 | gêne | Des bouts rangés d'office dans un atelier jamais présenté | p2/d5 Ic | eq/c18t-14 | en partie : le reste est bloqué |
| V1-036 | gêne | Le retour après « Voir » ne ramène pas à la découpe. | p3/d2 Dc #39 | eq/c18t-33 | réparation annoncée |
| V1-044 | gêne | La bulle « ↓ de plus » couvre une case à cocher. | p2/d3 Fa #9 | eq/c18t-46 | réparation annoncée |
| V1-045 | gêne | « Mettre la chaîne pro » ne dit pas que c'est fait | p2/d2 Cf #31 | eq/c18t-16 | réparation annoncée |
| V1-058 | gêne | L'énergie d'un passage change aussi les autres | p2/d2 Dc #69 | eq/c18t-25 | réparation annoncée |
| V1-071 | gêne | Tourner « Coupure » fait quitter « Favoris » et descendre les boutons | p2/d2 Cb #33 | · | aucune branche trouvée |
| V1-075 | gêne | Les pads changent de taille quand le message part. | p2/d4 Hb #30 | eq/c18t-50 | réparation annoncée |
| V1-081 | gêne | Le panneau Clavier s'ouvre seul et couvre le son. | p3/d3 Ed #30 | eq/c18t-04 | réparation annoncée |
| V1-086 | gêne | « Extraire la voix d'une chanson » rouvre le morceau déjà ouvert | p2/d5 Ic | · | aucune branche trouvée |
| V1-093 | gêne | « Où ça joue » ne propose que la partie affichée. | p2/d4 Gc #19 | eq/c18t-43 | réparation annoncée |
| V1-104 | détail | Retour ferme tout le choix de son au lieu de remonter aux familles | p3/d1 Ba #70 | · | doute noté par c18t-doutes |
| V1-106 | gêne | Jersey Club est rangé dans Hip-Hop, sans recherche | p2/d2 Db #5 | eq/c18t-32 | réparation annoncée |
| V1-107 | détail | La chanson est refusée à cause d'un morceau à la corbeille, sans le dire | p3/d5 Id #101 | · | aucune branche trouvée |
| V1-108 | gêne | Partie retirée sans message. | p3/d3 Fe #55 | · | aucune branche trouvée |
| V1-111 | détail | La hauteur des pistes et le zoom reviennent au départ. | p3/d2 De #75 | · | aucune branche trouvée |
| V1-112 | gêne | Le bandeau conseille ■, « ■ Tout » termine la prise et réécrit le morceau. | p3/d3 Fa #45 | · | aucune branche trouvée |
| V1-114 | détail | « Y aller » ne montre que « Ajouter : », il faut glisser | p3/d5 Je #70 | eq/c18t-53 | réparation annoncée |
| V1-117 | gêne | La consigne parle du shaker, la grille est celle du Charley | p3/d5 Ja #110 | eq/c18t-29 | réparation annoncée |
| V1-119 | gêne | « Y aller » entoure « Génère-moi un pattern », pas les cases | p2/d5 Jc | eq/c18t-29 | réparation annoncée |
| V1-121 | gêne | Pas d'outil pour remettre la prise en rythme. | p2/d4 Gd #49 | · | aucune branche trouvée |
| V1-122 | gêne | La sortie générale est à onze défilements des faders | p2/d2 Cf #8 | eq/c18t-16 | réparation annoncée |
| V1-123 | détail | L'aide nomme mal le bouton du .zip | p2/d1 Bb #59 | eq/c18t-27 | réparation annoncée |
| V1-124 | détail | L'étiquette du mode et du groupe est coupée sur les pads. | p2/d3 Fc #56 | eq/c18t-50 | réparation annoncée |
| V1-130 | détail | Sous « Bravo », le message du saut d'avant reste | p3/d5 Jd #186 | eq/c18t-53 | réparation annoncée |
| V1-133 | gêne | Accords écrits sans message. | p3/d3 Ed #23 | · | aucune branche trouvée |
| V1-139 | détail | Le bouton « Annuler » du téléchargement s'efface et le doigt tombe sur autre chose | p3/d5 Ia #17 | eq/c18t-32 | réparation annoncée |
| V1-145 | gêne | La barre de sélection pousse la grille vers le bas | p2/d5 If | eq/c18t-18 | réparation annoncée |
| V1-150 | détail | Nom du pad en anglais dans un message coréen. | p3/d3 Ea #21 | eq/c18t-57a, eq/c18t-66 | réparation annoncée |
| V1-154 | détail | « Copier → 2 » ne dit rien quand la mesure est vide | p2/d5 Jc | · | aucune branche trouvée |
| V1-168 | gêne | Favori retiré sans message ni annulation ; ↶ défait un accord. | p3/d3 Ff #103 | · | aucune branche trouvée |
| V1-176 | gêne | La carte « Gamme et accords » est loin sous la grille et rien n'y mène | p3/d5 Ib #69 | eq/c18t-04 | réparation annoncée |
| V1-177 | détail | L'interrupteur éteint dit pourtant « Le morceau garde son nom » | p2/d5 Jd #42 | eq/c18t-27 | réparation annoncée |
| V1-178 | détail | Aide « vers le haut », bouton « grave ↔ aigu ». | p3/d3 Fa #18 | eq/c18t-50 | réparation annoncée |
| V1-188 | gêne | La liste saute après chaque partie ajoutée | p3/d5 Je #73 | · | aucune branche trouvée |
| V1-190 | détail | La durée sous le nom du pad est rognée. | p3/d2 Da #49 | eq/c18t-50 | dite « déjà faite », mais revue par ce siège sur le code joué |
| V1-205 | détail | La longueur ne s'écrit pas au clavier | p2/d2 Dc #13 | eq/c18t-55 | réparation annoncée |
| V1-215 | détail | Deux touches sur « Place du pad » ne ramènent pas au centre. | p3/d2 Db #38 | eq/c18t-16 | réparation annoncée |
| V1-216 | détail | Choisir un volume pousse la rangée hors de l'écran | p2/d2 Cf #74 | eq/c18t-27 | réparation annoncée |
| V1-222 | détail | « Jouer à partir de » ne distingue pas les refrains | p2/d2 Db #66 | eq/c18t-27 | réparation annoncée |
| V1-233 | gêne | La bulle « ↓ autres » couvre « Tout choisir ». | p2/d3 Fe #22 | eq/c18t-46 | réparation annoncée |
| V1-237 | détail | « Rétablir » ne dit rien | p3/d1 Ab #33 | · | noté par le lot c18t-ailleurs, pas réparé |
| V1-241 | détail | La liste d'une couche s'ouvre sans marquer le son en place. | p3/d3 Fc #38 | · | aucune branche trouvée |
| V1-246 | gêne | Un texte cite « Structure » en mode Simple. | p2/d4 Gd #84 | eq/c18t-92 | réparation annoncée |
| V1-252 | détail | Un petit bout choisi s'annonce « 0:00 au total ». | p2/d3 Fe #27 | · | aucune branche trouvée |
| V1-256 | gêne | Le chapitre finit en laissant une fausse note | p2/d5 Ja #81 | eq/c18t-53 | réparation annoncée |
| V1-257 | détail | La consigne redemande un bouton déjà touché | p3/d5 Jf #87 | eq/c18t-53 | réparation annoncée |
| V1-259 | gêne | Le compteur demande « Fin », aucun bouton ne porte ce nom | p3/d5 Jb #103 | eq/c18t-53 | réparation annoncée |

## 7. Fonctions

| | Fonctions touchées | Notes qui comptent | Bonnes | À améliorer | Cassées | Pas jugées |
|---|---|---|---|---|---|---|
| Vague 2 seule | 521 | 689 | 73 | 71 | 0 | 377 |
| Vagues 1 et 2 | 594 | 1035 | 122 | 126 | 0 | 346 |

Une fonction est jugée à partir de deux notes. Verdicts de `verdicts.py`, sans les sièges coupés puis rejoués : sinon ils compteraient deux fois. 598 fonctions sont jouables par un siège ; 4 n'ont encore été touchées par personne. Les listes qui suivent portent sur les vagues 1 et 2 ensemble (p1 = vague 1).

### Cassées

Aucune.

### À améliorer (126)

Poids : A essentielle, B courante, C rare. « Ce que dit la note la plus basse » est la phrase du testeur.

| Fonction | Poids | À améliorer | Sièges et preuves | Ce que dit la note la plus basse |
|---|---|---|---|---|
| ACC-021 Se faire créer un morceau par l'assistant (porte) | A | marche | p1/d5 If #1, p1/d2 Ca #33, p1/d1 Af #29, p2/d2 De #17, p3/d5 Ia #37, p3/d2 Cc #12, p3/d4 He #14 | le morceau est créé et joue, mais au premier lancement le bouton direct est hors du pouce ; il a fallu passer par Plus, Mes projets et l'accueil |
| ACC-052 Annuler le dernier geste (défaire) | A | façon | p1/d1 Aa #33, p1/d4 Ga #27, p2/d1 Aa #77, p2/d4 He #39, p3/d1 Ab #26 | tout revient ; mais « Ongedaan: de mix » pour une piste supprimée |
| ACC-074 Changer d'espace par les onglets Pro : Structure, Sons, Mix, Live, Plus | A | façon | p1/d3 Ff #85, p1/d3 Ea #18, p3/d4 Ha #70 | les cinq onglets s'ouvrent (#56, #66, #83, #84, #85), mais en paysage leurs noms ne se voient pas, je devine aux icônes |
| LIV-001 Lancer et arrêter la musique de la page Live | A | marche | p1/d2 Dc #18, #19, #22, p1/d3 Gb #41, p2/d2 Dd #41, p3/d3 Fb #9, p3/d3 Fa #48 | ■ arrête tout, ▶ relance ; mais ▶ allume aussi la basse que j'avais éteinte |
| LIV-031 Tenir un effet sur le morceau : Freinage, Rembobiner, À l'envers, Hachoir, Demi-tempo, Sortie en écho | A | accès | p1/d3 Gb #59, p1/d4 Gf #30, p3/d3 Fa #41, p3/d1 Bd #16 | les six effets sont ensemble sous « Sostenido » et tout revient au lâcher, mais je suis passé par un mauvais panneau et par la roue avant de comprendre ce mot |
| LIV-053 Enregistrer au micro directement sur un pad live | A | accès, façon | p1/d2 Dc #49, #51, #53, p1/d3 Fe #41, p3/d2 Da #54, p3/d3 Ef #37 | la voix est bien sur le pad et rejoue, mais le micro n'est pas dans Pad Live, seulement par appui long dans un autre écran ; l'enregistrement part sans décompte, remplace le son sans prévenir et se met en boucle |
| LIV-073 Remplir les pads avec un pack tout prêt | A | accès, façon | p1/d2 Cc #10, p1/d3 Fe #8, p2/d5 Ib #55, p3/d3 Ef #9 | le pack remplit tout de suite, mais il écrase aussi ma prise sans prévenir (#32, #35) |
| MOR-002 Ajouter une partie déjà créée à la suite du morceau (A, B, C…) | A | accès, façon | p1/d1 Be #21, p1/d1 Ab #26, p2/d3 Eb #30, p2/d1 Ab #49, p3/d1 Ac #33 | le morceau passe de 108 à 116 mesures, mais « Ajouter : » est tout en bas d'une très longue page, et rien ne dit que le refrain s'est rangé avant la Fin |
| MOR-003 Ajouter une nouvelle partie copiée de celle en cours | A | façon | p1/d1 Be #34, p1/d1 Ae #54, p2/d5 Id #12, p2/d1 Bc #59, p3/d1 Aa #45 | vide (#56) et copie (#59) se créent d'un geste, mais la première copie laisse A hors du morceau sans le dire |
| MOR-040 Avancer ou reculer une partie dans le morceau | A | façon, marche | p1/d1 Bc #34, p1/d1 Be #51, p2/d3 Fb #35, p3/d1 Bf #31 | « Naikkan » et « Turunkan » sont dans ⋮ et le refrain est arrivé après le couplet, mais après 17 appuis, à l'aveugle, et il coupe les autres parties en deux au passage |
| MOR-041 Dupliquer une partie dans le morceau | A | façon | p1/d2 Db #42, p1/d1 Ae #69, p2/d5 Id #15, p2/d2 Dc #39, p3/d1 Aa #48 | le bout est bien copié juste après ; depuis la ligne d'un groupe, seul le premier bout l'est (16 → 23 mesures, revu au #81 : 8 → 12) |
| MOR-070 Couper ou remettre une piste dans une partie en touchant son bloc | A | façon, marche | p1/d5 Ib #36, p1/d2 Df #68, p2/d4 Hf #18 | trouvé par accident ; aucun message ; sur un bout de voix, ça coupe toute la chanson |
| MOR-096 Donner une ambiance toute prête à une piste | A | accès | p1/d2 De #33, p1/d3 Ef #105, p2/d2 Da #15, p3/d3 Ed #34, p3/d4 Gc #35 | introuvable en Simple, tout en bas du panneau de piste en Pro ; posée sur trois pistes, mais la question parle d'effets que je n'ai pas réglés |
| MOR-105 Ajouter un effet à une piste (réverbe, écho, disto, hachoir…) | A | accès | p1/d2 Cd #46, p1/d4 Ge #69, #71, p2/d4 Gf #30, p3/d5 Ib #103 | 8 gestes pour trouver la fiche (rien ne la signale en mode simple), puis 3 ; l'effet neuf ne se met pas toujours à la suite comme le texte le dit |
| MOR-126 Régler le volume général du morceau | A | accès | p1/d5 Ic #19, p2/d2 Cf #21, p3/d1 Bc #73 | passe de −1,0 à −2,0 dB et dit « Geen oversturing: alles in orde » ; mais caché sous CURVEN |
| REM-012 Faire un morceau entier à partir d'une chanson séparée | A | façon | p1/d3 Fd #21, p1/d1 Bb (rejeu) #26, p2/d5 Ia #35, p3/d2 Cf #23 | le morceau se fait en une touche, mais il ne joue que la piste écoutée juste avant, sans le dire |
| REM-064 Marquer le début et la fin du bout à la ligne orange | A | façon, marche | p1/d3 Ed #18, p2/d1 Bf #21, p3/d2 Dc #33 | « Début ici » et « Fin ici » marchent à la ligne orange (0:21.00 puis 0:21.24) ; au doigt, un petit glissé ne fait rien (23) et un plus grand fait sauter le début à 0:20.56 (25) ; je n'ai pas déplacé de coupe |
| REM-069 Découper toute seule la piste (Phrases, Attaques, Mesures) ou garder un seul bout | A | façon | p1/d3 Ed #68, p2/d3 Fe #9, p2/d1 Ad #5, #7, #86, p3/d2 Dc #56 | batterie découpée toute seule, et un seul bout de voix gardé (#53-55) ; « Transient'ler » ne me dit rien et le message annonce 46 bouts pour une liste de 39 |
| REM-077 Mettre les bouts choisis sur des pads | A | façon | p1/d2 Dd #31, p1/d1 Ad #71, p2/d5 Ic #16, p2/d3 Fe #30 | les bouts sont bien sur les pads 1, 2 et 3 (écran 78), mais cocher est pénible et les noms ne suivent pas les tuiles |
| REM-112 Créer une vidéo du morceau pour les réseaux | A | accès | p1/d1 Ab #43, p2/d1 Ab #81, p3/d1 Ac #87 | trois vidéos faites, mais bouton sous le bas de la page et appli bloquée si on fait retour pendant la fabrication |
| RYT-058 Faire écrire une ligne 303 par l'appli (« Génère-moi un pattern » en Pro) | A | façon | p1/d3 Fc #5, p2/d1 Bd #34, p3/d4 Hb #30 | cherché d'abord dans « Son », trouvé par « + Piste » ; écrit bien une ligne, mais 80 % n'a donné que 2 notes de plus la première fois et « ↑ » n'est pas expliqué |
| RYT-070 Tourner un bouton du 303 : Coupure, Réso., Env., Déclin, Accent, Accordage, Onde, Satur., Volume | A | façon | p1/d3 Fc #27, p2/d2 Cb #14 | les neuf boutons sont lisibles et tournent, mais le premier tour après un son tout prêt fait sauter la page et perdre le nom du son de départ |
| SYN-019 Passer du clavier aux notes et revenir (Clavier, Notes) | A | façon | p1/d2 Cb #21, p1/d4 Hc #23 (aller), #111 (retour), p2/d5 If #101, p3/d2 Cd #39, p3/d4 Ga #15 | l'aller vers « Notas » marche d'un toucher (#16) ; retour au clavier jamais réussi, bouton hors du pouce gauche en haut de page ; aide non consultée, bouton flottant « Teclado » non essayé |
| SYN-093 Enregistrer sa mélodie au clavier, puis Arrêter | A | façon | p1/d1 Ba #81, p1/d1 Bd #39, p3/d2 Cd #47, p3/d3 Ec #29 | bouton clair mais hors du pouce (atteint à 130 % en Simple) ; 1re prise gâchée par le clavier qui descend, 2e prise : 6 notes jouées, « 6 个音符 » |
| SYN-102 Enregistrer sa voix ou sa guitare, ou une nouvelle prise, puis Arrêter et garder | A | façon | p1/d3 Fa #12, p1/d4 Gb #7, p2/d4 Gd #11, p3/d3 Eb #26 | trois prises faites (10,6 s, 8,2 s, 8,7 s), mais « Registra » est loin sous les textes et « Ferma e tieni » change de place |
| TUT-007 Apprendre à poser son premier kick, case par case | A | façon, marche | p1/d5 Jf #35, p1/d5 Jc #29, p1/d5 Ja #34, p2/d5 Je #10, p2/d5 Ja #25 et #91, p3/d5 Jf #35, p3/d5 Ja #42 | poser le kick est très clair (cases pointillées, « Quedan N casillas ») ; le texte dit « suave » mais l'étape est validée à 100 % de force, sans apprendre les variantes |
| TUT-015 Apprendre à monter toute la batterie en un chapitre (21 styles) | A | marche | p1/d5 Jb #68, p2/d5 Jc #35, p3/d5 Jd #50 | toute la batterie en un seul chapitre, très bien guidée ; « tout le beat en un chapitre » pas trouvé dans les listes vues de 4 styles (Acid techno en entier ; Trap, Lo-fi, Boom bap jusqu'au chapitre 9) ni dans l'aide : cette […] |
| TUT-020 Apprendre à créer la piste de basse et à poser ses notes | A | accès, façon | p1/d5 Je #18, p1/d5 Jd #194, p3/d5 Jb #191 | notes en pointillé très simples ; longueur en tirant le bout (#22) et force (#29) marchent, mais la leçon n'en parle pas et le couloir « Force » est caché ; 808 seulement vue dans la liste (105), pas essayée |
| TUT-045 Se faire montrer le geste par le doigt fantôme (« Montre-moi », « Arrêter ») | A | marche | p1/d5 Jb #27, p1/d5 Jf #43, p3/d5 Jf #40, p3/d5 Jc #114, p3/d5 Jd #24 | le doigt passe sur un titre ou entre deux onglets, sa cible est sous le panneau, je n'ai rien appris ; la main est bien rendue et j'ai refait l'étape seul, avec le texte (#136) |
| TUT-094 Faire son premier morceau pas à pas avec le Guide, ou le reprendre | A | accès, façon, marche | p1/d3 Ee #82, p1/d4 Gc #93, p3/d1 Be #57, p3/d4 Ge #86, #92, #108 | trouvé d'abord dans Plus › Aide, puis tout en bas de l'Accueil ; commencer marche (morceau créé, Guide ouvert), mais « Reprendre » recommence à l'étape 1, deux fois sur deux |
| TUT-097 Appliquer une proposition du Guide | A | façon | p1/d3 Ee #47, p1/d4 Gc #57, p3/d1 Be #25, p3/d4 Ge #46, #53 | message « 已完成 » et 29 → 32 % ; pour les volumes, le premier appui (#58) n'a rien montré, le second (#74) a bougé deux curseurs (−5 et −6) |
| ACC-036 Renommer un morceau depuis la liste | B | accès | p1/d5 Ia #44, p2/d4 He #36 | facile dans la liste (2 gestes, #19 et #20) ; pour le morceau ouvert, 3 gestes (#37 à #39) dont un mauvais écran, l'appui long sur le nom n'est annoncé que dans l'introduction |
| ACC-049 Écouter en boucle la seule partie affichée | B | façon | p1/d3 Ff #33, p3/d4 Ha #14 | このパート fait tourner la partie affichée, le bouton ループ passe de la partie au morceau et retour (é.82, 83) ; mais un second bouton ループ, sur la ligne du temps, fait autre chose sous le même mot |
| ACC-053 Rétablir le geste annulé | B | façon | p1/d1 Aa #40, p2/d1 Aa #84, p3/d1 Ab #32 | tout est remis, mais le mot « Refazer » n'apparaît qu'après une annulation et aucun message ne dit ce qui a été rétabli |
| ACC-069 Ajouter une partie vide depuis la barre du haut | B | façon | p1/d3 Ff #82, p3/d4 Ha #68 | ajouter (#80), renommer (#36 à #38) et supprimer (#82) sont dans le même menu ; mais la suppression ne dit rien et m'emmène sur C au lieu de Break, et le champ du nom libre est écrasé |
| ACC-087 Écouter une piste seule depuis « Mes pistes » | B | façon, marche | p1/d4 Gd #13, p3/d3 Fd #15 | ▶ marche sur Bass, Stabs et Gegenstimme ; celui de Drums est hors de mon pouce, et l'écoute seule d'un tambour reste active sans être signalée |
| ACC-092 Supprimer une piste en Simple | B | accès | p1/d1 Aa #32, p2/d1 Aa #76, p3/d1 Ab #25 | derrière l'icône (curseurs) sans mot, hors du pouce gauche ; atteinte seulement après avoir mis l'interface à 130 % ; ensuite le message « Faixa “Reese moderno” excluída. » avec « Desfazer » est clair |
| LIV-002 Lancer une brique entière (A, B, C…), toutes ses pistes ensemble | B | accès | p2/d2 Dd #30, p3/d3 Fb #14 | la lettre B lance toute la ligne à la mesure suivante |
| LIV-004 Arrêter une seule piste à la mesure | B | accès | p2/d2 Dd #25, p3/d3 Fb #16 | une piste s'arrête bien à la mesure ; « ■ Wszystko » attend le départ choisi et ne coupe donc pas net à 2 ou 4 mesures |
| LIV-007 Choisir quand part ce que je lance (4, 2 ou 1 mesure, ½ mesure, 1 temps) | B | accès | p2/d2 Dd #35, p3/d3 Fb #25 | batterie demandée à la mesure 10 avec 4 mesures, partie à la 13 ; mais il faut toucher en boucle pour voir les choix |
| LIV-052 Mettre un son sur un pad live (Ma bibliothèque ou Sons de l'appli) | B | façon | p1/d3 Fe #14, p3/d3 Ef #18 | écouter et Poser sont clairs, mais changer le son d'un pad « coup » le passe en « boucle » sans le dire (#66, #105) |
| LIV-057 Lancer ou arrêter la musique depuis les pads live | B | marche | p1/d3 Fe #87, p3/d3 Ef #49 | « Hepsini durdur » coupe tout d'un coup ; je n'ai joué que l'arrêt, pas le ▶ du haut (« en partie » = non essayé, pas une panne) |
| LIV-071 Lancer toute une ligne de pads à la mesure, et l'arrêter | B | marche | p1/d2 Cc #5, p2/d5 Ib #7 | le ▶ de la ligne 3 joue ses quatre pads (ligne 4 aussi, #41) ; l'arrêt d'une ligne n'est pas vérifié, la seule ligne avec des boucles est trop haute |
| LIV-074 Reprendre mes pads d'avant après avoir changé de pack | B | façon | p1/d4 Hf #18, #24, #46, p3/d4 Gd (rejeu) #33 | tout revient, mais rien ne dit ce qui a été annulé ; une fois le bandeau parti, « Annulla » est caché dans « Altro » |
| LIV-075 Poser un son sur un pad vide | B | accès | p1/d4 Hf #38, #39, p3/d4 Gd (rejeu) #43 | « + » puis « Usa » suffit, j'ai fait un détour pour chercher ma voix ; le panneau dit « Cambia » sur un pad vide |
| LIV-089 Réécouter ma perf gardée | B | accès, façon | p1/d1 Ac #54, p2/d1 Ac #101, p3/d1 Ad #24 | « Dinle » joue la prise, mais un message la cachait ; barre fermée, je n'ai plus trouvé d'écoute de la prise seule |
| LIV-098 Jouer sur de gros pads en plein écran | B | façon, marche | p1/d1 Ac #18, p2/d1 Ac #5, p3/d1 Ad #16 | les pads à portée sonnent au premier toucher ; d'une main la rangée du haut (les boucles) et ✕ restent hors de portée, et il n'y a ni REC ni signe d'enregistrement |
| MOR-007 Allonger ou raccourcir une partie d'une mesure depuis la liste | B | accès | p1/d2 Db #34, p2/d2 Dc #17 | « − » enlève une mesure en 1 geste ; écrire 4 puis OK marche aussi (#40, #84), mais le nombre affiché ne se touche pas et la case perd le curseur après ✕ |
| MOR-023 Supprimer la partie choisie, ou la vider si elle ne peut pas partir | B | accès, façon | p2/d2 Db #62, p3/d5 If #38 | la partie part (84 à 78 mesures), mais la confirmation est cachée sous le bas de la carte et un second « حذف » annule en silence ; cas « vider si elle ne peut pas partir » pas rencontré |
| MOR-030 Modifier tous les passages d'une même partie à la fois | B | accès, façon, marche | p1/d2 Db #44, p2/d2 Dc #47 | le bouton « 7 個すべて » est hors de mon pouce gauche (#45), jamais essayé donc ; mais l'énergie change déjà plusieurs passages d'un coup sans le dire |
| MOR-045 Créer une partie (copie ou vide) sans quitter le Rythme ou le Clavier | B | façon, marche | p1/d1 Bc #12, p3/d1 Bf #12 | la copie marche tout de suite depuis Ritme ; pas de partie vide dans ce menu, ni dans Ritme ni dans Keyboard (écrans 12 et 56), il faut aller dans Laguku ; la copie n'a pas de nom et l'appli ne dit pas où elle la range |
| MOR-054 Jouer ou arrêter le morceau depuis la ligne du temps | B | façon | p2/d2 Db #103, p3/d5 If #22 | ▶ #103, ■ #104, ↶ #45 et #109, ↷ #46 ; mais ↶ annonce « die Akkorde » pour l'énergie et ↷ ne dit rien |
| MOR-058 Allumer ou éteindre la boucle sur des mesures | B | accès, façon, marche | p2/d2 Db #39, p3/d5 If #27 | s'allume (#29), s'éteint (#49), prend une partie entière à l'appui long (#32) et la fait tourner ; choix libre des mesures au doigt non obtenu (#30, #31, #50, #53) ; « appui long puis glisser » pas jouable au banc, donc pas essayé |
| MOR-068 Jouer le morceau à partir d'une mesure | B | accès, façon, marche | p2/d2 Db #48, p3/d5 If #40 | compris par l'aide (17) ; à l'arrêt, part du début de la partie (18) et non de la mesure touchée (vers 21) ; pendant la lecture, attend la fin de la partie sans message en plein écran |
| MOR-091 Couper une piste dans le Mix simple | B | façon | p2/d1 Af #15, p3/d5 Ie #17 | couper (16) et écouter seul en boucle marchent ; si la piste ne joue pas dans la partie, rien ne le dit (12, 58) |
| MOR-094 Régler le volume de sortie du morceau | B | façon | p2/d1 Af #38, p3/d5 Ie #25 | « Uscita » tout au bout à droite ; le curseur bouge mais aucun chiffre ne s'affiche, seulement « Bene » (le verdict lui-même peut venir du banc) |
| MOR-100 Enlever l'ambiance d'une piste | B | façon | p2/d2 Da #63, p3/d4 Gc #62 | « Sans effet » est à côté des autres et marche ; la question dit « cette ambiance » et la réponse parle de « macros » |
| MOR-101 Transformer le son au doigt sur le pad XY | B | façon, marche | p2/d2 Da #57, p3/d4 Gc #75 | haut-bas réglé sur Mouvement (#73), le pad suit si je pars du point (#75, #79) ; à côté du point, rien ou la page défile (#74, #77, #78) |
| MOR-103 Régler Couleur, Saleté, Mouvement et Espace d'une piste | B | façon | p2/d2 Da #21, p3/d4 Gc #57 | Couleur (#39), Saleté (#57, #59), Espace (#85) au curseur, Mouvement par le pad (#79) ; deux touchers remettent à 0, pas à la valeur de l'ambiance, et ce n'est pas écrit pour les curseurs |
| REM-007 Voir une séparation en cours depuis un autre écran et y revenir | B | façon | p1/d1 Bb (rejeu) #10, p2/d5 Ia #28 | l'accueil montre le nom et le pourcentage (19 %, puis 28 %), puis la carte disparaît sans dire que c'est fini ; je n'ai pas touché la carte |
| REM-015 Supprimer une chanson séparée du téléphone | B | accès, façon, marche | p1/d2 Da #110, p3/d5 Id #101 | les bouts ont été supprimés (#86), mais la chanson séparée est restée : refus car quatre morceaux s'en servent, dont un à la corbeille ; je n'ai pas défait mes morceaux, donc je n'ai pas vu la suppression aboutir |
| REM-021 Ne mettre que la voix de la chanson sur mon beat | B | façon, marche | p1/d4 He #26, p3/d4 Gb #27 | la voix est bien seule (batterie, basse, reste muets, c'est écrit) et joue sur mon beat quand ma structure existe ; sur un simple loop, le réglage d'office fait disparaître le beat (#12, refait #81) |
| REM-022 Faire des briques avec les parties de la chanson | B | façon, marche | p1/d4 He #114, p3/d4 Gb #81 | l'interrupteur est déjà allumé, la brique « मुखड़ा » est créée avec le bon nom, mais elle est notée « खाली » (vide), vu deux fois (écrans 15 et 83) |
| REM-027 Placer la chanson à la main sur le plan du morceau | B | accès | p1/d4 He #34, p3/d4 Gb #43 | cherché d'abord sur la frise (rien) ; le petit plan du panneau Remix se glisse bien (mesure 3), et « + » avance d'une mesure (#44, #45) |
| REM-060 Découper une chanson séparée sans la mettre dans le morceau | B | façon | p1/d2 Da #32, p3/d5 Id #14 | « Phrases » fait 6 morceaux d'un coup, gardés sans entrer dans le morceau ; mais ils sont mal visibles et difficiles à cocher |
| REM-062 Écouter la piste depuis la ligne orange | B | façon | p1/d3 Ed #31, p3/d2 Dc #17 | ▶ joue la voix seule et part de la ligne orange que j'ai posée d'un toucher ; mais une fois, ce toucher a aussi coché le bout |
| REM-101 Choisir le nom du fichier, et renommer aussi le morceau | B | façon, marche | p2/d2 Df #20, p3/d2 Df #9 | fichier et morceau renommés la première fois ; sur le morceau importé, seul le fichier change de nom, sans interrupteur visible |
| REM-113 Choisir la partie du morceau et la longueur de la vidéo | B | façon | p1/d1 Ab #41, p2/d1 Ab #88, p3/d1 Ac #93 | partie et longueur suivies par le titre et l'aperçu ; deux « मुखड़ा » impossibles à distinguer, sélection hors de vue après annulation |
| REM-118 Choisir ce qui sort : le morceau entier ou la partie en boucle, et sa longueur | B | accès, façon, marche | p2/d3 Ed #54, p3/d5 Ic #88 | morceau entier (#29) et boucle de 8 mesures (#55) sortent bien ; sélection de mesures : le début choisi semble ignoré, le fichier a la durée comptée depuis la mesure 1 (trois exports), et le bouton dit toujours « morceau entier » |
| REM-120 Terminer le fichier par un fondu | B | façon, marche | p2/d3 Ed #97, p3/d5 Ic #15 | fondu long choisi et fichier créé (résultat non écoutable ici) ; « Silence de fin 2 s » sans aucun effet sur la durée ni la taille ; fondu de début et « Couper les silences » pas essayés |
| REM-126 Partager le ou les fichiers qui viennent d'être créés | B | façon | p2/d3 Ed #40, p3/d5 Ic #31 | les deux fichiers partent vers Drive (#40, #56) ; mais allumer ou éteindre Boucler fait disparaître le bouton |
| RYT-006 Voir et écrire les 16 pads ensemble (touche ou glisser sur une ligne) | B | façon | p2/d2 Cc #9, p3/d4 Hc #20 | les 16 pads s'affichent et la caisse claire s'y écrit ; cases petites, un nom coupé, toucher un nom ne fait rien |
| RYT-007 Choisir la longueur du rythme : 1 mesure, 2, 3 ou 4 | B | accès, façon | p1/d2 Cf #17, p3/d4 Hd #29 | « Panjang » est caché sous la grille ; la mesure 2 est une copie de la 1 sans que rien le dise |
| RYT-010 Remplir la ligne du pad : tout, 1/2 ou 1/4 | B | façon | p2/d2 Cc #37, p3/d4 Hc #36 | tudo, 1/2 et 1/4 remplissent bien, mais aussi les mesures qu'on ne voit pas, sans prévenir |
| RYT-021 Choisir la force d'un coup : Fort, Moyen, Doux | B | façon | p1/d2 Cf #8, p3/d4 Hd #11 | Kuat/Sedang/Lembut est clair, mais tout naît « Kuat » : pour un accent il faut baisser tous les autres |
| RYT-031 Régler le volume du pad | B | accès, façon, marche | p1/d1 Bf #38, p3/d2 Db #40 | volume (#23, #76) et place (#24, #77) sont clairs ; le retour au milieu ne marche que sur la poignée, pas sur « Pan do pad », et rien ne l'annonce |
| RYT-034 Couper ou remettre un pad | B | accès | p1/d2 Cf #56, p3/d4 Hd #38 | solo en boucle (#56), couper (#58) et remettre (#67) marchent ; c'est loin, en bas, dans « Pengaturan pad », et un pad coupé est à peine grisé |
| RYT-036 Prendre un des sons proposés pour le pad, ou son son d'origine | B | façon | p1/d1 Bf #85, p3/d2 Db #87 | les sons proposés et « Som original » marchent, y compris après un son à moi, mais le panneau se ferme à chaque essai et ne coche pas toujours le son en place |
| RYT-064 Choisir la note d'une case (touches et octave plus bas ou plus haut) | B | façon | p2/d1 Bd #13, p3/d4 Hb #5 | le petit clavier règle la note du premier coup, mais toucher une case pour la choisir monte déjà sa note d'un demi-ton, même protégée (#14, #15, #19) |
| RYT-083 Parcourir les dossiers : intégrés, style du morceau, packs, bruitages… | B | accès, façon, marche | p1/d5 Ie #64, p3/d3 Ff #70 | intégrés, autres sons du kit et Máquinas s'ouvrent ; aucun dossier du style synthwave vu ; « Festa » vu mais pas ouvert |
| RYT-084 Mettre un son en favori ou l'en retirer (☆) | B | façon, marche | p1/d5 Ie #98, p3/d3 Ff #64 | étoile mise, ôtée, remise (46, 102, 103) et les deux finalistes retrouvés ; aucune annulation proposée après avoir ôté l'étoile ; dossier 최근 vu (89), pas ouvert |
| RYT-087 Ouvrir la bibliothèque sans passer par un pad | B | accès, façon | p1/d2 Ce #16, #20, p3/d3 Ea #34 | Plus mène aux deux, mais sans son gardé « Ma bibliothèque » et « Bibliothèque de sons » montrent la même chose |
| RYT-090 Retrouver, écouter et poser un son gardé | B | accès, façon, marche | p1/d2 Ce #46, #48, #49, #52, p3/d3 Ea #52 | retrouvé et posé, mais il faut deviner l'onglet de famille, et le toucher pour l'écouter n'a jamais rien montré (peut-être le banc) |
| SYN-013 Vider les notes de la piste dans la partie affichée | B | accès, façon, marche | p2/d2 Ce #14, #50, #51, p3/d3 Ee #20, #23, #26 | vider la piste dans la partie et ramener avec « Batal » marchent ; effacer toutes les notes de la partie : pas trouvé, même après l'aide (note facile baissée pour ce morceau) |
| SYN-023 Choisir la taille du clavier : 2 octaves, 1 octave, ou les seules notes de la gamme | B | accès, façon, marche | p1/d1 Bd #17, p2/d3 Fd #23 | « Gamme » donne 8 touches numérotées, très clair ; mais « Majeure » change la gamme du morceau sans le dire ; « 1 octave » et une autre tonique vues, pas essayées |
| SYN-059 Copier, dupliquer ou supprimer une note par son menu | B | façon | p1/d2 Cb #47, p2/d5 If #106 | appui long, menu clair ; dupliquer, copier et supprimer (#53) marchent, mais coller allonge la boucle hors de ma vue (#50) |
| SYN-060 Régler la force de chaque note dans le couloir du bas | B | accès, façon | p1/d2 Cb #57, p2/d5 If #49 | la barre baisse et la note pâlit, mais aucune valeur écrite, et le couloir est tout en bas |
| SYN-069 Allonger ou raccourcir la boucle de la piste, de 1 à 16 mesures | B | façon | p1/d4 Hc #35-37 (4 à 1), #52-53 (1 à 8), p3/d4 Ga #24 | menu 1/2/4/8/16 clair, « − » et « + » aussi ; raccourcir cache des notes sans le dire, et la vue reste sur les mesures 1 à 4 après « 8 ölçü » |
| SYN-070 Choisir la longueur des notes qu'on écrit (1/16 à 1/2) | B | façon | p1/d4 Hc #40 (Nuta 1/4), #42 (Siatka […], p3/d4 Ga #20 | les notes prennent la longueur choisie ; il faut glisser une rangée coupée au bord, et « Siatka » est tout au bout |
| SYN-072 Choisir des notes une à une ou avec un cadre, puis les glisser ensemble | B | accès, façon, marche | p1/d4 Hc #28 (toutes), #48 (mesure), […], p3/d4 Ga #42 | tout marche sauf le cadre : 4 essais, la page défile ou rien (#73, #74, #75, #101) |
| SYN-075 Copier les notes choisies et les coller à une mesure, une autre partie ou une autre piste | B | accès, façon, marche | p1/d4 Hc #54 (dupliquer), #56 et #59 […], p3/d4 Ga #82 | dupliquer (#29), coller à la suite (#32-34), dans une autre partie (#52) et sur une autre piste (#82) marchent ; mais je n'ai pas trouvé comment choisir la mesure où coller |
| SYN-077 Monter ou descendre les notes choisies d'un demi-ton ou d'une octave | B | accès, façon | p1/d4 Ge #24, #28, #31, p3/d5 Ib #54 | ½ ton, octave, ◀ un pas et Supprimer marchent ; cadre raté d'abord, et les notes montées d'une octave sortent de la vue ; ▼ et ▶ pas essayés |
| SYN-084 Verrouiller la gamme pour ne plus écrire de fausse note | B | accès, façon | p1/d4 Ge #53, #54, #58, p3/d5 Ib #75 | carte cachée loin sous la grille, l'aide consultée ne m'y a pas mené ; la note Ré♭4 devient Do4 mais rien ne le dit ; verrou allumé, son effet au jeu pas essayé |
| SYN-086 Créer les accords, la ligne de basse ou l'arpège d'une progression choisie | B | accès, façon | p1/d2 De #18, p3/d3 Ed #23 | les accords sont écrits (12 notes, écran 97), mais loin en bas de Notas et sans aucun message |
| SYN-136 Tirer au hasard un nouveau son pour sa piste | B | façon | p1/d2 De #70, p3/d3 Ed #71 | « Aleatório » change le son mais ne dit pas lequel est sorti |
| SYN-137 Garder le son de sa piste dans ses favoris, avec un nom | B | accès, façon, marche | p1/d5 Id #20, p3/d4 Gf #92 | garder (#38, #76), renommer (#92) et retirer (#93) marchent, mais Renombrar n'apparaît que sous un son gardé en cours, découvert par hasard, et jamais pour « Mi sonido 1 » |
| TUT-013 Apprendre à poser les charleys | B | accès, façon, marche | p1/d5 Jc #57, p2/d5 Jf #94 (charleys), #119 […] | percussions, toms et charley ouvert se posent bien ; l'étape 4 nomme le mauvais pad et exige 32 adoucissements un par un, je l'ai sautée ; le décalage existe (+15 ms, écran 158) mais aucune étape jouée ne le demande |
| TUT-027 Apprendre à faire de ses pistes une première partie et à la nommer | B | façon | p2/d5 Jc #85, p3/d5 Je #46 | je n'ai jugé que nommer (« Nap time ») et vérifier avec « this part » ; le chapitre 8 était déjà fait à mon arrivée, donc faire et fixer la partie n'a pas été joué, et sa consigne n'est plus affichée |
| TUT-031 Apprendre à construire ses parties : intro, montée, drop, break, fin | B | façon, marche | p3/d5 Jc #13, p3/d5 Je #68 | les parties se créent d'un toucher avec un résumé (sauf le Drop) ; à la main, l'énergie 4 marche mais « 1 · pads » est refusée, avec une raison fausse ou sans raison |
| TUT-033 Apprendre à ranger ses parties dans l'ordre et à régler leur durée | B | accès, façon | p3/d5 Jc #62, p3/d5 Je #88 | ordre et durées faits, erreur d'ordre bien expliquée (#54), mais un ou deux glissements par partie dans une bande de 23 px (noté 1 car plus de 15 gestes) |
| TUT-037 Découvrir ce que les effets changent, en écoutant | B | accès, façon, marche | p2/d5 Jb #25, p2/d5 Jd #18 | réverbe, écho et courbe se font seuls, mais choisir l'ambiance demandée efface l'écho puis la courbe |
| TUT-039 Apprendre à équilibrer les volumes des pistes | B | accès, façon | p2/d5 Jb #82, p2/d5 Jd #23 | volumes et graves au centre trouvés seul ; gauche-droite absente de l'étape de mixage du cours, trouvée par le Guide |
| TUT-050 Sauter une étape sans la faire | B | façon | p1/d5 Jb #37, p3/d5 Jd #18 | sauter (#36-37) et revenir (#38) sont simples ; pour retrouver l'étape laissée, la liste ne dit pas laquelle et rouvre le chapitre à l'étape 1 (#61 à #64, faite en #68) |
| TUT-062 Aller directement à un chapitre du tuto | B | façon | p2/d5 Jc #38, p3/d5 Jc #101 | le chapitre 16 s'ouvre directement, mais la liste repart du chapitre 1 et montre un chapitre et demi : 6 glissements |
| TUT-063 Continuer le tuto facile en Pro avec tous les outils | B | façon, marche | p1/d5 Jd #29, #37, #41, p3/d5 Jb #67 | aller en Pro et revenir marche par la liste des chapitres ; par la puce du haut le tuto reste en Pro |
| TUT-070 Ouvrir et fermer une famille de styles dans la liste | B | façon | p1/d2 Ca #74, p3/d2 Cc #8 | ouvrir, écouter et fermer marchent, mais l'extrait continue une fois la famille fermée, sans bouton d'arrêt visible |
| TUT-077 Télécharger les sons du style ou un seul pack, et pouvoir annuler | B | façon, marche | p1/d5 If #14, p3/d5 Ia #23 | télécharger tout ou un seul pack marche ; supprimer marche mais sans confirmation, ni message, ni annulation ; « Batal » est affiché mais non jugé, le téléchargement finit avant le toucher (3 essais) |
| TUT-080 Commencer sans mélodie | B | façon, marche | p2/d2 De #10, p3/d4 He #30 | « Vorerst keine Melodie » est vite trouvé et marche, mais enlève l'étape acide sans le dire ; gamme et accords lus seulement plus tard dans « Song-Akkorde », qui annonce C Dur pour une partie sans note |
| TUT-085 Garder ou enlever la ligne acide (styles acid) | B | façon | p2/d2 De #80, p3/d4 He #57 | garder, enlever, changer une note, accentuer et glisser marchent (#51, #52, #57 à #60) ; le signe ↑ n'est pas expliqué dans la consigne |
| TUT-087 Se faire générer une ligne acide, plus ou moins dense, ou reprendre celle du style | B | façon | p2/d2 De #78, p3/d4 He #56 | générer, ligne du style, densité, longueur, modèle, Cutoff et résonance répondent tous ; passer à 2 mesures allonge le Drop sans prévenir ; densité, longueur, Cutoff et résonance réglés sur la piste, pas dans l'assistant |
| TUT-092 Choisir le motif de la basse | B | façon | p2/d2 Cd #31, p3/d4 Hf #49 | il faut descendre deux fois sous la liste des sons, et l'explication est encore plus bas |
| TUT-099 Remettre une étape du Guide à plus tard ou la sauter | B | accès, façon | p1/d4 Gc #38 et #41, p3/d4 Ge #33, #36, #40 | « لاحقًا » puis « لا تقترح مجددًا » confirmés par un message avec « إلغاء » ; trop de glissés pour les atteindre |
| TUT-109 Ouvrir la fiche d'une piste : son, couches, parties, effets, historique | B | accès, façon, marche | p1/d5 Id #25, p3/d4 Gf #17 | en Semplice, la fiche n'a que volume, silence, son, supprimer ; en Pro (#61) solo, courbes et effets en plus ; ni couches, ni parties, ni historique vus |
| TUT-110 Écouter la piste seule depuis sa fiche | B | façon | p1/d5 Id #7, p3/d4 Gf #18 | « ▶ Escuchar sola » se voit tout de suite, mais après Detener le morceau entier est devenu une boucle de Drop 2 ; le casque de Estructura (#10) n'a pas cet effet |
| TUT-112 Choisir dans quelles parties la piste joue | B | accès, façon | p1/d5 Id #67, p3/d4 Gf #26 | rien trouvé en Semplice, l'aide n'en parle pas ; trouvé par chance en Pro en touchant un bloc de la Linea del tempo ; marche (vérifié écran 81), sans aucun message |
| TUT-113 Aller régler les effets de la piste depuis sa fiche | B | accès | p1/d5 Id #36, p3/d4 Gf #35 | en Semplice, atteint par ⋮ d'une partie, « Cosa suona », long défilement, « Modifica » ; ensuite réglé facilement (Mix de l'écho 20 à 44 %) |
| ACC-090 Écouter seul un des sons de la batterie | C | façon | p1/d1 Aa #15, p2/d1 Aa #11, p3/d1 Ab #14 | « Toon zijn klanken » puis ▶ sous Kick, qui devient ■ ; mais la partie B se met en boucle et y reste |
| ACC-091 Renommer une piste en Simple | C | façon, marche | p1/d4 Gd #28, p3/d3 Fd #37 | deux pistes renommées ; champ à toucher avant d'écrire, et Drums n'a pas « Umbenennen » |
| MOR-089 Remettre une piste au volume normal | C | accès, façon, marche | p2/d1 Af #68, p3/d5 Ie #34 | le double-appui remet « Normal » mais n'est écrit nulle part ; « Put all back to normal » remet les pistes et laisse Output à +5 (parti de −1), refait écran 46 |
| REM-125 Annuler l'export en cours | C | façon | p2/d3 Ed #28, p3/d5 Ic #25 | arrêt immédiat, réglages gardés, pas de fichier de plus dans « Mes fichiers » (#57) ; l'appli ne dit pas que c'est annulé |
| RYT-069 Monter ou descendre la note de base de la ligne | C | accès | p2/d1 Bd #42, p3/d4 Hb #34 | + et − montent puis redescendent toute la ligne, cases protégées comprises ; mais rangé sous « KROK 10 » |
| RYT-091 Renommer un son gardé ou changer sa famille | C | accès, façon | p1/d2 Ce #31, #37, #74, p3/d3 Ea #107 | le crayon fait tout (nom, famille, suppression confirmée), mais après « Enregistrer » le son sort de la vue sans un mot |
| SYN-079 Remettre en rythme les seules notes choisies (et Comme joué) | C | façon | p1/d4 Ge #63, #64, #65, p3/d5 Ib #49 | notes liées et légèrement décalées vues à l'image, sans un mot de l'appli ; « Remettre en rythme » jugé au seul bouton « Comme joué » qui apparaît (#51), pas vérifié à l'image |
| SYN-082 Laisser l'appli deviner la gamme du morceau (Deviner) | C | accès | p1/d4 Ge #50, #52, p3/d5 Ib #71 | « Guess » propose trois gammes et une touche les applique, Key et Scale se choisissent ; trois mauvais écrans avant de trouver, tout en bas de la page Notes |
| TUT-075 Changer de mode (Simple ou Pro) pour le morceau à créer | C | façon | p1/d5 If #9, p3/d5 Ia #31 | le mode change et la carte Pop reste ouverte ; quitter (#19) marche mais oublie les choix sans prévenir |
| TUT-108 Voir les étapes avancées laissées de côté en Simple | C | accès, façon | p1/d4 Gc #49 et #53, p3/d4 Ge #11, #13 | « اذهب أبعد » tout en bas du Guide montre les étapes avancées, et une étape touchée s'ouvre |

### Pas jugées (346)

**Essentielles (1).**
- Une seule note, avec réserve (1) : LIV-088 (p1/d1 Ac #51, p2/d1 Ac #14, p3/d1 Ad #19).

**Courantes (218).**
- Aucune note qui compte (9) : ACC-059 (p2/d2 Ca #8) ; ACC-064 (p2/d1 Ae #75) ; LIV-062 (p3/d2 Da #86) ; MOR-069 (p2/d4 Hf #38) ; MOR-098 (p2/d2 Da #12, p3/d4 Gc #37) ; RYT-042 (p2/d1 Be #39, p2/d4 Gb #23) ; RYT-094 (p2/d4 Ga #84) ; SYN-106 (p1/d3 Fa #42, p3/d3 Eb #14) ; SYN-122 (p1/d4 Gb #8).
- Une seule note, avec réserve (98) : ACC-011 (p2/d4 He #10) ; ACC-016 (p1/d4 Hb #80) ; ACC-023 (p2/d1 Bc #14) ; ACC-026 (p1/d4 Ga #75) ; ACC-038 (p1/d5 Ia #13) ; ACC-042 (p1/d3 Ga #43) ; ACC-045 (p1/d3 Ga #18) ; ACC-062 (p2/d2 Ca #74) ; ACC-096 (p2/d4 Hd #72) ; ACC-097 (p2/d4 Hd #30) ; ACC-104 (p2/d2 Ca #33) ; ACC-107 (p2/d1 Bb #20) ; ACC-108 (p2/d1 Bb #47) ; ACC-112 (p2/d1 Bb #61) ; ACC-115 (p3/d3 Fe #27) ; LIV-013 (p2/d4 Hc #52) ; LIV-015 (p2/d4 Hc #34) ; LIV-017 (p2/d1 Ba #14) ; LIV-018 (p2/d1 Ba #18) ; LIV-021 (p1/d4 Ha #33, #46, #54) ; LIV-027 (p1/d4 Ha #77, #78, #82) ; LIV-037 (p1/d3 Gb #47, p3/d3 Fa #31) ; LIV-038 (p3/d1 Bd #51) ; LIV-069 (p1/d2 Cc #13, p2/d5 Ib #34) ; LIV-077 (p1/d4 Hf #6, #8, #11, #12, #53, #102, p3/d4 Gd (rejeu) #3, #5, #7, #9, #11, #14) ; LIV-083 (p2/d3 Fc #30) ; LIV-095 (p2/d4 Hb #39) ; MOR-010 (p1/d1 Be #13) ; MOR-011 (p2/d4 Ha #14) ; MOR-013 (p2/d4 Ha #18) ; MOR-018 (p2/d5 Id #31) ; MOR-022 (p2/d5 Id #28) ; MOR-029 (p2/d4 Ha #42) ; MOR-033 (p2/d3 Eb #21) ; MOR-034 (p2/d3 Eb #51) ; MOR-036 (p2/d3 Fb #75) ; MOR-037 (p2/d3 Fb #84) ; MOR-066 (p2/d4 Hf #39) ; MOR-072 (p1/d5 Ib #50) ; MOR-073 (p1/d5 Ib #47) ; MOR-075 (p1/d5 Ib #98) ; MOR-082 (p2/d1 Ae #80) ; MOR-084 (p2/d1 Ae #64) ; MOR-086 (p2/d1 Ae #104) ; MOR-107 (p2/d4 Gf #25) ; MOR-112 (p3/d1 Bc #34) ; REM-004 (p1/d3 Fd #11) ; REM-006 (p1/d1 Bb (rejeu) #63, p2/d5 Ia #20) ; REM-016 (p1/d2 Dd #8) ; REM-032 (p2/d3 Ea #18) ; REM-033 (p2/d3 Fa #54) ; REM-039 (p2/d3 Fa #53) ; REM-045 (p2/d3 Ea #39) ; REM-048 (p2/d3 Ef #14) ; REM-053 (p2/d3 Ef #51) ; REM-072 (p2/d1 Bf #91) ; REM-074 (p2/d3 Fe #19) ; REM-076 (p2/d3 Fe #23) ; REM-080 (p2/d3 Ee #21) ; REM-084 (p2/d3 Ee #96) ; REM-085 (p2/d1 Ad #44, #45, #112) ; REM-087 (p2/d1 Ad #50, #60) ; REM-088 (p2/d1 Ad #62, #64) ; REM-089 (p2/d1 Ad #46, #113, #51, #29) ; REM-095 (p3/d2 Cf #59) ; REM-100 (p1/d4 Hd #13) ; REM-122 (p3/d1 Ae #45) ; RYT-019 (p3/d1 Af #43) ; RYT-029 (p3/d2 Cb #38) ; RYT-043 (p3/d2 Ca #23) ; RYT-055 (p2/d1 Be #62) ; RYT-081 (p1/d5 Ie #24, p3/d3 Ff #21) ; RYT-088 (p1/d2 Dd #23) ; RYT-089 (p1/d2 Dd #44) ; RYT-093 (p1/d3 Ef #20) ; RYT-095 (p2/d4 Ga #110) ; SYN-004 (p1/d3 Fc #2) ; SYN-040 (p3/d1 Ba #93) ; SYN-043 (p1/d2 Cd #18) ; SYN-044 (p1/d2 Cd #21) ; SYN-089 (p2/d3 Ga #104) ; SYN-109 (p2/d4 Gd #57) ; SYN-110 (p2/d4 Gd #26) ; SYN-111 (p2/d4 Gd #35) ; SYN-115 (p2/d4 Gc #22) ; TUT-009 (p1/d5 Jc #103) ; TUT-011 (p2/d5 Jf #67) ; TUT-017 (p2/d5 Je #42) ; TUT-018 (p2/d5 Jc #78) ; TUT-029 (p3/d5 Je #24) ; TUT-047 (p2/d5 Jf #12) ; TUT-057 (p2/d5 Jf #131) ; TUT-058 (p2/d5 Je #98) ; TUT-095 (p1/d3 Ee #43) ; TUT-098 (p1/d3 Ee #49) ; TUT-101 (p1/d3 Ee #33) ; TUT-104 (p3/d1 Be #89) ; TUT-106 (p3/d1 Be #52).
- Une seule note, bonne : il manque un second avis (111) : ACC-006 (p2/d5 Ie #4) ; ACC-012 (p1/d4 Hb #51) ; ACC-015 (p1/d4 Hb #6) ; ACC-019 (p1/d4 Hb #4) ; ACC-024 (p2/d1 Bc #6) ; ACC-030 (p2/d4 He #12) ; ACC-032 (p3/d2 Df #27) ; ACC-035 (p1/d5 Ia #10) ; ACC-043 (p1/d5 Ia #27) ; ACC-044 (p1/d5 Ia #28) ; ACC-058 (p1/d4 Ga #53) ; ACC-094 (p2/d4 Hd #3) ; ACC-109 (p2/d1 Bb #94) ; LIV-008 (p2/d4 Hc #5) ; LIV-019 (p2/d1 Ba #25) ; LIV-020 (p2/d1 Ba #27) ; LIV-023 (p1/d4 Ha #58, #86) ; LIV-029 (p1/d3 Gb #45, p3/d3 Fa #29) ; LIV-032 (p1/d3 Gb #57, p3/d3 Fa #40) ; LIV-033 (p1/d3 Gb #53, p3/d3 Fa #44) ; LIV-040 (p3/d1 Bd #44) ; LIV-049 (p1/d4 Gf #37) ; LIV-065 (p1/d2 Dc #7, #8, #16) ; LIV-079 (p2/d3 Fc #22) ; LIV-081 (p2/d3 Fc #9) ; LIV-082 (p2/d3 Fc #10) ; LIV-084 (p2/d3 Fc #43) ; LIV-090 (p1/d1 Ac #67, p2/d1 Ac #32, p3/d1 Ad #24) ; LIV-092 (p2/d4 Hb #2) ; LIV-093 (p2/d4 Hb #7) ; LIV-100 (p2/d5 Ie #40) ; LIV-101 (p2/d5 Ie #7) ; MOR-005 (p1/d1 Be #30) ; MOR-015 (p3/d2 De #14) ; MOR-025 (p2/d4 Ha #9) ; MOR-031 (p2/d3 Eb #24) ; MOR-032 (p2/d3 Eb #28) ; MOR-035 (p2/d3 Eb #33) ; MOR-038 (p2/d3 Fb #20) ; MOR-042 (p2/d3 Fb #22) ; MOR-065 (p2/d4 Hf #17) ; MOR-071 (p1/d5 Ib #38) ; MOR-074 (p1/d5 Ib #94) ; MOR-104 (p2/d4 Gf #38) ; MOR-106 (p2/d4 Gf #31) ; MOR-115 (p3/d1 Bc #36) ; MOR-125 (p3/d2 Dd #68) ; MOR-128 (p2/d2 Cf #39) ; MOR-130 (p2/d2 Cf #23) ; REM-002 (p2/d3 Ff #15) ; REM-011 (p1/d3 Fd #18) ; REM-018 (p2/d3 Ff #26) ; REM-020 (p2/d3 Ff #63) ; REM-023 (p2/d3 Ea #31) ; REM-024 (p2/d3 Ea #23) ; REM-025 (p2/d3 Ff #71) ; REM-030 (p2/d3 Ea #10) ; REM-040 (p2/d3 Fa #60) ; REM-041 (p2/d3 Fa #59) ; REM-046 (p3/d1 Bb #30) ; REM-047 (p3/d1 Bb #6) ; REM-049 (p2/d3 Ef #8) ; REM-054 (p2/d3 Ef #21) ; REM-055 (p2/d3 Ef #57) ; REM-068 (p2/d1 Bf #30) ; REM-071 (p2/d1 Bf #26) ; REM-082 (p2/d3 Ee #17) ; REM-083 (p2/d3 Ee #18) ; REM-102 (p2/d2 Df #16) ; REM-103 (p1/d4 Hd #10) ; REM-104 (p1/d4 Hd #11) ; REM-105 (p1/d4 Hd #9) ; REM-106 (p1/d3 Ec #43) ; REM-107 (p1/d3 Ec #9) ; REM-108 (p2/d2 Df #22) ; REM-109 (p3/d2 Df #21) ; REM-111 (p1/d3 Ec #60) ; REM-121 (p3/d1 Ae #22) ; RYT-022 (p3/d2 Cb #20) ; RYT-030 (p3/d1 Af #30) ; RYT-033 (p2/d4 Gb #19) ; RYT-041 (p2/d4 Gb #52) ; RYT-047 (p2/d4 Gb #30) ; RYT-048 (p3/d2 Ca #28) ; RYT-073 (p2/d2 Cb #33) ; RYT-076 (p2/d2 Cb #27) ; RYT-096 (p2/d4 Ga #67) ; SYN-003 (p2/d3 Fd #80) ; SYN-008 (p3/d2 Ce #15) ; SYN-020 (p2/d3 Fd #16) ; SYN-021 (p2/d3 Fd #18) ; SYN-022 (p1/d1 Bd #19) ; SYN-028 (p3/d1 Ba #25) ; SYN-033 (p3/d2 Ce #16) ; SYN-061 (p2/d4 Ge #11) ; SYN-062 (p2/d4 Ge #17) ; SYN-064 (p2/d4 Ge #38) ; SYN-095 (p2/d3 Ga #58) ; SYN-107 (p2/d4 Gc #36) ; SYN-118 (p2/d4 Gc #33) ; SYN-119 (p2/d4 Gc #31) ; SYN-121 (p1/d4 Gb #22) ; TUT-022 (p1/d5 Je #53) ; TUT-035 (p3/d5 Jc #93) ; TUT-041 (p2/d5 Jb #48) ; TUT-052 (p2/d5 Jf #163) ; TUT-055 (p2/d5 Je #12) ; TUT-060 (p2/d5 Je #75) ; TUT-067 (p2/d5 Jd #61) ; TUT-096 (p1/d3 Ee #71, p3/d1 Be #23) ; TUT-117 (p3/d3 Fc #85).

**Rares (127).**
- Aucune note qui compte (8) : ACC-098 (p2/d4 Hd #16) ; LIV-063 (p3/d2 Da #87) ; MOR-019 (p3/d2 De #81) ; MOR-129 (p2/d2 Cf #43) ; RYT-045 (p2/d1 Be #40) ; SYN-050 (p1/d3 Ef #87) ; SYN-128 (p3/d2 Cd #28) ; TUT-130 (p3/d2 Ca #84).
- Une seule note, avec réserve (80) : ACC-013 (p1/d1 Af #62) ; ACC-028 (p1/d4 Ga #7) ; ACC-060 (p2/d2 Ca #9) ; ACC-066 (p2/d3 Fb #112) ; ACC-085 (p3/d2 Cd #13) ; ACC-095 (p2/d4 Hd #11) ; ACC-113 (p2/d1 Bb #60) ; ACC-117 (p3/d3 Fe #33) ; ACC-120 (p3/d3 Fe #45) ; ACC-124 (p1/d3 Ea #53) ; ACC-132 (p1/d3 Ea #106) ; LIV-012 (p2/d4 Hc #40) ; LIV-016 (p2/d1 Ba #59) ; LIV-024 (p1/d4 Ha #57, #60, #61, #64) ; LIV-030 (p3/d1 Bd #39) ; LIV-042 (p3/d1 Bd #59) ; LIV-048 (p1/d4 Gf #32) ; LIV-050 (p1/d4 Gf #45) ; LIV-056 (p3/d2 Da #108) ; LIV-059 (p3/d2 Da #74) ; LIV-064 (p1/d2 Dc #88, #89, #94) ; LIV-067 (p1/d2 Dc #11) ; LIV-080 (p2/d3 Fc #20) ; LIV-094 (p2/d4 Hb #19) ; LIV-103 (p2/d5 Ie #37) ; MOR-016 (p3/d2 De #101) ; MOR-017 (p3/d2 De #13) ; MOR-021 (p2/d5 Id #29) ; MOR-024 (p3/d2 De #85) ; MOR-027 (p2/d4 Ha #38) ; MOR-077 (p1/d2 Df #31) ; MOR-079 (p1/d2 Df #44) ; MOR-085 (p2/d1 Ae #35) ; MOR-110 (p2/d4 Gf #19) ; MOR-111 (p3/d1 Bc #75) ; MOR-114 (p3/d1 Bc #62) ; MOR-117 (p3/d2 Dd #22) ; MOR-119 (p3/d2 Dd #38) ; MOR-123 (p3/d2 Dd #92) ; MOR-133 (p1/d5 Ic #32) ; MOR-134 (p1/d5 Ic #34) ; MOR-135 (p1/d5 Ic #37) ; MOR-136 (p2/d2 Cf #35) ; REM-036 (p2/d3 Fa #77) ; REM-042 (p3/d1 Bb #20) ; REM-058 (p2/d3 Ef #22) ; REM-067 (p2/d1 Bf #13) ; REM-078 (p2/d3 Fe #34) ; REM-081 (p2/d3 Ee #91) ; REM-091 (p2/d1 Ad #87, #91, #95, #103) ; REM-092 (p3/d2 Cf #90) ; REM-096 (p3/d2 Cf #42) ; REM-124 (p1/d5 Ic #63) ; REM-130 (p3/d1 Ae #74) ; RYT-015 (p3/d2 Cb #29) ; RYT-016 (p3/d1 Af #66) ; RYT-024 (p3/d2 Cb #31) ; RYT-039 (p2/d4 Gb #45) ; RYT-046 (p2/d1 Be #51) ; RYT-053 (p3/d2 Ca #56) ; RYT-061 (p1/d3 Fc #14) ; RYT-071 (p2/d2 Cb #22) ; RYT-075 (p2/d2 Cb #10) ; RYT-098 (p2/d4 Ga #80) ; RYT-101 (p2/d4 Ga #35) ; SYN-006 (p3/d2 Ce #54) ; SYN-014 (p2/d4 Ge #69) ; SYN-035 (p3/d2 Ce #30) ; SYN-041 (p3/d1 Ba #93) ; SYN-045 (p1/d2 Cd #78) ; SYN-047 (p3/d1 Ba #65) ; SYN-051 (p1/d3 Ef #33) ; SYN-063 (p2/d4 Ge #15) ; SYN-090 (p2/d3 Ga #115) ; SYN-091 (p3/d2 Cd #16) ; SYN-112 (p2/d4 Gd #50) ; SYN-117 (p2/d4 Gc #26) ; TUT-115 (p3/d3 Fc #68) ; TUT-116 (p3/d3 Fc #96) ; TUT-118 (p3/d3 Fc #32).
- Une seule note, bonne : il manque un second avis (39) : ACC-046 (p1/d3 Ga #58) ; ACC-111 (p3/d3 Fe #14) ; ACC-125 (p1/d3 Ea #57) ; LIV-009 (p2/d4 Hc #10) ; LIV-045 (p3/d1 Bd #46) ; LIV-047 (p1/d4 Gf #8) ; LIV-054 (p3/d2 Da #63) ; LIV-096 (p2/d4 Hb #46) ; LIV-099 (p2/d5 Ie #11) ; LIV-102 (p2/d5 Ie #22) ; MOR-028 (p2/d4 Ha #95) ; MOR-060 (p2/d4 Hf #11) ; MOR-064 (p2/d4 Hf #13) ; MOR-067 (p1/d2 Df #10) ; MOR-076 (p3/d1 Bc #52) ; MOR-108 (p2/d4 Gf #27) ; MOR-121 (p3/d2 Dd #14) ; MOR-131 (p2/d2 Cf #28) ; REM-019 (p2/d3 Ff #27) ; REM-044 (p3/d1 Bb #21) ; REM-056 (p3/d1 Bb #10) ; REM-070 (p2/d1 Bf #16) ; REM-093 (p3/d2 Cf #31) ; REM-123 (p3/d1 Ae #49) ; RYT-011 (p3/d2 Cb #18) ; RYT-014 (p3/d1 Af #28) ; RYT-020 (p3/d1 Af #44) ; RYT-023 (p3/d2 Cb #21) ; RYT-050 (p3/d2 Ca #30) ; RYT-052 (p3/d2 Ca #37) ; RYT-059 (p1/d3 Fc #7) ; RYT-086 (p1/d5 Ie #44, p3/d3 Ff #15) ; SYN-025 (p3/d1 Ba #15) ; SYN-030 (p3/d2 Ce #21) ; SYN-108 (p2/d4 Gc #45) ; SYN-114 (p2/d4 Gd #43) ; SYN-120 (p1/d4 Gb #38) ; TUT-119 (p3/d3 Fc #33) ; TUT-121 (p3/d3 Fc #41).

### À redonner à une vague suivante

Ces fonctions ont été rencontrées en vague 2 sans pouvoir être jugées. **Aucune n'est comptée bonne sur ces passages.** La colonne « Notes comptées » donne le nombre de notes que le cumul des vagues 1 et 2 retient pour la fonction, et son verdict s'il existe.

| Fonction | Siège | Pourquoi elle n'est pas jugée | Notes comptées | Pour la juger |
|---|---|---|---|---|
| LIV-088, LIV-090 | p2/d1 Ac, p3/d1 Ad | banc : REC hors du pouce, donc aucune performance gardée | 1 | siège à deux mains, ou performance déjà gardée |
| LIV-089 | p2/d1 Ac, p3/d1 Ad | même cause, jamais cherchée vraiment | 3, à améliorer | idem |
| ACC-064 | p2/d1 Ae | banc : « tout couper » vu, hors du pouce | 0 | siège à deux mains |
| LIV-011 | p2/d1 Ba | banc : REC hors du pouce | 3, bonne | siège à deux mains |
| LIV-016 | p2/d1 Ba | prise REC jamais lancée, donc question de sortie jamais vue | 1 | siège à deux mains |
| LIV-069 | p2/d5 Ib | banc : ▶ du haut hors du pouce | 1 | siège à deux mains |
| LIV-073 | p2/d5 Ib, p3/d3 Ef | banc : choix du pack hors du pouce | 4, à améliorer | siège à deux mains |
| RYT-087, RYT-091 | p3/d3 Ea | banc : tuiles et onglets hors du pouce | 2, à améliorer | siège à deux mains |
| SYN-040, SYN-041 | p3/d1 Ba | banc : « ♪ Son » hors du pouce, refusé deux fois | 1 | siège à deux mains |
| TUT-082 | p3/d4 He | banc : « Moyen » hors du pouce, un seul essai | 4, bonne | rien d'urgent |
| LIV-053 | p3/d3 Ef | micro introuvable sur un pad vide (appli, connu V1-019) et catégories hors du pouce | 4, à améliorer | après la réparation de V1-019 |
| RYT-042 | p2/d1 Be, p2/d4 Gb | banc : le sélecteur ne propose aucun fichier son | 0 | fichier son posé d'avance dans le sélecteur |
| RYT-045 | p2/d1 Be | banc : aucun pack .zip proposé | 0 | pack .zip posé d'avance |
| SYN-106 | p3/d3 Eb | banc : aucun fichier son proposé | 0 | fichier son posé d'avance |
| LIV-062 | p3/d2 Da | banc : aucun fichier son proposé | 0 | fichier son posé d'avance |
| LIV-063, TUT-130 | p3/d2 Da, p3/d2 Ca | banc : le modèle à télécharger reste à 0 % | 0 | modèle déjà en place, ou téléphone |
| RYT-094 | p2/d4 Ga | banc : téléchargement fini avant de pouvoir annuler | 0 | téléchargement ralenti au banc |
| RYT-095 | p2/d4 Ga | prérequis probable : le pack du style était déjà installé | 1 | projet dont le style n'a pas son pack |
| REM-118 | p3/d5 Ic | banc : le début de la plage choisie se perd (`exportFinish` pas transmis) | 2, à améliorer, dont celle d'Ic à ne pas croire | banc réparé, ou téléphone |
| MOR-019, MOR-058, MOR-069 | p3/d2 De, p3/d5 If, p2/d4 Hf | banc : pas d'« appui long puis glisser » d'un seul trait | MOR-019 : 0 ; MOR-058 : 2, à améliorer ; MOR-069 : 0 | geste à ajouter au banc |
| REM-084 | p2/d3 Ee | appui long seul, jamais suivi du glissé | 1 | idem |
| SYN-128 | p3/d2 Cd | appareil sans MIDI | 0 | téléphone et clavier MIDI |
| ACC-059 | p2/d2 Ca | tempo tapé : le banc ne tient pas le temps entre deux touchers | 0 | téléphone |
| MOR-129 | p2/d2 Cf | spectre vide, son factice du banc | 0 | téléphone |
| MOR-098 | p2/d2 Da, p3/d4 Gc | écoute pendant l'appui : ne se voit pas | 0 | à l'oreille |
| LIV-029, LIV-033, LIV-037 | p3/d3 Fa | se jugent à l'oreille | 1 | à l'oreille |
| ACC-098 | p2/d4 Hd | la vibration ne se sent pas au banc | 0 | téléphone |
| MOR-096 | p3/d3 Ed | cherchée dans sept endroits, jamais vue ; mode Pro pas essayé | 5, à améliorer | rien d'urgent |
| REM-072 | p2/d1 Bf | bouton de coupe pas trouvé en 25 gestes | 1 | un siège neuf |
| REM-015 | p3/d5 Id | suppression refusée (chanson utilisée ailleurs), aboutie jamais vue | 2, à améliorer | chanson qui ne sert à aucun morceau |
| SYN-089, SYN-090 | p2/d3 Ec, p2/d3 Ga | pas trouvées, alors qu'elles existent tout en bas de la page Notes | 1 | un siège neuf |
| SYN-095, SYN-097 | p2/d3 Ec | siège clos avant ; Ga le remplace | SYN-095 : 1 ; SYN-097 : 4, bonne | rien d'urgent |
| ACC-021 | p3/d5 Ia | un projet existait déjà | 7, à améliorer | rien d'urgent |

Quatre familles de causes suffisent à expliquer presque tout : le pouce, le sélecteur vide, l'appui long suivi d'un glissé, et l'oreille. Les trois premières sont des limites du banc : les lever vaut mieux qu'ouvrir de nouveaux sièges sur ces fonctions.

## 8. Créations et missions

Le « non » d'une mission vient du juge du banc : il est indicatif (voir §11).

| Niveau | Sièges | Créations finies / en partie | Missions réussies / en partie / non | Gestes | Gestes perdus | Touches dans le vide |
|---|---|---|---|---|---|---|
| Curieux | 9 | 6 / 3 | 3 / 6 / 0 | 787 | 39 | 49 |
| Débutant motivé | 25 | 18 / 7 | 11 / 13 / 1 | 2217 | 121 | 327 |
| Moyen | 34 | 25 / 9 | 16 / 17 / 1 | 3263 | 162 | 443 |
| Confirmé | 31 | 24 / 7 | 9 / 19 / 3 | 2914 | 139 | 499 |
| Pro | 21 | 14 / 7 | 7 / 13 / 1 | 1914 | 110 | 375 |
| **Total** | 120 | 87 / 33 | 46 / 68 / 6 | 11095 | 571 | 1693 |

| Famille | Sièges | Créations finies / en partie | Missions réussies / en partie / non | Gestes perdus |
|---|---|---|---|---|
| synthé | 17 | 11 / 6 | 0 / 15 / 2 | 85 |
| remix d'une voix | 15 | 10 / 5 | 9 / 6 / 0 | 76 |
| mon morceau | 15 | 9 / 6 | 9 / 6 / 0 | 68 |
| pads live | 14 | 9 / 5 | 2 / 12 / 0 | 64 |
| premier morceau | 11 | 8 / 3 | 3 / 8 / 0 | 55 |
| boucle imposée | 9 | 7 / 2 | 5 / 4 / 0 | 44 |
| projet vide | 8 | 8 / 0 | 2 / 6 / 0 | 39 |
| tuto pro | 7 | 7 / 0 | 3 / 4 / 0 | 31 |
| mode simple | 5 | 5 / 0 | 5 / 0 / 0 | 27 |
| exports | 5 | 4 / 1 | 0 / 3 / 2 | 21 |
| voix | 5 | 4 / 1 | 5 / 0 / 0 | 23 |
| tuto facile | 5 | 4 / 1 | 2 / 3 / 0 | 21 |
| pistes séparées | 3 | 1 / 2 | 0 / 1 / 2 | 14 |
| défi | 1 | 0 / 1 | 1 / 0 / 0 | 3 |

Par paquet : paquet 2, créations 45 / 15, missions 23 / 33 / 4, 5 366 gestes ; paquet 3, créations 42 / 18, missions 23 / 35 / 2, 5 729 gestes. Aucun gel ni plantage n'est relevé.

Le synthé a la moins bonne note de mission : 0 réussie sur 17. Une partie vient du juge, qui ne compte pas les pistes de synthé et d'Acid 303 (§11).

## 9. Où les gestes se perdent

571 gestes perdus sur 11 095 (5,1 %). Décompte fait par mots dans les journaux : les groupes peuvent se recouvrir et ne couvrent pas tout.

- **Rien ne se voit après le geste : environ 123.** C'est de loin la première cause.
- **Le bouton est caché sous le bord ou demande de faire défiler : environ 50.** La page derrière le Guide défile à sa place : p2/d2 De #92, p3/d1 Ac #53, p3/d1 Ba #37.
- **Trop loin du pouce : environ 38.** C'est la règle des 500 dp du banc, pas un défaut de l'appli : p2/d1 Aa #1, p3/d1 Ad #1, #19 et #38, p3/d3 Ea #6.
- **Panneau fermé sans le vouloir : environ 23.** p3/d2 Db #29, p3/d3 Fc #43, p3/d3 Fd #24, p3/d1 Ba #70, p2/d5 If #10.
- **« Retour » ramène ailleurs que prévu : environ 14.** p2/d1 Ac #94, p2/d1 Ae #50, p2/d3 Fe #12, p2/d3 Ff #54, p3/d1 Bb #49, p3/d2 Dc #62.
- **Une piste Acid 303 ou audio naît sans être demandée.** p2/d4 Hd #37, p3/d3 Ee #32, p3/d3 Eb #11, p2/d1 Ba #18.
- **Ouvrir les notes coupe le bloc.** p2/d2 Cd #50, p3/d2 De #66.
- **La boucle reste après l'écoute d'un seul bloc.** p2/d1 Aa #12, p3/d1 Ab #15, p3/d4 Gf #19.
- **Le style cherché est rangé dans une famille.** p2/d1 Ab #21, p2/d2 Db #5, p2/d3 Eb #4, p3/d5 Ie #4, p3/d5 Jf #5.
- **L'écran bouge sous le doigt.** p3/d5 Jf #28, p2/d4 Hf #39, p3/d1 Af #43 et #103.
- **L'annulation ne dit pas ce qu'elle a annulé.** p2/d2 Ca #73, p3/d1 Ab #26.
- **Un appui long sur une note ne donne pas sa force.** p3/d4 Hc #57, p3/d4 Hd #48.
- **Le tuto dit « déjà fait » ou n'avance pas.** p3/d5 Jd #52 et #64, p3/d5 Je #34.

## 10. Textes faux, par langue

199 remarques, telles que lues par les testeurs : « vu → attendu (siège, écran) ». Elles ne sont pas toutes des fautes : le tri des plus gênantes est dans les listes de défauts. Trois familles reviennent : du français resté dans une autre langue (noms de sons et de packs surtout), de l'anglais resté dans l'arabe, le hindi, le chinois et le japonais, et « Annuler » mis à la place de « Défaire » en espagnol, japonais et turc.

**Français (52).**
- Annulé : la dernière action → dire ce qui est annulé, comme « Annulé : le bout est retiré. » (p2/d1 Ad, écran 19)
- Nouveau pattern : il remplace l'ancien. → Nouvelle ligne écrite, tes cases gardées n'ont pas bougé. (p2/d1 Bd, écran 34)
- ``` (p2/d1 Bd)
- rapport-pocket-studio-20261224-060025.zip → rapport-BenStudio-… (l'appli s'appelle BenStudio partout ailleurs) (p2/d2 Df, écran 50)
- Nuit-de-garde-pour-Sophie-morceau-20261224-055918.m4a → Nuit de garde pour Sophie.m4a (p2/d2 Df, écran 30)
- ``` (p2/d2 Df)
- bouts → passages (p2/d3 Eb, écran 20)
- Fill → Roulement (p2/d3 Eb, écran 15)
- BRIQUES → Parties (deux mots pour presque la même chose) (p2/d3 Eb, écran 14)
- courbes → réglages qui bougent (le mot que Mix emploie) (p2/d3 Eb, écran 42)
- La partie en cours → le nom de la partie (« Drop 2 ») (p2/d3 Ed, écran 48)
- Partie 1 → le nom donné ailleurs (« Drop », « Montée »…) (p2/d3 Ed, écran 21)
- Sol majeure → Sol majeur (p2/d3 Fd, écran 108)
- Mi mineure → Mi mineur (p2/d3 Fd, écran 108)
- mélange de pistes d'autres parties → une phrase qui dit d'où vient ce bout (p2/d4 Ha, écran 40)
- Refrain 4 → Refrain, variation (p2/d4 Ha, écran 42)
- le carré rouge → le carré « Tout couper » (p2/d5 Ib, écran 37)
- à partir de la brique A → depuis le début du morceau (p2/d5 Ic, écran 27)
- Batterie · Bout 21 → Batterie 1, le nom donné au même bout dans le morceau (écran 20) (p2/d5 Ic, écran 30)
- Rythme → Batterie (p2/d5 Id, écran 30)
- Acide → Acid 303 (p2/d5 Id, écran 30)
- la ride → Cymbale (le nom écrit sur le pad) (p2/d5 Jc, écran 29)
- scène → partie (p2/d5 Jc, écran 85)
- piano → le nom de la piste (Accords, sans doute) (p2/d5 Jd, écran 24)
- « swing à 27 % sur le curseur de l'appli, soit 60 % sur une MPC » → un seul chiffre, celui du curseur (p2/d5 Jf, écran 95)
- « puis Intro pour l'Outro » → dire que l'Intro ressert de fin (p2/d5 Jf, écran 190)
- l'acide (« la batterie, l'acide et les notes d'une partie ») → la basse Acid, ou rien : je n'en ai pas mis (p3/d1 Aa, écran 61)
- bouts → passages (le mot de « Prêt à partager », écran 73) (p3/d1 Aa, écran 49)
- la structure du morceau → la piste supprimée (p3/d1 Ab, écran 27)
- Plan : Intro → Refrain → Couplet → Refrain 3 → Couplet → Pont → Refrain → Fin → des refrains numérotés dans l'ordre (« Refrain 3 » arrive en deuxième) (p3/d1 Ab, écran 40)
- Fill → un mot français simple (roulement) (p3/d1 Ac, écran 24)
- Break → un mot français simple (pause) (p3/d1 Ac, écran 24)
- « Nouveau son : Lead carré » → « Mélodie carrée », le nom du bouton touché (p3/d2 Cc, écran 35)
- « La suite » → « La page » (c'est elle qui défile) (p3/d3 Ec, écran 51)
- « Enregistré sans le bouton M (muet). Break : ■. » → une phrase simple ; aucun bouton « M » sur la page, c'est un haut-parleur (p3/d3 Fb, écran 46)
- (▾) → le dessin réel du bouton (notes sur une pile) (p3/d4 Gd-rejeu, écran 26)
- Stabs et hoovers → un mot simple, comme « Coups de synthé » (p3/d4 Gd-rejeu, écran 35)
- Pluck future → Son court futur (p3/d4 Gc, écran 14)
- macros → réglages (Couleur, Saleté, Mouvement, Espace) (p3/d4 Gc, écran 63)
- macros → réglages (p3/d4 Gc, écran 84)
- « Nappe » (long son doux) pour la piste « Piano » → le mot « Piano » ou « Accords » (p3/d4 Ge, écran 39)
- « Fais-moi un morceau » après avoir touché « Mon premier morceau, avec le Guide » → « Mon premier morceau » (p3/d4 Ge, écran 87)
- « 8 mes. · × 4 » en haut et « ×2 » près de la longueur → dire que ×2 est un bouton qui double (p3/d4 He, écran 76)
- « A · Intro » juste avant « L · Fin » → un nom de fin, par exemple « Sortie » (p3/d4 He, écran 82)
- « La# » dans l'assistant → « Si♭ », car le clavier du morceau nomme les notes en bémols (écran 83) (p3/d4 He, écran 58)
- Lead → Mélodie (le mot de l'assistant et du résumé) (p3/d4 Hf, écran 62)
- Phrase 1 → Bout 1 (p3/d5 Id, écran 23)
- de ce morceau → de ces morceaux (p3/d5 Id, écran 101)
- Il reste à adoucir les coups des cases 13 : appui long sur chacun → Il reste à adoucir le coup de la case 13 : appui long dessus (p3/d5 Ja, écran 40)
- touche « Copier sur les mesures suivantes » (le bouton visible s'appelle « Copier ») → touche « Copier » (p3/d5 Ja, écran 89)
- « Basse Plaits » → un nom de son en français courant (p3/d5 Jb, écran 183)
- « Copier sur les mesures suivantes » → « Copier », le nom écrit sur le bouton (p3/d5 Jb, écran 192)

**Portugais du brésil (8).**
- Caisse claire → Caixa (p2/d2 Cd, écran 18)
- Basse → Baixo (p2/d2 Cd, écran 28)
- Phrase de basse → Frase de baixo (p2/d2 Cd, écran 31)
- « Sélection Techno » (français, dans « “Stab 1 · Sélection Techno” no teclado inteiro. ») → « Seleção Techno » (p2/d2 Dc, écran 20)
- Strum → Dedilhado (ou Batida) (p3/d3 Ed, écran 87)
- 808 modernes → 808 modernos (p3/d3 Ff, écran 98)
- Charley → Hi-hat (p3/d4 Hc, écran 48)
- Desfeito: as notas → Desfeito: a faixa (p3/d4 Hc, écran 65)

**Espagnol (12).**
- « Diferencia con el objetivo: −1,1 LU. » → une phrase simple qui dit si je peux envoyer le fichier (p2/d1 Ab, écran 106)
- « Hazme un tema » en titre après avoir touché « Mi primera canción, con la Guía » → le même nom que le bouton (p2/d1 Ab, écran 19)
- ↶ Cancelar (pour revenir en arrière après « Pad A11 vaciado », aussi écran 3) → Deshacer (p2/d3 Fc, écran 44)
- el pad 12 del Live → el pad A12 (nom écrit partout ailleurs) (p2/d3 Fc, écran 29)
- Stabs 10 → Stab 10 (nom choisi dans la liste, écran 40) (p2/d3 Fc, écran 41)
- Mezcla (« Cinco pestañas: Mi canción, Ritmo, Teclado, Mezcla, Compartir ») → Mix, le nom de l'onglet (p2/d5 If, écran 90)
- piano roll → Notas ou Cuadrícula, comme ailleurs dans l'appli (p2/d5 If, écran 95)
- « Todo el tiempo en ×2 » (se lit « toujours ») → « Todo el pulso en ×2 » (p3/d2 Cb, écran 19)
- « dos toques la ponen a cero » → « dos toques: ajuste inicial », comme sous les perillas de l'Acid 303 (écran 83) (p3/d2 Cb, écran 73)
- ``` (p3/d2 Cb)
- Volumen : baja → Volumen: baja (p3/d4 Gf, écran 38)
- Cancelar (à côté de « Favorito “Bajo corto” eliminado. ») → Deshacer, comme ailleurs dans l'appli (p3/d4 Gf, écran 94)

**Hindi (21).**
- मेरा परफ़ॉर्मेंस शेयर करो (et « तुम्हारा परफ़ॉर्मेंस » écran 1) → मेरी परफ़ॉर्मेंस / तुम्हारी परफ़ॉर्मेंस, au féminin comme dans les aides des écrans 38 et 66 (p2/d1 Ac, écran 33)
- फिर अंत दबाओ → फिर रोकने के लिए दबाओ (« appuie sur fin » sonne traduit mot à mot ; bouton de fin jamais vu) (p2/d1 Ac, écran 33)
- Kick, Snare, Clap, Rim, Shaker… (noms de pads en lettres latines) → écriture hindi, ou un choix unique partout (p2/d1 Ae, écran 101)
- Saturation, Bitcrusher, Parametric EQ, Chorus → écriture hindi, comme « डिस्टॉर्शन » et « इक्वलाइज़र » dans la même liste (p2/d1 Ae, écran 104)
- Flanger स्पीड → फ़्लैंजर स्पीड (p2/d1 Ae, écran 66)
- बेस पर Solo ऑन → बेस पर सोलो ऑन (la fiche de la piste écrit « सोलो ») (p2/d1 Ae, écran 69)
- Sub drop → écriture hindi, comme « राइज़र » à côté (p2/d1 Ae, écran 24)
- « इसकी आवाज़ें दिखाओ » comme titre du panneau → un titre, pas un ordre (p2/d1 Ae, écran 38)
- « 50 s » à côté de « 5 मिनट 10 सेकंड » → 50 सेकंड (p2/d1 Ae, écran 12)
- Keys → कीबोर्ड (p2/d4 He, écran 20)
- Woodwinds → वुडविंड्स (p2/d4 He, écran 20)
- Pizzicato स्ट्रिंग्स → पिज़्ज़िकाटो स्ट्रिंग्स (p2/d4 He, écran 20)
- Polyrhythm → पॉलीरिदम (p3/d1 Af, écran 28)
- Saturation, Bitcrusher, Parametric EQ → noms en hindi comme leurs voisins (इक्वलाइज़र, डिस्टॉर्शन) (p3/d1 Af, écran 94)
- Slide (bouton, alors que l'aide au-dessus écrit स्लाइड) → स्लाइड (p3/d1 Af, écran 103)
- एक अंतरा जोड़ें → एक अंतरा जोड़ो (à côté de « अंत जोड़ो » : l'appli tutoie partout ailleurs) (p3/d3 Fe, écran 9)
- गीत में कई जगह फिर आता है (2)। बदलें: → गाने में कई जगह फिर आता है (2)। बदलो: (p3/d3 Fe, écran 9)
- rapport-pocket-studio-20261224-062059.zip → un nom de fichier avec BenStudio, pas en français (p3/d3 Fe, écran 44)
- « आपके » à côté de « तुम » dans la même demande → « तुम्हारे », comme partout ailleurs (p3/d4 Gb, écran 2)
- कॉर्ड → रीमिक्स ou गाना (p3/d4 Gb, écran 16)
- « प्री-कोरस », « पोस्ट-कोरस » à côté de « मुखड़ा » → un seul mot pour le refrain (p3/d4 Gb, écran 21)

**Italien (6).**
- timeline → un mot italien simple (p2/d1 Bb, écran 46)
- La timeline → La linea del tempo (c'est le nom de l'onglet en Pro, #76) (p2/d4 Gd, écran 98)
- Struttura → Il mio brano (en mode Semplice) (p2/d4 Gd, écran 85)
- È usato in 2 posti : Pad 1 · A → È usato in 2 posti: Pad 1 · A (p3/d2 Cf, écran 57)
- Taglia il brano → Taglia quello che voglio (nom du même bouton aux écrans 7 et 23 et dans l'aide) (p3/d2 Cf, écran 54)
- Music › BenStudio → Musica › BenStudio (comme dans « I miei file », écran 17) (p3/d2 Df, écran 16)

**Coréen (9).**
- 기타 사운드 10개 → 그 밖의 사운드 10개 (« 기타 » se lit aussi « guitare ») (p2/d1 Ba, écran 16)
- 너는 듣고 바꿔요 → 듣고 바꿔 보세요 (« 너 » familier avec une fin polie) (p2/d1 Ba, écran 1)
- 비우기 · 4마디 → 4번째 마디 비우기 (p2/d2 Cc, écran 39)
- 앱이 작곡하면 너는 듣고 바꿔요 → 앱이 작곡하면 듣고 바꿔 보세요 (« 너는 » familier avec une fin polie) (p2/d4 Ge, écran 1)
- 앱이 작곡하면 너는 듣고 바꿔요 → 앱이 작곡하면 듣고 바꿔 보세요 (« 너는 » familier avec une fin polie) (p3/d3 Ea, écran 1)
- Kick 2 · Drill → 킥 2 · Drill (les listes de 사운드 바꾸기 disent « 킥 ») (p3/d3 Ea, écran 30)
- « 리버브 : 올라감 (Intro, Groove, 드롭, Break, Fin) » → 인트로, 그루브, 드롭, 브레이크, 끝 (p3/d3 Fc, écran 45)
- 6마다 → 6곳 모두 (p3/d3 Fc, écran 54)
- 끝 더하기 → 끝부분 추가 (p3/d3 Fc, écran 54)

**Turc (9).**
- « Caisse 2 (pad 5) » → « Trampet 2 (pad 5) » (p2/d1 Be, écran 79)
- « pedin kendi efektleri » → « pad'in kendi efektleri » (« pad » partout ailleurs) (p2/d1 Be, écran 81)
- ped → pad (p2/d3 Fe, écran 32)
- Transient'ler → Vuruşlar (p2/d3 Fe, écran 8)
- « Kaldır » pour décocher et pour la poubelle → deux mots différents (p2/d3 Fe, écran 44)
- Break: ■. → un mot turc clair qui dit à quoi sert ■ (p2/d4 Hc, écran 14)
- Pads live → Canlı pad'ler (p2/d4 Hc, écran 26)
- « İptal » (sur le bandeau « Pad A16 temizlendi ») → « Geri al », le mot déjà employé dans « Diğer » pour défaire (p3/d3 Ef, écran 15)
- Do♯ et Fa♯ (rangée « Ton ») → Re♭ et Sol♭, comme dans la grille des notes, ou l'inverse partout (p3/d4 Ga, écran 94)

**Néerlandais (9).**
- macro's in rust → knoppen op nul (p2/d2 Da, écran 64)
- het regelt twee macro's tegelijk → het regelt twee knoppen tegelijk (p2/d2 Da, écran 72)
- Opgeslagen zojuist → Zojuist opgeslagen (p2/d4 Hd, écran 75)
- scheidingsmodel, scheiden → splitsmodel, splitsen, comme à l'écran 1 (un seul mot pour la même chose) (p3/d2 Dc, écran 2)
- werkplaats → Mijn stukken, comme dans Mijn nummer (#49) (p3/d2 Dc, écran 36)
- Wordt op 1 plek gebruikt : Pad 1 → Wordt op 1 plek gebruikt: Pad 1 (pas d'espace avant les deux-points en néerlandais) (p3/d2 Dc, écran 56)
- Echo-out → Uitsterven met echo (moitié anglais, à côté de Remmen et Achterstevoren traduits) (p3/d3 Fa, écran 35)
- percussiepad (consigne) alors que la grille dit « Rim » → le même mot aux deux endroits (p3/d5 Jf, écran 56)
- « pad » pour le son tenu, alors que « pad » désigne aussi le carré à toucher (é145, é178) → deux mots différents (p3/d5 Jf, écran 86)

**Indonésien (11).**
- Tetap {bpm} BPM → Tetap 120 BPM (p2/d2 Ce, écran 93)
- Selesai: Nanti. → Ditunda. (p2/d2 Ce, écran 91)
- Simpan (pour garder un réglage tel quel) → Pertahankan (p2/d2 Ce, écran 93)
- bas → bass (écrit « bass » partout ailleurs) (p2/d3 Ea, écran 4)
- minor second A# → sekon minor B♭ (le bouton de la feuille s'appelle « B♭ ») (p2/d5 Ja, écran 13)
- ride → Simbal (nom du pad) (p2/d5 Ja, écran 51)
- Kick studio → Kick (nom du pad à ce moment-là) (p2/d5 Ja, écran 18)
- Music › BenStudio → Musik › BenStudio, comme l'écrit File-ku (écran 53) (p3/d1 Ae, écran 51)
- Target kerasan → Target loudness (le nom du réglage juste au-dessus) (p3/d1 Bc, écran 84)
- channel → trek (le mot employé partout ailleurs) (p3/d1 Bc, écran 75)
- Counter-melody → un nom indonésien, comme « Dobel » et « Tekstur » à côté (p3/d5 Ia, écran 71)

**Allemand (6).**
- « Streaming : » et « Club : » → « Streaming: » et « Club: » (pas d'espace en allemand) (p2/d2 Cf, écran 49)
- « Hüllk. » → Hüllkurve, écrit en entier (p2/d2 De, écran 104)
- « Zurücksetzen » (se lit « réinitialiser ») → « Wieder einsetzen » (p3/d1 Be, écran 52)
- « Erledigt: Entfernen. » (ne dit pas quoi) → « Echo von Snare 2 entfernt » (p3/d1 Be, écran 42)
- « Diesen Sound behalten » (ici : mettre en favori ; dans le Guide : valider l'étape) → « Als Favorit merken » (p3/d1 Be, écran 64)
- Velocity → Stärke (le mot que la grille emploie déjà) (p3/d4 Hd, écran 11)

**Polonais (13).**
- générique → un mot polonais (texte français dans l'interface polonaise) (p2/d2 Dd, écran 9)
- przycisku M → le haut-parleur affiché à l'écran (p2/d2 Dd, écran 44)
- Caisse claire 1 → Werbel 1 (p2/d4 Ga, écran 33)
- 808 modernes → Nowoczesne 808 (p2/d4 Ga, écran 43)
- 808 modernes → Nowoczesne 808 (p2/d4 Ga, écran 73)
- na pierwszą ćwierćnutę → na raz (na pierwsze uderzenie) (p2/d4 Gc, écran 15)
- werbel poza ćwierćnutą → werbel poza głównym uderzeniem (p2/d4 Gc, écran 4)
- Fade-in / Fade-out → Narastanie / Wyciszenie (p2/d4 Gc, écran 28)
- Low cut na 120 Hz → Filtr dolnozaporowy 120 Hz (p2/d4 Gc, écran 37)
- „dark techno kick” → un exemple en polonais (p3/d2 Ca, écran 85)
- OTWÓRZ EKRAN USTAWIENIA → OTWÓRZ EKRAN USTAWIEŃ (p3/d3 Eb, écran 48)
- ↑ = oktawa wyżej (Up), ↓ = oktawa niżej (Down) → ↑ = oktawa wyżej, ↓ = oktawa niżej (sans les mots anglais) (p3/d4 Hb, écran 4)
- Oktawa (Down ↓ / Up ↑) → Oktawa (niżej ↓ / wyżej ↑) (p3/d4 Hb, écran 34)

**Arabe (16).**
- Transients → un mot arabe, comme les trois autres choix du menu (p2/d3 Ee, écran 9)
- لوحة → باد (le mot employé partout ailleurs) (p2/d3 Ee, écran 46)
- نموذج الفصل → نموذج التقسيم (le mot de la page d'avant), ou l'inverse (p2/d3 Ee, écran 3)
- Transients → un mot arabe simple (les attaques), comme les trois autres choix (p2/d3 Ef, écran 61)
- « لوحة », « باد », « الباد الحي », « الباد المباشر » pour la même chose → un seul mot (p2/d3 Ef, écran 20)
- « نموذج الفصل » après « نموذج التقسيم » → un seul mot (p2/d3 Ef, écran 2)
- « القطعة B » (B est une partie, « القطعة » est déjà le passage) → « الجزء B » (p2/d3 Ef, écran 46)
- « الغناء · القطعة 1 2 » → un nom qui dit que c'est la copie (p2/d3 Ef, écran 28)
- « يبدأ تسجيلك » pour un bout de chanson → « تبدأ القطعة » (p2/d3 Ef, écran 39)
- مزيج من مسارات أجزاء أخرى → une phrase simple qui dit ce qui a changé (obscur pour un débutant, l'arabe n'est pas faux) (p2/d3 Fb, écran 109)
- تقسيم → فصل (mot de l'écran 2 pour la même chose) (p3/d1 Bb, écran 1)
- الصوت (pour la voix) → الغناء (p3/d1 Bb, écran 18)
- اللوحات → البادات (mot de l'écran 22) (p3/d1 Bb, écran 18)
- Bend, Mod. → des mots arabes (p3/d1 Bb, écran 11)
- Saw, Cutoff, Envelope, Attack, Release → des mots arabes, comme مربّع et مثلث à côté (p3/d1 Bb, écran 38)
- Riser → un mot arabe comme les autres pistes (par exemple « صعود ») (p3/d3 Fd, écran 14)

**Anglais (12).**
- Caisse → Snare (p2/d3 Fa, écran 62)
- Charley → Hi-hat (p2/d3 Fa, écran 62)
- the Remix cell of block A → la colonne s'appelle « Ma chanson préférée » dans le Live (p2/d3 Fa, écran 38)
- Move up / Move down → Move earlier / Move later (la ligne du temps va de gauche à droite) (p2/d4 Hf, écran 33)
- bouton « Muted » alors que la piste joue → « Mute » (p2/d5 Je, écran 111)
- « the Bass track » alors que la piste s'appelle « 808 » → « the 808 track » (p2/d5 Je, écran 108)
- « Whole kit » pour les effets de la batterie → « Effects on the whole kit » (p2/d5 Je, écran 92)
- « the Chorus » alors que la partie ouverte s'appelle « A » → « part A » (p2/d5 Je, écran 48)
- Mon projet 1 → My project 1 (p3/d3 Ee, écran 89)
- Record my melody (piste de basse choisie) → un mot qui dit où va la prise (p3/d3 Ee, écran 8)
- Acid 303 → un nom de piste présent dans « My song » (la piste n'y est pas dans la liste) (p3/d5 Ie, écran 9)
- Undone: the chords → Undone: the energy (p3/d5 Je, écran 107)

**Chinois (7).**
- Pattern (« 底鼓：音色、Pattern、在哪里播放 ») → 节奏型 (p2/d3 Ec, écran 14)
- 自动（Trap） sur le bouton, 自动（按风格） dans le cours et le résultat → le même nom partout (p2/d5 Jb, écran 48)
- 显示它的声音 (titre du panneau) → un nom de panneau, pas l'ordre du bouton (p2/d5 Jb, écran 45)
- Club → 俱乐部 (p3/d5 Ic, écran 43)
- Auto → 自动 (p3/d5 Ic, écran 43)
- Rumble, Stab, Riff → les noms affichés dans l'appli (轰鸣, 和弦, 旋律) (p3/d5 Jc, écran 146)
- espace en trop après « 没有 » → sans espace (p3/d5 Jc, écran 26)

**Japonais (8).**
- Pads live → ライブパッド (p2/d4 Hb, écran 68)
- かけら → パーツ (le mot du titre マイパーツ, pour la même chose) (p2/d5 Ia, écran 49)
- ブロック A → パート A (le mot utilisé dans マイソング et リズム) (p2/d5 Ia, écran 31)
- キャンセル → 元に戻す (le bout est déjà posé) (p2/d5 Ia, écran 52)
- ぼくの番！ → 自分の番！ (« ぼく » fait petit garçon, pas adulte) (p2/d5 Ie, écran 4)
- 「Pads live」 → 「ライブパッド」 (nom que porte cette piste à l'écran 84) (p3/d2 Da, écran 74)
- « Live ページから書き込み。 » pour la courbe カットオフ → rien, ou « ミックス » : je l'ai redessinée dans ミックス (elle existait déjà, son origine première m'est inconnue) (p3/d2 Dd, écran 89)
- コード a « フィルター カットオフ » et « カットオフ » → deux noms qui disent la différence (p3/d2 Dd, écran 7)

## 11. Doutes tranchés

**Appli** : le défaut est réel. **Banc** : l'outil empêche ou fausse. **Juge** : le compte automatique de mission se trompe. **Conduite** : le testeur. « Lu » veut dire lu dans le code, pas rejoué.

### Paquet 2

| Doute | Verdict | Preuve |
|---|---|---|
| d1 Ab, Bd : sélecteur de fichiers vide | **banc**, mais chez un autre siège | Le sélecteur vide se voit chez Be #39-40, pas chez Ab ni chez Bd. |
| d1 Ab : « Spotify et club manquent » | juge, probable | Il ne lit que les fichiers partagés. |
| d1 Bd : mission de synthé | juge | `seat-metrics.py:325-340`. |
| d1 Bd #59-60 : « Compris » sans effet | banc | Il vise le plus petit élément (`ScreenText.kt:538-606`). |
| d1 lot A : « introuvable », « perdu » | selon le geste | Vrais dans les écrans : Aa #12, #33, #65 ; Ab #51 ; Ac #19 ; Ad #26, #29, #37 ; Af #9, #11, #12. Banc (hors du pouce) : Aa #1 ; Ab #2 ; Ac #2, #57 ; Ad #8, #91 ; Ae #1. Conduite : Ab #43. Quatorze autres ne reposent que sur la parole du siège. |
| d1 : volume annoncé différent du fichier | appli, connu T17-83 | déjà au §6 |
| d1 Ac #79, Bb #38 : musique coupée en ouvrant « Plus » | **pas tranché** | cause non trouvée |
| d1 Bb #39 : « Réduire » agrandit ; Ac #36 : REC de la barre de retours | **pas tranché** | vus une fois |
| d2 Cb : « aucune piste de synthé » | juge | Le siège a travaillé sur la 303, que le juge ne lit pas (`seat-metrics.py:330-341`). |
| d2 Cd : « manque : son » | **appli, connu C18-rythme-414** | La basse a bien changé (écran 50) ; `GuideStart.kt:41` ne regarde pas la première piste. |
| d2 Cf : « aucun fichier exporté » | juge et conduite | Trois pistes et un WAV enregistrés (écrans 63, 70), jamais partagés. |
| d2 Da : « structure faite, son manquant » | juge | Il compte des courbes. Reste un défaut d'appli : l'avertissement ne dit pas que des mouvements partent. |
| d2 Db : « 2 pistes, 0 partie » | conduite | Mission « projet vide » faite par l'assistant ; le juge a regardé un autre projet. |
| d2 Df : « L'écoute n'a pas pu démarrer » | banc, très probable | Fichier factice (`MyExports.kt:263-277`). À écouter une fois sur le téléphone. |
| d2 Cc : retour qui mène à l'accueil | **pas tranché** | Le code le fait exprès (`AppRoot.kt:2840-2850`). Compté en gêne ; à dire si c'est voulu. |
| d3 REM-078, notée « non » | **appli, grave neuf** | V2-001 |
| d3 P099 : « Silence de fin 2 s » | banc | Le moteur du banc ignore `exportFinish` (`CommandSink.kt:53`) ; le vrai l'applique (`OfflineRenderer.cpp:169`, lu). |
| d3 P028 : gamme et notes posées | appli, gêne neuve | La phrase n'existe qu'en vue Notes (`PianoRoll.kt:1819`). |
| d3 P120 : « → Pad » | appli, gêne neuve | Fe #64-65 : le pad 16, joué par le rythme, change de son sans un mot. |
| d3 Ec, coupé à 21 gestes | conduite | Cinq écrans identiques de suite ; Ga le remplace. |
| d3 : pad « Voix » non rempli (Ee, Ef, Fe) | juge | Les voix sont sur les pads : Ee écran 121, Ef écrans 54-55, Fe #55. |
| d3 LIV-083 ; « 16 courbes sont prises » ; volume à −∞ | appli, connus | C18-live-133, C18-morceau-08, C18-rythme-187 |
| d3 Ed : crête −0,4 dBTP pour −1 demandé | **pas tranché** | Les WAV sont à −1,2 ; l'encodage M4A est une piste, à mesurer sur un vrai export. |
| d4 Hb : « annuler » efface une boucle | **appli, grave neuf** | V2-003 |
| d4 Ha : retour dans « Accords du morceau » | **appli, grave neuf** | V2-002 |
| d4 Ge, Hd, He : missions « partielles » | juge | Il demande plus que la fiche du siège. |
| d4 Gd (prises), Hf (pistes) | juge, probable | Hf écran 56 : 9 pistes et 11 parties, le juge en compte 2 et 0. |
| d4 Ha MOR-011 ; Hc premier son | **pas tranchés** | MOR-011 est comptée en gêne. |
| d5 Ia : pad « Voix : non » | juge | « Voix · Bout 1 » est sur le pad 1 (écran 46). |
| d5 Ib : premier son en 4 gestes | juge | Trois gestes d'accueil comptés avant Pad Live. |
| d5 Ja : promesse P059 | appli, connu V1-256 | écran 81 |
| d5 TUT-037, TUT-007 : deux sièges se contredisent | appli, sans contradiction | TUT-037 est connu (C18-rythme-390) ; le cours de TUT-007 dépend du style. |
| d5 Jd : −2,0 LU | calcul juste | Morceau à −10 LUFS pour une cible de −8 ; le constat s'affiche sans conseil. |
| d5 Ie : 0 étoile aux défis | banc | Une seconde par geste, un pad à la fois : le rythme demandé est injouable. |
| d5 If #53, #88 : boucle arrêtée seule | **pas tranché** | aucune cause trouvée |

### Paquet 3

| Doute | Verdict | Preuve |
|---|---|---|
| d1 Ae : nombre de fichiers | juge | Trois pistes puis cinq dans Musique (écrans 47, 51) ; il ne lit que le partage. |
| d1 Ae REM-130 : rapport absent | **pas tranché**, banc probable | `MixerScreen.kt:1129` |
| d1 Af : basse absente | juge | Les quatre notes sont dans l'Acid 303 (écrans 110, 112). |
| d1 Bc : export absent | juge | Fichier enregistré (écran 84), pas partagé. |
| d1 Bc : volume pas enregistré sur la boucle (P093) | appli, gêne neuve | #89, écran 90 |
| d1 Bd : « Espacio » n'ouvre pas son réglage | appli, gêne neuve | écrans 66, 67 |
| d1 Ac : vidéo à 37 %, Club à 97 % | banc ; banc probable | La vidéo finit (écran 88) ; la fin du Club n'a pas été vue. |
| d1 Ba SYN-047, 0 piste ; Bd premier son | **pas tranchés** | conduite probable pour les pistes |
| d2 Ca : basse absente | juge | Bons pas, sol et fa une octave plus bas : la consigne ne dit pas l'octave. |
| d2 Cf, Dc : pad « Voix : non » | juge | Il cherche « Voix » en français ; les pads disent « Voce » et « Zang » (`SeatState.kt:52, 62`). |
| d2 Cd, Ce, Dd : une seule piste de synthé | juge | Il veut le même son sur deux pistes. |
| d2 Df : crêtes à 1,0 et 3,3 dBTP | banc | Son moteur n'a pas de limiteur (`BenchEngine.kt:380-400`). À mesurer sur un vrai export. |
| d2 : téléchargement à 0 %, « Annuler » sans effet | banc | `HumanTester.kt:1636-1640` |
| d3, six « en partie » : LIV-001, TUT-115, ACC-117, RYT-084 | appli | LIV-001 : Fb #30, #33 ; TUT-115 : Fc #52 ; ACC-117 : Fe #33, #37 ; RYT-084 est connue (V1-168). |
| d3, six « en partie » : LIV-057, RYT-083 | conduite | Ef n'a joué que l'arrêt ; Ff n'a pas ouvert le dossier. |
| d3 Ea, Ef : boutons hors du pouce | banc | 26 refus, règle des 500 dp (`SeatOptions.kt:240`) |
| d3 Fb : REC lance toute la ligne ; Fe : rapport de bug en français ; Fc : chaîne copiée | **pas tranchés** | Voulu ou non ? Les deux premiers sont comptés en gêne. |
| d4 Hb : « aucune piste de synthé » | juge | Tout est fait sur l'Acid 303. |
| d4 Hc : « manque : rythme » | conduite | Coups décalés puis refaits ; le coup manquant n'a pas été cherché. |
| d4 Gd : effets tenus sans trace | banc | Écran pris doigt levé. Siège rejoué : six fonctions sur six « oui ». L'effet sur le son n'est pas jugé. |
| d4 Hd RYT-004 : coup posé pendant la lecture | **pas tranché** | La page suit la lecture ; le délai est celui du banc. |
| d5 : `incidents-lot.tsv` vide | normal | `sortie-de-siege.py:354-361` n'y met que les gestes groupés et les fichiers mal placés ; il ne lit pas les « incidents-banc: » des rapports. Ceux-ci sont repris au §12. |
| d5 Ic REM-118 : début de plage ignoré | banc | Même cause que P099 ; lu, pas rejoué. |
| d5 Ic : export club « manque » | juge | Écran 75 : niveau club atteint, fichier non partagé. |
| d5 If : 2 pistes au lieu de 7 | juge, probable | écran 67 |
| d5 : TUT-015, TUT-029, TUT-031 | appli | Jd écrans 71-77 ; Je écrans 25-28 et #110-131 |

### Gestes groupés : les notes tiennent-elles ?

**Oui.** Presque tous les testeurs ont envoyé des gestes par paquets, mais la preuve de presque chaque note tombe hors d'un paquet : l'écran a pu être lu avant de continuer. Ce contrôle compare des numéros de gestes ; il ne prouve pas que chaque écran a été lu.

À relire si la note est contestée :
- SYN-003 et SYN-018 (p2/d3 Fd) ; les six notes de p2/d3 Ea, qui avoue des groupes sans dire lesquels ;
- ACC-095 (p2/d4 Hd #11) ; MOR-018 (p2/d5 Id #31) et SYN-055 (p2/d5 If #32) ;
- deux notes de p3/d3, dont la preuve tombe dans un groupe ; la note tenue par p3/d5 Ie #17.

## 12. Incidents du banc

- **Arrêt général : non.** Aucune discussion n'a eu un banc cassé.
- **Siège coupé.** p2/d3 Ec, arrêté à 21 gestes après cinq écrans identiques : c'est la conduite du testeur, pas le banc. Rejoué en entier en Ga (112 gestes) ; seul Ga compte dans les notes.
- **Siège rejoué.** p3/d4 Gd (effets tenus) : le rejeu de 72 gestes remplace le premier.
- **Sélecteur de fichiers vide.** p2/d1 Be, p2/d2 Ca, p2/d4 Gb, p2/d5 Ic, p3/d1 Be, p3/d2 Da, p3/d3 Ec, p3/d5 Id. Connu.
- **Micro refusé dans l'accordeur.** p2/d2 Ca. Connu.
- **Appui long suivi d'un glissé.** Le banc ne sait pas l'enchaîner (`HumanTester.kt:1815`) : MOR-019 et MOR-069 restent sans note.
- **Plafond d'images.** Environ 39 sièges le citent ; les écrans en texte ont pris le relais.
- **Gestes groupés.** 93 rapports sur 122 déclarent des appels groupés, le plus souvent un à cinq gestes relus après coup. Effet réel sur le jeu : p3/d2 Cf #85, p3/d2 Dd #105 (refait), p3/d2 De #11, p3/d3 Ef, p3/d3 Ea #14, p3/d5 Ia #67 à #71 (rien ne s'est appliqué). Verdict sur les notes : §11.
- **`incidents-lot.tsv` vide presque partout.** Rempli seulement en p2/d1/lotA (136 lignes), p3/d3/lotE (12) et p3/d4/lotH (1). Ce n'est pas une preuve d'absence d'incident : `scripts/bench/sortie-de-siege.py:30` ne relève que les fichiers étrangers, les commandes autres que le geste et les gestes joués dans une même commande. Des gestes envoyés en plusieurs appels d'un même message lui échappent ; les incidents déclarés sont dans la ligne « incidents-banc » de chaque `rapport.md`.
- **Auto-test du trieur.** Un rouge de temps au premier passage, 0,2 s de trop, vert ensuite : détail au §3.

## 13. Coût

**Environ 527 $ pour les 120 sièges, et c'est une estimation** : `get_session` ne donne plus de prix. Quatre discussions sur dix ont compté leurs jetons au tarif public : paquet 2 d2 (50 $) et d4 (53 $), paquet 3 d1 (53 $) et d5 (64 $). Les d3 des deux paquets ont pris un tarif trop haut (106 et 107 $) ; ramenés à la seule facture connue de ce tarif (88 $ annoncés, 47,07 $ relevés), ils valent environ 57 $ chacun. Les quatre autres n'ont donné que le résultat de la formule de `PRIX.md` (48 à 49 $). Telles qu'annoncées, les dix sommes font 626 $. Les quatre comptages en jetons sont ajoutés dans `prix.py`, et le point de 88 $ y est corrigé à 47,07 $ : 300 sièges passent de 1 630 $ à environ 1 490 $. Le tri lui-même n'est pas compté.

## 14. Ce qui n'est pas vert

- Les 3 graves neufs, 154 gênes et 281 détails : rien n'est réparé, ce tri ne corrige pas.
- 377 fonctions pas jugées sur 521 touchées en vague 2 ; 346 sur 594 avec la vague 1.
- Les gênes et les détails n'ont pas été rejoués : ils tiennent sur l'écran du siège.
- Un « ? » devant un fichier veut dire que la cause est supposée, pas lue.
- 138 défauts connus retrouvés : aucune réparation n'a été vérifiée ici. 39 n'ont aucune branche trouvée.
- V1-065 est dit corrigé (lot c18t-27), mais il se voit encore quand le Guide est replié : à revoir.
- Deux défauts dits « déjà faits » par leur branche ont été revus par un siège sur le code joué : T17-37 et V1-190. À revérifier sur le code réparé.
- Doutes non tranchés : la liste est au §11 (« pas tranché »).
- À mesurer sur un vrai export, le banc ne peut pas le dire : la crête du M4A (−0,4 dBTP pour −1 demandé) et la durée de « Silence de fin ».
- Le juge du banc se trompe encore : synthé et Acid 303, fichiers non partagés, pads « Voix » dans une autre langue que le français.
- Le coût est une estimation.
- Rejeu nul pour REM-118 (export d'une plage) : rien n'est prouvé dans un sens ni dans l'autre.
- Le seuil de 20 s de `BenchSeparationWaitTest` est très juste : un rouge à 20,2 s, vert ensuite. Cause probable, pas prouvée : la charge de la machine.
