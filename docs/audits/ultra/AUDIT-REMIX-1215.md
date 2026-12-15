# Audit Remix et atelier de découpe (2026-12-15)

Branche : `eq/audit-remix-1215` (base `origin/ccr-80af1a1b-mn0wec` 3c85b26d). Rôle : auditeur, lecture seule du code.

## Reprise
- Fait : § 1 à § 5 écrits ; lignes des sous-agents vérifiées. Audit fini.
- Reste : § 4 lots, § 5 « Écoute sur vraies chansons »- Reste : rien ; « fini » envoyé au chef. les sections vides.

## Commentaires au fil de l'eau
- 13 h : ouverture du dossier Remix. 7 225 lignes dans `remix/`, et le mot « atelier » n'y apparaît nulle part. Ça commence bien.
- 13 h 10 : trois retours de Benjamin en deux jours sur Remix (pistes perdues après Simple ↔ Pro, noms coupés, carte mangée par le Guide). Un écran qui perd ses pistes, c'est un tiroir qui avale les chaussettes.
- 13 h 15 : un lot « remix-1214 » (fiche B de `TRI-RETOURS-1214.md`) attend déjà, jamais ouvert ; son B4 (pistes perdues) recoupe cet audit : à fondre, pas à doublonner (voir § 4).
- 13 h 40 : la Voix est verte dans la découpe et violette dans le Tableau des pistes ; la Batterie fait l'inverse. Même chanson, deux écrans, deux codes couleur. Même les feux rouges de mon village sont plus cohérents, et il n'y en a qu'un.
- 13 h 45 : dans la découpe, toucher un bout le coche, et pour l'écouter il faut viser un bouton de 40 dp dans un coin. Une boîte à rythmes où l'on coche les sons au lieu de les jouer : c'est un formulaire de la Sécu avec des basses.
- 14 h 20 : changer trois mots sur un bouton, c'est 14 classes de tests et deux robots à prévenir. On a bâti une cathédrale pour garder le mot « Garder ».
- 14 h : les coupes vivent dans le projet, une chanson à la fois. Tu coupes une deuxième chanson, la première disparaît, sans un mot. C'est le mariage à l'ancienne : une seule à la fois, et l'autre n'existe plus.
- 13 h 50 : pour envoyer un bout, quatre mots dans la découpe, six dans le Tableau des pistes, et un troisième nom pour le retrouver ensuite. Trois guichets, trois formulaires, un seul colis.

## 1. Parcours actuel (séparation → tableau → découpe → garder → morceau)
Chemins : A = `app/src/main/java/com/pocketstudio/app`, M = `project-model/src/main/kotlin/com/pocketstudio/model`, RVM = `A/rhythm/RhythmViewModel.kt`. Lu dans le code, pas joué sur téléphone : les points marqués « déduit » se prouvent par le test rouge du lot.

**1. Entrer dans Remix.**
- Pro : Sons › Remix (`A/ui/AppRoot.kt:3887`, `openRemix` 1548-1553).
- Accueil : carte Remix › « Nouveau » crée un projet « Remix » (`AppRoot.kt:1904-1990`).
- Simple : pas d'onglet. La page s'ouvre seule avec « ← Mon morceau » (`AppRoot.kt:3853-3865`), par Plus › Remix (4234), le Guide (2563), la notification de séparation (1556-1560), la bibliothèque, ou le bouton « Remix · <nom> » de Mon morceau (`A/session/SessionScreen.kt:330-352`).
- Cassure : ce bouton n'apparaît que si une ligne du morceau porte la clé REMIX ou celle d'une piste séparée (`SessionScreen.kt:332`), et il mène à la page Remix, pas aux pistes. Dans le cas de Benjamin (`docs/RETOURS.md:330`, une seule « A · Partie 1 » de 110 mesures), rien ne dit « tes pistes séparées sont ici ». C'est le B4 de la fiche remix-1214, rouge déjà écrit : `StemsSurviveModeSwitchTest#simpleProSimpleStillShowsTheStems`.

**2. Séparer.**
- « Choisir une chanson » (`A/remix/RemixScreen.kt:386-405`), modèle à télécharger d'abord.
- Les pistes vont dans `files/stems/<setId>`. Le ménage garde les 3 dernières chansons (`A/remix/StemStore.kt:42`), plus celles qu'un projet utilise ou épinglées 24 h (`StemStore.kt:183`).

