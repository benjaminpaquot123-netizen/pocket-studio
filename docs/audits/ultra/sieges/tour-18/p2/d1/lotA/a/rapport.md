code testé : c99446f121a220bd7eb6e9a221b8305b4e335976
joué par : sous-agent neuf
siege: a | profil: t182-Aa | lang: pt-BR | device: phone | font: 100 | mode: simple
mission: simple | buts: son, partie, jamais-pro
promesse: id=P020 | texte: « Excluir a faixa (dá para desfazer) » (seule phrase vue sur ce sujet ; le texte exact du brief n'a pas été rencontré en portugais) | ecran: 76 | tenue: oui | pourquoi: 4 « Desfazer » de suite (#77 à #80) ont ramené la piste effacée, l'énergie, le son et le volume, jusqu'au bouton grisé ; 4 « Refazer » (#81 à #84) ont tout remis
perdu:
  - geste: 1 | ecran: 2, accueil | je voulais: que l'appli me fasse un morceau à moi | j'ai touché: bouton (étincelles) « Faça uma música pra mim O app compõe, você escuta e muda. » | attendu: la création commence | obtenu: trop loin du pouce gauche, au centre (#1) comme au bord bas (#2) ; j'ai pris la démo à la place | gestes pour m'en sortir: 4 | genre: introuvable
  - geste: 12 | ecran: 13, Mix | je voulais: arrêter l'écoute du Kick seul et retrouver le morceau comme avant | j'ai touché: bouton ■ [coupé, sélectionné] | attendu: le morceau reprend en entier | obtenu: le Kick n'est plus seul, mais « B em loop » reste ; je l'ai gardé jusqu'à ■ puis ▶ « a música » (#85, #86) | gestes pour m'en sortir: 2 | genre: retour surprenant
  - geste: 31 | ecran: 32, Minha música | je voulais: supprimer une piste | j'ai touché: bouton « Reese moderno Trocar o som » (appui long) | attendu: un menu avec supprimer | obtenu: la liste des sons, comme un toucher simple | gestes pour m'en sortir: 1 | genre: bouton ambigu
  - geste: 33 | ecran: 34, Minha música | je voulais: supprimer une piste | j'ai touché: icône (curseurs) | attendu: les réglages de la piste | obtenu: trop loin du pouce ; et l'icône ressemble à celle de l'onglet Mix, je ne pouvais pas deviner que « Excluir a faixa » était derrière | gestes pour m'en sortir: 42 | genre: introuvable
  - geste: 43 | ecran: 44 à 47, Ajuda | je voulais: lire comment supprimer une piste | j'ai touché: bouton (? dans un rond) « Ajuda » | attendu: une réponse ou un champ de recherche | obtenu: des visites guidées et un glossaire, rien sur la suppression dans la partie que j'ai lue (je ne suis pas allé jusqu'en bas), pas de champ de recherche vu | gestes pour m'en sortir: 5 | genre: cul-de-sac
  - geste: 65 | ecran: 66, Ritmo | je voulais: ouvrir « Mais » | j'ai touché: le même endroit que sur les autres onglets (517,1062) | attendu: le menu Mais | obtenu: le Guide s'ouvre : dans Ritmo, « Mais » glisse vers la gauche et « Guia 35 % » prend sa place | gestes pour m'en sortir: 4 | genre: bouton ambigu
ecrans-vus:
  - accueil : 1
  - Simples ou Pro? : 6
  - Sua demo está pronta : 7
  - Minha música : 8
  - Mix : 9
  - Mix, Bateria ouverte : 11
  - Som de Synth (liste des sons) : 29
  - Mais : 35
  - Ajuda : 44
  - Guia ouvert : 48
  - Teclado : 50
  - Parte 1 · A : 53
  - O que toca : 56
  - Parte 2 · B : 58
  - Ritmo : 65
  - Configurações : 71
  - feuille de la piste (Reese moderno) : 76
maladresses:
  - geste: 31 | appui long sur le nom de la piste au lieu d'un menu, puis retour sans rien choisir | oui : rien n'a changé, le son de la piste est resté
  - geste: 56 | « Fechar » au milieu de « O que toca », puis j'ai touché l'endroit où je croyais encore voir « 2 · + baixo » de la partie A (#57) | en partie : tout le panneau s'était fermé et je suis tombé dans la partie B ; son titre « Parte 2 · B » le dit
  - geste: 65 | ouvert le Guide au lieu de « Mais » dans Ritmo | non : sa barre de fermeture (testée à gauche) est trop haute pour le pouce, j'en suis sorti en touchant « Mais »
fonctions:
  - fonction: ACC-088 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 4 | preuve: #9 | pourquoi: onglet Mix, un curseur par piste ; Acid 303 passe de « Normal » à « −12 » ; le chiffre est caché sous le bas de l'écran tant qu'on ne descend pas
  - fonction: ACC-090 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 3 | preuve: #11 | pourquoi: « Bateria ▸ » s'ouvre et chaque son a son ▶ ; mais la partie reste en boucle après l'arrêt
  - fonction: ACC-092 | trouvee: seul | gestes: 45 | marche: oui | facile: 1 | faite: 4 | preuve: #76 | pourquoi: derrière l'icône (curseurs) sans mot, hors du pouce gauche ; atteinte seulement après avoir mis l'interface à 130 % ; ensuite le message « Faixa “Reese moderno” excluída. » avec « Desfazer » est clair
  - fonction: ACC-086 | trouvee: seul | gestes: 3 | marche: oui | facile: 5 | faite: 5 | preuve: #29 | pourquoi: « Trocar o som » est écrit sur la piste ; « Som novo: Reese moderno » s'affiche et la piste change de nom (piste audio non essayée)
  - fonction: ACC-053 | trouvee: seul | gestes: 1 | marche: oui | facile: 4 | faite: 3 | preuve: #84 | pourquoi: tout est remis, mais le mot « Refazer » n'apparaît qu'après une annulation et aucun message ne dit ce qui a été rétabli
  - fonction: ACC-052 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #77 | pourquoi: toujours en bas à gauche, sous le pouce, et la piste revient ; le message nomme mal ce qui est annulé
creation: finie | ce que j'ai fait: version légère d'une démo (pas d'un morceau à moi, bouton hors pouce) : Acid 303 baissé, la partie B à « energia 2 », une piste supprimée, tout regretté puis tout remis
note-navigation: 3 | meilleur ecran: Mix | pire ecran: Minha música | phrase: Annuler me rassure vraiment, mais supprimer une piste m'a pris 45 gestes parce que le bouton n'a pas de nom et que mon pouce ne l'atteint pas.
abandon: jamais
incidents-banc:
  - geste: 56 | attente: 0 | vu: message d'erreur Python (BrokenPipe) causé par ma façon de couper l'affichage avec `head`, pas par le banc ; le geste est bien passé
  - geste: 65 | attente: 0 | vu: outils hors `human-act.py` : lecture des consignes, des images, et de fichiers de mon dossier (screen-65.txt, screen-66.txt, journal.txt, routes.txt, mesures.json) ; plusieurs gestes enchaînés dans un même appel, dont l'affichage était parfois filtré
defauts:
  - geste: 33 | ecran.vu: 34 | cible: icône (curseurs) @ 510,562 | geste.type: touche
    attendu: ouvrir les réglages de la piste d'une seule main, la gauche | obtenu: trop loin du pouce, et aucun autre chemin vers « Excluir a faixa » trouvé à la taille 100 % (le ⋮ de Teclado, #50, est hors pouce aussi)
    symptome: hors-pouce | gravite: contourne-en-42-gestes | revu: non | banc?: non | promesse: -
  - geste: 1 | ecran.vu: 2 | cible: bouton (étincelles) « Faça uma música pra mim O app compõe, você escuta e muda. » @ 294,432 | geste.type: touche
    attendu: lancer la création, le premier choix de l'accueil | obtenu: hors du pouce gauche au centre et au bord bas ; en défilant la carte monte encore
    symptome: hors-pouce | gravite: mission-impossible | revu: oui: ecran 3 | banc?: non | promesse: -
  - geste: 33 | ecran.vu: 34 | cible: icône (curseurs) @ 510,562 | geste.type: touche
    attendu: un mot qui dit ce que l'icône ouvre (volume, renommer, supprimer) | obtenu: une icône seule, la même que celle de l'onglet Mix, alors que ses voisins ont un texte ; la phrase d'aide au-dessus n'en parle pas
    symptome: sans-nom | gravite: finition | revu: oui: ecran 75 | banc?: non | promesse: -
  - geste: 12 | ecran.vu: 13 | cible: icône (flèches en boucle) « B em loop compasso 1/1 » ▾ @ 352,114 | geste.type: touche
    attendu: après l'écoute du Kick seul, le morceau repart comme avant (il jouait en entier) | obtenu: la partie B reste en boucle jusqu'à ■ puis ▶ « a música »
    symptome: incompris | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: 65 | ecran.vu: 66 | cible: icône (boussole) « Guia 35 % » [état « recolhido »] @ 530,1062 | geste.type: touche
    attendu: « Mais » au même endroit que dans les autres onglets | obtenu: dans Ritmo, « Mais » passe à 436,1062 et le Guide prend sa place, il s'ouvre à la place du menu
    symptome: mauvais-ecran | gravite: contourne-en-4-gestes | revu: non | banc?: non | promesse: -
  - geste: 77 | ecran.vu: 78 | cible: « Desfeito: o som » | geste.type: touche
    attendu: un message qui parle de la piste supprimée qui revient | obtenu: « Desfeito: o som », exactement le même message que pour un changement de son (#79)
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: P020
  - geste: 16 | ecran.vu: 17 | cible: curseur [état « −8 », à 50 %, poignée @ 216,713] @ 216,715 | geste.type: touche
    attendu: une annulation efface tout mon glissé du volume (de « Normal » à « −12 ») | obtenu: le premier glissé (#9) a demandé deux annulations, avec un arrêt à « −8 » ; refait deux fois (#20 et #24), une seule annulation a suffi : pas reproduit
    symptome: incompris | gravite: finition | revu: non | banc?: temps | promesse: P020
