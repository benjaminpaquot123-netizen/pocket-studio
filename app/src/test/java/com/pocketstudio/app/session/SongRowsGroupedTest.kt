package com.pocketstudio.app.session

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot COMPO-MODELE, C4: « La structure montre peu de parties, nommées clairement, dans l'ordre. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class SongRowsGroupedTest {
    @get:Rule val compose = createComposeRule()

    private val labels = listOf("Intro", "Groove", "Groove 2", "Drop", "Drop +")

    /** Intro, then the Groove's three pieces, the Drop's three (one mixed), the Intro again: 8 pieces, 4 parts. */
    private val song = listOf(
        SongPart(0, 2), SongPart(2, 1), SongPart(1, 2), SongPart(2, 1),
        SongPart(3, 2), SongPart(4, 1, from = mapOf(SongPart.DRUMS to 3)), SongPart(3, 1), SongPart(0, 2),
    )

    private fun show() = compose.setContent {
        PocketStudioTheme {
            SessionScreen(
                SessionScreenUi(
                    scenes = List(Scene.MAX) { if (it < labels.size) Scene(name = Scene.NAMES[it], label = labels[it], drums = DrumPattern()) else null },
                    current = 0, pending = null, song = song, songIndex = -1, playing = false, tempoBpm = 120.0,
                ),
                SessionActions(),
                arrangeOnly = true,
            )
        }
    }

    @Test
    fun piecesOfAPartAreOneRow() {
        show()
        // The Groove and the Drop each show one row; their pieces stay folded under it.
        compose.onNodeWithTag("song_section_open_1").performScrollTo().assertTextContains("Groove", substring = true)
        compose.onNodeWithTag("song_section_open_4").performScrollTo().assertTextContains("Drop", substring = true)
        for (piece in listOf(1, 2, 3, 4, 5, 6)) compose.onAllNodesWithTag("part_open_$piece").assertCountEquals(0)
        // The Intros stay rows of their own, in order around them.
        val y = listOf("part_0", "song_section_1", "song_section_4", "part_7").map {
            compose.onNodeWithTag(it).performScrollTo().fetchSemanticsNode().boundsInRoot.top
        }
        assertTrue("rows out of order: $y", y.zipWithNext().all { (a, b) -> a < b })
        // No obscure word.
        compose.onAllNodesWithText("mélange", substring = true).assertCountEquals(0)
    }

    @Test
    fun aTouchShowsThePieces() {
        show()
        compose.onNodeWithTag("song_section_open_4").performScrollTo().performClick()
        compose.waitForIdle()
        for (piece in listOf(4, 5, 6)) compose.onNodeWithTag("part_open_$piece").performScrollTo()
        // L27 (LOT-COMPO-MODELE-4): once opened, the mixed piece (and only it) says so.
        compose.onAllNodesWithText("mélange", substring = true).assertCountEquals(1)
    }
}
