package com.pocketstudio.app.restes

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.StarterWizard
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.math.sin

/**
 * Lot RESTES-C, défaut 4 (REVIEW.md phase 31, `fillLivePads` and its missing test): « Annuler après le remplissage
 * des pads remet les pads d'avant, sans perte. » The pads of a song the assistant made are filled while the user
 * edits; an « Annuler » of that edit, once the pads are in, keeps them (no new render asked at the next opening).
 */
@RunWith(RobolectricTestRunner::class)
class RestesCFillLivePadsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()

    @After fun tearDown() {
        try { screens.closeAll() } finally { NativeEngine.sink = null }
        com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    /** The engine's stand-in: each pad's render is a quiet tone, the first one held until [release]. */
    private class ToneSink : CommandSink {
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 0L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray {
            entered.countDown()
            release.await(30, TimeUnit.SECONDS)
            return FloatArray(((frames + tailFrames) * 2).toInt()) { 0.3f * sin(it * 0.05f) }
        }
        override fun exportDestroy(target: Long) = Unit
    }

    private fun idle() {
        shadowOf(android.os.Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        Thread.sleep(5)
    }

    @Test
    fun anUndoAfterThePadsAreFilledKeepsThem() {
        File(app.filesDir, "projects").deleteRecursively()
        val style = StarterWizard.style("techno")!!
        val parts = StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }
        val song = StarterWizard.build(style, style.lines.associate { it.role to null }, style.melody.mood, parts).copy(livePadsPending = true)
        ProjectStore(File(app.filesDir, "projects")).save("restes-c", song)
        com.pocketstudio.app.projects.CurrentProject.set(app, "restes-c")
        val sink = ToneSink()
        NativeEngine.sink = sink
        val vm = screens.open { RhythmViewModel(app) }
        assertEquals(0, vm.project.value.live.used)
        vm.engineStarted()
        val until = System.currentTimeMillis() + 60_000
        while (sink.entered.count > 0L) { assertTrue("no pad render started", System.currentTimeMillis() < until); idle() }
        // The user edits while the pads are being rendered.
        val before = vm.project.value.scenes[vm.project.value.scene]!!.drums
        vm.toggleHit(0, 0)
        assertTrue(vm.project.value.scenes[vm.project.value.scene]!!.drums != before)
        sink.release.countDown()
        while (vm.project.value.livePadsPending) { assertTrue("the pads were never prepared", System.currentTimeMillis() < until); idle() }
        val pads = vm.project.value.live.used
        assertTrue("fillLivePads made no pad", pads > 0)

        vm.undo()
        idle()
        val p = vm.project.value
        assertEquals("the user's edit is undone", before, p.scenes[p.scene]!!.drums)
        assertEquals("the pads the song filled are kept", pads, p.live.used)
        assertFalse("the pads would be rendered again at the next opening", p.livePadsPending)
    }
}
