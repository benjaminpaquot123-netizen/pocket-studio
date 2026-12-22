package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.SynthPatch
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** CHERCHE-18, zone « notes »: defects of the keyboard and of the synth's card, each proven by a red test. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class Cherche18NotesKeysTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var patch by mutableStateOf(SynthPatch())
    private val heard = mutableListOf<String>()
    private val set = mutableListOf<Int>()

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); compose.waitForIdle() }

    private fun show() {
        val actions = SynthActions(
            noteOn = { n, _ -> heard += "note $n" }, noteOff = { n -> heard += "off $n" },
            chordOn = { n -> heard += "chord $n" }, chordOff = { n -> heard += "chord off $n" },
            setParam = { i, v -> set += i; patch = patch.with(i, v) },
        )
        compose.setContent {
            PocketStudioTheme { Surface(color = Neon.Background) { SynthScreen(patch, 4, actions, notes = NotesUi(NoteClip(), emptyList(), -1, PianoRollActions(), Harmony())) } }
        }
        idle()
    }

    private fun touch(tag: String) {
        compose.onNodeWithTag(tag, useUnmergedTree = true).performTouchInput { down(center); advanceEventTime(120) }
        idle()
        compose.onNodeWithTag(tag, useUnmergedTree = true).performTouchInput { up() }
        idle()
    }

    /** « Accords » turned on after a first note: the keys play chords. */
    @Test
    fun chordsTurnedOnAreHeardOnTheKeys() {
        show()
        touch("key_60")
        assertEquals(listOf("note 60", "off 60"), heard)
        heard.clear()
        compose.onNodeWithTag("chord_keys").performScrollTo().performClick()
        idle()
        compose.onNodeWithTag("key_60", useUnmergedTree = true).performScrollTo()
        touch("key_60")
        assertEquals(listOf("chord 60", "chord off 60"), heard)
    }

    /** « Forme d'onde » leaves the wave chosen for « Oscillateur 2 » alone. */
    @Test
    fun theFirstWaveLeavesTheSecondAlone() {
        patch = patch.with(SynthPatch.OSC1_WAVE, 0f).with(SynthPatch.OSC2_WAVE, 1f)
        show()
        val before = patch.get(SynthPatch.OSC2_WAVE)
        compose.onNodeWithText2(com.pocketstudio.app.sounds.SoundLooks.waveWord(com.pocketstudio.ui.WaveShape.ofSynth(0.5f))).performScrollTo().performClick()
        idle()
        assertEquals("only the first oscillator", listOf(SynthPatch.OSC1_WAVE), set)
        assertEquals(before, patch.get(SynthPatch.OSC2_WAVE))
    }

    private fun androidx.compose.ui.test.junit4.AndroidComposeTestRule<*, *>.onNodeWithText2(words: String) =
        onAllNodes(androidx.compose.ui.test.hasText(words)).let { it[0] }
}
