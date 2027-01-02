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
 * Lot UI-RESTES, CS-9 (tour 12, compo simple §9): « ▶ cette partie » on a Couplet of 16 bars made from a scene of
 * 8 bars looped only the scene (8 bars), never the part as the song plays it. Proved without the bench: the
 * view model alone says what starts.
 */
@RunWith(RobolectricTestRunner::class)
class PartPlayWholeRowTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** An engine that takes every command and plays nothing: the view model's own choices are what is read. */
    private class Silent : CommandSink {
        private var next = 1L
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

    @After
    fun noEngine() {
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    private fun withSong(rowBarsTimesScene: Int): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Silent()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        val p = vm.project.value
        val sceneBars = (p.sceneSteps(0) / p.stepsPerBar).coerceAtLeast(1)
        vm.session.edit { it.copy(song = listOf(SongPart(0, bars = sceneBars * rowBarsTimesScene))) }
        vm.playStartsForTest = mutableListOf()
        return vm
    }

    @Test
    fun aPartLongerThanItsSceneLoopsItsWholeLength() {
        val vm = withSong(2)
        vm.togglePart()
        assertTrue(vm.transport.value.playing)
        assertTrue("⟳ Partie on", vm.loopPart.value)
        assertEquals("the song row plays (its 16 bars), not the scene alone", 0, vm.sessionUi.value.songIndex)
        assertEquals(listOf("part 0 row 0"), vm.playStartsForTest)
        // « ⟳ Partie » off: the song goes on from that row (it follows the row's end), never back to the scene alone.
        vm.setLoopPart(false)
        assertTrue(vm.transport.value.playing)
        assertEquals(0, vm.sessionUi.value.songIndex)
        // On again while that row plays: the row loops whole, still the song's (not the scene's 8 bars).
        vm.setLoopPart(true)
        assertEquals(0, vm.sessionUi.value.songIndex)
        // A second touch stops it, as before.
        vm.togglePart()
        assertFalse(vm.transport.value.playing)
    }

    @Test
    fun aPartAsLongAsItsSceneStillPlaysTheSceneAlone() {
        val vm = withSong(1)
        vm.togglePart()
        assertTrue(vm.transport.value.playing)
        assertEquals(listOf("part 0"), vm.playStartsForTest)
        assertEquals(-1, vm.sessionUi.value.songIndex)
    }

    @Test
    fun theGeneralPlayWithPartLoopOnStillLoopsTheSceneAlone() {
        // The Remix's ▶ (and every tab's ▶) with « ⟳ Partie » on: the scene loops on its own, never the song row
        // (CS-9 is « ▶ cette partie »'s alone; HumanRemixJourneyTest hears « la musique du projet joue en boucle »).
        val vm = withSong(2)
        vm.setLoopPart(true)
        vm.togglePlay()
        assertTrue(vm.transport.value.playing)
        assertEquals(listOf("part 0"), vm.playStartsForTest)
        assertEquals(-1, vm.sessionUi.value.songIndex)
    }
}
