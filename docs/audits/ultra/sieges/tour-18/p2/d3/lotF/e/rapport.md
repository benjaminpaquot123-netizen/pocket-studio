code testé : 327f9214022dbeb75cad713b5991022e405446da
joué par : sous-agent neuf

siege: e | profil: t182-Fe | lang: tr | device: phone | font: 100 | mode: pro
mission: remix-voix | buts: separe, decoupe, pose
promesse: id=P120 | texte: « Dokunulan padin sesi değişir (geri oku eskisini getirir). » | ecran: 60 | tenue: non | pourquoi: « → Live » a bien pris le pad live 5, libre (écran 68), mais « → Pad » ne cherche pas de pad libre : il fait choisir parmi 16 pads déjà pris, sans marquer celui que mon rythme joue ; j'ai pu remplacer ce son sans avertissement (écrans 65-66). « Geri al » l'a rendu (écran 67).
perdu:
  - geste: 12 | ecran: 12, Remix | je voulais: revenir au découpeur après l'atelier | j'ai touché: icône ← de « Atölye » | attendu: ma liste de bouts | obtenu: la page Remix | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 16 | ecran: 16, découpeur | je voulais: faire tourner Davul 8, que je venais d'écouter | j'ai touché: bouton « Döngü » | attendu: Davul 8 (0,3 s) en boucle | obtenu: 2,0 s de batterie, le bout sous le curseur de lecture | gestes pour m'en sortir: 5 | genre: bouton ambigu
  - geste: 22 | ecran: 22, découpeur | je voulais: cocher tous les bouts | j'ai touché: « Hepsini seç » @ 491,558 | attendu: tout coché | obtenu: la page défile, rien de plus coché | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: 30 | ecran: 30, découpeur | je voulais: mettre trois bouts sur des pads | j'ai touché: bouton « Bir pad'e » | attendu: les pads de batterie, puisqu'il y a un bouton « Live'a » à part | obtenu: les pads live 1, 2 et 3 | gestes pour m'en sortir: 0 | genre: bouton ambigu
  - geste: 32 | ecran: 32, découpeur | je voulais: des copies sur d'autres pads | j'ai touché: « Yeniden gönder » | attendu: trois pads de plus | obtenu: « kopya yok », aucun pad de plus | gestes pour m'en sortir: 2 essais, jamais obtenu | genre: cul-de-sac
  - geste: 40 | ecran: 40, Live › Pad'ler | je voulais: frapper un petit coup de batterie | j'ai touché: le pad live 2 | attendu: un coup | obtenu: le bout tourne en boucle jusqu'à l'arrêt | gestes pour m'en sortir: 1 | genre: bouton ambigu
ecrans-vus:
  - Remix, choix d'une chanson : 1
  - Fenêtre du modèle à télécharger : 2
  - Fenêtre « ne yapılsın? » : 4
  - Remix, pistes séparées : 5
  - Découpeur « Şarkıyı kes » : 6
  - Menu du mode de découpe : 8
  - Atölye : 10
  - Fenêtre « Zaten bir pad'de » : 31
  - Yapı, Zaman çizelgesi : 36
  - Live, Bloklar : 37
  - Live, Pad'ler : 38
  - Aide « ? » du découpeur : 47
  - Aide « Kesme araçları » : 49
  - Fenêtre « Hangi pad'e? » : 60
  - Sesler, Davul : 62
  - Parçalarım (depuis Yapı) : 70
maladresses:
  - geste: 66 | dans « Hangi pad'e? », j'ai touché exprès « 16 Davul 1 », le son que mon rythme jouait | pas d'avertissement avant ni de message après ; la fenêtre dit quand même que la flèche de retour rend l'ancien son, et « Geri al » l'a rendu (écran 67)
  - geste: 72 | j'ai choisi un bout dans « Parçalarım », puis je suis reparti(e) sans le poser | l'appli a aidé : retour direct à la frise, écoute arrêtée, rien de perdu
fonctions:
  - fonction: REM-069 | trouvee: seul | gestes: 4 | marche: oui | facile: 4 | faite: 3 | preuve: #9 | pourquoi: batterie découpée toute seule, et un seul bout de voix gardé (#53-55) ; « Transient'ler » ne me dit rien et le message annonce 46 bouts pour une liste de 39
  - fonction: REM-074 | trouvee: seul | gestes: 2 | marche: oui | facile: 3 | faite: 3 | preuve: #19 | pourquoi: écouter un bout marche (#15) ; la boucle tourne, mais sur le bout sous le curseur et non sur celui écouté, et le bouton ne s'allume pas
  - fonction: REM-076 | trouvee: seul | gestes: 2 | marche: oui | facile: 3 | faite: 2 | preuve: #23 | pourquoi: un par un, bien ; « Hepsini seç » est presque caché par la pastille, réussi au second essai
  - fonction: REM-077 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #30 | pourquoi: trois bouts sur trois pads en un geste, avec un message clair ; mais ce sont des pads live, ce que « Bir pad'e » ne dit pas
  - fonction: REM-078 | trouvee: seul | gestes: 2 | marche: non | facile: 5 | faite: 0 | preuve: #34 | pourquoi: la fenêtre promet des copies, le message répond « kopya yok » ; refait, pareil ; pads live 4 à 8 vides (#38)
  - fonction: REM-079 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #35 | pourquoi: nouvelle piste, et le message dit où sont les bouts, avec « Göster »
