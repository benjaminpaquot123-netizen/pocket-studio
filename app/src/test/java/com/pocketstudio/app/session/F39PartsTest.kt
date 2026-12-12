package com.pocketstudio.app.session

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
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

/** Lot F39 (Morceau, parties): DIALOG-62, SEA-10, SEA-11. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp")
class F39PartsTest {
    @get:Rule val compose = createComposeRule()

    private fun song(vararg parts: SongPart): Project {
        val drums = DrumPattern(steps = 16).toggle(0, 0)
        val scenes = listOf(Scene("A", drums, label = "Intro"), Scene("B", drums, label = "Couplet"), Scene("C", drums, label = "Refrain"))
        return Project(drums = drums, scenes = scenes, song = parts.toList()).sanitized()
    }

    private fun show(p: Project) = compose.setContent {
        PocketStudioTheme {
            SessionScreen(
                SessionScreenUi(
                    scenes = List(Scene.MAX) { p.allScenes.getOrNull(it) }, current = 0, pending = null, song = p.song, songIndex = -1, playing = false, tempoBpm = 120.0,
                    sheetOf = { partSheetUi(p, it) }, project = { p },
                ),
                SessionActions(),
                arrangeOnly = true,
            )
        }
    }

    private fun text(tag: String): String =
        compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()

    /** DIALOG-62: « Quand je renomme une partie qui revient plusieurs fois, l'appli me prévient que toutes ses occurrences changent. » */
    @Test
    fun renamingAPartPlayedThreeTimesSaysEveryPlaceChanges() {
        compose.setContent { PocketStudioTheme { RenameSceneFields("Refrain", played = 3) {} } }
        val said = text("scene_name_everywhere")
        assertTrue(said, said.contains("3"))
    }

    /** A part played once: no warning. */
    @Test
    fun renamingAPartPlayedOnceSaysNothingMore() {
        compose.setContent { PocketStudioTheme { RenameSceneFields("Refrain", played = 1) {} } }
        assertEquals(0, compose.onAllNodesWithTagCount("scene_name_everywhere"))
    }

    private fun androidx.compose.ui.test.junit4.ComposeContentTestRule.onAllNodesWithTagCount(tag: String) =
        onAllNodes(androidx.compose.ui.test.hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().size

    /** SEA-10: « Quand j'ouvre la structure, je vois intro, couplet et refrain d'un coup d'œil. » */
    @Test
    fun theStructureShowsItsPlanAtAGlance() {
        val p = song(
            SongPart(0, 1), SongPart(1, 2), SongPart(2, 2), SongPart(1, 2), SongPart(2, 2),
            SongPart(1, 2), SongPart(2, 4), SongPart(0, 1),
        )
        show(p)
        val node = compose.onNodeWithTag("song_outline", useUnmergedTree = true).assertIsDisplayed().fetchSemanticsNode()
        val said = text("song_outline")
        listOf("Intro", "Couplet", "Refrain").forEach { assertTrue("$it in « $said »", said.contains(it)) }
        val screen = compose.onNodeWithTag("session").fetchSemanticsNode().boundsInRoot
        assertTrue("in the first screen: ${node.boundsInRoot} in $screen", node.boundsInRoot.bottom <= 640 * 1f + screen.top)
    }

    /** SEA-11: « Quand « une fois de plus » est grisé, une phrase me dit pourquoi. » */
    @Test
    fun aGreyedOnceMoreSaysWhy() {
        show(song(SongPart(0, SongPart.MAX_REPEATS), SongPart(1, 2)))
        compose.onAllNodesWithContentDescription("Une fois de plus").onFirst().assertIsNotEnabled()
        val said = text("song_repeats_max")
        assertTrue(said, said.contains("${SongPart.MAX_REPEATS}"))
    }

    /** Nothing at its most: no sentence about it. */
    @Test
    fun noPartAtItsMostSaysNothingMore() {
        show(song(SongPart(0, 2), SongPart(1, 2)))
        assertEquals(0, compose.onAllNodesWithTagCount("song_repeats_max"))
    }

    @Test
    fun theOutlineFoldsRunsOfTheSameName() {
        assertEquals("Intro → Couplet ×2 → Refrain", songOutlineWords(listOf("Intro", "Couplet", "Couplet", "Refrain")))
    }
}
