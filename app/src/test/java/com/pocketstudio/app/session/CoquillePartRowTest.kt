package com.pocketstudio.app.session

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.ui.barsShort
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot COQUILLE-1: V26-19 (what « + » counts beside a part of its own length) and T12-29 (a new part's name). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class CoquillePartRowTest {
    @get:Rule val compose = createComposeRule()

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

    private fun rowSays(i: Int): String =
        compose.onNodeWithTag("part_open_$i").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty()

    /**
     * V26-19: « Quand je touche le « + » à côté d'une partie, je comprends qu'il ajoute une répétition (« ×N » visible),
     * ou il ajoute une partie. » A Drop, Break or Montée (a part of its own length) had − and + with nothing between:
     * the count of its bars sits there now, as « × 2 » does for a repeated part (F40SongTest keeps that one).
     */
    @Test
    fun aPartOfItsOwnLengthShowsWhatPlusCounts() {
        val drums = DrumPattern(steps = 16).toggle(0, 0)
        val p = Project(drums = drums, scenes = listOf(Scene("A", drums, label = "Drop"), Scene("B", drums, label = "Couplet")), song = listOf(SongPart(scene = 0, repeats = 1, bars = 4), SongPart(1, 2))).sanitized()
        show(p)
        assertEquals(barsShort(4).replace(' ', ' '), text("part_bars_0"))
        assertEquals("× 2", text("part_repeats_1"))
    }

    /** T12-29: « Une nouvelle partie porte un nom lisible. » A new part (its brick unnamed) read only « N ». */
    @Test
    fun anUnnamedPartReadsAName() {
        val drums = DrumPattern(steps = 16).toggle(0, 0)
        val scenes = List(14) { Scene(Scene.NAMES[it], if (it == 0 || it == 13) drums else DrumPattern(steps = 16), label = if (it == 0) "Intro" else "") }
        val p = Project(drums = drums, scenes = scenes, song = listOf(SongPart(0, 1), SongPart(13, 1))).sanitized()
        show(p)
        val says = rowSays(1)
        assertTrue("the new part reads more than a letter: « $says »", says.contains(tr("Partie %d", 14)))
        assertTrue("a named part keeps its name: « ${rowSays(0)} »", rowSays(0).contains("Intro") && !rowSays(0).contains(tr("Partie %d", 1)))
    }
}
