# Lot FIN — rapport (correcteur, tour 10)

Branche `eq/lot-fin`. Rouge `4019bd8f`, vert `e212f361`.

## F060r — synthwave, « Tom » et pas « Rim »
- Reproduit (lecture) : la ligne de recette synthwave `Line(Role.Perc, "....XxXx", "Un petit roulement de toms…", voice = 8)`
  tombe sur le pad des percussions, que l'écran nomme « Rim », alors que la consigne parle du pad des toms.
- **Bloqué, hors liste : `scripts/packs/recipes/bass.json`.** `StyleRecipes.kt` est généré depuis ce fichier
  (`StyleRecipesUpToDateTest` refuse une retouche à la main) ; la vraie réparation passe le rôle perc → tom dans la
  recette source, et change aussi le rendu du style (place, niveau, arrangement), donc un rejeu d'écoute.
  Rien n'a été touché pour F060r.

## mo27 — « ce qui ouvre autre chose a la forme LinkRow »
Une ligne par écran :
- **part_sheet** (PartSheet.kt) : « Ce qui joue » ouvre une autre feuille → LinkRow pleine largeur (icône, ›).
  Renommer, Monter, Descendre, Dupliquer, Insérer, Retirer, Fermer, OK agissent sur place → boutons normaux.
- **pad_sound** (RhythmScreen.kt, carte du pad ; PadSound.kt n'a pas d'interface) : « Dossier » et « .zip » ouvrent
  les fichiers du téléphone → deux LinkRow côte à côte. Modifier / Retirer / Rééchantillonner / Annuler agissent
  sur place → inchangés.
- **library_queue** (LibraryScreen.kt) : « Arrêter » agit sur place → inchangé. Sur le même écran, « Voir ses sons »
  d'un pack ouvre ses sons → LinkRow sous la ligne du pack (« Supprimer » reste un bouton rouge).
- **masterpro_panel** (MasterPro.kt) : « Retirer » (référence) agit sur place ; « Référence » est déjà un bouton
  à contour → rien à changer.
- **my_sounds_edit** (MySoundsOnKeys.kt, LibraryScreen.kt) : Supprimer / Annuler agissent sur place ou confirment ;
  MySoundsOnKeys.kt n'a que des tuiles → rien à changer.
- **midi** (MidiScreen.kt) : Connecter, Déconnecter, Retirer, Annuler agissent sur place → rien à changer.
- **Rythme** (RhythmScreen.kt) : relance, mesures, Remplir, Décalage, Effacer, longueur, swing, roulements,
  « avancé » agissent sur place → inchangés ; seuls Dossier / .zip (carte du pad) changent.

Garde-fou : `LinkRowEverywhereTest` (section 3) liste désormais `part_what_plays_`, `library_show_`, `import_folder`,
`import_zip` ; rouge avant (4 « Not a LinkRow »), vert après.

## Tests
- `LinkRowEverywhereTest` vert.
- Captures réenregistrées et regardées entières : part_sheet, pad_sound, library, library_queue, library_search,
  rhythm_triplets, rhythm_triplet_menu, rhythm_velocity, scale130/fr_pad_sound (seul changement : la nouvelle rangée
  ou la hauteur qui suit).
- `verifyRoborazziDebug` (ScreenshotTest, UiScaleScreenshotTest et voisines) : 35 écarts **déjà présents sur la base
  639e90ff** (vérifié par `git stash`), pas de ce lot : toutes les TabletScreenshotTest, MySoundsScreenshotTest
  (remixDestination, mySoundsLibrary, mySoundsEdit, remixHome), Tour9L15CapturesTest, Tour9L4CapturesTest… (ex. tablette :
  « Mode de ce projet » contre « morceau »). Non réenregistrées : hors liste.
- `python3 scripts/ci/shards.py policy` : OK.
- `scripts/bench/selftest.sh` : vert sur 5fe41b18 (382 verts, 0 rouge, 0 en quarantaine, 166 sautés).
- Tuto non touché : pas de tuto-sweep.

## Relecture neuve (sous-agent à l'aveugle)
RAS : mêmes actions, mêmes testTags, même condition d'affichage de « Voir ses sons », imports et mises en page
corrects ; le test était bien rouge sur la base. Réserve notée : `LinkRowEverywhereTest` cherche `LinkRow(` dans
les 600 caractères avant le tag ; pour `import_zip`, la rangée « Dossier » juste au-dessus tombe dans cette fenêtre
(un retour du seul « .zip » en TextButton passerait). Faiblesse du test, pas de l'appli ; laissée en l'état.
