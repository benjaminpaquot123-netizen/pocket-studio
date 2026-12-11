code testé : 08c36f0c294516bb044b349b237c23a99fd04b5c
joué par : sous-agent neuf

siege: c | profil: t16-Hc | lang: ar | device: phone | font: 100 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=P055 | texte: قبل البدء: طقم الديسكو محمَّل، طقم عازف طبول، جاف. لا شيء عليك ضبطه. | ecran: 28 | tenue: oui | pourquoi: le kit Disco / funk est déjà chargé au chapitre 2, je n'ai rien réglé
promesse: id=P059 | texte: نجحت! تم اختيار لون المقطوعة. / أحسنت، نجحت! | ecran: 22 | tenue: oui | pourquoi: chaque étape réussie affiche « نجحت » (écrans 22, 26, 33, 97, 134), sauf les étapes d'écoute qui passent sans message
promesse: id=P061 | texte: - | ecran: 222 | tenue: pas vue | pourquoi: le dernier chapitre (13/13, exporter) ne se valide jamais malgré trois partages réussis, je n'ai jamais vu le bravo final
hesitations:
  - ecran: 7 | cherchais: revenir à la liste des styles après m'être trompée de style (Amapiano) | regarde: « retour » m'a ramenée à l'accueil, j'ai dû chercher « أتعلّم » sous « ↓ 6 أخرى » et faire défiler
  - ecran: 85 | cherchais: où toucher les notes pointillées de la basse | regarde: la grille de notes, lignes très fines, aucune note pointillée nommée en texte (« شبكة النوتات: 0 من النوتات »)
  - ecran: 201 | cherchais: pourquoi le chapitre 13 n'est pas validé après « مشاركة » puis WhatsApp | regarde: le panneau reste « الخطوة 1/1 », puis « اقتربت من النهاية! بقيت خطوة واحدة (1) »
abandon: ecran 222 | parce que trois exports partagés (M4A WhatsApp deux fois, WAV Files) n'ont jamais validé l'étape « شارك مقطوعتك », budget presque fini
incidents-banc:
  - geste: 196 | attente: 40 | vu: l'export M4A reste à « 100% » environ 20 s avant le choix de l'appli (le banc dit que la durée d'export n'est pas représentative) ; idem gestes 207-211 (~120 s) et 215-220 (WAV ~150 s)
  - geste: 90 | attente: 0 | vu: outil hors human-act.py : j'ai ouvert avec l'outil Read les images rendues par « regarde image » (écrans 90, 98, 107, 121, 128, 138, 141, 151) car les notes pointillées des grilles n'avaient aucune position en texte
  - geste: 1 | attente: 0 | vu: outil hors human-act.py : filtres grep/sed sur la sortie de human-act.py et un fichier brouillon hors du dossier du siège (scratchpad) pour relire un écran
