package com.pocketstudio.app.rhythm

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot L28-TUTO-2, SONS-61: a tutorial's swing step marks its value on the slider itself, where the thumb must go. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class L28Tuto2SwingMarkTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun reset() { TutoHints.active = false; TutoHints.swing = null }

    @Test
    fun theSwingStepMarksItsValueOnTheSlider() {
        TutoHints.active = true
        TutoHints.swing = 25
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project = Project(swing = 0.0), transport = TransportUi(selectedPad = 0), live = { LiveUi() }, canUndo = false, canRedo = false, actions = RhythmActions())
            }
        }
        val mark = compose.onNodeWithTag("swing_mark").performScrollTo().assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val rail = compose.onNodeWithTag("swing_rail").fetchSemanticsNode().boundsInRoot
        // The mark sits a quarter of the way along the slider's rail (the thumb's centre at 25 %).
        val at = (mark.center.x - rail.left) / rail.width
        assertEquals(0.25f, at, 0.03f)
    }
}
