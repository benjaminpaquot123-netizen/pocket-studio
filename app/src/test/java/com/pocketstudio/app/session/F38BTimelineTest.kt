package com.pocketstudio.app.session

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.geometry.Offset
import com.pocketstudio.app.ui.timelineRows
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.duplicateSongPart
import com.pocketstudio.model.renameScene
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F38-B, on the timeline: DIALOG-39 (« Quand je touche « Éditer toutes les parties », un éditeur s'ouvre sur les
 * parties ensemble. ») and TL-DUP (« Quand je duplique un bloc dans la frise du morceau, un message court me dit ce qui
 * a été copié »).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class F38BTimelineTest {
    @get:Rule val compose = createComposeRule()

    private fun start(parts: List<SongPart>, opened: MutableList<Pair<Int, String>> = mutableListOf()): () -> Project {
        var p by mutableStateOf(
            Project(drums = DrumPattern(steps = 16).toggle(0, 0)).sanitized().renameScene(0, "Refrain")
                .let { it.copy(song = parts).sanitized() },
        )
        compose.setContent {
            PocketStudioTheme {
                TimelineScreen(
                    TimelineUi(p, timelineRows(p)),
                    TimelineActions(
                        duplicatePart = { p = p.duplicateSongPart(it) },
                        partIntent = { i, intent -> p = intent.applyTo(p, i) },
                        openEditor = { part, key -> opened += part to key },
                    ),
                    embedded = true,
                )
            }
        }
        // A touch on the first part's flag (the ruler's top band) opens its sheet.
        compose.onNodeWithTag("timeline_ruler").performTouchInput { click(Offset(8f, 8f)) }
        compose.waitForIdle()
        return { p }
    }

    @Test
    fun editingAllPartsOpensTheEditor() {
        val opened = mutableListOf<Pair<Int, String>>()
        start(listOf(SongPart(0, 2), SongPart(0, 2)), opened)
        compose.onNodeWithTag("part_edit_all").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(listOf(0 to SongPart.DRUMS), opened)
    }

    @Test
    fun aCopyOnTheTimelineIsSaid() {
        val p = start(listOf(SongPart(0, 2)))
        compose.onNodeWithTag("part_duplicate_0").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(2, p().song.size)
        val said = compose.onNodeWithTag("tl_copy_said").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)
            ?.joinToString { it.text }.orEmpty()
        assertTrue(said, "Refrain" in said)
    }
}
