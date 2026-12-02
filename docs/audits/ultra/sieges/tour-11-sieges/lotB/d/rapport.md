code testé : dee2a89e7d9c2b11f7625672a74258c97a915a59
joué par : sous-agent neuf
siege: d | profil: t11-Bd | lang: pt-BR | device: phone360 | font: 130 | mode: simple
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=P059 | texte: « Feito Próxima etapa » / « Parabéns, deu certo! » | ecran: 13 | tenue: oui | pourquoi: chaque étape réussie est saluée (aussi écrans 47, 132, 173)
promesse: id=P061 | texte: « Quase lá! » « Faltam 3 etapas. » | ecran: 230 | tenue: pas vue | pourquoi: le Bravo final ne vient pas, 3 étapes (ch5 x2, ch6) restent non validées alors qu'elles sont faites
promesse: id=P055 | texte: « o kit é o do house, os sons da bateria eletrônica 909… Está tudo pronto: você não precisa ajustar nada. » | ecran: 26 | tenue: non | pourquoi: la puce dit « Kit: Estúdio », le pad « Bumbo de estúdio » et l'appli propose « Baixar o kit House (4 MB) »
promesse: id=P062 | texte: « Mostre-me » / « Pronto. Vou deixar como estava… » | ecran: 15 | tenue: oui | pourquoi: l'appli fait le geste puis remet tout (aussi écran 185)
oeil-neuf: q1 | ecran: 236 | image: 236 | la puce verte « Todas as notas pontilhadas estão no lugar » a l'air d'un bouton mais ne fait rien ; « Som » sans cadre se touche
oeil-neuf: q6 | ecran: 236 | image: 236 | l'éditeur dit « tout est en place » mais la carte du tuto redemande le compasso 1 : aucune preuve, aucune suite
oeil-neuf: q9 | ecran: 236 | image: 236 | onglet « Compartilh / ar » coupé en deux lignes ; consigne « compasso 1 (L… » coupée ; « O baixo » rogné en haut
hesitations:
  - ecran: 121 | cherchais: un bouton qui fait l'étape à ma place | regarde: « Eu faço » (= « je le fais moi-même ») montre seulement où toucher
  - ecran: 191 | cherchais: les parties « Drop 2 » et « Fim » à ajouter | regarde: puces cachées sous la carte du tuto, il faut faire défiler sans signe
  - ecran: 109 | cherchais: les notes pontilhadas du baixo | regarde: notes très petites sur un petit écran à 130 %
abandon: ecran 236 | parce que le « Bravo » ne vient jamais : les étapes faites ne se valident pas et le saut « ir até lá » ne m'amène pas au bon compasso
incidents-banc:
  - geste: 0 | attente: 0 | vu: code joué dee2a89e7 (rapport du banc), pas 25e225dfd annoncé par la consigne
  - geste: 0 | attente: 0 | vu: outils hors human-act : lecture du brief et des consignes au départ, Read de mes propres images png, un ls/tail du journal de mon dossier
  - geste: 226 | attente: 50 | vu: export « Preparando sua música… Verificação » long avant le choix d'app (banc?: temps)
defauts:
  - geste: 26 | ecran.vu: 26 | cible: « Está tudo pronto: você não precisa ajustar nada. » | geste.type: touche
    attendu: kit House déjà chargé | obtenu: « Kit: Estúdio », « Bumbo de estúdio », offre « Baixar o kit House (4 MB) »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: P055
  - geste: 110 | ecran.vu: 111 | cible: « Sua vez: toque nas notas pontilhadas do compasso 1 (Lá grave, Lá agudo). » | geste.type: touche
    attendu: étape validée quand toutes les notes pontilhadas sont posées | obtenu: étape non faite, puis « Sem baixo, sua música não vai ter grave nem quique » ; écran 236 dit « Todas as notas pontilhadas estão no lugar » sans valider
    symptome: incompris | gravite: mission-impossible | revu: oui: ecran 236 | banc?: non | promesse: P061
  - geste: 160 | ecran.vu: 161 | cible: « Sua vez: escreva as 8 notas do compasso 2. » | geste.type: touche
    attendu: étape validée après les 8 notes | obtenu: « Esta etapa ainda não foi feita » ; validée seulement après « Copiar nos próximos compassos », jamais demandé
    symptome: sans-aide | gravite: contourne-en-2-gestes | revu: oui: ecran 159 | banc?: non | promesse: P061
  - geste: 135 | ecran.vu: 137 | cible: « Sua vez: faça os compassos 3 e 4: outro acorde, o de Ré. » | geste.type: touche
    attendu: étape faisable sur petit écran | obtenu: accords du bas cachés sous la carte, étape restée non faite (écran 230)
    symptome: cache | gravite: mission-impossible | revu: non | banc?: non | promesse: P061
  - geste: 231 | ecran.vu: 231 | cible: « Capítulo 5/15 · O baixo Sua vez: toque nas notas pontilhadas do compasso 1 (Lá grave, Lá agudo). » | geste.type: touche
    attendu: « Toque numa delas para ir até lá » m'emmène au Baixo, compasso 1 | obtenu: reste sur Compartilhar ; Teclado ouvre Melodia, Drop 2, compasso 2
    symptome: mauvais-ecran | gravite: mission-impossible | revu: oui: ecran 235 | banc?: non | promesse: P061
  - geste: 146 | ecran.vu: 146 | cible: « Falta tocar 1 nota pontilhada » | geste.type: touche
    attendu: la grille reste en place sous le doigt | obtenu: la grille monte de 41 px quand le message change, note parasite posée (aussi #128 : +134 px, accords sous la carte)
    symptome: perdu | gravite: contourne-en-2-gestes | revu: oui: ecran 129 | banc?: non | promesse: -
  - geste: 207 | ecran.vu: 208 | cible: « Ir para a parte Drop 2 » | geste.type: touche
    attendu: le Prato se pose dans Drop | obtenu: saute vers Drop 2, il faut retoucher
    symptome: mauvais-ecran | gravite: contourne-en-2-gestes | revu: non | banc?: non | promesse: -
  - geste: 5 | ecran.vu: 5 | cible: « Compartilhar » | geste.type: touche
    attendu: nom d'onglet entier | obtenu: « Compartilh / ar » coupé en deux lignes (aussi écran 236)
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 236 | banc?: non | promesse: -
  - geste: 13 | ecran.vu: 13 | cible: « Bumbo de estú… » | geste.type: touche
    attendu: nom du pad entier | obtenu: nom coupé
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 17 | ecran.vu: 17 | cible: « Voltar ao tutorial » | geste.type: touche
    attendu: bouton visible en entier | obtenu: coupé par le bas de l'écran
    symptome: texte-coupe | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 121 | vu: Eu faço | attendu: Faça por mim
