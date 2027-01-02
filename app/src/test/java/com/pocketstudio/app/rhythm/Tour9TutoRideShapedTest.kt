package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.PackSound
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.tuto.TutoKit
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * Tour 9, lot CYMBALE-RIDE, D2: « Quand le pack du style n'a pas de ride, le pad Cymbale du tuto sonne comme la ride
 * façonnée de l'assistant (StarterWizard.kitShaped Role.Ride), pas comme un charleston ouvert. »
 * The pad kept the built-in kit's cymbal, long and loud, heard as a second open hat.
 */
@RunWith(RobolectricTestRunner::class)
class Tour9TutoRideShapedTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4_800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private fun tone() = Pcm(FloatArray(4800) { 0.4f * kotlin.math.sin(it * 0.07f) * (1f - it / 4800f) }, 1, 48_000)

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    /** The style's kit loaded from packs with [kinds] only; the Cymbal pad's sample after it. */
    private fun cymbalAfterKit(
        style: String,
        decode: (File) -> Pcm = { tone() },
        render: () -> Pcm = { tone() },
        kinds: (String) -> Boolean,
    ): PadSample? {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Sink()
        val target = TutoTarget.of(style)!!
        val vm = RhythmViewModel(app)
        vm.tutoKitDecodeForTest = decode
        vm.tutoRideRenderForTest = render
        vm.session.edit { target.blank() }
        val s = target.style
        val all = s.lines.map { it.role.packKind }.distinct().filter(kinds)
        val ids = (s.lines.filter { it.voice == null }.mapNotNull { s.kit[it.role] } + s.id).distinct()
        val installed = ids.map { id -> PackManifest(id, s.name, sounds = all.map { k -> PackSound("$k.flac", k, "$k $id") }) }
        val sounds = TutoKit.sounds(target, installed).mapValues { (_, v) -> Triple(v.first, s.name, v.second) }
        var ok: Boolean? = null
        vm.loadTutoKit(sounds) { ok = it }
        val until = System.currentTimeMillis() + 20_000
        while (ok == null) {
            assertTrue("the kit never came", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
        assertEquals(true, ok)
        return vm.project.value.drums.lanes[StarterWizard.Role.Ride.lane].sample
    }

    @Test
    fun withoutAPackRideTheCymbalPadIsTheAssistantsShapedRide() {
        for (style in listOf("acid_techno", "hard_techno", "trance")) {
            val pad = cymbalAfterKit(style) { it != "ride" }
            assertNotNull("$style: the Cymbal pad keeps the kit's long cymbal", pad)
            val shaped = StarterWizard.kitShaped(StarterWizard.Role.Ride, PadSample("", ""))
            assertEquals("$style pitch", shaped.pitch, pad!!.pitch, 0f)
            assertEquals("$style decay", shaped.decay, pad.decay, 0f)
            assertEquals("$style sustain", shaped.sustain, pad.sustain, 0f)
            assertEquals("$style gain", shaped.gain, pad.gain, 0f)
        }
    }

    @Test
    fun anUnreadablePackRideStillGivesTheShapedRide() {
        val pad = cymbalAfterKit("trance", decode = { f -> if (f.name == "ride.flac") error("bad file") else tone() }) { true }
        assertNotNull("the unreadable pack ride left the kit's long cymbal", pad)
        assertEquals(StarterWizard.kitShaped(StarterWizard.Role.Ride, PadSample("", "")).pitch, pad!!.pitch, 0f)
    }

    @Test
    fun aFailedRideRenderStillLoadsTheKit() {
        // The helper asserts the kit's end came back true: a throwing ride render must not stall the tutorial's card.
        cymbalAfterKit("acid_techno", render = { error("no engine") }) { it != "ride" }
    }

    @Test
    fun aPackRideStaysAsItIs() {
        val pad = cymbalAfterKit("acid_techno") { true }
        assertNotNull(pad)
        assertEquals(PadSample("", "").pitch, pad!!.pitch, 0f)
    }

    @Test
    fun aStyleWithoutARideLineKeepsItsPad() {
        // A style whose course has no ride line: its Cymbal pad (a crash, when it has one) is not made a short ride.
        val style = StarterWizard.STYLES.map { it.id }.first { id -> TutoTarget.of(id)!!.style.lines.none { it.role == StarterWizard.Role.Ride } }
        assertNull(style, cymbalAfterKit(style) { it != "ride" })
    }
}
