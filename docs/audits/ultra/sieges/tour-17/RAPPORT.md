# Tour 17 : 12 profils de testeurs IA en action libre (navigation)

Code testé : commit `3cae7f63c` (v37.7), figé pour les 13 sièges. Les commits d'après ne touchent que `docs/` (diff hors `docs/` vide, vérifié au rangement du dernier lot).
Rôle : banc et rédaction. Ni tri ni correction ici : les gravités sont celles des sièges, à confirmer au tri.
Gravités : `bloquant` / `grave` (mission impossible), `contourne-N` (contourné en N gestes de plus), `finition`. `banc?` = le siège soupçonne le banc, à vérifier au tri.
Preuves : « Ga #71 » = lot G, siège a, geste 71 ; « éc. 131 » = écran 131 du siège ; « revu 103 » = refait par le même siège, même résultat.
Compte « n sur 12 » : 13 sièges joués pour 12 profils. I a a été fermé par le banc à 53 gestes, il est **partiel** ; il a été rejoué une fois en J d (même profil). I a et J d comptent pour un seul.

**Pas testé : tourner l'écran et quitter l'appli puis y revenir.** Le banc ne sait faire ni l'un ni l'autre, donc aucun siège ne dit rien là-dessus.

## En bref

- **Personne ne perd sa chanson de vue, mais le bouton ← ne tient pas sa promesse.** 12 profils sur 12 ont retrouvé leur morceau après être partis ailleurs ; 10 sur 12 ont été envoyés à l'accueil alors qu'ils voulaient l'écran d'avant.
- **Le plus coûteux : du travail part sans un mot.** Un retour ou un doigt à côté de « Ta prise » jette la prise (3 profils). Quitter le Live en enregistrant remplace la chanson (2 profils).
- Note de navigation : **3 sur 5 pour les 13 sièges**, en Simple comme en Pro. Une note aussi uniforme départage mal : les promesses et le carnet disent davantage.
- 0 plantage, 0 siège bloqué pour de bon. Son, trace et partage atteints par les 12 profils.
- 3 endroits que personne n'a ouverts : Clavier MIDI, panneau Instrument du synthé, « Avancé : master pro ».

## 1. Navigation

### Les 5 promesses

| Promesse | Simple (6 profils) | Pro (6 profils) | Total sur 12 | Oui |
|---|---|---|---|---|
| Je sais toujours où je suis | 1 | 0 | 1 | Gc |
| ← me ramène d'où je viens | 0 (Hb : pas vue) | 1 | 1 | Hc |
| Je retrouve mon morceau après être parti ailleurs | 6 | 6 | 12 | tous |
| Chaque bouton a fait ce que son nom disait | 0 | 0 | 0 | aucun |
| Rien n'est perdu sans qu'on me prévienne | 1 (Gc, avec réserve) | 1 (Ic) | 2 | Gc, Ic |

Simple : Ga, Gc, Hb, Ia/Jd, Ja, Jc. Pro : Gb, Ha, Hc, Ib, Ic, Jb. Pour Ia/Jd c'est la réponse de Jd, le siège complet ; Ia avait dit oui à « ← » sur 53 gestes, Jd dit non sur 132.
Une promesse demande « toujours » : un seul contre-exemple suffit pour un non. Elle dit qu'un défaut existe, pas qu'il est fréquent.

### Notes, meilleur et pire écran

| Siège | Mode | Note | Meilleur écran | Pire écran |
|---|---|---|---|---|
| Ga | Simple | 3 | Vidéo pour les réseaux (éc. 131) | Fiche Tonalité du tuto (62) |
| Gc | Simple | 3 | Accueil avec « Retomar el tutorial » | Mi canción avec la Guía (125 à 127) |
| Hb | Simple | 3 | Mes projets (26) | Briques (118) |
| Ia (partiel) | Simple | 3 | Pad Live (9) | Feuille « Sua gravação » (23) |
| Jd | Simple | 3 | Meus projetos | Blocos |
| Ja | Simple | 3 | Plus (91) | Live (99) |
| Jc | Simple | 3 | Les mots de la musique (109) | Ma bibliothèque (98) |
| Gb | Pro | 3 | Pad Live, Challenge (115) | Effets de l'Acid 303 après un retour (52) |
| Ha | Pro | 3 | Pad Live, Challenge (128 à 131) | BASSLINE de l'Acid 303 (27) |
| Hc | Pro | 3 | Partager | Sons, Synthé |
| Ib | Pro | 3 | Ligne du temps | Remix (carte chanson très longue) |
| Ic | Pro | 3 | Versions du morceau (66) | Mes projets ouverts depuis Plus (27) |
| Jb | Pro | 3 | Mes projets | Notes |

