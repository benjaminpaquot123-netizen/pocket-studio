package com.pocketstudio.app.padlive

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.app.ui.UiScaled
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.splitsAWord
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-06, V2-167: « En coréen, chaque mot reste entier à la ligne. », the take's sheet of Pad Live. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class P06PriseCoreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun end() {
        RuntimeEnvironment.setFontScale(1f)
        I18n.lang = Lang.FR
    }

    private fun words(root: String): List<TextLayoutResult> {
        val all = ArrayList<TextLayoutResult>()
        fun walk(n: SemanticsNode) { n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(all); n.children.forEach(::walk) }
        walk(compose.onNodeWithTag(root, useUnmergedTree = true).fetchSemanticsNode())
        return all
    }

    private fun check(scale: Float, font: Float, emptyPad: String?, unwritten: String? = null) {
        I18n.lang = Lang.KO
        RuntimeEnvironment.setFontScale(font)
        compose.setContent {
            PocketStudioTheme { UiScaled(scale) { CompositionLocalProvider(LocalTakeUnwritten provides unwritten) { PlayedTakeSheet(4, emptyPad, PadLiveActions()) } } }
        }
        compose.waitForIdle()
        val wrong = ArrayList<String>()
        fun look(where: String) {
            val all = words("padlive_take_sheet")
            assertTrue("$where: words are read", all.size >= 4)
            all.forEach { r -> val t = r.layoutInput.text.text; if (splitsAWord(r, t.replace('\u2060', '\uAC00'))) wrong += "$where: « $t » is cut inside a word" }
        }
        look("the sheet")
        compose.onNodeWithTag("padlive_take_drop").performScrollTo().performClick()
        compose.waitForIdle()
        look("the question")
        assertTrue("${wrong.size}:\n${wrong.joinToString("\n")}", wrong.isEmpty())
    }

    @Test fun at100() = check(1f, 1f, "A12")

    @Test fun at130() = check(1.3f, 1f, "A12", tr("Aucun pad vide : vide un pad, ou mets la prise dans une brique."))

    @Test fun inBigText() = check(1.3f, 1.3f, "A12")

    @Test fun inHugeText() = check(1f, 2f, null)

    @Test fun inHugeTextAndABigInterface() = check(1.3f, 2f, "A12")
}
