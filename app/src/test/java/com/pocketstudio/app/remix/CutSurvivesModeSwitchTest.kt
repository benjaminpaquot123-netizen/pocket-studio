package com.pocketstudio.app.remix

import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.model.Remix
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.coroutines.EmptyCoroutineContext

/**
 * Remix audit 1215, P7: « Si je passe de Simple à Pro, puis de Pro à Simple, avec la découpe ou le tableau ouvert, je
 * retrouve le même écran avec les mêmes bouts choisis. »
 *
 * The app's own frame, as AppRoot builds it: the tabs' saved state held above everything (AppRoot.kt:471, `tabStates`),
 * a new mode drawing every screen again (AppRoot.kt:2723, `key(simple)`), the Audio tab inside its saved state, and the
 * board's actions remembered there (`remember(rhythmVm, remixVm) { rhythmVm.stemBoard.beforePlay(remixVm::stop) }`).
 * Mounting the whole app needs a separated song read from disk; the frame around the Remix page is what the mode changes.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class CutSurvivesModeSwitchTest {
    @get:Rule
    val compose = createComposeRule()

    private val frames = 60L * BOARD_RATE

    /** The view model's board: one for the app's life, as `rhythmVm.stemBoard`. */
    private class Actions : StemBoardActions {
        override val state = kotlinx.coroutines.flow.MutableStateFlow(StemBoardState())
        override fun play(sel: StemSelection) {}
        override fun stop() {}
        override fun send(sel: StemSelection, dest: StemDestination) {}
        override fun chop(setId: String, stem: Int, max: Int) {}
    }

    private val peaks = StemPeakSource { stem -> StemPeaks.of(frames, 1) { start, count -> FloatArray(count) { i -> 0.2f + 0.1f * (((start + i) / 5000 + stem) % 7) } } }

    private val simple = mutableStateOf(true)

    private fun show() {
        val board = StemBoardUi("song", "Ma chanson", frames, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)
        val remix = Remix("song", "Ma chanson", 120.0, 0.0)
        val vmBoard = Actions()
        compose.setContent {
            PocketStudioTheme {
                val tabStates = rememberSaveableStateHolder()
                key(simple.value) {
                    tabStates.SaveableStateProvider("Audio") {
                        val stemBoard = remember { vmBoard.beforePlay {} }
                        RemixScreen(RemixUi(true, SeparationState.Idle, emptyList(), remix = remix, board = board), RemixActions(board = stemBoard))
                    }
                }
            }
        }
        compose.onNodeWithTag("remix_open_board").performScrollTo().performClick()
        compose.onNodeWithTag("board").assertExists()
    }

    /** Simple to Pro, then back to Simple. */
    private fun switchModesTwice() {
        simple.value = false
        compose.waitForIdle()
        simple.value = true
        compose.waitForIdle()
    }

    private fun chooseOnTheDrums() {
        compose.onNodeWithTag("board_track_0").performTouchInput {
            down(Offset(width * 0.2f, centerY))
            moveTo(Offset(width * 0.4f, centerY))
            up()
        }
    }

    private fun text(tag: String): String =
        compose.onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.Text].joinToString("") { it.text }

    @Test
    fun theBoardComesBackWithTheSameStretchChosen() {
        show()
        chooseOnTheDrums()
        val chosen = text("board_selection")
        switchModesTwice()
        compose.onNodeWithTag("board").assertExists()
        compose.onNodeWithTag("board_selection").assertExists()
        assertEquals("the stretch chosen before the mode changed", chosen, text("board_selection"))
    }

    @Test
    fun theCutComesBackOnTheSameTrack() {
        show()
        chooseOnTheDrums()
        compose.onNodeWithTag("board_cut").performScrollTo().performClick()
        compose.onNodeWithTag("cut_stem_0").assertIsSelected()
        // The bass looked at now, then the mode changed twice.
        compose.onNodeWithTag("cut_stem_1").performClick()
        compose.onNodeWithTag("cut_stem_1").assertIsSelected()
        switchModesTwice()
        compose.onNodeWithTag("cut_screen").assertExists()
        compose.onNodeWithTag("cut_stem_1").assertIsSelected()
        compose.onNodeWithTag("cut_stem_3").assertIsNotSelected()
        // « Retour » still leads to the board, with the drums' stretch still chosen there.
        compose.onNodeWithTag("cut_close").performClick()
        compose.onNodeWithTag("board").assertExists()
        compose.onNodeWithTag("board_selection").assertExists()
    }
}
