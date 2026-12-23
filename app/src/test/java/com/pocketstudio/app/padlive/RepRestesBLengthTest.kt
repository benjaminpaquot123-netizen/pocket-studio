package com.pocketstudio.app.padlive

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.app.session.LivePadsActions
import com.pocketstudio.app.session.LivePadsCard
import com.pocketstudio.app.session.LivePadsUi
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** LP-45-SUITE: a pad's length in the same words on the Session card (« Repart tous les : ») and in Pad Live's settings. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h2000dp-xxhdpi")
class RepRestesBLengthTest {
    @get:Rule val compose = createComposeRule()

    /** The words of the chips under [prefix], the chosen one between brackets. */
    private fun words(prefix: String): List<String> = compose.onAllNodes(
        SemanticsMatcher("chips $prefix") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith(prefix) == true },
    ).fetchSemanticsNodes().map { n ->
        val said = n.config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString("") { it.text }
        if (n.config.getOrNull(SemanticsProperties.Selected) == true) "[$said]" else said
    }

    @Test
    fun theLengthIsSaidWithTheSameWordsInBothPlaces() {
        var beats by mutableStateOf(4)
        var bar by mutableStateOf(4)
        compose.setContent {
            PocketStudioTheme {
                Column {
                    val clip = LiveClip("a.wav", "Batterie", beats)
                    LivePadsCard(LivePadsUi(LivePads(8).with(0, clip), List(8) { 0 }, editing = 0, beatsPerBar = bar), LivePadsActions())
                    PadSettingsSheet(0, clip, PadLiveActions(), beatsPerBar = bar) {}
                }
            }
        }
        val chosen = mapOf(
            (4 to 4) to "[1 mes.]", (12 to 4) to "[3 mes.]", (3 to 3) to "[1 mes.]", (6 to 3) to "[2 mes.]", (5 to 4) to "[5 temps]", (32 to 4) to "[8 mes.]",
        )
        for ((case, said) in chosen) {
            beats = case.first
            bar = case.second
            compose.waitForIdle()
            val card = words("live_beats_")
            assertEquals("$case: the chosen length on the card", listOf(said), card.filter { it.startsWith("[") })
            assertEquals("$case: the same words as Pad Live", words("padlive_beats_"), card)
            // The words under the pad's name too.
            val plain = said.trim('[', ']')
            assertEquals("$case: under the pad's name", 1, compose.onAllNodes(
                SemanticsMatcher("pad words") { n ->
                    n.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("live_beats_") != true &&
                        n.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("padlive_") != true &&
                        n.config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.text == plain }
                },
            ).fetchSemanticsNodes().size)
        }
    }
}
