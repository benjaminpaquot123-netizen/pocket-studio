code testé : ec08163f2b6abaa6690c5d5d1780594fdf0cc954
joué par : sous-agent neuf
siege: a | profil: t15-Fa | lang: id | device: phone | font: 100 | mode: pro
mission: defi | buts: ouvert, tente, compris
promesse: id=P008 | texte: Tantangan Dengarkan ritme, mainkan lagi di pad: kumpulkan bintang. | ecran: 6 | tenue: oui | pourquoi: défi 1 ouvert depuis l'accueil, rythme écouté, refait sur A2, « Sempurna! 4 dari 4. » et 3 étoiles
promesse: id=P064 | texte: “Paket” mengisi halaman yang tampil dengan suara satu gaya; “Batal” mengembalikannya. Bintang “Tantangan” memulai tantangan. | ecran: 18 | tenue: oui | pourquoi: Techno remplit la page A, « Batal » la remet comme avant (écrans 11 puis 18, idem page B écrans 27-28), l'étoile ouvre le défi (écran 25)
hesitations:
  - ecran: 1 | cherchais: la carte « Tantangan » | regarde: coupée sous « ↓ 4 lagi », il faut faire défiler l'accueil
  - ecran: 9 | cherchais: le bouton « Paket » dont parle l'aide | regarde: c'est l'icône sans mot (notes sur une pile), deviné
  - ecran: 22 | cherchais: quel pad quand | regarde: les ronds de la frise ont la couleur des pads (rose Clap, bleu Klakson), compris sans légende
abandon: jamais
incidents-banc:
defauts:
  - geste: 10 | ecran.vu: 11 | cible: Ketuk: A2 · Bass, A5 · Sub drop | geste.type: touche
    attendu: après un Paket, le défi demande des pads « pukul » comme le dit son aide | obtenu: il garde A2/A5 devenus des « loop » ; les taper lance des boucles et le transport (écran 14-15)
    symptome: incompris | gravite: contourne-en-2-gestes | revu: oui: ecran 27 (« Ketuk: B5 · Lagu 4 birama » après Paket Trap) | banc?: non | promesse: P064
  - geste: 19 | ecran.vu: 20 | cible: Aplikasi memainkan ritme pendek di pad “pukul” halaman ini: dengarkan, lalu ulangi. | geste.type: touche
    attendu: l'aide du défi dit vrai | obtenu: le défi peut viser un pad « loop » (écrans 11 et 27), l'aide est fausse dans ce cas
    symptome: texte-faux | gravite: finition | revu: oui: ecran 27 | banc?: non | promesse: -
  - geste: 23 | ecran.vu: 24 | cible: Doublure | geste.type: touche
    attendu: nom du pad B4 en indonésien | obtenu: mot français « Doublure » sur une appli en indonésien
    symptome: texte-faux | gravite: finition | revu: oui: ecran 28 | banc?: non | promesse: -
  - geste: 16 | ecran.vu: 17 | cible: bouton @ 123,295 | geste.type: touche
    attendu: les pads restent à leur place pendant un défi | obtenu: la grille change de taille et de place selon l'état du panneau (pads à y 235, 240, 220, 267 aux écrans 3, 6, 17, 23) : le doigt tombe à côté
    symptome: incompris | gravite: finition | revu: oui: ecran 23 | banc?: non | promesse: -
  - geste: 29 | ecran.vu: 30 | cible: texte « 125 BPM » | geste.type: touche
    attendu: voir que le défi a son propre tempo | obtenu: l'en-tête dit 125 BPM, le défi joue à 120 sans l'écrire en clair (seul un rond jaune sans chiffre)
    symptome: incompris | gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 24 | vu: Doublure | attendu: Lapisan (ou Dobel)
