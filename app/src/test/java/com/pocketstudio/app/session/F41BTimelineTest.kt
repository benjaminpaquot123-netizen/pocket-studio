package com.pocketstudio.app.session

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.ui.timelineRows
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.insertSongPart
import com.pocketstudio.model.renameScene
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot F41-B on the timeline: SEA-50 and SEA-51. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class F41BTimelineTest {
    @get:Rule val compose = createComposeRule()

    private fun start(parts: List<SongPart>): () -> Project {
        var p by mutableStateOf(
            Project(drums = DrumPattern(steps = 16).toggle(0, 0)).sanitized().renameScene(0, "Refrain")
                .let { it.copy(song = parts).sanitized() },
        )
        compose.setContent {
            PocketStudioTheme {
                TimelineScreen(
                    TimelineUi(p, timelineRows(p)),
                    TimelineActions(
                        renameScene = { s, l -> p = p.renameScene(s, l) },
                        insertPart = { at, scene -> p = p.insertSongPart(at, scene) },
                        partIntent = { i, intent -> p = intent.applyTo(p, i) },
                    ),
                    embedded = true,
                )
            }
        }
        compose.waitForIdle()
        return { p }
    }

    private fun text(tag: String): String =
        compose.onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)?.joinToString(" | ") { it.text }.orEmpty()

    /**
     * SEA-50: « Quand je fais un appui long sur une partie de la Timeline, j'ai la même fiche que dans Parties, avec
     * Renommer, et « Insérer après » grisé dit pourquoi. » A long press on the grid, then « Énergie, longueur, plus… ».
     */
    @Test
    fun aLongPressOnAPartGivesTheMorceauSheetWithRenameAndInsert() {
        val p = start(listOf(SongPart(0, 2), SongPart(0, 2)))
        compose.onNodeWithTag("timeline_grid").performTouchInput { longClick(Offset(20f, 20f)) }
        compose.waitForIdle()
        compose.onNodeWithTag("tl_part_sheet").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("part_rename_0").performScrollTo().assertIsEnabled()
        compose.onNodeWithTag("part_insert_0").performScrollTo().assertIsEnabled().performClick()
        compose.waitForIdle()
        // The picker of parts: the first one goes after part 1.
        compose.onNodeWithTag("tl_pick_0").performClick()
        compose.waitForIdle()
        assertEquals(3, p().song.size)
    }

    /** SEA-50: on a full song, the flag's sheet says why « Insérer après » is greyed. */
    @Test
    fun aGreyedInsertSaysWhyOnTheTimeline() {
        start(List(SongPart.MAX_PARTS) { SongPart(0) })
        compose.onNodeWithTag("timeline_ruler").performTouchInput { click(Offset(2f, 8f)) }
        compose.waitForIdle()
        val why = text("part_greyed_why_0")
        assertTrue("no reason under the greyed buttons: $why", why.contains("${SongPart.MAX_PARTS} parties"))
    }

    /** SEA-51: « Quand je touche « Voir tout le morceau », tout le morceau tient à l'écran jusqu'à la dernière mesure. » */
    @Test
    fun aLongSongFitsOnAPhone() {
        start(List(25) { SongPart(0, 4) })
        compose.onNodeWithTag("timeline_fit").performClick()
        compose.mainClock.advanceTimeBy(1000)
        compose.onNodeWithTag("timeline_fit").assertIsSelected()
    }

    /** SEA-51: zoomed out, a flag falls back to its shorter names (pure: the choices, longest first). */
    @Test
    fun aFlagFallsBackToShorterNames() {
        assertEquals(listOf("A · Refrain ×4", "A · Refrain", "Refrain", "A"), flagTitleChoices("A · Refrain ×4"))
        assertEquals(listOf("B"), flagTitleChoices("B"))
        assertEquals(listOf("C · Drop ≈", "C · Drop", "Drop", "C"), flagTitleChoices("C · Drop ≈"))
    }
}
