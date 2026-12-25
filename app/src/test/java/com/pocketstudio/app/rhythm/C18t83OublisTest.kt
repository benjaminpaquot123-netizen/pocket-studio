package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18-rythme-311: « Suivre », off for a new empty part, comes back however the music stops. */
@RunWith(RobolectricTestRunner::class)
class C18t83OublisTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 1L
        @Volatile var swaps = 0
        /** The velocity last sent for each (pad, step). */
        val hits = java.util.concurrent.ConcurrentHashMap<Pair<Int, Int>, Float>()
        override fun sceneSwaps(): Int = swaps
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            // CMD_SET_DRUM_HIT (10): velocity in value, pad in a, step in b's low 16 bits.
            if (target == 0L && type == 10) hits[a to (b and 0xFFFF)] = value
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult = ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private val sink = Sink()
    private var opened: RhythmViewModel? = null

    @After
    fun tearDown() {
        opened?.let { if (it.transport.value.playing) it.togglePlay() }
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long) = repeat((ms / 50).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        Thread.sleep(5)
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "c18o-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        opened = vm
        val until = System.currentTimeMillis() + 40_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            idle(50)
        }
        idle(300)
        return vm
    }

    private fun song(): Project {
        val p = Project().let { it.copy(drums = it.drums.toggle(0, 0)) }.copySceneTo(1)
        return p.copy(song = listOf(SongPart(0, bars = 1), SongPart(1, bars = 1)))
    }

    /** The song plays, a new empty part is added: « Suivre » goes off for it. */
    private fun newPartWhilePlaying(): RhythmViewModel {
        val vm = open(song())
        assertTrue("« Suivre » is on at first", vm.followSong.value)
        vm.toggleWholeSong()
        assertTrue(vm.transport.value.playing)
        vm.newSongPart(copy = false)
        assertFalse("« Suivre » is off while the new part is filled", vm.followSong.value)
        return vm
    }

    @Test
    fun followIsBackAfterTheTimelineStop() {
        val vm = newPartWhilePlaying()
        vm.toggleSong()
        assertFalse(vm.transport.value.playing)
        assertTrue("the screens no longer follow the song", vm.followSong.value)
    }

    @Test
    fun followIsBackOnceTheSongHasEnded() {
        val vm = newPartWhilePlaying()
        var turns = 0
        while (vm.transport.value.playing && turns++ < 40) { sink.swaps++; idle(300) }
        assertFalse("the song never ended", vm.transport.value.playing)
        assertTrue("the screens no longer follow the song", vm.followSong.value)
    }

    @Test
    fun control_followIsBackAfterTheGeneralStop() {
        val vm = newPartWhilePlaying()
        vm.togglePlay()
        assertFalse(vm.transport.value.playing)
        assertTrue(vm.followSong.value)
    }

    /** The music goes on, one sound alone: the part being filled is still not left. */
    @Test
    fun followStaysOffWhenTheMusicOnlyStartsAgain() {
        val vm = newPartWhilePlaying()
        vm.toggleAlone(AloneTarget.ofKey("pad:0"))
        assertFalse("« Suivre » came back during « Écouter seul »", vm.followSong.value)
        vm.stopAlone()
        assertTrue("the music goes on", vm.transport.value.playing)
        assertFalse("« Suivre » came back after « Écouter seul »", vm.followSong.value)
        vm.midiStart(fromTop = true)
        assertFalse("« Suivre » came back at the other machine's Start", vm.followSong.value)
        vm.togglePlay()
        assertTrue("■ brings it back", vm.followSong.value)
    }
}
