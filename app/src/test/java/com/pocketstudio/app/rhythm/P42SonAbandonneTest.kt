package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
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
import java.util.concurrent.CountDownLatch
import kotlin.math.PI
import kotlin.math.sin

/** S-72-2: a sound made and given up leaves memory at the next clean-up, not ten minutes later; one still awaited never leaves. */
@RunWith(RobolectricTestRunner::class)
class P42SonAbandonneTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** An engine that makes no sound. */
    private class Sink : CommandSink {
        private var next = 100L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        override fun stemPosition(): Long = -1L
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: () -> String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what(), System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(p: Project, sink: CommandSink = Sink()): RhythmViewModel {
        val id = "c18t72k-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil({ "the project never opened" }) { vm.project.value.name == id }
        return vm
    }

    private fun tone(hz: Double, frames: Int = 4800) = Pcm(FloatArray(frames) { (0.4 * sin(2 * PI * hz * it / 48_000)).toFloat() }, 1, 48_000)

    /** A sound made, as a placement does it, then nobody left to place it: only its file's name, copied, stays here. */
    private fun PadSamples.givenUp(): String {
        val (s, prepared) = add(tone(220.0), "x")
        register(prepared)
        return s.file.toCharArray().concatToString()
    }

    /** What the phone does by itself all the time: what nobody holds any more is collected. */
    private fun collect() {
        val gone = java.lang.ref.WeakReference(Any())
        repeat(100) {
            System.gc()
            if (gone.get() == null) return
            Thread.sleep(10)
        }
    }

    private fun pads(now: () -> Long = { 0L }): PadSamples {
        NativeEngine.sink = Sink()
        return PadSamples(File(app.cacheDir, "p42-${System.nanoTime()}/samples"), now)
    }

    @Test
    fun aSoundGivenUpIsFreedAtTheNextCleanUp() {
        val pads = pads()
        val file = pads.givenUp()
        assertTrue("never made", pads.native(file) != null)
        collect()
        pads.prune(emptySet())
        assertTrue("still in memory", pads.native(file) == null && file !in pads.info.value)
    }

    /** « Kit too big »: its first sounds came, the rest never did; the kit put instead frees them, the kit before stays for Annuler. */
    @Test
    fun aKitGivenUpLeavesMemoryWhenAnotherKitIsPut() {
        val vm = open(Project())
        val (before, first) = vm.padSamples.add(tone(100.0), "Avant")
        vm.padSamples.register(first)
        vm.putKit(listOf(0 to before), "Avant")
        val lost = List(3) { vm.padSamples.givenUp() }
        collect()
        val (kick, prepared) = vm.padSamples.add(tone(120.0), "Kick")
        vm.padSamples.register(prepared)
        vm.putKit(listOf(0 to kick), "Petit")
        assertEquals("sounds given up still in memory", emptyList<String>(), lost.filter { it in vm.sampleInfo.value })
        assertTrue("the kit's own sound", kick.file in vm.sampleInfo.value)
        assertTrue("Annuler would have to read the kit before again", before.file in vm.sampleInfo.value)
    }

    /** A placement still under way holds its sound: neither the clean-ups nor the collections take it. */
    @Test
    fun control_aSoundStillAwaitedIsNeverFreed() {
        val pads = pads()
        val (s, prepared) = pads.add(tone(220.0), "x")
        pads.register(prepared)
        val placed = s.copy(choke = 1)
        repeat(3) {
            collect()
            pads.prune(emptySet())
        }
        assertTrue("thrown away while awaited", pads.native(placed.file) != null)
    }

    /** A kit slow to come: each new sound shows it is still under way, so its first ones wait on. */
    @Test
    fun aSlowKitKeepsItsFirstSounds() {
        var now = 0L
        val pads = pads { now }
        val kit = List(4) {
            val (s, prepared) = pads.add(tone(100.0 + it), "x")
            pads.register(prepared)
            now += PadSamples.WAITING_MS - 1
            s
        }
        pads.prune(emptySet())
        assertEquals("sounds of the kit lost on the way", emptyList<PadSample>(), kit.filter { pads.native(it.file) == null })
    }
}
