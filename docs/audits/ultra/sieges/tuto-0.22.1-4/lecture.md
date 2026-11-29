# Lecture du tour tuto-0.22.1, série 4 (lotW)

- Code testé : 4e580df9f (aeb6e768 = fusion de a5676e63a et d71fbc2f eq/banc-tuto-0.22.1, plus un commit de `docs/` seulement : même code de l'appli), d'après `code-teste.tsv` et les 6 rapports.
- Lot : lotW, 6 sièges, tous de vrais débutants (niveau 1, `fresh=reel`), chacun joué par un sous-agent neuf, départ le 2026-11-29 à 16 h 08.
- Selftest : 360 verts, 0 rouge, 0 en quarantaine, 131 sautés (`selftest-code.txt` = cafa76e821ba : empreinte du banc hors `docs/`, pas un numéro de commit). Un premier selftest a été annulé parce qu'un commit de `docs/` est arrivé pendant qu'il tournait ; le second est vert.
- `incidents-lot.tsv` : vide (en-tête seul).

## Sièges

| Série | Profil | Langue/appareil/police | Bravo (vu sur image ?) | Gestes (mesures.json) | Chapitres hésités | Chapitres bloqués |
|---|---|---|---|---|---|---|
| a | simple techno | hi / phone360 / 130 % | oui (image 191, trophée, 15/15) | 172 | 2, 11 | aucun |
| b | simple techno | ar / tablet8 / 100 % | oui (image 179, « انتهى الدرس: أحسنت! ») | 164 | 1, 2, 3 | aucun |
| c | simple techno | pt-BR / phone / 200 % | oui (image 201) | 184 | 1, 2, 3, 5, 9, 11 | aucun |
| d | pro techno | zh-CN / phone / 100 % | oui (image 234, 16/16) | 229 | 1, 3, 6, 7, 12, 13 | aucun |
| e | pro house (17 ch.) | it / phone411 / 130 % | oui (image 267-271, 17/17) | 261 | 1, 3, 4, 5, 7, 8, 13 | aucun |
| f | pro house (17 ch.) | en / phone360 / 100 % | non (arrêt écran 199, ch12/17 « Arrange your parts ») | 193 | 1, 2, 3, 4, 5, 7 | 12 |

Bravo : simple 3/3, pro 2/3. L'oracle (`mesures.json`) colle aux images : « reussie » pour a à e (46, 46, 46, 52, 45 étapes), « partielle » pour f (33 étapes, 11 chapitres sur 17, fin « rien ne change (5 écrans identiques) »).

## Défauts uniques

| # | Défaut | Sièges | Gravité | App/banc | Phrase vue par l'utilisateur | Connu ? |
|---|---|---|---|---|---|---|
| 1 | Ch11/12 : après chaque ajout (« + B · Intro »), la liste « Ajouter » saute ou remonte ; chez f les boutons « Add » descendent de 204 px et les touches suivantes tombent dans le vide, siège arrêté | f, c (#162-#172), a (boutons E-H cachés sous la carte) | bloquant | app | « Je touche Ajouter, le bouton n'est plus là. » | T3 (aggravé) |
| 2 | Partager depuis la barre Pro (`thumb_share`) : export, l'étape se coche, retour au Mix sans choix d'appli (2 essais, #263-#271) ; d par le même bouton a eu le choix d'appli | e | grave | app | « Je touche Partager, ça exporte, puis rien ne s'ouvre pour l'envoyer. » | T19 |
| 3 | Ch5 : copie de la basse sans compteur visible (reste « बार 1/8 »), ou 2e copie muette | a (#82), c (#79-#95), e (#112, 2e copie) | mineur | app | « J'ai copié, rien ne me dit si c'est fait. » | T21 |
| 4 | « Suivant » saute une étape « J'ai compris » sans rien dire | aucun établi (c #20 : étape de texte comptée faite, done 3 → 4) | mineur | app | « Je suis passé à la suite sans savoir qu'il restait une étape. » | N2 (vu prévenu 6/6) |
| 5 | À 200 % : texte du tuto coupé, « Continuar lendo » insuffisant, barre d'onglets illisible, consigne du ch11 invisible ; « … 继续阅读 » en zh ; bouton Partager à moitié sous la carte (a) ; « Fermer le tuto » coupé (c) | c, d, a | grave | app | « Je ne peux pas lire ce qu'on me demande. » | T2 |
| 6 | Ch8 pro : arpège, 10 notes sur 16 cachées sous le panneau | e | grave | app | « Je ne vois pas les notes à poser. » | non |
| 7 | Grille qui bouge de 20 à 50 px entre deux touches, toucher raté | c (#27), e (ch13, #216-223) | grave | app | « La grille bouge sous mon doigt. » | T8 |
| 8 | Ch13/14 : éditeur de courbe refermé par « 按段落 » ; courbe cachée sous le panneau | d, e | grave | app | « Je ne vois plus où tracer. » | N1 |
| 9 | En-tête resté sur « Intro mesure 1/128 » (« 1/96 ») jusqu'au Bravo | a (#168), b (#156), e (271) | mineur | app | « Je suis à la fin, ça dit Intro mesure 1. » | T31 |
| 10 | Jargon jamais expliqué : BPM, key/Dorian/Phrygian, offbeat, swing, sidechain, Am9, voice leading, fader, LUFS, M4A/WAV | tous | mineur | app | « C'est quoi un offbeat ? » | T7 |
| 11 | Mots anglais dans les textes traduits : key, Dorian, Phrygian, Pattern, Riff, Stab, Rumble, Plaits, Live, LUFS | a, b, d | mineur | app | « Pourquoi ces mots en anglais ? » | T18 |
| 12 | « 120 Andamento » juste après « Techno 132 » | c | mineur | app | « J'ai choisi 132, ça dit 120. » | T29 |
| 13 | Panneau qui couvre ce qu'il faut toucher : lignes 3-4 de la grille sous la carte (f), grille coupée (f ch2), bouton vert d'export sous la barre BPM (d) | d, f | mineur | app | « Le panneau cache ce qu'il faut toucher. » | T34 (proche) |
| 14 | Simple toucher au lieu d'« appui long » sur Doux : le coup s'efface sans message | c | mineur | app | « J'ai touché Doux, mon coup a disparu. » | T6 |
| 15 | Surlignage de la note décalé : « la note du bas » mais la note du haut est surlignée ; rangée grise restée à l'ancienne hauteur | b (ch6), c (#93) | mineur | app | « On me dit la note du bas, c'est celle du haut qui brille. » | U27 |
| 16 | « Clap ✓ · Accordi: dopo » alors qu'on règle les accords | e (#240) | mineur | app | « On me dit après, mais je suis dessus. » | U23 (voisin) |
| 17 | Ch11 house : « Intro créée… sans basse, sub, accords, mélodie », la boucle n'est pas citée | f | mineur | app | « Et la boucle, elle reste ou pas ? » | U22 (voisin) |
| 18 | Deux boutons de copie (« Copy » et « Copy to the next bars ») | b, c, f | mineur | app | « Lequel des deux Copier ? » | N6 |
| 19 | Case barrée en trop non expliquée | b, a | mineur | app | « Pourquoi cette case est barrée ? » | N3 (voisin) |
| 20 | La consigne dit « Je le fais / Take me there » mais le bouton s'appelle « Tonalité du morceau » (ch1) | b (#14), c, e, f | mineur | app | « Je ne trouve pas le bouton Je le fais. » | non |
| 21 | L'Intro fait 8 mesures au ch11, la carte du ch9 en annonce 16 | b, c, e | mineur | app | « On m'a dit 16 mesures, j'en vois 8. » | non |
| 22 | RTL (arabe) : nombres et nom de fichier retournés, courbe d'énergie dessinée de gauche à droite, bulle d'appui long qui couvre la consigne | b (#113) | mineur | app | « La courbe est à l'envers. » | non |
| 23 | Ch3 : la mauvaise frappe adoucie, le tuto se tait | b | mineur | app | « J'ai fait une erreur et personne ne me dit quoi faire. » | non |
| 24 | L'avertissement de « Suivant » remplace la consigne de l'étape | a (ch3) | mineur | app | « Je ne vois plus ce que je dois faire. » | non (voisin de N2) |
| 25 | Ch7 pro : compteur « 9 accords à toucher », 4 visibles, le reste hors vue | e (#125), f (#133) | mineur | app | « Il en manque 5, où sont-ils ? » | non |
| 26 | Swing réglé à 33 % alors que le texte dit 55-80 % | e, f | mineur | app | « Le texte et le curseur ne disent pas pareil. » | non |
| 27 | Pro : le niveau n'est jamais demandé ; House caché sous le pli | e, f | mineur | app | « Je n'ai pas vu House. » | non |
| 28 | Pro zh : piano roll introuvable (3 glissés), mesure 2 hors vue sans le dire, ⌄ montre la piste basse au lieu de la grille | d (ch6, ch7, ch12) | mineur | app | « Je ne trouve pas la grille des accords. » | non |
| 29 | Le panneau du ch4 reste ouvert au ch5 | e | mineur | app | « C'est encore le panneau d'avant. » | non |
| 30 | Grille du clap sans nom de ligne | f (ch3), e (étiquette invisible) | mineur | app | « Quelle ligne est le clap ? » | non |
| 31 | Ch6 : aucun son quand on pose les accords | b | mineur | app | « Je pose l'accord, je n'entends rien. » | non |
| 32 | Contraste faible : « Poi scegli l'app per inviarlo. » 2,85:1, « 取消 » 3,35:1 (4,5:1 demandé) | e, d | mineur | app | « Je lis mal ce texte gris. » | non |

## Compte

- 33 défauts uniques après relecture : 1 bloquant (n° 1 : bloquant pour f par la règle d'arrêt du banc, grave pour l'appli ; a et c l'ont contourné), 5 graves (T19, T2 à 200 %, T4 arpège, T8, N1), 27 mineurs (T21 et N2 descendus de grave à mineur ; ajout : e #116, « Lo faccio io » ouvre les effets de Suoni alors que le texte dit « in Mix »).
- Tous dans l'appli. Les problèmes du banc sont à part (Incidents du banc).
- Bravo : simple 3/3, pro 2/3 (d, e).

## Où les débutants décrochent

- Ch1 (6 sièges sur 6) : BPM, tonalité, Dorian/Phrygian, « 120 » contre « 132 », bouton « Je le fais » introuvable.
- Ch2-3 : case barrée non expliquée, clap sans nom, « appui long » raté, étape sautée par « Suivant ».
- Ch4 (pro) : long (60 gestes chez e et f), offbeat et swing contradictoire.
- Ch5 : copie de la basse (pas de compteur, deux boutons).
- Ch6-8 (pro) : accords et arpège cachés ou hors vue.
- Ch11-12 : ranger les parties, boutons cachés ou qui bougent ; f s'y arrête.
- Ch13 (pro) : transitions, grille qui bouge, éditeur de courbe refermé.
- Mots les plus cités comme incompris : BPM (6/6), key/Dorian/Phrygian (6/6), offbeat, swing, Plaits, mesure/bar, sidechain, Am9, LUFS.

## Défauts connus

Liste : T1 à T38, U5, U6, U7, U21, U22, U23, U24, U27, N1 à N9 (série 3).

- T1 : non revu (c #21 « Exemplo pulado sem ouvir » suit un vrai saut : avertissement voulu).
- T2 : encore là, grave à 200 % (c ; d « 继续阅读 » ; a Partager sous la carte).
- T3 : encore là, bloquant chez f (ch12), aussi c #162-#172 et a (E-H cachés).
- T4 : encore là (ex-N10 : e ch8, arpège, 10 notes sur 16 sous le panneau). T5 : non revu.
- T6 : encore là (c).
- T7 : encore là (tous).
- T8 : encore là (c #27, e ch13).
- T9 : non revu.
- T10, T11, T12 : non revus.
- T13 : non revu tel quel (Phrygian laissé en anglais chez a, b).
- T14, T15, T16, T17 : non revus.
- T18 : encore là (a, b, d).
- T19 : encore là (e, `thumb_share`, 2 essais) ; marche chez a, b (« Je le fais » puis `share_go`), c (onglet `tab_simple_Envoyer` #196 puis `share_go`) et chez d, par le même `thumb_share` que e. Voir la section T19.
- T20 : non revu.
- T21 : encore là en Facile (a #82, c sans compteur) et pour la 2e copie de e ; d et f ont le bon retour (« 2 more dotted notes » puis « All placed »). Mineur.
- T22 à T28 : non revus.
- T29 : encore là (c écran 5 « 120 Andamento »).
- T30 : non revu.
- T31 : encore là (a, b, e).
- T32 : non revu tel quel (LUFS dans le jargon non expliqué).
- T33 : non revu.
- T34 : encore là, de façon voisine (n° 13 et n° 6).
- T35, T36, T37, T38 : non revus (aucune plainte sur les compteurs de chapitres).
- U5, U6, U7, U21 : non revus.
- U22 : encore là, de façon voisine (f : boucle non citée dans l'Intro).
- U23 : encore là sous une autre forme (e #240 « Accordi: dopo »).
- U24 : non revu (aucun siège n'a cherché Drop 2).
- U27 : encore là (b ch6, c #93).
- N1 : encore là (d ch13, e ch14).
- N2 : vu corrigé (tenté corrigé tant qu'un testeur neuf ne l'a pas constaté) : prévient chez les 6 sièges, a (ch3), b (#8), c (#21, #30), d (#8), e (« Tocca di nuovo Avanti per saltarlo »), f (écran 47). c #20 n'est pas un silence : étape de texte comptée faite (done 3 → 4).
- N3 : encore là, de façon voisine (b case barrée).
- N4, N5 : non revus.
- N6 : encore là (b, c, f).
- N7, N8, N9 : non revus.

Bilan sur 55 après relecture : 1 vu corrigé (N2), 18 encore là (dont T4, qui reprend l'ex-N10 ; 4 de façon voisine), 36 non revus. T19 va mieux sans être corrigé : 4 sièges sur 5 ont partagé (6 tentatives, e en a fait 2).

## Défauts neufs

- ~~N10~~ (n° 6) : rattaché à T4 par la relecture (notes en pointillé sous le panneau) : ch8 pro, arpège, 10 notes sur 16 cachées (e, contourné par « Tocca qui ↓ »). Grave. N16 et N19 sont de la même famille.
- N11 (n° 20) : consigne « Je le fais » contre bouton « Tonalité du morceau » (b, c, e, f). Mineur.
- N12 (n° 21) : Intro 8 mesures contre 16 annoncées (b, c, e). Mineur.
- N13 (n° 22) : RTL, nombres retournés et courbe d'énergie à l'envers (b). Mineur.
- N14 (n° 23) : tuto muet après une frappe adoucie au ch3 (b). Mineur. Voisin de N3.
- N15 (n° 24) : l'avertissement de « Suivant » remplace la consigne (a). Mineur.
- N16 (n° 25) : compteur de 9 accords pour 4 visibles (e, f). Mineur.
- N17 (n° 26) : swing 33 % contre 55-80 % dans le texte (e, f). Mineur.
- N18 (n° 27) : niveau jamais demandé en pro, House sous le pli (e, f). Mineur.
- N19 (n° 28) : piano roll introuvable, mesure 2 hors vue, ⌄ qui montre la basse (d). Mineur.
- N20 (n° 29) : panneau du ch4 resté au ch5 (e). Mineur.
- N21 (n° 30) : ligne du clap sans nom (f, e). Mineur.
- N22 (n° 31) : aucun son en posant les accords (b). Mineur.
- N23 (n° 32) : contraste faible sur la feuille d'export (e, d). Mineur.

13 neufs après relecture (0 grave, 13 mineurs), dont N14 voisin de N3 et N16, N19 parents de T4 ; plus le mineur d'e #116 (pas numéroté).

## T19 : partage

- 5 partages tentés jusqu'au bout, 4 réussis : a #187, b #174, c #197 (a et b par « Je le fais » du tuto, c par l'onglet `tab_simple_Envoyer`, puis `share_go`) et d #229-#230 (`thumb_share` de la barre Pro puis `share_go`). Chaque fois : export, ligne « PARTAGE » dans le journal (a #188, b #176, c #198, d #231), choix d'appli, `share_bilan`.
- L'échec : e #263-#264 et #267-#268, `thumb_share` puis `share_go`, export (`share_progress`), puis retour au Mix (#267, #271), sans « PARTAGE » ni `share_bilan`. L'étape se coche quand même (done 44 → 45 à #267) et le Bravo arrive.
- Ce qui contredit la série 3 : d est passé par le même bouton `thumb_share` que e et a réussi. Le chemin d'entrée seul n'explique donc pas l'échec. Différences visibles : d est en techno, e en house ; e a attendu 2 × 30 s pendant l'export, d 15 s. En série 3 aussi, e (techno) a échoué. Aucune de ces pistes n'est prouvée.
- Verdict (après relecture) : appli ou banc, non établi. L'appli croit avoir partagé (étape cochée sans « PARTAGE »), l'export de e dure plus de 30 s et le testeur e note lui-même « banc? peut-être ». Il faut un test sans banc qui ouvre la feuille par `thumb_share` en house pro et vérifie que l'intention de partage part après l'export.

## Incidents du banc

- B1 : l'oracle est juste : « reussie » seulement avec Bravo (a à e), « partielle » sans Bravo (f).
- B2 : f s'est arrêté sur « 5 écrans identiques » : il envoyait des touches en boucle, qui sont tombées dans le vide après le saut de 204 px des boutons « Add ». C'est en partie la façon de jouer du siège, mais le saut est réel (c le voit aussi).
- B3 : des sièges ont utilisé des outils hors human-act (ls, head, cat) : a, b. Pas d'effet visible sur les verdicts, mais c'est hors règle.
- B4 : d, BrokenPipe sur un geste, sans suite.
- B5 : f, premier écran au bout de plus de 10 min (file d'attente Gradle) ; e aussi (premier écran à 664,5 s).
- B6 : e, un ✕ « volé » par une fermeture toute seule du panneau.
- B7 : l'export du banc n'est pas représentatif en taille ni en durée.

## Relecture à l'aveugle

Sous-agent neuf, chargé de contredire et de remesurer quelques chiffres. Tiennent : Bravo et résultats (a-e réussie, f partielle), gestes (172, 164, 184, 229, 261, 193), étapes, d réussi et e échoué par `thumb_share`.
Corrections appliquées ci-dessus : entrée de c pour T19 (onglet, vérifié c.journal #196) ; verdict T19 « appli ou banc » ; N2 prévenu 6/6, c #20 étape comptée faite (vérifié screen-20 : ch2 étape 1) ; T21 limité à a, c et la 2e copie de e, mineur ; N10 rattaché à T4 ; N14 voisin de N3 ; défaut oublié e #116 ; bilan des connus recompté ; n° 1 bloquant pour f par la règle d'arrêt ; B5 aussi chez e (vérifié e/mesures.json).
