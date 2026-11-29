code testé : 4e580df9f7f2831fc65c677c5e1ab15de81f3e95
joué par : sous-agent neuf
siege: b | profil: t02214-Wb | lang: ar | device: tablet8 | font: 100 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=t02214-Wb-1 | texte: Du « Bienvenue » au « Bravo » du tuto sans impasse | ecran: 179 | tenue: oui | pourquoi: 15 chapitres finis, « انتهى الدرس: أحسنت! » vu sur l'image 179, aucune étape bloquée (hésitations aux ch. 2, 3 et 7)
promesse: id=t02214-Wb-2 | texte: Tous les textes vus sont en arabe, de droite à gauche, aucun en français ni coupé | ecran: 14 | tenue: non | pourquoi: mots latins (Dorian, Blues, Phrygian, Plaits, Live, Streaming, LUFS, Music › BenStudio), nombres et nom de fichier retournés (« ms 0+ », « 13.8− », « m4a.162019-… »), courbe d'énergie dessinée de gauche à droite
promesse: id=t02214-Wb-3 | texte: Sur la tablette, l'élément montré par le tuto est visible, jamais caché par le panneau | ecran: 87 | tenue: oui | pourquoi: cibles visibles sur les images 66, 77, 82, 87, 103, 156, 162, 170 ; seule la bulle d'appui long (#40) cache la consigne, et une note du ch. 7 était hors vue (défilement, pas le panneau)
promesse: id=t02214-Wb-4 | texte: Quand une étape est ratée, le tuto dit pourquoi et quoi faire | ecran: 41 | tenue: non | pourquoi: au ch. 3, vélocité douce posée sur la mauvaise frappe, le tuto se tait ; au ch. 2 (#24), la case barrée en trop n'est pas expliquée dans la consigne
oeil-neuf: q1 | ecran: 179 | image: 179 | Les gros boutons orange et les contours (استمع, مشاركة, ملفاتي, إعادة/إغلاق الدرس) ont l'air touchables et le sont ; « 3:53 · 7 أجزاء » et la ligne « المستوى » semblent inertes, c'est juste
oeil-neuf: q6 | ecran: 179 | image: 179 | Preuve : trophée + « أحسنت، مقطوعتك اكتملت! » ; ensuite « استمع إلى أغنيتي » ; mais l'en-tête dit toujours « مقدمة · المازورة 1/128 »
oeil-neuf: q9 | ecran: 179 | image: 179 | Rien de coupé ; ligne « المستوى: 13.8−… (14− LUFS، مستوى Spotify وYouTube) » mal ordonnée (signes et parenthèses retournés)
hesitations:
  - ecran: 35 | cherchais: « الضربة الأخيرة » à rendre douce | regarde: grille numérotée de gauche à droite (écran en RTL), case non marquée : « الأخيرة » ambiguë, 2 gestes de plus
  - ecran: 82 | cherchais: « النوتة السفلى المنقّطة » | regarde: la case surlignée est la note du haut
abandon: jamais
incidents-banc:
  - geste: 1 | attente: 0 | vu: mon erreur d'outil : `ls` sur mon dossier de siège au départ, et sortie du banc coupée par `head` (BrokenPipe, le geste a quand même été joué), passé ensuite par grep/sed
defauts:
  - geste: #41 | ecran.vu: 41 | cible: « الضربة الأخيرة » (vélocité douce) | geste.type: appui-long
    attendu: le tuto dit que j'ai changé la mauvaise frappe et laquelle viser | obtenu: rien, la consigne reste la même ; refait aux gestes 44-46
    symptome: sans-aide | gravite: contourne-en-3-gestes | revu: non | banc?: non | promesse: t02214-Wb-4
  - geste: #40 | ecran.vu: 40 | cible: bulle d'appui long (قوة / رول / ثلاثية / إزاحة) | geste.type: appui-long
    attendu: la consigne du tuto reste lisible | obtenu: la bulle couvre la consigne ; bulle de gauche à droite, « ms 0+ » retourné
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: t02214-Wb-2
  - geste: #14 | ecran.vu: 14 | cible: « Dorian », « Blues », « Phrygian » ; plus tard « Plaits » (66), « Live » (146), « Streaming », « Music › BenStudio » (178), « LUFS » (179) | geste.type: touche
    attendu: tout en arabe, dans le bon ordre | obtenu: mots latins au milieu des textes arabes ; nom de fichier et nombres retournés (« m4a.162019-20261129-… » écran 177, « 13.8− », « (14− LUFS » écran 179)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 179 | banc?: non | promesse: t02214-Wb-2
  - geste: #113 | ecran.vu: 113 | cible: courbe « الطاقة » sous les cases des parties | geste.type: touche
    attendu: la courbe suit les cases de droite à gauche (مقدمة à droite) | obtenu: courbe dessinée de gauche à droite : haute sous « مقدمة 2 », basse au milieu de « دروب »
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: t02214-Wb-2
  - geste: #83 | ecran.vu: 82 | cible: « اضغط النوتة السفلى المنقّطة » | geste.type: touche
    attendu: la note surlignée est celle du bas | obtenu: le cadre surligne la note du haut (la toucher marche quand même)
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #24 | ecran.vu: 24 | cible: case barrée en trop dans la grille | geste.type: touche
    attendu: la consigne dit pourquoi une case est barrée et quoi faire | obtenu: case barrée sans explication dans la consigne du tuto
    symptome: sans-aide | gravite: finition | revu: non | banc?: non | promesse: t02214-Wb-4
  - geste: #156 | ecran.vu: 156 | cible: en-tête « مقدمة · المازورة 1/128 » | geste.type: touche
    attendu: l'en-tête dit la partie ouverte (F · تصاعد, puis D · دروب) | obtenu: il dit toujours « مقدمة », jusqu'à l'écran final
    symptome: texte-faux | gravite: finition | revu: oui: ecran 179 | banc?: non | promesse: -
mots-faux:
  - ecran: 14 | vu: bouton « مقام المقطوعة » (consigne « سأفعلها ») | attendu: le même mot que la consigne
chapitres:
  - 1 | سرعة المقطوعة ولونها | hésité | gestes: 4-19 | « التالي » touché sans faire l'étape (#8), l'appli prévient bien ; mots latins des gammes
  - 2 | الكيك والهدير | hésité | gestes: 20-34 | case barrée en trop non expliquée
  - 3 | التصفيق | hésité | gestes: 35-46 | mauvaise frappe adoucie, le tuto se tait
  - 4 | الهاي هات | compris | gestes: 47-61 | rien
  - 5 | الباص | compris | gestes: 62-80 | « نسخ » vs « انسخ إلى المازورات التالية »
  - 6 | الستاب (كورد قصير) | compris | gestes: 81-90 | « السفلى » mais la note du haut est surlignée ; aucun son en posant les accords
  - 7 | الريف | compris | gestes: 91-105 | une note hors vue, trouvée via « أعلى ↑ المس هنا »
  - 8 | جزؤك الأول: غروف | compris | gestes: 106-112 | rien
  - 9 | فهم الأجزاء | compris | gestes: 113-130 | courbe d'énergie à l'envers ; intro 16 mesures ici, 8 au ch. 11
  - 10 | ابنِ أجزاءك | compris | gestes: 131-144 | parties nommées B à H en lettres latines
  - 11 | رتّب أجزاءك | compris | gestes: 145-154 | virgules latines dans « ما زال ناقصًا »
  - 12 | الانتقالات: المرور من جزء إلى آخر | compris | gestes: 155-163 | en-tête resté sur « مقدمة »
  - 13 | المؤثرات | compris | gestes: 164-168 | écoute seulement ; la fin dit « استمع إلى أغنيتك » sans bouton pour le faire
  - 14 | المزج: المستويات | compris | gestes: 169-172 | « فيدر » non expliqué, alerte « حافة الطبل » obscure
  - 15 | شارك مقطوعتك | compris | gestes: 173-179 | « مشاركة » touché une fois (#174, image 177) : 29 %, puis le menu de partage s'ouvre après environ 60 s
mots-incompris: BPM (3) ; كيك/البيس/الدروب (4) ; مقام/السلّم/الفريجي (14) ; المازورة (21) ; رول/ثلاثية/إزاحة (40) ; مسار (65) ; Plaits (66) ; ستاب/كورد (81) ; الريف (91) ; غروف (106) ; الصنج (119) ; الباد (142) ; Live (146) ; فيدر (169) ; حافة الطبل (170) ; LUFS (179)
bravo: oui | geste: 178 | ecran: 179
