package com.pocketstudio.app.synth

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.instruments.InstrumentUi
import com.pocketstudio.app.rhythm.ArpUi
import com.pocketstudio.app.rhythm.LibraryState
import com.pocketstudio.app.rhythm.PlayUi
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * Lot C18T-75 (C18-rythme-426): « Arpège » and « Sustain » left on in Pro still play in Mode simple, whose Clavier has no control for
 * them (SynthScreen.kt, KeyboardCard returns before PlayPanel). A repair may show the chip, or say it in any words.
 */
@RunWith(RobolectricTestRunner::class)
class C18t75HiddenPlaySwitchTest {
    @get:Rule
    val compose = createComposeRule()

    /** Something to touch that carries the setting's tag, or its name. */
    private fun canTurnOff(simple: Boolean, play: PlayUi, tag: String, word: String): Boolean {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize()) {
                    SynthScreen(
                        Project().synth, 4, SynthActions(), play = play, simple = simple,
                        instrument = InstrumentUi(LibraryState.Missing, null, synthEngine = InstrumentTrack.ENGINE_SYNTH),
                    )
                }
            }
        }
        repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(60)); compose.waitForIdle() }
        val named = hasText(word, substring = true, ignoreCase = true) or hasContentDescription(word, substring = true, ignoreCase = true)
        val touch = SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick)
        return compose.onAllNodes(hasTestTag(tag) or (touch and (named or hasAnyDescendant(named)))).fetchSemanticsNodes().isNotEmpty()
    }

    private fun arp(simple: Boolean) = canTurnOff(simple, PlayUi(arp = ArpUi(on = true)), "arp", "arpège")

    private fun sustain(simple: Boolean) = canTurnOff(simple, PlayUi(sustain = true), "sustain", "sustain")

    @Test
    @Config(qualifiers = "w400dp-h3000dp")
    fun control_proTurnsTheArpeggiatorOff() = assertTrue(arp(simple = false))

    @Test
    @Config(qualifiers = "w400dp-h3000dp")
    fun control_proTurnsSustainOff() = assertTrue(sustain(simple = false))

    @Test
    @Config(qualifiers = "w900dp-h400dp-land")
    fun control_proLyingDownTurnsTheArpeggiatorOff() = assertTrue(arp(simple = false))

    @Test
    @Config(qualifiers = "w400dp-h3000dp")
    fun theArpeggiatorOnCanBeTurnedOffInSimple() = assertTrue("« Arpège » is on, nothing turns it off", arp(simple = true))

    @Test
    @Config(qualifiers = "w900dp-h400dp-land")
    fun theArpeggiatorOnCanBeTurnedOffInSimpleLyingDown() = assertTrue("« Arpège » is on, nothing turns it off", arp(simple = true))

    @Test
    @Config(qualifiers = "w400dp-h3000dp")
    fun sustainOnCanBeTurnedOffInSimple() = assertTrue("« Sustain » is on, nothing turns it off", sustain(simple = true))

    /** Big letters: the keys stand above the card, the lit button is in it all the same. */
    @Test
    @Config(qualifiers = "w400dp-h3000dp", fontScale = 2f)
    fun theArpeggiatorOnCanBeTurnedOffInSimpleWithBigLetters() = assertTrue("« Arpège » is on, nothing turns it off", arp(simple = true))

    /** Nothing left on: the Mode simple keeps no expert tool. */
    @Test
    @Config(qualifiers = "w400dp-h3000dp")
    fun control_nothingOnShowsNothingInSimple() {
        assertFalse(canTurnOff(true, PlayUi(), "arp", "arpège"))
        assertTrue(compose.onAllNodes(hasTestTag("sustain")).fetchSemanticsNodes().isEmpty())
    }

    /** One touch, and it is off. */
    @Test
    @Config(qualifiers = "w400dp-h890dp")
    fun oneTouchTurnsBothOff() {
        var arp: ArpUi? = null
        var sustain: Boolean? = null
        compose.setContent {
            PocketStudioTheme {
                SynthScreen(
                    Project().synth, 4, SynthActions(), play = PlayUi(sustain = true, arp = ArpUi(on = true)), simple = true,
                    playActions = PlayActions(setArp = { arp = it }, setSustain = { sustain = it }),
                )
            }
        }
        compose.onNodeWithTag("arp").performClick()
        compose.onNodeWithTag("sustain").performClick()
        assertTrue(arp?.on == false && sustain == false)
    }
}
