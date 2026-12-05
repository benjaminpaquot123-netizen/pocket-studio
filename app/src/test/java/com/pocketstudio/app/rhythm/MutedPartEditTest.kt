package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Note
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.instrumentTracks
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * FIX-L34, REV-23/49: « Une piste muette reste muette quand je modifie ses notes pendant la lecture. »
 * A track switched off in the song part playing now stays silent when its notes or its steps are edited
 * (the edit went to the engine as written, and the track was heard until the next part).
 */
@RunWith(RobolectricTestRunner::class)
class MutedPartEditTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The bench engine, with every command posted kept as (type, value, a, b). */
    private class Recorder(private val bench: BenchEngine = BenchEngine()) : CommandSink by bench {
        val posts = java.util.concurrent.ConcurrentLinkedQueue<List<Number>>()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            posts += listOf(type, value, a, b)
            bench.post(target, type, value, a, b)
        }
    }

    @After
    fun end() {
        NativeEngine.sink = null
    }

    private fun idle(ms: Long = 20) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    /** A kick and a note in scene A; the song A A, the drums and the first track muted in both parts; playing. */
    private fun playingMuted(engine: Recorder): RhythmViewModel {
        NativeEngine.sink = engine
        val base = Project()
        val inst = SongPart.inst(base.instrumentTracks.first().id)
        val p = base.copy(drums = base.drums.toggle(0, 0), synthNotes = base.synthNotes.add(Note(0, 2, 60)))
            .copy(song = List(2) { SongPart(0, muted = setOf(SongPart.DRUMS, inst)) })
        val id = "muted-edit-${System.nanoTime()}"
        File(app.filesDir, "projects").deleteRecursively()
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 10_000
        while (vm.project.value.song.size != 2) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            idle(); Thread.sleep(5)
        }
        vm.toggleWholeSong()
        while (!vm.transport.value.playing && System.currentTimeMillis() < until) { idle(); Thread.sleep(5) }
        idle(300)
        assertTrue("the song plays", vm.transport.value.playing)
        assertEquals(0, vm.sessionUi.value.songIndex)
        engine.posts.clear()
        return vm
    }

    @Test
    fun aMutedTrackStaysSilentWhenItsNotesAreEdited() {
        val engine = Recorder()
        val vm = playingMuted(engine)
        vm.addNote(Note(4, 2, 64))
        idle(100)
        // CMD_SYNTH_NOTE_COUNT (27) for track 0: the engine's notes count, low 16 bits of a.
        val counts = engine.posts.filter { it[0] == 27 && ((it[2] as Int) shr 16) == 0 }.map { (it[2] as Int) and 0xFFFF }
        assertTrue("the muted track plays no note: $counts", counts.all { it == 0 })
        assertEquals("the edit is kept in the project", 2, vm.project.value.synthNotes.notes.size)
    }

    @Test
    fun mutedDrumsStaySilentWhenATakeIsRedone() {
        val engine = Recorder()
        val vm = playingMuted(engine)
        vm.recordTake(com.pocketstudio.app.record.TakeSource.PADS)
        val until = System.currentTimeMillis() + 10_000
        while (!vm.recording.value && System.currentTimeMillis() < until) { idle(); Thread.sleep(5) }
        idle(300)
        vm.hitPad(1)
        idle(100)
        vm.recordTake(com.pocketstudio.app.record.TakeSource.PADS)
        idle(100)
        assertEquals("the take wrote its hit", 1, vm.noteTake.value?.hits)
        engine.posts.clear()
        vm.redoTake()
        idle(100)
        val heard = engine.posts.filter { it[0] == 10 && (it[1] as Float) > 0f }
        assertTrue("the muted drums get no hit: $heard", heard.isEmpty())
        // « Refaire » started a new take: it ends, and the song stops, while the bench engine is still there.
        if (vm.recording.value) vm.recordTake(com.pocketstudio.app.record.TakeSource.PADS)
        vm.togglePlay()
        idle(300)
    }

    @Test
    fun mutedDrumsStaySilentWhenAStepIsAdded() {
        val engine = Recorder()
        val vm = playingMuted(engine)
        vm.toggleHit(0, 4)
        idle(100)
        // CMD_SET_DRUM_HIT (10): velocity in value, lane in a, step in b's low 16 bits.
        val heard = engine.posts.filter { it[0] == 10 && (it[1] as Float) > 0f }
        assertTrue("the muted drums get no hit: $heard", heard.isEmpty())
        assertTrue("the edit is kept in the project", 4 in vm.project.value.drums.lanes[0].hits.keys)
    }
}
