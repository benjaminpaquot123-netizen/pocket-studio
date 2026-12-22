code testé : 1362876e7821f4c16ae244144589d77ba8490e87
joué par : sous-agent neuf
siege: e | profil: t181-De | lang: es | device: phone411 | font: 100 | mode: pro
mission: synthe | buts: son, regle, garde
promesse: id=P053 | texte: « Escríbeme una melodía » : « Una pista Melodía con 4 compases ya escritos en la tonalidad de la canción. “Deshacer” la quita. » | ecran: 40 | tenue: oui | pourquoi: la piste Melodía est écrite dans le ton d'un seul toucher (41) et « Deshacer » l'enlève bien (52) ; mais le compte annoncé (4 mesures) est faux, j'en vois 8 remplies (51), voir défaut 1
promesse: id=P058 | texte: « Acordes » (grille de Notas) ; « Copiar en los compases siguientes » jamais affiché | ecran: 14 | tenue: pas vue | pourquoi: première moitié tenue (un toucher = 3 notes, écrans 14, 60, 101) ; la copie sur les mesures suivantes n'est jamais apparue (cherchée écrans 49-51, 54-55, 61, 66, 98, 101)
perdu:
  - geste: 29 | ecran: 29 Sonidos | je voulais: donner une ambiance à ma piste | j'ai touché: « Pad cálido » (onglet de la piste, menu) | attendu: un choix d'ambiances ou d'effets | obtenu: le menu de la piste, sans ambiance ni effets ; ils sont dans Mix, sous le nom de la piste | gestes pour m'en sortir: 4 | genre: introuvable
  - geste: 37 | ecran: 37 Sonidos | je voulais: ajouter une deuxième piste | j'ai touché: la flèche au bout des onglets de piste (603,186) | attendu: la suite des onglets | obtenu: rien ; il faut glisser la rangée pour voir « + Pista » | gestes pour m'en sortir: 2 | genre: cul-de-sac
  - geste: 48 | ecran: 48 Notas | je voulais: recopier mon accord sur les mesures suivantes | j'ai touché: « 1 » (numéro de mesure) | attendu: une offre de copie sur les mesures suivantes | obtenu: une rangée à faire glisser (Duplicar, Copiar, Pegar compás N…), où N change pendant la lecture | gestes pour m'en sortir: 3 | genre: introuvable
ecrans-vus:
  - Accueil : 1
  - Nueva canción : 2
  - ¿Simple o Pro? : 3
  - Sonidos, Batería : 4
  - Sonidos, Sinte, Teclado : 5
  - Sonidos, Notas (grille) : 12
  - Escala y acordes : 17
  - Fiche « Sonido » (catégories, Pads, Leads) : 26
  - Menu de la piste : 30
  - Mix : 32
  - Fiche de la piste dans Mix (Efectos, Ambientes ya listos) : 33
  - Añadir una pista : 40
  - Menu de la note (appui long) : 61
  - Étiquettes d'aide du « ? » : 66
  - Guardar este sonido (nom) : 73
  - Enregistrement en cours, « Tu toma » : 87
  - Aide « Grabar con el teclado » : 98
maladresses:
  - geste: 29 | mauvais bouton : ouvert le menu de la piste au lieu des ambiances, puis retour | retour propre, rien de changé, mais aucun indice vers Mix
  - geste: 75 | parti au milieu du nommage du son avec « retour » | l'appli m'a aidé : la fiche Sonido revient intacte, rien d'enregistré ni de perdu
  - geste: 95 | touché « − » de Bucle en visant « Acordes » | la boucle passe de 8 à 7 sans message ; « Deshacer » a tout remis en un geste
fonctions:
  - fonction: SYN-001 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #4 | pourquoi: un toucher sur l'onglet de la piste, le clavier et les notes suivent (revu #68)
  - fonction: SYN-136 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 3 | preuve: #70 | pourquoi: « Al azar » change le son à chaque toucher, mais ne dit pas lequel est sorti
  - fonction: SYN-086 | trouvee: seul | gestes: 7 | marche: oui | facile: 4 | faite: 3 | preuve: #18 | pourquoi: Menor puis Crear « Acordes » écrit 4 mesures d'accords tristes ; section basse dans la page et aucun message ne dit que c'est écrit
  - fonction: SYN-087 | trouvee: seul | gestes: 5 | marche: oui | facile: 4 | faite: 4 | preuve: #23 | pourquoi: arpège ↑, vitesse 1/8 et strum Ligero s'allument ; le mini clavier cache le bas des réglages
  - fonction: SYN-018 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #87 | pourquoi: les notes sont jouées et comptées (1 à 4) ; le clavier descend sous le doigt à la première note et un message reste dessus
  - fonction: MOR-096 | trouvee: seul | gestes: 5 | marche: oui | facile: 3 | faite: 4 | preuve: #33 | pourquoi: cherchée d'abord dans le menu de la piste ; dans Mix, « Sueño » se pose d'un toucher et montre ce qu'il règle