**3. Carte de la chanson.**
- Quatre boutons : « Écouter », « Découper ce que je veux » (`RemixScreen.kt:409-414`), « Faire un morceau avec cette chanson » (418-421), « Autres choix… » (la feuille d'import, `AppRoot.kt:1563-1592`, qui remplace la chanson du projet).

**4. Chanson dans le projet.**
- Carte : « Jouer », « Effets », « Ouvrir le tableau des pistes » (`RemixScreen.kt:672-675`), et en bas « Découper la chanson » (380-384).
- Les deux n'existent que si l'aperçu des pistes est chargé (`ui.board != null`, `RemixScreen.kt:248` et 253).

**5. Tableau des pistes** (`A/remix/StemBoardScreen.kt`).
- On glisse sur une courbe, puis on a : « Écouter », « Fondu », « → Pad », « → Choisir le pad », « → Instrument », « → Piste », « → Live », « Garder dans ma bibliothèque », « Découper la voix en phrases » (612-677).
- Cassures :
  - **noms coupés** (retour 12-15, `RETOURS.md:332`) : chaque piste a `weight(1f).heightIn(min = 48.dp)` (l.180). Dans une colonne, le poids impose la hauteur et le minimum de 48 dp ne tient pas. L'étiquette est posée sur la courbe sans réserve de place (478-487), et la piste suivante la recouvre quand le tableau est bas (Pro : en-tête Sons, onglets, Guide, barre du pouce). Déduit, à capturer.
  - **carte mangée par le Guide** (même retour) : les actions défilent dans une fenêtre `heightIn(max = maxHeight − 300 − 64)`, au moins 96 dp (l.202-206). Avec une sélection, la carte est bien plus haute. « Fondu » est coupé en deux juste au-dessus du Guide, sans aucun signe que ça défile. Déduit, à capturer.
  - aucun bouton « Découper » : le tableau et la découpe sont deux pièces sans porte entre elles.
  - le tableau et la découpe sont des calques locaux de la page Remix (`rememberSaveable`, `RemixScreen.kt:245-247`). Si l'on change de mode avec l'un des deux ouvert, on ne sait pas ce qu'il reste à l'écran. Non vérifié, à prouver au rouge.

**6. Découpe** (`A/remix/CutScreen.kt`).
- Outils : Un bout, Phrases, Attaques, Mesures, Aimant, « Couper ici », Boucle, « Tes bouts · N », « Tout choisir ».
- On y entre par la carte, par la barre du pouce, ou par la bibliothèque (« Tes chansons séparées » › « Découper « X » », `A/library/LibraryScreen.kt:265-281`). On n'y entre ni depuis le tableau des pistes, ni depuis Mon morceau, ni depuis la Structure.
- Cassures de l'entrée par la bibliothèque (`AppRoot.kt:4172-4187`) :
  - projet sans chanson : la chanson y entre muette, et seul un Toast le dit. Le projet change sans qu'on l'ait demandé ;
  - projet qui a déjà une autre chanson : la feuille d'import la remplace, et les coupes de l'ancienne deviennent invisibles (§ 2).

**7. Envoyer les bouts** (`CutScreen.kt:830-839`).
- Quatre envois, par `A/remix/StemBoardRouter.kt` (`route` 193-293, `sendPieces` 341-420) :
  - « Sur les pads » : longueur limitée ;
  - « Dans le Live » : la case Remix, sinon un pad Live ;
  - « Garder » ;
  - « Sur une piste » : 8 pistes au plus, posé à la tête de lecture (`StemDestination.Track(atStep = null)`), qu'on ne voit pas d'ici.
- Manques : pas de « → Instrument » (le tableau l'a) ; pas de « dans telle partie du morceau ».
- Sur grand écran seulement, la Structure s'affiche à côté (`CutWithStructure`, `RemixScreen.kt:219-232`). Sur téléphone, on ne voit jamais où le bout atterrit.

**8. Après « Garder ».**
- Un WAV dans `files/mysounds`, pour tous les projets (`A/library/MySoundLibrary.kt:46-66`). On le retrouve dans « Changer le son » et dans « Ma bibliothèque », rangé par chanson (`LibraryScreen.kt:193`).
- Le son gardé ne connaît ni sa chanson (`setId`) ni ses bornes (`M/MySounds.kt:17-30`) : impossible de revenir le retoucher.

**Bilan du parcours** : séparer marche ; découper marche. Mais entre les deux il y a 3 pièces (carte, tableau, découpe), 3 vocabulaires d'envoi (§ 3.6, point 4), et 2 endroits où ranger : le projet (coupes) et la bibliothèque (gardés). Rien ne dit où est passé ce qu'on a fait.

## 2. Les coupes sont-elles enregistrées ?
Réponse courte : **oui, mais dans le projet, et pour une seule chanson à la fois**. Il n'existe aucun endroit « toutes mes coupes ».

Mécanique : `Project.songCuts` (`M/Project.kt:160-161`) contient un seul jeu, lié à un seul `setId`. `CutModel` → `StemBoardRouter.saveCuts` (l.329) → RVM 7418-7420 (`session.edit(tag = "song-cuts")`, ou `editQuietly` pour un simple réglage). Lecture : `StemBoardRouter.savedCuts` (326-327) → `songCuts.sanitized(setId, frames)`, qui rend **vide** si la chanson n'est pas la même (`M/SongCuts.kt:49`). Une coupe est une position dans les fichiers de pistes, pas un son.

| Situation | Survit ? | Preuve |
|---|---|---|
| Redémarrage, même projet | oui | `songCuts` est dans `project.json` (`M/Project.kt:160-161`) |
| Simple ↔ Pro, même projet | oui pour les données ; l'écran ouvert : non vérifié | les données sont dans le projet ; découpe et tableau sont des `rememberSaveable` locaux (`RemixScreen.kt:245-247`) |
| Nouveau projet | **non** | chaque projet a ses coupes ; un projet neuf part vide |
| Ouvrir un autre projet | **non** | idem : on ne voit que celles du projet ouvert |
| Couper une chanson B dans le projet de A | **non** pour A | un seul `setId` : la 1re coupe de B remplace tout `songCuts` (RVM 7418-7420) ; seul « Annuler » ramène A |
| Revenir à A sans avoir coupé B | sans doute oui (non prouvé) | ni `useSong` ni `clearRemix` ne vident `songCuts` (RVM 6735-6800) |
| Pistes purgées (3 chansons gardées, épingle 24 h) | données oui, **inutilisables** | après `clearRemix` plus rien ne protège la chanson (`StemStore.kt:42`, 161-172, 183) ; la découpe dit alors « Les pistes de ce morceau ne sont plus sur l'appareil » (`CutScreen.kt:213`, 230) |
| Bouts « Garder » | oui, dans tous les projets | WAV dans `files/mysounds`, sans chanson ni bornes (`M/MySounds.kt:17-30`) |
| Annuler / rétablir | oui | historique de `CutModel` (`A/remix/CutModel.kt:34-100`) et `_cutsBack` (RVM 10913) |

Ce qu'il faut pour le souhait de Benjamin (« elles seront enregistrées toutes nos coupes ») : ranger les bouts **par chanson, hors du projet**. Il faut aussi que le ménage des pistes respecte toute chanson qui a des bouts, et que le projet ne garde qu'une copie de ce qu'il utilise. C'est le § 3.3, et les lots 3 et 4 du § 4.

## 3. Proposition : l'atelier de découpe

### 3.1 Ce que font les autres (ce qu'on leur prend, ce qu'on leur laisse)
| App | Ce qu'elle fait bien (on prend) | Ce qu'elle rate (on laisse) |
|---|---|---|
| FL Studio Mobile | Un seul navigateur partout (« My Samples ») ; un son resservi dans tous les projets ; il devient un clip de couleur sur la ligne du temps ; un toucher l'écoute. | Le Slicer coupe aux attaques sans réglage à la main, et ses tranches restent enfermées dans l'instrument : impossible d'en poser une dans la Playlist. |
| BandLab (Splitter + Sampler) | Les ciseaux du Sampler coupent tout seuls entre Début et Fin et posent les tranches sur les pads libres ; le kit se garde sous un nom. | Splitter et Sampler sont deux îles : une piste séparée doit être exportée puis réimportée ; pas d'étagère où chercher ses tranches ; découpe auto payante. |
| Koala Sampler | Tout se glisse : un pad sur un pad libre le copie ; sur un pad occupé, Koala demande « fusionner / échanger / à la suite » ; un toucher joue, partout. | Aucune bibliothèque de tranches nommées (« pad 3, banque B ») ; écran plein de petites icônes et d'abréviations. |

On copie : les ciseaux qui posent tout seuls (BandLab), le glisser avec une question claire en cas de conflit (Koala), un seul navigateur avec des clips de couleur (FL). Sources : aide BandLab « Using the Sampler » et « What is Splitter », doc Koala « 4-sample », manuel FL Studio Mobile « Slicer », forum Image-Line.

### 3.2 Vocabulaire
- La pièce s'appelle **« L'atelier »** (le mot de Benjamin). Ce qu'on y range : des **« bouts »** (le mot est déjà à l'écran : « Un bout », « Tes bouts ») ; pas « coupe » ni « chop », un seul mot par idée (DESIGN 10). Benjamin dit « coupes » : le chef tranche s'il préfère ce mot, mais un seul des deux partout.
- Les pistes gardent leurs noms : Voix, Batterie, Basse, Reste.
- Les trois mêmes cibles, avec les mêmes mots sur tous les écrans : **« Sur un pad »**, **« Dans le morceau »**, **« Dans le Live »**. Ligne à proposer au Lexique de `docs/DESIGN.md` : « Atelier = la pièce où l'on découpe et où tous ses bouts sont rangés ».

### 3.3 Où vivent les bouts (le changement de fond)
- Aujourd'hui, les coupes vivent dans `Project.songCuts` : une seule chanson par projet (§ 2). L'atelier les range **hors du projet**, par chanson, comme `files/mysounds` : nouvelle étagère globale (`M/CutShelf.kt` neuf, rangée par `setId`, chaque bout avec nom, couleur, piste, début, fin, boucle).
- Un bout est une position dans les pistes séparées, pas un fichier : le ménage de `StemStore` doit compter « un bout de l'atelier l'utilise » comme « un projet l'utilise » (jamais de jeu supprimé sous un bout).
- Un projet qui reçoit un bout en garde sa copie audio (règle actuelle : un projet ne dépend jamais de la bibliothèque).
- Plus de bouton « Garder » : chaque bout coupé est rangé tout seul.

### 3.4 Maquette, écran par écran (portrait 412 dp, marges 16 dp)
**E0. Les portes d'entrée** (toujours une ligne à flèche, DESIGN 12)
- Carte de la chanson (Remix) : « L'atelier · 12 bouts › » sous « Découper ce que je veux ».
- Dans « Découper la chanson », après chaque coupe : bandeau « 6 bouts rangés dans l'atelier · Voir ».
- Dans tous les choix de son (pads, Live, morceau) : un dossier « Mes bouts » en tête, avant Récents et Favoris.
- En Simple (« Mon morceau ») comme en Pro (Structure) : un bouton « Mes bouts » qui ouvre l'atelier en demi-feuille au-dessus de la ligne du temps, pour glisser sans quitter l'écran. C'est aussi la réponse au retour « il est perdu » : la porte est toujours au même endroit, quel que soit le mode.

**E1. L'étagère « Mes bouts »**
- En-tête : ← « L'atelier », sous-ligne « 23 bouts · 3 chansons », ↶ (défaire), un seul ▶ orange qui rejoue le dernier bout touché.
- Puces : « Tout », « Voix », « Batterie », « Basse », « Reste », « Récents » ; champ « Chercher un bout (refrain, cri…) ».
- Une carte repliable par chanson (« BOYS · 113 · LA MINEUR ») ; la dernière utilisée est ouverte, les autres montrent « 9 bouts ».
- Grille de 2 colonnes de vignettes (environ 180 × 88 dp) : nom sur 2 lignes au plus, mini forme d'onde, durée (« 2 mes. » ou « 2,4 s »), icône de la piste, badge « où il sert » (« Pad 5 », « Live », « Refrain »).
- Gestes : **toucher = écouter** (vert quand ça joue, second toucher = stop) ; appui long = soulever pour glisser ; coin « ⋯ » (48 dp) = la fiche (E2).
- Dock fixe en bas, trois cibles de 72 dp : « Sur un pad », « Dans le morceau », « Dans le Live ». Sans glisser : toucher un bout puis une cible, 2 gestes.
- Ouvert depuis une cible (« Pour le pad 5 ») : pas de dock, chaque vignette porte « Poser » (convention actuelle du choix de son) ; 1 geste.
- Vide : « Pas encore de bouts. Découpe une chanson : chaque bout se range ici tout seul. » + bouton « Découper une chanson ». Filtre vide : « Aucun bout de Batterie dans Boys. · Tout montrer ». Défilement : fondu + « ↓ 8 autres » (DESIGN 17).
- Noms tout seuls : piste + partie détectée + numéro (« Voix · Refrain 2 », « Batterie · Coup 4 », « Basse · Boucle 2 mes. »), à défaut « Voix 3 ».
- Couleur : un bout garde sa couleur de la courbe et la suit partout (pad, case du Live, clip du morceau). La piste se lit par son icône et son mot, jamais par une deuxième couleur.

**E2. La fiche d'un bout** (feuille à mi-hauteur)
- Nom modifiable (crayon), 6 pastilles de couleur ; grande forme d'onde avec barres Début et Fin (celles de « Un bout ») ; « Écouter » en gros ; interrupteur « Boucle » ; « Retoucher dans la chanson › » (ouvre la découpe sur ce bout) ; « Dupliquer », « Supprimer » ; en bas les trois mêmes cibles.
- Une retouche ne change que l'atelier. Si le bout sert ailleurs : puce « Il sert à 2 endroits · Mettre à jour aussi ». Rien ne bouge en silence.

**E3. Glisser, puis poser**
- Pendant le glisser : la vignette grossit de 5 %, ombre, petite vibration ; la cible survolée s'allume en orange.
- « Sur un pad » s'ouvre en mini grille 4 × 4 (pads occupés en couleur avec leur nom court). Lâcher sans viser = premier pad libre. Lâcher sur un pad occupé : « Remplacer » / « Mettre sur le suivant libre ».
- « Dans le morceau » montre la rangée des parties (Intro, Couplet, Refrain…) : lâcher sur une partie pose le bout à son début, sur une ligne audio « Boys · Voix », calé sur la mesure, au tempo du morceau. Fini le dépôt à une tête de lecture qu'on ne voit pas (aujourd'hui `StemDestination.Track(atStep = null)`).
- « Dans le Live » montre les cases de la colonne de la chanson.

