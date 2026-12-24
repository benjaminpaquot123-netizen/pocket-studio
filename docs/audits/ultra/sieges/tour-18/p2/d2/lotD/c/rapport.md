code testé : 75132bcc9106b5f0918fbc60988e0178810163ba
joué par : sous-agent neuf
siege: c | profil: t182-Dc | lang: pt-BR | device: tablet11Land | font: 100 | mode: pro
mission: mon-morceau | buts: son, melodie, structure
promesse: id=P024 | texte: « Structure : les parties du morceau sur la ligne du temps ; deux touches sur un bloc l'ouvrent. » (phrase du brief, pas relevée mot pour mot à l'écran) | ecran: 58 | tenue: oui | pourquoi: deux touches sur le bloc « J · Drop 2 » (#58), puis sur « B · Groove » (#61), ouvrent bien la partie touchée ; mais si le morceau joue, la page glisse ensuite vers une autre partie (défaut 2)
perdu:
  - geste: 13 | ecran: 13 Estrutura > Partes | je voulais: écrire la longueur du bout | j'ai touché: « 6 comp. » | attendu: un champ pour écrire le nombre | obtenu: rien | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: 18 | ecran: 18 Estrutura > Partes | je voulais: modifier les 4 passages du Drop | j'ai touché: « Todas as 4 » | attendu: un endroit où modifier, ou une phrase qui le dit | obtenu: la fiche se ferme, le Drop tourne en boucle, rien n'explique la suite | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: 31 | ecran: 31 fiche de partie | je voulais: retirer le Trecho 7 | j'ai touché: ⋮ du « Trecho 7 » | attendu: un bouton pour retirer | obtenu: une fiche titrée « Parte 18 · J · Drop 2 », sans « Tirar » visible ; il est plus bas, il faut défiler | gestes pour m'en sortir: 1 | genre: introuvable
  - geste: 38 | ecran: 38 fiche de partie | je voulais: dupliquer tout le Break | j'ai touché: ⋮ de « D · Break 16 comp. » | attendu: la fiche des 16 mesures | obtenu: la fiche « Parte 19 · D · Break », « 7 comp. » : le premier bout seulement | gestes pour m'en sortir: 5 (dupliquer, puis retirer la copie de 7 mesures) | genre: bouton ambigu
  - geste: 59 | ecran: 59 Sons, notes de la partie | je voulais: regarder la partie que je venais d'ouvrir | j'ai touché: rien, j'attendais 5 s | attendu: rester sur « J · Drop 2 » | obtenu: la page est passée seule à « K · Drop 3 » | gestes pour m'en sortir: 1 | genre: perdu
ecrans-vus:
  - accueil : 1
  - Nova música : 2
  - Simples ou Pro : 3
  - Faça uma música pra mim : 4
  - Estrutura > Linha do tempo : 7
  - Estrutura > Partes : 8
  - fiche de partie (⋮) : 14
  - Sons : 19
  - panneau Som de Stabs : 21
  - Notas de Stabs : 23
  - Mix : 63
maladresses:
  - geste: 52 | retour en pleine confirmation de « Tirar » | l'appli m'a aidé : la fiche se ferme, rien n'est perdu ni retiré
  - geste: 63 | touché l'onglet Mix par erreur en travaillant la structure | l'appli m'a aidé : au retour (#64), la ligne du temps est comme je l'avais laissée
fonctions:
  - fonction: MOR-006 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #37 | pourquoi: « − » puis « + » sur la ligne de l'Intro : ×2 devient ×1 (8 mesures), puis revient à ×2
  - fonction: MOR-007 | trouvee: seul | gestes: 6 | marche: oui | facile: 4 | faite: 4 | preuve: #17 | pourquoi: « − » enlève une mesure en 1 geste avec un message clair ; écrire 3 marche, mais dans la fiche ⋮, pas sur le nombre affiché
  - fonction: MOR-008 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #83 | pourquoi: ouvrir les bouts (#10), jouer le groupe Drop (#11), replier le Groove (#83) : une touche chacun
  - fonction: MOR-030 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 3 | preuve: #47 | pourquoi: ma note ajoutée se retrouve dans l'autre passage du Drop (21 notes) ; mais « Todas » ferme la fiche sans dire où modifier
  - fonction: MOR-041 | trouvee: seul | gestes: 2 | marche: en partie | facile: 4 | faite: 3 | preuve: #39 | pourquoi: le bout est bien copié juste après ; depuis la ligne d'un groupe, seul le premier bout l'est (16 → 23 mesures, revu au #81 : 8 → 12)
  - fonction: MOR-043 | trouvee: seul | gestes: 4 | marche: oui | facile: 4 | faite: 4 | preuve: #56 | pourquoi: la partie part après confirmation ; « Tirar » est caché plus bas et aucun message ne dit que c'est fait
creation: finie | ce que j'ai fait: premier Drop raccourci de 32 à 21 mesures, second Drop de 32 à 25, dernier Groove varié sans batterie, son de Stabs changé pour Hoover, une note Fá ajoutée : le morceau passe de 5:20 à 4:47
note-navigation: 4 | meilleur ecran: Estrutura > Partes | pire ecran: fiche de partie (⋮) | phrase: Je raccourcis mon morceau sans chercher, mais les boutons d'un groupe n'agissent que sur son premier bout, et on ne me le dit pas.
abandon: jamais
incidents-banc:
  - aucun écran manqué, aucune attente anormale
  - outils utilisés hors human-act.py : cat (brief, consignes, rapport.md), un ls du dossier du siège, lecture des captures png du banc, un cat >> puis une lecture et une écriture de rapport.md
  - consigne non tenue trois fois : deux appels envoyés dans un même message (vers #8-#9 : un glissé et « regarde image » ; au #45 : lecture d'une capture et « regarde ») ; à la fin : écriture du rapport et « fin » ; jamais deux gestes enchaînés
  - après « fin » : un sed pour corriger ces lignes, une lecture de mesures.json
defauts:
  - geste: 22 | ecran.vu: 25 | cible: « Hoover » (panneau Som de Stabs) | geste.type: touche
    attendu: changer le son de Stabs ne change pas les accords écrits du morceau | obtenu: « Acordes da música » pour D · Break passe de « Fá m Fá m Fá m Sol♭ Mi♭ m Mi♭ m Fá m Sol♭ » à « Fá m Fá m Fá m Fá m Mi♭ m Mi♭ m Fá m Fá m » ; annuler le son les ramène (#27), le rétablir les rechange (#28)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 28 | banc?: non | promesse: -
  - geste: 58 | ecran.vu: 59 | cible: bloc « J · Drop 2 » de la ligne du temps, touché deux fois pendant que le morceau joue | geste.type: touche
    attendu: rester sur la partie que j'ai ouverte | obtenu: sans rien toucher, la page passe à la partie qui joue (« K · Drop 3 » ; la deuxième fois B · Groove devient « L · Drop 4 ») : on risque de modifier la mauvaise partie
    symptome: mauvais-ecran | gravite: contourne-en-1-gestes | revu: oui: ecran 62 | banc?: non | promesse: P024
  - geste: 39 | ecran.vu: 39 | cible: icône ⋮ de « D · Break 16 comp. », puis « Duplicar » | geste.type: touche
    attendu: la fiche et la copie du groupe entier, 16 mesures | obtenu: la fiche et la copie du premier bout seulement, 7 mesures ; revu avec « H · Subida 8 comp. » : fiche « 4 comp. », le groupe passe à 12
    symptome: incompris | gravite: contourne-en-5-gestes | revu: oui: ecran 81 | banc?: non | promesse: -
  - geste: 18 | ecran.vu: 18 | cible: bouton (crayon) « Todas as 4 » | geste.type: touche
    attendu: être mené à l'endroit où modifier, ou lire que mes changements vaudront pour les 4 passages | obtenu: la fiche se ferme, la partie tourne en boucle, aucun message ; il faut deviner d'aller dans Sons
    symptome: incompris | gravite: contourne-en-1-gestes | revu: oui: ecran 79 | banc?: non | promesse: -
  - geste: 34 | ecran.vu: 34 | cible: « Tirar a parte da música » | geste.type: touche
    attendu: un message « Feito » avec Desfazer, comme pour la durée | obtenu: la fiche se ferme sans un mot
    symptome: incompris | gravite: finition | revu: oui: ecran 56 | banc?: non | promesse: -
  - geste: 34 | ecran.vu: 34 | cible: « Tirar a parte da música » (Trecho 7 du Drop, 7 mesures) | geste.type: touche
    attendu: la partie retirée part en entier | obtenu: un bout d'une mesure, « mistura de faixas de outras partes », reste seul après elle ; il faut le retirer à part
    symptome: incompris | gravite: contourne-en-4-gestes | revu: oui: ecran 56 | banc?: non | promesse: -
  - geste: 69 | ecran.vu: 71 | cible: bouton « 2 · + baixo » de « Parte 9 · B · Groove » | geste.type: touche
    attendu: seul ce passage change, ou le message dit que les autres changent aussi | obtenu: « Feito: energia 2 em B · Groove » ; le Trecho 3 est passé lui aussi à l'énergie 2, sans que ce soit dit ; « Só esta » d'abord l'évite
    symptome: incompris | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: 56 | ecran.vu: 56 | cible: étiquette du haut « Drop 4 em loop comp. 8/8 » | geste.type: touche
    attendu: l'étiquette dit ce qui joue | obtenu: elle annonce une boucle alors que « Loop » est « desligado » et que le morceau joue ; revu avec « Drop 2 em loop comp. 8/8 », juste de nouveau au #59
    symptome: texte-faux | gravite: finition | revu: oui: ecran 58 | banc?: temps | promesse: -
  - geste: 13 | ecran.vu: 13 | cible: texte « 6 comp. » entre − et + | geste.type: touche
    attendu: pouvoir écrire la longueur | obtenu: rien
    symptome: rien | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 20 | vu: « Sélection Techno » (français, dans « “Stab 1 · Sélection Techno” no teclado inteiro. ») | attendu: « Seleção Techno »
