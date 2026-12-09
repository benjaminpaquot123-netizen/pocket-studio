package com.pocketstudio.bentest

/**
 * Lot H, H2 (Benjamin's v24 feedback: « le robot ne joue pas la recette »): the recette's controls the robot can judge on
 * its own (a screen's state, a sheet that opens, a text shown, a sound measured), played as tour 10 recipes, and the
 * reason the others stay in Benjamin's hands (an ear, the eyes, TalkBack, one of his songs…). Every tag a recipe names
 * is played against the real app under Robolectric (RecetteVraieAppliTest, lot H3). The lights land in the recette's
 * logbook (see [reporter]); a hand answer always wins over the robot.
 *
 * Lot H3: « Tout tester » plays these recipes too (after the v19 fixes); each recipe has its own time budget ([maxMs]); a
 * recipe that changes the project checks it is back as it was (memoprojet … egalprojet).
 */
object RecetteRobot {
    /** The pack « Tout tester » and the recette card start. */
    const val PAQUET = "recette"

    /** How the robot's answers start in the recette's logbook (a hand answer never does). */
    const val ROBOT = "robot : "

    const val PREFIXE_ID = "t10_rec_"
    private const val PLUS = "unde=tab_Plus,top_more,thumb_more"
    private const val PARTAGER = "unde=top_share,thumb_share"
    private const val PAD_LIVE = "choix;tap=launch_padlive;vu=padlive_title@30000"
    private const val PAD_LIVE_FIN = "tap=padlive_back;pasvu=padlive_title@5000"

