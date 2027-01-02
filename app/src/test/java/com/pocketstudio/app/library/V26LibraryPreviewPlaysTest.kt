package com.pocketstudio.app.library

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * V26-15 (suite): « Quand je touche un son de la Bibliothèque de sons, je l'entends tout de suite. »
 * V26LibraryTouchHeardTest proves the screen asks [SoundLibraryViewModel.preview]; this follows that
 * call to the phone's player: one touch hands it the sound, loud (never a near-silent excerpt), and
 * the sound shows as playing; a second touch stops it.
 */
@RunWith(RobolectricTestRunner::class)
class V26LibraryPreviewPlaysTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun aTouchHandsTheSoundToThePlayerLoud() {
        val library = SoundLibraryViewModel(app)
        library.demoSync = {}
        // A kit voice as already rendered once (quiet on purpose: the preview level brings it up).
        library.kitCache[0] = Pcm(FloatArray(2 * 9_600) { 0.05f * kotlin.math.sin(it * 0.05f) * (1f - it / 19_200f) }, 2, 48_000)
        val handed = mutableListOf<Pcm>()
        library.playForTest = { pcm, _ -> handed += pcm; true }
        library.preview(SoundRef.Kit(0))
        val until = System.currentTimeMillis() + 20_000
        while (handed.isEmpty() && System.currentTimeMillis() < until) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(2)
        }
        assertEquals("one touch, one sound to the player", 1, handed.size)
        val peak = handed[0].data.maxOf { kotlin.math.abs(it) }
        assertTrue("the preview is heard (peak $peak, the robot saw 2e-6)", peak > 0.1f)
        assertEquals("shown as playing", SoundRef.Kit(0), library.playing.value)
        library.preview(SoundRef.Kit(0))
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals("a second touch on it never plays it twice", 1, handed.size)
    }
}
