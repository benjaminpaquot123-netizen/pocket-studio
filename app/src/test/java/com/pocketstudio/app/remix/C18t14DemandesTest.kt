package com.pocketstudio.app.remix

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.app.remix.WorkshopTestKit.BAR
import com.pocketstudio.app.remix.WorkshopTestKit.FRAMES
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.SongCuts
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-14 (V1-035): the workshop opened for a song shows its pieces, 1, 2, 3, and not the other songs'. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18t14DemandesTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun theWorkshopOpenedForASongShowsItsPiecesOnlyInOrder() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 4)
        // Song B is cut into three phrases. Not covered here: « Un bout », that the cut screen places by itself before
        // (CutModel.ensureSpan, not a file of this lot), comes to the workshop too (docs/audits/ultra/c18t-14-rapport.md).
        val model = CutModel(
            "b", FRAMES, 120.0, 0.0, SongCuts("b", emptyList()),
            mode = AutoCut.Phrases, shelf = board.store, title = "Chanson B",
        )
        model.stem = VOCALS_STEM
        model.applyAuto(AutoCut.Phrases, 0L, FRAMES, listOf(0L until 2 * BAR, 2 * BAR until 4 * BAR, 4 * BAR until FRAMES))
        // Song A is cut again after B: it is the last one, B is the one asked for.
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 5)
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, emptyList(), onClose = {}, first = "b") } }
        compose.waitForIdle()
        val seen = compose.onAllNodes(SemanticsMatcher("a piece") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("workshop_tile_") == true })
            .fetchSemanticsNodes().sortedWith(compareBy({ it.boundsInRoot.top }, { it.boundsInRoot.left }))
            .map { it.config[SemanticsProperties.TestTag].removePrefix("workshop_tile_") }
        val asked = board.store.pieces("b").sortedBy { it.start }
        assertEquals("pieces of B: ${asked.map { it.name }}", 3, asked.size)
        assertEquals(asked.map { it.id }, seen)
    }
}