    /** The controls the robot plays, by id: their recipe (ops of [ScenariosTour10.jouerRecette]). */
    val RECETTES: Map<String, String> = linkedMapOf(
        "LP-28" to "$PAD_LIVE;tap=padlive_back;pasvu=padlive_title@5000;vu=launch;tap=launch_padlive;vu=padlive_title@30000;retour;pasvu=padlive_title@5000;vu=launch",
        "SEA-28" to "studio;choix;vu=launch_continue;vu=launch_demo",
        "DIALOG-47" to "studio;tap=top_projects;vu=projects;grissi=projects_empty~aucun projet sauvegardé sur ce téléphone;retour;pasvu=projects",
        "LP-47" to "$PAD_LIVE;vu=padlive_pack;vu=padlive_pack_icon;$PAD_LIVE_FIN",
        "LP-61" to "studio;$PLUS;vu=plus_files",
        "SEA-65" to "studio;memoprojet;$PLUS;tap=plus_files;vu=my_exports;tapsi=my_exports_close;egalprojet=remise",
        "SEA-64" to "studio;memoprojet;$PARTAGER;vu=share_sheet;tap=share_listen;sonne;arreter;tapsi=share_close;egalprojet=remise",
        "LP-62" to "studio;$PLUS;unde=tool_Midi;vuexp=^(midi_import|import_midi)$",
        "GRILLE-PAD" to "choix;tap=launch_learn;tapsi=mode_card_pro;tapsi=tuto_level_pro;vu=tuto_chooser@10000;tap=tuto_style_acid_techno;vu=tuto_panel@60000;tap=tuto_chapters;tap=tuto_chapter_1;unde=tuto_mark,tuto_next;tap=tuto_do;vu=tuto_grid_line@10000;pasvu=tuto_pad_go;texte=tuto_grid_status~Kick",
        "SEA-72" to "simple;choix;tap=launch_new;tap=start_empty;tapsi=guide_bar;vu=guide_card_start.bassline@30000;pasvu=guide_card_status;tap=guide_open_acid;vu=acid_generate@15000;retour;vuexp=^guide_card_status$|^guide_card_(?!start\\.bassline)",
        "SEA-83" to "scen=style:techno;jouer;sonne;long=top_projects;vu=rename_project_bar@5000;saisir=rename_project_field~Mon titre;retour;vu=top_bar;vu=rename_project_bar;texte=rename_project_field~Mon titre;sonne",
        "TUTOB-31" to "choix;tap=launch_learn;tapsi=mode_card_pro;tapsi=tuto_level_pro;vu=tuto_chooser@10000;tap=tuto_style_techno;vu=tuto_panel@60000;tap=tuto_chapters;tap=tuto_chapter_1;vu=tuto_kit@15000;lit=kit Techno;tap=tuto_kit_download;pasvu=tuto_kit@180000;tapsi=tuto_do;texte=kit_chip~^Techno",
        "DIALOG-07" to "scen=style:techno;tap=tab_Sons;tap=track_effects;vu=effects_card@5000;lit=Effets en place : 0 sur;paslit=Pompe;projet=^(?!.*PUMP)",
        "TUTOA-21" to "choix;tap=launch_learn;tapsi=mode_card_pro;tapsi=tuto_level_pro;vu=tuto_chooser@10000;tap=tuto_style_techno;vu=tuto_panel@60000;tap=tuto_chapters;tap=tuto_chapter_1;vu=tuto_kit@15000;tap=tuto_kit_download;vuexp=^tuto_kit_(progress|error)$;pasvu=tuto_kit_progress@180000;tapsi=tuto_do;vuexp=^(tuto_kit_error|kit_chip)$",
        "TUTOA-24" to "choix;tap=launch_learn;tapsi=mode_card_pro;tapsi=tuto_level_pro;vu=tuto_chooser@10000;tap=tuto_style_techno;vu=tuto_panel@60000;tap=tuto_chapters;tap=tuto_chapter_1;vu=tuto_kit@15000;tap=tuto_kit_download;pasvu=tuto_kit@180000;tapsi=tuto_do;texte=kit_chip~^Techno;paslit=Perso;vu=pad_sound_name",
        "TUTOA-47" to "scen=style:acid_techno;tapsi=guide_bar;vu=guide_card_start.sound@20000;tap=guide_open_melody;vu=sound_chooser@10000;texte=sound_chooser_title~Mélodie|303",
        "TUTOA-61" to "choix;tap=launch_learn;tapsi=mode_card_pro;tapsi=tuto_level_pro;vu=tuto_chooser@10000;tap=tuto_style_techno;vu=tuto_panel@60000;choix;tap=launch_learn;tapsi=mode_card_pro;tapsi=tuto_level_pro;vu=tuto_under_way@10000;lit=Tuto Techno \\(Pro\\) en cours dans le morceau « .+ »",
        "TUTOB-57" to "choix;tap=launch_learn;tapsi=mode_card_pro;tapsi=tuto_level_pro;vu=tuto_chooser@10000;tap=tuto_style_acid_techno;vu=tuto_panel@60000;tap=tuto_chapters;tap=tuto_chapter_1;unde=tuto_mark,tuto_next;tap=tuto_show;vu=tuto_finger@5000;vu=tuto_finger_tip",
        "CMA-47" to "choix;tap=launch_learn;tapsi=mode_card_pro;tapsi=tuto_level_pro;vu=tuto_chooser@10000;tap=tuto_style_acid_techno;vu=tuto_panel@60000;tap=tuto_chapters;tap=tuto_chapter_8;texte=tuto_text~Drop;texte=tuto_text~Morceau;paslit=Par partie;tap=tuto_do;vu=automate_sheet@10000;lit=Drop;tap=tuto_show;vu=tuto_step_done@30000",
        "SONS-49" to "choix;tap=launch_learn;tapsi=mode_card_pro;tapsi=tuto_level_pro;vu=tuto_chooser@10000;tap=tuto_style_afro_house;vu=tuto_panel@60000;tap=tuto_chapters;tap=tuto_chapter_3;texte=tuto_text~Am7;tap=tuto_do;vu=piano_roll@10000;texte=tuto_notes_left_text~Accords en pointillé à toucher;tap=tuto_show;vu=tuto_step_done@30000",
        "TUTOA-16" to "choix;tap=launch_learn;tapsi=mode_card_pro;tapsi=tuto_level_pro;vu=tuto_chooser@10000;tap=tuto_style_techno;vu=tuto_panel@60000;tap=tuto_chapters;tap=tuto_chapter_1;vu=tuto_kit@15000;vu=tuto_kit_download;vu=tuto_kit_later;vu=tuto_text",
        "DIALOG-114" to "choix;tap=launch_new;tap=starter_wizard;tapsi=mode_card_pro;vu=wizard@15000;tap=wizard_family_Techno;tap=wizard_style_techno;tap=wizard_style_choose_techno;texte=wizard_step~^Étape 2 sur;tap=wizard_next;tap=wizard_next;tap=wizard_next;texte=wizard_step~^Étape 5 sur;retour;vu=wizard;texte=wizard_step~^Étape 4 sur",
        "DIALOG-120" to "choix;tap=launch_new;tap=starter_wizard;tapsi=mode_card_pro;vu=wizard@15000;tap=wizard_family_Bass music;tap=wizard_style_dnb;vu=wizard_style_packs@10000;tap=wizard_style_packs_download;vuexp=^(wizard_style_packs_progress|wizard_error)$;vu=wizard_style_packs_cancel",
        "DIALOG-125" to "choix;tap=launch_new;tap=starter_wizard;tapsi=mode_card_pro;vu=wizard@15000;tap=wizard_family_Bass music;tap=wizard_style_dnb;vu=wizard_style_packs@10000;tap=wizard_style_packs_download;pasvu=wizard_style_packs_progress@180000;tapsi=wizard_style_choose_dnb;tap=wizard_create_now;pasvu=wizard@300000;vu=guide_card_start.ready@300000;paslit=n'ont pas pu être lus;sonne",
        "SEA-31" to "scen=style:techno;tap=part_header_pick;vu=part_pick_0@5000;texte=part_pick_mark_0~^[A-Z]$;texte=part_pick_mark_1~^[A-Z]$;vu=part_pick_name_0",
        "DIALOG-93" to "studio;memoprojet;tap=top_tempo;vu=tempo_sheet@5000;vu=tempo_display;pause=500;tap=tempo_close;pasvu=tempo_sheet;egalprojet",
        "DIALOG-94" to "choix;tap=launch_learn;tapsi=mode_card_pro;tapsi=tuto_level_pro;vu=tuto_chooser@10000;tap=tuto_style_techno;vu=tuto_panel@60000;tap=top_tempo;vu=tempo_sheet@5000;vu=tempo_display;vu=tempo_minus;vu=tempo_plus;vu=tempo_close;lit=BPM",
        "DIALOG-80" to "choix;tap=launch_new;tap=starter_wizard;tapsi=mode_card_pro;vu=wizard@15000;tap=wizard_family_Techno;tap=wizard_style_techno;tap=wizard_style_choose_techno;tap=wizard_mood_happy;coche=wizard_mood_happy;tap=wizard_mood_details;texte=wizard_mood_theory~Gamme .+ (majeure|dorien)",
        "CMA-65" to "studio;scen=style:techno;tap=tab_Mix;vu=mixer;tap=export_what_Loop;tap=export_fade_None;tap=export_what_Song;coche=export_fade_None",
        "CMA-91" to "studio;scen=style:techno;scen=muet:1;scen=muet:2;memoprojet;$PARTAGER;vu=share_sheet;texte=share_check_muted~,|et ;tapsi=share_close;egalprojet=remise",
        "DIALOG-65" to "studio;scen=style:techno;memoprojet;$PARTAGER;vu=share_sheet;texte=share_keeps_name~garde son nom;pascoche=share_rename_project;tap=share_go;pause=3000;retour;egalprojet",
        "SEA-61" to "studio;scen=style:techno;tap=tab_Mix;tap=export_format_Wav;$PARTAGER;vu=share_sheet;coche=share_format_Wav;texte=share_duration~\\d+:\\d\\d",
        "DIALOG-16" to "simple;$PLUS;tap=plus_library;vu=library;tap=library_folder_Fête;pos=library_sound_1;tap=library_sound_0;sonne;fixe=library_sound_1",
        "DIALOG-17" to "$PAD_LIVE;long=padlive_pad_0;vu=padlive_settings;tap=padlive_change_sound;vu=padlive_pick;tapsi=padlive_pick_back;tap=padlive_pick_folder_Fête;tap=padlive_pick_sound_use_0;pasvu=padlive_pick@5000;paslit=n'a pas pu être lu;tap=padlive_pad_0;sonne;$PAD_LIVE_FIN",
        "DIALOG-78" to "fr;studio;scen=style:techno;tap=tab_Sons;tap=synth_to_sound;vu=synth_sounds_browser;saisir=synth_sounds_search~keman;vuexp=^synth_sounds_result_0$;lit=Cordes",
        "DIALOG-81" to "fr;simple;tap=tab_simple_Clavier;tap=synth_to_sound;vu=synth_sounds_browser;sansmots=\\bop\\.|banque|FM \\d|OSC|LFO|\\bHz\\b",
        "DIALOG-02" to "fr;studio;scen=style:acid_techno;tap=tab_Mix;tap=automation_add;vu=automation_picker;tap=pick_track_1;lit=Acid 303;lit=Coupure;tap=pick_331776;lit=Coupure · Acid 303",
        "DIALOG-26" to "studio;scen=style:techno;tap=tab_Mix;tap=export_what_Loop;tap=export;vu=export_result@120000;$PLUS;tap=plus_files;vu=my_export@15000;paslit=· [12]$;tapsi=my_exports_close",
        "DIALOG-66" to "studio;scen=style:techno;tap=tab_Mix;tap=export_what_Song;tap=export;vu=export_progress;$PARTAGER;vu=share_running;texte=share_running~en cours",
        "SEA-14" to "simple;tap=tab_simple_Envoyer;tap=share_project;tap=tab_simple_Morceau;tap=tab_simple_Envoyer;lit=Prêt à partager",
        "SEA-16" to "grand;simple;tap=tab_simple_Envoyer;tap=share_other;lit=Autres fichiers;tap=share_project;lit=Partager le morceau",
        "SEA-57" to "studio;scen=style:techno;tap=tab_Mix;tap=export_what_Loop;tap=export_format_M4a;tap=export;vu=export_result@120000;scen=tempo:haut;tap=tab_Mix;vu=export_stale;tap=export;pasvu=export_stale@120000;$PLUS;tap=plus_files;vu=my_export@15000;lit=dernière version;lit=version d'avant",
        "SEA-58" to "studio;scen=style:techno;tap=tab_Mix;tap=export_what_Loop;tap=export;vu=export_result@120000;$PLUS;tap=plus_files;vu=my_export@15000;texte=my_export_detail~\\d+,\\d Mo|[1-9]\\d* Ko",
        "DIALOG-104" to "fr;studio;scen=style:techno;$PARTAGER;tap=share_video;vu=video_sheet;tap=video_create;texte=video_stage~^Je (fabrique le son|monte les images) de ta vidéo : \\d+.?%\\.$;texte=video_stage~monte les images.*\\d+.?%;vu=video_done@300000",
        "SEA-63" to "simple;tap=tab_simple_Envoyer;long=top_projects;vu=rename_project_bar;saisir=rename_project_field~Nuit d'été;retour;retour;vu=rename_project_unsaved;texte=rename_project_field~Nuit;tap=rename_project_ok;projet=Nuit d.été",
        "SEA-66" to "simple;tap=tab_simple_Envoyer;tap=share_format_M4a;$PLUS;tap=plus_mode;tapsi=mode_card_pro;vu=tab_Mix;$PARTAGER;vu=share_sheet;coche=share_format_M4a",
        "SEA-67" to "studio;scen=style:techno;$PARTAGER;vu=share_sheet;tap=share_target_CLUB;texte=share_loudness~[Cc]lub;tap=share_target_STREAMING;texte=share_loudness~[Ss]treaming;tapsi=share_close;simple;tap=tab_simple_Envoyer;tap=share_target_CLUB;texte=share_loudness~[Cc]lub",
        "SEA-70" to "simple;tap=tab_simple_Envoyer;tap=share_my_exports;vu=my_exports;tapsi=my_exports_close;vu=share_sheet",
        "CMA-99" to "fr;studio;scen=style:techno;tap=tab_Sons;memo=pad_0;memo=pad_1;simple;tap=tab_simple_Rythme;egal=pad_0;egal=pad_1",
        "CMA-89" to "simple;memoprojet;$PLUS;tap=plus_voice;vu=audio_record_0;pos=audio_track_0;tap=audio_record_0;vu=audio_recording;fixe=audio_track_0;tap=audio_stop;egalprojet=remise",
        "CMA-85" to "simple;$PLUS;tap=plus_voice;tap=audio_record_0;vu=audio_recording;pause=2000;tap=audio_stop;tap=audio_record_0;vu=audio_recording;pause=2000;tap=audio_stop;vu=audio_take_0_1@10000;arreter;pos=audio_take_0_2;pos=audio_record_0;tap=audio_take_0_1;coche=audio_take_0_1;arret;fixe=audio_take_0_2;fixe=audio_record_0",
        "CMA-92" to "studio;scen=style:techno;$PLUS;tap=plus_voice;tap=audio_record_0;vu=audio_recording;pause=2000;tap=audio_stop;tap=audio_record_0;vu=audio_recording;pause=2000;tap=audio_stop;vu=audio_take_0_1@10000;jouer;sonne;tap=audio_take_0_1;pause=4000;sonne;arreter",
        "DIALOG-34" to "studio;tap=tab_Structure;tap=structure_parts;memoprojet;tap=add_part_0;parties=1;unde=top_undo,thumb_undo;egalprojet",
        "DIALOG-37" to "studio;memoprojet;tap=tab_Structure;tap=structure_parts;tap=part_open_0;vu=part_sheet;saisir=part_bars_field~7;tap=part_bars_ok;texte=part_sheet_length~^7;tap=part_sheet_close;tap=part_open_1;vu=part_sheet;saisir=part_bars_field~7;tap=part_bars_ok;texte=part_sheet_length~^7;tap=part_sheet_close;unde=top_undo,thumb_undo;unde=top_undo,thumb_undo;egalprojet=remise",
        "DIALOG-71" to "studio;memoprojet;tap=tab_Structure;tap=structure_parts;vu=song_chords;memo=song_chords;tap=song_chords;vu=song_chords_sheet;tap=song_progression_Jazz;tap=song_chords_apply;pasvu=song_chords_sheet;change=song_chords;unde=top_undo,thumb_undo;egalprojet=remise",
        "SEA-01" to "studio;memoprojet;tap=tab_Structure;tap=structure_parts;pos=add_part_1;tap=add_part_0;fixe=add_part_1;unde=top_undo,thumb_undo;egalprojet=remise",
        "SEA-05" to "studio;memoprojet;tap=tab_Structure;tap=structure_parts;jouer;sonne;tap=part_open_0;tap=part_down_0;tap=part_sheet_close;tap=structure_timeline;vu=timeline_grid;arreter;arret;jouer;sonne;arreter;arret;unde=top_undo,thumb_undo;egalprojet=remise",
        "SONS-19" to "studio;tap=tab_Sons;tap=sons_Rythme;vu=rhythm;jouer;pos=step_cells;tap=pad_0;pause=500;fixe=step_cells;arreter",
        "SONS-22" to "studio;tap=tab_Sons;tap=sons_Rythme;vu=rhythm;pos=step_cells;tap=pad_1;fixe=step_cells;vu=step_cells",
        "TUTOA-53" to "studio;memoprojet;tap=tab_Sons;tap=sons_Rythme;vu=rhythm;pos=step_cells;memo=step_9;tap=step_9;fixe=step_cells;change=step_9;tap=step_9;egalprojet=remise",
        "CMA-84" to "studio;paysage;tap=tab_Structure;vu=top_record;debout",
        "DIALOG-140" to "fr;simple;memoprojet;tap=tab_simple_Morceau;tap=help_Morceau;lit=Touche une partie pour régler sa longueur;lit=Ce qui joue;paslit=ligne du temps;retour;egalprojet=remise",
        "DIALOG-38" to "studio;memoprojet;tap=tab_Structure;tap=structure_parts;tap=part_open_0;tap=part_duplicate_0;vu=part_copy_said;texte=part_copy_said~liée;unde=top_undo,thumb_undo;egalprojet=remise",
        "DIALOG-39" to "studio;memoprojet;tap=tab_Structure;tap=structure_parts;tap=part_open_0;tap=part_duplicate_0;tap=part_open_0;vu=part_sheet;tap=part_edit_all;pasvu=part_sheet;vu=rhythm@5000;unde=top_undo,thumb_undo;egalprojet=remise",
        "SEA-08" to "studio;memoprojet;tap=tab_Structure;tap=structure_parts;tap=part_open_0;vu=part_sheet;tap=part_variation;vu=part_sheet;vu=part_bars_field;unde=top_undo,thumb_undo;egalprojet=remise",
        "DIALOG-62" to "studio;memoprojet;tap=tab_Structure;tap=structure_parts;tap=part_open_0;tap=part_duplicate_0;tap=part_open_0;vu=part_sheet;tap=part_rename_0;vu=scene_name_field;vu=scene_name_everywhere;retour;unde=top_undo,thumb_undo;egalprojet=remise",
        "SEA-02" to "studio;memoprojet;tap=tab_Structure;tap=structure_parts;tap=add_part_0;coche=structure_parts;unde=top_undo,thumb_undo;egalprojet=remise",
        "SEA-10" to "studio;tap=tab_Structure;tap=structure_parts;vu=song_outline;texte=song_outline~→",
        "SEA-11" to "studio;tap=tab_Structure;tap=structure_parts;vu=part_repeats_0;paslit=Une fois de plus",
        "SEA-15" to "studio;tap=tab_Structure;tap=structure_parts;texte=part_repeats_0~^×",
        "SEA-17" to "studio;memoprojet;tap=tab_Structure;tap=structure_parts;vuexp=^song_section_arrow_\\d+$;tap=song_section_arrow_0;lit=Cacher les bouts;tap=song_section_arrow_0;egalprojet=remise",
        "SEA-20" to "studio;memoprojet;tap=tab_Structure;tap=structure_parts;paslit=×\\u00A01\\b;tap=part_open_0;vu=part_sheet;texte=part_sheet_length~mesure;paslit=×\\u00A01\\b;tap=part_sheet_close;egalprojet=remise",
        "SEA-23" to "studio;tap=tab_Structure;tap=structure_parts;jouer;vuexp=^part_fill_\\d+$;lit=joue;arreter",
        "SEA-33" to "studio;tap=tab_Structure;tap=structure_parts;memoprojet;long=add_part_0;vu=add_part_menu;vu=add_part_menu_rename;egalprojet;retour;egalprojet=remise",
        "SEA-34" to "studio;memoprojet;tap=tab_Structure;tap=structure_parts;tap=part_open_0;vu=part_sheet;vu=part_longer;tap=part_longer;vu=part_sheet;tap=part_sheet_close;unde=top_undo,thumb_undo;egalprojet=remise",
        "SEA-50" to "studio;tap=tab_Structure;tap=structure_timeline;vu=timeline_grid;long=timeline_grid;tap=tl_part_sheet;vu=part_sheet;vuexp=^part_rename_\\d+$;vuexp=^part_insert_\\d+$",
        "SEA-51" to "studio;tap=tab_Structure;tap=structure_timeline;vu=timeline_grid;tap=timeline_fit;coche=timeline_fit",
        "SEA-68" to "studio;tap=tab_Structure;tap=structure_parts;jouer;paslit=Ton morceau est vide;arreter",
        "SEA-85" to "studio;tap=tab_Structure;tap=structure_parts;lit=^\\+ [A-H] · ;paslit=mélange",
        "TUTOB-54" to "studio;memoprojet;tap=tab_Structure;tap=structure_parts;vu=add_part_new_copy;texte=add_part_new_copy~copie de;tap=add_part_new_copy;lit=copie de|Copie de;unde=top_undo,thumb_undo;egalprojet=remise",
        "SONS-84" to "studio;paysage;tap=tab_Sons;tap=sons_Rythme;vu=rhythm;vu=pad_8;vu=pad_11;vu=step_0;vu=step_15;debout",
        "CMA-103" to "studio;memoprojet;tap=tab_Live;vu=live_screen;pos=live_pad_drums_0;tap=live_record;fixe=live_pad_drums_0;lit=· joue;sonne;tap=live_record;egalprojet=remise",
        "LP-22" to "studio;tap=tab_Live;vu=live_screen;tap=live_record;vu=live_take_clock@8000;pause=3000;tap=live_take_end;vu=live_take_done@15000;memoprojet;tap=live_take_undo;vu=live_take_undo_dialog;lit=Pads live;tap=live_take_undo_keep;pasvu=live_take_undo_dialog;egalprojet",
        "LP-03" to "$PAD_LIVE;tap=padlive_pack;tap=padlive_pack_trap;tap=padlive_challenge_open;vu=padlive_challenge_title;vu=padlive_challenge_go@30000;paslit=Il faut des pads;$PAD_LIVE_FIN",
        "LP-35" to "$PAD_LIVE;tap=padlive_challenge_open;vu=padlive_challenge_go@30000;tap=padlive_challenge_go;tap=padlive_pad_1;pause=500;tap=padlive_challenge_finish;vu=padlive_challenge_missed@5000;texte=padlive_challenge_missed~coup \\d+ \\(;$PAD_LIVE_FIN",
        "LP-36" to "$PAD_LIVE;tap=padlive_played;texte=padlive_played_words~Prêt;tap=padlive_pad_1;vu=padlive_message@3000;texte=padlive_message~Jouer;tap=padlive_played;$PAD_LIVE_FIN",
        "LP-39" to "$PAD_LIVE;tap=live_record;sonne;pause=3000;tap=live_record;vu=padlive_perf@15000;memoprojet;tap=padlive_more;tap=padlive_undo;vu=padlive_undo_confirm@3000;texte=padlive_undo_what~[Ee]ffac|retire;tap=padlive_undo_keep;pasvu=padlive_undo_confirm;egalprojet;$PAD_LIVE_FIN",
        "LP-46" to "$PAD_LIVE;memoprojet;tap=padlive_pack;tap=padlive_pack_house;vu=padlive_pack_undo@30000;changeprojet;tap=padlive_pack_undo;pasvu=padlive_pack_offer@5000;egalprojet;$PAD_LIVE_FIN",
        "LP-02" to "$PAD_LIVE;memo=padlive_name_1;memoprojet;tap=padlive_mode_1;vu=padlive_settings;tap=padlive_change_sound;vu=padlive_pick@5000;vu=padlive_pick_sound_use_2@5000;tap=padlive_pick_sound_use_2;pasvu=padlive_pick@15000;change=padlive_name_1;changeprojet;$PAD_LIVE_FIN",
        "LP-04" to "$PAD_LIVE;tap=padlive_pack;tap=padlive_pack_trap;vu=padlive_pack_offer@30000;paslit=^vide, pad;lit=Klaxon;lit=Chute;lit=Sirène;$PAD_LIVE_FIN",
        "LP-05" to "$PAD_LIVE;pos=padlive_pad_12;tap=live_record;sonne;fixe=padlive_pad_12;pause=2000;tap=live_record;vu=padlive_perf@15000;fixe=padlive_pad_12;tap=padlive_perf_close;pasvu=padlive_perf@5000;fixe=padlive_pad_12;$PAD_LIVE_FIN",
        "LP-32" to "$PAD_LIVE;tap=padlive_play;sonne;texte=padlive_fx_filter_title~^Filtre$;texte=padlive_fx_filter_line~grave ↔ aigu;long=padlive_fx_filter;propre;arreter;$PAD_LIVE_FIN",
        "LP-09" to "$PAD_LIVE;tap=live_record;sonne;lit=^Fin$;pause=2000;tap=live_record;arret;paslit=, joue,;$PAD_LIVE_FIN",
        "LP-12" to "$PAD_LIVE;pause=2000;paslit=, joue,;paslit=, en attente,;arret;$PAD_LIVE_FIN",
        "LP-29" to "$PAD_LIVE;tap=padlive_mode_0;vu=padlive_settings;tap=padlive_clear;lit=^vide, pad;tap=padlive_pad_0;vu=padlive_pick@5000;vu=padlive_pick_sound_0@5000;tap=padlive_pick_sound_0;sonne;tap=padlive_pick_close;$PAD_LIVE_FIN",
        "LP-48" to "$PAD_LIVE;tap=padlive_play;lit=musique du projet;arreter;$PAD_LIVE_FIN",
        "LP-53" to "$PAD_LIVE;tap=padlive_pad_0;sonne;tap=padlive_pad_2;lit=, en attente,;arreter;$PAD_LIVE_FIN",
        "SONS-21" to "studio;tap=tab_Sons;tap=track_add;tap=track_add_acid;vu=acid_title@5000;texte=acid_root~^(F|Fa|A|La)$;tap=acid_generate;vu=acid_step_0;texte=acid_step_0~^(F|Fa|A|La)",
        "SONS-33" to "simple;tap=tab_simple_Clavier;tap=mode_notes;vu=piano_roll;tap=mode_draw;memo=piano_roll;tap=piano_roll;change=piano_roll",
        "SONS-44" to "simple;tap=tab_simple_Clavier;tap=mode_notes;vu=piano_roll;tap=make_chords;tap=loop_plus;tap=mode_select;tap=roll_bar_0;texte=selection_count~\\d+ notes;tap=sel_copy;memo=piano_roll;jouer;tap=sel_paste;arreter;change=piano_roll;pasvu=paste_no_room",
        "SONS-42" to "simple;tap=tab_simple_Clavier;tap=mode_notes;vu=piano_roll;tap=make_chords;tap=mode_select;tap=roll_bar_1;texte=selection_count~\\d+ notes;texte=sel_paste~mes\\. 2",
        "SONS-43" to "simple;tap=tab_simple_Clavier;tap=mode_notes;vu=piano_roll;tap=make_chords;tap=mode_select;tap=roll_bar_0;tap=sel_copy;texte=sel_paste~mes\\. 2;memo=piano_roll;tap=sel_paste;egal=piano_roll",
        "CMA-04" to "studio;tap=tab_Sons;tap=sons_Remix;tap=remix_cut_thumb;vu=cut_screen@10000;tap=cut_auto;tap=cut_auto_0;memo=cut_span_length;tap=cut_wave;tap=cut_end;change=cut_span_length",
        "CMA-05" to "studio;tap=tab_Sons;tap=sons_Remix;tap=remix_cut_thumb;vu=cut_screen@10000;tap=cut_auto;tap=cut_auto_1;vu=cut_piece_0@15000;tap=cut_piece_0;pos=cut_to_pads;tap=cut_to_pads;tapsi=cut_pads_again_yes;texte=cut_message~sur le pad live \\d;fixe=cut_to_pads;vu=cut_to_track",
        "CMA-06" to "fr;studio;tap=tab_Sons;tap=sons_Remix;tap=remix_cut_thumb;vu=cut_screen@10000;tap=cut_auto;tap=cut_auto_1;vu=cut_piece_0@15000;tap=cut_piece_0;tap=cut_to_track;vu=cut_message@8000;vu=cut_stem_Voix;vu=cut_stem_Batterie;texte=cut_to_pads~Sur les pads;texte=cut_to_live~Dans le Live;texte=cut_to_library~Garder;texte=cut_to_track~Sur une piste",
        "CMA-13" to "studio;tap=tab_Sons;tap=sons_Remix;tap=remix_cut_thumb;vu=cut_screen@10000;tap=cut_auto;tap=cut_auto_0;memo=cut_span_length;tap=cut_wave;tap=cut_end;change=cut_span_length;tap=cut_undo;egal=cut_span_length;vu=cut_screen;tap=cut_close;vu=remix_project",
        "CMA-08" to "studio;tap=tab_Sons;tap=sons_Remix;tap=remix_cut_thumb;vu=cut_screen@10000;tap=cut_auto;tap=cut_auto_1;vu=cut_piece_1@15000;tap=cut_piece_0;tap=cut_piece_1;tap=cut_to_track;vu=cut_message@8000;tap=cut_close;tap=tab_Structure;paslit=chanson est vide|morceau est vide",
        "CMA-11" to "studio;tap=tab_Sons;tap=sons_Remix;tap=remix_cut_thumb;vu=cut_screen@10000;tap=cut_auto;tap=cut_auto_1;vu=cut_count@15000;texte=cut_count~Tes bouts · [1-9];vu=cut_auto;vu=cut_send;vu=cut_to_pads",
        "CMA-14" to "studio;tap=tab_Sons;tap=sons_Remix;tap=remix_cut_thumb;vu=cut_screen@10000;tap=cut_auto;tap=cut_auto_1;vu=cut_wave_piece_0@15000;tap=cut_wave_piece_0;coche=cut_wave_piece_0;texte=cut_chosen~bouts? choisis?",
        "CMA-10" to "studio;tap=tab_Sons;tap=sons_Remix;tap=remix_cut_thumb;vu=cut_screen@10000;tap=cut_auto;tap=cut_auto_1;vu=cut_piece_0@15000;tap=cut_piece_0;coche=cut_piece_0;texte=cut_unchoose~Retirer;tap=cut_unchoose;pascoche=cut_piece_0",
        "CMA-16" to "studio;tap=tab_Sons;tap=sons_Remix;vu=remix_start;vuexp=^(remix_download_thumb|remix_pick_thumb)$;vu=remix_pick",
        "CMA-17" to "studio;tap=tab_Sons;tap=sons_Remix;vu=remix_page;vu=remix_start;vu=remix_keep;vu=remix_thumb",
        "DIALOG-53" to "studio;tap=tab_Sons;tap=sons_Remix;tap=remix_download_thumb;tapsi=remix_model_ask_ok;vu=remix_cancel@15000;tap=remix_cancel;vu=remix_cancelled@1000;texte=remix_cancelled~annul;pasvu=remix_progress",
        "DIALOG-57" to "studio;tap=tab_Sons;tap=sons_Remix;tap=remix_download_thumb;tapsi=remix_model_ask_ok;vu=remix_progress@15000;texte=remix_progress~[Tt]éléchargement",
        "DIALOG-54" to "studio;tap=tab_Sons;tap=sons_Remix;vu=remix_project;coche=stem_mute_0;tap=stem_mute_0;pascoche=stem_mute_0;tap=stem_mute_0;coche=stem_mute_0",
        "DIALOG-73" to "scen=style:pop;studio;tap=tab_Sons;tap=sons_Remix;memoprojet;tap=texte:Jouer avec mon morceau;vu=song_import@5000;tap=import_cancel;pasvu=song_import;vu=remix_start;egalprojet",
        "TUTOB-47" to "choix;tap=launch_learn;tapsi=mode_card_simple;tap=tuto_style_techno;vu=tuto_panel@20000;tap=tuto_chapters;tap=tuto_chapter_4;tapsi=tab_simple_Clavier;tapsi=mode_notes;vu=roll_lit@15000;vu=tuto_notes_left_text",
        "CMA-31" to "choix;tap=launch_learn;tapsi=mode_card_simple;tap=tuto_style_techno;vu=tuto_panel@20000;tap=tuto_chapters;tap=tuto_chapter_4;tapsi=tab_simple_Clavier;tapsi=mode_notes;vu=roll_lit@15000;memo=tuto_notes_left_text;tap=roll_lit;change=tuto_notes_left_text",
        "SONS-29" to "choix;tap=launch_learn;tapsi=mode_card_simple;tap=tuto_style_techno;vu=tuto_panel@20000;tap=tuto_chapters;tap=tuto_chapter_5;tapsi=tab_simple_Clavier;tapsi=mode_notes;vu=roll_lit@15000;texte=tuto_roll_where~2;memo=tuto_notes_left_text;tap=roll_lit;change=tuto_notes_left_text",
        "SONS-53" to "simple;tap=tab_simple_Clavier;tap=record_start;tapsi=record_choice_keys;vu=record_stop@6000;tapsi=key_60;tapsi=key_62;tapsi=key_64;pause=1500;tap=record_stop;tapsi=take_keep;tap=mode_notes;vu=piano_roll;texte=piano_roll~[1-9]\\d* notes?",
        "SONS-77" to "simple;tap=tab_simple_Clavier;memoprojet;tap=record_start;tapsi=record_choice_mic;vu=record_stop@6000;pause=1500;tap=record_stop;retour;pause=800;egalprojet",
        "CMA-39" to "simple;tap=tab_simple_Clavier;texte=simple_sound_name~Marimba;tap=record_start;tapsi=record_choice_keys;vu=record_stop@6000;tapsi=key_60;tapsi=key_62;pause=1000;tap=record_stop;tapsi=take_keep;texte=simple_sound_name~Marimba;jouer;sonne;arreter",
        "SONS-36" to "simple;tap=tab_simple_Clavier;tap=mode_notes;vu=piano_roll;tap=synth_to_sound;pause=1000;vu=sound_area_title;pasvu=notes_keyboard;pasvu=synth_keys_first",
    )