Mes projets, le Défi du Pad Live et le partage plaisent. Le Live en briques (Hb, Ja, Jd) et l'Acid 303 (Gb, Ha) reviennent parmi les pires.

### Le carnet « perdu »

132 notes au total : 40 retours surprenants, 36 boutons ambigus, 25 « perdu », 14 introuvables, 9 « trop de pas », 8 culs-de-sac.

### Les problèmes, un par ligne

**Graves**

| # | Problème | Sièges (sur 12) | Écran | Gestes perdus | Preuve | Gravité | Acceptation |
|---|---|---|---|---|---|---|---|
| N1 | Un retour, ou un doigt à côté de « Ta prise », jette la prise sans un mot, Annuler éteint. Gc, qui a touché ← derrière la fenêtre, ne l'a pas perdue. | 3 (Gb, Hb, Ia) | Pad Live, « Ta prise » | 4 à 5, ou jamais retrouvée | Gb #119 revu 126 ; Hb #116 revu 125 ; Ia #23 revu 31 | grave (Ia), contourne-4 (Gb), contourne-5 (Hb) | « Quand je ferme « Ta prise » par le retour ou en touchant à côté, ma prise est gardée ou l'appli me demande avant de la jeter. » |
| N2 | Arrêter la partie efface ce qui vient d'être joué. | 1 (Hc) | Clavier, ■ « cette partie » | jamais retrouvé | Hc #138, revu | grave | « Quand j'arrête la lecture, ce que je viens de jouer est encore là. » |
| N3 | « Recommencer le tuto » reprend au chapitre 2, pas 4, au lieu du début. | 1 (Gc) | Partager, tuto sous le studio | 7, jamais réussi | Gc #77 revu 81, 83 | grave | « Quand je touche « Recommencer le tuto », je suis au chapitre 1 avec une chanson vide. » |
| N4 | Accent, glissé et silence de la 303 introuvables. Non rejoué. | 1 (Ha) | Acid 303, BASSLINE | 5, jamais trouvé | Ha #26 | grave | « En touchant une case de la 303, je vois comment mettre un accent, un glissé ou un silence. » |
| N5 | Défi 1 impossible au pouce : la cible est hors de portée d'une seule main. | 1 (Hb) | Pad Live, Défi 1 | jamais réussi | Hb #132 | grave | « Je réussis le défi 1 en tenant le téléphone d'une seule main. » |

**Contournés, puis finitions, par nombre de sièges**

