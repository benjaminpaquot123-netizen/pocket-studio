code testé : 8a416633a656f9f60bd3fce6f82d27a8ebc14e80
joué par : sous-agent neuf

siege: b | profil: t181-Bb | lang: fr | device: phone | font: 100 | mode: pro
mission: remix-voix | buts: separe, decoupe, pose
promesse: id=P005 | texte: Choisis une chanson de l'appareil : l'appli la sépare en batterie, basse, voix et le reste. | ecran: 12 | tenue: oui | pourquoi: ma chanson est revenue en quatre boutons Batterie, Basse, Reste, Voix ; j'ai allumé la batterie seule (écran 15) et la basse seule (écran 47) ; qualité du son non jugée
perdu:
  - geste: #2 | ecran: 2, Remix | je voulais: choisir ma chanson | j'ai touché: bouton « Choisir une chanson » @ 294,373 | attendu: le choix du fichier | obtenu: trop haut pour mon pouce, deux essais ; seul « Télécharger le modèle (174 Mo) » est en bas | gestes pour m'en sortir: 2 | genre: introuvable
  - geste: #9 | ecran: 9, « Que faire de « Ma chanson préférée » ? » | je voulais: un morceau vide avec la chanson à côté | j'ai touché: icône ⊕ « Dans un nouveau morceau Un morceau vide ; la chanson t'attend dans le Remix pour en prendre des passages. » | attendu: un morceau vide | obtenu: hors de portée du pouce, deux essais ; j'ai fait « Annuler » | gestes pour m'en sortir: 2 | genre: introuvable
  - geste: #16 | ecran: 17 à 25, accueil puis morceau vide | je voulais: savoir où en est le démontage pendant que je commence autre chose | j'ai touché: retour | attendu: un signe quelque part (accueil ou morceau) | obtenu: aucun signe sur ces écrans ; en revenant au Remix (écran 26) plus rien en cours et aucun message : je ne sais pas si le second démontage a fini ou s'est arrêté | gestes pour m'en sortir: 9 | genre: perdu
  - geste: #21 | ecran: 22, morceau vide, onglet Sons | je voulais: aller au Remix depuis mon morceau vide | j'ai touché: onglet « Remix Séparer » @ 345,183 | attendu: la page Remix | obtenu: trop haut pour le pouce ; ni « Plus » ni « Structure » n'y mènent directement, retour par l'accueil | gestes pour m'en sortir: 4 | genre: trop de pas
  - geste: #29 | ecran: 30, morceau fait avec la chanson | je voulais: entendre ma chanson | j'ai touché: bouton ▶ « le morceau » @ 335,1062 | attendu: toute la chanson | obtenu: la batterie seule ; il faut descendre loin dans la page pour rallumer les pistes une par une | gestes pour m'en sortir: 9 | genre: perdu
  - geste: #49 | ecran: 50, Remix dans le morceau | je voulais: choisir une autre chanson | j'ai touché: bouton + «  Choisir une chanson » @ 294,816, vu à l'écran 48 | attendu: le choix du fichier | obtenu: après une lecture le bouton n'est plus là, et il ne revient pas à l'arrêt (écran 51) | gestes pour m'en sortir: 4 | genre: introuvable
  - geste: #81 | ecran: 82 | je voulais: un nouveau morceau à partir d'une chanson | j'ai touché: bouton (disque) « Extraire la voix d'une chanson » | attendu: choisir une chanson pour un nouveau morceau | obtenu: retour dans « Mon projet 1 », le morceau déjà ouvert | gestes pour m'en sortir: 1 | genre: bouton ambigu
ecrans-vus:
  - Accueil : 1
  - Remix, sans modèle : 2
  - Demande de téléchargement du modèle : 5
  - Remix, téléchargement en cours : 6
  - Que faire de la chanson : 9
  - Remix, chanson séparée : 12
  - Remix, « Lecture de… » en cours : 16
  - Nouveau morceau : 18
  - Simple ou Pro : 19
  - Morceau, onglet Sons (Batterie) : 20
  - Plus : 23
  - Structure, Parties : 24
  - Morceau, Sons, Remix : 29
  - Découper la chanson : 31
  - Structure, Ligne du temps : 44
  - Dans quel morceau : 59
  - Mettre la chanson dans mon projet : 60
  - Mes projets : 83
