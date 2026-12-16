package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.remix.BoardTestKit.lines
import com.pocketstudio.ui.PocketStudioTheme
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot REMIX-RETOUCHES, R8: « La consigne de gestes du tableau tient sur une ligne à 1,0 et sur deux au plus à 1,3. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class BoardHintOneLineTest {
    @get:Rule
    val compose = createComposeRule()

    @Test fun atTheNormalSize() = check(1f, 1)

    @Test fun atTheLargeText() = check(1.3f, 2)

    @Test fun onANarrowPhone() = check(1f, 1, 360)

    private fun check(scale: Float, most: Int, wide: Int = 411) {
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                PocketStudioTheme { Box(Modifier.size(wide.dp, 800.dp)) { StemBoard(BoardTestKit.ui(), BoardTestKit.Actions(), onClose = {}) } }
            }
        }
        compose.waitForIdle()
        val node = compose.onNodeWithText("Deux doigts", substring = true, useUnmergedTree = true)
        val n = node.lines()
        assertTrue("$scale: the gestures' hint takes $n lines", n <= most)
        val out = mutableListOf<TextLayoutResult>()
        node.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(out)
        val r = out.single()
        assertFalse("$scale: the gestures' hint is cut", r.hasVisualOverflow || r.isLineEllipsized(r.lineCount - 1))
    }
}