| # | Problème | Sièges (sur 12) | Écran | Gestes perdus | Preuve | Gravité | Acceptation |
|---|---|---|---|---|---|---|---|
| N6 | ← ou le retour du téléphone mène à l'accueil au lieu de l'écran d'avant. | **10** (Ga, Gb, Gc, Ha, Hb, Ic, Ja, Jb, Jc, Jd) | Live et Pad Live, Mix, Mon morceau, Sons, Rythme, Générer, Structure, Plus › Mes projets | 1 à 4 par fois | Ga #71 #101 ; Gb #85 revu 103, #107 ; Gc #40 ; Ha #53 #24 ; Hb #105 ; Ic #27 revu 130, #99 revu 137, #117 ; Ja #38 revu 48 ; Jb #53 #96 #126 ; Jc #75 revu 123 ; Jd #81 et éc. 103, #129 | contourne-1 à 4 | « Quand j'ouvre un écran depuis un autre, ← me rend cet autre écran, pas l'accueil. » |
| N7 | Le retour saute une étape ou rend un autre écran que celui d'où l'on vient. | 8 (Ha, Ib, Ic, Ja, Jb, Jc, Jd, Gc) | Remix et Ma voix ouverts par Plus, panneau du Mix, effets du Live, Mes fichiers, Favoris, choix d'un son | 1 à 2 | Ja #96 #126 ; Ic #22 #52 #57 #122 ; Ha #12 ; Ib #82 ; Jd #20 ; Jc #29 ; Jb #40 et Gc éc. 93 (la page revient tout en haut) | contourne-1 à 2 | « ← referme seulement ce que je viens d'ouvrir et me rend la page à la même hauteur. » |
| N8 | Un bouton bouge ou est remplacé juste au moment où le doigt arrive. | 8 (Ga, Gb, Ha, Hb, Hc, Ic, Jc, Jd) | Pad Live, clavier, Mix, en-tête | 1 à 2 | Ga #74 revu 116 ; Gb #84 ; Ha #86 (↷ prend la place d'« Einfach ») ; Hb #60 ; Hc #8 revu 66 ; Ic #103 et Ia #6 (pad touché pendant le chargement) ; Jc #57 #90 ; Jd #58 (« Cancelar » devient « Compartilhar ») | contourne-1 à 2 | « Un bouton que je vise ne change ni de place ni de nom sous mon doigt. » |
| N9 | L'en-tête et la page nomment deux parties différentes ; en écoute seule, l'en-tête passe à « Fin » (Ja). | 6 (Gb, Ha, Hc, Ic, Ja, Jb) | Studio, en-tête et Structure | 0 à 2 | Gb éc. 105 ; Ha #121 ; Hc #128 revu 131 ; Ic #67, éc. 141 ; Ja #70 revu 69 ; Jb #64 revu 123 | contourne-2 (Jb), finition ailleurs | « La partie nommée en haut est toujours celle que je vois et que j'entends. » |
| N10 | Un bouton, une consigne ou une grille est caché sous le bas de l'écran, sans rien pour le dire. | 6 (Ga, Gb, Gc, Ib, Jb, Jd) | Notes, éditeur de case 303, Défi, Remix, carte Pad Live | 1 à 5 | Ga #87 revu 89 ; Gb #5 revu 7, #83 ; Gc #94 #136 ; Ib #113 revu 133 ; Jb #100 (une ligne et demie de grille) ; Ia #2 revu 4 et Jd 2-3, Jd #57 revu 130 | contourne-1 à 5 | « Ce que je viens d'ouvrir est visible en entier, ou l'écran y descend tout seul. » |
| N11 | Une action efface sans prévenir ni dire comment annuler. | 6 (Ga, Gb, Ha, Jb, Jc, Jd) | Ligne du temps, Notes, courbes, packs, Favoris, export | 1 à 2 | Gb #55 revu 78 (une touche retire la batterie) ; Jb #103 (26 notes vidées), #87, #64 ; Ha #35 #20 #83 ; Jc #25 #95 ; Ga #23 ; Jd #31 revu 28 (Annuler caché dans « Mais ») ; nom tapé perdu : Jb #82, Gb #19 | contourne-1 à 2 | « Chaque action qui efface le dit et montre « Annuler » au même endroit. » |
| N12 | Un bouton grisé ou sans effet ne dit pas pourquoi. | 6 (Ha, Ib, Ic, Ja, Jb, Jc) | Partager, Ligne du temps, Séparation, Live | 1 à 6 | Jc #119 ; Jb #55 #39 (latence : `banc?`) ; Ib #94 #71, #7 revu 9 ; Ha #72 ; Ic éc. 98 ; Ja #82 #8 | contourne-1 à 6 | « Quand je touche un bouton éteint, une phrase me dit ce qui manque. » |
| N13 | « Mon premier rythme » apparaît à la corbeille sans annonce. | 5 (Ga, Gc, Hb, Jc, Jd) | Mes projets, Corbeille | 0 à 2 | Ga #65 ; Gc éc. 86 ; Hb #25 ; Jc #72 ; Jd #120 | contourne-1 à 2, finition (Jd) | « Rien n'arrive dans ma corbeille sans que je l'y aie mis ou qu'on me le dise. » |
| N14 | Deux enregistrements différents portent presque le même nom (REC et « Garder ce que je joue »). | 4 (Ga, Gb, Hb, Jd) | Pad Live, Plus | 0 à 7 | Ga #26 ; Gb #11 ; Hb #110 ; Jd #34 | contourne-7 au plus (carnets, pas de gravité donnée) | « Je sais, avant de toucher, ce que chaque bouton rouge enregistre et où je le retrouve. » |
| N15 | Le retour coupe la musique ou l'enregistrement en passant (cas particulier de N6). | 3 (Ha, Ja, Jb) | Acid 303 ; Partager › autres fichiers ; Structure en enregistrement | 1 à 2 | Ha #24 ; Ja #38 ; Jb #96 | contourne-1 à 2 | « Un retour ne coupe ni ma musique ni mon enregistrement sans me le dire. » |
| N16 | Un message se pose sur les boutons et mange le toucher. | 3 (Ga, Hc, Ib) | Live, choix d'un son, Pad Live | 1 à 4 | Ib #57 revu 60 ; Hc #62 revu, #13, #58, #102 ; Ga #33 | contourne-1 à 4 | « Un message ne recouvre jamais un bouton dont j'ai besoin. » |
| N17 | Le retour ne fait rien de visible, il en faut deux à quatre. | 3 (Gb, Hc, Jb) | Notes, effets du synthé | 1 à 4 | Gb #48 revu 62 ; Hc #44 ; Jb #105 | contourne-1 à 4 | « Un retour change toujours quelque chose que je vois. » |
| N18 | « Continuer » rouvre le Live ou le Pad Live au lieu de la chanson. | 3 (Hb, Ic, Jb) | Accueil | 1 à 3 | Hb éc. 129 ; Ic éc. 114 ; Jb #132 | contourne-1 à 3 | « « Continuer » me rend le morceau sur lequel je travaillais, et son nom est écrit dessus. » |
| N19 | « ↓ 4 autres » descend d'un petit cran et disparaît alors qu'il reste des choix cachés. Déjà vu au tour 16. | 3 (Ga, Jb, Jd) | Accueil, première fois | 1 à 3 | Ga #1 revu 43 ; Jb #1 ; Jd #2 | contourne-1 à 3 | « Après « ↓ 4 autres », je vois les quatre autres. » |
| N20 | Le Guide recule ou accepte une étape non faite. | 3 (Ga, Gb, Hb) | Guide | 0 à 3 | Ga éc. 118 ; Gb éc. 83 ; Hb #100 #88, #84 (« Alléger » : « Rien à changer ») | contourne-1 à 3 | « Une étape cochée le reste, et ne se coche que si je l'ai faite. » |
| N21 | Quitter ou arrêter le Live en enregistrant remplace la chanson sans le dire. | 2 (Hc, Ja) | Live, « Finir la prise ? » | 1 à 4 | Hc #96 (l'ancienne est dans les versions) ; Ja #104 (64 mesures deviennent 2 parties ; ↶ rend tout ; l'autre arrêt, éc. 115, l'annonce) | contourne-1 à 4 | « Avant de remplacer ma chanson, l'appli me le dit et me propose de garder les deux. » |
| N22 | Fermer un défi ferme tout le Pad Live. | 2 (Ic, Jd) | Pad Live, Défi | 1 | Ic #113 ; Jd #61 revu 131 | contourne-1 | « Le retour ferme le défi et me laisse sur mes pads. » |
| N23 | « Enregistrer ma voix » ouvre un autre morceau que le sien. Non reproduit par Gb en 2 essais. | 2 (Ga, Gb) | Accueil, Ma voix | 0 à 2 | Ga #105 ; Gb #137 | contourne-2 | « Ma voix s'enregistre dans le morceau que je viens de quitter, ou l'appli me demande lequel. » |
| N24 | Visiter la page voix laisse une piste « Audio 1 » vide. | 2 (Ic, Jd) | Ma voix | 0 à 1 | Ic #121 ; Jd #114 | contourne-1 (Ic), finition (Jd) | « Regarder une page n'ajoute rien à mon morceau. » |
| N25 | « ↓ La suite » du Guide fait défiler la liste derrière, pas le Guide. | 2 (Gc, Jc) | Mon morceau avec le Guide | 1 à 2 | Gc #125 revu 127 ; Jc #17 | contourne-1 à 2 | « « La suite » me montre la suite du Guide. » |
| N26 | L'écran des briques n'a ni titre ni nom, et « Pads » n'est pas « Pad Live ». | 2 (Hb, Ia/Jd) | Live en Simple | 1 à 3 | Hb #117 ; Jd #64 ; Ia #42, #19 (« Parado » alors que ça enregistre) | contourne-1 | « Sur chaque écran, un titre me dit où je suis, avec le même nom que le bouton qui y mène. » |
| N27 | La fiche Son se ferme à chaque choix : comparer deux sons oblige à tout rouvrir. | 2 (Gb, Jc) | Choix d'un son | 1 par son | Gb #47 ; Jc #19 revu 131 | contourne-1 | « J'essaie plusieurs sons à la suite sans rouvrir la fiche. » |
| N28 | « Mes projets » est hors du pouce dans Plus ; les curseurs du Mix aussi. | 1 (Hb) | Plus, Mix | 12 | Hb #13 revu 15, #95 | contourne-12 | « D'une seule main, j'atteins « Mes projets » en deux gestes. » |
| N29 | Réglages difficiles à trouver : 7 gestes, et les réglages audio sont dans Plus, pas dans Réglages. | 1 (Jb) | Plus, Réglages | 7 | Jb #1 | contourne-7 | « Tous les réglages, audio compris, sont derrière un seul bouton Réglages. » |
| N30 | Réglages fins du son du synthé difficiles à trouver ; onglet Synthé caché à l'arrivée. | 1 (Hc) | Sons, Synthé | 2 à 9 | Hc #23 #5 | contourne-9 | « Depuis le clavier, un bouton visible ouvre les réglages du son. » |
| N31 | « Aller au morceau » arrive sur une page où la voix manque. | 1 (Ib) | Remix vers Structure | 6 | Ib #94 | contourne-6 | « « Aller au morceau » me montre tout ce que je viens d'y mettre. » |
| N32 | « Ma bibliothèque » ouvre la bibliothèque générale, sans mes sons gardés. | 1 (Jc) | Plus | 3 | Jc #97 revu 104 | contourne-3 | « « Ma bibliothèque » montre d'abord les sons que j'ai gardés. » |
| N33 | Tonalité du tuto : le choix ne se garde pas, l'étape ne se valide pas. | 1 (Ga) | Tuto, fiche Tonalité | 3 à 5 | Ga #60 à #62 | contourne-3 | « La gamme que je choisis est prise en compte et l'étape se valide. » |
| N34 | « Montre-moi » et « Je le fais » n'aident pas à finir l'étape. | 1 (Gc) | Tuto | 3 | Gc #18 #149 | contourne-3 | « « Montre-moi » me montre le geste au bon endroit. » |
| N35 | Trap tout au fond d'une longue liste de styles sans recherche. Déjà vu au tour 16. | 1 (Ga) | J'apprends, choix du style | 3 | Ga #46 | contourne-3 | « Je trouve mon style en un geste. » |
| N36 | « Voir vos sons » ouvre les effets de pad en Pro ; le double toucher n'est dit nulle part. | 1 (Ha) | Sons, Ligne du temps | 1 à 2 | Ha #5 #51 | contourne-1 | « Le bouton ouvre ce qu'il annonce, et un geste caché est écrit à l'écran. » |
| N37 | Les étiquettes du « ? » sont décalées ou se chevauchent, et restent après le retour (Ic). | 4 (Ha, Ic, Ja, Jc) | Étiquettes du « ? » | 0 à 3 | Ha #102 revu 107 ; Ic #131 #132 ; Ja #57 ; Jc #114 revu 118 | finition | « Chaque étiquette touche le bouton qu'elle nomme, et le retour les enlève. » |
| N38 | Les deux ■ (« cette partie », « le morceau ») se confondent. | 2 (Gb, Ha) | En-tête | 0 | Gb #31 ; Ha #2 | finition (carnets, pas de gravité donnée) | « Je sais quel ■ arrête quoi. » |

