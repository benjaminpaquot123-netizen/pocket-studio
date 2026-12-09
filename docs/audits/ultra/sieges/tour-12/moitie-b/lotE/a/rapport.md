code testé : 3c6abd3a5920ce97ddb26f73aae1604835b13c74
joué par : sous-agent neuf

```
siege: a | profil: t12-Ea | lang: nl | device: phone | font: 100 | mode: simple
mission: projet-vide | buts: pistes, parties, export
promesse: id=P022 | texte: « ▶ het nummer » / « Het hele nummer, vanaf het begin » | ecran: 37 | tenue: oui | pourquoi: ▶ het nummer part de A maat 1/64 et enchaîne sur B (écran 37), idem depuis « Afspelen vanaf… » (écran 70)
promesse: id=P099 | texte: « Hoe het bestand gemaakt wordt: … het geëxporteerde deel, de fades en stiltes aan begin en eind, en de info (artiest, hoes). » | ecran: 52 | tenue: oui | pourquoi: sous « Eindbestand » on trouve bien « Geëxporteerd bereik », « Begin en einde » (fade-in, stiltes) et « Bestandsinfo » (écran 56)
promesse: id=P104 | texte: « Mijn-nummer-20261209-161459.m4a, er staat ook een kopie in Muziek › BenStudio. » | ecran: 43 | tenue: oui | pourquoi: fenêtre « Het is klaar » avec le nom du fichier et la copie dans Muziek › BenStudio, après fermeture du menu de partage
hesitations:
  - ecran: 7 | cherchais: où ajouter une piste en mode Eenvoudig (rien dans « Mijn nummer » ni dans « Meer ») | regarde: « + Spoor » n'apparaît que dans l'onglet Klavier, trouvé grâce au Gids
  - ecran: 38 | cherchais: le nom du fichier exporté | regarde: champ « Naam » = « Mijn nummer » alors que le projet s'appelle « Mijn project 1 », et l'interrupteur « Het nummer houdt zijn naam ‘Mijn project 1’. » est éteint : je n'ai pas compris lequel des deux noms serait gardé
  - ecran: 49 | cherchais: le détail de l'export (fondus, silences) | regarde: il n'est que dans « Meer bestanden », qui fait passer en Pro
abandon: jamais
incidents-banc:
  - geste: - | attente: 0 | vu: aucun ; outils hors human-act.py : lecture (cat) des 3 fichiers de consignes demandés et du journal/dossier de mon siège seulement
defauts:
  - geste: 66 | ecran.vu: 67 | cible: bouton ● «  Mijn melodie opnemen » @ 175,501 | geste.type: touche
    attendu: la piste choisie (« Synth », avec son ⋮, Wissen grisé donc vide) reçoit l'enregistrement | obtenu: l'appli saute sur une autre piste « Mijn melodie » et enregistre là ; la Synth reste vide (déjà vu au geste #21 : une piste « Mijn melodie » a été créée au lieu d'enregistrer sur Synth)
    symptome: incompris | gravite: contourne-en-2-gestes | revu: oui: ecran 67 | banc?: non | promesse: -
  - geste: 61 | ecran.vu: 62 | cible: texte « 1. A : Drums, Acid 303, Synth, Melodie, Melodie, Melodie, Mijn melodie » | geste.type: touche
    attendu: « Wie speelt waar » ne cite que les pistes qui ont des notes | obtenu: « Synth » est cité dans les 8 parties alors que cette piste est vide (Wissen grisé, écran 66)
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 44 | ecran.vu: 45 | cible: bouton « De labels verbergen » @ 167,968 | geste.type: touche
    attendu: chaque étiquette posée sur son bouton | obtenu: étiquettes décalées : « Ritme » au-dessus de l'onglet Klavier, « Spelen, opnemen » au-dessus de Mix, « Mijn projecten » sous le Tempo loin du dossier ; « De Gids… » et « Bestand of video » tout en haut, hors de l'écran (invisibles sur l'image)
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 17 | ecran.vu: 20 | cible: bouton « Melodie » @ 482,183 | geste.type: touche
    attendu: des noms distincts pour les pistes ajoutées | obtenu: trois pistes s'appellent toutes « Melodie », impossible de savoir laquelle est laquelle dans les onglets et dans « Mijn sporen »
    symptome: incompris | gravite: finition | revu: oui: ecran 26 | banc?: non | promesse: -
  - geste: 37 | ecran.vu: 38 | cible: interrupteur « Het nummer houdt zijn naam ‘Mijn project 1’. » [non coché] @ 294,513 | geste.type: touche
    attendu: le nom proposé pour le fichier = le nom du projet, ou une phrase claire | obtenu: champ « Naam » = « Mijn nummer », fichier « Mijn-nummer-….m4a », et l'interrupteur éteint dit le contraire de ce qu'il fait
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 4 | ecran.vu: 5 | cible: bouton « 1 » [coupé, état « slag, kracht 100 % »] @ 70,922 | geste.type: touche
    attendu: la grille des vakjes visible sous les pads | obtenu: seule une demi-rangée de vakjes dépasse au-dessus de la barre « Gids », il faut faire défiler (écran 72) pour la voir
    symptome: cache | gravite: finition | revu: oui: ecran 72 | banc?: non | promesse: -
mots-faux:
```