    /** The scenario id of control [id]. */
    fun scenarioId(id: String): String = PREFIXE_ID + id.lowercase().replace(Regex("[^a-z0-9]+"), "_")

    /** The control a scenario id plays (null: not a recette scenario). */
    fun controle(step: String): String? = RECETTES.keys.firstOrNull { scenarioId(it) == step }

    /** The recette's automatic controls as scenarios. */
    val LISTE: List<Scenarios.Scenario>
        get() = RecetteReprise.CONTROLES.filter { it.id in RECETTES }.map { c ->
            Scenarios.Scenario(
                scenarioId(c.id), "Recette : ${c.attendu}", Scenarios.NIVEAU_MESURE, maxMs(RECETTES.getValue(c.id)), 30,
                c.attendu, ScenariosTour10.PREFIXE + RECETTES.getValue(c.id), c.id,
            )
        }

    /** Lot H3 (B2): what a recipe may take beyond the sum of its waits (the clean-up back to the studio, a slow phone). */
    const val MARGE_MS = 60_000L

    /**
     * Lot H3 (B2): a recipe's longest time: the sum of the longest wait of each of its ops plus [MARGE_MS], so a recipe
     * whose waits all run out (a 30 s Pad Live opening, a 10 s first touch) still ends before its budget.
     */
    fun maxMs(recette: String): Long = MARGE_MS + recette.split(';').filter { it.isNotBlank() }.sumOf { attenteMax(it) }

