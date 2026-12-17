package com.pocketstudio.bentest

import com.pocketstudio.bentest.Scenarios.Scenario

/**
 * The Remix rework (Benjamin 2026-12-16: « ajoute une série de scénarios pour tester la refonte de remix »): one
 * « Remix » button in the home plays these guided scenarios, in order, on the real screens: open the Remix from a
 * song, cut, the shelf of cuts, « Au temps », the loop, the chips (« ↓ N autres »), the song's board, the live pads
 * (card and full screen), undo, the back key, then save and reopen the project. Each says its gestures in simple
 * French (label) and what to see or hear (oracle); what the robot can judge alone it judges, played by
 * [ScenariosTour10.jouerRecette] like [ScenariosV19]. They need a song already separated in the Remix, which the run's
 * first step, [IMPORTER], has the person bring (once); without one, a missing screen is a grey light, never a red one. The pieces' colours are judged by eye (their menu has no word).
 */
object ScenariosRemix {
    const val PREFIXE = "remix|"
    const val PAQUET = "remix"

    /** Lot REMIX-BANC-V36: the Remix once the launch page has gone (v36 acted under it), its page drawn. */
    private const val REMIX = "studio;pasvu=launch_page@5000;tap=tab_Sons;tap=sons_Remix;vu=remix_start@8000"

