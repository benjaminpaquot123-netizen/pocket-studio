package com.pocketstudio.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.ui.TopBar
import com.pocketstudio.app.ui.TopBarActions
import com.pocketstudio.app.ui.TopBarUi
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.UiScaled
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The mode chip of the top bar, its word whole and big enough to read.
 * V1-198: « Sur tablette, la pastille du mode montre son mot en entier. »
 * V1-250: « En néerlandais à 130 %, le bouton du mode Simple se lit en entier. » (it read « Eenvo… »).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18t44ModeChipTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp-xhdpi")
    fun tablet_everyLanguage_simple() = every(simple = true, scale = 1f)

    @Test
    @Config(qualifiers = "w800dp-h1280dp-xhdpi")
    fun tablet_everyLanguage_pro() = every(simple = false, scale = 1f)

    @Test
    @Config(qualifiers = "w800dp-h1280dp-xhdpi")
    fun tablet130_everyLanguage_simple() = every(simple = true, scale = 1.3f)

    @Test
    @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun dutch130_phone() = every(simple = true, scale = 1.3f, langs = listOf(Lang.NL))

    @Test
    @Config(qualifiers = "w360dp-h780dp-xhdpi")
    fun dutch130_smallPhone() = every(simple = true, scale = 1.3f, langs = listOf(Lang.NL))

    @Test
    @Config(qualifiers = "w411dp-h891dp-xhdpi", fontScale = 1.3f)
    fun dutch130_phoneFont() = every(simple = true, scale = 1f, langs = listOf(Lang.NL))

    private fun every(simple: Boolean, scale: Float, langs: List<Lang> = Lang.entries) {
        val lang = androidx.compose.runtime.mutableStateOf(langs.first())
        I18n.lang = langs.first()
        compose.setContent {
            PocketStudioTheme {
                UiScaled(scale) {
                    androidx.compose.runtime.key(lang.value) {
                        Box(Modifier.fillMaxWidth()) {
                            TopBar(TopBarUi(projectName = "Mon morceau", playing = false, canUndo = true, canRedo = true, scene = null, mode = simple), TopBarActions())
                        }
                    }
                }
            }
        }
        val bad = ArrayList<String>()
        langs.forEach { l ->
            I18n.lang = l
            compose.runOnIdle { lang.value = l }
            compose.waitForIdle()
            val out = ArrayList<TextLayoutResult>()
            compose.onNodeWithTag("top_mode_text", useUnmergedTree = true).fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action!!(out)
            val r = out.first()
            val word = r.layoutInput.text.text
            val asked = r.layoutInput.style.fontSize.value
            // The word's height as drawn against the size asked: « autoSize » changes the line, not « layoutInput ».
            val drawn = r.getLineRight(0) - r.getLineLeft(0)
            val full = androidx.compose.ui.text.TextMeasurer(
                r.layoutInput.fontFamilyResolver, r.layoutInput.density, r.layoutInput.layoutDirection,
            ).measure(word, r.layoutInput.style.copy(fontSize = r.layoutInput.style.fontSize), softWrap = false).size.width
            // The phone's own 130 % font: 9 sp there are drawn as 11.7 sp at 100 %, over the 11 sp floor of docs/DESIGN.md.
            val least = if (r.layoutInput.density.fontScale > 1f) 9f else 10f
            if (r.hasVisualOverflow || r.isLineEllipsized(0)) bad += "${l.code} « $word » cut"
            else if (asked * drawn / full < least) bad += "${l.code} « $word » at ${asked * drawn / full} sp"
        }
        compose.onRoot().captureRoboImage("screenshots/c18t-44/chip_${langs.size}_${simple}_$scale.png")
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
