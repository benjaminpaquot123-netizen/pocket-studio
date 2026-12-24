package com.pocketstudio.bentest

import com.pocketstudio.bentest.Scenarios.Scenario

/**
 * The Remix rework (Benjamin 2026-12-16: « ajoute une série de scénarios pour tester la refonte de remix »): one
 * « Remix » button in the home plays these guided scenarios, in order, on the real screens: open the Remix from a
 * song, cut, the shelf of cuts, « Au temps », the loop, the chips (« ↓ N autres »), the song's board, the live pads
 * (card and full screen), undo, the back key, then save and reopen the project. Each says its gestures in simple
 * French (label) and what to see or hear (oracle); what the robot can judge alone it judges, played by
 * [ScenariosTour10.jouerRecette] like [ScenariosV19]. They need the two songs already separated in the Remix, prepared
 * once from the home's « Préparer mes 2 chansons » ([ChansonsRemix]); the run's first step, [PRETES], puts one in the song; without one, a missing screen is a grey light, never a red one. The pieces' colours are judged by eye (their menu has no word).
 */
object ScenariosRemix {
    const val PREFIXE = "remix|"
    const val PAQUET = "remix"

    /**
     * REMIX-FABLE-V376: what a scenario before may have left over the page (the « goes past the end » notice, the cut
     * screen, the song's board under it), closed in that order; each step only acts when its target is there.
     * It comes before « studio » too: the cut and the workshop hide the studio's bars, which « studio » looks for.
     */
    const val MENAGE = "tapsi=pad_pick_cancel;tapsi=cut_pads_again_no;tapsi=tempo_close;tapsi=notice_close;tapsi=cut_close;tapsi=workshop_back;tapsi=board_close;tapsi=live_pads_full_close"

    /**
     * Lot REMIX-BANC-V374 (D1): the studio once the launch page has gone, with a tutorial left open by an earlier run
     * (its panel covered the lower half of every Remix screen) quit first: « Chapitres », then « Quitter le tuto »; a panel still there is a red light, never skipped in silence.
     */
    const val STUDIO = "$MENAGE;studio;pasvu=launch_page@5000;tapsi=tuto_chapters;tapsi=tuto_quit;pasvu=tuto_panel@3000"

    /** The bench's own setup touches, not a scenario's gestures (ScenariosRemixTest counts 3 to 8 of those). */
    val MISE_EN_PLACE = setOf("tapsi=tuto_chapters", "tapsi=tuto_quit", "tapsi=notice_close", "tapsi=cut_close", "tapsi=workshop_back", "tapsi=board_close", "tapsi=import_go", "tapsi=live_pads_full_close", "tapsi=pad_pick_cancel", "tapsi=cut_pads_again_no", "tapsi=tempo_close", "tapsi=cut_message_ok")

    /** REMIX-FABLE-V376: a tutorial that came back (a song just loaded, a page just opened) is quit again, and seen gone. */
    const val SANS_TUTO = "tapsi=tuto_chapters;tapsi=tuto_quit;pasvu=tuto_panel@3000"

    /** REMIX-FABLE-V376: the Remix page reached clean: no tutorial, no notice, no cut screen, no board, then its home or its song. */
    const val VERS_REMIX = "tap=tab_Sons;tapsi=cut_close;tapsi=workshop_back;tap=sons_Remix;$SANS_TUTO;$MENAGE;pasvu=cut_screen@3000;pasvu=notice_lengthen@3000;vu=remix_start@8000"

    /** REMIX-FABLE-V376: once the song is in the project, its notice is closed and a tutorial it woke is quit. */
    const val CHANSON_PROPRE = "tapsi=notice_close;$SANS_TUTO"

    /** Lot REMIX-BANC-V36: the Remix once the launch page has gone (v36 acted under it), its page drawn. */
    // REMIX-BANC-V374 (D2): the notice « La chanson dépasse… » and a cut screen left open by the step before hid the
    // Remix's home (« remix_start n'apparaît pas »): both closed when there.
    private const val REMIX = "$STUDIO;$VERS_REMIX"

