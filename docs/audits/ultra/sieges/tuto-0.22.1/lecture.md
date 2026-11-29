# Lecture : séries tuto 0.22.1 (simple et pro)

Code testé : 88806cfec (appli identique à 8fbe69a50, BenStudio Test v11). Lot T, 6 sièges, `fresh=reel`, 300 gestes, attente 120 min.
Banc : selftest vert (357 verts, 0 rouge, 0 en quarantaine). Chaque siège a été joué par un sous-agent neuf qui n'a jamais lu le code.
Sources : `lotT/<x>/rapport.md` (le ressenti), `lotT/<x>/mesures.json` (les chiffres) et `journal.txt`.

## Résultat par série

| Siège | Série | Profil | Langue, appareil, police | Bravo | Gestes (banc) | Chapitres hésités | Chapitres bloqués |
|---|---|---|---|---|---|---|---|
| a | simple | curieuse de 45 ans, niveau 0 | fr, phone360, 130 % | oui (écran 206) | 191 | 1, 3, 5, 6, 9, 11 | aucun |
| b | simple | ado de 15 ans, niveau 1 | en, phone411, 100 % | oui (écran 188) | 173 | 3, 5, 7 | aucun |
| c | simple | retraitée, niveau 0 | es, phone, 200 % | oui (écran 205) | 188 | 1, 3, 5, 7, 9, 11 | aucun |
| d | pro | producteur FL/Ableton, niveau 4 | fr, phone411, 100 % | oui (écran 225) | 213 | 5 | aucun |
| e | pro | confirmé, niveau 3 | de, phone360, 130 % | **non** (arrêt à l'écran 277, « Fast fertig! » avec 10 étapes manquantes ; « Noch 10 Schritte » à l'écran 276) | 253 | 1, 2, 6, 12 | 5, 7, 11, 13, 14, 16 (de 5 à 14 passés par « Weiter » ×2) |
| f | pro | beatmaker US, niveau 4 | en, tablet8, 100 % | **non** (le banc a clos le siège au geste 69, écran 70, au chapitre 5) | 65 | 1 | 5 ; puis 6 à 16 pas atteints |

- **Série simple : Bravo 3 sur 3**, en 173 à 191 gestes, aucun chapitre bloqué. Les chapitres 3, 5, 7, 9 et 11 coincent pour deux ou trois sièges.
- **Série pro : Bravo 1 sur 3.** d l'atteint en 213 gestes ; e est bloqué dans 6 chapitres ; f s'arrête au chapitre 5. Le chapitre 5 (la basse) coince pour les trois sièges.

## Chapitre par chapitre (C = compris du premier coup, H = hésité, B = bloqué, — = pas atteint)

Série simple (15 chapitres) :

| Ch. | Titre | a | b | c | Bilan |
|---|---|---|---|---|---|
| 1 | La vitesse et la couleur | H | C | H | 1 C, 2 H |
| 2 | Le kick et le grondement | C | C | C | 3 C |
| 3 | Le clap | H | H | H | **3 H** |
| 4 | Les charleys | C | C | C | 3 C |
| 5 | La basse | H | H | H | **3 H** |
| 6 | Le stab | H | C | C | 2 C, 1 H |
| 7 | Le riff | C | H | H | 1 C, 2 H |
| 8 | Le Groove | C | C | C | 3 C |
| 9 | Comprendre les parties | H | C | H | 1 C, 2 H |
| 10 | Construis tes parties | C | C | C | 3 C |
| 11 | Range tes parties | H | C | H | 1 C, 2 H |
| 12 | Les transitions | C | C | C | 3 C |
| 13 | Les effets | C | C | C | 3 C |
| 14 | Le mix | C | C | C | 3 C |
| 15 | Partage ton morceau | C | C | C | 3 C |

Série pro (16 chapitres, avec le Mastering en 15) :

| Ch. | Titre | d | e | f | Bilan |
|---|---|---|---|---|---|
| 1 | Le tempo et la tonalité | C | H | H | 1 C, 2 H |
| 2 | Le kick et le grondement | C | H | C | 2 C, 1 H |
| 3 | Le clap | C | C | C | 3 C |
| 4 | Charleys et percussions | C | C | C | 3 C |
| 5 | La basse | H | B | B | **1 H, 2 B** |
| 6 | Le stab | C | H | — | 1 C, 1 H |
| 7 | Le riff | C | B | — | 1 C, 1 B |
| 8 | Le Groove | C | C | — | 2 C |
| 9 | Comprendre les parties | C | C | — | 2 C (e : pourtant compté comme manquant à la fin) |
| 10 | Construis tes parties | C | C | — | 2 C |
| 11 | Range tes parties | C | B | — | 1 C, 1 B |
| 12 | Les transitions | C | H | — | 1 C, 1 H |
| 13 | Les effets | C | B | — | 1 C, 1 B |
| 14 | Le mix | C | B | — | 1 C, 1 B |
| 15 | Le mastering | C | C | — | 2 C |
| 16 | Partage ton morceau | C | B | — | 1 C, 1 B |

