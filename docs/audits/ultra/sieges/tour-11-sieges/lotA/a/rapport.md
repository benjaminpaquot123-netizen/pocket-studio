code testé : 87ab9bec8f4a7a0b64cb71374b4a683053c1ccc6
joué par : sous-agent neuf
siege: a | profil: t11-Aa curieuse-16-ans-story | lang: fr | device: phone | font: 100 | mode: simple
mission: premier-morceau | buts: son, partie, partage
promesse: id=P031 | texte: « ▶  Créer et écouter » | ecran: 6 | tenue: oui | pourquoi: un geste sur le style, le morceau (9 parties) joue aussitôt
promesse: id=P019 | texte: « ✓ Tech house Sauvegardé » | ecran: 8 | tenue: oui | pourquoi: « Sauvegardé » affiché sans rien faire, le nouveau nom « ma story » aussi (écran 16)
promesse: id=P039 | texte: « Tout est prêt : aucun solo oublié, aucune piste coupée. » | ecran: 18 | tenue: non | pourquoi: les vérifications sont sous « ↓ La suite », après le gros bouton Partager : j'ai partagé le fichier sans les voir
promesse: id=P027 | texte: « Partager » (onglet en bas à droite) | ecran: 9 | tenue: non | pourquoi: en haut à droite il y a « ▶ cette partie », aucun ⤴ ; le partage est un onglet en bas
oeil-neuf: q1 | ecran: 28 | image: 5 | trois ▶ de lecture différents (cette partie, le morceau, ▶ par piste et par partie) : on ne sait pas lequel joue quoi
oeil-neuf: q6 | ecran: 28 | image: 5 | rien ne dit que la vidéo et le M4A sont partis, sauf « Sauvegardé » ; le morceau s'est arrêté tout seul
oeil-neuf: q9 | ecran: 28 | image: 5 | rien de coupé à part la liste qui défile (« A · Intro » sous le Guide)
hesitations:
  - ecran: 6 | cherchais: comment arrêter / quel ▶ lancer | regarde: deux lectures (« ▶ cette partie » en haut, « ■ le morceau » en bas)
  - ecran: 9 | cherchais: un truc court pour ma story (3:03 c'est long) | regarde: la vidéo 30 s n'est visible qu'après « ↓ La suite »
abandon: jamais
incidents-banc:
  - geste: 0 | attente: 0 | vu: le banc écrit « code testé : 87ab9bec8… » alors que le chef annonçait 25e225dfd
  - geste: 23 | attente: 235 | vu: la vidéo de 30 s a mis 4 « attends » (235 s) à se fabriquer (banc?: temps)
defauts:
  - geste: 8 | ecran.vu: 9 | cible: onglet (trois points reliés) « Partager » @ 534,1158 | geste.type: touche
    attendu: partager avec ⤴ en haut à droite, comme promis | obtenu: en haut à droite c'est « ▶ cette partie » ; le partage est un onglet en bas
    symptome: incompris | gravite: finition | revu: oui: ecran 27 | banc?: non | promesse: P027
  - geste: 17 | ecran.vu: 18 | cible: bouton « ↓ La suite » @ 487,183 | geste.type: touche
    attendu: vérifications puis bouton Partager, et la vidéo 30 s pour les stories visible tout de suite | obtenu: Partager d'abord ; « Tout est prêt… » et « Vidéo pour les réseaux · 30 s » cachés sous « ↓ La suite »
    symptome: cache | gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: P039
  - geste: 9 | ecran.vu: 10 | cible: icône ✕ @ 522,278 | geste.type: touche
    attendu: après ✕ le champ vidé garde le curseur, j'écris mon nom | obtenu: champ vide sans curseur, « ecris » ne fait rien, il faut retoucher le champ
    symptome: rien | gravite: contourne-en-1-gestes | revu: oui: ecran 12 | banc?: clavier | promesse: -
  - geste: 5 | ecran.vu: 6 | cible: bouton ▶ « cette partie » @ 535,42 | geste.type: touche
    attendu: un seul bouton lecture/arrêt | obtenu: « ▶ cette partie » en haut et « ■ le morceau » en bas, plus un ▶ par piste : je ne sais pas lequel arrête tout
    symptome: incompris | gravite: finition | revu: oui: ecran 27 | banc?: non | promesse: -
  - geste: 8 | ecran.vu: 9 | cible: bouton ■ «  Arrêter » @ 470,395 | geste.type: touche
    attendu: un seul arrêt | obtenu: « ■ Arrêter » dans la carte Partager et « ■ le morceau » juste en dessous font la même chose
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 18 | ecran.vu: 19 | cible: texte « 30 secondes autour de « Drop » » @ 380,601 | geste.type: touche
    attendu: le texte et l'aperçu disent la même partie, et la puce choisie est visible | obtenu: texte « Drop », aperçu « Drop 2 », aucune puce de partie allumée (la rangée est coupée à « 4. Groov »)
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 15 | ecran.vu: 16 | cible: texte « Niveau : à la cible (Auto (style)) » @ 179,620 | geste.type: touche
    attendu: des mots simples en mode Simple | obtenu: « à la cible (Auto (style)) », « Volume · −8,0 » sans unité : incompréhensible à 16 ans
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 19 | ecran.vu: 25 | cible: bouton (clap de cinéma) «   Créer la vidéo » @ 294,1173 | geste.type: touche
    attendu: le morceau qui jouait continue, ou un mot dit qu'il s'est arrêté | obtenu: après la vidéo « Son : rien ne joue », sans le dire à l'écran
    symptome: rien | gravite: finition | revu: non | banc?: son | promesse: -
