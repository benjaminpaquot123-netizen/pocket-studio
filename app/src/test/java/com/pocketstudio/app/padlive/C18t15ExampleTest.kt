package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** C18-moteur-36: the challenge's example, whatever the rate of the pads' files. */
@RunWith(RobolectricTestRunner::class)
class C18t15ExampleTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun waitFor(done: () -> Boolean) {
        val until = System.currentTimeMillis() + 10_000
        while (!done() && System.currentTimeMillis() < until) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(2)
        }
    }

    /** « Défi », « Écouter »: what the player gets for « coup » pads whose files are at [rate]. */
    private fun example(rate: Int, data: FloatArray = FloatArray(rate / 4) { 0.5f }, channels: Int = 1): Pcm? {
        val vm = RhythmViewModel(app)
        vm.livePadsSoundingForTest = emptySet()
        vm.padLive.toggleForTest = {}
        // A project that opens puts aside, in the background, the sounds nothing uses: over before this one is written.
        val opened = CoroutineScope(Dispatchers.Main).launch { vm.awaitSoundsLoadedForTest() }
        waitFor { opened.isCompleted }
        assertTrue("control: the project is open", opened.isCompleted)
        vm.padSamples.fileOf("h.wav").parentFile?.mkdirs()
        FloatWav.write(vm.padSamples.fileOf("h.wav"), Pcm(data, channels, rate))
        vm.session.edit { p ->
            p.copy(tempoBpm = 100.0, padLive = PadLiveSet(home = true), live = PadLive.newProject().live.withAt(8, LiveClip("h.wav", "Klaxon", 1, oneShot = true)))
        }
        var played: Pcm? = null
        val c = vm.padLive.challenge
        c.player = object : GuideListenPlayer {
            override fun play(pcm: Pcm, ended: () -> Unit): Boolean { played = pcm; return true }
            override fun stop() = Unit
            override fun heard(): Long = 0L
        }
        c.open()
        assertTrue("control: the challenge is ready", c.ui.value is ChallengeUi.Ready)
        c.listen()
        waitFor { played != null || c.ui.value is ChallengeUi.YourTurn }
        // The example's lights would run on after the test (this player never says it is over).
        c.close()
        shadowOf(Looper.getMainLooper()).idle()
        return played
    }

    @Test
    fun theChallengesExampleIsHeardWithSoundsAt44100() {
        assertTrue("control: heard at 48 kHz", example(48_000)?.data?.any { it > 0.1f } == true)
        assertTrue("heard at 44.1 kHz too", example(44_100)?.data?.any { it > 0.1f } == true)
    }

    /** The converted sound lasts as long as the pad's (a quarter of a second), so its pitch is the pad's too. */
    @Test
    fun aConvertedSoundKeepsItsLength() {
        fun heard(rate: Int): Int = example(rate)!!.let { p -> (0 until p.frames).indexOfFirst { p.data[it * 2] < 0.1f } }
        val usual = heard(48_000)
        for (rate in listOf(22_050, 44_100, 96_000)) assertTrue("$rate Hz: ${heard(rate)} for $usual", kotlin.math.abs(heard(rate) - usual) <= 2)
    }

    /** A stereo sound keeps its two sides. */
    @Test
    fun aConvertedStereoSoundKeepsItsSides() {
        val p = example(44_100, FloatArray(44_100 / 2) { if (it % 2 == 0) 0.5f else 0f }, 2)!!
        assertTrue("left heard", (0 until p.frames).any { p.data[it * 2] > 0.1f })
        assertTrue("right silent", (0 until p.frames).all { kotlin.math.abs(p.data[it * 2 + 1]) < 0.001f })
    }
}
