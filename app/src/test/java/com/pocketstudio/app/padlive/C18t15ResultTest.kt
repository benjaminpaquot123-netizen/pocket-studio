package com.pocketstudio.app.padlive

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.app.live.RecordButton
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.model.PadChallenge
import com.pocketstudio.model.PadLive
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18-live-68 and C18-live-69: what the Pad Live screen says once a challenge is played. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class C18t15ResultTest {
    @get:Rule
    val compose = createComposeRule()

    /** All the words on the screen after [taps] on [c]. */
    private fun wordsAfter(c: PadChallenge.Challenge, taps: List<PadChallenge.Tap>): String {
        val pads = PadLive.placed(LivePads(), 0, LiveStarter.PADS.map { p -> LiveClip("x.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot, p.gain) })
        val ui = PadLiveUi(
            pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = true, tempoBpm = 120.0, beatsPerBar = 4,
            challenge = ChallengeUi.Done(c, PadChallenge.score(c, taps)),
        )
        compose.setContent { PocketStudioTheme { PadLiveScreen(ui, PadLiveActions(), clockOf = { 0 }, record = { RecordButton(TakeUi.Ready) {} }, still = true) } }
        compose.waitForIdle()
        return compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
            .mapNotNull { it.config.getOrNull(SemanticsProperties.Text)?.joinToString("") }.joinToString("\n")
    }

    private fun said(words: String, vararg looked: String) = looked.filter { it in words }

    /** The fifth hit of the roll forgotten, all the others exactly on their beat. */
    private fun rollWithoutItsFifthHit(): String {
        val c = PadChallenge.make(5, listOf(8, 9, 10), 120.0)!!
        return wordsAfter(c, c.hits.withIndex().filter { it.index != 4 }.map { (_, h) -> PadChallenge.Tap(h.pad, Math.round(h.beat * c.beatMs)) })
    }

    @Test
    fun theHitForgottenIsTheOneNamed() {
        val words = rollWithoutItsFifthHit()
        assertEquals(words, listOf("coup 5 ("), said(words, *Array(12) { "coup ${it + 1} (" }))
    }

    @Test
    fun aRollPlayedOnTimeIsNotSaidTooSlow() {
        val words = rollWithoutItsFifthHit()
        assertEquals(words, emptyList<String>(), said(words, "trop lent", "trop vite"))
    }

    private fun onePad(vararg ms: Long) = wordsAfter(PadChallenge.make(1, listOf(8), 120.0)!!, ms.map { PadChallenge.Tap(8, it) })

    @Test
    fun aBouncedTouchIsNotSaidTooFast() {
        val words = onePad(0, 60, 500, 1000)
        assertEquals(words, emptyList<String>(), said(words, "trop lent", "trop vite"))
    }

    /** Witness: a real rush is still said. */
    @Test
    fun aRushIsSaidTooFast() {
        val words = onePad(0, 300, 600, 900)
        assertEquals(words, listOf("trop vite"), said(words, "trop lent", "trop vite"))
    }
}
