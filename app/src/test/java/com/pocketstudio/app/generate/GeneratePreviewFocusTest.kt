package com.pocketstudio.app.generate

import android.app.Application
import android.media.AudioManager
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** REV-30: hearing a generated sound takes the audio focus (other apps duck or pause) and gives it back. */
@RunWith(RobolectricTestRunner::class)
class GeneratePreviewFocusTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Suppress("UNCHECKED_CAST")
    private fun GenerateViewModel.give(sound: Generated) {
        val f = GenerateViewModel::class.java.getDeclaredField("_result").apply { isAccessible = true }
        (f.get(this) as MutableStateFlow<Generated?>).value = sound
    }

    @Test
    fun thePreviewAsksForTheFocusAndGivesItBack() {
        val vm = GenerateViewModel(app)
        vm.give(Generated(Pcm(FloatArray(48_000 * 2), 2, 48_000), "kick sec", 1L))
        vm.play()
        val audio = shadowOf(app.getSystemService(AudioManager::class.java))
        assertNotNull("the preview asked for the audio focus", audio.lastAudioFocusRequest)
        vm.stopPreview()
        assertNotNull("the focus is given back", audio.lastAbandonedAudioFocusRequest)
    }
}
