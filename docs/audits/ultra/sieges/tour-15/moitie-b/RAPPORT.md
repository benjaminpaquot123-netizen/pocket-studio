# Tour 15, moitié B (lots D à F) : rapport du banc

Code testé : ec08163f2b6abaa6690c5d5d1780594fdf0cc954 (BenStudio v26). Autotests verts : D, E (2e essai), F. Chaque siège joué par un sous-agent neuf, 3 à la fois au plus.

## Résumé

| Siège | Langue | Niveau, mode | Mission | Buts | Mesure | Tour 12 | Comparaison |
|---|---|---|---|---|---|---|---|
| D a | zh-CN | débutant, simple | tuto-facile | 3/3 | réussie | 3/3 réussie | pareil |
| D b | es | moyen, simple (130 %) | remix-voix | 3/3 | réussie | 3/3 réussie, 3 graves | mieux (1 grave, déjà connu T12-53) |
| D c | it | moyen, pro | boucle-imposée | 3/3 | partielle | 3/3 partielle | pareil |
| E a | nl | débutant motivé, pro | projet-vide | 3/3 | réussie | 3/3 réussie | pareil |
| E b | pl | confirmé, pro, tablette 8 | exports | 3/3 | réussie | 3/3 réussie | pareil |
| E c | tr | curieux, simple | padlive | 3/3 | partielle | 3/3 partielle | pareil |
| F a | id | pro, pro | défi | 3/3 | réussie (3 étoiles) | 3/3 réussie | pareil |
| F b | fr | pro, pro | tuto-pro | 2/3 | partielle (16 chapitres sur 17, sans Bravo) | 2/3 partielle (budget fini au chapitre 14) | mieux (va jusqu'au chapitre 17) |

Buts : 23/24 (tour 12 : 23/24). Défauts neufs : 0 grave, 10 moyens, 35 légers (doublons fusionnés). Le reste est déjà connu dans la base du tri v25.

Remix (D b) : joué jusqu'au bout, 3/3, sans gel ni relance. Seul grave : le projet joue toutes les parties de la chanson coupées (déjà connu T12-53).

## Incidents du banc

- Lot D, essai 1 (17:54 UTC) : le coordinateur a lancé le banc sans ANDROID_HOME (BUILD FAILED, SDK location), 3 sièges sans écran. Essai sauvé hors dépôt, sièges remis à neuf, relancé à 18:10 avec ANDROID_HOME : faute du coordinateur, pas du banc.
- Autotest E, essai 1 : rouge « tampon refusé » (le résumé nommait un autre arbre de code que celui de la fin), 333 tests verts ; il avait tourné en même temps que le banc du lot D. Relancé seul : vert. Règle suivie ensuite : jamais d'autotest pendant un banc.
- Export figé à 100 % (D a, F b) : déjà connu T12-49 ; pour F b, il empêche le Bravo final (but 3 non vu).
- E b : le siège a joué deux gestes dans un seul appel (geste 37), déjà connu T12-47.
- Aucun siège gelé, aucune relance de siège.

## Siège Da (zh-CN, téléphone, 100 %, simple, tuto-facile)
- [moyen] sans-aide — étape « baisser 和弦 » : la consigne courte ne cite que 和弦, il faut aussi baisser 旋律, caché derrière › (écran 149) — « Quand le tuto me fait baisser les faders, la consigne nomme chaque fader à baisser et je les vois tous » — déjà connu T12-06 (et T12-65)
- [moyen] cache — toucher l'accord en pointillé fait apparaître la rangée « 循环 − 8 小节 + 音符 » qui pousse la grille d'environ 96 px, le doigt tombe à vide (écran 72) — « Quand je touche l'accord en pointillé, il se pose, et la grille ne bouge pas sous mon doigt » — neuf
- [léger] texte-faux — consigne « 复制到后面的小节 », bouton « 复制 » (écran 63) — « Quand la consigne nomme un bouton, je vois un bouton qui porte exactement ce nom » — déjà connu T12-15
- [léger] incompris — chapitre 13 (效果) validé par deux « 下一步 » sans rien faire (écran 145) — « Quand j'arrive au chapitre Effets, il ne se termine qu'après que j'ai fait l'action demandée » — neuf
- [léger] sans-aide — le panneau replié affiche « 未收听，已跳过示例。 » au lieu de la consigne (écrans 54, 70, 104-107) — « Quand le panneau du tuto est replié, je vois la consigne en cours » — déjà connu T12-08
- [léger] hors-pouce — rouleau de piano : rangées d'environ 9 px, le reste caché par le panneau du tuto (écran 65) — « Quand le tuto m'envoie au piano roll, je vois des rangées assez hautes pour les toucher, non cachées par le panneau » — neuf
- [léger] texte-coupe — le message « 这里多了 1 下（已划掉） » fait descendre la grille, rangées 3 et 4 coupées (écran 25) — « Quand un message du tuto s'affiche, la grille reste à sa place et entière » — neuf
- [léger] texte-coupe — aide des sections « − / + » coupée derrière le panneau du tuto, « Live » non traduit, sections à 8 小节 alors que le plan dit 16/32 (écran 131) — « Quand j'ouvre l'aide des répétitions, je la lis en entier dans ma langue et les longueurs collent au plan » — neuf
- [léger] texte-coupe — « 音轨 + » coupé au bord droit ; « 镲片 · 这里还有 1 个虚线格子 » coupé sous l'en-tête (écrans 84, 141) — « Quand je regarde les boutons et messages, aucun n'est coupé » — déjà connu T12-27
- [léger] perdu — après « 成功 », la vue passe sans prévenir de 拍手 à 镲片 (cases vides) ; un ancien message reste après la fin du chapitre (écrans 140, 51) — « Quand je réussis une étape, le tuto me dit qu'il change de pad avant de le faire, et l'ancien message disparaît » — neuf
- [léger] mot-faux — « Rumble » non traduit (écran 110) — « Quand je lis le nom du son, il est en chinois (轰鸣) » — neuf
- [léger] mot-faux — définition circulaire « 乐句（乐句）；乐句：一小段反复出现的乐句 » (écran 81) — « Quand je lis la définition de 乐句, elle m'explique le mot sans le répéter » — neuf
- [léger] mot-faux — « 短和弦 » ici, « 短促和弦 » ailleurs (écran 102) — « Quand je lis le nom de ce son, c'est le même mot partout » — neuf
- [léger] mot-faux — « 还有几下需要变轻 » alors qu'il en reste une (écran 36) — « Quand il reste une note à adoucir, le tuto dit « 还有 1 下 » » — neuf
- [léger] mot-faux — fichier « 我的歌曲-歌曲-…m4a », nom « 我的歌曲 » au lieu de « 我的项目 1 » (écran 159) — « Quand j'exporte, le nom proposé est celui de mon projet » — déjà connu T12-77

textes faux (zh-CN) : « 复制 » pour « 复制到后面的小节 » ; « 节奏型 放好了！ » pour une mélodie (écran 93) ; guillemets “” et 「」 mélangés ; « Live » et « Rumble » non traduits ; définition circulaire de 乐句 ; « 短和弦 » / « 短促和弦 » ; « 还有几下 » pour une seule ; « 我的歌曲 » au lieu du nom du projet.
promesses : P063 tenue (écran 2) ; P059 tenue (écrans 11, 23 ; réserves écrans 145 et 149) ; P061 tenue (écran 160).
incidents banc : export figé à 100 % environ 30 s avant le partage (geste 156), déjà connu T12-49.

## Siège Db (es, téléphone, 130 %, simple, remix-voix)
- [grave] incompris (mission impossible) — dans le projet, « ■ la canción » joue toutes les parties coupées au lieu de l'instru réglée sur le Remix ; pas d'interrupteurs de parties sur la page Remix du projet (écrans 36, 54-59) — « Quand je joue la chanson dans mon projet, j'entends l'instru telle que je l'ai réglée (voix coupée) » — déjà connu T12-53
- [moyen] sans-retour — « → Pad » : aucun retour, la voix part sur le pad 2 du Live ; message trouvé après 3 défilements, coupé ; rien dans Ritmo (écrans 15, 40-43) — « Quand je touche « → Pad », un message visible me dit où est la voix et je la trouve sur ce pad » — déjà connu T12-51
- [léger] sans-retour — confirmation « → Pista » coupée en bas du tablero, « OK » coupé (écran 37) — « Quand je touche « → Pista », je lis la confirmation et son OK sans défiler » — déjà connu T12-57
- [moyen] perte-silencieuse — « Cortar la voz en frases » remplace les pads 9 à 14 (Tom medio…Shaker) sans demander (écran 38) — « Quand je découpe la voix en phrases, l'appli me demande avant d'écraser des pads occupés (ou prend des pads libres) » — neuf
- [léger] texte-faux — « Para tocar en Sonidos › Batería » alors qu'en simple l'onglet est « Ritmo » (écran 38) — « Quand un message me donne un chemin, il nomme les onglets de mon mode » — déjà connu T12-86
- [moyen] texte-coupe — titre « Tablero de … » coupé, le tablero couvre l'écran, actions dans environ 150 px, boutons coupés (écrans 13, 26, 39) — « Quand le tablero est ouvert, je lis son titre et je vois toutes ses actions sans défiler » — déjà connu T12-55
- [léger] texte-coupe — « ✂ … » et « Escuchar el trozo … » coupés, pas de forme d'onde, s'ouvre sur la chanson entière (écran 9) — « Quand j'ouvre « Cortar la canción », je lis « ✂ Un trozo » en entier et je vois la forme d'onde du morceau choisi » — déjà connu T12-27 (forme d'onde et partie : à vérifier dans le même lot)
- [moyen] masque — « Tocar con mi canción » caché sous la barre du bas (écran 8) — « Quand la chanson est séparée, je vois « Tocar con mi canción » au-dessus de la barre du bas » — neuf
- [moyen] perte-silencieuse — après un retour, la sélection « Voz · 0:08.5 → 0:24.5 » est perdue (écrans 25, 39) — « Quand je reviens sur le tablero, ma sélection est toujours là » — neuf
- [léger] incompris — piste « Acid 303 » jamais ajoutée dans Mix, libellés « Normal » coupés, pistes de la chanson absentes (écran 44) — « Quand j'ouvre Mix, je ne vois que mes pistes (Voz 1, la chanson) » — déjà connu T12-40
- [léger] mot-faux — « Sonidos › Batería » (doublon de la ligne ci-dessus, compté une fois) — déjà connu T12-86
- [léger] mot-faux — « Voz 2 » sur le pad Live alors que les phrases occupent aussi des pads « Voz » (écran 43) — « Quand je lis les noms des pads voix, chacun se distingue (phrase ou voix entière) » — neuf

textes faux (es) : « Sonidos › Batería » (mode simple : « Ritmo ») ; « Voz 2 » ambigu ; titres et libellés coupés (« Tablero de … », « Ma chanson p… » resté en français, « Normal » coupé).
promesses : P005 tenue (écrans 3, 8 ; mais l'instru ne s'entend pas dans le projet) ; P040 pas vue ; P120 pas tenue (« → Pad » sans retour, pad 2 du Live).
incidents banc : aucun.

## Siège Dc (it, téléphone, 100 %, pro, boucle-imposée)
- [léger] texte-faux — « A · trovati nelle tue note Fa Fa Fa Fa » alors que A contient Do et La m ; même texte sur le bouton « Accordi del brano » (écrans 78, 82, 83) — « Quand j'ouvre « Accordi del brano », je vois les accords que j'ai écrits (Do, La m) » — neuf (même feuille que T12-67, mais dans l'autre sens : la réparation de T12-67 est à revoir)
- [moyen] mauvais-écran — après « Basso », on reste sur Batteria, la nouvelle piste est un onglet coupé (écrans 28-29) — « Quand j'ajoute une piste, elle s'ouvre et est sélectionnée » — déjà connu T12-70
- [moyen] texte-coupe — onglet « Basso rotondo » coupé au bord droit, le toucher ne fait rien ; il faut glisser la rangée (écrans 29-31) — « Quand un onglet de piste est visible, même en partie, le toucher l'ouvre (ou la rangée défile pour le montrer) » — neuf
- [moyen] incompris — toucher le titre « PASSI: KICK » replie la grille et montre « SUONO DEL PAD » (écrans 12, 16) — « Quand je touche le titre de la grille des pas, la grille reste affichée (ou je vois clairement que j'ouvre le son du pad) » — neuf
- [léger] incompris — la prise passe la piste Synth de 1 à 4 battute sans le dire (écrans 57-58) — « Quand j'enregistre, la longueur de boucle ne change pas sans message » — déjà connu T12-68
- [léger] incompris — « Ferma » arrête la prise mais le transport continue (écrans 55-56, banc? temps) — « Quand je touche « Ferma », la prise et la lecture s'arrêtent ensemble » — déjà connu T12-69
- [léger] perdu — en revenant sur la piste, « Accordi » décoché et grille revenue à 1/8 (écrans 60, 65) — « Quand je reviens sur une piste, le mode Accordi et la grille sont comme je les ai laissés » — déjà connu T12-73
- [léger] sans-aide — « Copia sulle battute seguenti » absent (appui long, Pad accordi, menu ⋮) (écrans 67, 71, 72) — « Quand je veux copier un accord sur les mesures suivantes, je trouve « Copia sulle battute seguenti » » — neuf

textes faux (it) : « Fa Fa Fa Fa » (accords faux) ; aucun mot faux relevé.
promesses : P021 tenue (écran 54 ; réserve : boucle passée à 4 battute) ; P022 tenue (écrans 45, 46, 81) ; P058 tenue en partie (accords posés, mais « Copia sulle battute seguenti » introuvable).
incidents banc : aucun.

## Siège Ea (nl, téléphone, 100 %, pro, projet-vide)
- [moyen] cache — la barre « Gids » couvre la grille VAKJES, il faut défiler (écrans 6, 13) — « Quand je suis sur la batterie, je vois les 16 cases entières au-dessus de la barre du guide » — déjà connu T12-18
- [moyen] incompris — toucher « VAKJES: SNARE » replie la grille, panneau « GELUID VAN DE PAD » (écrans 10, 12) — même phrase que Dc « PASSI: KICK » — neuf (doublon de Dc, compté une fois)
- [moyen] hors-pouce — « + Spoor » hors écran, il faut glisser les onglets à chaque fois ; aucun « + » visible dans Mijn nummer (écrans 19, 36, 43) — « Quand je veux ajouter une piste, je vois « + Spoor » sans glisser » — neuf
- [léger] incompris — « ↗ Een Acid 303-lijn genereren » ouvre un choix de son, puis « Schrijf een lijn voor me » ne change rien de visible (écrans 22, 24) — « Quand je touche « générer une ligne Acid », une ligne est écrite et je la vois » — neuf
- [léger] texte-faux — Delen annonce le niveau streaming (−14 LUFS), le résultat dit « vrij zacht » et en Pro « −16,4 LUFS … Doel: geen (Doelvolume uit) » (écrans 64, 71, banc? son) — « Quand je partage pour le streaming, le volume visé est appliqué et annoncé pareil » — neuf
- [léger] texte-faux — 2 s de silence de fin demandés, « Duur: 2 min 8 s » inchangée (écran 87, banc? son, P099) — « Quand j'ajoute 2 s de silence à la fin, la durée du fichier grandit de 2 s » — neuf
- [léger] incompris — champ « Mijn nummer » au lieu de « Mijn project 1 », fichiers nommés différemment en simple et en Pro (écran 64) — « Quand j'exporte, le nom proposé est celui de mon projet » — déjà connu T12-77
- [léger] mot-faux — « Akkoorden van het nummer A C  Am  Am » (espaces doubles, « A » collé) (écran 52) — « Quand je lis les accords du morceau, je vois la partie puis ses accords, bien espacés » — neuf

textes faux (nl) : « A C  Am  Am » mal espacé ; « Mijn nummer » au lieu du nom du projet ; « vrij zacht » contre le niveau streaming annoncé.
promesses : P022 tenue (écrans 60-62) ; P099 non tenue (silence de fin sans effet sur la durée) ; P104 tenue (écran 71).
incidents banc : aucun.

## Siège Eb (pl, tablette 8, 100 %, pro, exports)
- [moyen] incompris — « Cofnij » après un changement de cible : se grise, « Klub » reste, le guide passe de 31 % à 27 % ; « Ponów » alterne Streaming et Klub (écrans 33-36) — « Quand j'annule le changement de cible, l'ancienne cible revient et je vois ce qui a été annulé » — neuf
- [léger] texte-faux — l'aide « ? » dit « Club (−8 LUFS) », le bouton dit « Klub » (écran 26) — « Quand je lis l'aide du volume visé, elle nomme les boutons comme à l'écran » — neuf
- [léger] texte-faux — « Streaming : » avec espace avant les deux-points ; Auto et Wył. pas expliqués (écran 12) — « Quand je lis les cibles, la ponctuation est polonaise et chaque cible a sa ligne d'explication » — déjà connu T12-26 (espace) ; Auto et Wył. sans explication : neuf, rattaché à la même ligne
- [léger] incompris — Miks propose 6 cibles, l'export 4 ; « Apple Music » n'apparaît que si le projet l'a déjà (écran 56) — « Quand je choisis une cible, je vois la même liste dans Miks et dans l'export » — neuf
- [léger] rien — « twój utwór ma −28,6 LUFS » reste figé pendant la lecture (écrans 30-31, banc? son, P096) — « Quand je joue avec la cible Klub, le volume affiché bouge et monte vers −8 » — neuf (à trancher banc / appli)
- [léger] texte-faux — « szczyt — dBTP » sans valeur, « Głośność: −14,0 » sans « LUFS » (écran 11) — « Quand je regarde une cible, je vois son pic en chiffres et l'unité LUFS » — déjà connu T12-79
- [léger] incompris — deux paires « Automatyzuj » / « Co gra » sur le même écran (écran 24) — « Quand j'ouvre ce réglage, je vois une seule paire de commandes » — neuf
- [léger] sans-aide — dans Moje pliki, seul « Udostępnij » est proposé (pas écouter ni supprimer) (écrans 41, 57) — « Quand j'ouvre Moje pliki, je peux écouter ou supprimer un fichier » — neuf
- [léger] mot-faux — « Fade-out » au lieu de « Wyciszenie » (écran 46) — « Quand je lis le réglage de fin, il est en polonais » — neuf
- [léger] mot-faux — « Club » au lieu de « Klub » (écran 26 ; doublon de la 2e ligne, compté une fois) — neuf

textes faux (pl) : « Club » pour « Klub » ; « Streaming : » (espace) ; « Fade-out » ; « szczyt — dBTP » ; « Głośność: −14,0 » sans unité ; Auto et Wył. non expliqués.
promesses : P096 tenue (écrans 19, 30 ; réserve : compteur figé en lecture) ; P104 tenue (écrans 7, 19) ; P105 tenue (écrans 20, 22, 43, 57).
incidents banc : suffixe « · 1 » / « · 2 » du titre de partage = compteur du banc (geste 6) ; « Son : export » reste affiché sur Moje pliki (geste 57) ; le siège a enchaîné deux gestes dans un seul appel et utilisé des outils hors human-act (geste 37), déjà connu T12-47.

## Siège Ec (tr, téléphone, 100 %, simple, padlive)
- [léger] cache — le message jaune « Kaydın bir Live bloğunda… » s'écrit par-dessus les noms des pads de la 4e rangée (écran 40) — « Quand un message s'affiche dans Pad Live, il ne couvre aucun nom de pad » — neuf
- [léger] texte-faux — le message dit « Daha fazla › Bloklar », le bouton s'appelle « Diğer » (écrans 40-41) — « Quand un message me donne un chemin, il nomme le vrai bouton » — déjà connu T12-86
- [léger] texte-faux — piste « Pads live » non traduite (écrans 21, 42) — « Quand je lis le nom de la piste de ma prise, il est en turc » — déjà connu T12-26
- [moyen] rien — toucher la carte Pad Live coupée en bas de l'accueil ne fait rien, il faut défiler puis retoucher (écrans 3-4) — « Quand je touche la carte Pad Live de l'accueil, Pad Live s'ouvre » — déjà connu T12-85
- [léger] perdu — 8 frappes rapides sur Clap = 5 sons (Korna 2 sur 4, Hi-hat 3 sur 4) (écrans 10, 37, banc? son) — « Quand je tape 8 fois vite sur un pad, j'entends 8 sons » — neuf (à trancher banc / appli)
- [léger] mot-faux — « padler » ici, « pad'ler » ailleurs (écran 2) — « Quand je lis le mot pad au pluriel, il s'écrit pareil partout » — neuf
- [léger] mot-faux — « Şarkını hazırlıyorum… » pour le partage d'une performance (écran 31) — « Quand je partage ma performance, le message parle de ma performance » — neuf

textes faux (tr) : « Daha fazla » au lieu de « Diğer » ; « Pads live » non traduit ; « padler » / « pad'ler » ; « Şarkını » au lieu de « Performansını ».
promesses : P006 tenue (écrans 6-8) ; P066 tenue (écran 12) ; P067 tenue (écrans 21, 26, 30-32, 42).
incidents banc : aucun.

## Totaux lots D et E (neufs)
Par ligne : 0 grave, 9 moyens, 27 légers. Doublons fusionnés (« VAKJES » = « PASSI », « Club » mot-faux = aide « Club ») : 0 grave neuf, 8 moyens neufs, 26 légers neufs.

## Siège Fa (id, téléphone, 100 %, pro, defi)
- [moyen] incompris — après un « Paket », le défi garde ses pads cibles (A2, A5, puis B5) devenus des pads « loop » : les taper lance des boucles et le transport (écrans 11, 14-15, 27) — « Quand je charge un Paket puis lance un défi, il ne me demande que des pads à frapper, et les taper joue un coup » — neuf
- [léger] texte-faux — l'aide du défi dit qu'il joue sur les pads « pukul », alors qu'il peut viser un pad « loop » (écrans 20, 27 ; même cause que la ligne du dessus) — « Quand je lis l'aide du défi, elle dit vrai sur les pads qu'il me fera taper » — neuf
- [léger] texte-faux — pad B4 nommé « Doublure », mot français dans l'appli en indonésien (écrans 24, 28) — « Quand je lis le nom du pad B4, il est en indonésien (Lapisan) » — déjà connu T12-25
- [léger] incompris — pendant le défi, la grille des pads change de taille et de place selon l'état du panneau (y 235, 240, 220, 267), le doigt tombe à côté (écrans 3, 6, 17, 23) — « Quand je joue un défi, les pads restent à la même place sous mon doigt » — neuf (proche de T12-82, mais là c'est la taille des pads, pas leur déplacement)
- [léger] incompris — l'en-tête dit 125 BPM, le défi joue à 120 sans l'écrire (seul un rond jaune sans chiffre) (écran 30) — « Quand le défi a son propre tempo, je le lis en chiffres à l'écran » — neuf
- [léger] mot-faux — « Doublure » (doublon de la 3e ligne, compté une fois) — déjà connu T12-25

textes faux (id) : « Doublure » non traduit (Lapisan ou Dobel) ; aide du défi « pad pukul » fausse quand la cible est un pad « loop ».
promesses : P008 tenue (écran 6 : « Sempurna! 4 dari 4. », 3 étoiles) ; P064 tenue (écrans 11, 18, 25, 27-28 ; réserve : le défi vise ensuite des pads « loop »).
incidents banc : aucun. (Hésitations seules, non comptées : carte « Tantangan » coupée sur l'accueil, proche de T12-85 ; bouton « Paket » en icône sans mot, déjà T12-84.)

## Siège Fb (fr, téléphone, 100 %, pro, tuto-pro)
- [moyen] rien — « Y aller » replie seulement le panneau, on reste sur la mesure 2 alors que les cases 8 et 10 à adoucir sont sur la mesure 1 (écran 45) — « Quand je touche « Y aller », la vue passe à la mesure où restent les cases à faire » — neuf
- [léger] texte-faux — « Il reste à adoucir les coups des cases 8, 10 » ne dit pas la mesure, alors qu'on est sur la mesure 2 et que c'est la 1 (écran 45) — « Quand le tuto me dit quelles cases il reste, il nomme leur mesure » — neuf
- [léger] texte-faux — consigne « crée la piste Mélodie (un « Supersaw ») », piste créée « Mélodie Pluck » (écran 145) — « Quand le tuto annonce un son, la piste créée porte ce son » — déjà connu T12-66
- [léger] texte-faux — l'aide redemande de baisser « Accords » alors qu'il est déjà à −4,9 dB, elle ne passe pas à « Mélodie » (écran 229) — « Quand j'ai baissé Accords, l'aide passe au fader suivant » — déjà connu T12-65 (et T12-06)
- [léger] texte-faux — chapitre 4 marqué « Fait » mais le texte demande encore d'écouter l'exemple, pas de « Bravo, chapitre fini » (écran 101) — « Quand un chapitre est fait, je vois « Bravo, chapitre fini » et plus de consigne » — déjà connu T12-66 (et T12-11)
- [léger] texte-faux — chap. 5 dit « Pompe » déjà sur la tranche Basse ; la Basse a Distorsion, OTT, EQ, et le chap. 6 demande de l'ajouter (écran 132) — « Quand le tuto dit qu'un effet est déjà là, je le vois sur la tranche » — déjà connu T12-66
- [léger] texte-faux — la consigne dit « Doux » ≈ 35 %, « Doux » donne 20 % (écran 39) — « Quand je choisis « Doux », j'obtiens la valeur que le tuto annonce » — neuf
- [léger] cache — titre « Cymbale · Encore 4 cases en pointillé ici » à moitié caché sous les onglets des pistes (écran 88) — « Quand le tuto m'affiche le titre de la grille, je le lis en entier » — neuf (même défaut que Da « 镲片 · … » du lot D, classé là sous T12-27 ; T12-27 parle de mots coupés à la ligne, pas d'un titre caché)
- [léger] incompris — « Coupure d'au moins 15 » sans unité alors que le curseur est en Hz (écran 124) — « Quand le tuto me donne une valeur, il dit son unité » — déjà connu T12-26
- [léger] cache — « Exemple passé sans l'écouter » passe devant la consigne « À toi », cachée derrière « Lire la suite » (écran 19) — « Quand une étape commence, je lis d'abord sa consigne » — déjà connu T12-08 (et T12-10)
- [léger] mot-faux — « mesure 1 : 8, 10; mesure 2 » : point-virgule sans espace (écran 36) — « Quand je lis la liste des cases, la ponctuation est française (« 10 ; mesure 2 ») » — neuf
- [léger] mot-faux — « Écrêteur doux » alors que le chapitre 2 dit « clipper » (écran 211) — « Quand je lis le nom de cet effet, c'est le même mot dans tout le tuto » — neuf
- [léger] mot-faux — « pad de percussion » au lieu de « pad « Rim » » (écran 77) — « Quand le tuto me nomme un pad, il donne le nom écrit sur le pad » — neuf

textes faux (fr) : « Supersaw » / « Mélodie Pluck » ; « Pompe » annoncée absente ; « Doux » 35 % / 20 % ; « Coupure d'au moins 15 » sans unité ; « 10; » sans espace ; « Écrêteur doux » / « clipper » ; « pad de percussion » pour « Rim » ; aide sans nom de mesure ; aide bloquée sur « Accords ».
promesses : P056 tenue (écran 17) ; P059 tenue (écrans 11, 16, 56, 113 ; réserve chapitre 4 écran 101) ; P061 pas vue (export bloqué à 100 %, pas de Bravo final, écran 247).
incidents banc : export figé à 100 % (partage M4A geste 241, puis « Créer le fichier » 45 s écrans 246-247), budget de gestes fini sans le Bravo du chapitre 17 : déjà connu T12-49 (même tableau que Aa, Ab, Da : figé à 100 %, à trancher banc / appli). (Hésitations seules, non comptées : courbe cachée sous le panneau écran 222, déjà T12-62 ; choix de la mesure 1 caché sous le panneau écran 45.)

## Totaux lot F (neufs)
Par ligne et doublons fusionnés (« Doublure » mot-faux = défaut, déjà connu) : 0 grave neuf, 2 moyens neufs, 9 légers neufs.
