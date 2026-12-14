package com.pocketstudio.app.synth

import android.os.Looper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.rhythm.ArpUi
import com.pocketstudio.app.rhythm.PlayUi
import com.pocketstudio.app.settings.KeyLayout
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Note
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scale
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** Lot L25 (synth and piano roll): the pure parts. */
class L25SynthRollLogicTest {
    /** REV-118: at octave 7 (the highest), no layout shows a key above Do8. */
    @Test
    fun noKeyAboveDo8() {
        for (layout in KeyLayout.entries) for (octave in 1..7) for (wide in 1..3) for (root in 0..11) {
            val top = playKeysTop(layout, octave, wide, Harmony(root, Scale.Major))
            assertTrue("$layout octave $octave × $wide, root $root: top key $top", top <= KEYS_TOP)
        }
        assertEquals(108, KEYS_TOP)
    }

    /** REV-118: below the top, the keyboard keeps all its octaves (nothing lost where it fits). */
    @Test
    fun lowerOctavesKeepTheirKeys() {
        assertEquals(KeysSpan(2, false), keysSpan(12 * 5, 2))
        assertEquals(KeysSpan(3, false), keysSpan(12 * 5, 3))
        assertEquals(listOf(60, 62, 64, 65, 67, 69, 71, 72), scaleKeyNotes(60, Harmony(0, Scale.Major)))
    }

    /** REV-253: four chords of three notes are four chords to touch, not nine nor twelve. */
    @Test
    fun fourChordsAreFour() {
        val left = (0 until 4).flatMap { c -> listOf(60, 64, 67).map { p -> Note(start = c * 384, length = 96, pitch = p + c) } }
        assertEquals(4, chordsLeft(left))
    }

    /** LOT-SESSION-SYNTH-6: a bass track opened during the tutorial still goes to single notes once it is over. */
    @Test
    fun theBassGoesToSingleNotesAfterTheTutorial() {
        // During the tutorial: chords kept, and the track not marked done.
        assertNull(bassSingleNotes(bassTrack = true, trackName = "Basse", singleFor = null, tutoOn = true))
        // The tutorial over, the same track: single notes now, once.
        assertEquals("Basse" to true, bassSingleNotes(bassTrack = true, trackName = "Basse", singleFor = null, tutoOn = false))
        assertNull(bassSingleNotes(bassTrack = true, trackName = "Basse", singleFor = "Basse", tutoOn = false))
        // Not a bass: nothing.
        assertNull(bassSingleNotes(bassTrack = false, trackName = "Nappes", singleFor = null, tutoOn = false))
    }
}

private fun idle(compose: androidx.compose.ui.test.junit4.ComposeContentTestRule) =
    repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(60)); compose.waitForIdle() }

/** Lot L25 on a phone upright. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h520dp")
class L25SynthUprightTest {
    @get:Rule
    val compose = createComposeRule()

    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun bounds(tag: String): Rect = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot

    /** REV-163: the chip says what it is, « Pads d'accords », not « Pads » (the Live's pads). */
    @Test
    fun theChipSaysChordPads() {
        compose.setContent { PocketStudioTheme { SynthScreen(Project().synth, 4, SynthActions()) } }
        idle(compose)
        compose.onNodeWithTag("chord_pads_switch").assert(hasText("Pads d'accords"))
    }

    /**
     * REV-38: the keyboard that follows reads the keys themselves, not the whole « Clavier » card: with the
     * arpeggio open, the keys out of sight and the arpeggio's settings in sight, it comes.
     */
    @Test
    fun theFollowingKeyboardReadsTheKeys() {
        compose.setContent {
            PocketStudioTheme {
                SynthScreen(
                    Project().synth, 4, SynthActions(),
                    browser = com.pocketstudio.app.sounds.SoundBrowserUi(
                        com.pocketstudio.model.SoundCategories.SYNTH, com.pocketstudio.model.SoundLibrary.SYNTH, emptyList(),
                        current = com.pocketstudio.model.SoundLibrary.SYNTH[1].name,
                    ),
                    play = PlayUi(arp = ArpUi(on = true)),
                )
            }
        }
        idle(compose)
        val screen = compose.onRoot().fetchSemanticsNode().boundsInRoot
        var checked = 0
        repeat(40) {
            compose.onNodeWithTag("synth").performTouchInput { swipeUp(startY = centerY + 20f, endY = centerY - 20f, durationMillis = 800) }
            idle(compose)
            val keys = bounds("keyboard")
            val keysSeen = if (keys.height <= 0f) 0f else (minOf(keys.bottom, screen.bottom) - maxOf(keys.top, screen.top)).coerceAtLeast(0f) / 150f / compose.density.density
            val sound = if (has("sound_area_title")) bounds("sound_area_title") else null
            val soundSeen = sound != null && sound.height > 0f && sound.top < screen.bottom - 80f * compose.density.density
            if (keysSeen < 0.3f && soundSeen) {
                checked++
                assertTrue("keys ${(keysSeen * 100).toInt()} % in sight, sounds in sight: the following keyboard", has("float_keyboard"))
            }
        }
        assertTrue("never reached the keys out of sight with the sounds in sight", checked > 0)
    }
}

/** Lot L25 on a phone lying down. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w780dp-h360dp-land")
class L25SynthLyingTest {
    @get:Rule
    val compose = createComposeRule()

    /** REV-164: after a take, « Garder » stands in sight beside the keys, without scrolling the take's card. */
    @Test
    fun keepIsInSightBesideTheKeys() {
        compose.setContent {
            PocketStudioTheme {
                SynthScreen(
                    Project().synth, 4, SynthActions(),
                    record = { _ ->
                        // A take's card as tall as the real one after a take (counter, choice, strength).
                        Column {
                            Text("Couplet · mes. 5/16")
                            Spacer(Modifier.height(150.dp))
                            Button(onClick = {}, modifier = Modifier.testTag("take_keep")) { Text("Garder") }
                        }
                    },
                )
            }
        }
        idle(compose)
        val screen = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val side = compose.onNodeWithTag("synth_record_side", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val keep = compose.onNodeWithTag("take_keep", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue("« Garder » $keep inside its card $side", keep.top >= side.top - 0.5f && keep.bottom <= side.bottom + 0.5f)
        assertTrue("« Garder » $keep on the screen $screen", keep.bottom <= screen.bottom + 0.5f)
        val keys = compose.onAllNodesWithTag("keyboard", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
        assertFalse("the keys $keys stay on the screen", keys.bottom > screen.bottom + 0.5f)
    }
}
