package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.remix.BoardTestKit.wholeBox
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tours 15 and 16, T12-51 (grave) and T12-57: « Quand j'envoie un morceau sur un pad, l'appli me répond tout de suite, sans
 * que je fasse défiler. » The board's answer was its last row, under the fold: five seats touched « → Pad » and saw nothing.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h640dp-xxhdpi")
class BoardAnswerInSightTest {
    @get:Rule
    val compose = createComposeRule()

    @Test fun atTheNormalSize() = check(1f)

    @Test fun atTheLargeText() = check(1.3f)

    private fun check(scale: Float) {
        val view = StemBoardView(BoardTestKit.FRAMES)
        val actions = BoardTestKit.Actions()
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                PocketStudioTheme {
                    Box(Modifier.size(411.dp, BoardTestKit.PRO_GUIDE_HEIGHT_DP.dp).testTag("frame")) {
                        StemBoard(BoardTestKit.ui(), actions, onClose = {}, view = view, onCut = {})
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.runOnIdle { view.select(3, 4 * 48_000L, 12 * 48_000L) }
        compose.waitForIdle()
        compose.runOnIdle { actions.state.value = StemBoardState(message = "Voix 1 est sur le pad 9.") }
        compose.waitForIdle()
        val frame = compose.onNodeWithTag("frame").wholeBox()
        val said = compose.onNodeWithTag("board_message", useUnmergedTree = true).wholeBox()
        assertTrue("$scale: the answer $said is not whole in the frame $frame", said.top >= frame.top - 0.5f && said.bottom <= frame.bottom + 0.5f)
    }
}
