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
import androidx.compose.ui.test.performScrollTo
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

/**
 * P-20, the challenge's panel.
 * V2-273: « Je ralentis le défi depuis le résultat raté, sans devoir d'abord rejouer »;
 * S-15-2: « Texte à 200 %, téléphone debout : le panneau du défi s'affiche. »;
 * N-padlive-2: « Je baisse le tempo pendant un essai du défi : la ligne « Joué à … BPM » reste tant que le défi joue à son tempo. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class P20ChallengePanelTest {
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

    private var now by mutableStateOf(ui())
    private val nudged = ArrayList<Int>()

    private fun show() {
        compose.setContent {
            PocketStudioTheme { PadLiveScreen(now, PadLiveActions(nudgeTempo = { nudged += it }), clockOf = { -1 }, still = true) }
        }
        compose.waitForIdle()
    }

    private val made = PadChallenge.make(2, PadChallenge.shotsOf(starter, 0), challengeBpm(150.0)!!)!!

    private fun result(stars: Int) = ChallengeUi.Done(made, PadChallenge.Result(if (stars > 1) 6 else 1, 6, 0, stars, List(6) { stars > 1 || it == 0 }, 1))

    // --- V2-273 -------------------------------------------------------------------------------------------------------

    @Test
    fun theTempoIsSetFromAMissedResult() {
        now = ui(bpm = 110.0, challenge = result(0))
        show()
        compose.mainClock.advanceTimeBy(2_000)
        compose.waitForIdle()
        assertEquals("« Plus lent » on the result", 1, nodes("padlive_challenge_slower").size)
        compose.onNodeWithTag("padlive_challenge_slower").performScrollTo().performClick()
        assertEquals(1, nudged.size)
        assertTrue("slower: $nudged", nudged.single() < 0)
        // What the next try plays at is what is read, before « Réessayer ».
        now = ui(bpm = 96.0, challenge = result(0))
        compose.waitForIdle()
        assertTrue("the tempo read: ${words(node("padlive_challenge_bpm"))}", "96" in words(node("padlive_challenge_bpm")))
    }

    /** « − » and « + » on the result take no room from the stars under them: the row keeps the height it has without them. */
    @Test
    fun theTempoOfAResultPushesNothingDown() {
        var nudge by mutableStateOf(false)
        compose.setContent {
            PocketStudioTheme {
                ChallengePanel(result(1), starter, ChallengeActions(), screenBpm = 120.0, nudgeTempo = { _: Int -> }.takeIf { nudge })
            }
        }
        compose.waitForIdle()
        val without = node("padlive_challenge_stars").boundsInRoot.top / density
        nudge = true
        compose.waitForIdle()
        assertEquals("« Plus lent » shown", 1, nodes("padlive_challenge_slower").size)
        val button = node("padlive_challenge_slower").size
        assertTrue("a finger's size kept: $button", button.width / density >= 47.9f && button.height / density >= 47.9f)
        assertEquals("the stars' top (dp)", without, node("padlive_challenge_stars").boundsInRoot.top / density, 1f)
    }

    /** Witness: a try under way keeps its tempo. */
    @Test
    fun theTempoStaysOutOfReachDuringATry() {
        now = ui(bpm = 110.0, challenge = ChallengeUi.YourTurn(made, 0))
        show()
        assertEquals(0, nodes("padlive_challenge_slower").size)
    }

    // --- N-padlive-2 --------------------------------------------------------------------------------------------------

    @Test
    fun theReasonStaysWhileTheTryPlaysAtItsOwnTempo() {
        now = ui(bpm = 150.0, challenge = ChallengeUi.YourTurn(made, 0))
        show()
        assertTrue("120 said", "120" in words(node("padlive_challenge_why")))
        now = ui(bpm = 100.0, challenge = ChallengeUi.YourTurn(made, 0))
        compose.waitForIdle()
        assertEquals("the line while the try plays at 120, the project at 100", 1, nodes("padlive_challenge_why").size)
        assertTrue("120 said: ${words(node("padlive_challenge_why"))}", "120" in words(node("padlive_challenge_why")))
        now = ui(bpm = 120.0, challenge = ChallengeUi.YourTurn(made, 0))
        compose.waitForIdle()
        assertEquals("the same tempo needs no reason", 0, nodes("padlive_challenge_why").size)
    }

    /** The project at a tempo a challenge can have: the range is not why the try plays at another one. */
    @Test
    fun theReasonIsTheTrysOwnTempoWhenTheProjectsWouldDo() {
        now = ui(bpm = 110.0, challenge = ChallengeUi.YourTurn(made, 0))
        show()
        assertEquals(listOf("Joué à 120 BPM : cet essai garde son tempo."), nodes("padlive_challenge_why").map { words(it) })
        now = ui(bpm = 150.0, challenge = ChallengeUi.YourTurn(made, 0))
        compose.waitForIdle()
        assertTrue(words(node("padlive_challenge_why")), "un défi va de 80 à 120" in words(node("padlive_challenge_why")))
        // Out of the range, yet the range would make it 80: the try's own tempo is why it is 120.
        now = ui(bpm = 60.0, challenge = ChallengeUi.YourTurn(made, 0))
        compose.waitForIdle()
        assertEquals(listOf("Joué à 120 BPM : cet essai garde son tempo."), nodes("padlive_challenge_why").map { words(it) })
    }

    /** The new reason is whole in every language, at 100 % and at 200 %. */
    @Test
    fun theTrysOwnTempoIsReadWhole() {
        now = ui(bpm = 110.0, challenge = ChallengeUi.YourTurn(made, 0))
        var scale by mutableStateOf(1f)
        var lang by mutableStateOf(Lang.FR)
        compose.setContent {
            androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(density, scale)) {
                androidx.compose.runtime.key(lang, scale) { PocketStudioTheme { PadLiveScreen(now, PadLiveActions(), clockOf = { -1 }, still = true) } }
            }
        }
        val wrong = ArrayList<String>()
        for (s in listOf(1f, 2f)) for (l in Lang.entries) {
            compose.runOnUiThread { I18n.lang = l; scale = s; lang = l }
            compose.waitForIdle()
            val t = texts(node("padlive_challenge_why")).single()
            val r = ArrayList<androidx.compose.ui.text.TextLayoutResult>().also { t.config[androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult].action!!.invoke(it) }.first()
            if (l != Lang.FR && "essai" in words(t)) wrong += "${l.code}: French"
            if (r.didOverflowHeight || r.isLineEllipsized(r.lineCount - 1) || !com.pocketstudio.ui.WholeWordsAutoSize.fits(r, r.layoutInput.text.text)) wrong += "$s ${l.code}: ${words(t)} (${r.lineCount} lines, over ${r.didOverflowHeight}, dots ${r.isLineEllipsized(r.lineCount - 1)}, ${r.size} of ${r.multiParagraph.maxIntrinsicWidth}, ${r.layoutInput.style.fontSize})"
        }
        assertEquals(emptyList<String>(), wrong)
    }

    // --- S-15-2 -------------------------------------------------------------------------------------------------------

    private fun thePanelIsSeen() {
        RuntimeEnvironment.setFontScale(2f)
        val wrong = ArrayList<String>()
        show()
        for ((name, state) in listOf("before" to ChallengeUi.Ready(made), "the try" to ChallengeUi.YourTurn(made, 0), "the result" to result(0))) {
            now = ui(challenge = state)
            compose.waitForIdle()
            // Said from the screen: a panel left no height is not placed, its words keep a size all the same.
            val panel = node("padlive_challenge")
            val room = panel.boundsInRoot
            if (!panel.layoutInfo.isPlaced) { wrong += "$name: no panel on the screen"; continue }
            if (room.height / density < SEEN) { wrong += "$name: ${room.height / density} dp of the panel seen"; continue }
            val title = node("padlive_challenge_title")
            val whole = title.positionInRoot.y + title.size.height
            if (whole > room.bottom + 1f) wrong += "$name: the title ends at $whole, the room at ${room.bottom}"
            val laid = ArrayList<androidx.compose.ui.text.TextLayoutResult>()
            title.config.getOrNull(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult)?.action?.invoke(laid)
            if (laid.first().run { isLineEllipsized(lineCount - 1) || multiParagraph.maxIntrinsicWidth > size.width + 0.5f }) wrong += "$name: the title cut"
            val pads = (0 until LivePads.MAX).map { node("padlive_pad_$it").boundsInRoot }
            if (pads.maxOf { it.bottom } > room.top) wrong += "$name: the panel over the pads"
            pads.minOf { it.height / density }.let { if (it < 47.9f) wrong += "$name: pads $it dp high" }
            if (room.bottom > node("padlive_stop_all").boundsInRoot.top) wrong += "$name: the panel under the red button"
        }
        assertEquals(emptyList<String>(), wrong)
    }

    @Test
    fun thePanelIsSeenAt200OnATallPhone() = thePanelIsSeen()

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun thePanelIsSeenAt200OnASmallPhone() = thePanelIsSeen()

    @Test
    @Config(qualifiers = "w411dp-h891dp-xxhdpi")
    fun thePanelIsSeenAt200OnALargePhone() = thePanelIsSeen()

    private companion object {
        /** The title and the start of what comes under it, which says that the panel scrolls (dp). */
        const val SEEN = 72f
    }
}
