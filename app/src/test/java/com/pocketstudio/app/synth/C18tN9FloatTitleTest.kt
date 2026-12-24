package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.UiScaled
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** C18T-N9: « À 130 % de taille d'interface, le titre du clavier flottant ne se coupe pas. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18tN9FloatTitleTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    private fun idle() = repeat(8) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(60)); compose.waitForIdle() }

    /** Each language's title, on one line and whole, over the keys and over the chord pads. */
    private fun broken(scale: Float): List<String> {
        var now by mutableStateOf(Lang.FR to false)
        compose.setContent {
            PocketStudioTheme {
                UiScaled(scale) {
                    Box(Modifier.fillMaxSize()) {
                        key(now) {
                            FloatingKeyboard(true, false, {}, 4, 2, 90.dp, SynthActions(), Harmony(), now.second, { _, _ -> }, {})
                        }
                    }
                }
            }
        }
        val out = ArrayList<String>()
        for (lang in Lang.entries) for (chords in listOf(false, true)) {
            I18n.lang = lang
            now = lang to chords
            idle()
            val title = if (chords) tr("  Pads d'accords") else tr("  Clavier")
            val node = compose.onAllNodes(hasText(title), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()
            if (node == null) { out += "$lang « $title »: not there"; continue }
            val layouts = ArrayList<TextLayoutResult>()
            node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
            val l = layouts.first()
            // Not hasVisualOverflow: a paragraph laid out in a wider room says it overflows though its letters all fit.
            if (l.lineCount > 1 || l.getLineRight(0) - l.getLineLeft(0) > l.size.width || l.didOverflowHeight) out += "$lang « $title »: ${l.lineCount} lines"
        }
        return out
    }

    @Test
    @Config(qualifiers = "w392dp-h852dp-port-xhdpi")
    fun theTitleIsWholeAt130() = assertEquals(emptyList<String>(), broken(1.3f))

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-xhdpi")
    fun theTitleIsWholeAt130OnASmallPhone() = assertEquals(emptyList<String>(), broken(1.3f))

    @Test
    @Config(qualifiers = "w392dp-h852dp-port-xhdpi")
    fun control_theTitleIsWholeAt100() = assertEquals(emptyList<String>(), broken(1f))
}