    /** The same, grey (not red) on a phone without a separated song. */
    private const val CHANSON = "$REMIX;grissans=^remix_project$~il faut une chanson séparée en Remix"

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
            "$PHRASES;memo=cut_count;tap=cut_piece_play_0;pause=1000;tap=cut_here;change=cut_count"),
        scen("enlever_annuler", "Découper en « Phrases », coche le premier bout, « Enlever », puis la flèche Annuler",
            "« Enlever » fait disparaître le bout coché ; la flèche Annuler le remet, au même endroit.", 30,
            "$PHRASES;memo=cut_count;tap=cut_piece_0;tap=cut_remove;change=cut_count;tap=cut_undo;egal=cut_count"),
        scen("au_temps", "Découper, l'aimant sur « Libre », puis sur « Au temps »",
            "Le menu de l'aimant dit « Libre », puis « Au temps » : avec « Au temps », un coup de « Couper ici » tombe sur un temps.", 25,
            "$DECOUPE;tap=cut_magnet;tap=cut_magnet_2;texte=cut_magnet~Libre;tap=cut_magnet;tap=cut_magnet_0;texte=cut_magnet~Au temps"),
        scen("boucle", "Découper en « Phrases », coche le premier bout, « Boucle », écoute, puis « Boucle » encore",
            "Le bout se répète sans trou ni clic ; le second « Boucle » l'arrête.", 30,
            "$PHRASES;tap=cut_piece_0;tap=cut_loop;sonne;tap=cut_loop;arret"),
        scen("etagere", "Découper en « Phrases », écoute le premier bout, « Couper ici », puis « Voir » dans le bandeau",
            "Le bandeau dit « … rangé(s) dans l'atelier » ; « Voir » ouvre l'atelier avec tes bouts, chacun de sa couleur.", 35,
            "$PHRASES;tap=cut_piece_play_0;pause=1000;tap=cut_here;vu=cut_shelved@8000;texte=cut_shelved~rangés? dans l'atelier;tap=cut_shelved_see;vu=workshop@5000;vuexp=^workshop_tile_"),
        scen("autres", "Découper en « Mesures », puis la puce « ↓ N autres »",
            "Une puce « ↓ N autres » flotte en bas de la liste des bouts ; la toucher fait descendre la liste sur les bouts cachés.", 30,
            "$DECOUPE;tap=cut_auto;tap=cut_auto_3;pause=1500;grissi=cut_message~pas de tempo connu pour couper en mesures;vu=scroll_hint@15000;texte=scroll_hint_words~\\d+ autres?;tap=scroll_hint;vuexp=^cut_piece_[1-9]"),
        scen("panneau", "Sons, Remix, le panneau du morceau, « Écouter », puis « Découper »",
            "Le panneau du morceau s'ouvre ; « Écouter » joue la partie choisie ; « Découper » ouvre la découpe sur ce passage.", 30,
            "$CHANSON;tap=remix_open_board;vu=board@8000;tap=board_play;sonne;tap=board_cut;vu=cut_screen@10000"),
        scen("un_bout_pad", "Découper en « Un bout », « Sur un pad », puis ✕",
            "Le bout part sur un pad live (un message le dit) ; ✕ ramène au Remix.", 30,
            "$DECOUPE;tap=cut_auto;tap=cut_auto_0;tap=cut_to_pads;tapsi=cut_pads_again_yes;vu=cut_message@8000;tap=cut_close"),
        scen("pads_carte", "Live, l'onglet Pads, touche le premier pad, puis ■ en bas",
            "Le bout envoyé sur le pad sonne, de sa couleur, en mesure ; ■ l'arrête.", 30,
            "studio;tap=tab_Live;vu=live_screen@8000;tap=live_tab_Pads;vu=live_pads@5000;tap=live_pad_0;sonne;arreter;arret"),
        scen("pads_plein_ecran", "Live, Pads, « Plein écran », touche le premier pad, puis ferme",
            "Les pads prennent tout l'écran, gros et lisibles ; le premier joue ton bout ; fermer ramène au Live sans couper l'appli.", 30,
            "studio;tap=tab_Live;tap=live_tab_Pads;tap=live_pads_fullscreen;vu=live_pads_full@5000;tap=live_full_pad_0;sonne;tap=live_pads_full_stop;tap=live_pads_full_close;pasvu=live_pads_full"),
        scen("annuler_morceau", "Découper en « Un bout », « Dans le morceau », ✕, puis Annuler en haut",
            "Le bout part dans le morceau (une piste audio en plus) ; Annuler en haut l'enlève : le morceau redevient comme avant.", 35,
            "$DECOUPE;tap=cut_auto;tap=cut_auto_0;memoprojet;tap=cut_to_track;vu=cut_message@8000;changeprojet;tap=cut_close;unde=top_undo,thumb_undo;egalprojet"),
        scen("retour", "Découper en « Phrases », le bouton retour du téléphone, puis « Découper » encore",
            "Le retour ramène au Remix sans rien perdre : en revenant, les bouts sont tous là, au même endroit.", 30,
            "$PHRASES;memo=cut_count;retour;vu=remix_project@5000;tap=remix_cut_thumb;vu=cut_screen@10000;egal=cut_count"),
        scen("mes_bouts", "Structure, « Mes bouts », la puce « Batterie », puis ✕",
            "« Mes bouts » ouvre l'atelier sur la moitié de l'écran ; « Batterie » ne garde que les bouts de batterie ; ✕ le referme.", 25,
            "studio;tap=tab_Structure;tap=my_pieces;vu=my_pieces_sheet@5000;tapsi=workshop_filter_drums;tap=workshop_back;pasvu=my_pieces_sheet"),
        scen("sauver_rouvrir", "Sons, Remix, retour à l'accueil, « Continuer », puis Sons, Remix",
            "Rien n'est perdu : ta chanson découpée, tes bouts, leurs couleurs et tes pads sont tous là, comme avant.", 40,
            "$CHANSON;vu=remix_project@8000;memoprojet;choix;tap=launch_continue;pause=1500;tap=tab_Sons;tap=sons_Remix;vu=remix_project@8000;vu=remix_cut_thumb;egalprojet"),
    )

    /** How long the first step waits for the person to bring and split the two examples (the phone's picker, out of reach). */
    private const val IMPORT_MS = 40 * 60_000L

    /** REMIX-SURIMP: what stays over the studio while Benjamin imports (no « ; »: it is one step of the recipe). */
    private const val CONSIGNE = "Importe remix-exemple-1.mp3 puis remix-exemple-2.mp3 avec « Choisir une chanson » et laisse séparer chacune. " +
        "Les deux doivent être dans « Mes chansons ». Ensuite, sous remix-exemple-1, touche « Jouer avec mon morceau »."

    /**
     * REMIX-IMPORT (Benjamin, 2026-12-17): the run's first step. The person brings the two example MP3s through the
     * app's own Remix screen and lets them split (several separated songs stay in « Mes chansons »), then puts the first
     * one in the song; the robot waits as long as that takes, then checks it plays. Every later step uses that song and
     * never asks to import again. Its time counts as a usual 5 minutes in the button's length, its limit is the wait's.
     */
    val IMPORTER: Scenario = Scenario(
        "remix_importer",
        Scenarios.phrase(
            "Apporte d'abord tes sons : le robot ouvre Remix ; touche « Choisir une chanson », prends remix-exemple-1.mp3 et " +
                "laisse séparer (accepte le téléchargement du séparateur s'il le demande) ; pareil avec remix-exemple-2.mp3 ; " +
                "puis dans « Mes chansons », sous remix-exemple-1, « Jouer avec mon morceau ». Prends ton temps, le robot " +
                "attend ; ensuite tout le reste se joue tout seul, sans jamais réimporter",
        ),
        Scenarios.NIVEAU_MESURE, IMPORT_MS + 5 * 60_000L, 300,
        "« Mes chansons » montre les deux chansons séparées ; le titre dit « Chanson : remix-exemple-1 » ; ▶ joue la chanson sans silence ni saturation.",
        PREFIXE + "$REMIX;consigne=$CONSIGNE;compte=stems_.+~2@$IMPORT_MS;vu=remix_song_title@$IMPORT_MS;consigne=;tap=remix_play;sonne;pause=3000;propre;tap=remix_play;arret",
        "REMIX-IMPORT",
    )

    val LISTE: List<Scenario> = listOf(IMPORTER) + REFONTE + ScenariosRemixMp3.LISTE

    /** How long the « Remix » button's run lasts: its scenarios' own times, rounded to the minute. */
    val MINUTES: Int = (LISTE.sumOf { it.estimeS } + 30) / 60
}
