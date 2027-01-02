package com.pocketstudio.app.padlive

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-26: what Pad Live's screen says of a row's ▶ / ■ and of the ▶ at the top. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class C18t26EcranTest {
    @get:Rule
    val compose = createComposeRule()

    private val loop = LiveClip("b.wav", "Boucle", 4)

    private fun show(pads: LivePads, vararg on: Int) = compose.setContent {
        PocketStudioTheme {
            PadLiveScreen(
                PadLiveUi(
                    pads, List(LivePads.ALL) { if (it in on) 2 else 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 100.0, beatsPerBar = 4,
                ),
                PadLiveActions(), clockOf = { -1 }, still = true,
            )
        }
    }

    private fun row() = compose.onNodeWithTag("padlive_row_0", useUnmergedTree = true).fetchSemanticsNode()
        .config.getOrNull(SemanticsProperties.ContentDescription)?.single()

    /** Two loops of a group in the row: the one that may play plays, the row's ▶ is a ■. */
    @Test
    fun aRowWithAGroupShowsItsStop() {
        show(LivePads().withAt(0, loop.copy(group = 1)).withAt(1, loop.copy(group = 1)).withAt(2, loop), 0, 2)
        assertEquals("Arrêter la ligne 1", row())
    }

    /** Witness: a loop of the row not started yet keeps its ▶. */
    @Test
    fun aRowNotAllOnKeepsItsPlay() {
        show(LivePads().withAt(0, loop.copy(group = 1)).withAt(1, loop.copy(group = 1)).withAt(2, loop), 0)
        assertEquals("Lancer la ligne 1 à la mesure", row())
    }

    /** V1-007: with no pad lit, ▶ starts the page's first row that has a loop, and says so. */
    @Test
    fun playSaysTheRowItStarts() {
        show(LivePads().withAt(PadLive.pad(0, 4), loop))
        compose.onNodeWithTag("padlive_play").performClick()
        compose.waitForIdle()
        val said = compose.onNodeWithTag("padlive_message", useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)!!.joinToString { it.text }
        assertTrue(said, "première ligne" in said)
        assertFalse(said, "pads allumés" in said)
    }

    /** V1-007: « ? » says the same of ▶. */
    @Test
    fun theHelpSaysTheRowPlayStarts() {
        show(LivePads().withAt(PadLive.pad(0, 4), loop))
        compose.onNodeWithTag("help_Pad Live", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        assertTrue(compose.onAllNodesWithText("première ligne", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
    }
}
