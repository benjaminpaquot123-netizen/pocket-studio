code testé : 3c6abd3a5920ce97ddb26f73aae1604835b13c74
joué par : sous-agent neuf
```
siege: c | profil: t12-Ec joue-en-direct-sur-les-pads | lang: tr | device: phone | font: 100 | mode: simple
mission: padlive | buts: son, stop, prise
promesse: id=P006 | texte: Pad Live YENİ Çalmaya hazır padler, senin seslerin, canlı efektler. Hemen ses verir. | ecran: 4 | tenue: oui | pourquoi: pads remplis en 1 attente, le pad Kick sonne au premier toucher (écran 7)
promesse: id=P066 | texte: Pad'lerde çaldığını tam ölçüler halinde kaydeder; sonra boş bir pad'e ya da Live'daki bir bloğa koy. Üstteki REC, bütün performansını kaydedip şarkı yapar. | ecran: 48 | tenue: oui | pourquoi: prise de 5 mesures posée sur B1 (écran 16-18), prise de 2 mesures posée dans un bloc Live (écran 53), REC du haut donne « Performans kaydedildi · 0:09 »
promesse: id=P067 | texte: Hepsini durdur (alttaki kırmızı kare) her şeyi durdurur … Bloklar tam Live'ı açar … Büyük pad'ler pad'leri tüm ekranda gösterir … Paylaş performansını dosyaya çevirir. | ecran: 51 | tenue: oui | pourquoi: tout s'arrête (écran 28), Bloklar ouvre le Live (34), gros pads plein écran (30), partage M4A jusqu'au choix d'appli (39)
hesitations:
  - ecran: 3 | cherchais: la carte Pad Live | regarde: elle est coupée en bas de l'accueil, mon toucher sur la partie visible n'a rien fait, j'ai dû faire défiler
  - ecran: 29 | cherchais: Partager ma perf après avoir fermé le bandeau | regarde: le bouton Paylaş n'apparaît dans « Diğer » qu'une fois une perf enregistrée
abandon: jamais
incidents-banc:
defauts:
  - geste: 46 | ecran.vu: 47 | cible: texte « Kaydın bir Live bloğunda (Daha fazla › Bloklar). » | geste.type: touche
    attendu: le message renvoie au bouton tel qu'il est écrit : « Diğer › Bloklar » | obtenu: il dit « Daha fazla », mot qui n'existe nulle part sur l'écran (le bouton s'appelle « Diğer »)
    symptome: texte-faux | gravite: finition | revu: non | banc?: non | promesse: P066
  - geste: 23 | ecran.vu: 24 | cible: texte « Kaydının canlı pad'leri “Pads live” ses kanalında. » | geste.type: touche
    attendu: le nom du canal en turc (« Canlı pad'ler ») | obtenu: « Pads live » non traduit, repris tel quel comme en-tête de colonne dans les Bloklar (écran 34)
    symptome: texte-faux | gravite: finition | revu: oui: ecran 34 | banc?: non | promesse: -
mots-faux:
  - ecran: 24 | vu: Pads live | attendu: Canlı pad'ler
  - ecran: 47 | vu: Daha fazla | attendu: Diğer
```
