package com.pocketstudio.app.session

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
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
}
