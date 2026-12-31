package com.pocketstudio.app.padlive

import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-34, S-31-5: an effect left on with a screen reader is not under a finger: its panel says to touch again. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class P34HeldFxTest {
    @get:Rule
    val compose = createComposeRule()

    private val pads: LivePads = PadLive.placed(LivePads(), 0, LiveStarter.PADS.mapIndexed { i, p ->
        LiveClip("s$i.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot, p.gain)
    })

    private var lang by mutableStateOf(Lang.FR)

    private fun show() = compose.setContent {
        key(lang) { PocketStudioTheme {
            PadLiveScreen(
                PadLiveUi(pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = true, tempoBpm = 124.0, beatsPerBar = 4),
                PadLiveActions(), clockOf = { 0 }, still = true,
            )
        } }
    }

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    private fun spoken(fx: String) {
        compose.onNodeWithTag("padlive_fx_$fx").performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
    }

    private fun shows(text: String) = compose.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()

    private fun says(what: String, again: Boolean) {
        assertEquals("$what: $AGAIN", again, shows(AGAIN))
        assertEquals("$what: $LET_GO", !again, shows(LET_GO))
        assertEquals("$what: nothing is pressed", !again, shows("TANT QUE TU APPUIES") || shows("GLISSE POUR CHANGER"))
    }

    @Test
    fun theFilterLeftOnWithAScreenReaderSaysToTouchAgain() {
        show()
        spoken("filter")
        says("filter on", again = true)
        spoken("filter")
        compose.onNodeWithTag("padlive_held_panel").assertDoesNotExist()
    }

    @Test
    fun theRollLeftOnWithAScreenReaderSaysToTouchAgain() {
        show()
        spoken("roll")
        says("roll on", again = true)
    }

    /** Under a finger, and after a screen reader's turn: as before. */
    @Test
    fun aFingerIsStillToldToLetGo() {
        show()
        spoken("filter")
        spoken("filter")
        compose.onNodeWithTag("padlive_fx_filter").performTouchInput { down(center); moveBy(Offset(3f, 0f)) }
        compose.waitForIdle()
        says("a finger", again = false)
        compose.onNodeWithTag("padlive_fx_filter").performTouchInput { up() }
    }

    /** The words stay whole on a small phone, in every language. */
    @Test
    fun theWordsAreWholeInEveryLanguage() {
        show()
        for (l in Lang.entries) for (fx in listOf("filter", "roll")) {
            I18n.lang = l
            lang = l
            compose.waitForIdle()
            spoken(fx)
            if (l != Lang.FR) assertTrue("$l: ${tr(AGAIN)}", tr(AGAIN) != AGAIN)
            val said = ArrayList<TextLayoutResult>()
            compose.onNodeWithText(tr(AGAIN), useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsActions.GetTextLayoutResult)!!.action!!(said)
            said.single().let { r ->
                // (didOverflowWidth is no help here: see PadLiveSceneTest.)
                assertTrue("$l: ${tr(AGAIN)} cut", r.lineCount == 1 && r.getLineRight(0) - r.getLineLeft(0) <= r.size.width + 1f)
            }
            said.clear()
            compose.onNodeWithTag("padlive_held_title", useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsActions.GetTextLayoutResult)!!.action!!(said)
            assertTrue("$l: the title cut", !said.single().hasVisualOverflow)
            spoken(fx)
        }
    }

    private companion object {
        const val AGAIN = "Touche encore : tout revient"
        const val LET_GO = "Lâche : tout revient"
    }
}
