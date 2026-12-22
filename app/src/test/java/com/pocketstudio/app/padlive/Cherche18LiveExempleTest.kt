package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadChallenge
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone live: red proof on « Écouter » of a challenge, with a pad's sound that is not at 48 kHz. */
@RunWith(RobolectricTestRunner::class)
class Cherche18LiveExempleTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The example's player: it keeps what it was given. */
    private class Ears : GuideListenPlayer {
        @Volatile var pcm: Pcm? = null
        private var ended: (() -> Unit)? = null
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean { this.pcm = pcm; this.ended = ended; return true }
        override fun stop() { ended = null }
        override fun heard(): Long = 0
        fun end() { ended?.invoke(); ended = null }
    }

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    /** The loudest of the 50 ms after the first hit of level 1's example, its only pad's sound at [rate]. */
    private fun firstHitHeard(rate: Int): Float {
        val vm = RhythmViewModel(app)
        val file = vm.padSamples.fileOf("mine.wav")
        file.parentFile!!.mkdirs()
        FloatWav.write(file, Pcm(FloatArray(rate / 4) { if (it / 50 % 2 == 0) 0.5f else -0.5f }, 1, rate))
        vm.livePadsSoundingForTest = emptySet()
        vm.session.edit { p ->
            p.copy(tempoBpm = 120.0, padLive = PadLiveSet(home = true), live = PadLive.newProject().live.withAt(8, LiveClip("mine.wav", "Clap", 1, oneShot = true)))
        }
        val ears = Ears()
        val ctl = vm.padLive.challenge
        ctl.player = ears
        ctl.open(1)
        val c = (ctl.ui.value as ChallengeUi.Ready).c
        ctl.listen()
        val until = System.currentTimeMillis() + 5_000
        while (ears.pcm == null && ctl.ui.value !is ChallengeUi.YourTurn && System.currentTimeMillis() < until) {
            Thread.sleep(5)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(5))
        }
        val pcm = ears.pcm
        ears.end()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        pcm ?: return 0f
        val at = PadChallenge.frameOf(c, 0, pcm.sampleRate)
        return (at * 2 until minOf(pcm.data.size, (at + pcm.sampleRate / 20) * 2)).maxOf { kotlin.math.abs(pcm.data[it]) }
    }

    /** Witness: a sound at 48 kHz is in the example. */
    @Test
    fun aSoundAt48kIsHeardInTheExample() = assertTrue(firstHitHeard(48_000) > 0.1f)

    /** A sound of the phone at 44.1 kHz (an ordinary song file) is in the example too. */
    @Test
    fun aSoundAt44kIsHeardInTheExample() = assertTrue("the pad is silent in the example", firstHitHeard(44_100) > 0.1f)
}
