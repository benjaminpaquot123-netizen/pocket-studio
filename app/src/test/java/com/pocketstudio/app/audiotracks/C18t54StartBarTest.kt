package com.pocketstudio.app.audiotracks

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.audioSpans
import com.pocketstudio.model.startBarsHeard
import com.pocketstudio.model.withAudioTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18-morceau-20: only the start bars where the take is heard can be chosen. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class C18t54StartBarTest {
    @get:Rule val compose = createComposeRule()

    private fun clip(take: Int, seconds: Double) = AudioClip("a.wav", "Prise 12:00", seconds = seconds, take = take)

    private fun show(ui: () -> AudioTracksUi, actions: AudioTracksActions) = compose.setContent {
        PocketStudioTheme { Box(Modifier.size(411.dp, 860.dp)) { AudioTracksScreen(ui(), actions) } }
    }

    @Test
    fun noStartBarSilencesTheTake() {
        val project = mutableStateOf(Project(song = listOf(SongPart(0, repeats = 4)), audioTracks = listOf(AudioTrack(0, "Voix", clip = clip(1, 2.0)))))
        show(
            { project.value.let { AudioTracksUi(it.audioTracks, stepsPerBar = it.stepsPerBar, tempoBpm = it.tempoBpm, startBars = { id -> it.startBarsHeard(id) }) } },
            AudioTracksActions(setStart = { id, bar ->
                val t = project.value.audioTracks.first { it.id == id }
                project.value = project.value.withAudioTrack(t.copy(clip = t.clip!!.copy(start = (bar - 1) * project.value.stepsPerBar)))
            }),
        )
        assertTrue("the take is heard at first", project.value.audioSpans(0).any { it.isNotEmpty() })
        compose.onNodeWithText("8").performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue("the take is heard nowhere, nothing said", project.value.audioSpans(0).any { it.isNotEmpty() })
    }
}
