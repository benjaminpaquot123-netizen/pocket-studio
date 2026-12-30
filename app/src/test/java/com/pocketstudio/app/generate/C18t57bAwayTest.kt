package com.pocketstudio.app.generate

import android.app.Activity
import android.app.Application
import android.media.AudioManager
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** C18-remix-177: a sound that ends being made once the app was left does not play over the other app. */
@RunWith(RobolectricTestRunner::class)
class C18t57bAwayTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val audio get() = shadowOf(app.getSystemService(AudioManager::class.java))

    @Suppress("UNCHECKED_CAST")
    private fun GenerateViewModel.give() {
        val f = GenerateViewModel::class.java.getDeclaredField("_result").apply { isAccessible = true }
        (f.get(this) as MutableStateFlow<Generated?>).value = Generated(Pcm(FloatArray(48_000 * 2), 2, 48_000), "kick sec", 1L)
    }

    @Test
    fun aSoundFinishedWhileAwayStaysSilent() {
        val screen = Robolectric.buildActivity(Activity::class.java).setup()
        val vm = GenerateViewModel(app).apply { visible = true; give() }
        screen.pause().stop()
        vm.playWhenDone()
        assertNull("the sound plays over the other app", audio.lastAudioFocusRequest)
        // Back in the app: the next one plays again.
        screen.restart().resume()
        vm.playWhenDone()
        assertNotNull(audio.lastAudioFocusRequest)
        vm.stopPreview()
        screen.pause().stop().destroy()
    }
}