    /** The longest [op] can wait (see [ScenariosTour10.jouerRecette]). */
    private fun attenteMax(op: String): Long {
        val nom = op.substringBefore('=')
        val arg = op.substringAfter('=', "")
        val toucher = ScenariosTour10.ECRAN_NEUF_MS + ScenariosTour10.PAUSE_MS
        val defaut = 3_000L
        Regex("@(\\d+)$").find(arg)?.let { return it.groupValues[1].toLong() }
        return when (nom) {
            "pause", "charge", "tampon" -> arg.toLongOrNull() ?: defaut
            "studio", "choix" -> 3 * toucher
            // The studio, then three waits of a touch (« top_mode », the Simple card, its tab).
            "simple" -> 3 * toucher + 3 * defaut
            // Each ▶ of [EssaiEclair.PLAY] waits for the transport, then the sound gets as long again.
            "jouer" -> (EssaiEclair.PLAY.size + 1) * DEMARRAGE_MS
            "arreter" -> 5_000
            "tap", "unde", "long" -> toucher
            "tapsi" -> ScenariosTour10.TAPSI_MS + toucher
            "retour" -> ScenariosTour10.PAUSE_MS
            "paysage", "debout" -> ScenariosTour10.ROTATION_MS
            "jouerarreter" -> (arg.toLongOrNull() ?: 1) * 1_000
            "scen" -> SCEN_MS
            "cretes" -> arg.split(',').size * SCEN_MS
            "arret" -> 5_000
            else -> defaut
        }
    }

