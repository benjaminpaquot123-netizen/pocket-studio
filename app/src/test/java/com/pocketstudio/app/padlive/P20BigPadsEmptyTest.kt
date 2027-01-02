package com.pocketstudio.app.padlive

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.model.PadChallenge
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** P-20, V2-363: « Dans « Gros pads », je touche un pad vide : un choix de son s'ouvre, ou un mot explique. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class P20BigPadsEmptyTest {
    @get:Rule
    val compose = createComposeRule()

    private val density get() = ApplicationProvider.getApplicationContext<android.app.Application>().resources.displayMetrics.density

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
    }

    private val starter: LivePads = PadLive.placed(
        LivePads(), 0, LiveStarter.PADS.map { p -> LiveClip("x.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot, p.gain) },
    )

    private fun ui(
        bpm: Double = 100.0, pads: LivePads = starter, pack: String = "fete", busy: String? = null, canUndo: Boolean = false,
        message: String? = null, challenge: ChallengeUi = ChallengeUi.Off, takeDone: Boolean = false,
    ) = PadLiveUi(
        pads, List(LivePads.ALL) { 0 }, page = 0, pack = pack, playing = false, tempoBpm = bpm, beatsPerBar = 4, riserBars = 4, busy = busy,
        canUndo = canUndo, message = message, challenge = challenge, takeDone = takeDone, perfSeconds = 42,
    )

    private fun challenge(bpm: Double) = ChallengeUi.Ready(PadChallenge.make(2, PadChallenge.shotsOf(starter, 0), challengeBpm(bpm)!!)!!)

    private fun nodes(tag: String): List<SemanticsNode> = compose.onAllNodes(
        SemanticsMatcher("tag $tag") { it.config.getOrNull(SemanticsProperties.TestTag) == tag }, useUnmergedTree = true,
    ).fetchSemanticsNodes()

    private fun node(tag: String): SemanticsNode = nodes(tag).single()

    private fun texts(n: SemanticsNode): List<SemanticsNode> =
        (if (n.config.getOrNull(SemanticsProperties.Text) != null) listOf(n) else emptyList()) + n.children.flatMap { texts(it) }

    private fun words(n: SemanticsNode): String = texts(n).joinToString(" ") { t -> t.config[SemanticsProperties.Text].joinToString("") { it.text } }

    @Test
    fun anEmptyBigPadOpensTheChoiceOfASound() {
        val asked = ArrayList<Int>()
        val played = ArrayList<Int>()
        val pads = starter.withAt(5, null)
        compose.setContent {
            PocketStudioTheme {
                PadLiveScreen(
                    ui(pads = pads), PadLiveActions(browse = { asked += it }, touch = { pad, _ -> played += pad }),
                    clockOf = { -1 }, still = true, partyAtStart = true,
                )
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_party_pad_5").performClick()
        compose.waitForIdle()
        assertEquals(listOf(5), asked)
        assertEquals("nothing played", emptyList<Int>(), played)
        // What it does is written for a screen reader too.
        assertEquals(androidx.compose.ui.semantics.Role.Button, node("padlive_party_pad_5").config.getOrNull(SemanticsProperties.Role))
    }

    /** Witness: a pad with a sound plays and asks nothing. */
    @Test
    fun aFilledBigPadAsksNothing() {
        val asked = ArrayList<Int>()
        compose.setContent {
            PocketStudioTheme { PadLiveScreen(ui(), PadLiveActions(browse = { asked += it }), clockOf = { -1 }, still = true, partyAtStart = true) }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_party_pad_0").performClick()
        compose.waitForIdle()
        assertEquals(emptyList<Int>(), asked)
    }
}
