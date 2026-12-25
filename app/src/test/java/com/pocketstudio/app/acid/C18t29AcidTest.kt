package com.pocketstudio.app.acid

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.geometry.Rect
import com.pocketstudio.app.learn.LocalSpots
import com.pocketstudio.app.learn.SpotRegistry
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V1-119: « Y aller » on a 303 step rings the cells to write, in sight. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp")
class C18t29AcidTest {
    @get:Rule
    val compose = createComposeRule()

    private val spots = SpotRegistry()

    @After
    fun end() = TutoHints.reset()

    private fun open() {
        compose.setContent {
            CompositionLocalProvider(LocalSpots provides spots) {
                PocketStudioTheme { AcidScreen(acid = AcidPattern(), playing = false, currentStep = -1, selected = 0, actions = AcidActions()) }
            }
        }
        compose.waitForIdle()
    }

    /** The place « Y aller » rings (TutoGo's spot of a "notes:acid" step), and the cell [i], in pixels. */
    private fun ring(): Rect = spots.labelledById().first { it.first == "acid_generate" }.second
    private fun cell(i: Int): Rect = compose.onNodeWithTag("acid_step_$i", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private fun ringed(i: Int) = cell(i).let { c -> ring().let { r -> c.center.x in r.left..r.right && c.center.y in r.top..r.bottom } }

    @Test
    fun yAllerEntoureLesCasesAEcrire() {
        TutoHints.active = true
        TutoHints.acid = mapOf(0 to AcidStep(note = 0, gate = true), 3 to AcidStep(note = 3, gate = true))
        open()
        TutoHints.arrivals++
        compose.mainClock.advanceTimeBy(1500)
        compose.waitForIdle()
        for (i in listOf(0, 3)) {
            compose.onNodeWithTag("acid_step_$i", useUnmergedTree = true).assertIsDisplayed()
            assertTrue("the cell ${i + 1} is in the ring", ringed(i))
        }
    }

    /** Control: without a step to write, the ring stays on « Génère-moi un pattern ». */
    @Test
    fun control_sansCaseAEcrireLAnneauResteSurLeBouton() {
        open()
        assertFalse(ringed(0))
        compose.onNodeWithTag("acid_generate").getBoundsInRoot()
    }
}
