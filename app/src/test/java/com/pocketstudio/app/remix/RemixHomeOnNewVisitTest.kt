package com.pocketstudio.app.remix

import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.ui.remixVisit
import com.pocketstudio.model.Remix
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.coroutines.EmptyCoroutineContext

/**
 * Remix v37.4, n° 3 (Benjamin's report on v37.3): « Quand je quitte puis rouvre le studio, Sons › Remix me ramène à
 * l'accueil du Remix. » The cut screen came back in the middle of a cut instead.
 *
 * AppRoot's own frame, as CutSurvivesModeSwitchTest builds it (the tabs' saved state above everything, the board's
 * actions as long as the app, a visit count raised by « Accueil »), the studio gone while the home screen shows.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class RemixHomeOnNewVisitTest {
    @get:Rule
    val compose = createComposeRule()

    private val frames = 60L * BOARD_RATE

    private class Actions : StemBoardActions {
        override val state = kotlinx.coroutines.flow.MutableStateFlow(StemBoardState())
        override fun play(sel: StemSelection) {}
        override fun stop() {}
        override fun send(sel: StemSelection, dest: StemDestination) {}
        override fun chop(setId: String, stem: Int, max: Int) {}
    }

    private val peaks = StemPeakSource { stem -> StemPeaks.of(frames, 1) { start, count -> FloatArray(count) { i -> 0.2f + 0.1f * (((start + i) / 5000 + stem) % 7) } } }
    private val studio = mutableStateOf(true)
    private val visit = mutableIntStateOf(0)

    private fun gone(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isEmpty()

    @Test
    fun leavingAndReopeningTheStudioBringsTheRemixHome() {
        val board = StemBoardUi("song", "Ma chanson", frames, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)
        val remix = Remix("song", "Ma chanson", 120.0, 0.0)
        val vmBoard = Actions()
        compose.setContent {
            PocketStudioTheme {
                val tabStates = rememberSaveableStateHolder()
                if (studio.value) tabStates.SaveableStateProvider("Audio") {
                    val stemBoard = remember { vmBoard.beforePlay {} }
                    key(remixVisit(visit.intValue, stemBoard)) {
                        RemixScreen(RemixUi(true, SeparationState.Idle, emptyList(), remix = remix, board = board), RemixActions(board = stemBoard))
                    }
                }
            }
        }
        compose.onNodeWithTag("remix_open_board").performScrollTo().performClick()
        compose.onNodeWithTag("board_track_0").performTouchInput {
            down(Offset(width * 0.2f, centerY)); moveTo(Offset(width * 0.4f, centerY)); up()
        }
        compose.onNodeWithTag("board_cut").performScrollTo().performClick()
        compose.onNodeWithTag("cut_screen").assertExists()
        // « Accueil »: the studio goes, one more visit; then « Continuer », Sons › Remix.
        studio.value = false
        visit.intValue++
        compose.waitForIdle()
        studio.value = true
        compose.waitForIdle()
        assertTrue("the cut screen came back in the middle of the cut", gone("cut_screen"))
        assertTrue("the board came back", gone("board"))
        compose.onNodeWithTag("remix_start").assertExists()
    }
}
