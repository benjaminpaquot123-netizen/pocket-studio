package com.pocketstudio.app

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onRoot
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * REV-90 (phase 22): a phone held sideways (800 × 360 dp, wider than 640 dp) shows the card screens in two columns,
 * as a tablet does. Images in app/screenshots/lying/two_panes_*; each also checks its two columns stand side by side.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w800dp-h360dp-land-xxhdpi")
class LyingPhoneTwoPanesScreenshotTest : ScreenshotTest() {
    override val prefix = "lying/two_panes_"
    override fun wanted(name: String) = name in setOf("settings", "generate_result")

    // The phone's settings are shot on a tall screen; here at the lying phone's size.
    @Test
    @Config(qualifiers = "w800dp-h360dp-land-xxhdpi")
    override fun settings() = super.settings()

    override fun inspect(name: String) {
        val width = compose.onRoot().fetchSemanticsNode().size.width
        val columns = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange), useUnmergedTree = true)
            .fetchSemanticsNodes().map { it.boundsInRoot }.filter { it.width > width * 0.3f }
        val left = columns.any { it.right <= width * 0.55f }
        val right = columns.any { it.left >= width * 0.45f }
        // The census (ScreenScanTest) draws this method again on its upright phone (400 dp): one column is right
        // there. The lying size itself is held by this class's images (verifyRoborazzi).
        if (width / compose.density.density < 640f) {
            assertTrue("$name: one column on an upright phone (scrolling boxes: $columns, screen $width px)", !(left && right))
            return
        }
        assertTrue("$name: two columns side by side (scrolling boxes: $columns, screen $width px)", left && right)
    }
}
