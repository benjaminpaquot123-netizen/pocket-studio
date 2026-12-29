package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * CMA-89, its price: Audio keeps the place of the part's note, Rythme must not. At 200 % that place is a third of the
 * screen, and the step grid went out of it. At rest the header is its one line, and the first steps are on the screen.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp", fontScale = 2f)
class RythmeHeaderBigTextTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    @Test
    fun theStepsStayOnTheScreenAtTwiceTheText() {
        h.start(simple = true)
        compose.onNodeWithTag("tab_simple_Rythme").performClick()
        compose.waitForIdle()
        val root = compose.onRoot().fetchSemanticsNode().size.height
        val header = compose.onNodeWithTag("part_header").fetchSemanticsNode().size.height
        val step = compose.onNodeWithTag("step_0").fetchSemanticsNode()
        val bottom = step.positionInRoot.y + step.size.height
        assertTrue("the header keeps a place it does not use: $header of $root", header < root / 8)
        assertTrue("the first step ends at $bottom of $root", bottom <= root)
    }
}
