code testé : 3c6abd3a5920ce97ddb26f73aae1604835b13c74
joué par : sous-agent neuf
siege: c | profil: t12-Bc confirmee-br-tablette-synthe | lang: pt-BR | device: tablet8 | font: 100 | mode: pro
mission: synthe | buts: son, regle, garde
promesse: id=P090 | texte: « Baixo 808 Desliza de uma nota para outra, nada para baixar » | ecran: 5 | tenue: oui | pourquoi: les sons de synth (Leads, Baixos…) se choisissent et jouent tout de suite, rien à télécharger ; seuls les « Instrumentos reais » annoncent un téléchargement
promesse: id=P086 | texte: « Som guardado nos seus favoritos: “Serra Escura”. » | ecran: 32 | tenue: oui | pourquoi: le son gardé se retrouve dans « Som » (Trocar o som) > « Favoritos 1 som » (écrans 34 et 38), même après un Desfazer ; le texte affiché parle de « favoritos », pas de « biblioteca » ni de « Trocar o som »
promesse: id=P020 | texte: « Excluir (dá para desfazer) » | ecran: 8 | tenue: oui | pourquoi: piste Supersaw effacée par erreur (écran 9), ↶ Desfazer la rend avec son son (écran 10) ; ↶ puis ↷ sur l'enregistrement du son marchent aussi (écrans 36, 40)
hesitations:
  - ecran: 15 | cherchais: mes réglages de son (Corte, Ressonância) | regarde: le panneau « AJUSTES DO SOM » s'était replié et la liste montrait des sons de basse
  - ecran: 34 | cherchais: mon son gardé | regarde: « Som » rouvre sur la catégorie « Baixos » (écran 37), il faut la flèche ← pour voir « Favoritos »
  - ecran: 29 | cherchais: écrire le nom après avoir vidé le champ avec ✕ | regarde: le champ avait perdu le curseur, il a fallu le retoucher
abandon: jamais
incidents-banc:
  - geste: 35 | attente: 0 | vu: « Broken pipe » de ma propre commande (sortie coupée par head), aucun effet sur l'appli ; seul outil hors human-act.py : grep/head/cat/rm sur les sorties de human-act.py et le fichier rapport dans mon dossier de siège, plus Read des captures du siège
defauts:
  - geste: 15 | ecran.vu: 15 | cible: titre « AJUSTES DO SOM » @ 158,855 | geste.type: touche
    attendu: après avoir bougé « Ressonância », le panneau de réglages reste ouvert ; toucher son titre le rouvre
    obtenu: le panneau s'est replié tout seul (la liste des basses a pris la place) et deux touches sur le titre et sa flèche (#16, #17) n'ont rien rouvert ; il a fallu repasser par ⋮ > « Ajustar o som » ; plus tard (écrans 22-23) le titre se replie/rouvre normalement
    symptome: perdu
    gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: 12 | ecran.vu: 12 | cible: bouton (vagues) (créneaux) « Baixo riddim Quadrada · sustentado » @ 243,312 | geste.type: touche
    attendu: au-dessus des réglages d'un son « Supersaw » (lead), la liste des sons montre les Leads ou mes favoris
    obtenu: le panneau au-dessus des réglages montre toujours la catégorie « Baixos », et « Som » rouvre aussi sur « Baixos » alors que mon son est dans « Favoritos »
    symptome: incompris
    gravite: finition | revu: oui: ecran 37 | banc?: non | promesse: -
  - geste: 28 | ecran.vu: 29 | cible: champ « Nome do som » contenu «  » @ 450,736 | geste.type: touche
    attendu: après ✕ (vider le nom), je peux taper le nouveau nom tout de suite
    obtenu: le champ perd le curseur, il faut le retoucher avant d'écrire
    symptome: sans-aide
    gravite: finition | revu: non | banc?: clavier | promesse: -
  - geste: 37 | ecran.vu: 38 | cible: texte « Toque em ☆ num som para achá-lo em “Favoritos”. » @ 258,961 | geste.type: touche
    attendu: une ☆ visible sur chaque son, et une étoile pour « Favoritos »
    obtenu: aucune ☆ sur les boutons de sons des listes (écrans 4, 6) ; « Favoritos » a une icône silhouette, pas une étoile
    symptome: incompris
    gravite: finition | revu: oui: ecran 6 | banc?: non | promesse: P086
mots-faux:
  - ecran: 34 | vu: Som de: Synth | attendu: Som de: Supersaw (le nom de la faixa)
