code testé : e29d2b8c6d263e5dc231434ba241fe6fb458b4ac
joué par : sous-agent neuf
siege: a | profil: t12-Aa | lang: fr | device: phone | font: 100 | mode: simple
mission: simple | buts: son, partie, jamais-pro
promesse: id=t12-Aa-1 | texte: Dubstep · 104 mes. · 2:58 · 23 parties | ecran: 160 | tenue: oui | pourquoi: 104 mesures à 140 BPM = 2:58 (après avoir retiré 20 lignes du 5:02 de départ)
promesse: id=t12-Aa-2 | texte: Dubstep il y a 1 min · 140 BPM · 104 mes. · 2:58 · 23 parties | ecran: 164 | tenue: oui | pourquoi: rouvert après « Mon projet 1 » : mêmes 7 pistes, mêmes lignes (E/F/A Intro… D Couplet… V Fin ×2), 140, Basse +2, Mélodie −10, kicks du Couplet là
promesse: id=t12-Aa-3 | texte: Durée : 2 min 58 s | ecran: 179 | tenue: oui | pourquoi: même durée que le morceau ; le .m4a se retrouve dans « Mes fichiers » (écran 180), taille 1 Ko = banc
oeil-neuf: q1 | ecran: 181 | image: 181 | Tout ce qui semble touchable l'est ; « Simple » en haut ressemble à un bouton d'action alors que c'est le mode ; le « ? » à côté de Mes fichiers est petit
oeil-neuf: q6 | ecran: 181 | image: 181 | Après l'export, preuve claire (écran 179 « C'est prêt », Durée, « Voir mes fichiers ») ; de retour ici rien ne rappelle que l'export est fait
oeil-neuf: q9 | ecran: 181 | image: 181 | Rien de coupé ; « 10 parties (avec les reprises : 23) » passe sur deux lignes, « Mon morceau » aussi dans la barre d'onglets
hesitations:
  - ecran: 4 | cherchais: où choisir Dubstep après « Partir de zéro » | regarde: Mon morceau et ⋮ Plus, aucun choix de style ; j'ai dû repasser par Accueil › Nouveau morceau
  - ecran: 99 | cherchais: modifier toutes les reprises du Break | regarde: « Toutes les 4 » ferme la feuille sans dire ce qui va changer ni où
  - ecran: 118 | cherchais: voir les notes posées dans la grille | regarde: l'écran texte ne décrit pas les notes, j'ai dû prendre une image
abandon: jamais
incidents-banc:
  - geste: 129 | attente: 0 | vu: un « regarde » n'a rendu que l'en-tête ; le geste suivant a marché
  - geste: - | attente: 0 | vu: outils hors human-act.py : Read de mes images (screen-122, screen-181) et ls/grep/cat dans mon dossier de siège (journal.txt, screen-N.txt, images.txt) pour retrouver les numéros de gestes
defauts:
  - geste: 12 | ecran.vu: 12 | cible: texte « Complet environ 5 min » [sélectionné] @ 423,415 | geste.type: touche
    attendu: pouvoir choisir une durée de 3 min (ou régler la durée) | obtenu: seulement « Court environ 50 s » ou « Complet environ 5 min » ; j'ai dû retirer 20 lignes une à une
    symptome: rien | gravite: contourne-en-45-gestes | revu: non | banc?: non | promesse: t12-Aa-1
  - geste: 9 | ecran.vu: 9 | cible: bouton (enceinte) « Bass music 7 styles » ⌄ [état « fermé »] @ 294,869 | geste.type: touche
    attendu: Dubstep proposé dans les styles rapides ou depuis « Partir de zéro » | obtenu: caché sous Accueil › Nouveau morceau › Autres façons de commencer › Bass music
    symptome: cache | gravite: contourne-en-6-gestes | revu: non | banc?: non | promesse: -
  - geste: 21 | ecran.vu: 21 | cible: texte « Le morceau : Intro → Montée → Drop → Break → Montée → Drop → Break → Montée → Drop → Fin : environ 5 min. » @ 294,922 | geste.type: touche
    attendu: une forme avec un couplet | obtenu: pas de Couplet ; j'ai renommé le Break en « Couplet » par les puces du nom
    symptome: rien | gravite: contourne-en-4-gestes | revu: non | banc?: non | promesse: -
  - geste: 27 | ecran.vu: 30 | cible: texte « C · Drop 1 mes.  ·  mélange » @ 222,335 | geste.type: touche
    attendu: une ligne par partie, lisible | obtenu: 43 lignes dont plein de bouts de 1 mesure « mélange », Intro dans l'ordre E, F, A ; incompréhensible pour un débutant
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 135 | ecran.vu: 136 | cible: icône (deux feuilles) « Dupliquer » @ 109,1178 | geste.type: touche
    attendu: toucher Renommer comme sur la feuille précédente | obtenu: la feuille d'une partie jouée une fois n'a pas la rangée « Celle-ci/Toutes » : tout remonte, j'ai dupliqué au lieu de renommer
    symptome: incompris | gravite: contourne-en-3-gestes | revu: non | banc?: non | promesse: -
  - geste: 99 | ecran.vu: 100 | cible: bouton (crayon) « Toutes les 4 » @ 432,246 | geste.type: touche
    attendu: un message disant ce qui va changer (les 4 reprises) | obtenu: la feuille se ferme, aucun retour visible
    symptome: sans-aide | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 47 | ecran.vu: 48 | cible: icône (poubelle) « Retirer » @ 480,1223 | geste.type: touche
    attendu: une confirmation ou un message « retiré » | obtenu: la ligne disparaît tout de suite, seul « Annuler » en bas permet de revenir
    symptome: rien | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 176 | ecran.vu: 176 | cible: texte « 10 parties (avec les reprises : 23) » @ 239,368 | geste.type: touche
    attendu: le même compte partout | obtenu: Accueil et Mes projets disent « 23 parties », Partager « 10 parties », le Guide au départ « 43 parties »
    symptome: texte-faux | gravite: finition | revu: oui: ecran 164 | banc?: non | promesse: -
  - geste: 113 | ecran.vu: 114 | cible: bouton ▶ « cette partie » @ 535,42 | geste.type: touche
    attendu: entendre le Couplet tel qu'il est dans le morceau (16 mes.) | obtenu: « Couplet mesure 1/8 » : la boucle ne montre que 8 mesures
    symptome: incompris | gravite: finition | revu: non | banc?: son | promesse: -
mots-faux:
  - ecran: 30 | vu: mélange | attendu: un mot qui dit ce que c'est (variation ?)
