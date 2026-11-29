code testé : 40329fc8d7c6ddc78db8f6c20d21ae7312c3146e
joué par : sous-agent neuf
siege: c | profil: t02213-Vc | lang: id | device: phone360 | font: 130 | mode: simpel
mission: tuto-facile | buts: chap1, chap3, bravo
promesse: id=t02213-Vc-1 | texte: aucun cul-de-sac de « Bienvenue » à « Bravo » | ecran: 1-187 | tenue: oui | pourquoi: toujours un moyen d'avancer, même après erreurs (annuler, refaire)
promesse: id=t02213-Vc-2 | texte: l'élément montré par le tuto est visible, jamais caché par le panneau | ecran: 21, 119, 158 | tenue: non | pourquoi: grille hors écran au chap 2, « peta » coupée au chap 9, « + H · Akhir » sous le bord du panneau au chap 11
promesse: id=t02213-Vc-3 | texte: tout en indonésien, rien en français, rien de coupé | ecran: 17, 42, 56 | tenue: non | pourquoi: « Velocity » et « Clap » en anglais, étiquettes de pads coupées à 130 %, indice coupé sous « Bagian: A »
promesse: id=t02213-Vc-4 | texte: quand une étape rate, le tuto dit pourquoi et quoi faire | ecran: 23, 56, 142 | tenue: non | pourquoi: case fausse / mauvais ordre de sections : le panneau répète la consigne sans dire ce qui cloche
oeil-neuf: q1 trophée + « Bagus, lagumu sudah jadi! » en vert, clair / q6 le panneau couvre 2/3 de l'écran Bagikan, « Nama lagu » invisible / q9 oui, « Stop » ou « Tutup tutorial »
hesitations:
- 20 | la consigne du chap 2 | seul « Contoh dilewati… » visible, il faut ouvrir « Baca selanjutnya »
- 142-158 | pourquoi les sections s'ajoutent mal | boutons « + » qui glissent, « + H · Akhir » sous le panneau
abandon: aucun
incidents-banc: au départ j'ai fait ls/cat du dossier du siège et des consignes ; plafond d'images atteint vers le geste 19 ; export : taille et durée non représentatives (banc)
defauts:
- 20 | 20 | consigne de l'étape | lecture
  attendu: la consigne « Giliranmu » visible tout de suite | obtenu: cachée derrière « Baca selanjutnya », et une fois ouverte la grille sort de l'écran
  symptome: cache | gravite: moyen | revu: oui | banc?: non | promesse: t02213-Vc-2
- 23 | 23 | case 124,314 (mauvaise case) | touche
  attendu: le panneau dit « mauvaise case, retire-la » | obtenu: seulement une croix rouge « dicoret: hapus », le panneau ne dit rien
  symptome: echec-muet | gravite: moyen | revu: oui | banc?: non | promesse: t02213-Vc-4
- 51 | 56 | Pinggir drum, coup en trop | touche
  attendu: explication dans le panneau | obtenu: « 1 ketukan kelebihan di sini (dicoret) » seulement dans l'en-tête de grille, coupé sous « Bagian: A »
  symptome: texte-coupe | gravite: moyen | revu: oui (image 56) | banc?: non | promesse: t02213-Vc-4
- 42 | 42 | popup du pas | appui-long
  attendu: mot indonésien | obtenu: « Velocity » en anglais
  symptome: texte-faux | gravite: mineur | revu: oui | banc?: non | promesse: t02213-Vc-3
- 16 | 17 | étiquettes de pads, puces de pistes | lecture
  attendu: noms entiers à 130 % | obtenu: « Drum bas st… », « Gemuruh re… », « Kit: Studio » caché ; écran 90 « Suara… », « Bass Plaits » coupés au bord
  symptome: texte-coupe | gravite: mineur | revu: oui (image 17) | banc?: non | promesse: t02213-Vc-3
- 119 | 119 | « Lihat petanya » (carte des sections) | lecture
  attendu: voir les boîtes et la courbe d'énergie | obtenu: carte coupée, « Energi » à moitié visible, boîtes absentes
  symptome: cache | gravite: moyen | revu: oui (image 119) | banc?: non | promesse: t02213-Vc-2
- 137 | 142 | boutons « + C », « + D »… sous « Tambah » | touche
  attendu: les boutons restent en place, ou le tuto signale le mauvais ordre | obtenu: la liste grandit, les boutons glissent, mes touches ont ajouté « A · Groove » ; panneau muet
  symptome: cible-bouge | gravite: grave | revu: oui (image 142) | banc?: non | promesse: t02213-Vc-4
- 158 | 158 | « + H · Akhir » | touche
  attendu: bouton entièrement visible | obtenu: sous le bord du panneau, impossible de défiler plus, 1er toucher sans effet
  symptome: cache | gravite: moyen | revu: oui (image 159) | banc?: non | promesse: t02213-Vc-2
- 180 | 180 | champ « Nama lagu (dan proyek) » | lecture
  attendu: champ lisible | obtenu: écrasé sous le bouton « M4A · untuk berbagi »
  symptome: chevauchement | gravite: mineur | revu: oui (image 180) | banc?: non | promesse: t02213-Vc-2
mots-faux: « Clap » (titre chap 3, le pad dit « Tepuk tangan ») ; « Velocity » ; Intro/Drop/Break/Build-up (jargon, passe)
chapitres:
1 | Kecepatan dan warna lagu | compris | gestes: 4-16 | tempo au pavé, tonalité F Frigia entourée, sans souci
2 | Kick dan gemuruh | hésité | gestes: 17-34 | consigne cachée, case fausse sans explication
3 | Clap | compris | gestes: 35-43 | appui-long « Lembut » ok, mais « Velocity »
4 | Hi-hat | hésité | gestes: 44-62 | coup en trop expliqué seulement dans un en-tête coupé
5 | Bass | compris | gestes: 63-82 | notes en pointillés faciles, note du haut un peu coupée
6 | Stab (akor pendek) | compris | gestes: 83-93 | accords ok
7 | Riff | compris | gestes: 94-108 | 4 notes puis « Salin » ok
8 | Bagian pertamamu: Groove | compris | gestes: 109-111 | un bouton, rapide
9 | Memahami bagian | hésité | gestes: 112-120 | panneau couvre l'écran, carte coupée
10 | Bangun bagian-bagianmu | compris | gestes: 121-134 | 7 boutons de suite
11 | Susun bagian-bagianmu | hésité | gestes: 135-161 | boutons qui glissent, mauvaises sections, Akhir caché, réparé par Urungkan
12 | Transisi | compris | gestes: 162-170 | claps barrés retirés, cymbale ok
13 | Efek | compris | gestes: 171-173 | sauté l'écoute
14 | Mix: volume | compris | gestes: 174-178 | deux curseurs baissés
15 | Bagikan lagumu | compris | gestes: 179-186 | #180 onglet Bagikan + image 180, #181 bouton Bagikan + image 181, attends 30 → apps, WhatsApp → « Sudah siap » −14
bravo: oui | geste: 186 | ecran: 187
