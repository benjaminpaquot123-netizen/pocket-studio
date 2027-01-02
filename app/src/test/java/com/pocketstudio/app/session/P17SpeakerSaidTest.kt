package com.pocketstudio.app.session

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.ui.timelineRows
import com.pocketstudio.model.*
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-17, V2-439: « Je touche le haut-parleur d'une piste : un mot dit si elle est coupée ici ou dans tout le morceau. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class P17SpeakerSaidTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    /** Two parts of four bars; the second's second bar is at 200 dp. */
    private val song = Project(drums = DrumPattern(steps = 16).toggle(0, 0), song = listOf(SongPart(0, 4), SongPart(0, 4))).sanitized()

    private var p by mutableStateOf(song)

    private fun said() = compose.onAllNodesWithTag("tl_said", useUnmergedTree = true).fetchSemanticsNodes()
        .map { n -> n.config[SemanticsProperties.Text].joinToString("") { it.text } }

    @Test
    fun theSpeakerSaysTheTrackIsCutInTheWholeSong() {
        val row = timelineRows(song).first { it.key == SongPart.DRUMS }
        compose.setContent {
            PocketStudioTheme {
                TimelineScreen(
                    TimelineUi(p, timelineRows(p)),
                    TimelineActions(toggleMute = { ch -> p = p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(mute = !c.mute) else c })) }), barDp = 40.dp,
                )
            }
        }
        compose.onNodeWithTag("timeline_mute_${SongPart.DRUMS}", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        assertEquals(listOf("${row.name} : piste coupée dans tout le morceau."), said())
        compose.onNodeWithTag("timeline_mute_${SongPart.DRUMS}", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        assertEquals(listOf("${row.name} : piste remise dans tout le morceau."), said())
    }

    /** The speaker touched twice in a row: the second touch must fall on the same one. */
    @Test
    fun theWordMovesNothingUnderTheFinger() {
        compose.setContent { PocketStudioTheme { TimelineScreen(TimelineUi(p, timelineRows(p)), TimelineActions(toggleMute = {}), barDp = 40.dp) } }
        fun top() = compose.onNodeWithTag("timeline_mute_${SongPart.DRUMS}", useUnmergedTree = true).fetchSemanticsNode().positionInRoot.y
        val before = top()
        compose.onNodeWithTag("timeline_mute_${SongPart.DRUMS}", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        assertEquals(1, said().size)
        assertEquals(before, top(), 0.5f)
    }
}
