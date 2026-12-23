package com.pocketstudio.app.session

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads

/** C18T-AILLEURS L13: the length of a loop on the pads' full screen, in a waltz. Red on the base. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18tAilleursLoopLengthTest {
    @get:Rule
    val compose = createComposeRule()

    private fun textsWith(beats: Int, beatsPerBar: Int): List<String> {
        val pads = LivePads(8).with(0, LiveClip("a.wav", "Valse", beats))
        compose.setContent {
            PocketStudioTheme {
                LivePadsFullScreen(
                    LivePadsUi(pads, List(8) { 0 }, editing = null), LivePadsActions(), close = {},
                    tempoBpm = 120.0, beatsPerBar = beatsPerBar, playing = false, clockOf = { -1 }, effects = { m -> Box(m) },
                )
            }
        }
        compose.waitForIdle()
        return compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes().flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty().map { t -> t.text } }
    }

    private fun assertOneBar(texts: List<String>) = assertTrue("no « 1 mes. » in $texts", texts.any { "1 mes" in it })

    @Test
    fun controlFourBeatsAreABarInFourFour() = assertOneBar(textsWith(4, 4))

    @Test
    fun threeBeatsAreABarInAWaltz() = assertOneBar(textsWith(3, 3))
}
