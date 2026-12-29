package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * CMA-89, its price: Audio keeps the place of the part's note, Rythme must not. At 200 % that place takes 35 dp more
 * from the page (header 75 instead of 40). At rest the header is its one line, and the page starts right under it.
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
    fun theHeaderKeepsNoEmptyPlaceAtTwiceTheText() {
        h.start(simple = true)
        compose.onNodeWithTag("tab_simple_Rythme").performClick()
        compose.waitForIdle()
        fun height(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().size.height
        assertEquals("the header is higher than its one line", height("part_header_pick"), height("part_header"))
    }
}
