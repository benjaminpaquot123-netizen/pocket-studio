# Lot CAPTURES : réenregistrement des captures périmées

Base : intégration 42ea0fac2. Source : CI 930 (paquet cm), « captures 545 périmées »
(résumé CI : 510 changées, 35 ajoutées, 460 inchangées, 90 enregistrées ; toutes les
différences < 1 % des pixels, médiane 0,031 %).
Méthode : `recordRoborazziDebug` par les 6 lots de classes de la CI, puis chaque groupe
regardé en paires avant (git HEAD) / après (nouvel enregistrement), images entières.

## K2 : groupes regardés (groupe, nombre, cause)

| Groupe | Nb | Paires regardées | Cause attendue |
|---|---|---|---|
| acid_* (racine) | 3 | acid_pro_sons, acid_simple_editor | barre du haut Pro compacte (titre + BPM sur une ligne) ; lot cm (repli des parties, barre « mes. ») |
| nav/guide_* | 9 | guide_back, guide_panel | « Volume · Batterie » → « Volume », « partage » au lieu de « export », bouton « Écouter seul » neutre ; lots guide/tuto (CM D1-D4, C9) |
| nav/rythme_empty_project, nav/alone_*, nav/sheet_*, nav/simple_mix* | 12 | rythme_empty_project | « Sauvegardé » affiché, noms des pads réduits pour tenir dans la case, « PAS : … » sur sa ligne ; lot cases entières au-dessus du panneau tuto (b6f35d51) |
| partage/* | 8 | 130_loop_pro, 130_ready_song | « La suite », « Nom du morceau », message de fin qui dit le fichier et son dossier (C9, 5f5483cc), nom demandé (P-g12) |
| padlive* (racine) | 12 | padlive_small | étoile → « Défi » avec libellé ; petites retouches de la grille |
| scale130/* (lots 1-2) | ~60 | fr_learn_midi_hint, nl_learn_midi_panel | même cause que les écrans d'origine (barre, guide, tuto) ; mise en page à 130 % |
| tour10/mix_pro_360_200_fr | 1 | elle-même | ligne Guide sur une seule ligne (« Guide · Ajoute … ») au lieu de deux |
| i18n/* | 25 | hi_rhythm, hi_session, ar_session, ja_welcome, nl_rhythm | réorganisation de l'écran session (parties repliées, lot cm), « Alle pads » sur sa ligne, flèche de défilement des puces ; textes dans la bonne langue |
| tablet8/* | 41 | live_grid, projects, top_bar | barre du haut étroite : le dossier seul, sans nom (voulu, Tour11TopBarNameTest « A bar too narrow shows the folder alone ») ; puces « Pistes » ; reste au pixel près |
| tablet/* | 20 | nav_mix, nav_structure | différences de quelques pixels (lignes, badges) ; même barre du haut |
| sizes/* | 7 | compact_cut_structure | durées des bouts non choisis grisées |
| tour9_* (racine), tour9/*, tour9-L8/* | 14 | l5a_ready_pro_100, l6_360dp_200pc_ar_structure_after_adds, l6_411dp_scene_menu_rename, d06_dotted_notes_simple_fr_200, share_ar | barre du haut compacte (« Mon morceau » à côté du dossier), puce « Simple » orange, puce « Son » dans la rangée des pistes, partage arabe : une ligne de moins |
| tour10-L4/* | 2 | f107_saved_130 | « 120 BPM » sur deux lignes, « Intro mes. 1/8 » (ee1d210f : la barre garde « mes. ») |
| cut_screen*, library_*, lying/*, learn_* (racine) | 10 | cut_screen, library_shelves, take_sheet_ui130, learn_midi_hint | « projet » → « morceau » (fiche de prise), espacements des rayons, panneau des potards remonté ; durées des bouts non choisis grisées |
| partage/tabA11_* | 5 | tabA11_130_ready_song | message de fin qui dit le fichier et son dossier (C9) |
| tablet/* (lot 3) | 27 | rhythm, guide_card | « Tous les pads » sur sa ligne, « Volume » sans nom de piste, barre du haut compacte |
| tour6/* | 3 | shell_guide_panel_end_pro_100 | différence de quelques pixels (« Suivre » coupé pareil avant/après) |
| scale130/fr_* (lot 3) | 6 | fr_song_chords_strip, fr_drum_poly_chance | voir SUSPECT pour fr_song_chords_strip ; les autres : mêmes causes que les écrans d'origine |
| i18n/de_*, i18n/pseudo-rtl_* (lot 4) | 10 | de_session, pseudo-rtl_rhythm | session : parties repliées (lot cm) ; « Tous les pads » sur sa ligne ; textes dans la bonne langue |
| nav/* (lot 4) | 7 | launch, structure | carte « Continuer » sans « · 3 parties » ; le reste au pixel près |
| tabA11/* | 41 | nav_live, 130_nav_live, land_nav_structure | « mesure » → « Arrêté » sur le bouton d'arrêt du Live ; quelques pixels |
| tablet8/land_* | 23 | land_top_bar | barre étroite : le dossier seul (voulu, Tour11TopBarNameTest) |
| tablet/*, sizes/large_*, tour9_l5a_acid_ar_* (lot 4) | 8 | simple_mix, large_padlive, acid_ar_pro_130 | différences de quelques pixels ; arabe : une ligne de texte de moins |
| scale130/fr_* (lot 4) | 6 | fr_take_picker | « Écouter seule » neutre, « Nouvelle prise » sur une ligne |
| tour10/roll_360_200_de, tour10-L4/f105_tuto_130 | 2 | les deux | « Einfach » orange ; tuto 130 % au pixel près |
| my_sounds_*, remix_*, projects_new*, wizard_pad, library_style_offer, tuto_app_* (racine, lot 5) | 13 | my_sounds_library, remix_home, projects_new, wizard_pad, library_style_offer, remix_board_button, tuto_app_bass | « Nom du morceau » en tête de Nouveau morceau (P-g12) ; « chansons » au lieu de « morceaux » dans Séparer ; son conseillé du style House (Hoover) ; tailles des packs mises à jour ; noms plus longs dans la bibliothèque |
| nav/land_guide_*, scale130/fr_guide_* | 18 | land_guide_panel, fr_guide_card | « Volume » sans nom de piste (lots guide) |
| scale130/nl_nav_* | 22 | nl_nav_launch | carte « Doorgaan » sans nombre de parties ; texte néerlandais |
| tour7/guide2_* | 10 | guide2_guide_pro_130, guide2_plus_simple_100 | « mes. 83/176 », « Sauvegardé » coché ; quelques pixels |
| tour9_l5a_* (racine, lot 5), tour10/roll_360_200_fr | 7 | acidwords_pro_130, ready_simple_130, roll_360_200_fr | « Y aller » au lieu de « Je le fais », kit de 5 Mo ; barre du haut compacte ; « Simple » orange |
| tablet/* (lot 6) | 53 | song_chords_strip, sheet_layers, land_session, land_nav_plus_settings | session : horloge et « Accords du morceau » passés sous la liste des parties (lot cm) ; « Volume » seul ; barre du haut compacte |
| i18n/ar_*, de_*, hi_guide_* (lot 6) | 8 | ar_guide_card, ar_simple_mix | « Jump-up DnB » entier, « Sauvegardé » ; textes dans la bonne langue |
| nav/land_*, nav/pad_*, nav/rhythm_scrolled_under_part, nav/simple_track_delete | 15 | land_live, pad_sound_name_whole, rhythm_scrolled_under_part, simple_track_delete | « Arrêté » sur le bouton d'arrêt, « Sauvegardé », « Tous les pads » sur sa ligne, « Écouter seule » neutre |
| remix_*, piano_roll_tout_voir (racine, lot 6) | 7 | remix_song_mix, remix_stem_edits, piano_roll_tout_voir | « chanson » au lieu de « morceau » ; quelques pixels |
| sizes/medium_*, scale130/fr_simple_mix*, tabA11/130_land_* | 17 | medium_padlive, fr_simple_mix_muet, 130_land_nav_mix | quelques pixels ; flèche de défilement des pistes |

## K3 : SUSPECT, non enregistrés (un lot à part)

| Capture | Ce qu'on voit |
|---|---|
| scale130/fr_song_chords_strip.png | Le test (WriteScreenshotTest.songChordsStrip) montre « la carte du morceau avec « Accords du morceau » sous son horloge ». Après : ni « Accords du morceau », ni « 20 mesures · 0:39 » ; seules les parties A/B/C. Le bandeau, sujet de la capture, est sorti de l'écran : la tablette (tablet/song_chords_strip) montre que l'horloge et le bandeau sont passés sous la liste des parties ; à 130 % sur téléphone, ils tombent hors de la vue capturée. (La version nl l'avait déjà perdu avant ce lot.) |
| tour10-L4/f105_tuto_200.png | Tour10CoquilleTopBarTest à 200 % : le sujet est l'indicateur du haut (« Partie … mes. … »). Après : le panneau Guide ouvert prend tout l'écran, la barre du haut et l'indicateur sont hors écran ; on ne voit qu'un « Guide » et un grand vide au-dessus des onglets. (Le test passe, l'indicateur existe hors de la vue.) |
| nav/land_guide_plan.png | Relecture neuve : la nouvelle flèche de défilement des puces recouvre la fin de « Boucle » (« Boucl› »). Chevauchement : version d'avant gardée. |
| nav/rhythm_scrolled_under_part.png | Relecture neuve : « Tous les pads » sur sa ligne pousse la rangée « Décalage / Effacer » à moitié sous la barre Guide (entière avant). Élément à demi caché : version d'avant gardée. |

Changements vus à la relecture, sans cause écrite plus haut (pas suspects, enregistrés) :
tablet/land_nav_guide_ready (piste « Piano » devenue « Stabs », lignes « Filtre Coupure » / « Coupure ») ;
nav/sons_synth_take (« mes. 1/4 » → « en boucle 1/4 ») ; tablet/nav_launch (couleurs des cartes Remix et Défis).
Cause probable : lots déjà entrés dans l'intégration (contenu de démo, barre « mes. », couleurs) ; à confirmer par le tri.

## K4 : orphelines

0. Le réenregistrement a réécrit les 983 PNG de app/screenshots (date de modification de chacun
postérieure au début du lot 1) : chaque PNG est produit par un test. Rien supprimé.

## K1 / K5 : 2e passage (compareRoborazziDebug, 6 lots de la CI)

Lot 1 : 0 différente. Lot 2 : 3 (instables). Lot 3 : 1 (SUSPECT). Lot 4 : 1 (SUSPECT). Lot 5 : 0. Lot 6 : 0.
Plus les 2 SUSPECT de la relecture, gardés à l'ancienne version (différeront aussi).
Hors app/screenshots : 13 « ajoutées » en lots 3 et 5 (app/build/outputs/roborazzi/tour9-L4/*, tour9-L15/*),
et en CI les app/build/l5b-captures/f0xx_* : ces tests écrivent sous build/, elles reviennent « ajoutées » à
chaque CI neuve ; impossible à régler dans les fichiers de ce lot (il faudrait changer les tests).

### Instables

| Capture | Ce qui bouge |
|---|---|
| tour9_l6_360dp_scene_menu_rename.png, tour9_l6_360dp_200pc_ar_scene_menu_rename.png, tour9_l6_411dp_scene_menu_rename.png | le bouton « + A » : effet d'appui pris à un instant différent (0,0004 à 0,0015 %) |
| tour7/guide2_guide_pro_130.png, guide2_plus_pro_100.png, guide2_plus_pro_130.png | écrites directement par Tour7Guide2LookTest à chaque passage : tête de lecture déplacée d'un pixel, fond de l'onglet Mix ; version enregistrée gardée |

## Bilan

Enregistrées : 523. SUSPECT : 4. Instables : 6. Orphelines : 0.
Relecture neuve (sous-agent, 20 paires) : OK, ses 2 remarques de chevauchement passées en SUSPECT ci-dessus.

## Suite (lot CAPTURES-SUITE, branche eq/captures-suite)

| Défaut | État | Ce qui a changé |
|---|---|---|
| S1 | fait | Structure (Mode simple) : la pendule du morceau et la bande des accords passent au-dessus des parties ; des parties aux mêmes accords tiennent sur une seule ligne (`sameChordsTogether`, SessionScreen.kt). Test : WriteScreenshotTest.songChordsStrip (les vérifications vivent dans la capture déjà recensée). |
| S2 | bloqué | Cause dans `ui/Spaces.kt` (hors liste) : à 200 %, chaque onglet a moins de 52 dp, `CompactBarItem` garde `fillMaxHeight()` dans la NavigationBar, la barre d'onglets s'étire (684 px sur 780) et recouvre la barre du haut. Appelé depuis AppRoot.kt (bottomBar). |
| S3 | bloqué | Le fondu qui mange « Boucle » vient de `Modifier.fadingHorizontalScroll()` (ui-components FadingScroll.kt) posé dans `session/TimelineScreen.kt` (TimelineTools) ; GuideNav.kt n'y est pour rien. Deux fichiers hors liste. |
| S4 | fait | Carte des pas : « Tous les pads » reste à côté d'un en-tête de deux lignes entières (aucun mot coupé), au lieu de prendre une ligne à lui ; la carte ne grandit plus et « Décalage / Effacer » reste entier au-dessus de la barre Guide (RhythmScreen.kt, `HeadBesideChip`). À 200 % sur 360 dp, l'en-tête ne tient pas : la puce reste dessous, comme au tour 9. Test : Tour9L4CapturesTest.allPadsStaysBesideATwoLineHead ; capture nav/rhythm_scrolled_under_part. |
| I1 | fait | Tour9L6ScreenshotTest attend la fin de l'effet d'appui de « + A » et de l'ouverture du menu (horloge avancée de 3 s) avant chaque capture ; aucun seuil élargi. |
| I2 | fait | Tour7Guide2LookTest ne passe plus par `HumanTester.shot` (qui force l'écriture) : capture Roborazzi normale (enregistrée au record, comparée au compare), morceau arrêté avant la photo, tête de lecture immobile. |
| B1 | fait | Tour9L4CapturesTest, Tour9L15CapturesTest, Tour9L5bTutoCapturesTest écrivent sous `app/screenshots/tour9-L4`, `tour9-L15`, `tour9-L5b` (35 références commitées) au lieu de `build/` : une CI neuve les compare au lieu de les compter « ajoutées ». Choix du circuit normal plutôt qu'une exclusion : ces écrans (rythme 360 dp, panneau du tuto en 6 langues) méritent d'être comparés. Chaque classe vérifie que ses références existent. |
| R2 | fait | Feuille de partage d'un projet du tuto en parcours drill : la cible dite est −8,5 (celle de l'export), plus −9. `shareExportLufs(project, courseStyle)` lit le style du parcours (`RhythmViewModel.courseStyleForTest` en test). Test : export/CapturesSuiteR2ShareTargetTest. |

**Relecture neuve (CAPTURES-SUITE)** : rien de grave. Points mineurs laissés :
- La bande des accords compte des groupes et non des parties (« et %d autres parties », `take(6)`) : le texte vit dans `SongChords.kt`, hors liste.
- Le titre d'une ligne fusionnée n'a pas de `maxLines` : il peut prendre trois lignes (capture nav/alone_tracks).
- `RhythmViewModel.courseStyleForTest` sert aussi en production et n'est pas un état Compose (fichier hors liste).
- La garde « deux lignes » de `HeadBesideChip` suppose un simple Text en en-tête.
- Tour9L4 ne prouve pas que l'en-tête passe bien sur deux lignes ; R2 ne remet pas `setCourseStyle(null)` dans un `finally` ; les tests `referencesAreKept` vérifient seulement la présence des fichiers ; un import mal rangé dans WriteScreenshotTest.
- Captures en retard sur la base, laissées telles quelles (hors de mes écrans) : `tour10-L4/f105_tuto_200` (l'écran de S2 à 200 %) et `nav/land_guide_plan` (barre latérale « ⋮ », « Volume »). Petit bruit au compare (au plus 5 niveaux, 0 pixel au-delà de 8) sur `tour9_l6_*_scene_menu_rename` et `tour7/guide2_plus_pro_*`.
