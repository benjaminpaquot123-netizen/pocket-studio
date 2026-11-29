code testé : 40329fc8d7c6ddc78db8f6c20d21ae7312c3146e
joué par : sous-agent neuf

siege: b | profil: t02213-Vb | lang: tr | device: phone | font: 200 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=t02213-Vb-1 | texte: Du « Bienvenue » au « Bravo » du tuto sans impasse | ecran: 200 | tenue: oui | pourquoi: 15 aşama finies, « Bravo, parçan bitti! » vu sur l'image 200 ; une seule fausse route (#151-154), réparée par « Geri al »
promesse: id=t02213-Vb-2 | texte: À 200 %, le texte du tuto est lisible en entier et l'élément montré est à l'écran | ecran: 68 | tenue: non | pourquoi: consigne presque toujours coupée en « … » (il faut « Oku »/« Devamını oku ») ; carte des bölüm cachée par le panneau (#132)
promesse: id=t02213-Vb-3 | texte: Tous les textes vus sont en turc, aucun en français ni coupé | ecran: 14 | tenue: non | pourquoi: aucun français vu, mais textes coupés (« BaşarıldıSonraki », cédille de « Şarkım » rognée) et mots anglais (Clap, Riff, Reverb…)
promesse: id=t02213-Vb-4 | texte: Chaque étape se valide quand je fais le geste demandé | ecran: 193 | tenue: oui | pourquoi: « Başarıldı » ou « Bravo » à chaque geste demandé, compteurs « Dokunulacak N noktalı nota daha var » justes
oeil-neuf: q1 | ecran: 200 | image: 200 | je comprends tout de suite que c'est fini : grand texte vert « Bravo, parçan bitti! » et gros bouton « Şarkımı dinle »
oeil-neuf: q6 | ecran: 200 | image: 200 | le bas du panneau est rogné (« Eğitimi kapat » coupé) et la pastille « M4A · paylasmak icin » en haut perd ses cédilles sous la barre du haut
oeil-neuf: q9 | ecran: 200 | image: 200 | oui, je reviendrais : j'ai fait une chanson entière sans savoir la musique, mais je demanderais des textes plus courts à 200 %
hesitations:
  - ecran: 41 | cherchais: quel pad je règle | regarde: la grille, le nom du pad n'est pas écrit quand le panneau s'ouvre
  - ecran: 82 | cherchais: lequel des deux « Kopyala » toucher | regarde: « Kopyala » (436,400) et « Sonraki ölçülere kopyala » en bas
  - ecran: 150 | cherchais: le bouton suivant de « Ekle » | regarde: la liste qui saute après chaque ajout
abandon: jamais
incidents-banc:
defauts:
  - geste: #14 | ecran.vu: 14 | cible: « Başarıldı Sonraki adım » | geste.type: touche
    attendu: « Başarıldı » puis « Sonraki adım » lisibles en entier | obtenu: « BaşarıldıSonraki » collé, « adım » coupé (idem image 41)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 41 | banc?: non | promesse: t02213-Vb-3
  - geste: #4 | ecran.vu: 4 | cible: onglet « Şarkım » | geste.type: touche
    attendu: « Şarkım » avec sa cédille | obtenu: on lit « Sarkım » (cédille rognée), même chose pour « paylasmak icin » écran 200
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 200 | banc?: non | promesse: t02213-Vb-3
  - geste: #68 | ecran.vu: 68 | cible: consigne du tuto « Sıra sende: … » | geste.type: touche
    attendu: la consigne entière lisible à 200 % | obtenu: coupée en « … », il faut toucher « Oku » ou « Devamını oku » à presque chaque étape
    symptome: texte-coupe | gravite: contourne-en-1-gestes | revu: oui: ecran 104 | banc?: non | promesse: t02213-Vb-2
  - geste: #132 | ecran.vu: 116 | cible: « Haritaya bak: her kutu bir bölüm… » | geste.type: touche
    attendu: voir la carte des bölüm et la courbe d'énergie | obtenu: le panneau du tuto couvre tout l'écran « Şarkım », carte jamais visible
    symptome: cache | gravite: finition | revu: oui: ecran 148 | banc?: non | promesse: t02213-Vb-2
  - geste: #151 | ecran.vu: 154 | cible: « + C · Giriş 2 » | geste.type: touche
    attendu: ajouter Giriş 2 après Giriş | obtenu: après chaque ajout la liste remonte au nouveau bölüm, les boutons « Ekle » changent de place, j'ai ajouté « Groove » deux fois sans le vouloir ; aucun bouton marqué en pointillé
    symptome: perdu | gravite: contourne-en-6-gestes | revu: oui: ecran 172 | banc?: non | promesse: t02213-Vb-1
  - geste: #176 | ecran.vu: 176 | cible: « Bölüm: F · Yükseliş » | geste.type: touche
    attendu: le haut de l'écran dit où je suis | obtenu: le haut dit « Giriş ölçü 1/128 » alors que je suis dans Yükseliş
    symptome: perdu | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #41 | ecran.vu: 41 | cible: panneau de réglage du pad | geste.type: appui-long
    attendu: le nom du pad réglé écrit en clair | obtenu: rien ne dit quel pad, j'ai deviné
    symptome: sans-nom | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #82 | ecran.vu: 82 | cible: « Kopyala » / « Sonraki ölçülere kopyala » | geste.type: touche
    attendu: un seul bouton de copie | obtenu: deux boutons de copie en même temps, je ne savais pas lequel (même chose écran 108)
    symptome: incompris | gravite: finition | revu: oui: ecran 108 | banc?: non | promesse: -
  - geste: #200 | ecran.vu: 200 | cible: « Eğitimi kapat » | geste.type: touche
    attendu: bouton entier visible | obtenu: coupé en bas du panneau final
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: t02213-Vb-2
  - geste: #148 | ecran.vu: 148 | cible: « Sonraki adım » | geste.type: touche
    attendu: passer à la suite | obtenu: à la fin de l'aşama les boutons ont bougé, mon doigt a lancé une écoute et « Sonraki aşama » est ailleurs
    symptome: mauvais-ecran | gravite: finition | revu: oui: ecran 148 | banc?: non | promesse: -
mots-faux:
  - ecran: 37 | vu: Clap | attendu: El çırpma
  - ecran: 44 | vu: Triole, Roll | attendu: üçleme, tekrar
  - ecran: 68 | vu: Bas Plaits | attendu: Bas
  - ecran: 95 | vu: Riff | attendu: kısa melodi
  - ecran: 184 | vu: Reverb | attendu: yankı
  - ecran: 110 | vu: Groove, Drop, Break | attendu: (mots turcs ou expliqués partout)
chapitres:
  - 1 | Parçanın hızı ve rengi | compris | gestes: 4-19 | tempo 132 et gamme bien montrés en pointillé
  - 2 | Kick ve gürleme | compris | gestes: 20-35 | grille cachée jusqu'à « Ben yaparım »
  - 3 | Clap | hésité | gestes: 36-45 | pad réglé sans nom
  - 4 | Hi-hat'ler | compris | gestes: 46-63 | facile avec les cases pointillées
  - 5 | Bas | hésité | gestes: 64-83 | deux boutons de copie
  - 6 | Stab (kısa bir akor) | compris | gestes: 84-94 | même schéma que la basse
  - 7 | Riff | compris | gestes: 95-109 | notes pointillées claires
  - 8 | İlk bölümün: Groove, temel döngün | compris | gestes: 110-115 | un seul bouton à toucher
  - 9 | Bölümleri anlamak | compris | gestes: 116-133 | écoute seulement, la carte reste cachée
  - 10 | Bölümlerini kur | compris | gestes: 134-148 | 7 boutons l'un après l'autre
  - 11 | Bölümlerini sırala | hésité | gestes: 149-174 | liste qui saute, Groove ajouté 2 fois, réparé par Geri al
  - 12 | Geçişler: bir bölümden ötekine | compris | gestes: 175-183 | cases barrées bien visibles
  - 13 | Efektler | compris | gestes: 184-189 | écoute seulement
  - 14 | Mix: seviyeler | compris | gestes: 190-193 | deux curseurs baissés
  - 15 | Parçanı paylaş | compris | gestes: 194-200 | « Paylaş » #196 : barre de préparation (image 196), puis menu WhatsApp/Gmail/Files ; fermé par retour, « Hazır » puis « Tamam »
bravo: oui | geste: 200 | ecran: 200
