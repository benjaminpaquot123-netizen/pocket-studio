package com.pocketstudio.app.session

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot SESSION-SYNTH: the part sheet stays open between choices, keeps its layout, says what it did, asks before removing. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class SessionSynthPartSheetTest {
    @get:Rule val compose = createComposeRule()

    private fun ui(played: Int) = PartSheetUi(index = 1, title = "B", bars = 4, played = played, first = false, energy = 3, songSize = 3)

    /** P-g7: several things set on a part without opening its sheet again. */
    @Test
    fun severalChoicesWithoutReopening() {
        val got = mutableListOf<PartIntent>()
        var closed = false
        compose.setContent { PocketStudioTheme { PartSheet(ui(1), onIntent = { got += it }, close = { closed = true }) } }
        compose.onNodeWithTag("part_energy_2").performScrollTo().performClick()
        compose.onNodeWithTag("part_longer").performScrollTo().performClick()
        compose.onNodeWithTag("part_fill").performScrollTo().performClick()
        assertEquals(listOf(PartIntent.Energy(2), PartIntent.Length(1), PartIntent.Fill), got)
        assertFalse(closed)
        compose.onNodeWithTag("part_sheet_done").assertTextContains("Fait", substring = true)
    }

    /** Review: a build-up that adds a part before this one moves it; the sheet closes (its index named another part). */
    @Test
    fun closesWhenPartsAreAddedBefore() {
        var size by androidx.compose.runtime.mutableStateOf(3)
        var closed = false
        compose.setContent {
            PocketStudioTheme { PartSheet(ui(1).copy(songSize = size), onIntent = { size = 4 }, close = { closed = true }) }
        }
        compose.onNodeWithTag("part_energy_2").performScrollTo().performClick()
        compose.waitForIdle()
        org.junit.Assert.assertTrue(closed)
    }

    /** CS-5: the same buttons in the same places, the part played once or more. */
    @Test
    fun sameLayoutPlayedOnceOrMore() {
        compose.setContent { PocketStudioTheme { PartSheetContent(ui(1), onIntent = {}, close = {}) } }
        compose.onNodeWithTag("part_variation").assertIsDisplayed()
        compose.onNodeWithTag("part_edit_all").assertIsNotEnabled()
        val once = partChoices(ui(1)).map { it.tag }
        val twice = partChoices(ui(2)).map { it.tag }
        assertEquals(twice, once)
    }

    /** CS-6: « Toutes les 4 » says what it did before the sheet closes. */
    @Test
    fun editAllSaysWhatItDid() {
        var closed = false
        compose.setContent { PocketStudioTheme { PartSheet(ui(4), onIntent = {}, close = { closed = true }) } }
        compose.onNodeWithTag("part_edit_all").performScrollTo().performClick()
        assertFalse(closed)
        compose.onNodeWithTag("part_sheet_done").assertTextContains("4 parties", substring = true)
    }

    /** CS-7: « Retirer » asks first. */
    @Test
    fun removeAsksFirst() {
        var removed = 0
        compose.setContent { PocketStudioTheme { PartSheetContent(ui(1), onIntent = {}, close = {}, more = PartMoreActions(remove = { removed++ })) } }
        compose.onNodeWithTag("part_remove_1").performScrollTo().performClick()
        assertEquals(0, removed)
        compose.onNodeWithTag("part_remove_confirm_1").performScrollTo().performClick()
        assertEquals(1, removed)
    }
}