**E4. Après la pose** (DESIGN 18 : une preuve et une suite)
- Bandeau 6 s : « « Voix · Refrain 2 » est sur le pad 5 · Annuler · Aller aux pads » ; la vignette gagne son badge « Pad 5 ».
- « Annuler » du bandeau = une étape de l'annulation du morceau (`session.edit` avec étiquette). Le ↶ de l'atelier défait renommage, couleur, suppression. Supprimer un bout : « Bout supprimé · Annuler », et jamais rien n'est retiré d'un morceau qui l'utilise.
- Paysage : l'étagère à gauche, les cibles à droite. Captures à 1,3 et 1,5 (DESIGN 22).

### 3.5 Les 8 règles « intuitif à mort »
1. Toucher = écouter, partout et toujours ; toucher ne coche jamais rien.
2. Appui long = soulever pour glisser ; sans glisser, toucher le bout puis la cible (2 touches au plus).
3. Tout bout coupé est rangé tout seul ; aucun « Garder » à penser.
4. Nom et couleur donnés tout seuls ; la couleur suit le bout partout.
5. Un seul mot, « bout », et les trois mêmes cibles avec les mêmes mots sur tous les écrans.
6. Chaque pose dit où elle est allée et offre « Annuler » et « Aller… ».
7. Rien ne se perd : retoucher ou supprimer un bout n'abîme jamais un morceau ; tout s'annule.
8. Calé sans réglage : un bout posé se met sur la mesure et au tempo ; l'aimant est sur la mesure par défaut.

