package com.pocketstudio.app.session

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.renameScene
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F38, CMA-84 (tour 3, seat D b, phone lying down in Turkish): « En paysage, l'écran du projet utilise toute la
 * place et « Enregistrer » est visible. » The song screen's own part: lying down it takes the whole width in two
 * columns, and the tracks (with their record button) show at the top of the right one, without scrolling.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w800dp-h360dp-land-hdpi")
class F38LandscapeTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun lyingDownTheSongScreenUsesTheWholeWidth() {
        val p = Project(drums = DrumPattern(steps = 16).toggle(0, 0)).sanitized().renameScene(0, "Refrain")
            .let { it.copy(song = listOf(SongPart(0, 2), SongPart(0, 2), SongPart(0, 4))).sanitized() }
        compose.setContent {
            PocketStudioTheme {
                SessionScreen(
                    SessionScreenUi(
                        scenes = List(Scene.MAX) { p.allScenes.getOrNull(it) }, current = 0, pending = null, song = p.song, songIndex = -1, playing = false, tempoBpm = 120.0,
                        sheetOf = { partSheetUi(p, it) }, project = { p },
                    ),
                    SessionActions(),
                    simple = true,
                    tracks = { Button(onClick = {}, modifier = Modifier.testTag("f38_record")) { Text("Enregistrer") } },
                )
            }
        }
        val screen = compose.onNodeWithTag("session").fetchSemanticsNode().boundsInRoot
        val record = compose.onNodeWithTag("f38_record").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val song = compose.onNodeWithTag("song_help").fetchSemanticsNode().boundsInRoot
        assertTrue("whole width: $screen", screen.width >= 800 * 1.5f - 1)
        assertTrue("two columns: song $song, record $record", record.left > screen.center.x && song.right <= screen.center.x + 1)
        assertTrue("record in view: $record in $screen", record.bottom <= screen.bottom)
    }
}
