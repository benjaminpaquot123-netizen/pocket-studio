package com.pocketstudio.bentest

import com.pocketstudio.bentest.Scenarios.Scenario

/**
 * Lot SCEN-REMIX-MP3-V37 (Benjamin: scenarios that make a song in the Remix from his two example MP3s, in Simple and in
 * Pro, with many variants). Played under the test build's « Remix » button, after the rework's series.
 *
 * The two examples are brought once, from the home's « Préparer mes 2 chansons » ([ChansonsRemix]: the file picker is
 * the phone's own, out of the robot's reach), and the run's first step ([ScenariosRemix.PRETES]) puts one in the song; these scenarios play the song already split and put in the project, never
 * ask to import again, and the robot does not check which example it is (no false fault). Each
 * scenario ends on the song reopened from the home (« Continuer »). The repository is public: only the two generic file
 * names appear here, never anything about the real files.
 */
object ScenariosRemixMp3 {
    const val SERIE = "Remix MP3"

    /** Studio with any open tutorial quit ([ScenariosRemix.STUDIO]), Pro mode, Sons, Remix; after the bench's reset the Remix opens on its home, so the first split song is put in the project first (grey without one). */
    private const val PRO = "${ScenariosRemix.STUDIO};tap=tab_Sons;tapsi=cut_close;tapsi=workshop_back;tap=top_mode;tap=mode_card_pro;${ScenariosRemix.VERS_REMIX};tapexpsans=use_.+~remix_project;tapsi=import_go;grissans=^remix_project\$@8000~il faut une chanson séparée en Remix (refais la première étape du Remix);${ScenariosRemix.CHANSON_PROPRE}"

    /** Simple mode keeps the Remix page (« Mon morceau » to go back). */
    private const val SIMPLE = "$PRO;tap=top_mode;tap=mode_card_simple;vu=remix_back@8000"

    private fun scen(code: String, label: String, oracle: String, estimeS: Int, recette: String) = Scenario(
        "remix_mp3_$code", Scenarios.phrase(Scenarios.clair(label)), Scenarios.NIVEAU_MESURE, maxOf(60_000L, estimeS * 3_000L), estimeS, oracle,
        ScenariosRemix.PREFIXE + recette, "RXMP3-" + code.uppercase(),
    )

