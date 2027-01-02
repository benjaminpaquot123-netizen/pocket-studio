package com.pocketstudio.app.live

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18T-51: the scrim of a cell menu says « Fermer ». */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t51ScrimTest {
    @get:Rule
    val compose = createComposeRule()

    /** TalkBack: the scrim that closes a full cell's menu says so, as the empty cell's does. */
    @Test
    fun theFullCellMenusScrimIsSaid() {
        compose.setContent { PocketStudioTheme { FullCellMenu("Batterie", LiveCell(SongPart.DRUMS, 0), {}, {}) } }
        val said = compose.onNodeWithTag("live_full_cell_scrim").fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription)
        assertEquals(listOf("Fermer"), said)
    }

    /** Witness: the empty cell's. */
    @Test
    fun theEmptyCellMenusScrimIsSaid() {
        compose.setContent { PocketStudioTheme { EmptyCellMenu("Batterie", LiveCell(SongPart.DRUMS, 0), {}, {}, {}, {}) } }
        assertEquals(listOf("Fermer"), compose.onNodeWithTag("live_cell_scrim").fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription))
    }
}
