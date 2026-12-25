# Relecture neuve : lot REMIX-FABLE-V376

Diff relu : `git diff 7d3890cd0..HEAD` sur `eq/remix-fable-v376` (21 fichiers, +926 −66). Lecture seule : rien compilé, aucun test joué.

## Constats

### Appli

- `app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt:269-282` : compteur `tallPages` global + `TallPage`. Le `return` conditionnel avant `DisposableEffect` est permis en Compose (appel conditionnel ordinaire) : quand la hauteur repasse à 852 dp ou plus, l'effet quitte la composition et son `onDispose` décrémente. Chaque `++` a son `--` (départ de l'écran, changement d'onglet, rotation, activité détruite). Pas de fuite trouvée : la barre du haut ne peut pas rester cachée. **rien**
- `app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt:2808, 3053, 3250, 3976` : les quatre conditions `cutOnScreen` ne valent que tant que `RemixScreen` est composé avec la découpe ou l'atelier ouvert (onglet Audio). Les autres écrans ne sont pas touchés. **rien**
- `app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt:3947` : marge du haut `safeDrawing` ajoutée quand la barre est cachée. Le panneau du tuto est dans `bottomBar`, donc pas de double marge. En Mode simple, la ligne « simple_audio_title » (retour + titre) reste au-dessus de la découpe : la place gagnée y est moindre qu'en Mode pro. **mineur**
- `app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt:1335-1338` (D3) : `pastEndClosed` est en `rememberSaveable` et indexé par `remix.setId` seul. La notice fermée ne revient plus pour cette chanson tant que l'activité vit ; elle revient après un arrêt complet de l'appli, et elle est aussi tue pour la même chanson dans un autre projet. Fermer par « Allonger » n'inscrit rien (voulu, semble-t-il). **mineur**
- `app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt:1338` : le `LaunchedEffect` appelle `dismissNotice()`, qui vide aussi `favoritesBeforeDelete` (annulation d'un favori supprimé). Seulement quand la notice est celle du dépassement : effet de bord négligeable. **mineur**
- `app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt:253, 352-357` (D1) : portée `own` enfant de celle du projet, `close()` l'annule. `tuto` est `remember(rhythmVm)` et son `DisposableEffect(tuto)` (`AppRoot.kt:2268`) est dans la même portée : un contrôleur fermé n'est jamais réutilisé. **rien**
- `app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt:1118` : `tick` relit `store.load(projectId)` à chaque passage (SharedPreferences en mémoire + décodage). `resume()` et `start()` écrivent `active = true` avant `look()`, donc pas de faux « quitté ». Coût faible, sur le fil principal. **mineur**
- `app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt:430, 487` (D2) : rangée du pouce fixe dès qu'une chanson est dans le projet, et montrée même avec `memoryProblem`. Dans ce cas seule « Découper la chanson » s'affiche (branche `cut != null`). **rien**
- `app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt:453, 565` (D6) : la portée passée est celle de l'écran. **rien**
- Fil audio : aucun fichier de `engine/` touché. **rien**
- Traces : ni PADDBG, ni DBGSHEET, ni `Log.` ajoutés dans `app/src/main` ni dans `app/src/benTest`. Textes d'interface en français, commentaires en anglais. **rien**

### Robot benTest

- `app/src/benTest/java/com/pocketstudio/bentest/Robot.kt:335` : le doigt `Portee` remplace le pilote pour **tous** les parcours (TOUT, SCENARIOS, GUIDES, essai éclair, écoute micro), pas seulement le paquet Remix. `click` et `longClick` lèvent maintenant une erreur sur une cible rognée à zéro (`Robot.kt:1211`). Un scénario d'un autre paquet qui passait en pressant une cible rognée deviendra rouge sur le téléphone. Non vérifiable sans jouer les autres paquets. **mineur (à surveiller à la première BenStudio Test)**
- `app/src/benTest/java/com/pocketstudio/bentest/Robot.kt:1220-1227` : `node()` lit l'arbre fusionné (`mergingEnabled = true`) et prend le dernier nœud trouvé. Une étiquette portée par un enfant fusionné n'est pas trouvée : `scrollTo` sort alors sans rien faire ni rien dire, là où l'ancien `InAppDriver.scrollTo` passait par `one(tag)`. Le `click` qui suit dira l'échec, mais pas le défilement manqué. **mineur**
- `app/src/benTest/java/com/pocketstudio/bentest/ScenariosRemix.kt:88` : le scénario « panneau » ne touche plus « Écouter » (`tap=board_play;sonne` retirés). Raison écrite (geste que le robot n'a pas). L'écoute depuis le panneau n'est plus vérifiée par aucun scénario Remix. **mineur (couverture perdue, à noter au tri)**
- `app/src/benTest/java/com/pocketstudio/bentest/ScenariosRemixMp3.kt:90` : « mes pièces » vérifie `^workshop_card_` au lieu de `^workshop_tile_` : la fiche de la chanson est vue, plus ses tuiles. Raison écrite (liste de 120 dp, pas de défilement). **mineur (vérification plus faible)**
- `app/src/benTest/java/com/pocketstudio/bentest/ScenariosRemixMp3.kt:73` : le pad live passe de `sonne;arreter;arret` à `crete;tap=live_pads_full_stop;arret` (pads en plein écran). Le son est toujours contrôlé, par la crête. **rien**
- `app/src/benTest/java/com/pocketstudio/bentest/ScenariosRemix.kt:23` : `MENAGE` avant « studio » ne contient que des `tapsi=` : sans effet quand rien n'est ouvert. **rien**

### Tests de forme

- `app/src/test/java/com/pocketstudio/bentest/RemixBancV374Test.kt:52-55` : les index sont cherchés après `tap=sons_Remix`. Un `tapsi=` absent donne `remix - 1` ou `notice - 1` et l'assertion échoue toujours. Pas affaibli. **rien**
- `app/src/test/java/com/pocketstudio/bentest/ScenariosRemixTest.kt:75` : plafond de gestes élargi (16 → 18 et 8 → 9). Suit le rangement ajouté. **mineur**
- `app/src/test/java/com/pocketstudio/bentest/ScenariosRemixTest.kt:105` et `ScenariosRemixMp3Test.kt:83-86` : les étapes de `MISE_EN_PLACE` et les `pasvu=` sont sautées avant de comparer. `MISE_EN_PLACE` a grossi de 5 à 12 entrées ; toutes sont des `tapsi=` de fermeture. Acceptable, mais chaque entrée ajoutée à cet ensemble échappe désormais à ces deux tests. **mineur**
- `app/src/test/java/com/pocketstudio/app/remix/RemixRecipesV36Test.kt:37-39` : `pasvu=` sauté en plus de `tapsi=`. Suit la recette. **rien**
- `app/src/test/java/com/pocketstudio/bentest/RemixParcoursVraieAppliTest.kt:182-187, 267` : `println` à chaque scénario (ligne 182, sans condition), plus un mode de mise au point (`ps.bench.styles`, `trace`, `DEBUG_TAGS`, liste des fenêtres). Ce sont des traces de mise au point restées dans un test. Contraire à « résumé des journaux ». **mineur**
- `app/src/test/java/com/pocketstudio/bentest/RemixParcoursVraieAppliTest.kt:145-196` : un seul test joue les 31 scénarios dans la JVM. Durée non mesurée ici : à vérifier contre la limite du lot de CI (moins de 30 minutes par job). **mineur (à mesurer)**

### Hors de la liste de fichiers donnée au relecteur

- `docs/DECISIONS.md` (+1 ligne), `docs/PROMESSES.md` (1 ligne réécrite), `docs/audits/ultra/EN-COURS.md` (+1 ligne) sont dans le diff. Ce sont des lignes de suivi du chef (ouverture du lot), sans code. À confirmer : venues de la base d'intégration ou écrites par le lot. **mineur**
- Tests neufs sous `app/src/test/` (PiecesChipBringsThemUpV376Test, RemixCutAtTheThumbV376Test, TutoQuitStaysQuitTest, PorteeDefilementTest, RemixParcoursVraieAppliTest, ReprisePourquoiV376Test) : dans la zone permise. **rien**

## Verdict

Aucun bloquant ni grave trouvé à la lecture. Le compteur `cutOnScreen` ne fuit pas et le retour conditionnel de `TallPage` est correct. Les tests de forme adaptés ne sont pas affaiblis au-delà du rangement ajouté.

Ce qui n'est pas vert :
- rien n'a été compilé ni joué par cette relecture ;
- deux vérifications du robot sont plus faibles qu'avant (« Écouter » du panneau, tuiles de « mes pièces ») ;
- `Portee` change le toucher de tous les paquets du robot, non rejoués ;
- traces `println` restées dans `RemixParcoursVraieAppliTest` ;
- durée de `RemixParcoursVraieAppliTest` non mesurée ;
- trois fichiers `docs/` hors de la liste dans le diff.

## Réponse du lot aux constats (correcteur, après la relecture)

- Trois fichiers `docs/` dans le diff : ils viennent du commit du chef `db9a1c9d` (base réelle de la branche, ouverture du lot), pas du lot.
- `RemixParcoursVraieAppliTest` : mesuré, 1 041 à 1 053 s (environ 17,5 min) pour les 31 scénarios sur cette machine ; à surveiller contre la limite de 30 min du job. Les lignes `println` restent : une ligne par scénario, et le détail seulement quand un scénario n'est pas vert ; c'est ce que le chef lira si le pilote rougit en CI.
- « Écouter » du panneau et tuiles de « mes pièces » : vérifications plus faibles, assumées et écrites dans les recettes ; à reprendre au tri.
- `Portee` pour tous les paquets du robot : non rejoué hors Remix (voir « non prouvé »).

## Preuve des 31

- Pilote `RemixParcoursVraieAppliTest` (le vrai `AppRoot`, les vraies recettes du robot, Robolectric) : 31/31 verts en un seul passage sur un téléphone court (360 × 780 dp, code `ca41ecad`), aucun tuto revenu.
- Contre-épreuve sur le téléphone de référence des sièges (392 × 852 dp, code `bf40651a`, réglage provisoire non commité) : 31/31 verts en un seul passage.
- Le passage à 780 dp n'a pas été rejoué après `bf40651a` : ce commit ne change rien sous 852 dp (les deux pages y prenaient déjà toute la hauteur).
- Voisins : `com.pocketstudio.app.remix.*` (135 classes), `MyPiecesHalfSheetTest`, `PorteeDefilementTest`, tests de forme du robot : verts. `shards.py selftest` : OK.

## Ce qui n'est pas prouvé ici

- Le son réel et la séparation des deux vrais MP3 (le pilote joue un moteur factice et des chansons d'essai).
- Le téléphone réel : sa hauteur d'écran (seules 780 et 852 dp sont jouées), barre d'état, mise en veille, mémoire, reconstruction réelle de l'activité (D1), défilement animé, durées d'appui, jeu de départ des pads, nombre de pads libres, position de lecture réelle pour « Couper ici ».
- Le chemin Passage / Remise du vrai robot (le pilote appelle les recettes, pas l'enchaînement de relance).
- Les autres paquets du robot (TOUT, GUIDES, éclair, micro) avec le nouveau doigt `Portee`.
- La notice « dépasse » après un arrêt complet de l'appli (la mémoire de fermeture vit avec l'activité).
- Les tuiles de « Mes bouts » dans p_melange (seule la fiche de la chanson est vue).

## Signalements hors liste (non corrigés)

- Demi-feuille « Mes bouts » sur téléphone court : seul l'en-tête de la chanson se voit, les bouts sont sous le pli (`WorkshopScreen.kt`, `MyPieces.kt`).
- La Découpe ne prend toute la hauteur que sous 852 dp ; à 852 dp et plus elle reste sous les barres (mise en page des tests du pouce gauche).
