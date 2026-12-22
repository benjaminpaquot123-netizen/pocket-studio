code testé : fcffa326ceaef2db7b505b4c0b97d63460e15fed
joué par : sous-agent neuf
siege: a | profil: t181-Ia | lang: pl | device: phoneLand | font: 100 | mode: simple
mission: premier-morceau | buts: son, partie, partage
promesse: id=P010 | texte: (texte du brief, pas lu à l’écran) « Mes projets : ouvrir un autre morceau, le copier ou le renommer. » | ecran: 12 | tenue: pas vue | pourquoi: je n'ai jamais rencontré cette phrase (cherchée dans « ? », Pomoc et l'introduction) ; la chose elle-même marche : dans « Moje projekty » j'ai ouvert (#30, #65), copié (#17, #47) et renommé (#23, #56)
promesse: id=P019 | texte: « Wszystko zapisuje się samo, przy każdym ruchu. » | ecran: 94 | tenue: oui | pourquoi: « ✓ Zapisano » sous le nom, et les tempos 120 et 70 sont restés dans la liste et à la réouverture (écrans 69, 72, 108) sans rien enregistrer ; je n'ai pas pu tester une fermeture de l'appli
perdu:
  - geste: 1 | ecran: 1 accueil | je voulais: voir les 8 autres choix | j'ai touché: bouton « ↓ jeszcze 8 » | attendu: la suite de la liste | obtenu: la page descend d'un cheveu, une carte et demie visible, et le bouton disparaît alors qu'il reste des choix dessous | gestes pour m'en sortir: 2 | genre: bouton ambigu
  - geste: 13 | ecran: 13 menu ⋮ du morceau | je voulais: une copie pour la version forte | j'ai touché: texte « Duplikuj » | attendu: une copie visible ou un message | obtenu: écran identique, aucun message ; j'ai cherché vers le bas, attendu, puis recommencé : deux copies au lieu d'une | gestes pour m'en sortir: 12 | genre: introuvable
  - geste: 23 | ecran: 23 fenêtre « Zmień nazwę » | je voulais: voir le nouveau nom | j'ai touché: texte « OK » | attendu: « Muzeum mocna » dans la liste | obtenu: le morceau renommé a disparu de la vue, il était passé tout en haut, caché ; pareil au #56 | gestes pour m'en sortir: 2 | genre: introuvable
  - geste: 37 | ecran: 37 « Mój utwór » | je voulais: renommer le morceau ouvert sans quitter l'écran | j'ai touché: icône ⋮ | attendu: « Zmień nazwę » dans ce menu | obtenu: Start, Moje projekty, Moje pliki…, rien pour le nom ; trouvé en essayant un appui long sur le nom, que rien n'annonce sur l'écran | gestes pour m'en sortir: 2 | genre: introuvable
  - geste: 41 | ecran: 41 bande « Nazwa utworu » | je voulais: partir sans valider | j'ai touché: retour | attendu: fermeture ou question | obtenu: rien de visible deux fois de suite (la première ferme peut-être le clavier), l'avertissement n'arrive qu'au troisième retour | gestes pour m'en sortir: 4 | genre: retour surprenant
  - geste: 62 | ecran: 62 corbeille ouverte | je voulais: vérifier mes essais jetés | j'ai touché: texte « ▾ Kosz (3) przechowywane 30 dni » | attendu: mes deux copies | obtenu: aussi « Mój pierwszy bit », que je n'ai ni créé ni jeté ; « Kosz (1) » était déjà là à ma première visite (écran 12). Peut-être le morceau de départ, rien ne le dit | gestes pour m'en sortir: 0 | genre: perdu
  - geste: 73 | ecran: 73 étiquettes d'aide | je voulais: en savoir plus sur « Moje projekty » | j'ai touché: texte « Moje projekty » | attendu: une explication ou l'ouverture | obtenu: rien ; il faut toucher le cadre, pas l'étiquette | gestes pour m'en sortir: 1 | genre: bouton ambigu
