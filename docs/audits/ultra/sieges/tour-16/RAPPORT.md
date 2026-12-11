# Tour 16 — vague de 12 tutos par IA

Code testé : commit `67ac4ba1b`, joué par des sous-agents neufs, 3 sièges par lot (G, H, I, J).
Les commits de `lot*/code-teste.tsv` changent d'un lot à l'autre (6c51ae9b1 pour G, 08c36f0c2 pour H, 17ed798bb pour I, 9251c88da pour J). Ce ne sont que des commits `docs/` posés sur 67ac4ba1b : aucun fichier hors `docs/` ne change, donc le code de l'appli est le même pour les 12 sièges.
Rôle : banc et rédaction. Pas de tri ni de correction ici.
Gravités (vocabulaire des sièges) : `bloquant` / `grave` (mission impossible), `contourne-N` (contourné en N gestes de plus), `finition`.
Chaque défaut porte « déjà connu T12-xx » ou « neuf ». Les renvois T12 ont été vérifiés au commit `be563d8ee`. `base.tsv` n'y contient aucun identifiant T12 : la référence est donc `docs/audits/ultra/tri-v25/BASE.md`, au même commit. 8 renvois des brouillons ont été corrigés (ils sont marqués « renvoi corrigé »), et aucun n'a dû passer en « neuf ? (à trier) ».
`banc?` : le siège soupçonne le banc (temps, son, fichier), à vérifier au tri.

## Chapitres où des sièges bloquent

