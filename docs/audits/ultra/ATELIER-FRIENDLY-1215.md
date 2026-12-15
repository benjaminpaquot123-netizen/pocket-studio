# L'atelier « hyper friendly » (2026-12-15)

## Reprise

- Lot ATELIER-FABLE-1215. Temps 1 (ce document) : fini. Temps 2 (code du lot 3, partie modèle) : sur `eq/tour-9-atelier-rangement`, suivi dans `docs/decisions/tour-9-atelier-rangement.md`.
- Ce document reprend le § 3 et les lots 3 à 5 de `docs/audits/ultra/AUDIT-REMIX-1215.md` (branche `eq/audit-remix-1215`, 1c26e1fc). Il ne les remplace pas : il les rend plus simples. Le lot 1 (REMIX-RETOUCHES) n'est pas touché.
- Décisions déjà prises et respectées (`docs/DECISIONS.md`, 2026-12-15) : le mot « bouts » partout ; le choix de piste reste en bas ; « Garder » disparaît au lot 4.
- Lecture seule du code pour ce temps 1 : aucun test lancé, aucune capture faite. Tout ce qui suit est une proposition, pas une preuve.
- Une discussion neuve reprend ici : lire § 4 (les changements), puis § 6 à 8 (les fiches).

Chemins courts : A = `app/src/main/java/com/pocketstudio/app`, M = `project-model/src/main/kotlin/com/pocketstudio/model`, T = `app/src/test/java/com/pocketstudio/app`, MT = `project-model/src/test/kotlin/com/pocketstudio/model`.

## 0. En trois lignes

1. L'atelier du § 3 est juste, mais il montre tout d'un coup : filtres, recherche, cartes, trois cibles, fiche, glisser. Pour un débutant, c'est un tableau de bord d'avion.
2. Version friendly : **un seul geste par écran**. Dans l'atelier : toucher un bout, on l'entend. Le reste n'apparaît que quand on en a besoin.
3. Trois promesses tenues partout : **on entend tout de suite, on peut toujours annuler, on n'est jamais coincé**.

## 1. Ce qui existe : on prend le meilleur, à notre sauce

Demande de Benjamin (2026-12-15) : « Il faut prendre le meilleur de tout ce qui existe et l'améliorer à notre sauce. »

Les trois premières lignes viennent du rapport (sources citées là-bas). Les suivantes sont **de mémoire, non revérifiées aujourd'hui** : à contrôler avant de s'en réclamer.

| Qui | Ce qu'on prend | Notre sauce |
|---|---|---|
| FL Studio Mobile | Un seul rangement de sons, resservi dans tous les projets ; un toucher fait écouter. | Nos bouts ont un nom lisible tout seuls (« Voix · Phrase 3 »), pas « Sample_014 ». |
| BandLab | Les ciseaux coupent tout seuls et posent sur les pads libres. | Chez nous, la séparation et les pads ne sont pas deux îles : le bout reste rangé, relié à sa chanson. |
| Koala Sampler | Tout se glisse ; sur un pad occupé, une question claire. | Le glisser est un bonus : les trois gros boutons font tout, sans geste caché. Et nos bouts ont des noms. |
| GarageBand (grille Live Loops) | Toucher une case, elle joue ; retoucher, elle s'arrête. | Même geste dans l'atelier, dans « Mes bouts » et dans le Live : un seul réflexe à apprendre. |
| Applis de montage vidéo grand public | La flèche « annuler » toujours visible, au même endroit. | Une seule flèche ↶ dans l'atelier, qui défait la dernière action quelle qu'elle soit. |
| Applis de photos et de fichiers | « Supprimé · Annuler » au lieu de « Êtes-vous sûr ? ». | Aucune fenêtre de confirmation dans l'atelier : on agit, puis on peut revenir. |
| Ableton Note | Un écran, une idée ; presque pas de texte. | On garde des mots (principe 5 de `docs/DESIGN.md`), mais des mots de tous les jours. |

Le grincheux : tout le monde a déjà inventé la roue. Nous, on avait inventé la roue carrée qui oublie où elle est garée.

## 2. Ce qui cloche aujourd'hui (les râleries)