    /** The same with the first separated song put in the project (the bench reset brings the Remix back to its home), grey (not red) without one. */
    private const val CHANSON = "$REMIX;tapexpsans=use_.+~remix_project;tapsi=import_go;grissans=^remix_project$@8000~il faut une chanson séparée en Remix;$CHANSON_PROPRE"

    /** The cut screen of the project's song, from the studio. */
    private const val DECOUPE = "$CHANSON;tap=remix_cut_thumb;vu=cut_screen@10000"

    /** The same, cut in phrases (the tools then act on pieces). */
    private const val PHRASES = "$DECOUPE;tap=cut_auto;tap=cut_auto_1;vu=cut_piece_0@15000"

    private fun scen(code: String, label: String, oracle: String, estimeS: Int, recette: String) = Scenario(
        "remix_" + code, Scenarios.phrase(Scenarios.clair(label)), Scenarios.NIVEAU_MESURE, maxOf(60_000L, estimeS * 3_000L), estimeS, oracle,
        PREFIXE + recette, "REMIX-" + code.uppercase(),
    )

    /** The rework's own series; the « Remix MP3 » one ([ScenariosRemixMp3]) follows it under the same button. */
    val REFONTE: List<Scenario> = listOf(
        scen("ouvrir", "Sons, Remix, « Découper » sur ta chanson, les coupes en « Phrases », puis ✕",
            "Le Remix s'ouvre sur ta chanson ; « Découper » montre la forme d'onde ; en « Phrases », la chanson se range en bouts, avec « Couper ici », « Début », « Fin », « Enlever », « Boucle » ; ✕ ramène au Remix.", 25,
            "$CHANSON;vu=remix_project@8000;tap=remix_cut_thumb;vu=cut_screen@10000;tap=cut_auto;tap=cut_auto_1;vu=cut_piece_0@15000;vu=cut_here;vu=cut_loop;vu=cut_remove;tap=cut_close;vu=remix_project"),
        scen("couper_ici", "Découper en « Phrases », écoute le premier bout, puis « Couper ici »",
            "Un bout de plus apparaît (le compte « Tes bouts » monte de 1), coupé pile là où la lecture était.", 30,
            "$PHRASES;memo=cut_count;tap=cut_wave;tap=cut_piece_play_0;pause=1000;tap=cut_here;change=cut_count"),
        scen("enlever_annuler", "Découper en « Phrases », coche le premier bout, « Enlever », puis la flèche Annuler",
            "« Enlever » fait disparaître le bout coché ; la flèche Annuler le remet, au même endroit.", 30,
            "$PHRASES;memo=cut_count;tap=cut_piece_0;tap=cut_remove;change=cut_count;tap=cut_undo;egal=cut_count"),
        scen("au_temps", "Découper, l'aimant sur « Libre », puis sur « Au temps »",
            "Le menu de l'aimant dit « Libre », puis « Au temps » : avec « Au temps », un coup de « Couper ici » tombe sur un temps.", 25,
            "$DECOUPE;tap=cut_magnet;tap=cut_magnet_2;texte=cut_magnet~Libre;tap=cut_magnet;tap=cut_magnet_0;texte=cut_magnet~Au temps"),
        scen("boucle", "Découper en « Phrases », coche le premier bout, « Boucle », écoute, puis « Boucle » encore",
            "Le bout se répète sans trou ni clic ; le second « Boucle » l'arrête.", 40,
            "$PHRASES;tap=cut_piece_0;tap=cut_loop;crete;ecoute=10000@bout;tap=cut_loop;silence"),
        scen("etagere", "Découper en « Phrases », écoute le premier bout, « Couper ici », puis « Voir » dans le bandeau",
            "Le bandeau dit « … rangé(s) dans l'atelier » ; « Voir » ouvre l'atelier avec tes bouts, chacun de sa couleur.", 35,
            "$PHRASES;tap=cut_wave;tap=cut_piece_play_0;pause=1000;tap=cut_here;vu=cut_shelved@8000;texte=cut_shelved~rangés? dans l'atelier;tap=cut_shelved_see;vu=workshop@5000;vuexp=^workshop_tile_"),
        scen("autres", "Découper en « Mesures », puis la puce « ↓ N autres »",
            "Une puce « ↓ N autres » flotte en bas de la liste des bouts ; la toucher fait descendre la liste sur les bouts cachés.", 30,
            "$DECOUPE;tap=cut_auto;tap=cut_auto_3;pause=1500;grissi=cut_message~pas de tempo connu pour couper en mesures;tapsi=cut_message_ok;tapsi=cut_shelved_ok;vu=scroll_hint@15000;texte=scroll_hint_words~\\d+ autres?;tap=scroll_hint;vuexp=^cut_piece_[1-9]"),
        // REMIX-FABLE-V376 (D5): « Écouter » only exists once a passage is chosen by sliding a finger on a curve, a gesture
        // the robot does not have (v37.5: « board_play » never found, the board left open over the next scenarios). The
        // scenario keeps what the robot can do, and closes the cut screen and the board behind it.
        scen("panneau", "Sons, Remix, le panneau du morceau, puis « Découper », et ✕ deux fois",
            "Le panneau du morceau s'ouvre sur les courbes de la chanson ; « Découper » ouvre la découpe ; ✕ la referme, puis le panneau.", 30,
            "$CHANSON;tap=remix_open_board;vu=board@8000;vu=board_hint;tap=board_cut;vu=cut_screen@10000;tap=cut_close;pasvu=cut_screen@3000;tap=board_close;pasvu=board@3000"),
        // REMIX-FABLE-V376 (D5): the two pad scenarios play before « un_bout_pad »: on a new project the ready-to-play pads
        // are only made the first time the Live opens with no pad taken, so a piece sent to a pad first would leave the
        // « Clap » pad empty (touching it then opens the pad chooser, over « Tout couper » and ✕).
        // REMIX-BANC-V374 (D4): the « Clap » pad (one shot, sounds at once, the song stopped), not the first one, a loop
        // that waits for the transport (crest 0.0): heard by the probe without the transport (« crete »), its peak read
        // once just before the touch (« tampon0 ») so an earlier sound cannot pass for the Clap.
        scen("pads_carte", "Live, l'onglet Pads, touche le pad « Clap », puis « Tout couper »",
            "Le Clap sonne tout de suite, même morceau arrêté ; « Tout couper » arrête tout.", 30,
            "$STUDIO;tap=tab_Live;vu=live_screen@8000;tap=live_tab_Pads;vu=live_pads_full@5000;tampon0;tap=live_full_pad_1;crete;tap=live_pads_full_stop;arret"),
        scen("pads_plein_ecran", "Live, l'onglet Pads, touche le pad « Clap », puis ferme",
            "Les pads prennent tout l'écran, gros et lisibles ; le Clap sonne tout de suite ; fermer ramène au Live sans couper l'appli.", 30,
            "$STUDIO;tap=tab_Live;vu=live_screen@8000;tap=live_tab_Pads;vu=live_pads_full@5000;tampon0;tap=live_full_pad_1;crete;tap=live_pads_full_close;pasvu=live_pads_full;vu=live_screen"),
        scen("un_bout_pad", "Découper en « Un bout », « Sur un pad », puis ✕",
            "Le bout part sur un pad live (un message le dit) ; ✕ ramène au Remix.", 30,
            "$DECOUPE;tap=cut_auto;tap=cut_auto_0;tap=cut_to_pads;tapsi=cut_pads_again_yes;tapsi=pad_pick_0;pasvu=pad_pick@3000;vu=cut_message@8000;tap=cut_close"),
        scen("annuler_morceau", "Découper en « Un bout », « Dans le morceau » puis « À sa place dans la chanson », ✕, puis Annuler en haut",
            "Le bout part dans le morceau (une piste audio en plus) ; Annuler en haut l'enlève : le morceau redevient comme avant.", 35,
            "$DECOUPE;tap=cut_auto;tap=cut_auto_0;memoprojet;tap=cut_to_track;tap=song_place_own;pasvu=song_place@3000;vu=cut_message@8000;changeprojet;tap=cut_close;unde=top_undo,thumb_undo;egalprojet"),
        scen("retour", "Découper en « Phrases », le bouton retour du téléphone, puis « Découper » encore",
            "Le retour ramène au Remix sans rien perdre : en revenant, les bouts sont tous là, au même endroit.", 30,
            "$PHRASES;memo=cut_count;retour;vu=remix_project@5000;tap=remix_cut_thumb;vu=cut_screen@10000;egal=cut_count"),
        scen("mes_bouts", "Structure, « Mes bouts », la puce « Batterie », puis ✕",
            "« Mes bouts » ouvre l'atelier sur la moitié de l'écran ; « Batterie » ne garde que les bouts de batterie ; ✕ le referme.", 25,
            "$STUDIO;tap=tab_Structure;vu=my_pieces@8000;tap=my_pieces;vu=my_pieces_sheet@5000;tapsi=workshop_filter_drums;tap=workshop_back;pasvu=my_pieces_sheet"),
        scen("sauver_rouvrir", "Sons, Remix, retour à l'accueil, « Continuer », puis Sons, Remix",
            "Rien n'est perdu : ta chanson découpée, tes bouts, leurs couleurs et tes pads sont tous là, comme avant.", 40,
            "$CHANSON;vu=remix_project@8000;memoprojet;choix;tap=launch_continue;pause=1500;tap=tab_Sons;tapsi=cut_close;tap=sons_Remix;vu=remix_project@8000;vu=remix_cut_thumb;egalprojet"),
    )