- Robot du banc (`scripts/bench/tuto-sweep.sh`, `robot/`) : 0 chapitre bloqué, 0 grave, 32 finitions. Il y a 8 « déjà fait » faux (panneau « rien à toucher » après un travail défait : acid techno, acidcore, jump up), 5 noms cités absents (« Volume » en tr, « Fin » en ja) et 19 textes coupés (chapitre 3 de la techno : de, fr, hi, ja ; pliable en police 130-200 % et téléphone 360).
- Mur commun, le chapitre final « Exporte / Partage ton morceau » : il ne se valide pas après un export ou un partage réussi. Vu en Ga (chap. 13), Gb (chap. 15), Gc (chap. 15), Hb (chap. 15), Hc (chap. 13), Jb (chap. 16) et Jc (chap. 17). Ib (chap. 14) est à vérifier : chez lui, l'export lui-même reste figé à 100 %. La cause est à trancher au tri : l'appli, ou le banc (export figé à 100 %, T12-49 ; partage sans choix d'appli chez Jc).
- Gb, chapitre 12 (rythme reggaeton) : la consigne demande un pad « timbales » qui n'existe pas. « Llévame » ouvre Rim, et « Lo hago yo » ne fait rien. Seule issue : sauter le chapitre.
- Gb, chapitre 14 (Mix) : les faders Acordes −4 et Melodía −2 ne sont jamais validés (T12-65, aggravé en bloquant).
- Ia, chapitre 7 (mélodie) : « Eu faço » ne fait rien (« 0 nota »), et une note mal placée ne s'enlève pas d'un toucher.
- Ic, chapitre 3 : le ✕ du panneau « 히트 8 » ne ferme pas le panneau. Le banc clôt le siège au geste 63. C'est le même incident que Ca au tour 15 (geste 53).
- Jc, chapitre 14 (automation) : la zone de dessin de la courbe est cachée sous le panneau du tuto, et « I'll do it » ne fait rien (T12-62).
- Budget de gestes épuisé avant la fin, sans blocage : Ha au chapitre 12 sur 15, Ja après le chapitre 11 sur 14.

## Synthèse

| Siège | Langue | Niveau | Mode | Tuto (style) | Gestes | Chap. 1 | Chap. 3 | Bravo |
|---|---|---|---|---|---|---|---|---|
| Ga | fr | 0 | simple | facile (lofi) | 186 | oui | oui | non |
| Gb | es | 1 | simple | facile (reggaeton) | 195 | oui | oui | non |
| Gc | en (police 130 %) | 1 | simple | facile (pop) | 201 | oui | oui | non |
| Ha | de | 2 | simple | facile (house) | 210 | oui | oui | non |
| Hb | ja | 2 | pro, puis simple | facile (synthwave) | 167 | oui | oui | non |
| Hc | ar | 0 | simple | facile (disco) | 198 | oui | oui | non |
| Ia | pt-BR (tablette 8 po) | 2 | pro | pro (afrobeats) | 207 | oui | oui | non |
| Ib | it | 3 | pro | pro (trance) | 203 | oui | oui | non |
| Ic | ko | 3 | pro | pro (dnb) | 63 | oui | non | non |
| Ja | fr (producteur pressé) | 4 | pro | pro (hard techno) | 227 | oui | oui | non |
| Jb | hi | 3 | pro | pro (trap) | 218 | oui | oui | non |
| Jc | en | 4 | pro | pro (dubstep) | 230 | oui | oui | non |

Totaux : 12 sièges, 2 305 gestes. Buts : 12/12 au chapitre 1, 11/12 au chapitre 3, 0/12 au Bravo. Langues : fr, es, en, de, ja, ar, pt-BR, it, ko, hi.
Défauts relevés par les sièges : 121 en tout.
- 2 bloquants et 10 graves, dont 9 neufs ;
- 48 contourne, dont 26 neufs ;
- 61 finitions, dont 34 neuves.
Les sièges comptent 69 neufs et 52 déjà connus. Un neuf vu par plusieurs sièges compte une fois par siège : le chapitre final compte 6 fois, la grille qui saute 5 fois.
Par lot (bloquant ou grave / contourne / finition, puis neufs) :
- G : 5 / 10 / 18, 17 neufs sur 33 ;
- H : 2 / 11 / 17, 19 sur 30 ;
- I : 3 / 14 / 11, 16 sur 28 ;
- J : 2 / 13 / 15, 17 sur 30.
Le robot ajoute 32 finitions.
Incidents banc :
- export figé à 100 % (T12-49) chez 8 sièges : Ga, Gb, Gc, Hb, Hc, Ib, Jb, Jc ;
- outils hors human-act (T12-47) chez 9 sièges : Ga, Gb, Gc, Ha, Hb, Hc, Ia, Ib, Ja ;
- sortie texte incomplète (T12-48) chez 2 sièges : Gb, Hc ;
- 1 siège clos par le banc : Ic.
Plantages : 0. Gels : 0.

## Ga : fr, niveau 0, simple, tuto-facile (lofi)

Buts : chap1 oui, chap3 oui, bravo non. Résultat partiel : 32 étapes, 12 chapitres entiers sur 13. Premier son au geste 14, premier partage au geste 171 ; 9 touchers à vide, 3 retours, 0 gel. Abandon à l'écran 207 : le chapitre 13 « Exporte ton morceau » reste « À toi » après 3 exports.

Promesses : P055 tenue, mais elle ne nomme pas le style et n'arrive qu'au chapitre 2. P059 tenue (écrans 20, 99, 120, 141). P061 pas vue (pas de Bravo final).

Hésitations : écran 5, « J'apprends » caché sous « ↓ 4 autres » (voisin de T12-16) ; écran 9, longue liste de styles sans recherche, 5 glissés ; écran 131, exemple écouté jusqu'au bout sans que l'étape se valide.

Défauts :
- grave (mission impossible, geste 195, P061, `banc?: fichier`), neuf : export et partage faits 3 fois, le chapitre 13 ne se valide pas, « Presque fini ! Il te reste 1 étape ». Acceptation : « J'exporte et je partage mon morceau une fois : l'étape se coche et je vois Bravo. »
- contourne-5, neuf : dans la liste des styles, après « Pro » touché par erreur, ← ouvre un studio Pro au lieu de revenir au choix Simple/Pro. Acceptation : « Si je touche Pro par erreur, ← me ramène au choix Simple ou Pro. »
- contourne-3, déjà connu T12-65 (voisin de T12-06) : après la baisse à −1, la consigne reste sur « Accords » ; Mélodie est hors écran et aucun curseur n'est entouré. Acceptation : « Au Mix, le curseur à bouger est entouré et visible, et la consigne passe au suivant dès que c'est bon. »
- contourne-1 (`banc?: son`, P059), voisin de T12-11 : « Écoute maintenant l'exemple pour finir l'étape » reste affiché après l'exemple ; il faut toucher « Suivant » (chapitres 6 et 7). Acceptation : « Quand l'exemple a fini de jouer, l'étape se valide toute seule. »
- contourne-2, voisin de T12-62 et T12-18 : le panneau du tuto cache la grille (chapitres 2, 4, 5). Acceptation : « Je vois toute la grille au-dessus du panneau du tuto. »
- finition, déjà connu T12-17 (et T12-13) : l'en-tête garde « Fa · Mineure » ; rien ne dit qu'on a touché le mauvais bouton. Acceptation : « Si je touche le mauvais bouton, le tuto me le dit. »
- finition (P059), déjà connu T12-11 (et T12-66) : chapitres 3 et 11 sans Bravo ; l'ancien message reste sous « Fait ». Acceptation : « Chaque chapitre finit par Bravo, sans vieux message en dessous. »
- finition, neuf (même saut que Ab au tour 15, 50 px) : la grille saute de 96 px puis de 48 px ; la ligne 2 passe sous le panneau. Acceptation : « La grille reste en place quand la consigne change. »
- finition, déjà connu T12-77 (et T12-05, voisin de T12-79) : fichier nommé « Mon-morceau-20261211-174558.m4a » au lieu de « Mon projet 1 » ; « −13,8 LUFS » puis « −17,0 LUFS intégrés · crête −2,3 dBTP · Cible : aucune », incompris. Acceptation : « Le fichier porte le nom de mon projet et le volume se dit en mots simples, le même partout. »
- finition, déjà connu T12-40 : piste « Acid 303 » inconnue dans un projet lofi. Acceptation : « Les pistes de mon style ont des noms que je comprends. »

Textes faux (langue) : « LUFS » (écran 178) et « dBTP » (écran 184), jargon sans explication.

Incidents banc : écran 191 vide pendant l'export M4A, la feuille de partage arrive 10 s plus tard (T12-49) ; outils hors human-act (lecture du brief, ls, cat, lecture des captures) (T12-47).

## Gb : es, niveau 1, simple, tuto-facile (reggaeton)

Buts : chap1 oui (écran 22), chap3 oui (écran 46), bravo non (chapitres 12, 14 et 15 bloqués). Résultat partiel : 35 étapes, 12 chapitres entiers sur 15. Premier son au geste 8, premier partage au geste 180 ; 20 touchers à vide, 1 retour, 0 gel. Pas d'abandon.

Promesses : P055 tenue, mais elle n'arrive qu'au chapitre 2, avec une piste Acid 303. P059 tenue jusqu'au chapitre 11, jamais de Bravo final. P063 tenue, mais le tuto s'appelle « Simple » à l'écran 2, puis « Fácil ».

Hésitations : écran 3, 36 styles sans recherche, 4 glissés ; écran 33, « Paso 2/2 · 1/2 », double fraction ; écran 140, 11 « Añadir » sans compteur.

Défauts :
- bloquant (chapitre 12, geste 158, P059), neuf : la consigne parle d'un pad « timbales » qui n'existe pas ; « Llévame » ouvre « Rim », aucune case pointillée ; 3 essais jamais validés ; « Lo hago yo » ne fait rien. Seule issue : sauter le chapitre par Capítulos. Acceptation : « Le tuto nomme un pad qui existe, me montre la case à toucher, et "Je le fais pour toi" pose les notes. »
- bloquant (chapitre 14, geste 186), déjà connu T12-65, aggravé : faders Acordes −4 et Melodía −2 jamais validés ; la bulle reste sur « Acordes » ; « Lo hago yo » ne fait rien ; Melodía est caché à droite. Acceptation : « Au Mix, toute baisse franche du bon curseur valide l'étape, et "Je le fais pour toi" la finit. »
- grave (chapitre 15, geste 202, `banc?: partage simulé`), neuf (même défaut que Ga et Gc) : M4A exporté et partagé, le chapitre reste « En curso · falta el paso 1 0/1 », pas de Bravo. Acceptation : « J'exporte et je partage mon morceau une fois : l'étape se coche et je vois Bravo. »
- contourne-2, neuf (même saut que Ga) : la grille saute de 70 à 100 px ; à l'écran 84, la rangée du bas passe sous le panneau. Acceptation : « La grille reste en place quand la consigne change. »
- contourne-1, voisin de T12-62 et T12-18 : « Rellenar todo » caché sous le panneau, il faut « Llévame » pour le trouver. Acceptation : « Le bouton que la consigne nomme est visible sans le chercher. »
- contourne-2, déjà connu T12-09 (voisin T12-58 ; renvoi corrigé, le brouillon disait T12-58) : après les 4 notes de la mesure 2, la consigne ne change pas ; il faut deviner « Copiar ». Acceptation : « Dès que ma mesure est faite, la consigne me dit de la copier. »
- finition, déjà connu T12-40 : piste « Acid 303 » dans un projet Reggaetón. Acceptation : « Les pistes de mon style ont des noms que je comprends. »
- finition, déjà connu T12-11 : « Tu resultado ya se ha escuchado. Ahora escucha el ejemplo… » reste après l'exemple. Acceptation : « Quand l'exemple a fini de jouer, l'étape se valide toute seule. »
- finition, neuf (voisin de T12-66) : « Escucha la caja con el bombo » alors qu'aucune caisse claire n'est posée ; le panneau est vide. Acceptation : « Le tuto ne me fait écouter que ce qui est posé. »
- finition, neuf : retour vers l'accueil sans confirmation ; « Continuar » reprend bien l'étape (bon point). Acceptation : « Avant de quitter le tuto, on me demande si je suis sûr. »
- finition, neuf : double fraction « Paso 2/2 · 1/2 » (écran 33). Acceptation : « Je vois un seul compteur d'étapes clair. »
- finition, neuf : 11 boutons « Añadir » sans compteur de ce qui reste (écran 140). Acceptation : « Je vois combien d'éléments il me reste à ajouter. »

Textes faux (langue) : « Simple » au lieu de « Fácil » (écran 2) ; « reguetón » au lieu de « Reggaetón » ; « timbales » au lieu de « Rim » ; « la Intro al final » au lieu de « Fin ».

Incidents banc : BrokenPipe causé par son propre « | head » (T12-47) ; consigne du chapitre 6 et première ligne au geste 122 absentes de la sortie texte (T12-48) ; export M4A à 100 % pendant environ 40 s (T12-49) ; outils hors human-act (T12-47).

## Gc : en (police 130 %), niveau 1, simple, tuto-facile (pop)

Buts : chap1 oui, chap3 oui (tout sauf le chapitre 15), bravo non. Résultat partiel : 39 étapes, 14 chapitres entiers sur 15. Premier son au geste 9, premier partage au geste 171 ; 24 touchers à vide, 2 retours, 0 gel. Abandon à l'écran 238 : l'export ne se valide pas après 5 partages.

Promesses : P055 tenue, avec Acid 303 et des accords « Hoover ». P059 tenue, sauf au chapitre 8 (écrans 111 à 113) et à l'export. P061 pas vue.

Hésitations : écran 3, Pop tout en bas de 36 styles, 5 glissés ; écran 142, consigne de 11 éléments coupée en « … », boutons Add sous le panneau ; écran 160, quelle frappe de Snare tenir, aucune case marquée.

Défauts :
- grave (mission impossible, geste 238, P061, `banc?: fichier`), neuf (même défaut que Ga et Gb) : 5 partages réussis, l'étape reste « Your turn », « 1 step left ». Acceptation : « J'exporte et je partage mon morceau une fois : l'étape se coche et je vois Bravo. »
- contourne-3 (P059), déjà connu T12-09 (et T12-06 ; renvoi corrigé, le brouillon disait T12-58) : 4 notes posées dans la mesure 2 ; la sous-étape « Copy to the next bars » n'apparaît qu'en rouvrant le panneau. Acceptation : « Dès que ma mesure est faite, la consigne me dit de la copier. »
- contourne-2, déjà connu T12-65 (et T12-13) : Chords à −4 ne valide pas, sans message ni cercle ; seul −1 pile valide. Acceptation : « Au Mix, toute baisse franche du bon curseur valide l'étape. »
- contourne-1, neuf (voisin de T12-66) : la liste « Still to add » demande « End », qui n'existe pas ; c'est « Intro » qui valide. Acceptation : « La liste ne me demande que des parties que je peux ajouter, sous leur vrai nom. »
- finition, neuf : « Well done, you did it! » avec juste dessous « This chapter is not finished: step 3 is left ». Acceptation : « Je ne vois Bravo que quand le chapitre est vraiment fini. »
- finition, neuf (voisin de T12-63) : en police 130 %, le titre du chapitre manque et la consigne est coupée (écrans 11, 35, 42, 163). Acceptation : « En grande police, je lis le titre et toute la consigne. »
- finition, neuf (même famille que le saut de grille de Ga et Gb) : une rangée de pastilles pousse le bas de la grille d'accords sous le panneau. Acceptation : « Je vois toute la grille d'accords au-dessus du panneau. »
- finition, neuf (T12-66 : n'annoncer que ce qui existe) : la consigne dit que la mélodie monte, or G♯4 G♯4 F♯4 E4 puis B4 descend d'abord. Acceptation : « Ce que le tuto dit de la mélodie correspond à ce que j'entends. »
- finition, déjà connu T12-11 : ancien texte resté (écran 53 ; écran 184, « Drag the circled slider down » sur la carte « chapitre fini »). Acceptation : « Quand une étape est finie, son ancienne consigne disparaît. »
- finition, déjà connu T12-27 : « + Track » coupé au bord droit. Acceptation : « Le bouton + Piste est entier, même en grande police. »
- finition, neuf : la consigne de 11 éléments est coupée en « … » et les boutons Add passent sous le panneau (écran 142). Acceptation : « Je lis toute la liste et je vois les boutons Ajouter. »

Textes faux (langue) : « piano » au lieu de « Hoover » (écran 54) ; « End » au lieu de « Intro » (écran 154).

Incidents banc : outils hors human-act (T12-47) ; export figé à 100 % de 1 à 3 minutes à chaque partage (T12-49).

## Ha : de, niveau 2, simple, tuto-facile (house)

Buts : chap1 oui, chap3 oui, bravo non. Résultat partiel : 35 étapes, 11 chapitres entiers sur 15. Premier son au geste 12, aucun partage ; 39 touchers à vide, 3 retours, 0 gel. Pas d'abandon : budget fini au chapitre 12 (écran 220).

Promesses : P055 non tenue : le texte dit « rien à régler », mais au chapitre 1 l'appli demande « Kit House laden (2 MB) ». P059 tenue, sauf la fin du chapitre 4. P060 pas vue (fin du tuto pas atteinte).

Hésitations : écran 27, deux consignes en même temps (grille « Noch 4 gestrichelte Kästchen » et tuto « Auf 2 Takte umstellen ») ; écran 112, « Schreib Takt 4 » alors que seule la mesure 1 existe ; écran 134, les accords en pointillé ne montrent que la note du haut.

Défauts :
- contourne-6, déjà connu T12-06 (aggravé, voisin T12-09 ; renvoi corrigé, le brouillon disait T12-58) : la consigne dit « Schreib Takt 4 » alors que seule la mesure 1 existe ; « Zeig's mir » rejoue la mesure 1 ; il faut un 2e « Kopieren » trouvé au hasard. Acceptation : « La consigne me dit de copier quand il le faut, et ne parle que de mesures qui existent. »
- contourne-5, neuf (voisin de Ga et Gb ce tour) : après le mauvais style (Trance), le retour ramène à l'accueil ; 5 gestes pour revenir au choix du style. Acceptation : « Si je me trompe de style, ← me ramène à la liste des styles. »
- contourne-2, neuf : le bouton « Hier tippen » se voit sur l'image mais manque dans la liste lue de l'écran ; trouvé par hasard (à vérifier au tri : peut-être la sortie texte du banc, T12-48). Acceptation : « Le bouton pour aller à la mesure suivante a un nom et je le trouve sans chercher. »
- finition (P055), neuf : au chapitre 1, l'appli demande de charger le kit House (2 MB) ou « Später », sans confirmation après. Acceptation : « Quand le tuto dit que tout est prêt, je n'ai rien à charger. »
- finition, neuf : juste après le choix de House, un message parle encore du tuto Trance. Acceptation : « Après mon choix de style, on ne me parle que de ce style. »
- finition (P059), déjà connu T12-11 : à la fin du chapitre 4, la vieille consigne reste et « Weiter » saute au chapitre 5 sans Bravo. Acceptation : « Chaque chapitre finit par Bravo, sans vieux message en dessous. »
- finition, déjà connu T12-06 : la consigne demande encore de créer la piste Mélodie déjà créée. Acceptation : « La consigne suit l'étape où je suis. »
- finition, neuf : « Becken im Drop » repasse de 2/2 à 1/2 et demande le Drop 2, sans dire pourquoi. Acceptation : « Le compteur ne recule pas, ou on me dit pourquoi. »
- finition, neuf : 24 hi-hats à poser une à une (écrans 61 à 86). Acceptation : « Je pose une rangée de hi-hats en un ou deux gestes. »
- finition, neuf (Hoover/piano déjà vu en Gc ce tour) : noms de notes mélangés (« A♯3 », « H2 », ailleurs B et E♭) ; la piste « Akkorde Hoover » s'appelle « Das Piano » dans le chapitre. Acceptation : « Les notes et les pistes portent un seul nom partout. »

Textes faux (langue) : « Das Kit ist das von House » (écran 26) ; « Loop von 2 Takte » (écran 40) ; « eins zwischen jeder Kick » (écran 55) ; « Dein Ergebnis ist gehört » (écran 99) ; deux descriptions de Dorisch (écran 21) ; « zur… » coupé dans le panneau (écran 117).

Incidents banc : BrokenPipe causé par son propre « | head » (T12-47) ; outils hors human-act (cat, Read des images, grep) (T12-47).

## Hb : ja, niveau 2, pro puis simple, tuto-facile (synthwave)

Buts : chap1 oui, chap3 oui, bravo non. Résultat partiel : 38 étapes, 14 chapitres entiers sur 15. Premier son au geste 13, premier partage au geste 154 ; 18 touchers à vide, 1 retour, 0 gel. Abandon à l'écran 188 : l'étape finale reste « あなたの番 » après 3 partages.

Promesses : P063 tenue, mais en Pro on n'a que le tuto Pro ; le Facile oblige à passer toute l'appli en Simple. P059 tenue. P061 pas vue.

Hésitations : écran 11, le tuto Facile introuvable en Pro, seul « シンプルに戻る » ; écran 97, la carte dit encore « 2小節目の5音を書こう » après les 5 notes ; écran 141, aucune case en pointillé pour les toms, cases 10-11-12 devinées.

Défauts :
- grave (mission impossible, geste 186, P061, `banc?: fichier`), neuf (déjà vu en Ga, Gb et Gc ce tour) : 3 partages réussis (M4A et WAV, 3 applis), l'étape reste « あなたの番 », « 残り 1 ステップ » renvoie à la même étape. Acceptation : « J'exporte et je partage mon morceau une fois : l'étape se coche et je vois Bravo. »
- contourne-2 (P063), neuf : en Pro, seule voie vers le tuto Facile : « シンプルに戻る », qui passe toute l'appli en Simple. Acceptation : « Je choisis le niveau du tuto sans changer le mode de toute l'appli. »
- contourne-2, déjà connu T12-09 (voisin T12-58 ; renvoi corrigé, le brouillon disait T12-58) : après les 5 notes de la mesure 2, la carte garde la même consigne ; seule une petite aide parle de « コピー ». Acceptation : « Dès que ma mesure est faite, la consigne me dit de la copier. »
- contourne-2, déjà connu T12-65 (et T12-06) : au Mix, après « コード » à −1, la consigne reste sur « コード », aucun cercle, « メロディ » caché à droite. Acceptation : « Au Mix, le curseur à bouger est entouré et visible, et la consigne passe au suivant dès que c'est bon. »
- finition, neuf (vu aussi en Hc) : en mesure 2, la grille du piano dézoome d'un coup ; lignes d'environ 8 px, notes minuscules à viser. Acceptation : « Les lignes de notes restent assez grandes pour mon doigt. »
- finition, neuf (déjà vu en Gc ce tour) : la liste restante finit par « エンディング », qui n'existe pas dans « 追加 » ; c'est « イントロ » qui valide. Acceptation : « La liste ne me demande que des parties que je peux ajouter, sous leur vrai nom. »
- finition (P059), déjà connu T12-11 : « 完了 » mais la vieille consigne reste (écrans 58 et 160). Acceptation : « Quand une étape est finie, son ancienne consigne disparaît. »
- finition, neuf : tuto neuf, mais les chapitres 4 à 9 sont déjà notés en partie faits (1/5, 1/3, 5/6…). Acceptation : « Un tuto que je commence a tous ses chapitres à zéro. »
- finition, déjà connu T12-27 : « かんたん » coupé en « かん / たん » (écrans 63, 78, 86, 141) ; chapitres 5 et 6 passent de « ステップ 2/3 » à « 完了 ». Acceptation : « L'en-tête tient sur une ligne et compte juste les étapes. »
- finition (`banc?: son`), déjà connu T12-05 (renvoi corrigé, le brouillon disait T12-77) : volume annoncé −13,7 avant l'export, le fichier fini dit −17,5 LUFS. Acceptation : « Le volume annoncé est le même avant et après l'export, en mots simples. »

Textes faux (langue) : « シンセウェーブ » au lieu de « シンセウェイヴ » (écran 10) ; « お手本 » au lieu de « 例 » (écran 56) ; « かんたん » au lieu de « シンプル » (écran 13).

Incidents banc : export M4A à 100 % environ 40 s, WAV plus de 2 min (T12-49) ; BrokenPipe causé par son propre « | head » (T12-47) ; outils hors human-act (sed, grep, Read des images) (T12-47).

## Hc : ar, niveau 0, simple, tuto-facile (disco)

Buts : chap1 oui, chap3 oui, bravo non. Résultat partiel : 35 étapes, 12 chapitres entiers sur 13. Premier son au geste 14, premier partage au geste 185 ; 39 touchers à vide, 2 retours, 0 gel. Abandon à l'écran 222 : 3 partages, l'étape « شارك مقطوعتك » jamais validée.

Promesses : P055 tenue (kit Disco déjà chargé). P059 tenue, sauf les étapes d'écoute, qui passent sans message. P061 pas vue.

Hésitations : écran 7, retour à l'accueil après le mauvais style (Amapiano), « أتعلّم » caché sous « ↓ 6 أخرى » (voisin de T12-16) ; écran 85, lignes de notes très fines, notes pointillées sans nom en texte ; écran 201, le chapitre 13 reste « الخطوة 1/1 » après le partage.

Défauts :
- grave (mission impossible, geste 200, P061, `banc?: fichier`), neuf (déjà vu en Ga, Gb et Gc ce tour) : partagé vers WhatsApp deux fois et en WAV vers Files, l'étape reste « الخطوة 1/1 ». Acceptation : « J'exporte et je partage mon morceau une fois : l'étape se coche et je vois Bravo. »
- contourne-4, neuf (voisin de Gb ce tour) : ← depuis le tuto Amapiano ramène à l'accueil, sans dire que le cours reste ouvert dans « مشروعي 1 ». Acceptation : « Si je me trompe de style, ← me ramène à la liste des styles. »
- contourne-2, neuf (vu aussi en Hb) : lignes de notes d'environ 8 px ; un premier toucher pose une mauvaise note (basse, accords, cordes). Acceptation : « Les lignes de notes restent assez grandes pour mon doigt. »
- contourne-2, neuf : « dans les cases 12, 16 », mais la grille n'a pas de numéros ; il faut compter. Acceptation : « Je vois le numéro des cases que le tuto nomme. »
- contourne-1, neuf (même famille que le pad « timbales » de Gb ce tour) : la consigne dit « كونغا » (conga), la ligne s'appelle « ريم » (Rim). Acceptation : « Le tuto nomme le pad comme il s'appelle dans la grille. »
- contourne-1, neuf (même famille) : la consigne dit « دف » (tambourin), la ligne s'appelle « شيكر » (shaker). Acceptation : « Le tuto nomme le pad comme il s'appelle dans la grille. »
- finition (P059), déjà connu T12-11 (et T12-09 ; renvoi corrigé, le brouillon disait T12-58) : chapitre « تم » mais l'ancien texte reste (écrans 80, 148) ; écran 105, « اضغط النوتات الـ7 » reste alors qu'il faut toucher « نسخ ». Acceptation : « Quand une étape est finie, son ancienne consigne disparaît. »
- finition, neuf (voisin de T12-66) : deux explications contraires du « فاصل » ; celui du chapitre 8 contient kick et basse. Acceptation : « Le tuto explique le break d'une seule façon, et c'est ce que j'entends. »
- finition, déjà connu T12-24 (voisin de T12-79 ; renvoi corrigé, le brouillon disait T12-77) : mots techniques sans explication : LUFS, M4A, WAV, « فيدر », « غروف », « دروب », BPM, ms. Acceptation : « En Mode simple, chaque mot technique est remplacé ou expliqué. »
- finition, déjà connu T12-27 : avec trois pistes, « + المسار » est coupé au bord gauche. Acceptation : « Le bouton + Piste est entier. »

Textes faux (langue) : « الـlog طبل » (écran 6) et « الـDJ » (écran 157), mots non arabes ; « دوري / دوريان / الدوري » et « مينور » pour un même mode (écran 23) ; « الكيك » au lieu de « طبل كبير » (écran 28) ; « في الخانات 16 » au lieu de « في الخانة 16 » (écran 43) ; « بقيت نوتة منقّطة للمس (1) » (écran 141) ; « انسخ إلى المازورات التالية » au lieu de « نسخ » (écran 135) ; « Acid 303 » au lieu de « باص منقور » (écran 191).

Incidents banc : export M4A à 100 % de 20 s à 2 min, WAV environ 150 s (T12-49) ; notes pointillées sans position dans la sortie texte, lues sur les images (T12-48) ; outils hors human-act (Read des images, grep, sed, brouillon hors du dossier du siège) (T12-47).

## Ia : pt-BR, niveau 2, pro, tuto-pro (afrobeats)

Buts : chap1 oui, chap3 oui, bravo non. Résultat partiel : 18 étapes, 6 chapitres entiers sur 16. Premier son au geste 9, aucun partage ; 27 touchers à vide, 1 retour, 0 gel. Abandon écran 220 : au chapitre 7, deux notes de mélodie mal placées, aucune aide pour les enlever, budget presque fini.

Promesses : P056 non tenue : la phrase « Déjà prêt… le kit » n'apparaît jamais ; le tuto dit que le kit du style n'est pas encore là, alors que les badges FX se voient dès l'écran 8. P059 tenue (écrans 21, 91, 127, 134, 191 ; « capítulo concluído » écran 31). P062 tenue : la démo met Lá Maior puis le remet, et ça marche pour la basse (écran 179) ; mais au chapitre 4, étape 3, elle ne montre rien (écran 152).

Hésitations : écran 4, longue liste de styles sans recherche, 3 glissés pour trouver Afrobeats ; écran 33, le tuto demande le Shaker mais l'éditeur ouvre « PASSOS: HI-HAT » ; écran 213, « Faltam tocar 5 notas pontilhadas » et « Eu faço » ne fait rien.

Défauts :
- grave (mission impossible, P062), neuf : au chapitre 7, « Eu faço » pour les 9 notes de mélodie laisse le panneau replié avec « 0 nota » ; une note mal placée ne donne aucun message et ne s'enlève pas d'un toucher. Acceptation : « Quand je touche "Je le fais", les notes se posent, et une note mal placée me le dit et s'enlève d'un toucher. »
- contourne-0, neuf (déjà vu en Gb et Hc ce tour, même famille que les timbales et conga/Rim) : le tuto dit shaker, le rythme va dans Hi-hat ; pareil au chapitre 3 (rim → CAIXA, écran 93) et au chapitre 4 (congas → Rim, écran 116). Shaker et Conga restent vides (écran 148). Acceptation : « Le pad que le tuto nomme est celui qui s'ouvre et qui se remplit. »
- contourne-30 (P059), neuf : condition cachée, il faut aussi adoucir les temps 1, 5, 9, 13, et la consigne ne le dit pas. Acceptation : « La consigne dit toutes les cases à changer, et rien d'autre n'est exigé. »
- contourne-15 (P062), neuf : « Mostre-me » pour Deslocamento da batida sur les congas ne fait rien, et il n'y a pas de compteur « Faltam ». Acceptation : « "Montre-moi" joue la démo à chaque étape, et je vois ce qui reste à faire. »
- contourne-3, neuf (déjà vu en Ga, Gb et Gc ce tour) : en mode Intensidade, la grille saute et rétrécit, le toucher suivant tombe sur une autre case. Acceptation : « La grille reste en place pendant que je touche les cases. »
- contourne-2, neuf (voisin T12-58) : le coup doux sur « e do 4 » n'est voulu qu'en mesure 2, la consigne ne le dit pas ; au rim, la case 14 en plus en mesure 2 sans explication (écran 96). Acceptation : « La consigne dit dans quelle mesure poser chaque coup. »
- contourne-2, neuf : un glissé de 22 px donne +3 puis +4 ms, sans bouton + ou −, 3 essais. Acceptation : « Je règle le décalage à la milliseconde près sans m'y reprendre. »
- contourne-1, neuf : toucher « Preencher » ne fait rien, seul « tudo » marche ; ce sont deux textes séparés, pas un bouton. Acceptation : « Tout le bouton "Remplir tout" réagit au toucher. »
- finition, neuf (déjà vu en Gb ce tour) : retour du tuto à l'accueil sans question ; « Continuar Pro » reprend au même endroit. Acceptation : « Quitter le tuto en plein chapitre me demande confirmation. »
- finition, déjà connu T12-15 : étape validée sans « Copiar » ; l'étape suivante parle de « Copiar nos próximos compassos » alors que le bouton dit « Copiar ». Acceptation : « La consigne reprend le nom exact du bouton. »

Textes faux (langue) : « com diferença de 2 » (écran 12) ; « Tom da música: nenhuma » (écran 28) ; « nas casas compasso 2: 15 » (écran 88) ; « nas casas 5, 13 » (écran 108) ; « Etapa 1/2 · 1/2 », double fraction déjà vue en Gb (écran 75).

Incidents banc : grep et sed dans Bash sur les sorties de human-act (T12-47) ; une image demandée par « regarde image » mais pas ouverte.

## Ib : it, niveau 3, pro, tuto-pro (trance)

Buts : chap1 oui, chap3 oui, bravo non. Résultat partiel : 46 étapes, 13 chapitres entiers sur 14. Premier son au geste 6, aucun partage noté ; 25 touchers à vide, 1 toucher désactivé, 2 retours, 0 gel. Abandon écran 221 : export coincé à 100 % (3 essais), la dernière étape du chapitre 14 ne se valide jamais.

Promesses : P059 tenue (écran 13). P058 tenue : accords en triades, Copia donne 144 notes, chapitre fini écran 80. P056 non tenue : le master montre « Effetti Nessuno » (écran 194), pas d'OTT ; pas de pad « Ride », il s'appelle « Piatto ».

Hésitations : écran 94, le detune cherché dans « Suono » au lieu de « Regola il suono (filtro, inviluppo…) » ; écran 182, quel fader baisser, rien d'entouré ; écran 79, « Copia sulle battute successive » alors que le bouton dit seulement « Copia ».

Défauts :
- grave (mission impossible), déjà connu T12-49 (voisin du chapitre final neuf de G et H), banc? : fichier : « Creazione del suono · 100% » plus de 150 s, l'étape ne se valide pas, pas de Bravo. Acceptation : « L'export finit en quelques secondes et le tuto me dit Bravo. »
- contourne-4, déjà connu T12-65 : baisser Accordi ne change pas la consigne et rien n'est entouré ; l'étape ne se valide qu'en baissant Melodia. Acceptation : « Le fader à baisser est entouré, et c'est celui que la consigne nomme. »
- contourne-2 (P058), neuf (déjà vu en Ga, Gb et Gc ce tour) : la grille Accordi saute d'environ 100 px après le premier toucher. Acceptation : « La grille reste en place pendant que je pose mes accords. »
- contourne-1, déjà connu T12-11 : « Fatto » sans bouton vers le chapitre suivant, l'ancien texte reste ; « Passo 1/2 · 1/2 » écran 55. Acceptation : « À la fin d'un chapitre, un bouton m'emmène au suivant. »
- contourne-1, déjà connu T12-18 (voisin T12-62 ; renvoi corrigé, le brouillon disait T12-62) : la carte du tuto dépliée cache les réglages Spessore. Acceptation : « La carte du tuto ne cache jamais le réglage qu'elle me demande. »
- finition (P056), neuf : pas d'OTT sur le master comme promis. Acceptation : « L'effet promis sur le master est bien là. »
- finition, neuf : la Timeline montre 8 mesures partout (Build-up 4) et l'onglet est grisé ; corrigé à l'étape suivante. Acceptation : « La Timeline montre la bonne longueur de chaque partie dès que je l'ouvre. »
- finition, déjà connu T12-66 : l'étape 1 dit « pompa già messa », l'étape 2 demande de l'ajouter, et Mix montre « Effetti presenti 0 su 8 ». Acceptation : « Le tuto n'annonce comme déjà là que ce qui existe. »
- finition, déjà connu T12-40 : piste « Acid 303 » inattendue. Acceptation : « Je ne vois que les pistes de mon style. »
- finition, déjà connu T12-11 et T12-14 : l'étape d'écoute se valide tout de suite ; « Ora ascolta l'esempio » reste après la coche (écran 107) ; « Annulla » est actif juste après l'écoute (écran 7). Acceptation : « Écouter l'exemple ne change pas mon projet, et le message disparaît une fois l'étape faite. »

Textes faux (langue) : « ride » alors que le pad s'appelle Piatto (écran 21) ; « Copia sulle battute successive » alors que le bouton dit Copia (écran 79, T12-15) ; « Regola il suono della traccia » (écran 94) ; « pad del piatto (crash) » (écran 160).

Notes : bon point, Minore est entouré après le mauvais choix Dorica. Retour en plein chapitre sans confirmation, « Continua Pro » reprend au bon endroit. « Imparo » caché sous « ↓ 4 altri » (T12-16).

Incidents banc : export coincé à 100 % aux gestes 203, 210 et 216 (60, 60 et 150 s ; T12-49) ; Read sur les images, sorties copiées dans un brouillon puis grep, sed, head (T12-47).

## Ic : ko, niveau 3, pro, tuto-pro (dnb)

Buts : chap1 oui, chap3 non, bravo non. Résultat partiel : 7 étapes, 2 chapitres entiers sur 17. Premier son au geste 15, aucun partage ; 3 touchers à vide, 3 retours (2 tout de suite), 0 gel. Fin : clos par le banc au geste 63, « rien ne change (5 écrans identiques) ». Au tour 15, Ca (coréen, tuto-pro) a été clos de la même façon au geste 53.

Promesses : P056 tenue (kit « 킷: Drum & bass », badges FX, pads G/D ; compresseur de bus pas vérifié). P059 tenue (écrans 22 et 31). P062 tenue, mais la démo remet ensuite la tonalité à « 없음 » sans le dire.

Hésitations : écran 28, après « 보여 주세요 » la tonalité est revenue à 없음 ; écran 40, seulement « 2마디 · 2칸 → », la carte repliée dit « 예시를 듣지 않고 건너뛰었어요 » ; écran 51, notes fantômes à 35 %.

Défauts :
- grave (mission impossible), neuf (déjà vu au tour 15 en Ca, alors noté finition ; même scène au tour 12), banc? : gel : le ✕ à 534,209 ne ferme pas le panneau « 히트 8 » (celui de « 히트 3 » était à 503,209) ; le banc clôt le siège. Acceptation : « Le ✕ du panneau des coups est toujours au même endroit et le ferme du premier coup. »
- contourne-6, neuf (déjà vu en Ga ce tour) : ← depuis la liste des styles, après 간단 touché par erreur, ouvre le studio d'un autre projet en mode 간단 ; 6 gestes pour revenir. Acceptation : « ← depuis la liste des styles me ramène à l'écran d'avant, sans ouvrir un autre projet. »
- contourne-10, déjà connu T12-10 : notes fantômes posées à 100 % ; l'appui long puis « 부드럽게 » n'est expliqué qu'après et donne 20 %, pas 35 %. Acceptation : « Le tuto me dit comment poser une note fantôme avant de me la demander, et la valeur obtenue est celle demandée. »
- contourne-2 (P059), déjà connu T12-13 : un mauvais tempo (140) ne donne aucun message. Acceptation : « Si je règle le mauvais tempo, le tuto me dit lequel mettre. »
- finition (P062), neuf (voisin T12-17) : la démo met F 마이너 puis remet 없음 sans message. Acceptation : « Après la démo, la tonalité montrée reste en place ou on me dit de la régler. »
- finition, déjà connu T12-08 : la carte repliée ne montre que « exemple sauté ». Acceptation : « La carte repliée me dit ce que j'ai à faire maintenant. »
- finition, déjà connu T12-14 : « 예시 듣기 » active « 실행 취소 » et renomme « 스튜디오 킥 » en « 킥 ». Acceptation : « Écouter l'exemple ne change rien à mon projet. »
- finition, neuf : la liste des styles ne rappelle pas le niveau choisi (écrans 5 et 13 identiques). Acceptation : « Je vois quel niveau j'ai choisi quand je reviens à la liste des styles. »

Textes faux (langue) : « two-step » au lieu de « 투스텝 » (écran 37, déjà vu aux tours 12 et 15, famille T12-26) ; « 계속 프로 내 프로젝트 1 1마디 루프 » ne nomme pas le tuto en cours (écran 35).

Incidents banc : siège clos au geste 63 (« rien ne change (5 écrans identiques) »), puis tout geste refusé ; même clôture qu'au tour 15 pour Ca (geste 53).

## Ja : fr, niveau 4 (producteur pressé), pro, tuto-pro (hard techno)

Buts : chap1 oui, chap3 oui (« Fait » écran 122), bravo non. Résultat partiel : 40 étapes, 11 chapitres entiers sur 14, sans Bravo. Premier son au geste 119, aucun partage ; 15 touchers à vide, 2 retours (1 immédiat), 0 gel, aucun plantage. Fin : budget de 250 gestes épuisé après « Les effets · Fait » (chapitre 11, écran 234).

Promesses : P056 pas vue telle quelle : la phrase sur le drum and bass n'apparaît pas, mais l'équivalent est là (pads « Kick dur FX », « Rumble FX », « Rim FX » ; écran 30, « Déjà prêt : le kick dur… »). P059 tenue (écrans 24, 28, 34, 154, 186, 218). P061 pas vue (budget fini avant).

Hésitations : écran 60, pas de « Remplir » visible en vue 2 mesures, donc 24 charleys posés un par un ; écran 150, l'ambiance « Distorsion » n'est pas acceptée ; écran 222, « Coupure » est caché sous « Filtre (balayage) ».

Défauts :
- contourne-4, neuf : après avoir touché Simple par erreur, ← rouvre le studio en Simple ; le mode a changé sans prévenir. Acceptation : « Changer de mode me demande confirmation, et ← me ramène dans le mode où j'étais. »
- contourne-2 (P059), déjà connu T12-11 : chapitres 3 et 6, « Fait » s'affiche, mais l'ancien texte reste et il n'y a pas de bouton « Chapitre suivant ». Acceptation : « À la fin d'un chapitre, un bouton m'emmène au suivant et l'ancien message s'en va. »
- contourne-4, déjà connu T12-66 : l'ambiance Distorsion donne « Effets en place : 0 sur 8 » ; il faut passer par « Ajouter un effet ». Acceptation : « L'ambiance que je choisis pose ses effets, et le compteur les montre. »
- contourne-6, déjà connu T12-62 : « Coupure » n'est pas dans « Ce qui bouge », la courbe se dessine sous le panneau du tuto, et l'étape ne passe qu'avec « Par partie ». Acceptation : « Le réglage que la consigne nomme est dans la liste, et je dessine sa courbe sans que le panneau la cache. »
- finition, neuf : le texte annonce 120 BPM alors que le tempo affiche 160 (écran 19). Acceptation : « Le tempo que le tuto annonce est celui du projet. »
- finition (P056), déjà connu T12-14 : « Suivant » renomme le pad « Kick dur FX » en « Kick FX » et allume Annuler. Acceptation : « Avancer dans le tuto ne change rien à mon projet. »
- finition, neuf (déjà vu en G et I ce tour) : la grille remonte d'environ 70 px quand « Mesure 2 · N cases → » disparaît. Acceptation : « La grille reste en place quand une ligne d'aide apparaît ou disparaît. »
- finition, neuf : les points du ride tombent aussi sur les temps 2, 3 et 4, et le pad s'appelle « Cymbale » (écran 103). Acceptation : « Les cases montrées sont celles que la consigne demande, sur le pad qu'elle nomme. »
- finition, neuf : la phrase du tuto chevauche la légende Intro/Drop (écrans 164 et 167). Acceptation : « Aucun texte du tuto ne passe sur la légende de la courbe. »
- finition, neuf : seuls 11 chapitres se voient, les chapitres 12 à 14 demandent un défilement sans indice ; compteurs « Étape 1/8 · 1/2 » (double fraction déjà vue en Gb et Ia). Acceptation : « Je vois qu'il y a d'autres chapitres plus bas, et le compteur d'étapes se lit d'un coup d'œil. »

Textes faux (fr) : « 120 BPM » (écran 19) ; « Cymbale » au lieu de Ride (écran 103) ; « Dedans : Charley, Accords » alors que la piste est Hoover (écran 181) ; « Acid 303 » au lieu de Rumble (écran 220).

Incidents banc : lecture de screen-127, 129, 135 et 139.png par le chemin « regarde image » (T12-47).

## Jb : hi, niveau 3, pro, tuto-pro (trap)

Buts : chap1 oui, chap3 oui, bravo non. Résultat partiel : 38 étapes, 15 chapitres entiers sur 16, sans Bravo. Premier son au geste 9 ; 7 touchers à vide, 1 toucher sur un bouton grisé, 7 retours (4 immédiats), 0 gel. Pas d'abandon : le siège joue jusqu'au chapitre final, qui ne se valide pas.

Promesses : P056 tenue (badge FX, sans nom de vendeur). P059 tenue (écrans 14, 25, 42). P060 non vue : pas de Bravo à l'écran 230, l'étape d'export ne se valide jamais.

Hésitations : écran 3, « मैं सीख रहा हूँ » caché sous « ↓ 4 और » (T12-16) ; écran 8, longue liste de styles sans recherche, 3 glissés ; écran 114, notes pointillées de la 808 (F2) difficiles à voir.

Défauts :
- grave (mission impossible, P060, `banc?: fichier`), neuf (le même chapitre final qu'en G, H et I) : chapitre 16, écran 230. Le tuto dit qu'il reste une étape (l'export) et ne compte pas les étapes sautées aux chapitres 4, 5 et 7. L'export ne valide jamais l'étape, alors que le fichier est enregistré. Acceptation : « Quand mon export est fini, le dernier chapitre se valide, et la fin me dit tout ce qui reste, étapes sautées comprises. »
- contourne-2, neuf : le roll ×2↗ sur les cases 15 et 16 se voit, mais l'étape n'est pas validée, et « मुझे दिखाओ » n'aide pas. Acceptation : « Le roll que la consigne demande valide l'étape dès qu'il est posé. »
- contourne-2, neuf : chapitre 5, le bouton guide de la 808 ne fait rien, « और नीचे ↓ » fait défiler toute la page, et « मैं करूँगा » pose 0 note. Acceptation : « "Je le fais" pose les notes de la 808, et la flèche fait défiler la grille. »
- contourne-2, neuf : chapitre 7, mélodie ; la grille montre G6 à F5, et l'indice « और ऊपर ↑ » pointe du mauvais côté. Acceptation : « La grille s'ouvre sur les notes à poser, et l'indice pointe vers elles. »
- contourne-2, déjà connu T12-66 : « मैं करूँगा » sur Pump choisit « क्रंची », et « लगे इफ़ेक्ट्स: 0 / 8 » reste alors que la case est cochée. Acceptation : « "Je le fais" pose l'effet que la consigne nomme, et le compteur le montre. »
- contourne-2, déjà connu T12-18 : les parties C et D sont cachées sous la carte du tuto (la 2e ligne de la grille aussi, écran 85). Acceptation : « La carte du tuto ne cache jamais ce qu'elle me demande de toucher. »
- finition (P059), neuf (voisin T12-11) : « शाबाश, हो गया! » s'affiche en même temps que « étape sautée », et l'avis de saut cache la consigne suivante derrière « आगे पढ़ो ». Acceptation : « Une étape sautée n'est pas félicitée, et la consigne suivante se lit sans rien déplier. »
- finition, déjà connu T12-17 (et T12-13) : l'en-tête reste « F · मेजर » après le choix de माइनर ; rien ne dit quoi faire après le mauvais choix. Acceptation : « L'en-tête suit la tonalité que je choisis, et un mauvais choix me dit lequel prendre. »
- finition, neuf : le texte dit que la partie fait 32 mesures, le schéma en montre 30. Acceptation : « La longueur annoncée est celle du schéma. »
- finition, déjà connu T12-40 : piste « Acid 303 » dans un projet trap ; les faders du Mix n'ont pas de nom (à trier : peut-être neuf). Acceptation : « Je ne vois que les pistes de mon style, chacune nommée sous son fader. »

Textes faux (hi) : « ये लो » au lieu de लो-एंड ; « चोट » au lieu de हिट ; « Outro » au lieu de आउट्रो ; आपका et तुम्हारा mélangés.

Incidents banc : export figé à 100 % aux gestes 223 (65 s), 226 (25 s) et 234 (60 s), alors que le .m4a est enregistré (écran 231) (T12-49).

## Jc : en, niveau 4, pro, tuto-pro (dubstep)

Buts : chap1 oui, chap3 oui, bravo non. Résultat partiel : 48 étapes, 15 chapitres entiers sur 17, sans Bravo. Premier son au geste 7 ; 17 touchers à vide, 3 retours, 0 gel. Abandon écran 238 : « Almost done! 2 steps left » (la courbe du chapitre 14 et le partage du chapitre 17).

Promesses : P056 tenue (voir quand même le défaut Kick FX). P059 tenue (chapitres 1 à 16). P061 non vue : « Almost done! 2 steps left ».

Hésitations : écran 3, « I'm learning » caché sous « ↓ 4 more » (T12-16) ; écran 16, pas de pastille de tonalité, « A ▾ » est « Part to edit » ; écran 201, la zone de dessin de la courbe est sous le panneau.

Défauts :
- grave (mission impossible, P061), déjà connu T12-62 : chapitre 14, automation de Cutoff sur Chords. La zone de dessin est cachée sous le panneau ; faire défiler la remet à zéro ; « Show me » ne montre que le choix ; « I'll do it » ne fait rien. Acceptation : « Je dessine la courbe demandée sans que le panneau la cache, et "Je le fais" la dessine pour moi. »
- contourne-2, déjà connu T12-10 : les 16 coups sont à adoucir un par un (environ 48 gestes) ; l'étape finit sautée. Acceptation : « Le tuto me dit avant comment adoucir les coups, ou me laisse les adoucir d'un coup. »
- contourne-3, neuf (voisin T12-58, comme Ia) : la consigne ne dit pas que la mesure 2 est aussi demandée. Acceptation : « La consigne dit dans quelle mesure poser chaque coup. »
- contourne-1, déjà connu T12-08 : la consigne est cachée derrière « Read on ». Acceptation : « La carte repliée me dit ce que j'ai à faire maintenant. »
- contourne-2, neuf : fermer la feuille de la réverbe perd le fil du tuto. Acceptation : « Après avoir fermé une feuille de réglage, le tuto reprend à l'étape où j'étais. »
- finition (P059), neuf (voisin T12-11, comme Jb) : « Well done » s'affiche à côté de « Step skipped… still to do ». Acceptation : « Une étape sautée n'est pas félicitée. »
- finition, déjà connu T12-13 : un mauvais tempo (174 au lieu de 140) ne donne aucun message. Acceptation : « Si je règle le mauvais tempo, le tuto me dit lequel mettre. »
- finition, neuf : le nom de piste passe de Bass Wobble à Bass Synth ; « by at least 15 » sans unité. Acceptation : « Une piste garde son nom, et chaque nombre a son unité. »
- finition, neuf : l'étiquette Energy est cachée derrière les tuiles. Acceptation : « Chaque étiquette se lit en entier. »
- finition (P056), déjà connu T12-66 : Kick FX montre « Effects in place: 0 of 8 ». Acceptation : « Le compteur d'effets montre les effets qui sont là. »

Textes faux (en) : « Bass Synth » au lieu de Bass Wobble ; « by at least 15 » sans unité.

Incidents banc : au geste 218, l'export M4A reste figé à 100 % sur « Then pick the app to send it with. », sans choix d'appli ; l'étape « exporte et partage » ne se valide jamais (le banc sait-il partager ?) (T12-49).
