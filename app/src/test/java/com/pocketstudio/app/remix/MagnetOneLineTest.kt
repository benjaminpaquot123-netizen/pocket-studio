package com.pocketstudio.app.remix

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot CODE-REMIX (v36), D2: « Au temps » went on two lines. The magnet's value holds on one line at 360 dp, 100 % and 130 %. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class MagnetOneLineTest {
    @get:Rule
    val compose = createComposeRule()

    @Test fun atTheNormalSize() = check(1f, "normal")

    @Test fun atTheLargeText() = check(1.3f, "large")

    private fun check(scale: Float, name: String) {
        val cuts = CutTestKit.cuts(8)
        compose.setContent { CutTestKit.Screen(CutTestKit.Board(cuts), CutTestKit.model(cuts), 560, scale, widthDp = 360) }
        compose.waitForIdle()
        compose.onNodeWithTag("frame").captureRoboImage("screenshots/remix/magnet_one_line_$name.png")
        val layouts = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText("Au temps", useUnmergedTree = true).fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult].action!!.invoke(layouts)
        assertEquals("$scale: « Au temps » lines", 1, layouts.first().lineCount)
        val auto = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText("Phrases", useUnmergedTree = true).fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult].action!!.invoke(auto)
        assertEquals("$scale: « Phrases » lines", 1, auto.first().lineCount)
    }
}
