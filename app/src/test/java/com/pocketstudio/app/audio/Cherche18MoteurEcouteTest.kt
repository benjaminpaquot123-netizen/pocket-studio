package com.pocketstudio.app.audio

import android.app.Application
import android.content.Intent
import android.media.AudioManager
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.app.library.SoundLibraryViewModel
import com.pocketstudio.app.library.SoundRef
import com.pocketstudio.app.padlive.ChallengeUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File

/** Defect search 18, zone « moteur »: sounds played beside the engine. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18MoteurEcouteTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun waitFor(done: () -> Boolean) {
        val until = System.currentTimeMillis() + 10_000
        while (!done() && System.currentTimeMillis() < until) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(2)
        }
    }

    @Test
    fun aLibraryPreviewStopsWhenTheHeadphonesAreUnplugged() {
        val library = SoundLibraryViewModel(app)
        library.demoSync = {}
        library.playForTest = { _, _ -> true }
        library.kitCache[0] = Pcm(FloatArray(2 * 48_000 * 4) { 0.3f }, 2, 48_000)
        library.preview(SoundRef.Kit(0))
        waitFor { library.playing.value != null }
        assertEquals("control: the preview plays", SoundRef.Kit(0), library.playing.value)
        app.sendBroadcast(Intent(AudioManager.ACTION_AUDIO_BECOMING_NOISY))
        repeat(20) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(2) }
        assertNull("nothing goes on on the phone's speaker", library.playing.value)
    }

    /** « Défi », « Écouter »: what the player gets for « coup » pads whose files are at [rate]. */
    private fun example(rate: Int): Pcm? {
        val vm = RhythmViewModel(app)
        vm.livePadsSoundingForTest = emptySet()
        vm.padLive.toggleForTest = {}
        vm.padSamples.fileOf("h.wav").parentFile?.mkdirs()
        FloatWav.write(vm.padSamples.fileOf("h.wav"), Pcm(FloatArray(rate / 4) { 0.5f }, 1, rate))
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
        return played
    }

    @Test
    fun theChallengesExampleIsHeardWithSoundsAt44100() {
        assertTrue("control: heard at 48 kHz", example(48_000)?.data?.any { it > 0.1f } == true)
        assertTrue("heard at 44.1 kHz too", example(44_100)?.data?.any { it > 0.1f } == true)
    }
}
