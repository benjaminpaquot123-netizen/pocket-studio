package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * REMIX-FABLE-V376, D2 (BenStudio Test v37.5: « Découper la chanson » not found). Acceptance: « le bouton Découper est
 * visible et touchable sur un écran de téléphone court, sans défiler à la main ». Two causes: on a short page the thumb
 * row went to the end of the scrolling page, and a phone low on free memory lost the whole row, though cutting a song
 * already separated needs none of the separation's memory.
 */
@RunWith(RobolectricTestRunner::class)
class RemixCutAtTheThumbV376Test {
    @get:Rule
    val compose = createComposeRule()

    private fun songInTheProject(memoryProblem: String? = null) {
        val song = StemSet(java.io.File("/tmp/stems/v376"), "Boys", 40.0, 1L, SongInfo(bpm = 120.0))
        val board = StemBoardUi(song.id, song.name, 48_000L * 40, 120.0, 0.0,
            StemPeakSource { StemPeaks.of(48_000L * 40, 2) { _, c -> FloatArray(c * 2) } }, peaksContext = kotlin.coroutines.EmptyCoroutineContext)
        compose.setContent {
            PocketStudioTheme {
                RemixScreen(
                    RemixUi(true, SeparationState.Idle, listOf(song), remix = com.pocketstudio.model.Remix(setId = song.id, name = song.name, songBpm = 120.0), board = board, memoryProblem = memoryProblem),
                    RemixActions(),
                )
            }
        }
    }

    @Test
    @Config(qualifiers = "w360dp-h280dp")
    fun onAShortPageTheCutStaysUnderTheThumb() {
        songInTheProject()
        // Shown without any scroll: assertIsDisplayed fails on a node scrolled out of the page's window.
        compose.onNodeWithTag("remix_cut_thumb").assertIsDisplayed().performClick()
        compose.onNodeWithTag("cut_screen").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp")
    fun aPhoneLowOnMemoryStillCutsItsSong() {
        songInTheProject(memoryProblem = "Pas assez de mémoire libre pour séparer une chanson.")
        compose.onNodeWithTag("remix_cut_thumb").assertIsDisplayed().performClick()
        compose.onNodeWithTag("cut_screen").assertIsDisplayed()
    }
}
