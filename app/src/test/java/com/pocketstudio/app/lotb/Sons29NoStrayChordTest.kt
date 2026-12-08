package com.pocketstudio.app.lotb

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.synth.PianoRoll
import com.pocketstudio.app.synth.PianoRollActions
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * SONS-29 (tour 9, seat t9-27, Gabber Pro, step pad_do): « Quand le tuto montre l'accord pointillé de la mesure 2 [...]
 * mon toucher ne pose pas d'accord parasite. » The seat touched where it expected the chord (beat 1) while the dotted
 * chord was further on: with « Accords » on, a whole chord was written there. While the tutorial waits for dotted notes,
 * a touch far from every one of them writes nothing.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class Sons29NoStrayChordTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val t = NoteClip.TICKS_PER_STEP

    @After
    fun end() = TutoHints.reset()

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); compose.waitForIdle() }

    @Test
    fun aTouchFarFromTheDottedChordWritesNoChord() {
        TutoHints.active = true
        val chord = listOf(Note(12 * t, 4 * t, 72), Note(12 * t, 4 * t, 76))
        val written = ArrayList<String>()
        val actions = PianoRollActions(
            add = { written += "note ${it.start / t}" },
            addChord = { s, _, p -> written += "chord ${s / t}:$p" },
            replaceClip = { _, _ -> written += "clip" },
        )
        compose.setContent {
            PocketStudioTheme {
                Surface(color = Neon.Background) {
                    PianoRoll(NoteClip(steps = 16, notes = emptyList()), emptyList(), -1, actions, hints = chord)
                }
            }
        }
        idle()
        compose.onNodeWithTag("chord_mode", useUnmergedTree = true).performClick()
        idle()
        val key = compose.onNodeWithTag("roll_key_72", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val grid = compose.onNodeWithTag("piano_roll", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val stepPx = grid.width / 16f
        // Beat 1 of the bar, eight steps before the dotted chord: where the seat expected it.
        compose.onRoot().performTouchInput { click(Offset(grid.left + stepPx * 4.5f, key.center.y)) }
        idle()
        assertEquals("a touch far from the dotted chord writes nothing", emptyList<String>(), written)
    }
}
