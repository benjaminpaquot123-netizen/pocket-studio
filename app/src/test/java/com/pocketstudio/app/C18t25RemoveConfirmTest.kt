package com.pocketstudio.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.session.PartMoreActions
import com.pocketstudio.app.session.PartSheet
import com.pocketstudio.app.session.PartSheetUi
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V1-020: « Retirer la partie du morceau » asks first, and its question shows whole without a scroll. */
@RunWith(RobolectricTestRunner::class)
class C18t25RemoveConfirmTest {
    @get:Rule val compose = createComposeRule()

    private fun asked() {
        val ui = PartSheetUi(index = 1, title = "B", bars = 4, played = 1, first = false, energy = 3, songSize = 3)
        compose.setContent { PocketStudioTheme { PartSheet(ui, onIntent = {}, close = {}, more = PartMoreActions(remove = {})) } }
        compose.onNodeWithTag("part_remove_1").performScrollTo().performClick()
        compose.waitForIdle()
        val button = compose.onNodeWithTag("part_remove_confirm_1", useUnmergedTree = true)
        button.assertIsDisplayed()
        assertEquals("the button is cut by the screen's edge", button.getUnclippedBoundsInRoot(), button.getBoundsInRoot())
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp")
    fun theQuestionShowsWholeOnASmallPhone() = asked()

    @Test
    @Config(qualifiers = "w780dp-h360dp-land")
    fun theQuestionShowsWholeLyingDown() = asked()
}
