package com.pocketstudio.app.playback

import android.app.Application
import android.media.AudioManager
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/** CHERCHE-18, zone live: red proof on ▶ touched during a phone call. */
@RunWith(RobolectricTestRunner::class)
class Cherche18LiveAppelTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun reset() = PlaybackService.update(PlaybackStatus())

    /** A call in progress: Android refuses the sound to the app; ▶ does not play over the call. */
    @Test
    fun playDuringACallDoesNotPlayOverIt() {
        val vm = RhythmViewModel(app)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(200))
        val audio = shadowOf(app.getSystemService(AudioManager::class.java))
        audio.setNextFocusRequestResponse(AudioManager.AUDIOFOCUS_REQUEST_FAILED)
        vm.togglePlay()
        assertTrue("▶", vm.transport.value.playing)
        val service = Robolectric.buildService(PlaybackService::class.java).create().get()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500))
        assertNotNull("the sound asked for", audio.lastAudioFocusRequest)
        assertFalse("Android said no (a call), the song plays on", vm.transport.value.playing)
        service.onDestroy()
    }
}