    /**
     * REMIX-PRET (Benjamin, 2026-12-17: « Un bouton qui me mène dans Remix pour faire mes 2 chansons […] il sait déjà
     * que les 2 musiques sont intégrées »): the songs are prepared once from the home's « Préparer mes 2 chansons »
     * ([ChansonsRemix]); the run starts only once both are separated. Its first step no longer asks to import: it checks
     * both are in « Mes chansons », puts one in the song if none is yet, and listens to it. REMIX-BANC-V374 (D3): only once
     * its stems are in memory (v37.3 pressed ▶ 5 s before « chargé (256 s) », crest 0.0): a bounded wait, then no
     * « Chargement des pistes… » left on screen.
     */
    val PRETES: Scenario = Scenario(
        "remix_chansons",
        Scenarios.phrase(
            "Le robot ouvre Remix et vérifie que tes 2 chansons préparées sont dans « Mes chansons » ; " +
                "s'il n'y a pas encore de chanson dans le morceau, il en met une avec « Jouer avec mon morceau », puis l'écoute",
        ),
        Scenarios.NIVEAU_MESURE, 2 * 60_000L, 40,
        "« Mes chansons » montre les deux chansons séparées ; une chanson est dans le morceau ; ▶ la joue sans silence ni saturation.",
        PREFIXE + "$REMIX;compte=stems_.+~2@8000;tapexpsans=use_.+~remix_project;tapsi=import_go;grissans=^remix_project$@8000~il faut une chanson séparée en Remix;pause=6000;paslit=Chargement des pistes;tap=remix_play;sonne;ecoute=12000;propre;tap=remix_play;arret",
        "REMIX-PRET",
    )

    val LISTE: List<Scenario> = listOf(PRETES) + REFONTE + ScenariosRemixMp3.LISTE

    /** How long the « Remix » button's run lasts: its scenarios' own times, rounded to the minute. */
    val MINUTES: Int = (LISTE.sumOf { it.estimeS } + 30) / 60
}
