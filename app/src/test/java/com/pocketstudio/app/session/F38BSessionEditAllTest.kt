package com.pocketstudio.app.session

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F38-B, DIALOG-39 (t9-24, a#40: « éditer les 3 parties ensemble », the sheet closed and no editor came):
 * « Quand je touche « Éditer toutes les parties », un éditeur s'ouvre sur les parties ensemble. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp")
class F38BSessionEditAllTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun editAllAsksForTheEditor() {
        val opened = mutableListOf<Int>()
        fun filled(i: Int) = Scene(name = Scene.NAMES[i], label = listOf("Refrain", "Couplet")[i], drums = DrumPattern(steps = 16).toggle(0, 0))
        compose.setContent {
            PocketStudioTheme {
                SessionScreen(
                    SessionScreenUi(
                        scenes = List(Scene.MAX) { if (it < 2) filled(it) else null }, current = 0, pending = null,
                        song = listOf(SongPart(0), SongPart(1), SongPart(0)), songIndex = -1, playing = false, tempoBpm = 120.0,
                    ),
                    SessionActions(openEditor = { opened += it }),
                    arrangeOnly = true,
                )
            }
        }
        compose.onNodeWithTag("part_open_2").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("part_edit_all").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(listOf(2), opened)
    }
}
