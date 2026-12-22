package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone « rythme »: « Écouter seule » and the « Solo actif » banner touched together. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeSoloSeulTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private val sink = AloneEngineSink()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long = 50) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle()
            Thread.sleep(5)
        }
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "c18-solo-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.tracks.size == p.tracks.size && vm.project.value.song.size == p.song.size }
        vm.engineStarted()
        idle()
        return vm
    }

    private val bassCh = InstrumentTrack.mixerChannel(1)

    /** A kick (pad 0), a snare (pad 2), a hat (pad 5) and a bass on track 1 the project keeps soloed; the snare cut. */
    private fun song(): Project {
        var p = Project(song = listOf(SongPart(0))).addTrack("Basse")!!
        p = p.copy(tracks = p.tracks.map { it.copy(notes = NoteClip(notes = listOf(Note(0, 36, 40)))) })
        p = p.copy(drums = p.drums.setHit(0, 0, true).setHit(0, 8, true).setHit(2, 4, true).setHit(5, 2, true))
        return p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c ->
            when (i) {
                bassCh -> c.copy(solo = true)
                Mixer.padChannel(2) -> c.copy(mute = true)
                else -> c
            }
        }))
    }

    private fun listenedAlone(): RhythmViewModel {
        val vm = open(song())
        vm.toggleAlone(AloneTarget.ofSongKey("inst:1"), from = "mix")
        idle()
        assertTrue("the bass is heard", sink.heardTrack(bassCh))
        assertFalse("the kick is not", sink.heardPad(0))
        return vm
    }

    private fun stillAlone(vm: RhythmViewModel) {
        idle()
        assertFalse("the project's solo is gone", vm.project.value.mixer.channels.any { it.solo })
        if (vm.alone.value == null) return
        assertEquals("« Écouter seule » still lit, and the kick is heard with the bass", false, sink.heardPad(0))
        assertTrue(sink.heardTrack(bassCh))
    }

    /** « Tout désactiver » on the banner: as long as « Écouter seule » is lit, the bass stays alone. */
    @Test
    fun theBannerLeavesTheTrackListenedAloneAlone() {
        val vm = listenedAlone()
        vm.clearSolos()
        stillAlone(vm)
    }

    /** Control: the same solo taken off with the track's own headphones. */
    @Test
    fun control_theTracksOwnButtonLeavesItAlone() {
        val vm = listenedAlone()
        vm.toggleSolo(bassCh)
        stillAlone(vm)
        assertNotNull(vm.alone.value)
    }
}
