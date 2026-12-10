package com.pocketstudio.model

/**
 * Lot KICK-3: Benjamin's sort of the kicks, style by style (docs/audits/ultra/kick-tri/CHOIX.md, the numbers of
 * the « Kicks par style » page). It decides three things:
 * - the kick each style's tutorial (and a new project's pad) starts on ([tuto]);
 * - the kicks never suggested for a style ([refused]): the library keeps them, after the others;
 * - no 808 is ever a tutorial or suggested kick ([is808]): pack 808s stay in the library, after the others, and the
 *   808 the app makes for a style ([KIT_808_VOICE]) is never on a kick shelf; the 808 stays on its own line.
 */
object KickChoices {
    /** The style's studio kick (the built-in kit's kick, shaped for the style). */
    const val STUDIO: String = "studio"

    /**
     * The kit voice that is the 808's pad (« Kick 2 », lane 1): a style with an 808 ([StudioDrums.BASS_808]) turns it
     * into its 808, so there it is never offered for the kick line; elsewhere it stays a plain second kick.
     */
    val KIT_808_VOICE: Int = StarterWizard.Role.Bass808.lane

    /** True when [styleId]'s kit voice [voice] is its 808 (never a kick). */
    fun kitVoiceIs808(styleId: String?, voice: Int): Boolean = voice == KIT_808_VOICE && styleId in StudioDrums.BASS_808

    /** Each style's tutorial kick: [STUDIO], or the pack file "pack:file" Benjamin chose. */
    val TUTO: Map<String, String> = mapOf(
        "techno" to STUDIO,
        "detroit" to "detroit:kick_01.flac",
        "acid_techno" to "acid_techno:kick_01.flac",
        "hard_techno" to "sel_hard:kick_kick_01.flac",
        "industrial_techno" to "industrial_techno:kick_04.flac",
        "retro_techno" to "acid_techno:kick_01.flac",
        "acidcore" to STUDIO,
        "trance" to "trance:kick_03.flac",
        "house" to STUDIO,
        "deep_house" to STUDIO,
        "tech_house" to "tech_house:kick_03.flac",
        "acid_house" to STUDIO,
        "uk_garage" to STUDIO,
        "dnb" to "dnb:kick_02.flac",
        "jump_up" to "dnb:kick_02.flac",
        "dubstep" to "sel_dubstep:kick_kick_01.flac",
        "minimal" to STUDIO,
        "gabber" to STUDIO,
        "afro_house" to STUDIO,
        "speed_garage" to STUDIO,
        "amapiano" to "amapiano:kick_03.flac",
        "disco" to STUDIO,
        "liquid_dnb" to STUDIO,
        "neurofunk" to "neurofunk:kick_03.flac",
        "jungle" to "jungle:kick_20.flac",
        "riddim" to "sel_dubstep:kick_kick_01.flac",
        "trap" to STUDIO,
        "drill" to STUDIO,
        "phonk" to STUDIO,
        "boom_bap" to "sel_boom_bap:kick_kick_01.flac",
        "grime" to "grime:kick_04.flac",
        "jersey_club" to STUDIO,
        "lofi" to "lofi:kick_04.flac",
        "reggaeton" to STUDIO,
        "afrobeats" to STUDIO,
        "synthwave" to "synthwave:kick_03.flac",
        "pop" to "pop:kick_02.flac",
    )

    /** The pack kicks Benjamin refused for a style ("pack:file"): never suggested there. */
    val REFUSED: Map<String, Set<String>> = mapOf(
        "acidcore" to setOf("gabber:kick_02.flac"),
        "reggaeton" to setOf("reggaeton:kick_01.flac"),
        "afrobeats" to setOf("sel_boom_bap:kick_kick_01.flac"),
    )

    /** [styleId]'s tutorial kick as a pack file ("pack:file"), or null: its studio kick. */
    fun tutoPack(styleId: String): String? = TUTO[styleId]?.takeIf { it != STUDIO }

    /** True when the pack file [packId]/[file] is refused as [styleId]'s kick. */
    fun refused(styleId: String?, packId: String, file: String): Boolean =
        styleId != null && REFUSED[styleId]?.contains("$packId:$file") == true

    /** True for an 808 sound (its kind, or « 808 » in its file name): never a suggested kick. */
    fun is808(sound: PackSound): Boolean = sound.kind == "808" || "808" in sound.file.lowercase()
}
