package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * C11 « ▶ le morceau joue depuis le début. » and C12 « ▶ cette partie dit qu'elle boucle. » (tour 13, compo simple,
 * screens 105 and 109). The strip's side: stopped, it says ▶ starts at the song's first bar; a part playing in a loop
 * says « en boucle » in words, not only with a small icon.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h740dp-port-xxhdpi")
class PlaySongFromStartTest {
    @get:Rule
    val compose = createComposeRule()

    private val song = Project(
        scenes = listOf(Scene("A", label = "Intro"), Scene("B", label = "Drop")),
        song = listOf(SongPart(scene = 0), SongPart(scene = 1)),
    )

    @Test
    fun stoppedTheSongStartsAtItsFirstBar() {
        val pos = playPosition(song, playing = false, songIndex = -1, bar = -1, playFrom = 0, loopPart = false)!!
        assertEquals(1, pos.bar)
        assertEquals("Intro", pos.name)
        assertFalse(pos.loop)
    }

    @Test
    fun aPartPlayingInALoopSaysItInWords() {
        val pos = playPosition(song.copy(scene = 1), playing = true, songIndex = -1, bar = 2, playFrom = 0, loopPart = false)!!
        assertTrue(pos.loop)
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.width(360.dp)) {
                    PlayStrip(PlayStripUi(120.0, hasSong = true, loopPart = false, playing = true, position = { pos }, loopChip = false), PlayStripActions())
                }
            }
        }
        compose.onNodeWithText("en boucle", substring = true, useUnmergedTree = true).assertIsDisplayed()
    }
}
