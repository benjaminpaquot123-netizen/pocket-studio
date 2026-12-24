code testé : 6bb1ebf3291fbc38179b85f8c67065a6380053c3
joué par : sous-agent neuf

siege: c | profil: t182-Hc | lang: tr | device: tablet8 | font: 100 | mode: simple
mission: padlive | buts: son, stop, prise
promesse: id=P080 | texte: « Her Live kaydı yeni bir sürüm oluşturur: eskisi burada kalır. » | ecran: 53 | tenue: pas vue | pourquoi: ni « prêt » ni l'explication de REC vus (REC touché à l'arrêt #14, #29, #37, #49, en lecture #55, « ? » #47) : il part toujours tout de suite ; le fond marche : « İptal » retire la prise (après une question) et l'ancien morceau reste dans « Sürümler », sauf le cas du défaut #42
perdu:
  - geste: 14 | ecran: 14 Bloklar | je voulais: choisir où va ma prise avant d'enregistrer | j'ai touché: « REC » | attendu: un choix ou un « prêt » | obtenu: la prise part aussitôt ; le choix « Kayıt: » n'est apparu qu'une fois un morceau écrit et le bandeau fermé (#34) | gestes pour m'en sortir: 0 | genre: introuvable
  - geste: 62 | ecran: 61 Bloklar | je voulais: l'explication de REC | j'ai touché: « REC » (appui long) | attendu: une bulle d'aide | obtenu: une prise démarre | gestes pour m'en sortir: 3 | genre: retour surprenant
ecrans-vus:
  - accueil : 1
  - Pad Live : 2
  - feuille Tempo : 6
  - boutons de « Diğer » : 8
  - Bloklar : 9
  - Bloklar en plein écran : 11
  - Canlı pad'ler : 15
  - Şarkı sürümleri : 33
  - étiquettes d'aide « ? » : 47
  - question « Kayıt iptal edilsin mi? » : 51
maladresses:
  - geste: 31 | flèche retour en pleine prise | l'appli m'a aidé : la prise continue et « ■ Durdur » reste visible sur Bloklar
  - geste: 62 | appui long sur REC pour chercher de l'aide | pas d'aide, une prise part ; « İptal » m'a ensuite rendu mon morceau (#65)
fonctions:
  - fonction: LIV-008 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #5 | pourquoi: « + » donne 125 ; toucher le nombre ouvre une feuille complète (#6), 120 appliqué (#7)
  - fonction: LIV-009 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 4 | preuve: #10 | pourquoi: 8 à 6 lignes ; plein écran #11, sortie par la même icône #12 ; la grille est cachée derrière « Diğer » puis « Bloklar »
  - fonction: LIV-011 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #26 | pourquoi: 2:03 jouées, « Şarkı yazıldı: 1 bölüm, 0 ayar », 62 mesures ; la phrase ne dit ni la durée ni ce qui a été ajouté (#39)
  - fonction: LIV-012 | trouvee: seul | gestes: 1 | marche: oui | facile: 3 | faite: 4 | preuve: #40 | pourquoi: « Arkasına ekle » donne 68 mesures (#40), « Yeni sürüm » un morceau à part (#57) ; choix absent avant le premier morceau, sur l'écran des pads et sous le bandeau de prise
  - fonction: LIV-013 | trouvee: seul | gestes: 1 | marche: en partie | facile: 5 | faite: 3 | preuve: #52 | pourquoi: « Dinle » part au début de ce que je viens de jouer (#43) ; « İptal » rend les 68 mesures (#53), mais son message annonce trop et le bouton disparaît si on supprime une autre version (#59)
  - fonction: LIV-015 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 3 | preuve: #34 | pourquoi: ramener marche et propose « Geri al » ; ✕ supprime sans question ni retour (#41, #58) ; on ne peut pas écouter depuis la liste
creation: en partie | ce que j'ai fait: prise de 2:03 aux pads (boucles, claps, basse coupée puis remise), réécoutée et gardée, puis allongée à 68 mesures ; comparée à une autre prise par l'heure et le nombre de mesures seulement, pas à l'oreille
note-navigation: 4 | meilleur ecran: Şarkı sürümleri | pire ecran: Canlı pad'ler | phrase: « J'enregistre en un geste et je retrouve mes versions, mais la petite croix efface pour de bon sans demander. »
abandon: jamais
incidents-banc:
  - geste: 3 | attente: 0 | vu: image refusée (plafond d'une image pour 5 gestes) : normal
  - geste: 17 | attente: 0 | vu: ma faute de méthode : #17 envoyé avec la lecture de l'image de #16, puis #18, #19 et #20 envoyés ensemble, sans lire l'écran entre deux ; un geste à la fois ensuite
  - geste: 24 | attente: 66 | vu: « attends 66 » n'a fait avancer le compteur REC que d'environ 35 s (0:53 à 1:28) ; attente sans doute plafonnée, pas compté comme défaut
  - geste: 66 | attente: 0 | vu: verdict du banc « partielle (premier son en 2 gestes, visé : 1) » ; de mon côté le pad a sonné à son premier toucher (#4), après ouverture de Pad Live (#2) et une attente (#3) ; arrêt (#13, #66) et prise (#26) obtenus
  - geste: 65 | attente: 0 | vu: outils hors human-act.py : Read (fiche, consignes, images du siège), ls du dossier du siège, ls et grep des écrans gardés dans le siège (après fin, pour vérifier mes citations), sed et cat pour relire et corriger ce rapport, écriture de ce rapport
defauts:
  - geste: 41 | ecran.vu: 41 | cible: icône ✕ | geste.type: touche
    attendu: une question ou un « Geri al » avant de perdre une version | obtenu: la version disparaît aussitôt, sans question ni retour visible, alors qu'annuler une prise en pose une
    symptome: incompris | gravite: finition | revu: oui: ecran 58 | banc?: non | promesse: -
  - geste: 42 | ecran.vu: 42 | cible: texte « Kapat » | geste.type: touche
    attendu: « İptal » toujours là pour la prise que je viens de faire | obtenu: après suppression d'une autre version, le bandeau n'a plus que « Dinle » et « Sürümler » ; il faut passer par « Geri getir »
    symptome: rien | gravite: contourne-en-2-gestes | revu: oui: ecran 59 | banc?: non | promesse: P080
  - geste: 51 | ecran.vu: 51 | cible: texte « Kaydın yazdığı şarkı ve “Canlı pad'ler” parçası silinecek. » | geste.type: touche
    attendu: le message dit ce qui va partir | obtenu: il annonce la suppression de la piste « Canlı pad'ler », mais les deux pistes de ce nom et le morceau de 68 mesures restent (#52, #53) : on craint de perdre ses autres prises
    symptome: texte-faux | gravite: finition | revu: oui: ecran 65 | banc?: non | promesse: P080
  - geste: 32 | ecran.vu: 32 | cible: texte « Canlı pad'ler » | geste.type: touche
    attendu: deux prises, deux noms | obtenu: deux colonnes voisines portent exactement le même nom
    symptome: incompris | gravite: finition | revu: oui: ecran 65 | banc?: non | promesse: -
  - geste: 26 | ecran.vu: 35 | cible: texte « Kaydının canlı pad'leri “Pads live” ses kanalında. » | geste.type: touche
    attendu: un conseil en turc avec le nom affiché | obtenu: il cite “Pads live” alors que la colonne s'appelle « Canlı pad'ler »
    symptome: texte-faux | gravite: finition | revu: oui: ecran 35 | banc?: non | promesse: -
  - geste: 35 | ecran.vu: 35 | cible: texte « Anladım » | geste.type: touche
    attendu: le conseil laisse voir la grille | obtenu: il cache « Kutular », « Başlatma noktası » et le nom des colonnes jusqu'à « Anladım » (#36)
    symptome: cache | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 16 | ecran.vu: 16 | cible: bouton « Durdur » | geste.type: touche
    attendu: deux boutons séparés | obtenu: « Durdur » et le rond « Hepsini durdur » se chevauchent en haut à droite ; quatre arrêts différents sur cet écran
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 35 | ecran.vu: 35 | cible: texte « A ölçü 1/62 » | geste.type: touche
    attendu: la lettre de la partie entière | obtenu: le « A » est rogné au-dessus de « ölçü 1/62 » (à l'image ; entier quand la partie tourne en boucle, image 65)
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 15 | ecran.vu: 26 | cible: texte « 1.4 » | geste.type: touche
    attendu: la position avance pendant la prise | obtenu: sur Canlı pad'ler elle reste à 1.4 de #15 à #26 alors que REC atteint 2:03
    symptome: rien | gravite: finition | revu: non | banc?: horloge | promesse: -
mots-faux:
  - ecran: 14 | vu: Break: ■. | attendu: un mot turc clair qui dit à quoi sert ■
  - ecran: 26 | vu: Pads live | attendu: Canlı pad'ler
