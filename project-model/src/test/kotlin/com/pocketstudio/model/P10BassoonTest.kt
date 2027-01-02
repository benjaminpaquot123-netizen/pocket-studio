package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot P-10, S-n5-2: « Une piste de basson nommée en polonais, turc, chinois ou japonais n'est pas prise pour une basse. » */
class P10BassoonTest {
    private fun basses(name: String) = Project(
        tracks = listOf(InstrumentTrack(1, name)),
        scenes = listOf(Scene("A", trackNotes = mapOf(1 to NoteClip(notes = listOf(Note(0, 24, 36)))))),
    ).bassTrackIds().toList()

    @Test
    fun aBassoonIsNoBassInAnyLanguage() {
        val taken = listOf("Fagot", "Fagoty", "Fagotów", "Fagotten", "Fagotlar", "Fagottsolo", "Fagot solo", "大管", "低音管", "巴松", "ファゴット", "バスーン", "바순")
            .filter { basses(it).isNotEmpty() }
        assertEquals("bassoons taken for a bass", emptyList<String>(), taken)
    }

    @Test
    fun control_aBassIsStillABass() {
        val missed = listOf("Basse", "Bas", "ベース", "贝斯", "Basse 808").filter { basses(it).isEmpty() }
        assertEquals("basses missed", emptyList<String>(), missed)
    }
}