    /** [EssaiEclair]'s wait for the engine to start playing. */
    private const val DEMARRAGE_MS = 10_000L

    /** A gesture of [Scenarios] played inside a recipe (« scen=… », a pad of « cretes=… »). */
    private const val SCEN_MS = 60_000L

    /** Lot H3 (G3): [tout] (« Tout tester »'s list) followed by the recette's recipes of [scenarios] it does not hold yet. */
    fun avecRecettes(tout: List<Etape>, scenarios: List<Etape>): List<Etape> {
        val ids = tout.map { it.name }.toSet()
        return tout + scenarios.filter { controle(it.name) != null && it.name !in ids }
    }

    /** Whether the robot plays [c] itself. */
    fun automatique(c: Recette.Controle): Boolean = c.id in RECETTES

    /** How many of [controles] the robot plays. */
    fun combien(controles: List<Recette.Controle> = RecetteReprise.CONTROLES): Int = controles.count { automatique(it) }

    /** « 12 contrôles sur 145 joués par le robot ». */
    fun resume(controles: List<Recette.Controle> = RecetteReprise.CONTROLES): String =
        "${combien(controles)} contrôles sur ${controles.size} joués par le robot, les autres à toi"

    /** Why Benjamin keeps a control the robot can't judge, by id (the ear, a finger gesture, a language, a song of his). */
    val RAISONS: Map<String, String> = linkedMapOf(
        "DIALOG-18" to "il faut ton pouce, le téléphone tenu d'une main",
        "DIALOG-123" to "il faut ton pouce d'une main dans la liste des styles",
        "LP-07" to "il faut lire l'arabe",
        "SEA-29" to "il faut lire l'hindi",
        "DIALOG-14" to "il faut tes yeux pour juger la coupe des mots en gros texte",
        "DIALOG-15" to "il faut ton doigt pour glisser sur les familles",
        "CMA-49" to "il faut ton doigt pour glisser sur la courbe",
        "CMA-75" to "il faut ton doigt pour un petit glissé fin sur le curseur",
        "DIALOG-40" to "il faut l'appli en italien",
        "LP-60" to "il faut jouer une vraie prise de pads",
        "CMA-102" to "il faut une de tes chansons séparée en Remix",
        "LP-16" to "il faut une de tes chansons importée en Remix",
        "SONS-15" to "il faut ton doigt pour tirer le bord d'une note",
        "SONS-14" to "il faut ton pouce pour glisser sur la grille",
        "CMA-03" to "il faut ton pouce gauche, téléphone tenu d'une main",
        "DIALOG-52" to "il faut ton pouce et une vraie chanson d'une autre appli",
        "CMA-37" to "il faut ton doigt pour glisser la liste vers le haut",
        "DIALOG-103" to "il faut tes yeux sur la première piste, qui change à chaque projet",
        // Lot H3 (G4): the robot checked only part of these sentences; the rest needs Benjamin's eyes.
        "SEA-75" to "il faut tes yeux pour voir la phrase d'aide entière et rien sous la barre du bas",
        "LP-68" to "il faut tes yeux pour voir que la liste commence en haut",
        "LP-59" to "il faut tes yeux pour voir les effets et le titre entier du défi",
        "LP-41" to "il faut tes yeux pour suivre le pad qui s'allume au rythme",
    )

