package com.pocketstudio.app.session

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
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
 * Lot F38, DIALOG-38 (tour 4, seat D b: « Duplica » added a part and only an old toast showed, over the button):
 * « Quand je duplique une partie, un message parle de cette copie (et dit si elle est liée), sans toast périmé qui
 * cache le bouton. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class F38CopySaidTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun aCopyIsNamedAndSaidLinked() {
        var p by mutableStateOf(
            Project(drums = DrumPattern(steps = 16).toggle(0, 0)).sanitized().renameScene(0, "Refrain")
                .let { it.copy(song = listOf(SongPart(0, 2))).sanitized() },
        )
        compose.setContent {
            PocketStudioTheme {
                SessionScreen(
                    SessionScreenUi(
                        scenes = List(Scene.MAX) { p.allScenes.getOrNull(it) }, current = 0, pending = null, song = p.song, songIndex = -1, playing = false, tempoBpm = 120.0,
                        sheetOf = { partSheetUi(p, it) }, project = { p },
                    ),
                    SessionActions(partIntent = { i, intent -> p = intent.applyTo(p, i) }, duplicatePart = { p = p.duplicateSongPart(it) }),
                    arrangeOnly = true,
                )
            }
        }
        compose.onNodeWithTag("part_open_0").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("part_duplicate_0").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(2, p.song.size)
        val said = compose.onNodeWithTag("part_copy_said").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)
            ?.joinToString { it.text }.orEmpty()
        assertTrue(said, "Refrain" in said)
        assertTrue(said, "liée" in said)
        // The song changes on: a part removed, then another one added (not a copy): the old message stays gone.
        p = p.copy(song = p.song.dropLast(1)).sanitized()
        compose.waitForIdle()
        p = p.copy(song = p.song + SongPart(0, 4)).sanitized()
        compose.waitForIdle()
        compose.onAllNodesWithTag("part_copy_said").assertCountEquals(0)
    }
}
