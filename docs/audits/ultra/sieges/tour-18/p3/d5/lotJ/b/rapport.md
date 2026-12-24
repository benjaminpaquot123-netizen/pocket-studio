code testé : 5f122ea90f82747f333012802c6d3e75de841754
joué par : sous-agent neuf

siege: b | profil: t183-Jb | lang: fr | device: phone360 | font: 100 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=P063 | texte: « Le mode choisit aussi le niveau du tuto. » / « Avec le tuto Simple » (la fiche attendait « Avec le tuto Facile ») | ecran: 171 | tenue: oui | pourquoi: Pro + Techno ouvre « Chapitre 1/16 · Pro » (#173), Simple + Techno ouvre « Chapitre 1/15 · Facile » (#179) ; seul le nom diffère, « Simple » sur le bouton, « Facile » dans le tuto
perdu:
  - geste: 40 à 46 | ecran: 40 à 47, clavier (Pro) | je voulais: régler la force d'une note de basse | j'ai touché: appui long sur la note, puis la rangée d'outils, puis défilé deux fois | attendu: « Force » dans le menu de la note | obtenu: le menu ne propose que copier, dupliquer, supprimer ; le couloir « Force » est tout en bas sous la grille | gestes pour m'en sortir: 7 | genre: introuvable
  - geste: 51 à 54 | ecran: 52 à 55, clavier | je voulais: remonter en haut de la page | j'ai touché: la marge, trois glissés | attendu: un seul glissé | obtenu: trois glissés | gestes pour m'en sortir: 3 | genre: trop de pas
  - geste: 104 | ecran: 104, chapitre 11 | je voulais: poser la dernière partie | j'ai touché: rien de neuf, je cherchais un bouton « Fin » | attendu: un bouton « Fin » | obtenu: « Encore : Fin. » alors qu'il fallait remettre Intro ; compris après « Lire » | gestes pour m'en sortir: 2 | genre: bouton ambigu
  - geste: 126 à 129 | ecran: 125 à 129, chapitre 14, le mix | je voulais: baisser les curseurs demandés | j'ai touché: le curseur Accords, deux fois, puis « Lire », puis « Y aller » | attendu: la consigne passe à la suite | obtenu: elle demande toujours « Accords » alors qu'il est à −3 | gestes pour m'en sortir: 4 | genre: perdu
ecrans-vus:
  - Clavier avec le panneau du tuto : 5
  - Mix : 9
  - Liste des chapitres (Facile) : 23
  - Liste des chapitres (Pro) : 33
  - Interface Pro (Structure, Sons, Mix, Live, Plus) : 34
  - Choix d'un son : 58
  - Mon morceau et parties : 80
  - Partager : 132
  - Export en cours : 133
  - C'est prêt : 137
  - Tuto fini : bravo : 157
  - Mode de ce morceau : 166
  - Mes projets : 168
  - Accueil : 169
  - Simple ou Pro ? : 171
  - J'apprends, choix du style : 172
maladresses:
  - geste: 8 | parti dans l'onglet Mix au milieu des notes à poser | l'appli m'a aidé : « Lire » puis « Y aller » m'ont ramené, notes gardées (2 gestes)
  - geste: 81 | touché « + Nouvelle partie » au lieu du bouton orange du tuto | l'appli m'a aidé à moitié : aucun message, mais « Annuler » a retiré la partie (#83)
fonctions:
  - fonction: TUT-020 | trouvee: seul | gestes: 21 | marche: oui | facile: 3 | faite: 3 | preuve: #191 | pourquoi: « Créer la piste Basse » (#183) et 8 notes guidées parfaites ; longueur au bout de la note (#30) ; force cachée sous la grille (#47, réglée en Simple #203)
  - fonction: TUT-023 | trouvee: seul | gestes: 6 | marche: oui | facile: 4 | faite: 5 | preuve: #57 | pourquoi: bouton « Accords », une touche pose 3 notes (120 puis 123) ; son changé pour « Nappe chaude » (#61). Piste d'accords déjà créée à mon arrivée
  - fonction: TUT-025 | trouvee: seul | gestes: 18 | marche: oui | facile: 5 | faite: 5 | preuve: #19 | pourquoi: notes en pointillé avec compteur, « Copier » remplit la suite ; son choisi ensuite, « Cloche », en 2 touches (#163)
  - fonction: TUT-063 | trouvee: seul | gestes: 4 | marche: oui | facile: 5 | faite: 4 | preuve: #67 | pourquoi: « Continuer en Pro » (#33) et « Revenir en Simple » au milieu du chapitre 4 Pro : morceau et coches gardés ; rien n'explique que tous les onglets changent (#34)
  - fonction: TUT-056 | trouvee: seul | gestes: 10 | marche: oui | facile: 5 | faite: 4 | preuve: #80 | pourquoi: piste (#5), copie (#19), nom (#72), parties (#80 à #92) et durées (#109) faits par le tuto avec un message clair ; mesures ajoutées par la copie, pas vues à part
creation: finie | ce que j'ai fait: mélodie pop apprise (36 notes, son Cloche), deux chapitres joués au niveau Pro, retour en Simple, tuto Facile fini jusqu'au Bravo (#157) et morceau exporté en M4A
note-navigation: 4 | meilleur ecran: « Presque fini ! » (#139), qui liste les étapes restantes et y mène | pire ecran: chapitre 14, le mix (#125) | phrase: on me tient par la main presque partout, sauf quand la consigne ne voit pas que j'ai déjà fait ce qu'elle demande.
abandon: jamais
incidents-banc:
  - geste: 50 | attente: 0 | vu: image refusée une fois (limite d'une image pour 5 gestes), aucun écran perdu
  - geste: hors jeu | attente: 0 | vu: outils hors human-act.py : lecture de la fiche, des consignes et de mes captures, notes écrites dans rapport.md ; quelques appels envoyés par deux (geste et note, ou deux gestes vers les écrans 66 et 67)
defauts:
  - geste: 126 | ecran.vu: 127 | cible: « Glisse vers le bas le curseur entouré : « Accords » » | geste.type: glisse
    attendu: une fois Accords baissé, la consigne passe à « Mélodie » | obtenu: Accords à −1 puis −3, la consigne demande toujours Accords, jusqu'à un nouveau « Y aller » (#129)
    symptome: texte-faux | gravite: contourne-en-4-gestes | revu: oui: ecran 127 | banc?: non | promesse: -
  - geste: 124 | ecran.vu: 125 | cible: « le curseur entouré : « Accords » » | geste.type: touche
    attendu: « Y aller » montre le curseur entouré en entier | obtenu: les curseurs arrivent coupés, ni cercle ni bouton du curseur visibles
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 103 | ecran.vu: 104 | cible: « Encore : Fin. » | geste.type: touche
    attendu: le même mot que le bouton à toucher, « Intro » | obtenu: le compteur demande « Fin », aucun bouton ne porte ce nom ; seul « Lire » l'explique
    symptome: texte-faux | gravite: contourne-en-2-gestes | revu: oui: ecran 105 | banc?: non | promesse: -
  - geste: 82 | ecran.vu: 83 | cible: « Annulé : les accords » | geste.type: touche
    attendu: « Annulé : nouvelle partie » | obtenu: le message parle des accords alors que j'annule la création d'une partie
    symptome: texte-faux | gravite: finition | revu: oui: ecran 85 | banc?: non | promesse: -
  - geste: 26 | ecran.vu: 27 | cible: « Brav / o, c… » | geste.type: touche
    attendu: « Bravo, c'est réussi ! » lisible | obtenu: texte coupé dans la pastille repliée, à côté d'un « Chapitre suivant » écrit deux fois
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 30 | banc?: non | promesse: -
  - geste: 170 | ecran.vu: 171 | cible: « Avec le tuto Simple » | geste.type: touche
    attendu: le même nom que dans le tuto, « Facile » | obtenu: le bouton dit « Simple », le tuto ouvert dit « Facile » (#179)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 177 | banc?: non | promesse: P063
  - geste: 47 | ecran.vu: 48 | cible: couloir « Force » | geste.type: glisse
    attendu: la barre glissée change | obtenu: en Pro, avec une autre note sélectionnée, la barre ne bouge pas et rien ne le dit ; sans sélection, en Simple, elle bouge bien (#203)
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 183 | vu: « Basse Plaits » | attendu: un nom de son en français courant
  - ecran: 192 | vu: « Copier sur les mesures suivantes » | attendu: « Copier », le nom écrit sur le bouton
