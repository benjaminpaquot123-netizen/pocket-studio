package com.pocketstudio.bentest

import com.pocketstudio.bentest.Scenarios.Scenario

/**
 * « Correctifs depuis v14 » in « BenStudio Test » (lot BENTEST-V15, chef 2026-12-03): one check per defect fixed
 * since the v14 test build that the robot can replay on the real screens, its acceptance sentence as oracle. The
 * recipes use tour 10's steps ([ScenariosTour10.OPS]) and are played by [ScenariosTour10.jouerRecette] (green,
 * red, or grey when the phone cannot play it). What the robot cannot read (a size, a gap, a sound's quality) is
 * left to Benjamin: see docs/lots/BENTEST-V15.md.
 */
object ScenariosV15 {
    const val PREFIXE = "v15|"

    /** The checklist's title for these checks (« À contrôler » with the v16 ones since BENTEST-V16). */
    const val GROUPE = Retest.A_CONTROLER

    private fun ctrl(code: String, suffixe: String, label: String, oracle: String, estimeS: Int, recette: String) = Scenario(
        "v15_fix_" + code.lowercase().replace(Regex("[^a-z0-9]+"), "_") + (if (suffixe.isEmpty()) "" else "_$suffixe"),
        Scenarios.phrase(Scenarios.clair(label)), Scenarios.NIVEAU_MESURE, maxOf(60_000L, estimeS * 3_000L), estimeS, oracle, PREFIXE + recette, code,
    )

    private const val NOUVEAU = "studio;tap=top_projects;vu=projects;tap=project_new"
    private const val STRUCTURE = "studio;tap=tab_Structure"
    // Structure shows the timeline a switch away (StructureSwitch); open_timeline lives only in the full session view.
    private const val CHRONO = "$STRUCTURE;tap=structure_timeline;vu=timeline_screen"
    private const val FICHE = "$STRUCTURE;tap=part_open_0;vu=part_sheet"

    /** The styles whose sound changed since v14 (kick, levels, mix): each plays live without a hole or a silence. */
    val STYLES = listOf("jungle", "afrobeats", "phonk", "liquid_dnb", "deep_house", "pop", "gabber", "trap", "grime", "reggaeton")

    /** One check per fix (the acceptance sentence is its oracle). */
    val CONTROLES: List<Scenario> = listOf(
        ctrl("CS-G2", "dubstep", "Dubstep en une touche", "Pour un nouveau morceau, Dubstep se choisit d'une seule touche.", 15, "$NOUVEAU;vu=one_touch_styles;vu=one_touch_dubstep"),
        ctrl("CS-G2", "zero", "partir de zéro propose un style", "« Partir de zéro » me propose de choisir un style (ou aucun).", 20, "$NOUVEAU;vu=start_empty_style"),
        ctrl("CS-G1", "", "longueur Moyen dans l'assistant", "L'assistant me propose la longueur « Moyen » (environ 3 minutes).", 25, "studio;tap=top_projects;tap=project_wizard;vu=wizard;tap=wizard_family_Techno;tap=wizard_style_techno;tap=wizard_style_choose_techno;unde=wizard_length_medium,wizard_next;vu=wizard_length_medium"),
        // v21: the name field is on top of « Nouveau morceau » itself; « Partir de zéro » left that page (recipe out of date).
        ctrl("P-g12", "", "le nouveau morceau demande son nom", "Quand je pars de zéro, l'appli me demande le nom du morceau.", 20, "$NOUVEAU;vu=new_project_name"),
        ctrl("P-g15", "", "limiteur coupable dans Partager", "Dans Partager, je peux toujours choisir « Désactivée » pour le limiteur.", 15, "studio;unde=top_share,thumb_share;vu=share_sheet;vu=share_target_OFF;tap=share_close;pasvu=share_sheet"),
        ctrl("CS-9", "", "▶ d'une partie la fait jouer", "Le bouton ▶ d'une partie la fait jouer, et le son sort.", 20, "$STRUCTURE;tap=part_play_0;sonne;arreter"),
        ctrl("P-g7", "", "la fiche de partie reste ouverte", "Quand je rallonge une partie, sa fiche reste ouverte.", 20, "$FICHE;tap=part_longer;pause=600;vu=part_sheet"),
        // Lot D: after a fill the sheet stays open and says « Fait : … » (a line, not a button); « Fermer » closes it.
        ctrl("CS-5", "", "la fiche de partie dit « Fait »", "Après « Fill à la fin », la fiche de la partie reste ouverte et dit « Fait » ; « Fermer » la ferme.", 20, "$FICHE;tap=part_fill;pause=600;vu=part_sheet;vu=part_sheet_done;tap=part_sheet_close;pasvu=part_sheet"),
        ctrl("CS-7", "", "retirer une partie demande confirmation", "Retirer une partie me demande de confirmer avant.", 15, "$FICHE;tap=part_remove_0;vu=part_remove_confirm_0;retour"),
        ctrl("P-G2", "", "le bouton ajuster de la chronologie répond", "Dans la chronologie, le bouton « ajuster » répond et la grille reste là.", 20, "$CHRONO;tap=timeline_fit;vu=timeline_grid;vu=timeline_ruler"),
        ctrl("P-g10", "", "renommer une partie depuis la chronologie", "Depuis la chronologie, j'ouvre la fiche d'une partie pour la renommer.", 20, "$CHRONO;long=timeline_grid;tap=tl_part_sheet;vu=part_sheet"),
    ) + STYLES.map { st ->
        ctrl("SON-v15", st, "${st.replace('_', ' ')} joue sans trou", "Le style ${st.replace('_', ' ')} joue en direct sans trou, sans silence et sans décrochage.", 60, "scen=style:$st;propre")
    }

    /** Each check's defect code. */
    val DEFAUTS: Map<String, List<String>> = CONTROLES.associate { it.id to listOf(it.code) }

    /** The checks the home counts and its v15 button plays. */
    val CORRECTIFS: List<String> = CONTROLES.map { it.id }

    val LISTE: List<Scenario> = CONTROLES
}