### 3.6 Ce qui, dans l'écran actuel, empêche déjà tout ça (vérifié dans le code)
1. **Une couleur, deux sens.** Découpe : Voix verte, Batterie indigo (`A/remix/CutWave.kt:430-435`). Tableau des pistes : Voix violette, Batterie verte (`A/remix/StemBoardScreen.kt:216-221` via `A/sounds/SoundLooks.kt:49,57`). Et les couleurs des bouts (`CutWave.kt:74-76`) reprennent les mêmes teintes : le bout 1 vert ressemble à la puce Voix.
2. **Des bouts sans nom.** La vignette n'affiche que « 1 » et « 0:04.7 » (`A/remix/CutScreen.kt:771-772`) ; `CutPiece` n'a ni nom ni couleur (`M/SongCuts.kt:21`).
3. **Toucher coche au lieu d'écouter.** Toute la vignette est une case à cocher (`CutScreen.kt:766`) ; l'écoute est un bouton de 40 dp dans un coin (`CutScreen.kt:779`), sous les 48 dp. Aucun glisser nulle part.
4. **Trois chemins, trois vocabulaires.** Découpe : « Sur les pads / Dans le Live / Garder / Sur une piste » (`CutScreen.kt:832-839`). Tableau des pistes : « → Pad / → Choisir le pad / → Instrument / → Piste / → Live / Garder dans ma bibliothèque » (`StemBoardScreen.kt:647-663`). Le son gardé, lui, se retrouve sous « Changer le son » (`A/library/MySoundLibrary.kt:92`). La consigne de gestes du Tableau tient sur 3 lignes (`StemBoardScreen.kt:612`) : des gestes qu'on doit expliquer ne se devinent pas.
5. **« Ma bibliothèque » confuse.** Trois cartes emboîtées ; la même consigne « Touche un son pour l'écouter… » deux fois (`A/library/LibraryScreen.kt:213` et `:347`) ; noms coupés sur 3 lignes par le crayon et « Poser » ; « Mes sons » porte une icône de personne (`A/library/SoundShelfBrowser.kt:209`) ; aucune forme d'onde.
6. **La découpe empile 9 zones.** La liste des bouts est coupée après une rangée et demie ; le choix de la piste est en bas, sous les menus (`CutScreen.kt:415-419`), alors que la maquette `docs/maquettes/decoupe-deux.png` le met en haut ; cinq outils et quatre envois côte à côte : pas d'action principale (DESIGN 1 et 14).

