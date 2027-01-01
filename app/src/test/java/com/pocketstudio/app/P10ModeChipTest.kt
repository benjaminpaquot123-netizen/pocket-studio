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

/** Lot P-10, V2-172: « Je lis « Simple » en entier en haut de l'écran. » On a small phone, at the phone's 200 % font too. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class P10ModeChipTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun smallPhone() = every(simple = true, scale = 1f)

    @Test
    @Config(qualifiers = "w360dp-h780dp-xhdpi")
    fun commonPhone() = every(simple = true, scale = 1f)

    @Test
    @Config(qualifiers = "w360dp-h780dp-xhdpi", fontScale = 2f)
    fun commonPhoneAt200() = every(simple = true, scale = 1f)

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
            // As the eye sees it: the size times the phone's own font (6.5 sp at 200 % are drawn as 13 sp at 100 %).
            val seen = asked * drawn / full * r.layoutInput.density.fontScale
            val least = if (r.layoutInput.density.fontScale > 1f) 11f else 10f
            if (r.hasVisualOverflow || r.isLineEllipsized(0)) bad += "${l.code} « $word » cut"
            else if (seen < least) bad += "${l.code} « $word » seen as $seen sp"
        }
        compose.onRoot().captureRoboImage("build/p10/chip_${langs.size}_${simple}_$scale.png")
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
