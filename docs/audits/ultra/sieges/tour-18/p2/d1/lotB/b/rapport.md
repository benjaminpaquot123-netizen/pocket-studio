code testé : 286cb39bb3f6c82fce4bef4bcd1594098b5ea126
joué par : sous-agent neuf
siege: b | profil: t182-Bb | lang: it | device: phone360 | font: 130 | mode: simple
mission: premier-morceau | buts: son, partie, partage
promesse: id=P118 | texte: Il “?” alla fine della fascia sotto la barra in alto etichetta la schermata: un tocco per vedere, un altro per nascondere. | ecran: 20 | tenue: oui | pourquoi: un toucher sur « ? » affiche les étiquettes (#20, #92), un second les cache (#21) ; le bouton « Nascondi le etichette » les cache aussi (#93)
perdu:
  - geste: 38 | ecran: 38 Altro | je voulais: chercher de l'aide sur les mots pendant que mon morceau joue | j'ai touché: icône ⋮ « Altro » | attendu: le menu s'ouvre et la musique continue | obtenu: la musique s'est arrêtée (« rien ne joue ») ; vu une seule fois, pas refait | gestes pour m'en sortir: 1 | genre: retour surprenant
  - geste: 39 | ecran: 39 Altro, tuto ouvert | je voulais: réduire le panneau du tuto pour voir le menu | j'ai touché: icône « Riduci » ⌃ | attendu: un panneau plus petit | obtenu: panneau plus grand cette fois-là ; refait à #100 depuis le Ritmo, il s'est bien réduit : pas reproduit, donc pas en défaut | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: 40 | ecran: 40 Altro, tuto ouvert | je voulais: trouver l'explication des mots | j'ai touché: icône ⋮ « Altro » | attendu: voir « Aiuto » | obtenu: « Aiuto » et « Impostazioni » restent sous le panneau du tuto ; je ne les ai vus qu'à #57, tuto quitté | gestes pour m'en sortir: 17, dont les onglets essayés en chemin | genre: introuvable
  - geste: 65 | ecran: 65 Le parole della musica | je voulais: comprendre « tonalità », que le tuto m'avait fait choisir | j'ai touché: le champ de recherche | attendu: une définition | obtenu: « Nessuna parola corrisponde » | gestes pour m'en sortir: 2 | genre: introuvable
  - geste: 75 | ecran: 75 Guide de mon morceau | je voulais: un conseil pour la suite | j'ai touché: « Apri la Guida del mio brano » | attendu: des mots simples | obtenu: « Genera una linea Acid 303 » pour un morceau Pop, je n'ai rien compris et j'ai refermé | gestes pour m'en sortir: 2 | genre: perdu
ecrans-vus:
  - Accueil : 1
  - Semplice o Pro? : 6
  - Choix du style : 7
  - Ritmo et panneau du tuto : 9
  - Explication du tempo : 12
  - Fiche Tempo : 13
  - Petit « ? » du tempo : 14
  - Étiquettes de l'écran : 20
  - Tonalità del brano : 23
  - Altro : 38
  - Il mio brano : 46
  - Petit « ? » de la carte IL BRANO : 47
  - Tastiera : 49
  - Mix : 50
  - Petit « ? » de Parte in loop : 51
  - Condividi : 53
  - Capitoli : 55
  - Aiuto : 58
  - Le parole della musica : 60
  - Guide de mon morceau : 75
  - Ajout d'une partie : 78
  - Export en cours : 83
  - Feuille de partage : 85
  - Petit « ? » de Condividi il brano (.zip) : 89
  - Chapitre fini : 97
maladresses:
  - geste: 32 | j'ai touché la case 2 au lieu de la case 5 | aidé : « 1 colpo di troppo qui (barrato) », la case est barrée, je l'ai retirée à #33
  - geste: 84 | j'ai annulé l'export en plein milieu | aidé : retour à l'écran Condividi, rien de perdu, l'export refait ensuite va au bout
fonctions:
  - fonction: ACC-075 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #46 | pourquoi: les cinq onglets s'ouvrent chacun d'un toucher (#43, #46, #49, #50, #53)
  - fonction: ACC-107 | trouvee: seul | gestes: 1 | marche: en partie | facile: 5 | faite: 3 | preuve: #20 | pourquoi: affiche et cache bien, mais pas « tous les boutons » : rien sur Semplice, Annulla, il brano, Altro, Riempi, Spostamento, et des étiquettes couvrent des boutons (#20, #92)
  - fonction: ACC-108 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #47 | pourquoi: le « ? » de la carte IL BRANO est clair ; ceux du tempo (#14) et du loop (#51) emploient des mots plus durs que le mot expliqué
  - fonction: ACC-109 | trouvee: aide | gestes: 2 | marche: oui | facile: 4 | faite: 4 | preuve: #94 | pourquoi: « Riprendi il tutorial » reprend au chapitre 3, à l'étape déjà faite ; le Guide de mon morceau s'ouvre depuis Aiuto (#75) mais parle en jargon
  - fonction: ACC-112 | trouvee: seul | gestes: 1 | marche: en partie | facile: 5 | faite: 3 | preuve: #61 | pourquoi: une fois dans le lexique, ▶ joue l'exemple ; la variante « A casa » ne répond pas au toucher (#69, #70), elle s'allume seule (#71)
  - fonction: ACC-113 | trouvee: aide | gestes: 22 | marche: en partie | facile: 1 | faite: 3 | preuve: #60 | pourquoi: définitions très claires, mais lieu trouvé tard (Altro › Aiuto, de #38 à #60, onglets essayés compris) ; « tonalità » et « FX » absents, « loop » renvoie à « Parte »
creation: en partie | ce que j'ai fait: un petit rythme (kick 1/5/9/13, rullante et clap 5/13), une deuxième partie B, écouté et partagé ; compris kick, rullante, clap, charleston, tempo, scala et tonica, pas « tonalità », « loop », « FX » ni les gammes. Buts : son oui, partage oui ; partie : deuxième partie ajoutée (#79), mais le banc dit mission « partielle » (3 parties et 2 min : non)
note-navigation: 3 | meilleur ecran: Le parole della musica (#60) | pire ecran: Tonalità del brano (#23) | phrase: Le tuto me tient bien la main, mais il me fait choisir des mots que personne ne m'explique.
abandon: jamais
incidents-banc:
  - geste: 63 | attente: 0 | vu: aucun gel du banc ; faute de ma part : deux gestes envoyés dans le même tour (toucher le champ #62, écrire « loop » #63) ; réponses normales
  - geste: 1 | attente: 0 | vu: outils hors human-act.py : lecture de la consigne, ls et cat du dossier du siège et de rapport.md, Read des images-grille (#1, #9, #20, #23, #53, #69, #92, #101), écriture de rapport.md et un fichier temporaire hors dépôt pour l'assembler
defauts:
  - geste: 101 | ecran.vu: 101 | cible: icône ⋮ « Altro » | geste.type: touche
    attendu: voir tout le menu Altro, dont « Aiuto » | obtenu: tuto ouvert, son panneau couvre la moitié basse ; on ne voit que Home et I miei file, le reste vient en glissant (#102) mais rien ne le montre
    symptome: cache
    gravite: contourne-en-2-gestes | revu: oui: ecran 40 | banc?: non | promesse: -
  - geste: 65 | ecran.vu: 65 | cible: texte « Nessuna parola corrisponde » | geste.type: ecris
    attendu: la définition de « tonalità », mot du premier chapitre du tuto | obtenu: aucun mot trouvé ; pareil pour « FX », écrit sur les pads (#73)
    symptome: sans-aide
    gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: 23 | ecran.vu: 23 | cible: « Tonalità del brano » | geste.type: touche
    attendu: un petit « ? » qui explique ce que je choisis | obtenu: Dorica, Frigia, Penta, Tonica, sans aucun « ? » ni explication
    symptome: sans-aide
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 14 | ecran.vu: 14 | cible: petit « ? » de la fiche Tempo | geste.type: touche
    attendu: le tempo en mots simples | obtenu: bonne première phrase, puis « via MIDI », « Segui il clock MIDI », incompréhensible en mode Semplice
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 51 | ecran.vu: 51 | cible: petit « ? » de « Parte in loop » | geste.type: touche
    attendu: savoir ce qu'est un loop | obtenu: « La parte attuale gira in loop… » ; loop expliqué par loop, et le lexique fait pareil (#63)
    symptome: incompris
    gravite: finition | revu: oui: ecran 63 | banc?: non | promesse: -
  - geste: 59 | ecran.vu: 59 | cible: « “Condividi” › “Salva il brano in .zip” » | geste.type: touche
    attendu: le nom du vrai bouton | obtenu: le bouton s'appelle « Condividi il brano (.zip) » ; l'aide dit aussi « Importa un brano (.zip) » quand le « ? » du bouton dit « I miei progetti › Importa » (#89)
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 90 | banc?: non | promesse: -
  - geste: 69 | ecran.vu: 69 | cible: « A casa » | geste.type: touche
    attendu: entendre cette variante | obtenu: rien au toucher, alors que la pastille ressemble à un bouton ; elle s'allume toute seule plus tard (#71)
    symptome: rien
    gravite: finition | revu: oui: ecran 70 | banc?: non | promesse: -
  - geste: 27 | ecran.vu: 27 | cible: « Kick », « Hi-hat » | geste.type: touche
    attendu: les mêmes mots dans le tuto et sur les pads | obtenu: le tuto dit cassa et charleston, les pads Kick et Hi-hat ; l'explication est cachée sous « Continua a leggere »
    symptome: incompris
    gravite: finition | revu: oui: ecran 99 | banc?: non | promesse: -
  - geste: 92 | ecran.vu: 92 | cible: bouton « ? » @ 495,123 | geste.type: touche
    attendu: une étiquette lisible près de chaque bouton | obtenu: « I miei progetti » se pose sur le bouton Semplice, « Scorri per posare » sur la ligne Riempi, « Tempo » sur « Parte: » ; plusieurs boutons n'ont aucune étiquette
    symptome: cache
    gravite: finition | revu: oui: ecran 20 | banc?: non | promesse: P118
  - geste: 9 | ecran.vu: 9 | cible: bouton « Semplice » | geste.type: touche
    attendu: le mot entier | obtenu: « Sempli… » en haut de l'écran
    symptome: texte-coupe
    gravite: finition | revu: oui: ecran 101 | banc?: non | promesse: -
mots-faux:
  - ecran: 46 | vu: timeline | attendu: un mot italien simple
