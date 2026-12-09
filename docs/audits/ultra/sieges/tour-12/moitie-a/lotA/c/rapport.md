code testé : 3c6abd3a5920ce97ddb26f73aae1604835b13c74
joué par : sous-agent neuf
siege: c | profil: t12-Ac curieuse-arabophone-55 | lang: ar | device: phone | font: 130 | mode: simple
mission: simple | buts: son, partie, jamais-pro
promesse: id=P025 | texte: onglets vus « أغنيتي · الإيقاع · لوحة المفاتيح · المكس · مشاركة » | ecran: 6 | tenue: non | pourquoi: le Mode simple montre 5 onglets, « المكس » (Mix) en plus des quatre promis
promesse: id=P019 | texte: « تم الحفظ الآن » / « ■ متوقف · تم حفظ مقطوعتك. » | ecran: 19 | tenue: oui | pourquoi: après un retour en pleine édition, la carte « متابعة » rouvre la chanson avec ma partie N et mon temps 72 mesures (écran 20)
promesse: id=P015 | texte: « بسيط للبداية: 5 تبويبات وأزرار كبيرة وكلمات يومية. » | ecran: 2 | tenue: non | pourquoi: l'appli écrit elle-même 5 onglets (promesse : 4) et le Simple garde des mots de pro (BPM, L 30 / R 45, FX, Acid 303, Impact, Nappe)
hesitations:
  - ecran: 8 | cherchais: comment passer à une autre partie de la chanson | regarde: le menu « مقدمة » change seulement « بعد ذلك », la musique reste sur la partie A
  - ecran: 9 | cherchais: descendre dans la page | regarde: « ↓ المزيد في الأسفل » fait défiler l'encadré du guide, pas la page
  - ecran: 12 | cherchais: toucher une partie comme le dit « اضغط على جزء لضبط طوله » | regarde: les parties ne sont qu'une phrase « المخطط: مقدمة → لازمة ×3 → … », rien à toucher
abandon: jamais
incidents-banc:
defauts:
  - geste: 5 | ecran.vu: 6 | cible: onglet (curseurs) « المكس » @ 174,1152 | geste.type: touche
    attendu: en Mode simple, quatre onglets : Mon morceau, Rythme, Clavier, Envoyer | obtenu: cinq onglets, dont « المكس » (Mix) qui ouvre des curseurs par piste (écran 25)
    symptome: incompris | gravite: finition | revu: oui: ecran 25 | banc?: non | promesse: P025
  - geste: 1 | ecran.vu: 2 | cible: bouton « بسيط للبداية: 5 تبويبات وأزرار كبيرة وكلمات يومية. » | geste.type: touche
    attendu: le texte du choix Simple annonce 4 onglets et des mots de tous les jours | obtenu: « 5 تبويبات » écrit, alors que le dessin à côté montre 4 points ; puis BPM, « L 30، R 45 », FX, « مازورة 13/72 » à l'écran en Simple
    symptome: texte-faux | gravite: finition | revu: oui: ecran 13 | banc?: non | promesse: P015
  - geste: 10 | ecran.vu: 11 | cible: bouton « Doublure تغيير الصوت » › @ 404,466 | geste.type: glisse
    attendu: noms de pistes en arabe | obtenu: « Doublure » et « Texture » restent en français dans « مساراتي »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 22 | ecran.vu: 23 | cible: bouton « باد Nappe 1 · Sélection Drill » [coupé] @ 478,217 | geste.type: touche
    attendu: nom de son en arabe, lisible entier | obtenu: « Nappe 1 · Séle… » en français et coupé par le bord (image écran 24)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 24 | banc?: non | promesse: -
  - geste: 19 | ecran.vu: 20 | cible: bouton ● «  سجّل البادات » [coupé] @ 460,892 | geste.type: touche
    attendu: les boutons « سجّل البادات » et « احفظ ما عزفته للتو » entiers | obtenu: coupés à moitié par la barre du guide « المرشد » (image écran 20) ; la rangée des pas est coupée de même (écran 21)
    symptome: texte-coupe | gravite: contourne-en-1-gestes | revu: oui: ecran 21 | banc?: non | promesse: -
  - geste: 8 | ecran.vu: 9 | cible: bouton « ↓ المزيد في الأسفل » @ 294,972 | geste.type: touche
    attendu: voir la suite de la page (les parties de la chanson) | obtenu: seul le guide défile ; le guide ouvert cache la moitié de la page, il faut le replier (écran 10)
    symptome: incompris | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: 11 | ecran.vu: 12 | cible: texte « اضغط على جزء لضبط طوله؛ ▶ يعزفه بعد الجزء الحالي مباشرة. » | geste.type: glisse
    attendu: des parties à toucher, avec ▶ | obtenu: seulement une phrase « المخطط: … » sans bouton ; ajouter une partie se trouve dans l'onglet Rythme (« + جزء جديد », écran 16)
    symptome: sans-aide | gravite: contourne-en-3-gestes | revu: oui: ecran 16 | banc?: non | promesse: -
  - geste: 19 | ecran.vu: 20 | cible: texte « البادات تُصدر الصوت، والخانات تحفظ الضربات. ضغطة مطوّلة: تغيير الصوت. L 30، R 45: … » | geste.type: touche
    attendu: phrase arabe lisible | obtenu: « L 30، R 45 » s'affiche « R 45 ،L 30 » à l'image, ordre mélangé dans le texte de droite à gauche
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 16 | ecran.vu: 17 | cible: icône (flèches en boucle) « الجزء: N » ▾ @ 493,204 | geste.type: touche
    attendu: ma nouvelle partie porte un nom comme les autres (« مقطع »…) | obtenu: juste « N », et le haut dit encore « مقطع المازورة 13/72 » (écran 20)
    symptome: incompris | gravite: finition | revu: oui: ecran 20 | banc?: non | promesse: -
mots-faux:
  - ecran: 11 | vu: Doublure | attendu: طبقة مضاعفة
  - ecran: 11 | vu: Texture | attendu: ملمس صوتي
  - ecran: 23 | vu: Nappe 1 · Sélection Drill | attendu: (nom arabe)
  - ecran: 15 | vu: Impact | attendu: ضربة
  - ecran: 16 | vu: حشوة | attendu: (« fill » rendu par « rembourrage ») زخرفة / انتقال
  - ecran: 6 | vu: باد / المكس | attendu: (translittérations de « pad », « mix ») خلفية / المزج
