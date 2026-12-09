# Tour 15, moitié 1 (lots A à C) : rapport de lot

Code testé : commit `ec08163f2` (voir `lot*/code-teste.tsv`), joué par des sous-agents neufs. Même répartition des sièges qu'au tour 12, pour comparer.
Rôle : banc + coordinateur de sièges. Pas de tri ni de correction ici.
Gravités (vocabulaire des sièges) : `bloquant` / `grave` (mission impossible), `contourne-N` (contourné en N gestes de plus, compté « moyen »), `finition`.
Chaque défaut porte « déjà connu T12-xx » (identifiants de `BASE.md`, branche `eq/tri-v25`) ou « neuf ».
`banc?` = le siège soupçonne le banc (temps, son, clavier), à vérifier au tri.

## Synthèse

| Siège | Langue | Niveau | Mode | Mission | Buts tour 15 | Buts tour 12 |
|---|---|---|---|---|---|---|
| Aa | fr | 0 | simple | premier-morceau | 3/3 (son, partie, partage) | 3/3 |
| Ab | ja | 1 | simple | tuto-facile | 3/3 (chap. 1, chap. 3, bravo) | 3/3 |
| Ac | ar (130 %) | 0 | simple | simple | 3/3 (son, partie, jamais-pro) | 3/3 |
| Ba | de | 2 | pro | mon-morceau | 3/3 (son, mélodie, structure) | 3/3 |
| Bb | hi | 1 | simple | voix | 3/3 (prise, écoute, garde) | 3/3 |
| Bc | pt-BR (tablette 8) | 3 | pro | synthe | 3/3 selon le siège ; `seat-metrics` : partielle (voir incidents) | 3/3 |
| Ca | ko | 3 | pro | tuto-pro | 1/3 (chap. 1 oui ; chap. 3 et bravo non : siège fermé par le banc au geste 53) | 1/3 (fermé à l'écran 56) |
| Cb | en | 4 | pro | pistes-separees | 3/3 (fichiers, format, durée) ; `seat-metrics` : non (voir incidents) | 3/3 |

Totaux : 8 sièges joués, buts 22/24 (tour 12 : 22/24, mêmes sièges en échec), langues fr, ja, ar, de, hi, pt-BR, ko, en.
Défauts relevés : 0 grave / 12 moyens (contourne) / 49 finitions (tour 12 : 0 / 15 / 35).
Défauts neufs : 0 grave / 4 moyens (Aa « Créer et écouter » coupé, Ba menu Fill/Break absent de Teile, Bb « ? » sous l'en-tête, Bc « Aleatório » sans Annuler) / 27 finitions.
Défauts du tour 12 encore vus : T12-01, 02, 03, 04, 06, 09, 10, 11, 13, 14, 15, 18, 21, 22, 23, 24, 25, 26, 27, 28, 29, 33, 34, 35, 36, 37, 39, 40, 41, 44, 49.

## Aa : fr, niveau 0, simple, premier-morceau

Buts : son oui, partie oui, partage oui (premier partage au geste 21, vidéo partagée).
Promesses : P046 tenue (3:12, écran 8/13) ; P039 marquée tenue par le siège, mais « Tout est fait… » n'apparaît jamais et le partage M4A reste bloqué à 100 % (déjà connu T12-04) ; P027 non tenue, pas de ⤴ (déjà connu T12-03).

Défauts :
- contourne-3 (`banc?: temps`), déjà connu T12-01 : un retour arrière pendant le partage le fige à 46 %, puis il disparaît sans rien dire. Acceptation : « après un retour arrière, je retrouve mon partage en cours ou un message clair qu'il a été arrêté ».
- contourne-3 (`banc?: temps`), déjà connu T12-02 : « Annuler » (écran 42) laisse « déjà en cours · 100 % » et les boutons grisés. Acceptation : « quand je touche Annuler, le partage s'arrête et je reviens à l'écran d'avant ».
- contourne-6 (`banc?: temps`), déjà connu T12-49 : partage bloqué à 100 % plus de 6 minutes, deux fois. Acceptation : « un partage finit en temps raisonnable, sans rester figé à 100 % ».
- finition, neuf : « Jouer depuis… » affiche « Intro Refrain : ensuite » et le son reste sur A. Acceptation : « quand je choisis une partie dans “Jouer depuis…”, le texte la nomme et la lecture part de cette partie ».
- finition, neuf : l'ordre des parties montre trois Refrains, et le Couplet n'arrive qu'en 7e. Acceptation : « l'ordre des parties d'un morceau neuf suit une forme lisible (intro, couplet, refrain…) ».
- contourne-1, neuf : « Créer et écouter » est coupé en bas de l'écran 6. Acceptation : « je vois le bouton “Créer et écouter” en entier sans faire défiler ».
- finition, neuf : après « La suite », « Auto (style) / Désactivée » s'affiche sans titre. Acceptation : « chaque réglage montre son nom à côté de sa valeur ».
- finition, neuf (voisin de T12-79) : « Volume : −7,0 » sans unité, avec les mots Streaming et Club non expliqués. Acceptation : « en Mode simple, le volume se dit avec son unité et sans mot de pro, ou avec un mot d'explication ».

Textes faux (fr) : « −7,0 » sans unité.
Incidents banc : le siège a lu `screen-8-grille.png` et passé `ls` et `cat` dans son dossier (consigne « human-act seulement » pas tout à fait tenue, comme T12-47) ; export M4A environ 370 s ; vidéo environ 6 min alors que l'appli annonce « moins d'une minute » (T12-49).

## Ab : ja, niveau 1, simple, tuto-facile

Buts : chap. 1 oui, chap. 3 oui, bravo oui (tuto Techno Facile, 15 chapitres sur 15, environ 167 gestes).
Promesses : P059, P061 et P063 tenues (réserve sur P059, voir T12-11).

Défauts :
- contourne-1, déjà connu T12-06 : l'indice reste sur « コード » tant qu'on ne rouvre pas le panneau. Acceptation : « la consigne suit l'étape où je suis, et ce qu'elle nomme est visible ».
- finition, neuf : l'indice de vérification s'affiche avant la consigne, qui est repliée sous « 続きを読む ». Acceptation : « je lis la consigne de l'étape avant son indice, sans rien déplier ».
- finition, déjà connu T12-15 : bouton « コピー », consigne « 次の小節にコピー ». Acceptation : « le bouton porte le nom que la consigne lui donne ».
- finition (P059), déjà connu T12-11 : l'ancien message « écoute l'exemple » reste et 章クリア n'apparaît pas aux chapitres 4, 8 et 13. Acceptation : « à la fin d'un chapitre, je vois un bouton pour passer au suivant, et l'ancien message s'en va ».
- finition, neuf : la grille du kick saute de 50 px quand la ligne d'aide apparaît. Acceptation : « la grille reste en place quand une ligne d'aide apparaît ».
- finition, déjà connu T12-27 : « かん/たん » coupé sur deux lignes. Acceptation : « aucun mot coupé en deux à la ligne ».
- finition, neuf (voisin de T12-27) : « オープンハ-イハット » coupé par un tiret. Acceptation : « aucun nom coupé par un tiret ajouté ».
- finition, déjà connu T12-26 : deux définitions pour un même mot (スタブ et d'autres) ; deux noms pour le morceau. Acceptation : « chaque mot n'est défini qu'une fois et le morceau n'a qu'un nom ».
- finition, neuf : la consigne du partage est très longue et pleine de mots de pro. Acceptation : « en Mode simple, la consigne du partage tient en deux phrases sans mot de pro ».

Textes faux (ja) : « 丸で囲まれている » alors que le contour est pointillé ; « パートイントロを作る » ; « 赤い× » alors que c'est un trait barré (取り消し線).
Incident banc : export M4A à 100 % environ 55 s (T12-49).

## Ac : ar, niveau 0, police 130 %, simple, mission simple

Buts : son oui, partie oui, jamais-pro oui (toujours en Mode simple, 39 gestes).
Promesses : P025 non tenue (5 onglets, dont المكس : déjà connu T12-23) ; P019 tenue ; P015 non tenue (« 5 تبويبات » et mots pro : déjà connu T12-24).

Défauts :
- finition, déjà connu T12-23 : onglet المكس en Mode simple. Acceptation : « en Mode simple, je vois 4 onglets, sans mixage ».
- finition, déjà connu T12-24 : « 5 تبويبات » alors que le dessin montre 4 points. Acceptation : « les textes du Mode simple n'ont ni nombre faux ni mot de pro ».
- finition, déjà connu T12-18 : boutons des pads coupés par la barre المرشد (police 130 %). Acceptation : « je vois tout l'écran au-dessus de la barre du Guide, même en police 130 % ».
- finition, déjà connu T12-25 : noms français « Sélection », « Piano à queue ». Acceptation : « les noms de sons et de sélections sont dans ma langue ».
- finition, déjà connu T12-28 : « FX / L 30 / R 45 », mots de pro et ordre gauche/droite mêlé en arabe. Acceptation : « les réglages gauche/droite se lisent dans le bon ordre, aussi de droite à gauche ».
- finition, neuf : « ↺ إعادة الكل » remet tout à zéro sans confirmation. Acceptation : « tout remettre à zéro me demande confirmation ou se défait d'un geste ».
- finition, neuf : la visite dit que أغنيتي montre les parties, mais l'écran montre les pistes, et ⋮ est en bas. Acceptation : « la visite décrit ce que l'écran montre vraiment ».
- finition, déjà connu T12-40 : piste « Acid 303 » inconnue. Acceptation : « je ne vois que les pistes que j'ai, ou je comprends d'où elles viennent ».
- finition, déjà connu T12-29 : nouvelle partie nommée « N ». Acceptation : « une nouvelle partie porte un nom lisible ».

Textes faux (ar) : Sélection, Piano à queue, Morceau ; « −27 » ; « المستوى: −12.0 » sans unité.
Incidents banc : l'écran 7 est vide en texte ; le toucher « التالي » a ouvert la feuille de notes du banc « اكتب ملاحظة » (avec « Morceau » en français), et l'assistant est passé de 2/11 à la fin.

## Ba : de, niveau 2, pro, mon-morceau

Buts : son oui (Lead → « Rechteck-Lead »), mélodie oui, structure oui (Fill, Break, Build-up ajoutés).
Promesses : P030 pas vue telle quelle (dans les faits le morceau Deep House a drums, basse, accords et un Lead de 6 notes) ; P034 tenue (un toucher, bandeau « Neuer Sound » avec Abbrechen) ; P037 tenue avec réserves (voir défauts).

Défauts :
- contourne-3, déjà connu T12-18 : la grille des notes est presque toute sous le Guide, il faut faire défiler ; dans « Build-up 2 », « 0 Noten » sans dire où est la mélodie. Acceptation : « je vois la grille des notes entière au-dessus du Guide, et une partie vide me dit où sont les notes ».
- contourne-2, neuf (P037) : dans l'onglet « Teile », l'appui long sur une partie ne fait que déplier les « Stücke » ; le menu Fill / Break / Build-up n'existe qu'en Timeline. Acceptation : « l'appui long sur une partie ouvre le même menu dans Teile et dans la Timeline ».
- finition, neuf (P037) : après « Fill am Ende » puis « Break danach », le Break s'insère entre Intro 2 et son Fill, et le plan ne montre aucun Fill. Acceptation : « un Fill ajouté reste à la fin de sa partie, avant le Break ajouté après, et le plan le montre ».
- finition, neuf (P037) : « Build-up davor » est grisé sur la première partie sans explication. Acceptation : « un bouton grisé me dit pourquoi ».
- finition, neuf : « Ghost-Bass » s'allume sans effet visible ni explication. Acceptation : « quand j'active Ghost-Bass, je vois ce qu'il fait ou un mot me l'explique ».
- finition (`banc?: temps`), déjà connu T12-21 : le bandeau « Erledigt … Abbrechen » couvre le nom du projet et ▶ même après un aller-retour à l'accueil. Acceptation : « après Continuer ou une sortie, l'ancien bandeau “Fait” ne revient pas ».
- finition, déjà connu T12-25 : noms français « Sélection House », « Voix découpées », repris sur les pistes. Acceptation : « les noms de sons et de pistes sont dans ma langue ».

Textes faux (de) : « Akai MPC60 · 1 Sounds » ; « Sélection House » ; « Voix découpées » ; « Komplett etwa 3 Min. 10 ».

## Bb : hi, niveau 1, simple, voix

Buts : prise oui, écoute oui, garde oui.
Promesses : P007 tenue (prise calée de la mesure 1 à la mesure 12) ; P052 tenue ; P111 tenue (décompte d'une mesure, la suite 2-3-4 pas vue).

Défauts :
- contourne-2, neuf : le « ? » de la piste est à moitié caché sous l'en-tête fixe et ne répond qu'après avoir remonté la page. Acceptation : « le “?” de la piste est entier et répond du premier coup ».
- finition, déjà connu T12-37 (P007) : un retour arrière en pleine prise revient à la liste sans message, et la prise continue sans que rien ne le montre. Acceptation : « si je quitte pendant l'enregistrement, l'appli me prévient ou l'arrête ».
- finition, déjà connu T12-39 (P052) : sur « मेरी आवाज़ », le conseil parle d'une grille absente et passe par-dessus l'avis sur les écouteurs. Acceptation : « l'aide de l'écran voix parle de ce que je vois ».
- finition, neuf : après « रोको » sur « अकेला सुनो », l'intro continue en boucle et le morceau ne reprend pas. Acceptation : « arrêter l'écoute en solo rend le morceau entier, ou arrête tout ».
- finition, neuf (voisin de T12-76) : ma prise s'appelle « ऑडियो 1 », juste sous une piste « वोकल्स » qui n'est pas la mienne. Acceptation : « ma piste de voix porte un nom de voix, distinct des pistes du style ».

Textes faux (hi) : « टेक » (attendu रिकॉर्डिंग) ; « काउंट-इन » (attendu गिनती) ; « ट्रैक खोलें » au vouvoiement, alors que le reste de l'appli tutoie.

## Bc : pt-BR, niveau 3, tablette 8 pouces, pro, synthe

Buts : son oui (Supersaw, écran 9), règle oui (coupure 515 Hz, écrans 12-13), garde oui (« Saw Escura Bia », écran 29). `seat-metrics` dit « partielle » (0 piste de synthé jouée) : écart de verdict, voir incidents (T12-88).
Promesses : P090 tenue (rien à télécharger ; la phrase « sem internet » pas vue) ; P086 non tenue (le son est bien dans Favoritos, même dans un nouveau projet, mais le texte promis ne s'affiche pas) ; P020 tenue (↶ rend le réglage après « Aleatório »).

Défauts :
- contourne-1, neuf (P020) : « Aleatório » écrase tout le réglage sans toast « Cancelar », et la liste saute sur Baixos ; seul ↶ répare. Acceptation : « après Aleatório, un toast me propose Annuler, comme au choix d'un son ».
- contourne-1 (`banc?: clavier`), déjà connu T12-36 : après ✕ dans le champ du nom, plus de curseur. Acceptation : « après ✕ dans le champ du nom, je peux taper tout de suite ».
- finition, déjà connu T12-35 (P086) : « Toque em ☆ » mais aucune ☆ sur les sons. Acceptation : « je peux mettre un son en favori d'une étoile ☆ ».
- finition, neuf (P086) : « Som guardado nos seus favoritos » ne dit ni où le retrouver ni pour quels projets. Acceptation : « le message dit que le son est dans “Trocar o som” › Favoritos, pour tous les projets ».
- finition, déjà connu T12-22 : le toast « Som novo … Cancelar » couvre « Minha primeira batida · Salvo » (écrans 9 et 46). Acceptation : « le bandeau d'un son neuf ne cache jamais la barre du haut ».
- finition, déjà connu T12-33 et T12-34 : en réglant « Ressonância », le panneau défile tout seul vers la liste Baixos. Acceptation : « le panneau reste sur les réglages tant que je règle, et la liste s'ouvre sur la famille du son ».
- finition, neuf (voisin de T12-76) : le nom de la piste change d'un écran à l'autre (« Supersaw Synth », « Supersaw Saw Escura Bia », « Som de: Synth », « Ficha: Supersaw »). Acceptation : « ma piste garde un seul nom partout ».
- finition, neuf (voisin de T12-27) : la ligne d'aide du haut est coupée (« “Guardar este som” o salva… », « Renomear “Saw Escura Bia” »). Acceptation : « je lis la ligne d'aide en entier ».
- finition, neuf (P020) : HISTÓRICO dit « Nada ainda » après trois changements. Acceptation : « l'historique liste mes changements ».

Textes faux (pt-BR) : « favoritos » sans dire « biblioteca » ; « Som de: Synth » au lieu du nom du son.

## Ca : ko, niveau 3, pro, tuto-pro

Buts : chap. 1 oui ; chap. 3 non, bravo non. Le banc a fermé le siège au geste 53 sur 250, au milieu du 3e chapitre, après 5 écrans identiques : le siège touchait l'ancienne place du ✕ de la fenêtre « 히트 8 », qui s'était décalée (même scénario qu'au tour 12, écran 56). Pas de relance (ce n'est pas un gel de l'appli, et le tour 12 n'avait pas relancé non plus) ; le chef décide s'il faut rejouer le tuto Pro. `seat-metrics` : partielle, 7 étapes et 2 chapitres sur 17, sans Bravo.
Promesses : P056 tenue (écran 24, compresseur de la piste non vérifié) ; P059 tenue (écran 13) ; P062 tenue (écran 16).
Hésitations (le tuto compte toute hésitation comme défaut) : quoi faire après les 2 cases du kick (écran 28) ; ghost notes à 35 % (écran 34) ; ✕ de « 히트 8 » introuvable (écran 53).

Défauts :
- contourne-1, déjà connu T12-09 : après les 2 cases du kick, seul « 1/2 » dans l'en-tête ; il faut deviner « 2마디로 바꾸기 ». Acceptation : « après la dernière case, le tuto me dit la suite de l'étape ».
- contourne-15, déjà connu T12-10 : les ghost notes se posent à 100 % ; l'appui long puis « 부드럽게 » n'est expliqué qu'à la fin (écran 44). Acceptation : « les cases des notes douces se posent déjà douces, ou la consigne me le dit avant que je tape ».
- finition, neuf : la fenêtre de réglage de « 히트 8 » s'ouvre environ 30 px plus à droite que celle de « 히트 3 », bord droit hors de l'écran, ✕ déplacé. Acceptation : « la fenêtre de réglage d'une frappe s'ouvre toujours au même endroit, entière dans l'écran ».
- finition, déjà connu T12-13 : un mauvais tempo (140 au lieu de 174) ne donne aucun message ; la carte se replie sur la consigne. Acceptation : « si je me trompe, le tuto me dit quoi faire ».
- finition (`banc?: son`), déjà connu T12-14 : « 예시 듣기 » allume « 실행 취소 » et renomme le pad « 스튜디오 킥 FX » en « 킥 FX ». Acceptation : « écouter l'exemple ne change rien à mon morceau ».
- finition, neuf : le style annonce « Drum & bass 174 BPM » mais le projet démarre à 120 (le tuto en fait un exercice, mais c'est surprenant). Acceptation : « le tempo annoncé sur le bouton du style est celui du projet, ou le bouton ne l'annonce pas ».

Textes faux (ko) : « two-step » au lieu de « 투스텝 » (écran 26, déjà vu au tour 12) ; neuf : « 직접 할게요 » (écran 14) et « 직접 해볼게요 » (écran 19) pour le même bouton.
Incidents banc : siège fermé au geste 53 (5 écrans identiques) ; le siège a enchaîné plusieurs gestes dans une boucle Bash et lu ses captures (consigne « human-act seulement » tenue pour le dépôt, pas pour l'outil).
Bon point : un retour au milieu d'une étape (écran 38) revient à l'accueil, puis « 계속 » reprend exactement au même endroit.

## Cb : en, niveau 4, pro, pistes-separees

Buts : fichiers oui (écran 23 : drums et acid-303 en WAV, « No file: Synth (empty) » ; écran 60 : avec reverb séparée), format oui (WAV 32-bit float, FLAC proposé), durée oui (tailles identiques dans My files : 6,3 Mo ×2, puis 7,0 Mo ×3 ; « Every track has the same length and starts at the beginning »). `seat-metrics` dit « non : aucun fichier audio exporté » : écart de verdict, voir incidents.
Promesses : P100 tenue (écrans 10, 17, 60) ; P101 partielle (« Choose WAV to do without it » écran 33, mais la phrase « 32 bits flottants : rien n'est écrêté » n'apparaît nulle part) ; P099 non tenue en piste par piste (voir T12-44).
Hésitations : stems cherchés sous « Ready to share? » (écran 3) ; envoi de reverb par piste trouvé dans la fiche de piste (écrans 39-42) ; « Track by track » désélectionné sans comprendre (écrans 53-54).

Défauts :
- finition, déjà connu T12-44 (P099) : l'aide « Final file » annonce la partie exportée, les fondus et les silences ; la section n'a que fréquence, bits, sends et infos du fichier. Acceptation : « l'aide dit ce qui est proposé en piste par piste ».
- finition, déjà connu T12-01 : un retour pendant l'export revient à l'accueil sans signe ; l'export continuait (« Reverb (3/3) » au retour). Acceptation : « si je quitte pendant l'export, on me dit qu'il continue en arrière-plan ».
- finition, déjà connu T12-41 : le résumé « Advanced » affiche FLAC avec WAV choisi (écran 10), et « Track by track » quand rien n'est choisi (écran 54). Acceptation : « le résumé dit ce qui est choisi ».
- finition, neuf : sur « Ready to share? », glisser ne fait pas défiler la feuille ; il faut trouver « ↓ More below ». Acceptation : « la feuille de partage défile au doigt ».
- finition, neuf (voisin de T12-43, P101) : WAV 16 bits se choisit sans limiteur et sans un mot sur l'écrêtage. Acceptation : « si je choisis 16 bits sans limiteur, un mot me prévient ».
- finition, neuf : après un export piste par piste, « What » n'a ni « The whole song » ni « The looping part » sélectionné (écrans 29 et 38). Acceptation : « un des choix de “What” est toujours marqué ».
- finition, neuf : toucher « The looping part » désélectionne « Track by track » sans rien dire. Acceptation : « si deux choix ne vont pas ensemble, un mot me le dit ».
- finition, neuf : glisser au milieu de la fiche de piste Drums part dans le pad XY (Space à 100 %, « No effect » désélectionné, Undo allumé) au lieu de faire défiler. Acceptation : « glisser sur la fiche la fait défiler, sans toucher aux effets ».
- finition, neuf (voisin de T12-44, P100) : l'aide de « Track by track » ne dit rien des sends ; l'info n'est que dans Final file. Acceptation : « l'aide du piste par piste dit ce que deviennent reverb et écho ».

Textes faux (en) : résumé « Advanced » qui affiche FLAC et Track by track sans qu'ils soient choisis (T12-41).
Incidents banc : aucun vu par le siège ; l'export piste par piste a fini cette fois dans le temps du siège (tour 12 : environ 2400 s).

## Incidents du banc (tous lots)

- Selftest vert pour les trois lots du premier coup (A : 333 verts, 0 rouge, 116 sautés ; B : 333 / 0 / 116 ; C : 327 / 0 / 110). Pas de test instable cette fois (tour 12 : un sur le lot C).
- Empreinte du code différente selon le lot pour la même tête propre `ec08163f` : lot A `102879c4…`, lots B et C `27ed9465…`. À expliquer avant de comparer des empreintes d'un lot à l'autre.
- Le juge du chantier compte 433 écarts sur chacun des trois lots.
- Écart de verdict entre le siège et `seat-metrics` (même famille que T12-88) : Bc 3/3 selon le siège, « partielle » (0 piste de synthé jouée) ; Cb 3/3 selon le siège (fichiers vus dans My files), « non, aucun fichier audio exporté ». Les buts du tableau suivent le siège ; le tri tranche.
- Sièges fermés par le banc : Ca au geste 53 (5 écrans identiques), comme au tour 12 (écran 56).
- Consigne « human-act seulement » pas tout à fait tenue : Aa (lu une capture, `ls`, `cat`), Ca (boucle Bash de gestes, lecture de captures).
- Exports lents : Aa M4A environ 370 s, vidéo environ 6 min contre « moins d'une minute » annoncé ; Ab M4A à 100 % environ 55 s (T12-49).
- Ac : écran 7 vide en texte ; le toucher sur « التالي » a ouvert la feuille de notes du banc « اكتب ملاحظة » (avec « Morceau » en français), et l'assistant est passé de 2/11 à la fin.
- Les trois lots : sortie-de-siege « 0 fichier(s) hors des sièges », `mesures.json` produit pour chaque siège, banc rc=0 ; `incidents-lot.tsv` vides.
