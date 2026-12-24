code testé : 4e7f6d868e43fe48d39531e76d4582707cd1f923
joué par : sous-agent neuf
siege: f | profil: t183-Gf | lang: es | device: phone360 | font: 130 | mode: pro
mission: synthe | buts: son, regle, garde
promesse: id=P034 | texte: Toca un sonido: sustituye al de esta pista en toda la canción. | ecran: 8 | tenue: pas vue | pourquoi: aucune des deux phrases de la promesse lue mot pour mot, celle-ci est la plus proche ; le geste, lui, marche : un toucher change le son pendant que le morceau joue (#8, #21)
perdu:
  - geste: 7 | ecran: 7 Estructura | je voulais: ouvrir la fiche de la piste | j'ai touché: Bajo | attendu: la fiche de la basse | obtenu: directement le choix de son « Sonido de: Bajo » ; l'appui long (#12) donne la même chose, la fiche est derrière le ⋮ de l'onglet Sonidos | gestes pour m'en sortir: 10 | genre: perdu
  - geste: 22 | ecran: 22 Ficha: Bajo | je voulais: voir les autres parties | j'ai touché: → 45 más | attendu: la suite des parties | obtenu: rien, il faut glisser les pastilles | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: 19 | ecran: 19 Ficha: Bajo | je voulais: arrêter l'écoute de la piste seule | j'ai touché: ■ Detener | attendu: le morceau reprend, ou le silence | obtenu: la musique tourne en boucle sur Drop 2, je ne l'ai lu qu'à l'écran 41 et l'ai laissée ainsi | gestes pour m'en sortir: 0 | genre: retour surprenant
  - geste: 44 | ecran: 44 Favoritos | je voulais: renommer mon son gardé | j'ai touché: Mi sonido 1 (appui long) | attendu: un menu avec Renombrar | obtenu: le son est choisi et le panneau se ferme ; « Renombrar » du ⋮ (#68) renomme la piste, « ? » (#70) n'en dit rien | gestes pour m'en sortir: 34 | genre: introuvable
ecrans-vus:
  - Accueil : 1
  - Nueva canción (styles) : 2
  - Estructura : 7
  - Sonido de: Bajo (liste Bajos) : 8
  - Sonidos : 15
  - Menu ⋮ de la piste : 17
  - Ficha: Bajo : 18
  - Efectos · Bajo : 34
  - Historial (bas de la fiche) : 38
  - Categorías de sonidos : 43
  - Favoritos : 44
  - Ajustes del sonido : 47
  - Renombrar la pista : 69
  - Ayuda « ? » (étiquettes) : 71
  - Nom du son à garder : 74
  - Renombrar el sonido : 86
maladresses:
  - geste: 44 | appui long sur le son gardé pour le renommer : il a été choisi à la place | « Deshacer » était proposé
  - geste: 68 | touché Renombrar du menu, c'était celui de la piste ; Cancelar (#69) | rien de perdu
  - geste: 72 | touché Al azar en pleine recherche, la basse a changé de son | mon favori était resté, je l'ai remis (#96)
  - geste: 86 | vidé le nom puis fait retour | l'ancien nom est resté, « Guardar » était grisé tant que le champ était vide
fonctions:
  - fonction: TUT-109 | trouvee: seul | gestes: 11 | marche: en partie | facile: 3 | faite: 3 | preuve: #17 | pourquoi: son, couches, parties et effets y sont, mais l'historique reste vide après mes changements ; le nom de la piste mène au choix de son, pas à la fiche
  - fonction: TUT-110 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 1 | preuve: #18 | pourquoi: « ▶ Escuchar sola » se voit tout de suite, mais après Detener le morceau entier est devenu une boucle de Drop 2 ; le casque de Estructura (#10) n'a pas cet effet
  - fonction: TUT-111 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #21 | pourquoi: un toucher et la fiche montre Reese moderno ; le panneau se ferme à chaque choix, comparer oblige à le rouvrir
  - fonction: TUT-112 | trouvee: seul | gestes: 25 | marche: oui | facile: 3 | faite: 2 | preuve: #26 | pourquoi: chaque pastille coupe bien sa partie et le compte suit, mais 50 pastilles une par une, sans grouper les Break
  - fonction: TUT-113 | trouvee: seul | gestes: 6 | marche: oui | facile: 4 | faite: 5 | preuve: #35 | pourquoi: Ajustar los efectos ouvre la chaîne, Drive 55 → 72 %, et la fermeture ramène au même endroit de la fiche
  - fonction: SYN-137 | trouvee: seul | gestes: 29 | marche: en partie | facile: 1 | faite: 2 | preuve: #92 | pourquoi: garder (#38, #76), renommer (#92) et retirer (#93) marchent, mais Renombrar n'apparaît que sous un son gardé en cours, découvert par hasard, et jamais pour « Mi sonido 1 »
creation: en partie | ce que j'ai fait: basse coupée dans les 8 Break vus (16-19 et 32-35, « Suena en 42 partes de 50 »), son Reese moderno gardé et remis (« Mi sonido 1 »), Drive 72 % ; pastilles 46 à 50 pas vues, budget fini ; aucune partie ne s'appelle couplet, j'ai pris Break
note-navigation: 3 | meilleur ecran: Ficha: Bajo | pire ecran: Favoritos | phrase: tout ce que je veux sur la basse est dans une fiche, encore faut-il se rappeler qu'elle est derrière les trois points
abandon: ecran 118 | parce que budget fini (117 gestes comptés sur 120, arrêté par le banc)
incidents-banc:
  - geste: 28 | attente: 0 | vu: ma faute, pas le banc : commandes envoyées à deux dans un même bloc au lieu d'une par appel : #27 avec #28, #104 avec #105, #14 et #17 avec un « regarde image », #15 et #18 avec la lecture de l'image ; le second geste est donc parti sans que j'aie lu l'écran d'avant ; résultats normaux
  - geste: 118 | attente: 0 | vu: outils hors human-act.py, tous dans mon dossier de siège : lecture des captures, ls, écriture de rapport.md, et journal.txt ouvert une fois en cours de partie (#7-#8 ; il montre des noms internes) ; après la fin, relecture de journal.txt, mesures.json, gestes-human-act.tsv, images.txt et des textes d'écran et de son pour vérifier ce rapport
  - geste: 118 | attente: 0 | vu: verdict du banc : mission synthe partielle (un son sur une seule piste avec des notes, 7 pistes de synthé jouées) ; de mon côté : son choisi (#21), réglage changé (#35), son gardé sous un nom (#76)
  - geste: 99 | attente: 0 | vu: glisser les pastilles depuis x=500 ne fait rien (#99, #108), depuis x=490 ça marche
defauts:
  - geste: 54 | ecran.vu: 54 | cible: Ya está en tus favoritos | geste.type: touche
    attendu: garder mon réglage (Corte 232 → 493 Hz) sur le son favori, ou en faire un nouveau | obtenu: « Este sonido ya está en tus favoritos: “Mi sonido 1”. » ; en rechoisissant le favori, Corte est revenu à 232 Hz, réglage perdu
    symptome: texte-faux
    gravite: mission-impossible | revu: oui: ecran 67 (Corte à 1,6 kHz, même bouton ; pas retouché cette fois) | banc?: non | promesse: -
  - geste: 43 | ecran.vu: 44 | cible: Mi sonido 1 | geste.type: touche
    attendu: pouvoir renommer ce son gardé, qui est celui de la piste | obtenu: ni coche ni « Renombrar » pour lui, alors que « Bajo raro » les a (écran 85) ; la liste Bajos coche Reese moderno à sa place (écran 81)
    symptome: rien
    gravite: mission-impossible | revu: oui: ecran 83 | banc?: non | promesse: -
  - geste: 37 | ecran.vu: 38 | cible: Nada todavía: cada elección hecha aquí o por la Guía se anota aquí, y se recupera con un gesto. | geste.type: glisse
    attendu: mes choix de son, de parties et de Drive notés | obtenu: historique vide, même après avoir fermé et rouvert la fiche
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 104 | banc?: non | promesse: -
  - geste: 19 | ecran.vu: 20 | cible: ■ Detener | geste.type: touche
    attendu: le morceau entier reprend ou s'arrête | obtenu: la musique du projet joue en boucle (« Drop 2 en bucle » à l'écran 41), sans que la fiche le dise
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 22 | ecran.vu: 22 | cible: → 45 más | geste.type: touche
    attendu: voir les autres parties | obtenu: rien ; les 50 pastilles se glissent quatre ou cinq à la fois
    symptome: rien
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 38 | ecran.vu: 39 | cible: ↗ Guardar este sonido en mis favoritos | geste.type: touche
    attendu: un message et un nom à donner, comme dans Sonidos (écran 74) | obtenu: aucun message ; gardé d'office sous « Mi sonido 1 », vu seulement à l'écran 41
    symptome: rien
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 93 | ecran.vu: 94 | cible: ✕ | geste.type: touche
    attendu: rester dans Favoritos avec le son en moins | obtenu: le son est retiré, mais la liste saute à Bajos
    symptome: mauvais-ecran
    gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: 88 | ecran.vu: 89 | cible: Renombrar “Bajo raro” | geste.type: touche
    attendu: le nom actuel dans le champ, comme la première fois (écran 86) | obtenu: champ vide après un premier essai vidé puis quitté par retour
    symptome: rien
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 98 | ecran.vu: 99 | cible: Reese moderno | geste.type: touche
    attendu: le même nom partout | obtenu: la fiche dit Reese moderno, la pastille de la piste dit Mi sonido 1 (écran 97)
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 38 | vu: Volumen : baja | attendu: Volumen: baja
  - ecran: 94 | vu: Cancelar (à côté de « Favorito “Bajo corto” eliminado. ») | attendu: Deshacer, comme ailleurs dans l'appli
