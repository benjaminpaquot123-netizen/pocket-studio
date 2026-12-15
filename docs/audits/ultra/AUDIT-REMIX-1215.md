# Audit Remix et atelier de découpe (2026-12-15)

Branche : `eq/audit-remix-1215` (base `origin/ccr-80af1a1b-mn0wec` 3c85b26d). Rôle : auditeur, lecture seule du code.

## Reprise
- Fait : branche créée, rapport ouvert ; deux sous-agents lancés ; § 3 atelier écrit (sous-agent ergonomie rentré, lignes vérifiées).
- Reste : § 1 parcours, § 2 coupes (sous-agent parcours en cours), § 4 lots, § 5 « Écoute sur vraies chansons » (demande du chef 13 h : liste de ce qu'il faut vérifier à l'oreille ; les deux chansons restent chez le chef, les tests des lots se font sur son synthétique), puis « fini <sha> » au chef (session_01NqonxZBBysqqWBbnsC2VTP).
- Si tu reprends : relis ce fichier, refais seulement les sections vides.

## Commentaires au fil de l'eau
- 13 h : ouverture du dossier Remix. 7 225 lignes dans `remix/`, et le mot « atelier » n'y apparaît nulle part. Ça commence bien.
- 13 h 10 : trois retours de Benjamin en deux jours sur Remix (pistes perdues après Simple ↔ Pro, noms coupés, carte mangée par le Guide). Un écran qui perd ses pistes, c'est un tiroir qui avale les chaussettes.
- 13 h 15 : un lot « remix-1214 » (fiche B de `TRI-RETOURS-1214.md`) attend déjà, jamais ouvert ; son B4 (pistes perdues) recoupe cet audit : à fondre, pas à doublonner (voir § 4).
- 13 h 40 : la Voix est verte dans la découpe et violette dans le Tableau des pistes ; la Batterie fait l'inverse. Même chanson, deux écrans, deux codes couleur. Même les feux rouges de mon village sont plus cohérents, et il n'y en a qu'un.
- 13 h 45 : dans la découpe, toucher un bout le coche, et pour l'écouter il faut viser un bouton de 40 dp dans un coin. Une boîte à rythmes où l'on coche les sons au lieu de les jouer : c'est un formulaire de la Sécu avec des basses.
- 13 h 50 : pour envoyer un bout, quatre mots dans la découpe, six dans le Tableau des pistes, et un troisième nom pour le retrouver ensuite. Trois guichets, trois formulaires, un seul colis.

## 1. Parcours actuel (à remplir)

## 2. Les coupes sont-elles enregistrées ? (à remplir)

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

## 4. Lots de réparation (à remplir)

### Fichiers pris aujourd'hui (EN-COURS 2026-12-15 12:50, `TRI-RAPPORT-1215.md`, `TRI-RETOURS-1214.md`)
- ECRANS-LENTS-1215 (ouvert) : `A/library/SoundShelfBrowser.kt`, `A/session/SessionScreen.kt`, `A/session/TimelineScreen.kt`, `A/live/LiveScreen.kt`, `A/projects/ProjectsScreen.kt`.
- MODE-1215 (à ouvrir après cymbale-v2 + ecrans-1214-v2) : `A/ui/AppRoot.kt`, `A/ui/ModeChoice.kt`.
- cymbale-v2 (pas entré) : `A/rhythm/RhythmViewModel.kt`, `A/ui/AppRoot.kt`, `M/MySounds.kt`, `PackKits.kt`, tutos acid/hard/trance.
- ecrans-1214-v2 : `A/mixer/**`.
- MOTEUR-1215 : `engine/src/main/cpp/**`, `engine/host-tests/**`. ROBOT-ORACLES-1215 et robot-r*-v2 : `app/src/benTest/**`.
- remix-1214 (fiche B, prévu, pas ouvert) : `A/remix/RemixMemory.kt`, `SeparationService.kt`, `RemixScreen.kt`, `RemixFromHome.kt`, `StemBoardRouter.kt`, `A/ui/AppRoot.kt`, `A/MainActivity.kt`, `A/onboarding/BrandIntro.kt`, neuf `A/remix/SeparationAnim.kt`.

## 5. Écoute sur vraies chansons (à remplir)
