package com.pocketstudio.app.remix

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Remix (search round 18, lot C18T-33): the model asked again after a failure or a cancel still opens the song's choice. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18t33DemandesTest {
    @get:Rule val compose = createComposeRule()

    // --- The model asked for again ---------------------------------------------------------------

    /** How many times the song's choice opened by itself, the model asked for while the page says [before]. */
    private fun choicesOpened(before: SeparationState): Int {
        var picks = 0
        var downloads = 0
        var installed by mutableStateOf(false)
        var state by mutableStateOf(before)
        compose.setContent {
            PocketStudioTheme { RemixScreen(RemixUi(installed, state, emptyList(), home = true), RemixActions(pickSong = { picks++ }, downloadModel = { downloads++ })) }
        }
        compose.onNodeWithTag("remix_download_thumb").performClick()
        compose.onNodeWithTag("remix_model_ask_ok").performClick()
        compose.waitForIdle()
        assertEquals(1, downloads)
        state = SeparationState.DownloadingModel(0.5f)
        compose.waitForIdle()
        installed = true
        state = SeparationState.Idle
        compose.waitForIdle()
        return picks
    }

    @Test
    fun controlAFirstDownloadOpensTheSongsChoice() = assertEquals(1, choicesOpened(SeparationState.Idle))

    @Test
    fun aDownloadAskedAgainAfterAFailureOpensTheSongsChoice() = assertEquals(1, choicesOpened(SeparationState.Failed("x")))

    @Test
    fun aDownloadAskedAgainAfterACancelOpensTheSongsChoice() = assertEquals(1, choicesOpened(SeparationState.Cancelled(download = true)))
}
