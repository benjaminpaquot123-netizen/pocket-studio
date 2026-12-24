code testé : 682634913db092677326a351e63463cd7faa0a80
joué par : sous-agent neuf

```
siege: b | profil: t183-Cb | lang: es | device: phone | font: 100 | mode: pro
mission: boucle-imposee | buts: rythme, basse, accords
promesse: id=P026 | texte: « Mantén pulsado un paso o una nota: más fuerte o más suave. » / « En una perilla: desliza hacia arriba o abajo; dos toques la ponen a cero. » | ecran: 73 | tenue: non | pourquoi: vrai pour un pas (panneau Fuerza, écran 19) et pour la perilla (Corte 35 → 51 en glissant, écran 84, puis retour à 35 en deux touchers, écran 85 : au réglage de départ, pas à zéro) ; faux pour une note : l'appui long ouvre un menu Copiar / Duplicar / Borrar, sans force (écrans 48 et 87)
perdu:
  - geste: #10 | ecran: 10, grille « Todos los pads » | je voulais: choisir le charleston en touchant son nom | j'ai touché: « Hi-hat » @ 96,681 | attendu: passer sur ce pad | obtenu: rien | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: #12 | ecran: 12, pas du kick | je voulais: changer de pad par le titre | j'ai touché: « PASOS: KICK » (avec ⌄) | attendu: une liste de pads | obtenu: le panneau des pas se replie | gestes pour m'en sortir: 3 | genre: bouton ambigu
  - geste: #38 | ecran: 36 à 38, bas de la page Batería | je voulais: le swing, près des pas | j'ai touché: le curseur « Swing », après des défilements | attendu: à côté des pas | obtenu: tout en bas, sous Metrónomo / Cuenta atrás / Efectos | gestes pour m'en sortir: 2 | genre: trop de pas
  - geste: #61 | ecran: 60 à 83 | je voulais: une « perilla » pour vérifier la promesse | j'ai touché: « Efectos del pad », puis « Sonido » | attendu: des boutons ronds | obtenu: des curseurs droits, une liste de sons ; les perillas sont tout en bas de la page Acid 303 | gestes pour m'en sortir: une douzaine hors visite de l'aide | genre: introuvable
ecrans-vus:
  - accueil : 1
  - Sonidos, Batería : 2
  - pavé du tempo : 3
  - grille Todos los pads : 8
  - panneau d'un pas (Golpe 14) : 19
  - bas de Batería (Swing) : 38
  - ajout de piste : 41
  - Notas, Bajo redondo : 43
  - Notas, Acordes Pad : 53
  - étiquettes du « ? » : 58
  - Mix : 60
  - Efectos del pad : 61
  - Más : 66
  - Ayuda : 67
  - visite rapide : 70
  - Sonido de: Acordes : 76
  - Acid 303 : 79
maladresses:
  - geste: 12 | touché le titre « PASOS: KICK » : les pas se replient | aidé : un second toucher rouvre tout, rien de perdu
  - geste: 22 | « retour » du téléphone au milieu du réglage du roulement | aidé : le réglage est gardé, la case montre « ×4↗ »
fonctions:
  - fonction: RYT-011 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #18 | pourquoi: « Desplazamiento ⇢ » passe les coups de 1, 5, 9, 13 à 2, 6, 10, 14
  - fonction: RYT-015 | trouvee: seul | gestes: 7 | marche: en partie | facile: 3 | faite: 2 | preuve: #29 | pourquoi: la chance se choisit et la case montre « 50 % » ; « Volver a sortear los golpes al azar » touché deux fois (à l'arrêt, puis en lecture) sans aucun signe à l'écran (#33, #35) ; je ne sais pas si le tirage a changé
  - fonction: RYT-022 | trouvee: seul | gestes: 2 | marche: oui | facile: 4 | faite: 5 | preuve: #20 | pourquoi: appui long sur le coup, ×4, avec une phrase qui explique
  - fonction: RYT-023 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #21 | pourquoi: « ↗ Subiendo » dans le même panneau, montré ensuite sur la case ; « Bajando » vu, pas essayé
  - fonction: RYT-024 | trouvee: seul | gestes: 4 | marche: oui | facile: 3 | faite: 4 | preuve: #31 | pourquoi: triolet « 3 en 2 casillas » posé (#24) et temps 3 rempli en ×2 (#31) ; mais la rafale s'est affichée ↗, et le nom « Todo el tiempo » est trompeur
  - fonction: RYT-029 | trouvee: seul | gestes: 3 | marche: oui | facile: 3 | faite: 4 | preuve: #38 | pourquoi: le curseur passe à 38 % du premier coup, mais il est tout en bas, loin des pas ; effet sonore pas jugé
creation: finie | ce que j'ai fait: la boucle imposée à 100 BPM (batterie déjà dans le morceau de départ, basse do do sol fa, accords do majeur et la mineur) et un shaker décalé avec roulement ×4 qui monte, triolet, coup à 50 %, rafale et swing 38 %
note-navigation: 4 | meilleur ecran: le panneau d'un pas (appui long) | pire ecran: le bas de la page Batería | phrase: tout ce qui touche au coup est au même endroit, mais le swing et le nouveau tirage sont cachés au fond de la page
abandon: jamais
incidents-banc:
  - geste: 0 | attente: 66 | vu: le premier « regarde » a répondu que le banc démarrait encore ; le second a marché
  - geste: 14 | attente: 0 | vu: ma faute, pas le banc : deux gestes (13 et 14) envoyés d'un coup, sans lire la réponse du premier
  - geste: 57 | attente: 0 | vu: ma conduite : « regarde image » envoyé avec le geste aux écrans 57 et 83 ; captures du siège et ce rapport ouverts avec l'outil de lecture ; notes écrites seulement à la fin, pas tous les 40 gestes
defauts:
  - geste: #48 | ecran.vu: 48 | cible: note Fa2 au pas 13 de « Cuadrícula de notas: 4 notas » ; refait sur Do2 @ 111,735 | geste.type: appui-long
    attendu: régler la note plus forte ou plus douce, comme le dit la visite rapide | obtenu: « Copiar la nota / Duplicar / Borrar la nota », rien sur la force ; elle se règle dans le « Carril de abajo »
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 87 | banc?: non | promesse: P026
  - geste: #33 | ecran.vu: 33 | cible: « Volver a sortear los golpes al azar » (position non notée) | geste.type: touche
    attendu: un signe que le tirage est refait | obtenu: rien ne change à l'écran, ni à l'arrêt ni en lecture
    symptome: rien
    gravite: finition | revu: oui: ecran 35 | banc?: son | promesse: -
  - geste: #31 | ecran.vu: 31 | cible: « Todo el tiempo en ×2 (ráfaga de 1/32) » (position non notée) | geste.type: touche
    attendu: quatre pas en ×2 à force égale, « Igual » étant l'option marquée | obtenu: les pas 9 à 12 affichent « ×2↗ », donc une rafale qui monte
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: #19 | ecran.vu: 19 | cible: « 6 en el tiempo » grisé (position non notée) | geste.type: appui-long
    attendu: savoir pourquoi ce triolet est refusé sur le coup 14 | obtenu: bouton grisé sans explication, alors qu'il est actif sur les coups 2, 6 et 10
    symptome: sans-aide
    gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 19 | vu: « Todo el tiempo en ×2 » (se lit « toujours ») | attendu: « Todo el pulso en ×2 »
  - ecran: 73 | vu: « dos toques la ponen a cero » | attendu: « dos toques: ajuste inicial », comme sous les perillas de l'Acid 303 (écran 83)
```
