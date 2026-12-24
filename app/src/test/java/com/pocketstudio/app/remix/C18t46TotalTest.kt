package com.pocketstudio.app.remix

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18T-46, from CHERCHE-18: where « Un bout » is first placed, and the length told of the pieces ticked. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18t46TotalTest {
    @get:Rule val compose = createComposeRule()


    private class Board : StemBoardActions by NoStemBoardActions {
        override val state = MutableStateFlow(StemBoardState())
    }

    private fun total(frames: Long): String {
        val cuts = SongCuts("song", listOf(StemCuts(VOCALS_STEM, listOf(CutPiece(0, frames)), chosen = listOf(0), auto = "Attacks")))
        val model = CutModel("song", BoardTestKit.FRAMES, 120.0, 0.0, cuts, mode = AutoCut.Attacks)
        compose.setContent { PocketStudioTheme { CutScreen(BoardTestKit.ui(), Board(), onClose = {}, model = model) } }
        compose.waitForIdle()
        return compose.onNodeWithTag("cut_chosen").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString { it.text }
    }

    @Test
    fun aLongPieceTickedTellsItsLength() = assertTrue(total(192_000L).contains("0:04"))

    @Test
    fun aShortPieceTickedDoesNotTellNothing() {
        val said = total(19_200L)
        assertFalse(said, Regex("0:00(?!\\.[1-9])").containsMatchIn(said))
    }
}
