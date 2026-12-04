code testé : d90274353f7ca86e94f22c9dffdf79d08c780dae
joué par : sous-agent neuf
siege: b | profil: t14-Ab-debutant-19-arabophone-afrobeats | lang: ar | device: phone | font: 100 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=P059 | texte: نجحت / أحسنت، نجحت! | ecran: 15 | tenue: oui | pourquoi: chaque étape réussie affiche « نجحت », revu aux écrans 112 et 142
promesse: id=P061 | texte: أحسنت، مقطوعتك اكتملت! يمكنك الاستماع إليها كلها من جديد ومواصلة تغييرها. | ecran: 159 | tenue: oui | pourquoi: affiché après le partage du chapitre 15, avec « استمع إلى أغنيتي »
promesse: id=P063 | texte: الوضع يحدد أيضًا مستوى الدرس / مع الدرس البسيط | ecran: 2 | tenue: oui | pourquoi: le mode بسيط a lancé le tuto سهل, la carte dit « سهل » jusqu'au bout
promesse: id=t14-Ab-1 | texte: الانتقالات الفصل 12/15 · الخطوة 1/3 · سهل | ecran: 138 | tenue: non | pourquoi: la carte se lit bien de droite à gauche, mais au ch12 aucune case pointillée ne montre où toucher, et la grille du rythme se lit de gauche à droite (« 1 → »)
oeil-neuf: q1 | ecran: 159 | image: 159 | les gros boutons orange/contour (مشاركة, استمع إلى أغنيتي, إعادة الدرس, إغلاق الدرس, M4A/WAV, ملفاتي) se voient touchables ; la ligne « محفوظ في Music › BenStudio: » ressemble à un texte simple, rien n'indique qu'on peut l'ouvrir
oeil-neuf: q6 | ecran: 159 | image: 159 | preuve : bandeau vert « أحسنت، مقطوعتك اكتملت! » et barre pleine ; suite claire (استمع إلى أغنيتي) ; mais le nom du fichier enregistré est invisible (ligne coupée)
oeil-neuf: q9 | ecran: 159 | image: 159 | « محفوظ في Music › BenStudio: » est coupé : le nom du fichier n'apparaît pas
hesitations:
  - ecran: 40 | cherchais: comment aller à la mesure 2 demandée | regarde: « سأفعلها » replie la carte mais ne m'y emmène pas, j'ai dû chercher le choix de mesure
  - ecran: 138 | cherchais: la case à toucher au ch12 | regarde: aucune case pointillée, j'ai deviné « 3 خانات متتالية قبل النبضة الأخيرة »
  - ecran: 152 | cherchais: le chiffre « −1 » sous le fader annoncé par la carte | regarde: le chiffre est caché sous la carte du tuto (image 152)
abandon: jamais
incidents-banc:
  - geste: 12 | attente: 0 | vu: faute de méthode : 3 gestes enchaînés dans un seul appel Bash (BrokenPipe), écrans 12 à 14
  - geste: 47 | attente: 0 | vu: faute de méthode : deux gestes lancés en parallèle (écrans 47 et 48)
  - geste: 0 | attente: 0 | vu: outil Read utilisé pour ouvrir les images du siège (screen-8, 17, 25, 67, 77, 87, 94, 103, 108, 133, 138, 145, 152, 159) et rapport.md
  - geste: 0 | attente: 0 | vu: après « fin », une commande Bash (python3 + wc) pour raccourcir rapport.md, hors human-act
defauts:
  - geste: 22 | ecran.vu: 22 | cible: الشيكر | geste.type: touche
    attendu: la grille montre le shaker annoncé par la carte du ch2 | obtenu: la grille s'appelle « هاي هات » (écrans 22 et 25)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 25 | banc?: non | promesse: -
  - geste: 20 | ecran.vu: 21 | cible: طقم الأفروبيتس محمَّل أصلًا | geste.type: touche
    attendu: le kit afrobeats chargé | obtenu: l'écran dit « الطقم: مختارات Boom bap » (écrans 15 et 20)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 20 | banc?: non | promesse: -
  - geste: 138 | ecran.vu: 138 | cible: الانتقالات الفصل 12/15 · الخطوة 1/3 · سهل | geste.type: touche
    attendu: une case pointillée montre où toucher, comme aux autres chapitres | obtenu: aucune case marquée, il faut deviner ; résolu en 2 touches
    symptome: sans-aide | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: t14-Ab-1
  - geste: 25 | ecran.vu: 25 | cible: 1 → | geste.type: touche
    attendu: en arabe, la grille du rythme part de la droite | obtenu: la grille et la flèche « 1 → » se lisent de gauche à droite (revu écran 138)
    symptome: incompris | gravite: finition | revu: oui: ecran 138 | banc?: non | promesse: t14-Ab-1
  - geste: 40 | ecran.vu: 40 | cible: سأفعلها | geste.type: touche
    attendu: aller à la mesure 2 demandée par l'étape | obtenu: la carte se replie, on reste sur la mesure 1
    symptome: sans-aide | gravite: contourne-en-3-gestes | revu: non | banc?: non | promesse: -
  - geste: 152 | ecran.vu: 152 | cible: تحت الفيدر يصبح «عادي» «−1» | geste.type: glisse
    attendu: lire le chiffre sous le fader | obtenu: les étiquettes « عادي » / « −4 » sont cachées sous la carte du tuto ; la carte annonce −1, l'appli accepte −4
    symptome: cache | gravite: finition | revu: oui: ecran 151 | banc?: non | promesse: -
  - geste: 87 | ecran.vu: 87 | cible: + المسار | geste.type: touche
    attendu: bouton entier, flèche qui pointe vers lui | obtenu: « + المسار » coupé au bord gauche, la flèche « → @10,211 » pointe dans le mauvais sens
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 64 | ecran.vu: 66 | cible: الباص | geste.type: touche
    attendu: un seul nom par instrument | obtenu: titre « الباص », texte « البيس », ailleurs « الطبل الكبير 1 », « سنير » ; titres décalés (« الكيك والريم » demande la caisse claire)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 112 | banc?: non | promesse: -
  - geste: 159 | ecran.vu: 159 | cible: محفوظ في Music › BenStudio: أغنيتي-الأغنية-20261204-144649.m4a | geste.type: touche
    attendu: voir le nom du fichier enregistré | obtenu: la ligne est coupée après « Music › BenStudio: »
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 10 | vu: Tempo | attendu: السرعة
  - ecran: 17 | vu: Dorian / Blues / Phrygian | attendu: نمط دوري / بلوز / فريجي
  - ecran: 20 | vu: Boom bap | attendu: بوم باب
  - ecran: 123 | vu: Live | attendu: مباشر
  - ecran: 123 | vu: فا♯ m / سي m | attendu: فا♯ صغير / سي صغير
  - ecran: 8 | vu: FX / L 30 / R 40 | attendu: مؤثرات / يسار 30 / يمين 40
  - ecran: 158 | vu: Streaming | attendu: البث
