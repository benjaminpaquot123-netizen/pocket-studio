package com.pocketstudio.app.session

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot F40 (Morceau 4): SEA-15, SEA-17, SEA-20, SEA-23. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp")
class F40SongTest {
    @get:Rule val compose = createComposeRule()

    private fun song(vararg parts: SongPart): Project {
        val drums = DrumPattern(steps = 16).toggle(0, 0)
        val scenes = listOf(Scene("A", drums, label = "Intro"), Scene("B", drums, label = "Couplet"), Scene("C", drums, label = "Refrain"))
        return Project(drums = drums, scenes = scenes, song = parts.toList()).sanitized()
    }

    private fun text(tag: String): String =
        compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()

    private fun count(matcher: androidx.compose.ui.test.SemanticsMatcher) =
        compose.onAllNodes(matcher, useUnmergedTree = true).fetchSemanticsNodes().size

    /**
     * SEA-20: « Quand une partie est jouée une fois, la liste et sa fiche disent le même nombre de lectures. »
     * The intro played once at the start and once at the end: its row says « 1 mes. », its sheet said « 1 mes. · jouée 2 fois ».
     */
    @Test
    fun aPartPlayedOnceHereSaysTheSameLengthInTheListAndItsSheet() {
        val p = song(SongPart(0, 1), SongPart(1, 2), SongPart(0, 1))
        val ui = partSheetUi(p, 0)!!
        compose.setContent { PocketStudioTheme { PartSheetContent(ui, onIntent = {}, close = {}) } }
        assertEquals(partLengthWords(p.song[0], ui.bars), text("part_sheet_length"))
        assertEquals("no « jouée N fois » beside a part played once here", 0, count(hasText("jouée", substring = true, ignoreCase = true)))
    }

    /** SEA-20: a part repeated twice says « × 2 » in the list and in its sheet. */
    @Test
    fun aRepeatedPartSaysItsRepeatsInItsSheetAsInTheList() {
        val p = song(SongPart(0, 1), SongPart(1, 2), SongPart(0, 1))
        val ui = partSheetUi(p, 1)!!
        compose.setContent { PocketStudioTheme { PartSheetContent(ui, onIntent = {}, close = {}) } }
        assertEquals(partLengthWords(p.song[1], ui.bars), text("part_sheet_length"))
    }

    private fun showList(p: Project, songIndex: Int, step: Int, upcoming: Int = -1) = compose.setContent {
        PocketStudioTheme {
            SessionScreen(
                SessionScreenUi(
                    scenes = List(Scene.MAX) { p.allScenes.getOrNull(it) }, current = 0, pending = null, song = p.song, songIndex = songIndex, playing = true, tempoBpm = 120.0,
                    upcoming = upcoming, songStep = { step }, sheetOf = { partSheetUi(p, it) }, project = { p },
                ),
                SessionActions(),
                arrangeOnly = true,
            )
        }
    }

    private fun rowSays(i: Int): String =
        compose.onNodeWithTag("part_open_$i").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty()

    /**
     * SEA-23: « Quand le morceau joue, l'étiquette « en lecture » suit la partie qui joue vraiment. »
     * The song position (« mes. 6 / 7 » in the top bar) is in the 4th part while the part said playing stayed the 2nd.
     */
    @Test
    fun thePlayingLabelFollowsTheSongPosition() {
        val p = song(SongPart(0, 1), SongPart(1, 2), SongPart(2, 2), SongPart(1, 2))
        // Starts: 0, 16, 48, 80 (one bar of 16 steps a time); step 85 is in the 4th part.
        showList(p, songIndex = 1, step = 85, upcoming = 2)
        val playing = com.pocketstudio.model.i18n.tr("joue")
        assertTrue("the 4th part plays: ${rowSays(3)}", rowSays(3).contains(playing))
        assertTrue("the 2nd part no longer plays: ${rowSays(1)}", !rowSays(1).contains(playing))
        assertTrue("the 3rd part is over, not next: ${rowSays(2)}", !rowSays(2).contains(com.pocketstudio.model.i18n.tr("ensuite")))
    }

    /** SEA-23: the song position and the part said playing agree: nothing changes. */
    @Test
    fun thePlayingLabelStaysWhenThePositionAgrees() {
        val p = song(SongPart(0, 1), SongPart(1, 2), SongPart(2, 2), SongPart(1, 2))
        showList(p, songIndex = 1, step = 20, upcoming = 2)
        val playing = com.pocketstudio.model.i18n.tr("joue")
        assertTrue(rowSays(1), rowSays(1).contains(playing))
        assertTrue(rowSays(2), rowSays(2).contains(com.pocketstudio.model.i18n.tr("ensuite")))
    }

    /**
     * SEA-15: « Quand je touche le « + » à côté d'une partie, je comprends qu'il ajoute une répétition. »
     * − and + stood alone beside the part: nothing said what they count. The count sits between them, and changes with +.
     */
    @Test
    fun theRepeatsCountSitsBetweenMinusAndPlus() {
        val p = song(SongPart(0, 1), SongPart(1, 2))
        showList(p, songIndex = -1, step = -1)
        assertEquals("×\u00A01", text("part_repeats_0"))
        assertEquals("×\u00A02", text("part_repeats_1"))
    }

    /**
     * SEA-17: « Quand je touche la flèche d'une carte, elle s'ouvre et sa flèche montre l'état ouvert. »
     * The arrow of a part made of pieces was a picture: a touch on it did nothing.
     */
    @Test
    fun theArrowOfAPartMadeOfPiecesOpensItAndSaysItIsOpen() {
        val p = song(SongPart(0), SongPart(1), SongPart(1), SongPart(1), SongPart(2))
        showList(p, songIndex = -1, step = -1)
        compose.onAllNodesWithTag("part_open_2").assertCountEquals(0)
        compose.onNodeWithTag("song_section_arrow_1").performScrollTo().assertContentDescriptionEquals(com.pocketstudio.model.i18n.tr("Voir les bouts")).performClick()
        compose.waitForIdle()
        compose.onAllNodesWithTag("part_open_2").assertCountEquals(1)
        compose.onNodeWithTag("song_section_arrow_1").assertContentDescriptionEquals(com.pocketstudio.model.i18n.tr("Cacher les bouts"))
    }
}
