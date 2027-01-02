package com.pocketstudio.app.audiotracks

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot C02, CMA-86 (« Quand je touche la piste « Voix », c'est son écran qui s'ouvre »): the audio page opened from a
 * track's row shows that track's card, not the top of the page.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class C02ShownTrackTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun theTrackTouchedIsInSight() {
        val tracks = (0..3).map { AudioTrack(it, if (it == 3) "Voix" else "Audio ${it + 1}", clip = AudioClip("t$it.wav", "Prise 12:00", seconds = 8.0, take = 1)) }
        var shown = 0
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.size(360.dp, 640.dp)) { AudioTracksScreen(AudioTracksUi(tracks, shownTrack = 3), AudioTracksActions(trackShown = { shown++ })) }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("audio_track_3").assertIsDisplayed()
        assertEquals("told once that the track is in sight", 1, shown)
    }
}
