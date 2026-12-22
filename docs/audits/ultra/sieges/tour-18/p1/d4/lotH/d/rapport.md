code testé : c297325cdb47d6d086ac7ec1a1ed394434661601
joué par : sous-agent neuf

siege: d | profil: t181-Hd (31 ans, entraîneur de foot, niveau moyen, change d'avis) | lang: ja | device: phone | font: 100 | mode: pro
mission: exports | buts: spotify, club, retrouve (le banc : « mission exports : reussie », fichiers Spotify et club ; les trois fichiers vus dans « マイファイル », écran 61)
promesse: id=P103 | texte: « 準備OK：ソロの消し忘れも、ミュートしたトラックもありません。 » | ecran: 41 | tenue: oui | pourquoi: affichée sans solo ni piste coupée ; remplacée par « ミュート中なのでファイルに入りません：シンセ。 » dès que je coupe une piste (écran 45), revenue après « 全部また聞く » (écran 46). Pas affichée tant que ce n'est qu'une boucle ou une seule partie (une autre remarque la remplace). Le titre de la feuille est une question, « シェアの準備はいい？ » ; « ✓ シェアの準備OK » se lit après l'export (écran 23)
promesse: id=P104 | texte: « 準備できました » / « はじめてのビート-ループ-ストリーミング-20261222-153351.m4a。コピーは ミュージック › BenStudio にもあります。 » | ecran: 21 | tenue: oui | pourquoi: même message aux 3 envois (écrans 21, 31, 60) et les 3 fichiers sont dans « マイファイル » ; le dossier du téléphone lui-même n'est pas vérifiable au banc
perdu:
  - geste: #13 | ecran: 14, bas de la page Mixage | je voulais: annuler et retrouver la feuille de partage ou mes faders | j'ai touché: bouton « キャンセル » | attendu: retour à l'endroit d'où je venais | obtenu: la page Mixage a défilé toute seule jusqu'aux réglages du fichier, sans un mot disant que c'est annulé ; j'ai cru être sur une autre page | gestes pour m'en sortir: 3 | genre: retour surprenant
  - geste: #54 | ecran: 55, réglages du fichier dans Mixage | je voulais: savoir comment finit mon morceau | j'ai touché: bouton « キャンセル » | attendu: « フェードアウト » sur « なし » comme pour la boucle (écran 23) | obtenu: « ショート (3秒) » est choisi alors que je n'y ai pas touché ; je ne l'avais pas vu dans la feuille de partage (dont je n'ai pas fait défiler le bas pour le morceau) | gestes pour m'en sortir: 0 | genre: perdu
ecrans-vus:
  - Accueil : 1
  - Sons, batterie : 2
  - Mixage : 3
  - Sons, Acid 303 : 5
  - Feuille de partage : 9
  - Création du fichier en cours : 13
  - Réglages du fichier, bas du Mixage : 14
  - Menu de partage du téléphone (choix de l'appli) : 20
  - Bilan « 準備できました » : 21
  - Mes fichiers « マイファイル » : 22
  - Structure, onglet Parties : 35
maladresses:
  - geste: #13 | envoi lancé avec 16 mesures, puis annulé en plein milieu car je préférais 8 | aidé en partie : « キャンセル » est bien visible, les réglages sont gardés et aucun fichier annulé ne traîne dans la liste, mais l'appli ne dit rien et me dépose ailleurs
  - geste: #24 | solo laissé par erreur sur la batterie avant de partager | aidé : bandeau « ドラム でソロ中 すべてオフ » puis avertissement et bouton dans la feuille de partage
  - geste: #30 | parti avec retour au moment de choisir l'appli | aidé : le bilan dit que le fichier est prêt et où est la copie
fonctions:
  - fonction: REM-098 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #8 | pourquoi: « シェア » est écrit en bas de l'écran, avec l'icône habituelle, sur Sons, Mixage et Structure
  - fonction: REM-099 | trouvee: seul | gestes: 2 | marche: oui | facile: 5 | faite: 5 | preuve: #20 | pourquoi: gros bouton « シェア », puis choix de l'appli ; refait avec Gmail (#59) ; l'envoi réel n'existe pas au banc
  - fonction: REM-100 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 3 | preuve: #13 | pourquoi: la création s'arrête et ne laisse pas de fichier, mais rien ne dit « annulé » et depuis Mixage la page se déplace
  - fonction: REM-103 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #10 | pourquoi: « ループの長さ » 4, 8, 16, 32 ; la durée et la phrase d'explication suivent (0:16 puis 0:32, et retour au #17)
  - fonction: REM-104 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 5 | preuve: #11 | pourquoi: « ストリーミング » et « クラブ » expliqués en mots simples ; le bilan rappelle le volume visé
  - fonction: REM-105 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #9 | pourquoi: un bouton sous l'avertissement remet la piste coupée (#9, #45) ou enlève le solo (#26) ; « 全部また聞く » se lit plutôt « tout réécouter »
creation: finie | ce que j'ai fait: boucle de 8 mesures, Acid 303 coupée puis remise, envoyée en « ストリーミング » par WhatsApp ; une version « クラブ » ; puis un petit morceau A + B×4 envoyé par Gmail
note-navigation: 4 | meilleur ecran: feuille de partage (elle voit la piste coupée et le solo, et répare d'une touche) | pire ecran: Mixage après une annulation | phrase: « Il m'a rattrapé avant que j'envoie un fichier incomplet, mais quand j'annule il me pose ailleurs sans rien dire. »
abandon: jamais
incidents-banc:
  - geste: #31 | attente: 0 | vu: « BrokenPipeError » dans mon terminal, causée par ma propre coupe de la sortie (head) ; l'écran 32 est bien venu, geste non refait
  - geste: #61 | attente: 0 | vu: outils hors human-act.py : lecture du brief et des consignes, lecture des images de mon siège, lecture de journal.txt de mon siège (numéros des gestes) ; notes écrites en une fois à la fin, pas au 40e geste
defauts:
  - geste: #13 | ecran.vu: 14 | cible: bouton « キャンセル » @ 462,752 | geste.type: touche
    attendu: revenir là où j'étais (haut du Mixage ou feuille de partage), avec un mot disant que c'est annulé | obtenu: partage ouvert depuis Mixage, l'annulation me laisse en bas de la page, au milieu des réglages du fichier, sans message ; depuis « サウンド » (écran 51) je reste bien en place, mais toujours sans message
    symptome: mauvais-ecran | gravite: contourne-en-1-gestes | revu: oui: ecran 55 | banc?: non | promesse: -
mots-faux:
  - ecran: 9 | vu: 全部また聞く (se lit « tout réécouter », comme une lecture) | attendu: 全部のミュートを解除 (ou « 全部また聞こえるように », déjà écrit pour le solo, écran 26)