    val LISTE: List<Scenario> = listOf(
        scen(
            "s_construire", "Simple, morceau construit : avec remix-exemple-1.mp3 déjà séparé dans Remix, ▶ du Remix, écoute 5 secondes, ■, retour à l'accueil, « Continuer »",
            "Le titre dit « Chanson : remix-exemple-1 » ; ▶ joue le morceau sans silence ni saturation, ■ l'arrête ; rouvert par « Continuer », le morceau est le même, la durée affichée n'a pas bougé.", 65,
            SIMPLE + ";tap=remix_play;sonne;ecoute=10000;propre;tap=remix_play;arret;memoprojet;choix;tap=launch_continue;pause=1500;vuexp=^tab_;egalprojet",
        ),
        scen(
            "s_tempo", "Simple, tempo plus rapide : avec remix-exemple-2.mp3 déjà séparé dans Remix, puis + deux fois sur le tempo en haut, ▶, ■, retour à l'accueil, « Continuer »",
            "Le tempo affiché monte de 2 ; le morceau joue plus vite, sans silence ni saturation ; rouvert, le nouveau tempo est toujours là.", 70,
            SIMPLE + ";memo=top_tempo;tap=top_tempo;vu=tempo_sheet@5000;tap=tempo_plus;tap=tempo_plus;tap=tempo_close;pasvu=tempo_sheet@3000;change=top_tempo;jouer;sonne;ecoute=8000;propre;arreter;arret;memoprojet;choix;tap=launch_continue;pause=1500;vuexp=^tab_;egalprojet",
        ),
        scen(
            "s_courte", "Simple, version courte : avec remix-exemple-1.mp3 déjà séparé dans Remix, « Découper » en « Phrases », coche le premier bout, « Dans le morceau » puis « À sa place dans la chanson », ✕, ▶, ■, puis rouvre",
            "Un seul bout part dans le morceau (un message le dit) : la durée affichée est courte, quelques secondes ; il joue sans silence ni saturation ; rouvert, la piste du bout est là.", 80,
            SIMPLE + ";tap=remix_cut_thumb;vu=cut_screen@10000;tap=cut_auto;tap=cut_auto_1;vu=cut_piece_0@15000;tap=cut_piece_0;memoprojet;tap=cut_to_track;tap=song_place_own;pasvu=song_place@3000;vu=cut_message@8000;changeprojet;tap=cut_close;jouer;sonne;ecoute=3000;propre;arreter;arret;memoprojet;choix;tap=launch_continue;pause=1500;vuexp=^tab_;egalprojet",
        ),
        scen(
            "s_longue", "Simple, écoute longue : avec remix-exemple-2.mp3 déjà séparé dans Remix, ▶, laisse jouer 30 secondes sans rien toucher, ■, puis rouvre",
            "Trente secondes de musique sans silence ni saturation ni décrochage ; ■ l'arrête net ; rouvert, la durée affichée est celle de toute la chanson.", 90,
            SIMPLE + ";jouer;sonne;ecoute=30000;propre;arreter;arret;memoprojet;choix;tap=launch_continue;pause=1500;vuexp=^tab_;egalprojet",
        ),
        scen(
            "s_annuler", "Simple, coupe en mesures annulée : avec remix-exemple-1.mp3 déjà séparé dans Remix, « Découper » en « Mesures », coche le premier bout, « Enlever », la flèche Annuler, ✕, puis rouvre",
            "« Enlever » fait disparaître le bout (le compte « Tes bouts » baisse) ; Annuler le remet au même endroit ; rouvert, le morceau n'a pas bougé.", 70,
            SIMPLE + ";tap=remix_cut_thumb;vu=cut_screen@10000;tap=cut_auto;tap=cut_auto_3;pause=1500;grissi=cut_message~pas de tempo connu pour couper en mesures;vu=cut_piece_0@15000;memo=cut_count;tap=cut_piece_0;tap=cut_remove;change=cut_count;tap=cut_undo;egal=cut_count;tap=cut_close;memoprojet;choix;tap=launch_continue;pause=1500;vuexp=^tab_;egalprojet",
        ),
        scen(
            "s_rouvrir", "Simple, quitter en plein travail : avec remix-exemple-2.mp3 déjà séparé dans Remix, « Découper » en « Phrases », puis sans fermer retour à l'accueil, « Continuer », ▶",
            "Une fois rouvert en plein travail, rien n'est perdu : le morceau est le même ; ▶ le joue sans silence ni saturation.", 80,
            SIMPLE + ";tap=remix_cut_thumb;vu=cut_screen@10000;tap=cut_auto;tap=cut_auto_1;vu=cut_piece_0@15000;memoprojet;choix;tap=launch_continue;pause=1500;vuexp=^tab_;egalprojet;jouer;sonne;ecoute=8000;propre;arreter",
        ),
        scen(
            "s_ordre", "Simple, les coups d'abord : avec remix-exemple-1.mp3 déjà séparé dans Remix, « Découper » en « Coups », coche le premier, « Sur un pad », ✕, puis seulement ▶ du Remix, ■, rouvre",
            "Le coup part sur un pad (un message le dit) ; ensuite ▶ joue la chanson sans silence ni saturation ; rouvert, le pad et le morceau sont là.", 85,
            SIMPLE + ";tap=remix_cut_thumb;vu=cut_screen@10000;tap=cut_auto;tap=cut_auto_2;vu=cut_piece_0@15000;tap=cut_piece_0;tap=cut_to_pads;tapsi=cut_pads_again_yes;tapsi=pad_pick_0;pasvu=pad_pick@3000;vu=cut_message@8000;tap=cut_close;tap=remix_play;sonne;ecoute=8000;propre;tap=remix_play;arret;memoprojet;choix;tap=launch_continue;pause=1500;vuexp=^tab_;egalprojet",
        ),
        scen(
            "p_pistes", "Pro, voix seule puis sans batterie : avec remix-exemple-1.mp3 déjà séparé dans Remix, S sur la voix, ▶, S encore, M sur la batterie, ■, puis rouvre",
            "D'abord la voix seule, puis toute la chanson sans la batterie, toujours sans silence ni saturation ; rouvert, les quatre pistes (voix, batterie, basse, autres) sont présentes.", 85,
            PRO + ";tap=stem_solo_3;jouer;sonne;ecoute=8000@seule;propre;tap=stem_solo_3;tap=stem_mute_0;sonne;ecoute=8000;arreter;arret;vuexp=^stem_mute_;memoprojet;choix;tap=launch_continue;pause=1500;tap=tab_Sons;tapsi=cut_close;tapsi=workshop_back;tap=sons_Remix;vu=remix_project@8000;egalprojet;vu=stem_mute_3",
        ),
        scen(
            "p_batterie_basse", "Pro, batterie et basse en live : avec remix-exemple-2.mp3 déjà séparé dans Remix, la batterie sur les pads, la basse en live, puis Live, Pads, le premier pad, ■, rouvre",
            "La batterie part sur les pads, la basse en live ; le premier pad sonne en mesure, sans saturation ; rouvert, les pads sont toujours là.", 90,
            PRO + ";tap=stem_pad_0;vu=pad_pick@5000;tap=pad_pick_0;pasvu=pad_pick@3000;tap=stem_live_1;pause=1500;tap=tab_Live;vu=live_screen@8000;tap=live_tab_Pads;vu=live_pads_full@5000;tap=live_full_pad_0;crete;ecoute=8000@bout;tap=live_pads_full_stop;arret;tap=live_pads_full_close;pasvu=live_pads_full@3000;memoprojet;choix;tap=launch_continue;pause=1500;tap=tab_Sons;tapsi=cut_close;tapsi=workshop_back;tap=sons_Remix;vu=remix_project@8000;egalprojet",
        ),
        scen(
            "p_coupes_mesures", "Pro, mesures en boucle : avec remix-exemple-1.mp3 déjà séparé dans Remix, « Découper » en « Mesures », coche le premier, « Boucle » deux fois, « Dans le morceau » puis « À sa place dans la chanson », ✕, Structure, rouvre",
            "Le bout tourne en boucle sans trou ni clic ; « Dans le morceau » ajoute une piste ; Structure la montre ; rouvert, la piste et sa durée affichée sont là.", 100,
            PRO + ";tap=remix_cut_thumb;vu=cut_screen@10000;tap=cut_auto;tap=cut_auto_3;pause=1500;grissi=cut_message~pas de tempo connu pour couper en mesures;vu=cut_piece_0@15000;tap=cut_piece_0;tap=cut_loop;crete;ecoute=10000@bout;tap=cut_loop;silence;memoprojet;tap=cut_to_track;tap=song_place_own;pasvu=song_place@3000;vu=cut_message@8000;changeprojet;tap=cut_close;tap=tab_Structure;memoprojet;choix;tap=launch_continue;pause=1500;tap=tab_Sons;tapsi=cut_close;tapsi=workshop_back;tap=sons_Remix;vu=remix_project@8000;egalprojet",
        ),
        scen(
            "p_mix", "Pro, mix sans les autres instruments : avec remix-exemple-2.mp3 déjà séparé dans Remix, M sur « Autres », puis l'onglet Mix, ▶ 5 secondes, ■, rouvre",
            "Le Mix s'ouvre ; la chanson joue sans les autres instruments, sans silence ni saturation ; rouvert, la piste « Autres » est toujours coupée.", 75,
            PRO + ";tap=stem_mute_2;tap=tab_Mix;pause=1000;jouer;sonne;ecoute=8000;propre;arreter;arret;memoprojet;choix;tap=launch_continue;pause=1500;tap=tab_Sons;tapsi=cut_close;tapsi=workshop_back;tap=sons_Remix;vu=remix_project@8000;egalprojet",
        ),
        // REMIX-FABLE-V376 (D5): on a short phone the half sheet's list is 120 dp high: the song's card is in sight, its
        // tiles start under the fold and the robot has no scroll. The card says the pieces are there; « etagere » sees the tiles.
        scen(
            "p_melange", "Pro, mélange des deux chansons : avec remix-exemple-1.mp3 et remix-exemple-2.mp3 déjà séparés dans Remix, coupe un bout de chacune, puis Structure, « Mes bouts », ✕, l'onglet Mix, ▶, rouvre",
            "« Mes bouts » montre des bouts des deux chansons, chacun de sa couleur ; le morceau mêlé joue sans silence ni saturation ; rouvert, les pistes des deux sont là.", 100,
            PRO + ";tap=tab_Structure;tap=my_pieces;vu=my_pieces_sheet@5000;vuexp=^workshop_card_;tap=workshop_back;pasvu=my_pieces_sheet;tap=tab_Mix;jouer;sonne;ecoute=8000;propre;arreter;arret;memoprojet;choix;tap=launch_continue;pause=1500;tap=tab_Sons;tapsi=cut_close;tapsi=workshop_back;tap=sons_Remix;vu=remix_project@8000;egalprojet",
        ),
        scen(
            "p_annuler_refaire", "Pro, annuler puis refaire : avec remix-exemple-2.mp3 déjà séparé dans Remix, « Découper » en « Un bout », « Dans le morceau » puis « À sa place dans la chanson », ✕, Annuler en haut, puis Refaire, rouvre",
            "Le bout part dans le morceau ; Annuler l'enlève ; Refaire le remet ; rouvert, la piste refaite est là, la durée affichée aussi.", 80,
            PRO + ";tap=remix_cut_thumb;vu=cut_screen@10000;tap=cut_auto;tap=cut_auto_0;memoprojet;tap=cut_to_track;tap=song_place_own;pasvu=song_place@3000;vu=cut_message@8000;changeprojet;tap=cut_close;unde=top_undo,thumb_undo;egalprojet;unde=top_redo,thumb_redo;changeprojet;memoprojet;choix;tap=launch_continue;pause=1500;tap=tab_Sons;tapsi=cut_close;tapsi=workshop_back;tap=sons_Remix;vu=remix_project@8000;egalprojet",
        ),
        scen(
            "p_rouvrir", "Pro, quitter en pleine découpe : avec remix-exemple-1.mp3 déjà séparé dans Remix, « Découper » en « Phrases », sans fermer retour à l'accueil, « Continuer », Sons, Remix, « Découper »",
            "Une fois rouvert en pleine découpe, rien n'est perdu : les mêmes bouts, au même compte « Tes bouts », et les quatre pistes présentes.", 80,
            PRO + ";tap=remix_cut_thumb;vu=cut_screen@10000;tap=cut_auto;tap=cut_auto_1;vu=cut_piece_0@15000;memo=cut_count;memoprojet;choix;tap=launch_continue;pause=1500;tap=tab_Sons;tapsi=cut_close;tapsi=workshop_back;tap=sons_Remix;vu=remix_project@8000;egalprojet;tap=remix_cut_thumb;vu=cut_screen@10000;egal=cut_count",
        ),
        scen(
            "p_tempo", "Pro, au tempo du morceau plus lent : avec remix-exemple-2.mp3 déjà séparé dans Remix, « Caler au tempo » laissé allumé, − sur le tempo en haut, S sur la batterie, ▶, ■, rouvre",
            "La chanson suit le tempo du morceau ; plus lente d'un cran, la batterie seule joue sans silence ni saturation ; rouvert, le tempo est le même.", 80,
            PRO + ";vu=remix_follow_tempo;memo=top_tempo;tap=top_tempo;vu=tempo_sheet@5000;tap=tempo_minus;tap=tempo_close;pasvu=tempo_sheet@3000;change=top_tempo;tap=stem_solo_0;jouer;sonne;ecoute=8000@seule;propre;tap=stem_solo_0;arreter;arret;memoprojet;choix;tap=launch_continue;pause=1500;tap=tab_Sons;tapsi=cut_close;tapsi=workshop_back;tap=sons_Remix;vu=remix_project@8000;egalprojet",
        ),
    )
}