## 2. Écrans vus, siège par siège

Relevé dans les routes des journaux et les `ecrans-vus` des rapports ; liste de référence : `docs/audits/ultra/carte-ecrans.tsv`, complétée des fenêtres citées par les sièges. « x » = ouvert au moins une fois ; « · » = pas vu.

| Écran | G a | G b | G c | H a | H b | H c | I a | I b | I c | J a | J b | J c | J d | sur 12 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Accueil (première fois ou « Que veux-tu faire ? ») | x | x | x | x | x | x | x | x | x | x | x | x | x | 12 |
| Mes projets | x | x | x | x | x | x | · | x | x | x | x | x | x | 12 |
| Corbeille | x | · | x | · | x | · | · | · | · | x | · | x | x | 6 |
| Nouveau morceau | · | x | x | x | · | x | · | · | x | · | x | · | x | 7 |
| Fais-moi un morceau (pas à pas) | · | · | x | · | · | · | · | · | x | x | · | x | · | 4 |
| Simple ou Pro ? et « Mode de ce morceau » | x | x | x | x | x | x | · | x | x | x | x | x | x | 12 |
| J'apprends (choix du style ou leçon) | x | · | x | · | · | · | · | · | · | x | · | · | · | 3 |
| Guide ouvert | x | x | x | x | x | · | · | · | · | · | x | · | · | 6 |
| Morceau (Structure, Mon morceau) | x | x | x | x | x | x | · | x | x | x | x | x | x | 12 |
| Ligne du temps (onglet ou plein écran) | · | x | · | x | · | x | · | x | x | x | x | x | · | 8 |
| Accords du morceau | · | · | · | · | · | · | · | · | · | · | · | x | x | 2 |
| Versions du morceau | · | · | · | · | · | x | · | · | x | x | · | · | · | 3 |
| Rythme, batterie | x | x | x | x | x | x | · | x | x | x | x | x | x | 12 |
| Kit de batterie | · | · | · | · | · | · | · | · | x | · | · | · | x | 2 |
| Clavier, synthé | x | x | x | x | x | x | · | · | x | x | x | x | x | 11 |
| Notes (piano roll) | x | x | · | x | · | x | · | · | · | x | x | · | · | 6 |
| Acid 303 | · | x | · | x | · | · | · | · | · | · | x | · | x | 4 |
| Ma voix, pistes audio | x | x | · | x | · | · | · | x | x | x | · | · | x | 7 |
| Accordeur | · | · | · | · | · | · | · | x | · | · | x | · | · | 2 |
| Générer | · | x | · | · | · | · | · | x | · | · | x | · | · | 3 |
| Choix d'un son | x | x | x | · | x | x | x | x | x | x | x | x | x | 11 |
| Bibliothèque de sons | · | · | · | · | · | · | · | x | x | · | · | x | x | 4 |
| Pad Live | x | x | x | x | x | · | x | · | x | · | x | · | x | 8 |
| Pad Live, Défi | x | x | x | x | x | · | · | · | x | · | · | · | x | 7 |
| Pad Live, mode Fête | x | · | · | · | · | · | · | · | · | · | · | · | x | 2 |
| Live (blocs, briques) | x | x | · | x | x | x | x | x | x | x | x | x | x | 11 |
| Live, pads en plein écran | · | x | · | · | · | · | x | · | · | · | · | · | · | 2 |
| Mix en Simple | x | · | x | x | x | · | · | · | · | x | · | x | x | 7 |
| Mix en Pro | x | x | · | x | · | x | · | x | x | x | x | · | · | 8 |
| Courbes, « Ce qui bouge » | · | x | · | x | · | · | · | · | x | · | · | · | · | 3 |
| Remix (accueil) | · | x | x | · | · | x | · | x | x | x | x | x | · | 8 |
| Remix, chanson chargée et tableau des pistes | · | · | · | · | · | · | · | x | · | · | · | · | · | 1 |
| Remix, découpe | · | · | · | · | · | · | · | x | · | · | · | · | · | 1 |
| Partager, export | x | x | x | x | x | x | · | x | x | x | x | x | x | 12 |
| Vidéo de partage | x | · | · | · | · | · | · | · | · | x | · | · | · | 2 |
| Mes fichiers | x | x | x | x | x | x | · | x | x | x | x | x | · | 11 |
| Plus | · | x | x | x | x | x | · | x | x | x | x | x | x | 11 |
| Réglages | · | · | · | x | x | · | · | · | x | x | x | · | · | 5 |
| Aide | · | · | · | x | · | · | · | x | x | x | x | x | · | 6 |
| Étiquettes du « ? » | · | · | · | x | · | · | · | · | x | x | x | x | · | 5 |
| Les mots de la musique | · | · | · | x | · | x | · | x | x | · | x | x | · | 6 |
| Latence | · | · | · | · | · | · | · | · | · | · | x | · | · | 1 |
| Test de son (studio) | · | · | · | · | · | · | · | · | · | · | x | · | · | 1 |
| Jeu en arrière-plan | · | · | · | · | · | · | · | · | · | · | x | · | · | 1 |
| Recette | · | · | · | · | · | · | · | · | x | · | · | · | · | 1 |
| Clavier MIDI (dans Plus, en Pro) | · | · | · | · | · | · | · | · | · | · | · | · | · | 0 |
| Panneau Instrument du synthé | · | · | · | · | · | · | · | · | · | · | · | · | · | 0 |
| « Avancé : master pro » (replié, bas du Mix Pro) | · | · | · | · | · | · | · | · | · | · | · | · | · | 0 |

