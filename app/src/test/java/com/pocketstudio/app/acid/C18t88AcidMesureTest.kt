package com.pocketstudio.app.acid

import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot C18T-88: the lengths and the pages of the 303 are bars of the song, the lit one is the right one. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class C18t88AcidMesureTest {
    @get:Rule
    val compose = createComposeRule()

    private fun open(stepsPerBar: Int, bars: Int) {
        compose.setContent {
            PocketStudioTheme {
                AcidScreen(acid = AcidPattern(length = bars * stepsPerBar), playing = false, currentStep = -1, selected = 0,
                    actions = AcidActions(), stepsPerBar = stepsPerBar)
            }
        }
        compose.waitForIdle()
    }

    private fun lengths() = AcidPattern.LENGTHS_IN_BARS.filter { compose.onAllNodesWithTag("acid_bars_$it").fetchSemanticsNodes().isNotEmpty() }

    /** The steps on screen. */
    private fun steps() = (0 until AcidPattern.MAX_STEPS).filter { compose.onAllNodesWithTag("acid_step_$it", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }

    private fun oneBarLit(stepsPerBar: Int) {
        open(stepsPerBar, 1)
        compose.onNodeWithTag("acid_bars_1").assertIsSelected()
        compose.onNodeWithTag("acid_bars_2").assertIsNotSelected()
        assertEquals((0 until stepsPerBar).toList(), steps())
        assertEquals("no pages for one bar", 0, compose.onAllNodesWithTag("acid_page_0").fetchSemanticsNodes().size)
    }

    @Test
    fun oneBarIsLitInThreeFour() = oneBarLit(12)

    @Test
    fun oneBarIsLitInFiveFour() = oneBarLit(20)

    @Test
    fun control_oneBarIsLitInFourFour() = oneBarLit(16)

    /** Eight bars of 5/4 are 160 steps, the line holds 128: that length is not offered. */
    @Test
    fun aLengthPastTheLinesRoomIsNotOffered() {
        open(20, 2)
        assertEquals(listOf(1, 2, 3, 4), lengths())
    }

    @Test
    fun control_everyLengthIsOfferedInFourFour() {
        open(16, 2)
        assertEquals(AcidPattern.LENGTHS_IN_BARS, lengths())
    }

    @Test
    fun theSecondPageIsTheSecondBarOfAWaltz() {
        open(12, 2)
        compose.onNodeWithTag("acid_page_1").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals((12 until 24).toList(), steps())
    }
}
