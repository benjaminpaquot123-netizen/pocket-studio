package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.NewTracks
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.TrackKind
import com.pocketstudio.model.instrumentTracks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-73 (C18-rythme-62): « Écrire une mélodie pour moi » loops on whole bars in every metre. */
@RunWith(RobolectricTestRunner::class)
class C18t73WaltzMelodyTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(prepare: (Project) -> Project = { it }): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true; it.session.edit { p -> prepare(p) } }
    }

    private fun written(beats: Int): Pair<Project, NoteClip> {
        val vm = vm { it.copy(beatsPerBar = beats) }
        vm.addTrackOf(TrackKind.Melody, write = true)
        return vm.project.value.let { it to it.instrumentTracks.last().notes }
    }

    /** The same in 3/4: the clip holds whole bars. */
    @Test
    fun theMelodyWrittenForMeInThreeFourHoldsWholeBars() {
        val (p, clip) = written(3)
        assertEquals("steps past the last whole bar", 0, clip.steps % p.stepsPerBar)
    }

    /** In every metre: as many bars as in 4/4, each one starting as its bar in 4/4 does. */
    @Test
    fun everyMetreHasTheSameBarsAsFourFour() {
        val (_, four) = written(4)
        fun NoteClip.bar(i: Int, steps: Int, upTo: Int): List<Pair<Int, Int>> {
            val from = i * steps * NoteClip.TICKS_PER_STEP
            return notes.filter { it.start - from in 0 until upTo * NoteClip.TICKS_PER_STEP }.map { (it.start - from) to it.pitch }.sortedBy { it.first }
        }
        for (beats in listOf(2, 3, 5, 6, 7)) {
            val (p, clip) = written(beats)
            val bar = p.stepsPerBar
            assertEquals("$beats/4", four.steps / 16, clip.steps / bar)
            assertEquals("$beats/4", 0, clip.steps % bar)
            for (i in 0 until clip.steps / bar) assertEquals("$beats/4, bar ${i + 1}", four.bar(i, 16, minOf(16, bar)), clip.bar(i, bar, minOf(16, bar)))
            assertTrue("$beats/4: a note past the loop", clip.notes.all { n: Note -> n.start + n.length <= clip.ticks })
        }
    }

    /** Control: 4/4 is the assistant's own line, to the note. */
    @Test
    fun control_fourFourIsUnchanged() {
        val clip = NewTracks.melody(Project(), null).first
        assertEquals(0, clip.steps % 16)
        assertEquals(clip.notes.map { it.start to it.pitch }, written(4).second.notes.map { it.start to it.pitch })
    }
}
