code testé : 3c6abd3a5920ce97ddb26f73aae1604835b13c74
joué par : sous-agent neuf

siege: b | profil: t12-Eb | lang: pl | device: tablet8 | font: 100 | mode: pro
mission: exports | buts: spotify, club, retrouve
promesse: id=P096 | texte: « Głośno, jak w klubie (−8 LUFS), mierzone na najgłośniejszym fragmencie. Wyjście łagodnie rośnie, by tam dojść; eksport zbliża się, jak tylko może, nie zgniatając dźwięku. » | ecran: 39 | tenue: oui | pourquoi: page Miks : phrase complète avec le chiffre ; export Klub fini à −8,2 LUFS (écran 25), mais la fenêtre « Udostępnij » n'en montre qu'un bout (voir défaut)
promesse: id=P104 | texte: « Gotowe » / « Bit-streaming-pętla-20261209-161327.wav, kopia jest też w Muzyka › BenStudio. » | ecran: 14 | tenue: oui | pourquoi: après chaque export (WAV streaming, WAV klub, M4A klub) le nom du fichier et l'emplacement de la copie s'affichent
promesse: id=P105 | texte: « Moje pliki Znajdź i udostępnij: M4A, WAV, wideo, .zip » | ecran: 26 | tenue: oui | pourquoi: les 4 fichiers listés, plus récents d'abord, « Udostępnij » rouvre le partage (écran 27, envoyé par Drive) ; accessible aussi depuis « Więcej » (écran 46)
hesitations:
  - ecran: 4 | cherchais: comment donner un nom distinct à l'export streaming | regarde: seul le champ « Nazwa » sert à la fois au fichier et au nom du morceau, avec l'interrupteur dessous
  - ecran: 17 | cherchais: le bouton « Klub » | regarde: une ligne « Zapisano w Muzyka › BenStudio » apparue en haut décale tout de 84 px ; mon toucher a basculé l'interrupteur de renommage à la place
  - ecran: 21 | cherchais: le chiffre LUFS du mode Klub dans la fenêtre de partage | regarde: seulement « głośno, jak muzyka klubowa » ; le chiffre et l'explication complète sont dans Miks › Inne pliki
abandon: jamais
incidents-banc:
defauts:
  - geste: 5 | ecran.vu: 5 | cible: icône ✕ @ 834,290 | geste.type: touche
    attendu: vider le nom du fichier sans toucher au nom du projet (l'interrupteur était « Zmień też nazwę utworu » [non coché]) | obtenu: l'interrupteur passe tout seul à [coché] « „Udostępnij” zmienia nazwę „Mój pierwszy bit” na „”. » ; sans le voir, le projet aurait été renommé
    symptome: incompris
    gravite: contourne-en-1-gestes | revu: non | banc?: non | promesse: -
  - geste: 21 | ecran.vu: 21 | cible: texte « Streaming : jak muzyka w streamingu (−14 LUFS, poziom Spotify i YouTube) Klub : głośno, jak muzyka klubowa » | geste.type: touche
    attendu: pour Klub le même niveau d'info que Streaming : le chiffre (−8 LUFS) et la phrase « Wyjście łagodnie rośnie… nie zgniatając dźwięku » | obtenu: « Klub : głośno, jak muzyka klubowa » sans chiffre ni explication ; idem à l'écran 19 « Głośność: −8,0, głośno, jak muzyka klubowa » ; la phrase complète n'existe que dans Miks (écran 39)
    symptome: texte-faux
    gravite: finition | revu: oui: ecran 19 | banc?: non | promesse: P096
  - geste: 20 | ecran.vu: 20 | cible: texte « −8,0 LUFS · szczyt — dBTP » | geste.type: touche
    attendu: un pic chiffré dans « szczegóły » (ou rien) | obtenu: un tiret « — » à la place du chiffre avant l'export
    symptome: texte-faux
    gravite: finition | revu: non | banc?: son | promesse: -
  - geste: 11 | ecran.vu: 26 | cible: texte « Bit-streaming-pętla-20261209-161327.wav » | geste.type: touche
    attendu: comme pour « …-pętla-klub-… », un repère « streaming » dans le nom du fichier pour distinguer les versions dans Moje pliki | obtenu: la cible Streaming ne laisse aucune trace dans le nom (le mot « streaming » vient seulement du nom que j'ai tapé) ; Klub, lui, est marqué
    symptome: incompris
    gravite: finition | revu: oui: ecran 46 | banc?: non | promesse: P105
  - geste: 14 | ecran.vu: 15 | cible: icône ↶ « Cofnij » @ 123,1293 | geste.type: touche
    attendu: après un simple export sans rien changer au morceau, « Cofnij » reste [désactivé] comme avant | obtenu: « Cofnij » devient actif : on ne sait pas ce qu'il annulerait
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 21 | vu: Streaming : / Klub : (espace avant les deux-points, typographie française) | attendu: Streaming: / Klub:
