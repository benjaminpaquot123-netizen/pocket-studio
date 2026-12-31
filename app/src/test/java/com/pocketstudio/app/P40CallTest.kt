package com.pocketstudio.app

import android.app.Application
import android.media.AudioManager
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.playback.PlaybackService
import com.pocketstudio.app.playback.PlaybackStatus
import com.pocketstudio.app.rhythm.RhythmViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/** P-40, S-40-2: « Un appel arrive : la musique s'arrête tout de suite », without waiting for Android to make the service. */
@RunWith(RobolectricTestRunner::class)
class P40CallTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val audio get() = app.getSystemService(AudioManager::class.java)

    @After
    fun reset() {
        audio.mode = AudioManager.MODE_NORMAL
        PlaybackService.update(PlaybackStatus())
    }

    private fun playedWith(mode: Int): RhythmViewModel {
        val vm = RhythmViewModel(app)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(200))
        while (shadowOf(app).nextStartedService != null) Unit
        audio.mode = mode
        vm.togglePlay()
        PlaybackService.start(app)  // togglePlay's own last line, which needs the engine (none on this machine)
        // The service is never made here: Android makes it late, and only then would it ask for the sound.
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        return vm
    }

    @Test
    fun aCallInProgressStopsTheSongAtOnce() = assertFalse(playedWith(AudioManager.MODE_IN_CALL).transport.value.playing)

    @Test
    fun aPhoneRingingStopsTheSongAtOnce() = assertFalse(playedWith(AudioManager.MODE_RINGTONE).transport.value.playing)

    /** A song stopped before it was heard leaves no player on the lock screen. */
    @Test
    fun noPlayerIsLeftBehind() {
        playedWith(AudioManager.MODE_IN_CALL)
        assertNull(shadowOf(app).nextStartedService)
    }

    @Test
    fun controlWithNoCallTheSongPlaysOn() {
        val vm = playedWith(AudioManager.MODE_NORMAL)
        assertTrue(vm.transport.value.playing)
        val asked = shadowOf(app).nextStartedService
        assertNotNull(asked)
        assertEquals(PlaybackService::class.java.name, asked.component?.className)
        vm.togglePlay()
    }

    /** A live take starts the service with or without the engine: the whole way, as the app does it. */
    @Test
    fun aLiveTakeStartedDuringACallStopsToo() {
        val vm = RhythmViewModel(app)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(200))
        audio.mode = AudioManager.MODE_IN_CALL
        vm.recordTake(com.pocketstudio.app.record.TakeSource.KEYS)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        assertFalse(vm.transport.value.playing)
        assertFalse(vm.recording.value)
    }

    /** A call made by an app over the Internet keeps this mode while other sounds may go on: Android's own word decides then. */
    @Test
    fun controlAnInternetCallIsLeftToTheSoundFocus() {
        val vm = playedWith(AudioManager.MODE_IN_COMMUNICATION)
        assertTrue(vm.transport.value.playing)
        vm.togglePlay()
    }

    /** The call over, ▶ plays again. */
    @Test
    fun controlOnceTheCallIsOverPlayPlays() {
        val vm = playedWith(AudioManager.MODE_IN_CALL)
        audio.mode = AudioManager.MODE_NORMAL
        if (vm.transport.value.playing) vm.togglePlay()
        vm.togglePlay()
        PlaybackService.start(app)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        assertTrue(vm.transport.value.playing)
        vm.togglePlay()
    }
}
