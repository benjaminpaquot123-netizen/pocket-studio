package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.synth.PianoRoll
import com.pocketstudio.app.synth.PianoRollActions
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * Tour 11, G2 (a) (seats Bd, Cb, Cd at 130 %): « La grille et les boutons ne bougent pas pendant que je touche. » The
 * « notes restantes » line over the roll took a second line as its words grew (« ↑ Encore 4 notes… ») and gave it back
 * as they shrank: the grid under it moved 41 px under the finger. Its height stays the same the whole step.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class T11RollLineSteadyTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val t = NoteClip.TICKS_PER_STEP

    private fun idle() = repeat(10) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100)); compose.waitForIdle() }
    private fun height() = compose.onNodeWithTag("tuto_notes_left", useUnmergedTree = true).fetchSemanticsNode().size.height

    @Test
    @Config(qualifiers = "w360dp-h780dp", fontScale = 1.3f)
    fun theLineKeepsItsHeightAsTheNotesAreWritten() {
        // Four dotted notes, one high above the rows (the longest words: « ↑ Encore 4 notes en pointillé à toucher »),
        // then the last one in sight (« Encore 1 note… »): the line must not shrink under the finger.
        val all = listOf(Note(0, t, 48), Note(4 * t, t, 48), Note(8 * t, t, 50), Note(2 * t, t, 96))
        var hints by mutableStateOf(all)
        compose.setContent { PocketStudioTheme { PianoRoll(NoteClip(steps = 16), emptyList(), -1, PianoRollActions(), hints = hints, trackName = "Basse") } }
        idle()
        val first = height()
        hints = listOf(Note(0, t, 48))
        idle()
        assertEquals("the « notes restantes » line changed height: the grid moved under the finger", first, height())
    }
}
