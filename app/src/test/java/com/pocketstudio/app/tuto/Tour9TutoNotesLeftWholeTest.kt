package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.app.synth.PianoRoll
import com.pocketstudio.app.synth.PianoRollActions
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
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
 * Tour 9, T2: at 130 % and more the count over the roll went « Encore 4 notes en p… »: it is read whole (two lines at
 * most), in French, English, German and Spanish, on a phone and a tablet.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class Tour9TutoNotesLeftWholeTest {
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
    @Config(qualifiers = "w360dp-h780dp", fontScale = 1.3f)
    fun theCountIsReadWholeAt130() = whole()

    @Test
    @Config(qualifiers = "w360dp-h780dp", fontScale = 2f)
    fun theCountIsReadWholeAt200() = whole()

    @Test
    @Config(qualifiers = "w800dp-h1280dp", fontScale = 2f)
    fun theCountIsReadWholeOnATabletAt200() = whole()

    private fun whole() {
        // Some notes in sight and one high above the rows: the line says « ↑ Encore 4 notes en pointillé à toucher » and
        // « Touche ici » beside it, the longest line it says.
        val hints = listOf(Note(0, t, 48), Note(4 * t, t, 48), Note(8 * t, t, 50), Note(2 * t, t, 96))
        var lang by mutableStateOf(Lang.FR)
        compose.setContent {
            key(lang) { PocketStudioTheme { PianoRoll(NoteClip(steps = 16), emptyList(), -1, PianoRollActions(), hints = hints, trackName = "Basse") } }
        }
        val bad = ArrayList<String>()
        for (l in listOf(Lang.FR, Lang.EN, Lang.DE, Lang.ES)) {
            I18n.lang = l
            lang = l
            idle()
            val node = compose.onNodeWithTag("tuto_notes_left_text", useUnmergedTree = true).fetchSemanticsNode()
            val layouts = ArrayList<TextLayoutResult>()
            node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
            val r = layouts.single()
            val cut = (0 until r.lineCount).any { r.isLineEllipsized(it) } || r.didOverflowHeight
            if (cut) bad += "${l.code}: « ${said()} » cut (${r.lineCount} lines)"
            if (l == Lang.FR) assertEquals("the line of this case", "↑ Encore 4 notes en pointillé à toucher", said())
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
