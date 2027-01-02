package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.sceneSteps
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Lot C03, SEA-26: « ⟳ Partie » went on by itself (a part picked while the song played) and stayed on, in the project
 * too: ▶ afterwards played the intro in a loop instead of the song. Acceptance: when I take the loop off or touch ▶ to
 * hear my song, I hear the whole song, not the intro in a loop.
 */
@RunWith(RobolectricTestRunner::class)
class SelfLoopEndsAtStopTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Silent : CommandSink {
        private var next = 1L
        override fun sceneSwaps(): Int = 0
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private var vmUnderTest: RhythmViewModel? = null

    @After
    fun noEngine() {
        vmUnderTest?.let { if (it.transport.value.playing) it.togglePlay() }
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    /** A song of two parts (Intro on scene 0, Refrain on scene 1), playing from its start. */
    private fun songPlaying(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Silent()
        val vm = RhythmViewModel(app)
        vmUnderTest = vm
        vm.toggleHit(0, 0)
        val p = vm.project.value
        val bars = (p.sceneSteps(0) / p.stepsPerBar).coerceAtLeast(1)
        vm.session.edit { it.copy(song = listOf(SongPart(0, bars = bars), SongPart(1, bars = bars))) }
        vm.toggleWholeSong()
        assertTrue(vm.transport.value.playing)
        assertTrue("the song plays", vm.sessionUi.value.songIndex >= 0)
        return vm
    }

    @Test
    fun playAfterALoopThatWentOnByItselfPlaysTheSong() {
        val vm = songPlaying()
        // A hit written in the part shown while the song plays: « ⟳ Partie » goes on by itself.
        vm.toggleHit(1, 2)
        assertTrue(vm.loopPart.value)
        assertTrue(vm.loopArmedBySelf.value)
        vm.togglePlay()
        assertFalse(vm.transport.value.playing)
        vm.playStartsForTest = mutableListOf()
        vm.togglePlay()
        assertTrue(vm.transport.value.playing)
        assertFalse("the loop that went on by itself ended with the music", vm.loopPart.value)
        assertFalse("nor is it kept in the project", vm.project.value.loopPart)
        assertTrue("▶ plays the song, not a part in a loop: ${vm.playStartsForTest}", vm.playStartsForTest!!.single().startsWith("song"))
        assertTrue(vm.sessionUi.value.songIndex >= 0)
    }

    @Test
    fun theLoopTakenOffWhileAPartLoopsPlaysTheSong() {
        val vm = songPlaying()
        vm.toggleHit(1, 2)
        assertTrue(vm.loopPart.value)
        assertTrue("the part loops on its own", vm.sessionUi.value.songIndex < 0)
        vm.playStartsForTest = mutableListOf()
        vm.setLoopPart(false)
        assertTrue(vm.transport.value.playing)
        assertFalse(vm.loopPart.value)
        assertTrue("the song plays again: ${vm.sessionUi.value}", vm.sessionUi.value.songIndex >= 0 || vm.sessionUi.value.queued >= 0)
    }

    @Test
    fun aLoopChosenByHandStaysAfterStop() {
        val vm = songPlaying()
        vm.setLoopPart(true)
        vm.togglePlay()
        vm.togglePlay()
        assertTrue("« ⟳ Partie » set by hand is a choice: kept", vm.loopPart.value)
    }
}
