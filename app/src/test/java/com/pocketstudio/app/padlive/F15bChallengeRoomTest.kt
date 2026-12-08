package com.pocketstudio.app.padlive

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.model.PadChallenge
import com.pocketstudio.model.PadLive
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
 * Lot F15-B, LP-59: with the challenge open on a 360 dp phone, the live effects and « Enregistrer ce que je joue »
 * stay in sight, and the challenge's title is whole in every language.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-xxhdpi")
class F15bChallengeRoomTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
    }

    private val pads: LivePads = PadLive.newProject().live.withAt(0, LiveClip("k.wav", "Kick", 4))
        .withAt(8, LiveClip("h.wav", "Klaxon", 1, oneShot = true)).withAt(9, LiveClip("l.wav", "Laser", 1, oneShot = true))

    private fun ui(c: PadChallenge.Challenge) =
        PadLiveUi(pads, List(LivePads.ALL) { 0 }, page = 0, pack = "techno", playing = false, tempoBpm = 100.0, beatsPerBar = 4, riserBars = 4, challenge = ChallengeUi.Ready(c))

    private fun cut(tag: String): Boolean {
        val node = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
        val results = ArrayList<TextLayoutResult>()
        node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
        check(results.isNotEmpty()) { "$tag: no text laid out" }
        val r = results.first()
        if (r.lineCount > 1) return !com.pocketstudio.ui.WholeWordsAutoSize.fits(r, r.layoutInput.text.text)
        return r.multiParagraph.maxIntrinsicWidth > r.size.width + 0.5f || r.didOverflowHeight || r.isLineEllipsized(r.lineCount - 1)
    }

    @Test
    fun effectsAndTheTakeStayInSightWithTheChallengeOpen() {
        val c = PadChallenge.make(1, PadChallenge.shotsOf(pads, 0), 100.0)!!
        compose.setContent { PocketStudioTheme { PadLiveScreen(ui(c), PadLiveActions(), clockOf = { -1 }, still = true) } }
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_challenge").assertIsDisplayed()
        compose.onNodeWithTag("padlive_fx_filter").assertIsDisplayed()
        compose.onNodeWithTag("padlive_played").assertIsDisplayed()
    }

    @Test
    fun theChallengesTitleIsWholeInEveryLanguage() {
        var shown by mutableStateOf(Lang.FR to 1)
        compose.setContent {
            I18n.lang = shown.first
            androidx.compose.runtime.key(shown) {
                val c = PadChallenge.make(shown.second, PadChallenge.shotsOf(pads, 0), 100.0)!!
                PocketStudioTheme { PadLiveScreen(ui(c), PadLiveActions(), clockOf = { -1 }, still = true) }
            }
        }
        val problems = ArrayList<String>()
        for (l in Lang.entries) for (level in 1..PadChallenge.LEVELS.size) {
            shown = l to level
            compose.waitForIdle()
            if (cut("padlive_challenge_title")) problems += "${l.code} $level"
        }
        assertTrue("titles cut: $problems", problems.isEmpty())
    }

    /** The effects under the challenge take little room: the pads' names (the starter's, long ones) stay whole. */
    @Test
    fun thePadsKeepTheirWholeNamesUnderTheChallenge() {
        val starter = PadLive.placed(LivePads(), 0, LiveStarter.PADS.mapIndexed { i, p -> LiveClip("s$i.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot, p.gain) })
        val c = PadChallenge.make(2, PadChallenge.shotsOf(starter, 0), 124.0)!!
        compose.setContent {
            PocketStudioTheme {
                PadLiveScreen(
                    PadLiveUi(starter, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4, riserBars = 4, challenge = ChallengeUi.YourTurn(c, 1)),
                    PadLiveActions(), clockOf = { -1 }, still = true,
                )
            }
        }
        compose.waitForIdle()
        val problems = (0 until LiveStarter.PADS.size).filter { pad ->
            val node = compose.onNodeWithTag("padlive_name_$pad", useUnmergedTree = true).fetchSemanticsNode()
            val results = ArrayList<TextLayoutResult>()
            node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
            val r = results.first()
            !com.pocketstudio.ui.WholeWordsAutoSize.fits(r, r.layoutInput.text.text)
        }.map { LiveStarter.PADS[it].name }
        assertTrue("names cut: $problems", problems.isEmpty())
    }
}
