package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.track
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18-remix-93: « Ma piste est pleine : l'appli me le dit et n'enlève aucune de mes notes. » */
@RunWith(RobolectricTestRunner::class)
class P57PistePleineTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private var vm: RhythmViewModel? = null

    @Before
    fun fresh() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    @After
    fun stop() {
        vm?.stop()
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    /** Two notes a step on [steps] steps, then one more of my own (pitch 72) played in a take. The loop's notes before and after. */
    private fun playedInto(steps: Int): Pair<List<Note>, List<Note>> {
        val v = RhythmViewModel(app).also { vm = it }
        val id = v.project.value.instrumentTracks.first().id
        val notes = (0 until steps).flatMap { s -> listOf(Note(s * NoteClip.TICKS_PER_STEP, 12, 60), Note(s * NoteClip.TICKS_PER_STEP, 12, 64)) }
        v.session.edit { p -> p.copy(synthNotes = NoteClip(256, notes)) }
        fun now() = v.project.value.sceneView(0).track(id).notes.notes
        val before = now()
        assertEquals("control: the loop holds them all", notes.size, before.size)
        v.togglePlay()
        v.takeClockForTest = 5
        v.togglePerformance()
        v.takeClockForTest = 16
        v.tickPerformance()
        assertTrue("recording: ${v.take.value}", v.take.value is TakeUi.Recording)
        v._notice.value = null
        v.liveNoteOn(id, 72, 0.9f)
        v.takeClockForTest = 18
        v.liveNoteOff(id, 72)
        return before to now()
    }

    @Test
    fun aFullLoopKeepsEveryNoteAndSaysIt() {
        val (before, after) = playedInto(NoteClip.MAX_NOTES / 2)
        assertEquals("notes taken away by the one played", emptyList<Note>(), before - after.toSet())
        assertTrue("not a word: « ${vm!!.notice.value} »", "pleine" in vm!!.notice.value.orEmpty())
    }

    @Test
    fun control_aLoopWithRoomTakesTheNote() {
        val (before, after) = playedInto(8)
        assertTrue(after.containsAll(before) && after.any { it.pitch == 72 })
    }
}
