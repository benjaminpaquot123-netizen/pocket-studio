code testé : ec08163f2b6abaa6690c5d5d1780594fdf0cc954
joué par : sous-agent neuf
siege: c | profil: t15-Ec | lang: tr | device: phone | font: 100 | mode: simple
mission: padlive | buts: son, stop, prise
promesse: id=P006 | texte: Pad Live YENİ Çalmaya hazır padler, senin seslerin, canlı efektler. Hemen ses verir. | ecran: 6 | tenue: oui | pourquoi: le pad « Clap » a sonné dès le premier toucher, les boucles partent aussi (écrans 7-8)
promesse: id=P066 | texte: Çaldığımı kaydet (texte d'aide non ouvert, comportement vérifié) | ecran: 12 | tenue: oui | pourquoi: « Kaydın: 3 ölçü » en mesures entières, posé sur « Boş pad B1 » puis rejoué ; un autre posé « Bir Live bloğuna » ; REC du haut a donné « Performans kaydedildi · 0:13 »
promesse: id=P067 | texte: Hepsini durdur / Bloklar / Büyük pad'ler / Paylaş | ecran: 21 | tenue: oui | pourquoi: Hepsini durdur coupe tout (et clôt la prise REC), Bloklar ouvre le Live (écran 42), Büyük pad'ler plein écran (26), Paylaş ouvre le partage (30-32)
hesitations:
  - ecran: 3 | cherchais: la carte Pad Live coupée en bas de l'accueil | regarde: j'ai dû faire défiler pour pouvoir l'ouvrir
  - ecran: 40 | cherchais: « Daha fazla » cité par le message | regarde: le bouton s'appelle « Diğer », j'ai deviné
abandon: jamais
incidents-banc:
defauts:
  - geste: 39 | ecran.vu: 40 | cible: Kaydın bir Live bloğunda (Daha fazla › Bloklar). | geste.type: touche
    attendu: le message s'affiche dans un espace libre, lisible | obtenu: le message jaune est écrit par-dessus les noms des pads de la 4e rangée (Yükseliş, Darbe, Düşüş, “Go!”), les deux deviennent illisibles
    symptome: cache | gravite: finition | revu: non | banc?: non | promesse: P066
  - geste: 39 | ecran.vu: 40 | cible: Kaydın bir Live bloğunda (Daha fazla › Bloklar). | geste.type: touche
    attendu: le chemin nomme le vrai bouton « Diğer › Bloklar » | obtenu: il dit « Daha fazla », qui n'existe nulle part à l'écran (le bouton s'appelle « Diğer »)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 41 | banc?: non | promesse: P067
  - geste: 20 | ecran.vu: 21 | cible: Kaydının canlı pad'leri “Pads live” ses kanalında. | geste.type: touche
    attendu: un nom de piste en turc (« Canlı padler ») | obtenu: « Pads live » non traduit, le même nom revient comme piste dans le Live (écran 42)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 42 | banc?: non | promesse: -
  - geste: 2 | ecran.vu: 3 | cible: bouton (quatre vagues) → « Pad Live YENİ Çalmaya hazır padler, senin seslerin, canlı efektler. Hemen ses verir. » [coupé] | geste.type: touche
    attendu: toucher la carte visible (même coupée) ouvre Pad Live | obtenu: rien ne se passe ; il faut faire défiler puis retoucher
    symptome: rien | gravite: contourne-en-2-gestes | revu: oui: ecran 4 | banc?: non | promesse: P006
  - geste: 9 | ecran.vu: 10 | cible: texte « Clap » @ 179,325 | geste.type: touche
    attendu: 8 frappes rapides = 8 claps | obtenu: « a joué 5 fois » pour 8 frappes (Korna 2 sur 4 au geste 17, Hi-hat 3 sur 4 au geste 36)
    symptome: perdu | gravite: finition | revu: oui: ecran 37 | banc?: son | promesse: P006
mots-faux:
  - ecran: 2 | vu: padler | attendu: pad'ler (écrit ainsi ailleurs : « Büyük pad'ler », « canlı pad'leri »)
  - ecran: 31 | vu: Şarkını hazırlıyorum… | attendu: Performansını hazırlıyorum… (on partage une performance, pas une chanson)