creation: finie | ce que j'ai fait: accords en do mineur écrits par l'appli (Pad cálido, arpège 1/8, strum Ligero, ambiance Sueño à Espacio 77 %), puis 4 notes jouées au clavier avec un son tiré au hasard, gardé sous « Lead raro »
note-navigation: 4 | meilleur ecran: Escala y acordes (17) | pire ecran: Sonidos, Teclado pendant la prise (92) | phrase: tout se trouve vite, mais ça bouge et ça recouvre le clavier juste quand je joue
abandon: jamais
incidents-banc:
  - geste: 74 | attente: 0 | vu: « ecris » sans effet, le champ n'avait plus de curseur après ✕ ; refait en touchant le champ (#77-#78), bon
  - geste: 10 | attente: 0 | vu: ma faute, sortie passée dans `head` (BrokenPipe), le geste est bien passé
  - geste: 102 | attente: 0 | vu: verdict du banc « mission synthe : partielle (un son sur une seule piste avec des notes, 2 pistes de synthé jouées) » ; de mon côté j'ai vu changer le son des deux pistes (Pad cálido #28, Lead raro #70-#79), les deux avec des notes à la fin
  - geste: 102 | attente: 0 | vu: outils hors human-act.py : cat/ls de la consigne et de mon dossier, Read de mes images, grep/awk/cut sur les sorties, le journal, les mesures et les écrans de mon dossier, écriture de rapport.md (cat, sed, perl) ; un `git status` en lecture après la fin (écart à la consigne « no git », rien changé) ; son non jugé (moteur de remplacement)
defauts:
  - geste: 40 | ecran.vu: 41 | cible: « Escríbeme una melodía » | geste.type: touche
    attendu: 4 mesures écrites, comme le disent le bouton et le message | obtenu: 32 notes réparties sur les 8 mesures de la boucle, les mesures 5 à 8 différentes des 4 premières
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 51 | banc?: non | promesse: P053
  - geste: 81 | ecran.vu: 85 | cible: « Sonido guardado en tus favoritos: “Lead raro”. » | geste.type: touche
    attendu: le message disparaît seul après quelques secondes | obtenu: il reste de l'écran 82 à 93, même pendant la prise, et couvre le bas des touches du clavier jusqu'à « Entendido »
    symptome: cache
    gravite: contourne-en-1-gestes | revu: oui: ecran 92 | banc?: non | promesse: -
  - geste: 6 | ecran.vu: 7 | cible: « Do 3 » | geste.type: touche
    attendu: le clavier reste en place pendant que je joue | obtenu: à la première note, « Guardar lo que acabo de tocar » s'agrandit et le clavier descend d'environ 96 px ; à la première note enregistrée il descend encore d'environ 16 px
    symptome: perdu
    gravite: finition | revu: oui: ecran 88 | banc?: non | promesse: -
  - geste: 31 | ecran.vu: 32 | cible: « Acid 303 » | geste.type: touche
    attendu: dans Mix, seulement les pistes de ma chanson | obtenu: une tranche « Acid 303 » que je n'ai jamais créée et qui n'a pas d'onglet dans Sonidos
    symptome: incompris
    gravite: finition | revu: oui: ecran 36 | banc?: non | promesse: -
  - geste: 70 | ecran.vu: 71 | cible: « Al azar » | geste.type: touche
    attendu: le nom du son tiré, ou un message | obtenu: « Lead » n'est plus choisi, mais ni nom ni message ne dit quel son est sorti
    symptome: incompris
    gravite: finition | revu: oui: ecran 72 | banc?: non | promesse: -
  - geste: 24 | ecran.vu: 25 | cible: « Reproducir esta parte » | geste.type: touche
    attendu: le mini clavier que je viens de replier reste replié | obtenu: il se rouvre tout seul et passe sur la rangée Strum que je réglais (lu aux positions du texte, sans image)
    symptome: perdu
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 18 | ecran.vu: 19 | cible: « Acordes » | geste.type: touche
    attendu: un message qui dit que les accords sont écrits et où, comme pour la mélodie | obtenu: les accords sont écrits plus haut dans la page, sans aucun message
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 33 | ecran.vu: 36 | cible: « Guía  · Pon un ritmo 8 % » | geste.type: touche
    attendu: l'avancement monte ou reste égal quand j'ajoute une ambiance | obtenu: il passe de 9 % (écran 32) à 8 % (écran 36)
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 37 | ecran.vu: 38 | cible: flèche au bout des onglets de piste (603,186) | geste.type: touche
    attendu: la rangée avance vers « + Pista » | obtenu: rien ne bouge, il faut glisser la rangée
    symptome: rien
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 49 | ecran.vu: 50 | cible: « Pegar compás N » | geste.type: glisse
    attendu: coller dans une mesure que je choisis | obtenu: le numéro suit la lecture (« Pegar compás 8 » écran 49, « 1 » écran 50) : la cible change pendant que je vise
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 92 | vu: Rehacer (dans la carte « Tu toma », pour refaire la prise ; le même mot en bas veut dire rétablir) | attendu: Repetir la toma
