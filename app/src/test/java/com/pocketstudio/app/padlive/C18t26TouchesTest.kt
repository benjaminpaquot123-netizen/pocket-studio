package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import com.pocketstudio.model.PadMode
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** Lot C18T-26: a pad's mode changed (its length in a three-beat song, a pad made « Tenir » while it plays). */
@RunWith(RobolectricTestRunner::class)
class C18t26TouchesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val hit = PadLive.pad(0, 0)
    private val loop = PadLive.pad(0, 4)

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    private fun live(beatsPerBar: Int = 4) = RhythmViewModel(app).also { vm ->
        vm.livePadsSoundingForTest = emptySet()
        vm.session.edit { p ->
            val pads = PadLive.newProject().live.withAt(hit, LiveClip("a.wav", "Coup", 1, oneShot = true)).withAt(loop, LiveClip("b.wav", "Boucle", 4))
            p.copy(beatsPerBar = beatsPerBar, live = pads, padLive = PadLiveSet(home = true, page = 0))
        }
        shadowOf(Looper.getMainLooper()).idle()
    }

    /** In 3/4, a hit made a loop repeats over a bar: three beats. */
    @Test
    fun aHitMadeALoopLastsABarInThreeFour() {
        val vm = live(beatsPerBar = 3)
        vm.padLive.setMode(hit, PadMode.LOOP)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(3, vm.project.value.live.at(hit)?.beats)
    }

    /** A loop playing, made « Tenir »: no finger holds it, it stops. */
    @Test
    fun aPlayingLoopMadeHeldStops() {
        val vm = live()
        vm.livePadsSoundingForTest = setOf(loop)
        val sent = mutableListOf<Int>()
        vm.padLive.toggleForTest = { sent += it }
        vm.padLive.setMode(loop, PadMode.HOLD)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals("the loop is stopped", listOf(loop), sent)
    }

    /** Two loops « un seul à la fois » in a row: the engine is never asked to launch the second one (it launches every pad it is given). */
    @Test
    fun theEngineLaunchesOnePadOfAGroup() {
        val vm = live()
        val engine = Engine()
        NativeEngine.sink = engine
        try {
            vm.session.edit { p ->
                val l = LiveClip("b.wav", "Boucle", 4)
                p.copy(live = p.live.withAt(4, l.copy(group = 1)).withAt(5, l.copy(group = 1)).withAt(6, l))
            }
            shadowOf(Looper.getMainLooper()).idle()
            vm.padLive.launchRow(0, 1)
            shadowOf(Looper.getMainLooper()).idle()
        } finally {
            NativeEngine.sink = null
        }
        val pads = engine.rows.flatMap { (first, count) -> first until first + count }
        assertTrue("pads launched: $pads", 4 in pads && 6 in pads && 5 !in pads)
    }

    private class Engine : CommandSink {
        val rows = mutableListOf<Pair<Int, Int>>()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (type == LAUNCH_CLIP_ROW) rows += a to b
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = 1L
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = 2L
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private companion object {
        /** NativeEngine's CMD_LAUNCH_CLIP_ROW. */
        const val LAUNCH_CLIP_ROW = 150
    }
}
