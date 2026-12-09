code testé : ec08163f2b6abaa6690c5d5d1780594fdf0cc954
joué par : sous-agent neuf
siege: a | profil: t15-Ba | lang: de | device: phone | font: 100 | mode: pro
mission: mon-morceau | buts: son, melodie, structure
promesse: id=P030 | texte: (non vue telle quelle ; vu « Wähl einen Stil: Ich baue die Drums und dann die Teile des Songs. Du kannst alles ändern. ») | ecran: 4 | tenue: pas vue | pourquoi: la phrase n'apparaît pas sur mon chemin ; dans les faits le morceau Deep House avait drums, basse, accords (Song-Akkorde) et un Lead avec 6 notes (écran 20), puis le Guide dit « Hör ihn dir an und mach ihn zu deinem »
promesse: id=P034 | texte: « Tippe auf einen Sound: Er ersetzt den Sound dieser Spur im ganzen Song. » | ecran: 15 | tenue: oui | pourquoi: Lead → ♪ Sound → « Rechteck-Lead » en un toucher, bandeau « Neuer Sound: Rechteck-Lead » avec Abbrechen (écran 16)
promesse: id=P037 | texte: « Fill am Ende » / « Break danach · 4 Takte » / « Build-up davor · 4 Takte » (menu de l'appui long) | ecran: 27 | tenue: oui | pourquoi: appui long sur une partie de la Timeline ouvre le menu, Fill, Break et Build-up ajoutés (écrans 28, 29, 36) ; mais le Fill se retrouve après le Break (voir défaut) et l'appui long dans l'onglet « Teile » n'ouvre pas ce menu
hesitations:
  - ecran: 12 | cherchais: la piste de la mélodie | regarde: il a fallu faire glisser la rangée des pistes deux fois ; la mélodie s'appelle « Lead Voix 1 · Voix découpées », rien ne dit « Melodie »
  - ecran: 17 | cherchais: les notes de la mélodie | regarde: la grille des notes est presque toute sous le Guide, il faut faire défiler la page ; dans « Build-up 2 » elle affiche « 0 Noten » sans dire que la mélodie est dans d'autres parties
  - ecran: 24 | cherchais: ce que fait « Ghost-Bass » (touché par erreur) | regarde: le bouton s'allume, rien ne change dans la grille, aucune explication ; retouché pour l'éteindre
abandon: jamais
incidents-banc:
defauts:
  - geste: #29 | ecran.vu: 31 | cible: texte « Plan: Intro 2 → Break → Intro 2 → Intro ×2 → Groove → … » | geste.type: touche
    attendu: « Fill am Ende von E · Intro 2 » puis « Break danach » : Intro 2 avec son Fill à la fin, puis le Break | obtenu: le Break s'insère entre Intro 2 (7 Takte) et son Fill d'une mesure ; le Fill se retrouve après le Break, rangé dans « A · Intro 9 Takte · Stücke zeigen (3) », et le plan ne montre aucun « Fill »
    symptome: incompris | gravite: finition | revu: oui: ecran 32 | banc?: non | promesse: P037
  - geste: #33 | ecran.vu: 33 | cible: texte « C · Drop 16 Takte  ·  Stücke zeigen (5) » | geste.type: appui-long
    attendu: appui long sur une partie ouvre « Fill / Break / Build-up » comme dans la Timeline | obtenu: dans l'onglet « Teile », l'appui long ne fait que déplier les « Stücke » ; le menu n'existe qu'en Timeline
    symptome: incompris | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: P037
  - geste: #27 | ecran.vu: 27 | cible: bouton (courbe qui monte) « Build-up davor · 4 Takte » [désactivé] | geste.type: appui-long
    attendu: savoir pourquoi la Montée est grisée sur la première partie | obtenu: bouton grisé sans aucune explication
    symptome: sans-aide | gravite: finition | revu: non | banc?: non | promesse: P037
  - geste: #17 | ecran.vu: 17 | cible: dessin « Notenraster: 0 Noten » [coupé] | geste.type: touche
    attendu: voir les notes de la mélodie en ouvrant « Noten » | obtenu: la grille est coupée sous le Guide (quelques pixels visibles), il faut défiler ; et la partie en cours de lecture (Build-up 2) a 0 note sans indication d'où est la mélodie
    symptome: cache | gravite: contourne-en-3-gestes | revu: oui: ecran 20 | banc?: non | promesse: -
  - geste: #24 | ecran.vu: 24 | cible: bouton « Ghost-Bass » [sélectionné] | geste.type: touche
    attendu: une aide ou un effet visible quand on l'active | obtenu: rien ne change, aucune explication (maladresse : la sortie se fait en retouchant le bouton, sans aide de l'appli)
    symptome: sans-aide | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #39 | ecran.vu: 39 | cible: texte « Erledigt: Build-up von 4 Takten vor A · Intro » | geste.type: touche
    attendu: le bandeau « Erledigt … Abbrechen » disparaît une fois la feuille fermée ou après être sorti du projet | obtenu: il couvre toujours le nom du projet et le bouton ▶ « dieser Teil » en haut, même après retour à l'accueil et retour dans le projet (écrans 30, 37, 39)
    symptome: cache | gravite: finition | revu: oui: ecran 39 | banc?: temps | promesse: -
  - geste: #6 | ecran.vu: 7 | cible: texte « Damit es wirklich nach Deep House klingt: Roland TR-909, Sélection House, Voix découpées, Deep house (8,3 MB). » | geste.type: touche
    attendu: noms des sons en allemand | obtenu: noms français non traduits, repris sur les pistes (« Stab 1 · Sélection House », « Voix 1 · Voix découpées »)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 12 | banc?: non | promesse: -
mots-faux:
  - ecran: 4 | vu: Akai MPC60 · 1 Sounds | attendu: 1 Sound
  - ecran: 7 | vu: Sélection House | attendu: House-Auswahl
  - ecran: 12 | vu: Voix découpées | attendu: Geschnittene Stimmen / Vocal-Chops
  - ecran: 7 | vu: Komplett etwa 3 Min. 10 | attendu: Komplett etwa 3:10 Min.
