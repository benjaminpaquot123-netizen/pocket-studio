package com.pocketstudio.app.audiotracks

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot C06, CMA-84 (« En paysage, l'écran du projet utilise toute la place et « Enregistrer » est visible »): lying
 * down, what is left under the bars is short and wide; the « Enregistrer sur » card sits beside the track, not above
 * it, so the track's « Enregistrer » is in sight without scrolling.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w800dp-h360dp-land")
class C06LandscapeRecordTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun recordIsInSightLyingDown() {
        compose.setContent {
            PocketStudioTheme {
                // The page's room once the top bar, the tempo line, the audio tabs and the bottom bar are drawn.
                Box(Modifier.size(800.dp, 190.dp)) {
                    AudioTracksScreen(
                        AudioTracksUi(listOf(AudioTrack(0, "Audio 1")), songParts = listOf("A · Intro", "B · Couplet"), listening = com.pocketstudio.app.audio.Listening.Speaker),
                        AudioTracksActions(),
                    )
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("audio_record_0").assertIsDisplayed()
    }
}