## 4. Lots de réparation
Cinq lots, dans cet ordre. Le lot 1 peut partir **tout de suite** : aucun de ses fichiers n'est pris. Chaque défaut a son test rouge d'abord, sur du son synthétique : l'aide `stemSet(id)` de `T/remix/StemBoardVmTest.kt:102`, jamais les chansons de Benjamin. Tous les lots touchent l'interface : garde transverse (`scripts/bench/garde-transverse.sh`) avant « fini ». Captures de l'écran **entier**, à 1,0 et 1,3, en Simple et en Pro.

### Fichiers pris aujourd'hui (EN-COURS 2026-12-15 12:50, `TRI-RAPPORT-1215.md`, `TRI-RETOURS-1214.md`)
- ECRANS-LENTS-1215 (ouvert) : `A/library/SoundShelfBrowser.kt`, `A/session/SessionScreen.kt`, `A/session/TimelineScreen.kt`, `A/live/LiveScreen.kt`, `A/projects/ProjectsScreen.kt`.
- MODE-1215 (à ouvrir après cymbale-v2 + ecrans-1214-v2) : `A/ui/AppRoot.kt`, `A/ui/ModeChoice.kt`.
- cymbale-v2 (pas entré) : `A/rhythm/RhythmViewModel.kt`, `A/ui/AppRoot.kt`, `M/MySounds.kt`, `PackKits.kt`, tutos acid/hard/trance.
- ecrans-1214-v2 : `A/mixer/**`.
- MOTEUR-1215 : `engine/src/main/cpp/**`, `engine/host-tests/**`. ROBOT-ORACLES-1215 et robot-r*-v2 : `app/src/benTest/**`.
- remix-1214 (fiche B, prévu, pas ouvert) : `A/remix/RemixMemory.kt`, `SeparationService.kt`, `RemixScreen.kt`, `RemixFromHome.kt`, `StemBoardRouter.kt`, `A/ui/AppRoot.kt`, `A/MainActivity.kt`, `A/onboarding/BrandIntro.kt`, neuf `A/remix/SeparationAnim.kt`.

- **Piège pour les mots** : les mots d'envoi sont des clés en français dans `i18n/<langue>/rhythm.json` (`project-model/src/main/resources/`). Le robot les vérifie mot pour mot : `app/src/benTest/.../RecetteRobot.kt:109` (CMA-06 : « Sur les pads », « Dans le Live », « Garder », « Sur une piste ») et `RecetteReprise.kt:114` (CMA-14). `benTest` appartient aux lots ROBOT. Tout changement de ces mots attend donc leur fermeture : c'est le lot 4.

### Lot 1 · REMIX-RETOUCHES (9 défauts, ouvrable maintenant)
Ce que Benjamin a vu le 15 (`docs/RETOURS.md:332`), plus les petites cassures du § 3.6.
Fichiers :
- `A/remix/StemBoardScreen.kt`, `A/remix/CutScreen.kt`, `A/remix/CutWave.kt`, `A/library/LibraryScreen.kt` ;
- tests neufs sous `T/remix/` et `T/library/`.
`A/sounds/SoundLooks.kt` est lu, pas modifié.
Interdits : tout le reste, en particulier `RemixScreen.kt`, `StemBoardRouter.kt` (remix-1214), `SoundShelfBrowser.kt` (ECRANS-LENTS) et `app/src/benTest/**`.
- R1 « En Pro, Guide ouvert, sur un téléphone de 640 dp de haut, je lis en entier Voix, Batterie, Basse et Reste sur le tableau des pistes. » `StemBoardScreen.kt:180` (le poids écrase le minimum de 48 dp), 478-487 (étiquette sans place réservée). Rouge : `T/remix/BoardNamesReadableTest`.
- R2 « Quand je choisis un morceau de courbe, je vois toutes les actions, ou bien un fondu et « ↓ N autres » ; aucune n'est coupée en deux au-dessus du Guide. » `StemBoardScreen.kt:202-206`. Rouge : `T/remix/BoardActionsVisibleTest`.
- R3 « La Voix a la même couleur dans le tableau et dans la découpe ; la Batterie aussi. » `CutWave.kt:430-435`, qui reprend `SoundLooks` comme `StemBoardScreen.kt:216-221`. Rouge : `T/remix/StemColorsAgreeTest`.
- R4 « Aucun bout n'a la couleur d'une puce de piste, et deux bouts voisins n'ont jamais la même. » `CutWave.kt:74-76`. Rouge : `T/remix/PieceColorsDistinctTest`.
- R5 « Je touche un bout : je l'entends, et un second toucher l'arrête. Pour le choisir, je touche sa case, d'au moins 48 dp. » `CutScreen.kt:766`, 779. L'étiquette de test `cut_piece_N` passe sur la case qui choisit : le robot (CMA-06, `tap=cut_piece_0`) et les tests actuels gardent leur sens. Rouge : `T/remix/PieceTouchPlaysTest`.
- R6 « Avec 8 bouts, j'en vois au moins 4 sans défiler, ou bien « ↓ N autres » me dit qu'il y en a plus. » `CutScreen.kt`, liste des bouts. Rouge : `T/remix/PiecesTwoRowsTest`.
- R7 « Chaque bout montre un nom, pas seulement « 1 » : « Voix 1 », « Batterie 2 »… » `CutScreen.kt:771-772`. Le nom est calculé à l'affichage, rien n'est enregistré : les vrais noms viennent au lot 3. Rouge : `T/remix/PieceShowsANameTest`.
- R8 « La consigne de gestes du tableau tient sur une ligne à 1,0 et sur deux au plus à 1,3. » `StemBoardScreen.kt:612`. Rouge : `T/remix/BoardHintOneLineTest`.
- R9 « Dans Ma bibliothèque, je lis « Touche un son pour l'écouter » une seule fois, et un nom de son de 30 lettres tient sur 2 lignes au plus, à côté du crayon et de « Poser ». » `LibraryScreen.kt:213` et 347. Rouge : `T/library/LibraryHintOnceTest`.

