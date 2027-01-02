package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import com.pocketstudio.app.session.livePadColor
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals

/**
 * Lot P-55, the pads of Pad Live.
 * N-20-3: « Je change un réglage d'un son de la page pendant qu'un pack se prépare : ce réglage n'est pas perdu sans un mot. »
 * N-21-1: « Je pose un son de pack sur un pad déjà occupé : le pad joue le nouveau son avec ses réglages à lui. »
 * N-padlive-1: « Je renomme un pad live : sa couleur et son icône ne changent pas. »
 */
@RunWith(RobolectricTestRunner::class)
class P55PackTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private fun tone() = Pcm(FloatArray(48_000) { 0.2f * kotlin.math.sin(it * 0.01f) }, 2, 48_000)

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Sink()
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private val first = PadLive.pad(0, 0)

    private fun open(clip: LiveClip, gate: CompletableDeferred<Unit>? = null): RhythmViewModel {
        val vm = RhythmViewModel(app)
        vm.livePadsSoundingForTest = emptySet()
        vm.padLive.toggleForTest = {}
        vm.padLive.makerForTest = PackMaker { _, _, _ -> gate?.await(); listOf(PackSound(0, tone(), "Clap") { file -> LiveClip(file, "Clap", 1, oneShot = true) }) }
        vm.session.edit { p -> p.copy(tempoBpm = 100.0, padLive = PadLiveSet(home = true), live = PadLive.newProject().live.withAt(first, clip)) }
        return vm
    }

    @Test
    fun aSettingChangedWhileAPackIsMadeIsKept() {
        val gate = CompletableDeferred<Unit>()
        val vm = open(LiveClip("k.wav", "Kick", 4), gate)
        vm.padLive.loadPack(PadLive.PACKS.first().id) { emptyMap() }
        waitFor("the pack being made") { vm.padLive.busy.value != null }
        vm.editLive(first) { it.copy(gain = 0.5f) }
        gate.complete(Unit)
        waitFor("the pack on the page") { vm.padLive.busy.value == null }
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals("the pad set meanwhile", "k.wav" to 0.5f, vm.project.value.live.at(first).let { it?.file to it?.gain })
    }

    /** Nothing touched meanwhile: the pack's sound takes the pad, with its own settings. */
    @Test
    fun aPackSoundOnABusyPadPlaysWithItsOwnSettings() {
        val vm = open(LiveClip("k.wav", "Kick", 4, gain = 0.3f, pitch = 5, reverse = true, color = 2))
        vm.padLive.loadPack(PadLive.PACKS.first().id) { emptyMap() }
        waitFor("the pack on the page") { vm.padLive.busy.value == null && vm.project.value.live.at(first)?.name == "Clap" }
        val now = vm.project.value.live.at(first)!!
        assertEquals(LiveClip(now.file, "Clap", 1, oneShot = true), now)
    }

    @Test
    fun aRenamedPadKeepsItsColour() {
        val vm = open(LiveClip("k.wav", "Kick", 4))
        val before = livePadColor(vm.project.value.live.at(first)!!, 5)
        vm.padLive.rename(first, "Mamie")
        assertEquals("Mamie", vm.project.value.live.at(first)!!.name)
        assertEquals("the colour after one name", before, livePadColor(vm.project.value.live.at(first)!!, 5))
        vm.padLive.rename(first, "Basse")
        assertEquals("the colour after another family's name", before, livePadColor(vm.project.value.live.at(first)!!, 5))
    }
}