**Que personne n'a ouverts** : le Clavier MIDI (une entrée de Plus, en Pro), le panneau Instrument du synthé, et « Avancé : master pro » (replié au bas du Mix Pro ; son titre n'apparaît dans aucun texte d'écran des sièges Pro).
**Vus par un seul profil** : la chanson chargée dans Remix et sa découpe (Ib, dont c'était la zone), la latence, le test de son et le jeu en arrière-plan (Jb, qui cherchait les réglages), la recette (Ic).
**Rares en Simple comme en Pro** : Accords du morceau (2), Kit de batterie (2), mode Fête (2), Vidéo (2, dont le « meilleur écran » de Ga), J'apprends (3).
Limite de lecture : un siège a 150 gestes et une zone de départ imposée. « Pas vu » veut dire « pas croisé en 150 gestes », pas « impossible à trouver ».

## 3. Autres défauts

### Comportements

- Nom du pack coupé dans le Pad Live, 5 sur 12 : Ga éc. 11, Gc #108, Hb #108, Ia #5 et Jd #6, Ic #101. Acceptation : « Je lis le nom du pack en entier. »
- Morceaux au nom surprenant : « Mon projet 1 » s'appelle « Trap » (Jd #109, Gb éc. 87) ; trois cartes « ليل بيروت » presque identiques (Ja #134).
- Pastille ou pad « vide » qui ne l'est pas : Ia #24, Gb éc. 125 (« pad vide B1 »).
- « Changer le son » sur un pad vide : Ga, Jd.
- « Redo » efface et réenregistre au lieu de refaire (Gb #40) ; やり直す, même doute (Hc).
- Voix arrêtée sans message (Ja #122) ; « garder » puis « rien à garder » (Hc #46).
- Supprimer le morceau ouvert surprend (Hb #41) ; morceau de 7 mesures qui passe à 11 (Hb #64) ; deux pianos cochés à la fois (Hb #54).
- Le kit « Studio » montre 16 pads (Ic #69 revu 74) ; batterie rangée dans « Voce » (Ib #25) ; blocs « Square lead » vides (Gb #54).
- « Acid 303 » au Mix mais absente de Mes pistes (Jc #86 revu 102). Déjà vu au tour 16.
- « Ouvir uma demo » sans démo (Jd #133) ; pads minuscules (Jd #53) ; message de tempo avant le choix de l'emplacement (Ia #36).
- « Usa » arrête la musique (Ib #68, `banc?`) ; « Escuchar » part de l'intro (Gc #122).
- Mes fichiers sans écoute (Ja #19) ; copie déjà à la corbeille (Jb).
- Autres points de Remix, à lire dans le rapport du siège : Ib #89 #98 #101 #104 #112.

### Textes faux ou obscurs

- **Français resté dans les autres langues**, 6 sur 12 (Gb, Gc, Ha, Ia, Ja, Jb) : Doublure, Texture, Boucle, Sélection, Ré/Ré#.
- Aide fausse : « partage en haut à droite de tous les écrans » (Jb #21) ; « quatre onglets » en Simple alors qu'il y en a cinq (Jb #19) ; « Was spielt » faux (Ha #10).
- Exemples de recherche sans résultat : « siren » (Gb #24), « 스네어 » (Jb #114).
- Noms qui se contredisent : « Basse » ouvre « Son de : Synthé » (Jc #21 revu 29) ; Timeline et Zeitleiste (Ha) ; chimbal et Hi-hat (Jd) ; « Bumm bumm » fait taper Clap (Ha) ; Lead et Mélodie chiptune, Couplet et Refrain (Jc) ; « Su un pad » et « Nel Live » (Ib).
- Messages bancals : « C'est fait : C'est fait. », « Tous les faders sont à 0 dB », « 2 pistes », message d'enregistrement contradictoire (Hb, #112 revu 121) ; « Deshecho: las notas » (Gc #133 revu 136) ; « Teil A: Kopie von Teil B » (Ha #48 revu 114).
- Fautes et restes de chantier : « Morcea/u écrit », « 1 sons », « Écrite depuis la page Live », « pas M », noms K à P en double, « Banc fiable : les 10 essais restants » (Ic) ; « Añádelos », « las casillas 16 », « BOMBO (BOMBO) », cases sans numéro (Gc, #51) ; « Taglia quello che voglio » (Ib).
- Jargon : LUFS et dBTP (Hc ; −14 LUFS en Simple chez Ga, déjà vu au tour 16), カットオフ absent du lexique, レイヤー（1/4 音） (Hc), vi–IV–I–V, F Crash G Fill (Jc).
- Droite à gauche (Ja) : nom de fichier et chiffres mélangés (#17 revu 140), « › » posé sur Doublure (#99 revu 115), فا#/صول♭, النهاية ambigu, « Movies », « video », BPM et السرعة, Techno صناعي.
- Coréen (Jb) : Volume, fils d'Ariane, « 곡 공유 (.zip) », Lo-fi hip-hop deux fois.
- Onglet « Mon morceau » rogné (Hb).

### `banc?` : à trancher au tri, pas comptés comme défauts

- Volume annoncé différent du fichier : Gb −13,1 et −8,9 ; Hc −12,9 et −8,3 ; Ib −13,9 et −25,2. Trois sièges Pro, donc à regarder en premier, par un test sans banc.
- Micro « refusé » après un accord (Ga #111) ; accordeur sans micro réel (Ib éc. 139).
- Latence sans effet (Jb #39).

## 4. Banc

- **Aucun plantage.** Selftest vert avant chacun des 4 lots ; `incidents-lot.tsv` vide aux 4 lots.
- **Un seul gel, et c'est le banc** : Ja #55, 1 518 ms (`lotJ/a/journal.txt:312`). La pile montre `HumanTester.picker` qui appelle `ProjectCatalog.exportZip` sur le fil d'interface pour fabriquer le .zip proposé au testeur. Le code du banc est l'appelant : l'appli n'a rien demandé. La mesure du siège est marquée « partielle » pour cette seule raison ; il a bien fini.
- **I a coupé à 53 gestes** sur « rien ne change (5 écrans identiques) ». Rejoué une fois en J d, comme la fiche le demande. Ses notes sont gardées.
- Ga et Gb ont été clos par le banc au budget (150, une image comptant un demi-geste) ; les 10 autres ont fini seuls.
- Le sélecteur ne propose qu'un seul fichier : le mélange de deux chansons (but de Ib) **n'est pas vérifié**.
- Déjà connus, donc jamais comptés comme défauts : T12-47 (outils hors human-act, déclarés par les sièges), T12-48 (texte d'écran incomplet, à vérifier sur l'image), T12-49 (export figé à 100 % et feuille de partage en retard d'environ 10 s).
- Seuls les renvois « déjà vu au tour 16 » ont été faits ici ; le reste du « déjà connu » revient au tri.

## 5. Sièges et coût

| Siège | Profil | Mode | Gestes | Images | Son | Trace | Partage | Fin | Jetons | Durée |
|---|---|---|---|---|---|---|---|---|---|---|
| Ga | fr, 14 ans, premier lancement | Simple | 137 | 26 | oui | oui | oui | budget | 162 k | 9 min 14 |
| Gb | en, producteur pressé, atelier | Pro | 141 | 18 | oui | oui | oui | budget | 90 k | 10 min 53 |
| Gc | es, police 130, débutante, J'apprends | Simple | 137 | 25 | oui | oui | oui | fin | 141 k | 8 min 15 |
| Ha | de, tablette 11 couchée, atelier et Mix | Pro | 130 | 16 | oui | oui | oui | fin | 159 k | 12 min 03 |
| Hb | fr, 60 ans, une main, Mes morceaux | Simple | 128 | 18 | oui | oui | oui | fin | 158 k | 8 min 06 |
| Hc | ja, confirmé, synthé | Pro | 132 | 20 | oui | oui | oui | fin | 151 k | 9 min 02 |
| Ia | pt-BR, tape vite, Pad Live | Simple | 53 | 6 | oui | oui | non essayé | banc, partiel | 139 k | 3 min 47 |
| Ib | it, Remix | Pro | 135 | 22 | oui | oui | oui | fin | 110 k | 8 min 49 |
| Ic | fr, ← partout, menus | Pro | 133 | 13 | oui | oui | oui | fin | 146 k | 7 min 12 |
| Ja | ar, export et partage | Simple | 136 | 23 | oui | oui | oui | fin | 103 k | 9 min 54 |
| Jb | ko, pliable, réglages et aide | Pro | 130 | 20 | oui | oui | oui | fin | 162 k | 9 min 32 |
| Jc | fr, petit écran, premier morceau | Simple | 130 | 24 | oui | oui | oui | fin | 164 k | 8 min 12 |
| Jd | pt-BR, rejeu de I a | Simple | 132 | 19 | oui | oui | oui | fin | 141 k | 6 min 58 |

Totaux : 13 sièges, 1654 gestes, 250 images, 1,83 million de jetons pour les testeurs (coordination non comprise).
Gestes et images : `mesures.json` de chaque siège ; quelques rapports de sièges en comptent un peu plus.

## Ce qui n'est pas vert

- Rien n'est corrigé ni trié ; les gravités viennent des sièges.
- Non testés : rotation, sortie de l'appli, mélange de deux chansons.
- Vus par un seul siège et non rejoués : N4 et N5. N23 n'a pas été reproduit par Gb.
- Volume annoncé et volume du fichier : question ouverte, l'appli ou le banc.