À trancher par le chef, ce n'est pas un défaut : remonter le choix de la piste en haut de la découpe, comme la maquette `decoupe-deux.png`. Une décision du Tour 7 l'a mis en bas pour le pouce, et on ne la défait pas sans une ligne dans DECISIONS.

### Lot 2 · REMIX-PORTES (8 défauts) = la fiche B `remix-1214` réécrite
On reprend B1 à B5 de `TRI-RETOURS-1214.md:36-57` mot pour mot, avec leurs rouges, et on ajoute les trois portes qui manquent.
Fichiers :
- ceux de la fiche B : `RemixMemory.kt`, `SeparationService.kt`, `RemixScreen.kt`, `RemixFromHome.kt`, `StemBoardRouter.kt`, `A/ui/AppRoot.kt`, `A/MainActivity.kt`, `A/onboarding/BrandIntro.kt`, et le neuf `SeparationAnim.kt` ;
- en plus, `StemBoardScreen.kt`, après le lot 1 ;
- et `A/session/SessionScreen.kt` (l.330-352), après ECRANS-LENTS, si la lecture de B4 montre que le bouton « Remix · » doit changer.
Ouverture : après cymbale-v2 et MODE-1215 (pour `AppRoot.kt`), après ECRANS-LENTS (pour `SessionScreen.kt`) et après le lot 1.
- B1 à B5 : inchangés.
- P6 « Dans le tableau des pistes, un bouton « Découper » ouvre la découpe sur la piste que je regarde. » `StemBoardScreen.kt` (nouveau rappel) et `RemixScreen.kt:245-258` (le branchement). Rouge : `T/remix/BoardOpensCutTest`.
- P7 « Si je passe de Simple à Pro, puis de Pro à Simple, avec la découpe ou le tableau ouvert, je retrouve le même écran avec les mêmes bouts choisis. » `RemixScreen.kt:245-247` et `AppRoot.kt:505-508` (Audio reste ouvert à la bascule ; il faut vérifier que le calque suit). Rouge : `T/remix/CutSurvivesModeSwitchTest`.
- P8 « Après « Sur une piste », un bandeau me dit où le bout est posé (« Partie 1, mesure 5 ») et me propose « Voir ». » `StemBoardRouter.kt:341-420`. Rouge : `T/remix/TrackSendSaysWhereTest`.

