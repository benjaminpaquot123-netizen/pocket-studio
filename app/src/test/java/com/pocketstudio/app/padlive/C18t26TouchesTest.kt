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

    /**
     * Two loops « un seul à la fois » in a row: one single order launches the row, so its pads start on the
     * same line; the second loop, silent when it leaves, is switched off right after, its settings given back.
     */
    @Test
    fun theEngineLaunchesOnePadOfAGroup() {
        val vm = live()
        val engine = Engine()
        NativeEngine.sink = engine
        try {
            vm.session.edit { p ->
                val l = LiveClip("b.wav", "Boucle", 4, gain = 0.8f, attack = 0.1f, release = 0.3f)
                p.copy(live = p.live.withAt(4, l.copy(group = 1)).withAt(5, l.copy(group = 1)).withAt(6, l))
            }
            shadowOf(Looper.getMainLooper()).idle()
            engine.sent.clear()
            vm.padLive.launchRow(0, 1)
            shadowOf(Looper.getMainLooper()).idle()
        } finally {
            NativeEngine.sink = null
        }
        val row = engine.sent.indexOfFirst { it.type == LAUNCH_CLIP_ROW }
        assertEquals("one order, the whole row", listOf(4 to 4), engine.sent.filter { it.type == LAUNCH_CLIP_ROW }.map { it.a to it.b })
        assertEquals("the loop left out goes off", listOf(5), engine.sent.drop(row).filter { it.type == TOGGLE_CLIP }.map { it.a })
        fun param(from: List<Sent>, b: Int) = from.lastOrNull { it.type == CLIP_PARAM && it.a == 5 && it.b == b }?.value
        assertEquals("nobody hears it leave: it fades in over the longest time", LiveClip.MAX_ATTACK, param(engine.sent.take(row), ATTACK))
        assertTrue("its volume never moves (the end of its last sound)", engine.sent.filter { it.type == CLIP_PARAM && it.b == GAIN }.all { it.value == 0.8f })
        assertEquals("its attack is back", 0.1f, param(engine.sent, ATTACK))
        assertEquals("its release is back", 0.3f, param(engine.sent, RELEASE))
        assertTrue("the others are left alone", engine.sent.none { it.type == CLIP_PARAM && it.a != 5 })
    }

    /** « Coup », « Tenir », « Boucle », then one beat chosen: « Tenir » tried again gives the beat back, not a bar. */
    @Test
    fun aBeatChosenIsKeptThroughHeld() {
        val vm = live()
        vm.padLive.setMode(hit, PadMode.HOLD)
        vm.padLive.setMode(hit, PadMode.LOOP)
        vm.padLive.setBeats(hit, 1)
        vm.padLive.setMode(hit, PadMode.HOLD)
        vm.padLive.setMode(hit, PadMode.LOOP)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(1, vm.project.value.live.at(hit)?.beats)
    }

    /** « Coup », « Tenir », « Boucle », « Annuler », « Boucle » again: a bar, as the first time. */
    @Test
    fun aHitUndoneBackToHeldStillMakesABar() {
        val vm = live()
        vm.padLive.setMode(hit, PadMode.HOLD)
        vm.padLive.setMode(hit, PadMode.LOOP)
        vm.session.undo()
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals("back to held", true, vm.project.value.live.at(hit)?.hold)
        vm.padLive.setMode(hit, PadMode.LOOP)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(4, vm.project.value.live.at(hit)?.beats)
    }

    /** One beat chosen, « Coup », « Tenir », « Boucle »: the beat, not a bar. */
    @Test
    fun aBeatChosenIsKeptThroughAHit() {
        val vm = live()
        listOf(PadMode.HOLD, PadMode.LOOP).forEach { vm.padLive.setMode(hit, it) }
        vm.padLive.setBeats(hit, 1)
        listOf(PadMode.SHOT, PadMode.HOLD, PadMode.LOOP).forEach { vm.padLive.setMode(hit, it) }
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(1, vm.project.value.live.at(hit)?.beats)
    }

    /** « Tenir » then a bar then one beat chosen: « Boucle » keeps the beat. */
    @Test
    fun aBeatChosenWhileHeldIsKept() {
        val vm = live()
        vm.padLive.setMode(hit, PadMode.HOLD)
        vm.padLive.setBeats(hit, 4)
        vm.padLive.setBeats(hit, 1)
        vm.padLive.setMode(hit, PadMode.LOOP)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(1, vm.project.value.live.at(hit)?.beats)
    }

    /** « Tenir », « Boucle », « Tenir », « Annuler » twice, « Boucle »: a bar, nobody chose the beat. */
    @Test
    fun aHitUndoneTwiceBackToHeldStillMakesABar() {
        val vm = live()
        listOf(PadMode.HOLD, PadMode.LOOP, PadMode.HOLD).forEach { vm.padLive.setMode(hit, it) }
        repeat(2) { vm.session.undo() }
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals("back to held, one beat", true to 1, vm.project.value.live.at(hit)?.let { it.hold to it.beats })
        vm.padLive.setMode(hit, PadMode.LOOP)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(4, vm.project.value.live.at(hit)?.beats)
    }

    /** A « coup » still ringing: ▶ launches the row its words announce. */
    @Test
    fun playWhileAHitRingsLaunchesTheRow() {
        val vm = live()
        val rows = mutableListOf<Int>()
        vm.padLive.rowForTest = { first, _, _ -> rows += first }
        vm.livePadsSoundingForTest = setOf(hit)
        vm.padLive.play()
        assertEquals(listOf(loop), rows)
    }

    private data class Sent(val type: Int, val value: Float, val a: Int, val b: Int)

    private class Engine : CommandSink {
        val sent = mutableListOf<Sent>()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            sent += Sent(type, value, a, b)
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
        /** NativeEngine's CMD_LAUNCH_CLIP_ROW, CMD_TOGGLE_CLIP and CMD_CLIP_PARAM. */
        const val LAUNCH_CLIP_ROW = 150
        const val TOGGLE_CLIP = 46
        const val CLIP_PARAM = 45

        /** ClipLauncher's parameters. */
        const val GAIN = 2
        const val ATTACK = 5
        const val RELEASE = 6
    }
}