    /** Why Benjamin keeps [c] (null when the robot plays it). */
    fun raison(c: Recette.Controle): String? {
        if (automatique(c)) return null
        RAISONS[c.id]?.let { return it }
        val t = (c.zone + " " + c.geste + " " + c.attendu).lowercase()
        return when {
            c.enAttente -> "en attente de ses valeurs"
            "talkback" in t -> "il faut TalkBack allumé"
            listOf("arabe", "hindi", "italien").any { it in t } -> "il faut lire une autre langue"
            listOf("pliable", "d'une main", "pouce", "glisse", "glissé", "tire ", "défile", "paysage", "couché").any { it in t } ->
                "il faut ton doigt ou le téléphone en main"
            listOf("entends", "sonne", "joue le son", "son que", "son de", "le joue").any { it in t } -> "il faut ton oreille"
            listOf("remix", "découpe", "chanson", "modèle").any { it in t } -> "il faut une de tes chansons"
            listOf("tuto", "guide", "montre-moi").any { it in t } -> "il faut suivre le tuto"
            listOf("prise", "enregistr", "rec", "défi").any { it in t } -> "il faut jouer une prise"
            listOf("export", "vidéo", "partage", "envoyer", "fichier").any { it in t } -> "il faut un export à juger"
            else -> "il faut tes yeux pour juger"
        }
    }

