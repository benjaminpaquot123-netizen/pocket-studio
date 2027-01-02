package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchPristineRule
import com.pocketstudio.model.AudioClip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.lifecycle.viewModelScope
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot P-24, C18-rythme-310: « Un pack illisible : son message d'erreur reste lisible même si j'importe ensuite un son de pad. » */
@RunWith(RobolectricTestRunner::class)
class P24PackIllisibleTest {
    @get:Rule
    val pristine = BenchPristineRule()
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() = P24Voice.close()

    private fun open() = P24Voice.open(AudioClip("a.wav", "Voix", 4.0, loopSteps = 32, bpm = 120.0), P24Voice.sung(4.0, 1.0))

    private fun brokenPack(vm: RhythmViewModel) {
        vm.importZip(Uri.fromFile(File(app.cacheDir, "p24-broken.zip").apply { writeBytes(ByteArray(64) { 7 }) }))
        P24Voice.waitFor({ "the pack never failed: ${vm.sampleTask.value}" }) { vm.sampleTask.value is SampleTask.Failed }
    }

    /** A sound put on pad [pad], until it is there. */
    private fun sound(vm: RhythmViewModel, name: String, pad: Int = vm.transport.value.selectedPad) {
        assertTrue("$name goes on the pad", vm.placeOnPad(Pcm(FloatArray(4800) { 0.2f }, 1, 48_000), name, oneShot = true))
        P24Voice.waitFor({ "$name never came" }) { vm.project.value.drums.lanes[pad].sample?.name == name && vm.sampleTask.value !is SampleTask.Busy }
        P24Voice.pass(300)
    }

    private fun said(vm: RhythmViewModel) = (vm.sampleTask.value as? SampleTask.Failed)?.message.orEmpty()

    @Test
    fun aPackThatCouldNotBeReadIsStillSaidAfterASoundPutOnAPad() {
        val vm = open()
        brokenPack(vm)
        sound(vm, "Tampon")
        assertTrue("nothing says the pack failed any more: « ${said(vm)} »", "zip" in said(vm))
    }

    /** The sound's own failure, tried again and done, is over; so is a refusal about a pad (too long, no live pad left). */
    @Test
    fun aPadsOwnFailureIsOverOnceTheSoundIsThere() {
        val vm = open()
        vm.importSample(Uri.fromFile(File(app.cacheDir, "p24-none.wav").apply { writeBytes(ByteArray(64) { 7 }) }))
        P24Voice.waitFor({ "never failed" }) { vm.sampleTask.value is SampleTask.Failed }
        sound(vm, "Tampon")
        assertEquals(SampleTask.Idle, vm.sampleTask.value)
    }

    /** What waits for the end of the sound's work (« Remix »: the piece is noted on its pad) sees it done, not the pack's failure. */
    @Test
    fun whoWaitsForTheSoundSeesItDone() {
        val vm = open()
        brokenPack(vm)
        assertTrue(vm.placeOnPad(Pcm(FloatArray(4800) { 0.2f }, 1, 48_000), "Caisse", oneShot = true))
        var end: SampleTask? = null
        vm.viewModelScope.launch(Dispatchers.Main) { end = vm.sampleTask.first { it !is SampleTask.Busy } }
        P24Voice.waitFor({ "never ended" }) { end != null }
        assertFalse("the sound is there, it did not fail: $end", end is SampleTask.Failed)
    }
}
