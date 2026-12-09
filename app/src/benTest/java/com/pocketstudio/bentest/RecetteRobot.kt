package com.pocketstudio.bentest

/**
 * Lot H, H2 (Benjamin's v24 feedback: « le robot ne joue pas la recette »): the recette's controls the robot can judge on
 * its own (a screen's state, a sheet that opens, a text shown, a sound measured), played as tour 10 recipes, and the
 * reason the others stay in Benjamin's hands (an ear, the eyes, TalkBack, one of his songs…). Every tag a recipe names
 * exists in app/src/main (LotHBenTestTest checks it). The lights land in the recette's logbook (see [reporter]).
 *
 * Fresh review (lot H2), known limits kept for a later lot: « Tout tester » without a retest plays only the v19 fixes, so
 * the recette recipes run from the card's button or a ticked retest; some recipes check less than their sentence (SEA-75
 * the name field only, LP-68 not the list's top, LP-59 not the effects, LP-41 the cue's presence not its rhythm,
 * DIALOG-47 a non-empty list, which reads red on a phone with no project); a hand answer always wins over the robot.
 */
object RecetteRobot {
    /** The pack « Tout tester » and the recette card start. */
    const val PAQUET = "recette"

    /** How the robot's answers start in the recette's logbook (a hand answer never does). */
    const val ROBOT = "robot : "

    private const val PREFIXE_ID = "t10_rec_"
    private const val PLUS = "unde=tab_Plus,top_more,thumb_more"
    private const val PARTAGER = "unde=top_share,thumb_share"
    private const val PAD_LIVE = "choix;tap=launch_padlive;vu=padlive_title@30000"
    private const val PAD_LIVE_FIN = "tap=padlive_back;pasvu=padlive_title@5000"

    /** The controls the robot plays, by id: their recipe (ops of [ScenariosTour10.jouerRecette]). */
    val RECETTES: Map<String, String> = linkedMapOf(
        "LP-28" to "$PAD_LIVE;tap=padlive_back;pasvu=padlive_title@5000;vu=launch;tap=launch_padlive;vu=padlive_title@30000;retour;pasvu=padlive_title@5000;vu=launch",
        "SEA-28" to "studio;choix;vu=launch_continue;vu=launch_demo",
        "SEA-75" to "studio;choix;vu=launch_continue;vu=launch_name",
        "DIALOG-47" to "studio;tap=top_projects;vu=projects;pasvu=projects_empty;retour;pasvu=projects",
        "LP-47" to "$PAD_LIVE;vu=padlive_pack;vu=padlive_pack_icon;$PAD_LIVE_FIN",
        "LP-59" to "$PAD_LIVE;tap=padlive_challenge_open;vu=padlive_challenge_title;vu=padlive_rec;$PAD_LIVE_FIN",
        "LP-41" to "$PAD_LIVE;tap=padlive_challenge_open;vu=padlive_challenge_dots;vu=padlive_challenge_cue@5000;$PAD_LIVE_FIN",
        "LP-61" to "studio;$PLUS;vu=plus_files",
        "SEA-65" to "studio;$PLUS;tap=plus_files;vu=my_exports;tapsi=my_exports_close",
        "LP-68" to "studio;$PLUS;tap=plus_mode;vu=mode_switch;tapsi=mode_switch_close;pasvu=mode_switch",
        "SEA-64" to "studio;$PARTAGER;vu=share_sheet;tap=share_listen;sonne;arreter;tapsi=share_close",
        "LP-62" to "studio;$PLUS;unde=tool_Midi;vuexp=^(midi_import|import_midi)$",
    )

    /** The scenario id of control [id]. */
    fun scenarioId(id: String): String = PREFIXE_ID + id.lowercase().replace(Regex("[^a-z0-9]+"), "_")

    /** The control a scenario id plays (null: not a recette scenario). */
    fun controle(step: String): String? = RECETTES.keys.firstOrNull { scenarioId(it) == step }

    /** The recette's automatic controls as scenarios. */
    val LISTE: List<Scenarios.Scenario>
        get() = RecetteReprise.CONTROLES.filter { it.id in RECETTES && !it.enAttente }.map { c ->
            Scenarios.Scenario(
                scenarioId(c.id), "Recette : ${c.attendu}", Scenarios.NIVEAU_MESURE, 90_000, 30,
                c.attendu, ScenariosTour10.PREFIXE + RECETTES.getValue(c.id), c.id,
            )
        }

    /** Whether the robot plays [c] itself. */
    fun automatique(c: Recette.Controle): Boolean = !c.enAttente && c.id in RECETTES

    /** How many of [controles] the robot plays. */
    fun combien(controles: List<Recette.Controle> = RecetteReprise.CONTROLES): Int = controles.count { automatique(it) }

    /** « 12 contrôles sur 145 joués par le robot ». */
    fun resume(controles: List<Recette.Controle> = RecetteReprise.CONTROLES): String =
        "${combien(controles)} contrôles sur ${controles.size} joués par le robot, les autres à toi"

    /** Why Benjamin keeps [c] (null when the robot plays it). */
    fun raison(c: Recette.Controle): String? {
        if (automatique(c)) return null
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
     * reason), grey = nothing (Benjamin keeps the control). The last light of each step counts. [lines] are this run's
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
                else -> {}
            }
        }
    }
}