defauts:
  - geste: 200 | ecran.vu: 201 | cible: دورك: شارك مقطوعتك: التطبيق يصنع منها ملفًا صوتيًا. | geste.type: touche
    attendu: après « مشاركة » puis WhatsApp (puis « حسنًا »), l'étape se coche et le bravo final s'affiche | obtenu: l'étape reste « الخطوة 1/1 » ; refait après « سأفعلها » (écran 213) et en WAV vers Files (écran 222) : jamais validée
    symptome: perdu | gravite: mission-impossible | revu: oui: ecran 222 | banc?: fichier | promesse: P061
  - geste: 62 | ecran.vu: 61 | cible: دورك: على باد الكونغا، اضغط الخانات المنقّطة الـ4 | geste.type: touche
    attendu: une ligne « كونغا » dans la grille | obtenu: la ligne pointillée s'appelle « ريم » ; la réussite se fait sur « ريم »
    symptome: texte-faux | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 68 | ecran.vu: 67 | cible: دورك: على باد الدف ... | geste.type: touche
    attendu: une ligne « دف » (tambourin) | obtenu: la ligne à toucher s'appelle « شيكر »
    symptome: texte-faux | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 89 | ecran.vu: 85 | cible: شبكة النوتات | geste.type: touche
    attendu: des notes pointillées assez grandes pour un doigt de 60 ans | obtenu: lignes d'environ 8 px de haut ; mon premier toucher a posé une mauvaise note (annulée par « تراجع »), même chose pour les accords et les cordes (écrans 121, 138)
    symptome: hors-pouce | gravite: contourne-en-2-gestes | revu: oui: ecran 121 | banc?: non | promesse: -
  - geste: 7 | ecran.vu: 7 | cible: ← | geste.type: retour
    attendu: revenir à la liste des styles du tuto | obtenu: retour direct à l'accueil, sans avertissement que le cours Amapiano reste ouvert dans « مشروعي 1 »
    symptome: mauvais-ecran | gravite: contourne-en-4-gestes | revu: oui: ecran 34 | banc?: non | promesse: -
  - geste: 157 | ecran.vu: 157 | cible: استمع إلى الفاصل: اللحظة التي يترك فيها الـDJ الطبول والباص وحدهما. | geste.type: touche
    attendu: une seule explication du « فاصل » | obtenu: la ligne d'en dessous dit l'inverse « يصمت الطبل الكبير والباص », et le « فاصل » créé au chapitre 8 contient « طبل كبير استوديو، ... باص » (écran 167)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 167 | banc?: non | promesse: -
  - geste: 79 | ecran.vu: 80 | cible: سُمعت نتيجتك. استمع الآن إلى المثال لإنهاء الخطوة. | geste.type: touche
    attendu: un message « أحسنت، انتهى الفصل! » comme au chapitre 1 | obtenu: chapitre marqué « تم » mais l'ancien texte reste ; même chose écran 148 ; écran 105 la consigne « اضغط النوتات الـ7 » reste alors qu'il faut toucher « نسخ »
    symptome: texte-faux | gravite: finition | revu: oui: ecran 148 | banc?: non | promesse: P059
  - geste: 40 | ecran.vu: 40 | cible: ما زالت بعض الضربات بحاجة إلى تليين، في الخانات 12، 16 | geste.type: appui-long
    attendu: des cases numérotées pour trouver la 12 et la 16 | obtenu: la grille ne montre pas de numéros de cases, j'ai dû compter
    symptome: sans-aide | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: 195 | ecran.vu: 195 | cible: المستوى: ⁦−14.5⁩، مثل موسيقى البث (⁦−14⁩ LUFS، مستوى Spotify وYouTube) | geste.type: touche
    attendu: des mots simples pour une débutante | obtenu: mots techniques sans explication : LUFS, M4A, WAV, « فيدر » (écran 190), « غروف », « دروب », BPM, ms, « الإزاحة », « رول »
    symptome: incompris | gravite: finition | revu: oui: ecran 190 | banc?: non | promesse: -
  - geste: 138 | ecran.vu: 138 | cible: + المسار | geste.type: touche
    attendu: le bouton « + المسار » entier à côté des pistes | obtenu: avec trois pistes, il est coupé au bord gauche (« [coupé] »)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 145 | banc?: non | promesse: -
mots-faux:
  - ecran: 6 | vu: الـlog طبل | attendu: un mot arabe
  - ecran: 23 | vu: دوري / دوريان / الدوري ; مينور | attendu: un seul nom pour le mode, sans « مينور »
  - ecran: 28 | vu: الكيك | attendu: طبل كبير (nom du pad)
  - ecran: 43 | vu: في الخانات 16 | attendu: في الخانة 16
  - ecran: 141 | vu: بقيت نوتة منقّطة للمس (1) | attendu: بقيت نوتة منقّطة واحدة
  - ecran: 135 | vu: انسخ إلى المازورات التالية | attendu: نسخ (nom du bouton)
  - ecran: 191 | vu: Acid 303 | attendu: باص منقور (nom de la piste)
  - ecran: 157 | vu: الـDJ | attendu: un mot arabe
