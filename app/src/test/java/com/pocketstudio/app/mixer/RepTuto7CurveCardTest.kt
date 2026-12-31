package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Channel
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REP-TUTO-7, 3: the graph stands under this card: « le graphique ne bouge pas en passant de 1 à 2 courbes », nor from none to one, in every
 * language, in the phone's letters at 100, 130 and 200 %.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-xhdpi")
class RepTuto7CurveCardTest {
    @get:Rule val compose = createComposeRule()

    @After fun french() { I18n.lang = Lang.FR }

    private fun theCardKeepsItsHeight() {
        var lang by mutableStateOf(Lang.FR)
        var curves by mutableStateOf(0)
        compose.setContent {
            I18n.lang = lang
            key(lang) {
                val lanes = listOf(AutoTarget(AutoTarget.VOLUME, 0), AutoTarget.acid(0), AutoTarget(AutoTarget.VOLUME, 1)).take(curves)
                    .map { AutomationLane(it, mode = AutomationLane.SONG, songValues = List(8) { 0.5f }) }
                PocketStudioTheme { Box(Modifier.fillMaxSize()) { MixerScreen(List(5) { Channel() }, { FloatArray(NativeEngine.METERS) }, MixerActions(), automation = AutomationUi(lanes = lanes)) } }
            }
        }
        val problems = ArrayList<String>()
        for (l in Lang.entries) {
            lang = l
            I18n.lang = l
            val heights = (0..3).map { n ->
                curves = n
                compose.waitForIdle()
                compose.onAllNodes(hasTestTag("automation_entry")).fetchSemanticsNodes().maxOf { it.size.height }
            }
            if (heights.distinct().size > 1) problems += "${l.code}: the card is $heights px high with 0, 1, 2, 3 curves"
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    @Test fun theCardKeepsItsHeightAt100() = theCardKeepsItsHeight()
    @Test @Config(fontScale = 1.3f) fun theCardKeepsItsHeightAt130() = theCardKeepsItsHeight()
    @Test @Config(fontScale = 2f) fun theCardKeepsItsHeightAt200() = theCardKeepsItsHeight()
}
