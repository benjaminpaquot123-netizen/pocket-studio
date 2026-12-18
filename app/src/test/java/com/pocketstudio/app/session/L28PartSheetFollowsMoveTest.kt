package com.pocketstudio.app.session

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot L28:
 * - gêne 5 (acidcore) « Monter » / « Descendre » keep the part's sheet open: a part moved up three places takes three
 *   touches, not three menus;
 * - REV-86 after a move, the sheet (the part's ⋮) follows its part to its new row.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp")
class L28PartSheetFollowsMoveTest {
    @get:Rule val compose = createComposeRule()

    private var scenes = emptyList<Int>()

    private fun show() {
        compose.setContent {
            var song by remember { mutableStateOf(listOf(SongPart(0), SongPart(1), SongPart(2))) }
            scenes = song.map { it.scene }
            PocketStudioTheme {
                SessionScreen(
                    SessionScreenUi(
                        scenes = List(Scene.MAX) { if (it < 3) filled(it) else null },
                        current = 0, pending = null, song = song, songIndex = -1, playing = false, tempoBpm = 120.0,
                    ),
                    SessionActions(
                        movePart = { from, to -> song = song.toMutableList().apply { add(to, removeAt(from)) } },
                    ),
                    arrangeOnly = true,
                )
            }
        }
        compose.waitForIdle()
    }

    private fun filled(i: Int) =
        Scene(name = Scene.NAMES[i], label = listOf("Intro", "Couplet", "Refrain")[i], drums = DrumPattern(steps = 16).toggle(0, 0))

    @Test
    fun movingAPartUpKeepsItsSheetOpenOnIt() {
        show()
        compose.onNodeWithTag("part_open_2").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("part_sheet_title").assertTextContains("Partie 3", substring = true)
        compose.onNodeWithTag("part_up_2").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(listOf(0, 2, 1), scenes)
        compose.onNodeWithTag("part_sheet").assertIsDisplayed()
        compose.onNodeWithTag("part_sheet_title").assertTextContains("Partie 2", substring = true)
        compose.onNodeWithTag("part_sheet_title").assertTextContains("Refrain", substring = true)
        // Once more: the same sheet, the part one place up again.
        compose.onNodeWithTag("part_up_1").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(listOf(2, 0, 1), scenes)
        compose.onNodeWithTag("part_sheet_title").assertTextContains("Partie 1", substring = true)
    }

    @Test
    fun movingAPartDownKeepsItsSheetOpenOnIt() {
        show()
        compose.onNodeWithTag("part_open_0").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("part_down_0").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(listOf(1, 0, 2), scenes)
        compose.onNodeWithTag("part_sheet_title").assertTextContains("Partie 2", substring = true)
        compose.onNodeWithTag("part_sheet_title").assertTextContains("Intro", substring = true)
    }
}
