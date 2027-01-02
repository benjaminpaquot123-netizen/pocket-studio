package com.pocketstudio.app.mixer

import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.Remix
import com.pocketstudio.model.SongPart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot REP-T17-MIX, « Ce qui joue »: who wrote a curve (T17-135), who is really heard in each part (MIX-JOUE). */
@RunWith(RobolectricTestRunner::class)
class RepT17MixWhatPlaysTest {
    private val live = "Écrite depuis la page Live."

    @Test
    fun aCurveLaidByTheAssistantIsNotSaidWrittenFromLive() {
        val laid = AutomationLane(AutoTarget(AutoTarget.VOLUME, 0), mode = AutomationLane.SONG, songPerBeat = true, songOnly = true)
        assertFalse(laneModeText(laid), live in laneModeText(laid))
    }

    @Test
    fun aCurveWrittenFromLiveStillSaysSo() {
        val written = AutomationLane(AutoTarget(AutoTarget.VOLUME, 0), mode = AutomationLane.SONG, songPerBeat = true)
        assertTrue(laneModeText(written), live in laneModeText(written))
    }

    private val drums = DrumPattern(steps = 16).toggle(0, 0)

    private fun synth(vararg steps: Int, loop: Int = 16) =
        NoteClip(steps = loop, notes = steps.map { Note(start = it * NoteClip.TICKS_PER_STEP, length = NoteClip.TICKS_PER_STEP, pitch = 60) })

    private fun who(p: Project) = whoPlaysWhere(p.sanitized()).map { it.second }

    private fun synthName(p: Project) = com.pocketstudio.model.DefaultNames.shown(p.sanitized().instrumentTracks.first { it.id == 0 }.name)

    @Test
    fun notesAllPastTheLoopsEndAreNotSaidToPlay() {
        val p = Project(drums = drums, synthNotes = synth(20, 24)).copy(song = listOf(SongPart(0)))
        assertTrue("the notes are kept past the loop's end", p.sanitized().synthNotes.let { it.notes.isNotEmpty() || it.hidden.isNotEmpty() })
        assertFalse("${who(p)}", synthName(p) in who(p)[0])
        val heard = p.copy(synthNotes = synth(4, 24))
        assertTrue("${who(heard)}", synthName(heard) in who(heard)[0])
    }

    @Test
    fun aNoteThePartStopsBeforeIsNotSaidToPlay() {
        val p = Project(drums = drums.copy(steps = 32), synthNotes = synth(20, loop = 32)).copy(song = listOf(SongPart(0, bars = 1), SongPart(0, bars = 2)))
        assertEquals("${who(p)}", listOf(false, true), who(p).map { synthName(p) in it })
        // The first bar already played in the part before: the second one's note is heard.
        val next = p.copy(song = listOf(SongPart(0, bars = 1, from = mapOf(SongPart.inst(0) to 1))))
        assertTrue("${who(next)}", synthName(next) in who(next)[0])
    }

    @Test
    fun theRemixIsNamedWhereItPlays() {
        // 120 BPM: a bar lasts 2 s; a song of 2 s fills the first part only.
        val p = Project(drums = drums, tempoBpm = 120.0, remix = Remix(setId = "s", name = "Ma chanson", seconds = 2.0))
            .copy(song = listOf(SongPart(0, bars = 1), SongPart(0, bars = 1)))
        assertEquals("${who(p)}", listOf(true, false), who(p).map { "Remix · Ma chanson" in it })
        val cut = p.copy(song = p.song.map { it.copy(muted = setOf(SongPart.REMIX)) })
        assertTrue("${who(cut)}", who(cut).none { names -> names.any { "Remix" in it } })
        val none = p.copy(remix = Remix())
        assertTrue("${who(none)}", who(none).none { names -> names.any { "Remix" in it } })
    }
}
