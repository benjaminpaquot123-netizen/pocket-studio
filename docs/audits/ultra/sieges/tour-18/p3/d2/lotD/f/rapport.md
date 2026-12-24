code testé : cc3d34cc0a64e1da36286df35969be27f5cab745
joué par : sous-agent neuf

siege: f | profil: t183-Df (58 ans, accueil d'hôtel, niveau moyen, peur de tout effacer) | lang: it | device: phone411 | font: 100 | mode: simple
mission: exports | buts: spotify, club, retrouve
promesse: id=P106 | texte: « Condividi il brano (.zip) » puis « Brano importato: “Notte in hotel”. Toccalo per aprirlo. » | ecran: 28 | tenue: oui | pourquoi: le .zip est parti (#21, #22), l'import a ajouté un morceau à la liste et dit son nom (#27), il s'ouvre (#28)
perdu:
  - geste: #7 | ecran: 8 Condividi | je voulais: vider le champ pour donner un nom au fichier | j'ai touché: icône ✕ | attendu: un champ vide, rien d'autre | obtenu: « Rinomina anche il brano » s'est coché tout seul (la phrase de l'écran 10 l'explique ensuite bien) | gestes pour m'en sortir: 0 | genre: retour surprenant
  - geste: #19 | ecran: 20 Condividi | je voulais: faire tout de suite la version club | j'ai touché: Chiudi | attendu: la page comme avant, avec « Streaming » et « Club » | obtenu: ces deux boutons ne se voyaient plus (peut-être plus bas dans la page : je n'ai ni défilé doucement ni pris d'image) ; je les ai retrouvés sur l'autre morceau | gestes pour m'en sortir: 0 (pas cherché tout de suite) | genre: introuvable
  - geste: #26 | ecran: 27 I miei progetti | je voulais: voir mes morceaux | j'ai touché: Hard techno (dossier), devenu « Notte in hotel » | attendu: ma liste, sans surprise | obtenu: « Il primo ritmo dell'app, mai toccato, è nel cestino (30 giorni). » : je n'ai rien jeté, j'ai eu peur pour mon morceau | gestes pour m'en sortir: 0 | genre: perdu
  - geste: #35 | ecran: 36 Condividi | je voulais: renommer aussi le morceau importé, comme la première fois | j'ai touché: champ « Nome » | attendu: l'interrupteur « Rinomina anche il brano » | obtenu: « Il brano mantiene il suo nome “Notte in hotel”. », sans interrupteur ; renommé par I miei progetti › ⋮ › Rinomina | gestes pour m'en sortir: 6 | genre: introuvable
ecrans-vus:
  - Benvenuto : 1
  - Semplice o Pro? : 2
  - Fammi un brano, scelta dello stile : 3
  - Il mio brano : 6
  - Condividi (scheda) : 7
  - Preparo il tuo brano… : 12
  - scelta dell'app per inviare : 15
  - È pronto : 16
  - I miei file : 17
  - aiuto « Condividi il brano (.zip) » : 25
  - I miei progetti : 27
  - menu ⋮ del brano : 55
  - Rinomina : 56
  - Pronto a condividere? aperta da I miei progetti : 62
maladresses:
  - geste: #37 | parti au milieu de la préparation du fichier avec « Annulla » | en partie : retour à la page, morceau intact, mais aucun mot sur l'annulation et le nom tapé est perdu
  - geste: #48 | fermé le choix de l'appli sans rien envoyer | oui : « È pronto » dit que la copie est dans Music › BenStudio et propose « Vedi i miei file »
fonctions:
  - fonction: ACC-032 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #27 | pourquoi: « Importa un brano (.zip) » bien visible et message clair, mais le nouveau morceau porte le même nom que le mien
  - fonction: REM-109 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 5 | preuve: #21 | pourquoi: il faut descendre d'abord ; la ligne dit « Per un altro dispositivo » et son « ? » explique comment le rouvrir
  - fonction: REM-110 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #16 | pourquoi: les 3 fichiers sont là, datés, et se partagent ; seule l'écoute ▶ n'est pas partie (peut-être le banc)
  - fonction: REM-101 | trouvee: seul | gestes: 3 | marche: en partie | facile: 4 | faite: 3 | preuve: #9 | pourquoi: fichier et morceau renommés la première fois ; sur le morceau importé, seul le fichier change de nom, sans interrupteur visible
  - fonction: ACC-034 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 4 | preuve: #59 | pourquoi: le dossier en haut ouvre la liste et une touche ouvre le morceau ; deux cartes du même nom font hésiter
  - fonction: REM-098 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #6 | pourquoi: onglet « Condividi » toujours visible ; aussi par « Condividi il mio brano » dans la liste (#61)
creation: finie | ce que j'ai fait: un morceau hard techno « Notte in hotel » exporté en streaming, envoyé en .zip, puis le morceau de l'ami importé, exporté en club et renommé « Brano di Sam »
note-navigation: 4 | meilleur ecran: È pronto | pire ecran: Condividi (les réglages visibles changent d'une fois à l'autre) | phrase: « Mando tutto facilmente, ma se annullo devo riscrivere il nome. »
abandon: jamais
buts-selon-le-banc: mission exports non réussie : spotify non (−14,1 LUFS, crête 1,0 dBTP pour −1 au plus), club non (−10,9 LUFS pour −9 ±1, crête 3,3 dBTP) ; retrouve n'est pas dans la liste des manques. À l'écran, les deux fichiers sont faits et visibles dans I miei file.
incidents-banc:
  - geste: #14 | attente: 60 | vu: préparation du fichier longue (90 % puis 97 %) ; le banc signale 30 s réelles pour ce geste, banc?: temps
  - geste: #47 | attente: 270 (#45 à #47) | vu: préparation bloquée longtemps à 96-97 % ; le banc signale 30, 30 et 40 s réelles, banc?: temps
  - geste: #27 | attente: 0 | vu: le fichier de l'ami s'appelle « Le-morceau-de-Sam » mais fait la même taille (9865,9 Ko) que mon .zip et contient « Notte in hotel » : sans doute mon propre export resservi, banc?: fichier
  - geste: aucun | attente: 0 | vu: outils hors human-act.py : cat du brief et des consignes, Read de 3 images d'écran (1, 7 et 27), écriture de ce rapport, et après fin un ls/cat de mon dossier de siège pour les numéros #N
  - geste: aucun | attente: 0 | vu: écart de conduite de ma part : deux fois, deux appels d'outil dans le même message (image et lecture à l'écran 7 ; notes et geste #43)
defauts:
  - geste: #41 | ecran.vu: 42 | cible: bouton « Annulla » @ 504,795 | geste.type: touche
    attendu: retour à la page avec le nom que je viens de taper (« Notte di Sam ») | obtenu: le champ est revenu à « Notte in hotel », sans aucun mot ; si je relance sans regarder, le fichier part avec l'ancien nom
    symptome: perdu | gravite: contourne-en-2-gestes | revu: oui: ecran 38 | banc?: non | promesse: -
  - geste: #50 | ecran.vu: 51 | cible: icône ▶ @ 408,614 | geste.type: touche
    attendu: entendre le fichier que je viens de faire | obtenu: « L'ascolto non è partito. », sans raison ni quoi faire ; pareil sur le second fichier
    symptome: rien | gravite: finition | revu: oui: ecran 52 | banc?: son | promesse: -
  - geste: #48 | ecran.vu: 49 | cible: texte « Livello: più piano dell'obiettivo (Club) » @ 206,667 | geste.type: retour
    attendu: un fichier au niveau annoncé (« Volume: −6,0, forte, come la musica da club »), ou une phrase qui dit pourquoi non | obtenu: « Volume · −10,8 » et « più piano dell'obiettivo », sans explication ; l'écran dit aussi « Nessuna saturazione » alors que le banc mesure une crête de 3,3 dBTP
    symptome: incompris | gravite: finition | revu: non | banc?: son | promesse: -
  - geste: #27 | ecran.vu: 28 | cible: bouton « Notte in hotel proprio ora · 150 BPM · 224 batt. · 5:58 » @ 308,588 | geste.type: touche
    attendu: reconnaître le morceau importé à côté du mien | obtenu: deux cartes identiques (nom, tempo, durée), seul « APERTO » les distingue ; j'ai eu peur de me tromper de morceau
    symptome: incompris | gravite: finition | revu: oui: ecran 54 | banc?: fichier | promesse: -
mots-faux:
  - ecran: 16 | vu: Music › BenStudio | attendu: Musica › BenStudio (comme dans « I miei file », écran 17)
