code testé : 4f22d773b4d73a832861e857c5f539427fdaa65e
joué par : sous-agent neuf
siege: E | profil: t181-Ea | lang: ar | device: phone | font: 100 | mode: pro
mission: premier-morceau | buts: son, partie, partage
promesse: id=P119 | texte: aucun texte de mise à jour vu à l'écran | ecran: 27 | tenue: pas vue | pourquoi: ni l'Accueil au démarrage ni les réglages déroulés jusqu'à « BenStudio 0.22.1 (dev) » ne montrent de ligne de mise à jour
perdu:
  - geste: 11 | ecran: 6 à 11, choix du style | je voulais: partir d'un disco | j'ai touché: House | attendu: disco dans les styles visibles ou un champ de recherche | obtenu: 6 pastilles sans disco ; il est rangé dernier des 9 styles de la famille House, après « طرق أخرى للبدء » | gestes pour m'en sortir: 6 | genre: trop de pas
  - geste: 42 | ecran: 43, liste de recette | je voulais: envoyer mon rapport de recette | j'ai touché: bouton « إرسال تقرير الاختبار » | attendu: la feuille de partage, comme pour les notes | obtenu: rien de visible, ni feuille ni message | gestes pour m'en sortir: jamais réussi (refait au #106) | genre: cul-de-sac
  - geste: 73 | ecran: 75, note sur le Mix | je voulais: fermer le clavier, garder ma note | j'ai touché: retour | attendu: note gardée ou question avant de la jeter | obtenu: panneau fermé ; rouvert, il est vide | gestes pour m'en sortir: 2 | genre: retour surprenant
ecrans-vus:
  - Accueil : 1
  - Nouvelle chanson (styles) : 6
  - Familles de styles : 8
  - Choix Simple ou Pro : 12
  - Structure : 13
  - Mix : 14
  - Live : 17
  - Sons : 18
  - Plus : 19
  - Réglages : 20
  - Mode Simple (cinq onglets) : 21
  - Fenêtre du badge de mode : 22
  - Liste de recette : 30
  - Fenêtre « الإبلاغ عن مشكلة » : 45
  - Panneau de note : 49
  - Menu ⋯ des retours : 55
  - Envoi des retours : 56
  - Feuille de partage du téléphone : 57
  - Aide : 67
  - Partager la chanson : 85
  - Préparation du fichier : 86
  - Fichier prêt : 91
maladresses:
  - geste: 33 | j'ai coché ✅ puis changé d'avis pour ❌ | l'appli m'a aidé : le choix se remplace d'un toucher et un champ de commentaire s'ouvre
  - geste: 73 | j'ai fait retour au milieu d'une note | l'appli ne m'a pas aidé : note perdue sans avertissement
  - geste: 47 | j'ai validé un signalement de problème resté vide | l'appli ne m'a pas aidé : elle l'accepte et ferme sans rien dire
fonctions:
  - fonction: ACC-074 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #18 | pourquoi: les cinq onglets (Structure vue d'entrée, puis Mix #13, Live #16, Sons #17, Plus #18) répondent au premier toucher, le son continue
  - fonction: ACC-078 | trouvee: seul | gestes: 3 | marche: oui | facile: 5 | faite: 5 | preuve: #20 | pourquoi: Simple choisi dans les réglages, retour en Pro par le badge (#22) ; la fenêtre dit que la chanson ne change pas
  - fonction: ACC-124 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #53 | pourquoi: note enregistrée (#53, #80), retours effacés (#61), bande masquée (#64) puis remise par l'Aide (#68) ; mais Retour jette la note en cours et le milieu du bouton d'enregistrement n'a pas répondu
  - fonction: ACC-125 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #57 | pourquoi: envoi d'un retour (#56, #57) et de tous (#58, #59) jusqu'à la feuille de partage ; seul le bouton d'effacement qui change de nom dit que c'est parti
  - fonction: ACC-132 | trouvee: seul | gestes: 3 | marche: en partie | facile: 4 | faite: 1 | preuve: #106 | pourquoi: cocher et commenter marchent ; envoyer le rapport (#42, #106) et préparer un signalement (#47, #110) ne montrent rien, et les consignes sont en français
  - fonction: MOR-081 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #14 | pourquoi: basse à -5,0 dB, stabs à +2,1, mélodie à -3,0 : valeur affichée tout de suite, annulation possible, réglages gardés en changeant d'écran
creation: finie | ce que j'ai fait: un disco/funk à 116 BPM parti du modèle (10 parties, je n'en ai pas ajouté), trois pistes remixées au Mix, exporté en M4A de 3 min 19 et partagé vers WhatsApp (#90)
note-navigation: 4 | meilleur ecran: Mix | pire ecran: Liste de recette | phrase: Je mixe et j'envoie ma chanson sans chercher, mais mon rapport de recette ne part nulle part et ses consignes ne sont pas dans ma langue.
abandon: jamais
incidents-banc:
  - geste: 0 | attente: 0 | vu: écart de ma part avant d'avoir lu la règle : hors de human-act.py, j'ai lancé cat sur les consignes et le rapport, ls -la sur d3, lotE et lotE/a, git status et git branch ; aucun code lu
  - geste: 0 | attente: 0 | vu: autres outils utilisés, dans mon dossier de siège seulement : Read sur les images, grep et tail sur journal.txt, écriture de rapport.md par un fichier provisoire r.tmp renommé
  - geste: 31 | attente: 0 | vu: « التدفق مغلق » (flux fermé) écrit dans la recette alors que la chanson joue ; sans doute le moteur du banc
  - geste: 52 | attente: 0 | vu: ⋯ touché derrière le panneau de note : « un autre élément est dessiné par-dessus ce point »
  - geste: 71 | attente: 0 | vu: même message en touchant le milieu du champ de note ; la saisie a marché ensuite
  - geste: 89 | attente: 40 | vu: préparation du M4A en quatre attentes (#86 à #89) ; le banc prévient que sa durée et sa taille d'export ne sont pas représentatives
defauts:
  - geste: 42 | ecran.vu: 43 | cible: bouton « إرسال تقرير الاختبار » | geste.type: touche
    attendu: la feuille de partage s'ouvre ou un message dit ce qui est fait du rapport | obtenu: écran inchangé, encore après 4 s ; pareil au deuxième essai
    symptome: rien
    gravite: mission-impossible | revu: oui: ecran 107 | banc?: fichier | promesse: -
  - geste: 110 | ecran.vu: 111 | cible: texte « تجهيز البلاغ » | geste.type: touche
    attendu: le signalement préparé s'affiche ou se partage | obtenu: la fenêtre se ferme, puis rien, encore après 5 s ; déjà vu au #47 avec un signalement vide
    symptome: rien
    gravite: mission-impossible | revu: oui: ecran 111 | banc?: fichier | promesse: -
  - geste: 29 | ecran.vu: 30 | cible: titre « ما الجديد » | geste.type: touche
    attendu: nouveautés et essais en arabe | obtenu: tout est en français, avec la ponctuation du mauvais côté (« .recopier »)
    symptome: incompris
    gravite: finition | revu: oui: ecran 107 | banc?: non | promesse: -
  - geste: 73 | ecran.vu: 75 | cible: champ « ملاحظتك » | geste.type: retour
    attendu: la note en cours est gardée, ou l'appli demande avant de la jeter | obtenu: le panneau se ferme et la note tapée a disparu à la réouverture
    symptome: perdu
    gravite: contourne-en-2-gestes | revu: oui: ecran 78 | banc?: non | promesse: -
  - geste: 51 | ecran.vu: 52 | cible: bouton « احفظ الملاحظة » | geste.type: touche
    attendu: un toucher au milieu du bouton enregistre la note | obtenu: rien au milieu (123,1218) ni plus bas (123,1230), le banc dit qu'un autre élément prend le toucher alors que l'image ne montre rien devant ; plus haut (123,1202) ça enregistre
    symptome: rien
    gravite: contourne-en-1-gestes | revu: oui: ecran 80 | banc?: non | promesse: -
  - geste: 48 | ecran.vu: 49 | cible: texte « Mixeur » | geste.type: touche
    attendu: le nom de l'écran en arabe en tête de la note | obtenu: « Outils › Recette » puis « Mixeur » en français
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 71 | banc?: non | promesse: -
  - geste: 46 | ecran.vu: 47 | cible: champ « ما المشكلة؟ (جملة واحدة تكفي) » | geste.type: ecris
    attendu: le texte va dans le champ de la fenêtre | obtenu: il est parti dans le commentaire de recette, derrière ; refait sans commentaire ouvert derrière (#109), il va au bon endroit
    symptome: perdu
    gravite: contourne-en-3-gestes | revu: non | banc?: clavier | promesse: -
  - geste: 29 | ecran.vu: 30 | cible: texte « BenStudio Test v37.7 » | geste.type: touche
    attendu: la même version partout et un compte juste | obtenu: v37.7 ici, « BenStudio 0.22.1 (dev) » dans les réglages ; « les 10 essais restants » mais le compteur dit 1 / 11
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 97 | banc?: non | promesse: -
  - geste: 16 | ecran.vu: 17 | cible: onglet (neuf points) « المباشر » | geste.type: touche
    attendu: le badge de mode en haut, comme sur les autres écrans | obtenu: le Live a sa propre barre, sans le badge « محترف » annoncé au départ comme toujours en haut
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 90 | ecran.vu: 91 | cible: texte « الفرق عن الهدف: ⁦−2.3⁩ LU. » | geste.type: touche
    attendu: le niveau annoncé avant l'export (-9,0) | obtenu: -11,3 LUFS, l'écart est écrit sans dire quoi en faire
    symptome: incompris
    gravite: finition | revu: non | banc?: moteur | promesse: -
mots-faux:
  - ecran: 55 | vu: إخفاء الفقاعة | attendu: إخفاء الشريط
  - ecran: 49 | vu: Outils › Recette | attendu: المزيد › قائمة الاختبار
  - ecran: 71 | vu: Mixeur | attendu: المكس
