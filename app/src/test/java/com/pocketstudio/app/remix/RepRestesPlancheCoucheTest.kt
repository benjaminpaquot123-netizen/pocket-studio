package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.remix.WorkshopTestKit.BAR
import com.pocketstudio.app.remix.WorkshopTestKit.FRAMES
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.PieceUse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** V2-090 and V2-046 with the phone lying down: the sends, and « Mettre à jour aussi », are in view, no scroll. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w914dp-h411dp-land-xhdpi")
class RepRestesPlancheCoucheTest {
    @get:Rule
    val compose = createComposeRule()

    @get:Rule
    val tmp = TemporaryFolder()

    private fun seen(widthDp: Int, heightDp: Int, scale: Float, moved: Boolean) {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 3)
        val piece = board.store.pieces("a").first { it.start == 2 * BAR }
        listOf(PieceUse(PieceUse.PAD, pad = 4), PieceUse(PieceUse.TRACK, part = "Refrain"))
            .forEach { board.store.use("a", piece.stem, piece.start, piece.end, it) }
        assertTrue(board.store.retouch("a", piece.id))
        val model = CutModel("a", FRAMES, 120.0, 0.0, board.savedCuts("a", FRAMES), {}, mode = AutoCut.Selection, shelf = board.store, title = "Chanson A")
            .also { it.stem = VOCALS_STEM }
        compose.setContent { T1803Kit.Screen(board, model, heightDp, scale, widthDp) }
        compose.waitForIdle()
        if (moved) compose.runOnIdle { assertTrue(model.setSpanEdge(end = true, at = 5 * BAR)) }
        compose.waitForIdle()
        compose.onNodeWithTag("frame").captureRoboImage("build/rep-restes-planche/couche_${widthDp}x${heightDp}_${(scale * 100).toInt()}${if (moved) "_moved" else ""}.png")
        val tags = listOf("cut_wave", "cut_to_pads", "cut_to_track", "cut_to_live") + if (moved) listOf("cut_span_update") else emptyList()
        assertEquals("$widthDp x $heightDp at $scale", emptyList<String>(), tags.mapNotNull { T1803Kit.hidden(compose, it) })
    }

    @Test
    fun sendsAt100() = seen(914, 330, 1f, moved = false)

    @Test
    fun sendsAt100OnASmallPhone() = seen(640, 280, 1f, moved = false)

    @Test
    fun sendsAt130() = seen(740, 280, 1.3f, moved = false)

    @Test
    fun sendsInVeryLargeText() = seen(740, 280, 2f, moved = false)

    @Test
    fun updateAt100() = seen(914, 330, 1f, moved = true)

    @Test
    fun updateAt100OnASmallPhone() = seen(640, 280, 1f, moved = true)

    @Test
    fun updateAt130() = seen(740, 280, 1.3f, moved = true)

    @Test
    fun updateInVeryLargeText() = seen(740, 280, 2f, moved = true)
}
