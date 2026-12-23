package com.pocketstudio.app.padlive

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.app.live.RecordButton
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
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
class C18t31LiveMotsTest {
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
    fun theTakeButtonSaysHowToEndAtOneBar() = assertEquals(emptySet<String>(), cut(played = PlayedTakeUi.Recording(1)) { "touche pour" in it })

    @Test
    fun theTakeButtonSaysHowToEnd() = assertEquals(emptySet<String>(), cut(played = PlayedTakeUi.Recording(4)) { "touche pour" in it })
}
