# BenStudio Test : tout tester

## En bref

- 246 tests prévus, 30 joués, 216 pas encore joués.
- 6 verts.
- 2 vrais bugs de l'appli : Correctif N29 : le bouton Son de la piste, Correctif P-g12 : le nouveau morceau demande son nom.
- 22 mis de côté, ce n'est pas l'appli : 11 ratés à cause du robot, 11 non concluants.
- À faire ensuite : relance « Tout tester », il reprend où il s'est arrêté ; envoie ce rapport, les bugs de la liste sont à corriger.

**Retest : 245 étapes**

- Version : 0.22.1 (20)
- Commit : f2dea9401
- Appareil : Xiaomi 2611FPNFAG
- Android : 17 (API 37)
- Date : 2026-12-05 15:43
- Rapport : partiel : 19 sur 246

**Verdict : 6 réussies, 13 ratées, 0 plantage, 11 non concluantes, 216 pas faites**

**Feux : 6 verts, 0 orange, 13 rouges, 11 non concluantes, 216 pas faites**

| Étape | Feu | Résultat | Durée | Ce qu'il a vu |
|---|---|---|---|---|
| Ouverture du studio | 🟢 vert | ✅ réussie | 12 s | premier lancement (« Plus tard »), studio ouvert en Mode simple |
| Correctif REV-73 : une partie vide se supprime | ⚪ non concluant (« top_scene » introuvable (nothing tagged top_scene after 3000 ms)) | ⚪ non concluant | 5 s | non mesuré : « top_scene » introuvable (nothing tagged top_scene after 3000 ms) |
| Correctif LOT-AIDE-2 : le « ? » du Pad Live | 🟢 vert (padlive_title là ; help_Pad Live là ; padlive absent) | ✅ réussie | 3 s | vérifié : padlive_title là ; help_Pad Live là ; padlive absent |
| Correctif FIX-ER2 : Mes projets couché | 🟢 vert (project_wizard là ; project_new là ; project_import là) | ✅ réussie | 7 s | vérifié : project_wizard là ; project_new là ; project_import là |
| Correctif N29 : le bouton Son de la piste | 🔴 rouge (rien de « ^track_sound_ » à l'écran [écran : track_bar,sons_Rythme,sons_Acide,sons_Audio,sons_Remix,track_bar_more,track_bar_more_icon,part_header]) | ❌ ratée | 4 s | rien de « ^track_sound_ » à l'écran [écran : track_bar,sons_Rythme,sons_Acide,sons_Audio,sons_Remix,track_bar_more,track_bar_more_icon,part_header] |
| Correctif L22 : le titre du Pad Live en grande police | ⚪ non concluant (police à 1.0, pas en grande police) | ⚪ non concluant | 0 s | non mesuré : police à 1.0, pas en grande police |
| Correctif T14-N30 : « + Piste » en grande police | ⚪ non concluant (police à 1.0, pas en grande police) | ⚪ non concluant | 0 s | non mesuré : police à 1.0, pas en grande police |
| Correctif CS-G2 : Dubstep en une touche | 🟢 vert (projects là ; one_touch_styles là ; one_touch_dubstep là) | ✅ réussie | 3 s | vérifié : projects là ; one_touch_styles là ; one_touch_dubstep là |
| Correctif CS-G2 : partir de zéro propose un style | 🟢 vert (projects là ; start_empty_style là) | ✅ réussie | 2 s | vérifié : projects là ; start_empty_style là |
| Correctif CS-G1 : longueur Moyen dans l'assistant | ⚪ non concluant (« wizard_style_techno » introuvable (nothing tagged wizard_style_techno after 3000 ms)) | ⚪ non concluant | 8 s | non mesuré : « wizard_style_techno » introuvable (nothing tagged wizard_style_techno after 3000 ms) |
| Correctif P-g12 : le nouveau morceau demande son nom | 🔴 rouge (« new_project_name » n'apparaît pas [écran : track_bar,sons_Rythme,sons_Audio,sons_Remix,track_0,track_add,track_bar_more,track_bar_more_icon]) | ❌ ratée | 6 s | « new_project_name » n'apparaît pas [écran : track_bar,sons_Rythme,sons_Audio,sons_Remix,track_0,track_add,track_bar_more,track_bar_more_icon] |
| Correctif P-g15 : limiteur coupable dans Partager | 🟢 vert (share_sheet là ; share_target_OFF là) | ✅ réussie | 1 s | vérifié : share_sheet là ; share_target_OFF là |
| Correctif CS-9 : ▶ d'une partie la fait jouer | ⚪ non concluant (« tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure)) | ⚪ non concluant | 0 s | non mesuré : « tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure) |
| Correctif P-g7 : la fiche de partie reste ouverte | ⚪ non concluant (« tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure)) | ⚪ non concluant | 1 s | non mesuré : « tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure) |
| Correctif CS-5 : la fiche de partie dit « Fait » | ⚪ non concluant (« tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure)) | ⚪ non concluant | 0 s | non mesuré : « tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure) |
| Correctif CS-7 : retirer une partie demande confirmation | ⚪ non concluant (« tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure)) | ⚪ non concluant | 0 s | non mesuré : « tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure) |
| Correctif P-G2 : le bouton ajuster de la chronologie répond | ⚪ non concluant (« tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure)) | ⚪ non concluant | 0 s | non mesuré : « tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure) |
| Correctif P-g10 : renommer une partie depuis la chronologie | ⚪ non concluant (« tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure)) | ⚪ non concluant | 1 s | non mesuré : « tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure) |
| Correctif SON-v15 : jungle joue sans trou | 🔴 rouge (« style:jungle » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop]) | ❌ ratée | 0 s | « style:jungle » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop] |
| Correctif SON-v15 : afrobeats joue sans trou | 🔴 rouge (« style:afrobeats » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop]) | ❌ ratée | 0 s | « style:afrobeats » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop] |
| Correctif SON-v15 : phonk joue sans trou | 🔴 rouge (« style:phonk » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop]) | ❌ ratée | 0 s | « style:phonk » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop] |
| Correctif SON-v15 : liquid dnb joue sans trou | 🔴 rouge (« style:liquid_dnb » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop]) | ❌ ratée | 0 s | « style:liquid_dnb » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop] |
| Correctif SON-v15 : deep house joue sans trou | 🔴 rouge (« style:deep_house » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop]) | ❌ ratée | 0 s | « style:deep_house » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop] |
| Correctif SON-v15 : pop joue sans trou | 🔴 rouge (« style:pop » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop]) | ❌ ratée | 0 s | « style:pop » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop] |
| Correctif SON-v15 : gabber joue sans trou | 🔴 rouge (« style:gabber » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop]) | ❌ ratée | 0 s | « style:gabber » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop] |
| Correctif SON-v15 : trap joue sans trou | 🔴 rouge (« style:trap » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop]) | ❌ ratée | 0 s | « style:trap » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop] |
| Correctif SON-v15 : grime joue sans trou | 🔴 rouge (« style:grime » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop]) | ❌ ratée | 0 s | « style:grime » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop] |
| Correctif SON-v15 : reggaeton joue sans trou | 🔴 rouge (« style:reggaeton » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop]) | ❌ ratée | 0 s | « style:reggaeton » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop] |
| Correctif C1 : à l'énergie 2 la partie garde un son | ⚪ non concluant (« tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure)) | ⚪ non concluant | 0 s | non mesuré : « tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure) |
| Correctif C2 : la ligne acid du rétro techno joue | 🔴 rouge (« style:retro_techno » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop]) | ❌ ratée | 0 s | « style:retro_techno » : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects [écran : share_sheet,share_more_below,share_close,share_name,name_clear,share_duration,share_listen,share_loop] |
| Correctif C4 : les bouts d'une partie sont groupés |  | pas faite |  |  |
| Correctif C5 : le bouton ×2 double la partie |  | pas faite |  |  |
| Correctif C5 : plus et moins changent d'une mesure |  | pas faite |  |  |
| Correctif C11 : « ▶ le morceau » rejoue depuis le début |  | pas faite |  |  |
| Correctif FIX-TE2 : la barre du haut montre la mesure |  | pas faite |  |  |
| Style Jump up DnB (froid) |  | pas faite |  |  |
| Style Drum & bass (froid) |  | pas faite |  |  |
| Style Techno |  | pas faite |  |  |
| Style Techno de Detroit |  | pas faite |  |  |
| Style Acid techno |  | pas faite |  |  |
| Style Hard techno |  | pas faite |  |  |
| Style Techno industrielle |  | pas faite |  |  |
| Style Rétro techno |  | pas faite |  |  |
| Style Acidcore |  | pas faite |  |  |
| Style Trance |  | pas faite |  |  |
| Style House |  | pas faite |  |  |
| Style Deep house |  | pas faite |  |  |
| Style Tech house |  | pas faite |  |  |
| Style Acid house |  | pas faite |  |  |
| Style UK Garage |  | pas faite |  |  |
| Style Dubstep |  | pas faite |  |  |
| Style Minimal |  | pas faite |  |  |
| Style Gabber |  | pas faite |  |  |
| Style Afro house |  | pas faite |  |  |
| Style Speed garage |  | pas faite |  |  |
| Style Amapiano |  | pas faite |  |  |
| Style Disco / funk |  | pas faite |  |  |
| Style Liquid DnB |  | pas faite |  |  |
| Style Neurofunk |  | pas faite |  |  |
| Style Jungle |  | pas faite |  |  |
| Style Riddim |  | pas faite |  |  |
| Style Trap |  | pas faite |  |  |
| Style Drill |  | pas faite |  |  |
| Style Phonk |  | pas faite |  |  |
| Style Boom bap |  | pas faite |  |  |
| Style Grime |  | pas faite |  |  |
| Style Jersey club |  | pas faite |  |  |
| Style Lo-fi hip-hop |  | pas faite |  |  |
| Style Reggaeton |  | pas faite |  |  |
| Style Afrobeats |  | pas faite |  |  |
| Style Synthwave |  | pas faite |  |  |
| Style Pop |  | pas faite |  |  |
| Perte du son au profit d'une autre appli |  | pas faite |  |  |
| Changer de kit pendant la lecture |  | pas faite |  |  |
| Endurance : 10 minutes de lecture |  | pas faite |  |  |
| Fuite mémoire : ouvrir et fermer le projet 20 fois |  | pas faite |  |  |
| Démarrage à froid |  | pas faite |  |  |
| Sauvegarde après un arrêt brutal |  | pas faite |  |  |
| Export vidéo avec son |  | pas faite |  |  |
| Tampon large (« Très sûr ») contre normal |  | pas faite |  |  |
| Images lentes par écran, avec un écran témoin |  | pas faite |  |  |
| Style Drum & bass (chaud) |  | pas faite |  |  |
| Style Jump up DnB (chaud) |  | pas faite |  |  |
| Export M4A |  | pas faite |  |  |
| Export WAV |  | pas faite |  |  |
| Export FLAC |  | pas faite |  |  |
| Export vidéo 9:16 |  | pas faite |  |  |
| Latence aller-retour |  | pas faite |  |  |
| Guide sur House |  | pas faite |  |  |
| Guide sur Trap |  | pas faite |  |  |
| Guide sur Techno |  | pas faite |  |  |
| Mémoire et images lentes |  | pas faite |  |  |
| Rotation |  | pas faite |  |  |
| Débutant : un morceau par l'assistant, et il joue |  | pas faite |  |  |
| Débutant : les cinq écrans s'ouvrent |  | pas faite |  |  |
| Débutant : changer le tempo |  | pas faite |  |  |
| Débutant : couper une piste (Muet) |  | pas faite |  |  |
| Débutant : annuler puis rétablir |  | pas faite |  |  |
| Débutant : toucher un pad du Live |  | pas faite |  |  |
| Moyen : le morceau est enregistré et se rouvre |  | pas faite |  |  |
| Moyen : ajouter un break à la structure |  | pas faite |  |  |
| Moyen : dupliquer le morceau |  | pas faite |  |  |
| Moyen : renommer la copie |  | pas faite |  |  |
| Moyen : supprimer la copie |  | pas faite |  |  |
| Moyen : une piste en solo |  | pas faite |  |  |
| Moyen : fermer le studio et le rouvrir |  | pas faite |  |  |
| Moyen : la musique continue au fond |  | pas faite |  |  |
| Pro : un effet sur une piste du mixeur |  | pas faite |  |  |
| Pro : trois effets sur une piste |  | pas faite |  |  |
| Pro : annuler un effet ajouté |  | pas faite |  |  |
| Pro : changer le tempo en jouant |  | pas faite |  |  |
| Pro : tourner le téléphone en jouant |  | pas faite |  |  |
| Pro : jouer puis arrêter le Live |  | pas faite |  |  |
| Décrochages audio (30 s de lecture) |  | pas faite |  |  |
| Pro : une lecture de 2 minutes |  | pas faite |  |  |
| Style lourd : drum and bass, décrochages |  | pas faite |  |  |
| Mesure : un morceau jump up |  | pas faite |  |  |
| Débutant : couper la piste 2 (Muet) |  | pas faite |  |  |
| Débutant : couper la piste 3 (Muet) |  | pas faite |  |  |
| Débutant : couper la piste 4 (Muet) |  | pas faite |  |  |
| Moyen : la piste 1 en solo |  | pas faite |  |  |
| Moyen : la piste 3 en solo |  | pas faite |  |  |
| Moyen : la piste 4 en solo |  | pas faite |  |  |
| Débutant : le volume de la piste 1 |  | pas faite |  |  |
| Débutant : le volume de la piste 2 |  | pas faite |  |  |
| Débutant : le volume de la piste 3 |  | pas faite |  |  |
| Débutant : le volume de la piste 4 |  | pas faite |  |  |
| Moyen : le panoramique de la piste 1 |  | pas faite |  |  |
| Moyen : le panoramique de la piste 2 |  | pas faite |  |  |
| Moyen : le panoramique de la piste 3 |  | pas faite |  |  |
| Moyen : le panoramique de la piste 4 |  | pas faite |  |  |
| Pro : l'effet compressor sur une piste |  | pas faite |  |  |
| Pro : l'effet saturation sur une piste |  | pas faite |  |  |
| Pro : l'effet chorus sur une piste |  | pas faite |  |  |
| Pro : l'effet filter sur une piste |  | pas faite |  |  |
| Pro : l'effet pump sur une piste |  | pas faite |  |  |
| Pro : l'effet flanger sur une piste |  | pas faite |  |  |
| Pro : l'effet phaser sur une piste |  | pas faite |  |  |
| Pro : l'effet gate sur une piste |  | pas faite |  |  |
| Pro : l'effet tremolo sur une piste |  | pas faite |  |  |
| Pro : l'effet widener sur une piste |  | pas faite |  |  |
| Pro : l'effet bitcrusher sur une piste |  | pas faite |  |  |
| Pro : l'effet param eq sur une piste |  | pas faite |  |  |
| Pro : l'effet robot sur une piste |  | pas faite |  |  |
| Pro : l'effet wah sur une piste |  | pas faite |  |  |
| Pro : l'effet vinyl sur une piste |  | pas faite |  |  |
| Pro : l'effet radio sur une piste |  | pas faite |  |  |
| Pro : l'effet chopper sur une piste |  | pas faite |  |  |
| Pro : l'effet distortion sur une piste |  | pas faite |  |  |
| Pro : l'effet echo sur une piste |  | pas faite |  |  |
| Pro : l'effet ping pong sur une piste |  | pas faite |  |  |
| Pro : l'effet reverb sur une piste |  | pas faite |  |  |
| Pro : l'effet auto pan sur une piste |  | pas faite |  |  |
| Pro : l'effet ott sur une piste |  | pas faite |  |  |
| Pro : l'effet freq shift sur une piste |  | pas faite |  |  |
| Pro : l'effet tape stop sur une piste |  | pas faite |  |  |
| Pro : l'effet wobble sur une piste |  | pas faite |  |  |
| Pro : l'effet clipper sur une piste |  | pas faite |  |  |
| Pro : l'effet bass exciter sur une piste |  | pas faite |  |  |
| Pro : le tempo divisé par 2, trois fois |  | pas faite |  |  |
| Pro : le tempo doublé, trois fois |  | pas faite |  |  |
| Pro : le tempo doublé en jouant |  | pas faite |  |  |
| Moyen : un morceau techno exporté en M4A |  | pas faite |  |  |
| Moyen : un morceau lofi exporté en WAV |  | pas faite |  |  |
| Moyen : un morceau trap exporté en FLAC |  | pas faite |  |  |
| Moyen : insérer une partie puis annuler |  | pas faite |  |  |
| Moyen : retirer une partie puis annuler |  | pas faite |  |  |
| Moyen : dupliquer une partie puis annuler |  | pas faite |  |  |
| Pro : une montée avant une partie, puis annuler |  | pas faite |  |  |
| Pro : ajouter une fin, puis annuler |  | pas faite |  |  |
| Débutant : le pad 2 du Live |  | pas faite |  |  |
| Débutant : le pad 3 du Live |  | pas faite |  |  |
| Débutant : le pad 4 du Live |  | pas faite |  |  |
| Débutant : le pad 5 du Live |  | pas faite |  |  |
| Débutant : le pad 6 du Live |  | pas faite |  |  |
| Débutant : le pad 7 du Live |  | pas faite |  |  |
| Débutant : le pad 8 du Live |  | pas faite |  |  |
| Moyen : ouvrir le Mix en jouant |  | pas faite |  |  |
| Moyen : ouvrir le Live en jouant |  | pas faite |  |  |
| Moyen : passer 5 fois du Mix à la Structure en jouant |  | pas faite |  |  |
| Mesure : 10 fois jouer puis arrêter |  | pas faite |  |  |
| Mesure : 5 fois au fond puis devant, en jouant |  | pas faite |  |  |
| Mesure : 10 fois changer de partie en jouant |  | pas faite |  |  |
| Mesure : quitter en jouant, ouvrir un autre projet, revenir |  | pas faite |  |  |
| Correctif SON-1 : jouer et arrêter dix fois |  | pas faite |  |  |
| Correctif SON-3 : le tampon revient après un style lourd |  | pas faite |  |  |
| Correctif T10-CPU : phonk sans trou |  | pas faite |  |  |
| Correctif T10-CPU : liquid dnb sans trou |  | pas faite |  |  |
| Correctif T10-CPU : reggaeton sans trou |  | pas faite |  |  |
| Correctif T10-CPU : industrial techno sans trou |  | pas faite |  |  |
| Correctif T10-CPU : drill sans trou |  | pas faite |  |  |
| Correctif T10-CPU : deep house sans trou |  | pas faite |  |  |
| Correctif T10-CPU : jungle sans trou |  | pas faite |  |  |
| Correctif T10-CPU : grime sans trou |  | pas faite |  |  |
| Correctif T10-CPU : jump up sans trou |  | pas faite |  |  |
| Correctif T10-PAD6 : le pad 6 s'entend |  | pas faite |  |  |
| Correctif F131 : Retour ferme la feuille d'abord |  | pas faite |  |  |
| Correctif MISC-23 : Plus en Simple : ses seules tuiles |  | pas faite |  |  |
| Correctif mo26 : pas de Hz ni dB en Simple |  | pas faite |  |  |
| Correctif mo9 : aucun mot anglais |  | pas faite |  |  |
| Correctif mo4 : « morceau », pas « projet » |  | pas faite |  |  |
| Correctif mo5 : partout « Partager » |  | pas faite |  |  |
| Correctif MISC-17 : jamais « tuto Facile » |  | pas faite |  |  |
| Correctif MISC-05 : fermer le choix du mode |  | pas faite |  |  |
| Correctif G-2 : reprendre en paysage |  | pas faite |  |  |
| Correctif mo11 : titre et Défi du Live |  | pas faite |  |  |
| Curieux : ouvrir l'Aide |  | pas faite |  |  |
| Curieux : le choix des tutos, puis retour |  | pas faite |  |  |
| Curieux : les pads, puis Retour |  | pas faite |  |  |
| Curieux : ouvrir et fermer Partager |  | pas faite |  |  |
| Curieux : le gros bouton lecture |  | pas faite |  |  |
| Curieux : passer en mode Simple |  | pas faite |  |  |
| Curieux : l'accueil en français |  | pas faite |  |  |
| Curieux en grande police : l'Aide |  | pas faite |  |  |
| Débutant motivé : Mes projets, puis Retour |  | pas faite |  |  |
| Débutant motivé : tempo +1 puis −1 |  | pas faite |  |  |
| Débutant motivé : jouer depuis le Mix |  | pas faite |  |  |
| Débutant motivé : jouer en mode Simple |  | pas faite |  |  |
| Débutant motivé : l'Aide, puis Retour |  | pas faite |  |  |
| Débutant motivé : le choix des tutos, puis Retour |  | pas faite |  |  |
| Débutant motivé en grande police : Partager |  | pas faite |  |  |
| Moyen : Retour ferme Partager |  | pas faite |  |  |
| Moyen : tourner le téléphone en jouant |  | pas faite |  |  |
| Moyen : changer d'onglet en Simple en jouant |  | pas faite |  |  |
| Moyen : le tempo en jouant |  | pas faite |  |  |
| Moyen : Retour ferme le choix du mode |  | pas faite |  |  |
| Moyen : reprendre depuis l'accueil |  | pas faite |  |  |
| Moyen : Partager en français |  | pas faite |  |  |
| Moyen : les tutos en mode Simple |  | pas faite |  |  |
| Confirmé : 20 départs-arrêts rapides |  | pas faite |  |  |
| Confirmé : neurofunk sous charge |  | pas faite |  |  |
| Confirmé : hard techno sous charge |  | pas faite |  |  |
| Confirmé : Retour en paysage |  | pas faite |  |  |
| Confirmé : passer en Simple en jouant |  | pas faite |  |  |
| Confirmé : Partager pendant la lecture |  | pas faite |  |  |
| Confirmé : le Défi des pads |  | pas faite |  |  |
| Confirmé sur tablette : jouer dans le Live |  | pas faite |  |  |
| Pro : 30 s de jungle sous charge |  | pas faite |  |  |
| Pro sur tablette : le studio couché |  | pas faite |  |  |
| Pro en grande police : fermer le choix du mode |  | pas faite |  |  |
| Pro en grande police : reprendre |  | pas faite |  |  |
| Pro : Retour, feuille après feuille |  | pas faite |  |  |
| Pro : 50 départs-arrêts rapides |  | pas faite |  |  |
| Pro : reggaeton couché sous charge |  | pas faite |  |  |
| Pro : aucun mot anglais, onglet après onglet |  | pas faite |  |  |
| Écran éteint |  | pas faite |  |  |

