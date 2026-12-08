package com.pocketstudio.app.remix

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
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

/**
 * Lot F52, DIALOG-57 (tours 3 and 5, « D'abord le modèle de séparation » not understood): the download ended and
 * nothing came (the song's choice had to be found again), the bar said « Téléchargement du modèle » without the
 * song waiting for it, and the question spoke of a model, never of the remix it is for.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class F52ModelThenSongTest {
    @get:Rule
    val compose = createComposeRule()

    private var picks = 0
    private var downloads = 0

    @Test
    fun theSongsChoiceOpensOnceTheModelIsIn() {
        var installed by mutableStateOf(false)
        var state by mutableStateOf<SeparationState>(SeparationState.Idle)
        compose.setContent {
            PocketStudioTheme { RemixScreen(RemixUi(installed, state, emptyList(), home = true), RemixActions(pickSong = { picks++ }, downloadModel = { downloads++ })) }
        }
        compose.onNodeWithTag("remix_download_thumb").performClick()
        compose.onNodeWithTag("remix_model_ask_ok").performClick()
        assertEquals(1, downloads)
        state = SeparationState.DownloadingModel(0.5f)
        compose.waitForIdle()
        assertEquals("the choice waits for the model", 0, picks)
        installed = true
        state = SeparationState.Idle
        compose.waitForIdle()
        assertEquals("the model is in: the song's choice opens by itself", 1, picks)
        // Once, not at every recomposition.
        state = SeparationState.Failed("x")
        compose.waitForIdle()
        state = SeparationState.Idle
        compose.waitForIdle()
        assertEquals(1, picks)
    }

    @Test
    fun aCancelledDownloadOpensNothing() {
        var state by mutableStateOf<SeparationState>(SeparationState.Idle)
        var installed by mutableStateOf(false)
        compose.setContent {
            PocketStudioTheme { RemixScreen(RemixUi(installed, state, emptyList(), home = true), RemixActions(pickSong = { picks++ }, downloadModel = { downloads++ })) }
        }
        compose.onNodeWithTag("remix_download_thumb").performClick()
        compose.onNodeWithTag("remix_model_ask_ok").performClick()
        state = SeparationState.DownloadingModel(0.2f)
        compose.waitForIdle()
        state = SeparationState.Cancelled(download = true)
        compose.waitForIdle()
        // Even if the file was in the end (a later download), the choice does not jump up unasked.
        installed = true
        state = SeparationState.Idle
        compose.waitForIdle()
        assertEquals(0, picks)
    }

    @Test
    fun theDownloadForASongNamesTheSong() {
        compose.setContent {
            PocketStudioTheme { RemixScreen(RemixUi(false, SeparationState.DownloadingModel(0.4f, "Ma chanson préférée"), emptyList(), home = true), RemixActions()) }
        }
        compose.onNode(hasTestTag("remix_progress") and hasText("Ma chanson préférée", substring = true)).assertIsDisplayed()
        compose.onNode(hasTestTag("remix_progress") and hasText("40 %", substring = true)).assertIsDisplayed()
    }

    @Test
    fun theQuestionSaysWhatTheModelIsForAndInWhatOrder() {
        compose.setContent {
            PocketStudioTheme { RemixScreen(RemixUi(false, SeparationState.Idle, emptyList(), home = true), RemixActions(pickSong = { picks++ })) }
        }
        compose.onNodeWithTag("remix_pick").performClick()
        val inAsk = hasAnyAncestor(hasTestTag("remix_model_ask"))
        compose.onNode(inAsk and hasText("remix", substring = true, ignoreCase = true)).assertIsDisplayed()
        // The phone's picker opens first, the model comes down with the song: the button says it in that order.
        compose.onNode(hasTestTag("remix_model_ask_ok") and hasText("Choisir la chanson, puis télécharger le modèle", substring = true)).assertIsDisplayed()
    }
}
