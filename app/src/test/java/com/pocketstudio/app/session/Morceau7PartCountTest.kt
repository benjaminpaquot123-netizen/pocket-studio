package com.pocketstudio.app.session

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * SEA-12 (MORCEAU-7): « Quand je compte les parties, le même nombre s'affiche sur tous les écrans. » A song of 19
 * passages over 9 different parts: the timeline says what the share sheet says (CS-8), not « 19 parties ».
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class Morceau7PartCountTest {
    @get:Rule
    val compose = createComposeRule()

    private fun project(): Project {
        var p = Project(drums = DrumPattern().toggle(0, 0)).sanitized()
        for (i in 1 until 9) p = p.copySceneTo(i)
        val song = (0 until 19).map { SongPart(it % 9, 1) }
        return p.copy(song = song).sanitized()
    }

    @Test
    fun theTimelineCountsPassagesAndDifferentPartsLikeTheShareSheet() {
        val p = project()
        assertTrue("setup: ${p.song.size} rows", p.song.size == 19 && p.song.map { it.scene }.distinct().size == 9)
        compose.setContent {
            PocketStudioTheme {
                TimelineScreen(TimelineUi(p, rows = listOf(TimelineRow(SongPart.DRUMS, "Batterie", Color.Blue))), TimelineActions(), barDp = 40.dp)
            }
        }
        compose.waitForIdle()
        val desc = compose.onNodeWithTag("timeline_grid").fetchSemanticsNode().config
            .getOrNull(SemanticsProperties.ContentDescription).orEmpty().joinToString()
        assertTrue("timeline says « $desc »", "19 passages · 9 parties différentes" in desc)
    }

    @Test
    fun aSongWithoutRepeatsStillSaysParties() {
        var p = Project(drums = DrumPattern().toggle(0, 0)).sanitized().copySceneTo(1).copySceneTo(2)
        p = p.copy(song = listOf(SongPart(0, 1), SongPart(1, 1), SongPart(2, 1))).sanitized()
        compose.setContent {
            PocketStudioTheme {
                TimelineScreen(TimelineUi(p, rows = listOf(TimelineRow(SongPart.DRUMS, "Batterie", Color.Blue))), TimelineActions(), barDp = 40.dp)
            }
        }
        compose.waitForIdle()
        val desc = compose.onNodeWithTag("timeline_grid").fetchSemanticsNode().config
            .getOrNull(SemanticsProperties.ContentDescription).orEmpty().joinToString()
        assertTrue("timeline says « $desc »", "3 parties" in desc && "passages" !in desc)
    }
}
