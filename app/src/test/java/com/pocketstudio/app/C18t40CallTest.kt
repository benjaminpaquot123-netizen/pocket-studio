package com.pocketstudio.app

import android.app.Application
import android.media.AudioManager
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.playback.PlaybackService
import com.pocketstudio.app.playback.PlaybackStatus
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

/** C18T-40: ▶ touched during a phone call (C18-live-80). */
@RunWith(RobolectricTestRunner::class)
class C18t40CallTest {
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

    /** No call: Android gives the sound, the song plays on (witness). */
    @Test
    fun witnessWithNoCallTheSongPlaysOn() {
        val vm = RhythmViewModel(app)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(200))
        shadowOf(app.getSystemService(AudioManager::class.java)).setNextFocusRequestResponse(AudioManager.AUDIOFOCUS_REQUEST_GRANTED)
        vm.togglePlay()
        val service = Robolectric.buildService(PlaybackService::class.java).create().get()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500))
        assertTrue(vm.transport.value.playing)
        vm.togglePlay()
        service.onDestroy()
    }
}
