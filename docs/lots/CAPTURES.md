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
| scale130/* | 60+ | fr_learn_midi_hint, nl_learn_midi_panel | même cause que les écrans d'origine (barre, guide, tuto) ; mise en page à 130 % |
| tour10/mix_pro_360_200_fr | 1 | elle-même | ligne Guide sur une seule ligne (« Guide · Ajoute … ») au lieu de deux |
| i18n/* | 25 | hi_rhythm, hi_session, ar_session, ja_welcome, nl_rhythm | réorganisation de l'écran session (parties repliées, lot cm), « Alle pads » sur sa ligne, flèche de défilement des puces ; textes dans la bonne langue |
| tablet8/* | 41 | live_grid, projects, top_bar | barre du haut étroite : le dossier seul, sans nom (voulu, Tour11TopBarNameTest « A bar too narrow shows the folder alone ») ; puces « Pistes » ; reste au pixel près |
| tablet/* | 20 | nav_mix, nav_structure | différences de quelques pixels (lignes, badges) ; même barre du haut |
| sizes/* | 7 | compact_cut_structure | durées des bouts non choisis grisées |
| tour9_* (racine), tour9/*, tour9-L8/* | 14 | l5a_ready_pro_100, l6_360dp_200pc_ar_structure_after_adds, l6_411dp_scene_menu_rename, d06_dotted_notes_simple_fr_200, share_ar | barre du haut compacte (« Mon morceau » à côté du dossier), puce « Simple » orange, puce « Son » dans la rangée des pistes, partage arabe : une ligne de moins |
| tour10-L4/* | 2 | f107_saved_130 | « 120 BPM » sur deux lignes, « Intro mes. 1/8 » (ee1d210f : la barre garde « mes. ») |