Sur le code actuel et sur la maquette du § 3. Humour sur l'appli seulement.

1. **Le jargon.** `CutScreen.kt` affiche « Aimant : Au temps / À la mesure / Libre », « Attaques », « Mesures », « Boucle », « Coupes : ». Une notice de magnétoscope de 1987. Il reste même « Aucune coupe trouvée ici » : le mot « coupe » fait de la résistance après la décision « bouts ».
2. **Trop de choses à l'écran (E1).** Puces de filtre, recherche, cartes repliables, « ⋯ », ↶, ▶, et un dock de trois cibles, le tout dès l'ouverture. Principe 1 : une action principale par écran. Là, il y en a sept qui se battent.
3. **Le geste caché.** « Appui long = glisser » est le seul chemin décrit pour poser un bout sur une case du Live (E3). Un geste invisible, c'est une porte sans poignée.
4. **L'annulation à trous.** Le rapport prévoit « Annuler » après la pose et la suppression. Rien pour renommer, recolorer, remplacer un pad, ni « Mettre à jour aussi ». On annule le mardi et le jeudi, pas les autres jours.
5. **Les culs-de-sac.** Filtre sans résultat : rien n'est dit. Tous les pads pris : rien n'est dit. Atelier ouvert depuis l'accueil, sans morceau, et on touche « Dans le morceau » : rien n'est dit. Fichier des bouts abîmé : atelier vide, sans explication.
6. **Les tailles.** Tuile de « ~180 × 88 dp » : une hauteur fixe autour d'un texte (interdit, principe 16). À 1,3, « Batterie · Phrase 12 » ne tient pas. Le « ⋯ » de 48 dp collé à une zone « toucher = écouter » : une fois sur trois, on ouvre la fiche en voulant écouter.
7. **L'état vide qui regarde ses chaussures.** « Pas encore de bouts » avec un bouton, c'est poli. Mais l'appli sait couper toute seule (`CutModel.firstCuts`) : qu'elle le fasse.
8. **Le bandeau trop pressé.** 6 secondes pour lire « Voix · Phrase 3 est sur le pad 5 · Annuler · Aller aux pads » à 1,3. C'est un bandeau pour lecteurs de vitesse.
9. **Le pouce oublié.** Les puces de piste sont en haut de l'atelier alors que la découpe les garde en bas (décision Tour 7, pouce). Même chose, deux endroits : principe 20 par terre.
10. **Le bout sans papiers.** Un bout n'a ni nom, ni couleur, ni identité stable (`CutPiece(start, end, loop)`). Impossible de dire « il sert à 2 endroits » à propos de quelqu'un qui n'a pas de nom.

## 3. L'atelier, version hyper friendly

### 3.1 Les mots

Un mot par idée (principe 10). Les mots de l'appli restent (« pad », « morceau », « Live », « bout », « atelier »). Les mots de technicien partent.

| Aujourd'hui | Friendly | Où |
|---|---|---|
| « Coupes : » | « Couper : » | découpe |
| « Un bout » (choix de coupe) | « À la main » | découpe |
| « Attaques » | « Coups » | découpe |
| « Mesures » | « Au rythme » | découpe |
| « Aimant : Au temps / À la mesure / Libre » | Simple : « Coller au rythme » oui / non. Pro : les trois choix restent. | découpe |
| « Boucle » | « En boucle » | découpe, fiche |
| « Aucune coupe trouvée ici » | « Aucun bout trouvé ici » | découpe |
| « Dupliquer » | « Faire une copie » | fiche |
| « Mettre à jour aussi » | « Changer aussi là où il sert » | fiche |
| « Retoucher dans la chanson › » | inchangé (mot simple) | fiche |

Nom tout seul d'un bout : piste + sorte + numéro. « Voix · Phrase 3 », « Batterie · Coup 5 », « Basse · Bout 2 ». La sorte suit la façon de couper : Phrases donne « Phrase », Coups donne « Coup », le reste donne « Bout ». Jamais deux fois le même nom dans une chanson.

### 3.2 E1, l'étagère : un geste, toucher = écouter

Ordre de haut en bas, écran de téléphone droit :

