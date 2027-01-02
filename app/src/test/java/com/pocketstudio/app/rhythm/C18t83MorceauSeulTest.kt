package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18-rythme-371: the song that played goes on once « Écouter seul » is turned off. */
@RunWith(RobolectricTestRunner::class)
class C18t83MorceauSeulTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private val sink = AloneEngineSink()

    @After
    fun tearDown() {
        opened?.let { if (it.transport.value.playing) it.togglePlay() }
        NativeEngine.sink = null
        com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private var opened: RhythmViewModel? = null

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
        val id = "c18-morceau-seul-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.tracks.size == p.tracks.size && vm.project.value.song.size == p.song.size }
        opened = vm
        vm.engineStarted()
        idle()
        return vm
    }

    /** Two parts, a kick in each, a clap in the second; the whole song plays. */
    private fun songPlaying(): RhythmViewModel {
        val a = Scene("A", drums = DrumPattern().toggle(0, 0))
        val b = Scene("B", drums = DrumPattern().toggle(0, 0).toggle(3, 4))
        val vm = open(Project(drums = a.drums, scenes = listOf(a, b), scene = 0, song = listOf(SongPart(0), SongPart(1))).sanitized())
        vm.toggleWholeSong()
        idle()
        assertTrue("the song plays", vm.transport.value.playing)
        assertEquals(0, vm.sessionUi.value.songIndex)
        return vm
    }

    private fun afterListeningTo(key: String): RhythmViewModel {
        val vm = songPlaying()
        vm.toggleAlone(AloneTarget.ofKey(key))
        idle()
        assertTrue("one sound alone", vm.alone.value != null)
        vm.stopAlone()
        idle()
        assertNull(vm.alone.value)
        assertTrue("the music goes on", vm.transport.value.playing)
        return vm
    }

    @Test
    fun theSongGoesOnAfterASoundWasHeardAlone() {
        val vm = afterListeningTo("pad:0")
        assertTrue("the song goes on, not one part for ever: ${vm.sessionUi.value}", vm.sessionUi.value.songIndex >= 0)
    }

    @Test
    fun theSongGoesOnAfterASoundOfAnotherPartWasHeardAlone() {
        val vm = afterListeningTo("pad:3")
        assertTrue("the song goes on, not one part for ever: ${vm.sessionUi.value}", vm.sessionUi.value.songIndex >= 0)
    }

    /** Control: without « Écouter seul », the song is still the song. */
    @Test
    fun control_theSongGoesOnByItself() {
        val vm = songPlaying()
        idle(300)
        assertTrue(vm.sessionUi.value.songIndex >= 0)
    }

    /** Control: a take of notes started meanwhile is never cut by the song coming back; the music goes on. */
    @Test
    fun control_aTakeStartedMeanwhileGoesOn() {
        val vm = songPlaying()
        vm.toggleAlone(AloneTarget.ofKey("pad:0"))
        idle()
        vm.toggleRecord()
        vm.stopAlone()
        idle()
        assertTrue("the take goes on", vm.recording.value)
        assertTrue("the music goes on", vm.transport.value.playing)
        vm.toggleRecord()
    }

    /** Control: a part touched meanwhile is the one that plays, not the one the sound alone interrupted. */
    @Test
    fun control_aPartTouchedMeanwhileStaysTheOneThatPlays() {
        val vm = songPlaying()
        vm.toggleAlone(AloneTarget.ofKey("pad:0"))
        idle()
        vm.playSongPart(1)
        vm.stopAlone()
        assertEquals("the part touched is still the one to come", 1, vm.sessionUi.value.queued)
    }

    /** A part picked meanwhile (not a song part): it is the one that plays, the song does not take over. */
    @Test
    fun aPartPickedMeanwhileIsNotLeftForTheSong() {
        val vm = songPlaying()
        vm.toggleAlone(AloneTarget.ofKey("pad:0"))
        idle()
        vm.selectScene(1)
        assertEquals("part B waits", 1, vm.sessionUi.value.pending)
        vm.stopAlone()
        idle()
        assertEquals("the song took over the part picked", -1, vm.sessionUi.value.songIndex)
        assertEquals("part B still comes", 1, vm.sessionUi.value.pending)
    }
}
