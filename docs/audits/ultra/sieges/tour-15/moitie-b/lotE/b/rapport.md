code testé : ec08163f2b6abaa6690c5d5d1780594fdf0cc954
joué par : sous-agent neuf
siege: b | profil: t15-Eb | lang: pl | device: tablet8 | font: 100 | mode: pro
mission: exports | buts: spotify, club, retrouve
promesse: id=P096 | texte: Głośno, jak w klubie (−8 LUFS), mierzone na najgłośniejszym fragmencie. Wyjście łagodnie rośnie, by tam dojść; eksport zbliża się, jak tylko może, nie zgniatając dźwięku. | ecran: 30 | tenue: oui | pourquoi: export Klub annoncé à −8,2 LUFS (écran 19) ; le compteur du Miks ne bouge pas en lecture (fiche à part, chiffres du banc)
promesse: id=P104 | texte: Mój-pierwszy-bit-pętla-streaming-20261209-184642.m4a, kopia jest też w Muzyka › BenStudio. | ecran: 7 | tenue: oui | pourquoi: message « Gotowe » avec nom de fichier et copie, idem pour le .wav (écran 19)
promesse: id=P105 | texte: Moje pliki · Znajdź i udostępnij | ecran: 20 | tenue: oui | pourquoi: les 3 fichiers listés, « Udostępnij » renvoie bien (écrans 22 et 43), aussi par Więcej › Moje pliki (écran 57)
hesitations:
  - ecran: 11 | cherchais: le texte « Głośno, jak w klubie… » de la promesse dans la feuille d'export | regarde: il n'est que dans Miks › WYJŚCIE GŁÓWNE (écran 30)
  - ecran: 47 | cherchais: le contenu de « Zaawansowane » | regarde: caché sous la barre du guide, il a fallu faire défiler
abandon: jamais
incidents-banc:
  - geste: 6 | attente: 0 | vu: suffixe « · 1 » / « · 2 » du titre de partage = compteur du banc
  - geste: 57 | attente: 0 | vu: « Son : export » reste affiché sur la fenêtre Moje pliki (banc)
  - geste: 37 | attente: 0 | vu: j'ai enchaîné deux gestes (#37 et #38, deux « Ponów ») dans un seul appel Bash ; outils hors human-act.py : lecture des consignes, du brief et d'une capture de mon siège
defauts:
  - geste: 33 | ecran.vu: 33 | cible: icône ↶ « Cofnij » | geste.type: touche
    attendu: annuler le changement de cible (Klub → Streaming) ou dire ce qui est annulé | obtenu: « Cofnij » se grise, « Klub » reste sélectionné, le guide passe de 31 % à 27 % ; puis « Ponów » met Streaming, un second « Ponów » remet Klub
    symptome: incompris | gravite: contourne-en-2-gestes | revu: oui: ecran 36 | banc?: non | promesse: -
  - geste: 26 | ecran.vu: 26 | cible: Głośność docelowa | geste.type: touche
    attendu: aide en polonais avec les noms des boutons (« Klub ») | obtenu: l'aide « ? » écrit « Club (−8 LUFS) » alors que le bouton dit « Klub »
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: P096
  - geste: 12 | ecran.vu: 12 | cible: Streaming : jak muzyka… Klub : głośno… | geste.type: touche
    attendu: « Streaming: » sans espace avant les deux-points (polonais), et une ligne pour Auto et Wył. | obtenu: espace à la française avant « : », Auto et Wył. pas expliqués
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 56 | ecran.vu: 56 | cible: bouton « Apple Music » [sélectionné] | geste.type: touche
    attendu: les mêmes cibles partout | obtenu: Miks propose 6 cibles (Auto, Klub, Streaming, Apple Music, Wolny, Wył.), la feuille d'export 4 seulement ; « Apple Music » n'y apparaît que si le projet l'a déjà
    symptome: incompris | gravite: finition | revu: oui: ecran 56 | banc?: non | promesse: -
  - geste: 30 | ecran.vu: 31 | cible: Cel: Klub · −8 LUFS · twój utwór ma −28,6 LUFS | geste.type: touche
    attendu: pendant la lecture, la sortie « rośnie łagodnie » vers −8 comme promis | obtenu: la valeur reste figée à −28,6 LUFS sur trois écrans de lecture
    symptome: rien | gravite: finition | revu: oui: ecran 31 | banc?: son | promesse: P096
  - geste: 11 | ecran.vu: 11 | cible: −8,0 LUFS · szczyt — dBTP | geste.type: touche
    attendu: une valeur de crête, et l'unité après « Głośność: −14,0 » | obtenu: un tiret à la place du pic ; « Głośność: −14,0 » sans « LUFS »
    symptome: texte-faux | gravite: finition | revu: non | banc?: son | promesse: -
  - geste: 24 | ecran.vu: 24 | cible: Automatyzuj ustawienie | geste.type: touche
    attendu: une seule paire de commandes | obtenu: « Automatyzuj » / « Co gra » puis encore « Automatyzuj ustawienie » / « Co gra » sur le même écran
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 41 | ecran.vu: 41 | cible: Udostępnij | geste.type: touche
    attendu: dans Moje pliki, pouvoir écouter ou supprimer un fichier | obtenu: seul « Udostępnij » est proposé par fichier
    symptome: sans-aide | gravite: finition | revu: oui: ecran 57 | banc?: non | promesse: P105
mots-faux:
  - ecran: 46 | vu: Fade-out | attendu: Wyciszenie
  - ecran: 26 | vu: Club | attendu: Klub
