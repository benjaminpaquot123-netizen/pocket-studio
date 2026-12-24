code testé : edd52d64f78d0a12bd7f1bca31f5b0cea4dddcd4
joué par : sous-agent neuf
siege: b | profil: t183-Bb | lang: ar | device: tablet8 | font: 100 | mode: pro
mission: remix-voix | buts: separe, decoupe, pose
promesse: id=P040 | texte: « بعدها يفصل التطبيق أغنيتك إلى طبول وباص وغناء والباقي: كل ما تحتاجه لريمكسك. » | ecran: 2 | tenue: oui | pourquoi: la chanson est bien séparée en quatre pistes et attend dans Sons › Remix (écran 5) ; la phrase exacte « Il t'attend dans Sons › Remix, quand tu veux » n'a pas été vue, seulement une voisine à l'écran 4 (« تنتظرك الأغنية المستوردة في ريمكس »), sur un choix que je n'ai pas pris
perdu:
  - geste: 18 | ecran: 18 Remix, bas de page | je voulais: refaire la basse de la chanson | j'ai touché: rien, quatre défilements (gestes 14 à 17) | attendu: l'action près des quatre pistes | obtenu: elle est tout en bas de la page Remix, sous « خذ من الأغنية » | gestes pour m'en sortir: 4 | genre: trop de pas
  - geste: 49 | ecran: 49 éditeur, clavier | je voulais: revenir à l'accueil d'où j'étais parti | j'ai touché: retour | attendu: l'accueil ou le choix Simple/Pro | obtenu: l'éditeur de ma chanson, deux écrans sautés | gestes pour m'en sortir: 0 | genre: retour surprenant
ecrans-vus:
  - Remix (page de départ) : 1
  - Téléchargement du modèle : 2
  - Que faire de la chanson : 4
  - Sons › Remix du projet : 5
  - Tableau des quatre pistes : 6
  - Clavier : 11
  - Acid 303 : 23
  - Mixeur : 25
  - Notes : 37
  - Réglage du son : 38
  - Mes projets : 42
  - Accueil : 43
  - Simple ou Pro : 47
  - J'apprends, choix du style : 48
maladresses:
  - geste: 33 | j'ai touché « اصنع لي نمطًا إيقاعيًا » sur l'Acid : ma basse a été remplacée | l'appli m'a aidé : elle le dit (« نمط جديد: حلّ محل القديم. ») et « تراجع » a tout remis ; par contre la boucle est restée allumée, un texte explique comment en sortir
  - geste: 50 | enregistrement lancé au clavier puis parti au mixeur en plein milieu | l'appli m'a aidé : un bandeau « تسجيل » avec « إيقاف » me suit, puis « لم يُعزف شيء أثناء التسجيل. », rien n'est perdu
fonctions:
  - fonction: REM-042 | trouvee: seul | gestes: 7 | marche: oui | facile: 3 | faite: 4 | preuve: #20 | pourquoi: 120 notes sur une piste à part (#19) puis 60 notes dans l'Acid 303 (#20) ; quatre défilements pour y arriver, et la basse d'origine continue de jouer sans qu'on propose de la couper
  - fonction: REM-044 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #21 | pourquoi: 35 notes sur une nouvelle piste, visibles dans Notes (#37) ; bouton juste à côté de celui de la basse, mais piste nommée « Voix » en français
  - fonction: REM-046 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #30 | pourquoi: carte des quatre pistes dans le mixeur ; voix et basse coupées, batterie de 80 % à 67 % ; aucun chiffre affiché et remplissage du curseur à l'envers
  - fonction: REM-047 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #6 | pourquoi: gros bouton « افتح لوحة المسارات » sous les pistes, ouvert du premier coup
  - fonction: REM-056 | trouvee: seul | gestes: 4 | marche: oui | facile: 4 | faite: 4 | preuve: #10 | pourquoi: passage choisi en glissant, « آلة » crée la piste et un message dit de la jouer au clavier (jouée #12) ; les actions étaient cachées sous « ↓ 6 أخرى »
  - fonction: MOR-081 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #26 | pourquoi: curseur de la piste « Basse » glissé à -8,7 dB, valeur affichée dessous