maladresses:
  - geste: #60 | sur « Mettre Ma chanson préférée dans mon projet », j'ai touché sans lire, en croyant toucher ▶, et j'ai validé avec « Mettre dans mon projet » | aidé : un message dit « Ta boucle devient un morceau aussi long que la chanson (0:40). ↶ Annuler la remet comme avant. »
  - geste: #16 | je suis parti en plein démontage de la chanson | pas aidé : aucun message en partant ni en revenant, mais la chanson déjà séparée était toujours là
  - geste: #11 | j'ai changé d'avis et annulé « Que faire de « Ma chanson préférée » ? » | aidé : la chanson séparée est restée sur la page Remix
fonctions:
  - fonction: REM-001 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #1 | pourquoi: grosse carte « Remix » sur l'accueil, elle dit ce qu'elle fait
  - fonction: REM-003 | trouvee: seul | gestes: 7 | marche: oui | facile: 4 | faite: 4 | preuve: #8 | pourquoi: poids du modèle et forfait mobile annoncés, puis le choix du fichier s'ouvre seul ; le premier « Choisir une chanson » est hors du pouce
  - fonction: REM-006 | trouvee: seul | gestes: 1 | marche: pas jugé | facile: - | faite: - | preuve: #6 | pourquoi: « Annuler » vu tout de suite, mais trop haut pour mon pouce dans mes 4 essais (téléchargement #6 et #7, séparation #27 et #55) : jamais pressé, donc effet inconnu
  - fonction: REM-007 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #15 | pourquoi: « Lecture de « Ma chanson préférée »… » sans pourcentage aux moments où je l'ai vu, et rien n'en parle hors de la page Remix ; durée du banc non jugée
  - fonction: REM-012 | trouvee: seul | gestes: 1 | marche: en partie | facile: 5 | faite: 1 | preuve: #29 | pourquoi: morceau de 20 mesures créé en une touche, mais il ne joue que la piste écoutée juste avant dans le Remix ; refait à l'écran 49
  - fonction: ACC-022 | trouvee: seul | gestes: 3 | marche: oui | facile: 5 | faite: 5 | preuve: #18 | pourquoi: « Je pars de zéro », puis Simple ou Pro, et le morceau vide est là
creation: en partie | ce que j'ai fait: chanson démontée, morceau vide commencé pendant un second démontage (un coup de kick), chanson mise ensuite dans ce morceau avec batterie, basse et voix rallumées, un bout de voix sur le pad 1 ; l'annulation du démontage n'a pas pu être faite
note-navigation: 3 | meilleur ecran: Dans quel morceau ? | pire ecran: Remix, pendant un téléchargement ou une séparation | phrase: Tout est bien rangé et bien expliqué, mais les boutons utiles sont trop hauts pour une main et mon morceau n'a gardé que la batterie sans me le dire.
abandon: jamais
incidents-banc:
  - geste: #90 | attente: 0 | vu: siège arrêté par le banc (« rien ne change, 5 écrans identiques ») après mes 4 glissés identiques envoyés sans lire les réponses ; c'est ma façon de jouer, pas un gel ; 87 gestes comptés sur 140. Le nouvel essai d'annulation prévu dans un morceau sans chanson n'a pas eu lieu
  - geste: #87 | attente: 0 | vu: sur « Nouveau morceau » avec « Autres façons de commencer » ouvert, le glissé 60,1190 vers 60,640 n'a pas fait défiler ; après « ↓ 1 autre », d'autres glissés défilaient (#77 à #80) ; cause inconnue, non classé en défaut
  - geste: #51 | attente: 0 | vu: erreur « Broken pipe » d'une commande coupée par mon « head » ; le geste est bien passé
  - geste: #1 | attente: 0 | vu: outils utilisés hors human-act.py : lecture des consignes, liste des dossiers du lot, lecture des images et de journal.txt et mesures.json de mon siège (journal lu une fois en cours de jeu, à l'écran 17, puis à la fin), un fichier de texte temporaire dans le scratchpad ; plusieurs gestes ont été enchaînés dans une même commande
