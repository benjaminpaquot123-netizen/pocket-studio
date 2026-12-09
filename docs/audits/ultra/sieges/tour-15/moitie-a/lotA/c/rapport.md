code testé : ec08163f2b6abaa6690c5d5d1780594fdf0cc954
joué par : sous-agent neuf
siege: c | profil: t15-Ac curieuse-arabophone-55-ans | lang: ar | device: phone | font: 130 | mode: simple
mission: simple | buts: son, partie, jamais-pro
promesse: id=P025 | texte: « بسيط: 5 تبويبات » (réglages) ; visite rapide « المساحات » : أغنيتي، الإيقاع، لوحة المفاتيح، مشاركة | ecran: 36 | tenue: non | pourquoi: le Mode simple montre 5 onglets (أغنيتي، الإيقاع، لوحة المفاتيح، المكس، مشاركة), l'onglet المكس en plus des quatre promis ; la visite (écran 28) n'en annonce que quatre
promesse: id=P019 | texte: « كل شيء يُحفظ وحده، مع كل حركة. » | ecran: 26 | tenue: oui | pourquoi: revenue à l'accueil (écran 34), la carte dit « تم الحفظ الآن », 72 mesures (ma nouvelle partie N gardée) et le message « تم حفظ مقطوعتك »
promesse: id=P015 | texte: « بسيط للبداية: 5 تبويبات وأزرار كبيرة وكلمات يومية. » | ecran: 2 | tenue: non | pourquoi: le chiffre ne correspond pas à la promesse de 4 onglets, et les « mots de tous les jours » ne sont pas là : FX, L 30 / R 45, Impact FX, Acid 303, −27 sans unité, M4A / WAV / .zip, BPM
hesitations:
  - ecran: 9 | cherchais: comment ajouter une deuxième partie depuis « أغنيتي » | regarde: l'onglet ne montre que les pistes (مساراتي) alors que la visite dit « أجزاء الأغنية بالترتيب » ; trouvée dans الإيقاع > « الجزء: B ▾ » > « + جزء جديد »
  - ecran: 14 | cherchais: un bouton « nouvelle partie » dans ⋮ المزيد | regarde: rien sur les parties, seulement Accueil, Projets, Réglages, Pro…
  - ecran: 38 | cherchais: ce que veut dire « −27 » sous le curseur de la batterie | regarde: un nombre sans unité ni mot, rien pour une débutante
abandon: jamais
incidents-banc:
  - geste: 7 | attente: 0 | vu: après « أنشئ واستمع », l'écran 7 en texte était vide (deux fois), seule l'image montrait l'étape 2 de l'assistant
  - geste: 8 | attente: 0 | vu: ma touche sur « التالي » a ouvert la feuille « اكتب ملاحظة » (pastille de notes du banc, mot « Morceau » en français) et l'assistant est passé directement au morceau (étape 2 sur 11 sautée jusqu'à la fin) ; je ne sais pas si c'est l'appli ou le banc
defauts:
  - geste: 32 | ecran.vu: 32 | cible: onglet (curseurs) « المكس » @ 174,1152 | geste.type: touche
    attendu: en Mode simple, quatre onglets seulement (Mon morceau, Rythme, Clavier, Envoyer), comme le dit la visite rapide
    obtenu: un cinquième onglet المكس (table de mixage avec curseurs, −27, Acid 303) visible et utilisable en Mode simple
    symptome: incompris | gravite: finition | revu: oui: ecran 37 | banc?: non | promesse: P025
  - geste: 2 | ecran.vu: 2 | cible: bouton « بسيط للبداية: 5 تبويبات وأزرار كبيرة وكلمات يومية. » | geste.type: touche
    attendu: le texte et le dessin disent la même chose (et la promesse : 4 onglets)
    obtenu: le texte dit 5 onglets, le petit dessin du téléphone Simple montre 4 ronds en bas
    symptome: texte-faux | gravite: finition | revu: oui: ecran 36 | banc?: non | promesse: P015
  - geste: 7 | ecran.vu: 7 | cible: « Lo-fi hip-hop: Sélection Lo-fi, Lo-fi hip-hop, Piano à queue (MB 17.9) » (carte أصوات النمط الحقيقية, lue sur l'image) | geste.type: touche
    attendu: tout en arabe
    obtenu: nom du pack en français (« Sélection », « Piano à queue ») au milieu d'une phrase arabe, et « (MB 17.9) » mal placé dans le sens de lecture
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 15 | ecran.vu: 15 | cible: texte « البادات تُصدر الصوت... L 30، R 45: صوت اللوحة موضوع إلى اليسار أو اليمين. FX: للوحة مؤثراتها الخاصة. » | geste.type: touche
    attendu: des mots de tous les jours en Mode simple
    obtenu: abréviations techniques sur les pads (FX, L 30, R 40, « Impact FX ») et une explication pleine de jargon
    symptome: incompris | gravite: finition | revu: oui: ecran 17 | banc?: non | promesse: P015
  - geste: 39 | ecran.vu: 39 | cible: bouton « ↺ إعادة الكل » @ 227,289 | geste.type: touche
    attendu: une question ou un petit message avant de tout remettre à zéro
    obtenu: le réglage de la batterie revient à « عادي » sans aucun message ; seul ↶ تراجع (écran 40, « تم التراجع: المزج ») permet de s'en sortir
    symptome: sans-aide | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 18 | ecran.vu: 18 | cible: bouton «  سجّل البادات » ● [coupé] @ 460,914 | geste.type: glisse
    attendu: les boutons du bas visibles en entier
    obtenu: « سجّل البادات », « احفظ ما عزفته للتو » et les boutons ▶ / haut-parleur du mixage (écran 32) coupés par la barre « المرشد » ; il faut faire défiler
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 32 | banc?: non | promesse: -
  - geste: 28 | ecran.vu: 28 | cible: texte « أغنيتي: أجزاء الأغنية بالترتيب؛ اضغط على واحد لفتحه. » | geste.type: touche
    attendu: l'onglet أغنيتي montre les parties dans l'ordre, comme dit la visite ; et ⋮ « في الأعلى »
    obtenu: أغنيتي montre les pistes (مساراتي : الطبول، باص، باد…), pas les parties ; le ⋮ المزيد est en bas, pas en haut
    symptome: texte-faux | gravite: finition | revu: oui: ecran 20 | banc?: non | promesse: -
  - geste: 32 | ecran.vu: 32 | cible: texte « Acid 303 » | geste.type: touche
    attendu: les mêmes pistes dans أغنيتي et dans المكس
    obtenu: le mixage montre une piste « Acid 303 » qui n'existe pas dans la liste مساراتي (الطبول، باص، باد، اللحن، لحن مضاد), et اللحن / لحن مضاد n'y sont pas (cachés derrière ›)
    symptome: incompris | gravite: finition | revu: oui: ecran 37 | banc?: non | promesse: -
  - geste: 21 | ecran.vu: 22 | cible: texte « 17 · N » | geste.type: glisse
    attendu: un nom lisible pour ma nouvelle partie
    obtenu: la nouvelle partie s'appelle juste « N », une lettre latine sans nom, au milieu de « لازمة » et « مقطع »
    symptome: sans-nom | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 7 | vu: Sélection / Piano à queue | attendu: مختارات / بيانو كبير
  - ecran: 8 | vu: Morceau (feuille « اكتب ملاحظة ») | attendu: مقطوعة
  - ecran: 38 | vu: −27 | attendu: un mot (أخفض) ou une unité
  - ecran: 42 | vu: « المستوى: −12.0 » | attendu: un mot simple (مستوى عادي)
