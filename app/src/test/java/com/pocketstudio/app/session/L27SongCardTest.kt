package com.pocketstudio.app.session

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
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

/** Lot L27 (SESSION): the song card's rows and its chords' strip. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class L27SongCardTest {
    @get:Rule val compose = createComposeRule()

    private val labels = listOf("Intro", "Groove", "Groove 2", "Drop", "Drop +")

    private fun ui(song: List<SongPart>, chords: List<Pair<String, List<String>>> = emptyList()) = SessionScreenUi(
        scenes = List(Scene.MAX) { if (it < labels.size) Scene(name = Scene.NAMES[it], label = labels[it], drums = DrumPattern()) else null },
        current = 0, pending = null, song = song, songIndex = -1, playing = false, tempoBpm = 120.0, chords = chords,
    )

    private fun show(ui: SessionScreenUi) = compose.setContent {
        PocketStudioTheme { SessionScreen(ui, SessionActions(), arrangeOnly = true) }
    }

    /** LOT-CAPTURES-3: « La bande d'accords compte les parties, pas les groupes. » */
    @Test
    fun theChordsStripCountsTheHiddenParts() {
        // 10 parts: 7 of their own, then three sharing their chords (one line): 8 lines, 6 shown.
        val same = listOf("Am", "F")
        val chords = (0 until 7).map { "P$it" to listOf("C$it") } + listOf("A" to same, "B" to same, "C" to same)
        // Hidden: the 7th part and the shared line's 3 parts: 4 parts (not 2 lines).
        show(ui(listOf(SongPart(0)), chords))
        compose.onAllNodesWithText("et 4 autres parties", substring = true).assertCountEquals(1)
    }

    /** LOT-CAPTURES-4: « Le titre de ligne fusionnée ne déborde pas (maxLines). » */
    @Test
    fun aMergedLineNameKeepsToTwoLines() {
        val same = listOf("Am", "F")
        val chords = (0 until 12).map { "${Scene.NAMES[it]} · Couplet très long numéro $it" to same }
        compose.setContent {
            PocketStudioTheme {
                androidx.compose.foundation.layout.Box(Modifier.width(200.dp)) {
                    SongChordsStrip(sameChordsTogether(chords), {})
                }
            }
        }
        val node = compose.onNodeWithTag("song_chords_part_name", useUnmergedTree = true).fetchSemanticsNode()
        val layouts = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        assertTrue("the merged name takes ${layouts.first().lineCount} lines", layouts.first().lineCount <= 2)
    }

    /** LOT-COMPO-MODELE-3: « Scènes identiques recopiées à la main regroupées. » */
    @Test
    fun theSamePartPutTwiceByHandIsOneRow() {
        // Intro, then the Groove put three times by hand (the same scene), then the Drop.
        show(ui(listOf(SongPart(0), SongPart(1), SongPart(1), SongPart(1), SongPart(3))))
        compose.onNodeWithTag("song_section_open_1").performScrollTo()
        for (piece in listOf(1, 2, 3)) compose.onAllNodesWithTag("part_open_$piece").assertCountEquals(0)
        compose.onNodeWithTag("part_open_0").performScrollTo()
        compose.onNodeWithTag("part_open_4").performScrollTo()
    }

    /** LOT-COMPO-MODELE-4: the second touch folds the pieces again. */
    @Test
    fun aSecondTouchFoldsThePieces() {
        show(ui(listOf(SongPart(0), SongPart(1), SongPart(2), SongPart(3))))
        compose.onNodeWithTag("song_section_open_1").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onAllNodesWithTag("part_open_2").assertCountEquals(1)
        compose.onNodeWithTag("song_section_open_1").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onAllNodesWithTag("part_open_1").assertCountEquals(0)
        compose.onAllNodesWithTag("part_open_2").assertCountEquals(0)
    }

    /** LOT-COMPO-MODELE-4: « Le repli suit la partie, pas son numéro. » */
    @Test
    fun theOpenedPartStaysOpenWhenAPartIsAddedBefore() {
        val state = mutableStateOf(ui(listOf(SongPart(0), SongPart(1), SongPart(2), SongPart(3))))
        compose.setContent { PocketStudioTheme { SessionScreen(state.value, SessionActions(), arrangeOnly = true) } }
        compose.onNodeWithTag("song_section_open_1").performScrollTo().performClick()
        compose.waitForIdle()
        // A Drop put in front: the Groove's pieces are now parts 2 and 3; they stay shown.
        state.value = ui(listOf(SongPart(3), SongPart(0), SongPart(1), SongPart(2), SongPart(3)))
        compose.waitForIdle()
        compose.onAllNodesWithTag("part_open_2").assertCountEquals(1)
        compose.onAllNodesWithTag("part_open_3").assertCountEquals(1)
    }

    /** LOT-COMPO-MODELE-4: « « mélange » montré » on the piece mixed from other parts. */
    @Test
    fun aMixedPieceSaysSo() {
        show(ui(listOf(SongPart(0), SongPart(3), SongPart(4, 1, from = mapOf(SongPart.DRUMS to 3)), SongPart(3))))
        compose.onNodeWithTag("song_section_open_1").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onAllNodesWithText("mélange", substring = true).assertCountEquals(1)
        // Only that piece says it.
        val said = compose.onAllNodesWithText("mélange", substring = true).fetchSemanticsNodes().single()
        val row = compose.onNodeWithTag("part_open_2").fetchSemanticsNode().boundsInRoot
        assertEquals(true, row.contains(said.boundsInRoot.center))
    }
}
