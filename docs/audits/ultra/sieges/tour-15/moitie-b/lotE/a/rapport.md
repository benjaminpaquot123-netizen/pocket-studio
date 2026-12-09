code testé : ec08163f2b6abaa6690c5d5d1780594fdf0cc954
joué par : sous-agent neuf
siege: Ea | profil: t15-Ea | lang: nl | device: phone | font: 100 | mode: pro
mission: projet-vide | buts: pistes, parties, export
promesse: id=P022 | texte: ▶ het nummer / « A maat 1/64 » | ecran: 60 | tenue: oui | pourquoi: lecture depuis la partie A, passe à B (écran 61), ■ présent aussi dans Mix (62)
promesse: id=P099 | texte: Hoe het bestand gemaakt wordt: …, het geëxporteerde deel, de fades en stiltes aan begin en eind, en de info (artiest, hoes). | ecran: 77 | tenue: non | pourquoi: réglages présents, mais 2 s de silence de fin demandés et « Duur: 2 min 8 s » inchangée (écran 87)
promesse: id=P104 | texte: Het is klaar / Mijn-nummer-20261209-184855.m4a, er staat ook een kopie in Muziek › BenStudio. | ecran: 71 | tenue: oui | pourquoi: message affiché tel quel après Delen
hesitations:
  - ecran: 10 | cherchais: choisir le son de la piste en touchant « VAKJES: SNARE » | regarde: la grille s'est repliée, panneau « GELUID VAN DE PAD »
  - ecran: 19 | cherchais: un bouton pour ajouter une piste dans Mijn nummer | regarde: seulement Drums et Synth, aucun « + »
  - ecran: 22 | cherchais: une ligne Acid écrite par le Gids | regarde: un choix de son « Geluid van: Acid 303 » s'ouvre
abandon: jamais
incidents-banc:
defauts:
  - geste: 3 | ecran.vu: 6 | cible: Gids · Voeg een bas toe | geste.type: touche
    attendu: les 16 cases VAKJES visibles sous les pads | obtenu: la barre Gids couvre la grille [coupé], il faut faire défiler (#7)
    symptome: cache | gravite: contourne-en-1-gestes | revu: oui: ecran 13 | banc?: non | promesse: -
  - geste: 10 | ecran.vu: 10 | cible: VAKJES: SNARE | geste.type: touche
    attendu: rien, ou un choix d'instrument | obtenu: la grille disparaît, panneau du son du pad ; retour par un 2e toucher du titre (#12)
    symptome: incompris | gravite: contourne-en-2-gestes | revu: oui: ecran 12 | banc?: non | promesse: -
  - geste: 37 | ecran.vu: 36 | cible: + Spoor | geste.type: glisse
    attendu: « + Spoor » visible dans la rangée d'onglets | obtenu: hors écran, il faut glisser les onglets à chaque fois (#37, #43)
    symptome: hors-pouce | gravite: contourne-en-1-gestes | revu: oui: ecran 43 | banc?: non | promesse: -
  - geste: 22 | ecran.vu: 22 | cible: ↗ Een Acid 303-lijn genereren | geste.type: touche
    attendu: une ligne Acid écrite | obtenu: sélecteur de son ; puis « Schrijf een lijn voor me » (#24) sans changement visible
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 64 | ecran.vu: 71 | cible: Niveau: vrij zacht | geste.type: touche
    attendu: niveau streaming (−14 LUFS) annoncé sur Delen (écran 64) | obtenu: « vrij zacht », en Pro « −16,4 LUFS … Doel: geen (Doelvolume uit) »
    symptome: texte-faux | gravite: finition | revu: non | banc?: son | promesse: -
  - geste: 84 | ecran.vu: 87 | cible: Duur: 2 min 8 s | geste.type: touche
    attendu: ~2 min 10 s avec 2 s de silence de fin (#82) | obtenu: durée identique à l'export sans réglage
    symptome: texte-faux | gravite: finition | revu: non | banc?: son | promesse: P099
  - geste: 64 | ecran.vu: 64 | cible: Het nummer houdt zijn naam ‘Mijn project 1’. | geste.type: touche
    attendu: un nom de fichier cohérent | obtenu: champ « Mijn nummer » + interrupteur non coché ; fichiers « Mijn-nummer-… » en simple, « Mijn-project-1-nummer-… » en Pro
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 52 | vu: Akkoorden van het nummer A C  Am  Am | attendu: accords lisibles par partie (espaces doubles, « A » collé)
