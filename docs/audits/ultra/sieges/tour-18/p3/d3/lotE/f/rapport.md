code testé : b2c20444794373f77fa829801bfc34ccf0d971f5
joué par : sous-agent neuf
siege: f | profil: t183-Ef | lang: tr | device: phone | font: 100 | mode: simple
mission: padlive | buts: son, stop, prise
promesse: id=P006 | texte: Pad Live YENİ Çalmaya hazır padler, senin seslerin, canlı efektler. Hemen ses verir. | ecran: 2 | tenue: oui | pourquoi: la page se remplit seule d'un pack et le premier pad touché (A16) a joué au 1er toucher (#6), après l'attente de « Pad'ler hazırlanıyor… »
promesse: id=P064 | texte: pas lu à l'écran | ecran: - | tenue: pas vue | pourquoi: le bouton du pack (« Parti ») est hors de mon pouce, son menu ne s'est jamais ouvert ; l'étoile « Meydan okuma » n'a pas été essayée
perdu:
  - geste: #9 | ecran: 9 Pad Live | je voulais: choisir moi-même un pack | j'ai touché: bouton (notes sur une pile) « Parti » | attendu: la liste des packs | obtenu: rien, trop loin de mon pouce | gestes pour m'en sortir: 2 (« Diğer » ouvert puis fermé, sans pack dedans ; abandonné) | genre: introuvable
  - geste: #25 | ecran: 25 réglages du pad A15 | je voulais: mettre ma voix sur un pad | j'ai touché: « Sesi değiştir » | attendu: un choix « micro » | obtenu: une liste de sons tout prêts, pas de micro visible | gestes pour m'en sortir: 4 (deux glissés hors du pouce, bibliothèque, retour) | genre: introuvable
  - geste: #37 | ecran: 37 Pad Live, A14 vide | je voulais: enregistrer ma voix sur un pad vide | j'ai touché: le pad vide A14 (appui long) | attendu: « enregistrer » | obtenu: la même liste de sons, puis une bibliothèque de packs, pas de micro visible | gestes pour m'en sortir: 4 | genre: introuvable
  - geste: #62 | ecran: 62 Vokalim | je voulais: enregistrer au moins ma voix dans la chanson | j'ai touché: bouton ● « Kaydet » | attendu: le micro s'ouvre | obtenu: rien, trop loin de mon pouce, deux fois | gestes pour m'en sortir: 2, puis j'ai arrêté | genre: cul-de-sac
ecrans-vus:
  - Accueil : 1
  - Pad Live : 4
  - Pad Live, barre « Diğer » ouverte : 11
  - Réglages du pad A16 : 13
  - « Bir ses seç » (choix du son) : 16
  - Liste « Parti 22 ses » : 17
  - Réglages du pad A15 : 24
  - « Ses kütüphanesi » : 29
  - Aide de « Çaldığımı kaydet » : 33
  - Aide de « Diğer » : 44
  - « Büyük pad'ler » (grands pads) : 46
  - « Kaydın: 3 ölçü » (où poser la prise) : 56
  - « Vokalim » : 62
maladresses:
  - geste: #21 | appui long sur un pad plein (A12) en espérant ses réglages | pas aidé : le pad joue, rien n'indique la petite icône de réglages
  - geste: #46 | dans les grands pads, j'ai touché le pad vide A14 | pas aidé : ni son, ni message, ni choix de son
  - geste: #54 | j'ai touché un autre pad (A12) pendant l'enregistrement de ma prise | sans dégât : il a joué une fois et la prise a continué
fonctions:
  - fonction: LIV-051 | trouvee: seul | gestes: 1 | marche: oui | facile: 5 | faite: 4 | preuve: #20 | pourquoi: un toucher lance (#19, pad allumé), un second arrête (#20) ; mais les pads du haut sont hors du pouce hors de la vue « Büyük pad'ler »
  - fonction: LIV-052 | trouvee: seul | gestes: 4 | marche: oui | facile: 4 | faite: 3 | preuve: #18 | pourquoi: pad vide, liste, écoute, « Kullan » : clair, mais le pad se retrouve en boucle sans que l'appli le dise
  - fonction: LIV-053 | trouvee: non | gestes: 16 | marche: pas jugé | facile: 0 | faite: - | preuve: #37 | pourquoi: cherché sur pad plein, pad vide, choix du son, bibliothèque et deux aides : aucun micro vu ; la rangée de catégories n'a pas pu défiler (hors du pouce), il est peut-être plus loin
  - fonction: LIV-055 | trouvee: seul | gestes: 3 | marche: oui | facile: 4 | faite: 4 | preuve: #14 | pourquoi: « Temizle » en bas des réglages du pad, confirmation claire et annulation proposée ; il faut défiler pour le voir
  - fonction: LIV-057 | trouvee: seul | gestes: 1 | marche: en partie | facile: 5 | faite: 5 | preuve: #49 | pourquoi: « Hepsini durdur » coupe tout d'un coup ; je n'ai joué que l'arrêt, pas le ▶ du haut (« en partie » = non essayé, pas une panne)
  - fonction: LIV-073 | trouvee: non | gestes: 1 | marche: pas jugé | facile: 0 | faite: - | preuve: #9 | pourquoi: bouton vu mais hors du pouce, un seul essai ; un pack s'est chargé tout seul à l'ouverture, je n'en ai pas choisi
