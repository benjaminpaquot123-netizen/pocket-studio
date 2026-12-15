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

    /** The Cymbal pad (Role.Ride's lane). */
    const val CYMBAL_LANE = 12

    private val CYMBAL_WORDS = listOf("ride", "crash", "cymbal", "cymbale", "splash", "china")

    /** A sound named or tagged as a cymbal, whatever its kind (a crash filed under fx…). */
    private fun isCymbal(s: PackSound): Boolean {
        val text = (listOf(s.name, s.file) + s.tags).joinToString(" ").lowercase()
        return CYMBAL_WORDS.any { w -> Regex("(^|[^a-z])$w").containsMatchIn(text) }
    }

    /** The Cymbal pad's own cymbal: a ride, else a sound named as a cymbal (never a loop nor an open hat). */
    private fun cymbalOf(m: PackManifest): PackSound? =
        m.ofKind("ride").firstOrNull()
            ?: SoundPacks.KIND_LABELS.keys.filter { it != "loop" && it != "open_hat" }
                .firstNotNullOfOrNull { k -> m.ofKind(k).firstOrNull(::isCymbal) }

    /**
     * The pack's sound for each pad that has one (pad, sound). The Cymbal pad takes the pack's cymbal and no
     * other pad takes it; without one, every pad (the Cymbal pad's open hat included) chooses as it always did.
     */
    fun sounds(m: PackManifest): List<Pair<Int, PackSound>> {
        val cymbal = cymbalOf(m)
        fun pool(kind: String) = m.ofKind(kind).filter { it != cymbal }
        val kinds = LANE_KINDS.indices.map { lane ->
            if (lane == CYMBAL_LANE && cymbal != null) null else LANE_KINDS[lane].firstOrNull { pool(it).isNotEmpty() }
        }
        return LANE_KINDS.indices.mapNotNull { lane ->
            if (lane == CYMBAL_LANE && cymbal != null) return@mapNotNull lane to cymbal
            val kind = kinds[lane] ?: return@mapNotNull null
            val list = pool(kind)
            val nth = (0 until lane).count { kinds[it] == kind }
            lane to list[nth % list.size]
        }
    }

    /** A pack that can make a kit: it has kicks or snares. */
    fun hasDrums(m: PackManifest): Boolean = m.ofKind("kick").isNotEmpty() || m.ofKind("snare").isNotEmpty()
}
