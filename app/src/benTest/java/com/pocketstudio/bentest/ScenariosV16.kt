package com.pocketstudio.bentest

import com.pocketstudio.bentest.Scenarios.Scenario

/**
 * The fixes entered since the v15 test build (lot BENTEST-V16, chef 2026-12-04): one check per fix the robot can
 * replay on the real screens, its acceptance sentence as oracle, played by [ScenariosTour10.jouerRecette] like
 * [ScenariosV15]. With the v15 checks not yet seen green they form « À contrôler », played first by « Contrôler
 * puis découvrir » ([Retest.controlerPuisDecouvrir]). What the robot cannot read (a word in another language, a
 * sound's energy) is left to Benjamin's eye or ear: see docs/lots/BENTEST-V16.md.
 */
object ScenariosV16 {
    const val PREFIXE = "v16|"

    /** The checklist's title for these checks (shared with the v15 ones). */
    const val GROUPE = Retest.A_CONTROLER

    private fun ctrl(code: String, suffixe: String, label: String, oracle: String, estimeS: Int, recette: String) = Scenario(
        "v16_fix_" + code.lowercase().replace(Regex("[^a-z0-9]+"), "_") + (if (suffixe.isEmpty()) "" else "_$suffixe"),
        Scenarios.phrase(Scenarios.clair(label)), Scenarios.NIVEAU_MESURE, maxOf(60_000L, estimeS * 3_000L), estimeS, oracle, PREFIXE + recette, code,
    )

    private const val STRUCTURE = "studio;tap=tab_Structure"

    // The Structure shows a part's ▶ (part_play_i) or, its pieces grouped, its section's (song_section_play_i, i its
    // first piece; D9): the second section's ▶ when the first holds two pieces.
    private const val SECTION_2 = "song_section_play_2"
    private const val FICHE = "$STRUCTURE;tap=part_open_0;vu=part_sheet"

    /** One check per fix (the acceptance sentence is its oracle). */
    val CONTROLES: List<Scenario> = listOf(
        ctrl("C1", "", "à l'énergie 2 la partie garde un son", "À l'énergie 2, la partie n'est pas muette : son ▶ fait sortir du son.", 25, "$FICHE;tap=part_energy_2;pause=600;retour;tap=part_play_0;sonne;arreter"),
        ctrl("C2", "", "la ligne acid du rétro techno joue", "Le style rétro techno joue en direct sans trou ni silence, avec sa ligne acid.", 60, "scen=style:retro_techno;propre"),
        ctrl("C4", "", "les bouts d'une partie sont groupés", "Dans Le morceau, les bouts d'une même partie sont rangés sur une ligne « Voir les bouts ».", 15, "$STRUCTURE;tapsi=structure_parts;grissans=^(song_section_|part_play_)~le morceau n'a aucune partie à l'écran;grissans=^song_section_open_~aucune partie du morceau n'est en plusieurs bouts;vuexp=^song_section_open_"),
        ctrl("C5", "double", "le bouton ×2 double la partie", "La fiche d'une partie a un bouton « ×2 » qui double sa longueur, et la fiche reste ouverte.", 20, "$FICHE;vu=part_double;tap=part_double;pause=600;vu=part_sheet"),
        ctrl("C5", "mesure", "plus et moins changent d'une mesure", "Les boutons + et − de la fiche changent la partie d'une mesure, et la fiche reste ouverte.", 20, "$FICHE;tap=part_longer;pause=400;tap=part_shorter;pause=400;vu=part_sheet"),
        ctrl("C11", "", "« ▶ le morceau » rejoue depuis le début", "Après avoir joué une partie, « ▶ le morceau » rejoue tout le morceau depuis le début.", 25, "$STRUCTURE;tapsi=structure_parts;tapsi=song_section_open_0;unde=part_play_1,song_section_play_1,$SECTION_2;pause=1500;unde=thumb_play,top_song;sonne;vu=top_position_bar;arreter"),
        ctrl("FIX-TE2", "", "la barre du haut montre la mesure", "Pendant la lecture, la barre du haut montre « mes. » et la mesure jouée.", 20, "$STRUCTURE;tapsi=structure_parts;unde=part_play_0,song_section_play_0;sonne;vu=top_position_bar;arreter"),
    )

    /** Each check's defect code. */
    val DEFAUTS: Map<String, List<String>> = CONTROLES.associate { it.id to listOf(it.code) }

    /** The checks the home counts with the v15 ones. */
    val CORRECTIFS: List<String> = CONTROLES.map { it.id }

    val LISTE: List<Scenario> = CONTROLES
}
