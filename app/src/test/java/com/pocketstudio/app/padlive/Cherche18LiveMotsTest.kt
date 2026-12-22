package com.pocketstudio.app.padlive

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audit.LayoutScan
import com.pocketstudio.app.live.LiveActions
import com.pocketstudio.app.live.LivePanelTab
import com.pocketstudio.app.live.LiveScreen
import com.pocketstudio.app.live.LiveScreenUi
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.app.live.RecordButton
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.PadChallenge
import com.pocketstudio.model.PadLive
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CHERCHE-18, zone live: the words of Pad Live that end in « … » (real letters, a usual phone 360 dp across). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class Cherche18LiveMotsTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tidy() = RuntimeEnvironment.setFontScale(1f)

    /** The words cut among [shown]'s texts, with the ready-to-play pads. */
    private fun cut(font: Float = 1f, played: PlayedTakeUi = PlayedTakeUi.Ready, challenge: ChallengeUi = ChallengeUi.Off, of: (String) -> Boolean): Set<String> {
        RuntimeEnvironment.setFontScale(font)
        val pads = PadLive.placed(LivePads(), 0, LiveStarter.PADS.map { p -> LiveClip("x.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot, p.gain) })
        val ui = PadLiveUi(
            pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = true, tempoBpm = 124.0, beatsPerBar = 4,
            played = played, challenge = challenge,
        )
        compose.setContent { PocketStudioTheme { PadLiveScreen(ui, PadLiveActions(), clockOf = { 0 }, record = { RecordButton(TakeUi.Ready) {} }, still = true) } }
        compose.waitForIdle()
        val texts = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true).fetchSemanticsNodes()
            .mapNotNull { n -> n.config.getOrNull(SemanticsProperties.Text)?.joinToString("")?.let { it to n } }.filter { of(it.first) }
        check(texts.isNotEmpty()) { "the words are on the screen" }
        return texts.filter { (_, n) ->
            val out = ArrayList<TextLayoutResult>()
            n.config[SemanticsActions.GetTextLayoutResult].action?.invoke(out)
            out.any { r -> (0 until r.lineCount).any(r::isLineEllipsized) }
        }.map { it.first }.toSet()
    }

    /** Witness: the short mode word. */
    @Test
    fun aHitPadSaysCoup() = assertEquals(emptySet<String>(), cut { it == "coup" })

    @Test
    fun aLoopPadSaysBoucle() = assertEquals(emptySet<String>(), cut { it == "boucle" })

    @Test
    @Config(qualifiers = "w411dp-h891dp-xxhdpi")
    fun aLoopPadSaysBoucleOnABigPhone() = assertEquals(emptySet<String>(), cut { it == "boucle" })

    /** Witness: the same button before the take. */
    @Test
    fun theTakeButtonIsWholeAtRest() = assertEquals(emptySet<String>(), cut { it.startsWith("Enregistrer ce") })

    @Test
    fun theTakeButtonSaysHowToEndAtOneBar() = assertEquals(emptySet<String>(), cut(played = PlayedTakeUi.Recording(1)) { "touche pour" in it })

    @Test
    fun theTakeButtonSaysHowToEnd() = assertEquals(emptySet<String>(), cut(played = PlayedTakeUi.Recording(4)) { "touche pour" in it })

    /** Witness: the usual size. */
    @Test
    fun aPageWithoutHitsSaysWhatToDo() = assertEquals(emptySet<String>(), cut(challenge = ChallengeUi.NoShots) { it.startsWith("Il faut des pads") })

    @Test
    fun aPageWithoutHitsSaysWhatToDoAt130() = assertEquals(emptySet<String>(), cut(1.3f, challenge = ChallengeUi.NoShots) { it.startsWith("Il faut des pads") })

    /** What [LayoutScan] reads as too pale (WCAG AA) in the challenge once played, wrong hits included. */
    private fun paleInTheResult(): List<String> {
        val c = PadChallenge.Challenge(1, "Boum boum", 100.0, List(4) { PadChallenge.Hit(it + 4, it.toDouble()) })
        val ui = PadLiveUi(
            PadLive.placed(LivePads(), 0, LiveStarter.PADS.map { p -> LiveClip("x.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot, p.gain) }),
            List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = true, tempoBpm = 100.0, beatsPerBar = 4,
            challenge = ChallengeUi.Done(c, PadChallenge.score(c, c.hits.dropLast(1).map { PadChallenge.Tap(it.pad, (it.beat * c.beatMs).toLong()) })),
        )
        compose.setContent { PocketStudioTheme { PadLiveScreen(ui, PadLiveActions(), clockOf = { 0 }, record = { RecordButton(TakeUi.Ready) {} }, still = true) } }
        return pale()
    }

    private fun pale(): List<String> {
        compose.waitForIdle()
        val density = ApplicationProvider.getApplicationContext<Context>().resources.displayMetrics.density
        return LayoutScan.scan(compose, density, setOf(LayoutScan.Kind.CONTRAST)).map { it.toString() }
    }

    @Test
    fun theHitToSeeAgainIsReadable() = assertEquals(emptyList<String>(), paleInTheResult().filter { "revoir" in it })

    /** Witness: the line above it, on the same card. */
    @Test
    fun theResultIsReadable() = assertEquals(emptyList<String>(), paleInTheResult().filter { "Bravo" in it || "trop" in it })

    private fun paleInNotes(): List<String> {
        compose.setContent {
            PocketStudioTheme { LiveScreen(LiveScreenUi(acidTechnoSong(), LiveState.on(0), clock = 0, playing = true), LiveActions(), initialTab = LivePanelTab.Notes) }
        }
        return pale()
    }

    @Test
    fun theKeysNumbersAreReadable() = assertEquals(emptyList<String>(), paleInNotes().filter { Regex("« [1-8] »").containsMatchIn(it) })

    /** Witness: the names on the same keys. */
    @Test
    fun theKeysNamesAreReadable() = assertEquals(emptyList<String>(), paleInNotes().filter { Regex("« (Do|Ré|Mi|Fa|Sol|La|Si).? »").containsMatchIn(it) })
}
