package com.pocketstudio.app.session

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot L28:
 * - SYNTH-4 « Toutes les 2 » opens the part's editor and the sheet goes: it no longer stays over the editor;
 * - SYNTH-5 a part played once no longer reads « Jouée 1 fois dans le morceau. Modifier : » over a greyed button.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp")
class L28PartSheetEditAllTest {
    @get:Rule val compose = createComposeRule()

    private fun filled(i: Int) =
        Scene(name = Scene.NAMES[i], label = listOf("Intro", "Couplet")[i], drums = DrumPattern(steps = 16).toggle(0, 0))

    @Test
    fun editAllClosesTheSheet() {
        val got = mutableListOf<Pair<Int, PartIntent>>()
        compose.setContent {
            PocketStudioTheme {
                SessionScreen(
                    SessionScreenUi(
                        scenes = List(Scene.MAX) { if (it < 2) filled(it) else null },
                        current = 0, pending = null, song = listOf(SongPart(0), SongPart(1), SongPart(0)), songIndex = -1,
                        playing = false, tempoBpm = 120.0,
                    ),
                    SessionActions(partIntent = { i, intent -> got += i to intent }),
                    arrangeOnly = true,
                )
            }
        }
        compose.onNodeWithTag("part_open_2").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("part_sheet").assertIsDisplayed()
        compose.onNodeWithTag("part_edit_all").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(listOf(2 to PartIntent.EditAll), got)
        assertTrue("the sheet stayed over the editor", compose.onAllNodes(androidx.compose.ui.test.hasTestTag("part_sheet")).fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun aPartPlayedOnceDoesNotOfferToEditTheOthers() {
        val ui = PartSheetUi(index = 1, title = "B", bars = 4, played = 1, first = false, energy = 3, songSize = 3)
        compose.setContent { PocketStudioTheme { PartSheetContent(ui, onIntent = {}, close = {}) } }
        compose.waitForIdle()
        assertTrue(compose.onAllNodes(hasText("Modifier :", substring = true)).fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodes(hasText("Jouée 1 fois", substring = true)).fetchSemanticsNodes().isEmpty())
        compose.onNodeWithTag("part_variation").assertIsDisplayed()
    }
}
