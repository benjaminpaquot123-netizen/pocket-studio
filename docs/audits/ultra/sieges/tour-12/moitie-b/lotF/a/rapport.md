code testé : 3c6abd3a5920ce97ddb26f73aae1604835b13c74
joué par : sous-agent neuf

```
siege: a | profil: t12-Fa pro-releve-le-defi | lang: id | device: phone | font: 100 | mode: pro
mission: defi | buts: ouvert, tente, compris
promesse: id=P008 | texte: « Tantangan Dengarkan ritme, mainkan lagi di pad: kumpulkan bintang. » | ecran: 8 | tenue: oui | pourquoi: défi 1 ouvert, rythme écouté (pad A2 allumé), refait sur A2 : « Sempurna! 4 dari 4. » et 3 étoiles
promesse: id=P064 | texte: « “Paket” mengisi halaman yang tampil dengan suara satu gaya; “Batal” mengembalikannya. Bintang “Tantangan” memulai tantangan. » | ecran: 30 | tenue: oui | pourquoi: Techno remplit la page A (14 pads sur 16), « Batal » remet Loop kick/Clap…, l'étoile « Tantangan » ouvre le défi et suit les pads du pack (A4 Impact, A9 Laser)
hesitations:
  - ecran: 2 | cherchais: la carte « Tantangan » sur l'accueil | regarde: elle est sous le bord de l'écran, mon premier toucher ne fait rien, il faut faire défiler
  - ecran: 19 | cherchais: le bouton « Paket » dont parle l'aide | regarde: une simple icône (notes sur une pile) sans mot, trouvée en devinant
  - ecran: 17 | cherchais: pourquoi « Sedikit terlalu lambat » sur Ping-pong (2 pads) | regarde: ordre juste, retard dû à l'enchaînement de gestes sur deux pads (banc rythme)
abandon: jamais
incidents-banc:
defauts:
  - geste: 23 | ecran.vu: 24 | cible: bouton ★ « Tantangan » @ 503,135 | geste.type: touche
    attendu: les pads restent lisibles et assez grands pour taper le défi (comme écran 5) | obtenu: avec « Lainnya » ouvert + pack + défi, les 16 pads deviennent des pastilles d'environ 30 px, noms réduits à « S… », « B… » ; le défi demande « A4 · Impact » qu'on ne peut plus lire sur les pads
    symptome: hors-pouce | gravite: contourne-en-1-gestes | revu: oui: ecran 33 | banc?: non | promesse: P008
  - geste: 32 | ecran.vu: 33 | cible: texte « Ketuk: A2 · Clap, A5 · Klakson » @ 294,594 | geste.type: touche
    attendu: noms de pads entiers pendant un défi | obtenu: avec « Lainnya » ouvert, les pads rétrécis coupent leurs noms (« Loop … », « Teriak… », « Build-… », étiquettes « lo… » « p… ») ; « Tutup » les rend normaux
    symptome: texte-coupe | gravite: finition | revu: oui: ecran 24 | banc?: non | promesse: -
  - geste: 21 | ecran.vu: 19 | cible: bouton (notes sur une pile) @ 318,135 | geste.type: touche
    attendu: un bouton nommé « Paket » comme le dit l'aide « Halaman dan paket » | obtenu: icône seule, aucun mot visible ; il faut deviner (ou ouvrir l'aide) pour trouver le pack
    symptome: sans-nom | gravite: finition | revu: non | banc?: non | promesse: P064
  - geste: 22 | ecran.vu: 23 | cible: texte « + » @ 333,336 | geste.type: touche
    attendu: « Paket » remplit la page affichée | obtenu: après Techno, A7 et A8 restent vides (« + »), 14 pads sur 16
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: P064
mots-faux:
```
