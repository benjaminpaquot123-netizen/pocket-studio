package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-85, taken from the « cherche » seats: a frozen instrument while tracks come and go. Red before the lot's repair. */
@RunWith(RobolectricTestRunner::class)
class C18t85GelTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The engine's last word per strip, whether each audio track sounds, and the notes sent. */
    private class Sink(private val strips: AloneEngineSink = AloneEngineSink()) : CommandSink by strips {
        val audioOn = HashMap<Int, Boolean>()
        /** How many notes the first track is left with in the part playing now (null: nothing sent). */
        @Volatile var notes: Int? = null
        private var staging = false

        /** The scene goes on outside the song: the engine lets every song clip go, a frozen sound included. */
        var songLeft = false
        val playing get() = strips.playing
        fun heard(track: Int) = strips.heardTrack(InstrumentTrack.mixerChannel(track))
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L && type == AUDIO_ON) audioOn[a] = value > 0.5f
            if (target == 0L && type == STAGING) staging = value > 0.5f || a != 0
            if (target == 0L && type == ARM_SCENE_SWAP && b == LEAVES_SONG) songLeft = true
            if (target == 0L && type == SYNTH_NOTE_COUNT && !staging && a shr 16 == 0) notes = a
            strips.post(target, type, value, a, b)
        }
    }

    private val sink = Sink()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long = 100) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun open(p: Project): RhythmViewModel {
        val id = "c18q-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 40_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
        vm.engineStarted()
        pass()
        return vm
    }

    private fun end(vm: RhythmViewModel) {
        vm.stop()
        pass(500)
    }

    /** A, B, A, all with notes, the first instrument frozen into audio track 0. */
    private fun frozen(ice: Boolean): Project {
        val notes = NoteClip(16, listOf(Note(0, 24, 60), Note(96, 24, 64)))
        val scenes = listOf(Scene("A", synthNotes = notes), Scene("B", synthNotes = notes))
        val p = Project(synthNotes = notes, scenes = scenes, scene = 0, song = listOf(SongPart(0), SongPart(1), SongPart(0))).sanitized()
        return if (ice) Freeze.frozen(p.addTrack("Lead")!!, 0, "a.wav", 6.0, "Synthé")!! else p.addTrack("Lead")!!
    }

    /**
     * How many notes the first instrument is left with in the part heard now, once [act] is done. [follow]: the
     * screens follow the song, so a beat touched loops the part shown (« ⟳ Partie »): the song is left there.
     */
    private fun notesLeftBy(ice: Boolean, follow: Boolean = false, act: (RhythmViewModel) -> Unit): Int {
        val vm = open(frozen(ice))
        vm.playSongPart(0)
        vm.setFollowSong(follow)
        pass(1_000)
        assertTrue("the song plays", sink.playing)
        sink.notes = null
        sink.songLeft = false
        act(vm)
        val left = sink.notes ?: if (ice) 0 else 2
        if (ice) assertEquals("still frozen", setOf(0), Freeze.frozenIds(vm.project.value))
        assertEquals("the song goes on, or its part loops", follow, sink.songLeft)
        end(vm)
        return left
    }

    /** Control: not frozen, its two notes go on. */
    @Test
    fun control_anInstrumentGoesOnWhenATrackIsAdded() = assertEquals(2, notesLeftBy(ice = false) { it.addTrack() })

    /**
     * Control: the part loops outside the song, its frozen sound is let go: the instrument itself is heard, once. Lots
     * P-35 and REP-PAQUET-56, S-85-1: an empty track added no longer loops the part shown, a beat touched still does, and
     * the track added then sends the instruments. Not covered here, and older than P-35: after the beat alone nothing
     * sends the frozen instrument its notes back ([endSongFollow]), see rep-paquet-56-rapport.md.
     */
    @Test
    fun control_theInstrumentTakesOverFromItsFrozenSoundWhenThePartLoops() =
        assertEquals("nothing is heard", 2, notesLeftBy(ice = true, follow = true) { it.toggleHit(1, 4); it.addTrack() })

    @Test
    fun aFrozenInstrumentStaysSilentWhenATrackIsAdded() = assertEquals("the synth plays over its frozen sound", 0, notesLeftBy(ice = true) { it.addTrack() })

    @Test
    fun aFrozenInstrumentStaysSilentWhenATrackIsDeleted() = assertEquals("the synth plays over its frozen sound", 0, notesLeftBy(ice = true) { it.removeTrack(1) })

    @Test
    fun aFrozenInstrumentStaysSilentWhenATrackIsDuplicated() = assertEquals("the synth plays over its frozen sound", 0, notesLeftBy(ice = true) { it.duplicateTrack(1) })

    private companion object {
        const val AUDIO_ON = 56
        const val SYNTH_NOTE_COUNT = 27
        const val STAGING = 39
        const val ARM_SCENE_SWAP = 40
        const val LEAVES_SONG = 3
    }
}
