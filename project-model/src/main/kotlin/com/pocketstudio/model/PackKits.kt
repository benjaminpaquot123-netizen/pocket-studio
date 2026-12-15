package com.pocketstudio.model

/**
 * A downloaded pack as a whole drum kit (the Rythme tab's « Kit ▾ »): a sound for each of the
 * 16 pads, of the kind the pad plays in the built-in kit (kick, snare, hats, toms…). A second
 * pad of the same kind takes the pack's next sound (« Kick 2 »). A pad whose kind the pack does
 * not have keeps the built-in voice. The Cymbal pad takes a ride, then any sound named as a cymbal
 * (crash, splash…), and an open hat only when the pack has nothing else.
 */
object PackKits {
    /** The kinds each pad takes, best first ([SoundPacks.KIND_LABELS] ids), in DrumKit voice order. */
    val LANE_KINDS: List<List<String>> = listOf(
        listOf("kick"), listOf("kick"), listOf("snare"), listOf("snare", "clap"),
        listOf("clap", "snare"), listOf("hat"), listOf("open_hat", "hat"), listOf("tom", "perc"),
        listOf("tom", "perc"), listOf("tom", "perc"), listOf("perc", "snare"), listOf("perc"),
        listOf("ride", "open_hat"), listOf("perc", "hat"), listOf("perc"), listOf("fx", "perc"),
    )

    /** The kind pad [lane] takes from [m], or null when the pack has none of its kinds. */
    private fun kindOf(m: PackManifest, lane: Int): String? = LANE_KINDS[lane].firstOrNull { m.ofKind(it).isNotEmpty() }

    /** The Cymbal pad (Role.Ride's lane). */
    const val CYMBAL_LANE = 12

    private val CYMBAL_WORDS = listOf("ride", "crash", "cymbal", "cymbale", "splash", "china")

    /** A sound named or tagged as a cymbal, whatever its kind (a crash filed under fx…). */
    private fun isCymbal(s: PackSound): Boolean {
        val text = (listOf(s.name, s.file) + s.tags).joinToString(" ").lowercase()
        return CYMBAL_WORDS.any { w -> Regex("(^|[^a-z])$w").containsMatchIn(text) }
    }

    /** The Cymbal pad's sound: a ride, then a cymbal by name, then (nothing else) an open hat. */
    private fun cymbalOf(m: PackManifest): PackSound? =
        m.ofKind("ride").firstOrNull()
            ?: SoundPacks.KIND_LABELS.keys.filter { it != "loop" && it != "open_hat" }
                .firstNotNullOfOrNull { k -> m.ofKind(k).firstOrNull(::isCymbal) }
            ?: m.ofKind("open_hat").firstOrNull()

    /** The pack's sound for each pad that has one (pad, sound). */
    fun sounds(m: PackManifest): List<Pair<Int, PackSound>> {
        val cymbal = cymbalOf(m)
        val taken = HashSet<PackSound>()
        // The Cymbal pad chooses first, so the pads after it of the same kind take the pack's next sounds.
        cymbal?.let { taken += it }
        return LANE_KINDS.indices.mapNotNull { lane ->
            if (lane == CYMBAL_LANE) return@mapNotNull cymbal?.let { lane to it }
            val kind = kindOf(m, lane) ?: return@mapNotNull null
            val list = m.ofKind(kind)
            val nth = (0 until lane).count { it != CYMBAL_LANE && kindOf(m, it) == kind }
            val pick = list.firstOrNull { it !in taken } ?: list[nth % list.size]
            taken += pick
            lane to pick
        }
    }

    /** A pack that can make a kit: it has kicks or snares. */
    fun hasDrums(m: PackManifest): Boolean = m.ofKind("kick").isNotEmpty() || m.ofKind("snare").isNotEmpty()
}
