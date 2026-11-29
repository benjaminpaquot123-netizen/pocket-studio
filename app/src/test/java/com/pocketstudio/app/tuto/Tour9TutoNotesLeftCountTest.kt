package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.synth.PianoRoll
import com.pocketstudio.app.synth.PianoRollActions
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * Tour 9, T5: the line over the roll said « Encore 9 notes » then « Encore 2 notes » as the roll was scrolled, the notes
 * left unchanged: it counts every dotted note left, wherever it is.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class Tour9TutoNotesLeftCountTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val t = NoteClip.TICKS_PER_STEP

    @After
    fun end() {
        I18n.lang = Lang.FR
    }

    private fun idle() = repeat(10) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100)); compose.waitForIdle() }
    private fun said() = compose.onNodeWithTag("tuto_notes_left_text", useUnmergedTree = true).fetchSemanticsNode()
        .config[SemanticsProperties.Text].joinToString()

    @Test
    fun theCountStaysTheSameWhenTheRollIsScrolled() {
        // Eight notes in the first half bar, three far on: eleven notes left wherever the roll is.
        val hints = (0 until 8).map { Note(it * t, t, 48) } + listOf(16, 32, 48).map { Note(it * t, t, 48) }
        compose.setContent { PocketStudioTheme { PianoRoll(NoteClip(steps = 64), emptyList(), -1, PianoRollActions(), hints = hints, trackName = "Basse") } }
        idle()
        val before = said()
        val roll = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange), useUnmergedTree = true)
            .fetchSemanticsNodes().first { it.config[SemanticsProperties.HorizontalScrollAxisRange].maxValue() > 0f }
        val scrolled = ArrayList<String>()
        repeat(4) {
            compose.runOnIdle { roll.config[SemanticsActions.ScrollBy].action!!.invoke(roll.boundsInRoot.width * 0.9f, 0f) }
            idle()
            scrolled += said()
        }
        assertTrue("before: $before", "11" in before)
        assertTrue("after each scroll: $scrolled", scrolled.all { "11" in it })
    }
}
