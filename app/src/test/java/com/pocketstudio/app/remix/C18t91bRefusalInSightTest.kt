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
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18-rythme-467: the refusal that names pads 9 to 16 is longer than the old one: it is whole in the board, in every language, in large text. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h640dp-xxhdpi")
class C18t91bRefusalInSightTest {
    @get:Rule
    val compose = createComposeRule()

    @After fun french() { I18n.lang = Lang.FR }

    @Test fun inEveryLanguageAtTheNormalSize() = check(1f)

    @Test fun inEveryLanguageAtTheLargeText() = check(1.3f)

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
        val cut = Lang.entries.flatMap { lang ->
            I18n.lang = lang
            listOf(
                tr("Pads 9 à 16 tous pris : dans Rythme, vide un de ces pads (son et coups, partout)."),
                tr("Pads 9 à 16 tous pris : dans Batterie, vide un de ces pads (son et coups, partout)."),
            )
        }.filter { words ->
            compose.runOnIdle { actions.state.value = StemBoardState(message = words) }
            compose.waitForIdle()
            val frame = compose.onNodeWithTag("frame").wholeBox()
            val said = compose.onNodeWithTag("board_message", useUnmergedTree = true).wholeBox()
            said.top < frame.top - 0.5f || said.bottom > frame.bottom + 0.5f
        }
        assertTrue("$scale: the refusal is cut in $cut", cut.isEmpty())
    }
}
