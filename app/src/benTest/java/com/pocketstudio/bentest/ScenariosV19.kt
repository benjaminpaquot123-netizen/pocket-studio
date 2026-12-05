package com.pocketstudio.bentest

import com.pocketstudio.bentest.Scenarios.Scenario

/**
 * The fixes entered since the v18 test build that a user sees (lot BENTEST-V19, Benjamin 2026-12-04: « tous les
 * tests bien avec les derniers sons et derniers réglages »): one check per fix the robot can replay on the real
 * screens, its acceptance sentence as oracle, played by [ScenariosTour10.jouerRecette] like [ScenariosV16]. They are
 * the first checks of « À contrôler » and the first steps of « Tout tester » ([Retest.v19EnTete]). What the robot
 * cannot replay (an export's last line, the grid in Arabic, a Remix stem) is listed in docs/lots/BENTEST-V19.md.
 */
object ScenariosV19 {
    const val PREFIXE = "v19|"

    private fun ctrl(code: String, label: String, oracle: String, estimeS: Int, recette: String) = Scenario(
        "v19_fix_" + code.lowercase().replace(Regex("[^a-z0-9]+"), "_"),
        "Correctif $code : $label", Scenarios.NIVEAU_MESURE, maxOf(60_000L, estimeS * 3_000L), estimeS, oracle, PREFIXE + recette,
    )

    // FIX-PADLIVE (v19 run): Pad Live's first launch takes more than 3 s on the phone; the checks wait for it, then close it.
    private const val PAD_LIVE = "choix;tap=launch_padlive;vu=padlive_title@30000"
    private const val PAD_LIVE_FERME = "tap=padlive_back;pasvu=padlive@5000"

    /** One check per fix (the acceptance sentence is its oracle). */
    val CONTROLES: List<Scenario> = listOf(
        ctrl("REV-73", "une partie vide se supprime", "Une partie vide que je viens de créer a « Supprimer » dans le menu des parties, et elle disparaît.", 20,
            "studio;tap=tab_Sons;tap=top_scene;tap=scene_new;pause=800;memo=top_scene_text;tap=top_scene;vu=scene_remove;tap=scene_remove;pause=800;change=top_scene_text"),
        // v20: the « ? » is seen, not opened. Its help is a dialog in its own window, which the robot's « retour » (the
        // activity's handlers) does not close: it closed Pad Live under it instead, and the check failed on the robot.
        ctrl("LOT-AIDE-2", "le « ? » du Pad Live", "La barre du Pad Live a un bouton « ? » qui explique le tempo et la prise.", 15,
            "fr;$PAD_LIVE;vu=help_Pad Live;$PAD_LIVE_FERME"),
        // v20: never two checks in a row on the same screen (Pad Live twice in a row in v19).
        ctrl("FIX-ER2", "Mes projets couché", "Téléphone couché, « Mes projets » montre ses trois entrées (assistant, nouveau, importer).", 20,
            "studio;tapsi=tab_Structure;paysage;tap=top_projects;vu=project_wizard;vu=project_new;vu=project_import;debout"),
        ctrl("N29", "le bouton Son de la piste", "Dans Sons, le bouton « ♪ Son » de la piste allumée est à l'écran.", 15, "studio;tap=tab_Sons;unde=track_0,track_1,track_2,track_3;vuexp=^track_sound_"),
        ctrl("L22", "le titre du Pad Live en grande police", "En grande police, le titre du Pad Live est là, sur deux lignes au plus.", 15, "grand;$PAD_LIVE;$PAD_LIVE_FERME"),
        ctrl("T14-N30", "« + Piste » en grande police", "En grande police, le bouton « + Piste » est là avec son texte.", 15, "grand;studio;tap=tab_Sons;vu=track_add;vu=track_add_text"),
    )

    /** Each check's defect code. */
    val DEFAUTS: Map<String, List<String>> = CONTROLES.associate { it.id to listOf(it.label.removePrefix("Correctif ").substringBefore(" : ")) }

    /** The checks, in the order they are played. */
    val CORRECTIFS: List<String> = CONTROLES.map { it.id }

    val LISTE: List<Scenario> = CONTROLES
}