### Lot 3 · ATELIER-RANGEMENT (9 défauts) : le fond, sans écran neuf
Fichiers :
- neufs : `M/CutShelf.kt`, `project-model/src/test/.../CutShelfTest.kt`, `A/remix/CutShelfStore.kt` ;
- à modifier : `M/SongCuts.kt` (l.21 : `CutPiece` reçoit un nom et une couleur), `A/remix/CutModel.kt`, `A/remix/StemStore.kt` ;
- `A/remix/StemBoardRouter.kt`, après le lot 2 ;
- `RhythmViewModel.kt` 7418-7420 et 6735-6800, après cymbale-v2 ;
- `AppRoot.kt` 4172-4187, après MODE-1215 et le lot 2 ;
- `M/MySounds.kt`, après cymbale-v2.
La partie modèle (CutShelf, StemStore, SongCuts) ne touche aucun fichier pris : le chef peut l'ouvrir avant, mais le lot ne finit qu'avec le branchement.
- A1 « Je coupe 5 bouts dans une chanson, puis je crée un nouveau projet : mes 5 bouts sont toujours là pour cette chanson. » Rouge : `T/remix/CutsOutliveTheProjectTest`.
- A2 « Je coupe une deuxième chanson dans le même projet : les bouts de la première ne bougent pas. » Aujourd'hui, RVM 7418-7420 et `SongCuts.kt:49` les font disparaître. Rouge : `T/remix/SecondSongKeepsFirstCutsTest`.
- A3 « Je ferme l'appli de force et je la rouvre : mes bouts sont là, avec leurs noms et leurs couleurs. » Rouge : `MT/CutShelfTest#survivesReload`.
- A4 « Je sépare 5 autres chansons : les pistes d'une chanson qui a des bouts restent. La découpe ne dit jamais « Les pistes de ce morceau ne sont plus sur l'appareil » pour une chanson qui a des bouts. » `StemStore.kt:42`, 161-172 et 183 ; `CutScreen.kt:213`. Rouge : `T/remix/StemsWithCutsNeverPurgedTest`.
- A5 « Chaque bout reçoit tout seul, dès la coupe, un nom (piste + partie + numéro : « Voix · Phrase 3 ») et sa couleur. » Ce sont les noms affichés par R7, maintenant enregistrés. Rouge : `MT/CutShelfTest#namesAndColorsAtCut`.
- A6 « Un ancien projet qui a des coupes les retrouve dans l'atelier à sa première ouverture, une seule fois, sans doublon, et le projet reste lisible par l'ancienne version. » Migration depuis `Project.songCuts` (`M/Project.kt:160-161`). Rouge : `T/remix/OldSongCutsMigrateOnceTest`.
- A7 « Couper, annuler, rétablir marchent comme avant ; « Annuler » dans le morceau ne vide jamais l'atelier. » `CutModel.kt:34-100`. Rouge : `T/remix/ShelfUndoTest`.
- A8 « Depuis Ma bibliothèque, « Découper « X » » ouvre la découpe sans changer la chanson du projet et sans feuille d'import. » `AppRoot.kt:4172-4187`. Rouge : `T/remix/CutFromLibraryLeavesSongTest`.
- A9 « Un son gardé hier s'ouvre toujours. Un bout gardé aujourd'hui sait de quelle chanson il vient : on lit « de <chanson> » sous son nom. » `M/MySounds.kt:17-30` reçoit `setId`, début et fin, en champs facultatifs. Rouge : `MT/MySoundStoreTest#remembersItsSong`.

### Lot 4 · ATELIER-ETAGERE (12 défauts) : écrans E0 (carte), E1, E3, E4 du § 3.4
Fichiers :
- neufs : `A/remix/WorkshopScreen.kt`, `WorkshopTile.kt`, `WorkshopDock.kt` ;
- `CutScreen.kt` et `StemBoardScreen.kt`, après le lot 1 ;
- `RemixScreen.kt`, après le lot 2 ;
- `StemBoardRouter.kt`, après le lot 3 (nouvelle destination « partie du morceau ») ;
- `i18n/*/rhythm.json` (mots neufs) ;
- `RecetteRobot.kt:109` et `RecetteReprise.kt:114`, après les lots ROBOT, pour les mots qui changent.
Ouverture : après les lots 1 à 3 et la fermeture des lots ROBOT.
- W1 « Sous « Découper ce que je veux », une ligne « L'atelier · 12 bouts › » ouvre mes bouts. » Rouge : `T/remix/WorkshopDoorOnCardTest`.
- W2 « Après une coupe, un bandeau me dit « 6 bouts rangés dans l'atelier · Voir ». » Rouge : `T/remix/CutSaysShelvedTest`.
- W3 « L'atelier range mes bouts par chanson. La dernière chanson est ouverte, et toucher un bout le fait entendre. » Rouge : `T/remix/WorkshopTouchPlaysTest`.
- W4 « Je filtre par piste (Voix, Batterie, Basse, Reste, Récents) et je cherche par nom. » Rouge : `T/remix/WorkshopFilterTest`.
- W5 « Je pose un bout en 2 gestes, par trois cibles qui portent les mêmes mots partout : « Sur un pad », « Dans le morceau », « Dans le Live ». » Les mots changent dans la découpe (`CutScreen.kt:832-839`) et dans le tableau (`StemBoardScreen.kt:647-663`). Le bouton « Garder » disparaît, puisque tout est rangé. Tests anciens remplacés, à citer au rouge :
  - CMA-06 et CMA-14, `F53cCutPadSaidTest`, `StemBoardScreenTest` ;
  - les 14 classes qui visent `cut_to_library`, `cut_to_pads` ou `cut_to_track` (`grep -l cut_to_ app/src/test`), dont `CutF20bSendKeepsTest`, `CutJourneyTest`, `F51CutTest` et `HelpCoverageTest`.
  Garder les étiquettes de test (`cut_to_pads`…) sous les nouveaux mots limite la casse. Rouge : `T/remix/SameSendWordsEverywhereTest`.
- W6 « Si je lâche un bout sur un pad déjà pris, on me demande « Remplacer » ou « Mettre sur le suivant libre ». Si je ne vise rien, il va sur le premier pad libre. » Rouge : `T/remix/BusyPadAsksTest`.
- W7 « « Dans le morceau », je choisis une partie (Intro, Refrain…) : le bout se pose à son début, calé sur la mesure, au tempo du morceau. » Cela remplace `StemDestination.Track(atStep = null)`. Rouge : `T/remix/DropOnPartTest`.
- W8 « Après chaque pose, un bandeau de 6 s me dit où le bout est allé, avec « Annuler » et « Aller aux pads » (ou « Aller au morceau », « Aller au Live »). » Rouge : `T/remix/DropBannerTest`.
- W9 « Chaque vignette dit où le bout sert : « Pad 5 », « Live », « Refrain ». » Rouge : `T/remix/WhereUsedBadgeTest`.
- W10 « Un atelier vide me dit quoi faire et me donne « Découper une chanson ». Un filtre vide me propose « Tout montrer ». » Rouge : `T/remix/WorkshopEmptyTest`.
- W11 « En paysage, l'étagère est à gauche et les cibles à droite ; à 1,5, rien n'est coupé. » Captures à 1,3 et 1,5. Rouge : `T/remix/WorkshopLandscapeTest`.
- W12 « L'atelier dit la place que prend chaque chanson et propose « Supprimer la chanson et ses bouts », avec confirmation et sans rien retirer d'un morceau. » C'est la contrepartie de A4 : sans elle, les pistes s'accumulent. Rouge : `T/remix/WorkshopDiskTest`.