creation: en partie | ce que j'ai fait: une page de pads prête avec le pack chargé tout seul, deux sons choisis par moi (« Düdük » et « Uzun korna ») et ma prise de 3 mesures sur le pad A14 (« Kaydım 1 », pas réécoutée) ; il manque ma voix
note-navigation: 3 | meilleur ecran: « Büyük pad'ler », grands pads, parfait pour un enfant | pire ecran: « Bir ses seç », pas de micro visible et des catégories hors du pouce | phrase: Les bruits viennent tout de suite, mais ma voix, je n'ai jamais trouvé où la mettre.
abandon: ecran 64 | parce que le micro est introuvable sur un pad et son bouton « Kaydet » dans la chanson est hors de mon pouce ; le reste de la boîte à bruits marche
incidents-banc:
  - geste: #4 | attente: 3 | vu: « Pad'ler hazırlanıyor… » encore affiché ; pads prêts après 10 s de plus (#5) ; durée non jugée (temps du banc)
  - geste: #54 à #57 | attente: 0 | vu: écart du testeur, pas du banc : deux fois deux gestes envoyés d'affilée (#54-#55, #56-#57) sans lire l'écran entre les deux, contre la consigne ; le toucher de A12 est donc entré dans la prise
  - geste: avant #1 | attente: 0 | vu: écart du testeur : un `ls -R` du dossier d3 (noms de fichiers d'autres sièges vus, aucun contenu), `git status --short` et `git branch --show-current` lancés avant de jouer ; ensuite seulement human-act.py, mes captures et ce rapport
  - geste: fin | attente: 0 | vu: verdict du banc « mission padlive : partielle (premier son en 4 gestes (visé : 1)) » ; de mon côté les trois buts sont atteints : son #6, stop #49, prise #51 à #56 ; deux de mes gestes avant le son étaient des attentes
defauts:
  - geste: #37 | ecran.vu: 38 | cible: texte « Bir ses seç » | geste.type: appui-long
    attendu: pouvoir enregistrer ma voix au micro sur ce pad vide | obtenu: seulement des sons tout prêts ; aucun micro vu, et les deux aides lues n'en parlent pas
    symptome: sans-aide
    gravite: mission-impossible | revu: oui: ecran 38 | banc?: non | promesse: -
  - geste: #62 | ecran.vu: 62 | cible: bouton ● «  Kaydet » | geste.type: touche
    attendu: démarrer l'enregistrement de ma voix d'une main | obtenu: bouton collé à gauche, hors du pouce droit, refusé deux fois (image 64)
    symptome: hors-pouce
    gravite: mission-impossible | revu: oui: ecran 64 | banc?: non | promesse: -
  - geste: #9 | ecran.vu: 9 | cible: bouton (notes sur une pile) « Parti » | geste.type: touche
    attendu: ouvrir le choix du pack | obtenu: bouton tout en haut, hors du pouce, et absent de « Diğer »
    symptome: hors-pouce
    gravite: mission-impossible | revu: non | banc?: non | promesse: P064
  - geste: #7 | ecran.vu: 7 | cible: texte « Kick döngüsü » | geste.type: touche
    attendu: jouer le premier pad | obtenu: rien, pad en haut à gauche hors du pouce ; la vue « Büyük pad'ler », rangée dans « Diğer », aide mais rien ne la propose
    symptome: hors-pouce
    gravite: contourne-en-2-gestes | revu: oui: ecran 9 | banc?: non | promesse: -
  - geste: #26 | ecran.vu: 26 | cible: « Trampetler » [coupé] | geste.type: glisse
    attendu: faire défiler les catégories de sons | obtenu: rangée hors du pouce, refusée deux fois ; la suite reste invisible
    symptome: hors-pouce
    gravite: finition | revu: oui: ecran 28 | banc?: non | promesse: -
  - geste: #31 | ecran.vu: 32 | cible: texte « döngü » | geste.type: touche
    attendu: un bruit posé sur un pad joue une fois, comme avant (« vuruş ») | obtenu: le pad A15 passe en boucle (« döngü ») sans le dire ; pareil sur A16 après l'avoir vidé (#18)
    symptome: incompris
    gravite: finition | revu: oui: ecran 32 | banc?: non | promesse: -
  - geste: #46 | ecran.vu: 47 | cible: pad vide A14 dans « Büyük pad'ler » | geste.type: touche
    attendu: choisir un son, comme dans la vue normale, ou un mot qui explique | obtenu: rien et aucun message
    symptome: rien
    gravite: finition | revu: non | banc?: non | promesse: -
mots-faux:
  - ecran: 15 | vu: « İptal » (sur le bandeau « Pad A16 temizlendi ») | attendu: « Geri al », le mot déjà employé dans « Diğer » pour défaire