ecrans-vus:
  - accueil : 1
  - Prosty czy Pro? : 6
  - Zrób mi utwór, wybór stylu : 7
  - Mój utwór : 11
  - Moje projekty : 12
  - menu ⋮ d'un morceau : 13
  - fenêtre Zmień nazwę : 21
  - Tempo : 32
  - Zestaw perkusyjny : 34
  - ⋮ Więcej : 38
  - bande Nazwa utworu : 40
  - corbeille ouverte : 60
  - aide Moje pliki : 70
  - étiquettes d'aide (« ? ») : 73
  - Gotowe do udostępnienia? : 76
  - export en cours : 78
  - choix de l'application d'envoi : 79
  - partage Gotowe : 80
  - Pomoc : 85
  - introduction rapide : 94
  - Nowy utwór : 106
maladresses:
  - geste: 41 | je suis parti au milieu du renommage, nouveau nom tapé et pas validé | oui, mais tard : au 3e retour, « „Muzeum głośno” nie jest jeszcze zapisane: OK, aby zachować, jeszcze raz Wstecz, aby odrzucić. » ; rien n'a été perdu
  - geste: 105 | j’ai touché exprès un mauvais bouton, « Nowy utwór », puis retour | oui : retour à ma liste, aucun morceau vide créé
fonctions:
  - fonction: ACC-035 | trouvee: seul | gestes: 10 | marche: oui | facile: 4 | faite: 4 | preuve: #10 | pourquoi: « Zrób mi utwór » se comprend tout de suite et le morceau joue seul ; à l'horizontale on voit trop peu de choses et il faut beaucoup faire défiler
  - fonction: ACC-034 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #30 | pourquoi: le dossier à côté du nom ouvre la liste, un toucher sur la carte ouvre le morceau ; « OTWARTE » dit lequel est ouvert
  - fonction: ACC-038 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 3 | preuve: #13 | pourquoi: la copie se fait, mais rien ne le dit et elle se range hors de vue au-dessus ; j'en ai fait deux sans le vouloir ; refait au #47, pareil
  - fonction: ACC-036 | trouvee: seul | gestes: 5 | marche: oui | facile: 3 | faite: 4 | preuve: #44 | pourquoi: facile dans la liste (2 gestes, #19 et #20) ; pour le morceau ouvert, 3 gestes (#37 à #39) dont un mauvais écran, l'appui long sur le nom n'est annoncé que dans l'introduction
  - fonction: ACC-043 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #27 | pourquoi: ⋮ puis « Usuń », le bandeau nomme le morceau et dit qu'il reste 30 jours dans la corbeille
  - fonction: ACC-044 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #28 | pourquoi: le morceau revient d'un toucher, et le kit de batterie aussi (#35) ; mais le bouton s'appelle « Anuluj » alors que l'icône ↶ et les textes disent « Cofnij »
creation: finie | ce que j'ai fait: deux versions d'un morceau lo-fi, « Muzeum spokojnie » (70 BPM) et « Muzeum głośno » (120 BPM, batterie Drum & bass) ; essais en trop jetés, un repêché puis rejeté ; la calme partagée en M4A
note-navigation: 4 | meilleur ecran: Moje projekty (bandeau après suppression, corbeille avec « Przywróć ») | pire ecran: les étiquettes d'aide « ? » à l'horizontale | phrase: « J'ai mes deux versions, mais j'ai cru que la copie ne marchait pas. »
abandon: jamais
incidents-banc:
  - geste: 0 | attente: 0 | vu: premier appel refusé, lancé depuis le mauvais dossier ; relancé depuis la racine du dépôt, sans suite
  - geste: 14 | attente: 0 | vu: image refusée plusieurs fois par le plafond (écrans 15, 16, 26, 31, 41), écran lu en texte ; la première copie manquée (écran 14) est donc jugée au texte, la reprise (écran 48) l'est à l'image
  - geste: 11 | attente: 0 | vu: outils hors human-act.py : lecture du brief et des consignes, liste de leur dossier et du mien, début et fin de journal.txt et screen-20.txt de mon siège, lecture des images de mon siège, écriture de ce rapport et d'un fichier temporaire de deux lignes hors du siège ; après la fin du test, recherche de fichier (find) dans docs/audits qui m’a fait lire par erreur une partie des consignes du tour 8 (rien repris dans ce rapport) ; aucun code lu ; plusieurs commandes du banc parfois enchaînées dans un même appel, l'une après l'autre
  - geste: 111 | attente: 0 | vu: verdict du banc : mission réussie (17 parties, 219 s, fichier M4A partagé) ; les parties viennent du morceau fait par l'appli, je n'en ai pas ajouté moi-même
