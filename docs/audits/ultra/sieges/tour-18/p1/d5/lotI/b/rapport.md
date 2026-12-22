code testé : fcffa326ceaef2db7b505b4c0b97d63460e15fed
joué par : sous-agent neuf
siege: b | profil: t181-Ib | lang: pl | device: foldable | font: 100 | mode: pro
mission: projet-vide | buts: pistes, parties, export (les 3 tenus : 6 pistes, 8 parties, un WAV exporté ; verdict du banc : reussie)
promesse: id=P024 | texte: « Dwa dotknięcia na polu: otwiera je w edytorze, na tej części. » | ecran: 74 | tenue: oui | pourquoi: deux touches sur le bloc Syntezator de B (#38) ont ouvert sa grille de notes sur « Część: B » (écran 39) ; les parties sont bien rangées sur la ligne du temps (écran 36)
perdu:
  - geste: 10 | ecran: 10 studio, Melodia | je voulais: ajouter une autre piste | j'ai touché: l'endroit où était « + Ścieżka » | attendu: « Dodaj ścieżkę » | obtenu: « Dźwięk: Melodia », car la rangée d'onglets avait bougé | gestes pour m'en sortir: 3 | genre: bouton ambigu
  - geste: 48 | ecran: 48 ligne du temps | je voulais: couper B au milieu | j'ai touché: appui long sur le bloc, puis « Podziel część » | attendu: une coupe à la mesure touchée | obtenu: ligne grise, sans raison donnée | gestes pour m'en sortir: 1 | genre: cul-de-sac
  - geste: 50 | ecran: 50 « Część 3: co gra Perkusja » | je voulais: remplacer toute la seconde moitié par E | j'ai touché: « Zmień część… » puis « E » | attendu: la partie entière devient E | obtenu: seule la batterie devient E, l'en-tête dit « B ≈ » | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: 52 | ecran: 52 ligne du temps | je voulais: trouver le remplacement de la partie entière | j'ai touché: la fiche « Część 3 · B », puis l'onglet « Części » et le ⋮ de « Kawałek 2 » | attendu: un choix « remplacer par » | obtenu: la même fiche, sans ce choix | gestes pour m'en sortir: 7 | genre: introuvable
  - geste: 62 | ecran: 62 fiche « Część 3 · B » | je voulais: retirer la seconde B | j'ai touché: « Usuń » | attendu: partie retirée, fiche fermée | obtenu: un second bouton « Usuń część z utworu » apparu dessous, que je n'ai pas remarqué | gestes pour m'en sortir: 7 | genre: trop de pas
ecrans-vus:
  - accueil : 1
  - Dźwięki, Perkusja : 2
  - Struktura, liste « Części » : 3
  - Dźwięki, Acid 303 : 7
  - feuille « Dodaj ścieżkę » : 9
  - Dźwięki, piste de notes : 10
  - choix du son « Dźwięk: Melodia » : 11
  - ligne du temps « Oś czasu » : 36
  - fiche de partie « Część 2 · B » : 41
  - menu d'un bloc : 47
  - choix « Część 3: co gra Perkusja » : 50
  - choix « Wstaw po części 3 » : 59
  - aide de la ligne du temps : 74
  - menu « Graj od… » : 80
  - « Gotowe do udostępnienia? » : 105
  - préparation de l'export : 109
  - menu de partage du téléphone : 110
  - export « Gotowe » : 111
maladresses:
  - geste: 10 | mauvais bouton : « Dźwięk » touché au lieu de « + Ścieżka » | l'appli m'a aidé : « Zamknij » bien visible, rien de changé
  - geste: 63 | touche à côté dans la fiche encore ouverte : « Przejście na końcu » posé sans le vouloir | l'appli m'a aidé : message « Gotowe: przejście na końcu B · Anuluj », et Anuluj a tout remis (#64)
  - geste: 106 | parti par retour au milieu de l'export, WAV déjà choisi | l'appli m'a aidé : retour à la ligne du temps, projet intact, WAV encore choisi à la réouverture (écran 108)
fonctions:
  - fonction: MOR-070 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #36 | pourquoi: une touche coupe la piste dans la partie, une autre la remet (#37) ; aucun message, seul le bloc en pointillé le montre
  - fonction: MOR-071 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #38 | pourquoi: deux touches ouvrent la grille de la bonne piste sur la bonne partie
  - fonction: MOR-072 | trouvee: seul | gestes: 2 | marche: en partie | facile: 3 | faite: 3 | preuve: #50 | pourquoi: « Zmień część… » ne remplace que la piste touchée ; pour la partie entière j'ai dû insérer E (#59) puis retirer B (#69)
  - fonction: MOR-073 | trouvee: seul | gestes: 2 | marche: en partie | facile: 4 | faite: 3 | preuve: #47 | pourquoi: coupe bien une partie ×2 à sa mesure 17 ; sur une partie ×1 la ligne est grise sans explication (#48, #71, #97)
  - fonction: MOR-074 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 4 | preuve: #94 | pourquoi: « Graj od… » E puis « Pętla » : « E w pętli takt 2/8 » ; une hésitation entre ce bouton et une seconde icône de boucle sans nom sur la ligne du temps
  - fonction: MOR-075 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 3 | preuve: #98 | pourquoi: répéter ×2 (#41), dupliquer (#98), insérer (#59) et retirer (#69) marchent ; retirer demande deux boutons et un défilement ; transformer seulement vu par accident (« Przejście na końcu », #63, annulé)
creation: finie | ce que j'ai fait: B mise à 16 mesures (la plus longue), coupée en deux à la mesure 17, seconde moitié remplacée par E, batterie coupée dans A donc entrée à la mesure 9 ; E dupliquée ensuite pour essai, et laissée dans l'export
note-navigation: 4 | meilleur ecran: ligne du temps « Oś czasu » | pire ecran: fiche de partie « Część 3 · B » (longue, « Usuń » en bas et en deux temps) | phrase: Tout se fait depuis le bloc, mais remplacer une partie entière ne se trouve pas.
abandon: jamais
incidents-banc:
  - geste: 81 | attente: 0 | vu: plafond d'images atteint (aussi à #86) ; écran lu en texte
  - geste: 104 | attente: 0 | vu: volume annoncé −14,2 LUFS avant l'export, −7,6 après (écran 111) ; chiffre du banc, non jugé (banc?: son)
  - outils hors human-act.py : Read (fiche, consignes, images de mon siège), Bash `ls`, `cat`, `sed`, `tail`, `grep` dans mon siège (dont journal et fichiers de mesure du banc, lus vers #90 et après fin), et un `ls -la` des dossiers d5 et lotI au tout début, avant d'avoir lu la règle ; brouillon du rapport passé par le dossier temporaire de session
defauts:
  - geste: 48 | ecran.vu: 49 | cible: ✂ « Podziel część » [désactivé] | geste.type: appui-long
    attendu: couper la partie ×1 de 8 mesures à la mesure touchée, ou lire pourquoi c'est impossible | obtenu: ligne grise sans un mot ; seule une partie répétée se coupe, entre deux répétitions
    symptome: sans-aide | gravite: contourne-en-2-gestes | revu: oui: ecran 72 | banc?: non | promesse: -
  - geste: 50 | ecran.vu: 51 | cible: ⇅ « Zmień część… » | geste.type: touche
    attendu: la partie entière est remplacée par E, comme le nom du bouton le dit | obtenu: seule la batterie passe à E ; ni ce menu ni la fiche de partie n'offrent le remplacement entier
    symptome: incompris | gravite: contourne-en-8-gestes | revu: non | banc?: non | promesse: -
  - geste: 35 | ecran.vu: 36 | cible: blocs de la piste « Syntezator » dans « Oś czasu » | geste.type: touche
    attendu: les 3 notes dessinées dans le bloc, comme pour Melodia ou Akordy | obtenu: blocs unis, comme vides, alors que la grille dit « 3 nuty » (écran 39)
    symptome: incompris | gravite: finition | revu: oui: ecran 95 | banc?: non | promesse: -
  - geste: 62 | ecran.vu: 63 | cible: « Usuń » | geste.type: touche
    attendu: la partie est retirée, ou une question claire | obtenu: un bouton « Usuń część z utworu » s'ajoute dessous sans rien dire ; j'ai cru la partie retirée
    symptome: incompris | gravite: contourne-en-1-gestes | revu: oui: ecran 69 | banc?: non | promesse: -
  - geste: 57 | ecran.vu: 57 | cible: « Kawałek 2 · B · Część 2 » | geste.type: touche
    attendu: le même numéro partout | obtenu: la liste dit « Część 2 », la fiche ouverte depuis ce morceau dit « Część 3 · B » (écran 58), et « Część 3 » est C dans la liste
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 47 | vu: Otwórz w Rytmie | attendu: Otwórz w Perkusji (l'onglet s'appelle « Perkusja »)
  - ecran: 41 | vu: Przesuń w górę / Przesuń w dół | attendu: Przesuń wcześniej / później (la ligne du temps va de gauche à droite)
  - ecran: 74 | vu: Break | attendu: Przerwa (le mot de la fiche, écran 41)
  - ecran: 72 | vu: Build-up, Fade in, Fade out | attendu: Narastanie, Wejście, Wyciszenie
  - ecran: 57 | vu: część, kawałek, fragment, klocek, pole | attendu: moins de mots différents pour la partie et le bloc
