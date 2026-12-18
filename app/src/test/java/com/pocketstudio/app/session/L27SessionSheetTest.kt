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
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.renameScene
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot L27, LOT-SESSION-SYNTH-3: « La fiche d'une partie dans Session connaît le morceau (mêmes infos que dans la chronologie). » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class L27SessionSheetTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun aTouchThatChangesNothingIsNotSaidDone() {
        var p by mutableStateOf(
            Project(drums = DrumPattern(steps = 32)).sanitized().renameScene(0, "Intro").copySceneTo(1).renameScene(1, "Drop")
                .let { it.copy(song = listOf(SongPart(0, 2), SongPart(1, 2))).sanitized() },
        )
        compose.setContent {
            PocketStudioTheme {
                SessionScreen(
                    SessionScreenUi(
                        scenes = List(Scene.MAX) { p.allScenes.getOrNull(it) }, current = 0, pending = null, song = p.song, songIndex = -1, playing = false, tempoBpm = 120.0,
                        sheetOf = { partSheetUi(p, it) }, project = { p },
                    ),
                    SessionActions(partIntent = { i, intent -> p = intent.applyTo(p, i) }),
                    arrangeOnly = true,
                )
            }
        }
        compose.onNodeWithTag("part_open_0").performScrollTo().performClick()
        compose.waitForIdle()
        // The energy the part already has: nothing changes, so the sheet does not say « Fait ».
        val now = partSheetUi(p, 0)!!.energy
        compose.onNodeWithTag("part_energy_$now").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onAllNodesWithTag("part_sheet_done").assertCountEquals(0)
    }
}