### Lot 5 · ATELIER-PARTOUT (8 défauts) : E0 (autres portes), E2, glisser
Fichiers :
- `A/library/SoundShelfBrowser.kt`, `A/session/SessionScreen.kt` et `A/session/TimelineScreen.kt`, après ECRANS-LENTS ;
- `AppRoot.kt`, après MODE-1215 et le lot 2 ;
- neuf : `A/remix/WorkshopPieceSheet.kt` ;
- `WorkshopScreen.kt` et `WorkshopTile.kt`, après le lot 4.
- X1 « Un appui long sur un bout le soulève ; la cible que je survole s'allume ; je lâche, c'est posé. » Rouge : `T/remix/WorkshopDragTest`.
- X2 « Dans tous les choix de son (pads, Live, morceau), un dossier « Mes bouts » vient en tête, avant Récents. » Rouge : `T/library/MyPiecesFolderFirstTest`.
- X3 « En Simple (Mon morceau) comme en Pro (Structure), un bouton « Mes bouts », toujours au même endroit, ouvre l'atelier en demi-feuille ; je glisse sans quitter l'écran. » C'est la vraie réponse au retour « je suis perdu ». Rouge : `T/session/MyPiecesHalfSheetTest`.
- X4 « La fiche d'un bout me laisse le renommer, changer sa couleur, le dupliquer et le supprimer. « Bout supprimé · Annuler », et rien n'est retiré d'un morceau qui l'utilise. » Rouge : `T/remix/PieceSheetTest`.
- X5 « « Retoucher dans la chanson › » rouvre la découpe sur les bornes du bout. » Rouge : `T/remix/RetouchOpensCutTest`.
- X6 « Si je retouche un bout qui sert ailleurs, on me le dit : « Il sert à 2 endroits · Mettre à jour aussi ». Rien ne change en silence. » Rouge : `T/remix/RetouchAsksTest`.
- X7 « Un bout garde sa couleur partout : sur le pad, dans la case du Live et dans le clip du morceau. » Rouge : `T/remix/PieceColorFollowsTest`.
- X8 « « Mes sons » porte une icône de dossier, pas une silhouette de personne. » `SoundShelfBrowser.kt:209`. Rouge : `T/library/MySoundsIconTest`.

### À proposer au chef (il range, l'équipe ne touche pas aux règles)
- Lexique de `docs/DESIGN.md` : « Atelier = la pièce où l'on découpe, et où tous ses bouts sont rangés » ; « Bout = un morceau de chanson coupé, rangé dans l'atelier » ; les trois cibles « Sur un pad / Dans le morceau / Dans le Live ».
- Trois choix à faire, avec une ligne dans DECISIONS :
  1. « bouts » ou « coupes » (un seul des deux partout) ;
  2. choix de la piste en haut ou en bas ;
  3. enlever « Garder » (W5).

## 5. Écoute sur vraies chansons
Les deux chansons (un rock, un rap avec refrain chanté) restent chez le chef, hors de git. Ni elles, ni leurs pistes, ni leurs bouts ne vont dans git ou dans un nom de fichier commité. Chaque écoute passe par `scripts/live-bench.sh`, puis `ps_live`, comme sur le téléphone. Les MP3 avant/après se font un par style (40 s, 1 s de pause, 40 s), publiés en page Artifact privée.
**Séparation : ce qu'il faut écouter piste par piste**
- Rap, Voix : le refrain chanté est là en entier, sans charleston ni caisse claire qui traîne derrière. Les passages calmes ne sonnent pas « robot sous l'eau ».
- Rap, kick (la « basse » de Benjamin) : le coup est dans Batterie. Si la 808 tient longtemps, vérifier qu'elle n'est pas coupée en deux (l'attaque dans Batterie, la queue dans Basse) : c'est le défaut classique.
- Rock : les guitares saturées sont dans Reste, pas dans Voix ; la voix criée reste dans Voix ; les crashs ne bavent pas dans Voix.
- Les deux : les 4 pistes jouées ensemble sonnent comme l'original, au même niveau, sans trou ni son creux (déphasage).
**Coupes**
- « Phrases » sur le rap : aucune coupe au milieu d'un mot. Le refrain sort en phrases entières, et le nombre de phrases est plausible (pas 3, pas 80).
- « Attaques » sur la batterie rock : un coup par bout (kick, caisse claire), pas de doublon.
- « Mesures » sur le rock : le tempo d'un vrai batteur bouge. Écouter si les mesures restent sur le temps fort jusqu'à la fin, ou si elles dérivent.
- Chaque bout : aucun clic au début ni à la fin, aucune attaque mangée. Une boucle de 2 mesures tourne sans à-coup ni blanc au raccord.
**Intégration au morceau**
- Un bout posé dans une partie tombe sur la mesure et au tempo du morceau. Si le tempo de la chanson est différent, noter ce qui se passe : étiré, ou décalé.
- Le niveau est cohérent avec les pads et la batterie du morceau : pas 6 dB au-dessus.
- Sur un pad : pas de clic quand on relâche ni quand on rejoue vite. Dans le Live : la case part sur la mesure.
- Après un redémarrage, puis en Simple ↔ Pro : les mêmes bouts sonnent pareil (ce sont les mêmes bornes).
