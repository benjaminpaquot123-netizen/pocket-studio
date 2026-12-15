package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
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
 * Lot REMIX-RETOUCHES, R2 (retour 12-15): « Quand je choisis un morceau de courbe, je vois toutes les actions, ou bien un
 * fondu et « ↓ N autres » ; aucune n'est coupée en deux au-dessus du Guide. » In Pro, Guide open, on a 640 dp phone.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h640dp-xxhdpi")
class BoardActionsVisibleTest {
    @get:Rule
    val compose = createComposeRule()

    private val actions = listOf(
        "board_play", "board_fade_small", "board_to_pad", "board_to_instrument", "board_to_track", "board_to_live", "board_to_library",
    )

    @Test fun atTheNormalSize() = check(1f)

    @Test fun atTheLargeText() = check(1.3f)

    private fun check(scale: Float) {
        val view = StemBoardView(BoardTestKit.FRAMES)
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                PocketStudioTheme {
                    Box(Modifier.size(411.dp, BoardTestKit.PRO_GUIDE_HEIGHT_DP.dp).testTag("frame")) {
                        StemBoard(BoardTestKit.ui(), BoardTestKit.Actions(), onClose = {}, view = view, onCut = {})
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.runOnIdle { view.select(3, 4 * 48_000L, 12 * 48_000L) }
        compose.waitForIdle()
        val frame = compose.onNodeWithTag("frame").wholeBox()
        val cut = mutableListOf<String>()
        val hidden = mutableListOf<String>()
        for (tag in actions) {
            if (compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isEmpty()) continue
            val b = compose.onNodeWithTag(tag).wholeBox()
            when {
                b.top >= frame.bottom - 0.5f -> hidden += tag
                b.bottom <= frame.bottom + 0.5f -> Unit
                else -> { hidden += tag; cut += tag }
            }
        }
        if (hidden.isEmpty()) return
        val sign = compose.onAllNodesWithTag("scroll_hint_words", useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("$scale: $hidden below the frame, no « ↓ N autres »", sign.isNotEmpty())
        val fade = compose.onAllNodesWithTag("scroll_hint_fade").fetchSemanticsNodes()
        assertTrue("$scale: $cut cut in half with no fade over them", cut.isEmpty() || fade.isNotEmpty())
    }
}