    /**
     * Copies the robot's lights on the recette's scenarios into the recette's logbook: green = OK, red = not OK (with the
     * reason), grey = the robot's earlier answer is taken back (Benjamin keeps the control). The last light of each step counts. [lines] are this run's
     * only (the caller drops the older ones); an answer Benjamin gave by hand is never overwritten by the robot.
     */
    fun reporter(lines: List<Carnet.Ligne>, recette: Recette.Carnet) {
        val deja = recette.lire()
        val dernier = LinkedHashMap<String, Pair<Feu, String>>()
        for (l in lines) {
            if (l.kind != Carnet.FEU) continue
            val id = controle(l.step) ?: continue
            val feu = Feu.of(l.text.substringBefore(';')) ?: continue
            dernier[id] = feu to l.text.substringAfter(';', "")
        }
        for ((id, v) in dernier) {
            val avant = deja[id]
            if (avant != null && !avant.texte.startsWith(ROBOT)) continue
            val (feu, why) = v
            when (feu) {
                Feu.VERT -> recette.noter(id, Recette.Reponse.OUI, "$ROBOT${why.ifBlank { "vérifié" }}")
                Feu.ROUGE -> recette.noter(id, Recette.Reponse.NON, "$ROBOT${why.ifBlank { "raté" }}")
                // Lot H3 (G2): not measured this time: the robot's older answer no longer holds, Benjamin keeps it.
                else -> if (avant != null) recette.effacer(id)
            }
        }
    }
}