creation: finie | ce que j'ai fait: mélodie de la voix rejouée par un synthé (onde Saw), basse refaite à l'Acid 303, voix et basse d'origine coupées, batterie baissée, passage joué au clavier, voix posée sur 6 pads ; le son lui-même n'est pas jugé
note-navigation: 4 | meilleur ecran: mixeur (25) | pire ecran: Sons › Remix (18), trop long | phrase: « Tout y est, plus vite que sur mon ordinateur, mais il faut descendre loin et la moitié des noms n'est pas en arabe. »
abandon: jamais
incidents-banc:
  - geste: 5 | attente: 0 | vu: image de l'écran 5 différente du texte (pas de bouton du tableau, « اقطع ما أريد » au lieu de « قطّع الأغنية ») ; le toucher a donné raison au texte
  - geste: 18 | attente: 0 | vu: « regarde image » refusé, plafond d'images atteint (4 pour 16 gestes) ; suite jouée au texte
  - geste: 52 | attente: 0 | vu: pas un incident, outils hors human-act.py déclarés : lecture du brief, des consignes, de rapport.md, liste du dossier du siège, lecture de ses images, et après « fin » de ses écrans texte, gestes et mesures.json ; écriture de rapport.md seulement ; ni git ni code lu
defauts:
  - geste: 28 | ecran.vu: 28 | cible: curseur [état « 80% », à 80 %, poignée @ 208,745] @ 450,745 | geste.type: glisse
    attendu: la partie colorée va du bord droit (zéro en arabe) jusqu'à la poignée | obtenu: la poignée est à gauche, mais la couleur part du bord gauche et la dépasse jusque vers x=680 ; pareil sur l'Acid (image 23)
    symptome: incompris | gravite: finition | revu: oui: ecran 23 | banc?: non | promesse: -
  - geste: 36 | ecran.vu: 37 | cible: bouton « Voix · Ma chanson préfér سينث » ⋮ [coupé] @ 40,210 | geste.type: touche
    attendu: l'onglet que je viens de choisir reste entier à l'écran | obtenu: il sort presque entièrement à gauche, plus rien ne nomme la piste que je modifie ; toujours pareil aux écrans 38 à 41
    symptome: cache | gravite: finition | revu: oui: ecran 49 | banc?: non | promesse: -
  - geste: 10 | ecran.vu: 10 | cible: bouton « Reste 1 » @ 227,207 | geste.type: touche
    attendu: un nom de piste en arabe (الباقي 1) | obtenu: « Reste 1 », puis « Basse · … » (19) et « Voix · … » (21) : du français dans l'appli en arabe
    symptome: texte-faux | gravite: finition | revu: oui: ecran 21 | banc?: non | promesse: -
  - geste: 15 | ecran.vu: 15 | cible: texte « → Live » @ 94,872 | geste.type: glisse
    attendu: le même mot que dans l'aide, « → المباشر » | obtenu: le bouton dit « → Live » et l’aide de la même page (18) parle de « → المباشر »
    symptome: texte-faux | gravite: finition | revu: oui: ecran 16 | banc?: non | promesse: -
  - geste: 49 | ecran.vu: 49 | cible: écran « أتعلّم » (48), touche retour du téléphone | geste.type: retour
    attendu: revenir au choix Simple/Pro ou à l'accueil d'où je venais | obtenu: l'éditeur de ma chanson s'ouvre
    symptome: mauvais-ecran | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 1 | vu: تقسيم | attendu: فصل (mot de l'écran 2 pour la même chose)
  - ecran: 18 | vu: الصوت (pour la voix) | attendu: الغناء
  - ecran: 18 | vu: اللوحات | attendu: البادات (mot de l'écran 22)
  - ecran: 11 | vu: Bend, Mod. | attendu: des mots arabes
  - ecran: 38 | vu: Saw, Cutoff, Envelope, Attack, Release | attendu: des mots arabes, comme مربّع et مثلث à côté
