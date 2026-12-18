package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Channel
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, lot S, mo22: « En néerlandais et en grande police, "Automatiseren" a la taille de "Wat speelt". » The two
 * buttons of the mixer's automation card stand side by side; each shrank its own word to fit, so a long word drew smaller
 * than its neighbour. Both words share one size, in every language, at the phone's font at 200 %.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-xxhdpi", fontScale = 2f)
class Tour11SMixEntryWordsTest {
    @get:Rule val compose = createComposeRule()

    @After fun french() { I18n.lang = Lang.FR }

    /** The height of the word's line in px: it follows the size the word is drawn at (same script, same font). */
    private fun size(button: String): Float {
        // The placed one (lazy rows keep composed copies at 0,0 aside).
        val n = compose.onAllNodes(hasAnyAncestor(hasTestTag(button)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes().maxBy { it.boundsInRoot.top }
        val l = ArrayList<TextLayoutResult>().also { n.config[SemanticsActions.GetTextLayoutResult].action?.invoke(it) }.first()
        return l.multiParagraph.getLineHeight(0)
    }

    @Test
    fun bothWordsShareOneSize() {
        var lang by mutableStateOf(Lang.FR)
        compose.setContent {
            I18n.lang = lang
            key(lang) {
                PocketStudioTheme { Box(Modifier.fillMaxSize()) { MixerScreen(List(5) { Channel() }, { FloatArray(NativeEngine.METERS) }, MixerActions()) } }
            }
        }
        val problems = ArrayList<String>()
        for (l in Lang.entries) {
            lang = l
            I18n.lang = l
            compose.waitForIdle()
            val a = size("automation_entry_open")
            val b = size("automation_entry_overview")
            if (kotlin.math.abs(a - b) > 1f) problems += "${l.code}: open drawn $a px high, overview $b px"
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