1. En-tête : ← « L'atelier », « 23 bouts · 3 chansons », la flèche ↶. Rien d'autre.
2. Les bouts, les plus récents d'abord, rangés par chanson. Grille de 2 colonnes ; 1 colonne si le texte est à 1,5 ou si l'écran est étroit. Hauteur de tuile libre, 88 dp au moins.
3. En bas, zone du pouce : les puces de piste (seulement celles qui ont des bouts), puis le dock.

La tuile : toucher n'importe où = écouter. Elle passe au vert (vert = joue, principe 15), un trait court d'un bord à l'autre. Retoucher l'arrête. Toucher une autre tuile coupe la première : jamais deux sons en même temps. Le « ⋯ » occupe toute la hauteur de la tuile sur 48 dp de large, séparé par un filet : on ne se trompe plus de cible.

Le dock : tant qu'aucun bout n'a été touché, il dit « Touche un bout pour l'écouter. » Dès qu'un bout a été touché, ce bout est « en main » (cerclé d'orange) et le dock devient : « Voix · Phrase 3 : » avec trois boutons de 72 dp, « Sur un pad », « Dans le morceau », « Dans le Live ». On sait toujours de quel bout on parle.

La recherche n'apparaît qu'à partir de 12 bouts. Les cartes de chanson se replient seulement s'il y a plus d'une chanson.

Le grincheux : avant, l'écran proposait sept choses à un débutant qui voulait juste entendre sa voix. Maintenant il en propose une. C'est comme ranger un garage : on ne gagne rien, sauf qu'on retrouve la voiture.

### 3.3 Ce qu'on voit et ce qu'on entend après chaque action

Principe 18 : après chaque action, une preuve et une suite.

- Poser un bout : on l'entend une fois là où il est arrivé, et un bandeau dit « Voix · Phrase 3 est sur le pad 5 · Annuler · Y aller ».
- Supprimer : la tuile part, bandeau « Bout supprimé · Annuler ».
- Renommer, recolorer : la tuile change sous le doigt, la flèche ↶ s'allume.
- Le bandeau reste 8 secondes, et il reste tant que le doigt est dessus ou que la lecture d'écran parle. Une action neuve le remplace.

### 3.4 Annuler partout

Une seule flèche ↶ dans l'en-tête de l'atelier. Elle défait la dernière action de l'atelier : supprimer, renommer, recolorer, poser, remplacer un pad, « Changer aussi là où il sert ». 20 pas en arrière.

Séparation nette, déjà promise par A7 : « Annuler » dans le morceau ne vide jamais l'atelier ; ↶ dans l'atelier ne touche pas aux notes du morceau, sauf pour retirer le bout qu'on vient d'y poser.

Aucune fenêtre « Êtes-vous sûr ? » dans l'atelier. Une seule exception : supprimer une chanson entière avec ses bouts (W12), parce que les pistes séparées ne reviennent pas d'un clic.

### 3.5 Jamais coincé

| Situation | Ce que l'appli dit et propose |
|---|---|
| Atelier vide, aucune chanson séparée | « Pas encore de bout. Choisis une chanson, je la découpe pour toi. » + « Choisir une chanson » |
| Atelier vide, une chanson déjà séparée | « Ta chanson est prête. » + « Découper pour moi » : 8 bouts de Voix arrivent, déjà nommés |
| Puce de piste sans bout | La puce n'est pas montrée. Si le dernier bout d'une piste part : retour sur « Tout » |
| Tous les pads sont pris | « Tous les pads sont pris. » + « Remplacer le pad 5 » + « Choisir un pad » ; toujours annulable |
| Aucun morceau ouvert | Le bouton dit « Dans un nouveau morceau » et le crée |
| Les pistes de la chanson ne sont plus là | La carte garde son titre et ses bouts, grisés : « Les pistes ne sont plus sur le téléphone. » + « Séparer à nouveau » |
| Le fichier des bouts est abîmé | L'appli reprend toute seule la dernière copie saine. Si elle n'en a pas : « Je n'ai pas pu relire tes bouts. J'ai gardé le fichier de côté. » |
| Plus de place | « Il n'y a plus de place. » + la liste des chansons, la plus lourde en tête, avec le nombre de bouts de chacune |

### 3.6 E2, la fiche

Un geste : changer le nom. Le reste est rangé dessous, du plus doux au plus brutal : couleur (6 pastilles de 48 dp), « Écouter », « En boucle », « Retoucher dans la chanson › », « Faire une copie », les trois cibles, et tout en bas, séparé, « Supprimer » en rouge.

Un nom vide reprend le nom tout seul. Un nom déjà pris reçoit un numéro (« Refrain 2 »). Un nom trop long est coupé à 40 signes. Jamais de message d'erreur pour un nom.

Après « Retoucher dans la chanson », le retour ramène à l'atelier, sur la même tuile, qui clignote une fois.

### 3.7 E3, glisser : un bonus, jamais le seul chemin

Les trois boutons du dock font tout, y compris choisir la case du Live ou la partie du morceau (on y va, la case libre clignote, on touche). Le glisser par appui long reste, pour ceux qui le trouvent. Après le troisième bout posé au bouton, une ligne dit une fois : « Astuce : garde le doigt sur un bout pour le glisser. » Ce n'est pas une fenêtre (principe 21).

### 3.8 Tailles

- Toute cible : 48 dp au moins. Boutons du dock : 72 dp. Puces : 48 dp de haut.
- Aucune hauteur fixe autour d'un texte. Nom de tuile sur 2 lignes au plus, puis « … ».
- À vérifier en capture à 1,0, 1,3 et 1,5, droit et couché (principes 16 et 22).

## 4. Les changements : phrase d'acceptation et test rouge

Chaque ligne : ce que voit l'utilisateur, puis le test qui doit être rouge avant et vert après.

### 4.1 Lot 3, partie modèle (codé dans ce lot)

A1 à A7 du rapport, inchangés. Ajouts du temps 1 :

| Id | Phrase d'acceptation | Test rouge |
|---|---|---|
| A10 | « Deux bouts d'une même chanson n'ont jamais le même nom ; le nom dit la piste et la sorte : "Batterie · Coup 5". » | `MT/CutShelfTest#autoNamesNeverCollide` |
| A11 | « Je supprime un bout par erreur : "Annuler" le remet à sa place, avec son nom et sa couleur. » | `MT/CutShelfTest#removeThenUndoRestores` |
| A12 | « Si le fichier de mes bouts est abîmé, l'appli reprend toute seule la dernière copie saine ; je ne trouve jamais un atelier vide sans explication. » | `MT/CutShelfTest#brokenIndexFallsBackToBackup` |
| A13 | « Je renomme un bout : un nom vide reprend le nom tout seul, un nom trop long est raccourci, un nom déjà pris reçoit un numéro. Jamais d'erreur. » | `MT/CutShelfTest#renameIsForgiving` |
| A14 | « L'atelier montre d'abord ce que je viens de couper. » | `MT/CutShelfTest#recentFirst` |
| A15 | « Je renomme, je recolore ou je retouche un bout : c'est toujours le même bout partout où il sert. » | `MT/CutShelfTest#idSurvivesRenameAndRecut` |
| A16 | « La carte d'une chanson garde son titre et ses bouts, même si ses pistes ne sont plus sur le téléphone. » | `MT/CutShelfTest#songKeepsItsTitle` |

A15 est la brique de W9 (« Il sert à 2 endroits ») : sans identité stable, impossible de compter.

Reste au branchement (pas dans ce lot, fichiers pris) : A2 côté `RhythmViewModel.kt`, A8 (`AppRoot.kt`), A9 (`M/MySounds.kt`), lecture et écriture par `StemBoardRouter.kt`.

### 4.2 Lot 4, ajouts

W1 à W12 du rapport restent. Trois sont précisés, dix s'ajoutent.

| Id | Phrase d'acceptation | Test rouge (sous `T/remix/`) |
|---|---|---|
| W3 précisé | « Je touche une tuile : je l'entends tout de suite et elle passe au vert. Je retouche : elle s'arrête. J'en touche une autre : la première se tait. » | `WorkshopTouchPlaysTest` |
| W10 précisé | « Atelier vide et chanson déjà séparée : je touche "Découper pour moi", 8 bouts nommés arrivent. » | `WorkshopEmptyCutsForMeTest` |
| W12 précisé | « Supprimer une chanson dit combien de bouts partent avec elle, et demande une fois. » | `WorkshopDiskTest` |
| W13 | « Les puces de piste sont en bas, sous le pouce, au même endroit que dans la découpe ; une piste sans bout n'a pas de puce. » | `WorkshopChipsAtThumbTest` |
| W14 | « Avant tout toucher, le bas de l'écran dit "Touche un bout pour l'écouter." Après, il nomme le bout en main et montre les trois cibles. » | `WorkshopDockNamesPieceTest` |
| W15 | « À 1,3 tout se lit sans être coupé ; à 1,5 les bouts passent sur une colonne. Aucun bouton sous 48 dp. » | `WorkshopBigTextTest` |
| W16 | « La flèche ↶ de l'atelier défait ma dernière action, quelle qu'elle soit. » | `WorkshopUndoEverywhereTest` |
| W17 | « Après chaque action, un bandeau dit ce qui s'est passé et propose "Annuler" ; il reste 8 secondes. » | `WorkshopBannerStaysTest` |
| W18 | « Je ne suis jamais coincé : pads tous pris, pas de morceau ouvert, pistes absentes : l'appli propose toujours une suite. » | `WorkshopNoDeadEndTest` |
| W19 | « La découpe parle simplement : "Coller au rythme", "Coups", "Au rythme", "En boucle", "Aucun bout trouvé ici". » Remplace les textes vérifiés par CMA-06 et CMA-14. | `CutPlainWordsTest` |
| W20 | « La recherche n'apparaît que si j'ai 12 bouts ou plus. » | `WorkshopSearchWhenManyTest` |
| W21 | « Le "⋯" d'une tuile ne déclenche jamais l'écoute, et toucher la tuile n'ouvre jamais la fiche. » | `WorkshopTileTwoZonesTest` |
| W22 | « Quand un bout arrive sur un pad, je l'entends une fois. » | `DropPlaysOnceTest` |

### 4.3 Lot 5, ajouts

X1 à X8 du rapport restent. Cinq s'ajoutent.

| Id | Phrase d'acceptation | Test rouge |
|---|---|---|
| X9 | « Tout ce que fait le glisser, un bouton le fait aussi. L'astuce du glisser s'affiche une fois, après mon troisième bout posé. » | `T/remix/DragHintAfterThreeTest` |
| X10 | « Je supprime depuis la fiche : pas de question, un bandeau "Bout supprimé · Annuler". » | `T/remix/PieceSheetDeleteUndoTest` |
| X11 | « La fiche dit "Faire une copie" et "Changer aussi là où il sert". » | `T/remix/PieceSheetPlainWordsTest` |
| X12 | « "Mes bouts" (demi-feuille) montre les mêmes tuiles que l'atelier, avec le même geste : toucher = écouter. » | `T/session/MyPiecesSameTileTest` |
| X13 | « Après "Retoucher dans la chanson", je reviens dans l'atelier sur le même bout, qui clignote une fois. » | `T/remix/RetouchComesBackTest` |

## 5. Ce que le lot 3 (modèle) doit offrir aux lots suivants

Pour que les lots 4 et 5 n'aient rien à inventer :

- `M/CutShelf.kt` : l'étagère (chansons, bouts avec identité, nom, couleur, piste, début, fin, boucle, date), les règles pures (ajouter, renommer, recolorer, supprimer, copier, trier par récent, filtrer par piste), le nom tout seul, l'historique d'annulation, le fichier avec copie de secours.
- `A/remix/CutShelfStore.kt` : le magasin de l'appli (dossier privé à côté de `mysounds`), un flux d'état à observer, la liste des chansons à ne jamais purger.
- `A/remix/StemStore.kt` : la purge épargne toute chanson qui a des bouts.
- `M/SongCuts.kt` : un bout porte nom et couleur (facultatifs, le fichier de projet reste lisible par l'ancienne version).
- `A/remix/CutModel.kt` : nomme à la coupe ; sait recopier ses bouts vers l'étagère.

## 6. Lot 3b ATELIER-BRANCHEMENT (fiche neuve, à ouvrir par le chef)

Le lot 3 du rapport se coupe en deux : le modèle (ce lot), puis le branchement.

- Défauts : A2 côté RVM, A8, A9, et le fil complet « je coupe, c'est rangé » (lecture et écriture de l'étagère à la place de `Project.songCuts`).
- Fichiers : `A/rhythm/RhythmViewModel.kt` (7418-7420, 10913), `A/remix/StemBoardRouter.kt` (88-89, 327-329), `A/AppRoot.kt` (4172-4187), `M/MySounds.kt` (17-30).
- Rouges : `T/remix/SecondSongKeepsFirstCutsTest` (côté RVM), `T/remix/CutFromLibraryLeavesSongTest`, `MT/MySoundStoreTest#remembersItsSong`.
- Ouverture : après l'entrée du lot 3 modèle, et quand cymbale-v2, MODE-1215 et le lot 2 ont rendu `RhythmViewModel.kt`, `AppRoot.kt`, `MySounds.kt` et `StemBoardRouter.kt`.

## 7. Fiche du lot 4 ATELIER-ETAGERE, mise à jour

- Défauts : W1 à W22 (§ 4.2). Ordre conseillé : W3, W14, W13 (le geste), puis W16, W17 (annuler), puis W10, W18 (jamais coincé), puis le reste.
- Fichiers neufs : `A/remix/WorkshopScreen.kt`, `A/remix/WorkshopTile.kt`, `A/remix/WorkshopDock.kt`, `A/remix/WorkshopVm.kt` (l'état de l'écran, pour que l'écran ne décide rien).
- Fichiers existants : `A/remix/CutScreen.kt` et `A/remix/StemBoardScreen.kt` (après le lot 1) ; `A/remix/RemixScreen.kt` (après le lot 2) ; `A/remix/StemBoardRouter.kt` (après le lot 3b) ; `project-model/src/main/resources/i18n/*/rhythm.json` ; `app/src/benTest/.../RecetteRobot.kt:109` et `RecetteReprise.kt:114` (après les lots ROBOT).
- Lecture seule : `M/CutShelf.kt`, `A/remix/CutShelfStore.kt` (une règle manquante = « bloqué », pas une retouche).
- Tests anciens remplacés par W5 et W19 : CMA-06, CMA-14, `F53cCutPadSaidTest`, `StemBoardScreenTest`, les 14 classes `cut_to_*`, `CutJourneyTest`, `F51CutTest`, `HelpCoverageTest` ; garder les étiquettes de test.
- Ouverture : lots 1, 2, 3 et 3b entrés, lots ROBOT fermés. Taille : gros ; à couper en deux fiches (4a : W1 à W5, W13 à W15, W21 ; 4b : le reste) si le tri le confirme.
- Fin : captures de l'atelier à 1,0, 1,3 et 1,5, droit et couché, écran entier ; `scripts/bench/garde-transverse.sh`.

## 8. Fiche du lot 5 ATELIER-PARTOUT, mise à jour

- Défauts : X1 à X13 (§ 4.3).
- Fichiers neufs : `A/remix/WorkshopPieceSheet.kt`.
- Fichiers existants : `A/library/SoundShelfBrowser.kt`, `A/session/SessionScreen.kt`, `A/session/TimelineScreen.kt` (après ECRANS-LENTS-1215) ; `A/AppRoot.kt` (après MODE-1215, le lot 2 et le lot 3b) ; `A/remix/WorkshopScreen.kt`, `WorkshopTile.kt`, `WorkshopVm.kt` (après le lot 4).
- Ouverture : lot 4 entré.
- Fin : captures de la fiche et de « Mes bouts » à 1,0 et 1,3 ; `scripts/bench/garde-transverse.sh`.

## 9. Ce qui n'est pas vert

- Rien de ce document n'est prouvé par un test ou une capture : c'est un plan.
- Les lignes « de mémoire » du § 1 ne sont pas revérifiées.
- W19 change des mots vérifiés mot pour mot par le robot de recette : à faire d'un seul geste avec les fichiers du robot, sinon paquet rouge.
- Le lot 4 est gros (22 défauts) : coupe en deux à confirmer par le tri.
- « 8 bouts de Voix » dans l'état vide (W10) : le nombre est une proposition, à régler à l'oreille.
