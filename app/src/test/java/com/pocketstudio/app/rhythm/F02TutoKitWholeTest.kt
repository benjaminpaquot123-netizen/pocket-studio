package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.ui.tutoKitNamed
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.PackSound
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.tuto.TutoKit
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * F02, TUTOA-24 (tour 6, seat Bb): « Kit Techno laden » left « Kit: Eigenes », the kick pad « Studio-Kick » and only four
 * pads « Techno · ». After the tutorial's techno kit (the packs as the catalogue has them: techno, TR-909, the techno
 * selection), every pad the kit names has its sound, the kick included, and the kit is said « Techno ».
 */
@RunWith(RobolectricTestRunner::class)
@com.pocketstudio.app.GardeTransverse
class F02TutoKitWholeTest {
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

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    private fun pack(id: String, name: String, vararg kinds: String) =
        PackManifest(id, name, sounds = kinds.map { PackSound("${it}_01.flac", it, "$it 1") })

    @Test
    fun theWholeTechnoKitLandsAndIsSaidTechno() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Sink()
        val target = TutoTarget.of("techno")!!
        val vm = RhythmViewModel(app)
        vm.tutoKitDecodeForTest = { Pcm(FloatArray(4800) { 0.4f * kotlin.math.sin(it * 0.07f) * (1f - it / 4800f) }, 1, 48_000) }
        vm.session.edit { target.blank() }
        val installed = listOf(
            pack("techno", "Techno", "kick", "hat", "open_hat", "perc", "ride", "clap"),
            pack("tr909", "Roland TR-909", "kick", "snare", "clap", "hat", "open_hat"),
            pack("sel_techno", "Sélection techno", "bass", "clap", "snare", "stab"),
        )
        val sounds = tutoKitNamed(target, TutoKit.sounds(target, installed))
        // KICK-3b, K3-3 (Benjamin's choice, CHOIX.md n°1): the techno tuto's kick is the studio kick. Replaces the old
        // « the kick's pad is in the kit » (0 in sounds): the kit brings every other pad, the kick's pad keeps the studio voice.
        assertTrue("the kick's pad keeps the studio kick, out of the kit (${sounds.keys})", 0 !in sounds)
        var ok: Boolean? = null
        vm.loadTutoKit(sounds) { ok = it }
        val until = System.currentTimeMillis() + 20_000
        while (ok == null) {
            assertTrue("the kit never came", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
        assertEquals(true, ok)
        val p = vm.project.value
        val loaded = p.drums.lanes.withIndex().filter { it.value.sample != null }.map { it.index }.toSet()
        assertEquals("every pad the kit names has its sound", sounds.keys, loaded)
        // Replaces the old « the kick's pad leaves the studio kick » (padVoices[0] == null), K3-3.
        assertEquals("the kick's pad keeps the studio kick (${p.drums.lanes[0].sample?.name})", com.pocketstudio.model.PadVoice.KICK_STUDIO, p.padVoices[0]?.kind)
        assertNotEquals("the kit is not « Perso »", tr("Perso"), kitName(p))
        assertEquals(tr("Techno"), kitName(p))
    }
}
