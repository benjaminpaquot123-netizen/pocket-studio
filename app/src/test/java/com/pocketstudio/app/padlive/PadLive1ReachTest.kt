package com.pocketstudio.app.padlive

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audit.LayoutScan
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.model.PadChallenge
import com.pocketstudio.model.PadLive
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
 * Lot F45 (Pad Live): LP-14 (one hand on a tall phone: the pads and the tempo in reach, no empty zone between them),
 * LP-38 (the challenge's frame shows its tempo and lowers it fast), LP-52 (lying down, « Tout couper » whole and in
 * reach without « Plus »), LP-58 (each pad's name whole, big text or challenge open).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PadLive1ReachTest {
    @get:Rule val compose = createComposeRule()

    @After fun tidy() = RuntimeEnvironment.setFontScale(1f)

    private val density get() = ApplicationProvider.getApplicationContext<android.content.Context>().resources.displayMetrics.density

    private val starter = PadLive.placed(LivePads(), 0, LiveStarter.PADS.map { p -> LiveClip("x.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot, p.gain) })

    private fun show(font: Float, challenge: ChallengeUi = ChallengeUi.Off, tempo: Double = 124.0, actions: PadLiveActions = PadLiveActions()) {
        RuntimeEnvironment.setFontScale(font)
        val ui = PadLiveUi(starter, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = tempo, beatsPerBar = 4, challenge = challenge)
        compose.setContent {
            PocketStudioTheme {
                PadLiveScreen(ui, actions, clockOf = { 0 }, record = { com.pocketstudio.app.live.RecordButton(com.pocketstudio.app.live.TakeUi.Ready) {} }, still = true)
            }
        }
        compose.waitForIdle()
    }

    private fun node(tag: String) = compose.onAllNodes(
        SemanticsMatcher("tag $tag") { it.config.getOrNull(SemanticsProperties.TestTag) == tag }, useUnmergedTree = true,
    ).fetchSemanticsNodes().firstOrNull()

    /** [tag]'s bounds in dp, as laid out (not clipped by a scrolling column: what is cut off must count as off). */
    private fun dp(tag: String): androidx.compose.ui.geometry.Rect {
        val n = node(tag) ?: error("no $tag")
        val p = n.positionInRoot
        return androidx.compose.ui.geometry.Rect(p.x / density, p.y / density, (p.x + n.size.width) / density, (p.y + n.size.height) / density)
    }

    private fun root() = dp("padlive")

    private fun namesCut(): List<LayoutScan.Finding> {
        val names = LiveStarter.PADS.map { DefaultNames.shownSample(it.name) }.toSet()
        return LayoutScan.scan(compose, density, setOf(LayoutScan.Kind.CUT)).filter { f -> names.any { f.what.contains(it) } }
    }

    private fun challenge(bpm: Double = 124.0) = ChallengeUi.Ready(PadChallenge.make(2, PadChallenge.shotsOf(starter, 0), bpm)!!)

    // LP-14: « Quand je tiens le téléphone d'une main, j'atteins les pads et le tempo sans zone vide au milieu. »
    @Config(qualifiers = "w411dp-h914dp-port-hdpi")
    @Test fun lp14TheTempoIsInReachRightUnderThePads() {
        var nudged = 0
        show(1f, actions = PadLiveActions(nudgeTempo = { nudged += it }))
        val pads = dp("padlive_pad_15")
        val tempo = dp("padlive_tempo_reach")
        val screen = root()
        assertTrue("the tempo in the thumb's half (${tempo.center.y} of ${screen.height} dp)", tempo.center.y > screen.top + screen.height / 2)
        assertTrue("no empty zone between the pads and the tempo (${tempo.top - pads.bottom} dp)", tempo.top - pads.bottom <= 16f)
        compose.onNodeWithTag("padlive_tempo_reach_less").performClick()
        assertEquals(-1, nudged)
    }

    // LP-38: « Quand je veux ralentir pour un défi, je vois le tempo dans le cadre du défi et je peux le baisser vite. »
    // (Replaces the rule of audit round 3, CI 242 n° 9, in TempoLight: the number hid when the screen's tempo was not the challenge's.)
    @Config(qualifiers = "w411dp-h914dp-port-hdpi")
    @Test fun lp38TheChallengeShowsItsTempoAndSlowsDownFast() {
        var nudged = 0
        show(1f, challenge(124.0), tempo = 124.0, actions = PadLiveActions(nudgeTempo = { nudged += it }))
        val frame = dp("padlive_challenge")
        val number = dp("padlive_challenge_bpm")
        assertTrue("the tempo shown inside the challenge's frame", frame.contains(number.center))
        val text = node("padlive_challenge_bpm")!!.config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text }.orEmpty()
        assertTrue("the challenge's tempo (120, the most a challenge plays) said: « $text »", text.contains("120"))
        val slower = dp("padlive_challenge_slower")
        assertTrue("« Moins vite » inside the challenge's frame", frame.contains(slower.center))
        compose.onNodeWithTag("padlive_challenge_slower").performClick()
        assertTrue("one touch lowers it fast ($nudged)", nudged <= -5)
    }

    // LP-52: « Quand je joue en paysage, « Tout couper » est visible, entier et à portée de pouce sans ouvrir « Plus ». »
    @Config(qualifiers = "w800dp-h360dp-land-hdpi")
    @Test fun lp52StopAllIsWholeLyingDownWithBigText() {
        show(1.3f)
        val screen = root()
        val stop = dp("padlive_stop_all")
        val words = dp("padlive_stop_all_words")
        assertTrue("« Tout couper » inside the screen ($stop in $screen)", stop.top >= screen.top && stop.bottom <= screen.bottom + 0.5f)
        assertTrue("its words whole ($words)", words.bottom <= screen.bottom + 0.5f && words.height >= 10f)
        val cut = LayoutScan.scan(compose, density, setOf(LayoutScan.Kind.CUT)).filter { it.what.contains("Tout couper") }
        assertTrue("« Tout couper » not cut: $cut", cut.isEmpty())
        assertTrue("by the thumb, low on the screen (${stop.center.y})", stop.center.y > screen.top + screen.height / 2)
    }

    // LP-58: « Quand je regarde les pads (texte agrandi ou défi ouvert), je lis le nom de chaque pad en entier. »
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    @Test fun lp58NamesWholeWithTheChallengeOpenOnASmallPhone() {
        show(1f, challenge())
        val cuts = namesCut()
        assertTrue("every pad's name whole, challenge open: $cuts", cuts.isEmpty())
        challengeInSight()
    }

    // Paquet 10 red (HumanPadLivePersonasTest, karim): a small pad (challenge open) touched in its middle opened its
    // settings, the 24 dp corner reaching the centre. « Je touche le milieu d'un petit pad : il joue. »
    @Test fun aSmallPadTouchedInItsMiddlePlays() {
        for (side in listOf(30, 40, 46, 50, 56)) {
            val (w, h) = padCorner(side.dp, side.dp)
            assertTrue("$side dp pad: its settings corner stops before the middle ($w × $h)", w < (side * 0.5f).dp && h < (side * 0.5f).dp)
        }
    }

    /** The challenge keeps a visible part with its close button (the pads' floor must not squeeze it to nothing). */
    private fun challengeInSight() {
        // Fresh review: the clipped bounds (what the scroll's window shows), not the frame's own size.
        val frame = seen("padlive_challenge")
        val close = seen("padlive_challenge_close")
        assertTrue("the challenge in sight (${frame.height} dp seen)", frame.height >= 40f)
        assertTrue("its close button seen whole (${close.height} dp)", close.height >= 47f)
    }

    /** What is seen of [tag], in dp: its bounds clipped by every parent (a scroll's window included). */
    private fun seen(tag: String): androidx.compose.ui.geometry.Rect {
        val b = (node(tag) ?: error("no $tag")).boundsInRoot
        return androidx.compose.ui.geometry.Rect(b.left / density, b.top / density, b.right / density, b.bottom / density)
    }

    // Fresh review: with very big text the pads' floor took all the room and the challenge (its close button too) vanished.
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    @Test fun lp58TheChallengeStaysInSightWithHugeText() {
        show(2f, challenge())
        challengeInSight()
    }

    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    @Test fun lp58NamesWholeWithTheChallengeOpenInBigText() {
        show(1.3f, challenge())
        val cuts = namesCut()
        assertTrue("every pad's name whole, challenge open, text at 130 %: $cuts", cuts.isEmpty())
        challengeInSight()
    }
}