creation: finie | ce que j'ai fait: batterie coupée en 39 bouts, les 10, 11 et 12 gardés, mis sur trois pads live et sur une piste du morceau, morceau relancé (écran 73) ; je n'ai pas ajouté d'habillage lofi. Le banc compte la mission « partielle » (séparée : oui ; pad « Voix » : non) : la voix, je l'ai posée sur le pad live 4 (#55), et sur le pad 16 (#66) puis annulée (#67).
note-navigation: 3 | meilleur ecran: le découpeur au retour, mes coches gardées (écran 43) | pire ecran: le découpeur, liste réduite à une rangée et « Hepsini seç » sous la pastille (écran 25) | phrase: Poser mes bouts va vite, mais je dois aller vérifier moi-même où ils sont partis.
abandon: jamais
incidents-banc:
  - geste: 5 | attente: 0 | vu: écart de ma part, deux commandes envoyées dans un même message (un toucher et une image) ; aucun effet vu sur le siège
  - geste: 73 | attente: 0 | vu: outils utilisés hors human-act.py : lecture de la consigne, lecture de 6 captures PNG du siège, lecture de mesures.json après « fin », écriture et relecture de ce rapport
defauts:
  - geste: 32 | ecran.vu: 32 | cible: « Yeniden gönder » | geste.type: touche
    attendu: des copies sur d'autres pads, comme la fenêtre l'annonce (« yeniden göndermek başka pad'lerde kopyalarını yapar ») | obtenu: « zaten canlı ped 1 üzerinde: kopya yok », aucun pad de plus ; je n'ai pas trouvé d'autre chemin
    symptome: rien
    gravite: mission-impossible | revu: oui: ecran 34 | banc?: non | promesse: -
  - geste: 65 | ecran.vu: 65 | cible: bouton « 16 Davul 1 » | geste.type: touche
    attendu: un pad libre, ou au moins une marque sur le pad que mon rythme joue | obtenu: 16 pads déjà pris, présentés pareil ; le son de mon rythme est remplacé, sans message à l'écran
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: P120
  - geste: 22 | ecran.vu: 22 | cible: « Hepsini seç » | geste.type: touche
    attendu: tous les bouts cochés | obtenu: la pastille « ↓ 33 tane daha » recouvre le bouton, le toucher fait défiler
    symptome: cache
    gravite: contourne-en-1-gestes | revu: oui: ecran 25 | banc?: non | promesse: -
  - geste: 16 | ecran.vu: 16 | cible: bouton « Döngü » | geste.type: touche
    attendu: la boucle du bout que je viens d'écouter, bouton allumé | obtenu: la boucle d'un autre bout, bouton jamais allumé ; seule l'aide « ? » l'explique (écran 49)
    symptome: incompris
    gravite: contourne-en-5-gestes | revu: oui: ecran 18 | banc?: non | promesse: -
  - geste: 46 | ecran.vu: 46 | cible: bouton « Live'a » | geste.type: touche
    attendu: un pad live | obtenu: « “Davul”, A bloğunun Remix hücresinde » ; c'est « Bir pad'e » qui remplit les pads live (écran 30)
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: P120
  - geste: 68 | ecran.vu: 68 | cible: texte « → Live » | geste.type: touche
    attendu: un mot qui dit sur quel pad c'est parti | obtenu: rien d'écrit sur l'écran ni sur l'image ; seul le banc dit « pad live 5 »
    symptome: rien
    gravite: finition | revu: non | banc?: non | promesse: P120
  - geste: 49 | ecran.vu: 49 | cible: « Turuncu çalma imlecini » | geste.type: touche
    attendu: un curseur orange | obtenu: le curseur est cyan sur les images (écrans 9 et 25, thème nuit)
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 25 | banc?: non | promesse: -
  - geste: 27 | ecran.vu: 27 | cible: « 1 parça seçildi · toplam 0:00 » | geste.type: touche
    attendu: la durée du bout, environ une demi-seconde | obtenu: 0:00
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 28 | banc?: non | promesse: -
  - geste: 9 | ecran.vu: 9 | cible: « 46 parça atölyeye kondu » | geste.type: touche
    attendu: le même nombre que la liste | obtenu: « PARÇALARIN · 39 » juste à côté
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 71 | ecran.vu: 71 | cible: bouton « Davul · Vuruş 1 2,0 sn · Davul » | geste.type: touche
    attendu: une seule carte passe en ■ | obtenu: « Davul · Parça 1 » (2,0 sn) passe en ■ aussi : on dirait le même bout rangé deux fois
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 32 | vu: ped | attendu: pad
  - ecran: 8 | vu: Transient'ler | attendu: Vuruşlar
  - ecran: 44 | vu: « Kaldır » pour décocher et pour la poubelle | attendu: deux mots différents
