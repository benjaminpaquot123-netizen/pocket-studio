package com.pocketstudio.app.audiotracks

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.getUnclippedBoundsInRoot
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
 * Lot F19, CMA-85 (tour 5, seat A b n° 31): choosing a take must not move the buttons under the
 * finger. The ✕ of a take not playing used to jump from one take to the other, pushing the next
 * chips aside at each choice.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class F19TakePickerTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun clip(file: String, take: Int, seconds: Double) = AudioClip(file, "Prise 12:00", seconds = seconds, take = take)

    @Test
    fun choosingATakeMovesNoChip() {
        val first = clip("a.wav", 1, 7.04)
        val second = clip("b.wav", 2, 8.46)
        val track = mutableStateOf(AudioTrack(0, "Voix", clip = second, previous = first))
        compose.setContent { PocketStudioTheme { Box(Modifier.size(360.dp, 640.dp)) { AudioTracksScreen(AudioTracksUi(listOf(track.value)), AudioTracksActions()) } } }
        compose.waitForIdle()
        fun place(tag: String) = compose.onNodeWithTag(tag).getUnclippedBoundsInRoot().let { it.left to it.top }
        val before = listOf("audio_take_0_1", "audio_take_0_2").map(::place)
        // Take 1 chosen: it plays, take 2 waits with its ✕.
        compose.runOnIdle { track.value = AudioTrack(0, "Voix", clip = first, previous = second) }
        compose.waitForIdle()
        val after = listOf("audio_take_0_1", "audio_take_0_2").map(::place)
        assertEquals("the take chips stay where the finger is", before, after)
    }
}