defauts:
  - geste: #29 | ecran.vu: 30 | cible: bouton ▶ « le morceau » @ 335,1062 | geste.type: touche
    attendu: « Faire un morceau à partir de cette chanson … avec ses pistes prêtes » donne la chanson entière | obtenu: seule la batterie joue, voix, basse et reste sont coupés ; c'est la piste que j'avais écoutée dans le Remix ; refait avec la basse : seule la basse joue ; aucun message ne le dit
    symptome: incompris | gravite: contourne-en-9-gestes | revu: oui: ecran 49 | banc?: non | promesse: -
  - geste: #63 | ecran.vu: 64 | cible: choix « Toute la chanson, à partir de la brique A » [sélectionné] @ 294,570 | geste.type: touche
    attendu: toute la chanson dans mon morceau existant | obtenu: la basse seule joue, le choix d'écoute fait plus tôt est encore repris sans le dire (sans doute la même cause que le défaut précédent)
    symptome: incompris | gravite: contourne-en-5-gestes | revu: non | banc?: non | promesse: -
  - geste: #6 | ecran.vu: 7 | cible: bouton « Annuler » @ 294,385 | geste.type: touche
    attendu: arrêter le téléchargement, ou la séparation, d'une seule main | obtenu: hors de portée du pouce gauche, dans les deux cas, même au bord gauche du bouton ; rien en bas de l'écran pour annuler alors que la place est vide
    symptome: hors-pouce | gravite: mission-impossible | revu: oui: ecran 56 | banc?: non | promesse: -
  - geste: #9 | ecran.vu: 10 | cible: icône ⊕ « Dans un nouveau morceau Un morceau vide ; la chanson t'attend dans le Remix pour en prendre des passages. » @ 294,457 | geste.type: touche
    attendu: ouvrir un morceau vide avec la chanson | obtenu: hors de portée du pouce, deux essais ; les deux autres choix sont atteignables (écran lu en texte, pas d'image de ce panneau)
    symptome: hors-pouce | gravite: contourne-en-4-gestes | revu: oui: ecran 11 | banc?: non | promesse: -
  - geste: #12 | ecran.vu: 13 | cible: bouton ▶ «  Écouter » @ 138,520 | geste.type: touche
    attendu: écouter la chanson séparée | obtenu: hors de portée du pouce ; toucher le bas de « Batterie » lance quand même la lecture
    symptome: hors-pouce | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: #21 | ecran.vu: 22 | cible: onglet « Remix Séparer » @ 345,183 | geste.type: touche
    attendu: ouvrir le Remix depuis mon morceau vide | obtenu: hors de portée du pouce ; il faut repasser par l'accueil
    symptome: hors-pouce | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: #81 | ecran.vu: 82 | cible: bouton (disque) « Extraire la voix d'une chanson L'appli sépare une chanson en batterie, basse, voix et le reste : rejoue-la à ta façon. » → @ 294,1048 | geste.type: touche
    attendu: depuis « Nouveau morceau », choisir une chanson et partir sur un nouveau morceau | obtenu: l'appli rouvre « Mon projet 1 », déjà commencé, avec sa chanson déjà posée ; aucun nouveau morceau, aucun choix de chanson
    symptome: mauvais-ecran | gravite: contourne-en-4-gestes | revu: non | banc?: non | promesse: -
  - geste: #75 | ecran.vu: 76 | cible: texte « Nom du morceau : Mon projet 1  ✎ » @ 294,636 | geste.type: touche
    attendu: un nom libre pour le prochain morceau | obtenu: « Mon projet 1 » est proposé alors que ce morceau existe déjà ; je n'ai pas créé le morceau, donc je ne sais pas si l'appli change le nom ensuite
    symptome: incompris | gravite: finition | revu: oui: ecran 77 | banc?: non | promesse: -
mots-faux:
  - ecran: 16 | vu: Lecture de « Ma chanson préférée »… | attendu: Ouverture de « Ma chanson préférée »… (« lecture » fait croire que la chanson joue)
