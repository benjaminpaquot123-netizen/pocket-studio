package com.pocketstudio.app.session

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.ui.timelineLanes
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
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
import org.robolectric.annotation.GraphicsMode

/**
 * Report 0.22.1 (Structure): « Filtre Coupure ·… » cut, « Volume · Batterie » on two lines under the Batterie row. A
 * song curve drawn under its track says what it moves without repeating the track, and its name is read whole.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class TimelineLaneNamesTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun laneNamesUnderATrackAreWholeAndDoNotRepeatIt() {
        var p = Project(drums = DrumPattern().toggle(0, 0)).sanitized().copySceneTo(1).copySceneTo(2)
        val channels = p.mixer.channels.toMutableList()
        channels[0] = channels[0].copy(inserts = channels[0].inserts.toMutableList().also { it[0] = Insert.of(EffectType.FILTER) })
        val song = List(3 * p.stepsPerBar) { 0.5f }
        p = p.copy(
            song = listOf(SongPart(0, 1), SongPart(1, 1), SongPart(2, 1)),
            mixer = p.mixer.copy(channels = channels),
            automation = listOf(
                AutomationLane(AutoTarget(AutoTarget.VOLUME, 0), mode = AutomationLane.SONG, songValues = song),
                AutomationLane(AutoTarget(AutoTarget.INSERT_PARAM, 0, 0, 0), mode = AutomationLane.SONG, songValues = song),
            ),
        ).sanitized()
        val lanes = timelineLanes(p)
        assertTrue("two song lanes expected, got ${lanes.map { it.label }}", lanes.size == 2)
        compose.setContent {
            PocketStudioTheme {
                TimelineScreen(TimelineUi(p, rows = listOf(TimelineRow(SongPart.DRUMS, "Batterie", Color.Blue)), lanes = lanes), TimelineActions(), barDp = 40.dp)
            }
        }
        compose.waitForIdle()
        val problems = ArrayList<String>()
        for (lane in lanes) {
            if (lane.key == SongPart.DRUMS && "Batterie" in lane.label) problems += "« ${lane.label} » repeats its track"
            val nodes = compose.onAllNodes(hasAnyAncestor(hasTestTag("timeline_lane_${lane.index}")), useUnmergedTree = true)
                .fetchSemanticsNodes(atLeastOneRootRequired = false)
            for (n in nodes) {
                val results = ArrayList<TextLayoutResult>()
                n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
                val t = results.firstOrNull() ?: continue
                val text = n.config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text }
                if (t.hasVisualOverflow || t.isLineEllipsized(t.lineCount - 1)) problems += "« $text » cut"
                if (t.lineCount > 1) problems += "« $text » on ${t.lineCount} lines"
            }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
