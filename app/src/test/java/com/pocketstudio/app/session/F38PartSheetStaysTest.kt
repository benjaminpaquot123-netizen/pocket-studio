package com.pocketstudio.app.session

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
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
import com.pocketstudio.model.renameScene
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F38, SEA-08 (tour 3, seat E a in Italian: « Solo questa » then « 4 · a tutta » from a folded part's ⋮ closed its
 * sheet): « Quand je choisis une portée dans la feuille d'une partie, la feuille reste ouverte pour que je choisisse
 * l'action ou la longueur. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class F38PartSheetStaysTest {
    @get:Rule val compose = createComposeRule()

    private var p by mutableStateOf(Project())

    /** « Intro » played twice in a row: one folded row with its ⋮. */
    private fun show() {
        p = Project(drums = DrumPattern(steps = 16).toggle(0, 0).toggle(0, 8)).sanitized().renameScene(0, "Intro")
            .let { it.copy(song = listOf(SongPart(0, 2), SongPart(0, 2))).sanitized() }
        compose.setContent {
            PocketStudioTheme {
                SessionScreen(
                    SessionScreenUi(
                        scenes = List(Scene.MAX) { p.allScenes.getOrNull(it) }, current = p.scene, pending = null, song = p.song,
                        songIndex = -1, playing = false, tempoBpm = 120.0, sheetOf = { partSheetUi(p, it) }, project = { p },
                    ),
                    SessionActions(partIntent = { i, intent -> p = intent.applyTo(p, i) }),
                    arrangeOnly = true,
                )
            }
        }
        compose.onNodeWithTag("part_menu_0").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onAllNodesWithTag("part_sheet").assertCountEquals(1)
    }

    @Test
    fun thisOneOnlyKeepsTheSheetOpen() {
        show()
        val before = p
        compose.onNodeWithTag("part_variation").performScrollTo().performClick()
        compose.waitForIdle()
        assertNotEquals("the variation was not made", before, p)
        compose.onAllNodesWithTag("part_sheet").assertCountEquals(1)
        compose.onNodeWithTag("part_longer").performScrollTo()
    }

    @Test
    fun fullEnergyKeepsTheSheetOpen() {
        show()
        val before = p
        compose.onNodeWithTag("part_energy_4").performScrollTo().performClick()
        compose.waitForIdle()
        assertNotEquals("the energy did not change", before, p)
        compose.onAllNodesWithTag("part_sheet").assertCountEquals(1)
        compose.onNodeWithTag("part_longer").performScrollTo()
    }
}