## Notes
- robot : « Plus tard » touché, la bienvenue reste : nouveau toucher
- ouverture : Test 1 sur 246 : réussi
- v19_fix_rev_73 : paquet;tous
- v19_fix_rev_73 : son;allumé;volume média 46 sur 150
- v19_fix_rev_73 : non_mesure;« top_scene » introuvable (nothing tagged top_scene after 3000 ms)
- v19_fix_rev_73 : Test 2 sur 246 : réussi
- v19_fix_lot_aide_2 : paquet;tous
- v19_fix_lot_aide_2 : son;allumé;volume média 46 sur 150
- robot : le projet ouvert était celui du Pad Live : un morceau est créé et ouvert pour retrouver le studio
- v19_fix_lot_aide_2 : Test 3 sur 246 : réussi
- v19_fix_fix_er2 : paquet;tous
- v19_fix_fix_er2 : son;allumé;volume média 46 sur 150
- v19_fix_fix_er2 : Test 4 sur 246 : réussi
- v19_fix_n29 : paquet;tous
- v19_fix_n29 : son;allumé;volume média 46 sur 150
- v19_fix_n29 : à l'écran : top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, track_bar, sons_Rythme, sons_Acide, sons_Audio, sons_Remix, track_bar_more, track_bar_more_icon, part_header, part_header_title, rhythm, pad_*, kit_chip, pads_hint, fold_Pas (+24)
- v19_fix_n29 : indice;capture=captures/echec-v19_fix_n29.jpg;tags=captures/echec-v19_fix_n29-tags.txt
- v19_fix_n29 : Test 5 sur 246 : raté
- v19_fix_l22 : remise après un échec : studio rouvert
- v19_fix_l22 : paquet;tous
- v19_fix_l22 : son;allumé;volume média 46 sur 150
- v19_fix_l22 : non_mesure;police à 1.0, pas en grande police
- v19_fix_l22 : Test 6 sur 246 : réussi
- v19_fix_t14_n30 : paquet;tous
- v19_fix_t14_n30 : son;allumé;volume média 46 sur 150
- v19_fix_t14_n30 : non_mesure;police à 1.0, pas en grande police
- v19_fix_t14_n30 : Test 7 sur 246 : réussi
- v15_fix_cs_g2_dubstep : paquet;tous
- v15_fix_cs_g2_dubstep : son;allumé;volume média 46 sur 150
- v15_fix_cs_g2_dubstep : Test 8 sur 246 : réussi
- v15_fix_cs_g2_zero : paquet;tous
- v15_fix_cs_g2_zero : son;allumé;volume média 46 sur 150
- v15_fix_cs_g2_zero : Test 9 sur 246 : réussi
- v15_fix_cs_g1 : paquet;tous
- v15_fix_cs_g1 : son;allumé;volume média 46 sur 150
- v15_fix_cs_g1 : non_mesure;« wizard_style_techno » introuvable (nothing tagged wizard_style_techno after 3000 ms)
- v15_fix_cs_g1 : Test 10 sur 246 : réussi
- v15_fix_p_g12 : paquet;tous
- v15_fix_p_g12 : son;allumé;volume média 56 sur 150
- v15_fix_p_g12 : à l'écran : top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, track_bar, sons_Rythme, sons_Audio, sons_Remix, track_*, track_add, track_bar_more, track_bar_more_icon, part_header, part_header_title, rhythm, pad_*, kit_chip, pads_hint (+25)
- v15_fix_p_g12 : indice;capture=captures/echec-v15_fix_p_g12.jpg;tags=captures/echec-v15_fix_p_g12-tags.txt
- v15_fix_p_g12 : Test 11 sur 246 : raté
- v15_fix_p_g15 : remise après un échec : studio rouvert
- v15_fix_p_g15 : paquet;tous
- v15_fix_p_g15 : son;allumé;volume média 56 sur 150
- v15_fix_p_g15 : Test 12 sur 246 : réussi
- v15_fix_cs_9 : paquet;tous
- v15_fix_cs_9 : son;allumé;volume média 56 sur 150
- robot : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure
- v15_fix_cs_9 : non_mesure;« tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure)
- v15_fix_cs_9 : Test 13 sur 246 : réussi
- v15_fix_p_g7 : paquet;tous
- v15_fix_p_g7 : son;allumé;volume média 56 sur 150
- v15_fix_p_g7 : non_mesure;« tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure)
- v15_fix_p_g7 : Test 14 sur 246 : réussi
- v15_fix_cs_5 : paquet;tous
- v15_fix_cs_5 : son;allumé;volume média 56 sur 150
- v15_fix_cs_5 : non_mesure;« tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure)
- v15_fix_cs_5 : Test 15 sur 246 : réussi
- v15_fix_cs_7 : paquet;tous
- v15_fix_cs_7 : son;allumé;volume média 56 sur 150
- v15_fix_cs_7 : non_mesure;« tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure)
- v15_fix_cs_7 : Test 16 sur 246 : réussi
- v15_fix_p_g2 : paquet;tous
- v15_fix_p_g2 : son;allumé;volume média 56 sur 150
- v15_fix_p_g2 : non_mesure;« tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure)
- v15_fix_p_g2 : Test 17 sur 246 : réussi
- v15_fix_p_g10 : paquet;tous
- v15_fix_p_g10 : son;allumé;volume média 56 sur 150
- v15_fix_p_g10 : non_mesure;« tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure)
- v15_fix_p_g10 : Test 18 sur 246 : réussi
- v15_fix_son_v15_jungle : paquet;tous
- v15_fix_son_v15_jungle : son;allumé;volume média 56 sur 150
- robot : touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : top_projects
- v15_fix_son_v15_jungle : à l'écran : share_sheet, top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, share_more_below, share_close, share_name, name_clear, share_duration, share_listen, share_loop, share_bars_*, share_rename_project, share_renames, share_target, share_target_STREAMING, share_target_CLUB (+52)
- v15_fix_son_v15_jungle : indice;capture=captures/echec-v15_fix_son_v15_jungle.jpg;tags=captures/echec-v15_fix_son_v15_jungle-tags.txt
- v15_fix_son_v15_jungle : Test 19 sur 246 : raté
- v15_fix_son_v15_afrobeats : remise après un échec : studio rouvert
- v15_fix_son_v15_afrobeats : paquet;tous
- v15_fix_son_v15_afrobeats : son;allumé;volume média 56 sur 150
- v15_fix_son_v15_afrobeats : à l'écran : share_sheet, top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, share_more_below, share_close, share_name, name_clear, share_duration, share_listen, share_loop, share_bars_*, share_rename_project, share_renames, share_target, share_target_STREAMING, share_target_CLUB (+52)
- v15_fix_son_v15_afrobeats : indice;capture=captures/echec-v15_fix_son_v15_afrobeats.jpg;tags=captures/echec-v15_fix_son_v15_afrobeats-tags.txt
- v15_fix_son_v15_afrobeats : Test 20 sur 246 : raté
- v15_fix_son_v15_phonk : remise après un échec : studio rouvert
- v15_fix_son_v15_phonk : paquet;tous
- v15_fix_son_v15_phonk : son;allumé;volume média 56 sur 150
- v15_fix_son_v15_phonk : à l'écran : share_sheet, top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, share_more_below, share_close, share_name, name_clear, share_duration, share_listen, share_loop, share_bars_*, share_rename_project, share_renames, share_target, share_target_STREAMING, share_target_CLUB (+52)
- v15_fix_son_v15_phonk : indice;capture=captures/echec-v15_fix_son_v15_phonk.jpg;tags=captures/echec-v15_fix_son_v15_phonk-tags.txt
- v15_fix_son_v15_phonk : Test 21 sur 246 : raté
- v15_fix_son_v15_liquid_dnb : remise après un échec : studio rouvert
- v15_fix_son_v15_liquid_dnb : paquet;tous
- v15_fix_son_v15_liquid_dnb : son;allumé;volume média 56 sur 150
- v15_fix_son_v15_liquid_dnb : à l'écran : share_sheet, top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, share_more_below, share_close, share_name, name_clear, share_duration, share_listen, share_loop, share_bars_*, share_rename_project, share_renames, share_target, share_target_STREAMING, share_target_CLUB (+52)
- v15_fix_son_v15_liquid_dnb : indice;capture=captures/echec-v15_fix_son_v15_liquid_dnb.jpg;tags=captures/echec-v15_fix_son_v15_liquid_dnb-tags.txt
- v15_fix_son_v15_liquid_dnb : Test 22 sur 246 : raté
- v15_fix_son_v15_deep_house : remise après un échec : studio rouvert
- v15_fix_son_v15_deep_house : paquet;tous
- v15_fix_son_v15_deep_house : son;allumé;volume média 56 sur 150
- v15_fix_son_v15_deep_house : à l'écran : share_sheet, top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, share_more_below, share_close, share_name, name_clear, share_duration, share_listen, share_loop, share_bars_*, share_rename_project, share_renames, share_target, share_target_STREAMING, share_target_CLUB (+52)
- v15_fix_son_v15_deep_house : indice;capture=captures/echec-v15_fix_son_v15_deep_house.jpg;tags=captures/echec-v15_fix_son_v15_deep_house-tags.txt
- v15_fix_son_v15_deep_house : Test 23 sur 246 : raté
- v15_fix_son_v15_pop : remise après un échec : studio rouvert
- v15_fix_son_v15_pop : paquet;tous
- v15_fix_son_v15_pop : son;allumé;volume média 56 sur 150
- v15_fix_son_v15_pop : à l'écran : share_sheet, top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, share_more_below, share_close, share_name, name_clear, share_duration, share_listen, share_loop, share_bars_*, share_rename_project, share_renames, share_target, share_target_STREAMING, share_target_CLUB (+52)
- v15_fix_son_v15_pop : indice;capture=captures/echec-v15_fix_son_v15_pop.jpg;tags=captures/echec-v15_fix_son_v15_pop-tags.txt
- v15_fix_son_v15_pop : Test 24 sur 246 : raté
- v15_fix_son_v15_gabber : remise après un échec : studio rouvert
- v15_fix_son_v15_gabber : paquet;tous
- v15_fix_son_v15_gabber : son;allumé;volume média 56 sur 150
- v15_fix_son_v15_gabber : à l'écran : share_sheet, top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, share_more_below, share_close, share_name, name_clear, share_duration, share_listen, share_loop, share_bars_*, share_rename_project, share_renames, share_target, share_target_STREAMING, share_target_CLUB (+52)
- v15_fix_son_v15_gabber : indice;capture=captures/echec-v15_fix_son_v15_gabber.jpg;tags=captures/echec-v15_fix_son_v15_gabber-tags.txt
- v15_fix_son_v15_gabber : Test 25 sur 246 : raté
- v15_fix_son_v15_trap : remise après un échec : studio rouvert
- v15_fix_son_v15_trap : paquet;tous
- v15_fix_son_v15_trap : son;allumé;volume média 56 sur 150
- v15_fix_son_v15_trap : à l'écran : share_sheet, top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, share_more_below, share_close, share_name, name_clear, share_duration, share_listen, share_loop, share_bars_*, share_rename_project, share_renames, share_target, share_target_STREAMING, share_target_CLUB (+52)
- v15_fix_son_v15_trap : indice;capture=captures/echec-v15_fix_son_v15_trap.jpg;tags=captures/echec-v15_fix_son_v15_trap-tags.txt
- v15_fix_son_v15_trap : Test 26 sur 246 : raté
- v15_fix_son_v15_grime : remise après un échec : studio rouvert
- v15_fix_son_v15_grime : paquet;tous
- v15_fix_son_v15_grime : son;allumé;volume média 56 sur 150
- v15_fix_son_v15_grime : à l'écran : share_sheet, top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, share_more_below, share_close, share_name, name_clear, share_duration, share_listen, share_loop, share_bars_*, share_rename_project, share_renames, share_target, share_target_STREAMING, share_target_CLUB (+52)
- v15_fix_son_v15_grime : indice;capture=captures/echec-v15_fix_son_v15_grime.jpg;tags=captures/echec-v15_fix_son_v15_grime-tags.txt
- v15_fix_son_v15_grime : Test 27 sur 246 : raté
- v15_fix_son_v15_reggaeton : remise après un échec : studio rouvert
- v15_fix_son_v15_reggaeton : paquet;tous
- v15_fix_son_v15_reggaeton : son;allumé;volume média 56 sur 150
- v15_fix_son_v15_reggaeton : à l'écran : share_sheet, top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, share_more_below, share_close, share_name, name_clear, share_duration, share_listen, share_loop, share_bars_*, share_rename_project, share_renames, share_target, share_target_STREAMING, share_target_CLUB (+52)
- v15_fix_son_v15_reggaeton : indice;capture=captures/echec-v15_fix_son_v15_reggaeton.jpg;tags=captures/echec-v15_fix_son_v15_reggaeton-tags.txt
- v15_fix_son_v15_reggaeton : Test 28 sur 246 : raté
- v16_fix_c1 : remise après un échec : studio rouvert
- v16_fix_c1 : paquet;tous
- v16_fix_c1 : son;allumé;volume média 56 sur 150
- v16_fix_c1 : non_mesure;« tab_Structure » introuvable (touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : tab_Structure)
- v16_fix_c1 : Test 29 sur 246 : réussi
- v16_fix_c2 : paquet;tous
- v16_fix_c2 : son;allumé;volume média 56 sur 150
- v16_fix_c2 : à l'écran : share_sheet, top_projects, top_mode, thumb_play, space_bar, tab_Structure, tab_Mix, share_more_below, share_close, share_name, name_clear, share_duration, share_listen, share_loop, share_bars_*, share_rename_project, share_renames, share_target, share_target_STREAMING, share_target_CLUB (+52)
- v16_fix_c2 : indice;capture=captures/echec-v16_fix_c2.jpg;tags=captures/echec-v16_fix_c2-tags.txt
- v16_fix_c2 : Test 30 sur 246 : raté