defauts:
  - geste: 13 | ecran.vu: 14 | cible: texte « Duplikuj » | geste.type: touche
    attendu: la copie se voit, ou un message dit qu'elle est faite | obtenu: écran inchangé, aucun message ; la copie est rangée au-dessus de la partie visible et il faut tirer la liste vers le bas pour la trouver
    symptome: cache | gravite: contourne-en-1-gestes | revu: oui: ecran 48 | banc?: non | promesse: -
  - geste: 72 | ecran.vu: 73 | cible: texte « Głośności » | geste.type: touche
    attendu: chaque étiquette à côté du bouton qu'elle explique | obtenu: à l'horizontale elles sont décalées : « Głośności » à côté du piano, « Graj, nagrywaj » à côté des curseurs, « Części i ścieżki » à côté des quatre carrés, « Rytm » sur l'onglet du morceau, « Nagraj » sous « ta część » ; « Więcej opcji » ne se voit pas sur l'image et celle du Guide est coupée (« twój ut… »)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 81 | banc?: non | promesse: -
  - geste: 90 | ecran.vu: 91 | cible: onglet (quatre carrés) « Rytm » | geste.type: glisse
    attendu: le nom des onglets de gauche sous leur icône | obtenu: à l'horizontale il n'y a qu'un petit trait illisible sous chaque icône ; il faut deviner (vu aussi sur les images des écrans 34, 38, 73 et 104)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 104 | banc?: non | promesse: -
  - geste: 94 | ecran.vu: 95 | cible: texte « ▶ gra cały utwór; „⟳ Pętla” tuż pod nim zapętla część na ekranie. Dotknij tempa, żeby je zmienić, przytrzymaj nazwę projektu, żeby ją zmienić. » | geste.type: touche
    attendu: l'introduction décrit les boutons que j'ai | obtenu: en mode Prosty je n'ai pas de « ⟳ Pętla » sous ▶ ; j'ai deux boutons, « ta część » et « utwór », dont elle ne parle pas
    symptome: texte-faux | gravite: finition | revu: oui: ecran 101 | banc?: non | promesse: -
  - geste: 17 | ecran.vu: 25 | cible: bouton « Lo-fi hip-hop (copie 2) przed chwilą · 84 BPM · 64 takty · 3:03 » | geste.type: touche
    attendu: « (kopia 2) » | obtenu: « (copie 2) », un mot français, alors que la première copie s'appelle « (kopia) »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 34 | ecran.vu: 35 | cible: texte « Anuluj » | geste.type: touche
    attendu: le même mot partout pour revenir en arrière | obtenu: le bandeau dit « Anuluj » (abandonner), mais la fenêtre d'avant promet « Cofnij je przywróci » et l'aide appelle ↶ « Cofnij » ; même mot au bandeau de suppression
    symptome: texte-faux | gravite: finition | revu: oui: ecran 28 | banc?: non | promesse: -
  - geste: 86 | ecran.vu: 87 | cible: texte « Kontynuowanie utworu na innym urządzeniu: „Udostępnij” › „Zapisz utwór jako .zip” (.zip ze wszystkimi dźwiękami), potem na drugim urządzeniu Moje projekty › „Importuj utwór (.zip)”. » | geste.type: glisse
    attendu: le nom exact du bouton à chercher | obtenu: sur la feuille de partage ouverte depuis « Moje projekty », le bouton s'appelle « Udostępnij utwór (.zip) » (écran 77) ; je n'ai pas ouvert l'onglet « Udostępnij » lui-même
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 43 | ecran.vu: 44 | cible: icône ✕ @ 1047,298 | geste.type: retour
    attendu: savoir quel ✕ efface le texte et lequel ferme | obtenu: deux ✕ identiques côte à côte, sans nom ; je n'ai osé toucher ni l'un ni l'autre
    symptome: sans-nom | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 25 | vu: (copie 2) | attendu: (kopia 2)
  - ecran: 28 | vu: Anuluj | attendu: Cofnij
  - ecran: 35 | vu: Anuluj | attendu: Cofnij