## Défauts du tuto, un par ligne, les récurrents d'abord

Gravité : bloquant = mission impossible, revue par le siège ; grave = détour de plus de 3 gestes ; moyen = détour de 1 à 3 gestes, ou impasse non revue (règle du gabarit) ; mineur = finition.
Colonne « App / banc » : « app » = vraie appli ; « app ? » = le siège soupçonne le banc ; « banc ? » = probablement le banc, à prouver par un test sans banc avant toute correction.

| # | Défaut | Sièges | Gravité max | App / banc | Phrase d'acceptation (vue de l'utilisateur) |
|---|---|---|---|---|---|
| T1 | Faux reproche « Exemple passé sans l'écouter » alors que l'exemple jouait (ch1-2, et ch7 chez a) | a, b, d, e, f | mineur | app (b : app ?) | Quand j'ai lancé l'exemple puis touché « Étape suivante », le tuto ne dit jamais que je l'ai passé sans l'écouter. |
| T2 | Textes coupés : consignes en « … » à 130 et 200 %, étiquettes sous « Partie : A », « 100% », « Ajouter : », « Écouter seul », « Ziel-Lautheit » | a, b, c, e, f | mineur | app | À 100, 130 et 200 %, chaque consigne du tuto et chaque étiquette qu'elle cite se lisent en entier, sans « … » ni mot coupé. |
| T3 | Ch11 : la liste « + partie » remonte en haut après chaque ajout, et les boutons repassent sous le panneau du tuto ; on ajoute la mauvaise partie | a, c, d, e | **bloquant** (e, revu) | app (d : app ?) | Au chapitre 11, j'ajoute les 7 parties à la suite sans glisser entre deux : la liste reste là où elle était, et le bouton suivant est visible au-dessus du panneau. |
| T4 | Ch5 et ch7 : la note pointée suivante est hors écran (« plus haut ↑ Touche ici ») | a, b, c, d | moyen | app | Aux chapitres 5 et 7, chaque note pointée qui reste à poser est visible sans que j'aie à chercher ; sinon la grille défile toute seule jusqu'à elle. |
| T5 | Compteur de notes incohérent (« Encore 2 » pour 3 notes, « 3 de plus » puis « 4 de plus » sans rien toucher) | a, b, c, e | mineur | app | Le compteur « Encore N notes » baisse de 1 à chaque note posée et ne monte jamais sans geste de ma part. |
| T6 | Ch3 : l'étape « mets ce coup en Doux » ne dit pas d'appuyer longtemps ; un toucher simple efface le coup (à 200 %, l'aide est cachée sous la carte du tuto) | a, b, c | moyen | app | Au chapitre 3, l'étape « Doux » dit « appui long sur la case » et montre la case ; je réussis du premier coup sans effacer le coup. |
| T7 | Mots de musicien jamais expliqués en série simple : kick, Drop, kit, BPM, gamme, charleys, contretemps, vélocité, LUFS, streaming | a, b | mineur | app | En mode Simple, chaque mot de musicien qui apparaît dans le tuto est expliqué en une ligne la première fois qu'il apparaît, comme « Accord » ou « Riff ». |
| T8 | Piano roll (ch5 basse, ch7) : après la première note, la grille saute (une barre d'édition s'ouvre, la grille descend d'environ 225 px) et la ligne visée passe sous le panneau ; les touches suivantes tombent à côté | e, f | **bloquant** (e, revu) | app (probable, à confirmer par un test sans banc) | Au chapitre 5, après ma première note, la grille ne bouge pas : je pose les notes suivantes sur la même ligne sans qu'elle passe sous le panneau du tuto. |
| T9 | Ch9 : « Regarde la carte » alors que la carte et la courbe restent cachées par le panneau du tuto, même replié | a, c | moyen | app | Au chapitre 9, quand le tuto dit de regarder la carte, je vois la carte et la courbe entières au-dessus du panneau. |
| T10 | Glissés ignorés sur les curseurs : Envoi réverbe (ch13), swing (ch1 pro) ; il faut toucher ou taper « + » | d, e, f | moyen | app ? (e, f : non ; d : banc possible, décalage texte/image) | Je règle « Envoi réverbe » et le swing en glissant leur poignée, comme un fader. |
| T11 | Faders du Mix (ch14) : petits glissés ignorés ; le fader Mélodie hors d'atteinte sur phone360 à 130 % | d, e | grave (d : 4 gestes, revu) | app ? | Au chapitre 14, je baisse Accords et Mélodie de 2 dB à la main, et je vois tous les faders demandés en faisant défiler le mixeur. |
| T12 | Un « Étape suivante » à toucher en plus après chaque réussite | d, f | moyen (d : 1 geste) | app | Quand une étape est réussie, le tuto passe à la suivante sans geste de plus, ou ce bouton est le seul geste attendu et il est dit. |
| T13 | Phrygien décrit comme « un seul accord mineur » (c'est un mode) | d, f | mineur | app | Le tuto présente Fa phrygien comme une gamme mineure avec la 2e note abaissée, pas comme un accord. |
| T14 | « plus doux sous le kick » demandé au ch4 mais jamais vérifié : tout à 100 % passe | d, f | mineur | app | Au chapitre 4, si la consigne demande des coups plus doux, l'étape ne se valide qu'une fois ces coups adoucis ; sinon la consigne ne le demande pas. |
| T15 | La carte « Télécharger le kit » remplace les définitions du ch1, et revient à chaque étape tant qu'on n'a pas touché « Plus tard » | b, d | mineur | app | La carte du kit ne cache aucune définition, et elle ne revient plus après un « Plus tard ». |
| T16 | Ch6 : « Touche ici » mène à une zone vide de la grille | a | moyen | app | Au chapitre 6, « Touche ici » amène la grille sur les notes à poser. |
| T17 | Piste « Acid 303 » jamais présentée par le tuto | a, e | mineur | app | Chaque piste visible pendant le tuto a été présentée, ou elle est masquée. |
| T18 | Anglicismes dans les langues traduites : kick, clap, stab, riff, loop, faders (es) ; « Pumpen », « Stab », « Schlag » (de) | c, e | mineur | app | En espagnol et en allemand, le tuto emploie le même mot que les pads et les boutons, dans la langue choisie. |
| T19 | Ch16 : Partager crée bien le M4A mais l'étape ne se coche pas ; le ch9, validé, reste compté comme manquant : pas de Bravo | e | **bloquant** (revu) | app | Après « Partager », l'étape se coche, et un chapitre déjà validé n'est jamais compté comme manquant : le Bravo arrive. |
| T20 | Ch7 pro : les notes ne se posent pas sur les cases fantômes de la Mélodie | e | **bloquant** (revu) | app | Au chapitre 7, toucher une case pointée y pose la note. |
| T21 | Ch5 pro : après « Copier », il faut replacer 6 notes à la main dans la mesure 4 | d | grave (8 gestes) | app | Au chapitre 5, après « Copier », la mesure 4 reprend la mesure 1 et il ne reste que la fin à changer. |
| T22 | Ch7 pro : la consigne demande « Résonance », mais aucun curseur ne porte ce nom | e | moyen (non revu) | app | Chaque curseur nommé par le tuto existe sous ce nom sur l'écran ouvert. |
| T23 | Ch12 : la consigne dit « efface les 3 coups du Hi-Hat » mais l'écran dit « Clap · 1 coup de trop » | e | moyen (non revu) | app | La consigne et le message de l'écran parlent du même pad et du même nombre de coups. |
| T24 | Ch1 et ch4 : « 120 BPM » et « Remplir 1/2 » cachés sous le panneau à 130 % | e | moyen | app | À 130 % sur un petit téléphone, la puce BPM et « Remplir » restent visibles au-dessus du panneau du tuto. |
| T25 | Ch1 : la feuille Tonalité se décale après « Phrygien », le toucher sur Fa tombe sur Do | c | moyen | app | Dans la feuille Tonalité, je touche Fa et c'est Fa qui est choisi. |
| T26 | Ch1 pro : la tonalité et le swing ne se trouvent qu'avec « Je le fais » | f | moyen | app | En mode Pro, l'étape montre où sont la tonalité et le swing, sans passer par « Je le fais ». |
| T27 | La flèche « Régler le son de la piste ↓ » amène sur INSTRUMENT et non sur Coupure | d | moyen | app | La flèche amène sur le réglage « Coupure » demandé. |
| T28 | Mots techniques faux : Sol♭ dans le texte et Fa♯ dans la grille ; « Cymbale (la ride) » pour un crash ; « off-beat hit » pour une syncope ; « Plaits » annoncé mais la piste s'appelle « Round » ; lead affiché « Charley analogique » | d, f | mineur | app | Les noms de notes, de cymbales, de rythmes et de sons du tuto sont ceux que montrent la grille et les pistes. |
| T29 | La vitesse affiche 120 après le choix « Techno 132 » | a | mineur | app | Après le choix « Techno 132 », la vitesse affichée est 132. |
| T30 | Le texte du parcours « J'apprends » renvoie à « Fais-moi un morceau » et à une carte du kit absente | f | mineur | app | Chaque texte du tuto ne parle que du parcours choisi et d'éléments visibles. |
| T31 | Fins de textes : en-tête « Intro mesure 1/128 » pendant la Montée ; bout de phrase collé « aucun solo oublié » au ch16 ; écran final sans suite, « Partager » qui a l'air grisé | a, b, d | mineur | app | Les textes de fin et l'en-tête de lecture sont entiers et justes, et l'écran du Bravo propose une suite claire. |
| T32 | « Level » au lieu de « Volume » | b | mineur | app | Le tuto et l'écran emploient le même mot pour le volume. |
| T33 | Le trait orange de la barre du bas reste sous « Plus » alors que l'onglet Partager est choisi | b | mineur | app | Le trait orange de la barre du bas est sous l'onglet ouvert. |
| T34 | « Énergie ⋯ » se voit à travers le panneau du tuto | a | mineur | app | Rien de l'écran ne transparaît à travers le panneau du tuto. |
| T35 | Le titre « Avancé » est coupé sous la barre du tempo | d | mineur | app | Le titre « Avancé » se lit en entier, sous la barre du tempo. |
| T36 | Aux chapitres 8 et 12, le titre n'affiche pas « Chapitre n/15 » | c | mineur | app | Chaque chapitre affiche son numéro « Chapitre n/15 ». |
| T37 | Ch6 pro : « Je le fais » fait seulement défiler la grille, sans faire l'étape | e | moyen (non revu) | app | « Je le fais » fait l'étape demandée. |
| T38 | Ch2 pro : la grille à toucher est invisible ; il faut passer par « Montre-moi » | e | moyen (non revu) | app | Au chapitre 2, la grille à toucher est visible sans passer par « Montre-moi ». |

**Compte : 38 défauts uniques, dont 4 bloquants (T3, T8, T19, T20), 2 graves (T11, T21), 14 moyens et 18 mineurs.**
Les quatre bloquants viennent de la série pro (sièges e et f). T3 (ch11) et T8 (piano roll de la basse au ch5) touchent aussi des chapitres de la série simple : a et c y ont vu la liste qui remonte (détours de 10 et 7 gestes).
T10 et T11 peuvent venir du banc (d : décalage texte/image) : avant de les corriger, un test sans banc doit prouver qu'ils viennent de l'appli. Pour T8, e et f écrivent « banc : non » ; le test sans banc reste une précaution.
Relu à l'aveugle par un sous-agent neuf : gestes, Bravo, chapitres et bloquants vérifiés ; 12 corrections appliquées (gravités de T11 et T12, sièges de T16, T10 côté appli, 7 défauts ajoutés, totaux).

## Incidents du banc (ce ne sont pas des défauts de l'appli)

| # | Incident | Sièges | Effet |
|---|---|---|---|
| B1 | L'oracle écrit `resultat: reussie` pour e (9 chapitres sur 16) et f (4 chapitres sur 16), sans Bravo : il valide les buts chap1 et chap3, sans exiger le but `bravo`. | e, f | Ne pas lire `resultat` seul : le Bravo est dans `pourquoi` et dans les rapports. À réparer dans l'oracle (rouge avant, vert après). |
| B2 | Le texte et l'image ne disent pas la même chose : la consigne du Mix manque dans le texte (a, #195) ; les boutons « Ver mis archivos » et « OK » manquent (c, #204) ; le curseur de réverbe est décalé d'environ 16 px (d). | a, c, d | Peut expliquer T10 et une partie de T11. |
| B3 | Le siège f a été clos par la règle « rien ne change (5 écrans identiques) » après des touchers tombés à côté de la grille qui avait bougé (T8). | f | Le chapitre 5 n'a pas pu être rejoué par un autre chemin, donc T8 n'est pas revu chez f ; chez e, il l'est. |
| B4 | Les sièges ont utilisé des outils en dehors de human-act (lecture d'images, grep, petits fichiers temporaires). | b, c, e, f | Aucun effet sur l'appli. Les consignes devraient dire ce qui est permis. |
