package com.pocketstudio.app.session

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.renameScene
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot D, D3 (BenStudio Test v23, « La fiche de partie dit Fait »): « Après Variation, Remplissage ou Break, la fiche
 * de la partie reste ouverte et affiche la phrase « Fait » au moins 2 s. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class LotDPartSheetSaysDoneTest {
    @get:Rule val compose = createComposeRule()

    private var p by mutableStateOf(Project())

    private fun show(song: List<SongPart> = listOf(SongPart(0, 2), SongPart(1, 2))) {
        // By default two parts of their own (each its own row, the sheet held by the screen): a fill or a break adds a part.
        p = Project(drums = DrumPattern(steps = 16).toggle(0, 0).toggle(0, 8)).sanitized().copySceneTo(1)
            .renameScene(0, "Intro").renameScene(1, "Refrain")
            .let { it.copy(song = song).sanitized() }
        compose.setContent {
            PocketStudioTheme {
                SessionScreen(
                    SessionScreenUi(
                        scenes = List(Scene.MAX) { p.allScenes.getOrNull(it) }, current = p.scene, pending = null, song = p.song,
                        songIndex = -1, playing = false, tempoBpm = 120.0, sheetOf = { partSheetUi(p, it) }, project = { p },
                    ),
                    SessionActions(
                        partIntent = { i, intent -> p = intent.applyTo(p, i) },
                        movePart = { from, to -> p = p.copy(song = p.song.toMutableList().apply { add(to, removeAt(from)) }) },
                    ),
                    arrangeOnly = true,
                )
            }
        }
        compose.onNodeWithTag("part_menu_0").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onAllNodesWithTag("part_sheet").assertCountEquals(1)
    }

    private fun touchSaysDone(tag: String, song: List<SongPart>? = null) {
        if (song == null) show() else show(song)
        val before = p
        compose.onNodeWithTag(tag).performScrollTo().performClick()
        compose.waitForIdle()
        assertNotEquals("$tag changed nothing", before, p)
        compose.onAllNodesWithTag("part_sheet").assertCountEquals(1)
        compose.onNodeWithTag("part_sheet_done").assertTextContains("Fait", substring = true)
        // At least 2 s later it is still said.
        compose.mainClock.advanceTimeBy(2_500)
        compose.waitForIdle()
        compose.onNodeWithTag("part_sheet_done").assertTextContains("Fait", substring = true)
    }

    @Test fun variationSaysDone() = touchSaysDone("part_variation")

    @Test fun fillSaysDone() = touchSaysDone("part_fill")

    @Test fun breakSaysDone() = touchSaysDone("part_break_4")

    /** Review: a « Fait » belongs to its touch; moving the part away and back does not say it again. */
    @Test
    fun doneIsNotSaidAgainAfterAMoveAwayAndBack() {
        touchSaysDone("part_fill")
        compose.onNodeWithTag("part_down_0").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("part_up_1").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onAllNodesWithTag("part_sheet").assertCountEquals(1)
        compose.onAllNodesWithTag("part_sheet_done").assertCountEquals(0)
    }

    // Lot D, SectionRow: the same sentence seen from a folded row (two pieces of one part, its ⋮ opens the first's sheet).
    private val folded = listOf(SongPart(0, 2), SongPart(0, 2), SongPart(1, 2))

    @Test fun foldedVariationSaysDone() = touchSaysDone("part_variation", folded)

    @Test fun foldedFillSaysDone() = touchSaysDone("part_fill", folded)

    @Test fun foldedBreakSaysDone() = touchSaysDone("part_break_4", folded)
}
