code testé : ec08163f2b6abaa6690c5d5d1780594fdf0cc954
joué par : sous-agent neuf

siege: c | profil: t15-Bc | lang: pt-BR | device: tablet8 | font: 100 | mode: pro
mission: synthe | buts: son (écran 9, Supersaw), regle (écran 12-13, coupure 515 Hz), garde (écran 29, « Saw Escura Bia »)
promesse: id=P090 | texte: « Baixo 808 Desliza de uma nota para outra, nada para baixar » | ecran: 8 | tenue: oui | pourquoi: les synthés jouent tout de suite sans rien télécharger ; la phrase « O som é criado no aparelho, sem internet » n'a jamais été vue
promesse: id=P086 | texte: « Som guardado nos seus favoritos: “Saw Escura Bia”. » | ecran: 29 | tenue: non | pourquoi: le son se retrouve bien dans « Trocar o som » > Favoritos, même dans un nouveau projet (écran 44-45), mais le texte promis (biblioteca, todos os projetos) n'est jamais affiché
promesse: id=P020 | texte: « ↶ Desfazer » | ecran: 18 | tenue: oui | pourquoi: ↶ a rendu le Supersaw réglé (515 Hz, 10 %) après mon « Aleatório » par erreur
hesitations:
  - ecran: 3 | cherchais: une entrée « synthé » depuis l'accueil | regarde: les cartes de projets, aucune entrée directe
  - ecran: 7 | cherchais: l'étoile ☆ annoncée pour mettre en favori | regarde: les boutons de sons, aucune ☆ visible
  - ecran: 26 | cherchais: pourquoi mon texte n'entrait pas | regarde: le champ du nom vidé par ✕, plus de curseur
abandon: jamais
maladresses:
  - écran 15 (mauvais bouton) : « Aleatório » a remplacé tout mon réglage, sans toast « Cancelar » ; ↶ a tout réparé (écran 18). L'appli aide, mais seulement si on connaît ↶.
  - écran 23 (retour au mauvais moment) : retour dans « Guardar este som » ferme la fenêtre, rien perdu, réglages gardés. Bien.
incidents-banc:
  - aucun
defauts:
  - geste: 15 | ecran.vu: 15 | cible: bouton (dé) « Aleatório » | geste.type: touche
    attendu: un toast « Som novo … Cancelar » comme au choix d'un son | obtenu: réglage écrasé en silence, puce « Supersaw Synth », liste sautée sur Baixos
    symptome: sans-aide | gravite: contourne-en-1-gestes | revu: oui: ecran 18 | banc?: non | promesse: P020
  - geste: 29 | ecran.vu: 29 | cible: « Som guardado nos seus favoritos: “Saw Escura Bia”. » | geste.type: touche
    attendu: dire que le son est dans la biblioteca, dans « Trocar o som », pour todos os projetos | obtenu: seulement « favoritos », sans dire où ni pour quels projets
    symptome: texte-faux | gravite: finition | revu: oui: ecran 36 | banc?: non | promesse: P086
  - geste: 9 | ecran.vu: 9 | cible: toast « Som novo: Supersaw ✓ Cancelar » | geste.type: touche
    attendu: le toast à côté du titre | obtenu: le toast couvre « Minha primeira batida Salvo » (même chose écran 46)
    symptome: cache | gravite: finition | revu: oui: ecran 46 | banc?: non | promesse: -
  - geste: 30 | ecran.vu: 30 | cible: bouton « Supersaw Saw Escura Bia » ⋮ | geste.type: touche
    attendu: un seul nom pour la piste | obtenu: noms qui changent : « Supersaw Synth » (15), « Supersaw Saw Escura Bia » (30), « Som de: Synth » (32, 51), « Ficha: Supersaw » (35)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 51 | banc?: non | promesse: -
  - geste: 20 | ecran.vu: 20 | cible: curseur « Ressonância » | geste.type: glisse
    attendu: le panneau reste sur les réglages | obtenu: le panneau défile tout seul vers la liste Baixos (mauvaise catégorie pour un Supersaw)
    symptome: perdu | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 7 | ecran.vu: 7 | cible: « Toque em ☆ num som para achá-lo em “Favoritos” » | geste.type: touche
    attendu: une ☆ sur chaque son | obtenu: aucune ☆ visible sur les boutons de sons
    symptome: incompris | gravite: finition | revu: oui: ecran 8 | banc?: non | promesse: P086
  - geste: 26 | ecran.vu: 26 | cible: champ du nom après ✕ | geste.type: ecris
    attendu: écrire directement après avoir vidé le champ | obtenu: le ✕ enlève le curseur, il faut retoucher le champ
    symptome: rien | gravite: contourne-en-1-gestes | revu: oui: ecran 28 | banc?: clavier | promesse: -
  - geste: 11 | ecran.vu: 11 | cible: « “Guardar este som” o salva… » [coupé] | geste.type: touche
    attendu: phrase d'aide entière | obtenu: ligne du haut coupée (même chose écran 48-50 : « Renomear “Saw Escura Bia” » [coupé])
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 50 | banc?: non | promesse: -
  - geste: 35 | ecran.vu: 35 | cible: HISTÓRICO « Nada ainda » | geste.type: touche
    attendu: la liste de mes changements (son, coupure, résonance) | obtenu: « Nada ainda »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: P020
mots-faux:
  - ecran: 29 | vu: favoritos | attendu: biblioteca
  - ecran: 32 | vu: Som de: Synth | attendu: Som de: Saw Escura Bia
