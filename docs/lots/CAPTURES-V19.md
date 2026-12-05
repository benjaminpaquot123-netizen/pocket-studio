# Lot CAPTURES-V19 : captures de référence remises à jour

Source : CI 1019 (paquet t144, sha 0627e8d8), artefact `screenshots-diff` : 1108 captures, 236 « changed », 0 « added », 80 « recorded » (fichiers `tmp/` et `tour10/roll_*` écrits par les tests eux-mêmes, hors liste, ignorés).
Base : `origin/ccr-80af1a1b-mn0wec` (6ea2fec35). Branche : `eq/captures-v19`.

## Méthode
- Enregistrement par les lots de classes de la CI (`-Proborazzi.test.record=true -Pshard.classes=…`). Passe 1 : 61 classes ; passe 2 : 74 classes (les sous-classes oubliées par la passe 1, aucune classe jouée deux fois sur un même fichier).
- On ne garde que les 236 fichiers de la liste de la CI ; 8 fichiers réécrits hors liste sont remis comme avant (nav/land_guide_spot, remix_stem_edit_menu, tabA11/130_land_nav_sheet_pad, tabA11/130_nav_simple_song, tablet/nav_plus, tour10/mix_pro_360_200_fr, tour10/roll_360_200_fr, tour7/guide2_plus_pro_100).
- Chaque paire regardée en image entière : avant (git HEAD) | après | différence en rouge.
- Réenregistrées : 235. SUSPECT, gardée comme avant : 1.

## K2 : groupes regardés

| Groupe | Nb | Paires regardées | Cause attendue (lot entré) |
|---|---|---|---|
| Partager (partage/*, share_sheet*, nav/sheet_share, *_nav_sheet_share, *_loop_*) | 13 | toutes | L34 REV-242 « Enregistrer autrement » (2353074d, 43e7ef94) ; ligne de renommage « X » en « Y » et passages (0b8c1cd4, Trap N3 / T14 N16) ; L19 ligne courte (9fee3793). Feuille en pleine hauteur avec « La suite » : cohérent |
| nav/simple_send, tabA11 / tablet *_simple_send | 4 | toutes | même lot Partager : ligne « Tout est prêt » sur deux lignes, boutons décalés |
| Accueil (welcome, projects_new, tuto_new_project, brand, i18n/*_welcome, tablet welcome) | 23 | toutes | « une batterie et un synthé attendent les tiennes » (e555b6fd, Acidcore grave 3 / TUTO-ECRANS-2) ; i18n : même texte traduit, retour à la ligne |
| Bandeau du Guide (guide_check, scale130 fr_guide_check) | 4 | toutes | L24 REV-178 : « Le Guide n'a pas pu écouter le morceau ici. » dit une fois (db3b010b) ; effet de l'environnement de test, attendu |
| Structure (structure, guide_spot, scene_menu_rename, alone_tracks, guide2_*, tablet/session, session i18n, tour9_l6 ar) | 45 | toutes les grandes, 1 sur 3 des petites | « 2 mes. · × 2 » au lieu de « × 2 · 2 mes. », « × 1 » caché, parties répétées regroupées « Cacher les bouts (n) », partie « J · Fin » de la démo, « Mesures » (93d706ce outils de la ligne du temps ; 5012d766 REV-248 rien de coupé à 200 %) |
| Sons et synthé (sons_synth, synth*, synth_chord_pads, instruments, play_panel, record_bar, tracks, timeline, song_chords_strip, *_keys, acid_simple_clavier, what_plays, tablet/tablet8/scale130/i18n) | 78 | une par appareil et par langue | L25 (e245c27e) : « Pads » devient « Pads d'accords », bande des sons défilée jusqu'au son choisi avec « ‹ » ; décalage de 1 à 2 px de la barre du bas |
| stem_board_selection (+ tablette) | 2 | toutes | puce « Choisir le pad » (d2b4f2c9, REV-196, L23) + traduction b6bd6704 |
| Mix (mix*, tour9/mix_simple) | 15 | 6 | « Tout à zéro » devient « Tout remettre » ; libellés du Mix revus (même vague de textes que la ligne du temps, 93d706ce) |
| Aide et tuto (help_labels, help_page, tuto_chapters, tuto_step_pro, nav/alone_card) | 6 | toutes | libellés d'aide (« Jouer · appui long : Fill », « Enregistrer », « MONTRER LE BOUTON ») ; help_page : 0 px de différence (bruit de rendu) |
| Fichiers et historique (t13_stems_file*, masterpro_file, sheet_history, bug_sheet*) | 18 | 8 | « du projet » devient « du morceau » ; ordre des noms dans l'historique ; texte « Ce qui sera envoyé » remis à la ligne |
| Divers (ecrans-restes/timeline_tools_200, tour9_l5a_*, tour6/shell_keys_simple_100, l17, sizes, tour9-L4/L8) | 28 | 12 | mêmes causes (ligne du temps 93d706ce, REV-248), décalages de 1 à 2 px |

## K3 : SUSPECT (non réenregistrée)

| Capture | Ce qu'on voit |
|---|---|
| partage/130_loop_pro.png | En Pro à 130 %, la feuille Partager perd toute la ligne « Volume visé », la vérification « Pas encore de morceau », « Vidéo » et « Autres fichiers » ; grande zone sombre vide en bas. Contredit le test (en Pro, la feuille montre aussi le volume visé) et le code (en Pro, la ligne du volume est toujours là). À regarder par un correcteur de la feuille Partager. |

La CI suivante doit lire 0 capture périmée, hors cette SUSPECT.

## Relecture neuve (10 paires tirées au hasard, sous-agent neuf)

| Capture | Changement vu | Verdict |
|---|---|---|
| instruments.png | « Pads » devient « Pads d'accords » | OK |
| nav/land_guide_plan.png | barre de la ligne du temps en icônes seules, « Boucle » n'est plus coupé ; piste « Volume » | OK |
| bug_sheet_crash.png | « Joindre le projet » devient « Joindre le morceau » | OK |
| nav/land_simple_keys.png | « Pads d'accords », barre resserrée sans rien couper | OK |
| nav/guide_ready.png | Guide 25 % devient 23 % | OK |
| nav/land_sons_synth_take.png | « Pads d'accords » | OK |
| mixer_export.png | « AUTRES FICHIERS » devient « ENREGISTRER AUTREMENT » | OK |
| nav/alone_card.png | « VOIR LE RÉGLAGE » devient « MONTRER LE BOUTON » | OK |
| nav/land_guide_panel.png | même barre compactée, rien de coupé | OK |
| tabA11/130_nav_structure.png | barre en icônes seules, plus rien de caché | OK |

Point mineur vu par la relecture (pas un défaut de capture) : dans la nouvelle barre de la ligne du temps, l'icône courbe n'a pas de fond en pastille, contrairement à ses voisines.

## Vérification (verifyRoborazziDebug, 74 classes touchées)
5186 tests, 2 rouges :
- partage/130_loop_pro.png : la SUSPECT ci-dessus, attendu.
- nav/land_guide_check.png : instable selon l'ordre des tests. Classe seule (GuidePhoneLandscapeScreenshotTest) : verte, avec le bandeau « Le Guide n'a pas pu écouter le morceau ici. ». Jouée après d'autres classes dans la même JVM : le bandeau n'apparaît plus (le message « dit une fois », L24 REV-178, garde un état d'une classe à l'autre). Capture gardée avec le bandeau. À corriger côté test (remettre l'état « déjà dit » à zéro entre les tests), hors de ce lot.
