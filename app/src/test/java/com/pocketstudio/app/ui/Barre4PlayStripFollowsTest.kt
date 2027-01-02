package com.pocketstudio.app.ui

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * SEA-25 (lot BARRE-4, first written for the unmerged lot F29): « Quand le morceau joue, le compteur du haut avance avec la lecture. » Seen on tour 5 (« A compasso
 * 1/7 » while the timeline said « comp. 3.4 / 7 »). Guard: while the song plays, each bar the engine reports moves the
 * strip's counter (the strip reads the bar where it shows it, as under the top bar).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class Barre4PlayStripFollowsTest {
    @get:Rule val compose = createComposeRule()

    @After fun french() { I18n.lang = Lang.FR; I18n.everyday = false }

    /** A one bar, B two bars; the song A, B ×2, A, B ×2 (8 bars). */
    private val song = Project(
        scenes = listOf(Scene("A", DrumPattern(), label = "Intro"), Scene("B", DrumPattern().copy(steps = 32), label = "Refrain")),
        song = listOf(SongPart(0), SongPart(1, 2), SongPart(0), SongPart(1)),
    ).sanitized()

    private fun barText() = compose.onNodeWithTag("top_position_bar", useUnmergedTree = true).fetchSemanticsNode()
        .config.getOrNull(SemanticsProperties.Text)!!.joinToString("") { it.text }

    @Test
    fun theCounterFollowsTheSongPlaying() {
        I18n.everyday = true
        val bar = mutableIntStateOf(-1)
        val part = mutableIntStateOf(0)
        compose.setContent {
            PocketStudioTheme {
                // As UnderTopBar builds it: one lambda, the bar read inside it.
                val position = remember(song) { { playPosition(song, playing = true, songIndex = part.intValue, bar = bar.intValue, playFrom = 0, loopPart = false) } }
                PlayStrip(PlayStripUi(120.0, hasSong = true, loopPart = false, playing = true, position = position, parts = listOf("Intro", "Refrain")), PlayStripActions())
            }
        }
        compose.waitForIdle()
        assertEquals("mesure 1/8", barText())
        for ((index, b) in listOf(0 to 0, 1 to 1, 1 to 2, 1 to 3, 2 to 3, 3 to 5)) {
            part.intValue = index
            bar.intValue = b
            compose.waitForIdle()
            assertEquals("bar $b of the song", "mesure ${b + 1}/8", barText())
        }
    }

    @Test
    fun theSongsBarCountsTheWholeSongNotThePartShown() {
        // While the song plays, the bar is the song's (« 4/8 »), never the part's own (« 1/2 »).
        assertEquals(PlayPosition("Refrain", 4, 8), playPosition(song, playing = true, songIndex = 1, bar = 3, playFrom = 0, loopPart = false))
        assertEquals(PlayPosition("Refrain", 6, 8), playPosition(song, playing = true, songIndex = 3, bar = 5, playFrom = 0, loopPart = false))
    }
}
