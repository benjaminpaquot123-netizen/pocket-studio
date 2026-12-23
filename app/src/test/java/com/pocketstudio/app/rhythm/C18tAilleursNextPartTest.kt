package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-AILLEURS Y1: the song plays its first part; a cell copied in the grid onto the next part, already sent to the engine, must be heard there. Red on the base. */
@RunWith(RobolectricTestRunner::class)
class C18tAilleursNextPartTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The bench engine, and what the next part holds as Engine.cpp keeps it: a curve's target sent (again) wipes its waiting points; a curve with none waiting keeps its own. */
    private class Next(private val bench: BenchEngine = BenchEngine()) : CommandSink by bench {
        private var staging = false
        private val playing = HashMap<Int, HashMap<Int, Float>>()
        private val waiting = HashMap<Int, HashMap<Int, Float>>()
        private val notes = HashMap<Int, Int>()

        @Synchronized
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            when (type) {
                STAGING -> staging = value > 0f
                CURVE_TARGET -> { playing.remove(a); waiting.remove(a) }
                CURVE_POINT -> (if (staging) waiting else playing).getOrPut(a) { HashMap() }[b] = value
                NOTE_COUNT -> if (staging) notes[a ushr 16] = a and 0xFFFF
            }
            bench.post(target, type, value, a, b)
        }

        /** The first point of each curve and the count of notes of each track, once the next part has started. */
        @Synchronized
        fun held() = Held((playing + waiting).mapValues { (_, points) -> points[0]?.takeIf { it >= 0f } }, HashMap(notes))
    }

    private class Held(private val curves: Map<Int, Float?>, private val notes: Map<Int, Int>) {
        fun curve(lane: Int): Float? = curves[lane]
        fun notes(track: Int): Int = notes[track] ?: 0
    }

    @After
    fun end() {
        NativeEngine.sink = null
    }

    private fun idle(ms: Long = 20) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    /** What waits for the second part once [edit] is done in the first, the song playing and the screens staying put. */
    private fun next(p: Project, edit: (RhythmViewModel) -> Unit): Held {
        val engine = Next()
        NativeEngine.sink = engine
        val id = "c18-oubli-${System.nanoTime()}"
        File(app.filesDir, "projects").deleteRecursively()
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 10_000
        while (vm.project.value.song.size != p.song.size) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            idle(); Thread.sleep(5)
        }
        vm.setFollowSong(false)
        vm.toggleWholeSong()
        while (!vm.transport.value.playing && System.currentTimeMillis() < until) { idle(); Thread.sleep(5) }
        idle(300)
        assertTrue("the song plays", vm.transport.value.playing)
        edit(vm)
        repeat(4) { idle(50) }
        assertEquals("still in the first part", 0, vm.sessionUi.value.songIndex)
        assertEquals("the song goes on, no loop", false, vm.loopPart.value)
        val held = engine.held()
        vm.togglePlay(); idle(300)
        return held
    }

    /** Two parts of one bar, a note of the first track in each. */
    private fun twoParts(): Project {
        val base = Project()
        val a = Scene("A", drums = base.drums.toggle(0, 0), synthNotes = NoteClip(steps = 16, notes = listOf(Note(0, 96, 60))))
        val b = Scene("B", drums = base.drums.toggle(0, 0), synthNotes = NoteClip(steps = 16, notes = listOf(Note(0, 96, 67))))
        return base.copy(drums = a.drums, synthNotes = a.synthNotes, scenes = listOf(a, b), song = listOf(SongPart(0), SongPart(1)))
    }

    @Test
    fun controlTheNextPartHasTheNoteOfTheFirstTrack() = assertEquals(1, next(twoParts()) {}.notes(0))

    /** « Copier une autre case » in the Live grid, onto the cell of the part that comes next. */
    @Test
    fun aCellCopiedIntoTheNextPartIsHeardThere() {
        val p = twoParts().let { q -> q.copy(scenes = q.scenes.mapIndexed { i, s -> if (i == 1) s.copy(synthNotes = NoteClip(steps = 16)) else s }) }
        assertEquals(1, next(p) { assertTrue(it.copyCell(SongPart.inst(0), 0, SongPart.inst(0), 1)) }.notes(0))
    }

    private companion object {
        const val STAGING = 39
        const val CURVE_TARGET = 37
        const val CURVE_POINT = 38
        const val NOTE_COUNT = 27
    }
}
