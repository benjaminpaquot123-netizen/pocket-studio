package com.pocketstudio.model

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot P-42: a part cut in two (S-70-3), then again (S-79-2), sounds as it did uncut; a part that starts in the middle of
 * its scene keeps its bar when the time signature changes (S-70-2). Witnesses: `control_…`.
 */
class P42SongPartsTest {
    private val json = Json { ignoreUnknownKeys = true }

    /** One scene of [bars] bars of drums (a hit on each bar) with a melody of [melody] bars, one note a bar, in [beats]/4. */
    private fun song(bars: Int, melody: Int, part: SongPart, beats: Int = 4): Project {
        val spb = beats * 4
        val scene = Scene(
            "A",
            drums = DrumPattern(steps = bars * spb).let { d -> (0 until bars).fold(d) { p, b -> p.toggle(0, b * spb) } },
            acid = AcidPattern(length = spb),
            synthNotes = NoteClip(steps = melody * spb, notes = List(melody) { Note(it * spb * NoteClip.TICKS_PER_STEP, 24, 60 + it) }),
        )
        return Project(beatsPerBar = beats, drums = scene.drums, acid = scene.acid, synthNotes = scene.synthNotes, scenes = listOf(scene), song = listOf(part)).sanitized()
    }

    /** The bar of its own loop each track plays, bar by bar over the song, as the engine counts it: drums, then the melody. */
    private fun Project.heard(): List<Pair<Int, Int>> = song.flatMap { part ->
        val s = allScenes[part.scene]
        List(partSteps(part) / stepsPerBar) { b ->
            (part.fromBars(SongPart.DRUMS) + b) % (s.drums.steps / stepsPerBar) to (part.fromBars(SongPart.inst(0)) + b) % (s.synthNotes.steps / stepsPerBar)
        }
    }

    // S-70-3.

    @Test
    fun control_aPartCutInTwoGoesOnWhereItWas() {
        val p = song(bars = 1, melody = 1, part = SongPart(0, repeats = 6))
        for (at in 1..5) assertEquals("cut at $at", p.heard(), p.splitSongPart(0, at).sanitized().heard())
    }

    /** The part starts in the middle of its two bars (« Couper » on a part with its own length, then as many repeats): its second half too. */
    @Test
    fun aRepeatedPartThatStartsInTheMiddleIsCutWithoutStartingOver() {
        for (from in 1..3) {
            val p = song(bars = 2, melody = 4, part = SongPart(0, repeats = 4, from = mapOf(SongPart.DRUMS to from, SongPart.inst(0) to from)))
            for (at in listOf(2, 4, 6)) assertEquals("from $from, cut at $at", p.heard(), p.splitSongPart(0, at).sanitized().heard())
        }
    }

    // S-79-2.

    @Test
    fun aPartCutTwiceKeepsAMelodyOfAnotherLengthInPlace() {
        for (melody in 1..5) {
            val p = song(bars = 1, melody = melody, part = SongPart(0, repeats = 8))
            for (first in 1..6) for (then in 1 until 8 - first) {
                val cut = p.splitSongPart(0, first).splitSongPart(1, then).sanitized()
                assertEquals("melody of $melody bars, cut at $first then $then more", p.heard(), cut.heard())
            }
        }
    }

    /**
     * A track the part already carried on is carried on by the cut's bars, also where its loop is back where the part found
     * it: the song playing counts back from there when the cut falls behind the playhead.
     */
    @Test
    fun aTrackAlreadyCarriedOnIsCarriedOnByTheCut() {
        val melody = SongPart.inst(0)
        for (from in 1..5) for (at in 1..17) {
            val p = song(bars = 1, melody = 3, part = SongPart(0, repeats = 6, from = mapOf(melody to from)))
            val cut = p.splitBar(0, at)!!
            assertEquals("from bar $from, cut at $cut", listOf(from, from + cut), p.splitSongPart(0, at).sanitized().song.map { it.fromBars(melody) })
        }
    }

    @Test
    fun control_aFirstCutWhereEveryTrackIsAtItsStartCarriesNothing() {
        val p = song(bars = 1, melody = 3, part = SongPart(0, repeats = 8)).splitSongPart(0, 3).sanitized()
        assertEquals(listOf(emptyMap(), emptyMap<String, Int>()), p.song.map { it.from })
    }

    // S-70-2.

    @Test
    fun aPartThatStartsInTheMiddleOfItsSceneStartsAtTheSameBarInEveryMetre() {
        for (to in Project.MIN_BEATS..Project.MAX_BEATS) for (beats in Project.MIN_BEATS..Project.MAX_BEATS) {
            for (part in listOf(SongPart(0, bars = 3, from = mapOf(SongPart.DRUMS to 1, SongPart.inst(0) to 1)), SongPart(0, repeats = 2, from = mapOf(SongPart.inst(0) to 1)))) {
                val p = song(bars = 2, melody = 2, part = part, beats = beats)
                val changed = p.withBeatsPerBar(to)
                assertEquals("$beats/4 to $to/4", p.heard(), changed.heard())
                assertEquals("$beats/4 to $to/4 and back", p.song, changed.withBeatsPerBar(beats).song)
                assertEquals(p.heard(), changed.withBeatsPerBar(beats).heard())
            }
        }
    }

    /** Four bars of drums fill the loop's 64 steps: 5/4 holds three. */
    @Test
    fun aPartThatStartsInTheLastBarsIsInItsSceneAfterTheLoopLostABar() {
        val p = song(bars = 4, melody = 4, part = SongPart(0, bars = 2, from = mapOf(SongPart.DRUMS to 2, SongPart.inst(0) to 2)))
        val five = p.withBeatsPerBar(5)
        assertEquals(p.song, five.song)
        assertEquals("the melody keeps its four bars", listOf(2, 3), five.heard().map { it.second })
        assertEquals("back in 4/4", p.heard(), five.withBeatsPerBar(4).heard())
    }

    // An older project.

    @Test
    fun anOlderProjectWithPartsCutBeforeOpensAndPlaysTheSame() {
        val old = song(bars = 1, melody = 3, part = SongPart(0, repeats = 2))
            .copy(song = listOf(SongPart(0, repeats = 2), SongPart(0, repeats = 1, from = mapOf(SongPart.inst(0) to 2)), SongPart(0, bars = 5, from = mapOf(SongPart.inst(0) to 3))))
        val text = json.encodeToString(Project.serializer(), old)
        val opened = json.decodeFromString(Project.serializer(), text).sanitized()
        assertEquals(old.song, opened.song)
        assertEquals(old.heard(), opened.heard())
        assertTrue(text.contains("\"from\""))
    }
}
