package com.pocketstudio.app.mixer

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Channel
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone « morceau »: a song in 3/4, whose beat is a third of the bar. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class Cherche18MorceauWaltzTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun aBeatOfAWaltzIsNotAQuarterOfItsBar() {
        val lane = AutomationLane(AutoTarget(AutoTarget.VOLUME, 0), mode = AutomationLane.SONG, songPerBeat = true).withSongPoint(0, 0.4f)
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    AutomationCard(
                        AutomationUi(listOf(lane), 12, songBars = 8, stepsPerBar = 12, focusLane = 0), List(16) { Channel() }, emptyList(),
                        AutomationActions(setResolution = { _, _ -> }),
                    )
                }
            }
        }
        compose.waitForIdle()
        val wrong = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
            .flatMap { n -> n.config.getOrNull(SemanticsProperties.Text)!!.map { it.text } }.filter { "¼ de mesure" in it }
        assertEquals("in 3/4 a beat is a third of a bar", emptyList<String>(), wrong)
    }
}
