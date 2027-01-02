package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** T17-36: « Une chanson déjà ouverte, je trouve « Choisir une chanson » sans faire défiler toute la page ». */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RepT17RemixPickTest {
    @get:Rule
    val compose = createComposeRule()

    private var picked = 0

    private fun songInTheProject(memoryProblem: String? = null) {
        val song = StemSet(java.io.File("/tmp/stems/t17"), "Boys", 40.0, 1L, SongInfo(bpm = 120.0))
        val board = StemBoardUi(song.id, song.name, 48_000L * 40, 120.0, 0.0,
            StemPeakSource { StemPeaks.of(48_000L * 40, 2) { _, c -> FloatArray(c * 2) } }, peaksContext = kotlin.coroutines.EmptyCoroutineContext)
        compose.setContent {
            PocketStudioTheme {
                RemixScreen(
                    RemixUi(true, SeparationState.Idle, listOf(song), remix = com.pocketstudio.model.Remix(setId = song.id, name = song.name, songBpm = 120.0), board = board, memoryProblem = memoryProblem),
                    RemixActions(pickSong = { picked++ }),
                )
            }
        }
    }

    private fun bothUnderTheThumb(shot: String) {
        songInTheProject()
        compose.onRoot().captureRoboImage("build/rep-t17-remix/$shot.png")
        compose.onNodeWithTag("remix_cut_thumb").assertIsDisplayed()
        // One « Choisir une chanson » on the page (tour 6: two of them were taken for two different things).
        assertEquals(1, compose.onAllNodesWithTag("remix_pick").fetchSemanticsNodes().size)
        compose.onNodeWithTag("remix_pick_thumb").assertIsDisplayed().performClick()
        assertEquals(1, picked)
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun anotherSongIsPickedWithoutScrolling() = bothUnderTheThumb("pick-640")

    @Test
    @Config(qualifiers = "w360dp-h280dp-xxhdpi")
    fun anotherSongIsPickedOnAShortPageToo() = bothUnderTheThumb("pick-280")

    /** A phone low on memory separates nothing: only the cut stays. */
    @Test
    @Config(qualifiers = "w360dp-h640dp")
    fun withNoRoomToSeparateOnlyTheCutStays() {
        songInTheProject(memoryProblem = "Pas assez de mémoire libre pour séparer une chanson.")
        compose.onNodeWithTag("remix_cut_thumb").assertIsDisplayed()
        compose.onNodeWithTag("remix_pick_thumb").assertDoesNotExist()
    }
}
